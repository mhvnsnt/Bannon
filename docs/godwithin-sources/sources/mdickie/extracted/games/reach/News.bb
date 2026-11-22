;//////////////////////////////////////////////////////////////////////////////
;------------------------------ REACH: NEWS REPORTS ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;------------------------------------------------------------------------
;///////////////////// 22. INTRODUCE NEW WEEK ///////////////////////////
;------------------------------------------------------------------------
Function IntroduceDate()
;advance date
AdvanceDate()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
x1=-100 : x2=900
go=0 : gotim=0 : keytim=0
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames 
	
    ;PORTAL
    gotim=gotim+1
	If gotim>20
	 If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1) Then go=1
	EndIf
	If gotim>500 Then go=1 
	;swing in boxes
	x1=x1+20
	If x1>400 Then x1=400
	x2=x2-20
	If x2<400 Then x2=400
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(300)
 DrawImage gMDickie,rX#(400),rY#(530)
 ;date boxes
 SetFont font(1)
 DrawImage gMenu(3),rX#(x1),rY#(425)
 SqueezeFont("New Week",155,3)
 Outline("New Week",rX#(x1)-80,rY#(425)-1,0,0,0,255,255,130)
 DrawImage gMenu(5),rX#(x2),rY#(425)
 SqueezeFont(textWeek$(GetWeek(gamDate))+" of "+textMonth$(GetMonth(gamDate)),155,3)
 Outline(textWeek$(GetWeek(gamDate))+" of "+textMonth$(GetMonth(gamDate)),rX#(x2)+80,rY#(425)-1,0,0,0,255,255,255)
 ;cursor
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;proceed to news
FreeTimer timer
SaveUniverse()
SaveProgress(slot)
SaveWorld(slot)
SaveChars(slot) 
screen=23
End Function

;------------------------------------------------------------------
;///////////////////// ADVANCE DATE PROCESS ///////////////////////
;------------------------------------------------------------------
Function AdvanceDate()
 ;inspire new destinies
 SeedRnd(MilliSecs())
 ;advance date
 gamExperience=gamExperience+1
 gamDate=gamDate+1
 If gamDate>48 
  gamDate=1 : gamYear=gamYear+1
  For char=1 To no_chars
   If charFed(char)=<4 Then charAge(char)=charAge(char)+1
   ChangeRelationship(char,gamChar,0)
  Next
  ResetSchedule()
 EndIf
 ;reset editor blocks
 For count=1 To 20
  gamAgreement(count)=gamAgreement(count)-1
  If gamAgreement(count)<0 Then gamAgreement(count)=0
 Next
 ;reset character handles
 For char=1 To no_chars
  gamNegotiated(char)=0
  charOldRank(char)=charRank(char)
  charOpponent(char)=0
  charFought(char)=0
  charBracket(char)=0
  ResetOldValues(char)
 Next
 ;CHARACTER DEVELOPMENTS
 For char=1 To no_chars
  ;weight changes
  charWeightChange(char)=charWeightChange(char)+Rnd(-1,1)
  charWeight(char)=charWeight(char)+charWeightChange(char)
  charWeightChange(char)=0
  ;health status
  For count=0 To 5
   charOldInjured(char,count)=charInjured(char,count)
   charInjured(char,count)=charInjured(char,count)-1
   If charInjured(char,count)<0 Then charInjured(char,count)=0
  Next
  healer=charStamina(char)
  If charManager(char)>0 Then healer=(charStamina(char)+(charMedical(charManager(char))*3))/3 
  If healer<charStamina(char) Then healer=charStamina(char)
  charHealth(char)=charHealth(char)+Rnd(healer/3,healer-(healer/4))
  If charHealth(char)>100 Then charHealth(char)=100
  If InjuryStatus(char)>0
   charHealth(char)=0
   If char=gamChar And charManager(gamChar)>0 Then charHappiness(charManager(gamChar))=charHappiness(charManager(gamChar))-1
  EndIf
  ;contract status
  charContract(char)=charContract(char)-1
  If charContract(char)<0 Then charContract(char)=0
  ;assign CPU matches
  randy=Rnd(0,10)
  If charRank(char)=1 Then randy=Rnd(0,20)
  If randy=<2 And FightAvailable(char)
   If randy=0
    Repeat
     charOpponent(char)=Rnd(0,no_chars)  
    Until (FightAvailable(charOpponent(char)) And charOpponent(char)<>char) Or charOpponent(char)=0
   EndIf
   If randy=1 And charRank(char)<fedSize(charFed(char)) And FightAvailable(FindRanked(charFed(char),charRank(char)+1)) Then charOpponent(char)=FindRanked(charFed(char),charRank(char)+1)
   If randy=2 And charRank(char)=1 And FightAvailable(FindRanked(charFed(char),charRank(char)+1)) Then charOpponent(char)=FindRanked(charFed(char),charRank(char)+1)
   If randy=2 And charRank(char)>1 And FightAvailable(FindRanked(charFed(char),charRank(char)-1)) Then charOpponent(char)=FindRanked(charFed(char),charRank(char)-1)
  EndIf
  ;tournament fixtures
  If cupSize(cupSlot)>0
   started=0
   If gamSchedule(gamDate)=4 Then started=1
   For b=1 To 32
    If cupResult(cupSlot,b)>0 Then started=1
   Next
   If started=1 And charFought(char)=0
    For b=1 To 32
     If cupBracket(cupSlot,b,1)>0 And cupBracket(cupSlot,b,2)>0 And cupBracket(cupSlot,b,1)<>gamChar And cupBracket(cupSlot,b,2)<>gamChar And cupResult(cupSlot,b)=0
      If cupBracket(cupSlot,b,1)=char Then charOpponent(char)=cupBracket(cupSlot,b,2) : charBracket(char)=b
      If cupBracket(cupSlot,b,2)=char Then charOpponent(char)=cupBracket(cupSlot,b,1) : charBracket(char)=b
     EndIf
    Next
   EndIf
  EndIf
  ;execute CPU matches
  If charOpponent(char)>0 And charFought(char)=0
   v=charOpponent(char) : charOpponent(v)=char
   charFought(char)=1 : charFought(v)=1 
   charMatches(char)=charMatches(char)+1 : charMatches(charManager(char))=charMatches(charManager(char))+1
   charMatches(v)=charMatches(v)+1 : charMatches(charManager(v))=charMatches(charManager(v))+1
   winner=Rnd(-2,2)
   If winner=<0
    If PercentOf#(AverageStats(char),charHealth(char))=>PercentOf#(AverageStats(v),charHealth(v)) Then winner=1 Else winner=2
   EndIf 
   If winner=1 And charRank(v)=1 Then winner=2
   If winner=2 And charRank(char)=1 Then winner=1
   If winner=1 Then WinEffect(char,v)
   If winner=2 Then WinEffect(v,char)
   If charBracket(char)>0
    cupResult(cupSlot,charBracket(char))=winner
    If charBracket(char)>1
     cupBracket(cupSlot,cupTargetBracket(charBracket(char)),cupTargetSlot(charBracket(char)))=cupBracket(cupSlot,charBracket(char),cupResult(cupSlot,charBracket(char))) 
    EndIf
   EndIf
  EndIf
  ;boxer stat fluctuations
  If ((InjuryStatus(char)=0 And charHealth(char)>25) Or charOpponent(char)>0) And char<>gamChar
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charPower(char)=charPower(char)+PursueValue(charPower(char),statLevel(level),1)
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charReach(char)=charReach(char)+PursueValue(charReach(char),statLevel(level),1)
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charDexterity(char)=charDexterity(char)+PursueValue(charDexterity(char),statLevel(level),1)
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charAgility(char)=charAgility(char)+PursueValue(charAgility(char),statLevel(level),1)
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charStamina(char)=charStamina(char)+PursueValue(charStamina(char),statLevel(level),1)
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charToughness(char)=charToughness(char)+PursueValue(charToughness(char),statLevel(level),1)
   ;limit changes if old
   If charPeaked(char)>0
    If charPower(char)>charOldPower(char) Then charPower(char)=charOldPower(char)
    If charReach(char)>charOldReach(char) Then charReach(char)=charOldReach(char)
    If charDexterity(char)>charOldDexterity(char) Then charDexterity(char)=charOldDexterity(char)
    If charAgility(char)>charOldAgility(char) Then charAgility(char)=charOldAgility(char)
    If charStamina(char)>charOldStamina(char) Then charStamina(char)=charOldStamina(char)
    If charToughness(char)>charOldToughness(char) Then charToughness(char)=charOldToughness(char) 
   EndIf
   ;affect weight
   FindWeightChanges(char)
  EndIf
  ;manager stat fluctuations
  randy=Rnd(0,10) : level=Rnd(1,6)
  If randy=0 Then charTraining(char)=charTraining(char)+PursueValue(charTraining(char),statLevel(level),1)
  randy=Rnd(0,10) : level=Rnd(1,6)
  If randy=0 Then charMedical(char)=charMedical(char)+PursueValue(charMedical(char),statLevel(level),1)
  randy=Rnd(0,10) : level=Rnd(1,6)
  If randy=0 Then charBusiness(char)=charBusiness(char)+PursueValue(charBusiness(char),statLevel(level),1)
  randy=Rnd(0,10) : level=Rnd(1,6)
  If randy=0 Then charInspiration(char)=charInspiration(char)+PursueValue(charInspiration(char),statLevel(level),1)
  randy=Rnd(0,10) : level=Rnd(1,6)
  If randy=0 Then charAttitude(char)=charAttitude(char)+PursueValue(charAttitude(char),statLevel(level),1)
  If char<>charManager(gamChar)
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charHappiness(char)=charHappiness(char)+PursueValue(charHappiness(char),statLevel(level),1)
  EndIf
  ;simulate training tiredness 
  If charHealth(char)>50 And charOpponent(char)=0 And char<>gamOpponent(gamDate) And char<>gamChar And TournamentStatus(char)=0
   randy=Rnd(0,1)
   If randy=0 Then charHealth(char)=charHealth(char)-Rnd(0,50)
  EndIf
 Next
 ;check changes
 For char=1 To no_chars
  CheckLimits(char)
 Next
 ;update tournament opponent
 started=0
 If gamSchedule(gamDate)=4 Then started=1
 For b=1 To 32
  If cupResult(cupSlot,b)>0 Then started=1
 Next
 If cupSize(cupSlot)>0 And started=1
  For b=1 To 32
   If cupResult(cupSlot,b)=0
    If cupBracket(cupSlot,b,1)=gamChar Then gamOpponent(gamDate)=cupBracket(cupSlot,b,2)
    If cupBracket(cupSlot,b,2)=gamChar Then gamOpponent(gamDate)=cupBracket(cupSlot,b,1)
   EndIf
  Next
 EndIf
End Function

;--------------------------------------------------------------------
;////////////////////// FIND EVENTS FOR NEWS ////////////////////////
;--------------------------------------------------------------------
Function FindEvents()
 ;reset events
 no_events=0
 For count=1 To 200
  eEvent(count)=0 : eChar(count)=0 : eFoc(count)=9
  eVariable(count)=0 : eCharged(count)=0
 Next
 ;get heirarchy
 fed=0
 GetRankings(0)
 ;SCAN ROSTER FOR EVENTS
 For cyc=1 To no_chars
  char=fedRank(0,cyc)
  charEvent(char)=0
  ResetNewValues(char)
  If char>0 And charFed(char)=<4
   ;1-20: HEALTH ISSUES
   If char<>gamChar And InjuryStatus(char)=0
    ;match injuries
    If charOpponent(char)>0
     randy=Rnd(0,charToughness(char)*100)
     If randy=<10 And charFed(char)=charFed(gamChar) Then AddEvent(char,1) ;minor injury from match
     If randy=>11 And randy=<15 Then AddEvent(char,2) ;major injury from match
     If randy=16 Then AddEvent(char,3) ;brain damage from match
     If randy=17 And fedSize(5)<optRosterLim Then AddEvent(char,4) ;death from match 
    EndIf
    ;accidents
    randy=Rnd(0,charToughness(char)*400)
    If randy=<10 And charFed(char)=charFed(gamChar) Then AddEvent(char,5) ;minor injury from accident
    If randy=>11 And randy=<15 And charFed(char)=<3 Then AddEvent(char,6) ;major injury from accident
    If randy=16 And charFed(char)=<3 Then AddEvent(char,7) ;brain damage from accident
    If fedSize(5)<optRosterLim
     If randy=17 Then AddEvent(char,8) ;death from accident
     randy=Rnd(0,charPopularity(char)*200)
     If randy=0 Then AddEvent(char,9) ;death from suicide
     randy=Rnd(0,300000)
     If randy=<charAge(char) And charAge(char)=>40 Then AddEvent(char,10) ;death from old age
    EndIf
   EndIf
   ;return from injury
   If charFed(char)=charFed(gamChar) And OldInjuryStatus(char)>0 And InjuryStatus(char)=0 Then AddEvent(char,11) 
   ;20-30: RANK ISSUES
   If charFed(char)=<3
    ;new champion
    If charRank(char)=1 And charOldRank(char)>2 Then AddEvent(char,20) 
    ;stripped of rank due to injury
    If charFed(char)=charFed(gamChar) Or charRank(char)=1
     If InjuryStatus(char)>0 And charOpponent(char)=0 And charRank(char)<fedSize(charFed(char))
      If char=gamOpponent(gamDate) Or (gamSchedule(gamDate)=>1 And gamSchedule(gamDate)=<2) Then AddEvent(char,21) 
     EndIf
    EndIf
    ;rank changes pertaining to you
    If char<>gamChar And charFed(char)=charFed(gamChar) And charOpponent(char)>0
     If charRank(char)<charOldRank(char)
      If charRank(char)=charRank(gamChar)+1 Or charOldRank(char)=charRank(gamChar)-1 Then AddEvent(char,22) ;significant win
     EndIf
     If charRank(char)>charOldRank(char)
      If charRank(char)=charRank(gamChar)-1 Or charOldRank(char)=charRank(gamChar)+1 Then AddEvent(char,23) ;significant loss
     EndIf
    EndIf
    ;tournament progress
    If charOpponent(char)>0 And charBracket(char)>0 And cupResult(cupSlot,charBracket(char))>0
     If cupBracket(cupSlot,charBracket(char),cupResult(cupSlot,charBracket(char)))=char
      If charBracket(char)=1 Then AddEvent(char,24) 
      If charBracket(char)>1 And charEvent(charOpponent(char))<>26 Then AddEvent(char,25) 
     Else
      If charEvent(charOpponent(char))<>25 Then AddEvent(char,26) 
     EndIf
    EndIf
   EndIf
   ;31-50: CONTRACT ISSUES
   If char=gamChar And charManager(char)>0
    If charContract(char)=1 Then AddEvent(char,31) ;expires soon
    If charContract(char)=0 Then AddEvent(char,32) ;expired
   EndIf
   If char<>gamChar
    randy=Rnd(0,10)
    If randy=0 And charManager(char)=0 And charFed(char)=<3 Then AddEvent(char,35) ;get new manager
    randy=Rnd(0,2)
    If randy=<1 And charContract(char)=0 And charManager(char)>0 And charFed(char)=<3 Then AddEvent(char,33) ;renew with manager 
    If randy=2 And charContract(char)=0 And charManager(char)>0 And charFed(char)=<3 Then AddEvent(char,34) ;lose manager 
    If fedSize(charFed(char))>15
     randy=Rnd(0,100)
     If randy=0 Or (randy=2 And fedSize(charFed(char))=>35)
      If charFed(char)<3 And fedSize(charFed(char)+1)<35 And charRank(char)<>1 Then AddEvent(char,36) ;move up a division
     EndIf
     If randy=1 Or (randy=3 And fedSize(charFed(char))=>35)
      If charFed(char)=>2 And charFed(char)=<3 And GetClass(char)=<charFed(char)-1 And fedSize(charFed(char)-1)<35 And charRank(char)<>1 Then AddEvent(char,37) ;move down a division
     EndIf
     randy=Rnd(0,10)
     If randy=0 Or (randy=1 And fedSize(charFed(char))=>35)
      If charFed(char)<3 And GetClass(char)>charFed(char) And fedSize(charFed(char)+1)<35 Then AddEvent(char,40) ;forced up a division
     EndIf
     randy=Rnd(0,charAge(char)*10)
     If randy=0 And charFed(char)=4 And charAge(char)<60 And InjuryStatus(char)=0 Then AddEvent(char,38) ;come out of retirement
     randy=Rnd(0,(65-charAge(char))*100)
     If randy=<InjuryStatus(char) And charAge(char)=>30 And charFed(char)=<3 And fedSize(4)<30 And charRank(char)<>1
      AddEvent(char,39) ;retire to manage
     EndIf
    EndIf
   EndIf
   ;50-100: MISC EVENTS
   If charFed(char)=charFed(gamChar)
    ;injury gets worse
    If charManager(char)>0 Then chance=charMedical(charManager(char))*2 Else chance=charToughness(char)
    randy=Rnd(0,chance)
    For count=0 To 5
     If randy=count And charInjured(char,count)>0 Then eVariable(no_events+1)=count : AddEvent(char,50) 
    Next  
    ;injury gets better
    If charManager(char)>0 Then chance=110-charMedical(charManager(char)) Else chance=(110-charToughness(char))*2
    randy=Rnd(0,chance)
    For count=0 To 5
     If randy=count And charInjured(char,count)>1 Then eVariable(no_events+1)=count : AddEvent(char,51) 
    Next
    ;health fluctuation
    randy=Rnd(0,100)
    If randy=0 And InjuryStatus(char)=0 And charHealth(char)>50 Then AddEvent(char,52) ;feeling ill
    If randy=1 And InjuryStatus(char)=0 And charHealth(char)<75 Then AddEvent(char,53) ;feeling good
    ;body changes
    randy=Rnd(0,100)
    If randy=0 And charWeight(char)=<275 Then AddEvent(char,54) ;gain weight
    If randy=1 And charWeight(char)=>125 Then AddEvent(char,55) ;lose weight
    If randy=>2 And randy=<3 And charHeight(char)<24 And charAge(char)=<21 Then AddEvent(char,56) ;grow taller 
   EndIf
   ;reach peak
   chance=(50-charAge(char))*20
   If chance<0 Then chance=0
   randy=Rnd(0,chance) 
   If randy=0 And charFed(char)=<3 And charAge(char)=>30 And charPeaked(char)=0 Then AddEvent(char,57) 
   ;spontaneous stat improvements
   If charFed(char)=charFed(gamChar) Or charFed(char)=4
    If charManager(char)>0 Then chance=(110-charTraining(charManager(char)))*20 Else chance=1200
    randy=Rnd(0,chance)
    If randy=0 And charPopularity(char)<90 Then AddEvent(char,58) ;popularity
    If charFed(char)=<3 And charPeaked(char)=0
     If randy=1 And charPower(char)<90 Then AddEvent(char,59) ;power
     If randy=2 And charReach(char)<90 Then AddEvent(char,60) ;reach
     If randy=3 And charDexterity(char)<90 Then AddEvent(char,61) ;dexterity
     If randy=4 And charAgility(char)<90 Then AddEvent(char,62) ;agility
     If randy=5 And charStamina(char)<90 Then AddEvent(char,63) ;stamina
     If randy=6 And charToughness(char)<90 Then AddEvent(char,64) ;toughness
    EndIf
    If charFed(char)=4
     If randy=1 And charTraining(char)<90 Then AddEvent(char,65) ;training
     If randy=2 And charMedical(char)<90 Then AddEvent(char,66) ;medical
     If randy=3 And charBusiness(char)<90 Then AddEvent(char,67) ;business
     If randy=4 And charInspiration(char)<90 Then AddEvent(char,68) ;inspiration
     If randy=5 And charAttitude(char)<90 Then AddEvent(char,69) ;attitude
     If randy=6 And char=charManager(gamChar) And charHappiness(char)<90 Then AddEvent(char,70) ;happiness
    EndIf
    ;spontaneous stat deteriorations
    If charManager(char)>0 Then chance=charTraining(charManager(char))*20 Else chance=1000
    randy=Rnd(0,chance)
    If randy=0 And charPopularity(char)>60 Then AddEvent(char,71) ;popularity
    If charFed(char)=<3 And charPeaked(char)=0
     If randy=1 And charPower(char)>60 Then AddEvent(char,72) ;power
     If randy=2 And charReach(char)>60 Then AddEvent(char,73) ;reach
     If randy=3 And charDexterity(char)>60 Then AddEvent(char,74) ;dexterity
     If randy=4 And charAgility(char)>60 Then AddEvent(char,75) ;agility
     If randy=5 And charStamina(char)>60 Then AddEvent(char,76) ;stamina
     If randy=6 And charToughness(char)>60 Then AddEvent(char,77) ;toughness
    EndIf
    If charFed(char)=4
     If randy=1 And charTraining(char)>60 Then AddEvent(char,78) ;training
     If randy=2 And charMedical(char)>60 Then AddEvent(char,79) ;medical
     If randy=3 And charBusiness(char)>60 Then AddEvent(char,80) ;business
     If randy=4 And charInspiration(char)>60 Then AddEvent(char,81) ;inspiration
     If randy=5 And charAttitude(char)>60 Then AddEvent(char,82) ;attitude
     If randy=6 And char=charManager(gamChar) And charHappiness(char)>60 Then AddEvent(char,83) ;happiness
    EndIf
   EndIf
   ;sport popularity
   If char=gamChar
    randy=Rnd(0,50)
    If randy=0 Then AddEvent(char,84) ;division improves
    If randy=1 Then AddEvent(char,85) ;division deteriorates
    If randy=2 Then AddEvent(char,86) ;sport improves
    If randy=3 Then AddEvent(char,87) ;sport deteriorates
   EndIf
   ;blamed for injuries
   If gamSchedule(gamDate-1)>0
    v=gamOpponent(gamDate-1)
    If char=gamChar And v>0
     If InjuryStatus(v)>0 Then AddEvent(char,88) ;player blamed for injury 
     If charFed(v)=5 Then AddEvent(char,89) ;player blamed for death
    EndIf
    If v=char And InjuryStatus(gamChar)>0 Then AddEvent(char,88) ;blamed for player's injury 
   EndIf
   ;drug side effects
   If char=gamChar And gamVariable=>3 And gamVariable=<4
    randy=Rnd(0,6)
    If randy=<1 And gamVariable=3 And charWeight(char)=<275 Then AddEvent(char,54) ;gain weight
    If randy=<1 And gamVariable=4 And charWeight(char)=>125 Then AddEvent(char,55) ;lose weight
    If randy=2 And InjuryStatus(char)=0 Then AddEvent(char,90) ;withdrawl symptons
    If randy=3 And charPopularity(char)>0 Then AddEvent(char,91) ;exposed
   EndIf
   ;100-150: SCHEDULING ISSUES
   ;cancel matches
   For date=gamDate To gamDate+4
    If gamSchedule(date)=>1 And gamSchedule(date)=<3 And gamOpponent(date)=char
     If InjuryStatus(char)>0 And date<gamDate+InjuryStatus(char) Then AddEvent(char,100) : gamSchedule(date)=0 : eVariable(no_events)=date
     If charFed(char)=4 And gamSchedule(date)>0 Then AddEvent(char,101) : gamSchedule(date)=0 : eVariable(no_events)=date
     If charFed(char)=5 And gamSchedule(date)>0 Then AddEvent(char,102) : gamSchedule(date)=0 : eVariable(no_events)=date
     randy=Rnd(0,50)
     If randy=0 And gamSchedule(date)>0 Then AddEvent(char,103) : gamSchedule(date)=0 : eVariable(no_events)=date
    EndIf
   Next
   ;lack of exposure damages popularity
   If char=gamChar And charPopularity(char)>50 And gamDate>2
    randy=Rnd(0,2)
    If randy=0 And gamSchedule(gamDate-1)=<0 And gamSchedule(gamDate-2)=<0 Then AddEvent(char,104)
   EndIf
   ;date reminder
   If char=gamChar
    If gamSchedule(gamDate)=4 And gamSchedule(gamDate-1)<>4 And gamOpponent(gamDate)>0 Then AddEvent(gamOpponent(gamDate),107) ;tournament draw
    If gamSchedule(gamDate+1)>0 And gamOpponent(gamDate+1)>0 And gamSchedule(gamDate)<>4 And InjuryStatus(char)=0 Then AddEvent(gamOpponent(gamDate+1),105) ;big night next
    If gamDate=1 Then AddEvent(char,106) ;new year! 
    If gamMission>0 Then AddEvent(char,130+gamMission) ;mission reminder
   EndIf
  EndIf
 Next
 ;FINAL CHECKS (150+)
 ;new booker
 randy=Rnd(0,50)
 If randy=0 Or fedBooker(4)=0 Or charFed(fedBooker(4))<>4
  Repeat
   newbie=Rnd(1,no_chars)
  Until charFed(newbie)=4 And newbie<>fedBooker(4) And newbie<>charManager(gamChar)
  AddEvent(newbie,150)
 EndIf
 ;check indirect changes
 For char=1 To no_chars
  CheckLimits(char)
 Next
 ;nothing to report!
 If no_events=0 Then AddEvent(0,0) 
End Function

;--------------------------------------------------------------------
;//////////////////// ADD AN EVENT TO THE LIST //////////////////////
;--------------------------------------------------------------------
Function AddEvent(char,event)
 If no_events<200 And (charFed(char)=<4 Or char=0)
  ;increment list
  no_events=no_events+1
  eChar(no_events)=char
  eEvent(no_events)=event
  If char>0 Then charEvent(char)=event
  eFoc(no_events)=9
  ;newspaper make-up
  eNewspaper(no_events)=Rnd(1,1)
  If charFed(char)=4 Or (event=>30 And event<50) Or event=>100 
   eBackground(no_events)=Rnd(1,3)
  Else
   eBackground(no_events)=Rnd(4,12)
  EndIf
  eAdvert(no_events,1)=Rnd(1,9)
  Repeat
   eAdvert(no_events,2)=Rnd(1,9)
  Until eAdvert(no_events,2)<>eAdvert(no_events,1)
  ;HEALTH ISSUES
  ;minor injury
  If event=1 Or event=5 Then ApplyInjury(char,Rnd(0,5),1)
  ;major injury
  If event=2 Or event=6 Then ApplyInjury(char,Rnd(0,5),2) 
  ;brain damage!
  If event=3 Or event=7 Then ApplyInjury(char,99,2) 
  ;death
  If event=4 Or event=8 Or event=9 Or event=10 
   MoveChar(char,5)
   gamFatality=char
  EndIf
  ;RANK ISSUES
  ;new champion
  If event=20 Then charNewPopularity(char)=charNewPopularity(char)+1
  ;stripped of rank
  If event=21
   SwitchRank(char,charRank(char)+1)
   charNewPopularity(char)=charNewPopularity(char)-1
  EndIf
  ;tournament winner
  If event=24
   charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),100,1)
   cupSize(cupSlot)=0
  EndIf
  ;CONTRACT ISSUES
  ;renew/end relationship with manager
  If event=33 Then GenerateContract(char)
  If event=34
   eVariable(no_events)=charManager(char)
   charManager(char)=0
   GenerateContract(char)
  EndIf
  ;sign with new manager
  If event=35
   Repeat
    newbie=Rnd(1,no_chars)
   Until charFed(newbie)=4 And newbie<>charManager(char)
   charManager(char)=newbie
   GenerateContract(char)
  EndIf
  ;change division
  If event=36 Then MoveChar(char,charFed(char)+1) : charNewPopularity(char)=charNewPopularity(char)+1
  If event=37 Then MoveChar(char,charFed(char)-1) : charNewPopularity(char)=charNewPopularity(char)-1
  If event=40
   eVariable(no_events)=charFed(char)
   MoveChar(char,GetClass(char))
  EndIf
  ;come out of retirement
  If event=38
   For v=1 To no_chars
    If charManager(v)=char Then charManager(v)=0
   Next
   Repeat
    newbie=Rnd(1,3)
   Until GetClass(char)=<newbie And fedSize(newbie)<optRosterLim
   MoveChar(char,newbie)
   GenerateContract(char)
   charNewPopularity(char)=charNewPopularity(char)+1
  EndIf
  ;retire from boxing
  If event=39
   MoveChar(char,4)
   charManager(char)=0
   GenerateContract(char)
   charNewPopularity(char)=charNewPopularity(char)+1
  EndIf
  ;MISC EVENTS
  ;injury gets worse
  If event=50
   charInjured(char,eVariable(no_events))=charInjured(char,eVariable(no_events))*2
   charNewPower(char)=charNewPower(char)-Rnd(0,1)
   charNewReach(char)=charNewReach(char)-Rnd(0,1)
   charNewDexterity(char)=charNewDexterity(char)-Rnd(0,1)
   charNewAgility(char)=charNewAgility(char)-Rnd(0,1)
   charNewStamina(char)=charNewStamina(char)-Rnd(0,1)
   charNewToughness(char)=charNewToughness(char)-Rnd(0,1)
   charHappiness(charManager(char))=charHappiness(charManager(char))-1
  EndIf
  ;injury gets better
  If event=51
   charInjured(char,eVariable(no_events))=charInjured(char,eVariable(no_events))/2
   charHappiness(charManager(char))=charHappiness(charManager(char))+1
  EndIf
  ;feeling ill/good
  If event=52 Then charNewHealth(char)=charNewHealth(char)/2
  If event=53 Then charNewHealth(char)=100
  ;gain weight
  If event=54
   charWeight(char)=charWeight(char)+25
   charNewPower(char)=charNewPower(char)+1
   charNewReach(char)=charNewReach(char)-1
   charNewDexterity(char)=charNewDexterity(char)-1
   charNewAgility(char)=charNewAgility(char)-1
   charNewStamina(char)=charNewStamina(char)-1
   charNewToughness(char)=charNewToughness(char)+1 
  EndIf
  ;lose weight
  If event=55
   charWeight(char)=charWeight(char)-25
   charNewPower(char)=charNewPower(char)-1
   charNewReach(char)=charNewReach(char)+1
   charNewDexterity(char)=charNewDexterity(char)+1
   charNewAgility(char)=charNewAgility(char)+1
   charNewStamina(char)=charNewStamina(char)+1
   charNewToughness(char)=charNewToughness(char)-1 
  EndIf
  ;grow taller
  If event=56
   charHeight(char)=charHeight(char)+1
   charNewPower(char)=charNewPower(char)+1
   charNewReach(char)=charNewReach(char)+1
   charNewDexterity(char)=charNewDexterity(char)-1
   charNewAgility(char)=charNewAgility(char)-1
   charNewStamina(char)=charNewStamina(char)-1
   charNewToughness(char)=charNewToughness(char)+1 
  EndIf
  ;reached peak
  If event=57 Then charPeaked(char)=charAge(char)
  ;spontaneous stat improvements
  If event=58 Then charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),100,0)
  If event=59 Then charNewPower(char)=charNewPower(char)+PursueValue(charPower(char),100,0) : charWeightChange(char)=charWeightChange(char)+Rnd(1,3)
  If event=60 Then charNewReach(char)=charNewReach(char)+PursueValue(charReach(char),100,0) : charWeightChange(char)=charWeightChange(char)+1
  If event=61 Then charNewDexterity(char)=charNewDexterity(char)+PursueValue(charDexterity(char),100,0) : charWeightChange(char)=charWeightChange(char)-1
  If event=62 Then charNewAgility(char)=charNewAgility(char)+PursueValue(charAgility(char),100,0) : charWeightChange(char)=charWeightChange(char)-Rnd(1,3)
  If event=63 Then charNewStamina(char)=charNewStamina(char)+PursueValue(charStamina(char),100,0) : charWeightChange(char)=charWeightChange(char)-1
  If event=64 Then charNewToughness(char)=charNewToughness(char)+PursueValue(charToughness(char),100,0) : charWeightChange(char)=charWeightChange(char)+1
  If event=65 Then charNewTraining(char)=charNewTraining(char)+PursueValue(charTraining(char),100,0)
  If event=66 Then charNewMedical(char)=charNewMedical(char)+PursueValue(charMedical(char),100,0)
  If event=67 Then charNewBusiness(char)=charNewBusiness(char)+PursueValue(charBusiness(char),100,0)
  If event=68 Then charNewInspiration(char)=charNewInspiration(char)+PursueValue(charInspiration(char),100,0)
  If event=69 Then charNewAttitude(char)=charNewAttitude(char)+PursueValue(charAttitude(char),100,0)
  If event=70 Then charNewHappiness(char)=charNewHappiness(char)+PursueValue(charHappiness(char),100,0)
  ;spontaneous stat deterioration
  If event=71 Then charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),30,0)
  If event=72 Then charNewPower(char)=charNewPower(char)+PursueValue(charPower(char),30,0) : charWeightChange(char)=charWeightChange(char)-Rnd(1,3)
  If event=73 Then charNewReach(char)=charNewReach(char)+PursueValue(charReach(char),30,0) : charWeightChange(char)=charWeightChange(char)-1
  If event=74 Then charNewDexterity(char)=charNewDexterity(char)+PursueValue(charDexterity(char),30,0) : charWeightChange(char)=charWeightChange(char)+1
  If event=75 Then charNewAgility(char)=charNewAgility(char)+PursueValue(charAgility(char),30,0) : charWeightChange(char)=charWeightChange(char)+Rnd(1,3)
  If event=76 Then charNewStamina(char)=charNewStamina(char)+PursueValue(charStamina(char),30,0) : charWeightChange(char)=charWeightChange(char)+1
  If event=77 Then charNewToughness(char)=charNewToughness(char)+PursueValue(charToughness(char),30,0) : charWeightChange(char)=charWeightChange(char)-1
  If event=78 Then charNewTraining(char)=charNewTraining(char)+PursueValue(charTraining(char),30,0)
  If event=79 Then charNewMedical(char)=charNewMedical(char)+PursueValue(charMedical(char),30,0)
  If event=80 Then charNewBusiness(char)=charNewBusiness(char)+PursueValue(charBusiness(char),30,0)
  If event=81 Then charNewInspiration(char)=charNewInspiration(char)+PursueValue(charInspiration(char),30,0)
  If event=82 Then charNewAttitude(char)=charNewAttitude(char)+PursueValue(charAttitude(char),30,0)
  If event=83 Then charNewHappiness(char)=charNewHappiness(char)+PursueValue(charHappiness(char),30,0)
  ;sport popularity
  If event=84
   charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),100,1)
   For v=1 To no_chars
    If char<>v And charFed(v)=charFed(char) Then charPopularity(v)=charPopularity(v)+PursueValue(charPopularity(v),100,1)
   Next
  EndIf
  If event=85
   charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),30,1)
   For v=1 To no_chars
    If char<>v And charFed(v)=charFed(char) Then charPopularity(v)=charPopularity(v)+PursueValue(charPopularity(v),30,1)
   Next
  EndIf
  If event=86
   charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),100,1)
   For v=1 To no_chars
    If char<>v Then charPopularity(v)=charPopularity(v)+PursueValue(charPopularity(v),100,1)
   Next
  EndIf
  If event=87
   charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),30,1)
   For v=1 To no_chars
    If char<>v Then charPopularity(v)=charPopularity(v)+PursueValue(charPopularity(v),30,1)
   Next
  EndIf
  ;blamed for injuries
  If event=88 Or event=89
   If gamOpponent(gamDate-1)=char Then v=gamChar Else v=gamOpponent(gamDate-1)
   limit=1
   If event=89 Then limit=0
   If charPower(v)<50 And charReach(v)<50 And charDexterity(v)<50 And charAgility(v)<50 And charStamina(v)<50 And charToughness(v)<50 Then limit=0
   charNewPopularity(v)=charNewPopularity(v)+PursueValue(charPopularity(char),100,limit)
   charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),30,limit)
   charPopularity(charManager(char))=charPopularity(charManager(char))+PursueValue(charPopularity(charManager(char)),30,limit)
   charHappiness(charManager(char))=charHappiness(charManager(char))+PursueValue(charHappiness(charManager(char)),30,limit)
  EndIf
  ;bad reaction to drugs
  If event=90
   charNewHealth(char)=0
   charInjured(char,0)=1
   charHappiness(charManager(char))=charHappiness(charManager(char))+PursueValue(charHappiness(charManager(char)),30,0)
  EndIf
  ;exposed as drug user
  If event=91
   charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),30,0)
   charHappiness(charManager(char))=charHappiness(charManager(char))+PursueValue(charHappiness(charManager(char)),30,0)
  EndIf
  ;SCHEDULING ISSUES
  ;lack of exposure
  If event=104
   charNewPopularity(char)=charNewPopularity(char)-1
   charHappiness(charManager(char))=charHappiness(charManager(char))-1
  EndIf
  ;UNIVERSE ISSUES
  ;new booker
  If event=150 
   fedBooker(4)=char
   charNewPopularity(char)=charNewPopularity(char)+PursueValue(charNewPopularity(char),100,0)
   charNewHappiness(char)=charNewHappiness(char)+PursueValue(charNewHappiness(char),100,0)
   gamMission=0
  EndIf
  ;PREPARE TO INDICATE CHANGES
  If char>0
   CheckNewValues(char)
   If charNewPopularity(char)<>charPopularity(char) Then eFoc(no_events)=8 
   If charNewToughness(char)<>charToughness(char) Or charNewHappiness(char)<>charHappiness(char) Then eFoc(no_events)=1
   If charNewStamina(char)<>charStamina(char) Or charNewAttitude(char)<>charAttitude(char) Then eFoc(no_events)=1
   If charNewAgility(char)<>charAgility(char) Or charNewInspiration(char)<>charInspiration(char) Then eFoc(no_events)=1
   If charNewDexterity(char)<>charDexterity(char) Or charNewBusiness(char)<>charBusiness(char) Then eFoc(no_events)=1
   If charNewReach(char)<>charReach(char) Or charNewMedical(char)<>charMedical(char) Then eFoc(no_events)=1
   If charNewPower(char)<>charPower(char) Or charNewTraining(char)<>charTraining(char) Then eFoc(no_events)=1
   If charNewHealth(char)<>charHealth(char) Then eFoc(no_events)=1
  EndIf
 EndIf
End Function

;----------------------------------------------------------------------
;/////////////////////// 23. NEWS PROCESS /////////////////////////////
;----------------------------------------------------------------------
Function NewsReports()
;prepare events
FindEvents()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=eFoc(1) : cyc=1
go=0 : gotim=-10 : keytim=0
While go=0
 
 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PROCESS
    gotim=gotim+1
	If gotim>30 
	 ;alter states
	 If eChar(cyc)>0 Then AlterStats(eChar(cyc))
	 ;browse events
	 If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  If keytim=0
	   If foc=9 Then cyc=cyc+1 : foc=eFoc(cyc) : keytim=10 : PlaySound sMenuBrowse : gotim=-10
	   If cyc>no_events Then cyc=no_events : foc=9 : go=1
	  Else
	   If foc<9 And keytim>1 Then keytim=1
	  EndIf
	 EndIf 
	EndIf 
	;paper impact
	If gotim=0 Then PlaySound sPaper
	
 UpdateWorld
 Next 
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(65)  
 ;show profiles
 char=eChar(cyc)
 If char>0 
  If gotim>20 Then HighlightStats(char)
  If gotim>10 Then DrawProfile(char,-1,-1,0)
 EndIf
 ;get context
 g=GetGender(char)
 ;CONSTRUCT NEWSPAPER
 If gotim>0
  ;graphics
  x=rX#(400) : y=rY#(370)
  DrawImage gNewspaper,x,y
  DrawImage gNewsIdentity(eNewspaper(cyc)),x-158,y-165
  DrawImage gNewsAdvert(eAdvert(cyc,1)),x+42,y-165
  DrawImage gNewsAdvert(eAdvert(cyc,2)),x+201,y-165
  DrawImage gNewsScene(eBackground(cyc)),x+146,y+40 
  ;smallprint
  SetFont font(0) : Color 110,110,110
  Text x-268,y-107,"The Nation's #1 Newspaper",0,1
  Text x+40,y-107,DescribeDate$(gamDate,gamYear),1,1
  Text x+235,y-107,"50 Cents",0,1
  ;default message
  SetFont font(3) : Color 0,0,0
  If eEvent(cyc)=0
   headline$="SHADOW BOXING"
   Text x+5,y+150,"Nothing has happened in the world of boxing...",1,1
  EndIf
  ;health issues
  If eEvent(cyc)=1 And IdentifyInjury(char)=0
   headline$="RISKY BUSINESS"
   Text x+5,y+138,charName$(char)+" incurred a minor injury in a recent match",1,1
   Text x+5,y+166,"and will be out of action for the next "+InjuryStatus(char)+" weeks...",1,1
  EndIf
  If eEvent(cyc)=1 And IdentifyInjury(char)>0
   headline$="RISKY BUSINESS"
   Text x+5,y+138,charName$(char)+" incurred a slight "+textInjury$(IdentifyInjury(char))+" injury in a recent",1,1
   Text x+5,y+166,"match and will be suffering with it for the next "+charInjured(char,IdentifyInjury(char))+" weeks...",1,1
  EndIf
  If eEvent(cyc)=2 And IdentifyInjury(char)=0
   headline$="RISKY BUSINESS"
   Text x+5,y+125,charName$(char)+" sustained a serious injury in a recent",1,1
   Text x+5,y+150,"match and will be hospitalized for the next "+InjuryStatus(char)+" weeks.",1,1
   Text x+5,y+175,"Even then, "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
  EndIf
  If eEvent(cyc)=2 And IdentifyInjury(char)>0
   headline$="RISKY BUSINESS"
   Text x+5,y+125,charName$(char)+" sustained a serious "+textInjury$(IdentifyInjury(char))+" injury in a recent",1,1
   Text x+5,y+150,"match and will be suffering with it for the next "+charInjured(char,IdentifyInjury(char))+" weeks.",1,1
   Text x+5,y+175,"Even then, "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
  EndIf
  If eEvent(cyc)=3
   headline$="CASUALTY OF WAR"
   Text x+5,y+125,charName$(char)+" was knocked unconscious in a recent",1,1
   Text x+5,y+150,"match and has been left with severe brain damage!",1,1
   Text x+5,y+175,His$(g)+" boxing career is almost certainly over...",1,1
   ChannelPitch chTheme,40000
  EndIf
  If eEvent(cyc)=4
   headline$="RING OF DEATH"
   Text x+5,y+125,charName$(char)+" failed to regain consciousness after a recent",1,1
   Text x+5,y+150,"match and later died in hospital! The "+charAge(char)+" year old's death",1,1
   Text x+5,y+175,"will once again raise questions about the safety of the sport...",1,1                   
   ChannelPitch chTheme,40000
  EndIf
  If eEvent(cyc)=5 And IdentifyInjury(char)=0
   headline$="BROKEN BONES"
   Text x+5,y+138,charName$(char)+" incurred a minor injury in an accident",1,1
   Text x+5,y+166,"and will be out of action for the next "+InjuryStatus(char)+" weeks...",1,1
  EndIf
  If eEvent(cyc)=5 And IdentifyInjury(char)>0
   headline$="RISKY BUSINESS"
   Text x+5,y+138,charName$(char)+" incurred a slight "+textInjury$(IdentifyInjury(char))+" injury in an",1,1
   Text x+5,y+166,"accident and will be suffering with it for the next "+charInjured(char,IdentifyInjury(char))+" weeks...",1,1
  EndIf
  If eEvent(cyc)=6 And IdentifyInjury(char)=0
   headline$="BROKEN BONES"
   Text x+5,y+125,charName$(char)+" sustained a serious injury in an accident",1,1
   Text x+5,y+150,"and will be hospitalized for the next "+InjuryStatus(char)+" weeks.",1,1
   Text x+5,y+175,"Even then, "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
  EndIf
  If eEvent(cyc)=6 And IdentifyInjury(char)>0
   headline$="BROKEN BONES"
   Text x+5,y+125,charName$(char)+" sustained a serious "+textInjury$(IdentifyInjury(char))+" injury in an",1,1
   Text x+5,y+150,"accident and will be suffering with it for the next "+charInjured(char,IdentifyInjury(char))+" weeks.",1,1
   Text x+5,y+175,"Even then, "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
  EndIf
  If eEvent(cyc)=7
   headline$="BOXER PARALYZED"
   Text x+5,y+125,charName$(char)+" was involved in a horrific accident",1,1
   Text x+5,y+150,"this week and doctors fear "+Lower$(He$(g))+" may never walk again!",1,1
   Text x+5,y+175,His$(g)+" boxing career is almost certainly over...",1,1
   ChannelPitch chTheme,40000
  EndIf
  If eEvent(cyc)=8
   headline$="BOXER KILLED"
   Text x+5,y+125,charName$(char)+" was involved in a horrific accident",1,1
   Text x+5,y+150,"this week and later died in hospital! The "+charAge(char)+" year",1,1
   Text x+5,y+175,"old will be greatly missed by the world of boxing...",1,1                   
   ChannelPitch chTheme,40000
  EndIf
  If eEvent(cyc)=9
   headline$="SUICIDE SHOCK"
   Text x+5,y+125,charName$(char)+" was found dead at "+Lower$(His$(g))+" home last night!",1,1
   Text x+5,y+150,"The troubled "+charAge(char)+" year old is thought to have committed suicide.",1,1
   Text x+5,y+175,His$(g)+" fleeting contribution to boxing will be cherished...",1,1
   ChannelPitch chTheme,40000
  EndIf
  If eEvent(cyc)=10
   headline$="LEGEND PASSES AWAY"
   Text x+5,y+125,charName$(char)+" was found dead at "+Lower$(His$(g))+" home last night!",1,1
   Text x+5,y+150,"At the age of "+charAge(char)+", "+Lower$(He$(g))+" reportedly died of natural causes.",1,1
   Text x+5,y+175,His$(g)+" contribution to boxing will never be forgotten...",1,1
   ChannelPitch chTheme,40000
  EndIf
  If eEvent(cyc)=11
   headline$="ROAD TO RECOVERY"
   Text x+5,y+138,charName$(char)+" has recovered from "+Lower$(His$(g))+" injury",1,1
   Text x+5,y+166,"and should now return to active competition...",1,1
  EndIf
  ;rank issues
  If eEvent(cyc)=20 And charOpponent(char)=0
   If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
   headline$="NEW KING IN TOWN"
   Text x+5,y+138,charName$(char)+" has risen to become the new",1,1
   Text x+5,y+166,"champion of the "+textClass$(charFed(char))+" Division!",1,1
  EndIf
  If eEvent(cyc)=20 And charOpponent(char)>0
   If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
   headline$="NEW KING IN TOWN"
   Text x+5,y+138,charName$(char)+" has become the new "+textClass$(charFed(char))+" Champion",1,1
   Text x+5,y+166,"after defeating "+charName$(charOpponent(char))+" in a recent match!",1,1
  EndIf
  If eEvent(cyc)=21 And charOldRank(char)=1
   headline$="LOOSE BELT"
   Text x+5,y+138,charName$(char)+" has been stripped of the "+textClass$(charFed(char)),1,1
   Text x+5,y+166,"Championship due to being unable to defend it!",1,1
  EndIf
  If eEvent(cyc)=21 And charOldRank(char)>1
   headline$="BROKEN MAN"
   Text x+5,y+138,charName$(char)+" has fallen to #"+charRank(char)+" "+textClass$(charFed(char)),1,1
   Text x+5,y+166,"due to being unable to defend "+Lower$(His$(g))+" rank...",1,1
  EndIf
  If eEvent(cyc)=22
   headline$="ONE TO WATCH"
   Text x+5,y+138,charName$(char)+" has climbed to the rank of #"+charRank(char)+" "+textClass$(charFed(char)),1,1
   Text x+5,y+166,"after defeating "+charName$(charOpponent(char))+" in a recent match...",1,1
  EndIf
  If eEvent(cyc)=23
   headline$="NEW TARGET"
   Text x+5,y+138,charName$(char)+" has fallen to the rank of #"+charRank(char)+" "+textClass$(charFed(char)),1,1
   Text x+5,y+166,"after losing to "+charName$(charOpponent(char))+" in a recent match...",1,1
  EndIf
  If eEvent(cyc)=24
   If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
   headline$="BEST OF THE BEST"
   Text x+5,y+138,charName$(char)+" has won the tournament after",1,1
   Text x+5,y+166,"disposing of "+charName$(charOpponent(char))+" in the final!",1,1
  EndIf
  If eEvent(cyc)=25
   headline$="BLAZE OF GLORY"
   Text x+5,y+138,charName$(char)+" is through to the next round of",1,1
   Text x+5,y+166,"the tournament after defeating "+charName$(charOpponent(char))+"!",1,1
  EndIf
  If eEvent(cyc)=26
   headline$="END OF THE ROAD"
   Text x+5,y+138,charName$(char)+" has crashed out of the",1,1
   Text x+5,y+166,"tournament after losing to "+charName$(charOpponent(char))+"...",1,1
  EndIf
  ;contract issues
  If eEvent(cyc)=31
   headline$="THE END IS NEAR"
   Text x+5,y+138,"Your contract with "+charName$(charManager(char))+" expires next week.",1,1
   Text x+5,y+166,"It may be time to re-evaluate your relationship...",1,1
  EndIf
  If eEvent(cyc)=32
   headline$="THE END OF THE ROAD"
   Text x+5,y+138,"Your contract with "+charName$(charManager(char))+" has expired.",1,1
   Text x+5,y+166,"There'll be a meeting later to discuss your future...",1,1
  EndIf
  If eEvent(cyc)=33
   headline$="THE SAGA CONTINUES"
   Text x+5,y+138,charName$(char)+" has renewed "+Lower$(His$(g))+" contract with "+Lower$(His$(g))+" manager.",1,1
   Text x+5,y+166,charName$(charManager(char))+" will guide "+Lower$(His$(g))+" career for the next "+charContract(char)+" weeks...",1,1 
  EndIf
  If eEvent(cyc)=34
   headline$="THE END OF THE ROAD"
   Text x+5,y+138,charName$(char)+" has parted ways with "+charName$(eVariable(cyc))+" and",1,1
   Text x+5,y+166,"will be managing "+Him$(g)+"self for the forseeable future...",1,1
   ;DrawImage charPhoto(eVariable(cyc)),x+90,y+30 
  EndIf
  If eEvent(cyc)=35
   headline$="DEAL OR NO DEAL" : g2=GetGender(charManager(char))
   Text x+5,y+138,charName$(char)+" has signed a deal with "+charName$(charManager(char))+" and",1,1
   Text x+5,y+166,"will fight under "+Lower$(His$(g2))+" management for the next "+charContract(char)+" weeks...",1,1
  EndIf
  If eEvent(cyc)=36
   headline$="BRAVE NEW WORLD"
   Text x+5,y+138,charName$(char)+" has left the "+textClass$(charFed(char)-1)+" Division",1,1
   Text x+5,y+166,"to try his luck in the "+textClass$(charFed(char))+" Division...",1,1
  EndIf
  If eEvent(cyc)=37
   headline$="BACK TO BASICS"
   Text x+5,y+138,charName$(char)+" has left the "+textClass$(charFed(char)+1)+" Division",1,1
   Text x+5,y+166,"to try his luck in the "+textClass$(charFed(char))+" Division...",1,1
  EndIf
  If eEvent(cyc)=38
   headline$="BLAST FROM THE PAST"
   Text x+5,y+138,"At the age of "+charAge(char)+", "+charName$(char)+" has come out of",1,1
   Text x+5,y+166,"retirement to compete in the "+textClass$(charFed(char))+" Division!",1,1
  EndIf
  If eEvent(cyc)=39
   headline$="MIND OVER MATTER"
   Text x+5,y+138,"At the age of "+charAge(char)+", "+charName$(char)+" has retired",1,1
   Text x+5,y+166,"from active competition to become a manager...",1,1
  EndIf
  If eEvent(cyc)=40
   headline$="SIZE MATTERS"
   Text x+5,y+138,"At "+TranslateWeight(char)+"lbs, "+charName$(char)+" is considered too large to be a",1,1
   Text x+5,y+166,textClass$(eVariable(cyc))+" and will now compete as a "+textClass$(charFed(char))+"...",1,1
  EndIf
  ;misc events
  If eEvent(cyc)=50 And eVariable(cyc)=0
   headline$="HEALTH COMPLICATIONS"
   Text x+5,y+138,charName$(char)+"'s injury seems to have worsened",1,1
   Text x+5,y+166,"and will now take "+charInjured(char,eVariable(cyc))+" weeks to treat...",1,1
  EndIf
  If eEvent(cyc)=50 And eVariable(cyc)>0
   headline$="HEALTH COMPLICATIONS"
   Text x+5,y+138,charName$(char)+"'s "+textInjury$(eVariable(cyc))+" injury has gotten worse",1,1
   Text x+5,y+166,"and won't be better for another "+charInjured(char,eVariable(cyc))+" weeks yet...",1,1
  EndIf
  If eEvent(cyc)=51 And charManager(char)=0 And eVariable(cyc)=0
   headline$="MIRACLE RECOVERY"
   Text x+5,y+138,charName$(char)+"'s injury isn't as bad as first",1,1
   If charInjured(char,eVariable(cyc))=<1 Then Text x+5,y+166,"thought and should be healed by next week!",1,1 
   If charInjured(char,eVariable(cyc))>1 Then Text x+5,y+166,"thought and should heal in just "+charInjured(char,eVariable(cyc))+" weeks!",1,1
  EndIf
  If eEvent(cyc)=51 And charManager(char)=0 And eVariable(cyc)>0
   headline$="MIRACLE RECOVERY"
   Text x+5,y+138,charName$(char)+"'s "+textInjury$(eVariable(cyc))+" injury is healing nicely",1,1
   If charInjured(char,eVariable(cyc))=<1 Then Text x+5,y+166,"and should now be better by next week!",1,1
   If charInjured(char,eVariable(cyc))>1 Then Text x+5,y+166,"and should now be better in just "+charInjured(char,eVariable(cyc))+" weeks!",1,1
  EndIf
  If eEvent(cyc)=51 And charManager(char)>0 And eVariable(cyc)=0
   headline$="HEALING HANDS"
   Text x+5,y+138,"Thanks to "+charName$(charManager(char))+"'s therapy, "+charName$(char),1,1
   If charInjured(char,eVariable(cyc))=<1 Then Text x+5,y+166,"should recover from "+Lower$(His$(g))+" injury by next week!",1,1
   If charInjured(char,eVariable(cyc))>1 Then Text x+5,y+166,"should recover from "+Lower$(His$(g))+" injury in just "+charInjured(char,eVariable(cyc))+" weeks!",1,1
  EndIf
  If eEvent(cyc)=51 And charManager(char)>0 And eVariable(cyc)>0
   headline$="HEALING HANDS"
   Text x+5,y+138,"Thanks to "+charName$(charManager(char))+"'s therapy, "+charName$(char)+" should",1,1
   If charInjured(char,eVariable(cyc))=<1 Then Text x+5,y+166,"now recover from "+Lower$(His$(g))+" "+textInjury$(eVariable(cyc))+" injury by next week!",1,1
   If charInjured(char,eVariable(cyc))>1 Then Text x+5,y+166,"now recover from "+Lower$(His$(g))+" "+textInjury$(eVariable(cyc))+" injury in just "+charInjured(char,eVariable(cyc))+" weeks!",1,1
  EndIf
  If eEvent(cyc)=52
   headline$="HEALTH SCARE"
   Text x+5,y+138,charName$(char)+"'s health has been sapped",1,1
   Text x+5,y+166,"by the symptoms of a mild illness...",1,1
  EndIf
  If eEvent(cyc)=53
   headline$="FIGHTING FIT"
   Text x+5,y+138,charName$(char)+" seems to be feeling great",1,1
   Text x+5,y+166,"today and is in perfect health!",1,1
  EndIf
  If eEvent(cyc)=54
   headline$="LARGER THAN LIFE"
   Text x+5,y+138,charName$(char)+" seems to have gained weight!",1,1
   Text x+5,y+166,"The "+charAge(char)+" year old now weighs in at "+TranslateWeight(char)+"lbs...",1,1 
  EndIf
  If eEvent(cyc)=55
   headline$="SHEDDING THE POUNDS"
   Text x+5,y+138,charName$(char)+" seems to have lost weight!",1,1
   Text x+5,y+166,"The "+charAge(char)+" year old now weighs in at "+TranslateWeight(char)+"lbs...",1,1
  EndIf
  If eEvent(cyc)=56
   headline$="GROWING PAINS"
   Text x+5,y+138,charName$(char)+" seems to have grown taller!",1,1
   Text x+5,y+166,"The "+charAge(char)+" year old now stands at "+GetHeight$(charHeight(char))+"...",1,1
  EndIf
  If eEvent(cyc)=57
   headline$="OVER THE HILL"
   Text x+5,y+138,"At the age of "+charAge(char)+", "+charName$(char)+" has reached",1,1
   Text x+5,y+166,Lower$(His$(g))+" physical peak. "+He$(g)+"'s as good as "+Lower$(He$(g))+"'ll ever be...",1,1
  EndIf
  If eEvent(cyc)=58
   headline$="RISING STAR"
   Text x+5,y+138,charName$(char)+"'s profile has improved considerably",1,1
   Text x+5,y+166,"after being heavily hyped in the press!",1,1
  EndIf
  If eEvent(cyc)=59
   headline$="MOUNTAIN OF MUSCLE"
   Text x+5,y+138,"The power of "+charName$(char)+"'s punches seems",1,1
   Text x+5,y+166,"to have improved considerably in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=60
   headline$="REACH FOR THE SKY"
   Text x+5,y+138,"The reach of "+charName$(char)+"'s punches seems",1,1
   Text x+5,y+166,"to have improved considerably in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=61
   headline$="FAST HANDS"
   Text x+5,y+138,"The speed of "+charName$(char)+"'s punches seems",1,1
   Text x+5,y+166,"to have improved considerably in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=62
   headline$="FANCY FOOTWORK"
   Text x+5,y+138,charName$(char)+"'s footwork seems to have",1,1
   Text x+5,y+166,"improved considerably in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=63
   headline$="MARATHON MAN"
   Text x+5,y+138,charName$(char)+"'s fitness seems to have",1,1
   Text x+5,y+166,"improved considerably in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=64
   headline$="IRON MAN"
   Text x+5,y+138,charName$(char)+"'s ability to absorb punishment seems",1,1
   Text x+5,y+166,"to have improved considerably in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=65
   headline$="PERSONAL TRAINER"
   Text x+5,y+138,charName$(char)+"'s training skills seem to",1,1
   Text x+5,y+166,"have improved considerably in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=66
   headline$="A CUT ABOVE"
   Text x+5,y+138,charName$(char)+"'s medical skills seem to",1,1
   Text x+5,y+166,"have improved considerably in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=67
   headline$="SHOW ME THE MONEY"
   Text x+5,y+138,charName$(char)+"'s business skills seem to",1,1
   Text x+5,y+166,"have improved considerably in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=68
   headline$="CORNER MAN"
   Text x+5,y+138,charName$(char)+"'s impact at ringside seems to",1,1
   Text x+5,y+166,"have improved considerably in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=69
   headline$="NUMBER ONE BOSS"
   Text x+5,y+138,charName$(char)+"'s attitude towards "+Lower$(His$(g))+" clients seems",1,1
   Text x+5,y+166,"to have improved considerably in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=70
   headline$="PERFECT MATCH"
   Text x+5,y+138,charName$(char)+" has been feeling better about",1,1
   Text x+5,y+166,Lower$(His$(g))+" relationship with you in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=71
   headline$="FADING STAR"
   Text x+5,y+138,charName$(char)+"'s profile has suffered considerably",1,1
   Text x+5,y+166,"after being heavily criticized in the press...",1,1
  EndIf
  If eEvent(cyc)=72
   headline$="WEAK AS A KITTEN"
   Text x+5,y+138,"The power of "+charName$(char)+"'s punches seems",1,1
   Text x+5,y+166,"to have deteriorated considerably in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=73
   headline$="CAN'T TOUCH THIS"
   Text x+5,y+138,"The reach of "+charName$(char)+"'s punches seems",1,1
   Text x+5,y+166,"to have deteriorated considerably in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=74
   headline$="SLOW HANDS"
   Text x+5,y+138,"The speed of "+charName$(char)+"'s punches seems",1,1
   Text x+5,y+166,"to have deteriorated considerably in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=75
   headline$="TWO LEFT FEET"
   Text x+5,y+138,charName$(char)+"'s footwork seems to have",1,1
   Text x+5,y+166,"deteriorated considerably in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=76
   headline$="COACH POTATO"
   Text x+5,y+138,charName$(char)+"'s fitness seems to have",1,1
   Text x+5,y+166,"deteriorated considerably in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=77
   headline$="GLASS JAW"
   Text x+5,y+138,charName$(char)+"'s ability to absorb punishment seems",1,1
   Text x+5,y+166,"to have deteriorated considerably in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=78
   headline$="NO PAIN, NO GAIN"
   Text x+5,y+138,charName$(char)+"'s training skills seem to",1,1
   Text x+5,y+166,"have deteriorated considerably in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=79
   headline$="A CUT BELOW"
   Text x+5,y+138,charName$(char)+"'s medical skills seem to",1,1
   Text x+5,y+166,"have deteriorated considerably in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=80
   headline$="BAD CREDIT"
   Text x+5,y+138,charName$(char)+"'s business skills seem to",1,1
   Text x+5,y+166,"have deteriorated considerably in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=81
   headline$="THE NOWHERE MAN"
   Text x+5,y+138,charName$(char)+"'s impact at ringside seems to",1,1
   Text x+5,y+166,"have deteriorated considerably in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=82
   headline$="BOSS FROM HELL"
   Text x+5,y+138,charName$(char)+"'s attitude towards "+Lower$(His$(g))+" clients seems",1,1
   Text x+5,y+166,"to have deteriorated considerably in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=83
   headline$="TROUBLE IN PARADISE"
   Text x+5,y+138,charName$(char)+" has started to resent",1,1
   Text x+5,y+166,"being your manager in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=84
   If eCharged(cyc)=0 Then PlaySound sCrowd(6) : eCharged(cyc)=1
   headline$="THE NEXT BIG THING"
   Text x+5,y+138,textClass$(charFed(char))+" boxing seems to have captured the",1,1
   Text x+5,y+166,"imagination of the public in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=85
   If eCharged(cyc)=0 Then PlaySound sCrowd(3) : eCharged(cyc)=1
   headline$="BARGAIN BRAND"
   Text x+5,y+138,textClass$(charFed(char))+" boxing seems to have lost the",1,1
   Text x+5,y+166,"support of the public in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=86
   If eCharged(cyc)=0 Then PlaySound sCrowd(6) : eCharged(cyc)=1
   headline$="KING OF THE RING"
   Text x+5,y+138,"The sport of boxing seems to have enjoyed",1,1
   Text x+5,y+166,"an upsurge in popularity in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=87
   If eCharged(cyc)=0 Then PlaySound sCrowd(3) : eCharged(cyc)=1
   headline$="SECOND RATE"
   Text x+5,y+138,"The sport of boxing seems to have lost the",1,1
   Text x+5,y+166,"support of the public in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=88
   If eCharged(cyc)=0 Then PlaySound sCrowd(3) : eCharged(cyc)=1
   headline$="CAREER KILLER" 
   If gamOpponent(gamDate-1)=char Then v=gamChar Else v=gamOpponent(gamDate-1)
   Text x+5,y+138,charName$(char)+" has been branded negligent for",1,1
   Text x+5,y+166,"injuring "+charName$(v)+" in their recent match!",1,1
  EndIf
  If eEvent(cyc)=89
   If eCharged(cyc)=0 Then PlaySound sCrowd(3) : eCharged(cyc)=1
   headline$="IN COLD BLOOD" 
   If gamOpponent(gamDate-1)=char Then v=gamChar Else v=gamOpponent(gamDate-1)
   Text x+5,y+138,"The press have blamed "+charName$(char)+" for",1,1
   Text x+5,y+166,"causing "+charName$(v)+"'s recent death!",1,1
  EndIf 
  If eEvent(cyc)=90
   headline$="THE DRUGS DON'T WORK" 
   Text x+5,y+138,charName$(char)+" has developed a dependency on",1,1
   Text x+5,y+166,"drugs and is suffering from withdrawl symptoms!",1,1
   ChannelPitch chTheme,40000
  EndIf 
  If eEvent(cyc)=91
   If eCharged(cyc)=0 Then PlaySound sCrowd(3) : eCharged(cyc)=1
   headline$="BAD HABIT" 
   Text x+5,y+138,charName$(char)+" has lost the support of the",1,1
   Text x+5,y+166,"public after being exposed as a drug user!",1,1
   ChannelPitch chTheme,40000
  EndIf 
  ;scheduling issues
  If eEvent(cyc)=100
   headline$="CHANGE OF PLAN"
   Text x+5,y+138,charName$(char)+"'s injury has forced "+Him$(g)+" to cancel",1,1
   Text x+5,y+166,Lower$(His$(g))+" match with you on the "+DescribeDate$(eVariable(cyc),0)+"...",1,1
  EndIf
  If eEvent(cyc)=101
   headline$="CHANGE OF PLAN"
   Text x+5,y+138,charName$(char)+"'s retirement means that your match",1,1
   Text x+5,y+166,"on the "+DescribeDate$(eVariable(cyc),0)+" will no longer go ahead...",1,1
  EndIf
  If eEvent(cyc)=102
   headline$="CHANGE OF PLAN"
   Text x+5,y+138,charName$(char)+"'s death means that your match",1,1
   Text x+5,y+166,"on the "+DescribeDate$(eVariable(cyc),0)+" will no longer go ahead...",1,1
  EndIf
  If eEvent(cyc)=103
   headline$="CHANGE OF PLAN"
   Text x+5,y+138,"Your match against "+charName$(char)+" on the",1,1
   Text x+5,y+166,DescribeDate$(eVariable(cyc),0)+" has been cancelled...",1,1
  EndIf
  If eEvent(cyc)=104
   headline$="KEEPING UP APPEARANCES"
   Text x+5,y+138,charName$(char)+"'s profile has suffered due",1,1
   Text x+5,y+166,"to a lack of exposure in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=105
   headline$="CALM BEFORE THE STORM"
   Text x+5,y+138,"You've got a fight against "+charName$(gamOpponent(gamDate+1)),1,1
   Text x+5,y+166,"next week. Remember to prepare for it...",1,1
  EndIf
  If eEvent(cyc)=106
   If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
   headline$="HAPPY NEW YEAR!"
   Text x+5,y+138,"A new year is upon us! You are now "+charAge(char)+" years old",1,1
   Text x+5,y+166,"and have been in the boxing business for "+gamExperience+" weeks...",1,1
  EndIf
  If eEvent(cyc)=107
   headline$="LUCK OF THE DRAW"
   Text x+5,y+138,"You've been drawn against the #"+charRank(char)+" "+textClass$(charFed(char))+",",1,1
   Text x+5,y+166,charName$(char)+", in the first round of the cup!",1,1
  EndIf
  ;mission reminders
  If eEvent(cyc)=131
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to increase your",1,1
   Text x+5,y+166,"power to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)+"!",1,1
  EndIf
  If eEvent(cyc)=132
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to increase your",1,1
   Text x+5,y+166,"reach to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)+"!",1,1
  EndIf
  If eEvent(cyc)=133
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to increase your",1,1
   Text x+5,y+166,"dexterity to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)+"!",1,1
  EndIf
  If eEvent(cyc)=134
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to increase your",1,1
   Text x+5,y+166,"agility to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)+"!",1,1
  EndIf
  If eEvent(cyc)=135
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to increase your",1,1
   Text x+5,y+166,"stamina to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)+"!",1,1
  EndIf
  If eEvent(cyc)=136
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to increase your",1,1
   Text x+5,y+166,"toughness to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)+"!",1,1
  EndIf
  If eEvent(cyc)=137
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to increase your",1,1
   Text x+5,y+166,"popularity to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)+"!",1,1
  EndIf
  If eEvent(cyc)=138
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to improve your",1,1
   Text x+5,y+166,"win rate beyond "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)+"!",1,1
  EndIf
  If eEvent(cyc)=139
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to amass a",1,1
   Text x+5,y+166,"fortune of $"+GetFigure$(gamTarget)+" by the "+DescribeDate$(gamDeadline,0)+"!",1,1
  EndIf
  If eEvent(cyc)=140
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to get",1,1
   Text x+5,y+166,"out of debt by the "+DescribeDate$(gamDeadline,0)+"!",1,1
  EndIf
  If eEvent(cyc)=141 Or eEvent(cyc)=142
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to get your weight",1,1
   Text x+5,y+166,"below "+gamTarget+"lbs by the "+DescribeDate$(gamDeadline,0)+"!",1,1
  EndIf
  If eEvent(cyc)=143 Or eEvent(cyc)=144
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to get your weight",1,1
   Text x+5,y+166,"above "+gamTarget+"lbs by the "+DescribeDate$(gamDeadline,0)+"!",1,1
  EndIf
  If eEvent(cyc)=145
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to get off the bottom",1,1
   Text x+5,y+166,"of the rankings by the "+DescribeDate$(gamDeadline,0)+"!",1,1
  EndIf
  ;industry issues
  If eEvent(cyc)=150
   If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
   headline$="NEW KING IN TOWN"
   Text x+5,y+138,charName$(char)+" has been appointed as the new",1,1
   Text x+5,y+166,"boss of the Boxing Entertainment Commission!",1,1
  EndIf
  ;display headline
  SetFont font(6) : Color 0,0,0
  Text x+5,y-63,headline$,1,1
  ;photo display
  If char>0
   If charManager(char)>0 Then DrawImage charPhoto(charManager(char)),x+115,y+32
   DrawImage charPhoto(char),x+145,y+34
  EndIf
  ;prompt
  If foc=9 And gotim>20
   SetFont font(1)
   Outline(">>> PRESS ANY COMMAND TO PROCEED >>>",x,y+210,100,100,100,255,255,255)
  EndIf
 EndIf
 ;cursor
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
PlaySound sMenuGo 
FreeTimer timer
Loader("Please Wait","Finding Meetings")
gamVariable=0
RiskPreMeetings()
Loader("Please Wait","Saving Progress")
SaveUniverse()
SaveProgress(slot)
SaveWorld(slot)
SaveChars(slot)
If screen<>25 And screen<>50
 gamScroll=-((GetMonth(gamDate)-1)*125)
 screen=20
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------------ 21. AFTERMATH ---------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Aftermath()
;restore photo
gPressPhoto=LoadImage("Graphics/Articles/Photo.bmp")
MaskImage gPressPhoto,255,0,255
;translate health (for all)
For cyc=1 To no_plays
 char=pChar(cyc)
 charOldRank(char)=charRank(char)  
 charOldHealth(char)=charHealth(char)
 charHealth(char)=Int(GetPercent#(pHealth(cyc),optLength*5000))
 For count=0 To 5
  charOldInjured(char,count)=charInjured(char,count)
  If cyc>2 And pInjured(cyc,count)>0
   charHealth(char)=0
   If charInjured(char,count)=0 Then charInjured(char,count)=Rnd(1,4)
  EndIf 
 Next
 If (pRole(cyc)=0 Or pRole(cyc)=2) And screenAgenda<>10 And screenAgenda<>12
  charMatches(char)=charMatches(char)+1
  If pTeam(cyc)=matchWinner Then charWins(char)=charWins(char)+1
  If pRole(cyc)=0
   charHistory(pChar(cyc),pChar(pRival(cyc)))=1
   If matchWinner>0 And matchWinner=cyc Then charHistory(pChar(cyc),pChar(pRival(cyc)))=2
   If matchWinner>0 And matchWinner<>cyc Then charHistory(pChar(cyc),pChar(pRival(cyc)))=-1
  EndIf
 EndIf
Next
;find stat changes (for participants)
For cyc=1 To 2
 ;reset values
 newChamp=0
 eCharged(cyc)=0
 char=pChar(cyc)
 v=pChar(pRival(cyc))
 charEvent(char)=0
 ResetOldValues(char)
 ResetNewValues(char)
 ;boost health
 If charManager(char)>0 Then healer=(charStamina(char)+(charMedical(charManager(char))*2))/3 Else healer=charStamina(char)
 charNewHealth(char)=charNewHealth(char)+Rnd(healer/10,healer/5)
 If FindInjury(cyc)>0 Then charNewHealth(char)=0
 If screenAgenda=12 And matchWinner>0 And matchWinner<>cyc Then charNewHealth(char)=0
 If charNewHealth(char)>charOldHealth(char) Then charNewHealth(char)=charOldHealth(char) 
 If screenAgenda=10 And charNewHealth(char)>charOldHealth(char)-25 Then charNewHealth(char)=charOldHealth(char)-25
 ;spontaneous developments
 If matchRound>1 Or (matchRounds>0 And matchRound=matchRounds) Or (matchRounds=0 And matchMins=>optLength)
  ;stat fluctuation
  randy=Rnd(0,2) : level=Rnd(1,6)
  If screenAgenda=10 Then level=Rnd(2,5)
  If randy=<0 Then charNewPower(char)=charNewPower(char)+PursueValue(charPower(char),statLevel(level),1)
  randy=Rnd(0,2) : level=Rnd(1,6)
  If screenAgenda=10 Then level=Rnd(2,5)
  If randy=<0 Then charNewReach(char)=charNewReach(char)+PursueValue(charReach(char),statLevel(level),1)
  randy=Rnd(0,2) : level=Rnd(1,6)
  If screenAgenda=10 Then level=Rnd(2,5)
  If randy=<0 Then charNewDexterity(char)=charNewDexterity(char)+PursueValue(charDexterity(char),statLevel(level),1)
  randy=Rnd(0,2) : level=Rnd(1,6)
  If screenAgenda=10 Then level=Rnd(2,5)
  If randy=<0 Then charNewAgility(char)=charNewAgility(char)+PursueValue(charAgility(char),statLevel(level),1)
  randy=Rnd(0,2) : level=Rnd(1,6)
  If screenAgenda=10 Then level=Rnd(2,5)
  If randy=<0 Then charNewStamina(char)=charNewStamina(char)+PursueValue(charStamina(char),statLevel(level),1)
  randy=Rnd(0,2) : level=Rnd(1,6)
  If screenAgenda=10 Then level=Rnd(2,5)
  If randy=<0 Then charNewToughness(char)=charNewToughness(char)+PursueValue(charToughness(char),statLevel(level),1)
  ;limit changes if old
  If charPeaked(char)>0
   If charNewPower(char)>charOldPower(char) Then charNewPower(char)=charOldPower(char)
   If charNewReach(char)>charOldReach(char) Then charNewReach(char)=charOldReach(char)
   If charNewDexterity(char)>charOldDexterity(char) Then charNewDexterity(char)=charOldDexterity(char)
   If charNewAgility(char)>charOldAgility(char) Then charNewAgility(char)=charOldAgility(char)
   If charNewStamina(char)>charOldStamina(char) Then charNewStamina(char)=charOldStamina(char)
   If charNewToughness(char)>charOldToughness(char) Then charNewToughness(char)=charOldToughness(char)  
  EndIf
  ;describe changes for sparring
  If charNewPower(char)<charOldPower(char) Then charEvent(char)=1
  If charNewReach(char)<charOldReach(char) Then charEvent(char)=2
  If charNewDexterity(char)<charOldDexterity(char) Then charEvent(char)=3
  If charNewAgility(char)<charOldAgility(char) Then charEvent(char)=4
  If charNewStamina(char)<charOldStamina(char) Then charEvent(char)=5
  If charNewToughness(char)<charOldToughness(char) Then charEvent(char)=6
  If charNewPower(char)>charOldPower(char) Then charEvent(char)=11
  If charNewReach(char)>charOldReach(char) Then charEvent(char)=12
  If charNewDexterity(char)>charOldDexterity(char) Then charEvent(char)=13
  If charNewAgility(char)>charOldAgility(char) Then charEvent(char)=14
  If charNewStamina(char)>charOldStamina(char) Then charEvent(char)=15
  If charNewToughness(char)>charOldToughness(char) Then charEvent(char)=16
 EndIf
 ;winning effects 
 If screenAgenda<>10 And matchWinner>0 And matchWinner=cyc
  level=Rnd(0,1) : charEvent(char)=1
  If screenAgenda=12 Or SuperiorRank(v,char,1) Then level=1
  If screenAgenda<>12
   If matchWinStyle=3 Then charEvent(char)=4 : level=level+Rnd(0,1) ;KO bonus
   If (charFed(char)=charFed(v) And charOldRank(char)<charOldRank(v)) Or charFed(v)<charFed(char) Or charFed(v)=4 ;rank defence
    charEvent(char)=2
    If charOldRank(char)=1 And screenAgenda<>11 Then level=level+Rnd(0,1)
   EndIf
   If gamSchedule(gamDate)=3 Or (gamSchedule(gamDate)=4 And cupFoc(cupSlot)=1) Then charEvent(char)=5 : level=level+Rnd(0,1) ;PPV bonus
   If screenAgenda<>11 And charOldRank(v)=1 And (charOldRank(char)<>1 Or charFed(char)<charFed(v)) And charFed(v)=<3 And GetClass(char)=<charFed(v) ;title win
    If charFed(char)<>charFed(v) Then MoveChar(char,charFed(v))
    JumpToRank(char,charOldRank(v))
    charEvent(char)=3 : newChamp=1 : level=level+1
   Else
    If charOldRank(char)>2 And SuperiorRank(v,char,1) ;rank gain
     SwitchRank(char,charOldRank(char)-1)
     charEvent(char)=3 : level=level+Rnd(0,1)
    EndIf
   EndIf
   If FindUnderdog(char,v)>0 And matchWinStyle=>1 And matchWinStyle=<3 Then charEvent(char)=6 : level=level+Rnd(0,1) ;underdog bonus
   If FindSquash()>0 Then charEvent(char)=7 : level=level+Rnd(0,1) ;squash bonus
  EndIf
  If newChamp=1 ;confirm new champion
   charEvent(char)=9
   If char=gamChar Then gamTitles=gamTitles+1 : fedLocked(charFed(gamChar))=0
  EndIf
  If screenAgenda=11 ;tournament win
   charEvent(char)=9 
   If cupFoc(cupSlot)=1
    level=level+1
    If char=gamChar Then gamTitles=gamTitles+1
    cupSize(cupSlot)=0
   EndIf
  EndIf
  If level>0
   charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),100,level)
   charHappiness(charManager(char))=charHappiness(charManager(char))+PursueValue(charHappiness(charManager(char)),100,level)
  EndIf
 EndIf
 ;losing effects
 If screenAgenda<>10 And matchWinner>0 And matchWinner<>cyc
  level=Rnd(0,1) : charEvent(char)=10
  If screenAgenda=12 Or SuperiorRank(char,v,1) Then level=1
  If screenAgenda<>12
   If matchWinStyle=3 Then charEvent(char)=12 : level=level+1 ;KO penalty
   If charOldRank(char)<fedSize(charFed(char))
    If charFed(char)=>charFed(v) Or charFed(v)=4 ;rank loss
     SwitchRank(char,charOldRank(char)+1)
     charEvent(char)=11 : level=level+Rnd(0,1)
     If charOldRank(char)=1 Then level=level+1
    EndIf
   EndIf
   If gamSchedule(gamDate)=3 Or (gamSchedule(gamDate)=4 And cupFoc(cupSlot)=1) Then charEvent(char)=13 : level=level+1 ;PPV penalty
   If FindUnderdog(v,char)>0 And matchWinStyle=>1 And matchWinStyle=<3 Then charEvent(char)=14 : level=level+1 ;underdog penalty
   If FindSquash()>0 Then charEvent(char)=15 : level=level+1 ;squash penalty
   If charPopularity(char)=<50
    level=1
    If charEvent(char)<>11 Then charEvent(char)=0
   EndIf
  EndIf
  If level>0
   charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),50,level)
   charHappiness(charManager(char))=charHappiness(charManager(char))+PursueValue(charHappiness(charManager(char)),30,level)
  EndIf
 EndIf
 ;positive draw / admirable defeat
 If screenAgenda<>10 And screenAgenda<>12 And FindUnderdog(char,v)>0
  If matchWinner=0 Then charNewPopularity(char)=charNewPopularity(char)+1 : charEvent(char)=8
  If matchWinner=pRival(cyc) And matchWinStyle=1 Then charNewPopularity(char)=charPopularity(char)+1 : charEvent(char)=8
 EndIf
 ;negative draw / meaningless win
 If screenAgenda<>10 And screenAgenda<>12 And FindUnderdog(v,char)>0 And charPopularity(char)>50
  If matchWinner=0 Then charNewPopularity(char)=charNewPopularity(char)-1 : charEvent(char)=16 
  If matchWinner=cyc And matchWinStyle=1 Then charNewPopularity(char)=charPopularity(char)-1 : charEvent(char)=16
 EndIf
 ;nullify if no changes
 If screenAgenda<>10 And charNewPopularity(char)=charOldPopularity(char)
  If charEvent(char)=1 Or (charEvent(char)=>4 And charEvent(char)=<8) Then charEvent(char)=0
  If charEvent(char)=11 Or (charEvent(char)=>12 And charEvent(char)=<16)Then charEvent(char)=0
 EndIf
 ;glass ceiling 
 If charNewPopularity(char)>charOldPopularity(char)
  If charFed(char)=1 And charNewPopularity(char)>80 Then charNewPopularity(char)=80
  If charFed(char)=2 And charNewPopularity(char)>85 Then charNewPopularity(char)=85 
  If charNewPopularity(char)<charOldPopularity(char) Then charNewPopularity(char)=charOldPopularity(char)
  If charNewPopularity(char)=charOldPopularity(char)
   If charEvent(char)=1 Or (charEvent(char)=>4 And charEvent(char)=<8) Then charEvent(char)=-1
  EndIf
 EndIf
 ;credit for tournament final
 If screenAgenda=11 And cupFoc(cupSlot)=1 And matchWinner>0 And matchWinner<>cyc
  charNewPopularity(char)=charPopularity(char)+Rnd(0,1)
  charEvent(char)=17
 EndIf
 ;spontaneous injuries (20-30)
 If pScar(cyc,1)>0
  randy=Rnd(0,20/pScar(cyc,1))
  If randy=0 Then charEvent(char)=20 ;stitches
 EndIf
 If pConcussed(cyc)>0
  randy=Rnd(0,10)
  If randy=<5 Then charEvent(char)=21 ;mild concussion
  If randy=>6 And randy=<8 Then charEvent(char)=22 ;severe concussion
  If randy=9 Then charEvent(char)=23 ;vegetable!
  If randy=10 And fedSize(5)<optRosterLim Then charEvent(char)=24 ;dead! 
 EndIf 
 ;legitimate injuries (30-50)
 For count=0 To 5
  If pInjured(cyc,count)>0 And charInjured(char,count)=0 
   charEvent(char)=30+count ;mild injury (30-35)
   randy=Rnd(0,10)
   If randy=<1 Then charEvent(char)=36+count ;bad injury (36-41)
   If randy=2 Then charEvent(char)=42 ;false alarm
  EndIf
 Next
 ;apply injuries
 If charEvent(char)=20 ;stitches
  charInjured(char,5)=1 : charNewHealth(char)=0
  charNewToughness(char)=charNewToughness(char)-1
 EndIf
 If charEvent(char)=21 Or charEvent(char)=30 Then ApplyInjury(char,0,1) ;minor generic injury
 If charEvent(char)=31 Then ApplyInjury(char,1,1) ;minor left hand injury
 If charEvent(char)=32 Then ApplyInjury(char,2,1) ;minor right hand injury
 If charEvent(char)=33 Then ApplyInjury(char,3,1) ;minor rib injury
 If charEvent(char)=34 Then ApplyInjury(char,4,1) ;minor leg injury
 If charEvent(char)=35 Then ApplyInjury(char,5,1) ;minor head injury 
 If charEvent(char)=22 Or charEvent(char)=36 Then ApplyInjury(char,0,2) ;major generic injury
 If charEvent(char)=37 Then ApplyInjury(char,1,2) ;major left hand injury
 If charEvent(char)=38 Then ApplyInjury(char,2,2) ;major right hand injury  
 If charEvent(char)=39 Then ApplyInjury(char,3,2) ;major rib injury
 If charEvent(char)=40 Then ApplyInjury(char,4,2) ;major leg injury
 If charEvent(char)=41 Then ApplyInjury(char,5,2) ;major head injury  
 If charEvent(char)=23 Then ApplyInjury(char,99,2) ;brain damage!
 ;limit changes
 CheckNewValues(char)
Next
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=9 : cyc=0
go=0 : gotim=-30 : keytim=10
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PROCESS
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;find next subject
	 If cyc=0 Or KeyDown(1) Or ButtonPressed() Or MouseDown(1)
	  If foc=9 And cyc<2 
	   PlaySound sMenuSelect : keytim=30 : gotim=0
	   cyc=cyc+1 : foc=1
	  EndIf
	  If foc=9 And cyc=2 Then go=1
	 EndIf
	 ;administer changes
	 If cyc=>1 And cyc=<2
	  AlterStats(pChar(cyc))
	  If keytim>2 And foc=<8
	   If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1) Then keytim=2 ;speed up
	  EndIf
	 EndIf
	EndIf	
	;effects
	If gotim=-10 Then PlaySound sPaper
	If gotim=-5 Then PlaySound sCrowd(4) 
	
 UpdateWorld
 Next 
 RenderWorld 1

 ;DISPLAY
 TileImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(65) 
 ;show profiles
 If cyc=>1 And cyc=<2 And gotim>0
  If gotim>10 Then HighlightStats(pChar(cyc)) 
  DrawProfile(pChar(cyc),-1,-1,0)
 EndIf
 ;MAGAZINE ARTICLE
 If gotim>-10
  x=rX#(400) : y=rY#(390)
  ;images
  DrawImage gMagazine,x,y
  DrawImage gPressPhoto,x-123,y-5
  Color 100,100,100
  Rect x-254,y-72,262,134,0
  Rect x-255,y-73,264,136,0
  Color 0,0,0
  Rect x-251,y-69,256,127,0
  ;smallprint
  SetFont font(0) : Color 100,100,100
  Text x-270,y-208,"Punch Line Magazine",0,1
  Text x,y-208,DescribeDate$(gamDate,gamYear),1,1 
  Text x+210,y-208,"comments@punchline.com",1,1
  ;intro
  SetFont font(1) : Color 70,70,70
  If screenAgenda=10 
   Text x+135,y-50,"All the latest developments from the",1,1
   Text x+135,y-33,"sparring session that took place on",1,1
   Text x+135,y-16,"the "+DescribeDate$(gamDate,gamYear)+":",1,1
  EndIf
  If screenAgenda=12 
   Text x+135,y-50,"All the latest gossip from the",1,1
   Text x+135,y-33,"fight that erupted backstage on",1,1
   Text x+135,y-16,"the "+DescribeDate$(gamDate,gamYear)+":",1,1
  EndIf
  If screenAgenda<>10 And screenAgenda<>12
   If gamSchedule(gamDate)=>1 And gamSchedule(gamDate)=<2
    Text x+135,y-50,"All the latest boxing action from",1,1
    Text x+135,y-33,"the "+textClass$(charFed(gamChar))+" Division on the",1,1
    Text x+135,y-16,DescribeDate$(gamDate,gamYear)+":",1,1
   EndIf
   If gamSchedule(gamDate)=3
    Text x+135,y-50,"All the latest boxing action from the",1,1
    Text x+135,y-33,"pay-per-view event that was held on",1,1
    Text x+135,y-16,"the "+DescribeDate$(gamDate,gamYear)+":",1,1
   EndIf
   If gamSchedule(gamDate)=4
    Text x+135,y-50,"All the latest results from the",1,1
    Text x+135,y-33,"tournament that took place on",1,1
    Text x+135,y-16,"the "+DescribeDate$(gamDate,gamYear)+":",1,1
   EndIf
  EndIf
  ;result
  SetFont font(1) : Color 70,70,70
  timing$=" in the "+textNumber$(matchRound)+" round"
  If matchRounds=0 And matchMins=0 Then timing$=" after "+matchSecs+" seconds"
  If matchRounds=0 And matchMins>0 Then timing$=" after "+matchMins+" minutes" 
  If matchWinner>0
   If screenAgenda=10 And matchWinStyle=0
    Text x+135,y+20,charName$(gamChar)+" brought the session",1,1
    Text x+135,y+37,"to a close"+timing$+"...",1,1
   EndIf
   If screenAgenda<>10 And matchWinStyle=0
    Text x+135,y+20,charName$(pChar(pRival(matchWinner)))+" conceded defeat to",1,1
    Text x+135,y+37,charName$(pChar(matchWinner))+""+timing$+"...",1,1
   EndIf
   If matchWinStyle=1
    Text x+135,y+20,charName$(pChar(matchWinner))+" defeated "+charName$(pChar(pRival(matchWinner))),1,1
    Text x+135,y+37,"by "+matchScore(matchWinner,0)+" points to "+matchScore(pRival(matchWinner),0)+" after "+matchRounds+" rounds...",1,1
   EndIf
   If matchWinStyle=2 And matchCriteria=0
    Text x+135,y+20,charName$(pChar(matchWinner))+" knocked down",1,1
    Text x+135,y+37,charName$(pChar(pRival(matchWinner)))+""+timing$+"...",1,1
   EndIf
   If matchWinStyle=2 And matchCriteria>0
    Text x+135,y+20,charName$(pChar(matchWinner))+" defeated "+charName$(pChar(pRival(matchWinner))),1,1
    Text x+135,y+37,"by technical knock-out"+timing$+"...",1,1
   EndIf
   If matchWinStyle=3
    Text x+135,y+20,charName$(pChar(matchWinner))+" knocked out",1,1
    Text x+135,y+37,charName$(pChar(pRival(matchWinner)))+""+timing$+"...",1,1
   EndIf
   If matchWinStyle=4
    Text x+135,y+20,charName$(pChar(pRival(matchWinner)))+" lost to "+charName$(pChar(matchWinner)),1,1
    Text x+135,y+37,"by disqualification"+timing$+"...",1,1
   EndIf
  Else
   If screenAgenda=10 And matchWinStyle=0
    Text x+135,y+20,charName$(gamChar)+" brought the session",1,1
    Text x+135,y+37,"to a close"+timing$+"...",1,1
   EndIf
   If screenAgenda<>10 And matchWinStyle=0
    Text x+135,y+20,charName$(pChar(1))+" and "+charName$(pChar(2)),1,1
    Text x+135,y+37,"cancelled their match"+timing$+"...",1,1
   EndIf
   If matchWinStyle=1
    Text x+135,y+20,charName$(pChar(1))+" and "+charName$(pChar(2))+" tied",1,1
    Text x+135,y+37,"on "+matchScore(1,0)+" points after "+matchRounds+" rounds...",1,1
   EndIf
   If matchWinStyle=2 Or matchWinStyle=3
    Text x+135,y+20,charName$(pChar(1))+" and "+charName$(pChar(2))+" knocked",1,1
    Text x+135,y+37,"each other out"+timing$+"!",1,1
   EndIf
   If matchWinStyle=4
    Text x+135,y+20,charName$(pChar(1))+" and "+charName$(pChar(2))+" were",1,1
    Text x+135,y+37,"both disqualified"+timing$+"...",1,1
   EndIf
  EndIf
  ;REPORTS
  If foc=9 And cyc=>1 And cyc=<2
   char=pChar(cyc)
   g=GetGender(char)
   SetFont font(3) : Color 0,0,0
   ;standard result descriptions
   If charEvent(char)=0
    Text x+20,y+105,charName$(char)+"'s status hasn't been affected",1,1
    Text x+20,y+133,"by the result of that match...",1,1
   EndIf
   ;sparring developments
   ;win descriptions
   If screenAgenda=10
    If charEvent(char)=1
     Text x+20,y+105,charName$(char)+"'s power has fallen to",1,1
     Text x+20,y+133,charPower(char)+"% after that sparring session...",1,1
    EndIf
    If charEvent(char)=2
     Text x+20,y+105,charName$(char)+"'s reach has fallen to",1,1
     Text x+20,y+133,charReach(char)+"% after that sparring session...",1,1
    EndIf
    If charEvent(char)=3
     Text x+20,y+105,charName$(char)+"'s dexterity has fallen to",1,1
     Text x+20,y+133,charDexterity(char)+"% after that sparring session...",1,1
    EndIf
    If charEvent(char)=4
     Text x+20,y+105,charName$(char)+"'s agility has fallen to",1,1
     Text x+20,y+133,charAgility(char)+"% after that sparring session...",1,1
    EndIf
    If charEvent(char)=5
     Text x+20,y+105,charName$(char)+"'s stamina has fallen to",1,1
     Text x+20,y+133,charStamina(char)+"% after that sparring session...",1,1
    EndIf
    If charEvent(char)=6
     Text x+20,y+105,charName$(char)+"'s toughness has fallen to",1,1
     Text x+20,y+133,charToughness(char)+"% after that sparring session...",1,1
    EndIf
    If charEvent(char)=11
     Text x+20,y+105,charName$(char)+"'s power has improved to",1,1
     Text x+20,y+133,charPower(char)+"% after that sparring session!",1,1
    EndIf
    If charEvent(char)=12
     Text x+20,y+105,charName$(char)+"'s reach has improved to",1,1
     Text x+20,y+133,charReach(char)+"% after that sparring session!",1,1
    EndIf
    If charEvent(char)=13
     Text x+20,y+105,charName$(char)+"'s dexterity has improved to",1,1
     Text x+20,y+133,charDexterity(char)+"% after that sparring session!",1,1
    EndIf
    If charEvent(char)=14
     Text x+20,y+105,charName$(char)+"'s agility has improved to",1,1
     Text x+20,y+133,charAgility(char)+"% after that sparring session!",1,1
    EndIf
    If charEvent(char)=15
     Text x+20,y+105,charName$(char)+"'s stamina has improved to",1,1
     Text x+20,y+133,charStamina(char)+"% after that sparring session!",1,1
    EndIf
    If charEvent(char)=16
     Text x+20,y+105,charName$(char)+"'s toughness has improved to",1,1
     Text x+20,y+133,charToughness(char)+"% after that sparring session!",1,1
    EndIf
   EndIf
   ;win descriptions
   If screenAgenda<>10
    If charEvent(char)=-1
     Text x+20,y+105,charName$(char)+" has reached the limit of",1,1
     Text x+20,y+133,"the "+textClass$(charFed(char))+" Division's popularity...",1,1
    EndIf
    If charEvent(char)=1
     Text x+20,y+105,charName$(char)+"'s profile has improved by being",1,1
     Text x+20,y+133,"the winning participant in that fight...",1,1
    EndIf
    If charEvent(char)=2
     If charRank(char)=1
      Text x+20,y+105,charName$(char)+" remains the "+textClass$(charFed(char))+" Champion",1,1
      Text x+20,y+133,"after defending "+Lower$(His$(g))+" title in that match...",1,1
     Else
      Text x+20,y+105,charName$(char)+" remains the #"+charRank(char)+" "+textClass$(charFed(char)),1,1
      Text x+20,y+133,"after defending "+Lower$(His$(g))+" rank in that match...",1,1
     EndIf
    EndIf
    If charEvent(char)=3
     If charRank(char)=1
      Text x+20,y+105,charName$(char)+" has become the "+textClass$(charFed(char)),1,1
      Text x+20,y+133,"Champion after defeating "+charName$(pChar(pRival(cyc)))+"!",1,1
     Else
      Text x+20,y+105,charName$(char)+" has climbed to the rank of",1,1
      Text x+20,y+133,"#"+charRank(char)+" "+textClass$(charFed(char))+" after winning that match!",1,1
     EndIf
    EndIf
    If charEvent(char)=4
     Text x+20,y+105,charName$(char)+"'s profile has improved significantly",1,1
     Text x+20,y+133,"by scoring a knock-out in that match!",1,1
    EndIf
    If charEvent(char)=5
     Text x+20,y+105,charName$(char)+"'s profile has improved significantly",1,1
     Text x+20,y+133,"by securing a victory at such a high profile event!",1,1
    EndIf
    If charEvent(char)=6
     Text x+20,y+105,charName$(char)+"'s profile has improved significantly",1,1
     Text x+20,y+133,"by defeating a superior opponent in that match!",1,1
    EndIf
    If charEvent(char)=7
     Text x+20,y+105,charName$(char)+"'s profile has improved significantly",1,1
     Text x+20,y+133,"by winning so convincingly in that match!",1,1
    EndIf
    If charEvent(char)=8
     Text x+20,y+105,charName$(char)+"'s profile has improved after",1,1
     Text x+20,y+133,"holding "+Lower$(His$(g))+" own against a superior opponent!",1,1
    EndIf
    If charEvent(char)=9 And screenAgenda<>11
     If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
     Text x+20,y+105,"Congratulations to "+charName$(char)+" for",1,1
     Text x+20,y+133,"becoming the NEW "+textClass$(charFed(char))+" Champion!",1,1
    EndIf
    ;tournament progress
    If charEvent(char)=9 And screenAgenda=11
     If cupFoc(cupSlot)=1
      If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
      Text x+20,y+105,"Congratulations to "+charName$(char)+" for",1,1
      If cupSize(cupSlot)=<16 Then Text x+20,y+133,"winning the "+textClass$(charFed(char))+" Cup!",1,1
      If cupSize(cupSlot)=>32 Then Text x+20,y+133,"winning the Reach Tournament!",1,1
     Else
      nextOpponent=0
      If cupTargetSlot(cupFoc(cupSlot))=2 And cupBracket(cupSlot,cupTargetBracket(cupFoc(cupSlot)),1)>0 Then nextOpponent=cupBracket(cupSlot,cupTargetBracket(cupFoc(cupSlot)),1)
      If cupTargetSlot(cupFoc(cupSlot))=1 And cupBracket(cupSlot,cupTargetBracket(cupFoc(cupSlot)),2)>0 Then nextOpponent=cupBracket(cupSlot,cupTargetBracket(cupFoc(cupSlot)),2)
      If nextOpponent>0 
       Text x+20,y+105,charName$(char)+" will meet "+charName$(nextOpponent)+" in",1,1
       Text x+20,y+133,"the next round after winning that match!",1,1
      Else 
       For b=1 To 32
        If cupTargetBracket(b)=cupTargetBracket(cupFoc(cupSlot)) And cupTargetSlot(b)<>cupTargetSlot(cupFoc(cupSlot)) Then otherBracket=b
       Next
       Text x+20,y+105,charName$(char)+" has advanced to the next round and",1,1
       Text x+20,y+133,"will face either "+charName$(cupBracket(cupSlot,otherBracket,1))+" or "+charName$(cupBracket(cupSlot,otherBracket,2))+"!",1,1
      EndIf
     EndIf
    EndIf
   EndIf
   ;loss descriptions
   If screenAgenda<>10
    If charEvent(char)=10
     Text x+20,y+105,charName$(char)+"'s profile has suffered by being",1,1
     Text x+20,y+133,"the losing participant in that fight...",1,1
    EndIf
    If charEvent(char)=11
     If charRank(char)<fedSize(charFed(char))
      Text x+20,y+105,charName$(char)+" has fallen to the rank of",1,1
      Text x+20,y+133,"#"+charRank(char)+" "+textClass$(charFed(char))+" after losing that match...",1,1
     Else
      Text x+20,y+105,charName$(char)+" languishes at the bottom of the",1,1
      Text x+20,y+133,textClass$(charFed(char))+" rankings after losing that match...",1,1
     EndIf
    EndIf
    If charEvent(char)=12
     Text x+20,y+105,charName$(char)+"'s profile has suffered considerably",1,1
     Text x+20,y+133,"after being knocked-out in that match...",1,1
    EndIf
    If charEvent(char)=13
     Text x+20,y+105,charName$(char)+"'s profile has suffered considerably",1,1
     Text x+20,y+133,"after being defeated at such a high profile event...",1,1
    EndIf
    If charEvent(char)=14
     Text x+20,y+105,charName$(char)+"'s profile has suffered considerably",1,1
     Text x+20,y+133,"after losing to an inferior opponent in that match...",1,1
    EndIf
    If charEvent(char)=15
     Text x+20,y+105,charName$(char)+"'s profile has suffered considerably",1,1
     Text x+20,y+133,"after being defeated so easily in that match...",1,1
    EndIf 
    If charEvent(char)=16
     Text x+20,y+105,charName$(char)+"'s profile has suffered after",1,1
     Text x+20,y+133,"failing to dispose of an inferior opponent...",1,1
    EndIf
    If charEvent(char)=17
     Text x+20,y+105,"Congratulations to "+charName$(char)+" for getting",1,1
     If cupSize(cupSlot)=<16 Then Text x+20,y+133,"to the final of the "+textClass$(charFed(char))+" Cup...",1,1
     If cupSize(cupSlot)=>32 Then Text x+20,y+133,"to the final of the Reach Tournament...",1,1
    EndIf
   EndIf
   ;injury events
   If charEvent(char)=20
    Text x+20,y+105,charName$(char)+" needed stitches after incurring",1,1
    Text x+20,y+133,"some serious facial damage in that match...",1,1
   EndIf
   If charEvent(char)=21
    Text x+20,y+105,charName$(char)+" suffered a mild concussion in that",1,1
    Text x+20,y+133,"match and will be unable to fight for "+InjuryStatus(char)+" weeks...",1,1
   EndIf
   If charEvent(char)=22
    ChannelPitch chTheme,40000
    Text x+20,y+95,charName$(char)+" suffered a severe concussion after being",1,1
    Text x+20,y+120,"knocked out and will be unable to fight for "+InjuryStatus(char)+" weeks!",1,1
    Text x+20,y+145,"Even then, "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
   EndIf
   If charEvent(char)=23
    ChannelPitch chTheme,40000
    Text x+20,y+95,charName$(char)+" failed to regain consciousness after",1,1
    Text x+20,y+120,"that match and has been left with severe brain damage!",1,1
    Text x+20,y+145,His$(g)+" boxing career is almost certainly over...",1,1
   EndIf
   If charEvent(char)=24
    ChannelPitch chTheme,40000
    Text x+20,y+95,charName$(char)+" failed to regain consciousness after that",1,1
    Text x+20,y+120,"match and later died in hospital! The "+charAge(char)+" year old's death",1,1
    Text x+20,y+145,"will once again raise questions about the safety of the sport...",1,1 
   EndIf
   If charEvent(char)=30
    Text x+20,y+105,charName$(char)+" incurred a minor injury in that match",1,1
    Text x+20,y+133,"and will be out of action for the next "+InjuryStatus(char)+" weeks...",1,1
   EndIf
   If charEvent(char)=>31 And charEvent(char)=<35
    Text x+20,y+105,charName$(char)+" incurred a "+textInjury$(charEvent(char)-30)+" injury in that match",1,1
    Text x+20,y+133,"and will be suffering with it for the next "+charInjured(char,charEvent(char)-30)+" weeks...",1,1
   EndIf
   If charEvent(char)=36
    ChannelPitch chTheme,40000
    Text x+20,y+95,charName$(char)+" sustained a serious injury in that match",1,1
    Text x+20,y+120,"and will be hospitalized for the next "+InjuryStatus(char)+" weeks!",1,1
    Text x+20,y+145,"Even then, "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
   EndIf
   If charEvent(char)=>37 And charEvent(char)=<41
    ChannelPitch chTheme,40000
    Text x+20,y+95,charName$(char)+" sustained a serious "+textInjury$(charEvent(char)-36)+" injury in that",1,1
    Text x+20,y+120,"match and will be suffering with it for the next "+charInjured(char,charEvent(char)-36)+" weeks!",1,1
    Text x+20,y+145,"Even then, "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
   EndIf
   If charEvent(char)=42
    Text x+20,y+105,"It seems "+charName$(char)+"'s injury was a false alarm!",1,1
    Text x+20,y+133,He$(g)+" hasn't suffered any permanent damage...",1,1
   EndIf
  EndIf
  ;prompt
  If foc=9 And gotim>50
   SetFont font(1)
   Outline(">>> PRESS ANY COMMAND TO PROCEED >>>",x,y+190,100,100,100,250,250,250)
  EndIf
 EndIf
 ;cursor
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
;remove photo
FreeImage gPressPhoto
;post-report details
For cyc=1 To 2
 ;adjust weight
 If InjuryStatus(pChar(cyc))=0 Then FindWeightChanges(pChar(cyc))
 ;offset injury times
 For count=0 To 5
  If charInjured(pChar(cyc),count)>0 And charOldInjured(pChar(cyc),count)=0
   charInjured(pChar(cyc),count)=charInjured(pChar(cyc),count)+1 
  EndIf
 Next
 ;acknowledge fatalities
 If charEvent(pChar(cyc))=24
  MoveChar(pChar(cyc),5)
  gamFatality=pChar(cyc)
 EndIf
 ;remove temporary manager
 If charManager(pChar(cyc))=gamChar Then charManager(pChar(cyc))=0 : GenerateContract(pChar(cyc))
Next
;clock result
If screenAgenda<>10 And screenAgenda<>12 And screenAgenda<>13 And screenAgenda<>14
 gamResult(gamDate)=1
 If matchWinner>0
  If pChar(matchWinner)=gamChar Then gamResult(gamDate)=2 Else gamResult(gamDate)=-1 
 EndIf
 If screenAgenda=11
  cupResult(cupSlot,cupFoc(cupSlot))=matchWinner
  If cupFoc(cupSlot)>1 And cupResult(cupSlot,cupFoc(cupSlot))>0
   cupBracket(cupSlot,cupTargetBracket(cupFoc(cupSlot)),cupTargetSlot(cupFoc(cupSlot)))=cupBracket(cupSlot,cupFoc(cupSlot),cupResult(cupSlot,cupFoc(cupSlot))) 
   cupFoc(cupSlot)=0
  EndIf
 EndIf
EndIf
;restore length option
optLength=optOldLength
;detour to meetings
If screenAgenda<>10 And screenAgenda<>12 And screenAgenda<>13 And screenAgenda<>14 And charFed(gamChar)<>5
 RiskPostMeetings()
EndIf
;proceed
If screen<>50 And screen<>55
 screen=24
 If screenAgenda=10 Then screen=54
 If screenAgenda=12 And gamResult(gamDate)=0 Then screen=20
 If charFed(gamChar)=5 Then screen=25
EndIf
End Function

;/////////////////////////////////////////////////////////////////////////////////////
;------------------------------ RELATED FUNCTIONS ------------------------------------
;/////////////////////////////////////////////////////////////////////////////////////

;RESET OLD VALUES
Function ResetOldValues(char)
 ;boxer stats
 charOldPopularity(char)=charPopularity(char)
 charOldPower(char)=charPower(char)
 charOldReach(char)=charReach(char)
 charOldDexterity(char)=charDexterity(char)
 charOldAgility(char)=charAgility(char)
 charOldStamina(char)=charStamina(char)
 charOldToughness(char)=charToughness(char)
 ;manager stats
 charOldTraining(char)=charTraining(char)
 charOldMedical(char)=charMedical(char)
 charOldBusiness(char)=charBusiness(char)
 charOldInspiration(char)=charInspiration(char)
 charOldAttitude(char)=charAttitude(char)
 charOldHappiness(char)=charHappiness(char)
End Function

;RESET NEW VALUES
Function ResetNewValues(char)
 ;boxer stats
 charNewHealth(char)=charHealth(char)
 charNewPopularity(char)=charPopularity(char)
 charNewPower(char)=charPower(char)
 charNewReach(char)=charReach(char)
 charNewDexterity(char)=charDexterity(char)
 charNewAgility(char)=charAgility(char)
 charNewStamina(char)=charStamina(char)
 charNewToughness(char)=charToughness(char)
 ;manager stats
 charNewTraining(char)=charTraining(char)
 charNewMedical(char)=charMedical(char)
 charNewBusiness(char)=charBusiness(char)
 charNewInspiration(char)=charInspiration(char)
 charNewAttitude(char)=charAttitude(char)
 charNewHappiness(char)=charHappiness(char)
End Function

;CHECK ALTERED VALUES
Function CheckNewValues(char)
 ;boxer stats
 If charNewHealth(char)>100 Then charNewHealth(char)=100
 If charNewHealth(char)<0 Then charNewHealth(char)=0
 If charNewPopularity(char)<30 Then charNewPopularity(char)=30
 If charNewPopularity(char)>99 Then charNewPopularity(char)=99
 If charNewPower(char)<30 Then charNewPower(char)=30
 If charNewPower(char)>99 Then charNewPower(char)=99
 If charNewReach(char)<30 Then charNewReach(char)=30
 If charNewReach(char)>99 Then charNewReach(char)=99
 If charNewDexterity(char)<30 Then charNewDexterity(char)=30
 If charNewDexterity(char)>99 Then charNewDexterity(char)=99
 If charNewAgility(char)<30 Then charNewAgility(char)=30
 If charNewAgility(char)>99 Then charNewAgility(char)=99 
 If charNewStamina(char)<30 Then charNewStamina(char)=30
 If charNewStamina(char)>99 Then charNewStamina(char)=99 
 If charNewToughness(char)<30 Then charNewToughness(char)=30
 If charNewToughness(char)>99 Then charNewToughness(char)=99
 ;manager stats
 If charNewTraining(char)<30 Then charNewTraining(char)=30
 If charNewTraining(char)>99 Then charNewTraining(char)=99
 If charNewMedical(char)<30 Then charNewMedical(char)=30
 If charNewMedical(char)>99 Then charNewMedical(char)=99
 If charNewBusiness(char)<30 Then charNewBusiness(char)=30
 If charNewBusiness(char)>99 Then charNewBusiness(char)=99
 If charNewInspiration(char)<30 Then charNewInspiration(char)=30
 If charNewInspiration(char)>99 Then charNewInspiration(char)=99
 If charNewAttitude(char)<30 Then charNewAttitude(char)=30
 If charNewAttitude(char)>99 Then charNewAttitude(char)=99
 If charNewHappiness(char)<30 Then charNewHappiness(char)=30
 If charNewHappiness(char)>99 Then charNewHappiness(char)=99
End Function

;PURSUE NEW STATISTIC
Function PursueValue(current,target,limit)
 value=0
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

;HIGHLIGHT STAT CHANGES
Function HighlightStats(char)
 x=rX#(165) : y=rY#(25)
 If foc=1 Then HighlightStat(x-52,y+4,104,10)
 ;manager stats
 If charFed(char)=4 And screen<>21
  If foc=2 Then HighlightStat(x-88,y+32,83,16)
  If foc=3 Then HighlightStat(x-83,y+47,78,16)
  If foc=4 Then HighlightStat(x-88,y+62,83,16)
  If foc=5 Then HighlightStat(x-6,y+32,96,16)
  If foc=6 Then HighlightStat(x+10,y+47,79,16)
  If foc=7 Then HighlightStat(x-3,y+62,92,16)
  If foc=8 Then HighlightStat(x-69,y+78,92,16)
 Else
  ;boxer stats
  If foc=2 Then HighlightStat(x-76,y+32,69,16)
  If foc=3 Then HighlightStat(x-75,y+47,68,16)
  If foc=4 Then HighlightStat(x-93,y+62,87,16)
  If foc=5 Then HighlightStat(x+13,y+32,72,16)
  If foc=6 Then HighlightStat(x+5,y+47,80,16)
  If foc=7 Then HighlightStat(x-8,y+62,93,16)
  If foc=8 Then HighlightStat(x-91,y+78,92,16)
 EndIf
End Function

;HIGHLIGHT STAT CALL
Function HighlightStat(startX,startY,width,height)
 ;main highlight
 Color 250,130,60
 Rect startX,startY,width,height,0
 ;add border
 If screen=>50
  Color 0,0,0
  Rect startX-1,startY-1,width+2,height+2,0
  ;Rect startX+1,startY+1,width-2,height-2,0
 EndIf
End Function

;ALTER STATS PROCESS
Function AlterStats(char)
 ;health
 If foc=1 And keytim=0
  If charNewHealth(char)<charHealth(char)-20 Or charNewHealth(char)>charHealth(char)+20 Then range=5 Else range=1
  If screen=54 Then timmer=8 Else timmer=4
  If charHealth(char)<charNewHealth(char) Then charHealth(char)=charHealth(char)+range : keytim=timmer
  If charHealth(char)>charNewHealth(char) Then charHealth(char)=charHealth(char)-range : keytim=timmer
  If charHealth(char)=charNewHealth(char) And keytim=0 Then foc=foc+1 : keytim=timmer*5 : PlaySound sMenuSelect
 EndIf
 ;manager stats
 If charFed(char)=4 And screen<>21
  If foc=2 Then charTraining(char)=AlterStat(charTraining(char),charNewTraining(char))
  If foc=3 Then charMedical(char)=AlterStat(charMedical(char),charNewMedical(char))
  If foc=4 Then charBusiness(char)=AlterStat(charBusiness(char),charNewBusiness(char))
  If foc=5 Then charInspiration(char)=AlterStat(charInspiration(char),charNewInspiration(char))
  If foc=6 Then charAttitude(char)=AlterStat(charAttitude(char),charNewAttitude(char))
  If foc=7 Then charHappiness(char)=AlterStat(charHappiness(char),charNewHappiness(char))
 Else 
  ;boxer stats
  If foc=2 Then charPower(char)=AlterStat(charPower(char),charNewPower(char))
  If foc=3 Then charReach(char)=AlterStat(charReach(char),charNewReach(char))
  If foc=4 Then charDexterity(char)=AlterStat(charDexterity(char),charNewDexterity(char))
  If foc=5 Then charAgility(char)=AlterStat(charAgility(char),charNewAgility(char))
  If foc=6 Then charStamina(char)=AlterStat(charStamina(char),charNewStamina(char))
  If foc=7 Then charToughness(char)=AlterStat(charToughness(char),charNewToughness(char))
 EndIf 
 ;popularity
 If foc=8 Then charPopularity(char)=AlterStat(charPopularity(char),charNewPopularity(char))
End Function

;ALTER SPECIFIC STAT
Function AlterStat(value,newStat)
 If keytim=0
  If newStat<value-20 Or newStat>value+20 Then range=5 Else range=1
  If screen=54 Then timmer=16 Else timmer=8
  If value<newStat Then value=value+range : PlaySound sMenuBrowse : keytim=timmer
  If value>newStat Then value=value-range : PlaySound sMenuBrowse : keytim=timmer
  If value=newStat And keytim=0 Then foc=foc+1 : keytim=timmer*3 : PlaySound sMenuSelect
 EndIf 
 Return value
End Function

;ADJUST WEIGHT ACCORDING TO STAT CHANGES
Function FindWeightChanges(char)
 ;stat gains
 If charPower(char)>charOldPower(char) Then charWeightChange(char)=charWeightChange(char)+Rnd(1,3)
 If charReach(char)>charOldReach(char) Then charWeightChange(char)=charWeightChange(char)+1
 If charDexterity(char)>charOldDexterity(char) Then charWeightChange(char)=charWeightChange(char)-1
 If charAgility(char)>charOldAgility(char) Then charWeightChange(char)=charWeightChange(char)-Rnd(1,3)
 If charStamina(char)>charOldStamina(char) Then charWeightChange(char)=charWeightChange(char)-1
 If charToughness(char)>charOldToughness(char) Then charWeightChange(char)=charWeightChange(char)+1
End Function

;FIND SQUASH RESULT
Function FindSquash()
 value=0
 If matchWinner>0 And matchWinStyle=>1 And matchWinStyle=<3
  char=pChar(matchWinner) 
  ;quick finish
  If charOldHealth(pChar(pRival(matchWinner)))>50
   If matchRounds>optLength And matchRound=<optLength And matchWinStyle=>2 And matchWinStyle=<3 Then value=1
   If charHealth(char)>PercentOf#(charOldHealth(char),75) And charHealth(char)>charHealth(pChar(pRival(matchWinner)))*3
    If matchScore(matchWinner,0)>matchScore(pRival(matchWinner),0) Then value=1
   EndIf
  EndIf
  ;perfect score
  If matchWinStyle=1 And matchRounds=>4 And matchScore(matchWinner,0)=>matchRounds*10 Then value=1
  If matchRounds>0 And matchRound=>4 And matchScore(matchWinner,0)=>matchRound*10 Then value=1 
 EndIf
 Return value
End Function

;FIND UNDERDOG STATUS
Function FindUnderdog(char,v)
 value=0
 If (charOldRank(char)>1 Or charFed(char)<charFed(v)) And charFed(char)=<charFed(v)
  ;lower rank
  If charFed(char)=charFed(v) And charOldRank(char)=>charOldRank(v)+5 Then value=1
  ;lower class
  If charFed(v)=<3 And charFed(char)<charFed(v) Then value=1
  ;mismatched skills
  If AverageStats(char)<AverageStats(v)-(AverageStats(v)/10) Then value=1
  ;mismatched health
  If charOldHealth(char)<charOldHealth(v)/2 And charOldHealth(v)=>75 Then value=1
  If InjuryStatus(char)>0 And InjuryStatus(v)=0 Then value=1
  ;mismatched experience
  If charMatches(char)=<1 And charMatches(v)>1 Then value=1
 EndIf
 Return value
End Function

;AVAILABLE FOR SIMULATED FIGHT?
Function FightAvailable(char)
 available=0
 If charFed(char)=<3 And char<>gamChar And char<>gamOpponent(gamDate) And char<>charOpponent(gamDate+1) And charOpponent(char)=0 And charFought(char)=0
  If charHealth(char)>25 And InjuryStatus(char)=0 And TournamentStatus(char)=0 Then available=1
 EndIf
 Return available
End Function

;SIMULATED WIN EFFECT
Function WinEffect(char,v)
 ;become champion
 If charOldRank(v)=1 And (charOldRank(char)<>1 Or charFed(char)<charFed(v)) And charFed(v)=<3 And GetClass(char)=<charFed(v) And TournamentStatus(char)=0 And TournamentStatus(v)=0
  If charFed(char)<>charFed(v) Then MoveChar(char,charFed(v))
  JumpToRank(char,charOldRank(v))
 Else
  ;adjust ranks
  If charOldRank(char)>2 And SuperiorRank(v,char,1)
   SwitchRank(char,charOldRank(char)-1) 
   SwitchRank(v,charOldRank(v)+1) 
  EndIf
 EndIf
 ;boost status of winner
 target=charPopularity(v)
 If target<charPopularity(char)+1 Then target=charPopularity(char)+1
 charPopularity(char)=charPopularity(char)+PursueValue(charPopularity(char),target,Rnd(1,5))
 If charPopularity(char)>charOldPopularity(char)
  If charFed(char)=1 And charPopularity(char)>80 Then charPopularity(char)=80
  If charFed(char)=2 And charPopularity(char)>85 Then charPopularity(char)=85
  If charPopularity(char)<charOldPopularity(char) Then charPopularity(char)=charOldPopularity(char)
 EndIf 
 charWins(char)=charWins(char)+1 : charWins(charManager(char))=charWins(charManager(char))+1
 charHealth(char)=Rnd(charHealth(char)/2,charHealth(char))
 ;damage status of loser
 target=charPopularity(char)
 If target>charPopularity(v)-1 Then target=charPopularity(v)-1
 charPopularity(v)=charPopularity(v)+PursueValue(charPopularity(v),target,Rnd(1,5))
 charHealth(v)=Rnd(0,charHealth(v)/2)
End Function 

;APPLY INJURY
Function ApplyInjury(char,injury,severity) ;0-5=limbs, 99=brain damage
 ;generic injuries
 If injury=0
  charInjured(char,0)=Rnd(1,5) : charNewHealth(char)=0
  If severity=2 Then charInjured(char,0)=Rnd(4,10)
  If charManager(char)>0 Then limit=(110-charMedical(charManager(char)))/10 Else limit=0
  charNewPower(char)=charNewPower(char)+(PursueValue(charPower(char),30,limit)*severity)
  charNewReach(char)=charNewReach(char)+(PursueValue(charReach(char),30,limit)*severity)
  charNewDexterity(char)=charNewDexterity(char)+(PursueValue(charDexterity(char),30,limit)*severity)
  charNewAgility(char)=charNewAgility(char)+(PursueValue(charAgility(char),30,limit)*severity)
  charNewStamina(char)=charNewStamina(char)+(PursueValue(charStamina(char),30,limit)*severity)
  charNewToughness(char)=charNewToughness(char)+(PursueValue(charToughness(char),30,limit)*severity)
 EndIf
 ;hand injury
 If injury=1 Or injury=2
  charInjured(char,injury)=Rnd(1,5) : charNewHealth(char)=0
  If severity=2 Then charInjured(char,injury)=Rnd(4,10)
  If charManager(char)>0 Then limit=(110-charMedical(charManager(char)))/10 Else limit=0
  charNewPower(char)=charNewPower(char)+(PursueValue(charPower(char),30,limit)*severity)
  charNewReach(char)=charNewReach(char)+(PursueValue(charReach(char),30,limit)*severity)
  charNewDexterity(char)=charNewDexterity(char)+(PursueValue(charDexterity(char),30,limit)*severity)
  charNewToughness(char)=charNewToughness(char)+(PursueValue(charToughness(char),30,1)*severity)
 EndIf
 ;rib injury
 If injury=3
  charInjured(char,3)=Rnd(1,5) : charNewHealth(char)=0
  If severity=2 Then charInjured(char,3)=Rnd(4,10)
  If charManager(char)>0 Then limit=(110-charMedical(charManager(char)))/10 Else limit=0
  charNewPower(char)=charNewPower(char)+(PursueValue(charPower(char),30,limit)*severity)
  charNewReach(char)=charNewReach(char)+(PursueValue(charReach(char),30,limit)*severity)
  charNewDexterity(char)=charNewDexterity(char)+(PursueValue(charDexterity(char),30,limit)*severity)
  charNewAgility(char)=charNewAgility(char)+(PursueValue(charAgility(char),30,1)*severity)
  charNewStamina(char)=charNewStamina(char)+(PursueValue(charStamina(char),30,limit)*severity)
  charNewToughness(char)=charNewToughness(char)+(PursueValue(charToughness(char),30,limit)*severity)
 EndIf
 ;leg injury
 If injury=4
  charInjured(char,4)=Rnd(1,5) : charNewHealth(char)=0
  If severity=2 Then charInjured(char,4)=Rnd(4,10)
  If charManager(char)>0 Then limit=(110-charMedical(charManager(char)))/10 Else limit=0
  charNewPower(char)=charNewPower(char)+(PursueValue(charPower(char),30,1)*severity)
  charNewReach(char)=charNewReach(char)+(PursueValue(charReach(char),30,limit)*severity)
  charNewDexterity(char)=charNewDexterity(char)+(PursueValue(charDexterity(char),30,1)*severity)
  charNewAgility(char)=charNewAgility(char)+(PursueValue(charAgility(char),30,limit)*severity)
  charNewStamina(char)=charNewStamina(char)+(PursueValue(charStamina(char),30,1)*severity)
  charNewToughness(char)=charNewToughness(char)+(PursueValue(charToughness(char),30,1)*severity)
 EndIf
 ;head injury
 If injury=5
  charInjured(char,5)=Rnd(1,5) : charNewHealth(char)=0
  If severity=2 Then charInjured(char,5)=Rnd(4,10)
  If charManager(char)>0 Then limit=(110-charMedical(charManager(char)))/10 Else limit=0
  charNewPower(char)=charNewPower(char)+(PursueValue(charPower(char),30,1)*severity)
  charNewReach(char)=charNewReach(char)+(PursueValue(charReach(char),30,1)*severity)
  charNewDexterity(char)=charNewDexterity(char)+(PursueValue(charDexterity(char),30,1)*severity)
  charNewAgility(char)=charNewAgility(char)+(PursueValue(charAgility(char),30,1)*severity)
  charNewStamina(char)=charNewStamina(char)+(PursueValue(charStamina(char),30,limit)*severity)
  charNewToughness(char)=charNewToughness(char)+(PursueValue(charToughness(char),30,limit)*severity)
 EndIf
 ;brain damage!
 If injury=99
  charInjured(char,5)=Rnd(5,15) : charNewHealth(char)=0
  charNewPower(char)=30 : charNewReach(char)=30 : charNewDexterity(char)=30
  charNewAgility(char)=30 : charNewStamina(char)=30 : charNewToughness(char)=30
 EndIf
 ;sadden manager
 If charManager(char)>0
  v=charManager(char)
  If charManager(char)>0 Then limit=(110-charMedical(charManager(char)))/10 Else limit=0
  charHappiness(v)=charHappiness(v)+(PursueValue(charHappiness(v),30,limit)*severity)
 EndIf
End Function