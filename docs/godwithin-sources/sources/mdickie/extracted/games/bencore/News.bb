;//////////////////////////////////////////////////////////////////////////////
;------------------------ BOOKING ENCORE: NEWS & REPORTS ----------------------
;//////////////////////////////////////////////////////////////////////////////

;------------------------------------------------------------------------
;///////////////////// 16. INTRODUCE NEW WEEK ///////////////////////////
;------------------------------------------------------------------------
Function NewWeek()
;advance date
AdvanceDate()
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
x1=0 : x2=800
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
	If k=ticks Then CaptureWorld
	
    ;PORTAL
    gotim=gotim+1
	If gotim>20
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1) Then go=1
	EndIf
	If gotim>500 Then go=1 
	;swing in boxes
	x1=x1+16
	If x1>400 Then x1=400
	x2=x2-16
	If x2<400 Then x2=400
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogo(1),rX#(400),rY#(270)
 ;date
 SetFont font(1)
 DrawImage gMenu(1),rX#(x1)-87,rY#(465)
 Outline("New Week",rX#(x1)-87,rY#(465),190,190,190,200,0,0)
 DrawImage gMenu(5),rX#(x2)+87,rY#(465)
 Outline(textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot)),rX#(x2)+87,rY#(465),190,190,190,75,75,75)
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;proceed to news
SaveProgress()
SaveWorld()
SaveChars() 
screen=25
End Function

;------------------------------------------------------------------
;///////////////////// ADVANCE DATE PROCESS ///////////////////////
;------------------------------------------------------------------
Function AdvanceDate()
 ;inspire new destinies
 SeedRnd(MilliSecs())
 ;advance date
 gamExperience(slot)=gamExperience(slot)+1
 gamWeek(slot)=gamWeek(slot)+1
 If gamWeek(slot)>4 Then gamMonth(slot)=gamMonth(slot)+1 : gamWeek(slot)=1
 If gamMonth(slot)>12 
  gamYear(slot)=gamYear(slot)+1 : gamMonth(slot)=1
  For char=1 To no_chars
   If charFed(char)=<8 Then charAge(char)=charAge(char)+1
  Next
  ResetSchedule(1,0)
 EndIf
 ;reset night stats
 gamSegments(slot)=0
 For count=1 To 8
  gamMatchScore(slot,count)=0
  gamMatchHardcore(slot,count)=0
  gamMatchRating(slot,count)=0
  gamMatchContent(slot,count)=0
  gamMatchWinner(slot,count)=0
 Next 
 ;CHARACTER DEVELOPMENTS
 For char=1 To no_chars
  fed=charFed(char)
  ;health status
  charOldInjured(char)=charInjured(char)
  charInjured(char)=charInjured(char)-1
  If charInjured(char)<0 Then charInjured(char)=0
  If charInjured(char)>0 Then charHealth(char)=0
  If charInjured(char)=0 Then charHealth(char)=charHealth(char)+Rnd(charStam(char)/4,charStam(char))
  If charHealth(char)>100 Then charHealth(char)=100
  If char=fedBooker(fed) And charHealth(char)>50 Then charHealth(char)=50
  ;training limits
  If fed<>gamFed(slot) Or charInjured(char)>0 Or charVacant(char)>0 Then charTrainCourse(char)=0
  If charTrainCourse(char)>0
   If charTrainLevel(char)=1 And charHealth(char)>75 Then charHealth(char)=75
   If charTrainLevel(char)=2 And charHealth(char)>50 Then charHealth(char)=50
   If charTrainLevel(char)=3 And charHealth(char)>25 Then charHealth(char)=25
  EndIf
  ;availability status
  charNegotiated(char)=0
  charOldVacant(char)=charVacant(char)
  charVacant(char)=charVacant(char)-1
  If charVacant(char)<0 Or fed<>gamFed(slot) Then charVacant(char)=0
  If charArrived(char)>0 Or fed<>gamFed(slot) Then charContract(char)=charContract(char)-1
  If charContract(char)<0 Then charContract(char)=0
  If (fed=7 Or fed=9) And char<>fedBooker(fed) Then charContract(char)=0 : charSalary(char)=0
  ;simulate CPU activity
  ResetOldValues(char)
  randy=Rnd(0,1)
  If DesignatedRef(char) Then randy=Rnd(0,4)
  If randy=0 And fed=<7 And fed<>gamFed(slot) And fed<>gamInterProm(slot,GetDate()) And charHealth(char)>50 And charInjured(char)=0
   ;exhaustion
   charHealth(char)=charHealth(char)-Rnd(10,100)
   randy=Rnd(0,charTough(char))
   If randy=<1 And fed<>gamFed(slot)
    charInjured(char)=Rnd(1,4) : charHealth(char)=0
    charStr(char)=charStr(char)+PursueValue(charStr(char),statLevel(1),1)
    charSkl(char)=charSkl(char)+PursueValue(charSkl(char),statLevel(1),1)
    charAgl(char)=charAgl(char)+PursueValue(charAgl(char),statLevel(1),1)
    charStam(char)=charStam(char)+PursueValue(charStam(char),statLevel(1),1)
    charTough(char)=charTough(char)+PursueValue(charTough(char),statLevel(5),1)
    charHap(char)=charHap(char)+PursueValue(charHap(char),statLevel(1),1)
   EndIf
   ;popularity fluctuation
   If fed=7 Then level=Rnd(1,4) Else level=Rnd(2,6)
   If TitleHolder(char,0)>0 Then level=Rnd(4,6)
   charPop(char)=charPop(char)+PursueValue(charPop(char),statLevel(level),1)
   If charPop(char)>fedPop(fed)+5 And charPop(char)>charOldPop(char) Then charPop(char)=charOldPop(char)
   charHap(char)=charHap(char)+PursueValue(charHap(char),statLevel(level-1),1)
   charAtt(char)=charAtt(char)+Rnd(-1,1)
   ;strength fluctuation
   randy=Rnd(0,3) : level=Rnd(1,6)
   If randy=0 Then charStr(char)=charStr(char)+PursueValue(charStr(char),statLevel(level),1)
   ;skill fluctuation
   randy=Rnd(0,3) : level=Rnd(1,6)
   If randy=0 Then charSkl(char)=charSkl(char)+PursueValue(charSkl(char),statLevel(level),1)
   ;agility fluctuation
   randy=Rnd(0,3) : level=Rnd(1,6)
   If randy=0 Then charAgl(char)=charAgl(char)+PursueValue(charAgl(char),statLevel(level),1)
   ;stamina fluctuation
   randy=Rnd(0,3) : level=Rnd(1,6)
   If randy=0 Then charStam(char)=charStam(char)+PursueValue(charStam(char),statLevel(level),1)
   ;toughness fluctuation
   randy=Rnd(0,3) : level=Rnd(1,6)
   If randy=0 Then charTough(char)=charTough(char)+PursueValue(charTough(char),statLevel(level),1)
   ;limit changes if old
   If charAge(char)=>optOldAge
    If charStr(char)>charOldStr(char) Then charStr(char)=charOldStr(char)
    If charSkl(char)>charOldSkl(char) Then charSkl(char)=charOldSkl(char)
    If charAgl(char)>charOldAgl(char) Then charAgl(char)=charOldAgl(char)
    If charStam(char)>charOldStam(char) Then charStam(char)=charOldStam(char)
    If charTough(char)>charOldTough(char) Then charTough(char)=charOldTough(char)
   EndIf
  EndIf
  ;training effects
  If charTrainCourse(char)>0 And charInjured(char)=0 And charAge(char)<optOldAge
   randy=Rnd(0,3-charTrainLevel(char))
   If gamProd(slot,4)>0 Then randy=Rnd(-1,3-charTrainLevel(char)) 
   If randy=<0 ;dedicated training
    If charTrainCourse(char)=1 Then charStr(char)=charStr(char)+PursueValue(charStr(char),100,Rnd(1,charTrainLevel(char)))
    If charTrainCourse(char)=2 Then charSkl(char)=charSkl(char)+PursueValue(charSkl(char),100,Rnd(1,charTrainLevel(char)))
    If charTrainCourse(char)=3 Then charAgl(char)=charAgl(char)+PursueValue(charAgl(char),100,Rnd(1,charTrainLevel(char)))
    If charTrainCourse(char)=4 Then charStam(char)=charStam(char)+PursueValue(charStam(char),100,Rnd(1,charTrainLevel(char)))
    If charTrainCourse(char)=5 Then charTough(char)=charTough(char)+PursueValue(charTough(char),100,Rnd(1,charTrainLevel(char)))
   EndIf
   If charTrainCourse(char)=6 ;universal training 
    For count=1 To charTrainLevel(char)
     randy=Rnd(1,10)
     If gamProd(slot,4)>0 Then randy=Rnd(0,5)
     If randy=1 Then charStr(char)=charStr(char)+PursueValue(charStr(char),100,1)
     If randy=2 Then charSkl(char)=charSkl(char)+PursueValue(charSkl(char),100,1)
     If randy=3 Then charAgl(char)=charAgl(char)+PursueValue(charAgl(char),100,1)
     If randy=4 Then charStam(char)=charStam(char)+PursueValue(charStam(char),100,1)
     If randy=5 Then charTough(char)=charTough(char)+PursueValue(charTough(char),100,1)
    Next
   EndIf
  EndIf
  ;link booker popularity to fed
  If char=fedBooker(fed) 
   charPop(char)=charPop(char)+PursueValue(charPop(char),fedPop(fed),0) 
   charHap(char)=charHap(char)+PursueValue(charHap(char),fedPop(fed),0)
   charAtt(char)=charAtt(char)+PursueValue(charAtt(char),fedRep(fed),0)
  EndIf
  ;check changes
  CheckLimits(char)
 Next
 ;PROMOTION DEVELOPMENTS
 For fed=1 To 9
  ;store old values
  fedOldPop(fed)=fedPop(fed)
  fedOldRep(fed)=fedRep(fed)
  ;fluctuate values
  If fed=<6 And fed<>gamFed(slot)
   randy=Rnd(0,2) : level=Rnd(1,6)
   If randy=0 Then fedPop(fed)=fedPop(fed)+PursueValue(fedPop(fed),statLevel(level),1)
   randy=Rnd(0,2) : level=Rnd(1,6)
   If randy=0 Then fedRep(fed)=fedRep(fed)+PursueValue(fedRep(fed),statLevel(level),1)
   ;finances
   factor=Rnd(10,20)
   casher=fedBank(fed)/factor
   casher=RoundOff(casher,1000)
   If casher<1000 Then casher=1000
   randy=Rnd(-2,2)
   If (randy<0 Or fedBank(fed)>2000000) And fedBank(fed)>100000 Then fedBank(fed)=fedBank(fed)-casher
   If (randy>0 Or fedBank(fed)<100000) And fedBank(fed)<2000000 Then fedBank(fed)=fedBank(fed)+casher
   If fedBank(fed)<0 Then fedBank(fed)=0
  EndIf
  ;champion logic
  If fed=>7 Then fedChampWorld(fed)=0 : fedChampInter(fed)=0 : fedChampTag(fed,1)=0 : fedChampTag(fed,1)=0
  If charFed(fedChampWorld(fed))<>fed Then fedChampWorld(fed)=0
  If charFed(fedChampInter(fed))<>fed Then fedChampInter(fed)=0
  If charFed(fedChampTag(fed,1))<>fed Or charFed(fedChampTag(fed,2))<>fed Then fedChampTag(fed,1)=0 : fedChampTag(fed,2)=0
  ;check limits
  CheckFedLimits(fed)
 Next
 ;clock leader
 fedOldLeader=fedLeader
 fedLeader=FindTopFed()
End Function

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
 ;forecast new arrivals
 gamArrival=0
 For cyc=1 To fedSize(fed)
  char=fedRoster(fed,cyc)
  If charVacant(char)=0 And charArrived(char)=0 Then gamArrival=char
 Next 
 ;SCAN ROSTER FOR EVENTS
 For cyc=1 To fedSize(fed)
  char=fedRoster(fed,cyc)
  charEvent(char)=0
  ResetNewValues(char)
  ;-------------------- CONTRACT ISSUES (1-10) --------------------
  If charContract(char)=0 And char<>gamChar(slot)
   ;assess chances of action
   If fed=7 And char<>fedBooker(fed)
    chance=100-GetValue(char)
    If GetValue(char)=>60 And GetValue(char)<70 Then chance=chance/2
    If GetValue(char)=>70 And GetValue(char)<80 Then chance=chance/3
    If GetValue(char)=>80 Then chance=chance/4 
   Else
    chance=(100-GetValue(char))/3
   EndIf
   If chance<5 Then chance=5 
   randy=Rnd(0,chance)
   ;force renewal for officials
   If DesignatedRef(char) And fed<>gamFed(slot) Then randy=0
   ;renew contract
   If randy=<2 And fed<>gamFed(slot) And fedSize(fed)<optFedLim And charHap(char)=>60 And (fed<>7 Or char=fedBooker(fed))
    AddEvent(char,1)
   EndIf
   ;move elsewhere (player)
   If randy=<3 And fed=gamFed(slot) And fedSize(fed)=>5 Then AddEvent(char,2)
   ;move elsewhere (foreign)
   If randy=3 And fed<>gamFed(slot) And fedSize(fed)>10 Then AddEvent(char,2)
   ;released 
   If randy=4 And fed<>gamFed(slot) And fedSize(fed)=>20 And fed<>7 And fedSize(7)=<36 And char<>fedBooker(fed) And GetValue(char)<70 And charPop(char)<fedPop(fed) And TitleHolder(char,0)=0
    AddEvent(char,3) 
   EndIf
   ;retired
   rando=Rnd(0,65-charAge(char))
   If randy=5 And rando=0 And fedSize(fed)>24 And fedSize(8)=<16 And charAge(char)>optOldAge Then AddEvent(char,4) 
  EndIf
  ;------------------- INTERNAL EVENTS (10-50) -----------------------
  If fed=gamFed(slot)
   ;URGENT EVENTS (10-30)
   If char=gamChar(slot) And gamMonth(slot)=1 And gamWeek(slot)=1 Then AddEvent(char,10) ;new year
   If char<>gamChar(slot) And fed<>7 And charContract(char)=1 Then AddEvent(char,11) ;contract about to expire
   If char<>gamChar(slot) And fed<>7 And charContract(char)=0 Then AddEvent(char,12) ;contract expired
   If charInjured(char)=0 And charOldInjured(char)>0 Then AddEvent(char,13) ;back from injury 
   If charVacant(char)=0 And charOldVacant(char)>0 And charArrived(char) Then AddEvent(char,14) ;back from vacancy
   If charVacant(char)=0 And charArrived(char)=0 Then AddEvent(char,15) ;arrived to work
   If gamMonth(slot)=1 And gamWeek(slot)=1 And charAge(char)=optOldAge Then AddEvent(char,16) ;reached peak
   If charTrainCourse(char)>0 And charAge(char)=>optOldAge Then AddEvent(char,17) ;training is futile
   If gamArrival>0 And gamArrival=charRealFriend(char) Then AddEvent(char,18) ;happy to see friend
   If gamArrival>0 And gamArrival=charRealEnemy(char) Then AddEvent(char,19) ;unhappy to see enemy
   ;warn about title wasting
   If charInjured(char)=>4 Or charVacant(char)=>4
    If TitleHolder(char,1) Then AddEvent(char,20) ;world title
    If TitleHolder(char,2) Then AddEvent(char,21) ;inter title
    If TitleHolder(char,3) Then AddEvent(char,22) ;tag titles
   EndIf
   ;RANDOM EVENTS (30-80)
   ;training complaints
   chance=(charAtt(char)+charHap(char))*2
   If gamProd(slot,4)>0 Then chance=chance/2
   randy=Rnd(1,chance)
   If randy=<charTrainLevel(char) And charTrainCourse(char)>0 Then AddEvent(char,30) ;storm out of training
   randy=Rnd(1,charTough(char)*2)
   If randy=<charTrainLevel(char) And charTrainCourse(char)>0 Then AddEvent(char,31) ;training injury 
   ;health issues
   randy=Rnd(0,20)
   If randy=0 And charInjured(char)=>1 And charInjured(char)=<4 Then AddEvent(char,32) ;injury gets worse
   If randy=1 And charInjured(char)>1 Then AddEvent(char,33) ;injury gets better
   randy=Rnd(0,50)
   If randy=0 And charHealth(char)>25 And charInjured(char)=0 Then AddEvent(char,34) ;feeling ill
   If randy=1 And charHealth(char)<75 And charInjured(char)=0 Then AddEvent(char,35) ;feeling good
   ;gain weight
   chance=60
   If charTrainCourse(char)=1 Or charTrainCourse(char)=5 Then chance=chance-(chance/3)
   If charVariable(char)=1 Or charOldVariable(char)=1 Then chance=10 
   randy=Rnd(0,chance)
   If randy=0 And ModelType(char,1)<>7 And ModelType(char,1)<>9 Then AddEvent(char,36) 
   ;lose weight
   chance=60
   If charTrainCourse(char)=>2 And charTrainCourse(char)=<4 Then chance=chance-(chance/3)
   If charVariable(char)=1 Or charOldVariable(char)=1 Then chance=9999999
   randy=Rnd(0,chance)
   If randy=0 And ModelType(char,1)<>1 And ModelType(char,1)<>8 Then AddEvent(char,37)
   ;gain height
   chance=50
   If charVariable(char)=1 Or charOldVariable(char)=1 Then chance=10
   randy=Rnd(0,chance)
   If randy=0 And charHeight(char)<32 And (charAge(char)=<21 Or chance=10) Then AddEvent(char,38)
   ;spontaneous stat improvements
   chance=(110-charAtt(char))*20
   randy=Rnd(0,chance)
   If randy=0 And charPop(char)=<80 Then AddEvent(char,39) ;popularity
   If charAge(char)<optOldAge
    If randy=1 And charStr(char)=<80 Then AddEvent(char,40) ;strength
    If randy=2 And charSkl(char)=<80 Then AddEvent(char,41) ;skill
    If randy=3 And charAgl(char)=<80 Then AddEvent(char,42) ;agility
    If randy=4 And charStam(char)=<80 Then AddEvent(char,43) ;stamina
    If randy=5 And charTough(char)=<80 Then AddEvent(char,44) ;toughness
   EndIf
   If randy=6 And charAtt(char)=<80 And char<>gamChar(slot) Then AddEvent(char,45) ;attitude
   If randy=7 And charHap(char)=<80 And char<>gamChar(slot) Then AddEvent(char,46) ;happiness
   ;spontaneous stat deteriorations
   chance=charAtt(char)*10
   randy=Rnd(0,chance)
   If randy=0 And charPop(char)=>60 Then AddEvent(char,47) ;popularity
   If randy=1 And charStr(char)=>60 Then AddEvent(char,48) ;strength
   If randy=2 And charSkl(char)=>60 Then AddEvent(char,49) ;skill
   If randy=3 And charAgl(char)=>60 Then AddEvent(char,50) ;agility
   If randy=4 And charStam(char)=>60 Then AddEvent(char,51) ;stamina
   If randy=5 And charTough(char)=>60 Then AddEvent(char,52) ;toughness
   If randy=6 And charAtt(char)=>60 And char<>gamChar(slot) Then AddEvent(char,53) ;attitude
   If randy=7 And charHap(char)=>60 And char<>gamChar(slot) Then AddEvent(char,54) ;happiness
   ;tardiness
   If char<>gamChar(slot) And charVacant(char)=0 And charInjured(char)=0 And gamSchedule(slot,GetDate())>0
    randy=Rnd(0,charAtt(char)+charHap(char))
    If randy=0 Then AddEvent(char,55) ;failed to turn up
    If randy=1 Then AddEvent(char,56) ;turn up drunk!
   EndIf
   ;popularity wanes with absence
   randy=Rnd(0,5)
   If randy=0 And char<>gamChar(slot) And charWorked(char)=0 And charPop(char)=>60 Then AddEvent(char,57) 
   ;unhappy about not being used
   If charWorked(char)=0 And char<>gamChar(slot) And GetDate()>1 And gamSchedule(slot,GetDate()-1)=>1 And gamSchedule(slot,GetDate()-1)=<4 
    chance=20-(charPop(char)/6)
    If gamProd(slot,3)>0 Then chance=chance/2
    If gamSchedule(slot,GetDate()-1)=>2 Then chance=chance/2
    randy=Rnd(0,chance)
    If randy=0 And charPop(char)=>60 And charHealth(char)>50 And charOldInjured(char)=0 And charOldVacant(char)=0 Then AddEvent(char,58) 
   EndIf
   ;relationships
   If char<>gamChar(slot)
    randy=Rnd(0,300)
    If randy=0 And charRealEnemy(char)>0 And charFed(charRealEnemy(char))=fed Then AddEvent(char,59) ;become friends with enemy
    If randy=1 And charRealFriend(char)>0 And charFed(charRealFriend(char))=fed Then AddEvent(char,60) ;fall out with friend
    If randy=2 Then AddEvent(char,61) ;internal friendship
    If randy=3 Then AddEvent(char,62) ;internal rivalry
    If randy=>4 And randy=<5 Then AddEvent(char,63) ;external friendship
    If randy=>6 And randy=<7 Then AddEvent(char,64) ;external rivalry
    randy=Rnd(0,charAtt(char))
    If randy=0 And charRealEnemy(char)>0 And charFed(charRealEnemy(char))=fed And charInjured(char)=0 And charVacant(char)=0 And charInjured(charRealEnemy(char))=0 And charVacant(charRealEnemy(char))=0 
     AddEvent(char,65) ;brawl with enemy
    EndIf
    randy=Rnd(0,50)
    If randy=<1 And charRealFriend(char)>0 And charFed(charRealFriend(char))=fed Then AddEvent(char,66) ;friendship boosts mood
    If randy=2 And charFriend(char)>0 And charPop(char)<charPop(charFriend(char)) Then AddEvent(char,67) ;friendship boosts profile
    If randy=3 And charFriend(char)>0 And charPop(char)>charPop(charFriend(char)) Then AddEvent(char,68) ;friendship taints profile 
   EndIf
   ;feud loses momentum
   expire=0
   randy=Rnd(0,10)
   If randy=0 And charEnemy(char)>0 And (charWorked(char)=0 Or charWorked(charEnemy(char))=0) Then expire=1
   If charEnemy(char)>0 And charFed(charEnemy(char))<>fed Then expire=1
   If expire=1 Then AddEvent(char,69)
   ;fans determine allegiance
   If fed=<6
    randy=Rnd(0,50)
    If randy=0 And charHeel(char)=0 Then AddEvent(char,70) ;refuse to accept face
    If randy=1 And charHeel(char)=1 Then AddEvent(char,71) ;refuse to accept heel
   EndIf
   ;reaction to drugs
   If charVariable(char)=1 Or charOldVariable(char)=1 Or charVariable(char)=2 Or charOldVariable(char)=2
    randy=Rnd(0,10)
    If randy=0 And charInjured(char)=0 And charVacant(char)=0 Then AddEvent(char,72) ;addiction
    If randy=1 Then AddEvent(char,73) ;exposed
   EndIf
   ;arrested!
   randy=Rnd(0,charAtt(char)*4)
   If randy=0 And charInjured(char)=0 And charVacant(char)=0 Then AddEvent(char,74)
  EndIf
  ;----------------- UNIVERSAL EVENTS (80-90) ---------------
  ;stripped of titles
  If fed<>gamFed(slot)
   If charInjured(char)=>4 Or charVacant(char)=>4
    If TitleHolder(char,1) Then AddEvent(char,80) ;stripped of World
    If TitleHolder(char,2) Then AddEvent(char,81) ;stripped of Inter
    If TitleHolder(char,3) Then AddEvent(char,82) ;stripped of Tags
   EndIf
  EndIf
  ;injuries & fatalities (90-100)
  If char<>gamChar(slot) And charEvent(char)=0
   If fed=gamFed(slot) 
    randy=Rnd(0,charTough(char)*10)
    If randy=<1 And charInjured(char)=0 Then AddEvent(char,90) ;small injury
    If randy=2 And charInjured(char)=0 Then AddEvent(char,91) ;serious injury
   EndIf
   If fedSize(fed)>10 And fedSize(9)=<16
    randy=Rnd(0,10000)
    If randy=0 And charInjured(char)=0 Then AddEvent(char,92) ;crippling injury
    If randy=1 And charInjured(char)=0 Then AddEvent(char,93) ;fatal injury
    If randy=2 And charAge(char)>optOldAge Then AddEvent(char,94) ;natural death
    If randy=3 And charAtt(char)<60 Then AddEvent(char,95) ;suspicious death
    If randy=4 And charHap(char)<60 Then AddEvent(char,96) ;suicide
   EndIf
  EndIf
  ;----------------- COURT CASES (300+) ---------------
  courter=0
  For count=GetDate() To 48
   If gamSchedule(slot,count)=6 Then courter=1
  Next
  If char<>gamChar(slot) And charEvent(char)=0 And GetDate()=<47 And courter=0
   ;sexual abuse
   randy=Rnd(0,(charAtt(char)+charHap(char))*2)
   If randy=<GetGender(char)*3 And fed=gamFed(slot) Then AddEvent(char,301) 
   ;unfair dismissal
   randy=Rnd(0,charAtt(char)+charHap(char))
   If randy=<10 And fed<>gamFed(slot)
    If charVariable(char)=4 Or charOldVariable(char)=4 Then AddEvent(char,302) 
   EndIf
   ;imprisonment
   randy=Rnd(0,charAtt(char)+charHap(char))
   If randy=<10 And fed<>gamFed(slot)
    If charVariable(char)=3 Or charOldVariable(char)=3 Then AddEvent(char,303) 
   EndIf
   ;career sabotage
   randy=Rnd(0,charAtt(char)+charHap(char))
   If randy=<5 And fed=gamFed(slot)
    If charVariable(char)=10 Or charOldVariable(char)=10 Then AddEvent(char,304) 
   EndIf
   ;bodily harm
   randy=Rnd(0,charAtt(char)+charHap(char))
   If randy=<10 And fed=gamFed(slot)
    If charInjured(char)>0 Or charOldInjured(char)>0 Then AddEvent(char,305) 
   EndIf
   ;drug pushing
   If charVariable(char)=1 Or charOldVariable(char)=1 Or charVariable(char)=2 Or charOldVariable(char)=2
    randy=Rnd(0,charAtt(char)+charHap(char))
    If randy=<10 And fed=gamFed(slot) And GetDate()=<47 And gamSchedule(slot,GetDate()+1)=>1 And gamSchedule(slot,GetDate()+1)=<5
     AddEvent(char,306) 
    EndIf
   EndIf
   ;bureaucracy
   randy=Rnd(0,charAtt(char)+charHap(char))
   If randy=<5 And fed=gamFed(slot)
    deprived=0
    If gamProd(slot,2)>0 And (charInjured(char)>0 Or charOldInjured(char)>0) Then deprived=1
    If gamProd(slot,3)>0 And (charVacant(char)>0 Or charOldVacant(char)>0) Then deprived=1
    If gamProd(slot,4)>0 And charTrainCourse(char)>0 And charWorked(char)=0 Then deprived=1
    If deprived=1 Then AddEvent(char,307)  
   EndIf
  EndIf
  ;CHECK NEW VALUES
  CheckNewValues(char)
 Next
 ;-------------------- CORPORATE ISSUES --------------------
 fedNewPop(fed)=fedPop(fed)
 fedNewRep(fed)=fedRep(fed)
 ;UNIVERSAL EVENTS (100-120)
 If fed<>gamFed(slot)
  ;buy talent
  randy=Rnd(0,fedSize(fed))
  If randy=<3 And fed=<6 And fedSize(fed)=<32 Then AddEvent(0,5) 
  ;new owner
  randy=Rnd(0,500)
  If randy=0 Or fedBooker(fed)=0 Or charFed(fedBooker(fed))<>fed Then AddEvent(0,100) 
  ;championship issues
  If fed=<6 And fedSize(fed)=>5
   randy=Rnd(0,GetValue(fedChampWorld(fed))/2)
   If randy=<1 Or fedChampWorld(fed)=0 Or charFed(fedChampWorld(fed))<>fed Then AddEvent(0,101) ;new world champ
   randy=Rnd(0,GetValue(fedChampInter(fed))/2)
   If randy=<1 Or fedChampInter(fed)=0 Or charFed(fedChampInter(fed))<>fed Then AddEvent(0,102) ;new inter champ
   chance=(GetValue(fedChampTag(fed,1))+GetValue(fedChampTag(fed,2)))/4
   randy=Rnd(0,chance)
   If randy=<1 Or fedChampTag(fed,1)=0 Or fedChampTag(fed,2)=0 Or charFed(fedChampTag(fed,1))<>fed Or charFed(fedChampTag(fed,2))<>fed
    If fed<>5 Then AddEvent(0,103) ;new tag champs
   EndIf
  EndIf
 EndIf
 ;status fluctuations
 If fed=<6
  randy=Rnd(0,10)
  If randy=<1 And fedChampWorld(fed)>0 And charPop(fedChampWorld(fed))<fedPop(fed) Then AddEvent(0,104) ;champ taints popularity
  If randy=2 And fedChampWorld(fed)>0 And charPop(fedChampWorld(fed))>fedPop(fed)+5 Then AddEvent(0,105) ;champ boosts popularity
  If fed<>gamFed(slot)
   randy=Rnd(0,100)
   If randy=1 And fedPop(fed)<90 Then AddEvent(0,106) ;major popularity boost
   If randy=2 And fedPop(fed)>60 Then AddEvent(0,107) ;major popularity decrease
   If randy=3 And fedRep(fed)<90 Then AddEvent(0,108) ;major reputation boost
   If randy=4 And fedRep(fed)>60 Then AddEvent(0,109) ;major reputation decrease
  EndIf
  If showRank(fed)>1 And showOldRank(fed)=1 Then AddEvent(0,110) ;lost chart spot
  If showRank(fed)=1 And showOldRank(fed)>1 Then AddEvent(0,111) ;gained chart spot
  If fed=fedLeader And fed<>fedOldLeader Then AddEvent(0,112) ;acknowledge new leader
 EndIf
 ;INTERNAL ISSUES (120+)
 If fed=gamFed(slot)
  ;business warnings (120-140)
  If fedChampWorld(fed)=0 Then AddEvent(0,120) ;need new world champ
  If fedChampInter(fed)=0 Then AddEvent(0,121) ;need new inter champ
  If fedChampTag(fed,1)=0 Or fedChampTag(fed,2)=0 Then AddEvent(0,122) ;need new tag champs
  If GetRatio(fed,0)=>GetRatio(fed,1)+5 Then AddEvent(0,123) ;too many faces
  If GetRatio(fed,1)=>GetRatio(fed,0)+5 Then AddEvent(0,124) ;too many heels
  If fedSize(fed)=<10 Then AddEvent(0,125) ;roster too small! 
  If gamEarn(slot)>0 And CountSalaries(fed)>gamEarn(slot) Then AddEvent(0,126) ;roster too expensive
  If gamEarn(slot)>0 And CountSalaries(fed)<gamEarn(slot) And CountSalaries(fed)+ProductionCosts()>gamEarn(slot)
   AddEvent(0,127) ;productions are too expensive 
  Else
   If fedBank(fed)>0 And gamBuild(slot)=<1 And CountProductions()<14 Then AddEvent(0,128) ;production crew going to waste
  EndIf
  If GetPotential(fed)<100
   If fedPop(fed)=>GetPotential(fed)-5 And fedPop(fed)<GetPotential(fed) Then AddEvent(0,129) ;approaching potential limit
   If fedPop(fed)=>GetPotential(fed) And GetPotential(fed)<100 Then AddEvent(0,130) ;reached potential limit
  EndIf
  ;production issues (140-160)
  If gamBuild(slot)>1 And fedBank(fed)<prodCost(gamBuild(slot)) Then AddEvent(0,140) ;failed production
  randy=Rnd(0,2)
  If randy=0 And gamBuild(slot)>1 Then AddEvent(0,141) ;delayed production
  If randy>0 And gamBuild(slot)>1 Then AddEvent(0,142) ;successful production
  randy=Rnd(0,150)
  If randy=>2 And randy=<15
   If gamProd(slot,randy)>0 Then AddEvent(0,141+randy) ;production expires (143-156)
  EndIf
  ;random events (160-180)
  randy=Rnd(0,100)
  If randy=1 And fedPop(fed)<90 Then AddEvent(0,160) ;popularity boost
  If randy=2 And fedPop(fed)>60 Then AddEvent(0,161) ;popularity decrease
  If randy=3 Then AddEvent(0,162) ;universal boost
  If randy=4 Then AddEvent(0,163) ;universal decrease
  ;corporate court cases (300+)
  courter=0
  For count=GetDate() To 48
   If gamSchedule(slot,count)=6 Then courter=1
  Next
  If courter=0 And GetDate()=<47
   randy=Rnd(0,fedRep(fed))
   If randy=0 And gamSchedule(slot,GetDate()+1)=>1 And gamSchedule(slot,GetDate()+1)=<5
    AddEvent(fedBooker(9),308) ;copycat injuries
   EndIf
   If randy=1 And CountProductions()>0 
    Repeat
     negChar=fedBooker(Rnd(1,6))
    Until negChar<>gamChar(slot)
    AddEvent(negChar,309) ;production rights
   EndIf
  EndIf
  ;schedule issues (180-200)
  randy=Rnd(0,50)
  If randy=0 And gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<2 Then AddEvent(0,180) ;last minute cancellation
  If randy=1 And GetDate()=<47 And gamSchedule(slot,GetDate()+1)=>1 And gamSchedule(slot,GetDate()+1)=<2 Then AddEvent(0,181) ;next day cancellation
  If randy=>2 And randy=<3 And GetDate()=<44 And gamSchedule(slot,GetDate()+4)=>1 And gamSchedule(slot,GetDate()+4)=<2 Then AddEvent(0,182) ;planned rest
  If gamSchedule(slot,GetDate()+1)=>2 And gamSchedule(slot,GetDate()+1)=<5 Then AddEvent(gamChar(slot),190) ;big show soon
  If gamSchedule(slot,GetDate())=>2 And gamSchedule(slot,GetDate())=<5 Then AddEvent(gamChar(slot),191) ;big show tonight
  If gamSchedule(slot,GetDate())=6 Then AddEvent(gamCourtChar(slot,GetDate()),192) ;court case today
  If gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<5 And GetDate()=<47
   If gamSchedule(slot,GetDate()+1)=<0 Or gamSchedule(slot,GetDate()+1)=6 Then AddEvent(gamChar(slot),193) ;nothing next week
  EndIf
  ;mission reminders (200+)
  If gamMission(slot)>0 Then AddEvent(gamChar(slot),200+gamMission(slot))
 EndIf
 ;check fed changes
 CheckFedLimits(fed)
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
  If char>0 And char<>gamChar(slot) Then ResetOldValues(char)
  eFoc(no_events)=10
  its=0
  ;CONTRACT ISSUES
  ;renew contract
  If event=1 
   GetNewContract(char)
   charNewAtt(char)=charNewAtt(char)+Rnd(-1,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   eFoc(no_events)=6 
  EndIf
  ;move elsewhere
  If event=2 
   Repeat
    newbie=Rnd(1,6)
   Until newbie<>fed And newbie<>gamFed(slot) And fedSize(newbie)<optFedLim
   Trade(char,newbie)
   GetNewContract(char)
   charNewAtt(char)=charNewAtt(char)+Rnd(-1,1)
   If charNewHap(char)<50 Then charNewHap(char)=50
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   eFoc(no_events)=6 
  EndIf
  ;released
  If event=3
   Trade(char,7)
   GetNewContract(char)
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),0,0)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,0)
   eFoc(no_events)=1 
  EndIf
  ;retired
  If event=4
   Trade(char,8)
   GetNewContract(char)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,0)
   eFoc(no_events)=6
  EndIf
  ;buy talent
  If event=5 
   Repeat
    its=its+1 : satisfied=1 : char=Rnd(1,no_chars)
    If charContract(char)=0 And fed<>8 And its<100 Then satisfied=0
    If charContract(char)>30 And its<100 Then satisfied=0
    If fedSize(charFed(char))<15 Then satisfied=0
    If charEvent(char)>0 Then satisfied=0
    If char=fedBooker(charFed(char)) Or DesignatedRef(char) Then satisfied=0
    If charFed(char)=gamFed(slot) Or charFed(char)=fed Or charFed(char)=9 Then satisfied=0
    If char=4 Or char=29 Or (char=>205 And char=<207) Then satisfied=0
   Until satisfied=1 Or its>1000
   eVariable(no_events)=charFed(char)
   Trade(char,fed)
   GetNewContract(char)
   charSalary(char)=charSalary(char)+(charSalary(char)/2)
   ResetNewValues(char)
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),100,1)
   charNewAtt(char)=charNewAtt(char)+Rnd(-1,1)
   If charNewHap(char)<50 Then charNewHap(char)=50
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,0)
   CheckNewValues(char)
   eChar(no_events)=char
   eFoc(no_events)=1 
  EndIf
  ;INTERNAL EVENTS
  ;arrived to work
  If event=15 
   charArrived(char)=1
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   eFoc(no_events)=6
  EndIf
  ;reaction to arrival
  If event=18 Or event=19
   If event=18 Then target=100 Else target=30
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),target,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),target,0)
   eFoc(no_events)=6
  EndIf
  ;reached peak
  If event=16
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,0)
   eFoc(no_events)=6 
  EndIf
  ;training is futile
  If event=17 
   charTrainCourse(char)=0
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,1)
   eFoc(no_events)=6 
  EndIf
  ;storm out of training 
  If event=30
   charVacant(char)=1 : charTrainCourse(char)=0
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,0)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),0,0) 
   eFoc(no_events)=6
  EndIf
  ;injury gets worse 
  If event=32
   charInjured(char)=charInjured(char)*2 
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,0)
   eFoc(no_events)=6
  EndIf
  ;injury gets better
  If event=33
   If charInjured(char)=<3 Then charInjured(char)=charInjured(char)-1
   If charInjured(char)=>4 Then charInjured(char)=charInjured(char)/2 
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,0)
   eFoc(no_events)=6
  EndIf
  ;feeling ill
  If event=34
   charNewHealth(char)=0
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,1)
   eFoc(no_events)=1
  EndIf
  ;feeling good
  If event=35
   charNewHealth(char)=100
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   eFoc(no_events)=1
  EndIf
  ;gain weight
  If event=36
   model=ModelType(char,1)
   If model=1 Then charModel(char,1)=4
   If model=2 Or model=3 Then charModel(char,1)=9
   If model=4 Then charModel(char,1)=11
   If model=5 Then charModel(char,1)=12
   If model=6 Then charModel(char,1)=13
   If model=8 Then charModel(char,1)=17
   charModel(char,2)=charModel(char,1)
   charModel(char,3)=charModel(char,1)
   charNewStr(char)=charNewStr(char)+PursueValue(charStr(char),100,0)
   charNewSkl(char)=charNewSkl(char)+PursueValue(charSkl(char),30,1)
   charNewAgl(char)=charNewAgl(char)+PursueValue(charAgl(char),30,0)
   charNewStam(char)=charNewStam(char)+PursueValue(charStam(char),30,1)
   charNewTough(char)=charNewTough(char)+PursueValue(charTough(char),100,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),30,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,1)  
   eFoc(no_events)=1 
  EndIf
  ;lose weight
  If event=37
   model=ModelType(char,1)
   If model=2 Or model=3 Then charModel(char,1)=1
   If model=4 Then charModel(char,1)=4
   If model=5 Then charModel(char,1)=9
   If model=6 Then charModel(char,1)=11
   If model=7 Then charModel(char,1)=12
   If model=9 Then charModel(char,1)=14
   charModel(char,2)=charModel(char,1)
   charModel(char,3)=charModel(char,1)
   charNewStr(char)=charNewStr(char)+PursueValue(charStr(char),30,0)
   charNewSkl(char)=charNewSkl(char)+PursueValue(charSkl(char),100,1)
   charNewAgl(char)=charNewAgl(char)+PursueValue(charAgl(char),100,0)
   charNewStam(char)=charNewStam(char)+PursueValue(charStam(char),100,1)
   charNewTough(char)=charNewTough(char)+PursueValue(charTough(char),30,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1) 
   eFoc(no_events)=1 
  EndIf
  ;gain height
  If event=38
   charHeight(char)=charHeight(char)+1
   charNewStr(char)=charNewStr(char)+PursueValue(charStr(char),100,1)
   charNewSkl(char)=charNewSkl(char)+PursueValue(charSkl(char),30,1)
   charNewAgl(char)=charNewAgl(char)+PursueValue(charAgl(char),30,1)
   charNewStam(char)=charNewAgl(char)+PursueValue(charStam(char),30,1)
   charNewTough(char)=charNewAgl(char)+PursueValue(charTough(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)  
   eFoc(no_events)=1 
  EndIf
  ;spontaneous stat improvements >>>>
  If event=>39 And event=<46
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),100,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   eFoc(no_events)=1
  EndIf
  If event=39 Then charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),100,0) ;popularity
  If event=40 Then charNewStr(char)=charNewStr(char)+PursueValue(charStr(char),100,0) ;strength
  If event=41 Then charNewSkl(char)=charNewSkl(char)+PursueValue(charSkl(char),100,0) ;skill
  If event=42 Then charNewAgl(char)=charNewAgl(char)+PursueValue(charAgl(char),100,0) ;agility
  If event=43 Then charNewStam(char)=charNewStam(char)+PursueValue(charStam(char),100,0) ;stamina
  If event=44 Then charNewTough(char)=charNewTough(char)+PursueValue(charTough(char),100,0) ;toughness
  If event=45 Then charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,0) ;attitude
  If event=46 Then charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,0) ;happiness
  ;spontaneous stat deterioration <<<<
  If event=>47 And event=<54
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),30,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),30,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,1)
   eFoc(no_events)=1
  EndIf
  If event=47 Then charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),30,0) ;popularity
  If event=48 Then charNewStr(char)=charNewStr(char)+PursueValue(charStr(char),30,0) ;strength
  If event=49 Then charNewSkl(char)=charNewSkl(char)+PursueValue(charSkl(char),30,0) ;skill
  If event=50 Then charNewAgl(char)=charNewAgl(char)+PursueValue(charAgl(char),30,0) ;agility
  If event=51 Then charNewStam(char)=charNewStam(char)+PursueValue(charStam(char),30,0) ;stamina
  If event=52 Then charNewTough(char)=charNewTough(char)+PursueValue(charTough(char),30,0) ;toughness
  If event=53 Then charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),30,0) ;attitude
  If event=54 Then charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,0) ;happiness
  ;failed to turn up
  If event=55
   charVacant(char)=1
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),30,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,0)
   eFoc(no_events)=6
  EndIf
  ;turn up drunk!
  If event=56
   charNewHealth(char)=0
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),30,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,0)
   eFoc(no_events)=1
  EndIf
  ;lack of exposure affects status
  If event=57
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),30,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,1)
   eFoc(no_events)=1
  EndIf
  ;unhappy about not being used
  If event=58
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),30,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,1)
   eFoc(no_events)=6
  EndIf
  ;become friends with enemy
  If event=59
   BecomeRealFriends(char,charRealEnemy(char),1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   eFoc(no_events)=6
  EndIf 
  ;fall out with friend
  If event=60
   BecomeRealEnemies(char,charRealFriend(char),1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),30,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,1)
   eFoc(no_events)=6
  EndIf
  ;internal friendship
  If event=61
   Repeat
    newbie=fedRoster(fed,Rnd(1,fedSize(fed)))
   Until newbie<>char And newbie<>gamChar(slot) And newbie<>charRealFriend(char)
   BecomeRealFriends(char,newbie,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   eFoc(no_events)=6
  EndIf 
  ;internal rivalry
  If event=62
   Repeat
    newbie=fedRoster(fed,Rnd(1,fedSize(fed)))
   Until newbie<>char And newbie<>gamChar(slot) And newbie<>charRealEnemy(char)
   BecomeRealEnemies(char,newbie,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),30,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,1)
   eFoc(no_events)=6
  EndIf
  ;external friendship
  If event=63
   Repeat
    newbie=Rnd(1,no_chars)
   Until charFed(newbie)=<8 And charFed(newbie)<>fed And newbie<>charRealFriend(char)
   BecomeRealFriends(char,newbie,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   eFoc(no_events)=6
  EndIf 
  ;external rivalry
  If event=64
   Repeat
    newbie=Rnd(1,no_chars)
   Until charFed(newbie)=<8 And charFed(newbie)<>fed And newbie<>charRealEnemy(char)
   BecomeRealEnemies(char,newbie,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),30,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,1)
   eFoc(no_events)=6
  EndIf
  ;rivals brawl
  If event=65
   charNewHealth(char)=0 : charHealth(charRealEnemy(char))=0
   charInjured(char)=1 : charInjured(charRealEnemy(char))=1
   charVacant(char)=0 : charVacant(charRealEnemy(char))=0
   charTrainCourse(char)=0 : charTrainCourse(charRealEnemy(char))=0
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),30,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,0)
   eFoc(no_events)=1
  EndIf 
  ;friendship boosts mood
  If event=66
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   eFoc(no_events)=6
  EndIf 
  ;relationship affects status
  If event=67 Or event=68
   If event=67 Then target=100 Else target=30
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),target,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),target,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),target,1)
   eFoc(no_events)=1
  EndIf
  ;feud expires
  If event=69
   eVariable(no_events)=charEnemy(char)
   If charEnemy(charEnemy(char))=char Then charEnemy(charEnemy(char))=0
   charEnemy(char)=0
  EndIf
  ;not accepted as face/heel
  If event=70 Or event=71
   If event=70 Then charHeel(char)=1 : target=30
   If event=71 Then charHeel(char)=0 : target=100
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),target,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),target,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),target,1)
   eFoc(no_events)=1
  EndIf
  ;exposed as drug user
  If event=73
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),30,0)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),30,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,0)
   charVacant(char)=2
   eFoc(no_events)=1 
  EndIf
  ;arrested
  If event=74
   charVacant(char)=4
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),30,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),30,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,0)
   eFoc(no_events)=1
  EndIf
  ;UNIVERSAL EVENTS
  ;stripped of title
  If event=>80 And event=<82
   If event=80 Then fedChampWorld(fed)=0
   If event=81 Then fedChampInter(fed)=0
   If event=82 Then fedChampTag(fed,1)=0 : fedChampTag(fed,2)=0
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),30,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),30,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,0)
   eFoc(no_events)=1 
  EndIf
  ;minor injury
  If event=90 Or event=31 Or event=72
   charInjured(char)=Rnd(2,5) : charNewHealth(char)=0
   If fed=gamFed(slot) And gamProd(slot,2)>0 Then charInjured(char)=Rnd(1,4)
   If event=31 Then limit=1 Else limit=0
   charNewStr(char)=charNewStr(char)+PursueValue(charStr(char),30,limit)
   charNewSkl(char)=charNewSkl(char)+PursueValue(charSkl(char),30,limit)
   charNewAgl(char)=charNewAgl(char)+PursueValue(charAgl(char),30,limit)
   charNewStam(char)=charNewStam(char)+PursueValue(charStam(char),30,limit)
   charNewTough(char)=charNewTough(char)+PursueValue(charTough(char),30,limit)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,limit)
   charVacant(char)=0 : charTrainCourse(char)=0
   eFoc(no_events)=1 
  EndIf
  ;serious injury
  If event=91
   charInjured(char)=Rnd(4,10) : charNewHealth(char)=0
   If fed=gamFed(slot) And gamProd(slot,2)>0 Then charInjured(char)=Rnd(2,8)
   charNewStr(char)=charNewStr(char)+(PursueValue(charStr(char),30,0)*2)
   charNewSkl(char)=charNewSkl(char)+(PursueValue(charSkl(char),30,0)*2)
   charNewAgl(char)=charNewAgl(char)+(PursueValue(charAgl(char),30,0)*2)
   charNewStam(char)=charNewStam(char)+(PursueValue(charStam(char),30,0)*2)
   charNewTough(char)=charNewTough(char)+(PursueValue(charTough(char),30,0)*2)
   charNewHap(char)=charNewHap(char)+(PursueValue(charHap(char),30,0)*2)
   charVacant(char)=0 : charTrainCourse(char)=0
   eFoc(no_events)=1 
  EndIf
  ;crippled
  If event=92 
   charInjured(char)=Rnd(6,16) : charNewHealth(char)=0
   If fed=gamFed(slot) And gamProd(slot,2)>0 Then charInjured(char)=Rnd(3,12)
   charNewStr(char)=30 : charNewSkl(char)=30 : charNewAgl(char)=30
   charNewStam(char)=30 : charNewTough(char)=30
   charNewHap(char)=charHap(char)/2
   charVacant(char)=0 : charTrainCourse(char)=0
   eFoc(no_events)=1 
  EndIf
  ;dead
  If event=>93 And event=<96 
   charVacant(char)=0 : charTrainCourse(char)=0 
   Trade(char,9)
   If fed=<6 And charFed(gamChar(slot))=<6 And gamSchedule(slot,GetDate())=<2
    gamSchedule(slot,GetDate())=3 
   EndIf
  EndIf
  ;CORPORATE ISSUES
  ;new booker
  If event=100 
   Repeat
    char=fedRoster(fed,Rnd(1,fedSize(fed)))
   Until CharBusy(char)=0 And DesignatedRef(char)=0 And char<>fedBooker(fed) And TitleHolder(char,0)=0
   fedBooker(fed)=char : eChar(no_events)=char
   GetNewContract(char)
   If fed=charFed(gamChar(slot)) Then gamMission(slot)=0
  EndIf
  ;new world champ
  If event=101 
   level=90
   Repeat
    its=its+1 : satisfied=1
    char=fedRoster(fed,Rnd(1,fedSize(fed)))
    If charPop(char)<level Then satisfied=0 
    If TitleHolder(char,0)>0 Or charInjured(char)>0 Then satisfied=0
    If CharBusy(char)>0 Or DesignatedRef(char) Then satisfied=0
    If its>100 Then level=level-10 : its=0 
   Until satisfied=1 
   fedChampWorld(fed)=char
   ClockChampion(char)
   ResetNewValues(char)
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),100,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)  
   CheckNewValues(char)
   eChar(no_events)=char
   eFoc(no_events)=1 
  EndIf
  ;new inter champ
  If event=102 
   Repeat
    char=fedRoster(fed,Rnd(1,fedSize(fed)))
   Until CharBusy(char)=0 And DesignatedRef(char)=0 And TitleHolder(char,0)=0 And charInjured(char)=0
   fedChampInter(fed)=char : eChar(no_events)=char
   ResetNewValues(char)
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),100,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   CheckNewValues(char) 
   eFoc(no_events)=1 
  EndIf
  ;new tag champs
  If event=103 
   Repeat
    char=fedRoster(fed,Rnd(1,fedSize(fed)))
    partner=fedRoster(fed,Rnd(1,fedSize(fed)))
    If charFriend(char)>0 Then partner=charFriend(char) 
   Until char<>partner And CharBusy(char)=0 And CharBusy(partner)=0 And DesignatedRef(char)=0 And DesignatedRef(partner)=0 And TitleHolder(char,0)=0 And TitleHolder(partner,0)=0 And charInjured(char)=0 And charInjured(partner)=0
   fedChampTag(fed,1)=char : fedChampTag(fed,2)=partner
   BecomeTeam(char,partner) 
   eChar(no_events)=char 
   ResetNewValues(char)
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),100,1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),100,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),100,1)
   CheckNewValues(char)
   eFoc(no_events)=1
  EndIf
  ;external status changes
  If event=104 Then fedNewPop(fed)=fedNewPop(fed)-1 : eFoc(no_events)=1 ;champ taints popularity
  If event=105 Then fedNewPop(fed)=fedNewPop(fed)+1 : eFoc(no_events)=1 ;champ boosts popularity
  ;fed gets more popular
  If event=106 Or event=160 
   For count=1 To fedSize(fed)
    charPop(fedRoster(fed,count))=charPop(fedRoster(fed,count))+1
    charHap(fedRoster(fed,count))=charHap(fedRoster(fed,count))+1
   Next
   If fed=gamFed(slot) Then fedNewPop(fed)=fedNewPop(fed)+1 : fedNewRep(fed)=fedNewRep(fed)+1
   If fed<>gamFed(slot) Then fedNewPop(fed)=fedNewPop(fed)+PursueValue(fedPop(fed),100,0)
   eFoc(no_events)=1
  EndIf
  ;fed gets less popular
  If event=107 Or event=161 
   For count=1 To fedSize(fed)
    charPop(fedRoster(fed,count))=charPop(fedRoster(fed,count))-1
    charHap(fedRoster(fed,count))=charHap(fedRoster(fed,count))-1
   Next
   If fed=gamFed(slot) Then fedNewPop(fed)=fedNewPop(fed)-1 : fedNewRep(fed)=fedNewRep(fed)-1
   If fed<>gamFed(slot) Then fedNewPop(fed)=fedNewPop(fed)+PursueValue(fedPop(fed),30,0)
   eFoc(no_events)=1
  EndIf
  ;reputation changes
  If event=108 Then fedNewRep(fed)=fedNewRep(fed)+PursueValue(fedRep(fed),100,0) : eFoc(no_events)=1 ;reputation increase
  If event=109 Then fedNewRep(fed)=fedNewRep(fed)+PursueValue(fedRep(fed),50,0) : eFoc(no_events)=1 ;reputation decrease
  ;become #1 show
  If event=111
   fedLocked(fed)=0
   fedNewPop(fed)=fedNewPop(fed)+1 
   fedNewRep(fed)=fedNewRep(fed)+1 
   eFoc(no_events)=1
  EndIf
  ;leading wrestling show
  If event=112
   fedNewPop(fed)=fedNewPop(fed)+1 
   fedNewRep(fed)=fedNewRep(fed)+1 
   eVariable(no_events)=fedOldLeader
   eFoc(no_events)=1
  EndIf
  ;PRODUCTIONS
  ;failed production
  If event=140 
   eVariable(no_events)=gamBuild(slot)
   gamBuild(slot)=1
  EndIf
  ;successful production
  If event=142
   gamProd(slot,gamBuild(slot))=1
   eVariable(no_events)=gamBuild(slot) 
   gamBuild(slot)=1
  EndIf
  ;production expires
  If event=>143 And event=<156 Then gamProd(slot,event-141)=0
  ;industry gets more popular
  If event=162 
   For count=1 To no_chars
    If charFed(count)=<7 Then charPop(count)=charPop(count)+1 : charHap(count)=charHap(count)+1
   Next
   For count=1 To 6
    If count<>gamFed(slot) Then fedPop(count)=fedPop(count)+1 : fedRep(count)=fedRep(count)+1
   Next
   If fed=gamFed(slot) Then fedNewPop(fed)=fedNewPop(fed)+1 : fedNewRep(fed)=fedNewRep(fed)+1
   eFoc(no_events)=1
  EndIf
  ;industry gets less popular
  If event=163 
   For count=1 To no_chars
    If charFed(count)=<7 Then charPop(count)=charPop(count)-1 : charHap(count)=charHap(count)-1
   Next
   For count=1 To 6
    If count<>gamFed(slot) Then fedPop(count)=fedPop(count)-1 : fedRep(count)=fedRep(count)-1
   Next
   If fed=gamFed(slot) Then fedNewPop(fed)=fedNewPop(fed)-1 : fedNewRep(fed)=fedNewRep(fed)-1
   eFoc(no_events)=1
  EndIf
  ;scheduling issues
  If event=180 Then gamSchedule(slot,GetDate())=0 ;last minute cancellation
  If event=181 Then gamSchedule(slot,GetDate()+1)=0 ;next day cancellation
  If event=182 Then gamSchedule(slot,GetDate()+4)=0 ;planned break
  ;COURT CASES
  If event=>301
   dater=0
   For count=(GetDate()+1) To 48
    If dater=0
     If gamSchedule(slot,count)=<2 Then dater=count
    EndIf
   Next
   If dater=0 Then dater=GetDate()+1
   gamSchedule(slot,dater)=6
   gamCourtChar(slot,dater)=char
   gamCourtTopic(slot,dater)=event-300
   BecomeRealEnemies(char,gamChar(slot),1)
   charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),30,0)
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,0)
   eFoc(no_events)=6
  EndIf
 EndIf
End Function

;----------------------------------------------------------------------
;/////////////////////// 18. NEWS PROCESS /////////////////////////////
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
	 ;alter states
	 If eChar(cyc)>0 Then AlterStats(eChar(cyc)) Else AlterFedStats(fed)
	 ;browse events
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  If keytim=0
	   If foc=10 Then cyc=cyc+1 : foc=eFoc(cyc) : keytim=10 : PlaySound sMenuBrowse : gotim=-10
	   If cyc>no_events Then cyc=no_events : foc=10 : go=1
	  Else
	   If foc<10 And keytim>1 Then keytim=1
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
 DrawImage gFed(fed),rX#(400),rY#(65)  
 ;show profiles
 char=eChar(cyc)
 If char>0 
  If gotim>25 Then HighlightStats()
  If gotim>10 Then DrawProfile(char,-1,-1)
 EndIf
 If char=0 
  If gotim>25 Then HighlightFedStats()
  If gotim>10 Then DrawFedProfile(fed,-1,-1)
 EndIf
 ;get context
 g=GetGender(char)
 ;CONSTRUCT NEWSPAPER
 If gotim>0
  ;mock-up
  x=rX#(400) : y=rY#(370)
  DrawImage gNewspaper,x,y
  SetFont font(0) : Color 110,110,110
  Text x-268,y-107,"The Nation's #1 Newspaper",0,1
  Text x+40,y-107,textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot),1,1
  Text x+235,y-107,"50 Cents",0,1
  ;contract issues
  SetFont fontNews(2) : Color 0,0,0
  If eEvent(cyc)=-1
   headline$="CALM BEFORE THE STORM"
   Text x+5,y+150,fedName$(fed)+" have nothing to report...",1,1
  EndIf
  If eEvent(cyc)=1
   headline$="THE SAGA CONTINUES"
   Text x+5,y+138,charName$(char)+" has renewed "+Lower$(His$(g))+" contract with "+fedName$(fed)+".",1,1
   Text x+5,y+166,He$(g)+"'ll remain on the roster for the next "+charContract(char)+" weeks...",1,1
  EndIf
  If eEvent(cyc)=2
   headline$="MOVING ON"
   Text x+5,y+138,charName$(char)+" has left "+fedName$(fed),1,1
   Text x+5,y+166,"to pursue a career at "+fedName$(charFed(char))+"...",1,1
  EndIf
  If eEvent(cyc)=3
   headline$="BACK TO BASICS"
   Text x+5,y+138,charName$(char)+" has been released from "+fedName$(fed)+".",1,1
   Text x+5,y+166,He$(g)+"'ll have to find permanent work elsewhere...",1,1
  EndIf
  If eEvent(cyc)=4
   headline$="END OF THE ROAD"
   Text x+5,y+138,"At the age of "+charAge(char)+", "+charName$(char)+" has retired from",1,1
   Text x+5,y+166,"the wrestling business to pursue other ambitions...",1,1
  EndIf
  If eEvent(cyc)=5
   headline$="HOT PROPERTY"
   Text x+5,y+138,fedName$(fed)+" have bought "+charName$(char)+" from",1,1
   Text x+5,y+166,fedName$(eVariable(cyc))+" and signed "+Him$(g)+" to a major deal...",1,1
  EndIf
  ;urgent career issues
  If eEvent(cyc)=10
   headline$="HAPPY NEW YEAR!"
   If eCharged(cyc)=0 Then PlaySound sCrowd(4) : eCharged(cyc)=1
   Text x+5,y+138,"A new year is upon us! You are now "+charAge(char)+" years old,",1,1
   Text x+5,y+166,"and have been in the business for "+gamExperience(slot)+" weeks...",1,1
  EndIf
  If eEvent(cyc)=11
   headline$="THE END IS NEAR"
   Text x+5,y+138,charName$(char)+"'s contract expires next week!",1,1
   Text x+5,y+166,"Consider "+Lower$(His$(g))+" future with the promotion...",1,1
  EndIf
  If eEvent(cyc)=12
   headline$="JUDGMENT DAY"
   Text x+5,y+138,charName$(char)+" is working without a contract!",1,1
   Text x+5,y+166,He$(g)+" could disappear from the roster at any time...",1,1
  EndIf
  If eEvent(cyc)=13
   headline$="ROAD TO RECOVERY"
   Text x+5,y+138,charName$(char)+" has recovered from "+Lower$(His$(g))+" injury",1,1
   Text x+5,y+166,"and can now return to active competition...",1,1
  EndIf
  If eEvent(cyc)=14
   headline$="BACK TO BUSINESS"
   Text x+5,y+138,charName$(char)+" has returned from "+Lower$(His$(g))+" absence",1,1
   Text x+5,y+166,"and can now return to active competition...",1,1
  EndIf
  If eEvent(cyc)=15
   headline$="NEW ARRIVAL"
   Text x+5,y+138,charName$(char)+" has arrived to work",1,1
   Text x+5,y+166,"for "+fedName$(fed)+"!",1,1
  EndIf
  If eEvent(cyc)=16
   headline$="OVER THE HILL"
   Text x+5,y+138,"At the age of "+charAge(char)+", "+charName$(char)+" has reached",1,1
   Text x+5,y+166,Lower$(His$(g))+" physical peak. "+He$(g)+"'s as good as "+Lower$(He$(g))+"'ll ever be...",1,1
  EndIf
  If eEvent(cyc)=17
   headline$="OVER THE HILL"
   Text x+5,y+138,"At the age of "+charAge(char)+", "+charName$(char)+"'s training",1,1
   Text x+5,y+166,"regime is futile! "+He$(g)+"'s as good as "+Lower$(He$(g))+"'ll ever be...",1,1
  EndIf
  If eEvent(cyc)=18
   headline$="FRIENDS REUNITED"
   Text x+5,y+138,charName$(char)+" was pleased to see that",1,1
   Text x+5,y+166,charName$(charRealFriend(char))+" has joined the roster!",1,1
   DrawImage charPhoto(charRealFriend(char)),x+90,y+28
  EndIf
  If eEvent(cyc)=19
   headline$="TOO CLOSE FOR COMFORT"
   Text x+5,y+138,charName$(char)+" was upset to discover that",1,1
   Text x+5,y+166,charName$(charRealEnemy(char))+" has joined the roster!",1,1
   DrawImage charPhoto(charRealEnemy(char)),x+90,y+28
  EndIf
  If eEvent(cyc)=20
   headline$="PAPER CHAMPION"
   Text x+5,y+138,"The World title is wasted on "+charName$(char),1,1
   Text x+5,y+166,"while "+Lower$(He$(g))+"'s unavailable to defend it!",1,1
  EndIf
  If eEvent(cyc)=21
   headline$="PAPER CHAMPION"
   Text x+5,y+138,"The Inter title is wasted on "+charName$(char),1,1
   Text x+5,y+166,"while "+Lower$(He$(g))+"'s unavailable to defend it!",1,1
  EndIf
  If eEvent(cyc)=22
   headline$="PAPER CHAMPIONS"
   Text x+5,y+138,"The Tag titles are wasted on "+charName$(char)+"'s",1,1
   Text x+5,y+166,"team while they're unavailable to defend them!",1,1
  EndIf
  ;random career issues
  If eEvent(cyc)=30
   headline$="REBEL WITHOUT A CAUSE"
   Text x+5,y+138,charName$(char)+" resents being asked to train",1,1
   Text x+5,y+166,"and has decided to spend "+Lower$(His$(g))+" time at home!",1,1
  EndIf
  If eEvent(cyc)=31
   headline$="NO PAIN, NO GAIN"
   Text x+5,y+138,charName$(char)+" incurred an injury while training",1,1
   Text x+5,y+166,"and will be out of action until "+Lower$(He$(g))+" recovers...",1,1
  EndIf
  If eEvent(cyc)=32
   headline$="HEALTH COMPLICATIONS"
   Text x+5,y+138,charName$(char)+"'s injury seems to have worsened,",1,1
   Text x+5,y+166,"and will now take "+charInjured(char)+" weeks to treat...",1,1
  EndIf
  If eEvent(cyc)=33
   headline$="MIRACLE RECOVERY!"
   Text x+5,y+138,charName$(char)+"'s injury isn't as bad as first",1,1
   If charInjured(char)=<1 Then Text x+5,y+166,"thought, and should heal by next week!",1,1
   If charInjured(char)=>2 Then Text x+5,y+166,"thought, and should heal in just "+charInjured(char)+" weeks!",1,1
  EndIf
  If eEvent(cyc)=34
   headline$="HEALTH SCARE"
   Text x+5,y+138,charName$(char)+"'s health has been sapped",1,1
   Text x+5,y+166,"by the symptoms of a mild illness...",1,1
  EndIf
  If eEvent(cyc)=35
   headline$="FIGHTING FIT"
   Text x+5,y+138,charName$(char)+" seems to be feeling great",1,1
   Text x+5,y+166,"today and is in perfect health!",1,1
  EndIf
  If eEvent(cyc)=36
   headline$="LARGER THAN LIFE"
   Text x+5,y+138,charName$(char)+" seems to have gained weight!",1,1
   Text x+5,y+166,"The changes may affect "+Lower$(His$(g))+" wrestling style...",1,1
  EndIf
  If eEvent(cyc)=37
   headline$="SHEDDING THE POUNDS"
   Text x+5,y+138,charName$(char)+" seems to have lost weight!",1,1
   Text x+5,y+166,"The changes may affect "+Lower$(His$(g))+" wrestling style...",1,1
  EndIf
  If eEvent(cyc)=38
   headline$="GROWING PAINS"
   Text x+5,y+138,charName$(char)+" seems to have grown in height!",1,1
   Text x+5,y+166,"The "+charAge(char)+" year old now stands at "+GetHeight$(charHeight(char))+"...",1,1
  EndIf
  If eEvent(cyc)=39
   headline$="RISING STAR"
   Text x+5,y+138,charName$(char)+"'s profile has been raised",1,1
   Text x+5,y+166,"by some positive publicity in the press!",1,1
  EndIf
  If eEvent(cyc)=40
   headline$="MOUNTAIN OF MUSCLE"
   Text x+5,y+138,charName$(char)+"'s strength seems to",1,1
   Text x+5,y+166,"have improved in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=41
   headline$="MAN OF 1'000 HOLDS"
   Text x+5,y+138,charName$(char)+"'s wrestling skills seem",1,1
   Text x+5,y+166,"to have improved in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=42
   headline$="FANCY FOOTWORK"
   Text x+5,y+138,charName$(char)+"'s agility seems to",1,1
   Text x+5,y+166,"have improved in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=43
   headline$="MARATHON MAN"
   Text x+5,y+138,charName$(char)+"'s stamina seems to",1,1
   Text x+5,y+166,"have improved in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=44
   headline$="IRON MAN"
   Text x+5,y+138,charName$(char)+"'s toughness seems to",1,1
   Text x+5,y+166,"have improved in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=45
   headline$="EMPLOYEE OF THE MONTH"
   Text x+5,y+138,charName$(char)+" has vowed to put more",1,1
   Text x+5,y+166,"effort into "+Lower$(His$(g))+" wrestling career!",1,1
  EndIf
  If eEvent(cyc)=46
   headline$="JOB SATISFACTION"
   Text x+5,y+138,charName$(char)+" has been enjoying",1,1
   Text x+5,y+166,"working for "+fedName$(fed)+"!",1,1
  EndIf
  If eEvent(cyc)=47
   headline$="FADING STAR"
   Text x+5,y+138,charName$(char)+"'s profile has suffered",1,1
   Text x+5,y+166,"from some negative publicity in the press...",1,1
  EndIf
  If eEvent(cyc)=48
   headline$="PENCIL NECK GEEK"
   Text x+5,y+138,charName$(char)+"'s strength seems to",1,1
   Text x+5,y+166,"have deteriorated in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=49
   headline$="SLIPPERY FINGERS"
   Text x+5,y+138,charName$(char)+"'s wrestling skills seem",1,1
   Text x+5,y+166,"to have deteriorated in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=50
   headline$="TWO LEFT FEET"
   Text x+5,y+138,charName$(char)+"'s agility seems to",1,1
   Text x+5,y+166,"have deteriorated in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=51
   headline$="COACH POTATO"
   Text x+5,y+138,charName$(char)+"'s stamina seems to",1,1
   Text x+5,y+166,"have deteriorated in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=52
   headline$="HANDLE WITH CARE"
   Text x+5,y+138,charName$(char)+"'s toughness seems to",1,1
   Text x+5,y+166,"have deteriorated in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=53
   headline$="PROBLEM CHILD"
   Text x+5,y+138,charName$(char)+"'s attitude seems to",1,1
   Text x+5,y+166,"have deteriorated in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=54
   headline$="MISERY GUTS"
   Text x+5,y+138,charName$(char)+" has grown tired of",1,1
   Text x+5,y+166,"working for "+fedName$(fed)+"...",1,1
  EndIf
  If eEvent(cyc)=55
   headline$="MISSING IN ACTION"
   Text x+5,y+138,charName$(char)+" has failed to turn up at the arena!",1,1
   Text x+5,y+166,He$(g)+" won't be available for tonight's show...",1,1
  EndIf 
  If eEvent(cyc)=56
   headline$="UNDER THE INFLUENCE"
   Text x+5,y+138,charName$(char)+" seems to have turned up drunk!",1,1
   Text x+5,y+166,He$(g)+"'s in no state to perform...",1,1
  EndIf 
  If eEvent(cyc)=57
   headline$="KEEPING UP APPEARANCES"
   Text x+5,y+138,charName$(char)+"'s profile has suffered due",1,1
   Text x+5,y+166,"to a lack of exposure in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=58
   headline$="OUT OF THE LOOP"
   Text x+5,y+138,charName$(char)+" is a little upset that",1,1
   Text x+5,y+166,Lower$(He$(g))+" wasn't used on last week's show...",1,1
  EndIf
  If eEvent(cyc)=59
   headline$="PEACE TALKS"
   Text x+5,y+138,charName$(char)+" has made peace with "+charName$(charRealFriend(char))+"!",1,1
   Text x+5,y+166,"The former rivals are now good friends...",1,1
   DrawImage charPhoto(charRealFriend(char)),x+90,y+28
  EndIf
  If eEvent(cyc)=60
   headline$="BREAK UP"
   Text x+5,y+138,charName$(char)+" has fallen out with "+charName$(charRealEnemy(char))+"!",1,1
   Text x+5,y+166,"The former friends are now bitter rivals...",1,1
   DrawImage charPhoto(charRealEnemy(char)),x+90,y+28
  EndIf
  If eEvent(cyc)=61
   headline$="HAPPY FAMILIES"
   Text x+5,y+138,"Behind the scenes, "+charName$(char)+" has become",1,1
   Text x+5,y+166,"good friends with "+charName$(charRealFriend(char))+"...",1,1
   DrawImage charPhoto(charRealFriend(char)),x+90,y+28
  EndIf
  If eEvent(cyc)=62
   headline$="TROUBLE IN PARADISE"
   Text x+5,y+138,"Behind the scenes, "+charName$(char)+" has developed",1,1
   Text x+5,y+166,"a heated rivalry with "+charName$(charRealEnemy(char))+"!",1,1
   DrawImage charPhoto(charRealEnemy(char)),x+90,y+28
  EndIf 
  If eEvent(cyc)=63
   headline$="MUTUAL ADMIRATION"
   Text x+5,y+138,charName$(char)+" has developed a good relationship",1,1
   Text x+5,y+166,"with "+charName$(charRealFriend(char))+" of "+fedName$(charFed(charRealFriend(char)))+"...",1,1
   DrawImage charPhoto(charRealFriend(char)),x+90,y+28
  EndIf
  If eEvent(cyc)=64
   headline$="WAR OF WORDS"
   Text x+5,y+138,charName$(char)+" has developed a heated rivalry",1,1
   Text x+5,y+166,"with "+charName$(charRealEnemy(char))+" of "+fedName$(charFed(charRealEnemy(char)))+"!",1,1
   DrawImage charPhoto(charRealEnemy(char)),x+90,y+28
  EndIf
  If eEvent(cyc)=65
   ChannelPitch chTheme,40000
   headline$="BOILING POINT"
   Text x+5,y+138,charName$(char)+" came to blows with "+charName$(charRealEnemy(char))+" backstage!",1,1
   Text x+5,y+166,"The altercation has left both wrestlers with injuries...",1,1
   DrawImage charPhoto(charRealEnemy(char)),x+90,y+28
  EndIf 
  If eEvent(cyc)=66
   headline$="GOOD COMPANY"
   Text x+5,y+138,charName$(char)+"'s friendship with "+charName$(charRealFriend(char)),1,1
   Text x+5,y+166,"is having a positive effect on "+Lower$(His$(g))+" mood!",1,1
   DrawImage charPhoto(charRealFriend(char)),x+90,y+28
  EndIf
  If eEvent(cyc)=67
   headline$="GOOD COMPANY"
   Text x+5,y+138,charName$(char)+"'s profile has benefited from",1,1
   Text x+5,y+166,"being associated with "+charName$(charFriend(char))+"!",1,1
   DrawImage charPhoto(charFriend(char)),x+90,y+28
  EndIf
  If eEvent(cyc)=68
   headline$="BAD COMPANY"
   Text x+5,y+138,charName$(char)+"'s popularity has suffered from",1,1
   Text x+5,y+166,"being associated with "+charName$(charFriend(char))+"...",1,1
   DrawImage charPhoto(charFriend(char)),x+90,y+28
  EndIf
  If eEvent(cyc)=69
   headline$="OUT OF STEAM"
   Text x+5,y+138,charName$(char)+"'s feud with "+charName$(eVariable(cyc)),1,1
   Text x+5,y+166,"seems to have lost momentum...",1,1
   DrawImage charPhoto(eVariable(cyc)),x+90,y+28
  EndIf
  If eEvent(cyc)=70
   headline$="IDENTITY CRISIS"
   Text x+5,y+138,"The fans insist on treating "+charName$(char),1,1
   Text x+5,y+166,"as a Heel despite "+Lower$(His$(g))+" attempts to play Face!",1,1
  EndIf
  If eEvent(cyc)=71
   headline$="IDENTITY CRISIS"
   Text x+5,y+138,"The fans insist on treating "+charName$(char),1,1
   Text x+5,y+166,"as a Face despite "+Lower$(His$(g))+" attempts to play Heel!",1,1
  EndIf
  If eEvent(cyc)=72
   ChannelPitch chTheme,40000
   headline$="THE DRUGS DON'T WORK"
   Text x+5,y+125,charName$(char)+" has suffered an adverse",1,1
   Text x+5,y+150,"reaction to the drugs "+Lower$(He$(g))+" was prescribed!",1,1
   Text x+5,y+175,He$(g)+"'ll be in rehab for the next "+charInjured(char)+" weeks...",1,1
  EndIf
  If eEvent(cyc)=73
   ChannelPitch chTheme,40000
   headline$="THE DRUGS DON'T WORK"
   Text x+5,y+125,charName$(char)+" has been exposed as a drug user!",1,1
   Text x+5,y+150,"The scandal has damaged "+Lower$(His$(g))+" reputation, and "+Lower$(He$(g))+"'ll",1,1
   Text x+5,y+175,"be suspended from performing until further notice...",1,1
  EndIf
  If eEvent(cyc)=74
   ChannelPitch chTheme,40000
   headline$="CRIME DOESN'T PAY"
   Text x+5,y+125,charName$(char)+" has been arrested for links",1,1
   Text x+5,y+150,"to organized crime! "+He$(g)+"'ll be kept behind bars",1,1
   Text x+5,y+175,"pending a police investigation...",1,1
  EndIf
  ;universal events
  If eEvent(cyc)=80
   headline$="WORLD CHAMP STRIPPED"
   Text x+5,y+138,charName$(char)+" has been stripped of the World",1,1
   Text x+5,y+166,"Championship due to being unable to defend it...",1,1
  EndIf
  If eEvent(cyc)=81
   headline$="INTER CHAMP STRIPPED"
   Text x+5,y+138,charName$(char)+" has been stripped of the Inter",1,1
   Text x+5,y+166,"Championship due to being unable to defend it...",1,1
  EndIf
  If eEvent(cyc)=82
   headline$="TAG CHAMPS STRIPPED"
   Text x+5,y+138,charName$(char)+"'s team have been stripped of the Tag",1,1
   Text x+5,y+166,"Championships due to being unable to defend them...",1,1
   DrawImage charPhoto(charFriend(char)),x+90,y+28
  EndIf
  ;health issues
  If eEvent(cyc)=90 And fed=gamFed(slot)
   headline$="RISKY BUSINESS"
   Text x+5,y+138,charName$(char)+" has been involved in a minor",1,1
   Text x+5,y+166,"accident, and will be out of action for "+charInjured(char)+" weeks...",1,1
  EndIf
  If eEvent(cyc)=91 And fed=gamFed(slot)
   headline$="RISKY BUSINESS"
   ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" has been involved in a serious",1,1
   Text x+5,y+150,"accident, and will be out of action for the next "+charInjured(char)+" weeks!",1,1
   Text x+5,y+175,"Even then, "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
  EndIf
  If eEvent(cyc)=92 And fed=gamFed(slot)
   headline$="CASUALTY OF WAR"
   ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" has been involved in an extremely",1,1
   Text x+5,y+150,"serious accident, which could leave "+Him$(g)+" paralysed!",1,1
   Text x+5,y+175,His$(g)+" wrestling career is almost certainly over...",1,1
  EndIf
  If eEvent(cyc)=93 And fed=gamFed(slot)
   headline$="RING OF DEATH"
   ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" has been involved in an extremely",1,1
   Text x+5,y+150,"serious accident, which left "+Him$(g)+" fighting for "+Lower$(His$(g))+" life!",1,1
   Text x+5,y+175,charName$(char)+" has died as a result of "+Lower$(His$(g))+" injuries. "+He$(g)+" was "+charAge(char)+"...",1,1
  EndIf
  If eEvent(cyc)=90 And fed<>gamFed(slot)
   headline$="RISKY BUSINESS"
   Text x+5,y+138,charName$(char)+" incurred a slight injury in a recent",1,1
   Text x+5,y+166,"match, and will be out of action for "+charInjured(char)+" weeks...",1,1
  EndIf
  If eEvent(cyc)=91 And fed<>gamFed(slot)
   headline$="RISKY BUSINESS"
   ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" sustained a serious injury in a recent",1,1
   Text x+5,y+150,"match, and will be out of action for the next "+charInjured(char)+" weeks.",1,1
   Text x+5,y+175,"Even then, "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
  EndIf
  If eEvent(cyc)=92 And fed<>gamFed(slot)
   headline$="CASUALTY OF WAR"
   ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" sustained a serious injury in a recent match.",1,1
   Text x+5,y+150,He$(g)+" was rushed to hospital, where it's feared "+Lower$(He$(g))+" may be paralysed!",1,1
   Text x+5,y+175,His$(g)+" wrestling career is almost certainly over...",1,1
  EndIf
  If eEvent(cyc)=93 And fed<>gamFed(slot)
   headline$="RING OF DEATH"
   ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" sustained a serious injury in a recent match.",1,1
   Text x+5,y+150,"Despite their best efforts, medics were not able to resuscitate "+Lower$(Him$(g))+".",1,1
   Text x+5,y+175,charName$(char)+" has died as a result of "+Lower$(His$(g))+" injuries. "+He$(g)+" was "+charAge(char)+"...",1,1
  EndIf
  If eEvent(cyc)=94
   headline$="LEGEND PASSES AWAY"
   ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" was found dead at "+Lower$(His$(g))+" home last night.",1,1
   Text x+5,y+150,"At the age of "+charAge(char)+", "+Lower$(He$(g))+" reportedly died of natural causes.",1,1
   Text x+5,y+175,His$(g)+" contribution to wrestling will not be forgotten...",1,1
  EndIf
  If eEvent(cyc)=95
   headline$="WRESTLER FOUND DEAD"
   ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" was found dead at "+Lower$(His$(g))+" home last night.",1,1
   Text x+5,y+150,"The hedonistic "+charAge(char)+" year old was swimming in a lethal cocktail",1,1
   Text x+5,y+175,"of drink and drugs - which eventually claimed "+Lower$(His$(g))+" life...",1,1
  EndIf
  If eEvent(cyc)=96
   headline$="SUICIDE SHOCK"
   ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" was found dead at "+Lower$(His$(g))+" home last night.",1,1
   Text x+5,y+150,"The troubled "+charAge(char)+" year old is thought to have committed suicide.",1,1
   Text x+5,y+175,His$(g)+" fleeting contribution to wrestling will be cherished...",1,1
  EndIf
  ;corporate issues
  If eEvent(cyc)=100
   headline$="NEW KING IN TOWN"
   Text x+5,y+138,charName$(fedBooker(fed))+" is the new booker of",1,1
   Text x+5,y+166,fedName$(fed)+"...",1,1
  EndIf
  If eEvent(cyc)=101
   If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
   headline$="NEW WORLD CHAMP!"
   Text x+5,y+138,charName$(fedChampWorld(fed))+" is the new World Champion",1,1
   Text x+5,y+166,"of "+fedName$(fed)+"...",1,1
  EndIf
  If eEvent(cyc)=102
   If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
   headline$="NEW INTER CHAMP!"
   Text x+5,y+138,charName$(fedChampInter(fed))+" is the new Inter Champion",1,1
   Text x+5,y+166,"of "+fedName$(fed)+"...",1,1
  EndIf
  If eEvent(cyc)=103
   If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
   headline$="NEW TAG CHAMPS!"
   Text x+5,y+138,charName$(fedChampTag(fed,1))+" & "+charName$(fedChampTag(fed,2))+" are the new",1,1
   Text x+5,y+166,"Tag Champions of "+fedName$(fed)+"...",1,1
   DrawImage charPhoto(charFriend(char)),x+90,y+28
  EndIf 
  If eEvent(cyc)=104
   headline$="BAD DRAW"
   Text x+5,y+138,fedName$(fed)+"'s popularity has suffered since",1,1
   Text x+5,y+166,charName$(fedChampWorld(fed))+" became the World champion...",1,1
   DrawImage charPhoto(fedChampWorld(fed)),x+90,y+28 
  EndIf
  If eEvent(cyc)=105
   headline$="MOST VALUABLE PLAYER"
   Text x+5,y+138,fedName$(fed)+"'s popularity has improved since",1,1
   Text x+5,y+166,charName$(fedChampWorld(fed))+" became the World champion!",1,1
   DrawImage charPhoto(fedChampWorld(fed)),x+90,y+28 
  EndIf
  If eEvent(cyc)=106
   headline$="THE NEXT BIG THING"
   Text x+5,y+138,fedName$(fed)+"'s product has attracted",1,1
   Text x+5,y+166,"a stronger following in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=107
   headline$="OLD NEWS"
   Text x+5,y+138,fedName$(fed)+"'s product has suffered",1,1
   Text x+5,y+166,"a dip in popularity in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=108
   headline$="KEEP IT CLEAN"
   Text x+5,y+138,fedName$(fed)+" have been striving",1,1
   Text x+5,y+166,"to deliver a more respectable product...",1,1
  EndIf
  If eEvent(cyc)=109
   headline$="DIRTY MOVES"
   Text x+5,y+138,fedName$(fed)+" seem to be intent on",1,1
   Text x+5,y+166,"delivering a more controversial product!",1,1
  EndIf
  If eEvent(cyc)=110
   headline$="NO SECOND PRIZE"
   Text x+5,y+138,fedName$(fed)+" has lost its position",1,1
   Text x+5,y+166,"as the TV Network's number one show...",1,1
  EndIf
  If eEvent(cyc)=111
   headline$="GREATEST SHOW ON EARTH"
   If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
   Text x+5,y+138,fedName$(fed)+" has risen to become",1,1
   Text x+5,y+166,"the TV Network's number one show!",1,1
  EndIf
  If eEvent(cyc)=112
   headline$="LORD OF THE RINGS"
   If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
   Text x+5,y+138,fedName$(fed)+" have overtaken "+fedName$(eVariable(cyc)),1,1
   Text x+5,y+166,"as the world's leading wrestling show!",1,1
  EndIf
  ;booking warnings
  If eEvent(cyc)=120
   headline$="GOING NOWHERE"
   Text x+5,y+138,fedName$(fed)+" has no World Champion!",1,1
   Text x+5,y+166,"You should crown a new one as soon as possible...",1,1
  EndIf
  If eEvent(cyc)=121
   headline$="GOING NOWHERE"
   Text x+5,y+138,fedName$(fed)+" has no Inter Champion!",1,1
   Text x+5,y+166,"You should crown a new one as soon as possible...",1,1
  EndIf
  If eEvent(cyc)=122
   headline$="GOING NOWHERE"
   Text x+5,y+138,fedName$(fed)+" has no Tag Champions!",1,1
   Text x+5,y+166,"You should crown new ones as soon as possible...",1,1
  EndIf 
  If eEvent(cyc)=123
   headline$="BALANCE OF POWER"
   Text x+5,y+138,"The "+fedName$(fed)+" roster has a",1,1
   Text x+5,y+166,"disproportionately high number of Faces!",1,1
  EndIf 
  If eEvent(cyc)=124
   headline$="BALANCE OF POWER"
   Text x+5,y+138,"The "+fedName$(fed)+" roster has a",1,1
   Text x+5,y+166,"disproportionately high number of Heels!",1,1
  EndIf
  If eEvent(cyc)=125
   headline$="SMALL-TIME"
   Text x+5,y+138,"The "+fedName$(fed)+" roster is too",1,1
   Text x+5,y+166,"small to stage a decent show!",1,1
  EndIf 
  If eEvent(cyc)=126
   headline$="BOUNCING CHEQUES"
   Text x+5,y+138,fedName$(fed)+" isn't making enough",1,1
   Text x+5,y+166,"money to fund a $"+GetFigure$(CountSalaries(fed))+" roster!",1,1
  EndIf
  If eEvent(cyc)=127
   headline$="EXPENSIVE TASTE"
   Text x+5,y+138,fedName$(fed)+" can't afford to maintain",1,1
   Text x+5,y+166,"production values that amount to $"+GetFigure$(ProductionCosts())+"!",1,1
  EndIf
  If eEvent(cyc)=128
   headline$="WASTE OF TIME"
   Text x+5,y+138,"Your production crew aren't being put to work!",1,1
   Text x+5,y+166,"They could be working on show enhancements...",1,1
  EndIf 
  If eEvent(cyc)=129
   headline$="GLASS CEILING"
   Text x+5,y+138,fedName$(fed)+" is approaching the",1,1
   Text x+5,y+166,"limit of its current production values...",1,1
  EndIf
  If eEvent(cyc)=130
   headline$="GLASS CEILING"
   Text x+5,y+138,fedName$(fed)+" has reached the",1,1
   Text x+5,y+166,"limit of its current production values!",1,1
  EndIf 
  ;production reports
  If eEvent(cyc)=140
   headline$="BAD CREDIT"
   Text x+5,y+138,"Your financial status isn't stable enough to",1,1
   Text x+5,y+166,"fund the production of '"+prodName$(eVariable(cyc))+"'...",1,1
  EndIf
  If eEvent(cyc)=141
   headline$="COMING SOON" 
   Text x+5,y+138,"The '"+prodName$(gamBuild(slot))+"' production is taking longer",1,1
   Text x+5,y+166,"than usual, and won't be available until next week...",1,1
  EndIf
  If eEvent(cyc)=142
   headline$="SPECIAL DELIVERY"
   If eCharged(cyc)=0 Then PlaySound sProduce : eCharged(cyc)=1
   Text x+5,y+138,"Work has finished on the '"+prodName$(eVariable(cyc))+"' production!",1,1
   Text x+5,y+166,prodDesc$(eVariable(cyc)),1,1
  EndIf
  If eEvent(cyc)=143
   headline$="PAPER TRAIL" : ChannelPitch chTheme,40000
   Text x+5,y+138,"Your health insurance is no longer valid!",1,1
   Text x+5,y+166,"You'll have to go through the system again...",1,1
  EndIf
  If eEvent(cyc)=144
   headline$="PAPER TRAIL" : ChannelPitch chTheme,40000
   Text x+5,y+138,"Your contract clauses are no longer valid!",1,1
   Text x+5,y+166,"Your lawyers will have to draw up new ones...",1,1
  EndIf
  If eEvent(cyc)=145
   headline$="PAPER TRAIL" : ChannelPitch chTheme,40000
   Text x+5,y+138,"Your training policy is no longer valid!",1,1
   Text x+5,y+166,"You'll have to go through the system again...",1,1
  EndIf
  If eEvent(cyc)=146
   headline$="SCRIPT HOLES" : ChannelPitch chTheme,40000
   Text x+5,y+138,"The scripts for your promos are no longer relevant!",1,1
   Text x+5,y+166,"You'll need to have some new ones written up...",1,1
  EndIf
  If eEvent(cyc)=147
   headline$="FASHION VICTIM" : ChannelPitch chTheme,40000
   Text x+5,y+138,"Your costumes are no longer in fashion!",1,1
   Text x+5,y+166,"You'll need to produce a new wardrobe...",1,1
  EndIf
  If eEvent(cyc)=148
   headline$="REFURBISHMENTS" : ChannelPitch chTheme,40000
   Text x+5,y+138,"Your arena decorations are falling apart!",1,1
   Text x+5,y+166,"The ring crew will need some new materials...",1,1
  EndIf
  If eEvent(cyc)=149
   headline$="SONIC BOOM" : ChannelPitch chTheme,40000
   Text x+5,y+138,"Your music equipment isn't working properly!",1,1
   Text x+5,y+166,"You'll need to produce a brand new system...",1,1
  EndIf
  If eEvent(cyc)=150
   headline$="LIGHTS OUT" : ChannelPitch chTheme,40000
   Text x+5,y+138,"Your lighting equipment isn't working properly!",1,1
   Text x+5,y+166,"You'll need to produce a brand new system...",1,1
  EndIf
  If eEvent(cyc)=151
   headline$="TROUBLE VISION" : ChannelPitch chTheme,40000
   Text x+5,y+138,"Your video equipment isn't working properly!",1,1
   Text x+5,y+166,"You'll need to produce a brand new system...",1,1
  EndIf
  If eEvent(cyc)=152
   headline$="UP IN FLAMES" : ChannelPitch chTheme,40000
   Text x+5,y+138,"Your pyrotechnics have lost their spark!",1,1
   Text x+5,y+166,"You'll need to produce some new ones...",1,1
  EndIf
  If eEvent(cyc)=153
   headline$="DEATH TRAP" : ChannelPitch chTheme,40000
   Text x+5,y+138,"Your engineering has lost its stability!",1,1
   Text x+5,y+166,"You'll need to produce some new structures...",1,1
  EndIf
  If eEvent(cyc)=154
   headline$="OUT OF STOCK" : ChannelPitch chTheme,40000
   Text x+5,y+138,"Your selection of items has been exhausted!",1,1
   Text x+5,y+166,"You'll need to produce a new batch...",1,1
  EndIf
  If eEvent(cyc)=155
   headline$="OUT OF STOCK" : ChannelPitch chTheme,40000
   Text x+5,y+138,"Your selection of weapons has been exhausted!",1,1
   Text x+5,y+166,"You'll need to produce a new batch...",1,1
  EndIf
  If eEvent(cyc)=156
   headline$="OUT OF STOCK" : ChannelPitch chTheme,40000
   Text x+5,y+138,"Your stock of merchandise has been exhausted!",1,1
   Text x+5,y+166,"You'll need to manufacture some more...",1,1
  EndIf
  ;random internal events
  If eEvent(cyc)=160
   headline$="THE NEXT BIG THING"
   If eCharged(cyc)=0 Then PlaySound sCrowd(4) : eCharged(cyc)=1
   Text x+5,y+138,fedName$(fed)+"'s profile has been raised",1,1
   Text x+5,y+166,"by some positive publicity in the press!",1,1
  EndIf
  If eEvent(cyc)=161
   headline$="OLD NEWS" : ChannelPitch chTheme,40000
   If eCharged(cyc)=0 Then PlaySound sCrowd(5) : eCharged(cyc)=1
   Text x+5,y+138,fedName$(fed)+"'s profile has suffered",1,1
   Text x+5,y+166,"from some negative publicity in the press...",1,1
  EndIf
  If eEvent(cyc)=162
   headline$="THE IN THING"
   If eCharged(cyc)=0 Then PlaySound sCrowd(6) : eCharged(cyc)=1
   Text x+5,y+138,"The entire industry has enjoyed a",1,1
   Text x+5,y+166,"surge of interest in wrestling!",1,1
  EndIf
  If eEvent(cyc)=163
   headline$="OLD NEWS" : ChannelPitch chTheme,40000
   If eCharged(cyc)=0 Then PlaySound sCrowd(7) : eCharged(cyc)=1
   Text x+5,y+138,"The entire industry has suffered from",1,1
   Text x+5,y+166,"a lack of interest in wrestling...",1,1
  EndIf
  ;scheduling issues
  If eEvent(cyc)=180
   headline$="NO SHOW"
   ChannelPitch chTheme,40000
   Text x+5,y+138,"The TV Network won't be able to broadcast",1,1
   Text x+5,y+166,"tonight's show due to technical problems!",1,1
  EndIf
  If eEvent(cyc)=181
   headline$="NO SHOW"
   Text x+5,y+138,"The TV Network won't be broadcasting the",1,1
   Text x+5,y+166,"show next week due to a scheduling mix-up...",1,1
  EndIf
  If eEvent(cyc)=182
   headline$="NO SHOW"
   Text x+5,y+138,"The TV Network has withdrawn the show from next",1,1
   Text x+5,y+166,"month's schedule to make room for another programme...",1,1
  EndIf
  If eEvent(cyc)=190
   headline$="TENSION MOUNTS"
   Text x+5,y+138,"Remember to prepare for the big event that",1,1
   Text x+5,y+166,fedName$(fed)+" has planned next week!",1,1
  EndIf
  If eEvent(cyc)=191
   headline$="THE BIG DAY"
   Text x+5,y+138,"Tonight is a big night for "+fedName$(fed)+"!",1,1
   Text x+5,y+166,"Make sure the roster rises to the occasion...",1,1
  EndIf
  If eEvent(cyc)=192
   headline$="COURTING CONTROVERSY"
   Text x+5,y+138,charName$(gamCourtChar(slot,GetDate()))+" is facing you in court today!",1,1
   Text x+5,y+166,"Let's hope your reputation emerges intact...",1,1
  EndIf
  If eEvent(cyc)=193
   headline$="NOTHING TO LOSE"
   Text x+5,y+138,"Remember there's no show next week, so feel",1,1
   Text x+5,y+166,"free to push the roster to the limit!",1,1
  EndIf
  ;missions reminder
  If eEvent(cyc)=201
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to",1,1
   Text x+5,y+166,"attain a 'Popularity' rating of "+gamTarget(slot)+"%...",1,1
  EndIf
  If eEvent(cyc)=202
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to",1,1
   Text x+5,y+166,"attain a 'Reputation' rating of "+gamTarget(slot)+"%...",1,1
  EndIf
  If eEvent(cyc)=203
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to",1,1
   Text x+5,y+166,"attain a bank balance of $"+GetFigure$(gamTarget(slot))+"...",1,1
  EndIf
  If eEvent(cyc)=204
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission",1,1
   Text x+5,y+166,"to get out of debt!",1,1
  EndIf
  If eEvent(cyc)=205
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to regain",1,1
   Text x+5,y+166,"the number one spot in the ratings!",1,1
  EndIf
  If eEvent(cyc)=206
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to sign",1,1
   Text x+5,y+166,"a wrestler called '"+charName$(gamTarget(slot))+"'...",1,1
  EndIf
  If eEvent(cyc)=207
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to remove",1,1
   Text x+5,y+166,charName$(gamTarget(slot))+" from the roster...",1,1
   DrawImage charPhoto(gamTarget(slot)),x+90,y+28
  EndIf
  If eEvent(cyc)=208
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to crown",1,1
   Text x+5,y+166,charName$(gamTarget(slot))+" as the World Champion...",1,1
   DrawImage charPhoto(gamTarget(slot)),x+90,y+28
  EndIf
  If eEvent(cyc)=209
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to",1,1
   Text x+5,y+166,"expand the roster to "+gamTarget(slot)+" wrestlers...",1,1
  EndIf
  If eEvent(cyc)=210
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to",1,1
   Text x+5,y+166,"acquire the '"+prodName$(gamTarget(slot))+"' production...",1,1
  EndIf
  If eEvent(cyc)=211
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to crown",1,1
   Text x+5,y+166,charName$(gamTarget(slot))+" as the Inter Champion...",1,1
   DrawImage charPhoto(gamTarget(slot)),x+90,y+28
  EndIf
  If eEvent(cyc)=212
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to make",1,1
   Text x+5,y+166,charName$(gamTarget(slot))+" a Tag Team Champion...",1,1
   DrawImage charPhoto(gamTarget(slot)),x+90,y+28
  EndIf
  If eEvent(cyc)=213
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to acquire",1,1
   Text x+5,y+166,"a wrestler with a 'Strength' rating of 90%...",1,1
  EndIf
  If eEvent(cyc)=214
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to acquire",1,1
   Text x+5,y+166,"a wrestler with a 'Skill' rating of 90%...",1,1
  EndIf
  If eEvent(cyc)=215
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to acquire",1,1
   Text x+5,y+166,"a wrestler with an 'Agility' rating of 90%...",1,1
  EndIf
  If eEvent(cyc)=216
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to acquire",1,1
   Text x+5,y+166,"a wrestler with a 'Stamina' rating of 90%...",1,1
  EndIf
  If eEvent(cyc)=217
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to acquire",1,1
   Text x+5,y+166,"a wrestler with a 'Toughness' rating of 90%...",1,1
  EndIf
  If eEvent(cyc)=218
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to acquire",1,1
   Text x+5,y+166,"a wrestler with a 'Popularity' rating of 90%...",1,1
  EndIf
  If eEvent(cyc)=219
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to",1,1
   Text x+5,y+166,"sign a female wrestler...",1,1
  EndIf
  If eEvent(cyc)=220
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to",1,1
   Text x+5,y+166,"reduce the roster to "+gamTarget(slot)+" wrestlers...",1,1
  EndIf
  ;court cases
  If eEvent(cyc)=301
   headline$="SEX SCANDAL!" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims that "+Lower$(He$(g))+"'s being sexually",1,1
   Text x+5,y+150,"abused at "+fedName$(fed)+"! The matter will",1,1
   Text x+5,y+175,"be settled in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=302
   headline$="UNFAIR DISMISSAL" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims that "+Lower$(His$(g))+" departure",1,1
   Text x+5,y+150,"from "+fedName$(gamFed(slot))+" was unlawful! "+He$(g)+"'ll pursue",1,1
   Text x+5,y+175,"compensation in court as soon as possible...",1,1
  EndIf
  If eEvent(cyc)=303
   headline$="HOSTAGE NEGOTIATIONS" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims that "+fedName$(fed),1,1
   Text x+5,y+150,"has violated "+Lower$(His$(g))+" human rights! "+He$(g)+"'ll pursue a",1,1
   Text x+5,y+175,"release in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=304
   headline$="CAREER KILLER" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims that "+fedName$(fed),1,1
   Text x+5,y+150,"has ruined "+Lower$(His$(g))+" career! "+He$(g)+" intends to pursue",1,1
   Text x+5,y+175,"compensation in court as soon as possible...",1,1
  EndIf
  If eEvent(cyc)=305
   headline$="SCARRED FOR LIFE" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" intends to sue "+fedName$(fed),1,1
   Text x+5,y+150,"over "+Lower$(His$(g))+" wrestling injuries! The matter will",1,1
   Text x+5,y+175,"be settled in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=306
   headline$="DRUG DEALER" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims that "+fedName$(fed),1,1
   Text x+5,y+150,"is responsible for "+Lower$(His$(g))+" drug use! The matter will",1,1
   Text x+5,y+175,"be settled in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=307
   headline$="SMALL PRINT" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims that "+fedName$(fed),1,1
   Text x+5,y+150,"has withheld money from "+Him$(g)+"! "+He$(g)+"'ll pursue",1,1
   Text x+5,y+175,"compensation in court as soon as possible...",1,1
  EndIf
  If eEvent(cyc)=308
   headline$="MENACE TO SOCIETY" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims that "+fedName$(fed),1,1
   Text x+5,y+150,"is responsible for copycat injuries! "+He$(g)+"'ll make",1,1
   Text x+5,y+175,Lower$(His$(g))+" case in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=309
   headline$="ATTACK OF THE CLONES" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims that "+fedName$(fed),1,1
   Text x+5,y+150,"has stolen ideas from "+fedName$(charFed(char))+"!",1,1
   Text x+5,y+175,He$(g)+"'ll make "+Lower$(His$(g))+" case in court next week...",1,1
  EndIf
  ;display headline
  SetFont fontNews(3) : Color 0,0,0
  Text x+5,y-65,headline$,1,1
  ;photo display
  If char>0 Then DrawImage charPhoto(char),x+125,y+30
  If char=0 And fedBooker(fed)>0 Then DrawImage charPhoto(fedBooker(fed)),x+125,y+30
  ;prompt
  SetFont font(1)
  If foc=10 Then Outline(">>> CLICK or ESCAPE to proceed >>>",x,y+210,130,130,130,255,255,255)
 EndIf
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
fed=fed+1
If fed=<7
 ;next promotion
 PlaySound sMenuSelect
 screen=18
Else 
 ;reset variables 
 PlaySound sMenuGo 
 gamOldVariable(slot)=gamVariable(slot)
 gamVariable(slot)=0 
 For char=1 To no_chars
  charOldVariable(char)=charVariable(char)
  charVariable(char)=0
  charWorked(char)=0
 Next   
 ;proceed to venue
 fed=gamFed(slot) 
 GenerateArena() 
 gamArenaPreset(slot)=arenaPreset : gamArenaCrowd(slot)=arenaCrowd
 gamArenaAtmos(slot)=arenaAtmos : gamArenaLight(slot)=arenaLight
 gamArenaRopes(slot)=arenaRopes : gamArenaApron(slot)=arenaApron
 gamArenaCanvas(slot)=arenaCanvas : gamArenaMat(slot)=arenaMat
 gamAttendance(slot)=GetAttendance()
 gamArenaCrowd(slot)=arenaCrowd 
 ;proceed to meetings
 RiskOffers()
 RiskFormalMeetings() 
 If screen<>22 Then RiskCasualMeetings(1)
 ;save and proceed
 SaveProgress()
 SaveWorld()
 SaveChars()
 If screen<>22 And screen<>50 
  screen=15 
  If gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<5 Then screen=12
  ;detour to failure confrontation
  If gamComplete(slot)=-1  
   gamArenaCrowd(slot)=arenaCrowd
   ConstructConfrontation(51)
   screenAgenda=1 : screen=50
  EndIf
  ;detour to success confrontation
  If showRank(fed)=1 And gamComplete(slot)=0 
   gamArenaCrowd(slot)=arenaCrowd
   ConstructConfrontation(52)
   screenAgenda=1 : screen=50 
   gamComplete(slot)=1
  EndIf
 EndIf 
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------------ 17. AFTERMATH ---------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Aftermath()
;restore photo
gPhoto=LoadImage("Photo Album/Photo.bmp")
MaskImage gPhoto,255,0,255
gamReview=Rnd(1,2)
;translate health (for all)
For cyc=1 To no_plays
 char=pChar(cyc)
 charHealth(char)=pHealth(cyc)
 If optHealth=0 Then charHealth(char)=pHealth(cyc)*2
 If optHealth=2 Then charHealth(char)=pHealth(cyc)-(pHealth(cyc)/3)
 If cyc>no_wrestlers And pInjured(cyc)>0 And charInjured(char)=0 
  charHealth(char)=0 : charTrainCourse(char)=0
  charInjured(char)=Rnd(1,4)
  If pInjured(cyc)=2 Then charInjured(char)=charInjured(char)*2
 EndIf
 For limb=1 To 40 ;record limb loss!
  If pScar(cyc,limb)=5 Then charLimb(char,limb)=0
 Next 
Next
;find stat changes (for wrestlers)
For cyc=1 To no_wrestlers
 ;reset values
 char=pChar(cyc)
 charEvent(char)=0
 eCharged(cyc)=0
 If screenAgenda<>10 Then ResetOldValues(char)
 ResetNewValues(char)
 ;spontaneous developments
 If matchMins=>optHealth+1 And pOutTim(cyc)>0
  ;boost health
  If pInjured(cyc)=0 Then charNewHealth(char)=charNewHealth(char)+Rnd(charStam(char)/6,charStam(char)/3)
  ;strength fluctuation
  randy=Rnd(0,2) : level=Rnd(1,6)
  If screenAgenda=10 Then level=5
  If randy=0 Then charNewStr(char)=charNewStr(char)+PursueValue(charStr(char),statLevel(level),1)
  ;skill fluctuation
  randy=Rnd(0,2) : level=Rnd(1,6)
  If screenAgenda=10 Then level=5
  If randy=0 Then charNewSkl(char)=charNewSkl(char)+PursueValue(charSkl(char),statLevel(level),1)
  ;agility fluctuation
  randy=Rnd(0,2) : level=Rnd(1,6)
  If screenAgenda=10 Then level=5
  If randy=0 Then charNewAgl(char)=charNewAgl(char)+PursueValue(charAgl(char),statLevel(level),1)
  ;stamina fluctuation
  randy=Rnd(0,2) : level=Rnd(1,6)
  If screenAgenda=10 Then level=5
  If randy=0 Then charNewStam(char)=charNewStam(char)+PursueValue(charStam(char),statLevel(level),1)
  ;toughness fluctuation
  randy=Rnd(0,2) : level=Rnd(1,6)
  If screenAgenda=10 Then level=5
  If randy=0 Then charNewTough(char)=charNewTough(char)+PursueValue(charTough(char),statLevel(level),1)
  ;limit changes if old
  If charAge(char)=>optOldAge
   If charNewStr(char)>charOldStr(char) Then charNewStr(char)=charOldStr(char)
   If charNewSkl(char)>charOldSkl(char) Then charNewSkl(char)=charOldSkl(char)
   If charNewAgl(char)>charOldAgl(char) Then charNewAgl(char)=charOldAgl(char)
   If charNewStam(char)>charOldStam(char) Then charNewStam(char)=charOldStam(char)
   If charNewTough(char)>charOldTough(char) Then charNewTough(char)=charOldTough(char)
  EndIf
 EndIf
 ;winning effects
 If matchWinner>0 And pTeam(cyc)=pTeam(matchWinner) ;And pEliminated(cyc)=0
  level=1   
  If matchWinStyle<>0
   If matchWinner=cyc And gamSchedule(slot,GetDate())=>2 Then level=level+Rnd(0,1) : charEvent(char)=1 ;high profile bonus 
   If matchWinner=cyc And no_wrestlers>2 Then level=level+Rnd(0,1) : charEvent(char)=2 ;big match bonus 
   If matchReward=2 And TitleHolder(char,1) Then level=level+1 : charEvent(char)=3 ;world title bonus
   If matchReward=3 And TitleHolder(char,2) Then level=level+Rnd(0,1) : charEvent(char)=4 ;inter title bonus
   If matchReward=4 And TitleHolder(char,3) Then level=level+Rnd(0,1) : charEvent(char)=5 ;tag title bonus
   If matchWinner=cyc And (charPop(char)<charPop(pChar(matchLoser))-5 Or pInjured(cyc)>0) 
    level=level+Rnd(0,1) : charEvent(char)=6 ;underdog bonus
   EndIf
   If matchWinner=1 And cyc=1 And matchTeams>0 And no_wrestlers=3 Then level=level+Rnd(0,1) : charEvent(char)=6 ;handicap bonus
   If matchWinner=cyc And FindSquash()=1 Then level=level+Rnd(0,1) : charEvent(char)=7 ;squash bonus
  EndIf
  If matchWinner=cyc And gamSchedule(slot,GetDate())=5 ;inter-promotional win
   level=level+1 : charEvent(char)=8 
   fedOldPop(charFed(char))=fedPop(charFed(char))
   fedPop(charFed(char))=fedPop(charFed(char))+1
  EndIf
  If matchWinner=cyc And matchTeams=-1 And no_wrestlers>4 Then level=level+1 ;rumble bonus
  If screenAgenda<>10 Then charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),statLevel(5),level) 
  charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),statLevel(Rnd(0,6)),1)
  charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),statLevel(5),level) 
 EndIf
 ;losing effects
 If (matchWinner>0 Or pEliminated(cyc)) And pTeam(cyc)<>pTeam(matchWinner)
  level=1
  If matchLoser=cyc And matchWinStyle<>0
   If gamSchedule(slot,GetDate())=>2 Then level=level+Rnd(0,1) : charEvent(char)=11 ;high profile humiliation 
   If no_wrestlers>2 Then level=level+Rnd(0,1) : charEvent(char)=12 ;singled out
   If charPop(char)>charPop(pChar(matchWinner))+5 Then level=level+Rnd(0,1) : charEvent(char)=13 ;underdog humiliation
   If matchWinner=1 And cyc>1 And matchTeams>0 And no_wrestlers=3 Then level=level+Rnd(0,1) : charEvent(char)=6 ;handicap humiliation
   If FindSquash()=1 Then level=level+Rnd(0,1) : charEvent(char)=14 ;squash humiliation
  EndIf
  If matchWinner>0 And matchLoser=cyc And gamSchedule(slot,GetDate())=5 ;inter-promotional effects
   level=level+1 : charEvent(char)=15 
   fedOldPop(charFed(char))=fedPop(charFed(char))
   fedPop(charFed(char))=fedPop(charFed(char))-1
  EndIf
  If screenAgenda<>10 Then charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),statLevel(1),level)
  charNewAtt(char)=charNewAtt(char)+PursueValue(charAtt(char),statLevel(Rnd(0,6)),1) 
  charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),statLevel(1),level) 
 EndIf
 ;entertainment effects
 If matchType>0 And screenAgenda<>10 And matchPromo<>56 And gamSchedule(slot,GetDate())<>5
  If MatchRating()=1 And charPop(char)=>60
   charNewPop(char)=charNewPop(char)-1 : charNewHap(char)=charNewHap(char)-1
   If charEvent(char)=<1 Or charEvent(char)=11 Then charEvent(char)=16
  EndIf
  If MatchRating()=2 And charPop(char)=>80
   charNewPop(char)=charNewPop(char)-1 : charNewHap(char)=charNewHap(char)-1
   If charEvent(char)=<1 Or charEvent(char)=11 Then charEvent(char)=16
  EndIf
  If MatchRating()=4 And charPop(char)=<70
   charNewPop(char)=charNewPop(char)+1 : charNewHap(char)=charNewHap(char)+1
   If charEvent(char)=<1 Or charEvent(char)=11 Then charEvent(char)=9
  EndIf
  If MatchRating()=5
   charNewPop(char)=charNewPop(char)+1 : charNewHap(char)=charNewHap(char)+1
   If charEvent(char)=<1 Or charEvent(char)=11 Then charEvent(char)=9
  EndIf
 EndIf
 ;charity bonuses
 If matchType>0 And screenAgenda<>10 And matchPromo<>56 And gamSchedule(slot,GetDate())=>3 And gamSchedule(slot,GetDate())=<4
  charNewAtt(char)=charNewAtt(char)+1 : charNewHap(char)=charNewHap(char)+1 
 EndIf
 ;novice exposure
 If matchType>0 And screenAgenda<>10 And matchPromo<>56 
  If charNewPop(char)<50 Then charNewPop(char)=50
  If charPop(char)<50
   charNewAtt(char)=charNewAtt(char)+1
   charNewHap(char)=charNewHap(char)+1 
   charEvent(char)=-4
  EndIf
 EndIf 
 ;fed limitations
 If gamSchedule(slot,GetDate())=<4 And charNewPop(char)>charPop(char) And charNewPop(char)=>fedPop(fed)
  If charPop(char)<fedPop(fed) Then charNewPop(char)=fedPop(fed) : charEvent(char)=-1
  If charPop(char)=>fedPop(fed) And charNewPop(char)<fedPop(fed)+5 Then charNewPop(char)=charPop(char)+1 : charEvent(char)=-1
  If charPop(char)=>fedPop(fed) And charNewPop(char)=>fedPop(fed)+5 Then charNewPop(char)=charPop(char) : charEvent(char)=-2
 EndIf
 ;clock career sabotage
 If charNewPop(char)<charOldPop(char) And charOldPop(char)=>fedPop(fed)-10 And charOldPop(char)=>60
  If charVariable(char)=0 Then charVariable(char)=10
 EndIf
 ;find injuries (20-30)
 If charInjured(char)=0
  enemy=0
  For v=1 To no_wrestlers
   If pChar(v)=charRealEnemy(char) And cyc<>v And pTeam(cyc)<>pTeam(v) Then enemy=pChar(v)
  Next
  randy=Rnd(0,charTough(char)/15)
  If randy=0 And enemy>0 And matchTeams=>0 Then charEvent(char)=20 ;worked stiff
  If pScar(cyc,1)=>2
   randy=Rnd(0,20/pScar(cyc,1))
   If randy=0 Then charEvent(char)=21 ;stitches
  EndIf
  If pInjured(cyc)=1 Then charEvent(char)=22 ;standard injury
  randy=Rnd(0,6)
  If char=fedBooker(charFed(char)) Then randy=0
  If randy=<4 And pInjured(cyc)=2 Then charEvent(char)=23 ;bad injury
  If randy=5 And pInjured(cyc)=2 Then charEvent(char)=24 ;crippled!
  If randy=6 And pInjured(cyc)=2 Then charEvent(char)=25 ;dead!
  randy=Rnd(0,10)
  If randy=0 And charEvent(char)=>22 Then charEvent(char)=26 ;false alarm
 EndIf
 ;apply injuries
 If charEvent(char)=20 Or charEvent(char)=21 ;stitches
  charInjured(char)=1 : charNewHealth(char)=0
  charNewTough(char)=charNewTough(char)+PursueValue(charTough(char),100,1)
  charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),0,1)
  charTrainCourse(char)=0
 EndIf
 If charEvent(char)=22 ;regular injury
  charInjured(char)=Rnd(2,5) : charNewHealth(char)=0 : factor=0
  If gamProd(slot,2)>0 Then charInjured(char)=Rnd(1,4) : factor=2
  charNewStr(char)=charStr(char)+PursueValue(charStr(char),30,factor)
  charNewSkl(char)=charSkl(char)+PursueValue(charSkl(char),30,factor)
  charNewAgl(char)=charAgl(char)+PursueValue(charAgl(char),30,factor)
  charNewStam(char)=charStam(char)+PursueValue(charStam(char),30,factor)
  charNewTough(char)=charTough(char)+PursueValue(charTough(char),30,factor)
  charNewHap(char)=charHap(char)+PursueValue(charHap(char),30,0)
  charTrainCourse(char)=0
 EndIf
 If charEvent(char)=23 ;bad injury
  charInjured(char)=Rnd(4,10) : charNewHealth(char)=0 : factor=2
  If gamProd(slot,2)>0 Then charInjured(char)=Rnd(2,8) : factor=1
  charNewStr(char)=charStr(char)+(PursueValue(charStr(char),30,0)*factor)
  charNewSkl(char)=charSkl(char)+(PursueValue(charSkl(char),30,0)*factor)
  charNewAgl(char)=charAgl(char)+(PursueValue(charAgl(char),30,0)*factor)
  charNewStam(char)=charStam(char)+(PursueValue(charStam(char),30,0)*factor)
  charNewTough(char)=charTough(char)+(PursueValue(charTough(char),30,0)*factor)
  charNewHap(char)=charHap(char)+(PursueValue(charHap(char),30,0)*factor)
  charTrainCourse(char)=0
 EndIf
 If charEvent(char)=24 ;crippled
  charInjured(char)=Rnd(6,16) : charNewHealth(char)=0
  If gamProd(slot,2)>0 Then charInjured(char)=Rnd(3,12)
  charNewStr(char)=30 : charNewSkl(char)=30 : charNewAgl(char)=30
  charNewStam(char)=30 : charNewTough(char)=30
  charNewHap(char)=charHap(char)/2
  charTrainCourse(char)=0
 EndIf
 If charEvent(char)=25 ;dead
  charInjured(char)=1 : charNewHealth(char)=0
  charTrainCourse(char)=0
  Trade(char,9)
  gamSchedule(slot,GetDate()+1)=3 
 EndIf
 ;stipulation acknowledgments (30-50) 
 If charEvent(char)<20 And gamSchedule(slot,GetDate())<>5
  If pHeel(cyc)=0 And charHeel(char)=1 Then charEvent(char)=30 ;turned face
  If pHeel(cyc)=1 And charHeel(char)=0 Then charEvent(char)=31 ;turned heel
  If matchChamps>0
   If TitleHolder(char,1) And char<>fedOldChampWorld(fed) Then charEvent(char)=32 ;new world champ 
   If TitleHolder(char,2) And char<>fedOldChampInter(fed) Then charEvent(char)=33 ;new inter champ
   If TitleHolder(char,3) And char<>fedOldChampTag(fed,1) And char<>fedOldChampTag(fed,2) Then charEvent(char)=34 ;new tag champ
  EndIf
  If matchWinner>0 And pTeam(cyc)<>pTeam(matchWinner) And matchReward=5 ;lost hair!
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,0)
   charVariable(char)=5 : charEvent(char)=35 
  EndIf
  If matchWinner>0 And pTeam(cyc)<>pTeam(matchWinner) And matchReward=6 ;leave town!
   charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,0)
   charVacant(char)=4 : charEvent(char)=36
  EndIf
  If matchPromo>0 And promoLogic=0 ;nonsensical promo!
   If cyc=promoActor(1) Or cyc=promoActor(2) Or cyc=promoActor(3)
    charNewPop(char)=charNewPop(char)-1 : charNewAtt(char)=charNewAtt(char)-1
    charNewHap(char)=charNewHap(char)+PursueValue(charHap(char),30,0) 
    charEvent(char)=37
   EndIf
  EndIf
  If matchPromo=-1 And cyc=promoMesser ;screwed up promo!
   charNewPop(char)=charNewPop(char)-1 : charNewAtt(char)=charNewAtt(char)-1
   charNewHap(char)=charHap(char)+PursueValue(charHap(char),30,0)
   charEvent(char)=38 
  EndIf
  If matchPromo=>47 And matchPromo=<49 And cyc=1 ;shoot effects
   charNewPop(char)=charPop(char)+PursueValue(charPop(char),100,5) 
   charNewAtt(char)=charAtt(char)+PursueValue(charAtt(char),30,0)
   charNewHap(char)=charHap(char)+PursueValue(charHap(char),30,0) 
   charEvent(char)=39
  EndIf
  If matchPromo=29 And cyc=1 ;endorsement effects
   negPayOff=charPop(char)*100
   negPayOff=RoundOff(negPayOff,100)
   charNewPop(char)=charPop(char)+PursueValue(charPop(char),30,5) 
   charNewAtt(char)=charAtt(char)+PursueValue(charAtt(char),30,0)
   charNewHap(char)=charHap(char)+PursueValue(charHap(char),30,0) 
   charEvent(char)=40
  EndIf
 EndIf 
 ;random events (50+)
 If charEvent(char)<20 And char<>gamChar(slot) And gamSchedule(slot,GetDate())<>5 And matchPromo<>56
  If charWorked(char)=>2 And charNewPop(char)=<charOldPop(char) And gamSchedule(slot,GetDate())=<2 ;overworked
   charNewAtt(char)=charNewAtt(char)-1
   charNewHap(char)=charNewHap(char)-1
   charEvent(char)=50
  EndIf
  randy=Rnd(0,charAtt(char)/3)
  If randy=<1 And cyc=matchLoser ;sulk at loss
   charNewAtt(char)=charAtt(char)+PursueValue(charAtt(char),30,0)
   charNewHap(char)=charHap(char)+PursueValue(charHap(char),30,0)
   charVacant(char)=2 : charTrainCourse(char)=0
   charEvent(char)=51
  EndIf
  If randy=2 ;gone home early
   charNewAtt(char)=charNewAtt(char)-1
   charNewHap(char)=charNewHap(char)-1
   charVacant(char)=1 : charTrainCourse(char)=0
   charEvent(char)=52
  EndIf
  randy=Rnd(0,charAtt(char)/15)
  If randy=0 And MatchContent()=<1 And charTough(char)=>80 ;bored by tame match
   charNewAtt(char)=charNewAtt(char)-1
   charNewHap(char)=charHap(char)+PursueValue(charHap(char),30,0)
   charEvent(char)=53
  EndIf 
  randy=Rnd(0,(120-charAtt(char))/15)
  If randy=0 And MatchContent()=>3 And charTough(char)=<60 ;disgusted by violent match
   charNewAtt(char)=charNewAtt(char)+1
   charNewHap(char)=charHap(char)+PursueValue(charHap(char),30,0)
   charEvent(char)=54
  EndIf
  randy=Rnd(0,charAtt(char)/2)
  If randy=0 And MatchRating()=<3 And matchTeams=>0 ;become enemies
   Repeat
    newbie=Rnd(1,no_wrestlers)
   Until cyc<>newbie
   BecomeRealEnemies(char,pChar(newbie),1)
   charNewAtt(char)=charAtt(char)+PursueValue(charAtt(char),30,0)
   charNewHap(char)=charHap(char)+PursueValue(charHap(char),30,0)
   charEvent(char)=55
  EndIf
  randy=Rnd(0,30)
  If randy=0 And MatchRating()=>3 And matchTeams=>0 ;become friends
   Repeat
    newbie=Rnd(1,no_wrestlers)
   Until cyc<>newbie
   BecomeRealFriends(char,pChar(newbie),1)
   charNewAtt(char)=charAtt(char)+PursueValue(charAtt(char),100,0)
   charNewHap(char)=charHap(char)+PursueValue(charHap(char),100,0)
   charEvent(char)=56
  EndIf   
 EndIf
 ;career hallmarks
 If matchPromo=50 And cyc=1 ;new booker!
  charNewPop(char)=charPop(char)+PursueValue(charPop(char),100,1) 
  charNewAtt(char)=charAtt(char)+PursueValue(charAtt(char),100,0)
  charNewHap(char)=charHap(char)+PursueValue(charHap(char),100,0) 
  charEvent(char)=100
 EndIf
 If matchPromo=50 And cyc=2 ;old booker upset
  charNewPop(char)=charPop(char)+PursueValue(charPop(char),30,1) 
  charNewAtt(char)=charAtt(char)+PursueValue(charAtt(char),30,0)
  charNewHap(char)=charHap(char)+PursueValue(charHap(char),30,0) 
  charEvent(char)=101
 EndIf
 If matchPromo=51 And cyc=1 ;fired by network
  charNewPop(char)=charPop(char)+PursueValue(charPop(char),30,0) 
  charNewAtt(char)=charAtt(char)+PursueValue(charAtt(char),30,0)
  charNewHap(char)=charHap(char)+PursueValue(charHap(char),30,0) 
  charEvent(char)=102
 EndIf
 If matchPromo=52 And cyc=1 ;congratulated
  charNewPop(char)=charPop(char)+PursueValue(charPop(char),100,1) 
  charNewAtt(char)=charAtt(char)+PursueValue(charAtt(char),100,0)
  charNewHap(char)=charHap(char)+PursueValue(charHap(char),100,0) 
  charEvent(char)=103
 EndIf
 If matchPromo=56 And matchWinner=cyc And cyc=<2 Then charEvent(char)=104 ;invasion victory
 If matchPromo=56 And matchWinner=cyc And cyc=>3 ;invasion failure
  fedPop(fed)=fedPop(fed)-1 : fedRep(fed)=fedRep(fed)-1 
  gamSchedule(slot,GetDate())=0
  charEvent(char)=105 
 EndIf 
 ;confirm allegiance changes
 If charHeel(char)<>pHeel(cyc) Then charHeel(char)=pHeel(cyc)
 ;limit changes
 CheckNewValues(char)
Next
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
foc=10 : cyc=0
go=0 : gotim=-30 : keytim=10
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
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PROCESS
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;find next subject
	 If cyc=0 Or KeyDown(1) Or JoyDown(1) Or MouseDown(1)
	  If foc=10 And cyc<no_wrestlers 
	   PlaySound sMenuSelect : keytim=30 : gotim=0
	   cyc=cyc+1 : foc=1
	  EndIf
	  If foc=10 And cyc=no_wrestlers Then go=1
	 EndIf
	 ;administer changes
	 If cyc=>1 And cyc=<no_wrestlers
	  AlterStats(pChar(cyc))
	  If keytim>2 And foc=<9
	   If KeyDown(1) Or JoyDown(1) Or MouseDown(1) Then keytim=2 ;speed up
	  EndIf
	 EndIf
	EndIf
	
	;reaction
	If gotim=-10 Then PlaySound sPaper
	If gotim=-5 And gamSchedule(slot,GetDate())<>5
	 If gamMatchRating(slot,gamSegments(slot))=1 Then PlaySound sCrowd(3)
     If gamMatchRating(slot,gamSegments(slot))=2 Then PlaySound sCrowd(5)
     If gamMatchRating(slot,gamSegments(slot))=3 Then PlaySound sCrowd(4)
     If gamMatchRating(slot,gamSegments(slot))=4 Then PlaySound sCrowd(2)
     If gamMatchRating(slot,gamSegments(slot))=5 Then PlaySound sCrowd(6) : PlaySound sCrowd(9)
    EndIf
	
 UpdateWorld
 Next 
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 If gamSchedule(slot,GetDate())=>3 And cyc=>1 And cyc=<no_wrestlers 
  DrawImage gFed(charFed(pChar(cyc))),rX#(400),rY#(65) 
 Else
  DrawImage gFed(fed),rX#(400),rY#(65) 
 EndIf
 ;show profiles
 If cyc=>1 And cyc=<no_wrestlers
  If gotim>20 Then HighlightStats() 
  DrawProfile(pChar(cyc),-1,-1)
 EndIf
 ;MAGAZINE ARTICLE
 If gotim>-10
  x=rX#(400) : y=rY#(390)
  ;images
  DrawImage gMagazine,x,y
  DrawImage gPhoto,x-128,y-5
  Color 100,100,100
  Rect x-259,y-72,262,134,0
  Rect x-260,y-73,264,136,0
  Color 0,0,0
  Rect x-256,y-69,256,127,0
  ;smallprint
  SetFont fontNews(0) : Color 100,100,100
  Text x-270,y-205,"Wrestling Review Magazine",0,1
  dateline$=textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot)
  Text x,y-205,dateline$,1,1 
  Text x+210,y-205,"news@wrestlingreview.com",1,1
  ;establish intro text
  y1=y-65 : y2=y+35
  If matchType=0 Or screenAgenda=10 Or matchPromo=56 Then y1=y-50 : y2=y+20
  ;intro
  SetFont fontNews(1) : Color 70,70,70
  If screenAgenda=10
   Text x+130,y1,"All the latest from the sparring",1,1
   Text x+130,y1+17,"session that "+charName$(gamChar(slot))+" held",1,1
  EndIf
  If matchOfficial=0
   Text x+130,y1,"All the latest from the",1,1
   Text x+130,y1+17,"chaos that erupted backstage",1,1
  EndIf
  If matchOfficial=1 And screenAgenda<>10
   If gamSchedule(slot,GetDate())=1 And fed=7
    Text x+130,y1,"All the latest from the training",1,1
    Text x+130,y1+17,"session that "+fedName$(fed)+" held",1,1
   EndIf
   If gamSchedule(slot,GetDate())=1 And fed<>7
    Text x+130,y1,"All the latest from the TV show",1,1
    Text x+130,y1+17,"that "+fedName$(fed)+" promoted",1,1
   EndIf
   If gamSchedule(slot,GetDate())=2
    Text x+130,y1,"All the latest from the PPV event",1,1
    Text x+130,y1+17,"that "+fedName$(fed)+" promoted",1,1
   EndIf
   If gamSchedule(slot,GetDate())=3
    Text x+130,y1,"All the latest from the tribute",1,1
    Text x+130,y1+17,"to "+charName$(fedRoster(9,fedSize(9)))+", which took place",1,1
   EndIf
   If gamSchedule(slot,GetDate())=4
    Text x+130,y1,"All the latest from the charity show",1,1
    Text x+130,y1+17,"that various promotions took part in",1,1
   EndIf
   If gamSchedule(slot,GetDate())=5
    Text x+130,y1,"All the latest from the inter-",1,1
    Text x+130,y1+17,"promotional contest that took place",1,1
   EndIf
  EndIf
  Text x+130,y1+34,"on the "+dateline$+":",1,1
  ;result
  SetFont fontNews(1) : Color 70,70,70
  If matchType=0
   Text x+130,y2,"Words were exchanged in",1,1
   Text x+130,y2+17,"a heated confrontation...",1,1
  EndIf
  If screenAgenda=10
   Text x+130,y2,"The session was brought",1,1
   Text x+130,y2+17,"to an end at "+matchMins+":"+Dig$(matchSecs,10)+"...",1,1
  EndIf 
  If matchOfficial=0 And matchType>0
   If matchWinner>0
    If matchTeams>0 Then namer$=charName$(pChar(matchWinner))+"'s team" Else namer$=charName$(pChar(matchWinner))
    Text x+130,y2,namer$+" emerged victorious",1,1
    Text x+130,y2+17,"in a backstage brawl...",1,1
   EndIf
   If matchWinner=0
    Text x+130,y2,"A backstage brawl was stopped",1,1
    Text x+130,y2+17,"before it got out of hand...",1,1
   EndIf
  EndIf
  If matchType>0 And matchOfficial=1 And screenAgenda<>10 And gamSchedule(slot,GetDate())<>5
   If matchWinner>0
    If matchTeams>0 Then namer$=charName$(pChar(matchWinner))+"'s team" Else namer$=charName$(pChar(matchWinner))
    Text x+130,y2,namer$+" emerged victorious",1,1
    Text x+130,y2+17,"in a "+textQuality$(gamReview,MatchRating())+" match...",1,1
   EndIf
   If matchWinner=0
    Text x+130,y2,"A "+textQuality$(gamReview,MatchRating())+" contest",1,1
    Text x+130,y2+17,"failed to produce a winner...",1,1
   EndIf
  EndIf
  If matchType>0 And matchOfficial=1 And screenAgenda<>10 And gamSchedule(slot,GetDate())=5
   If matchWinner>0
    If matchTeams>0 Then namer$=charName$(pChar(matchWinner))+"'s team" Else namer$=charName$(pChar(matchWinner))
    Text x+130,y2,namer$+" notched up a victory",1,1
    Text x+130,y2+17,"for the "+fedName$(charFed(pChar(matchWinner)))+" camp...",1,1
   EndIf
   If matchWinner=0
    Text x+130,y2,"A match between "+fedName$(charFed(gamChar(slot)))+" and",1,1
    Text x+130,y2+17,fedName$(gamInterProm(slot,GetDate()))+" ended in a tie...",1,1
   EndIf
  EndIf
  ;ratings
  If gamMatchRating(slot,gamSegments(slot))>0 And matchType>0 And screenAgenda<>10 And matchPromo<>56
   DrawImage gStars(gamMatchRating(slot,gamSegments(slot))),x+90,y+4
   DrawImage gSkulls(gamMatchContent(slot,gamSegments(slot))),x+175,y+4
  EndIf
  ;REPORTS
  If foc=10 And cyc=>1 And cyc=<no_wrestlers
   char=pChar(cyc)
   g=GetGender(char)
   SetFont fontNews(2) : Color 0,0,0
   ;misc explanations
   If charEvent(char)=-1
    Text x+20,y+105,charName$(char)+"'s progress is being hindered",1,1
    Text x+20,y+133,"by the limitations of "+fedName$(fed)+"...",1,1
   EndIf
   If charEvent(char)=-2
    Text x+20,y+105,charName$(char)+" has reached the limit",1,1
    Text x+20,y+133,"of "+fedName$(fed)+"'s popularity...",1,1
   EndIf
   If charEvent(char)=-3
    Text x+20,y+105,charName$(char)+"'s reputation has been tainted",1,1
    Text x+20,y+133,"by being involved in that altercation...",1,1
   EndIf
   If charEvent(char)=-4
    Text x+20,y+105,charName$(char)+"'s profile has improved",1,1
    Text x+20,y+133,"by being involved in that match...",1,1
   EndIf
   ;standard result descriptions
   eliminator=0
   If pEliminated(cyc) And no_wrestlers>2 And matchTeams=<0 Then eliminator=1
   If charEvent(char)=0 And matchWinner=0 And eliminator=0
    Text x+20,y+105,charName$(char)+"'s status hasn't been affected",1,1
    Text x+20,y+133,"by the result of that match...",1,1
   EndIf
   If charEvent(char)=0 And matchWinner>0 And matchTeams=<0 And matchWinner=cyc And eliminator=0
    Text x+20,y+105,charName$(char)+"'s profile has improved by",1,1
    Text x+20,y+133,"securing a victory in that match...",1,1
   EndIf
   If charEvent(char)=0 And matchWinner>0 And matchTeams=<0 And matchWinner<>cyc And eliminator=0
    Text x+20,y+105,charName$(char)+"'s profile has suffered by",1,1
    Text x+20,y+133,"incurring a loss in that match...",1,1
   EndIf
   If charEvent(char)=0 And matchWinner>0 And matchTeams>0 And pTeam(matchWinner)=pTeam(cyc) And eliminator=0
    Text x+20,y+105,charName$(char)+"'s profile has improved by",1,1
    Text x+20,y+133,"being on the winning team in that match...",1,1
   EndIf
   If charEvent(char)=0 And matchWinner>0 And matchTeams>0 And pTeam(matchWinner)<>pTeam(cyc) And eliminator=0
    Text x+20,y+105,charName$(char)+"'s profile has suffered by",1,1
    Text x+20,y+133,"being on the losing team in that match...",1,1
   EndIf
   If charEvent(char)=0 And eliminator=1
    Text x+20,y+105,charName$(char)+"'s profile has suffered by",1,1
    Text x+20,y+133,"failing to survive until the end of that match...",1,1
   EndIf
   ;win descriptions
   If charEvent(char)=1
    Text x+20,y+105,charName$(char)+"'s profile has improved significantly",1,1
    Text x+20,y+133,"by securing a victory at a high profile event!",1,1
   EndIf
   If charEvent(char)=2
    Text x+20,y+105,charName$(char)+"'s profile has improved significantly",1,1
    Text x+20,y+133,"by being the winning participant in that match!",1,1
   EndIf
   If charEvent(char)=3
    Text x+20,y+105,charName$(char)+"'s profile has improved significantly",1,1
    Text x+20,y+133,"by defending the World Championship in that match!",1,1
   EndIf
   If charEvent(char)=4
    Text x+20,y+105,charName$(char)+"'s profile has improved significantly",1,1
    Text x+20,y+133,"by defending the Inter Championship in that match!",1,1
   EndIf
   If charEvent(char)=5
    Text x+20,y+105,charName$(char)+"'s profile has improved significantly",1,1
    Text x+20,y+133,"by defending the Tag Championships in that match!",1,1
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
    If charFed(char)=gamFed(slot) And eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
    If charFed(char)<>gamFed(slot) And eCharged(cyc)=0 Then PlaySound sCrowd(3) : eCharged(cyc)=1
    Text x+20,y+105,charName$(char)+" has raised the profile of",1,1
    Text x+20,y+133,fedName$(charFed(char))+" by winning that match!",1,1
   EndIf
   If charEvent(char)=9
    Text x+20,y+105,charName$(char)+"'s profile has improved by",1,1
    Text x+20,y+133,"taking part in such an entertaining match!",1,1
   EndIf
   ;loss descriptions
   If charEvent(char)=10
    Text x+20,y+105,charName$(char)+"'s profile has suffered considerably",1,1
    Text x+20,y+133,"by bailing out of that match before it had finished!",1,1
   EndIf
   If charEvent(char)=11
    Text x+20,y+105,charName$(char)+"'s profile has suffered considerably",1,1
    Text x+20,y+133,"by incurring a loss at a high profile event...",1,1
   EndIf
   If charEvent(char)=12
    Text x+20,y+105,charName$(char)+"'s profile has suffered considerably",1,1
    Text x+20,y+133,"by being the losing participant in that match...",1,1
   EndIf
   If charEvent(char)=13
    Text x+20,y+105,charName$(char)+"'s profile has suffered considerably",1,1
    Text x+20,y+133,"by losing to a lesser opponent in that match...",1,1
   EndIf
   If charEvent(char)=14
    Text x+20,y+105,charName$(char)+"'s profile has suffered considerably",1,1
    Text x+20,y+133,"by being defeated so easily in that match...",1,1
   EndIf
   If charEvent(char)=15
    If charFed(char)=gamFed(slot) And eCharged(cyc)=0 Then PlaySound sCrowd(5) : eCharged(cyc)=1
    If charFed(char)<>gamFed(slot) And eCharged(cyc)=0 Then PlaySound sCrowd(8) : eCharged(cyc)=1
    Text x+20,y+105,charName$(char)+" has damaged the profile of",1,1
    Text x+20,y+133,fedName$(charFed(char))+" by losing that match...",1,1
   EndIf
   If charEvent(char)=16
    Text x+20,y+105,charName$(char)+"'s profile has suffered from",1,1
    Text x+20,y+133,"taking part in such an underwhelming match...",1,1
   EndIf
   ;injury events
   If charEvent(char)=20
    Text x+20,y+105,charName$(char)+"'s real-life animosity with "+charName$(charRealEnemy(char))+"",1,1
    Text x+20,y+133,"resulted in a few stiff shots that have left "+Him$(g)+" shaken...",1,1
   EndIf
   If charEvent(char)=21
    Text x+20,y+105,charName$(char)+" incurred some serious facial damage",1,1
    Text x+20,y+133,"and will be nursing the wounds until next week...",1,1
   EndIf
   If charEvent(char)=22
    Text x+20,y+105,charName$(char)+" incurred a minor injury in that match",1,1
    Text x+20,y+133,"and will be out of action for the next "+charInjured(char)+" weeks...",1,1
   EndIf
   If charEvent(char)=23
    ChannelPitch chTheme,40000
    Text x+20,y+95,charName$(char)+" sustained a serious injury in that match",1,1
    Text x+20,y+120,"and will be out of action for the next "+charInjured(char)+" weeks!",1,1
    Text x+20,y+145,"Even then, "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
   EndIf
   If charEvent(char)=24
    ChannelPitch chTheme,40000
    Text x+20,y+95,charName$(char)+" sustained an extremely serious injury in that match.",1,1
    Text x+20,y+120,He$(g)+" was rushed to hospital, where it's feared "+Lower$(He$(g))+" may be paralysed!",1,1
    Text x+20,y+145,His$(g)+" wrestling career is almost certainly over...",1,1
   EndIf
   If charEvent(char)=25
    ChannelPitch chTheme,40000
    Text x+20,y+95,charName$(char)+" sustained an extremely serious injury in that match.",1,1
    Text x+20,y+120,"Despite their best efforts, medics were not able to resuscitate "+Lower$(Him$(g))+".",1,1
    Text x+20,y+145,charName$(char)+" has died as a result of "+Lower$(His$(g))+" injuries. "+He$(g)+" was "+charAge(char)+"...",1,1
   EndIf
   If charEvent(char)=26
    Text x+20,y+105,"It seems "+charName$(char)+"'s injury was a false alarm!",1,1
    Text x+20,y+133,"On closer inspection, there was nothing to worry about...",1,1
   EndIf
   ;stipulation acknowledgements 
   If charEvent(char)=30
    If eCharged(cyc)=0 Then PlaySound sCrowd(2) : eCharged(cyc)=1
    Text x+20,y+120,"That match established "+charName$(char)+" as a Face...",1,1
   EndIf
   If charEvent(char)=31
    If eCharged(cyc)=0 Then PlaySound sCrowd(3) : eCharged(cyc)=1
    Text x+20,y+120,"That match established "+charName$(char)+" as a Heel...",1,1
   EndIf 
   If charEvent(char)=32
    If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
    Text x+20,y+105,"Congratulations to "+charName$(char)+" for becoming",1,1
    Text x+20,y+133,"the World Champion of "+fedName$(fed)+"!",1,1
   EndIf
   If charEvent(char)=33
    If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
    Text x+20,y+105,"Congratulations to "+charName$(char)+" for becoming",1,1
    Text x+20,y+133,"the Inter Champion of "+fedName$(fed)+"!",1,1
   EndIf
   If charEvent(char)=34
    If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
    Text x+20,y+105,"Congratulations to "+charName$(char)+" for becoming one",1,1
    Text x+20,y+133,"of the Tag Champions of "+fedName$(fed)+"!",1,1
   EndIf
   If charEvent(char)=35
    If eCharged(cyc)=0 Then PlaySound sCrowd(8) : eCharged(cyc)=1
    Text x+20,y+105,charName$(char)+" has shaved "+Lower$(His$(g))+" head to sell",1,1
    Text x+20,y+133,"the 'Hair Vs Hair' stipulation of that match!",1,1
   EndIf
   If charEvent(char)=36
    If eCharged(cyc)=0 Then PlaySound sCrowd(6) : eCharged(cyc)=1
    Text x+20,y+105,charName$(char)+" must stay off screen for a month",1,1
    Text x+20,y+133,"to sell the retirement stipulation of that match!",1,1
   EndIf
   If charEvent(char)=37
    If eCharged(cyc)=0 Then PlaySound sCrowd(8) : eCharged(cyc)=1
    Text x+20,y+105,charName$(char)+" was embarrassed to take",1,1
    Text x+20,y+133,"part in a promo that didn't make sense!",1,1
   EndIf   
   If charEvent(char)=38
    If eCharged(cyc)=0 Then PlaySound sCrowd(8) : eCharged(cyc)=1
    Text x+20,y+105,charName$(char)+" embarrassed "+Him$(g)+"self by",1,1
    Text x+20,y+133,"stumbling over the words in that promo!",1,1
   EndIf
   If charEvent(char)=39
    If eCharged(cyc)=0 Then PlaySound sCrowd(7) : eCharged(cyc)=1
    Text x+20,y+105,charName$(char)+"'s controversial comments",1,1
    Text x+20,y+133,"have made "+Him$(g)+" the talk of the industry!",1,1
   EndIf
   If charEvent(char)=40
    If eCharged(cyc)=0 Then PlaySound sCash : fedBank(fed)=fedBank(fed)+negPayOff : eCharged(cyc)=1
    Text x+20,y+105,"Bullhorn Beer paid us $"+GetFigure$(negPayOff)+" for that endorsement,",1,1
    Text x+20,y+133,"but "+charName$(char)+"'s reputation has been damaged!",1,1
   EndIf
   ;random events
   If charEvent(char)=50
    Text x+20,y+105,charName$(char)+" is a little annoyed about",1,1
    Text x+20,y+133,"having to work again on the same night...",1,1
   EndIf
   If charEvent(char)=51
    Text x+20,y+105,charName$(char)+" was upset about the outcome of",1,1
    Text x+20,y+133,"that match and has stormed out of the arena!",1,1
   EndIf
   If charEvent(char)=52
    Text x+20,y+105,charName$(char)+" went home early after that match!",1,1
    Text x+20,y+133,He$(g)+" won't be available for the rest of the night...",1,1
   EndIf
   If charEvent(char)=53
    Text x+20,y+105,charName$(char)+" was frustrated by the",1,1
    Text x+20,y+133,"tame nature of that match...",1,1
   EndIf
   If charEvent(char)=54
    Text x+20,y+105,charName$(char)+" was uncomfortable with the",1,1
    Text x+20,y+133,"violent nature of that match...",1,1
   EndIf
   If charEvent(char)=55
    Text x+20,y+105,charName$(char)+" has fallen out with "+charName$(charRealEnemy(char)),1,1
    Text x+20,y+133,"over an incident that occurred in that match!",1,1
   EndIf
   If charEvent(char)=56
    Text x+20,y+105,charName$(char)+" and "+charName$(charRealFriend(char))+" seem to have",1,1
    Text x+20,y+133,"become good friends after working that match!",1,1
   EndIf
   ;career milestones
   If charEvent(char)=100
    If eCharged(cyc)=0 Then PlaySound sCrowd(6) : PlaySound sCrowd(9) : eCharged(cyc)=1
    Text x+20,y+105,"Congratulations to "+charName$(char)+" for becoming",1,1
    Text x+20,y+133,"the NEW booker of "+fedName$(fed)+"!",1,1
   EndIf
   If charEvent(char)=101
    If eCharged(cyc)=0 Then PlaySound sCrowd(8) : eCharged(cyc)=1
    Text x+20,y+105,charName$(char)+" is furious about losing "+Lower$(His$(g)),1,1
    Text x+20,y+133,"job as the booker of "+fedName$(fed)+"!",1,1
   EndIf
   If charEvent(char)=102
    If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
    Text x+20,y+105,charName$(char)+"'s reign at "+fedName$(fed),1,1
    Text x+20,y+133,"has come to an end. Thanks for the memories!",1,1
   EndIf
   If charEvent(char)=103
    If eCharged(cyc)=0 Then PlaySound sCrowd(6) : PlaySound sCrowd(9) : eCharged(cyc)=1
    Text x+20,y+105,"Congratulations to "+charName$(char)+" for taking",1,1
    Text x+20,y+133,fedName$(fed)+" to the top of the TV ratings!",1,1
   EndIf
   If charEvent(char)=104
    If eCharged(cyc)=0 Then PlaySound sCrowd(9) : eCharged(cyc)=1
    Text x+20,y+105,fedName$(charFed(char))+" thwarted the",1,1
    Text x+20,y+133,"attempt to sabotage tonight's show!",1,1
   EndIf
   If charEvent(char)=105
    If eCharged(cyc)=0 Then PlaySound sCrowd(3) : eCharged(cyc)=1
    Text x+20,y+105,fedName$(charFed(char))+" proceeded to",1,1
    Text x+20,y+133,"ruin the venue for tonight's show!",1,1
    ChannelPitch chTheme,40000
   EndIf
  EndIf
  ;prompt
  If foc=10 And gotim>50
   SetFont font(1)
   Outline(">>> CLICK or ESCAPE to proceed >>>",x,y+190,120,120,120,250,250,250)
  EndIf
 EndIf
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
FreeImage gPhoto
;remove productions
If matchPromo=50
 For count=2 To 15
  gamProd(slot,count)=0
 Next
EndIf
;proceed
screen=15
If screenAgenda=10 Then screen=54
;force retirement!
If matchPromo=51 Or charFed(gamChar(slot))=9 Then screen=22 
;risk post-match meetings
If screenAgenda<>10 And screen<>22 
 RiskLateMeetings()
 If screen<>53 And gamSegments(slot)>0 Then RiskCasualMeetings(10)
EndIf
End Function

;/////////////////////////////////////////////////////////////////////////////////////
;------------------------------ RELATED FUNCTIONS ------------------------------------
;/////////////////////////////////////////////////////////////////////////////////////

;RESET OLD VALUES 
Function ResetOldValues(char)
 charOldPop(char)=charPop(char)
 charOldStr(char)=charStr(char)
 charOldSkl(char)=charSkl(char)
 charOldAgl(char)=charAgl(char)
 charOldStam(char)=charStam(char)
 charOldTough(char)=charTough(char)
 charOldAtt(char)=charAtt(char)
 charOldHap(char)=charHap(char)
End Function

;RESET NEW VALUES
Function ResetNewValues(char)
 charNewHealth(char)=charHealth(char)
 charNewPop(char)=charPop(char)
 charNewStr(char)=charStr(char)
 charNewSkl(char)=charSkl(char)
 charNewAgl(char)=charAgl(char)
 charNewStam(char)=charStam(char)
 charNewTough(char)=charTough(char)
 charNewAtt(char)=charAtt(char)
 charNewHap(char)=charHap(char)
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

;ALTER STATS PROCESS
Function AlterStats(char)
 ;health
 If foc=1 And keytim=0
  If charNewHealth(char)<charHealth(char)-20 Or charNewHealth(char)>charHealth(char)+20 Then range=5 Else range=1
  If charHealth(char)<charNewHealth(char) Then charHealth(char)=charHealth(char)+range : keytim=4
  If charHealth(char)>charNewHealth(char) Then charHealth(char)=charHealth(char)-range : keytim=4
  If charHealth(char)=charNewHealth(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
 EndIf
 ;popularity
 If foc=2 And keytim=0
  If charNewPop(char)<charPop(char)-20 Or charNewPop(char)>charPop(char)+20 Then range=5 Else range=1
  If charPop(char)<charNewPop(char) Then charPop(char)=charPop(char)+range : PlaySound sMenuBrowse : keytim=8
  If charPop(char)>charNewPop(char) Then charPop(char)=charPop(char)-range : PlaySound sMenuBrowse : keytim=8
  If charPop(char)=charNewPop(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
 EndIf
 ;strength
 If foc=3 And keytim=0
  If charNewStr(char)<charStr(char)-20 Or charNewStr(char)>charStr(char)+20 Then range=5 Else range=1
  If charStr(char)<charNewStr(char) Then charStr(char)=charStr(char)+range : PlaySound sMenuBrowse : keytim=8
  If charStr(char)>charNewStr(char) Then charStr(char)=charStr(char)-range : PlaySound sMenuBrowse : keytim=8
  If charStr(char)=charNewStr(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
 EndIf
 ;skill
 If foc=4 And keytim=0
  If charNewSkl(char)<charSkl(char)-20 Or charNewSkl(char)>charSkl(char)+20 Then range=5 Else range=1
  If charSkl(char)<charNewSkl(char) Then charSkl(char)=charSkl(char)+range : PlaySound sMenuBrowse : keytim=8
  If charSkl(char)>charNewSkl(char) Then charSkl(char)=charSkl(char)-range : PlaySound sMenuBrowse : keytim=8
  If charSkl(char)=charNewSkl(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
 EndIf
 ;agility
 If foc=5 And keytim=0
  If charNewAgl(char)<charAgl(char)-20 Or charNewAgl(char)>charAgl(char)+20 Then range=5 Else range=1
  If charAgl(char)<charNewAgl(char) Then charAgl(char)=charAgl(char)+range : PlaySound sMenuBrowse : keytim=8
  If charAgl(char)>charNewAgl(char) Then charAgl(char)=charAgl(char)-range : PlaySound sMenuBrowse : keytim=8
  If charAgl(char)=charNewAgl(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
 EndIf
 ;stamina
 If foc=6 And keytim=0
  If charNewStam(char)<charStam(char)-20 Or charNewStam(char)>charStam(char)+20 Then range=5 Else range=1
  If charStam(char)<charNewStam(char) Then charStam(char)=charStam(char)+range : PlaySound sMenuBrowse : keytim=8
  If charStam(char)>charNewStam(char) Then charStam(char)=charStam(char)-range : PlaySound sMenuBrowse : keytim=8
  If charStam(char)=charNewStam(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
 EndIf
 ;toughness
 If foc=7 And keytim=0
  If charNewTough(char)<charTough(char)-20 Or charNewTough(char)>charTough(char)+20 Then range=5 Else range=1
  If charTough(char)<charNewTough(char) Then charTough(char)=charTough(char)+range : PlaySound sMenuBrowse : keytim=8
  If charTough(char)>charNewTough(char) Then charTough(char)=charTough(char)-range : PlaySound sMenuBrowse : keytim=8
  If charTough(char)=charNewTough(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
 EndIf
 ;attitude
 If foc=8 And keytim=0
  If charNewAtt(char)<charAtt(char)-20 Or charNewAtt(char)>charAtt(char)+20 Then range=5 Else range=1
  If charAtt(char)<charNewAtt(char) Then charAtt(char)=charAtt(char)+range : PlaySound sMenuBrowse : keytim=8
  If charAtt(char)>charNewAtt(char) Then charAtt(char)=charAtt(char)-range : PlaySound sMenuBrowse : keytim=8
  If charAtt(char)=charNewAtt(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
 EndIf
 ;happiness
 If foc=9 And keytim=0
  If charNewHap(char)<charHap(char)-20 Or charNewHap(char)>charHap(char)+20 Then range=5 Else range=1
  If charHap(char)<charNewHap(char) Then charHap(char)=charHap(char)+range : PlaySound sMenuBrowse : keytim=8
  If charHap(char)>charNewHap(char) Then charHap(char)=charHap(char)-range : PlaySound sMenuBrowse : keytim=8
  If charHap(char)=charNewHap(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
 EndIf
End Function

;ALTER STATS PROCESS
Function AlterFedStats(cyc)
 ;popularity
 If foc=1 And keytim=0
  If fedNewPop(cyc)<fedPop(cyc)-20 Or fedNewPop(cyc)>fedPop(cyc)+20 Then range=5 Else range=1
  If fedPop(cyc)<fedNewPop(cyc) Then fedPop(cyc)=fedPop(cyc)+range : PlaySound sMenuBrowse : keytim=8
  If fedPop(cyc)>fedNewPop(cyc) Then fedPop(cyc)=fedPop(cyc)-range : PlaySound sMenuBrowse : keytim=8
  If fedPop(cyc)=fedNewPop(cyc) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
 EndIf
 ;reputation
 If foc=2 And keytim=0
  If fedNewRep(cyc)<fedRep(cyc)-20 Or fedNewRep(cyc)>fedRep(cyc)+20 Then range=5 Else range=1
  If fedRep(cyc)<fedNewRep(cyc) Then fedRep(cyc)=fedRep(cyc)+range : PlaySound sMenuBrowse : keytim=8
  If fedRep(cyc)>fedNewRep(cyc) Then fedRep(cyc)=fedRep(cyc)-range : PlaySound sMenuBrowse : keytim=8
  If fedRep(cyc)=fedNewRep(cyc) And keytim=0 Then foc=10 : keytim=20 : PlaySound sMenuSelect
 EndIf
End Function

;CHECK ALTERED VALUES
Function CheckNewValues(char)
 If charNewHealth(char)>100 Then charNewHealth(char)=100
 If charNewHealth(char)<0 Then charNewHealth(char)=0
 If charNewPop(char)>99 Then charNewPop(char)=99
 If charNewPop(char)<30 Then charNewPop(char)=30
 If charNewStr(char)>99 Then charNewStr(char)=99
 If charNewStr(char)<30 Then charNewStr(char)=30
 If charNewSkl(char)>99 Then charNewSkl(char)=99
 If charNewSkl(char)<30 Then charNewSkl(char)=30
 If charNewAgl(char)>99 Then charNewAgl(char)=99
 If charNewAgl(char)<30 Then charNewAgl(char)=30
 If charNewStam(char)>99 Then charNewStam(char)=99
 If charNewStam(char)<30 Then charNewStam(char)=30
 If charNewTough(char)>99 Then charNewTough(char)=99
 If charNewTough(char)<30 Then charNewTough(char)=30
 If charNewAtt(char)>99 Then charNewAtt(char)=99
 If charNewAtt(char)<30 Then charNewAtt(char)=30
 If charNewHap(char)>99 Then charNewHap(char)=99
 If charNewHap(char)<30 Then charNewHap(char)=30
End Function

;CHECK FED LIMITS
Function CheckFedLimits(cyc)
 ;standard limits
 If fedPop(cyc)<30 Then fedPop(cyc)=30 
 If fedPop(cyc)>99 Then fedPop(cyc)=99
 If fedRep(cyc)<30 Then fedRep(cyc)=30
 If fedRep(cyc)>99 Then fedRep(cyc)=99
 ;new limits
 If fedNewPop(cyc)>99 Then fedNewPop(cyc)=99
 If fedNewPop(cyc)<1 Then fedNewPop(cyc)=1
 If fedNewRep(cyc)>99 Then fedNewRep(cyc)=99
 If fedNewRep(cyc)<1 Then fedNewRep(cyc)=1
End Function

;FIND TOP FED
Function FindTopFed()
 hi=0 : leader=0
 For count=1 To 6
  If fedPop(count)>hi Then leader=count : hi=fedPop(count)
 Next
 Return leader
End Function

;HIGHLIGHT STAT CHANGES
Function HighlightStats()
 x=rX#(170) : y=rY#(25)
 Color 250,130,60
 If foc=1 Then Rect x-41,y+4,102,7,0
 If foc=2 Then Rect x-92,y+14,96,15,0
 If foc=3 Then Rect x-82,y+29,86,15,0
 If foc=4 Then Rect x-54,y+44,58,15,0
 If foc=5 Then Rect x-68,y+59,72,15,0
 If foc=6 Then Rect x+24,y+14,84,15,0
 If foc=7 Then Rect x+8,y+29,100,15,0
 If foc=8 Then Rect x+26,y+44,82,15,0
 If foc=9 Then Rect x+10,y+59,98,15,0
End Function

;HIGHLIGHT FED STAT CHANGES
Function HighlightFedStats()
 x=rX#(180) : y=rY#(35)
 Color 250,130,60
 If foc=1 Then Rect x-79,y+13,135,17,0
 If foc=2 Then Rect x-81,y+29,137,17,0
End Function

;SHOW STAT PROGRESS
Function ShowStatProgress(char)
 SetFont font(0)
 x=rX#(170) : y=rY#(25)
 StatProgress(x+3,y+21,charOldPop(char),charPop(char))
 StatProgress(x+3,y+36,charOldStr(char),charStr(char))
 StatProgress(x+3,y+51,charOldSkl(char),charSkl(char))
 StatProgress(x+3,y+66,charOldAgl(char),charAgl(char))
 StatProgress(x+107,y+21,charOldStam(char),charStam(char))
 StatProgress(x+107,y+36,charOldTough(char),charTough(char))
 StatProgress(x+107,y+51,charOldAtt(char),charAtt(char))
 StatProgress(x+107,y+66,charOldHap(char),charHap(char))
End Function

;STAT PROGRESS
Function StatProgress(x,y,oldValue,newValue)
 differ=newValue-oldValue
 If differ>0 Then OutlineStraight("+"+differ,x+2,y+2,0,0,0,0,0,0) : OutlineStraight("+"+differ,x,y,0,0,0,0,225,0)
 If differ<0 Then OutlineStraight(differ,x+2,y+2,0,0,0,0,0,0) : OutlineStraight(differ,x,y,0,0,0,225,0,0)
End Function

;FIND SQUASH RESULT
Function FindSquash()
 squash=0
 If no_wrestlers=2 And matchWinner>0 And matchLoser>0 And matchWinStyle>0 And charPop(pChar(matchLoser))>charPop(pChar(matchWinner))-10
  ;substantial health difference
  If matchMins=<3+optHealth
   If optHealth=0 And pHealth(matchWinner)>pHealth(matchLoser)+25 Then squash=1
   If optHealth=1 And pHealth(matchWinner)>pHealth(matchLoser)+50 Then squash=1
   If optHealth=2 And pHealth(matchWinner)>pHealth(matchLoser)+75 Then squash=1
  EndIf
  ;quick finish
  If matchMins=<optHealth Then squash=1
 EndIf
 Return squash
End Function

;GET NEW NAME
Function GetNewName$()
 name$=""
 randy=Rnd(2,30)
 If randy=2 Then name$=movName$(Rnd(1,no_moves))
 If randy=3 Then name$="Moonwalker"
 If randy=4 Then name$="Piston Pecker"
 If randy=5 Then name$="Filthy Akira"
 If randy=6 Then name$="Sinistar"
 If randy=7 Then name$="Powder Puff"
 If randy=8 Then name$=fedShortName$(fed)+"'s Pride"
 If randy=9 Then name$="Fanny Insense"
 If randy=10 Then name$="Super Bobo"
 If randy=11 Then name$="Kama Sutra"
 If randy=12 Then name$="The Crazy Jew"
 If randy=13 Then name$="Bone Bender"  
 If randy=14 Then name$="Slick Mystery"
 If randy=15 Then name$="God's Son"
 If randy=16 Then name$="Hey Zeus"
 If randy=17 Then name$="Monster Mundane"
 If randy=18 Then name$="Othello" 
 If randy=19 Then name$="Centurian"
 If randy=20 Then name$="Rising Son" 
 If randy=21 Then name$="Mr Bigtime"
 If randy=22 Then name$="Showtime"
 If randy=23 Then name$="Rope Burn"
 If randy=24 Then name$="The Hustler"
 If randy=25 Then name$="The Democrat" 
 If randy=26 Then name$="The Republican"
 If randy=27 Then name$="Ding-a-Ling" 
 If randy=28 Then name$="Machismo" 
 If randy=29 Then name$="Contract Killer"
 If randy=30 Then name$="Peek-a-boo" 
 Return name$
End Function

;CHANGE COSTUME
Function ChangeCostume(char)
 ;get target
 Repeat
  idol=Rnd(1,no_chars)
 Until idol<>char And GetRace(idol)=GetRace(char) And DesignatedRef(idol)=0
 ;copy target
 hatter=Rnd(-2,1)
 If ModelType(char,1)=ModelType(idol,1) Then charModel(char,1)=charModel(idol,1)
 If hatter=1
  If charHairStyle(char,1)>0 Then charHairStyle(char,1)=charHairStyle(idol,1)
  charHat(char,1)=charHat(idol,1)
  charSpecs(char,1)=charSpecs(idol,1)
 EndIf
 charBody(char,1)=charBody(idol,1)
 charLeftArm(char,1)=charLeftArm(idol,1)
 charRightArm(char,1)=charRightArm(idol,1)
 charLegs(char,1)=charLegs(idol,1)
 For col=1 To 3
  If hatter=1
   charHatCol(char,col,1)=charHatCol(idol,col,1)
   charSpecsCol(char,col,1)=charSpecsCol(idol,col,1)
  EndIf
  charFaceCol(char,col,1)=charFaceCol(idol,col,1)
  charBodyCol(char,col,1)=charBodyCol(idol,col,1)
  charLeftArmCol(char,col,1)=charLeftArmCol(idol,col,1)
  charRightArmCol(char,col,1)=charRightArmCol(idol,col,1)
  charLegsCol(char,col,1)=charLegsCol(idol,col,1)
 Next
 If hatter=<0 Then charHat(char,1)=0 : charSpecs(char,1)=0
End Function