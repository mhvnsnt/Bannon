;//////////////////////////////////////////////////////////////////////////////
;--------------------------- GRASS ROOTS: ANIMATIONS --------------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------
;//////////////// LOAD ANIMATION SEQUENCES ///////////////////////
;-----------------------------------------------------------------
Function LoadSequences(cyc)
 ;source files
 pSeq(cyc,600)=LoadAnimSeq(p(cyc),"Models/Sequences/Gestures.3ds")
 pSeq(cyc,601)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
 pSeq(cyc,602)=LoadAnimSeq(p(cyc),"Models/Sequences/Goalkeeping.3ds")
 ;0. movement
 pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,601)) ;distant stance
 pSeq(cyc,2)=ExtractAnimSeq(p(cyc),1430,1470,pSeq(cyc,601)) ;close stance
 pSeq(cyc,3)=ExtractAnimSeq(p(cyc),300,360,pSeq(cyc,601)) ;turning
 pSeq(cyc,4)=ExtractAnimSeq(p(cyc),40,100,pSeq(cyc,601)) ;running
 pSeq(cyc,5)=ExtractAnimSeq(p(cyc),1060,1090,pSeq(cyc,601)) ;injured stance
 pSeq(cyc,6)=ExtractAnimSeq(p(cyc),1100,1160,pSeq(cyc,601)) ;injured movement
 pSeq(cyc,7)=ExtractAnimSeq(p(cyc),5530,5570,pSeq(cyc,600)) ;slightly tired
 pSeq(cyc,8)=ExtractAnimSeq(p(cyc),5580,5620,pSeq(cyc,600)) ;extremely tired
 ;10. gestures
 LoadCelebSequence(cyc,10) ;celebration
 pSeq(cyc,11)=ExtractAnimSeq(p(cyc),4450,4490,pSeq(cyc,600)) ;claim
 pSeq(cyc,12)=ExtractAnimSeq(p(cyc),1780,1810,pSeq(cyc,600)) ;protest
 pSeq(cyc,13)=ExtractAnimSeq(p(cyc),2500,2640,pSeq(cyc,602)) ;request space (keeper)
 pSeq(cyc,14)=ExtractAnimSeq(p(cyc),5480,5520,pSeq(cyc,600)) ;request space (outfield)
 pSeq(cyc,15)=ExtractAnimSeq(p(cyc),5830,5940,pSeq(cyc,600)) ;dismay
 LoadTauntSequence(cyc,16) ;taunt
 pSeq(cyc,17)=ExtractAnimSeq(p(cyc),2320,2380,pSeq(cyc,600)) ;celebratory stance
 pSeq(cyc,18)=ExtractAnimSeq(p(cyc),4870,4930,pSeq(cyc,601)) ;celebratory run
 pSeq(cyc,19)=ExtractAnimSeq(p(cyc),5630,5670,pSeq(cyc,600)) ;dive gesture
 ;20. tackling
 pSeq(cyc,20)=ExtractAnimSeq(p(cyc),2530,2685,pSeq(cyc,601)) ;sliding tackle
 pSeq(cyc,21)=ExtractAnimSeq(p(cyc),2910,3000,pSeq(cyc,601)) ;lunging tackle (left)
 pSeq(cyc,22)=ExtractAnimSeq(p(cyc),2810,2900,pSeq(cyc,601)) ;lunging tackle (right)
 pSeq(cyc,23)=ExtractAnimSeq(p(cyc),2695,2800,pSeq(cyc,601)) ;stumble
 pSeq(cyc,24)=ExtractAnimSeq(p(cyc),3010,3180,pSeq(cyc,601)) ;fall onto back
 pSeq(cyc,25)=ExtractAnimSeq(p(cyc),3190,3375,pSeq(cyc,601)) ;fall onto front
 pSeq(cyc,26)=ExtractAnimSeq(p(cyc),4530,4650,pSeq(cyc,601)) ;push
 ;30. standard kicks
 pSeq(cyc,30)=ExtractAnimSeq(p(cyc),2155,2260,pSeq(cyc,601)) ;left shot
 pSeq(cyc,31)=ExtractAnimSeq(p(cyc),2040,2145,pSeq(cyc,601)) ;right shot
 pSeq(cyc,32)=ExtractAnimSeq(p(cyc),2400,2520,pSeq(cyc,601)) ;left pass 
 pSeq(cyc,33)=ExtractAnimSeq(p(cyc),2270,2390,pSeq(cyc,601)) ;right pass 
 ;40. novelty moves
 pSeq(cyc,40)=ExtractAnimSeq(p(cyc),3500,3790,pSeq(cyc,601)) ;horizontal header
 pSeq(cyc,41)=ExtractAnimSeq(p(cyc),3800,3950,pSeq(cyc,601)) ;vertical header
 pSeq(cyc,42)=ExtractAnimSeq(p(cyc),4100,4230,pSeq(cyc,601)) ;left volley
 pSeq(cyc,43)=ExtractAnimSeq(p(cyc),3960,4090,pSeq(cyc,601)) ;right volley
 pSeq(cyc,44)=ExtractAnimSeq(p(cyc),4240,4520,pSeq(cyc,601)) ;scissors kick 
 pSeq(cyc,45)=ExtractAnimSeq(p(cyc),4940,5040,pSeq(cyc,601)) ;crossover kick
 pSeq(cyc,46)=ExtractAnimSeq(p(cyc),2650,2780,pSeq(cyc,602)) ;flick up 
 ;50. goalkeeping
 pSeq(cyc,50)=ExtractAnimSeq(p(cyc),420,480,pSeq(cyc,602)) ;pick up
 pSeq(cyc,51)=ExtractAnimSeq(p(cyc),3385,3490,pSeq(cyc,601)) ;kick out of hands
 pSeq(cyc,52)=ExtractAnimSeq(p(cyc),670,800,pSeq(cyc,602)) ;roll out of hands
 pSeq(cyc,53)=ExtractAnimSeq(p(cyc),2310,2350,pSeq(cyc,602)) ;throw-in stance
 pSeq(cyc,54)=ExtractAnimSeq(p(cyc),2360,2490,pSeq(cyc,602)) ;overhead throw
 pSeq(cyc,55)=ExtractAnimSeq(p(cyc),560,590,pSeq(cyc,602)) ;holding stance
 pSeq(cyc,56)=ExtractAnimSeq(p(cyc),600,660,pSeq(cyc,602)) ;holding movement
 pSeq(cyc,57)=ExtractAnimSeq(p(cyc),2860,2920,pSeq(cyc,602)) ;holding run
 ;60. goalkeeper catches
 pSeq(cyc,60)=ExtractAnimSeq(p(cyc),2220,2300,pSeq(cyc,602)) ;central catch
 pSeq(cyc,61)=ExtractAnimSeq(p(cyc),860,980,pSeq(cyc,602)) ;high catch
 pSeq(cyc,62)=ExtractAnimSeq(p(cyc),1600,1780,pSeq(cyc,602)) ;low dive left
 pSeq(cyc,63)=ExtractAnimSeq(p(cyc),1410,1590,pSeq(cyc,602)) ;low dive right
 pSeq(cyc,64)=ExtractAnimSeq(p(cyc),1200,1400,pSeq(cyc,602)) ;mid dive left
 pSeq(cyc,65)=ExtractAnimSeq(p(cyc),990,1190,pSeq(cyc,602)) ;mid dive right 
 pSeq(cyc,66)=ExtractAnimSeq(p(cyc),2005,2210,pSeq(cyc,602)) ;high dive left
 pSeq(cyc,67)=ExtractAnimSeq(p(cyc),1790,1995,pSeq(cyc,602)) ;high dive right 
 ;70. ball control
 pSeq(cyc,70)=ExtractAnimSeq(p(cyc),4730,4790,pSeq(cyc,601)) ;low receive (left)
 pSeq(cyc,71)=ExtractAnimSeq(p(cyc),4660,4720,pSeq(cyc,601)) ;low receive (right)
 pSeq(cyc,72)=ExtractAnimSeq(p(cyc),4800,4860,pSeq(cyc,601)) ;high receive
End Function

;-----------------------------------------------------------------
;//////////////////// LOAD TAUNT SEQUENCE ////////////////////////
;-----------------------------------------------------------------
Function LoadTauntSequence(cyc,anim)
 move=charTaunt(pChar(cyc))
 If move=1 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1480,1520,pSeq(cyc,601)) ;tall stance
 If move=2 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1650,1690,pSeq(cyc,601)) ;relaxed stance 
 If move=3 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1700,1740,pSeq(cyc,601)) ;feminine stance
 If move=4 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),2390,2450,pSeq(cyc,600)) ;searching
 If move=5 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1780,1810,pSeq(cyc,600)) ;exasperated
 If move=6 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1710,1770,pSeq(cyc,600)) ;explaining
 If move=7 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1980,2040,pSeq(cyc,600)) ;shocked
 If move=8 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),2050,2080,pSeq(cyc,600)) ;surrender
 If move=9 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1860,1890,pSeq(cyc,600)) ;hands on hips
 If move=10 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1900,1930,pSeq(cyc,600)) ;clasped hands
 If move=11 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1940,1970,pSeq(cyc,600)) ;hands behind back
 If move=12 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1820,1850,pSeq(cyc,600)) ;arms folded
 If move=13 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1140,1170,pSeq(cyc,600)) ;shake hands
 If move=14 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),3140,3200,pSeq(cyc,600)) ;rule out
 If move=15 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),3215,3275,pSeq(cyc,600)) ;point at ground 
 If move=16 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),2240,2270,pSeq(cyc,600)) ;point to side 
 If move=17 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4450,4490,pSeq(cyc,600)) ;point forward
 If move=18 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4500,4540,pSeq(cyc,600)) ;shake finger
 If move=19 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),3830,3890,pSeq(cyc,600)) ;pad chest
 If move=20 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),3970,4010,pSeq(cyc,600)) ;two birds!
 If move=21 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4020,4060,pSeq(cyc,600)) ;V signs!
 If move=22 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4400,4440,pSeq(cyc,600)) ;come on
 If move=23 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4550,4590,pSeq(cyc,600)) ;come here
 If move=24 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4740,4820,pSeq(cyc,600)) ;crotch chop
 If move=25 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4970,5010,pSeq(cyc,600)) ;throat slice
 If move=26 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),5020,5080,pSeq(cyc,600)) ;wrist fiddle
 If move=27 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),5340,5400,pSeq(cyc,600)) ;shake fist
 If move=28 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),5410,5470,pSeq(cyc,600)) ;calm down
 If move=29 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),5480,5520,pSeq(cyc,600)) ;go away 
 If move=30 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),5760,5820,pSeq(cyc,600)) ;slow clap
End Function

;-----------------------------------------------------------------
;////////////////// LOAD CELEBRATION SEQUENCE ////////////////////
;-----------------------------------------------------------------
Function LoadCelebSequence(cyc,anim)
 move=charCelebration(pChar(cyc))
 If move=1 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1480,1520,pSeq(cyc,601)) ;tall stance
 If move=2 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1640,1700,pSeq(cyc,600)) ;zombie walk
 If move=3 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1980,2040,pSeq(cyc,600)) ;shocked
 If move=4 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),2050,2080,pSeq(cyc,600)) ;raised hands
 If move=5 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),2090,2120,pSeq(cyc,600)) ;waving
 If move=6 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),1820,1850,pSeq(cyc,600)) ;arms folded
 If move=7 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),2280,2310,pSeq(cyc,600)) ;praying
 If move=8 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),2130,2160,pSeq(cyc,600)) ;salute
 If move=9 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),2320,2380,pSeq(cyc,600)) ;celebrating
 If move=10 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),830,890,pSeq(cyc,600)) ;dancing 
 If move=11 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),3140,3200,pSeq(cyc,600)) ;rule out
 If move=12 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),3550,3610,pSeq(cyc,600)) ;raised arms
 If move=13 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),3620,3680,pSeq(cyc,600)) ;outstretched arms
 If move=14 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),3690,3750,pSeq(cyc,600)) ;one raised arm
 If move=15 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),3760,3820,pSeq(cyc,600)) ;side arm pump
 If move=16 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),3830,3890,pSeq(cyc,600)) ;pat chest
 If move=17 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),3900,3960,pSeq(cyc,600)) ;beat chest 
 If move=18 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4080,4190,pSeq(cyc,600)) ;cupped ear
 If move=19 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4330,4390,pSeq(cyc,600)) ;bicep flex
 If move=20 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4400,4440,pSeq(cyc,600)) ;come on
 If move=21 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4450,4490,pSeq(cyc,600)) ;point forward
 If move=22 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4600,4660,pSeq(cyc,600)) ;overhead arm pump
 If move=23 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4670,4730,pSeq(cyc,600)) ;overhead press
 If move=24 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4740,4820,pSeq(cyc,600)) ;crotch chop
 If move=25 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4830,4890,pSeq(cyc,600)) ;X sign
 If move=26 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4900,4960,pSeq(cyc,600)) ;diamond sign
 If move=27 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),4970,5010,pSeq(cyc,600)) ;throat slice
 If move=28 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),5340,5400,pSeq(cyc,600)) ;shake fist
 If move=29 Then pSeq(cyc,anim)=ExtractAnimSeq(p(cyc),5760,5820,pSeq(cyc,600)) ;applause
End Function

;----------------------------------------------------------------
;////////////////// MANAGE ANIMATIONS ///////////////////////////
;----------------------------------------------------------------
Function Animations(cyc)
 ;---------- 0. MOVEMENT STATES ----------
 ;resting
 If pAnim(cyc)=0
  anim=1
  If BallProximity(cyc,200,0) Then anim=2
  If pInjured(cyc)>0 Then anim=5
  If matchState=1 And matchScoreTim>0 And pTeam(cyc)=pTeam(matchScorer) Then anim=17 : pSpeaking(cyc)=1
  If matchState=99 And pTeam(cyc)=matchWinner Then anim=17 : pSpeaking(cyc)=1
  If ballHeld=cyc Then anim=55
  If ballHeld=cyc And matchState=4 And SpotProximity(pX#(cyc),pZ#(cyc),10) Then anim=53
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   If anim=53 Or pOldAnim(cyc)=14 Then transition=20 Else transition=10
   If anim=17 Then Animate p(cyc),1,1.0,pSeq(cyc,2),1
   Animate p(cyc),1,Rnd(0.1,0.3),pSeq(cyc,anim),transition
   pState(cyc)=anim
  EndIf
  If ballHeld<>cyc
   animB=0
   If pHealth(cyc)<60 And pInjured(cyc)=0 Then animB=7
   If pHealth(cyc)<30 Then animB=8
   If matchState=99 Then restTim=60 Else restTim=30
   If pAnimTim(cyc)=restTim-3 And animB>0 And anim=17 Then Animate p(cyc),1,1.0,pSeq(cyc,2),20
   If pAnimTim(cyc)=restTim And animB>0 Then Animate p(cyc),1,Rnd(0.1,0.3),pSeq(cyc,animB),20
  EndIf
 EndIf
 ;turning to face ball
 If pAnim(cyc)=1
  anim=3
  If pInjured(cyc)>0 Then anim=6
  If ballHeld=cyc Then anim=56
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   Animate p(cyc),1,1.0,pSeq(cyc,anim),10
   pState(cyc)=anim
  EndIf
  If pAnimTim(cyc)>5 And (pA#(cyc)=pTA#(cyc) Or DirPressed(cyc)) Then ChangeAnim(cyc,0)
  pStepTim(cyc)=pStepTim(cyc)+1
 EndIf
 ;running
 If pAnim(cyc)=2
  anim=4 : speeder#=pSpeed#(cyc)*2
  If pInjured(cyc)>0 Then anim=6 : speeder#=pSpeed#(cyc)*3.0
  If matchState=1 And matchScoreTim>0 And pTeam(cyc)=pTeam(matchScorer) Then anim=18 : pSpeaking(cyc)=1
  If matchState=99 And pTeam(cyc)=matchWinner Then anim=18 : pSpeaking(cyc)=1
  If ballHeld=cyc 
   anim=57 : speeder#=pSpeed#(cyc)*2
   If WalkViable(cyc) Then anim=56
  EndIf
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   Animate p(cyc),1,speeder#,pSeq(cyc,anim),10
   pState(cyc)=anim
  EndIf
  If DirPressed(cyc)
   pTA#(cyc)=RequestAngle#(cyc)
   RotateEntity pPivot(cyc),0,pTA#(cyc),0
   If TurnAssist(cyc) Then RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)*2
   If ballPossess=cyc And ballSpot=0 And ballHeld=0
    If SatisfiedAngle(pA#(cyc),pTA#(cyc),90)=0 And BallProximity(cyc,3,0)=0 And ballSpeed#>0 Then ChangeAnim(cyc,72)
   EndIf
  EndIf
  If pAnimTim(cyc)>5 And DirPressed(cyc)=0 Then pTA#(cyc)=pA#(cyc) : ChangeAnim(cyc,0)
  pStepTim(cyc)=pStepTim(cyc)+1
 EndIf
 ;---------- 10. GESTURES ----------
 ;celebration
 If pAnim(cyc)=10
  move=charCelebration(pChar(cyc))
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,celebSpeed#(move),pSeq(cyc,10),15
  randy=Rnd(0,300)
  If pControl(cyc)>0 And DirPressed(cyc) Then randy=0
  If pAnimTim(cyc)=>celebLength(move)/2 And (randy=0 Or matchState=0) Then ChangeAnim(cyc,0)
  If pAnimTim(cyc)=>celebLength(move) Then ChangeAnim(cyc,0)
 EndIf
 ;claim
 If pAnim(cyc)=11
  If pAnimTim(cyc)=0
   Animate p(cyc),1,0.5,pSeq(cyc,11),10
   PointEntity pPivot(cyc),ball
   If matchState=5 Or matchState=6
    For v=1 To no_plays
     If pAnim(v)=23 Or pAnim(v)=24 Then PointEntity pPivot(cyc),p(v)
    Next
   EndIf
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
  EndIf
  If pAnimTim(cyc)=>60 Then ChangeAnim(cyc,0)
 EndIf
 ;protest
 If pAnim(cyc)=12
  If pAnimTim(cyc)=0
   Animate p(cyc),1,0.5,pSeq(cyc,12),10
   PointEntity pPivot(cyc),ball 
   If matchState=5 Or matchState=6
    For v=1 To no_plays
     If pAnim(v)=23 Or pAnim(v)=24 Then PointEntity pPivot(cyc),p(v)
    Next
   EndIf
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
  EndIf
  If pAnimTim(cyc)=>60 Then ChangeAnim(cyc,0)
 EndIf  
 ;request space (keeper)
 If pAnim(cyc)=13
  If pAnimTim(cyc)=0
   Animate p(cyc),1,0.75,pSeq(cyc,13),10
   PointEntity pPivot(cyc),p(NearestEnemy(cyc))
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
  EndIf
  If pAnimTim(cyc)=>185 Or (pAnimTim(cyc)=>60 And Isolated(cyc,50)) Then ChangeAnim(cyc,0)
 EndIf
 ;request space (outfield)
 If pAnim(cyc)=14
  If pAnimTim(cyc)=0
   Animate p(cyc),1,0.5,pSeq(cyc,14),15
   PointEntity pPivot(cyc),p(NearestEnemy(cyc))
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
  EndIf
  If pAnimTim(cyc)=>120 Or (pAnimTim(cyc)=>60 And Isolated(cyc,50)) Then ChangeAnim(cyc,0)
 EndIf  
 ;dismay
 If pAnim(cyc)=15
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,0.5,pSeq(cyc,15),10
  randy=Rnd(0,400)
  If pControl(cyc)>0 And DirPressed(cyc) Then randy=0
  If pAnimTim(cyc)=>110 And (randy=0 Or matchState=0 Or LegalMan(cyc)) Then ChangeAnim(cyc,0)
  If pAnimTim(cyc)=>220 Then ChangeAnim(cyc,0)
  DropBall(cyc,0)
 EndIf
 ;taunt
 If pAnim(cyc)=16
  move=charTaunt(pChar(cyc))
  If pAnimTim(cyc)=0
   Animate p(cyc),1,tauntSpeed#(move),pSeq(cyc,16),15
   PointEntity pPivot(cyc),p(NearestEnemy(cyc))
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
  EndIf
  If pAnimTim(cyc)=>tauntLength(move)/3
   If pControl(cyc)>0 And DirPressed(cyc) Then ChangeAnim(cyc,0)
   If BallProximity(cyc,100,0) And matchState=0 Then ChangeAnim(cyc,0)
   If Isolated(cyc,50) Then ChangeAnim(cyc,0)
  EndIf
  If pAnimTim(cyc)=>tauntLength(move) Then ChangeAnim(cyc,0)
 EndIf
 ;dive protest
 If pAnim(cyc)=17
  If pAnimTim(cyc)=0
   Animate p(cyc),3,1.0,pSeq(cyc,19),10
   For v=1 To no_plays
    If pAnim(v)=23 Or pAnim(v)=24 Then PointEntity pPivot(cyc),p(v)
   Next
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
  EndIf
  If pAnimTim(cyc)=40 Then Animate p(cyc),1,0.5,pSeq(cyc,12),10
  If pAnimTim(cyc)=>100 Then ChangeAnim(cyc,0)
 EndIf
 ;---------- 20. TACKLING ----------
 ;sliding tackle
 If pAnim(cyc)=20
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.0,pSeq(cyc,20),5
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   pSting(cyc)=1
  EndIf 
  If pAnimTim(cyc)<20
   PointEntity pPivot(cyc),ball
   tA#=CleanAngle#(EntityYaw(pPivot(cyc)))
   If SatisfiedAngle(pA#(cyc),tA#,10)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,10)
  EndIf
  If pAnimTim(cyc)=14 Then ProduceSound(p(cyc),sSwing,20000,0.2)
  If pAnimTim(cyc)=15 Then ProduceSound(p(cyc),sFall,20000,0.2) : pHealth(cyc)=pHealth(cyc)-1
  If pAnimTim(cyc)<60 And BallProximity(cyc,6,0)=0
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)+(pSpeed#(cyc)/2)
  EndIf
  If pAnimTim(cyc)=>20 And pAnimTim(cyc)=<45
   If BallProximity(cyc,25,1) And ballY#<pY#(cyc)+10 And pSting(cyc)=1
    If BallRange(cyc,6)
     If ballOldPossess>0 And FoulViable(ballOldPossess) Then TackleReaction(cyc,ballOldPossess)
     Pop(pTeam(cyc),Rnd(2,8),0) : RiskApplause(5)
     CreateSpurt(ballX#,ballY#,ballZ#,10,5)
     ballSpeed#=Rnd(pSpeed#(cyc)/2,pSpeed#(cyc)*3.0)
     ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,Rnd(0.3,0.5))
     ballGravity#=Rnd(0.0,2.0) : ballA#=pA#(cyc)+Rnd(-45,45)
     SpinBall(ballSpeed#*3)
     pSting(cyc)=0 : ballLastPossess=cyc
    EndIf
   EndIf
   If pSting(cyc)=1
    For v=1 To no_plays
     If cyc<>v And PlayerProximity(cyc,v,20,1) And FoulViable(v)
      If PlayerRange(cyc,v,5) Then TackleReaction(cyc,v)
     EndIf
    Next
   EndIf
  EndIf
  If pAnimTim(cyc)>77 Then ChangeAnim(cyc,0)
 EndIf
 ;lunging tackle
 If pAnim(cyc)=21
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.0,pSeq(cyc,21+ClosestLeg(cyc)),5
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   pSting(cyc)=1
  EndIf 
  If pAnimTim(cyc)<15
   PointEntity pPivot(cyc),ball
   tA#=CleanAngle#(EntityYaw(pPivot(cyc)))
   If SatisfiedAngle(pA#(cyc),tA#,10)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,10)
  EndIf
  If pAnimTim(cyc)=14 Then ProduceSound(p(cyc),sSwing,20000,0.2) : pHealth(cyc)=pHealth(cyc)-1
  If pAnimTim(cyc)<30 And BallProximity(cyc,6,0)=0
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)+(pSpeed#(cyc)/3)
  EndIf
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<25
   If BallProximity(cyc,20,1) And ballY#<pY#(cyc)+10 And pSting(cyc)=1
    If BallRange(cyc,5)
     If ballOldPossess>0 And FoulViable(ballOldPossess) Then ChangeAnim(ballOldPossess,22)
     Pop(pTeam(cyc),Rnd(2,8),crowdVolMin#)
     CreateSpurt(ballX#,ballY#,ballZ#,10,5)
     ballSpeed#=Rnd(pSpeed#(cyc)/2,pSpeed#(cyc)*2.0)
     ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,Rnd(0.2,0.4))
     ballGravity#=Rnd(0.0,2.0) : ballA#=Rnd(0,360)
     SpinBall(ballSpeed#*3)
     pSting(cyc)=0 : ballLastPossess=cyc
    EndIf
   EndIf
   If pSting(cyc)=1
    For v=1 To no_plays
     If cyc<>v And PlayerProximity(cyc,v,15,1) And FoulViable(v)
      If PlayerRange(cyc,v,4) Then ChangeAnim(v,22)
     EndIf
    Next
   EndIf
  EndIf
  If pAnimTim(cyc)>45 Then ChangeAnim(cyc,0)
 EndIf
 ;stumble
 If pAnim(cyc)=22
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,2.0,pSeq(cyc,23),5
  If pAnimTim(cyc)=5 
   ProduceSound(p(cyc),sPain(Rnd(1,2)),GetVoice(cyc),Rnd(0.2,0.5))
   ScarArea(cyc,0,0,0,5) : pHealth(cyc)=pHealth(cyc)-1
  EndIf
  If pAnimTim(cyc)<40
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)/2
  EndIf
  If pAnimTim(cyc)>52 Then ChangeAnim(cyc,0)
  pStepTim(cyc)=pStepTim(cyc)+1
  DropBall(cyc,20)
 EndIf
 ;fall onto back
 If pAnim(cyc)=23
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,1.0,pSeq(cyc,24),5
  If pAnimTim(cyc)=5 Then ProduceSound(p(cyc),sPain(Rnd(2,3)),GetVoice(cyc),0)
  If pAnimTim(cyc)<70
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,-pSpeed#(cyc)/2
  EndIf
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<30 Then RiskFoul(cyc,15)
  If pAnimTim(cyc)=25 Then RiskInjury(cyc,1)
  If pAnimTim(cyc)=35
   Pop(0,Rnd(2,8),0)
   If pDived(cyc)=1 Then Pop(0,3,0) : Pop(0,7,0) : Pop(0,8,0)
   ProduceSound(p(cyc),sFall,22050,0.5)
   ProduceSound(p(cyc),sPain(Rnd(1,2)),GetVoice(cyc),0.5)
   ScarArea(cyc,0,0,0,1)
   pHealth(cyc)=pHealth(cyc)-5
  EndIf
  If pAnimTim(cyc)>170 Then ChangeAnim(cyc,0)
  DropBall(cyc,30)
 EndIf
 ;fall onto front
 If pAnim(cyc)=24
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,1.5,pSeq(cyc,25),5
  If pAnimTim(cyc)=5 Then ProduceSound(p(cyc),sPain(Rnd(2,3)),GetVoice(cyc),0)
  If pAnimTim(cyc)<66
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
  EndIf
  If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<30 Then RiskFoul(cyc,15)
  If pAnimTim(cyc)=30 Then RiskInjury(cyc,1)
  If pAnimTim(cyc)=40
   Pop(0,Rnd(2,8),0)
   If pDived(cyc)=1 Then Pop(0,3,0) : Pop(0,7,0) : Pop(0,8,0)
   ProduceSound(p(cyc),sFall,22050,0.5)
   ProduceSound(p(cyc),sPain(Rnd(1,2)),GetVoice(cyc),0.5)
   ScarArea(cyc,0,0,0,1)
   pHealth(cyc)=pHealth(cyc)-5
  EndIf
  If pAnimTim(cyc)>123 Then ChangeAnim(cyc,0)
  DropBall(cyc,30)
 EndIf
 ;push
 If pAnim(cyc)=25
  v=NearestEnemy(cyc)
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.0,pSeq(cyc,26),5
   PointEntity pPivot(cyc),p(v)
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   pSting(cyc)=1
  EndIf 
  If pAnimTim(cyc)<45 And pSting(cyc)=1
   PointEntity pPivot(cyc),p(v)
   tA#=CleanAngle#(EntityYaw(pPivot(cyc)))
   If SatisfiedAngle(pA#(cyc),tA#,5)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
  EndIf
  If pAnimTim(cyc)<45 And PlayerProximity(cyc,v,10,0)=0 And pSting(cyc)=1
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
  EndIf
  If pAnimTim(cyc)=22 Then ProduceSound(p(cyc),sSwing,20000,0.2)
  If pAnimTim(cyc)=>25 And pAnimTim(cyc)=<35 And pSting(cyc)=1
   If PlayerProximity(cyc,v,20,1) And FoulViable(v)
    If PlayerRange(cyc,v,6) 
     If SatisfiedAngle(pA#(cyc),pA#(v),90)
      ChangeAnim(v,24) : pA#(v)=pA#(cyc)
     Else
      ChangeAnim(v,23) : pA#(v)=pA#(cyc)+180
     EndIf
     Pop(0,Rnd(2,8),0)
     pHealth(cyc)=pHealth(cyc)-1
     pHealth(v)=pHealth(v)-2
     pFouler(v)=cyc : pDived(v)=0
     pSting(cyc)=0
    EndIf
   EndIf
  EndIf
  If pAnimTim(cyc)>60 Then ChangeAnim(cyc,0)
 EndIf
 ;---------- 30. STANDARD KICKS ----------
 ;shoot
 If pAnim(cyc)=30
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,1.75,pSeq(cyc,30+ClosestLeg(cyc)),5
   If ballOldPossess=cyc Then ballSpeed#=ballSpeed#/2
   If pOldAnim(cyc)<>33 Then pCharge#(cyc)=3.0
   If matchState=3 Then pChargeTarget#(cyc)=PredictPower#(cyc,0)
   ballCurl#=0 : pSting(cyc)=1
  EndIf
  If pAnimTim(cyc)<18 And cyc<>ballLastPossess And BallProximity(cyc,6,0)=0
   PointEntity pPivot(cyc),ball
   tA#=CleanAngle#(EntityYaw(pPivot(cyc)))
   If SatisfiedAngle(pA#(cyc),tA#,10)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,10)
   If BallProximity(cyc,10,1) Then ballA#=pA#(cyc) : ballSpeed#=ballSpeed#/2
  EndIf
  If pAnimTim(cyc)<42 And BallProximity(cyc,6,0)=0
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
  EndIf
  If DirPressed(cyc) And pAnimTim(cyc)<36
   curver#=RequestAngle#(cyc)
   If SatisfiedAngle(pA#(cyc),curver#,45)=0 Then ballCurl#=ballCurl#+ReachAngle#(pA#(cyc),curver#,Float(charAccuracy(pChar(cyc)))/3500)
  EndIf
  If pAnimTim(cyc)<18 And pCharge#(cyc)<6.0
   If (cShoot(cyc)=1 And pControl(cyc)>0) Or (pControl(cyc)=0 And pCharge#(cyc)<pChargeTarget#(cyc)) Then pCharge#(cyc)=pCharge#(cyc)+0.2
  EndIf
  If pAnimTim(cyc)=14 Then ProduceSound(p(cyc),sSwing,20000,pCharge#(cyc)/15)
  If pAnimTim(cyc)=>18 And pAnimTim(cyc)=<30 
   If BallProximity(cyc,pAnimTim(cyc)-13,1) And ballY#<pY#(cyc)+15 And pSting(cyc)=1
    If BallRange(cyc,10) Or BallProximity(cyc,3,1)
     Pop(pTeam(cyc),Rnd(4,5),0)
     CreateSpurt(ballX#,ballY#,ballZ#,10,5)
     ballSpeed#=pCharge#(cyc) : ballGravity#=Rnd(pCharge#(cyc)/10,pCharge#(cyc)-(pCharge#(cyc)/5))
     If ballSpot=cyc And matchState<>6 Then ballGravity#=Rnd(pCharge#(cyc)/5,pCharge#(cyc)-(pCharge#(cyc)/5))
     AddPower(cyc)
     ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,ballSpeed#/8)
     accuracy#=(100-charAccuracy(pChar(cyc)))/2
     ballA#=pA#(cyc)+Rnd(-accuracy#,accuracy#) : SpinBall(ballSpeed#*3)
     If ballLastPossess<>cyc Then TargetVolley(cyc,45)
     If ballSpot=cyc And SpotProximity(ballX#,ballZ#,30) Then ballSpot=0
     If matchState=6 Then ballPenTim=100
     pSting(cyc)=0 : ballLastPossess=cyc : ballKickTim=Rnd(5,30)
     pHealth(cyc)=pHealth(cyc)-1
    EndIf
   EndIf
  EndIf
  If pAnimTim(cyc)>45 And DirPressed(cyc) Then ChangeAnim(cyc,0)
  If pAnimTim(cyc)>60 Then ChangeAnim(cyc,0)
 EndIf
 ;pass
 If pAnim(cyc)=31
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.5,pSeq(cyc,32+ClosestLeg(cyc)),5
   If ballOldPossess=cyc Then ballSpeed#=ballSpeed#/2
   If pOldAnim(cyc)<>34 Then pCharge#(cyc)=1.5
   ;If matchState=-1 Then pCharge#(cyc)=pCharge#(cyc)-(pCharge#(cyc)/5)
   ballCurl#=0 : pSting(cyc)=1
  EndIf
  If pAnimTim(cyc)<14 And cyc<>ballLastPossess And BallProximity(cyc,6,0)=0
   PointEntity pPivot(cyc),ball
   tA#=CleanAngle#(EntityYaw(pPivot(cyc)))
   If SatisfiedAngle(pA#(cyc),tA#,10)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,10)
   If BallProximity(cyc,10,1) Then ballA#=pA#(cyc) : ballSpeed#=ballSpeed#/2
  EndIf
  If pAnimTim(cyc)<35 And BallProximity(cyc,6,0)=0
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)/2
  EndIf
  If DirPressed(cyc) And pAnimTim(cyc)<28
   curver#=RequestAngle#(cyc)
   If SatisfiedAngle(pA#(cyc),curver#,45)=0 Then ballCurl#=ballCurl#+ReachAngle#(pA#(cyc),curver#,Float(charAccuracy(pChar(cyc)))/3500)
  EndIf
  If pAnimTim(cyc)<14 And pCharge#(cyc)<6.0 And matchState=>0
   If (cPass(cyc)=1 And pControl(cyc)>0) Or (pControl(cyc)=0 And pCharge#(cyc)<pChargeTarget#(cyc)) Then pCharge#(cyc)=pCharge#(cyc)+0.2
  EndIf
  If pAnimTim(cyc)=10 Then ProduceSound(p(cyc),sSwing,20000,pCharge#(cyc)/15)
  If pAnimTim(cyc)=>14 And pAnimTim(cyc)=<28
   If BallProximity(cyc,pAnimTim(cyc)-9,1) And ballY#<pY#(cyc)+15 And pSting(cyc)=1
    If BallRange(cyc,10) Or BallProximity(cyc,3,1)
     CreateSpurt(ballX#,ballY#,ballZ#,10,5)
     ballSpeed#=pCharge#(cyc) : ballGravity#=Rnd(-(pCharge#(cyc)/2),pCharge#(cyc)/2)
     AddPower(cyc)
     ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,ballSpeed#/8)
     accuracy#=(100-charAccuracy(pChar(cyc)))/2
     ballA#=pA#(cyc)+Rnd(-accuracy#,accuracy#) : SpinBall(ballSpeed#*3)
     If ballSpot=cyc And SpotProximity(ballX#,ballZ#,30) Then ballSpot=0
     If matchState=6 Then ballPenTim=100
     pSting(cyc)=0 : ballLastPossess=cyc : ballKickTim=Rnd(5,30)
     If matchState=-1 Then ballKickTim=0
     pHealth(cyc)=pHealth(cyc)-1
    EndIf
   EndIf
  EndIf
  If pAnimTim(cyc)>38 And DirPressed(cyc) Then ChangeAnim(cyc,0)
  If pAnimTim(cyc)>48 Then ChangeAnim(cyc,0)
 EndIf 
 ;lob
 If pAnim(cyc)=32
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,1.75,pSeq(cyc,30+ClosestLeg(cyc)),5
   If ballOldPossess=cyc Then ballSpeed#=ballSpeed#/2
   If pOldAnim(cyc)<>35 Then pCharge#(cyc)=2.0
   ballCurl#=0 : pSting(cyc)=1
  EndIf
  If pAnimTim(cyc)<18 And cyc<>ballLastPossess And BallProximity(cyc,6,0)=0
   PointEntity pPivot(cyc),ball
   tA#=CleanAngle#(EntityYaw(pPivot(cyc)))
   If SatisfiedAngle(pA#(cyc),tA#,10)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,10)
   If BallProximity(cyc,10,1) Then ballA#=pA#(cyc) : ballSpeed#=ballSpeed#/2
  EndIf
  If pAnimTim(cyc)<42 And BallProximity(cyc,6,0)=0
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
  EndIf
  If DirPressed(cyc) And pAnimTim(cyc)<36
   curver#=RequestAngle#(cyc)
   If SatisfiedAngle(pA#(cyc),curver#,45)=0 Then ballCurl#=ballCurl#+ReachAngle#(pA#(cyc),curver#,Float(charAccuracy(pChar(cyc)))/3500)
  EndIf
  If pAnimTim(cyc)<18 And pCharge#(cyc)<6.0
   If (cLob(cyc)=1 And pControl(cyc)>0) Or (pControl(cyc)=0 And pCharge#(cyc)<pChargeTarget#(cyc)) Then pCharge#(cyc)=pCharge#(cyc)+0.175
  EndIf
  If pAnimTim(cyc)=14 Then ProduceSound(p(cyc),sSwing,20000,pCharge#(cyc)/15)
  If pAnimTim(cyc)=>18 And pAnimTim(cyc)=<30
   If BallProximity(cyc,pAnimTim(cyc)-13,1) And ballY#<pY#(cyc)+15 And pSting(cyc)=1
    If BallRange(cyc,10) Or BallProximity(cyc,3,1)
     CreateSpurt(ballX#,ballY#,ballZ#,10,5)
     ballSpeed#=Rnd(pCharge#(cyc)-(pCharge#(cyc)/5),pCharge#(cyc)) : ballGravity#=pCharge#(cyc)
     If FindCross(cyc)>0 Then ballSpeed#=pCharge#(cyc) : ballGravity#=pCharge#(cyc)
     AddPower(cyc)
     ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,ballSpeed#/8)
     accuracy#=(100-charAccuracy(pChar(cyc)))/2
     ballA#=pA#(cyc)+Rnd(-accuracy#,accuracy#) : SpinBall(ballSpeed#*3)
     If ballSpot=cyc And SpotProximity(ballX#,ballZ#,30) Then ballSpot=0
     If matchState=6 Then ballPenTim=100
     ballKickTim=Rnd(5,30) : ballLobTim=100
     pSting(cyc)=0 : ballLastPossess=cyc
     pHealth(cyc)=pHealth(cyc)-1
    EndIf
   EndIf
  EndIf
  If pAnimTim(cyc)>45 And DirPressed(cyc) Then ChangeAnim(cyc,0)
  If pAnimTim(cyc)>60 Then ChangeAnim(cyc,0)
 EndIf
 ;turn into shot
 If pAnim(cyc)=33
  If matchState=3 Then offset#=100 Else offset#=0
  If teamSide(pTeam(cyc))=1 Then goalX#=wPitchX2#-offset# Else goalX#=wPitchX1#+offset#
  PositionEntity dummy,goalX#,ballY#,wGoalZ#-70
  PointEntity pPivot(cyc),dummy
  goalA1#=CleanAngle#(EntityYaw(pPivot(cyc)))
  PositionEntity dummy,goalX#,ballY#,wGoalZ#+70
  PointEntity pPivot(cyc),dummy
  goalA2#=CleanAngle#(EntityYaw(pPivot(cyc)))
  ranger#=GetDiff#(goalA1#,goalA2#)/2
  If teamSide(pTeam(cyc))=1 Then pTA#(cyc)=goalA1#+ranger#
  If teamSide(pTeam(cyc))=2 Then pTA#(cyc)=goalA2#+ranger#
  If matchState=6 And pControl(cyc)=0
   randy=Rnd(1,2)
   If randy=1 Then spray=Rnd(5,50)
   If randy=2 Then spray=Rnd(-50,-5)
   If teamSide(pTeam(cyc))=1 Then pTA#(cyc)=270+spray
   If teamSide(pTeam(cyc))=2 Then pTA#(cyc)=90+spray
   ranger#=MakePositive#(spray)/2
  EndIf
  If ranger#<5 Then ranger#=5
  If SatisfiedAngle(pA#(cyc),pTA#(cyc),ranger#)=0 
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,pDefSpeed#(cyc)*2,pSeq(cyc,4),10
   pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),ranger#) 
   If SatisfiedAngle(pA#(cyc),pTA#(cyc),ranger#*3)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),ranger#*2)
   PositionEntity ball,pX#(cyc),ballY#,pZ#(cyc)
   RotateEntity ball,0,pA#(cyc),0
   MoveEntity ball,0,0,5
   ballPossess=cyc : ballA#=pTA#(cyc)
   ballSpeed#=0 : ballGravity#=0
   ballKickTim=20
  EndIf
  If pAnimTim(cyc)=0 Then pCharge#(cyc)=2.0
  If cShoot(cyc)=1 And pCharge#(cyc)<3.0 Then pCharge#(cyc)=pCharge#(cyc)+0.2
  If SatisfiedAngle(pA#(cyc),pTA#(cyc),ranger#) Or pAnimTim(cyc)>50 Then ChangeAnim(cyc,30) : ballSpeed#=0.5
  pStepTim(cyc)=pStepTim(cyc)+1
 EndIf
 ;turn into pass/lob
 If pAnim(cyc)=34 Or pAnim(cyc)=35
  If pAnimTim(cyc)=0
   ResetDummy(NearestPlayer(cyc))
   PointEntity pPivot(cyc),dummy
   pTA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
  EndIf
  ranger#=5
  If SatisfiedAngle(pA#(cyc),pTA#(cyc),ranger#)=0 
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,pDefSpeed#(cyc)*2,pSeq(cyc,4),10
   pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),ranger#) 
   If SatisfiedAngle(pA#(cyc),pTA#(cyc),ranger#*3)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),ranger#*3) 
   PositionEntity ball,pX#(cyc),ballY#,pZ#(cyc)
   RotateEntity ball,0,pA#(cyc),0
   MoveEntity ball,0,0,5
   ballPossess=cyc : ballA#=pTA#(cyc)
   ballSpeed#=0 : ballGravity#=0
   ballKickTim=20
  EndIf
  If pAnim(cyc)=34 And pAnimTim(cyc)=0 Then pCharge#(cyc)=1.5
  If pAnim(cyc)=34 And cPass(cyc)=1 And pCharge#(cyc)<3.0 Then pCharge#(cyc)=pCharge#(cyc)+0.1
  If pAnim(cyc)=35 And pAnimTim(cyc)=0 Then pCharge#(cyc)=2.0
  If pAnim(cyc)=35 And cLob(cyc)=1 And pCharge#(cyc)<3.0 Then pCharge#(cyc)=pCharge#(cyc)+0.2
  If SatisfiedAngle(pA#(cyc),pTA#(cyc),ranger#) Or pAnimTim(cyc)>50 
   If pAnim(cyc)=34 Then ChangeAnim(cyc,31) : ballSpeed#=0.5
   If pAnim(cyc)=35 Then ChangeAnim(cyc,32) : ballSpeed#=0.5
  EndIf
  pStepTim(cyc)=pStepTim(cyc)+1
 EndIf
 ;---------- 40. AERIAL MOVES ----------
 ;horizontal header
 If pAnim(cyc)=40
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,3.0,pSeq(cyc,40),5
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   pCharge#(cyc)=2.0 : ballCurl#=0
   pSting(cyc)=1
  EndIf 
  If pAnimTim(cyc)<40
   PointEntity pPivot(cyc),ball
   tA#=CleanAngle#(EntityYaw(pPivot(cyc)))
   If SatisfiedAngle(pA#(cyc),tA#,5)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
  EndIf
  If pAnimTim(cyc)=16 Then ProduceSound(p(cyc),sSwing,20000,0.2)
  If pAnimTim(cyc)<60
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
   If pAnimTim(cyc)=>10 And pAnimTim(cyc)=<40
    If BallProximity(cyc,15,0)=0 Then MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)/2
    If BallProximity(cyc,30,0)=0 Then MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)/2
   EndIf
  EndIf
  If pAnimTim(cyc)<16 And pCharge#(cyc)<6.0
   If (ActionPressed(cyc) And pControl(cyc)>0) Or (pControl(cyc)=0 And pCharge#(cyc)<pChargeTarget#(cyc)) Then pCharge#(cyc)=pCharge#(cyc)+0.25
  EndIf
  If pAnimTim(cyc)=>16 And pAnimTim(cyc)=<43 And pSting(cyc)=1 
   limb=FindChild(p(cyc),"Hair_Short")
   If LimbProximity(limb,10+ballSpeed#)
    Pop(pTeam(cyc),Rnd(2,8),0)
    CreateSpurt(ballX#,ballY#,ballZ#,10,5)
    ballSpeed#=pCharge#(cyc)/2 : ballGravity#=Rnd(0.0,pCharge#(cyc)/2)
    AddPower(cyc)
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,ballSpeed#/8)
    TargetVolley(cyc,45) : SpinBall(ballSpeed#*3)
    pSting(cyc)=0 : ballLastPossess=cyc : ballKickTim=Rnd(0,20)
   EndIf
  EndIf
  If pAnimTim(cyc)=43
   ProduceSound(p(cyc),sFall,20000,0.5)
   ProduceSound(p(cyc),sPain(Rnd(1,2)),GetVoice(cyc),Rnd(0.1,0.4))
   ScarArea(cyc,0,0,0,5) : pHealth(cyc)=pHealth(cyc)-3
  EndIf
  If pAnimTim(cyc)>96 Then ChangeAnim(cyc,0)
 EndIf
 ;vertical header
 If pAnim(cyc)=41
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.5,pSeq(cyc,41),1
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   pCharge#(cyc)=2.0 : ballCurl#=0
   pSting(cyc)=1
  EndIf 
  If pAnimTim(cyc)<36
   PointEntity pPivot(cyc),ball
   tA#=CleanAngle#(EntityYaw(pPivot(cyc)))
   If SatisfiedAngle(pA#(cyc),tA#,5)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
   If BallProximity(cyc,6,0)=0
    RotateEntity pPivot(cyc),0,pA#(cyc),0
    MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
   EndIf
  EndIf
  If pAnimTim(cyc)=14 Then ProduceSound(p(cyc),sSwing,20000,0.2)
  If pAnimTim(cyc)<14 And pCharge#(cyc)<6.0
   If (ActionPressed(cyc) And pControl(cyc)>0) Or (pControl(cyc)=0 And pCharge#(cyc)<pChargeTarget#(cyc)) Then pCharge#(cyc)=pCharge#(cyc)+0.25
  EndIf
  If pAnimTim(cyc)=>14 And pAnimTim(cyc)=<32 And pSting(cyc)=1
   limb=FindChild(p(cyc),"Hair_Short")
   If LimbProximity(limb,10+ballSpeed#)
    Pop(pTeam(cyc),Rnd(2,8),0)
    CreateSpurt(ballX#,ballY#,ballZ#,10,5)
    ballSpeed#=pCharge#(cyc)/2 : ballGravity#=Rnd(0.0,pCharge#(cyc)/2)
    AddPower(cyc)
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,ballSpeed#/8)
    TargetVolley(cyc,45) : SpinBall(ballSpeed#*3)
    pSting(cyc)=0 : ballLastPossess=cyc : ballKickTim=Rnd(0,20)
   EndIf
  EndIf
  If pAnimTim(cyc)=36 Then ProduceSound(p(cyc),sFall,20000,0.4) : pHealth(cyc)=pHealth(cyc)-1
  If pAnimTim(cyc)>56 Then ChangeAnim(cyc,0)
 EndIf
 ;left/right volley
 If pAnim(cyc)=42 Or pAnim(cyc)=43
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.5,pSeq(cyc,pAnim(cyc)),5
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   pCharge#(cyc)=2.0 : ballCurl#=0
   pSting(cyc)=1
  EndIf 
  If pAnimTim(cyc)<28
   PointEntity pPivot(cyc),ball
   tA#=CleanAngle#(EntityYaw(pPivot(cyc)))
   If SatisfiedAngle(pA#(cyc),tA#,5)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
   If BallProximity(cyc,6,0)=0
    RotateEntity pPivot(cyc),0,pA#(cyc),0
    MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
   EndIf
  EndIf
  If pAnimTim(cyc)=16 Then ProduceSound(p(cyc),sSwing,20000,0.2)
  If pAnimTim(cyc)<16 And pCharge#(cyc)<6.0
   If (ActionPressed(cyc) And pControl(cyc)>0) Or (pControl(cyc)=0 And pCharge#(cyc)<pChargeTarget#(cyc)) Then pCharge#(cyc)=pCharge#(cyc)+0.15
  EndIf
  If pAnimTim(cyc)=>16 And pAnimTim(cyc)=<28 And pSting(cyc)=1
   If pAnim(cyc)=42 Then limb=FindChild(p(cyc),"L_Foot")
   If pAnim(cyc)=43 Then limb=FindChild(p(cyc),"R_Foot")
   If LimbProximity(limb,12+ballSpeed#) Or BallProximity(cyc,6,1)
    Pop(pTeam(cyc),Rnd(2,8),0)
    CreateSpurt(ballX#,ballY#,ballZ#,10,5)
    ballSpeed#=pCharge#(cyc) : ballGravity#=Rnd(-(pCharge#(cyc)/2),pCharge#(cyc)/2)
    AddPower(cyc)
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,ballSpeed#/8)
    TargetVolley(cyc,45) : SpinBall(ballSpeed#*3)
    pSting(cyc)=0 : ballLastPossess=cyc : ballKickTim=Rnd(0,20)
    pHealth(cyc)=pHealth(cyc)-1
   EndIf
  EndIf
  If pAnimTim(cyc)>52 Then ChangeAnim(cyc,0)
 EndIf 
 ;scissors kick
 If pAnim(cyc)=44
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.5,pSeq(cyc,44),5
   pCharge#(cyc)=2.0 : ballCurl#=0
   pSting(cyc)=1
  EndIf 
  If pAnimTim(cyc)<58
   PointEntity pPivot(cyc),ball
   tA#=CleanAngle#(EntityYaw(pPivot(cyc))+180)
   If SatisfiedAngle(pA#(cyc),tA#,5)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
   If BallProximity(cyc,3,0)=0
    ResetDummy(cyc)
    PointEntity dummy,ball
    RotateEntity pPivot(cyc),0,EntityYaw(dummy),0
    MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
    If BallProximity(cyc,15,0)=0 Then MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)/2
    If BallProximity(cyc,30,0)=0 Then MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)/2
   EndIf
  EndIf
  If pAnimTim(cyc)=35 Then ProduceSound(p(cyc),sSwing,20000,0.2)
  If pAnimTim(cyc)<35 And pCharge#(cyc)<6.0
   If (ActionPressed(cyc) And pControl(cyc)>0) Or (pControl(cyc)=0 And pCharge#(cyc)<pChargeTarget#(cyc)) Then pCharge#(cyc)=pCharge#(cyc)+0.05
  EndIf
  If pAnimTim(cyc)=>35 And pAnimTim(cyc)=<58 And pSting(cyc)=1
   limb=FindChild(p(cyc),"R_Foot")
   If LimbProximity(limb,20+ballSpeed#)
    Pop(pTeam(cyc),Rnd(2,8),0)
    CreateSpurt(ballX#,ballY#,ballZ#,10,5)
    ballSpeed#=pCharge#(cyc) : ballGravity#=Rnd(-(pCharge#(cyc)/2),pCharge#(cyc)/2)
    AddPower(cyc)
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,ballSpeed#/8)
    TargetVolley(cyc,20) : SpinBall(ballSpeed#*3)
    pSting(cyc)=0 : ballLastPossess=cyc : ballKickTim=Rnd(0,20)
   EndIf
  EndIf
  If pAnimTim(cyc)=58
   ProduceSound(p(cyc),sFall,20000,0.5)
   ProduceSound(p(cyc),sPain(Rnd(1,2)),GetVoice(cyc),Rnd(0.1,0.4))
   ScarArea(cyc,0,0,0,5) : pHealth(cyc)=pHealth(cyc)-3
  EndIf
  If pAnimTim(cyc)>112 Then ChangeAnim(cyc,0)
 EndIf 
 ;crossover kick
 If pAnim(cyc)=45
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.0,pSeq(cyc,45),5
   If ballOldPossess=cyc Then ballSpeed#=ballSpeed#/2
   pCharge#(cyc)=1.5 : pChargeTarget#(cyc)=Rnd(0.2,0.7)
   ballCurl#=0 : pSting(cyc)=1
  EndIf
  If pAnimTim(cyc)<20 And BallProximity(cyc,4,0)=0
   PointEntity pPivot(cyc),ball
   tA#=CleanAngle#(EntityYaw(pPivot(cyc)))
   If SatisfiedAngle(pA#(cyc),tA#,10)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
  EndIf
  If pAnimTim(cyc)<40 And BallProximity(cyc,1,0)=0
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)/2
   If BallProximity(cyc,6,0)=0 Then MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)/2
  EndIf
  If DirPressed(cyc) And pAnimTim(cyc)<35
   curver#=RequestAngle#(cyc)
   If SatisfiedAngle(pA#(cyc),curver#,45)=0 Then ballCurl#=ballCurl#+ReachAngle#(pA#(cyc),curver#,Float(charAccuracy(pChar(cyc)))/3500)
  EndIf
  If pAnimTim(cyc)<20 And pCharge#(cyc)<6.0 And matchState=>0
   If (ActionPressed(cyc) And pControl(cyc)>0) Or (pControl(cyc)=0 And pCharge#(cyc)<pChargeTarget#(cyc)) Then pCharge#(cyc)=pCharge#(cyc)+0.125
  EndIf
  If pAnimTim(cyc)=15 Then ProduceSound(p(cyc),sSwing,20000,pCharge#(cyc)/5)
  If pAnimTim(cyc)=20 Then ProduceSound(p(cyc),sFall,20000,0.1)
  If pAnimTim(cyc)=>20 And pAnimTim(cyc)=<35
   range=pAnimTim(cyc)-18
   If range>10 Then range=10
   If BallProximity(cyc,range,1) And ballY#<pY#(cyc)+15 And pSting(cyc)=1
    If BallRange(cyc,range/2) Or BallProximity(cyc,3,1)
     Pop(pTeam(cyc),Rnd(2,8),0)
     CreateSpurt(ballX#,ballY#,ballZ#,10,5)
     ballSpeed#=pCharge#(cyc) : ballGravity#=Rnd(-(pCharge#(cyc)/2),pCharge#(cyc)/2)
     AddPower(cyc)
     ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,ballSpeed#/8)
     accuracy#=(100-charAccuracy(pChar(cyc)))/2
     ballA#=pA#(cyc)+Rnd(-accuracy#,accuracy#) : SpinBall(ballSpeed#*3)
     If ballSpot=cyc And SpotProximity(ballX#,ballZ#,30) Then ballSpot=0
     If matchState=6 Then ballPenTim=100
     pSting(cyc)=0 : ballLastPossess=cyc : ballKickTim=Rnd(5,30)
     pHealth(cyc)=pHealth(cyc)-1
    EndIf
   EndIf
  EndIf
  If pAnimTim(cyc)>50 Then ChangeAnim(cyc,0)
 EndIf
 ;flick up
 If pAnim(cyc)=46
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,2.5,pSeq(cyc,46),0
  If pAnimTim(cyc)<34
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)/4
  EndIf
  If pAnimTim(cyc)<25
   limb=FindChild(p(cyc),"Ball")
   PositionEntity ball,EntityX(limb,1),EntityY(limb,1),EntityZ(limb,1)
   ballA#=pA#(cyc) : ballSpeed#=0 : ballGravity#=0
  EndIf
  If pAnimTim(cyc)=7 Or pAnimTim(cyc)=13 Or pAnimTim(cyc)=19 Then ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,Rnd(0.0,0.3))
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=20 Then ProduceSound(p(cyc),sSwing,20000,Rnd(0.1,0.4))
  If pAnimTim(cyc)=25
   Pop(pTeam(cyc),Rnd(2,8),0)
   ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,0.2)    
   CreateSpurt(ballX#,ballY#,ballZ#,10,5)
   ballSpeed#=Rnd(1.0,2.0) : ballGravity#=3.0
   ballA#=pA#(cyc)+Rnd(-45,45) : SpinBall(30)
   If ballSpot=cyc And SpotProximity(ballX#,ballZ#,30) Then ballSpot=0
   If matchState=6 Then ballPenTim=100 
   ballLastPossess=cyc : ballKickTim=30
   pHealth(cyc)=pHealth(cyc)-1
  EndIf
  If pAnimTim(cyc)=34 Then ProduceSound(p(cyc),sFall,20000,0.4)
  If pAnimTim(cyc)>48 Then ChangeAnim(cyc,0)
 EndIf 
 ;---------- 50. GOALKEEPING ----------
 ;pick up ball
 If pAnim(cyc)=50
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.0,pSeq(cyc,50),5
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   pSting(cyc)=1
  EndIf
  If pAnimTim(cyc)=8 Then ProduceSound(p(cyc),sSwing,20000,0.075)
  If pAnimTim(cyc)<15 And ballHeld=0
   PointEntity pPivot(cyc),ball
   tA#=CleanAngle#(EntityYaw(pPivot(cyc)))
   If SatisfiedAngle(pA#(cyc),tA#,5)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
   If BallProximity(cyc,6,0)=0
    RotateEntity pPivot(cyc),0,pA#(cyc),0
    MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
    If BallProximity(cyc,15,0)=0 Then MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
   EndIf
  EndIf 
  If pAnimTim(cyc)=>20-(ballSpeed#*2) And pAnimTim(cyc)=<25
   If ballHeld=0 And BallProximity(cyc,15+teamKeepLevel(pTeam(cyc))+ballSpeed#,0) And ballY#=<pY#(cyc)+20
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,0.1)
    If ballOldPossess>0 And FoulViable(ballOldPossess) Then TackleReaction(cyc,ballOldPossess)
    pHealth(cyc)=pHealth(cyc)-1
    ballHeld=cyc
   EndIf
  EndIf
  If pAnimTim(cyc)>30 Then ChangeAnim(cyc,0)
 EndIf
 ;place ball
 If pAnim(cyc)=51
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,-2.0,pSeq(cyc,50),5
  If pAnimTim(cyc)=8 Then ProduceSound(p(cyc),sSwing,20000,0.075)
  If pAnimTim(cyc)=18 Then DropBall(cyc,0) : ballSpeed#=0.3
  If pAnimTim(cyc)>30 Then ChangeAnim(cyc,0)
 EndIf
 ;kick out of hands
 If pAnim(cyc)=52
  If pAnimTim(cyc)=0 
   If pControl(cyc)=0
    pChargeTarget#(cyc)=Rnd(4.0,6.0)
    If teamSide(pTeam(cyc))=1 Then goalX#=wPitchX2# Else goalX#=wPitchX1#
    PositionEntity dummy,goalX#,pY#(cyc),Rnd(wPitchZ1#+50,wPitchZ2#-50)
    If matchType=>2 And matchType=<4 Then pChargeTarget#(cyc)=Rnd(2.5,3.5)
    randy=Rnd(0,1)
    If randy=0 And teamCount(pTeam(cyc))=2
     nearest=NearestPlayer(cyc)
     PositionEntity dummy,pX#(nearest),pY#(nearest),pZ#(nearest)
     pChargeTarget#(cyc)=PredictPower#(cyc,1)
    EndIf 
    PointEntity pPivot(cyc),dummy
    pTA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   EndIf
   If pControl(cyc)>0
    If (teamSide(pTeam(cyc))=1 And SatisfiedAngle(pA#(cyc),270,90)=0) Or (teamSide(pTeam(cyc))=2 And SatisfiedAngle(pA#(cyc),90,90)=0)
     PointEntity pPivot(cyc),p(teamKeeper(teamRival(pTeam(cyc))))
     pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
    EndIf
   EndIf
   Animate p(cyc),1,1.5,pSeq(cyc,51),5
   pCharge#(cyc)=1.8 : ballCurl#=0
   If pControl(cyc)>0 And ballHeldTim>500 And matchState=0 Then pCharge#(cyc)=Rnd(3.5,5.0)
  EndIf
  If pAnimTim(cyc)<46 And InsideArea(pX#(cyc),pZ#(cyc))=teamSide(pTeam(cyc))
   If pControl(cyc)=0
    If SatisfiedAngle(pA#(cyc),pTA#(cyc),5)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),5)
    If SatisfiedAngle(pA#(cyc),pTA#(cyc),30)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),30)
   EndIf
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
  EndIf
  If pControl(cyc)>0 And DirPressed(cyc) And pAnimTim(cyc)<46
   curver#=RequestAngle#(cyc)
   If SatisfiedAngle(pA#(cyc),curver#,45)=0 Then ballCurl#=ballCurl#+ReachAngle#(pA#(cyc),curver#,Float(charAccuracy(pChar(cyc)))/3500)
  EndIf
  If pAnimTim(cyc)<30 And pCharge#(cyc)<6.0
   If (cShoot(cyc)=1 And pControl(cyc)>0) Or (pControl(cyc)=0 And pCharge#(cyc)<pChargeTarget#(cyc)) Then pCharge#(cyc)=pCharge#(cyc)+0.11
  EndIf
  If pAnimTim(cyc)=14 Then ProduceSound(p(cyc),sSwing,20000,pCharge#(cyc)/15)
  If pAnimTim(cyc)=29 
   CreateSpurt(ballX#,ballY#,ballZ#,10,5)
   ballSpeed#=pCharge#(cyc) : ballGravity#=Rnd(pCharge#(cyc)/2,pCharge#(cyc))
   AddPower(cyc)
   ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,ballSpeed#/8)
   accuracy#=(100-charAccuracy(pChar(cyc)))/2
   ballA#=pA#(cyc)+Rnd(-accuracy#,accuracy#) : SpinBall(ballSpeed#*3)
   ballHeld=0 : ballKickTim=Rnd(5,20)
   pHealth(cyc)=pHealth(cyc)-1
  EndIf
  If pAnimTim(cyc)>60 And DirPressed(cyc) Then ChangeAnim(cyc,0)
  If pAnimTim(cyc)>70 Then ChangeAnim(cyc,0)
 EndIf
 ;roll out of hands
 If pAnim(cyc)=53 Or pAnim(cyc)=54
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.0,pSeq(cyc,52),5
   pCharge#(cyc)=1.5 : ballCurl#=0
   If teamSide(pTeam(cyc))=1 And SatisfiedAngle(pA#(cyc),270,90)=0 Then pAnim(cyc)=54
   If teamSide(pTeam(cyc))=2 And SatisfiedAngle(pA#(cyc),90,90)=0 Then pAnim(cyc)=54
   If pAnim(cyc)=54
    If teamCount(pTeam(cyc))>1
     ResetDummy(NearestPlayer(cyc))
    Else
     If teamSide(pTeam(cyc))=1 Then PositionEntity dummy,wPitchX2#,pY#(cyc),Rnd(wPitchZ1#+50,wPitchZ2#-50)
     If teamSide(pTeam(cyc))=2 Then PositionEntity dummy,wPitchX1#,pY#(cyc),Rnd(wPitchZ1#+50,wPitchZ2#-50)
    EndIf
    PointEntity pPivot(cyc),dummy
    pTA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   EndIf
  EndIf
  If pAnimTim(cyc)<45
   If pAnim(cyc)=54 And SatisfiedAngle(pA#(cyc),pTA#(cyc),5)=0 
    pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),5) 
    If SatisfiedAngle(pA#(cyc),pTA#(cyc),15)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),15) 
   EndIf
   If InsideArea(pX#(cyc),pZ#(cyc))=teamSide(pTeam(cyc))
    RotateEntity pPivot(cyc),0,pA#(cyc),0
    MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)/2
   EndIf
  EndIf
  If pControl(cyc)>0 And DirPressed(cyc) And pAnimTim(cyc)<45
   curver#=RequestAngle#(cyc)
   If SatisfiedAngle(pA#(cyc),curver#,45)=0 Then ballCurl#=ballCurl#+ReachAngle#(pA#(cyc),curver#,0.015)
  EndIf
  If pAnimTim(cyc)<35 And pCharge#(cyc)<6.0
   If (cPass(cyc)=1 And pControl(cyc)>0) Or (pControl(cyc)=0 And pCharge#(cyc)<pChargeTarget#(cyc)) Then pCharge#(cyc)=pCharge#(cyc)+0.05
  EndIf
  If pAnimTim(cyc)=22 Then ProduceSound(p(cyc),sSwing,20000,pCharge#(cyc)/15)
  If pAnimTim(cyc)=35 
   ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,0.3)
   ballSpeed#=pCharge#(cyc) : ballGravity#=0.0
   accuracy#=(100-charAccuracy(pChar(cyc)))/6
   ballA#=pA#(cyc)+Rnd(-accuracy#,accuracy#) : SpinBall(ballSpeed#*3)
   ballHeld=0 : ballKickTim=Rnd(5,20)
   pHealth(cyc)=pHealth(cyc)-1
  EndIf
  If pAnimTim(cyc)>55 And DirPressed(cyc) Then ChangeAnim(cyc,0)
  If pAnimTim(cyc)>65 Then ChangeAnim(cyc,0)
 EndIf
 ;overhead throw
 If pAnim(cyc)=55
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.0,pSeq(cyc,54),5
   pCharge#(cyc)=1.5 : ballCurl#=0
   pChargeTarget#(cyc)=PredictPower#(cyc,2)
  EndIf
  If pControl(cyc)>0 And DirPressed(cyc) And pAnimTim(cyc)<45
   curver#=RequestAngle#(cyc)
   If SatisfiedAngle(pA#(cyc),curver#,45)=0 Then ballCurl#=ballCurl#+ReachAngle#(pA#(cyc),curver#,0.015)
  EndIf
  If pAnimTim(cyc)<35 And pCharge#(cyc)<6.0
   If (ActionPressed(cyc) And pControl(cyc)>0) Or (pControl(cyc)=0 And pCharge#(cyc)<pChargeTarget#(cyc)) Then pCharge#(cyc)=pCharge#(cyc)+0.055
  EndIf
  If pAnimTim(cyc)=20 Then ProduceSound(p(cyc),sSwing,20000,pCharge#(cyc)/10)
  If pAnimTim(cyc)=36 
   ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,0.3)
   ballSpeed#=pCharge#(cyc) : ballGravity#=pCharge#(cyc)-(pCharge#(cyc)/3)
   ballA#=pA#(cyc) : SpinBall(ballSpeed#*3)
   ballHeld=0 : ballSpot=0 : ballKickTim=Rnd(5,20) 
   pHealth(cyc)=pHealth(cyc)-1
  EndIf
  If pAnimTim(cyc)>65 Then ChangeAnim(cyc,0) : matchState=0
 EndIf
 ;---------- 60. GOALKEEPER CATCHES ----------
 ;central catch
 If pAnim(cyc)=60
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.0,pSeq(cyc,60),5
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   pSting(cyc)=1
  EndIf
  If pAnimTim(cyc)<15 And ballHeld=0
   PointEntity pPivot(cyc),ball
   tA#=CleanAngle#(EntityYaw(pPivot(cyc)))
   If SatisfiedAngle(pA#(cyc),tA#,5)=0 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
   If BallProximity(cyc,6,0)=0
    RotateEntity pPivot(cyc),0,pA#(cyc),0
    MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
    If BallProximity(cyc,15,0)=0 Then MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
   EndIf
  EndIf 
  If pAnimTim(cyc)=>5 And pAnimTim(cyc)=<30 And ballLastPossess<>cyc
   If ballHeld=0 And BallProximity(cyc,(keepRange(teamKeepLevel(pTeam(cyc)))+5)+ballSpeed#,0) And ballY#=>pY#(cyc)+10 And ballY#<pY#(cyc)+35
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,Rnd(0.2,0.4))
    Pop(pTeam(cyc),Rnd(2,8),0) : RiskApplause(3)
    pHealth(cyc)=pHealth(cyc)-1
    ballHeld=cyc
   EndIf
  EndIf
  If pAnimTim(cyc)>35 Then ChangeAnim(cyc,0)
 EndIf
 ;high catch
 If pAnim(cyc)=61
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.0,pSeq(cyc,61),5
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   randy=Rnd(0,10*teamKeepLevel(pTeam(cyc)))
   If ballPenTim>0 Then randy=Rnd(0,1)
   If randy=<0 Then pSting(cyc)=0 Else pSting(cyc)=1
  EndIf
  If pAnimTim(cyc)<50 And ballHeld=0
   PointEntity pPivot(cyc),ball
   tA#=CleanAngle#(EntityYaw(pPivot(cyc)))
   If SatisfiedAngle(pA#(cyc),tA#,5)=0 And pSting(cyc)=1 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
   If BallProximity(cyc,6,0)=0
    RotateEntity pPivot(cyc),0,tA#,0
    MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
    If BallProximity(cyc,15,0)=0 Then MoveEntity pPivot(cyc),0,0,pSpeed#(cyc)
   EndIf
  EndIf 
  If pAnimTim(cyc)=20 Then ProduceSound(p(cyc),sSwing,20000,0.2)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<40 And ballHeld=0 And ballLastPossess<>cyc And pSting(cyc)=1
   capacity#=(keepRange(teamKeepLevel(pTeam(cyc)))+2)+ballSpeed#
   If LimbProximity(FindChild(p(cyc),"R_Palm"),capacity#) Or LimbProximity(FindChild(p(cyc),"L_Palm"),capacity#)
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,Rnd(0.3,0.5))
    Pop(pTeam(cyc),Rnd(2,8),0) : RiskApplause(3)
    ballHeld=cyc
   EndIf
  EndIf
  If pAnimTim(cyc)=50 Then ProduceSound(p(cyc),sFall,20000,0.4) : pHealth(cyc)=pHealth(cyc)-3
  If pAnimTim(cyc)>60 Then ChangeAnim(cyc,0)
  DropBall(cyc,charSkill(pChar(cyc))*teamKeepLevel(pTeam(cyc)))
 EndIf
 ;low dive left
 If pAnim(cyc)=62
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.0,pSeq(cyc,62),5
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   randy=Rnd(0,10*teamKeepLevel(pTeam(cyc)))
   If ballPenTim>0 Then randy=Rnd(0,1)
   If randy=<0 Then pSting(cyc)=0 Else pSting(cyc)=1
  EndIf
  If pAnimTim(cyc)<55
   If ballHeld=0 And BallProximity(cyc,8,0)=0
    PointEntity pPivot(cyc),ball
    tA#=CleanAngle#(EntityYaw(pPivot(cyc))-90)
    If SatisfiedAngle(pA#(cyc),tA#,5)=0 And pSting(cyc)=1 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
   EndIf
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),-(pSpeed#(cyc)/2),0,0
   If BallProximity(cyc,10,0)=0 Then MoveEntity pPivot(cyc),-pSpeed#(cyc),0,0
   If BallProximity(cyc,30,0)=0 Then MoveEntity pPivot(cyc),-pSpeed#(cyc),0,0
  EndIf 
  If pAnimTim(cyc)=20 Then ProduceSound(p(cyc),sSwing,20000,0.2)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<45 And ballHeld=0 And ballLastPossess<>cyc And pSting(cyc)=1
   If LimbProximity(FindChild(p(cyc),"L_Palm"),keepRange(teamKeepLevel(pTeam(cyc)))+ballSpeed#)
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,Rnd(0.3,0.5))
    Pop(pTeam(cyc),Rnd(2,8),0) : RiskApplause(3)
    If ballOldPossess>0 And FoulViable(ballOldPossess) Then TackleReaction(cyc,ballOldPossess)
    ballHeld=cyc
   EndIf
  EndIf
  If pAnimTim(cyc)=40
   ProduceSound(p(cyc),sFall,20000,0.5)
   ProduceSound(p(cyc),sPain(Rnd(1,2)),GetVoice(cyc),Rnd(0.2,0.5))
   ScarArea(cyc,0,0,0,5) : pHealth(cyc)=pHealth(cyc)-5
  EndIf
  If pAnimTim(cyc)>90 Then ChangeAnim(cyc,0)
  DropBall(cyc,charSkill(pChar(cyc))*teamKeepLevel(pTeam(cyc)))
 EndIf
 ;low dive right
 If pAnim(cyc)=63
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.0,pSeq(cyc,63),5
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   randy=Rnd(0,10*teamKeepLevel(pTeam(cyc)))
   If ballPenTim>0 Then randy=Rnd(0,1)
   If randy=<0 Then pSting(cyc)=0 Else pSting(cyc)=1
  EndIf
  If pAnimTim(cyc)<55
   If ballHeld=0 And BallProximity(cyc,8,0)=0
    PointEntity pPivot(cyc),ball
    tA#=CleanAngle#(EntityYaw(pPivot(cyc))+90)
    If SatisfiedAngle(pA#(cyc),tA#,5)=0 And pSting(cyc)=1 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
   EndIf
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),pSpeed#(cyc)/2,0,0
   If BallProximity(cyc,10,0)=0 Then MoveEntity pPivot(cyc),pSpeed#(cyc),0,0
   If BallProximity(cyc,30,0)=0 Then MoveEntity pPivot(cyc),pSpeed#(cyc),0,0
  EndIf 
  If pAnimTim(cyc)=20 Then ProduceSound(p(cyc),sSwing,20000,0.2)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<45 And ballHeld=0 And ballLastPossess<>cyc And pSting(cyc)=1
   If LimbProximity(FindChild(p(cyc),"R_Palm"),keepRange(teamKeepLevel(pTeam(cyc)))+ballSpeed#)
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,Rnd(0.3,0.5))
    Pop(pTeam(cyc),Rnd(2,8),0) : RiskApplause(3)
    If ballOldPossess>0 And FoulViable(ballOldPossess) Then TackleReaction(cyc,ballOldPossess)
    ballHeld=cyc
   EndIf
  EndIf
  If pAnimTim(cyc)=40
   ProduceSound(p(cyc),sFall,20000,0.5)
   ProduceSound(p(cyc),sPain(Rnd(1,2)),GetVoice(cyc),Rnd(0.2,0.5))
   ScarArea(cyc,0,0,0,5) : pHealth(cyc)=pHealth(cyc)-5
  EndIf
  If pAnimTim(cyc)>90 Then ChangeAnim(cyc,0)
  DropBall(cyc,charSkill(pChar(cyc))*teamKeepLevel(pTeam(cyc)))
 EndIf
 ;mid dive left
 If pAnim(cyc)=64
  If pAnimTim(cyc)=0
   Animate p(cyc),1,2.0,pSeq(cyc,64),5
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   randy=Rnd(0,10*teamKeepLevel(pTeam(cyc)))
   If ballPenTim>0 Then randy=Rnd(0,1)
   If randy=<0 Then pSting(cyc)=0 Else pSting(cyc)=1
  EndIf
  If pAnimTim(cyc)<65
   If ballHeld=0 And BallProximity(cyc,8,0)=0
    PointEntity pPivot(cyc),ball
    tA#=CleanAngle#(EntityYaw(pPivot(cyc))-90)
    If SatisfiedAngle(pA#(cyc),tA#,5)=0 And pSting(cyc)=1 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
   EndIf
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),-(pSpeed#(cyc)/2),0,0
   If BallProximity(cyc,10,0)=0 Then MoveEntity pPivot(cyc),-pSpeed#(cyc),0,0
   If BallProximity(cyc,30,0)=0 Then MoveEntity pPivot(cyc),-pSpeed#(cyc),0,0
  EndIf 
  If pAnimTim(cyc)=20 Then ProduceSound(p(cyc),sSwing,20000,0.2)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<55 And ballHeld=0 And ballLastPossess<>cyc And pSting(cyc)=1
   If LimbProximity(FindChild(p(cyc),"L_Palm"),keepRange(teamKeepLevel(pTeam(cyc)))+ballSpeed#)
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,Rnd(0.3,0.5))
    Pop(pTeam(cyc),Rnd(2,8),0) : RiskApplause(3)
    ballHeld=cyc
   EndIf
  EndIf
  If pAnimTim(cyc)=50
   ProduceSound(p(cyc),sFall,20000,0.5)
   ProduceSound(p(cyc),sPain(Rnd(1,2)),GetVoice(cyc),Rnd(0.2,0.5))
   ScarArea(cyc,0,0,0,5) : pHealth(cyc)=pHealth(cyc)-5
  EndIf
  If pAnimTim(cyc)>100 Then ChangeAnim(cyc,0)
  DropBall(cyc,charSkill(pChar(cyc))*teamKeepLevel(pTeam(cyc)))
 EndIf
 ;mid dive right
 If pAnim(cyc)=65
  If pAnimTim(cyc)=0
   Animate p(cyc),1,2.0,pSeq(cyc,65),5
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   randy=Rnd(0,10*teamKeepLevel(pTeam(cyc)))
   If ballPenTim>0 Then randy=Rnd(0,1)
   If randy=<0 Then pSting(cyc)=0 Else pSting(cyc)=1
  EndIf
  If pAnimTim(cyc)<65
   If ballHeld=0 And BallProximity(cyc,8,0)=0
    PointEntity pPivot(cyc),ball
    tA#=CleanAngle#(EntityYaw(pPivot(cyc))+90)
    If SatisfiedAngle(pA#(cyc),tA#,5)=0 And pSting(cyc)=1 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
   EndIf
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),pSpeed#(cyc)/2,0,0
   If BallProximity(cyc,10,0)=0 Then MoveEntity pPivot(cyc),pSpeed#(cyc),0,0 
   If BallProximity(cyc,30,0)=0 Then MoveEntity pPivot(cyc),pSpeed#(cyc),0,0
  EndIf 
  If pAnimTim(cyc)=20 Then ProduceSound(p(cyc),sSwing,20000,0.2)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<55 And ballHeld=0 And ballLastPossess<>cyc And pSting(cyc)=1
   If LimbProximity(FindChild(p(cyc),"R_Palm"),keepRange(teamKeepLevel(pTeam(cyc)))+ballSpeed#)
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,Rnd(0.3,0.5))
    Pop(pTeam(cyc),Rnd(2,8),0) : RiskApplause(3)
    ballHeld=cyc
   EndIf
  EndIf
  If pAnimTim(cyc)=50
   ProduceSound(p(cyc),sFall,20000,0.5)
   ProduceSound(p(cyc),sPain(Rnd(1,2)),GetVoice(cyc),Rnd(0.2,0.5))
   ScarArea(cyc,0,0,0,5) : pHealth(cyc)=pHealth(cyc)-5
  EndIf
  If pAnimTim(cyc)>100 Then ChangeAnim(cyc,0)
  DropBall(cyc,charSkill(pChar(cyc))*teamKeepLevel(pTeam(cyc)))
 EndIf
 ;high dive left
 If pAnim(cyc)=66
  If pAnimTim(cyc)=0
   Animate p(cyc),1,2.0,pSeq(cyc,66),5
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   randy=Rnd(0,10*teamKeepLevel(pTeam(cyc)))
   If ballPenTim>0 Then randy=Rnd(0,1)
   If randy=<0 Then pSting(cyc)=0 Else pSting(cyc)=1
  EndIf
  If pAnimTim(cyc)<67
   If ballHeld=0 And BallProximity(cyc,8,0)=0
    PointEntity pPivot(cyc),ball
    tA#=CleanAngle#(EntityYaw(pPivot(cyc))-90)
    If SatisfiedAngle(pA#(cyc),tA#,5)=0 And pSting(cyc)=1 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
   EndIf
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),-(pSpeed#(cyc)/2),0,0
   If BallProximity(cyc,10,0)=0 Then MoveEntity pPivot(cyc),-pSpeed#(cyc),0,0
   If BallProximity(cyc,30,0)=0 Then MoveEntity pPivot(cyc),-pSpeed#(cyc),0,0
  EndIf 
  If pAnimTim(cyc)=20 Then ProduceSound(p(cyc),sSwing,20000,0.2)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<57 And ballHeld=0 And ballLastPossess<>cyc And pSting(cyc)=1
   If LimbProximity(FindChild(p(cyc),"L_Palm"),keepRange(teamKeepLevel(pTeam(cyc)))+ballSpeed#)
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,Rnd(0.3,0.5))
    Pop(pTeam(cyc),Rnd(2,8),0) : RiskApplause(3)
    ballHeld=cyc
   EndIf
  EndIf
  If pAnimTim(cyc)=52
   ProduceSound(p(cyc),sFall,20000,0.5)
   ProduceSound(p(cyc),sPain(Rnd(1,2)),GetVoice(cyc),Rnd(0.2,0.5))
   ScarArea(cyc,0,0,0,5) : pHealth(cyc)=pHealth(cyc)-5
  EndIf
  If pAnimTim(cyc)>102 Then ChangeAnim(cyc,0)
  DropBall(cyc,charSkill(pChar(cyc))*teamKeepLevel(pTeam(cyc)))
 EndIf
 ;high dive right
 If pAnim(cyc)=67
  If pAnimTim(cyc)=0
   Animate p(cyc),1,2.0,pSeq(cyc,67),5
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc))) 
   randy=Rnd(0,10*teamKeepLevel(pTeam(cyc)))
   If ballPenTim>0 Then randy=Rnd(0,1)
   If randy=<0 Then pSting(cyc)=0 Else pSting(cyc)=1
  EndIf
  If pAnimTim(cyc)<67
   If ballHeld=0 And BallProximity(cyc,8,0)=0
    PointEntity pPivot(cyc),ball
    tA#=CleanAngle#(EntityYaw(pPivot(cyc))+90)
    If SatisfiedAngle(pA#(cyc),tA#,5)=0 And pSting(cyc)=1 Then pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),tA#,5)
   EndIf
   RotateEntity pPivot(cyc),0,pA#(cyc),0
   MoveEntity pPivot(cyc),pSpeed#(cyc)/2,0,0
   If BallProximity(cyc,10,0)=0 Then MoveEntity pPivot(cyc),pSpeed#(cyc),0,0
   If BallProximity(cyc,30,0)=0 Then MoveEntity pPivot(cyc),pSpeed#(cyc),0,0
  EndIf 
  If pAnimTim(cyc)=20 Then ProduceSound(p(cyc),sSwing,20000,0.2)
  If pAnimTim(cyc)=>15 And pAnimTim(cyc)=<57 And ballHeld=0 And ballLastPossess<>cyc And pSting(cyc)=1
   If LimbProximity(FindChild(p(cyc),"R_Palm"),keepRange(teamKeepLevel(pTeam(cyc)))+ballSpeed#)
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,Rnd(0.3,0.5))
    Pop(pTeam(cyc),Rnd(2,8),0) : RiskApplause(3)
    ballHeld=cyc
   EndIf
  EndIf
  If pAnimTim(cyc)=52 
   ProduceSound(p(cyc),sFall,20000,0.5)
   ProduceSound(p(cyc),sPain(Rnd(1,2)),GetVoice(cyc),Rnd(0.2,0.5))
   ScarArea(cyc,0,0,0,5) : pHealth(cyc)=pHealth(cyc)-5
  EndIf
  If pAnimTim(cyc)>102 Then ChangeAnim(cyc,0)
  DropBall(cyc,charSkill(pChar(cyc))*teamKeepLevel(pTeam(cyc)))
 EndIf
 ;---------- 70. BALL CONTROL ----------
 ;low receive
 If pAnim(cyc)=70
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,3.0,pSeq(cyc,70+ClosestLeg(cyc)),1
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   If ballPossess=cyc 
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,Rnd(0.05,0.2))
    ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,0.3)
    ballSpeed#=ballSpeed#/2 : ballA#=pA#(cyc)+180 : SpinBall(3)
   EndIf
  EndIf
  If pAnimTim(cyc)>8 Then ChangeAnim(cyc,0)
  ballKickTim=5
 EndIf
 ;high receive
 If pAnim(cyc)=71
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.5,pSeq(cyc,72),3
   PointEntity pPivot(cyc),ball
   pA#(cyc)=CleanAngle#(EntityYaw(pPivot(cyc)))
   If ballPossess=cyc 
    ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,Rnd(0.05,0.2))
    ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,0.3)
    PositionEntity ball,pX#(cyc),ballY#,pZ#(cyc)
    ballSpeed#=ballSpeed#/2 : ballGravity#=0.8
    ballKickTim=10 : ballA#=pA#(cyc) : SpinBall(3)
   EndIf
  EndIf
  If pAnimTim(cyc)>8 Then ChangeAnim(cyc,0)
  ballKickTim=10
 EndIf
 ;turn on spot
 If pAnim(cyc)=72
  If pAnimTim(cyc)=0 
   Animate p(cyc),1,2.0,pSeq(cyc,70+ClosestLeg(cyc)),1
   ProduceSound(p(cyc),sImpact(Rnd(1,6)),optBallPitch,0.1)
   ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,0.3)
   SpinBall(3)
  EndIf
  If DirPressed(cyc) Then pTA#(cyc)=RequestAngle#(cyc)
  pA#(cyc)=pA#(cyc)+ReachAngle#(pA#(cyc),pTA#(cyc),10)
  If cyc=ballLastPossess
   ballSpeed#=0 : ballA#=pA#(cyc)
   If ballX#<pX#(cyc) Then ballX#=ballX#+2
   If ballX#>pX#(cyc) Then ballX#=ballX#-2
   If ballZ#<pZ#(cyc) Then ballZ#=ballZ#+2
   If ballZ#>pZ#(cyc) Then ballZ#=ballZ#-2
   PositionEntity ball,ballX#,ballY#,ballZ#
  EndIf
  If pAnimTim(cyc)>5 
   If SatisfiedAngle(pA#(cyc),pTA#(cyc),10) Or cyc<>ballLastPossess Then ChangeAnim(cyc,0)
  EndIf
 EndIf
 ;INCREMENTATION
 pAnimTim(cyc)=pAnimTim(cyc)+1
End Function

;--------------------------------------------------------------
;////////////////// RELATED FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;CHANGE ANIMATION
Function ChangeAnim(cyc,anim)
 pOldAnim(cyc)=pAnim(cyc)
 pAnim(cyc)=anim
 If pOldAnim(cyc)>anim Then pAnimTim(cyc)=-1 Else pAnimTim(cyc)=0
End Function

;IMMEDIATE TRANSITION
Function SharpTransition(cyc,anim,offset#)
 ;honour current co-ords
 pX#(cyc)=EntityX(pLimb(cyc,30),1)
 pZ#(cyc)=EntityZ(pLimb(cyc,30),1)
 If offset#=0 Then pA#(cyc)=EntityYaw(pLimb(cyc,30),1)
 If offset#>0 Then pA#(cyc)=pA#(cyc)+offset# 
 pA#(cyc)=CleanAngle#(pA#(cyc)) 
 pTA#(cyc)=pA#(cyc)
 ;update old values
 pOldX#(cyc)=pX#(cyc) : pOldZ#(cyc)=pZ#(cyc)
 ;immediate transition 
 Animate p(cyc),1,1,pSeq(cyc,anim),0
End Function

;POINT HEAD
Function PointHead(cyc,entity)
 ;identify limbs involved
 limb=FindChild(p(cyc),"Head")
 source=FindChild(p(cyc),"Body")
 ;stabilize and point
 RotateEntity limb,EntityPitch(source),EntityYaw(source),EntityRoll(source) 
 PointEntity limb,entity
 ;X limitations
 If EntityPitch(limb)<EntityPitch(source)-60 Then RotateEntity limb,EntityPitch(source)-60,EntityYaw(limb),EntityRoll(limb)
 If EntityPitch(limb)>EntityPitch(source)+10 Then RotateEntity limb,EntityPitch(source)+10,EntityYaw(limb),EntityRoll(limb)
 ;Y limitations
 If EntityYaw(limb)<EntityYaw(source)-45 Then RotateEntity limb,EntityPitch(limb),EntityYaw(source)-45,EntityRoll(limb)
 If EntityYaw(limb)>EntityYaw(source)+45 Then RotateEntity limb,EntityPitch(limb),EntityYaw(source)+45,EntityRoll(limb) 
 ;Z limitations
 If EntityRoll(limb)<EntityRoll(source)-1 Then RotateEntity limb,EntityPitch(limb),EntityYaw(limb),EntityRoll(source)-1
 If EntityRoll(limb)>EntityRoll(source)+1 Then RotateEntity limb,EntityPitch(limb),EntityYaw(limb),EntityRoll(source)+1
 ;preserve long hair
 RotateEntity FindChild(p(cyc),"Hair_Long"),-EntityPitch(limb),-(EntityYaw(limb)-(EntityYaw(limb)/3)),-(EntityRoll(limb)/2)
 If EntityPitch(FindChild(p(cyc),"Hair_Long"))<EntityPitch(source)-10
  RotateEntity FindChild(p(cyc),"Hair_Long"),EntityPitch(source)-10,EntityYaw(FindChild(p(cyc),"Hair_Long")),EntityRoll(FindChild(p(cyc),"Hair_Long"))
 EndIf
End Function

;TEAM CLAIM & PROTESTS
Function TeamClaim(team)
 For v=1 To no_plays
  If pAnim(v)=<2
   If pTeam(v)=team Then ChangeAnim(v,11) ;claim 
   If pTeam(v)<>team Then ChangeAnim(v,12) ;protest
  EndIf
 Next
End Function

;DROP BALL
Function DropBall(cyc,chance)
 randy=Rnd(0,chance)
 If randy=0 And ballHeld=cyc Then ballA#=pA#(cyc) : ballHeld=0
End Function

;VIABLE TO WALK WITH BALL?
Function WalkViable(cyc)
 viable=1
 If pInjured(cyc)=0
  If matchState=>1 And matchState=<2
   If cyc=teamKeeper(pTeam(cyc)) And InsideArea(pX#(cyc),pZ#(cyc))<>teamSide(pTeam(cyc)) Then viable=0
  Else
   If matchState<>0 And SpotProximity(pX#(cyc),pZ#(cyc),100)=0 Then viable=0
  EndIf
 EndIf
 Return viable
End Function

;FOUL VIABLE
Function FoulViable(cyc)
 viable=1
 If pAnim(cyc)=20 Then viable=0 ;sliding
 If pAnim(cyc)=>22 And pAnim(cyc)=<24 Then viable=0 ;hurting
 If pAnim(cyc)=>40 And pAnim(cyc)=<41 Then viable=0 ;headers
 If pAnim(cyc)=44 Or pAnim(cyc)=46 Then viable=0 ;novelty kicks
 If pAnim(cyc)=>61 And pAnim(cyc)=<67 Then viable=0 ;keeper dives
 Return viable
End Function

;TACKLE REACTION
Function TackleReaction(cyc,v)
 If cyc<>v
  randy=Rnd(0,4)
  If randy=<2 Then ChangeAnim(v,22)
  If randy=3 Then ChangeAnim(v,23)
  If randy=4 Then ChangeAnim(v,24)
  pFouler(v)=cyc : pDived(v)=0 
 EndIf
End Function

;ACKNOWLEDGE FOUL
Function RiskFoul(cyc,chance)
 randy=Rnd(0,chance)
 If (randy=0 Or matchFouls=2 Or cyc=teamKeeper(pTeam(cyc))) And matchFouls>0 And matchState=0
  If BallProximity(cyc,100,0) And pFouler(cyc)>0 And pTeam(pFouler(cyc))<>pTeam(cyc) And pFouler(cyc)<>teamKeeper(pTeam(pFouler(cyc)))
   ;call foul
   ProduceSound(0,sWhistle(1),22050,Rnd(0.2,0.4))
   ballTeam=pTeam(cyc)
   TeamClaim(ballTeam)
   If pDived(cyc)=1
    For v=1 To no_plays
     If pAnim(v)=12 Then ChangeAnim(v,17)
    Next
   EndIf
   matchState=5
   ;cause rivalry
   randy=Rnd(0,5)
   If randy=0 And game=1 Then BecomeEnemies(pChar(cyc),pChar(pFouler(cyc)),1)
   ;set free kick
   ballSpot=cyc : ballSpotTim=0
   ballSpotX#=pX#(cyc) : ballSpotZ#=pZ#(cyc)
   If matchRules=>1 And ballSpotX#<wPitchX1# Then ballSpotX#=wPitchX1#
   If matchRules=>1 And ballSpotX#>wPitchX2# Then ballSpotX#=wPitchX2#
   If matchRules=>3 And ballSpotZ#<wPitchZ1# Then ballSpotZ#=wPitchZ1#
   If matchRules=>3 And ballSpotZ#>wPitchZ2# Then ballSpotZ#=wPitchZ2#
   ;upgrade to penalty
   If InsideArea(ballSpotX#,ballSpotZ#)=teamRival(pTeam(cyc))
    Pop(ballTeam,Rnd(2,7),1) : Pop(0,7,1)
    crowdVolTarget#=crowdVolMax#
    AwardPenalty(cyc)
   EndIf
  EndIf
 EndIf
End Function

;AWARD PENALTY
Function AwardPenalty(cyc)
 ;set spot kick
 ballSpot=cyc : ballSpotTim=0
 ballTeam=pTeam(cyc) : ballReturn=1
 If teamSide(pTeam(cyc))=1 Then ballSpotX#=wPitchX2#-PercentOf#(wPitchLength#,11.0)
 If teamSide(pTeam(cyc))=2 Then ballSpotX#=wPitchX1#+PercentOf#(wPitchLength#,11.0)
 ballSpotZ#=wGoalZ#
 matchState=6 : penTaken=0
 ;reset reactions
 For v=1 To no_plays
  pReacted(v)=0
 Next
End Function

;INJURE PLAYER
Function RiskInjury(cyc,chance)
 randy=Rnd(0,200)
 If randy=<chance And pInjured(cyc)=0
  Pop(0,3,0) : Pop(0,7,0) : Pop(0,8,0)
  ProduceSound(p(cyc),sPain(4),GetVoice(cyc),1)
  pHealth(cyc)=pHealth(cyc)/2 : pInjured(cyc)=1 
  If game=1 And charSquad(pChar(cyc))<>gamTeam Then gamAreaVariable(gamTarget)=1
 EndIf
End Function

;TARGET VOLLEY
Function TargetVolley(cyc,spread)
 ;find goal angle
 If teamSide(pTeam(cyc))=1 Then PositionEntity dummy,wPitchX2#,ballY#,wGoalZ#
 If teamSide(pTeam(cyc))=2 Then PositionEntity dummy,wPitchX1#,ballY#,wGoalZ#
 PointEntity pPivot(cyc),dummy
 tA#=CleanAngle#(EntityYaw(pPivot(cyc)))
 ;pursue angle
 ballA#=pA#(cyc)
 If pAnim(cyc)=44 Then ballA#=CleanAngle#(pA#(cyc)+180)
 For count=1 To spread
  If SatisfiedAngle(ballA#,tA#,5)=0 Then ballA#=ballA#+ReachAngle#(ballA#,tA#,1)
 Next
End Function

;ADD POWER
Function AddPower(cyc)
 ;added speed
 ballSpeed#=PercentOf#(ballSpeed#,charPower(pChar(cyc))+25)
 ;added height (up to 100%)
 gravy=charPower(pChar(cyc))+25
 If gravy>100 Then gravy=100
 ballGravity#=PercentOf#(ballGravity#,gravy)
End Function