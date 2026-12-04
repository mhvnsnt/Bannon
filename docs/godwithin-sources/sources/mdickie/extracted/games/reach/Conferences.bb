;//////////////////////////////////////////////////////////////////////////////
;---------------------------- REACH: PRESS CONFERENCES ------------------------
;//////////////////////////////////////////////////////////////////////////////

;----------------------------------------------------------------------------
;//////////////////////// 55. PRESS CONFERENCE //////////////////////////////
;----------------------------------------------------------------------------
Function PressConference()
;load setting
Loader("Please Wait","Preparing Press Conference")
ChannelVolume chTheme,0.5
negSetting=20 : camFoc=3
PrepareMeeting()
;reset situation
negStage=1 : negTim=0
Repeat
 negFocus(1)=Rnd(1,2)
 negFocus(2)=negFocus(1)+1
 If negFocus(2)>2 Then negFocus(2)=1
Until FindWeakness(pChar(negFocus(1)),pChar(negFocus(2)))>0 
For count=1 To 20
 negTopicUsed(count)=0
Next 
For count=1 To 5
 negReaction(count)=0
Next 
negTopic=FindWeakness(pChar(negFocus(1)),pChar(negFocus(2)))
;find additional talking points
randy=Rnd(0,4)
If randy=0 And charHistory(pChar(1),pChar(2))<>0 Then negTopic=15
If gamSchedule(gamDate)=<3
 char=pChar(negFocus(1)) : v=pChar(negFocus(2))
 If (charFed(char)=charFed(v) And charRank(char)>charRank(v)) Or (charFed(char)<charFed(v) And charFed(v)=<3)
  If charRank(v)=1 Then randy=Rnd(0,2) Else randy=Rnd(0,10)
  If randy=0 Then negTopic=30
 EndIf
 If (charFed(char)=charFed(v) And charRank(char)<charRank(v)) Or (charFed(char)>charFed(v) And charFed(char)=<3)
  If charRank(char)=1 Then randy=Rnd(0,2) Else randy=Rnd(0,10)
  If randy=0 Then negTopic=31
 EndIf
EndIf
If gamSchedule(gamDate)=4
 randy=Rnd(0,4)
 If randy=0 Or cupFoc(cupSlot)=<3 Then negTopic=32
EndIf
;initiate crowd
LoopSound sCrowd(1)
chCrowd=PlaySound(sCrowd(1))
ChannelVolume chCrowd,0.2
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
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
    If gotim>100 Then negTim=negTim+1 
    ;speed-ups
    If gotim>0 And keytim=0
	 If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1) Then negTim=negTim+100 : keytim=10 ;: PlaySound sMenuBrowse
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
       EndIf
      Next
     EndIf 
	Next
	
	;CAMERA
	Camera()
	;animate audience
	If negSetting=20
	 For cyc=1 To 10
      randy=Rnd(0,8)
      If randy=0 Then crowdTY#(cyc)=crowdSource#(cyc)+Rnd(-1.0,1.0)
      If crowdY#(cyc)<crowdTY#(cyc) Then crowdY#(cyc)=crowdY#(cyc)+0.125
      If crowdY#(cyc)>crowdTY#(cyc) Then crowdY#(cyc)=crowdY#(cyc)-0.125
      If crowdY#(cyc)<crowdTY#(cyc)-0.075 Or crowdY#(cyc)>crowdTY#(cyc)+0.075
       limb=FindChild(world,"Crowd"+Dig$(cyc,10))
       PositionEntity limb,EntityX(limb),crowdY#(cyc),EntityZ(limb)
      EndIf
     Next
    EndIf  
	
 UpdateWorld
 Next  
 ;animation override
 For cyc=1 To no_plays
  If negStage=5 And cyc<>3 Then pFoc(cyc)=0
  If pChar(cyc)>0 And pFoc(cyc)>0
   PointHead(cyc,FindChild(p(pFoc(cyc)),"Head"))
  EndIf
 Next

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
 ;------------------------ 1. INTRODUCTIONS ------------------------
 g=GetGender(pChar(negFocus(2))) 
 If negStage=1
  If negTim>50 And negTim<650
   Speak(3,0,3)
   If negTim>150 And negReaction(1)=0 Then ProduceSound(0,sCrowd(9),0,0.2) : negReaction(1)=1
   Outline("Ladies and gentlemen, thank you for attending this",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("press conference on the "+textWeek$(GetWeek(gamDate))+" of "+textMonth$(GetMonth(gamDate))+" "+gamYear+"...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300 And gamSchedule(gamDate)=<2
   Speak(3,0,3)
   If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(6),0,0.2) : negReaction(2)=1
   If charRank(pChar(1))=1 Or charRank(pChar(2))=1
    Outline("We're here to talk about the "+textClass$(charFed(pChar(1)))+" title",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("match between "+charName$(pChar(1))+" and "+charName$(pChar(2))+"!",rX#(400),rY#(560),50,50,50,250,250,250)
   Else 
    Outline("We're here today to talk about the "+textClass$(charFed(gamChar)),rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("contest between "+charName$(pChar(1))+" and "+charName$(pChar(2))+"!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  If negTim>700 And negTim<1300 And gamSchedule(gamDate)=3
   Speak(3,0,3)
   If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(6),0,0.2) : negReaction(2)=1
   Outline("We're here today to promote the pay-per-view",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("contest between "+charName$(pChar(1))+" and "+charName$(pChar(2))+"!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1300 And gamSchedule(gamDate)=4
   Speak(3,0,3)
   If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(6),0,0.2) : negReaction(2)=1
   Outline("We're here today to talk about the tournament",rX#(400),rY#(520),50,50,50,250,250,250)
   If cupFoc(cupSlot)=1 Then Outline("final featuring "+charName$(pChar(1))+" and "+charName$(pChar(2))+"!",rX#(400),rY#(560),50,50,50,250,250,250)
   If cupFoc(cupSlot)<>1 Then Outline("fixture of "+charName$(pChar(1))+" versus "+charName$(pChar(2))+"!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1350 And negTim<1650
   Speak(3,negFocus(1),2)
   Outline(charName$(pChar(negFocus(1)))+", I'd like to start with you.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("There's one question on everybody's lips...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;overwhelmed
  If negTim>1700 And negTim<2300 And negTopic=0
   Speak(3,negFocus(1),2)
   Outline("On paper, there's very little between the two fighters.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("What do you think will be the deciding factor out there?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;inferior strength
  If negTim>1700 And negTim<2300 And negTopic=1
   Speak(3,negFocus(1),2)
   Outline("You're not the strongest boxer in the match-up. How",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("do you intend to deal with "+charName$(pChar(negFocus(2)))+"'s power?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;inferior reach
  If negTim>1700 And negTim<2300 And negTopic=2
   Speak(3,negFocus(1),2)
   Outline("Since your reach isn't as good as "+charName$(pChar(negFocus(2)))+"'s,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("how do you intend to assert yourself in this match?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;inferior dexterity
  If negTim>1700 And negTim<2300 And negTopic=3
   Speak(3,negFocus(1),2)
   Outline(charName$(pChar(negFocus(2)))+"'s fists tend to fly faster than yours.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("How are you ever going to weather that storm?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;inferior agility
  If negTim>1700 And negTim<2300 And negTopic=4
   Speak(3,negFocus(1),2)
   Outline("You won't be the most agile boxer in the ring, so",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("what can you do to stop "+charName$(pChar(negFocus(2)))+" in "+Lower$(His$(g))+" tracks?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;inferior stamina
  If negTim>1700 And negTim<2300 And negTopic=5
   Speak(3,negFocus(1),2)
   Outline(charName$(pChar(negFocus(2)))+" seems to be in better shape than you.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("How do you intend to keep up with "+Him$(g)+" out there?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;inferior toughness
  If negTim>1700 And negTim<2300 And negTopic=6
   Speak(3,negFocus(1),2)
   Outline("How do you intend to approach a tough opponent like",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline(charName$(pChar(negFocus(2)))+"? What can you do to make "+Him$(g)+" feel pain?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;inferior popularity
  If negTim>1700 And negTim<2300 And negTopic=7
   Speak(3,negFocus(1),2)
   Outline("You don't have the fans on your side in this match, so",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("what will you be relying on to defeat "+charName$(pChar(negFocus(2)))+"?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;inferior size
  If negTim>1700 And negTim<2300 And negTopic=8
   Speak(3,negFocus(1),2)
   Outline("You're going into this match as the smaller boxer, so",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("how will you hold your own against a larger opponent?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;inferior win rate
  If negTim>1700 And negTim<2300 And negTopic=9
   Speak(3,negFocus(1),2)
   winRate=Int(GetPercent#(charWins(pChar(negFocus(2))),charMatches(pChar(negFocus(2)))))
   Outline("You fall short of "+charName$(pChar(negFocus(2)))+"'s "+winRate+"% win rate, so",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("how will you avoid being another notch on "+Lower$(His$(g))+" belt?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;no manager
  If negTim>1700 And negTim<2300 And negTopic=10
   Speak(3,negFocus(1),2)
   Outline("You're already outnumbered by not having a manager,",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("so how do you intend to even things up in the ring?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;significantly older
  If negTim>1700 And negTim<2300 And negTopic=11
   Speak(3,negFocus(1),2)
   Outline("At "+charAge(pChar(negFocus(2)))+", you're the older participant in the match.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("How will that manifest itself in your performance?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;significantly younger
  If negTim>1700 And negTim<2300 And negTopic=12
   Speak(3,negFocus(1),2)
   Outline("At "+charAge(pChar(negFocus(2)))+", you're the younger participant in the match.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("How do you intend to approach a veteran opponent?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;overwhelmed
  If negTim>1700 And negTim<2300 And negTopic=13
   Speak(3,negFocus(1),3)
   Outline("On paper, this is a one-sided affair! How can you",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("hold your own against a specimen like "+charName$(pChar(negFocus(2)))+"?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;out of shape
  If negTim>1700 And negTim<2300 And negTopic=14
   Speak(3,negFocus(1),2)
   Outline("You seem to be in bad shape going into this match.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("How can you survive against a healthier opponent?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;previous meetings
  If negTim>1700 And negTim<2300 And negTopic=15 And charHistory(pChar(negFocus(1)),pChar(negFocus(2)))=-1
   Speak(3,negFocus(1),2)
   Outline("You lost the last time you faced "+charName$(pChar(negFocus(2)))+",",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("so what will ensure a different result tonight?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1700 And negTim<2300 And negTopic=15 And charHistory(pChar(negFocus(1)),pChar(negFocus(2)))=1
   Speak(3,negFocus(1),2)
   Outline("You tied with "+charName$(pChar(negFocus(2)))+" in your last match.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("How do you hope to get the decision this time?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1700 And negTim<2300 And negTopic=15 And charHistory(pChar(negFocus(1)),pChar(negFocus(2)))=2
   Speak(3,negFocus(1),2)
   Outline("You defeated "+charName$(pChar(negFocus(2)))+" the last time you met.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("What do you think tips the match in your favour?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;VICTORY IMPLICATIONS
  ;stand to gain rank
  If negTim>1700 And negTim<2300 And negTopic=30
   Speak(3,negFocus(1),2)
   If charRank(pChar(negFocus(2)))<>1 Then Outline("You've got a chance to climb to the rank of #"+(charRank(pChar(negFocus(1)))-1)+".",rX#(400),rY#(520),50,50,50,250,250,250)
   If charRank(pChar(negFocus(2)))=1 Then Outline("You've got a chance to win the "+textClass$(charFed(pChar(negFocus(2))))+" title.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("What are you going to do to ensure that happens?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;stand to lose rank
  If negTim>1700 And negTim<2300 And negTopic=31
   Speak(3,negFocus(1),2)
   If charRank(pChar(negFocus(1)))<>1 Then Outline("You stand to fall down to the rank of #"+(charRank(pChar(negFocus(1)))+1)+".",rX#(400),rY#(520),50,50,50,250,250,250)
   If charRank(pChar(negFocus(1)))=1 Then Outline("You stand to lose your "+textClass$(charFed(pChar(negFocus(1))))+" Championship.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("What will you do to ensure that doesn't happen?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  ;stand to progress in tournament
  If negTim>1700 And negTim<2300 And negTopic=32 And cupFoc(cupSlot)<>1
   Speak(3,negFocus(1),2)
   Outline("The winner of this tie secures a place in the next",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("round of the tournament. How will you make it there?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf 
  ;stand to progress in tournament
  If negTim>1700 And negTim<2300 And negTopic=32 And cupFoc(cupSlot)=1
   Speak(3,negFocus(1),2)
   Outline("Everything has been building up to this moment.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("What will ensure the trophy ends up in your hands?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf 
  If negTim>2000 And negReaction(3)=0 Then ProduceSound(0,sCrowd(7),0,0.2) : negReaction(3)=1
  If negTim>2300 Then camFoc=negFocus(1) 
  If negTim>2350
   negStage=2 : negTim=0 : keytim=30
   negTopicUsed(negTopic)=1 : ResetCrowdReactions()
   negTopic=FindStrength(pChar(negFocus(1)),pChar(negFocus(2)))
   If gamFatality>0 Then negTopic=30
   negSubTopic=Rnd(1,2)
  EndIf
 EndIf
 ;------------------------ 2. ARGUMENTS ------------------------
 If negStage=2 Then speaker=negFocus(1) : char=pChar(negFocus(2))
 If negStage=4 Then speaker=negFocus(2) : char=pChar(negFocus(1)) 
 g=GetGender(char)
 If negStage=2 Or negStage=4
  ;generic response
  If negTopic=0 And negSubTopic=1
   If negTim>50 And negTim<650
    Speak(speaker,3,1)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(1)=1
    Outline("We could sit here all day talking about what 'might'",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("happen, but all that matters is what WILL happen!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(9),0,0.2) : negReaction(2)=1
    Outline("Fights aren't won on paper - they're won in the ring,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("and that's where spirit outranks science every time...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  If negTopic=0 And negSubTopic=2
   If negTim>50 And negTim<650
    Speak(speaker,3,2)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(5),0,0.2) : negReaction(1)=1
    Outline("I'm really not interested in talking about it.",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("I'm going to do all of my talking in the ring...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,1)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(2)=1
    Outline("Actions speak louder than words, and "+charName$(char),rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("will figure that out when I render "+Him$(g)+" speechless!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;superior power
  If negTopic=1 And negSubTopic=1
   If negTim>50 And negTim<650
    Speak(speaker,3,3)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(1)=1
    Outline("I'm stronger than "+charName$(char)+" and I hit harder.",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("That's pretty much all that matters in a boxing match!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(2)=1
    Outline("I'm gonna be hurting "+Him$(g)+" more than "+Lower$(He$(g))+" hurts me,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("and sooner or later that'll result in a knock-out...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  If negTopic=1 And negSubTopic=2
   If negTim>50 And negTim<650
    Speak(speaker,3,1)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(5),0,0.2) : negReaction(1)=1
    Outline(charName$(char)+" is too weak to make an impact on me!",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("I could take "+Lower$(His$(g))+" pathetic little punches all night...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(6),0,0.2) : negReaction(2)=1
    Outline("The minute I get bored of carrying his aaa, I'll",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("pull out the big guns and give the fans a KO!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;superior reach
  If negTopic=2 And negSubTopic=1
   If negTim>50 And negTim<650
    Speak(speaker,3,2)
    Outline("I've got a better reach than "+charName$(char)+", so",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("I'm gonna be able to keep "+Him$(g)+" at a distance...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,3)
    If negTim>1000 And negReaction(1)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(1)=1
    Outline("Whatever "+Lower$(He$(g))+"'s got, "+Lower$(He$(g))+" won't get close enough to",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("deliver it! "+He$(g)+"'s got a frustrating night ahead...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  If negTopic=2 And negSubTopic=2
   If negTim>50 And negTim<650
    Speak(speaker,3,1)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(1)=1
    Outline(charName$(char)+" hasn't got a good enough reach to bother",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("me! It'll be like trading punches with a dinosaur...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(2)=1
    Outline(He$(g)+"'ll have to work "+Lower$(His$(g))+" ass off to get in close,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("whereas I'll be picking "+Him$(g)+" off like a sniper...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;superior dexterity
  If negTopic=3 And negSubTopic=1
   If negTim>50 And negTim<650
    Speak(speaker,3,2)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(5),0,0.2) : negReaction(1)=1
    Outline("Everyone knows I can throw punches faster than "+Him$(g)+", so",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("it's already over! "+He$(g)+"'s up against a force of nature...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,1)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(2)=1
    Outline(He$(g)+"'s gonna get hit so many times that "+Lower$(He$(g))+"'ll",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("swear the referee was joining in from behind!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  If negTopic=3 And negSubTopic=2
   If negTim>50 And negTim<650
    Speak(speaker,3,1)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(1)=1
    Outline(charName$(char)+" can't punch fast enough to beat",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("me! "+He$(g)+"'s a walking bag for me to pound on...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(5),0,0.2) : negReaction(2)=1
    Outline("By the time "+Lower$(He$(g))+"'s figured out what "+Lower$(He$(g))+" wants to",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("hit me with, I'll have given "+Him$(g)+" the answer...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;superior agility
  If negTopic=4 And negSubTopic=1
   If negTim>50 And negTim<650
    Speak(speaker,3,1)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(1)=1
    Outline(charName$(char)+" is too SLOW to keep up with me!",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("I'm just gonna make "+Him$(g)+" look stupid all night...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    Outline("You can't hit what you can't catch, so I'll dictate",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("the pace of the action and fight the way I choose...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  If negTopic=4 And negSubTopic=2
   If negTim>50 And negTim<650
    Speak(speaker,3,3)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(1)=1
    Outline("I'm gonna teach "+charName$(char)+" how to dance tonight!",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline(He$(g)+"'ll get to see how well a real athlete can move...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,3)
    If negTim>350 And negReaction(2)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(2)=1
    Outline("Once I start running rings around "+Him$(g)+", "+Lower$(He$(g))+"'ll be",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("seeing stars before I've thrown a single punch!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;superior stamina
  If negTopic=5 And negSubTopic=1
   If negTim>50 And negTim<650
    Speak(speaker,3,2)
    Outline("The key factor in any sporting contest is fitness,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("and "+charName$(char)+" simply doesn't have that over me...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,3)
    If negTim>1000 And negReaction(1)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(1)=1
    Outline("I don't even have to beat "+charName$(char)+" - I just",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("have to let "+Him$(g)+" beat "+Him$(g)+"self from exhaustion!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  If negTopic=5 And negSubTopic=2
   If negTim>50 And negTim<650
    Speak(speaker,3,2)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(1)=1
    Outline("This sport is more of a marathon than a sprint,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("and I'm the one that's gonna go the distance!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,1)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(2)=1
    Outline("Once "+charName$(char)+" has realized that "+Lower$(He$(g))+"'s out of "+Lower$(His$(g)),rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("depth, I'll turn the lights off and put "+Him$(g)+" to sleep!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;superior toughness
  If negTopic=6 And negSubTopic=1
   If negTim>50 And negTim<650
    Speak(speaker,3,1)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(5),0,0.2) : negReaction(1)=1
    Outline("I'm not an 'athlete' - I'm a FIGHTER, and you'll",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("realize what that means when we step into the ring!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(2)=1
    Outline("I can take anything "+charName$(char)+" has to throw at me,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("whereas "+Lower$(He$(g))+"'ll crumble at the first sign of trouble...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  If negTopic=6 And negSubTopic=2
   If negTim>50 And negTim<650
    Speak(speaker,3,1)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(6),0,0.2) : negReaction(1)=1
    Outline("The fight is already over because "+charName$(char),rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("is scared and I'm not! I live for this sport...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(5),0,0.2) : negReaction(2)=1
    Outline(He$(g)+"'s here for the money, but I actually enjoy it!",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("How can you hurt somebody that doesn't feel pain?",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;superior popularity
  If negTopic=7 And negSubTopic=1
   If negTim>50 And negTim<650
    Speak(speaker,3,2)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(1)=1
    Outline("I've got the support of the fans going into this",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("match, and that's going to be the deciding factor...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,3)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(2),0,0.2) : negReaction(2)=1
    Outline("They'll inspire me to keep going no matter what,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("so "+charName$(char)+" has got TWO opponents to defeat!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  If negTopic=7 And negSubTopic=2
   If negTim>50 And negTim<650
    Speak(speaker,3,3)
    If negTim>50 And negReaction(1)=0 Then ProduceSound(0,sCrowd(10),0,0.2) : negReaction(1)=1
    Outline("The fans have already decided who's gonna win,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("and it sounds like they're chanting MY name!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(2)=1
    Outline("The world can be an intimidating place when nobody",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("loves you, and "+charName$(char)+" knows that all too well!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;superior size
  If negTopic=8
   If negTim>50 And negTim<650
    Speak(speaker,3,2)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(1)=1
    Outline("I'm bigger than "+charName$(char)+", and that's one thing",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("that all the training in the world can't change...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,1)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(2)=1
    Outline("This isn't martial arts or ballet - it's a fight,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("and you'll find that size really DOES matter!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;superior win rate
  If negTopic=9
   If negTim>50 And negTim<650
    Speak(speaker,3,3)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(1)=1
    Outline("My record speaks for itself: "+charMatches(pChar(speaker))+" fights, "+GetWinRate(pChar(speaker))+"% wins.",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline(charName$(char)+" is just another notch on my belt!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(6),0,0.2) : negReaction(2)=1
    Outline("This sport is all about results. I get them,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline(Lower$(He$(g))+" doesn't - and tonight will be no different...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;opponent has no manager
  If negTopic=10 And charManager(char)=0
   If negTim>50 And negTim<650
    Speak(speaker,3,3)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(1)=1
    Outline(charName$(char)+" lost the fight the minute "+Lower$(He$(g))+" turned",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("up to this press conference without a manager!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,speaker+3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(2)=1
    Outline(He$(g)+" won't be prepared and "+Lower$(He$(g))+" won't be inspired,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("whereas I've got "+charName$(charManager(pChar(speaker)))+" in my corner...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;superior manager
  If negTopic=10 And charManager(char)>0
   If negTim>50 And negTim<650
    Speak(speaker,speaker+3,3)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(1)=1
    Outline(charName$(charManager(pChar(speaker)))+" is going to be the difference in this",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("match. "+He$(g)+"'s a better manager than "+charName$(charManager(char))+"!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(2)=1
    Outline("A good cornerman can be like a second opponent,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("and that's what "+charName$(char)+" is up against!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;older
  If negTopic=11
   If negTim>50 And negTim<650
    Speak(speaker,3,2)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(1)=1
    Outline("I'm more experienced than "+charName$(char)+", so there's",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("nothing "+Lower$(He$(g))+" can throw at me that I haven't seen before...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,1)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(2)=1
    Outline("I'm the battle-hardened veteran in the equation,",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("and it's time to take that spoilt brat to school!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;younger
  If negTopic=12
   If negTim>50 And negTim<650
    Speak(speaker,3,1)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(5),0,0.2) : negReaction(1)=1
    Outline(charName$(char)+" is too old to survive against me!",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline(He$(g)+"'s a has-been and I'm gonna dispose of "+Him$(g)+"...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(2)=1
    Outline("I'm a young lion and I'm hungry for victory.",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline(His$(g)+" veteran status makes "+Him$(g)+" a target to me!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;overwhelmed
  If negTopic=13
   If negTim>50 And negTim<650
    Speak(speaker,3,1)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(1)=1
    Outline("Everybody knows that "+charName$(char)+" doesn't have",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("anything on me! I've had tougher sparring partners...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(2)=1
    Outline("I'm better than "+Him$(g)+" in every conceivable way, so",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("all we need is for justice to be done out there...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;healthier
  If negTopic=14
   If negTim>50 And negTim<650
    Speak(speaker,3,1)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(5),0,0.2) : negReaction(1)=1
    Outline(charName$(char)+" has already lost! It's plain to see",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("that "+Lower$(He$(g))+" hasn't prepared properly for this match...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,1)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(6),0,0.2) : negReaction(2)=1
    Outline("I'm amazed it hasn't been cancelled, but I'm",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("not going to argue against an easy victory...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;won last time
  If negTopic=15 And charHistory(pChar(speaker),char)=2
   If negTim>50 And negTim<650
    Speak(speaker,3,3)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(1)=1
    Outline("I defeated "+charName$(char)+" the last time we met and",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("that speaks for itself! "+He$(g)+" simply can't beat me...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(2)=1
    Outline("I know how to hurt "+Him$(g)+" AND how to keep "+Him$(g)+" at",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("bay, so tonight will be even tougher for "+Him$(g)+"!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;lucky to draw last time
  If negTopic=15 And charHistory(pChar(speaker),char)=1
   If negTim>50 And negTim<650
    Speak(speaker,3,1)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(1)=1
    Outline(charName$(char)+" was lucky to even draw with",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("me last time! "+He$(g)+" won't get away with it twice...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(2)=1
    Outline("Tonight "+Lower$(His$(g))+" luck runs out. Instead of playing",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("around with "+Him$(g)+", I'm gonna get the job done...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;lucky to win last time
  If negTopic=15 And charHistory(pChar(speaker),char)=-1
   If negTim>50 And negTim<650
    Speak(speaker,3,1)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(8),0,0.2) : negReaction(1)=1
    Outline(charName$(char)+" was lucky to get a win against",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("me last time! "+He$(g)+" won't get away with it twice...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,3,2)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(6),0,0.2) : negReaction(2)=1
    Outline("Any fool can get a lucky punch. Real winners are",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("consistent, and that's what I'll prove tonight...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;distracted by death
  If negTopic=30
   g=GetGender(gamFatality)
   If negTim>50 And negTim<650
    Speak(speaker,3,1)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(9),0,0.2) : negReaction(1)=1
    Outline("Never mind that! I'm sure everybody in this",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("room is thinking about "+charName$(gamFatality)+"'s death...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,0,3)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(6),0,0.2) : negReaction(2)=1
    Outline("I know I am, and I'd like to dedicate this fight",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("to his memory. He's up there waiting for a show!",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  ;concur with eulogy
  If negTopic=31
   g=GetGender(gamFatality)
   If negTim>50 And negTim<650
    Speak(speaker,3,3)
    If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(4),0,0.2) : negReaction(1)=1
    Outline("Yeah, I'd like to join "+charName$(char)+" in offering",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("my condolences to "+charName$(gamFatality)+"'s family...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
   If negTim>700 And negTim<1300
    Speak(speaker,0,3)
    If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(9),0,0.2) : negReaction(2)=1
    Outline("We talk a lot of trash up here, but no one deserves",rX#(400),rY#(520),50,50,50,250,250,250)
    Outline("to die. The sport needs to be the winner tonight...",rX#(400),rY#(560),50,50,50,250,250,250)
   EndIf
  EndIf
  If negTim>1300 Then camFoc=3
  If negTim>1350
   negStage=negStage+1 : negTim=0 : keytim=30
   negTopicUsed(negTopic)=1 : ResetCrowdReactions() 
   negTopic=Rnd(1,2)
   If gamFatality>0 Then negTopic=10
   If negStage=3 And gamFatality>0 Then negStage=4 : negTopic=31
  EndIf
 EndIf
 ;------------------------ 3. HANDOVER TO OTHER BOXER ------------------------
 If negStage=3
  If negTim>25 Then pFoc(3)=negFocus(2)
  If negTim>50 And negTim<650 And negTopic=1
   Speak(3,negFocus(2),3)
   If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(7),0,0.2) : negReaction(1)=1
   Outline("How do you respond to that, "+charName$(pChar(negFocus(2)))+"?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("What are you going to bring to this contest?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>50 And negTim<650 And negTopic=2
   Speak(3,negFocus(2),3)
   If negTim>350 And negReaction(1)=0 Then ProduceSound(0,sCrowd(7),0,0.2) : negReaction(1)=1
   Outline(charName$(pChar(negFocus(2)))+", how do you feel about that?",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("What are you relying on to win this match?",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>650 Then camFoc=negFocus(2)
  If negTim>700
   negStage=4 : negTim=0 : keytim=30
   negTopicUsed(negTopic)=1 : ResetCrowdReactions()
   negTopic=FindStrength(pChar(negFocus(2)),pChar(negFocus(1)))
   negSubTopic=Rnd(1,2)
  EndIf
 EndIf
 ;------------------------ 5. ENDING ------------------------
 If negStage=5
  If negTim>50 And negTim<650 And negTopic=1
   Speak(3,0,3)
   If negTim>50 And negReaction(1)=0 Then ProduceSound(0,sCrowd(10),0,0.2) : negReaction(1)=1
   Outline("OK, I think we better wraps things up before we",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("witness an impromptu fight right here and now!",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>50 And negTim<650 And negTopic=2
   Speak(3,0,3)
   If negTim>50 And negReaction(1)=0 Then ProduceSound(0,sCrowd(10),0,0.2) : negReaction(1)=1
   Outline("Well, we've heard the war of words! All that",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("remains is to see what happens in the ring...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>50 And negTim<650 And negTopic=10
   g=GetGender(gamFatality)
   Speak(3,negFocus(2),3)
   If negTim>50 And negReaction(1)=0 Then ProduceSound(0,sCrowd(10),0,0.2) : negReaction(1)=1
   Outline("That's what "+charName$(gamFatality)+" would have wanted.",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("I'm sure you two will do "+Him$(g)+" proud tonight...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>700 And negTim<1000
   Speak(3,0,3)
   If negTim>1000 And negReaction(2)=0 Then ProduceSound(0,sCrowd(9),0,0.2) : negReaction(2)=1
   Outline("Thanks for attending, and be sure to buy your",rX#(400),rY#(520),50,50,50,250,250,250)
   Outline("ticket for "+charName$(pChar(1))+" versus "+charName$(pChar(2))+"...",rX#(400),rY#(560),50,50,50,250,250,250)
  EndIf
  If negTim>1500 Then go=1
 EndIf
 ;cursor
 DrawImage gCursor,MouseX(),MouseY()
 ;mask shaky start
 If gotim=<0 Then Loader("Please Wait","Preparing Press Conference")

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound
ChannelVolume chTheme,1.0	
StopChannel chCrowd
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
gamFatality=0
screen=50
End Function

;/////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS ------------------------
;/////////////////////////////////////////////////////////////////

;RESET CROWD REACTIONS
Function ResetCrowdReactions()
 For count=1 To 5
  negReaction(count)=0
 Next 
End Function

;FIND WEAKNESS
Function FindWeakness(char,v)
 value=-1 : its=0
 Repeat
  ;compare stats
  its=its+1
  randy=Rnd(0,12)
  If (randy=0 And its>20) Or its>1000 Then value=0
  If randy=1 And charPower(char)=<charPower(v)-5 Then value=1
  If randy=2 And charReach(char)=<charReach(v)-5 Then value=2
  If randy=3 And charDexterity(char)=<charDexterity(v)-5 Then value=3
  If randy=4 And charAgility(char)=<charAgility(v)-5 Then value=4
  If randy=5 And charStamina(char)=<charStamina(v)-5 Then value=5
  If randy=6 And charToughness(char)=<charToughness(v)-5 Then value=6
  If randy=7 And charPopularity(char)=<charPopularity(v)-5 Then value=7
  If randy=8 And (charHeight(char)<charHeight(v)-3 Or TranslateWeight(char)<TranslateWeight(v)-(TranslateWeight(v)/2)) Then value=8
  If randy=9 And charMatches(char)>4 And GetWinRate(char)<GetWinRate(v)-5 And GetWinRate(v)=>75 Then value=9
  If randy=10 And charManager(char)=0 And charManager(v)>0 Then value=10
  If randy=11 And charAge(char)=>charAge(v)+10 And charAge(v)<40 And charMatches(char)>charMatches(v) Then value=11
  If randy=12 And charAge(char)=<charAge(v)-10 And charAge(char)<40 And charMatches(char)<charMatches(v) Then value=12 
  If charPower(char)<charPower(v) And charReach(char)<charReach(v) And charDexterity(char)<charDexterity(v) And charAgility(char)<charAgility(v) And charStamina(char)<charStamina(v) And charToughness(char)<charToughness(v)
   randy=Rnd(0,1)
   If randy=0 Then value=13
  EndIf 
  If (charHealth(char)<charHealth(v)-(charHealth(v)/4) And charHealth(v)>50) Or (InjuryStatus(char)>0 And InjuryStatus(v)=0)
   randy=Rnd(0,1)
   If randy=0 And gamSchedule(gamDate)<>4 Then value=14
  EndIf
  randy=Rnd(0,4)
  If randy=0 And charHistory(char,v)=-1 Then value=15
  ;check not used before
  If value>0
   If negTopicUsed(value)>0 Then value=-1
  EndIf
 Until value=>0 
 Return value
End Function

;FIND STRENGTH
Function FindStrength(char,v)
 value=-1 : its=0
 Repeat
  ;compare stats
  its=its+1
  randy=Rnd(0,12)
  If (randy=0 And its>20) Or its>1000 Then value=0
  If randy=1 And charPower(char)=>charPower(v)+5 Then value=1
  If randy=2 And charReach(char)=>charReach(v)+5 Then value=2
  If randy=3 And charDexterity(char)=>charDexterity(v)+5 Then value=3
  If randy=4 And charAgility(char)=>charAgility(v)+5 Then value=4
  If randy=5 And charStamina(char)=>charStamina(v)+5 Then value=5
  If randy=6 And charToughness(char)=>charToughness(v)+5 Then value=6
  If randy=7 And charPopularity(char)=>charPopularity(v)+5 Then value=7
  If randy=8 And (charHeight(char)>charHeight(v)+3 Or TranslateWeight(char)>TranslateWeight(v)+(TranslateWeight(v)/2)) Then value=8
  If randy=9 And charMatches(char)>4 And GetWinRate(char)>GetWinRate(v)+5 And GetWinRate(char)=>75 Then value=9
  If randy=10 And charManager(char)>0 And charManager(char)<>charManager(v) Then value=10
  If randy=11 And charAge(char)=>charAge(v)+10 And charAge(v)<40 And charMatches(char)>charMatches(v) Then value=11
  If randy=12 And charAge(char)=<charAge(v)-10 And charAge(char)<40 And charMatches(char)<charMatches(v) Then value=12 
  If charPower(char)>charPower(v) And charReach(char)>charReach(v) And charDexterity(char)>charDexterity(v) And charAgility(char)>charAgility(v) And charStamina(char)>charStamina(v) And charToughness(char)>charToughness(v)
   randy=Rnd(0,1)
   If randy=0 Then value=13
  EndIf
  If (charHealth(char)>charHealth(v)+(charHealth(v)/4) And charHealth(v)>50) Or (InjuryStatus(char)=0 And InjuryStatus(v)>0)
   randy=Rnd(0,1)
   If randy=0 And gamSchedule(gamDate)<>4 Then value=14
  EndIf 
  randy=Rnd(0,4)
  If randy=0 And charHistory(char,v)<>0 Then value=15
  ;check not used before
  If value>0
   If negTopicUsed(value)>0 Then value=-1
  EndIf
 Until value=>0 
 Return value
End Function