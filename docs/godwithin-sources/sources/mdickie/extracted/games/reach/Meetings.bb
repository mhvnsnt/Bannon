;//////////////////////////////////////////////////////////////////////////////
;-------------------------------- REACH: MEETINGS -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;----------------------------------------------------------------
;////////////////// RISK PRE-MATCH MEETINGS /////////////////////
;----------------------------------------------------------------
Function RiskPreMeetings()
 ;MANAGEMENT OFFERS
 negTopic=2 : negSetting=1 : negChar=0 
 If charManager(gamChar)>0 And charContract(gamChar)=0
  negChar=charManager(gamChar)
 Else
  If charMatches(gamChar)>0 And GetWinRate(gamChar)>50 And InjuryStatus(gamChar)=<4
   For count=1 To fedSize(4)
    char=fedRoster(4,count)
    If char<>charManager(gamChar) And char<>fedBooker(4) And charRelationship(char,gamChar)=>0 And CountClients(char)<5 And GetValue(gamChar)>AverageStats(char)-(AverageStats(char)/4)
     chance=(100-GetValue(gamChar))*1
     chance=chance/2
     If chance<1 Then chance=1
     If charManager(gamChar)>0 Then chance=chance*10
     randy=Rnd(0,chance)
     If randy=0 Then negChar=char
    EndIf
   Next
  EndIf
 EndIf 
 If negTopic>0 And negChar>0 Then screen=52 : Negotiations()
 ;MATCH OFFERS (FROM BOXER)
 negTopic=2 : negSetting=1 : negOpponent=0
 ;find free date
 date=0 
 For count=gamDate To gamDate+7
  If count=<48
   If gamSchedule(count)=0 And InjuryDate(count)=0 Then date=count
  EndIf
 Next
 ;find candidates
 If date>0 And charMatches(gamChar)>0
  stopper=Rnd(0,1)
  For char=1 To no_chars
   If negOpponent=0 Or stopper=0
    If char<>gamChar And charFed(char)=<3 And InjuryStatus(char)=0 And TournamentStatus(char)=0 And OpponentBooked(char)=0 And GetValue(gamChar)>GetValue(char)-(GetValue(char)/4)
     chance=GetValue(char)-GetValue(gamChar)
     If chance<1 Then chance=1
     chance=chance*30
     randy=Rnd(0,chance)
     If randy=0 Then negOpponent=char
    EndIf
   EndIf
  Next
 EndIf
 ;execute
 negChar=negOpponent
 If negTopic>0 And negChar>0 And negOpponent>0 Then screen=56 : ArrangeMatch() 
 ;MATCH OFFERS (FROM MANAGER)
 If charManager(gamChar)>0
  negTopic=3 : negSetting=1 : negOpponent=0
  ;find free date
  date=0 
  For count=gamDate To gamDate+7
   If count=<48
    If gamSchedule(count)=0 And gamSchedule(count-1)=<2 And gamSchedule(count+1)=<2 And InjuryDate(count)=0 Then date=count
   EndIf
  Next
  ;find candidates
  If date>0
   stopper=Rnd(0,1)
   For char=1 To no_chars
    If negOpponent=0 Or stopper=0
     If char<>gamChar And charFed(char)=<3 And InjuryStatus(char)=0 And TournamentStatus(char)=0 And OpponentBooked(char)=0
      pull=(charPopularity(charManager(gamChar))+charBusiness(charManager(gamChar)))/2
      If GetValue(gamChar)>GetValue(char)-(GetValue(char)/4) Or pull>GetValue(char)-(GetValue(char)/4)
       chance=(GetValue(char)-GetValue(gamChar))+(GetValue(char)-pull)
       If chance<1 Then chance=1
       chance=chance*10
       randy=Rnd(0,chance)
       If randy=0 Then negOpponent=char
      EndIf
     EndIf
    EndIf
   Next
  EndIf
  ;execute
  negChar=charManager(gamChar)
  If negTopic>0 And negChar>0 And negOpponent>0 Then screen=56 : ArrangeMatch() 
 EndIf
 ;FORMAL MEETINGS
 negTopic=0 : negSetting=1 : negChar=0
 ;change weight class
 If gamMission<>11 And gamMission<>13 And gamMission<>15
  randy=Rnd(0,30)
  If charFed(gamChar)<3 And fedSize(charFed(gamChar)+1)<optRosterLim
   If randy=0 Or (randy=1 And charRank(gamChar)=<fedSize(charFed(gamChar))/2) Then negTopic=2 : negChar=fedBooker(4) ;promotion
  EndIf
  If GetClass(gamChar)<charFed(gamChar) And fedSize(charFed(gamChar)-1)<optRosterLim
   If randy=2 Or (randy=3 And charRank(gamChar)=>fedSize(charFed(gamChar))/2) Then negTopic=3 : negChar=fedBooker(4) ;demotion
  EndIf
 EndIf
 ;tournament invites
 If cupSize(cupSlot)=0 And gamDate<40 And gamSchedule(gamDate-1)<>4 And InjuryStatus(gamChar)=0
  randy=Rnd(0,30)
  If randy=0 And charBank(gamChar)>10000 Then negTopic=14 : negChar=fedBooker(4) ;large tournament
  If randy=1 And charBank(gamChar)>1000 And fedSize(charFed(gamChar))>8 Then negTopic=15 : negChar=fedBooker(4) ;small tournament
 EndIf
 ;mission assignments
 If gamMission=0 And gamDate<40 And gamExperience>8 And InjuryStatus(gamChar)=0
  randy=Rnd(0,60)
  If charPeaked(gamChar)=0
   If randy=1 And charPower(gamChar)<80 Then negTopic=101 : negChar=fedBooker(4) ;improve power
   If randy=2 And charReach(gamChar)<80 Then negTopic=102 : negChar=fedBooker(4) ;improve reach
   If randy=3 And charDexterity(gamChar)<80 Then negTopic=103 : negChar=fedBooker(4) ;improve dexterity
   If randy=4 And charAgility(gamChar)<80 Then negTopic=104 : negChar=fedBooker(4) ;improve agility
   If randy=5 And charStamina(gamChar)<80 Then negTopic=105 : negChar=fedBooker(4) ;improve stamina
   If randy=6 And charToughness(gamChar)<80 Then negTopic=106 : negChar=fedBooker(4) ;improve toughness
  EndIf
  If randy=7 And charPopularity(gamChar)<80 Then negTopic=107 : negChar=fedBooker(4) ;improve popularity
  If randy=8 And gamResult(gamDate-1)=-1 And GetWinRate(gamChar)<90 Then negTopic=108 : negChar=fedBooker(4) ;improve win rate
  If randy=9 And charBank(gamChar)<100000 Then negTopic=109 : negChar=fedBooker(4) ;improve bank balance
  If randy=12 And TranslateWeight(gamChar)>300 Then negTopic=112 : negChar=fedBooker(4) ;too fat
  If randy=13 And GetClass(gamChar)<charFed(gamChar) And TranslateWeight(gamChar)<250 Then negTopic=113 : negChar=fedBooker(4) ;gain weight to comply
  If randy=14 And TranslateWeight(gamChar)<150 Then negTopic=114 : negChar=fedBooker(4) ;too scrawny
  If charBank(gamChar)=<0 Then negTopic=110 : negChar=fedBooker(4) ;get out of debt
  If GetClass(gamChar)>charFed(gamChar) Then negTopic=111 : negChar=fedBooker(4) ;lose weight to comply 
  If charRank(gamChar)=fedSize(charFed(gamChar)) Then negTopic=115 : negChar=fedBooker(4) ;get off the bottom
 EndIf
 ;mission failures
 If gamMission>0 And gamDate=>gamDeadline And negTopic<>100
  negTopic=130 : negChar=fedBooker(4)
  If gamMission=11 And fedSize(charFed(gamChar)+1)<optRosterLim Then negTopic=131
  If gamMission=13 And fedSize(charFed(gamChar)-1)<optRosterLim Then negTopic=132
 EndIf
 ;mission completions
 If gamMission=1 And charPower(gamChar)=>gamTarget Then negTopic=120 : negChar=fedBooker(4) ;improved strength
 If gamMission=2 And charReach(gamChar)=>gamTarget Then negTopic=120 : negChar=fedBooker(4) ;improved strength
 If gamMission=3 And charDexterity(gamChar)=>gamTarget Then negTopic=120 : negChar=fedBooker(4) ;improved skill
 If gamMission=4 And charAgility(gamChar)=>gamTarget Then negTopic=120 : negChar=fedBooker(4) ;improved agility
 If gamMission=5 And charStamina(gamChar)=>gamTarget Then negTopic=120 : negChar=fedBooker(4) ;improved stamina
 If gamMission=6 And charToughness(gamChar)=>gamTarget Then negTopic=120 : negChar=fedBooker(4) ;improved toughness
 If gamMission=7 And charPopularity(gamChar)=>gamTarget Then negTopic=120 : negChar=fedBooker(4) ;improved popularity  
 If gamMission=8 And GetWinRate(gamChar)>gamTarget Then negTopic=120 : negChar=fedBooker(4) ;improved win rate
 If gamMission=9 And charBank(gamChar)=>gamTarget Then negTopic=122 : negChar=fedBooker(4) ;improved bank balance 
 If gamMission=10 And charBank(gamChar)>0 Then negTopic=122 : negChar=fedBooker(4) ;got out of debt 
 If gamMission=11 And TranslateWeight(gamChar)<gamTarget Then negTopic=121 : negChar=fedBooker(4) ;lost weight (to comply)
 If gamMission=12 And TranslateWeight(gamChar)<gamTarget Then negTopic=120 : negChar=fedBooker(4) ;lost weight (to keep job)
 If gamMission=13 And TranslateWeight(gamChar)>gamTarget Then negTopic=121 : negChar=fedBooker(4) ;gained weight (to comply) 
 If gamMission=14 And TranslateWeight(gamChar)>gamTarget Then negTopic=120 : negChar=fedBooker(4) ;gained weight (to keep job)  
 If gamMission=15 And charRank(gamChar)<fedSize(charFed(gamChar)) Then negTopic=120 : negChar=fedBooker(4) ;got off bottom 
 ;execute
 If negTopic>0 And negChar>0 Then screen=53 : Meeting() 
 ;MANAGER MEETINGS
 If charManager(gamChar)>0
  negTopic=0 : negSetting=1
  negChar=charManager(gamChar)
  ;change weight class
  If gamMission<>11 And gamMission<>13 And gamMission<>15
   randy=Rnd(0,30)
   If charFed(gamChar)<3 And fedSize(charFed(gamChar)+1)<optRosterLim
    If randy=0 Or (randy=1 And charRank(gamChar)=<fedSize(charFed(gamChar))/2) Then negTopic=4 ;promotion
   EndIf
   If GetClass(gamChar)<charFed(gamChar) And fedSize(charFed(gamChar)-1)<optRosterLim
    If randy=2 Or (randy=3 And charRank(gamChar)=>fedSize(charFed(gamChar))/2) Then negTopic=5 ;demotion
   EndIf
  EndIf
  ;tournament invites
  If cupSize(cupSlot)=0 And gamDate<40 And gamSchedule(gamDate-1)<>4 And InjuryStatus(gamChar)=0
   randy=Rnd(0,30)
   If randy=0 Then negTopic=16 ;large tournament
   If randy=1 And fedSize(charFed(gamChar))>8 Then negTopic=17 ;small tournament 
  EndIf
  ;creative suggestions
  randy=Rnd(0,20)
  If randy=<3 Then negTopic=Rnd(18,27) : negSetting=Rnd(2,13) ;new punch
  If randy=4 And gamAgreement(13)=0 Then negTopic=28 : negSetting=Rnd(2,13) ;new costume
  If randy=5 And gamAgreement(14)=0 Then negTopic=29 : negSetting=Rnd(2,13) ;new hairstyle
  If randy=6 And gamAgreement(15)=0 Then negTopic=30 : negSetting=Rnd(2,13) ;new name
  If randy=7 And gamAgreement(11)=0 Then negTopic=31 : negSetting=Rnd(2,13) ;new stance
  If randy=8 And gamAgreement(12)=0 Then negTopic=32 : negSetting=Rnd(2,13) ;new entrance
  ;drug offers
  randy=Rnd(0,10)
  If randy=0 And AverageStats(gamChar)<75 And InjuryStatus(gamChar)=0 And charBank(gamChar)>10000 Then negTopic=41 : negSetting=Rnd(2,13) ;steroids
  If randy=1 Or (randy=2 And gamSchedule(gamDate)>0)
   If charHealth(gamChar)<50 And InjuryStatus(gamChar)=0 And charBank(gamChar)>1000 Then negTopic=42 : negSetting=Rnd(2,13) ;pain relief
  EndIf
  randy=Rnd(0,10)
  If randy=<1 And InjuryStatus(gamChar)=>2
   If charClause(gamChar,3)=>2 Or charBank(gamChar)>10000 Then negTopic=43 : negSetting=Rnd(2,13) ;surgery
  EndIf
  ;promotional offers
  busy=0
  For date=gamDate To gamDate+4
   If gamSchedule(date)>0 Then busy=1
  Next
  If busy=1 And charPopularity(gamChar)=>60 And gamDate=<44
   randy=Rnd(0,120-charPopularity(gamChar))
   rando=Rnd(0,120-charBusiness(negChar))
   If randy=0 Or rando=0 Then negTopic=44 : negSetting=1 ;commercial
   If randy=1 Or rando=1 Then negTopic=45 : negSetting=1 ;movie
  EndIf
  ;blackmailed
  chance=(charHappiness(negChar)-30)+(charAttitude(negChar)-30)
  If chance<10 Then chance=10
  randy=Rnd(0,chance)
  If randy=0 And charContract(gamChar)>1 And charBank(gamChar)>1000 Then negTopic=46 
  ;disillusioned
  chance=charHappiness(negChar)-30
  If chance<10 Then chance=10
  randy=Rnd(0,chance)
  If randy=0 And charContract(gamChar)>1 And charHappiness(negChar)<80 Then negTopic=47 
  ;execute
  If negTopic>0 And negChar>0 And screen<>25 Then screen=53 : Meeting()  
 EndIf
 ;CASUAL MEETINGS
 negTopic=0 : negChar=0
 negSetting=Rnd(2,13)
 ;backstage brawls
 v=NextOpponent()
 If charHealth(gamChar)>25 And InjuryStatus(gamChar)=0
  randy=Rnd(0,20)
  If randy=0 And v>0 And v<>gamOpponent(gamDate) Then negTopic=33 : negChar=v : negSetting=Rnd(6,13) ;forthcoming opponent pre-empts
  If randy=1 And gamOpponent(gamDate-1)>0 And gamResult(gamDate-1)=2
   negTopic=34 : negChar=gamOpponent(gamDate-1) : negSetting=Rnd(6,13) ;previous victim strikes back
  EndIf
  If randy=2 And v>0 And v<>gamOpponent(gamDate) And charHealth(v)>25 And charBank(gamChar)>1000 ;blackmailed
   negTopic=Rnd(35,36) : negSetting=Rnd(6,13)
   Repeat
    negChar=Rnd(1,no_chars)
   Until negChar<>gamChar And negChar<>charManager(gamChar) And negChar<>v
  EndIf
 EndIf
 ;opponent corruption
 If gamSchedule(gamDate)>0 And gamOpponent(gamDate)>0 And InjuryStatus(gamChar)=0
  randy=Rnd(0,20)
  If randy=0 And charBank(gamChar)>1000 Then negTopic=39 : negChar=gamOpponent(gamDate) : negSetting=Rnd(6,13) ;offers to lie down
  If randy=1 Then negTopic=40 : negChar=gamOpponent(gamDate) : negSetting=Rnd(6,13) ;asks you to lie down
 EndIf
 ;execute
 If negTopic>0 And negChar>0 And screen<>25 Then screen=53 : Meeting()  
End Function

;----------------------------------------------------------------
;////////////////// RISK POST-MATCH MEETINGS ////////////////////
;----------------------------------------------------------------
Function RiskPostMeetings()
 ;nothing by default
 negTopic=0 : negChar=0
 negSetting=Rnd(6,13)
 ;MATCH INCIDENTS
 For cyc=1 To 2
  v=pRival(cyc)
  If cyc<>matchPlayer
   ;rematch issues
   If gamDate<44 And gamSchedule(gamDate)<>4
    ;rematch requests
    If matchWinner>0 And matchWinner<>cyc
     ;upgrade to PPV
     If gamSchedule(gamDate)=<2 And gamSchedule(gamDate+2)=0 And InjuryStatus(pChar(cyc))=0 And InjuryStatus(pChar(v))=0
      randy=Rnd(0,8)
      If randy=0 Then negChar=pChar(cyc) : negTopic=12
     EndIf
     If gamSchedule(gamDate)=<3 And gamSchedule(gamDate+4)=0 And InjuryStatus(pChar(cyc))=0 And InjuryStatus(pChar(v))=0
      ;win style
      If gamSchedule(gamDate)=3 Then randy=Rnd(0,4) Else randy=Rnd(0,10)
      If randy=0 And matchWinStyle<>2 And matchWinStyle<>3 Then negChar=pChar(cyc) : negTopic=7
      If randy=1 And matchWinStyle=>2 And matchWinStyle=<3 Then negChar=pChar(cyc) : negTopic=8
      ;closeness
      If (charHealth(pChar(cyc))=>charHealth(pChar(v))-25 And charHealth(pChar(cyc))=<charHealth(pChar(v))+25) Or (matchRounds>0 And matchScore(cyc,0)=>matchScore(v,0)-2 And matchScore(cyc,0)=<matchScore(v,0)+2)
       If gamSchedule(gamDate)=3 Then randy=Rnd(0,2) Else randy=Rnd(0,6)
       If randy=0 Then negChar=pChar(cyc) : negTopic=6
      EndIf
      ;health status
      If gamSchedule(gamDate)=3 Then randy=Rnd(0,2) Else randy=Rnd(0,6)
      If randy=0 And charOldHealth(pChar(cyc))<charOldHealth(pChar(v))/2 And charOldHealth(pChar(v))>50 Then negChar=pChar(cyc) : negTopic=9
     EndIf
     ;injury
     If gamSchedule(gamDate)=<3 And InjuryStatus(pChar(cyc))>0 And InjuryStatus(pChar(cyc))<8 And InjuryStatus(pChar(v))=0 And gamSchedule(gamDate+4)=<2 And gamSchedule(gamDate+InjuryStatus(pChar(cyc)))=<2
      randy=Rnd(0,2)
      If randy=0 Then negChar=pChar(cyc) : negTopic=10
     EndIf
    EndIf
    ;rematch offers
    If matchWinner>0 And matchWinner=cyc
     ;good match
     If gamSchedule(gamDate)=3 And gamSchedule(gamDate+4)=0 And InjuryStatus(pChar(cyc))=0 And InjuryStatus(pChar(v))=0
      If (matchRounds>0 And matchRound>2) Or (matchRounds=0 And matchMins>optLength) 
       If (charHealth(pChar(cyc))=>charHealth(pChar(v))-25 And charHealth(pChar(cyc))=<charHealth(pChar(v))+25) Or (matchRounds>0 And matchScore(cyc,0)=>matchScore(v,0)-2 And matchScore(cyc,0)=<matchScore(v,0)+2)
        randy=Rnd(0,4)
        If randy=0 Then negChar=pChar(cyc) : negTopic=11
       EndIf
      EndIf
     EndIf
     ;injury guilt
     If gamSchedule(gamDate)=<3 And InjuryStatus(pChar(v))>0 And InjuryStatus(pChar(v))<8 And InjuryStatus(pChar(cyc))=0 And gamSchedule(gamDate+4)=<2 And gamSchedule(gamDate+InjuryStatus(pChar(v)))=<2
      randy=Rnd(0,2)
      If randy=0 Then negChar=pChar(cyc) : negTopic=13
     EndIf
    EndIf
   EndIf
   ;backstage brawl
   If matchWinner>0 And matchWinner<>cyc And charHealth(pChar(cyc))>25 And charHealth(pChar(v))>25 And InjuryStatus(pChar(cyc))=0 And InjuryStatus(pChar(v))=0
    randy=Rnd(0,10) 
    If randy=0 Then negChar=pChar(cyc) : negTopic=34
   EndIf
  EndIf
 Next
 ;RANDOM OFFERS
 If negTopic=0
  ;job opportunities
  If gamSchedule(gamDate)=<3 And InjuryStatus(gamChar)=0
   randy=Rnd(0,20)
   If randy=0 Then negChar=fedBooker(4) : negTopic=37 ;referee opportunity 
   If randy=1 
    Repeat
     negChar=Rnd(1,no_chars)
    Until charFed(negChar)=<3 And negChar<>gamChar And InjuryStatus(negChar)=0 
    negTopic=38 ;managerial opportunity
   EndIf
  EndIf
 EndIf
 ;execute
 If negTopic>0 And negChar>0
  screen=53 : Meeting()  
 EndIf
End Function

;---------------------------------------------------------------
;///////////////// LOAD MEETING SETTING ////////////////////////
;---------------------------------------------------------------
Function PrepareMeeting()
 ;LOCATION
 ResetTextures()
 ;office locations
 If negSetting=>1 And negSetting=<5 
  world=LoadAnimMesh("World/Office/Office.3ds")
  EntityAlpha FindChild(world,"Window"),0.5 
  If negSetting=1 And camFoc=1 ;seated (aiming for guest)
   randy=Rnd(1,2)
   If randy=1 Then camX#=-80 : camY#=50 : camZ#=90
   If randy=2 Then camX#=100 : camY#=50 : camZ#=-80
  EndIf
  If negSetting=1 And camFoc=2 ;seated (aiming for host)
   randy=Rnd(1,2)
   If randy=1 Then camX#=-90 : camY#=50 : camZ#=-90
   If randy=2 Then camX#=90 : camY#=50 : camZ#=-90
  EndIf
  If negSetting=2 ;north east
   camX#=-80 : camY#=Rnd(25,50) : camZ#=-80
   meetX#=65 : meetZ#=80 : meetA#=135
  EndIf
  If negSetting=3 ;south east
   camX#=-90 : camY#=Rnd(10,50) : camZ#=90
   meetX#=60 : meetZ#=-70 : meetA#=45
  EndIf
  If negSetting=4 ;south west
   camX#=90 : camY#=Rnd(10,50) : camZ#=90
   meetX#=-55 : meetZ#=-60 : meetA#=315
  EndIf
  If negSetting=5 ;north west
   camX#=80 : camY#=Rnd(25,50) : camZ#=-80
   meetX#=-70 : meetZ#=80 : meetA#=225
  EndIf
  lightX#=0 : lightY#=65 : lightZ#=0
 EndIf
 ;locker room locations
 If negSetting=>6 And negSetting=<9 
  GetArenaSettings(gamVenue(gamDate))
  world=LoadAnimMesh("World/Arena/Hall.3ds")
  DecorateArena()
  If negSetting=6 ;north east
   randy=Rnd(1,2)
   If randy=1 Then camX#=-80 : camY#=Rnd(10,50) : camZ#=870
   If randy=2 Then camX#=220 : camY#=Rnd(10,50) : camZ#=650
   lightX#=110 : lightY#=90 : lightZ#=805
   meetX#=175 : meetZ#=820 : meetA#=135
  EndIf
  If negSetting=7 ;south east
   randy=Rnd(1,2)
   If randy=1 Then camX#=220 : camY#=Rnd(10,50) : camZ#=860
   If randy=2 Then camX#=-40 : camY#=Rnd(10,50) : camZ#=630
   lightX#=110 : lightY#=90 : lightZ#=695
   meetX#=145 : meetZ#=680 : meetA#=45
  EndIf
  If negSetting=8 ;south west
   randy=Rnd(1,2)
   If randy=1 Then camX#=-100 : camY#=Rnd(10,50) : camZ#=880
   If randy=2 Then camX#=40 : camY#=Rnd(10,50) : camZ#=620
   lightX#=-100 : lightY#=90 : lightZ#=695
   meetX#=-100 : meetZ#=690 : meetA#=315
  EndIf
  If negSetting=9 ;north west
   randy=Rnd(1,2)
   If randy=1 Then camX#=-90 : camY#=Rnd(10,50) : camZ#=640
   If randy=2 Then camX#=66 : camY#=Rnd(10,50) : camZ#=875
   lightX#=-100 : lightY#=90 : lightZ#=805
   meetX#=-165 : meetZ#=835 : meetA#=225
  EndIf
 EndIf
 ;lounge locations
 If negSetting=>10 And negSetting=<13 
  GetArenaSettings(gamVenue(gamDate))
  world=LoadAnimMesh("World/Arena/Hall.3ds")
  DecorateArena()
  If negSetting=10 ;north east
   randy=Rnd(1,2)
   If randy=1 Then camX#=-65 : camY#=Rnd(10,50) : camZ#=-620
   If randy=2 Then camX#=130 : camY#=Rnd(10,50) : camZ#=-780
   lightX#=55 : lightY#=70 : lightZ#=-705
   meetX#=100 : meetZ#=-650 : meetA#=135
  EndIf
  If negSetting=11 ;south east
   randy=Rnd(1,2) 
   If randy=1 Then camX#=120 : camY#=Rnd(10,50) : camZ#=-625
   If randy=2 Then camX#=-110 : camY#=Rnd(10,50) : camZ#=-755
   lightX#=55 : lightY#=70 : lightZ#=-705
   meetX#=105 : meetZ#=-755 : meetA#=45
  EndIf
  If negSetting=12 ;south west
   randy=Rnd(1,2)
   If randy=1 Then camX#=-120 : camY#=Rnd(10,50) : camZ#=-620
   If randy=2 Then camX#=120 : camY#=Rnd(10,50) : camZ#=-770
   lightX#=-52 : lightY#=70 : lightZ#=-705
   meetX#=-90 : meetZ#=-740 : meetA#=315
  EndIf
  If negSetting=13 ;north west
   randy=Rnd(1,2)
   If randy=1 Then camX#=-40 : camY#=Rnd(10,50) : camZ#=-780
   If randy=2 Then camX#=90 : camY#=Rnd(10,50) : camZ#=-625
   lightX#=-52 : lightY#=70 : lightZ#=-705
   meetX#=-105 : meetZ#=-650 : meetA#=225
  EndIf
 EndIf
 ;press conference
 If negSetting=20
  world=LoadAnimMesh("World/Conference/Conference.3ds")
  For count=1 To 10
   EntityTexture FindChild(world,"Crowd"+Dig$(count,10)),tCrowd(Rnd(1,5))
   crowdSource#(count)=EntityY(FindChild(world,"Crowd"+Dig$(count,10)))
   crowdY#(count)=crowdSource#(count)
   crowdTY#(count)=crowdY#(count)
   If screen<>55 Then HideEntity FindChild(world,"Crowd"+Dig$(count,10))
  Next
  randy=Rnd(1,2)
  If randy=1 Then camX#=-110 : camY#=70 : camZ#=-150
  If randy=2 Then camX#=110 : camY#=70 : camZ#=-150
  lightX#=0 : lightY#=90 : lightZ#=100
 EndIf
 ;universal scenery
 PrepareScenery()
 ;ATMOSPHERE
 ;camera
 cam=CreateCamera()
 CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
 CameraZoom cam,1.5 
 PositionEntity cam,camX#,camY#,camZ# 
 camType=10 : camOption=1
 ;pivot
 dummy=CreatePivot()
 camPivot=CreatePivot()
 ;lighting
 AmbientLight 220,210,200
 no_lights=1
 light(1)=CreateLight(1) 
 LightColor light(1),250,230,210
 PositionEntity light(1),lightX#,lightY#,lightZ#
 lightPivot=CreatePivot()
 PositionEntity lightPivot,lightX#+Rnd(-100,100),lightY#,lightZ#+Rnd(-110,110) 
 PointEntity light(1),lightPivot
 ;CHARACTERS
 ;calculate cast
 If screen=55
  no_plays=5
  If pChar(3)=0 Then pChar(3)=fedBooker(4)
  If charManager(pChar(1))>0 And FindCharacter(charManager(pChar(1)))=0 Then pChar(4)=charManager(pChar(1)) Else pChar(4)=0
  If charManager(pChar(2))>0 And FindCharacter(charManager(pChar(2)))=0 Then pChar(5)=charManager(pChar(2)) Else pChar(5)=0
 Else
  no_plays=4
  For count=1 To optPlayLim
   pChar(count)=0
  Next
  pChar(1)=gamChar
  pChar(2)=negChar
  If negSetting=1 Or negSetting=20
   If charManager(pChar(1))>0 And FindCharacter(charManager(pChar(1)))=0 Then pChar(3)=charManager(pChar(1))
   If charManager(pChar(2))>0 And FindCharacter(charManager(pChar(2)))=0 Then pChar(4)=charManager(pChar(2))
  EndIf
  If screen=56 And negOpponent<>negChar Then pChar(4)=negOpponent
 EndIf
 ;office positions
 If negSetting=1
  pX#(1)=0 : pY#(1)=5 : pZ#(1)=-4 : pA#(1)=0 : pAnim(1)=Rnd(4,11)
  If pAnim(1)>9 Then pAnim(1)=9
  pX#(2)=0 : pY#(2)=5 : pZ#(2)=67 : pA#(2)=180 : pAnim(2)=Rnd(1,8)
  pX#(3)=20 : pY#(3)=5 : pZ#(3)=-23 : pA#(3)=15 : pAnim(3)=Rnd(10,13)
  pX#(4)=-20 : pY#(4)=5 : pZ#(4)=90 : pA#(4)=195 : pAnim(4)=Rnd(10,13)
 EndIf
 ;standing positions
 If negSetting=>2 And negSetting<20
  PositionEntity dummy,meetX#,0,meetZ#
  RotateEntity dummy,0,meetA#,0
  MoveEntity dummy,12,0,0
  pX#(1)=EntityX(dummy) : pY#(1)=wGround# : pZ#(1)=EntityZ(dummy) : pA#(1)=meetA#+60 : pAnim(1)=Rnd(10,13)
  PositionEntity dummy,meetX#,0,meetZ#
  RotateEntity dummy,0,meetA#,0
  MoveEntity dummy,-12,0,0
  pX#(2)=EntityX(dummy) : pY#(2)=wGround# : pZ#(2)=EntityZ(dummy) : pA#(2)=meetA#-60 : pAnim(2)=Rnd(10,13)
  If negSetting=>2 And negSetting=<5 Then pY#(1)=5 : pY#(2)=5
 EndIf
 ;conference positions
 If negSetting=20
  pX#(1)=-35 : pY#(1)=13 : pZ#(1)=138 : pA#(1)=180
  pX#(2)=35 : pY#(2)=13 : pZ#(2)=138 : pA#(2)=180
  If screen=55
   pX#(3)=0 : pY#(3)=13 : pZ#(3)=138 : pA#(3)=180
   pX#(4)=-55 : pY#(4)=13 : pZ#(4)=138 : pA#(4)=180
   pX#(5)=55 : pY#(5)=13 : pZ#(5)=138 : pA#(5)=180
  Else
   pX#(3)=-55 : pY#(3)=13 : pZ#(3)=138 : pA#(3)=180
   pX#(4)=55 : pY#(4)=13 : pZ#(4)=138 : pA#(4)=180
   pX#(5)=0 : pY#(5)=13 : pZ#(5)=138 : pA#(5)=180
  EndIf
  For cyc=1 To 5
   pAnim(cyc)=Rnd(1,7)
  Next
 EndIf
 ;load models
 For cyc=1 To no_plays
  If pChar(cyc)>0
   LoadMeeter(cyc,pChar(cyc))
  EndIf
 Next
 ;restore textures
 RestoreTextures()
 ;point camera at camfoc
 camPivX#=pX#(camFoc) : camPivY#=pY#(camFoc)+30 : camPivZ#=pZ#(camFoc)
 PositionEntity camPivot,camPivX#,camPivY#,camPivZ#
End Function

;---------------------------------------------------------------
;//////////////// LOAD MEETING CHARACTER ///////////////////////
;---------------------------------------------------------------
Function LoadMeeter(cyc,char)
 ;generate model
 pCostume(cyc)=2 : pGloves(cyc)=0 
 If screen=53 And negTopic=28 And cyc=1 Then pCostume(cyc)=1 : pGloves(cyc)=1
 If screen=55 And cyc=3 And pChar(cyc)<>fedBooker(4) Then pCostume(cyc)=3
 p(cyc)=LoadAnimMesh("Characters/Models/Model0"+GetModel(pChar(cyc))+".3ds")
 HideEntity FindChild(p(cyc),"Barbell")
 HideEntity FindChild(p(cyc),"Trophy")
 ApplyCostume(cyc)
 pEyes(cyc)=2 : pOldEyes(cyc)=-1
 pFoc(cyc)=0
 ;add belts
 pChampion(cyc)=0
 If pAnim(cyc)=>10 And charFed(pChar(cyc))=<3 And charRank(pChar(cyc))=1 Then pChampion(cyc)=charFed(pChar(cyc))
 ApplyBelt(cyc,pChampion(cyc))
 ;post-match scars
 If screen=53 And negChar=gamOpponent(gamDate) And gamResult(gamDate)<>0
  EntityTexture FindChild(p(cyc),"Head"),tFaceScar(1),0,5
 EndIf
 ;load sequences
 pSeq(cyc,601)=LoadAnimSeq(p(cyc),"Characters/Sequences/Standard01.3ds")
 pSeq(cyc,604)=LoadAnimSeq(p(cyc),"Characters/Sequences/Standard04.3ds")
 pSeq(cyc,606)=LoadAnimSeq(p(cyc),"Characters/Sequences/Standard06.3ds") 
 If pAnim(cyc)<10
  If charFed(char)=5
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2090,2100,pSeq(cyc,604)) ;dead!
   For limb=0 To 50
    If pLimb(cyc,limb)>0
     If limb=<4 Then EntityTexture pLimb(cyc,limb),tFaceScar(Rnd(1,4)),0,5
     If limb=5 Then EntityTexture pLimb(cyc,limb),tBodyScar(Rnd(1,4)),0,5
     If limb=>6 And limb=<31 Then EntityTexture pLimb(cyc,limb),tArmScar(Rnd(1,4)),0,5
     If limb=>36 And limb=<44 Then EntityTexture pLimb(cyc,limb),tLegScar(Rnd(1,4)),0,5
    EndIf
   Next
  Else
   If pAnim(cyc)=1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1480,1520,pSeq(cyc,604)) ;sitting at desk (hands spread)
   If pAnim(cyc)=2 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2280,2320,pSeq(cyc,604)) ;sitting at desk (hands overlapped)
   If pAnim(cyc)=3 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2330,2370,pSeq(cyc,604)) ;sitting at desk (hands clasped)
   If pAnim(cyc)=4 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2180,2220,pSeq(cyc,604)) ;sitting rubbing chin
   If pAnim(cyc)=5 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2230,2270,pSeq(cyc,604)) ;sitting arms folded
   If pAnim(cyc)=6 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2480,2520,pSeq(cyc,604)) ;sitting relaxed
   If pAnim(cyc)=7 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2430,2470,pSeq(cyc,604)) ;sitting hands behind head
   If pAnim(cyc)=8 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2380,2420,pSeq(cyc,604)) ;sitting arms on sides
   If pAnim(cyc)=9 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1530,1570,pSeq(cyc,604)) ;sitting cross-legged
  EndIf
 EndIf
 If pAnim(cyc)=>10
  If InjuryStatus(pChar(cyc))>0 Or (screen=53 And pChar(cyc)=gamChar And negTopic=42)
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),70,110,pSeq(cyc,604)) ;injured stance
  Else
   If pAnim(cyc)=10 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1730,1760,pSeq(cyc,601)) ;standing straight
   If pAnim(cyc)=11 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2110,2170,pSeq(cyc,604)) ;standing rubbing chin
   If pAnim(cyc)=12 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1630,1690,pSeq(cyc,606)) ;standing hands on hips
   If pAnim(cyc)=13 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2020,2080,pSeq(cyc,604)) ;standing folded arms
  EndIf
 EndIf
 Animate p(cyc),1,Rnd#(0.05,0.2),pSeq(cyc,1),0
 ;orientation
 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity p(cyc),0,pA#(cyc),0
 scaler#=0.055+(GetPercent#(charHeight(pChar(cyc)),24)/10000)
 If pAnim(cyc)<10 Then scaler#=0.06
 ScaleEntity p(cyc),scaler#,scaler#,scaler# 
 ;shadows
 LoadShadows(cyc)
End Function

;----------------------------------------------------------------------------
;//////////////////////// 53. MEETING PROCESS ///////////////////////////////
;----------------------------------------------------------------------------
Function Meeting()
;loading message
Loader("Please Wait","Meeting "+charName$(negChar))
ChannelVolume chTheme,0.5
;get punch suggestion
If negTopic=>18 And negTopic=<27
 move=negTopic-17 : its=0
 Repeat
  charPunch(0,move)=Rnd(((move-1)*10)+1,((move-1)*10)+punchList(move))
  its=its+1
 Until charPunch(0,move)<>charPunch(gamChar,move) Or its>1000
EndIf
;costume suggestion
If negTopic=28
 CopyChar(gamChar,0)
 For coz=1 To 3
  Repeat 
   idol=Rnd(1,no_chars)
  Until idol<>gamChar
  charBaggy(gamChar,coz)=charBaggy(idol,coz)
  charHatStyle(gamChar,coz)=charHatStyle(idol,coz)
  charHat(gamChar,coz)=charHat(idol,coz)
  charSpecs(gamChar,coz)=charSpecs(idol,coz)
  If charBody(gamChar,coz)>5 Or charBody(idol,coz)>5 Then charBody(gamChar,coz)=charBody(idol,coz)
  charArms(gamChar,coz)=charArms(idol,coz)
  charGloves(gamChar,coz)=charGloves(idol,coz)
  charShorts(gamChar,coz)=charShorts(idol,coz)
  charLegs(gamChar,coz)=charLegs(idol,coz)
  charShoes(gamChar,coz)=charShoes(idol,coz)
 Next
EndIf
;hairstyle suggestion
If negTopic=29
 CopyChar(gamChar,0)
 its=0
 Repeat 
  idol=Rnd(1,no_chars) : its=its+1
 Until (idol<>gamChar And GetRace(idol)=GetRace(gamChar)) Or its>1000
 charHair(gamChar,1)=charHair(idol,1)
 charHatStyle(gamChar,1)=0
 charHairStyle(gamChar,1)=Rnd(0,no_hairstyles)
 For coz=2 To 3
  charHatStyle(gamChar,coz)=charHatStyle(gamChar,1)
  charHairStyle(gamChar,coz)=charHairStyle(gamChar,1)
  charHair(gamChar,coz)=charHair(gamChar,1)
 Next
EndIf
;get name suggestion
If negTopic=30 Then charName$(0)=GenerateName$()
;load setting
camFoc=2
If negSetting=0 Then negSetting=1
PrepareMeeting()
;reset situation
negStage=0 : negTim=0
negVerdict=0
;bribe amount
negPayOff=charBank(gamChar)/10
negPayOff=RoundOff(negPayOff,100)
If negPayOff<1000 Then negPayOff=1000
If negPayOff>100000 Then negPayOff=100000
If negTopic=37 Or negTopic=38
 negPayOff=charBank(gamChar)/20
 negPayOff=RoundOff(negPayOff,100) 
 If negPayOff<100 Then negPayOff=100
 If negPayOff>10000 Then negPayOff=10000
EndIf
If negTopic=44 Or negTopic=45
 negPayOff=(GetValue(gamChar)-30)*(GetValue(gamChar)-30)
 negPayOff=Rnd(negPayOff*10,negPayOff*100)
 negPayOff=RoundOff(negPayOff,1000)  
EndIf
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
go=0 : gotim=-20 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL 
    gotim=gotim+1
    If gotim>50 Then negTim=negTim+1 
    ;speed-ups
    If gotim>0 And negStage<>1 And negStage<>3 And keytim=0
	 If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1) Then negTim=negTim+100 : keytim=10 ;: PlaySound sMenuBrowse
	EndIf
	
	;CHOICE CONFIRMATION
	If keytim=0 And negStage=1
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10
	 If foc>2 Then foc=2
	 If foc<1 Then foc=1 
	 ;proceed 
     If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  PlaySound sMenuGo : keytim=20
	  negStage=2 : negTim=0
	  If foc=1 Then negVerdict=1
	  If foc=2 Or KeyDown(1) Then negVerdict=-1
	 EndIf
	EndIf
	
	;SPEAKING
	For cyc=1 To no_plays
	 If pChar(cyc)>0
	  ;facial expressions
	  FacialExpressions(cyc)
	  ;shadows
	  For limb=1 To 50
       If pShadow(cyc,limb)>0
        RotateEntity pShadow(cyc,limb),90,EntityYaw(pLimb(cyc,limb),1),0
        PositionEntity pShadow(cyc,limb),EntityX(pLimb(cyc,limb),1),pY#(cyc)+0.4,EntityZ(pLimb(cyc,limb),1)
        If KeyDown(87) Then HideEntity pShadow(cyc,limb)
       EndIf
      Next
      If KeyDown(87) Then HideEntity p(cyc)
     EndIf 
	Next
	
	;CAMERA
	Camera()  
	
 UpdateWorld
 Next  
 ;animation override
 If negSetting=>2
  PointHead(1,FindChild(p(2),"Head"))
  PointHead(2,FindChild(p(1),"Head"))
 EndIf

 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),rX#(400),rY#(65)
 ;reset expressions
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;determine font
 SetFont font(5)
 If GraphicsWidth()=>1024 Then SetFont font(6)
 ;------------------------ TOPICS ----------------------------
 ;0. WELCOME MESSAGE
 If negTopic=0
  If negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Welcome to the Boxing Entertainment Commission,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(charName$(gamChar)+"! I'm glad you accepted our offer...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("We've hand-picked the best fighters from all over",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the world to help get this thing off the ground...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950
   Speak(2,0,3)
   Outline("It's not like anything you've seen before,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but you're gonna love the way we operate!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 And negTim<2600
   Speak(2,0,3)
   Outline("We schedule fights on a more regular basis, which",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("means more money for you and more fun for the fans!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2650 And negTim<3250
   Speak(2,0,3)
   Outline("And in between rank matches, you can also set up",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("your own PPV bouts or take part in tournaments...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>3300 And negTim<3900
   Speak(2,0,3)
   Outline("Hell, we even let you bend the rules to fight",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("in whatever circumstances you can agree on!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>3950 And negTim<4550
   Speak(2,0,2)
   Outline("Along the way, every victory over a superior opponent",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("takes you up the ranks and every loss moves you down...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>4600 And negTim<5200
   Speak(2,0,1)
   Outline("Don't get too comfortable though, because competition",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("is fierce and losers can be replaced at any time!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>5250 And negTim<5850
   Speak(2,0,3)
   Outline("But you look like a winner to me, so let's get you",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("out there kicking some ass and making some money!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>5900 And negTim<6500
   Speak(2,0,2)
   Outline("Be sure to stay in shape, and get a manager to help",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("guide your career once you've made a name for yourself...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>6550 And negTim<7150
   Speak(2,0,3)
   Outline("I'll be watching your first match with great interest,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("so make sure you do us proud! Best of luck out there...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>7200 Then go=1
 EndIf
 ;1. RETIREMENT CONFIRMATION
 If negTopic=1
  optionA$="Yes, retire..." : optionB$="No, keep fighting!"
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Hey, "+charName$(gamChar)+", what's all this I hear about",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("retirement?! Are you sure you want to call it a day?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>650 Then camFoc=1
  If negStage=0 And negTim>700 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1 And gamExperience<48
   Speak(2,0,1)
   Outline("If that's what you want, there's nothing left to say.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I guess some people just haven't got what it takes...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1 And gamExperience=>48
   Speak(2,0,3)
   Outline("Well, I suppose all that remains is to wish you luck.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Perhaps we'll see you behind this desk some time!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,3)
   Outline("Good, I hate to see people throwing away their careers!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Remember you've only ever failed when you give up...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf
 ;2. BOSS ASKS IF YOU WANT TO MOVE UP A CLASS
 If negTopic=2
  optionA$="Yes, turn "+textClass$(charFed(gamChar)+1)+"!" : optionB$="No, stay "+textClass$(charFed(gamChar))+"..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Hey, "+charName$(gamChar)+", have you ever considered",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("moving up to the "+textClass$(charFed(gamChar)+1)+" Division?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("The competition is more fierce and your opponents",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("hit harder, but it's the path to fame and fortune!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,0,3)
   Outline("What d'you say? Are you up to the challenge or",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("shall I give the opportunity to somebody else?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1950 Then camFoc=1
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0 
    PlaySound sPaper : charged=1 
    MoveChar(gamChar,charFed(gamChar)+1)
    charPopularity(gamChar)=charPopularity(gamChar)+1
   EndIf
   Outline("Congratulations, this could be the making of you!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Just make sure you don't snap under the pressure...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1)
   If charged=0 Then charPopularity(gamChar)=charPopularity(gamChar)-1 : charged=1
   Outline("You're either a coward or you lack ambition!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Either way, I'm not sure you belong here...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf
 ;3. BOSS ASKS IF YOU WANT TO MOVE DOWN A CLASS
 If negTopic=3
  optionA$="Yes, turn "+textClass$(charFed(gamChar)-1)+"!" : optionB$="No, stay "+textClass$(charFed(gamChar))+"..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Hey, "+charName$(gamChar)+", have you ever considered",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("moving down to the "+textClass$(charFed(gamChar)-1)+" Division?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("There's no shame in it. A big fish like you",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("could bring a little excitement to the scene!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,0,3)
   Outline("What d'you say? Do you want to struggle as",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("a "+textClass$(charFed(gamChar))+" or succeed as a "+textClass$(charFed(gamChar)-1)+"?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1950 Then camFoc=1
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0 
    PlaySound sPaper : charged=1 
    MoveChar(gamChar,charFed(gamChar)-1)
    charPopularity(gamChar)=charPopularity(gamChar)-1
   EndIf
   Outline("A wise choice! You could waste years of your",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("life by not facing reality in this business...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1)
   If charged=0 Then charPopularity(gamChar)=charPopularity(gamChar)+1 : charged=1
   Outline("Alright, but don't say I didn't offer!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You've got a tough road ahead of you...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf
 ;4. MANAGER ASKS IF YOU WANT TO MOVE UP A CLASS
 If negTopic=4
  optionA$="Yes, turn "+textClass$(charFed(gamChar)+1)+"!" : optionB$="No, stay "+textClass$(charFed(gamChar))+"..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Hey, "+charName$(gamChar)+", how would you feel about",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("moving up to the "+textClass$(charFed(gamChar)+1)+" Division?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("I've managed to convince "+charName$(fedBooker(4))+" that",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("you belong there, so it's yours if you want!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,0,3)
   Outline("What d'you say? Are you ready for the big-time",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("or do you want to be a "+textClass$(charFed(gamChar))+" forever?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1950 Then camFoc=1
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0 
    PlaySound sPaper : charged=1 
    MoveChar(gamChar,charFed(gamChar)+1)
    charPopularity(gamChar)=charPopularity(gamChar)+1
    charHappiness(negChar)=charHappiness(negChar)+1
   EndIf
   Outline("Great, this could be the start of something big!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Just make sure you don't snap under the pressure...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)>0
   Speak(2,0,1)
   If charged=0
    charPopularity(gamChar)=charPopularity(gamChar)-1
    charHappiness(negChar)=charHappiness(negChar)-1
    charged=1
   EndIf
   Outline("You're either a coward or you lack ambition!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Either way, I'm not sure why I'm managing you...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)=0
   Speak(2,0,1)
   If charged=0 
    PlaySound sPaper : charged=1 
    MoveChar(gamChar,charFed(gamChar)-1)
    charPopularity(gamChar)=charPopularity(gamChar)-1
    charHappiness(negChar)=charHappiness(negChar)-1
   EndIf
   Outline("Well, it's a good job I have the final say!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You're stepping up, so get used to the idea...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf
 ;5. MANAGER ASKS IF YOU WANT TO MOVE DOWN A CLASS
 If negTopic=5
  optionA$="Yes, turn "+textClass$(charFed(gamChar)-1)+"!" : optionB$="No, stay "+textClass$(charFed(gamChar))+"..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Hey, "+charName$(gamChar)+", how would you feel about",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("moving down to the "+textClass$(charFed(gamChar)-1)+" Division?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("I know it's a step backwards, but it might do",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("you good to get some easy wins under your belt!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,0,3)
   Outline("What d'you say? Shall I pull some strings to get",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("you demoted or do you want to stick things out?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1950 Then camFoc=1
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0 
    PlaySound sPaper : charged=1 
    MoveChar(gamChar,charFed(gamChar)-1)
    charPopularity(gamChar)=charPopularity(gamChar)-1
    charHappiness(negChar)=charHappiness(negChar)+1
   EndIf
   Outline("That's a relief! There's no point making",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("your life harder than it needs to be...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)>0
   Speak(2,0,1)
   If charged=0 Then charHappiness(negChar)=charHappiness(negChar)-1 : charged=1
   Outline("Alright, but don't say I didn't warn you!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You need to know you place in this business...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)=0
   Speak(2,0,1)
   If charged=0 
    PlaySound sPaper : charged=1 
    MoveChar(gamChar,charFed(gamChar)-1)
    charPopularity(gamChar)=charPopularity(gamChar)-1
    charHappiness(negChar)=charHappiness(negChar)-1
   EndIf
   Outline("Sorry, did I imply that you had a choice?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I know what's best and I'm taking you down!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;6. OPPONENT ASKS FOR REMATCH BASED ON CLOSENESS
 If negTopic=6
  optionA$="Yes, schedule rematch!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,1)
   Outline("Hey, "+charName$(gamChar)+", you got lucky out there!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Everybody knows it could've gone either way...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,1)
   Outline("Give me a rematch next month and I'll prove to",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the whole world that I'm the better fighter!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,1)
   If charged=0 
    PlaySound sPaper : charged=1 
    ScheduleRematch(negChar,gamDate+4)
    charPopularity(gamChar)=charPopularity(gamChar)+1
   EndIf
   Outline("Then it's settled! You better be ready for it",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("because I won't be playing around next time...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   If charged=0 Then charPopularity(gamChar)=charPopularity(gamChar)-1 : charged=1
   Outline("Yeah, you run away with your cheap victory!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("That just makes you look like the real loser...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf
 ;7. OPPONENT WASN'T KNOCKED OUT
 If negTopic=7
  optionA$="Yes, schedule rematch!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,1)
   Outline("Hey, "+charName$(gamChar)+", the judges may have said",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("that you won - but I'm still standing here!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,1)
   Outline("You didn't knock me out, and that's the only",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("thing that anybody respects in this business!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,0,2)
   Outline("You know it's true, so why don't you take me on",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("in a rematch and shut my mouth once and for all?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1950 Then camFoc=1
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,1)
   If charged=0 
    PlaySound sPaper : charged=1 
    ScheduleRematch(negChar,gamDate+4)
    charPopularity(gamChar)=charPopularity(gamChar)+1
   EndIf
   Outline("Then it's settled! You better hit the gym",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("because the suits can't save you next time...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   If charged=0 Then charPopularity(gamChar)=charPopularity(gamChar)-1 : charged=1
   Outline("Ha, I knew you'd be scared to face me again!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("That tells the fans who the real winner is...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;8. OPPONENT DESERVED TO WIN ON POINTS
 If negTopic=8
  optionA$="Yes, schedule rematch!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,1)
   Outline("Hey, "+charName$(gamChar)+", you're not an athlete!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You're just a thug who scored a lucky punch...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,1)
   Outline("Everybody could see that I was the better boxer!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("No way would you have got the judges decision...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,0,2)
   Outline("So why don't you take me on in a rematch and",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("prove that you really are better than me?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1950 Then camFoc=1
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,1)
   If charged=0 
    PlaySound sPaper : charged=1 
    ScheduleRematch(negChar,gamDate+4)
    charPopularity(gamChar)=charPopularity(gamChar)+1
   EndIf
   Outline("Then it's settled! You better sharpen up",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("because I'll be ready for you next time...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   If charged=0 Then charPopularity(gamChar)=charPopularity(gamChar)-1 : charged=1
   Outline("Ha, even you admit you didn't deserve to win!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You know you don't belong in the ring with me...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;9. OPPONENT ASKS FOR REMATCH BASED ON HEALTH
 If negTopic=9
  optionA$="Yes, schedule rematch!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,1)
   Outline("Hey, "+charName$(gamChar)+", you only won because I was",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("out of shape! I didn't have time to prepare...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,1)
   Outline("No way could you beat me on an even playing field!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Give me a month to recuperate and I'll prove it...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,1)
   If charged=0 
    PlaySound sPaper : charged=1 
    ScheduleRematch(negChar,gamDate+4)
    charPopularity(gamChar)=charPopularity(gamChar)+1
   EndIf
   Outline("Then it's settled! What you saw tonight was",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("NOTHING compared to what I'm capable of...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   If charged=0 Then charPopularity(gamChar)=charPopularity(gamChar)-1 : charged=1
   Outline("It's your loss! There's no honour in defeating",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("an opponent that wasn't on top of their game...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;10. OPPONENT ASKS FOR REMATCH BECAUSE OF INJURY
 If negTopic=10
  optionA$="Yes, schedule rematch!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,1)
   Outline("Hey, "+charName$(gamChar)+", you only won because my",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("chances were crippled by this damn injury!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,2)
   Outline("You know that wouldn't happen again, so give me",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("a rematch when I'm fit and we'll settle this...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,2)
   If charged=0 
    PlaySound sPaper : charged=1 
    dateOffset=InjuryStatus(negChar)
    If dateOffset<4 Then dateOffset=4
    ScheduleRematch(negChar,gamDate+dateOffset)
    charPopularity(gamChar)=charPopularity(gamChar)+1
   EndIf
   Outline("That's very gracious of you. You may regret it",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("when you take me on at full strength though!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   If charged=0 Then charPopularity(gamChar)=charPopularity(gamChar)-1 : charged=1
   Outline("You can't leave it like this! If you won't",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("face me then I'll come looking for you...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;11. OPPONENT OFFERS A REMATCH
 If negTopic=11
  optionA$="Yes, schedule rematch!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Hey, "+charName$(gamChar)+", I must admit that I",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("enjoyed our match - and so did the fans!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("It looks like we're onto something here, so",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("what d'you say we try it again next month?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0 
    PlaySound sPaper : charged=1 
    ScheduleRematch(negChar,gamDate+4)
    charPopularity(gamChar)=charPopularity(gamChar)+1
   EndIf
   Outline("Excellent, I can't wait! Let's put on a good",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("show and it should help both our careers...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   If charged=0 Then charPopularity(gamChar)=charPopularity(gamChar)-1 : charged=1
   Outline("I was only trying to make you feel better!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You're used goods as far as I'm concerned...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;12. OPPONENT ASKS FOR PPV REMATCH
 If negTopic=12
  optionA$="Yes, schedule rematch!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,1)
   Outline("Hey, "+charName$(gamChar)+", don't go thinking you're",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("better than me because you won a rank match!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,2)
   Outline("Nobody performs at their best in those circumstances,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("so why don't you take me on in a pay-per-view bout?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,1)
   If charged=0 
    PlaySound sPaper : charged=1 
    ScheduleRematch(negChar,gamDate+2)
    charPopularity(gamChar)=charPopularity(gamChar)+1
   EndIf
   Outline("Then it's settled! Next time the stakes will be",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("raised and you'll see the real "+charName$(negChar)+"...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   If charged=0 Then charPopularity(gamChar)=charPopularity(gamChar)-1 : charged=1
   Outline("Haha, I should have known you lack ambition!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("No one pays to see cowards like you anyway...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;13. OPPONENT OFFERS REMATCH AFTER INJURY
 If negTopic=13
  optionA$="Yes, schedule rematch!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,2)
   Outline("Hey, "+charName$(gamChar)+", I was sorry to see you",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("pick up an injury. It soured my victory!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("To make up for it, why don't we arrange for",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("another match once you've had time to recover?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0 
    PlaySound sPaper : charged=1 
    dateOffset=InjuryStatus(gamChar)
    If dateOffset<4 Then dateOffset=4
    ScheduleRematch(negChar,gamDate+dateOffset)
    charPopularity(gamChar)=charPopularity(gamChar)+1
   EndIf
   Outline("Don't mention it! It'll be worth it to stop",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("people thinking I only win against cripples...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   If charged=0 Then charPopularity(gamChar)=charPopularity(gamChar)-1 : charged=1
   Outline("Hey, I was only trying to do the right thing!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("That injury can ruin your career for all I care...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;14. BOSS INVITES TO INDUSTRY-WIDE TOURNAMENT
 If negTopic=14
  optionA$="Yes, enter tournament!" : optionB$="No, count me out..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Listen, "+charName$(gamChar)+", I'm planning to stage",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("a huge industry-wide boxing tournament...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("It'll be a great chance to step outside of your",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("comfort zone and see who really is the greatest!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,0,3)
   Outline("Can I put your name down for the draw? There's",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("a $10'000 entry fee, but that should pay for itself!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1950 Then camFoc=1
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0 
    PlaySound sCash : charged=1 
    charBank(gamChar)=charBank(gamChar)-10000
    GenerateTournament(32,4,gamDate+4)
   EndIf
   Outline("Great, it wouldn't be a tournament without you!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It kicks off next month, so make sure you're ready...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1)
   If charged=0
    For count=gamDate+4 To gamDate+8
     If gamSchedule(count)=<2 Then gamSchedule(count)=0
    Next  
    charged=1
   EndIf
   Outline("Do you know how many people would kill for this",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("opportunity?! You're a disgrace to your sport...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;15. BOSS INVITES TO DIVISIONAL TOURNAMENT
 If negTopic=15
  optionA$="Yes, enter tournament!" : optionB$="No, count me out..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Listen, "+charName$(gamChar)+", I'm planning to stage",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("a tournament within the "+textClass$(charFed(gamChar))+" Division...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("It'll be a great chance to soar up the ranks by",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("proving yourself against a series of opponents!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,0,3)
   Outline("Can I put your name down for the draw? There's",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("a $1'000 entry fee, but that should pay for itself!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1950 Then camFoc=1
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0 
    PlaySound sCash : charged=1 
    charBank(gamChar)=charBank(gamChar)-1000
    If fedSize(charFed(gamChar))<20 Then GenerateTournament(8,charFed(gamChar),gamDate+4) 
    If fedSize(charFed(gamChar))=>20 Then GenerateTournament(16,charFed(gamChar),gamDate+4)
   EndIf
   Outline("Great, it wouldn't be a tournament without you!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It kicks off next month, so make sure you're ready...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1)
   If charged=0
    For count=gamDate+4 To gamDate+8
     If gamSchedule(count)=<2 Then gamSchedule(count)=0
    Next  
    charged=1
   EndIf
   Outline("Do you know how many people would kill for this",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("opportunity?! You're a disgrace to your sport...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf
 ;16. MANAGER ARRANGES INDUSTRY-WIDE TOURNAMENT
 If negTopic=16
  optionA$="Yes, enter tournament!" : optionB$="No, count me out..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Listen, "+charName$(gamChar)+", I'm told that a huge",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("industry-wide tournament is taking place soon...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("It'll be a great chance to step outside of your",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("comfort zone and prove yourself on the big stage!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,0,3)
   Outline("I've managed to convince the organizers that you",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("belong there, so do you want to go into the draw?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1950 Then camFoc=1
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0 
    PlaySound sPaper : charged=1 
    GenerateTournament(32,4,gamDate+4)
   EndIf
   Outline("Consider it done! I'll cover the entrance fee too.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You just worry about putting in a good performance...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)>0
   Speak(2,0,1)
   If charged=0
    For count=gamDate+4 To gamDate+8
     If gamSchedule(count)=<2 Then gamSchedule(count)=0
    Next  
    charHappiness(negChar)=charHappiness(negChar)-1
    charged=1
   EndIf
   Outline("Do you have any idea what I had to do to make",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("this happen? It's the opportunity of a lifetime!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)=0
   Speak(2,0,1)
   If charged=0 
    PlaySound sPaper : charged=1 
    GenerateTournament(32,4,gamDate+4)
    charHappiness(negChar)=charHappiness(negChar)-1
   EndIf
   Outline("Well I've already entered you into the tournament,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("so it's too late to back out now! Just be there...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;17. MANAGER ARRANGES DIVISIONAL TOURNAMENT
 If negTopic=17
  optionA$="Yes, enter tournament!" : optionB$="No, count me out..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,3)
   Outline("Listen, "+charName$(gamChar)+", I hear the "+textClass$(charFed(gamChar)),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Division is getting its own tournament soon...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("It'll be a great chance to soar up the ranks by",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("proving yourself against a series of opponents!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,0,3)
   Outline("I've managed to convince the organizers that you",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("belong there, so do you want to go into the draw?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1950 Then camFoc=1
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0 
    PlaySound sPaper : charged=1 
    If fedSize(charFed(gamChar))<20 Then GenerateTournament(8,charFed(gamChar),gamDate+4) 
    If fedSize(charFed(gamChar))=>20 Then GenerateTournament(16,charFed(gamChar),gamDate+4)
   EndIf
   Outline("Consider it done! I'll cover the entrance fee too.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You just worry about putting in a good performance...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)>0
   Speak(2,0,1)
   If charged=0
    For count=gamDate+4 To gamDate+8
     If gamSchedule(count)=<2 Then gamSchedule(count)=0
    Next  
    charHappiness(negChar)=charHappiness(negChar)-1
    charged=1
   EndIf
   Outline("Do you have any idea what I had to do to make",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("this happen? It's the opportunity of a lifetime!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)=0
   Speak(2,0,1)
   If charged=0 
    PlaySound sPaper : charged=1 
    If fedSize(charFed(gamChar))<20 Then GenerateTournament(8,charFed(gamChar),gamDate+4) 
    If fedSize(charFed(gamChar))=>20 Then GenerateTournament(16,charFed(gamChar),gamDate+4)
    charHappiness(negChar)=charHappiness(negChar)-1
   EndIf
   Outline("Well I've already entered you into the tournament,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("so it's too late to back out now! Just be there...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;18-27. MANAGER SUGGEST NEW PUNCH
 If negTopic=>18 And negTopic=<27
  move=negTopic-17
  optionA$="Yes, change punch!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,0,3)
   Outline("Hey, "+charName$(gamChar)+", have you ever considered",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("using a '"+punchName$(charPunch(0,move))+"' as your "+Lower$(textPunch$(move))+"?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   quality=0
   If Float#(punchActive(charPunch(0,move)))/punchSpeed#(charPunch(0,move))>Float#(punchActive(charPunch(gamChar,move)))/punchSpeed#(charPunch(gamChar,move)) Then quality=1
   If punchRange#(charPunch(0,move))>punchRange#(charPunch(gamChar,move)) Then quality=2
   If punchRange#(charPunch(0,move))=punchRange#(charPunch(gamChar,move))
    If punchTravel#(charPunch(0,move))>punchTravel#(charPunch(gamChar,move)) Then quality=2
   EndIf
   If punchPower(charPunch(0,move))>punchPower(charPunch(gamChar,move)) Then quality=3
   If quality=0
    Outline("It's not radically different to the '"+punchName$(charPunch(gamChar,move))+"'",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("you're using now, but it's good to mix things up!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If quality=1
    Outline("It tends to connect more quickly than a",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("'"+punchName$(charPunch(gamChar,move))+"', so it could come in handy!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If quality=2
    Outline("It tends to have a better reach than a",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("'"+punchName$(charPunch(gamChar,move))+"', so it could come in handy!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If quality=3
    Outline("It tends to inflict more damage than a",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("'"+punchName$(charPunch(gamChar,move))+"', so it could come in handy!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0
    charPunch(gamChar,move)=charPunch(0,move)
    charHappiness(negChar)=charHappiness(negChar)+1
    gamAgreement(move)=4 : charged=1
   EndIf
   Outline("I'm glad you agree! A few new moves are just",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("what you need to disorientate your opponents...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)>0
   Speak(2,0,1)
   If charged=0 Then charHappiness(negChar)=charHappiness(negChar)-1 : charged=1
   Outline("Fine, we'll struggle on with the same old punches!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Your opponents will see them coming a mile off...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)=0
   Speak(2,0,1)
   If charged=0
    charPunch(gamChar,move)=charPunch(0,move)
    charHappiness(negChar)=charHappiness(negChar)-1
    gamAgreement(move)=4 : charged=1
   EndIf
   Outline("Sorry, did I make it sound like you had a choice?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You'll use that move whether you like it or not!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf
 ;28. MANAGER SUGGEST NEW COSTUME
 If negTopic=28
  optionA$="Yes, keep costume!" : optionB$="No, take it off..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,3)
   Outline("Hey, "+charName$(gamChar)+", what do you think of the",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("new costume that I put together for you?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("It's just what you need to reinvent yourself!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("How would you feel about wearing it in the ring?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0 Then charHappiness(negChar)=charHappiness(negChar)+1 : gamAgreement(13)=4 : charged=1 
   Outline("I'm glad you share my taste! If you like that,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("wait until you see the other outfits I got...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)>0
   Speak(2,0,1)
   If charged=0
    CopyChar(0,gamChar) 
    charHappiness(negChar)=charHappiness(negChar)-1
    charged=1
   EndIf
   Outline("You obviously don't know anything about fashion!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans would love to see you in this outfit...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)=0
   Speak(2,0,1)
   If charged=0 Then charHappiness(negChar)=charHappiness(negChar)-1 : gamAgreement(13)=4 : charged=1
   Outline("Sorry, did I make it sound like you had a choice?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You'll wear what I tell you to, so get used to it!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;29. MANAGER SUGGEST NEW HAIRSTYLE
 If negTopic=29
  optionA$="Yes, keep hairstyle!" : optionB$="No, change it back..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,3)
   Outline("Hey, "+charName$(gamChar)+", what do you think of the",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("new hairstyle that I put together for you?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("It's just what you need to reinvent yourself!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("How would you feel about keeping it like that?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0
    For coz=1 To 3
     charHatStyle(gamChar,coz)=charHatStyle(0,coz)
    Next 
    charHappiness(negChar)=charHappiness(negChar)+1
    gamAgreement(14)=4 : charged=1 
   EndIf
   Outline("I'm glad you like my style! If this boxing thing",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("falls through we should open our own barber shop...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)>0
   Speak(2,0,1)
   If charged=0
    CopyChar(0,gamChar) 
    charHappiness(negChar)=charHappiness(negChar)-1
    charged=1
   EndIf
   Outline("You obviously don't know anything about style!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Everybody will be wearing it like that soon...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)=0
   Speak(2,0,1)
   If charged=0
    For coz=1 To 3
     charHatStyle(gamChar,coz)=charHatStyle(0,coz)
    Next 
    charHappiness(negChar)=charHappiness(negChar)-1
    gamAgreement(14)=4 : charged=1 
   EndIf
   Outline("Well it's too late now, you fool! You should have",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("said something while I was cutting your hair...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;30. MANAGER SUGGEST NEW NAME
 If negTopic=30
  optionA$="Yes, change name!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,3)
   Outline("Hey, "+charName$(gamChar)+", have you ever considered",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("boxing under a different name?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("How would you feel about something like",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("'"+charName$(0)+"'? Doesn't that sound cool?!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0
    charName$(gamChar)=charName$(0)
    charHappiness(negChar)=charHappiness(negChar)+1
    gamAgreement(15)=4 : charged=1 
   EndIf
   Outline("I'm glad you agree! You should have much more",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("success under the identity of '"+charName$(0)+"'...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)>0
   Speak(2,0,1)
   If charged=0 Then charHappiness(negChar)=charHappiness(negChar)-1 : charged=1
   Outline("You obviously don't know anything about marketing!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It's impossible to do business with you morons...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)=0
   Speak(2,0,1)
   If charged=0
    charName$(gamChar)=charName$(0)
    charHappiness(negChar)=charHappiness(negChar)-1
    gamAgreement(15)=4 : charged=1 
   EndIf
   Outline("Sorry, did I make it sound like you had a choice?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Your name is now '"+charName$(0)+"'! Get used to it...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;31. MANAGER SUGGEST NEW STANCE/TAUNTS
 If negTopic=31
  activate=0
  optionA$="Yes, change style!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,3)
   Outline("Hey, "+charName$(gamChar)+", have you ever considered",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("changing the way you carry yourself in the ring?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("You can change your whole outlook with a new",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("stance and few new gestures here and there!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,0,3)
   Outline("I've got some ideas about what you could do.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Do you want me to run through them with you?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1950 Then camFoc=1
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0 Then activate=1 : charHappiness(negChar)=charHappiness(negChar)+1 : charged=1 
   Outline("I'm glad you're receptive to change! Your opponents",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("won't know what to make of you if you mix things up...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)>0
   Speak(2,0,1)
   If charged=0 Then charHappiness(negChar)=charHappiness(negChar)-1 : charged=1
   Outline("You obviously don't know anything about psychology!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Predictable fighters are the weakest of them all...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)=0
   Speak(2,0,1)
   If charged=0 Then activate=1 : charHappiness(negChar)=charHappiness(negChar)-1 : charged=1 
   Outline("Sorry, did I make it sound like you had a choice?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You'll do what I tell you to do, so pay attention!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;activate changes
  If activate=1
   Repeat
    idol=Rnd(1,no_chars)
   Until idol<>gamChar
   charEyes(gamChar)=charEyes(idol)
   charStance(gamChar)=charStance(idol)
   charBeltStyle(gamChar)=Rnd(1,2)
   For count=1 To 3
    charTaunt(gamChar,count)=charTaunt(idol,count)
   Next
   gamAgreement(11)=4
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;32. MANAGER SUGGEST NEW ENTRANCE
 If negTopic=32
  optionA$="Yes, change entrance!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,3)
   Outline("Hey, "+charName$(gamChar)+", I've discovered a great piece",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("of music that you could make your entrance to!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("Do you want to give it a try in your next match?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("We could even update the lighting effects too!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0
    charTheme(gamChar)=Rnd(1,no_themes)
    charThemePitch(gamChar)=22050
    charLight(gamChar)=Rnd(1,no_lightshows)
    charHappiness(negChar)=charHappiness(negChar)+1
    gamAgreement(12)=4 : charged=1 
   EndIf
   Outline("I'm glad you're willing to give it a try!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I'll pass the CD on to the sound engineers...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)>0
   Speak(2,0,1)
   If charged=0 Then charHappiness(negChar)=charHappiness(negChar)-1 : charged=1
   Outline("You obviously don't know anything about music!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("This tune would have made you down with the kids...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)=0
   Speak(2,0,1)
   If charged=0
    charTheme(gamChar)=Rnd(1,no_themes)
    charThemePitch(gamChar)=22050
    charLight(gamChar)=Rnd(1,no_lightshows)
    charHappiness(negChar)=charHappiness(negChar)-1
    gamAgreement(12)=4 : charged=1 
   EndIf
   Outline("Sorry, did I make it sound like you had a choice?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The sound engineers are queuing it up as we speak!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf
 ;33. NEXT OPPONENT WANTS TO BRAWL
 If negTopic=33
  optionA$="Yeah, bring it on!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,1)
   For date=gamDate To 48
    If gamOpponent(date)=negChar Then negDate=date : Exit
   Next
   Outline("Hey, "+charName$(gamChar)+", I can't wait until the",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(DescribeDate$(negDate,0)+" to get my hands on you!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,1)
   Outline("If you really wanna see who's the best, take me",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("on right here away from the rules of the ring!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   If charged=0 Then charHappiness(charManager(negChar))=charHappiness(charManager(negChar))-1 : charged=1 
   Outline("I guess you're not the coward I thought you were,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but even that can't save you from a beating now!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   If charged=0 Then charPopularity(gamChar)=charPopularity(gamChar)-1 : charged=1 
   Outline("Haha, I should have known you were a coward!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I've won our match before it's even started...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;34. DEFEATED OPPONENT WANTS TO BRAWL
 If negTopic=34
  optionA$="Yeah, bring it on!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,1)
   Outline("Hey, "+charName$(gamChar)+", we're not done yet! What",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("happened in that ring doesn't mean anything...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,1)
   Outline("You may be the better boxer, but I'm the better",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("fighter! Take me on right now and I'll prove it...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   If charged=0 Then charHappiness(charManager(gamChar))=charHappiness(charManager(gamChar))-1 : charged=1 
   Outline("Haha, you're out of your depth now! You don't",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("stand a chance without the ref to protect you...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   If charged=0 Then charPopularity(gamChar)=charPopularity(gamChar)-1 : charged=1 
   Outline("Where's the big man that kicked my ass in the ring?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You're nothing without a referee to protect you...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;35. BLACKMAILED TO PRESERVE HEALTH
 If negTopic=35
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"..." : optionB$="No, do your worst!"
  For date=gamDate To 48
   If gamOpponent(date)>0 Then negDate=date : Exit
  Next
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,2)
   Outline("Hey, "+charName$(gamChar)+", I notice you've got a",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("match coming up on the "+DescribeDate$(negDate,0)+"?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,1)
   Outline("It'd be a shame if you didn't make it in one piece!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Give me $"+GetFigure$(negPayOff)+" or I'll end your career right now...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,2)
   If charged=0
    PlaySound sCash : charged=1
    charBank(gamChar)=charBank(gamChar)-negPayOff 
    charPopularity(gamChar)=charPopularity(gamChar)-1
    charHappiness(charManager(gamChar))=charHappiness(charManager(gamChar))-1
   EndIf 
   Outline("Good boy! This extra money will come in handy!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I couldn't possibly hurt somebody so generous...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   Outline("Haha, I was hoping you'd say that! I just",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("wanted an excuse to kick somebody's ass...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;36. THUG OFFERS TO CRIPPLE OPPONENT
 If negTopic=36
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"!" : optionB$="No, forget it..."
  For date=gamDate To 48
   If gamOpponent(date)>0 Then negDate=date : Exit
  Next
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,2)
   Outline("Hey, "+charName$(gamChar)+", I notice you've got a",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("match coming up on the "+DescribeDate$(negDate,0)+"?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,1) : v=NextOpponent() : g=GetGender(v)
   Outline("How would you like me to cripple "+charName$(v),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("for you? Just give me $"+GetFigure$(negPayOff)+" and "+Lower$(He$(g))+"'s finished!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,2) : v=NextOpponent() : g=GetGender(v)
   If charged=0
    PlaySound sCash : charged=1
    charBank(gamChar)=charBank(gamChar)-negPayOff 
    charPopularity(gamChar)=charPopularity(gamChar)-1
    charHappiness(charManager(gamChar))=charHappiness(charManager(gamChar))-1
    ChangeRelationship(negChar,v,-1)
    charHealth(v)=0
   EndIf 
   Outline("A wise choice! When I'm done with "+charName$(v),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(Lower$(He$(g))+"'ll be in no state to win a boxing match...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   Outline("Then I can only assume YOU want to lose!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Come here and I'll make that happen instead...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;37. OFFERED WORK AS REFEREE
 If negTopic=37
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,3)
   Outline("Hey, "+charName$(gamChar)+", we're short of referees tonight",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("and I need somebody to look after the next match...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("Would you be willing to do it if I threw in $"+GetFigure$(negPayOff)+"?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It's got to be easier than fighting for money!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0
    PlaySound sCash : charged=1
    charBank(gamChar)=charBank(gamChar)+negPayOff 
    charPopularity(gamChar)=charPopularity(gamChar)+1
   EndIf 
   Outline("Thanks, you just saved my life! Now get out",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("there and show those animals how to behave...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1)
   Outline("You won't earn an easier $"+GetFigure$(negPayOff)+" all year!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Fine, I'll go out there and do it myself...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf
 ;38. OFFERED WORK AS MANAGER
 If negTopic=38
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,3)
   Outline("Listen, "+charName$(gamChar)+", I've got a big match",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("coming up and I need someone to support me...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("Would you be willing to assist me at ringside?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I'll throw in $"+GetFigure$(negPayOff)+" to make it worth your while!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0
    PlaySound sCash : charged=1
    charBank(gamChar)=charBank(gamChar)+negPayOff 
    charPopularity(gamChar)=charPopularity(gamChar)+1
   EndIf 
   Outline("Thanks, you just saved my life! Steer things",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("in my direction and it'll be over in no time...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   Outline("All you had to do was keep an eye on the match!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Don't come to me the next time you need a favour...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;39. OPPONENT OFFERS TO LIE DOWN
 If negTopic=39
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,1)
   Outline("Hey, "+charName$(gamChar)+", everybody knows you don't",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("stand a chance of beating me tonight!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,2)
   Outline("Fortunately for you, I need some money and",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("may be willing to throw the fight for $"+GetFigure$(negPayOff)+"?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0
    PlaySound sCash : charged=1
    charBank(gamChar)=charBank(gamChar)-negPayOff 
    charPopularity(gamChar)=charPopularity(gamChar)-1
    gamVariable=1
   EndIf 
   Outline("This should buy you a victory! Just remember to",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("take it easy because I won't be fighting back...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   Outline("That was your only chance of beating me! I'll",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("just have to give you an even harder time now...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf
 ;40. OPPONENT ASK YOU TO LIE DOWN
 If negTopic=40
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,2)
   Outline("Listen, "+charName$(gamChar)+", I know you were hoping",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("to tear into me tonight - but I need a favour...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("I can't afford to lose this match, so would",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("you consider lying down if I gave you $"+GetFigure$(negPayOff)+"?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0
    PlaySound sCash : charged=1
    charBank(gamChar)=charBank(gamChar)+negPayOff 
    charPopularity(gamChar)=charPopularity(gamChar)-1
    gamVariable=2
   EndIf 
   Outline("Thanks, you just saved my life! Here's the money.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It'll be worth every penny if you let me win...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   Outline("A victory over you isn't worth that much anyway!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Once you lose, you'll be begging for the money...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;41. MANAGER OFFERS STEROIDS
 If negTopic=41
  optionA$="Yes, use steroids!" : optionB$="No thanks..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,2)
   Outline("Hey, "+charName$(gamChar)+", aren't you tired of busting",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("your ass in the gym and getting nowhere?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("You could fulfill your potential with a simple",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("dose of steroids! Everybody else is doing it...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,0,3)
   Outline("I know where we can get a prescription for $10'000?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It's a small price to pay to transform your career!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1950 Then camFoc=1
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0
    PlaySound sCash : charged=1
    charBank(gamChar)=charBank(gamChar)-10000
    charPower(gamChar)=charPower(gamChar)+1
    charReach(gamChar)=charReach(gamChar)+1
    charDexterity(gamChar)=charDexterity(gamChar)+1
    charAgility(gamChar)=charAgility(gamChar)+1
    charStamina(gamChar)=charStamina(gamChar)+1
    charToughness(gamChar)=charToughness(gamChar)+1
    gamVariable=3
   EndIf 
   Outline("A wise choice! Let's get you juiced up and then",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("we'll head to the gym to make it work for us...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1)
   If charged=0 Then charHappiness(negChar)=charHappiness(negChar)-1 : charged=1
   Outline("In that case, you better get to work in the gym!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Your morals are putting us at a disadvantage...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;42. MANAGER OFFERS PAINKILLERS
 If negTopic=42
  optionA$="Yes, use painkillers!" : optionB$="No thanks..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,2)
   Outline("Hey, "+charName$(gamChar)+", you don't look so good!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Your boxing regime must be taking its toll...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("A simple dose of painkillers should make you feel",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("better! Everybody uses them to cope nowadays...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,0,3)
   Outline("I know where we can get a prescription for $1'000?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It's a small price to pay to salvage your career!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1950 Then camFoc=1
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0
    PlaySound sCash : charged=1
    charBank(gamChar)=charBank(gamChar)-1000 
    charHealth(gamChar)=100
    gamVariable=4
   EndIf 
   Outline("No problem! Once these drugs are in your system",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("you'll be back to full health and raring to go...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1)
   If charged=0 Then charHappiness(negChar)=charHappiness(negChar)-1 : charged=1
   Outline("Well your way of doing things certainly isn't",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("working! You're in no state to do anything...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf
 ;43. MANAGER RECOMMENDS SURGERY
 If negTopic=43
  optionA$="Yes, undergo surgery!" : optionB$="No thanks..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,2)
   Outline("Hey, "+charName$(gamChar)+", you don't need to suffer",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("with that injury for the next "+InjuryStatus(gamChar)+" weeks!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("Let a surgeon take a look at it and I'm sure",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("he'll be able to cut your recovery time in half...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950 And charClause(gamChar,3)=0
   Speak(2,0,3)
   Outline("Since you don't have health insurance, you'll need",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("to put up the full $"+GetFigure$(negPayOff)+" - but surely it's worth it?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950 And charClause(gamChar,3)=1
   Speak(2,0,3)
   Outline("In accordance with our contract, I'd be happy to",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("split the $"+GetFigure$(negPayOff)+" fee if it gets you back in the ring?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950 And charClause(gamChar,3)=2
   Speak(2,0,3)
   Outline("In accordance with our contract, I'll even cover",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the medical fees if it gets you back in the ring?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1950 Then camFoc=1
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0
    If charClause(gamChar,3)=0 Then PlaySound sCash : charBank(gamChar)=charBank(gamChar)-negPayOff 
    If charClause(gamChar,3)=1 Then PlaySound sCash : charBank(gamChar)=charBank(gamChar)-(negPayOff/2)
    For count=0 To 5 
     charInjured(gamChar,count)=charInjured(gamChar,count)/2
    Next
    charged=1
   EndIf 
   Outline("A wise choice! You'll be back in just "+InjuryStatus(gamChar)+" weeks",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("once a medical team has straightened you out...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1)
   If charged=0 Then charHappiness(negChar)=charHappiness(negChar)-1 : charged=1
   Outline("Fine, we'll just wait for your career bleed to",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("death while you sit at home eating ice-cream!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;44. MANAGER ARRANGES COMMERCIAL
 If negTopic=44
  optionA$="Yes, shoot commercial!" : optionB$="No thanks..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,3)
   Outline("Good news, "+charName$(gamChar)+"! A sportswear company has",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("been in touch and they want you for their commercial!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("You'll have to clear your schedule for the next",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("month, but they're willing to pay $"+GetFigure$(negPayOff)+"?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0
    PlaySound sCash : charged=1
    charBank(gamChar)=charBank(gamChar)+negPayOff 
    charPopularity(gamChar)=charPopularity(gamChar)-1
    For date=gamDate+1 To gamDate+4
     gamSchedule(date)=0
    Next
    charHappiness(negChar)=charHappiness(negChar)+1
    charged=1
   EndIf 
   Outline("Treat it as a well paid vacation! The fans will",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("accuse you of selling out, but forget about them...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)>0
   Speak(2,0,1)
   If charged=0 Then charHappiness(negChar)=charHappiness(negChar)-1 : charged=1
   Outline("That was the easiest money you'll make all year!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("A good commercial is worth even more than a title...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)=0
   Speak(2,0,3)
   If charged=0
    PlaySound sCash : charged=1
    charBank(gamChar)=charBank(gamChar)+negPayOff 
    charPopularity(gamChar)=charPopularity(gamChar)-1
    For date=gamDate+1 To gamDate+4
     gamSchedule(date)=0
    Next
    charHappiness(negChar)=charHappiness(negChar)-1
    charged=1
   EndIf 
   Outline("Sorry, did I make it sound like you had a choice?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("We need the money, so do whatever they tell you to!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;45. MANAGER ARRANGES MOVIE
 If negTopic=45
  optionA$="Yes, shoot movie!" : optionB$="No thanks..."
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,3)
   Outline("Good news, "+charName$(gamChar)+"! A movie studio has",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("been in touch and they want to give you a role!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,3)
   Outline("You'll have to clear your schedule for the next",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("month, but they're willing to pay $"+GetFigure$(negPayOff)+"?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0
    PlaySound sCash : charged=1
    charBank(gamChar)=charBank(gamChar)+negPayOff 
    charPopularity(gamChar)=charPopularity(gamChar)+PursueValue(charPopularity(gamChar),100,0)
    For date=gamDate+1 To gamDate+4
     gamSchedule(date)=0
    Next
    charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),100,0)
    charged=1
   EndIf 
   Outline("Treat it as a well paid vacation! Being in a",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("movie should draw you plenty of new fans too...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)>0
   Speak(2,0,1)
   If charged=0 Then charHappiness(negChar)=charHappiness(negChar)-1 : charged=1
   Outline("That was the easiest money you'll make all year!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It could've made you an even bigger star too...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1 And charClause(gamChar,1)=0
   Speak(2,0,3)
   If charged=0
    PlaySound sCash : charged=1
    charBank(gamChar)=charBank(gamChar)+negPayOff 
    charPopularity(gamChar)=charPopularity(gamChar)+PursueValue(charPopularity(gamChar),100,0)
    For date=gamDate+1 To gamDate+4
     gamSchedule(date)=0
    Next
    charHappiness(negChar)=charHappiness(negChar)-1
    charged=1
   EndIf 
   Outline("Sorry, did I make it sound like you had a choice?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You're doing the movie, so get learning your lines!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;46. MANAGER BLACKMAILS YOU
 If negTopic=46
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"..." : optionB$="No, do your job!"
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,1)
   Outline("Hey, "+charName$(gamChar)+", I'm not sure you",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("appreciate what I do for your career!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,1)
   Outline("You'd be nothing without me, so give me $"+GetFigure$(negPayOff),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("right now or I'll take my expertise elsewhere!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,2)
   If charged=0
    PlaySound sCash : charged=1
    charBank(gamChar)=charBank(gamChar)-negPayOff 
    charHappiness(negChar)=charHappiness(negChar)+1
    If charHappiness(negChar)<75 Then charHappiness(negChar)=75
    charAttitude(negChar)=charAttitude(negChar)-PursueValue(charAttitude(negChar),30,0) 
   EndIf 
   Outline("Thanks! I know it sounds unreasonable, but you",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("have no idea what it's like to be a manager...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,1) : ChangeRelationship(gamChar,negChar,-1)
   If charged=0 Then charManager(gamChar)=0 : GenerateContract(gamChar) : charged=1
   Outline("That just shows how ungrateful you really are!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Go and find another manager to look after you...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;47. MANAGER ASKS FOR MUTUAL SPLIT
 If negTopic=47
  optionA$="Yes, terminate contract..." : optionB$="No, honour contract!"
  If negStage=0 And negTim>50 And negTim<650 
   Speak(2,0,1)
   Outline("Listen, "+charName$(gamChar)+", I'm not sure I can go",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("on working with you for another "+charContract(gamChar)+" weeks!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,0,2)
   Outline("You won't enjoy working with me either, so why",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("don't we agree to call it a day and part ways?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1300 Then camFoc=1
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=1
   Speak(2,0,3)
   If charged=0
    PlaySound sPaper : charged=1
    charManager(gamChar)=0
    GenerateContract(gamChar)
    ChangeRelationship(gamChar,negChar,1)
   EndIf 
   Outline("I'm glad we could come to an amicable agreement",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("before things turned sour! It's better this way...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>50 And negTim<650 And negVerdict=-1
   Speak(2,0,3)
   If charged=0 Then charHappiness(negChar)=charHappiness(negChar)+1 : charged=1
   Outline("Alright, if you enjoy working with me that much then",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I must be doing something right! Let's see how it goes...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>700 Then go=1 
 EndIf 
 ;-------------------------- MISSION ASSIGNMENTS ---------------------------------
 ;STANDARD INTRO
 If negTopic>100 And negTopic<120 
  If negTim>50 And negTim<650 
   Speak(2,0,2)
   Outline("Listen, "+charName$(gamChar)+", I've been keeping a close eye",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("on your progress and I think changes need to be made...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
 EndIf
 ;1. IMPROVE POWER
 If negTopic=101
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   gamTarget=charPower(gamChar)+5 : gamDeadline=gamDate+8
   Outline("You're not strong enough to cut it as a boxer!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans pay to see somebody get knocked out...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,1)
   Outline("You've got until the "+DescribeDate$(gamDeadline,0)+" to increase",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("your power to "+gamTarget+"% - otherwise it's YOU that's out!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=1 : go=1
 EndIf
 ;2. IMPROVE REACH
 If negTopic=102
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   gamTarget=charReach(gamChar)+5 : gamDeadline=gamDate+8
   Outline("You haven't got a good enough reach to give the",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("fans the back-and-forth action they pay to see!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,1)
   Outline("Get it up to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0)+" - otherwise",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the only thing you'll be reaching for is the exit door!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=2 : go=1
 EndIf
 ;3. IMPROVE DEXTERITY
 If negTopic=103
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   gamTarget=charDexterity(gamChar)+5 : gamDeadline=gamDate+8
   Outline("The speed of your punches is too slow!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans want to see a little intensity...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,1)
   Outline("Increase your dexterity to "+gamTarget+"% over the next month",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("or I'll show you how fast I can sign your release!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=3 : go=1
 EndIf
 ;4. IMPROVE AGILITY
 If negTopic=104
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   gamTarget=charAgility(gamChar)+5 : gamDeadline=gamDate+8
   Outline("You don't move around the ring fast enough to give",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the fans a show! It's like watching paint dry...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,1)
   Outline("Get your agility up to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("or you'll be jogging all the way to the job centre!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=4 : go=1
 EndIf
 ;5. IMPROVE STAMINA
 If negTopic=105
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   gamTarget=charStamina(gamChar)+5 : gamDeadline=gamDate+8
   Outline("You're not fit enough to give us a decent match!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans never get their money's worth from you...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,1)
   Outline("You've got until the "+DescribeDate$(gamDeadline,0)+" to increase",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("your stamina to "+gamTarget+"% - otherwise I'll throw in the towel!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=5 : go=1
 EndIf
 ;6. IMPROVE TOUGHNESS
 If negTopic=106
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   gamTarget=charToughness(gamChar)+5 : gamDeadline=gamDate+8
   Outline("You're not tough enough to cut it as a fighter!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans pay to see you take some punishment...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,1)
   Outline("If you don't improve your toughness to "+gamTarget+"% by the",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(DescribeDate$(gamDeadline,0)+", I'll show you how tough I can be!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=6 : go=1
 EndIf
 ;7. IMPROVE POPULARITY
 If negTopic=107
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   gamTarget=charPopularity(gamChar)+3 : gamDeadline=gamDate+8
   Outline("You're not popular enough to represent us!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("We're trying to revolutionize a sport here...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,1)
   Outline("Raise your profile to "+gamTarget+"% by the "+DescribeDate$(gamDeadline,0),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("or we'll send you back to the gutter you came from!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=7 : go=1
 EndIf  
 ;8. IMPROVE WIN RATE
 If negTopic=108
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   gamTarget=GetWinRate(gamChar) : gamDeadline=gamDate+8
   Outline("You're getting a reputation for being a loser!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans only get behind boxers that can win...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,1)
   Outline("Raise your win rate beyond "+gamTarget+"% over the next couple",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("of months or I'll give your spot to somebody else!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=8 : go=1
 EndIf 
 ;9. IMPROVE BANK BALANCE
 If negTopic=109
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   gamTarget=charBank(gamChar)+(charBank(gamChar)/5)
   gamTarget=RoundOff(gamTarget,1000)
   If gamTarget<1000 Then gamTarget=1000
   If gamTarget>100000 Then gamTarget=100000
   gamDeadline=gamDate+8
   Outline("Your financial status brings shame on the company!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Our boxers are supposed to be sporting superstars...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,1)
   Outline("Amass a fortune of $"+GetFigure$(gamTarget)+" by the "+DescribeDate$(gamDeadline,0),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("or I'll make sure you never earn another dollar here!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=9 : go=1
 EndIf 
 ;10. GET OUT OF DEBT
 If negTopic=110
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   gamTarget=0 : gamDeadline=gamDate+8
   Outline("Your financial status brings shame on the company!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Our boxers are supposed to be sporting superstars...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,1)
   Outline("You better get out of debt by the "+DescribeDate$(gamDeadline,0),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("or I'll put you out on the street where you belong!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=10 : go=1
 EndIf 
 ;11. LOSE WEIGHT (TO COMPLY WITH CLASS)
 If negTopic=111
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   If charFed(gamChar)=2 Then gamTarget=300  
   If charFed(gamChar)=1 Then gamTarget=200
   gamDeadline=gamDate+8
   Outline("You're getting too big for the "+textClass$(charFed(gamChar))+" Division!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It gives you an unfair advantage over the others...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,2)
   Outline("Get down to "+gamTarget+"lbs by the "+DescribeDate$(gamDeadline,0),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("or you'll have to join the "+textClass$(charFed(gamChar)+1)+" Division...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=11 : go=1
 EndIf 
 ;12. LOSE WEIGHT (TO KEEP JOB)
 If negTopic=112
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   gamTarget=TranslateWeight(gamChar)-10
   gamDeadline=gamDate+8
   Outline("Even by Heavyweight standards, "+TranslateWeight(gamChar)+"lbs is too fat!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Boxers are meant to be perfect physical specimens...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,1)
   Outline("Get down to "+gamTarget+"lbs by the "+DescribeDate$(gamDeadline,0),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("or you'll be waddling your way out of the door!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=12 : go=1
 EndIf 
 ;13. GAIN WEIGHT (TO COMPLY WITH CLASS)
 If negTopic=113
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   If charFed(gamChar)=3 Then gamTarget=250  
   If charFed(gamChar)=2 Then gamTarget=200
   gamDeadline=gamDate+8
   Outline("You're not big enough to cut it as a "+textClass$(charFed(gamChar))+".",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It's almost like sending a woman into the ring!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,2)
   Outline("Get your weight up to "+gamTarget+"lbs by the "+DescribeDate$(gamDeadline,0),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("or you'll have to drop down to the "+textClass$(charFed(gamChar)-1)+" Division...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=13 : go=1
 EndIf  
 ;14. GAIN WEIGHT (TO KEEP JOB)
 If negTopic=114
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   gamTarget=TranslateWeight(gamChar)+10
   gamDeadline=gamDate+8
   Outline("Even for a Lightweight, "+TranslateWeight(gamChar)+"lbs is too frail!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Boxers are supposed to be formidable athletes...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,1)
   Outline("Get your weight up to "+gamTarget+"lbs by the "+DescribeDate$(gamDeadline,0),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("or the only job you'll have here is making the coffee!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=14 : go=1
 EndIf 
 ;15. GET OFF BOTTOM OF RANKINGS
 If negTopic=115
  If negTim>700 And negTim<1300 
   Speak(2,0,1)
   gamTarget=charRank(gamChar)
   gamDeadline=gamDate+8
   Outline("You can't sit at the bottom of the rankings forever!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Plenty of boxers would like the opportunity you have...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1950 
   Speak(2,0,1)
   Outline("Start making progress by the "+DescribeDate$(gamDeadline,0),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("or I'll replace you with somebody that will!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>2000 Then gamMission=15 : go=1
 EndIf     
 ;MISSION ACCOMPLISHED! (GENERIC)
 If negTopic=120
  If negTim>50 And negTim<650 
   Speak(2,0,3)
   Outline("Congratulations, "+charName$(gamChar)+"! You followed my",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("advice and made your prospects better than ever...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300 
   Speak(2,0,3)
   If charged=0 
    PlaySound sCash : charged=1
    charBank(gamChar)=charBank(gamChar)+10000
   EndIf
   Outline("As a reward for your struggle, here's a $10'000 bonus!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I'll still be watching though, so don't get complacent...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 Then gamMission=0 : go=1
 EndIf
 ;WEIGHT ACHIEVEMENT
 If negTopic=121
  If negTim>50 And negTim<650 
   Speak(2,0,3)
   Outline("Congratulations, "+charName$(gamChar)+"! At "+TranslateWeight(gamChar)+"lbs,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("you belong in the "+textClass$(charFed(gamChar))+" Division...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission=0 : go=1
 EndIf
 ;FINANCIAL ACHIEVEMENT
 If negTopic=122
  If negTim>50 And negTim<650 
   Speak(2,0,3)
   Outline("Congratulations, "+charName$(gamChar)+"! With $"+GetFigure$(charBank(gamChar)),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("in the bank, you're an asset to this company...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission=0 : go=1
 EndIf
 ;MISSED FAILED (GENERIC)
 If negTopic=130
  If negTim>50 And negTim<650 
   Speak(2,0,1)
   Outline("Well, "+charName$(gamChar)+", your time is up and it",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("appears that you've failed to follow my advice...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300 
   Speak(2,0,1) : ChannelPitch chTheme,40000
   Outline("Slackers like you don't belong in MY boxing ring!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Clean out your locker and get out of my sight...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 Then camFoc=1 : pEyes(camFoc)=1
  If negTim>1650 Then gamMission=0 : go=1
 EndIf
 ;FAILED TO LOSE WEIGHT
 If negTopic=131
  If negTim>50 And negTim<650 
   Speak(2,0,1)
   Outline("Well, "+charName$(gamChar)+", your time is up and you're",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("still too heavy to cut it as a "+textClass$(charFed(gamChar))+"...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300 
   Speak(2,0,2)
   If charged=0 Then MoveChar(gamChar,charFed(gamChar)+1) : charged=1
   Outline("I have no choice but to move you to the "+textClass$(charFed(gamChar)+1),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Division. I'm sure you'll be more at home there...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 Then gamMission=0 : go=1
 EndIf 
 ;FAILED TO GAIN WEIGHT
 If negTopic=132
  If negTim>50 And negTim<650 
   Speak(2,0,1)
   Outline("Well, "+charName$(gamChar)+", your time is up and you're",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("still too small to cut it as a "+textClass$(charFed(gamChar))+"...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300 
   Speak(2,0,2)
   If charged=0 Then MoveChar(gamChar,charFed(gamChar)+1) : charged=1
   Outline("I have no choice but to move you to the "+textClass$(charFed(gamChar)-1),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Division. I'm sure you'll be more at home there...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 Then gamMission=0 : go=1
 EndIf 
 ;---------- OPTION BOX ---------------
 If negStage=1 And negVerdict=0
  ;reflect mood
  mood=2
  If foc=1 Then mood=3
  If foc=2 Then mood=1
  Speak(1,0,mood)
  ;display options
  DrawOption(1,rX#(400),rY#(520),optionA$,"")
  DrawOption(2,rX#(400),rY#(560),optionB$,"")
  ;stat reminder
  char=negChar
  If negChar=charManager(gamChar) And negTopic<>46 And negTopic<>47 Then char=gamChar
  If negChar=fedBooker(4) Then char=gamChar
  DrawProfile(char,-1,-1,0)
 EndIf
 ;return camera
 If negStage=2 And negTim>10 Then camFoc=2
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX(),MouseY()
 ;mask shaky start
 If gotim=<0 Then Loader("Please Wait","Meeting "+charName$(negChar))

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound
ChannelVolume chTheme,1.0	
FreeTimer timer
;free entities
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity dummy
FreeEntity light(1)
FreeEntity lightPivot
;remove characters
For cyc=1 To no_plays
 If pChar(cyc)>0
  FreeEntity p(cyc)
  For limb=1 To 50
   If pShadow(cyc,limb)>0
    FreeEntity pShadow(cyc,limb)
   EndIf
  Next
 EndIf
Next
;proceed
screen=20
If negTopic=0 Then cupSlot=3+slot : gamScroll=-((GetMonth(gamDate)-1)*125)
If (negTopic=1 And negVerdict=1) Or negTopic=130 Then screen=25
;detour to brawl
If (negTopic=>33 And negTopic=<34 And negVerdict=1) Or (negTopic=>35 And negTopic=<36 And negVerdict=-1)
 For cyc=1 To optPlayLim
  pChar(cyc)=0
  pControl(cyc)=0
 Next
 no_plays=2
 pChar(1)=gamChar : pControl(1)=3
 pChar(2)=negChar : pControl(2)=0
 matchPreset=1 : GetMatch()
 If negSetting=>6 And negSetting=<9 Then matchLocation=1
 If negSetting=>10 And negSetting=<13 Then matchLocation=2
 If gamResult(gamDate)=0 Then GenerateArena(0)
 screen=50 : screenAgenda=12
EndIf
;detour to referee work
If negTopic=37 And negVerdict=1
 For cyc=1 To optPlayLim
  pChar(cyc)=0
  pControl(cyc)=0
 Next
 no_plays=3
 Repeat
  pChar(1)=Rnd(1,no_chars)
 Until charFed(pChar(1))=<3 And pChar(1)<>gamChar And InjuryStatus(pChar(1))=0
 Repeat
  pChar(2)=Rnd(1,no_chars)
 Until charFed(pChar(2))=charFed(pChar(1)) And pChar(2)<>pChar(1) And pChar(2)<>gamChar And InjuryStatus(pChar(2))=0
 pChar(3)=gamChar
 matchPreset=5 : GetMatch() : matchRounds=6
 If gamResult(gamDate)=0 Then GenerateArena(0)
 screen=55 : screenAgenda=13
EndIf
;detour to managerial work
If negTopic=38 And negVerdict=1
 For cyc=1 To optPlayLim
  pChar(cyc)=0
  pControl(cyc)=0
 Next
 no_plays=2+optReferee
 pChar(1)=negChar
 charManager(pChar(1))=gamChar
 charContract(pChar(1))=1
 Repeat
  pChar(2)=Rnd(1,no_chars)
 Until charFed(pChar(2))=charFed(pChar(1)) And pChar(2)<>pChar(1) And pChar(2)<>gamChar And InjuryStatus(pChar(2))=0
 If optReferee>0
  Repeat
   randy=Rnd(0,1)
   If randy=0 Then pChar(3)=Rnd(1,no_chars)
   If randy=1 Then pChar(3)=fedRoster(4,Rnd(1,fedSize(4)))
  Until charFed(pChar(3))=<4 And pChar(3)<>charManager(pChar(1)) And pChar(3)<>charManager(pChar(2)) And InjuryStatus(pChar(3))=0
 EndIf
 matchPreset=5 : GetMatch() : matchRounds=6
 If gamResult(gamDate)=0 Then GenerateArena(0)
 screen=55 : screenAgenda=14
EndIf
End Function

;/////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS ------------------------
;/////////////////////////////////////////////////////////////////

;SCHEDULE REMATCH
Function ScheduleRematch(char,date)
 ;repeat current settings
 gamSchedule(date)=3
 gamOpponent(date)=negChar
 gamMatch(date)=gamMatch(gamDate)
 gamRounds(date)=gamRounds(gamDate)
 gamVenue(date)=gamVenue(gamDate)
 ;upgrade rank match to PPV
 If gamSchedule(gamDate)=<2
  gamRounds(date)=12
  gamVenue(date)=Rnd(11,26)
 EndIf
End Function

;CHANGE RELATIONSHIP
Function ChangeRelationship(char,v,relation)
 charRelationship(char,v)=relation
 charRelationship(v,char)=relation
End Function