;//////////////////////////////////////////////////////////////////////////////
;--------------------------- BOOKING ENCORE: MEETINGS -------------------------
;//////////////////////////////////////////////////////////////////////////////

;----------------------------------------------------------------
;/////////////////// RISK FORMAL MEETINGS ///////////////////////
;----------------------------------------------------------------
Function RiskFormalMeetings()
 ;nothing by default
 fed=gamFed(slot)
 negTopic=0 : negChar=0
 ;random events
 randy=Rnd(0,20)
 If GetDate()=<44 And gamSchedule(slot,GetDate()+4)=<2
  inter=0
  For count=GetDate() To 48
   If gamSchedule(slot,count)=5 Then inter=1
  Next
  If randy=0 And inter=0 Then negTopic=63 : negChar=fedBooker(Rnd(1,6)) ;inter-promotional challenge 
  If randy=1 Then negTopic=61 : negChar=205 ;charity suggestion
  If randy=2 Then negTopic=62 : negChar=205 ;PPV tour suggestion
 EndIf
 If gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<5
  If randy=3 Then negTopic=66 : negChar=205 ;power failure
  If randy=4 And optFX>0 Then negTopic=67 : negChar=205 ;bomb scare
 EndIf
 If randy=5 And fedSize(fed)>5 Then negTopic=68 : negChar=fedBooker(8) ;movie offer
 If randy=6 And fedSize(fed)>5 Then negTopic=69 : negChar=fedBooker(8) ;TV offer
 If randy=7 And fedSize(fed)>5 Then negTopic=70 : negChar=fedBooker(8) ;magazine offer
 If randy=8 And fedBank(fed)>10000 Then negTopic=71 : negChar=fedBooker(8) ;game offer
 If randy=9 And fedBank(fed)>10000 Then negTopic=72 : negChar=fedBooker(8) ;DVD offer
 ;drug scandal!
 If gamVariable(slot)=2 Or gamOldVariable(slot)=2
  randy=Rnd(0,10)
  If randy=0 Then negTopic=65 : negChar=205
 EndIf
 ;URGENT ISSUES
 ;assess roster strengths
 tempPop=0 : tempStr=0 : tempSkl=0 : tempAgl=0
 tempStam=0 : tempTough=0 : tempFem=0
 For count=1 To fedSize(fed)
  If charPop(fedRoster(fed,count))=>90 Then tempPop=1
  If charStr(fedRoster(fed,count))=>90 Then tempStr=1
  If charSkl(fedRoster(fed,count))=>90 Then tempSkl=1
  If charAgl(fedRoster(fed,count))=>90 Then tempAgl=1
  If charStam(fedRoster(fed,count))=>90 Then tempStam=1
  If charTough(fedRoster(fed,count))=>90 Then tempTough=1
  If GetGender(fedRoster(fed,count))=1 Then tempFem=1
 Next
 ;mission assignments
 If gamMission(slot)=0 And GetDate()=<42 And gamExperience(slot)>4
  randy=Rnd(0,30)
  If (randy=1 And fedPop(fed)=<85) Or fedPop(fed)<50 Then negTopic=81 : negChar=205 ;improve popularity
  If (randy=2 And fedRep(fed)<80) Or fedRep(fed)<50 Then negTopic=82 : negChar=205 ;improve reputation
  If randy=3 And fedBank(fed)=>10000 And fedBank(fed)<1000000 Then negTopic=83 : negChar=205 ;improve finances
  If randy=4 And fedSize(fed)<optFedLim Then negTopic=86 : negChar=205 ;attain character
  If randy=5 And fedSize(fed)>20 Then negTopic=87 : negChar=205 ;remove character
  If randy=6 And fedSize(fed)>5 Then negTopic=88 : negChar=205 ;crown world champion
  If randy=7 Or fedSize(fed)=<10 Then negTopic=89 : negChar=205 ;change roster size 
  If (randy=8 And CountProductions()<13) Or CountProductions()=0 Then negTopic=90 : negChar=205 ;acquire production
  If randy=9 And fedSize(fed)>5 Then negTopic=91 : negChar=205 ;crown inter champion
  If randy=10 And fedSize(fed)>5 Then negTopic=92 : negChar=205 ;crown tag champions
  If randy=11 And fedSize(fed)<optFedLim
   rando=Rnd(1,6)
   If rando=1 And tempPop=0 Then negTopic=98 : negChar=205 ;attain popular character
   If rando=2 And tempStr=0 Then negTopic=93 : negChar=205 ;attain strong character
   If rando=3 And tempSkl=0 Then negTopic=94 : negChar=205 ;attain skillful character
   If rando=4 And tempAgl=0 Then negTopic=95 : negChar=205 ;attain agile character
   If rando=5 And tempStam=0 Then negTopic=96 : negChar=205 ;attain fit character
   If rando=6 And tempTough=0 Then negTopic=97 : negChar=205 ;attain tough character
  EndIf
  If randy=12 And tempFem=0 And fedSize(fed)<optFedLim Then negTopic=99 : negChar=205 ;attain female character
  If fedBank(fed)=<0 Then negTopic=84 : negChar=205 ;get out of debt!
  If showRank(fed)>1 And showOldRank(fed)=1 Then negTopic=85 : negChar=205 ;regain top spot
 EndIf
 ;mission completions!
 If gamMission(slot)=1 And fedPop(fed)=>gamTarget(slot) Then negTopic=100 : negChar=205 ;improved popularity
 If gamMission(slot)=2 And fedRep(fed)=>gamTarget(slot) Then negTopic=100 : negChar=205 ;improved reputation
 If gamMission(slot)=3 And fedBank(fed)=>gamTarget(slot) Then negTopic=100 : negChar=205 ;improved finances 
 If gamMission(slot)=4 And fedBank(fed)>0 Then negTopic=100 : negChar=205 ;got out of debt
 If gamMission(slot)=5 And showRank(fed)=1 Then negTopic=100 : negChar=205 ;regained top spot
 If gamMission(slot)=6 
  If charFed(gamTarget(slot))=fed Then negTopic=100 : negChar=205 ;attained character
 EndIf
 If gamMission(slot)=7
  If charFed(gamTarget(slot))<>fed Then negTopic=100 : negChar=205 ;removed character 
 EndIf
 If gamMission(slot)=8 And fedChampWorld(fed)=gamTarget(slot) Then negTopic=100 : negChar=205 ;crowned world champion
 If gamMission(slot)=9 And fedSize(fed)=>gamTarget(slot) Then negTopic=100 : negChar=205 ;expanded roster
 If gamMission(slot)=10
  If gamProd(slot,gamTarget(slot))>0 Or gamTarget(slot)=0 Then negTopic=100 : negChar=205 ;acquired production
 EndIf
 If gamMission(slot)=11 And fedChampInter(fed)=gamTarget(slot) Then negTopic=100 : negChar=205 ;crowned inter champion
 If gamMission(slot)=12 And TitleHolder(gamTarget(slot),3) Then negTopic=100 : negChar=205 ;crowned tag champions
 If gamMission(slot)=13 And tempStr=1 Then negTopic=100 : negChar=205 ;acquired strong character
 If gamMission(slot)=14 And tempSkl=1 Then negTopic=100 : negChar=205 ;acquired skillful character
 If gamMission(slot)=15 And tempAgl=1 Then negTopic=100 : negChar=205 ;acquired agile character
 If gamMission(slot)=16 And tempStam=1 Then negTopic=100 : negChar=205 ;acquired fit character
 If gamMission(slot)=17 And tempTough=1 Then negTopic=100 : negChar=205 ;acquired tough character
 If gamMission(slot)=18 And tempPop=1 Then negTopic=100 : negChar=205 ;acquired popular character 
 If gamMission(slot)=19 And tempFem=1 Then negTopic=100 : negChar=205 ;acquired female character 
 If gamMission(slot)=20 And fedSize(fed)=<gamTarget(slot) Then negTopic=100 : negChar=205 ;reduced roster
 ;mission failures!
 If gamMission(slot)>0 And GetDate()=>gamDeadline(slot) And negTopic<>100 Then gamComplete(slot)=-1
 ;confirm tribute participation
 If gamSchedule(slot,GetDate())=3 Then negTopic=60 : negChar=205
 ;proceed
 If negTopic>0 And negChar>0 And negChar<>gamChar(slot) Then screen=53 : Meeting()
End Function

;----------------------------------------------------------------
;/////////////////// RISK CASUAL MEETINGS ///////////////////////
;----------------------------------------------------------------
Function RiskCasualMeetings(factor)
 fed=gamFed(slot)
 ;scan roster
 For count=1 To fedSize(fed)
  negTopic=0 : negChar=fedRoster(fed,count)
  If negChar<>gamChar(slot) And charVacant(negChar)=0 And charInjured(negChar)=<1
   ;allegiance change
   randy=Rnd(0,300*factor)
   ;If count=fedSize(fed)/2 Then randy=17
   If randy=<1 And charHeel(negChar)=0 Then negTopic=1 
   If randy=<1 And charHeel(negChar)=1 Then negTopic=2 
   ;champion criticisms
   If randy=2 And TitleHolder(negChar,0)=0 And fedChampWorld(fed)>0
    rando=Rnd(1,10)
    If rando=1 And charPop(negChar)>charPop(fedChampWorld(fed)) Then negTopic=3 
    If rando=2 And charStr(negChar)>charStr(fedChampWorld(fed)) Then negTopic=4
    If rando=3 And charSkl(negChar)>charSkl(fedChampWorld(fed)) Then negTopic=5
    If rando=4 And charAgl(negChar)>charAgl(fedChampWorld(fed)) Then negTopic=6
    If rando=5 And charStam(negChar)>charStam(fedChampWorld(fed)) Then negTopic=7
    If rando=6 And charTough(negChar)>charTough(fedChampWorld(fed)) Then negTopic=8
    If rando=8 And charAtt(negChar)>charAtt(fedChampWorld(fed)) Then negTopic=9
    If rando=9 And charAge(negChar)<charAge(fedChampWorld(fed)) Then negTopic=10
    If rando=10 And charAge(negChar)>charAge(fedChampWorld(fed)) Then negTopic=11
   EndIf
   ;inter title request
   If randy=3 And TitleHolder(negChar,0)=0 And fedChampInter(fed)>0 Then negTopic=12
   ;tag title request
   If randy=4 And charFriend(negChar)>0 And TitleHolder(negChar,0)=0 And TitleHolder(charFriend(negChar),0)=0 And fedChampTag(fed,1)>0
    negTopic=13 
   EndIf
   ;team requests
   If randy=5 And charFriend(negChar)>0 And charManager(negChar)=0 And TitleHolder(negChar,0)=0 And TitleHolder(charFriend(negChar),0)=0
    negTopic=14 ;form team with story friend
   EndIf
   If randy=6 And charRealFriend(negChar)>0 And charFed(charRealFriend(negChar))=fed And charFriend(negChar)<>charRealFriend(negChar) And TitleHolder(negChar,0)=0 And TitleHolder(charRealFriend(negChar),0)=0
    negTopic=15 ;form team with real friend
   EndIf
   If randy=7 And charFriend(negChar)>0 And charManager(negChar)=0 Then negTopic=19 ;take story friend as manager
   If randy=8 And charRealFriend(negChar)>0 And charManager(negChar)=0 And charFed(charRealFriend(negChar))=fed And charHeel(charRealFriend(negChar))=charHeel(negChar)
    negTopic=20 ;take real friend as manager
   EndIf
   If randy=9 And charManager(negChar)>0 And TitleHolder(negChar,3)=0 Then negTopic=21 ;remove manager
   If randy=10 And charFriend(negChar)>0 And TitleHolder(negChar,3)=0 Then negTopic=22 ;end friendship
   ;production suggestion
   If randy=11 And CountProductions()<13 Then negTopic=24
   ;health requests
   If randy=12 And charTrainCourse(negChar)>0 And fedBank(fed)>0 Then negTopic=25 ;steroids
   If gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<4 And charInjured(negChar)=0 And charVacant(negChar)=0 And charTrainCourse(negChar)=0
    If randy=13 And charHealth(negChar)<50 And fedBank(fed)>0 Then negTopic=26 ;painkillers
    If randy=>14 And randy=<15 And charHealth(negChar)<50 And charWorked(negChar)=0 Then negTopic=27 ;day of rest
    If randy=16 Then negTopic=28 ;personal problems
   EndIf
   ;gimmick suggestions
   If randy=17 Or (randy=18 And gamProd(slot,15)>0) Then negTopic=31 ;costume
   If (randy=19 And gamProd(slot,8)>0) Or (randy=20 And gamProd(slot,9)>0) Then negTopic=32 ;entrance
   If randy=21 Then negTopic=33 ;style
   If randy=22 Then negTopic=34 ;moves
   If randy=23 Then negTopic=35 ;name
   If randy=24 And charFriend(negChar)>0 And GetRace(negChar)=GetRace(charFriend(negChar)) And charBody(charFriend(negChar),1)<>charBody(negChar,1) And charLegs(charFriend(negChar),1)<>charLegs(negChar,1) 
    negTopic=36 ;synchronize costumes
   EndIf
   ;invasion!
   If randy=25 And gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<4 And gamSegments(slot)=0
    Repeat
     gamInterProm(slot,GetDate())=Rnd(1,6)
    Until gamInterProm(slot,GetDate())<>fed
    negTopic=37
   EndIf
   ;political demands
   If randy=26 And charRealFriend(negChar)>0 And charFed(charRealFriend(negChar))<>fed And charFed(charRealFriend(negChar))=<8 And fedSize(fed)<optFedLim
    negTopic=40 ;hire friend
   EndIf
   If charRealEnemy(negChar)>0 And charFed(charRealEnemy(negChar))=fed And charRealEnemy(negChar)<>gamChar(slot) And charVacant(charRealEnemy(negChar))=0
    If randy=27 And fedSize(7)<optFedLim Then negTopic=41 ;remove enemy
    If randy=28 And gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<4 Then negTopic=42 ;send enemy home
   EndIf
   If randy=29 And charContract(negChar)>0 And charHap(negChar)<60 And TitleHolder(negChar,0)=0 And fedSize(7)<optFedLim
    negTopic=44 ;mutual termination
   EndIf
   If gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<4 And gamSegments(slot)=0
    If randy=30 Or (randy=31 And TitleHolder(negChar,0)>0) Then negTopic=43 ;held up for money
    If randy=32 And charPop(negChar)=>60 And charAtt(negChar)<70 And charHap(negChar)<70 Then negTopic=45 ;protest! 
   EndIf
   ;random suggestions
   If randy=33 And GetRatio(fed,charHeel(negChar))=>5 And charManager(negChar)=0 And TitleHolder(negChar,0)=0
    negTopic=46 ;team with random
   EndIf
   If randy=34 And TitleHolder(negChar,3)=0
    If charHeel(negChar)=0 And GetRatio(fed,1)=>5 Then negTopic=47 ;feud with random
    If charHeel(negChar)=1 And GetRatio(fed,0)=>5 Then negTopic=47 ;feud with random
   EndIf
   ;proceed
   If negTopic>0 And negChar>0 And screen<>50 Then screen=53 : Meeting()
  EndIf
 Next
End Function

;----------------------------------------------------------------
;///////////////// RISK POST-MATCH MEETINGS /////////////////////
;----------------------------------------------------------------
Function RiskLateMeetings()
 ;nothing by default
 fed=gamFed(slot)
 negTopic=0 : negChar=0 : pChar(0)=0
 ;MATCH CIRCUMSTANCES
 If gamSchedule(slot,GetDate())<>5
  For cyc=1 To no_wrestlers
   If charInjured(pChar(cyc))=0 And charVacant(pChar(cyc))=0
    ;team with casual partner
    If matchTeams>0 And no_wrestlers=<6
     partner=0
     For v=1 To no_wrestlers
      If cyc<>v And pTeam(cyc)=pTeam(v) And partner=0 Then partner=pChar(v)
     Next
     randy=Rnd(0,1)
     If randy=0 And partner>0 And partner<>charFriend(pChar(cyc)) And pChar(cyc)<>charFriend(partner)
      negTopic=48 : negChar=pChar(cyc) : pChar(0)=partner
     EndIf 
    EndIf
    ;close match
    If no_wrestlers=<4 And matchTeams=>0
     randy=Rnd(0,4)
     If randy=0 And matchLoser=cyc And pTeam(matchWinner)<>pTeam(cyc) And pHealth(cyc)=>pHealth(matchWinner)-10 And pHealth(cyc)=<pHealth(matchWinner)+10 And pChar(matchWinner)<>charEnemy(pChar(cyc))
      negTopic=30 : negChar=pChar(cyc) : pChar(0)=pChar(matchWinner) 
     EndIf
    EndIf
    ;content prompts turn
    If no_wrestlers=<4 And matchTeams=0
     randy=Rnd(0,10)
     If randy=<1 And MatchContent()=>3 And charHeel(pChar(cyc))=0 Then negTopic=38 : negChar=pChar(cyc) ;heel turn
     If randy=2 And MatchContent()=<1 And charHeel(pChar(cyc))=1 Then negTopic=39 : negChar=pChar(cyc) ;face turn
    EndIf
    ;blame official referee
    randy=Rnd(0,4)
    If randy=0 Or (randy=1 And matchPromo=28)
     reffer=pChar(no_wrestlers+1) 
     If matchLoser=cyc And no_refs>0 And reffer<>charEnemy(pChar(cyc)) And DesignatedRef(reffer)=0 And charPop(reffer)=>60
      negTopic=18 : negChar=pChar(cyc) : pChar(0)=reffer 
     EndIf
    EndIf
    ;blame unofficial referee
    reffer=0
    For v=1 To no_plays
     If v>no_wrestlers+no_refs And pRole(v)=1 Then reffer=pChar(v)
    Next
    randy=Rnd(0,2)
    If randy=0 And reffer>0 And matchLoser=cyc And reffer<>charEnemy(pChar(cyc)) And DesignatedRef(reffer)=0
     negTopic=18 : negChar=pChar(cyc) : pChar(0)=reffer 
    EndIf
    ;interferences
    randy=Rnd(0,2)
    helper=0
    For v=1 To no_plays
     If pRole(v)=2 And pTeam(v)=pTeam(cyc) Then helper=pChar(v)
    Next
    If randy=0 And helper>0 And helper<>charFriend(pChar(cyc)) And helper<>charManager(pChar(cyc))
     negTopic=16 : negChar=pChar(cyc) : pChar(0)=helper ;friends with helper (same team)
    EndIf
    If randy=1 And matchWinner=cyc And matchLoser>0 And pTeam(matchLoser)<>pTeam(cyc) And pInvader(matchLoser)>0 And pInvader(matchLoser)<>charFriend(pChar(cyc))
     negTopic=16 : negChar=pChar(cyc) : pChar(0)=pInvader(matchLoser) ;friends with helper (opposed enemy)
    EndIf
    If (randy=0 Or (randy=1 And matchLoser=cyc)) And pInvader(cyc)>0 And pInvader(cyc)<>charEnemy(pChar(cyc))
     negTopic=17 : negChar=pChar(cyc) : pChar(0)=pInvader(cyc) ;enemies with intruder
    EndIf
    ;turn on team-mate
    randy=Rnd(0,4)
    If randy=0 And matchTeams>0 And matchLoser<>cyc And pTeam(matchLoser)=pTeam(cyc) And pTeam(matchWinner)<>pTeam(cyc) And TitleHolder(pChar(cyc),3)=0
     negTopic=23 : negChar=pChar(cyc) : pChar(0)=pChar(matchLoser) 
    EndIf
    ;foreigner sparks inter-promotional
    inter=0
    For count=GetDate() To 48
     If gamSchedule(slot,count)=5 Then inter=1
    Next
    If inter=0 And GetDate()=<44 And pInvader(cyc)>0 And charFed(pInvader(cyc))<>gamFed(slot) And charFed(pInvader(cyc))=<6
     negTopic=29 : negChar=pInvader(cyc) 
    EndIf
    If inter=0 And GetDate()=<44 And matchPromo=56 And charFed(pChar(cyc))<>gamFed(slot) Then negTopic=29 : negChar=pChar(cyc)
   EndIf
  Next
 EndIf
 ;GENERAL SUGGESTIONS
 ;pay for damages
 If MatchContent()=>3 And fedBank(fed)>0 And gamSchedule(slot,GetDate()+1)=>1 And gamSchedule(slot,GetDate()+1)=<5 And GetDate()=<47
  factor=MatchContent()*5
  randy=Rnd(0,30-factor)
  If randy=<1 Then negTopic=73 : negChar=205
 EndIf
 ;war offer at inter-promotionals
 If gamSchedule(slot,GetDate())=5 And gamSegments(slot)=3 Then negTopic=64 : negChar=fedBooker(gamInterProm(slot,GetDate()))
 ;proceed
 If negTopic>0 And negChar>0 And negChar<>gamChar(slot) And pChar(0)<>gamChar(slot) Then screen=53
End Function

;---------------------------------------------------------------
;///////////////// LOAD MEETING SETTING ////////////////////////
;---------------------------------------------------------------
Function PrepareMeeting()
 ;ATMOSPHERE
 ;location
 LoadSet()
 ;camera
 cam=CreateCamera()
 CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
 camX#=-90 : camY#=45 : camZ#=-150
 If camFoc=2 Then camX#=20 : camY#=40 : camZ#=25
 If negSetting=2 Then camX#=230 : camY#=20 : camZ#=600 ;locker room offset
 If negSetting=3 Then camX#=-190 : camY#=20 : camZ#=650 ;backstage offset 
 If negSetting=4 Then camX#=-55 : camY#=40 : camZ#=-25 ;hospital offset
 PositionEntity cam,camX#,camY#,camZ#
 camType=1 : camOverride=0 : camTempTim=0
 ;assistants
 camPivot=CreatePivot()
 dummy=CreatePivot()
 ;lighting
 AmbientLight 200,200,200
 light=CreateLight(1) 
 LightColor light,220,200,180
 PositionEntity light,-20,70,-20
 ;power cut!
 If negTopic=66 Or gamVariable(slot)=3
  AmbientLight 30,30,30
  LightColor light,100,90,80
 EndIf
 ;CHARACTERS
 ;initiate cast
 For count=1 To optPlayLim
  pChar(count)=0
 Next
 no_plays=2
 ;positioning
 If negSetting=<1 ;boardroom (0=booker subordinate)
  pChar(1)=negChar : pChar(2)=gamChar(slot)
  If negSetting=0 Then pChar(1)=gamChar(slot) : pChar(2)=negChar
  pX#(1)=-33 : pY#(1)=4 : pZ#(1)=-85 : pA#(1)=0 : pAnim(1)=1
  pX#(2)=-34 : pY#(2)=4 : pZ#(2)=-3 : pA#(2)=180 : pAnim(2)=1
  pX#(3)=-50 : pY#(3)=2 : pZ#(3)=-100 : pA#(3)=340 : pAnim(3)=10
  ;pX#(3)=-50 : pY#(3)=2 : pZ#(3)=15 : pA#(3)=20 : pAnim(3)=10
  If charFed(negChar)=9 And negChar<>fedBooker(charFed(negChar)) Then pAnim(1)=2
 EndIf
 If negSetting=2 Or negSetting=3 ;locker room
  pChar(1)=gamChar(slot) : pChar(2)=negChar
  If negSetting=3 Then pX#(1)=-150 Else pX#(1)=170
  pY#(1)=2 : pZ#(1)=749 : pA#(1)=215 : pAnim(1)=10
  pX#(2)=pX#(1)+20 : pY#(2)=2 : pZ#(2)=736 : pA#(2)=80 : pAnim(2)=11
 EndIf
 If negSetting=4 ;hospital
  pChar(1)=negChar : pChar(2)=fedBooker(9)
  pX#(1)=31 : pY#(1)=18 : pZ#(1)=116 : pA#(1)=180 : pAnim(1)=0
  pX#(2)=10 : pY#(2)=2 : pZ#(2)=130 : pA#(2)=240 : pAnim(2)=10
 EndIf
 ;add 2nd boss in negotiations
 If screen=52 And negSetting=1 And charFed(negChar)<>gamFed(slot) And negChar<>fedBooker(charFed(negChar))
  no_plays=no_plays+1
  pChar(no_plays)=fedBooker(charFed(negChar))
 EndIf
 ;adjust cast for sale
 If screen=57
  no_plays=no_plays+1
  pChar(1)=gamChar(slot)
  pChar(2)=fedBooker(fed)
  pChar(3)=negChar
 EndIf
 ;back-up costume for change
 If screen=53 And negTopic=31
  charBody(0,1)=charBody(negChar,1)
  charLeftArm(0,1)=charLeftArm(negChar,1)
  charRightArm(0,1)=charRightArm(negChar,1)
  charLegs(0,1)=charLegs(negChar,1)
  Repeat
   idol=Rnd(1,no_chars)
  Until GetRace(idol)=GetRace(negChar) And idol<>negChar And DesignatedRef(idol)=0
  charBody(negChar,1)=charBody(idol,1)
  charLeftArm(negChar,1)=charLeftArm(idol,1)
  charRightArm(negChar,1)=charRightArm(idol,1)
  charLegs(negChar,1)=charLegs(idol,1)
 EndIf
 ;load models
 For cyc=1 To no_plays
  LoadMeeter(cyc,pChar(cyc))
 Next
 ;point light
 PointEntity light,p(1)
End Function

;---------------------------------------------------------------
;////////////////// LOAD MEETING SCENE /////////////////////////
;---------------------------------------------------------------
Function LoadSet()
 ;boardroom
 If negSetting=1 
  world=LoadAnimMesh("World/Boardroom/Boardroom.3ds")
  tPicture=LoadTexture("Graphics/Promotions/Fed0"+fed+".bmp")
  If tPicture>0 Then EntityTexture FindChild(world,"Picture02"),tPicture,0,1
 EndIf
 ;locker room
 If negSetting=2 Or negSetting=3
  PrepareArena()
  If arenaType=1 Then world=LoadAnimMesh("World/Arena/Arena.3ds")
  If arenaType=2 Then world=LoadAnimMesh("World/Arena/Hall.3ds")
  DecorateArena()
  tPicture=LoadTexture("Graphics/Promotions/Fed0"+fed+".bmp")
  If tPicture>0 Then EntityTexture FindChild(world,"Screen02"),tPicture,0,1
  If screen=54
   HideEntity FindChild(world,"Screen02")
   HideEntity FindChild(world,"Monitor")
   HideEntity FindChild(world,"Cable") 
  EndIf
 EndIf
 ;hospital
 If negSetting=4 
  world=LoadAnimMesh("World/Hospital/Hospital.3ds")
 EndIf
End Function

;---------------------------------------------------------------
;//////////////// LOAD MEETING CHARACTER ///////////////////////
;---------------------------------------------------------------
Function LoadMeeter(cyc,char)
 ;establish costume
 coz=2 
 If screen=53 And char=negChar 
  If negTopic=31 Or negTopic=36 Then coz=1
 EndIf
 ;model
 p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(char,coz))+".3ds")
 pSeq(cyc,600)=LoadAnimSeq(p(cyc),"Models/Sequences/Gestures.3ds")
 pSeq(cyc,601)=LoadAnimSeq(p(cyc),"Models/Sequences/Movement.3ds")
 ;seated gestures
 If pAnim(cyc)=0 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1520,1550,pSeq(cyc,600)) ;lying down
 If pAnim(cyc)=1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),110,140,pSeq(cyc,600)) ;sitting
 If pAnim(cyc)=2 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),340,370,pSeq(cyc,600)) ;dead slouch!
 ;standing gestures
 If pAnim(cyc)=>10
  randy=Rnd(0,3) 
  If pAnim(cyc)=11 Then randy=Rnd(-1,6) 
  If charInjured(char)>0 Or charHealth(char)=<optTired Then randy=99
  If randy=<0 Then LoadStanceSequence(cyc,1)
  If randy=1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,600)) ;standing (still)
  If randy=2 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1860,1890,pSeq(cyc,600)) ;standing (hands on hips)
  If randy=3 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1820,1850,pSeq(cyc,600)) ;standing (arms folded)
  If randy=4 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1900,1930,pSeq(cyc,600)) ;standing (clasped hands)
  If randy=5 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1780,1810,pSeq(cyc,600)) ;standing (exasperated)
  If randy=6 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1710,1770,pSeq(cyc,600)) ;standing (explaining)
  If randy=99 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),3110,3140,pSeq(cyc,601)) ;injured stance
 EndIf
 ;appearance
 If pAnim(cyc)=>10 Then scaler#=charHeight(char)*0.0025 Else scaler#=0.03
 ScaleEntity p(cyc),0.35+scaler#,0.35+scaler#,0.35+scaler#
 ApplyCostume(cyc,char,coz)
 pEyes(cyc)=charEyes(char) : pOldEyes(cyc)=-1
 pHidden(cyc)=0
 ;hide weapons
 For v=1 To weapList
  HideEntity FindChild(p(cyc),weapFile$(v))
 Next
 ;initiation
 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity p(cyc),0,pA#(cyc),0
 speeder#=Rnd(0.1,0.3)
 If pAnim(cyc)=2 Then speeder#=0.01 
 If pAnim(cyc)=>10 Then speeder#=Rnd(0.05,0.2)
 Animate p(cyc),1,speeder#,pSeq(cyc,1),0
 ;shadow
 pShadow(cyc)=LoadSprite("World/Sprites/Shadow.bmp",12)
 ScaleSprite pShadow(cyc),10,10
 RotateEntity pShadow(cyc),90,0,0
 SpriteViewMode pShadow(cyc),2
 EntityAlpha pShadow(cyc),0.1
 PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+0.4,pZ#(cyc)
End Function

;----------------------------------------------------------------------------
;//////////////////////// 53. MEETING PROCESS ///////////////////////////////
;----------------------------------------------------------------------------
Function Meeting()
;loader
Loader("Please Wait","Meeting "+charName$(negChar))
ChannelVolume chTheme,0.5
;load setting (0=player subordinate, 1=player hostimg, 2+=casual
negSetting=Rnd(1,3)
If negTopic=16 Or negTopic=17 Or negTopic=18 Or negTopic=23 Or negTopic=29 Or negTopic=30 Or negTopic=31 Or negTopic=38 Or negTopic=39 Or negTopic=48 
 negSetting=Rnd(2,3) ;force lockers
EndIf
If negTopic=>60 And negTopic<>64 And negTopic<>73 Then negSetting=1 ;force office
If negSetting=1 Then camFoc=1 Else camFoc=2
If negSetting=0 Then fed=charFed(negChar) Else fed=gamFed(slot)
PrepareMeeting()
;target name
If negTopic=35 Then charName$(0)=GetNewName$()
;get character for team
If negTopic=46
 Repeat
  pChar(0)=fedRoster(fed,Rnd(1,fedSize(fed)))
 Until pChar(0)<>negChar And pChar(0)<>gamChar(slot) And charHeel(pChar(0))=charHeel(negChar) And pChar(0)<>charFriend(negChar) And pChar(0)<>charEnemy(negChar) And pChar(0)<>charRealEnemy(negChar) And TitleHolder(pChar(0),0)=0
EndIf
;get character for feud
If negTopic=47
 Repeat
  pChar(0)=fedRoster(fed,Rnd(1,fedSize(fed)))
 Until pChar(0)<>negChar And pChar(0)<>gamChar(slot) And charHeel(pChar(0))<>charHeel(negChar) And pChar(0)<>charFriend(negChar) And pChar(0)<>charEnemy(negChar) And TitleHolder(pChar(0),3)=0
EndIf
;get character for media
If negTopic=>68 And negTopic=<70
 Repeat
  pChar(0)=fedRoster(fed,Rnd(1,fedSize(fed)))
 Until pChar(0)<>gamChar(slot) And charVacant(pChar(0))=0
EndIf
;get target production
If negTopic=24 Or negTopic=90
 Repeat
  negSubTopic=Rnd(2,15)
 Until gamProd(slot,negSubTopic)=0 And gamBuild(slot)<>negSubTopic
EndIf
;get target character (to buy)
If negTopic=86
 Repeat
  gamTarget(slot)=Rnd(1,no_chars)
 Until charFed(gamTarget(slot))=<8 And charFed(gamTarget(slot))<>gamFed(slot) And gamTarget(slot)<>fedBooker(charFed(gamTarget(slot)))
EndIf
;get target character (to remove)
If negTopic=87
 Repeat
  gamTarget(slot)=fedRoster(fed,Rnd(1,fedSize(fed)))
 Until gamTarget(slot)<>gamChar(slot)
EndIf
;get target character (to crown)
If negTopic=88 Or negTopic=91 Or negTopic=92
 Repeat
  gamTarget(slot)=fedRoster(fed,Rnd(1,fedSize(fed)))
 Until gamTarget(slot)<>gamChar(slot) And TitleHolder(gamTarget(slot),0)=0
EndIf
;calculate policy costs
prodCost(2)=fedSize(fed)*100
prodCost(3)=fedSize(fed)*100
prodCost(4)=fedSize(fed)*100
;get pay-off's
negPayOff=0
If negTopic=25 Or negTopic=26 Then negPayOff=5000 ;drug costs
If negTopic=40 ;friend salary
 negPayOff=charWorth(charRealFriend(negChar))/2 
 If negPayOff<100 Then negPayOff=100
EndIf
If negTopic=43 Then negPayOff=charWorth(negChar)*5 ;hold up demand
If negTopic=68 Then negPayOff=charWorth(pChar(0))*8 ;film fee
If negTopic=69 Then negPayOff=charWorth(pChar(0))*4 ;TV fee
If negTopic=70 Then negPayOff=charWorth(pChar(0))*2 ;interview fee
If negTopic=71 Or negTopic=72 ;DVD/game cost
 negPayOff=fedBank(fed)/10 
 If negPayOff<1000 Then negPayOff=1000
 If negPayOff>100000 Then negPayOff=100000
EndIf
If negTopic=73 Then negPayOff=(MatchContent()-2)*5000
If negTopic=65 Or negTopic=100 ;fine/reward
 negPayOff=fedBank(fed)/10 
 If negPayOff<10000 Then negPayOff=10000
 If negPayOff>100000 Then negPayOff=100000
EndIf
If negPayOff>0 Then negPayOff=RoundOff(negPayOff,1000) 
;reset situation
negChances=Rnd(0,5)
negTim=0 : negVerdict=0
negStage=0 : negSubStage=0
;frame ratings
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
go=0 : gotim=0 : keytim=0
While go=0

	Cls
	Repeat
	 elapsed=MilliSecs()-time
	Until elapsed
    ticks=elapsed/period
    tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL 
    gotim=gotim+1 : negTim=negTim+1 
    ;speed-up's
	If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	 If negStage<>1 And keytim=0 Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	EndIf 
	;leave
	If negStage=2 And negTim>350 Then go=1
	
	;CHOICE CONFIRMATION
	If keytim=0 And negStage=1
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc>2 Then foc=2
	 If foc<1 Then foc=1 
	 ;proceed 
     If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  PlaySound sMenuGo : negStage=2
	  negTim=0 : keytim=10
	  If foc=1 Then negVerdict=1
	  If foc=2 Or KeyDown(1) Then negVerdict=-1
	  ;sales detour
	  ;If negVerdict=-1 And negTopic=99
	   ;randy=Rnd(3,5)
	   ;negPayOff=negPayOff+(negPayOff/randy)
	   ;negChances=negChances-1
	   ;If negChances>0 Then negTim=325 : negStage=0 : negSubStage=1 : negVerdict=0
	  ;EndIf
	 EndIf
	EndIf
	
	;SPEAKING
	For cyc=1 To no_plays
	 FacialExpressions(cyc)
	Next
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),rX#(400),rY#(65)
 ;reset expressions
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;determine font
 SetFont font(3)
 If GraphicsWidth()=>1024 Then SetFont font(4)
 ;get visiting position
 If negSetting=1 Then visitor=1 Else visitor=2
 ;------------------------ INFORMAL TOPICS (1-40) ----------------------------
 ;1. WRESTLER SUGGESTS HEEL TURN
 If negTopic=1
  optionA$="Yes, turn Heel!" : optionB$="No, remain Face..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you, but",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("i'd like to discuss my character's direction...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("How would you feel about me becoming a bad guy?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I figure i'd be much more effective in that role!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,1)
   If charged=0 
    charHeel(negChar)=1 : charEyes(negChar)=1
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Alright! It'll be much more fun to play a villain!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It should give the fans something to talk about too...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("Hey, i can't play the same old character forever!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I'm getting bored of it, and soon the fans will too...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;2. WRESTLER SUGGESTS FACE TURN
 If negTopic=2
  optionA$="Yes, turn Face!" : optionB$="No, remain Heel..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you, but",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("i'd like to discuss my character's direction...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("Don't you think it's time that i became a good guy?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I figure i'd be much more effective in that role!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    charHeel(negChar)=0 : charEyes(negChar)=3
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Excellent! This could be just the break i need, and",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("i'm sure the fans will be glad to get behind me...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("Hey, i can't play the same old character forever!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I'm getting bored of it, and soon the fans will too...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;3-11. WORLD TITLE REQUESTS
 If negTopic=>3 And negTopic=<11
  g=GetGender(fedChampWorld(fed))
  optionA$="Yes, push the angle!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i'd like to make some suggestions...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   If negTopic=3 Then Outline("I don't think that "+charName$(fedChampWorld(fed))+" is popular enough",rX#(400),rY#(520),50,50,50,250,250,250)
   If negTopic=4 Then Outline("I don't think that "+charName$(fedChampWorld(fed))+" is strong enough",rX#(400),rY#(520),50,50,50,250,250,250)
   If negTopic=5 Then Outline("I don't think that "+charName$(fedChampWorld(fed))+" is talented enough",rX#(400),rY#(520),50,50,50,250,250,250)
   If negTopic=6 Then Outline("I don't think that "+charName$(fedChampWorld(fed))+" is agile enough",rX#(400),rY#(520),50,50,50,250,250,250)
   If negTopic=7 Then Outline("I don't think that "+charName$(fedChampWorld(fed))+" is fit enough",rX#(400),rY#(520),50,50,50,250,250,250)
   If negTopic=8 Then Outline("I don't think that "+charName$(fedChampWorld(fed))+" is tough enough",rX#(400),rY#(520),50,50,50,250,250,250)
   If negTopic=9 Then Outline("I think that "+charName$(fedChampWorld(fed))+" is too unreliable",rX#(400),rY#(520),50,50,50,250,250,250)
   If negTopic=10 Then Outline("I don't think that "+charName$(fedChampWorld(fed))+" is old enough",rX#(400),rY#(520),50,50,50,250,250,250)
   If negTopic=11 Then Outline("I think that "+charName$(fedChampWorld(fed))+" is too old",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("to be the World Champion! Can't i get a shot?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("Even if i don't get a run with the title, we could",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("hide "+Lower$(His$(g))+" weaknesses by placing me in the picture?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeEnemies(negChar,fedChampWorld(fed),1)
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Fantastic! Let's take it into the ring as soon as",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("possible! We've got some great matches ahead...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 
    BecomeRealEnemies(negChar,fedChampWorld(fed),0)
    AdjustAttitude(negChar,0,1) : charged=1
   EndIf
   Outline("NO?! Well, good luck with the current champion!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(He$(g)+"'s doing more harm to the show than good...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;12. INTER TITLE REQUEST
 If negTopic=12
  g=GetGender(fedChampInter(fed))
  optionA$="Yes, push the angle!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i'd like to make some suggestions...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("I think that "+charName$(fedChampInter(fed))+" makes a pathetic",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Inter Champion! Everybody knows i would be better...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("Book me in an angle for the title, and i promise",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("i'll bring the division to life! What do you say?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeEnemies(negChar,fedChampInter(fed),1)
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Excellent! Let's take it into the ring as soon as",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("possible! We've got some great matches ahead...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 
    BecomeRealEnemies(negChar,fedChampInter(fed),0)
    AdjustAttitude(negChar,0,1) : charged=1
   EndIf
   Outline("NO?! Well, good luck with the current champion!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(He$(g)+"'s making the Inter title a laughing stock...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;13. TAG TITLE REQUEST
 If negTopic=13
  optionA$="Yes, push the angle!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i'd like to make some suggestions...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline(charName$(fedChampTag(fed,1))+"'s team aren't worthy to hold the",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Tag Championships! We need some new blood...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("Me and "+charName$(charFriend(negChar))+" have been working well",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("together. Can't we get a shot at the titles?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeEnemies(negChar,fedChampTag(fed,1),1)
    BecomeEnemies(charFriend(negChar),fedChampTag(fed,2),1)
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Cool! I can't wait to tell "+charName$(charFriend(negChar))+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("We're gonna make Tag Team wrestling great again...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 
    BecomeRealEnemies(negChar,fedChampInter(fed),0)
    AdjustAttitude(negChar,0,1) : charged=1
   EndIf
   Outline("NO?! Well, good luck with the current champions!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("They're giving the Tag Team division a bad name...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;14. TEAM WITH STORY FRIEND
 If negTopic=14
  g=GetGender(charFriend(negChar))
  optionA$="Yes, form a team!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i'd like to make some suggestions...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("I like being associated with "+charName$(charFriend(negChar))+",",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("and i think that we should form a proper team!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("If we present a united front, it might bring out",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the best in both of us! What do you think?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeTeam(negChar,charFriend(negChar))
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Great! I'm sure "+charName$(charFriend(negChar))+" will pleased too!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Standing side-by-side, we'll be twice as powerful...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("What's the point in being friends if we hardly",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("ever work together?! The fans will be confused...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;15. TEAM WITH REAL FRIEND
 If negTopic=15
  g=GetGender(charRealFriend(negChar))
  optionA$="Yes, form a team!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i'd like to make some suggestions...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("Everybody knows i'm good friends with "+charName$(charRealFriend(negChar)),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("behind the scenes, so why don't we take it on screen?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("Most teams have to force chemistry, but with us",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("it's already there! Why don't we give it a try?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeTeam(negChar,charRealFriend(negChar))
    AdjustAttitude(negChar,100,0) : charged=1
   EndIf
   Outline("Great! Working together will bring out the best",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("in both of us, and the fans should enjoy it too...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("Why would you ignore a ready-made friendship?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans are dying to see us work together...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;16. FORM TEAM FROM INTERFERENCE
 If negTopic=16
  g=GetGender(pChar(0))
  optionA$="Yes, become friends!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,3)
   Outline("Hey, "+charName$(gamChar(slot))+", that interference from",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(charName$(pChar(0))+" was pretty cool, huh?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("Since "+Lower$(He$(g))+" helped my career, i figure the two of",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("us should be friends now! What do you think?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeFriends(negChar,pChar(0),1)
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Cool! I'll talk to "+charName$(pChar(0))+" about the idea.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans will go crazy for our little alliance!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("Come on! We're supposed to waste that opportunity?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans will be disappointed to see it go nowhere...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;17. START FEUD FROM INTERFERENCE
 If negTopic=17
  g=GetGender(pChar(0))
  optionA$="Yes, become enemies!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,3)
   Outline("Hey, "+charName$(gamChar(slot))+", that interference from",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(charName$(pChar(0))+" was pretty cool, huh?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,2)
   Outline("Since "+Lower$(He$(g))+" messed with my career, i figure i should",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("hold it against "+Him$(g)+"! Why don't we start a feud?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeEnemies(negChar,pChar(0),1)
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Cool! I'll talk to "+charName$(pChar(0))+" about the idea.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("There should be a lot of heat on our next match!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,-1) : charged=1
   Outline("Come on! We're supposed to waste all of that heat?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans will be disappointed to see it go nowhere...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;18. START FEUD WITH REFEREE
 If negTopic=18
  g=GetGender(pChar(0))
  optionA$="Yes, become enemies!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,3)
   Outline("Hey, "+charName$(gamChar(slot))+", it was quite interesting",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("too see "+charName$(pChar(0))+" as a referee, right?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,2)
   Outline("Well, since i lost, i figure i should blame "+Him$(g)+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("We could start a whole angle based on what happened?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeEnemies(negChar,pChar(0),1)
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Cool! I'll talk to "+charName$(pChar(0))+" about the idea.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans will be dying to see what happens next!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,-1) : charged=1
   Outline("Hey, there's more to wrestling than throwing punches!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Sometimes the referees can be just as powerful...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;19. TAKE STORY FRIEND AS MANAGER
 If negTopic=19
  g=GetGender(charFriend(negChar))
  optionA$="Yes, take a manager!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i'd like to make some suggestions...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("I wouldn't mind having a manager at ringside, so",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("that they could bring more life to my matches!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("I'm already associated with "+charName$(charFriend(negChar))+",",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("so why don't we just make "+Him$(g)+" my official manager?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeFriends(negChar,charFriend(negChar),1)
    charManager(negChar)=charFriend(negChar)
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Great! With "+charName$(charFriend(negChar))+" by my side, i can't lose!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It should make the fans pay more attention too...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("What's the point in having "+charName$(charFriend(negChar))+" as a",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("friend if "+Lower$(He$(g))+" can't have an impact on my matches?!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;20. TAKE REAL FRIEND AS MANAGER
 If negTopic=20
  g=GetGender(charRealFriend(negChar))
  optionA$="Yes, take a manager!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i'd like to make some suggestions...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("I wouldn't mind having a manager at ringside, so",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("that they could bring more life to my matches!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("Everyone knows i'm friends with "+charName$(charRealFriend(negChar))+",",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("so why don't we just make "+Him$(g)+" my official manager?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeFriends(negChar,charRealFriend(negChar),1)
    charManager(negChar)=charRealFriend(negChar)
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Great! It'll be good to have "+charName$(charRealFriend(negChar)),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("involved in my career! The fans should enjoy it too...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("Why would you ignore a ready-made friendship?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans are dying to see us work together...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;21. TONE DOWN RELATIONSHIP
 If negTopic=21
  optionA$="Yes, remove manager!" : optionB$="No, stay together..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i'd like to make some suggestions...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("Why must i have "+charName$(charManager(negChar))+" by my side?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("In this business, a manager makes you look weak!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("We can still be friends without being joined at the",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("hip, so do you mind if i go it alone for a while?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3) : g=GetGender(charFriend(negChar)) 
   If charged=0 
    If charManager(charFriend(negChar))=negChar Then charManager(charFriend(negChar))=0
    charManager(negChar)=0
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Thanks! I'm sure "+charName$(charFriend(negChar))+" doesn't want to",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("follow me around for the rest of "+Lower$(His$(g))+" life anyway...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,-1) : charged=1
   Outline("So i'm doomed to be half a man for the rest of my",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("career?! That won't do either of us any good...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;22. BREAK UP WITH FRIEND
 If negTopic=22
  g=GetGender(charFriend(negChar))
  optionA$="Yes, turn on friend!" : optionB$="No, stay together..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i'd like to make some suggestions...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("I'm tired of being linked with "+charName$(charFriend(negChar))+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Friendships have no place in a business like this...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("The breaking up is all that matters, so why don't",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("we get it over with by starting a dramatic feud?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeEnemies(negChar,charFriend(negChar),1)
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Great! A heated fall-out will liven up both of",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("our careers, and the fans should enjoy it too...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 
    BecomeRealEnemies(negChar,charFriend(negChar),1)
    AdjustAttitude(negChar,0,0) : charged=1
   EndIf
   Outline("Fine! If you won't let us fight on screen, we'll",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("just have to settle our differences backstage!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;23. BLAME TEAM-MATE FOR LOSS
 If negTopic=23
  g=GetGender(pChar(0))
  optionA$="Yes, start feud!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Hey, "+charName$(gamChar(slot))+", it was embarrassing",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("to be on the losing team on that match!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,2)
   Outline("But if you think about it, i didn't really lose!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It was "+charName$(pChar(0))+" that took the fall...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("I figure i should turn on "+Him$(g)+" for costing us",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the match? Then i could wash my hands of it...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeEnemies(negChar,charFriend(negChar),1)
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Excellent! The fans will go wild when they",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("see a team torn apart in front of their eyes!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 
    BecomeRealEnemies(negChar,pChar(0),1)
    AdjustAttitude(negChar,0,0) : charged=1
   EndIf
   Outline("Damn, that was the perfect opportunity to leave!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Thanks to you, i'm stuck on a sinking ship...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;24. WRESTLER SUGGESTS PRODUCTION
 If negTopic=24
  optionA$="Yes, produce it!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i'd like to make some suggestions...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("I can't believe that "+fedName$(fed),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("hasn't developed '"+prodName$(negSubTopic)+"' yet!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("It would only cost an extra $"+GetFigure$(prodCost(negSubTopic))+" per week,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("so why don't we get the production team onto it?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    PlaySound sProduce
    gamBuild(slot)=negSubTopic : gamVariable(slot)=1
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("I'm glad you agree! Nowadays, you need good",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("production values just to stay in the race...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("You DON'T want to bring this place up-to-date?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("At this rate, we'll never be taken seriously...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;25. WRESTLER REQUESTS STEROIDS
 If negTopic=25
  optionA$="Yes, prescribe drugs!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Hey, "+charName$(gamChar(slot))+", i'm tired of busting",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("my ass in the gym and not getting anywhere!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,2)
   Outline("Nobody does that anymore now that we have drugs!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Can't you prescribe me some steroids instead?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("It would only cost the company $"+GetFigure$(negPayOff)+", but",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the benefits to my performance would be priceless!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,1)
   If charged=0 
    PlaySound sCash : fedBank(fed)=fedBank(fed)-negPayOff
    charStr(negChar)=charStr(negChar)+PursueValue(charStr(negChar),100,0)
    charSkl(negChar)=charSkl(negChar)+PursueValue(charSkl(negChar),100,0)
    charAgl(negChar)=charAgl(negChar)+PursueValue(charAgl(negChar),100,0)
    charStam(negChar)=charStam(negChar)+PursueValue(charStam(negChar),100,0)
    charTough(negChar)=charTough(negChar)+PursueValue(charTough(negChar),100,0)
    charVariable(negChar)=1 : gamVariable(slot)=2
    charTrainCourse(negChar)=0
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Alright! I can feel the benefits already! Now",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("i'll be a real 'heavyweight' in this business...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,-1) : charged=1
   Outline("That's not fair! It's not my fault that i wasn't",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("born perfect! All i needed was a little boost...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;26. WRESTLER REQUESTS PAINKILLERS
 If negTopic=26
  optionA$="Yes, prescribe drugs!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Hey, "+charName$(gamChar(slot))+", your insane schedule",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("has left my health in a terrible state!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,2)
   Outline("I feel sick, and i'm aching 24 hours a day!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Can't you prescribe some pain-killers for me?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("It would cost the company $"+GetFigure$(negPayOff)+", but at",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("least i'd have the energy to continue wrestling!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,1)
   If charged=0 
    PlaySound sCash : fedBank(fed)=fedBank(fed)-negPayOff
    charHealth(negChar)=100 : charInjured(negChar)=0
    charVariable(negChar)=2 : gamVariable(slot)=2
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Alright! I can feel the benefits already!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Send me out there and i'll wrestle all night...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,-1) : charged=1
   Outline("Come on! I can barely walk - let alone wrestle!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I needed those drugs to get through the day...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;27. WRESTLER REQUESTS DAY-OFF
 If negTopic=27
  optionA$="Yes, take a break!" : optionB$="No, get to work..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i need to talk about my work schedule...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("I'm struggling to keep up with the pace! Do",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("you mind if i take the night off to recuperate?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 Then charVacant(negChar)=1 : AdjustAttitude(negChar,100,0) : charged=1
   Outline("Thanks a lot! Once i've had a chance to rest,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("i'll be back in the ring and better than ever...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then charVariable(negChar)=3 : AdjustAttitude(negChar,0,0) : charged=1
   Outline("Come on! The human body can't take this every",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("single night! Even the best of us need a rest...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;28. WRESTLER REQUESTS FORTNIGHT OFF
 If negTopic=28
  optionA$="Yes, take a break!" : optionB$="No, get to work..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i need to talk about my work schedule...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("Do you mind if i take a couple of weeks off",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("to address some personal problems at home?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("I know it's a lot to ask, but my work will",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("start to suffer if i don't sort things out!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 Then charVacant(negChar)=2 : AdjustAttitude(negChar,100,0) : charged=1
   Outline("Thanks a lot! I promise you won't regret this.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("When i return, i'll be of much more use to you...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then charVariable(negChar)=3 : AdjustAttitude(negChar,0,0) : charged=1
   Outline("Hey, the world doesn't revolve around wrestling!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I've got more important things to worry about...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;29. FOREIGN INTRUDER SUGGEST INTER-PROMOTIONAL
 If negTopic=29
  optionA$="Yes, accept challenge!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hey, "+charName$(gamChar(slot))+", i'm sure you're wondering how",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("a "+fedName$(charFed(negChar))+" wrestler got onto your show?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("Well, that was NOTHING! I came here to challenge",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(fedName$(fed)+" to an inter-promotional contest!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,1)
   Outline("If you've got any dignity left, you'll step into",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the ring with us next month for a REAL showdown?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,1)
   If charged=0 
    PlaySound sCrowd(6) : charged=1
    gamSchedule(slot,GetDate()+4)=5
    gamInterProm(slot,GetDate()+4)=charFed(negChar)
    BecomeRealEnemies(gamChar(slot),negChar,1)
   EndIf
   Outline("Then it's settled! In just a few short weeks,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(fedName$(charFed(negChar))+" will destroy "+fedName$(fed)+"!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then BecomeRealEnemies(gamChar(slot),negChar,1) : charged=1
   Outline("Haha! I knew you cowards wouldn't put up a fight!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You wouldn't have offered much entertainment anyway...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;30. START FEUD FROM CLOSE MATCH
 If negTopic=30
  g=GetGender(pChar(0))
  optionA$="Yes, become enemies!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,3)
   Outline("Hey, "+charName$(gamChar(slot))+", that match with",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(charName$(pChar(0))+" was pretty close, huh?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,2)
   Outline("So close, in fact, that we can't possibly leave it",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("there! The fans will be expecting a rematch...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("What do you think? If we start a feud based on",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("that match, we can build up to an even hotter one!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeEnemies(negChar,pChar(0),1)
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Cool! I'll talk to "+charName$(pChar(0))+" about the idea.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("There should be a lot of heat on our next match!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,-1) : charged=1
   Outline("Come on! We're supposed to waste all of that heat?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans will be disappointed to see it go nowhere...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;31. CHANGE COSTUME
 If negTopic=31
  optionA$="Yes, change costume!" : optionB$="No, take it off..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you, but",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("i'd like to discuss my character's direction...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("What do you think of this costume that i put",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("together? Can i start wearing it in my matches?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 Then charVariable(negChar)=5 : AdjustAttitude(negChar,100,1) : charged=1
   Outline("I knew you'd like it! I can't wait to get",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("out there and see what the fans think...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 
    charBody(negChar,1)=charBody(0,1)
    charLeftArm(negChar,1)=charLeftArm(0,1)
    charRightArm(negChar,1)=charRightArm(0,1)
    charLegs(negChar,1)=charLegs(0,1)
    AdjustAttitude(negChar,0,1) : charged=1
   EndIf
   Outline("Hey, it's better than the crap YOU make us wear!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans are dying to see some new fashions...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;32. CHANGE ENTRANCE
 If negTopic=32
  optionA$="Yes, change entrance!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you, but",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("i'd like to discuss my character's direction...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("I've got a great idea for an entrance gimmick!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Do you mind if i change my lighting and music?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    charTheme(negChar)=Rnd(1,no_themes)
    charThemePitch(negChar)=DefaultPitch(charTheme(negChar))
    charLight(negChar)=Rnd(5,no_lights)
    charVariable(negChar)=6
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Great! I promise that you'll like my changes!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans should get a kick out of it too...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("Hey, it's better that the crap YOU make us wear!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans are dying to see some new fashions...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;33. CHANGE FIGHTING STYLE
 If negTopic=33
  optionA$="Yes, change style!" : optionB$="No, stay the same..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you, but",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("i'd like to discuss my character's direction...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("I've been working on some great new attacks!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Do you mind if i change my fighting style?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    Repeat 
     idol=Rnd(1,no_chars)
    Until idol<>negChar
    For count=1 To 5
     charAttack(negChar,count)=charAttack(idol,count)
     charCrush(negChar,count)=charCrush(idol,count)
    Next
    For count=1 To 2
     charStance(negChar,count)=charStance(idol,count)
     charTaunt(negChar,count)=charTaunt(idol,count)
    Next
    charVariable(negChar)=7
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Fantastic! You're gonna like my new style!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I can't wait to try it out in the ring...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("Come on! I'm tired of using the same attacks",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("every night, and soon the fans will be too...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;34. CHANGE MOVE SET
 If negTopic=34
  optionA$="Yes, change moves!" : optionB$="No, stay the same..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you, but",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("i'd like to discuss my character's direction...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("I've been working on some great new moves!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Do you mind if i use them in my matches?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    Repeat 
     idol=Rnd(1,no_chars)
    Until idol<>negChar
    For count=1 To 15
     charMove(negChar,count)=charMove(idol,count)
    Next
    For count=1 To 6
     charGroundMove(negChar,count)=charGroundMove(idol,count)
    Next
    charVariable(negChar)=8
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Excellent! You're gonna love my new moves!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I can't wait to try them out in the ring...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("Come on! I'm tired of using the same moves",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("every night, and soon the fans will be too...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf 
 ;35. CHANGE NAME
 If negTopic=35
  optionA$="Yes, change name!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you, but",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("i'd like to discuss my character's direction...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("I've always wanted to wrestle under the name of",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("'"+charName$(0)+"'! Doesn't that sound great?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    charName$(negChar)=charName$(0) : charVariable(negChar)=9
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("I'm glad you agree! I'm sure the fans will too!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I can't wait to wrestle under my new identity...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("What's wrong with the name, '"+charName$(0)+"'?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You're jealous that you didn't think of it first...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;36. SYNCHRONIZE COSTUMES
 If negTopic=36
  g=GetGender(charFriend(negChar))
  optionA$="Yes, copy costumes!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i'd like to make some suggestions...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("Since "+charName$(charFriend(negChar))+" and i are a duo, why",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("don't we start wearing the same costume?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("We'd look even more united if we dressed the same!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Shall i give "+Him$(g)+" some of my old gear to wear?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    charBody(charFriend(negChar),1)=charBody(negChar,1)
    charLeftArm(charFriend(negChar),1)=charLeftArm(negChar,1)
    charRightArm(charFriend(negChar),1)=charRightArm(negChar,1)
    charLegs(charFriend(negChar),1)=charLegs(negChar,1)
    charVariable(charFriend(negChar))=5
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Excellent! "+He$(g)+"'s always commenting on how cool",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("i look, and now "+Lower$(He$(g))+"'ll look just as good...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,-1) : charged=1
   Outline("Well, i'm certainly not copying "+Upper$(His$(g))+" outfit!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Everybody knows i'm the fashion icon around here...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;37. FOREIGN INVASION!
 If negTopic=37
  optionA$="Yes, fight them off!" : optionB$="No, stay away..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Hey, "+charName$(gamChar(slot))+", have you heard that",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(fedName$(gamInterProm(slot,GetDate()))+" invaded the building?!",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>125 Then ChannelPitch chTheme,40000
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("They forced their way into the arena, and now",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("they're tearing through the locker rooms!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("Come on, we've got to stop them before they",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("ruin tonight's show! Are you going to help?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,1)
   If charged=0 
    PlaySound sCrowd(6) : BecomeRealFriends(gamChar(slot),negChar,0)
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Thank God! Let's get out there are show those",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("assholes what "+fedName$(fed)+" is made of!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0
    PlaySound sCrowd(3) : gamSchedule(slot,GetDate())=0
    AdjustAttitude(negChar,30,-1) : charged=1
   EndIf
   Outline("NO?! Well, that's tonight's show screwed then!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("They're going to tear this building to the ground...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;38. TURN HEEL OFF VIOLENT MATCH
 If negTopic=38
  optionA$="Yes, turn Heel!" : optionB$="No, remain Face..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hey, "+charName$(gamChar(slot))+", that match was",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("pretty wild by my standards, huh?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("So why don't i use the opportunity to turn Heel?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I figure i should be a bad-ass from now on!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,1)
   If charged=0 
    charHeel(negChar)=1 : charEyes(negChar)=1
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Great! It'll be much more fun to play an outlaw!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans should be thrilled by my actions too...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,-1) : charged=1
   Outline("Come on! Who ever heard of a violent 'good guy'?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans won't know what to make of me...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;39. TURN FACE OFF CLEAN MATCH
 If negTopic=39
  optionA$="Yes, turn Face!" : optionB$="No, remain Heel..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hey, "+charName$(gamChar(slot))+", that match was",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("pretty clean by my standards, huh?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("So why don't i use the opportunity to turn Face?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I figure i should become a respectable athlete!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    charHeel(negChar)=0 : charEyes(negChar)=3
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Alright! It'll be good to hear some cheers for once!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The support of the fans could be just what i need...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("Come on! How many 'bad guys' play by the rules?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans won't know how to feel about me...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;40. HIRE FRIEND
 If negTopic=40
  g=GetGender(charRealFriend(negChar))
  optionA$="Yes, hire "+Him$(g)+"!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hey, "+charName$(gamChar(slot))+", have you ever heard of",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("'"+charName$(charRealFriend(negChar))+"' from "+fedName$(charFed(charRealFriend(negChar)))+"?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("Well, "+Lower$(He$(g))+"'s a good friend of mine - and i'm sure",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(Lower$(He$(g))+"'d like it here at "+fedName$(fed)+"!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("Do you think you could give "+Him$(g)+" a trial run?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(He$(g)+"'d only want to be paid $"+GetFigure$(negPayOff)+" per week...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    PlaySound sCash
    Trade(charRealFriend(negChar),fed)
    charSalary(charRealFriend(negChar))=negPayOff
    charContract(charRealFriend(negChar))=4
    charArrived(charRealFriend(negChar))=1
    BecomeFriends(charRealFriend(negChar),negChar,1)
    AdjustAttitude(negChar,100,0) : charged=1
   EndIf
   Outline("Fantastic! I can't wait to tell "+charName$(charRealFriend(negChar))+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I promise you won't regret giving "+Him$(g)+" a chance...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("Hey, you could do worse than "+charName$(charRealFriend(negChar))+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(He$(g)+" would have electrified "+fedName$(fed)+"...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;41. REMOVE ENEMY
 If negTopic=41
  g=GetGender(charRealEnemy(negChar))
  optionA$="Yes, get rid of "+Him$(g)+"!" : optionB$="No, keep "+Him$(g)+"..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Hey, "+charName$(gamChar(slot))+", i can't stand being in",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the same locker room as "+charName$(charRealEnemy(negChar))+"!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("That asshole is bad for MY career and YOUR show!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Would anybody really miss "+Him$(g)+" if "+Lower$(He$(g))+" was gone?!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("Why don't we conspire to force "+Him$(g)+" out of here?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Just say the word and "+Lower$(His$(g))+" contract will disappear...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,2)
   If charged=0 
    Trade(charRealEnemy(negChar),7)
    GetNewContract(charRealEnemy(negChar))
    charNegotiated(negChar)=1
    BecomeRealEnemies(charRealEnemy(negChar),gamChar(slot),1)
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Good! We've finally seen the back of that loser!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Leave it to me and "+Lower$(He$(g))+"'ll soon be off the roster...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then charVacant(negChar)=1 : AdjustAttitude(negChar,0,0) : charged=1
   Outline("So you're choosing "+charName$(charRealEnemy(negChar))+" over me?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Fine! I'll leave you together while i go home...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;42. SEND ENEMY HOME
 If negTopic=42
  g=GetGender(charRealEnemy(negChar))
  optionA$="Yes, send "+Him$(g)+" home!" : optionB$="No, calm down..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Hey, "+charName$(gamChar(slot))+", i can't stand being in",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the same locker room as "+charName$(charRealEnemy(negChar))+"!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline(fedName$(fed)+" simply isn't big enough",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("for the both of us! One of us will have to go...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("Can't you send "+charName$(charRealEnemy(negChar))+" home for the",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("day? Because if "+Lower$(He$(g))+" doesn't leave, i will!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,2)
   If charged=0 
    charVacant(charRealEnemy(negChar))=1
    AdjustAttitude(charRealEnemy(negChar),30,0)
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Thank God! If "+charName$(charRealEnemy(negChar))+" stayed any longer,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("we'd probably see a REAL wrestling match!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then charVacant(negChar)=1 : AdjustAttitude(negChar,30,0) : charged=1
   Outline("So you're choosing "+charName$(charRealEnemy(negChar))+" over me?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Fine! I'll leave you together while i go home...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;43. HELD UP FOR MONEY
 If negTopic=43
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"!" : optionB$="No, get to work..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Hey, "+charName$(gamChar(slot))+", i'm not sure you appreciate",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("how important i am to "+fedName$(fed)+"!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("This show would crumble if i wasn't around, but",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("that's not reflected in my $"+GetFigure$(charSalary(negChar))+" salary!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,1)
   Outline("Well, the insanity ends tonight! If you don't",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("pay me $"+GetFigure$(negPayOff)+" upfront then i'm outta here...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,2)
   If charged=0 
    PlaySound sCash : fedBank(fed)=fedBank(fed)+negPayOff
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Thanks! I'm glad we understand each other!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Now, don't ever take me for granted again...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 
    charVacant(negChar)=2
    BecomeRealEnemies(negChar,gamChar(slot),1)
    AdjustAttitude(negChar,30,0) : charged=1
   EndIf
   Outline("You don't think that i'm worth $"+GetFigure$(negPayOff)+"?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Fine! Let's see how you get on without me...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;44. MUTUAL TERMINATION
 If negTopic=44
  optionA$="Yes, terminate contract!" : optionB$="No, get to work..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Hey, "+charName$(gamChar(slot))+", i think we need to talk",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("about my career at "+fedName$(fed)+"...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("I'm sure you've noticed that things aren't working",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("out for me here, and that's no good for you either...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("So why don't we cut our losses and terminate",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("my contract? I'm happy to do it if you are...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    PlaySound sPaper
    Trade(negChar,7)
    GetNewContract(negChar)
    charNegotiated(negChar)=1
    AdjustAttitude(negChar,100,0) : charged=1
   EndIf
   Outline("Great! No offence, but i can't wait to leave!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(fedName$(fed)+" simply wasn't for me...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 
    charVariable(negChar)=3 
    BecomeRealEnemies(negChar,gamChar(slot),1)
    AdjustAttitude(negChar,30,0) : charged=1
   EndIf
   Outline("Fine! If you won't release me, i'll just have",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("to raise hell until you BEG me to leave!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;45. WAGE PROTEST
 If negTopic=45
  optionA$="Yes, grant pay rise!" : optionB$="No, do your worst..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Hey, "+charName$(gamChar(slot))+", we're getting fed up with",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the pathetic wages at "+fedName$(fed)+"!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("It's US that step into the ring and put our bodies",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("on the line, but it's YOU that makes all the money?!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,1)
   Outline("Well, the game's up! Give the talent a 10% pay rise,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("or we'll protest and bring this show to its knees...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    PlaySound sCash : charged=1
    For count=1 To fedSize(fed)
     char=fedRoster(fed,count)
     charSalary(char)=charSalary(char)+(charSalary(char)/10)
     AdjustAttitude(char,100,0)
    Next
   EndIf
   Outline("Sorry to get so tough with you, but it is for the",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("best! The locker room will be a happier place now...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 
    BecomeRealEnemies(negChar,gamChar(slot),1)
    For count=1 To fedSize(fed)
     char=fedRoster(fed,count)
     randy=Rnd(0,3)
     If randy=<1 Or char=negChar Then AdjustAttitude(char,30,0)
     If (randy=0 Or char=negChar) And charVacant(char)=0 Then charVacant(char)=Rnd(1,2)
    Next
    charVariable(negChar)=3 : charged=1
   EndIf
   Outline("You've abused YOUR power, so we'll unleash OURS!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("My people are ready to walk out and give you hell...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;46. TEAM WITH RANDOM
 If negTopic=46
  g=GetGender(pChar(0))
  optionA$="Yes, form team!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i've got a suggestion about my career...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("I've always been a big fan of "+charName$(pChar(0))+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Do you think we could work together as a team?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeTeam(negChar,pChar(0))
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Cool! I can't wait to work with "+charName$(pChar(0))+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It should bring out the best in both of us...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("Hey, there's more to wrestling than rivalries!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Sometimes the alliances are just as important...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;47. FEUD WITH RANDOM
 If negTopic=47
  g=GetGender(pChar(0))
  optionA$="Yes, start a feud!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,2)
   Outline("Hi, "+charName$(gamChar(slot))+". Sorry to bother you,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("but i've got a suggestion about my career...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("I could have some great matches with "+charName$(pChar(0))+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Would it be possible to start an angle between us?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeEnemies(negChar,pChar(0),1)
    AdjustAttitude(negChar,100,-1) : charged=1
   EndIf
   Outline("Cool! I can't wait to work against "+charName$(pChar(0))+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It should bring out the best in both of us...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,-1) : charged=1
   Outline("Hey, we could've produced some brilliant matches!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Now neither of us will fulfill our potential...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;48. FRIENDS WITH CASUAL PARTNER
 If negTopic=48
  g=GetGender(pChar(0))
  optionA$="Yes, become friends!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,3)
   Outline("Hey, "+charName$(gamChar(slot))+", i worked pretty well",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("with "+charName$(pChar(0))+", don't you think?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("So why don't we make it a regular thing?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I figure we should be friends from now on!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    BecomeFriends(negChar,pChar(0),1)
    AdjustAttitude(negChar,100,1) : charged=1
   EndIf
   Outline("Great! "+charName$(pChar(0))+" will be pleased to hear that.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("It'll open up more possibilities for both of us...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then AdjustAttitude(negChar,0,1) : charged=1
   Outline("Come on! You can't expect us to leave it there?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("The fans will be dying to see us together again...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;------------------------ INFORMAL TOPICS (60-80) ----------------------------
 ;60. NETWORK SUGGESTS TRIBUTE SHOW
 If negTopic=60
  g=GetGender(fedRoster(9,fedSize(9)))
  optionA$="Yes, pay tribute!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Hello, "+charName$(gamChar(slot))+". I'm sure you heard about",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the tragic death of "+charName$(fedRoster(9,fedSize(9)))+"?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("Well, we at the TV Network would like you to",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("stage a special tribute show in "+Lower$(His$(g))+" honour!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("We'd obviously have to donate the profits to the",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("memorial fund, but what's money at a time like this?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 Then fedRep(fed)=fedRep(fed)+1 : charged=1
   Outline("Good, that's very gracious of you! Now let's make",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("sure that the show does "+charName$(fedRoster(9,fedSize(9)))+" proud...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0   
    PlaySound sCrowd(3) : gamSchedule(slot,GetDate())=1
    fedRep(fed)=fedRep(fed)+PursueValue(fedRep(fed),30,0)
    fedPop(fed)=fedPop(fed)-1 : charged=1
   EndIf
   Outline("You DON'T want to pay your respects to a fellow",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("wrestler?! This is going to look very suspicious...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;61. NETWORK SUGGESTS CHARITY SHOW
 If negTopic=61
  optionA$="Yes, donate to charity!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,3)
   Outline("Hello, "+charName$(gamChar(slot))+". I'd like to talk to you",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("about staging a special charity event soon...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,2)
   Outline("With all the negative publicity surrounding wrestling,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("it's important to give back from time to time!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("How would you feel about hosting a show next month",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("that would donate all proceeds to a charity fund?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    gamSchedule(slot,GetDate()+4)=4
    fedRep(fed)=fedRep(fed)+1 : charged=1
   EndIf
   Outline("Excellent! The whole world will be watching,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("so make sure that it's a spectacular show...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0   
    PlaySound sCrowd(3)
    fedRep(fed)=fedRep(fed)+PursueValue(fedRep(fed),30,0)
    fedPop(fed)=fedPop(fed)-1 : charged=1
   EndIf
   Outline("You can't spare a single week's profits to give",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("back to the community?! This is going to look bad...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;62. NETWORK SUGGESTS PPV TOUR
 If negTopic=62
  optionA$="Yes, go on tour!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,3)
   Outline("Listen, "+charName$(gamChar(slot))+". We've noticed that PPV",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("shows are very popular, and we'd like to see more!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("How would you feel about taking your show on",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the road with some additional PPV dates?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,3)
   Outline("I know the stakes are raised at such high profile",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("events, but i'm sure it would be worth the effort!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 Then gamSchedule(slot,GetDate()+4)=2 : charged=1
   Outline("Fantastic! Just make sure you deliver the goods",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("every time, and this could be hugely profitable...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   Outline("Well, if you haven't got any confidence in your",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("own show it would've been a disaster anyway!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;63. INTER-PROMOTIONAL CHALLENGE
 If negTopic=63
  optionA$="Yes, accept challenge!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Hey, "+charName$(gamChar(slot))+", we at "+fedName$(charFed(negChar)),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("challenge YOU to an inter-promotional contest!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("If you've got the guts, you'll place YOUR best guys",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("against MINE in a series of mind-blowing matches!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,1)
   Outline("One by one, we'll tear your pathetic champions up",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("and show the whole world that we're the best!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,1)
   If charged=0 
    PlaySound sCrowd(6) : charged=1
    gamSchedule(slot,GetDate()+4)=5
    gamInterProm(slot,GetDate()+4)=charFed(negChar)
   EndIf
   Outline("Then it's settled! You can have a few weeks to",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("train up your troops, and then we go to WAR!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   Outline("Haha! I knew you cowards wouldn't put up a fight!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You wouldn't have offered much entertainment anyway...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;64. INTER-PROMOTIONAL AFTERMATH
 If negTopic=64
  optionA$="Yes, accept challenge!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Hey, "+charName$(gamChar(slot))+", we're not done with",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("you yet! The fans are waiting for more...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("We've seen the champions fight their individual",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("battles, but there's time for one final WAR!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,1)
   Outline("Why don't you re-assemble your pathetic team",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("and face us in a 4-on-4 elimination contest?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,1)
   If charged=0 Then PlaySound sCrowd(6) : charged=1
   Outline("Haha! Every match so far means NOTHING compared",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("to this! Get your team ready for the main event...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   Outline("Yeah, you better run away while you can! Nobody",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("can beat "+fedName$(charFed(negChar))+" as a team...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;65. DRUG SCANDAL!
 If negTopic=65
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+" fine!" : optionB$="No, serve suspension..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Hey, "+charName$(gamChar(slot))+", i hear you've turned",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the locker room into a God damn pharmacy?!",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>150 Then ChannelPitch chTheme,40000
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("What were you thinking?! A televised show must",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("not endorse the use of drugs of any kind!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,1)
   Outline("Before this gets blown out of proportion, i",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("have to be seen to be doing something about it...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 And negTim<1300
   Speak(visitor,0,2)
   Outline("I should tear your damn show off the air, but i",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("may be able to let you off with a $"+GetFigure$(negPayOff)+" fine?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,1)
   If charged=0
    PlaySound sCash : fedBank(fed)=fedBank(fed)-negPayOff
    fedRep(fed)=fedRep(fed)+PursueValue(fedRep(fed),30,0)
    fedPop(fed)=fedPop(fed)-1 : charged=1
   EndIf
   Outline("OK, get out your wallet and we'll make this problem",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("go away - but it won't buy our reputation back!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,2)
   If charged=0 
    gamSchedule(slot,GetDate())=0 : gamSchedule(slot,GetDate()+1)=0
    fedRep(fed)=fedRep(fed)+PursueValue(fedRep(fed),30,0)
    fedPop(fed)=fedPop(fed)-1 : charged=1
   EndIf
   Outline("Alright, i'll have to take you off the air for",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("a couple of weeks while this thing dies down...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;66. POWER FAILURE
 If negTopic=66
  optionA$="Yes, stage show!" : optionB$="No, cancel show..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Look, "+charName$(gamChar(slot))+", it seems the venue",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("for tonight has suffered a power failure!",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>150 Then ChannelPitch chTheme,40000
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("That obviously leaves the arena with hardly",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("any lighting, so things could get dangerous!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("It's your call though. Do you want to cancel",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the show or struggle through a few matches?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 Then gamArenaLight(slot)=3 : gamVariable(slot)=3 : charged=1
   Outline("Great, i'm glad you're up to the challenge!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Who knows? It could make things interesting...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 
    fedPop(fed)=fedPop(fed)-1 : fedRep(fed)=fedRep(fed)-1
    gamSchedule(slot,GetDate())=0 : charged=1
   EndIf
   Outline("I understand, but i'm not sure the fans will!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("They went to a lot of expense to see a show...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;67. BOMB SCARE!
 If negTopic=67
  optionA$="Yes, stage show!" : optionB$="No, cancel show..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Listen, "+charName$(gamChar(slot))+", i'm afraid i have",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("some disturbing news about tonight's show...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("It seems the arena has been targeted for a",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("terrorist attack, and may not be safe to use!",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>400 Then ChannelPitch chTheme,40000 
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("It's your call though. Do you want to cancel",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the show or press ahead with some matches?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,1)
   If charged=0 Then gamVariable(slot)=4 : charged=1
   Outline("Alright, but this is YOUR responsibility!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You can't say that i didn't warn you...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,2)
   If charged=0 
    fedPop(fed)=fedPop(fed)-1 : fedRep(fed)=fedRep(fed)-1
    gamSchedule(slot,GetDate())=0 : charged=1
   EndIf
   Outline("That's probably for the best, but i'm not sure the",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("fans will see it that way! They came to see a show...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;68. FILM OFFER
 If negTopic=68
  g=GetGender(pChar(0))
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,3)
   Outline("Hello, "+charName$(gamChar(slot))+". I represent a movie",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("studio that's interested in "+charName$(pChar(0))+"!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("We'd like to take "+Him$(g)+" out of the ring for a while,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("and see how "+Lower$(He$(g))+" performs on the big screen!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("Would you be willing to release "+Him$(g)+" for a month",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("if we paid you $"+GetFigure$(negPayOff)+" for your trouble?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    PlaySound sCash : fedBank(fed)=fedBank(fed)+negPayOff
    fedPop(fed)=fedPop(fed)+1 : fedRep(fed)=fedRep(fed)+1
    charNewPop(pChar(0))=charNewPop(pChar(0))+PursueValue(charPop(pChar(0)),100,0)
    charNewAtt(pChar(0))=charNewAtt(pChar(0))+PursueValue(charAtt(pChar(0)),30,0)
    charNewHap(pChar(0))=charNewHap(pChar(0))+PursueValue(charHap(pChar(0)),100,0)
    charVacant(pChar(0))=4 : charged=1
   EndIf
   Outline("Excellent! "+charName$(pChar(0))+" is gonna be a star!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("We'll be sure to credit you as a producer...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   Outline("You selfish fool! This opportunity could",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("have changed "+charName$(pChar(0))+"'s life...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;69. TV OFFER
 If negTopic=69
  g=GetGender(pChar(0))
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,3)
   Outline("Hi, "+charName$(gamChar(slot))+". I represent a television",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("studio that's interested in "+charName$(pChar(0))+"!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("We think "+Lower$(He$(g))+"'s got great potential, and",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("we'd love to have "+Him$(g)+" on some of our shows!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("Would you be willing to release "+Him$(g)+" for a couple of",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("weeks if we paid you $"+GetFigure$(negPayOff)+" for your trouble?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    PlaySound sCash : fedBank(fed)=fedBank(fed)+negPayOff
    fedPop(fed)=fedPop(fed)+1 : fedRep(fed)=fedRep(fed)+1
    charNewPop(pChar(0))=charNewPop(pChar(0))+PursueValue(charPop(pChar(0)),100,0)
    charNewAtt(pChar(0))=charNewAtt(pChar(0))+PursueValue(charAtt(pChar(0)),30,0)
    charNewHap(pChar(0))=charNewHap(pChar(0))+PursueValue(charHap(pChar(0)),100,0)
    charVacant(pChar(0))=2 : charged=1
   EndIf
   Outline("Fantastic! "+charName$(pChar(0))+" is gonna be a star!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Look out for "+Him$(g)+" in the next show you see...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   Outline("You selfish fool! This opportunity could",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("have changed "+charName$(pChar(0))+"'s life...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;70. MAGAZINE OFFER
 If negTopic=70
  g=GetGender(pChar(0))
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,3)
   Outline("Hello, "+charName$(gamChar(slot))+". I represent a magazine",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("that's interested in "+charName$(pChar(0))+"!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("Our readers would love to hear "+Lower$(His$(g))+" story,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("so it would be great to talk to "+Him$(g)+"!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("Do you think we could spend the day with "+Him$(g),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("if we paid you $"+GetFigure$(negPayOff)+" for your trouble?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    PlaySound sCash : fedBank(fed)=fedBank(fed)+negPayOff
    fedPop(fed)=fedPop(fed)+1 : fedRep(fed)=fedRep(fed)+1
    charNewPop(pChar(0))=charNewPop(pChar(0))+PursueValue(charPop(pChar(0)),100,1)
    charNewAtt(pChar(0))=charNewAtt(pChar(0))+PursueValue(charAtt(pChar(0)),30,1)
    charNewHap(pChar(0))=charNewHap(pChar(0))+PursueValue(charHap(pChar(0)),100,1)
    charVacant(pChar(0))=1 : charged=1
   EndIf
   Outline("Great! Our readers will be interested to hear about",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(charName$(pChar(0))+"'s career at "+fedName$(fed)+"!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   Outline("Well, anybody that's stupid enough to work for",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("you probably isn't worth interviewing anyway!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;71. GAME OFFER
 If negTopic=71
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,3)
   Outline("Hi, "+charName$(gamChar(slot))+". I represent a game developer",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("that's interested in "+fedName$(fed)+"!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("Nowadays, a game is the ultimate companion to",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("a wrestling show! It's great for the fans...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("We could produce one for "+fedName$(fed),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("if you pick up the $"+GetFigure$(negPayOff)+" development fee?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    PlaySound sCash : fedBank(fed)=fedBank(fed)-negPayOff
    fedPop(fed)=fedPop(fed)+1 : fedRep(fed)=fedRep(fed)+1
    charged=1
   EndIf
   Outline("Excellent! Your fans won't be disappointed!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I know a guy that makes great wrestling games...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   Outline("How do you intend to reach the interactive",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("generation if you don't even have a game?!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;72. DVD OFFER
 If negTopic=72
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,3)
   Outline("Hi, "+charName$(gamChar(slot))+". I represent a DVD company",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("that's interested in "+fedName$(fed)+"!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("Everybody knows that wrestling fans love to",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("watch shows all over again - and now they can!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("We could produce DVD's for "+fedName$(fed),rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("if you pick up the $"+GetFigure$(negPayOff)+" production cost?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 
    PlaySound sCash : fedBank(fed)=fedBank(fed)-negPayOff
    fedPop(fed)=fedPop(fed)+1 : fedRep(fed)=fedRep(fed)+1
    charged=1
   EndIf
   Outline("Alright! You'll have more fans than ever",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("once these DVD's get out into the world...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   Outline("You'll never boost your audience if the fans",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("haven't got anything to show their friends!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;73. PAY FOR DAMAGES
 If negTopic=73
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"..." : optionB$="No, forget it!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("For the love of God, "+charName$(gamChar(slot))+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("You made a hell of a mess out there tonight...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("We all like to see an entertaining match, but",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(fedName$(fed)+" has to pay for that stuff!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,1)
   Outline("Before the venue sues us for damages, i figure",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("we can put this mess behind us for $"+GetFigure$(negPayOff)+"?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,3)
   If charged=0 Then PlaySound sCash : fedBank(fed)=fedBank(fed)-negPayOff : charged=1
   Outline("Thanks, i'll pass this onto the arena staff.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Try to be more responsible in future though...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0 Then gamSchedule(slot,GetDate()+1)=0 : charged=1
   Outline("Fine! If you can't keep your show clean,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("i'll just have to take it off the road...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;74. NO AUDIENCE!
 If negTopic=74
  optionA$="Yes, stage show!" : optionB$="No, cancel show..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Listen, "+charName$(gamChar(slot))+", i'm afraid i've",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("got some bad news about tonight's show...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("The wrong date was printed on the tickets, so",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("the audience haven't turned up at the arena!",rX#(400),rY#(555),50,50,50,250,250,250)
   If negTim>400 Then ChannelPitch chTheme,40000
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(visitor,0,2)
   Outline("We can still stage a show for the TV viewers, but",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("it might be hard without a live crowd to feed off?",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : keytim=20
  ;positive
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(visitor,0,2)
   If charged=0 Then gamVariable(slot)=5 : charged=1
   Outline("I suppose that's for the best! We might not make",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("any money, but we can still score big ratings...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=-1
   Speak(visitor,0,1)
   If charged=0
    fedPop(fed)=fedPop(fed)-1 : fedRep(fed)=fedRep(fed)-1 
    gamSchedule(slot,GetDate())=0 : charged=1
   EndIf
   Outline("Well, we can't lose any more money than we already",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("have! It's just a shame that the ratings will suffer...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;------------------------- MISSION ASSIGNMENTS (80-100) -------------------------------
 ;STANDARD INTRO
 If negTopic=>81 And negTopic=<99
  If negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Listen, "+charName$(gamChar(slot))+", i've been keeping a close eye",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("on your progress and i think changes need to be made...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
 EndIf
 ;81. MISSION 1: IMPROVE POPULARITY
 If negTopic=81
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("I'm not sure your show has the potential to succeed.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Improve its popularity soon or i'll give up on it!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=1 : gamTarget(slot)=fedPop(fed)+5 : gamDeadline(slot)=GetDate()+6 : go=1
 EndIf
 ;82. MISSION 2: IMPROVE REPUTATION
 If negTopic=82
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("Your sleazy show is bringing shame on the Network!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Improve its reputation soon or i'll take it off...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=2 : gamTarget(slot)=fedRep(fed)+5 : gamDeadline(slot)=GetDate()+6 : go=1
 EndIf
 ;83. MISSION 3: IMPROVE FINANCIAL STATUS
 If negTopic=83
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("I'm not sure your show is generating enough money.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Raise its value by 20% or i'll give up on it!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=3 : gamTarget(slot)=fedBank(fed)+(fedBank(fed)/5) : gamDeadline(slot)=GetDate()+6 : go=1
 EndIf 
 ;84. MISSION 4: GET OUT OF DEBT!
 If negTopic=84
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("Your finances are bringing shame on the Network!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Get out of debt soon or we'll stop supporting you...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=4 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf 
 ;85. MISSION 5: REGAIN TOP SPOT!
 If negTopic=85
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("Why aren't we on top of the ratings anymore?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Get back there soon or i'll assume we've peaked...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=5 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf  
 ;86. MISSION 6: ATTAIN CHARACTER
 If negTopic=86
  If negTim>350 And negTim<650
   Speak(visitor,0,1) : g=GetGender(gamTarget(slot))
   Outline("I've heard good things about "+charName$(gamTarget(slot))+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Sign "+Him$(g)+" soon or i'll find a booker that will...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=6 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf 
 ;87. MISSION 7: REMOVE CHARACTER
 If negTopic=87
  If negTim>350 And negTim<650
   Speak(visitor,0,1) : g=GetGender(gamTarget(slot))
   Outline(charName$(gamTarget(slot))+" is ruining "+fedName$(fed)+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Get rid of "+Him$(g)+" soon or i'll find a booker that will...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=7 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf 
 ;88. MISSION 8: CROWN WORLD CHAMPION
 If negTopic=88
  If negTim>350 And negTim<650
   Speak(visitor,0,1) : g=GetGender(gamTarget(slot))
   Outline(charName$(gamTarget(slot))+" is the pride of "+fedName$(fed)+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Make "+Him$(g)+" the World Champion or i'll make YOU history...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=8 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf
 ;89. MISSION 9A: EXPAND ROSTER
 If negTopic=89 And fedSize(fed)=<32
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline(fedName$(fed)+" is too small to succeed!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Expand the roster soon or i'll shut you down...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=9 : gamTarget(slot)=fedSize(fed)+4 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf
 ;89. MISSION 9B: REDUCE ROSTER
 If negTopic=89 And fedSize(fed)=>33
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline(fedName$(fed)+" is too large to manage!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Reduce the roster soon or i'll reduce YOUR role...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=20 : gamTarget(slot)=fedSize(fed)-4 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf 
 ;90. MISSION 10: ACQUIRE PRODUCTION
 If negTopic=90
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("You can't run a show without '"+prodName$(negSubTopic)+"'!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Acquire the production soon or i'll shut you down...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=10 : gamTarget(slot)=negSubTopic : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf
 ;91. MISSION 11: CROWN INTER CHAMPION
 If negTopic=91
  If negTim>350 And negTim<650
   Speak(visitor,0,1) : g=GetGender(gamTarget(slot))
   Outline(charName$(gamTarget(slot))+" is the future of "+fedName$(fed)+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Make "+Him$(g)+" the Inter Champion or i'll make YOU history...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=11 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf 
 ;92. MISSION 12: CROWN TAG CHAMPIONS
 If negTopic=92
  If negTim>350 And negTim<650
   Speak(visitor,0,1) : g=GetGender(gamTarget(slot))
   Outline("The team division needs a star like "+charName$(gamTarget(slot))+"!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Make "+Him$(g)+" a Tag Champion or i'll make YOU history...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=12 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf 
 ;93. MISSION 13: ATTAIN STRONG CHARACTER
 If negTopic=93
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("What good is a wrestling show without muscle?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Acquire a strong wrestler soon or we're finished...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=13 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf 
 ;94. MISSION 14. ATTAIN SKILLFUL CHARACTER
 If negTopic=94
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("What good is a wrestling show without talent?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Acquire a skillful wrestler soon or we're finished...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=14 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf 
 ;95. MISSION 15: ATTAIN AGILE CHARACTER
 If negTopic=95 
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("What good is a wrestling show without energy?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Acquire an agile wrestler soon or we're finished...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=15 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf 
 ;96. MISSION 16: ATTAIN FIT CHARACTER
 If negTopic=96
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("What good is a wrestling show without athletes?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Acquire a fit wrestler soon or we're finished...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=16 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf 
 ;97. MISSION 17: ATTAIN TOUGH CHARACTER
 If negTopic=97
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("What good is a wrestling show without balls?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Acquire a tough wrestler soon or we're finished...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=17 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf 
 ;98. MISSION 18: ATTAIN POPULAR CHARACTER
 If negTopic=98
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("What good is a wrestling show without a star?!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Acquire a popular wrestler soon or we're finished...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=18 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf 
 ;99. MISSION 19: ATTAIN FEMALE CHARACTER
 If negTopic=98
  If negTim>350 And negTim<650
   Speak(visitor,0,1)
   Outline("Your chauvinistic roster doesn't appeal to women!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Sign a female wrestler soon or you're history...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>700 Then gamMission(slot)=19 : gamDeadline(slot)=GetDate()+4 : go=1
 EndIf    
 ;100. MISSION ACCOMPLISHED!
 If negTopic=100
  If negTim>25 And negTim<325
   Speak(visitor,0,3)
   Outline("Congratulations, "+charName$(gamChar(slot))+"! You followed my",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("advice and made your prospects better than ever...",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(visitor,0,3)
   Outline("As a reward for your struggle, here's a $"+GetFigure$(negPayOff)+" bonus!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I'll still be watching though, so don't let things slip...",rX#(400),rY#(555),50,50,50,250,250,250)
   If charged=0 
    PlaySound sCash : fedBank(fed)=fedBank(fed)+negPayOff
    AdjustAttitude(gamChar(slot),100,0) : charged=1
   EndIf
  EndIf
  If negTim>700 Then gamMission(slot)=0 : go=1
 EndIf
 ;101. MISSION FAILED!
 If negTopic=101
  If negTim>25 And negTim<325
   Speak(visitor,0,1)
   Outline("Well, "+charName$(gamChar(slot))+", your time is up and",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("you blatantly failed to follow my advice!",rX#(400),rY#(555),50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(visitor,0,1) : ChannelPitch chTheme,40000
   Outline("Unfortunately, i wasn't bluffing: YOU'RE FIRED!",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("Crawl back to school and learn some respect...",rX#(400),rY#(555),50,50,50,250,250,250)
   If charged=0 Then AdjustAttitude(gamChar(slot),30,0) : charged=1
  EndIf
  If negTim>700 Then gamMission(slot)=0 : go=1
 EndIf 
 ;---------- OPTION BOX ---------------
 If negStage=1 And negVerdict=0
  SetFont font(1)
  If negSetting=1 Then speaker=2 Else speaker=1
  If foc=1 Then Speak(speaker,0,3)
  If foc=2 Then Speak(speaker,0,1)
  DrawOption(1,400,520,optionA$,"",0,0)
  DrawOption(2,400,555,optionB$,"",0,0)
  ;stat reminder
  char=negChar
  If negTopic=>60 Then char=gamChar(slot) 
  If negTopic=40 Then char=charRealFriend(negChar)
  If negTopic=41 Or negTopic=42 Then char=charRealEnemy(negChar)
  If negTopic=46 Or negTopic=47 Or negTopic=48 Then char=pChar(0)
  If negTopic=68 Or negTopic=69 Or negTopic=70 Then char=pChar(0)  
  If KeyDown(57) Or JoyDown(2) Or MouseDown(2) 
   If char<>gamChar(slot) Then char=gamChar(slot) Else char=negChar
  EndIf
  If char=gamChar(slot) Then DrawFedProfile(gamFed(slot),-1,-1)
  If char<>gamChar(slot) Then DrawProfile(char,-1,-1)
 EndIf
 ;offset camera
 If negStage<>1 And negTim>10 And negSubStage=0 Then camFoc=visitor
 If negStage<>1 And negTim>335 And negSubStage=1 Then camFoc=visitor
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;free entities
ChannelVolume chTheme,1.0
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity dummy
FreeEntity light
For cyc=1 To no_plays
 FreeEntity p(cyc)
 FreeEntity pShadow(cyc)
Next
;check changes
CheckLimits(negChar)
;proceed
screen=15
If negTopic=101 Then screen=22 ;game over
;detour to invasion
If negTopic=37 And negVerdict=1
 For cyc=1 To optPlayLim
  pChar(cyc)=0
  pControl(cyc)=0
 Next
 pControl(1)=3
 matchPreset=0 : LoadMatch(matchPreset) : AddGimmick(0)
 no_wrestlers=4 : matchTeams=1 : matchChamps=0 : matchPromo=56 
 no_weaps=no_weaps/2 : weapLayout=4
 pChar(1)=gamChar(slot) : pChar(2)=negChar 
 rival=gamInterProm(slot,GetDate())
 pChar(3)=fedRoster(rival,Rnd(1,fedSize(rival)/2))
 pChar(4)=fedRoster(rival,Rnd(fedSize(rival)/2,fedSize(rival)))
 BecomeRealEnemies(gamChar(slot),pChar(3),1)
 BecomeRealEnemies(negChar,pChar(4),1) 
 no_plays=no_wrestlers+no_refs
 screenAgenda=1 : screen=50
EndIf
;detour to interpromotional finale
If negTopic=64 And negVerdict=1
 ConstructInterMatch()
 screenAgenda=1 : screen=50
EndIf
End Function

;ADJUST ATTITUDE
Function AdjustAttitude(char,target,level)
 ;consistent effects
 If level=>0
  charAtt(char)=charAtt(char)+PursueValue(charAtt(char),target,level)
  charHap(char)=charHap(char)+PursueValue(charHap(char),target,0)
 EndIf
 ;discipline effects
 If level=-1 And target<100
  charHap(char)=charHap(char)-1
  charAtt(char)=charAtt(char)+1
 EndIf
 ;confidence effects
 If level=-1 And target=100 
  charHap(char)=charHap(char)+PursueValue(charHap(char),100,0)
  charAtt(char)=charAtt(char)-1
 EndIf
End Function