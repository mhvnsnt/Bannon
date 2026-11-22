;//////////////////////////////////////////////////////////////////////////////
;-------------------------- POPCORN: NEWS & REVIEWS ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;--------------------------------------------------------------------
;////////////////////// FIND EVENTS FOR NEWS ////////////////////////
;--------------------------------------------------------------------
Function FindEvents()
 ;reset events
 no_events=0
 For count=1 To 50
  eEvent(count)=0 : eChar(count)=0 : eFoc(count)=9
  eVariable(count)=0 : eCharged(count)=0
 Next
 ;- SCAN ROSTER FOR EVENTS
 For cyc=1 To fedSize(fed)
  char=fedRoster(fed,cyc)
  charEvent(char)=0
  ResetOldValues(char)
  ResetNewValues(char)
  ;--------------------------- CONTRACT ISSUES ---------------------------
  If CrewMember(char,0)=0
   chance=100-GetValue(char)
   If fedSize(5)=>32 Or GetValue(char)>70 Then chance=chance/2 Else chance=chance*2
   If fed=5 Then randy=Rnd(0,chance) Else randy=Rnd(0,10)
   ;renew contract
   If randy=<1 And charContract(char)=0 And fedSize(fed)=<32 And fed<>5 Then AddEvent(char,1)
   ;move elsewhere
   If randy=2 And fedSize(fed)>20 And charContract(char)=0 Then AddEvent(char,2)
   ;released 
   If randy=3 And charContract(char)=0 And fedSize(fed)>20 And fed<>5 And fedSize(5)<36 And char<>fedOwner(fed) And GetValue(char)<60
    AddEvent(char,3) 
   EndIf
  EndIf
  ;--------------------------- CAREER NOTICES ---------------------------
  If CrewMember(char,slot)=1
   ;------------ URGENT : 10-30
   ;return from absence
   If charVacant(char)=0 And charOldVacant(char)>0 Then AddEvent(char,10) 
   ;contract expires soon
   If charContract(char)=1 Then AddEvent(char,11) 
   ;contract expired!
   If charContract(char)=0 And (fed<>5 Or char<>gamCrew(slot,1)) Then AddEvent(char,12)
   ;new year!
   If char=gamCrew(slot,1) And gamMonth(slot)=1 And gamWeek(slot)=1 Then AddEvent(char,13) 
   ;chart reports
   If char=gamCrew(slot,1)
    For project=1 To 10
     If projState(slot,project)=2 And chartPos(slot,projChart(slot,project))=1 And chartOldPos(slot,projChart(slot,project))<>1
      AddEvent(char,14) : eVariable(no_events)=project ;#1 in theatres! 
      chartValue(slot,projChart(slot,project))=chartValue(slot,projChart(slot,project))+5
     EndIf
     If projState(slot,project)=4 And chartPos(slot,projChart(slot,project))=1 And chartOldPos(slot,projChart(slot,project))<>1
      AddEvent(char,15) : eVariable(no_events)=project ;#1 on DVD!
      chartValue(slot,projChart(slot,project))=chartValue(slot,projChart(slot,project))+5
     EndIf
     If projState(slot,project)=2 And chartValue(slot,projChart(slot,project))=<20
      AddEvent(char,16) : eVariable(no_events)=project ;withdrawn from theatres
      projState(slot,project)=3 : chartChar(slot,projChart(slot,project))=0
     EndIf
     If projState(slot,project)=4 And chartValue(slot,projChart(slot,project))=<20
      AddEvent(char,17) : eVariable(no_events)=project ;withdrawn from DVD
      projState(slot,project)=5 : chartChar(slot,projChart(slot,project))=0
     EndIf
    Next
   EndIf
   ;became millionaire!
   If char=gamCrew(slot,1) And gamBank(slot)=>1000000 And gamMillionaire(slot)=0 Then AddEvent(char,18)
   ;can't afford resource (19-24)
   If char=gamCrew(slot,1)
    For count=1 To 6
     If gamResource(slot,count)>0 And gamBank(slot)<resPrice(count) Then AddEvent(char,18+count) 
    Next
   EndIf
   ;crew issues
   If char<>gamCrew(slot,1)
    If charFriend(char)>0 And charVariable(charFriend(char),slot)=4 Then AddEvent(char,25) ;sad friend left
    If charEnemy(char)>0 And charVariable(charEnemy(char),slot)=5 Then AddEvent(char,26) ;sad enemy arrived
    If charFriend(char)>0 And charVariable(charFriend(char),slot)=5 Then AddEvent(char,27) ;happy friend arrived
    If charEnemy(char)>0 And charVariable(charEnemy(char),slot)=4 Then AddEvent(char,28) ;happy enemy left
   EndIf 
   ;------------ RANDOM : 30-60
   ;schedule awards!
   awards=0
   For count=1 To 4
    dater=GetDate()-count
    If dater<0 Then dater=0
    If gamSchedule(slot,dater)=10 Then awards=1
   Next
   For count=GetDate() To 48
    If gamSchedule(slot,GetDate())=10 Then awards=1
   Next
   randy=Rnd(0,10)
   If randy=1 And awards=0 And char=gamCrew(slot,1) And gamStudio(slot)=<4 And GetDate()<40
    AddEvent(char,30)
   EndIf
   ;set issues
   If char=gamCrew(slot,1) And gamSchedule(slot,GetDate())>20
    randy=Rnd(0,12)
    If randy=0 Then AddEvent(char,31) ;set cancelled
    If randy=1 And gamExtras(slot,GetDate())>20 Then AddEvent(char,32) ;extras cancelled
   EndIf
   ;project fluctuations
   If char=gamCrew(slot,1) And projState(slot,gamProject(slot))=<3
    randy=Rnd(0,250) : gamScene=Rnd(1,5)
    If sceneState(slot,gamProject(slot),gamScene)=>1 And projState(slot,gamProject(slot))=1
     If randy=1 And sceneDir(slot,gamProject(slot),gamScene)<5 Then AddEvent(char,33) ;dir improves
     If randy=2 And sceneDir(slot,gamProject(slot),gamScene)>1 Then AddEvent(char,34) ;dir deteriorates
     If randy=3 And sceneWri(slot,gamProject(slot),gamScene)<5 Then AddEvent(char,35) ;wri improves
     If randy=4 And sceneWri(slot,gamProject(slot),gamScene)>1 Then AddEvent(char,36) ;wri deteriorates
    EndIf
    If sceneState(slot,gamProject(slot),gamScene)=>2
     If randy=5 And scenePer(slot,gamProject(slot),gamScene)<5 Then AddEvent(char,37) ;per improves
     If randy=6 And scenePer(slot,gamProject(slot),gamScene)>1 Then AddEvent(char,38) ;per deteriorates
     If randy=7 And sceneAct(slot,gamProject(slot),gamScene)<5 Then AddEvent(char,39) ;act improves
     If randy=8 And sceneAct(slot,gamProject(slot),gamScene)>1 Then AddEvent(char,40) ;act deteriorates
    EndIf
   EndIf
   ;crew relationships
   If char<>gamCrew(slot,1) And CountCrew()>2
    randy=Rnd(0,50)
    If randy=0 And charAtt(char)>50 And charHap(char)>50 Then AddEvent(char,41) ;internal friendship
    randy=Rnd(0,charAtt(char)+charHap(char))
    If randy=<1 Then AddEvent(char,42) ;internal rivalry
    If charFriend(char)>0 And CrewMember(charFriend(char),slot) And charFriend(char)<>gamCrew(slot,1)
     randy=Rnd(0,100) 
     If randy=0 And charAtt(char)>50 And charHap(char)>50 Then AddEvent(char,43) ;friend boosts skills
     If randy=1 And charPop(charFriend(char))>charPop(char) Then AddEvent(char,44) ;frnd boosts status
    EndIf
    If charEnemy(char)>0 And CrewMember(charEnemy(char),slot) And charEnemy(char)<>gamCrew(slot,1)
     randy=Rnd(0,charAtt(char)+charHap(char))
     If randy=0 Or randy=1 Then AddEvent(char,45) ;rivalry causes stress
     If randy=2 Or randy=3 Then AddEvent(char,46) ;rivalry causes walk-out
    EndIf
   EndIf
   ;body fluctuations
   randy=Rnd(0,charAtt(char))
   If randy=0 And ModelType(char)<>7 And ModelType(char)<>9 Then AddEvent(char,47) ;gain weight
   randy=Rnd(0,100)
   If randy=0 And ModelType(char)=>4 And ModelType(char)<>8 Then AddEvent(char,48) ;lose weight
   ;vacancy
   If char<>gamCrew(slot,1) And charVacant(char)=0
    randy=Rnd(0,charAtt(char))
    If randy=0 Then AddEvent(char,49) ;fail to turn up
    If randy=1 And charAtt(char)<60 Then AddEvent(char,50) ;turn up drunk!
    randy=Rnd(0,charAtt(char)*3)
    If randy=0 Then AddEvent(char,51) ;arrested
    randy=Rnd(0,200)
    If randy=0 Then AddEvent(char,52) ;accident
    If charAge(char)=>optOldAge Then randy=Rnd(0,100) Else randy=Rnd(0,300)
    If randy=0 Then AddEvent(char,53) ;illness
   EndIf
   ;chart fluctuations
   If char=gamCrew(slot,1)
    project=0
    For count=1 To 80
     If chartChar(slot,count)=char And chartValue(slot,count)=>30 Then project=count
    Next 
    randy=Rnd(0,50)
    If randy=0 And project>0 ;good word-of-mouth
     AddEvent(char,54) : eVariable(no_events)=project
     chartValue(slot,project)=chartValue(slot,project)+5
     chartDecline(slot,project)=5
    EndIf 
    If randy=1 And project>0 ;bad word-of-mouth
     AddEvent(char,55) : eVariable(no_events)=project
     chartValue(slot,project)=chartValue(slot,project)-5
     chartDecline(slot,project)=1
    EndIf 
   EndIf
   ;usage issues
   If char<>gamCrew(slot,1) And charWorked(char)=0 And charOldVacant(char)=0 And projState(slot,gamProject(slot))=1
    randy=Rnd(0,6)
    If randy=<1 Then AddEvent(char,56) ;slightly unhappy not used
    If randy=2 And charAtt(char)<80 And charVacant(char)=0 Then AddEvent(char,57) ;extremely unhappy not used
   EndIf
   ;indy status kills profile
   If char=gamCrew(slot,1) And gamStudio(slot)=5
    randy=Rnd(0,10)
    If randy=1 And charPop(char)>60 Then AddEvent(char,58) ;kills popularity
    If randy=2 And charRep(char)>60 Then AddEvent(char,59) ;kills reputation
   EndIf
  EndIf
  ;--------------------------- UNIVERSAL EVENTS ---------------------------
  ;external relationships
  randy=Rnd(0,2000)
  If randy=<1 And char<>gamCrew(slot,1) Then AddEvent(char,60) ;random friendship
  If randy=2 And CrewMember(char,0)=0 And charFriend(char)=gamCrew(slot,1) Then AddEvent(char,61) ;respect for player
  randy=Rnd(0,charAtt(char)*20)
  If randy=<1 And char<>gamCrew(slot,1) Then AddEvent(char,62) ;random beef
  If randy=2 And CrewMember(char,0)=0 And charEnemy(char)=gamCrew(slot,1) Then AddEvent(char,63) ;beef with player
  ;spontaneous stat improvements >>>>
  randy=Rnd(0,2000)
  If charAge(char)=>optOldAge Then randy=Rnd(0,4000) 
  If randy=0 And charPop(char)=<80 Then AddEvent(char,64) ;popularity
  If randy=1 And charAtt(char)=<80 Then AddEvent(char,65) ;attitude
  If randy=2 And charDir(char)=<80 Then AddEvent(char,66) ;direction
  If randy=3 And charWri(char)=<80 Then AddEvent(char,67) ;writing
  If randy=4 And charPer(char)=<80 Then AddEvent(char,68) ;performance
  If randy=5 And charAct(char)=<80 Then AddEvent(char,69) ;acting
  ;spontaneous stat deteriorations <<<<
  If randy=6 And charAtt(char)=>60 Then AddEvent(char,71) ;attitude
  randy=Rnd(0,charAtt(char)*50)
  If charAge(char)=>optOldAge Then randy=Rnd(0,charAtt(char)*30)
  If randy=0 And charPop(char)=>60 Then AddEvent(char,70) ;popularity
  If randy=2 And charDir(char)=>60 Then AddEvent(char,72) ;direction
  If randy=3 And charWri(char)=>60 Then AddEvent(char,73) ;writing
  If randy=4 And charPer(char)=>60 Then AddEvent(char,74) ;performance
  If randy=5 And charAct(char)=>60 Then AddEvent(char,75) ;acting
  ;reached peak
  If charAge(char)=optOldAge And gamWeek(slot)=1 And gamMonth(slot)=1 Then AddEvent(char,76)
  ;Court Cases
  If char<>gamCrew(slot,1)
   ;dismissal cases
   If CrewMember(char,slot)=0 And charVariable(char,slot)=4 And gamBank(slot)=>100000
    chance=(charAtt(char)+charHap(char))/10
    If chance<10 Then chance=10
    randy=Rnd(0,chance)
    If randy=0 Then AddEvent(char,77) ;sexual abuse claim
    If randy=1 Then AddEvent(char,78) ;unfair dismissal claim
    If randy=2 And charRoyals(char)=>5 Then AddEvent(char,79) ;unpaid royalties claim
    If randy=3 And charPop(char)<80 Then AddEvent(char,80) ;career sabotage claim
    viable=0
    For count=1 To 5
     If char=sceneDirector(slot,gamProject(slot),count) Or char=sceneWriter(slot,gamProject(slot),count)
      If projState(slot,gamProject(slot))=1 Then viable=1
     EndIf
    Next
    If randy=4 And viable=1 Then AddEvent(char,81) ;rights to scene
   EndIf
   ;hostage case
   chance=(charAtt(char)+charHap(char))/10
   If chance<10 Then chance=10
   randy=Rnd(0,chance)
   If randy=0 And CrewMember(char,slot) And charVariable(char,slot)=6 Then AddEvent(char,82) 
   ;concept dispute
   randy=Rnd(0,1000)
   If randy=0 And CrewMember(char,slot)=0 And gamStudio(slot)=<4 And CountScenes(2)>1 And projState(slot,gamProject(slot))=1
    AddEvent(char,83) 
   EndIf
  EndIf
  ;!!! deaths !!! (90+)
  If char<>gamCrew(slot,1) And charEvent(char)=0 And fedSize(fed)>10 And fedSize(6)<20
   randy=Rnd(0,7000)
   If (randy=<1 And charAge(char)=>optOldAge) Or charAge(char)=>90 Then AddEvent(char,90) ;old age 
   If randy=2 And charAtt(char)<60 Then AddEvent(char,91) ;drug abuse
   If randy=3 And charHap(char)<60 Then AddEvent(char,92) ;suicide
   If randy=4 And charEnemy(char)>0 Then AddEvent(char,93) ;murder
   If randy=5 Then AddEvent(char,94) ;accident
  EndIf
  ;CHECK NEW VALUES
  CheckNewLimits(char)
 Next
 ;--------------------------- STUDIO EVENTS ---------------------------
 ;buy talent
 randy=Rnd(0,fedSize(fed))
 If randy=0 And fedSize(fed)=<30 And fed=<4 Then AddEvent(0,4) 
 ;new owner
 randy=Rnd(0,200)
 If randy=0 Or fedOwner(fed)=0 Or charStudio(fedOwner(fed))<>fed Then AddEvent(0,100) 
 ;promotional campaign
 randy=Rnd(0,100)
 If randy=0 And fed=<4 Then AddEvent(fedOwner(fed),101) 
 ;missions reminders!
 If fed=gamStudio(slot) And gamMission(slot)>0 Then AddEvent(gamCrew(slot,1),120+gamMission(slot))
 ;nothing to report!
 If no_events=0 Then AddEvent(0,-1) 
End Function

;--------------------------------------------------------------------
;//////////////////// ADD AN EVENT TO THE LIST //////////////////////
;--------------------------------------------------------------------
Function AddEvent(char,event)
 If no_events<50
  ;increment list
  no_events=no_events+1
  eChar(no_events)=char
  eEvent(no_events)=event
  If char>0 Then charEvent(char)=event
  eFoc(no_events)=9
  its=0 ;reset iteration count
  ;CONTRACT ISSUES
  ;renew contract
  If event=1 
   GetNewContract(char)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   eFoc(no_events)=1 
  EndIf
  ;move elsewhere
  If event=2 
   Repeat
    newbie=Rnd(1,4) : its=its+1
   Until (newbie<>fed And fedSize(newbie)=<32) Or its>1000
   Trade(char,newbie)
   GetNewContract(char)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   If charNewHap(char)<50 Then charNewHap(char)=50
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,0)
   eFoc(no_events)=1 
  EndIf
  ;released
  If event=3
   Trade(char,5)
   GetNewContract(char)
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),0,0)
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),0,0)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charRep(char),0,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,0)
   eFoc(no_events)=1 
  EndIf
  ;buy talent
  If event=4 
   Repeat
    its=its+1 : satisfied=1 : char=Rnd(1,no_chars)
    If CrewMember(char,0) Or char=fedOwner(charStudio(char)) Then satisfied=0
    If charStudio(char)=fed Or charStudio(char)=6 Then satisfied=0
    If fedSize(charStudio(char))=<20 Then satisfied=0
    If charContract(char)=0 And its<100 Then satisfied=0
    If charContract(char)>30 And its<100 Then satisfied=0
    If charEvent(char)>0 And its<100 Then satisfied=0
   Until satisfied=1 Or its>1000
   eVariable(no_events)=charStudio(char)
   Trade(char,fed)
   GetNewContract(char)
   ResetNewValues(char)
   charNewAtt(char)=charNewAtt(char)+Rnd(-5,5)
   If charNewHap(char)<50 Then charNewHap(char)=50
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,0)
   CheckNewLimits(char)
   eChar(no_events)=char
   eFoc(no_events)=1 
  EndIf
  ;CAREER ISSUES
  ;top of the charts!
  If event=14 Or event=15 
   fedUnlocked(gamStudio(slot))=1
   gamAwards(slot)=gamAwards(slot)+1
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),100,0)
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),100,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,0)
   eFoc(no_events)=1 
  EndIf
  ;became millionaire!
  If event=18 
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,0)
   gamMillionaire(slot)=1 : eFoc(no_events)=1
  EndIf
  ;can't afford resources 
  If event=>19 And event=<24 Then gamResource(slot,event-18)=0
  ;sad to see friend leave / enemy arrive
  If event=25 Or event=26
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,0)
   eFoc(no_events)=1 
  EndIf
  ;happy to see friend arrive / enemy leave
  If event=27 Or event=28
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,0)
   eFoc(no_events)=1 
  EndIf
  ;schedule awards
  If event=30
   GetNextDate()
   If negDate>48 Then negDate=48
   gamSchedule(slot,negDate)=10
   gamExtras(slot,negDate)=1
  EndIf
  ;set cancelled
  If event=31 Or event=32
   eVariable(no_events)=gamSchedule(slot,GetDate())-20
   If event=31 Then gamSchedule(slot,GetDate())=0
   If event=32 Then gamExtras(slot,GetDate())=0
  EndIf
  ;scene fluctuations
  If event=>33 And event=<40 
   If event=33 Then sceneDir(slot,gamProject(slot),gamScene)=sceneDir(slot,gamProject(slot),gamScene)+1
   If event=34 Then sceneDir(slot,gamProject(slot),gamScene)=sceneDir(slot,gamProject(slot),gamScene)-1
   If event=35 Then sceneWri(slot,gamProject(slot),gamScene)=sceneWri(slot,gamProject(slot),gamScene)+1
   If event=36 Then sceneWri(slot,gamProject(slot),gamScene)=sceneWri(slot,gamProject(slot),gamScene)-1
   If event=37 Then scenePer(slot,gamProject(slot),gamScene)=scenePer(slot,gamProject(slot),gamScene)+1
   If event=38 Then scenePer(slot,gamProject(slot),gamScene)=scenePer(slot,gamProject(slot),gamScene)-1
   If event=39 Then sceneAct(slot,gamProject(slot),gamScene)=sceneAct(slot,gamProject(slot),gamScene)+1
   If event=40 Then sceneAct(slot,gamProject(slot),gamScene)=sceneAct(slot,gamProject(slot),gamScene)-1
   eVariable(no_events)=gamScene
  EndIf
  ;internal friendship
  If event=41
   Repeat 
    newbie=Rnd(1,CountCrew())
   Until gamCrew(slot,newbie)<>char And gamCrew(slot,newbie)<>charFriend(char)
   BecomeFriends(char,gamCrew(slot,newbie))
   If charFriend(char)=gamCrew(slot,1) Then limit=0 Else limit=1
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,limit)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,limit)
   eFoc(no_events)=1 
  EndIf
  ;internal rivalry
  If event=42
   Repeat 
    newbie=Rnd(1,CountCrew())
   Until gamCrew(slot,newbie)<>char And gamCrew(slot,newbie)<>charEnemy(char)
   BecomeEnemies(char,gamCrew(slot,newbie))
   If charEnemy(char)=gamCrew(slot,1) Then limit=0 Else limit=1
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,limit)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,limit)
   eFoc(no_events)=1 
  EndIf
  ;friendship boosts skills
  If event=43 
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   charNewDir(char)=charNewDir(char)+PursueValue(charDir(char),100,1)
   charNewWri(char)=charNewWri(char)+PursueValue(charWri(char),100,1)
   charNewPer(char)=charNewPer(char)+PursueValue(charPer(char),100,1)
   charNewAct(char)=charNewAct(char)+PursueValue(charAct(char),100,1)
   eFoc(no_events)=1 
  EndIf
  ;friendship boosts status
  If event=44 
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),100,1)
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),100,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   eFoc(no_events)=1 
  EndIf
  ;rivalry causes stress
  If event=45 
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,1)
   charNewDir(char)=charNewDir(char)+PursueValue(charDir(char),0,1)
   charNewWri(char)=charNewWri(char)+PursueValue(charWri(char),0,1)
   charNewPer(char)=charNewPer(char)+PursueValue(charPer(char),0,1)
   charNewAct(char)=charNewAct(char)+PursueValue(charAct(char),0,1)
   eFoc(no_events)=1 
  EndIf
  ;rivalry causes walk-out
  If event=46
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),0,0)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,0)
   charVacant(char)=1 : charVacant(charEnemy(char))=1 
   eFoc(no_events)=1 
  EndIf
  ;gain weight
  If event=47
   model=ModelType(char)
   If model=<3 Then charModel(char)=8
   If model=4 Then charModel(char)=10
   If model=5 Then charModel(char)=11
   If model=6 Then charModel(char)=12
   If model=8 Then charModel(char)=16
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),0,1)
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),0,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,1)  
   charNewPer(char)=charNewPer(char)+PursueValue(charPer(char),0,1)
   eFoc(no_events)=1 
  EndIf
  ;lose weight
  If event=48
   model=ModelType(char)
   If model=4 Then charModel(char)=1
   If model=5 Then charModel(char)=8
   If model=6 Then charModel(char)=10
   If model=7 Then charModel(char)=11
   If model=9 Then charModel(char)=13
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),100,1)
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),100,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)  
   charNewPer(char)=charNewPer(char)+PursueValue(charPer(char),100,1)
   eFoc(no_events)=1 
  EndIf
  ;failed to turn up
  If event=49 Then charVacant(char)=1
  ;turned up drunk
  If event=50
   charVacant(char)=1
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),0,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,1)
   eFoc(no_events)=1 
  EndIf
  ;arrested
  If event=51
   charVacant(char)=Rnd(2,10)
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),0,0)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,0)
   eFoc(no_events)=1 
  EndIf
  ;accident/illness
  If event=52 Or event=53
   charVacant(char)=Rnd(2,10)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,0)
   charNewDir(char)=charNewDir(char)+PursueValue(charDir(char),0,1)
   charNewWri(char)=charNewWri(char)+PursueValue(charWri(char),0,1)
   charNewPer(char)=charNewPer(char)+PursueValue(charPer(char),0,0)
   charNewAct(char)=charNewAct(char)+PursueValue(charAct(char),0,0)
   eFoc(no_events)=1 
  EndIf
  ;unhappy not used
  If event=56
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,1)
   eFoc(no_events)=1 
  EndIf
  ;extremely unhappy not used
  If event=57
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,0)
   charVacant(char)=1
   eFoc(no_events)=1 
  EndIf
  ;indy status affects popularity
  If event=58
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),0,0)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,1)
   eFoc(no_events)=1 
  EndIf
  ;indy status affects reputation
  If event=59
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),0,0)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,1)
   eFoc(no_events)=1 
  EndIf
  ;UNIVERSAL ISSUES
  ;external friendship
  If event=60
   Repeat
    newbie=Rnd(1,no_chars)
   Until newbie<>char And newbie<>gamCrew(slot,1) And newbie<>charFriend(char) And charStudio(newbie)=<5
   BecomeFriends(char,newbie)
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),100,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   eFoc(no_events)=1
  EndIf
  ;respect for player
  If event=61
   charFriend(char)=gamCrew(slot,1)
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),100,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   eFoc(no_events)=1
  EndIf
  ;external beef
  If event=62
   Repeat
    newbie=Rnd(1,no_chars)
   Until newbie<>char And newbie<>gamCrew(slot,1) And newbie<>charEnemy(char) And charStudio(newbie)=<5
   BecomeEnemies(char,newbie)
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),0,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,1)
   eFoc(no_events)=1
  EndIf
  ;beef with player
  If event=63
   charEnemy(char)=gamCrew(slot,1)
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),0,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,1)
   eFoc(no_events)=1
  EndIf
  ;spontaneous stat improvements >>>>
  If event=>64 And event=<69
   If event=65 Then limit=0 Else limit=1
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),100,limit)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,limit)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,limit)
   eFoc(no_events)=1
  EndIf
  If event=64 Then charNewPop(char)=charNewPop(char)+(PursueValue(charPop(char),100,0)*2) ;popularity
  If event=65 Then charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,0) ;attitude
  If event=66 Then charNewDir(char)=charNewDir(char)+(PursueValue(charDir(char),100,0)*2) ;direction
  If event=67 Then charNewWri(char)=charNewWri(char)+(PursueValue(charWri(char),100,0)*2) ;writing
  If event=68 Then charNewPer(char)=charNewPer(char)+(PursueValue(charPer(char),100,0)*2) ;performance
  If event=69 Then charNewAct(char)=charNewAct(char)+(PursueValue(charAct(char),100,0)*2) ;acting
  ;spontaneous stat deterioration <<<<
  If event=>70 And event=<75
   If event=71 Then limit=0 Else limit=1
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),0,limit)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,limit)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,limit)
   eFoc(no_events)=1
  EndIf
  If event=70 Then charNewPop(char)=charNewPop(char)+(PursueValue(charPop(char),0,0)*2) ;popularity
  If event=71 Then charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,0) ;attitude
  If event=72 Then charNewDir(char)=charNewDir(char)+(PursueValue(charDir(char),0,0)*2) ;direction
  If event=73 Then charNewWri(char)=charNewWri(char)+(PursueValue(charWri(char),0,0)*2) ;writing
  If event=74 Then charNewPer(char)=charNewPer(char)+(PursueValue(charPer(char),0,0)*2) ;performance
  If event=75 Then charNewAct(char)=charNewAct(char)+(PursueValue(charAct(char),0,0)*2) ;acting 
  ;reached peak
  If event=76
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),0,1)
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,1)
   charNewDir(char)=charNewDir(char)+PursueValue(charDir(char),0,1)
   charNewWri(char)=charNewWri(char)+PursueValue(charWri(char),100,1)
   charNewPer(char)=charNewPer(char)+PursueValue(charPer(char),0,1)
   charNewAct(char)=charNewAct(char)+PursueValue(charAct(char),100,1)
   eFoc(no_events)=1 
  EndIf 
  ;court cases
  If event=>77 And event=<83
   GetNextDate()
   If negDate=0 Then negDate=48
   gamSchedule(slot,negDate)=11
   gamCourtChar(slot,negDate)=char
   gamCourtProject(slot,negDate)=gamProject(slot) 
   If event=77 Then gamCourtTopic(slot,negDate)=1 ;sexual abuse
   If event=78 Then gamCourtTopic(slot,negDate)=2 ;unfair dismissal
   If event=79 Then gamCourtTopic(slot,negDate)=4 ;unpaid royalties
   If event=80 Then gamCourtTopic(slot,negDate)=7 ;career suicide
   If event=81 Then gamCourtTopic(slot,negDate)=5 ;righs to scene
   If event=82 Then gamCourtTopic(slot,negDate)=3 ;held prisoner
   If event=83 Then gamCourtTopic(slot,negDate)=6 ;rights to concept
   BecomeEnemies(char,gamCrew(slot,1))
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),0,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,0)
   eFoc(no_events)=1
  EndIf
  ;fatalities!
  If event=>90 And event=<94
   If CrewMember(char,slot) Then RemoveMember(char)
   Trade(char,6)
  EndIf
  ;STUDIO ISSUES
  ;new owner
  If event=100 
   Repeat 
    its=its+1 : char=fedRoster(fed,Rnd(1,fedSize(fed)))
   Until (CrewMember(char,0)=0 And char<>fedOwner(fed)) Or its>1000
   ResetNewValues(char)
   fedOwner(fed)=char
   charNewAtt(char)=charNewAtt(char)+Rnd(-5,5)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,0)
   charContract(char)=charContract(char)+15
   CheckNewLimits(char)
   eChar(no_events)=char
   eFoc(no_events)=1 
  EndIf
  ;promotional campaign
  If event=101
   For count=1 To 80
    If charStudio(chartChar(slot,count))=fed And chartValue(slot,count)>20
     chartValue(slot,count)=chartValue(slot,count)+10
    EndIf
   Next
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),100,1)
   charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),100,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   eFoc(no_events)=1
  EndIf
 EndIf ;if room
End Function

;----------------------------------------------------------------------
;/////////////////////// 10. NEWS PROCESS /////////////////////////////
;----------------------------------------------------------------------
Function NewsReports()
;prepare events
FindEvents()
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
foc=eFoc(1) : cyc=1
go=0 : gotim=-10 : keytim=0
While go=0

	Cls
	Repeat
	 elapsed=MilliSecs()-time
	Until elapsed
    ticks=elapsed/period
	tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PROCESS
    gotim=gotim+1
	If gotim>30 
	 If eChar(cyc)>0 Then AlterStats(eChar(cyc))
	 If KeyDown(1) Or MouseDown(1)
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
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gStudio(fed),400,65  
 ;show profile
 If eChar(cyc)>0 
  If gotim>10 Then DrawProfile(eChar(cyc),-1,-1,0)
  If gotim>25 Then HighlightStats(170,30)
 EndIf
 ;get context
 g=GetGender(eChar(cyc))
 ;CONSTRUCT NEWSPAPER
 If gotim>0
  ;mock-up
  headline$="HEADLINE!"
  DrawImage gNewspaper,400,370
  SetFont font(0) : Color 110,110,110
  Text 132,263,"The Nation's #1 Newspaper",0,1
  Text 440,263,textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot),1,1
  Text 635,263,"50 Cents",0,1
  ;photo display
  DrawNewsPhoto(cyc)
  ;contract issues
  SetFont fontNews(1) : Color 0,0,0
  If eEvent(cyc)=-1
   headline$="HOME ALONE"
   Text 405,520,fedName$(fed)+" have nothing to report...",1,1
  EndIf
  If eEvent(cyc)=1
   headline$="NEVER-ENDING STORY"
   Text 405,508,charName$(eChar(cyc))+" has renewed "+Lower$(His$(g))+" contract with "+fedName$(fed)+".",1,1
   Text 405,536,He$(g)+"'ll remain on the roster for the next "+charContract(eChar(cyc))+" weeks...",1,1
  EndIf
  If eEvent(cyc)=2
   headline$="MOVING ON"
   Text 405,508,charName$(eChar(cyc))+" has left "+fedName$(fed),1,1
   Text 405,536,"to pursue a career at "+fedName$(charStudio(eChar(cyc)))+"...",1,1
  EndIf
  If eEvent(cyc)=3
   headline$="BACK TO BASICS"
   Text 405,508,charName$(eChar(cyc))+" has been released from "+fedName$(fed)+".",1,1
   Text 405,536,He$(g)+"'ll have to find permanent work elsewhere...",1,1
  EndIf
  If eEvent(cyc)=4
   headline$="SHOW ME THE MONEY!"
   Text 405,508,fedName$(fed)+" have bought "+charName$(eChar(cyc))+" from",1,1
   Text 405,536,fedName$(eVariable(cyc))+" and signed "+Him$(g)+" to a major deal...",1,1
  EndIf
  ;urgent career incidents
  If eEvent(cyc)=10
   headline$="BUSINESS AS USUAL"
   Text 405,508,charName$(eChar(cyc))+" has returned from "+Lower$(His$(g))+" absence.",1,1
   Text 405,536,He$(g)+" should be available to work as normal...",1,1
  EndIf
  If eEvent(cyc)=11 And eChar(cyc)=gamCrew(slot,1)
   headline$="THE END IS NEAR"
   Text 405,508,"Your contract with "+fedName$(fed)+" expires soon!",1,1
   Text 405,536,"Consider your future with the studio...",1,1
  EndIf
  If eEvent(cyc)=11 And eChar(cyc)<>gamCrew(slot,1)
   headline$="THE END IS NEAR"
   Text 405,508,charName$(eChar(cyc))+"'s contract expires next week!",1,1
   Text 405,536,"Make use of "+Him$(g)+" while "+Lower$(He$(g))+"'s available...",1,1
  EndIf
  If eEvent(cyc)=12 And eChar(cyc)=gamCrew(slot,1)
   headline$="JUDGEMENT DAY"
   Text 405,508,"Your contract with "+fedName$(fed)+" has expired!",1,1
   Text 405,536,"There'll be a meeting later to discuss your future...",1,1
  EndIf
  If eEvent(cyc)=12 And eChar(cyc)<>gamCrew(slot,1)
   headline$="JUDGEMENT DAY"
   Text 405,508,charName$(eChar(cyc))+"'s contract has expired!",1,1
   Text 405,536,"There'll be a meeting later to discuss "+Lower$(His$(g))+" future...",1,1
  EndIf
  If eEvent(cyc)=13
   headline$="HAPPY NEW YEAR!"
   Text 405,508,"A new year is upon us! You are now "+charAge(eChar(cyc))+" years old,",1,1
   Text 405,536,"and have been in the movie business for "+gamExperience(slot)+" weeks...",1,1
  EndIf
  If eEvent(cyc)=14
   headline$="KING OF THE WORLD!"
   Text 405,508,"Congratulations on taking '"+projTitle$(slot,eVariable(cyc))+"'",1,1
   Text 405,536,"to the top of the box office charts!",1,1
  EndIf
  If eEvent(cyc)=15
   headline$="KING OF THE WORLD!"
   Text 405,508,"Congratulations on making '"+projTitle$(slot,eVariable(cyc))+"'",1,1
   Text 405,536,"the best selling DVD on the market!",1,1
  EndIf
  If eEvent(cyc)=16
   headline$="END OF THE LINE"
   Text 405,508,"'"+projTitle$(slot,eVariable(cyc))+"' seems to have run its course",1,1
   Text 405,536,"and will now be withdrawn from theatres...",1,1
  EndIf
  If eEvent(cyc)=17
   headline$="END OF THE LINE"
   Text 405,508,"'"+projTitle$(slot,eVariable(cyc))+"' seems to have run its course",1,1
   Text 405,536,"and will now be withdrawn from the DVD market...",1,1
  EndIf 
  If eEvent(cyc)=18
   headline$="MILLION DOLLAR MAN"
   Text 405,508,"Congratulations on becoming a MILLIONAIRE! After "+gamExperience(slot)+" weeks in",1,1
   Text 405,536,"the business, you have amassed a fortune of $"+GetFigure$(gamBank(slot))+"...",1,1
  EndIf
  If eEvent(cyc)=>19 And eEvent(cyc)=<24
   headline$="REPOSSESSED"
   Text 405,508,"Due to your poor financial status, the '"+resName$(eEvent(cyc)-18)+"'",1,1
   Text 405,536,"resource has been withdrawn from your production...",1,1
  EndIf 
  If eEvent(cyc)=25
   headline$="MISSING YOU"
   Text 405,508,charName$(eChar(cyc))+" was sad to see "+charName$(charFriend(eChar(cyc)))+" leave.",1,1
   Text 405,536,"They had become good friends while working together...",1,1
  EndIf
  If eEvent(cyc)=26
   headline$="LIVING WITH THE ENEMY"
   Text 405,508,charName$(eChar(cyc))+" was annoyed to see "+charName$(charEnemy(eChar(cyc)))+" arrive.",1,1
   Text 405,536,"They've had problems with each other in the past...",1,1
  EndIf
  If eEvent(cyc)=27
   headline$="FRIENDS REUNITED"
   Text 405,508,charName$(eChar(cyc))+" was glad to see "+charName$(charFriend(eChar(cyc)))+" arrive.",1,1
   Text 405,536,"They're already good friends from other projects!",1,1
  EndIf
  If eEvent(cyc)=28
   headline$="HIT THE ROAD, JACK!"
   Text 405,508,charName$(eChar(cyc))+" was glad to see "+charName$(charEnemy(eChar(cyc)))+" leave!",1,1
   Text 405,536,"Neither of them had enjoyed working together...",1,1
  EndIf
  ;random career incidents
  If eEvent(cyc)=30
   headline$="BEST OF THE BEST"
   Text 405,508,"The MDickie Awards will take place on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"!",1,1
   Text 405,536,"Attend the event to see if your work will be honoured...",1,1
   If eCharged(cyc)=0 Then PlaySound sPopReact(5) : eCharged(cyc)=1
  EndIf
  If eEvent(cyc)=31
   headline$="SET TO GO"
   Text 405,508,"Due to technical problems, the '"+setName$(eVariable(cyc))+"' set that",1,1
   Text 405,536,"you booked for this week will not be available...",1,1
  EndIf
  If eEvent(cyc)=32
   headline$="SILENT FILM"
   Text 405,508,"The extras that were booked for the '"+setName$(eVariable(cyc))+"' set",1,1
   Text 405,536,"have failed to turn up due to a scheduling mix-up...",1,1
  EndIf
  If eEvent(cyc)=33
   headline$="TEST OF TIME"
   Text 405,508,"In hindsight, the "+textCount$(eVariable(cyc))+" scene of '"+projTitle$(slot,gamProject(slot))+"'",1,1
   Text 405,536,"is better directed than was first thought!",1,1
  EndIf
  If eEvent(cyc)=34
   headline$="TEST OF TIME"
   Text 405,508,"In hindsight, the "+textCount$(eVariable(cyc))+" scene of '"+projTitle$(slot,gamProject(slot))+"'",1,1
   Text 405,536,"isn't as well directed as it appears...",1,1
  EndIf
  If eEvent(cyc)=35
   headline$="TEST OF TIME"
   Text 405,508,"In hindsight, the "+textCount$(eVariable(cyc))+" scene of '"+projTitle$(slot,gamProject(slot))+"'",1,1
   Text 405,536,"is better written than was first thought!",1,1
  EndIf
  If eEvent(cyc)=36
   headline$="TEST OF TIME"
   Text 405,508,"In hindsight, the "+textCount$(eVariable(cyc))+" scene of '"+projTitle$(slot,gamProject(slot))+"'",1,1
   Text 405,536,"isn't as well written as it appears...",1,1
  EndIf
  If eEvent(cyc)=37
   headline$="TEST OF TIME"
   Text 405,508,"In hindsight, the "+textCount$(eVariable(cyc))+" scene of '"+projTitle$(slot,gamProject(slot))+"'",1,1
   Text 405,536,"is more entertaining than it first appeared!",1,1
  EndIf
  If eEvent(cyc)=38
   headline$="TEST OF TIME"
   Text 405,508,"In hindsight, the "+textCount$(eVariable(cyc))+" scene of '"+projTitle$(slot,gamProject(slot))+"'",1,1
   Text 405,536,"isn't as entertaining as it appeared...",1,1
  EndIf
  If eEvent(cyc)=39
   headline$="TEST OF TIME"
   Text 405,508,"In hindsight, the "+textCount$(eVariable(cyc))+" scene of '"+projTitle$(slot,gamProject(slot))+"'",1,1
   Text 405,536,"is more dramatic than it first appeared!",1,1
  EndIf
  If eEvent(cyc)=40
   headline$="TEST OF TIME"
   Text 405,508,"In hindsight, the "+textCount$(eVariable(cyc))+" scene of '"+projTitle$(slot,gamProject(slot))+"'",1,1
   Text 405,536,"isn't as dramatic as it appeared...",1,1
  EndIf
  If eEvent(cyc)=41 And charFriend(eChar(cyc))=gamCrew(slot,1)
   headline$="LOYALTY POINTS"
   Text 405,508,charName$(eChar(cyc))+" has become a big fan of your work",1,1
   Text 405,536,"and considers it an honour to work for you!",1,1
  EndIf
  If eEvent(cyc)=41 And charFriend(eChar(cyc))<>gamCrew(slot,1)
   headline$="SOUL MATES"
   Text 405,508,charName$(eChar(cyc))+" and "+charName$(charFriend(eChar(cyc)))+" have developed",1,1
   Text 405,536,"a close friendship while working together...",1,1
  EndIf
  If eEvent(cyc)=42 And charEnemy(eChar(cyc))=gamCrew(slot,1)
   headline$="REBEL WITHOUT A CAUSE"
   Text 405,508,charName$(eChar(cyc))+" has grown to resent your leadership",1,1
   Text 405,536,"and has very little respect for your work...",1,1
  EndIf
  If eEvent(cyc)=42 And charEnemy(eChar(cyc))<>gamCrew(slot,1)
   headline$="RAGING BULLS"
   Text 405,508,charName$(eChar(cyc))+" and "+charName$(charEnemy(eChar(cyc)))+" have developed",1,1
   Text 405,536,"a heated rivalry while working together...",1,1
  EndIf
  If eEvent(cyc)=43
   headline$="THE DREAM TEAM"
   Text 405,508,"Working with "+charName$(charFriend(eChar(cyc)))+" seems to have",1,1
   Text 405,536,"helped "+charName$(eChar(cyc))+" to develop "+Lower$(His$(g))+" skills!",1,1
  EndIf
  If eEvent(cyc)=44
   headline$="THE DYNAMIC DUO"
   Text 405,508,charName$(eChar(cyc))+"'s friendship with "+charName$(charFriend(eChar(cyc)))+" seems",1,1
   Text 405,536,"to be having a positive effect on "+Lower$(His$(g))+" profile!",1,1
  EndIf
  If eEvent(cyc)=45
   headline$="TENSION IN THE AIR"
   Text 405,508,charName$(eChar(cyc))+"'s intense rivalry with "+charName$(charEnemy(eChar(cyc))),1,1
   Text 405,536,"is causing "+Him$(g)+" to lose focus on "+Lower$(His$(g))+" work...",1,1
  EndIf
  If eEvent(cyc)=46
   headline$="BOILING POINT"
   Text 405,508,charName$(eChar(cyc))+" came to blows with "+charName$(charEnemy(eChar(cyc)))+" this",1,1
   Text 405,536,"morning - causing them both to storm out of the studio!",1,1
  EndIf
  If eEvent(cyc)=47
   headline$="COACH POTATO"
   Text 405,508,charName$(eChar(cyc))+" seems to have gained weight!",1,1
   Text 405,536,"The new look has compromised "+Lower$(His$(g))+" appeal...",1,1
  EndIf
  If eEvent(cyc)=48
   headline$="BEAUTIFUL PEOPLE"
   Text 405,508,charName$(eChar(cyc))+" seems to have lost weight!",1,1
   Text 405,536,"The new look has enhanced "+Lower$(His$(g))+" appeal...",1,1
  EndIf
  If eEvent(cyc)=49
   headline$="MISSING IN ACTION"
   Text 405,508,charName$(eChar(cyc))+" has failed to turn up for work!",1,1
   Text 405,536,"Production will have to go ahead without "+Him$(g)+"...",1,1
  EndIf
  If eEvent(cyc)=50
   headline$="UNDER THE INFLUENCE"
   Text 405,508,charName$(eChar(cyc))+" has turned up to the studio DRUNK!",1,1
   Text 405,536,"Production will have to go ahead without "+Him$(g)+"...",1,1
  EndIf
  If eEvent(cyc)=51
   headline$="LOCKED DOWN" : ChannelPitch chTheme,40000
   Text 405,508,charName$(eChar(cyc))+" has been arrested! "+He$(g)+"'ll be",1,1
   Text 405,536,"unavailable until the matter has been resolved...",1,1
  EndIf
  If eEvent(cyc)=52
   headline$="CLOSE SHAVE" : ChannelPitch chTheme,40000
   Text 405,508,charName$(eChar(cyc))+" has been involved in an accident!",1,1
   Text 405,536,"The injuries will keep "+Him$(g)+" out of action for "+charVacant(eChar(cyc))+" weeks...",1,1
  EndIf
  If eEvent(cyc)=53
   headline$="HEALTH SCARE" : ChannelPitch chTheme,40000
   Text 405,508,charName$(eChar(cyc))+" has been taken seriously ill!",1,1
   Text 405,536,His$(g)+" treatment will keep "+Him$(g)+" out of action for "+charVacant(eChar(cyc))+" weeks...",1,1
  EndIf
  If eEvent(cyc)=54
   headline$="THE PEOPLE'S CHAMPION"
   Text 405,508,"'"+chartTitle$(slot,eVariable(cyc))+"' has captured the public's",1,1
   Text 405,536,"imagination and is enjoying great word-of-mouth!",1,1
  EndIf
  If eEvent(cyc)=55
   headline$="COMMERCIAL DISASTER"
   Text 405,508,"'"+chartTitle$(slot,eVariable(cyc))+"' hasn't gone down well with",1,1
   Text 405,536,"the public and is suffering from bad word-of-mouth...",1,1
  EndIf
  If eEvent(cyc)=56
   headline$="OUT IN THE COLD"
   Text 405,508,charName$(eChar(cyc))+" is a little annoyed that",1,1
   Text 405,536,Lower$(He$(g))+" wasn't put to use last week...",1,1
  EndIf
  If eEvent(cyc)=57
   headline$="NOT WANTED"
   Text 405,508,charName$(eChar(cyc))+" was so upset about not being",1,1
   Text 405,536,"used last week that "+Lower$(He$(g))+" hasn't turned up today!",1,1
  EndIf
  If eEvent(cyc)=58
   headline$="OLD NEWS"
   Text 405,508,"Your independent status is having a negative effect",1,1
   Text 405,536,"on your popularity as a producer...",1,1
  EndIf
  If eEvent(cyc)=59
   headline$="DAMAGED GOODS"
   Text 405,508,"Your independent status is having a negative effect",1,1
   Text 405,536,"on your reputation as a credible producer...",1,1
  EndIf
  ;universal incidents
  If eEvent(cyc)=60
   headline$="MUTUAL ADMIRATION"
   Text 405,508,charName$(eChar(cyc))+" of "+fedName$(fed)+" has become good",1,1
   Text 405,536,"friends with "+charName$(charFriend(eChar(cyc)))+" of "+fedName$(charStudio(charFriend(eChar(cyc))))+"...",1,1
  EndIf
  If eEvent(cyc)=61
   headline$="MUTUAL ADMIRATION"
   Text 405,508,charName$(eChar(cyc))+" of "+fedName$(fed)+" made a point",1,1
   Text 405,536,"of praising your work in a recent TV interview!",1,1
  EndIf
  If eEvent(cyc)=62
   headline$="RAGING BULLS"
   Text 405,508,charName$(eChar(cyc))+" of "+fedName$(fed)+" has developed a",1,1
   Text 405,536,"heated rivalry with "+charName$(charEnemy(eChar(cyc)))+" of "+fedName$(charStudio(charEnemy(eChar(cyc))))+"!",1,1
  EndIf
  If eEvent(cyc)=63
   headline$="RAGING BULL"
   Text 405,508,charName$(eChar(cyc))+" of "+fedName$(fed)+" made a point",1,1
   Text 405,536,"of criticizing your work in a recent TV interview!",1,1
  EndIf
  If eEvent(cyc)=64
   headline$="THE NEXT BIG THING"
   Text 405,508,charName$(eChar(cyc))+" is being praised by the press, and",1,1
   Text 405,536,"the positive publicity has generated quite a buzz!",1,1
  EndIf
  If eEvent(cyc)=65
   headline$="THE PASSION"
   Text 405,508,charName$(eChar(cyc))+" has developed a positive attitude,",1,1
   Text 405,536,"and has vowed to put more effort into "+Lower$(His$(g))+" career!",1,1
  EndIf
  If eEvent(cyc)=66
   headline$="RIGHT DIRECTION"
   Text 405,508,charName$(eChar(cyc))+" has taken a greater interest in",1,1
   Text 405,536,"directing, and has improved "+Lower$(His$(g))+" skills considerably!",1,1
  EndIf
  If eEvent(cyc)=67
   headline$="THE WRITE STUFF"
   Text 405,508,charName$(eChar(cyc))+" has taken a passionate interest",1,1
   Text 405,536,"in writing, and has improved "+Lower$(His$(g))+" skills considerably!",1,1
  EndIf
  If eEvent(cyc)=68
   headline$="FIGHTING FIT"
   Text 405,508,charName$(eChar(cyc))+" has been working out, and has",1,1
   Text 405,536,"become a much more dynamic performer as a result!",1,1
  EndIf
  If eEvent(cyc)=69
   headline$="ACTING UP"
   Text 405,508,charName$(eChar(cyc))+" has been takings acting lessons,",1,1
   Text 405,536,"and has become much more articulate as a result!",1,1
  EndIf
  If eEvent(cyc)=70
   headline$="FIGURE OF FUN"
   Text 405,508,charName$(eChar(cyc))+" is being criticised by the press,",1,1
   Text 405,536,"and the negative publicity has tarnished "+Lower$(His$(g))+" appeal...",1,1
  EndIf
  If eEvent(cyc)=71
   headline$="OFF THE RAILS"
   Text 405,508,charName$(eChar(cyc))+" seems to be losing "+Lower$(His$(g))+" way, and has",1,1
   Text 405,536,"become more troublesome and unhappy than usual...",1,1
  EndIf
  If eEvent(cyc)=72
   headline$="WRONG DIRECTION"
   Text 405,508,charName$(eChar(cyc))+" seems to be losing "+Lower$(His$(g))+" ability to direct.",1,1
   Text 405,536,He$(g)+" doesn't feel as creative as "+Lower$(He$(g))+" used to...",1,1
  EndIf
  If eEvent(cyc)=73
   headline$="WRITTEN OFF"
   Text 405,508,charName$(eChar(cyc))+" seems to be losing "+Lower$(His$(g))+" ability to write.",1,1
   Text 405,536,His$(g)+" ideas aren't as inspired as they used to be...",1,1
  EndIf
  If eEvent(cyc)=74
   headline$="FLESH IS WEAK"
   Text 405,508,charName$(eChar(cyc))+" seems to be losing "+Lower$(His$(g))+" ability to perform.",1,1
   Text 405,536,He$(g)+" doesn't feel as energetic as "+Lower$(He$(g))+" used to...",1,1
  EndIf
  If eEvent(cyc)=75
   headline$="PLAYED OUT"
   Text 405,508,charName$(eChar(cyc))+" seems to be losing "+Lower$(His$(g))+" ability to act.",1,1
   Text 405,536,His$(g)+" delivery isn't as passionate as it used to be...",1,1
  EndIf
  If eEvent(cyc)=76
   headline$="MAKE OR BREAK?"
   Text 405,508,"At the age of "+charAge(eChar(cyc))+", "+charName$(eChar(cyc))+" has reached",1,1
   Text 405,536,"a pivotal moment in "+Lower$(His$(g))+" career...",1,1
  EndIf
  If eEvent(cyc)=77
   headline$="SEX SCANDAL!" : ChannelPitch chTheme,40000
   Text 405,505,charName$(eChar(cyc))+" claims that you sexually abused",1,1
   Text 405,530,Him$(g)+" while "+Lower$(He$(g))+" worked for you! The matter will be",1,1
   Text 405,555,"settled in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=78
   headline$="UNFAIR DISMISSAL" : ChannelPitch chTheme,40000
   Text 405,505,charName$(eChar(cyc))+" is convinced that "+Lower$(His$(g))+" recent",1,1
   Text 405,530,"termination violated "+Lower$(His$(g))+" rights! The matter will",1,1
   Text 405,555,"be settled in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=79
   headline$="ROYAL FLUSH" : ChannelPitch chTheme,40000
   Text 405,505,charName$(eChar(cyc))+" claims that "+Lower$(His$(g))+" termination",1,1
   Text 405,530,"was designed to cheat "+Him$(g)+" out of royalties?! The matter",1,1
   Text 405,555,"will be settled in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=80
   headline$="CAREER KILLER" : ChannelPitch chTheme,40000
   Text 405,505,charName$(eChar(cyc))+" claims that "+Lower$(His$(g))+" lucrative",1,1
   Text 405,530,"career was ruined under your guidance! The matter will",1,1
   Text 405,555,"be settled in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=81
   headline$="FINDERS KEEPERS" : ChannelPitch chTheme,40000
   Text 405,505,charName$(eChar(cyc))+" is claiming the rights to a",1,1
   Text 405,530,"scene from '"+projTitle$(slot,gamProject(slot))+"'! The matter will",1,1
   Text 405,555,"be settled in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=82
   headline$="HOSTAGE NEGOTIATIONS" : ChannelPitch chTheme,40000
   Text 405,505,charName$(eChar(cyc))+" claims that you're abusing",1,1
   Text 405,530,"your authority over the crew! "+He$(g)+"'s taking the",1,1
   Text 405,555,"matter to court in order to be released...",1,1
  EndIf
  If eEvent(cyc)=83
   headline$="SCENE BEFORE" : ChannelPitch chTheme,40000
   Text 405,505,charName$(eChar(cyc))+" of "+fedName$(fed)+" claims that",1,1
   Text 405,530,"'"+projTitle$(slot,gamProject(slot))+"' steals ideas from "+Lower$(His$(g))+" work!",1,1
   Text 405,555,"The matter will go before a judge soon...",1,1
  EndIf
  ;fatalities
  If eEvent(cyc)=90
   headline$="LEGEND PASSES AWAY" : ChannelPitch chTheme,40000
   Text 405,505,charName$(eChar(cyc))+" was found dead at "+Lower$(His$(g))+" home last night.",1,1
   Text 405,530,"The "+charAge(eChar(cyc))+" year old is thought to have died of natural causes.",1,1
   Text 405,555,His$(g)+" contribution to the movie industry will never be forgotten...",1,1
  EndIf
  If eEvent(cyc)=91
   headline$="OVERDOSE TRAGEDY" : ChannelPitch chTheme,40000
   Text 405,505,charName$(eChar(cyc))+" was found dead at "+Lower$(His$(g))+" home last night.",1,1
   Text 405,530,"The "+charAge(eChar(cyc))+" year old is thought to have died of a drug overdose.",1,1
   Text 405,555,His$(g)+" hedonistic lifestyle finally caught up with "+Him$(g)+"...",1,1
  EndIf
  If eEvent(cyc)=92
   headline$="SUICIDE SHOCK" : ChannelPitch chTheme,40000
   Text 405,505,charName$(eChar(cyc))+" was found dead at "+Lower$(His$(g))+" home last night.",1,1
   Text 405,530,"The "+charAge(eChar(cyc))+" year old had become increasingly disenchanted",1,1
   Text 405,555,"with "+Lower$(His$(g))+" life, and is thought to have committed suicide...",1,1
  EndIf
  If eEvent(cyc)=93
   headline$="MURDER MYSTERY" : ChannelPitch chTheme,40000
   Text 405,505,charName$(eChar(cyc))+" was found dead near "+Lower$(His$(g))+" home last night.",1,1
   Text 405,530,"The "+charAge(eChar(cyc))+" year old had suffered several gunshot wounds",1,1
   Text 405,555,"following a dispute with '"+charName$(charEnemy(eChar(cyc)))+"' of "+fedName$(charStudio(charEnemy(eChar(cyc))))+"...",1,1
  EndIf
  If eEvent(cyc)=94
   headline$="GONE TOO SOON" : ChannelPitch chTheme,40000
   Text 405,505,charName$(eChar(cyc))+" has been involved in a serious accident.",1,1
   Text 405,530,He$(g)+" was rushed to hospital, but surgeons couldn't resuscitate "+Him$(g)+".",1,1
   Text 405,555,charName$(eChar(cyc))+" has died as a result of "+Lower$(His$(g))+" injuries. "+He$(g)+" was "+charAge(eChar(cyc))+"...",1,1
  EndIf
  ;studio issues
  If eEvent(cyc)=100
   headline$="NEW KING IN TOWN"
   Text 405,508,charName$(eChar(cyc))+" has been appointed as the",1,1
   Text 405,536,"new boss of "+fedName$(fed)+"...",1,1
  EndIf
  If eEvent(cyc)=101
   headline$="EMPIRE STRIKES BACK"
   Text 405,505,charName$(eChar(cyc))+" has launched a multi-million",1,1
   Text 405,530,"dollar advertising campaign for "+fedName$(fed)+"!",1,1
   Text 405,555,"Their current releases can expect more chart success...",1,1
  EndIf
  If eEvent(cyc)=121
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to attain a character",1,1
   Text 405,536,"with a 'Popularity' rating of at least 80%...",1,1
  EndIf
  If eEvent(cyc)=122
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to attain a character",1,1
   Text 405,536,"with a 'Reputation' rating of at least 80%...",1,1
  EndIf
  If eEvent(cyc)=123
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to attain a character",1,1
   Text 405,536,"with 'Directing' skills of at least 80%...",1,1
  EndIf
  If eEvent(cyc)=124
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to attain a character",1,1
   Text 405,536,"with 'Writing' skills of at least 80%...",1,1
  EndIf
  If eEvent(cyc)=125
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to attain a character",1,1
   Text 405,536,"with 'Performing' skills of at least 80%...",1,1
  EndIf
  If eEvent(cyc)=126
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to attain a character",1,1
   Text 405,536,"with 'Acting' skills of at least 80%...",1,1
  EndIf
  If eEvent(cyc)=127
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to remove",1,1
   Text 405,536,charName$(gamTarget(slot))+" from the roster...",1,1
  EndIf
  If eEvent(cyc)=128
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to assemble",1,1
   Text 405,536,"a complete team of 8 crew members...",1,1
  EndIf
  If eEvent(cyc)=129
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to produce a",1,1
   Text 405,536,"script of at least 4-star directing...",1,1
  EndIf
  If eEvent(cyc)=130
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to produce a",1,1
   Text 405,536,"script of at least 4-star writing...",1,1
  EndIf
  If eEvent(cyc)=131
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to produce a",1,1
   Text 405,536,"scene of at least 4-star entertainment...",1,1
  EndIf
  If eEvent(cyc)=132
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to produce a",1,1
   Text 405,536,"scene of at least 4-star acting...",1,1
  EndIf
  If eEvent(cyc)=133
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to sort out",1,1
   Text 405,536,"your finances and get out of debt!",1,1
  EndIf
  If eEvent(cyc)=134
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to complete",1,1
   Text 405,536,"'"+projTitle$(slot,gamTarget(slot))+"' before your contract expires!",1,1
  EndIf
  If eEvent(cyc)=135
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to sign with",1,1
   Text 405,536,"a major studio before it's too late!",1,1
  EndIf
  If eEvent(cyc)=136
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to release",1,1
   Text 405,536,"'"+projTitle$(slot,gamTarget(slot))+"' as soon as possible!",1,1
  EndIf
  If eEvent(cyc)=137
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to recruit a",1,1
   Text 405,536,"female crew member as soon as possible...",1,1
  EndIf
  If eEvent(cyc)=138
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to recruit a",1,1
   Text 405,536,"black crew member as soon as possible...",1,1
  EndIf
  ;display headline
  SetFont fontNews(2) : Color 0,0,0
  Text 405,305,headline$,1,1
 EndIf
 ;inst 
 SetFont font(1)
 If gotim>50 Then Outline(">>> CLICK or ESCAPE to proceed >>>",400,580,130,130,130,255,255,255)
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;reset destinies
If fed=>5
 
EndIf
;proceed
fed=fed+1
If fed=>6
 ;reset destinies
 PlaySound sMenuGo 
 For char=1 To no_chars
  charWorked(char)=0
  charVariable(char,slot)=0
 Next
 ;detour to meetings
 RiskNegotiations()
 RiskMeetings()
 SaveProgress()
 SaveWorld()
 SaveChars()
 If screen<>16 Then screen=9 
Else 
 ;next studio
 PlaySound sMenuSelect
 screen=10
EndIf
End Function

;---------------------------------------------------------------------
;////////////////////////// ??. REVIEWS //////////////////////////////
;---------------------------------------------------------------------
Function ReviewProject(project)
;obtain scores
revDir=ProjectRating(project,1)
revWri=ProjectRating(project,2)
revPer=ProjectRating(project,3)
revAct=ProjectRating(project,4)
;combine scores
If projGenre(slot,project)=0 Then revTotal=(revPer*2)+(revAct*2) ;mixed
If projGenre(slot,project)=1 Then revTotal=(revPer*3)+revAct ;action
If projGenre(slot,project)=2 Then revTotal=revPer+(revAct*3) ;drama
floater#=Float(revTotal)/3.75
revTotal=Floor(floater#)
If revTotal<1 Then revTotal=1
If revTotal>5 Then revTotal=5
;get movie shots
If project<>gamProject(slot) Then LoadScenes(project)
revShotA=Rnd(1,5)
Repeat
 revShotB=Rnd(1,5)
Until revShotB<>revShotA
;mix variations
revVarA=Rnd(1,4)
revVarB=Rnd(1,4)
revVarC=Rnd(1,4)
;get reviewer
randy=Rnd(-5,10)
If randy=<1 Then reviewer$="John Osborne"
If randy=2 Then reviewer$="Dan Walker"
If randy=3 Then reviewer$="Gareth May"
If randy=4 Then reviewer$="Matthew Killip"
If randy=5 Then reviewer$="Stewart Dearden"
If randy=6 Then reviewer$="Leon O'Mahoney"
If randy=7 Then reviewer$="Gordan Chan"
If randy=8 Then reviewer$="Kevin Vessey"
If randy=9 Then reviewer$="Rachel Cox"
If randy=10 Then reviewer$="Duncan Heath"
;get contributors
revDirector$=charName$(GetStar(project,1))
revWriter$=charName$(GetStar(project,2))
revStar$=charName$(GetStar(project,3))
;CHARACTER CHANGES
no_plays=CountCrew()
For cyc=1 To no_plays
 char=gamCrew(slot,cyc)
 ;reset values
 ResetOldValues(char)
 ResetNewValues(char)
 ;status effects
 charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),statLevel(revPer),0)
 charNewRep(char)=charNewRep(char)+PursueValue(charRep(char),statLevel(revAct),0)
 charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),statLevel(revAct),0) 
 charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),statLevel(revPer),0) 
 ;skill effects
 charNewDir(char)=charNewDir(char)+PursueValue(charDir(char),statLevel(revPer),1)
 charNewWri(char)=charNewWri(char)+PursueValue(charWri(char),statLevel(revAct),1)
 charNewPer(char)=charNewPer(char)+PursueValue(charPer(char),statLevel(revPer),1) 
 charNewAct(char)=charNewAct(char)+PursueValue(charAct(char),statLevel(revAct),1)
 ;block improvements for the old
 If charAge(char)=>optOldAge
  If charNewPer(char)>charPer(char) Then charNewPer(char)=charPer(char)
  If charNewAct(char)>charAct(char) Then charNewAct(char)=charAct(char)
 EndIf
 ;limit changes
 CheckNewLimits(char)
Next
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
foc=9 : cyc=0
go=0 : gotim=-30 : keytim=0
While go=0

	Cls
	Repeat
	 elapsed=MilliSecs()-time
	Until elapsed
    ticks=elapsed/period
	tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PROCESS
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;find next subject
	 If foc=9 And cyc=<no_plays 
	  PlaySound sMenuSelect
	  cyc=cyc+1 : foc=1
	  If cyc>no_plays Then cyc=9
	  keytim=30 : gotim=0
	 EndIf
	 ;administer changes
	 If cyc=>1 And cyc=<no_plays 
	  AlterStats(gamCrew(slot,cyc))
	  ;speed up
	  If (KeyDown(1) Or MouseDown(1)) And keytim>1 Then keytim=1
	 EndIf
	 ;leave
	 If cyc=9 And keytim=0
	  If KeyDown(1) Or MouseDown(1) Then go=1
	 EndIf
	EndIf
	
	;reaction
	If gotim=-10 Then PlaySound sPaper
	If gotim=-5 Then PlaySound sPopReact(revTotal) : PlaySound sArtReact(revTotal)  
	
 UpdateWorld
 Next 
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(2),400,65 
 ;show profiles
 If cyc=>1 And cyc=<8 Then DrawProfile(gamCrew(slot,cyc),-1,-1,0)
 If cyc=9 Then DrawProfile(gamCrew(slot,1),-1,-1,0)
 ;highlighters
 If cyc=>1 And cyc=<8 And gotim>20 Then HighlightStats(170,30)
 ;MAGAZINE REVIEW
 If gotim>-10
  ;images
  DrawImage gMagazine,400,370
  DrawImage sceneShot(revShotA),580,335
  DrawImage sceneShot(revShotB),220,460
  ;paper header
  SetFont font(0) : Color 100,100,100
  Text 130,165,"Popscene Magascene",0,1
  dateline$=textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot)
  Text 400,165,dateline$,1,1 
  Text 610,165,"movies@popscene.com",1,1
  ;article header
  SetFont font(1) : Color 70,70,70
  Text 405,255,reviewer$+" presides over the latest releases...",1,1
  SetFont font(2) : Color 0,0,0
  Text 150,305,projTitle$(slot,project),0,1
  placer=200+StringWidth(projTitle$(slot,project))
  If placer<300 Then placer=300
  DrawImage gStars(revTotal),placer,311 
  SetFont font(0) : Color 100,100,100
  Text 150,320,fedName$(gamStudio(slot)),0,1
  SetFont font(0) : Color 0,0,0
  Text 150,345,"Directed by "+revDirector$,0,1
  Text 320,345,"Written by "+revWriter$,0,1
  Text 150,365,"Produced by "+charName$(gamCrew(slot,1)),0,1
  Text 320,365,"Starring "+revStar$,0,1
  ;ENTERTAINMENT LINES
  x=485
  SetFont font(1) : Color 0,0,0
  ;performance level 1
  If revPer=1 And revDir=1 
   Text x,415,"This movie is so poorly conceived and badly directed",1,1
   Text x,435,"that the brave cast don't even get a chance to shine.",1,1
  EndIf
  If revPer=1 And revDir=2 
   Text x,415,"Here we have a dreadfully dull and lifeless movie,",1,1
   Text x,435,"tortured by weak direction and even weaker performances.",1,1
  EndIf
  If revPer=1 And revDir=3
   Text x,415,"The performances in this movie are so awful that",1,1
   Text x,435,"they can't even satisfy the director's modest vision.",1,1
  EndIf
  If revPer=1 And revDir=4 
   Text x,415,"The director of this film had a passionate vision,",1,1
   Text x,435,"but the actors mock it with woeful performances.",1,1
  EndIf
  If revPer=1 And revDir=5 
   Text x,415,"This movie's fantastic concept and incredible direction",1,1
   Text x,435,"are squandered by some unforgivably bad performances.",1,1
  EndIf
  ;performance level 2
  If revPer=2 And revDir=<2 And revVarA=<2 
   Text x,415,"As a piece of entertainment, this movie is frustratingly",1,1
   Text x,435,"weak - suffering under a director that lacks vision.",1,1
  EndIf
  If revPer=2 And revDir=<2 And revVarA=>3 
   Text x,415,"This movie suffers from being more tedius than it is",1,1
   Text x,435,"entertaining - as both plot and cast conspire to fail.",1,1
  EndIf
  If revPer=2 And revDir=3 And revVarA=<2
   Text x,415,"The director of this movie delivers a fine blueprint,",1,1
   Text x,435,"but the cast lack the enthusiasm to see it through.",1,1
  EndIf
  If revPer=2 And revDir=3 And revVarA=>3
   Text x,415,"The premise of this film is perfectly adequate,",1,1
   Text x,435,"but the on-screen results are difficult to like.",1,1
  EndIf
  If revPer=2 And revDir=4 And revVarA=<2 
   Text x,415,"This film is well conceived and directed with vigour,",1,1
   Text x,435,"but the cast contribute very little to the cause.",1,1
  EndIf
  If revPer=2 And revDir=4 And revVarA=>3 
   Text x,415,"This movie has some frustratingly dull moments,",1,1
   Text x,435,"as the concept fails to translate to the screen.",1,1
  EndIf
  If revPer=2 And revDir=5
   Text x,415,"A fascinating concept, masterfully composed by the",1,1
   Text x,435,"director, is betrayed by weak performances all round.",1,1
  EndIf 
  ;performance level 3
  If revPer=3 And revDir=<3 And revVarA=1
   Text x,415,"It may not be particularly innovative, but this",1,1
   Text x,435,"movie manages to fulfill its humble ambitions.",1,1
  EndIf
  If revPer=3 And revDir=<3 And revVarA=2
   Text x,415,"Here we have yet another movie that plays it safe.",1,1
   Text x,435,"It's nicely done, but fails to tread any new ground.",1,1
  EndIf
  If revPer=3 And revDir=<3 And revVarA=>3
   Text x,415,"The director seems to be going through the motions,",1,1
   Text x,435,"but the cast do their best to make the movie work.",1,1
  EndIf
  If revPer=3 And revDir=4 And revVarA=1
   Text x,415,"It may not be quite as entertaining as it purports",1,1
   Text x,435,"to be, but this movie is vibrant enough to enjoy.",1,1
  EndIf
  If revPer=3 And revDir=4 And revVarA=2
   Text x,415,"This movie could be worse, but some half-hearted",1,1
   Text x,435,"performances stop it from being so much better.",1,1
  EndIf
  If revPer=3 And revDir=4 And revVarA=>3
   Text x,415,"This film is skillfully delivered by a fine director,",1,1
   Text x,435,"but the cast don't quite manage to make it sparkle.",1,1
  EndIf
  If revPer=3 And revDir=5 And revVarA=1 
   Text x,415,"This movie stumbles under its epic ambitions, but",1,1
   Text x,435,"it still holds the attention from start to finish.",1,1
  EndIf
  If revPer=3 And revDir=5 And revVarA=2
   Text x,415,"What could have been a truly spectacular movie is",1,1
   Text x,435,"marred by some awkward performances on the screen.",1,1
  EndIf
  If revPer=3 And revDir=5 And revVarA=>3
   Text x,415,"The director of this movie envisaged a masterpiece,",1,1
   Text x,435,"yet the cast seem content to churn out mediocrity.",1,1
  EndIf
  ;performance level 4
  If revPer=4 And revDir=<4 And revVarA=1
   Text x,415,"Here we have a thoroughly enjoyable film that invests",1,1
   Text x,435,"a lot of time and effort in entertaining the viewer.",1,1
  EndIf
  If revPer=4 And revDir=<4 And revVarA=2
   Text x,415,"This movie is consistently thrilling, as the director",1,1
   Text x,435,"challenges the cast to fulfil an adventurous vision.",1,1
  EndIf
  If revPer=4 And revDir=<4 And revVarA=>3 
   Text x,415,"This movie simply sizzles, as both director and cast",1,1
   Text x,435,"have fun bringing an explosive concept to the screen.",1,1
  EndIf
  If revPer=4 And revDir=5 And revVarA=1 
   Text x,415,"Even though this movie doesn't fulfil its potential,",1,1
   Text x,435,"it can't fail to deliver some great entertainment.",1,1
  EndIf
  If revPer=4 And revDir=5 And revVarA=2
   Text x,415,"The ambitious direction may ask for more than it gets,",1,1
   Text x,435,"but the results are still consistently entertaining.",1,1
  EndIf
  If revPer=4 And revDir=5 And revVarA=>3  
   Text x,415,"This movie is a cinematic treat that pulls out all",1,1
   Text x,435,"the stops to immerse the audience in another world.",1,1
  EndIf
  ;performance level 5
  If revPer=5 And revDir=<5 And revVarA=1
   Text x,415,"This mind-blowing spectacle reminds you why you",1,1
   Text x,435,"love movies so much in the first place: FUN!",1,1
  EndIf
  If revPer=5 And revDir=<5 And revVarA=2
   Text x,415,"Scene after scene, this movie captivates the viewer",1,1
   Text x,435,"with blistering performances and some great ideas.",1,1
  EndIf
  If revPer=5 And revDir=<5 And revVarA=3
   Text x,415,"Very few movies dare to innovate, but this one has",1,1
   Text x,435,"fun by breaking convention - and so does the audience!",1,1
  EndIf
  If revPer=5 And revDir=<5 And revVarA=4
   Text x,415,"This spectacular movie bursts onto the screen with",1,1
   Text x,435,"some unforgettable performances from a lively cast.",1,1
  EndIf
  ;ARTISTIC LINES
  ;acting level 1
  If revAct=1 And revWri=1 
   Text x,459,"The childish writing is so utterly feeble that the",1,1
   Text x,479,"cast are almost embarrassed to deliver their lines.",1,1
  EndIf
  If revAct=1 And revWri=2 
   Text x,459,"The cast struggle with a weak script, so uninspired",1,1
   Text x,479,"that they can barely bother to open their mouthes.",1,1
  EndIf
  If revAct=1 And revWri=3 
   Text x,459,"An adequate script is cruelly abused by the kind",1,1
   Text x,479,"of acting you would expect from amateur children.",1,1
  EndIf
  If revAct=1 And revWri=4 
   Text x,459,"A fine script, full of promise, is betrayed by a string",1,1
   Text x,479,"of dire performances from a rather talentless cast.",1,1
  EndIf
  If revAct=1 And revWri=5 
   Text x,459,"The actors couldn't ask for a sharper script, and",1,1
   Text x,479,"yet they still fail to deliver it with any grace.",1,1
  EndIf
  ;acting level 2
  If revAct=2 And revWri=<2 And revVarB=<2 
   Text x,459,"The writing has a lot to answer for, as a cliched",1,1
   Text x,479,"script repeatedly cripples the hard-working cast.",1,1
  EndIf
  If revAct=2 And revWri=<2 And revVarB=>3
   Text x,459,"It's difficult to know who to blame for the film's",1,1
   Text x,479,"shallow tone, as both script and cast stand accused.",1,1
  EndIf
  If revAct=2 And revWri=3 And revVarB=<2 
   Text x,459,"The writer's modest but efficient script feels out",1,1
   Text x,479,"of place in the hands of such careless actors.",1,1
  EndIf
  If revAct=2 And revWri=3 And revVarB=>3
   Text x,459,"Those looking for a little substance won't find",1,1
   Text x,479,"much stimulation from this misguided farce.",1,1
  EndIf
  If revAct=2 And revWri=4 And revVarB=<2 
   Text x,459,"The ambitious script shows great promise, but the",1,1
   Text x,479,"actors phone-in a series of heartless performances.",1,1
  EndIf
  If revAct=2 And revWri=4 And revVarB=>3
   Text x,459,"The distinct lack of depth quickly becomes annoying,",1,1
   Text x,479,"as the sincere plot is routinely played for laughs.",1,1
  EndIf
  If revAct=2 And revWri=5 
   Text x,459,"A crusading script, bursting with wit and passion,",1,1
   Text x,479,"is practically ignored by the complacent actors.",1,1
  EndIf
  ;acting level 3
  If revAct=3 And revWri=<3 And revVarB=1
   Text x,459,"The acting itself leaves a lot to be desired, with",1,1
   Text x,479,"one too many wooden lines splintering the screen.",1,1
  EndIf
  If revAct=3 And revWri=<3 And revVarB=2
   Text x,459,"The actors do their best with a pedestrian script,",1,1
   Text x,479,"but eventually succumb to the writer's apathy.",1,1
  EndIf
  If revAct=3 And revWri=<3 And revVarB=>3
   Text x,459,"As for substance, the production isn't exactly",1,1
   Text x,479,"sophisticated - but it does surpass expectations.",1,1
  EndIf
  If revAct=3 And revWri=4 And revVarB=1
   Text x,459,"The actors struggle with an ambitious premise,",1,1
   Text x,479,"resulting in a few too many awkward moments.",1,1
  EndIf
  If revAct=3 And revWri=4 And revVarB=2
   Text x,459,"An impressive script shines with potential, but",1,1
   Text x,479,"the actors fall just short of making it sparkle.",1,1
  EndIf
  If revAct=3 And revWri=4 And revVarB=>3
   Text x,459,"The plot isn't as thin as it could have been,",1,1
   Text x,479,"nor is it as satisfying as one might have hoped.",1,1
  EndIf
  If revAct=3 And revWri=5 And revVarB=1
   Text x,459,"The acting is perfectly adequate, which only breeds",1,1
   Text x,479,"frustration in the face of such a stunning script.",1,1
  EndIf
  If revAct=3 And revWri=5 And revVarB=2 
   Text x,459,"We're treated to some fantastic lines, but the",1,1
   Text x,479,"actors somehow fail to make the most of them.",1,1
  EndIf
  If revAct=3 And revWri=5 And revVarB=>3 
   Text x,459,"The overall result isn't as enchanting as it could",1,1
   Text x,479,"have been, but there's still a lot to appreciate.",1,1
  EndIf
  ;acting level 4
  If revAct=4 And revWri=<4 And revVarB=1
   Text x,459,"The premise of the film is very engaging, thanks",1,1
   Text x,479,"to some passionate performances from the cast.",1,1
  EndIf
  If revAct=4 And revWri=<4 And revVarB=2
   Text x,459,"The concept is very ambitious, bordering on pretentious,",1,1
   Text x,479,"but the actors do a good job of making it believable.",1,1
  EndIf
  If revAct=4 And revWri=<4 And revVarB=>3
   Text x,459,"It's sophisticated stuff that dares to engage the",1,1
   Text x,479,"mind, and the whole piece is lovingly constructed.",1,1
  EndIf
  If revAct=4 And revWri=5 And revVarB=1  
   Text x,459,"The whole thing exudes a great sense of artistry, as",1,1
   Text x,479,"the actors preside over a thought-provoking script.",1,1
  EndIf
  If revAct=4 And revWri=5 And revVarB=2 
   Text x,459,"A mesmerizing script offers several great scenes,",1,1
   Text x,479,"which the actors graciously turn their talents to.",1,1
  EndIf
  If revAct=4 And revWri=5 And revVarB=>3 
   Text x,459,"It's a powerful piece of film-making that pulls",1,1
   Text x,479,"out all the stops to captivate the audience.",1,1
  EndIf
  ;acting level 5
  If revAct=5 And revWri=<5 And revVarB=1 
   Text x,459,"The cast almost invite resentment, as they stride",1,1
   Text x,479,"around the screen with impeccable grace and talent.",1,1
  EndIf
  If revAct=5 And revWri=<5 And revVarB=2  
   Text x,459,"Some marvellous writing sets a high standard for the",1,1
   Text x,479,"cast, and they respond with remarkable performances.",1,1
  EndIf
  If revAct=5 And revWri=<5 And revVarB=3  
   Text x,459,"The acting on display is utterly captivating, as",1,1
   Text x,479,"the talented cast deliver some unforgettable lines.",1,1
  EndIf
  If revAct=5 And revWri=<5 And revVarB=4 
   Text x,459,"The incredible writing shines through at all times,",1,1
   Text x,479,"faithfully delivered by the cast's flawless acting.",1,1
  EndIf
  ;SUMMARIES
  ;mixed genre
  If projGenre(slot,project)=0 And revVarC=<2
   If revTotal=1 Then Text x,503,"All in all, an utterly meritless film that deserves to fail.",1,1
   If revTotal=2 Then Text x,503,"A disappointing movie that fails to excel in any area.",1,1
   If revTotal=3 Then Text x,503,"A worthwhile venture, but success is far from guaranteed.",1,1
   If revTotal=4 Then Text x,503,"A solid, well-rounded movie that deserves to be seen by all.",1,1 
   If revTotal=5 Then Text x,503,"Simply one of the greatest films you'll see this year!",1,1
  EndIf
  If projGenre(slot,project)=0 And revVarC=>3
   If revTotal=1 Then Text x,503,"An absolute disgrace that brings shame to the industry.",1,1
   If revTotal=2 Then Text x,503,"A frustratingly weak effort that has little to offer.",1,1
   If revTotal=3 Then Text x,503,"It just about satisfies, but it's forgettable stuff.",1,1
   If revTotal=4 Then Text x,503,"A splendid blend of genres that should have great appeal.",1,1 
   If revTotal=5 Then Text x,503,"An absolute triumph that could prove to be a classic.",1,1
  EndIf
  ;action genre
  If projGenre(slot,project)=1 And revVarC=<2
   If revTotal=1 Then Text x,503,"A piece of entertainment so awful that it shames any genre.",1,1
   If revTotal=2 Then Text x,503,"We're promised 'action', but the end product begs to differ.",1,1
   If revTotal=3 Then Text x,503,"As an action movie, it's a harmless contribution to the genre.",1,1
   If revTotal=4 Then Text x,503,"A great slice of entertainment that does its job admirably.",1,1 
   If revTotal=5 Then Text x,503,"An absolutely stunning movie that's destined to be huge!",1,1
  EndIf
  If projGenre(slot,project)=1 And revVarC=>3
   If revTotal=1 Then Text x,503,"Even by the genre's low standards, this is a disaster.",1,1
   If revTotal=2 Then Text x,503,"This lazy production will require a forgiving audience.",1,1
   If revTotal=3 Then Text x,503,"You get what you expect, but you're left hoping for more.",1,1
   If revTotal=4 Then Text x,503,"A spectacular effort that should be difficult to ignore.",1,1 
   If revTotal=5 Then Text x,503,"An astonishing return to form for a tired old genre.",1,1
  EndIf
  ;drama genre
  If projGenre(slot,project)=2 And revVarC=<2
   If revTotal=1 Then Text x,503,"The most 'dramatic' thing about this film will be its failure!",1,1
   If revTotal=2 Then Text x,503,"All in all, a deeply flawed contribution to a demanding genre.",1,1
   If revTotal=3 Then Text x,503,"An ambitious film that should find an appreciative audience.",1,1
   If revTotal=4 Then Text x,503,"A captivating movie with enough substance to warrant success.",1,1 
   If revTotal=5 Then Text x,503,"A masterclass in film-making that exceeds all expectations!",1,1
  EndIf
  If projGenre(slot,project)=2 And revVarC=>3
   If revTotal=1 Then Text x,503,"This messy film buckles under a complete lack of substance.",1,1
   If revTotal=2 Then Text x,503,"An ambitious effort, but the film simply fails to deliver.",1,1
   If revTotal=3 Then Text x,503,"The film is undeniably flawed, but there's enough to like.",1,1
   If revTotal=4 Then Text x,503,"Thought-provoking stuff, which should surpass expectations.",1,1 
   If revTotal=5 Then Text x,503,"An incredibly powerful film that exemplifies the art form.",1,1
  EndIf
 EndIf
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;proceed
PlaySound sMenuGo
If project<>gamProject(slot) Then LoadScenes(gamProject(slot))
go=0 : gotim=0 : keytim=10
End Function

;/////////////////////////////////////////////////////////////////////////////////////
;------------------------------ RELATED FUNCTIONS ------------------------------------
;/////////////////////////////////////////////////////////////////////////////////////

;DRAW NEWS PHOTO
Function DrawNewsPhoto(cyc)
 ;decide route
 drawer=0
 If eEvent(cyc)=>19 And eEvent(cyc)=<24 Then drawer=1
 If eEvent(cyc)=>33 And eEvent(cyc)=<36 Then drawer=2 
 If eEvent(cyc)=>37 And eEvent(cyc)=<40 Then drawer=3  
 ;display characters
 If drawer=0 And eChar(cyc)>0
  If eEvent(cyc)=41 Or eEvent(cyc)=43 Or eEvent(cyc)=44 Or eEvent(cyc)=60 
   DrawImage charPhoto(charFriend(eChar(cyc))),500,398 ;reference friend
  EndIf
  If eEvent(cyc)=42 Or eEvent(cyc)=45 Or eEvent(cyc)=46 Or eEvent(cyc)=62
   DrawImage charPhoto(charEnemy(eChar(cyc))),500,398 ;reference enemy
  EndIf
  DrawImage charPhoto(eChar(cyc)),545,400
 EndIf
 ;display resources
 If drawer=1 Then DrawImage gResource(eEvent(cyc)-18),545,410
 ;script reminder
 If drawer=2
  DrawImage gScript,545,410
  DrawImage gStars(sceneDir(slot,gamProject(slot),eVariable(cyc))),545,395
  DrawImage gHearts(sceneWri(slot,gamProject(slot),eVariable(cyc))),545,425
 EndIf
 ;reel reminder
 If drawer=3
  DrawImage gReel,545,410
  DrawImage gStars(sceneDir(slot,gamProject(slot),eVariable(cyc))),545,395
  DrawImage gHearts(sceneWri(slot,gamProject(slot),eVariable(cyc))),545,425
 EndIf
End Function

;RESET OLD VALUES 
Function ResetOldValues(char)
 charOldPop(char)=charPop(char)
 charOldRep(char)=charRep(char)
 charOldAtt(char)=charAtt(char)
 charOldHap(char)=charHap(char)
 charOldDir(char)=charDir(char)
 charOldWri(char)=charWri(char)
 charOldPer(char)=charPer(char)
 charOldAct(char)=charAct(char)
End Function

;RESET NEW VALUES
Function ResetNewValues(char)
 charNewPop(char)=charPop(char)
 charNewRep(char)=charRep(char)
 charNewAtt(char)=charAtt(char)
 charNewHap(char)=charHap(char)
 charNewDir(char)=charDir(char)
 charNewWri(char)=charWri(char)
 charNewPer(char)=charPer(char)
 charNewAct(char)=charAct(char)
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
  randy=Rnd(-1,1)
  If randy=<0 And (screen=20 Or screen=23) Then value=0
 EndIf
 Return value
End Function

;ALTER STATS PROCESS
Function AlterStats(char)
 ;popularity
 If foc=1 And keytim=0
  If charNewPop(char)<charPop(char)-20 Or charNewPop(char)>charPop(char)+20 Then range=5 Else range=1
  If charPop(char)<charNewPop(char) Then charPop(char)=charPop(char)+range : PlaySound sMenuBrowse : keytim=5
  If charPop(char)>charNewPop(char) Then charPop(char)=charPop(char)-range : PlaySound sMenuBrowse : keytim=5
  If charPop(char)=charNewPop(char) And keytim=0 Then foc=foc+1 : keytim=15 : PlaySound sMenuSelect
 EndIf
 ;reputation
 If foc=2 And keytim=0
  If charNewRep(char)<charRep(char)-20 Or charNewRep(char)>charRep(char)+20 Then range=5 Else range=1
  If charRep(char)<charNewRep(char) Then charRep(char)=charRep(char)+range : PlaySound sMenuBrowse : keytim=5
  If charRep(char)>charNewRep(char) Then charRep(char)=charRep(char)-range : PlaySound sMenuBrowse : keytim=5
  If charRep(char)=charNewRep(char) And keytim=0 Then foc=foc+1 : keytim=15 : PlaySound sMenuSelect
 EndIf
 ;attitude
 If foc=3 And keytim=0
  If charNewAtt(char)<charAtt(char)-20 Or charNewAtt(char)>charAtt(char)+20 Then range=5 Else range=1
  If charAtt(char)<charNewAtt(char) Then charAtt(char)=charAtt(char)+range : PlaySound sMenuBrowse : keytim=5
  If charAtt(char)>charNewAtt(char) Then charAtt(char)=charAtt(char)-range : PlaySound sMenuBrowse : keytim=5
  If charAtt(char)=charNewAtt(char) And keytim=0 Then foc=foc+1 : keytim=15 : PlaySound sMenuSelect
 EndIf
 ;happiness
 If foc=4 And keytim=0
  If charNewHap(char)<charHap(char)-20 Or charNewHap(char)>charHap(char)+20 Then range=5 Else range=1
  If charHap(char)<charNewHap(char) Then charHap(char)=charHap(char)+range : PlaySound sMenuBrowse : keytim=5
  If charHap(char)>charNewHap(char) Then charHap(char)=charHap(char)-range : PlaySound sMenuBrowse : keytim=5
  If charHap(char)=charNewHap(char) And keytim=0 Then foc=foc+1 : keytim=15 : PlaySound sMenuSelect
 EndIf
 ;directing
 If foc=5 And keytim=0
  If charNewDir(char)<charDir(char)-20 Or charNewDir(char)>charDir(char)+20 Then range=5 Else range=1
  If charDir(char)<charNewDir(char) Then charDir(char)=charDir(char)+range : PlaySound sMenuBrowse : keytim=5
  If charDir(char)>charNewDir(char) Then charDir(char)=charDir(char)-range : PlaySound sMenuBrowse : keytim=5
  If charDir(char)=charNewDir(char) And keytim=0 Then foc=foc+1 : keytim=15 : PlaySound sMenuSelect
 EndIf
 ;writing
 If foc=6 And keytim=0
  If charNewWri(char)<charWri(char)-20 Or charNewWri(char)>charWri(char)+20 Then range=5 Else range=1
  If charWri(char)<charNewWri(char) Then charWri(char)=charWri(char)+range : PlaySound sMenuBrowse : keytim=5
  If charWri(char)>charNewWri(char) Then charWri(char)=charWri(char)-range : PlaySound sMenuBrowse : keytim=5
  If charWri(char)=charNewWri(char) And keytim=0 Then foc=foc+1 : keytim=15 : PlaySound sMenuSelect
 EndIf
 ;performing
 If foc=7 And keytim=0
  If charNewPer(char)<charPer(char)-20 Or charNewPer(char)>charPer(char)+20 Then range=5 Else range=1
  If charPer(char)<charNewPer(char) Then charPer(char)=charPer(char)+range : PlaySound sMenuBrowse : keytim=5
  If charPer(char)>charNewPer(char) Then charPer(char)=charPer(char)-range : PlaySound sMenuBrowse : keytim=5
  If charPer(char)=charNewPer(char) And keytim=0 Then foc=foc+1 : keytim=15 : PlaySound sMenuSelect
 EndIf
 ;acting
 If foc=8 And keytim=0
  If charNewAct(char)<charAct(char)-20 Or charNewAct(char)>charAct(char)+20 Then range=5 Else range=1
  If charAct(char)<charNewAct(char) Then charAct(char)=charAct(char)+range : PlaySound sMenuBrowse : keytim=5
  If charAct(char)>charNewAct(char) Then charAct(char)=charAct(char)-range : PlaySound sMenuBrowse : keytim=5
  If charAct(char)=charNewAct(char) And keytim=0 Then foc=foc+1 : keytim=15 : PlaySound sMenuSelect
 EndIf
End Function

;HIGHLIGHT STAT CHANGES
Function HighlightStats(x,y)
 Color 120,120,120
 If foc=1 Then Rect x-84,y+14,87,15,0
 If foc=2 Then Rect x-88,y+29,91,15,0
 If foc=3 Then Rect x-72,y+44,75,15,0
 If foc=4 Then Rect x-85,y+59,88,15,0
 If foc=5 Then Rect x+22,y+14,80,15,0
 If foc=6 Then Rect x+31,y+29,71,15,0
 If foc=7 Then Rect x+9,y+44,93,15,0
 If foc=8 Then Rect x+37,y+59,65,15,0
End Function

;CHECK ALTERED LIMITS
Function CheckNewLimits(char)
 If charNewPop(char)>99 Then charNewPop(char)=99
 If charNewPop(char)<30 Then charNewPop(char)=30
 If charNewRep(char)>99 Then charNewRep(char)=99
 If charNewRep(char)<30 Then charNewRep(char)=30
 If charNewAtt(char)>99 Then charNewAtt(char)=99
 If charNewAtt(char)<30 Then charNewAtt(char)=30
 If charNewHap(char)>99 Then charNewHap(char)=99
 If charNewHap(char)<30 Then charNewHap(char)=30
 If charNewDir(char)>99 Then charNewDir(char)=99
 If charNewDir(char)<30 Then charNewDir(char)=30
 If charNewWri(char)>99 Then charNewWri(char)=99
 If charNewWri(char)<30 Then charNewWri(char)=30
 If charNewPer(char)>99 Then charNewPer(char)=99
 If charNewPer(char)<30 Then charNewPer(char)=30
 If charNewAct(char)>99 Then charNewAct(char)=99
 If charNewAct(char)<30 Then charNewAct(char)=30
End Function

;BECOME FRIENDS
Function BecomeFriends(cyc,v)
 ;assign enemies
 charFriend(cyc)=v
 charFriend(v)=cyc
 ;remove friendships
 If charEnemy(cyc)=v Then charEnemy(cyc)=0
 If charEnemy(v)=cyc Then charEnemy(cyc)=0 
End Function

;BECOME ENEMIES
Function BecomeEnemies(cyc,v)
 ;assign enemies
 charEnemy(cyc)=v
 charEnemy(v)=cyc
 ;remove friendships
 If charFriend(cyc)=v Then charFriend(cyc)=0
 If charFriend(v)=cyc Then charFriend(cyc)=0 
End Function