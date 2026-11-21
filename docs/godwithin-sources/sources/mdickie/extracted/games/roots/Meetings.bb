;//////////////////////////////////////////////////////////////////////////////
;---------------------------- GRASS ROOTS: MEETINGS ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;---------------------------------------------------------------
;////////////////// RISK IMPROMPTU MEETINGS ////////////////////
;---------------------------------------------------------------
Function RiskMeeting(task) ;0=pre-match, 1=post-match
 ;INTERNAL ISSUES
 checker=squadSize(gamTeam)
 For cyc=1 To squadSize(gamTeam)
  ;find matches
  negTopic=0 : negChar=squadRoster(gamTeam,cyc)
  randy=Rnd(-1,70)
  If charEyes(negChar)=<2 And squadSize(gamTarget)<optTeamLim
   If randy=<0 And task=0 And squadSize(gamTeam)>5 And squadSize(gamTarget)=<5 Then negTopic=23 ;defect before match
   If randy=<0 Or CharValue(negChar)>TeamValue(gamTeam,0)+5
    If task=1 And gamConquest(gamTarget)=<0 Then negTopic=8 ;demand to leave (after loss)
   EndIf
   If randy=1 And task=1 Then negTopic=6 ;ask to leave
   If randy=2 And task=1 Then negTopic=9 ;demand to leave (polite)  
  EndIf
  If randy=4 And task=1 And squadSize(gamTarget)>3 And squadSize(gamTeam)<optTeamLim Then negTopic=11 ;recruit friend
  If randy=5 Or (charSquad(charEnemy(negChar))=gamTeam And charEnemy(negChar)<>gamChar)
   If task=1 And squadSize(gamTeam)=>3 And squadSize(gamTarget)<optTeamLim Then negTopic=12 ;remove enemy
  EndIf
  If randy=6 And gamPromo<>12 Then negTopic=13 ;change kit design
  If randy=7 Then negTopic=14 ;change kit style
  If charInjured(negChar)=0
   If randy=8 And charTrainCourse(negChar)=>3 And ModelType(negChar)<>1 And ModelType(negChar)<>7 Then negTopic=15 ;lost weight
   If randy=9 And charTrainCourse(negChar)=0 And ModelType(negChar)<>6 And ModelType(negChar)<>8 Then negTopic=16 ;gained weight
  EndIf
  If randy=10 And matchType=1 Then negTopic=17 ;change formation
  If randy=11 And matchType=1 And squadSize(gamTeam)=>3 And matchPlayers=>3 Then negTopic=18 ;switch positions
  If task=0 And matchType<>3 And squadSize(gamTeam)>5
   If randy=12 And charHealth(negChar)>50 And charInjured(negChar)=0 And FindPosition(negChar)=<matchPlayers Then negTopic=19 ;feeling ill
   If randy=13 And charHealth(negChar)<50 And FindPosition(negChar)>matchPlayers Then negTopic=20 ;feeling good
  EndIf
  If randy=14 And task=1 And gamConquest(gamTarget)>0 And squadSize(gamTarget)<optTeamLim Then negTopic=21 ;next move suggestion
  If matchType=1 And squadSize(gamTarget)<optTeamLim And charInjured(negChar)=0 And charVariable(negChar)<>2 And charOldVariable(negChar)<>2
   If randy=>15 And randy=<16 And task=1 And charPlayed(negChar)=0 And charHealth(negChar)>25 Then negTopic=24 ;not used
   If randy=>17 And randy=<18 And task=1 And charPlayed(negChar)>0 And FindPosition(negChar)>5 Then negTopic=27 ;substituted
   If randy=>19 And randy=<20 And squadSize(gamTeam)=>optTeamLim Then negTopic=30 ;overcrowded concerns
  EndIf
  If charTrainCourse(negChar)>0
   If randy=21 And charTrainLevel(negChar)=>1 Then negTopic=36 ;tired of training (level 1)
   If randy=22 And charTrainLevel(negChar)=>2 Then negTopic=36 ;tired of training (level 2)
   If randy=23 And charTrainLevel(negChar)=>3 Then negTopic=36 ;tired of training (level 3)
  EndIf
  If randy=24 Then negTopic=37+optTeamControl ;change control method
  ;encourage difficulty change
  If cyc=checker And task=1 And optLevel<4 And matchType<>5
   randy=Rnd(0,4)
   If randy=0 And teamScore(1)>teamScore(2) Then negTopic=39
   If randy=<2 And teamScore(1)>teamScore(2)+1 Then negTopic=39
   If teamScore(1)>teamScore(2)+2 Then negTopic=39
  EndIf
  ;proceed
  If negTopic>0 And negChar>0 And negChar<>gamChar And charNegotiated(negChar)=0 Then screen=52 : Meeting()
 Next
 ;OPPONENT ISSUES
 For cyc=1 To squadSize(gamTarget)
  ;find matches
  negTopic=0 : negChar=squadRoster(gamTarget,cyc)
  randy=Rnd(0,50)
  If charEyes(negChar)=>2 And squadSize(gamTarget)>5 And squadSize(gamTeam)<optTeamLim
   If randy=0 And task=1 And gamConquest(gamTarget)>0 Then negTopic=7 ;ask to join (after victory)
   If randy=0 And task=1 And gamConquest(gamTarget)<0 Then negTopic=10 ;ask to join (to fix team)
   If randy=1 And task=1 Then negTopic=5 ;ask to join (inspired)
   If randy=2 And task=0 And negChar<>gamHost Then negTopic=22 ;defect before match
  EndIf
  If randy=3 And task=0 And matchFouls>0 Then negTopic=28 ;pre-match refreshments
  If randy=4 And task=1 And matchFouls>0 Then negTopic=29 ;post-match refreshments
  ;proceed
  If negTopic>0 And negChar>0 And negChar<>gamChar And charNegotiated(negChar)=0 Then screen=52 : Meeting()
 Next
 ;UNIVERSAL ISSUES
 ;find checking area
 negTopic=0
 Repeat
  area=Rnd(1,20)
 Until area<>gamSource And area<>gamTarget
 negChar=squadRoster(area,Rnd(1,squadSize(area)))
 ;find matches
 If task=1
  randy=Rnd(0,20)
  If randy=0 And gamNeglect(area)>8 And gamConquest(area)>0 And gamStory(area,31)=0 Then negTopic=25 : negVariable=area ;reclaimed territory
  If Connected(gamSource,area)=0 And Connected(gamTarget,area)=0
   If randy=1 And gamNeglect(area)>8 And gamConquest(area)<>0 Then negTopic=41 : negVariable=area ;invitation to neglected territory
   If randy=2 And gamConquest(area)=0 Then negTopic=40 : negVariable=area ;invitation to new territory
  EndIf
 EndIf
 ;proceed
 If negTopic>0 And negChar>0 And negChar<>gamChar Then screen=52 : Meeting()
End Function

;---------------------------------------------------------------
;///////////////// LOAD MEETING SETTING ////////////////////////
;---------------------------------------------------------------
Function PrepareMeeting()
 ;location
 LoadLocation()
 ;atmosphere
 LoadAtmos()
 ;calculate cast
 If negChar=0 Then no_plays=1 Else no_plays=2
 pChar(1)=gamChar
 pChar(2)=negChar
 ;meeting positions
 If screen=52
  pX#(1)=wGoalX#-15 : pY#(1)=wMeetY#-0.5 : pZ#(1)=wGoalZ#+5 : pA#(1)=215
  pX#(2)=pX#(1)+30 : pY#(2)=pY#(1) : pZ#(2)=pZ#(1) : pA#(2)=145
 EndIf
 ;confrontation positions
 If screen=53
  pX#(1)=wGoalX#-140 : pY#(1)=wMeetY# : pZ#(1)=wGoalZ# : pA#(1)=270 
  If matchVenue=12 Then pY#(1)=wMeetY#+2.0
  pX#(2)=wGoalX#+140 : pY#(2)=pY#(1) : pZ#(2)=wGoalZ# : pA#(2)=90
 EndIf
 ;load models
 For cyc=1 To no_plays
  LoadMeeter(cyc,pChar(cyc))
 Next
 ;place ball
 ball=LoadMesh("Balls/Ball"+Dig$(matchBall,10)+"/Ball.3ds")
 ScaleEntity ball,0.32,0.32,0.32 
 If screen=52 Then PositionEntity ball,pX#(1)+6,pY#(1)+3,pZ#(1)-8
 If screen=53 Then PositionEntity ball,wGoalX#,pY#(1)+3,wGoalZ#
 RotateEntity ball,Rnd(0,360),Rnd(0,360),Rnd(0,360)
 ;adjust camera start
 camY#=pY#(camFoc)+25 : camZ#=pZ#(camFoc)-100
 If camFoc=1 Then camX#=pX#(camFoc)-100
 If camFoc=2 Then camX#=pX#(camFoc)+100
 If screen=53 Then camX#=wPitchX1# : camY#=wGoalY# : camZ#=wPitchZ1#
 PositionEntity cam,camX#,camY#,camZ# 
 camPivX#=pX#(camFoc) : camPivY#=pY#(camFoc)+17 : camPivZ#=pZ#(camFoc)
 PositionEntity camPivot,camPivX#,camPivY#,camPivZ# 
 ;add atmosphere
 LoopSound sAtmos
 chAtmos=EmitSound(sAtmos,cam)
 ChannelVolume chAtmos,chAtmosVol#
End Function

;---------------------------------------------------------------
;//////////////// LOAD MEETING CHARACTER ///////////////////////
;---------------------------------------------------------------
Function LoadMeeter(cyc,char)
 ;model
 p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(char))+".3ds")
 pSeq(cyc,600)=LoadAnimSeq(p(cyc),"Models/Sequences/Gestures.3ds")
 pSeq(cyc,601)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
 pSeq(cyc,602)=LoadAnimSeq(p(cyc),"Models/Sequences/Goalkeeping.3ds")
 ;meeting animations
 If screen=52
  If cyc=1 And no_plays=1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),3360,3390,pSeq(cyc,600)) ;sitting on floor (alone)
  If cyc=1 And no_plays>1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),5680,5710,pSeq(cyc,600)) ;sitting on floor (left)
  If cyc=2 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),5720,5750,pSeq(cyc,600)) ;sitting on floor (right)
  Animate p(cyc),1,Rnd(0.025,0.1),pSeq(cyc,1),0
 EndIf
 ;confrontation animations
 gunner=0
 If screen=53 And cyc=2 And (gamPromo=5 Or gamPromo=38) Then gunner=1
 If screen=53
  If ballHeld=cyc
   anim=1
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2970,3030,pSeq(cyc,602)) ;walking
   pSeq(cyc,2)=ExtractAnimSeq(p(cyc),2930,2960,pSeq(cyc,602)) ;talking
  Else
   anim=1
   If gunner=1 Then anim=2
   If cyc=2 And (gamPromo=18 Or gamPromo=28) Then anim=3
   If cyc=1 And gamPromo=33 Then anim=3
   If charInjured(pChar(cyc))>0 Then anim=3
   If anim<>3 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),110,170,pSeq(cyc,601)) ;walking
   If anim=3 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1100,1160,pSeq(cyc,601)) ;weary walk
   If anim=1 Then pSeq(cyc,2)=ExtractAnimSeq(p(cyc),1860,1890,pSeq(cyc,600)) ;talking
   If anim=2 Then pSeq(cyc,2)=ExtractAnimSeq(p(cyc),150,180,pSeq(cyc,600)) ;pointing gun!
   If anim=3 Then pSeq(cyc,2)=ExtractAnimSeq(p(cyc),1060,1090,pSeq(cyc,601)) ;weary
  EndIf
  If anim<>3 Then Animate p(cyc),1,0.8,pSeq(cyc,1),0
  If anim=3 Then Animate p(cyc),1,1.2,pSeq(cyc,1),0
 EndIf
 ;training animations
 If screen=54
  pSeq(cyc,0)=ExtractAnimSeq(p(cyc),3360,3390,pSeq(cyc,600)) ;rest
  pSeq(cyc,1)=ExtractAnimSeq(p(cyc),2040,2260,pSeq(cyc,601)) ;power
  pSeq(cyc,2)=ExtractAnimSeq(p(cyc),2270,2520,pSeq(cyc,601)) ;accuracy
  pSeq(cyc,3)=ExtractAnimSeq(p(cyc),4660,4790,pSeq(cyc,601)) ;skill
  pSeq(cyc,4)=ExtractAnimSeq(p(cyc),40,100,pSeq(cyc,601)) ;speed
  pSeq(cyc,5)=ExtractAnimSeq(p(cyc),2810,3000,pSeq(cyc,601)) ;stamina
  pSeq(cyc,6)=ExtractAnimSeq(p(cyc),2040,3000,pSeq(cyc,601)) ;everything
  Animate p(cyc),1,0.8,pSeq(cyc,charTrainCourse(negChar)),0
 EndIf
 ;appearance
 scaler#=charHeight(char)*0.0025
 ScaleEntity p(cyc),0.35+scaler#,0.35+scaler#,0.35+scaler#
 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity p(cyc),0,pA#(cyc),0
 ApplyCostume(cyc,char)
 pEyes(cyc)=charEyes(char) : pOldEyes(cyc)=-1
 ;beating scars
 If screen=53 And gamPromo=28 And cyc=2
  For limb=0 To 40
   If limb=1
    EntityTexture pLimb(cyc,limb),tFaceScar(Rnd(1,3)),0,5
    EntityTexture pLimb(cyc,37),tFaceScar(Rnd(1,3)),0,5
   EndIf
   If limb=>2 And limb=<3 Then EntityTexture pLimb(cyc,limb),tBodyScar(Rnd(1,3)),0,5
   If limb=>4 And limb=<29Then EntityTexture pLimb(cyc,limb),tArmScar(Rnd(1,3)),0,5
   If limb=>30 And limb=<36  Then EntityTexture pLimb(cyc,limb),tLegScar(Rnd(1,3)),0,5
   For count=1 To 15
    EntityTexture FindChild(p(cyc),hairFile$(count)),tBodyScar(Rnd(1,3)),0,5
   Next 
  Next
 EndIf
 ;hide ball
 EntityAlpha FindChild(p(cyc),"Ball"),0
 HideEntity FindChild(p(cyc),"Gun")
 If gunner=1 Then ShowEntity FindChild(p(cyc),"Gun")
 ;shadow
 pShadow(cyc)=LoadSprite("World/Sprites/Shadow.png",12)
 ScaleSprite pShadow(cyc),10,10
 RotateEntity pShadow(cyc),90,0,0
 SpriteViewMode pShadow(cyc),2
 EntityAlpha pShadow(cyc),0.125
 PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+0.4,pZ#(cyc)
End Function

;----------------------------------------------------------------------------
;//////////////////////// 52. MEETING PROCESS ///////////////////////////////
;----------------------------------------------------------------------------
Function Meeting()
;loader
If negChar=0 Then Loader("Please Wait","Meeting "+charName$(gamChar))
If negChar>0 Then Loader("Please Wait","Meeting "+charName$(negChar))
ChannelVolume chTheme,0.5
;prepare kit changes
If negTopic=13 
 charOldKitPreset(negChar)=charKitPreset(negChar)
 Repeat
  charKitPreset(negChar)=Rnd(1,no_kits)
 Until charKitPreset(negChar)<>charOldKitPreset(negChar) And charKitPreset(negChar)<>charKitPreset(squadRoster(gamTarget,1))
EndIf
;prepare costume changes
If negTopic=14 
 charOldKitStyle(negChar)=charKitStyle(negChar)
 Repeat
  charKitStyle(negChar)=Rnd(1,no_kitstyles)
 Until charKitStyle(negChar)<>charOldKitStyle(negChar)
 charOldLegs(negChar)=charLegs(negChar)
 charLegs(negChar)=Rnd(1,no_legs)
 If charModel(negChar)=1 Or charModel(negChar)=2 Or charModel(negChar)=5 Or charModel(negChar)=6 Or charModel(negChar)=9 Or (charModel(negChar)=>11 And charModel(negChar)=<14) Or charModel(negChar)=16
  charLegs(negChar)=Rnd(1,25)
 EndIf
 If charModel(negChar)=3 Or charModel(negChar)=4 Or charModel(negChar)=7 Or charModel(negChar)=8 Or charModel(negChar)=10 Or charModel(negChar)=15
  charLegs(negChar)=Rnd(26,no_legs)
 EndIf 
EndIf
;lose weight
If negTopic=15
 oldModel=charModel(negChar)
 If oldModel=>5 And oldModel=<8 Then charModel(negChar)=oldModel-4
 If oldModel=9 Then charModel(negChar)=5
 If oldModel=10 Then charModel(negChar)=8
 If oldModel=11 Then charModel(negChar)=9 
 If oldModel=12 Then charModel(negChar)=10 
 If oldModel=13 Then charModel(negChar)=11
 If oldModel=16 Then charModel(negChar)=14 
 charPower(negChar)=charPower(negChar)+PursueValue(charPower(negChar),50,5)
 charAccuracy(negChar)=charAccuracy(negChar)+PursueValue(charAccuracy(negChar),100,Rnd(1,5))
 charSkill(negChar)=charSkill(negChar)+PursueValue(charSkill(negChar),100,Rnd(1,5))
 charSpeed(negChar)=charSpeed(negChar)+PursueValue(charSpeed(negChar),100,5)
 charStamina(negChar)=charStamina(negChar)+PursueValue(charStamina(negChar),100,5) 
EndIf
;gain weight
If negTopic=16
 oldModel=charModel(negChar)
 If oldModel=>1 And oldModel=<4 Then charModel(negChar)=oldModel+4
 If oldModel=>5 And oldModel=<6 Then charModel(negChar)=9
 If oldModel=>7 And oldModel=<8 Then charModel(negChar)=10
 If oldModel=>9 And oldModel=<10 Then charModel(negChar)=11 
 If oldModel=11 Then charModel(negChar)=12 
 If oldModel=12 Then charModel(negChar)=13
 If oldModel=>14 And oldModel=<15 Then charModel(negChar)=16
 charPower(negChar)=charPower(negChar)+PursueValue(charPower(negChar),100,5)
 charAccuracy(negChar)=charAccuracy(negChar)+PursueValue(charAccuracy(negChar),50,Rnd(1,5))
 charSkill(negChar)=charSkill(negChar)+PursueValue(charSkill(negChar),50,Rnd(1,5))
 charSpeed(negChar)=charSpeed(negChar)+PursueValue(charSpeed(negChar),50,5)
 charStamina(negChar)=charStamina(negChar)+PursueValue(charStamina(negChar),50,5)   
EndIf
;load setting
camType=99 : camFoc=2
If no_plays=1 Or negTopic=<4 Then camFoc=1
PrepareMeeting()
;reset situation
negTim=-100 : negStage=0
negResponse=0
negVerdict=GetVerdict(negChar)
;find friend to hire
If negTopic=11 And (charFriend(negChar)=0 Or charSquad(charFriend(negChar))<>gamTarget)
 newbie=squadRoster(gamTarget,Rnd(1,squadSize(gamTarget)))
 BecomeFriends(negChar,newbie,1)
EndIf
;find enemy to remove
If negTopic=12 And (charEnemy(negChar)=0 Or charEnemy(negChar)=gamChar Or charSquad(charEnemy(negChar))<>gamTeam)
 Repeat
  newbie=squadRoster(gamTeam,Rnd(1,squadSize(gamTeam)))
 Until newbie<>negChar And newbie<>gamChar
 BecomeEnemies(negChar,newbie,1)
EndIf
;get formation
If negTopic=17
 Repeat
  negVariable=Rnd(1,no_forms)
 Until negVariable<>squadFormation(gamTeam,1)
EndIf
;get target for switch
If negTopic=19 Then negVariable=squadRoster(gamTeam,6)
If negTopic=18 Or negTopic=24 Or negTopic=27 Or negTopic=30
 Repeat
  negVariable=squadRoster(gamTeam,Rnd(1,matchPlayers))
 Until negVariable<>negChar And negVariable<>gamChar
EndIf
;get territory to visit
If negTopic=21
 Repeat
  negVariable=Rnd(1,20)
 Until Connected(gamTarget,negVariable)
EndIf
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
go=0 : gotim=-50 : keytim=0
While go=0

 Cls

 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL 
    gotim=gotim+1 : negTim=negTim+1 
    ;speed-up's
	If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	 If negStage<>1 And keytim=0 Then negTim=negTim+100 : keytim=10 ;: PlaySound sMenuBrowse
	EndIf 
	;leave
	If negStage=2 And negTim>700 Then go=1
	
	;CHOICE CONFIRMATION
	If negStage=1 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
	 If foc<1 Then foc=1
	 If foc>2 Then foc=2
	 ;proceed 
     If KeyDown(28) Or JoyDown(1) Or MouseDown(1)
	  PlaySound sMenuGo : keytim=10
	  negTim=0 : negStage=2
	  If foc=1 Then negResponse=1
	  If foc=2 Then negResponse=-1
	 EndIf
	 ;cancel
     If KeyDown(1)
	  PlaySound sMenuBack : keytim=10
	  negTim=0 : negStage=2 : negResponse=-1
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
 ;DrawImage gLogo(2),rX#(400),rY#(65)
 ;reset expressions
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 ;determine font
 SetFont font(3)
 If GraphicsWidth()=>1024 Then SetFont font(4)
 ;-1. RETIREMENT (SOLO)
 If negTopic=-1 And no_plays=1
  If negStage=0 And negTim>50 And negTim<650
   Speak(1,1)
   Outline("Well, this hasn't worked out like i thought it would!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'm sat here all alone with no hope of winning again...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(1,2)
   Outline("There's nothing left to do but give up on the whole",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("thing. Maybe i'll have more luck some other time...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 Then EndCampaign() : go=1
 EndIf
 ;-1. RETIREMENT (GROUP)
 If negTopic=-1 And no_plays>1
  If negStage=0 And negTim>50 And negTim<650
   Speak(1,1)
   Outline("Listen, "+charName$(negChar)+", after giving it a lot of",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("thought, i've decided to wrap this thing up...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(1,2)
   Outline("It's just not working out as i had hoped. I need",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("to take a break and try again some other time...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=2
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,3)
   Outline("I'm sorry to hear you say that, "+charName$(gamChar)+",",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("but if you want to step down i'll gladly take over?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1975 Then camFoc=1
  If negStage=0 And negTim>2000 And negTim<2600
   Speak(1,3)
   Outline("I'd appreciate that, "+charName$(negChar)+". Keep the",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("dream alive and take it further than i did!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>2650 Then EndCampaign() : go=1
 EndIf
 ;1. APPROACH PLAYER
 If negTopic=1
  ;standard intro A
  optionA$="Recruit "+charName$(negChar)+"!" : optionB$="Withdraw offer..."
  If gamRecruit(negChar)=0 And negSubTopic=<1
   If negStage=0 And negTim>50 And negTim<650
    Speak(1,1)
    Outline("Hey, "+charName$(negChar)+", why are you letting your",rX#(400),rY#(520),30,30,30,250,250,250)
    Outline("talent go to waste here in "+mapName$(gamTarget)+"?!",rX#(400),rY#(555),30,30,30,250,250,250)
   EndIf
   If negStage=0 And negTim>700 And negTim<1300
    Speak(1,3)
    Outline("Join my team and i'll show you the REAL world!",rX#(400),rY#(520),30,30,30,250,250,250)
    Outline("Why don't you come with us and see for yourself?",rX#(400),rY#(555),30,30,30,250,250,250)
   EndIf
  EndIf
  ;standard intro B
  If gamRecruit(negChar)=0 And negSubTopic=2
   If negStage=0 And negTim>50 And negTim<650
    Speak(1,2)
    Outline("Hey, "+charName$(negChar)+", you don't have to stay",rX#(400),rY#(520),30,30,30,250,250,250)
    Outline("in "+mapName$(gamTarget)+" to be proud of your roots!",rX#(400),rY#(555),30,30,30,250,250,250)
   EndIf
   If negStage=0 And negTim>700 And negTim<1300
    Speak(1,3)
    Outline("Why not join me on the road and show the",rX#(400),rY#(520),30,30,30,250,250,250)
    Outline("whole world what "+mapName$(gamTarget)+" is made of?",rX#(400),rY#(555),30,30,30,250,250,250)
   EndIf
  EndIf
  ;return intro
  If gamRecruit(negChar)>0
   If negStage=0 And negTim>50 And negTim<650
    Speak(1,2)
    Outline("Hey, "+charName$(negChar)+", have you ever thought about",rX#(400),rY#(520),30,30,30,250,250,250)
    Outline("returning to my team and hitting the road again?",rX#(400),rY#(555),30,30,30,250,250,250)
   EndIf
   If negStage=0 And negTim>700 And negTim<1300
    Speak(1,3)
    Outline("You seem to have come a long way as a player, so",rX#(400),rY#(520),30,30,30,250,250,250)
    Outline("surely it's time to leave "+mapName$(gamTarget)+" behind now?",rX#(400),rY#(555),30,30,30,250,250,250)
   EndIf
  EndIf
  ;verdict
  If negStage=0 And negTim>1325 Then camFoc=2 
  If negStage=0 And negTim>1350 And negTim<1950
   If negVerdict=-1
    Speak(2,3)
    Outline("Count me in! It's about time i moved on with my life,",rX#(400),rY#(520),0,50,0,150,250,150)
    Outline("There's nothing for me in "+mapName$(gamTarget)+" anymore...",rX#(400),rY#(555),0,50,0,150,250,150)
   EndIf
   If negVerdict=0
    Speak(2,3)
    Outline("Sure, i'll join your team! You guys seem to be having",rX#(400),rY#(520),0,50,0,150,250,150)
    Outline("a lot of fun, and i'd love to be a part of it...",rX#(400),rY#(555),0,50,0,150,250,150)
   EndIf
   If negVerdict=1
    Speak(2,1)
    Outline("We've already talked about this enough for one day!",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("Go and find somebody else to join your circus act...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=2
    Speak(2,1)
    Outline("There's no room for me on your team!",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("Don't make promises you can't keep...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=3
    Speak(2,2)
    Outline("Sorry, but i'm needed in "+mapName$(gamTarget)+".",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("The team would fall apart without me!",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=4
    Speak(2,1)
    Outline("Is there anybody on this team that you HAVEN'T",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("approached?! I won't become just another number...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=10
    Speak(2,1)
    Outline("Sorry, but there's no way i can play on the",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("same team as that asshole, "+charName$(charEnemy(negChar))+"!",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=11
    Speak(2,3)
    Outline("Sorry, but i'd prefer to play on the same",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("team as my friend, "+charName$(charFriend(negChar))+"...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=12
    Speak(2,2)
    Outline("Sorry, but i don't think your team has anything to",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("offer me. I need to be surrounded by quality players...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=13
    Speak(2,1)
    Outline("You expect me to join you after THAT performance?!",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("Sorry, but i'm a winner. I haven't got time for losers...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=14
    Speak(2,1)
    Outline("Haha! I knew you'd come crawling back! You had",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("your chance to play with me and you blew it...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=15
    Speak(2,2)
    Outline("Sorry, but i'd be a fool to leave "+mapName$(gamTarget)+"!",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("The potential of this team is better than yours...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=16
    Speak(2,1)
    Outline("No, i can't play alongside a WOMAN!",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("I'd be the laughing stock of "+mapName$(gamTarget)+"...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=17
    Speak(2,1)
    Outline("No, i'm not joining your SEXIST regime!",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("I doubt you would know how to treat a woman...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=18
    Speak(2,1)
    Outline("No, i can't play alongside WHITE people!",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("I'd be the laughing stock of "+mapName$(gamTarget)+"...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=19
    Speak(2,1)
    Outline("No, i can't play alongside ASIAN people!",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("I'd be the laughing stock of "+mapName$(gamTarget)+"...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=20
    Speak(2,1)
    Outline("No, i can't play alongside BLACK people!",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("I'd be the laughing stock of "+mapName$(gamTarget)+"...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=21
    Speak(2,1)
    Outline("No, i'm not joining your RACIST regime!",rX#(400),rY#(520),50,0,0,250,150,150)
    If GetRace(negChar)=0 Then Outline("You just want me to be your token white player...",rX#(400),rY#(555),50,0,0,250,150,150)
    If GetRace(negChar)=1 Then Outline("You just want me to be your token asian player...",rX#(400),rY#(555),50,0,0,250,150,150)
    If GetRace(negChar)=2 Then Outline("You just want me to be your token black player...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=30
    Speak(2,1)
    Outline("No, i won't become a slave to YOUR regime!",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("I'd rather die than leave "+mapName$(gamTarget)+"...",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
   If negVerdict=31
    Speak(2,3)
    Outline("Sorry, but i'm perfectly happy in "+mapName$(gamTarget)+".",rX#(400),rY#(520),50,0,0,250,150,150)
    Outline("Feel free to come back here any time though!",rX#(400),rY#(555),50,0,0,250,150,150)
   EndIf
  EndIf
  ;next step
  If negStage=0 And negTim>1975 And negVerdict=<0 Then camFoc=1 
  If negStage=0 And negTim>2000 And negVerdict=<0 Then negStage=1 : keytim=30
  If negStage=0 And negTim>2000 And negVerdict>0 Then negStage=2 : negTim=651
  ;confirm
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    Trade(negChar,gamTeam)
    charVariable(negChar)=4 : charged=1
   EndIf
   Outline("Then it's settled! Just let me say goodbye to",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("the others and i'll be there for your next match...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;cancel
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0
    If charEyes(negChar)>1 Then charEyes(negChar)=charEyes(negChar)-1
    charged=1
   EndIf
   Outline("Hey, YOU'RE the one that approached ME!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Stop wasting my time with these mind games...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;2. DISMISS PLAYER (HOSTILE)
 If negTopic=2
  optionA$="Release "+charName$(negChar)+"..." : optionB$="Keep "+charName$(negChar)+"!"
  If negStage=0 And negTim>50 And negTim<650
   Speak(1,1)
   Outline("Listen, "+charName$(negChar)+", i'm not sure there's",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("a place for you on this team anymore...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(1,2)
   Outline("Don't you think it's time that you moved on?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Life's too short to stay the same forever!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=2 
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("If you don't want me anymore, i guess i don't have",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("a choice! Are you sure we can't work something out?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1975 Then camFoc=1 
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,1)
   If charged=0 
    Trade(negChar,gamTarget) : BecomeEnemies(gamChar,negChar,1)
    If charEyes(negChar)>1 Then charEyes(negChar)=charEyes(negChar)-1 
    charged=1
   EndIf
   Outline("Who wants to play for you anyway?! The next time",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("you see me, i'll be the star of "+mapName$(gamTarget)+"!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,3)
   Outline("I can stay? That's great! I'll leave some day,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("but "+mapName$(gamTarget)+" isn't the place for me...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;3. DISMISS PLAYER (AMICABLE)
 If negTopic=3
  optionA$="Release "+charName$(negChar)+"..." : optionB$="Keep "+charName$(negChar)+"!"
  If negStage=0 And negTim>50 And negTim<650
   Speak(1,2)
   Outline("Hey, "+charName$(negChar)+", have you ever been tempted",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("to start a new life for yourself in "+mapName$(gamTarget)+"?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(1,3)
   Outline("We came on this journey to see the world, so",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("don't feel you have to follow us around forever!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=2 
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,2)
   Outline("Yeah, i can see myself staying here for a while -",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("but are you sure you don't need me on the team?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1975 Then camFoc=1 
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 Then BecomeFriends(gamChar,negChar,1) : Trade(negChar,gamTarget) : charged=1
   Outline("OK, i guess i'll see you around - and the next time",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("we meet, it'll be on opposite sides of the field!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,3)
   Outline("Hey, i'm part of the team as long as you need me!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We can come back to "+mapName$(gamTarget)+" any time...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;4. NO ROOM TO DISMISS PLAYER
 If negTopic=4
  If negStage=0 And negTim>50 And negTim<650
   Speak(1,1)
   Outline("Listen, "+charName$(negChar)+", i'm not sure there's",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("a place for you on this team anymore...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(1,2)
   Outline("Don't you think it's time that you moved on?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Surely "+mapName$(gamTarget)+" has something to offer you?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=2 
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,1)
   If charged=0
    If charEyes(negChar)>1 Then charEyes(negChar)=charEyes(negChar)-1
    charged=1
   EndIf
   Outline("For your information, there's no room on their team!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You're stuck with me until we find somewhere else...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>2000 Then go=1
  charNegotiated(negChar)=1
 EndIf
 ;5. ACCEPT PLAYER (INSPIRED)
 If negTopic=5
  optionA$="Recruit "+charName$(negChar)+"!" : optionB$="Reject "+charName$(negChar)+"..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,3)
   Outline("Hey, "+charName$(gamChar)+", i'm really inspired by",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("this journey you're embarking on!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("It sounds like something i want to be a part of.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Could you find a place for me on the squad?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    Trade(negChar,gamTeam)
    charVariable(negChar)=4 : charged=1
   EndIf
   Outline("Thanks for letting me join the team! I can't",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("wait to sample life outside of "+mapName$(gamTarget)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    If charEyes(negChar)>1 Then charEyes(negChar)=charEyes(negChar)-1
    Trade(negChar,gamTeam)
    charVariable(negChar)=5 : charged=1
   EndIf
   Outline("Well, you can't stop me from following you!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'm coming whether you like it or not...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;6. ASK FOR RELEASE (POLITE)
 If negTopic=6
  optionA$="Release "+charName$(negChar)+"..." : optionB$="Keep "+charName$(negChar)+"!"
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,1)
   Outline("Listen, "+charName$(gamChar)+", i'm getting tired of",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("following you all over the world...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,2)
   Outline("Do you mind if i start a new life myself here in",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline(mapName$(gamTarget)+"? I need to go my own way for a while...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 Then BecomeFriends(gamChar,negChar,1) : Trade(negChar,gamTarget) : charged=1
   Outline("Great! I'm glad you agree it's time to move on.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("This should be the best thing for both of us...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    If charEyes(negChar)>1 Then charEyes(negChar)=charEyes(negChar)-1
    charged=1
   EndIf
   Outline("If it means that much to you, i suppose i can stay.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Just make sure you give me the respect i deserve!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;7. ACCEPT PLAYER (AFTER VICTORY)
 If negTopic=7
  optionA$="Recruit "+charName$(negChar)+"!" : optionB$="Reject "+charName$(negChar)+"..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,3)
   Outline("Hey, "+charName$(gamChar)+", i was really impressed",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("with the way you guys played out there!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,2)
   Outline("I've had enough of being a loser in "+mapName$(gamTarget)+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Could you make me a winner if i joined your team?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    Trade(negChar,gamTeam) 
    charVariable(negChar)=4 : charged=1
   EndIf
   Outline("That's great! You won't regret this, i promise!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Leaving "+mapName$(gamTarget)+" could be just the break i need...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    If charEyes(negChar)>1 Then charEyes(negChar)=charEyes(negChar)-1
    charged=1
   EndIf
   Outline("Well, i guess you're not the leader i was looking for",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("anyway! You'll never make it out of "+mapName$(gamTarget)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;8. DEMAND RELEASE (AFTER FAILURE)
 If negTopic=8
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,1)
   Outline("Hey, "+charName$(gamChar)+", i didn't come on this",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("journey to LOSE - i came to WIN!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,1)
   Outline("Since you're not capable of making that happen,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("i'm going to take my chances in "+mapName$(gamTarget)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(1,1)
   Outline("You can't win every match, "+charName$(negChar)+".",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You'll discover that when you play AGAINST us!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>2000 Then go=1
  If charged=0 Then Trade(negChar,gamTarget) : BecomeEnemies(gamChar,negChar,1) : charged=1
  charNegotiated(negChar)=1
 EndIf
 ;9. DEMAND RELEASE (POLITE)
 If negTopic=9
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,2)
   Outline("Listen, "+charName$(gamChar)+", after giving it a lot",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("of thought, i've decided to leave the team...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("What you're doing is great, but it's tiring too!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I need to take time out and do my own thing...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,2)
   Outline("And don't try to talk me out of it! This isn't",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("a 'request' - this is me telling you the score...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1975 Then camFoc=1
  If negStage=0 And negTim>2000 And negTim<2600
   Speak(1,3)
   Outline("Well, i guess there's nothing left to say - except",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("thanks for playing and good luck in "+mapName$(gamTarget)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>2650 Then go=1
  If charged=0 Then BecomeFriends(gamChar,negChar,1) : Trade(negChar,gamTarget) : charged=1
  charNegotiated(negChar)=1
 EndIf 
 ;10. ACCEPT PLAYER (AFTER FAILURE)
 If negTopic=10
  optionA$="Recruit "+charName$(negChar)+"!" : optionB$="Reject "+charName$(negChar)+"..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,3)
   Outline("Hey, "+charName$(gamChar)+", don't feel bad about losing",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("out there! You guys played with a lot of heart...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,2)
   Outline("You had your problems, but i see a lot of potential.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("All you need is somebody to give you inspiration!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,3)
   Outline("I'd be more than happy to help? Let me join you,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and i'll turn you into the team that won today!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1975 Then camFoc=1 
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    Trade(negChar,gamTeam)
    charVariable(negChar)=4 : charged=1
   EndIf
   Outline("Excellent! I'm glad you're receptive to change!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("A new face on the squad is exactly what you need...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    If charEyes(negChar)>1 Then charEyes(negChar)=charEyes(negChar)-1
    charged=1
   EndIf
   Outline("Hey, i was only trying to help! It's not as if",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("i would be getting anything out of the deal...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;11. RECRUIT PLAYER'S FRIEND
 If negTopic=11
  optionA$="Recruit "+charName$(charFriend(negChar))+"!" : optionB$="Reject "+charName$(charFriend(negChar))+"..."
  g=GetGender(charFriend(negChar))
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,3)
   Outline("Hey, "+charName$(gamChar)+", i've been getting on really well",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("with "+charName$(charFriend(negChar))+" since we came to "+mapName$(gamTarget)+"!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("I'm sure "+Lower$(He$(g))+" would be a great asset to our campaign!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Do you think we can find a place for "+Him$(g)+" on the team?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    Trade(charFriend(negChar),gamTeam)
    charVariable(charFriend(negChar))=4 : charged=1 
   EndIf
   Outline("Thanks! It'll be great to play alongside "+charName$(charFriend(negChar))+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'm sure you'll appreciate having "+Him$(g)+" on the team too...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    Trade(negChar,gamTarget)
    BecomeEnemies(gamChar,negChar,1)
    charged=1
   EndIf
   Outline("Fine! If i can't play with "+charName$(charFriend(negChar))+" on your team,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("i'll just have to join "+Him$(g)+" here in "+mapName$(gamTarget)+"!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;12. RELEASE PLAYER'S ENEMY
 If negTopic=12
  optionA$="Release "+charName$(charEnemy(negChar))+"..." : optionB$="Keep "+charName$(charEnemy(negChar))+"!"
  g=GetGender(charEnemy(negChar))
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,1)
   Outline("Hey, "+charName$(gamChar)+", i'm sick of having to play",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("on the same team as that asshole, "+charName$(charEnemy(negChar))+"!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,1)
   Outline("What does "+Lower$(He$(g))+" actually bring to the team anyway?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Can't we just dump "+Him$(g)+" here in "+mapName$(gamTarget)+"?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,1)
   If charged=0 
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    Trade(charEnemy(negChar),gamTarget)
    charged=1
   EndIf
   Outline("Excellent! "+charName$(charEnemy(negChar))+" has been holding us back",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("for too long! We'll be better off without "+Him$(g)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    Trade(negChar,gamTarget)
    charged=1
   EndIf
   Outline("Fine! If "+charName$(charEnemy(negChar))+" stays then i go!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Good luck getting anywhere with that loser...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;13. CHANGE KIT DESIGN
 If negTopic=13
  optionA$="Yes, change kit!" : optionB$="No, take it off..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,3)
   Outline("Hey, "+charName$(gamChar)+", what do you think of this",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("kit that i'm wearing? I think it looks great!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("Can we roll it out across the whole squad?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I've got enough shirts for everybody!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    For count=1 To squadSize(gamTeam)
     charKitPreset(squadRoster(gamTeam,count))=charKitPreset(negChar)
    Next
    gamVariable=1 : charged=1
   EndIf
   Outline("Finally, we have a kit that we can wear with pride!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("From now on, we really will be 'winning in style'...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If charged=0
   If charEyes(negChar)=<2 And squadSize(gamTarget)<optTeamLim Then angry=1 Else angry=0
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1 And angry=0
   Speak(2,2)
   If charged=0 
    If charEyes(negChar)>1 Then charEyes(negChar)=charEyes(negChar)-1
    charKitPreset(negChar)=charOldKitPreset(negChar)
    charged=1
   EndIf
   Outline("That's disappointing - but as long as we're a",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("team, i don't suppose it matters what we wear...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;extremely negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1 And angry=1
   Speak(2,1)
   If charged=0 
    ;For count=1 To squadSize(gamTarget)
     ;charKitPreset(squadRoster(gamTarget,count))=charKitPreset(negChar)
    ;Next
    Trade(negChar,gamTarget)
    BecomeEnemies(gamChar,negChar,1)
    charged=1
   EndIf
   Outline("I can't play for a team as out-of-touch as yours!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Perhaps "+mapName$(gamTarget)+" will appreciate my style...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;14. CHANGE KIT STYLE
 If negTopic=14
  optionA$="Yes, change costume!" : optionB$="No, take it off..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,3)
   Outline("Hey, "+charName$(gamChar)+", what do you think of the",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("changes i've made to my outfit?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("Do you mind if i start dressing this way for matches?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("It'll make me feel much more comfortable out there!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    charVariable(negChar)=1 : charged=1
   EndIf
   Outline("Great! I'm glad you like it as much as i do!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'll be the most stylish player on the pitch...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If charged=0
   If charEyes(negChar)=<2 And squadSize(gamTarget)<optTeamLim Then angry=1 Else angry=0
  EndIf
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1 And angry=0
   Speak(2,2)
   If charged=0 
    If charEyes(negChar)>1 Then charEyes(negChar)=charEyes(negChar)-1
    charKitStyle(negChar)=charOldKitStyle(negChar)
    charLegs(negChar)=charOldLegs(negChar)
    charged=1
   EndIf
   Outline("That's disappointing, but i guess the team comes first.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("If you don't think it's suitable, then i won't wear it...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;extremely negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1 And angry=1
   Speak(2,1)
   If charged=0 
    For count=1 To squadSize(gamTarget)
     charKitPreset(squadRoster(gamTarget,count))=charKitPreset(negChar)
    Next
    Trade(negChar,gamTarget)
    BecomeEnemies(gamChar,negChar,1)
    charged=1
   EndIf
   Outline("I can't play for a team as out-of-touch as yours!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Perhaps "+mapName$(gamTarget)+" will appreciate my style...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;15. LOST WEIGHT
 If negTopic=15
  optionA$="Yes, build power!" : optionB$="No, don't worry..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,3)
   Outline("Hey, "+charName$(gamChar)+", have you noticed that",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("i've lost weight? I feel better than ever!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,2)
   Outline("The only problem is that i've lost a little power.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Shall i hit the gym and start building it back?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 Then charTrainCourse(negChar)=1 : charTrainLevel(negChar)=2 : charged=1
   Outline("No problem! Once i've regained my strength,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("i'll be able to make the most of my new skills...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,2)
   Outline("Well, you can't say that i didn't warn you!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Don't complain if my playing style changes...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
 EndIf
 ;16. GAINED WEIGHT
 If negTopic=16
  optionA$="Yes, hit the gym!" : optionB$="No, don't worry..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,1)
   Outline("Listen, "+charName$(gamChar)+", it can't have escaped your",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("attention that i've put on a little weight?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,2)
   Outline("I may be more powerful, but i'm also getting sluggish!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Do you think i should start training to get back in shape?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 Then charTrainCourse(negChar)=6 : charTrainLevel(negChar)=2 : charged=1
   Outline("No problem! Once i've regained my fitness,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("we'll both be happier with my performances...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,2)
   Outline("Well, you can't say that i didn't warn you!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Don't complain if my playing style changes...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
 EndIf
 ;17. CHANGE FORMATION
 If negTopic=17
  optionA$="Yes, change formation!" : optionB$="No, forget it..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,2)
   Outline("Hey, "+charName$(gamChar)+", i'm not sure that this",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("team is playing to the best of its ability...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("Why don't we adopt a '"+formName$(negVariable)+"' formation?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("It'll invigorate us and intimidate the opposition!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    GenerateFormation(gamTeam,negVariable) 
    gamVariable=2 : charged=1
   EndIf
   Outline("Good, i'm glad that you can take a little advice!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("This new formation will make us better than ever...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0
    If charEyes(negChar)>1 Then charEyes(negChar)=charEyes(negChar)-1
    charged=1
   EndIf
   Outline("So we're stuck with the '"+formName$(squadFormation(gamTeam,1))+"' formation?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Any tactic is better than being predictable...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
 EndIf
 ;18. SWITCH POSITIONS
 If negTopic=18
  optionA$="Yes, switch positions!" : optionB$="No, play your role..."
  g=GetGender(negVariable)
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,2)
   Outline("Hey, "+charName$(gamChar)+", i'm not sure that this",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("team is playing to the best of its ability...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("I know i'd play better in "+charName$(negVariable)+"'s position!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Can you arrange for me to swap places with "+Him$(g)+"?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    If charEyes(negVariable)>1 Then charEyes(negVariable)=charEyes(negVariable)-1
    sourcePos=FindPosition(negChar)
    targetPos=FindPosition(negVariable)
    squadRoster(gamTeam,sourcePos)=negVariable
    squadRoster(gamTeam,targetPos)=negChar
    charVariable(negChar)=2 : charged=1
   EndIf
   Outline("Thanks! I've got nothing against "+charName$(negVariable)+",",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("but i'm sure this is the best thing for the team...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    Trade(negChar,gamTarget)
    BecomeEnemies(gamChar,negChar,1)
    charged=1
   EndIf
   Outline("So you think "+charName$(negVariable)+" is better than me?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Perhaps "+mapName$(gamTarget)+" will appreciate my talents...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;19. FEELING ILL
 If negTopic=19
  optionA$="Yes, take a break..." : optionB$="No, get to work!"
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,1)
   Outline("Sorry, "+charName$(gamChar)+", but i feel terrible today!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("All this travelling has taken its toll...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("Do you mind if i sit out the next couple of games?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'm no use to the team in this state anyway...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    sourcePos=FindPosition(negChar)
    targetPos=FindPosition(negVariable)
    squadRoster(gamTeam,sourcePos)=negVariable
    squadRoster(gamTeam,targetPos)=negChar
    charVariable(negChar)=2 : charged=1
   EndIf
   Outline("Thanks! I'm sorry if this ruins your plans,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("but i couldn't play if my life depended on it...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    If charEyes(negChar)>1 Then charEyes(negChar)=charEyes(negChar)-1
    charged=1
   EndIf
   Outline("Hey, i'm dying over here! How much worse does",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("it have to get before you take me seriously?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charHealth(negChar)=0 : charInjured(negChar)=1
 EndIf 
 ;20. FEELING GOOD
 If negTopic=20
  optionA$="Yes, promise a place!" : optionB$="No, take it easy..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,3)
   Outline("Hey, "+charName$(gamChar)+", i feel great today!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I guess i just needed a little rest...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("So do you think i can join the team again?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("There's no need for me to be on the bench!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    sourcePos=FindPosition(negChar)
    targetPos=FindPosition(negVariable)
    squadRoster(gamTeam,sourcePos)=negVariable
    squadRoster(gamTeam,targetPos)=negChar
    charVariable(negChar)=2 : charged=1
   EndIf
   Outline("Great! I can't wait to get back out there!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'm feeling sharper than ever before...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    Trade(negChar,gamTarget)
    BecomeEnemies(gamChar,negChar,1)
    charged=1
   EndIf
   Outline("What does it take to get into your team?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Perhaps "+mapName$(gamTarget)+" can find a role for me...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charHealth(negChar)=100 : charInjured(negChar)=0
  charNegotiated(negChar)=1
 EndIf 
 ;21. NEXT MOVE SUGGESTION
 If negTopic=21
  optionA$="Yes, aim for "+mapName$(negVariable)+"!" : optionB$="No, toe the line..."
  g=GetGender(negVariable)
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,1)
   Outline("Hey, "+charName$(gamChar)+", why do we only ever go to",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("the countries that YOU want to visit?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,2)
   Outline("I've got my own ideas about where we should go!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Can we travel to "+mapName$(negVariable)+" from "+mapName$(gamTarget)+"?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    gamBlocked(negVariable)=0 : gamVariable=100+negVariable
    charged=1
   EndIf
   Outline("I'm glad you remembered this is a TEAM effort!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("We should have a lot of fun in "+mapName$(negVariable)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    If squadSize(negVariable)<optTeamLim 
     Trade(negChar,negVariable)
    Else
     Trade(negChar,gamTarget)
    EndIf
    BecomeEnemies(gamChar,negChar,1)
    charged=1
   EndIf
   Outline("Fine! If you won't take us to "+mapName$(negVariable)+",",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("i'll leave you to it and make my own way there...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;22. ACCEPT PLAYER (DEFECTION)
 If negTopic=22
  optionA$="Recruit "+charName$(negChar)+"!" : optionB$="Reject "+charName$(negChar)+"..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,3)
   Outline(charName$(gamChar)+", am i relieved to see you!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Life has become unbearable in "+mapName$(gamTarget)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("I don't want to play for "+charName$(gamHost)+"'s team!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Please let me join you so that i can get out?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    Trade(negChar,gamTeam) : BecomeEnemies(negChar,gamHost,1)
    charVariable(negChar)=4 : charged=1
   EndIf
   Outline("Thanks, you just saved my life! "+charName$(gamHost),rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("won't be happy, but you'll win with my help...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 Then BecomeEnemies(negChar,gamChar,1) : charged=1
   Outline("You're leaving me here to rot?! I could've helped",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("you win, but now i'll make sure you LOSE!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;23. ASK TO DEFECT BEFORE MATCH
 If negTopic=23
  optionA$="Release "+charName$(negChar)+"..." : optionB$="Keep "+charName$(negChar)+"!"
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,1)
   Outline("Listen, "+charName$(gamChar)+", i didn't come on this",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("journey to crucify defenseless teams!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,2)
   Outline("Let me defect to "+mapName$(gamTarget)+" and i'll even up",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("the sides? Then the sport will be the winner!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 Then BecomeFriends(gamChar,negChar,1) : Trade(negChar,gamTarget) : charged=1
   Outline("Alright, i guess i'll see you out on the field?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("It should be interesting to play AGAINST you!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    If charEyes(negChar)>1 Then charEyes(negChar)=charEyes(negChar)-1
    charged=1
   EndIf
   Outline("If it means that much to you, i suppose i can stay.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'll take no pleasure in defeating this team though!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;24. MAD AT NOT BEING USED
 If negTopic=24
  optionA$="Yes, promise a place!" : optionB$="No, play your role..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,1)
   Outline("Hey, "+charName$(gamChar)+", what's the point in having",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("me on the team if i'm not allowed to play?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,1)
   Outline("I didn't come on this journey to sit on the bench!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Either put me on the team or i'll leave it for good...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,2)
   If charged=0
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    sourcePos=FindPosition(negChar)
    targetPos=FindPosition(negVariable)
    squadRoster(gamTeam,sourcePos)=negVariable
    squadRoster(gamTeam,targetPos)=negChar
    charVariable(negChar)=2 : charged=1
   EndIf
   Outline("At last! Sorry i had to strongarm you, but",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("the situation was getting beyond a joke...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    Trade(negChar,gamTarget)
    BecomeEnemies(gamChar,negChar,1)
    charged=1
   EndIf
   Outline("You think i'm bluffing?! I've got no reason to stay",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("around here! Leaving your team would be a promotion...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;25. TERRITORY NEGLECTED
 If negTopic=25
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,1)
   Outline("Hey, "+charName$(gamChar)+", stop gallivanting in",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline(mapName$(gamTarget)+" and come back to "+mapName$(negVariable)+"!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,1)
   Outline("You can't just take over a territory and neglect it!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("The people of "+mapName$(negVariable)+" demand a rematch...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,1)
   Outline("Since you don't care about it, we've taken it back!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("If you don't like that, you know where to find us...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1975 Then camFoc=1
  If negStage=0 And negTim>2000 And negTim<2600
   Speak(1,1)
   Outline("We can't be everywhere at once! But if it means that",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("much to the people, we'll remind them who's the best...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>2650 Then gamConquest(negVariable)=-1 : go=1
 EndIf
 ;26. INTRO RESPONSE
 If negTopic=26
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,3)
   Outline("That was fun, "+charName$(gamChar)+", but we really",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("should be getting back to school now!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then camFoc=1
  If negStage=0 And negTim>700 And negTim<1300
   Speak(1,1)
   Outline("Are you kidding?! Everything they said was true.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("The school of LIFE is where we belong now!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(1,3)
   Outline("How would you like to spend the rest of your life playing",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("matches like that? That's what i call a real 'education'!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1975 Then camFoc=1
  If negStage=0 And negTim>2000 And negTim<2600
   Speak(1,3)
   Outline("Let's take this thing on the road, "+charName$(negChar)+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'll show you what this sport is really about...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>2625 Then camFoc=2
  If negStage=0 And negTim>2650 And negTim<3250
   Speak(2,3)
   Outline("Alright, let's gather the others and never look back!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("But shouldn't we leave a note for the teachers first?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>3275 Then camFoc=1
  If negStage=0 And negTim>3300 And negTim<3900
   Speak(1,3)
   Outline("Haha! There's not a notepad in the world big enough",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("to write down the story that's about to unfold...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>3950 Then go=1
 EndIf 
 ;27. MAD AT BEING SUBSTITUTED
 If negTopic=27
  optionA$="Yes, promise a place!" : optionB$="No, play your role..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,1)
   Outline("Hey, "+charName$(gamChar)+", i came on this journey",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("to play FULL-TIME - not PART-TIME!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,1)
   Outline("If you feel the need to substitute me, i might",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("as well not play at all! So what's it to be?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,1)
   If charged=0
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    sourcePos=FindPosition(negChar)
    targetPos=FindPosition(negVariable)
    squadRoster(gamTeam,sourcePos)=negVariable
    squadRoster(gamTeam,targetPos)=negChar
    charVariable(negChar)=2 : charged=1
   EndIf
   Outline("Good! Now let's never speak of it again.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I should be able to shine from start to finish...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    Trade(negChar,gamTarget)
    BecomeEnemies(gamChar,negChar,1)
    charged=1
   EndIf
   Outline("You think i'm bluffing?! I don't have to take this!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'm sure "+mapName$(gamTarget)+" will appreciate my talents...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;28. PRE-MATCH REFRESHMENTS
 If negTopic=28
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,2)
   Outline("Hey, "+charName$(gamChar)+", everybody in "+mapName$(gamTarget),rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("wants to see our teams play at their best...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("Feel free to relax and enjoy some refreshments,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and then we'll all take part in a good game!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(1,3)
   Outline("Thanks, "+charName$(negChar)+", that's very gracious of you.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You might regret it when we hit the field though!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>2000 Then go=1
  If charged=0
   BecomeFriends(gamChar,negChar,1)
   For count=1 To optTeamLim
    charHealth(squadRoster(gamTeam,count))=100
    charHealth(squadRoster(gamTarget,count))=100
   Next 
   charged=1
  EndIf
 EndIf
 ;29. POST-MATCH REFRESHMENTS
 If negTopic=29
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,2)
   Outline("Hey, "+charName$(gamChar)+", i think it's safe to say",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("that both teams put their all into that match!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("As a gesture of goodwill, we'd be happy to put you",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("up for the night and offer you some refreshments?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(1,3)
   Outline("Thanks, "+charName$(negChar)+", it'll be good to recharge.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Our next opponents won't appreciate it though!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>2000 Then go=1
  If charged=0
   BecomeFriends(gamChar,negChar,1)
   For count=1 To optTeamLim
    charHealth(squadRoster(gamTeam,count))=100
    charHealth(squadRoster(gamTarget,count))=100
   Next 
   charged=1
  EndIf
 EndIf
 ;30. COMPLAIN ABOUT FULL SQUAD
 If negTopic=30
  optionA$="Yes, promise a place!" : optionB$="No, play your role..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,1)
   Outline("Hey, "+charName$(gamChar)+", don't you think the",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("squad is getting a little overcrowded?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,1)
   Outline("I'm not sure there's a place for me anymore!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Can you guarantee that i'll get to play?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    sourcePos=FindPosition(negChar)
    targetPos=FindPosition(negVariable)
    squadRoster(gamTeam,sourcePos)=negVariable
    squadRoster(gamTeam,targetPos)=negChar
    charVariable(negChar)=2 : charged=1
   EndIf
   Outline("Thank God for that! As long as i'm the star of the",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("show, i don't care how many people surround me...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    Trade(negChar,gamTarget)
    BecomeEnemies(gamChar,negChar,1)
    charged=1
   EndIf
   Outline("Then count me out! Anything is better than this!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("It's more like a travelling circus than a team...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;31. FORCED RETIREMENT REACTION
 If negTopic=31
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,1)
   Outline("It's all over! You didn't live up to the hype,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("but you should at least live up to your word?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then camFoc=1
  If negStage=0 And negTim>700 And negTim<1300
   Speak(1,1)
   Outline("Don't worry, "+charName$(negChar)+"! I don't want to",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("play in a world where i've been defeated...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(1,1)
   Outline("You were right all along. This was a futile",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("campaign, and i'm sorry i ever embarked on it!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1975 Then camFoc=2
  If negStage=0 And negTim>2000 And negTim<2600
   Speak(2,3)
   Outline("Don't be too hard on yourself, "+charName$(negChar)+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Maybe your dream wil come true in another life?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>2650 Then EndCampaign() : go=1
 EndIf
 ;32. ENDING AFTERMATH (VICTORY)
 If negTopic=32
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,3)
   Outline("Congratulations, "+charName$(gamChar)+" - you did it!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("You took on the entire world and won?!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then camFoc=1
  If negStage=0 And negTim>700 And negTim<1300
   Speak(1,3)
   Outline("Thanks, "+charName$(negChar)+", but we all won out there!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("What took place on the pitch was just a formality...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(1,3)
   Outline("I won the minute i stepped into the outside world,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and the world won when it finally came together!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1975 Then camFoc=2
  If negStage=0 And negTim>2000 And negTim<2600
   Speak(2,2)
   Outline("We get the message, "+charName$(negChar)+"! But what's",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("next? That's what everybody wants to know...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>2625 Then camFoc=1
  If negStage=0 And negTim>2650 And negTim<3250
   Speak(1,3)
   Outline("Everybody else is next! This was just a blueprint.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("There are thousands of stories waiting to unfold...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>3300 Then EndCampaign() : go=1
 EndIf
 ;33. ENDING AFTERMATH (LOSS)
 If negTopic=33
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,3)
   Outline("Sorry, "+charName$(gamChar)+", but you finally lost!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I guess the whole world was too much for you?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then camFoc=1
  If negStage=0 And negTim>700 And negTim<1300
   Speak(1,2)
   Outline("Do you really believe that i could ever lose?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I won the minute i stepped out onto the field!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(1,3)
   Outline("All i wanted to do was see the outside world,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("and then see it succeed as one almighty team!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1975 Then camFoc=2
  If negStage=0 And negTim>2000 And negTim<2600
   Speak(2,2)
   Outline("You definitely got to see that! But what's",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("next? That's what everybody wants to know...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>2625 Then camFoc=1
  If negStage=0 And negTim>2650 And negTim<3250
   Speak(1,3)
   Outline("Everybody else is next! This was just a blueprint.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("There are thousands of stories waiting to unfold...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>3300 Then EndCampaign() : go=1
 EndIf
 ;34. LEADERSHIP AFTERMATH (VICTORY)
 If negTopic=34
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,3)
   Outline("I'm sorry i ever doubted you, "+charName$(gamChar)+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I underestimated how much this means to you...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then camFoc=1
  If negStage=0 And negTim>700 And negTim<1300
   Speak(1,2)
   Outline("Don't worry about it, "+charName$(negChar)+"!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Just fall in line and help us move forward...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 Then go=1
 EndIf
 ;35. LEADERSHIP AFTERMATH (FAILURE)
 If negTopic=35
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,1)
   Outline("It's all over! You didn't live up to the hype,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("but you should at least live up to your word?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>675 Then camFoc=1
  If negStage=0 And negTim>700 And negTim<1300
   Speak(1,1)
   Outline("Don't worry, "+charName$(negChar)+"! I don't want to",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("manage a team that doesn't have faith in me...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(1,2)
   Outline("You proved you're a better player, so go and be a",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("better leader. My story has come to an end...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>2000 Then EndCampaign() : go=1
 EndIf
 ;36. TIRED OF TRAINING
 If negTopic=36
  optionA$="Yes, stop training..." : optionB$="No, get to work!"
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,1)
   Outline("Hey, "+charName$(gamChar)+", why do i have to train?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("It's an insult to my playing ability!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,2)
   Outline("Do you mind if we put it on hold for a while?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'd rather leave than become something i'm not...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf 
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0
    If charEyes(negChar)<3 Then charEyes(negChar)=charEyes(negChar)+1
    charTrainCourse(negChar)=0 : charTrainLevel(negChar)=0
    charVariable(negChar)=3 : charged=1
   EndIf
   Outline("Thanks! I'm glad to be free of those shackles!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I was beginning to think you didn't rate me...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   If charged=0 
    Trade(negChar,gamTarget)
    BecomeEnemies(gamChar,negChar,1)
    charged=1
   EndIf
   Outline("Then it's settled! I'm not changing for anybody!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Perhaps "+mapName$(gamTarget)+" will show me more respect...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  charNegotiated(negChar)=1
 EndIf
 ;37. CHANGE TO SPECIFIC CONTROL
 If negTopic=37
  optionA$="Yes, control specific!" : optionB$="No, retain team..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,2)
   Outline("Hey, "+charName$(gamChar)+", why do you feel the",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("need to control everybody on the pitch?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("If you set people free to do their own thing,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("they might just surprise you! Why not try it?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 Then optTeamControl=1 : charged=1
   Outline("That's very brave of you! I hope you'll find that",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("it's even more fun being a cog in the machine...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,2)
   Outline("Whatever you're comfortable with! I was just",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("reminding you that there are other options...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
 EndIf
 ;38. CHANGE TO TOTAL CONTROL
 If negTopic=38
  optionA$="Yes, control team!" : optionB$="No, remain specific..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,2)
   Outline("Hey, "+charName$(gamChar)+", why do you only ever",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("assume control of just one player?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("If you take hold of the entire team, your tactics",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("might have a bigger impact! Why not give it a try?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 Then optTeamControl=0 : charged=1
   Outline("I'm glad you're open to new ideas! I'm sure",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("you'll have much more success this way...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,2)
   Outline("Whatever you're comfortable with! I was just",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("reminding you that there are other options...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
 EndIf
 ;39. RAISE DIFFICULTY
 If negTopic=39
  optionA$="Yes, raise difficulty!" : optionB$="No, stay the same..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,2)
   Outline("Hey, "+charName$(gamChar)+", we crucified that team!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("I'm not sure we're playing at the right level...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("Why not encourage our opponents to play harder",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("so that it's more of a challenge for our team?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1325 Then camFoc=1 
  If negStage=0 And negTim>1350 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 Then optLevel=optLevel+1 : charged=1
   Outline("That's very brave of you! Fortunately, resistance",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("builds strength - so we'll eventually benefit too...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,2)
   Outline("Alright, i was just reminding you to push forward.",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("A road without obstacles doesn't lead anywhere...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
 EndIf
 ;40. INVITATION TO NEW TERRITORY
 If negTopic=40
  optionA$="Yes, go to "+mapName$(negVariable)+"!" : optionB$="No, stay in "+mapName$(gamTarget)+"..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,2)
   Outline("Hey, "+charName$(gamChar)+", how come you haven't",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("taken your campaign to "+mapName$(negVariable)+" yet?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("We're a proud sporting nation too, and would love",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("to see your style of play in our part of the world!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,3)
   Outline("It'd be a breath of fresh air for you too,",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("so why don't you let us take you over there?",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1975 Then camFoc=1 
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 
    gamTarget=negVariable : gamSource=negVariable
    BecomeFriends(gamChar,negChar,1)
    For count=1 To optTeamLim
     charHealth(squadRoster(gamTeam,count))=100
    Next 
    charged=1
   EndIf
   Outline("Wonderful! We'll fly you over and offer refreshments",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("so that you can resume your campaign in style...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   Outline("So "+mapName$(negVariable)+" isn't good enough for you?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Fine! We'll leave you to rot in "+mapName$(gamTarget)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
 EndIf
 ;41. INVITATION TO NEGLECTED TERRITORY
 If negTopic=41
  optionA$="Yes, go to "+mapName$(negVariable)+"!" : optionB$="No, stay in "+mapName$(gamTarget)+"..."
  If negStage=0 And negTim>50 And negTim<650
   Speak(2,2)
   Outline("Hey, "+charName$(gamChar)+", stop gallivanting in",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline(mapName$(gamTarget)+" and come back to "+mapName$(negVariable)+"!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>700 And negTim<1300
   Speak(2,3)
   Outline("It's been too long since we last played you!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Our fans are anxious to see how you're doing...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1350 And negTim<1950
   Speak(2,3)
   Outline("Why don't you come back to the area with me?",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("A change of scenery might do you some good!",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  If negStage=0 And negTim>1975 Then camFoc=1 
  If negStage=0 And negTim>2000 Then negStage=1 : keytim=30
  ;positive response
  If negStage=2 And negTim>25 Then camFoc=2
  If negStage=2 And negTim>50 And negTim<650 And negResponse=1
   Speak(2,3)
   If charged=0 
    gamTarget=negVariable : gamSource=negVariable
    BecomeFriends(gamChar,negChar,1)
    For count=1 To optTeamLim
     charHealth(squadRoster(gamTeam,count))=100
    Next 
    charged=1
   EndIf
   Outline("Great! We'll fly you over and offer refreshments",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("so that you can resume your campaign in style...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
  ;negative response
  If negStage=2 And negTim>50 And negTim<650 And negResponse=-1
   Speak(2,1)
   Outline("So "+mapName$(negVariable)+" isn't good enough for you?!",rX#(400),rY#(520),30,30,30,250,250,250)
   Outline("Fine! We'll leave you to rot in "+mapName$(gamTarget)+"...",rX#(400),rY#(555),30,30,30,250,250,250)
  EndIf
 EndIf
 ;--------- OPTION BOX ------------
 If negStage=1 And negResponse=0
  If foc=1 Then mood=3 Else mood=1
  If (negTopic=>2 And negTopic=<3) Or negTopic=12 Or negTopic=23
   If foc=1 Then mood=1 Else mood=3
  EndIf
  Speak(1,mood)
  DrawImage gLogo(3),rX#(60),rY#(540)
  DrawOption(1,rX#(400),rY#(517),optionA$,"")
  DrawOption(2,rX#(400),rY#(562),optionB$,"")
  ;stat reminder
  char=negChar
  If negTopic=11 Then char=charFriend(negChar)
  If negTopic=12 Then char=charEnemy(negChar)
  DrawOption(-1,rX#(620),rY#(540),charName$(char),"")
  DrawProfile(char,rX#(620),rY#(540),1)
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9
 ;mask shaky start
 If gotim=<0 Then Loader("Please Wait","Meeting "+charName$(negChar))

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;restore sound
FreeTimer timer
If ChannelPlaying(chAtmos) Then StopChannel chAtmos
If sAtmos>0 Then FreeSound sAtmos
ChannelVolume chTheme,1.0
;free entities
FreeEntity world
FreeEntity cam
FreeEntity camPivot
FreeEntity light
FreeEntity lightPivot
FreeEntity dummy
FreeEntity ball
;remove characters
For cyc=1 To no_plays
 FreeEntity p(cyc)
 FreeEntity pShadow(cyc)
Next
;proceed
screen=17
If gamChar=0 Then screen=20
End Function

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;PREPARE TO SPEAK
Function Speak(cyc,expression) ;-1=character default, 0=maintain previous
 ;set camera on character
 camFoc=cyc : camType=99
 ;change expression
 pSpeaking(cyc)=1
 If expression>0 Then pEyes(cyc)=expression
 If expression=-1 Then pEyes(cyc)=charEyes(pChar(cyc))
 ;subtitle background
 If optSubtitles>0
  Color 0,0,0
  Rect rX#(0),rY#(480),rX#(800),rY#(600),1
 EndIf
End Function

;GET RECRUITMENT VERDICT
Function GetVerdict(char)
 verdict=Rnd(-1,0)
 ;URGENT OBJECTIONS
 ;already talked
 If verdict=<0 And charNegotiated(char)>0 Then verdict=1
 ;resent mass recruitment
 attempts=0
 For count=1 To squadSize(gamTarget)
  If charNegotiated(squadRoster(gamTarget,count))>0 Then attempts=attempts+1
 Next
 If verdict=<0 And attempts>3 Then verdict=4
 ;can't join full squad
 If verdict=<0 And squadSize(gamTeam)=>optTeamLim Then verdict=2
 ;can't leave small squad
 If verdict=<0 And squadSize(charSquad(char))=<5 Then verdict=3
 ;PERSONAL OBJECTIONS
 ;uninspired by loss
 randy=Rnd(0,2)
 If randy=0 And verdict=<0 And gamConquest(gamTarget)=<0 Then verdict=13
 ;reluctant to rejoin
 randy=Rnd(0,2)
 If randy=0 And verdict=<0 And gamRecruit(char)>0 Then verdict=14
 ;reluctant to join enemy
 enemy=0
 For count=1 To squadSize(gamTeam)
  If squadRoster(gamTeam,count)=charEnemy(char) And charEnemy(char)<>gamChar Then enemy=1
 Next
 If verdict=<0 And enemy=1 Then verdict=10
 ;reluctant to leave friend
 friend=0
 For count=1 To squadSize(charSquad(char))
  If squadRoster(charSquad(char),count)=charFriend(char) Then friend=1
 Next
 If verdict=<0 And friend=1 Then verdict=11
 ;prejudice
 randy=Rnd(0,2)
 If verdict=<0 And randy=0 And FindMinority(gamTeam,-1)>0 And FindMinority(gamTarget,-1)=0 Then verdict=16 ;victim of sexism
 If verdict=<0 And randy=0 And GetGender(char)=1 And FindMinority(gamTeam,-1)=0 Then verdict=17 ;accused of sexism
 randy=Rnd(0,4)
 If verdict=<0 And randy=0 And FindMinority(gamTeam,0)>0 And FindMinority(gamTarget,0)=0 Then verdict=18 ;victim of anti-white racism
 If verdict=<0 And randy=1 And FindMinority(gamTeam,1)>0 And FindMinority(gamTarget,1)=0 Then verdict=19 ;victim of anti-asian racism
 If verdict=<0 And randy=2 And FindMinority(gamTeam,2)>0 And FindMinority(gamTarget,2)=0 Then verdict=20 ;victim of anti-black racism
 randy=Rnd(0,4)
 If verdict=<0 And GetRace(char)=randy And FindMinority(gamTeam,GetRace(char))=0 Then verdict=21 ;accused of racism
 ;too talented
 If verdict=<0
  randy=Rnd(0,2)
  If randy=0 And CharValue(char)>TeamValue(gamTeam,0) Then verdict=12
  If randy=<1 And CharValue(char)>TeamValue(gamTeam,0)+5 Then verdict=12
  If CharValue(char)>TeamValue(gamTeam,0)+10 Then verdict=12
 EndIf
 ;current team is better
 randy=Rnd(0,1)
 If verdict=<0 And randy=0 And TeamValue(gamTeam,0)<TeamValue(gamTarget,0) Then verdict=15
 ;random refusals
 randy=Rnd(0,5)
 If verdict=<0 And (randy=0 Or charEnemy(char)=gamChar) And charEyes(char)=<2 Then verdict=30 ;hostile
 If verdict=<0 And randy=1 And charEyes(char)=>2 Then verdict=31 ;polite
 Return verdict
End Function