;//////////////////////////////////////////////////////////////////////////////
;---------------------------- POPSCENE 2: NEGOTIATIONS ------------------------
;//////////////////////////////////////////////////////////////////////////////

;----------------------------------------------------------------
;//////////////////// RISK CONTRACT OFFERS //////////////////////
;----------------------------------------------------------------
Function RiskContractOffers()
 ;renewal
 fed=0 
 If charContract(gamChar)=0 And charFed(gamChar)=<4 And fedSize(5)<optRosterLim Then fed=charFed(gamChar)
 ;new offer
 If fed=0 And CountExperience(gamChar,0)>4
  chance=100-GetBandValue(gamChar)
  If charContract(gamChar)>0 And chance<charContract(gamChar)*10 Then chance=charContract(gamChar)*10
  If chance<20 Then chance=20
  randy=Rnd(0,chance)
  interest=1
  If albumRelease(gamAlbum)=>1 And albumRelease(gamAlbum)=<14
   interest=songPop(gamAlbum,albumRelease(gamAlbum))+songArt(gamAlbum,albumRelease(gamAlbum))
  EndIf
  If albumRelease(gamAlbum)=99
   interest=GetAlbumScore(gamAlbum,1)+GetAlbumScore(gamAlbum,2)
  EndIf
  If gamSchedule(gamDate-1)=>1 And gamSchedule(gamDate-1)=<3 Then interest=gamPopResult(gamDate-1)+gamArtResult(gamDate-1)
  If randy=<interest
   its=0
   Repeat
    fed=Rnd(1,4) : satisfied=1
    If charRelationship(fedBooker(fed),gamChar)=<0
     randy=Rnd(0,1)
     If randy=0 And AveragePopularity(gamChar)<fedPopularity(fed)-10 Then satisfied=0
     randy=Rnd(0,1)
     If randy=0 And AverageReputation(gamChar)<fedReputation(fed)-10 Then satisfied=0
     randy=Rnd(0,1)
     If randy=0 And charExperience(gamChar,fed)>0 Then satisfied=0
    EndIf
    randy=Rnd(0,1)
    If (randy=0 And fedSize(fed)>30) Or fedSize(fed)=>optRosterLim Then satisfied=0
    If fed=charFed(gamChar) Or charRelationship(fedBooker(fed),gamChar)<0 Then satisfied=0 
    If fedBank(fed)/2<charWorth(gamChar)*charContract(gamChar) Then satisfied=0 
    its=its+1
    If its>100 Then fed=0 : satisfied=1
   Until satisfied=1
  EndIf
  ;promised offer
  ;If gamAgreement(21)>0 And gamAgreement(21)<>charFed(gamChar) Then fed=gamAgreement(21)
 EndIf
 ;execute
 If fed>0 And fedBooker(fed)>0 Then negChar=fedBooker(fed) : screen=52 : NegotiateDeal()
 ;gamAgreement(21)=0
End Function

;------------------------------------------------------------------------------
;///////////////////////// 52. DEAL NEGOTIATIONS //////////////////////////////
;------------------------------------------------------------------------------
Function NegotiateDeal()
;get setting
Loader("Please Wait","Meeting "+charName$(negChar))
ChannelVolume chTheme,0.5
fed=charFed(negChar)
negSetting=1 : camFoc=2
PrepareMeeting()
;get working value
negChunk=GetBandValue(gamChar)-25
If negChunk<25 Then negChunk=25
If charFed(gamChar)=5 Then negChunk=negChunk/2 ;unemployed
If charRelationship(fedBooker(fed),gamChar)<0 Then negChunk=negChunk/2 ;boss vendetta
;false perceptions 
negWorth=PercentOf#(negWorth,Rnd(75,125))
negChunk=Int(PercentOf#(negChunk,Rnd(90,110)))
;learning curve
curve=50+CountExperience(gamChar,0)
If curve>100 Then curve=100
negChunk=Int(PercentOf#(negChunk,curve)) 
;translate worth
magnifier#=Float#(negChunk)/5
If magnifier#<1.0 Then magnifier#=1.0
negWorth=Int(Float#(negChunk*negChunk)*magnifier#)
wealth=75+(fedPopularity(fed)-50) 
negWorth=Int(PercentOf#(negWorth,wealth)) ;filter through label resources
If fed=1 Then negWorth=PercentOf#(negWorth,150)
;If charWorth(gamChar)>0 And negWorth>charWorth(gamChar)*2 Then negWorth=charWorth(gamChar)*2 ;never more than double
negWorth=RoundOff(negWorth,100) 
If negWorth<1000 Then negWorth=1000
negRoyaltyWorth=negChunk*3
;initial contract
negChances=Rnd(1,charAttitude(negChar)/9)
negContract=Rnd(12,48)
negInitialContract=negContract
negPayOff=negWorth*negContract
negPayOff=PercentOf#(negPayOff,charAttitude(fedBooker(fed)))
For count=1 To 3
 negRoyalties(count)=0
Next
royalties=Rnd(negRoyaltyWorth/4,negRoyaltyWorth)
royalties=PercentOf#(royalties,charAttitude(fedBooker(fed)))
If fed=1 Then royalties=royalties/2
If royalties>0
 For count=1 To royalties
  Repeat
   royalty=Rnd(0,3)
   ;If royalty>3 Then royalty=3
   If royalty=0 And fed=2 Then royalty=1
   If royalty=0 And fed=3 Then royalty=2
   If royalty=0 And (fed=1 Or fed=>4) Then royalty=3
  Until negRoyalties(royalty)<75
  negRoyalties(royalty)=negRoyalties(royalty)+1
 Next
 cut#=GetPercent#(royalties,negRoyaltyWorth)
 negPayOff=negPayOff-PercentOf#(negPayOff,cut#)
 If negPayOff<0 Then negPayOff=0
EndIf
For count=1 To 3
 negInitialRoyalties(count)=negRoyalties(count)
Next
negPayOff=RoundOff(negPayOff,100)
If negPayOff>10000 Then negPayOff=RoundOff(negPayOff,1000)
negInitialPayOff=negPayOff
;reset progress
negTim=0 : negStage=0
;frame rating
timer=CreateTimer(30)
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
    If gotim>25 Then negTim=negTim+1 
    ;speed-ups
    If gotim>0 And negStage<>1 And negStage<>3 And keytim=0
	 If KeyDown(1) Or MouseDown(1) Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	EndIf
	
	;CONFIGURATION
	If gotim>20 And keytim=0 And (negStage=1 Or negStage=3)
	 ;adjust contract
	 If negStage=1 And foc=>1 And foc=<5
	  ;browse left
	  If MouseDown(2)
	   range=100
	   If negPayOff=>2000 Then range=1000
	   If negPayOff=>110000 Then range=10000
	   If foc=1 Then negPayOff=negPayOff-range : PlaySound sMenuBrowse : keytim=3
       For count=1 To 3
	    If foc=1+count Then negRoyalties(count)=negRoyalties(count)-1 : PlaySound sMenuBrowse : keytim=3
	   Next 
	   If foc=5 Then negContract=negContract-1 : PlaySound sMenuBrowse : keytim=3
	  EndIf
	  ;browse right
	  If MouseDown(1)
	   range=100
	   If negPayOff=>1000 Then range=1000
	   If negPayOff=>100000 Then range=10000
	   If foc=1 Then negPayOff=negPayOff+range : PlaySound sMenuBrowse : keytim=3
	   For count=1 To 3
	    If foc=1+count Then negRoyalties(count)=negRoyalties(count)+1 : PlaySound sMenuBrowse : keytim=3
	   Next 
	   If foc=5 Then negContract=negContract+1 : PlaySound sMenuBrowse : keytim=3
	  EndIf
	  ;reset
	  If KeyDown(14)
	   PlaySound sMenuBrowse : keytim=10
	   If foc=1 Then negPayOff=negInitialPayOff
	   For count=1 To 3
	    If foc=1+count Then negRoyalties(count)=negInitialRoyalties(count)
	   Next
	   If foc=5 Then negContract=negInitialContract
	  EndIf
	 EndIf
	 ;submit proposal
	 If foc=6 And MouseDown(1)
	  PlaySound sMenuGo : keytim=15
	  If negStage=1 
	   negStage=2 : negTim=0
	   If DealChanged() Then negVerdict=GetDealVerdict() Else negVerdict=0
	  EndIf
	  If negStage=3 Or DealChanged()=0 Then negStage=4 : negTim=0
	 EndIf
	 ;cancel
	 If (foc=0 And MouseDown(1)) Or KeyDown(1)
	  PlaySound sMenuBack : keytim=15
	  negStage=5 : negTim=0
	 EndIf
	EndIf
	;check limits
	If negPayOff<0 Then negPayOff=0
	If negPayOff>1000000 Then negPayOff=1000000  
    For count=1 To 3
	 If negRoyalties(count)<0 Then negRoyalties(count)=0
	 If negRoyalties(count)>100 Then negRoyalties(count)=100 
	Next 
	If negContract<1 Then negContract=1
	If negContract>48 Then negContract=48
	
	;PLAYER CYCLE
	For cyc=1 To no_plays
	 If pChar(cyc)>0
	  ;facial expressions
	  RandomizeAnimation(cyc)
	  FacialExpressions(cyc)
	  ;shadows
	  For limb=1 To 50
       If pShadow(cyc,limb)>0
        RotateEntity pShadow(cyc,limb),90,EntityYaw(pLimb(cyc,limb),1),0
        PositionEntity pShadow(cyc,limb),EntityX(pLimb(cyc,limb),1),pY#(cyc)+0.4,EntityZ(pLimb(cyc,limb),1)
       EndIf
      Next
     EndIf   
	Next
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next  
 ;animation override
 For cyc=1 To no_plays
  viable=1
  If negSetting=1
   If cyc=1 And pFoc(cyc)=2 Then viable=0
   If cyc=2 And pFoc(cyc)=1 Then viable=0
  EndIf
  If viable=1 And pFoc(cyc)>0 And pChar(cyc)>0 And pChar(pFoc(cyc))>0
   PointHead(cyc,FindChild(p(pFoc(cyc)),"Head"))
  EndIf
 Next
 
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),rX#(400),rY#(60)
 ;stat reminder
 If pChar(camFoc)=gamChar
  DrawBandProfile(gamChar)
 Else
  DrawLabelProfile(fed)
 EndIf
 ;reset speech
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;reset subtitles
 lineA$="" : lineB$=""
 redLineA$="" : redLineB$=""
 greenLineA$="" : greenLineB$=""
 ;------------- INTRODUCTIONS -----------------
 ;renew with existing label
 If negStage=0 And fed=charFed(gamChar)
  If negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Hi, "+charName$(gamChar)+". Your contract with us has"
   lineB$="expired, so we need to talk about your future..."
  EndIf
  If negTim>350 And negTim<650 And negWorth<charWorth(gamChar)
   Speak(2,1,1)
   lineA$="To be honest, things aren't working out too well"
   lineB$="and we'd like to reflect that with these changes:"
  EndIf
  If negTim>350 And negTim<650 And negWorth=>charWorth(gamChar)
   Speak(2,1,3)
   lineA$="I must admit that we're pleased with your progress,"
   lineB$="so we'd be happy to keep you on with this deal:"
  EndIf
  If negTim>650 Then camFoc=1
  If negTim>675 Then negStage=1 : negTim=0 : keytim=20
 EndIf
 ;approached by new label
 If negStage=0 And fed<>charFed(gamChar)
  If negTim>25 And negTim<325 And charExperience(gamChar,fed)=0
   Speak(2,1,3)
   lineA$="Nice to meet you, "+charName$(gamChar)+". We invited you here"
   lineB$="today to discuss working for "+fedName$(fed)+"?"
  EndIf
  If negTim>25 And negTim<325 And charExperience(gamChar,fed)>0
   Speak(2,1,3)
   lineA$="Nice to see you again, "+charName$(gamChar)+". We'd like to talk"
   lineB$="about bringing you back to "+fedName$(fed)+"?"
  EndIf
  If negTim>350 And negTim<650 And negWorth=<charWorth(gamChar)
   Speak(2,1,1)
   lineA$="You're not exactly a priority for us right now, but"
   lineB$="we'd consider bringing you onboard with this deal:"
  EndIf
  If negTim>350 And negTim<650 And negWorth>charWorth(gamChar)
   Speak(2,1,3)
   lineA$="We feel you'd make a great addition to the roster,"
   lineB$="and we're prepared to make it happen with this deal:"
  EndIf
  If negTim>650 Then camFoc=1
  If negTim>675 Then negStage=1 : negTim=0 : keytim=20
 EndIf
 ;--------------- CONTRACT SETUP --------------------
 If negStage=1 Or negStage=3
  ;facial expression
  mood=2
  If foc=0 Then mood=1
  If foc=6 Then mood=3
  Speak(1,2,mood)
  ;options
  y=455
  ;Color 5,5,5 : Rect rX#(0),rY#(y),rX#(800),rY#(600-y),1
  ;Color 0,0,0 : Rect rX#(0),rY#(y),rX#(800),rY#(600-y),0
  ;Color 0,0,0 : Rect rX#(0)+1,rY#(y)+1,rX#(800)-1,rY#(600-y)-1,0
  Color 0,0,0 : Rect rX#(0),rY#(y),rX#(800),rY#(600-y),1
  DrawOption(0,rX#(120),rY#(y+74),"<<< WITHDRAW <<<","")
  DrawOption(1,rX#(400),rY#(y+20),"Advance","$"+GetFigure$(negPayOff))
  DrawOption(2,rX#(400)+1,rY#(y+48),"Music Sales",negRoyalties(1)+"%")
  DrawImage gRoyalties(1),rX#(400),rY#(y+48)
  DrawOption(3,rX#(400)+1,rY#(y+74),"Ticket Sales",negRoyalties(2)+"%")
  DrawImage gRoyalties(2),rX#(400),rY#(y+74)
  DrawOption(4,rX#(400)+1,rY#(y+100),"Endorsements",negRoyalties(3)+"%")
  DrawImage gRoyalties(3),rX#(400),rY#(y+100)
  DrawOption(5,rX#(400),rY#(y+128),"Contract",negContract+" weeks") 
  namer$=">>> PROPOSE >>>"
  If DealChanged()=0 Then namer$=">>> ACCEPT >>>"
  If negStage=3 Then namer$=">>> CONFIRM >>>"
  DrawOption(6,rX#(680),rY#(y+74),namer$,"")
 EndIf
 ;------------------ VERDICTS -----------------------------
 If negStage=2 And negTim>10 Then camFoc=2
 ;acceptances
 If negStage=2 And negVerdict=0
  If negTim>25 And negTim<325
   Speak(2,1,3)
   greenLineA$="OK, I'm happy to draw up that contract for you!"
   greenLineB$="Just confirm the details and it's a done deal..."
  EndIf
  If negTim>350 Then negStage=3 : negTim=0 : keytim=15
 EndIf
 ;urgent objections
 If negStage=2 And negVerdict=1
  If negTim>25 And negTim<325
   Speak(2,1,3) 
   redLineA$="Sorry, but we can't afford to pay out $"+GetFigure$(negPayOff)+"."
   redLineB$="You'll have to factor that into the royalties..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=2
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="No, you can't have "+negRoyalties(2)+"% of the ticket sales!"
   redLineB$="We need to cover the administrative costs..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=3
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="No, you can't have "+negRoyalties(1)+"% of the music sales!"
   redLineB$="We need to cover the manufacturing costs..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 ;payment objections
 If negStage=2 And negVerdict=10
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="No, you can't have $"+GetFigure$(negPayOff)+" AND those royalties!"
   redLineB$="At least one of those figures has to come down..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=11
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="No, you can't substantiate a $"+GetFigure$(negPayOff)+" advance!"
   redLineB$="The figure we offered you was perfectly reasonable..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=12
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="No, you're in no position to demand those royalties!"
   redLineB$="The points we offered you were perfectly reasonable..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=13
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="No, a "+negContract+"-week contract isn't worth that much!"
   redLineB$="We can't invest in you if you're not committed..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 ;royalty preferences
 If negStage=2 And negVerdict=21
  If negTim>25 And negTim<325
   Speak(2,1,3) 
   redLineA$="Sorry, but at "+fedName$(fed)+" we prefer to give"
   redLineB$="artists bigger advances instead of royalties!"
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=22
  If negTim>25 And negTim<325
   Speak(2,1,3) 
   redLineA$="Sorry, but at "+fedName$(fed)+" we prefer to give"
   redLineB$="artists more music royalties than anything else!"
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=23
  If negTim>25 And negTim<325
   Speak(2,1,3) 
   redLineA$="Sorry, but at "+fedName$(fed)+" we prefer to give"
   redLineB$="artists more ticket royalties than anything else!"
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=24
  If negTim>25 And negTim<325
   Speak(2,1,3) 
   redLineA$="Sorry, but at "+fedName$(fed)+" we prefer to give our"
   redLineB$="artists more endorsement royalties than anything else!"
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 ;----------------- ENDINGS -----------------------
 If negStage=>4 And negTim>10 Then camFoc=2
 ;successful deal
 If negStage=4 And fed<>charFed(gamChar)
  If negTim>25 And negTim<325 And charExperience(gamChar,fed)=0
   Speak(2,1,3)
   If charged=0 Then fedBank(fed)=fedBank(fed)-negPayOff : gamBank=gamBank+negPayOff : PlaySound sCash : charged=1
   lineA$="Great, welcome to "+fedName$(fed)+"!"
   lineB$="I'm sure you'll be an asset to the label..."
  EndIf
  If negTim>25 And negTim<325 And charExperience(gamChar,fed)>0
   Speak(2,1,3)
   If charged=0 Then fedBank(fed)=fedBank(fed)-negPayOff : gamBank=gamBank+negPayOff : PlaySound sCash : charged=1
   lineA$="Great, welcome back to "+fedName$(fed)+"!"
   lineB$="We can't wait to have you back in the studio..."
  EndIf
  If negTim>375 Then go=1
 EndIf
 ;successful renewl
 If negStage=4 And fed=charFed(gamChar)
  If negTim>25 And negTim<325
   Speak(2,1,3)
   If charged=0 Then fedBank(fed)=fedBank(fed)-negPayOff : gamBank=gamBank+negPayOff : PlaySound sCash : charged=1
   lineA$="Good, I'm glad we could come to an arrangement!"
   lineB$="Let's make the next "+negContract+" weeks the best yet..."
  EndIf
  If negTim>375 Then go=1
 EndIf
 ;deal breakdown
 If negStage=5 And fed<>charFed(gamChar)
  If negTim>25 And negTim<325
   Speak(2,1,1)
   redLineA$="Alright, this meeting isn't going anywhere."
   redLineB$="Let's just forget about it for the time being..."
  EndIf
  If negTim>375 Then go=1
 EndIf
 ;renewal breakdown
 If negStage=5 And fed=charFed(gamChar)
  If negTim>25 And negTim<325
   Speak(2,1,2)
   redLineA$="Well, we're obviously not on the same page anymore"
   redLineB$="so we wish you luck finding employment elsewhere..."
  EndIf
  If negTim>375 Then go=1
 EndIf
 ;---------- DISPLAY SUBTITLES ----------
 DisplaySubtitles()
 ;cursor
 If foc<>oldfoc And gotim>0 Then oldfoc=foc : PlaySound sMenuSelect 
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
FreeEntity light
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
;update status
If negStage=4
 If charFed(gamChar)<>fed
  MoveBand(gamChar,fed)
  If charContract(gamChar)>1 Then ChangeRelationship(gamChar,fedBooker(charFed(gamChar)),-1)
  gamAgreement(30+charFed(gamChar))=1
 EndIf
 charWorth(gamChar)=negWorth
 For count=1 To 3
  charRoyalties(gamChar,count)=negRoyalties(count)
 Next
 charContract(gamChar)=negContract
Else
 If fed=charFed(gamChar)
  gamAgreement(30+charFed(gamChar))=1
  MoveBand(gamChar,5)
  GenerateContract(gamChar)
  charPopularity(gamChar)=charPopularity(gamChar)-1
  charAttitude(gamChar)=charAttitude(gamChar)-1
  charHappiness(gamChar)=charHappiness(gamChar)-1
 EndIf
EndIf
;proceed
screen=20
End Function

;----------------------------------------------------------------
;////////////////// RISK COLLABORATION OFFERS ///////////////////
;----------------------------------------------------------------
Function RiskCollaborations()
 ;work offers
 negTopic=2 : negChar=0 : fed=charFed(gamChar)
 chance=(110-AveragePopularity(gamChar))+(110-AverageReputation(gamChar))
 If charFed(gamChar)=5 Then chance=chance*2
 randy=Rnd(0,chance)
 If randy=<1 And BandSize(gamChar)<5 And fedSize(fed)<optRosterLim
  its=0
  Repeat
   satisfied=1 : its=its+1
   negChar=Rnd(1,no_chars)
   randy=Rnd(0,2)
   If randy=0 And charPopularity(negChar)>AveragePopularity(gamChar) Then satisfied=0
   If randy=1 And charReputation(negChar)>AverageReputation(gamChar) Then satisfied=0
   If charRelationship(negChar,gamChar)<0 Then satisfied=0
   If charFed(gamChar)<>charFed(negChar) And charContract(negChar)>1 Then satisfied=0
   If charFed(gamChar)=5 And charFed(negChar)=<4 Then satisfied=0
   If charBand(negChar)=gamChar Or charFed(negChar)=6 Then satisfied=0 
   If its>1000 Then negChar=0 : satisfied=1
  Until satisfied=1
 EndIf
 If negTopic>0 And negChar>0 Then screen=57 : RecruitMember()
 ;other offers
 If negChar=0
  negTopic=0 
  Repeat
   negChar=Rnd(1,no_chars)
  Until charFed(negChar)=<5 And charBand(negChar)<>gamChar
  randy=Rnd(0,30)
  If randy=0 And CountSongs(gamAlbum)>0 Then negTopic=16 ;offer to buy song
  If randy=1 And gamBank>0 And albumState(gamAlbum)<2 And CountSongs(gamAlbum)<10 Then negTopic=17 ;offer to sell song
  If randy=2 And gamSchedule(gamDate)=>1 And gamSchedule(gamDate)=<3
   If charRelationship(gamChar,negChar)=0 And charExperience(negChar,0)=0 Then negTopic=30 ;socialize
  EndIf
  ;magazine offer
  chance=(110-AveragePopularity(gamChar))+(110-AverageReputation(gamChar))
  If charFed(gamChar)=5 Then chance=chance*2
  randy=Rnd(0,chance)
  If randy=<1 And gamSchedule(gamDate)=1 Then negChar=146 : negTopic=32
  If negTopic>0 And screen<>25 And screen<>50 Then screen=53 : Meeting() 
 EndIf
End Function

;------------------------------------------------------------------------------
;/////////////////////////// 57. RECRUIT MEMBER ///////////////////////////////
;------------------------------------------------------------------------------
Function RecruitMember()
;get setting
Loader("Please Wait","Meeting "+charName$(negChar))
ChannelVolume chTheme,0.5
If negTopic=2 Then fed=charFed(gamChar) Else fed=charFed(negChar)
negSetting=1 : camFoc=2
PrepareMeeting()
;get working value
negChunk=GetValue(negChar)-35
If negChunk<10 Then negChunk=10
If charFed(negChar)=5 Then negChunk=negChunk/2 ;unemployed
negChunk=Int(PercentOf#(negChunk,Rnd(90,110)))
;translate worth
magnifier#=Float#(negChunk)/5
If magnifier#<1.0 Then magnifier#=1.0
negWorth=Int(Float#(negChunk*negChunk)*magnifier#)
negWorth=PercentOf#(negWorth,Rnd(75,125))
;If charWorth(negChar)>0 And negWorth>charWorth(negChar)*2 Then negWorth=charWorth(negChar)*2
negWorth=RoundOff(negWorth,100)
If negWorth<100 Then negWorth=100
negRoyaltyWorth=negChunk*2
;initial contract
negChances=Rnd(1,charAttitude(negChar)/9)
negPayOff=0
For count=1 To 3
 negRoyalties(count)=0
 If charBand(negChar)=gamChar Then negRoyalties(count)=charRoyalties(negChar,count)
Next
negContract=20
;collaboration demands
If negTopic=2
 negContract=Rnd(4,16)
 negPayOff=negWorth*negContract
 negPayOff=PercentOf#(negPayOff,Rnd(75,125))
 For count=1 To 3
  negRoyalties(count)=0
 Next 
 royalties=Rnd(negRoyaltyWorth/5,negRoyaltyWorth)
 royalties=PercentOf#(royalties,Rnd(75,125))
 If royalties>0
  For count=1 To royalties 
   its=0
   Repeat
    royalty=Rnd(1,3) : its=its+1
   Until (negRoyalties(royalty)<75 And charRoyalties(gamChar,royalty)>0 And RoyaltiesAvailable(gamChar,royalty)-negRoyalties(royalty)>0) Or its>100
   negRoyalties(royalty)=negRoyalties(royalty)+1
  Next
  cut#=GetPercent#(royalties,negRoyaltyWorth)/2
  negPayOff=negPayOff-PercentOf#(negPayOff,cut#)
  If negPayOff<0 Then negPayOff=0
 EndIf
 For count=1 To 3
  negInitialRoyalties(count)=negRoyalties(count)
 Next
 negPayOff=RoundOff(negPayOff,100)
 If negPayOff>10000 Then negPayOff=RoundOff(negPayOff,1000)
EndIf 
;clock initial values
negInitialPayOff=negPayOff
For count=1 To 3
 negInitialRoyalties(count)=negRoyalties(count)
Next
negInitialContract=negContract
;reset progress
negTim=0 : negStage=0
;frame rating
timer=CreateTimer(30)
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
    If gotim>25 Then negTim=negTim+1 
    ;speed-ups
    If gotim>0 And negStage<>1 And negStage<>3 And keytim=0
	 If KeyDown(1) Or MouseDown(1) Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	EndIf
	
	;CONFIGURATION
	If gotim>20 And keytim=0 And (negStage=1 Or negStage=3)
	 ;adjust contract
	 If negStage=1 And foc=>1 And foc=<5
	  ;browse left
	  If MouseDown(2)
	   range=100
	   If negPayOff=>2000 Then range=1000
	   If negPayOff=>110000 Then range=10000
	   If foc=1 Then negPayOff=negPayOff-range : PlaySound sMenuBrowse : keytim=3
       For count=1 To 3
	    If foc=1+count Then negRoyalties(count)=negRoyalties(count)-1 : PlaySound sMenuBrowse : keytim=3
	   Next 
	   If foc=5 Then negContract=negContract-1 : PlaySound sMenuBrowse : keytim=3
	  EndIf
	  ;browse right
	  If MouseDown(1)
	   range=100
	   If negPayOff=>1000 Then range=1000
	   If negPayOff=>100000 Then range=10000
	   If foc=1 Then negPayOff=negPayOff+range : PlaySound sMenuBrowse : keytim=3
	   For count=1 To 3
	    If foc=1+count Then negRoyalties(count)=negRoyalties(count)+1 : PlaySound sMenuBrowse : keytim=3
	   Next 
	   If foc=5 Then negContract=negContract+1 : PlaySound sMenuBrowse : keytim=3
	  EndIf
	  ;reset
	  If KeyDown(14)
	   PlaySound sMenuBrowse : keytim=10
	   If foc=1 Then negPayOff=0
	   For count=1 To 3
	    If foc=1+count Then negRoyalties(count)=0
	   Next
	   If foc=5 Then negContract=0
	  EndIf
	 EndIf
	 ;submit proposal
	 If foc=6 And MouseDown(1)
	  PlaySound sMenuGo : keytim=15
	  If negStage=1 
	   negStage=2 : negTim=0
	   If negTopic=1 Or DealChanged() Then negVerdict=GetRecruitVerdict() Else negVerdict=0
	  EndIf
	  If negStage=3 Or (negTopic=2 And DealChanged()=0) Then negStage=4 : negTim=0
	 EndIf
	 ;cancel
	 If (foc=0 And MouseDown(1)) Or KeyDown(1)
	  PlaySound sMenuBack : keytim=15
	  negStage=5 : negTim=0
	 EndIf
	EndIf
	;check limits
	If negPayOff<0 Then negPayOff=0  
	If negPayOff>1000000 Then negPayOff=1000000 
    For count=1 To 3
	 If negRoyalties(count)<0 Then negRoyalties(count)=0
	 If negRoyalties(count)>100 Then negRoyalties(count)=100 
	Next 
	If negContract<1 Then negContract=1
	If negContract>48 Then negContract=48
	
	;PLAYER CYCLE
	For cyc=1 To no_plays
	 If pChar(cyc)>0
	  ;facial expressions
	  RandomizeAnimation(cyc)
	  FacialExpressions(cyc)
	  ;shadows
	  For limb=1 To 50
       If pShadow(cyc,limb)>0
        RotateEntity pShadow(cyc,limb),90,EntityYaw(pLimb(cyc,limb),1),0
        PositionEntity pShadow(cyc,limb),EntityX(pLimb(cyc,limb),1),pY#(cyc)+0.4,EntityZ(pLimb(cyc,limb),1)
       EndIf
      Next
     EndIf   
	Next
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next  
 ;animation override
 For cyc=1 To no_plays
  viable=1
  If negSetting=1
   If cyc=1 And pFoc(cyc)=2 Then viable=0
   If cyc=2 And pFoc(cyc)=1 Then viable=0
  EndIf
  If charFed(pChar(cyc))=6 And pChar(cyc)<>fedBooker(charFed(pChar(cyc))) Then viable=0
  If viable=1 And pFoc(cyc)>0 And pChar(cyc)>0 And pChar(pFoc(cyc))>0
   PointHead(cyc,FindChild(p(pFoc(cyc)),"Head"))
  EndIf
 Next
 
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),rX#(400),rY#(60)
 ;stat reminder
 ;If pChar(camFoc)=gamChar
  ;DrawBandProfile(gamChar)
 ;Else
  DrawProfile(negChar)
 ;EndIf
 ;reset speech
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;reset subtitles
 lineA$="" : lineB$=""
 redLineA$="" : redLineB$=""
 greenLineA$="" : greenLineB$=""
 ;------------- INTRODUCTIONS -----------------
 ;renew existing member
 If negStage=0 And negTopic=1 And charBand(negChar)=gamChar
  If negTim>25 And negTim<325
   Speak(negStar,negVisitor,2)
   lineA$="Listen, "+charName$(negChar)+", your contract with me has"
   lineB$="expired so we need to talk about your future..."
  EndIf
  If negTim>350 And negTim<650 And negWorth<charWorth(negChar)
   Speak(negStar,negVisitor,1)
   lineA$="To be honest, things aren't working out too well"
   lineB$="and I'd like to reflect that with these changes:"
  EndIf
  If negTim>350 And negTim<650 And negWorth=>charWorth(negChar)
   Speak(negStar,negVisitor,3)
   lineA$="I must admit that I'm pleased with your progress,"
   lineB$="so I'd be happy to keep you on with this deal:"
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=20
 EndIf
 ;recruit new member
 If negStage=0 And negTopic=1 And charBand(negChar)<>gamChar
  If negTim>25 And negTim<325 And charExperience(negChar,0)=0 And charRelationship(gamChar,negChar)=<0
   Speak(negStar,negVisitor,3)
   lineA$="Nice to meet you, "+charName$(negChar)+". I'd like to talk"
   lineB$="about bringing you onboard for my latest project?"
  EndIf
  If negTim>25 And negTim<325 And charExperience(negChar,0)=0 And charRelationship(gamChar,negChar)>0
   Speak(negStar,negVisitor,3)
   lineA$="Hi, "+charName$(negChar)+". Since we're friends, how would"
   lineB$="you feel about joining me on my latest project?"
  EndIf
  If negTim>25 And negTim<325 And charExperience(negChar,0)>0
   Speak(negStar,negVisitor,3)
   lineA$="Nice to see you again, "+charName$(negChar)+". I'd like to talk"
   lineB$="about bringing you back onboard for my latest project?"
  EndIf
  If negTim>350 And negTim<650
   Speak(negStar,negVisitor,3)
   lineA$="I feel you'd make a great addition to the band,"
   lineB$="and I'm prepared to make it happen with this deal:"
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=20
 EndIf
 ;collaboration offer
 If negStage=0 And negTopic=2
  If negTim>25 And negTim<325 And charExperience(negChar,0)=0 And charRelationship(gamChar,negChar)=<0
   Speak(negVisitor,negStar,3)
   lineA$="Hey, "+charName$(gamChar)+", I'm a big fan of your work!"
   lineB$="How would you feel about collaborating with me?"
  EndIf
  If negTim>25 And negTim<325 And charExperience(negChar,0)=0 And charRelationship(gamChar,negChar)>0
   Speak(negVisitor,negStar,3)
   lineA$="Hey,  "+charName$(gamChar)+", it's good to see you again!"
   lineB$="Since we're friends, why don't we collaborate?"
  EndIf
  If negTim>25 And negTim<325 And charExperience(negChar,0)>0
   Speak(negVisitor,negStar,3)
   lineA$="Hey, "+charName$(gamChar)+", do you remember me? I think"
   lineB$="it's about time we worked together again!"
  EndIf
  If negTim>350 And negTim<650
   Speak(negVisitor,negStar,3)
   lineA$="I'm sure we could achieve some great things."
   lineB$="All I'd ask for in return is these details:"
  EndIf
  If negTim>650 Then camFoc=negStar
  If negTim>675 Then negStage=1 : negTim=0 : keytim=20
 EndIf
 ;don't listen to offer
 If negStage=1 And negTopic<>2 And gamNegotiated(negChar)>0
  If charFed(negChar)=<5 Or negChar=fedBooker(charFed(negChar)) Then negVerdict=1 : negStage=2 : negTim=0 : keytim=20
 EndIf
 ;deceased intervention
 If negStage=1 And charFed(negChar)=6 And negChar<>fedBooker(charFed(negChar)) And negChar<>138 And negChar<>146
  negVerdict=-1 : negStage=2 : negTim=0 : keytim=20
 EndIf
 ;--------------- CONTRACT SETUP --------------------
 If negStage=1 Or negStage=3
  ;facial expression
  mood=2
  If foc=0 Then mood=1
  If foc=6 Then mood=3
  Speak(negStar,negVisitor,mood)
  ;options
  y=455
  ;Color 5,5,5 : Rect rX#(0),rY#(y),rX#(800),rY#(600-y),1
  ;Color 0,0,0 : Rect rX#(0),rY#(y),rX#(800),rY#(600-y),0
  ;Color 0,0,0 : Rect rX#(0)+1,rY#(y)+1,rX#(800)-1,rY#(600-y)-1,0
  Color 0,0,0 : Rect rX#(0),rY#(y),rX#(800),rY#(600-y),1
  DrawOption(0,rX#(120),rY#(y+74),"<<< WITHDRAW <<<","")
  DrawOption(1,rX#(400),rY#(y+20),"Advance","$"+GetFigure$(negPayOff))
  DrawOption(2,rX#(400)+1,rY#(y+48),"Music Sales",negRoyalties(1)+"%")
  DrawImage gRoyalties(1),rX#(400),rY#(y+48)
  DrawOption(3,rX#(400)+1,rY#(y+74),"Ticket Sales",negRoyalties(2)+"%")
  DrawImage gRoyalties(2),rX#(400),rY#(y+74)
  DrawOption(4,rX#(400)+1,rY#(y+100),"Endorsements",negRoyalties(3)+"%")
  DrawImage gRoyalties(3),rX#(400),rY#(y+100)
  DrawOption(5,rX#(400),rY#(y+128),"Contract",negContract+" weeks") 
  namer$=">>> PROPOSE >>>"
  If negTopic=2 And DealChanged()=0 Then namer$=">>> ACCEPT >>>"
  If negStage=3 Then namer$=">>> CONFIRM >>>"
  DrawOption(6,rX#(680),rY#(y+74),namer$,"")
 EndIf
 ;------------------ VERDICTS -----------------------------
 If negStage=2 And negTim>10 Then camFoc=negVisitor
 ;acceptances
 If negStage=2 And negVerdict=0
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,3)
   greenLineA$="OK, I'm happy to sign up for that contract!"
   greenLineB$="Put it down in writing and it's a done deal..."
  EndIf
  If negTim>350 Then negStage=3 : negTim=0 : keytim=15
 EndIf
 ;urgent objections
 If negStage=2 And negVerdict=-1
  If negTim>25 And negTim<325
   Speak(7,negStar,1) : g=GetGender(negChar)
   redLineA$="Sorry to ruin your plans, but "+charName$(negChar)+" is DEAD!"
   redLineB$="I can't believe we dug "+Lower$(His$(g))+" body up for this charade..."
  EndIf
  If negTim>325 Then camFoc=negVisitor
  If negTim>425 Then negStage=5 : go=1
 EndIf 
 If negStage=2 And negVerdict=1
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="We've already talked about this enough for one day!"
   redLineB$="Come back when you've given it some more thought..."
  EndIf
  If negTim>375 Then negStage=5 : go=1
 EndIf
 If negStage=2 And negVerdict=2
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,3) 
   redLineA$="I'm flattered by your interest, but I'm too busy"
   redLineB$="running "+fedName$(charFed(negChar))+" to work as an artist!"
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=3
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="I'm not leaving "+fedName$(charFed(negChar))+" to slum it on"
   redLineB$="the independent circuit! That's behind me now..."
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=4
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,3) 
   redLineA$="Sorry, but I'm still contracted to "+fedName$(charFed(negChar))+"!"
   redLineB$="I won't be able to leave for another "+charContract(negChar)+" weeks..."
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=5
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,3) 
   redLineA$="Sorry, but I can't leave "+fedName$(charFed(negChar))+" right now."
   redLineB$="I'm one of the few people keeping the company afloat!"
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=6
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="There's no room for me at "+fedName$(charFed(gamChar))+"!"
   redLineB$="Don't go making promises you can't keep..."
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=15
 EndIf 
 If negStage=2 And negVerdict=7
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="There's no room for anybody else in your group!"
   redLineB$="You should be more careful about who you sign..."
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=8
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,3) 
   redLineA$="Sorry, I don't consider myself to be an artist!"
   redLineB$="I've got more important things to worry about..."
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=15
 EndIf
 ;payment objections
 If negStage=2 And negVerdict=10
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="You don't even HAVE $"+GetFigure$(negPayOff)+" to give me!"
   redLineB$="I'd rather not chase you up for money..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=11
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="There aren't enough endorsement royalties left for"
   redLineB$="you to give me "+negRoyalties(3)+"%! What about the rest of the band?"
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=12
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="There aren't enough ticket royalties left for you"
   redLineB$="to give me "+negRoyalties(2)+"%! What about the rest of the band?"
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=13
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="There aren't enough music royalties left for you"
   redLineB$="to give me "+negRoyalties(1)+"%! What about the rest of the band?"
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=14
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="I know those endorsement royalties are worthless!"
   redLineB$="I can't get excited about "+negRoyalties(3)+"% of nothing..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=15
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="I know those ticket royalties are worthless!"
   redLineB$="I can't get excited about "+negRoyalties(2)+"% of nothing..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=16
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="I know those music royalties are worthless!"
   redLineB$="I can't get excited about "+negRoyalties(1)+"% of nothing..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=17
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="Oh, you expect me to work for you for NOTHING?!"
   redLineB$="And I suppose you'd take us on tour in a slave ship?"
  EndIf
  If negTim>350 Then PushLuck(99) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=18
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="I'm insulted you would even dare make such an offer!"
   redLineB$="You're obviously not taking this very seriously..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 If negStage=2 And negVerdict=19
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="No, that deal isn't going to work for me."
   redLineB$="If there's no advance, I'll need more royalties!"
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 If negStage=2 And negVerdict=20
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="No, that deal isn't going to work for me."
   redLineB$="Without royalties, I'll need a bigger advance!"
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 If negStage=2 And negVerdict=21
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="No, a "+negContract+"-week contract deserves more than that."
   redLineB$="You're asking me to make quite a commitment!"
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 If negStage=2 And negVerdict=22
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="What's the point in signing up for "+negContract+" weeks?"
   redLineB$="We won't have time to get anything done!"
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 If negStage=2 And negVerdict=23
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="No, I'm not signing up for that deal."
   redLineB$="I think I deserve some more royalties..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 If negStage=2 And negVerdict=24
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="No, I'm not signing up for that deal."
   redLineB$="I think I deserve a better advance..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 If negStage=2 And negVerdict=25
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="No, I'm not signing up for that deal."
   redLineB$="We both know I'm worth more than that..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 If negStage=2 And negVerdict=26
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="No, I'm not falling for that trick! Everybody knows"
   redLineB$="'endorsements' are less important than ticket sales..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=27
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="No, I'm not falling for that trick! Everybody knows"
   redLineB$="that music royalties are worth more than the others..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 ;personal objections
 If negStage=2 And negVerdict=31
  If negTim>25 And negTim<325 And negEnemy<>gamChar And charBand(negChar)<>gamChar
   Speak(negVisitor,negStar,1) 
   redLineA$="Sorry, but I couldn't stand to be in the"
   redLineB$="same room as an asshole like "+charName$(negEnemy)+"!"
  EndIf
  If negTim>25 And negTim<325 And negEnemy<>gamChar And charBand(negChar)=gamChar
   Speak(negVisitor,negStar,1) 
   redLineA$="Sorry, but I'm not working with that asshole"
   redLineB$=charName$(negEnemy)+" for any longer than I have to!"
  EndIf
  If negTim>25 And negTim<325 And negEnemy=gamChar
   Speak(negVisitor,negStar,1) 
   redLineA$="Haha, I wouldn't work for an asshole like you"
   redLineB$="if my life depended on it! Get outta here..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=32
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="Sorry, but I'm too cool to work with you!"
   If charBand(negChar)<>gamChar Then redLineB$="People would lose a lot of respect for me..."
   If charBand(negChar)=gamChar Then redLineB$="People are losing their respect for me..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 If negStage=2 And negVerdict=33
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="Sorry, but I'm too big a star to work with you!"
   If charBand(negChar)<>gamChar Then redLineB$="It would be like committing career suicide..."
   If charBand(negChar)=gamChar Then redLineB$="I feel like I'm committing career suicide..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 If negStage=2 And negVerdict=34
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,3) 
   redLineA$="Thanks for the offer, but I'm happy as I am!"
   redLineB$="I don't see how you could improve my career..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 If negStage=2 And negVerdict=35
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1) 
   redLineA$="Sorry, but I haven't enjoyed working for you!"
   redLineB$="It would take a lot to convince me to stay..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 If negStage=2 And negVerdict=36
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,3) 
   redLineA$="Thanks for the offer, but I'm already part of"
   redLineB$="a band and have no desire to leave just yet..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 ;----------------- ENDINGS -----------------------
 If negStage=>4 And negTim>10 Then camFoc=negVisitor
 ;successful deal
 If negStage=4
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,3)
   If charged=0 Then gamBank=gamBank-negPayOff : PlaySound sCash : charged=1
   lineA$="I'm glad we could come to an arrangement!"
   lineB$="I look forward to the next "+negContract+" weeks..."
  EndIf
  If negTim>375 Then go=1
 EndIf
 ;deal breakdown
 If negStage=5 And charBand(negChar)<>gamChar
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,1)
   redLineA$="Alright, this meeting isn't going anywhere."
   redLineB$="Let's just forget about it for the time being..."
  EndIf
  If negTim>375 Then go=1
 EndIf
 ;renewal breakdown
 If negStage=5 And charBand(negChar)=gamChar
  If negTim>25 And negTim<325
   Speak(negVisitor,negStar,2)
   redLineA$="Well, we're obviously not on the same page anymore."
   redLineB$="Let's just go our separate ways for the time being..."
  EndIf
  If negTim>375 Then go=1
 EndIf
 ;---------- DISPLAY SUBTITLES ----------
 DisplaySubtitles()
 ;cursor
 If foc<>oldfoc And gotim>0 Then oldfoc=foc : PlaySound sMenuSelect 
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
FreeEntity light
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
;update status
If negStage=4
 If charBand(negChar)<>gamChar Then JoinBand(negChar,gamChar)
 charWorth(negChar)=negWorth
 For count=1 To 3
  charRoyalties(negChar,count)=negRoyalties(count)
 Next
 charContract(negChar)=negContract
 ChangeRelationship(gamChar,negChar,1)
 charAttitude(negChar)=charAttitude(negChar)+1
 charHappiness(negChar)=charHappiness(negChar)+1 
Else
 If charBand(negChar)=gamChar
  charAgreement(negChar,4)=1
  LeaveBand(negChar)
  ;GenerateContract(negChar)
  charAttitude(negChar)=charAttitude(negChar)-1
  charHappiness(negChar)=charHappiness(negChar)-1
 EndIf
EndIf
;proceed
gamNegotiated(negChar)=1
screen=20
End Function

;----------------------------------------------------------------
;/////////////////// RISK BOOKING SUGGESTIONS ///////////////////
;----------------------------------------------------------------
Function RiskBookings()
 fed=charFed(gamChar) : negChar=fedBooker(fed)
 ;find free date
 freeDate=0
 For date=gamDate+1 To gamDate+4
  If date=<48
   If gamSchedule(date)=0 Then freeDate=date
  EndIf
 Next
 ;find suggestions
 If freeDate>0 And CountSongs(gamAlbum)>0
  randy=Rnd(0,50)
  If randy=<1
   negTopic=2 : screen=56 : BookVenue() ;manual booking
  Else
   chance=((110-AveragePopularity(gamChar))+(110-AverageReputation(gamChar)))*2
   If charFed(gamChar)=5 Then chance=chance*2
   randy=Rnd(0,chance)
   If randy=0 Then negTopic=33 : screen=53 : Meeting() ;generic request
   If randy=1 Then negTopic=34 : screen=53 : Meeting() ;radio request
   If randy=2 Then negTopic=35 : screen=53 : Meeting() ;store request
   If randy=3 Then negTopic=36 : screen=53 : Meeting() ;TV request
   If randy=4 Then negTopic=37 : screen=53 : Meeting() ;wrestling request
   If gamDate>8 And gamDate<41
    If randy=5 Then negTopic=38 : screen=53 : Meeting() ;festival request
    If randy=6 Then negTopic=39 : screen=53 : Meeting() ;beach request
   EndIf
  EndIf
 EndIf
End Function

;------------------------------------------------------------------------------
;//////////////////////////// 56. BOOK VENUE //////////////////////////////////
;------------------------------------------------------------------------------
Function BookVenue()
;get setting
Loader("Please Wait","Meeting "+charName$(negChar))
ChannelVolume chTheme,0.5
fed=charFed(gamChar)
negSetting=1 : camFoc=negTopic
PrepareMeeting()
;initial arrangement
negInitialDate=-1
negInitialVenue=-1
negInitialSet=-1
negChances=Rnd(1,charAttitude(negChar)/9)
If negTopic=2
 its=0
 Repeat 
  negDate=gamDate+Rnd(1,4)
  negVenue=Rnd(2,no_stages)
  negSet=Rnd(1,5)
  its=its+1
 Until GetVenueVerdict()=0 Or its>1000
Else
 negDate=NextDate()
 negVenue=Rnd(1,no_stages)
 negSet=1
EndIf
negInitialDate=negDate
negInitialVenue=negVenue
negInitialSet=negSet
;reset progress
negTim=0 : negStage=0
;frame rating
timer=CreateTimer(30)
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
    If gotim>25 Then negTim=negTim+1 
    ;speed-ups
    If gotim>0 And negStage<>1 And negStage<>3 And keytim=0
	 If KeyDown(1) Or MouseDown(1) Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	EndIf
	
	;CONFIGURATION
	If gotim>20 And keytim=0 And (negStage=1 Or negStage=3)
	 ;adjust contract
	 If negStage=1 And foc=>1 And foc=<3
	  ;browse left
	  If MouseDown(2)
	   If foc=1 Then negDate=negDate-1 : PlaySound sMenuBrowse : keytim=5
	   If foc=2 Then negVenue=negVenue-1 : PlaySound sMenuBrowse : keytim=5
	   If foc=3 Then negSet=negSet-1 : PlaySound sMenuBrowse : keytim=8
	  EndIf
	  ;browse right
	  If MouseDown(1)
	   If foc=1 Then negDate=negDate+1 : PlaySound sMenuBrowse : keytim=5
	   If foc=2 Then negVenue=negVenue+1 : PlaySound sMenuBrowse : keytim=5
	   If foc=3 Then negSet=negSet+1 : PlaySound sMenuBrowse : keytim=8
	  EndIf
	  ;reset
	  If KeyDown(14)
	   PlaySound sMenuBrowse : keytim=10
	   If foc=1 Then negDate=negInitialDate
	   If foc=2 Then negVenue=negInitialVenue
	   If foc=3 Then negSet=negInitialSet
	  EndIf
	 EndIf
	 ;submit proposal
	 If foc=4 And MouseDown(1)
	  PlaySound sMenuGo : keytim=15
	  If negStage=1 
	   negStage=2 : negTim=0
	   If negTopic=1 Or BookingChanged() Then negVerdict=GetVenueVerdict() Else negVerdict=0
	  EndIf
	  If negStage=3 Or (negTopic=2 And BookingChanged()=0) Then negStage=4 : negTim=0
	 EndIf
	 ;cancel
	 If (foc=0 And MouseDown(1)) Or KeyDown(1)
	  PlaySound sMenuBack : keytim=15
	  negStage=5 : negTim=0
	 EndIf
	EndIf
	;check limits
	If negDate<gamDate Then negDate=gamDate
	If negDate>48 Then negDate=48
	If negVenue<1 Then negVenue=no_stages
	If negVenue>no_stages Then negVenue=1
	If negSet<1 Then negSet=1
	If negSet>5 Then negSet=5   
	
	;PLAYER CYCLE
	For cyc=1 To no_plays
	 If pChar(cyc)>0
	  ;facial expressions
	  FacialExpressions(cyc)
	  ;shadows
	  For limb=1 To 50
       If pShadow(cyc,limb)>0
        RotateEntity pShadow(cyc,limb),90,EntityYaw(pLimb(cyc,limb),1),0
        PositionEntity pShadow(cyc,limb),EntityX(pLimb(cyc,limb),1),pY#(cyc)+0.4,EntityZ(pLimb(cyc,limb),1)
       EndIf
      Next
     EndIf   
	Next
	
	;CAMERA
	Camera()
	
 UpdateWorld
 Next  
 ;animation override
 For cyc=1 To no_plays
  viable=1
  If negSetting=1
   If cyc=1 And pFoc(cyc)=2 Then viable=0
   If cyc=2 And pFoc(cyc)=1 Then viable=0
  EndIf
  If viable=1 And pFoc(cyc)>0 And pChar(cyc)>0 And pChar(pFoc(cyc))>0
   PointHead(cyc,FindChild(p(pFoc(cyc)),"Head"))
  EndIf
 Next
 
 RenderWorld 1

 ;DISPLAY
 DrawImage gLogo(2),rX#(400),rY#(60)
 ;reset speech
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;reset subtitles
 lineA$="" : lineB$=""
 redLineA$="" : redLineB$=""
 greenLineA$="" : greenLineB$=""
 ;get context
 c=GetContext(gamChar)
 ;------------- INTRODUCTIONS -----------------
 ;instigated
 If negStage=0 And negTopic=1 And negDate>0
  If negTim>25 And negTim<325
   Speak(1,2,3)
   lineA$="Hi, "+charName$(negChar)+", I'd like to talk to you"
   lineB$="about scheduling the next performance?"
  EndIf
  If negTim>350 And negTim<650
   Speak(1,2,2)
   lineA$="There's a window on the "+DescribeDate$(negDate,0)
   lineB$="and I suggest we fill it with this booking:"
  EndIf
  If negTim>675 Then negStage=1 : negTim=0 : keytim=20
 EndIf 
 ;instigated (failure)
 If negStage=0 And negTopic=1 And negDate=0
  If negTim>25 And negTim<325
   Speak(1,2,3)
   lineA$="Hi, "+charName$(negChar)+", I'd like to talk to you"
   lineB$="about scheduling the next performance?"
  EndIf
  If negTim>325 Then camFoc=2
  If negTim>350 And negTim<650
   Speak(2,1,1)
   lineA$="Sorry, but you're already booked up for "+gamYear+"!"
   lineB$="Let's just concentrate on the current schedule..."
  EndIf
  If negTim>700 Then go=1
 EndIf
 ;suggested
 If negStage=0 And negTopic=2
  If negTim>25 And negTim<325
   Speak(2,1,2)
   lineA$="Listen, "+charName$(gamChar)+", I've been making some"
   lineB$="calls to schedule your next performance..."
  EndIf
  If negTim>350 And negTim<650
   Speak(2,1,3)
   lineA$="There's a window on the "+DescribeDate$(negDate,0)
   lineB$="and I suggest we fill it with this booking:"
  EndIf
  If negTim>650 Then camFoc=1
  If negTim>675 Then negStage=1 : negTim=0 : keytim=20
 EndIf
 ;--------------- CONTRACT SETUP --------------------
 If negStage=1 Or negStage=3
  ;facial expression
  mood=2
  If foc=0 Then mood=1
  If foc=4 Then mood=3
  Speak(1,2,mood)
  ;options
  DrawOption(0,rX#(120),rY#(540),"<<< WITHDRAW <<<","")
  DrawOption(1,rX#(400),rY#(505),"Date",DescribeDate$(negDate,0))
  DrawOption(2,rX#(400),rY#(540),"Venue",textLocation$(negVenue))
  If negSet>1 Then namer$=negSet+" Songs" Else namer$=negSet+" Song"
  DrawOption(3,rX#(400),rY#(575),"Set",namer$)
  namer$=">>> PROPOSE >>>"
  If negTopic=2 And BookingChanged()=0 Then namer$=">>> ACCEPT >>>"
  If negStage=3 Then namer$=">>> CONFIRM >>>"
  DrawOption(4,rX#(680),rY#(540),namer$,"")
  ;venue preview
  If foc=2
   DrawImage gVenue(negVenue),rX#(400),rY#(540)-1
   Color 0,0,0 : Rect rX#(400)-24,rY#(540)-25,48,48,0
  EndIf
  ;stat reminder
  DrawBandProfile(gamChar)
 EndIf
 ;------------------ VERDICTS -----------------------------
 If negStage=2 And negTim>10 Then camFoc=2
 ;acceptances
 If negStage=2 And negVerdict=0
  If negTim>25 And negTim<325
   Speak(2,1,3)
   greenLineA$="OK, I'm happy to arrange that for you!"
   greenLineB$="Just confirm the details and it's done..."
  EndIf
  If negTim>350 Then negStage=3 : negTim=0 : keytim=15
 EndIf
 ;date objections
 If negStage=2 And negVerdict=1
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="It's a little late to arrange something today!"
   redLineB$="I suggest you try planning ahead in future..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=2
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="The "+DescribeDate$(negDate,0)+" is a long way off yet!"
   redLineB$="Let's just concentrate on the here and now..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=3
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="We've already got something pencilled in for"
   redLineB$="the "+DescribeDate$(negDate,0)+"! Try another date..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 ;venue objections
 If negStage=2 And negVerdict=10
  If negTim>25 And negTim<325
   Speak(2,1,3) 
   redLineA$="Sorry, but that venue isn't available on"
   redLineB$="the "+DescribeDate$(negDate,0)+". Try another time..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=11
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="We're already booked to perform at that venue!"
   redLineB$="You need to reach out to fans in other places..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=12
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="You want to perform outdoors in "+textMonth$(GetMonth(negDate))+"?!"
   redLineB$="I suggest you wait until the weather improves..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=13
  If negTim>25 And negTim<325
   Speak(2,1,3) 
   redLineA$="Sorry, but you're not popular enough to host a venue"
   redLineB$="like that yet. Make your name somewhere else first..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=14
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="You want to perform in my office?! I'll let"
   redLineB$="you know when I want a private performance..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=15
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="Why there? Trust me, you'll have plenty of other"
   redLineB$="opportunities to see the inside of a courtroom!"
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=16
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="No, you can't be on the radio whenever you want!"
   redLineB$="You have to wait until they ask you to appear..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=17
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="No, you can't just barge into a music store!"
   redLineB$="You're supposed to have something to promote..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=18
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="No, you can't go on TV whenever you want!"
   redLineB$="You have to wait until they ask you to appear..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 If negStage=2 And negVerdict=19
  If negTim>25 And negTim<325
   Speak(2,1,3) 
   redLineA$="Sorry, but we're not capable of arranging that!"
   redLineB$="There's a limit to where unsigned artists can play..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf 
 ;set objections
 If negStage=2 And negVerdict=20
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="Well, this is all irrelevant because you haven't even"
   redLineB$="got any material to perform! Get back to the studio..."
  EndIf
  If negTim>375 Then go=1
 EndIf
 If negStage=2 And negVerdict=21
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="You haven't even got "+negSet+" songs to perform!"
   redLineB$="Perhaps you should spend more time in the studio..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=22
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="Sorry, but you can't perform a large set at a"
   redLineB$="venue like that! It wouldn't be appropriate..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 If negStage=2 And negVerdict=23
  If negTim>25 And negTim<325
   Speak(2,1,1) 
   redLineA$="Sorry, but you're not popular enough to pull"
   redLineB$="off a set of that size! Don't push your luck..."
  EndIf
  If negTim>350 Then PushLuck(1) : negTim=10 : keytim=15
 EndIf
 ;----------------- ENDINGS -----------------------
 If negStage=>4 And negTim>10 Then camFoc=2
 ;agreement
 If negStage=4
  If negTim>25 And negTim<325
   Speak(2,1,3)
   If charged=0 Then PlaySound sPaper : charged=1
   lineA$="Good, I'm glad we could come to an arrangement!"
   lineB$="Make sure you're ready by the "+DescribeDate$(negDate,0)+"..."
  EndIf
  If negTim>375 Then go=1
 EndIf
 ;breakdown
 If negStage=5
  If negTim>25 And negTim<325
   Speak(2,1,1)
   redLineA$="Well, we're obviously going round in circles here."
   If negTopic=1 Then redLineB$="Come back when you've given it some more thought..."
   If negTopic=2 Then redLineB$="Let's just forget about it for the time being..."
  EndIf
  If negTim>375 Then go=1
 EndIf
 ;---------- DISPLAY SUBTITLES ----------
 DisplaySubtitles()
 ;cursor
 If foc<>oldfoc And gotim>0 Then oldfoc=foc : PlaySound sMenuSelect 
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
FreeEntity light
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
;confirm booking
If negStage=4
 gamSchedule(negDate)=1
 gamVenue(negDate)=negVenue
 gamSet(negDate)=negSet
EndIf
;proceed
screen=20
End Function

;////////////////////////////////////////////////////////////////////////////
;-------------------------- RELATED FUNCTIONS -------------------------------
;////////////////////////////////////////////////////////////////////////////

;CALCULATE INDIVIDUAL VALUE
Function GetValue(char)
 value=(charPopularity(char)*2)+(charReputation(char)*2)+charAttitude(char)
 value=value+charProduce(char)+charWriting(char)+charPerform(char)+charTalent(char)
 value=value/8
 If value>99 Then value=99 
 Return value
End Function

;CALCULATE BAND VALUE
Function GetBandValue(band)
 value=0 : divider=0
 For count=1 To 5
  char=charRoster(band,count)
  If char>0 Then value=value+GetValue(char) : divider=divider+1
 Next
 If divider>0 Then value=value/divider
 Return value
End Function

;GENERATE CPU CONTRACT
Function GenerateContract(char)
 If charFed(char)=5 And char<>fedBooker(5)
  ;independent status
  charContract(char)=0
  charRoyalties(char,1)=50
  charRoyalties(char,2)=50
  charRoyalties(char,3)=75
 Else
  ;generate contract
  charContract(char)=Rnd(8,48)
  For count=1 To 3
   charRoyalties(char,count)=0
  Next
  negRoyaltyWorth=GetValue(char)-25
  If charBand(char)=0 Or charBand(char)=char Then negRoyaltyWorth=negRoyaltyWorth*2
  If negRoyaltyWorth>0
   For count=1 To negRoyaltyWorth
    Repeat
     royalty=Rnd(0,3)
     ;If royalty>3 Then royalty=3
     If royalty=0 And charFed(char)=2 Then royalty=1
     If royalty=0 And charFed(char)=3 Then royalty=2
     If royalty=0 And (charFed(char)=1 Or charFed(char)=>4) Then royalty=3
    Until charRoyalties(char,royalty)<75
    charRoyalties(char,royalty)=charRoyalties(char,royalty)+1
   Next
  EndIf
 EndIf
End Function

;FILTER VALUE THROUGH CONTRACT LENGTH
Function ContractFilter(value,contract,label)
 factor#=100
 ;negative swing
 If contract<24 ;And label<>3
  factor#=GetPercent#(24-(Float#(24-contract)/3.0),24)
 EndIf
 ;positive swing
 If contract>24
  factor#=GetPercent#(24+(Float#(contract-24)/4.0),24)
 EndIf
 ;translate
 value=Int(PercentOf#(value,factor#))
 Return value
End Function

;GET LABEL CONTRACT VERDICT
Function GetDealVerdict()
 ;translate values
 verdict=0
 negWorthStretch=ContractFilter(negWorth,negContract,fed)
 negRoyaltyStretch=ContractFilter(negRoyaltyWorth,negContract,fed) 
 negRoyalties(0)=negRoyalties(1)+negRoyalties(2)+negRoyalties(3)
 negInitialRoyalties(0)=negInitialRoyalties(1)+negInitialRoyalties(2)+negInitialRoyalties(3) 
 negRoyaltyPayment=PercentOf#(negWorthStretch*negContract,GetPercent#(negRoyalties(0),negRoyaltyStretch)) 
 ;label preferences
 If negPayOff+negRoyaltyPayment>PercentOf#(negWorthStretch*negContract,75)
  If negRoyalties(1)<>negInitialRoyalties(1) Or negRoyalties(2)<>negInitialRoyalties(2) Or negRoyalties(3)<>negInitialRoyalties(3)
   If fed=1 And negRoyaltyPayment>negPayOff Then verdict=21 ;epic prefers advances 
   If fed=2 And (negRoyalties(1)=<negRoyalties(2) Or negRoyalties(1)=<negRoyalties(3)) Then verdict=22 ;super prefer music royalties
   If fed=3 And (negRoyalties(2)=<negRoyalties(1) Or negRoyalties(2)=<negRoyalties(3)) Then verdict=23 ;rockout prefer ticket royalties
   If fed=4 And (negRoyalties(3)=<negRoyalties(1) Or negRoyalties(3)=<negRoyalties(2)) Then verdict=24 ;urban prefer endorsement royalties
  EndIf
 EndIf
 ;payment objections
 If negPayOff+negRoyaltyPayment>negWorthStretch*negContract
  verdict=10 ;combined payment is too high 
  If negPayOff>negInitialPayOff And negRoyaltyPayment<PercentOf#(negPayOff,75) Then verdict=11 ;advance is too high
  If negRoyalties(0)>negInitialRoyalties(0) And negPayOff<PercentOf#(negRoyaltyPayment,75) Then verdict=12 ;royalties are too high
  If negPayOff>0 And negRoyalties(0)=0 Then verdict=11 ;advance is too high (even without royalties)
  If negRoyalties(0)>0 And negPayOff=0 Then verdict=12 ;royalties are too high (even without advance)
  If negPayOff+negRoyaltyPayment<negWorth*negContract Then verdict=13 ;too much for shorter contract
 EndIf
 ;urgent objections
 If negRoyalties(1)>50 Then verdict=3 ;can't have too many music sales
 If negRoyalties(2)>50 Then verdict=2 ;can't have too many ticket sales 
 If negPayOff>0 And negPayOff>negInitialPayOff And negPayOff>fedBank(fed)/4 Then verdict=1 ;label can't afford pay-off
 Return verdict
End Function

;GET RECRUITMENT VERDICT
Function GetRecruitVerdict()
 ;translate values
 verdict=0
 negWorthStretch=ContractFilter(negWorth,negContract,fed)
 negRoyaltyStretch=ContractFilter(negRoyaltyWorth,negContract,fed) 
 negRoyalties(0)=negRoyalties(1)+negRoyalties(2)+negRoyalties(3)
 negRoyaltyPayment=PercentOf#(negWorthStretch*negContract,GetPercent#(negRoyalties(0),negRoyaltyStretch))
 ;30-50: personal objections
 If negPayOff+negRoyaltyPayment<PercentOf#(negWorthStretch*negContract,200) And charRelationship(negChar,gamChar)=<0
  If charFed(negChar)<>5 Or charFed(gamChar)=5
   If charBand(negChar)=gamChar And charHappiness(negChar)<60 Then verdict=35 ;not keen to renew
   If charBand(negChar)<>gamChar And charHappiness(negChar)=>90 Then verdict=34 ;happy where they are
   If charReputation(negChar)>AverageReputation(gamChar)+5 Then verdict=32 ;too reputable for you
   If charPopularity(negChar)>AveragePopularity(gamChar)+5 Then verdict=33 ;too popular for you
   If charBand(negChar)>0 And charBand(negChar)<>gamChar And charHappiness(negChar)=>60 Then verdict=36 ;in a band already   
   negEnemy=0
   For count=1 To 5
    char=charRoster(gamChar,count)
    If charRelationship(negChar,char)<0 Then negEnemy=v : verdict=31 ;won't stay with enemy
   Next
  EndIf
 EndIf
 ;10-30: payment objections
 If negPayOff+negRoyaltyPayment<PercentOf#(negWorthStretch*negContract,125)
  If negRoyalties(2)<negRoyalties(3) Then verdict=26 ;ticket sales lose out to endorsements
 EndIf
 If negPayOff+negRoyaltyPayment<PercentOf#(negWorthStretch*negContract,150)
  If negRoyalties(1)<negRoyalties(2) Or negRoyalties(1)<negRoyalties(3) Then verdict=27 ;music sales lose out to others
 EndIf
 If negPayOff+negRoyaltyPayment<negWorthStretch*negContract
  If negRoyalties(0)>0 And negPayOff>0
   verdict=25 ;combined payment is too low
   If negPayOff<PercentOf#(negRoyaltyPayment,75) Then verdict=24 ;advance is too poor
   If negRoyaltyPayment<PercentOf#(negPayOff,75) Then verdict=23 ;royalties are too poor
  EndIf
  If negContract=<4 And negPayOff+negRoyaltyPayment<PercentOf#(negWorthStretch*negContract,150) Then verdict=22 ;contract is too short
  If negPayOff+negRoyaltyPayment>negWorth*negContract Then verdict=21 ;too low for long contract
  If negRoyalties(0)=0 And negPayOff>0 Then verdict=20 ;payment is too low without royalties
  If negPayOff=0 And negRoyalties(0)>0 Then verdict=19 ;royalties is too low without advance
  If negPayOff+negRoyaltyPayment<(negWorthStretch*negContract)/2 Then verdict=18 ;insulting payment
  If negPayOff=0 And negRoyalties(0)=0 Then verdict=17 ;slave labour!
 EndIf
 If negRoyalties(1)>0 And charRoyalties(gamChar,1)=<1 Then verdict=16 ;music sales are worthless!
 If negRoyalties(2)>0 And charRoyalties(gamChar,2)=<1 Then verdict=15 ;ticket sales are worthless!
 If negRoyalties(3)>0 And charRoyalties(gamChar,3)=<1 Then verdict=14 ;endorsement are worthless!
 If negRoyalties(1)>0 And negRoyalties(1)>RoyaltiesAvailable(gamChar,1) Then verdict=13 ;can't offer music sales royalties
 If negRoyalties(2)>0 And negRoyalties(2)>RoyaltiesAvailable(gamChar,2) Then verdict=12 ;can't offer ticket sales royalties
 If negRoyalties(3)>0 And negRoyalties(3)>RoyaltiesAvailable(gamChar,3) Then verdict=11 ;can't offer endorsement royalties
 If negPayOff>0 And negPayOff>gamBank Then verdict=10 ;can't afford pay-off
 ;1-10: urgent objections
 If charBand(negChar)<>gamChar And BandSize(gamChar)=>5 Then verdict=7 ;no room in band
 If charFed(negChar)<>charFed(gamChar) And fedSize(charFed(gamChar))=>optRosterLim Then verdict=6 ;no room at label 
 If charFed(negChar)<>charFed(gamChar) And fedSize(charFed(negChar))=<5 Then verdict=5 ;can't leave depleted label 
 If charFed(negChar)<>charFed(gamChar) And charContract(negChar)>1 Then verdict=4 ;contracted to another label 
 If charFed(negChar)=<4 And charFed(gamChar)=5 Then verdict=3 ;won't join underground!
 If negChar=fedBooker(charFed(negChar)) Then verdict=2 ;too busy running label
 If negChar=138 Or negChar=146 Then verdict=8 ;not an artist 
 If gamNegotiated(negChar)=1 Then verdict=1 ;already tried
 If charFed(negChar)=6 And negChar<>fedBooker(charFed(negChar)) And negChar<>138 And negChar<>146 Then verdict=-1 ;dead!
 ;guaranteed if approached
 If negVerdict=2 And negContract=negInitialContract And negPayOff=>negInitialPayOff And negRoyalties(1)=>negInitialRoyalties(1) And negRoyalties(2)=>negInitialRoyalties(2) And negRoyalties(3)=>negInitialRoyalties(3)
  verdict=0
 EndIf
 Return verdict
End Function

;GET BOOKING VERDICT
Function GetVenueVerdict()
 verdict=0
 ;20-30: set objections
 If negSet<>negInitialSet Or negTopic=1
  If negSet=>4 And (AveragePopularity(gamChar)+AverageReputation(gamChar))/2<65 Then verdict=23 ;not popular enough for 4-song set
  If negSet=>5 And (AveragePopularity(gamChar)+AverageReputation(gamChar))/2<75 Then verdict=23 ;not popular enough for 5-song set
  If negSet<3 And negVenue=>16 And negVenue=<20 Then verdict=22 ;too few songs for large venue
  If negSet>CountSongs(gamAlbum) Then verdict=21 ;not enough material to cover set
 EndIf
 ;10-20: venue objections
 If negVenue<>negInitialVenue Or negTopic=1
  If negVenue=>14 And charFed(gamChar)=5 Then verdict=19 ;limit to what underground can offer
  If negDate=<8 Or negDate=>41
   If (negVenue=>5 And negVenue=<8) Or (negVenue=>19 And negVenue=<20) Then verdict=12 ;bad weather!
  EndIf
  If negDate<>negInitialDate Or negTopic=1
   If negVenueAvailable(negVenue,negDate)=0 Then verdict=10 ;not available on date
  EndIf
  For date=gamDate To 48
   If gamSchedule(date)=1 And gamVenue(date)=negVenue Then verdict=11 ;already booked
  Next
  If arenaCapacity(negVenue)>2000 And (AveragePopularity(gamChar)+AverageReputation(gamChar))/2<65 Then verdict=13 ;not popular enough to fill medium venue
  If arenaCapacity(negVenue)>10000 And (AveragePopularity(gamChar)+AverageReputation(gamChar))/2<75 Then verdict=13 ;not popular enough to fill large venue
  If negVenue=1 Then verdict=14 ;confused by office
  If (AveragePopularity(gamChar)+AverageReputation(gamChar))/2<75
   If negVenue=2 Then verdict=15 ;confused by courtroom
   If negVenue=3 Then verdict=16 ;can't do studio without invite
   If negVenue=4 Then verdict=17 ;can't do store without invite
   If negVenue=14 Then verdict=18 ;can't do TV without invite
  EndIf
 EndIf
 ;1-10: date objections
 If negDate<>negInitialDate Or negTopic=1
  If negDate>gamDate+4 Then verdict=2 ;too far away
  If negDate=gamDate Then verdict=1 ;too close
  If gamSchedule(negDate)>0 Then verdict=3 ;already occupied
 EndIf
 ;urgent set objection
 If CountSongs(gamAlbum)=0 Then verdict=20
 Return verdict
End Function

;LOSE CHANCES
Function PushLuck(degree)
 negChances=negChances-degree
 If negChances>0 Then negStage=1 Else negStage=5
End Function

;COUNT AVAILABLE ROYALTIES
Function RoyaltiesAvailable(band,royalty)
 value=100
 For count=1 To 5
  char=charRoster(band,count)
  If char<>band Then value=value-charRoyalties(char,royalty)
 Next
 Return value
End Function

;DEAL CHANGED?
Function DealChanged()
 value=0
 If negPayOff<>negInitialPayOff Then value=1
 For count=1 To 3
  If negRoyalties(count)<>negInitialRoyalties(count) Then value=1
 Next
 If negContract<>negInitialContract Then value=1
 Return value
End Function

;VENUE DEAL CHANGED?
Function BookingChanged()
 value=0
 If negDate<>negInitialDate Then value=1
 If negVenue<>negInitialVenue Then value=1
 If negSet<>negInitialSet Then value=1
 Return value
End Function