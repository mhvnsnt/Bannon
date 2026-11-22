;//////////////////////////////////////////////////////////////////////////////
;--------------------------- POPSCENE: COURT CASES ----------------------------
;//////////////////////////////////////////////////////////////////////////////

;/////////////// 18. COURT CASES ////////////////////////
Function CourtCase()
;LOAD SETTING
negTopic=gamLocation(slot,GetDate())
Loader("Please Wait","Preparing court case...")
;camera
camPivot=CreatePivot()
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
camX#=-50 : camY#=20 : camZ#=-70
PositionEntity cam,camX#,camY#,camZ#
camType=1 : camFoc=5
;lighting
AmbientLight 150,150,150
light=CreateLight(1) 
LightColor light,160,150,120
PositionEntity light,0,50,-20
;location
world=LoadAnimMesh("World/Courtroom/Courtroom.3ds")
RotateEntity world,0,0,0
EntityOrder world,9
wNorth#=150 : wSouth#=-280
wEast#=190 : wWest#=-165
wTop#=80 : wBottom#=3
;crowd
For count=1 To 10
 EntityTexture FindChild(world,"Crowd"+Dig$(count,10)),tCrowd(Rnd(1,4))
Next
;LOAD CHARACTERS
;calculate cast
no_plays=5
For cyc=1 To no_plays
 pChar(cyc)=0
Next
pChar(1)=gamStar(slot)
pChar(2)=gamCommitment(slot,GetDate()) ;accuser
If charLabel(pChar(1))<>pChar(2) Then pChar(3)=labOwner(charLabel(pChar(1))) ;p1's lawyer
If charLabel(pChar(2))<>pChar(2) And charLabel(pChar(2))<>charLabel(pChar(1))
 pChar(4)=labOwner(charLabel(pChar(2))) ;p2's lawyer
EndIf
pChar(5)=74 ;judge
;random judge cheat!
If KeyDown(57)
 Repeat
  pChar(5)=Rnd(1,no_chars) 
 Until pChar(5)<>pChar(1) And pChar(5)<>pChar(2) And pChar(5)<>pChar(3) And pChar(5)<>pChar(4)
EndIf
;set locations
pX#(1)=-45 : pY#(1)=2 : pZ#(1)=10 : pA#(1)=-5
pX#(2)=50 : pY#(2)=2 : pZ#(2)=10 : pA#(2)=5
pX#(3)=-65 : pY#(3)=2 : pZ#(3)=7 : pA#(3)=-20
pX#(4)=70 : pY#(4)=2 : pZ#(4)=7 : pA#(4)=20
pX#(5)=7 : pY#(5)=20 : pZ#(5)=127 : pA#(5)=180
;LOAD MODELS
For cyc=1 To no_plays
 If pChar(cyc)>0
  ;model
  p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(pChar(cyc)))+".3ds")
  pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
  If cyc=1 Or cyc=2 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),220,250,pSeq(cyc,100)) ;standing talk
  If cyc=3 Or cyc=4 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;standing still
  If cyc=5 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),330,360,pSeq(cyc,100)) ;sitting
  ;appearance
  If cyc<>5 Then scaler#=charHeight(pChar(cyc))*0.0025 Else scaler#=0
  ScaleEntity p(cyc),0.37+scaler#,0.37+scaler#,0.37+scaler#
  ApplyCostume(cyc,pChar(cyc))
  EntityTexture FindChild(p(cyc),"Head"),tEyes(charEyes(pChar(cyc))),0,5
  ;initiation
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  RotateEntity p(cyc),0,pA#(cyc),0
  If cyc=<2 Then speeder#=Rnd(0.1,0.2) Else speeder#=Rnd(0.2,0.4)
  Animate p(cyc),1,speeder#,pSeq(cyc,1),0
 EndIf
Next
;point light
PointEntity light,p(5)
;RESET SITUATION
negTim=-100 : negStage=0 : negVerdict=0
For count=1 To 10
 promoReact(count)=0
Next
;get pay-off's
negPayOff=0
If negTopic=1 Or negTopic=6 Then negPayOff=gamBank(slot)/2 ;major compensation
If negTopic=2 Or negTopic=9 Then negPayOff=gamBank(slot)/5 ;standard compensation
If negTopic=3 Or negTopic=5 Or negTopic=8 
 negTrack=GetSong() : negPayOff=gamBank(slot)/10 ;random song rights 
EndIf
If negTopic=4 Then negTrack=gamSongSold(slot) : negPayOff=gamBank(slot)/10 ;specific song rights 
If negPayOff<1000 Then negPayOff=1000
If negPayOff>1000000 Then negPayOff=1000000
negPayOff=RoundOff(negPayOff,1000)
;stop song & start crowd
StopChannel chSong
LoopSound sCrowd
chCrowd=PlaySound(sCrowd)
ChannelVolume chCrowd,0.1
crowdVolMax#=0.5
;frame ratings
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
go=0 : gotim=0 : keytim=0 : thinker=1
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
	If negStage=2 And negTim>650 Then go=1
	
	;SPEAKING
	For cyc=1 To no_plays
	 If pChar(cyc)>0 Then FacialExpressions(cyc)
	Next
	;thinker
	;randy=Rnd(0,20)
	;If randy=0 Then thinker=Rnd(1,2)
	
	;CAMERA
	If negStage=2 And negTim>350 Then camType=11 : camFoc=negVerdict
	Camera()
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 If camType<>11 Then DrawImage gLogoB,400,65
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 SetFont font(3)
 x=400 : y=520
 ;INTRO
 If negStage=0 And negTim>25 And negTim<325
  Speak(5,0)
  Outline("We're gathered to hear the case of "+charName$(pChar(2))+" versus",x,y,50,50,50,250,250,250)
  Outline(charName$(pChar(1))+". So, "+charName$(pChar(2))+", what's the story?",x,y+35,50,50,50,250,250,250)
  If negTim>50 And promoReact(1)=0 Then Pop(sArtReact(2),0.1) : promoReact(1)=1
 EndIf
 ;1. SEXUAL ABUSE
 If negTopic=1
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0) : g=GetGender(pChar(1))
   Outline(charName$(pChar(1))+" sexually abused me on countless occasions!",x,y,50,50,50,250,250,250)
   Outline("The emotional scarring "+Lower$(He$(g))+" caused me will never go away...",x,y+35,50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(sPopReact(2),0.2) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0) : g=GetGender(pChar(2))
   Outline(He$(g)+"'s lying! I've never met "+Him$(g)+" before in my entire life!",x,y,50,50,50,250,250,250)
   Outline(He$(g)+"'s just a crazy fan that's pushing "+Lower$(His$(g))+" luck...",x,y+35,50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(sPopReact(3),0.2) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0)
   If charged=0 Then Pop(sPopReact(3),0.2) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", your sordid accusations are laughable!",x,y,50,50,50,250,250,250)
   Outline(charName$(pChar(1))+" will NOT be charged with sexual abuse...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0)
   If charged=0
    charPop(gamStar(slot))=charPop(gamStar(slot))-Rnd(1,3)
    charRep(gamStar(slot))=charRep(gamStar(slot))-Rnd(1,10)
    charHap(gamStar(slot))=charHap(gamStar(slot))-Rnd(1,10)
    gamBank(slot)=gamBank(slot)-negPayOff
    Pop(sPopReact(1),0.2) : PlaySound sCash : charged=1
   EndIf
   Outline(charName$(pChar(1))+", i find you GUILTY of sexual abuse!",x,y,50,50,50,250,250,250)
   Outline("You are ordered to pay $"+GetFigure$(negPayOff)+" in damages...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;2. UNFAIR DISMISSAL
 If negTopic=2
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0) : g=GetGender(pChar(1))
   Outline(charName$(pChar(1))+" tret me like an animal when i worked for",x,y,50,50,50,250,250,250)
   Outline(Him$(g)+", and then dismissed me without any compensation!",x,y+35,50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(sPopReact(2),0.2) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0) : g=GetGender(pChar(2))
   Outline(charName$(pChar(2))+" wasn't 'dismissed' - "+Lower$(He$(g))+" left of "+Lower$(His$(g))+" own accord!",x,y,50,50,50,250,250,250)
   Outline("We simply couldn't agree on a contract, so we agreed to split...",x,y+35,50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(sPopReact(3),0.2) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0)
   If charged=0 Then Pop(sPopReact(3),0.2) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", it's clear to me that "+charName$(pChar(1)),x,y,50,50,50,250,250,250)
   Outline("no longer owes you a living - and neither does this court!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0)
   If charged=0
    charPop(gamStar(slot))=charPop(gamStar(slot))-1
    charRep(gamStar(slot))=charRep(gamStar(slot))-Rnd(1,5)
    charHap(gamStar(slot))=charHap(gamStar(slot))-Rnd(1,5)
    gamBank(slot)=gamBank(slot)-negPayOff
    Pop(sPopReact(1),0.2) : PlaySound sCash : charged=1
   EndIf
   Outline(charName$(pChar(1))+", your ruthless leadership is to blame!",x,y,50,50,50,250,250,250)
   Outline("You are ordered to pay $"+GetFigure$(negPayOff)+" in lost earnings...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;3. EX-EMPLOYEE CLAIM RIGHTS TO SONG
 If negTopic=3
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0) : g=GetGender(pChar(1))
   Outline(charName$(pChar(1))+" is profiting from a song that i made!",x,y,50,50,50,250,250,250)
   Outline("I want the rights to the song, '"+songTitle$(slot,gamAlbum(slot),negTrack)+"'...",x,y+35,50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(sPopReact(2),0.2) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0) : g=GetGender(pChar(2))
   Outline("We collaborated on '"+songTitle$(slot,gamAlbum(slot),negTrack)+"'! "+charName$(pChar(2)),x,y,50,50,50,250,250,250)
   Outline("worked on it under MY employment, so it's MY product...",x,y+35,50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(sPopReact(3),0.2) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0)
   If charged=0 Then Pop(sPopReact(3),0.2) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", you sacrificed all rights to your work",x,y,50,50,50,250,250,250)
   Outline("when you became an employee of "+charName$(pChar(1))+"!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0)
   If charged=0
    songState(slot,gamAlbum(slot),negTrack)=0
    charPop(gamStar(slot))=charPop(gamStar(slot))-1
    charRep(gamStar(slot))=charRep(gamStar(slot))-Rnd(1,5)
    charHap(gamStar(slot))=charHap(gamStar(slot))-Rnd(1,5)
    gamBank(slot)=gamBank(slot)-negPayOff
    Pop(sPopReact(1),0.2) : PlaySound sCash : charged=1
   EndIf
   Outline("The song is obviously "+charName$(pChar(2))+"'s intellectual property!",x,y,50,50,50,250,250,250)
   Outline(charName$(pChar(1))+" must withdraw it and pay $"+GetFigure$(negPayOff)+" in lost earnings...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;4. BUYER CLAIMS RIGHTS TO SONG
 If negTopic=4
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0) : g=GetGender(pChar(1))
   Outline("I bought the EXCLUSIVE rights to '"+songTitle$(slot,gamAlbum(slot),negTrack)+"' - but",x,y,50,50,50,250,250,250)
   Outline(charName$(pChar(1))+" refuses to remove it from "+Lower$(His$(g))+" catalogue!",x,y+35,50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(sPopReact(2),0.2) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0) : g=GetGender(pChar(2))
   Outline("No, the word 'exclusive' never came up! "+charName$(pChar(2)),x,y,50,50,50,250,250,250)
   Outline("bought the rights to USE the song - not to OWN it!",x,y+35,50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(sPopReact(3),0.2) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0)
   If charged=0 Then Pop(sPopReact(3),0.2) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", the deal you proposed was never exclusive!",x,y,50,50,50,250,250,250)
   Outline(charName$(pChar(1))+" owns the rights to the song - and always will...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0)
   If charged=0
    songState(slot,gamAlbum(slot),negTrack)=0
    charPop(gamStar(slot))=charPop(gamStar(slot))-1
    charRep(gamStar(slot))=charRep(gamStar(slot))-Rnd(1,5)
    charHap(gamStar(slot))=charHap(gamStar(slot))-Rnd(1,5)
    Pop(sPopReact(1),0.2) : PlaySound sPaper : charged=1
   EndIf
   Outline(charName$(pChar(1))+", you can't own a song AND sell it!",x,y,50,50,50,250,250,250)
   Outline("I demand that you withdraw it from your catalogue...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;5. STRANGER CLAIMS RIGHTS TO SONG
 If negTopic=5
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0) : g=GetGender(pChar(1))
   Outline("In '"+songTitle$(slot,gamAlbum(slot),negTrack)+"', "+charName$(pChar(1))+" has sampled one of",x,y,50,50,50,250,250,250)
   Outline("MY songs without permission! "+He$(g)+"'s profiting from my work...",x,y+35,50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(sPopReact(2),0.2) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0) : g=GetGender(pChar(2))
   Outline("I haven't got a clue what "+charName$(pChar(2))+" is talking about.",x,y,50,50,50,250,250,250)
   Outline("'"+songTitle$(slot,gamAlbum(slot),negTrack)+"' is completely original - so it can't be true!",x,y+35,50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(sPopReact(3),0.2) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0) : g=GetGender(pChar(1))
   If charged=0 Then Pop(sPopReact(3),0.2) : PlaySound sPaper : charged=1
   Outline("Although there are similarities, i'm confident that",x,y,50,50,50,250,250,250)
   Outline(charName$(pChar(1))+"'s music is entirely "+Lower$(His$(g))+" own work...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0)
   If charged=0
    songState(slot,gamAlbum(slot),negTrack)=0
    charPop(gamStar(slot))=charPop(gamStar(slot))-1
    charRep(gamStar(slot))=charRep(gamStar(slot))-Rnd(1,5)
    charHap(gamStar(slot))=charHap(gamStar(slot))-Rnd(1,5)
    gamBank(slot)=gamBank(slot)-negPayOff
    Pop(sPopReact(1),0.2) : PlaySound sCash : charged=1
   EndIf
   Outline("The song clearly does contain samples of "+charName$(pChar(2))+"'s work!",x,y,50,50,50,250,250,250)
   Outline(charName$(pChar(1))+" must withdraw it and pay $"+GetFigure$(negPayOff)+" in lost earnings...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf 
 ;6. FATHERHOOD
 If negTopic=6
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0) : g=GetGender(pChar(1))
   Outline(charName$(pChar(1))+" carelessly got me pregnant last year,",x,y,50,50,50,250,250,250)
   Outline("and now he's refusing to provide for our child!",x,y+35,50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(sPopReact(2),0.2) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0) : g=GetGender(pChar(2))
   Outline("She's lying! I've never met this women before in my life!",x,y,50,50,50,250,250,250)
   Outline("She's just a crazy fan that's pushing her luck...",x,y+35,50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(sPopReact(3),0.2) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0)
   If charged=0 Then Pop(sPopReact(3),0.2) : PlaySound sPaper : charged=1
   Outline("Paternity tests confirmed that "+charName$(pChar(1))+" is NOT",x,y,50,50,50,250,250,250)
   Outline("the father of a single one of "+charName$(pChar(2))+"'s children...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0)
   If charged=0
    charPop(gamStar(slot))=charPop(gamStar(slot))-Rnd(1,3)
    charRep(gamStar(slot))=charRep(gamStar(slot))-Rnd(1,10)
    charHap(gamStar(slot))=charHap(gamStar(slot))-Rnd(1,10)
    gamBank(slot)=gamBank(slot)-negPayOff
    Pop(sPopReact(1),0.2) : PlaySound sCash : charged=1
   EndIf
   Outline(charName$(pChar(1))+", you have neglected your responsibilities!",x,y,50,50,50,250,250,250)
   Outline("You are ordered to pay $"+GetFigure$(negPayOff)+" in child support...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;7. FALSE IMPRISONMENT
 If negTopic=7
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0) : g=GetGender(pChar(1))
   Outline("As a boss, "+charName$(pChar(1))+" has been taking liberties",x,y,50,50,50,250,250,250)
   Outline("and refuses to release me from "+Lower$(His$(g))+" monstrous regime!",x,y+35,50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(sPopReact(2),0.2) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0) : g=GetGender(pChar(2))
   Outline(He$(g)+"'s contracted to me! I invested a lot of time and money",x,y,50,50,50,250,250,250)
   Outline("in "+Lower$(His$(g))+" career and i deserve a little more respect...",x,y+35,50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(sPopReact(3),0.2) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0)
   If charged=0 Then Pop(sPopReact(3),0.2) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", you're contracted to work for "+charName$(pChar(1))+"!",x,y,50,50,50,250,250,250)
   Outline("You've profited from this deal - and must now honour it...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0)
   If charged=0
    LeaveBand(pChar(2))
    charPop(gamStar(slot))=charPop(gamStar(slot))-1
    charRep(gamStar(slot))=charRep(gamStar(slot))-Rnd(1,5)
    charHap(gamStar(slot))=charHap(gamStar(slot))-Rnd(1,5)
    Pop(sPopReact(1),0.2) : PlaySound sPaper : charged=1
   EndIf
   Outline(charName$(pChar(1))+", you are not fit to be an employer!",x,y,50,50,50,250,250,250)
   Outline("I demand that "+charName$(pChar(2))+" be released from your grip...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;8. LABEL CLAIMS SONG RIGHTS
 If negTopic=8
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0) : g=GetGender(pChar(1))
   Outline("The song '"+songTitle$(slot,gamAlbum(slot),negTrack)+"' was recorded while "+charName$(pChar(2))+" worked",x,y,50,50,50,250,250,250)
   Outline("for me at "+labName$(charLabel(pChar(2)))+"! We claim all rights to the track...",x,y+35,50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(sPopReact(2),0.2) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0) : g=GetGender(pChar(2))
   Outline("I was always responsible for the creative content of my work!",x,y,50,50,50,250,250,250)
   Outline(charName$(pChar(2))+" threw away "+Lower$(His$(g))+" rights when "+Lower$(He$(g))+" released me...",x,y+35,50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(sPopReact(3),0.2) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0) : g=GetGender(pChar(1))
   If charged=0 Then Pop(sPopReact(3),0.2) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", you sacrificed your rights to "+charName$(pChar(1))+"'s",x,y,50,50,50,250,250,250)
   Outline("produce when you released "+Him$(g)+" from "+labName$(charLabel(pChar(2)))+"!",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0)
   If charged=0
    songState(slot,gamAlbum(slot),negTrack)=0
    charPop(gamStar(slot))=charPop(gamStar(slot))-1
    charRep(gamStar(slot))=charRep(gamStar(slot))-Rnd(1,5)
    charHap(gamStar(slot))=charHap(gamStar(slot))-Rnd(1,5)
    gamBank(slot)=gamBank(slot)-negPayOff
    Pop(sPopReact(1),0.2) : PlaySound sCash : charged=1
   EndIf
   Outline("What was created under "+labName$(charLabel(pChar(2)))+" remains their property!",x,y,50,50,50,250,250,250)
   Outline(charName$(pChar(1))+" must withdraw the song and pay $"+GetFigure$(negPayOff)+" compensation...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;9. CAREER SUICIDE
 If negTopic=9
  ;statements
  If negStage=0 And negTim>350 And negTim<650
   Speak(2,0) : g=GetGender(pChar(1))
   Outline("Under "+charName$(pChar(1))+"'s pathetic guidance, my career has",x,y,50,50,50,250,250,250)
   Outline("become a shadow of what it used to be! I demand compensation...",x,y+35,50,50,50,250,250,250)
   If negTim>400 And promoReact(2)=0 Then Pop(sPopReact(2),0.2) : promoReact(2)=1
  EndIf
  If negStage=0 And negTim>675 And negTim<975
   Speak(1,0) : g=GetGender(pChar(2))
   Outline(charName$(pChar(2))+" is responsible for "+Lower$(His$(g))+" own career!",x,y,50,50,50,250,250,250)
   Outline("I gave "+Him$(g)+" every opportunity to develop as an artist...",x,y+35,50,50,50,250,250,250)
   If negTim>725 And promoReact(3)=0 Then Pop(sPopReact(3),0.2) : promoReact(3)=1
  EndIf
  If negStage=0 And negTim>1000 Then negStage=1 : negTim=0
  ;verdicts
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=1
   Speak(5,0)
   If charged=0 Then Pop(sPopReact(3),0.2) : PlaySound sPaper : charged=1
   Outline(charName$(pChar(2))+", you brought yourself to this situation!",x,y,50,50,50,250,250,250)
   Outline("If you don't like your career, i suggest you work harder...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negStage=2 And negTim>25 And negTim<325 And negVerdict=2
   Speak(5,0)
   If charged=0
    charPop(gamStar(slot))=charPop(gamStar(slot))-1
    charRep(gamStar(slot))=charRep(gamStar(slot))-Rnd(1,5)
    charHap(gamStar(slot))=charHap(gamStar(slot))-Rnd(1,5)
    gamBank(slot)=gamBank(slot)-negPayOff
    Pop(sPopReact(1),0.2) : PlaySound sCash : charged=1
   EndIf
   Outline(charName$(pChar(1))+", you sabotaged "+charName$(pChar(2))+"'s career!",x,y,50,50,50,250,250,250)
   Outline("You are ordered to pay $"+GetFigure$(negPayOff)+" in compensation...",x,y+35,50,50,50,250,250,250)
  EndIf
 EndIf
 ;INTERRUPT
 If negStage=1
  If negTim>25 And negTim<325
   Speak(5,0)
   Outline("OK, you can both stop bickering! I'll settle this.",x,y,50,50,50,250,250,250)
   Outline("Just give me a minute to think over the facts...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 And negTim<650
   Speak(5,0) : negVerdict=Rnd(1,2)
   ;If negTim>400 And negTim<600 Then camFoc=thinker
   Outline("After hearing each of your statements, and reviewing",x,y,50,50,50,250,250,250)
   Outline("the evidence, this court rules in favour of...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>750 And negTim<900
   Speak(negVerdict,2) : SetFont font(4)
   If negVerdict=1 And promoReact(5)=0 Then Pop(sPopReact(5),0.5) : promoReact(5)=1
   If negVerdict=2 And promoReact(5)=0 Then Pop(sPopReact(1),0.5) : promoReact(5)=1
   Outline("..."+charName$(pChar(negVerdict))+"!",x,y+12,50,50,50,250,Rnd(120,200),0)
  EndIf
  If negTim>925 Then negStage=2 : negTim=0 : camFoc=5
 EndIf
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;restore theme
PlaySound sMenuGo
StopChannel chCrowd
LoopSound sTheme
chSong=PlaySound(sTheme)
ChannelVolume chSong,1
;free entities	
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity light
For cyc=1 To no_plays
 If pChar(cyc)>0 Then FreeEntity p(cyc)
Next
;proceed
SaveWorld()
SaveChars()
SaveProgress()
screen=9
End Function

;/////////////// 19. PLASTIC SURGERY ////////////////////////
Function PlasticSurgery()
;LOAD SETTING
Loader("Please Wait","Preparing for surgery...")
ChannelVolume chSong,0.5
;camera
camPivot=CreatePivot()
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
camX#=-40 : camY#=40 : camZ#=50
PositionEntity cam,camX#,camY#,camZ#
camType=1 : camFoc=2
;lighting
AmbientLight 150,150,150
light=CreateLight(1) 
LightColor light,160,150,120
PositionEntity light,0,50,0
;location
world=LoadAnimMesh("World/Hospital/Hospital.3ds")
RotateEntity world,0,0,0
EntityOrder world,9
wNorth#=155 : wSouth#=-50
wEast#=130 : wWest#=-130
wTop#=80 : wBottom#=3
;attain cast
no_plays=2
pChar(1)=saver : pChar(2)=106
pX#(1)=32.5 : pY#(1)=18 : pZ#(1)=125 : pA#(1)=180
pX#(2)=10 : pY#(2)=2 : pZ#(2)=130 : pA#(2)=270
;LOAD CHARACTERS
For cyc=1 To no_plays
 LoadPatient(cyc,pChar(cyc))
Next
;point light
PointEntity light,p(1)
;RESET SITUATION
negTim=0 : negStage=0 : negVerdict=0
;frame ratings
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
go=0 : gotim=0 : keytim=10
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
	 If negStage<>1 And negStage<>3 And negTim<350 And keytim=0 Then negTim=negTim+50 : keytim=5 ;: PlaySound sMenuBrowse
	EndIf 
	If negStage=>4 And negTim>500 Then go=1
	
	;CONFIGURE
	If gotim>20 And keytim=0 And (negStage=1 Or negStage=3)
	 ;browse left
	 If MouseDown(2) And foc=<3 And negStage=1
	  PlaySound sMenuBrowse
	  If foc=1 Then charHeight(0)=charHeight(0)-1 : keytim=3
	  If foc=2 Then charModel(0)=charModel(0)-1 : keytim=6
	  If foc=3 Then charFace(0)=charFace(0)-1 : keytim=5
	 EndIf
	 ;browse right
	 If MouseDown(1) And foc=<3 And negStage=1
	  PlaySound sMenuBrowse
	  If foc=1 Then charHeight(0)=charHeight(0)+1 : keytim=3
	  If foc=2 Then charModel(0)=charModel(0)+1 : keytim=6
	  If foc=3 Then charFace(0)=charFace(0)+1 : keytim=5
	 EndIf
	 ;refresh model
	 If KeyDown(28)
	  keytim=10 : PlaySound sMenuGo
	  ;Loader("Please Wait","Reconstructing "+charName$(0))
	  FreeEntity p(1)
	  LoadPatient(1,0)
	 EndIf
	 ;submit proposal
	 If MouseDown(1) And foc=4
	  PlaySound sMenuGo : keytim=10
	  If negStage=1 Then negStage=2 : negTim=0
	  If negStage=3 Then negStage=4 : negTim=0
	 EndIf
	 ;quit
	 If KeyDown(1) Or (MouseDown(1) And foc=5) 
	  PlaySound sMenuBack : negStage=5 : negTim=0
	 EndIf
	EndIf
	;check limits
	CheckLimits(0)
	
	;UPDATE CHANGES
	;scale model
	scaler#=charHeight(0)*0.0025
	ScaleEntity p(1),0.37+scaler#,0.37+scaler#,0.37+scaler#
	;apply costume
	ApplyCostume(1,0)  
	;cost gauntlet
	If negStage=<3
	 negPayOff=0
	 If charHeight(0)<>charHeight(saver) Then negPayOff=negPayOff+25000 
	 If charModel(0)<>charModel(saver) Then negPayOff=negPayOff+25000 
	 If charFace(0)<>charFace(saver) Then negPayOff=negPayOff+25000   
	EndIf
	
	;SPEAKING
	For cyc=1 To no_plays
	 FacialExpressions(cyc)
	Next
	
	;CAMERA
	If negStage=>4 And negTim>350 Then camType=11 
	Camera()
	If camFoc=1 Then PointEntity cam,FindChild(p(1),"Head")
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 If camType<>11 Then DrawImage gLogoB,400,65
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 SetFont font(3)
 x=400 : y=520
 ;INTRO
 ;1. Instigated
 If negStage=0
  If negTim>25 And negTim<325
   Speak(2,2)
   Outline("Welcome to the surgery, "+charName$(pChar(1))+". Just tell me",x,y,50,50,50,250,250,250)
   Outline("what you're looking for, and i'll see what i can do...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 Then negStage=1 : negTim=0 : keytim=5
 EndIf
 ;CONFIGURE
 If negStage=1 Or negStage=3
  SetFont font(1)
  x=338 : y=510
  If foc=<3 Then Speak(1,1)
  If foc=4 Then Speak(1,2)
  If foc=5 Then Speak(1,0)
  DrawBox(1,x,y,0,125)
  DrawOption(1,x,y,"Height",GetHeight$(charHeight(0)),125)
  DrawBox(2,x,y+30,0,125)
  DrawOption(2,x,y+30,"Build",textBuild$(charModel(0)),125)
  DrawBox(3,x,y+60,0,125)
  DrawOption(3,x,y+60,"Face",charFace(0),125)
  If foc=2 Then Outline("(Press ENTER to apply)",400,y+43,0,0,0,155,250,150)
  ;proceeders
  DrawBox(4,610,y+30,0,0)
  If negStage=1 Then DrawOption(4,610,y+30,">>> PROCEED >>>","",0)
  If negStage=3 Then DrawOption(4,610,y+30,">>> CONFIRM >>>","",0)
  DrawBox(5,190,y+30,0,0)
  DrawOption(5,190,y+30,"<<< WITHDRAW <<<","",0)
 EndIf
 ;RESPONSE
 If negStage=2
  If negTim>5 Then camFoc=2
  If negTim>25 And negTim<325
   Speak(2,2)
   Outline("OK, i'd need $"+GetFigure$(negPayOff)+" to perform that operation?",x,y,50,50,50,250,250,250)
   Outline("Just confirm the details and it's a done deal...",x,y+35,50,50,50,250,250,250)
  EndIf
  If negTim>350 Then negStage=3 : negTim=0 : keytim=5
 EndIf
 ;ENDINGS
 If negStage=>4 And negTim>5 Then camFoc=2
 If negStage=4 And negTim>25 And negTim<325 And gamBank(slot)=>negPayOff
  Speak(2,2)
  If charged=0 
   If saver<>gamStar(slot) And charVacant(saver)=0 Then charVacant(saver)=1
   gamBank(slot)=gamBank(slot)-negPayOff : negPayOff=0
   PlaySound sCash : charged=1
  EndIf
  Outline("OK, just relax while i finalize the work we've done.",x,y,50,50,50,250,250,250)
  Outline("When you wake up you'll feel like a different person!",x,y+35,50,50,50,250,250,250)
 EndIf
 ;short changed!
 If negStage=4 And negTim>25 And negTim<325 And gamBank(slot)<negPayOff
  Speak(2,0)
  Outline("Hang on, you haven't got enough money for this surgery!",x,y,50,0,0,250,150,150)
  Outline("Come back when you've learnt to manage your finances...",x,y+35,50,0,0,250,150,150)
 EndIf
 ;breakdown
 If negStage=5 And negTim>25 And negTim<325
  Speak(2,0)
  Outline("Alright, you're obviously not comfortable about this.",x,y,50,0,0,250,150,150)
  Outline("Give it some thought and come back when you're ready...",x,y+35,50,0,0,250,150,150)
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;restore theme
PlaySound sMenuGo
ChannelVolume chSong,1
;free entities	
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity light
For cyc=1 To no_plays
 FreeEntity p(cyc)
Next
;return to editor
If negStage=4 And charged=1 Then CopyChar(0,saver)
screen=2
End Function

;LOAD PATIENT
Function LoadPatient(cyc,char)
 ;model
 p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(char))+".3ds")
 pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
 If cyc=1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),505,535,pSeq(cyc,100)) ;patient 
 If cyc=2 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),410,440,pSeq(cyc,100)) ;doctor
 ;appearance
 scaler#=charHeight(char)*0.0025
 ScaleEntity p(cyc),0.37+scaler#,0.37+scaler#,0.37+scaler#
 ApplyCostume(cyc,char)
 EntityTexture FindChild(p(cyc),"Head"),tEyes(charEyes(char)),0,5
 ;initiation
 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity p(cyc),0,pA#(cyc),0
 Animate p(cyc),1,Rnd(0.1,0.2),pSeq(cyc,1),0
End Function