Graphics 1024,768,16,1
SetBuffer BackBuffer()
AutoMidHandle True

;vvvvvvvv VARS vvvvvvvvv
Global frate=60,timer,go,gotim
Global no_plays=2
Global cam#=400
Const HeadFlip=52,BodyFlip=98,LegsFlip=45,BloodFlip=26

;FONTS
Global font1=LoadFont("helvetica",15,1,0,0)
Global font2=LoadFont("helvetica",25,1,0,0)
Global font3=LoadFont("helvetica",40,1,0,0)

;SOUNDS
Dim sCount(3)
sCount(1)=LoadSound("sfx/count1.wav")
sCount(2)=LoadSound("sfx/count2.wav")
sCount(3)=LoadSound("sfx/count3.wav")

;GRAPHICS ggggggggggg
Global gFedLogo1=LoadImage("gfx/fedlogo01.bmp")
MaskImage gFedLogo1,255,0,255
Global gMDickie2=LoadImage("gfx/mdlogo02.bmp")
MaskImage gMDickie2,255,0,255
;arena
Global gBG=LoadImage("arena/bg01.png")
MaskImage gBG,255,0,255
Global gGround=LoadImage("arena/ground01.bmp")
Global gCrowd=LoadImage("arena/crowd01.png")
MaskImage gCrowd,255,0,255
Global gRing=LoadImage("arena/ring01.png")
MaskImage gRing,255,0,255
Global gRopes=LoadImage("arena/ropes.png")
MaskImage gRopes,255,0,255
Global gApron=LoadImage("arena/apron02.png")
MaskImage gApron,255,0,255

;TEXTS
Dim nJob$(4)
nJob$(0)="Wrestler"
nJob$(1)="Referee"
nJob$(2)="Announcer"
nJob$(3)="Manager"
nJob$(4)="Spectator"

Include "frames.bb"
;PLAYER ARRAYS
Dim framer(30)
Dim wX#(30)
Dim pX#(30)
Dim pY#(30)
Dim pZ(30)
Dim pFrame(30)
Dim pJob(30)
Dim pHeadFlip(30)
Dim pBodyFlip(30)
Dim pLegsFlip(30)
Dim pHead(30)
Dim pHeadF(30)
Dim pHeadX#(30)
Dim pHeadY#(30)
Dim pHeadZ(30)
Dim pBody(30)
Dim pBodyF(30)
Dim pBodyX#(30)
Dim pBodyY#(30)
Dim pBodyZ(30)
Dim pLegs(30)
Dim pLegsF(30)
Dim pLegsX#(30)
Dim pLegsY#(30)
Dim pLegsZ(30)
Dim pFallDir(30) ;0=right, 1=left
Dim pDir(30) ;0=facing right, 1=left
Dim pBloody(30)
Dim pTalkHead(30) 
Dim pControl(30) ;0=cpu, 1=keys, 2=pad
Dim pReady(30)
Dim pHurtReady(30)
Dim pFriction(30)
Dim pDown(30)
Dim pDT(30)
;attributes
Dim pHeel(30) ;0=face, 1=heel
Dim pSpeed#(30) 
Dim pHP(30)
;animations
Dim pAnim(30)
Dim pLoopTim(30)
Dim pAnimTim(30)
Dim pAnimLim(30)
Dim pBreathe(30)
Dim pTBreathe(30)
Dim pRunFrame(30)
Dim pStandFrame(30)
Dim pCrouchFrame(30)
Dim pSellFrameA(30)
Dim pSellFrameB(30)
;pinning & regulation
Dim pPinning(30)
Dim pPinFrame(30)
Dim pPinnedFrame(30)
Dim pKickoutFrame(30)
Dim pPinStyle(30)
Dim pCounting(30) ;who the referee is checking
Dim pCount(30) ;the 3 count
Dim pFallsFor(30)
Dim pFallsAgainst(30)
;AI
Dim wTX#(30)
Dim pTY#(30)
Dim pWalkAtt(30)
Dim pFoc(30) 
;controllers
Dim cUp(30)
Dim cDown(30)
Dim cLeft(30)
Dim cRight(30)
Dim cPunch(30)
Dim cKick(30)
Dim cBig(30)
Dim cPin(30)

;STYLES sssssssssssssssssssssssssssssss
;run style data
Dim pRunStyle(30)
Dim pStandStyle(30)
Global no_stances=7
Dim Stance(no_stances)
Stance(1)=1
Stance(2)=50
Stance(3)=30
Stance(4)=60
Stance(5)=70
Stance(6)=80 
Stance(7)=90 
;punch style data
Dim pPunchStyle(30)
Global no_punches=11
Dim PunchFrameA(no_punches)
Dim PunchFrameB(no_punches)
Dim PunchRange(no_punches)
PunchFrameA(1)=104
PunchFrameB(1)=200
PunchRange(1)=40
PunchFrameA(2)=101
PunchFrameB(2)=201
PunchRange(2)=40
PunchFrameA(3)=102
PunchFrameB(3)=201
PunchRange(3)=40
PunchFrameA(4)=103
PunchFrameB(4)=201
PunchRange(4)=40
PunchFrameA(5)=104
PunchFrameB(5)=201
PunchRange(5)=40
PunchFrameA(6)=99
PunchFrameB(6)=201
PunchRange(6)=40
PunchFrameA(7)=99
PunchFrameB(7)=202
PunchRange(7)=50
PunchFrameA(8)=100
PunchFrameB(8)=200
PunchRange(8)=40
PunchFrameA(9)=101
PunchFrameB(9)=200
PunchRange(9)=40
PunchFrameA(10)=102
PunchFrameB(10)=200
PunchRange(10)=40
PunchFrameA(11)=103
PunchFrameB(11)=200
PunchRange(11)=40
;kick style data
Dim pKickStyle(30)
Global no_kicks=18
Dim KickFrameA(no_kicks)
Dim KickFrameB(no_kicks)
Dim KickRange(no_kicks)
KickFrameA(1)=120
KickFrameB(1)=220
KickRange(1)=60
KickFrameA(2)=120
KickFrameB(2)=221
KickRange(2)=60
KickFrameA(3)=120
KickFrameB(3)=222
KickRange(3)=60
KickFrameA(4)=122
KickFrameB(4)=232
KickRange(4)=50
KickFrameA(5)=120
KickFrameB(5)=224
KickRange(5)=60
KickFrameA(6)=124
KickFrameB(6)=224
KickRange(6)=60
KickFrameA(7)=124
KickFrameB(7)=220
KickRange(7)=60
KickFrameA(8)=124
KickFrameB(8)=221
KickRange(8)=60
KickFrameA(9)=124
KickFrameB(9)=222
KickRange(9)=60
KickFrameA(10)=122
KickFrameB(10)=230
KickRange(10)=50
KickFrameA(11)=121
KickFrameB(11)=225
KickRange(11)=50
KickFrameA(12)=121
KickFrameB(12)=226
KickRange(12)=50
KickFrameA(13)=121
KickFrameB(13)=227
KickRange(13)=50
KickFrameA(14)=121
KickFrameB(14)=228
KickRange(14)=50
KickFrameA(15)=122
KickFrameB(15)=231
KickRange(15)=50
KickFrameA(16)=123
KickFrameB(16)=225
KickRange(16)=50
KickFrameA(17)=123
KickFrameB(17)=226
KickRange(17)=50
KickFrameA(18)=123
KickFrameB(18)=227
KickRange(18)=50
;big attack style data
Dim pBigStyle(30)
Global no_bigs=12
Dim BigFrameA(no_bigs)
Dim BigFrameB(no_bigs)
Dim BigRange(no_bigs)
Dim BigTravel#(no_bigs)
;jumping kick1
BigFrameA(1)=140
BigFrameB(1)=254
BigRange(1)=60
BigTravel#(1)=0.7
;jumping kick2
BigFrameA(2)=142
BigFrameB(2)=255
BigRange(2)=60
BigTravel#(2)=0.7
;jumping kick3
BigFrameA(3)=140
BigFrameB(3)=257
BigRange(3)=60
BigTravel#(3)=0.7
;jumping k3ck4
BigFrameA(4)=151
BigFrameB(4)=258
BigRange(4)=60
BigTravel#(4)=0.7
;jumping kick5
BigFrameA(5)=142
BigFrameB(5)=259
BigRange(5)=60
BigTravel#(5)=0.7
;jumping kick6
BigFrameA(6)=140
BigFrameB(6)=260
BigRange(6)=60
BigTravel#(6)=0.7
;jumping kick7
BigFrameA(7)=148
BigFrameB(7)=262
BigRange(7)=60
BigTravel#(7)=0.7
;handstand
BigFrameA(8)=153
BigFrameB(8)=251
BigRange(8)=35
BigTravel#(8)=0.1
;spear 1
BigFrameA(9)=153
BigFrameB(9)=248
BigRange(9)=50
BigTravel#(9)=0.8
;spear 2
BigFrameA(10)=153
BigFrameB(10)=246
BigRange(10)=50
BigTravel#(10)=0.8
;elbow1
BigFrameA(11)=142
BigFrameB(11)=241
BigRange(11)=45
BigTravel#(11)=0.6
;knee
BigFrameA(12)=145
BigFrameB(12)=253
BigRange(12)=40
BigTravel#(12)=0.7

;world limits
Dim lLeft(30)
Dim lRight(30)
Dim lTop(30)
Dim lBot(30)
Dim pInside(30)

;////////// TITLES ///////////////////////////////////////////////////
Titles()
Function Titles()
 timer=CreateTimer(frate)
 go=0 : gotim=0
 While go=0
  ;fffffffffffffffff FRAME RATE LOOP ffffffffffffffffffffffffffffffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Then go=1
	EndIf
	
	If KeyDown(203) And keytim=0 Then no_plays=no_plays-1 : keytim=10
	If KeyDown(205) And keytim=0 Then no_plays=no_plays+1 : keytim=10
	no_plays=2
		
  Next
  ;fffff END OF FRAME RATING ffffffffffffffffffffffffffffffffffffffffff 

  ;DISPLAY
  DrawImage gFedLogo1,400,300
  DrawImage gMDickie2,80,545
  DrawImage gMDickie2,720,545
  ;TEXT
  SetFont font1
  Color 255,255,255
  Text 400,420,"<<< No. Wrestlers: "+no_plays+" >>>",1,1
  Color 155,155,155
  Text 400,400,"See how many wrestlers your computer can handle!",1,1
  Color 155,0,0
  Text 400,440,"WARNING! More wrestlers equal longer loading times...",1,1
  SetFont font2
  Color 255,Rnd(130,230),0
  Text 400,550,"Press ENTER",1,1  
	
  Flip	

 Wend
 If go=-1
  Cls
  SetFont font3
  Color 255,255,255
  Text 400,300,"Leaving...",1,1 
  Flip
  End
 EndIf
 If go=1
  ;show status
  Cls
  DrawImage gFedLogo1,400,300
  DrawImage gMDickie2,80,545
  DrawImage gMDickie2,720,545
  SetFont font1
  Color 255,255,255
  Text 400,420,"Loaded "+0+" of "+no_plays+" wrestlers...",1,1
  SetFont font2
  Color 255,Rnd(130,230),0
  Text 400,550,"Loading...",1,1 
  Flip
  Main()
 EndIf
End Function

;////////// MAIN ///////////////////////////////////////////////////
Function Main()
 ;PLAYER DATA
 For cyc=1 To no_plays
  If cyc=1 Then pControl(cyc)=1
  If cyc=2 Then pControl(cyc)=2
  wX#(1)=350 : pY#(1)=445 : pDir(1)=0
  wX#(2)=400 : pY#(2)=445 : pDir(2)=0
  If cyc=1 Then pJob(cyc)=1 Else pJob(cyc)=0
  pFrame(cyc)=720
  pDir(cyc)=0
  pBloody(cyc)=0
  pBreathe(cyc)=40
  pRunFrame(cyc)=1
  pCrouchFrame(cyc)=400
  pSellFrameA(cyc)=Rnd(300,317)
  pSellFrameB(cyc)=Rnd(300,317)
  pReady(cyc)=1
  pBreathe(cyc)=150
  pTBreathe(cyc)=Rnd(20,150)
  pHurtReady(cyc)=1
  pHP(cyc)=10
  pHeel(cyc)=Rnd(0,1)
  pSpeed#(cyc)=1.0
  pPinStyle(cyc)=Rnd(470,482)
  pStandStyle(cyc)=Rnd(1,no_stances)
  pStandFrame(cyc)=Stance(pStandStyle(cyc))
  pRunStyle(cyc)=Rnd(1,no_stances)
  pRunFrame(cyc)=Stance(pRunStyle(cyc))
  pPunchStyle(cyc)=Rnd(1,no_punches)
  pKickStyle(cyc)=Rnd(1,no_kicks)
  pBigStyle(cyc)=Rnd(1,no_bigs)
  ;initial AI
  wTX#(cyc)=Rnd(-800,800)
  pTY#(cyc)=Rnd(170,555)
  Repeat
   pFoc(cyc)=Rnd(1,no_plays)
  Until pFoc(cyc)<>cyc
  ;gfx
  pHead(1)=LoadAnimImage("framer/head01.bmp",30,30,0,HeadFlip)
  MaskImage pHead(1),255,0,255
  pBody(1)=LoadAnimImage("framer/body01.bmp",105,65,0,BodyFlip)
  MaskImage pBody(1),255,0,255
  pLegs(1)=LoadAnimImage("framer/legs01.bmp",130,70,0,LegsFlip)
  MaskImage pLegs(1),255,0,255
  pHeadFlip(1)=CopyImage(pHead(1))
  ScaleImage pHeadFlip(1),-1,1
  pBodyFlip(1)=CopyImage(pBody(1))
  ScaleImage pBodyFlip(1),-1,1
  pLegsFlip(1)=CopyImage(pLegs(1))
  ScaleImage pLegsFlip(1),-1,1
  pHead(2)=LoadAnimImage("framer/head03.bmp",30,30,0,HeadFlip)
  MaskImage pHead(2),255,0,255
  pBody(2)=LoadAnimImage("framer/body01.bmp",105,65,0,BodyFlip)
  MaskImage pBody(2),255,0,255
  pLegs(2)=LoadAnimImage("framer/legs03.bmp",130,70,0,LegsFlip)
  MaskImage pLegs(2),255,0,255
  pHeadFlip(2)=CopyImage(pHead(2))
  ScaleImage pHeadFlip(2),-1,1
  pBodyFlip(2)=CopyImage(pBody(2))
  ScaleImage pBodyFlip(2),-1,1
  pLegsFlip(2)=CopyImage(pLegs(2))
  ScaleImage pLegsFlip(2),-1,1
  ;world limits
  lLeft(cyc)=-800
  lRight(cyc)=800
  lTop(cyc)=105
  lBot(cyc)=555
  pInside(cyc)=0
  ;show status
  Cls
  DrawImage gFedLogo1,400,300
  DrawImage gMDickie2,80,545
  DrawImage gMDickie2,720,545
  SetFont font1
  Color 255,255,255
  Text 400,420,"Loaded "+cyc+" of "+no_plays+" wrestlers...",1,1
  SetFont font2
  Color 255,Rnd(130,230),0
  Text 400,550,"Loading...",1,1 
  Flip
 Next
 ;;;;;;;;
 timer=CreateTimer(frate)
 testx=400 : testy=300
 crowdx=0 : crowdy=0
 go=0 : gotim=0 
 While go=0
  ;fffffffffffffffff FRAME RATE LOOP ffffffffffffffffffffffffffffffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Then go=1
	EndIf
	
	;camera
	If KeyDown(12) Then cam#=cam#+5
	If KeyDown(13) Then cam#=cam#-5
	tcam#=400-wX#(1)
	For count=1 To 10
	 If cam#>tcam# Then cam#=cam#-0.1
	 If cam#<tcam# Then cam#=cam#+0.1
	Next
	If cam#<0 Then cam#=0
	If cam#>800 Then cam#=800
	cam#=50
	
	;crowd bustle
	randy=Rnd(0,10)
	If randy=0 Then crowdx=Rnd(-1,1)
	If randy=1 Then crowdy=Rnd(-1,1)
	
	;FIDDLES	
	If KeyDown(2) And keytim=0 Then zedder=zedder-1 : keytim=10
	If KeyDown(3) And keytim=0 Then zedder=zedder+1 : keytim=10
	If zedder<-1 Then zedder=-2 
	If zedder>1 Then zedder=2
	If KeyDown(16) And keytim=0 Then zedder2=zedder2-1 : keytim=10
	If KeyDown(17) And keytim=0 Then zedder2=zedder2+1 : keytim=10
	If zedder2<-1 Then zedder2=-2 
	If zedder2>1 Then zedder2=2
	If KeyDown(59) And keytim=0 Then framer(1)=framer(1)-10 : keytim=10
	If KeyDown(60) And keytim=0 Then framer(1)=framer(1)-1 : keytim=10
	If KeyDown(61) And keytim=0 Then framer(1)=framer(1)+1 : keytim=10
	If KeyDown(62) And keytim=0 Then framer(1)=framer(1)+10 : keytim=10
	If framer(1)<0 Then framer(1)=1100
	If framer(1)>1100 Then framer(1)=0
	If KeyDown(63) And keytim=0 Then framer(2)=framer(2)-10 : keytim=10
	If KeyDown(64) And keytim=0 Then framer(2)=framer(2)-1 : keytim=10
	If KeyDown(65) And keytim=0 Then framer(2)=framer(2)+1 : keytim=10
	If KeyDown(66) And keytim=0 Then framer(2)=framer(2)+10 : keytim=10
	If JoyDown(4) And keytim=0 Then framer(2)=framer(2)-10 : keytim=10
	If JoyDown(1) And keytim=0 Then framer(2)=framer(2)-1 : keytim=10
	If JoyDown(2) And keytim=0 Then framer(2)=framer(2)+1 : keytim=10
	If JoyDown(5) And keytim=0 Then framer(2)=framer(2)+10 : keytim=10
	If framer(2)<0 Then framer(2)=1100
	If framer(2)>1100 Then framer(2)=0
	If KeyDown(14) And keytim=0
	 keytim=10 : zedder=0 : zedder2=0
	 wX#(1)=350 : pY#(1)=445 : pDir(1)=0 : pFrame(1)=720 : pDir(1)=0
     wX#(2)=400 : pY#(2)=445 : pDir(2)=0 : pFrame(2)=720 : pDir(2)=1
	EndIf
	
	;tester
	If KeyDown(200) Then testy=testy-1
	If KeyDown(208) Then testy=testy+1
	If KeyDown(203) Then testx=testx-1
	If KeyDown(205) Then testx=testx+1
	
	;ccccccccccccccc CONTROL CYCLE ccccccccccccccccccccccc
	For cyc=1 To no_plays
	
	 pFriction(cyc)=pFriction(cyc)-1
	 If pFriction(cyc)<1 Then pFriction(cyc)=0
	
	 ;INPUT CHECK
	 cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
	 cPunch(cyc)=0 : cKick(cyc)=0 : cBig(cyc)=0
	 cPin(cyc)=0
	 ;computer (AI)
	 If pControl(cyc)=0
	   randy=Rnd(0,150)
	   If randy=0 Then pWalkAtt(cyc)=Rnd(0,5)
	   randy=Rnd(0,300)
	   If randy=0
	    Repeat
	     pFoc(cyc)=Rnd(1,no_plays)
	    Until pJob(pFoc(cyc))=0 And pFoc(cyc)<>cyc
	   EndIf
	   If pWalkAtt(cyc)=1
	    wTX#(cyc)=Rnd(-800,800)
	    pTY#(cyc)=Rnd(170,555)
	    pWalkAtt(cyc)=0
	   EndIf
	   If pWalkAtt(cyc)=2
	    wTX#(cyc)=wTX#(pFoc(cyc))-20
	    pTY#(cyc)=pY#(pFoc(cyc))-5
	   EndIf
	   If pWalkAtt(cyc)=3
	    wTX#(cyc)=wTX#(pFoc(cyc))+20
	    pTY#(cyc)=pY#(pFoc(cyc))-5
	   EndIf
	   If pWalkAtt(cyc)=4
	    wTX#(cyc)=wTX#(pFoc(cyc))-20
	    pTY#(cyc)=pY#(pFoc(cyc))+5
	   EndIf
	   If pWalkAtt(cyc)=5
	    wTX#(cyc)=wTX#(pFoc(cyc))+20
	    pTY#(cyc)=pY#(pFoc(cyc))+5
	   EndIf
	   If pY#(cyc)>pTY#(cyc) Then cUp(cyc)=1
	   If pY#(cyc)<pTY#(cyc) Then cDown(cyc)=1
	   If wX#(cyc)>wTX#(cyc) Then cLeft(cyc)=1
	   If wX#(cyc)<wTX#(cyc) Then cRight(cyc)=1
	   If pY#(cyc)>pTY#(cyc)-1 And pY#(cyc)<pTY#(cyc)+1 And wX#(cyc)>wTX#(cyc)-1 And wX#(cyc)<wTX#(cyc)+1
	    cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
	   EndIf
	   ;If KeyDown(30) Then cPunch(cyc)=1
	   ;If KeyDown(44) Then cKick(cyc)=1
	   ;If KeyDown(30) And KeyDown(44) Then cBig(cyc)=1 : cPunch(cyc)=0 : cKick(cyc)=0
	   ;If KeyDown(45) Then cPin(cyc)=1
	 EndIf
	 ;keyboard
	 If pControl(cyc)=1
	   If KeyDown(200) Then cUp(cyc)=1
	   If KeyDown(208) Then cDown(cyc)=1
	   If KeyDown(203) Then cLeft(cyc)=1
	   If KeyDown(205) Then cRight(cyc)=1
	 EndIf
	 ;gamepad
	 If pControl(cyc)=2
	   If JoyYDir()=-1 Then cUp(cyc)=1
 	   If JoyYDir()=1 Then cDown(cyc)=1
 	   If JoyXDir()=-1 Then cLeft(cyc)=1
 	   If JoyXDir()=1 Then cRight(cyc)=1
       If KeyDown(23) Then cUp(cyc)=1
	   If KeyDown(37) Then cDown(cyc)=1
	   If KeyDown(36) Then cLeft(cyc)=1
	   If KeyDown(38) Then cRight(cyc)=1
	 EndIf
	
	 ;TRANSLATE INPUT - READY LOOP
	 If pReady(cyc)=1
	  ;ready resets
	  pAnim(cyc)=0
	  pHurtReady(cyc)=1
	  ;movement
	  If cUp(cyc)=1 Then pY#(cyc)=pY#(cyc)-pSpeed#(cyc)/2 : pAnim(cyc)=1
	  If cDown(cyc)=1 Then pY#(cyc)=pY#(cyc)+pSpeed#(cyc)/2 : pAnim(cyc)=1
	  If cLeft(cyc)=1 Then wX#(cyc)=wX#(cyc)-pSpeed#(cyc) : pDir(cyc)=1 : pAnim(cyc)=1
	  If cRight(cyc)=1 Then wX#(cyc)=wX#(cyc)+pSpeed#(cyc) : pDir(cyc)=0 : pAnim(cyc)=1
	  ;ACTIONS
	  ;attacks
	  If cPunch(cyc)=1 Then pAnimTim(cyc)=0 : pAnim(cyc)=10 : pReady(cyc)=0
	  If cKick(cyc)=1 Then pAnimTim(cyc)=0 : pAnim(cyc)=11 : pReady(cyc)=0
	  If cBig(cyc)=1 Then pAnimTim(cyc)=0 : pAnim(cyc)=12 : pReady(cyc)=0
	  ;pinning
	  If cPin(cyc)=1 
	   ;wrestler's pin attempt
	   If pJob(cyc)=0
	    For v=1 To no_plays
	     If wX#(cyc)>wX#(v)-40 And wX#(cyc)<wX#(v)+40 And pY#(cyc)>pY#(v)-10 And pY#(cyc)<pY#(v)+10 And cyc<>v And pDown(v)=1 And pPinning(cyc)=0 And pJob(v)=0
	      pPinning(cyc)=v : pY(cyc)=pY(v)
	      If pDir(v)=0 Then wX(cyc)=wX(v)-10 Else wX(cyc)=wX(v)+10
	      pAnimTim(cyc)=0 : pAnim(cyc)=40 : pReady(cyc)=0 : pPinFrame(cyc)=Rnd(470,476) : pCrouchFrame(cyc)=Rnd(400,405)
	      randy=Rnd(0,5)
	      If randy=0 Then pPinFrame(cyc)=pPinStyle(cyc)
	      pAnimTim(v)=0 : pAnim(v)=41 : pReady(v)=0 : pPinnedFrame(v)=Rnd(450,451)
	     EndIf
	    Next
	   EndIf
	   ;referee find a pin
	   If pJob(cyc)=1 
	    For v=1 To no_plays
	     If wX#(cyc)>wX#(v)-70 And wX#(cyc)<wX#(v)+70 And pY#(cyc)>pY#(v)-20 And pY#(cyc)<pY#(v)+20 And cyc<>v And pPinning(v)>0
	      pCounting(cyc)=v
	      If wX(cyc)<wX(v) Then pDir(cyc)=0 Else pDir(cyc)=1
	      pAnimTim(cyc)=0 : pAnim(cyc)=44 : pReady(cyc)=0
	     EndIf
	    Next
	   EndIf
	  EndIf
	 EndIf
	 
     ;translations	
	 pX#(cyc)=cam#+wX#(cyc)
	 pZ(1)=445
	 pZ(2)=pZ(1)+zedder2
	 pZ(1)=pZ(1)+zedder
	
	 ;HEALTH CHECKS
	 ;falldown
	 If pHP(cyc)=<0 And pDown(cyc)=0 And pAnim(cyc)<>24
	  pAnimTim(cyc)=0 : pAnim(cyc)=24 : pReady(cyc)=0
	 EndIf
	 ;breathing alterations
	 randy=Rnd(0,150)
	 If randy=0 Then pTBreathe(cyc)=Rnd(20,150)
	 If randy<20
	  If pBreathe(cyc)>pTBreathe(cyc) Then pBreathe(cyc)=pBreathe(cyc)-1
	  If pBreathe(cyc)<pTBreathe(cyc) Then pBreathe(cyc)=pBreathe(cyc)+1
	 EndIf
	 If pBreathe(cyc)<20 Then pBreathe(cyc)=20
	 If pBreathe(cyc)>150 Then pBreathe(cyc)=150
	
	 ;aaaaaaa ANIMATION FRAMES
	 ;ANIM check
	 pAnimTim(cyc)=pAnimTim(cyc)+1	
	 ;stood
	 If pAnim(cyc)=0 
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=pStandFrame(cyc)
	  If pLoopTim(cyc)>pBreathe(cyc) Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>pBreathe(cyc)/2 Then pFrame(cyc)=pStandFrame(cyc)+3
	 EndIf
	 ;running
	 If pAnim(cyc)=1
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=pRunFrame(cyc)
	  If pLoopTim(cyc)>32 Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>8 Then pFrame(cyc)=pRunFrame(cyc)+1
	  If pLoopTim(cyc)>16 Then pFrame(cyc)=pRunFrame(cyc)
	  If pLoopTim(cyc)>24 Then pFrame(cyc)=pRunFrame(cyc)+2
	 EndIf
	 ;punch
	 If pAnim(cyc)=10
	  pFrame(cyc)=PunchFrameA(pPunchStyle(cyc))
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=PunchFrameB(pPunchStyle(cyc))
	  ;connected?
	  If pAnimTim(cyc)>15 And pAnimTim(cyc)<30  
	   got1=0
	   For v=1 To no_plays
	    facing=0
	    If pDir(cyc)=0 And wX#(cyc)<wX#(v) Then facing=1
	    If pDir(cyc)=1 And wX#(cyc)>wX#(v) Then facing=1
	    If wX#(cyc)>wX#(v)-PunchRange(pPunchStyle(cyc)) And wX#(cyc)<wX#(v)+PunchRange(pPunchStyle(cyc)) And pY#(cyc)>pY#(v)-10 And pY#(cyc)<pY#(v)+10 And cyc<>v And pHurtReady(v)=1 And facing=1 And got1=0
	     got1=1
	     pAnimTim(v)=0 : pAnim(v)=20 : pReady(v)=0 : pHurtReady(v)=0
		 If pDir(cyc)=0 Then wX#(v)=wX#(v)+5 : pFallDir(v)=0 Else wX#(v)=wX#(v)-5 : pFallDir(v)=1
		 pHP(v)=pHP(v)-1
	    EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>35 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;kick
	 If pAnim(cyc)=11
	  pFrame(cyc)=KickFrameA(pKickStyle(cyc))
	  If pAnimTim(cyc)>20 Then pFrame(cyc)=KickFrameB(pKickStyle(cyc))
	  ;connected?
	  If pAnimTim(cyc)>20 And pAnimTim(cyc)<35
	   got1=0
	   For v=1 To no_plays
	    facing=0
	    If pDir(cyc)=0 And wX#(cyc)<wX#(v) Then facing=1
	    If pDir(cyc)=1 And wX#(cyc)>wX#(v) Then facing=1
	    If wX#(cyc)>wX#(v)-KickRange(pKickStyle(cyc)) And wX#(cyc)<wX#(v)+KickRange(pKickStyle(cyc)) And pY#(cyc)>pY#(v)-10 And pY#(cyc)<pY#(v)+10 And cyc<>v And pHurtReady(v)=1 And facing=1 And got1=0
	     got1=1
	     pAnimTim(v)=0 : pAnim(v)=21 : pReady(v)=0 : pHurtReady(v)=0
		 If pDir(cyc)=0 Then wX#(v)=wX#(v)+10 : pFallDir(v)=0 Else wX#(v)=wX#(v)-10 : pFallDir(v)=1
		 pHP(v)=pHP(v)-1
	    EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)>35 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;big attack
	 If pAnim(cyc)=12
	  pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)>10 
	   pFrame(cyc)=BigFrameA(pBigStyle(cyc))
	   If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+BigTravel#(pBigStyle(cyc)) Else wX#(cyc)=wX#(cyc)-BigTravel#(pBigStyle(cyc))
	  EndIf
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=BigFrameB(pBigStyle(cyc))
	  ;connected?
	  If pAnimTim(cyc)>25 And pAnimTim(cyc)<35 
	   For v=1 To no_plays
	    facing=0
	    If pDir(cyc)=0 And wX#(cyc)<wX#(v) Then facing=1
	    If pDir(cyc)=1 And wX#(cyc)>wX#(v) Then facing=1
	    If wX#(cyc)>wX#(v)-BigRange(pBigStyle(cyc)) And wX#(cyc)<wX#(v)+BigRange(pBigStyle(cyc)) And pY#(cyc)>pY#(v)-10 And pY#(cyc)<pY#(v)+10 And cyc<>v And pHurtReady(v)=1 And facing=1
	     pAnimTim(v)=0 : pAnim(v)=20 : pReady(v)=0 : pHurtReady(v)=0
		 If pDir(cyc)=0 Then wX#(v)=wX#(v)+15 : pFallDir(v)=0 Else wX#(v)=wX#(v)-15 : pFallDir(v)=1
		 pHP(v)=pHP(v)-3
	    EndIf
	   Next
	  EndIf
	  If pAnimTim(cyc)>40 
	   pFrame(cyc)=BigFrameA(pBigStyle(cyc))
	  EndIf
	  If pAnimTim(cyc)>50 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>60 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;hurt punch
	 If pAnim(cyc)=20
	  pFrame(cyc)=349
	  If pAnimTim(cyc)>6 Then pFrame(cyc)=pSellFrameA(cyc)
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>30 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;hurt kick
	 If pAnim(cyc)=21
	  pFrame(cyc)=349
	  If pAnimTim(cyc)>6 Then pFrame(cyc)=pSellFrameB(cyc)
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>30 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;cancel states due to hurt
	 If pAnim(cyc)=20 Or pAnim(cyc)=21
	  If pPinning(cyc)>0 
	   pPinning(cyc)=0
	   pAnimTim(pPinning(cyc))=0 : pAnim(pPinning(cyc))=43 : pReady(pPinning(cyc))=0
	   pKickoutFrame(pPinning(cyc))=Rnd(460,466)
	  EndIf
	 EndIf
	 ;fall
	 If pAnim(cyc)=24
	  pFrame(cyc)=350
	  randy=Rnd(0,200)
	  If randy=0 Then pBloody(cyc)=1
	  If pFallDir(cyc)=0 Then wX#(cyc)=wX#(cyc)+1 Else wX#(cyc)=wX#(cyc)-1
	  If pAnimTim(cyc)>10 Then pFrame(cyc)=360 
	  If pAnimTim(cyc)>20 Then pFrame(cyc)=370
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=25 : pReady(cyc)=0 : pDT(cyc)=Rnd(50,1000)
	 EndIf
	 ;dead
	 If pAnim(cyc)=25
	  pDown(cyc)=1
	  pLoopTim(cyc)=pLoopTim(cyc)+1
	  pFrame(cyc)=370
	  If pLoopTim(cyc)>60 Then pLoopTim(cyc)=0
	  If pLoopTim(cyc)>15 Then pFrame(cyc)=371
	  If pLoopTim(cyc)>30 Then pFrame(cyc)=370
	  If pLoopTim(cyc)>45 Then pFrame(cyc)=372
	  ;crawl
	  randy=Rnd(0,1)
	  If randy=0
	   If cLeft(cyc)=1 
	    If pDir(cyc)=0 Then wX#(cyc)=wX#(cyc)-0.3 Else wX#(cyc)=wX#(cyc)-0.1
	   EndIf
	   If cRight(cyc)=1 
	    If pDir(cyc)=1 Then wX#(cyc)=wX#(cyc)+0.3 Else wX#(cyc)=wX#(cyc)+0.1
	   EndIf
	   If cUp(cyc)=1 Then pY#(cyc)=pY#(cyc)-0.1 
	   If cDown(cyc)=1 Then pY#(cyc)=pY#(cyc)+0.1 
	  EndIf
	  ;getup
	  pDT(cyc)=pDT(cyc)-1
	  If pDT(cyc)=0 Then pDown(cyc)=0 : pAnimTim(cyc)=0 : pAnim(cyc)=26 : pHP(cyc)=Rnd(1,10) : pCrouchFrame(cyc)=Rnd(400,405)
	 EndIf
	 ;stand up
	 If pAnim(cyc)=26
	  pFrame(cyc)=370
	  If pAnimTim(cyc)>5 Then pFrame(cyc)=pCrouchFrame(cyc)
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=10
	  If pAnimTim(cyc)=>40 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;climb up into ring
	 If pAnim(cyc)=30
	  pFrame(cyc)=40 : pY#(cyc)=415 : pInside(cyc)=1
	  If pAnimTim(cyc)>10 Then pFrame(cyc)=41 : pY#(cyc)=395
	  If pAnimTim(cyc)>20 Then pFrame(cyc)=370 : pY#(cyc)=325
	  If pAnimTim(cyc)>30 Then pFrame(cyc)=372 : pY#(cyc)=315
	  If pAnimTim(cyc)>40 Then pFrame(cyc)=pCrouchFrame(cyc) : pY#(cyc)=310
	  If pAnimTim(cyc)>55 Then pFrame(cyc)=pStandFrame(cyc) : pY#(cyc)=310
	  If pAnimTim(cyc)=>60 Then pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=310
	 EndIf
	 ;climb down out of ring
	 If pAnim(cyc)=31
	  pFrame(cyc)=pCrouchFrame(cyc) : pY#(cyc)=310 : pInside(cyc)=0
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=372 : pY#(cyc)=315
	  If pAnimTim(cyc)>25 Then pFrame(cyc)=371 : pY#(cyc)=325
	  If pAnimTim(cyc)>35 Then pFrame(cyc)=41 : pY#(cyc)=395
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=40 : pY#(cyc)=415
	  If pAnimTim(cyc)=>55 Then pAnim(cyc)=0 : pReady(cyc)=1 : pY#(cyc)=415
	 EndIf
	 ;pinning
	 If pAnim(cyc)=40
	  pFrame(cyc)=pCrouchFrame(cyc)
	  If pAnimTim(cyc)>10 
	   pZ(cyc)=pZ(pPinning(cyc))+2
	   pFrame(cyc)=pPinFrame(cyc)
	   ;kickout occurs
	   randy=Rnd(0,100)
	   If randy=0 Or cBig(cyc)=1
	     pAnimTim(cyc)=0 : pAnim(cyc)=42 : pReady(cyc)=0
	     pAnimTim(pPinning(cyc))=0 : pAnim(pPinning(cyc))=43 : pReady(pPinning(cyc))=0
	     pKickoutFrame(pPinning(cyc))=Rnd(460,466)
	     pY(cyc)=pY(pPinning(cyc))-2
	   EndIf
	  EndIf
	 EndIf
	 ;pinned
	 If pAnim(cyc)=41
	  pFrame(cyc)=370
	  If pAnimTim(cyc)>10 
	   randy=Rnd(0,30)
	   If randy=0 Then pPinnedFrame(cyc)=Rnd(450,451)
	   pFrame(cyc)=pPinnedFrame(cyc)
	  EndIf
	 EndIf
	 ;lose pin
	 If pAnim(cyc)=42
	  pPinning(cyc)=0
	  pFrame(cyc)=pPinFrame(cyc)
	  If pAnimTim(cyc)>5 Then pFrame(cyc)=pCrouchFrame(cyc)
	  If pAnimTim(cyc)>35 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;kick out of pin
	 If pAnim(cyc)=43
	  pFrame(cyc)=pPinnedFrame(cyc)
	  If pAnimTim(cyc)>5 Then pFrame(cyc)=pKickoutFrame(cyc)
	  If pAnimTim(cyc)=>25 Then pAnim(cyc)=25 : pReady(cyc)=0
	 EndIf
	 ;referee count prepare
	 If pAnim(cyc)=44
	  pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)>6 Then pFrame(cyc)=490
	  If pAnimTim(cyc)>25 
	   pFrame(cyc)=491
	   If cPin(cyc)=1 Then pAnim(cyc)=45 : pAnimTim(cyc)=0
	   If cBig(cyc)=1 Or pPinning(pCounting(cyc))=0 Then pAnim(cyc)=46 : pAnimTim(cyc)=0
	  EndIf
	 EndIf
	 ;referee count
	 If pAnim(cyc)=45
	  pFrame(cyc)=491
	  If pAnimTim(cyc)>6 Then pFrame(cyc)=492
	  If pAnimTim(cyc)=7 Then pCount(cyc)=pCount(cyc)+1 : PlaySound sCount(pCount(cyc))
	  If pAnimTim(cyc)>25 
	   pAnim(cyc)=44 : pAnimTim(cyc)=26
	   If pCount(cyc)=3 Then pAnim(cyc)=47 : pAnimTim(cyc)=0
	  EndIf
	 EndIf
	 ;leave referee count
	 If pAnim(cyc)=46
	  pFrame(cyc)=490
	  pCounting(cyc)=0 : pCount(cyc)=0
	  If pAnimTim(cyc)>15 Then pFrame(cyc)=pCrouchFrame(cyc)
	  If pAnimTim(cyc)>35 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>45 Then pAnim(cyc)=0 : pReady(cyc)=1
	 EndIf
	 ;declare pin fall
	 If pAnim(cyc)=47
	  pFrame(cyc)=490
	  If pAnimTim(cyc)=15
	   pFallsFor(pCounting(cyc))=pFallsFor(pCounting(cyc))+1
	   pFallsAgainst(pPinning(pCounting(cyc)))=pFallsAgainst(pPinning(pCounting(cyc)))+1
	   pAnimTim(pCounting(cyc))=0 : pAnim(pCounting(cyc))=42 : pReady(pCounting(cyc))=0
	   pAnimTim(pPinning(pCounting(cyc)))=0 : pAnim(pPinning(pCounting(cyc)))=43 : pReady(pPinning(pCounting(cyc)))=0
	   pKickoutFrame(pPinning(pCounting(cyc)))=Rnd(460,466) : pDT(pPinning(pCounting(cyc)))=Rnd(100,300)
	   pY(pCounting(cyc))=pY(pPinning(pCounting(cyc)))-2
	  EndIf
	  If pAnimTim(cyc)>10 Then pFrame(cyc)=495
	  If pAnimTim(cyc)>45 Then pFrame(cyc)=496
	  If pAnimTim(cyc)>85 Then pFrame(cyc)=pStandFrame(cyc)
	  If pAnimTim(cyc)=>95 Then pAnim(cyc)=0 : pReady(cyc)=1 : pCounting(cyc)=0 : pCount(cyc)=0
	 EndIf
	
	 ;CONSTRUCT FRAME
	 pFrame(cyc)=framer(cyc)
	 ;talk
	 If fTalk(pFrame(cyc))=1
	  randy=Rnd(0,45)
	  If randy=0 Then pTalkHead(cyc)=Rnd(0,2)
	  If randy=1 Then pTalkHead(cyc)=0
	  fHeadF(pFrame(cyc))=pTalkHead(cyc)
	 EndIf
	 If pDir(cyc)=0
	  pHeadF(cyc)=fHeadF(pFrame(cyc))
	  pHeadX#(cyc)=pX#(cyc) + fHeadX#(pFrame(cyc))
	  pHeadY#(cyc)=pY#(cyc) + fHeadY#(pFrame(cyc))
	  pHeadZ(cyc)=pZ(cyc) + fHeadZ(pFrame(cyc))
	  pBodyF(cyc)=fBodyF(pFrame(cyc))
	  pBodyX#(cyc)=pX#(cyc) + fBodyX#(pFrame(cyc))
	  pBodyY#(cyc)=pY#(cyc) + fBodyY#(pFrame(cyc))
	  pBodyZ(cyc)=pZ(cyc) + fBodyZ(pFrame(cyc))
	  pLegsF(cyc)=fLegsF(pFrame(cyc))
	  pLegsX#(cyc)=pX#(cyc) + fLegsX#(pFrame(cyc))
	  pLegsY#(cyc)=pY#(cyc) + fLegsY#(pFrame(cyc))
	  pLegsZ(cyc)=pZ(cyc) + fLegsZ(pFrame(cyc))
	 Else
	  pHeadF(cyc)=fHeadF(pFrame(cyc))
	  pHeadX#(cyc)=pX#(cyc) - fHeadX#(pFrame(cyc))
	  pHeadY#(cyc)=pY#(cyc) + fHeadY#(pFrame(cyc))
	  pHeadZ(cyc)=pZ(cyc) + fHeadZ(pFrame(cyc))
	  pBodyF(cyc)=fBodyF(pFrame(cyc)) 
	  pBodyX#(cyc)=pX#(cyc) - fBodyX#(pFrame(cyc))
	  pBodyY#(cyc)=pY#(cyc) + fBodyY#(pFrame(cyc))
	  pBodyZ(cyc)=pZ(cyc) + fBodyZ(pFrame(cyc))
	  pLegsF(cyc)=fLegsF(pFrame(cyc)) 
	  pLegsX#(cyc)=pX#(cyc) - fLegsX#(pFrame(cyc))
	  pLegsY#(cyc)=pY#(cyc) + fLegsY#(pFrame(cyc))
	  pLegsZ(cyc)=pZ(cyc) + fLegsZ(pFrame(cyc))
	 EndIf
	 ;blood flip
	 If pBloody(cyc)=1 Then pHeadF(cyc)=pHeadF(cyc)+BloodFlip
	;ccccccccccccccccccccccccccccccccccccccc
	Next
		
  Next
  ;fffff END OF FRAME RATING ffffffffffffffffffffffffffffffffffffffffff

  ;DISPLAY
  TileBlock gGround,cam#-400,180
  DrawImage gCrowd,cam#+crowdx,175+crowdy 
  DrawImage gRing,cam#,325 
  Color 0,255,0
  Line cam#+350,0,cam#+350,600 
  Line cam#+0,500,cam#+800,500 
  For plane=0 To 600
   For cyc=1 To no_plays
    If plane=pHeadZ(cyc) And pDir(cyc)=0 Then DrawImage pHead(cyc),pHeadX#(cyc),pHeadY#(cyc),pHeadF(cyc)
    If plane=pBodyZ(cyc) And pDir(cyc)=0 Then DrawImage pBody(cyc),pBodyX#(cyc),pBodyY#(cyc),pBodyF(cyc)
    If plane=pLegsZ(cyc) And pDir(cyc)=0 Then DrawImage pLegs(cyc),pLegsX#(cyc),pLegsY#(cyc),pLegsF(cyc)
    If plane=pHeadZ(cyc) And pDir(cyc)=1 Then DrawImage pHeadFlip(cyc),pHeadX#(cyc),pHeadY#(cyc),pHeadF(cyc)
    If plane=pBodyZ(cyc) And pDir(cyc)=1 Then DrawImage pBodyFlip(cyc),pBodyX#(cyc),pBodyY#(cyc),pBodyF(cyc)
    If plane=pLegsZ(cyc) And pDir(cyc)=1 Then DrawImage pLegsFlip(cyc),pLegsX#(cyc),pLegsY#(cyc),pLegsF(cyc)
   Next
   If plane=100 Then DrawImage gApron,cam#-2,421
   If plane=400 Then DrawImage gRopes,cam#-1,340
  Next
  Color 0,155,0
  Line cam#+345,445,cam#+355,445
	
  ;TEXT
  ;Color 15,15,15
  ;Rect 0,0,100,400,1 
  SetFont font1
  Color 255,255,255
  Text 10,50,"pFrame: "+pFrame(1)
  Text 10,70,"wX: "+Int((wX#(1)-350))
  Text 10,85,"pY: "+Int((pY#(1)-445))
  Text 10,100,"Z: "+zedder
  Text 10,120,"Dir: "+pDir(1)
  Text 700,50,"pFrame: "+pFrame(2) 
  Text 700,70,"wX: "+Int((wX#(2)-350))
  Text 700,85,"pY: "+Int((pY#(2)-445))
  Text 700,100,"Z: "+zedder2
  Text 700,120,"Dir: "+pDir(2)

  Text 10,200,"wX: "+wX#(1)
  Text 10,215,"pY: "+pY#(1)
	
  Flip	

  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf

 Wend
 Titles()
End Function

End