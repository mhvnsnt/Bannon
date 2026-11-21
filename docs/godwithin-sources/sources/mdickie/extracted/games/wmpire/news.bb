;///////////////////////////// WRESTLING MPIRE /////////////////////////////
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
 charNewTough(char)=charTough(char)
 charNewRep(char)=charRep(char)
 ;restore a little health
 If matchOfficial=1 Or matchWinner=cyc Then charNewHealth(char)=charNewHealth(char)+Rnd(5,50)
 ;pop effects
 If matchWinner=cyc Or pTeam(cyc)=pTeam(matchWinner)
  If char=gamChar(slot) And charPop(gamOpponent(slot,GetDate()))>charPop(char) 
   charNewPop(char)=charNewPop(char)+Rnd(1,3) ;underdog bonus
  Else 
   charNewPop(char)=charNewPop(char)+Rnd(0,2)
  EndIf
  If TitleHolder(pChar(cyc)) Then charNewPop(char)=charNewPop(char)+Rnd(0,1) ;title bonus
  If gamSchedule(slot,GetDate())=2 Then charNewPop(char)=charNewPop(char)+Rnd(0,1) ;PPV bonus
  If gamSchedule(slot,GetDate())=>5 Then charNewPop(char)=charNewPop(char)+1 ;interprom bonus
 EndIf
 If matchWinner>0 And matchWinner<>cyc And pTeam(cyc)<>pTeam(matchWinner) Then charNewPop(char)=charNewPop(char)-Rnd(1,3)
 If matchOfficial=0 Then charNewPop(char)=charPop(char) : charNewRep(char)=charNewRep(char)-Rnd(0,3) ;only if legit
 If matchQuit=1 And char=gamChar(slot) ;punish quitters
  charNewPop(char)=charNewPop(char)-5 : charNewHealth(char)=0
  charNewRep(char)=charNewRep(char)-Rnd(0,5)
 EndIf
 ;reputation effects
 If matchMins=>2
  If entHardTotal=<5 And charRep(char)<90 Then charNewRep(char)=charNewRep(char)+Rnd(0,5)
  If entHardTotal=>6 And entHardTotal=<10 Then charNewRep(char)=charNewRep(char)+Rnd(0,1)
  If entHardTotal=>11 And entHardTotal=<15 Then charNewRep(char)=charNewRep(char)-Rnd(0,1)
  If entHardTotal=>16 And entHardTotal=<25 Then charNewRep(char)=charNewRep(char)-Rnd(0,3)
  If entHardTotal=>26 And entHardTotal=<50 And charRep(char)>20 Then charNewRep(char)=charNewRep(char)-Rnd(0,5)
  If entHardTotal>50 And charRep(char)>20 Then charNewRep(char)=charNewRep(char)-Rnd(0,7)
 EndIf
 If gamSchedule(slot,GetDate())=3 Or gamSchedule(slot,GetDate())=4
  charNewRep(char)=charNewRep(char)+1
  If charNewRep(char)<charRep(char) Then charNewRep(char)=charRep(char)
 EndIf
 ;natural developments
 If charAge(char)=>optOldAge Then range=0 Else range=3
 If matchMins=>2
  randy=Rnd(0,3)
  If randy=0 Then charNewStr(char)=charNewStr(char)+Rnd(-3,range)
  randy=Rnd(0,3)
  If randy=0 Then charNewSkl(char)=charNewSkl(char)+Rnd(-3,range)
  randy=Rnd(0,3)
  If randy=0 Then charNewAgl(char)=charNewAgl(char)+Rnd(-3,range)
  randy=Rnd(0,3)
  If randy=0 Then charNewStam(char)=charNewStam(char)+Rnd(-3,range)
  randy=Rnd(0,3)
  If randy=0 Then charNewTough(char)=charNewTough(char)+Rnd(-3,range)
 EndIf
 ;get EVENT
 If pInjured(cyc)=1 And charInjured(char)=0 Then charEvent(char)=1 ;regular injury
 randy=Rnd(0,10)
 If randy=0 And pInjured(cyc)=1 And charInjured(char)=0 Then charEvent(char)=12 ;false alarm
 randy=Rnd(0,6)
 If randy=<3 And pInjured(cyc)=2 Then charEvent(char)=2 ;bad injury
 If randy=>4 And randy=<5 And pInjured(cyc)=2 Then charEvent(char)=3 ;crippled!
 If randy=6 And pInjured(cyc)=2 Then charEvent(char)=4 ;dead!
 randy=Rnd(0,5)
 If randy=0 And charEvent(char)=0 And pBloody(cyc)=>3 Then charEvent(char)=5 ;stitches
 ;apply EVENT
 If charEvent(char)=1 ;regular injury
  charInjured(char)=Rnd(1,6) : charNewHealth(char)=0
  charNewStr(char)=charNewStr(char)-Rnd(1,10)
  charNewSkl(char)=charNewSkl(char)-Rnd(1,10)
  charNewAgl(char)=charNewAgl(char)-Rnd(1,10)
  charNewStam(char)=charNewStam(char)-Rnd(1,10)
  charNewTough(char)=charNewTough(char)-Rnd(1,10)
 EndIf
 If charEvent(char)=2 ;bad injury
  charInjured(char)=Rnd(5,20) : charNewHealth(char)=0
  charNewStr(char)=charNewStr(char)-Rnd(5,20)
  charNewSkl(char)=charNewSkl(char)-Rnd(5,20)
  charNewAgl(char)=charNewAgl(char)-Rnd(5,20)
  charNewStam(char)=charNewStam(char)-Rnd(5,20)
  charNewTough(char)=charNewTough(char)-Rnd(5,20)
 EndIf
 If charEvent(char)=3 ;crippled
  charInjured(char)=Rnd(5,20) : charNewHealth(char)=0
  charNewStr(char)=1 : charNewSkl(char)=1 : charNewAgl(char)=1
  charNewStam(char)=1 : charNewTough(char)=1
  charStance(char)=4 : charWalk(char)=4
 EndIf
 If charEvent(char)=4 ;dead
  charInjured(char)=99 : charNewHealth(char)=0 : Trade(char,charFed(char),9)
  dater=GetDate()+1
  If dater>48 Then dater=1
  If fed=<6 Then gamSchedule(slot,dater)=3 
 EndIf
 If charEvent(char)=5 ;stitches
  charInjured(char)=1 : charNewHealth(char)=charNewHealth(char)/2
  charNewTough(char)=charNewTough(char)+Rnd(0,5) 
 EndIf
 ;title reigns
 If char=gamChar(slot) And fed=<6
  If fedChampWorld(fed)=char And gamReigns(slot,fed)=0 ;1st world title 
   gamReigns(slot,fed)=1 : charEvent(char)=6 : fedUnlocked(fed)=1
  EndIf
  If (fedChampTag1(fed)=char Or fedChampTag2(fed)=char) And gamReigns(slot,7)=0 ;1st tag title
   gamReigns(slot,7)=1 : charEvent(char)=7 
  EndIf
 EndIf
 ;won a title shot!
 If matchPromo=33 And matchWinner=cyc And char=gamChar(slot) And charInjured(char)=0 Then charEvent(char)=11
 If matchPromo=41 And matchWinner=cyc And char=gamChar(slot) And charInjured(char)=0 Then charEvent(char)=13 
 ;lose hair/career
 If matchChamps=5 And matchWinner<>cyc And pTeam(cyc)<>pTeam(matchWinner) Then charEvent(char)=8
 If matchChamps=6 And matchWinner<>cyc And pTeam(cyc)<>pTeam(matchWinner) Then charEvent(char)=9
 ;sold out to advertise!
 If matchPromo=29 And char=gamChar(slot) 
  charNewPop(char)=charNewPop(char)-Rnd(1,10)
  charNewRep(char)=charNewRep(char)/2 
  charEvent(char)=10 
 EndIf
 ;acknowledge title wins (if nothing else)
 If char=gamChar(slot) And fed=<6 And charEvent(char)=0
  If oldChampWorld<>char And fedChampWorld(fed)=char Then charEvent(char)=14
  If oldChampInter<>char And fedChampInter(fed)=char Then charEvent(char)=15
  If oldChampTag1<>char And oldChampTag2<>char
   If fedChampTag1(fed)=char Or fedChampTag2(fed)=char Then charEvent(char)=16
  EndIf
 EndIf
 ;check limits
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
	   If foc=9 Then foc=1 : cyc=cyc+1 : keytim=10 : PlaySound sMenuBrowse : gotim=0
	   If cyc>no_wrestlers Then cyc=no_wrestlers : foc=9 : go=1
	  Else
	   If foc<9 Then keytim=keytim-8
	  EndIf
	 EndIf 
	EndIf
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
If gamSchedule(slot,GetDate())=>3 Then DrawImage gLogo2,400,75 Else DrawImage gFed(fed),400,75
;wrestler profile w/highlighter
x=190 : y=27
DrawProfile(pChar(cyc),x,y)
;office
DrawOffice(pChar(cyc),300)
;events
If foc=9 And gotim=>50
 g=GetGender(pChar(cyc))
 SetFont font2b
 Color 255,255,255
 If charEvent(pChar(cyc))=0 Then Text 400,485,"Nothing to report...",1,1
 If charEvent(pChar(cyc))=1
  Text 400,470,pName$(cyc)+" sustained an injury in that match.",1,1
  Text 400,505,He$(g)+" will be out of action for "+charInjured(pChar(cyc))+" weeks...",1,1
 EndIf
 If charEvent(pChar(cyc))=2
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
  If gotim>65 And charged=0 Then PlaySound sCrowd(10) : charged=1
  Text 400,470,"Congratulations on winning your first",1,1
  Text 400,505,fedName$(fed)+" World championship!",1,1
 EndIf
 If charEvent(pChar(cyc))=7
  If gotim>65 And charged=0 Then PlaySound sCrowd(10) : charged=1
  Text 400,470,"Congratulations on becoming a successful team wrestler",1,1
  Text 400,505,"by winning the "+fedName$(fed)+" Tag titles!",1,1
 EndIf
 If charEvent(pChar(cyc))=8
  Text 400,470,"In accordance with the stipulation of that match,",1,1
  Text 400,505,pName$(cyc)+" has lost all of "+Lower$(His$(g))+" hair!",1,1
 EndIf
 If charEvent(pChar(cyc))=9
  Text 400,470,"In accordance with the stipulation of that match,",1,1
  Text 400,505,pName$(cyc)+" must now leave "+fedName$(fed)+"!",1,1
 EndIf
 If charEvent(pChar(cyc))=10
  ChannelPitch chSong,40000
  Text 400,470,"Your transparent attempt to endorse beer has",1,1
  Text 400,505,"made you the laughing stock of the business...",1,1
 EndIf
 If charEvent(pChar(cyc))=11
  Text 400,470,"As the winner of that match, "+charName$(fedChampWorld(fed)),1,1
  Text 400,505,"has agreed to give you a title shot next week!",1,1
 EndIf
 If charEvent(pChar(cyc))=12
  Text 400,455,"The injury that "+pName$(cyc)+" sustained in that",1,1
  Text 400,490,"match seems to be a false alarm! The medical team are",1,1
  Text 400,525,"satisfied that no serious damage has been done...",1,1
 EndIf
 If charEvent(pChar(cyc))=13
  Text 400,470,"As the winner of that match, "+charName$(fedChampInter(fed)),1,1
  Text 400,505,"has agreed to give you a title shot next week!",1,1
 EndIf
 If charEvent(pChar(cyc))=14
  If gotim>65 And charged=0 Then PlaySound sCrowd(10) : charged=1
  Text 400,470,"Congratulations on winning the",1,1
  Text 400,505,fedName$(fed)+" World championship!",1,1
 EndIf
 If charEvent(pChar(cyc))=15
  If gotim>65 And charged=0 Then PlaySound sCrowd(10) : charged=1
  Text 400,470,"Congratulations on winning the",1,1
  Text 400,505,fedName$(fed)+" Inter championship!",1,1
 EndIf
 If charEvent(pChar(cyc))=16
  If gotim>65 And charged=0 Then PlaySound sCrowd(10) : charged=1
  Text 400,470,"Congratulations on winning the",1,1
  Text 400,505,fedName$(fed)+" Tag championships!",1,1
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
screen=21
If charFed(gamChar(slot))=9 Then screen=26 ;death
SaveChars()
SaveProgress()
;last minute offer
If screen=21 And pChar(1)=gamChar(slot) And matchOfficial=1 And charInjured(gamChar(slot))=0 And fed=<6
 randy=Rnd(0,15)
 If randy=0 Then screen=23 : negTopic=6 ;help me at ringside
 If randy=1 Then screen=23 : negTopic=13 ;assault for me
 If randy=2 And charEnemy(gamChar(slot))>0 And gamBank(slot)>0 Then screen=23 : negTopic=14 ;blackmailed
 If randy=3 And charEnemy(gamChar(slot))>0 Then screen=23 : negTopic=15 ;unofficial fight
 If randy=4 Then screen=23 : negTopic=18 ;ref offer
 If randy=5 Then screen=23 : negTopic=38 ;gang bang
 If randy=6 And charFriend(char)>0 Then screen=23 : negTopic=45 ;bullied about friend
 randy=Rnd(0,fedRep(fed))
 If randy=0 And gamBank(slot)>0 Then screen=23 : negTopic=37 ;robbed!
 randy=Rnd(0,3)
 If randy=0 And entHardTotal>10 Then screen=23 : negTopic=43 ;pay for damages!
EndIf
End Function

;ALTER STATS PROCESS
Function AlterStats(char)
	 If foc=1 And keytim=0
	  If charHealth(char)<charNewHealth(char) Then charHealth(char)=charHealth(char)+1 : keytim=2
	  If charHealth(char)>charNewHealth(char) Then charHealth(char)=charHealth(char)-1 : keytim=2
	  If charHealth(char)=charNewHealth(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=2 And keytim=0
	  If charPop(char)<charNewPop(char) Then charPop(char)=charPop(char)+1 : PlaySound sMenuBrowse : keytim=10
	  If charPop(char)>charNewPop(char) Then charPop(char)=charPop(char)-1 : PlaySound sMenuBrowse : keytim=10
	  If charPop(char)=charNewPop(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=3 And keytim=0
	  If charStr(char)<charNewStr(char) Then charStr(char)=charStr(char)+1 : PlaySound sMenuBrowse : keytim=10
	  If charStr(char)>charNewStr(char) Then charStr(char)=charStr(char)-1 : PlaySound sMenuBrowse : keytim=10
	  If charStr(char)=charNewStr(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=4 And keytim=0
	  If charSkl(char)<charNewSkl(char) Then charSkl(char)=charSkl(char)+1 : PlaySound sMenuBrowse : keytim=10
	  If charSkl(char)>charNewSkl(char) Then charSkl(char)=charSkl(char)-1 : PlaySound sMenuBrowse : keytim=10
	  If charSkl(char)=charNewSkl(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=5 And keytim=0
	  If charAgl(char)<charNewAgl(char) Then charAgl(char)=charAgl(char)+1 : PlaySound sMenuBrowse : keytim=10
	  If charAgl(char)>charNewAgl(char) Then charAgl(char)=charAgl(char)-1 : PlaySound sMenuBrowse : keytim=10
	  If charAgl(char)=charNewAgl(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=6 And keytim=0
	  If charStam(char)<charNewStam(char) Then charStam(char)=charStam(char)+1 : PlaySound sMenuBrowse : keytim=10
	  If charStam(char)>charNewStam(char) Then charStam(char)=charStam(char)-1 : PlaySound sMenuBrowse : keytim=10
	  If charStam(char)=charNewStam(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=7 And keytim=0
	  If charTough(char)<charNewTough(char) Then charTough(char)=charTough(char)+1 : PlaySound sMenuBrowse : keytim=10
	  If charTough(char)>charNewTough(char) Then charTough(char)=charTough(char)-1 : PlaySound sMenuBrowse : keytim=10
	  If charTough(char)=charNewTough(char) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuSelect
	 EndIf
	 If foc=8 And keytim=0
	  If charRep(char)<charNewRep(char) Then charRep(char)=charRep(char)+1 : PlaySound sMenuBrowse : keytim=10
	  If charRep(char)>charNewRep(char) Then charRep(char)=charRep(char)-1 : PlaySound sMenuBrowse : keytim=10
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
 If charNewTough(char)>99 Then charNewTough(char)=99
 If charNewTough(char)<1 Then charNewTough(char)=1
 If charNewRep(char)>99 Then charNewRep(char)=99
 If charNewRep(char)<1 Then charNewRep(char)=1
 ;glass ceiling
 If charNewPop(char)>charOldPop(char) And gamSchedule(slot,GetDate())=<2
  If charNewPop(char)>fedPop(fed)+5 And fedPop(fed)=>50 Then charNewPop(char)=charOldPop(char)
  If charNewPop(char)>50 And fedPop(fed)<50 Then charNewPop(char)=charOldPop(char)
 EndIf
End Function

;*******************************************************************************************

;////////////////////// 25. WORLD NEWS /////////////////////////////
Function WorldNews()
;reset events
no_events=0 : eVariable=0
For count=1 To 100
 eEvent(count)=0 : eChar(count)=0 : eFoc(count)=9
Next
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
 charNewTough(char)=charTough(char)
 charNewRep(char)=charRep(char)
 ;PERSONAL events (1 - 49)
 If char=gamChar(slot)
  ;urgent
  If fed<>7 And gamContract(slot)=1 Then AddEvent(char,1) ;contract about to expire
  If fed<>7 And gamContract(slot)=0 Then AddEvent(char,2) ;contract expired
  If charInjured(char)=0 And charOldInjured(char)>0 Then AddEvent(char,3) ;back from injury 
  If gamMonth(slot)=1 And gamWeek(slot)=1 And charAge(char)=optOldAge Then AddEvent(char,5) ;reached physical peak
  If gamTraining(slot)>0 And charAge(char)=>optOldAge Then AddEvent(char,6) ;too old to train
  ;financial warnings
  expLife=gamSalary(slot)/5
  If expLife<50 Then expLife=50
  expMan=0 : expWeap=0 : expGym=gymCost(gamGym(slot))
  If gamClauseTrain(slot)=1 Then expGym=expGym/2
  If gamClauseTrain(slot)=2 Then expGym=0
  If charManager(char)>0 
   expMan=gamSalary(slot)/2
   If expMan<50 Then expMan=50
   If gamRole(slot)=2 And charManager(char)=charFriend(char) Then expMan=0
  EndIf
  If charWeapon(char)>0 And gamClauseImage(slot)=1 Then expWeap=weapCost(charWeapon(char))
  If expGym>0 And gamBank(slot)<expGym And gamGym(slot)>1 Then AddEvent(char,4) ;training cancelled
  If expMan>0 And (gamBank(slot)<expMan Or gamSalary(slot)=0) And charManager(char)>0 Then AddEvent(char,7) ;manager cancelled
  If expWeap>0 And charWeapon(char)>0 And gamBank(slot)<expWeap Then AddEvent(char,8) ;weapon cancelled
  If expGym>0 And (expLife+expGym)=>gamSalary(slot) Then AddEvent(char,9) ;making losses on training
  If expMan>0 And (expLife+expMan)=>gamSalary(slot) Then AddEvent(char,10) ;making losses on manager
  If expWeap>0 And (expLife+expWeap)=>gamSalary(slot) Then AddEvent(char,11) ;making losses on gimmick
  If expGym>0 Or expMan>0 Or expWeap>0
   If charEvent(char)<9 And (expLife+expGym+expMan+expWeap)=>gamSalary(slot) Then AddEvent(char,12) ;lifestyle too expensive
  EndIf
  If fed=7 And gamBank(slot)=<100 Then AddEvent(char,13) ;low finances!
  If gamWeek(slot)=1 And gamMonth(slot)=1 Then AddEvent(char,14) ;new year
  ;random
  randy=Rnd(0,15)
  If randy=0 And charInjured(char)=0 And gamTraining(slot)>0 Then AddEvent(char,20) ;training injury
  randy=Rnd(0,charTough(char)*2)
  If randy=0 And charHealth(char)>0 Then AddEvent(char,21) ;illness
  If gamClauseHealth(slot)=0 Then randy=Rnd(0,20) Else randy=Rnd(0,50)
  If randy=0 And charInjured(char)>1 Then AddEvent(char,22) ;injury gets worse
  If gamClauseHealth(slot)>0 Then randy=Rnd(0,20) Else randy=Rnd(0,50)
  If randy=0 And charInjured(char)>2 Then AddEvent(char,23) ;injury gets better
  If gamVariable(slot)=2 Then randy=Rnd(0,1) Else randy=Rnd(0,100)
  If randy=0 And (charAge(char)<21 Or gamVariable(slot)=2) And charHeight(char)<35 Then AddEvent(char,24) ;growth
  If GetGender(char)=0
   If gamTraining(slot)=3 Or gamTraining(slot)=4 Then randy=Rnd(0,30) Else randy=Rnd(0,100)
   If randy=0 And GetGender(char)<>1 And charModel(char,1)>1 And gamVariable(slot)<>2 Then AddEvent(char,25) ;lose weight
   If gamTraining(slot)=<1 Then randy=Rnd(0,30) Else randy=Rnd(0,100)
   If gamVariable(slot)=2 Then randy=Rnd(0,1)
   If randy=0 And GetGender(char)<>1 And charModel(char,1)<>6 Then AddEvent(char,26) ;gain weight
  EndIf
  If gamNewContract(slot)=1 Then randy=Rnd(0,1) Else randy=Rnd(0,30)
  If randy=0 And gamClauseImage(slot)=0 Then AddEvent(char,27) ;new name
  randy=Rnd(0,30)
  If (randy=0 Or gamNewContract(slot)=1) And gamClauseImage(slot)=0 Then AddEvent(char,28) ;new name
  randy=Rnd(0,30)
  If (randy=0 Or gamNewContract(slot)=1) And gamClauseImage(slot)=0 Then AddEvent(char,29) ;new costume
  randy=Rnd(0,75)
  If randy=0 And charHealth(char)<150 Then AddEvent(char,30) ;feeling good!
  randy=Rnd(0,180)
  If randy=0 And fed=<6 Then AddEvent(char,31) ;criticised in press
  If randy=1 And fed=<6 Then AddEvent(char,32) ;praised in press
  randy=Rnd(0,180)
  If randy=0 And char<>fedChampWorld(fed) And fedChampWorld(fed)>0 Then AddEvent(char,33) ;criticised by champ
  If randy=1 And char<>fedChampWorld(fed) And fedChampWorld(fed)>0 Then AddEvent(char,34) ;praised by champ
  female=0
  For count=1 To fedSize(fed)
   If GetGender(fedRoster(fed,count))=1 Then female=1
  Next
  randy=Rnd(0,(5+charRep(char))*2)
  If randy=0 And female=1 And GetGender(char)<>1 And fed=<6 Then AddEvent(char,35) ;abuse accusations!
  dater=GetDate()-1
  If dater<1 Then dater=48
  randy=Rnd(0,3)
  If randy=0 And gamSchedule(slot,dater)=<0 Then AddEvent(char,36) ;popularity wanes with absence 
  randy=Rnd(0,4)
  If randy=0 And gamVariable(slot)=2 Then AddEvent(char,37) ;steroid scandal
  randy=Rnd(0,2)
  If randy=0 And gamVariable(slot)=9 And charHealth(char)>0 Then AddEvent(char,38) ;withdrawal symptoms
  randy=Rnd(0,30)
  If randy=0 And charFriend(char)>0 
   If charPop(charFriend(char))<charPop(char) Then AddEvent(char,39) ;friend damages Pop
   If charPop(charFriend(char))>charPop(char) Then AddEvent(char,40) ;friend boosts Pop
  EndIf
 EndIf
 ;UNIVERSAL events (50 - 99)
 ;urgent
 If fedChampWorld(fed)=char And charInjured(char)>4 Then AddEvent(char,50) ;stripped of world title
 If fedChampInter(fed)=char And charInjured(char)>4 Then AddEvent(char,51) ;stripped of inter title
 If (fedChampTag1(fed)=char Or fedChampTag2(fed)=char) And charInjured(char)>4 Then AddEvent(char,52) ;stripped of tag title
 If char<>gamChar(slot) And fed=charFed(gamChar(slot)) And charInjured(char)=0 And charOldInjured(char)>0 Then AddEvent(char,53) ;back from injury 
 ;random
 If char<>gamChar(slot)
  randy=Rnd(0,(charTough(char)+charRep(guy))*6)
  If randy=<1 And charInjured(char)=0 And fed=charFed(gamChar(slot)) Then AddEvent(char,70) ;small injury
  If randy=2 And charInjured(char)=0 And fed=charFed(gamChar(slot)) Then AddEvent(char,71) ;serious injury
  randy=Rnd(0,15000)
  If randy=0 And charInjured(char)=0 Then AddEvent(char,72) ;crippling injury
  If randy=1 And charInjured(char)=0 And fedSize(fed)>3 And fedSize(9)<55 Then AddEvent(char,73) ;fatal injury
  randy=Rnd(0,75*(100-charAge(char)))
  If randy=0 And charAge(char)>30 And fedSize(fed)>3 And fedSize(9)<55 Then AddEvent(char,74) ;natural death
  randy=Rnd(0,8000)
  If randy=0 And fedSize(fed)>3 And fedSize(9)<55 Then AddEvent(char,75) ;suicide
  If fed=7 Then randy=Rnd(0,(100-GetValue(char))*4) Else randy=Rnd(0,250)
  If randy=0 And fedSize(fed)>10 And TitleHolder(char)=0 Then AddEvent(char,76) ;traded
  randy=Rnd(0,GetValue(char)*45)
  If randy=0 And fedSize(fed)>3 And fedSize(8)<55 And charAge(char)>30 Then AddEvent(char,77) ;retired
  randy=Rnd(0,200)
  If randy=0 And charFriend(char)<>gamChar(slot) And fed=charFed(gamChar(slot)) Then AddEvent(char,78) ;make friends
  If randy=1 And charEnemy(char)<>gamChar(slot) And fed=charFed(gamChar(slot)) Then AddEvent(char,79) ;make enemies
  randy=Rnd(0,200)
  If randy=0 And charHeel(char)=0 And fed=charFed(gamChar(slot)) Then AddEvent(char,80) ;turn heel
  If randy=1 And charHeel(char)=1 And fed=charFed(gamChar(slot)) Then AddEvent(char,81) ;turn face
 EndIf
 ;final check
 CheckNewLimits(char)
Next
;SCAN FED FOR NEWS (100+)
randy=Rnd(0,200)
If randy=0 And fedSize(8)>3 Then AddEvent(0,122) ;bring wrestler out of retirement
randy=Rnd(0,200)
If randy=0 Or fedBooker(fed)=0 Then AddEvent(0,100) ;get new booker
If fed=<6
 randy=Rnd(0,2000)
 If randy=0 Then AddEvent(0,118) ;new name by choice
 If randy=1 Then AddEvent(0,119) ;new name by force
 randy=Rnd(0,GetRating(fedChampWorld(fed))*4)
 If (randy=0 Or fedChampWorld(fed)=0) And fedChampWorld(fed)<>gamChar(slot) Then AddEvent(0,101) ;get new world champ
 randy=Rnd(0,GetRating(fedChampInter(fed))*4)
 If (randy=0 Or fedChampInter(fed)=0) And fedChampInter(fed)<>gamChar(slot) Then AddEvent(0,102) ;get inter champ
 randy=Rnd(0,(GetRating(fedChampTag1(fed))+GetRating(fedChampTag2(fed)))*2)
 If (randy=0 Or fedChampTag1(fed)=0 Or fedChampTag2(fed)=0) And fedChampTag1(fed)<>gamChar(slot) And fedChampTag2(fed)<>gamChar(slot) 
  AddEvent(0,103) ;get new tag champs
 EndIf 
 dater=GetDate()+1
 If dater>48 Then dater=1
 If fed=charFed(gamChar(slot)) 
  randy=Rnd(0,1200)
  If randy=<2 Then AddEvent(gamChar(slot),123) ;grappling move ban
  If randy=3 Then AddEvent(gamChar(slot),124) ;head submission ban
  If randy=4 Then AddEvent(gamChar(slot),125) ;leg submission ban 
  If randy=5 Then AddEvent(gamChar(slot),126) ;aerial move ban 
  randy=Rnd(0,20)
  If (randy=0 Or KeyDown(46)) And GetDate()<45 Then AddEvent(0,107) ;set charity event
  If (randy=1 Or KeyDown(23)) And GetDate()<45 Then AddEvent(0,108) ;set inter event
  If charInjured(gamChar(slot))=0 And gamSchedule(slot,GetDate())=>5 Then AddEvent(gamChar(slot),109) ;inter event tonight!
  randy=Rnd(0,fedPop(fed))
  If randy=<1 And gamSchedule(slot,GetDate())>0Then AddEvent(0,111) ;TV network pulls show
  randy=Rnd(0,115-fedPop(fed))
  If randy=0 And gamSchedule(slot,GetDate()+1)=1 Then AddEvent(0,112) ;extra PPVs!
  If charInjured(gamChar(slot))=0 And gamSchedule(slot,dater)=2 Then AddEvent(0,104) ;ppv next week
  If charInjured(gamChar(slot))=0 And gamSchedule(slot,GetDate())=2 Then AddEvent(0,105) ;ppv tonight
  randy=Rnd(0,(5+fedRep(fed))*2)
  If randy=0 Then AddEvent(gamChar(slot),114) ;fed involved in scandal
  If randy=1 And gamSchedule(slot,GetDate())>0 Then AddEvent(0,127) ;items banned!
  randy=Rnd(0,300)
  If randy=0 And gamSchedule(slot,GetDate())>0 Then AddEvent(0,128) ;items didn't arrive!
 EndIf
 randy=Rnd(0,400)
 If randy=0 Then AddEvent(0,115) ;fed deteriorates
 If randy=1 Then AddEvent(0,116) ;fed improves
 If randy=2 Then AddEvent(0,121) ;fed's rep improves  
 randy=Rnd(0,250-fedPop(fed))
 If randy=0 Then AddEvent(0,117) ;fed gets a game!
EndIf
;school specific
randy=Rnd(0,fedPop(fed))
If randy=<1 And gamSchedule(slot,GetDate())>0 And fed=charFed(gamChar(slot)) Then AddEvent(0,110) ;show/training cancelled
randy=Rnd(0,15)
If (randy=0 Or KeyDown(57)) And gamSchedule(slot,GetDate())>0 And fed=7 And fed=charFed(gamChar(slot)) 
 AddEvent(0,120) ;guest speaker
EndIf
If fed=7 And fed=charFed(gamChar(slot)) And charInjured(gamChar(slot))=0 And gamSchedule(slot,GetDate())=2 
 AddEvent(0,106) ;school show tonight
EndIf
If fedRep(fed)<50 And fedOldRep(fed)=>50 Then AddEvent(0,129) ;dipped into hardcore
If fedRep(fed)=>50 And fedOldRep(fed)<50 Then AddEvent(0,130) ;risen out of hardcore
fedOldLeader=fedLeader
If fed=<6 And fed<>fedLeader And fedPop(fed)>fedPop(fedLeader) Then AddEvent(0,113) ;new leader
;check fed limits
If fedPop(fed)<1 Then fedPop(fed)=1
If fedPop(fed)>99 Then fedPop(fed)=99
If fedRep(fed)<1 Then fedRep(fed)=1
If fedRep(fed)>99 Then fedRep(fed)=99
;fps
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
keytim=0 : go=0 : gotim=0 : foc=eFoc(1) : cyc=1
If no_events=0 Then AddEvent(0,-1) : foc=9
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
	 AlterStats(eChar(cyc))
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) Or KeyDown(keyEscape)
	  If keytim=0
	   If foc=9 Then cyc=cyc+1 : foc=eFoc(cyc) : keytim=10 : PlaySound sMenuBrowse : gotim=0
	   If cyc>no_events Then cyc=no_events : foc=9 : go=1
	  Else
	   If foc<9 Then keytim=keytim-8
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
If eEvent(cyc)=33 Or eEvent(cyc)=34 Then DrawImage charPhoto(fedChampWorld(fed)),360,316
If eEvent(cyc)=117 Then DrawImage charPhoto(13),350,315
;EVENTS
If foc=9 And gotim=>10
 g=GetGender(eChar(cyc))
 SetFont font2b
 Color 255,255,255
 If eEvent(cyc)=-1
  Text 400,485,fedName$(fed)+" have nothing to report...",1,1
 EndIf
 If eEvent(cyc)=1
  Text 400,470,"Your contract is due to expire next week. Consider that",1,1
  Text 400,505,"this could be your last night with "+fedName(fed)+"...",1,1
 EndIf
 If eEvent(cyc)=2
  Text 400,470,"Your contract with "+fedName(fed)+" has expired.",1,1
  Text 400,505,"There'll be a meeting later to discuss your future...",1,1
 EndIf
 If eEvent(cyc)=3
  Text 400,470,"You've been cleared to wrestle following your injury.",1,1
  Text 400,505,"Take it easy until you shake off the ring rust though...",1,1
 EndIf
 If eEvent(cyc)=4
  Text 400,470,"Your training regime has been downgraded because",1,1
  Text 400,505,"you cannot afford to pay the gym...",1,1
 EndIf
 If eEvent(cyc)=5
  Text 400,470,"At the age of "+charAge(eChar(cyc))+" you have reached your physical peak.",1,1
  Text 400,505,"It's all downhill from here - so take care of yourself!",1,1
 EndIf
 If eEvent(cyc)=6
  Text 400,470,"At the age of "+charAge(eChar(cyc))+" your training regime is futile.",1,1
  Text 400,505,"Your body isn't going to get any better than it is now...",1,1
 EndIf 
 If eEvent(cyc)=7
  Text 400,470,"Your poor financial situation has forced you",1,1
  Text 400,505,"to part ways with your manager...",1,1
 EndIf
 If eEvent(cyc)=8
  Text 400,470,"You can no longer afford to have a weapon",1,1
  Text 400,505,"as part of your gimmick...",1,1
 EndIf
 If eEvent(cyc)=9
  Text 400,470,"You're spending more on training each week than you",1,1
  Text 400,505,"actually earn! Keep an eye on your bank balance...",1,1
 EndIf
 If eEvent(cyc)=10
  Text 400,470,"Your manager is pushing your outgoings ahead of",1,1
  Text 400,505,"your income! Keep an eye on your bank balance...",1,1
 EndIf
 If eEvent(cyc)=11
  Text 400,470,"You're spending more on weapons each week than you",1,1
  Text 400,505,"actually earn! Keep an eye on your bank balance...",1,1
 EndIf
 If eEvent(cyc)=12
  Text 400,470,"You seem to be splashing out on luxuries that you",1,1
  Text 400,505,"can ill afford! Consider cutting back...",1,1
 EndIf
 If eEvent(cyc)=13
  Text 400,455,"Your financial situation is cause for concern!",1,1
  Text 400,490,"If you can't afford to attend training then your",1,1
  Text 400,525,"wrestling career may come to an abrupt end...",1,1
 EndIf
 If eEvent(cyc)=14
  Text 400,485,"A new year is upon us! You are now "+charAge(eChar(cyc))+" years old...",1,1
 EndIf
 If eEvent(cyc)=20
  Text 400,470,"You sustained an injury during today's training session.",1,1
  Text 400,505,"You won't be able to wrestle for "+charInjured(eChar(cyc))+" weeks...",1,1
 EndIf 
 If eEvent(cyc)=21
  Text 400,470,"You seem to be suffering from some sort of illness.",1,1
  Text 400,505,"Naturally, your health has plummeted as a result...",1,1
 EndIf  
 If eEvent(cyc)=22
  Text 400,470,"Your injury has taken an unexpected turn for the worse.",1,1
  Text 400,505,"As a result, you won't be back for "+charInjured(eChar(cyc))+" weeks...",1,1
 EndIf 
 If eEvent(cyc)=23
  Text 400,470,"Your injury isn't as bad as first feared!",1,1
  Text 400,505,"You should be back in just "+charInjured(eChar(cyc))+" weeks...",1,1
 EndIf 
 If eEvent(cyc)=24
  Text 400,485,"You've grown an inch, now standing at "+GetHeight$(charHeight(eChar(cyc)))+"...",1,1
 EndIf 
 If eEvent(cyc)=25
  Text 400,470,"You seem to have lost weight!",1,1
  Text 400,505,"You've lost a little strength, but you're generally fitter...",1,1
 EndIf 
 If eEvent(cyc)=26
  Text 400,470,"You seem to have gained weight!",1,1
  Text 400,505,"You might be stronger, but your fitness is suffering...",1,1
 EndIf 
 If eEvent(cyc)=27
  Text 400,470,"Since "+fedShort$(fed)+" own the rights to your image, they have",1,1
  Text 400,505,"decided that your new name will be '"+charName$(eChar(cyc))+"'...",1,1
 EndIf 
 If eEvent(cyc)=28
  Text 400,470,"In accordance with your contract, "+fedShort$(fed)+" have taken",1,1
  Text 400,505,"the liberty of assigning you a new entrance theme...",1,1
 EndIf 
 If eEvent(cyc)=29
  Text 400,455,"You have been assigned a whole new costume!",1,1
  Text 400,490,"Please visit the gimmick department as soon as possible",1,1
  Text 400,525,"to change into the outfit and have your photo updated...",1,1
 EndIf 
 If eEvent(cyc)=30
  Text 400,470,"For some reason you feel great today!",1,1
  Text 400,505,"You're in perfect health and full of energy...",1,1
 EndIf 
 If eEvent(cyc)=31
  Text 400,455,"Your wrestling abilities and choice of gimmick have",1,1
  Text 400,490,"been heavily criticized in the press?! The negative",1,1
  Text 400,525,"publicity may tarnish the public's view of you...",1,1
 EndIf 
 If eEvent(cyc)=32
  Text 400,455,"Wrestling journalists are united in their praise",1,1
  Text 400,490,"of your work! The good exposure should give your",1,1
  Text 400,525,"popularity and market value a decent boost...",1,1
 EndIf
 If eEvent(cyc)=33
  Text 400,455,charName$(fedChampWorld(fed))+" has been criticizing your",1,1
  Text 400,490,"work to anybody that will listen! Unfortunately, being",1,1
  Text 400,525,"the World champion, his views are very influential...",1,1
 EndIf 
 If eEvent(cyc)=34
  Text 400,455,charName$(fedChampWorld(fed))+" speaks very highly of you",1,1
  Text 400,490,"in most booking meetings! Being the World champion,",1,1
  Text 400,525,"his approval could do wonders for your popularity...",1,1
 EndIf 
 If eEvent(cyc)=35
  ChannelPitch chSong,40000
  Text 400,455,"A female employee has accused you of sexual abuse!",1,1
  Text 400,490,"The allegations have destroyed your reputation, and",1,1
  Text 400,525,"you've been pulled from TV until things die down...",1,1
 EndIf 
 If eEvent(cyc)=36
  Text 400,470,"The lack of exposure during your time off",1,1
  Text 400,505,"has caused your popularity to wane...",1,1
 EndIf
 If eEvent(cyc)=37
  Text 400,455,"Your steroid abuse has been exposed!",1,1
  Text 400,490,"Not only has your reputation been tarnished, but",1,1
  Text 400,525,"you've also been pulled from forthcoming shows...",1,1
 EndIf
 If eEvent(cyc)=38
  Text 400,470,"Your use of pain killers has made you chemically",1,1
  Text 400,505,"dependant! You feel terrible without a regular fix...",1,1
 EndIf
 If eEvent(cyc)=39
  Text 400,470,"Your affiliation with "+charName$(charFriend(eChar(cyc)))+" seems",1,1
  Text 400,505,"to be tainting your popularity...",1,1
 EndIf
 If eEvent(cyc)=40
  Text 400,470,"Your affiliation with "+charName$(charFriend(eChar(cyc)))+" seems",1,1
  Text 400,505,"to be raising your profile!",1,1
 EndIf
 ;universal events
 If eEvent(cyc)=50
  Text 400,470,charName$(eChar(cyc))+" has been stripped of the",1,1
  Text 400,505,fedShort$(fed)+" World championship due to injury...",1,1
 EndIf
 If eEvent(cyc)=51
  Text 400,470,charName$(eChar(cyc))+" has been stripped of the",1,1
  Text 400,505,fedShort$(fed)+" Inter championship due to injury...",1,1
 EndIf
 If eEvent(cyc)=52
  Text 400,470,charName$(eChar(cyc))+"'s team have been stripped of the",1,1
  Text 400,505,fedShort$(fed)+" Tag championships due to injury...",1,1
 EndIf 
 If eEvent(cyc)=53
  Text 400,485,charName$(eChar(cyc))+" has returned from injury...",1,1
 EndIf
 If eEvent(cyc)=70
  Text 400,470,charName$(eChar(cyc))+" sustained an injury in a recent match.",1,1
  Text 400,505,He$(g)+"'ll be out of action for "+charInjured(eChar(cyc))+" weeks...",1,1
 EndIf
 If eEvent(cyc)=71
  Text 400,455,charName$(eChar(cyc))+" sustained a serious injury in a recent",1,1
  Text 400,490,"match. "+He$(g)+"'ll be out of the ring for the next "+charInjured(eChar(cyc))+" weeks.",1,1
  Text 400,525,"Even then, "+Lower$(He$(g))+" may be a shadow of "+Lower$(His$(g))+" former self...",1,1
 EndIf
 If eEvent(cyc)=72
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" sustained an extremely serious injury in a recent",1,1
  Text 400,490,"match. "+He$(g)+" was rushed to hospital, where doctors fear he may be",1,1
  Text 400,525,"paralysed. "+His$(g)+" wrestling career is almost certainly over...",1,1
 EndIf
 If eEvent(cyc)=73
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" sustained an extremely serious injury in a recent",1,1
  Text 400,490,"match. Medics did their best, but were not able to resuscitate "+Lower$(Him$(g))+".",1,1
  Text 400,525,charName$(eChar(cyc))+" has died as a result of his injuries. "+He$(g)+" was "+charAge(eChar(cyc))+"...",1,1
 EndIf
 If eEvent(cyc)=74
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" was found dead in "+Lower$(His$(g))+" hotel room last night.",1,1
  Text 400,490,"At the age of "+charAge(eChar(cyc))+", "+Lower$(He$(g))+" reportedly died of a heart attack.",1,1
  Text 400,525,He$(g)+"'ll be missed by "+fedShort$(fed)+" and the whole wrestling world...",1,1
 EndIf
 If eEvent(cyc)=75
  ChannelPitch chSong,40000
  Text 400,455,charName$(eChar(cyc))+" was found dead in "+Lower$(His$(g))+" hotel room last night.",1,1
  Text 400,490,"The troubled star is thought to have committed suicide. "+He$(g)+" was "+charAge(eChar(cyc))+".",1,1
  Text 400,525,He$(g)+"'ll be missed by "+fedShort$(fed)+" and the whole wrestling world...",1,1
 EndIf
 If eEvent(cyc)=76 And charFed(eChar(cyc))<>7
  Text 400,470,charName$(eChar(cyc))+" has left "+fedName$(fed),1,1
  Text 400,505,"to pursue a career at "+fedName$(charFed(eChar(cyc)))+"...",1,1
 EndIf
 If eEvent(cyc)=76 And charFed(eChar(cyc))=7
  Text 400,470,charName$(eChar(cyc))+" has been released from",1,1
  Text 400,505,fedName$(fed)+"...",1,1
 EndIf
 If eEvent(cyc)=77
  Text 400,470,"At the age of "+charAge(eChar(cyc))+", "+charName$(eChar(cyc))+" has retired from the",1,1
  Text 400,505,"wrestling business to pursue a career in Hollywood...",1,1
 EndIf
 If eEvent(cyc)=78
  Text 400,470,charName$(eChar(cyc))+" has become good friends",1,1
  Text 400,505,"with "+charName$(charFriend(eChar(cyc)))+"...",1,1
 EndIf
 If eEvent(cyc)=79
  Text 400,470,charName$(eChar(cyc))+" and "+charName$(charEnemy(eChar(cyc))),1,1
  Text 400,505,"have developed a heated rivalry...",1,1
 EndIf
 If eEvent(cyc)=80 Then Text 400,485,charName$(eChar(cyc))+" has turned Heel...",1,1
 If eEvent(cyc)=81 Then Text 400,485,charName$(eChar(cyc))+" has turned Face...",1,1 
 ;fed events
 If eEvent(cyc)=100
  Text 400,470,charName$(fedBooker(fed))+" is the new booker of",1,1
  Text 400,505,fedName$(fed)+"...",1,1
 EndIf
 If eEvent(cyc)=101
  Text 400,470,charName$(fedChampWorld(fed))+" is the new World champion",1,1
  Text 400,505,"of "+fedName$(fed)+"...",1,1
 EndIf
 If eEvent(cyc)=102
  Text 400,470,charName$(fedChampInter(fed))+" is the new Inter champion",1,1
  Text 400,505,"of "+fedName$(fed)+"...",1,1
 EndIf
 If eEvent(cyc)=103
  Text 400,470,charName$(fedChampTag1(fed))+" & "+charName$(fedChampTag2(fed))+" are the new",1,1
  Text 400,505,"Tag champions of "+fedName$(fed)+"...",1,1
 EndIf 
 If eEvent(cyc)=104
  Text 400,470,"Remember we're live on Pay-Per-View next week!",1,1
  Text 400,505,"Take it easy tonight so that you're fit for the show...",1,1
 EndIf 
 If eEvent(cyc)=105
  Text 400,470,"We're live on Pay-Per-View tonight. Make sure you",1,1
  Text 400,505,"earn your cash bonus by putting on a great show!",1,1
 EndIf
 If eEvent(cyc)=106
  Text 400,470,"Tonight's a big night for the school - we're staging a small",1,1
  Text 400,505,"show for the locals! Make sure you do yourself proud...",1,1
 EndIf 
 If eEvent(cyc)=107
  Text 400,470,"The industry will be staging a special charity event in",1,1
  Text 400,505,"a few weeks time. Make sure you're ready to take part!",1,1
 EndIf
 If eEvent(cyc)=108
  Text 400,455,fedName$(charFed(eChar(cyc)))+" have challenged us to",1,1
  Text 400,490,"an inter-promotional contest in a few weeks time!",1,1
  Text 400,525,"Make sure you're ready to take part...",1,1
 EndIf
 subEvent=0 : fedder=gamSchedule(slot,GetDate())-4
 If fedChampTag1(fed)=gamChar(slot) Or fedChampTag2(fed)=gamChar(slot) Then subEvent=1 
 If fedChampInter(fed)=gamChar(slot) Then subEvent=2
 If fedChampWorld(fed)=gamChar(slot) Then subEvent=3
 If eEvent(cyc)=109 And subEvent=0
  Text 400,455,"Our battle with "+fedName$(fedder)+" takes",1,1
  Text 400,490,"place tonight! Although you're not one of our leading",1,1
  Text 400,525,"stars, you will have a match on the undercard...",1,1
 EndIf 
 If eEvent(cyc)=109 And subEvent=1
  Text 400,455,"Our battle with "+fedName$(fedder)+" takes",1,1
  Text 400,490,"place tonight! As a Tag champion, your team will face",1,1
  Text 400,525,"their champions. Prove that we have the best team!",1,1
 EndIf 
 If eEvent(cyc)=109 And subEvent=2
  Text 400,455,"Our battle with "+fedName$(fedder)+" takes",1,1
  Text 400,490,"place tonight! As our Inter champion, you must compete",1,1
  Text 400,525,"against theirs. Show them who's the best!",1,1
 EndIf  
 If eEvent(cyc)=109 And subEvent=3
  Text 400,455,"Our battle with "+fedName$(fedder)+" takes",1,1
  Text 400,490,"place tonight! As our World champion, you're flying",1,1
  Text 400,525,"the flag for us in the Main Event showdown...",1,1
 EndIf  
 If eEvent(cyc)=110 And fed<>7
  Text 400,470,"Tonight's show has been cancelled due to",1,1
  Text 400,505,"poor ticket sales and other technicalities...",1,1
 EndIf
 If eEvent(cyc)=110 And fed=7
  Text 400,470,charName$(fedBooker(7))+" has cancelled tonight's",1,1
  Text 400,505,"training session as he is busy with other things...",1,1
 EndIf
 If eEvent(cyc)=111
  Text 400,470,fedName$(fed)+" has been pulled from",1,1
  Text 400,505,"the TV network's schedule until next month...",1,1
  ChannelPitch chSong,40000
 EndIf
 If eEvent(cyc)=112
  Text 400,455,"Due to popular demand, "+fedName$(fed),1,1
  Text 400,490,"will be embarking on a special tour over the coming",1,1
  Text 400,525,"weeks - featuring several extra PPV events!",1,1
 EndIf
 If eEvent(cyc)=113
  fedName$(0)="everybody"
  Text 400,470,fedName$(fed)+" have overtaken "+fedName$(fedOldLeader),1,1
  Text 400,505,"as the number one wrestling show in the world!",1,1
 EndIf
 If eEvent(cyc)=114
  Text 400,455,fedName$(fed)+" has been blamed for a",1,1
  Text 400,490,"copycat incident! The scandal has destroyed the",1,1
  Text 400,525,"company's reputation - and that of its wrestlers...",1,1
  ChannelPitch chSong,40000
 EndIf
 If eEvent(cyc)=115
  Text 400,470,fedName$(fed)+" seems to have lost its way.",1,1
  Text 400,505,"The show is rapidly losing fans...",1,1
 EndIf
 If eEvent(cyc)=116
  Text 400,455,fedName$(fed)+"'s product seems to have",1,1
  Text 400,490,"captured the public's imagination! The show is",1,1
  Text 400,525,"delivering higher ratings than usual...",1,1
 EndIf
 If eEvent(cyc)=117
  Text 400,455,"MDickie has been hired to produce a game for",1,1
  Text 400,490,fedName$(fed)+"! Naturally, the project has",1,1
  Text 400,525,"brought fame and fortune to the company...",1,1
 EndIf
 If eEvent(cyc)=118
  Text 400,470,charName$(fedBooker(fed))+" has decided to change the",1,1
  Text 400,505,"name of this company to '"+fedName$(fed)+"'!",1,1
 EndIf
 If eEvent(cyc)=119
  Text 400,455,"A legal dispute has forced "+charName$(fedBooker(fed)),1,1
  Text 400,490,"to change the name of this company! The new",1,1
  Text 400,525,"title is: '"+fedName$(fed)+"'...",1,1
 EndIf
 If eEvent(cyc)=120
  Text 400,455,fedName$(charFed(eChar(cyc)))+" have sent their World",1,1
  Text 400,490,"champion, "+charName$(eChar(cyc))+", to the school to teach",1,1
  Text 400,525,"you and the other students a few things!",1,1
 EndIf
 If eEvent(cyc)=121
  Text 400,470,charName$(fedBooker(fed))+" is taking great strides to make",1,1
  Text 400,505,fedName$(fed)+" a more respectable show...",1,1
 EndIf
 If eEvent(cyc)=122
  Text 400,470,"At the age of "+charAge(eChar(cyc))+", "+charName$(eChar(cyc))+" has come out of",1,1
  Text 400,505,"retirement to work for "+fedName$(fed)+"...",1,1
 EndIf
 If eEvent(cyc)=123
  Text 400,455,"The '"+movName$(eVariable)+"' move has been banned",1,1
  Text 400,490,"amid safety concerns! If this move was part of your",1,1
  Text 400,525,"act then you will find it has been removed...",1,1
 EndIf
 If eEvent(cyc)=124
  Text 400,455,"The '"+hsubName$(eVariable)+"' hold has been banned",1,1
  Text 400,490,"amid safety concerns! If this move was part of your",1,1
  Text 400,525,"act then you will find it has been removed...",1,1
 EndIf
 If eEvent(cyc)=125
  Text 400,455,"The '"+lsubName$(eVariable)+"' hold has been banned",1,1
  Text 400,490,"amid safety concerns! If this move was part of your",1,1
  Text 400,525,"act then you will find it has been removed...",1,1
 EndIf
 If eEvent(cyc)=126
  Text 400,455,"The '"+splashName$(eVariable)+"' move has been banned",1,1
  Text 400,490,"amid safety concerns! If this move was part of your",1,1
  Text 400,525,"act then you will find it has been removed...",1,1
 EndIf
 If eEvent(cyc)=127
  Text 400,455,fedName$(fed)+" is under close inspection",1,1
  Text 400,490,"following complaints about the show's hardcore content!",1,1
  Text 400,525,"Weapons will be banned until the heat dies down...",1,1
 EndIf 
 If eEvent(cyc)=128
  Text 400,455,"The "+fedName$(fed)+" production crew haven't",1,1
  Text 400,490,"turned up for tonight's show! Our items and weapons",1,1
  Text 400,525,"won't be available to use in tonight's matches...",1,1
 EndIf 
 If eEvent(cyc)=129
  Text 400,455,fedName$(fed)+" have developed the reputation",1,1
  Text 400,490,"of a hardcore outfit. The show now has a more relaxed",1,1
  Text 400,525,"attitude towards the use of weapons in matches...",1,1
 EndIf
 If eEvent(cyc)=130
  Text 400,455,fedName$(fed)+" have emerged as a",1,1
  Text 400,490,"respectable company. The show no longer condones",1,1
  Text 400,525,"the use of weapons in regular matches...",1,1
 EndIf
EndIf
;inst
SetFont font1
If gotim=>0 Then Outline("ENTER/ESC=Proceed"+eFoc(cyc),400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
If fed=charFed(gamChar(slot)) ;reset any one-off incidents
 gamNewContract(slot)=0 : ResetOldCostume(gamChar(slot))
 If gamVariable(slot)<20 Then gamVariable(slot)=0 ;reset meeting destinies
EndIf
fed=fed+1
If fed>7 
 SaveChars()
 SaveFeds()
 SaveProgress()
 fed=charFed(gamChar(slot)) 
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
 eFoc(no_events)=9 ;*change to 1 where stats are browsed!
 ;------------ EVENT EFFECTS -----------------
 ;PERSONAL EVENTS
 If event=3 Then gamAngle(slot,GetDate())=27 ;injury return promo
 If event=4 Then gamGym(slot)=1 : charNewRep(char)=charNewRep(char)-1 : eFoc(no_events)=8 ;training cancelled
 If event=7 Then charManager(char)=0 ;remove manager
 If event=8 Then charWeapon(char)=0 ;remove weapon
 If event=21 Or event=38 Then charNewHealth(char)=0 : eFoc(no_events)=1 ;lose all health
 If event=22 Then charInjured(char)=charInjured(char)+Rnd(1,4) ;injury gets worse
 If event=23 ;injury gets better
  charInjured(char)=charInjured(char)/2 
  dater=GetDate()
  For count=1 To 48
   If gamSchedule(slot,dater)=-1 Then gamSchedule(slot,dater)=1
   dater=dater+1
   If dater>48 Then dater=48
  Next
 EndIf
 If event=24 Then charHeight(char)=charHeight(char)+1 ;grow
 If event=25 ;lose weight
  If ModelType(charModel(char,1))=2 Then newModel=1
  If ModelType(charModel(char,1))=4 Then newModel=2
  If ModelType(charModel(char,1))=5 Then newModel=4
  If ModelType(charModel(char,1))=6 Then newModel=5
  charModel(char,1)=newModel : charModel(char,2)=newModel : charModel(char,3)=newModel  
  charNewStr(char)=charNewStr(char)-Rnd(1,10)
  charNewTough(char)=charNewTough(char)-Rnd(1,10)
  charNewAgl(char)=charNewAgl(char)+Rnd(1,5)
  charNewStam(char)=charNewStam(char)+Rnd(1,5)
  eFoc(no_events)=1 
 EndIf
 If event=26 ;gain weight
  If ModelType(charModel(char,1))=1 Then newModel=2
  If ModelType(charModel(char,1))=2 Then newModel=4
  If ModelType(charModel(char,1))=4 Then newModel=5
  If ModelType(charModel(char,1))=5 Then newModel=6
  charModel(char,1)=newModel : charModel(char,2)=newModel : charModel(char,3)=newModel  
  charNewStr(char)=charNewStr(char)+Rnd(1,10)
  charNewTough(char)=charNewTough(char)+Rnd(1,5)
  charNewAgl(char)=charNewAgl(char)-Rnd(1,10)
  charNewStam(char)=charNewStam(char)-Rnd(1,10)
  eFoc(no_events)=1 
 EndIf
 If event=27 Then charName$(char)=GetNewName$() ;new name!
 If event=28 ;new song & light 
  charTheme(char)=Rnd(1,no_themes)
  charThemePitch(char)=8000
  If charTheme(char)=1 Then charThemePitch(char)=44100
  If charTheme(char)=>35 Then charThemePitch(char)=22050
  charLight(char)=Rnd(0,no_lights)
 EndIf
 If event=29 ;new costume! 
  randy=Rnd(0,1)
  If randy=0 Then charHairStyle(char,1)=Rnd(0,no_hstyles)
  If fed=6 Then randy=Rnd(0,1) Else randy=Rnd(0,5)
  If randy=0 Then charFace(char,1)=Rnd(26,34)
  Repeat
   idol=Rnd(1,no_chars)
  Until GetRace(idol)=GetRace(char) And idol<>char
  randy=Rnd(0,1)
  If randy=0
   charHair(char,1)=charHair(idol,1)
   charHairR(char,1)=charHairR(idol,1)
   charHairG(char,1)=charHairG(idol,1)
   charHairB(char,1)=charHairB(idol,1)
  EndIf
  charBody(char,1)=charBody(idol,1)
  charBodyR(char,1)=charBodyR(idol,1)
  charBodyG(char,1)=charBodyG(idol,1)
  charBodyB(char,1)=charBodyB(idol,1)
  charArms(char,1)=charArms(idol,1)
  charArmsR(char,1)=charArmsR(idol,1)
  charArmsG(char,1)=charArmsG(idol,1)
  charArmsB(char,1)=charArmsB(idol,1)
  charLegs(char,1)=charLegs(idol,1)
  charLegsR(char,1)=charLegsR(idol,1)
  charLegsG(char,1)=charLegsG(idol,1)
  charLegsB(char,1)=charLegsB(idol,1)
  charHat(char,1)=0 : charSpecs(char,1)=0 : charWeapon(char)=0
 EndIf
 If event=30 Then charNewHealth(char)=200 : eFoc(no_events)=1 ;feeling great!
 If event=31 Or event=33 ;criticised
  charNewPop(char)=charNewPop(char)-Rnd(1,10)
  charNewRep(char)=charNewRep(char)-Rnd(0,5)
  eFoc(no_events)=1 
 EndIf
 If event=32 Or event=34 ;praised
  charNewPop(char)=charNewPop(char)+Rnd(1,10)
  charNewRep(char)=charNewRep(char)+Rnd(0,5)
  eFoc(no_events)=1 
 EndIf
 If event=35 ;accusations
  charNewPop(char)=charNewPop(char)-Rnd(1,10)
  charNewRep(char)=charNewRep(char)/2
  eFoc(no_events)=1 
 EndIf
 If event=36 Then charNewPop(char)=charNewPop(char)-1 : eFoc(no_events)=1 ;popularity wanes
 If event=37 ;steroid scandal
  charNewPop(char)=charNewPop(char)-Rnd(1,10)
  charNewRep(char)=charNewRep(char)-Rnd(1,10)
  fedPop(char)=fedPop(char)-Rnd(1,3)
  fedRep(char)=fedRep(char)-Rnd(1,3)
  eFoc(no_events)=1 
 EndIf
 If event=39 Then charNewPop(char)=charNewPop(char)-1 : eFoc(no_events)=1 ;friend damages Pop
 If event=40 Then charNewPop(char)=charNewPop(char)+1 : eFoc(no_events)=1 ;friend boost Pop
 ;UNIVERSAL EVENTS
 If event=50 Then fedChampWorld(fed)=0 ;stripped of world title
 If event=51 Then fedChampInter(fed)=0 ;stripped of inter title
 If event=52 Then fedChampTag1(fed)=0 : fedChampTag2(fed)=1 ;stripped of tag title 
 If event=20 Or event=70 ;regular injury
  charInjured(char)=Rnd(1,5)
  charHealth(char)=0 : charNewHealth(char)=0
  charNewStr(char)=charNewStr(char)-Rnd(1,10)
  charNewSkl(char)=charNewSkl(char)-Rnd(1,10)
  charNewAgl(char)=charNewAgl(char)-Rnd(1,10)
  charNewStam(char)=charNewStam(char)-Rnd(1,10)
  charNewTough(char)=charNewTough(char)-Rnd(1,10)
  If event=20 Then gamTraining(slot)=0 : gamGym(slot)=1
  eFoc(no_events)=1
 EndIf
 If event=71 ;bad injury
  charInjured(char)=Rnd(5,20)
  charHealth(char)=0 : charNewHealth(char)=0
  charNewStr(char)=charNewStr(char)-Rnd(5,20)
  charNewSkl(char)=charNewSkl(char)-Rnd(5,20)
  charNewAgl(char)=charNewAgl(char)-Rnd(5,20)
  charNewStam(char)=charNewStam(char)-Rnd(5,20)
  charNewTough(char)=charNewTough(char)-Rnd(5,20)
  eFoc(no_events)=1
 EndIf
 If event=72 ;crippled
  charInjured(char)=Rnd(5,20)
  charHealth(char)=0 : charNewHealth(char)=0
  charNewStr(char)=1 : charNewSkl(char)=1 : charNewAgl(char)=1
  charNewStam(char)=1 : charNewTough(char)=1
  charStance(char)=4 : charWalk(char)=4 : eFoc(no_events)=1
 EndIf
 If event=73 Or event=74 Or event=75 ;death
  charHealth(char)=0 : charNewHealth(char)=0
  If charFed(char)=<6 And charFed(gamChar(slot))=<6 Then gamSchedule(slot,GetDate())=3
  charInjured(char)=99 : Trade(char,fed,9)
 EndIf
 If event=76 ;traded
  Repeat
   charFed(char)=Rnd(1,8) : satisfied=1
   If charFed(char)>7 Then charFed(char)=7
   randy=Rnd(0,1)
   If randy=0 And charPop(char)<fedPop(charFed(char))-10 Then satisfied=0
   randy=Rnd(0,1)
   If randy=0 And fed<>7 And (charRep(char)<fedPop(charFed(char))-30 Or charRep(char)>fedPop(charFed(char))+30) Then satisfied=0
   If charFed(char)=fed Or fedSize(charFed(char))>50 Then satisfied=0
  Until satisfied=1
  Trade(char,fed,charFed(char))
 EndIf
 If event=77 Then Trade(char,fed,8) ;retire
 If event=78 ;make friends 
  Repeat
   satisfied=1
   newbie=fedRoster(fed,Rnd(1,fedSize(fed)))
   randy=Rnd(0,1)
   If randy=0 And charHeel(newbie)<>charHeel(char) Then satisfied=0
   If newbie=charFriend(char) Then satisfied=0
   If newbie=char Then satisfied=0
   If CharacterBusy(newbie) Then satisfied=0
  Until satisfied=1
  charFriend(char)=newbie : charHeel(char)=charHeel(newbie)
 EndIf
 If event=79 ;make enemies 
  Repeat
   satisfied=1
   newbie=fedRoster(fed,Rnd(1,fedSize(fed)))
   randy=Rnd(0,1)
   If randy=0 And charHeel(newbie)=charHeel(char) Then satisfied=0
   If newbie=charEnemy(char) Then satisfied=0
   If newbie=char Then satisfied=0
   If CharacterBusy(newbie) Then satisfied=0
  Until satisfied=1
  charEnemy(char)=newbie
  If charHeel(newbie)=1 Then charHeel(char)=0 Else charHeel(char)=1
 EndIf
 If event=80 Then charHeel(char)=1 ;turn heel
 If event=81 Then charHeel(char)=0 ;turn face
 ;FED EVENTS
 If event=100 ;new booker
  Repeat
   newbie=fedRoster(fed,Rnd(1,fedSize(fed)))
  Until newbie<>fedBooker(fed) And newbie<>gamChar(slot)
  fedBooker(fed)=newbie : eChar(no_events)=newbie
 EndIf
 If event=101 ;new world champ
  Repeat
   newbie=fedRoster(fed,Rnd(1,fedSize(fed)))
  Until newbie<>fedChampWorld(fed) And newbie<>gamChar(slot) And charInjured(newbie)=0
  fedChampWorld(fed)=newbie : eChar(no_events)=newbie
 EndIf
 If event=102 ;new inter champ
  Repeat
   newbie=fedRoster(fed,Rnd(1,fedSize(fed)))
  Until newbie<>fedChampInter(fed) And newbie<>gamChar(slot) And charInjured(newbie)=0
  fedChampInter(fed)=newbie : eChar(no_events)=newbie
 EndIf
 If event=103 ;new tag champs
  Repeat
   newbie1=fedRoster(fed,Rnd(1,fedSize(fed)))
   If charFriend(newbie1)>0 Then newbie2=charFriend(newbie1) Else newbie2=fedRoster(fed,Rnd(1,fedSize(fed)))
  Until newbie1<>newbie2 And newbie1<>gamChar(slot) And newbie2<>gamChar(slot) And charInjured(newbie1)=0 And charInjured(newbie1)=0
  fedChampTag1(fed)=newbie1 : fedChampTag2(fed)=newbie2 : eChar(no_events)=newbie1
  BecomeTeam(newbie1,newbie2)
 EndIf
 If event=107 Then gamSchedule(slot,GetDate()+3)=4 ;set charity date
 If event=108 ;set inter date
  Repeat
   fedder=Rnd(1,6)
  Until fedder<>fed
  eChar(no_events)=fedBooker(fedder)
  gamSchedule(slot,GetDate()+3)=4+fedder
  gamOpponent(slot,GetDate()+3)=0
 EndIf
 If event=110 Then gamSchedule(slot,GetDate())=0 ;show cancelled
 If event=111 Or event=35 Or event=114 Or event=37 ;multiple shows cancelled!
  dater=GetDate()
  For count=1 To 4
   gamSchedule(slot,dater)=0
   dater=dater+1
   If dater>48 Then dater=1
  Next
 EndIf
 If event=112 ;extra PPVs!
  If gamSchedule(slot,GetDate()+1)=1 Then gamSchedule(slot,GetDate()+1)=2
  If gamSchedule(slot,GetDate()+2)=1 Then gamSchedule(slot,GetDate()+2)=2
 EndIf
 If event=113 Then fedLeader=fed ;new #1
 If event=114 ;copycat scandal
  charNewPop(char)=charNewPop(char)-Rnd(0,5)
  charNewRep(char)=charNewRep(char)-Rnd(1,10)
  fedPop(fed)=fedPop(fed)-Rnd(0,5)
  fedRep(fed)=fedRep(fed)-Rnd(5,20)
  eFoc(no_events)=1 
 EndIf
 If event=115 ;fed deteriorates
  fedPop(fed)=fedPop(fed)-Rnd(1,15)
  fedRep(fed)=fedRep(fed)-Rnd(0,5)
  fedBank(fed)=fedBank(fed)/2
 EndIf
 If event=116 ;fed improves
  fedPop(fed)=fedPop(fed)+Rnd(1,15)
  fedRep(fed)=fedRep(fed)+Rnd(0,5)
  fedBank(fed)=fedBank(fed)+(fedBank(fed)/2)
 EndIf
 If event=117 ;fed gets a game!
  fedPop(fed)=fedPop(fed)+Rnd(1,6)
  fedBank(fed)=fedBank(fed)+(fedBank(fed)/2)
 EndIf
 If event=118 Or event=119 ;new name!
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
 If event=120 ;book guest speaker
  gamMatch(slot,GetDate())=12 : gamAngle(slot,GetDate())=32
  gamOpponent(slot,GetDate())=fedChampWorld(Rnd(1,6)) 
  eChar(no_events)=gamOpponent(slot,GetDate())
 EndIf
 If event=121 Then fedRep(fed)=fedRep(fed)+Rnd(1,15) ;fed improve's rep
 If event=122 ;bring wrestler out of retirement
  newbie=fedRoster(8,Rnd(3,fedSize(8)))
  eChar(no_events)=newbie
  Trade(newbie,8,fed)
 EndIf
 If event=123 ;grappling move ban
  eVariable=Rnd(6,no_moves) : gamVariable(slot)=20
  If charMovA(char)=eVariable Then charMovA(char)=5
  If charMovAUp(char)=eVariable Then charMovAUp(char)=5
  If charMovADown(char)=eVariable Then charMovADown(char)=5
  If charMovASide(char)=eVariable Then charMovASide(char)=5	
  If charMovB(char)=eVariable Then charMovB(char)=5
  If charMovBUp(char)=eVariable Then charMovBUp(char)=5
  If charMovBDown(char)=eVariable Then charMovBDown(char)=5
  If charMovBSide(char)=eVariable Then charMovBSide(char)=5
  If charMovC(char)=eVariable Then charMovC(char)=5
  If charMovCUp(char)=eVariable Then charMovCUp(char)=5
  If charMovCDown(char)=eVariable Then charMovCDown(char)=5
  If charMovCSide(char)=eVariable Then charMovCSide(char)=5
  If charMovWhip(char)=eVariable Then charMovWhip(char)=5
  If charMovX(char)=eVariable Then charMovX(char)=5
 EndIf
 If event=124 ;head move ban
  eVariable=Rnd(2,no_headsubs) : gamVariable(slot)=20
  If charHeadSubA(char)=eVariable Then charHeadSubA(char)=1
  If charHeadSubB(char)=eVariable Then charHeadSubB(char)=1
 EndIf
 If event=125 ;leg move ban
  eVariable=Rnd(1,7) : gamVariable(slot)=20
  If charLegSubA(char)=eVariable Then charLegSubA(char)=8
  If charLegSubB(char)=eVariable Then charLegSubB(char)=8
 EndIf
 If event=126 ;aerial move ban
  eVariable=Rnd(1,10) : gamVariable(slot)=20
  If charRunCrush(char)=eVariable Then charRunCrush(char)=11
  If charFlyCrush(char)=eVariable Then charFlyCrush(char)=11
 EndIf
 If event=127 Or event=128 Then gamVariable(slot)=21 ;no items
EndIf ;if room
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
 If charFace(char,1)=1 Or (charFace(char,1)=>41 And charFace(char,1)=<45) Or charFace(char,1)=55 Or charFace(char,1)=64 Or charFace(char,1)=75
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

;//////////////////////////////////////////////////////////////////////////////////////////
;////////////////////////////// MEETINGS //////////////////////////////////////

;SET UP 3D OFFICE
Function PrepareMeeting()
 ;fool proof
 If fed<1 Then fed=1 
 If fed>9 Then fed=9
 If slot<1 Then slot=1
 If slot>3 Then slot=3
 ;camera & atmos
 dummy=CreatePivot()
 camPivot=CreatePivot()
 cam=CreateCamera()
 CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
 camX#=-140 : camZ#=760 : camY#=40
 camType=1 : camFoc=1 : camSpeed#=0.5
 PositionEntity cam,camX#,camY#,camZ#
 camTemper=0 : camTempFoc=0
 AmbientLight 210,200,180
 light=CreateLight(1) 
 PositionEntity light,-95,45,700
 LightColor light,180,180,180
 If negSetting=1 Then camX#=325 : camZ#=805 : camY#=45
 camOldX#=camX# : camOldZ#=camZ# : camOldY#=camY#
 ;arena
 arena=LoadAnimMesh("world/arena/arena.3ds")
 RotateEntity arena,0,270,0
 EntityOrder arena,9
 If negTopic=26 Or negTopic=30 Or negTopic=31 
  tPicture=LoadTexture("gfx/fed8.bmp") 
 Else 
  tPicture=LoadTexture("gfx/fed"+fed+".bmp") 
 EndIf
 EntityTexture FindChild(arena,"Picture"),tPicture
 ;props
 iType(1)=1 : iType(2)=5 : iType(3)=5
 iType(4)=7 : iType(5)=7 : iType(6)=18
 If negSetting=1 Then iType(1)=17
 For cyc=1 To 6
  i(cyc)=LoadAnimMesh(iDir$(iType(cyc))+".3ds")
  If iType(cyc)=5 Then ScaleEntity i(cyc),0.35,0.35,0.35 Else ScaleEntity i(cyc),0.4,0.4,0.4
  If iType(cyc)=17 ;metal table
   EntityTexture FindChild(i(cyc),"Table01"),tMetal1
   EntityTexture FindChild(i(cyc),"Table02"),tMetal1
  EndIf
 Next
 PositionEntity i(1),-95,2.2,720 : RotateEntity i(1),0,0,0 
 PositionEntity i(2),-95,1.4,740 : RotateEntity i(2),0,0,0 
 PositionEntity i(3),-103,1.4,679 : RotateEntity i(3),0,170,0 
 PositionEntity i(4),-143,2.2,805 : RotateEntity i(4),0,180,0 
 PositionEntity i(5),-58,2.2,805 : RotateEntity i(5),0,180,0 
 PositionEntity i(6),-58,2.2,575 : RotateEntity i(6),0,0,0 
 If negSetting=1
  PositionEntity i(1),260,2.2,720 : RotateEntity i(1),0,0,0 
  PositionEntity i(2),265,1.4,702 : RotateEntity i(2),0,190,0 
 EndIf
 ;get actors
 no_plays=2 : matchRef=2 : camFoc=2
 pChar(1)=gamChar(slot) : pChar(2)=fedBooker(fed)
 If screen=24 And negTopic=1 Then no_plays=3 : pChar(3)=fedBooker(charFed(gamChar(slot)))
 If negSetting=1 ;fellow wrestler
  Repeat 
   satisfied=1
   pChar(2)=fedRoster(fed,Rnd(1,fedSize(fed)))
   If pChar(2)=pChar(1) Then satisfied=0
   If negSetting=1 
    If (negTopic=4 Or negTopic=23) And charHeel(pChar(2))<>charHeel(pChar(1)) Then satisfied=0 ;specifically similar
    If (negTopic=16 Or negTopic=17) And charHeel(pChar(2))=charHeel(pChar(1)) Then satisfied=0 ;specifically different
    If negTopic=13 And pChar(2)=charEnemy(pChar(1)) Then satisfied=0 ;block enemies from friendly topics
   EndIf
  Until satisfied=1
 EndIf
 If negSetting=1 And (negTopic=11 Or negTopic=12 Or negTopic=22 Or negTopic=35) ;specificaly friend
  If charFriend(gamChar(slot))>0 Then pChar(2)=charFriend(gamChar(slot))
 EndIf
 If negSetting=1 And (negTopic=15 Or negTopic=32 Or negTopic=33 Or negTopic=34) ;specificaly enemy
  If charEnemy(gamChar(slot))>0 Then pChar(2)=charEnemy(gamChar(slot))
 EndIf
 If negSetting=1 And negTopic=13 And charEnemy(pChar(2))=0 Then charEnemy(pChar(2))=fedRoster(fed,Rnd(1,fedSize(fed))) ;ensure enemy for assault
 If negTopic=26 Then pChar(2)=62 ;beer salesman!
 If negTopic=30 Or negTopic=31 Then pChar(2)=fedBooker(8) ;hollywood agent
 If negTopic=38 ;foreigner!
  Repeat 
   pChar(4)=Rnd(1,no_chars)
  Until charFed(pChar(4))=<6 And charFed(pChar(4))<>fed And charInjured(pChar(4))=0
 EndIf
 If negTopic=46 ;internal prospect
  Repeat 
   pChar(4)=fedRoster(fed,Rnd(1,fedSize(fed)))
  Until pChar(4)<>pChar(1)
 EndIf
 If negTopic=47 ;external prospect
  Repeat 
   pChar(4)=Rnd(1,no_chars)
  Until charFed(pChar(4))=<7 And charFed(pChar(4))<>fed And charInjured(pChar(4))=0 And fedSize(charFed(pChar(4)))>3
 EndIf
 pX#(1)=-102 : pY#(1)=2.25 : pZ#(1)=684 : pYA#(1)=-10
 pX#(2)=-95 : pY#(2)=2.25 : pZ#(2)=735 : pYA#(2)=170
 pX#(3)=-115 : pY#(3)=2.2 : pZ#(3)=675 : pYA#(3)=-30
 If negSetting=1
  pX#(1)=265 : pY#(1)=2.2 : pZ#(1)=777 : pYA#(1)=235
  pX#(2)=280 : pY#(2)=2.2 : pZ#(2)=781 : pYA#(2)=125 
 EndIf
 ;load actors
 For cyc=1 To no_plays
  If pChar(cyc)=0 Then pChar(cyc)=Rnd(1,no_chars)
  p(cyc)=LoadAnimMesh("model/bodies/body"+charModel(pChar(cyc),2)+".3ds");0
  scaler#=charHeight(pChar(cyc))*0.0025
  ScaleEntity p(cyc),0.37+scaler#,0.37+scaler#,0.37+scaler#
  Seq(305)=LoadAnimSeq(p(cyc),"model/sequences/taunts.3ds") ;source
  If negSetting=0 And cyc<>3 Then Seq(1)=ExtractAnimSeq(p(cyc),2085,2115,Seq(305)) ;sitting still
  If negSetting=1 And cyc<>3 Then Seq(1)=ExtractAnimSeq(p(cyc),2400,2460,Seq(305)) ;standing speech
  If cyc=3 Then Seq(1)=ExtractAnimSeq(p(cyc),375,470,Seq(305)) ;hands on hips
  Animate p(cyc),1,Rnd(0.1,0.4),Seq(1),0
  If cyc=3 Then Animate p(cyc),1,0.15,Seq(1),0
  EntityOrder p(cyc),8
  GetLimbs(cyc)
  ApplyCostume(cyc,pChar(cyc),2)
  GetAccessories(cyc,pChar(cyc),2) 
  For count=19 To no_weapLimbs
   HideEntity pLimb(cyc,count)
  Next
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity p(cyc),0,pYA#(cyc),0
  pHeel(cyc)=charHeel(pChar(cyc))
  pProjection(cyc)=0
 Next
End Function

;//////////////////////// 23. MEETING PROCESS ///////////////////////////////
Function Meeting()
;get setting
negSetting=0 ;(0=office,1=lockers)
If negTopic=4 Or negTopic=6 Or (negTopic=>11 And negTopic=<17) Or negTopic=21 Then negSetting=1
If negTopic=22 Or negTopic=23 Or negTopic=24 Or negTopic=29 Or negTopic=32 Then negSetting=1
If negTopic=33 Or negTopic=34 Or negTopic=35 Or negTopic=37 Or negTopic=38 Then negSetting=1
If negTopic=44 Or negTopic=45 Then negSetting=1
If negSetting=0 Then Loader("Please Wait","Entering booker's office...")
If negSetting=1 Then Loader("Please Wait","Entering locker room...")
PrepareMeeting()
ChannelVolume chSong,0.5
;meeting potential
negPayOff=gamSalary(slot)/2 ;manager earnings
If negTopic=13 Then negPayOff=gamSalary(slot) ;assault earnings
If negTopic=14 Then negPayOff=gamSalary(slot)*2 ;assault blackmail
If negTopic=19 Or negTopic=24 Or negTopic=49 Then negPayOff=gamSalary(slot)*5 ;compensation/hustle
If negTopic=26 Or negTopic=30 Then negPayOff=gamSalary(slot)*10 ;ad campaign
If negTopic=28 Or negTopic=29 Or negTopic=44 Then negPayOff=1000 ;steroid price
If negTopic=37 Then negPayOff=gamBank(slot)/3 ;loot
If negTopic=43 Then negPayOff=entHardTotal*25 ;damages
If negPayOff<50 Then negPayOff=50
gamBalance=gamBank(slot)
;FPS
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
negTim=0 : negStage=0 : negVerdict=0
keytim=0 : go=0 : gotim=0 : foc=1 : charged=0 : charged2=0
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
	;If k=ticks Then CaptureWorld
	
	;portal
	If KeyDown(keyEscape) Or KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	 If negStage<>1 And keytim=0 Then negTim=negTim+100 : PlaySound sMenuBrowse : keytim=10
	EndIf 
	If negStage=2
	 If negTopic=1 And negTim>500 Then go=1
	 If negTopic<>1 And negTim>300 Then go=1
	EndIf
	;CHOICE
	keytim=keytim-1
	If keytim<1 Then keytim=0 
	If keytim=0 And negStage=1
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=1
	 If foc>2 Then foc=2
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1)
	  PlaySound sMenuGo : negStage=2 : negTim=10 : keytim=10
	  If foc=1 Then negVerdict=1
	  If foc=2 Then negVerdict=-1
	  If (negTopic=7 Or negTopic=8) And negVerdict=-1 ;penalize no tribute!
	   PlaySound sCrowd(3) : gamSchedule(slot,GetDate())=1
	   charPop(gamChar(slot))=charPop(gamChar(slot))-Rnd(0,1)
	   charRep(gamChar(slot))=charRep(gamChar(slot))-Rnd(0,3)
	  EndIf
	 EndIf
	EndIf
	
	;SPEAKING
	negTim=negTim+1
	For cyc=1 To no_plays
	 FacialExpressions(cyc)
	Next
	;CAMERA
	Camera()
	If negSetting=0 And camZ#<695 Then camZ#=695
	PointEntity light,p(1)
	
UpdateWorld
Next  
RenderWorld 1

;DISPLAY
SetFont font3
r1=100 : g1=100 : b1=100
r2=250 : g2=250 : b2=250
x=400 : y=520 : promoCam=1
pSpeaking(1)=0 : pSpeaking(2)=0
;TOPICS
;1. Retirement
If negTopic=1
 optionA$="Yes, retire!" : optionB$="No, keep working..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("What's this i hear about retirement, "+charName$(pChar(1))+"?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Are you sure you want to throw in the towel?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,0)
  OutlineS("Good! You've still got some classic matches left in you.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Plus, i'm glad you're not bailing out of your contract...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negTim<275 And negVerdict=1
  PassTheMic(2,0,1)
  OutlineS("OK, it's your decision. But tell me something...",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("What are you gonna do with the rest of your life?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>300 And negTim<450 And negVerdict=1
  PassTheMic(1,0,-1)
  If negTim>350 And charged=0 Then PlaySound sCrowd(7) : charged=1
  If negTim>355 Then ChannelVolume chSong,1
  OutlineS("Who knows? Maybe i'll become a BOOKER...",x,y+15,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;2. Turn Heel?
If negTopic=2
 optionA$="Yes, turn Heel!" : optionB$="No, stay Face..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Hi, "+charName$(pChar(1))+". I invited you into my office",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("today to disuss taking your career in a new direction...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("How would you like to turn 'Heel' - become a bad guy?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You'd get to face a whole new range of opponents!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("Oh... well that's too bad. I guess i'll just",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("have to give the spot to somebody else...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : charHeel(pChar(1))=1
  If gamAngle(slot,GetDate())=0 Then gamAngle(slot,GetDate())=26
  OutlineS("Alright! We'll get our creative team on it right away!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("The fans will be booing you in no time...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;3. Turn Face?
If negTopic=3
 optionA$="Yes, turn Face!" : optionB$="No, stay Heel..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Hi, "+charName$(pChar(1))+". I invited you into my office",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("today to disuss taking your career in a new direction...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("How would you like to turn 'Face' - become a good guy?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You'd get to face a whole new range of opponents!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("Oh... well that's too bad. I guess i'll just",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("have to give the spot to somebody else...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : charHeel(pChar(1))=0
  If gamAngle(slot,GetDate())=0 Then gamAngle(slot,GetDate())=25
  OutlineS("Alright! We'll get our creative team on it right away!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("The fans will be cheering you in no time...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;4. Socialize?
If negTopic=4
 optionA$="Yes, go out!" : optionB$="No, stay in..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,-1)
  OutlineS("Hey, "+charName$(pChar(1))+", how are you doing?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You've been awful quiet with the guys backstage...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("But listen, some of us are going out for drinks tonight!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Wanna come with? Surely you've got $20 to spare?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1)
  OutlineS("Oh... well that's up to you i guess. Just remember you",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("need all the friends you can get in this business...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : BecomeFriends(pChar(1),pChar(2))
  If negTim>26 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)-20 : charged=1
  OutlineS("Great! We'll meet up with you after the show...",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Oh, and good luck with your match tonight!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;5. Released
If negTopic=5
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Well, "+charName$(pChar(1))+", we couldn't agree on a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("new contract for you... so we have to let you go.",x,y+35,r1,g1,b1,r2,g2,b2)
  If negTim=150 Then ChannelPitch chSong,40000
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("Thanks for your time at "+fedName$(fed)+",",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("and best of luck with your career elsewhere...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=2
EndIf 
;6. Can you manage me?
If negTopic=6
 optionA$="Yes, do it!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,-1)
  OutlineS("Hey, "+charName$(pChar(1))+", i know you're heading home",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("but do you think you could stay and help me win my match?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("I could really use someone at ringside to make sure things",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("go my way! I'll give you $"+GetFigure$(negPayOff)+" for your trouble?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("Damn... It's OK, i understand. I don't wanna go out there",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("either! Guess i'll just find somebody else to help me...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : charManager(pChar(2))=pChar(1)
  If charFriend(gamChar(slot))=0 Then BecomeFriends(pChar(1),pChar(2))
  If negTim>26 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)+negPayOff : charged=1
  OutlineS("Thanks! With your help it should be a breeze!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Here's your money - now let's get out there...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;7. Wanna pay tribute?
If negTopic=7
 optionA$="Yes, take part!" : optionB$="No, leave me out..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hi, "+charName$(pChar(1))+". I'm sure you heard about",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("the tragic death of "+charName$(fedRoster(9,fedSize(9)))+"?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("Well, tonight's show has been dropped in favour of a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("special tribute broadcast. Do you want to take part?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<725
  PassTheMic(2,0,0)
  OutlineS("You wouldn't earn a dime - since it's all for the memorial",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("fund - but it's a good opportunity to show your respect...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>750 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("NO?! You don't want to pay tribute to one of your",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("fellow wrestlers?! You must have a damn good excuse...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0)
  OutlineS("Good, that's very respectful of you. "+charName$(fedRoster(9,fedSize(9))),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("will be looking down, i'm sure... so make it a good show!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;8. Wanna pay charity?
If negTopic=8
 optionA$="Yes, take part!" : optionB$="No, leave me out..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hi, "+charName$(pChar(1))+". I should tell you",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("that tonight's show is a special charity event...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("It's just a little something we do to raise money for",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("good causes. State of the world today... it's essential!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<725
  PassTheMic(2,0,0)
  OutlineS("Do you want to take part? You'd have to donate your",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("wages to the cause, but that shouldn't be a problem!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>750 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("NO?! You can't spare a single week's pay for charity?!",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("OK - just pray you never need a little 'charity' yourself...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0)
  OutlineS("Good, that's very generous of you. Your donation will make",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("a difference - and so will the cash your performance raises...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;9. Wanna become a tag wrestler?
If negTopic=9
 optionA$="Yes, form a team!" : optionB$="No, stay single..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,-1)
  OutlineS("Hi, "+charName$(pChar(1))+". I've noticed that you",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("and "+charName$(charFriend(pChar(1)))+" have been getting on well...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("How would the two of you like to form a Tag Team?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I think it would be a great experience for you!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1)
  OutlineS("Oh, that's OK - it was only a suggestion...",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Just make sure you shine as a solo wrestler!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : BecomeTeam(pChar(1),charFriend(pChar(1)))
  gamRole(slot)=2 : gamAngle(slot,GetDate())=3
  OutlineS("Alright, we'll start promoting you as a double act",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("right away! I hope you enjoy working as a team...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;10. Wanna become a solo wrestler?
If negTopic=10
 optionA$="Yes, go solo!" : optionB$="No, stay as a team..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,-1)
  OutlineS("Hi, "+charName$(pChar(1))+". I invited you into my office",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("today to disuss taking your career in a new direction...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("How would you like to strike out on your own and become",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("a singles wrestler? It could do wonders for your career!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1)
  OutlineS("Oh, that's OK - it was only a suggestion. I guess",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("some people just aren't destined for greatness...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : gamRole(slot)=1
  OutlineS("Alright, we'll start promoting you as a solo talent",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("right away! I hope it brings you a lot of success...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;11. Shall we form a team?
If negTopic=11
 optionA$="Yes, form a team!" : optionB$="No, stay single..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,-1)
  OutlineS("Hey, "+charName$(pChar(1))+", we get on well right?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("So listen, i've got a proposal for you...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("Why don't the two of us form a Tag Team?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("We'd be tearing this company up in no time!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1) : BecomeEnemies(pChar(1),charFriend(pChar(1)))
  OutlineS("Oh - you think you're better than me, huh?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Well SCREW YOU! I'll rule this business without you...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : BecomeTeam(pChar(1),charFriend(pChar(1)))
  gamRole(slot)=2 : gamAngle(slot,GetDate())=3
  OutlineS("Fantastic! You won't regret this, i promise!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("We're going to revolutionize the Tag scene...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;12. Wanna break up?
If negTopic=12
 optionA$="Yes, break up!" : optionB$="No, stay as a team..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,-1)
  OutlineS("Listen, "+charName$(pChar(1))+". I've got to be",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("honest - i'm really not happy in this Tag Team...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("Don't take it personally; i just feel it's time to",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("move on... Do you mind if we call it a day?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1)
  OutlineS("You think we've got a future?! OK, if you say so.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Who knows? With a few wins i might feel better too...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : gamRole(slot)=1
  OutlineS("OK... I don't know whether to be happy or sad?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Never mind - let's go tear up the singles circuit!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;13. Can you assault someone?
If negTopic=13
 optionA$="Yes, do it!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,-1)
  OutlineS("Hey, "+charName$(pChar(1))+", i know you're heading home",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("but do you think you could do me a quick favour?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS(charName$(charEnemy(pChar(2)))+" has been giving me a hard time,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("and i'd LOVE to see you put him in his place!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("He's around here somewhere... Knock the son of a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("bitch out for me and i'll give you $"+GetFigure$(negPayOff)+"?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("OK, i guess it's none of your business anyway.",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("I'll deal with him in the ring sometime...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0)
  If charFriend(gamChar(slot))=0 Then BecomeFriends(pChar(1),pChar(2))
  If negTim>26 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)+negPayOff : charged=1
  OutlineS("Fantastic! Here's your money... Oh, there he is",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("now! Get the son of a bitch before he goes home!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;14. Pay me or die!
If negTopic=14
 optionA$="Yes, pay!" : optionB$="No, fight..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hey, "+charName$(pChar(1))+", where do you think",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you're going?! I didn't say you could leave...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("I promised "+charName$(charEnemy(pChar(1)))+" that i'd",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("break your legs before you left here tonight!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("That is unless we can come to some sort of arrangement?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("$"+GetFigure$(negPayOff)+" could make me forget all about it...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("Hey, that was very generous of me! I could've torn you",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("up the minute i saw you! I guess i'll do that now...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0)
  If negTim>26 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)-negPayOff : charged=1
  OutlineS("Ha, ha - you're a smart guy! This'll do nicely...",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Now get outta here before i change my mind!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;15. fight with enemy
If negTopic=15
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hey, "+charName$(pChar(1))+", where the hell",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("do you think you're going?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("You're not leaving this arena until i KICK",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("your sorry ass out of that frickin' door!",x,y+35,r1,g1,b1,r2,g2,b2)
  If negTim>400 Then ChannelPitch chSong,40000 
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,1)
  OutlineS("Screw the ring, the cameras, and the fans!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You've made this as personal as it gets...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=2
EndIf 
;16. Join Heels?
If negTopic=16
 optionA$="Yes, turn Heel!" : optionB$="No, stay Face..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hey, "+charName$(pChar(1))+", why do you have",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to strut around being so 'nice' all the time?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("Don't you realise what kind of business this is?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("This is no 'sport' - it's a FIGHT for your life!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,1)
  OutlineS("Screw the fans! You've gotta get NASTY if you",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("wanna get anywhere in this business. Trust me...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(2,0,1)
  OutlineS("What i'm saying is join us here on the wild side!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Follow me and become somebody. What d'you say?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1120 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("Hahaha! Yeah, everybody told me you were a loser!",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("I just thought i could make you see sense...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : DivorceFriends(pChar(1),pChar(2))
  charHeel(pChar(1))=1 : BecomeFriends(pChar(1),pChar(2))
  If gamAngle(slot,GetDate())=0 Then gamAngle(slot,GetDate())=26
  OutlineS("Haha! I knew there was a bad-ass inside you!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You're gonna love the way we operate, man...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;17. Join Faces?
If negTopic=17
 optionA$="Yes, turn Face!" : optionB$="No, stay Heel..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Hey, "+charName$(pChar(1))+", why do you go",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("through your life with a chip on your shoulder?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("You oughta lighten up, man. Wrestling's a sport -",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("a GREAT sport... One that should be enjoyed!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("It feels great to have the respect of the fans!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Why don't you join us and see for yourself?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("OK, it's your life - waste it if you want...",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("See ya later, i've gotta sign some autographs!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) :  : DivorceFriends(pChar(1),pChar(2))
  charHeel(pChar(1))=0 : BecomeFriends(pChar(1),pChar(2))
  If gamAngle(slot,GetDate())=0 Then gamAngle(slot,GetDate())=25
  OutlineS("Good for you! I'm glad i made you see sense!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You're gonna feel so much better about yourself...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;18. Ref a match?
If negTopic=18
 optionA$="Yes, be a referee!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Hi, "+charName$(pChar(1))+". Sorry to call you",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("in here, but i need to ask you a favour...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("We're a little short of referees tonight, so",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i've been asking a few wrestlers to help out...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("Would YOU mind refereeing a quick match before",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you go home? You could earn an easy $"+GetFigure$(negPayOff)+"!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("For God's sake... i can't get a break today!",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("Don't worry, i'll take care of it myself...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0)
  If negTim>26 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)+negPayOff : charged=1
  OutlineS("Alright, thanks for doing this! Here's your money.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Now go and take care of the next match...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf 
;19. Would you mind fucking off?!
If negTopic=19
 optionA$="Yes, leave!" : optionB$="No, stay..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Hi, "+charName$(pChar(1))+". I called you in here",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("today to discuss terminating your contract...",x,y+35,r1,g1,b1,r2,g2,b2)
  If negTim>175 Then ChannelPitch chSong,40000
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("It's not personal! It's just that business is",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("down and we desperately need to cut costs...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("How would you feel if we released you",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("with a generous $"+GetFigure$(negPayOff)+" redundancy package?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1) : BecomeEnemies(pChar(1),pChar(2))
  If gamAngle(slot,GetDate())=0 Then gamAngle(slot,GetDate())=7
  OutlineS("I knew you wouldn't understand! All you",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("wrestlers care about is milking me dry...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0)
  If negTim>26 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)+negPayOff : charged=1
  OutlineS("OK, here's your settlement. I'm sorry it came",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to this, but there really is no other option...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;20. Want a favourable ref?
If negTopic=20
 optionA$="Yes, bribe the booker!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Hi, "+charName$(pChar(1))+". I've got an",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("interesting proposition to put your way...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("You see, at the end of the day wrestling is",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("a 'business'. I don't care who wins or loses...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("All i care about is MONEY - and i can make",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("life very 'easy' for people that throw it my way...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(2,0,0)
  OutlineS("For instance, somebody could slip me $"+GetFigure$(negPayOff),x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("and suddenly the referee is their best friend?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("You just can't help some people! You better",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("smarten up if you want to stay here, kid...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : gamVariable(slot)=1
  If negTim>26 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)-negPayOff : charged=1
  If charFriend(gamChar(slot))=0 Then BecomeFriends(pChar(1),pChar(2))
  OutlineS("Thanks - that's very generous of you! I'll",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("make sure your next referee is equally 'generous'...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf 
;21. Want me to lie down?
If negTopic=21
 optionA$="Yes, fix the match!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Hey, "+charName$(pChar(1))+", do you know",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("that i'm meant to be wrestling you tonight?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("Well, listen up: i'm strapped for cash right",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("now and there's nothing i wouldn't do for a bonus...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("Let's not beat about the bush - i'll lie down",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("for you tonight if you slip me $"+GetFigure$(negPayOff)+"?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1) : gamOpponent(slot,GetDate())=pChar(2) : gamMatch(slot,GetDate())=2
   OutlineS("Fine! You could've had a real easy match,",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("but now it's gonna be your worst nightmare!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : gamVariable(slot)=3
  gamOpponent(slot,GetDate())=pChar(2) : gamMatch(slot,GetDate())=2
  If negTim>26 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)-negPayOff : charged=1
  OutlineS("Thanks, this has saved my life! I won't put",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("up a fight - so please go easy on me, OK?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;22. Friend turns on you
If negTopic=22
 optionA$="Yes, fight!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hey, "+charName$(pChar(1))+", have you heard",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("what everybody's been saying about me and you?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("They all think i'm your pet DOG - wondering",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("around after you like some sort of servant?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,1)
  OutlineS("Well, they might be right. I'm sick of walking in",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("YOUR shadow! I'm gonna prove i'm better than you!",x,y+35,r1,g1,b1,r2,g2,b2)
  If negTim>720 Then ChannelPitch chSong,40000
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(2,0,1)
  OutlineS("Take me on tonight, you son of a bitch! Then",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("we'll see who's the laughing stock around here...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1) : BecomeEnemies(pChar(1),pChar(2))
   OutlineS("Oh, you're chicken now?! Well you can't hide",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("forever, pal! I'll get you at some point...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : BecomeEnemies(pChar(1),pChar(2))
  gamOpponent(slot,GetDate())=pChar(2) : gamMatch(slot,GetDate())=2
  OutlineS("Excellent! I'll see your sorry ass in the",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("ring! Tonight is gonna be MY night...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf 
;23. Management offer
If negTopic=23
 optionA$="Yes, manage me!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hey, "+charName$(pChar(1))+", how come",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you've never bothered to get a manager?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("Having someone at ringside is often the",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("difference between success and failure...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,1)
  OutlineS("Sometimes your opponent - or the referee -",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("steps out of line and you need some help...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(2,0,0)
  OutlineS("I'll be your manager if you want? For 10% of",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("your earnings i'll make sure you never lose!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("Alright, go ahead on your own. But you better",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("have eyes in the back of your head, buddy!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : charManager(gamChar(slot))=pChar(2)
  If charFriend(gamChar(slot))=0 Then BecomeFriends(pChar(1),pChar(2))
  If gamAngle(slot,GetDate())=0 Then gamAngle(slot,GetDate())=40 
  If negTim>26 And charged=0 Then PlaySound sCash : charged=1
  OutlineS("Great! This is the best decision you ever made!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Now let's get out there and make some money...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf 
;24. The Hustler!
If negTopic=24
 optionA$="Yes, take the bet!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Hey, "+charName$(pChar(1))+", you know",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i'm booked to wrestle you tonight, right?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("Well, what d'you say we make it a little",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("more interesting by placing bets on it?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,1)
  OutlineS("I've got $"+GetFigure$(negPayOff)+" that says i",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("walk out of that match as the WINNER!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1)
  gamOpponent(slot,GetDate())=pChar(2) : gamMatch(slot,GetDate())=2
  OutlineS("What a coward! Where are your balls, kid?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Oh, i guess you know that you're gonna LOSE!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : gamVariable(slot)=4
  gamOpponent(slot,GetDate())=pChar(2) : gamMatch(slot,GetDate())=2
  OutlineS("Haha, it's a deal! I'm gonna win the match",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("AND a small fortune to celebrate with...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;25. Released from school
If negTopic=25
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS(charName$(pChar(1))+", let me tell you the",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("most important thing about being a wrestler...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("It's a BUSINESS - and you've gotta manage your",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("FINANCES! Something you seem to have failed to do...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("We've got a little expression around here, kid:",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("If you don't PAY, you don't PLAY...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(2,0,0)
  OutlineS("Now i'm sorry, but you don't belong here anymore.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You blew it! Go get a job flippin' burgers...",x,y+35,r1,g1,b1,r2,g2,b2)
  If negTim>855 Then ChannelPitch chSong,40000
 EndIf
 If negStage=0 And negTim>1125 Then negStage=2
EndIf   
;26. Advertising offer
If negTopic=26
 optionA$="Yes, advertise!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hello, "+charName$(pChar(1))+". I represent",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Bullhorn Beer - the world's leading beverage!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("We're looking for a wrestler to endorse our",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("product and i think YOU would be perfect!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("If i cut you a cheque for $"+GetFigure$(negPayOff)+", would",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you consider becoming part of our ad campaign?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(2,0,0)
  OutlineS("You'd have to wear this shirt and carry one of our",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("beers into your matches - but that's not much to ask!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("Haha, all you wrestlers are the same - you're",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("too STUPID to know how business really works...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : gamVariable(slot)=5
  charWeapon(gamChar(slot))=15 : charBody(gamChar(slot),1)=50
  If gamAngle(slot,GetDate())=0 Then gamAngle(slot,GetDate())=29
  If negTim>26 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)+negPayOff : charged=1
  OutlineS("Great! The kids will be falling over themselves",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to drink our beer once they see YOU with it!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf 
;27. wanna rest?
If negTopic=27
 optionA$="Yes, take a rest!" : optionB$="No, keep working..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("You seem to be worn out, "+charName$(pChar(1))+"!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Do you want to take the night off and rest up?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1)
  OutlineS("OK... you need the money, huh? Well please take",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("it easy - you're no good to anybody burnt out!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : gamSchedule(slot,GetDate())=0
  OutlineS("Yeah, we can spare you for one night. Just so",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("long as you're back and fighting fit next week!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf 
;28. booker pushes steroids?
If negTopic=28
 optionA$="Yes, take steroids!" : optionB$="No, stay natural..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hi, "+charName$(pChar(1))+". I invited you into my",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("office today to disuss something rather... delicate.",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("I'm sure you don't need me to tell you that this",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("is a BIG business for BIG men! That's the problem...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("God didn't bless us all with a monster physique...",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("but he did bless with a little gift called 'steroids'!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(2,0,0)
  OutlineS("Sure they're illegal, but who cares - they get results!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I'd be happy to sell you a dose for... $"+GetFigure$(negPayOff)+"?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("Alright, but you better start living in the gym",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("if you wanna keep up with the rest of my guys!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : gamVariable(slot)=2
  If negTim>26 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)-negPayOff : charged=1
  If negTim>43 And charged2=0 Then PlaySound sImpact4 : charged2=1
  OutlineS("Good for you! Here, stick this needle into your",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("veins and feel the power of God surging through!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf 
;29. wrestler pushes steroids?
If negTopic=29
 optionA$="Yes, take steroids!" : optionB$="No, stay natural..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hey, "+charName$(pChar(1))+", aren't you sick of",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("working your ass off in the gym for NOTHING?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("I got one word for you, man: 'steroids'! This",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("stuff can make ANYBODY the toughest man alive...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("But where can you get this wonder drug? Nowhere!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Unless, of course, you happen to have $"+GetFigure$(negPayOff)+"?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("Oh, and i suppose you're gonna make it in this",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("business with 'skill' and 'personality'?! Hahaha...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : gamVariable(slot)=2
  If negTim>26 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)-negPayOff : charged=1
  If negTim>43 And charged2=0 Then PlaySound sImpact4 : charged2=1
  OutlineS("Here, knock yourself out... and then 'knock out'",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("every scrawny son of a bitch that comes your way!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf 
;30. Hollywood Movie
If negTopic=30
 optionA$="Yes, make a movie!" : optionB$="No, keep wrestling..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Hi, "+charName$(pChar(1))+". I work in the movies,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("and i've got a role that would be perfect for you!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("How would you like to come to Hollywood for the next",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("few weeks and earn yourself some fame and fortune?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("I could negotiate a generous $"+GetFigure$(negPayOff)+" fee for you!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("So what do you say - are you ready for the bigtime?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1)
  OutlineS("Oh... i see. You're one of those wrestlers that takes",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("themselves too seriously? Fine, i'll leave you to it...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0)
  If negTim>26 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)+negPayOff : charged=1
  OutlineS("Great! You're gonna LOVE making movies... and the",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("movies are gonna love having YOU starring in them!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;31. Released from Movie
If negTopic=31
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Well, "+charName$(pChar(1))+", that's a wrap! You",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("did some great work for us while you were here...",x,y+35,r1,g1,b1,r2,g2,b2)
  If negTim>150 Then ChannelPitch chSong,40000
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("More importantly, i think you raised your wrestling",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("profile too! Best of luck with the rest of your career...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 Then negStage=2
EndIf
;32. Enemy wants Hair
If negTopic=32
 optionA$="Yes, book the match!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hey, "+charName$(pChar(1))+", the war you've",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("started with me has gone way beyond the ring!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("I don't just wanna kick your ass - i wanna tear",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("every single HAIR out of your God damn head!!!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,1)
  OutlineS("What d'you say we put a 'Hair vs Hair' stipulation",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("on our next match?! That'll make things interesting...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("You're a damn coward! Haha, i guess you know",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("that there's no chance you would've won anyway...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,1) : dater=GetDate()+1
  If dater>48 Then dater=1
  If gamSchedule(slot,dater)<1 Then gamSchedule(slot,dater)=1
  gamOpponent(slot,dater)=pChar(2) : gamMatch(slot,dater)=-8
  OutlineS("Excellent! I'll see you in the ring next week...",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I'm gonna embarrass you in front of the whole world!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;33. Enemy wants retirement
If negTopic=33
 optionA$="Yes, book the match!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hey, "+charName$(pChar(1))+", everybody knows that",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you don't like me and i certainly don't like you...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("So why don't we do everyone a favour and put a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("'Loser Leaves Town' stipulation on our next match?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,1)
  OutlineS(fedName$(fed)+" isn't big enough",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("for the both of us, so what d'you say?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("NO?! Hey, i gave you an excuse to leave properly!",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("Now i'm gonna have you leaving in a WHEELCHAIR!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,1) : dater=GetDate()+1
  If dater>48 Then dater=1
  If gamSchedule(slot,dater)<1 Then gamSchedule(slot,dater)=1
  gamOpponent(slot,dater)=pChar(2) : gamMatch(slot,dater)=-9
  OutlineS("Excellent! What could be better than kicking your",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("ass AND ruining your life?! I can't wait...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf  
;34. Enemy wants to make friends
If negTopic=34
 optionA$="Yes, make friends!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hey, "+charName$(pChar(1))+", i know we haven't",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("been seeing eye-to-eye in recent weeks...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("But listen, i for one am growing sick and tired",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("of all the bickering. What d'you say we drop it?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("Seriously - what do you say we put everything",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("behind us and concentrate on our wrestling?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("NO?! Fine, have it your way! I'll keep beating",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("your stubborn ass until you learn to grow up...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : charEnemy(gamChar(slot))=0 : charEnemy(pChar(2))=0
  If charFriend(gamChar(slot))=0 Then BecomeFriends(pChar(1),pChar(2))
  OutlineS("Thank God for that! Good call, man. Our little",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("war was giving me a lot of sleepless nights...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf  
;35. Marriage proposal!
If negTopic=35
 optionA$="YES!" : optionB$="NO!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Hey, "+charName$(pChar(1))+", i just wanted",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("to say that i really enjoy having you in my life...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("In fact, i want you in my life FOREVER!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I love you, "+charName$(pChar(1))+"...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("Will you do me the honour of taking my hand",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("in MARRIAGE?! Please make my dreams come true!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1) : BecomeEnemies(pChar(1),pChar(2))
   OutlineS("NO?! Do you know how much courage that took?!",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("SCREW YOU! If i can't have you, nobody can...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : BecomeTeam(pChar(1),pChar(2))
  charTheme(pChar(2))=14 : charThemePitch(pChar(2))=8000
  gamMatch(slot,GetDate())=2 : gamAngle(slot,GetDate())=30
  gamOpponent(slot,GetDate())=pChar(2)
  If negTim>26 And charged=0 Then PlaySound sTheme(14) : charged=1
  OutlineS("Wonderful! We'll have the ceremony right now",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("LIVE in front of the whole wrestling world!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;36. Booker forces enemy team
If negTopic=36
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS(charName$(pChar(1))+", i'm sick and tired",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("of your petty feud with "+charName$(charEnemy(pChar(1)))+"!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("In the ring it's fine - but your animosity keeps",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("spilling backstage and upsetting my locker room!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,1)
  OutlineS("To rectify the matter, i'm booking you as a TEAM",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("for the night! You WILL learn to accept each other...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(2,0,0) : gamVariable(slot)=6
  gamMatch(slot,GetDate())=10 : gamAngle(slot,GetDate())=31
  OutlineS("Who knows, maybe you'll find you ENJOY working",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("together! Now go and get ready for the match...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then negStage=2
EndIf 
;37. Locker room looted!
If negTopic=37
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS(charName$(pChar(1))+", have you heard what",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("happened back here while you were wrestling?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  If negTim>350 Then ChannelPitch chSong,40000
  OutlineS("A couple of guys sneaked in here and looted all",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("of the lockers! They took everybody's wallets!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(1,0,1) : ShowBank()
  If negTim>585 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)-negPayOff : charged=1
  OutlineS("For the love of God! I had $"+GetFigure$(negPayOff)+" stashed",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("away in MY locker!!! I can't believe this...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=2
EndIf
;38. Wanna gang bang?
If negTopic=38
 optionA$="Yes, do it!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,-1)
  OutlineS("Hey, "+charName$(pChar(1))+", guess who we",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("found sneaking around backstage just now?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("'"+charName$(pChar(4))+"' from "+fedName$(charFed(pChar(4)))+"!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("We think he was trying to sabotage OUR show!!!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,1)
  OutlineS("We're all gonna kick his ass right now and teach",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("them a lesson! You wanna come and help us out?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1)
  If charged=0
   charged=1 : fedPop(fed)=fedPop(fed)-1
   fedPop(charFed(pChar(4)))=fedPop(charFed(pChar(4)))+1
  EndIf
  OutlineS("NO?! Where's your loyalty?! He wouldn't think",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("twice about kicking YOUR ass, you idiot...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : gamVariable(slot)=10
  If charFriend(gamChar(slot))=0 Then BecomeFriends(pChar(1),pChar(2))
  If charged=0
   charged=1
   fedPop(fed)=fedPop(fed)+1 : fedRep(fed)=fedRep(fed)-1
   fedPop(charFed(pChar(4)))=fedPop(charFed(pChar(4)))-1
  EndIf
  OutlineS("Alright! Come on, let's go and get him!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I hope there's still some ass left to kick...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf 
;39. The Big Push
If negTopic=39
 optionA$="Yes, push me!" : optionB$="No thanks..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Hi, "+charName$(pChar(1))+". I've been keeping a",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("close eye on your progress and i'm impressed!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("In fact, i'd like to see you wearing the",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS(fedName$(fed)+" World Championship!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("How would you like a serious push? We could",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("have you fighting for the title next week!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
   PassTheMic(2,0,1)
   OutlineS("You DON'T want us to push you to the top of",x,y,r1,g1,b1,r2,g2,b2)
   OutlineS("this company?! What the hell are you here for?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : dater=GetDate()+1
  If dater>48 Then dater=1
  If gamSchedule(slot,dater)<1 Then gamSchedule(slot,dater)=1
  gamMatch(slot,dater)=2 : gamOpponent(slot,dater)=fedChampWorld(fed)
  If negTim>26 And charged=0 Then charPop(gamChar(slot))=charPop(gamChar(slot))+Rnd(0,5) : charged=1
  OutlineS("Great! We'll promote you as the next big thing!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Just make sure you deliver in the ring...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;40. Not booked
If negTopic=40
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Thanks for turning up today, "+charName$(pChar(1))+",",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("but i'm afraid you've had a wasted journey...",x,y+35,r1,g1,b1,r2,g2,b2)
  If negTim=150 Then ChannelPitch chSong,40000
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("We've got an action-packed show tonight, and we",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("simply couldn't find a way to work you into it!",x,y+35,r1,g1,b1,r2,g2,b2)
  If negTim>400 Then ChannelPitch chSong,40000
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("But hey, make the most of your time off - and i'm",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("sure we'll have something for you next week...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then gamSchedule(slot,GetDate())=0 : negStage=2
EndIf
;41. Accused of faking injury!
If negTopic=41
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,0)
  OutlineS("Poor, injured "+charName$(pChar(1))+" - do take a seat.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("We need to have a little chat about your health...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("I don't think you're injured at all, you lying",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("son of a bitch! You're playing us all for fools!",x,y+35,r1,g1,b1,r2,g2,b2)
  If negTim>350 Then ChannelPitch chSong,40000
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,1)
  OutlineS("You're fit enough to stroll into my office, but",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("heaven forbid you should get to work in the ring!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(2,0,1)
  OutlineS("Well, the charade comes to an end right NOW!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You're working tonight whether you like it or not...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then gamVariable(slot)=7 : negStage=2
EndIf 
;42. Power failure!
If negTopic=42
 optionA$="Yes, work through it!" : optionB$="No, cancel the match..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hi, "+charName$(pChar(1))+", there are some problems",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("with tonight's show that i need to talk to you about...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("I'm afraid we've had a power failure in this arena,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("so we're helpless to put on our usual show!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,1)
  OutlineS("You CAN wrestle if you think you're up to it,",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("but i must warn you that the lighting is poor...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,0) : gamSchedule(slot,GetDate())=0
  OutlineS("Yeah, the fans will be disappointed but it's",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("hopeless trying to do the show blind-folded!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : gamVariable(slot)=8
  OutlineS("Really? OK, if you think you can manage!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Please do take extra care out there though...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;43. Pay for damages!
If negTopic=43
 optionA$="Yes, pay for damages..." : optionB$="No, forget it!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("For the love of God, "+charName$(pChar(1))+"!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("You made a hell of a mess out there tonight...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("Hardcore antics are very entertaining, but",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("don't you realise we have to PAY for that damage?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,1)
  OutlineS("Well, i'm not paying this time! There's a bill",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("for $"+GetFigure$(negPayOff)+" and YOU'RE gonna pay it!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1) : dater=GetDate()+1
  If dater>48 Then dater=1
  gamSchedule(slot,dater)=0
  OutlineS("You don't want to take responsibility for your actions?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("FINE! I'll just pull you out of next week's show...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : gamSchedule(slot,GetDate())=0
  If negTim>27 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)-negPayOff : charged=1
  OutlineS("Thanks; the manager of the arena can't complain now!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("But please show a little more respect in future...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf 
;44. wrestler pushes painkillers
If negTopic=44
 optionA$="Yes, take pain killers!" : optionB$="No, stay natural..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hey, "+charName$(pChar(1))+", you look terrible!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Are all those bumps and bruises getting you down?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("You should start taking medication to get you",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("through the day! Trust me, everybody's doing it...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("I can hook you up with some pain killers right now",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("for just $"+GetFigure$(negPayOff)+"? They'll save your life!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1)
  OutlineS("Alright, but good luck trying to win a wrestling",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("match with that broken down body of yours!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : gamVariable(slot)=9 : charHealth(gamChar(slot))=200
  If negTim>26 And charged=0 Then PlaySound sCash : gamBank(slot)=gamBank(slot)-negPayOff : charged=1
  If negTim>43 And charged2=0 Then PlaySound sImpact4 : charged2=1
  OutlineS("Here, take a couple of these pills and you'll be",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("back to full health and fighting fit!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf 
;45. Bullied into dumping friend
If negTopic=45
 g=GetGender(charFriend(pChar(1)))
 optionA$="Yes, dump friend..." : optionB$="No, defend friend!"
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hey, "+charName$(pChar(1))+", what do you think you're",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("doing hanging around with "+charName$(charFriend(pChar(1)))+"?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("We don't like "+charName$(charFriend(pChar(1)))+" around here!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("In fact, we don't even like "+Lower$(His$(g))+" friends...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("But it's an easy mistake to make! Turn your back on",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS(Lower$(Him$(g))+" now and this'll all go away. Otherwise...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1) : BecomeEnemies(pChar(1),pChar(2))
  OutlineS("WHAT?! You're prepared to take a beating for that",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("pathetic loser?! I don't know who to hate more...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0) : BecomeEnemies(pChar(1),charFriend(pChar(1)))
  OutlineS("I'm glad i made you see sense. That miserable asshole",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("hasn't got a friend in the world now! Hahahaha...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;46. Opinion on fellow wrestler
If negTopic=46
 optionA$="Yes, he's great!" : optionB$="No, he's pathetic..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,-1)
  OutlineS("Hi, "+charName$(pChar(1))+". I invited you into my",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("office today to help me with a business decision...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,-1)
  OutlineS("What do you think of '"+charName$(pChar(4))+"'?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I'm sure you've come across him in this company...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,-1)
  OutlineS("You see, we're thinking of releasing him - but",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("we'd appreciate your professional opinion...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1)
  OutlineS("Really? Well, you'd know better than any of us!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Alright, he'll be gone by the end of the day...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0)
  OutlineS("He's worth keeping is he? OK, we'll look into",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("renewing his contract. Thanks for your input!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;47. Opinion on external wrestler
If negTopic=47
 optionA$="Yes, sign him!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,-1)
  OutlineS("Hi, "+charName$(pChar(1))+". I invited you into my",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("office today to help me with a business decision...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,-1)
  OutlineS("Have you heard of a wrestler called '"+charName$(pChar(4))+"'?",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Apparently, he's a big name at "+fedName$(charFed(pChar(4)))+"...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,-1)
  OutlineS("We're thinking of signing him - but we could really",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("use a second opinion about his potential...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1)
  OutlineS("Really? Well, thank God i didn't fall for their hype!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("I guess we'll forget about him for the timebeing...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0)
  OutlineS("Yeah, i thought he'd make a great addition to the",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("roster too! I'll have him working for us ASAP...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;48. Piracy cripples economy
If negTopic=48
 optionA$="Yes, take a pay cut..." : optionB$="No, work elsewhere..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hi, "+charName$(pChar(1))+". I'm afraid i've got",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("some bad news about the state of the company...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("All this year, pirates have been ripping off our",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("merchandise! Games, videos, DVD's - you name it...",x,y+35,r1,g1,b1,r2,g2,b2)
  If negTim>400 Then ChannelPitch chSong,40000
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,1)
  OutlineS("What these assholes don't realise is that's where",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("our money comes from! Including YOUR salary...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 And negTim<1100
  PassTheMic(2,0,1)
  OutlineS("If you want to continue working here, i'm afraid",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you'll have to take a considerable pay cut?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>1125 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1)
  OutlineS("OK, i understand. Just so long as you know it's only",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("a matter of time before the other companies suffer...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0)
  If negTim>26 And charged=0 Then PlaySound sCash : gamSalary(slot)=gamSalary(slot)/2 : charged=1
  OutlineS("Thanks, i'm glad you understand the situation!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Don't blame me - blame those God damn thieves...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;49. Costume change
If negTopic=49
 optionA$="Yes, go ahead!" : optionB$="No, forget it..."
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,-1)
  OutlineS("Hi, "+charName$(pChar(1))+". I called you into my",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("office today to talk about your gimmick...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,0)
  OutlineS("I know you own the rights to your image, but i'd",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("love to see you portray one of OUR creations!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,0)
  OutlineS("If we give you $"+GetFigure$(negPayOff)+", do you think you",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("could allow us to give your image a makeover?!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>850 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=-1
  PassTheMic(2,0,1)
  OutlineS("Damn! You would have been perfect for the character",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("i was thinking of! Guess i'll find someone else...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict=1
  PassTheMic(2,0,0)
  If negTim>25 And charged=0 
   PlaySound sCash : gamBank(slot)=gamBank(slot)+negPayOff
   charged=1 : char=gamChar(slot)
   charName$(char)=GetNewName$()
   charTheme(char)=Rnd(1,no_themes)
   charThemePitch(char)=8000
   If charTheme(char)=1 Then charThemePitch(char)=44100
   If charTheme(char)=>35 Then charThemePitch(char)=22050
   charLight(char)=Rnd(0,no_lights)
   randy=Rnd(0,1)
   If randy=0 Then charHairStyle(char,1)=Rnd(0,no_hstyles)
   Repeat
    idol=Rnd(1,no_chars)
   Until GetRace(idol)=GetRace(char) And idol<>char
   charBody(char,1)=charBody(idol,1)
   charBodyR(char,1)=charBodyR(idol,1)
   charBodyG(char,1)=charBodyG(idol,1)
   charBodyB(char,1)=charBodyB(idol,1)
   charArms(char,1)=charArms(idol,1)
   charArmsR(char,1)=charArmsR(idol,1)
   charArmsG(char,1)=charArmsG(idol,1)
   charArmsB(char,1)=charArmsB(idol,1)
   charLegs(char,1)=charLegs(idol,1)
   charLegsR(char,1)=charLegsR(idol,1)
   charLegsG(char,1)=charLegsG(idol,1)
   charLegsB(char,1)=charLegsB(idol,1)
   charHat(char,1)=0 : charSpecs(char,1)=0 : charWeapon(char)=0
   gamClauseImage(slot)=0
  EndIf
  OutlineS("Cool! From now on, your name is '"+charName$(gamChar(slot))+"'!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Go and take a look at the costume that i designed...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=>1 Then ShowBank()
EndIf
;50+ !!!!!!!!!!!!!!!!! PIRACY TESTS !!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!! 
If negTopic=>50
 If negTopic=50 Then optionA$="Then..." : optionB$="As..." : correct=-1
 If negTopic=51 Then optionA$="...finances!" : optionB$="...contracts!" : correct=1
 If negTopic=52 Then optionA$="SoftWrap" : optionB$="CafePress" : correct=-1
 If negTopic=53 Then optionA$="10" : optionB$="8" : correct=1
 If negTopic=54 Then optionA$="64MB" : optionB$="50MB" : correct=-1
 If negTopic=55 Then optionA$="The Globe" : optionB$="The MDickie Logo" : correct=1
 If negTopic=56 Then optionA$="1" : optionB$="2" : correct=-1
 If negTopic=57 Then optionA$="A Booking Meeting" : optionB$="The Editor" : correct=1
 If negTopic=58 Then optionA$="6" : optionB$="7" : correct=-1
 If negTopic=59 Then optionA$="Maple Leaf Grappling" : optionB$="Super Lucha Libre" : correct=1
 If negStage=0 And negTim>25 And negTim<275
  PassTheMic(2,0,1)
  OutlineS("Hi, "+charName$(pChar(1))+". I invited you into my",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("office today to discuss something very serious...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>300 And negTim<550
  PassTheMic(2,0,1)
  OutlineS("We suspect that somebody on our roster has joined",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("the Wrestling MPire illegally! It could be you...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=0 And negTim>575 And negTim<825
  PassTheMic(2,0,1)
  OutlineS("To put our minds at rest, we'd appreciate it if",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("you could prove that you bought the official CD?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 ;questions
 If negTopic=50 And negStage=0 And negTim>850 And negTim<1150
  PassTheMic(2,0,1)
  OutlineS("Fetch it now, and remind us what the FIRST word is",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("in the SECOND paragraph of the game's description...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=51 And negStage=0 And negTim>850 And negTim<1150
  PassTheMic(2,0,1)
  OutlineS("Fetch it now, and remind us what the LAST word is",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("in the SECOND paragraph of the game's description...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=52 And negStage=0 And negTim>850 And negTim<1150
  PassTheMic(2,0,1)
  OutlineS("For instance, what's the name of the company",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("that took your order for the boxed disc?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=53 And negStage=0 And negTim>850 And negTim<1150
  PassTheMic(2,0,1)
  OutlineS("Fetch it from your locker now, and tell us how",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("many jobs 'Mat Dickie' credits himself as doing...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=54 And negStage=0 And negTim>850 And negTim<1150
  PassTheMic(2,0,1)
  OutlineS("Fetch it now, and tell us how many megabytes of RAM",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("are advised in the System Requirements on the box?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=55 And negStage=0 And negTim>850 And negTim<1150
  PassTheMic(2,0,1)
  OutlineS("Fetch it from your locker now, and tell us what",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("picture is shown underneath the actual disc?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=56 And negStage=0 And negTim>850 And negTim<1150
  PassTheMic(2,0,1)
  OutlineS("Fetch it from your locker now, and tell us how",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("many MDickie logos are displayed on the disc?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=57 And negStage=0 And negTim>850 And negTim<1150
  PassTheMic(2,0,1)
  OutlineS("Dig it out now, and tell us what's in the BOTTOM",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("screenshot on the back of the game's box?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=58 And negStage=0 And negTim>850 And negTim<1150
  PassTheMic(2,0,1)
  OutlineS("Fetch it from your locker now, and tell us how many",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("screenshots are displayed on the back of the box?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negTopic=59 And negStage=0 And negTim>850 And negTim<1150
  PassTheMic(2,0,1)
  OutlineS("Fetch the box now, and tell us which company is used",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("in the screenshot of a NEWS EVENT on the back?",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 ;results
 If negStage=0 And negTim>1175 Then negStage=1
 If negStage=2 And negTim>25 And negVerdict=correct
  PassTheMic(2,0,0)
  OutlineS("Yes, that's correct! Thanks for co-operating with us.",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Don't worry; we'll catch the real culprit soon enough...",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
 If negStage=2 And negTim>25 And negVerdict<>correct
  PassTheMic(2,0,1) : ChannelPitch chSong,40000
  If charged=0 
   PlaySound sCrowd(3) : PlaySound sCash : gamSalary(slot)=0 : charged=1
   charPop(gamChar(slot))=charPop(gamChar(slot))/2
   charRep(gamChar(slot))=charRep(gamChar(slot))/2
  EndIf
  OutlineS("So you think the MPire deserves to be ripped off?!",x,y,r1,g1,b1,r2,g2,b2)
  OutlineS("Fine! Let's see how you like working for NOTHING!",x,y+35,r1,g1,b1,r2,g2,b2)
 EndIf
EndIf
;OPTION BOXES
If negStage=1 And negVerdict=0
 SetFont font1
 PassTheMic(1,0,-1)
 DrawBox(1,x,y,1,0)
 DrawOption(1,x,y,optionA$,"",0)
 DrawBox(2,x,y+35,1,0)
 DrawOption(2,x,y+35,optionB$,"",0)
EndIf
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
;free entities
ChannelVolume chSong,1	
FreeEntity arena
FreeTexture tPicture
FreeEntity dummy
FreeEntity light
FreeEntity cam 
FreeEntity camPivot
For cyc=1 To no_plays
 FreeEntity p(cyc)
Next
For cyc=1 To 6
 FreeEntity i(cyc)
Next
;released from fed
If negTopic=5 Or negTopic=31 Or (negTopic=19 And negVerdict=1) Or (negTopic=48 And negVerdict=-1)
 Trade(gamChar(slot),fed,7) : gamRole(slot)=1
 gamContract(slot)=0 : gamSalary(slot)=0
 gamClauseImage(slot)=1 : gamClausePerform(slot)=0
 gamClauseHealth(slot)=0 : gamClauseTrain(slot)=0
 ResetSchedule(GetDate())
EndIf
;go to hollywood
If negTopic=30 And negVerdict=1
 Trade(gamChar(slot),fed,8) : gamRole(slot)=1
 gamContract(slot)=0 : gamSalary(slot)=100
 gamClauseImage(slot)=1 : gamClausePerform(slot)=0
 gamClauseHealth(slot)=0 : gamClauseTrain(slot)=0
 ResetSchedule(GetDate())
EndIf
;steroid boost
If (negTopic=28 Or negTopic=29) And negVerdict=1
 charStr(gamChar(slot))=charStr(gamChar(slot))+Rnd(5,15)
 charSkl(gamChar(slot))=charSkl(gamChar(slot))+Rnd(1,10)
 charAgl(gamChar(slot))=charAgl(gamChar(slot))+Rnd(1,10)
 charStam(gamChar(slot))=charStam(gamChar(slot))+Rnd(1,10)
 charTough(gamChar(slot))=charTough(gamChar(slot))+Rnd(1,10)
 CheckStatLimits(gamChar(slot))
EndIf
;trading based on your opinion
If negTopic=46 And negVerdict=-1 Then Trade(pChar(4),fed,7)
If negTopic=47 And negVerdict=1 Then Trade(pChar(4),charFed(pChar(4)),fed)
;proceed
screen=17
If gamResult(slot,GetDate())>-2 Then screen=21 ;ensure end night
If negTopic=1 And negVerdict=1 Then screen=26 ;retire 
If negTopic=25 Then screen=26 ;expelled
SaveChars()
SaveProgress()
;construct impromptu match
If negTopic=6 And negVerdict=1
 matchPreset=2 : GetMatch() : optManagers=1 : matchPromo=0
 pChar(1)=pChar(2) : pChar(2)=GetNewOpponent() : pChar(3)=GetNewRef()
 screen=3
EndIf
;construct impromptu brawl
If (negTopic=13 And negVerdict=1) Or (negTopic=14 And negVerdict=-1) Or negTopic=15 Or (negTopic=45 And negVerdict=-1)
 matchPreset=0 : GetMatch() : arenaCrowd=0 : matchPromo=0
 pChar(1)=gamChar(slot)
 If negTopic=13 Then pChar(2)=charEnemy(pChar(2))
 If negTopic=15 Then pChar(2)=charEnemy(gamChar(slot))
 screen=3
EndIf
;construct impromptu gang bang
If negVerdict=1 And negTopic=38
 matchPreset=0 : GetMatch() : arenaCrowd=0 : matchPromo=0
 no_wrestlers=4 : no_plays=4 : matchTeams=1
 pChar(1)=gamChar(slot) : pChar(3)=GetNewOpponent()
 screen=3
EndIf
;construct impromptu REF match
If negTopic=18 And negVerdict=1
 matchPreset=2 : GetMatch() : no_refs=1 : no_plays=3 : matchPromo=28 : matchRules=1
 pChar(1)=GetNewOpponent() : pChar(2)=GetNewOpponent() : pChar(3)=gamChar(slot)
 screen=3
EndIf
;ensure backstage decoration
If screen=3 And matchOfficial=0
 If no_items<21 Then no_items=21
 itemSelection=items_available+3
 itemLayout=0
EndIf
End Function

;SHOW BANK BALANCE
Function ShowBank()
 SetFont font2
 Outline("Bank:",700,45,80,20,0,255,180,0)
 SetFont font3
 r=250 : g=250 : b=250
 If gamBank(slot)>gamBalance Then r=100 : g=200 : b=100
 If gamBank(slot)<gamBalance Or gamBank(slot)<0 Then r=200 : g=100 : b=100
 Outline("$"+GetFigure$(gamBank(slot)),695,65,0,0,0,r,g,b)
End Function