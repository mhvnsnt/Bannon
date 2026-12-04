;////////////////////// FEDERATION BOOKER - EDITING SCREENS /////////////////////////////

;////////// 2. FED SELECTION ////////////////
;TASKING (1=for preview,2=for editing,3=for buying,4=for selling to,5=for home leaders,6=for title history,7=for business)
Function SelectFed(task)
 timer=CreateTimer(frate)
 If task=1
  no_feddies=6 : skipper=3
  fedBox(1)=2 : fedBoxX(1)=200 : fedBoxY(1)=300
  fedBox(2)=3 : fedBoxX(2)=400 : fedBoxY(2)=300
  fedBox(3)=4 : fedBoxX(3)=600 : fedBoxY(3)=300
  fedBox(4)=5 : fedBoxX(4)=200 : fedBoxY(4)=450
  fedBox(5)=6 : fedBoxX(5)=400 : fedBoxY(5)=450
  fedBox(6)=0 : fedBoxX(6)=600 : fedBoxY(6)=450
 EndIf
 If task=2 Or task=>5
  no_feddies=7 : skipper=4
  fedBox(1)=1 : fedBoxX(1)=100 : fedBoxY(1)=300
  fedBox(2)=2 : fedBoxX(2)=300 : fedBoxY(2)=300
  fedBox(3)=3 : fedBoxX(3)=500 : fedBoxY(3)=300
  fedBox(4)=4 : fedBoxX(4)=700 : fedBoxY(4)=300
  fedBox(5)=5 : fedBoxX(5)=200 : fedBoxY(5)=450
  fedBox(6)=6 : fedBoxX(6)=400 : fedBoxY(6)=450
  fedBox(7)=0 : fedBoxX(7)=600 : fedBoxY(7)=450
 EndIf
 If task=3 Or task=4
  no_feddies=5 : skipper=3
  fedBox(1)=2 : fedBoxX(1)=200 : fedBoxY(1)=300
  fedBox(2)=3 : fedBoxX(2)=400 : fedBoxY(2)=300
  fedBox(3)=4 : fedBoxX(3)=600 : fedBoxY(3)=300
  fedBox(4)=5 : fedBoxX(4)=300 : fedBoxY(4)=450
  fedBox(5)=6 : fedBoxX(5)=500 : fedBoxY(5)=450
 EndIf
 go=0 : gotim=0 : foc=1
 While go=0
  ;fff FRAME RATE LOOP ffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 And keytim=0
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) Then go=1
	EndIf
	
	;configure
	If keytim=0 And gotim>20
	 If KeyDown(203) Or JoyXDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(205) Or JoyXDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-skipper : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+skipper : keytim=10 : PlaySound sMenuBrowse
	 If foc<1 Then foc=1
	 If foc>no_feddies Then foc=no_feddies
	 ;editor fiddles
	 If task=2
	  If KeyDown(16) Then fedMoney(fedBox(foc))=fedMoney(fedBox(foc))-10000 : keytim=6 : PlaySound sMenuSelect
	  If KeyDown(17) Then fedMoney(fedBox(foc))=fedMoney(fedBox(foc))+10000 : keytim=6 : PlaySound sMenuSelect
	  If KeyDown(30) Then fedPop(fedBox(foc))=fedPop(fedBox(foc))-1 : keytim=10 : PlaySound sMenuSelect
	  If KeyDown(31) Then fedPop(fedBox(foc))=fedPop(fedBox(foc))+1 : keytim=10 : PlaySound sMenuSelect
	  If KeyDown(44) Then fedRep(fedBox(foc))=fedRep(fedBox(foc))-1 : keytim=10 : PlaySound sMenuSelect
	  If KeyDown(45) Then fedRep(fedBox(foc))=fedRep(fedBox(foc))+1 : keytim=10 : PlaySound sMenuSelect
	  ;reset contracts and salaries
	  If KeyDown(29) And KeyDown(46)
	   PlaySound sTrash : keytim=10
	   For count=1 To fedSize(fedBox(foc))
	    guy=fedRoster(fedBox(foc),count)
	    charSalary(guy)=GetValue(guy)*GetValue(guy)
	    If charFed(guy)=5 Then charSalary(guy)=charSalary(guy)/2
        If charFed(guy)=6 Then charSalary(guy)=charSalary(guy)*2
        charSalary(guy)=RoundOff(charSalary(guy),10)
        If charFed(guy)=5 Or charFed(guy)=6 Then charContract(guy)=0 Else charContract(guy)=Rnd(4,30)
        If charFed(guy)=5 Then charPop(guy)=Rnd(20,40)
       Next
       SaveAllChars()
      EndIf  
      If KeyDown(50) And keytim=0 Then fedMoney(fedBox(foc))=1000000    
	 EndIf
	EndIf 
	If fedPop(fedBox(foc))<1 Then fedPop(fedBox(foc))=1
	If fedPop(fedBox(foc))>99 Then fedPop(fedBox(foc))=99
	If fedRep(fedBox(foc))<1 Then fedRep(fedBox(foc))=1
	If fedRep(fedBox(foc))>99 Then fedRep(fedBox(foc))=99
		
  Next
  ;fffff END OF FRAME RATING ffffffffff 

  ;enter name
  If KeyDown(14) And keytim=0 And gotim>10
	Locate 100,170
	Color 255,230,0
	fedName$(fedBox(foc))=Input$("Enter the LONG name of this promotion: ")
	gotim=-50 : keytim=100
  EndIf
  If KeyDown(211) And keytim=0 And gotim>10
	Locate 100,170
	Color 255,230,0
	fedShort$(fedBox(foc))=Input$("Enter the SHORT name of this promotion: ")
	gotim=-50 : keytim=100
  EndIf

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  DrawFedStats(fedBox(foc))
  ;BOXES
  For box=1 To no_feddies
    x=fedBoxX(box) : y=fedBoxY(box) 
    DrawImage fedLogo(fedBox(box)),x,y-60
    If foc=box Then Color 155,0,0 Else Color 100,0,0
    Rect x-90,y-8,190,17,1
    If foc=box Then Color 255,0,0 Else Color 150,0,0
    Rect x-90,y-8,190,17,0
    SetFont font1
    If foc=box Then Color 255,150,0 Else Color 155,155,155
    If task<>2 Then Text x,y,fedName$(fedBox(box)),1,1
    If task=2 Then Text x,y,fedName$(fedBox(box))+" ("+fedShort(fedBox(box))+")",1,1
    ;mouse hotspot
    If MouseX()=>fedBoxX(box)-90 And MouseX()<fedBoxX(box)+90 And MouseY()=>fedBoxY(box)-100 And MouseY()<fedBoxY(box)+8 Then foc=box
    ;sell subject
    If task=4 And foc=box
     DrawImage gLegs,x-90,y+6,charLegs1(negChar)-1
     DrawImage gBodies,x-89,y-50,charBody1(negChar)-1
     DrawImage gHeads,x-91,y-55,charHead1(negChar)-1
    EndIf
  Next
  ;inst
  SetFont font1
  Color 100,100,100
  If task<>2 And task<>5 And task<>6 And task<>7 Then Text 400,580,"ENTER=Proceed to roster, ESC=Exit",1,1 
  If task=2 Then Text 400,570,"Q/W=Edit bank, A/S=Edit popularity, Z/X=Edit reputation, BACKSPACE=Change long name",1,1
  If task=2 Then Text 400,585,"DEL=Change short name, ENTER=Edit roster, ESC=Exit",1,1 
  If task=5 Then Text 400,580,"ENTER=View federation leaders, ESC=Exit",1,1 
  If task=6 Then Text 400,580,"ENTER=View title history, ESC=Exit",1,1 
  If task=7 Then Text 400,580,"ENTER=View business history, ESC=Exit",1,1 
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
 ;preview 
 If go=-1 And task=1 Then screen=38 : editing=0
 If go=1 And task=1 Then fed=fedBox(foc) : screen=18 : editing=0
 ;edit
 If go=-1 And task=2 Then fed=fedBox(foc) : screen=1 : editing=1
 If go=1 And task=2 Then fed=fedBox(foc) : screen=15 : editing=1
 ;buy sbuject
 If go=-1 And task=3 Then fed=fedBox(foc) : screen=38
 If go=1 And task=3 Then fed=fedBox(foc) : screen=26
 ;sell subject
 If go=-1 And task=4 Then fed=1 : screen=36
 If go=1 And task=4 Then fed=fedBox(foc) : screen=34
 ;local leaders
 If go=-1 And task=5 Then fed=1 : screen=38
 If go=1 And task=5 Then fed=fedBox(foc) : screen=46
 ;histories
 If go=-1 And task=6 Then fed=1 : screen=38
 If go=1 And task=6 Then fed=fedBox(foc) : screen=48
 ;histories
 If go=-1 And task=7 Then fed=1 : screen=38
 If go=1 And task=7 Then fed=fedBox(foc) : screen=50
End Function

;////////// 14. DATA COPY ////////////////
Function CreateCopy()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 go=0 : gotiocc=0 : foc=1
 While go=0
  ;fff FRAME RATE LOOP ffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or KeyDown(57) Or JoyDown(1) Or JoyDown(2) Or MouseClick(1) Then go=1
	EndIf
	
	;configure
	If keytim=0 And gotim>20
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10
	 If foc<1 Then foc=5
	 If foc>5 Then foc=1
	EndIf ;if keytim=0
		
  Next
  ;fffff END OF FRAME RATING ffffffffff 

  ;DISPLAY
  TileImage gFedTile
  DrawImage fedLogo(fed),400,120
  DrawImage gLegs,150,322,charLegs1(copysource)-1
  DrawImage gBodies,151,265,charBody1(copysource)-1
  DrawImage gHeads,149,260,charHead1(copysource)-1
  DrawImage gLegs,650,322,charLegs1(copytarget)-1
  DrawImage gBodies,651,265,charBody1(copytarget)-1
  DrawImage gHeads,649,260,charHead1(copytarget)-1
  ;box 1
  Color 50,50,50
  Rect 200,293,100,15,1 
  Color 100,100,100
  Rect 200,293,100,15,0
  SetFont font1
  Color 155,155,155
  Text 250,300,charName$(copysource),1,1
  ;box 2
  Color 50,50,50
  Rect 500,293,100,15,1 
  Color 100,100,100
  Rect 500,293,100,15,0
  SetFont font1
  Color 155,155,155
  Text 550,300,charName$(copytarget),1,1
  ;BOXES
  y=325
  For box=1 To 5
   x=400
   If optMouse=1 And MouseX()=>310 And MouseX()<490 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If foc=box Then Color 155,0,0 Else Color 100,0,0
   Rect x-90,y-8,190,17,1
   If foc=box Then Color 255,0,0 Else Color 150,0,0
   Rect x-90,y-8,190,17,0
   y=y+25
  Next
  ;inst
  SetFont font1
  If foc=1 Then Color 255,150,0 Else Color 155,155,155
  Text 400,325,"Copy everything",1,1
  If foc=2 Then Color 255,150,0 Else Color 155,155,155
  Text 400,350,"Just copy the Profile",1,1
  If foc=3 Then Color 255,150,0 Else Color 155,155,155
  Text 400,375,"Just copy the Style",1,1
  If foc=4 Then Color 255,150,0 Else Color 155,155,155
  Text 400,400,"Just copy the Move Set",1,1
  If foc=5 Then Color 255,150,0 Else Color 155,155,155
  Text 400,425,"Forget it",1,1
  ;arrows
  If foc<5 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
  Text 400,300,"> > > > > > > > > > > > >",1,1
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select option, ENTER/BUTTON1=Proceed, ESC=Exit",1,1
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 If go=-1 Then screen=15 : PlaySound sMenuBack
 If go=1
  If foc<4 Then PlaySound sMic Else PlaySound sMenuBack
  If foc=1 Or foc=2
         charName$(copytarget)=charName$(copysource)
         charHead1(copytarget)=charHead1(copysource)
         charBody1(copytarget)=charBody1(copysource)
         charLegs1(copytarget)=charLegs1(copysource)
         charHead2(copytarget)=charHead2(copysource)
         charBody2(copytarget)=charBody2(copysource)
         charLegs2(copytarget)=charLegs2(copysource)
         charHead3(copytarget)=charHead3(copysource)
         charBody3(copytarget)=charBody3(copysource)
         charLegs3(copytarget)=charLegs3(copysource)
         charPop(copytarget)=charPop(copysource)
         charEnd(copytarget)=charEnd(copysource)
         charStr(copytarget)=charStr(copysource)
         charSkl(copytarget)=charSkl(copysource)
         charAgl(copytarget)=charAgl(copysource)
         charFriend(copytarget)=charFriend(copysource)
         charEnemy(copytarget)=charEnemy(copysource)
         charManager(copytarget)=charManager(copysource)
         charTheme(copytarget)=charTheme(copysource)
         charPitch(copytarget)=charPitch(copysource)
         charTough(copytarget)=charTough(copysource)
 		 charCharm(copytarget)=charCharm(copysource)
  		 charHap(copytarget)=charHap(copysource)
  		 charAtt(copytarget)=charAtt(copysource)
  		 charSalary(copytarget)=charSalary(copysource)
  		 charAge(copytarget)=charAge(copysource)
  		 charContract(copytarget)=charContract(copysource)
  		 charHealth(copytarget)=charHealth(copysource)
  		 charInjury(copytarget)=charInjury(copysource)
  		 charVacant(copytarget)=charVacant(copysource)
  		 charTrain(copytarget)=charTrain(copysource)
  		 charRealFriend(copytarget)=charRealFriend(copysource)
  		 charRealEnemy(copytarget)=charRealEnemy(copysource)
   		 charLight(copytarget)=charLight(copysource)
         EndIf
         If foc=1 Or foc=3
         charHeel(copytarget)=charHeel(copysource)
         charRunStyle(copytarget)=charRunStyle(copysource)
         charStandStyle(copytarget)=charStandStyle(copysource)
         charSpecialRun(copytarget)=charSpecialRun(copysource)
         charSpecialStand(copytarget)=charSpecialStand(copysource)
         charBeltStyle(copytarget)=charBeltStyle(copysource)
         charWeapon(copytarget)=charWeapon(copysource)
         charPunchStyle(copytarget)=charPunchStyle(copysource)
         charKickStyle(copytarget)=charKickStyle(copysource)
         charBigStyle(copytarget)=charBigStyle(copysource)
         charStompStyle(copytarget)=charStompStyle(copysource)
         charCrushStyle(copytarget)=charCrushStyle(copysource)
         charFlyStyle(copytarget)=charFlyStyle(copysource)
         charSplashStyle(copytarget)=charSplashStyle(copysource)
         charSellFrameA(copytarget)=charSellFrameA(copysource)
         charSellFrameB(copytarget)=charSellFrameB(copysource)
         charPinStyle(copytarget)=charPinStyle(copysource)
         charTaunt1(copytarget)=charTaunt1(copysource)
         charTaunt2(copytarget)=charTaunt2(copysource)
         charTaunt3(copytarget)=charTaunt3(copysource)
         charTaunt4(copytarget)=charTaunt4(copysource)
         charTaunt5(copytarget)=charTaunt5(copysource)
         charTauntX(copytarget)=charTauntX(copysource)
         EndIf
         If foc=1 Or foc=3 Or foc=4
         charMovSpec(copytarget)=charMovSpec(copysource)
         charMovA(copytarget)=charMovA(copysource)
         charMovAUp(copytarget)=charMovAUp(copysource)
         charMovADown(copytarget)=charMovADown(copysource)
         charMovALeft(copytarget)=charMovALeft(copysource)
         charMovARight(copytarget)=charMovARight(copysource)
         charMovB(copytarget)=charMovB(copysource)
         charMovBUp(copytarget)=charMovBUp(copysource)
         charMovBDown(copytarget)=charMovBDown(copysource)
         charMovBLeft(copytarget)=charMovBLeft(copysource)
         charMovBRight(copytarget)=charMovBRight(copysource)
         charMovC(copytarget)=charMovC(copysource)
         charMovCUp(copytarget)=charMovCUp(copysource)
         charMovCDown(copytarget)=charMovCDown(copysource)
         charMovCLeft(copytarget)=charMovCLeft(copysource)
         charMovCRight(copytarget)=charMovCRight(copysource)
         charSubAHead(copytarget)=charSubAHead(copysource)
         charSubBHead(copytarget)=charSubBHead(copysource)
         charSubCHead(copytarget)=charSubCHead(copysource)
         charSubALegs(copytarget)=charSubALegs(copysource)
         charSubBLegs(copytarget)=charSubBLegs(copysource)
         charSubCLegs(copytarget)=charSubCLegs(copysource) 
         EndIf
         saver=copytarget : SaveChar()
         copysource=0 : copytarget=0
  screen=15
 EndIf
End Function

;////////// 22. ADJUST GIMMICK /////////////////////
Function CreateGimmick()
  tempName$=charName$(saver)
  tempHead1=charHead1(saver)
  tempBody1=charBody1(saver)
  tempLegs1=charLegs1(saver)
  tempHead2=charHead2(saver)
  tempBody2=charBody2(saver)
  tempLegs2=charLegs2(saver)
  tempHead3=charHead3(saver)
  tempBody3=charBody3(saver)
  tempLegs3=charLegs3(saver)
  tempHeel=charHeel(saver)
  tempFriend=0
  tempEnemy=0
  tempManager=0
  For count=1 To fedSize(fed)
   If fedRoster(fed,count)=charFriend(saver) Then tempFriend=count
   If fedRoster(fed,count)=charEnemy(saver) Then tempEnemy=count
   If fedRoster(fed,count)=charManager(saver) Then tempManager=count
  Next
  tempTheme=charTheme(saver)
  PlayTheme()
  tempPitch=charPitch(saver)
  tempLight=charLight(saver)
 ;;;;;;;;
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1
 While go=0
  ;fffffffffffffffff FRAME RATE LOOP ffffffffffffffffffffffffffffffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
    ClsColor 60,0,0
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 And keytim=0
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If foc=18 Or foc=19 Then go=1
	 EndIf
	EndIf
	
	If keytim=0 And gotim>20
	 If KeyDown(keyProceed) Or JoyDown(1)
	  If foc<>18 And foc<>1 And foc<>19 Then foc=18 : keytim=10 : PlaySound sMenuBrowse 
	 EndIf
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If charStandStyle(saver)>0
	  If foc<1 Then foc=19
	  If foc>19 Then foc=1
	 Else
	  If foc<1 Then foc=18
	  If foc>18 Then foc=1
	 EndIf
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(2)
	  PlaySound sMenuSelect
	  If foc=2 And fedProd(1,6)=prodTime(6) Then tempHead1=tempHead1-1 : keytim=8
	  If foc=3 Then tempBody1=tempBody1-1 : keytim=8
	  If foc=4 Then tempLegs1=tempLegs1-1 : keytim=8
	  If foc=5 And fedProd(1,6)=prodTime(6) Then tempHead2=tempHead2-1 : keytim=8
	  If foc=6 Then tempBody2=tempBody2-1 : keytim=8
	  If foc=7 Then tempLegs2=tempLegs2-1 : keytim=8
	  If foc=8 And fedProd(1,6)=prodTime(6) Then tempHead3=tempHead3-1 : keytim=8
	  If foc=9 Then tempBody3=tempBody3-1 : keytim=8
	  If foc=10 Then tempLegs3=tempLegs3-1 : keytim=8
	  If foc=11 Then tempHeel=tempHeel-1 : keytim=10
 	  If foc=12 Then tempFriend=tempFriend-1 : keytim=8
 	  If foc=13 Then tempEnemy=tempEnemy-1 : keytim=8
      If foc=14 Then tempManager=tempManager-1 : keytim=8
      If foc=15 And fedProd(1,8)=prodTime(8) Then tempTheme=tempTheme-1 : keytim=10 : PlayTheme()
 	  If foc=16 Then tempPitch=tempPitch-100 : keytim=5
      If foc=17 Then tempLight=tempLight-1 : keytim=10
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 Or MouseClick(1)
	  PlaySound sMenuSelect
	  If foc=2 And fedProd(1,6)=prodTime(6) Then tempHead1=tempHead1+1 : keytim=8
	  If foc=3 Then tempBody1=tempBody1+1 : keytim=8
	  If foc=4 Then tempLegs1=tempLegs1+1 : keytim=8
	  If foc=5 And fedProd(1,6)=prodTime(6) Then tempHead2=tempHead2+1 : keytim=8
	  If foc=6 Then tempBody2=tempBody2+1 : keytim=8
	  If foc=7 Then tempLegs2=tempLegs2+1 : keytim=8
	  If foc=8 And fedProd(1,6)=prodTime(6) Then tempHead3=tempHead3+1 : keytim=8
	  If foc=9 Then tempBody3=tempBody3+1 : keytim=8
	  If foc=10 Then tempLegs3=tempLegs3+1 : keytim=8
	  If foc=11 Then tempHeel=tempHeel+1 : keytim=10
 	  If foc=12 Then tempFriend=tempFriend+1 : keytim=8
 	  If foc=13 Then tempEnemy=tempEnemy+1 : keytim=8
      If foc=14 Then tempManager=tempManager+1 : keytim=8
      If foc=15 And fedProd(1,8)=prodTime(8) Then tempTheme=tempTheme+1 : keytim=10 : PlayTheme()
 	  If foc=16 Then tempPitch=tempPitch+100 : keytim=5
      If foc=17 Then tempLight=tempLight+1 : keytim=10
	 EndIf
	 ;randomize
	 If KeyDown(57) Or JoyDown(2)
	  keytim=10 : PlaySound sMenuSelect
	  If foc=2 And fedProd(1,6)=prodTime(6) Then tempHead1=Rnd(1,no_heads)
	  If foc=3
	   Repeat 
	    tempBody1=Rnd(1,no_bodies)
	   Until bodyRace(tempBody1)=headRace(tempHead1) Or bodyRace(tempBody1)=0
	  EndIf
	  If foc=4
	   Repeat 
	    tempLegs1=Rnd(1,no_legs)
	   Until legsRace(tempLegs1)=headRace(tempHead1) Or legsRace(tempLegs1)=0
	  EndIf
	  If foc=5 And fedProd(1,6)=prodTime(6) Then tempHead2=Rnd(1,no_heads)
	  If foc=6
	   Repeat 
	    tempBody2=Rnd(1,no_bodies)
	   Until bodyRace(tempBody2)=headRace(tempHead2) Or bodyRace(tempBody2)=0
	  EndIf
	  If foc=7
	   Repeat 
	    tempLegs2=Rnd(1,no_legs)
	   Until legsRace(tempLegs2)=headRace(tempHead2) Or legsRace(tempLegs2)=0
	  EndIf
	  If foc=8 And fedProd(1,6)=prodTime(6) Then tempHead3=Rnd(1,no_heads)
	  If foc=9
	   Repeat 
	    tempBody3=Rnd(1,no_bodies)
	   Until bodyRace(tempBody3)=headRace(tempHead3) Or bodyRace(tempBody3)=0
	  EndIf
	  If foc=10
	   Repeat 
	    tempLegs3=Rnd(1,no_legs)
	   Until legsRace(tempLegs3)=headRace(tempHead3) Or legsRace(tempLegs3)=0
	  EndIf
	  If foc=11 Then tempHeel=Rnd(0,1)
 	  If foc=12 Then tempFriend=Rnd(0,fedSize(fed))
 	  If foc=13 Then tempEnemy=Rnd(0,fedSize(fed))
      If foc=14 Then tempManager=Rnd(0,fedSize(fed))
      If foc=15 And fedProd(1,8)=prodTime(8) Then tempTheme=Rnd(0,no_themes) : keytim=15 : PlayTheme()
 	  If foc=16 Then tempPitch=Rnd(3000,9000)
      If foc=17 Then tempLight=Rnd(0,9)
	 EndIf
	 ;nullify
	 If KeyDown(14)
	  PlaySound sMenuSelect : keytim=10
	  If foc=2 And fedProd(1,6)=prodTime(6) Then tempHead1=1
	  If foc=3 Then tempBody1=1
	  If foc=4 Then tempLegs1=1
	  If foc=5 And fedProd(1,6)=prodTime(6) Then tempHead2=1
	  If foc=6 Then tempBody2=20
	  If foc=7 Then tempLegs2=14
	  If foc=8 And fedProd(1,6)=prodTime(6) Then tempHead3=1
	  If foc=9 Then tempBody3=25
	  If foc=10 Then tempLegs3=14
	  If foc=11 Then tempHeel=0
 	  If foc=12 Then tempFriend=0
 	  If foc=13 Then tempEnemy=0
      If foc=14 Then tempManager=0
      If foc=15 And fedProd(1,8)=prodTime(8) Then tempTheme=0 : PlayTheme()
 	  If foc=16 Then tempPitch=8000
      If foc=17 Then tempLight=0
	 EndIf
	 ;equalize
	 If KeyDown(35) And fedProd(1,6)=prodTime(6)
	  PlaySound sMenuSelect : keytim=20
	  tempHead2=tempHead1 : tempHead3=tempHead1
	 EndIf
	 ;recipricate relationships
	 If KeyDown(19)
	  PlaySound sMic : keytim=20
	  If foc=12 And tempFriend>0 Then charFriend(fedRoster(fed,tempFriend))=saver
	  If foc=13 And tempEnemy>0 Then charEnemy(fedRoster(fed,tempEnemy))=saver
	  If foc=14 And tempManager>0 Then charManager(fedRoster(fed,tempManager))=saver
	 EndIf
	EndIf
	;checks
	If tempHeel<0 Then tempHeel=1
	If tempHeel>1 Then tempHeel=0
	If tempHead1<1 Then tempHead1=no_heads
	If tempHead1>no_heads Then tempHead1=1
	If tempHead2<1 Then tempHead2=no_heads
	If tempHead2>no_heads Then tempHead2=1
	If tempHead3<1 Then tempHead3=no_heads
	If tempHead3>no_heads Then tempHead3=1
	If tempBody1<1 Then tempBody1=no_bodies
	If tempBody1>no_bodies Then tempBody1=1
	If tempLegs1<1 Then tempLegs1=no_legs
	If tempLegs1>no_legs Then tempLegs1=1
	If tempBody2<1 Then tempBody2=no_bodies
	If tempBody2>no_bodies Then tempBody2=1
	If tempLegs2<1 Then tempLegs2=no_legs
	If tempLegs2>no_legs Then tempLegs2=1
	If tempBody3<1 Then tempBody3=no_bodies
	If tempBody3>no_bodies Then tempBody3=1
	If tempLegs3<1 Then tempLegs3=no_legs
	If tempLegs3>no_legs Then tempLegs3=1
    If tempFriend<0 Then tempFriend=fedSize(fed)
    If tempFriend>fedSize(fed) Then tempFriend=0
	If tempEnemy<0 Then tempEnemy=fedSize(fed)
    If tempEnemy>fedSize(fed) Then tempEnemy=0
    If tempManager<0 Then tempManager=fedSize(fed)
    If tempManager>fedSize(fed) Then tempManager=0
    If tempTheme<0 Then tempTheme=no_themes
    If tempTheme>no_themes Then tempTheme=0
    If fedProd(1,8)<prodTime(8) Then tempTheme=0
    If tempPitch<3000 Then tempPitch=3000
    If tempPitch>44100 Then tempPitch=44100
    If tempLight<0 Then tempLight=9
    If tempLight>9 Then tempLight=0
    If fedProd(1,9)<prodTime(9) Then tempLight=0
    ChannelPitch chSong,tempPitch
		
  Next
  ;fffff END OF FRAME RATING ffffffffffffffffffffffffffffffffffffffffff 

  ;enter name
  If (KeyDown(14) Or MouseClick(1)) And keytim=0 And gotim>10 And foc=1
	keytim=10 : Locate 100,170
	Color 255,230,0
	tempName$=Input$("Enter the name of this wrestler: ")
  EndIf

  ;DISPLAY
  TileImage gFedTile
  DrawImage fedLogo(charFed(saver)),400,80
  DrawImage gLegs,150,330,tempLegs1-1
  DrawImage gLegs,250,330,tempLegs2-1
  DrawImage gLegs,350,330,tempLegs3-1
  DrawImage gBodies,151,273,tempBody1-1
  DrawImage gBodies,251,273,tempBody2-1
  DrawImage gBodies,351,273,tempBody3-1
  DrawImage gHeads,149,268,tempHead1-1
  DrawImage gHeads,249,268,tempHead2-1
  DrawImage gHeads,349,268,tempHead3-1
  ;extra chars
  If foc=12 And tempFriend>0
    DrawImage gLegs,600,293,charLegs2(fedRoster(fed,tempFriend))-1
    DrawImage gBodies,601,235,charBody2(fedRoster(fed,tempFriend))-1
    DrawImage gHeads,599,230,charHead2(fedRoster(fed,tempFriend))-1
  EndIf
  If foc=13 And tempEnemy>0
    DrawImage gLegs,600,293,charLegs2(fedRoster(fed,tempEnemy))-1
    DrawImage gBodies,601,235,charBody2(fedRoster(fed,tempEnemy))-1
    DrawImage gHeads,599,230,charHead2(fedRoster(fed,tempEnemy))-1
  EndIf
  If foc=14 And tempManager>0
    DrawImage gLegs,600,293,charLegs2(fedRoster(fed,tempManager))-1
    DrawImage gBodies,601,235,charBody2(fedRoster(fed,tempManager))-1
    DrawImage gHeads,599,230,charHead2(fedRoster(fed,tempManager))-1
  EndIf
  ;TEXT
  ;HOTSPOTS
  If optMouse=1
   If MouseX()=>140 And MouseX()<340 And MouseY()=>170 And MouseY()<190 Then foc=1
   If MouseX()=>100 And MouseX()<200 And MouseY()=>263 And MouseY()<277 Then foc=2
   If MouseX()=>100 And MouseX()<200 And MouseY()=>293 And MouseY()<307 Then foc=3
   If MouseX()=>100 And MouseX()<200 And MouseY()=>323 And MouseY()<337 Then foc=4  
   If MouseX()=>200 And MouseX()<300 And MouseY()=>263 And MouseY()<277 Then foc=5
   If MouseX()=>200 And MouseX()<300 And MouseY()=>293 And MouseY()<307 Then foc=6
   If MouseX()=>200 And MouseX()<300 And MouseY()=>323 And MouseY()<337 Then foc=7    
   If MouseX()=>300 And MouseX()<400 And MouseY()=>263 And MouseY()<277 Then foc=8
   If MouseX()=>300 And MouseX()<400 And MouseY()=>293 And MouseY()<307 Then foc=9
   If MouseX()=>300 And MouseX()<400 And MouseY()=>323 And MouseY()<337 Then foc=10
   If MouseX()=>445 And MouseX()<550 And MouseY()=>224 And MouseY()<238 Then foc=11
   If MouseX()=>445 And MouseX()<600 And MouseY()=>244 And MouseY()<258 Then foc=12
   If MouseX()=>445 And MouseX()<600 And MouseY()=>259 And MouseY()<273 Then foc=13
   If MouseX()=>445 And MouseX()<600 And MouseY()=>274 And MouseY()<288 Then foc=14 
   If MouseX()=>445 And MouseX()<550 And MouseY()=>294 And MouseY()<308 Then foc=15
   If MouseX()=>445 And MouseX()<600 And MouseY()=>309 And MouseY()<323 Then foc=16
   If MouseX()=>445 And MouseX()<550 And MouseY()=>324 And MouseY()<338 Then foc=17
   If MouseX()=>445 And MouseX()<600 And MouseY()=>344 And MouseY()<358 Then foc=18
   If MouseX()=>445 And MouseX()<600 And MouseY()=>364 And MouseY()<378 Then foc=19
  EndIf
  ;name
  SetFont font3
  Color 255,0,0
  If foc=1 Then Color 255,0,0 Else Color 155,155,155 
  Text 240,180,Left$(tempName$,15),1,1
  SetFont font1
  If foc=1 Then Color 55,55,55 : Text 240,205,"(Hold BACKSPACE to change)",1,1
  ;costume
  If foc=>2 And foc=<4 Then Color 255,0,0 Else Color 155,155,155
  Text 150,240,"WRESTLING",1,1
  If foc=2 Or foc=5 Or foc=8 Then Color 255,0,0 Else Color 155,155,155
  Text 80,270,"HEAD:",1,1
  If foc=3 Or foc=6 Or foc=9 Then Color 255,0,0 Else Color 155,155,155
  Text 80,300,"BODY:",1,1
  If foc=4 Or foc=7 Or foc=10 Then Color 255,0,0 Else Color 155,155,155
  Text 80,330,"LEGS:",1,1
  If foc=2 Then Color 255,0,0 Else Color 155,155,155
  Text 115,270,tempHead1,1,1
  If foc=3 Then Color 255,0,0 Else Color 155,155,155
  Text 115,300,tempBody1,1,1
  If foc=4 Then Color 255,0,0 Else Color 155,155,155
  Text 115,330,tempLegs1,1,1
  If foc=>5 And foc=<7 Then Color 255,0,0 Else Color 155,155,155
  Text 250,240,"REGULAR",1,1
  If foc=5 Then Color 255,0,0 Else Color 155,155,155
  Text 215,270,tempHead2,1,1
  If foc=6 Then Color 255,0,0 Else Color 155,155,155
  Text 215,300,tempBody2,1,1
  If foc=7 Then Color 255,0,0 Else Color 155,155,155
  Text 215,330,tempLegs2,1,1
  If foc=>8 And foc=<10 Then Color 255,0,0 Else Color 155,155,155
  Text 350,240,"REFEREE",1,1
  If foc=8 Then Color 255,0,0 Else Color 155,155,155
  Text 315,270,tempHead3,1,1
  If foc=9 Then Color 255,0,0 Else Color 155,155,155
  Text 315,300,tempBody3,1,1
  If foc=10 Then Color 255,0,0 Else Color 155,155,155
  Text 315,330,tempLegs3,1,1
  ;stats
  If foc=11 Then Color 255,0,0 Else Color 155,155,155
  Text 450,225,"Style: "+textHeel$(tempHeel)
  If foc=12 Then Color 255,0,0 Else Color 155,155,155
  If tempFriend>0 Then Text 450,245,"Friend: "+charName$(fedRoster(fed,tempFriend))
  If tempFriend=0 Then Text 450,245,"Friend: None"
  If foc=13 Then Color 255,0,0 Else Color 155,155,155
  If tempEnemy>0 Then Text 450,260,"Enemy: "+charName$(fedRoster(fed,tempEnemy))
  If tempEnemy=0 Then Text 450,260,"Enemy: None"
  If foc=14 Then Color 255,0,0 Else Color 155,155,155
  If tempManager>0 Then Text 450,275,"Manager: "+charName$(fedRoster(fed,tempManager))
  If tempManager=0 Then Text 450,275,"Manager: None"
  If foc=15 Then Color 255,0,0 Else Color 155,155,155
  Text 450,295,"Theme Song: "+tempTheme
  If foc=16 Then Color 255,0,0 Else Color 155,155,155
  Text 450,310,"Theme Speed: "+tempPitch+"hz"
  If foc=17 Then Color 255,0,0 Else Color 155,155,155
  Text 450,325,"Light: "+textLight$(tempLight)
  ;go
  If foc=18 Then Color 255,0,0 Else Color 155,155,155
  Text 450,345,"PROCEED TO STYLE >>>"
  If foc=19 Then Color 255,0,0 Else Color 155,155,155
  Text 450,365,"SAVE CHANGES & EXIT"
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,570,"UP/DOWN=Select option, LEFT/RIGHT=Adjust value, ENTER=Proceed, SPACE=Randomize, BACKSPACE=Nullify",1,1
  Text 400,585,"E=Equalize heads, R=Recipricate a relationship, ESC=Exit",1,1
  ;production warnings
  SetFont font1
  Color 155,0,0
  If (foc=2 Or foc=5 Or foc=8) And fedProd(1,6)<prodTime(6) Then Text 250,220,"('Stylists' production needed!)",1,1
  If foc=15 And fedProd(1,8)<prodTime(8) Then Text 550,295,"('Sound' production needed!)"
  If foc=17 And fedProd(1,9)<prodTime(9) Then Text 550,325,"('Lighting' production needed!)"
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip	
  Screenshot()

 Wend
 ;restore menu music
 StopChannel chSong
 LoopSound sSong
 chSong=PlaySound(sSong)
 ChannelPitch chSong,32000
 FreeTimer(timer)
 If go=-1 Then screen=18 : PlaySound sMenuBack
 ;save
 If go=1
  PlaySound sMenuGo
  If tempHead1<>charHead1(saver) Or tempBody1<>charBody1(saver) Or tempLegs1<>charLegs1(saver) Then charCostumeChange(saver)=4
  If tempHeel<>charHeel(saver) Then charStyleChange(saver)=4
  charName$(saver)=tempName$
  charHead1(saver)=tempHead1
  charBody1(saver)=tempBody1
  charLegs1(saver)=tempLegs1
  charHead2(saver)=tempHead2
  charBody2(saver)=tempBody2
  charLegs2(saver)=tempLegs2
  charHead3(saver)=tempHead3
  charBody3(saver)=tempBody3
  charLegs3(saver)=tempLegs3
  charHeel(saver)=tempHeel
  charFriend(saver)=fedRoster(fed,tempFriend)
  charEnemy(saver)=fedRoster(fed,tempEnemy)
  charManager(saver)=fedRoster(fed,tempManager)
  charTheme(saver)=tempTheme
  charPitch(saver)=tempPitch
  charLight(saver)=tempLight
  If foc=18 Then screen=4
  If foc=19 Then SaveChar() : SaveAllChars() : screen=18
 EndIf
End Function

;////////// 3. CREATE APPEARANCE /////////////////////
Function CreateProfile()
 ;init guy
 tempName$="Wrestler "+saver
 tempHead1=1
 tempBody1=1
 tempLegs1=1
 tempHead2=1
 tempBody2=1
 tempLegs2=14
 tempHead3=1
 tempBody3=25
 tempLegs3=14
 tempPop=50
 tempEnd=50
 tempStr=50
 tempSkl=50
 tempAgl=50
 tempFriend=0
 tempEnemy=0
 tempManager=0
 tempTheme=0
 PlayTheme()
 tempPitch=8000
 tempTough=50
 tempCharm=50
 tempHap=50
 tempAtt=50
 tempSalary=500
 tempAge=21
 tempContract=0
 tempRealFriend=0
 tempRealEnemy=0
 charFed(saver)=fed
 tempLight=0
 If saver=no_chars+1 Then charHealth(saver)=200
 ;existing guy
 If saver=<no_chars
  tempName$=charName$(saver)
  tempHead1=charHead1(saver)
  tempBody1=charBody1(saver)
  tempLegs1=charLegs1(saver)
  tempHead2=charHead2(saver)
  tempBody2=charBody2(saver)
  tempLegs2=charLegs2(saver)
  tempHead3=charHead3(saver)
  tempBody3=charBody3(saver)
  tempLegs3=charLegs3(saver)
  tempPop=charPop(saver)
  tempEnd=charEnd(saver)
  tempStr=charStr(saver)
  tempSkl=charSkl(saver)
  tempAgl=charAgl(saver)
  tempFriend=0
  tempEnemy=0
  tempManager=0
  For count=1 To fedSize(fed)
   If fedRoster(fed,count)=charFriend(saver) Then tempFriend=count
   If fedRoster(fed,count)=charEnemy(saver) Then tempEnemy=count
   If fedRoster(fed,count)=charManager(saver) Then tempManager=count
  Next
  tempTheme=charTheme(saver)
  PlayTheme()
  tempPitch=charPitch(saver)
  tempTough=charTough(saver)
  tempCharm=charCharm(saver)
  tempHap=charHap(saver)
  tempAtt=charAtt(saver)
  tempSalary=charSalary(saver)
  tempAge=charAge(saver)
  tempContract=charContract(saver)
  tempRealFriend=charRealFriend(saver)
  tempRealEnemy=charRealEnemy(saver)
  tempLight=charLight(saver)
 EndIf
 ;;;;;;;;
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1
 While go=0
  ;fffffffffffffffff FRAME RATE LOOP ffffffffffffffffffffffffffffffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
    ClsColor 60,0,0
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 And keytim=0
	 If KeyDown(keyEscape) And gamestate>0 Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If foc=31 Or foc=32 Then go=1
	 EndIf
	EndIf
	
	If keytim=0 And gotim>20
	 If KeyDown(keyProceed) Or JoyDown(1)
	  If foc<>31 And foc<>1 And foc<>32 Then foc=31 : keytim=10 
	 EndIf
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If charStandStyle(saver)>0
	  If foc<1 Then foc=32
	  If foc>32 Then foc=1
	 Else
	  If foc<1 Then foc=31
	  If foc>31 Then foc=1
	 EndIf
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(2)
	  PlaySound sMenuSelect
	  If foc=2 Then tempHead1=tempHead1-1 : keytim=8
	  If foc=3 Then tempBody1=tempBody1-1 : keytim=8
	  If foc=4 Then tempLegs1=tempLegs1-1 : keytim=8
	  If foc=5 Then tempHead2=tempHead2-1 : keytim=8
	  If foc=6 Then tempBody2=tempBody2-1 : keytim=8
	  If foc=7 Then tempLegs2=tempLegs2-1 : keytim=8
	  If foc=8 Then tempHead3=tempHead3-1 : keytim=8
	  If foc=9 Then tempBody3=tempBody3-1 : keytim=8
	  If foc=10 Then tempLegs3=tempLegs3-1 : keytim=8
	  If foc=11 Then tempPop=tempPop-1 : keytim=5
 	  If foc=12 Then tempEnd=tempEnd-1 : keytim=5
 	  If foc=13 Then tempStr=tempStr-1 : keytim=5
 	  If foc=14 Then tempSkl=tempSkl-1 : keytim=5
 	  If foc=15 Then tempAgl=tempAgl-1 : keytim=5
      If foc=16 Then tempCharm=tempCharm-1 : keytim=5
      If foc=17 Then tempTough=tempTough-1 : keytim=5
 	  If foc=18 Then tempHap=tempHap-1 : keytim=5
 	  If foc=19 Then tempAtt=tempAtt-1 : keytim=5
 	  If foc=20 Then tempFriend=tempFriend-1 : keytim=8
 	  If foc=21 Then tempEnemy=tempEnemy-1 : keytim=8
      If foc=22 Then tempRealFriend=tempRealFriend-1 : keytim=6
 	  If foc=23 Then tempRealEnemy=tempRealEnemy-1 : keytim=6
      If foc=24 Then tempManager=tempManager-1 : keytim=8
      If foc=25 Then tempTheme=tempTheme-1 : keytim=10 : PlayTheme()
 	  If foc=26 Then tempPitch=tempPitch-100 : keytim=5
      If foc=27 Then tempLight=tempLight-1 : keytim=10
      If foc=28 And gamestate>0 Then tempSalary=tempSalary-50 : keytim=5
      If foc=29 And gamestate>0 Then tempContract=tempContract-1 : keytim=5
      If foc=30 Then tempAge=tempAge-1 : keytim=5
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 Or MouseClick(1)
	  PlaySound sMenuSelect
	  If foc=2 Then tempHead1=tempHead1+1 : keytim=8
	  If foc=3 Then tempBody1=tempBody1+1 : keytim=8
	  If foc=4 Then tempLegs1=tempLegs1+1 : keytim=8
	  If foc=5 Then tempHead2=tempHead2+1 : keytim=8
	  If foc=6 Then tempBody2=tempBody2+1 : keytim=8
	  If foc=7 Then tempLegs2=tempLegs2+1 : keytim=8
	  If foc=8 Then tempHead3=tempHead3+1 : keytim=8
	  If foc=9 Then tempBody3=tempBody3+1 : keytim=8
	  If foc=10 Then tempLegs3=tempLegs3+1 : keytim=8
	  If foc=11 Then tempPop=tempPop+1 : keytim=5
 	  If foc=12 Then tempEnd=tempEnd+1 : keytim=5
 	  If foc=13 Then tempStr=tempStr+1 : keytim=5
 	  If foc=14 Then tempSkl=tempSkl+1 : keytim=5
 	  If foc=15 Then tempAgl=tempAgl+1 : keytim=5
      If foc=16 Then tempCharm=tempCharm+1 : keytim=5
      If foc=17 Then tempTough=tempTough+1 : keytim=5
 	  If foc=18 Then tempHap=tempHap+1 : keytim=5
 	  If foc=19 Then tempAtt=tempAtt+1 : keytim=5
 	  If foc=20 Then tempFriend=tempFriend+1 : keytim=8
 	  If foc=21 Then tempEnemy=tempEnemy+1 : keytim=8
      If foc=22 Then tempRealFriend=tempRealFriend+1 : keytim=6
 	  If foc=23 Then tempRealEnemy=tempRealEnemy+1 : keytim=6
      If foc=24 Then tempManager=tempManager+1 : keytim=8
      If foc=25 Then tempTheme=tempTheme+1 : keytim=10 : PlayTheme()
 	  If foc=26 Then tempPitch=tempPitch+100 : keytim=5
      If foc=27 Then tempLight=tempLight+1 : keytim=10
      If foc=28 And gamestate>0 Then tempSalary=tempSalary+50 : keytim=5
      If foc=29 And gamestate>0 Then tempContract=tempContract+1 : keytim=5
      If foc=30 Then tempAge=tempAge+1 : keytim=5
	 EndIf
	 ;randomize
	 If KeyDown(57) Or JoyDown(2)
	  keytim=10 : PlaySound sMenuSelect
	  If foc=2 Then tempHead1=Rnd(1,no_heads)
	  If foc=3
	   Repeat 
	    tempBody1=Rnd(1,no_bodies)
	   Until bodyRace(tempBody1)=headRace(tempHead1) Or bodyRace(tempBody1)=0
	  EndIf
	  If foc=4
	   Repeat 
	    tempLegs1=Rnd(1,no_legs)
	   Until legsRace(tempLegs1)=headRace(tempHead1) Or legsRace(tempLegs1)=0
	  EndIf
	  If foc=5 Then tempHead2=Rnd(1,no_heads)
	  If foc=6
	   Repeat 
	    tempBody2=Rnd(1,no_bodies)
	   Until bodyRace(tempBody2)=headRace(tempHead2) Or bodyRace(tempBody2)=0
	  EndIf
	  If foc=7
	   Repeat 
	    tempLegs2=Rnd(1,no_legs)
	   Until legsRace(tempLegs2)=headRace(tempHead2) Or legsRace(tempLegs2)=0
	  EndIf
	  If foc=8 Then tempHead3=Rnd(1,no_heads)
	  If foc=9
	   Repeat 
	    tempBody3=Rnd(1,no_bodies)
	   Until bodyRace(tempBody3)=headRace(tempHead3) Or bodyRace(tempBody3)=0
	  EndIf
	  If foc=10
	   Repeat 
	    tempLegs3=Rnd(1,no_legs)
	   Until legsRace(tempLegs3)=headRace(tempHead3) Or legsRace(tempLegs3)=0
	  EndIf
	  If foc=11 And game=0 Then tempPop=Rnd(10,99)
 	  If foc=12 And game=0 Then tempEnd=Rnd(10,99)
 	  If foc=13 And game=0 Then tempStr=Rnd(10,99)
 	  If foc=14 And game=0 Then tempSkl=Rnd(10,99)
 	  If foc=15 And game=0 Then tempAgl=Rnd(10,99)
      If foc=16 And game=0 Then tempCharm=Rnd(10,99)
      If foc=17 And game=0 Then tempTough=Rnd(10,99)
 	  If foc=18 And game=0 Then tempHap=Rnd(10,99)
 	  If foc=19 And game=0 Then tempAtt=Rnd(10,99)
 	  If foc=20 Then tempFriend=Rnd(0,fedSize(fed))
 	  If foc=21 Then tempEnemy=Rnd(0,fedSize(fed))
      If foc=22 Then tempRealFriend=Rnd(0,no_chars)
 	  If foc=23 Then tempRealEnemy=Rnd(0,no_chars)
      If foc=24 Then tempManager=Rnd(0,fedSize(fed))
      If foc=25 Then tempTheme=Rnd(0,no_themes) : keytim=15 : PlayTheme()
 	  If foc=26 Then tempPitch=Rnd(3000,9000)
      If foc=27 Then tempLight=Rnd(0,9)
      If foc=28 And gamestate>0 Then randy=Rnd(0,50) : tempSalary=randy*100
      If foc=29 And gamestate>0 Then tempContract=Rnd(1,50)
      If foc=30 Then tempAge=Rnd(16,60)
	 EndIf
	 ;nullify
	 If KeyDown(14) Or JoyDown(2)
	  PlaySound sMenuSelect : keytim=10
	  If foc=2 Then tempHead1=1
	  If foc=3 Then tempBody1=1
	  If foc=4 Then tempLegs1=1
	  If foc=5 Then tempHead2=1
	  If foc=6 Then tempBody2=20
	  If foc=7 Then tempLegs2=14
	  If foc=8 Then tempHead3=25
	  If foc=9 Then tempBody3=14
	  If foc=10 Then tempLegs3=1
	  If foc=11 Then tempPop=50
 	  If foc=12 Then tempEnd=50
 	  If foc=13 Then tempStr=50
 	  If foc=14 Then tempSkl=50
 	  If foc=15 Then tempAgl=50
      If foc=16 Then tempCharm=50
      If foc=17 Then tempTough=50
 	  If foc=18 Then tempHap=50
 	  If foc=19 Then tempAtt=50
 	  If foc=20 Then tempFriend=0
 	  If foc=21 Then tempEnemy=0
      If foc=22 Then tempRealFriend=0
 	  If foc=23 Then tempRealEnemy=0
      If foc=24 Then tempManager=0
      If foc=25 Then tempTheme=0 : PlayTheme()
 	  If foc=26 Then tempPitch=8000
      If foc=27 Then tempLight=0
      If foc=28 And gamestate>0 Then tempSalary=0
      If foc=29 And gamestate>0 Then tempContract=0
      If foc=30 Then tempAge=16
	 EndIf
	 ;equalize
	 If KeyDown(35)
	  PlaySound sMenuSelect : keytim=20
	  tempHead2=tempHead1 : tempHead3=tempHead1
	 EndIf
	 ;recipricate relationships
	 If KeyDown(19)
	  PlaySound sMic : keytim=20
	  If foc=20 And tempFriend>0 Then charFriend(fedRoster(fed,tempFriend))=saver
	  If foc=21 And tempEnemy>0 Then charEnemy(fedRoster(fed,tempEnemy))=saver
	  If foc=24 And tempManager>0 Then charManager(fedRoster(fed,tempManager))=saver
	  If foc=22 And tempRealFriend>0 Then charRealFriend(tempRealFriend)=saver
	  If foc=23 And tempRealEnemy>0 Then charRealEnemy(tempRealEnemy)=saver
	 EndIf
	EndIf
	;checks
	If tempHead1<1 Then tempHead1=no_heads
	If tempHead1>no_heads Then tempHead1=1
	If tempBody1<1 Then tempBody1=no_bodies
	If tempBody1>no_bodies Then tempBody1=1
	If tempLegs1<1 Then tempLegs1=no_legs
	If tempLegs1>no_legs Then tempLegs1=1
    If tempHead2<1 Then tempHead2=no_heads
	If tempHead2>no_heads Then tempHead2=1
	If tempBody2<1 Then tempBody2=no_bodies
	If tempBody2>no_bodies Then tempBody2=1
	If tempLegs2<1 Then tempLegs2=no_legs
	If tempLegs2>no_legs Then tempLegs2=1
    If tempHead3<1 Then tempHead3=no_heads
	If tempHead3>no_heads Then tempHead3=1
	If tempBody3<1 Then tempBody3=no_bodies
	If tempBody3>no_bodies Then tempBody3=1
	If tempLegs3<1 Then tempLegs3=no_legs
	If tempLegs3>no_legs Then tempLegs3=1
	If tempPop<1 Then tempPop=1
	If tempPop>99 Then tempPop=99
 	If tempEnd<1 Then tempEnd=1
	If tempEnd>99 Then tempEnd=99
	If tempTough<1 Then tempTough=1
	If tempTough>99 Then tempTough=99
	If tempStr<1 Then tempStr=1
	If tempStr>99 Then tempStr=99
	If tempSkl<1 Then tempSkl=1
	If tempSkl>99 Then tempSkl=99
	If tempAgl<1 Then tempAgl=1
	If tempAgl>99 Then tempAgl=99
	If tempCharm<1 Then tempCharm=1
	If tempCharm>99 Then tempCharm=99
	If tempHap<1 Then tempHap=1
	If tempHap>99 Then tempHap=99
	If tempAtt<1 Then tempAtt=1
	If tempAtt>99 Then tempAtt=99
 	If tempFriend<0 Then tempFriend=fedSize(fed)
    If tempFriend>fedSize(fed) Then tempFriend=0
	If tempEnemy<0 Then tempEnemy=fedSize(fed)
    If tempEnemy>fedSize(fed) Then tempEnemy=0
    If tempRealFriend<0 Then tempRealFriend=no_chars
    If tempRealFriend>no_chars Then tempRealFriend=0
	If tempRealEnemy<0 Then tempRealEnemy=no_chars
    If tempRealEnemy>no_chars Then tempRealEnemy=0
    If tempManager<0 Then tempManager=fedSize(fed)
    If tempManager>fedSize(fed) Then tempManager=0
    If tempTheme<0 Then tempTheme=no_themes
    If tempTheme>no_themes Then tempTheme=0
    If tempPitch<3000 Then tempPitch=3000
    If tempPitch>44100 Then tempPitch=44100
    If tempSalary<0 Then tempSalary=0
    If tempSalary>50000 Then tempSalary=50000
    If tempContract<0 Then tempContract=0
    If tempContract>50 Then tempContract=50
    If tempAge<16 Then tempAge=16
    If tempAge>100 Then tempAge=100
    If tempLight<0 Then tempLight=9
    If tempLight>9 Then tempLight=0
    ;means tested salary
    If gamestate=0
     tempPop=50 : tempContract=50
     charPop(saver)=tempPop
     charEnd(saver)=tempEnd
     charStr(saver)=tempStr
     charSkl(saver)=tempSkl
     charAgl(saver)=tempAgl
     charCharm(saver)=tempCharm
     charTough(saver)=tempTough
     tempSalary=GetValue(saver)*GetValue(saver)
     tempSalary=RoundOff(tempSalary,10)
    EndIf
    ;Preview pop
    ChannelPitch chSong,tempPitch
    If KeyDown(25) And keytim=0; And foc=8
     keytim=20
     volumer#=Float(tempPop)/100
     If charHeel(saver)=1 Then crowder=3 Else crowder=2
     SoundVolume sCrowd(crowder),volumer#
     PlaySound sCrowd(crowder)
    EndIf
		
  Next
  ;fffff END OF FRAME RATING ffffffffffffffffffffffffffffffffffffffffff 

  ;enter name
  If (KeyDown(14) Or MouseClick(1)) And keytim=0 And gotim>10 And foc=1
	keytim=10 : Locate 100,170
	Color 255,230,0
	tempName$=Input$("Enter the name of this wrestler: ")
  EndIf

  ;DISPLAY
  TileImage gFedTile
  DrawImage fedLogo(charFed(saver)),400,80
  DrawImage gLegs,150,330,tempLegs1-1
  DrawImage gLegs,250,330,tempLegs2-1
  DrawImage gLegs,350,330,tempLegs3-1
  DrawImage gBodies,151,273,tempBody1-1
  DrawImage gBodies,251,273,tempBody2-1
  DrawImage gBodies,351,273,tempBody3-1
  DrawImage gHeads,149,268,tempHead1-1
  DrawImage gHeads,249,268,tempHead2-1
  DrawImage gHeads,349,268,tempHead3-1
  ;extra chars
  If foc=20 And tempFriend>0
    DrawImage gLegs,600,362,charLegs2(fedRoster(fed,tempFriend))-1
    DrawImage gBodies,601,305,charBody2(fedRoster(fed,tempFriend))-1
    DrawImage gHeads,599,300,charHead2(fedRoster(fed,tempFriend))-1
  EndIf
  If foc=21 And tempEnemy>0
    DrawImage gLegs,600,362,charLegs2(fedRoster(fed,tempEnemy))-1
    DrawImage gBodies,601,305,charBody2(fedRoster(fed,tempEnemy))-1
    DrawImage gHeads,599,300,charHead2(fedRoster(fed,tempEnemy))-1
  EndIf
  If foc=22 And tempRealFriend>0
    DrawImage gLegs,600,363,charLegs2(tempRealFriend)-1
    DrawImage gBodies,601,305,charBody2(tempRealFriend)-1
    DrawImage gHeads,599,300,charHead2(tempRealFriend)-1
  EndIf
  If foc=23 And tempRealEnemy>0
    DrawImage gLegs,600,362,charLegs2(tempRealEnemy)-1
    DrawImage gBodies,601,305,charBody2(tempRealEnemy)-1
    DrawImage gHeads,599,300,charHead2(tempRealEnemy)-1
  EndIf
  If foc=24 And tempManager>0
    DrawImage gLegs,600,362,charLegs2(fedRoster(fed,tempManager))-1
    DrawImage gBodies,601,305,charBody2(fedRoster(fed,tempManager))-1
    DrawImage gHeads,599,300,charHead2(fedRoster(fed,tempManager))-1
  EndIf
  ;TEXT
  ;HOTSPOTS
  If optMouse=1
   If MouseX()=>140 And MouseX()<340 And MouseY()=>170 And MouseY()<190 Then foc=1
   If MouseX()=>100 And MouseX()<200 And MouseY()=>263 And MouseY()<277 Then foc=2
   If MouseX()=>100 And MouseX()<200 And MouseY()=>293 And MouseY()<307 Then foc=3
   If MouseX()=>100 And MouseX()<200 And MouseY()=>323 And MouseY()<337 Then foc=4  
   If MouseX()=>200 And MouseX()<300 And MouseY()=>263 And MouseY()<277 Then foc=5
   If MouseX()=>200 And MouseX()<300 And MouseY()=>293 And MouseY()<307 Then foc=6
   If MouseX()=>200 And MouseX()<300 And MouseY()=>323 And MouseY()<337 Then foc=7    
   If MouseX()=>300 And MouseX()<400 And MouseY()=>263 And MouseY()<277 Then foc=8
   If MouseX()=>300 And MouseX()<400 And MouseY()=>293 And MouseY()<307 Then foc=9
   If MouseX()=>300 And MouseX()<400 And MouseY()=>323 And MouseY()<337 Then foc=10
   If MouseX()=>445 And MouseX()<550 And MouseY()=>164 And MouseY()<178 Then foc=11
   If MouseX()=>445 And MouseX()<550 And MouseY()=>179 And MouseY()<193 Then foc=12
   If MouseX()=>445 And MouseX()<550 And MouseY()=>194 And MouseY()<208 Then foc=13
   If MouseX()=>445 And MouseX()<550 And MouseY()=>209 And MouseY()<223 Then foc=14 
   If MouseX()=>445 And MouseX()<550 And MouseY()=>224 And MouseY()<238 Then foc=15
   If MouseX()=>445 And MouseX()<550 And MouseY()=>239 And MouseY()<253 Then foc=16
   If MouseX()=>445 And MouseX()<550 And MouseY()=>254 And MouseY()<268 Then foc=17
   If MouseX()=>445 And MouseX()<550 And MouseY()=>269 And MouseY()<283 Then foc=18
   If MouseX()=>445 And MouseX()<550 And MouseY()=>284 And MouseY()<298 Then foc=19  
   If MouseX()=>445 And MouseX()<600 And MouseY()=>304 And MouseY()<318 Then foc=20
   If MouseX()=>445 And MouseX()<600 And MouseY()=>319 And MouseY()<333 Then foc=21
   If MouseX()=>445 And MouseX()<600 And MouseY()=>334 And MouseY()<348 Then foc=22
   If MouseX()=>445 And MouseX()<600 And MouseY()=>349 And MouseY()<363 Then foc=23
   If MouseX()=>445 And MouseX()<600 And MouseY()=>364 And MouseY()<378 Then foc=24 
   If MouseX()=>445 And MouseX()<550 And MouseY()=>384 And MouseY()<398 Then foc=25
   If MouseX()=>445 And MouseX()<600 And MouseY()=>399 And MouseY()<413 Then foc=26
   If MouseX()=>445 And MouseX()<550 And MouseY()=>414 And MouseY()<428 Then foc=27
   If MouseX()=>445 And MouseX()<600 And MouseY()=>434 And MouseY()<448 Then foc=28
   If MouseX()=>445 And MouseX()<550 And MouseY()=>449 And MouseY()<463 Then foc=29
   If MouseX()=>445 And MouseX()<550 And MouseY()=>464 And MouseY()<478 Then foc=30
   If MouseX()=>445 And MouseX()<600 And MouseY()=>484 And MouseY()<498 Then foc=31
   If charStandStyle(saver)>0 And MouseX()=>445 And MouseX()<600 And MouseY()=>504 And MouseY()<518 Then foc=32
  EndIf
  ;name
  SetFont font3
  Color 255,0,0
  If foc=1 Then Color 255,0,0 Else Color 155,155,155 
  Text 240,180,Left$(tempName$,15),1,1
  SetFont font1
  If foc=1 Then Color 55,55,55 : Text 240,205,"(Hold BACKSPACE to change)",1,1
  ;costume
  If foc=>2 And foc=<4 Then Color 255,0,0 Else Color 155,155,155
  Text 150,240,"WRESTLING",1,1
  If foc=2 Or foc=5 Or foc=8 Then Color 255,0,0 Else Color 155,155,155
  Text 80,270,"HEAD:",1,1
  If foc=3 Or foc=6 Or foc=9 Then Color 255,0,0 Else Color 155,155,155
  Text 80,300,"BODY:",1,1
  If foc=4 Or foc=7 Or foc=10 Then Color 255,0,0 Else Color 155,155,155
  Text 80,330,"LEGS:",1,1
  If foc=2 Then Color 255,0,0 Else Color 155,155,155
  Text 115,270,tempHead1,1,1
  If foc=3 Then Color 255,0,0 Else Color 155,155,155
  Text 115,300,tempBody1,1,1
  If foc=4 Then Color 255,0,0 Else Color 155,155,155
  Text 115,330,tempLegs1,1,1
  If foc=>5 And foc=<7 Then Color 255,0,0 Else Color 155,155,155
  Text 250,240,"REGULAR",1,1
  If foc=5 Then Color 255,0,0 Else Color 155,155,155
  Text 215,270,tempHead2,1,1
  If foc=6 Then Color 255,0,0 Else Color 155,155,155
  Text 215,300,tempBody2,1,1
  If foc=7 Then Color 255,0,0 Else Color 155,155,155
  Text 215,330,tempLegs2,1,1
  If foc=>8 And foc=<10 Then Color 255,0,0 Else Color 155,155,155
  Text 350,240,"REFEREE",1,1
  If foc=8 Then Color 255,0,0 Else Color 155,155,155
  Text 315,270,tempHead3,1,1
  If foc=9 Then Color 255,0,0 Else Color 155,155,155
  Text 315,300,tempBody3,1,1
  If foc=10 Then Color 255,0,0 Else Color 155,155,155
  Text 315,330,tempLegs3,1,1
  ;stats
  If foc=11 Then Color 255,0,0 Else Color 155,155,155
  Text 450,165,"Popularity: "+tempPop
  If foc=12 Then Color 255,0,0 Else Color 155,155,155
  Text 450,180,"Stamina: "+tempEnd
  If foc=13 Then Color 255,0,0 Else Color 155,155,155
  Text 450,195,"Strength: "+tempStr
  If foc=14 Then Color 255,0,0 Else Color 155,155,155
  Text 450,210,"Skill: "+tempSkl
  If foc=15 Then Color 255,0,0 Else Color 155,155,155
  Text 450,225,"Agility: "+tempAgl
  If foc=16 Then Color 255,0,0 Else Color 155,155,155
  Text 450,240,"Charisma: "+tempCharm
  If foc=17 Then Color 255,0,0 Else Color 155,155,155
  Text 450,255,"Toughness: "+tempTough
  If foc=18 Then Color 255,0,0 Else Color 155,155,155
  Text 450,270,"Happiness: "+tempHap
  If foc=19 Then Color 255,0,0 Else Color 155,155,155
  Text 450,285,"Attitude: "+tempAtt
  If foc=20 Then Color 255,0,0 Else Color 155,155,155
  If tempFriend>0 Then Text 450,305,"Story Friend: "+charName$(fedRoster(fed,tempFriend))
  If tempFriend=0 Then Text 450,305,"Story Friend: None"
  If foc=21 Then Color 255,0,0 Else Color 155,155,155
  If tempEnemy>0 Then Text 450,320,"Story Enemy: "+charName$(fedRoster(fed,tempEnemy))
  If tempEnemy=0 Then Text 450,320,"Story Enemy: None"
  If foc=22 Then Color 255,0,0 Else Color 155,155,155
  If tempRealFriend>0 Then Text 450,335,"Real Friend: "+tempRealFriend+". "+charName$(tempRealFriend)
  If tempRealFriend=0 Then Text 450,335,"Real Friend: None"
  If foc=23 Then Color 255,0,0 Else Color 155,155,155
  If tempRealEnemy>0 Then Text 450,350,"Real Enemy: "+tempRealEnemy+". "+charName$(tempRealEnemy)
  If tempRealEnemy=0 Then Text 450,350,"Real Enemy: None"
  If foc=24 Then Color 255,0,0 Else Color 155,155,155
  If tempManager>0 Then Text 450,365,"Manager: "+charName$(fedRoster(fed,tempManager))
  If tempManager=0 Then Text 450,365,"Manager: None"
  If foc=25 Then Color 255,0,0 Else Color 155,155,155
  Text 450,385,"Theme Song: "+tempTheme
  If foc=26 Then Color 255,0,0 Else Color 155,155,155
  Text 450,400,"Theme Speed: "+tempPitch+"hz"
  If foc=27 Then Color 255,0,0 Else Color 155,155,155
  Text 450,415,"Light: "+textLight$(tempLight)
  If foc=28 Then Color 255,0,0 Else Color 155,155,155
  If gamestate=0 And foc=>12 And foc=<17 Then Color 255,Rnd(180,250),0
  Text 450,435,"Salary: $"+GetFigure$(tempSalary)
  If foc=29 Then Color 255,0,0 Else Color 155,155,155
  Text 450,450,"Contract: "+tempContract+" wks"
  If foc=30 Then Color 255,0,0 Else Color 155,155,155
  Text 450,465,"Age: "+tempAge
  ;go
  If foc=31 Then Color 255,0,0 Else Color 155,155,155
  Text 450,485,"PROCEED TO STYLE >>>"
  If foc=32 Then Color 255,0,0 Else Color 155,155,155
  Text 450,505,"SAVE CHANGES & EXIT"
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,570,"UP/DOWN=Select option, LEFT/RIGHT=Adjust value, ENTER=Proceed, SPACE=Randomize, BACKSPACE=Nullify",1,1
  Text 400,585,"E=Equalize heads, R=Recipricate a relationship, ESC=Exit",1,1
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip	
  Screenshot()

 Wend
 ;restore menu music
 StopChannel chSong
 LoopSound sSong
 chSong=PlaySound(sSong)
 ChannelPitch chSong,32000
 FreeTimer(timer)
 If go=-1 Then screen=15 : PlaySound sMenuBack
 ;save
 If go=1
  PlaySound sMenuGo
  charName$(saver)=tempName$
  charHead1(saver)=tempHead1
  charBody1(saver)=tempBody1
  charLegs1(saver)=tempLegs1
  charHead2(saver)=tempHead2
  charBody2(saver)=tempBody2
  charLegs2(saver)=tempLegs2
  charHead3(saver)=tempHead3
  charBody3(saver)=tempBody3
  charLegs3(saver)=tempLegs3
  charPop(saver)=tempPop
  charEnd(saver)=tempEnd
  charStr(saver)=tempStr
  charSkl(saver)=tempSkl
  charAgl(saver)=tempAgl
  charFriend(saver)=fedRoster(fed,tempFriend)
  charEnemy(saver)=fedRoster(fed,tempEnemy)
  charManager(saver)=fedRoster(fed,tempManager)
  charTheme(saver)=tempTheme
  charPitch(saver)=tempPitch
  charTough(saver)=tempTough
  charCharm(saver)=tempCharm
  charHap(saver)=tempHap
  charAtt(saver)=tempAtt
  charSalary(saver)=tempSalary
  charAge(saver)=tempAge
  charContract(saver)=tempContract
  charRealFriend(saver)=tempRealFriend
  charRealEnemy(saver)=tempRealEnemy
  charLight(saver)=tempLight
  If foc=31 Then screen=4
  If foc=32 
   SaveChar() : SaveAllChars() : screen=15
   If gamestate=0 Then GetIntro(101)
  EndIf
 EndIf
End Function

;GET INTRO SEGEMENT
Function GetIntro(task)
  pChar(1)=2 : pChar(2)=20 : pChar(3)=36
  optInters=0 : optManagers=0
  optDifficulty=1 : optLength=1 : optSpeed=0
  no_wrestlers=2 : no_refs=1 : matchtype=0 : rules=0 : teams=0
  pins=0 : subs=0 : kos=0 : injs=0 : bleeds=0 : no_plays=3
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=1
  pControl(1)=3 : pControl(2)=0 : pControl(3)=0
  If task=101 Then optApron=1 : optBG=1 : optGround=1 : optRing=1 : optRailings=1 : optSigns=1 : optVideo=2
  If task=102 Then optApron=tempApron : optBG=tempBG : optGround=tempGround : optRing=tempRing : optRailings=tempRailings : optSigns=tempSigns : optVideo=tempVideo
  no_items=0 : optItems=no_itemOpts : no_weaps=0 : optWeaps=no_weapOpts : optItemLoc=1
  entAttendance=GetAttendance(fedPop(1))*2
  GetCrowd(entAttendance)
  promo=task : screen=5
End Function

;reset theme
Function PlayTheme()
     If tempTheme<0 Then tempTheme=no_themes
     If tempTheme>no_themes Then tempTheme=0
     tempPitch=8000
     If tempTheme=7 Then tempPitch=32000
     If tempTheme=21 Or tempTheme=28 Then tempPitch=11000
     StopChannel chSong
     LoopSound sTheme(tempTheme)
 	 chSong=PlaySound(sTheme(tempTheme))
 	 ChannelPitch chSong,tempPitch
End Function

;///////////////////////// 4. CREATE STYLE ///////////////////////////
Function CreateStyle(task)
 SetFont font3
 Outline("Please wait...",400,300,150,0,0,200,200,200)
 Flip
 animHead=LoadAnimImage(dirHead$(charHead1(saver)),30,30,0,HeadFlip)
 MaskImage animHead,255,0,255
 animHeadFlip=CopyImage(animHead)
 ScaleImage animHeadFlip,-1,1
 animBody=LoadAnimImage(dirBody$(charBody1(saver)),105,65,0,BodyFlip)
 MaskImage animBody,255,0,255
 animBodyFlip=CopyImage(animBody)
 ScaleImage animBodyFlip,-1,1
 animLegs=LoadAnimImage(dirLegs$(charLegs1(saver)),130,70,0,LegsFlip)
 MaskImage animLegs,255,0,255
 animLegsFlip=CopyImage(animLegs)
 ScaleImage animLegsFlip,-1,1
 wX#(1)=0 : pX#(1)=220 : pY#(1)=150 : pZ(1)=0
 wX#(2)=0 : pX#(2)=250 : pY#(2)=150 : pZ(2)=0
 animFrame=1 : animFrame2=1 : playing=0
 ;load existing styles
 If charStandStyle(saver)>0
  tempHeel=charHeel(saver)
  tempStandStyle=charStandStyle(saver)
  tempRunStyle=charRunStyle(saver)
  tempSpecialStand=charSpecialStand(saver)
  tempSpecialRun=charSpecialRun(saver)
  tempBeltStyle=charBeltStyle(saver)
  tempWeapon=charWeapon(saver)
  tempPunchStyle=charPunchStyle(saver)
  tempKickStyle=charKickStyle(saver)
  tempBigStyle=charBigStyle(saver)
  tempStompStyle=charStompStyle(saver)
  tempCrushStyle=charCrushStyle(saver)
  tempFlyStyle=charFlyStyle(saver)
  tempSplashStyle=charSplashStyle(saver)
  tempSellFrameA=charSellFrameA(saver)
  tempSellFrameB=charSellFrameB(saver)
  tempPinStyle=charPinStyle(saver)
  tempTaunt1=charTaunt1(saver)
  tempTaunt2=charTaunt2(saver)
  tempTaunt3=charTaunt3(saver)
  tempTaunt4=charTaunt4(saver)
  tempTaunt5=charTaunt5(saver)
  tempTauntX=charTauntX(saver)
  tempMovSpec=charMovSpec(saver)
  tempMovA=charMovA(saver)
  tempMovAUp=charMovAUp(saver)
  tempMovADown=charMovADown(saver)
  tempMovALeft=charMovALeft(saver)
  tempMovARight=charMovARight(saver)
  tempMovB=charMovB(saver)
  tempMovBUp=charMovBUp(saver)
  tempMovBDown=charMovBDown(saver)
  tempMovBLeft=charMovBLeft(saver)
  tempMovBRight=charMovBRight(saver)
  tempMovC=charMovC(saver)
  tempMovCUp=charMovCUp(saver)
  tempMovCDown=charMovCDown(saver)
  tempMovCLeft=charMovCLeft(saver)
  tempMovCRight=charMovCRight(saver)
  tempSubAHead=charSubAHead(saver)
  tempSubBHead=charSubBHead(saver)
  tempSubCHead=charSubCHead(saver)
  tempSubALegs=charSubALegs(saver)
  tempSubBLegs=charSubBLegs(saver)
  tempSubCLegs=charSubCLegs(saver)
 Else
  moveAccess=1
  For foc=1 To 45
   RandomMoves(foc)
  Next
  tempStandStyle=2
  tempRunStyle=1
  tempSpecialStand=3
  tempSpecialRun=6
  tempBeltStyle=2
  tempWeapon=0
  tempTaunt2=24
  tempTaunt3=25
 EndIf
 ;move editing?
 moveAccess=0
 If editing=1 Or charTrain(saver)=9 Then moveAccess=1
 ;/////
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1
 While go=0
  ;fffffffffffffffff FRAME RATE LOOP ffffffffffffffffffffffffffffffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
    ClsColor 60,0,0
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 And keytim=0 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) 
	  If foc=46 Then go=1
	 EndIf
	EndIf
	
	If keytim=0 And gotim>20
	 If KeyDown(keyProceed) Or JoyDown(1) 
	  If foc<>46 Then foc=46 : keytim=10
	 EndIf
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If foc<1 Then foc=46
	 If foc>46 Then foc=1
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(2)
	  PlaySound sMenuSelect
	  If foc=1 Then tempHeel=tempHeel-1 : keytim=10
	  If foc=2 Then tempRunStyle=tempRunStyle-1 : keytim=10
	  If foc=3 Then tempStandStyle=tempStandStyle-1 : keytim=10
	  If foc=4 Then tempSpecialRun=tempSpecialRun-1 : keytim=10
	  If foc=5 Then tempSpecialStand=tempSpecialStand-1 : keytim=10
	  If foc=6 Then tempBeltStyle=tempBeltStyle-1 : keytim=10
	  If foc=7 Then tempWeapon=tempWeapon-1 : keytim=10
	  If foc=8 Then tempPunchStyle=tempPunchStyle-1 : keytim=10
	  If foc=9 Then tempKickStyle=tempKickStyle-1 : keytim=10
	  If foc=10 Then tempBigStyle=tempBigStyle-1 : keytim=10
	  If foc=11 Then tempStompStyle=tempStompStyle-1 : keytim=10
	  If foc=12 Then tempCrushStyle=tempCrushStyle-1 : keytim=10
	  If foc=13 Then tempFlyStyle=tempFlyStyle-1 : keytim=10
	  If foc=14 Then tempSplashStyle=tempSplashStyle-1 : keytim=10
	  If foc=15 Then tempSellFrameA=tempSellFrameA-1 : keytim=10
	  If foc=16 Then tempSellFrameB=tempSellFrameB-1 : keytim=10
	  If foc=17 Then tempPinStyle=tempPinStyle-1 : keytim=10
	  If foc=18 Then tempTaunt1=tempTaunt1-1 : keytim=10
	  If foc=19 Then tempTaunt2=tempTaunt2-1 : keytim=10
	  If foc=20 Then tempTaunt3=tempTaunt3-1 : keytim=10
	  If foc=21 Then tempTaunt4=tempTaunt4-1 : keytim=10
	  If foc=22 Then tempTaunt5=tempTaunt5-1 : keytim=10
	  If foc=23 Then tempTauntX=tempTauntX-1 : keytim=10
	  If foc=24 And moveAccess=1 Then tempMovSpec=tempMovSpec-1 : keytim=10
	  If foc=25 And moveAccess=1 Then tempMovA=tempMovA-1 : keytim=10
	  If foc=26 And moveAccess=1 Then tempMovAUp=tempMovAUp-1 : keytim=10
	  If foc=27 And moveAccess=1 Then tempMovADown=tempMovADown-1 : keytim=10
	  If foc=28 And moveAccess=1 Then tempMovALeft=tempMovALeft-1 : keytim=10
	  If foc=29 And moveAccess=1 Then tempMovARight=tempMovARight-1 : keytim=10
	  If foc=30 And moveAccess=1 Then tempMovB=tempMovB-1 : keytim=10
	  If foc=31 And moveAccess=1 Then tempMovBUp=tempMovBUp-1 : keytim=10
	  If foc=32 And moveAccess=1 Then tempMovBDown=tempMovBDown-1 : keytim=10
	  If foc=33 And moveAccess=1 Then tempMovBLeft=tempMovBLeft-1 : keytim=10
	  If foc=34 And moveAccess=1 Then tempMovBRight=tempMovBRight-1 : keytim=10
	  If foc=35 And moveAccess=1 Then tempMovC=tempMovC-1 : keytim=10
	  If foc=36 And moveAccess=1 Then tempMovCUp=tempMovCUp-1 : keytim=10
	  If foc=37 And moveAccess=1 Then tempMovCDown=tempMovCDown-1 : keytim=10
	  If foc=38 And moveAccess=1 Then tempMovCLeft=tempMovCLeft-1 : keytim=10
	  If foc=39 And moveAccess=1 Then tempMovCRight=tempMovCRight-1 : keytim=10
	  If foc=40 And moveAccess=1 Then tempSubAHead=tempSubAHead-1 : keytim=10
	  If foc=41 And moveAccess=1 Then tempSubBHead=tempSubBHead-1 : keytim=10
	  If foc=42 And moveAccess=1 Then tempSubCHead=tempSubCHead-1 : keytim=10
	  If foc=43 And moveAccess=1 Then tempSubALegs=tempSubALegs-1 : keytim=10
	  If foc=44 And moveAccess=1 Then tempSubBLegs=tempSubBLegs-1 : keytim=10
	  If foc=45 And moveAccess=1 Then tempSubCLegs=tempSubCLegs-1 : keytim=10
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 Or MouseClick(1)
	  PlaySound sMenuSelect
	  If foc=1 Then tempHeel=tempHeel+1 : keytim=10
	  If foc=2 Then tempRunStyle=tempRunStyle+1 : keytim=10
	  If foc=3 Then tempStandStyle=tempStandStyle+1 : keytim=10
	  If foc=4 Then tempSpecialRun=tempSpecialRun+1 : keytim=10
	  If foc=5 Then tempSpecialStand=tempSpecialStand+1 : keytim=10
	  If foc=6 Then tempBeltStyle=tempBeltStyle+1 : keytim=10
	  If foc=7 Then tempWeapon=tempWeapon+1 : keytim=10
	  If foc=8 Then tempPunchStyle=tempPunchStyle+1 : keytim=10
	  If foc=9 Then tempKickStyle=tempKickStyle+1 : keytim=10
	  If foc=10 Then tempBigStyle=tempBigStyle+1 : keytim=10
	  If foc=11 Then tempStompStyle=tempStompStyle+1 : keytim=10
	  If foc=12 Then tempCrushStyle=tempCrushStyle+1 : keytim=10
	  If foc=13 Then tempFlyStyle=tempFlyStyle+1 : keytim=10
	  If foc=14 Then tempSplashStyle=tempSplashStyle+1 : keytim=10
	  If foc=15 Then tempSellFrameA=tempSellFrameA+1 : keytim=10
	  If foc=16 Then tempSellFrameB=tempSellFrameB+1 : keytim=10
	  If foc=17 Then tempPinStyle=tempPinStyle+1 : keytim=10
	  If foc=18 Then tempTaunt1=tempTaunt1+1 : keytim=10
	  If foc=19 Then tempTaunt2=tempTaunt2+1 : keytim=10
	  If foc=20 Then tempTaunt3=tempTaunt3+1 : keytim=10
	  If foc=21 Then tempTaunt4=tempTaunt4+1 : keytim=10
	  If foc=22 Then tempTaunt5=tempTaunt5+1 : keytim=10
	  If foc=23 Then tempTauntX=tempTauntX+1 : keytim=10
	  If foc=24 And moveAccess=1 Then tempMovSpec=tempMovSpec+1 : keytim=10
	  If foc=25 And moveAccess=1 Then tempMovA=tempMovA+1 : keytim=10
	  If foc=26 And moveAccess=1 Then tempMovAUp=tempMovAUp+1 : keytim=10
	  If foc=27 And moveAccess=1 Then tempMovADown=tempMovADown+1 : keytim=10
	  If foc=28 And moveAccess=1 Then tempMovALeft=tempMovALeft+1 : keytim=10
	  If foc=29 And moveAccess=1 Then tempMovARight=tempMovARight+1 : keytim=10
	  If foc=30 And moveAccess=1 Then tempMovB=tempMovB+1 : keytim=10
	  If foc=31 And moveAccess=1 Then tempMovBUp=tempMovBUp+1 : keytim=10
	  If foc=32 And moveAccess=1 Then tempMovBDown=tempMovBDown+1 : keytim=10
	  If foc=33 And moveAccess=1 Then tempMovBLeft=tempMovBLeft+1 : keytim=10
	  If foc=34 And moveAccess=1 Then tempMovBRight=tempMovBRight+1 : keytim=10
	  If foc=35 And moveAccess=1 Then tempMovC=tempMovC+1 : keytim=10
	  If foc=36 And moveAccess=1 Then tempMovCUp=tempMovCUp+1 : keytim=10
	  If foc=37 And moveAccess=1 Then tempMovCDown=tempMovCDown+1 : keytim=10
	  If foc=38 And moveAccess=1 Then tempMovCLeft=tempMovCLeft+1 : keytim=10
	  If foc=39 And moveAccess=1 Then tempMovCRight=tempMovCRight+1 : keytim=10
	  If foc=40 And moveAccess=1 Then tempSubAHead=tempSubAHead+1 : keytim=10
	  If foc=41 And moveAccess=1 Then tempSubBHead=tempSubBHead+1 : keytim=10
	  If foc=42 And moveAccess=1 Then tempSubCHead=tempSubCHead+1 : keytim=10
	  If foc=43 And moveAccess=1 Then tempSubALegs=tempSubALegs+1 : keytim=10
	  If foc=44 And moveAccess=1 Then tempSubBLegs=tempSubBLegs+1 : keytim=10
	  If foc=45 And moveAccess=1 Then tempSubCLegs=tempSubCLegs+1 : keytim=10
	 EndIf
	 If KeyDown(57) Or JoyDown(2) Then RandomMoves(foc) : keytim=10 : PlaySound sMenuSelect
	EndIf
	;checks
	If tempHeel<0 Then tempHeel=1
	If tempHeel>1 Then tempHeel=0
	If tempRunStyle<1 Then tempRunStyle=no_stances
	If tempRunStyle>no_stances Then tempRunStyle=1
	If tempStandStyle<1 Then tempStandStyle=no_stances
	If tempStandStyle>no_stances Then tempStandStyle=1
	If tempSpecialRun<1 Then tempSpecialRun=no_stances
	If tempSpecialRun>no_stances Then tempSpecialRun=1
	If tempSpecialStand<1 Then tempSpecialStand=no_stances
	If tempSpecialStand>no_stances Then tempSpecialStand=1
	If tempBeltStyle<1 Then tempBeltStyle=4
	If tempBeltStyle>4 Then tempBeltStyle=1
	If tempWeapon<0 Then tempWeapon=weaps_available
	If tempWeapon>weaps_available Then tempWeapon=0
	If editing=0 And fedProd(1,15)<prodTime(15) Then tempWeapon=0
	If tempPunchStyle<1 Then tempPunchStyle=no_punches
	If tempPunchStyle>no_punches Then tempPunchStyle=1
	If tempKickStyle<1 Then tempKickStyle=no_kicks
	If tempKickStyle>no_kicks Then tempKickStyle=1
	If tempBigStyle<1 Then tempBigStyle=no_bigs
	If tempBigStyle>no_bigs Then tempBigStyle=1
	If tempStompStyle<1 Then tempStompStyle=no_stomps
	If tempStompStyle>no_stomps Then tempStompStyle=1
	If tempCrushStyle<1 Then tempCrushStyle=no_crushes
	If tempCrushStyle>no_crushes Then tempCrushStyle=1
	If tempFlyStyle<1 Then tempFlyStyle=no_bigs
	If tempFlyStyle>no_bigs Then tempFlyStyle=1
	If tempSplashStyle<1 Then tempSplashStyle=no_crushes
	If tempSplashStyle>no_crushes Then tempSplashStyle=1
	If tempSellFrameA<300 Then tempSellFrameA=318
	If tempSellFrameA>318 Then tempSellFrameA=300
	If tempSellFrameB<300 Then tempSellFrameB=318
	If tempSellFrameB>318 Then tempSellFrameB=300
	If tempPinStyle<479 Then tempPinStyle=486
	If tempPinStyle>486 Then tempPinStyle=479
	If tempTaunt1<1 Then tempTaunt1=no_taunts
	If tempTaunt1>no_taunts Then tempTaunt1=1
	If tempTaunt2<1 Then tempTaunt2=no_taunts
	If tempTaunt2>no_taunts Then tempTaunt2=1
	If tempTaunt3<1 Then tempTaunt3=no_taunts
	If tempTaunt3>no_taunts Then tempTaunt3=1
	If tempTaunt4<1 Then tempTaunt4=no_taunts
	If tempTaunt4>no_taunts Then tempTaunt4=1
	If tempTaunt5<1 Then tempTaunt5=no_taunts
	If tempTaunt5>no_taunts Then tempTaunt5=1
	If tempTauntX<1 Then tempTauntX=no_taunts
	If tempTauntX>no_taunts Then tempTauntX=1
	If tempMovSpec<1 Then tempMovSpec=no_specials
	If tempMovSpec>no_specials Then tempMovSpec=1
	If tempMovA<1 Then tempMovA=no_moves
	If tempMovA>no_moves Then tempMovA=1
	If tempMovAUp<1 Then tempMovAUp=no_moves
	If tempMovAUp>no_moves Then tempMovAUp=1
	If tempMovADown<1 Then tempMovADown=no_moves
	If tempMovADown>no_moves Then tempMovADown=1
	If tempMovALeft<1 Then tempMovALeft=no_moves
	If tempMovALeft>no_moves Then tempMovALeft=1
	If tempMovARight<1 Then tempMovARight=no_moves
	If tempMovARight>no_moves Then tempMovARight=1
	If tempMovB<1 Then tempMovB=no_moves
	If tempMovB>no_moves Then tempMovB=1
	If tempMovBUp<1 Then tempMovBUp=no_moves
	If tempMovBUp>no_moves Then tempMovBUp=1
	If tempMovBDown<1 Then tempMovBDown=no_moves
	If tempMovBDown>no_moves Then tempMovBDown=1
	If tempMovBLeft<1 Then tempMovBLeft=no_moves
	If tempMovBLeft>no_moves Then tempMovBLeft=1
	If tempMovBRight<1 Then tempMovBRight=no_moves
	If tempMovBRight>no_moves Then tempMovBRight=1
	If tempMovC<1 Then tempMovC=no_moves
	If tempMovC>no_moves Then tempMovC=1
	If tempMovCUp<1 Then tempMovCUp=no_moves
	If tempMovCUp>no_moves Then tempMovCUp=1
	If tempMovCDown<1 Then tempMovCDown=no_moves
	If tempMovCDown>no_moves Then tempMovCDown=1
	If tempMovCLeft<1 Then tempMovCLeft=no_moves
	If tempMovCLeft>no_moves Then tempMovCLeft=1
	If tempMovCRight<1 Then tempMovCRight=no_moves
	If tempMovCRight>no_moves Then tempMovCRight=1
	If tempSubAHead<1 Then tempSubAHead=no_subshead
	If tempSubAHead>no_subshead Then tempSubAHead=1
	If tempSubBHead<1 Then tempSubBHead=no_subshead
	If tempSubBHead>no_subshead Then tempSubBHead=1
	If tempSubCHead<1 Then tempSubCHead=no_subshead
	If tempSubCHead>no_subshead Then tempSubCHead=1
	If tempSubALegs<1 Then tempSubALegs=no_subslegs
	If tempSubALegs>no_subslegs Then tempSubALegs=1
	If tempSubBLegs<1 Then tempSubBLegs=no_subslegs
	If tempSubBLegs>no_subslegs Then tempSubBLegs=1
	If tempSubCLegs<1 Then tempSubCLegs=no_subslegs
	If tempSubCLegs>no_subslegs Then tempSubCLegs=1
	
	;ANIMATE
	pDir(1)=0
	;get frames
	animFrame1=Stance(tempStandStyle) : animFrame2=Stance(tempStandStyle)+3
	If foc=2 Then animFrame1=Stance(tempRunStyle) : animFrame2=Stance(tempRunStyle)+2
	If foc=4 Then animFrame1=Stance(tempSpecialRun) : animFrame2=Stance(tempSpecialRun)+2
	If foc=5 Then animFrame1=Stance(tempSpecialStand) : animFrame2=Stance(tempSpecialStand)+3
	If foc=6 Then animFrame1=BeltStance(tempBeltStyle) : animFrame2=BeltStance(tempBeltStyle)+3
	If foc=7 And tempWeapon>0 Then animFrame1=weapFrame(tempWeapon) : animFrame2=weapFrame(tempWeapon)+3
	If foc=8 Then animFrame1=PunchFrameA(tempPunchStyle) : animFrame2=PunchFrameB(tempPunchStyle)
	If foc=9 Then animFrame1=KickFrameA(tempKickStyle) : animFrame2=KickFrameB(tempKickStyle)
	If foc=10 Then animFrame1=BigFrameA(tempBigStyle) : animFrame2=BigFrameB(tempBigStyle)
	If foc=11 Then animFrame1=StompFrameA(tempStompStyle) : animFrame2=StompFrameB(tempStompStyle)
	If foc=12 Then animFrame1=CrushFrameA(tempCrushStyle) : animFrame2=CrushFrameB(tempCrushStyle)
    If foc=13 Then animFrame1=BigFrameA(tempFlyStyle) : animFrame2=BigFrameB(tempFlyStyle)
	If foc=14 Then animFrame1=CrushFrameA(tempSplashStyle) : animFrame2=CrushFrameB(tempSplashStyle)
	If foc=15 Then animFrame1=349 : animFrame2=tempSellFrameA
	If foc=16 Then animFrame1=349 : animFrame2=tempSellFrameB
	If foc=17 Then animFrame1=tempPinStyle : animFrame2=tempPinStyle
	If foc=18 Then animFrame1=TauntFrameA(tempTaunt1) : animFrame2=TauntFrameB(tempTaunt1) 
	If foc=19 Then animFrame1=TauntFrameA(tempTaunt2) : animFrame2=TauntFrameB(tempTaunt2) 
	If foc=20 Then animFrame1=TauntFrameA(tempTaunt3) : animFrame2=TauntFrameB(tempTaunt3) 
	If foc=21 Then animFrame1=TauntFrameA(tempTaunt4) : animFrame2=TauntFrameB(tempTaunt4) 
	If foc=22 Then animFrame1=TauntFrameA(tempTaunt5) : animFrame2=TauntFrameB(tempTaunt5) 
	If foc=23 Then animFrame1=TauntFrameA(tempTauntX) : animFrame2=TauntFrameB(tempTauntX) 
	;loop it 
	loopTim=loopTim+1
	animFrame=animFrame1
	If loopTim>50 Then loopTim=0
	If loopTim>25 Then animFrame=animFrame2
	;move previews
	If foc=>24 And foc=<45
	 If pAnimTim(1)=0 Then pX#(1)=220 : pX#(2)=250
	 pInitX#(1)=220 : pInitY#(1)=150 : pInitDir(1)=0 : pInitZ(1)=0
	 pInitX#(2)=250 : pInitY#(2)=150 : pInitDir(2)=1 : pInitZ(1)=0
	 attSkl(1)=1000 : attStr(1)=1000 : attAgl(1)=1000
	 pGrappling(1)=2 : pWrenchTim(1)=100
	 If foc=24 Then pAnim(1)=movSpecial(tempMovSpec)
	 If foc=25 Then pAnim(1)=movNorm(tempMovA)
	 If foc=26 Then pAnim(1)=movNorm(tempMovAUp)
	 If foc=27 Then pAnim(1)=movNorm(tempMovADown)
	 If foc=28 Then pAnim(1)=movNorm(tempMovALeft)
	 If foc=29 Then pAnim(1)=movNorm(tempMovARight)
	 If foc=30 Then pAnim(1)=movNorm(tempMovB)
	 If foc=31 Then pAnim(1)=movNorm(tempMovBUp)
	 If foc=32 Then pAnim(1)=movNorm(tempMovBDown)
	 If foc=33 Then pAnim(1)=movNorm(tempMovBLeft)
	 If foc=34 Then pAnim(1)=movNorm(tempMovBRight)
	 If foc=35 Then pAnim(1)=movNorm(tempMovC)
	 If foc=36 Then pAnim(1)=movNorm(tempMovCUp)
	 If foc=37 Then pAnim(1)=movNorm(tempMovCDown)
	 If foc=38 Then pAnim(1)=movNorm(tempMovCLeft)
	 If foc=39 Then pAnim(1)=movNorm(tempMovCRight)
	 If foc=40 Then pAnim(1)=movHead(tempSubAHead)
	 If foc=41 Then pAnim(1)=movHead(tempSubBHead)
	 If foc=42 Then pAnim(1)=movHead(tempSubCHead)
	 If foc=43 Then pAnim(1)=movLegs(tempSubALegs)
	 If foc=44 Then pAnim(1)=movLegs(tempSubBLegs)
	 If foc=45 Then pAnim(1)=movLegs(tempSubCLegs)
	 Anims(1) : animFrame=pFrame(1) : animFrame2=pFrame(2)
	 pX#(1)=wX#(1)
	 pX#(2)=wX#(2)
	Else
	 pX#(1)=220 : pX#(2)=250
	EndIf
	
	;CONSTRUCT FRAME
	;talk
	 If fTalk(animFrame)=1
	  randy=Rnd(0,45)
	  If randy=0 Then TalkHead=Rnd(0,2)
	  If randy=1 Then TalkHead=0
	  fHeadF(animFrame)=TalkHead
	 EndIf
	 If pDir(1)=0
	  pHeadF(1)=fHeadF(animFrame)
	  pHeadX#(1)=pX#(1) + fHeadX#(animFrame)
	  pHeadY#(1)=pY#(1) + fHeadY#(animFrame)
	  pHeadZ(1)=pZ(1) + fHeadZ(animFrame)
	  pBodyF(1)=fBodyF(animFrame)
	  pBodyX#(1)=pX#(1) + fBodyX#(animFrame)
	  pBodyY#(1)=pY#(1) + fBodyY#(animFrame)
	  pBodyZ(1)=pZ(1) + fBodyZ(animFrame)
	  pLegsF(1)=fLegsF(animFrame)
	  pLegsX#(1)=pX#(1) + fLegsX#(animFrame)
	  pLegsY#(1)=pY#(1) + fLegsY#(animFrame)
	  pLegsZ(1)=pZ(1) + fLegsZ(animFrame)
	 Else
	  pHeadF(1)=fHeadF(animFrame)
	  pHeadX#(1)=pX#(1) - fHeadX#(animFrame)
	  pHeadY#(1)=pY#(1) + fHeadY#(animFrame)
	  pHeadZ(1)=pZ(1) + fHeadZ(animFrame)
	  pBodyF(1)=fBodyF(animFrame)
	  pBodyX#(1)=pX#(1) - fBodyX#(animFrame)
	  pBodyY#(1)=pY#(1) + fBodyY#(animFrame)
	  pBodyZ(1)=pZ(1) + fBodyZ(animFrame)
	  pLegsF(1)=fLegsF(animFrame)
	  pLegsX#(1)=pX#(1) - fLegsX#(animFrame)
	  pLegsY#(1)=pY#(1) + fLegsY#(animFrame)
	  pLegsZ(1)=pZ(1) + fLegsZ(animFrame)
	 EndIf
	 ;2nd guy
	 If pDir(2)=0
	  pHeadF(2)=fHeadF(animFrame2)
	  pHeadX#(2)=pX#(2) + fHeadX#(animFrame2)
	  pHeadY#(2)=pY#(2) + fHeadY#(animFrame2)
	  pHeadZ(2)=pZ(2) + fHeadZ(animFrame2)
	  pBodyF(2)=fBodyF(animFrame2)
	  pBodyX#(2)=pX#(2) + fBodyX#(animFrame2)
	  pBodyY#(2)=pY#(2) + fBodyY#(animFrame2)
	  pBodyZ(2)=pZ(2) + fBodyZ(animFrame2)
	  pLegsF(2)=fLegsF(animFrame2)
	  pLegsX#(2)=pX#(2) + fLegsX#(animFrame2)
	  pLegsY#(2)=pY#(2) + fLegsY#(animFrame2)
	  pLegsZ(2)=pZ(2) + fLegsZ(animFrame2)
	 Else
	  pHeadF(2)=fHeadF(animFrame2)
	  pHeadX#(2)=pX#(2) - fHeadX#(animFrame2)
	  pHeadY#(2)=pY#(2) + fHeadY#(animFrame2)
	  pHeadZ(2)=pZ(2) + fHeadZ(animFrame2)
	  pBodyF(2)=fBodyF(animFrame2)
	  pBodyX#(2)=pX#(2) - fBodyX#(animFrame2)
	  pBodyY#(2)=pY#(2) + fBodyY#(animFrame2)
	  pBodyZ(2)=pZ(2) + fBodyZ(animFrame2)
	  pLegsF(2)=fLegsF(animFrame2)
	  pLegsX#(2)=pX#(2) - fLegsX#(animFrame2)
	  pLegsY#(2)=pY#(2) + fLegsY#(animFrame2)
	  pLegsZ(2)=pZ(2) + fLegsZ(animFrame2)
	 EndIf
	 ;heel flip
	 If tempHeel=1 And pHeadF(1)=<2 Then pHeadF(1)=pHeadF(1)+3
		
  Next
  ;fffff END OF FRAME RATING ffffffffffffffffffffffffffffffffffffffffff 

  ;DISPLAY
  TileImage gFedTile
  DrawImage fedLogo(charFed(saver)),400,80
  For plane=-5 To 5
    If plane=pHeadZ(1) And pDir(1)=0 Then DrawImage animHead,pHeadX#(1),pHeadY#(1),pHeadF(1)
    If plane=pBodyZ(1) And pDir(1)=0 Then DrawImage animBody,pBodyX#(1),pBodyY#(1),pBodyF(1)
    If plane=pLegsZ(1) And pDir(1)=0 And pLegsF(1)=<LegsFlip Then DrawImage animLegs,pLegsX#(1),pLegsY#(1),pLegsF(1)
    If plane=pHeadZ(1) And pDir(1)=1 Then DrawImage animHeadFlip,pHeadX#(1),pHeadY#(1),pHeadF(1)
    If plane=pBodyZ(1) And pDir(1)=1 Then DrawImage animBodyFlip,pBodyX#(1),pBodyY#(1),pBodyF(1)
    If plane=pLegsZ(1) And pDir(1)=1 And pLegsF(1)=<LegsFlip  Then DrawImage animLegsFlip,pLegsX#(1),pLegsY#(1),pLegsF(1)
    ;2nd guy
    If foc=>24 And foc=<45
     If plane=pHeadZ(2) And pDir(2)=0 Then DrawImage animHead,pHeadX#(2),pHeadY#(2),pHeadF(2)
     If plane=pBodyZ(2) And pDir(2)=0 Then DrawImage animBody,pBodyX#(2),pBodyY#(2),pBodyF(2)
     If plane=pLegsZ(2) And pDir(2)=0 And pLegsF(2)=<LegsFlip Then DrawImage animLegs,pLegsX#(2),pLegsY#(2),pLegsF(2)
     If plane=pHeadZ(2) And pDir(2)=1 Then DrawImage animHeadFlip,pHeadX#(2),pHeadY#(2),pHeadF(2)
     If plane=pBodyZ(2) And pDir(2)=1 Then DrawImage animBodyFlip,pBodyX#(2),pBodyY#(2),pBodyF(2)
     If plane=pLegsZ(2) And pDir(2)=1 And pLegsF(2)=<LegsFlip  Then DrawImage animLegsFlip,pLegsX#(2),pLegsY#(2),pLegsF(2)
    EndIf
  Next
  ;HOTSPOTS
  If optMouse=1
   If MouseX()=>95 And MouseX()<220 And MouseY()=>249 And MouseY()<263 Then foc=1
   If MouseX()=>95 And MouseX()<220 And MouseY()=>264 And MouseY()<278 Then foc=2
   If MouseX()=>95 And MouseX()<220 And MouseY()=>279 And MouseY()<293 Then foc=3
   If MouseX()=>95 And MouseX()<220 And MouseY()=>294 And MouseY()<308 Then foc=4
   If MouseX()=>95 And MouseX()<220 And MouseY()=>309 And MouseY()<323 Then foc=5
   If MouseX()=>95 And MouseX()<220 And MouseY()=>324 And MouseY()<338 Then foc=6
   If MouseX()=>95 And MouseX()<220 And MouseY()=>339 And MouseY()<353 Then foc=7
   If MouseX()=>95 And MouseX()<220 And MouseY()=>359 And MouseY()<373 Then foc=8
   If MouseX()=>95 And MouseX()<220 And MouseY()=>374 And MouseY()<388 Then foc=9
   If MouseX()=>95 And MouseX()<220 And MouseY()=>389 And MouseY()<403 Then foc=10
   If MouseX()=>95 And MouseX()<220 And MouseY()=>404 And MouseY()<418 Then foc=11
   If MouseX()=>95 And MouseX()<220 And MouseY()=>419 And MouseY()<433 Then foc=12
   If MouseX()=>95 And MouseX()<220 And MouseY()=>434 And MouseY()<458 Then foc=13
   If MouseX()=>95 And MouseX()<220 And MouseY()=>459 And MouseY()<473 Then foc=14
   If MouseX()=>245 And MouseX()<370 And MouseY()=>284 And MouseY()<298 Then foc=15
   If MouseX()=>245 And MouseX()<370 And MouseY()=>299 And MouseY()<313 Then foc=16
   If MouseX()=>245 And MouseX()<370 And MouseY()=>314 And MouseY()<328 Then foc=17
   If MouseX()=>245 And MouseX()<370 And MouseY()=>334 And MouseY()<348 Then foc=18
   If MouseX()=>245 And MouseX()<370 And MouseY()=>349 And MouseY()<363 Then foc=19
   If MouseX()=>245 And MouseX()<370 And MouseY()=>364 And MouseY()<378 Then foc=20
   If MouseX()=>245 And MouseX()<370 And MouseY()=>379 And MouseY()<393 Then foc=21
   If MouseX()=>245 And MouseX()<370 And MouseY()=>394 And MouseY()<408 Then foc=22
   If MouseX()=>245 And MouseX()<370 And MouseY()=>409 And MouseY()<423 Then foc=23
   If MouseX()=>415 And MouseX()<700 And MouseY()=>149 And MouseY()<163 Then foc=24
   If MouseX()=>415 And MouseX()<700 And MouseY()=>169 And MouseY()<183 Then foc=25
   If MouseX()=>415 And MouseX()<700 And MouseY()=>184 And MouseY()<198 Then foc=26
   If MouseX()=>415 And MouseX()<700 And MouseY()=>199 And MouseY()<213 Then foc=27
   If MouseX()=>415 And MouseX()<700 And MouseY()=>214 And MouseY()<228 Then foc=28
   If MouseX()=>415 And MouseX()<700 And MouseY()=>229 And MouseY()<243 Then foc=29
   If MouseX()=>415 And MouseX()<700 And MouseY()=>249 And MouseY()<263 Then foc=30
   If MouseX()=>415 And MouseX()<700 And MouseY()=>264 And MouseY()<278 Then foc=31
   If MouseX()=>415 And MouseX()<700 And MouseY()=>279 And MouseY()<293 Then foc=32
   If MouseX()=>415 And MouseX()<700 And MouseY()=>294 And MouseY()<308 Then foc=33
   If MouseX()=>415 And MouseX()<700 And MouseY()=>309 And MouseY()<323 Then foc=34 
   If MouseX()=>415 And MouseX()<700 And MouseY()=>329 And MouseY()<343 Then foc=35
   If MouseX()=>415 And MouseX()<700 And MouseY()=>344 And MouseY()<358 Then foc=36
   If MouseX()=>415 And MouseX()<700 And MouseY()=>359 And MouseY()<373 Then foc=37
   If MouseX()=>415 And MouseX()<700 And MouseY()=>374 And MouseY()<388 Then foc=38
   If MouseX()=>415 And MouseX()<700 And MouseY()=>389 And MouseY()<403 Then foc=39
   If MouseX()=>415 And MouseX()<700 And MouseY()=>409 And MouseY()<423 Then foc=40
   If MouseX()=>415 And MouseX()<700 And MouseY()=>424 And MouseY()<438 Then foc=41
   If MouseX()=>415 And MouseX()<700 And MouseY()=>439 And MouseY()<453 Then foc=42
   If MouseX()=>415 And MouseX()<700 And MouseY()=>459 And MouseY()<473 Then foc=43
   If MouseX()=>415 And MouseX()<700 And MouseY()=>474 And MouseY()<488 Then foc=44
   If MouseX()=>415 And MouseX()<700 And MouseY()=>489 And MouseY()<503 Then foc=45
   If MouseX()=>415 And MouseX()<600 And MouseY()=>509 And MouseY()<523 Then foc=46
  EndIf
  ;TEXT
  SetFont font1
  ;column1
  If foc=1 Then Color 255,0,0 Else Color 155,155,155
  Text 100,250,"Style: "+textHeel$(tempHeel)
  If foc=2 Then Color 255,0,0 Else Color 155,155,155
  Text 100,265,"Run: "+tempRunStyle
  If foc=3 Then Color 255,0,0 Else Color 155,155,155
  Text 100,280,"Stand: "+tempStandStyle
  If foc=4 Then Color 255,0,0 Else Color 155,155,155
  Text 100,295,"Special Run: "+tempSpecialRun
  If foc=5 Then Color 255,0,0 Else Color 155,155,155
  Text 100,310,"Special Stand: "+tempSpecialStand
  If foc=6 Then Color 255,0,0 Else Color 155,155,155
  Text 100,325,"Belt Carry: "+tempBeltStyle
  If foc=7 Then Color 255,0,0 Else Color 155,155,155
  Text 100,340,"Weapon: "+weapName$(tempWeapon)
  If foc=8 Then Color 255,0,0 Else Color 155,155,155
  Text 100,360,"Punch: "+tempPunchStyle
  If foc=9 Then Color 255,0,0 Else Color 155,155,155
  Text 100,375,"Kick: "+tempKickStyle
  If foc=10 Then Color 255,0,0 Else Color 155,155,155
  Text 100,390,"Big Attack: "+tempBigStyle
  If foc=11 Then Color 255,0,0 Else Color 155,155,155
  Text 100,405,"Stomp: "+tempStompStyle
  If foc=12 Then Color 255,0,0 Else Color 155,155,155
  Text 100,420,"Crush: "+tempCrushStyle
  If foc=13 Then Color 255,0,0 Else Color 155,155,155
  Text 100,435,"Flying Attack: "+tempFlyStyle
  If foc=14 Then Color 255,0,0 Else Color 155,155,155
  Text 100,450,"Flying Crush: "+tempSplashStyle
  ;column2
  If foc=15 Then Color 255,0,0 Else Color 155,155,155
  Text 250,285,"Punch Sell: "+(tempSellFrameA-300)
  If foc=16 Then Color 255,0,0 Else Color 155,155,155
  Text 250,300,"Kick Sell: "+(tempSellFrameB-300)
  If foc=17 Then Color 255,0,0 Else Color 155,155,155
  Text 250,315,"Unique Pin: "+(tempPinStyle-478)
  If foc=18 Then Color 255,0,0 Else Color 155,155,155
  Text 250,335,"Main Taunt: "+tempTaunt1
  If foc=19 Then Color 255,0,0 Else Color 155,155,155
  Text 250,350,"Left Taunt: "+tempTaunt2
  If foc=20 Then Color 255,0,0 Else Color 155,155,155
  Text 250,365,"Right Taunt: "+tempTaunt3
  If foc=21 Then Color 255,0,0 Else Color 155,155,155
  Text 250,380,"Up Taunt: "+tempTaunt4
  If foc=22 Then Color 255,0,0 Else Color 155,155,155
  Text 250,395,"Down Taunt: "+tempTaunt5
  If foc=23 Then Color 255,0,0 Else Color 155,155,155
  Text 250,410,"Special Taunt: "+tempTauntX
  ;column3
  If foc=24 Then Color 255,0,0 Else Color 155,155,155
  Text 420,150,"Special Move: "+movName$(movSpecial(tempMovSpec))
  If foc=25 Then Color 255,0,0 Else Color 155,155,155
  Text 420,170,"Grappling Move A: "+movName$(movNorm(tempMovA))
  If foc=26 Then Color 255,0,0 Else Color 155,155,155
  Text 420,185,"Grappling Move A Up: "+movName$(movNorm(tempMovAUp))
  If foc=27 Then Color 255,0,0 Else Color 155,155,155
  Text 420,200,"Grappling Move A Down: "+movName$(movNorm(tempMovADown))
  If foc=28 Then Color 255,0,0 Else Color 155,155,155
  Text 420,215,"Grappling Move A Left: "+movName$(movNorm(tempMovALeft))
  If foc=29 Then Color 255,0,0 Else Color 155,155,155
  Text 420,230,"Grappling Move A Right: "+movName$(movNorm(tempMovARight))
  If foc=30 Then Color 255,0,0 Else Color 155,155,155
  Text 420,250,"Grappling Move B: "+movName$(movNorm(tempMovB))
  If foc=31 Then Color 255,0,0 Else Color 155,155,155
  Text 420,265,"Grappling Move B Up: "+movName$(movNorm(tempMovBUp))
  If foc=32 Then Color 255,0,0 Else Color 155,155,155
  Text 420,280,"Grappling Move B Down: "+movName$(movNorm(tempMovBDown))
  If foc=33 Then Color 255,0,0 Else Color 155,155,155
  Text 420,295,"Grappling Move B Left: "+movName$(movNorm(tempMovBLeft))
  If foc=34 Then Color 255,0,0 Else Color 155,155,155
  Text 420,310,"Grappling Move B Right: "+movName$(movNorm(tempMovBRight))
  If foc=35 Then Color 255,0,0 Else Color 155,155,155
  Text 420,330,"Grappling Move C: "+movName$(movNorm(tempMovC))
  If foc=36 Then Color 255,0,0 Else Color 155,155,155
  Text 420,345,"Grappling Move C Up: "+movName$(movNorm(tempMovCUp))
  If foc=37 Then Color 255,0,0 Else Color 155,155,155
  Text 420,360,"Grappling Move C Down: "+movName$(movNorm(tempMovCDown))
  If foc=38 Then Color 255,0,0 Else Color 155,155,155
  Text 420,375,"Grappling Move C Left: "+movName$(movNorm(tempMovCLeft))
  If foc=39 Then Color 255,0,0 Else Color 155,155,155
  Text 420,390,"Grappling Move C Right: "+movName$(movNorm(tempMovCRight))
  If foc=40 Then Color 255,0,0 Else Color 155,155,155
  Text 420,410,"Ground Head Move A: "+movName$(movHead(tempSubAHead))
  If foc=41 Then Color 255,0,0 Else Color 155,155,155
  Text 420,425,"Ground Head Move B: "+movName$(movHead(tempSubBHead))
  If foc=42 Then Color 255,0,0 Else Color 155,155,155
  Text 420,440,"Ground Head Move C: "+movName$(movHead(tempSubCHead))
  If foc=43 Then Color 255,0,0 Else Color 155,155,155
  Text 420,460,"Ground Legs Move A: "+movName$(movLegs(tempSubALegs))
  If foc=44 Then Color 255,0,0 Else Color 155,155,155
  Text 420,475,"Ground Legs Move B: "+movName$(movLegs(tempSubBLegs))
  If foc=45 Then Color 255,0,0 Else Color 155,155,155
  Text 420,490,"Ground Legs Move C: "+movName$(movLegs(tempSubCLegs))
  If foc=46 Then Color 255,0,0 Else Color 155,155,155
  Text 420,510,"SAVE & EXIT"
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select option, LEFT/RIGHT=Adjust value, ENTER=Proceed, SPACE=Randomize, ESC=Exit",1,1
  If moveAccess=0 And foc=>24 And foc=<45
   Color 0,0,Rnd(120,230)
   Text 420,125,"Moves can only be changed through TRAINING!"
  EndIf
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip
  Screenshot()	

 Wend
 FreeTimer(timer)
 SetFont font3
 Outline("Saving...",400,300,150,0,0,200,200,200)
 Flip
 FreeImage animHead
 FreeImage animBody
 FreeImage animLegs
 If go=-1 
  PlaySound sMenuBack
  If editing=0 Then screen=22 Else screen=3
 EndIf
 ;save
 If go=1
   PlaySound sMenuGo
   If editing=0 And charTrain(saver)=9 Then charTrain(saver)=1
   If tempHeel<>charHeel(saver) Then charStyleChange(saver)=4
   charHeel(saver)=tempHeel
   charRunStyle(saver)=tempRunStyle
   charStandStyle(saver)=tempStandStyle
   charSpecialRun(saver)=tempSpecialRun
   charSpecialStand(saver)=tempSpecialStand
   charBeltStyle(saver)=tempBeltStyle
   charWeapon(saver)=tempWeapon
   charPunchStyle(saver)=tempPunchStyle
   charKickStyle(saver)=tempKickStyle
   charBigStyle(saver)=tempBigStyle
   charStompStyle(saver)=tempStompStyle
   charCrushStyle(saver)=tempCrushStyle
   charFlyStyle(saver)=tempFlyStyle
   charSplashStyle(saver)=tempSplashStyle
   charSellFrameA(saver)=tempSellFrameA
   charSellFrameB(saver)=tempSellFrameB
   charPinStyle(saver)=tempPinStyle
   charTaunt1(saver)=tempTaunt1
   charTaunt2(saver)=tempTaunt2
   charTaunt3(saver)=tempTaunt3
   charTaunt4(saver)=tempTaunt4
   charTaunt5(saver)=tempTaunt5
   charTauntX(saver)=tempTauntX
   charMovSpec(saver)=tempMovSpec
   charMovA(saver)=tempMovA
   charMovAUp(saver)=tempMovAUp
   charMovADown(saver)=tempMovADown
   charMovALeft(saver)=tempMovALeft
   charMovARight(saver)=tempMovARight
   charMovB(saver)=tempMovB
   charMovBUp(saver)=tempMovBUp
   charMovBDown(saver)=tempMovBDown
   charMovBLeft(saver)=tempMovBLeft
   charMovBRight(saver)=tempMovBRight
   charMovC(saver)=tempMovC
   charMovCUp(saver)=tempMovCUp
   charMovCDown(saver)=tempMovCDown
   charMovCLeft(saver)=tempMovCLeft
   charMovCRight(saver)=tempMovCRight
   charSubAHead(saver)=tempSubAHead
   charSubBHead(saver)=tempSubBHead
   charSubCHead(saver)=tempSubCHead
   charSubALegs(saver)=tempSubALegs
   charSubBLegs(saver)=tempSubBLegs
   charSubCLegs(saver)=tempSubCLegs
  SaveChar()
  SaveAllChars()
  If editing=0 Then screen=18 Else screen=15
  If gamestate=0 Then GetIntro(101)
 EndIf
 If task=1 Then screen=20
End Function

Function RandomMoves(foc)
  If foc=1 Then tempHeel=Rnd(0,1)
  If foc=3 Then tempStandStyle=Rnd(1,no_stances)
  If foc=2 Then tempRunStyle=Rnd(1,no_stances)
  If foc=5 Then tempSpecialStand=Rnd(1,no_stances)
  If foc=4 Then tempSpecialRun=Rnd(1,no_stances)
  If foc=6 Then tempBeltStyle=Rnd(1,4)
  If foc=7 Then tempWeapon=Rnd(0,weaps_available)
  If foc=8 Then tempPunchStyle=Rnd(1,no_punches)
  If foc=9 Then tempKickStyle=Rnd(1,no_kicks)
  If foc=10 Then tempBigStyle=Rnd(1,no_bigs)
  If foc=11 Then tempStompStyle=Rnd(1,no_stomps)
  If foc=12 Then tempCrushStyle=Rnd(1,no_crushes)
  If foc=13 Then tempFlyStyle=Rnd(1,no_bigs)
  If foc=14 Then tempSplashStyle=Rnd(1,no_crushes)
  If foc=15 Then tempSellFrameA=Rnd(300,318)
  If foc=16 Then tempSellFrameB=Rnd(300,318)
  If foc=17 Then tempPinStyle=Rnd(479,486)
  If foc=18 Then tempTaunt1=Rnd(1,no_taunts)
  If foc=19 Then tempTaunt2=Rnd(1,no_taunts)
  If foc=20 Then tempTaunt3=Rnd(1,no_taunts)
  If foc=21 Then tempTaunt4=Rnd(1,no_taunts)
  If foc=22 Then tempTaunt5=Rnd(1,no_taunts)
  If foc=23 Then tempTauntX=Rnd(1,no_taunts)
  If moveAccess=1
   If foc=24 Then tempMovSpec=Rnd(1,no_specials)
   If foc=25 Then tempMovA=Rnd(1,no_moves)
   If foc=26 Then tempMovAUp=Rnd(1,no_moves)
   If foc=27 Then tempMovADown=Rnd(1,no_moves)
   If foc=28 Then tempMovALeft=Rnd(1,no_moves)
   If foc=29 Then tempMovARight=Rnd(1,no_moves)
   If foc=30 Then tempMovB=Rnd(1,no_moves)
   If foc=31 Then tempMovBUp=Rnd(1,no_moves)
   If foc=32 Then tempMovBDown=Rnd(1,no_moves)
   If foc=33 Then tempMovBLeft=Rnd(1,no_moves)
   If foc=34 Then tempMovBRight=Rnd(1,no_moves)
   If foc=35 Then tempMovC=Rnd(1,no_moves)
   If foc=36 Then tempMovCUp=Rnd(1,no_moves)
   If foc=37 Then tempMovCDown=Rnd(1,no_moves)
   If foc=38 Then tempMovCLeft=Rnd(1,no_moves)
   If foc=39 Then tempMovCRight=Rnd(1,no_moves)
   If foc=40 Then tempSubAHead=Rnd(1,no_subshead)
   If foc=41 Then tempSubBHead=Rnd(1,no_subshead)
   If foc=42 Then tempSubCHead=Rnd(1,no_subshead)
   If foc=43 Then tempSubALegs=Rnd(1,no_subslegs)
   If foc=44 Then tempSubBLegs=Rnd(1,no_subslegs)
   If foc=45 Then tempSubCLegs=Rnd(1,no_subslegs)
  EndIf
End Function

;///////////////////// SAVE WRESTLERS ///////////////////////////////
Function SaveChar()
  fileout=WriteFile("data/wrestler"+saver+".dat")
   ;-----------1
   WriteString fileout,charName$(saver)
   WriteInt fileout,charHead1(saver)
   WriteInt fileout,charBody1(saver)
   WriteInt fileout,charLegs1(saver)
   WriteInt fileout,charHead2(saver)
   WriteInt fileout,charBody2(saver)
   WriteInt fileout,charLegs2(saver)
   WriteInt fileout,charPop(saver)
   WriteInt fileout,charEnd(saver)
   WriteInt fileout,charStr(saver)
   WriteInt fileout,charSkl(saver)
   WriteInt fileout,charAgl(saver)
   WriteInt fileout,charFriend(saver)
   WriteInt fileout,charEnemy(saver)
   WriteInt fileout,charManager(saver)
   WriteInt fileout,charTheme(saver)
   WriteInt fileout,charPitch(saver)
   ;-----------2
   WriteInt fileout,charHeel(saver)
   WriteInt fileout,charRunStyle(saver)
   WriteInt fileout,charStandStyle(saver)
   WriteInt fileout,charSpecialRun(saver)
   WriteInt fileout,charSpecialStand(saver)
   WriteInt fileout,charBeltStyle(saver)
   WriteInt fileout,charWeapon(saver)
   WriteInt fileout,charPunchStyle(saver)
   WriteInt fileout,charKickStyle(saver)
   WriteInt fileout,charBigStyle(saver)
   WriteInt fileout,charStompStyle(saver)
   WriteInt fileout,charCrushStyle(saver)
   WriteInt fileout,charFlyStyle(saver)
   WriteInt fileout,charSplashStyle(saver)
   WriteInt fileout,charSellFrameA(saver)
   WriteInt fileout,charSellFrameB(saver)
   WriteInt fileout,charPinStyle(saver)
   WriteInt fileout,charTaunt1(saver)
   WriteInt fileout,charTaunt2(saver)
   WriteInt fileout,charTaunt3(saver)
   WriteInt fileout,charTaunt4(saver)
   WriteInt fileout,charTaunt5(saver)
   WriteInt fileout,charTauntX(saver)
   WriteInt fileout,charMovSpec(saver)
   WriteInt fileout,charMovA(saver)
   WriteInt fileout,charMovAUp(saver)
   WriteInt fileout,charMovADown(saver)
   WriteInt fileout,charMovALeft(saver)
   WriteInt fileout,charMovARight(saver)
   WriteInt fileout,charMovB(saver)
   WriteInt fileout,charMovBUp(saver)
   WriteInt fileout,charMovBDown(saver)
   WriteInt fileout,charMovBLeft(saver)
   WriteInt fileout,charMovBRight(saver)
   WriteInt fileout,charMovC(saver)
   WriteInt fileout,charMovCUp(saver)
   WriteInt fileout,charMovCDown(saver)
   WriteInt fileout,charMovCLeft(saver)
   WriteInt fileout,charMovCRight(saver)
   WriteInt fileout,charSubAHead(saver)
   WriteInt fileout,charSubBHead(saver)
   WriteInt fileout,charSubCHead(saver)
   WriteInt fileout,charSubALegs(saver)
   WriteInt fileout,charSubBLegs(saver)
   WriteInt fileout,charSubCLegs(saver)
   WriteInt fileout,charHead3(saver)
   WriteInt fileout,charBody3(saver)
   WriteInt fileout,charLegs3(saver)  
   ;---------------3
   WriteInt fileout,charFed(saver)
   WriteInt fileout,charTough(saver)
   WriteInt fileout,charCharm(saver)
   WriteInt fileout,charHap(saver)
   WriteInt fileout,charAtt(saver)
   WriteInt fileout,charSalary(saver)
   WriteInt fileout,charAge(saver)
   WriteInt fileout,charContract(saver)
   WriteInt fileout,charHealth(saver)
   WriteInt fileout,charInjury(saver)
   WriteInt fileout,charVacant(saver)
   WriteInt fileout,charTrain(saver)
   WriteInt fileout,charRealFriend(saver)
   WriteInt fileout,charRealEnemy(saver)
   WriteInt fileout,charWorked(saver)
   WriteInt fileout,charMatches(saver)
   WriteInt fileout,charLight(saver)
   ;-------------- old training values
   WriteInt fileout,charOldEnd(saver)
   WriteInt fileout,charOldStr(saver)
   WriteInt fileout,charOldSkl(saver)
   WriteInt fileout,charOldAgl(saver)
   WriteInt fileout,charOldCharm(saver)
   WriteInt fileout,charOldTough(saver)
   ;------------- misc
   WriteInt fileout,charRoided(saver)
   WriteInt fileout,charArrived(saver)
   WriteInt fileout,charCostumeChange(saver)
   WriteInt fileout,charStyleChange(saver)
  CloseFile(fileout)
  ;increment roster
  If saver=no_chars+1
    charArrived(saver)=1
 	no_chars=no_chars+1
    fedSize(fed)=fedSize(fed)+1
    fedRoster(fed,fedSize(fed))=saver
	SaveFeds()
  EndIf
End Function

;SAVE ALL CHARACTERS
Function SaveAllChars()
 For saver=1 To no_chars
  If charTrain(saver)>0 And charInjury(saver)>0 Then StopTraining(saver)
  CheckAttributes(saver)
  SaveChar()
 Next
End Function

;CHECK NEW ATTRIBUTE LIMITS
Function CheckAttributes(guy)
	If charPop(guy)<1 Then charPop(guy)=1
	If charPop(guy)>99 Then charPop(guy)=99
    If charEnd(guy)<1 Then charEnd(guy)=1
	If charEnd(guy)>99 Then charEnd(guy)=99
	If charStr(guy)<1 Then charStr(guy)=1
	If charStr(guy)>99 Then charStr(guy)=99
	If charSkl(guy)<1 Then charSkl(guy)=1
	If charSkl(guy)>99 Then charSkl(guy)=99
	If charAgl(guy)<1 Then charAgl(guy)=1
	If charAgl(guy)>99 Then charAgl(guy)=99
	If charCharm(guy)<1 Then charCharm(guy)=1
	If charCharm(guy)>99 Then charCharm(guy)=99
	If charTough(guy)<1 Then charTough(guy)=1
	If charTough(guy)>99 Then charTough(guy)=99
	If charHap(guy)<1 Then charHap(guy)=1
	If charHap(guy)>99 Then charHap(guy)=99
	If charAtt(guy)<1 Then charAtt(guy)=1
	If charAtt(guy)>99 Then charAtt(guy)=99
	;relationships
	If charRealFriend(guy)=guy Then charRealFriend(guy)=0
	If charRealEnemy(guy)=guy Then charRealEnemy(guy)=0
End Function

;///////////////////// LOAD WRESTLERS ///////////////////////////////
Function LoadChars()
  charName$(0)="Nobody"
  For loader=1 To no_chars
   filein=ReadFile("data/wrestler"+loader+".dat")
   ;-----------1
   charName$(loader)=ReadString(filein)
   charHead1(loader)=ReadInt(filein)
   charBody1(loader)=ReadInt(filein)
   charLegs1(loader)=ReadInt(filein)
   charHead2(loader)=ReadInt(filein)
   charBody2(loader)=ReadInt(filein)
   charLegs2(loader)=ReadInt(filein)
   charPop(loader)=ReadInt(filein)
   charEnd(loader)=ReadInt(filein)
   charStr(loader)=ReadInt(filein)
   charSkl(loader)=ReadInt(filein)
   charAgl(loader)=ReadInt(filein)
   charFriend(loader)=ReadInt(filein)
   charEnemy(loader)=ReadInt(filein)
   charManager(loader)=ReadInt(filein)
   charTheme(loader)=ReadInt(filein)
   charPitch(loader)=ReadInt(filein)
   ;-----------2
   charHeel(loader)=ReadInt(filein)
   charRunStyle(loader)=ReadInt(filein)
   charStandStyle(loader)=ReadInt(filein)
   charSpecialRun(loader)=ReadInt(filein)
   charSpecialStand(loader)=ReadInt(filein)
   charBeltStyle(loader)=ReadInt(filein)
   charWeapon(loader)=ReadInt(filein)
   charPunchStyle(loader)=ReadInt(filein)
   charKickStyle(loader)=ReadInt(filein)
   charBigStyle(loader)=ReadInt(filein)
   charStompStyle(loader)=ReadInt(filein)
   charCrushStyle(loader)=ReadInt(filein)
   If charCrushStyle(loader)>no_crushes Then charCrushStyle(loader)=no_crushes
   charFlyStyle(loader)=ReadInt(filein)
   charSplashStyle(loader)=ReadInt(filein)
   charSellFrameA(loader)=ReadInt(filein)
   charSellFrameB(loader)=ReadInt(filein)
   charPinStyle(loader)=ReadInt(filein)
   charTaunt1(loader)=ReadInt(filein)
   charTaunt2(loader)=ReadInt(filein)
   charTaunt3(loader)=ReadInt(filein)
   charTaunt4(loader)=ReadInt(filein)
   charTaunt5(loader)=ReadInt(filein)
   charTauntX(loader)=ReadInt(filein)
   charMovSpec(loader)=ReadInt(filein)
   charMovA(loader)=ReadInt(filein)
   charMovAUp(loader)=ReadInt(filein)
   charMovADown(loader)=ReadInt(filein)
   charMovALeft(loader)=ReadInt(filein)
   charMovARight(loader)=ReadInt(filein)
   charMovB(loader)=ReadInt(filein)
   charMovBUp(loader)=ReadInt(filein)
   charMovBDown(loader)=ReadInt(filein)
   charMovBLeft(loader)=ReadInt(filein)
   charMovBRight(loader)=ReadInt(filein)
   charMovC(loader)=ReadInt(filein)
   charMovCUp(loader)=ReadInt(filein)
   charMovCDown(loader)=ReadInt(filein)
   charMovCLeft(loader)=ReadInt(filein)
   charMovCRight(loader)=ReadInt(filein)
   charSubAHead(loader)=ReadInt(filein)
   charSubBHead(loader)=ReadInt(filein)
   charSubCHead(loader)=ReadInt(filein)
   charSubALegs(loader)=ReadInt(filein)
   charSubBLegs(loader)=ReadInt(filein)
   charSubCLegs(loader)=ReadInt(filein) 
   charHead3(loader)=ReadInt(filein)
   charBody3(loader)=ReadInt(filein)
   charLegs3(loader)=ReadInt(filein) 
   ;---------------3
   charFed(loader)=ReadInt(filein) 
   charTough(loader)=ReadInt(filein) 
   charCharm(loader)=ReadInt(filein) 
   charHap(loader)=ReadInt(filein) 
   charAtt(loader)=ReadInt(filein) 
   charSalary(loader)=ReadInt(filein) 
   charAge(loader)=ReadInt(filein) 
   charContract(loader)=ReadInt(filein) 
   charHealth(loader)=ReadInt(filein) 
   charInjury(loader)=ReadInt(filein) 
   charVacant(loader)=ReadInt(filein) 
   charTrain(loader)=ReadInt(filein) 
   charRealFriend(loader)=ReadInt(filein) 
   charRealEnemy(loader)=ReadInt(filein) 
   charWorked(loader)=ReadInt(filein)
   charMatches(loader)=ReadInt(filein)
   charLight(loader)=ReadInt(filein)
   ;--------- training values
   charOldEnd(loader)=ReadInt(filein)
   charOldStr(loader)=ReadInt(filein)
   charOldSkl(loader)=ReadInt(filein)
   charOldAgl(loader)=ReadInt(filein)
   charOldCharm(loader)=ReadInt(filein)
   charOldTough(loader)=ReadInt(filein)
   ;------------ misc
   charRoided(loader)=ReadInt(filein)
   charArrived(loader)=ReadInt(filein)
   charCostumeChange(loader)=ReadInt(filein)
   charStyleChange(loader)=ReadInt(filein)
  CloseFile(filein)
  ;check imports
  If charAge(loader)=0
   charTough(loader)=Rnd(20,90) 
   charCharm(loader)=Rnd(20,90)
   charHap(loader)=Rnd(50,90)
   charAtt(loader)=Rnd(20,90) 
   charSalary(loader)=(Rnd(0,50))*100
   charAge(loader)=Rnd(16,35) 
   charContract(loader)=Rnd(0,30)
   charHealth(loader)=200
   charInjury(loader)=0 
   charVacant(loader)=0 
   charTrain(loader)=0
   charRealFriend(loader)=Rnd(1,no_chars)
   charRealEnemy(loader)=Rnd(1,no_chars)
   charWorked(loader)=1
   charMatches(loader)=0
   charLight(loader)=Rnd(0,9)
   charOldEnd(loader)=charEnd(loader)
   charOldStr(loader)=charStr(loader)
   charOldSkl(loader)=charSkl(loader)
   charOldAgl(loader)=charAgl(loader)
   charOldCharm(loader)=charCharm(loader)
   charOldTough(loader)=charTough(loader)
   charRoided(loader)=0
   charArrived(loader)=1
  EndIf
  Next
End Function

;///////////////////// RESET WRESTLERS ///////////////////////////////
Function ResetChars()
  For loader=1 To no_chars
  filein=ReadFile("data/reset/wrestler"+loader+".dat")
  If filein>0 And resWrestlers=0
   ;-----------1
   charName$(loader)=ReadString(filein)
   charHead1(loader)=ReadInt(filein)
   charBody1(loader)=ReadInt(filein)
   charLegs1(loader)=ReadInt(filein)
   charHead2(loader)=ReadInt(filein)
   charBody2(loader)=ReadInt(filein)
   charLegs2(loader)=ReadInt(filein)
   charPop(loader)=ReadInt(filein)
   charEnd(loader)=ReadInt(filein)
   charStr(loader)=ReadInt(filein)
   charSkl(loader)=ReadInt(filein)
   charAgl(loader)=ReadInt(filein)
   charFriend(loader)=ReadInt(filein)
   charEnemy(loader)=ReadInt(filein)
   charManager(loader)=ReadInt(filein)
   charTheme(loader)=ReadInt(filein)
   charPitch(loader)=ReadInt(filein)
   ;-----------2
   charHeel(loader)=ReadInt(filein)
   charRunStyle(loader)=ReadInt(filein)
   charStandStyle(loader)=ReadInt(filein)
   charSpecialRun(loader)=ReadInt(filein)
   charSpecialStand(loader)=ReadInt(filein)
   charBeltStyle(loader)=ReadInt(filein)
   charWeapon(loader)=ReadInt(filein)
   charPunchStyle(loader)=ReadInt(filein)
   charKickStyle(loader)=ReadInt(filein)
   charBigStyle(loader)=ReadInt(filein)
   charStompStyle(loader)=ReadInt(filein)
   charCrushStyle(loader)=ReadInt(filein)
   If charCrushStyle(loader)>no_crushes Then charCrushStyle(loader)=no_crushes
   charFlyStyle(loader)=ReadInt(filein)
   charSplashStyle(loader)=ReadInt(filein)
   charSellFrameA(loader)=ReadInt(filein)
   charSellFrameB(loader)=ReadInt(filein)
   charPinStyle(loader)=ReadInt(filein)
   charTaunt1(loader)=ReadInt(filein)
   charTaunt2(loader)=ReadInt(filein)
   charTaunt3(loader)=ReadInt(filein)
   charTaunt4(loader)=ReadInt(filein)
   charTaunt5(loader)=ReadInt(filein)
   charTauntX(loader)=ReadInt(filein)
   charMovSpec(loader)=ReadInt(filein)
   charMovA(loader)=ReadInt(filein)
   charMovAUp(loader)=ReadInt(filein)
   charMovADown(loader)=ReadInt(filein)
   charMovALeft(loader)=ReadInt(filein)
   charMovARight(loader)=ReadInt(filein)
   charMovB(loader)=ReadInt(filein)
   charMovBUp(loader)=ReadInt(filein)
   charMovBDown(loader)=ReadInt(filein)
   charMovBLeft(loader)=ReadInt(filein)
   charMovBRight(loader)=ReadInt(filein)
   charMovC(loader)=ReadInt(filein)
   charMovCUp(loader)=ReadInt(filein)
   charMovCDown(loader)=ReadInt(filein)
   charMovCLeft(loader)=ReadInt(filein)
   charMovCRight(loader)=ReadInt(filein)
   charSubAHead(loader)=ReadInt(filein)
   charSubBHead(loader)=ReadInt(filein)
   charSubCHead(loader)=ReadInt(filein)
   charSubALegs(loader)=ReadInt(filein)
   charSubBLegs(loader)=ReadInt(filein)
   charSubCLegs(loader)=ReadInt(filein) 
   charHead3(loader)=ReadInt(filein)
   charBody3(loader)=ReadInt(filein)
   charLegs3(loader)=ReadInt(filein) 
   ;---------------3
   If resRosters=1 Then charFed(loader)=ReadInt(filein) Else void=ReadInt(filein)
   charTough(loader)=ReadInt(filein) 
   charCharm(loader)=ReadInt(filein) 
   charHap(loader)=ReadInt(filein) 
   charAtt(loader)=ReadInt(filein) 
   charSalary(loader)=ReadInt(filein) 
   charAge(loader)=ReadInt(filein) 
   charContract(loader)=ReadInt(filein) 
   charHealth(loader)=ReadInt(filein) 
   charInjury(loader)=ReadInt(filein) 
   charVacant(loader)=ReadInt(filein) 
   charTrain(loader)=ReadInt(filein) 
   charRealFriend(loader)=ReadInt(filein) 
   charRealEnemy(loader)=ReadInt(filein) 
   charWorked(loader)=ReadInt(filein)
   charMatches(loader)=ReadInt(filein)
   charLight(loader)=ReadInt(filein)
   ;--------- training values
   charOldEnd(loader)=ReadInt(filein)
   charOldStr(loader)=ReadInt(filein)
   charOldSkl(loader)=ReadInt(filein)
   charOldAgl(loader)=ReadInt(filein)
   charOldCharm(loader)=ReadInt(filein)
   charOldTough(loader)=ReadInt(filein)
   ;------------ misc
   charRoided(loader)=ReadInt(filein)
   charArrived(loader)=ReadInt(filein)
   charCostumeChange(loader)=ReadInt(filein)
   charStyleChange(loader)=ReadInt(filein)
  CloseFile(filein)
  EndIf ;if file exists!
  If resWrestlers=0 Then charMatches(loader)=0
  If resWrestlers=1
   charInjury(loader)=0 
   charVacant(loader)=0
   charTrain(loader)=0
  EndIf
  charRoided(loader)=0
  charArrived(loader)=1
  charCostumeChange(loader)=0
  charStyleChange(loader)=0
  Next
End Function

;RESET FEDERATIONS
Function ResetWorld()
 filein=ReadFile("data/reset/feds.dat")
  void=ReadInt(filein)
  For count=0 To 6
   fedName$(count)=ReadString(filein)
   fedShort$(count)=ReadString(filein)
   If resRosters=1
    fedSize(count)=ReadInt(filein)
    For cyc=1 To fedSize(count)
     fedRoster(count,cyc)=ReadInt(filein)
    Next
   Else
    void=ReadInt(filein)
    For cyc=1 To void
     void2=ReadInt(filein)
    Next
   EndIf
   fedPop(count)=ReadInt(filein)
   fedRep(count)=ReadInt(filein)
   fedMoney(count)=ReadInt(filein)
   fedBooker(count)=ReadInt(filein)
   fedChampWorld(count)=ReadInt(filein)
   fedChampInter(count)=ReadInt(filein)
   fedChampTag1(count)=ReadInt(filein)
   fedChampTag2(count)=ReadInt(filein)
   fedProducer(count)=ReadInt(filein)
   For prod=1 To 20
    If resProds=0 Then fedProd(count,prod)=ReadInt(filein) Else void=ReadInt(filein) 
   Next
   For gym=1 To 10
    fedGym(count,gym)=ReadInt(filein)  
   Next
  Next
 CloseFile(filein)
 ;scramble rosters cheat!
 If resRosters=0
  For fed=0 To 6
   fedSize(fed)=0
  Next
  For count=1 To no_chars
   Repeat
    If fedSize(0)=<5 Then fed=Rnd(0,6) Else fed=Rnd(1,6) 
   Until fedSize(fed)<charLimit
   fedSize(fed)=fedSize(fed)+1
   fedRoster(fed,fedSize(fed))=count
   charFed(count)=fed
  Next
  For fed=0 To 6
   fedBooker(fed)=fedRoster(fed,1)
  Next
 EndIf
 ;night progress
 segment=0
 week=1
 month=1
 year=resYear
 onair=0
 ;current arena
 tempBG=1
 tempGround=1
 tempRing=1
 tempApron=1
 optTribute=0
 tempRailings=1
 tempSigns=1
 tempVideo=0
 entTotal=0
 entHardTotal=0
 entAttendance=GetAttendance(fedPop(1))*2
 GetCrowd(entAttendance)
 ;inter details
 interFed=0
 interWeek=0
 interMonth=0
 gamestate=0
 ;title history
 If resHistory=0
  For fed=0 To 6
   fedTitleHistEntries(fed)=0
   For count=1 To 100
    fedTitleHistChar(fed,count)=0
    fedTitleHistWeek(fed,count)=0
    fedTitleHistMonth(fed,count)=0
    fedTitleHistYear(fed,count)=0
   Next
   If fed=1 
    fedTitleHistEntries(fed)=1
    fedTitleHistChar(fed,1)=2
    fedTitleHistWeek(fed,1)=4
    fedTitleHistMonth(fed,1)=12
    fedTitleHistYear(fed,1)=resYear-1
   EndIf
   If fed=2 Or fed=3 Or fed=4 
    fedTitleHistEntries(fed)=1
    fedTitleHistChar(fed,1)=fedChampWorld(fed)
    fedTitleHistWeek(fed,1)=Rnd(1,4)
    fedTitleHistMonth(fed,1)=Rnd(6,12)
    fedTitleHistYear(fed,1)=resYear-1
   EndIf
  Next
 EndIf
 ;charts
 For fed=0 To 6
  For count=0 To 48
   fedBusHist(fed,count)=0
  Next
 Next
 ;RESET TV SHOWS
 filein=ReadFile("data/reset/tvshows.dat")
  For count=1 To 10
   showName$(count)=ReadString(filein)
   showPop(count)=ReadInt(filein)
   showOldPop(count)=ReadInt(filein)
   showPos(count)=ReadInt(filein)
   showOldPos(count)=ReadInt(filein)
  Next
 CloseFile(filein)
 For count=1 To 10
  If KeyDown(57) Then showPop(count)=Rnd(40,80)
  showOldPop(count)=showPop(count)
  showOldPos(count)=11
 Next
 ;rehouse new wrestlers
 HomelessCheck()
 VerifyFeds()
End Function