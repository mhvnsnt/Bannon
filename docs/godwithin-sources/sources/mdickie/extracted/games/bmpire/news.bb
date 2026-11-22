;///////////////////////////// BOOKING MPIRE /////////////////////////////
;----------------------------- NEWS & AFTERMATH ----------------------------

;////////////////////// 18. AFTERMATH /////////////////////////////
Function Aftermath()
;TRANSLATE HEALTH (of ALL characters)
For cyc=1 To no_plays
 char=pChar(cyc)
 ;translate health
 If optHealth=0 Then pHealth(cyc)=pHealth(cyc)*4
 If optHealth=1 Then pHealth(cyc)=pHealth(cyc)*2
 If optHealth=2 Then pHealth(cyc)=pHealth(cyc)*1
 charHealth(char)=pHealth(cyc)
 ;acknowledge limb loss
 If pLimbIntact(cyc,10)=0 Or pLimbIntact(cyc,11)=0 Then charDisability(char)=1
 If pLimbIntact(cyc,8)=0 Or pLimbIntact(cyc,9)=0 Then charDisability(char)=2
 If pLimbIntact(cyc,6)=0 Or pLimbIntact(cyc,7)=0 Then charDisability(char)=3
 If pLimbIntact(cyc,6)=0 And pLimbIntact(cyc,7)=0 Then charDisability(char)=4
 If pLimbIntact(cyc,17)=0 Or pLimbIntact(cyc,18)=0 Then charDisability(char)=5
 If pLimbIntact(cyc,15)=0 Or pLimbIntact(cyc,16)=0 Then charDisability(char)=6
 If pLimbIntact(cyc,13)=0 Or pLimbIntact(cyc,14)=0 Then charDisability(char)=7
 If pLimbIntact(cyc,8)=0 And pLimbIntact(cyc,9)=0 And pLimbIntact(cyc,15)=0 And pLimbIntact(cyc,16)=0 Then charDisability(char)=8
 If pLimbIntact(cyc,2)=0 Then charHairStyle(char,1)=0 : charHairStyle(char,2)=0 : charHairStyle(char,3)=0
 ;injuries for extras
 If cyc>no_wrestlers And pInjured(cyc)>0 And charInjured(char)=0 Then charInjured(char)=Rnd(1,4)
Next
;SET STAT CHANGES
For cyc=1 To no_wrestlers
 char=pChar(cyc)
 ;reset 'old' values
 charEvent(char)=0
 ResetOldValues(char)
 ;initiate values
 charNewHealth(char)=charHealth(char)
 charNewPop(char)=charPop(char)
 charNewStr(char)=charStr(char)
 charNewSkl(char)=charSkl(char)
 charNewAgl(char)=charAgl(char)
 charNewStam(char)=charStam(char)
 charNewCharm(char)=charCharm(char)
 charNewTough(char)=charTough(char)
 charNewHap(char)=charHap(char)
 charNewRep(char)=charRep(char)
 ;restore a little health
 If matchOfficial=1 Or matchWinner=cyc Then charNewHealth(char)=charNewHealth(char)+Rnd(0,25)
 ;find squash
 squash=0
 If pHealth(matchWinner)>pHealth(matchLoser)+100 Then squash=1
 If matchMins=<(1+optHealth) Then squash=1
 ;winning effects
 If matchWinner=cyc Or pTeam(cyc)=pTeam(matchWinner)
  charNewPop(char)=charNewPop(char)+Rnd(0,2)
  charNewHap(char)=charNewHap(char)+Rnd(0,2) 
  If matchWinner=cyc
   If squash=1 ;squash bonus
    charNewPop(char)=charNewPop(char)+Rnd(0,1) : charNewHap(char)=charNewHap(char)+Rnd(0,1) 
   EndIf
   If pPop(cyc)<pPop(matchLoser)-5 ;underdog bonus
    charNewPop(char)=charNewPop(char)+Rnd(0,1) : charNewHap(char)=charNewHap(char)+Rnd(0,1) 
   EndIf
   If pInjured(cyc)>0 Then charNewPop(char)=charNewPop(char)+Rnd(0,1) ;injured bonus
   If (no_wrestlers>2 And matchTeams=0) Or (cyc=1 And no_wrestlers=3 And matchTeams>0) ;handicap bonus
    charNewPop(char)=charNewPop(char)+Rnd(0,1) : charNewHap(char)=charNewHap(char)+Rnd(0,1) 
   EndIf
   If TitleHolder(pChar(cyc)) And matchChamps=>2 ;title bonus
    charNewPop(char)=charNewPop(char)+Rnd(0,1) : charNewHap(char)=charNewHap(char)+Rnd(0,1)
    If TitleHolder(pChar(cyc))=1 Then charNewPop(char)=charNewPop(char)+Rnd(0,1) : charNewHap(char)=charNewHap(char)+Rnd(0,1) 
   EndIf
   If gamSchedule(GetDate())=2 ;PPV bonus 
    charNewPop(char)=charNewPop(char)+Rnd(0,1) : charNewHap(char)=charNewHap(char)+Rnd(0,1) 
   EndIf
  EndIf
 EndIf
 ;losing effects
 If matchWinner>0 And matchWinner<>cyc And pTeam(cyc)<>pTeam(matchWinner)
  charNewPop(char)=charNewPop(char)-Rnd(0,1) 
  charNewHap(char)=charNewHap(char)-Rnd(0,2) 
  If matchLoser=cyc 
   If no_wrestlers>2 ;singled out! 
    charNewPop(char)=charNewPop(char)-Rnd(0,1) : charNewHap(char)=charNewHap(char)-1
   EndIf
   If squash=1 ;squash humiliation
    charNewPop(char)=charNewPop(char)-Rnd(0,1) : charNewHap(char)=charNewHap(char)-Rnd(0,1) 
   EndIf
   If pPop(matchWinner)<pPop(cyc)-5 ;underdog humiliation
    charNewPop(char)=charNewPop(char)-Rnd(0,1) : charNewHap(char)=charNewHap(char)-Rnd(0,1) 
   EndIf
  EndIf
 EndIf
 ;good/bad match psychology
 If gamSchedule(GetDate())<5
  If MatchRating()=>4 Then charNewPop(char)=charNewPop(char)+Rnd(0,1) : charNewHap(char)=charNewHap(char)+Rnd(0,1)
  If MatchRating()=5 Then charNewPop(char)=charNewPop(char)+1 : charNewHap(char)=charNewHap(char)+1
  If MatchRating()=<2 Or matchQuit=1 Then charNewHap(char)=charNewHap(char)-Rnd(0,1)
  If MatchRating()=1 Or matchQuit=1 Then charNewPop(char)=charNewPop(char)-1 : charNewHap(char)=charNewHap(char)-1
 EndIf
 ;block if sparring
 If screenAgenda=7 Then charNewPop(char)=charPop(char) : charNewHap(char)=charHap(char)
 ;natural developments
 If screenAgenda=7 Then range1=0 Else range1=-3
 If charAge(char)=>optOldAge Then range2=0 Else range2=3
 If matchMins=>2
  randy=Rnd(0,3)
  If randy=0 Then charNewStr(char)=charNewStr(char)+Rnd(range1,range2)
  randy=Rnd(0,3)
  If randy=0 Then charNewSkl(char)=charNewSkl(char)+Rnd(range1,range2)
  randy=Rnd(0,3)
  If randy=0 Then charNewAgl(char)=charNewAgl(char)+Rnd(range1,range2)
  randy=Rnd(0,3)
  If randy=0 Then charNewStam(char)=charNewStam(char)+Rnd(range1,range2)
  randy=Rnd(0,3)
  If randy=0 And matchPromo>0 Then charNewCharm(char)=charNewCharm(char)+Rnd(-3,3)
  randy=Rnd(0,3)
  If randy=0 Then charNewTough(char)=charNewTough(char)+Rnd(range1,range2)
  randy=Rnd(0,3)
  If randy=0 Then charNewRep(char)=charNewRep(char)+Rnd(-3,3)
 EndIf
 ;----------------- get urgent EVENTs --------------------------------
 If pInjured(cyc)>0 And charInjured(char)=0 Then charEvent(char)=1 ;regular injury
 randy=Rnd(0,6)
 If randy=<3 And pInjured(cyc)=2 Then charEvent(char)=2 ;bad injury
 If randy=>4 And randy=<5 And pInjured(cyc)=2 Then charEvent(char)=3 ;crippled!
 If randy=6 And pInjured(cyc)=2 And char<>gamChar Then charEvent(char)=4 ;dead!
 randy=Rnd(0,5)
 If randy=0 And charEvent(char)=0 And pBloody(cyc)=>2 Then charEvent(char)=5 ;stitches
 randy=Rnd(0,10)
 If randy=0 And pInjured(cyc)=1 And charInjured(char)=0 Then charEvent(char)=6 ;false alarm
 ;random stuff
 If charEvent(char)=0 And screenAgenda<>7 And charFed(char)=gamFed
  enemy=0
  For count=1 To no_wrestlers
   If pChar(count)=charRealEnemy(char) And cyc<>count And pTeam(cyc)<>pTeam(count) Then enemy=1
  Next
  randy=Rnd(0,charTough(char)/20)
  If randy=0 And enemy=1 And matchTeams=>0 Then charEvent(char)=7 ;worked stiff
  randy=Rnd(0,charRep(char)/5)
  If randy=0 And matchLoser=cyc Then charEvent(char)=8 ;sulk at loss
  randy=Rnd(0,charRep(char)/2)
  If randy=0 Then charEvent(char)=9 ;gone home early
  randy=Rnd(0,15)
  If randy=0 And MatchRating()=>4 And matchTeams=>0 Then charEvent(char)=10 ;become friends
  randy=Rnd(0,charRep(char)/3)
  If randy=0 And MatchRating()=<3 And matchTeams=>0 Then charEvent(char)=11 ;become enemies
  randy=Rnd(0,100-GetStyle(char))
  If randy=<1 And MatchContent()=>3 And GetStyle(char)=>35 Then charEvent(char)=12 ;disgusted
  randy=Rnd(0,GetStyle(char))
  If randy=<1 And MatchContent()=<2 And GetStyle(char)<35 Then charEvent(char)=13 ;bored 
  randy=Rnd(0,1)
  If randy=0 And charWorked(char)=>2 And gamSchedule(GetDate())<5 And pChar(cyc)<>gamChar
   charEvent(char)=14 ;overworked
  EndIf
  If gamSchedule(GetDate())=>5
   If matchWinner>0 And pTeam(matchWinner)<>pTeam(cyc) And matchLoser=cyc
    charEvent(char)=15 ;lost interpromotional
   EndIf
   If matchWinner=cyc Then charEvent(char)=16 ;won interpromotional
  EndIf
  If matchPromo>0 And promoLogic=0 And (cyc=actor(1) Or cyc=actor(2) Or cyc=actor(3))
   charEvent(char)=17 ;nonsensical promo! 
  EndIf
  If matchPromo=29 And cyc=1 Then charEvent(char)=18 ;sold-out promo! 
  If matchPromo=-1 And promoMesser>0 And cyc=promoMesser Then charEvent(char)=19 ;screwed up promo! 
  If matchPromo=47 Or matchPromo=48 Or matchPromo=49
   If cyc=1 Then charEvent(char)=20 ;shoot consequences! 
  EndIf
 EndIf
 ;INVASION CONSEQUENCES!
 If matchPromo=56
  If cyc=1 And pTeam(cyc)=pTeam(matchWinner) Then charEvent(char)=50 ;victory!
  ;defeats
  If cyc=3 And (pTeam(cyc)=pTeam(matchWinner) Or matchQuit=1)
   randy=Rnd(0,5)
   If randy=0 Or (randy=3 And fedBank(fed)=<0) Then charEvent(char)=51 : gamVariable=1 ;light sabotage
   If randy=1 Or (randy=2 And CountProduce()=0) Then charEvent(char)=52 : gamVariable=2 ;explosive sabotage
   If randy=2 And CountProduce()>0 ;sabotaged production 
    charEvent(char)=53
    Repeat
     prodSabotage=Rnd(2,15)
    Until gamProduce(prodSabotage)=1
    gamProduce(prodSabotage)=0
   EndIf
   If randy=3 ;stole money
    charEvent(char)=54 : fedBank(fed)=fedBank(fed)/2
    fedBank(fed)=RoundOff(fedBank(fed),10) 
    fedBank(charFed(pChar(cyc)))=fedBank(charFed(pChar(cyc)))+fedBank(fed)
   EndIf
   If randy=4 ;abused roster 
    charEvent(char)=55 
    For count=1 To fedSize(fed)
     guy=fedRoster(fed,count)
     If charVacant(guy)=0 And charInjured(guy)=0 
      charHealth(guy)=0 
      randy=Rnd(0,2)
      If randy=0 Then charInjured(guy)=1 
     EndIf
    Next
   EndIf
   If randy=5 Then charEvent(char)=56 : gamVariable=3 : gamAttendance=0 ;send fans home!
  EndIf
 EndIf
 ;------------ APPLY EVENTS -----------------------
 If charEvent(char)=1 ;regular injury
  charInjured(char)=Rnd(1,6) : charNewHealth(char)=0
  charNewStr(char)=charNewStr(char)-Rnd(1,10)
  charNewSkl(char)=charNewSkl(char)-Rnd(1,10)
  charNewAgl(char)=charNewAgl(char)-Rnd(1,10)
  charNewStam(char)=charNewStam(char)-Rnd(1,10)
  charNewTough(char)=charNewTough(char)-Rnd(1,10)
  charNewHap(char)=charNewHap(char)-Rnd(1,10)
 EndIf
 If charEvent(char)=2 ;bad injury
  charInjured(char)=Rnd(5,20) : charNewHealth(char)=0
  charNewStr(char)=charNewStr(char)-Rnd(5,20)
  charNewSkl(char)=charNewSkl(char)-Rnd(5,20)
  charNewAgl(char)=charNewAgl(char)-Rnd(5,20)
  charNewStam(char)=charNewStam(char)-Rnd(5,20)
  charNewTough(char)=charNewTough(char)-Rnd(5,20)
  charNewHap(char)=charNewHap(char)/2
  fedRep(fed)=fedRep(fed)-1
 EndIf
 If charEvent(char)=3 ;crippled
  charInjured(char)=Rnd(5,20) : charNewHealth(char)=0
  charNewStr(char)=1 : charNewSkl(char)=1 : charNewAgl(char)=1
  charNewStam(char)=1 : charNewTough(char)=1 : charNewHap(char)=1
  charStance(char)=4 : charWalk(char)=4
  fedRep(fed)=fedRep(fed)-1
 EndIf
 If charEvent(char)=4 ;dead
  charInjured(char)=99 : charNewHealth(char)=0 : Trade(char,charFed(char),9)
  dater=GetDate()+1
  If dater>48 Then dater=1
  If gamProduce(5)=1 Then gamSchedule(dater)=3 
  fedRep(fed)=fedRep(fed)-1
 EndIf
 If charEvent(char)=5 ;stitches
  charInjured(char)=1 : charNewHealth(char)=charNewHealth(char)/2
  charNewTough(char)=charNewTough(char)+Rnd(0,5)
  charNewHap(char)=charNewHap(char)-Rnd(0,5)  
 EndIf
 If charEvent(char)=7 ;worked stiff
  charInjured(char)=1 : charNewHealth(char)=0
  charNewHap(char)=charNewHap(char)-Rnd(1,10)
 EndIf
 If charEvent(char)=8 ;sulk at loss
  charVacant(char)=Rnd(1,4)
  charNewHap(char)=charNewHap(char)-Rnd(1,10)
  charNewRep(char)=charNewRep(char)-Rnd(0,5)
 EndIf
 If charEvent(char)=9 ;go home early
  charVacant(char)=1 : charNewRep(char)=charNewRep(char)-1
 EndIf
 If charEvent(char)=10 ;become friends
  Repeat
   newbie=Rnd(1,no_wrestlers)
  Until cyc<>newbie
  BecomeRealFriends(char,pChar(newbie))
  charNewHap(char)=charNewHap(char)+Rnd(1,3)
  charNewRep(char)=charNewRep(char)+1
 EndIf
 If charEvent(char)=11 ;become enemies
  Repeat
   newbie=Rnd(1,no_wrestlers)
  Until cyc<>newbie
  BecomeRealEnemies(char,pChar(newbie))
  charNewHap(char)=charNewHap(char)-Rnd(1,3)
  charNewRep(char)=charNewRep(char)-1
 EndIf
 If charEvent(char)=>12 And charEvent(char)=<14 ;bored/disgusted/overworked
  charNewHap(char)=charNewHap(char)-Rnd(1,5)
  charNewRep(char)=charNewRep(char)-1
 EndIf
 If charEvent(char)=15 ;lost interpromotional
  fedder=gamSchedule(GetDate())-4
  charNewPop(char)=charNewPop(char)-1
  charNewHap(char)=charNewHap(char)-Rnd(1,5)
  fedPop(gamFed)=fedPop(gamFed)-1
  fedPop(fedder)=fedPop(fedder)+1
 EndIf
 If charEvent(char)=16 ;won interpromotional
  fedder=gamSchedule(GetDate())-4
  charNewPop(char)=charNewPop(char)+1
  charNewHap(char)=charNewHap(char)+Rnd(1,5)
  fedPop(gamFed)=fedPop(gamFed)+1
  fedPop(fedder)=fedPop(fedder)-1
 EndIf
 If charEvent(char)=17 ;nonsensical promo
  charNewPop(char)=charNewPop(char)-1
  charNewCharm(char)=charNewCharm(char)-1
  charNewHap(char)=charNewHap(char)-Rnd(1,5)
  charNewRep(char)=charNewRep(char)-1
 EndIf
 If charEvent(char)=18 ;sold-out promo
  charNewPop(char)=charNewPop(char)-Rnd(1,5)
  charNewCharm(char)=charNewCharm(char)-Rnd(1,5)
  charNewHap(char)=charNewHap(char)-Rnd(1,5)
  charNewRep(char)=charNewRep(char)-Rnd(1,5)
  fedBank(fed)=fedBank(fed)+10000
  fedPop(fed)=fedPop(fed)-1
  fedRep(fed)=fedRep(fed)-1
 EndIf
 If charEvent(char)=19 ;screwed up promo
  charNewPop(char)=charNewPop(char)-Rnd(1,3)
  charNewCharm(char)=charNewCharm(char)-Rnd(1,3)
  charNewHap(char)=charNewHap(char)-Rnd(1,5)
  charNewRep(char)=charNewRep(char)-1
 EndIf
 If charEvent(char)=20 ;shoot promo!
  charNewPop(char)=charNewPop(char)+Rnd(0,1)
  charNewCharm(char)=charNewCharm(char)+Rnd(0,1)
  charNewHap(char)=charNewHap(char)-Rnd(0,5)
  charNewRep(char)=charNewRep(char)-Rnd(0,5)
  fedRep(fed)=fedRep(fed)-Rnd(1,5)
 EndIf
 ;STATUS CHANGES (if nothing else)
 If charEvent(char)=0
  ;title wins
  If oldChampWorld<>char And fedChampWorld(fed)=char Then charEvent(char)=30
  If oldChampInter<>char And fedChampInter(fed)=char Then charEvent(char)=31
  If oldChampTag1<>char And oldChampTag2<>char
   If fedChampTag1(fed)=char Or fedChampTag2(fed)=char Then charEvent(char)=32
  EndIf
  ;lose hair/career
  If matchChamps=5 And matchWinner<>cyc And pTeam(cyc)<>pTeam(matchWinner) Then charEvent(char)=33
  If matchChamps=6 And matchWinner<>cyc And pTeam(cyc)<>pTeam(matchWinner) Then charEvent(char)=34
  ;misc
  If charHeel(char)<>pHeel(cyc) Then charEvent(char)=35 ;change of allegiance 
  If cyc=1 And matchPromo=50 Then charEvent(char)=36 ;new booker!
  If cyc=1 And matchPromo=51 Then charEvent(char)=37 ;failed!
  If cyc=1 And matchPromo=52 Then charEvent(char)=38 ;success! 
 EndIf
 ;booker switch effects
 If matchPromo=50 And cyc=1 
  charNewPop(char)=charNewPop(char)+Rnd(1,5) : charNewHap(char)=charNewHap(char)+Rnd(5,15) : charNewRep(char)=charNewRep(char)+Rnd(1,10)
 EndIf
 If matchPromo=50 And cyc=2
  charNewPop(char)=charNewPop(char)-Rnd(1,5) : charNewHap(char)=charNewHap(char)/2 : charNewRep(char)=charNewRep(char)-Rnd(1,10)
 EndIf
 ;check limits
 charHeel(char)=pHeel(cyc)
 CheckNewLimits(char)
Next
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
keytim=0 : go=0 : gotim=-20 : foc=1 : cyc=1 : charged=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 AlterStats(pChar(cyc))
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) Or KeyDown(keyEscape)
	  If keytim=0
	   If foc=11 Then foc=1 : cyc=cyc+1 : keytim=10 : PlaySound sMenuBrowse : gotim=0
	   If cyc>no_wrestlers Then cyc=no_wrestlers : foc=11 : go=1
	  Else
	   If foc<11 Then keytim=keytim-8
	  EndIf
	 EndIf 
	EndIf
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
If gamSchedule(GetDate())=>5 Or matchPromo=56
 DrawImage gFed(charFed(pChar(cyc))),400,75
Else
 DrawImage gFed(fed),400,75
EndIf
;match analysis
NightBreakdown(162,1)
;wrestler profile w/highlighter
x=190 : y=27
DrawProfile(pChar(cyc),x,y)
;office
DrawOffice(pChar(cyc),300)
;events
If foc=11 And gotim=>50
 g=GetGender(pChar(cyc))
 SetFont font2b
 Color 255,255,255
 If charEvent(pChar(cyc))=0 Then Text 400,485,"Nothing to report...",1,1
 If charEvent(pChar(cyc))=1
  Text 400,470,pName$(cyc)+" sustained an injury in that match.",1,1
  Text 400,505,He$(g)+" will be out of action for "+charInjured(pChar(cyc))+" weeks...",1,1
 EndIf
 If charEvent(pChar(cyc))=2
  ChannelPitch chSong,40000
  Text 400,455,pName$(cyc)+" sustained a serious injury in that",1,1
  Text 400,490,"match. "+He$(g)+" will be out of action for "+charInjured(pChar(cyc))+" weeks.",1,1
  Text 400,525,"Even then "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
 EndIf
 If charEvent(pChar(cyc))=3
  ChannelPitch chSong,40000
  Text 400,455,pName$(cyc)+" sustained an extremely serious injury in that match.",1,1
  Text 400,490,He$(g)+" was rushed to hospital, where doctors fear "+Lower$(He$(g))+" may be paralysed.",1,1
  Text 400,525,His$(g)+" wrestling career is almost certainly over...",1,1
 EndIf
 If charEvent(pChar(cyc))=4
  ChannelPitch chSong,40000
  Text 400,455,pName$(cyc)+" sustained an extremely serious injury in that match.",1,1
  Text 400,490,"Emergency medics did their best, but were not able to resuscitate "+Lower$(Him$(g))+".",1,1
  Text 400,525,pName$(cyc)+" has died as a result of his injuries. "+He$(g)+" was "+charAge(pChar(cyc))+"...",1,1
 EndIf
 If charEvent(pChar(cyc))=5
  Text 400,470,pName$(cyc)+" took some nasty shots to the head in",1,1
  Text 400,505,"that bout. "+He$(g)+"'ll be nursing stitches until next week...",1,1
 EndIf
 If charEvent(pChar(cyc))=6
  Text 400,455,"The injury that "+pName$(cyc)+" sustained in that",1,1
  Text 400,490,"match seems to be a false alarm! The medical team are",1,1
  Text 400,525,"satisfied that no serious damage has been done...",1,1
 EndIf
 If charEvent(pChar(cyc))=7  
  Text 400,455,pName$(cyc)+" claims that "+charName$(charEnemy(pChar(cyc)))+" went too",1,1
  Text 400,490,"far in that match and hit "+Him$(g)+" with some stiff shots.",1,1
  Text 400,525,He$(g)+"'s a little shaken and will need some time to recover...",1,1
 EndIf
 If charEvent(pChar(cyc))=8
  Text 400,470,pName$(cyc)+" was upset at the outcome of that match!",1,1
  Text 400,505,He$(g)+"'s stormed out of the arena in protest...",1,1
 EndIf
 If charEvent(pChar(cyc))=9
  Text 400,470,pName$(cyc)+" has decided to go home early!",1,1
  Text 400,505,"That was rather unprofessional of "+Him$(g)+"...",1,1
 EndIf
 If charEvent(pChar(cyc))=10
  Text 400,470,pName$(cyc)+" and "+charName$(charRealFriend(pChar(cyc)))+" seemed to enjoy",1,1
  Text 400,505,"working that match. They can't stop talking about it!",1,1
 EndIf
 If charEvent(pChar(cyc))=11
  Text 400,455,pName$(cyc)+" and "+charName$(charRealEnemy(pChar(cyc)))+" have been",1,1
  Text 400,490,"at each other's throats since they got backstage!",1,1
  Text 400,525,"There seems to be genuine animosity between them....",1,1
 EndIf
 If charEvent(pChar(cyc))=12
  Text 400,455,pName$(cyc)+" was disgusted at the hardcore",1,1
  Text 400,490,"content of that match! In future, "+Lower$(He$(g))+"'d like to",1,1
  Text 400,525,"be booked in a more respectable fashion...",1,1
 EndIf
 If charEvent(pChar(cyc))=13
  Text 400,455,pName$(cyc)+" was bored by the tame style of",1,1
  Text 400,490,"wrestling in that match! In future, "+Lower$(He$(g))+"'d like to",1,1
  Text 400,525,"be booked in more violent contests...",1,1
 EndIf
 If charEvent(pChar(cyc))=14
  Text 400,470,pName$(cyc)+" resented having to work that match!",1,1
  Text 400,505,He$(g)+" feels you're asking too much of "+Him$(g)+"...",1,1
 EndIf
 If charEvent(pChar(cyc))=15
  If gotim>65 And charged=0 Then PlaySound sCrowd(3) : charged=1
  Text 400,470,pName$(cyc)+"'s inter-promotional loss is",1,1
  Text 400,505,"bad news for "+fedName$(fed)+"...",1,1
 EndIf
 If charEvent(pChar(cyc))=16
  If gotim>65 And charged=0 Then PlaySound sCrowd(10) : charged=1
  Text 400,470,pName$(cyc)+"'s inter-promotional victory is",1,1
  Text 400,505,"great news for "+fedName$(fed)+"!",1,1
 EndIf
 If charEvent(pChar(cyc))=17
  Text 400,470,pName$(cyc)+" resented having to take part",1,1
  Text 400,505,"in a promo that didn't make sense!",1,1
 EndIf
 If charEvent(pChar(cyc))=18
  If gotim>65 And charged=0 Then PlaySound sCash : charged=1
  Text 400,470,pName$(cyc)+"'s promo for 'Bullhorn Beer' earned us",1,1
  Text 400,505,"$10'000, but it damaged the integrity of all concerned...",1,1
 EndIf
 If charEvent(pChar(cyc))=19
  Text 400,470,pName$(cyc)+"'s profile has taken a knock",1,1
  Text 400,505,"since "+Lower$(He$(g))+" screwed up that promo!",1,1
 EndIf
 If charEvent(pChar(cyc))=20
  Text 400,470,pName$(cyc)+"'s outburst was very entertaining,",1,1
  Text 400,505,"but it's damaged the reputations of all concerned!",1,1
 EndIf
 If charEvent(pChar(cyc))=30
  If gotim>65 And charged=0 Then PlaySound sCrowd(10) : charged=1
  Text 400,470,pName$(cyc)+" is the NEW World Champion",1,1
  Text 400,505,"of "+fedName$(fed)+"!",1,1
 EndIf
 If charEvent(pChar(cyc))=31
  If gotim>65 And charged=0 Then PlaySound sCrowd(10) : charged=1
  Text 400,470,pName$(cyc)+" is the NEW Inter Champion",1,1
  Text 400,505,"of "+fedName$(fed)+"!",1,1
 EndIf
 If charEvent(pChar(cyc))=32
  If gotim>65 And charged=0 Then PlaySound sCrowd(10) : charged=1
  Text 400,470,pName$(cyc)+" is one of "+fedName$(fed)+"'s",1,1
  Text 400,505,"NEW Tag Team Champions!",1,1
 EndIf
 If charEvent(pChar(cyc))=33
  charVariable(pChar(cyc))=3
  Text 400,470,pName$(cyc)+" has shaved off all of "+Lower$(His$(g))+" hair to",1,1
  Text 400,505,"sell the 'Hair vs Hair' stipulation in that match!",1,1
 EndIf
 If charEvent(pChar(cyc))=34
  Text 400,470,pName$(cyc)+" must stay off screen for the next month",1,1
  Text 400,505,"to sell that match's 'Loser Leaves Town' stipulation!",1,1
 EndIf
 If charEvent(pChar(cyc))=35 And charHeel(pChar(cyc))=0
  Text 400,485,pName$(cyc)+" is now an established Face...",1,1
 EndIf
 If charEvent(pChar(cyc))=35 And charHeel(pChar(cyc))=1
  Text 400,485,pName$(cyc)+" is now an established Heel...",1,1
 EndIf
 If charEvent(pChar(cyc))=36
  If fedPop(fed)>50 Then fedPop(fed)=50
  If gotim>65 And charged=0 Then PlaySound sCrowd(10) : charged=1
  Text 400,470,"Congratulations on becoming the NEW booker",1,1
  Text 400,505,"of "+fedName$(fed)+"!",1,1
 EndIf
 If charEvent(pChar(cyc))=37
  If gotim>65 And charged=0 Then PlaySound sCrowd(3) : charged=1
  Text 400,470,"Commiserations on losing your job as the",1,1
  Text 400,505,"booker of "+fedName$(fed)+"...",1,1
 EndIf 
 If charEvent(pChar(cyc))=38
  If gotim>65 And charged=0 Then PlaySound sCrowd(10) : charged=1
  Text 400,470,"Congratulations on your success!",1,1
  Text 400,505,"Good luck with whatever you choose to do next...",1,1
 EndIf 
 ;invasions
 If charEvent(pChar(cyc))=50
  If gotim>65 And charged=0 Then PlaySound sCrowd(10) : charged=1
  Text 400,470,"Congratulations on removing "+fedName$(charFed(pChar(3))),1,1
  Text 400,505,"from the building before they did any damage!",1,1
 EndIf
 If charEvent(pChar(cyc))=51
  If gotim>65 And charged=0 Then PlaySound sCrowd(3) : charged=1
  Text 400,470,fedName$(charFed(pChar(3)))+" managed to invade",1,1
  Text 400,505,"the arena and destroyed the lighting system!",1,1
 EndIf
 If charEvent(pChar(cyc))=52
  If gotim>65 And charged=0 Then PlaySound sCrowd(3) : charged=1
  Text 400,470,fedName$(charFed(pChar(3)))+" managed to invade",1,1
  Text 400,505,"the arena and planted dozens of explosives!",1,1
 EndIf
 If charEvent(pChar(cyc))=53
  If gotim>65 And charged=0 Then PlaySound sCrowd(3) : charged=1
  Text 400,470,fedName$(charFed(pChar(3)))+" invaded our warehouse",1,1
  Text 400,505,"and destroyed the '"+prodName$(prodSabotage)+"' production!",1,1
 EndIf 
 If charEvent(pChar(cyc))=54
  If gotim>65 And charged=0 Then PlaySound sCrowd(3) : charged=1
  Text 400,470,fedName$(charFed(pChar(3)))+" managed to invade",1,1
  Text 400,505,"our office and stole $"+GetFigure$(fedBank(fed))+" from the safe!",1,1
 EndIf 
 If charEvent(pChar(cyc))=55
  If gotim>65 And charged=0 Then PlaySound sCrowd(3) : charged=1
  Text 400,470,fedName$(charFed(pChar(3)))+" invaded the locker room",1,1
  Text 400,505,"and assaulted every wrestler they could find!",1,1
 EndIf 
 If charEvent(pChar(cyc))=56
  If gotim>65 And charged=0 Then PlaySound sCrowd(3) : charged=1
  Text 400,470,fedName$(charFed(pChar(3)))+" got through to our",1,1
  Text 400,505,"fans and told them all to go home!",1,1
 EndIf 
EndIf
;inst
SetFont font1
Outline("ENTER/ESC=Proceed",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
If screenAgenda<>7 And matchPromo<>56
 gamEntertain=gamEntertain+entTotal
 gamHardcore=gamHardcore+entHardTotal
EndIf
If matchPromo=50 Then InitCareer() ;career begins!!!
screen=17
;SaveChars()
SaveProgress()
;find post-match meetings
If gamSchedule(GetDate())<5 And screenAgenda<>7 And matchPromo<>50 And matchPromo<>51 And matchPromo<>52 And matchPromo<>56
 ;based on last match:
 negChar=0 : negTopic=0
 For cyc=1 To no_wrestlers
  If pInvader(cyc)>0
   randy=Rnd(0,2)
   If randy=0 And charEnemy(pChar(cyc))<>pChar(pInvader(cyc)) And charFed(pChar(pInvader(cyc)))=fed
    negChar=pChar(cyc) : pChar(4)=pChar(pInvader(cyc)) : negTopic=18 ;start feud from inter
   EndIf
   If randy=1 And matchLoser=cyc And charFriend(pChar(matchWinner))<>pChar(pInvader(cyc)) And charFed(pChar(pInvader(cyc)))=fed And pInvader(cyc)<>pInvader(matchWinner)
    negChar=pChar(matchWinner) : pChar(4)=pChar(pInvader(cyc)) : negTopic=19 ;start team from inter
   EndIf
  EndIf
  randy=Rnd(0,10)
  If pChar(matchLoser)=oldChampWorld And pChar(matchWinner)=fedChampWorld(fed) Then randy=Rnd(0,4)
  If pChar(matchLoser)=oldChampInter And pChar(matchWinner)=fedChampInter(fed) Then randy=Rnd(0,4)
  If randy=0 And matchWinner>0 And matchWinner<>cyc And entClose=1 And no_wrestlers=2 And matchMins=>2 And charEnemy(pChar(cyc))<>pChar(matchWinner)
   negChar=pChar(cyc) : pChar(4)=pChar(matchWinner) : negTopic=52 ;close rematch
  EndIf
  randy=Rnd(0,20)
  If randy=0 And matchLoser=cyc And no_refs>0 And charEnemy(pChar(cyc))<>pChar(matchRef) And negTopic=0
   negChar=pChar(cyc) : pChar(4)=pChar(matchRef) : negTopic=53 ;blame ref
  EndIf
  randy=Rnd(0,6)
  If randy=0 And pTeam(matchLoser)=pTeam(cyc) And matchLoser<>cyc And matchTeams>0 And no_wrestlers=4 And charFriend(pChar(cyc))=pChar(matchLoser)
   negChar=pChar(cyc) : pChar(4)=pChar(matchLoser) : negTopic=54 ;team implodes
  EndIf
  If negTopic=0 And matchMins=>2
   randy=Rnd(0,6)
   If randy=0 And MatchContent()=>4 And charHeel(pChar(cyc))=0 Then negChar=pChar(cyc) : negTopic=55 ;turn heel from violence
   randy=Rnd(0,15)
   If randy=0 And MatchContent()=1 And charHeel(pChar(cyc))=1 Then negChar=pChar(cyc) : negTopic=56 ;turn face from clean match
   randy=Rnd(0,20)
   If randy=0 And charHeel(pChar(cyc))=0 Then negChar=pChar(cyc) : negTopic=-1 ;standard heel turn
   If randy=0 And charHeel(pChar(cyc))=1 Then negChar=pChar(cyc) : negTopic=1 ;standard face turn
  EndIf
 Next
 randy=Rnd(0,5)
 If randy=0 And MatchContent()=>4 And fedBank(fed)>0 And negTopic=0 Then negChar=62 : negTopic=69 ;hardcore compensation
 If negChar>0 And negChar<>gamChar And negTopic<>0 Then screen=23
 ;standard meeting if nothing else
 If negTopic=0 Then RiskMeeting(3)
EndIf
;back from sparring
If screenAgenda=7 Then screen=20
;game over
If matchPromo=51
 Trade(gamChar,gamFed,8)
 Repeat 
  fedBooker(gamFed)=fedRoster(gamFed,Rnd(1,fedSize(gamFed))) 
 Until fedBooker(gamFed)<>gamChar
 gamChar=0 : gamFed=0 : screen=8
EndIf
;unlock fed upon success
If matchPromo=52 Then gamCompleted=1 : fedUnlocked(gamFed)=1 : screen=8
End Function

;ALTER STATS PROCESS
Function AlterStats(char)
	 If foc=1 And keytim=0
	  If charNewHealth(char)=0 And charHealth(char)>20 Then range=5 Else range=1
	  If charHealth(char)<charNewHealth(char) Then charHealth(char)=charHealth(char)+range : keytim=2
	  If charHealth(char)>charNewHealth(char) Then charHealth(char)=charHealth(char)-range : keytim=2
	  If charHealth(char)=charNewHealth(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=2 And keytim=0
	  If charNewPop(char)=1 And charPop(char)>20 Then range=5 Else range=1
	  If charPop(char)<charNewPop(char) Then charPop(char)=charPop(char)+range : PlaySound sMenuBrowse : keytim=10
	  If charPop(char)>charNewPop(char) Then charPop(char)=charPop(char)-range : PlaySound sMenuBrowse : keytim=10
	  If charPop(char)=charNewPop(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=3 And keytim=0
	  If charNewStr(char)=1 And charStr(char)>20 Then range=5 Else range=1
	  If charStr(char)<charNewStr(char) Then charStr(char)=charStr(char)+range : PlaySound sMenuBrowse : keytim=10
	  If charStr(char)>charNewStr(char) Then charStr(char)=charStr(char)-range : PlaySound sMenuBrowse : keytim=10
	  If charStr(char)=charNewStr(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=4 And keytim=0
	  If charNewSkl(char)=1 And charSkl(char)>20 Then range=5 Else range=1
	  If charSkl(char)<charNewSkl(char) Then charSkl(char)=charSkl(char)+range : PlaySound sMenuBrowse : keytim=10
	  If charSkl(char)>charNewSkl(char) Then charSkl(char)=charSkl(char)-range : PlaySound sMenuBrowse : keytim=10
	  If charSkl(char)=charNewSkl(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=5 And keytim=0
	  If charNewAgl(char)=1 And charAgl(char)>20 Then range=5 Else range=1
	  If charAgl(char)<charNewAgl(char) Then charAgl(char)=charAgl(char)+range : PlaySound sMenuBrowse : keytim=10
	  If charAgl(char)>charNewAgl(char) Then charAgl(char)=charAgl(char)-range : PlaySound sMenuBrowse : keytim=10
	  If charAgl(char)=charNewAgl(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=6 And keytim=0
	  If charNewStam(char)=1 And charStam(char)>20 Then range=5 Else range=1
	  If charStam(char)<charNewStam(char) Then charStam(char)=charStam(char)+range : PlaySound sMenuBrowse : keytim=10
	  If charStam(char)>charNewStam(char) Then charStam(char)=charStam(char)-range : PlaySound sMenuBrowse : keytim=10
	  If charStam(char)=charNewStam(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=7 And keytim=0
	  If charNewCharm(char)=1 And charCharm(char)>20 Then range=5 Else range=1
	  If charCharm(char)<charNewCharm(char) Then charCharm(char)=charCharm(char)+range : PlaySound sMenuBrowse : keytim=10
	  If charCharm(char)>charNewCharm(char) Then charCharm(char)=charCharm(char)-range : PlaySound sMenuBrowse : keytim=10
	  If charCharm(char)=charNewCharm(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=8 And keytim=0
	  If charNewTough(char)=1 And charTough(char)>20 Then range=5 Else range=1
	  If charTough(char)<charNewTough(char) Then charTough(char)=charTough(char)+range : PlaySound sMenuBrowse : keytim=10
	  If charTough(char)>charNewTough(char) Then charTough(char)=charTough(char)-range : PlaySound sMenuBrowse : keytim=10
	  If charTough(char)=charNewTough(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=9 And keytim=0
	  If charNewHap(char)=1 And charHap(char)>20 Then range=5 Else range=1
	  If charHap(char)<charNewHap(char) Then charHap(char)=charHap(char)+range : PlaySound sMenuBrowse : keytim=10
	  If charHap(char)>charNewHap(char) Then charHap(char)=charHap(char)-range : PlaySound sMenuBrowse : keytim=10
	  If charHap(char)=charNewHap(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=10 And keytim=0
	  If charNewRep(char)=1 And charRep(char)>20 Then range=5 Else range=1
	  If charRep(char)<charNewRep(char) Then charRep(char)=charRep(char)+range : PlaySound sMenuBrowse : keytim=10
	  If charRep(char)>charNewRep(char) Then charRep(char)=charRep(char)-range : PlaySound sMenuBrowse : keytim=10
	  If charRep(char)=charNewRep(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
End Function

;CHECK ALTERED LIMITS
Function CheckNewLimits(char)
 ;check limits
 If charNewHealth(char)>200 Then charNewHealth(char)=200
 If charNewHealth(char)<0 Then charNewHealth(char)=0
 If charNewPop(char)>99 Then charNewPop(char)=99
 If charNewPop(char)<1 Then charNewPop(char)=1
 If charNewStr(char)>99 Then charNewStr(char)=99
 If charNewStr(char)<1 Then charNewStr(char)=1
 If charNewSkl(char)>99 Then charNewSkl(char)=99
 If charNewSkl(char)<1 Then charNewSkl(char)=1
 If charNewAgl(char)>99 Then charNewAgl(char)=99
 If charNewAgl(char)<1 Then charNewAgl(char)=1
 If charNewStam(char)>99 Then charNewStam(char)=99
 If charNewStam(char)<1 Then charNewStam(char)=1
 If charNewCharm(char)>99 Then charNewCharm(char)=99
 If charNewCharm(char)<1 Then charNewCharm(char)=1
 If charNewTough(char)>99 Then charNewTough(char)=99
 If charNewTough(char)<1 Then charNewTough(char)=1
 If charNewHap(char)>99 Then charNewHap(char)=99
 If charNewHap(char)<1 Then charNewHap(char)=1
 If charNewRep(char)>99 Then charNewRep(char)=99
 If charNewRep(char)<1 Then charNewRep(char)=1
 ;glass ceiling (maximum increase of 1 beyond fed potential)
 If gamSchedule(GetDate())=<2 And screen=18
  ;If charNewPop(char)>charOldPop(char)+1 And (charNewPop(char)>FedPotential(fed) Or charNewPop(char)>90) 
   ;charNewPop(char)=charOldPop(char)+1
  ;EndIf
  If charNewPop(char)>charOldPop(char)+1 And charNewPop(char)>65 And (charPop(char)=>fedPop(fed) Or charPop(char)=>90)
   charNewPop(char)=charOldPop(char)+1
  EndIf
  If charNewPop(char)<charOldPop(char) And charNewPop(char)<40 Then charNewPop(char)=charOldPop(char)
 EndIf
End Function

;ALTER FED STATS PROCESS
Function AlterFedStats(f)
 ;bank balance
 If foc=1 And keytim=0
  ranger=5 : differ=fedNewBank(f)-fedOldBank(f)
  If differ>100 Or differ<-100 Then ranger=10
  If differ>1000 Or differ<-1000 Then ranger=100
  If differ>10000 Or differ<-10000 Then ranger=1000
  If differ>100000 Or differ<-100000 Then ranger=10000
  If fedBank(f)<fedNewBank(f) Then fedBank(f)=fedBank(f)+ranger : PlaySound sMenuBrowse : keytim=5
  If fedBank(f)>fedNewBank(f) Then fedBank(f)=fedBank(f)-ranger : PlaySound sMenuBrowse : keytim=5
  If fedBank(f)>fedNewBank(f)-(ranger*2) And fedBank(f)<fedNewBank(f)+(ranger*2)
   foc=2 : keytim=20 : PlaySound sCash : fedBank(f)=fedNewBank(f)
  EndIf
 EndIf
 ;pop/rep
 If foc=2 And keytim=0
  If fedPop(f)<fedNewPop(f) Then fedPop(f)=fedPop(f)+1 : PlaySound sMenuBrowse : keytim=15
  If fedPop(f)>fedNewPop(f) Then fedPop(f)=fedPop(f)-1 : PlaySound sMenuBrowse : keytim=15
  If fedPop(f)=fedNewPop(f) And keytim=0 Then foc=3 : keytim=25 : PlaySound sMenuSelect
 EndIf
 If foc=3 And keytim=0
  If fedRep(f)<fedNewRep(f) Then fedRep(f)=fedRep(f)+1 : PlaySound sMenuBrowse : keytim=15
  If fedRep(f)>fedNewRep(f) Then fedRep(f)=fedRep(f)-1 : PlaySound sMenuBrowse : keytim=15
  If fedRep(f)=fedNewRep(f) And keytim=0 Then foc=11 : keytim=25 : PlaySound sMenuSelect
 EndIf
End Function

;CHECK ALTERED FED LIMITS
Function CheckFedLimits(f)
 ;standard limits
 If fedPop(f)<1 Then fedPop(f)=1 
 If fedPop(f)>99 Then fedPop(f)=99
 If fedRep(f)<1 Then fedRep(f)=1
 If fedRep(f)>99 Then fedRep(f)=99
 ;new limits
 If fedNewPop(f)>99 Then fedNewPop(f)=99
 If fedNewPop(f)<1 Then fedNewPop(f)=1
 If fedNewRep(f)>99 Then fedNewRep(f)=99
 If fedNewRep(f)<1 Then fedNewRep(f)=1
 ;glass ceiling
 If fedNewPop(f)>FedPotential(f) 
  If fedOldPop(f)=>fedPotential(f) Then fedNewPop(f)=fedOldPop(f)
  If fedOldPop(f)<fedPotential(f) Then fedNewPop(f)=FedPotential(f)
 EndIf
End Function

;*******************************************************************************************

;////////////////////// 25. WORLD NEWS /////////////////////////////
Function WorldNews()
;reset events
no_events=0
eProduce=gamProducer
For count=1 To 100
 eEvent(count)=0 : eFoc(count)=11
 eVariable(count)=0 : eChar(count)=0
Next
fedNewBank(fed)=fedBank(fed)
fedNewPop(fed)=fedPop(fed)
fedNewRep(fed)=fedRep(fed)
;anticipate new arrivals
newArrival=0
If fed=gamFed
 For count=1 To fedSize(fed)
  char=fedRoster(fed,count)
  If charVacant(char)=0 And charArrived(char)=0 Then newArrival=char
 Next
EndIf
;SCAN WRESTLERS FOR NEWS
For count=1 To fedSize(fed)
 ;initialize stats
 char=fedRoster(fed,count)
 charEvent(char)=0
 charNewHealth(char)=charHealth(char)
 charNewPop(char)=charPop(char)
 charNewStr(char)=charStr(char)
 charNewSkl(char)=charSkl(char)
 charNewAgl(char)=charAgl(char)
 charNewStam(char)=charStam(char)
 charNewCharm(char)=charCharm(char)
 charNewTough(char)=charTough(char)
 charNewHap(char)=charHap(char)
 charNewRep(char)=charRep(char)
 ;TRADING ISSUES
 randy=Rnd(0,18-(GetRating(char)*2))
 If charContract(char)=0 And fed=<6 And char<>gamChar 
  If randy=0 Then AddEvent(char,1) ;moved on
  If randy=1 And fed<>gamFed Then AddEvent(char,2) ;renewed
 EndIf
 randy=Rnd(0,300)
 If randy=0 And fedSize(fed)>30 And TitleHolder(char)=0 And char<>fedBooker(fed) And fed<>gamFed And char<>gamChar And fed=<6  
  AddEvent(char,3) ;released
 EndIf
 ;INTERNAL events (10-30-79)
 If fed=gamFed And charFed(char)=gamFed
  ;urgent
  If charContract(char)=1 And char<>gamChar Then AddEvent(char,10) ;contract about to expire
  If charContract(char)=0 And char<>gamChar Then AddEvent(char,11) ;contract expired
  If charInjured(char)=0 And charOldInjured(char)>0 Then AddEvent(char,12) ;back from injury 
  If charVacant(char)=0 And charOldVacant(char)>0 And charArrived(char)=1 Then AddEvent(char,13) ;back from absence 
  If charVacant(char)=0 And charArrived(char)=0 Then AddEvent(char,14) ;arrived to work!
  If gamMonth=1 And gamWeek=1 And charAge(char)=optOldAge Then AddEvent(char,15) ;reached physical peak
  If charTraining(char)>0 And charAge(char)=>optOldAge And charTraining(char)<>5 Then AddEvent(char,16) ;too old to train
  If fedChampWorld(fed)=char And charInjured(char)>4 Then AddEvent(char,17) ;wasting world title
  If fedChampInter(fed)=char And charInjured(char)>4 Then AddEvent(char,18) ;wasting inter title
  If (fedChampTag1(fed)=char Or fedChampTag2(fed)=char) And charInjured(char)>4 Then AddEvent(char,19) ;wasting tag title
  If newArrival>0 And charRealEnemy(char)=newArrival Then AddEvent(char,20) ;unhappy to see new arrival
  If newArrival>0 And charRealFriend(char)=newArrival Then AddEvent(char,21) ;happy to see new arrival
  ;random
  randy=Rnd(0,charRep(char))
  If randy=0 And charTraining(char)>0 And charPop(char)>50 Then AddEvent(char,72) ;storm out of training
  randy=Rnd(0,(charTough(char)/2)+1)
  If randy=0 And charInjured(char)=0 And charTraining(char)>0 And charTraining(char)<>5 
   AddEvent(char,30) ;training injury
  EndIf
  randy=Rnd(0,charTough(char)*2)
  If randy=0 And charHealth(char)>0 And CharPresent(char)=1 Then AddEvent(char,31) ;illness
  randy=Rnd(0,50)
  If randy=0 And charInjured(char)>1 Then AddEvent(char,32) ;injury gets worse
  randy=Rnd(0,25)
  If randy=0 And charInjured(char)>2 Then AddEvent(char,33) ;injury gets better
  randy=Rnd(0,100)
  If charVariable(char)=2 Then randy=Rnd(0,2)
  If randy=0 And (charAge(char)<21 Or charVariable(char)=2) And charHeight(char)<35 
   AddEvent(char,34) ;grow taller
  EndIf
  If GetGender(char)=0
   randy=Rnd(0,100)
   If charTraining(char)=3 Or charTraining(char)=4 Then randy=Rnd(0,50) 
   If randy=0 And GetGender(char)<>1 And charModel(char,1)>1 Then AddEvent(char,35) ;lose weight
   randy=Rnd(0,100)
   If charTraining(char)=1 Or charTraining(char)=6 Then randy=Rnd(0,50) 
   If charVariable(char)=2 Then randy=Rnd(0,2)
   If randy=0 And GetGender(char)<>1 And charModel(char,1)<>6 Then AddEvent(char,36) ;gain weight
  EndIf
  randy=Rnd(0,75)
  If randy=0 And charHealth(char)<150 And CharPresent(char)=1 Then AddEvent(char,37) ;feeling good!
  randy=Rnd(0,300)
  If randy=0 And charWorked(char)>0 Then AddEvent(char,38) ;criticised in press
  If randy=1 And charWorked(char)>0 Then AddEvent(char,39) ;praised in press
  female=0
  For checker=1 To fedSize(fed)
   If GetGender(fedRoster(fed,checker))=1 Then female=1
  Next
  randy=Rnd(0,(10+charRep(char))*5)
  If randy=0 And female=1 And GetGender(char)<>1 And CharPresent(char)=1 Then AddEvent(char,40) ;abuse accusations!
  If CharPresent(char)=0 Then randy=Rnd(0,5) Else randy=Rnd(0,10)
  If randy=0 And (CharPresent(char)=0 Or charWorked(char)=0) And charPop(char)>50
   AddEvent(char,41) ;popularity wanes with absence 
  EndIf
  randy=Rnd(0,35)
  If randy=0 And charFriend(char)>0 
   If charPop(charFriend(char))<charPop(char) Then AddEvent(char,42) ;friend damages Pop
   If charPop(charFriend(char))>charPop(char) Then AddEvent(char,43) ;friend boosts Pop
  EndIf
  randy=Rnd(0,charRep(char)+charHap(char))
  If randy=0 And CharPresent(char)=1 Then AddEvent(char,44) ;failed to turn up
  randy=Rnd(0,charRep(char)+charHap(char))
  If randy=0 And CharPresent(char)=1 Then AddEvent(char,45) ;turned up drunk!
  dater=GetDate()-1
  If dater<1 Then dater=48
  randy=Rnd(0,7-GetRating(char))
  If randy=0 And charWorked(char)=0 And CharPresent(char)=1 And char<>newArrival And gamSchedule(dater)>0
   AddEvent(char,46) ;unhappy about being left out
  EndIf
  randy=Rnd(0,150-charRep(char))
  If randy=0 Then AddEvent(char,47) ;make internal friend
  randy=Rnd(0,charRep(char)+30) 
  If randy=0 Then AddEvent(char,48) ;make internal enemy
  randy=Rnd(0,200)
  If randy=0 Then AddEvent(char,49) ;make external friend
  If randy=1 Then AddEvent(char,50) ;make external enemy
  v=charRealEnemy(char)
  randy=Rnd(0,charRep(char))
  If randy=0 And v>0 And charFed(v)=fed And CharPresent(char)=1 And CharPresent(v)=1
   AddEvent(char,51) ;backstage brawl
  EndIf
  ;++ stat fluctuations ++
  If charInjured(char)=0 And charAge(char)<optOldAge
   randy=Rnd(0,(110-charRep(char))*20)
   If randy=0 And charStr(char)<80 Then AddEvent(char,52) ;improved strength
   If randy=1 And charSkl(char)<80 Then AddEvent(char,53) ;improved skill
   If randy=2 And charAgl(char)<80 Then AddEvent(char,54) ;improved agility
   If randy=3 And charStam(char)<80 Then AddEvent(char,55) ;improved stamina
   If randy=4 And charCharm(char)<80 Then AddEvent(char,56) ;improved charisma
   If randy=5 And charTough(char)<80 Then AddEvent(char,57) ;improved toughness
  EndIf
  randy=Rnd(0,(120-charHap(char))*3)
  If randy=0 And charRep(char)<80 Then AddEvent(char,58) ;improved attitude
  ;-- stat fluctuations --
  randy=Rnd(0,(charRep(char)+5)*20)
  If randy=0 And charStr(char)>30 Then AddEvent(char,59) ;reduced strength
  If randy=1 And charSkl(char)>30 Then AddEvent(char,60) ;reduced skill
  If randy=2 And charAgl(char)>30 Then AddEvent(char,61) ;reduced agility
  If randy=3 And charStam(char)>30 Then AddEvent(char,62) ;reduced stamina
  If randy=4 And charCharm(char)>30 Then AddEvent(char,63) ;reduced charisma
  If randy=5 And charTough(char)>30 Then AddEvent(char,64) ;reduced toughness
  randy=Rnd(0,250)
  If randy=0 And charRep(char)>30 Then AddEvent(char,65) ;lost passion
  randy=Rnd(0,10)
  If randy=0 And charVariable(char)=2 Then AddEvent(char,66) ;exposed as steroid abuser
  randy=Rnd(0,15)
  If randy=0 And charVariable(char)=1 Then AddEvent(char,67) ;withdrawal symptoms
  If randy=1 And charVariable(char)=1 Then AddEvent(char,68) ;rehab!
  randy=Rnd(0,charPop(char))
  If randy=0 And CharPresent(char)=1 And TitleHolder(char)>0 Then AddEvent(char,69) ;anxiety attack!
  randy=Rnd(0,100)
  If randy=0 And charHeel(char)=0 And charPop(char)=>60 Then AddEvent(char,70) ;refuse to accept face
  If randy=1 And charHeel(char)=1 And charPop(char)=>60 Then AddEvent(char,71) ;refuse to accept heel
  randy=Rnd(0,10)
  If randy=0 And charEnemy(char)>0 And (CharPresent(char)=0 Or charWorked(char)=0)
   AddEvent(char,73) ;feud expires
  EndIf
 EndIf
 ;UNIVERSAL events (80 - 99)
 If fed<>gamFed
  If fedChampWorld(fed)=char And charInjured(char)>4 Then AddEvent(char,80) ;stripped of world title
  If fedChampInter(fed)=char And charInjured(char)>4 Then AddEvent(char,81) ;stripped of inter title
  If (fedChampTag1(fed)=char Or fedChampTag2(fed)=char) And charInjured(char)>4 Then AddEvent(char,82) ;stripped of tag title 
 EndIf
 If char<>gamChar And charEvent(char)=0
  randy=Rnd(0,charTough(char)*10)
  If randy=0 And charInjured(char)=0 Then AddEvent(char,83) ;serious injury
  randy=Rnd(0,15000)
  If randy=0 And charInjured(char)=0 Then AddEvent(char,84) ;crippling injury
  If randy=1 And charInjured(char)=0 And fedSize(fed)>3 And fedSize(9)<55 Then AddEvent(char,85) ;fatal injury
  randy=Rnd(0,75*(100-charAge(char)))
  If charVariable(char)=2 Then randy=Rnd(0,15)
  If randy=0 And (charAge(char)>30 Or charVariable(char)=2) And fedSize(fed)>3 And fedSize(9)<55
   AddEvent(char,86) ;natural death (heart attack)
  EndIf
  randy=Rnd(0,8000)
  If randy=0 And fedSize(fed)>3 And fedSize(9)<55 Then AddEvent(char,87) ;suicide 
  randy=Rnd(0,charTough(char)*20)
  If randy=0 And fedSize(fed)>3 And fedSize(9)<55 And charInjured(char)=>4 
   AddEvent(char,88) ;die from injury
  EndIf
  randy=Rnd(0,8000)
  If randy=0 And fedSize(fed)>3 And fedSize(9)<55 And charRealEnemy(char)>0
   AddEvent(char,89) ;murdered by enemy!
  EndIf
  randy=Rnd(0,charRep(char)*200)
  If randy=0 Then AddEvent(char,90) ;arrested for drug use 
  If randy=1 Then AddEvent(char,91) ;arrested for GBH 
 EndIf
 ;final check
 CheckNewLimits(char)
Next
;SCAN FEDERATIONS FOR NEWS
;univeral (100-129)
randy=Rnd(0,300)
If (randy=0 Or fedBooker(fed)=0) And fed<>gamFed Then AddEvent(0,100) ;get new booker
If fed<>gamFed And fed=<6
 randy=Rnd(0,fedSize(fed))
 If randy=<3 And fedSize(fed)<50 And fedBank(fed)>0 Then AddEvent(0,101) ;purchase wrestler 
 randy=Rnd(0,2000)
 If randy=0 Then AddEvent(0,102) ;new name by choice
 If randy=1 Then AddEvent(0,103) ;new name by force
 randy=Rnd(0,GetRating(fedChampWorld(fed))*3)
 If (randy=0 Or fedChampWorld(fed)=0) And fedChampWorld(fed)<>gamChar Then AddEvent(0,104) ;get new world champ
 randy=Rnd(0,GetRating(fedChampInter(fed))*3)
 If (randy=0 Or fedChampInter(fed)=0) And fedChampInter(fed)<>gamChar Then AddEvent(0,105) ;get inter champ
 randy=Rnd(0,(GetRating(fedChampTag1(fed))+GetRating(fedChampTag2(fed)))*2)
 If (randy=0 Or fedChampTag1(fed)=0 Or fedChampTag2(fed)=0) And fedChampTag1(fed)<>gamChar And fedChampTag2(fed)<>gamChar 
  AddEvent(0,106) ;get new tag champs
 EndIf 
 randy=Rnd(0,400)
 If randy=0 Then AddEvent(0,107) ;fed deteriorates
 If randy=1 Then AddEvent(0,108) ;fed improves
 If randy=2 Then AddEvent(0,109) ;fed's rep improves  
 randy=Rnd(0,250-fedPop(fed))
 If randy=0 Then AddEvent(0,110) ;fed gets a game!
 If showRank(fed)=1 And showOldRank(fed)>1 Then AddEvent(0,111) ;fed becomes #1
 If showRank(fed)>1 And showOldRank(fed)=1 Then AddEvent(0,112) ;fed loses #1
EndIf
;INTERNAL (130+)
dater=GetDate()+1
If dater>48 Then dater=1
If fed=gamFed
 ;urgent (130-149)
 If fedChampWorld(fed)=0 Then AddEvent(0,130) ;need new world champ
 If fedChampInter(fed)=0 Then AddEvent(0,131) ;need new inter champ
 If fedChampTag1(fed)=0 Or fedChampTag2(fed)=0 Then AddEvent(0,132) ;need new tag champs
 earner=(fedPop(fed)*fedPop(fed))*16
 If fedBank(fed)>0 And GetWages(fed)>earner Then AddEvent(0,133) ;roster too expensive
 If fedBank(fed)>0 And GetWages(fed)<earner And GetWages(fed)+GetMaintenance(fed)>earner 
  AddEvent(0,134) ;production is too expensive 
 EndIf
 If fedBank(fed)=<0 Then AddEvent(0,135) ;financial crisis
 If gamProducer>1 And fedBank(fed)=>prodCost(gamProducer) 
  randy=Rnd(0,3)
  If randy>0 Then AddEvent(0,136) ;successful production
  If randy=0 Then AddEvent(0,138) ;delayed production
 EndIf
 If gamProducer>1 And fedBank(fed)<prodCost(gamProducer) Then AddEvent(0,137) ;failed production
 If CountAvailable(fed)=<10 And fedSize(fed)>10 Then AddEvent(0,139) ;free up talent
 If fedSize(fed)=<10 Then AddEvent(0,140) ;roster is too small
 If GetRatio(fed,0)<GetRatio(fed,1)-5 Then AddEvent(0,141) ;too few faces
 If GetRatio(fed,1)<GetRatio(fed,0)-5 Then AddEvent(0,142) ;too few heels
 If FedPotential(fed)<100 And fedPop(fed)=>FedPotential(fed) Then AddEvent(0,143) ;at potential limit
 ;random (150-179)
 ;randy=Rnd(0,(5+fedRep(fed))*2)
 ;If randy=0 Then AddEvent(gamChar,150) ;copycat scandal
 randy=Rnd(0,115-fedPop(fed))
 If randy=0 And gamSchedule(dater)=1 Then AddEvent(0,151) ;extra PPVs!
 randy=Rnd(0,fedPop(fed))
 If randy=0 And gamSchedule(GetDate())>0 Then AddEvent(0,152) ;show cancelled by network
 If randy=1 And gamSchedule(GetDate())>0 Then AddEvent(0,153) ;show cancelled by arena
 If randy=2 And GetDate()<45 Then AddEvent(0,154) ;warned about cancellation 
 randy=Rnd(0,150)
 If randy=0 And gamProduce(2)=1 Then AddEvent(0,155) ;health insurance expires
 If randy=1 And gamProduce(3)=1 Then AddEvent(0,156) ;contract clauses expires
 If randy=2 And gamProduce(4)=1 Then AddEvent(0,157) ;training policy expires
 If randy=3 And gamProduce(5)=1 Then AddEvent(0,158) ;mpire membership expires
 If randy=4 And gamProduce(6)=1 Then AddEvent(0,159) ;promos expires
 If randy=5 And gamProduce(7)=1 Then AddEvent(0,160) ;ring crew expires
 If randy=6 And gamProduce(8)=1 Then AddEvent(0,161) ;music expires
 If randy=7 And gamProduce(9)=1 Then AddEvent(0,162) ;light expires
 If randy=8 And gamProduce(10)=1 Then AddEvent(0,163) ;video expires
 If randy=9 And gamProduce(11)=1 Then AddEvent(0,164) ;pyro expires
 If randy=10 And gamProduce(12)=1 Then AddEvent(0,165) ;cage expires
 If randy=11 And gamProduce(13)=1 Then AddEvent(0,166) ;items expires
 If randy=12 And gamProduce(14)=1 Then AddEvent(0,167) ;weapons expires
 If randy=13 And gamProduce(15)=1 Then AddEvent(0,168) ;costumes expires
 randy=Rnd(0,400)
 If randy=0 Then AddEvent(0,169) ;fed criticized
 If randy=1 Then AddEvent(0,170) ;fed praised
 If randy=2 Then AddEvent(0,171) ;all feds criticized
 If randy=3 Then AddEvent(0,172) ;all feds praised
 If randy=4 Or randy=5 Then AddEvent(0,173) ;storylines leaked
 ;closing (180+)
 If gamSchedule(dater)=2 Or gamSchedule(dater)=>5 Then AddEvent(0,180) ;big show next week
 If gamSchedule(GetDate())=2 Then AddEvent(0,181) ;ppv tonight
 ;If gamSchedule(GetDate())=3 Then AddEvent(0,182) ;tribute event tonight!
 If gamSchedule(GetDate())=4 Then AddEvent(0,183) ;charity event tonight!
 If gamSchedule(GetDate())=>5 Then AddEvent(fedChampWorld(fed),184) ;inter event tonight!
 If showRank(fed)=1 And showOldRank(fed)>1 Then AddEvent(0,185) ;fed becomes #1
 If showRank(fed)>1 And showOldRank(fed)=1 Then AddEvent(0,186) ;fed loses #1
 If gamMission=1 Then AddEvent(0,187) ;mission 1 reminder 
 If gamMission=2 Then AddEvent(0,188) ;mission 2 reminder
 If gamMission=3 Then AddEvent(0,189) ;mission 3 reminder
 If gamMission=4 Then AddEvent(0,190) ;mission 4 reminder
 If gamMission=5 Then AddEvent(0,191) ;mission 5 reminder 
 If gamMission=6 Then AddEvent(0,192) ;mission 6 reminder
 If gamMission=7 Then AddEvent(0,193) ;mission 7 reminder
 If gamMission=8 Then AddEvent(0,194) ;mission 8 reminder
 If gamMission=9 Then AddEvent(0,195) ;mission 9 reminder
EndIf
;check fed limits
CheckFedLimits(fed)
;fps
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
keytim=0 : go=0 : gotim=0 : foc=eFoc(1) : cyc=1 : charged=0
If no_events=0 Then AddEvent(0,-1) : foc=11
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If eChar(cyc)>0 Then AlterStats(eChar(cyc)) Else AlterFedStats(fed)
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) Or KeyDown(keyEscape)
	  If keytim=0
	   If foc=11 Then cyc=cyc+1 : foc=eFoc(cyc) : keytim=10 : PlaySound sMenuBrowse : gotim=0
	   If cyc>no_events Then cyc=no_events : foc=11 : go=1
	  Else
	   If foc<11 Then keytim=keytim-8
	  EndIf
	 EndIf 
	EndIf
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gFed(fed),400,75
;wrestler profile & office
x=190 : y=27
If eChar(cyc)>0 Then DrawProfile(eChar(cyc),x,y)
If eChar(cyc)=0 Then DrawFedProfile(fed,200,30)
DrawOffice(eChar(cyc),300)
If eEvent(cyc)=110 Then DrawImage charPhoto(13),350,315
;If eEvent(cyc)=135 Or eEvent(cyc)=136 Then DrawImage gProduce(gamProducer),315,340
;EVENTS
If gotim=>10 And (foc=11 Or eChar(cyc)=0)
 g=GetGender(eChar(cyc))
 SetFont font2b
 Color 255,255,255
 If eEvent(cyc)=-1
  Text 400,485,fedName$(fed)+" have nothing to report...",1,1
 EndIf
 ;trading
 If eEvent(cyc)=1
  Text 400,470,charName$(eChar(cyc))+" has left "+fedName$(fed),1,1
  Text 400,505,"to pursue a career at "+fedName$(charFed(eChar(cyc)))+"...",1,1
 EndIf
 If eEvent(cyc)=2
  Text 400,470,charName$(eChar(cyc))+" has renewed "+Lower$(His$(g))+" contract",1,1
  Text 400,505,"with "+fedName$(fed)+"...",1,1
 EndIf
 If eEvent(cyc)=3
  Text 400,470,charName$(eChar(cyc))+" has been released from",1,1
  Text 400,505,fedName$(fed)+"...",1,1
 EndIf
 ;urgent events
 If eEvent(cyc)=10
  Text 400,470,charName$(eChar(cyc))+"'s contract expires next week!",1,1
  Text 400,505,"Consider "+Lower$(His$(g))+" future with the company...",1,1
 EndIf
 If eEvent(cyc)=11
  Text 400,470,charName$(eChar(cyc))+" is working without a contract!",1,1
  Text 400,505,He$(g)+" could disappear from our roster at any time...",1,1
 EndIf
 If eEvent(cyc)=12
  Text 400,470,charName$(eChar(cyc))+" has returned from injury!",1,1
  Text 400,505,"Go easy until "+Lower$(He$(g))+" shakes off the ring rust though...",1,1
 EndIf
 If eEvent(cyc)=13
  Text 400,485,charName$(eChar(cyc))+" has returned to the active roster...",1,1
 EndIf
 If eEvent(cyc)=14
  Text 400,485,charName$(eChar(cyc))+" has arrived to work for us!",1,1
 EndIf
 If eEvent(cyc)=15
  Text 400,470,"At the age of "+charAge(eChar(cyc))+", "+charName$(eChar(cyc))+" has",1,1
  Text 400,505,"reached "+Lower$(His$(g))+" physical peak...",1,1
 EndIf
 If eEvent(cyc)=16
  Text 400,470,"At the age of "+charAge(eChar(cyc))+", "+charName$(eChar(cyc))+"'s",1,1
  Text 400,505,"training regime is futile!",1,1
 EndIf 
 If eEvent(cyc)=17
  Text 400,470,charName$(eChar(cyc))+" is too injured to carry the",1,1
  Text 400,505,"World championship! We should strip "+Him$(g)+" of the title...",1,1
 EndIf
 If eEvent(cyc)=18
  Text 400,470,charName$(eChar(cyc))+" is too injured to carry the",1,1
  Text 400,505,"Inter championship! We should strip "+Him$(g)+" of the title...",1,1
 EndIf
 If eEvent(cyc)=19
  Text 400,470,charName$(eChar(cyc))+"'s team are not fit to carry the",1,1
  Text 400,505,"Tag championships! We should strip them of the titles...",1,1
 EndIf
 If eEvent(cyc)=20
  Text 400,470,charName$(eChar(cyc))+" is upset that "+charName$(newArrival),1,1
  Text 400,505,"has joined the "+fedName$(fed)+" roster...",1,1
 EndIf
 If eEvent(cyc)=21
  Text 400,470,charName$(eChar(cyc))+" is glad that "+charName$(newArrival),1,1
  Text 400,505,"has joined the "+fedName$(fed)+" roster!",1,1
 EndIf
 ;random events
 If eEvent(cyc)=30
  Text 400,470,charName$(eChar(cyc))+" suffered an injury whilst training.",1,1
  Text 400,505,He$(g)+"'ll be out of action for the next "+charInjured(eChar(cyc))+" weeks...",1,1
 EndIf 
 If eEvent(cyc)=31
  Text 400,470,charName$(eChar(cyc))+" is suffering from an illness.",1,1
  Text 400,505,He$(g)+"'s in poor health and needs to take it easy...",1,1
 EndIf  
 If eEvent(cyc)=32
  Text 400,470,charName$(eChar(cyc))+"'s injury has taken a turn for the worse.",1,1
  Text 400,505,He$(g)+" won't be back for another "+charInjured(eChar(cyc))+" weeks...",1,1
 EndIf
 If eEvent(cyc)=33
  Text 400,470,charName$(eChar(cyc))+"'s injury isn't as bad as first feared!",1,1
  Text 400,505,He$(g)+" should be back in just "+charInjured(eChar(cyc))+" weeks...",1,1
 EndIf 
 If eEvent(cyc)=34
  Text 400,470,charName$(eChar(cyc))+" has grown an inch!",1,1
  Text 400,505,He$(g)+" now stands at "+GetHeight$(charHeight(eChar(cyc)))+"...",1,1
 EndIf 
 If eEvent(cyc)=35
  Text 400,470,charName$(eChar(cyc))+" seems to have lost weight!",1,1
  Text 400,505,He$(g)+"'s lost a little strength, but "+Lower$(He$(g))+"'s generally fitter...",1,1
 EndIf 
 If eEvent(cyc)=36
  Text 400,470,charName$(eChar(cyc))+" seems to have gained weight!",1,1
  Text 400,505,He$(g)+" might be stronger, but "+Lower$(His$(g))+" fitness is suffering...",1,1
 EndIf 
 If eEvent(cyc)=37
  Text 400,470,"For some reason, "+charName$(eChar(cyc))+" feels great today!",1,1
  Text 400,505,He$(g)+"'s in perfect health and full of energy...",1,1
 EndIf 
 If eEvent(cyc)=38
  Text 400,455,charName$(eChar(cyc))+" has been criticized in the press!",1,1
  Text 400,490,"The negative publicity has tarnished "+Lower$(His$(g))+" popularity,",1,1
  Text 400,525,"and "+Lower$(He$(g))+"'s a little upset about the whole thing...",1,1
 EndIf 
 If eEvent(cyc)=39
  Text 400,455,charName$(eChar(cyc))+" has been praised by the press!",1,1
  Text 400,490,"The positive publicity has boosted "+Lower$(His$(g))+" popularity,",1,1
  Text 400,525,"and "+Lower$(He$(g))+"'s feeling good about "+Lower$(His$(g))+" career...",1,1
 EndIf
 If eEvent(cyc)=40
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" has been accused of sexual abuse!",1,1
  Text 400,490,"The allegations have destroyed "+Lower$(His$(g))+" reputation, and "+Lower$(He$(g)),1,1
  Text 400,525,"will be unavailable pending a police investigation...",1,1
 EndIf 
 If eEvent(cyc)=41
  Text 400,470,charName$(eChar(cyc))+"'s recent lack of exposure",1,1
  Text 400,505,"has caused "+Lower$(His$(g))+" popularity to wane...",1,1
 EndIf
 If eEvent(cyc)=42
  Text 400,470,charName$(eChar(cyc))+"'s affiliation with "+charName$(charFriend(eChar(cyc))),1,1
  Text 400,505,"seems to be tainting "+Lower$(His$(g))+" popularity...",1,1
 EndIf
 If eEvent(cyc)=43
  Text 400,470,charName$(eChar(cyc))+"'s affiliation with "+charName$(charFriend(eChar(cyc))),1,1
  Text 400,505,"seems to be raising "+Lower$(His$(g))+" profile!",1,1
 EndIf
 If eEvent(cyc)=44
  Text 400,470,charName$(eChar(cyc))+" has failed to turn up at the arena!",1,1
  Text 400,505,"The show will have to go ahead without "+Him$(g)+"...",1,1
 EndIf
 If eEvent(cyc)=45
  Text 400,470,charName$(eChar(cyc))+" has turned up drunk! Whatever",1,1
  Text 400,505,"the problem is, "+Lower$(He$(g))+"'s in no state to perform...",1,1
 EndIf
 If eEvent(cyc)=46
  Text 400,470,charName$(eChar(cyc))+" is particularly unhappy about",1,1
  Text 400,505,"not being used on last week's show...",1,1
 EndIf
 If eEvent(cyc)=47
  Text 400,470,charName$(eChar(cyc))+" and "+charName$(charRealFriend(eChar(cyc))),1,1
  Text 400,505,"have become good friends backstage...",1,1
 EndIf
 If eEvent(cyc)=48
  Text 400,470,charName$(eChar(cyc))+" and "+charName$(charRealEnemy(eChar(cyc))),1,1
  Text 400,505,"have been arguing a lot backstage!",1,1
 EndIf
 If eEvent(cyc)=49
  v=charRealFriend(eChar(cyc))
  Text 400,470,charName$(eChar(cyc))+" has become good friends with",1,1
  Text 400,505,"'"+charName$(v)+"' of "+fedName$(charFed(v))+"...",1,1
 EndIf
 If eEvent(cyc)=50
  v=charRealEnemy(eChar(cyc))
  Text 400,470,charName$(eChar(cyc))+" has fallen out with",1,1
  Text 400,505,"'"+charName$(v)+"' of "+fedName$(charFed(v))+"...",1,1
 EndIf
 If eEvent(cyc)=51
  Text 400,455,charName$(eChar(cyc))+" and "+charName$(charRealEnemy(eChar(cyc))),1,1
  Text 400,490,"came to blows during a heated argument backstage!",1,1
  Text 400,525,"They're both nursing injuries from the fight...",1,1
 EndIf 
 If eEvent(cyc)=52
  Text 400,470,charName$(eChar(cyc))+" has been working hard",1,1
  Text 400,505,"to improve "+Lower$(His$(g))+" strength!",1,1
 EndIf
 If eEvent(cyc)=53
  Text 400,470,charName$(eChar(cyc))+" has put a lot of effort into",1,1
  Text 400,505,"improving "+Lower$(His$(g))+" wrestling skills!",1,1
 EndIf 
 If eEvent(cyc)=54
  Text 400,470,charName$(eChar(cyc))+" has taken great strides to",1,1
  Text 400,505,"make "+Him$(g)+"self a more agile performer!",1,1
 EndIf
 If eEvent(cyc)=55
  Text 400,470,charName$(eChar(cyc))+" has taken great strides",1,1
  Text 400,505,"to make "+Him$(g)+"self a fitter athlete!",1,1
 EndIf
 If eEvent(cyc)=56
  Text 400,470,charName$(eChar(cyc))+" has developed quite a personality!",1,1
  Text 400,505,He$(g)+"'s been entertaining everybody backstage...",1,1
 EndIf 
 If eEvent(cyc)=57
  Text 400,470,charName$(eChar(cyc))+" has put a lot of effort into",1,1
  Text 400,505,"making "+Him$(g)+"self a tougher fighter!",1,1
 EndIf
 If eEvent(cyc)=58
  Text 400,470,charName$(eChar(cyc))+" has vowed to put more effort",1,1
  Text 400,505,"into "+Lower$(His$(g))+" wrestling career!",1,1
 EndIf
 If eEvent(cyc)=59
  Text 400,470,charName$(eChar(cyc))+" seems to be neglecting "+Lower$(His$(g))+" body.",1,1
  Text 400,505,He$(g)+"'s not as strong as "+Lower$(He$(g))+" used to be...",1,1
 EndIf
 If eEvent(cyc)=60
  Text 400,470,charName$(eChar(cyc))+" seems to be neglecting "+Lower$(His$(g)),1,1
  Text 400,505,"wrestling skills. "+He$(g)+"'s losing "+Lower$(His$(g))+" touch...",1,1
 EndIf 
 If eEvent(cyc)=61
  Text 400,470,charName$(eChar(cyc))+" seems to be neglecting to exercise.",1,1
  Text 400,505,He$(g)+"'s not as agile as "+Lower$(He$(g))+" used to be...",1,1
 EndIf
 If eEvent(cyc)=62
  Text 400,470,charName$(eChar(cyc))+" seems to be neglecting "+Lower$(His$(g))+" body.",1,1
  Text 400,505,He$(g)+"'s not as fit as "+Lower$(He$(g))+" used to be...",1,1
 EndIf
 If eEvent(cyc)=63
  Text 400,470,charName$(eChar(cyc))+"'s act seems to be getting tired.",1,1
  Text 400,505,He$(g)+"'s not as charismatic as "+Lower$(He$(g))+" used to be...",1,1
 EndIf 
 If eEvent(cyc)=64
  Text 400,470,charName$(eChar(cyc))+"'s body seems to be wearing out.",1,1
  Text 400,505,He$(g)+" can't handle pain like "+Lower$(He$(g))+" used to...",1,1
 EndIf
 If eEvent(cyc)=65
  Text 400,470,charName$(eChar(cyc))+" seems to be losing "+Lower$(His$(g)),1,1
  Text 400,505,"passion for the wrestling industry...",1,1
 EndIf
 If eEvent(cyc)=66
  Text 400,455,charName$(eChar(cyc))+" has been exposed as a steroid",1,1
  Text 400,490,"user! The scandal has tarnished the reputations of all",1,1
  Text 400,525,"concerned, prompting an investigation by the network...",1,1
  ChannelPitch chSong,40000
 EndIf 
 If eEvent(cyc)=67
  Text 400,470,charName$(eChar(cyc))+" has developed an addiction to",1,1
  Text 400,505,"pain killers! "+He$(g)+" feels terrible without a fix...",1,1
 EndIf
 If eEvent(cyc)=68
  Text 400,455,charName$(eChar(cyc))+" has developed an addiction to",1,1
  Text 400,490,"pain killers! "+He$(g)+"'s been checked into a rehab clinic",1,1
  Text 400,525,"until the drugs get flushed from "+Lower$(His$(g))+" system...",1,1
 EndIf
 If eEvent(cyc)=69
  Text 400,470,charName$(eChar(cyc))+" had an anxiety attack today!",1,1
  Text 400,505,He$(g)+"'s struggling to cope with "+Lower$(His$(g))+" high profile role...",1,1
 EndIf
 If eEvent(cyc)=70
  Text 400,470,"The fans won't accept "+charName$(eChar(cyc))+" as a Face!",1,1
  Text 400,505,"They insist on treating "+Him$(g)+" as a Heel...",1,1
 EndIf
 If eEvent(cyc)=71
  Text 400,470,"The fans won't accept "+charName$(eChar(cyc))+" as a Heel!",1,1
  Text 400,505,"They insist on treating "+Him$(g)+" as a Face...",1,1
 EndIf
 If eEvent(cyc)=72
  Text 400,470,charName$(eChar(cyc))+" resents being in training!",1,1
  Text 400,505,He$(g)+"'s abandoned "+Lower$(His$(g))+" regime and refuses to return...",1,1
 EndIf
 If eEvent(cyc)=73
  Text 400,470,charName$(eChar(cyc))+"'s feud with "+charName$(eVariable(cyc)),1,1
  Text 400,505,"seems to have lost momentum...",1,1
 EndIf
 ;universal events
 If eEvent(cyc)=80
  Text 400,470,charName$(eChar(cyc))+" has been stripped of the",1,1
  Text 400,505,fedShort$(fed)+" World championship due to injury...",1,1
 EndIf
 If eEvent(cyc)=81
  Text 400,470,charName$(eChar(cyc))+" has been stripped of the",1,1
  Text 400,505,fedShort$(fed)+" Inter championship due to injury...",1,1
 EndIf
 If eEvent(cyc)=82
  Text 400,470,charName$(eChar(cyc))+"'s team have been stripped of the",1,1
  Text 400,505,fedShort$(fed)+" Tag championships due to injury...",1,1
 EndIf 
 If eEvent(cyc)=83 And fed<>gamFed
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" sustained a serious injury in a recent",1,1
  Text 400,490,"match. "+He$(g)+"'ll be out of the ring for the next "+charInjured(eChar(cyc))+" weeks.",1,1
  Text 400,525,"Even then, "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
 EndIf
 If eEvent(cyc)=83 And fed=gamFed
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" was involved in a serious accident",1,1
  Text 400,490,"recently. "+He$(g)+"'ll be hospitalized for the next "+charInjured(eChar(cyc))+" weeks.",1,1
  Text 400,525,"Even then, "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
 EndIf
 If eEvent(cyc)=84 And fed<>gamFed
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" sustained an extremely serious injury in a recent",1,1
  Text 400,490,"match. "+He$(g)+" was rushed to hospital, where doctors fear "+Lower$(He$(g))+" may be",1,1
  Text 400,525,"paralysed. "+His$(g)+" wrestling career is almost certainly over...",1,1
 EndIf
 If eEvent(cyc)=84 And fed=gamFed
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" was involved in a horrific accident earlier",1,1
  Text 400,490,"today. "+He$(g)+" was rushed to hospital, where doctors fear "+Lower$(He$(g))+" may be",1,1
  Text 400,525,"paralysed. "+His$(g)+" wrestling career is almost certainly over...",1,1
 EndIf
 If eEvent(cyc)=85 And fed<>gamFed
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" sustained an extremely serious injury in a recent",1,1
  Text 400,490,"match. Medics did their best, but were not able to resuscitate "+Lower$(Him$(g))+".",1,1
  Text 400,525,charName$(eChar(cyc))+" has died as a result of his injuries. "+He$(g)+" was "+charAge(eChar(cyc))+"...",1,1
 EndIf
 If eEvent(cyc)=85 And fed=gamFed
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" was involved in a horrific accident earlier",1,1
  Text 400,490,"today. Medics did their best, but were not able to resuscitate "+Lower$(Him$(g))+".",1,1
  Text 400,525,charName$(eChar(cyc))+" has died as a result of his injuries. "+He$(g)+" was "+charAge(eChar(cyc))+"...",1,1
 EndIf
 If eEvent(cyc)=86
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" was found dead in "+Lower$(His$(g))+" hotel room last night.",1,1
  Text 400,490,"At the age of "+charAge(eChar(cyc))+", "+Lower$(He$(g))+" reportedly died of a heart attack.",1,1
  Text 400,525,He$(g)+"'ll be missed by "+fedShort$(fed)+" and the whole wrestling world...",1,1
 EndIf
 If eEvent(cyc)=87
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" was found dead in "+Lower$(His$(g))+" hotel room last night.",1,1
  Text 400,490,"The troubled star is thought to have committed suicide. "+He$(g)+" was "+charAge(eChar(cyc))+".",1,1
  Text 400,525,He$(g)+"'ll be missed by "+fedShort$(fed)+" and the whole wrestling world...",1,1
 EndIf
 If eEvent(cyc)=88
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+"'s injury took a turn for the worse",1,1
  Text 400,490,"last night. "+He$(g)+" passed away this morning, at the age of "+charAge(eChar(cyc))+".",1,1
  Text 400,525,His$(g)+" broken down body could suffer no more...",1,1
 EndIf
 If eEvent(cyc)=89
  guy=charRealEnemy(eChar(cyc))
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" was brutally murdered last night!",1,1
  Text 400,490,His$(g)+" death follows a dispute with '"+charName$(guy)+"' of",1,1
  Text 400,525,fedName$(charFed(guy))+" - who has since been arrested...",1,1
 EndIf
 If eEvent(cyc)=90
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" has been arrested on charges",1,1
  Text 400,490,"of drug abuse! The "+fedName$(fed)+" star will",1,1
  Text 400,525,"be out of the ring for the forseeable future...",1,1
 EndIf
 If eEvent(cyc)=91
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" has been arrested on charges",1,1
  Text 400,490,"of assault! The "+fedName$(fed)+" star's career",1,1
  Text 400,525,"will be on hold until the situation is resolved...",1,1
 EndIf
 ;FEDERATION EVENTS
 If eEvent(cyc)=100
  Text 400,470,charName$(fedBooker(fed))+" is the new booker of",1,1
  Text 400,505,fedName$(fed)+"...",1,1
 EndIf
 If eEvent(cyc)=101
  Text 400,470,fedName$(fed)+" have bought "+charName$(eChar(cyc)),1,1
  Text 400,505,"from "+fedName$(charOldFed(eChar(cyc)))+"...",1,1
 EndIf
 If eEvent(cyc)=102
  Text 400,470,charName$(fedBooker(fed))+" has decided to change the",1,1
  Text 400,505,"name of this company to '"+fedName$(fed)+"'!",1,1
 EndIf
 If eEvent(cyc)=103
  Text 400,455,"A legal dispute has forced "+charName$(fedBooker(fed)),1,1
  Text 400,490,"to change the name of this company! The new",1,1
  Text 400,525,"title is: '"+fedName$(fed)+"'...",1,1
 EndIf
 If eEvent(cyc)=104
  Text 400,470,charName$(fedChampWorld(fed))+" is the new World champion",1,1
  Text 400,505,"of "+fedName$(fed)+"...",1,1
 EndIf
 If eEvent(cyc)=105
  Text 400,470,charName$(fedChampInter(fed))+" is the new Inter champion",1,1
  Text 400,505,"of "+fedName$(fed)+"...",1,1
 EndIf
 If eEvent(cyc)=106
  Text 400,470,charName$(fedChampTag1(fed))+" & "+charName$(fedChampTag2(fed))+" are the new",1,1
  Text 400,505,"Tag champions of "+fedName$(fed)+"...",1,1
 EndIf 
 If eEvent(cyc)=107
  Text 400,470,fedName$(fed)+" seems to have lost its way.",1,1
  Text 400,505,"The show is rapidly losing fans...",1,1
 EndIf
 If eEvent(cyc)=108
  Text 400,455,fedName$(fed)+"'s product seems to have",1,1
  Text 400,490,"captured the public's imagination! The show is",1,1
  Text 400,525,"more popular than it's ever been...",1,1
 EndIf
 If eEvent(cyc)=109
  Text 400,470,charName$(fedBooker(fed))+" is taking great strides to make",1,1
  Text 400,505,fedName$(fed)+" a more respectable show...",1,1
 EndIf
 If eEvent(cyc)=110
  Text 400,455,"MDickie has been hired to produce a game for",1,1
  Text 400,490,fedName$(fed)+"! Naturally, the project has",1,1
  Text 400,525,"brought fame and fortune to the company...",1,1
 EndIf 
 If eEvent(cyc)=111
  Text 400,470,fedName$(fed)+" has become the highest",1,1
  Text 400,505,"rated television show in the world!",1,1
 EndIf
 If eEvent(cyc)=112
  Text 400,470,fedName$(fed)+" have fallen from the",1,1
  Text 400,505,"top spot in the TV ratings...",1,1
 EndIf
 ;internal affairs (urgent)
 If eEvent(cyc)=130
  Text 400,470,"Our World championship is currently vacant!",1,1
  Text 400,505,"We should crown a new champion as soon as possible...",1,1
 EndIf
 If eEvent(cyc)=131
  Text 400,470,"Our Inter championship is currently vacant!",1,1
  Text 400,505,"We should crown a new champion as soon as possible...",1,1
 EndIf
 If eEvent(cyc)=132
  Text 400,470,"Our Tag championships are currently vacant!",1,1
  Text 400,505,"We should crown new champions as soon as possible...",1,1
 EndIf
 If eEvent(cyc)=133
  Text 400,470,"Our roster is more expensive than we can afford!",1,1
  Text 400,505,"We should consider releasing a few wrestlers...",1,1
 EndIf
 If eEvent(cyc)=134
  Text 400,470,"Our production values are beyond our means!",1,1
  Text 400,505,"We should consider making a few cut-backs...",1,1
 EndIf
 If eEvent(cyc)=135
  Text 400,470,"Our financial status is cause for concern!",1,1
  Text 400,505,"It's essential that we make some major cut-backs...",1,1
 EndIf
 If eEvent(cyc)=136
  If charged=0 Then PlaySound sProduce : charged=1
  Text 400,460,"Production has been completed on '"+prodName$(eProduce)+"'!",1,1
  Text 400,495,"We can now enjoy the benefits that it brings...",1,1
  SetFont font1 : Color 190,190,190
  Text 400,525,"("+prodDesc$(eProduce)+")",1,1
 EndIf
 If eEvent(cyc)=137
  Text 400,470,"Production on '"+prodName$(eProduce)+"' has been suspended",1,1
  Text 400,505,"until our financial situation becomes more stable...",1,1
 EndIf
 If eEvent(cyc)=138
  Text 400,470,"Production on '"+prodName$(eProduce)+"' is taking longer",1,1
  Text 400,505,"than expected. It won't be ready until next week...",1,1
 EndIf
 If eEvent(cyc)=139
  Text 400,470,"Our roster doesn't have enough active wrestlers!",1,1
  Text 400,505,"We need to free up talent, or bring in new ones...",1,1
 EndIf
 If eEvent(cyc)=140
  Text 400,470,"Our roster is too small to produce a decent show!",1,1
  Text 400,505,"We need to sign up more talent as soon as possible...",1,1
 EndIf
 If eEvent(cyc)=141
  Text 400,470,"The Face-Heel ratio on our roster is unbalanced.",1,1
  Text 400,505,"We should consider creating more 'good guys'...",1,1
 EndIf
 If eEvent(cyc)=142
  Text 400,470,"The Face-Heel ratio on our roster is unbalanced.",1,1
  Text 400,505,"We should consider creating more 'bad guys'...",1,1
 EndIf
 If eEvent(cyc)=143
  Text 400,470,"The show's popularity has reached a dead end!",1,1
  Text 400,505,"We need to improve its potential for growth...",1,1
 EndIf
 ;internal affairs (random) 
 If eEvent(cyc)=150
  Text 400,455,fedName$(fed)+" has been blamed for a",1,1
  Text 400,490,"copycat incident! The scandal has destroyed the",1,1
  Text 400,525,"company's reputation - and that of its wrestlers...",1,1
  ChannelPitch chSong,40000
 EndIf 
 If eEvent(cyc)=151
  Text 400,455,"Due to popular demand, "+fedName$(fed),1,1
  Text 400,490,"will be embarking on a special tour over the coming",1,1
  Text 400,525,"weeks - featuring several extra PPV events!",1,1
 EndIf
 If eEvent(cyc)=152
  Text 400,470,"The TV network has cancelled tonight's show to",1,1
  Text 400,505,"make room for a more important broadcast...",1,1
  ChannelPitch chSong,40000
 EndIf
 If eEvent(cyc)=153
  Text 400,470,"The arena we were planning to perform at has",1,1
  Text 400,505,"backed out! There won't be a show tonight...",1,1
  ChannelPitch chSong,40000
 EndIf
 If eEvent(cyc)=154
  Text 400,470,"In a few weeks time, the TV network plan to withdraw",1,1
  Text 400,505,"our show while the schedules are re-arranged...",1,1
 EndIf
 If eEvent(cyc)=155
  Text 400,470,"Our 'Health Insurance' documents have expired!",1,1
  Text 400,505,"We need to go through the system again...",1,1
 EndIf
 If eEvent(cyc)=156
  Text 400,470,"Our 'Contract Clause' documents have expired!",1,1
  Text 400,505,"We need to go through the system again...",1,1
 EndIf
 If eEvent(cyc)=157
  Text 400,470,"Our 'Training Policy' documents have expired!",1,1
  Text 400,505,"We need to go through the system again...",1,1
 EndIf
 If eEvent(cyc)=158
  Text 400,470,"Our 'Wrestling MPire Membership' has expired!",1,1
  Text 400,505,"We need to go through the system again...",1,1
 EndIf
 If eEvent(cyc)=159
  Text 400,470,"Our 'Broadcasting' technology is out of date!",1,1
  Text 400,505,"We need to produce a brand new system...",1,1
 EndIf
 If eEvent(cyc)=160
  Text 400,470,"Our arena decorations are falling apart!",1,1
  Text 400,505,"We need to produce new ones for our 'Ring Crew'...",1,1
 EndIf
 If eEvent(cyc)=161
  Text 400,470,"Our 'Music' equipment isn't working properly!",1,1
  Text 400,505,"We need to produce a brand new system...",1,1
 EndIf
 If eEvent(cyc)=162
  Text 400,470,"Our 'Lighting' equipment is falling apart!",1,1
  Text 400,505,"We need to produce a brand new system...",1,1
 EndIf
 If eEvent(cyc)=163
  Text 400,470,"Our 'Video' equipment isn't working properly!",1,1
  Text 400,505,"We need to produce a brand new system...",1,1
 EndIf
 If eEvent(cyc)=164
  Text 400,470,"Our 'Pyrotechnics' aren't working properly!",1,1
  Text 400,505,"We need to produce a brand new system...",1,1
 EndIf
 If eEvent(cyc)=165
  Text 400,470,"Our metal structures are falling apart!",1,1
  Text 400,505,"We need to bring our 'Engineering' up-to-date...",1,1
 EndIf
 If eEvent(cyc)=166
  Text 400,470,"Our selection of 'Items' has been exhausted!",1,1
  Text 400,505,"We need to order a brand new batch...",1,1
 EndIf
 If eEvent(cyc)=167
  Text 400,470,"Our selection of 'Weapons' has been exhausted!",1,1
  Text 400,505,"We need to order a brand new batch...",1,1
 EndIf
 If eEvent(cyc)=168
  Text 400,470,"Our selection of costumes has worn out!",1,1
  Text 400,505,"We need to order new fashions for our 'Stylists'...",1,1
 EndIf
 If eEvent(cyc)=169
  Text 400,470,fedName$(fed)+" has been criticized in",1,1
  Text 400,505,"the press recently! Our ratings may suffer...",1,1
 EndIf
 If eEvent(cyc)=170
  Text 400,470,fedName$(fed)+" has been enjoying",1,1
  Text 400,505,"positive reviews in the wrestling press!",1,1
 EndIf
 If eEvent(cyc)=171
  Text 400,470,"The wrestling industry seems to be in a slump",1,1
  Text 400,505,"right now. All federations are losing their appeal...",1,1
 EndIf
 If eEvent(cyc)=172
  Text 400,470,"Wrestling seems to be enjoying a boom period",1,1
  Text 400,505,"right now! Business is improving for everyone...",1,1
 EndIf
 If eEvent(cyc)=173
  Text 400,470,"Our storylines have been leaked onto the Internet!",1,1
  Text 400,505,"Tonight's viewers no longer feel the need to tune in...",1,1
 EndIf
 ;internal affairs (closing)
 If eEvent(cyc)=180
  Text 400,470,"Remember we've got a big show next week!",1,1
  Text 400,505,"Make sure the roster is as strong as possible...",1,1
 EndIf 
 If eEvent(cyc)=181
  Text 400,470,"We're live on Pay-Per-View tonight!",1,1
  Text 400,505,"Let's make sure the show lives up to the hype...",1,1
 EndIf
 If eEvent(cyc)=182
  Text 400,470,"Tonight's show has been dropped in favour of",1,1
  Text 400,505,"a special tribute to "+charName$(fedRoster(9,fedSize(9)))+"...",1,1
 EndIf
 If eEvent(cyc)=183
  Text 400,470,"Tonight is a special charity event!",1,1
  Text 400,505,"Let's deliver a show worthy of a BIG donation...",1,1
 EndIf
 If eEvent(cyc)=184
  fedder=gamSchedule(GetDate())-4
  Text 400,455,"The contest with "+fedName$(fedder)+" takes",1,1
  Text 400,490,"place tonight! Our champions will face theirs in a",1,1
  Text 400,525,"battle to see which promotion is the greatest...",1,1
 EndIf 
 If eEvent(cyc)=185
  If charged=0 Then PlaySound sCrowd(10) : charged=1
  Text 400,470,"Congratulations on making "+fedName$(fed),1,1
  Text 400,505,"the highest rated TV show in the world!",1,1
 EndIf
 If eEvent(cyc)=186
  Text 400,470,fedName$(fed)+" has fallen from the",1,1
  Text 400,505,"top spot in the TV ratings...",1,1
 EndIf
 If eEvent(cyc)=187
  Text 400,470,"Remember we're on a mission to achieve",1,1
  Text 400,505,"a popularity rating of "+gamMissValue+"%...",1,1
 EndIf
 If eEvent(cyc)=188
  Text 400,470,"Remember we're on a mission to achieve",1,1
  Text 400,505,"a reputation rating of "+gamMissValue+"%...",1,1
 EndIf
 If eEvent(cyc)=189
  Text 400,470,"Remember we're on a mission to increase the",1,1
  Text 400,505,"size of the roster to "+gamMissValue+" wrestlers...",1,1
 EndIf
 If eEvent(cyc)=190
  Text 400,470,"Remember we're on a mission to secure",1,1
  Text 400,505,"the services of '"+charName$(gamMissValue)+"'...",1,1
 EndIf
 If eEvent(cyc)=191
  Text 400,470,"Remember we're on a mission to remove",1,1
  Text 400,505,"'"+charName$(gamMissValue)+"' from the roster...",1,1
 EndIf
 If eEvent(cyc)=192
  Text 400,470,"Remember we're on a mission to increase our",1,1
  Text 400,505,"range of productions to "+gamMissValue+"...",1,1
 EndIf
 If eEvent(cyc)=193
  Text 400,470,"Remember we're on a mission to",1,1
  Text 400,505,"get out of debt...",1,1
 EndIf
 If eEvent(cyc)=194
  Text 400,470,"Remember we're on a mission to reclaim",1,1
  Text 400,505,"the top spot in the TV ratings...",1,1
 EndIf
 If eEvent(cyc)=195
  Text 400,470,"Remember we're on a mission to ensure",1,1
  Text 400,505,"that the show makes a profit...",1,1
 EndIf
EndIf
;inst
SetFont font1
If gotim=>0 Then Outline("ENTER/ESC=Proceed",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
;reset "used?" data
If fed=gamFed
 gamVariable=0
 For count=1 To fedSize(fed)
  char=fedRoster(fed,count)
  charWorked(char)=0
  If CharPresent(char)=0 Or charHealth(char)=<75 Or char=fedBooker(fed) Then charWorked(char)=1
  If gamSchedule(GetDate())=0 Or gamSchedule(GetDate())=>5 Then charWorked(char)=1
  charVariable(char)=0
 Next
EndIf
;proceed
fed=fed+1
If fed>7 
 SaveChars()
 SaveFeds()
 SaveProgress()
 fed=gamFed
 FindMeetings()
Else 
 screen=25
EndIf
End Function

;ADD AN EVENT TO THE STACK
Function AddEvent(char,event)
If no_events<100
 no_events=no_events+1
 eChar(no_events)=char
 eEvent(no_events)=event
 If char>0 Then charEvent(char)=event
 eFoc(no_events)=11 ;*change to 1 where stats are browsed!
 ;------------ EVENT EFFECTS -----------------
 ;TRADING
 If event=1 ;moved on
  Repeat
   charFed(char)=Rnd(1,8) : satisfied=1
   randy=Rnd(0,1)
   If randy=0 And charPop(char)<fedPop(charFed(char))-(fedPop(charFed(char))/3) Then satisfied=0
   randy=Rnd(0,1)
   If randy=0 And fed<>7 And (charRep(char)<fedPop(charFed(char))-30 Or charRep(char)>fedPop(charFed(char))+30) Then satisfied=0
   randy=Rnd(0,1)
   If randy=0 And fed=8 And charPop(char)<optOldAge Then satisfied=0
   If fed=8 And (charPop(char)<80 Or charCharm(char)<80) Then satisfied=0
   If fedSize(charFed(char))=>55 Then satisfied=0
   If charFed(char)=fed Or charFed(char)=gamFed Then satisfied=0
  Until satisfied=1
  Trade(char,fed,charFed(char))
  GetNewContract(char)
 EndIf
 If event=2 Then GetNewContract(char) ;renewed
 If event=3 Then Trade(char,fed,7) : GetNewContract(char) ;released
 ;INTERNAL EVENTS
 If event=14 Then charArrived(char)=1 ;arrived!
 If event=30 ;training injury
  charInjured(char)=Rnd(1,2) : charTraining(char)=0
  charHealth(char)=0 : charNewHealth(char)=0
  charNewStr(char)=charNewStr(char)-Rnd(0,2)
  charNewSkl(char)=charNewSkl(char)-Rnd(0,2)
  charNewAgl(char)=charNewAgl(char)-Rnd(1,5)
  charNewStam(char)=charNewStam(char)-Rnd(0,2)
  charNewTough(char)=charNewTough(char)-Rnd(0,2)
  charNewHap(char)=charNewHap(char)-Rnd(1,3)
  eFoc(no_events)=1
 EndIf
 If event=31 Or event=45 Then charNewHealth(char)=0 : eFoc(no_events)=1 ;lose all health
 If event=32 Then charInjured(char)=charInjured(char)+Rnd(1,4) ;injury gets worse
 If event=33 ;injury gets better
  charInjured(char)=charInjured(char)/2 
  dater=GetDate()
  For count=1 To 48
   If gamSchedule(dater)=-1 Then gamSchedule(dater)=1
   dater=dater+1
   If dater>48 Then dater=48
  Next
 EndIf
 If event=34 Then charHeight(char)=charHeight(char)+1 ;grow
 If event=35 ;lose weight
  If ModelType(charModel(char,1))=2 Then newModel=1
  If ModelType(charModel(char,1))=4 Then newModel=2
  If ModelType(charModel(char,1))=5 Then newModel=4
  If ModelType(charModel(char,1))=6 Then newModel=5
  charModel(char,1)=newModel : charModel(char,2)=newModel : charModel(char,3)=newModel  
  charNewStr(char)=charNewStr(char)-Rnd(1,10)
  charNewTough(char)=charNewTough(char)-Rnd(1,10)
  charNewAgl(char)=charNewAgl(char)+Rnd(1,10)
  charNewStam(char)=charNewStam(char)+Rnd(1,10)
  charNewHap(char)=charNewHap(char)+Rnd(0,5)
  eFoc(no_events)=1 
 EndIf
 If event=36 ;gain weight
  If ModelType(charModel(char,1))=1 Then newModel=2
  If ModelType(charModel(char,1))=2 Then newModel=4
  If ModelType(charModel(char,1))=4 Then newModel=5
  If ModelType(charModel(char,1))=5 Then newModel=6
  charModel(char,1)=newModel : charModel(char,2)=newModel : charModel(char,3)=newModel  
  charNewStr(char)=charNewStr(char)+Rnd(1,10)
  charNewTough(char)=charNewTough(char)+Rnd(1,10)
  charNewAgl(char)=charNewAgl(char)-Rnd(1,10)
  charNewStam(char)=charNewStam(char)-Rnd(1,10)
  charNewHap(char)=charNewHap(char)-Rnd(0,5)
  eFoc(no_events)=1 
 EndIf
 If event=37 Then charNewHealth(char)=200 : eFoc(no_events)=1 ;feeling great!
 If event=38 ;criticised
  charNewPop(char)=charNewPop(char)-Rnd(1,10)
  charNewHap(char)=charNewHap(char)-Rnd(1,10)
  charNewRep(char)=charNewRep(char)-Rnd(0,5)
  eFoc(no_events)=1 
 EndIf
 If event=39 ;praised
  charNewPop(char)=charNewPop(char)+Rnd(1,10)
  charNewHap(char)=charNewHap(char)+Rnd(1,10)
  charNewRep(char)=charNewRep(char)+Rnd(0,5)
  eFoc(no_events)=1 
 EndIf
 If event=40 ;accusations
  charNewPop(char)=charNewPop(char)-Rnd(1,15)
  charNewHap(char)=charNewHap(char)/2
  charVacant(char)=Rnd(1,6) : eFoc(no_events)=1 
 EndIf
 If event=41 Or event=42 ;popularity wanes
  charNewPop(char)=charNewPop(char)-1 : charNewHap(char)=charNewHap(char)-1
  eFoc(no_events)=1 
 EndIf
 If event=43 ;friend boost Pop
  charNewPop(char)=charNewPop(char)+1 : charNewHap(char)=charNewHap(char)+1
  eFoc(no_events)=1 
 EndIf
 If event=44 Then charVacant(char)=1 ;failed to turn up
 If event=46 Or event=20 ;unhappy about something
  charNewHap(char)=charNewHap(char)-Rnd(1,5)
  charNewRep(char)=charNewRep(char)-Rnd(0,3)
  eFoc(no_events)=8 
 EndIf
 If event=21 ;happy about something
  charNewHap(char)=charNewHap(char)+Rnd(1,10)
  charNewRep(char)=charNewRep(char)+Rnd(1,5)
  eFoc(no_events)=8 
 EndIf
 If event=47 ;make internal friend 
  Repeat
   satisfied=1
   newbie=fedRoster(fed,Rnd(1,fedSize(fed)))
   randy=Rnd(0,1)
   If randy=0 And charHeel(newbie)<>charHeel(char) Then satisfied=0
   If newbie=charRealFriend(char) Then satisfied=0
   If newbie=char Or newbie=gamChar Then satisfied=0
  Until satisfied=1
  BecomeRealFriends(char,newbie)
 EndIf
 If event=48 ;make internal enemy 
  Repeat
   satisfied=1
   newbie=fedRoster(fed,Rnd(1,fedSize(fed)))
   randy=Rnd(0,1)
   If randy=0 And charHeel(newbie)=charHeel(char) Then satisfied=0
   If newbie=charRealEnemy(char) Then satisfied=0
   If newbie=char Or newbie=gamChar Then satisfied=0
  Until satisfied=1
  BecomeRealEnemies(char,newbie)
 EndIf
 If event=49 ;make external friend 
  Repeat
   satisfied=1 : newbie=Rnd(1,no_chars)
   If charFed(newbie)=fed Or charFed(newbie)=9 Then satisfied=0
   If newbie=charRealFriend(char) Then satisfied=0
   If newbie=char Or newbie=gamChar Then satisfied=0
  Until satisfied=1
  BecomeRealFriends(char,newbie)
 EndIf
 If event=50 ;make external enemy 
  Repeat
   satisfied=1 : newbie=Rnd(1,no_chars)
   If charFed(newbie)=fed Or charFed(newbie)=9 Then satisfied=0
   If newbie=charRealEnemy(char) Then satisfied=0
   If newbie=char Or newbie=gamChar Then satisfied=0
  Until satisfied=1
  BecomeRealEnemies(char,newbie)
 EndIf
 If event=51 ;brawl injury
  charInjured(char)=1 : charNewHealth(char)=0
  charNewHap(char)=charNewHap(char)-Rnd(1,10)
  charNewRep(char)=charNewRep(char)-Rnd(0,5)
  v=charRealEnemy(char)
  charInjured(v)=1 : charHealth(v)=0
  charHap(v)=charHap(v)-Rnd(1,10)
  charRep(v)=charRep(v)-Rnd(0,5)
  eFoc(no_events)=1
 EndIf
 If event=>52 And event=<58 ;++ stat fluctuations ++
  charNewHap(char)=charNewHap(char)+Rnd(1,5)
  charNewRep(char)=charNewRep(char)+Rnd(0,3)
  eFoc(no_events)=1 
  If event=52 Then charNewStr(char)=charNewStr(char)+Rnd(5,15) ;boost strength
  If event=53 Then charNewSkl(char)=charNewSkl(char)+Rnd(5,15) ;boost skill
  If event=54 Then charNewAgl(char)=charNewAgl(char)+Rnd(5,15) ;boost agility
  If event=55 Then charNewStam(char)=charNewStam(char)+Rnd(5,15) ;boost stamina
  If event=56 Then charNewCharm(char)=charNewCharm(char)+Rnd(5,15) ;boost charisma
  If event=57 Then charNewTough(char)=charNewTough(char)+Rnd(5,15) ;boost toughness
  If event=58 Then charNewRep(char)=charNewRep(char)+Rnd(5,15) ;boost reputation
 EndIf
 If event=>59 And event=<65 ;-- stat fluctuations --
  charNewHap(char)=charNewHap(char)-Rnd(1,5)
  charNewRep(char)=charNewRep(char)-Rnd(0,3)
  eFoc(no_events)=1 
  If event=59 Then charNewStr(char)=charNewStr(char)-Rnd(5,15) ;reduce strength
  If event=60 Then charNewSkl(char)=charNewSkl(char)-Rnd(5,15) ;reduce skill
  If event=61 Then charNewAgl(char)=charNewAgl(char)-Rnd(5,15) ;reduce agility
  If event=62 Then charNewStam(char)=charNewStam(char)-Rnd(5,15) ;reduce stamina
  If event=63 Then charNewCharm(char)=charNewCharm(char)-Rnd(5,15) ;reduce charisma
  If event=64 Then charNewTough(char)=charNewTough(char)-Rnd(5,15) ;reduce toughness
  If event=65 Then charNewHap(char)=charHap(char)/2 : charNewRep(char)=charRep(char)/2 ;lose passion
 EndIf
 If event=66 ;steroid scandal!
  charNewPop(char)=charNewPop(char)-Rnd(1,5)
  charNewHap(char)=charNewHap(char)-Rnd(1,10)
  charNewRep(char)=charNewRep(char)-Rnd(1,5)
  charVacant(char)=Rnd(1,5)
  fedPop(fed)=fedPop(fed)-1
  fedRep(fed)=fedRep(fed)-Rnd(1,3)
  gamSchedule(GetDate())=0
  eFoc(no_events)=1 
 EndIf
 If event=67 Or event=68 ;pain killer addiction
  charNewHealth(char)=0 : eFoc(no_events)=1
  charNewHap(char)=charNewHap(char)-Rnd(1,10)
  charNewRep(char)=charNewRep(char)-Rnd(1,5)
  If event=68 Then charVacant(char)=Rnd(1,5) 
 EndIf
 If event=69 ;anxiety attack
  charNewHealth(char)=0 : charInjured(char)=1 : eFoc(no_events)=1 
 EndIf
 If event=70 ;refuse to accept face
  charHeel(char)=1 : charNewPop(char)=charNewPop(char)-1 : eFoc(no_events)=1  
 EndIf
 If event=71 ;refuse to accept heel
  charHeel(char)=0 : charNewPop(char)=charNewPop(char)+1 : eFoc(no_events)=1  
 EndIf
 If event=72 ;storm out of training
  charTraining(char)=0 : charVacant(char)=1  
  charNewHap(char)=charNewHap(char)-Rnd(1,10)
  charNewRep(char)=charNewRep(char)-Rnd(1,5)
  eFoc(no_events)=1
 EndIf
 If event=73 ;feud expires
  eVariable(no_events)=charEnemy(char)
  If charEnemy(charEnemy(char))=char Then charEnemy(charEnemy(char))=0
  charEnemy(char)=0
 EndIf
 ;UNIVERSAL EVENTS
 If event=80 Then fedChampWorld(fed)=0 ;stripped of world title
 If event=81 Then fedChampInter(fed)=0 ;stripped of inter title
 If event=82 Then fedChampTag1(fed)=0 : fedChampTag2(fed)=1 ;stripped of tag title 
 If event=83 ;bad injury
  charInjured(char)=Rnd(5,20) : charTraining(char)=0
  charHealth(char)=0 : charNewHealth(char)=0
  charNewStr(char)=charNewStr(char)-Rnd(5,20)
  charNewSkl(char)=charNewSkl(char)-Rnd(5,20)
  charNewAgl(char)=charNewAgl(char)-Rnd(5,20)
  charNewStam(char)=charNewStam(char)-Rnd(5,20)
  charNewTough(char)=charNewTough(char)-Rnd(5,20)
  charNewHap(char)=charNewHap(char)-Rnd(5,20)
  eFoc(no_events)=1
 EndIf
 If event=84 ;crippled
  charInjured(char)=Rnd(5,20) : charTraining(char)=0
  charHealth(char)=0 : charNewHealth(char)=0
  charNewStr(char)=1 : charNewSkl(char)=1 : charNewAgl(char)=1
  charNewStam(char)=1 : charNewTough(char)=1 : charNewHap(char)=1
  charStance(char)=4 : charWalk(char)=4 : eFoc(no_events)=1
 EndIf
 If event=>85 And event=<89 ;death
  charHealth(char)=0 : charNewHealth(char)=0
  If charFed(char)=<6 And gamProduce(5)=1 Then gamSchedule(GetDate())=3
  charInjured(char)=99 : Trade(char,fed,9)
 EndIf
 If event=89 ;murderer
  guy=charRealEnemy(char)
  charVacant(guy)=Rnd(5,20)
  charNewPop(guy)=charNewPop(guy)-Rnd(1,5)
  charNewHap(guy)=charNewHap(guy)/2
  eFoc(no_events)=1
 EndIf
 If event=90 Or event=91 ;arrested
  charVacant(char)=Rnd(5,20)
  charNewPop(char)=charNewPop(char)-Rnd(1,5)
  charNewHap(char)=charNewHap(char)/2
  eFoc(no_events)=1
 EndIf
 ;FEDERATION EVENTS
 If event=100 ;new booker
  Repeat
   newbie=fedRoster(fed,Rnd(1,fedSize(fed)))
  Until newbie<>fedBooker(fed) And newbie<>gamChar
  fedBooker(fed)=newbie : eChar(no_events)=newbie
 EndIf
 If event=101 ;buy wrestler
  Repeat
   satisfied=1 : newbie=Rnd(1,no_chars)
   randy=Rnd(0,1)
   If randy=0 And (charRep(newbie)<fedRep(fed)-30 Or charRep(newbie)>fedRep(fed)+30) Then satisfied=0
   randy=Rnd(0,2)
   If randy=0 And charContract(newbie)>10 Then satisfied=0
   randy=Rnd(0,1)
   If randy=0 And charContract(newbie)>20 Then satisfied=0
   If (fedBank(fed)/2)<(charSalary(newbie)*charContract(newbie)) Then satisfied=0
   randy=Rnd(0,1)
   If randy=0 And TitleHolder(newbie)>0 Then satisfied=0
   If charFed(newbie)=fed Or charFed(newbie)=gamFed Or charFed(newbie)=9 Then satisfied=0
   If newbie=fedBooker(charFed(newbie)) Or newbie=gamChar Then satisfied=0
  Until satisfied=1
  fedBank(fed)=fedBank(fed)-(charSalary(newbie)*charContract(newbie))
  fedBank(charFed(newbie))=fedBank(charFed(newbie))+(charSalary(newbie)*charContract(newbie))
  charOldFed(newbie)=charFed(newbie)
  Trade(newbie,charFed(newbie),fed)
  GetNewContract(newbie)
  eChar(no_events)=newbie
 EndIf
 If event=102 Or event=103 ;new name!
  randy=Rnd(-4,8)
  If randy<1 Then fedName$(fed)="The "+charName$(fedBooker(fed))+" Show" : fedShort$(fed)="SHOW"
  If randy=1 Then fedName$(fed)="The Muscle Factory" : fedShort$(fed)="TMF"
  If randy=2 Then fedName$(fed)="Power Pro Grappling" : fedShort$(fed)="PPG"
  If randy=3 Then fedName$(fed)="Super Human Wrestling" : fedShort$(fed)="SHW"
  If randy=4 Then fedName$(fed)="Dirty Bastard Wrestling" : fedShort$(fed)="DBW"
  If randy=5 Then fedName$(fed)="World War Wrestling" : fedShort$(fed)="WWW"
  If randy=6 Then fedName$(fed)="The Wrestling Asylum" : fedShort$(fed)="TWA"
  If randy=7 Then fedName$(fed)="Country Club Wrestling" : fedShort$(fed)="CCW"
  If randy=8 Then fedName$(fed)="Dungeon of Wrestling" : fedShort$(fed)="DOW"
 EndIf
 If event=104 ;new world champ
  Repeat
   newbie=fedRoster(fed,Rnd(1,fedSize(fed)))
  Until newbie<>fedChampWorld(fed) And newbie<>gamChar And charInjured(newbie)=0
  fedChampWorld(fed)=newbie : eChar(no_events)=newbie
  RecordChampion()
 EndIf
 If event=105 ;new inter champ
  Repeat
   newbie=fedRoster(fed,Rnd(1,fedSize(fed)))
  Until newbie<>fedChampInter(fed) And newbie<>gamChar And charInjured(newbie)=0
  fedChampInter(fed)=newbie : eChar(no_events)=newbie
 EndIf
 If event=106 ;new tag champs
  Repeat
   newbie1=fedRoster(fed,Rnd(1,fedSize(fed)))
   If charFriend(newbie1)>0 Then newbie2=charFriend(newbie1) Else newbie2=fedRoster(fed,Rnd(1,fedSize(fed)))
  Until newbie1<>newbie2 And newbie1<>gamChar And newbie2<>gamChar And charInjured(newbie1)=0 And charInjured(newbie1)=0
  fedChampTag1(fed)=newbie1 : fedChampTag2(fed)=newbie2 : eChar(no_events)=newbie1
  BecomeTeam(newbie1,newbie2)
 EndIf
 If event=107 ;fed deteriorates
  fedNewPop(fed)=fedNewPop(fed)-Rnd(1,15)
  fedNewRep(fed)=fedNewRep(fed)-Rnd(0,5)
  fedNewBank(fed)=Rnd(fedBank(fed)/2,fedBank(fed))
  fedNewBank(fed)=RoundOff(fedNewBank(fed),10)
  eFoc(no_events)=1
 EndIf
 If event=108 ;fed improves
  fedNewPop(fed)=fedNewPop(fed)+Rnd(1,15)
  fedNewRep(fed)=fedNewRep(fed)+Rnd(0,5)
  fedNewBank(fed)=Rnd(fedBank(fed),fedBank(fed)+(fedBank(fed)/2))
  fedNewBank(fed)=RoundOff(fedNewBank(fed),10)
  eFoc(no_events)=1
 EndIf
 If event=109 ;fed improve's rep
  fedNewRep(fed)=fedNewRep(fed)+Rnd(1,15) 
  eFoc(no_events)=1
 EndIf
 If event=110 ;fed gets a game!
  fedNewPop(fed)=fedNewPop(fed)+Rnd(1,6)
  fedNewBank(fed)=fedBank(fed)+50000
  eFoc(no_events)=1
 EndIf
 If event=136 Then gamProduce(gamProducer)=1 : gamProducer=1 ;successful production
 If event=137 Then gamProducer=1 ;failed production
 If event=150 ;copycat scandal
  fedNewPop(fed)=fedNewPop(fed)-Rnd(0,5)
  fedNewRep(fed)=fedNewRep(fed)-Rnd(5,20)
  eFoc(no_events)=1 
 EndIf
 If event=151 ;extra PPVs!
  If gamSchedule(GetDate()+1)=1 Then gamSchedule(GetDate()+1)=2
  If gamSchedule(GetDate()+2)=1 Then gamSchedule(GetDate()+2)=2
 EndIf
 If event=152 Or event=153 Then gamSchedule(GetDate())=0 ;show cancelled
 If event=154 Then gamSchedule(GetDate()+3)=0 ;show cancelled 
 ;*productions expire*
 If event=155 Then gamProduce(2)=0 ;health insurance
 If event=156 Then gamProduce(3)=0 ;contract clauses
 If event=157 Then gamProduce(4)=0 ;training policy
 If event=158 Then gamProduce(5)=0 ;mpire membership
 If event=159 Then gamProduce(6)=0 ;promos
 If event=160 Then gamProduce(7)=0 ;ring crew
 If event=161 Then gamProduce(8)=0 ;music
 If event=162 Then gamProduce(9)=0 ;light
 If event=163 Then gamProduce(10)=0 ;video
 If event=164 Then gamProduce(11)=0 ;pyro
 If event=165 Then gamProduce(12)=0 ;cage
 If event=166 Then gamProduce(13)=0 ;items
 If event=167 Then gamProduce(14)=0 ;weapons
 If event=168 Then gamProduce(15)=0 ;stylists
 If event=169 Or event=171 ;fed criticized
  fedNewPop(fed)=fedNewPop(fed)-Rnd(1,3)
  fedNewRep(fed)=fedNewRep(fed)-1
  eFoc(no_events)=1
 EndIf
 If event=170 Or event=172 ;fed praised
  fedNewPop(fed)=fedNewPop(fed)+Rnd(1,3)
  fedNewRep(fed)=fedNewRep(fed)+1
  eFoc(no_events)=1
 EndIf
 If event=171 ;all feds criticized
  For count=1 To 6
   If count<>gamFed Then fedPop(count)=fedPop(count)-Rnd(1,3)
  Next
 EndIf
 If event=172 ;all feds praised
  For count=1 To 6
   If count<>gamFed Then fedPop(count)=fedPop(count)+Rnd(1,3)
  Next
 EndIf
 If event=173 ;storylines leaked
  fedNewPop(fed)=fedNewPop(fed)-1
  eFoc(no_events)=1
 EndIf 
EndIf ;if room
End Function

;IS CHARACTER IN ATTENDANCE?
Function CharPresent(char)
 value=1
 If charVacant(char)>0 Or charInjured(char)>0 Or charTraining(char)>0 Then value=0
 Return value
End Function

;GET CHARACTER GENDER
Function GetGender(char)
 value=0
 If charModel(char,1)=7 Or charModel(char,1)=8 Then value=1
 Return value
End Function

;GET RACE
Function GetRace(char) ;0=white,1=black
 value=0
 If charFace(char,1)=1 Or (charFace(char,1)=>41 And charFace(char,1)=<45) Or charFace(char,1)=55 Or charFace(char,1)=64 Or charFace(char,1)=77 Or charFace(char,1)=78
  value=1
 EndIf
 Return value
End Function

;GET NEW NAME
Function GetNewName$()
 name$=""
 randy=Rnd(0,2)
 If randy=0 
  Repeat
   stealer=Rnd(1,no_chars)
  Until charFed(stealer)<>fed
  name$=charName$(stealer)
 Else
  randy=Rnd(0,14)
  If randy=0 Then name$="Moonwalker"
  If randy=1 Then name$="Piston Pecker"
  If randy=2 Then name$="Filthy Akira"
  If randy=3 Then name$="Sinistar"
  If randy=4 Then name$="The Great Muff"
  If randy=5 Then name$=fedShort$(fed)+"'s Pride"
  If randy=6 Then name$="Fanny Insense"
  If randy=7 Then name$="Super Bobo"
  If randy=8 Then name$="Punkta Cruz"
  If randy=9 Then name$="Corky"
  If randy=10 Then name$="Bone Bender"
  If randy=11 Or randy=12 Then name$=movName$(Rnd(1,no_moves))
  If randy=13 Then name$=hsubName$(Rnd(1,no_headsubs))
  If randy=14 Then name$=lsubName$(Rnd(1,no_legsubs))
 EndIf
 Return name$
End Function