;//////////////////////////////////////////////////////////////////////////////
;------------------------------ POPSCENE 2: COURT CASES -----------------------
;//////////////////////////////////////////////////////////////////////////////

;---------------------------------------------------------------
;///////////////////// 55. COURT CASE //////////////////////////
;---------------------------------------------------------------
Function CourtCase()
;load setting
Loader("Please Wait","Preparing Court Case")
musicVol#=0.5
ChannelVolume chTheme,musicVol#
fed=charFed(gamChar) : negSetting=20
negChar=gamCourtChar(gamDate)
negTopic=gamCourtTopic(gamDate)
PrepareMeeting()
;get target song
If negTopic=6 Or negTopic=7 Or negTopic=8
 Repeat
  negVariable=Rnd(1,14)
 Until songState(gamAlbum,negVariable)>0 Or CountSongs(gamAlbum)=0
EndIf
;reset situation
negTim=-100 : negStage=0 : negVerdict=0
For count=1 To 10
 promoReact(count)=0
Next
;calculate fines
negPayOff=gamBank/5
negPayOff=Rnd(negPayOff/2,negPayOff*2)
If negTopic=>6 And negTopic=<8
 negPayOff=(songPop(gamAlbum,negVariable)*songPop(gamAlbum,negVariable))*songArt(gamAlbum,negVariable) ;song value
 negPayOff=negPayOff*1000
EndIf
If negPayOff<10000 Then negPayOff=10000
If negPayOff>1000000 Then negPayOff=1000000
negPayOff=RoundOff(negPayOff,100)
;initiate crowd
LoopSound sCrowd
chCrowd=PlaySound(sCrowd)
ChannelVolume chCrowd,0.1
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
go=0 : gotim=-20 : keytim=0
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL 
    gotim=gotim+1
    ;speed-up's
    If gotim>15 Then negTim=negTim+1 
    If negTim>50 And keytim=0
     If KeyDown(1) Or MouseDown(1) Then negTim=negTim+50 : keytim=5
    EndIf
    ;theme fading
    If gotim>0
     musicVol#=musicVol#-0.001
     ChannelVolume chTheme,musicVol#
    EndIf
    ;leave
    If negStage=3 And negTim>10200 Then go=1    
	
	;SPEAKING
	For cyc=1 To no_plays
	 If pChar(cyc)>0
	  ;change animation
	  If cyc=<4
	   If pSpeaking(cyc)=0 And pState(cyc)<>1 
	    pAnimSpeed#(cyc)=Rnd#(0.1,0.3)
	    Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10
	    pState(cyc)=1
	   EndIf
	   If pSpeaking(cyc) And pState(cyc)<>2 
	    pAnimSpeed#(cyc)=Rnd#(0.35,0.7)
	    randy=Rnd(0,1)
	    If randy=0 Then pAnimSpeed#(cyc)=-pAnimSpeed#(cyc)
	    Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,14),10
	    pState(cyc)=2
	   EndIf
	  EndIf 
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

 ;OVERRIDE ANIMATION
 If pFoc(5)>0 Then PointHead(5,FindChild(p(pFoc(5)),"Head")) 

 Next  
 RenderWorld 1

 ;DISPLAY
 ;reset expressions
 oldFoc=camFoc
 For cyc=1 To no_plays
  pSpeaking(cyc)=0 
 Next
 ;introduce widescreen
 If negTim>0 And negTim<10000 
  y#=60
  If negTim=<25 Then y#=PercentOf#(60,negTim*4) 
  If negTim=>9975 Then y#=PercentOf#(60,(10000-negTim)*4) 
  Color 0,0,0 : Rect rX#(0),rY#(0),rX#(800),rY#(y#),1
  y#=480
  If negTim=<25 Then y#=600-PercentOf#(120,negTim*4) 
  If negTim=>9975 Then y#=600-PercentOf#(120,(10000-negTim)*4) 
  Color 0,0,0 : Rect rX#(0),rY#(y#),rX#(800),rY#(600),1
 EndIf 
 ;reset subtitles
 lineA$="" : lineB$=""
 redLineA$="" : redLineB$=""
 greenLineA$="" : greenLineB$=""
 ;OPENING LINE
 If negStage=0 And negTim>25 And negTim<325
  Speak(5,0,3) : pFoc(5)=2
  lineA$="We're gathered to hear the case of "+charName$(pChar(2))+" versus"
  lineB$=charName$(pChar(1))+". So, "+charName$(pChar(2))+", what's the story?"
  If negTim>125 And promoReact(1)=0 Then ProduceSound(0,sArtReact(2),0,0.25) : promoReact(1)=1
 EndIf
 ;1. SEXUAL ABUSE
 If negTopic=1
  ;statements
  If negStage=0
   If negTim>325 Then camFoc=2
   If negTim>350 And negTim<650
    Speak(2,0,1) : g=GetGender(pChar(1))
    lineA$=charName$(pChar(1))+" has been sexually abusing me!"
    lineB$="The emotional scars I have will never heal..."
    If negTim>450 And promoReact(2)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(2)=1
   EndIf
   If negTim>650 Then camFoc=1
   If negTim>675 And negTim<975
    Speak(1,0,1) : g=GetGender(pChar(2))
    lineA$=He$(g)+"'s lying to get attention! I would never"
    lineB$="abuse my position to seduce an employee..."
    If negTim>775 And promoReact(3)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(3)=1
   EndIf
   If negTim>975 Then camFoc=5
   If negTim>1000 Then negStage=1 : negTim=300
  EndIf
  ;positive verdict
  If negStage=2 And negVerdict=1
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=2
    lineA$=charName$(pChar(2))+", your accusations are laughable!"
    lineB$="There's nothing sexual about "+charName$(pChar(1))+"..."
   EndIf
   If negTim>650 And negTim<950
    Speak(5,0,2) : pFoc(5)=2
    lineA$="Perhaps you've confused fantasy with real life?"
    lineB$="I suggest you find a less stimulating profession..."
   EndIf
   If negTim>950 Then camFoc=pFoc(5)
   If negTim>975 Then negStage=3 : negTim=9975
  EndIf
  ;negative verdict
  If negStage=2 And negVerdict=2
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=1
    lineA$=charName$(pChar(1))+", you're a vile sexual predator"
    lineB$="that thrives on promising fame and fortune!"
   EndIf
   If negTim>650 And negTim<950
    Speak(5,0,1) : pFoc(5)=1
    If charged=0 Then gamBank=gamBank-negPayOff : PlaySound sCash : charged=1
    lineA$="I order you to pay $"+GetFigure$(negPayOff)+" to compensate for"
    lineB$="what "+charName$(pChar(2))+" has had to go through..."
   EndIf
   If negTim>950 Then camFoc=pFoc(5)
   If negTim>975 Then negStage=3 : negTim=9975
  EndIf
 EndIf
 ;2. UNFAIR DISMISSAL
 If negTopic=2
  ;statements
  If negStage=0
   If negTim>325 Then camFoc=2
   If negTim>350 And negTim<650
    Speak(2,0,1) : g=GetGender(pChar(1))
    lineA$=charName$(pChar(1))+" promised that I had a job for life"
    lineB$="and then disposed of me like a piece of trash!"
    If negTim>450 And promoReact(2)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(2)=1
   EndIf
   If negTim>650 Then camFoc=1
   If negTim>675 And negTim<975
    Speak(1,0,1) : g=GetGender(pChar(2))
    lineA$=charName$(pChar(2))+" AGREED to leave the band!"
    lineB$=His$(g)+" contract couldn't be terminated without consent..."
    If negTim>775 And promoReact(3)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(3)=1
   EndIf
   If negTim>975 Then camFoc=5
   If negTim>1000 Then negStage=1 : negTim=300
  EndIf
  ;positive verdict
  If negStage=2 And negVerdict=1
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=2
    lineA$=charName$(pChar(2))+", it's clear to me that "+charName$(pChar(1))+" no"
    lineB$="longer owes you a living - and neither does this court!"
   EndIf
   If negTim>625 Then camFoc=pFoc(5)
   If negTim>650 Then negStage=3 : negTim=9975 
  EndIf
  ;negative verdict
  If negStage=2 And negVerdict=2
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=1
    lineA$=charName$(pChar(1))+", you're a ruthless businessman!"
    lineB$="You treat your employees like circus animals..."
   EndIf
   If negTim>650 And negTim<950
    Speak(5,0,1) : pFoc(5)=1
    If charged=0 Then gamBank=gamBank-negPayOff : PlaySound sCash : charged=1
    lineA$="You could have ruined "+charName$(pChar(2))+"'s life!"
    lineB$="I order you to pay $"+GetFigure$(negPayOff)+" in lost earnings..."
   EndIf
   If negTim>950 Then camFoc=pFoc(5)
   If negTim>975 Then negStage=3 : negTim=9975 
  EndIf
 EndIf
 ;3. IMPRISONMENT
 If negTopic=3
  ;statements
  If negStage=0
   If negTim>325 Then camFoc=2
   If negTim>350 And negTim<650
    Speak(2,0,1) : g=GetGender(pChar(1))
    lineA$=charName$(pChar(1))+" is a vicious slave driver and"
    lineB$="refuses to release me from "+Lower$(His$(g))+" monstrous regime!"
    If negTim>450 And promoReact(2)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(2)=1
   EndIf
   If negTim>650 Then camFoc=1
   If negTim>675 And negTim<975
    Speak(1,0,1) : g=GetGender(pChar(2))
    lineA$="All I ask is that "+charName$(pChar(2))+" does the job"
    lineB$=Lower$(He$(g))+" was contracted to do! "+He$(g)+"'s just being lazy..."
    If negTim>775 And promoReact(3)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(3)=1
   EndIf
   If negTim>975 Then camFoc=5
   If negTim>1000 Then negStage=1 : negTim=300
  EndIf
  ;positive verdict
  If negStage=2 And negVerdict=1
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=2
    lineA$=charName$(pChar(2))+", you're being paid very well for a"
    lineB$="job that you agreed to do. Now get back to work!"
   EndIf
   If negTim>625 Then camFoc=pFoc(5)
   If negTim>650 Then negStage=3 : negTim=9975
  EndIf
  ;negative verdict
  If negStage=2 And negVerdict=2
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=1
    If charged=0 Then LeaveBand(negChar) : PlaySound sPaper : charged=1
    lineA$=charName$(pChar(1))+", you're not fit to be an employer!"
    lineB$="You should release "+charName$(pChar(2))+" from your grip..."
   EndIf  
   If negTim>625 Then camFoc=pFoc(5)
   If negTim>650 Then negStage=3 : negTim=9975
  EndIf
 EndIf
 ;4. CAREER SABOTAGE
 If negTopic=4
  ;statements
  If negStage=0
   If negTim>325 Then camFoc=2
   If negTim>350 And negTim<650
    Speak(2,0,1) : g=GetGender(pChar(1))
    lineA$="My lucrative career has gone downhill under"
    lineB$=charName$(pChar(1))+"'s guidance! I deserve compensation..."
    If negTim>450 And promoReact(2)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(2)=1
   EndIf
   If negTim>650 Then camFoc=1
   If negTim>675 And negTim<975
    Speak(1,0,1) : g=GetGender(pChar(2))
    lineA$=charName$(pChar(2))+" is responsible for "+Lower$(His$(g))+" own career!"
    lineB$="I've given "+Him$(g)+" every opportunity to succeed..."
    If negTim>775 And promoReact(3)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(3)=1
   EndIf
   If negTim>975 Then camFoc=5
   If negTim>1000 Then negStage=1 : negTim=300
  EndIf
  ;positive verdict
  If negStage=2 And negVerdict=1
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=2
    lineA$=charName$(pChar(2))+", you got yourself into this situation!"
    lineB$="If you don't like your career, I suggest you work harder..."
   EndIf
   If negTim>625 Then camFoc=pFoc(5)
   If negTim>650 Then negStage=3 : negTim=9975
  EndIf
  ;negative verdict
  If negStage=2 And negVerdict=2
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=1
    If charged=0 Then gamBank=gamBank-negPayOff : PlaySound sCash : charged=1
    lineA$=charName$(pChar(1))+", you ruined "+charName$(pChar(2))+"'s career!"
    lineB$="I order you to pay $"+GetFigure$(negPayOff)+" in compensation..."
   EndIf
   If negTim>625 Then camFoc=pFoc(5)
   If negTim>650 Then negStage=3 : negTim=9975
  EndIf
 EndIf
 ;5. THE KID IS NOT MY SON
 If negTopic=5
  ;statements
  If negStage=0
   If negTim>325 Then camFoc=2
   If negTim>350 And negTim<650
    Speak(2,0,1) : g=GetGender(pChar(1))
    lineA$=charName$(pChar(1))+" got me pregnant last year, and"
    lineB$="now "+Lower$(He$(g))+"'s refusing to provide for our child!"
    If negTim>450 And promoReact(2)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(2)=1
   EndIf
   If negTim>650 Then camFoc=1
   If negTim>675 And negTim<975
    Speak(1,0,1) : g=GetGender(pChar(2))
    lineA$="I don't know anything about a baby! I've never even"
    lineB$="slept with "+charName$(pChar(2))+"! The kid is not my son..."
    If negTim>775 And promoReact(3)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(3)=1
   EndIf
   If negTim>975 Then camFoc=5
   If negTim>1000 Then negStage=1 : negTim=300
  EndIf
  ;positive verdict
  If negStage=2 And negVerdict=1
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=2
    lineA$="Paternity tests confirm that "+charName$(pChar(1))+" is NOT"
    lineB$="the father of any of "+charName$(pChar(2))+"'s children..."
   EndIf
   If negTim>625 Then camFoc=pFoc(5)
   If negTim>650 Then negStage=3 : negTim=9975
  EndIf
  ;negative verdict
  If negStage=2 And negVerdict=2
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=1
    lineA$=charName$(pChar(1))+", you had your way with "+charName$(pChar(2))
    lineB$="and now you're neglecting your responsibilities!"
   EndIf
   If negTim>650 And negTim<950
    Speak(5,0,1) : pFoc(5)=1
    If charged=0 Then gamBank=gamBank-negPayOff : PlaySound sCash : charged=1
    lineA$="I order you to pay $"+GetFigure$(negPayOff)+" in child support, and"
    lineB$="I don't want to see you impregnating anyone else!"
   EndIf
   If negTim>950 Then camFoc=pFoc(5)
   If negTim>975 Then negStage=3 : negTim=9975
  EndIf
 EndIf
 ;6. OLD MEMBER CLAIMS RIGHTS TO SONG
 If negTopic=6
  ;statements
  If negStage=0
   If negTim>325 Then camFoc=2
   If negTim>350 And negTim<650
    Speak(2,0,1) : g=GetGender(pChar(1))
    lineA$=charName$(pChar(1))+" is profiting from a song that I made!"
    lineB$="I want the rights to the song '"+songTitle$(gamAlbum,negVariable)+"'..."
    If negTim>450 And promoReact(2)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(2)=1
   EndIf
   If negTim>650 Then camFoc=1
   If negTim>675 And negTim<975
    Speak(1,0,1) : g=GetGender(pChar(2))
    lineA$="We collaborated on '"+songTitle$(gamAlbum,negVariable)+"'! "+charName$(pChar(2))
    lineB$="worked on it under MY employment so it's MY product..."
    If negTim>775 And promoReact(3)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(3)=1
   EndIf
   If negTim>975 Then camFoc=5
   If negTim>1000 Then negStage=1 : negTim=300
  EndIf
  ;positive verdict
  If negStage=2 And negVerdict=1
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=2
    lineA$=charName$(pChar(2))+", you sacrificed all rights to your work"
    lineB$="when you became an employee of "+charName$(pChar(1))+"!"
   EndIf
   If negTim>625 Then camFoc=pFoc(5)
   If negTim>650 Then negStage=3 : negTim=9975
  EndIf
  ;negative verdict
  If negStage=2 And negVerdict=2
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=1
    lineA$="After listening to the recording, it's clear that"
    lineB$="'"+songTitle$(gamAlbum,negVariable)+"' is the work of "+charName$(pChar(2))+"!"
   EndIf
   If negTim>650 And negTim<950
    Speak(5,0,1) : pFoc(5)=1
    If charged=0 
     PlaySound sCash : charged=1 
     gamBank=gamBank-negPayOff
     songState(gamAlbum,negVariable)=0
    EndIf
    lineA$="I order you to withdraw the song from your playlist"
    lineB$="and pay "+charName$(pChar(2))+" $"+GetFigure$(negPayOff)+" in lost earnings..."
   EndIf
   If negTim>950 Then camFoc=pFoc(5)
   If negTim>975 Then negStage=3 : negTim=9975
  EndIf
 EndIf
 ;7. OLD LABEL CLAIMS RIGHTS TO SONG
 If negTopic=7
  ;statements
  If negStage=0
   If negTim>325 Then camFoc=2
   If negTim>350 And negTim<650
    Speak(2,0,1) : g=GetGender(pChar(1))
    lineA$="The song '"+songTitle$(gamAlbum,negVariable)+"' was recorded while "+charName$(pChar(1))
    lineB$="worked for me at "+fedName$(charFed(pChar(2)))+"! The rights belong to us..."
    If negTim>450 And promoReact(2)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(2)=1
   EndIf
   If negTim>650 Then camFoc=1
   If negTim>675 And negTim<975
    Speak(1,0,1) : g=GetGender(pChar(2))
    lineA$=fedName$(charFed(pChar(2)))+" owned the rights to ME - not my work!"
    lineB$=charName$(pChar(2))+" threw away "+Lower$(His$(g))+" rights when "+Lower$(He$(g))+" released me..."
    If negTim>775 And promoReact(3)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(3)=1
   EndIf
   If negTim>975 Then camFoc=5
   If negTim>1000 Then negStage=1 : negTim=300
  EndIf
  ;positive verdict
  If negStage=2 And negVerdict=1
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=2
    lineA$="If "+charName$(pChar(1))+" is no longer employed by your"
    lineB$="label then "+Lower$(His$(g))+" music has nothing to do with you!"
   EndIf
   If negTim>625 Then camFoc=pFoc(5)
   If negTim>650 Then negStage=3 : negTim=9975
  EndIf
  ;negative verdict
  If negStage=2 And negVerdict=2
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=1
    lineA$="If '"+songTitle$(gamAlbum,negVariable)+"' was created at "+fedName$(charFed(pChar(2)))
    lineB$="then it should remain the property of that label!"
   EndIf
   If negTim>650 And negTim<950
    Speak(5,0,1) : pFoc(5)=1
    If charged=0 
     PlaySound sCash : charged=1 
     gamBank=gamBank-negPayOff
     songState(gamAlbum,negVariable)=0
    EndIf
    lineA$="I order you to withdraw the song from your playlist"
    lineB$="and pay $"+GetFigure$(negPayOff)+" to "+fedName$(charFed(pChar(2)))+" in lost earnings..."
   EndIf
   If negTim>950 Then camFoc=pFoc(5)
   If negTim>975 Then negStage=3 : negTim=9975
  EndIf
 EndIf
 ;8. STRANGER CLAIMS RIGHTS TO SONG
 If negTopic=8
  ;statements
  If negStage=0
   If negTim>325 Then camFoc=2
   If negTim>350 And negTim<650
    Speak(2,0,1) : g=GetGender(pChar(1))
    lineA$="In '"+songTitle$(gamAlbum,negVariable)+"', "+charName$(pChar(1))+" has sampled one of"
    lineB$="MY songs without permission! "+He$(g)+"'s profiting from my work..."
    If negTim>450 And promoReact(2)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(2)=1
   EndIf
   If negTim>650 Then camFoc=1
   If negTim>675 And negTim<975
    Speak(1,0,1) : g=GetGender(pChar(2))
    lineA$="I haven't got a clue what "+charName$(pChar(2))+" is talking about!"
    lineB$="'"+songTitle$(gamAlbum,negVariable)+"' is a fresh composition. Nothing was copied..."
    If negTim>775 And promoReact(3)=0 Then ProduceSound(0,sPopReact(Rnd(2,3)),0,0.25) : promoReact(3)=1
   EndIf
   If negTim>975 Then camFoc=5
   If negTim>1000 Then negStage=1 : negTim=300
  EndIf
  ;positive verdict
  If negStage=2 And negVerdict=1
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=2
    lineA$="Although there are similarities, I'm confident that"
    lineB$="'"+songTitle$(gamAlbum,negVariable)+"' is "+charName$(pChar(1))+"'s own work..."
   EndIf
   If negTim>625 Then camFoc=pFoc(5)
   If negTim>650 Then negStage=3 : negTim=9975
  EndIf
  ;negative verdict
  If negStage=2 And negVerdict=2
   If negTim>325 And negTim<625
    Speak(5,0,1) : pFoc(5)=1
    lineA$="After listening to the recording, it's clear that"
    lineB$="'"+songTitle$(gamAlbum,negVariable)+"' samples "+charName$(pChar(2))+"'s work!"
   EndIf
   If negTim>650 And negTim<950
    Speak(5,0,1) : pFoc(5)=1
    If charged=0 
     PlaySound sCash : charged=1 
     gamBank=gamBank-negPayOff
     songState(gamAlbum,negVariable)=0
    EndIf
    lineA$="I order you to withdraw the song from your playlist"
    lineB$="and pay "+charName$(pChar(2))+" $"+GetFigure$(negPayOff)+" in lost earnings..."
   EndIf
   If negTim>950 Then camFoc=pFoc(5)
   If negTim>975 Then negStage=3 : negTim=9975
  EndIf
 EndIf

 ;INTERRUPT
 If negStage=1
  If negTim>325 And negTim<625
   Speak(5,0,1) : pFoc(5)=0
   lineA$="OK, you can both stop bickering! I'll settle this."
   lineB$="Just give me a minute to think over the facts..."
  EndIf
  If negTim>650 And negTim<950
   Speak(5,0,2) : pFoc(5)=0
   negVerdict=Rnd(1,2)
   lineA$="After hearing each of your statements and reviewing"
   lineB$="the evidence, this court rules in favour of..."
   If negTim>800 And promoReact(4)=0 Then ProduceSound(0,sArtReact(2),0,0.25) : promoReact(4)=1
  EndIf
  If negTim>1025 Then camFoc=negVerdict
  If negTim>1050 And negTim<1200 
   If negVerdict=1 Then pEyes(1)=3 : pEyes(2)=1 : pEyes(3)=3 : pEyes(4)=1
   If negVerdict=2 Then pEyes(1)=1 : pEyes(2)=3 : pEyes(3)=1 : pEyes(4)=3
   If promoReact(5)=0 Then ProduceSound(0,sPopReact(Rnd(1,5)),0,0.25) : promoReact(5)=1
   Outline("..."+charName$(pChar(negVerdict))+"!",rX#(400),rY#(535),30,30,30,250,Rnd(150,220),100)
  EndIf
  If negTim>1200 Then negStage=2 : negTim=300 : camFoc=5
 EndIf
 ;---------- DISPLAY SUBTITLES ----------
 DisplaySubtitles()
 ;cursor
 DrawImage gCursor,MouseX(),MouseY()
 ;mask shaky start
 If gotim=<0 Then Loader("Please Wait","Preparing Court Case") 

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
;effects of win
If negVerdict=1
 charPopularity(gamChar)=charPopularity(gamChar)+1
 charReputation(gamChar)=charReputation(gamChar)+1
 charHappiness(gamChar)=charHappiness(gamChar)+1
 charPopularity(negChar)=charPopularity(negChar)-1
 charReputation(negChar)=charReputation(negChar)-1
 charAttitude(negChar)=charAttitude(negChar)+PursueValue(charAttitude(negChar),30,0)
 charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),30,0)
 gamResult(gamDate)=5 
EndIf
;effects of loss
If negVerdict=2
 charPopularity(gamChar)=charPopularity(gamChar)-1
 charReputation(gamChar)=charReputation(gamChar)-1
 charHappiness(gamChar)=charHappiness(gamChar)+PursueValue(charHappiness(gamChar),30,0) 
 charPopularity(negChar)=charPopularity(negChar)+1 
 charReputation(negChar)=charReputation(negChar)+1 
 charHappiness(negChar)=charHappiness(negChar)+PursueValue(charHappiness(negChar),100,0)
 gamResult(gamDate)=1
EndIf
;become enemies
ChangeRelationship(negChar,gamChar,-1)
;proceed
screen=22
End Function