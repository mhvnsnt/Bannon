Graphics 1024,768,16,1
SetBuffer BackBuffer()
AutoMidHandle True

;vvvvvvvv VARS vvvvvvvvv
Global frate=60,timer,go,gotim
Const HeadFlip=52,BodyFlip=98,LegsFlip=45,BloodFlip=26

;Fonts
Global font1=LoadFont("helvetica",15,1,0,0)
Global font2=LoadFont("helvetica",25,1,0,0)
Global font3=LoadFont("helvetica",40,1,0,0)

;GRAPHICS ggggggggggg
Global gBG=LoadImage("arena/bg01.png")
Global gGround=LoadImage("arena/ground01.bmp")
Global gCrowd=LoadImage("arena/crowd01.png")
MaskImage gCrowd,255,0,255
Global gRing=LoadImage("arena/ring00.png")
MaskImage gRing,255,0,255
Global cam=400
Global gRopes=LoadImage("arena/ropes.png")
MaskImage gRopes,255,0,255

;PLAYER ARRAYS
Dim pX(4)
Dim pY(4)
Dim pZ(4)
Dim pFrame(4)
Dim pHead(4)
Dim pHeadF(4)
Dim pHeadX(4)
Dim pHeadY(4)
Dim pHeadZ(4)
Dim pBody(4)
Dim pBodyF(4)
Dim pBodyX(4)
Dim pBodyY(4)
Dim pBodyZ(4)
Dim pLegs(4)
Dim pLegsF(4)
Dim pLegsX(4)
Dim pLegsY(4)
Dim pLegsZ(4)

;PLAYER DATA
pX(1)=400
pY(1)=445
pZ(1)=445
pHead(1)=LoadAnimImage("framer/head01.bmp",30,30,0,HeadFlip)
MaskImage pHead(1),255,0,255
pHeadX(1)=400 : pHeadY(1)=402 : pHeadZ(1)=446 : pHeadF(1)=0
pBody(1)=LoadAnimImage("framer/body01.bmp",105,65,0,BodyFlip)
MaskImage pBody(1),255,0,255
pBodyX(1)=400 : pBodyY(1)=408 : pBodyZ(1)=445 : pBodyF(1)=0
pLegs(1)=LoadAnimImage("framer/legs01.bmp",130,70,0,LegsFlip)
MaskImage pLegs(1),255,0,255
pLegsX(1)=400 : pLegsY(1)=475 : pLegsZ(1)=444 : pLegsF(1)=0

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
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then End
	 If KeyDown(28) Then go=1
	EndIf
		
  Next
  ;fffff END OF FRAME RATING ffffffffffffffffffffffffffffffffffffffffff 

  ;TEXT
  SetFont font1
  Color 255,240,0
  Text 400,300,"Federation Online",1,1  
	
  Flip	

 Wend
 Main()
End Function

;////////// MAIN ///////////////////////////////////////////////////
Function Main()
 timer=CreateTimer(frate)
 testx=400 : testy=300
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
	
	If KeyDown(12) Then cam=cam+5
	If KeyDown(13) Then cam=cam-5
	If cam<0 Then cam=0
	If cam>800 Then cam=800
	
	;limb testers
	;head
	If KeyDown(17) Then pHeadY(1)=pHeadY(1)-1
	If KeyDown(31) Then pHeadY(1)=pHeadY(1)+1
	If KeyDown(30) Then pHeadX(1)=pHeadX(1)-1
	If KeyDown(32) Then pHeadX(1)=pHeadX(1)+1
	If KeyDown(16) And keytim=0 Then pHeadZ(1)=pHeadZ(1)-1 : keytim=10
	If KeyDown(18) And keytim=0 Then pHeadZ(1)=pHeadZ(1)+1 : keytim=10
	If KeyDown(44) And keytim=0 Then pHeadF(1)=pHeadF(1)-1 : keytim=10
	If KeyDown(46) And keytim=0 Then pHeadF(1)=pHeadF(1)+1 : keytim=10
	;body
	If KeyDown(20) Then pBodyY(1)=pBodyY(1)-1
	If KeyDown(34) Then pBodyY(1)=pBodyY(1)+1
	If KeyDown(33) Then pBodyX(1)=pBodyX(1)-1
	If KeyDown(35) Then pBodyX(1)=pBodyX(1)+1
	If KeyDown(19) And keytim=0 Then pBodyZ(1)=pBodyZ(1)-1 : keytim=10
	If KeyDown(21) And keytim=0 Then pBodyZ(1)=pBodyZ(1)+1 : keytim=10
	If KeyDown(47) And keytim=0 Then pBodyF(1)=pBodyF(1)-1 : keytim=10
	If KeyDown(49) And keytim=0 Then pBodyF(1)=pBodyF(1)+1 : keytim=10
	;legs
	If KeyDown(23) Then pLegsY(1)=pLegsY(1)-1
	If KeyDown(37) Then pLegsY(1)=pLegsY(1)+1
	If KeyDown(36) Then pLegsX(1)=pLegsX(1)-1
	If KeyDown(38) Then pLegsX(1)=pLegsX(1)+1
	If KeyDown(22) And keytim=0 Then pLegsZ(1)=pLegsZ(1)-1 : keytim=10
	If KeyDown(24) And keytim=0 Then pLegsZ(1)=pLegsZ(1)+1 : keytim=10
	If KeyDown(50) And keytim=0 Then pLegsF(1)=pLegsF(1)-1 : keytim=10
	If KeyDown(52) And keytim=0 Then pLegsF(1)=pLegsF(1)+1 : keytim=10
	
	;tester
	If KeyDown(200) Then testy=testy-1
	If KeyDown(208) Then testy=testy+1
	If KeyDown(203) Then testx=testx-1
	If KeyDown(205) Then testx=testx+1
		
  Next
  ;fffff END OF FRAME RATING ffffffffffffffffffffffffffffffffffffffffff
  ;locks
  If pHeadF(1)<0 Then pHeadF(1)=0
  If pHeadF(1)>51 Then pHeadF(1)=51
  If pBodyF(1)<0 Then pBodyF(1)=0
  If pBodyF(1)>97 Then pBodyF(1)=97
  If pLegsF(1)<0 Then pLegsF(1)=0
  If pLegsF(1)>44 Then pLegsF(1)=44

  ;DISPLAY
  TileImage gGround
  DrawImage gBG,cam,100
  DrawImage gCrowd,cam,180 
  DrawImage gRing,cam,325 
  Color 0,255,0
  Line 400,0,400,600 
  Line 0,500,800,500
 
  For plane=0 To 600
   If plane=pHeadZ(1) Then DrawImage pHead(1),pHeadX(1),pHeadY(1),pHeadF(1)
   If plane=pBodyZ(1) Then DrawImage pBody(1),pBodyX(1),pBodyY(1),pBodyF(1)
   If plane=pLegsZ(1) Then DrawImage pLegs(1),pLegsX(1),pLegsY(1),pLegsF(1)
   If plane=310 Then DrawImage gRopes,cam-3,338
  Next

  Color 0,155,0
  Line 395,pY(1),405,pY(1) 

	
  ;TEXT
  Color 15,15,15
  Rect 0,0,100,400,1 
  SetFont font1
  Color 255,255,255
  Text 10,10,"TestX: "+testx 
  Text 10,20,"TestY: "+testy
  Text 10,40,"pFrame: "+pFrame(1) 
  Text 10,50,"pX: "+pX(1) 
  Text 10,60,"pY: "+pY(1)
  Text 10,70,"pZ: "+pZ(1)
  Text 10,90,"HeadF: "+pHeadF(1) 
  Text 10,100,"HeadX: "+(pHeadX(1)-pX(1)) 
  Text 10,110,"HeadY: "+(pHeadY(1)-pY(1)) 
  Text 10,120,"HeadZ: "+(pHeadZ(1)-pZ(1)) 
  Text 10,140,"BodyF: "+pBodyF(1) 
  Text 10,150,"BodyX: "+(pBodyX(1)-pX(1))  
  Text 10,160,"BodyY: "+(pBodyY(1)-pY(1)) 
  Text 10,170,"BodyZ: "+(pBodyZ(1)-pZ(1))
  Text 10,190,"LegsF: "+pLegsF(1) 
  Text 10,200,"LegsX: "+(pLegsX(1)-pX(1))  
  Text 10,210,"LegsY: "+(pLegsY(1)-pY(1)) 
  Text 10,220,"LegsZ: "+(pLegsZ(1)-pZ(1))
	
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