;//////////////////////////////////////////////////////////////////////////////
;---------------------------- POPSCENE 2: NEWS REPORTS ------------------------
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
x1=-150 : x2=850
go=0 : gotim=0 : keytim=0
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames 
	
    ;PORTAL
    gotim=gotim+1
	If gotim>20
	 If KeyDown(1) Or MouseDown(1) Then go=1
	EndIf
	If gotim>500 Then go=1 
	;swing in boxes
	x1=x1+20
	If x1>(rX#(400)-50)-75 Then x1=(rX#(400)-50)-75
	x2=x2-20
	If x2<(rX#(400)-50)+75 Then x2=(rX#(400)-50)+75
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 y=250
 DrawImage gLogo(1),rX#(400),rY#(y)
 DrawImage gMDickie,rX#(400),rY#(530)
 ;date boxes
 If x1<(rX#(400)-50)-75 And x2>(rX#(400)-50)+75
  DrawImage gMenu(1),rX#(x1),rY#(y)+191
  SqueezeFont("New Week",150,18)
  Outline("New Week",rX#(x1),rY#(y)+190,150,150,150,0,0,175)
  DrawImage gMenu(5),rX#(x2),rY#(y)+191
  SqueezeFont(textWeek$(GetWeek(gamDate))+" of "+textMonth$(GetMonth(gamDate)),150,18)
  Outline(textWeek$(GetWeek(gamDate))+" of "+textMonth$(GetMonth(gamDate)),rX#(x2),rY#(y)+190,0,0,75,255,255,255)
 Else
  DrawOption(-1,rX#(400)-50,rY#(y)+191,"New Week",textWeek$(GetWeek(gamDate))+" of "+textMonth$(GetMonth(gamDate)))
 EndIf
 ;cursor
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;proceed to charts/reviews
FreeTimer timer
screen=28
If albumRelease(gamAlbum)=>1 And albumRelease(gamAlbum)=<14 And songState(gamAlbum,albumRelease(gamAlbum))<2 Then screen=31
If albumRelease(gamAlbum)=99 And albumState(gamAlbum)<2 Then screen=32
End Function

;------------------------------------------------------------------
;///////////////////// ADVANCE DATE PROCESS ///////////////////////
;------------------------------------------------------------------
Function AdvanceDate()
 ;inspire new destinies
 SeedRnd(MilliSecs())
 ;advance date
 gamDate=gamDate+1
 If gamDate>48 
  gamDate=1 : gamYear=gamYear+1
  For char=1 To no_chars
   If charFed(char)=<5 Then charAge(char)=charAge(char)+1
  Next
  ResetSchedule(1)
 EndIf
 ;expire agreements
 gamFatality=0
 For count=1 To 50
  gamAgreement(count)=gamAgreement(count)-1
  If gamAgreement(count)<0 Then gamAgreement(count)=0
 Next
 ;CHARACTER DEVELOPMENTS
 For char=1 To no_chars
  ;contract status
  ResetOldValues(char)
  charExperience(char,charFed(char))=charExperience(char,charFed(char))+1
  If charBand(char)=gamChar Then charExperience(char,0)=charExperience(char,0)+1
  charOldVacant(char)=charVacant(char)
  charVacant(char)=charVacant(char)-1
  If charVacant(char)<0 Or charBand(char)<>gamChar Then charVacant(char)=0
  charContract(char)=charContract(char)-1
  If charContract(char)<0 Then charContract(char)=0
  gamNegotiated(char)=0
  ;stat fluctuations
  If char<>gamChar And charBand(char)<>gamChar And charFed(char)=<5
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charPopularity(char)=charPopularity(char)+Rnd(-1,1);PursueValue(charPopularity(char),statLevel(level),1)
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charReputation(char)=charReputation(char)+Rnd(-1,1);PursueValue(charReputation(char),statLevel(level),1)
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charAttitude(char)=charAttitude(char)+Rnd(-1,1);PursueValue(charAttitude(char),statLevel(level),1)
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charHappiness(char)=charHappiness(char)+Rnd(-1,1);PursueValue(charHappiness(char),statLevel(level),1)
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charProduce(char)=charProduce(char)+Rnd(-1,1);PursueValue(charProduce(char),statLevel(level),1)
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charWriting(char)=charWriting(char)+Rnd(-1,1);PursueValue(charWriting(char),statLevel(level),1)
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charPerform(char)=charPerform(char)+Rnd(-1,1);PursueValue(charPerform(char),statLevel(level),1)
   randy=Rnd(0,10) : level=Rnd(1,6)
   If randy=0 Then charTalent(char)=charTalent(char)+Rnd(-1,1);PursueValue(charTalent(char),statLevel(level),1)
  EndIf
  ;develop relationships
  charRelationship(char,char)=0
  For v=1 To no_chars
   If charRelationship(char,v)>0 Then charRelationship(char,v)=charRelationship(char,v)+1
   If charRelationship(char,v)<0 Then charRelationship(char,v)=charRelationship(char,v)-1
   randy=Rnd(0,100-MakePositive#(charRelationship(char,v)))
   If randy=0 And (charRelationship(char,v)>4 Or charRelationship(char,v)<-4) Then charRelationship(char,v)=0
  Next 
  ;expire agreements
  For count=1 To 50
   charAgreement(char,count)=charAgreement(char,count)-1
   If charAgreement(char,count)<0 Then charAgreement(char,count)=0
  Next
  ;check changes
  CheckLimits(char)
  ResetNewValues(char)
 Next
 ;LABEL DEVELOPMENTS
 For label=1 To 6
  ;store old values
  fedOldPopularity(label)=fedPopularity(label)
  fedOldReputation(label)=fedReputation(label)
  ;fluctuate values
  If label=<4
   randy=Rnd(0,2) : level=Rnd(2,6)
   If randy=0 Then fedPopularity(label)=fedPopularity(label)+Rnd(-1,1);PursueValue(fedPopularity(label),statLevel(level),1)
   randy=Rnd(0,2) : level=Rnd(2,6)
   If randy=0 Then fedReputation(label)=fedReputation(label)+Rnd(-1,1);PursueValue(fedReputation(label),statLevel(level),1)
   ;finances
   factor=Rnd(10,20)
   casher=fedBank(label)/factor
   casher=RoundOff(casher,1000)
   If casher<1000 Then casher=1000
   randy=Rnd(-2,2)
   If (randy<0 Or fedBank(label)>2000000) And fedBank(label)>100000 Then fedBank(label)=fedBank(label)-casher
   If (randy>0 Or fedBank(label)<100000) And fedBank(label)<2000000 Then fedBank(label)=fedBank(label)+casher
   If fedBank(label)<0 Then fedBank(label)=0
  EndIf
  ;check limits
  CheckFedLimits(label)
 Next
 ;rank labels
 RankLabels()
 ;UPDATE RECORD SALES
 gamSales=0
 For album=1 To 10
  ;single sales
  If albumRelease(album)=>1 And albumRelease(album)=<14
   If album=gamAlbum Then gamSales=CalculateSales(gamChar,songPopValue(album,albumRelease(album)),songArtValue(album,albumRelease(album)))
   faller=8-songArt(album,albumRelease(album))
   If charFed(gamChar)=5 Then faller=faller*2
   songPopValue(album,albumRelease(album))=songPopValue(album,albumRelease(album))-Rnd(faller,faller*2) 
   faller=8-songPop(album,albumRelease(album))
   If charFed(gamChar)=5 Then faller=faller*2
   songArtValue(album,albumRelease(album))=songArtValue(album,albumRelease(album))-Rnd(faller/2,faller)
   songSales(album,albumRelease(album))=songSales(album,albumRelease(album))+gamSales
  EndIf
  ;album sales
  If albumRelease(album)=99
   If album=gamAlbum Then gamSales=CalculateSales(gamChar,albumPopValue(album),albumArtValue(album))
   faller=7-GetAlbumScore(album,2)
   If charFed(gamChar)=5 Then faller=faller*2
   albumPopValue(album)=albumPopValue(album)-Rnd(faller,faller*2)
   faller=7-GetAlbumScore(album,1)
   If charFed(gamChar)=5 Then faller=faller*2
   albumArtValue(album)=albumArtValue(album)-Rnd(faller/2,faller)
   albumSales(album)=albumSales(album)+gamSales
  EndIf
 Next
 ;UPDATE CHARTS
 For count=2 To 50
  ;wear down existing entries
  chartPopValue(count)=chartPopValue(count)-Rnd(5,15)
  If chartPopValue(count)<0 Then chartPopValue(count)=0
  chartArtValue(count)=chartArtValue(count)-Rnd(2,10)
  If chartArtValue(count)<0 Then chartArtValue(count)=0
  ;replace redundant entries
  randy=Rnd(0,10)
  If randy=<1 And chartPopValue(count)<10
   Repeat
    newbie=Rnd(1,no_chars)
   Until charBand(newbie)<>gamChar
   chartChar(count)=newbie
   chartTitle$(count)=textSongTitle$(Rnd(1,no_songtitles))
   chartPopValue(count)=Rnd(50,100)
   chartArtValue(count)=Rnd(50,100)
   chartRank(count)=0
  EndIf
  ;clock up sales
  chartSales(count)=CalculateSales(chartChar(count),chartPopValue(count),chartArtValue(count)) 
 Next 
 ;bind to player
 chartChar(1)=gamChar
 If albumRelease(gamAlbum)=>1 And albumRelease(gamAlbum)=<14
  chartTitle$(1)=songTitle$(gamAlbum,albumRelease(gamAlbum))
 EndIf
 If albumRelease(gamAlbum)=99 Then chartTitle$(1)=albumTitle$(gamAlbum)
 chartSales(1)=gamSales
End Function

;--------------------------------------------------------------------
;////////////////////// FIND EVENTS FOR NEWS ////////////////////////
;--------------------------------------------------------------------
Function FindEvents()
 ;reset events
 no_events=0
 For count=1 To 200
  eEvent(count)=0 : eChar(count)=0 : eFoc(count)=10
  eVariable(count)=0 : eCharged(count)=0
 Next
 ;SCAN ROSTER FOR EVENTS
For fed=1 To 5
 For cyc=1 To fedSize(fed)
  char=fedRoster(fed,cyc)
  charEvent(char)=0 : charUpdated(char)=0
  ResetNewValues(char)
  ;1-10: FATALITIES
  If char<>gamChar And fedSize(fed)>5 And fedSize(6)<12
   randy=Rnd(0,5000)
   If randy=0 Then AddEvent(char,1) ;death from accident
   randy=Rnd(0,charAttitude(char)*500)
   If randy=0 Then AddEvent(char,2) ;hedonistic death
   If randy=1 Then AddEvent(char,3) ;violent death
   randy=Rnd(0,charHappiness(char)*charHappiness(char))
   If randy=0 Then AddEvent(char,4) ;death from suicide
   randy=Rnd(0,300000)
   If randy=<charAge(char) And charAge(char)=>50 Then AddEvent(char,5) ;death from old age
  EndIf
  ;10-30: CONTRACT ISSUES
  If charContract(char)=0 And char<>gamChar And charBand(char)<>gamChar
   ;assess chances
   chance=50
   If fed=5 And char<>fedBooker(fed)
    chance=(90-GetValue(char))*10
    If fedSize(5)=<16 Then chance=chance*2 
    If fedSize(5)>32 Then chance=chance/2
    If chance<10 Then chance=10
   EndIf
   randy=Rnd(0,chance)
   ;renew contract
   If (fed<>5 Or char=fedBooker(fed))
    If (randy=<1 And fedSize(fed)<optRosterLim) Or (randy=<3 And fedSize(fed)=<28) Then AddEvent(char,11)
   EndIf
   ;move elsewhere
   If fedSize(fed)>5
    If randy=4 Or (randy=5 And fedSize(fed)>32) Then AddEvent(char,12)
   EndIf
   ;released
   If fed<>5 And fedSize(5)<32 And char<>fedBooker(fed) And GetValue(char)<fedPopularity(fed)-5
    If randy=6 Or (randy=7 And fedSize(fed)>32) Or (randy=8 And fedSize(5)<28)
     AddEvent(char,13) 
    EndIf 
   EndIf
  EndIf
  ;return from absence
  If charBand(char)=gamChar And charVacant(char)=0 And charOldVacant(char)>0 Then AddEvent(char,14) 
  ;contract status
  If char=gamChar And charFed(char)=<4
   If charContract(char)=1 Then AddEvent(char,15) ;yours expires soon
   If charContract(char)=0 Then AddEvent(char,16) ;yours expired 
  EndIf 
  If charBand(char)=gamChar And char<>gamChar
   If charContract(char)=1 Then AddEvent(char,17) ;band member expires soon
   If charContract(char)=0 Then AddEvent(char,18) ;band member expired 
  EndIf
  If charBand(char)<>gamChar And charFed(char)<>charFed(gamChar) And charFed(char)=<5
   randy=Rnd(0,5)
   If randy=0 And charContract(char)=1 Then AddEvent(char,19) ;poach suggestion
  EndIf
  ;reaction to trades
  If charTradeReaction(char)<>0
   chance=10
   If charBand(char)=gamChar Or charBand(MakePositive#(charTradeReaction(char)))=gamChar Then chance=chance/2
   randy=Rnd(0,chance)
   If randy=<1
    If charTradeReaction(char)>0 Then AddEvent(char,20) ;happy about move
    If charTradeReaction(char)<0 Then AddEvent(char,21) ;unhappy about move
   Else
    If charTradeReaction(char)>0 Then charAttitude(char)=charAttitude(char)+1 : charHappiness(char)=charHappiness(char)+1
    If charTradeReaction(char)<0 Then charAttitude(char)=charAttitude(char)-1 : charHappiness(char)=charHappiness(char)-1
   EndIf
   charTradeReaction(char)=0
  EndIf
  ;band status
  If charBand(char)<>gamChar
   randy=Rnd(0,charHappiness(char)*10)
   If charBand(char)>0 And BandSize(charBand(char))>1
    If randy=<1 Then AddEvent(char,22) ;leave band
   Else
    If randy=2 Then AddEvent(char,23) ;form band 
    If randy=3 Then AddEvent(char,24) ;join band
   EndIf
  EndIf
  ;30-50: CAREER ISSUES
  ;achieved #1
  If char=chartChar(chartList(1)) And chartOldList(1)<>chartList(1) Then AddEvent(char,31) 
  If char=gamChar
   ;lifetsyle costs
   AddEvent(char,41)
   ;achieved millionaire status!
   If gamMillionaire=0 And gamBank=>1000000 Then AddEvent(char,32)
   ;new year
   If gamDate=1 Then AddEvent(char,30)
   ;single expires
   If albumRelease(gamAlbum)=>1 And albumRelease(gamAlbum)=<14
    If songPopValue(gamAlbum,albumRelease(gamAlbum))<10 Then AddEvent(char,33)
   EndIf
   ;album expires
   If albumRelease(gamAlbum)=99 And albumPopValue(gamAlbum)<10 Then AddEvent(char,34)
   ;not producing?!
   If albumProducing(gamAlbum)=0 And CountSongs(gamAlbum)<10 And albumState(gamAlbum)<2 Then AddEvent(char,35)
   ;produce new track
   workers=0
   For count=1 To 5
    member=charRoster(gamChar,count)
    If member>0 And charVacant(member)=0
     workers=workers+1
     If charRole(member)=0 Then workers=workers+Rnd(0,1)
    EndIf
   Next
   chance=2000/(4+workers)
   randy=Rnd(0,chance)
   If CountSongs(gamAlbum)=0 Then randy=0
   If randy=<AverageAttitude(gamChar) And albumProducing(gamAlbum)>0 And songState(gamAlbum,albumProducing(gamAlbum))=0 And albumState(gamAlbum)<2
    AddEvent(char,36) 
   EndIf
   ;material fluctuations
   If albumState(gamAlbum)<2
    For count=1 To 14
     If songState(gamAlbum,count)>0
      randy=Rnd(0,500)
      If randy=1 And songPop(gamAlbum,count)<5 Then eVariable(no_events+1)=count : AddEvent(char,37) ;song gains pop
      If randy=2 And songPop(gamAlbum,count)>1 Then eVariable(no_events+1)=count : AddEvent(char,38) ;song loses pop
      If randy=3 And songArt(gamAlbum,count)<5 Then eVariable(no_events+1)=count : AddEvent(char,39) ;song gains art
      If randy=4 And songArt(gamAlbum,count)>1 Then eVariable(no_events+1)=count : AddEvent(char,40) ;song loses art
     EndIf
    Next
   EndIf
  EndIf
  ;50-100: PERSONAL ISSUES
  If charBand(char)=gamChar And char<>gamChar
   ;tardiness
   chance=((charAttitude(char)-25)+(charHappiness(char)-25))*2
   randy=Rnd(0,chance)
   If randy=<1 Then AddEvent(char,50) ;failed to turn up
   If randy=2 Then AddEvent(char,51) ;turned up drunk
   If randy=3 Then AddEvent(char,52) ;arrested!
   randy=Rnd(0,300)
   If randy=<1 Then AddEvent(char,53) ;ill
   If randy=2 Then AddEvent(char,54) ;injured
   ;react to band members
   For count=1 To 5
    member=charRoster(gamChar,count)
    If member<>char And member<>gamChar
     chance=(charAttitude(char)-25)+(charHappiness(char)-25)
     randy=Rnd(0,chance) 
     If randy=0 And charRelationship(char,member)<0 Then eVariable(no_events+1)=member : AddEvent(char,55) ;enemy causes tension 
     If randy=1 And charRelationship(char,member)=>0 Then eVariable(no_events+1)=member : AddEvent(char,56) ;fall out with band member
     chance=(125-charAttitude(char))+(125-charHappiness(char))
     randy=Rnd(0,chance) 
     If randy=0 And charRelationship(char,member)>0 Then eVariable(no_events+1)=member : AddEvent(char,57) ;inspired by friend
     If randy=1 And charRelationship(char,member)=<0 Then eVariable(no_events+1)=member : AddEvent(char,58) ;become friends with band member
    EndIf
   Next
   ;physical changes
   randy=Rnd(0,100)
   If randy=<1 And charAge(char)=<21 And charHeight(char)<24 Then AddEvent(char,59) ;grow taller 
   If randy=2 And charBuild(char)<9 Then AddEvent(char,60) ;gain weight
   If randy=3 And charBuild(char)=>2 Then AddEvent(char,61) ;lose weight
  EndIf
  ;lack of exposure
  If charBand(char)=gamChar And (gamSchedule(gamDate-1)=0 Or charOldVacant(char)>0)
   randy=Rnd(0,10)
   If randy=0 Then AddEvent(char,62)
  EndIf 
  ;external relationships
  If char<>gamChar
   randy=Rnd(0,charAttitude(char)*10)
   If randy=<1 Then AddEvent(char,63) ;rivalry
   randy=Rnd(0,1000)
   If randy=<1 Then AddEvent(char,64) ;friendship
  EndIf
  ;spontaneous improvements
  chance=(110-charAttitude(char))*20
  If charBand(char)<>gamChar Then chance=chance*2
  randy=Rnd(0,chance)
  If randy=1 And charPopularity(char)<90 Then AddEvent(char,65) ;popularity
  If randy=2 And charReputation(char)<90 Then AddEvent(char,66) ;reputation
  If randy=3 And charAttitude(char)<90 And char<>gamChar Then AddEvent(char,67) ;attitude
  If randy=4 And charHappiness(char)<90 And char<>gamChar Then AddEvent(char,68) ;happiness
  If randy=5 And charProduce(char)<90 Then AddEvent(char,69) ;production
  If randy=6 And charWriting(char)<90 Then AddEvent(char,70) ;writing
  If randy=7 And charPerform(char)<90 Then AddEvent(char,71) ;perform
  If randy=8 And charTalent(char)<90 Then AddEvent(char,72) ;talent
  ;spontaneous deteriorations
  chance=charAttitude(char)*10
  If charBand(char)<>gamChar Then chance=chance*2
  randy=Rnd(0,chance)
  If randy=1 And charPopularity(char)>60 Then AddEvent(char,73) ;popularity
  If randy=2 And charReputation(char)>60 Then AddEvent(char,74) ;reputation
  If randy=3 And charAttitude(char)>60 And char<>gamChar Then AddEvent(char,75) ;attitude
  If randy=4 And charHappiness(char)>60 And char<>gamChar Then AddEvent(char,76) ;happiness 
  If randy=5 And charProduce(char)>60 Then AddEvent(char,77) ;production
  If randy=6 And charWriting(char)>60 Then AddEvent(char,78) ;writing
  If randy=7 And charPerform(char)>60 Then AddEvent(char,79) ;perform
  If randy=8 And charTalent(char)>60 Then AddEvent(char,80) ;talent
  ;association effects
  If charBand(char)>0
   For count=1 To 5
    member=charRoster(charBand(char),count)
    If member>0 And member<>char And charEvent(char)<>81 And charEvent(char)<>82 And charEvent(char)<>83 And charEvent(char)<>84
     chance=200
     If charBand(char)<>gamChar Then chance=chance*2
     randy=Rnd(0,chance)
     If randy=0 And charPopularity(char)=<charPopularity(member)-5 Then eVariable(no_events+1)=member : AddEvent(char,81) ;gain popularity  
     If randy=1 And charReputation(char)=<charReputation(member)-5 Then eVariable(no_events+1)=member : AddEvent(char,82) ;gain reputation 
     If randy=2 And charPopularity(char)=>charPopularity(member)+5 Then eVariable(no_events+1)=member : AddEvent(char,83) ;lose popularity
     If randy=3 And charReputation(char)=>charReputation(member)+5 Then eVariable(no_events+1)=member : AddEvent(char,84) ;lose reputation
    EndIf
   Next
  EndIf
  ;130-150: COURT CASES
  freeDate=0 : courtDate=0
  For date=gamDate To 48
   If date>gamDate And gamSchedule(date)=0 Then freeDate=date 
   If gamSchedule(date)=5 Then courtDate=1
  Next
  If char<>gamChar And freeDate>0 And courtDate=0
   ;sexual abuse
   chance=charAttitude(char)+charHappiness(char)
   randy=Rnd(1,chance)
   If randy=<GetGender(char)*2 And charBand(char)=gamChar Then AddEvent(char,131) 
   ;unfair dismissal
   chance=charAttitude(char)+charHappiness(char)
   randy=Rnd(0,chance)
   If randy=<10 And charBand(char)<>gamChar And charAgreement(char,4)>0 Then AddEvent(char,132)  
   ;imprisonment
   chance=charAttitude(char)+charHappiness(char)
   randy=Rnd(0,chance)
   If randy=<10 And charBand(char)=gamChar And charAgreement(char,5)>0 Then AddEvent(char,133)
   ;career sabotage
   chance=charAttitude(char)+charHappiness(char)
   randy=Rnd(0,chance)
   If randy=<10 And charBand(char)=gamChar And charAgreement(char,6)>0 Then AddEvent(char,134) 
   ;paternity
   chance=(charAttitude(char)+charHappiness(char))*20
   randy=Rnd(1,chance)
   If randy=<GetGender(char)*4 Then AddEvent(char,135) 
   If CountSongs(gamAlbum)>0
    ;ex-employee claims song rights
    chance=charAttitude(char)+charHappiness(char)
    randy=Rnd(0,chance)
    If randy=<10 And charBand(char)<>gamChar And charAgreement(char,4)>0 Then AddEvent(char,136)
    ;ex-boss claims song rights
    chance=charAttitude(char)+charHappiness(char)
    randy=Rnd(0,chance)
    If randy=<10 And char=fedBooker(charFed(char)) And charFed(char)<>charFed(gamChar) And gamAgreement(30+charFed(char))>0 Then AddEvent(char,137) 
    ;stranger claims song rights
    chance=(charAttitude(char)+charHappiness(char))*20
    randy=Rnd(1,chance)
    If randy=<1 Then AddEvent(char,138) 
   EndIf
  EndIf
  ;100-120: MISSION REMINDERS
  If char=gamChar And gamMission>0 Then AddEvent(char,100+gamMission) 
 Next
 ;LABEL ISSUES (200+)
 fedNewPopularity(fed)=fedPopularity(fed)
 fedNewReputation(fed)=fedReputation(fed)  
 ;buy talent
 randy=Rnd(0,fedSize(fed))
 If randy=0 And fed=<4 And fedSize(fed)=<32 Then AddEvent(0,10) 
 ;new booker
 randy=Rnd(0,1000)
 If randy=<1 Or fedBooker(fed)=0 Or charFed(fedBooker(fed))<>fed Then AddEvent(0,200)
 ;status fluctuations
 If fed=<4
  If fedRanked(fed)<fedOldRanked(fed) Then AddEvent(0,201) ;acknowledge ranking change
  randy=Rnd(0,100)
  If randy=1 And fedPopularity(fed)<90 Then AddEvent(0,202) ;major popularity boost
  If randy=2 And fedPopularity(fed)>60 Then AddEvent(0,203) ;major popularity decrease
  If randy=3 And fedReputation(fed)<90 Then AddEvent(0,204) ;major reptation boost
  If randy=4 And fedReputation(fed)>60 Then AddEvent(0,205) ;major reputation decrease
  randy=Rnd(0,500)
  If randy=0 Then AddEvent(0,206) ;whole industry improves
  If randy=1 Then AddEvent(0,207) ;whole industry suffers
 EndIf
 ;verify changes
 CheckFedLimits(fed)
 If fedNewPopularity(fed)<>fedPopularity(fed) Then fedOldPopularity(fed)=fedPopularity(fed)
 If fedNewReputation(fed)<>fedReputation(fed) Then fedOldReputation(fed)=fedReputation(fed)
 For char=1 To no_chars
  CheckLimits(char)
 Next
Next
 ;nothing to report!
 If no_events=0 Then fed=0 : AddEvent(0,0) 
End Function

;--------------------------------------------------------------------
;//////////////////// ADD AN EVENT TO THE LIST //////////////////////
;--------------------------------------------------------------------
Function AddEvent(char,event)
 If no_events<200 And (charFed(char)=<5 Or char=0)
  ;increment list
  no_events=no_events+1
  eChar(no_events)=char
  eFed(no_events)=fed
  eEvent(no_events)=event
  If char>0 Then charEvent(char)=event
  eFoc(no_events)=9
  ;newspaper make-up
  eNewspaper(no_events)=Rnd(1,1)
  If char=0 Or char=fedBooker(charFed(char))
   eBackground(no_events)=Rnd(1,3)
  Else
   eBackground(no_events)=Rnd(4,12)
  EndIf
  eAdvert(no_events,1)=Rnd(1,9)
  Repeat
   eAdvert(no_events,2)=Rnd(1,9)
  Until eAdvert(no_events,2)<>eAdvert(no_events,1)
  ;FATALITIES
  ;fatalties
  If event=>1 And event=<5
   If event=3
    its=0
    Repeat
     newbie=Rnd(1,no_chars) : its=its+1
     If its>1000 Then charRelationship(char,newbie)=-1
    Until newbie<>char And newbie<>gamChar And charRelationship(char,newbie)<0 And charFed(newbie)=<5
    eVariable(no_events)=newbie
    If charBand(newbie)=gamChar And charVacant(newbie)<4 Then charVacant(newbie)=4
   EndIf
   gamFatality=char 
   MoveChar(char,6)
   oldBand=charBand(char)
   LeaveBand(char)
   If oldBand=char Then ReconstructBand(oldBand)
  EndIf
  ;CONTRACT ISSUES
  ;bought
  If event=10 
   its=0
   Repeat
    satisfied=1 : its=its+1
    char=Rnd(1,no_chars)
    If char=gamChar Or charBand(char)=gamChar Then satisfied=0
    If charFed(char)=fed Or charFed(char)=>5 Then satisfied=0
    If fedSize(charFed(char))=<16 Then satisfied=0
    If charEvent(char)>0 Then satisfied=0
   Until satisfied=1 Or its>1000
   eVariable(no_events)=charFed(char)
   If charBand(char)>0 And BandSize(charBand(char))>1
    MoveBand(char,fed)
   Else
    MoveChar(char,fed)
    oldBand=charBand(char)
    LeaveBand(char)
    If oldBand=char Then ReconstructBand(oldBand)
   EndIf
   GenerateContract(char)
   ResetNewValues(char)
   charNewPopularity(char)=charNewPopularity(char)+1 
   charNewAttitude(char)=charNewAttitude(char)+Rnd(-1,1)
   If charNewHappiness(char)<50 Then charNewHappiness(char)=50
   charNewHappiness(char)=charNewHappiness(char)+PursueValue(charHappiness(char),100,0) 
   CheckNewValues(char)
   eChar(no_events)=char
  EndIf
  ;renew contract
  If event=11 
   GenerateContract(char)
   charNewAttitude(char)=charNewAttitude(char)+Rnd(-1,1)
   charNewHappiness(char)=charNewHappiness(char)+1;PursueValue(charHappiness(char),100,0)
  EndIf
  ;move elsewhere
  If event=12 
   Repeat
    newbie=Rnd(1,4) : satisfied=1
    randy=Rnd(0,2)
    If (randy>0 And fedSize(newbie)>30) Or fedSize(newbie)=>optRosterLim Then satisfied=0
    If newbie=fed Then satisfied=0
   Until satisfied=1
   If charBand(char)>0 And BandSize(charBand(char))>1
    MoveBand(char,newbie)
   Else
    MoveChar(char,newbie)
    oldBand=charBand(char)
    LeaveBand(char)
    If oldBand=char Then ReconstructBand(oldBand)
   EndIf
   GenerateContract(char)
   charNewAttitude(char)=charNewAttitude(char)+Rnd(-1,1)
   If charNewHappiness(char)<50 Then charNewHappiness(char)=50
   charNewHappiness(char)=charNewHappiness(char)+PursueValue(charHappiness(char),100,0)
  EndIf
  ;released
  If event=13
   If charBand(char)>0 And BandSize(charBand(char))>1
    MoveBand(char,5)
   Else
    MoveChar(char,5)
    oldBand=charBand(char)
    LeaveBand(char)
    If oldBand=char Then ReconstructBand(oldBand)
   EndIf
   GenerateContract(char)
   charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),30,0)
   charNewAttitude(char)=charNewAttitude(char)+PursueValue(charAttitude(char),30,0)
   charNewHappiness(char)=charNewHappiness(char)+PursueValue(charHappiness(char),30,0) 
  EndIf
  ;happy about move
  If event=20
   eVariable(no_events)=charTradeReaction(char)
   charNewAttitude(char)=charNewAttitude(char)+1
   charNewHappiness(char)=charNewHappiness(char)+1
  EndIf
  ;unhappy about move
  If event=21
   eVariable(no_events)=MakePositive#(charTradeReaction(char))
   charNewAttitude(char)=charNewAttitude(char)-1
   charNewHappiness(char)=charNewHappiness(char)-1
  EndIf
  ;leave band
  If event=22
   eVariable(no_events)=charBand(char)
   oldBand=charBand(char)
   LeaveBand(char)
   If oldBand=char Then ReconstructBand(oldBand)
   charNewAttitude(char)=charNewAttitude(char)-1
   charNewHappiness(char)=charNewHappiness(char)+1
  EndIf
  ;form band
  If event=23
   its=0
   Repeat
    newbie=fedRoster(fed,Rnd(1,fedSize(fed))) : satisfied=1
    If charBand(newbie)>0 And BandSize(charBand(newbie))>1 Then satisfied=0
    If newbie=char Or newbie=gamChar Or newbie=fedBooker(fed) Then satisfied=0
    its=its+1
   Until satisfied=1 Or its>1000
   If its>1000
    no_events=no_events-1
   Else
    eVariable(no_events)=newbie
    charBand(char)=char
    charBandName$(char)=textBandName$(Rnd(0,no_bandnames))
    JoinBand(newbie,char)
    charNewAttitude(char)=charNewAttitude(char)+1
    charNewHappiness(char)=charNewHappiness(char)+1
   EndIf
  EndIf
  ;join band
  If event=24
   its=0
   Repeat
    newbie=fedRoster(fed,Rnd(1,fedSize(fed))) : satisfied=1
    If charBand(newbie)<>newbie Or BandSize(charBand(newbie))=>5 Then satisfied=0
    If newbie=char Or newbie=gamChar Or newbie=fedBooker(fed) Then satisfied=0
    its=its+1
   Until satisfied=1 Or its>1000
   If its>1000
    no_events=no_events-1
   Else
    JoinBand(char,newbie)
    If Right$(charBandName$(charBand(char)),7)="'s Band" Then charBandName$(charBand(char))=textBandName$(Rnd(0,no_bandnames))
    charNewAttitude(char)=charNewAttitude(char)+1
    charNewHappiness(char)=charNewHappiness(char)+1
   EndIf
  EndIf
  ;CAREER ISSUES
  ;number one!
  If event=31 
   If char=gamChar Then fedLocked(charFed(char))=0
   charNewPopularity(char)=charNewPopularity(char)+1
   charNewReputation(char)=charNewReputation(char)+1
   charNewHappiness(char)=charNewHappiness(char)+1
   For count=1 To 5
    member=charRoster(char,count)
    If char<>member
     charPopularity(member)=charPopularity(member)+1
     charReputation(member)=charReputation(member)+1
     charHappiness(member)=charHappiness(member)+1
     CheckLimits(member)
    EndIf
   Next
  EndIf
  ;millionaire!
  If event=32
   charNewHappiness(char)=charNewHappiness(char)+PursueValue(charHappiness(char),100,0)
   gamMillionaire=1
  EndIf 
  ;single expires
  If event=33 
   eVariable(no_events)=albumRelease(gamAlbum)
   songPopValue(gamAlbum,albumRelease(gamAlbum))=0
   songArtValue(gamAlbum,albumRelease(gamAlbum))=0
   albumRelease(gamAlbum)=0
   gamSales=0
  EndIf
  ;album expires
  If event=34 
   albumPopValue(gamAlbum)=0
   albumArtValue(gamAlbum)=0
   albumRelease(gamAlbum)=0
   gamSales=0
  EndIf
  ;new track produced
  If event=36 
   albumProduced(gamAlbum)=albumProducing(gamAlbum)
   songPop(gamAlbum,albumProduced(gamAlbum))=GetProduceScore(gamChar)
   songArt(gamAlbum,albumProduced(gamAlbum))=GetWritingScore(gamChar)
   songStyle(gamAlbum,albumProduced(gamAlbum))=Rnd(1,no_styles)
   songTone(gamAlbum,albumProduced(gamAlbum))=Rnd(0,4)
   songState(gamAlbum,albumProduced(gamAlbum))=1
   albumProducing(gamAlbum)=0
   If optAutoProduce=1 And CountSongs(gamAlbum)<10
    For count=1 To 14
     If songState(gamAlbum,count)=0 Then albumProducing(gamAlbum)=count : Exit
    Next
   EndIf
  EndIf
  ;material fluctuations
  If event=37 Then songPop(gamAlbum,eVariable(no_events))=songPop(gamAlbum,eVariable(no_events))+1 ;gain Pop
  If event=38 Then songPop(gamAlbum,eVariable(no_events))=songPop(gamAlbum,eVariable(no_events))-1 ;lose Pop
  If event=39 Then songArt(gamAlbum,eVariable(no_events))=songArt(gamAlbum,eVariable(no_events))+1 ;gain Art
  If event=40 Then songArt(gamAlbum,eVariable(no_events))=songArt(gamAlbum,eVariable(no_events))-1 ;lose Art
  ;lifestyle costs
  If event=41
   eVariable(no_events)=gamBank/50
   If eVariable(no_events)<1000 Then eVariable(no_events)=1000
   If eVariable(no_events)>25000 Then eVariable(no_events)=25000
   ;If charFed(char)=5 Then eVariable(no_events)=eVariable(no_events)/2 
   gamNewBank=gamBank-eVariable(no_events)
   eFoc(no_events)=1
  EndIf
  ;PERSONAL ISSUES
  ;failed to turn up!
  If event=50
   charNewAttitude(char)=charNewAttitude(char)+PursueValue(charAttitude(char),30,0)
   charNewHappiness(char)=charNewHappiness(char)-1;PursueValue(charHappiness(char),30,0)
   charVacant(char)=1
  EndIf
  ;turned up drunk!
  If event=51
   charNewPopularity(char)=charNewPopularity(char)+1;PursueValue(charPopularity(char),100,0) 
   charNewReputation(char)=charNewReputation(char)-1;PursueValue(charReputation(char),30,0)
   charNewAttitude(char)=charNewAttitude(char)+PursueValue(charAttitude(char),30,0)
   charNewHappiness(char)=charNewHappiness(char)-1;+PursueValue(charHappiness(char),30,0)
   charNewProduce(char)=charNewProduce(char)-Rnd(0,1)
   charNewWriting(char)=charNewWriting(char)-Rnd(0,1)
   charNewPerform(char)=charNewPerform(char)-Rnd(0,1)
   charNewTalent(char)=charNewTalent(char)-Rnd(0,1)
   charVacant(char)=1
  EndIf
  ;arrested!
  If event=52
   charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),100,0) 
   charNewReputation(char)=charNewReputation(char)+PursueValue(charReputation(char),30,0)
   charNewAttitude(char)=charNewAttitude(char)+PursueValue(charAttitude(char),30,0)
   charNewHappiness(char)=charNewHappiness(char)+PursueValue(charHappiness(char),30,0)
   charVacant(char)=4
  EndIf
  ;ill
  If event=53
   charNewHappiness(char)=charNewHappiness(char)+PursueValue(charHappiness(char),30,0)
   charVacant(char)=2
  EndIf
  ;injured
  If event=54
   charNewHappiness(char)=charNewHappiness(char)+PursueValue(charHappiness(char),30,0)
   charNewProduce(char)=charNewProduce(char)-Rnd(0,1)
   charNewWriting(char)=charNewWriting(char)-Rnd(0,1)
   charNewPerform(char)=charNewPerform(char)-Rnd(0,1)
   charNewTalent(char)=charNewTalent(char)-Rnd(0,1)
   charVacant(char)=4
  EndIf
  ;enemy causes tension
  If event=55
   charNewAttitude(char)=charNewAttitude(char)-1
   charNewHappiness(char)=charNewHappiness(char)-1
   charNewProduce(char)=charNewProduce(char)-Rnd(0,1)
   charNewWriting(char)=charNewWriting(char)-Rnd(0,1)
   charNewPerform(char)=charNewPerform(char)-Rnd(0,1)
   charNewTalent(char)=charNewTalent(char)-Rnd(0,1)
  EndIf
  ;fall out with band member
  If event=56
   v=eVariable(no_events)
   charNewAttitude(char)=charNewAttitude(char)+PursueValue(charAttitude(char),30,0)
   charNewHappiness(char)=charNewHappiness(char)+PursueValue(charHappiness(char),30,0)
   charAttitude(v)=charAttitude(v)-1
   charHappiness(v)=charHappiness(v)-1
   CheckLimits(v)
   ChangeRelationship(char,v,-1)
  EndIf
  ;inspired by friendship
  If event=57
   charNewAttitude(char)=charNewAttitude(char)+1
   charNewHappiness(char)=charNewHappiness(char)+1
   charNewProduce(char)=charNewProduce(char)+Rnd(0,1)
   charNewWriting(char)=charNewWriting(char)+Rnd(0,1)
   charNewPerform(char)=charNewPerform(char)+Rnd(0,1)
   charNewTalent(char)=charNewTalent(char)+Rnd(0,1)
  EndIf
  ;befriend band member
  If event=58
   v=eVariable(no_events)
   charNewAttitude(char)=charNewAttitude(char)+PursueValue(charAttitude(char),100,0)
   charNewHappiness(char)=charNewHappiness(char)+PursueValue(charHappiness(char),100,0)
   charAttitude(v)=charAttitude(v)+1
   charHappiness(v)=charHappiness(v)+1
   CheckLimits(v)
   ChangeRelationship(char,v,1)
  EndIf
  ;grow taller
  If event=59
   charHeight(char)=charHeight(char)+1
   charNewHappiness(char)=charNewHappiness(char)+1
  EndIf
  ;gain weight
  If event=60
   newModel=charBuild(char)+1
   If charBuild(char)=>2 And charBuild(char)=<4 Then newModel=5
   charBuild(char)=newModel
   charNewPopularity(char)=charNewPopularity(char)-Rnd(0,1) 
   charNewReputation(char)=charNewReputation(char)-Rnd(0,1)
   charNewAttitude(char)=charNewAttitude(char)-1
   charNewHappiness(char)=charNewHappiness(char)-1 
  EndIf
  ;lose weight
  If event=61
   newModel=charBuild(char)-1
   If charBuild(char)=>2 And charBuild(char)=<4 Then newModel=1
   If charBuild(char)=5 Then newModel=2
   charBuild(char)=newModel
   charNewPopularity(char)=charNewPopularity(char)+Rnd(0,1) 
   charNewReputation(char)=charNewReputation(char)+Rnd(0,1)
   charNewAttitude(char)=charNewAttitude(char)+1
   charNewHappiness(char)=charNewHappiness(char)+1
  EndIf
  ;lack of exposure
  If event=62
   randy=Rnd(0,2)
   If randy=0 Or randy=1 Then charNewPopularity(char)=charNewPopularity(char)-1 
   If randy=0 Or randy=2 Then charNewReputation(char)=charNewReputation(char)-1
   charNewHappiness(char)=charNewHappiness(char)-1
  EndIf
  ;external rivalry
  If event=63
   Repeat 
    newbie=Rnd(1,no_chars)
   Until newbie<>char And newbie<>gamChar And charFed(newbie)=<5
   eVariable(no_events)=newbie
   ChangeRelationship(char,newbie,-1)
   charNewAttitude(char)=charNewAttitude(char)-1
   charNewHappiness(char)=charNewHappiness(char)-1
  EndIf
  ;external friendship
  If event=64
   Repeat 
    newbie=Rnd(1,no_chars)
   Until newbie<>char And newbie<>gamChar And charFed(newbie)=<5
   eVariable(no_events)=newbie
   ChangeRelationship(char,newbie,1)
   charNewAttitude(char)=charNewAttitude(char)+1
   charNewHappiness(char)=charNewHappiness(char)+1
  EndIf
  ;spontaneous stat improvements
  If event=>65 And event=<72 And event<>67 And event<>68
   charNewAttitude(char)=charNewAttitude(char)+1
   charNewHappiness(char)=charNewHappiness(char)+1
  EndIf
  If event=65 Then charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),100,0)
  If event=66 Then charNewReputation(char)=charNewReputation(char)+PursueValue(charReputation(char),100,0)
  If event=67 Then charNewAttitude(char)=charNewAttitude(char)+PursueValue(charAttitude(char),100,0)
  If event=68 Then charNewHappiness(char)=charNewHappiness(char)+PursueValue(charHappiness(char),100,0)
  If event=69 Then charNewProduce(char)=charNewProduce(char)+PursueValue(charProduce(char),100,0)
  If event=70 Then charNewWriting(char)=charNewWriting(char)+PursueValue(charWriting(char),100,0)
  If event=71 Then charNewPerform(char)=charNewPerform(char)+PursueValue(charPerform(char),100,0)
  If event=72 Then charNewTalent(char)=charNewTalent(char)+PursueValue(charTalent(char),100,0)
  ;spontaneous stat deterioration
  If event=>73 And event=<80 And event<>75 And event<>76
   charNewAttitude(char)=charNewAttitude(char)-1
   charNewHappiness(char)=charNewHappiness(char)-1
  EndIf
  If event=73 Then charNewPopularity(char)=charNewPopularity(char)+PursueValue(charPopularity(char),30,0)
  If event=74 Then charNewReputation(char)=charNewReputation(char)+PursueValue(charReputation(char),30,0)
  If event=75 Then charNewAttitude(char)=charNewAttitude(char)+PursueValue(charAttitude(char),30,0)
  If event=76 Then charNewHappiness(char)=charNewHappiness(char)+PursueValue(charHappiness(char),30,0) 
  If event=77 Then charNewProduce(char)=charNewProduce(char)+PursueValue(charProduce(char),30,0)
  If event=78 Then charNewWriting(char)=charNewWriting(char)+PursueValue(charWriting(char),30,0)
  If event=79 Then charNewPerform(char)=charNewPerform(char)+PursueValue(charPerform(char),30,0) 
  If event=80 Then charNewTalent(char)=charNewTalent(char)+PursueValue(charTalent(char),30,0)
  ;association effects
  If event=81
   charNewPopularity(char)=charNewPopularity(char)+1
   charNewHappiness(char)=charNewHappiness(char)+1
  EndIf 
  If event=82
   charNewReputation(char)=charNewReputation(char)+1
   charNewHappiness(char)=charNewHappiness(char)+1
  EndIf
  If event=83
   charNewPopularity(char)=charNewPopularity(char)-1
   charNewHappiness(char)=charNewHappiness(char)-1
  EndIf 
  If event=84
   charNewReputation(char)=charNewReputation(char)-1
   charNewHappiness(char)=charNewHappiness(char)-1
  EndIf
  ;COURT CASES
  If event=>131 And event=<149
   date=NextDate()
   If date=0 Then date=gamDate+1
   gamSchedule(date)=5
   gamCourtChar(date)=char
   gamCourtTopic(date)=event-130
   ChangeRelationship(char,gamChar,-1)
   charNewAttitude(char)=charNewAttitude(char)+PursueValue(charAttitude(char),30,0)
   charNewHappiness(char)=charNewHappiness(char)+PursueValue(charHappiness(char),30,0)
   If charVacant(char)<4 Then charVacant(char)=4 
  EndIf
  ;LABEL ISSUES
  ;new booker
  If event=200 
   level=60 : its=0
   Repeat
    its=its+1 : satisfied=1
    newbie=fedRoster(fed,Rnd(1,fedSize(fed)))
    randy=Rnd(0,1)
    If randy>0 And charAge(newbie)<level Then satisfied=0 
    If newbie=fedBooker(fed) Then satisfied=0
    If newbie=gamChar Or charBand(newbie)=gamChar Then satisfied=0
    If its>100 And level>10 Then level=level-10 : its=0 
   Until satisfied=1 Or its>1000
   char=newbie : eChar(no_events)=newbie
   fedBooker(fed)=char
   charNewPopularity(char)=charNewPopularity(char)+PursueValue(charNewPopularity(char),100,0)
   charNewReputation(char)=charNewReputation(char)+PursueValue(charNewReputation(char),100,0)
   charNewAttitude(char)=charNewAttitude(char)+Rnd(-1,1)
   charNewHappiness(char)=charNewHappiness(char)+PursueValue(charNewHappiness(char),100,0)
   If fed=charFed(gamChar) Then gamMission=0
  EndIf
  ;label gets more popular
  If event=202
   For count=1 To fedSize(fed)
    charPopularity(fedRoster(fed,count))=charPopularity(fedRoster(fed,count))+1
    charHappiness(fedRoster(fed,count))=charHappiness(fedRoster(fed,count))+1
    CheckLimits(fedRoster(fed,count))
   Next
   fedNewPopularity(fed)=fedNewPopularity(fed)+PursueValue(fedPopularity(fed),100,0)
   eFoc(no_events)=1
  EndIf
  ;label gets less popular
  If event=203 
   For count=1 To fedSize(fed)
    charPopularity(fedRoster(fed,count))=charPopularity(fedRoster(fed,count))-1
    charHappiness(fedRoster(fed,count))=charHappiness(fedRoster(fed,count))-1
    CheckLimits(fedRoster(fed,count))
   Next
   fedNewPopularity(fed)=fedNewPopularity(fed)+PursueValue(fedPopularity(fed),50,0)
   eFoc(no_events)=1
  EndIf
  ;label gets more reputable
  If event=204
   For count=1 To fedSize(fed)
    charReputation(fedRoster(fed,count))=charReputation(fedRoster(fed,count))+1
    charAttitude(fedRoster(fed,count))=charAttitude(fedRoster(fed,count))+1
    CheckLimits(fedRoster(fed,count))
   Next
   fedNewReputation(fed)=fedNewReputation(fed)+PursueValue(fedReputation(fed),100,0)
   eFoc(no_events)=1
  EndIf
  ;label gets less reputable
  If event=205 
   For count=1 To fedSize(fed)
    charReputation(fedRoster(fed,count))=charReputation(fedRoster(fed,count))-1
    charAttitude(fedRoster(fed,count))=charAttitude(fedRoster(fed,count))-1
    CheckLimits(fedRoster(fed,count))
   Next
   fedNewReputation(fed)=fedNewReputation(fed)+PursueValue(fedReputation(fed),50,0)
   eFoc(no_events)=1
  EndIf
  ;whole industry gets more popular
  If event=206
   For v=1 To no_chars
    If charFed(v)=<5
     charPopularity(v)=charPopularity(v)+1
     charReputation(v)=charReputation(v)+1
     charHappiness(v)=charHappiness(v)+1
     CheckLimits(v)
    EndIf
   Next  
   For count=1 To 4
    If count=fed
     fedNewPopularity(count)=fedNewPopularity(count)+1
     fedNewReputation(count)=fedNewReputation(count)+1
    Else
     fedPopularity(count)=fedPopularity(count)+1
     fedReputation(count)=fedReputation(count)+1
    EndIf
   Next
   eFoc(no_events)=1
  EndIf
  ;whole industry gets less popular
  If event=207 
   For v=1 To no_chars
    If charFed(v)=<5
     charPopularity(v)=charPopularity(v)-1
     charReputation(v)=charReputation(v)-1
     charHappiness(v)=charHappiness(v)-1
     CheckLimits(v)
    EndIf
   Next  
   For count=1 To 4
    If count=fed
     fedNewPopularity(count)=fedNewPopularity(count)-1
     fedNewReputation(count)=fedNewReputation(count)-1
    Else
     fedPopularity(count)=fedPopularity(count)-1
     fedReputation(count)=fedReputation(count)-1
    EndIf
   Next
   eFoc(no_events)=1
  EndIf
  ;PREPARE TO INDICATE CHANGES
  If char>0
   CheckNewValues(char)
   If charNewTalent(char)<>charTalent(char) Then charOldTalent(char)=charTalent(char) : eFoc(no_events)=1
   If charNewPerform(char)<>charPerform(char) Then charOldPerform(char)=charPerform(char) : eFoc(no_events)=1
   If charNewWriting(char)<>charWriting(char) Then charOldWriting(char)=charWriting(char) : eFoc(no_events)=1
   If charNewProduce(char)<>charProduce(char) Then charOldProduce(char)=charProduce(char) : eFoc(no_events)=1
   If charNewHappiness(char)<>charHappiness(char) Then charOldHappiness(char)=charHappiness(char) : eFoc(no_events)=1 
   If charNewAttitude(char)<>charAttitude(char) Then charOldAttitude(char)=charAttitude(char) : eFoc(no_events)=1
   If charNewReputation(char)<>charReputation(char) Then charOldReputation(char)=charReputation(char) : eFoc(no_events)=1
   If charNewPopularity(char)<>charPopularity(char) Then charOldPopularity(char)=charPopularity(char) : eFoc(no_events)=1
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
	 If eEvent(cyc)=41
	  If foc=1 And keytim=0
	   If gamBank=gamNewBank
	    PlaySound sCash : keytim=15	
	    foc=9  
	   Else
	    PlaySound sMenuBrowse : keytim=2
	    gamBank=gamBank+PursueFigure(gamBank,gamNewBank)
	   EndIf
	  EndIf
	 Else
	  If eChar(cyc)=0 Then AlterLabelStats(eFed(cyc)) 
	  If eChar(cyc)>0 Then AlterStats(eChar(cyc))
	 EndIf
	 ;browse events
	 If KeyDown(1) Or MouseDown(1)
	  If keytim=0
	   If foc=9 
	    PlaySound sMenuBrowse : gotim=-10
	    cyc=cyc+1 : foc=eFoc(cyc) : keytim=10
	    If eChar(cyc)>0 And charUpdated(eChar(cyc))>0 Then foc=9
	   EndIf
	   If cyc>no_events Then cyc=no_events : foc=9 : go=1
	  Else
	   If foc<9 And keytim>0 Then keytim=keytim/2
	  EndIf
	 EndIf 
	EndIf 
	;paper impact
	If gotim=0 Then ProduceSound(0,sPaper,0,0.25)
	
 UpdateWorld
 Next 
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 If eFed(cyc)>0
  DrawImage gLabel(eFed(cyc)),rX#(400),rY#(60)  
 Else
  DrawImage gLogo(2),rX#(400),rY#(60)  
 EndIf
 ;show profiles
 char=eChar(cyc)
 If char>0 
  If gotim>10 
   If char=gamChar And (charUpdated(char) Or eEvent(cyc)=41 Or (eEvent(cyc)=>101 And eEvent(cyc)=<120))
    DrawBandProfile(char) 
   Else
    If gotim>20 Then HighlightStats(char) 
    DrawProfile(char)
   EndIf
  EndIf
 Else
  If eFed(cyc)>0
   If gotim>20 Then HighlightLabelStats(eFed(cyc))
   If gotim>10 Then DrawLabelProfile(eFed(cyc))
  EndIf
 EndIf
 ;get context
 showChar=0 : refChar=0 : showBand=0
 If char>0 Then showChar=char Else showChar=fedBooker(eFed(cyc))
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
  SetFont fontNews(0) : Color 110,110,110
  Text x-268,y-107,"The Nation's #1 Newspaper",0,1
  Text x+40,y-107,DescribeDate$(gamDate,gamYear),1,1
  Text x+235,y-107,"50 Cents",0,1
  ;default message
  SetFont fontNews(3) : Color 0,0,0
  If eEvent(cyc)=0
   headline$="CALM BEFORE THE STORM"
   Text x+5,y+150,"Nothing has happened in the world of music...",1,1
  EndIf
  ;fatalities
  If eEvent(cyc)=1
   headline$="MUSIC STAR DIES"
   Text x+5,y+125,charName$(char)+" was involved in a horrific accident",1,1
   Text x+5,y+150,"this week and later died in hospital. The "+charAge(char)+"-year",1,1
   Text x+5,y+175,"old will be greatly missed by the world of music...",1,1                   
   ChannelPitch chTheme,40000
  EndIf
  If eEvent(cyc)=2
   headline$="OVERDOSE TRAGEDY"
   Text x+5,y+125,charName$(char)+" was found dead at "+Lower$(His$(g))+" home last night!",1,1
   Text x+5,y+150,"The hedonistic "+charAge(char)+"-year old's life is thought to have",1,1
   Text x+5,y+175,"been claimed by a lethal cocktail of drink and drugs...",1,1
   ChannelPitch chTheme,40000
  EndIf
  If eEvent(cyc)=3
   headline$="FIGHT TO THE DEATH"
   Text x+5,y+125,charName$(char)+" was shot dead late last night!",1,1
   Text x+5,y+150,His$(g)+" murder is thought to be linked to a dispute",1,1
   Text x+5,y+175,"with "+charName$(eVariable(cyc))+" of "+fedName$(charFed(eVariable(cyc)))+"...",1,1
   ChannelPitch chTheme,40000
  EndIf
  If eEvent(cyc)=4
   headline$="SUICIDE SHOCK"
   Text x+5,y+125,charName$(char)+" was found dead at "+Lower$(His$(g))+" home last night.",1,1
   Text x+5,y+150,"The troubled "+charAge(char)+"-year old is thought to have committed suicide.",1,1
   Text x+5,y+175,His$(g)+" fleeting contribution to music will be cherished...",1,1
   ChannelPitch chTheme,40000
  EndIf
  If eEvent(cyc)=5
   headline$="LEGEND PASSES AWAY"
   Text x+5,y+125,charName$(char)+" was found dead at "+Lower$(His$(g))+" home last night.",1,1
   Text x+5,y+150,"The "+charAge(char)+"-year old is thought to have died of natural causes.",1,1
   Text x+5,y+175,His$(g)+" contribution to music will never be forgotten...",1,1
   ChannelPitch chTheme,40000
  EndIf
  ;contract issues
  If eEvent(cyc)=10
   headline$="HOT PROPERTY"
   If charBand(char)>0 And BandSize(charBand(char))>1
    Text x+5,y+138,fedName$(eFed(cyc))+" have broken the bank to",1,1
    Text x+5,y+166,"sign "+charBandName$(charBand(char))+" from "+fedName$(eVariable(cyc))+"!",1,1
   Else
    Text x+5,y+138,fedName$(eFed(cyc))+" have broken the bank to",1,1
    Text x+5,y+166,"sign "+charName$(char)+" from "+fedName$(eVariable(cyc))+"!",1,1
   EndIf
   showBand=1
  EndIf 
  If eEvent(cyc)=11
   headline$="THE SAGA CONTINUES"
   Text x+5,y+138,charName$(char)+" has renewed "+Lower$(His$(g))+" contract with "+fedName$(eFed(cyc)),1,1
   Text x+5,y+166,"and will remain at the label for the next "+charContract(char)+" weeks...",1,1
  EndIf
  If eEvent(cyc)=12
   headline$="MOVING ON"
   If charBand(char)>0 And BandSize(charBand(char))>1
    Text x+5,y+138,charBandName$(charBand(char))+" have left "+fedName$(eFed(cyc)),1,1
    Text x+5,y+166,"to pursue a career at "+fedName$(charFed(char))+"...",1,1
   Else
    Text x+5,y+138,charName$(char)+" has left "+fedName$(eFed(cyc)),1,1
    Text x+5,y+166,"to pursue a career at "+fedName$(charFed(char))+"...",1,1
   EndIf
   showBand=1
  EndIf
  If eEvent(cyc)=13
   headline$="BACK TO BASICS"
   If charBand(char)>0 And BandSize(charBand(char))>1
    Text x+5,y+138,charBandName$(charBand(char))+" have been released from "+fedName$(eFed(cyc)),1,1
    Text x+5,y+166,"and must make ends meet on the independent scene...",1,1
   Else
    Text x+5,y+138,charName$(char)+" has been released from "+fedName$(eFed(cyc)),1,1
    Text x+5,y+166,"and must make ends meet on the independent scene...",1,1
   EndIf
   showBand=1
  EndIf
  If eEvent(cyc)=14
   headline$="BACK TO BUSINESS"
   Text x+5,y+138,charName$(char)+" has returned from "+Lower$(His$(g))+" absence",1,1
   Text x+5,y+166,"and can now resume "+Lower$(His$(g))+" role in the band...",1,1
  EndIf
  If eEvent(cyc)=15
   headline$="THE END IS NEAR"
   Text x+5,y+138,"Your contract with "+fedName$(eFed(cyc))+" expires next week!",1,1
   Text x+5,y+166,"It may be time to re-evaluate your future...",1,1
  EndIf
  If eEvent(cyc)=16
   headline$="JUDGMENT DAY"
   Text x+5,y+138,"Your contract with "+fedName$(eFed(cyc))+" has expired!",1,1
   Text x+5,y+166,"There'll be a meeting later to discuss your future...",1,1
  EndIf
  If eEvent(cyc)=17
   headline$="THE END IS NEAR"
   Text x+5,y+138,charName$(char)+"'s contract expires next week!",1,1
   Text x+5,y+166,"It may be time to re-evaluate "+Lower$(His$(g))+" future...",1,1
  EndIf
  If eEvent(cyc)=18
   headline$="JUDGMENT DAY"
   Text x+5,y+138,charName$(char)+"'s contract has expired! There'll",1,1
   Text x+5,y+166,"be a meeting later to discuss "+Lower$(His$(g))+" future...",1,1
  EndIf
  If eEvent(cyc)=19
   headline$="NOW OR NEVER"
   Text x+5,y+138,charName$(char)+"'s contract expires soon!",1,1
   Text x+5,y+166,"Now would be an ideal time to poach "+Him$(g)+"...",1,1
  EndIf
  If eEvent(cyc)=20
   If charFed(eVariable(cyc))=charFed(char)
    headline$="WE MEET AGAIN"
    Text x+5,y+138,charName$(char)+" is pleased that "+charName$(eVariable(cyc)),1,1
    Text x+5,y+166,"has joined "+fedName$(charFed(char))+"!",1,1
   Else
    headline$="GOOD RIDDANCE"
    Text x+5,y+138,charName$(char)+" is glad that "+charName$(eVariable(cyc)),1,1
    Text x+5,y+166,"has left "+fedName$(charFed(char))+"!",1,1
   EndIf
   refChar=eVariable(cyc)
  EndIf
  If eEvent(cyc)=21
   If charFed(eVariable(cyc))=charFed(char)
    headline$="ENEMY AT THE GATE"
    Text x+5,y+138,charName$(char)+" is upset that "+charName$(eVariable(cyc)),1,1
    Text x+5,y+166,"has joined "+fedName$(charFed(char))+"...",1,1
   Else
    headline$="WISH YOU WERE HERE"
    Text x+5,y+138,charName$(char)+" is sad that "+charName$(eVariable(cyc)),1,1
    Text x+5,y+166,"has left "+fedName$(charFed(char))+"...",1,1
   EndIf
   refChar=eVariable(cyc)
  EndIf
  If eEvent(cyc)=22
   headline$="INDEPENDENCE DAY"
   Text x+5,y+138,charName$(char)+" has left '"+charBandName$(eVariable(cyc))+"'",1,1
   Text x+5,y+166,"to pursue a career as a solo artist...",1,1
  EndIf
  If eEvent(cyc)=23
   headline$="NEW KIDS ON THE BLOCK"
   Text x+5,y+138,charName$(char)+" has formed a band with",1,1
   Text x+5,y+166,charName$(eVariable(cyc))+" called  '"+charBandName$(char)+"'...",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=24
   headline$="STRENGTH IN NUMBERS"
   Text x+5,y+138,charName$(eChar(cyc))+" has given up life as a solo",1,1
   Text x+5,y+166,"artist to join the band '"+charBandName$(charBand(char))+"'...",1,1
   showBand=1
  EndIf
  ;career issues
  If eEvent(cyc)=30
   If eCharged(cyc)=0 Then ProduceSound(0,sArtReact(4),0,0.5) : eCharged(cyc)=1
   headline$="HAPPY NEW YEAR!"
   Text x+5,y+138,"A new year is upon us! You are now "+charAge(char)+" years old and",1,1
   Text x+5,y+166,"have been in the music business for "+CountExperience(char,0)+" weeks...",1,1
  EndIf 
  If eEvent(cyc)=31
   If eCharged(cyc)=0 Then ProduceSound(0,sArtReact(4),0,0.5) : eCharged(cyc)=1
   headline$="TOP OF THE POPS"
   Text x+5,y+138,"Congratulations to "+ArtistName$(char)+" for taking",1,1
   Text x+5,y+166,"'"+chartTitle$(chartList(1))+"' to the top of the charts!",1,1
  EndIf
  If eEvent(cyc)=32
   If eCharged(cyc)=0 Then ProduceSound(0,sArtReact(4),0,0.5) : eCharged(cyc)=1
   headline$="SHOW ME THE MONEY"
   Text x+5,y+138,"Congratulations on becoming a millionaire! After "+CountExperience(char,0)+" weeks",1,1
   Text x+5,y+166,"in the business, you've amassed a fortune of $"+GetFigure$(gamBank)+"...",1,1
  EndIf
  If eEvent(cyc)=33
   headline$="END OF THE LINE"
   Text x+5,y+138,"The single '"+songTitle$(gamAlbum,eVariable(cyc))+"' has runs its",1,1
   Text x+5,y+166,"course and must now be withdrawn from sale...",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=34
   headline$="END OF THE LINE"
   Text x+5,y+138,"The album '"+albumTitle$(gamAlbum)+"' has runs its",1,1
   Text x+5,y+166,"course and must now be withdrawn from sale...",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=35
   headline$="WASTE OF TIME"
   Text x+5,y+138,"You're not working on any new material!",1,1
   Text x+5,y+166,"You may want to select a new track to produce...",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=36
   If eCharged(cyc)=0 Then ProduceSound(0,sProduce,0,0.5) : eCharged(cyc)=1
   headline$="NEW MATERIAL"
   Text x+5,y+138,"A new track has been produced for the latest album!",1,1
   Text x+5,y+166,"Head over to the studio to finalize the details...",1,1
   showBand=1
  EndIf 
  If eEvent(cyc)=37 
   If eCharged(cyc)=0 Then ProduceSound(0,sPopReact(3),0,0.5) : eCharged(cyc)=1
   headline$="AN ACQUIRED TASTE"
   Text x+5,y+138,"In hindsight, the song '"+songTitle$(gamAlbum,eVariable(cyc))+"' is",1,1
   Text x+5,y+166,"more entertaining than it was given credit for!",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=38
   If eCharged(cyc)=0 Then ProduceSound(0,sPopReact(2),0,0.5) : eCharged(cyc)=1
   headline$="THE TEST OF TIME"
   Text x+5,y+138,"In hindsight, the song '"+songTitle$(gamAlbum,eVariable(cyc))+"' isn't",1,1
   Text x+5,y+166,"as entertaining as it was given credit for...",1,1
   showBand=1
  EndIf 
  If eEvent(cyc)=39 
   If eCharged(cyc)=0 Then ProduceSound(0,sPopReact(3),0,0.5) : eCharged(cyc)=1
   headline$="AN ACQUIRED TASTE"
   Text x+5,y+138,"In hindsight, the song '"+songTitle$(gamAlbum,eVariable(cyc))+"' is",1,1
   Text x+5,y+166,"more artistic than it was given credit for!",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=40
   If eCharged(cyc)=0 Then ProduceSound(0,sPopReact(2),0,0.5) : eCharged(cyc)=1
   headline$="THE TEST OF TIME"
   Text x+5,y+138,"In hindsight, the song '"+songTitle$(gamAlbum,eVariable(cyc))+"' isn't",1,1
   Text x+5,y+166,"as artistic as it was given credit for...",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=41
   headline$="SKILLS TO PAY THE BILLS"
   Text x+5,y+138,"Your expenses for last week were $"+GetFigure$(eVariable(cyc))+",",1,1
   Text x+5,y+166,"bringing your current balance to $"+GetFigure$(gamNewBank)+"...",1,1
   showBand=1
  EndIf
  ;personal issues
  If eEvent(cyc)=50
   headline$="MISSING IN ACTION"
   Text x+5,y+138,charName$(char)+" has failed to turn up!",1,1
   Text x+5,y+166,He$(g)+" won't be around to contribute...",1,1
  EndIf 
  If eEvent(cyc)=51
   headline$="UNDER THE INFLUENCE"
   Text x+5,y+138,charName$(char)+" has turned up drunk!",1,1
   Text x+5,y+166,He$(g)+"'s in no state to contribute...",1,1
  EndIf
  If eEvent(cyc)=52
   headline$="CRIME DOES NOT PAY"
   Text x+5,y+138,charName$(char)+" has been arrested by the police!",1,1
   Text x+5,y+166,He$(g)+"'ll be unavailable until the matter is resolved...",1,1
   ChannelPitch chTheme,40000
  EndIf
  If eEvent(cyc)=53
   headline$="UNDER THE WEATHER"
   Text x+5,y+138,charName$(char)+" has been taken ill and won't",1,1
   Text x+5,y+166,"be able to work for the next couple of weeks...",1,1
  EndIf
  If eEvent(cyc)=54
   headline$="OUT OF ACTION"
   Text x+5,y+138,charName$(char)+" has been injured in an accident!",1,1
   Text x+5,y+166,He$(g)+"'ll be hospitalized for the next few weeks...",1,1
   ChannelPitch chTheme,40000
  EndIf  
  If eEvent(cyc)=55
   headline$="BAD VIBES"
   Text x+5,y+138,charName$(char)+"'s rivalry with "+charName$(eVariable(cyc)),1,1
   Text x+5,y+166,"is having a negative effect on "+Lower$(His$(g))+" work...",1,1
  EndIf
  If eEvent(cyc)=56
   headline$="BAD VIBES"
   Text x+5,y+138,charName$(char)+" has fallen out with "+charName$(eVariable(cyc)),1,1
   Text x+5,y+166,"while working on the latest project!",1,1
  EndIf
  If eEvent(cyc)=57
   headline$="GOOD VIBES"
   Text x+5,y+138,charName$(char)+"'s friendship with "+charName$(eVariable(cyc)),1,1
   Text x+5,y+166,"is having a positive effect on "+Lower$(His$(g))+" work!",1,1
  EndIf
  If eEvent(cyc)=58
   headline$="GOOD VIBES"
   Text x+5,y+138,charName$(char)+" has developed a good relationship with",1,1
   Text x+5,y+166,charName$(eVariable(cyc))+" while working on the latest project!",1,1
  EndIf
  If eEvent(cyc)=59
   headline$="GROWING PAINS"
   Text x+5,y+138,charName$(char)+" seems to have grown taller!",1,1
   Text x+5,y+166,"The "+charAge(char)+"-year old now stands at "+GetHeight$(charHeight(char))+"...",1,1
  EndIf
  If eEvent(cyc)=60
   headline$="LARGER THAN LIFE"
   Text x+5,y+138,charName$(char)+" seems to have gained weight!",1,1
   Text x+5,y+166,"The bulkier look may damage "+Lower$(His$(g))+" appeal...",1,1 
  EndIf
  If eEvent(cyc)=61
   headline$="SHEDDING THE POUNDS"
   Text x+5,y+138,charName$(char)+" seems to have lost weight!",1,1
   Text x+5,y+166,"The more toned look may improve "+Lower$(His$(g))+" appeal...",1,1 
  EndIf
  If eEvent(cyc)=62
   headline$="KEEPING UP APPEARANCES"
   Text x+5,y+138,charName$(char)+"'s profile has suffered due",1,1
   Text x+5,y+166,"to a lack of exposure in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=63
   headline$="BAD VIBES"
   Text x+5,y+138,charName$(char)+" has developed a bitter rivalry",1,1
   Text x+5,y+166,"with "+charName$(eVariable(cyc))+" of "+fedName$(charFed(eVariable(cyc)))+"...",1,1
   refChar=eVariable(cyc)
  EndIf 
  If eEvent(cyc)=64
   headline$="GOOD VIBES"
   Text x+5,y+138,charName$(char)+" has developed a good relationship",1,1
   Text x+5,y+166,"with "+charName$(eVariable(cyc))+" of "+fedName$(charFed(eVariable(cyc)))+"...",1,1
   refChar=eVariable(cyc)
  EndIf
  ;stat fluctuations
  If eEvent(cyc)=65
   headline$="RISING STAR"
   Text x+5,y+138,charName$(char)+"'s popularity has improved",1,1
   Text x+5,y+166,"after being hyped up by the press!",1,1
  EndIf
  If eEvent(cyc)=66
   headline$="GENIUS AT WORK"
   Text x+5,y+138,charName$(char)+"'s reputation has improved",1,1
   Text x+5,y+166,"after being praised by the press!",1,1
  EndIf
  If eEvent(cyc)=67
   headline$="EMPLOYEE OF THE MONTH"
   Text x+5,y+138,charName$(char)+"'s attitude seems to have",1,1
   Text x+5,y+166,"improved considerably in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=68
   headline$="JOB SATISFACTION"
   Text x+5,y+138,charName$(char)+" has been enjoying "+Lower$(His$(g))+" role",1,1
   Text x+5,y+166,"at "+fedName$(eFed(cyc))+" in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=69
   headline$="MAGIC TOUCH"
   Text x+5,y+138,charName$(char)+"'s production skills have",1,1
   Text x+5,y+166,"improved considerably in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=70
   headline$="WAY WITH WORDS"
   Text x+5,y+138,"The quality of "+charName$(char)+"'s writing",1,1
   Text x+5,y+166,"has improved considerably in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=71
   headline$="SHOW TIME"
   Text x+5,y+138,charName$(char)+" has strived to become a more",1,1
   Text x+5,y+166,"entertaining performer in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=72
   headline$="FROM THE HEART"
   Text x+5,y+138,charName$(char)+" has strived to become a",1,1
   Text x+5,y+166,"more talented artist in recent weeks!",1,1
  EndIf 
  If eEvent(cyc)=73
   headline$="OLD NEWS"
   Text x+5,y+138,charName$(char)+"'s popularity has suffered",1,1
   Text x+5,y+166,"after being criticized by the press...",1,1
  EndIf
  If eEvent(cyc)=74
   headline$="LAUGHING STOCK"
   Text x+5,y+138,charName$(char)+"'s reputation has suffered",1,1
   Text x+5,y+166,"after being ridiculed by the press...",1,1
  EndIf
  If eEvent(cyc)=75
   headline$="PROBLEM CHILD"
   Text x+5,y+138,charName$(char)+"'s attitude seems to have",1,1
   Text x+5,y+166,"deteriorated considerably in recent weeks...",1,1
  EndIf
  If eEvent(cyc)=76
   headline$="WHERE'S THE LOVE?"
   Text x+5,y+138,charName$(char)+" seems to be growing weary",1,1
   Text x+5,y+166,"of "+Lower$(His$(g))+" career in the music business...",1,1
  EndIf
  If eEvent(cyc)=77
   headline$="OUT OF TUNE"
   Text x+5,y+138,charName$(char)+" seems to be losing "+Lower$(His$(g)),1,1
   Text x+5,y+166,"ability to produce memorable tunes...",1,1
  EndIf
  If eEvent(cyc)=78
   headline$="LOST FOR WORDS"
   Text x+5,y+138,charName$(char)+" seems to be losing "+Lower$(His$(g)),1,1
   Text x+5,y+166,"ability to pen meaningful lyrics...",1,1
  EndIf
  If eEvent(cyc)=79
   headline$="STAGE FRIGHT"
   Text x+5,y+138,charName$(char)+" seems to be losing "+Lower$(His$(g)),1,1
   Text x+5,y+166,"ability to entertain a crowd...",1,1
  EndIf
  If eEvent(cyc)=80
   headline$="LOSING IT"
   Text x+5,y+138,charName$(char)+" seems to be losing "+Lower$(His$(g)),1,1
   Text x+5,y+166,"ability to deliver a piece of music...",1,1
  EndIf
  If eEvent(cyc)=81
   headline$="GOOD COMPANY"
   Text x+5,y+138,charName$(char)+"'s popularity has improved",1,1
   Text x+5,y+166,"by being associated with "+charName$(eVariable(cyc))+"!",1,1
   refChar=eVariable(cyc)
  EndIf
  If eEvent(cyc)=82
   headline$="GOOD COMPANY"
   Text x+5,y+138,charName$(char)+"'s reputation has improved",1,1
   Text x+5,y+166,"by being associated with "+charName$(eVariable(cyc))+"!",1,1
   refChar=eVariable(cyc) 
  EndIf
  If eEvent(cyc)=83
   headline$="BAD COMPANY"
   Text x+5,y+138,charName$(char)+"'s popularity has suffered",1,1
   Text x+5,y+166,"from being associated with "+charName$(eVariable(cyc))+"...",1,1
   refChar=eVariable(cyc) 
  EndIf
  If eEvent(cyc)=84
   headline$="BAD COMPANY"
   Text x+5,y+138,charName$(char)+"'s reputation has suffered",1,1
   Text x+5,y+166,"from being associated with "+charName$(eVariable(cyc))+"...",1,1 
   refChar=eVariable(cyc)
  EndIf
  ;mission reminders
  If eEvent(cyc)=101
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to raise the",1,1
   Text x+5,y+166,"overall 'Popularity' of your act to "+gamTarget+"%...",1,1
   showBand=1
  EndIf 
  If eEvent(cyc)=102
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to improve the",1,1
   Text x+5,y+166,"overall 'Reputation' of your act to "+gamTarget+"%...",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=103
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to improve the",1,1
   Text x+5,y+166,"overall 'Attitude' of your act to "+gamTarget+"%...",1,1
   showBand=1
  EndIf 
  If eEvent(cyc)=104
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to raise the",1,1
   Text x+5,y+166,"overall 'Happiness' of your act to "+gamTarget+"%...",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=105
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to raise the",1,1
   Text x+5,y+166,"overall 'Production' of your act to "+gamTarget+"%...",1,1
   showBand=1
  EndIf 
  If eEvent(cyc)=106
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to raise the",1,1
   Text x+5,y+166,"overall 'Writing' of your act to "+gamTarget+"%...",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=107
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to raise the",1,1
   Text x+5,y+166,"overall 'Performance' of your act to "+gamTarget+"%...",1,1
   showBand=1
  EndIf 
  If eEvent(cyc)=108
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to raise the",1,1
   Text x+5,y+166,"overall 'Talent' of your act to "+gamTarget+"%...",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=109
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to",1,1
   Text x+5,y+166,"acquire a bank balance of $"+GetFigure$(gamTarget)+"...",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=110
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to get",1,1
   Text x+5,y+166,"out of debt by the "+DescribeDate$(gamDeadline,0)+"!",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=111
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to sign with",1,1
   Text x+5,y+166,"a major label by the "+DescribeDate$(gamDeadline,0)+"!",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=112
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to sign",1,1
   Text x+5,y+166,"an artist called '"+charName$(gamTarget)+"'...",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=113
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to",1,1
   Text x+5,y+166,"remove '"+charName$(gamTarget)+"' from your act!",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=114
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to expand the",1,1
   Text x+5,y+166,"playlist of your latest album to "+gamTarget+" songs...",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=115
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to record a",1,1
   Text x+5,y+166,"truly entertaining song for the latest album!",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=116
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to record a",1,1
   Text x+5,y+166,"truly artistic song for the latest album!",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=117
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to release",1,1
   Text x+5,y+166,"more material by the "+DescribeDate$(gamDeadline,0)+"!",1,1
   showBand=1
  EndIf
  If eEvent(cyc)=118
   headline$="MISSION IMPOSSIBLE"
   Text x+5,y+138,"Remember you're on a mission to complete the",1,1
   Text x+5,y+166,"latest project by the "+DescribeDate$(gamDeadline,0)+"!",1,1
   showBand=1
  EndIf 
  ;court cases
  If eEvent(cyc)=131
   headline$="SEX SCANDAL!" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims to have been sexually",1,1
   Text x+5,y+150,"abused under your employment! The matter will",1,1
   Text x+5,y+175,"be settled in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=132
   headline$="UNFAIR DISMISSAL" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims that "+Lower$(His$(g))+" departure",1,1
   Text x+5,y+150,"from your band was unlawful! "+He$(g)+"'ll pursue",1,1
   Text x+5,y+175,"compensation in court as soon as possible...",1,1
  EndIf
  If eEvent(cyc)=133
   headline$="HOSTAGE NEGOTIATIONS" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims that your regime",1,1
   Text x+5,y+150,"has violated "+Lower$(His$(g))+" human rights! "+He$(g)+"'ll pursue a",1,1
   Text x+5,y+175,"release in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=134
   headline$="CAREER KILLER" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims that working for you",1,1
   Text x+5,y+150,"has ruined "+Lower$(His$(g))+" career! "+He$(g)+" intends to pursue",1,1
   Text x+5,y+175,"compensation in court as soon as possible...",1,1
  EndIf
  If eEvent(cyc)=135
   headline$="THE KID IS NOT MY SON" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims that you're the",1,1
   Text x+5,y+150,"father of "+Lower$(His$(g))+" child! The matter will be",1,1
   Text x+5,y+175,"settled in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=136
   headline$="FINDERS KEEPERS" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" is claiming the rights to a",1,1
   Text x+5,y+150,"song that "+Lower$(He$(g))+" recorded with you! "+He$(g)+"'ll make "+Lower$(His$(g)),1,1
   Text x+5,y+175,"case in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=137
   headline$="RESPECT YOUR ROOTS" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims that your current material",1,1
   Text x+5,y+150,"is a product of "+fedName$(eFed(cyc))+"! "+He$(g)+"'ll make "+Lower$(His$(g)),1,1
   Text x+5,y+175,"case in court over the following weeks...",1,1
  EndIf
  If eEvent(cyc)=138
   headline$="FREE SAMPLES" : ChannelPitch chTheme,40000
   Text x+5,y+125,charName$(char)+" claims that one of your",1,1
   Text x+5,y+150,"songs samples "+Lower$(His$(g))+" work! "+He$(g)+"'ll make "+Lower$(His$(g)),1,1
   Text x+5,y+175,"case in court over the following weeks...",1,1
  EndIf
  ;label issues
  If eEvent(cyc)=200
   If eCharged(cyc)=0 Then ProduceSound(0,sArtReact(4),0,0.5) : eCharged(cyc)=1
   headline$="NEW KING IN TOWN"
   Text x+5,y+138,charName$(char)+" has been appointed as",1,1
   Text x+5,y+166,"the new manager of "+fedName$(eFed(cyc))+"!",1,1 
  EndIf
  If eEvent(cyc)=201 And fedRanked(eFed(cyc))=1
   headline$="GREATEST SHOW ON EARTH"
   If eCharged(cyc)=0 Then ProduceSound(0,sArtReact(4),0,0.5) : eCharged(cyc)=1
   Text x+5,y+138,fedName$(eFed(cyc))+" have overtaken "+fedName$(fedOldList(fedRanked(eFed(cyc)))),1,1
   Text x+5,y+166,"as the world's leading music label!",1,1
  EndIf
  If eEvent(cyc)=201 And fedRanked(eFed(cyc))>1
   headline$="NEW WORLD ORDER"
   Text x+5,y+138,fedName$(eFed(cyc))+" have overtaken "+fedName$(fedOldList(fedRanked(eFed(cyc)))),1,1
   Text x+5,y+166,"as the world's "+textNumber$(fedRanked(eFed(cyc)))+" biggest music label...",1,1
  EndIf
  If eEvent(cyc)=202
   headline$="THE NEXT BIG THING"
   Text x+5,y+138,fedName$(eFed(cyc))+" and its artists seem to",1,1
   Text x+5,y+166,"be getting more popular with the public!",1,1
  EndIf
  If eEvent(cyc)=203
   headline$="OLD NEWS"
   Text x+5,y+138,fedName$(eFed(cyc))+" and its artists seem to",1,1
   Text x+5,y+166,"be losing their appeal to the public...",1,1
  EndIf
  If eEvent(cyc)=204
   headline$="QUALITY CONTROL"
   Text x+5,y+138,fedName$(eFed(cyc))+" and its artists seem to",1,1
   Text x+5,y+166,"be getting more respect from music fans!",1,1
  EndIf
  If eEvent(cyc)=205
   headline$="SLIPPERY SLOPE"
   Text x+5,y+138,fedName$(eFed(cyc))+" and its artists seem to",1,1
   Text x+5,y+166,"be losing the respect of music fans...",1,1
  EndIf
  If eEvent(cyc)=206
   headline$="THE IN THING"
   Text x+5,y+138,"The entire music industry seems to be",1,1
   Text x+5,y+166,"enjoying a resurgence in recent weeks!",1,1
  EndIf
  If eEvent(cyc)=207
   headline$="OLD NEWS"
   Text x+5,y+138,"The entire music industry seems to be",1,1
   Text x+5,y+166,"losing the interest of the public...",1,1 
  EndIf 
  ;display headline
  SetFont fontNews(10) : Color 0,0,0
  Text x+5,y-63,headline$,1,1
  ;photo display
  If showChar>0
   If refChar>0 Then DrawImage charPhoto(refChar),x+70,y+33
   If showBand=1 And charBand(showChar)>0
    DisplayBand(charBand(showChar),x+145,y+34)
   Else
    DrawImage charPhoto(showChar),x+145,y+34
   EndIf
  EndIf
  ;prompt
  If foc=9 And gotim>20
   SetFont fontNews(2)
   Outline(">>> CLICK TO PROCEED >>>",x,y+210,100,100,100,255,255,255)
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
 PlaySound sMenuGo 
 Loader("Please Wait","Finding Meetings")
 RiskContractOffers()
 RiskLabelMeetings()
 RiskBookings()
 RiskCollaborations()
 RiskBandMeetings()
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

;/////////////////////////////////////////////////////////////////////////////////////
;------------------------------ RELATED FUNCTIONS ------------------------------------
;/////////////////////////////////////////////////////////////////////////////////////

;QUEUE REACTIONS TO TRADE
Function FindTradeReactions(char,label)
 For v=1 To no_chars
  If char<>v And charBand(char)<>charBand(v) And charFed(v)=<5
   ;react to departures
   If charFed(char)=charFed(v) And label<>charFed(v)
    If charRelationship(v,char)>0 Then charTradeReaction(v)=-char
    If charRelationship(v,char)<0 Then charTradeReaction(v)=char
   EndIf
   ;react to arrivals
   If charFed(char)<>charFed(v) And label=charFed(v)
    If charRelationship(v,char)>0 Then charTradeReaction(v)=char
    If charRelationship(v,char)<0 Then charTradeReaction(v)=-char
   EndIf
  EndIf
 Next
End Function