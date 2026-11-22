;//////////////////////////////////////////////////////////////////////////////
;------------------------ MUHAMMAD PROJECT: ANIMATIONS ------------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------
;////////////////// LOAD ANIMATION SEQUENCES /////////////////////
;-----------------------------------------------------------------
Function LoadAnimations(cyc)
 ;source files
 pSeq(cyc,1001)=LoadAnimSeq(p(cyc),"Characters/Animations/Borrowed01.3ds")
 pSeq(cyc,1002)=LoadAnimSeq(p(cyc),"Characters/Animations/Borrowed02.3ds")
 pSeq(cyc,1003)=LoadAnimSeq(p(cyc),"Characters/Animations/Borrowed03.3ds")
 pSeq(cyc,1004)=LoadAnimSeq(p(cyc),"Characters/Animations/Borrowed04.3ds")
 pSeq(cyc,1005)=LoadAnimSeq(p(cyc),"Characters/Animations/Borrowed05.3ds")
 pSeq(cyc,1006)=LoadAnimSeq(p(cyc),"Characters/Animations/Borrowed06.3ds")
 pSeq(cyc,1009)=LoadAnimSeq(p(cyc),"Characters/Animations/Borrowed09.3ds")
 pSeq(cyc,1011)=LoadAnimSeq(p(cyc),"Characters/Animations/Exclusive01.3ds")
 ;1-10: stances
 pSeq(cyc,1)=ExtractAnimSeq(p(cyc),10,50,pSeq(cyc,1011)) ;normal stance
 pSeq(cyc,2)=ExtractAnimSeq(p(cyc),450,490,pSeq(cyc,1011)) ;pensive stance
 pSeq(cyc,3)=ExtractAnimSeq(p(cyc),70,110,pSeq(cyc,1004)) ;injured stance
 pSeq(cyc,4)=ExtractAnimSeq(p(cyc),1655,1695,pSeq(cyc,1003)) ;dizzy stance
 pSeq(cyc,5)=ExtractAnimSeq(p(cyc),1845,1885,pSeq(cyc,1009)) ;blind stance
 pSeq(cyc,6)=ExtractAnimSeq(p(cyc),715,755,pSeq(cyc,1011)) ;cross stance
 pSeq(cyc,7)=ExtractAnimSeq(p(cyc),1600,1640,pSeq(cyc,1011)) ;arrested stance
 pSeq(cyc,8)=ExtractAnimSeq(p(cyc),230,290,pSeq(cyc,1001)) ;exhausted stance
 pSeq(cyc,9)=ExtractAnimSeq(p(cyc),1625,1665,pSeq(cyc,1005)) ;female stance
 ;10-20: movement
 If GetGender(pChar(cyc))=1
  pSeq(cyc,10)=ExtractAnimSeq(p(cyc),2445,2505,pSeq(cyc,1003)) ;turning (female)
  pSeq(cyc,11)=ExtractAnimSeq(p(cyc),2305,2365,pSeq(cyc,1003)) ;walking (female)
 Else
  pSeq(cyc,10)=ExtractAnimSeq(p(cyc),340,400,pSeq(cyc,1003)) ;turning (male)
  pSeq(cyc,11)=ExtractAnimSeq(p(cyc),270,330,pSeq(cyc,1003)) ;walking (male)
 EndIf
 pSeq(cyc,12)=ExtractAnimSeq(p(cyc),1175,1235,pSeq(cyc,1005)) ;running
 pSeq(cyc,13)=ExtractAnimSeq(p(cyc),120,180,pSeq(cyc,1004)) ;injured stagger
 pSeq(cyc,14)=ExtractAnimSeq(p(cyc),1585,1645,pSeq(cyc,1003)) ;dizzy stagger
 pSeq(cyc,15)=ExtractAnimSeq(p(cyc),1895,1955,pSeq(cyc,1009)) ;blind stagger
 pSeq(cyc,16)=ExtractAnimSeq(p(cyc),765,825,pSeq(cyc,1011)) ;cross stagger
 ;20-30: meditation
 pSeq(cyc,20)=ExtractAnimSeq(p(cyc),550,605,pSeq(cyc,1011)) ;sit down
 pSeq(cyc,21)=ExtractAnimSeq(p(cyc),500,540,pSeq(cyc,1011)) ;sitting loop
 pSeq(cyc,22)=ExtractAnimSeq(p(cyc),550,585,pSeq(cyc,1011)) ;stand up
 pSeq(cyc,23)=ExtractAnimSeq(p(cyc),665,705,pSeq(cyc,1011)) ;cupped hands meditation
 pSeq(cyc,24)=ExtractAnimSeq(p(cyc),615,655,pSeq(cyc,1011)) ;ringed fingers meditation
 pSeq(cyc,25)=ExtractAnimSeq(p(cyc),1410,1450,pSeq(cyc,1011)) ;hands together meditation
 pSeq(cyc,26)=ExtractAnimSeq(p(cyc),1480,1520,pSeq(cyc,1011)) ;manipulation reach out
 ;30-40: human interaction
 pSeq(cyc,30)=ExtractAnimSeq(p(cyc),60,100,pSeq(cyc,1001)) ;hugging embrace
 pSeq(cyc,31)=ExtractAnimSeq(p(cyc),10,50,pSeq(cyc,1001)) ;hugging loop
 pSeq(cyc,32)=ExtractAnimSeq(p(cyc),180,220,pSeq(cyc,1001)) ;unwanted hug
 ;50-60: weapon interaction
 pSeq(cyc,50)=ExtractAnimSeq(p(cyc),1455,1485,pSeq(cyc,1009)) ;pick-up lunge
 pSeq(cyc,51)=ExtractAnimSeq(p(cyc),1700,1755,pSeq(cyc,1009)) ;snatch lunge
 pSeq(cyc,52)=ExtractAnimSeq(p(cyc),1495,1515,pSeq(cyc,1009)) ;drop weapon
 pSeq(cyc,53)=ExtractAnimSeq(p(cyc),1780,1835,pSeq(cyc,1009)) ;throw weapon
 pSeq(cyc,54)=ExtractAnimSeq(p(cyc),1530,1590,pSeq(cyc,1011)) ;hand over
 pSeq(cyc,56)=ExtractAnimSeq(p(cyc),1665,1710,pSeq(cyc,1011)) ;eat/drink
 ;60-70: standard attacks
 pSeq(cyc,60)=ExtractAnimSeq(p(cyc),80,150,pSeq(cyc,1011)) ;punch
 pSeq(cyc,61)=ExtractAnimSeq(p(cyc),1285,1345,pSeq(cyc,1006)) ;kick
 pSeq(cyc,62)=ExtractAnimSeq(p(cyc),1165,1260,pSeq(cyc,1006)) ;double ax-handle
 pSeq(cyc,63)=ExtractAnimSeq(p(cyc),2975,3040,pSeq(cyc,1006)) ;running forearm
 pSeq(cyc,64)=ExtractAnimSeq(p(cyc),1460,1505,pSeq(cyc,1006)) ;stomp
 ;70-80: weapon attacks
 pSeq(cyc,70)=ExtractAnimSeq(p(cyc),80,150,pSeq(cyc,1011)) ;loaded punch
 pSeq(cyc,71)=ExtractAnimSeq(p(cyc),1165,1260,pSeq(cyc,1006)) ;loaded double axe-handle 
 pSeq(cyc,72)=ExtractAnimSeq(p(cyc),1540,1595,pSeq(cyc,1009)) ;weak swing
 pSeq(cyc,73)=ExtractAnimSeq(p(cyc),2370,2465,pSeq(cyc,1006)) ;strong swing
 pSeq(cyc,74)=ExtractAnimSeq(p(cyc),1620,1675,pSeq(cyc,1009)) ;weak stab
 pSeq(cyc,75)=ExtractAnimSeq(p(cyc),2495,2590,pSeq(cyc,1006)) ;strong stab
 pSeq(cyc,77)=ExtractAnimSeq(p(cyc),2735,2820,pSeq(cyc,1006)) ;ground swing
 pSeq(cyc,78)=ExtractAnimSeq(p(cyc),2620,2705,pSeq(cyc,1006)) ;ground stab
 ;90-100: upper pain
 pSeq(cyc,90)=ExtractAnimSeq(p(cyc),1715,1820,pSeq(cyc,1003)) ;major stumble
 pSeq(cyc,91)=ExtractAnimSeq(p(cyc),1945,2005,pSeq(cyc,1003)) ;dazed reaction
 pSeq(cyc,92)=ExtractAnimSeq(p(cyc),175,235,pSeq(cyc,1011)) ;grab face (veer left)
 pSeq(cyc,93)=ExtractAnimSeq(p(cyc),2105,2165,pSeq(cyc,1003)) ;grab face (veer right)
 pSeq(cyc,94)=ExtractAnimSeq(p(cyc),175,235,pSeq(cyc,1011)) ;grab face (veer left) CLONE
 pSeq(cyc,95)=ExtractAnimSeq(p(cyc),2105,2165,pSeq(cyc,1003)) ;grab face (veer right) CLONE
 pSeq(cyc,99)=ExtractAnimSeq(p(cyc),1525,1585,pSeq(cyc,1006)) ;lying on back
 ;100-110: lower pain
 pSeq(cyc,100)=ExtractAnimSeq(p(cyc),1840,1925,pSeq(cyc,1003)) ;major stumble
 pSeq(cyc,101)=ExtractAnimSeq(p(cyc),2025,2085,pSeq(cyc,1003)) ;dazed reaction
 pSeq(cyc,102)=ExtractAnimSeq(p(cyc),260,320,pSeq(cyc,1011)) ;grab stomach (veer left)
 pSeq(cyc,103)=ExtractAnimSeq(p(cyc),2185,2245,pSeq(cyc,1003)) ;grab stomach (veer right)
 pSeq(cyc,104)=ExtractAnimSeq(p(cyc),260,320,pSeq(cyc,1011)) ;grab stomach (veer left) CLONE
 pSeq(cyc,105)=ExtractAnimSeq(p(cyc),2185,2245,pSeq(cyc,1003)) ;grab stomach (veer right) CLONE
 pSeq(cyc,109)=ExtractAnimSeq(p(cyc),1605,1655,pSeq(cyc,1006)) ;lying on front
 ;110-120: ailments
 pSeq(cyc,110)=ExtractAnimSeq(p(cyc),2255,2295,pSeq(cyc,1003)) ;wake up
 pSeq(cyc,111)=ExtractAnimSeq(p(cyc),210,350,pSeq(cyc,1004)) ;nurse hand
 pSeq(cyc,112)=ExtractAnimSeq(p(cyc),270,350,pSeq(cyc,1004)) ;nurse arm
 pSeq(cyc,113)=ExtractAnimSeq(p(cyc),695,830,pSeq(cyc,1004)) ;nurse ribs
 pSeq(cyc,114)=ExtractAnimSeq(p(cyc),860,975,pSeq(cyc,1004)) ;nurse leg
 pSeq(cyc,115)=ExtractAnimSeq(p(cyc),535,670,pSeq(cyc,1004)) ;nurse head
 ;120-140: standard falls
 pSeq(cyc,120)=ExtractAnimSeq(p(cyc),1395,1490,pSeq(cyc,1002)) ;fall backwards onto back
 pSeq(cyc,121)=ExtractAnimSeq(p(cyc),375,455,pSeq(cyc,1002)) ;fall right onto front
 pSeq(cyc,122)=ExtractAnimSeq(p(cyc),530,605,pSeq(cyc,1002)) ;fall right onto hands & knees
 pSeq(cyc,123)=ExtractAnimSeq(p(cyc),680,740,pSeq(cyc,1002)) ;fall right onto one knee
 pSeq(cyc,124)=ExtractAnimSeq(p(cyc),1105,1185,pSeq(cyc,1002)) ;fall left onto front
 pSeq(cyc,125)=ExtractAnimSeq(p(cyc),1210,1285,pSeq(cyc,1002)) ;fall left onto hands & knees
 pSeq(cyc,126)=ExtractAnimSeq(p(cyc),1310,1370,pSeq(cyc,1002)) ;fall left onto one knee
 pSeq(cyc,127)=ExtractAnimSeq(p(cyc),1755,1880,pSeq(cyc,1002)) ;crumple onto front
 pSeq(cyc,128)=ExtractAnimSeq(p(cyc),1905,2000,pSeq(cyc,1002)) ;crumple onto hands & knees
 pSeq(cyc,129)=ExtractAnimSeq(p(cyc),490,590,pSeq(cyc,1009)) ;fall directly onto front
 pSeq(cyc,137)=ExtractAnimSeq(p(cyc),950,1010,pSeq(cyc,1002)) ;downgrade to hands & knees
 pSeq(cyc,138)=ExtractAnimSeq(p(cyc),1020,1080,pSeq(cyc,1002)) ;downgrade to flat on front
 pSeq(cyc,139)=ExtractAnimSeq(p(cyc),1630,1730,pSeq(cyc,1002)) ;downgrade to flat on back
 ;140-150: special falls
 pSeq(cyc,140)=ExtractAnimSeq(p(cyc),330,370,pSeq(cyc,1011)) ;fall from a height
 pSeq(cyc,141)=ExtractAnimSeq(p(cyc),380,440,pSeq(cyc,1011)) ;land from a height
 pSeq(cyc,142)=ExtractAnimSeq(p(cyc),1355,1400,pSeq(cyc,1011)) ;clamber
 ;150=160: grounded states
 pSeq(cyc,150)=ExtractAnimSeq(p(cyc),1500,1540,pSeq(cyc,1002)) ;lie on back
 pSeq(cyc,151)=ExtractAnimSeq(p(cyc),1550,1620,pSeq(cyc,1002)) ;rise up off back onto hands & knees
 pSeq(cyc,152)=ExtractAnimSeq(p(cyc),2110,2150,pSeq(cyc,1002)) ;lie on front
 pSeq(cyc,153)=ExtractAnimSeq(p(cyc),800,840,pSeq(cyc,1002)) ;rise up off front onto hands & knees
 pSeq(cyc,154)=ExtractAnimSeq(p(cyc),615,655,pSeq(cyc,1002)) ;rest on hands & knees
 pSeq(cyc,155)=ExtractAnimSeq(p(cyc),850,890,pSeq(cyc,1002)) ;rise up onto one knee
 pSeq(cyc,156)=ExtractAnimSeq(p(cyc),750,790,pSeq(cyc,1002)) ;rest on one knee
 pSeq(cyc,157)=ExtractAnimSeq(p(cyc),900,940,pSeq(cyc,1002)) ;rise up onto feet
 pSeq(cyc,158)=ExtractAnimSeq(p(cyc),2020,2100,pSeq(cyc,1002)) ;crawl
 pSeq(cyc,159)=ExtractAnimSeq(p(cyc),2160,2260,pSeq(cyc,1002)) ;roll onto back
 ;160=170: death throes
 pSeq(cyc,160)=ExtractAnimSeq(p(cyc),2430,2580,pSeq(cyc,1002)) ;die on back
 pSeq(cyc,161)=ExtractAnimSeq(p(cyc),2270,2420,pSeq(cyc,1002)) ;die on front
 pSeq(cyc,164)=ExtractAnimSeq(p(cyc),835,1105,pSeq(cyc,1011)) ;nervous breakdown
 pSeq(cyc,165)=ExtractAnimSeq(p(cyc),1135,1175,pSeq(cyc,1011)) ;crucified
 pSeq(cyc,166)=ExtractAnimSeq(p(cyc),1185,1335,pSeq(cyc,1011)) ;crucified death 
 pSeq(cyc,167)=ExtractAnimSeq(p(cyc),1335,1335,pSeq(cyc,1011)) ;dead on cross
 ;170-180: speech stances
 pSeq(cyc,171)=ExtractAnimSeq(p(cyc),945,1005,pSeq(cyc,1006)) ;hands on hips
 pSeq(cyc,172)=ExtractAnimSeq(p(cyc),1580,1640,pSeq(cyc,1004)) ;folded arms
 pSeq(cyc,173)=ExtractAnimSeq(p(cyc),1650,1710,pSeq(cyc,1004)) ;rubbing chin
 pSeq(cyc,174)=ExtractAnimSeq(p(cyc),1770,1810,pSeq(cyc,1011)) ;extended palms
 pSeq(cyc,175)=ExtractAnimSeq(p(cyc),1720,1760,pSeq(cyc,1011)) ;raised finger
 ;180-190: taunts
 pSeq(cyc,181)=ExtractAnimSeq(p(cyc),755,840,pSeq(cyc,1003)) ;get outta here
 pSeq(cyc,182)=ExtractAnimSeq(p(cyc),1090,1180,pSeq(cyc,1004)) ;go ahead
 pSeq(cyc,183)=ExtractAnimSeq(p(cyc),985,1065,pSeq(cyc,1004)) ;deep in thought
 pSeq(cyc,184)=ExtractAnimSeq(p(cyc),1275,1380,pSeq(cyc,1004)) ;pat chest
 pSeq(cyc,185)=ExtractAnimSeq(p(cyc),1390,1470,pSeq(cyc,1004)) ;shrug shoulders
 pSeq(cyc,186)=ExtractAnimSeq(p(cyc),1480,1570,pSeq(cyc,1004)) ;go away
 pSeq(cyc,187)=ExtractAnimSeq(p(cyc),835,935,pSeq(cyc,1006)) ;disappointment
 pSeq(cyc,188)=ExtractAnimSeq(p(cyc),1135,1195,pSeq(cyc,1009)) ;point at ground
 ;190-200: prostration
 pSeq(cyc,190)=ExtractAnimSeq(p(cyc),1970,2020,pSeq(cyc,1011)) ;kneel down
 pSeq(cyc,191)=ExtractAnimSeq(p(cyc),2030,2070,pSeq(cyc,1011)) ;kneeling
 pSeq(cyc,192)=ExtractAnimSeq(p(cyc),1900,1960,pSeq(cyc,1011)) ;get up off knees
 pSeq(cyc,193)=ExtractAnimSeq(p(cyc),2080,2135,pSeq(cyc,1011)) ;bow down
 pSeq(cyc,194)=ExtractAnimSeq(p(cyc),2145,2185,pSeq(cyc,1011)) ;praying
End Function

;----------------------------------------------------------------
;////////////////// MANAGE ANIMATIONS ///////////////////////////
;----------------------------------------------------------------
Function Animations(cyc)
 ;----------- 0-10: STANCES ----------
 ;standing
 If pAnim(cyc)=0
  anim=1 : transition=10
  pAnimSpeed#(cyc)=Rnd#(0.1,0.5)
  If FindActor(cyc)>0 And pPromoStance(cyc)>0
   anim=170+pPromoStance(cyc)
   If anim=>171 And anim=<173 And pHolding(cyc)>0 And gamPromo<>169 Then anim=1
   If anim=>174 And anim=<175
    pAnimSpeed#(cyc)=Rnd#(0.1,0.3) : transition=15
    If cyc<>promoSpeaker Then anim=1
   EndIf
  EndIf
  If pAnimTim(cyc)>10 And anim=1 And pHolding(cyc)=0 And GetGender(pChar(cyc))=1 Then anim=9 : transition=20
  If pPensiveTim(cyc)>0 Or charMind(pChar(cyc))<0 Or pY#(cyc)<wWaterLevel#-15
   anim=2 : transition=10 : pAnimSpeed#(cyc)=Rnd#(0.3,0.6)
  EndIf
  excluded=0
  If pChar(cyc)=charJesus And gamStory=<2 And gamPromo>0 Then excluded=1
  If (FindInjury(cyc)>1 Or charHealth(pChar(cyc))=<100) And excluded=0 Then anim=3 : transition=10
  If (pAnimTim(cyc)>10 And charHealth(pChar(cyc))=<100) Or (gamPromo=113 And pChar(cyc)=charStar And promoTim<325)
   anim=8 : transition=20 : pAnimSpeed#(cyc)=Rnd#(0.5,1.0)
  EndIf
  If pDizzyTim(cyc)>0 Then anim=4 : transition=10
  If pBlindTim(cyc)>0 Then anim=5 : transition=10
  If UnderArrest(cyc) Then anim=7 : transition=10 : DropWeapon(cyc,0)
  If pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))=3 Then anim=6 : transition=10
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,anim),transition
   pState(cyc)=anim
  EndIf
 EndIf
 ;----------- 10-20: MOVEMENT ----------
 ;turning
 If pAnim(cyc)=10
  anim=10 : transition=5
  pAnimSpeed#(cyc)=pSpeed#(cyc)*3.0
  If FindInjury(cyc)>1 Or charHealth(pChar(cyc))=<100 Then anim=13 : pAnimSpeed#(cyc)=pSpeed#(cyc)*4.0
  If pDizzyTim(cyc)>0 Then anim=14 : pAnimSpeed#(cyc)=pSpeed#(cyc)*4.0
  If pBlindTim(cyc)>0 Then anim=15 : pAnimSpeed#(cyc)=pSpeed#(cyc)*4.0
  If pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))=3 Then anim=16 : pAnimSpeed#(cyc)=pSpeed#(cyc)*3.5
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,anim),transition
   pState(cyc)=anim : pStepTim#(cyc)=-15
  EndIf
  If pAnimTim(cyc)>5
   If pA#(cyc)=pTA#(cyc) Or DirPressed(cyc) Then ChangeAnim(cyc,0)
  EndIf
  pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc) 
 EndIf
 ;walking
 If pAnim(cyc)=11
  pTA#(cyc)=RequestAngle#(cyc)
  If (pControl(cyc)=0 Or charMind(pChar(cyc))<0) And cUpTim(cyc)<5 And cDownTim(cyc)<5 And cLeftTim(cyc)<5 And cRightTim(cyc)<5
   PositionEntity dummy,pActX#(cyc),pY#(cyc),pActZ#(cyc)
   PointEntity p(cyc),dummy
   pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
   RotateEntity p(cyc),0,pA#(cyc),0
  EndIf
  anim=11 : transition=5
  speeder#=pSpeed#(cyc)*2.25
  If speeder#<1.5 Then speeder#=1.5
  If FindInjury(cyc)>1 Or charHealth(pChar(cyc))=<100 Then anim=13 : speeder#=pSpeed#(cyc)*3.5
  If pDizzyTim(cyc)>0 Then anim=14 : speeder#=pSpeed#(cyc)*3.0
  If pBlindTim(cyc)>0 Then anim=15 : speeder#=pSpeed#(cyc)*3.0
  If pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))=3 Then anim=16 : speeder#=pSpeed#(cyc)*2.75
  If pControl(cyc)>0 And pScar(cyc,45)=>5 And pScar(cyc,46)=>5
   pTA#(cyc)=CleanAngle#(pTA#(cyc)+180)
  Else
   ;If (pDizzyTim(cyc)>0 And pChar(cyc)<>charLazarus) Or (pBlindTim(cyc)>0 And (pScar(cyc,45)=<4 Or pScar(cyc,46)=<4))
   If (pDizzyTim(cyc)>0 And pDizzyTim(cyc)<500) Or (pBlindTim(cyc)>0 And pBlindTim(cyc)<500)
    pTA#(cyc)=CleanAngle#(pTA#(cyc)+180)
   EndIf
  EndIf
  If pAnimTim(cyc)=0 Or anim<>pState(cyc) Or pAnimSpeed#(cyc)<PercentOf#(speeder#,75) Or pAnimSpeed#(cyc)>PercentOf#(speeder#,125)
   pAnimSpeed#(cyc)=speeder#
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,anim),transition
   pState(cyc)=anim : pStepTim#(cyc)=-15
  EndIf
  If DirPressed(cyc) Then Advance(cyc,pTA#(cyc),pSpeed#(cyc)) : pFallA#(cyc)=pTA#(cyc)
  If SatisfiedAngle(pTA#(cyc),CleanAngle#(pA#(cyc)+110),70) Then pBodyTZA#(cyc)=5
  If SatisfiedAngle(pTA#(cyc),CleanAngle#(pA#(cyc)+250),70) Then pBodyTZA#(cyc)=-5 
  If pAnimTim(cyc)>5 And DirPressed(cyc)=0 Then ChangeAnim(cyc,0)
  pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc)
 EndIf
 ;running
 If pAnim(cyc)=12
  pTA#(cyc)=RequestAngle#(cyc)
  If pControl(cyc)>0 And pScar(cyc,45)=>5 And pScar(cyc,46)=>5 Then pTA#(cyc)=CleanAngle#(pTA#(cyc)+180)
  If (pControl(cyc)=0Or charMind(pChar(cyc))<0) And cUpTim(cyc)<5 And cDownTim(cyc)<5 And cLeftTim(cyc)<5 And cRightTim(cyc)<5
   PositionEntity dummy,pActX#(cyc),pY#(cyc),pActZ#(cyc)
   PointEntity p(cyc),dummy
   pTA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
   RotateEntity p(cyc),0,pA#(cyc),0
  EndIf
  anim=12 : transition=5
  speeder#=pSpeed#(cyc)*3.75
  If speeder#<2.0 Then speeder#=2.0
  If pAnimTim(cyc)=0 Or anim<>pState(cyc) Or pAnimSpeed#(cyc)<PercentOf#(speeder#,75) Or pAnimSpeed#(cyc)>PercentOf#(speeder#,125)
   pAnimSpeed#(cyc)=speeder#
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,anim),transition
   pState(cyc)=anim : pStepTim#(cyc)=-15
  EndIf
  Advance(cyc,pTA#(cyc),pSpeed#(cyc)*2) : pFallA#(cyc)=pTA#(cyc)
  If SatisfiedAngle(pTA#(cyc),CleanAngle#(pA#(cyc)+110),70) Then pBodyTZA#(cyc)=15
  If SatisfiedAngle(pTA#(cyc),CleanAngle#(pA#(cyc)+250),70) Then pBodyTZA#(cyc)=-15 
  If pAnimTim(cyc)>5
   If cRun(cyc)=0 Or pDizzyTim(cyc)>0 Or pBlindTim(cyc)>0 Or FindInjury(cyc)>1 Or charHealth(pChar(cyc))=<100 
    ChangeAnim(cyc,0) ;: pPensiveTim(cyc)=100
   EndIf
  EndIf
  pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc)
 EndIf
 ;------------- 20-30: MEDITATION ------------
 ;sit down
 If pAnim(cyc)=20
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=PercentOf#(Rnd#(1.5,2.5),pAgility(cyc))
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,20),5
   If pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))=3 Then DropWeapon(cyc,0)
  EndIf
  If pAnimTim(cyc)=Int(5/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(25/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(45/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,0.5)
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(35/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(55/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=Int(40/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sFall,22050,0.1)
   ProduceSound(p(cyc),sThud,22050,0.1)
  EndIf
  If pAnimTim(cyc)>Int(55/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,21)
  DropWeapon(cyc,250)
 EndIf 
 ;sitting
 If pAnim(cyc)=21
  newAnim=-1
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(0.1,0.3) : transition=5
   If pOldAnim(cyc)=156 Then transition=10
   If pOldAnim(cyc)=154 Or pOldAnim(cyc)=158 Then transition=15
   If pOldAnim(cyc)=23 Or pOldAnim(cyc)=24 Then transition=20
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,21),transition
  EndIf
  ;If pAnimTim(cyc)>10 Or (pOldAnim(cyc)<>154 And pOldAnim(cyc)<>156 And pOldAnim(cyc)<>158)
   ;If pControl(cyc)>0 And pChar(cyc)=charStar And cMeditate(cyc) And powerLearned(1)>0 And charMind(pChar(cyc))>0 And FindDisturbance(cyc)=0 Then newAnim=23
   ;If pControl(cyc)=0 And pSitAgenda(cyc)>250 And charSoul(pChar(cyc))>0 Then newAnim=23
  ;EndIf
  If pAnimTim(cyc)>10
   If pControl(cyc)>0 ;And cMeditate(cyc)=0
    If DirPressed(cyc) Or ActionPressed(cyc) Then newAnim=22
   EndIf
   If pControl(cyc)>0 And charMind(pChar(cyc))=<0 Then newAnim=22
   If pControl(cyc)=0 And pSitAgenda(cyc)=0 Then newAnim=22
  EndIf
  If newAnim=22 And GetUpViable(cyc)=0 Then newAnim=154
  If newAnim=>0 Then ChangeAnim(cyc,newAnim)
  pPranaX(cyc)=0 : pPranaY(cyc)=0
  pChakra(cyc)=0 : pNadi(cyc)=0
 EndIf
 ;stand up
 If pAnim(cyc)=22
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=PercentOf#(Rnd#(1.5,2.5),pAgility(cyc))
   Animate p(cyc),3,-pAnimSpeed#(cyc),pSeq(cyc,22),10/pAnimSpeed#(cyc)
  EndIf
  If pAnimTim(cyc)=Int(5/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(25/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,0.25)
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(35/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)>Int(40/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
  pSitAgenda(cyc)=0
  DropWeapon(cyc,250)
 EndIf 
 ;meditating
 If pAnim(cyc)=23 
  anim=23 : transition=20
  pAnimSpeed#(cyc)=Rnd#(0.1,0.3)
  If pChar(cyc)<>charSatan
   If pControl(cyc)>0 And pPranaY(cyc)=>37 And IdentifyPower(pChakra(cyc),pNadi(cyc))<>2 Then anim=24
   If pControl(cyc)=0 And pSitAgenda(cyc)>500 Then anim=24
   If pControl(cyc)=0 And pSitAgenda(cyc)>750 And pHolding(cyc)=0 Then anim=25
  EndIf
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,anim),transition
   pState(cyc)=anim
  EndIf
  If pChar(cyc)=charStar And cMeditate(cyc) And charSoul(pChar(cyc))>0 Then chWordTargetVol#=0.25
  If pControl(cyc)>0 And pChar(cyc)=charStar Then ControlPrana(cyc) 
  If pAnimTim(cyc)>10
   If ((pAnimTim(cyc)>500 Or charPower(pChar(cyc))=20) And pControl(cyc)>0 And charSoul(pChar(cyc))<-10) Or pChar(cyc)=charSatan
    If pChar(cyc)=charStar And cMeditate(cyc) Then chWordTargetVol#=0.25
    limb=13
    CreateParticle(pLimbX#(cyc,limb),pLimbY#(cyc,limb)+1,pLimbZ#(cyc,limb),pA#(cyc),9)
    randy=Rnd(0,20)
    If randy=<1 Then CreateParticle(pLimbX#(cyc,limb),pLimbY#(cyc,limb)+1,pLimbZ#(cyc,limb),-1,2)
    If randy=2 Then CreateParticle(pLimbX#(cyc,limb),pLimbY#(cyc,limb)+1,pLimbZ#(cyc,limb),-1,13)
    If cMeditate(cyc)=0 And cOldMeditate(cyc)=1 And pChar(cyc)=charStar And gamPromo=0 
     ProduceSound(0,sMiracle,18000,1) : ProduceSound(0,sMiracle,11000,1)
     charPower(pChar(cyc))=20 : charPowerTim(pChar(cyc))=1000
     pScar(cyc,45)=4 : pScar(cyc,46)=4
     charDemeanour(pChar(cyc))=1
     ChangeAnim(cyc,24)
    EndIf
   EndIf
  EndIf
  For v=1 To no_plays
   If cyc<>v And InProximity(cyc,v,30) And pAnim(v)=23
    randy=Rnd(0,10)
    If randy=<1 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))+1
   EndIf
  Next
  If pAnimTim(cyc)>20 And pAnim(cyc)<>24
   abort=0
   If pControl(cyc)>0 And cMeditate(cyc)=0 And pPranaY(cyc)=0 Then abort=1
   If pControl(cyc)>0 And (charMind(pChar(cyc))=<0 Or FindDisturbance(cyc)>0) Then abort=1
   If pControl(cyc)=0 And pSitAgenda(cyc)<250 Then abort=1
   If pChar(cyc)=charOvershadow(charStar) And charOvershadow(charStar)<>charStar Then abort=1
   If abort=1 Then ChangeAnim(cyc,21)
  EndIf
  pBlinkTim(cyc)=10
 EndIf
 ;consolidate power
 If pAnim(cyc)=24
  pChangeTim(cyc)=pChangeTim(cyc)-1
  If pChangeTim(cyc)<0 Then pChangeTim(cyc)=0
  If charPower(pChar(cyc))=17 And pHolding(cyc)>0 And pChangeTim(cyc)=0 Then anim=23 Else anim=25
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   pAnimSpeed#(cyc)=Rnd#(0.1,0.3)  
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,anim),10
   pState(cyc)=anim
   pLaunchY#(cyc)=pY#(cyc)
  EndIf
  chWordTargetVol#=0.25
  If charPower(pChar(cyc))=7 Then pGravity#(cyc)=0.25 : pWeight#(cyc)=0.1
  If pAnimTim(cyc)>20
   ManipulationEffects(cyc,0)
   If charPower(pChar(cyc))=14 And (charOvershadow(pChar(cyc))=0 Or charOvershadow(pChar(cyc))=pChar(cyc)) Then ChangeAnim(cyc,21)
   If powerActivate(charPower(pChar(cyc)))=1 Or (ActionPressed(cyc) And charPower(pChar(cyc))<>14) Or charSoul(pChar(cyc))=<0 Or charPower(pChar(cyc))=0 Or gamPromo>0
    ChangeAnim(cyc,21)
   EndIf
  EndIf
  pBlinkTim(cyc)=10
 EndIf
 ;manipulation reach-out
 If pAnim(cyc)=25
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=0.5
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,26),10
   pMissileCharge#(cyc)=0
   pLaunchY#(cyc)=pY#(cyc) 
   pPowerLocked(cyc)=0
  EndIf
  If cManipulate(cyc) Then pMissileCharge#(cyc)=pMissileCharge#(cyc)+0.75
  If pControl(cyc)>0 And gamPromo=0
   If charPower(pChar(cyc))>0 Then chWordTargetVol#=0.25
   If pAnimTim(cyc)=10 And charPower(pChar(cyc))=17 And pScar(cyc,8)=<4 ;manifestation
    ProduceSound(p(cyc),sMiracle,22050,1)
    ManifestItem(Rnd(1,weapList),pLimbX#(cyc,8),pLimbY#(cyc,8),pLimbZ#(cyc,8),0)
    weapFlightA#(weapManifest)=(pA#(cyc)+EntityYaw(pLimb(cyc,6)))+10
    weapFlight#(weapManifest)=pMissileCharge#(cyc)
    weapThrower(weapManifest)=cyc
    For count=1 To no_plays
     weapSting(weapManifest,count)=1
    Next
    weapSting(weapManifest,cyc)=0 
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
    FindConsequences(cyc,0,3)
   EndIf
   If charPower(charStar)=14 And pScar(cyc,8)=<4 ;new possession
    If (pChar(cyc)<>charStar And pChar(cyc)=charOvershadow(charStar)) Or (pChar(cyc)=charStar And charOvershadow(charStar)=0) 
     If pAnimTim(cyc)>15 And pFoc(cyc)>0 And InProximity(cyc,pFoc(cyc),100) And pChar(pFoc(cyc))<>charOvershadow(charStar)
      If InLine(cyc,p(pFoc(cyc)),90)
       ProduceSound(p(pFoc(cyc)),sMiracle,22050,1)
       charOvershadow(charStar)=pChar(pFoc(cyc)) 
       If pAnim(charPlayer(charOvershadow(charStar)))=24 Then ChangeAnim(charPlayer(charOvershadow(charStar)),21) 
       If pAnim(charPlayer(charOvershadow(charStar)))=25 Then ChangeAnim(charPlayer(charOvershadow(charStar)),0) 
       pDizzyTim(charPlayer(charOvershadow(charStar)))=10
       If pChar(cyc)<>charStar Then pControl(cyc)=0
       ;charSoul(charStar)=charSoul(charStar)/2
       ;If charSoul(charStar)<100 Then charSoul(charStar)=0
      EndIf 
     EndIf
     chWordTargetVol#=1.0
    EndIf 
   EndIf
   If pAnimTim(cyc)=10 And charPower(pChar(cyc))=15 ;wireframe toggle
    ProduceSound(p(cyc),sMiracle,22050,1)
    If optWireFrame=1 Then optWireFrame=0 Else optWireFrame=1
    WireFrame optWireFrame
   EndIf
   If pAnimTim(cyc)=10 And charPower(pChar(cyc))=16 ;invisibility toggle
    ProduceSound(p(pFoc(cyc)),sMiracle,22050,1)
    If charVisibility#(pChar(cyc))>0 Then charVisibility#(pChar(cyc))=0 Else charVisibility#(pChar(cyc))=1.0
    ChangeVisibility(cyc,charVisibility#(pChar(cyc)))
   EndIf 
   If pAnimTim(cyc)>10 And charPower(pChar(cyc))>0 And pScar(cyc,8)=<4
    ManipulationEffects(cyc,1)
   EndIf
   If pAnimTim(cyc)>15 And charPower(pChar(cyc))=20 And pScar(cyc,8)=<4 And pPowerLocked(cyc)=0 ;evil explosion
    PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
    RotateEntity dummy,0,(pA#(cyc)+EntityYaw(pLimb(cyc,6)))+10,0
    MoveEntity dummy,0,0,100
    CreateExplosion(EntityX(dummy),pY#(cyc)+10,EntityZ(dummy))
    pPowerLocked(cyc)=1
   EndIf
   If pAnimTim(cyc)>20 And cManipulate(cyc)=0 
    If charPower(pChar(cyc))<>14 Or pChar(cyc)<>charStar Or (pChar(cyc)=charStar And charOvershadow(charStar)=0) Then ChangeAnim(cyc,0)
   EndIf
  Else
   If pAnimTim(cyc)>20 And pReachAgenda(cyc)=0 Then ChangeAnim(cyc,0) 
  EndIf
 EndIf
 ;----------- 30-40: HUMAN INTERACTION ----------
 ;hugging
 If pAnim(cyc)=30 Or pAnim(cyc)=31
  v=pHugging(cyc) : pFoc(cyc)=v
  pState(cyc)=31
  If pAnim(cyc)=31 And charRole(pChar(cyc))<>2
   If charRole(pChar(cyc))=1 Or pChar(cyc)=charStar Then pState(cyc)=32
   If charRole(pChar(v))=2 And charRole(pChar(cyc))<>2 And charRelationship(pChar(cyc),pChar(v))=<0 Then pState(cyc)=32
   If charRelationship(pChar(cyc),pChar(v))<0 Or charAngerTim(pChar(cyc),pChar(v))>0 Then pState(cyc)=32
  EndIf
  If pState(cyc)=32
   If pAnimTim(cyc)=0 Then Animate p(cyc),1,0.3,pSeq(cyc,32),20
  Else
   If pAnimTim(cyc)=0 Then Animate p(cyc),3,2.0,pSeq(cyc,30),10
   If pAnimTim(cyc)=15 Then Animate p(cyc),1,0.3,pSeq(cyc,31),10
  EndIf
  If pAnimTim(cyc)=5 Or pAnimTim(cyc)=15 Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=10 Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,Rnd#(0.1,0.3))
  If pAnim(cyc)=30
   If InProximity(cyc,v,10)
    PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
    PointEntity dummy,p(v)
    MoveEntity dummy,0,0,10
    pX#(v)=EntityX(dummy) : pZ#(v)=EntityZ(dummy)
    PositionEntity pPivot(v),pX#(v),EntityY(pPivot(v)),pZ#(v)
   Else
    PointEntity p(cyc),p(v)
    Advance(cyc,EntityYaw(p(cyc)),0.1)
   EndIf
  EndIf
  InstantTurn(cyc,p(v))
  abort=0
  randy=Rnd(0,1000)
  If randy=<1 Then abort=1
  If pControl(cyc)>0 And (DirPressed(cyc) Or ActionPressed(cyc)) Then abort=1
  If (abort=1 And pAnimTim(cyc)>50) Or (pAnim(v)<>30 And pAnim(v)<>31) Or FindActor(cyc)>0 Or FindActor(v)>0
   If pState(cyc)=32 Then charAngerTim(pChar(cyc),pChar(v))=50
   ChangeAnim(cyc,32)
   pHurtA#(cyc)=pA#(cyc)+180 : pStagger#(cyc)=1.0
   pHurtA#(v)=pA#(v)+180 : pStagger#(v)=1.0
  EndIf
  randy=Rnd(0,100)
  If randy=<1 And pState(cyc)=31 And pBlinkTim(cyc)=0 Then pBlinkTim(cyc)=Rnd(10,100)
  If pState(cyc)<>32
   randy=Rnd(0,10)
   If randy=1 Then charHealth(pChar(cyc))=charHealth(pChar(cyc))+Rnd(0,1)
   If randy=2 Then charMind(pChar(cyc))=charMind(pChar(cyc))+1
   If randy=3 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))+Rnd(0,1)
  EndIf
  If pChar(v)=charStar And GetGender(pChar(cyc))<>GetGender(pChar(v)) And pChar(cyc)<>charJesus
   randy=Rnd(0,1000)
   If randy=<1 And charAge(pChar(cyc))=>18 And DeathViable(pChar(cyc)) Then charPregnant(pChar(cyc))=pChar(v)
  EndIf
 EndIf
 ;hug withdraw
 If pAnim(cyc)=32
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=1.0  
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,Rnd(102,103)),10
   pBlinkTim(cyc)=0
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/5)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
  If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+1
  If pAnimTim(cyc)>10 Then ChangeAnim(cyc,0)
 EndIf
 ;------------ 50-60: WEAPON INTERACTION --------------
 ;pick up weapon
 If pAnim(cyc)=50
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=1.5
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,50),10/pAnimSpeed#(cyc)
   pTravel#(cyc)=0.25
  EndIf
  pTravel#(cyc)=pTravel#(cyc)-(pTravel#(cyc)/Int(45/pAnimSpeed#(cyc)))
  If pTravel#(cyc)<0 Then pTravel#(cyc)=0
  Advance(cyc,pA#(cyc),pTravel#(cyc)) 
  If pTravel#(cyc)>0.1 Then pStepTim#(cyc)=pStepTim#(cyc)+1
  If pAnimTim(cyc)=Int(10/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sSwing,22050,0.2)
  If pControl(cyc)>0 Or pDrinkAgenda(cyc)=0
   If pAnimTim(cyc)=>Int(15/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(25/pAnimSpeed#(cyc)) And pHolding(cyc)=0 And pScar(cyc,21)=<4
    For v=1 To no_weaps
     range#=5+(weapSize#(weapType(v))/2)
     If pLimbY#(cyc,21)=>weapY#(v)-5 And pLimbY#(cyc,21)=<weapY#(v)+15 And pHolding(cyc)=0 ;And (weapAccess(v)=0 Or weapCarrier(v)>0)
      If ReachedCord(pLimbX#(cyc,21),pLimbZ#(cyc,21),weapX#(v),weapZ#(v),range#)
       If (weapCarrier(v)=0 And weapY#(v)<EntityY(weapGround(v))+1.0) Or (weapCarrier(v)>0 And AttackViable(weapCarrier(v))>0)
	    ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,0.5)
	    ProduceSound(weap(v),weapSound(weapType(v)),22050,0.5)
	    CreateSpurt(weapX#(v),weapY#(v)+1,weapZ#(v),-1,1,5,7) 
	    If weapCarrier(v)>0
	     ProduceSound(p(weapCarrier(v)),sPain(Rnd(1,8)),GetVoice(weapCarrier(v)),0)
	     If AttackViable(weapCarrier(v))=>3 
	      GroundReaction(weapCarrier(v)) 
	     Else
	      ChangeAnim(weapCarrier(v),Rnd(102,105)) : pHurtTim(weapCarrier(v))=10
	      pHurtA#(weapCarrier(v))=pA#(cyc) : pStagger#(weapCarrier(v))=0.5
	     EndIf
	     FindConsequences(cyc,weapCarrier(v),2)
	     pSitAgenda(weapCarrier(v))=0
	    EndIf
	    AttainWeapon(cyc,v)
	   EndIf
	  EndIf 
	 EndIf
    Next
   EndIf
  EndIf
  If pAnimTim(cyc)=>Int(15/pAnimSpeed#(cyc)) And pY#(cyc)<wWaterLevel#-2 And pScar(cyc,21)=<4
   CreateParticle(pLimbX#(cyc,21),pLimbY#(cyc,21),pLimbZ#(cyc,21),-1,8)
  EndIf
  If pAnimTim(cyc)=>Int(25/pAnimSpeed#(cyc))
   If pControl(cyc)>0 And cPickUp(cyc) And pHolding(cyc)>0
    If weapPurpose(weapType(pHolding(cyc)))=1 Or weapPurpose(weapType(pHolding(cyc)))=2 Or weapPurpose(weapType(pHolding(cyc)))=5 Or charPower(pChar(cyc))=2
     ChangeAnim(cyc,56)
    EndIf
   EndIf
   If (pControl(cyc)>0 And (cPickUp(cyc) Or optEasyEat=1)) Or (pControl(cyc)=0 And pDrinkAgenda(cyc)>0)
    If pHolding(cyc)=0 And pY#(cyc)<wWaterLevel#-2 And pScar(cyc,21)=<4 Then ChangeAnim(cyc,57)
   EndIf
  EndIf
  If pAnimTim(cyc)>Int(30/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
 EndIf
 ;snatch weapon / pick up high
 If pAnim(cyc)=51
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=2.5
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,51),15/pAnimSpeed#(cyc)
   pTravel#(cyc)=0.5
  EndIf
  pTravel#(cyc)=pTravel#(cyc)-(pTravel#(cyc)/Int(45/pAnimSpeed#(cyc)))
  If pTravel#(cyc)<0 Then pTravel#(cyc)=0
  Advance(cyc,pA#(cyc),pTravel#(cyc))
  If pTravel#(cyc)>0.1 Then pStepTim#(cyc)=pStepTim#(cyc)+1                                                                
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sSwing,22050,0.5)
  If pAnimTim(cyc)=>Int(30/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(45/pAnimSpeed#(cyc)) And pHolding(cyc)=0 And pScar(cyc,21)=<4
   For v=1 To no_weaps
    range#=5+(weapSize#(weapType(v))/2) : height#=5
    If weapCarrier(v)>0 Then range#=5+(weapSize#(weapType(v))/2) : height#=10
    If pLimbY#(cyc,21)=>weapY#(v)-height# And pLimbY#(cyc,21)=<weapY#(v)+height# And pHolding(cyc)=0 ;And (weapAccess(v)=0 Or weapCarrier(v)>0)
     If ReachedCord(pLimbX#(cyc,21),pLimbZ#(cyc,21),weapX#(v),weapZ#(v),range#)
      If weapCarrier(v)=0 Or AttackViable(weapCarrier(v))=1
	   ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,0.5)
	   ProduceSound(weap(v),weapSound(weapType(v)),22050,0.5)
	   CreateSpurt(weapX#(v),weapY#(v)+1,weapZ#(v),-1,2,10,7) 
	   If weapCarrier(v)>0
	    ProduceSound(p(weapCarrier(v)),sPain(Rnd(1,8)),GetVoice(weapCarrier(v)),0)
	    If AttackViable(weapCarrier(v))=>3 
	     GroundReaction(weapCarrier(v)) 
	    Else
	     ChangeAnim(weapCarrier(v),Rnd(102,105)) : pHurtTim(weapCarrier(v))=10
	     pHurtA#(weapCarrier(v))=pA#(cyc) : pStagger#(weapCarrier(v))=0.5
	    EndIf
	    FindConsequences(cyc,weapCarrier(v),2)
	    pSitAgenda(weapCarrier(v))=0
	   EndIf
	   AttainWeapon(cyc,v)
	  EndIf
	 EndIf 
	EndIf
   Next
  EndIf
  If pAnimTim(cyc)=>Int(50/pAnimSpeed#(cyc)) And cPickUp(cyc) And pHolding(cyc)>0
   If weapPurpose(weapType(pHolding(cyc)))=1 Or weapPurpose(weapType(pHolding(cyc)))=2 Or weapPurpose(weapType(pHolding(cyc)))=5 Or charPower(pChar(cyc))=2
    ChangeAnim(cyc,56)
   EndIf
  EndIf
  If pAnimTim(cyc)>Int(65/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) : pPensiveTim(cyc)=100
 EndIf
 ;drop weapon
 If pAnim(cyc)=52
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=2.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,52),10/pAnimSpeed#(cyc)
  EndIf
  If pAnimTim(cyc)=Int(5/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sSwing,22050,0.1) : DropWeapon(cyc,0) 
  If pAnimTim(cyc)>Int(15/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
 EndIf
 ;throw weapon
 If pAnim(cyc)=53
  If gamStory=53 And InsideKaba(pX#(cyc),pY#(cyc),pZ#(cyc)) And pControl(cyc)=0
   PositionEntity dummy,125,pY#(cyc),30
   InstantTurn(cyc,dummy)
  EndIf
  If gamLocation=15 And ReachedCord(pX#(cyc),pZ#(cyc),185,180,200) And pControl(cyc)=0
   PositionEntity dummy,185,pY#(cyc),180
   InstantTurn(cyc,dummy)
  EndIf
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=2.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,53),20/pAnimSpeed#(cyc)
   weapGravity#(pHolding(cyc))=1.0
   pTravel#(cyc)=0.25
  EndIf
  pTravel#(cyc)=pTravel#(cyc)-(pTravel#(cyc)/Int(45/pAnimSpeed#(cyc)))
  If pTravel#(cyc)<0 Then pTravel#(cyc)=0
  Advance(cyc,pA#(cyc),pTravel#(cyc))
  If pTravel#(cyc)>0.1 Then pStepTim#(cyc)=pStepTim#(cyc)+1 
  If pAnimTim(cyc)=Int(20/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sSwing,22050,0)
  If pAnimTim(cyc)=<Int(35/pAnimSpeed#(cyc))
   If cPickUp(cyc)=1 Or pControl(cyc)=0 
    weapGravity#(pHolding(cyc))=weapGravity#(pHolding(cyc))+0.125
    If charPower(pChar(cyc))=18 Then weapGravity#(pHolding(cyc))=weapGravity#(pHolding(cyc))+0.125
   EndIf
  EndIf
  If pAnimTim(cyc)=Int(35/pAnimSpeed#(cyc)) Then ThrowWeapon(cyc)
  If pAnimTim(cyc)>Int(70/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) : pPensiveTim(cyc)=100
 EndIf
 ;hand over
 If pAnim(cyc)=54 Or pAnim(cyc)=55
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=3.0
   If FindActor(cyc)>0 
    pAnimSpeed#(cyc)=2.0
    If gamPromo=169 Then pAnimSpeed#(cyc)=1.0
   EndIf
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,54),5
   If pAnim(cyc)=55 And pHolding(cyc)>0 Then DropWeapon(cyc,0)
  EndIf
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sSwing,22050,0.25)
  If pAnim(cyc)=54 And pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc))
   v=pFoc(cyc) : w=pHolding(cyc)
   If w>0 And weapHold(weapType(w))<>3 And v>0 And pHolding(v)=0
    ProduceSound(p(cyc),sShuffle(Rnd(1,3)),22050,0.5)
    ProduceSound(p(cyc),weapSound(weapType(w)),22050,0.5)
    AttainWeapon(v,w)
    charSoul(pChar(cyc))=charSoul(pChar(cyc))+100
    If charMind(pChar(cyc))>0 Then charMind(pChar(cyc))=charMind(pChar(cyc))-25
    charMind(pChar(v))=charMind(pChar(v))+100
    randy=Rnd(0,10)
    If randy=<1 Then ChangeRelationship(pChar(v),pChar(cyc),1)
    If pChar(cyc)=charStar And charAngerTim(pChar(v),pChar(cyc))=0 And gamPromo=0 And charPromo(pChar(v))=0 And promoDelay=0
     If pChar(v)=charJesus And gamStory=>10 And promoBlock(174)=0 
      charPromo(pChar(v))=174 : charPromoVariable(pChar(v))=pHolding(v)
     Else
      randy=Rnd(0,5)
      If randy=<1 And promoBlock(120)=0 Then charPromo(pChar(v))=120 : charPromoVariable(pChar(v))=pHolding(v)
     EndIf
    EndIf
   EndIf
  EndIf
  If pAnimTim(cyc)>Int(55/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
 EndIf
 ;eat
 If pAnim(cyc)=56
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=1.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,56),15/pAnimSpeed#(cyc)
   If weapPurpose(weapType(pHolding(cyc)))<>5 Then ProduceSound(p(cyc),sEat,22050,0)
  EndIf
  If pAnimTim(cyc)=Int(10/pAnimSpeed#(cyc)) And weapPurpose(weapType(pHolding(cyc)))=5 Then ProduceSound(p(cyc),sDrink,22050,0)
  If pAnimTim(cyc)=Int(20/pAnimSpeed#(cyc)) And pHolding(cyc)>0
   v=pHolding(cyc) : pHolding(cyc)=0 
   HideEntity FindChild(p(cyc),weapFile$(weapType(v)))
   weapCarrier(v)=0 : weapHidden(v)=1
   ProduceSound(p(cyc),weapSound(weapType(v)),22050,0.25)
   CreateSpurt(pLimbX#(cyc,21),pLimbY#(cyc,21),pLimbZ#(cyc,21),-1,0,10,7)
   CreateSpurt(pLimbX#(cyc,21),pLimbY#(cyc,21),pLimbZ#(cyc,21),-1,0,10,5)
   If charHealth(pChar(cyc))>900 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
   If weapPurpose(weapType(v))=1
    charHealth(pChar(cyc))=charHealth(pChar(cyc))+200
    charMind(pChar(cyc))=charMind(pChar(cyc))+100
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
   EndIf
   If weapPurpose(weapType(v))=2
    charHealth(pChar(cyc))=charHealth(pChar(cyc))+125
    charMind(pChar(cyc))=charMind(pChar(cyc))+50 
   EndIf
   If weapPurpose(weapType(v))=5
    charMind(pChar(cyc))=charMind(pChar(cyc))+250
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-250
    If pChar(cyc)<>charJesus Then pDizzyTim(cyc)=500
   EndIf
   If weapPurpose(weapType(v))=0 Or weapPurpose(weapType(v))=3 Or weapPurpose(weapType(v))=4 
    ProduceSound(p(cyc),sChoke,22050,0.25)
    charHealth(pChar(cyc))=charHealth(pChar(cyc))+100
    charMind(pChar(cyc))=charMind(pChar(cyc))+50
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
   EndIf
  EndIf
  If pAnimTim(cyc)>Int(45/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
  pEyes(cyc)=3 : pSpeaking(cyc)=1
 EndIf
 ;drink
 If pAnim(cyc)=57
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=1.5
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,56),15/pAnimSpeed#(cyc)  
   pDrinkAgenda(cyc)=0
  EndIf
  If pAnimTim(cyc)=Int(10/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sDrink,22050,0)
  If pAnimTim(cyc)=<Int(30/pAnimSpeed#(cyc)) Then CreateParticle(pLimbX#(cyc,21),pLimbY#(cyc,21),pLimbZ#(cyc,21),-1,8)
  If pAnimTim(cyc)=Int(20/pAnimSpeed#(cyc))
   ;CreateSpurt(pLimbX#(cyc,21),pLimbY#(cyc,21),pLimbZ#(cyc,21),-1,0,5,8)
   ;CreateSpurt(pLimbX#(cyc,21),pLimbY#(cyc,21),pLimbZ#(cyc,21),-1,0,5,5)
   ;If charMind(pChar(cyc))=>950 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
   charHealth(pChar(cyc))=charHealth(pChar(cyc))+10
   charMind(pChar(cyc))=charMind(pChar(cyc))+50
   ;charSoul(pChar(cyc))=charSoul(pChar(cyc))-10
  EndIf
  If pAnimTim(cyc)>Int(45/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
  pEyes(cyc)=3 : pSpeaking(cyc)=1
 EndIf
 ;------------ 60-80: ATTACKS --------------
 AttackAnims(cyc) 
 ;----------- 90-100: UPPER HURT ----------
 ;major stumble
 If pAnim(cyc)=90
  If pAnimTim(cyc)=1
   pAnimSpeed#(cyc)=Rnd#(2.0,4.0)
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,90),5
   pStagger#(cyc)=Rnd#(0.5,2.0)
   pBlinkTim(cyc)=10 : pSquintRevert(cyc)=Rnd(0,45)
  EndIf
  If pAnimTim(cyc)>0
   pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/(60/pAnimSpeed#(cyc)))
   If pStagger#(cyc)<0 Then pStagger#(cyc)=0
   Advance(cyc,pHurtA#(cyc),pStagger#(cyc)) : pFallA#(cyc)=pHurtA#(cyc)
   If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc)
   If pAnimTim(cyc)>Int(105/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) : pPensiveTim(cyc)=100
   chance=pHP(cyc)*2
   If chance<200 Then chance=200
   randy=Rnd(0,chance)
   If randy=0 Then pHP(cyc)=0
  EndIf
  DropWeapon(cyc,10)
 EndIf
 ;minor standing pain
 If pAnim(cyc)=>91 And pAnim(cyc)=<95
  If pAnimTim(cyc)=1
   pAnimSpeed#(cyc)=Rnd#(1.0,3.0)
   If pAnim(cyc)=91 Then pAnimSpeed#(cyc)=Rnd#(2.0,3.0)
   transition=2
   If pOldAnim(cyc)=>150 And pOldAnim(cyc)=<159 Then transition=5
   If pBlindTim(cyc)>0 And pOldAnim(cyc)=<11 Then transition=5
   If pOldAnim(cyc)=21 Or pOldAnim(cyc)=23 Or pOldAnim(cyc)=24 Then transition=10
   If pLimbY#(cyc,1)<wWaterLevel# Then transition=transition+5
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),transition
   pBlinkTim(cyc)=10 : pSquintRevert(cyc)=Rnd(0,45)
  EndIf
  If pAnimTim(cyc)>0
   pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/5)
   If pStagger#(cyc)<0 Then pStagger#(cyc)=0
   Advance(cyc,pHurtA#(cyc),pStagger#(cyc)) : pFallA#(cyc)=pHurtA#(cyc)
   If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+1
   If pStagger#(cyc)<1.0
    chance=50
    If ActionPressed(cyc) Or DirPressed(cyc) Then chance=chance/2
    randy=Rnd(0,chance)
    If (randy=<1 And pHurtTim(cyc)=0) Or pAnimTim(cyc)=>Int(60/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) : pPensiveTim(cyc)=100 
   EndIf
  EndIf
  DropWeapon(cyc,10)
 EndIf
 ;hurt lying on back
 If pAnim(cyc)=99
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(1.0,3.0)
   If pOldAnim(cyc)=99 Or pOldAnim(cyc)=150 Then transition=2 Else transition=5
   If pLimbY#(cyc,1)<wWaterLevel# Then transition=transition+5
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),transition
   pBlinkTim(cyc)=10 : pSquintRevert(cyc)=Rnd(0,45)
  EndIf
  randy=Rnd(0,50)
  If (randy=<1 And pHurtTim(cyc)=0) Or pAnimTim(cyc)=>Int(60/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,150) 
  DropWeapon(cyc,10)
 EndIf
 ;----------- 100-110: LOWER HURT ----------
 ;major stumble
 If pAnim(cyc)=100
  If pAnimTim(cyc)=1
   pAnimSpeed#(cyc)=Rnd#(2.0,4.0)
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,100),5
   pStagger#(cyc)=Rnd#(0.5,2.0)
   pBlinkTim(cyc)=10 : pSquintRevert(cyc)=Rnd(0,45)
  EndIf
  If pAnimTim(cyc)=>1
   pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/(60/pAnimSpeed#(cyc)))
   If pStagger#(cyc)<0 Then pStagger#(cyc)=0
   Advance(cyc,pHurtA#(cyc),pStagger#(cyc)) : pFallA#(cyc)=pHurtA#(cyc)
   If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc)
   If pAnimTim(cyc)>Int(85/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) : pPensiveTim(cyc)=100
   chance=pHP(cyc)*2
   If chance<200 Then chance=200
   randy=Rnd(0,chance)
   If randy=0 Then pHP(cyc)=0
  EndIf
  DropWeapon(cyc,10)
 EndIf
 ;minor standing pain
 If pAnim(cyc)=>101 And pAnim(cyc)=<105
  If pAnimTim(cyc)=1
   pAnimSpeed#(cyc)=Rnd#(1.0,3.0)
   If pAnim(cyc)=101 Then pAnimSpeed#(cyc)=Rnd#(2.0,3.0)  
   transition=2
   If pOldAnim(cyc)=>150 And pOldAnim(cyc)=<159 Then transition=5
   If pBlindTim(cyc)>0 And pOldAnim(cyc)=<11 Then transition=5
   If pOldAnim(cyc)=21 Or pOldAnim(cyc)=23 Or pOldAnim(cyc)=24 Then transition=10
   If pOldAnim(cyc)=30 Or pOldAnim(cyc)=31 Then transition=10
   If pLimbY#(cyc,1)<wWaterLevel# Then transition=transition+5
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),transition
   pBlinkTim(cyc)=10 : pSquintRevert(cyc)=Rnd(0,45)
  EndIf
  If pAnimTim(cyc)>0
   pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/5)
   If pStagger#(cyc)<0 Then pStagger#(cyc)=0
   Advance(cyc,pHurtA#(cyc),pStagger#(cyc)) : pFallA#(cyc)=pHurtA#(cyc)
   If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+1
   If pStagger#(cyc)<1.0
    chance=50
    If ActionPressed(cyc) Or DirPressed(cyc) Then chance=chance/2
    randy=Rnd(0,chance)
    If (randy=<1 And pHurtTim(cyc)=0) Or pAnimTim(cyc)=>Int(60/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) : pPensiveTim(cyc)=100 
   EndIf
  EndIf
  DropWeapon(cyc,10)
 EndIf
 ;hurt lying on front
 If pAnim(cyc)=109
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(1.0,2.0)
   If pOldAnim(cyc)=109 Or pOldAnim(cyc)=152 Then transition=2 Else transition=5
   If pLimbY#(cyc,1)<wWaterLevel# Then transition=transition+5
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),transition
   pBlinkTim(cyc)=10 : pSquintRevert(cyc)=Rnd(0,45)
  EndIf
  randy=Rnd(0,50)
  If (randy=<1 And pHurtTim(cyc)=0) Or pAnimTim(cyc)=>Int(50/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,152) 
  DropWeapon(cyc,10)
 EndIf
 ;----------- 110-120: AILMENTS ----------
 ;wake up from dizziness
 If pAnim(cyc)=110
  If pAnimTim(cyc)=0 
   If pBlindTim(cyc)=1 Then transition=10 Else transition=5
   Animate p(cyc),3,2.0,pSeq(cyc,110),transition
  EndIf
  If pBlinkTim(cyc)=0 Then pBlinkTim(cyc)=10 : pSquintRevert(cyc)=Rnd(0,45)
  If pAnimTim(cyc)>22 
   pDizzyTim(cyc)=0 : pBlindTim(cyc)=0
   ChangeAnim(cyc,0)
  EndIf
  DropWeapon(cyc,10)
 EndIf
 ;nurse broken hand
 If pAnim(cyc)=111
  If pAnimTim(cyc)=0
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
   pAnimSpeed#(cyc)=2.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),15/pAnimSpeed#(cyc)
   pBlinkTim(cyc)=10 : pSquintRevert(cyc)=Rnd(0,45)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/5)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
  If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+1
  randy=Rnd(0,290)
  If (randy=0 And pAnimTim(cyc)>10) Or pAnimTim(cyc)>Int(140/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
  DropWeapon(cyc,10)
 EndIf
 ;nurse broken arm
 If pAnim(cyc)=112
  If pAnimTim(cyc)=0
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
   pAnimSpeed#(cyc)=2.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),20/pAnimSpeed#(cyc)
   pBlinkTim(cyc)=10 : pSquintRevert(cyc)=Rnd(0,45)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/5)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
  If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+1 
  randy=Rnd(0,180)
  If (randy=0 And pAnimTim(cyc)>10) Or pAnimTim(cyc)>Int(90/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
  DropWeapon(cyc,10)
 EndIf
 ;nurse ribs
 If pAnim(cyc)=113
  If pAnimTim(cyc)=0
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
   pAnimSpeed#(cyc)=2.5
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,113),15/pAnimSpeed#(cyc)
   If pStagger#(cyc)>0.2 Then pStagger#(cyc)=0.2
   pBlinkTim(cyc)=10 : pSquintRevert(cyc)=Rnd(0,45)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/5)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
  If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+1
  randy=Rnd(0,270)
  If (randy=0 And pAnimTim(cyc)>10) Or pAnimTim(cyc)>Int(135/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
  DropWeapon(cyc,10)
 EndIf
 ;nurse broken leg
 If pAnim(cyc)=114
  If pAnimTim(cyc)=0
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
   pAnimSpeed#(cyc)=2.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,114),15/pAnimSpeed#(cyc)
   pBlinkTim(cyc)=10 : pSquintRevert(cyc)=Rnd(0,45)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/5)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
  If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+1
  randy=Rnd(0,230)
  If (randy=0 And pAnimTim(cyc)>10) Or pAnimTim(cyc)>Int(115/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
  DropWeapon(cyc,10)
 EndIf
 ;nurse head
 If pAnim(cyc)=115
  If pAnimTim(cyc)=0
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
   pAnimSpeed#(cyc)=2.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,115),15/pAnimSpeed#(cyc)
   If pStagger#(cyc)>0.2 Then pStagger#(cyc)=0.2
   pBlinkTim(cyc)=10 : pSquintRevert(cyc)=Rnd(0,45)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/5)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
  If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+1
  randy=Rnd(0,270)
  If (randy=0 And pAnimTim(cyc)>10) Or pAnimTim(cyc)>Int(135/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) 
  DropWeapon(cyc,10)
 EndIf
 ;----------- 120-140: FALLS ----------
 ;fall backwards onto back
 If pAnim(cyc)=120
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(2.0,3.0)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,120),7
   pStagger#(cyc)=Rnd(0.5,1.0)
   ResetMultiSting(cyc)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(85/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pAnimTim(cyc)=>Int(10/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(70/pAnimSpeed#(cyc)) Then FindSmashes(cyc,pLimbY#(cyc,36)) 
  If pAnimTim(cyc)=Int(60/pAnimSpeed#(cyc)) Then FallEffects(cyc) : FindSmashes(cyc,pY#(cyc))
  If pAnimTim(cyc)=>Int(110/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,150)
  DropWeapon(cyc,20)
 EndIf
 ;fall right onto front
 If pAnim(cyc)=121
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(1.85,2.75)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,121),7
   pStagger#(cyc)=Rnd(0.5,1.0)
   ResetMultiSting(cyc)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(70/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pAnimTim(cyc)=>Int(10/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(55/pAnimSpeed#(cyc)) Then FindSmashes(cyc,pLimbY#(cyc,36))
  If pAnimTim(cyc)=Int(45/pAnimSpeed#(cyc)) Then FallEffects(cyc) : FindSmashes(cyc,pY#(cyc))
  If pAnimTim(cyc)=>Int(95/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,152) : SharpTransition(cyc,152,0,180)
  DropWeapon(cyc,20)
 EndIf
 ;fall right onto hands & knees
 If pAnim(cyc)=122
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(1.75,2.5)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,122),7
   pStagger#(cyc)=Rnd(0.2,0.6)
   ResetMultiSting(cyc)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(50/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pAnimTim(cyc)=>Int(10/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(35/pAnimSpeed#(cyc)) Then FindSmashes(cyc,pLimbY#(cyc,36))
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then FallEffects(cyc) : FindSmashes(cyc,pY#(cyc))
  If pAnimTim(cyc)=>Int(90/pAnimSpeed#(cyc)) 
   ChangeAnim(cyc,154) : SharpTransition(cyc,154,0,180)
   randy=Rnd(0,1250-charHealth(pChar(cyc)))
   If randy=<25 Then pDT(cyc)=0
  EndIf
  DropWeapon(cyc,20)
 EndIf
 ;fall right onto one knee
 If pAnim(cyc)=123
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(1.75,2.5)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,123),7
   pStagger#(cyc)=Rnd(0.2,0.4)
   ResetMultiSting(cyc)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(50/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pAnimTim(cyc)=>Int(10/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(30/pAnimSpeed#(cyc)) Then FindSmashes(cyc,pLimbY#(cyc,36))
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then FallEffects(cyc) : FindSmashes(cyc,pY#(cyc))
  If pAnimTim(cyc)=>Int(75/pAnimSpeed#(cyc))
   ChangeAnim(cyc,156) : SharpTransition(cyc,156,0,270)
   randy=Rnd(0,1250-charHealth(pChar(cyc)))
   If randy=<25 Then pDT(cyc)=0
  EndIf
  DropWeapon(cyc,20)
 EndIf
 ;fall left onto front
 If pAnim(cyc)=124
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(1.85,2.75)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,124),7
   pStagger#(cyc)=Rnd(0.5,1.0)
   ResetMultiSting(cyc)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(70/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pAnimTim(cyc)=>Int(10/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(55/pAnimSpeed#(cyc)) Then FindSmashes(cyc,pLimbY#(cyc,36))
  If pAnimTim(cyc)=Int(45/pAnimSpeed#(cyc)) Then FallEffects(cyc) : FindSmashes(cyc,pY#(cyc))
  If pAnimTim(cyc)=>Int(95/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,152) : SharpTransition(cyc,152,0,180)
  DropWeapon(cyc,20)
 EndIf
 ;fall left onto hands & knees
 If pAnim(cyc)=125
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(1.75,2.5)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,125),7
   pStagger#(cyc)=Rnd(0.2,0.6)
   ResetMultiSting(cyc)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(50/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pAnimTim(cyc)=>Int(10/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(35/pAnimSpeed#(cyc)) Then FindSmashes(cyc,pLimbY#(cyc,36))
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then FallEffects(cyc) : FindSmashes(cyc,pY#(cyc))
  If pAnimTim(cyc)=>Int(90/pAnimSpeed#(cyc))
   ChangeAnim(cyc,154) : SharpTransition(cyc,154,0,180)
   randy=Rnd(0,1250-charHealth(pChar(cyc)))
   If randy=<25 Then pDT(cyc)=0
  EndIf
  DropWeapon(cyc,20)
 EndIf
 ;fall left onto one knee
 If pAnim(cyc)=126
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(1.75,2.5)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,126),7
   pStagger#(cyc)=Rnd(0.2,0.4)
   ResetMultiSting(cyc)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(50/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pAnimTim(cyc)=>Int(10/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(30/pAnimSpeed#(cyc)) Then FindSmashes(cyc,pLimbY#(cyc,36))
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then FallEffects(cyc) : FindSmashes(cyc,pY#(cyc))
  If pAnimTim(cyc)=>Int(75/pAnimSpeed#(cyc)) 
   ChangeAnim(cyc,156) : SharpTransition(cyc,156,0,90)
   randy=Rnd(0,1250-charHealth(pChar(cyc)))
   If randy=<25 Then pDT(cyc)=0
  EndIf
  DropWeapon(cyc,20)
 EndIf
 ;crumple forward onto front
 If pAnim(cyc)=127
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(1.5,2.25)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,127),7
   ResetMultiSting(cyc)
  EndIf
  If pAnimTim(cyc)=Int(35/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(85/pAnimSpeed#(cyc)) Then FallEffects(cyc) : FindSmashes(cyc,pY#(cyc))
  If pAnimTim(cyc)=>Int(140/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,152)
  DropWeapon(cyc,20)
 EndIf
 ;crumple forward onto hands and knees
 If pAnim(cyc)=128
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(1.5,2.25)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,128),7
   ResetMultiSting(cyc)
  EndIf
  If pAnimTim(cyc)=Int(35/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(85/pAnimSpeed#(cyc)) Then FallEffects(cyc) : FindSmashes(cyc,pY#(cyc))
  If pAnimTim(cyc)=>Int(110/pAnimSpeed#(cyc))
   ChangeAnim(cyc,154)
   randy=Rnd(0,1250-charHealth(pChar(cyc)))
   If randy=<25 Then pDT(cyc)=0
  EndIf
  DropWeapon(cyc,20)
 EndIf
 ;fall forward onto front
 If pAnim(cyc)=129
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(2.5,3.5)  
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,129),20/pAnimSpeed#(cyc)
   pStagger#(cyc)=Rnd(0.75,1.5)
   ResetMultiSting(cyc)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(60/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),pStagger#(cyc)) 
  If pAnimTim(cyc)=>Int(40/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(80/pAnimSpeed#(cyc)) Then FindSmashes(cyc,pLimbY#(cyc,36))
  If pAnimTim(cyc)=Int(70/pAnimSpeed#(cyc)) Then FallEffects(cyc) : FindSmashes(cyc,pY#(cyc))
  If pAnimTim(cyc)=>Int(120/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,152)
  DropWeapon(cyc,20)
 EndIf

 ;downgrade to hands & knees
 If pAnim(cyc)=137
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(1.0,2.5) : transition=2
   If pHurtTim(cyc)>0 Then pAnimSpeed#(cyc)=4.0 : transition=0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,137),transition
  EndIf
  If pAnimTim(cyc)=Int(40/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.25)
   ProduceSound(p(cyc),sFall,22050,0.25)
   ProduceSound(p(cyc),sThud,22050,0.25)
  EndIf
  If pAnimTim(cyc)=>Int(60/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,154)
  DropWeapon(cyc,20)
 EndIf
 ;downgrade to flat on front
 If pAnim(cyc)=138
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(1.0,2.5)
   If pOldAnim(cyc)=158 Then transition=5 Else transition=2
   If pHurtTim(cyc)>0 Then pAnimSpeed#(cyc)=6.0 : transition=0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,138),transition
  EndIf
  If pAnimTim(cyc)=Int(40/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.25)
   ProduceSound(p(cyc),sFall,22050,0.25)
   ProduceSound(p(cyc),sThud,22050,0.25)
  EndIf
  If pAnimTim(cyc)=>Int(50/pAnimSpeed#(cyc)) And pAnimSpeed#(cyc)=>4.0 Then ChangeAnim(cyc,109)
  If pAnimTim(cyc)=>Int(60/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,152)
  DropWeapon(cyc,20)
 EndIf
 ;downgrade to flat on back
 If pAnim(cyc)=139
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(1.5,3.0)
   If pHurtTim(cyc)>0 Then pAnimSpeed#(cyc)=5.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,139),0
  EndIf
  If pAnimTim(cyc)=Int(60/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.25)
   ProduceSound(p(cyc),sFall,22050,0.25)
   ProduceSound(p(cyc),sThud,22050,0.25)
  EndIf
  If pAnimTim(cyc)=>Int(80/pAnimSpeed#(cyc)) And pAnimSpeed#(cyc)=>4.0 Then ChangeAnim(cyc,99)
  If pAnimTim(cyc)=>Int(100/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,150)
  DropWeapon(cyc,20)
 EndIf
 ;----------- 140-150: NOVELTY FALLS ----------
 ;falling from a height
 If pAnim(cyc)=140
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(0.75,1.5)
   If pOldAnim(cyc)=21 Or pOldAnim(cyc)=23 Then transition=15 Else transition=5
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,140),transition
   If pGravity#(cyc)<0 Then pGravity#(cyc)=0
  EndIf
  pTA#(cyc)=RequestAngle#(cyc)
  If DirPressed(cyc) 
   Advance(cyc,pTA#(cyc),pSpeed#(cyc)) : pFallA#(cyc)=pTA#(cyc)
  Else
   If pGravity#(cyc)<0 Then Advance(cyc,pFallA#(cyc),pSpeed#(cyc))
  EndIf 
  If pY#(cyc)=pOldY#(cyc) Or (pY#(cyc)<pGround#(cyc)+5 And pGravity#(cyc)<0 And (pWeight#(cyc)>0 Or pY#(cyc)>wWaterLevel#)) Or (pY#(cyc)>wWaterLevel#-1 And pY#(cyc)<wWaterLevel#+5 And pWeight#(cyc)=<0) 
   If pY#(cyc)<wWaterLevel#+5
    ProduceSound(p(cyc),sSplash(Rnd(1,2)),11025,0)
    CreateSpurt(pX#(cyc),-1,pZ#(cyc),-1,5,5,8)
   Else
    vol#=MakePositive#(pGravity#(cyc))/10
    If vol#<0.1 Then vol#=0.1
    ProduceSound(p(cyc),sThud,22050,vol#)
    CreateSpurt(pX#(cyc),pY#(cyc)+1,pZ#(cyc),-1,2,5,7)
   EndIf
   If gotim>0 And pY#(cyc)>wWaterLevel# And pChar(cyc)<>charJesus
    If pGravity#(cyc)=<-4.0 And pGravity#(cyc)>-8.0 
     ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.5)
     charHealth(pChar(cyc))=charHealth(pChar(cyc))/2 : pHP(cyc)=0
     RiskInjury(cyc,4,1)
    EndIf
    If pGravity#(cyc)=<-8.0 
     ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
     charHealth(pChar(cyc))=0 : pHP(cyc)=0
     RiskInjury(cyc,4,1)
    EndIf
   EndIf
   ChangeAnim(cyc,141)
  EndIf
  DropWeapon(cyc,100)
 EndIf
 ;landing from a height
 If pAnim(cyc)=141
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=3.0
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,141),5
  EndIf
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If (pAnimTim(cyc)>Int(30/pAnimSpeed#(cyc)) And pHP(cyc)=<0) Or pAnimTim(cyc)>Int(60/pAnimSpeed#(cyc))
   ChangeAnim(cyc,0) : pPensiveTim(cyc)=100
  EndIf
  DropWeapon(cyc,100)
 EndIf 
 ;clamber
 If pAnim(cyc)=142
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=1.8
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,142),10/pAnimSpeed#(cyc) 
   pLaunchY#(cyc)=pY#(cyc) : pGravity#(cyc)=0
  EndIf
  pTA#(cyc)=RequestAngle#(cyc)
  factor#=100-GetPercent#(pAnimTim(cyc),Int(75/pAnimSpeed#(cyc)))
  Advance(cyc,pTA#(cyc),PercentOf#(pSpeed#(cyc),factor#)) : pFallA#(cyc)=pTA#(cyc)
  If pAnimTim(cyc)=<Int(8/pAnimSpeed#(cyc)) Then pGravity#(cyc)=pGravity#(cyc)+0.925;(Float#(pAgility(cyc))/100)
  pGravity#(cyc)=pGravity#(cyc)-0.4
  If pWeight#(cyc)=<0 And pY#(cyc)=<pLaunchY#(cyc) And pGravity#(cyc)<-0.1 Then pGravity#(cyc)=-0.1
  If pAnimTim(cyc)=Int(5/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sSwing,22050,0.1)
  If pAnimTim(cyc)=Int(10/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,Rnd(0.3,0.6))
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sFall,22050,0.25)
  If pAnimTim(cyc)=Int(35/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sThud,22050,0.25)
   CreateSpurt(pX#(cyc),pY#(cyc)+1,pZ#(cyc),-1,2,5,7)
  EndIf
  If pAnimTim(cyc)=Int(45/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)>Int(50/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) : pPensiveTim(cyc)=100
  DropWeapon(cyc,100)
 EndIf 
 ;----------- 150-160: GROUNDED STATES ----------
 ;lying on back
 If pAnim(cyc)=150
  newAnim=-1
  If pAnimTim(cyc)=0  
   transition=2
   If pOldAnim(cyc)=99 Then transition=5
   If pOldAnim(cyc)=160 Then transition=10
   Animate p(cyc),1,Rnd#(0.1,0.5),pSeq(cyc,150),transition
  EndIf
  If pDT(cyc)<optLieHP
   randy=Rnd(0,pDT(cyc))
   If randy=0 And pControl(cyc)=0 Then newAnim=151
   If pControl(cyc)>0 And (ActionPressed(cyc) Or DirPressed(cyc)) Then newAnim=151
  EndIf
  If FindActor(cyc)>0 And gamPromo<>104 Then newAnim=151
  If gotim>0 And charHealth(pChar(cyc))=<0 Then newAnim=160
  If newAnim=>0 Then ChangeAnim(cyc,newAnim)
  If pBlinkTim(cyc)<10 Then pBlinkTim(cyc)=10
 EndIf
 ;rise up off back onto hands & knees
 If pAnim(cyc)=151
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=PercentOf#(Rnd#(2.0,4.0),pAgility(cyc))
   If pOldAnim(cyc)=160 Then transition=5 Else transition=2
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,151),transition
  EndIf
  If pAnimTim(cyc)=Int(20/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(70/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,Rnd(0.3,0.6))
  If pAnimTim(cyc)=Int(45/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=>Int(75/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,154) : SharpTransition(cyc,154,0,180) 
 EndIf
 ;lying on front
 If pAnim(cyc)=152
  newAnim=-1
  If pAnimTim(cyc)=0
   transition=0 
   If pOldAnim(cyc)=109 Then transition=5
   If pOldAnim(cyc)=161 Then transition=10 
   Animate p(cyc),1,Rnd#(0.1,0.5),pSeq(cyc,152),transition
  EndIf
  randy=Rnd(0,1000)
  If randy=0 And pDT(cyc)>0 Then newAnim=159
  If pDT(cyc)<optLieHP
   randy=Rnd(0,pDT(cyc))
   If randy=0 And pControl(cyc)=0 Then newAnim=153
   If pControl(cyc)>0 And (ActionPressed(cyc) Or DirPressed(cyc)) Then newAnim=153
  EndIf
  If FindActor(cyc)>0 And gamPromo<>104 Then newAnim=153 
  If gotim>0 And charHealth(pChar(cyc))=<0 Then newAnim=161
  If newAnim=>0
   ChangeAnim(cyc,newAnim)
   If newAnim=159 Then SharpTransition(cyc,159,0,180) 
  EndIf
  If pBlinkTim(cyc)<10 Then pBlinkTim(cyc)=10
 EndIf
 ;rise up off front onto hands & knees
 If pAnim(cyc)=153
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=PercentOf#(Rnd#(2.0,4.0),pAgility(cyc))
   If pOldAnim(cyc)=161 Then transition=5 Else transition=2
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,153),transition
  EndIf
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,Rnd(0.3,0.6))
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=>Int(40/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,154)
 EndIf
 ;resting on hands & knees
 If pAnim(cyc)=154
  newAnim=-1
  If pOldAnim(cyc)=158 Or pOldAnim(cyc)=21 Then transition=15 Else transition=2
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd#(0.1,0.5),pSeq(cyc,154),transition
  chance=charHealth(pChar(cyc))
  If chance<300 Then chance=300
  randy=Rnd(0,chance)
  If randy=0 And pDT(cyc)>0 And pDT(cyc)<optLieHP Then pDT(cyc)=pDT(cyc)+Rnd(0,150-(charHealth(pChar(cyc))/10))
  If pAnimTim(cyc)>10 And DirPressed(cyc) Then newAnim=158 
  If pDT(cyc)>optLieHP Or charHealth(pChar(cyc))=<0 Then newAnim=Rnd(138,139)
  If GetUpViable(cyc)
   If pDT(cyc)<optCrawlHP
    randy=Rnd(0,pDT(cyc))
    If randy=0 And pControl(cyc)=0 Then newAnim=155
    If pControl(cyc)>0 And (ActionPressed(cyc) Or DirPressed(cyc)) And cMeditate(cyc)=0 Then newAnim=155
   EndIf
   If FindActor(cyc)>0 And gamPromo<>104 Then newAnim=155
  EndIf
  If pDT(cyc)=0 And (cMeditate(cyc) Or (pControl(cyc)=0 And pSitAgenda(cyc)>0))
   If charRole(pChar(cyc))=2 Or (pChar(cyc)=charStar And powerLearned(1)>0) Then newAnim=194 Else newAnim=21
  EndIf
  If newAnim=>0
   ChangeAnim(cyc,newAnim)
   If pAnim(cyc)=139 Then SharpTransition(cyc,139,0,180)
  EndIf
 EndIf
 ;rise up onto one knee
 If pAnim(cyc)=155
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=PercentOf#(Rnd#(2.0,4.0),pAgility(cyc))
   If pOldAnim(cyc)=158 Then transition=5 Else transition=2
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,155),transition
  EndIf
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,Rnd(0.3,0.6))
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=>Int(40/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,156)
  chance=charHealth(pChar(cyc))
  If chance<150 Then chance=150
  randy=Rnd(0,chance)
  If randy=0 And pAnimTim(cyc)>Int(20/pAnimSpeed#(cyc)) Then pHP(cyc)=0
 EndIf
 ;resting on one knee
 If pAnim(cyc)=156
  newAnim=-1
  If pAnimTim(cyc)=0 
   If pOldAnim(cyc)=65 Then transition=5 Else transition=2
   Animate p(cyc),1,Rnd#(0.1,0.5),pSeq(cyc,156),transition
  EndIf
  chance=charHealth(pChar(cyc))
  If chance<150 Then chance=150
  randy=Rnd(0,chance)
  If randy=0 And pDT(cyc)>25 And pDT(cyc)<optCrawlHP Then pDT(cyc)=pDT(cyc)+Rnd(0,150-(charHealth(pChar(cyc))/10))
  If pDT(cyc)>optCrawlHP Or charHealth(pChar(cyc))=<0 Then newAnim=137
  If pDT(cyc)=<25 And GetUpViable(cyc)
   randy=Rnd(0,pDT(cyc))
   If randy=0 And pControl(cyc)=0 Then newAnim=157
   If pControl(cyc)>0 And (DirPressed(cyc) Or ActionPressed(cyc)) And cMeditate(cyc)=0 Then newAnim=157
  EndIf
  If pDT(cyc)=0 And (cMeditate(cyc) Or (pControl(cyc)=0 And pSitAgenda(cyc)>0))
   If charRole(pChar(cyc))=2 Or (pChar(cyc)=charStar And powerLearned(1)>0) Then newAnim=193 Else newAnim=21
  EndIf
  If FindActor(cyc)>0 And gamPromo<>104 And GetUpViable(cyc) Then newAnim=157
  If newAnim=>0 Then ChangeAnim(cyc,newAnim)
 EndIf
 ;rise up onto feet
 If pAnim(cyc)=157
  newAnim=-1 
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=PercentOf#(Rnd#(2.0,4.0),pAgility(cyc))
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,157),2
  EndIf
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,Rnd(0.3,0.6))
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=>Int(40/pAnimSpeed#(cyc)) Then newAnim=0 : pHP(cyc)=charHealth(pChar(cyc))
  chance=charHealth(pChar(cyc))
  If chance<150 Then chance=150
  randy=Rnd(0,chance)
  If randy=0 And pAnimTim(cyc)=<Int(30/pAnimSpeed#(cyc)) Then pHP(cyc)=0
  If newAnim=>0 Then ChangeAnim(cyc,newAnim) : pPensiveTim(cyc)=100 
 EndIf
 ;crawling
 If pAnim(cyc)=158
  newAnim=-1
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=pSpeed#(cyc)*1.5
   If pAnimSpeed#(cyc)<0.5*1.5 Then pAnimSpeed#(cyc)=0.5*1.5
   If pAnimSpeed#(cyc)>0.7*1.5 Then pAnimSpeed#(cyc)=0.7*1.5
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,158),15
  EndIf
  pTA#(cyc)=RequestAngle#(cyc)
  If DirPressed(cyc) Then Advance(cyc,pTA#(cyc),pSpeed#(cyc)/4) : pFallA#(cyc)=pTA#(cyc)
  pStepTim#(cyc)=pStepTim#(cyc)+1
  chance=charHealth(pChar(cyc))
  If chance<300 Then chance=300
  randy=Rnd(0,chance)
  If randy=0 And pDT(cyc)>0 And pDT(cyc)<optLieHP Then pDT(cyc)=pDT(cyc)+Rnd(0,150-(charHealth(pChar(cyc))/10))
  If pAnimTim(cyc)>5 And DirPressed(cyc)=0 Then newAnim=154
  If pDT(cyc)>optLieHP Or charHealth(pChar(cyc))=<0 Then newAnim=Rnd(138,139)
  If pDT(cyc)<optCrawlHP And GetUpViable(cyc)
   randy=Rnd(0,pDT(cyc))
   If randy=0 And pControl(cyc)=0 Then newAnim=155
   If pControl(cyc)>0 And (ActionPressed(cyc) Or DirPressed(cyc)) And cMeditate(cyc)=0 Then newAnim=155
  EndIf
  If pDT(cyc)=0 And (cMeditate(cyc) Or (pControl(cyc)=0 And pSitAgenda(cyc)>0))
   If charRole(pChar(cyc))=2 Or (pChar(cyc)=charStar And powerLearned(1)>0) Then newAnim=194 Else newAnim=21
  EndIf
  If newAnim=>0
   ChangeAnim(cyc,newAnim)
   If pAnim(cyc)=139 Then SharpTransition(cyc,139,0,180)
  EndIf
 EndIf
 ;roll onto back
 If pAnim(cyc)=159
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(2.25,3.0)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,159),0
  EndIf
  If pAnimTim(cyc)=Int(5/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(35/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(75/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,Rnd(0.3,0.6))
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(55/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=>Int(100/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,150)
  DropWeapon(cyc,20)
 EndIf
 ;----------- 160-170: DEATH THROES ----------
 ;dying
 If pAnim(cyc)=160 Or pAnim(cyc)=161
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=1.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),5
   If charAttacker(pChar(cyc))>0
    ChangeRelationship(pChar(cyc),charAttacker(pChar(cyc)),-1)
    charAngerTim(pChar(cyc),charAttacker(pChar(cyc)))=1000
   EndIf 
  EndIf
  If pAnimTim(cyc)=Int(5/pAnimSpeed#(cyc))
   chDeath=EmitSound(sDeath,p(cyc)) 
   ChannelPitch chDeath,GetVoice(cyc)
   For v=1 To no_plays
    If cyc<>v Then pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=250
   Next
  EndIf
  charSoul(pChar(cyc))=charSoul(pChar(cyc))+Rnd(0,1)
  excluded=0
  If AtWar(cyc) And charRole(pChar(cyc))=1 And pChar(cyc)<>charPilate Then excluded=1
  If gamStory=39 And pChar(cyc)=charJesus Then excluded=1
  If gamStory=41 And pChar(cyc)=charStar And gamLocation=charLocation(charJesus) Then excluded=1
  If gamStory=51 And pChar(cyc)=charPilate Then excluded=1
  If gamStory=54 And gamLocation=15 And pChar(cyc)=charSatan Then excluded=1
  If pAnimTim(cyc)>Int(50/pAnimSpeed#(cyc)) And pAnimTim(cyc)<Int(120/pAnimSpeed#(cyc)) And excluded=0
   chance=225-pAnimTim(cyc)
   If pChar(cyc)=charStar And AtWar(cyc) Then chance=chance/2
   randy=Rnd(0,chance)
   If randy=<1 Or (pAnimTim(cyc)=Int(100/pAnimSpeed#(cyc)) And DeathViable(pChar(cyc))=0)
    If ChannelPlaying(chDeath) Then StopChannel chDeath
    ProduceSound(p(cyc),sChoke,GetVoice(cyc),0.25)
    If pAnim(cyc)=160 Then ChangeAnim(cyc,151)
    If pAnim(cyc)=161 Then ChangeAnim(cyc,153)
    charHealth(pChar(cyc))=250 : pHP(cyc)=charHealth(pChar(cyc))
    If pDT(cyc)=>optLieHP Then pDT(cyc)=optLieHP/2
   EndIf
  EndIf
  excluded=0 
  If AtWar(cyc) Then excluded=1
  If gamStory=51 And pChar(cyc)=charPilate Then excluded=1
  If gamStory=54 And pChar(cyc)=charSatan Then excluded=1
  If pAnimTim(cyc)=Int(150/pAnimSpeed#(cyc)) And charAttacker(pChar(cyc))>0 And excluded=0
   If charRole(charAttacker(pChar(cyc)))=0 Then charMind(charAttacker(pChar(cyc)))=charMind(charAttacker(pChar(cyc)))/2
   charSoul(charAttacker(pChar(cyc)))=-1000
   For v=1 To no_plays
    If charRelationship(pChar(v),pChar(cyc))>0 Or charRole(pChar(v))=1
     charAngerTim(pChar(v),charAttacker(pChar(cyc)))=1000
     charRelationship(pChar(v),charAttacker(pChar(cyc)))=-1
    EndIf
    If cyc<>v And charRole(pChar(v))=1 And charAttacker(pChar(cyc))=charStar Then areaWarrant(gamLocation)=5
   Next
  EndIf
  If pAnimTim(cyc)>Int(150/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,pAnim(cyc)+2)
  DropWeapon(cyc,0)
 EndIf
 ;dead on back
 If pAnim(cyc)=162 
  Animate p(cyc),0,1.0,pSeq(cyc,150),10
  If pBlinkTim(cyc)<10 Then pBlinkTim(cyc)=10
  If charSoul(pChar(cyc))>0 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))-1  
  If pControl(cyc)>0 And cMeditate(cyc) Then cMeditateHold(cyc)=cMeditateHold(cyc)+1 Else cMeditateHold(cyc)=0
  If pAnimTim(cyc)>20 And pControl(cyc)>0 And cMeditateHold(cyc)>100 And charSoul(pChar(cyc))>0 
   ProduceSound(0,sMiracle,22050,1)
   charHealth(pChar(cyc))=250 : charSoul(pChar(cyc))=0
  EndIf
  If charHealth(pChar(cyc))>0 Then ChangeAnim(cyc,150)
 EndIf
 ;dead on front
 If pAnim(cyc)=163 
  Animate p(cyc),0,1.0,pSeq(cyc,152),10
  If pBlinkTim(cyc)<10 Then pBlinkTim(cyc)=10
  If charSoul(pChar(cyc))>0 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))-1 
  If pControl(cyc)>0 And cMeditate(cyc) Then cMeditateHold(cyc)=cMeditateHold(cyc)+1 Else cMeditateHold(cyc)=0
  If pAnimTim(cyc)>20 And pControl(cyc)>0 And cMeditateHold(cyc)>100 And charSoul(pChar(cyc))>0 
   ProduceSound(0,sMiracle,22050,1)
   charHealth(pChar(cyc))=250 : charSoul(pChar(cyc))=0
  EndIf
  If charHealth(pChar(cyc))>0 Then ChangeAnim(cyc,152)
 EndIf
 ;nervous breakdown
 If pAnim(cyc)=164
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=1.0 
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,164),5
   ProduceSound(p(cyc),sBreakdown,GetVoice(cyc),1)
  EndIf
  If pAnimTim(cyc)=Int(35/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(150/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),22050,0.5)
  If pAnimTim(cyc)=Int(60/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(180/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(240/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(270/pAnimSpeed#(cyc)) Then pStepTim(cyc)=99
  If pAnimTim(cyc)=Int(55/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sFall,22050,0.5)
   ProduceSound(p(cyc),sThud,22050,0.25)
  EndIf
  charSoul(pChar(cyc))=charSoul(pChar(cyc))-Rnd(0,1)
  If pAnimTim(cyc)>Int(270/pAnimSpeed#(cyc))
   If pChar(cyc)<>charJesus And pChar(cyc)<>charMary Then charMind(pChar(cyc))=-1000 : charOldMind(pChar(cyc))=charMind(pChar(cyc))
   ChangeAnim(cyc,0) : pAgenda(cyc)=1
  EndIf
  DropWeapon(cyc,0)
 EndIf
 ;crucified
 If pAnim(cyc)=165
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(0.1,0.5)
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,165),10
  EndIf
  If gotim>0 And gamPromo=0
   charHealth(pChar(cyc))=charHealth(pChar(cyc))-Rnd(0,1)
   If charMind(pChar(cyc))>0 Then charMind(pChar(cyc))=charMind(pChar(cyc))-Rnd(0,1)
   charSoul(pChar(cyc))=charSoul(pChar(cyc))+Rnd(0,1)
   If charHealth(pChar(cyc))=<0 And DeathViable(pChar(cyc)) Then ChangeAnim(cyc,166)
  EndIf
  If pControl(cyc)>0 And cMeditate(cyc) Then cMeditateHold(cyc)=cMeditateHold(cyc)+1 Else cMeditateHold(cyc)=0
  If pAnimTim(cyc)>20 And pControl(cyc)>0 And cMeditateHold(cyc)>250 And charSoul(pChar(cyc))>0 And gamPromo=0 
   ProduceSound(0,sMiracle,22050,1)
   ProduceSound(p(cyc),sSwing,20000,0.5)
   EntityType pPivot(cyc),1,0
   Advance(cyc,pA#(cyc),5)
   pGravity#(cyc)=1.0
   ChangeAnim(cyc,140)
   charCrucified(pChar(cyc))=0
   For v=1 To no_plays
    If cyc<>v Then pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
   Next
  EndIf
 EndIf
 ;crucified death
 If pAnim(cyc)=166
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=1.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,166),5
  EndIf
  If pAnimTim(cyc)=Int(5/pAnimSpeed#(cyc))
   chDeath=EmitSound(sDeath,p(cyc)) 
   ChannelPitch chDeath,GetVoice(cyc)
   For v=1 To no_plays
    If cyc<>v Then pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=250
   Next
  EndIf
  charSoul(pChar(cyc))=charSoul(pChar(cyc))+Rnd(0,1)
  If pAnimTim(cyc)>Int(150/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,167)
 EndIf
 ;dead on cross
 If pAnim(cyc)=167 
  Animate p(cyc),0,1.0,pSeq(cyc,167),10
  If charSoul(pChar(cyc))>0 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))-1 
  If pControl(cyc)>0 And cMeditate(cyc) Then cMeditateHold(cyc)=cMeditateHold(cyc)+1 Else cMeditateHold(cyc)=0 
  If pAnimTim(cyc)>20 And pControl(cyc)>0 And cMeditateHold(cyc)>100 And charSoul(pChar(cyc))>0 
   ProduceSound(0,sMiracle,22050,1)
   charHealth(pChar(cyc))=250 : charSoul(pChar(cyc))=0
  EndIf
  If charHealth(pChar(cyc))>0 Then ChangeAnim(cyc,165)
  If pBlinkTim(cyc)<10 Then pBlinkTim(cyc)=10
 EndIf
 ;----------- 180-190: GESTURES ----------
 ;promo stance
 If pAnim(cyc)=180
  If pAnimTim(cyc)=0
   anim=170+pPromoStance(cyc)
   If anim=>172 And anim=<173 And pHolding(cyc)>0 Then anim=171
   pAnimSpeed#(cyc)=0.5
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,anim),10
  EndIf
  randy=Rnd(0,200)
  If randy=<1 And pAnimTim(cyc)>20 Then ChangeAnim(cyc,0) 
  pFocBlock(cyc)=25
 EndIf
 ;get outta here
 If pAnim(cyc)=181
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=2.0 : Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10/pAnimSpeed#(cyc)
  If pAnimTim(cyc)=>Int(85/pAnimSpeed#(cyc)) Or pDizzyTim(cyc)>0 Or pBlindTim(cyc)>0 Then ChangeAnim(cyc,0) 
  pFocBlock(cyc)=25
 EndIf
 ;go ahead
 If pAnim(cyc)=182
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=2.5 : Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10/pAnimSpeed#(cyc)
  If pAnimTim(cyc)=>Int(90/pAnimSpeed#(cyc)) Or pDizzyTim(cyc)>0 Or pBlindTim(cyc)>0 Then ChangeAnim(cyc,0) 
  pFocBlock(cyc)=25
 EndIf
 ;deep in thought
 If pAnim(cyc)=183
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=0.5 : Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10/pAnimSpeed#(cyc)
  If pAnimTim(cyc)=>Int(80/pAnimSpeed#(cyc)) Or pDizzyTim(cyc)>0 Or pBlindTim(cyc)>0 Then ChangeAnim(cyc,0) 
 EndIf
 ;pat chest
 If pAnim(cyc)=184
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=2.0 : Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10/pAnimSpeed#(cyc)
  If pAnimTim(cyc)=>Int(105/pAnimSpeed#(cyc)) Or pDizzyTim(cyc)>0 Or pBlindTim(cyc)>0 Then ChangeAnim(cyc,0) 
  pFocBlock(cyc)=25
 EndIf
 ;shrug shoulders
 If pAnim(cyc)=185
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=1.5 : Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10/pAnimSpeed#(cyc)
  If pAnimTim(cyc)=>Int(80/pAnimSpeed#(cyc)) Or pDizzyTim(cyc)>0 Or pBlindTim(cyc)>0 Then ChangeAnim(cyc,0) 
  pFocBlock(cyc)=25
 EndIf
 ;go away
 If pAnim(cyc)=186
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=1.0 : Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10/pAnimSpeed#(cyc)
  If pAnimTim(cyc)=>Int(90/pAnimSpeed#(cyc)) Or pDizzyTim(cyc)>0 Or pBlindTim(cyc)>0 Then ChangeAnim(cyc,0) 
  pFocBlock(cyc)=25
 EndIf
 ;disappointment
 If pAnim(cyc)=187
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=0.8 : Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10/pAnimSpeed#(cyc)
  If pAnimTim(cyc)=>Int(90/pAnimSpeed#(cyc)) Or pDizzyTim(cyc)>0 Or pBlindTim(cyc)>0 Then ChangeAnim(cyc,0) 
 EndIf
 ;point at ground
 If pAnim(cyc)=188
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=1.25 : Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10/pAnimSpeed#(cyc)
  If pAnimTim(cyc)=>Int(90/pAnimSpeed#(cyc)) Or pDizzyTim(cyc)>0 Or pBlindTim(cyc)>0 Then ChangeAnim(cyc,0) 
  pFocBlock(cyc)=25
 EndIf
 ;------------- 190-200: PROSTRATION ------------
 ;kneel down
 If pAnim(cyc)=190
  If gamStory=>29 And gamStory<>60 And charRole(pChar(cyc))=2 And pControl(cyc)=0 And pSitAgenda(cyc)>250 Then FaceMecca(cyc)
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=PercentOf#(Rnd#(2.0,3.0),pAgility(cyc))
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,190),5
   If pHolding(cyc)>0 And weapHold(weapType(pHolding(cyc)))=3 Then DropWeapon(cyc,0)
  EndIf
  If pAnimTim(cyc)=Int(10/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(40/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,0.5)
  If pAnimTim(cyc)=Int(20/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sFall,22050,0.1)
   ProduceSound(p(cyc),sThud,22050,0.1)
  EndIf
  If pAnimTim(cyc)>Int(50/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,191)
  DropWeapon(cyc,250)
 EndIf 
 ;kneeling
 If pAnim(cyc)=191
  newAnim=-1
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd#(0.1,0.3) : transition=10
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,191),transition
  EndIf
  If pControl(cyc)>0 And cMeditate(cyc) And pChar(cyc)=charStar And powerLearned(1)>0 And charMind(pChar(cyc))>0 Then newAnim=193
  If (pControl(cyc)=0 Or FindActor(cyc)>0) And pSitAgenda(cyc)>250 Then newAnim=193
  If pAnimTim(cyc)>10
   If pControl(cyc)>0 And cMeditate(cyc)=0
    If DirPressed(cyc) Or ActionPressed(cyc) Then newAnim=192
   EndIf
   If pControl(cyc)>0 And charMind(pChar(cyc))=<0 Then newAnim=192
   If pControl(cyc)=0 And pSitAgenda(cyc)=0 Then newAnim=192
  EndIf
  If newAnim=>0 Then ChangeAnim(cyc,newAnim)
  pPranaX(cyc)=0 : pPranaY(cyc)=0
  pChakra(cyc)=0 : pNadi(cyc)=0
  If FindActor(cyc)=0 Then pBlinkTim(cyc)=10
  If pChar(cyc)=charStar And gamStory=61 Then pBlinkTim(cyc)=0 
 EndIf
 ;stand up
 If pAnim(cyc)=192
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=PercentOf#(Rnd#(2.5,4.0),pAgility(cyc))
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,192),10/pAnimSpeed#(cyc)
  EndIf
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(45/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,0.25)
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)>Int(60/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
  pSitAgenda(cyc)=0
  DropWeapon(cyc,250)
 EndIf 
 ;bow down
 If pAnim(cyc)=193
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=2.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,193),5
  EndIf
  If pAnimTim(cyc)=Int(20/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(40/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,0.5)
  If pAnimTim(cyc)>Int(55/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,194)
  pBlinkTim(cyc)=10
 EndIf
 ;praying
 If pAnim(cyc)=194 
  anim=194 : transition=10
  If pY#(cyc)>pGround#(cyc)+5 And pWeight#(cyc)>0 Then anim=23 : transition=10
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   pAnimSpeed#(cyc)=Rnd#(0.1,0.3)
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,anim),10
   pState(cyc)=anim
  EndIf
  If pChar(cyc)=charStar And cMeditate(cyc) And charSoul(pChar(cyc))>0 Then chWordTargetVol#=0.25
  If pControl(cyc)>0 And pChar(cyc)=charStar Then ControlPrana(cyc) 
  If pAnimTim(cyc)>10
   If ((pAnimTim(cyc)>500 Or charPower(pChar(cyc))=20) And pControl(cyc)>0 And charSoul(pChar(cyc))<-10) Or pChar(cyc)=charSatan
    If pChar(cyc)=charStar And cMeditate(cyc) Then chWordTargetVol#=0.25
    limb=13
    CreateParticle(pLimbX#(cyc,limb),pLimbY#(cyc,limb)+1,pLimbZ#(cyc,limb),pA#(cyc),9)
    randy=Rnd(0,20)
    If randy=<1 Then CreateParticle(pLimbX#(cyc,limb),pLimbY#(cyc,limb)+1,pLimbZ#(cyc,limb),-1,2)
    If randy=2 Then CreateParticle(pLimbX#(cyc,limb),pLimbY#(cyc,limb)+1,pLimbZ#(cyc,limb),-1,13)
    limb=26
    CreateParticle(pLimbX#(cyc,limb),pLimbY#(cyc,limb)+1,pLimbZ#(cyc,limb),pA#(cyc),9)
    randy=Rnd(0,20)
    If randy=<1 Then CreateParticle(pLimbX#(cyc,limb),pLimbY#(cyc,limb)+1,pLimbZ#(cyc,limb),-1,2)
    If randy=2 Then CreateParticle(pLimbX#(cyc,limb),pLimbY#(cyc,limb)+1,pLimbZ#(cyc,limb),-1,13)
    If cMeditate(cyc)=0 And cOldMeditate(cyc)=1 And pChar(cyc)=charStar And gamPromo=0 
     ProduceSound(0,sMiracle,18000,1) : ProduceSound(0,sMiracle,11000,1)
     charPower(pChar(cyc))=20 : charPowerTim(pChar(cyc))=1000
     pScar(cyc,45)=4 : pScar(cyc,46)=4
     charDemeanour(pChar(cyc))=1
     ChangeAnim(cyc,196)
    EndIf
   EndIf
  EndIf
  For v=1 To no_plays
   randy=Rnd(0,100)
   If randy=<1 And cyc<>v And InProximity(cyc,v,30) And pAnim(v)=194 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))+1
  Next
  If pAnimTim(cyc)>20
   abort=0
   If pControl(cyc)>0 And FindActor(cyc)=0  And cMeditate(cyc)=0 And pPranaY(cyc)=0 Then abort=1
   If pControl(cyc)>0 And FindActor(cyc)=0 And charMind(pChar(cyc))=<0 Then abort=1
   If (pControl(cyc)=0 Or FindActor(cyc)>0) And pSitAgenda(cyc)<250 Then abort=1
   If pChar(cyc)=charOvershadow(charStar) And charOvershadow(charStar)<>charStar Then abort=1
   If abort=1 Then ChangeAnim(cyc,196)
  EndIf
  pBlinkTim(cyc)=10
 EndIf
 ;consolidate power
 If pAnim(cyc)=195
  anim=194 : transition=5
  If charPower(pChar(cyc))=7 Then anim=25 : transition=10 
  pChangeTim(cyc)=pChangeTim(cyc)-1
  If pChangeTim(cyc)<0 Then pChangeTim(cyc)=0
  If charPower(pChar(cyc))=17 And pHolding(cyc)>0 And pChangeTim(cyc)=0 Then pState(cyc)=-1
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   pAnimSpeed#(cyc)=Rnd#(0.1,0.3)  
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,anim),transition
   pState(cyc)=anim
   pLaunchY#(cyc)=pY#(cyc)
  EndIf
  chWordTargetVol#=0.25
  If pAnimTim(cyc)>10 Then ManipulationEffects(cyc,0)
  If charPower(pChar(cyc))=14 And (charOvershadow(pChar(cyc))=0 Or charOvershadow(pChar(cyc))=pChar(cyc)) Then ChangeAnim(cyc,196)
  If powerActivate(charPower(pChar(cyc)))=1 Or (ActionPressed(cyc) And charPower(pChar(cyc))<>14) Or charSoul(pChar(cyc))=<0 Or charPower(pChar(cyc))=0 Or gamPromo>0
   ChangeAnim(cyc,196)
  EndIf
  pBlinkTim(cyc)=10
 EndIf
 ;release prayer
 If pAnim(cyc)=196
  If pAnimTim(cyc)=0 
   pAnimSpeed#(cyc)=2.5
   Animate p(cyc),3,-pAnimSpeed#(cyc),pSeq(cyc,193),5
  EndIf
  If pAnimTim(cyc)=Int(20/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(40/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),0,0.5)
  If pAnimTim(cyc)>Int(55/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,191)
  pBlinkTim(cyc)=10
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
Function SharpTransition(cyc,anim,location,angle#)
 ;location
 If location=1
  pX#(cyc)=EntityX(FindChild(p(cyc),"Hips"),1)
  pZ#(cyc)=EntityZ(FindChild(p(cyc),"Hips"),1)
  pOldX#(cyc)=pX#(cyc) : pOldZ#(cyc)=pZ#(cyc)
 EndIf
 ;orientation
 If angle#<0 Then pA#(cyc)=EntityYaw(FindChild(p(cyc),"Hips"),1)
 If angle#=>0 Then pA#(cyc)=pA#(cyc)+angle# 
 pA#(cyc)=CleanAngle#(pA#(cyc)) 
 pTA#(cyc)=pA#(cyc)
 ;immediate transition 
 Animate p(cyc),1,1,pSeq(cyc,anim),0
End Function

;INSTANT TURN (TO FACE ENTITY)
Function InstantTurn(cyc,entity)
 If entity>0
  PointEntity p(cyc),entity
  pA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
  RotateEntity p(cyc),0,pA#(cyc),0
 EndIf
End Function

;FACE MECCA
Function FaceMecca(cyc)
 If gamLocation=14
  PointEntity p(cyc),FindChild(wArchitecture,"Kaba")
 Else
  If gamLocation=18 Then PositionEntity dummy,0,pY#(cyc),600 ;north
  If gamLocation=17 Then PositionEntity dummy,600,pY#(cyc),600 ;north east
  If gamLocation=13 Then PositionEntity dummy,600,pY#(cyc),0 ;east
  If gamLocation=1 Or gamLocation=5 Or gamLocation=9 Then PositionEntity dummy,600,pY#(cyc),-600 ;south east
  If gamLocation=2 Or gamLocation=6 Or gamLocation=10 Then PositionEntity dummy,pY#(cyc),0,-600 ;south
  If gamLocation=3 Or gamLocation=4 Or gamLocation=7 Or gamLocation=8 Or gamLocation=11 Or gamLocation=12 Then PositionEntity dummy,-600,pY#(cyc),-600 ;south west
  If gamLocation=15 Or gamLocation=16 Then PositionEntity dummy,600,pY#(cyc),0 ;west
  If gamLocation=19 Or gamLocation=20 Then PositionEntity dummy,-600,pY#(cyc),600 ;north west
  PointEntity p(cyc),dummy
 EndIf
 pA#(cyc)=CleanAngle#(EntityYaw(p(cyc)))
 RotateEntity p(cyc),0,pA#(cyc),0
End Function

;ADVANCE
Function Advance(cyc,angle#,distance#)
 RotateEntity pPivot(cyc),0,angle#,0
 MoveEntity pPivot(cyc),0,0,distance#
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
 If EntityPitch(limb)<-30 Then RotateEntity limb,-30,EntityYaw(limb),EntityRoll(limb)
 If EntityPitch(limb)>10 Then RotateEntity limb,10,EntityYaw(limb),EntityRoll(limb)
 ;Y limitations
 If EntityYaw(limb)<-40 Then RotateEntity limb,EntityPitch(limb),-40,EntityRoll(limb)
 If EntityYaw(limb)>40 Then RotateEntity limb,EntityPitch(limb),40,EntityRoll(limb) 
 ;Z limitations
 RotateEntity limb,EntityPitch(limb),EntityYaw(limb),0
 ;preserve long hair
 hair=FindChild(p(cyc),"H_Long")
 pitch=-EntityPitch(limb)
 If pitch<10 Then pitch=pitch+(GetDiff#(pitch,10)/4)
 RotateEntity hair,PercentOf#(pitch,75),-(EntityYaw(limb)/2),0
End Function

;POINT EYES (at object)
Function LookAtObject(cyc,entity)
 For count=1 To 2
  ;identify limbs involved
  If count=1 Then limb=FindChild(p(cyc),"L_Eye")
  If count=2 Then limb=FindChild(p(cyc),"R_Eye") 
  ;stabilize and point
  PointEntity limb,entity
  ;X limitations
  If EntityPitch(limb)<-20 Then RotateEntity limb,-20,EntityYaw(limb),EntityRoll(limb)
  If EntityPitch(limb)>20 Then RotateEntity limb,20,EntityYaw(limb),EntityRoll(limb)
  ;Y limitations
  If EntityYaw(limb)<-20 Then RotateEntity limb,EntityPitch(limb),-20,EntityRoll(limb)
  If EntityYaw(limb)>20 Then RotateEntity limb,EntityPitch(limb),20,EntityRoll(limb) 
  ;Z limitations
  RotateEntity limb,EntityPitch(limb),EntityYaw(limb),0
 Next
End Function

;POINT EYES (at human)
Function LookAtPerson(cyc,v)
 For count=1 To 2
  ;identify eyes involved
  If count=1
   limb=FindChild(p(cyc),"L_Eye")
   PointEntity limb,FindChild(p(v),"R_Eye")
  EndIf
  If count=2
   limb=FindChild(p(cyc),"R_Eye") 
   PointEntity limb,FindChild(p(v),"L_Eye")
  EndIf
  ;X limitations
  If EntityPitch(limb)<-20 Then RotateEntity limb,-20,EntityYaw(limb),EntityRoll(limb)
  If EntityPitch(limb)>20 Then RotateEntity limb,20,EntityYaw(limb),EntityRoll(limb)
  ;Y limitations
  If EntityYaw(limb)<-20 Then RotateEntity limb,EntityPitch(limb),-20,EntityRoll(limb)
  If EntityYaw(limb)>20 Then RotateEntity limb,EntityPitch(limb),20,EntityRoll(limb) 
  ;Z limitations
  RotateEntity limb,EntityPitch(limb),EntityYaw(limb),0
 Next
End Function

;POINT ARM
Function PointArm(cyc,entity)
 ;preserve arm
 limb=FindChild(p(cyc),"L_Bicep")
 startXA#=EntityPitch(limb)
 startYA#=EntityYaw(limb)
 startZA#=EntityRoll(limb)
 ;redirect arm
 PointEntity limb,entity
 newXA#=EntityPitch(limb)+startXA#
 If newXA#<-100 Then newXA#=-100
 If newXA#>15 Then newXA#=15
 newYA#=(EntityYaw(limb)+startYA#)-35
 If newYA#<-90 Then newYA#=-90
 If newYA#>60 Then newYA#=60
 newZA#=startZA#
 RotateEntity limb,newXA#,newYA#,newZA#
End Function

;HEAD VIABLE?
Function HeadViable(cyc)
 viable=0
 If pDizzyTim(cyc)=0 And pBlindTim(cyc)=0
  If pAnim(cyc)<20 Then viable=1 ;movement
  If pAnim(cyc)=0 And pState(cyc)=8 Then viable=0 ;exclude exhausted
  If pAnim(cyc)=21 Then viable=1 ;sitting
  If pAnim(cyc)=25 And powerHand(charPower(pChar(cyc)))=<1 Then viable=1 ;manipulating 
  If pAnim(cyc)=>154 And pAnim(cyc)=<158 And pDT(cyc)=<0 Then viable=1 ;lucid while down
  If pAnim(cyc)=165 Then viable=1 ;lucid on the cross
  If pAnim(cyc)=180 Then viable=1 ;speech gesture
  If pAnim(cyc)=191 ;kneeling 
   If FindActor(cyc)>0 Then viable=1 
   If pChar(cyc)=charStar And gamStory=61 Then viable=1 
  EndIf
 EndIf
 Return viable
End Function

;GRIMACE VIABLE?
Function GrimaceViable(cyc)
 viable=1
 ;exceptions
 If pAnim(cyc)<20 Then viable=0 ;movement
 If pAnim(cyc)=21 Or pAnim(cyc)=23 Or pAnim(cyc)=24 Then viable=0 ;meditating
 If pAnim(cyc)=>30 And pAnim(cyc)=<32 And pState(cyc)<>32 Then viable=0 ;hugging
 If pAnim(cyc)=56 Or pAnim(cyc)=57 Then viable=0 ;eating/drinking
 If pAnim(cyc)=150 Or pAnim(cyc)=152 Or pAnim(cyc)=154 Or pAnim(cyc)=156 Then viable=0 ;lying
 If pAnim(cyc)=162 Or pAnim(cyc)=163 Or pAnim(cyc)=167 Then viable=0 ;dead
 If pAnim(cyc)=165 Then viable=0 ;crucified 
 If pAnim(cyc)=>190 And pAnim(cyc)=<196 Then viable=0 ;praying
 Return viable
End Function

;TURN VIABLE
Function TurnViable(cyc) ;1=swift, 2=slow
 viable=1
 ;slower variations
 If pAnim(cyc)=32 Then viable=2 ;hug withdraw
 If pAnim(cyc)=53 Then viable=2 ;throwing
 If pAnim(cyc)=56 Or pAnim(cyc)=57 Then viable=0 ;eating/drinking
 If pAnim(cyc)=>60 And pAnim(cyc)=<79 Then viable=2 ;attacks
 If pAnim(cyc)=>90 And pAnim(cyc)=<95 Then viable=2 ;upper hurt
 If pAnim(cyc)=>100 And pAnim(cyc)=<105 Then viable=2 ;lower hurt 
 If pAnim(cyc)=140 Then viable=2 ;falling from a height
 If pAnim(cyc)=151 Or pAnim(cyc)=153 Or pAnim(cyc)=155 Then viable=2 ;rising off ground 
 If pAnim(cyc)=158 Then viable=2 ;crawling
 ;exceptions
 If pAnim(cyc)=>20 And pAnim(cyc)=<24 Then viable=0 ;sitting 
 If pAnim(cyc)=25 Then viable=0 ;manipulating
 If pAnim(cyc)=30 Or pAnim(cyc)=31 Then viable=0 ;hugging
 If pAnim(cyc)=>50 And pAnim(cyc)=<52 Then viable=0 ;picking up
 If pAnim(cyc)=>54 And pAnim(cyc)=<55 Then viable=0 ;handing over
 If pAnim(cyc)=99 Or pAnim(cyc)=109 Then viable=0 ;lying hurt
 If pAnim(cyc)=>110 And pAnim(cyc)=<119 Then viable=0 ;ailments
 If pAnim(cyc)=>120 And pAnim(cyc)=<139 Then viable=0 ;falling 
 If pAnim(cyc)=150 Or pAnim(cyc)=152 Or pAnim(cyc)=154 Or pAnim(cyc)=156 Or pAnim(cyc)=159 Then viable=0 ;lying
 If pAnim(cyc)=>160 And pAnim(cyc)=<167 Then viable=0 ;dying
 If pAnim(cyc)=>180 And pAnim(cyc)=<189 Then viable=0 ;gestures
 If pAnim(cyc)=>190 And pAnim(cyc)=<196 Then viable=0 ;praying
 If UnderArrest(cyc) Then viable=0 ;arrested
 If charCrucified(pChar(cyc))>0 Then viable=0 ;crucified
 Return viable
End Function

;SPLASH VIABLE
Function SplashViable(cyc)
 viable=1
 ;exceptions
 If pAnim(cyc)=0 Then viable=0 ;standing still
 If pAnim(cyc)=21 Or pAnim(cyc)=23 Or pAnim(cyc)=24 Then viable=0 ;sitting still
 If pAnim(cyc)=25 Then viable=0 ;manipulating
 If pAnim(cyc)=30 Or pAnim(cyc)=31 Then viable=0 ;hugging
 If pAnim(cyc)=56 Or pAnim(cyc)=57 Then viable=0 ;eating/drinking
 If pAnim(cyc)=150 Or pAnim(cyc)=152 Or pAnim(cyc)=154 Or pAnim(cyc)=156 Then viable=0 ;lying still
 If pAnim(cyc)=162 Or pAnim(cyc)=163 Then viable=0 ;dead
 If pAnim(cyc)=>180 And pAnim(cyc)=<189 Then viable=0 ;gestures
 If pAnim(cyc)=191 Or pAnim(cyc)=194 Or pAnim(cyc)=195 Then viable=0 ;praying
 If charCrucified(pChar(cyc))>0 Then viable=0 ;crucified
 Return viable
End Function

;ATTACK VIABLE?
Function AttackViable(cyc) ;1=standing, 2=kneeling, 3=crawling, 4=lying
 ;standing by default
 viable=1
 ;kneeling
 If pAnim(cyc)=>20 And pAnim(cyc)=<24 Then viable=2 ;sitting
 If pAnim(cyc)=155 And pAnimTim(cyc)>Int(10/pAnimSpeed#(cyc)) Then viable=2 ;rising onto one knee
 If pAnim(cyc)=156 Then viable=2 ;kneeling
 If pAnim(cyc)=157 And pAnimTim(cyc)<Int(20/pAnimSpeed#(cyc)) Then viable=2 ;rising onto feet
 If pAnim(cyc)=>190 And pAnim(cyc)=<192 Then viable=2 ;praying
 If pAnim(cyc)=193 And pAnimTim(cyc)<Int(30/pAnimSpeed#(cyc)) Then viable=2 ;prostrating
 If pAnim(cyc)=196 And pAnimTim(cyc)>Int(30/pAnimSpeed#(cyc)) Then viable=2 ;prostrating
 ;crawling
 If pAnim(cyc)=137 And pAnimTim(cyc)>Int(30/pAnimSpeed#(cyc)) Then viable=3 ;breaking down to hands & knees
 If pAnim(cyc)=138 And pAnimTim(cyc)=<Int(20/pAnimSpeed#(cyc)) Then viable=3 ;breaking down onto front
 If pAnim(cyc)=139 And pAnimTim(cyc)=<Int(20/pAnimSpeed#(cyc)) Then viable=3 ;breaking down onto back
 If pAnim(cyc)=151 And pAnimTim(cyc)=>Int(40/pAnimSpeed#(cyc)) Then viable=3 ;rising onto hands & knees 
 If pAnim(cyc)=>153 And pAnim(cyc)=<154 Then viable=3 ;hands & knees
 If pAnim(cyc)=158 Then viable=3 ;crawling
 If pAnim(cyc)=194 Or pAnim(cyc)=195 Then viable=3 ;praying
 If pAnim(cyc)=193 And pAnimTim(cyc)>Int(30/pAnimSpeed#(cyc)) Then viable=3 ;prostrating
 If pAnim(cyc)=196 And pAnimTim(cyc)<Int(30/pAnimSpeed#(cyc)) Then viable=3 ;prostrating
 ;lying
 If pAnim(cyc)=99 Or pAnim(cyc)=109 Then viable=4 ;lying hurt
 If pAnim(cyc)=138 And pAnimTim(cyc)>Int(20/pAnimSpeed#(cyc)) Then viable=4 ;breaking down onto front
 If pAnim(cyc)=139 And pAnimTim(cyc)>Int(20/pAnimSpeed#(cyc)) Then viable=4 ;breaking down onto back
 If pAnim(cyc)=150 Or pAnim(cyc)=152 Or pAnim(cyc)=159 Then viable=4 ;lying
 If pAnim(cyc)=151 And pAnimTim(cyc)<Int(40/pAnimSpeed#(cyc)) Then viable=4 ;rising onto hands & knees 
 If pAnim(cyc)=162 Or pAnim(cyc)=163 Then viable=4 ;lying dead
 ;exceptions
 If pAnim(cyc)=>120 And pAnim(cyc)=<129 Then viable=0 ;basic falling
 If pAnim(cyc)=137 And pAnimTim(cyc)=<Int(30/pAnimSpeed#(cyc)) Then viable=0 ;breaking down to hands & knees 
 If pAnim(cyc)=>160 And pAnim(cyc)=<161 Then viable=0 ;dying 
 If pAnim(cyc)=164 Then viable=0 ;breakdown 
 If charCrucified(pChar(cyc))>0 Then viable=0 ;crucified
 If pImmunity(cyc)>0 Then viable=0 ;exempt
 Return viable
End Function

;COLLAPSE VIABLE?
Function CollapseViable(cyc)
 viable=1
 If pAnim(cyc)=99 Or pAnim(cyc)=109 Then viable=0 ;lying hurt
 If pAnim(cyc)=>120 And pAnim(cyc)=<139 Then viable=0 ;falling 
 If pAnim(cyc)=140 Then viable=0 ;falling from a height
 If (pAnim(cyc)=>150 And pAnim(cyc)=<154) Or pAnim(cyc)=158 Or pAnim(cyc)=159 Then viable=0 ;lying 
 If pAnim(cyc)=155 And pAnimTim(cyc)<Int(20/pAnimSpeed#(cyc)) Then viable=0 ;still on hands & knees
 If pAnim(cyc)=>160 And pAnim(cyc)=<164 Then viable=0 ;dying
 If pAnim(cyc)=>193 And pAnim(cyc)=<196 Then viable=0 ;praying 
 If charCrucified(pChar(cyc))>0 Then viable=0 ;crucified 
 If pImmunity(cyc)>0 Then viable=0 ;exempt
 Return viable
End Function

;ABLE TO GET UP?
Function GetUpViable(cyc)
 viable=1
 ;story requirements
 If pChar(cyc)=charJesus
  If gamStory=1
   viable=0
   If gamPromo=1 And promoTim>650 Then viable=1
  EndIf
 EndIf
 If gamStory=13 And gamPromo<>13 And pChar(cyc)=charChild Then viable=0
 If gamStory=14 And promoUsed(101)=0 And gamPromo<>101 And pChar(cyc)=charCriminal Then viable=0
 ;crippled
 If pScar(cyc,40)=>5 And pScar(cyc,43)=>5 Then viable=0
 Return viable
End Function

;UNDER ARREST?
Function UnderArrest(cyc)
 ;trial arrests
 arrested=0 
 If gamTrial>0
  If pChar(cyc)=charStar Or pChar(cyc)=charBarrabas Then arrested=1
  If promoTim>2500 And cyc=promoInnocent Then arrested=0
  If promoTim>2800 And cyc=promoGuilty
   If (gamSentence=>1 And gamSentence=<2) Or gamSentence=4 Then arrested=0 
  EndIf
 EndIf
 ;story arrests
 If pChar(cyc)=charStar And gamPromo=110 Then arrested=1
 If pChar(cyc)=charSlave And gamStory=<11 And gamPromo<>11 Then arrested=1
 If pChar(cyc)=charPilate And gamStory=35 And gamLocation=10 Then arrested=1 
 Return arrested
End Function

;TRIGGER FALL
Function TriggerFall(cyc)
 ;find suitable fall
 Repeat
  satisfied=1
  If SatisfiedAngle(pA#(cyc),pHurtA#(cyc),90) 
   anim=Rnd(125,130)
   If anim<126 Then anim=123
   If anim>129 Then anim=129
  Else
   anim=Rnd(119,128)
   If anim<120 Then anim=120
  EndIf
  randy=Rnd(0,1)
  If randy=0 And (anim=127 Or anim=128) Then satisfied=0
  randy=Rnd(0,1)
  If randy=0
   If anim=120 Or anim=121 Or anim=124 Or anim=129 Then satisfied=0
  EndIf
 Until satisfied=1
 ;execute animation
 ChangeAnim(cyc,anim)
 ;status effects
 pHP(cyc)=charHealth(pChar(cyc))/2
 If pHP(cyc)<100 Then pHP(cyc)=100
 If pDT(cyc)=0 Then pDT(cyc)=GetDT(cyc)
 If pDizzyTim(cyc)=0 Then pDizzyTim(cyc)=Rnd(-pDT(cyc),pDT(cyc))
 If pBlindTim(cyc)=0 Then pBlindTim(cyc)=Rnd(-pDT(cyc),pDT(cyc))
End Function

;GET RANDOM FALL ANGLE
Function RandomFall#(favour#)
 randy=Rnd(0,1)
 If randy=0 Then angle#=Rnd(0,360) Else angle#=CleanAngle#(favour#+Rnd(-90,90))
 Return angle#
End Function

;GENERIC FALL EFFECTS
Function FallEffects(cyc)
 ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.5)
 ProduceSound(p(cyc),sFall,22050,0)
 ProduceSound(p(cyc),sThud,22050,0.5)
 ScarArea(cyc,0,0,0,10)
 RiskInjury(cyc,Rnd(0,5),10)
 charHealth(pChar(cyc))=charHealth(pChar(cyc))-10
End Function