;//////////////////////////////////////////////////////////////////////////////
;------------------------------ REACH: ANIMATIONS -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;-----------------------------------------------------------------
;//////////////// LOAD ANIMATION SEQUENCES ///////////////////////
;-----------------------------------------------------------------
Function LoadSequences(cyc)
 ;source files
 For count=1 To 8
  pSeq(cyc,600+count)=LoadAnimSeq(p(cyc),"Characters/Sequences/Standard0"+count+".3ds")
 Next
 ;0-10: stances
 pSeq(cyc,0)=ExtractAnimSeq(p(cyc),1730,1760,pSeq(cyc,601)) ;normalizer
 If charStance(pChar(cyc))=0 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1225,1285,pSeq(cyc,607)) ;power stance
 If charStance(pChar(cyc))=1 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),10,40,pSeq(cyc,601)) ;normal stance
 If charStance(pChar(cyc))=2 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),20,60,pSeq(cyc,605)) ;lowered stance
 If charStance(pChar(cyc))=3 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),845,885,pSeq(cyc,605)) ;raised stance
 pSeq(cyc,2)=ExtractAnimSeq(p(cyc),1730,1760,pSeq(cyc,601)) ;distant stance
 pSeq(cyc,3)=ExtractAnimSeq(p(cyc),1655,1695,pSeq(cyc,603)) ;dazed stance
 pSeq(cyc,4)=ExtractAnimSeq(p(cyc),70,110,pSeq(cyc,604)) ;injured stance
 ;10-20: movement
 If charStance(pChar(cyc))=<1 ;normal stance
  pSeq(cyc,10)=ExtractAnimSeq(p(cyc),540,616,pSeq(cyc,601)) ;move forwards
  pSeq(cyc,11)=ExtractAnimSeq(p(cyc),315,375,pSeq(cyc,601)) ;move backwards
  pSeq(cyc,12)=ExtractAnimSeq(p(cyc),145,205,pSeq(cyc,601)) ;move left
  pSeq(cyc,13)=ExtractAnimSeq(p(cyc),230,290,pSeq(cyc,601)) ;move right
 EndIf
 If charStance(pChar(cyc))=2 ;lowered stance
  pSeq(cyc,10)=ExtractAnimSeq(p(cyc),280,340,pSeq(cyc,605)) ;move forwards
  pSeq(cyc,11)=ExtractAnimSeq(p(cyc),210,270,pSeq(cyc,605)) ;move backwards
  pSeq(cyc,12)=ExtractAnimSeq(p(cyc),70,130,pSeq(cyc,605)) ;move left
  pSeq(cyc,13)=ExtractAnimSeq(p(cyc),140,200,pSeq(cyc,605)) ;move right
 EndIf
 If charStance(pChar(cyc))=3 ;raised stance
  pSeq(cyc,10)=ExtractAnimSeq(p(cyc),1105,1165,pSeq(cyc,605)) ;move forwards
  pSeq(cyc,11)=ExtractAnimSeq(p(cyc),1035,1095,pSeq(cyc,605)) ;move backwards
  pSeq(cyc,12)=ExtractAnimSeq(p(cyc),895,955,pSeq(cyc,605)) ;move left
  pSeq(cyc,13)=ExtractAnimSeq(p(cyc),965,1025,pSeq(cyc,605)) ;move right
 EndIf
 pSeq(cyc,14)=ExtractAnimSeq(p(cyc),270,330,pSeq(cyc,603)) ;walk forwards
 pSeq(cyc,15)=ExtractAnimSeq(p(cyc),480,540,pSeq(cyc,603)) ;walk backwards
 pSeq(cyc,16)=ExtractAnimSeq(p(cyc),340,400,pSeq(cyc,603)) ;walk left
 pSeq(cyc,17)=ExtractAnimSeq(p(cyc),410,470,pSeq(cyc,603)) ;walk right
 pSeq(cyc,18)=ExtractAnimSeq(p(cyc),1585,1645,pSeq(cyc,603)) ;dazed stagger
 pSeq(cyc,19)=ExtractAnimSeq(p(cyc),120,180,pSeq(cyc,604)) ;injured stagger
 ;20-30: dashes
 pSeq(cyc,20)=ExtractAnimSeq(p(cyc),60,120,pSeq(cyc,601)) ;dart forwards
 pSeq(cyc,21)=ExtractAnimSeq(p(cyc),2055,2100,pSeq(cyc,601)) ;dart backwards
 pSeq(cyc,22)=ExtractAnimSeq(p(cyc),455,515,pSeq(cyc,601)) ;dart left
 pSeq(cyc,23)=ExtractAnimSeq(p(cyc),400,445,pSeq(cyc,601)) ;dart right
 pSeq(cyc,24)=ExtractAnimSeq(p(cyc),725,785,pSeq(cyc,605)) ;run
 ;30-40: scenery interaction
 pSeq(cyc,30)=ExtractAnimSeq(p(cyc),250,350,pSeq(cyc,602)) ;climb up to apron
 pSeq(cyc,31)=ExtractAnimSeq(p(cyc),60,150,pSeq(cyc,602)) ;climb between ropes
 pSeq(cyc,32)=ExtractAnimSeq(p(cyc),160,240,pSeq(cyc,602)) ;climb down from apron
 pSeq(cyc,33)=ExtractAnimSeq(p(cyc),600,655,pSeq(cyc,603)) ;sit down
 pSeq(cyc,34)=ExtractAnimSeq(p(cyc),550,590,pSeq(cyc,603)) ;sitting
 ;40-50: blocking
 pSeq(cyc,40)=ExtractAnimSeq(p(cyc),1770,1810,pSeq(cyc,601)) ;upper block
 pSeq(cyc,41)=ExtractAnimSeq(p(cyc),1870,1946,pSeq(cyc,601)) ;upper movement
 pSeq(cyc,42)=ExtractAnimSeq(p(cyc),1820,1860,pSeq(cyc,601)) ;lower block
 pSeq(cyc,43)=ExtractAnimSeq(p(cyc),1955,2031,pSeq(cyc,601)) ;lower movement
 ;50-60: upper pain
 pSeq(cyc,50)=ExtractAnimSeq(p(cyc),1715,1820,pSeq(cyc,603)) ;major stumble
 pSeq(cyc,51)=ExtractAnimSeq(p(cyc),1945,2005,pSeq(cyc,603)) ;dazed reaction
 pSeq(cyc,52)=ExtractAnimSeq(p(cyc),730,790,pSeq(cyc,601)) ;grab face (veer left)
 pSeq(cyc,53)=ExtractAnimSeq(p(cyc),2105,2165,pSeq(cyc,603)) ;grab face (veer right)
 pSeq(cyc,54)=ExtractAnimSeq(p(cyc),1545,1605,pSeq(cyc,607)) ;snap back
 pSeq(cyc,55)=ExtractAnimSeq(p(cyc),1625,1685,pSeq(cyc,607)) ;lifted
 ;60-70: lower pain
 pSeq(cyc,60)=ExtractAnimSeq(p(cyc),1840,1925,pSeq(cyc,603)) ;major stumble
 pSeq(cyc,61)=ExtractAnimSeq(p(cyc),2025,2085,pSeq(cyc,603)) ;dazed reaction
 pSeq(cyc,62)=ExtractAnimSeq(p(cyc),1170,1230,pSeq(cyc,601)) ;grab stomach (veer left)
 pSeq(cyc,63)=ExtractAnimSeq(p(cyc),2185,2245,pSeq(cyc,603)) ;grab stomach (veer right)
 pSeq(cyc,64)=ExtractAnimSeq(p(cyc),80,140,pSeq(cyc,608)) ;lifted
 pSeq(cyc,65)=ExtractAnimSeq(p(cyc),160,220,pSeq(cyc,608)) ;bend sideways
 ;70-90: falls
 pSeq(cyc,70)=ExtractAnimSeq(p(cyc),1395,1490,pSeq(cyc,602)) ;fall backwards onto back
 pSeq(cyc,71)=ExtractAnimSeq(p(cyc),375,455,pSeq(cyc,602)) ;fall right onto front
 pSeq(cyc,72)=ExtractAnimSeq(p(cyc),530,605,pSeq(cyc,602)) ;fall right onto hands & knees
 pSeq(cyc,73)=ExtractAnimSeq(p(cyc),680,740,pSeq(cyc,602)) ;fall right onto one knee
 pSeq(cyc,74)=ExtractAnimSeq(p(cyc),1105,1185,pSeq(cyc,602)) ;fall left onto front
 pSeq(cyc,75)=ExtractAnimSeq(p(cyc),1210,1285,pSeq(cyc,602)) ;fall left onto hands & knees
 pSeq(cyc,76)=ExtractAnimSeq(p(cyc),1310,1370,pSeq(cyc,602)) ;fall left onto one knee
 pSeq(cyc,77)=ExtractAnimSeq(p(cyc),1755,1880,pSeq(cyc,602)) ;crumple onto front
 pSeq(cyc,78)=ExtractAnimSeq(p(cyc),1905,2000,pSeq(cyc,602)) ;crumple onto hands & knees
 
 pSeq(cyc,80)=ExtractAnimSeq(p(cyc),2120,2250,pSeq(cyc,602)) ;fall out to apron
 pSeq(cyc,81)=ExtractAnimSeq(p(cyc),2270,2450,pSeq(cyc,602)) ;fall all the way to the floor
 pSeq(cyc,82)=ExtractAnimSeq(p(cyc),1355,1505,pSeq(cyc,603)) ;fall off apron
 pSeq(cyc,83)=ExtractAnimSeq(p(cyc),1515,1520,pSeq(cyc,603)) ;fall out normalizer
 
 pSeq(cyc,87)=ExtractAnimSeq(p(cyc),950,1010,pSeq(cyc,602)) ;downgrade to hands & knees
 pSeq(cyc,88)=ExtractAnimSeq(p(cyc),1020,1080,pSeq(cyc,602)) ;downgrade to flat on front
 pSeq(cyc,89)=ExtractAnimSeq(p(cyc),1630,1730,pSeq(cyc,602)) ;downgrade to flat on back
 ;90=100: grounded states
 pSeq(cyc,90)=ExtractAnimSeq(p(cyc),1500,1540,pSeq(cyc,602)) ;lie on back
 pSeq(cyc,91)=ExtractAnimSeq(p(cyc),1550,1620,pSeq(cyc,602)) ;rise up off back onto hands & knees
 pSeq(cyc,92)=ExtractAnimSeq(p(cyc),2460,2500,pSeq(cyc,602)) ;lie on front
 pSeq(cyc,93)=ExtractAnimSeq(p(cyc),800,840,pSeq(cyc,602)) ;rise up off front onto hands & knees
 pSeq(cyc,94)=ExtractAnimSeq(p(cyc),615,655,pSeq(cyc,602)) ;rest on hands & knees
 pSeq(cyc,95)=ExtractAnimSeq(p(cyc),850,890,pSeq(cyc,602)) ;rise up onto one knee
 pSeq(cyc,96)=ExtractAnimSeq(p(cyc),750,790,pSeq(cyc,602)) ;rest on one knee
 pSeq(cyc,97)=ExtractAnimSeq(p(cyc),900,940,pSeq(cyc,602)) ;rise up onto feet
 pSeq(cyc,98)=ExtractAnimSeq(p(cyc),2020,2100,pSeq(cyc,602)) ;crawl
 ;100-120: refereeing
 pSeq(cyc,100)=ExtractAnimSeq(p(cyc),850,935,pSeq(cyc,603)) ;single count
 pSeq(cyc,101)=ExtractAnimSeq(p(cyc),1045,1130,pSeq(cyc,603)) ;double count
 pSeq(cyc,102)=ExtractAnimSeq(p(cyc),945,1035,pSeq(cyc,603)) ;end match
 pSeq(cyc,103)=ExtractAnimSeq(p(cyc),1140,1230,pSeq(cyc,603)) ;end round
 pSeq(cyc,104)=ExtractAnimSeq(p(cyc),1240,1330,pSeq(cyc,603)) ;start round
 pSeq(cyc,105)=ExtractAnimSeq(p(cyc),985,1065,pSeq(cyc,604)) ;weigh up scores
 pSeq(cyc,106)=ExtractAnimSeq(p(cyc),1090,1180,pSeq(cyc,604)) ;reveal winner
 pSeq(cyc,107)=ExtractAnimSeq(p(cyc),1920,2010,pSeq(cyc,604)) ;go away
 ;120-130: universal gestures
 pSeq(cyc,120)=ExtractAnimSeq(p(cyc),665,745,pSeq(cyc,603)) ;round claim (punch the air)
 pSeq(cyc,121)=ExtractAnimSeq(p(cyc),1275,1380,pSeq(cyc,604)) ;round claim (pat chest)
 pSeq(cyc,122)=ExtractAnimSeq(p(cyc),1730,1820,pSeq(cyc,606)) ;round claim (shake fist)
 pSeq(cyc,123)=ExtractAnimSeq(p(cyc),755,840,pSeq(cyc,603)) ;disappointment (get outta here)
 pSeq(cyc,124)=ExtractAnimSeq(p(cyc),1390,1470,pSeq(cyc,604)) ;disappointment (shrug shoulders)
 pSeq(cyc,125)=ExtractAnimSeq(p(cyc),1520,1620,pSeq(cyc,606)) ;disappointment (hands on hips)
 ;130-140: unique gestures
 If pRole(cyc)=1
  pRefTaunt(cyc,1)=GetRefGesture()
  Repeat
   pRefTaunt(cyc,2)=GetRefGesture()
  Until pRefTaunt(cyc,2)<>pRefTaunt(cyc,1)
  Repeat
   pRefTaunt(cyc,3)=GetRefGesture()
  Until pRefTaunt(cyc,3)<>pRefTaunt(cyc,1) And pRefTaunt(cyc,3)<>pRefTaunt(cyc,2)
 EndIf
 For count=1 To 3
  move=charTaunt(pChar(cyc),count)
  If pRole(cyc)=1 Then move=pRefTaunt(cyc,count)
  pSeq(cyc,129+count)=ExtractAnimSeq(p(cyc),tauntAnimStart(move),tauntAnimEnd(move),pSeq(cyc,tauntAnimSource(move))) 
 Next
 pSeq(cyc,133)=ExtractAnimSeq(p(cyc),1750,1910,pSeq(cyc,604)) ;fondle belt on shoulder
 pSeq(cyc,134)=ExtractAnimSeq(p(cyc),1580,1740,pSeq(cyc,604)) ;fondle belt around waist
 pSeq(cyc,135)=ExtractAnimSeq(p(cyc),1370,1490,pSeq(cyc,606)) ;cup celebration
 ;140-150: injuries
 pSeq(cyc,140)=ExtractAnimSeq(p(cyc),2255,2295,pSeq(cyc,603)) ;wake up
 pSeq(cyc,141)=ExtractAnimSeq(p(cyc),370,510,pSeq(cyc,604)) ;nurse left hand
 pSeq(cyc,142)=ExtractAnimSeq(p(cyc),430,510,pSeq(cyc,604)) ;nurse left arm
 pSeq(cyc,143)=ExtractAnimSeq(p(cyc),210,350,pSeq(cyc,604)) ;nurse right hand
 pSeq(cyc,144)=ExtractAnimSeq(p(cyc),270,350,pSeq(cyc,604)) ;nurse right arm
 pSeq(cyc,145)=ExtractAnimSeq(p(cyc),535,670,pSeq(cyc,604)) ;nurse face
 pSeq(cyc,146)=ExtractAnimSeq(p(cyc),695,830,pSeq(cyc,604)) ;nurse ribs
 pSeq(cyc,147)=ExtractAnimSeq(p(cyc),860,975,pSeq(cyc,604)) ;nurse leg
 ;150-160: misc interaction
 pSeq(cyc,150)=ExtractAnimSeq(p(cyc),400,440,pSeq(cyc,605)) ;hugging embrace
 pSeq(cyc,151)=ExtractAnimSeq(p(cyc),350,390,pSeq(cyc,605)) ;hugging loop
 pSeq(cyc,152)=ExtractAnimSeq(p(cyc),795,835,pSeq(cyc,605)) ;unwanted hug
 ;201-210: punches
 For count=1 To 10
  move=charPunch(pChar(cyc),count)
  pSeq(cyc,200+count)=ExtractAnimSeq(p(cyc),punchAnimStart(move),punchAnimEnd(move),pSeq(cyc,punchAnimSource(move))) 
 Next
End Function

;GET REF GESTURE
Function GetRefGesture()
 randy=Rnd(1,12)
 If randy=1 Then anim=2
 If randy=2 Then anim=3
 If randy=2 Then anim=8
 If randy=3 Then anim=16
 If randy=4 Then anim=17
 If randy=5 Then anim=21
 If randy=6 Then anim=25
 If randy=7 Then anim=27
 If randy=8 Then anim=28
 If randy=9 Then anim=29
 If randy=10 Then anim=35
 If randy=11 Then anim=41
 If randy=12 Then anim=44
 Return anim
End Function

;----------------------------------------------------------------
;////////////////// MANAGE ANIMATIONS ///////////////////////////
;----------------------------------------------------------------
Function Animations(cyc)
 ;----------- 0-10: STANCES ----------
 ;standing
 If pAnim(cyc)=0
  anim=1 : pAnimSpeed#(cyc)=Rnd#(0.05,0.25) : transition=20
  If FightViable(cyc,pFoc(cyc))=0 Then anim=2
  If FindInjury(cyc)>0 Then anim=4
  If pDizzyTim(cyc)>0 Then anim=3
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,anim),transition
   pState(cyc)=anim
  EndIf
 EndIf
 ;----------- 10-20: MOVEMENT ----------
 ;turn
 If pAnim(cyc)=10
  anim=Rnd(10,13) : pAnimSpeed#(cyc)=pSpeed#(cyc)*3
  If FightViable(cyc,pFoc(cyc))=0 Then anim=Rnd(14,17) : pAnimSpeed#(cyc)=pSpeed#(cyc)*2
  If FindInjury(cyc)>0 Then anim=19 : pAnimSpeed#(cyc)=pSpeed#(cyc)*6
  If pDizzyTim(cyc)>0 Then anim=18 : pAnimSpeed#(cyc)=pSpeed#(cyc)*6
  If pAnimTim(cyc)=0 Or anim<>pState(cyc)
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,anim),10
   pState(cyc)=anim : pStepTim#(cyc)=-15
  EndIf
  If pAnimTim(cyc)>10 And (pA#(cyc)=pTA#(cyc) Or DirPressed(cyc)) Then ChangeAnim(cyc,0)
  pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc) 
 EndIf
 ;movement
 If pAnim(cyc)=11
  moveAngle#=RequestAngle#(cyc)
  If pControl(cyc)=0 And cUpTim(cyc)<5 And cDownTim(cyc)<5 And cLeftTim(cyc)<5 And cRightTim(cyc)<5
   PositionEntity dummy,pActX#(cyc),pY#(cyc),pActZ#(cyc)
   PointEntity p(cyc),dummy
   moveAngle#=CleanAngle#(EntityYaw(p(cyc)))
   RotateEntity p(cyc),0,pA#(cyc),0
  EndIf
  If matchState=1 And matchEnter=cyc And pOutTim(cyc)=<1
   PositionEntity dummy,pX#(cyc),pY#(cyc),0
   PointEntity p(cyc),dummy
   moveAngle#=CleanAngle#(EntityYaw(p(cyc)))
   RotateEntity p(cyc),0,pA#(cyc),0
  EndIf
  anim=9+GetMovementAnim(cyc,moveAngle#) : pAnimSpeed#(cyc)=pSpeed#(cyc)*4
  If pAnimSpeed#(cyc)<1.1 Then pAnimSpeed#(cyc)=1.1
  If pAnimSpeed#(cyc)>1.45 Then pAnimSpeed#(cyc)=1.45
  If FightViable(cyc,pFoc(cyc))=0 Or charStance(pChar(cyc))=0
   anim=13+GetMovementAnim(cyc,moveAngle#) : pAnimSpeed#(cyc)=pSpeed#(cyc)*3
   If pAnimSpeed#(cyc)<0.72 Then pAnimSpeed#(cyc)=0.72
   If pAnimSpeed#(cyc)>1.1 Then pAnimSpeed#(cyc)=1.1
  EndIf
  If FindInjury(cyc)>0
   anim=19 : pAnimSpeed#(cyc)=pSpeed#(cyc)*6
   If pAnimSpeed#(cyc)<0.72 Then pAnimSpeed#(cyc)=0.72
   If pAnimSpeed#(cyc)>1.1 Then pAnimSpeed#(cyc)=1.1
  EndIf
  If pDizzyTim(cyc)>0
   anim=18 : pAnimSpeed#(cyc)=pSpeed#(cyc)*6
   If pAnimSpeed#(cyc)<0.5 Then pAnimSpeed#(cyc)=0.5
   If pAnimSpeed#(cyc)>0.7 Then pAnimSpeed#(cyc)=0.7
   moveAngle#=CleanAngle#(moveAngle#+180)
  EndIf 
  If pAnimTim(cyc)=0 Or (pAnimTim(cyc)>Int(30/pAnimSpeed#(cyc)) And anim<>pState(cyc))
   If pAnimTim(cyc)<20 Then transition=10 Else transition=15
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,anim),transition
   pState(cyc)=anim : pStepTim#(cyc)=-15
   If pAnimTim(cyc)>0 Then pAnimTim(cyc)=10
  EndIf
  If DirPressed(cyc) Then Advance(cyc,moveAngle#,pSpeed#(cyc))
  If pAnimTim(cyc)>10 And DirPressed(cyc)=0 Then ChangeAnim(cyc,0)
  If pControl(cyc)=0 And pRunTim(cyc)>0 And FightViable(cyc,pFoc(cyc))=0 And FindInjury(cyc)=0 And pDizzyTim(cyc)=0
   ChangeAnim(cyc,12)
  EndIf
  pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc)
 EndIf
 ;running
 If pAnim(cyc)=12
  moveAngle#=RequestAngle#(cyc)
  If pControl(cyc)=0 And cUpTim(cyc)<5 And cDownTim(cyc)<5 And cLeftTim(cyc)<5 And cRightTim(cyc)<5
   PositionEntity dummy,pActX#(cyc),pY#(cyc),pActZ#(cyc)
   PointEntity p(cyc),dummy
   moveAngle#=CleanAngle#(EntityYaw(p(cyc)))
   RotateEntity p(cyc),0,pA#(cyc),0
  EndIf
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=pSpeed#(cyc)*4
   If pAnimSpeed#(cyc)<1.1 Then pAnimSpeed#(cyc)=1.1
   If pAnimSpeed#(cyc)>1.45 Then pAnimSpeed#(cyc)=1.45 
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,24),15 : pStepTim#(cyc)=-15
  EndIf
  Advance(cyc,moveAngle#,pSpeed#(cyc)*1.9)
  If SatisfiedAngle(moveAngle#,CleanAngle#(pA#(cyc)+110),70) Then pBlockTZA#(cyc)=20
  If SatisfiedAngle(moveAngle#,CleanAngle#(pA#(cyc)+250),70) Then pBlockTZA#(cyc)=-20 
  If pAnimTim(cyc)>20 
   If DirPressed(cyc)=0 Then ChangeAnim(cyc,0)
   If pControl(cyc)=0 And (pRunTim(cyc)=0 Or FightViable(cyc,pFoc(cyc))>0) Then ChangeAnim(cyc,0)
  EndIf
  pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc)
 EndIf
 ;----------- 20-30: DASHES (SPECIAL MOVEMENT) ----------
 ;dodge
 If pAnim(cyc)=20
  If pAnimTim(cyc)=0
   anim=19+GetMovementAnim(cyc,pDashA#(cyc))
   pAnimSpeed#(cyc)=pSpeed#(cyc)*4
   If pAnimSpeed#(cyc)<1.15 Then pAnimSpeed#(cyc)=1.15
   If pAnimSpeed#(cyc)>1.5 Then pAnimSpeed#(cyc)=1.5
   If anim=21 Or anim=23 Then transition=8 Else transition=5
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,anim),transition
   pStagger#(cyc)=pSpeed#(cyc)*2.5
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/60)
  Advance(cyc,pDashA#(cyc),pStagger#(cyc))
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=>Int(45/pAnimSpeed#(cyc))
   pHealth(cyc)=pHealth(cyc)-10 : pHP(cyc)=pHP(cyc)-1
   ChangeAnim(cyc,0) 
  EndIf
  If pAnimTim(cyc)>Int(20/pAnimSpeed#(cyc))
   RiskInjury(cyc,4,500)
   If (pInjured(cyc,0)>0 Or pInjured(cyc,4)>0) And pSpecial(cyc)=0 Then ChangeAnim(cyc,147)
  EndIf
 EndIf
 ;----------- 30: SCENERY INTERACTION ----------
 ;climb up to apron
 If pAnim(cyc)=30
  pExcusedPlays(cyc)=1 : pExcusedWorld(cyc)=1
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=0.5+PercentOf#(1.0,pAgility(cyc))
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,30),10
  EndIf
  If pAnimTim(cyc)=Int(20/pAnimSpeed#(cyc))
   If pRole(cyc)=0 And matchState=2 And pCount(cyc)>0 Then Pop(cyc,Rnd(2,9),0.5+PercentOf#(0.5,pCount(cyc)*10))
  EndIf 
  If pAnimTim(cyc)=Int(20/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(60/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,Rnd(0.3,0.6))
  If pAnimTim(cyc)=Int(40/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(80/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=Int(80/pAnimSpeed#(cyc)) And ropeAnim(pPlatform(cyc))=0
   ropeAnim(pPlatform(cyc))=RopeSegment(pPlatform(cyc),pX#(cyc),pZ#(cyc))
   ropeAnimTim(pPlatform(cyc))=0
  EndIf
  If pAnimTim(cyc)=>Int(110/pAnimSpeed#(cyc))
   ChangeAnim(cyc,0) : SharpTransition(cyc,0,1,-1)
   pExcusedPlays(cyc)=0 : pExcusedWorld(cyc)=0
   pY#(cyc)=wStage#
  Else
   factor#=GetPercent#(pAnimSpeed#(cyc),1.5)
   vertOffset#=(Float(charHeight(pChar(cyc)))/375)-0.032
   pY#(cyc)=pY#(cyc)-PercentOf#(vertOffset#,factor#)
   horizOffset#=Float(12-charHeight(pChar(cyc)))/1000
   If horizOffset#>0 Then Advance(cyc,pA#(cyc),PercentOf#(horizOffset#,factor#))
  EndIf
 EndIf
 ;climb in from apron
 If pAnim(cyc)=31
  pExcusedPlays(cyc)=1 : pExcusedWorld(cyc)=1
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=0.4+PercentOf#(0.85,pAgility(cyc))
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,31),10
  EndIf
  If pAnimTim(cyc)=Int(10/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sRope,44100,Rnd(0.3,0.6))
   If pRole(cyc)=0 And matchState=2 And pCount(cyc)>0 Then Pop(cyc,Rnd(2,9),0.5+PercentOf#(0.5,pCount(cyc)*10))
  EndIf
  If pAnimTim(cyc)=Int(20/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(55/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,Rnd(0.3,0.6))
  If pAnimTim(cyc)=Int(35/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(75/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=>Int(95/pAnimSpeed#(cyc))
   ChangeAnim(cyc,0) : SharpTransition(cyc,0,1,-1)
   pExcusedPlays(cyc)=0 : pExcusedWorld(cyc)=0
   pPlatform(cyc)=0
   If pX#(cyc)<blockX2#(4)+1 Then pX#(cyc)=blockX2#(4)+2
   If pX#(cyc)>blockX1#(2)-1 Then pX#(cyc)=blockX1#(2)-2
   If pZ#(cyc)<blockZ2#(3)+1 Then pZ#(cyc)=blockZ2#(3)+2
   If pZ#(cyc)>blockZ1#(1)-1 Then pZ#(cyc)=blockZ1#(1)-2
  Else
   factor#=GetPercent#(pAnimSpeed#(cyc),1.25)
   horizOffset#=Float(24-charHeight(pChar(cyc)))/1200
   If horizOffset#>0 Then Advance(cyc,pA#(cyc),PercentOf#(horizOffset#,factor#))
  EndIf 
  If pAnimTim(cyc)<Int(55/pAnimSpeed#(cyc))
   If pA#(cyc)=180 And pX#(cyc)>50 Then pX#(cyc)=pX#(cyc)-0.2
   If pA#(cyc)=90 And pZ#(cyc)<-50 Then pZ#(cyc)=pZ#(cyc)+0.2
   If pA#(cyc)=0 And pX#(cyc)<-50 Then pX#(cyc)=pX#(cyc)+0.2
   If pA#(cyc)=270 And pZ#(cyc)>50 Then pZ#(cyc)=pZ#(cyc)-0.2
  EndIf
 EndIf
 ;climb out to apron
 If pAnim(cyc)=32
  pExcusedPlays(cyc)=1 : pExcusedWorld(cyc)=1
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=0.4+PercentOf#(0.85,pAgility(cyc)) 
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,31),10
  EndIf
  If pAnimTim(cyc)=Int(10/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sRope,44100,Rnd(0.3,0.6))
   If pRole(cyc)=0 And matchState=2 Then Pop(cyc,Rnd(2,9),0.5) : Pop(cyc,7,0.5)
  EndIf
  If pAnimTim(cyc)=Int(20/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(55/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,Rnd(0.3,0.6))
  If pAnimTim(cyc)=Int(35/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(75/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=>Int(100/pAnimSpeed#(cyc))
   ChangeAnim(cyc,0) : SharpTransition(cyc,0,1,-1)
   pExcusedPlays(cyc)=0 : pExcusedWorld(cyc)=0 
   If matchCountOuts>0 Then pFellOutside(cyc)=1
  Else
   factor#=GetPercent#(pAnimSpeed#(cyc),1.25)
   horizOffset#=Float(24-charHeight(pChar(cyc)))/2400
   If horizOffset#>0 Then Advance(cyc,pA#(cyc),PercentOf#(horizOffset#,factor#))
  EndIf
  If RealX#(cyc)<-81 Or RealX#(cyc)>81 Or RealZ#(cyc)<-81 Or RealZ#(cyc)>81 Then Advance(cyc,pA#(cyc),-0.1)
  If pAnimTim(cyc)<Int(55/pAnimSpeed#(cyc)) 
   If pA#(cyc)=0 And pX#(cyc)<-50 Then pX#(cyc)=pX#(cyc)+0.2
   If pA#(cyc)=270 And pZ#(cyc)>50 Then pZ#(cyc)=pZ#(cyc)-0.2
   If pA#(cyc)=180 And pX#(cyc)>50 Then pX#(cyc)=pX#(cyc)-0.2 
   If pA#(cyc)=90 And pZ#(cyc)<-50 Then pZ#(cyc)=pZ#(cyc)+0.2
  EndIf
 EndIf
 ;climb down from apron
 If pAnim(cyc)=33
  pExcusedPlays(cyc)=1 : pExcusedWorld(cyc)=1
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=0.5+PercentOf#(1.0,pAgility(cyc))
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,32),0
   If ropeAnim(pPlatform(cyc))=0 Then ropeAnim(pPlatform(cyc))=RopeSegment(pPlatform(cyc),pX#(cyc),pZ#(cyc)) : ropeAnimTim(pPlatform(cyc))=0
  EndIf
  If pAnimTim(cyc)=Int(40/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,Rnd(0.3,0.6))
   If pRole(cyc)=0 And matchState=2 Then Pop(cyc,Rnd(2,9),0) : Pop(cyc,7,0)
  EndIf
  If pAnimTim(cyc)=Int(20/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(60/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=Int(60/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sThud,22050,0.5)
  If pAnimTim(cyc)=>Int(80/pAnimSpeed#(cyc))
   ChangeAnim(cyc,0) : SharpTransition(cyc,0,1,-1)
   pExcusedPlays(cyc)=0 : pExcusedWorld(cyc)=0
   pPlatform(cyc)=0 : pY#(cyc)=wGround#
   If SatisfiedAngle(pA#(cyc),180,45) And pZ#(cyc)<blockZ2#(0)+1 Then pZ#(cyc)=blockZ2#(0)+2
   If SatisfiedAngle(pA#(cyc),0,45) And pZ#(cyc)>blockZ1#(0)-1 Then pZ#(cyc)=blockZ1#(0)-2
   If SatisfiedAngle(pA#(cyc),90,45) And pZ#(cyc)<blockX2#(0)+1 Then pX#(cyc)=blockX2#(0)+2
   If SatisfiedAngle(pA#(cyc),270,45) And pX#(cyc)>blockX1#(0)-1 Then pX#(cyc)=blockX1#(0)-2
  Else
   factor#=GetPercent#(pAnimSpeed#(cyc),1.5)
   vertOffset#=(Float(charHeight(pChar(cyc)))/275)-0.043
   pY#(cyc)=pY#(cyc)+PercentOf#(vertOffset#,factor#)
   horizOffset#=Float(12-charHeight(pChar(cyc)))/750
   If horizOffset#>0 Then Advance(cyc,pA#(cyc),PercentOf#(horizOffset#,factor#))
  EndIf
 EndIf
 ;prepare to sit
 If pAnim(cyc)=34
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,pSpeed#(cyc)*2,pSeq(cyc,Rnd(14,17)),10
  If cyc=1 And SatisfiedAngle(pA#(cyc),225,5) Then ChangeAnim(cyc,35)
  If cyc=2 And SatisfiedAngle(pA#(cyc),45,5) Then ChangeAnim(cyc,35) 
  pStepTim#(cyc)=pStepTim#(cyc)+1 
 EndIf
 ;sit down
 If pAnim(cyc)=35
  pExcusedPlays(cyc)=1 : pExcusedWorld(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.0,pSeq(cyc,33),10
  If cyc=1 Then seatX#=-64 : seatZ#=64
  If cyc=2 Then seatX#=64 : seatZ#=-64 
  GetSmoothSpeeds(pX#(cyc),seatX#,pY#(cyc),pY#(cyc),pZ#(cyc),seatZ#,30)
  If speedX#<0.1 Then speedX#=0.1
  If speedZ#<0.1 Then speedZ#=0.1
  If pX#(cyc)<seatX# Then pX#(cyc)=pX#(cyc)+speedX#
  If pX#(cyc)>seatX# Then pX#(cyc)=pX#(cyc)-speedX#
  If pZ#(cyc)<seatZ# Then pZ#(cyc)=pZ#(cyc)+speedZ#
  If pZ#(cyc)>seatZ# Then pZ#(cyc)=pZ#(cyc)-speedZ#
  If pAnimTim(cyc)=>60 Then ChangeAnim(cyc,36)
 EndIf
 ;seated
 If pAnim(cyc)=36
  pExcusedPlays(cyc)=1 : pExcusedWorld(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd#(0.05,0.25),pSeq(cyc,34),5
  If pAnimTim(cyc)>20
   abort=0
   If matchState=2 Then abort=1
   If pControl(cyc)>0 And (DirPressed(cyc) Or ActionPressed(cyc)) Then abort=1
   randy=Rnd(0,1000)
   If randy=<1 And pControl(cyc)=0 And pAgenda(cyc)<>2 Then abort=1
   If abort=1 Then ChangeAnim(cyc,37)
  EndIf
  If pFoc(cyc)>0 And pFoc(cyc)=pManager(cyc) Then pSpeaking(cyc)=1 : pEyes(cyc)=3
 EndIf
 ;stand up
 If pAnim(cyc)=37
  pExcusedPlays(cyc)=1 : pExcusedWorld(cyc)=1
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,-1.0,pSeq(cyc,33),5
  If cyc=1 Then seatX#=-49 : seatZ#=49
  If cyc=2 Then seatX#=49 : seatZ#=-49 
  If pAnimTim(cyc)>10
   GetSmoothSpeeds(pX#(cyc),seatX#,pY#(cyc),pY#(cyc),pZ#(cyc),seatZ#,30)
   If speedX#<0.1 Then speedX#=0.1
   If speedZ#<0.1 Then speedZ#=0.1
   If pX#(cyc)<seatX# Then pX#(cyc)=pX#(cyc)+PercentOf#(speedX#,GetPercent#(pAnimTim(cyc),55))
   If pX#(cyc)>seatX# Then pX#(cyc)=pX#(cyc)-PercentOf#(speedX#,GetPercent#(pAnimTim(cyc),55))
   If pZ#(cyc)<seatZ# Then pZ#(cyc)=pZ#(cyc)+PercentOf#(speedZ#,GetPercent#(pAnimTim(cyc),55))
   If pZ#(cyc)>seatZ# Then pZ#(cyc)=pZ#(cyc)-PercentOf#(speedZ#,GetPercent#(pAnimTim(cyc),55))
  EndIf
  If pAnimTim(cyc)=>55
   pExcusedPlays(cyc)=0 : pExcusedWorld(cyc)=0
   ChangeAnim(cyc,0)
  EndIf 
 EndIf
 ;----------- 40: BLOCKING ----------
 ;upper block
 If pAnim(cyc)=40
  newAnim=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd#(0.1,0.3),pSeq(cyc,40),10
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/20)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
  If DirPressed(cyc)
   If GetPunch(pFoc(cyc))=0 Or pFoc(cyc)=0 Or SatisfiedAngle(RequestAngle#(cyc),CleanAngle#(pA#(cyc)),45) Then newAnim=42
  EndIf
  If optAutoBlock=1 And BlockPressed(cyc)>0 And FindThreat(cyc)=2 Then newAnim=43
  If pAnimTim(cyc)=>10 And pStagger#(cyc)<0.1
   If (optAutoBlock=0 Or FindThreat(cyc)=0) And BlockPressed(cyc)<>1 Then newAnim=0
   If optAutoBlock=1 And BlockPressed(cyc)=0 Then newAnim=0
  EndIf
  If newAnim=>0 Then ChangeAnim(cyc,newAnim)
 EndIf
 ;upper block reaction
 If pAnim(cyc)=41
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd(0.5,1.5),pSeq(cyc,40),1
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/20)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
  If pStagger#(cyc)<0.1 Or pSpecial(cyc)>0 Or (ActionPressed(cyc) And BlockPressed(cyc)=0)
   chance=110-pToughness(cyc)
   If BlockPressed(cyc)=0 Then chance=chance/2
   If pSpecial(cyc)>0 Then chance=chance/2 
   randy=Rnd(0,chance)
   If randy=<1 Or pAnimTim(cyc)=>30 Then ChangeAnim(cyc,40)
  EndIf
  pBlockTim(cyc,1)=0
 EndIf
 ;upper block movement
 If pAnim(cyc)=42
  newAnim=-1
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=pSpeed#(cyc)*3
   If pAnimSpeed#(cyc)<0.75 Then pAnimSpeed#(cyc)=0.75 
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,41),10
   pStepTim#(cyc)=-15
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/20)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
  If DirPressed(cyc) And pStagger#(cyc)<0.1
   Advance(cyc,RequestAngle#(cyc),pSpeed#(cyc)/3)
  EndIf
  pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc)
  If pAnimTim(cyc)=>10 And pStagger#(cyc)<0.1
   If DirPressed(cyc)=0 Or (GetPunch(pFoc(cyc))>0 And SatisfiedAngle(RequestAngle#(cyc),CleanAngle#(pA#(cyc)),45)=0) Then newAnim=40
   If (optAutoBlock=0 Or FindThreat(cyc)=0) And BlockPressed(cyc)<>1 Then newAnim=0
   If optAutoBlock=1 And BlockPressed(cyc)=0 Then newAnim=0
  EndIf
  If optAutoBlock=1 And BlockPressed(cyc)>0 And FindThreat(cyc)=2 Then newAnim=45
  If newAnim=>0 Then ChangeAnim(cyc,newAnim)
 EndIf
 ;lower block
 If pAnim(cyc)=43
  newAnim=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd#(0.1,0.3),pSeq(cyc,42),10
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/20)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
  If DirPressed(cyc)
   If GetPunch(pFoc(cyc))=0 Or pFoc(cyc)=0 Or SatisfiedAngle(RequestAngle#(cyc),CleanAngle#(pA#(cyc)),45) Then newAnim=45
  EndIf
  If optAutoBlock=1 And BlockPressed(cyc)>0 And FindThreat(cyc)=1 Then newAnim=40 
  If pAnimTim(cyc)=>10 And pStagger#(cyc)<0.1
   If (optAutoBlock=0 Or FindThreat(cyc)=0) And BlockPressed(cyc)<>2 Then newAnim=0
   If optAutoBlock=1 And BlockPressed(cyc)=0 Then newAnim=0
  EndIf
  If newAnim=>0 Then ChangeAnim(cyc,newAnim)
 EndIf
 ;lower block reaction
 If pAnim(cyc)=44
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd(0.5,1.5),pSeq(cyc,42),1
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/20)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
  If pStagger#(cyc)<0.1 Or pSpecial(cyc)>0 Or (ActionPressed(cyc) And BlockPressed(cyc)=0)
   chance=110-pToughness(cyc)
   If BlockPressed(cyc)=0 Then chance=chance/2
   If pSpecial(cyc)>0 Then chance=chance/2
   randy=Rnd(0,chance)
   If randy=<1 Or pAnimTim(cyc)=>30 Then ChangeAnim(cyc,43)
  EndIf
  pBlockTim(cyc,2)=0
 EndIf
 ;lower block movement
 If pAnim(cyc)=45 
  newAnim=-1
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=pSpeed#(cyc)*3
   If pAnimSpeed#(cyc)<0.75 Then pAnimSpeed#(cyc)=0.75 
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,43),10
   pStepTim#(cyc)=-15
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/20)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
  If DirPressed(cyc) And pStagger#(cyc)<0.1
   Advance(cyc,RequestAngle#(cyc),pSpeed#(cyc)/3)
  EndIf
  pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc)
  If pAnimTim(cyc)=>10 And pStagger#(cyc)<0.1
   If DirPressed(cyc)=0 Or (GetPunch(pFoc(cyc))>0 And SatisfiedAngle(RequestAngle#(cyc),CleanAngle#(pA#(cyc)),45)=0) Then newAnim=43
   If (optAutoBlock=0 Or FindThreat(cyc)=0) And BlockPressed(cyc)<>2 Then newAnim=0
   If optAutoBlock=1 And BlockPressed(cyc)=0 Then newAnim=0
  EndIf
  If optAutoBlock=1 And BlockPressed(cyc)>0 And FindThreat(cyc)=1 Then newAnim=42
  If newAnim=>0 Then ChangeAnim(cyc,newAnim)
 EndIf
 ;----------- 50: UPPER HURT ----------
 ;major stumble
 If pAnim(cyc)=50
  If pAnimTim(cyc)=1
   pAnimSpeed#(cyc)=Rnd(1.0,2.0)
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,50),10
   pStagger#(cyc)=pStagger#(cyc)*1.5
   If pStagger#(cyc)<0.25 Then pStagger#(cyc)=0.25
  EndIf
  If pAnimTim(cyc)=>1
   pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/(60/pAnimSpeed#(cyc)))
   If pStagger#(cyc)<0 Then pStagger#(cyc)=0
   Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
   If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc)
  EndIf
  If pAnimTim(cyc)>Int(105/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
  chance=(pHP(cyc)*2)*optLength
  If chance<200*optLength Then chance=200*optLength
  randy=Rnd(0,chance)
  If randy=0 Then pHP(cyc)=0
 EndIf
 ;minor pain
 If pAnim(cyc)=>51 And pAnim(cyc)=<59
  If pAnimTim(cyc)=1
   pAnimSpeed#(cyc)=Rnd(0.5,1.5)
   If pAnim(cyc)=51 Then pAnimSpeed#(cyc)=Rnd(1.0,1.5)
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),5
  EndIf
  If pAnimTim(cyc)=>1
   pHurtTim(cyc)=pHurtTim(cyc)-1
   If pHurtTim(cyc)<0 Or pSpecial(cyc)>0 Then pHurtTim(cyc)=0 
   pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/20)
   If pSpecial(cyc)>0 Then pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/20) 
   If pStagger#(cyc)<0 Then pStagger#(cyc)=0
   Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
   If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc)
   chance=110-pToughness(cyc)
   If ActionPressed(cyc) Or DirPressed(cyc) Then chance=chance/2
   If pSpecial(cyc)>0 Then chance=chance/2 
   randy=Rnd(0,chance)
   If (randy=<1 And pHurtTim(cyc)=0 And pStagger#(cyc)<0.1) Or pAnimTim(cyc)=>Int(60/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
  EndIf 
 EndIf
 ;----------- 60: LOWER HURT ----------
 ;major stumble
 If pAnim(cyc)=60
  If pAnimTim(cyc)=1
   pAnimSpeed#(cyc)=Rnd(1.0,2.0)
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,60),10
   pStagger#(cyc)=pStagger#(cyc)*1.5
   If pStagger#(cyc)<0.25 Then pStagger#(cyc)=0.25
  EndIf
  If pAnimTim(cyc)=>1
   pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/(60/pAnimSpeed#(cyc)))
   If pStagger#(cyc)<0 Then pStagger#(cyc)=0
   Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
   If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc)
  EndIf
  If pAnimTim(cyc)>Int(85/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
  chance=(pHP(cyc)*2)*optLength
  If chance<200*optLength Then chance=200*optLength
  randy=Rnd(0,chance)
  If randy=0 Then pHP(cyc)=0
 EndIf
 ;minor pain
 If pAnim(cyc)=>61 And pAnim(cyc)=<69
  If pAnimTim(cyc)=1
   pAnimSpeed#(cyc)=Rnd(0.5,1.5)
   If pAnim(cyc)=61 Then pAnimSpeed#(cyc)=Rnd(1.0,1.5)
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),5
  EndIf
  If pAnimTim(cyc)=>1
   pHurtTim(cyc)=pHurtTim(cyc)-1
   If pHurtTim(cyc)<0 Or pSpecial(cyc)>0 Then pHurtTim(cyc)=0 
   pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/20)
   If pSpecial(cyc)>0 Then pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/20)
   If pStagger#(cyc)<0 Then pStagger#(cyc)=0
   Advance(cyc,pHurtA#(cyc),pStagger#(cyc))
   If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc)
   chance=110-pToughness(cyc)
   If ActionPressed(cyc) Or DirPressed(cyc) Then chance=chance/2
   If pSpecial(cyc)>0 Then chance=chance/2
   randy=Rnd(0,chance)
   If (randy=<1 And pHurtTim(cyc)=0 And pStagger#(cyc)<0.1) Or pAnimTim(cyc)=>Int(60/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
  EndIf
 EndIf
 ;----------- 70: FALLS ----------
 ;fall backwards onto back
 If pAnim(cyc)=70
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.9,1.5)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,70),15
   pStagger#(cyc)=Rnd(0.25,0.5)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(85/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pAnimTim(cyc)<Int(30/pAnimSpeed#(cyc)) Then RiskSpills(cyc)
  If pAnimTim(cyc)=Int(60/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0)
   ProduceSound(p(cyc),sFall,22050,1)
   ProduceSound(p(cyc),sThud,22050,0)
   ScarArea(cyc,0,0,0,10)
   RiskInjury(cyc,Rnd(0,5),5)
   ClockFall(cyc)
  EndIf
  If pAnimTim(cyc)=>Int(110/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,90)
 EndIf
 ;fall right onto front
 If pAnim(cyc)=71
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.85,1.35)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,71),15
   pStagger#(cyc)=Rnd(0.25,0.5)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(70/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pAnimTim(cyc)<Int(20/pAnimSpeed#(cyc)) Then RiskSpills(cyc)
  If pAnimTim(cyc)=Int(45/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0)
   ProduceSound(p(cyc),sFall,22050,1)
   ProduceSound(p(cyc),sThud,22050,0)
   ScarArea(cyc,0,0,0,10)
   RiskInjury(cyc,Rnd(0,5),5)
   ClockFall(cyc)
  EndIf
  If pAnimTim(cyc)=>Int(95/pAnimSpeed#(cyc))
   ChangeAnim(cyc,92) : SharpTransition(cyc,92,0,180)
  EndIf
 EndIf
 ;fall right onto hands & knees
 If pAnim(cyc)=72
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.75,1.25)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,72),15
   pStagger#(cyc)=Rnd(0.1,0.3)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(50/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pAnimTim(cyc)<Int(20/pAnimSpeed#(cyc)) Then RiskSpills(cyc)
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0)
   ProduceSound(p(cyc),sFall,22050,1)
   ProduceSound(p(cyc),sThud,22050,0)
   ScarArea(cyc,0,0,0,10)
   RiskInjury(cyc,Rnd(0,5),5)
   ClockFall(cyc) 
  EndIf
  If pAnimTim(cyc)=>Int(90/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,94) : SharpTransition(cyc,94,0,180)
 EndIf
 ;fall right onto one knee
 If pAnim(cyc)=73
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.75,1.25)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,73),15
   pStagger#(cyc)=Rnd(0.1,0.2)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(50/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pAnimTim(cyc)<Int(20/pAnimSpeed#(cyc)) Then RiskSpills(cyc)
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0)
   ProduceSound(p(cyc),sFall,22050,1)
   ProduceSound(p(cyc),sThud,22050,0)
   ScarArea(cyc,0,0,0,10)
   RiskInjury(cyc,Rnd(0,5),5)
   ClockFall(cyc)
  EndIf
  If pAnimTim(cyc)=>Int(75/pAnimSpeed#(cyc))
   ChangeAnim(cyc,96) : SharpTransition(cyc,96,0,270)
  EndIf
 EndIf
 ;fall right onto front
 If pAnim(cyc)=74
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.85,1.35)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,74),15
   pStagger#(cyc)=Rnd(0.25,0.5)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(70/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pAnimTim(cyc)<Int(20/pAnimSpeed#(cyc)) Then RiskSpills(cyc)
  If pAnimTim(cyc)=Int(45/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0)
   ProduceSound(p(cyc),sFall,22050,1)
   ProduceSound(p(cyc),sThud,22050,0)
   ScarArea(cyc,0,0,0,10)
   RiskInjury(cyc,Rnd(0,5),5)
   ClockFall(cyc)
  EndIf
  If pAnimTim(cyc)=>Int(95/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,92) : SharpTransition(cyc,92,0,180)
 EndIf
 ;fall right onto hands & knees
 If pAnim(cyc)=75
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.75,1.25)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,75),15
   pStagger#(cyc)=Rnd(0.1,0.3)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(50/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pAnimTim(cyc)<Int(20/pAnimSpeed#(cyc)) Then RiskSpills(cyc)
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0)
   ProduceSound(p(cyc),sFall,22050,1)
   ProduceSound(p(cyc),sThud,22050,0)
   ScarArea(cyc,0,0,0,10)
   RiskInjury(cyc,Rnd(0,5),5)
   ClockFall(cyc)
  EndIf
  If pAnimTim(cyc)=>Int(90/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,94) : SharpTransition(cyc,94,0,180)
 EndIf
 ;fall right onto one knee
 If pAnim(cyc)=76
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.75,1.25)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,76),15
   pStagger#(cyc)=Rnd(0.1,0.2)
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/Int(50/pAnimSpeed#(cyc)))
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pAnimTim(cyc)<Int(20/pAnimSpeed#(cyc)) Then RiskSpills(cyc) 
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0)
   ProduceSound(p(cyc),sFall,22050,1)
   ProduceSound(p(cyc),sThud,22050,0)
   ScarArea(cyc,0,0,0,10)
   RiskInjury(cyc,Rnd(0,5),5)
   ClockFall(cyc)
  EndIf
  If pAnimTim(cyc)=>Int(75/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,96) : SharpTransition(cyc,96,0,90)
 EndIf
 ;fall forward onto front
 If pAnim(cyc)=77
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.6,1.25)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,77),15
  EndIf
  If pAnimTim(cyc)=Int(35/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(85/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.5)
   ProduceSound(p(cyc),sFall,22050,0.5)
   ProduceSound(p(cyc),sThud,22050,0.5)
   ScarArea(cyc,0,0,0,10)
   RiskInjury(cyc,Rnd(0,5),5)
   ClockFall(cyc)
  EndIf
  If pAnimTim(cyc)=>Int(140/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,92)
 EndIf
 ;fall forward onto hands and knees
 If pAnim(cyc)=78
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.6,1.25)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,78),15
  EndIf
  If pAnimTim(cyc)=Int(35/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(85/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.5)
   ProduceSound(p(cyc),sFall,22050,0.5)
   ProduceSound(p(cyc),sThud,22050,0.5)
   ScarArea(cyc,0,0,0,10)
   RiskInjury(cyc,Rnd(0,5),5)
   ClockFall(cyc)
  EndIf
  If pAnimTim(cyc)=>Int(110/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,94)
 EndIf

 ;fall out to apron
 If pAnim(cyc)=80
  pExcusedPlays(cyc)=1 : pExcusedWorld(cyc)=1
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=1.25
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,80),10
   If ropeAnim(pPlatform(cyc))=0 Then ropeAnim(pPlatform(cyc))=RopeSegment(pPlatform(cyc),pX#(cyc),pZ#(cyc)) : ropeAnimTim(pPlatform(cyc))=0
  EndIf
  If pAnimTim(cyc)=10 Then ProduceSound(p(cyc),sAgony(1),GetVoice(cyc),0.5)
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sSwing,20000,0.5)
   ProduceSound(p(cyc),sRope,44100,Rnd(0.3,0.6))
   Pop(0,Rnd(2,9),0)
  EndIf
  If pAnimTim(cyc)=>Int(35/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(75/pAnimSpeed#(cyc)) Then FindCrushes(cyc)
  If pAnimTim(cyc)=Int(75/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
   ProduceSound(p(cyc),sFall,22050,1)
   ProduceSound(p(cyc),sThud,22050,1)
   pHealth(cyc)=pHealth(cyc)-(pHealth(cyc)/20)
   Pop(0,Rnd(2,9),1)
   ScarArea(cyc,0,0,0,10)
   RiskInjury(cyc,Rnd(0,5),5)
   ClockFall(cyc)
  EndIf
  If pAnimTim(cyc)=Int(80/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(120/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,Rnd(0.3,0.6))
  If pAnimTim(cyc)=Int(100/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=>Int(140/pAnimSpeed#(cyc))
   ChangeAnim(cyc,0) : SharpTransition(cyc,0,1,0)
   pExcusedPlays(cyc)=0 : pExcusedWorld(cyc)=0
   pHP(cyc)=PercentOf#(pHealth(cyc)/10,50)
   If pHP(cyc)<100 Then pHP(cyc)=100
   randy=Rnd(0,2)
   If randy=0 Or pDT(cyc)>800 Then ChangeAnim(cyc,82) : pHP(cyc)=0 : pRestoreTim(cyc)=0
  Else
   If RealX#(cyc)<-81 Or RealX#(cyc)>81 Or RealZ#(cyc)<-81 Or RealZ#(cyc)>81 Then Advance(cyc,pA#(cyc),0.1)
   If InsideRing(RealX#(cyc),RealZ#(cyc),-28) Then Advance(cyc,pA#(cyc),-0.1)
  EndIf
 EndIf
 ;fall over ropes to floor
 If pAnim(cyc)=81
  pExcusedPlays(cyc)=1 : pExcusedWorld(cyc)=1
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=1.25
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,81),10
   If pA#(cyc)=180 Then ropeAnim(1)=10+RopeSegment(1,pX#(cyc),pZ#(cyc)) : ropeAnimTim(1)=0
   If pA#(cyc)=90 Then ropeAnim(2)=10+RopeSegment(2,pX#(cyc),pZ#(cyc)) : ropeAnimTim(2)=0
   If pA#(cyc)=0 Then ropeAnim(3)=10+RopeSegment(3,pX#(cyc),pZ#(cyc)) : ropeAnimTim(3)=0
   If pA#(cyc)=270 Then ropeAnim(4)=10+RopeSegment(4,pX#(cyc),pZ#(cyc)) : ropeAnimTim(4)=0
  EndIf
  If pAnimTim(cyc)=10 Then ProduceSound(p(cyc),sAgony(1),GetVoice(cyc),0.5)
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sSwing,20000,0.5)
   ProduceSound(p(cyc),sRope,44100,Rnd(0.3,0.6))
   Pop(0,Rnd(2,9),0)
  EndIf
  If pAnimTim(cyc)=>Int(35/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(140/pAnimSpeed#(cyc)) Then FindCrushes(cyc)
  If pAnimTim(cyc)=Int(75/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.5)
   ProduceSound(p(cyc),sFall,22050,0.5)
   ProduceSound(p(cyc),sThud,22050,0.5)
   Pop(0,Rnd(2,9),0)
   ScarArea(cyc,0,0,0,10)
   RiskInjury(cyc,Rnd(0,5),5)
  EndIf
  If pAnimTim(cyc)=Int(140/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
   ProduceSound(p(cyc),sFall,22050,1)
   ProduceSound(p(cyc),sThud,22050,1)
   Pop(0,Rnd(2,9),1)
   pHealth(cyc)=pHealth(cyc)-(pHealth(cyc)/10)
   pDT(cyc)=pDT(cyc)*2  
   ScarArea(cyc,0,0,0,10)
   RiskInjury(cyc,Rnd(0,5),5)
   ClockFall(cyc)
  EndIf
  If pAnimTim(cyc)=>Int(190/pAnimSpeed#(cyc))
   ChangeAnim(cyc,92) : SharpTransition(cyc,92,1,90)
   pExcusedPlays(cyc)=0 : pExcusedWorld(cyc)=0
   pY#(cyc)=wGround#
  EndIf
  If pAnimTim(cyc)>Int(80/pAnimSpeed#(cyc)) And pAnimTim(cyc)<Int(170/pAnimSpeed#(cyc))
   offset#=(Float(charHeight(pChar(cyc)))/225)-0.053
   pY#(cyc)=pY#(cyc)+offset#
  EndIf
  If InsideRing(RealX#(cyc),RealZ#(cyc),-28) Then Advance(cyc,pA#(cyc),-0.1)
 EndIf
 ;fall from apron
 If pAnim(cyc)=82
  pExcusedPlays(cyc)=1 : pExcusedWorld(cyc)=1
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=1.5
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,82),10
   If ropeAnim(pPlatform(cyc))=0 Then ropeAnim(pPlatform(cyc))=RopeSegment(pPlatform(cyc),pX#(cyc),pZ#(cyc)) : ropeAnimTim(pPlatform(cyc))=0
  EndIf
  If pAnimTim(cyc)=10 Then ProduceSound(p(cyc),sAgony(1),GetVoice(cyc),0.5)
  If pAnimTim(cyc)=Int(40/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.5)
   ProduceSound(p(cyc),sFall,22050,0.5)
   ProduceSound(p(cyc),sThud,22050,0.5)
   Pop(0,Rnd(2,9),0)
   ScarArea(cyc,0,0,0,10)
   RiskInjury(cyc,Rnd(0,5),5)
  EndIf
  If pAnimTim(cyc)=>Int(50/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(100/pAnimSpeed#(cyc)) Then FindCrushes(cyc)
  If pAnimTim(cyc)=Int(100/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
   ProduceSound(p(cyc),sFall,22050,1)
   ProduceSound(p(cyc),sThud,22050,1)
   Pop(0,Rnd(2,9),1)
   pHealth(cyc)=pHealth(cyc)-(pHealth(cyc)/10) 
   pDT(cyc)=pDT(cyc)*2 
   ScarArea(cyc,0,0,0,10)
   RiskInjury(cyc,Rnd(0,5),5)
   ClockFall(cyc)
  EndIf
  If pAnimTim(cyc)=>Int(160/pAnimSpeed#(cyc))
   ChangeAnim(cyc,90) : SharpTransition(cyc,83,1,270)
   pExcusedPlays(cyc)=0 : pExcusedWorld(cyc)=0
   pPlatform(cyc)=0 : pY#(cyc)=wGround#
  Else
   offset#=(Float(charHeight(pChar(cyc)))/400)-0.03
   pY#(cyc)=pY#(cyc)+offset#
  EndIf
 EndIf

 ;downgrade to hands & knees
 If pAnim(cyc)=87
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.5,1.25)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,87),5
   If pRole(cyc)=0 And matchState=2 Then Pop(pRival(cyc),Rnd(2,8),Float(pPopularity(pRival(cyc)))/100)
  EndIf
  If pAnimTim(cyc)=Int(40/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.5)
   ProduceSound(p(cyc),sFall,22050,0.5)
   ProduceSound(p(cyc),sThud,22050,0.5)
  EndIf
  If pAnimTim(cyc)=>Int(60/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,94)
 EndIf
 ;downgrade to flat on front
 If pAnim(cyc)=88
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.5,1.25)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,88),5
   If pRole(cyc)=0 And matchState=2 Then Pop(pRival(cyc),Rnd(2,8),Float(pPopularity(pRival(cyc)))/100)
  EndIf
  If pAnimTim(cyc)=Int(40/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.5)
   ProduceSound(p(cyc),sFall,22050,0.5)
   ProduceSound(p(cyc),sThud,22050,0.5)
  EndIf
  If pAnimTim(cyc)=>Int(60/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,92)
 EndIf
 ;downgrade to flat on front
 If pAnim(cyc)=89
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.75,1.5)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,89),0
   If pRole(cyc)=0 And matchState=2 Then Pop(pRival(cyc),Rnd(2,8),Float(pPopularity(pRival(cyc)))/100)
  EndIf
  If pAnimTim(cyc)=Int(60/pAnimSpeed#(cyc))
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),0.5)
   ProduceSound(p(cyc),sFall,22050,0.5)
   ProduceSound(p(cyc),sThud,22050,0.5)
  EndIf
  If pAnimTim(cyc)=>Int(100/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,90)
 EndIf
 ;----------- 90: GROUNDED STATES ----------
 ;lying on back
 If pAnim(cyc)=90
  If pOldAnim(cyc)=82 Then transition=15 Else transition=5
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd#(0.05,0.30),pSeq(cyc,90),transition
  If pAnimTim(cyc)>10 And (pDT(cyc)<400 Or BlockClear(cyc,pA#(cyc),-20)=0) Then ChangeAnim(cyc,91)
 EndIf
 ;rise up off back onto hands & knees
 If pAnim(cyc)=91
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.5,1.5)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,91),5
   If pRole(cyc)=0 And matchState=2 And pCount(cyc)>0 Then Pop(cyc,Rnd(2,9),0.5+PercentOf#(0.5,pCount(cyc)*10))
  EndIf
  If pAnimTim(cyc)=Int(20/pAnimSpeed#(cyc)) Or pAnimTim(cyc)=Int(70/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,Rnd(0.3,0.6))
  If pAnimTim(cyc)=Int(45/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=>Int(75/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,94) : SharpTransition(cyc,94,0,180) 
 EndIf
 ;lying on front
 If pAnim(cyc)=92
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd#(0.05,0.25),pSeq(cyc,92),0
  If pAnimTim(cyc)>10 And (pDT(cyc)<400 Or BlockClear(cyc,pA#(cyc),20)=0) Then ChangeAnim(cyc,93)
 EndIf
 ;rise up off front onto hands & knees
 If pAnim(cyc)=93
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.5,1.25)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,93),5
   If pRole(cyc)=0 And matchState=2 And pCount(cyc)>0 Then Pop(cyc,Rnd(2,9),0.5+PercentOf#(0.5,pCount(cyc)*10))
  EndIf
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,Rnd(0.3,0.6))
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=>Int(40/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,94)
 EndIf
 ;resting on hands & knees
 If pAnim(cyc)=94
  newAnim=-1
  If pOldAnim(cyc)=98 Then transition=30 Else transition=5
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd#(0.05,0.25),pSeq(cyc,94),transition
  chance=pHealth(cyc)/5
  If chance<300 Then chance=300
  randy=Rnd(0,chance)
  If randy=<1 And pDT(cyc)>0 And pDT(cyc)<400 Then pDT(cyc)=pDT(cyc)+Rnd(0,500-(pHealth(cyc)/30))
  If pAnimTim(cyc)>10 And pDT(cyc)>120 And DirPressed(cyc) Then newAnim=98
  If pDT(cyc)>400 And BlockClear(cyc,pA#(cyc),20) Then newAnim=Rnd(88,89)
  If pDT(cyc)<100
   proceed=0
   If pControl(cyc)>0 And (DirPressed(cyc) Or ActionPressed(cyc)) Then proceed=1
   If pControl(cyc)=0 And (pHP(cyc)>pHealthLimit(cyc)/20 Or pRestoreTim(cyc)=>750 Or pCount(cyc)=>6) Then proceed=1
   If proceed=1 Then newAnim=95
  EndIf
  If BlockClear(cyc,pA#(cyc),15)=0 Then newAnim=95
  If newAnim=>0
   ChangeAnim(cyc,newAnim)
   If pAnim(cyc)=89 Then SharpTransition(cyc,89,0,180)
  EndIf
 EndIf
 ;rise up onto one knee
 If pAnim(cyc)=95
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.5,1.25)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,95),5
   If pRole(cyc)=0 And matchState=2 And pCount(cyc)>0 Then Pop(cyc,Rnd(2,9),0.5+PercentOf#(0.5,pCount(cyc)*10))
  EndIf
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,Rnd(0.3,0.6))
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=>Int(40/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,96)
  chance=pHealth(cyc)/10
  If chance<100 Then chance=100
  randy=Rnd(0,chance)
  If randy=0 And pAnimTim(cyc)>Int(20/pAnimSpeed#(cyc)) Then pHP(cyc)=0 : pDT(cyc)=pDT(cyc)+Rnd(0,500-(pHealth(cyc)/30))
 EndIf
 ;resting on one knee
 If pAnim(cyc)=96
  newAnim=-1
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,Rnd#(0.05,0.25),pSeq(cyc,96),5
  chance=pHealth(cyc)/10
  If chance<150 Then chance=150
  randy=Rnd(0,chance)
  If randy=<1 And pDT(cyc)>0 And pDT(cyc)<100 Then pDT(cyc)=pDT(cyc)+Rnd(0,500-(pHealth(cyc)/30))
  If pDT(cyc)>100 And BlockClear(cyc,pA#(cyc),15) Then newAnim=87
  If pDT(cyc)=<0
   proceed=0
   If pControl(cyc)>0 And (DirPressed(cyc) Or ActionPressed(cyc)) Then proceed=1
   If pControl(cyc)=0 And (pHP(cyc)>pHealthLimit(cyc)/15 Or pRestoreTim(cyc)=>1000 Or pCount(cyc)=>8) Then proceed=1
   If proceed=1 Then newAnim=97
  EndIf
  If newAnim=>0 Then ChangeAnim(cyc,newAnim)
 EndIf
 ;rise up onto feet
 If pAnim(cyc)=97
  newAnim=-1 
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=Rnd(0.5,1.25)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,97),5
   If pRole(cyc)=0 And matchState=2 And pCount(cyc)>0 Then Pop(cyc,Rnd(2,9),1)
  EndIf
  If pAnimTim(cyc)=Int(15/pAnimSpeed#(cyc)) Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,Rnd(0.3,0.6))
  If pAnimTim(cyc)=Int(30/pAnimSpeed#(cyc)) Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=>Int(40/pAnimSpeed#(cyc))
   newAnim=0 : pDizzyTim(cyc)=Rnd(-250,500-(pHealth(cyc)/30))
   If pInjured(cyc,1)>0 And pOldInjury(cyc,1)=0 Then newAnim=Rnd(141,142)
   If pInjured(cyc,2)>0 And pOldInjury(cyc,2)=0 Then newAnim=Rnd(143,144)
   If pInjured(cyc,3)>0 And pOldInjury(cyc,3)=0 Then newAnim=146
   If pInjured(cyc,4)>0 And pOldInjury(cyc,4)=0 Then newAnim=147
   If pInjured(cyc,5)>0 And pOldInjury(cyc,5)=0 Then newAnim=145 
  EndIf
  chance=pHealth(cyc)/10
  If chance<100 Then chance=100
  randy=Rnd(0,chance)
  If randy=<1 And pAnimTim(cyc)=<Int(30/pAnimSpeed#(cyc)) Then pHP(cyc)=0 : pDT(cyc)=pDT(cyc)+Rnd(0,500-(pHealth(cyc)/30))
  If newAnim=>0 Then ChangeAnim(cyc,newAnim) 
 EndIf
 ;crawling
 If pAnim(cyc)=98
  newAnim=-1
  pAnimSpeed#(cyc)=pSpeed#(cyc)*1.5
  If pAnimSpeed#(cyc)<0.3 Then pAnimSpeed#(cyc)=0.3
  If pAnimSpeed#(cyc)>0.5 Then pAnimSpeed#(cyc)=0.5
  If pAnimTim(cyc)=0 Then Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,98),30
  If DirPressed(cyc) Then Advance(cyc,RequestAngle#(cyc),pSpeed#(cyc)/4)
  pStepTim#(cyc)=pStepTim#(cyc)+1
  chance=pHealth(cyc)/5
  If chance<300 Then chance=300
  randy=Rnd(0,chance)
  If randy=<1 And pDT(cyc)>0 And pDT(cyc)<400 Then pDT(cyc)=pDT(cyc)+Rnd(0,500-(pHealth(cyc)/30))
  If pAnimTim(cyc)>10 And DirPressed(cyc)=0 Then newAnim=94
  If pDT(cyc)>400 And BlockClear(cyc,pA#(cyc),20) Then newAnim=Rnd(88,89)
  If pDT(cyc)<120 Or BlockClear(cyc,pA#(cyc),15)=0 Then newAnim=94
  If newAnim=>0
   ChangeAnim(cyc,newAnim)
   If pAnim(cyc)=89 Then SharpTransition(cyc,89,0,180)
  EndIf
 EndIf
 ;----------- 100: REFEREEING ----------
 ;single/double count
 If pAnim(cyc)=100 Or pAnim(cyc)=101
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=1.25 : Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10
  If pRole(cyc)=1
   If pAnimTim(cyc)=Int(50/pAnimSpeed#(cyc))
    For v=1 To 2
     If CountViable(v) And pCount(v)<10
      pCount(v)=pCount(v)+1
      Pop(pRival(v),Rnd(2,9),Float(pCount(v))/10)
     EndIf
    Next
    If pCount(1)=>1 And pCount(1)=<10 And pCount(1)=>pCount(2) Then EmitSound sCount(pCount(1)),cam
    If pCount(2)=>1 And pCount(2)=<10 And pCount(2)>pCount(1) Then EmitSound sCount(pCount(2)),cam
    matchCountTim=0
   EndIf
   If pAnimTim(cyc)>Int(20/pAnimSpeed#(cyc))
    If CountViable(1)=0 And CountViable(2)=0 And pCount(1)<10 And pCount(2)<10 And matchState=2 Then ChangeAnim(cyc,104) 
   EndIf
   If pAnimTim(cyc)>Int(70/pAnimSpeed#(cyc)) And (pCount(1)=10 Or pCount(2)=10) Then ChangeAnim(cyc,0) 
  EndIf
  If pAnimTim(cyc)=>Int(90/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) 
 EndIf
 ;end match
 If pAnim(cyc)=102
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=1.25 : Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,102),10
  If pAnimTim(cyc)=Int(60/pAnimSpeed#(cyc)) And pRole(cyc)=1 Then EndMatch(pRefMan(cyc))
  If pAnimTim(cyc)=>Int(100/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) 
 EndIf
 ;end round / break
 If pAnim(cyc)=103
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=1.25 : Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,103),10
  If pAnimTim(cyc)=>Int(100/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) 
 EndIf
 ;start round
 If pAnim(cyc)=104
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=1.25 : Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,104),10
  If pAnimTim(cyc)=>Int(100/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) 
 EndIf
 ;weigh up scores
 If pAnim(cyc)=105
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=0.25 : Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,105),20
  If matchState<>5 Or pRole(cyc)<>1
   If pAnimTim(cyc)=>Int(20/pAnimSpeed#(cyc)) And (DirPressed(cyc) Or ActionPressed(cyc)) Then ChangeAnim(cyc,0)
   If pAnimTim(cyc)=>Int(90/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) 
  EndIf
 EndIf
 ;reveal winner
 If pAnim(cyc)=106
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=1.25 : Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,106),15
  If pAnimTim(cyc)=Int(55/pAnimSpeed#(cyc)) And pRole(cyc)=1 And matchState=5 Then EndMatch(pRefMan(cyc))
  If pAnimTim(cyc)=>Int(100/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) 
 EndIf
 ;go away
 If pAnim(cyc)=107
  If pAnimTim(cyc)=0 Then pAnimSpeed#(cyc)=0.5 : Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,107),10 
  abort=0 
  If pAnimTim(cyc)>Int(30/pAnimSpeed#(cyc))
   If pRole(cyc)=0 And matchState=2 
    If pControl(cyc)>0 And (DirPressed(cyc) Or ActionPressed(cyc)) And cTaunt(cyc)=0 Then abort=1
    If pControl(cyc)=0 And Isolated(cyc,30)=0 Then abort=1
   EndIf
   If pRole(cyc)=1 And matchState=2 And RefDuty(cyc)<>13 Then abort=1
  EndIf
  If pAnimTim(cyc)=>Int(90/pAnimSpeed#(cyc)) Or abort=1 Then ChangeAnim(cyc,0) 
  If pAnim(cyc)=0 And matchState=2 And pRole(cyc)=0 Then pFoc(cyc)=pRival(cyc)
 EndIf
 ;----------- 120: UNIVERSAL GESTURES ----------
 ;round claim (punch the air)
 If pAnim(cyc)=120
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=1.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10
  EndIf
  If pAnimTim(cyc)=>Int(80/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) 
 EndIf
 ;round claim (pat chest)
 If pAnim(cyc)=121
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=1.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10
  EndIf
  If pAnimTim(cyc)=>Int(105/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) 
 EndIf
 ;round claim (shake fist)
 If pAnim(cyc)=122
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=1.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),20
  EndIf
  If pAnimTim(cyc)=>Int(90/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) 
 EndIf
 ;disappointment (get outta here)
 If pAnim(cyc)=123
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=1.0
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10
  EndIf
  If pAnimTim(cyc)=>Int(85/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) 
 EndIf
 ;disappointment (shrug shoulders)
 If pAnim(cyc)=124
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=0.75
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10
  EndIf
  If pAnimTim(cyc)=>Int(80/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) 
 EndIf
 ;disappointment (hands on hips)
 If pAnim(cyc)=125
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=0.4
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),30
  EndIf
  If pAnimTim(cyc)=>Int(100/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0) 
 EndIf
 ;----------- 130: UNIQUE GESTURES ----------
 ;taunt/celebration
 If pAnim(cyc)=>130 And pAnim(cyc)=<132
  move=charTaunt(pChar(cyc),pAnim(cyc)-129)
  If pRole(cyc)=1 Then move=pRefTaunt(cyc,pAnim(cyc)-129)
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=tauntSpeed#(move)
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),tauntTransition(move) 
  EndIf
  If pAnimTim(cyc)=>10+tauntTransition(move) And pRole(cyc)=0
   If pAnimTim(cyc)=10+tauntTransition(move) Then Pop(cyc,Rnd(1,9),Rnd(0.25,0.75))
   If pFoc(cyc)>0 And pRole(pFoc(cyc))=0 And InProximity(cyc,pFoc(cyc),35) And Grounded(pFoc(cyc))=0
    If pAnimTim(cyc)=10+tauntTransition(move) Then Pop(cyc,Rnd(1,9),0) 
    randy=Rnd(0,100)
    If randy=0 Or pAnimTim(cyc)=10+tauntTransition(move) Then pHeat(cyc)=pHeat(cyc)+1 : pHeat(pFoc(cyc))=pHeat(pFoc(cyc))-1
   EndIf 
  EndIf
  abort=0
  If pAnimTim(cyc)>20+tauntTransition(move) Or pAnimTim(cyc)>Int(tauntLength(move)/pAnimSpeed#(cyc))/2
   If pControl(cyc)>0 And (DirPressed(cyc) Or ActionPressed(cyc)) And cTaunt(cyc)=0 Then abort=1
   If pControl(cyc)=0 And pAnimTim(cyc)>Int(tauntLength(move)/pAnimSpeed#(cyc))*2 Then abort=1 
   If pControl(cyc)=0 And pRole(cyc)=0 And matchState=2
    If FindThreat(cyc)>0 Or RushViable(cyc) Then abort=1 
   EndIf
  EndIf
  If abort=1 Then ChangeAnim(cyc,0)
  If pAnimTim(cyc)>Int(tauntLength(move)/pAnimSpeed#(cyc))
   If cTaunt(cyc)=0 Or tauntLoop(move)=0 Then ChangeAnim(cyc,0)
  EndIf
 EndIf
 ;belt fondling
 If pAnim(cyc)=133 Or pAnim(cyc)=134
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=0.5
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),10
  EndIf
  abort=0
  If pAnimTim(cyc)>Int(30/pAnimSpeed#(cyc)) And matchState<>4
   randy=Rnd(0,300)
   If pControl(cyc)>0 And (DirPressed(cyc) Or ActionPressed(cyc)) And cTaunt(cyc)=0 Then abort=1
   If pControl(cyc)=0 And randy=0 Then abort=1 
  EndIf 
  If pAnimTim(cyc)=>Int(160/pAnimSpeed#(cyc)) Or abort=1 Then ChangeAnim(cyc,0) 
 EndIf
 ;cup celebration
 If pAnim(cyc)=135
  If pAnimTim(cyc)=0
   pAnimSpeed#(cyc)=0.5
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),20
  EndIf
  If pAnimTim(cyc)>Int(120/pAnimSpeed#(cyc)) And cTaunt(cyc)=0 Then ChangeAnim(cyc,0) 
 EndIf
 ;----------- 140: INJURIES ----------
 ;wake up from dizziness
 If pAnim(cyc)=140
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.0,pSeq(cyc,140),10
  If pAnimTim(cyc)>45 Then ChangeAnim(cyc,0) 
 EndIf
 ;nurse broken hand
 If pAnim(cyc)=141 Or pAnim(cyc)=143
  If pAnimTim(cyc)=0
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
   Animate p(cyc),3,1.0,pSeq(cyc,pAnim(cyc)),15
  EndIf
  randy=Rnd(0,290)
  If (randy=0 And pAnimTim(cyc)>20) Or pAnimTim(cyc)>145 Then ChangeAnim(cyc,0)
 EndIf
 ;nurse broken arm
 If pAnim(cyc)=142 Or pAnim(cyc)=144
  If pAnimTim(cyc)=0
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
   Animate p(cyc),3,1.0,pSeq(cyc,pAnim(cyc)),20
  EndIf
  randy=Rnd(0,180)
  If (randy=0 And pAnimTim(cyc)>20) Or pAnimTim(cyc)>90 Then ChangeAnim(cyc,0)
 EndIf
 ;nurse head
 If pAnim(cyc)=145
  If pAnimTim(cyc)=0
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
   Animate p(cyc),3,1.0,pSeq(cyc,145),10
   If pStagger#(cyc)>0.1 Then pStagger#(cyc)=0.1
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/50)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+1 
  randy=Rnd(0,270)
  If (randy=0 And pAnimTim(cyc)>20) Or pAnimTim(cyc)>135 Then ChangeAnim(cyc,0) 
 EndIf
 ;nurse ribs
 If pAnim(cyc)=146
  pAnimSpeed#(cyc)=1.25 
  If pAnimTim(cyc)=0
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,146),10
   If pStagger#(cyc)>0.1 Then pStagger#(cyc)=0.1
  EndIf
  pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/50)
  If pStagger#(cyc)<0 Then pStagger#(cyc)=0
  Advance(cyc,pA#(cyc),-pStagger#(cyc))
  If pStagger#(cyc)>0 Then pStepTim#(cyc)=pStepTim#(cyc)+1 
  randy=Rnd(0,270)
  If (randy=0 And pAnimTim(cyc)>20) Or pAnimTim(cyc)>Int(135/pAnimSpeed#(cyc)) Then ChangeAnim(cyc,0)
 EndIf
 ;nurse broken leg
 If pAnim(cyc)=147
  If pAnimTim(cyc)=0
   ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
   Animate p(cyc),3,1.0,pSeq(cyc,147),10
  EndIf
  randy=Rnd(0,230)
  If (randy=0 And pAnimTim(cyc)>20) Or pAnimTim(cyc)>115 Then ChangeAnim(cyc,0)
 EndIf
 ;----------- 150: MISC INTERACTION ----------
 ;hugging
 If pAnim(cyc)=150
  pExcusedPlays(cyc)=1
  v=pHugging(cyc) : pFoc(cyc)=v
  If pAnimTim(cyc)=0 Then Animate p(cyc),3,1.0,pSeq(cyc,150),20
  If pAnimTim(cyc)=30
   anim=151
   If pHugTim(v)=0 And pTeam(cyc)<>pTeam(v)
    randy=Rnd(0,2)
    If matchState<>2 Then randy=Rnd(0,4)
    If (randy=0 And pHP(cyc)>pHP(v)) Or (randy=<1 And pHP(cyc)>pHP(v)*2) Then anim=152
   EndIf
   Animate p(cyc),1,0.15,pSeq(cyc,anim),20
  EndIf
  If pAnimTim(cyc)=10 Or pAnimTim(cyc)=30 Then pStepTim#(cyc)=99
  If pAnimTim(cyc)=20 Then ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,0)
  If InProximity(cyc,v,10)
   PositionEntity dummy,pX#(cyc),pY#(cyc),pZ#(cyc)
   PointEntity dummy,p(v)
   MoveEntity dummy,0,0,10
   pX#(v)=EntityX(dummy) : pZ#(v)=EntityZ(dummy)
   PositionEntity p(v),pX#(v),pY#(v),pZ#(v)
  Else
   PointEntity p(cyc),p(v)
   Advance(cyc,EntityYaw(p(cyc)),0.1)
  EndIf
  abort=0
  randy=Rnd(0,500)
  If matchReferee=0 Or pRole(cyc)<>0 Then randy=Rnd(0,250)
  If randy=<1 And (DirPressed(cyc) Or ActionPressed(cyc) Or pControl(cyc)>0) Then abort=1
  If matchReferee>0 And pAnim(matchReferee)=103 And pAnimTim(matchReferee)>30 And matchState=2 Then abort=2
  If (abort=1 And pAnimTim(cyc)>100) Or abort=2 Or pAnim(v)<>150
   pExcusedPlays(cyc)=0
   ChangeAnim(cyc,151)
  EndIf
  pSpeaking(cyc)=1
 EndIf
 ;break from hug
 If pAnim(cyc)=151
  If pAnimTim(cyc)=0
   Pop(0,Rnd(2,9),Rnd(0.1,0.5))
   ProduceSound(p(cyc),sShuffle(Rnd(1,3)),44100,Rnd(0.3,0.6))
   anim=11 : pAnimSpeed#(cyc)=pSpeed#(cyc)*4
   If pTeam(cyc)=pTeam(pHugging(cyc)) Or matchState<>2 Then anim=15 : pAnimSpeed#(cyc)=pSpeed#(cyc)*3
   Animate p(cyc),1,pAnimSpeed#(cyc),pSeq(cyc,anim),30
   pHugging(cyc)=0
  EndIf
  Advance(cyc,pA#(cyc),-(pSpeed#(cyc)/2))
  If pAnimTim(cyc)>50 Then ChangeAnim(cyc,0)
  pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc)
 EndIf
 ;----------- 200: ATTACKS ----------
 ;PUNCHING PROCESS
 If pAnim(cyc)=>201 And pAnim(cyc)=<210
  newAnim=-1
  move=charPunch(pChar(cyc),GetPunch(cyc))
  ;initiate
  If pAnimTim(cyc)=0
   factor#=25+PercentOf#(75,pDexterity(cyc))
   pAnimSpeed#(cyc)=PercentOf#(punchSpeed#(move),factor#)
   If pInjured(cyc,punchHand(move))>0 Then pAnimSpeed#(cyc)=pAnimSpeed#(cyc)-(pAnimSpeed#(cyc)/3)
   Animate p(cyc),3,pAnimSpeed#(cyc),pSeq(cyc,pAnim(cyc)),punchTransition(move)
   If punchHeight(move)=1 Then pLaunchDistance#(cyc)=GetDistance#(pX#(cyc),pZ#(cyc),pHeadX#(pFoc(cyc)),pHeadZ#(pFoc(cyc)))
   If punchHeight(move)=2 Then pLaunchDistance#(cyc)=GetDistance#(pX#(cyc),pZ#(cyc),pX#(pFoc(cyc)),pZ#(pFoc(cyc)))
   pStagger#(cyc)=PercentOf#(punchTravel#(move),pReach(cyc)-25)
   pHurtDelay(cyc)=0 : pDelayAnim(cyc)=0
   pSting(cyc)=1
  EndIf
  ;travel
  If pHurtDelay(cyc)=0
   deteriorate=punchMomentum(move)/pAnimSpeed#(cyc)
   deteriorate=deteriorate+(deteriorate/2)
   pStagger#(cyc)=pStagger#(cyc)-(pStagger#(cyc)/deteriorate)
   If ReachViable(cyc)=0 And pAnimTim(cyc)=<Int(punchExpire(move)/pAnimSpeed#(cyc))
    Advance(cyc,pA#(cyc),-0.2)
   Else
    If pSting(cyc)=1 Then Advance(cyc,pA#(cyc),pStagger#(cyc))
   EndIf
   If pStagger#(cyc)>0.1 Then pStepTim#(cyc)=pStepTim#(cyc)+pAnimSpeed#(cyc)
  EndIf
  ;swing
  If pAnimTim(cyc)=Int(punchTransition(move)/pAnimSpeed#(cyc))
   power#=PercentOf#(pPower(cyc),punchPower(move))
   If PunchType(cyc)=1 Then ProduceSound(p(cyc),sSwing,22000,PercentOf#(1.0,power#))
   If PunchType(cyc)=2 Then ProduceSound(p(cyc),sSwing,21000,PercentOf#(1.0,power#))
   If PunchType(cyc)=3 Then ProduceSound(p(cyc),sSwing,20000,PercentOf#(1.0,power#))
  EndIf
  ;clock delivery
  If pAnimTim(cyc)=Int(punchActive(move)/pAnimSpeed#(cyc))
   If matchState=2 Then pThrown(cyc)=pThrown(cyc)+1
   If pSpecial(cyc)=0
    If pHealth(cyc)>PunchType(cyc)*8 Then pHealth(cyc)=pHealth(cyc)-(PunchType(cyc)*8)
    If pHP(cyc)>PunchType(cyc)*2 Then pHP(cyc)=pHP(cyc)-(PunchType(cyc)*2)
   EndIf
  EndIf
  ;find matches
  If pAnimTim(cyc)=>Int(punchActive(move)/pAnimSpeed#(cyc)) And pAnimTim(cyc)=<Int(punchExpire(move)/pAnimSpeed#(cyc)) And pSting(cyc)=1
   For v=1 To no_plays
    If cyc<>v And AttackViable(v)>0 And AttackViable(v)=<punchHeight(move) And InLine(cyc,p(v),45) And pY#(cyc)>pY#(v)-30 And pY#(cyc)<pY#(v)+10 And pSting(cyc)=1
     contact=FindContact(cyc,v)
     ;universal contact
     If contact<>0
      pHurtA#(v)=pA#(cyc)+punchAngle#(move)
      pHurtTim(v)=Rnd(PunchType(cyc),PunchType(cyc)*5)
      pStagger#(v)=(24-GetDistance#(pX#(cyc),pZ#(cyc),pX#(v),pZ#(v)))/30
      If InProximity(cyc,v,punchRange#(move)+Float#(charHeight(pChar(cyc))/5)) Then pStagger#(v)=pStagger#(v)+(pStagger#(v)/4)
      If PunchType(cyc)=2 Then pStagger#(v)=pStagger#(v)+(pStagger#(v)/4)
      If PunchType(cyc)=3 Then pStagger#(v)=pStagger#(v)+(pStagger#(v)/2)
      pExcusedPlays(v)=0 : pExcusedWorld(v)=0
      If (pPlatform(v)=>1 And pPlatform(v)=<4) Or (pRole(v)>0 And pFoc(cyc)<>v)
       randy=Rnd(0,4)
       If randy=0 Then pHP(v)=0
      EndIf
      If punchHand(move)=1 Then ScarLimb(cyc,Rnd(7,18),optLength) : ScarLimb(cyc,8,optLength*50)
      If punchHand(move)=2 Then ScarLimb(cyc,Rnd(20,31),optLength) : ScarLimb(cyc,21,optLength*50)
      RiskInjury(cyc,punchHand(move),250)
      If pGloves(cyc)=0 Then RiskInjury(cyc,punchHand(move),250)
      If matchState=2 And pRole(v)=0 Then pLanded(cyc)=pLanded(cyc)+1
      If pRole(v)>0 Then pNowhere(v)=99
      pVictim(cyc)=v : pFoc(v)=cyc
     EndIf
     ;blocked contact
     If contact<0
      CreateSpurt(impactX#,impactY#-3,impactZ#,-1,0.75,10,4)
      CreateSpurt(impactX#,impactY#-3,impactZ#,-1,0,3*PunchType(cyc),5)
      power#=PercentOf#(pPower(cyc),punchPower(move))
      ProduceSound(p(v),sPain(Rnd(1,8)),GetVoice(v),PercentOf#(Rnd(0.1,0.5),power#))
      If PunchType(cyc)=1 Then ProduceSound(p(cyc),sImpact(Rnd(5,8)),22050,Float(pPower(cyc))/100) ;: ProduceSound(p(v),sImpact(Rnd(5,8)),22050,power#/200) 
      If PunchType(cyc)=2 Then ProduceSound(p(cyc),sImpact(Rnd(11,12)),22050,Float(pPower(cyc))/100) ;: ProduceSound(p(v),sImpact(Rnd(5,8)),22050,power#/100)
      If PunchType(cyc)=3 Then ProduceSound(p(cyc),sImpact(14),22050,Float(pPower(cyc))/100) ;: ProduceSound(p(v),sImpact(Rnd(11,12)),22050,power#/100) 
      randy=Rnd(0,(4-PunchType(cyc))*2)
      If randy=0 And PunchType(cyc)=1 Then Pop(cyc,Rnd(4,5),Rnd(0.1,0.25)) 
      If randy=0 And PunchType(cyc)=2 Then Pop(cyc,Rnd(2,7),Rnd(0.25,0.5)) 
      If randy=0 And PunchType(cyc)=3 Then Pop(cyc,Rnd(2,7),Rnd(0.5,0.75)) 
      If contact=-1 Then ChangeAnim(v,41)
      If contact=-2 Then ChangeAnim(v,44)
      pStagger#(v)=pStagger#(v)+(pStagger#(v)/2)
      pain=PercentOf#(pPower(cyc)-25,punchPower(move))/2
      If pGloves(cyc)=0 Then pain=pain+(pain/5)
      If pInjured(cyc,punchHand(move))>0 Then pain=pain/2
      If pRole(cyc)=0 And pRole(v)<>0 Then pain=pain*4
      pHealth(v)=pHealth(v)-pain : pHP(v)=pHP(v)-pain
      pDT(v)=PercentOf#((1500-(pHealth(v)/10))*3,pain)
      pDT(v)=Rnd(pDT(v),pDT(v)*2)
      If pRole(v)=0 Then pHeat(cyc)=pHeat(cyc)+1
      pHeat(v)=pHeat(v)-Rnd(0,1)
      If punchHand(move)=1
       ScarLimb(v,Rnd(20,31),optLength)
       RiskInjury(v,2,250)
       randy=Rnd(0,pToughness(v))
       If randy=<10 And pInjured(v,2)>0 And pSpecial(v)=0 Then ChangeAnim(v,Rnd(143,144))
      EndIf
      If punchHand(move)=2
       ScarLimb(v,Rnd(7,18),optLength)
       RiskInjury(v,1,250)
       randy=Rnd(0,pToughness(v))
       If randy=<10 And pInjured(v,1)>0 And pSpecial(v)=0 Then ChangeAnim(v,Rnd(141,142))
      EndIf
      pPunchReceipt(v)=0 
      pSting(cyc)=-1
     EndIf
     ;successful contact
     If contact>0
      CreateSpurt(impactX#,impactY#-3,impactZ#,-1,0.75,10,3)
      CreateSpurt(impactX#,impactY#-3,impactZ#,-1,0.75,10,4)
      CreateSpurt(impactX#,impactY#-3,impactZ#,-1,0,3*PunchType(cyc),5)
      If optGore>0
       If contact=1 Then CreateSpurt(impactX#,impactY#-3,impactZ#,-1,0,(pScar(v,1)+1)*PunchType(cyc),6)
       If contact=2 Then CreateSpurt(impactX#,impactY#-3,impactZ#,-1,0,pScar(v,5)*PunchType(cyc),6)
      EndIf
      power#=PercentOf#(pPower(cyc),punchPower(move))
      ProduceSound(p(v),sPain(Rnd(1,8)),GetVoice(v),PercentOf#(Rnd(0.25,1.0),power#))
      If PunchType(cyc)=1 Then ProduceSound(p(cyc),sImpact(Rnd(1,4)),22050,Float(pPower(cyc))/100) 
      If PunchType(cyc)=2 Then ProduceSound(p(cyc),sImpact(Rnd(9,10)),22050,Float(pPower(cyc))/100)
      If PunchType(cyc)=3 Then ProduceSound(p(cyc),sImpact(13),22050,Float(pPower(cyc))/100)
      randy=Rnd(0,3-PunchType(cyc))
      If randy=0 And PunchType(cyc)=1 Then Pop(cyc,Rnd(4,5),Rnd(0.25,0.5)) 
      If randy=0 And PunchType(cyc)=2 Then Pop(cyc,Rnd(2,7),Rnd(0.5,0.75)) 
      If randy=0 And PunchType(cyc)=3 Then Pop(cyc,Rnd(2,7),Rnd(0.75,1.0))
      If pRole(cyc)=0 And pRole(v)<>0 And matchState=2 Then Pop(cyc,Rnd(2,9),1) 
      If contact=1 
       ScarLimb(v,1,40-(10*PunchType(cyc)))
       If pDizzyTim(v)>0 Then pDelayAnim(v)=51 Else pDelayAnim(v)=Rnd(52,55)
      EndIf 
      If contact=2 
       ScarLimb(v,5,40-(10*PunchType(cyc)))
       If pDizzyTim(v)>0 Then pDelayAnim(v)=61 Else pDelayAnim(v)=Rnd(62,65)
      EndIf
      pain=PercentOf#(pPower(cyc)-25,punchPower(move))
      If pGloves(cyc)=0 Then pain=pain+(pain/5)
      If pInjured(cyc,punchHand(move))>0 Then pain=pain/2
      If pRole(cyc)=0 And pRole(v)<>0 Then pain=pain*4
      If punchHeight(move)=1 And pInjured(v,5)>0 And pStagger#(v)<0.5
       pain=pain+(pain/4)
       randy=Rnd(0,pToughness(v))
       If randy=<10 And pDizzyTim(v)=0 And pSpecial(v)=0 Then pDelayAnim(v)=145
      EndIf
      If punchHeight(move)=2 And pInjured(v,3)>0 And pStagger#(v)<0.5
       pain=pain+(pain/4)
       randy=Rnd(0,pToughness(v))
       If randy=<10 And pDizzyTim(v)=0 And pSpecial(v)=0 Then pDelayAnim(v)=146
      EndIf
      chance=((110-pPower(cyc))+(pToughness(v)-25))*2
      randy=Rnd(0,chance)
      If randy=<2 Then pain=pain*2 : pHeat(cyc)=pHeat(cyc)+1 : pHeat(v)=pHeat(v)-1
      If randy=3 Then pain=pain*3 : pHeat(cyc)=pHeat(cyc)+2 : pHeat(v)=pHeat(v)-(pHeat(v)/10)
      If randy=4 Then pain=pain*4 : pHeat(cyc)=pHeat(cyc)+3 : pHeat(v)=pHeat(v)-(pHeat(v)/8)
      If randy=5 Then pain=pain*5 : pHeat(cyc)=pHeat(cyc)+4 : pHeat(v)=pHeat(v)-(pHeat(v)/6)
      If randy=<5
       Pop(cyc,Rnd(2,9),1)
       ProduceSound(p(v),sPain(Rnd(1,8)),GetVoice(v),1)
       ProduceSound(p(cyc),sImpact(13),22050,1) 
       If contact=1 Then pDelayAnim(v)=50
       If contact=2 Then pDelayAnim(v)=60
      EndIf
      pHealth(v)=pHealth(v)-pain : pHP(v)=pHP(v)-pain
      pDT(v)=PercentOf#((1500-(pHealth(v)/10))*3,pain)
      pDT(v)=Rnd(pDT(v),pDT(v)*2)
      If pRole(v)=0 Then pHeat(cyc)=pHeat(cyc)+PunchType(cyc)
      If PunchType(cyc)=1 Then pHeat(v)=pHeat(v)+Rnd(0,1) Else pHeat(v)=pHeat(v)-1
      If pSpecial(cyc)>0 Then pHeat(v)=pHeat(v)-1
      If punchHeight(move)=1 
       chance=pHealth(v)/4
       If chance<500 Then chance=500
       randy=Rnd(0,chance)
       If randy=<pain And pDizzyTim(v)=0
        ProduceSound(p(v),sPain(Rnd(1,8)),18000,0)
        Pop(cyc,Rnd(2,9),1) : pDizzyTim(v)=Rnd(50,500)
       EndIf
      EndIf
      If punchHeight(move)=1 And pInjured(v,5)=0
       RiskInjury(v,5,50)   
       If pInjured(v,5)>0 Then pDelayAnim(v)=145
      EndIf
      If punchHeight(move)=2 And pInjured(v,3)=0
       RiskInjury(v,3,50)   
       If pInjured(v,3)>0 Then pDelayAnim(v)=146
      EndIf
      pPunchReceipt(v)=GetPunch(cyc)
      enemyMove=charPunch(pChar(v),GetPunch(v)) 
      If GetPunch(v)>0 And pAnimTim(v)=>Int(punchActive(enemyMove)/pAnimSpeed#(v)) And pAnimTim(v)=<Int(punchExpire(enemyMove)/pAnimSpeed#(v))
       chance=(pHP(cyc)+pHP(v))*optLength
       randy=Rnd(0,chance) 
       If randy=<1
        ProduceSound(p(cyc),sPain(Rnd(1,8)),GetVoice(cyc),1)
        ProduceSound(p(v),sPain(Rnd(1,8)),GetVoice(v),1)
        Pop(cyc,Rnd(2,9),1) : Pop(v,Rnd(2,9),1)
        pHP(cyc)=0 : pHP(v)=0
       EndIf
      EndIf
      chance=110-pToughness(v)
      If pHP(cyc)<100 And pHP(v)<100 Then chance=chance/2
      randy=Rnd(0,chance)
      If randy=<2 And GetPunch(v)>0 And pDelayAnim(v)<>50 And pDelayAnim(v)<>60 Then pHurtDelay(v)=1
      If pHurtDelay(v)=0 Then ChangeAnim(v,pDelayAnim(v))
      pSting(cyc)=0
     EndIf
    EndIf
   Next
  EndIf
  ;adapt AI
  If (pVictim(cyc)=pFoc(cyc) Or pSting(cyc)=1) And pAnimTim(cyc)=Int(punchExpire(move)/pAnimSpeed#(cyc))
   punch=GetPunch(cyc) : v=pFoc(cyc)
   If pSting(cyc)=<0
    If pLaunchDistance#(cyc)>charPunchRange(pChar(cyc),punch)-2 Then charPunchRange(pChar(cyc),punch)=pLaunchDistance#(cyc)+1
    If pBlockRange(v)<pLaunchDistance#(cyc) Then pBlockRange(v)=pLaunchDistance#(cyc)
   EndIf
   If pSting(cyc)=1 And InLine(cyc,p(v),45)
    If pLaunchDistance#(cyc)<charPunchRange(pChar(cyc),punch)
     If pAnim(v)=11 Or pAnim(v)=20 Or pOldAnim(v)=20 Then pHeat(v)=pHeat(v)+1
     charPunchRange(pChar(cyc),punch)=pLaunchDistance#(cyc)-1
    EndIf
    If charPunchRange(pChar(cyc),punch)<15 Then charPunchRange(pChar(cyc),punch)=15
    If pBlockRange(v)>pLaunchDistance#(cyc) Then pBlockRange(v)=pLaunchDistance#(cyc)
   EndIf
   If pSting(cyc)=1 Then pHeat(cyc)=pHeat(cyc)-Rnd(1,PunchType(cyc))
  EndIf
  ;end punch
  If pAnimTim(cyc)>Int(punchExpire(move)/pAnimSpeed#(cyc)) Or (pSting(cyc)=0 And SwitchHands(cyc))
   chance=110-pDexterity(cyc)
   If PunchType(cyc)=>2 Then chance=chance*PunchType(cyc)
   If pSting(cyc)<>0 And SwitchHands(cyc)=0 Then chance=chance*2
   If SwitchHands(cyc) Then chance=chance/2
   randy=Rnd(0,chance)
   If randy=0 Then newAnim=0
  EndIf
  If pAnimTim(cyc)=>Int(punchLength(move)/pAnimSpeed#(cyc)) Then newAnim=0
  ;broken hands
  If pAnimTim(cyc)>Int(punchExpire(move)/pAnimSpeed#(cyc)) And pSting(cyc)=<0 And pSpecial(cyc)=0
   If punchHand(move)=1 And pInjured(cyc,punchHand(move))>0 Then newAnim=Rnd(141,142)
   If punchHand(move)=2 And pInjured(cyc,punchHand(move))>0 Then newAnim=Rnd(143,144)
  EndIf
  ;delayed reaction
  If pAnimTim(cyc)>Int(punchExpire(move)/pAnimSpeed#(cyc)) Or pAnim(cyc)=0
   If pHurtDelay(cyc)>0 Then newAnim=pDelayAnim(cyc) : pHurtDelay(cyc)=0
  EndIf
  If newAnim=>0 Then ChangeAnim(cyc,newAnim)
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
 ;honour current co-ords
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

;PROJECTED ANIMATION?
Function ProjectedAnim(cyc)
 viable=0
 If pAnim(cyc)=>30 And pAnim(cyc)=<33 Then viable=1 ;climbing
 If pAnim(cyc)=>80 And pAnim(cyc)=<82 Then viable=1 ;falling out of ring
 Return viable
End Function

;FIND IDEAL MOVEMENT ANIMATION
Function GetMovementAnim(cyc,request#)
 anim=1
 ;focused movements
 If pFoc(cyc)>0
  If SatisfiedAngle(request#,CleanAngle#(pA#(cyc)),45) Then anim=1 ;forwards
  If SatisfiedAngle(request#,CleanAngle#(pA#(cyc)+180),45) Then anim=2 ;backwards
  If SatisfiedAngle(request#,CleanAngle#(pA#(cyc)+90),45) Then anim=3 ;left
  If SatisfiedAngle(request#,CleanAngle#(pA#(cyc)+270),45) Then anim=4 ;right
 EndIf
 ;manual movements
 If pFoc(cyc)=0
  If SatisfiedAngle(request#,CleanAngle#(pA#(cyc)),60) Then anim=1 ;forwards
  If SatisfiedAngle(request#,CleanAngle#(pA#(cyc)+120),60) Then anim=3 ;left
  If SatisfiedAngle(request#,CleanAngle#(pA#(cyc)+240),60) Then anim=4 ;right
 EndIf
 Return anim
End Function

;ADVANCE
Function Advance(cyc,angle#,distance#)
 RotateEntity p(cyc),0,angle#,0
 MoveEntity p(cyc),0,0,distance#
 pX#(cyc)=EntityX(p(cyc)) : pZ#(cyc)=EntityZ(p(cyc))
 RotateEntity p(cyc),0,pA#(cyc),0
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
 If EntityYaw(limb)<EntityYaw(source)-40 Then RotateEntity limb,EntityPitch(limb),EntityYaw(source)-40,EntityRoll(limb)
 If EntityYaw(limb)>EntityYaw(source)+40 Then RotateEntity limb,EntityPitch(limb),EntityYaw(source)+40,EntityRoll(limb) 
 ;Z limitations
 RotateEntity limb,EntityPitch(limb),EntityYaw(limb),0
 ;preserve long hair
 hair=FindChild(p(cyc),"H_Long")
 pitch=-EntityPitch(limb)
 If pitch<10 Then pitch=pitch+(GetDiff#(pitch,10)/4)
 RotateEntity hair,pitch,-(EntityYaw(limb)/2),0
End Function

;HEAD VIABLE?
Function HeadViable(cyc)
 viable=0
 If pAnim(cyc)<30 Then viable=1 ;movement
 If pAnim(cyc)=36 Or pAnim(cyc)=37 Then viable=1 ;getting up from seat
 If pAnim(cyc)=100 Or pAnim(cyc)=102 Then viable=1 ;refereeing
 Return viable
End Function

;READY TO FIGHT?
Function FightViable(cyc,v)
 viable=0 
 If v>0 And pRole(cyc)=0 And pRole(v)=0 And pTeam(cyc)<>pTeam(v) And matchState=2 
  viable=1
  If AttackViable(v)=0 Then viable=0 ;victim not viable
  If InProximity(cyc,v,50)=0 Then viable=0 ;not close
  If InsideRing(pX#(cyc),pZ#(cyc),-15) And InsideRing(pX#(v),pZ#(v),-15)=0 Then viable=0 ;victim not in ring
  If InsideRing(pX#(cyc),pZ#(cyc),-15)=0 And InsideRing(pX#(v),pZ#(v),-15) Then viable=0 ;aggressor not in ring
 EndIf
 Return viable
End Function

;DODGE VIABLE?
Function DodgeViable(cyc,v)
 viable=0  
 If v>0 And pTeam(cyc)<>pTeam(v)
  viable=1
  If InProximity(cyc,v,50)=0 Then viable=0 ;not close
  If InsideRing(pX#(cyc),pZ#(cyc),-15) And InsideRing(pX#(v),pZ#(v),-15)=0 Then viable=0 ;victim not in ring
  If InsideRing(pX#(cyc),pZ#(cyc),-15)=0 And InsideRing(pX#(v),pZ#(v),-15) Then viable=0 ;aggressor not in ring
 EndIf
 Return viable
End Function

;VIABLE TO CHANGE FOC?
Function SwitchViable(cyc)
 viable=1 
 If pAnim(cyc)=>100 And pAnim(cyc)=<119 Then viable=0 ;refereeing
 Return viable
End Function

;GRIMACE VIABLE?
Function GrimaceViable(cyc)
 viable=1
 ;positive variations
 If pAnim(cyc)=>100 And pAnim(cyc)=<119 Then viable=-1 ;refereeing
 If pAnim(cyc)=>120 And pAnim(cyc)=<122 Then viable=-1 ;round claims
 If pAnim(cyc)=>132 And pAnim(cyc)=<134 Then viable=-1 ;celebrations
 ;exceptions
 If pAnim(cyc)<20 Then viable=0 ;movement
 If pAnim(cyc)=>30 And pAnim(cyc)=<33 Then viable=0 ;climbing
 If pAnim(cyc)=36 Then viable=0 ;sitting
 If pAnim(cyc)=40 Or pAnim(cyc)=42 Or pAnim(cyc)=43 Or pAnim(cyc)=45 Then viable=0 ;blocking
 If pAnim(cyc)=90 Or pAnim(cyc)=92 Or pAnim(cyc)=94 Or pAnim(cyc)=96 Then viable=0 ;lying 
 If pAnim(cyc)=150 Then viable=0 ;hugging 
 Return viable
End Function

;TURN VIABLE
Function TurnViable(cyc) ;1=swift, 2=slow
 viable=1
 ;slower variations
 If pAnim(cyc)=41 Or pAnim(cyc)=44 Then viable=2 ;block reactions
 If pAnim(cyc)=>50 And pAnim(cyc)=<69 Then viable=2 ;hurting
 If pAnim(cyc)=91 Or pAnim(cyc)=93 Or pAnim(cyc)=95 Then viable=2 ;rising off ground 
 If pAnim(cyc)=98 Then viable=2 ;crawling
 ;exceptions
 If pAnim(cyc)=>30 And pAnim(cyc)=<33 Then viable=0 ;climbing
 If pAnim(cyc)=>35 And pAnim(cyc)=<37 Then viable=0 ;sitting
 If pAnim(cyc)=>70 And pAnim(cyc)=<89 Then viable=0 ;falling 
 If pAnim(cyc)=90 Or pAnim(cyc)=92 Or pAnim(cyc)=94 Or pAnim(cyc)=96 Then viable=0 ;lying 
 If pAnim(cyc)=>100 And pAnim(cyc)<150 And pAnim(cyc)<>107 Then viable=0 ;gestures
 Return viable
End Function

;ATTACK VIABLE?
Function AttackViable(cyc)
 viable=1
 ;lower only
 If pAnim(cyc)=95 And pAnimTim(cyc)>Int(20/pAnimSpeed#(cyc)) Then viable=2 ;rising onto one knee
 If pAnim(cyc)=96 Then viable=2 ;kneeling
 If pAnim(cyc)=97 And pAnimTim(cyc)<Int(20/pAnimSpeed#(cyc)) Then viable=2 ;rising onto feet
 ;immune
 If pAnim(cyc)=>30 And pAnim(cyc)=<33 Then viable=0 ;climbing
 ;If pAnim(cyc)=35 Or pAnim(cyc)=37 Then viable=0 ;sitting down
 If pAnim(cyc)=>70 And pAnim(cyc)=<89 Then viable=0 ;falling
 If pAnim(cyc)=>90 And pAnim(cyc)=<95 Then viable=0 ;lying
 If pAnim(cyc)=98 Then viable=0 ;crawling
 If pImmunity(cyc)>0 Then viable=0
 Return viable
End Function

;HUG VIABLE?
Function HugViable(cyc)
 viable=0
 If pAnim(cyc)=<20 Then viable=1 ;moving
 If pAnim(cyc)=>40 And pAnim(cyc)=<49 Then viable=1 ;blocking
 If pAnim(cyc)=>51 And pAnim(cyc)=<59 Then viable=1 ;upper hurt
 If pAnim(cyc)=>61 And pAnim(cyc)=<69 Then viable=1 ;lower hurt 
 If GetPunch(cyc)>0
  move=charPunch(pChar(cyc),GetPunch(cyc))
  If pAnimTim(cyc)<Int(punchActive(move)/pAnimSpeed#(cyc)) Or pAnimTim(cyc)>Int(punchExpire(move)/pAnimSpeed#(cyc)) Then viable=1 ;punching
 EndIf
 Return viable
End Function

;COLLAPSE VIABLE?
Function CollapseViable(cyc)
 viable=1
 If pAnim(cyc)=>30 And pAnim(cyc)=<33 Then viable=0 ;climbing
 If pAnim(cyc)=>34 And pAnim(cyc)=<37 Then viable=0 ;sitting
 If pAnim(cyc)=>70 And pAnim(cyc)=<89 Then viable=0 ;falling 
 If pAnim(cyc)=>90 And pAnim(cyc)=<94 Then viable=0 ;lying 
 Return viable
End Function

;GROUNDED?
Function Grounded(cyc)
 value=0
 If pAnim(cyc)=>70 And pAnim(cyc)=<99 Then value=1
 Return value
End Function

;FIND POTENTIAL FALL OUT'S
Function SpillViable(cyc,range#)
 viable=0
 If pPlatform(cyc)=0 And InsideRing(pX#(cyc),pZ#(cyc),-15)
  ;north side
  If pZ#(cyc)=>blockZ1#(1)-range# And SatisfiedAngle(pA#(cyc),180,30) Then viable=1
  ;east side
  If pX#(cyc)=>blockX1#(2)-range# And SatisfiedAngle(pA#(cyc),90,30) Then viable=2
  ;south side
  If pZ#(cyc)=<blockZ2#(3)+range# And SatisfiedAngle(pA#(cyc),0,30) Then viable=3
  ;west side
  If pX#(cyc)=<blockX2#(4)+range# And SatisfiedAngle(pA#(cyc),270,30) Then viable=4
 EndIf
 Return viable
End Function

;EXECUTE FALL OUT'S
Function RiskSpills(cyc)
 ;north side
 If SpillViable(cyc,2)=1
  pA#(cyc)=180
  randy=Rnd(0,2)
  If randy=<1 Then ChangeAnim(cyc,80) : pPlatform(cyc)=1
  If randy=2 Then ChangeAnim(cyc,81)
 EndIf
 ;east side
 If SpillViable(cyc,2)=2
  pA#(cyc)=90
  randy=Rnd(0,2)
  If randy=<1 Then ChangeAnim(cyc,80) : pPlatform(cyc)=2
  If randy=2 Then ChangeAnim(cyc,81)
 EndIf
 ;south side
 If SpillViable(cyc,2)=3
  pA#(cyc)=0
  randy=Rnd(0,2)
  If randy=<1 Then ChangeAnim(cyc,80) : pPlatform(cyc)=3
  If randy=2 Then ChangeAnim(cyc,81)
 EndIf
 ;west side
 If SpillViable(cyc,2)=4
  pA#(cyc)=270
  randy=Rnd(0,2)
  If randy=<1 Then ChangeAnim(cyc,80) : pPlatform(cyc)=4
  If randy=2 Then ChangeAnim(cyc,81)
 EndIf
End Function

;CRUSH OTHERS WHEN FALLING
Function FindCrushes(cyc)
 For v=1 To no_plays
  If RealX#(cyc)>RealX#(v)-10 And RealX#(cyc)<RealX#(v)+10 And RealZ#(cyc)>RealZ#(v)-10 And RealZ#(cyc)<RealZ#(v)+10 And RealY#(cyc)>pY#(v) And RealY#(cyc)<pY#(v)+30
   If cyc<>v And CollapseViable(v)>0 And pHP(v)>0
    ProduceSound(p(v),sImpact(Rnd(11,12)),22050,0) 
    ProduceSound(p(v),sPain(Rnd(1,8)),GetVoice(v),0)
    Pop(0,Rnd(2,9),1) : Pop(0,Rnd(2,9),0)
    pHP(v)=0
   EndIf
  EndIf
 Next
End Function

;CLOCK FALL
Function ClockFall(cyc)
 If matchState=2 And pRecovered(cyc)=1
  If pFellOutside(cyc)=0 Then pFalls(cyc)=pFalls(cyc)+1
  If InsideRing(RealX#(cyc),RealZ#(cyc),-15)=0 Or (pAnim(cyc)=>80 And pAnim(cyc)=<82) Then pFellOutside(cyc)=1
  pRecovered(cyc)=0
 EndIf
End Function

;COUNT VIABLE?
Function CountViable(cyc)
 viable=0
 If pRole(cyc)=0 And matchState=2
  If matchCriteria>0 And Grounded(cyc) And pRecovered(cyc)=0
   viable=1 ;grounded
  Else
   If (InsideRing(RealX#(cyc),RealZ#(cyc),-15)=0 And pAnim(cyc)<>31) Or pAnim(cyc)=32
    If matchCountOuts>0 Then viable=1 ;outside
   EndIf
  EndIf
  If matchCriteria>0 And pAnim(cyc)<20 And pDizzyTim(cyc)>0 And pRecovered(cyc)=0 Then viable=1 ;dizzy after fall
  ;If pAnim(cyc)=97 And pAnimTim(cyc)>Int(30/pAnimSpeed#(cyc)) And InsideRing(pX#(cyc),pZ#(cyc),-15) Then viable=0 ;got to feet
 EndIf
 Return viable
End Function

;ASSESS PUNCH TYPE (i.e. power)
Function PunchType(cyc)
 value=0 
 punch=GetPunch(cyc)
 ;jabs
 If punch=1 Or punch=2 Or punch=5 Or punch=6 Then value=1
 ;hooks
 If punch=3 Or punch=4 Or punch=7 Or punch=8 Then value=2
 ;specials
 If punch=9 Or punch=10 Then value=3
 Return value
End Function

;IDENTIFY PUNCH NUMBER (from animation)
Function GetPunch(cyc)
 value=0
 If pAnim(cyc)=>201 And pAnim(cyc)=<210 Then value=pAnim(cyc)-200
 Return value
End Function

;FIND FIST CONTACT
Function FindContact(cyc,v)
 move=charPunch(pChar(cyc),GetPunch(cyc))
 value=0
 For depth=1 To 3
  ;get hand
  If punchHand(move)=1 Then prefix$="L" Else prefix$="R"
  If depth=1 Then fist=FindChild(p(cyc),prefix$+"_Glove")
  If depth=2 Then fist=FindChild(p(cyc),prefix$+"_Hand")
  If depth=3 Then fist=FindChild(p(cyc),prefix$+"_Arm")
  ;find upper matches
  If punchHeight(move)=1
   PositionEntity dummy,pHeadX#(v),pHeadY#(v),pHeadZ#(v)
   RotateEntity dummy,0,pA#(cyc),0 
   MoveEntity dummy,0,0,10 : rangeX=4 : rangeZ=12
   If pGloves(cyc)>0 Then MoveEntity dummy,0,0,0.5 : rangeX=5 : rangeZ=13
   If pAnim(v)=>40 And pAnim(v)=<42 Then MoveEntity dummy,0,0,-2.0
   MoveEntity dummy,-rangeX,0,-rangeZ
   For countZ=1 To (rangeZ*2)+1
    For countX=1 To (rangeX*2)+1 
     checkX#=EntityX(dummy)
     checkZ#=EntityZ(dummy)
     If EntityX(fist,1)>checkX#-1 And EntityX(fist,1)<checkX#+1 And EntityZ(fist,1)>checkZ#-1 And EntityZ(fist,1)<checkZ#+1
      impactX#=EntityX(fist,1) : impactY#=EntityY(fist,1) : impactZ#=EntityZ(fist,1) 
      value=1
     EndIf
     If pFistX#(cyc,depth)>checkX#-1.0 And pFistX#(cyc,depth)<checkX#+1.0 And pFistZ#(cyc,depth)>checkZ#-1.0 And pFistZ#(cyc,depth)<checkZ#+1.0
      impactX#=pFistX#(cyc,depth) : impactY#=pFistY#(cyc,depth) : impactZ#=pFistZ#(cyc,depth)
      value=1
     EndIf
     MoveEntity dummy,1,0,0
    Next
    MoveEntity dummy,-((rangeX*2)+1),0,0
    MoveEntity dummy,0,0,1
   Next
   range#=11.0+Float#(charHeight(pChar(cyc))/6)
   If pAnim(v)=>40 And pAnim(v)=<49 Then range#=range#+(range#/10)
   If value=0 And InProximity(cyc,v,range#) And pAnimTim(cyc)>GetCentre#(punchActive(move)/pAnimSpeed#(cyc),punchExpire(move)/pAnimSpeed#(cyc))
    impactX#=pX#(v) : impactY#=pFistY#(cyc,depth) : impactZ#=pZ#(v)  
    value=1
   EndIf
   If value=1
    If impactY#>pHeadY#(v)+3 Then impactY#=pHeadY#(v)+3
    If impactY#>pHeadY#(v)-3 And (pAnim(v)<40 Or pAnim(v)=>50) Then impactX#=pHeadX#(v) : impactZ#=pHeadZ#(v)
   EndIf
  EndIf
  ;find lower matches
  target=FindChild(p(v),"Body")
  If punchHeight(move)=2
   PositionEntity dummy,EntityX(target,1),EntityY(target,1),EntityZ(target,1)
   RotateEntity dummy,0,pA#(cyc),0 
   MoveEntity dummy,0,0,9 : rangeX=6 : rangeZ=12
   If pGloves(cyc)>0 Then MoveEntity dummy,0,0,0.5 : rangeX=7 : rangeZ=13
   If pAnim(v)=>43 And pAnim(v)=<45 Then MoveEntity dummy,0,0,-2.0
   MoveEntity dummy,-rangeX,0,-rangeZ
   For countZ=1 To (rangeZ*2)+1
    For countX=1 To (rangeX*2)+1 
     checkX#=EntityX(dummy)
     checkZ#=EntityZ(dummy)
     If EntityX(fist,1)>checkX#-1 And EntityX(fist,1)<checkX#+1 And EntityZ(fist,1)>checkZ#-1 And EntityZ(fist,1)<checkZ#+1
      impactX#=EntityX(fist,1) : impactY#=EntityY(fist,1) : impactZ#=EntityZ(fist,1)
      value=2
     EndIf
     If pFistX#(cyc,depth)>checkX#-1.0 And pFistX#(cyc,depth)<checkX#+1.0 And pFistZ#(cyc,depth)>checkZ#-1.0 And pFistZ#(cyc,depth)<checkZ#+1.0
      impactX#=pFistX#(cyc,depth) : impactY#=pFistY#(cyc,depth) : impactZ#=pFistZ#(cyc,depth)
      value=2
     EndIf
     MoveEntity dummy,1,0,0
    Next
    MoveEntity dummy,-((rangeX*2)+1),0,0
    MoveEntity dummy,0,0,1
   Next
   range#=11.0+Float#(charHeight(pChar(cyc))/4)
   If pAnim(v)=>40 And pAnim(v)=<49 Then range#=range#+(range#/10)
   If value=0 And InProximity(cyc,v,range#) And pAnimTim(cyc)>GetCentre#(punchActive(move)/pAnimSpeed#(cyc),punchExpire(move)/pAnimSpeed#(cyc))
    impactX#=pX#(v) : impactY#=pFistY#(cyc,depth) : impactZ#=pZ#(v) 
    value=1
   EndIf
  EndIf
 Next
 ;risk blocking
 If value>0 And InLine(v,p(cyc),45) ;And pHP(v)>PercentOf#(pPower(cyc)-25,punchPower(move))/2
  blockChance=(pPower(v)+pToughness(v))*4
  breakChance=(pPower(cyc)-25)*PunchType(cyc)
  If pSpecial(v)>0 Then blockChance=blockChance*4
  If pSpecial(cyc)>0 Then breakChance=breakChance*4
  randy=Rnd(-blockChance,breakChance)
  If randy=<0
   If punchHeight(move)=1 And pAnim(v)=>40 And pAnim(v)=<42 Then value=-1
   If punchHeight(move)=2 And pAnim(v)=>43 And pAnim(v)=<45 Then value=-2
  EndIf
 EndIf
 Return value
End Function

;CHECK FOR HAND SWITCH
Function SwitchHands(cyc)
 value=0
 ;left to right
 If pAnim(cyc)=201 Or pAnim(cyc)=203 Or pAnim(cyc)=205 Or pAnim(cyc)=207 Or pAnim(cyc)=209
  If cUpperRight(cyc)=1 Or cLowerRight(cyc)=1 Then value=1
 EndIf
 ;right to left
 If pAnim(cyc)=202 Or pAnim(cyc)=204 Or pAnim(cyc)=206 Or pAnim(cyc)=208 Or pAnim(cyc)=210
  If cUpperLeft(cyc)=1 Or cLowerLeft(cyc)=1 Then value=1
 EndIf 
 Return value
End Function

;RESET REACTIONS
Function ResetReactions()
 For cyc=1 To no_plays
  pReacted(cyc)=0
 Next
End Function

;TRIGGER REACTIONS
Function TriggerReactions(cyc)
 If pAnim(cyc)<30 And pDizzyTim(cyc)=0 And pReacted(cyc)=0
  ;reaction to round/match start 
  If matchState=2
   If pRole(cyc)=1
    PositionEntity dummy,GetCentre#(RealX#(1),RealX#(2)),pY#(cyc),GetCentre#(RealZ#(1),RealZ#(2))
    InstantTurn(cyc,dummy)
    ChangeAnim(cyc,104) : pReacted(cyc)=1
   EndIf
  EndIf
  ;reaction to end of round
  If matchState=3 Or matchState=5
   If pRole(cyc)=0 Or pRole(cyc)=2
    If RoundClaim(pTeam(cyc))>0 Then ChangeAnim(cyc,Rnd(120,122)) : pReacted(cyc)=1
    If RoundClaim(pTeam(cyc))=0 Then ChangeAnim(cyc,Rnd(123,125)) : pReacted(cyc)=1
   EndIf
   If pRole(cyc)=1
    PositionEntity dummy,GetCentre#(RealX#(1),RealX#(2)),pY#(cyc),GetCentre#(RealZ#(1),RealZ#(2))
    InstantTurn(cyc,dummy)
    ChangeAnim(cyc,103) : pReacted(cyc)=1
   EndIf
  EndIf
  ;reaction to match end
  If matchState=4
   If screenAgenda=11 And cupFoc(cupSlot)=1 And matchWinner=cyc
    ChangeAnim(cyc,135) : pReacted(cyc)=1
   Else
    If pChampion(cyc)>0
     ChangeAnim(cyc,132+charBeltStyle(pChar(cyc))) : pReacted(cyc)=1
    Else
     If pTeam(cyc)>0 And pTeam(cyc)=pTeam(matchWinner) Then ChangeAnim(cyc,132) : pReacted(cyc)=1
     If pTeam(cyc)>0 And pTeam(cyc)<>pTeam(matchWinner) Then ChangeAnim(cyc,Rnd(123,125)) : pReacted(cyc)=1
    EndIf
   EndIf
   If pRole(cyc)=1 And matchWinner>0 And matchWinStyle<>1
    pFoc(cyc)=matchWinner
    InstantTurn(cyc,p(matchWinner))
    ChangeAnim(cyc,106) : pReacted(cyc)=1 
   EndIf
  EndIf
 EndIf
End Function