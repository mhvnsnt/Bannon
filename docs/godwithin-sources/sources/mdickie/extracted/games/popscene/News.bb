;//////////////////////////////////////////////////////////////////////////////
;------------------------- POPSCENE: NEWS & REVIEWS ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;/////////////////////// 14. NEWS PROCESS /////////////////////////////
Function WorldNews()
;reset events
no_events=0
For count=1 To 50
 eEvent(count)=0 : eChar(count)=0 : eFoc(count)=9
 eVariable(count)=0 : eCharged(count)=0
Next
;------- SCAN ROSTER FOR EVENTS ------------
For cyc=1 To labSize(label)
 char=labRoster(label,cyc)
 charEvent(char)=0
 ResetNewValues(char)
 ;CONTRACT ISSUES
 If CharBusy(char)=0
  chance=100-GetValue(char)
  If labSize(5)>30 Or GetValue(char)>70 Then chance=chance/2
  If label=5 Then randy=Rnd(0,chance) Else randy=Rnd(0,10)
  ;renew contract
  If randy=<1 And charContract(char)=0 And labSize(label)<36 And label<>5 Then AddEvent(char,1)
  ;move elsewhere
  If randy=2 And labSize(label)>10 And charContract(char)=0 Then AddEvent(char,2)
  ;released 
  If randy=3 And charContract(char)=0 And labSize(label)>10 And label<>5 And labSize(5)<36 And GetValue(char)<60 And char<>labOwner(label)
   AddEvent(char,3) 
  EndIf
  ;check artist availability
  solo=0 : band=0
  For count=1 To labSize(label)
   guy=labRoster(label,count)
   If CharBusy(guy)=0 And charBand(guy)=0 And guy<>char Then solo=1
   If CharBusy(guy)=0 And charBand(guy)>0 And charBandSize(charBand(guy))<5 And guy<>char Then band=1
  Next
  randy=Rnd(0,600)
  If randy=0 And solo=1 And charBand(char)=0 Then AddEvent(char,5) ;form band
  If randy=1 And band=1 And charBand(char)=0 Then AddEvent(char,6) ;join band
  If randy=2 And charBand(char)>0 Then AddEvent(char,7) ;leave band
 EndIf
 ;reached peak
 If charAge(char)=optOldAge And gamMonth(slot)=1 And gamWeek(slot)=1 Then AddEvent(char,8)
 ;CAREER NOTICES
 If charBand(char)=gamStar(slot)
  ;URGENT : 10-30
  ;return from absence
  If charVacant(char)=0 And charOldVacant(char)>0 Then AddEvent(char,10) 
  ;contract expires soon
  If char<>gamStar(slot) And charContract(char)=1 Then AddEvent(char,11) 
  ;contracted expired!
  If char<>gamStar(slot) And charContract(char)=0 Then AddEvent(char,12)
  ;single expired
  album=gamAlbum(slot)
  If char=gamStar(slot) And albumRelease(slot,album)=>1 And albumRelease(slot,album)=<14 And songValue(slot,album,albumRelease(slot,album))<20
   AddEvent(char,13)
  EndIf
  ;album expired
  If char=gamStar(slot) And albumValue(slot,album)<20 And albumRelease(slot,album)=15
   AddEvent(char,14)
  EndIf
  ;chart position
  charter=0
  For count=1 To 20
   If chartChar(slot,chartList(count))=gamStar(slot) Then charter=count
  Next
  If char=gamStar(slot) And chartPos(slot,chartList(charter))=1 And chartOldPos(slot,chartList(charter))<>1
   AddEvent(char,15) ;gained top spot!
  EndIf
  ;new year!
  If char=gamStar(slot) And gamMonth(slot)=1 And gamWeek(slot)=1 Then AddEvent(char,16)
  ;achieved millionaire status!
  If char=gamStar(slot) And gamMillionaire(slot)=0 And gamBank(slot)>1000000 Then AddEvent(char,17)
  ;RANDOM : 30-60
  ;produce new track
  chance=(6-(gamAtt/18))+(6-charBandSize(gamStar(slot)))
  If chance<1 Then chance=1
  randy=Rnd(-1,chance)
  If CountSongs(album)=0 Then randy=0
  If randy=<0 And char=gamStar(slot) And albumProducing(slot,album)>0 And songState(slot,album,albumProducing(slot,album))=0 And albumState(slot,album)<2
   AddEvent(char,30) 
  EndIf
  ;schedule awards!
  awards=0
  For count=1 To 4
   dater=GetDate()-count
   If dater<0 Then dater=0
   If gamSchedule(slot,dater)=4 Then awards=1
  Next
  For count=GetDate() To 48
   If gamSchedule(slot,GetDate())=4 Then awards=1
  Next
  randy=Rnd(0,15)
  If ((randy=0 And label=<4 And awards=0) Or KeyDown(30)) And char=gamStar(slot) And GetDate()<40
   AddEvent(char,31)
  EndIf
  ;tardiness
  randy=Rnd(0,charAtt(char)*4)
  If (randy=0 Or randy=1) And char<>gamStar(slot) Then AddEvent(char,32) ;failed to turn up
  If (randy=2 Or randy=3) And char<>gamStar(slot) Then AddEvent(char,33) ;turned up drunk
  If randy=4 And char<>gamStar(slot) Then AddEvent(char,34) ;arrested
  randy=Rnd(0,100)
  If randy=<1 And char<>gamStar(slot) Then AddEvent(char,51) ;ill
  If randy=2 And char<>gamStar(slot) Then AddEvent(char,35) ;injured
  ;form relationships
  randy=Rnd(0,charAtt(char))
  If randy=0 And char<>gamStar(slot) And charBandSize(gamStar(slot))>2 Then AddEvent(char,36) ;beef
  randy=Rnd(0,(110-charAtt(char))*2)
  If randy=0 And char<>gamStar(slot) And charBandSize(gamStar(slot))>2 Then AddEvent(char,37) ;friendship
  ;relationship effects
  friend=0 : enemy=0
  For count=1 To 5
   If gamChar(slot,count)>0 And gamChar(slot,count)=charFriend(char) Then friend=1
   If gamChar(slot,count)>0 And gamChar(slot,count)=charEnemy(char) Then enemy=1
  Next
  randy=Rnd(0,charAtt(char))
  If randy=0 And enemy=1 And char<>gamStar(slot) Then AddEvent(char,38) ;in-fighting
  randy=Rnd(0,110-charAtt(char))
  If randy=0 And friend=1 And char<>gamStar(slot) Then AddEvent(char,39) ;friendly assistance
  ;court cases!
  randy=Rnd(0,2)
  If randy=0 And char<>gamStar(slot) And charVariable(char)=2 And charHap(char)<60
   AddEvent(char,40) ;false imprisonment
  EndIf
  ;body image
  randy=Rnd(0,100)
  If randy=0 And charModel(char)>2 And charModel(char)<>9 And charModel(char)<>10 And charModel(char)<>11 
   AddEvent(char,41) ;lose weight
  EndIf
  If randy=1 And charModel(char)<>8 And charModel(char)<>12 Then AddEvent(char,42) ;gain weight
  If randy=2 And charAge(char)<21 Then AddEvent(char,43) ;gain height
  ;booking issues
  randy=Rnd(0,20)
  If randy=0 And char=gamStar(slot) And gamSchedule(slot,GetDate())=1 Then AddEvent(char,44) ;show cancelled
  If randy=1 And char=gamStar(slot) And gamSchedule(slot,GetDate())=1 And gamRep<60 Then AddEvent(char,45) ;banned!
  ;under exposed
  randy=Rnd(0,6)
  If randy=0 And char=gamStar(slot) And gamSchedule(slot,GetDate()-1)=0 And GetDate()>1
   AddEvent(char,46) 
  EndIf
  ;song fluctuations
  negTrack=Rnd(1,14)
  If char=gamStar(slot) And albumState(slot,gamAlbum(slot))<2 And songState(slot,gamAlbum(slot),negTrack)>0
   randy=Rnd(0,20)
   If randy=0 And songPop(slot,gamAlbum(slot),negTrack)<5 Then AddEvent(char,47) ;song gains Pop
   If randy=1 And songPop(slot,gamAlbum(slot),negTrack)>1 Then AddEvent(char,48) ;song loses Pop
   If randy=2 And songArt(slot,gamAlbum(slot),negTrack)<5 Then AddEvent(char,49) ;song gains Art
   If randy=3 And songArt(slot,gamAlbum(slot),negTrack)>1 Then AddEvent(char,50) ;song loses Art
  EndIf
  ;sad to see friend leave
  If charFriend(char)>0 And charVariable(charFriend(char))=1 Then AddEvent(char,52)
  ;individual wanes with absence
  randy=Rnd(0,3)
  If randy=0 And charOldVacant(char)>0 Then AddEvent(char,53) 
 EndIf 
 ;UNIVERSAL EVENTS : 60-90
 ;spontaneous stat improvements >>>>
 randy=Rnd(0,3000)
 If randy=0 And charPop(char)<85 Then AddEvent(char,60) ;popularity
 If randy=1 And charAtt(char)<85 Then AddEvent(char,61) ;attitude
 If charAge(char)<optOldAge
  If randy=2 And charPro(char)<85 Then AddEvent(char,62) ;production
  If randy=3 And charWri(char)<85 Then AddEvent(char,63) ;writing
  If randy=4 And charPer(char)<85 Then AddEvent(char,64) ;performance
  If randy=5 And charTal(char)<85 Then AddEvent(char,65) ;talent
 EndIf
 ;spontaneous stat deteriorations <<<<
 If randy=6 And charPop(char)>60 Then AddEvent(char,66) ;popularity
 If randy=7 And charAtt(char)>40 Then AddEvent(char,67) ;attitude
 If randy=8 And charPro(char)>60 Then AddEvent(char,68) ;production
 If randy=9 And charWri(char)>60 Then AddEvent(char,69) ;writing
 If randy=10 And charPer(char)>60 Then AddEvent(char,70) ;performance
 If randy=11 And charTal(char)>60 Then AddEvent(char,71) ;talent
 ;court cases!
 randy=Rnd(0,2000)
 If randy=0 And CharBusy(char)=0 And charLabel(gamStar(slot))<>5 Then AddEvent(char,72) ;sexual abuse
 randy=Rnd(0,10)
 If randy=0 And CharBusy(char)=0 And charVariable(char)=1 Then AddEvent(char,73) ;unfair dismissal
 If randy=1 And CharBusy(char)=0 And charVariable(char)=1 Then AddEvent(char,79) ;career suicide
 If randy=2 And CharBusy(char)=0 And charVariable(char)=1 And CountSongs(gamAlbum(slot))>0
  AddEvent(char,74) ;ex-employee claims song rights
 EndIf
 randy=Rnd(0,3)
 If randy=0 And charBand(char)<>gamStar(slot) And charVariable(char)=3 And CountSongs(gamAlbum(slot))>0
  AddEvent(char,75) ;buyer claims song rights
 EndIf
 randy=Rnd(0,2000)
 If randy=0 And CharBusy(char)=0 And charLabel(gamStar(slot))<>5 And CountSongs(gamAlbum(slot))>0
  AddEvent(char,76) ;stranger claims song rights
 EndIf 
 randy=Rnd(0,2000)
 If randy=0 And CharBusy(char)=0 And charLabel(gamStar(slot))<>5 And GetGender(gamStar(slot))=0 And GetGender(char)=1
  AddEvent(char,77) ;stranger claims baby!
 EndIf
 randy=Rnd(0,3)
 If randy=0 And CharBusy(char)=0 And charVariable(char)=5 And char=labOwner(label)
  AddEvent(char,78) ;old boss claims rights 
 EndIf
 ;form relationships
 randy=Rnd(0,charAtt(char)*5)
 If randy=0 And char<>gamStar(slot) Then AddEvent(char,80) ;beef
 randy=Rnd(0,500)
 If randy=0 And char<>gamStar(slot) Then AddEvent(char,81) ;friendship
 ;song buyer boosts profile
 randy=Rnd(0,3)
 If randy=0 And charBand(char)<>gamStar(slot) And charVariable(char)=3 Then AddEvent(char,82)
 ;artist declares war on you!
 randy=Rnd(0,charAtt(char)*5)
 If randy=0 And charBand(char)<>gamStar(slot) Then AddEvent(char,83)
 ;!!! deaths !!! : 90+
 If gamFatality=0 And labSize(label)>10 And labSize(6)<20 And (CharBusy(char)=0 Or charBand(char)=gamStar(slot))
  randy=Rnd(-2,6000)
  If charEvent(char)>0 And charBand(char)<>gamStar(slot) Then randy=999 ;block busy guys
  If (randy=<2 And charAge(char)>40) Or charAge(char)>90 Then AddEvent(char,90) ;old age 
  If randy=3 And charAtt(char)<60 Then AddEvent(char,91) ;drug abuse
  If randy=4 And charHap(char)<60 Then AddEvent(char,92) ;suicide
  If randy=5 And charRep(char)<60 And charEnemy(char)>0 Then AddEvent(char,93) ;murder
  If randy=6 Then AddEvent(char,94) ;accident
 EndIf
 ;CHECK NEW VALUES
 CheckNewLimits(char)
Next
;---------- SCAN LABEL FOR NEWS ---------------
randy=Rnd(0,labSize(label))
If randy=0 And labSize(label)<labLimit And label=<4 Then AddEvent(0,4) ;buy talent
randy=Rnd(0,200)
If randy=0 Or labOwner(label)=0 Or charLabel(labOwner(label))<>label Then AddEvent(0,100) ;new owner
;mission reminders
If gamMission(slot)>0 And label=charLabel(gamStar(slot)) Then AddEvent(gamStar(slot),100+gamMission(slot))
;nothing to report!
If no_events=0 Then AddEvent(0,-1) 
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
 ;DrawImage gLogoB,400,65
 DrawImage gLabel(label),400,65  
 ;show profile
 x=170 : y=25
 If eChar(cyc)>0 And gotim>10
  If eChar(cyc)<>gamStar(slot) Then DrawProfile(eChar(cyc),x,y,0)
  If eChar(cyc)=gamStar(slot) Then DrawGamProfile(eChar(cyc),x,y,0)
 EndIf
 ;highlight changes
 If eChar(cyc)>0 And gotim>25 Then HighlightStats(x,y)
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
  ;character display
  If eChar(cyc)>0 And charBand(eChar(cyc))>0
   spot=1
   For count=1 To labSize(label)
    char=labRoster(label,count)
    If charBand(char)=charBand(eChar(cyc)) And char<>eChar(cyc) And spot<5
     spot=spot+1
     If spot=5 Then DrawImage charPhoto(char),580,398
     If spot=4 Then DrawImage charPhoto(char),515,398
     If spot=3 Then DrawImage charPhoto(char),565,399
     If spot=2 Then DrawImage charPhoto(char),530,399     
    EndIf
   Next
  EndIf
  If eChar(cyc)>0 Then DrawImage charPhoto(eChar(cyc)),545,400
  ;relationship issues
  If eEvent(cyc)=80 And charEnemy(eChar(cyc))>0 Then DrawImage charPhoto(charEnemy(eChar(cyc))),458,406
  If eEvent(cyc)=81 And charFriend(eChar(cyc))>0 Then DrawImage charPhoto(charFriend(eChar(cyc))),458,406
  ;stories
  SetFont font(6) : Color 0,0,0
  If eEvent(cyc)=-1
   headline$="IT'S OH SO QUIET"
   Text 405,520,labName$(label)+" have nothing to report...",1,1
  EndIf
  If eEvent(cyc)=1
   headline$="THE SAGA CONTINUES"
   Text 405,508,charName$(eChar(cyc))+" has renewed "+Lower$(His$(g))+" contract with "+labName$(charLabel(eChar(cyc)))+".",1,1
   Text 405,536,He$(g)+"'ll remain on the roster for the next "+charContract(eChar(cyc))+" weeks...",1,1
  EndIf
  If eEvent(cyc)=2
   headline$="MOVING ON"
   Text 405,508,charName$(eChar(cyc))+" has left "+labName$(label),1,1
   Text 405,536,"to pursue a career at "+labName$(charLabel(eChar(cyc)))+"...",1,1
  EndIf
  If eEvent(cyc)=3
   headline$="BACK TO BASICS"
   Text 405,508,charName$(eChar(cyc))+" has been released from "+labName$(label)+".",1,1
   Text 405,536,He$(g)+"'ll be looking for work elsewhere...",1,1
  EndIf
  If eEvent(cyc)=4
   headline$="MONEY TALKS"
   Text 405,508,labName$(label)+" have bought "+charName$(eChar(cyc))+" from",1,1
   Text 405,536,labName$(eVariable(cyc))+" and signed "+Him$(g)+" to a major deal...",1,1
  EndIf
  If eEvent(cyc)=5
   headline$="NEW KIDS ON THE BLOCK"
   Text 405,508,charName$(eChar(cyc))+" has formed a band with "+charName$(eVariable(cyc))+".",1,1
   Text 405,536,"They will now operate under the name '"+charBandName$(eChar(cyc))+"'...",1,1
  EndIf
  If eEvent(cyc)=6
   headline$="STRENGTH IN NUMBERS"
   Text 405,508,charName$(eChar(cyc))+" has given up life as a solo artist",1,1
   Text 405,536,"to join the band '"+charBandName$(charBand(eChar(cyc)))+"'...",1,1
  EndIf
  If eEvent(cyc)=7
   headline$="INDEPENDENCE DAY"
   Text 405,508,charName$(eChar(cyc))+" has left the band '"+charBandName$(eVariable(cyc))+"'",1,1
   Text 405,536,"to pursue a career as a solo artist...",1,1
  EndIf
  If eEvent(cyc)=8
   headline$="OVER THE HILL"
   Text 405,508,"At the age of "+charAge(eChar(cyc))+", "+charName$(eChar(cyc))+" has reached "+Lower$(His$(g))+" peak.",1,1
   Text 405,536,"All "+Lower$(He$(g))+" can do is make the most of "+Lower$(His$(g))+" current skills...",1,1
  EndIf
  ;urgent career incidents
  If eEvent(cyc)=10
   headline$="BUSINESS AS USUAL"
   Text 405,520,charName$(eChar(cyc))+" has returned from "+Lower$(His$(g))+" absence...",1,1
  EndIf
  If eEvent(cyc)=11
   headline$="THE END IS NEAR"
   Text 405,508,charName$(eChar(cyc))+"'s contract expires next week!",1,1
   Text 405,536,"Consider "+Lower$(His$(g))+" future with the group...",1,1
  EndIf
  If eEvent(cyc)=12
   headline$="JUDGEMENT DAY"
   Text 405,508,charName$(eChar(cyc))+"'s contract has expired!",1,1
   Text 405,536,"There'll be a meeting later to discuss "+Lower$(His$(g))+" future...",1,1
  EndIf
  If eEvent(cyc)=13
   headline$="END OF THE LINE"
   Text 405,508,"The single '"+songTitle(slot,gamAlbum(slot),eVariable(cyc))+"' has runs its course",1,1
   Text 405,536,"and must now be withdrawn from sale...",1,1
  EndIf
  If eEvent(cyc)=14
   headline$="END OF THE LINE"
   Text 405,508,"The album '"+albumTitle(slot,gamAlbum(slot))+"' has runs its course",1,1
   Text 405,536,"and must now be withdrawn from sale...",1,1
  EndIf
  If eEvent(cyc)=15
   headline$="TOP OF THE POPS!"
   namer$=songTitle(slot,gamAlbum(slot),albumRelease(slot,gamAlbum(slot)))
   If albumRelease(slot,gamAlbum(slot))=15 Then namer$=albumTitle$(slot,gamAlbum(slot))
   Text 405,508,"Congratulations on reaching the top of the charts",1,1
   Text 405,536,"with the latest record, '"+namer$+"'!",1,1
   If eCharged(cyc)=0 Then PlaySound sArtReact(4) : eCharged(cyc)=1
  EndIf
  If eEvent(cyc)=16
   headline$="HAPPY NEW YEAR!"
   Text 405,508,"A new year is upon us! You are now "+charAge(eChar(cyc))+" years old,",1,1
   Text 405,536,"and have been in the business for "+gamExperience(slot)+" weeks...",1,1
  EndIf
  If eEvent(cyc)=17
   headline$="SHOW ME THE MONEY!"
   Text 405,508,"Congratulations on becoming a MILLIONAIRE! After "+gamExperience(slot)+" weeks in",1,1
   Text 405,536,"the business, you have attained a fortune of $"+GetFigure$(gamBank(slot))+"...",1,1
  EndIf
  ;random career incidents
  If eEvent(cyc)=30
   headline$="NEW MATERIAL"
   Text 405,508,"A new track has been produced for the latest album!",1,1
   Text 405,536,"Head over to the studio to finalize the details...",1,1
   If eCharged(cyc)=0 Then PlaySound sProduce : eCharged(cyc)=1
  EndIf
  If eEvent(cyc)=31
   headline$="BEST OF THE BEST"
   Text 405,508,"The MDickie Awards will take place on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+".",1,1
   If eVariable(cyc)=0 Then Text 405,536,"However, you have not been nominated in any category...",1,1
   If eVariable(cyc)=1 Then Text 405,536,"You have been nominated in the 'Best Single' category!",1,1
   If eVariable(cyc)=2 Then Text 405,536,"You have been nominated in the 'Best Album' category!",1,1
   If eVariable(cyc)=3 Then Text 405,536,"You have been nominated in the 'Best Artist' category!",1,1
   If eVariable(cyc)>0 And eCharged(cyc)=0 Then PlaySound sPopReact(5) : eCharged(cyc)=1
  EndIf
  If eEvent(cyc)=32
   headline$="MISSING IN ACTION"
   Text 405,508,charName$(eChar(cyc))+" has failed to turn up at the studio!",1,1
   Text 405,536,"This week's business will have to go ahead without "+Him$(g)+"...",1,1
  EndIf
  If eEvent(cyc)=33
   headline$="UNDER THE INFLUENCE"
   Text 405,508,charName$(eChar(cyc))+" has turned up to the studio DRUNK!",1,1
   Text 405,536,"Whatever the problem is, "+Lower$(He$(g))+"'s in no state to work...",1,1
  EndIf
  If eEvent(cyc)=34
   headline$="LOCKED DOWN" : ChannelPitch chSong,40000
   Text 405,508,charName$(eChar(cyc))+" has been arrested! "+He$(g)+"'ll be out of",1,1
   Text 405,536,"action for "+charVacant(eChar(cyc))+" weeks while the matter is resolved...",1,1
  EndIf
  If eEvent(cyc)=35
   headline$="NARROW ESCAPE" : ChannelPitch chSong,40000
   Text 405,508,charName$(eChar(cyc))+" has been involved in an accident!",1,1
   Text 405,536,He$(g)+" survived, but "+Lower$(He$(g))+"'ll be in hospital for "+charVacant(eChar(cyc))+" weeks...",1,1
  EndIf
  If eEvent(cyc)=36
   headline$="TROUBLE IN PARADISE"
   Text 405,508,"There's animosity between "+charName$(eChar(cyc))+" and "+charName$(charEnemy(eChar(cyc)))+"!",1,1
   Text 405,536,"They've been bickering with each other at every opportunity...",1,1
  EndIf
  If eEvent(cyc)=37
   headline$="BROTHERLY LOVE"
   Text 405,508,charName$(eChar(cyc))+" and "+charName$(charFriend(eChar(cyc)))+" have become good friends!",1,1
   Text 405,536,"They enjoy each other's company in and out of the studio...",1,1
  EndIf
  If eEvent(cyc)=38
   headline$="CIVIL WAR!"
   Text 405,508,charName$(eChar(cyc))+" has come to blows with "+charName$(charEnemy(eChar(cyc)))+"!",1,1
   Text 405,536,"They both stormed out of the studio following the dispute...",1,1
  EndIf
  If eEvent(cyc)=39
   headline$="BROTHERLY LOVE"
   Text 405,508,charName$(eChar(cyc))+" and "+charName$(charFriend(eChar(cyc)))+" have been working well",1,1
   Text 405,536,"together and have helped each other hone their skills!",1,1
  EndIf
  If eEvent(cyc)=40
   headline$="SLAVE LABOUR" : ChannelPitch chSong,40000
   Text 405,505,charName$(eChar(cyc))+" has taken exception to your leadership!",1,1
   Text 405,530,He$(g)+" claims that you're 'abusing "+Lower$(His$(g))+" human rights', and will",1,1
   Text 405,555,"prove as much in court on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",1,1
  EndIf
  If eEvent(cyc)=41
   headline$="BEAUTIFUL PEOPLE"
   Text 405,508,charName$(eChar(cyc))+" has lost weight after adopting a more",1,1
   Text 405,536,"healthy lifestyle! "+He$(g)+" now feels much better about "+Him$(g)+"self...",1,1
  EndIf
  If eEvent(cyc)=42
   headline$="COACH POTATO"
   Text 405,508,charName$(eChar(cyc))+"'s unhealthy lifestyle has caused "+Him$(g),1,1
   Text 405,536,"to gain weight! The new look has compromised "+Lower$(His$(g))+" appeal...",1,1
  EndIf
  If eEvent(cyc)=43
   headline$="GROWING PAINS"
   Text 405,520,charName$(eChar(cyc))+" has grown an inch, now standing at "+GetHeight$(charHeight(char))+"!",1,1
  EndIf
  If eEvent(cyc)=44
   headline$="NO SHOW" : ChannelPitch chSong,40000
   Text 405,508,"The venue you were scheduled to perform at this week",1,1
   Text 405,536,"has run into a few problems and must cancel the show...",1,1
  EndIf
  If eEvent(cyc)=45
   headline$="RISKY BUSINESS" : ChannelPitch chSong,40000
   Text 405,508,"The venue you were scheduled to perform at this week",1,1
   Text 405,536,"have withdrawn due to your questionable reputation!",1,1
  EndIf
  If eEvent(cyc)=46
   headline$="KEEPING UP APPEARANCES"
   Text 405,508,"Your recent lack of exposure on the road",1,1
   Text 405,536,"has caused your popularity to wane...",1,1
  EndIf
  If eEvent(cyc)=47
   headline$="AN ACQUIRED TASTE"
   Text 405,508,"In hindsight, the song '"+songTitle$(slot,gamAlbum(slot),eVariable(cyc))+"' is",1,1
   Text 405,536,"more entertaining than it was given credit for!",1,1
  EndIf
  If eEvent(cyc)=48
   headline$="THE TEST OF TIME"
   Text 405,508,"In hindsight, the song '"+songTitle$(slot,gamAlbum(slot),eVariable(cyc))+"' isn't",1,1
   Text 405,536,"as entertaining as it was given credit for...",1,1
  EndIf
  If eEvent(cyc)=49
   headline$="AN ACQUIRED TASTE"
   Text 405,508,"In hindsight, the song '"+songTitle$(slot,gamAlbum(slot),eVariable(cyc))+"' is",1,1
   Text 405,536,"more artistic than it was given credit for!",1,1
  EndIf
  If eEvent(cyc)=50
   headline$="THE TEST OF TIME"
   Text 405,508,"In hindsight, the song '"+songTitle$(slot,gamAlbum(slot),eVariable(cyc))+"' isn't",1,1
   Text 405,536,"as artistic as it was given credit for...",1,1
  EndIf
  If eEvent(cyc)=51
   headline$="UNDER THE WEATHER"
   Text 405,508,charName$(eChar(cyc))+" is suffering from a slight illness.",1,1
   Text 405,536,He$(g)+" won't be available to work until next week...",1,1
  EndIf
  If eEvent(cyc)=52
   headline$="MISSING YOU"
   Text 405,508,charName$(eChar(cyc))+" was sad to see "+charName$(charFriend(eChar(cyc)))+" go.",1,1
   Text 405,536,"They had become good friends while they worked together...",1,1
  EndIf
  If eEvent(cyc)=53
   headline$="KEEPING UP APPEARANCES"
   Text 405,508,charName$(eChar(cyc))+"'s recent lack of exposure has",1,1
   Text 405,536,"caused "+Lower$(His$(g))+" popularity to wane...",1,1
  EndIf
  ;universal events
  If eEvent(cyc)=60
   headline$="THE NEXT BIG THING"
   Text 405,508,charName$(eChar(cyc))+" has been hyped up by the press!",1,1
   Text 405,536,"The positive publicity has generated quite a buzz...",1,1
  EndIf
  If eEvent(cyc)=61
   headline$="THAT'S THE SPIRIT!"
   Text 405,508,charName$(eChar(cyc))+" has developed quite a passion!",1,1
   Text 405,536,He$(g)+"'s vowed to put more effort into "+Lower$(His$(g))+" career...",1,1
  EndIf
  If eEvent(cyc)=62
   headline$="TIME TO SHINE"
   Text 405,508,charName$(eChar(cyc))+" has been putting a lot of effort into",1,1
   Text 405,536,Lower$(His$(g))+" production skills and has improved considerably!",1,1
  EndIf
  If eEvent(cyc)=63
   headline$="TIME TO SHINE"
   Text 405,508,charName$(eChar(cyc))+" has been putting a lot of effort into",1,1
   Text 405,536,Lower$(His$(g))+" writing skills and has improved considerably!",1,1
  EndIf
  If eEvent(cyc)=64
   headline$="TIME TO SHINE"
   Text 405,508,charName$(eChar(cyc))+" has been putting a lot of effort into",1,1
   Text 405,536,Lower$(His$(g))+" performance skills and has improved considerably!",1,1
  EndIf
  If eEvent(cyc)=65
   headline$="TIME TO SHINE"
   Text 405,508,charName$(eChar(cyc))+" has been putting a lot of effort into",1,1
   Text 405,536,"honing "+Lower$(His$(g))+" talent and has improved considerably!",1,1
  EndIf
  If eEvent(cyc)=66
   headline$="OUT OF FASHION"
   Text 405,508,charName$(eChar(cyc))+" has been criticised by the press.",1,1
   Text 405,536,"The negative publicity has tarnished "+Lower$(His$(g))+" appeal...",1,1
  EndIf
  If eEvent(cyc)=67
   headline$="OFF THE RAILS"
   Text 405,508,charName$(eChar(cyc))+" seems to be losing "+Lower$(His$(g))+" passion.",1,1
   Text 405,536,He$(g)+"'s more troublesome and unhappy than usual...",1,1
  EndIf
  If eEvent(cyc)=68
   headline$="FADED STAR"
   Text 405,508,charName$(eChar(cyc))+" seems to be losing "+Lower$(His$(g))+" production",1,1
   Text 405,536,"skills. "+He$(g)+"'s a shadow of "+Lower$(His$(g))+" former self...",1,1
  EndIf
  If eEvent(cyc)=69
   headline$="FADED STAR"
   Text 405,508,charName$(eChar(cyc))+" seems to be losing "+Lower$(His$(g))+" writing",1,1
   Text 405,536,"skills. "+He$(g)+"'s a shadow of "+Lower$(His$(g))+" former self...",1,1
  EndIf
  If eEvent(cyc)=70
   headline$="FADED STAR"
   Text 405,508,charName$(eChar(cyc))+" seems to be losing "+Lower$(His$(g))+" performance",1,1
   Text 405,536,"skills. "+He$(g)+"'s a shadow of "+Lower$(His$(g))+" former self...",1,1
  EndIf
  If eEvent(cyc)=71
   headline$="FADED STAR"
   Text 405,508,charName$(eChar(cyc))+" seems to be losing "+Lower$(His$(g))+" talent.",1,1
   Text 405,536,He$(g)+"'s a shadow of "+Lower$(His$(g))+" former self...",1,1
  EndIf
  If eEvent(cyc)=72
   headline$="ABUSE ACCUSATIONS" : ChannelPitch chSong,40000
   Text 405,505,charName$(eChar(cyc))+" has accused you of sexual abuse?!",1,1
   Text 405,530,"The matter will go to court on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"",1,1
   Text 405,555,"and should be resolved then...",1,1
  EndIf
  If eEvent(cyc)=73
   headline$="UNFAIR DISMISSAL" : ChannelPitch chSong,40000
   Text 405,505,charName$(eChar(cyc))+" has accused you of unfair dismissal!",1,1
   Text 405,530,"The former employee has arranged for the matter to be",1,1
   Text 405,555,"resolved in court on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",1,1
  EndIf
  If eEvent(cyc)=74
   headline$="FINDERS KEEPERS" : ChannelPitch chSong,40000
   Text 405,505,"Former employee, "+charName$(eChar(cyc))+", has claimed the rights",1,1
   Text 405,530,"to a song from '"+albumTitle$(slot,gamAlbum(slot))+"'! The matter will be",1,1
   Text 405,555,"resolved in court on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",1,1
  EndIf
  If eEvent(cyc)=75
   headline$="CUSTODY BATTLE" : ChannelPitch chSong,40000
   Text 405,505,charName$(eChar(cyc))+" is claiming exclusive rights to",1,1
   Text 405,530,"the song that was sold! The situation will be resolved at",1,1
   Text 405,555,"a court hearing on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",1,1
  EndIf
  If eEvent(cyc)=76
   headline$="FREE SAMPLES" : ChannelPitch chSong,40000
   Text 405,505,charName$(eChar(cyc))+" claims that you sampled one of",1,1
   Text 405,530,Lower$(His$(g))+" tracks on the latest album! The matter will be",1,1
   Text 405,555,"resolved in court on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",1,1
  EndIf
  If eEvent(cyc)=77
   headline$="THE KID IS NOT MY SON" : ChannelPitch chSong,40000
   Text 405,505,charName$(eChar(cyc))+" claims that you're the father of",1,1
   Text 405,530,"her child and have neglected your responsibilties! The",1,1
   Text 405,555,"matter will go to court on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",1,1
  EndIf
  If eEvent(cyc)=78
   headline$="DON'T CROSS THE BOSS" : ChannelPitch chSong,40000
   Text 405,505,charName$(eChar(cyc))+" claims that your current material",1,1
   Text 405,530,"is a product of "+labName$(label)+"! "+He$(g)+"'ll present",1,1
   Text 405,555,Lower$(His$(g))+" case in court on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",1,1
  EndIf
  If eEvent(cyc)=79
   headline$="CAREER SUICIDE" : ChannelPitch chSong,40000
   Text 405,505,charName$(eChar(cyc))+" claims that "+Lower$(His$(g))+" career was ruined",1,1
   Text 405,530,"under your management! "+He$(g)+"'s requesting compensation at",1,1
   Text 405,555,"a court hearing on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",1,1
  EndIf
  If eEvent(cyc)=80
   headline$="BAD BLOOD" : v=charEnemy(eChar(cyc))
   Text 405,508,charName$(eChar(cyc))+" of "+labName$(label)+" has developed a",1,1
   Text 405,536,"heated feud with "+charName$(v)+" of "+labName$(charLabel(v))+"...",1,1
  EndIf
  If eEvent(cyc)=81
   headline$="MUTUAL ADMIRATION" : v=charFriend(eChar(cyc))
   Text 405,508,charName$(eChar(cyc))+" of "+labName$(label)+" has become good",1,1
   Text 405,536,"friends with "+charName$(v)+" of "+labName$(charLabel(v))+"...",1,1
  EndIf
  If eEvent(cyc)=82
   headline$="GLOBAL DOMINATION"
   Text 405,508,charName$(eChar(cyc))+"'s use of the song '"+songTitle$(slot,gamAlbum(slot),gamSongSold(slot))+"'",1,1
   Text 405,536,"has been very well received - and should boost your profile!",1,1
  EndIf
  If eEvent(cyc)=83
   headline$="FIGURE OF FUN"
   Text 405,508,charName$(eChar(cyc))+" has taken exception to your act!",1,1
   Text 405,536,He$(g)+" regularly mocks you in the lyrics of "+Lower$(His$(g))+" songs...",1,1
  EndIf
  ;fatalities
  If eEvent(cyc)=90
   headline$="VETERAN PASSES AWAY" : ChannelPitch chSong,40000
   Text 405,505,charName$(eChar(cyc))+" was found dead in "+Lower$(His$(g))+" hotel room last night.",1,1
   Text 405,530,"The "+charAge(eChar(cyc))+" year old is thought to have died of natural causes.",1,1
   Text 405,555,His$(g)+" contribution to the music industry will never be forgotten...",1,1
  EndIf
  If eEvent(cyc)=91
   headline$="OVERDOSE TRAGEDY" : ChannelPitch chSong,40000
   Text 405,505,charName$(eChar(cyc))+" was found dead in "+Lower$(His$(g))+" hotel room last night.",1,1
   Text 405,530,"The "+charAge(eChar(cyc))+" year old is thought to have died of a drug overdose.",1,1
   Text 405,555,His$(g)+" notoriously wild lifestyle finally caught up with "+Him$(g)+"...",1,1
  EndIf
  If eEvent(cyc)=92
   headline$="SUICIDE SHOCK" : ChannelPitch chSong,40000
   Text 405,505,charName$(eChar(cyc))+" was found dead in "+Lower$(His$(g))+" hotel room last night.",1,1
   Text 405,530,"The "+charAge(eChar(cyc))+" year old was becoming increasingly disenchanted",1,1
   Text 405,555,"with "+Lower$(His$(g))+" life, and is thought to have committed suicide...",1,1
  EndIf
  If eEvent(cyc)=93
   headline$="GANGLAND KILLING" : ChannelPitch chSong,40000
   Text 405,505,charName$(eChar(cyc))+" has been found dead on the streets near "+Lower$(His$(g))+" home.",1,1
   Text 405,530,"The "+charAge(eChar(cyc))+" year old was shot nine times, in what is believed to be a",1,1
   Text 405,555,"gangland killing. "+His$(g)+" death follows a dispute with '"+charName$(charEnemy(eChar(cyc)))+"'...",1,1
  EndIf
  If eEvent(cyc)=94
   headline$="GONE TOO SOON" : ChannelPitch chSong,40000
   Text 405,505,charName$(eChar(cyc))+" has been involved in a serious accident.",1,1
   Text 405,530,He$(g)+" was rushed to hospital, but surgeons couldn't resuscitate "+Him$(g)+".",1,1
   Text 405,555,charName$(eChar(cyc))+" has died as a result of "+Lower$(His$(g))+" injuries. "+He$(g)+" was "+charAge(eChar(cyc))+"...",1,1
  EndIf
  ;labels
  If eEvent(cyc)=100
   headline$="NEW KING IN TOWN"
   Text 405,508,charName$(eChar(cyc))+" has been appointed as the",1,1
   Text 405,536,"new boss of "+labName$(label)+"...",1,1
  EndIf
  If eEvent(cyc)=101
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to attain a",1,1
   Text 405,536,"popularity rating of "+gamTarget(slot)+"%...",1,1
  EndIf
  If eEvent(cyc)=102
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to attain a",1,1
   Text 405,536,"reputation rating of "+gamTarget(slot)+"%...",1,1
  EndIf
  If eEvent(cyc)=103
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to bring your",1,1
   Text 405,536,"bank balance up to $"+GetFigure$(gamTarget(slot))+"...",1,1
  EndIf
  If eEvent(cyc)=104
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to secure the services",1,1
   Text 405,536,"of an artist called '"+charName$(gamTarget(slot))+"'...",1,1
  EndIf
  If eEvent(cyc)=105
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to remove",1,1
   Text 405,536,"'"+charName$(gamTarget(slot))+"' from your act...",1,1
  EndIf
  If eEvent(cyc)=106
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to produce a",1,1
   Text 405,536,"playlist of at least "+gamTarget(slot)+" tracks...",1,1
  EndIf
  If eEvent(cyc)=107
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to produce an",1,1
   Text 405,536,"exceptionally entertaining song...",1,1
  EndIf
  If eEvent(cyc)=108
   headline$="MISSION IMPOSSIBLE"
   Text 405,508,"Remember you're on a mission to produce an",1,1
   Text 405,536,"exceptionally artistic song...",1,1
  EndIf
  If eEvent(cyc)=109
   headline$="MISSION IMPOSSIBLE"
   Text 405,520,"Remember you're on a mission to secure a record deal!",1,1
  EndIf
  If eEvent(cyc)=110
   headline$="MISSION IMPOSSIBLE"
   Text 405,520,"Remember you're on a mission to get out of debt!",1,1
  EndIf
  ;If eEvent(cyc)=2
   ;headline$="THIRD WORLD STORY!"
   ;Text 405,505,charName$(eChar(cyc))+" has been chosen to test this!",1,1
   ;Text 405,530,"After the intro, this line explains a little more.",1,1
   ;Text 405,555,"Naturally, this 3rd line wraps the whole thing up...",1,1
  ;EndIf
  ;display headline
  SetFont font(7) : Color 0,0,0
  Text 405,305,headline$,1,1
 EndIf
 ;inst 
 SetFont font(1)
 If gotim>50 Then Outline(">>> CLICK or ESCAPE to proceed >>>",400,580,130,130,130,255,255,255)
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;reset destinies
If label=>5
 For char=1 To no_chars
  charVariable(char)=0
 Next
EndIf
;proceed
label=label+1
If label=6
 PlaySound sMenuGo 
 SaveChars()
 SaveWorld()
 SaveProgress()
 screen=8
 If gamFatality=gamStar(slot) Then screen=17
 If screen=8 Then RiskMeetings() 
Else 
 PlaySound sMenuSelect
 screen=14
EndIf
End Function

;--------- ADD AN EVENT TO THE STACK ------------------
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
   charNewAtt(char)=charNewAtt(char)+Rnd(0,5)
   charNewHap(char)=charNewHap(char)+Rnd(1,5)
   eFoc(no_events)=1 
  EndIf
  ;move elsewhere
  If event=2 
   Repeat
    newlab=Rnd(1,4) : its=its+1
   Until (newlab<>label And labSize(newlab)<labLimit) Or its>1000
   Trade(char,newlab,1)
   GetNewContract(char)
   charNewAtt(char)=charNewAtt(char)+Rnd(0,5)
   If charNewHap(char)<50 Then charNewHap(char)=50
   charNewHap(char)=charNewHap(char)+Rnd(1,5)
   eFoc(no_events)=1 
  EndIf
  ;released
  If event=3
   Trade(char,5,1)
   GetNewContract(char)
   charNewPop(char)=charNewPop(char)-Rnd(0,5)
   charNewRep(char)=charNewRep(char)-Rnd(0,5)
   charNewAtt(char)=charNewAtt(char)-Rnd(0,5)
   charNewHap(char)=charNewHap(char)-(charNewHap(char)/3)
   eFoc(no_events)=1 
  EndIf
  ;buy talent
  If event=4 
   Repeat
    its=its+1 : satisfied=1 : char=Rnd(1,no_chars)
    If CharBusy(char) Or char=labOwner(charLabel(char)) Then satisfied=0
    If charLabel(char)=label Or charLabel(char)=6 Then satisfied=0
    If labSize(charLabel(char))<20 Then satisfied=0
    If charContract(char)=0 And its<200 Then satisfied=0
    If charContract(char)>30 And its<200 Then satisfied=0
    If charBand(char)>0 And its<200 Then satisfied=0
    If charEvent(char)>0 And its<200 Then satisfied=0
   Until satisfied=1 Or its>1000
   eVariable(no_events)=charLabel(char)
   Trade(char,label,1)
   GetNewContract(char)
   ResetNewValues(char)
   charNewAtt(char)=charNewAtt(char)+Rnd(0,5)
   If charNewHap(char)<50 Then charNewHap(char)=50
   charNewHap(char)=charNewHap(char)+Rnd(1,10)
   CheckNewLimits(char)
   eChar(no_events)=char
   eFoc(no_events)=1 
  EndIf
  ;form band
  If event=5 
   Repeat 
    its=its+1 : mate=labRoster(label,Rnd(1,labSize(label)))
   Until (CharBusy(mate)=0 And charBand(mate)=0 And mate<>char) Or its>1000
   charBand(char)=char
   charBand(mate)=char
   charBandSize(char)=2
   charBandName$(char)=GetBandName$()
   charNewAtt(char)=charNewAtt(char)+Rnd(0,5)
   charNewHap(char)=charNewHap(char)+Rnd(0,5)
   eVariable(no_events)=mate
   eFoc(no_events)=1 
  EndIf
  ;join band
  If event=6 
   Repeat 
    its=its+1 : mate=labRoster(label,Rnd(1,labSize(label)))
   Until (CharBusy(mate)=0 And charBand(mate)>0 And charBandSize(charBand(mate))<5 And mate<>char) Or its>1000
   charBand(char)=charBand(mate)
   charNewAtt(char)=charNewAtt(char)+Rnd(0,5)
   charNewHap(char)=charNewHap(char)+Rnd(0,5) 
   eFoc(no_events)=1 
  EndIf
  ;leave band
  If event=7 
   eVariable(no_events)=charBand(char)
   charBand(char)=0
   If eVariable(no_events)=char Then ReconstructBand(char)
   charNewAtt(char)=charNewAtt(char)+Rnd(-5,5)
   charNewHap(char)=charNewHap(char)+Rnd(-10,10) 
   eFoc(no_events)=1 
  EndIf
  ;reached peak
  If event=8 Then charNewHap(char)=charNewHap(char)-Rnd(1,5) : eFoc(no_events)=1 
  ;URGENT CAREER ISSUES
  ;single expires
  If event=13 
   eVariable(no_events)=albumRelease(slot,gamAlbum(slot))
   songValue(slot,gamAlbum(slot),albumRelease(slot,gamAlbum(slot)))=0
   albumRelease(slot,gamAlbum(slot))=0
   gamSales(slot)=0
  EndIf
  ;album expires
  If event=14 
   albumValue(slot,gamAlbum(slot))=0
   albumRelease(slot,gamAlbum(slot))=0
   gamSales(slot)=0
  EndIf
  ;attained number one!
  If event=15
   labUnlocked(label)=1
   songValue(slot,gamAlbum(slot),albumRelease(slot,gamAlbum(slot)))=songValue(slot,gamAlbum(slot),albumRelease(slot,gamAlbum(slot)))+1
   For count=1 To 5 ;improvements all round
    guy=gamChar(slot,count)
    If guy>0
     charPop(guy)=charPop(guy)+PursueValue(charPop(guy),100)
     charRep(guy)=charRep(guy)+1
     charAtt(guy)=charAtt(guy)+Rnd(0,3)
     charHap(guy)=charHap(guy)+Rnd(1,5) 
     CheckLimits(guy)
    EndIf
   Next
  EndIf
  ;attained millionaire status!
  If event=17 
   gamMillionaire(slot)=1
   charNewHap(char)=charNewHap(char)+Rnd(1,10)
   eFoc(no_events)=1 
  EndIf 
  ;RANDOM CAREER INCIDENTS
  ;new track produced
  If event=30 
   gamProduced=1
   produce=albumProducing(slot,gamAlbum(slot))
   eVariable(no_events)=produce
   songPop(slot,gamAlbum(slot),produce)=DeliverRating(gamPro,5)
   songArt(slot,gamAlbum(slot),produce)=DeliverRating(gamWri,5)
   songStyle(slot,gamAlbum(slot),produce)=2
   songTone(slot,gamAlbum(slot),produce)=charEyes(gamStar(slot))
   songState(slot,gamAlbum(slot),produce)=1
   albumProducing(slot,gamAlbum(slot))=0
   AutoProduce() 
  EndIf
  ;schedule awards
  If event=31
   GetNextDate()
   If negDate>48 Then negDate=48
   gamSchedule(slot,negDate)=4
   gamCommitment(slot,negDate)=0
   If gamPop>60 ;find nominations
    randy=Rnd(1,3)
    If randy=1 And albumRelease(slot,gamAlbum(slot))=>1 And albumRelease(slot,gamAlbum(slot))=<14 Then gamCommitment(slot,negDate)=1 ;single
    If randy=2 And albumRelease(slot,gamAlbum(slot))=15 Then gamCommitment(slot,negDate)=2 ;album
    If randy=3 Then gamCommitment(slot,negDate)=3 ;band
   EndIf
   eVariable(no_events)=gamCommitment(slot,negDate)
  EndIf
  ;tardiness
  If event=32 Or event=33
   charNewRep(char)=charNewRep(char)-Rnd(1,5)
   charNewAtt(char)=charNewAtt(char)-Rnd(1,5)
   charNewHap(char)=charNewHap(char)-Rnd(1,5)
   charVacant(char)=1
   eFoc(no_events)=1
  EndIf
  ;arrested
  If event=34
   charNewRep(char)=charRep(char)/2
   charNewAtt(char)=charNewAtt(char)-Rnd(1,10)
   charNewHap(char)=charNewHap(char)-Rnd(1,10)
   charVacant(char)=Rnd(1,10)
   eFoc(no_events)=1
  EndIf
  ;ill
  If event=51
   charNewHap(char)=charNewHap(char)-Rnd(1,5)
   charNewPro(char)=charNewPro(char)-Rnd(0,1)
   charNewWri(char)=charNewWri(char)-Rnd(0,1)
   charNewPer(char)=charNewPer(char)-Rnd(0,1)
   charNewTal(char)=charNewTal(char)-Rnd(0,1)
   charVacant(char)=1
   eFoc(no_events)=1
  EndIf
  ;injured
  If event=35
   charNewHap(char)=charNewHap(char)-Rnd(1,10)
   charNewPro(char)=charNewPro(char)-1
   charNewWri(char)=charNewWri(char)-1
   charNewPer(char)=charNewPer(char)-Rnd(1,5)
   charNewTal(char)=charNewTal(char)-Rnd(1,5)
   charVacant(char)=Rnd(1,10)
   eFoc(no_events)=1
  EndIf
  ;beef with bandmate
  If event=36
   Repeat
    v=gamChar(slot,Rnd(1,5))
   Until v>0 And v<>char
   BecomeEnemies(char,v)
   charNewRep(char)=charNewRep(char)-1
   charNewAtt(char)=charNewAtt(char)-Rnd(1,5)
   charNewHap(char)=charNewHap(char)-Rnd(1,5)
   eFoc(no_events)=1
  EndIf
  ;friendship with bandmate
  If event=37
   Repeat
    v=gamChar(slot,Rnd(1,5))
   Until v>0 And v<>char
   BecomeFriends(char,v)
   charNewRep(char)=charNewRep(char)+1
   charNewAtt(char)=charNewAtt(char)+Rnd(1,5)
   charNewHap(char)=charNewHap(char)+Rnd(1,5)
   eFoc(no_events)=1
  EndIf
  ;in-fighting
  If event=38
   v=charEnemy(char)
   charNewRep(char)=charNewRep(char)-Rnd(1,5)
   charNewAtt(char)=charNewAtt(char)-Rnd(1,5)
   charNewHap(char)=charNewHap(char)-Rnd(1,10)
   charRep(v)=charRep(v)-Rnd(1,5)
   charAtt(v)=charAtt(v)-Rnd(1,5)
   charHap(v)=charHap(v)-Rnd(1,10)
   charVacant(char)=1 : charVacant(v)=1
   eFoc(no_events)=1
  EndIf
  ;friendly assistance
  If event=39
   v=charFriend(char)
   charNewAtt(char)=charNewAtt(char)+1
   charNewHap(char)=charNewHap(char)+Rnd(1,5)
   charNewPro(char)=charNewPro(char)+1
   charNewWri(char)=charNewWri(char)+1
   charNewPer(char)=charNewPer(char)+1
   charNewTal(char)=charNewTal(char)+1
   charAtt(v)=charAtt(v)+1
   charHap(v)=charHap(v)+Rnd(1,5)
   charPro(v)=charPro(v)+1
   charWri(v)=charWri(v)+1
   charPer(v)=charPer(v)+1
   charTal(v)=charTal(v)+1
   eFoc(no_events)=1
  EndIf
  ;internal court cases
  If event=40 Then ScheduleCourtCase(char,7) ;refused leave
  ;lose weight
  If event=41
   If charModel(char)=<6 Then newbie=1
   If charModel(char)=7 Then newbie=4
   If charModel(char)=8 Then newbie=7
   If charModel(char)=12 Then newbie=9
   charModel(char)=newbie
   charNewPop(char)=charNewPop(char)+1
   charNewRep(char)=charNewRep(char)+Rnd(1,5)
   charNewAtt(char)=charNewAtt(char)+Rnd(1,5)
   charNewHap(char)=charNewHap(char)+Rnd(1,5)
   eFoc(no_events)=1
  EndIf 
  ;gain weight
  If event=42
   If charModel(char)=<2 Then newbie=4
   If charModel(char)=>3 And charModel(char)=<6 Then newbie=7
   If charModel(char)=7 Then newbie=8
   If charModel(char)=>9 Then newbie=12
   charModel(char)=newbie
   charNewPop(char)=charNewPop(char)-1
   charNewRep(char)=charNewRep(char)-Rnd(1,5)
   charNewAtt(char)=charNewAtt(char)-Rnd(1,5)
   charNewHap(char)=charNewHap(char)-Rnd(1,5)
   eFoc(no_events)=1
  EndIf 
  ;gain height
  If event=43
   charHeight(char)=charHeight(char)+1
   charNewHap(char)=charNewHap(char)+Rnd(1,5)
   eFoc(no_events)=1
  EndIf 
  ;show cancelled
  If event=44 Or event=45 Then gamSchedule(slot,GetDate())=0 
  ;under exposed
  If event=46
   For count=1 To 5
    guy=gamChar(slot,count)
    If guy>0
     charPop(guy)=charPop(guy)-1
     charHap(guy)=charHap(guy)-1
    EndIf
   Next
  EndIf 
  ;song fluctuations
  If event=>47 And event=<50 Then eVariable(no_events)=negTrack ;store track
  If event=47 Then songPop(slot,gamAlbum(slot),negTrack)=songPop(slot,gamAlbum(slot),negTrack)+1 ;gain Pop
  If event=48 Then songPop(slot,gamAlbum(slot),negTrack)=songPop(slot,gamAlbum(slot),negTrack)-1 ;lose Pop
  If event=49 Then songArt(slot,gamAlbum(slot),negTrack)=songArt(slot,gamAlbum(slot),negTrack)+1 ;gain Art
  If event=50 Then songArt(slot,gamAlbum(slot),negTrack)=songArt(slot,gamAlbum(slot),negTrack)-1 ;lose Art
  ;sad to see friend leave
  If event=52
   charNewAtt(char)=charNewAtt(char)-Rnd(1,5)
   charNewHap(char)=charNewHap(char)-Rnd(1,5)
   eFoc(no_events)=1
  EndIf
  ;individual wanes with absence
  If event=53
   charNewPop(char)=charNewPop(char)-1
   charNewRep(char)=charNewRep(char)-Rnd(0,1)
   charNewHap(char)=charNewHap(char)-1
   eFoc(no_events)=1
  EndIf
  ;UNIVERSAL EVENTS
  ;spontaneous stat improvements >>>>
  If event=>60 And event=<65 ;standard
   charNewRep(char)=charNewRep(char)+Rnd(0,3)
   charNewAtt(char)=charNewAtt(char)+Rnd(0,3)
   charNewHap(char)=charNewHap(char)+Rnd(1,5)
   eFoc(no_events)=1
  EndIf
  If event=60 Then charNewPop(char)=charNewPop(char)+Rnd(3,15) ;popularity
  If event=61 ;attitude
   charNewRep(char)=charNewRep(char)+Rnd(1,5)
   charNewAtt(char)=charNewAtt(char)+Rnd(3,15)
   charNewHap(char)=charNewHap(char)+Rnd(1,5)
  EndIf
  If event=62 Then charNewPro(char)=charNewPro(char)+Rnd(3,15) ;production
  If event=63 Then charNewWri(char)=charNewWri(char)+Rnd(3,15) ;writing
  If event=64 Then charNewPer(char)=charNewPer(char)+Rnd(3,15) ;performance
  If event=65 Then charNewTal(char)=charNewTal(char)+Rnd(3,15) ;talent
  ;spontaneous stat deteriorations <<<<
  If event=>66 And event=<71 ;standard
   charNewRep(char)=charNewRep(char)-Rnd(0,3)
   charNewAtt(char)=charNewAtt(char)-Rnd(0,3)
   charNewHap(char)=charNewHap(char)-Rnd(1,5)
   eFoc(no_events)=1
  EndIf
  If event=66 Then charNewPop(char)=charNewPop(char)-Rnd(3,15) ;popularity
  If event=67 ;attitude
   charNewRep(char)=charNewRep(char)-Rnd(1,5)
   charNewAtt(char)=charNewAtt(char)-Rnd(3,15)
   charNewHap(char)=charNewHap(char)-Rnd(1,5)
  EndIf
  If event=68 Then charNewPro(char)=charNewPro(char)-Rnd(3,15) ;production
  If event=69 Then charNewWri(char)=charNewWri(char)-Rnd(3,15) ;writing
  If event=70 Then charNewPer(char)=charNewPer(char)-Rnd(3,15) ;performance
  If event=71 Then charNewTal(char)=charNewTal(char)-Rnd(3,15) ;talent
  ;international court cases!
  If event=72 Then ScheduleCourtCase(char,1) ;sexual abuse
  If event=73 Then ScheduleCourtCase(char,2) ;unfair dismissal
  If event=74 Then ScheduleCourtCase(char,3) ;ex-employee claims song rights
  If event=75 Then ScheduleCourtCase(char,4) ;buyer claims song rights
  If event=76 Then ScheduleCourtCase(char,5) ;stranger claims song rights
  If event=77 Then ScheduleCourtCase(char,6) ;stranger claims baby!
  If event=78 Then ScheduleCourtCase(char,8) ;old boss claims rights
  If event=79 Then ScheduleCourtCase(char,9) ;career suicide claim
  ;international beef
  If event=80
   Repeat
    v=Rnd(1,no_chars)
   Until v<>char And charLabel(v)<>6 And char<>gamStar(slot)
   BecomeEnemies(char,v)
   charNewRep(char)=charNewRep(char)-Rnd(1,5)
   charNewAtt(char)=charNewAtt(char)-Rnd(1,5)
   charNewHap(char)=charNewHap(char)-Rnd(1,5)
   eFoc(no_events)=1
  EndIf
  ;international friendship
  If event=81
   Repeat
    v=Rnd(1,no_chars)
   Until v<>char And charLabel(v)<>6 And char<>gamStar(slot)
   BecomeFriends(char,v)
   charNewRep(char)=charNewRep(char)+Rnd(1,5)
   charNewAtt(char)=charNewAtt(char)+Rnd(1,5)
   charNewHap(char)=charNewHap(char)+Rnd(1,5)
   eFoc(no_events)=1
  EndIf
  ;song use boosts profile
  If event=82
   songValue(slot,gamAlbum(slot),gamSongSold(slot))=songValue(slot,gamAlbum(slot),gamSongSold(slot))+1
   albumValue(slot,gamAlbum(slot))=albumValue(slot,gamAlbum(slot))+1
   For count=1 To 5
    guy=gamChar(slot,count)
    If guy>0
     charPop(guy)=charPop(guy)+PursueValue(charPop(guy),100)
     charHap(guy)=charHap(guy)+Rnd(1,5) 
     CheckLimits(guy)
    EndIf
   Next
  EndIf
  ;artist declares war!
  If event=83
   BecomeEnemies(char,gamStar(slot))
   charNewPop(char)=charNewPop(char)+1
   charNewRep(char)=charNewRep(char)-Rnd(1,5)
   charNewAtt(char)=charNewAtt(char)-Rnd(1,5)
   For count=1 To 5
    guy=gamChar(slot,count)
    If guy>0
     charPop(guy)=charPop(guy)-1
     charRep(guy)=charRep(guy)-1
     charHap(guy)=charHap(guy)-1
    EndIf
   Next
   eFoc(no_events)=1
  EndIf
  ;fatalities
  If event=>90 And event=<94
   gamFatality=char
   Trade(char,6,1)
   For count=1 To 5
    If char=gamChar(slot,count) Then gamChar(slot,count)=0
   Next
  EndIf
  ;LABEL ISSUES
  ;new owner
  If event=100 
   Repeat 
    its=its+1 : char=labRoster(label,Rnd(1,labSize(label)))
   Until (CharBusy(char)=0 And char<>labOwner(label)) Or its>1000
   ResetNewValues(char)
   labOwner(label)=char
   charNewAtt(char)=charNewAtt(char)+Rnd(0,5)
   charNewHap(char)=charNewHap(char)+Rnd(1,10)
   charContract(char)=charContract(char)+20
   CheckNewLimits(char)
   If label=charLabel(gamStar(slot)) Then gamMission(slot)=0
   eChar(no_events)=char
   eFoc(no_events)=1 
  EndIf
 EndIf ;if room
End Function

;SCHEDULE COURT CASE
Function ScheduleCourtCase(char,topic)
 GetNextDate()
 If negDate=0 Or negDate>48 Then negDate=48 : negWeek=4 : negMonth=12
 gamSchedule(slot,negDate)=5
 gamLocation(slot,negDate)=topic ;topic
 gamCommitment(slot,negDate)=char ;character
 BecomeEnemies(gamStar(slot),char)
End Function

;GENERATE NEW CONTRACT
Function GetNewContract(char)
 ;get royalty rights
 negWorth=GetValue(char)
 If charLabel(char)=5 Then negWorth=negWorth/2
 ;assign points
 charRoyalsA(char)=0
 charRoyalsB(char)=0
 charRoyalsC(char)=0
 For count=1 To negWorth
  randy=Rnd(1,4)
  If randy=1 Or (randy=4 And charLabel(char)=<2) Then charRoyalsA(char)=charRoyalsA(char)+1
  If randy=2 Or (randy=4 And charLabel(char)=3) Then charRoyalsB(char)=charRoyalsB(char)+1
  If randy=3 Or (randy=4 And charLabel(char)=4) Then charRoyalsC(char)=charRoyalsC(char)+1
 Next
 ;novelty labels
 If charLabel(char)=5 Then charRoyalsA(char)=20 : charRoyalsB(char)=50 : charRoyalsC(char)=100
 If charLabel(char)=6 Then charRoyalsA(char)=0 : charRoyalsB(char)=0 : charRoyalsC(char)=0
 ;generate contract
 charContract(char)=Rnd(5,50)
 If charLabel(char)=>5 And char<>labOwner(charLabel(char)) Then charContract(char)=0
End Function

;AUTOMATICALLY PRODUCE NEXT TRACK
Function AutoProduce()
 If CountSongs(gamAlbum(slot))<8
  For count=1 To 14
   If songState(slot,gamAlbum(slot),count)=0 And albumProducing(slot,gamAlbum(slot))=0
    albumProducing(slot,gamAlbum(slot))=count
   EndIf
  Next
 EndIf
End Function

;***********************************************************************************

;////////////////////// REVIEWS /////////////////////////////
Function Reviews(task) ;1=single, 2=album, 3=performance
;calculate score
If task=1 ;singles
 revPop=songPop(slot,gamAlbum(slot),albumRelease(slot,gamAlbum(slot)))
 revArt=songArt(slot,gamAlbum(slot),albumRelease(slot,gamAlbum(slot)))
EndIf
If task=2 ;albums
 revPop=GetAlbumScore(gamAlbum(slot),0)
 revArt=GetAlbumScore(gamAlbum(slot),1)
EndIf
If task=3 ;performances
 revPop=GetNightScore(entNightPop)
 revArt=GetNightScore(entNightArt)
EndIf
;combine scores
total=revPop+(revArt*2)
If task=1 Then floater#=Float(total)/2.8
If task=>2 Then floater#=Float(total)/2.6
floorer#=Floor(floater#) 
revTotal=Floor(floorer#) 
If revTotal<1 Then revTotal=1
If revTotal>5 Then revTotal=5
;get reviewer!
randy=Rnd(-5,10)
If randy=<1 Then reviewer$="John Osborne"
If randy=2 Then reviewer$="Dan Walker"
If randy=3 Then reviewer$="Gareth May"
If randy=4 Then reviewer$="Paul Epton"
If randy=5 Then reviewer$="Stewart Dearden"
If randy=6 Then reviewer$="Leon O'Mahoney"
If randy=7 Then reviewer$="Gordan Chan"
If randy=8 Then reviewer$="Kevin Vessey"
If randy=9 Then reviewer$="Rachel Cox"
If randy=10 Then reviewer$="Duncan Heath"
;get review thread
revRouteA=Rnd(0,2)
revRouteB=Rnd(0,2)
revRouteC=Rnd(0,2)
;affect singe sales
If stage=1 Or stage=3 Or stage=6 Or stage=8
 release=albumRelease(slot,gamAlbum(slot))
 If task=3 And release=>1 And release=<14 And songPlayed(release)=1
  If revTotal=1 Then songValue(slot,gamAlbum(slot),release)=songValue(slot,gamAlbum(slot),release)-2
  If revTotal=2 Then songValue(slot,gamAlbum(slot),release)=songValue(slot,gamAlbum(slot),release)-1
  If revTotal=3 Then songValue(slot,gamAlbum(slot),release)=songValue(slot,gamAlbum(slot),release)+Rnd(0,1)
  If revTotal=4 Then songValue(slot,gamAlbum(slot),release)=songValue(slot,gamAlbum(slot),release)+1 
  If revTotal=5 Then songValue(slot,gamAlbum(slot),release)=songValue(slot,gamAlbum(slot),release)+2
 EndIf
 ;affect album sales
 If task=3 And release=15
  If revTotal=1 Then albumValue(slot,gamAlbum(slot))=albumValue(slot,gamAlbum(slot))-2
  If revTotal=2 Then albumValue(slot,gamAlbum(slot))=albumValue(slot,gamAlbum(slot))-1
  If revTotal=3 Then albumValue(slot,gamAlbum(slot))=albumValue(slot,gamAlbum(slot))+Rnd(0,1)
  If revTotal=4 Then albumValue(slot,gamAlbum(slot))=albumValue(slot,gamAlbum(slot))+1 
  If revTotal=5 Then albumValue(slot,gamAlbum(slot))=albumValue(slot,gamAlbum(slot))+2
 EndIf
EndIf
;CHARACTER CHANGES
For cyc=1 To 5
 char=gamChar(slot,cyc)
 If char>0 And charVacant(char)=0
  ;reset values
  ResetOldValues(char)
  ResetNewValues(char)
  ;review effects
  If revTotal=1 
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),0) 
   charNewRep(char)=charNewRep(char)-Rnd(1,3)
   charNewAtt(char)=charNewAtt(char)-Rnd(1,3)
   charNewHap(char)=charNewHap(char)-Rnd(1,5)
  EndIf 
  If revTotal=2 
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),50) 
   charNewRep(char)=charNewRep(char)-1
   charNewAtt(char)=charNewAtt(char)-1
   charNewHap(char)=charNewHap(char)-Rnd(1,2)
  EndIf 
  If revTotal=3 
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),70)
   charNewRep(char)=charNewRep(char)+Rnd(0,1)
   charNewAtt(char)=charNewAtt(char)+Rnd(-1,1)
   charNewHap(char)=charNewHap(char)+PursueValue(charPop(char),70)
  EndIf 
  If revTotal=4 
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),85) 
   charNewRep(char)=charNewRep(char)+1
   charNewAtt(char)=charNewAtt(char)+Rnd(-2,2)
   charNewHap(char)=charNewHap(char)+Rnd(1,2)
  EndIf 
  If revTotal=5 
   charNewPop(char)=charNewPop(char)+PursueValue(charPop(char),100)
   charNewRep(char)=charNewRep(char)+Rnd(1,3)
   charNewAtt(char)=charNewAtt(char)+Rnd(-2,2)
   charNewHap(char)=charNewHap(char)+Rnd(1,5)
  EndIf 
  ;limited effect on backstage guys
  If charRole(char)=0 And charNewPop(char)>charPop(char)+1 Then charNewPop(char)=charPop(char)+1
  If charRole(char)=0 And charNewPop(char)<charPop(char)-1 Then charNewPop(char)=charPop(char)-1
  ;boost for novelty show
  If (stage=1 Or stage=6 Or stage=8) And revTotal=>3
   charNewPop(char)=charNewPop(char)+Rnd(0,1)
   charNewHap(char)=charNewHap(char)+Rnd(0,1)
  EndIf
  ;boost for good causes
  If gamSchedule(slot,GetDate())=2 Or gamSchedule(slot,GetDate())=3
   charNewPop(char)=charNewPop(char)+1
   charNewRep(char)=charNewRep(char)+1
   charNewAtt(char)=charNewAtt(char)+1
   charNewHap(char)=charNewHap(char)+1
  EndIf
  ;spontaneous developments
  range1=-2 : range2=2
  randy=Rnd(0,2)
  If randy=0 And charAge(char)=<25 Then range1=-1
  If charAge(char)=>optOldAge Then range2=1
  If task=<2 Then randy=Rnd(0,1) Else randy=Rnd(0,4)
  If randy=0 Then charNewPro(char)=charNewPro(char)+Rnd(range1,range2)
  If task=<2 Then randy=Rnd(0,1) Else randy=Rnd(0,4)
  If randy=0 Then charNewWri(char)=charNewWri(char)+Rnd(range1,range2) 
  If task=3 Then randy=Rnd(0,1) Else randy=Rnd(0,4)
  If randy=0 Then charNewPer(char)=charNewPer(char)+Rnd(range1,range2)
  If task=3 Then randy=Rnd(0,1) Else randy=Rnd(0,4)
  If randy=0 Then charNewTal(char)=charNewTal(char)+Rnd(range1,range2)
  ;limit changes
  CheckNewLimits(char)
 EndIf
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
	 If (foc=9 Or gamChar(slot,cyc)=0) And cyc<6 
	  Repeat 
	   cyc=cyc+1
	  Until (gamChar(slot,cyc)>0 And charVacant(gamChar(slot,cyc))=0) Or cyc=6
	  PlaySound sMenuSelect : foc=1 : keytim=30 : gotim=0
	  If cyc=6 Then UpdateBandValues() ;update overall stats
	 EndIf
	 ;administer changes
	 If cyc=>1 And cyc=<5 
	  AlterStats(gamChar(slot,cyc))
	  ;speed up
	  If (KeyDown(1) Or MouseDown(1)) And keytim>1 Then keytim=1
	 EndIf
	 ;leave
	 If cyc=6 And keytim=0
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
 DrawImage gLogoB,400,65 
 ;show profiles
 x=170 : y=25
 If cyc=>1 And cyc=<5 Then DrawProfile(gamChar(slot,cyc),x,y,0)
 If cyc=6 Then DrawGamProfile(gamStar(slot),x,y,0)
 ;highlighters
 If cyc=>1 And cyc=<5 And gotim>20 Then HighlightStats(x,y)
 ;--------- REVIEWS ----------------
 ;get context
 g=-1
 For count=1 To 5
  If charRole(gamChar(slot,count))>0 And charVacant(gamChar(slot,count))=0 Then g=GetGender(gamChar(slot,count))
 Next
 If g=-1 Then g=GetGender(gamStar(slot))
 If GetContext(gamStar(slot))=1 Then g=2
 c=GetContext(gamStar(slot))
 ;SHOW MAGAZINE
 If gotim>-10
  ;standard material
  DrawImage gMagazine,400,370
  SetFont font(0) : Color 100,100,100
  Text 130,165,"Popscene Magascene",0,1
  dateline$=textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot)
  Text 400,165,dateline$,1,1 
  Color 0,0,0 : Rect 137,230,320,2,1
  Color 150,150,150 : Rect 137,234,325,1,1 
  ;1. SINGLE REVIEW
  If task=1
   ;page header
   SetFont font(0) : Color 100,100,100
   Text 625,165,"reviews@popscene.com",1,1
   SetFont font(5) : Color 100,10,10
   Text 136,209,"Single Reviews",0,1
   ;article header
   DrawImage albumPhoto(slot,gamAlbum(slot)),545,326
   SetFont font(1) : Color 0,0,0
   Text 165,280,reviewer$+" takes a look at the",0,1
   Text 165,295,"latest single releases...",0,1
   SetFont font(2) : Color 0,0,0
   Text 165,340,ArtistName$(gamStar(slot)),0,1
   SetFont font(1) : Color 130,0,0
   namer$=songTitle$(slot,gamAlbum(slot),albumRelease(slot,gamAlbum(slot)))
   Text 165,358,namer$,0,1
   SetFont font(0) : Color 100,100,100
   Text 165,374,labName$(charLabel(gamStar(slot))),0,1
   DrawImage gStars(revTotal),385,365
   ;intro comments
   SetFont font(1) : Color 0,0,0
   Text 405,430,"'"+namer$+"' is the latest single from "+ArtistName$(gamStar(slot))+"'s",1,1
   Text 405,450,"forthcoming album, '"+albumTitle$(slot,gamAlbum(slot))+"'...",1,1
   ;pop comments
   If revPop=1 Then Text 405,475,"Hopefully it'll be the last! This is a deeply tedious piece of music.",1,1
   If revPop=2 Then Text 405,475,"Unfortunately, it's a rather lifeless outing that fails to entertain.",1,1
   If revPop=3 Then Text 405,475,"It doesn't fight to be heard, but there is actually a lot to enjoy.",1,1
   If revPop=4 Then Text 405,475,"The song is thoroughly entertaining, and should make a considerable impact.",1,1
   If revPop=5 Then Text 405,475,"It's an irresistable record that'll get stuck in your head for months!",1,1
   ;art comments
   If revArt=1 Then Text 405,495,"Any merits the song has are squashed by a distinct lack of substance.",1,1
   If revArt=2 Then Text 405,495,"Artistically speaking, this meandering effort is somewhat disappointing.",1,1
   If revArt=3 Then Text 405,495,"Although flawed in places, the song can boast a solid artistic backbone.",1,1
   If revArt=4 Then Text 405,495,"The discerning music fan will appreciate it's depth and substance.",1,1
   If revArt=5 Then Text 405,495,"The highlight of the song is it's mind-blowing, inspirational content!",1,1
   ;overall comments
   If revTotal=1 Then Text 405,515,"If "+Lower$(He$(g))+" didn't have a 'criminal record' before, "+Lower$(He$(g))+" certainly got one now!",1,1
   If revTotal=2 Then Text 405,515,"All in all, this is a weak record - strictly for the diehard fans.",1,1
   If revTotal=3 Then Text 405,515,"It's by no means a classic, but it should find an appreciative audience.",1,1
   If revTotal=4 Then Text 405,515,"Worldwide success is practically guaranteed for this fine record.",1,1
   If revTotal=5 Then Text 405,515,"An absolute classic that we'll be listening to for years to come!",1,1
  EndIf
  ;2. ALBUM REVIEW
  If task=2
   ;page header
   SetFont font(0) : Color 100,100,100
   Text 625,165,"reviews@popscene.com",1,1
   SetFont font(5) : Color 100,10,100
   Text 136,209,"Album Reviews",0,1
   ;article header
   DrawImage albumPhoto(slot,gamAlbum(slot)),545,326
   SetFont font(1) : Color 0,0,0
   Text 165,280,reviewer$+" takes a look at the",0,1
   Text 165,295,"latest albums on the market...",0,1
   SetFont font(2) : Color 0,0,0
   Text 165,340,ArtistName$(gamStar(slot)),0,1
   SetFont font(1) : Color 130,0,0
   Text 165,358,albumTitle$(slot,gamAlbum(slot)),0,1
   SetFont font(0) : Color 100,100,100
   Text 165,374,labName$(charLabel(gamStar(slot))),0,1
   DrawImage gStars(revTotal),385,365
   ;intro comments
   SetFont font(1) : Color 0,0,0
   Text 405,430,ArtistName$(gamStar(slot))+" "+Are$(c)+" finally out of the studio and into",1,1
   Text 405,450,"the stores with "+Lower$(His$(g))+" new album, '"+albumTitle$(slot,gamAlbum(slot))+"'...",1,1
   ;pop comments
   If revPop=1 Then Text 405,475,"It could be "+Lower$(His$(g))+" last! There's not a single hit to be found here.",1,1
   If revPop=2 Then Text 405,475,"It's a disappointing collection that offers very little entertainment.",1,1
   If revPop=3 Then Text 405,475,"Although average in many respects, fans will find a lot to enjoy here.",1,1
   If revPop=4 Then Text 405,475,"It's a delightfully consistent record that boasts numerous highlights.",1,1
   If revPop=5 Then Text 405,475,"There are so many great tunes here that it plays like a 'Greatest Hits'!",1,1
   ;art comments
   If revArt=1 Then Text 405,495,"Any merits the album has are squashed by a distinct lack of substance.",1,1
   If revArt=2 Then Text 405,495,"Artistically speaking, this meandering effort is somewhat disappointing.",1,1
   If revArt=3 Then Text 405,495,"The album lacks consistency, but the few stand-out tracks carry it well.",1,1
   If revArt=4 Then Text 405,495,"The discerning music fan will appreciate it's depth and substance.",1,1
   If revArt=5 Then Text 405,495,"The album's artistry is incredible - overflowing with impressive music!",1,1
   ;overall comments
   If revTotal=1 Then Text 405,515,He$(g)+"'ll have trouble finding work with this 'criminal record' behind "+Lower$(Him$(g))+"!",1,1
   If revTotal=2 Then Text 405,515,"All in all, this is a deeply flawed album - strictly for the diehard fans.",1,1
   If revTotal=3 Then Text 405,515,"It's by no means a classic, but it should find an appreciative audience.",1,1
   If revTotal=4 Then Text 405,515,"This is a strong album that demonstrates a force to be reckoned with.",1,1
   If revTotal=5 Then Text 405,515,"An absolutely classic album that could revolutionize the industry!",1,1
  EndIf
  ;3. PERFORMANCE REVIEW
  If task=3
   ;page header
   SetFont font(0) : Color 100,100,100
   Text 610,165,"performances@popscene.com",1,1
   SetFont font(5) : Color 20,100,20
   Text 136,209,"Performances",0,1
   ;article header
   If gPhotograph>0 Then DrawImage gPhotograph,270,328
   Color 0,0,0 : Rect 145,263,250,130,0
   Color 0,0,0 : Rect 146,264,248,128,0
   SetFont font(1) : Color 0,0,0
   Text 410,280,reviewer$+" presides over the",0,1
   Text 410,295,"latest in live music...",0,1
   SetFont font(2) : Color 0,0,0
   Text 410,340,ArtistName$(gamStar(slot)),0,1
   SetFont font(1) : Color 130,0,0
   Text 410,358,"Live from "+StageReference$(stage),0,1
   SetFont font(0) : Color 100,100,100
   Text 410,374,labName$(charLabel(gamStar(slot))),0,1
   DrawImage gStars(revTotal),620,365
   ;intro comments
   SetFont font(1) : Color 0,0,0
   Text 405,430,"On the "+dateline$+", "+ArtistName$(gamStar(slot))+" appeared at",1,1
   Text 405,450,StageReference$(stage)+" to perform before "+CrowdReference$()+"...",1,1
   ;pop comments A
   If revRouteA=0
    If revPop=1 Then Text 405,475,"Quite why "+Lower$(He$(g))+" bothered is a mystery - it was a thoroughly tedious performance.",1,1
    If revPop=2 Then Text 405,475,"Unfortunately, it was an awkward show that offered little entertainment.",1,1
    If revPop=3 Then Text 405,475,"Although somewhat predictable, it was a satisfying slice of entertainment.",1,1
    If revPop=4 Then Text 405,475,"It was a thoroughly enjoyable performance that brought the material to life.",1,1
    If revPop=5 Then Text 405,475,"The result was a mind-blowing performance that tore the house down!",1,1
   EndIf
   If revRouteA=1
    If revPop=1 Then Text 405,475,"This lifeless outing tortured everybody that had the misfortune to hear it!",1,1
    If revPop=2 Then Text 405,475,"It was a disappointing performance that never quite got off the ground.",1,1
    If revPop=3 Then Text 405,475,"The show wasn't exactly spectacular, but it was entertaining enough.",1,1
    If revPop=4 Then Text 405,475,"It was an exciting show that consistently delivered the goods.",1,1
    If revPop=5 Then Text 405,475,"The show was irresistably entertaining for every glorious second!",1,1
   EndIf
   If revRouteA=2
    If revPop=1 Then Text 405,475,"Never have i witnessed such a miserable excuse for entertainment!",1,1
    If revPop=2 Then Text 405,475,"As a spectacle, this show offered very little to get excited about.",1,1
    If revPop=3 Then Text 405,475,"Although the show was entertaining, it felt somewhat half-hearted.",1,1
    If revPop=4 Then Text 405,475,"The show's lively, action-packed nature provided a lot to enjoy.",1,1
    If revPop=5 Then Text 405,475,"It was a spectacular performance that demanded to be heard!",1,1
   EndIf
   ;art comments
   If revRouteB=0
    If revArt=1 Then Text 405,495,"Artistically speaking, it was nothing short of an embarrassing disaster.",1,1
    If revArt=2 Then Text 405,495,"As for substance, this rather meaningless display left many disappointed.",1,1
    If revArt=3 Then Text 405,495,"It wasn't a life-changing experience, but the material was solid enough.",1,1
    If revArt=4 Then Text 405,495,"The intelligent subject matter gave the audience a lot to talk about.",1,1
    If revArt=5 Then Text 405,495,"Artisically speaking, it was an inspirational masterclass in music!",1,1
   EndIf
   If revRouteB=1
    If revArt=1 Then Text 405,495,"Any merits the peformance had were drowned out by the feeble content.",1,1
    If revArt=2 Then Text 405,495,"As a musical endeavour, this flawed effort left a lot to be desired.",1,1
    If revArt=3 Then Text 405,495,"The music never really excelled, although it was certainly a fine effort.",1,1
    If revArt=4 Then Text 405,495,"Artistically speaking, it was a delightfully accomplished performance.",1,1
    If revArt=5 Then Text 405,495,"It was a triumphant performance that mesmerized those in attendance!",1,1
   EndIf
   If revRouteB=2
    If revArt=1 Then Text 405,495,"The distinct lack of substance was an insult to those in attendance.",1,1
    If revArt=2 Then Text 405,495,"The lack of musical prowess made the show feel somewhat amateurish.",1,1
    If revArt=3 Then Text 405,495,"Although somewhat complacent, the musical content was impressive.",1,1
    If revArt=4 Then Text 405,495,"The performance benefitted from a well-delivered, consistent style.",1,1
    If revArt=5 Then Text 405,495,"The show's mind-blowing content made it an unforgettable experience!",1,1
   EndIf
   ;overall comments
   If revRouteC=0
    If revTotal=1 Then Text 405,515,"Even diehard fans will have to concede that this was a feeble effort.",1,1
    If revTotal=2 Then Text 405,515,"All in all, it was a weak performance that showed little promise.",1,1
    If revTotal=3 Then Text 405,515,"There's definitely work to do, but at least the potential is there.",1,1
    If revTotal=4 Then Text 405,515,"All in all, it was a strong performance that shows great promise.",1,1
    If revTotal=5 Then Text 405,515,"There's no other way to say it - this was a world class performance!",1,1
   EndIf
   If revRouteC=1
    If revTotal=1 Then Text 405,515,"We can only hope that this disastrous performance spells the end.",1,1
    If revTotal=2 Then Text 405,515,"There's a lot of work to do - yet there's very little to work with.",1,1
    If revTotal=3 Then Text 405,515,"It was a decent performance. However, what the future holds is unclear.",1,1
    If revTotal=4 Then Text 405,515,"Let's hope that shows like this become a regular occurrence.",1,1
    If revTotal=5 Then Text 405,515,"A great "+Artist$(c)+" delivering one of the greatest shows of all time!",1,1
   EndIf
   If revRouteC=2
    If revTotal=1 Then Text 405,515,"An act capable of performances like this shouldn't be working.",1,1
    If revTotal=2 Then Text 405,515,"Flawed performances like this don't exactly inspire confidence.",1,1
    If revTotal=3 Then Text 405,515,"The show did its job, but all concerned should be expecting more.",1,1
    If revTotal=4 Then Text 405,515,"The most exciting thing is that there's still room for improvement!",1,1
    If revTotal=5 Then Text 405,515,"An absolutely magnificent performance for the fans to cherish.",1,1
   EndIf
  EndIf
 EndIf
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;confirm CD release
PlaySound sMenuGo
If task=<2
 If albumRelease(slot,gamAlbum(slot))=>1 And albumRelease(slot,gamAlbum(slot))=<14 
  songState(slot,gamAlbum(slot),albumRelease(slot,gamAlbum(slot)))=2
 EndIf
 If albumRelease(slot,gamAlbum(slot))=15 Then albumState(slot,gamAlbum(slot))=2
EndIf
screen=8
End Function

;PURSUE NEW STATISTIC
Function PursueValue(current,target)
 value=0
 ;climb level 1
 If current<target Then value=1
 If current>target Then value=-Rnd(0,1)
 ;climb level 2
 If current<target-10 Then value=Rnd(1,3)
 If current>target+10 Then value=-1
 ;climb level 3
 If current<target-20 Then value=Rnd(2,5)
 If current>target+20 Then value=-Rnd(1,3)
 ;climb level 4
 If current<target-40 Then value=Rnd(3,10)
 If current>target+40 Then value=-Rnd(2,5)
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
 ;production
 If foc=5 And keytim=0
  If charNewPro(char)<charPro(char)-20 Or charNewPro(char)>charPro(char)+20 Then range=5 Else range=1
  If charPro(char)<charNewPro(char) Then charPro(char)=charPro(char)+range : PlaySound sMenuBrowse : keytim=5
  If charPro(char)>charNewPro(char) Then charPro(char)=charPro(char)-range : PlaySound sMenuBrowse : keytim=5
  If charPro(char)=charNewPro(char) And keytim=0 Then foc=foc+1 : keytim=15 : PlaySound sMenuSelect
 EndIf
 ;writing
 If foc=6 And keytim=0
  If charNewWri(char)<charWri(char)-20 Or charNewWri(char)>charWri(char)+20 Then range=5 Else range=1
  If charWri(char)<charNewWri(char) Then charWri(char)=charWri(char)+range : PlaySound sMenuBrowse : keytim=5
  If charWri(char)>charNewWri(char) Then charWri(char)=charWri(char)-range : PlaySound sMenuBrowse : keytim=5
  If charWri(char)=charNewWri(char) And keytim=0 Then foc=foc+1 : keytim=15 : PlaySound sMenuSelect
 EndIf
 ;performance
 If foc=7 And keytim=0
  If charNewPer(char)<charPer(char)-20 Or charNewPer(char)>charPer(char)+20 Then range=5 Else range=1
  If charPer(char)<charNewPer(char) Then charPer(char)=charPer(char)+range : PlaySound sMenuBrowse : keytim=5
  If charPer(char)>charNewPer(char) Then charPer(char)=charPer(char)-range : PlaySound sMenuBrowse : keytim=5
  If charPer(char)=charNewPer(char) And keytim=0 Then foc=foc+1 : keytim=15 : PlaySound sMenuSelect
 EndIf
 ;talent
 If foc=8 And keytim=0
  If charNewTal(char)<charTal(char)-20 Or charNewTal(char)>charTal(char)+20 Then range=5 Else range=1
  If charTal(char)<charNewTal(char) Then charTal(char)=charTal(char)+range : PlaySound sMenuBrowse : keytim=5
  If charTal(char)>charNewTal(char) Then charTal(char)=charTal(char)-range : PlaySound sMenuBrowse : keytim=5
  If charTal(char)=charNewTal(char) And keytim=0 Then foc=foc+1 : keytim=15 : PlaySound sMenuSelect
 EndIf
End Function

;HIGHLIGHT STAT CHANGES
Function HighlightStats(x,y)
 Color 110,40,110
 If foc=1 Then Rect x-86,y+14,85,15,0
 If foc=2 Then Rect x-90,y+29,89,15,0
 If foc=3 Then Rect x-74,y+44,73,15,0
 If foc=4 Then Rect x-87,y+59,86,15,0
 If foc=5 Then Rect x+15,y+14,89,15,0
 If foc=6 Then Rect x+35,y+29,69,15,0
 If foc=7 Then Rect x+2,y+44,102,15,0
 If foc=8 Then Rect x+42,y+59,62,15,0
End Function

;RESET OLD VALUES 
Function ResetOldValues(char)
 charOldPop(char)=charPop(char)
 charOldRep(char)=charRep(char)
 charOldAtt(char)=charAtt(char)
 charOldHap(char)=charHap(char)
 charOldPro(char)=charPro(char)
 charOldWri(char)=charWri(char)
 charOldPer(char)=charPer(char)
 charOldTal(char)=charTal(char)
End Function

;RESET NEW VALUES
Function ResetNewValues(char)
 charNewPop(char)=charPop(char)
 charNewRep(char)=charRep(char)
 charNewAtt(char)=charAtt(char)
 charNewHap(char)=charHap(char)
 charNewPro(char)=charPro(char)
 charNewWri(char)=charWri(char)
 charNewPer(char)=charPer(char)
 charNewTal(char)=charTal(char)
End Function

;CHECK ALTERED LIMITS
Function CheckNewLimits(char)
 If charNewPop(char)>99 Then charNewPop(char)=99
 If charNewPop(char)<1 Then charNewPop(char)=1
 If charNewRep(char)>99 Then charNewRep(char)=99
 If charNewRep(char)<1 Then charNewRep(char)=1
 If charNewAtt(char)>99 Then charNewAtt(char)=99
 If charNewAtt(char)<1 Then charNewAtt(char)=1
 If charNewHap(char)>99 Then charNewHap(char)=99
 If charNewHap(char)<1 Then charNewHap(char)=1
 If charNewPro(char)>99 Then charNewPro(char)=99
 If charNewPro(char)<1 Then charNewPro(char)=1
 If charNewWri(char)>99 Then charNewWri(char)=99
 If charNewWri(char)<1 Then charNewWri(char)=1
 If charNewPer(char)>99 Then charNewPer(char)=99
 If charNewPer(char)<1 Then charNewPer(char)=1
 If charNewTal(char)>99 Then charNewTal(char)=99
 If charNewTal(char)<1 Then charNewTal(char)=1
End Function