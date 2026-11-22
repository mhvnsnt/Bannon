;//////////////////////////////////////////////////////////////////////////////
;---------------------------- POPSCENE: MEETINGS ------------------------------
;//////////////////////////////////////////////////////////////////////////////

;/////////////// RISK MEETINGS ///////////////////////////
Function RiskMeetings()
 ;------------ LABEL NEGOTIATIONS --------------------
 ;label renewal
 label=0
 If charContract(gamStar(slot))=0 And charLabel(gamStar(slot))<>5 And labSize(5)<labLimit-charBandSize(gamStar(slot))
  label=charLabel(gamStar(slot)) 
 EndIf
 ;label offers
 If label=0
  If charContract(gamStar(slot))>0 
   chance=charContract(gamStar(slot))*3
  Else 
   chance=(90-GetBandValue())/3
  EndIf
  If chance<1 Then chance=1
  If KeyDown(46) Then chance=0 ;cheat!!!
  randy=Rnd(0,chance)
  If randy=0 ;find ideal label
   Repeat
    label=Rnd(1,4) : satisfied=1
    If labSize(label)>35 Then satisfied=0
    If label=charLabel(gamStar(slot)) Then satisfied=0
   Until satisfied=1
  EndIf
 EndIf
 ;proceed
 If label>0 And labOwner(label)>0
  negTopic=1 : negChar=labOwner(label) : screen=6 : Negotiations()
 EndIf
 ;------------ CONTRACT RENEWALS -------------------
 label=charLabel(gamStar(slot))
 For count=1 To 5
  negChar=gamChar(slot,count)
  If negChar>0 And charContract(negChar)=0 And negChar<>gamStar(slot)
   negTopic=2 : screen=6 : Negotiations() 
  EndIf
 Next
 ;------------- COLLABORATION OFFER ------------------
 chance=((100-gamPop)+(100-gamRep))/3
 If chance<10 Then chance=10
 randy=Rnd(0,chance)
 If randy=0 And gamPop>50 And charBandSize(gamStar(slot))<5 And charLabel(gamStar(slot))<>5
  Repeat
   satisfied=1 : negChar=Rnd(1,no_chars)
   If charLabel(negChar)<>charLabel(gamStar(slot)) And charContract(negChar)>0 Then satisfied=0
   If CharBusy(negChar)>0 Or charLabel(negChar)=>5 Then satisfied=0
   If labOwner(charLabel(negChar))=negChar Then satisfied=0
  Until satisfied=1
  negTopic=3 : screen=6 : Negotiations()
 EndIf
 ;----------------- EXTERNAL MEETINGS ----------------------
 label=charLabel(gamStar(slot))
 negTopic=0 : negChar=0 : negSetting=0
 ;social offers
 randy=Rnd(0,10)
 If gamSchedule(slot,GetDate())=2 Or gamSchedule(slot,GetDate())=3 Then randy=Rnd(0,1) 
 If randy=0 And gamSchedule(slot,GetDate())=>1 And gamSchedule(slot,GetDate())=<3
  Repeat
   If label<>5 Then negChar=Rnd(1,no_chars)
   If label=5 Then negChar=labRoster(5,Rnd(1,labSize(5)))
  Until CharBusy(negChar)=0 And charLabel(negChar)<>6 And negChar<>charEnemy(gamStar(slot)) And charEnemy(negChar)<>gamStar(slot)
  negTopic=28 : negSetting=1
 EndIf
 ;endorsement offers
 If label=<4 And gamPop>50
  chance=((100-gamPop)+(100-gamRep))/2
  If chance<20 Then chance=20
  randy=Rnd(0,chance)
  If randy=1 And CountSongs(gamAlbum(slot))>0 Then negTopic=16 : negChar=9 ;sell song to game
  If randy=2 And CountSongs(gamAlbum(slot))>0 Then negTopic=17 : negChar=75 ;sell song to movie
  If randy=3 And CountSongs(gamAlbum(slot))>0 ;sell song to artist
   Repeat
    negChar=Rnd(1,no_chars) 
   Until CharBusy(negChar)=0 And charLabel(negChar)=<4 And negChar<>charEnemy(gamStar(slot)) And charEnemy(negChar)<>gamStar(slot)
   negTopic=18
  EndIf
  If randy=4 Then negTopic=19 : negChar=75 ;sell DVD footage
  If randy=5 Then negTopic=20 : negSetting=1 : negChar=75 ;promote clothing line
  If randy=6 Then negTopic=22 : negChar=75 ;promote clothing line
  If randy=7 Then negTopic=29 : negChar=73 ;sell story to magazine
  ;services
  randy=Rnd(0,100)
  If randy=<2 And gamBank(slot)>100000 And CountSongs(gamAlbum(slot))=<10 ;buy a song
   Repeat
    negChar=Rnd(1,no_chars) 
   Until CharBusy(negChar)=0 And charLabel(negChar)=<4 And negChar<>charEnemy(gamStar(slot)) And charEnemy(negChar)<>gamStar(slot)
   negTopic=27 
  EndIf
  If randy=3 And gamBank(slot)>100000 Then negTopic=15 : negChar=9 ;buy a game
  If randy=4 And gamBank(slot)>100000 Then negTopic=30 : negChar=106 ;scientology training
 EndIf
 ;performance offers
 GetNextDate()
 If negMonth>gamMonth(slot)+2 Then negDate=0
 If negTopic=0 And negDate>0 And CountSongs(gamAlbum(slot))=>3 And gamPop>50 And label=<4
  chance=((100-gamPop)+(100-gamRep))/2
  If chance<20 Then chance=20
  randy=Rnd(-1,chance)
  If randy=<0 Then negTopic=7 : negChar=labOwner(label) ;standard offer
  If randy=1 Or randy=2 Then negTopic=8 : negVenue=1 : negChar=labOwner(label) ;radio offer
  If randy=3 Or randy=4 Then negTopic=10 : negVenue=6 : negChar=labOwner(label) ;Tv show offer
  If randy=5 Then negTopic=9 : negVenue=3 : negChar=labOwner(label) ;in-store offer
  If randy=6 Then negTopic=11 : negVenue=8 : negChar=labOwner(label) ;wrestling offer
  If gamMonth(slot)=>4 And gamMonth(slot)=<9 
   If randy=7 Then negTopic=12 : negVenue=10 : negChar=labOwner(label) ;festival offer
   If randy=8 Then negTopic=13 : negVenue=11 : negChar=labOwner(label) ;beach offer
  EndIf
 EndIf
 ;charity offer
 randy=Rnd(0,20)
 If randy=0 And negDate>0 And CountSongs(gamAlbum(slot))=>3 And gamPop>50 And label=<4 
  negTopic=6 : negChar=labOwner(label)
 EndIf
 ;urgent tribute!
 If gamFatality>0 And label=<4 And CountSongs(gamAlbum(slot))>0 Then negTopic=5 : negChar=labOwner(label)
 ;identify song qualities
 popper=0 : arter=0
 For count=1 To 14
  If songPop(slot,gamAlbum(slot),count)=5 Then popper=1
  If songArt(slot,gamAlbum(slot),count)=5 Then arter=1
 Next
 ;** mission assignments **
 If gamMission(slot)=0 And GetDate()=<40 And label<>5
  randy=Rnd(0,20)
  If randy=0 And gamPop<80 Then negTopic=50 : negChar=labOwner(label) ;attain popularity
  If randy=1 And gamRep<60 And label<>4 Then negTopic=51 : negChar=labOwner(label) ;attain reputation
  If randy=2 And gamBank(slot)<1000000 Then negTopic=52 : negChar=labOwner(label) ;attain wealth
  If randy=3 And charBandSize(gamStar(slot))<5 And gamBank(slot)>100000
   negTopic=53 : negChar=labOwner(label) ;attain character
  EndIf
  For count=1 To 5
   If gamChar(slot,count)>0 And charContract(gamChar(slot,count))<4 And gamChar(slot,count)<>gamStar(slot)
    leaver=gamChar(slot,count)
   EndIf
  Next 
  If randy=4 And leaver>0 Then negTopic=54 : negChar=labOwner(label) ;remove character gauntlet 
  If randy=5 And albumState(slot,gamAlbum(slot))=1 And CountSongs(gamAlbum(slot))=<6
   negTopic=55 : negChar=labOwner(label) ;attain playlist
  EndIf
  If randy=6 And CountSongs(gamAlbum(slot))<8 And popper=0 Then negTopic=56 : negChar=labOwner(label) ;attain pop song
  If randy=7 And CountSongs(gamAlbum(slot))<8 And arter=0 Then negTopic=57 : negChar=labOwner(label) ;attain art song
 EndIf
 ;underground deadline!
 If gamMission(slot)=0 And GetDate()=<40 And label=5
  randy=Rnd(0,3)
  If randy=0 And gamExperience(slot)>10 Then negTopic=58 : negChar=labOwner(label)
 EndIf
 ;get out of debt!
 If gamBank(slot)=<0 And gamMission(slot)=0 And GetDate()=<46 Then negTopic=59 : negChar=labOwner(label)
 ;mission completions!
 If gamMission(slot)=1 And gamPop=>gamTarget(slot) Then negTopic=60 : negChar=labOwner(label)
 If gamMission(slot)=2 And gamRep=>gamTarget(slot) Then negTopic=60 : negChar=labOwner(label) 
 If gamMission(slot)=3 And gamBank(slot)=>gamTarget(slot) Then negTopic=60 : negChar=labOwner(label) 
 If gamMission(slot)=4 
  If charBand(gamTarget(slot))=gamStar(slot) Then negTopic=60 : negChar=labOwner(label) 
 EndIf
 If gamMission(slot)=5 
  If charBand(gamTarget(slot))<>gamStar(slot) Then negTopic=60 : negChar=labOwner(label) 
 EndIf
 If gamMission(slot)=6 And CountSongs(gamAlbum(slot))=>gamTarget(slot) Then negTopic=60 : negChar=labOwner(label) 
 If gamMission(slot)=7 And popper=1 Then negTopic=60 : negChar=labOwner(label)
 If gamMission(slot)=8 And arter=1 Then negTopic=60 : negChar=labOwner(label) 
 If gamMission(slot)=9 And label=<4 Then gamMission(slot)=0 
 If gamMission(slot)=10 And gamBank(slot)>0 Then negTopic=60 : negChar=labOwner(label) 
 ;mission failures!
 If gamMission(slot)>0 And GetDate()=>gamDeadline(slot) And negTopic<>60
  If label=5 Then negTopic=62 Else negTopic=61 
  negChar=labOwner(label)
 EndIf
 ;proceed
 If negTopic>0 Then screen=10 : Meeting() 
 ;------------------ BAND MEETINGS ----------------------------
 label=charLabel(gamStar(slot)) : negSetting=1
 negTopic=0 : negChar=gamChar(slot,Rnd(1,5))
 If negChar>0 And negChar<>gamStar(slot) And charVacant(negChar)=0 And screen<>17
  randy=Rnd(0,20)
  ;raise tone? 
  If randy=0 And charEyes(negChar)=<1 And charEyes(gamStar(slot))=<1 Then negTopic=1 
  ;lower tone?
  If randy=1 And charEyes(negChar)=>1 And charEyes(gamStar(slot))=>1 Then negTopic=2
  ;gimme a break? 
  If randy=2 Then negTopic=3 
  ;invade label!
  If randy=3 And label=5 And CountSongs(gamAlbum(slot))>0 Then negTopic=4 
  ;costume change
  If randy=4 And charRole(negChar)>0 Then negTopic=14 
  ;request to leave
  If randy=5 And charContract(negChar)>1 And charHap(negChar)<60 Then negTopic=21 
  ;hire friend?
  If randy=6 And charBandSize(gamStar(slot))=<4 And charFriend(negChar)>0 And charBand(charFriend(negChar))<>gamStar(slot) And CharBusy(charFriend(negChar))=0
   If charLabel(charFriend(negChar))=5 Or (charContract(charFriend(negChar))=0 And label=<4)
    negTopic=23 
   EndIf
  EndIf 
  ;get rid of enemy?
  If randy=7 And charEnemy(negChar)>0 And charBand(charEnemy(negChar))=gamStar(slot) And charEnemy(negChar)<>gamStar(slot)
   negTopic=24 
  EndIf 
  ;send home enemy?
  If randy=8 And charEnemy(negChar)>0 And charBand(charEnemy(negChar))=gamStar(slot) And charEnemy(negChar)<>gamStar(slot) And charVacant(negChar)=0 And charVacant(charEnemy(negChar))=0
   negTopic=25
  EndIf 
  ;change role
  If randy=9 And charHap(negChar)<80 Then negTopic=26
  ;blackmail
  If randy=10 And charAtt(negChar)<80 And gamBank(slot)>100000 And label=<4 Then negTopic=31 
  ;proceed
  If negTopic>0 Then screen=10 : Meeting()
 EndIf
End Function

;//////////////////////// 10. MEETING PROCESS ///////////////////////////////
Function Meeting()
;loader
Loader("Please Wait","Meeting "+charName$(negChar)+"...")
ChannelVolume chSong,0.5
;load setting
label=charLabel(gamStar(slot))
camFoc=6
PrepareMeeting()
;get pay-off's
negPayOff=0 : gamEndorsements(slot)=0
If negTopic=15 Then negPayOff=100000 ;buy a game
If negTopic=16 Or negTopic=17 Or negTopic=18 ;sell a track to game/movie/artist
 negTrack=GetSong()
 worther=(songPop(slot,gamAlbum(slot),negTrack)*songArt(slot,gamAlbum(slot),negTrack))*2
 negPayOff=worther*(gamPop*gamPop)
EndIf
If negTopic=19 Then negPayOff=(gamPop*gamPop*gamPop)/2 ;DVD rights
If negTopic=20 Or negTopic=22 Then negPayOff=gamPop*gamPop*gamPop ;clothing line / movie role
If negTopic=27 ;buy track from other artist
 negPayOff=(charPop(negChar)*charPop(negChar))*(charPop(negChar)/10)
 For count=1 To 14
  If songState(slot,gamAlbum(slot),count)=0 Then negTrack=count : Exit
 Next
EndIf
If negTopic=29 Then negPayOff=(charPop(negChar)*charPop(negChar))*(charPop(negChar)/2) ;magazine
If negTopic=30 Then negPayOff=25000 ;scientology training
If negTopic=31 Then negPayOff=gamBank(slot)/10 ;blackmail
If negTopic=60 And label<>5 Then negPayOff=100000 ;mission bonus
If negTopic=60 And label=5 Then negPayOff=10000 ;mission bonus (underground)
If negPayOff>0 Then negPayOff=RoundOff(negPayOff,1000)
If negPayOff>1000000 Then negPayOff=1000000
;get target label for invasion
If negTopic=4 Then label=Rnd(1,4)
;get role suggestion
If negTopic=26
 Repeat 
  negTrack=Rnd(0,6)
 Until negTrack<>charRole(negChar)
EndIf
;find next date for bookings
GetNextDate()
;next night for tributes
If negTopic=5 
 negDate=GetDate()
 negWeek=gamWeek(slot) : negMonth=gamMonth(slot)
 Repeat
  negDate=negDate+1 
  negWeek=negWeek+1
  If negWeek>4 Then negWeek=1 : negMonth=negMonth+1
  If negMonth>12 Then negWeek=4 : negMonth=12
 Until gamSchedule(slot,negDate)=<1 Or negDate=>48
EndIf
If negDate=0 Or negDate>48 Then negDate=48 : negWeek=4 : negMonth=12
;find ideal booking
negStage=0 : negSongs=3
If negTopic=7
 Repeat
  negVenue=Rnd(1,no_stages)
  GetVenueVerdict()
  If negVenue=1 Or negVenue=3 Or negVenue=6 Or negVenue=8 Or negVenue=10 Or negVenue=11
   negVerdict=1 ;avoid novelties
  EndIf
  If negVenue=7 And gamPop<60 Then negVerdict=1 ;too unpopular for hall
  If negVenue=9 And gamPop<70 Then negVerdict=1 ;too unpopular for stadium
 Until negVerdict=0
EndIf
;find ideal song count
If negVenue=1 Or negVenue=3 Or negVenue=6 Or negVenue=8 Then negSongs=2
If negVenue=7 And gamPop>70 Then negSongs=5
If negVenue=>9 And gamPop>80 Then negSongs=5
If negSongs>CountSongs(gamAlbum(slot)) Then negSongs=CountSongs(gamAlbum(slot))
;get mission character (to attain)
If negTopic=53
 its=0
 Repeat
  satisfied=1 : char=Rnd(1,no_chars)
  If char=labOwner(charLabel(char)) Or CharBusy(char) Then satisfied=0
  If char=73 Or char=74 Or char=75 Or char=106 Then satisfied=0
  If charContract(char)>10 Then satisfied=0
  its=its+1
  If its>10000 Then satisfied=1
 Until satisfied=1
 gamTarget(slot)=char
EndIf
;get mission character (to remove)
If negTopic=54
 For count=1 To 5
  If gamChar(slot,count)>0 And charContract(gamChar(slot,count))<4 And gamChar(slot,count)<>gamStar(slot)
   gamTarget(slot)=gamChar(slot,count)
  EndIf
 Next 
EndIf
;reset situation
negTim=0 : negStage=0 : negVerdict=0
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
	;If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL 
    gotim=gotim+1 : negTim=negTim+1 
    ;speed-up's
	If KeyDown(1) Or MouseDown(1)
	 If negStage<>1 And keytim=0 Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	EndIf 
	If negStage=2 And negTim>300 Then go=1
	
	;CHOICE CONFIRMATION
	If keytim=0 And negStage=1 And MouseDown(1)
	 PlaySound sMenuGo : negStage=2
	 negTim=10 : keytim=10
	 If foc=1 Then negVerdict=1
	 If foc=2 Then negVerdict=-1
	EndIf
	
	;SPEAKING
	For cyc=1 To no_plays
	 If pChar(cyc)>0 Then FacialExpressions(cyc)
	Next
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogoB,400,65
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 SetFont font(3)
 x=400 : y=520
 ;TOPICS
 ;-1. RETIREMENT
 If negTopic=-1
  optionA$="Yes, retire..." : optionB$="No, keep working!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,0)
   Outline("Hey, "+charName$(gamStar(slot))+", what's all this i hear about",x,y,50,50,50,250,250,250)
   Outline("RETIREMENT?! Are you sure you want to call it a day?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 Then negStage=1
  ;positive
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,0)
   Outline("OK, if that's what you want then there's nothing i can say.",x,y,50,50,50,250,250,250)
   Outline("Some people just haven't got what it takes to become great...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,2)
   Outline("Good! I hate to see people throwing away this opportunity.",x,y,50,50,50,250,250,250)
   Outline("Remember, you've only ever failed when you give up...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;1. ADOPT A HAPPY TONE?
 If negTopic=1
  optionA$="Yes, raise the tone!" : optionB$="No, stay the same..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,-1)
   Outline("Hi, "+charName$(gamStar(slot))+". Sorry to bother you, but",x,y,50,50,50,250,250,250)
   Outline("i'd like to make a suggestion about the group...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("Why don't we adopt a more positive attitude towards our",x,y,50,50,50,250,250,250)
   Outline("music? The fans will relate to use much better that way!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    For count=1 To 5
     char=gamChar(slot,count)
     If char>0 Then charEyes(char)=2 : charVariable(char)=7
    Next
    charHap(negChar)=charHap(negChar)+Rnd(1,5)
    charged=1
   EndIf
   Outline("Great! From now on, let's take a more positive attitude!",x,y,50,50,50,250,250,250)
   Outline("That should make us more popular than ever before...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0 Then charHap(negChar)=charHap(negChar)-Rnd(1,5) : charged=1
   Outline("Fine, let's continue depressing our audiences!",x,y,50,50,50,250,250,250)
   Outline("I was only trying to improve our image...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;2. ADOPT A NASTY TONE?
 If negTopic=2
  optionA$="Yes, lower the tone!" : optionB$="No, stay the same..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,-1)
   Outline("Hi, "+charName$(gamStar(slot))+". Sorry to bother you, but",x,y,50,50,50,250,250,250)
   Outline("i'd like to make a suggestion about the group...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("Why don't we bring a bit of attitude to our music?",x,y,50,50,50,250,250,250)
   Outline("Smiles don't get us any respect from the street!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,0)
   If charged=0
    For count=1 To 5
     char=gamChar(slot,count)
     If char>0 Then charEyes(char)=0 : charVariable(char)=7
    Next
    charRep(negChar)=charRep(negChar)-Rnd(1,5)
    charHap(negChar)=charHap(negChar)+Rnd(1,5)
    charged=1
   EndIf
   Outline("Cool! From now on, we'll become more aggressive!",x,y,50,50,50,250,250,250)
   Outline("Let's show these punks that we mean business...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0 Then charHap(negChar)=charHap(negChar)-Rnd(1,5) : charged=1
   Outline("Fine, let's carry on being the laughing stock of the",x,y,50,50,50,250,250,250)
   Outline("business! You've got no idea how stupid we look...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;3. Can i take a break?
 If negTopic=3
  optionA$="Yes, take a break..." : optionB$="No, forget it!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,-1)
   Outline("Hi, "+charName$(gamStar(slot))+". Sorry to bother you, but",x,y,50,50,50,250,250,250)
   Outline("i need to talk to you about my work schedule...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("I've got a lot going on at home right now, and i could",x,y,50,50,50,250,250,250)
   Outline("really use a couple of weeks to get myself together?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    charAtt(negChar)=charAtt(negChar)+Rnd(1,5)
    charHap(negChar)=charHap(negChar)+Rnd(1,5)
    charVacant(negChar)=2 : charged=1
   EndIf
   Outline("That's great, thanks! Sorry to leave you like this,",x,y,50,50,50,250,250,250)
   Outline("but when i come back i'll be better than ever...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0
    charAtt(negChar)=charAtt(negChar)-Rnd(1,10)
    charHap(negChar)=charHap(negChar)-Rnd(1,10)
    charVariable(negChar)=2 : charged=1
   EndIf
   Outline("That's harsh, man! I desperately needed some time away!",x,y,50,50,50,250,250,250)
   Outline("Don't blame me if my work starts going downhill...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;4. Wanna invade a label?
 If negTopic=4
  optionA$="Yes, pursue a deal!" : optionB$="No, take it easy..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hey, "+charName$(gamStar(slot))+", i've had a great idea that",x,y,50,50,50,250,250,250)
   Outline("could finally get us a shot at the bigtime!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("A friend of mine works at "+labName$(label)+", and",x,y,50,50,50,250,250,250)
   Outline("he thinks he can get us in with the boss there!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(6,-1)
   Outline("All we have to do is barge into their offices and grab",x,y,50,50,50,250,250,250)
   Outline("their attention with a great show! What d'you say?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    charRep(gamStar(slot))=charRep(gamStar(slot))-Rnd(1,10)
    charRep(negChar)=charRep(negChar)-Rnd(1,10)
    charHap(negChar)=charHap(negChar)+Rnd(1,5)
    charged=1
   EndIf
   Outline("Excellent! Come on, let's get over there now!",x,y,50,50,50,250,250,250)
   Outline("This could be the most important show of our lives...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0
    charAtt(negChar)=charAtt(negChar)-Rnd(1,10)
    charHap(negChar)=charHap(negChar)-Rnd(1,10)
    charged=1
   EndIf
   Outline("NO?! You don't get anywhere by playing it safe!",x,y,50,50,50,250,250,250)
   Outline("You've got to go out there and make things happen...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;5. Wanna pay tribute?
 If negTopic=5
  optionA$="Yes, pay tribute..." : optionB$="No, forget it!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,1)
   Outline("Hi, "+charName$(gamStar(slot))+". I'm sure you're aware of",x,y,50,50,50,250,250,250)
   Outline("the tragic death of "+charName$(labRoster(6,labSize(6)))+"?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("Well, as a mark of respect, the industry is holding a",x,y,50,50,50,250,250,250)
   Outline("special tribute concert on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(6,1)
   Outline("Can i put you down for a performance? All the proceeds will",x,y,50,50,50,250,250,250)
   Outline("go to the memorial fund, so it's a very worthy cause...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    gamSchedule(slot,negDate)=2 : gamLocation(slot,negDate)=Rnd(9,11)
    gamCommitment(slot,negDate)=3 : charged=1
   EndIf
   Outline("Good, that's very gracious of you. I'm sure "+charName$(labRoster(6,labSize(6))),x,y,50,50,50,250,250,250)
   Outline("will be looking on, so let's make it a good show!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0
    charPop(gamStar(slot))=charPop(gamStar(slot))-1
    charRep(gamStar(slot))=charRep(gamStar(slot))-Rnd(1,5)
    PlaySound sPopReact(1) : charged=1
   EndIf
   Outline("NO?! You can't spare a single week's pay to honour the",x,y,50,50,50,250,250,250)
   Outline("life of one of your peers?! That's truly despicable...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;6. Wanna pay charity?
 If negTopic=6
  optionA$="Yes, take part..." : optionB$="No, forget it!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hi, "+charName$(gamStar(slot))+". We've been invited to perform",x,y,50,50,50,250,250,250)
   Outline("at a special charity event on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("It's just a little something that the industry does to",x,y,50,50,50,250,250,250)
   Outline("lend support to good causes all over the world...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(6,1)
   Outline("Can i put you down for it? Obviously, you wouldn't earn a",x,y,50,50,50,250,250,250)
   Outline("dime - but the show promises to be a great experience!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    gamSchedule(slot,negDate)=3 : gamLocation(slot,negDate)=Rnd(9,11)
    gamCommitment(slot,negDate)=3 : charged=1
   EndIf
   Outline("Excellent, that's very generous of you! Remember the whole",x,y,50,50,50,250,250,250)
   Outline("world will be watching, so make sure it's a good show...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0
    charPop(gamStar(slot))=charPop(gamStar(slot))-1
    charRep(gamStar(slot))=charRep(gamStar(slot))-Rnd(1,5)
    PlaySound sPopReact(1) : charged=1
   EndIf
   Outline("NO?! You can't spare a single week's pay to raise money",x,y,50,50,50,250,250,250)
   Outline("for a good cause?! Let's hope YOU never need charity...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;7. Standard performance offer
 If negTopic=7
  optionA$="Yes, book the gig!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hi, "+charName$(gamStar(slot))+". We've received a request for",x,y,50,50,50,250,250,250)
   Outline("you to perform "+negSongs+" songs at "+StageReference$(negVenue)+"...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("It'd be an ideal opportunity to fill up your schedule.",x,y,50,50,50,250,250,250)
   Outline("Do you want me to book it for the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    gamSchedule(slot,negDate)=1 : gamLocation(slot,negDate)=negVenue
    gamCommitment(slot,negDate)=negSongs : PlaySound sPaper : charged=1
   EndIf
   Outline("OK, i'll call them back right away to seal the deal!",x,y,50,50,50,250,250,250)
   Outline("Make sure you're ready by the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,1)
   Outline("That's OK, but do remember that touring is the best way",x,y,50,50,50,250,250,250)
   Outline("to make your name. Maybe we'll arrange something later...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;8. Radio performance offer
 If negTopic=8
  optionA$="Yes, book the gig!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hi, "+charName$(gamStar(slot))+". We've received a request for",x,y,50,50,50,250,250,250)
   Outline("you to perform "+negSongs+" songs on a LIVE radio show!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("It'd be a great opportunity to boost your profile!",x,y,50,50,50,250,250,250)
   Outline("Do you want me to book it for the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    gamSchedule(slot,negDate)=1 : gamLocation(slot,negDate)=negVenue
    gamCommitment(slot,negDate)=negSongs : PlaySound sPaper : charged=1
   EndIf
   Outline("OK, i'll call them back right away to seal the deal!",x,y,50,50,50,250,250,250)
   Outline("Make sure you're ready by the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   Outline("Do you realise how many people listen to that show?!",x,y,50,50,50,250,250,250)
   Outline("It's hard to make it big without their assistance...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;9. Store performance offer
 If negTopic=9
  optionA$="Yes, book the gig!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hi, "+charName$(gamStar(slot))+". We've received a request for",x,y,50,50,50,250,250,250)
   Outline("you to perform "+negSongs+" songs in an actual record store!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("It'd be an ideal opportunity to promote your material.",x,y,50,50,50,250,250,250)
   Outline("Do you want me to book it for the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    gamSchedule(slot,negDate)=1 : gamLocation(slot,negDate)=negVenue
    gamCommitment(slot,negDate)=negSongs : PlaySound sPaper : charged=1
   EndIf
   Outline("OK, i'll call them back right away to seal the deal!",x,y,50,50,50,250,250,250)
   Outline("Make sure you're ready by the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   Outline("Hey, i know it's not a 'proper' show - but little things",x,y,50,50,50,250,250,250)
   Outline("like that can make all the difference in the charts...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;10. TV performance offer
 If negTopic=10
  optionA$="Yes, book the gig!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hi, "+charName$(gamStar(slot))+". We've received a request for",x,y,50,50,50,250,250,250)
   Outline("you to perform "+negSongs+" songs LIVE on a TV show!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("It'd be a great opportunity to boost your profile!",x,y,50,50,50,250,250,250)
   Outline("Do you want me to book it for the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    gamSchedule(slot,negDate)=1 : gamLocation(slot,negDate)=negVenue
    gamCommitment(slot,negDate)=negSongs : PlaySound sPaper : charged=1
   EndIf
   Outline("OK, i'll call them back right away to seal the deal!",x,y,50,50,50,250,250,250)
   Outline("Make sure you're ready by the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   Outline("WHAT?! Performing on TV is like free advertising!",x,y,50,50,50,250,250,250)
   Outline("Nobody in this business is big enough to waste that...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;11. Wrestling performance offer
 If negTopic=11
  optionA$="Yes, book the gig!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hi, "+charName$(gamStar(slot))+". We've received a request for",x,y,50,50,50,250,250,250)
   Outline("you to perform "+negSongs+" songs LIVE at a wrestling show!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("It'd be a great opportunity to boost your profile!",x,y,50,50,50,250,250,250)
   Outline("Do you want me to book it for the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    gamSchedule(slot,negDate)=1 : gamLocation(slot,negDate)=negVenue
    gamCommitment(slot,negDate)=negSongs : PlaySound sPaper : charged=1
   EndIf
   Outline("OK, i'll call them back right away to seal the deal!",x,y,50,50,50,250,250,250)
   Outline("Make sure you're ready by the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   Outline("You don't like wrestling?! That's BIG business these days!",x,y,50,50,50,250,250,250)
   Outline("Plus, their music-loving demographic is the same as ours...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;12. Festival performance offer
 If negTopic=12
  optionA$="Yes, book the gig!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hi, "+charName$(gamStar(slot))+". We've received a request for you",x,y,50,50,50,250,250,250)
   Outline("to perform "+negSongs+" songs at a forthcoming music festival!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("These outdoor concerts draw the biggest audiences possible!",x,y,50,50,50,250,250,250)
   Outline("Would you want to take part on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    gamSchedule(slot,negDate)=1 : gamLocation(slot,negDate)=negVenue
    gamCommitment(slot,negDate)=negSongs : PlaySound sPaper : charged=1
   EndIf
   Outline("OK, i'll call them back right away to seal the deal!",x,y,50,50,50,250,250,250)
   Outline("Make sure you're ready by the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   Outline("NO?! A field full of fans isn't good enough for you?!",x,y,50,50,50,250,250,250)
   Outline("What are you waiting for - a performance in outer space?!",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;13. Beach performance offer
 If negTopic=13
  optionA$="Yes, book the gig!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hi, "+charName$(gamStar(slot))+". We've received a request for",x,y,50,50,50,250,250,250)
   Outline("you to perform "+negSongs+" songs at a HUGE beach party!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("These outdoor concerts draw the biggest audiences possible!",x,y,50,50,50,250,250,250)
   Outline("Would you want to take part on the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    gamSchedule(slot,negDate)=1 : gamLocation(slot,negDate)=negVenue
    gamCommitment(slot,negDate)=negSongs : PlaySound sPaper : charged=1
   EndIf
   Outline("OK, i'll call them back right away to seal the deal!",x,y,50,50,50,250,250,250)
   Outline("Make sure you're ready by the "+textWeek$(negWeek)+" of "+textMonth$(negMonth)+"...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   Outline("NO?! Do you know how hard it is to arrange these things?!",x,y,50,50,50,250,250,250)
   Outline("The authorities hardly ever let us promote beach parties...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;14. COSTUME CHANGE
 If negTopic=14
  optionA$="Yes, keep costume..." : optionB$="No, take it off!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hey, "+charName$(gamStar(slot))+", what do you think of this",x,y,50,50,50,250,250,250)
   Outline("costume that i put together? Can i wear it on stage?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 Then negStage=1
  ;positive
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    charAtt(negChar)=charAtt(negChar)+Rnd(0,3)
    charHap(negChar)=charHap(negChar)+Rnd(1,5)
    charVariable(negChar)=4 : charged=1
   EndIf
   Outline("I knew you'd like it, but the fans will like it even more!",x,y,50,50,50,250,250,250)
   Outline("I can't wait to get out there and see their reaction...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0
    charAtt(negChar)=charAtt(negChar)-Rnd(0,3)
    charHap(negChar)=charHap(negChar)-Rnd(1,5)
    charBody(negChar)=charBody(0)
    charArms(negChar)=charArms(0)
    charLegs(negChar)=charLegs(0)
    charged=1
   EndIf
   Outline("NO?! Do you mind telling me what's wrong with it?!",x,y,50,50,50,250,250,250)
   Outline("It can't be any worse than the crap YOU make us wear...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;15. WANT A GAME?
 If negTopic=15
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hello, "+charName$(gamStar(slot))+". I wanted to meet with you today",x,y,50,50,50,250,250,250)
   Outline("to talk about producing a '"+ArtistName$(gamStar(slot))+"' videogame!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("Everybody knows that games have become the new 'music video'.",x,y,50,50,50,250,250,250)
   Outline("Especially when they're in the capable hands of MDickie!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(6,1)
   Outline("Just say the word and i'll make you more famous than ever.",x,y,50,50,50,250,250,250)
   Outline("All it would cost is a production fee of $"+GetFigure$(negPayOff)+"?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1
  ;positive
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    For count=1 To 5
     char=gamChar(slot,count)
     If char>0
      charPop(char)=charPop(char)+Rnd(1,5)
      charRep(char)=charRep(char)+Rnd(1,5)
      charHap(char)=charHap(char)+Rnd(1,5)
      CheckLimits(char)
     EndIf
    Next
    gamBank(slot)=gamBank(slot)-negPayOff
    PlaySound sCash : charged=1
   EndIf
   Outline("Excellent! You'll be immortalized in a game within the month.",x,y,50,50,50,250,250,250)
   Outline("As soon as the news hits MDickie.com, your profile will soar too!",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   Outline("Really?! You DON'T want to reach new fans all over the world?!",x,y,50,50,50,250,250,250)
   Outline("That's OK. I guess some people are a little behind the times...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;16. SELL TRACK TO GAME?
 If negTopic=16
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hello, "+charName$(gamStar(slot))+". I wanted to meet with you today",x,y,50,50,50,250,250,250)
   Outline("to talk about using one of your songs in my latest game!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,1)
   Outline("The song i'm interested in is called '"+songTitle$(slot,gamAlbum(slot),negTrack)+"'.",x,y,50,50,50,250,250,250)
   Outline("I'd be willing to pay $"+GetFigure$(negPayOff)+" for the rights to it?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  ;positive
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    charVariable(negChar)=3 : gamSongSold(slot)=negTrack
    gamEndorsements(slot)=negPayOff : PlaySound sCash : charged=1
   EndIf
   Outline("Great! That track should really bring a lot to the project.",x,y,50,50,50,250,250,250)
   Outline("Appearing in an MDickie game won't hurt your profile either!",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   Outline("NO?! Why wouldn't you want to feature in one of my games?!",x,y,50,50,50,250,250,250)
   Outline("You idiots care more about 'money' than entertainment...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;17. SELL TRACK TO MOVIE?
 If negTopic=17
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hello, "+charName$(gamStar(slot))+". I wanted to meet with you today",x,y,50,50,50,250,250,250)
   Outline("to talk about using one of your songs in my latest movie!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,1)
   Outline("The song i'm interested in is called '"+songTitle$(slot,gamAlbum(slot),negTrack)+"'.",x,y,50,50,50,250,250,250)
   Outline("I'd be willing to pay $"+GetFigure$(negPayOff)+" for the rights to it?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  ;positive
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    charVariable(negChar)=3 : gamSongSold(slot)=negTrack
    gamEndorsements(slot)=negPayOff : PlaySound sCash : charged=1
   EndIf
   Outline("Great! That track will be perfect for a scene i have in mind.",x,y,50,50,50,250,250,250)
   Outline("I'm sure you'll enjoy the results when the project is done...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   Outline("NO?! Why wouldn't you want to be featured in a movie?!",x,y,50,50,50,250,250,250)
   Outline("It was going to be the hottest soundtrack of the year...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;18. SELL TRACK TO ARTIST?
 If negTopic=18
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hi, "+charName$(gamStar(slot))+". I want to do a cover version",x,y,50,50,50,250,250,250)
   Outline("of one your songs and i'd like to get your permission?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,1)
   Outline("The song i want to cover is called '"+songTitle$(slot,gamAlbum(slot),negTrack)+"'.",x,y,50,50,50,250,250,250)
   Outline("I'd be willing to pay $"+GetFigure$(negPayOff)+" for the rights to it?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  ;positive
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    charVariable(negChar)=3 : gamSongSold(slot)=negTrack
    gamEndorsements(slot)=negPayOff : PlaySound sCash : charged=1
   EndIf
   Outline("Cool! I've had some great ideas for remaking the song!",x,y,50,50,50,250,250,250)
   Outline("I'm sure you'll enjoy my version once it's recorded...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   Outline("Come on! The best thing about music is SHARING it!",x,y,50,50,50,250,250,250)
   Outline("It ruins it for the fans when artists get possessive...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;19. SELL DVD RIGHTS?
 If negTopic=19
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hello, "+charName$(gamStar(slot))+". I wanted to meet with you",x,y,50,50,50,250,250,250)
   Outline("to talk about producing a '"+ArtistName$(gamStar(slot))+"' DVD!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("It'd be a great little package for the fans. Plus, we'd",x,y,50,50,50,250,250,250)
   Outline("be willing to pay $"+GetFigure$(negPayOff)+" for your tour footage?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  ;positive
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    charRep(gamStar(slot))=charRep(gamStar(slot))-Rnd(1,5)
    gamEndorsements(slot)=negPayOff
    PlaySound sCash : charged=1
   EndIf
   Outline("Excellent! We'll see your boss about the video footage,",x,y,50,50,50,250,250,250)
   Outline("and then we can start putting something together...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   Outline("NO?! Why wouldn't you want your own DVD?! It's the best",x,y,50,50,50,250,250,250)
   Outline("way to preserve your legacy - and satisfy the fans...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf  
 ;20. PROMOTE CLOTHING LINE?
 If negTopic=20
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hello, "+charName$(gamStar(slot))+". I represent a top clothing",x,y,50,50,50,250,250,250)
   Outline("line - and we'd like to dress YOU in our latest fashions!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("We'd be willing to pay $"+GetFigure$(negPayOff)+" AND provide the outfits,",x,y,50,50,50,250,250,250)
   Outline("if you simply agree to lend your name to the products?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  ;positive
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    For count=1 To 5
     char=gamChar(slot,count)
     If char>0 And GetRace(char)=GetRace(gamStar(slot))
      charRep(char)=charRep(char)-Rnd(1,5)
      charAtt(char)=charAtt(char)-Rnd(0,3)
      charHap(char)=charHap(char)-Rnd(0,3)
      charBody(char)=charBody(gamStar(slot))
      charArms(char)=charArms(gamStar(slot))
      charLegs(char)=charLegs(gamStar(slot))
     EndIf
    Next 
    charVariable(gamStar(slot))=4
    gamEndorsements(slot)=negPayOff
    PlaySound sCash : charged=1
   EndIf
   Outline("Excellent! When the kids see you wearing these fashions",x,y,50,50,50,250,250,250)
   Outline("they'll be falling over themselves to copy your style!",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0
    charBody(gamStar(slot))=charBody(0)
    charArms(gamStar(slot))=charArms(0)
    charLegs(gamStar(slot))=charLegs(0)
    charged=1
   EndIf
   Outline("NO?! Most artists would kill for their own clothing line!",x,y,50,50,50,250,250,250)
   Outline("It can't be any worse than the crap you normally wear...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;21. CAN I LEAVE?
 If negTopic=21
  optionA$="Yes, terminate contract..." : optionB$="No, keep working!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,0)
   Outline("Listen, "+charName$(gamStar(slot))+", i think we both know that",x,y,50,50,50,250,250,250)
   Outline("things aren't really working out for me here...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("I know i've got "+charContract(negChar)+" weeks left on my contract, but",x,y,50,50,50,250,250,250)
   Outline("wouldn't it be better if you just let me go?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0 Then charContract(negChar)=0 : LeaveBand(negChar) : PlaySound sPaper : charged=1
   Outline("Thanks - that's very gracious of you. I'm sorry to leave",x,y,50,50,50,250,250,250)
   Outline("it like this, but it's better that we cut our losses...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0
    BecomeEnemies(gamStar(slot),negChar)
    charAtt(negChar)=charAtt(negChar)-Rnd(1,10)
    charHap(negChar)=charHap(negChar)-Rnd(1,10)
    charVariable(negChar)=2 : charged=1
   EndIf
   Outline("Come on! You know this is a waste of our time!",x,y,50,50,50,250,250,250)
   Outline("I can't wait until that damn contract expires...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;22. APPEAR IN A MOVIE?
 If negTopic=22
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hello, "+charName$(gamStar(slot))+". We're shooting a movie about",x,y,50,50,50,250,250,250)
   Outline("the music industry and we're looking for artists to appear!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("Would you be willing to participate? You'd have to clear out your",x,y,50,50,50,250,250,250)
   Outline("schedule for us, but there's a generous fee of $"+GetFigure$(negPayOff)+"!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  ;positive
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    For count=1 To 5
     char=gamChar(slot,count)
     If char>0
      charPop(char)=charPop(char)+1
      charRep(char)=charRep(char)-Rnd(0,3)
      charAtt(char)=charAtt(char)-Rnd(1,5)
      charHap(char)=charHap(char)+Rnd(1,5)
      If char<>gamStar(slot) Then charVacant(char)=Rnd(1,3)
     EndIf
    Next 
    For count=GetDate() To 48
     If gamSchedule(slot,count)=1 Then gamSchedule(slot,count)=0
    Next
    gamEndorsements(slot)=negPayOff
    PlaySound sCash : charged=1
   EndIf
   Outline("Excellent! This is gonna be perfect. Cancel all of your",x,y,50,50,50,250,250,250)
   Outline("existing bookings because you're a movie star now!",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   Outline("WHAT?! Most artists would kill to appear in a movie!",x,y,50,50,50,250,250,250)
   Outline("I guess you haven't got what it takes to become a star...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;23. HIRE FRIEND?
 If negTopic=23
  g=GetGender(charFriend(negChar))
  optionA$="Yes, hire "+Him$(g)+"!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,-1)
   Outline("Hi, "+charName$(gamStar(slot))+". Sorry to bother you, but",x,y,50,50,50,250,250,250)
   Outline("i'd like to make a suggestion about the group...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("My friend '"+charName$(charFriend(negChar))+"' would love to work with us!",x,y,50,50,50,250,250,250)
   Outline("Do you think we could bring "+Him$(g)+" in on a trial basis?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    If charLabel(charFriend(negChar))<>label Then Trade(charFriend(negChar),label,1)
    charBand(charFriend(negChar))=gamStar(slot)
    For count=1 To 5
     If gamChar(slot,count)=0 Then gamChar(slot,count)=charFriend(negChar) : Exit
    Next
    charRoyalsA(charFriend(negChar))=charRoyalsA(negChar)
    charRoyalsB(charFriend(negChar))=charRoyalsB(negChar)
    charRoyalsC(charFriend(negChar))=charRoyalsC(negChar)
    charContract(charFriend(negChar))=4
    charAtt(negChar)=charAtt(negChar)+Rnd(1,5)
    charHap(negChar)=charHap(negChar)+Rnd(1,10)
    charged=1
   EndIf
   Outline("Fantastic! I'll give "+Him$(g)+" a call right now! Don't worry",x,y,50,50,50,250,250,250)
   Outline("about money - "+Lower$(He$(g))+"'ll settle for whatever i'm earning...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0 Then charHap(negChar)=charHap(negChar)-Rnd(1,5) : charged=1
   Outline("OK, i know it was a lot to ask. It's just that we",x,y,50,50,50,250,250,250)
   Outline("could've done some really great things together...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;24. GET RID OF ENEMY?
 If negTopic=24
  g=GetGender(charEnemy(negChar))
  optionA$="Yes, get rid of "+Him$(g)+"!" : optionB$="No, forget it..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,-1)
   Outline("Hi, "+charName$(gamStar(slot))+". Sorry to bother you, but",x,y,50,50,50,250,250,250)
   Outline("i'd like to make a suggestion about the group...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("Nobody wants "+charName$(charEnemy(negChar))+" here, so why don't we get",x,y,50,50,50,250,250,250)
   Outline("rid of "+Him$(g)+"? Let's just tear up "+Lower$(His$(g))+" contract!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,0)
   If charged=0
    BecomeEnemies(gamStar(slot),charEnemy(negChar))
    LeaveBand(charEnemy(negChar))
    charRep(negChar)=charRep(negChar)-Rnd(1,5)
    charAtt(negChar)=charAtt(negChar)-Rnd(1,5)
    charHap(negChar)=charHap(negChar)+Rnd(1,10)
    charged=1
   EndIf
   Outline("Haha! We don't even have to pay "+Him$(g)+" off either...",x,y,50,50,50,250,250,250)
   Outline("Contracts might not be breakable - but bones are!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0 Then charHap(negChar)=charHap(negChar)-Rnd(1,5) : charged=1
   Outline("Come on! You're seriously saying you want "+Him$(g)+" here?!",x,y,50,50,50,250,250,250)
   Outline(He$(g)+"'s been holding us back ever since "+Lower$(He$(g))+" arrived...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;25. SEND ENEMY HOME!
 If negTopic=25
  g=GetGender(charEnemy(negChar))
  optionA$="Yes, send "+Him$(g)+" home..." : optionB$="No, calm down!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,-1)
   Outline("Hi, "+charName$(gamStar(slot))+". Sorry to bother you, but i",x,y,50,50,50,250,250,250)
   Outline("need to talk to you about the state of the group...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("I can't stand working with "+charName$(charEnemy(negChar))+"! Can't you",x,y,50,50,50,250,250,250)
   Outline("send "+Him$(g)+" home for just one week, so that i can relax?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    charAtt(charEnemy(negChar))=charAtt(charEnemy(negChar))-Rnd(1,5)
    charHap(charEnemy(negChar))=charHap(charEnemy(negChar))-Rnd(1,5)
    charAtt(negChar)=charAtt(negChar)+Rnd(1,5)
    charHap(negChar)=charHap(negChar)+Rnd(1,5)
    charVacant(charEnemy(negChar))=1 : charged=1
   EndIf
   Outline("Thank God for that! Sorry to put you on the spot, but",x,y,50,50,50,250,250,250)
   Outline("we'd be killing each other if "+Lower$(He$(g))+" was still around...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0
    charAtt(negChar)=charAtt(negChar)-Rnd(1,5)
    charHap(negChar)=charHap(negChar)-Rnd(1,5)
    charVacant(negChar)=1 : charged=1
   EndIf
   Outline("Fine! If "+Lower$(He$(g))+"'s here then i'm NOT! I guess home is",x,y,50,50,50,250,250,250)
   Outline("the only place i can go to escape from this circus...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;26. CHANGE ROLE?
 If negTopic=26
  optionA$="Yes, change role..." : optionB$="No, forget it!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,-1)
   Outline("Hi, "+charName$(gamStar(slot))+". Sorry to bother you, but",x,y,50,50,50,250,250,250)
   Outline("i'd like to make a suggestion about the group...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650 And negTrack=0
   Speak(6,2)
   Outline("I'm tired of being in the limelight all the time!",x,y,50,50,50,250,250,250)
   Outline("Would it be possible for me to play a backstage role?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650 And negTrack>0
   Speak(6,2)
   Outline("I'm getting bored of my current role, but i'd love to",x,y,50,50,50,250,250,250)
   Outline("become a "+Lower$(textRole$(negTrack))+"! Can we arrange that?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    charAtt(negChar)=charAtt(negChar)+Rnd(1,5)
    charHap(negChar)=charHap(negChar)+Rnd(1,5)
    charRole(negChar)=negTrack : charVariable(negChar)=6
    charged=1
   EndIf
   Outline("Cool! You won't regret taking a chance on me like this!",x,y,50,50,50,250,250,250)
   Outline("I can't wait to get to grips with my new role...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0
    charAtt(negChar)=charAtt(negChar)-Rnd(1,10)
    charHap(negChar)=charHap(negChar)-Rnd(1,10)
    charged=1
   EndIf
   Outline("Oh, great - so i'm stuck in this rut forever?!",x,y,50,50,50,250,250,250)
   Outline("I can't stand not being able to express myself...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;27. BUY TRACK FROM ARTIST?
 If negTopic=27
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hi, "+charName$(gamStar(slot))+". I'm "+charName$(negChar)+" from",x,y,50,50,50,250,250,250)
   Outline(labName$(charLabel(negChar))+", and i've got a proposition for you...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("I've written a song that would suit your style perfectly!",x,y,50,50,50,250,250,250)
   Outline("I'd be willing to sell it to you for just $"+GetFigure$(negPayOff)+"?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  ;positive
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    BecomeFriends(gamStar(slot),negChar)
    songState(slot,gamAlbum(slot),negTrack)=1
    songPop(slot,gamAlbum(slot),negTrack)=DeliverRating(charPop(negChar),5)
    songArt(slot,gamAlbum(slot),negTrack)=DeliverRating(charPop(negChar),5)
    songStyle(slot,gamAlbum(slot),negTrack)=2
    songTone(slot,gamAlbum(slot),negTrack)=1
    gamProduced=1 : AutoProduce()
    gamBank(slot)=gamBank(slot)-negPayOff
    PlaySound sCash : charged=1
   EndIf
   Outline("Great! Some artists are funny about using foreign material,",x,y,50,50,50,250,250,250)
   Outline("but i swear you'll love this track i've produced for you!",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0 Then BecomeEnemies(gamStar(slot),negChar) : charged=1
   Outline("Hey, i was only trying to hook you up with a hit!",x,y,50,50,50,250,250,250)
   Outline("You'll never make a great album with that attitude...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;28. SOCIALIZE WITH ARTIST?
 If negTopic=28
  optionA$="Yes, become friends!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hi, "+charName$(gamStar(slot))+". I'm "+charName$(negChar)+" from",x,y,50,50,50,250,250,250)
   Outline(labName$(charLabel(negChar))+". We're on the same card tonight!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("Do you wanna hang out with my crew after the show?",x,y,50,50,50,250,250,250)
   Outline("I'm sure we could learn a lot from each other!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  ;positive
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0 Then BecomeFriends(gamStar(slot),negChar) : charged=1
   Outline("Cool! I'll catch up with you later and we'll talk.",x,y,50,50,50,250,250,250)
   Outline("In the meantime, good luck with your performance!",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0 Then BecomeEnemies(gamStar(slot),negChar) : charged=1
   Outline("Damn, what's wrong with you?! I was just being friendly!",x,y,50,50,50,250,250,250)
   Outline("Everybody knows this business is all about connections...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;29. CONDUCT AN INTERVIEW?
 If negTopic=29
  optionA$="Yes, accept $"+GetFigure$(negPayOff)+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hello, "+charName$(gamStar(slot))+". I write for Popscene Magascene,",x,y,50,50,50,250,250,250)
   Outline("and we'd love to publish an article about your career!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("Are you free to spend the day giving us an interview?",x,y,50,50,50,250,250,250)
   Outline("We'd be willing to pay $"+GetFigure$(negPayOff)+" for your story!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  ;positive
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    For count=1 To 5
     char=gamChar(slot,count)
     If char>0
      charPop(char)=charPop(char)+Rnd(0,1)
      charRep(char)=charRep(char)+1
     EndIf
    Next 
    If gamSchedule(slot,GetDate())=1 Then gamSchedule(slot,GetDate())=0
    gamEndorsements(slot)=negPayOff
    PlaySound sCash : charged=1
   EndIf
   Outline("That's great! Cancel any bookings you've got today, because",x,y,50,50,50,250,250,250)
   Outline("you're mine for the next few hours! I want all the details...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   Outline("You DON'T want to appear in the industry's #1 magazine?!",x,y,50,50,50,250,250,250)
   Outline("That article could have really put you on the map...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;30. WANT SCIENTOLOGY TRAINING?
 If negTopic=30
  optionA$="Yes, pay $"+GetFigure$(negPayOff*charBandSize(gamStar(slot)))+"!" : optionB$="No thanks..."
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Hello, "+charName$(gamStar(slot))+". I wanted to meet with you",x,y,50,50,50,250,250,250)
   Outline("to talk about the benefits of Scientology training...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("By unlocking the secrets of your mind, i can increase",x,y,50,50,50,250,250,250)
   Outline("the skills and productivity of your entire team!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(6,1)
   Outline("You can't really put a price on such life-changing benefits,",x,y,50,50,50,250,250,250)
   Outline("but i could arrange it for just $"+GetFigure$(negPayOff)+" per person?",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1
  ;positive
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,2)
   If charged=0
    For count=1 To 5
     char=gamChar(slot,count)
     If char>0
      charAtt(char)=charAtt(char)+Rnd(1,3)
      charPro(char)=charPro(char)+Rnd(1,3)
      charWri(char)=charWri(char)+Rnd(1,3)
      charPer(char)=charPer(char)+Rnd(1,3)
      charTal(char)=charTal(char)+Rnd(1,3)
      gamBank(slot)=gamBank(slot)-negPayOff
      CheckLimits(char)
     EndIf
    Next
    If gamSchedule(slot,GetDate())=1 Then gamSchedule(slot,GetDate())=0
    PlaySound sCash : charged=1
   EndIf
   Outline("Excellent! We can begin auditing right away! When i'm done,",x,y,50,50,50,250,250,250)
   Outline("you'll feel like your capabilities are truly unlimited...",x,y+35,50,50,50,250,250,250)
  EndIf
  ;negative
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   Outline("Sorry, i know it's a strange concept to grasp. Just get",x,y,50,50,50,250,250,250)
   Outline("back to your mindless existence and forget we ever met...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;31. BLACKMAIL (TALENT)
 If negTopic=31
  optionA$="Yes, pay $"+GetFigure$(negPayOff)+"..." : optionB$="No, forget it!"
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,0)
   Outline("Hey, "+charName$(gamStar(slot))+", i don't think you respect",x,y,50,50,50,250,250,250)
   Outline("the fact that i'm the one holding this act together!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("Everybody knows i'm the most talented member of the group.",x,y,50,50,50,250,250,250)
   Outline("Hit me off with $"+GetFigure$(negPayOff)+" or i'll walk out and prove it!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then negStage=1
  If negStage=2 And negTim>25 And negVerdict=1
   Speak(6,1)
   If charged=0
    charRep(negChar)=charRep(negChar)-Rnd(1,5)
    charAtt(negChar)=charAtt(negChar)-Rnd(1,10)
    gamBank(slot)=gamBank(slot)-negPayOff
    PlaySound sCash : charged=1
   EndIf
   Outline("Good! I'm glad you finally acknowledged my importance.",x,y,50,50,50,250,250,250)
   Outline("In future, give me the respect (and money) that i deserve...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negVerdict=-1
   Speak(6,0)
   If charged=0
    BecomeEnemies(gamStar(slot),negChar)
    charAtt(negChar)=charAtt(negChar)-Rnd(1,10)
    charHap(negChar)=charHap(negChar)-Rnd(1,10)
    charVariable(negChar)=2 : charged=1
   EndIf
   Outline("Oh, you think i'm bluffing?! Fine, i'm out of here!",x,y,50,50,50,250,250,250)
   Outline("Let's see how well you do without my expertise...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;************************ MISSIONS ****************************************
 ;standard intro
 If negTopic=>50 And negTopic=<59
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,0)
   Outline("Listen, "+charName$(gamStar(slot))+", i've been keeping a close eye",x,y,50,50,50,250,250,250)
   Outline("on your progress and i think changes need to be made...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;50. MISSION 1: ATTAIN POPULARITY
 If negTopic=50
  gamMission(slot)=1 : gamTarget(slot)=gamPop+5 : gamDeadline(slot)=GetDate()+8
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("You need to show me that your act is going somewhere.",x,y,50,50,50,250,250,250)
   Outline("Raise your popularity by 5% within 2 months - or you're out!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 Then go=1
 EndIf
 ;51. MISSION 2: ATTAIN REPUTATION
 If negTopic=51
  gamMission(slot)=2 : gamTarget(slot)=gamRep+5 : gamDeadline(slot)=GetDate()+8
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("Your dubious reputation is cause for concern. Raise it",x,y,50,50,50,250,250,250)
   Outline("by 5% over the next couple of months - or you're out!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 Then go=1
 EndIf
 ;52. MISSION 3: ATTAIN WEALTH
 If negTopic=52
  gamMission(slot)=3 : gamTarget(slot)=gamBank(slot)+100000 : gamDeadline(slot)=GetDate()+8
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("I'm not entirely convinced that your act can make money.",x,y,50,50,50,250,250,250)
   Outline("Prove me wrong by earning $100'000 over the next 2 months!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 Then go=1
 EndIf
 ;53. MISSION 4: ATTAIN CHARACTER
 If negTopic=53
  g=GetGender(gamTarget(slot))
  gamMission(slot)=4 : gamDeadline(slot)=GetDate()+4
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("I've heard great things about an artist called '"+charName$(gamTarget(slot))+"'.",x,y,50,50,50,250,250,250)
   Outline("Find "+Him$(g)+" and sign "+Him$(g)+" before i lose interest in your tired act!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 Then go=1
 EndIf
 ;54. MISSION 5: REMOVE CHARACTER
 If negTopic=54
  g=GetGender(gamTarget(slot))
  gamMission(slot)=5 : gamDeadline(slot)=GetDate()+4
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("'"+charName$(gamTarget(slot))+"' is the weakest link and needs to leave.",x,y,50,50,50,250,250,250)
   Outline("Get rid of "+Him$(g)+" when the time comes - or i'll get rid of YOU!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 Then go=1
 EndIf
 ;55. MISSION 6: ATTAIN PLAYLIST
 If negTopic=55
  gamMission(slot)=6 : gamTarget(slot)=CountSongs(gamAlbum(slot))+3 : gamDeadline(slot)=GetDate()+8
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("This album is taking longer that we'd like, so i'm giving",x,y,50,50,50,250,250,250)
   Outline("you a deadline of 2 months to produce 3 new tracks!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 Then go=1
 EndIf
 ;56. MISSION 7: ATTAIN POPULAR SONG
 If negTopic=56
  gamMission(slot)=7 : gamDeadline(slot)=GetDate()+8
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("Your playlist is lacking a truly entertaining song.",x,y,50,50,50,250,250,250)
   Outline("Record one over the next 2 months - or you're out!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 Then go=1
 EndIf 
 ;57. MISSION 8: ATTAIN ARTISTIC SONG
 If negTopic=57
  gamMission(slot)=8 : gamDeadline(slot)=GetDate()+8
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("Your playlist is lacking a truly artistic song.",x,y,50,50,50,250,250,250)
   Outline("Record one over the next 2 months - or you're out!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 Then go=1
 EndIf
 ;58. MISSION 9: ATTAIN RECORD DEAL
 If negTopic=58
  gamMission(slot)=9 : gamDeadline(slot)=GetDate()+8
  If gamExperience(slot)>50 Then gamDeadline(slot)=GetDate()+4
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("I'm afraid there's only so long i can support you!",x,y,50,50,50,250,250,250)
   Outline("Get a record deal soon or we'll have to call it a day...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 Then go=1
 EndIf
 ;59. MISSION 10: GET OUT OF DEBT
 If negTopic=59
  gamMission(slot)=10 : gamDeadline(slot)=GetDate()+2
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0)
   Outline("How the hell have you managed to blow all that money?!",x,y,50,50,50,250,250,250)
   Outline("If you don't get out of debt soon then you're history...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 Then go=1
 EndIf 
 ;60. MISSION ACCOMPLISHED!
 If negTopic=60
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,2)
   Outline("Congratulations, "+charName$(gamStar(slot))+"! You followed my",x,y,50,50,50,250,250,250)
   Outline("advice and made your act better than ever...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,2)
   Outline("As a reward for your struggle, here's a $"+GetFigure$(negPayOff)+" bonus!",x,y,50,50,50,250,250,250)
   Outline("I'll still be watching you though, so don't let things slip...",x,y+35,50,50,50,250,250,250)
   If charged=0 Then gamEndorsements(slot)=negPayOff : PlaySound sCash : charged=1
  EndIf
  If negStage=0 And negTim>700 Then gamMission(slot)=0 : go=1
 EndIf
 ;61. MISSION FAILED! (LABEL)
 If negTopic=61
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,0) : ChannelPitch chSong,40000
   Outline("Well, "+charName$(gamStar(slot))+", your time is up and",x,y,50,50,50,250,250,250)
   Outline("you've blatantly failed to follow my advice!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0) : ChannelPitch chSong,40000
   Outline("Unfortunately for you, i wasn't bluffing: YOU'RE FIRED!",x,y,50,50,50,250,250,250)
   Outline("We only deal with artists that can deliver the goods...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 Then gamMission(slot)=0 : go=1
 EndIf 
 ;62. MISSION FAILED! (UNDERGROUND)
 If negTopic=62
  If negStage=0 And negTim>25 And negTim<325
   Speak(6,0) : ChannelPitch chSong,40000
   Outline("Well, "+charName$(gamStar(slot))+", your time is up and it",x,y,50,50,50,250,250,250)
   Outline("looks like you've failed to deliver the goods...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>350 And negTim<650
   Speak(6,0) : ChannelPitch chSong,40000
   Outline("Unfortunately, i wasn't bluffing: YOU'RE HISTORY!",x,y,50,50,50,250,250,250)
   Outline("There's nothing else i can do for your pathetic career...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=0 And negTim>700 Then gamMission(slot)=0 : go=1
 EndIf    
 ;OPTION BOX
 If negStage=1 And negVerdict=0
  SetFont font(1)
  If foc=1 Then Speak(1,2)
  If foc=2 Then Speak(1,0)
  DrawBox(1,x,y,1,0)
  DrawOption(1,x,y,optionA$,"",0)
  DrawBox(2,x,y+35,1,0)
  DrawOption(2,x,y+35,optionB$,"",0)
  ;stat reminder
  If negPayOff>0 Or negChar=labOwner(label)
   DrawGamProfile(gamStar(slot),170,25,1)
  Else
   DrawProfile(negChar,170,25,1)
  EndIf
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
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity light
For cyc=1 To no_plays
 If pChar(cyc)>0 Then FreeEntity p(cyc)
Next
;fired from label
If negTopic=61 Then LeaveLabel()
;proceed
SaveWorld()
SaveChars()
SaveProgress()
If negTopic<>4 Then label=charLabel(gamStar(slot))
;clock pay-offs
If gamEndorsements(slot)>0 Then Finances(3)
screen=8
;spontaneous performance!
If negTopic=4 And negVerdict=1 
 gamSchedule(slot,GetDate())=0
 stage=0 : wAtmos=0 : no_songs=1
 screen=4
EndIf
;retire/fired!
If (negTopic=-1 And negVerdict=1) Or negTopic=62 Then screen=17
End Function

;GET SONG TO SELL
Function GetSong()
 value=0
 If CountSongs(gamAlbum(slot))>0 
  Repeat
   value=Rnd(1,14)
  Until songState(slot,gamAlbum(slot),value)>0 
 EndIf 
 Return value
End Function