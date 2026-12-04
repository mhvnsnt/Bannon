;///////////// FEDERATION ONLINE: SETUP SCREENS /////////////////////////
;////////// 1. TITLES ///////////////////////////////////////////////////
Function Titles()
 ClsColor 0,0,0
 ;restore options
 filein=ReadFile("data/config.dat")
  optDifficulty=ReadInt(filein)
  optLength=ReadInt(filein)
  optMeters=ReadInt(filein)
  optBlood=ReadInt(filein)
  optManagers=ReadInt(filein)
  optInters=ReadInt(filein)
  optTagControl=ReadInt(filein)
 CloseFile(filein)
 timer=CreateTimer(frate)
 logoX=400 : logoY=180
 go=0 : gotim=0 : foc=1 : grate=60
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) 
	  go=1
	  If foc=3 And completed=0 
	   go=0
	   If keytim=0 Then PlaySound sHit(3) : keytim=10
	  EndIf
	 EndIf
	EndIf
	 
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10
	 If KeyDown(29) And KeyDown(19)
	  keytim=20 : PlaySound sTrash
	  champWorld=3 : champInter=5 : champTag1=8 : champTag2=9
	  stage(1)=0 : route(1)=0 : player(1)=0 : score(1)=0
	  stage(2)=0 : route(2)=0 : player(2)=0 : score(2)=0
	  stage(3)=0 : route(3)=0 : player(3)=0 : score(3)=0
	  completed=0 : SaveProgress()
	 EndIf
	 If KeyDown(17) And KeyDown(13)
	  keytim=20 : PlaySound sCrowd(2)
	  no_chars=62 : SaveProgress()
	 EndIf
	EndIf
	If foc<1 Then foc=5
	If foc>5 Then foc=1
	
	If MouseDown(1)
	 shaker=shaker+1
	 If shaker>2 Then shaker=0
	 If shaker=2 Then logoX=Rnd(390,410) : logoY=Rnd(170,190)
	Else
	 logoX=400 : logoY=180
	EndIf
	
	If MouseDown(2) Then ClsColor Rnd(0,255),Rnd(0,255),Rnd(0,255) Else ClsColor 0,0,0
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo1,logoX,logoY
  DrawImage gMDSmall,100,560
  DrawImage gIdigicon,695,563
  ;TEXT
  If foc=1 Then Color 255,0,0 Else Color 100,0,0
  SetFont font2 : Text 400,300,"The Contract",1,1
  If foc=1 Then Color 255,255,255 Else Color 55,55,55
  SetFont font1 : Text 400,320,"Guide your wrestler through 12 months of action...",1,1
  If foc=2 Then Color 255,0,0 Else Color 100,0,0
  SetFont font2 : Text 400,350,"Exhibition",1,1
  If foc=2 Then Color 255,255,255 Else Color 55,55,55
  SetFont font1 : Text 400,370,"Configure and play your own match...",1,1
  If foc=3 Then Color 255,0,0 Else Color 100,0,0
  SetFont font2 : Text 400,400,"Editor",1,1
  If foc=3 Then Color 255,255,255 Else Color 55,55,55
  If completed=0 Then SetFont font1 : Text 400,420,"You must complete 'The Contract' to unlock this feature!",1,1
  If completed=1 Then SetFont font1 : Text 400,420,"Edit the existing wrestlers or create new ones...",1,1
  If foc=4 Then Color 255,0,0 Else Color 100,0,0
  SetFont font2 : Text 400,450,"Options",1,1
  If foc=4 Then Color 255,255,255 Else Color 55,55,55
  SetFont font1 : Text 400,470,"Set your game preferences...",1,1
  If foc=5 Then Color 255,0,0 Else Color 100,0,0
  SetFont font2 : Text 400,500,"Credits",1,1
  If foc=5 Then Color 255,255,255 Else Color 55,55,55
  SetFont font1 : Text 400,520,"The making of this game...",1,1
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select option, ENTER/BUTTON1=Proceed, ESC=Quit",1,1
	
  Flip	

 Wend
 FreeTimer(timer)
 If go=-1
  screen=0
 EndIf
 If go=1
  PlaySound sMenuGo
  If foc=1 Then screen=15 : game=1
  If foc=2 Then screen=6 : game=0
  If foc=3 Then screen=2 : game=0
  If foc=4 Then screen=8
  If foc=5 Then screen=17
 EndIf
End Function

;////////// 17. CREDITS ///////////////////////////////////////////////////
Function Credits()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1 : PlaySound sCrowd(2)
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) Then go=1
	EndIf
	 
	If keytim=0
	 If KeyDown(50) And KeyDown(32)
	  keytim=20 : PlaySound sCrowd(2)
	  completed=1 : SaveProgress()
	 EndIf
	EndIf
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo1,400,180
  DrawImage gMDSmall,100,560
  DrawImage gIdigicon,695,563
  ;TEXT
  SetFont font1
  Color 255,230,  0 : Text 400,280,"BROUGHT TO YOU BY",1,1
  Color 255,255,255 : Text 400,295,"Idigicon Ltd.",1,1
  Color 255,200,  0 : Text 400,325,"CONCEPT",1,1
  Color 255,255,255 : Text 400,340,"Mat Dickie",1,1
  Color 255,170,  0 : Text 400,360,"GAME DESIGN",1,1
  Color 255,255,255 : Text 400,375,"Mat Dickie",1,1
  Color 255,140,  0 : Text 400,395,"PROGRAMMING",1,1
  Color 255,255,255 : Text 400,410,"Mat Dickie",1,1
  Color 255,110,  0 : Text 400,430,"GRAPHICS",1,1
  Color 255,255,255 : Text 400,445,"Mat Dickie",1,1
  Color 255,80,   0 : Text 400,465,"MUSIC",1,1
  Color 255,255,255 : Text 400,480,"Mat Dickie",1,1
  Color 255,50,   0 : Text 400,500,"NARRATIVE",1,1
  Color 255,255,255 : Text 400,515,"Mat Dickie",1,1
  Color 255,20,   0 : Text 400,535,"THANKS",1,1
  Color 255,255,255 : Text 400,550,"To all the wrestling fans of the world for your continued",1,1
  Color 255,255,255 : Text 400,565,"support and inspiration. I dedicate this game to you!",1,1
	
  Flip	

  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf

 Wend
 FreeTimer(timer)
 PlaySound sMenuBack
 screen=1
End Function

;////////// 2. CREATE A WRESTLER SELECTION ////////////////
Function CreateMenu()
 Load()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 no_slots=no_chars+1
 For count=1 To no_chars
  slotChar(count)=count ;temporary measure! (don't do this in management game)
 Next
 copysource=0 : copytarget=0
 If saver>0 Then foc=saver Else foc=no_slots
 go=0 : gotim=0 ;: saver=no_slots
 While go=0
  ;fff FRAME RATE LOOP ffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) 
	  If copysource=0 And foc=<charlimit Then go=1
	 EndIf
	EndIf
	
	;configure
	If keytim=0 And gotim>20
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-6 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+6 : keytim=10
	 If KeyDown(203) Or JoyXDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(205) Or JoyXDir()=1 Then foc=foc+1 : keytim=10
	 If foc<1 Then foc=no_slots
	 If foc>no_slots Then foc=1
	 ;Copy & Paste
	 If foc<no_slots
	  If KeyDown(57) Or JoyDown(2)
	   keytim=10
	   If copysource=0 
	    PlaySound sMic : copysource=slotChar(foc)
	   Else
	    If copysource>0 
	     If copysource<>slotChar(foc) Then PlaySound sMic : copytarget=slotChar(foc) : go=2
	     If copysource=slotChar(foc) Then PlaySound sMenuBack : copysource=0 : copytarget=0
	    EndIf
	   EndIf ;if we have no source
	  EndIf ;if key pressed
	 EndIf ;if foc allows
	EndIf ;if keytim=0
		
  Next
  ;fffff END OF FRAME RATING ffffffffff 

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  If foc<no_slots
   DrawImage gLegs,60,145,charLegs3(slotChar(foc))-1
   DrawImage gBodies,61,88,charBody3(slotChar(foc))-1
   DrawImage gHeads,59,83,charHead3(slotChar(foc))-1
   DrawImage gLegs,85,145,charLegs2(slotChar(foc))-1
   DrawImage gBodies,86,88,charBody2(slotChar(foc))-1
   DrawImage gHeads,84,83,charHead2(slotChar(foc))-1
   DrawImage gLegs,110,150,charLegs1(slotChar(foc))-1
   DrawImage gBodies,111,93,charBody1(slotChar(foc))-1
   DrawImage gHeads,109,88,charHead1(slotChar(foc))-1
   ;stats
   Color 255,180,0
   SetFont font2
   Text 205,65,charName$(slotChar(foc)),1,1
   SetFont font1
   Text 150,80, "Popularity:"
   Text 146,95, "Endurance:"
   Text 158,110,"Strength:"
   Text 182,125,"Skill:"
   Text 172,140,"Agility:"
   Text 161,160,"Finisher:"
   Color 255,255,255
   Text 217,80,charPop(slotChar(foc))
   Text 217,95,charEnd(slotChar(foc))
   Text 217,110,charStr(slotChar(foc))
   Text 217,125,charSkl(slotChar(foc))
   Text 217,140,charAgl(slotChar(foc))
   Text 217,160,movName$(movSpecial(charMovSpec(slotChar(foc))))
  EndIf
  ;boxes
  For cyc=1 To no_slots
   Color 50,50,50
   If copysource=slotChar(cyc) And slotChar(cyc)>0 Then Color 255,255,0
   Rect slotX(cyc),slotY(cyc),100,15,1 
   If foc=cyc Then Color 255,Rnd(130,230),0 Else Color 100,100,100
   Rect slotX(cyc),slotY(cyc),100,15,0
   SetFont font1
   If foc=cyc Then Color 255,Rnd(130,230),0 Else Color 155,155,155
   If cyc<no_slots 
    Text slotX(cyc)+50,slotY(cyc)+7,Left$(charName$(slotChar(cyc)),15),1,1 
   Else 
    If cyc=charlimit+1 Then Text slotX(cyc)+50,slotY(cyc)+7,"FULL ROSTER!",1,1 Else Text slotX(cyc)+50,slotY(cyc)+7,"New Wrestler",1,1
   EndIf
  Next
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"DIRECTION=Select character, ENTER/BUTTON1=Proceed, SPACE/BUTTON2=Copy & Paste, ESC=Exit",1,1
  ;filename peek
  If foc<no_slots And KeyDown(32)
   randy=Rnd(155,255)
   Color randy,randy,randy
   Text 85,60,"wrestler"+foc+".dat",1,1
  EndIf
	
  Flip	

 Wend
 FreeTimer(timer)
 If go=-1 Then screen=1 : PlaySound sMenuBack Else PlaySound sMenuGo
 If go=1
  saver=foc
  SetFont font2
  Color 255,Rnd(130,230),0
  Text 400,550,"Loading...",1,1 
  Flip
  screen=3
 EndIf
 If go=2 Then screen=14
End Function

;////////// 14. DATA COPY ////////////////
Function CreateCopy()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1
 While go=0
  ;fff FRAME RATE LOOP ffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or KeyDown(57) Or JoyDown(1) Or JoyDown(2) Then go=1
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
  DrawImage gFedLogo2,400,120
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
  ;inst
  SetFont font1
  If foc=1 Then Color 255,0,0 Else Color 155,155,155
  Text 400,320,"Copy everything",1,1
  If foc=2 Then Color 255,0,0 Else Color 155,155,155
  Text 400,340,"Just copy the Profile",1,1
  If foc=3 Then Color 255,0,0 Else Color 155,155,155
  Text 400,360,"Just copy the Style",1,1
  If foc=4 Then Color 255,0,0 Else Color 155,155,155
  Text 400,380,"Just copy the Move Set",1,1
  If foc=5 Then Color 255,0,0 Else Color 155,155,155
  Text 400,400,"Forget it",1,1
  ;arrows
  If foc<5 Then Color 255,Rnd(130,230),0 Else Color 55,55,55
  Text 400,300,"> > > > > > > > > > > > >",1,1
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select option, ENTER/BUTTON1=Proceed, ESC=Exit",1,1
	
  Flip	
  
  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf

 Wend
 FreeTimer(timer)
 If go=-1 Then screen=2 : PlaySound sMenuBack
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
         saver=copytarget : Save()
         copysource=0 : copytarget=0
  screen=2
 EndIf
End Function

;////////// 3. CREATE APPEARANCE /////////////////////
Function CreateProfile()
 ;init guy
 tempName$="New Wrestler"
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
 tempPitch=8000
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
  tempFriend=charFriend(saver)
  tempEnemy=charEnemy(saver)
  tempManager=charManager(saver)
  tempTheme=charTheme(saver)
  tempPitch=charPitch(saver)
 EndIf
 origPop=tempPop
 origEnd=tempEnd
 origStr=tempStr
 origSkl=tempSkl
 origAgl=tempAgl
 points=10
 ;init song
 PlayTheme()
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
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1)
	  If foc=21 Or foc=22 Then go=1
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(28) Or JoyDown(1)
	  If foc<>21 And foc<>1 And foc<>22 Then foc=21 : keytim=10 
	 EndIf
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10
	 If charStandStyle(saver)>0
	  If foc<1 Then foc=22
	  If foc>22 Then foc=1
	 Else
	  If foc<1 Then foc=21
	  If foc>21 Then foc=1
	 EndIf
	 If KeyDown(203) Or JoyXDir()=-1
	  If foc=2 Then tempHead1=tempHead1-1 : keytim=10
	  If foc=3 Then tempBody1=tempBody1-1 : keytim=10
	  If foc=4 Then tempLegs1=tempLegs1-1 : keytim=10
	  If foc=5 Then tempHead2=tempHead2-1 : keytim=10
	  If foc=6 Then tempBody2=tempBody2-1 : keytim=10
	  If foc=7 Then tempLegs2=tempLegs2-1 : keytim=10
	  If foc=8 Then tempHead3=tempHead3-1 : keytim=10
	  If foc=9 Then tempBody3=tempBody3-1 : keytim=10
	  If foc=10 Then tempLegs3=tempLegs3-1 : keytim=10
	  If foc=11 Then tempPop=tempPop-1 : keytim=5
 	  If foc=12 Then tempEnd=tempEnd-1 : keytim=5
 	  If foc=13 Then tempStr=tempStr-1 : keytim=5
 	  If foc=14 Then tempSkl=tempSkl-1 : keytim=5
 	  If foc=15 Then tempAgl=tempAgl-1 : keytim=5
 	  If foc=16 Then tempFriend=tempFriend-1 : keytim=10
 	  If foc=17 Then tempEnemy=tempEnemy-1 : keytim=10
      If foc=18 Then tempManager=tempManager-1 : keytim=10
      If foc=19 Then tempTheme=tempTheme-1 : keytim=15 : PlayTheme()
 	  If foc=20 Then tempPitch=tempPitch-100 : keytim=5
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
	  If foc=2 Then tempHead1=tempHead1+1 : keytim=10
	  If foc=3 Then tempBody1=tempBody1+1 : keytim=10
	  If foc=4 Then tempLegs1=tempLegs1+1 : keytim=10
	  If foc=5 Then tempHead2=tempHead2+1 : keytim=10
	  If foc=6 Then tempBody2=tempBody2+1 : keytim=10
	  If foc=7 Then tempLegs2=tempLegs2+1 : keytim=10
	  If foc=8 Then tempHead3=tempHead3+1 : keytim=10
	  If foc=9 Then tempBody3=tempBody3+1 : keytim=10
	  If foc=10 Then tempLegs3=tempLegs3+1 : keytim=10
	  If foc=11 And pntsSpent<points Then tempPop=tempPop+1 : keytim=5
 	  If foc=12 And pntsSpent<points Then tempEnd=tempEnd+1 : keytim=5
 	  If foc=13 And pntsSpent<points Then tempStr=tempStr+1 : keytim=5
 	  If foc=14 And pntsSpent<points Then tempSkl=tempSkl+1 : keytim=5
 	  If foc=15 And pntsSpent<points Then tempAgl=tempAgl+1 : keytim=5
 	  If foc=16 Then tempFriend=tempFriend+1 : keytim=10
 	  If foc=17 Then tempEnemy=tempEnemy+1 : keytim=10
      If foc=18 Then tempManager=tempManager+1 : keytim=10
      If foc=19 Then tempTheme=tempTheme+1 : keytim=15 : PlayTheme()
 	  If foc=20 Then tempPitch=tempPitch+100 : keytim=5
	 EndIf
	 ;randomize
	 If KeyDown(57) Or JoyDown(2)
	  keytim=10
	  If foc=2 Then tempHead1=Rnd(1,no_heads)
	  If foc=3 Then tempBody1=Rnd(1,no_bodies)
	  If foc=4 Then tempLegs1=Rnd(1,no_legs)
	  If foc=5 Then tempHead2=Rnd(1,no_heads)
	  If foc=6 Then tempBody2=Rnd(1,no_bodies)
	  If foc=7 Then tempLegs2=Rnd(1,no_legs)
	  If foc=8 Then tempHead3=Rnd(1,no_heads)
	  If foc=9 Then tempBody3=Rnd(1,no_bodies)
	  If foc=10 Then tempLegs3=Rnd(1,no_legs)
	  If foc=11 And game=0 Then tempPop=Rnd(10,99)
 	  If foc=12 And game=0 Then tempEnd=Rnd(10,99)
 	  If foc=13 And game=0 Then tempStr=Rnd(10,99)
 	  If foc=14 And game=0 Then tempSkl=Rnd(10,99)
 	  If foc=15 And game=0 Then tempAgl=Rnd(10,99)
 	  If foc=16 Then tempFriend=0
 	  If foc=17 Then tempEnemy=0
      If foc=18 Then tempManager=0
      If foc=19 Then tempTheme=Rnd(0,no_themes) : keytim=15 : PlayTheme()
 	  If foc=20 Then tempPitch=Rnd(3000,9000)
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
	If tempPop>100 Then tempPop=100
 	If tempEnd<1 Then tempEnd=1
	If tempEnd>100 Then tempEnd=100
	If tempStr<1 Then tempStr=1
	If tempStr>100 Then tempStr=100
	If tempSkl<1 Then tempSkl=1
	If tempSkl>100 Then tempSkl=100
	If tempAgl<1 Then tempAgl=1
	If tempAgl>100 Then tempAgl=100
 	If tempFriend<0 Then tempFriend=no_chars
    If tempFriend>no_chars Then tempFriend=0
	If tempEnemy<0 Then tempEnemy=no_chars
    If tempEnemy>no_chars Then tempEnemy=0
    If tempManager<0 Then tempManager=no_chars
    If tempManager>no_chars Then tempManager=0
    If tempTheme<0 Then tempTheme=no_themes
    If tempTheme>no_themes Then tempTheme=0
    If tempPitch<3000 Then tempPitch=3000
    If tempPitch>24000 Then tempPitch=24000
    ChannelPitch chSong,tempPitch
    ;career stat checks
    If game=1
     If tempPop<origPop Then tempPop=origPop
	 If tempPop>100 Then tempPop=100
 	 If tempEnd<origEnd Then tempEnd=origEnd
	 If tempEnd>100 Then tempEnd=100
	 If tempStr<origStr Then tempStr=origStr
	 If tempStr>100 Then tempStr=100
	 If tempSkl<origSkl Then tempSkl=origSkl
	 If tempSkl>100 Then tempSkl=100
	 If tempAgl<origAgl Then tempAgl=origAgl
	 If tempAgl>100 Then tempAgl=100
	 ;points spent
	 pntsSpent=(tempPop-origPop)+(tempEnd-origEnd)+(tempStr-origStr)+(tempSkl-origSkl)+(tempAgl-origAgl) 
	EndIf 
	If game=0 Then pntsSpent=0 

    ;Preview pop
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
  If KeyDown(14) And keytim=0 And gotim>10 And foc=1
	keytim=10
	Color 255,230,0
	tempName$=Input$("Enter the name of this wrestler: ")
  EndIf

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,80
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
  If foc=16 And tempFriend>0
    DrawImage gLegs,600,327,charLegs2(tempFriend)-1
    DrawImage gBodies,601,270,charBody2(tempFriend)-1
    DrawImage gHeads,599,265,charHead2(tempFriend)-1
  EndIf
  If foc=17 And tempEnemy>0
    DrawImage gLegs,600,327,charLegs2(tempEnemy)-1
    DrawImage gBodies,601,270,charBody2(tempEnemy)-1
    DrawImage gHeads,599,265,charHead2(tempEnemy)-1
  EndIf
  If foc=18 And tempManager>0
    DrawImage gLegs,600,327,charLegs2(tempManager)-1
    DrawImage gBodies,601,270,charBody2(tempManager)-1
    DrawImage gHeads,599,265,charHead2(tempManager)-1
  EndIf
  ;TEXT
  SetFont font3
  Color 255,0,0
  If foc=1 Then Color 255,0,0 Else Color 155,155,155 
  Text 240,180,Left$(tempName$,15),1,1
  SetFont font1
  If foc=1 Then Color 55,55,55 : Text 240,205,"(Hold BACKSPACE to change)",1,1
  If foc=>2 And foc=<4 Then Color 255,0,0 Else Color 155,155,155
  Text 150,240,"WRESTLING",1,1
  Color 155,155,155
  Text 80,270,"HEAD:",1,1
  Text 80,300,"BODY:",1,1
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
  Text 450,200,"Popularity: "+tempPop
  If foc=12 Then Color 255,0,0 Else Color 155,155,155
  Text 450,215,"Endurance: "+tempEnd
  If foc=13 Then Color 255,0,0 Else Color 155,155,155
  Text 450,230,"Power: "+tempStr
  If foc=14 Then Color 255,0,0 Else Color 155,155,155
  Text 450,245,"Skill: "+tempSkl
  If foc=15 Then Color 255,0,0 Else Color 155,155,155
  Text 450,260,"Agility: "+tempAgl
  If foc=16 Then Color 255,0,0 Else Color 155,155,155
  If tempFriend>0 Then Text 450,280,"Friend: "+charName$(tempFriend)
  If tempFriend=0 Then Text 450,280,"Friend: None"
  If foc=17 Then Color 255,0,0 Else Color 155,155,155
  If tempEnemy>0 Then Text 450,295,"Enemy: "+charName$(tempEnemy)
  If tempEnemy=0 Then Text 450,295,"Enemy: None"
  If foc=18 Then Color 255,0,0 Else Color 155,155,155
  If tempManager>0 Then Text 450,310,"Manager: "+charName$(tempManager)
  If tempManager=0 Then Text 450,310,"Manager: None"
  If foc=19 Then Color 255,0,0 Else Color 155,155,155
  Text 450,325,"Theme Song: "+tempTheme
  If foc=20 Then Color 255,0,0 Else Color 155,155,155
  Text 450,340,"Theme Speed: "+tempPitch+"hz"
  If foc=21 Then Color 255,0,0 Else Color 155,155,155
  Text 450,360,"PROCEED TO STYLE >>>"
  If foc=22 Then Color 255,0,0 Else Color 155,155,155
  Text 450,380,"SAVE CHANGES & EXIT"
  ;points
  If game=1 And foc=>11 And foc=<15
   Color 255,255,0
   Text 500,180,(points-pntsSpent)+" Points Remaining",1,1
  EndIf
  If game=1 And stage(playslot)>1
   SetFont font1
   Color 255,255,255
   Text 250,385,"Take this opportunity to update your gimmick!",1,1
  EndIf
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select option, LEFT/RIGHT=Adjust value, ENTER/BUTTON1=Proceed, SPACE/BUTTON2=Randomize, ESC=Exit",1,1
	
  Flip	

  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf

 Wend
 ;restore menu music
 StopChannel chSong
 LoopSound sSong
 chSong=PlaySound(sSong)
 ChannelPitch chSong,22000
 FreeTimer(timer)
 If go=-1 Then screen=2 : PlaySound sMenuBack Else PlaySound sMenuGo
 If go=-1 And game=1 And stage(playslot)<4 Then screen=9
 If go=-1 And game=1 And stage(playslot)=>4 Then screen=16
 ;save
 If go=1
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
  charFriend(saver)=tempFriend
  charEnemy(saver)=tempEnemy
  charManager(saver)=tempManager
  charTheme(saver)=tempTheme
  charPitch(saver)=tempPitch
  If foc=21 Then screen=4
  If foc=22 Then Save() : screen=2
  If foc=22 And game=1 Then screen=16
 EndIf
End Function

;reset theme
Function PlayTheme()
     If tempTheme<0 Then tempTheme=no_themes
     If tempTheme>no_themes Then tempTheme=0
     If tempPitch<5000 Then tempPitch=5000
     If tempPitch>24000 Then tempPitch=24000
     StopChannel chSong
     LoopSound sTheme(tempTheme)
 	 chSong=PlaySound(sTheme(tempTheme))
 	 ChannelPitch chSong,tempPitch
End Function

;///////////////////////// 4. CREATE STYLE ///////////////////////////
Function CreateStyle()
 SetFont font3
 Outline("Please Wait...",400,300,0,0,0,200,0,0)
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
  For foc=1 To 45
   RandomMoves(foc)
  Next
  tempStandStyle=2
  tempRunStyle=1
  tempWeapon=0
 EndIf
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
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) 
	  If foc=46 Then go=1
	 EndIf
	EndIf
	
	If keytim=0
	 If KeyDown(28) Or JoyDown(1) 
	  If foc<>46 Then foc=46 : keytim=10
	 EndIf
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10
	 If foc<1 Then foc=46
	 If foc>46 Then foc=1
	 If KeyDown(203) Or JoyXDir()=-1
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
	  If foc=24 Then tempMovSpec=tempMovSpec-1 : keytim=10
	  If foc=25 Then tempMovA=tempMovA-1 : keytim=10
	  If foc=26 Then tempMovAUp=tempMovAUp-1 : keytim=10
	  If foc=27 Then tempMovADown=tempMovADown-1 : keytim=10
	  If foc=28 Then tempMovALeft=tempMovALeft-1 : keytim=10
	  If foc=29 Then tempMovARight=tempMovARight-1 : keytim=10
	  If foc=30 Then tempMovB=tempMovB-1 : keytim=10
	  If foc=31 Then tempMovBUp=tempMovBUp-1 : keytim=10
	  If foc=32 Then tempMovBDown=tempMovBDown-1 : keytim=10
	  If foc=33 Then tempMovBLeft=tempMovBLeft-1 : keytim=10
	  If foc=34 Then tempMovBRight=tempMovBRight-1 : keytim=10
	  If foc=35 Then tempMovC=tempMovC-1 : keytim=10
	  If foc=36 Then tempMovCUp=tempMovCUp-1 : keytim=10
	  If foc=37 Then tempMovCDown=tempMovCDown-1 : keytim=10
	  If foc=38 Then tempMovCLeft=tempMovCLeft-1 : keytim=10
	  If foc=39 Then tempMovCRight=tempMovCRight-1 : keytim=10
	  If foc=40 Then tempSubAHead=tempSubAHead-1 : keytim=10
	  If foc=41 Then tempSubBHead=tempSubBHead-1 : keytim=10
	  If foc=42 Then tempSubCHead=tempSubCHead-1 : keytim=10
	  If foc=43 Then tempSubALegs=tempSubALegs-1 : keytim=10
	  If foc=44 Then tempSubBLegs=tempSubBLegs-1 : keytim=10
	  If foc=45 Then tempSubCLegs=tempSubCLegs-1 : keytim=10
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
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
	  If foc=24 Then tempMovSpec=tempMovSpec+1 : keytim=10
	  If foc=25 Then tempMovA=tempMovA+1 : keytim=10
	  If foc=26 Then tempMovAUp=tempMovAUp+1 : keytim=10
	  If foc=27 Then tempMovADown=tempMovADown+1 : keytim=10
	  If foc=28 Then tempMovALeft=tempMovALeft+1 : keytim=10
	  If foc=29 Then tempMovARight=tempMovARight+1 : keytim=10
	  If foc=30 Then tempMovB=tempMovB+1 : keytim=10
	  If foc=31 Then tempMovBUp=tempMovBUp+1 : keytim=10
	  If foc=32 Then tempMovBDown=tempMovBDown+1 : keytim=10
	  If foc=33 Then tempMovBLeft=tempMovBLeft+1 : keytim=10
	  If foc=34 Then tempMovBRight=tempMovBRight+1 : keytim=10
	  If foc=35 Then tempMovC=tempMovC+1 : keytim=10
	  If foc=36 Then tempMovCUp=tempMovCUp+1 : keytim=10
	  If foc=37 Then tempMovCDown=tempMovCDown+1 : keytim=10
	  If foc=38 Then tempMovCLeft=tempMovCLeft+1 : keytim=10
	  If foc=39 Then tempMovCRight=tempMovCRight+1 : keytim=10
	  If foc=40 Then tempSubAHead=tempSubAHead+1 : keytim=10
	  If foc=41 Then tempSubBHead=tempSubBHead+1 : keytim=10
	  If foc=42 Then tempSubCHead=tempSubCHead+1 : keytim=10
	  If foc=43 Then tempSubALegs=tempSubALegs+1 : keytim=10
	  If foc=44 Then tempSubBLegs=tempSubBLegs+1 : keytim=10
	  If foc=45 Then tempSubCLegs=tempSubCLegs+1 : keytim=10
	 EndIf
	 If KeyDown(57) Or JoyDown(2) Then RandomMoves(foc) : keytim=10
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
  DrawImage gFedLogo2,400,80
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
  ;TEXT
  SetFont font1
  ;column1
  If foc=1 Then Color 255,0,0 Else Color 155,155,155
  If tempHeel=0 Then Text 100,250,"Style: Face"
  If tempHeel=1 Then Text 100,250,"Style: Heel"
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
  If foc=15 Then Color 255,0,0 Else Color 155,155,155
  ;column2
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
  Text 400,580,"UP/DOWN=Select option, LEFT/RIGHT=Adjust value, ENTER/BUTTON1=Proceed, SPACE/BUTTON2=Randomize, ESC=Exit",1,1
	
  Flip
 
  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf	

 Wend
 FreeTimer(timer)
 SetFont font3
 Color 200,0,0
 Text 400,300,"Saving...",1,1
 Flip
 FreeImage animHead
 FreeImage animBody
 FreeImage animLegs
 If go=-1 
  PlaySound sMenuBack
  screen=3
  ;restore orig for stat building
  charPop(saver)=origPop
  charEnd(saver)=origEnd
  charStr(saver)=origStr
  charSkl(saver)=origSkl
  charAgl(saver)=origAgl
 EndIf
 ;save
 If go=1
   PlaySound sMenuGo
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
  Save()
  screen=2
  If game=1 Then screen=16
 EndIf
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
  If foc=9 Then tempKickStyle=Rnd(1,no_punches)
  If foc=10 Then tempBigStyle=Rnd(1,no_kicks)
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
End Function

;/////////////////// SAVE PROGRESS ///////////////////////////////////
Function SaveProgress()
 fileout=WriteFile("data/data.dat")
  WriteInt fileout,no_chars
  WriteInt fileout,champWorld
  WriteInt fileout,champInter
  WriteInt fileout,champTag1
  WriteInt fileout,champTag2
  WriteInt fileout,stage(1)
  WriteInt fileout,stage(2)
  WriteInt fileout,stage(3)
  WriteInt fileout,route(1)
  WriteInt fileout,route(2)
  WriteInt fileout,route(3)
  WriteInt fileout,player(1)
  WriteInt fileout,player(2)
  WriteInt fileout,player(3)
  WriteInt fileout,score(1)
  WriteInt fileout,score(2)
  WriteInt fileout,score(3)
  WriteInt fileout,completed
 CloseFile(fileout)
End Function

;///////////////////// SAVE WRESTLERS ///////////////////////////////
Function Save()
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
  CloseFile(fileout)
  ;increment roster
  If saver=no_chars+1
 	no_chars=no_chars+1
	SaveProgress()
  EndIf
End Function

;///////////////////// LOAD WRESTLERS ///////////////////////////////
Function Load()
  filein=ReadFile("data/data.dat")
   no_chars=ReadInt(filein)
  CloseFile(filein)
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
  CloseFile(filein)
  Next
End Function

;////////// 8. OPTIONS //////////////////////////////
Function Options()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1 : keytim=15
 While go=0
  ;fff FRAME RATE LOOP ffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) 
	  If foc=8 Or foc=9 Then go=1
	  If foc=10 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	If keytim=0 
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10
	 If foc<1 Then foc=10
	 If foc>10 Then foc=1
	 If KeyDown(203) Or JoyXDir()=-1
	  keytim=10
	  If foc=1 Then optDifficulty=optDifficulty-1
	  If foc=2 Then optLength=optLength-1
	  If foc=3 Then optMeters=optMeters-1
	  If foc=4 Then optBlood=optBlood-1
	  If foc=5 Then optManagers=optManagers-1
	  If foc=6 Then optInters=optInters-1
	  If foc=7 Then optTagControl=optTagControl-1
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
	  keytim=10
	  If foc=1 Then optDifficulty=optDifficulty+1
	  If foc=2 Then optLength=optLength+1
	  If foc=3 Then optMeters=optMeters+1
	  If foc=4 Then optBlood=optBlood+1
	  If foc=5 Then optManagers=optManagers+1
	  If foc=6 Then optInters=optInters+1
	  If foc=7 Then optTagControl=optTagControl+1
	 EndIf
	 If KeyDown(28) Or JoyDown(1) 
	  If foc=<7 Then foc=10 : keytim=10
	 EndIf
	EndIf
	;checks
	If optDifficulty<0 Then optDifficulty=0
	If optDifficulty>4 Then optDifficulty=4
	If optLength<0 Then optLength=1
	If optLength>1 Then optLength=0
	If optBlood<0 Then optBlood=1
	If optBlood>1 Then optBlood=0
	If optMeters<0 Then optMeters=0
	If optMeters>2 Then optMeters=2	
	If optManagers<0 Then optManagers=1
	If optManagers>1 Then optManagers=0
	If optInters<0 Then optInters=0
	If optInters>5 Then optInters=5 
	If optTagControl<0 Then optTagControl=1
	If optTagControl>1 Then optTagControl=0
		
  Next
  ;fffff END OF FRAME RATING ffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  ;TEXT
  SetFont font1
  If foc=1 Then Color 255,0,0 Else Color 155,0,0
  Text 400,200,"CPU Level",1,1
  If foc=1 Then Color 255,255,255 Else Color 155,155,155
  Text 400,215,textDifficulty$(optDifficulty),1,1
  If foc=2 Then Color 255,0,0 Else Color 155,0,0
  Text 400,235,"Match Length",1,1
  If foc=2 Then Color 255,255,255 Else Color 155,155,155
  If optLength=0 Then Text 400,250,"Normal",1,1
  If optLength=1 Then Text 400,250,"Short",1,1 
  If foc=3 Then Color 255,0,0 Else Color 155,0,0
  Text 400,270,"In-Game Meters",1,1
  If foc=3 Then Color 255,255,255 Else Color 155,155,155
  If optMeters=0 Then Text 400,285,"None",1,1
  If optMeters=1 Then Text 400,285,"Wrestlers only",1,1
  If optMeters=2 Then Text 400,285,"All characters",1,1
  If foc=4 Then Color 255,0,0 Else Color 155,0,0
  Text 400,305,"Impact Stars",1,1
  If foc=4 Then Color 255,255,255 Else Color 155,155,155
  If optBlood=0 Then Text 400,320,"Off",1,1
  If optBlood=1 Then Text 400,320,"On",1,1
  If optBlood=2 Then Text 400,320,"Permanent",1,1
  If foc=5 Then Color 255,0,0 Else Color 155,0,0
  Text 400,340,"Managers",1,1
  If foc=5 Then Color 255,255,255 Else Color 155,155,155
  Text 400,355,textOnOff$(optManagers),1,1 
  If foc=6 Then Color 255,0,0 Else Color 155,0,0
  Text 400,375,"Interferences",1,1
  If foc=6 Then Color 255,255,255 Else Color 155,155,155
  Text 400,390,optInters,1,1
  If foc=7 Then Color 255,0,0 Else Color 155,0,0
  Text 400,410,"Team Control",1,1
  If foc=7 Then Color 255,255,255 Else Color 155,155,155
  If optTagControl=0 Then Text 400,425,"Humans control the whole team",1,1
  If optTagControl=1 Then Text 400,425,"Humans control their own wrestler",1,1
  If foc=8 Then Color 255,0,0 Else Color 155,0,0
  Text 400,455,"REDEFINE KEYBOARD",1,1
  If foc=9 Then Color 255,0,0 Else Color 155,0,0
  Text 400,485,"REDEFINE GAMEPAD",1,1
  If foc=10 Then Color 255,0,0 Else Color 155,0,0
  Text 400,515,"SAVE & EXIT",1,1
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select option, LEFT/RIGHT=Adjust value, ENTER/BUTTON1=Proceed, ESC=Exit",1,1
	
  Flip	

 Wend
 If go=-1 Then screen=1 : PlaySound sMenuBack Else PlaySound sMenuGo
 FreeTimer(timer)
 If go=1 And foc=10 Then screen=1
 If go=1 And foc=8 Then screen=10
 If go=1 And foc=9 Then screen=11
 If screen=1
  fileout=WriteFile("data/config.dat")
  WriteInt fileout,optDifficulty
  WriteInt fileout,optLength
  WriteInt fileout,optMeters
  WriteInt fileout,optBlood
  WriteInt fileout,optManagers
  WriteInt fileout,optInters
  WriteInt fileout,optTagcontrol
  CloseFile(fileout)
 EndIf
End Function

;////////// 10. Redefine Keys //////////////////////////////
Function RedefineKeys()
 ClsColor 0,0,0
 foc=1
 ;;;;
 timer=CreateTimer(frate)
 go=0 : gotim=0
 While go=0
  ;fff FRAME RATE LOOP ffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) 
	   If foc=8 Then go=1
	 EndIf
	EndIf
	
	If keytim=0 
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10
	 If foc<1 Then foc=8
	 If foc>8 Then foc=1
	 If KeyDown(28) Or JoyDown(1)
	  If gotim>20 And foc=<6 And keytim=0
	   keytim=10
	   TileImage gFedTile
	   SetFont font3
       Color 255,0,0
       Text 400,250,"Press new key...",1,1
       Flip
	   If foc=1 ;punch key
	    keyPunch=0
	    While keyPunch=0 Or keyPunch=28
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyPunch=a
 	     Next
        Wend
	   EndIf
	   If foc=2 ;kick key
	    keyKick=0
	    While keyKick=0 Or keyKick=28
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyKick=a
 	     Next
        Wend
	   EndIf
	   If foc=3 ;grab key
	    keyGrab=0
	    While keyGrab=0 Or keyGrab=28
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyGrab=a
 	     Next
        Wend
	   EndIf
	   If foc=4 ;pin key
	    keyPin=0
	    While keyPin=0 Or keyPin=28
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyPin=a
 	     Next
        Wend
	   EndIf
	   If foc=5 ;taunt key
	    keyTaunt=0
	    While keyTaunt=0 Or keyTaunt=28
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyTaunt=a
 	     Next
        Wend
	   EndIf
	   If foc=6 ;pick key
	    keyPick=0
	    While keyPick=0 Or keyPick=28
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyPick=a
 	     Next
        Wend
	   EndIf
	  EndIf ;if conditions allow
	  If gotim>20 And foc=7 And keytim=0 ;restore default
	   keytim=10 : PlaySound sTrash
	   keyKick=44 : keyPin=45 : keyPick=46
	   keyPunch=30 : keyGrab=31 : keyTaunt=32
	  EndIf
	 EndIf ;if pressed enter 
	EndIf ;keytim=0
		
  Next
  ;fffff END OF FRAME RATING ffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  ;TEXT
  SetFont font1
  If foc=1 Then Color 255,0,0 Else Color 155,155,155
  Text 400,200,"Punch: "+Key$(keyPunch),1,1
  If foc=2 Then Color 255,0,0 Else Color 155,155,155
  Text 400,220,"Kick: "+Key$(keyKick),1,1
  If foc=3 Then Color 255,0,0 Else Color 155,155,155
  Text 400,245,"Grapple: "+Key$(keyGrab),1,1
  If foc=4 Then Color 255,0,0 Else Color 155,155,155
  Text 400,265,"Pin: "+Key$(keyPin),1,1
  If foc=5 Then Color 255,0,0 Else Color 155,155,155
  Text 400,290,"Taunt: "+Key$(keyTaunt),1,1
  If foc=6 Then Color 255,0,0 Else Color 155,155,155
  Text 400,310,"Pick Up: "+Key$(keyPick),1,1
  If foc=7 Then Color 255,0,0 Else Color 155,155,155
  Text 400,340,"DEFAULT KEYS",1,1
  If foc=8 Then Color 255,0,0 Else Color 155,155,155
  Text 400,370,"SAVE & EXIT",1,1
  ;assistant
  Color 255,255,0
  If foc=1 Or foc=2 Then Text 400,400,"Big Attacks are performed by pressing Punch and Kick together",1,1
  If foc=6 Then Text 400,400,"Pick Up can also be performed by pressing Kick and Pin together",1,1
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select action, ENTER=Change command, ESC=Exit",1,1
	
  Flip	

 Wend
 FreeTimer(timer)
 If go=-1 Then screen=8 : PlaySound sMenuBack
 If go=1
  PlaySound sMenuGo
  fileout=WriteFile("data/controls.dat")
  WriteInt fileout,keyKick
  WriteInt fileout,keyPin
  WriteInt fileout,keyPick
  WriteInt fileout,keyPunch
  WriteInt fileout,keyGrab
  WriteInt fileout,keyTaunt
  WriteInt fileout,buttonKick
  WriteInt fileout,buttonPin
  WriteInt fileout,buttonPick
  WriteInt fileout,buttonPunch
  WriteInt fileout,buttonGrab
  WriteInt fileout,buttonTaunt
  CloseFile(fileout)
  screen=8
 EndIf
End Function

;////////// 11. Redefine Pad //////////////////////////////
Function RedefinePad()
 ClsColor 0,0,0
 foc=1
 ;;;;
 timer=CreateTimer(frate)
 go=0 : gotim=0
 While go=0
  ;fff FRAME RATE LOOP ffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) 
	   If foc=8 Then go=1
	 EndIf
	EndIf
	
	If keytim=0 
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10
	 If foc<1 Then foc=8
	 If foc>8 Then foc=1
	 If KeyDown(28); Or JoyDown(1)
	  If gotim>20 And foc=<6 And keytim=0
	   keytim=10
	   TileImage gFedTile
	   SetFont font3
       Color 255,0,0
       Text 400,250,"Press new button...",1,1
       SetFont font1
       Text 400,350,"If your gamepad has run out of buttons you can",1,1
       Text 400,365,"forfeit this command by pressing BACKSPACE...",1,1
       Flip
	   If foc=1 ;punch button
	    buttonPunch=28
	    While buttonPunch=28
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttonPunch=a
	      If KeyDown(14) Then buttonPunch=0
 	     Next
        Wend
	   EndIf
	   If foc=2 ;kick button
	    buttonKick=28
	    While buttonKick=28
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttonKick=a
	      If KeyDown(14) Then buttonKick=0
 	     Next
        Wend
	   EndIf
	   If foc=3 ;grab button
	    buttonGrab=28
	    While buttonGrab=28
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttonGrab=a
	      If KeyDown(14) Then buttonGrab=0
 	     Next
        Wend
	   EndIf
	   If foc=4 ;pin button
	    buttonPin=28
	    While buttonPin=28
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttonPin=a
	      If KeyDown(14) Then buttonPin=0
 	     Next
        Wend
	   EndIf
	   If foc=5 ;taunt button
	    buttonTaunt=28
	    While buttonTaunt=28
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttonTaunt=a
	      If KeyDown(14) Then buttonTaunt=0      
 	     Next
        Wend
	   EndIf
	   If foc=6 ;pick button
	    buttonPick=28
	    While buttonPick=28
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttonPick=a
	      If KeyDown(14) Then buttonPick=0
 	     Next
        Wend
	   EndIf
	  EndIf ;if conditions allow
	  If gotim>20 And foc=7 And keytim=0 ;restore default
	   keytim=10 : PlaySound sTrash
	   buttonKick=1 : buttonPin=2 : buttonPick=3
	   buttonPunch=4 : buttonGrab=5 : buttonTaunt=6
	  EndIf
	 EndIf ;if pressed enter 
	EndIf ;keytim=0
		
  Next
  ;fffff END OF FRAME RATING ffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  ;TEXT
  SetFont font1
  If foc=1 Then Color 255,0,0 Else Color 155,155,155
  Text 400,200,"Punch: "+buttonPunch,1,1
  If foc=2 Then Color 255,0,0 Else Color 155,155,155
  Text 400,220,"Kick: "+buttonKick,1,1
  If foc=3 Then Color 255,0,0 Else Color 155,155,155
  Text 400,245,"Grapple: "+buttonGrab,1,1
  If foc=4 Then Color 255,0,0 Else Color 155,155,155
  Text 400,265,"Pin: "+buttonPin,1,1
  If foc=5 Then Color 255,0,0 Else Color 155,155,155
  Text 400,290,"Taunt: "+buttonTaunt,1,1
  If foc=6 Then Color 255,0,0 Else Color 155,155,155
  Text 400,310,"Pick Up: "+buttonPick,1,1
  If foc=7 Then Color 255,0,0 Else Color 155,155,155
  Text 400,340,"DEFAULT BUTTONS",1,1
  If foc=8 Then Color 255,0,0 Else Color 155,155,155
  Text 400,370,"SAVE & EXIT",1,1
  ;assistant
  Color 255,255,0
  If foc=1 Or foc=2 Then Text 400,400,"Big Attacks are performed by pressing Punch and Kick together",1,1
  If foc=5 Then Text 400,400,"Taunting can also be performed by pressing Punch and Grab together",1,1
  If foc=6 Then Text 400,400,"Pick Up can also be performed by pressing Kick and Pin together",1,1
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select action, ENTER=Change command, ESC=Exit",1,1
	
  Flip	

 Wend
 FreeTimer(timer)
 If go=-1 Then screen=8 : PlaySound sMenuBack
 If go=1
  PlaySound sMenuGo
  fileout=WriteFile("data/controls.dat")
  WriteInt fileout,keyKick
  WriteInt fileout,keyPin
  WriteInt fileout,keyPick
  WriteInt fileout,keyPunch
  WriteInt fileout,keyGrab
  WriteInt fileout,keyTaunt
  WriteInt fileout,buttonKick
  WriteInt fileout,buttonPin
  WriteInt fileout,buttonPick
  WriteInt fileout,buttonPunch
  WriteInt fileout,buttonGrab
  WriteInt fileout,buttonTaunt
  CloseFile(fileout)
  screen=8
 EndIf
End Function

;////////// 6. MATCH SETUP //////////////////////////////
Function MatchSetup()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=0 : promo=0 : sectim=0
 While go=0
  ;ffff FRAME RATE LOOP ffffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	sectim=sectim-1
	If sectim<1 Then sectim=0
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) Then go=1
	EndIf
	
	If keytim=0 
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10
	 If foc<0 Then foc=15
	 If foc>15 Then foc=0
	 If KeyDown(203) Or JoyXDir()=-1
	  keytim=10
	  If foc=0 Then match=match-1 : GetMatch()
	  If foc=1 Then no_wrestlers=no_wrestlers-1
	  If foc=2 Then no_refs=no_refs-1
	  If foc=3 Then matchtype=matchtype-1
	  If foc=4 Then rules=rules-1
	  If foc=5 Then teams=teams-1
	  If foc=6 Then pins=pins-1
	  If foc=7 Then subs=subs-1
	  If foc=8 Then kos=kos-1
	  If foc=9 Then injs=injs-1
	  If foc=10 Then bleeds=bleeds-1
	  If foc=11 Then optCage=optCage-1
	  If foc=12 Then blasttim=blasttim-1 : keytim=6
	  If foc=13 Then gastim=gastim-1 : keytim=6
	  If foc=14 Then optChamps=optChamps-1
	  If foc=15 Then timelim=timelim-1 : keytim=6
	  ;If foc=16 Then promo=promo-1
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
	  keytim=10
	  If foc=0 Then match=match+1 : GetMatch()
	  If foc=1 Then no_wrestlers=no_wrestlers+1
	  If foc=2 Then no_refs=no_refs+1
	  If foc=3 Then matchtype=matchtype+1
	  If foc=4 Then rules=rules+1
	  If foc=5 Then teams=teams+1
	  If foc=6 Then pins=pins+1
	  If foc=7 Then subs=subs+1
	  If foc=8 Then kos=kos+1
	  If foc=9 Then injs=injs+1
	  If foc=10 Then bleeds=bleeds+1
	  If foc=11 Then optCage=optCage+1
	  If foc=12 Then blasttim=blasttim+1 : keytim=6
	  If foc=13 Then gastim=gastim+1 : keytim=6
	  If foc=14 Then optChamps=optChamps+1
	  If foc=15 Then timelim=timelim+1 : keytim=6
	  ;If foc=16 Then promo=promo+1
	 EndIf
	 If KeyDown(12) Then promo=promo-1 : keytim=10 : sectim=150
	 If KeyDown(13) Then promo=promo+1 : keytim=10 : sectim=150
	 If KeyDown(59) Then grate=20 : keytim=10 : ChannelPitch chSong,15000
	 If KeyDown(60) Then grate=40 : keytim=10 : ChannelPitch chSong,19000
	 If KeyDown(61) Then grate=80 : keytim=10 : ChannelPitch chSong,24000
	 If KeyDown(62) Then grate=100 : keytim=10 : ChannelPitch chSong,26000
	EndIf
	;checks
	If match>no_matches Then match=0
    If match<0 Then match=no_matches
	If no_wrestlers<2 Then no_wrestlers=2
	If no_wrestlers>no_chars Then no_wrestlers=no_chars
	If no_wrestlers>20 Then no_wrestlers=20
	If no_refs<1 Then no_refs=1
	If no_refs>5 Then no_refs=5
	If matchtype<0 Then matchtype=5
	If matchtype>5 Then matchtype=0
	If optCage<0 Then optCage=1
	If optCage>1 Then optCage=0
	If rules<0 Then rules=2
	If rules>2 Then rules=0
	If teams<0 Then teams=2
	If teams>2 Then teams=0
	If pins<0 Then pins=1
	If pins>1 Then pins=0
	If subs<0 Then subs=1
	If subs>1 Then subs=0
	If kos<0 Then kos=1
	If kos>1 Then kos=0
	If injs<0 Then injs=1
	If injs>1 Then injs=0
	If bleeds<0 Then bleeds=1
	If bleeds>1 Then bleeds=0
	If blasttim<0 Then blasttim=0
	If blasttim>20 Then blasttim=20
	If optChamps<0 Then optChamps=4
	If optChamps>4 Then optChamps=0
	If gastim<0 Then gastim=0
	If gastim>20 Then gastim=20
	If timelim<0 Then timelim=0
	If timelim>60 Then timelim=60
	If promo<0 Then promo=no_promos
	If promo>no_promos Then promo=0
	;logic checks
	If matchtype<>4 Then kos=0 : injs=0 : bleeds=0
	If matchtype=3 And timelim<5 Then timelim=5
	If matchtype=5 And timelim<5 Then timelim=5
	If teams>0 And no_wrestlers<3 Then no_wrestlers=3
	If teams=2 And no_wrestlers>10 Then no_wrestlers=10
	If teams=0 And optChamps=4 Then optChamps=0
	If teams>0 And no_wrestlers<>4 Then optChamps=0
	If teams>0 And optChamps=>2 And optChamps=<3 Then optChamps=4
		
  Next
  ;fffff END OF FRAME RATING fffffffffff 

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  ;TEXT
  SetFont font2
  If foc=0 Then Color 255,0,0 Else Color 155,0,0
  Text 400,220,"Match",1,1
  If foc=0 Then Color 255,255,255 Else Color 155,155,155
  Text 400,240,matchName$,1,1
  ;column 1
  SetFont font1
  If foc=1 Then Color 255,0,0 Else Color 155,0,0
  Text 200,300,"No. Wrestlers",1,1
  If foc=1 Then Color 255,255,255 Else Color 155,155,155
  Text 200,315,no_wrestlers,1,1
  If foc=2 Then Color 255,0,0 Else Color 155,0,0
  Text 200,335,"No. Referees",1,1
  If foc=2 Then Color 255,255,255 Else Color 155,155,155
  Text 200,350,no_refs,1,1
  If foc=3 Then Color 255,0,0 Else Color 155,0,0
  Text 200,370,"Aim",1,1
  If foc=3 Then Color 255,255,255 Else Color 155,155,155
  Text 200,385,textMatchType$(matchtype),1,1
  If foc=4 Then Color 255,0,0 Else Color 155,0,0
  Text 200,405,"Rules",1,1
  If foc=4 Then Color 255,255,255 Else Color 155,155,155
  Text 200,420,textMatchRules$(rules),1,1
  If foc=5 Then Color 255,0,0 Else Color 155,0,0
  Text 200,440,"Format",1,1
  If foc=5 Then Color 255,255,255 Else Color 155,155,155
  Text 200,455,textTeams$(teams),1,1
  ;column 2
  If foc=6 Then Color 255,0,0 Else Color 155,0,0
  Text 400,300,"Pins",1,1
  If foc=6 Then Color 255,255,255 Else Color 155,155,155
  Text 400,315,textMatchChecks$(pins),1,1
  If foc=7 Then Color 255,0,0 Else Color 155,0,0
  Text 400,335,"Submissions",1,1
  If foc=7 Then Color 255,255,255 Else Color 155,155,155
  Text 400,350,textMatchChecks$(subs),1,1
  If foc=8 Then Color 255,0,0 Else Color 155,0,0
  Text 400,370,"Knockouts",1,1
  If foc=8 Then Color 255,255,255 Else Color 155,155,155
  Text 400,385,textMatchChecks$(kos),1,1
  If foc=9 Then Color 255,0,0 Else Color 155,0,0
  Text 400,405,"Injuries",1,1
  If foc=9 Then Color 255,255,255 Else Color 155,155,155
  Text 400,420,textMatchChecks$(injs),1,1
  If foc=10 Then Color 255,0,0 Else Color 155,0,0
  Text 400,440,"Bruising",1,1
  If foc=10 Then Color 255,255,255 Else Color 155,155,155
  Text 400,455,textMatchChecks$(bleeds),1,1
  ;column 3
  If foc=11 Then Color 255,0,0 Else Color 155,0,0
  Text 600,300,"Cage",1,1
  If foc=11 Then Color 255,255,255 Else Color 155,155,155
  Text 600,315,textOnOff$(optCage),1,1
  If foc=12 Then Color 255,0,0 Else Color 155,0,0
  Text 600,335,"Blast Time",1,1
  If foc=12 Then Color 255,255,255 Else Color 155,155,155
  Text 600,350,blasttim,1,1 
  If foc=13 Then Color 255,0,0 Else Color 155,0,0
  Text 600,370,"Gas Time",1,1
  If foc=13 Then Color 255,255,255 Else Color 155,155,155
  Text 600,385,gastim,1,1 
  If foc=14 Then Color 255,0,0 Else Color 155,0,0
  Text 600,405,"Championships",1,1
  If foc=14 Then Color 255,255,255 Else Color 155,155,155
  Text 600,420,textChamps$(optChamps),1,1
  If foc=15 Then Color 255,0,0 Else Color 155,0,0
  Text 600,440,"Time Limit",1,1
  If foc=15 Then Color 255,255,255 Else Color 155,155,155
  Text 600,455,timelim,1,1 
  ;secret
  If sectim>0
   Color 255,Rnd(150,230),0
   Text 400,485,"Promo",1,1
   Color 255,255,255
   Text 400,500,promoTitle$(promo),1,1 
  EndIf
  ;advice
  Color 255,255,0
  If matchtype<>4 
   If foc=8 Or foc=9 Or foc=10 Then Text 400,520,"(This stipulation is only applicable in Elimination match types)",1,1 
  EndIf
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select option, LEFT/RIGHT=Adjust value, ENTER=Proceed, ESC=Exit",1,1
	
  Flip	

 Wend
 FreeTimer(timer)
 If go=-1 Then screen=1 : PlaySound sMenuBack
 If go=1 Then screen=7 : PlaySound sMenuGo
End Function

;//////////// MATCH PRESETS /////////////////////////////
Function GetMatch()
 If match>no_matches Then match=0
 If match<0 Then match=no_matches
 ;Confront
 If match=0
  matchName$="Confrontation"
  no_wrestlers=2 : no_refs=1 : matchtype=0 : rules=0 : teams=0
  pins=0 : subs=0 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=0
 EndIf
 ;Normal
 If match=1
  matchName$="Normal"
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=15
 EndIf
 ;Submission
 If match=2
  matchName$="Submission"
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=2 : teams=0
  pins=0 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=15
 EndIf
 ;Best Of 3
 If match=3
  matchName$="Best Of Three"
  no_wrestlers=2 : no_refs=1 : matchtype=2 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=0
 EndIf
 ;Iron Man
 If match=4
  matchName$="Iron Man"
  no_wrestlers=2 : no_refs=1 : matchtype=3 : rules=0 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=15
 EndIf
 ;Street Fight
 If match=5
  matchName$="Street Fight"
  no_wrestlers=2 : no_refs=1 : matchtype=4 : rules=0 : teams=0
  pins=0 : subs=0 : kos=1 : injs=1 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=0
 EndIf
 ;First Blood
 If match=6
  matchName$="First Blood"
  no_wrestlers=2 : no_refs=1 : matchtype=4 : rules=0 : teams=0
  pins=0 : subs=0 : kos=0 : injs=0 : bleeds=1
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=0
 EndIf
 ;Enforcer
 If match=7
  matchName$="Super Enforcement"
  no_wrestlers=2 : no_refs=2 : matchtype=1 : rules=2 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=15
 EndIf
 ;Blast Chamber
 If match=8
  matchName$="Blast Chamber"
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=0 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=1
  optCage=1 : blasttim=5 : gastim=0 : optChamps=1 : timelim=0
 EndIf
 ;Gas Chamber
 If match=9
  matchName$="Gas Chamber"
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=0 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=1
  optCage=1 : blasttim=0 : gastim=3 : optChamps=1 : timelim=0
 EndIf
 ;Torture Chamber
 If match=10
  matchName$="Torture Chamber"
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=0 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=1
  optCage=1 : blasttim=3 : gastim=2 : optChamps=1 : timelim=0
 EndIf
 ;Royal Brawl
 If match=11
  matchName$="Royal Brawl"
  no_wrestlers=4 : no_refs=1 : matchtype=4 : rules=0 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=0
 EndIf
 ;24/7
 If match=12
  matchName$="24/7 Challenge"
  no_wrestlers=4 : no_refs=1 : matchtype=5 : rules=0 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=10
 EndIf
 ;Tag Team
 If match=13
  matchName$="Tag Team"
  no_wrestlers=4 : no_refs=1 : matchtype=1 : rules=1 : teams=2
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=20
 EndIf
 ;War
 If match=14
  matchName$="War!"
  no_wrestlers=8 : no_refs=1 : matchtype=4 : rules=0 : teams=1
  pins=1 : subs=1 : kos=1 : injs=1 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=0
 EndIf
End Function

;////////// 7. ARENA SETUP //////////////////////////////
Function ArenaSetup()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1
 While go=0
  ;fff FRAME RATE LOOP ffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) Then go=1
	EndIf
	
	If keytim=0 
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10
	 If foc<1 Then foc=14
	 If foc>14 Then foc=1
	 If KeyDown(203) Or JoyXDir()=-1
	  keytim=10
	  If foc=1 Then optBG=optBG-1
	  If foc=2 Then optGround=optGround-1
	  If foc=3 Then optRing=optRing-1
	  If foc=4 Then optApron=optApron-1
	  If foc=5 Then optEntrances=optEntrances-1
	  If foc=6 Then optRailings=optRailings-1
	  If foc=7 Then optCrowd=optCrowd-1
	  If foc=8 Then optSigns=optSigns-1
	  If foc=9 Then optVideo=optVideo-1
	  If foc=10 Then no_items=no_items-1
	  If foc=11 Then optItems=optItems-1
	  If foc=12 Then no_weaps=no_weaps-1
	  If foc=13 Then optWeaps=optWeaps-1
	  If foc=14 Then optItemLoc=optItemLoc-1
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
	  keytim=10
	  If foc=1 Then optBG=optBG+1
	  If foc=2 Then optGround=optGround+1
	  If foc=3 Then optRing=optRing+1
	  If foc=4 Then optApron=optApron+1
	  If foc=5 Then optEntrances=optEntrances+1
	  If foc=6 Then optRailings=optRailings+1
	  If foc=7 Then optCrowd=optCrowd+1
	  If foc=8 Then optSigns=optSigns+1
	  If foc=9 Then optVideo=optVideo+1
	  If foc=10 Then no_items=no_items+1
	  If foc=11 Then optItems=optItems+1
	  If foc=12 Then no_weaps=no_weaps+1
	  If foc=13 Then optWeaps=optWeaps+1
	  If foc=14 Then optItemLoc=optItemLoc+1
	 EndIf
	 If KeyDown(57) Or JoyDown(2)
	  keytim=10
	  If foc=1 Then optBG=Rnd(1,no_bgs)
	  If foc=2 Then optGround=Rnd(1,no_grounds)
	  If foc=3 Then optRing=Rnd(0,no_rings)
	  If foc=4 Then optApron=Rnd(1,no_aprons)
	  If foc=7 Then optCrowd=Rnd(0,4)
	  If foc=10 Then no_items=Rnd(0,20)
	  If foc=11 Then optItems=Rnd(0,9)
	  If foc=12 Then no_weaps=Rnd(0,20)
	  If foc=13 Then optWeaps=Rnd(0,13)
	  If foc=14 Then optItemLoc=Rnd(0,4)
	 EndIf
	EndIf
	;checks
	If optBG<1 Then optBG=no_bgs
	If optBG>no_bgs Then optBG=1
	If optGround<1 Then optGround=no_grounds
	If optGround>no_grounds Then optGround=1
	If optRing<0 Then optRing=no_rings
	If optRing>no_rings Then optRing=0
	If optApron<1 Then optApron=no_aprons
	If optApron>no_aprons Then optApron=1
	If optEntrances<0 Then optEntrances=1
	If optEntrances>1 Then optEntrances=0
	If optRailings<0 Then optRailings=1
	If optRailings>1 Then optRailings=0
	If optCrowd<0 Then optCrowd=0
	If optCrowd>4 Then optCrowd=4
	If optVideo<0 Then optVideo=0
	If optVideo>2 Then optVideo=2
	If optSigns<0 Then optSigns=1
	If optSigns>1 Then optSigns=0
	If no_items<0 Then no_items=0
	If no_items>20 Then no_items=20
	If optItems>no_itemOpts Then optItems=0
	If optItems<0 Then optItems=no_itemOpts
	If no_weaps<0 Then no_weaps=0
	If no_weaps>20 Then no_weaps=20
	If optWeaps>no_weapOpts Then optWeaps=0
	If optWeaps<0 Then optWeaps=no_weapOpts
	If optItemLoc>4 Then optItemLoc=0
	If optItemLoc<0 Then optItemLoc=4
		
  Next
  ;fffff END OF FRAME RATING ffffffffffffffffffffffffffffffffffffffffff 

  ;DISPLAY
  ;TileImage gFedTile
  ;preview
   TileImage gfxGround(optGround)
   DrawImage gfxBG(optBG),66,90 : DrawImage gfxBG(optBG),400,90 : DrawImage gfxBG(optBG),734,90
   If optCrowd=>3 Then DrawImage gfxCrowd(1),400,140
   If optCrowd=>4 Then DrawImage gfxCrowd(1),-50,140 : DrawImage gfxCrowd(1),850,140
   If optSigns=1 And optCrowd=>2 Then DrawImage gSigns,200,120,2 : DrawImage gSigns,300,120,4 : DrawImage gSigns,400,120,6 : DrawImage gSigns,500,120,8 : DrawImage gSigns,600,120,10 : DrawImage gSigns,700,120,12
   If optCrowd=>1 Then DrawImage gfxCrowd(1),400,170
   If optCrowd=>2 Then DrawImage gfxCrowd(1),-50,170 : DrawImage gfxCrowd(1),850,170
   If optRailings=1 Then DrawImage gRailings,400,208
   DrawImage gEntrance,80,186
   If optVideo=1 Then DrawImage gScreen,80,82
   If optVideo=2 Then DrawImage gScreen,80,56
   DrawImage gfxRing(optRing),400,325
   DrawImage gfxApron(optApron),398,421
   DrawImage gRopes,399,340
  ;TEXT
  SetFont font1
  ;column 1
  If foc=1 Then r=255 : g=0 : b=0 Else r=155 : g=0 : b=0 
  Outline("Background",200,300,0,0,0,r,g,b)
  If foc=1 Then r=255 : g=255 : b=255 Else r=155 : g=155 : b=155 
  Outline(optBG,200,315,0,0,0,r,g,b)
  If foc=2 Then r=255 : g=0 : b=0 Else r=155 : g=0 : b=0 
  Outline("Ground",200,335,0,0,0,r,g,b)
  If foc=2 Then r=255 : g=255 : b=255 Else r=155 : g=155 : b=155 
  Outline(optGround,200,350,0,0,0,r,g,b)
  If foc=3 Then r=255 : g=0 : b=0 Else r=155 : g=0 : b=0 
  Outline("Ring",200,370,0,0,0,r,g,b)
  If foc=3 Then r=255 : g=255 : b=255 Else r=155 : g=155 : b=155 
  Outline(optRing,200,385,0,0,0,r,g,b)
  If foc=4 Then r=255 : g=0 : b=0 Else r=155 : g=0 : b=0 
  Outline("Apron",200,405,0,0,0,r,g,b)
  If foc=4 Then r=255 : g=255 : b=255 Else r=155 : g=155 : b=155 
  Outline(optApron,200,420,0,0,0,r,g,b)
  ;column 2  
  If foc=5 Then r=255 : g=0 : b=0 Else r=155 : g=0 : b=0 
  Outline("Entrances",400,300,0,0,0,r,g,b)
  If foc=5 Then r=255 : g=255 : b=255 Else r=155 : g=155 : b=155 
  If optEntrances=0 Then Outline("Skip",400,315,0,0,0,r,g,b)
  If optEntrances=1 Then Outline("View",400,315,0,0,0,r,g,b)
  If foc=6 Then r=255 : g=0 : b=0 Else r=155 : g=0 : b=0 
  Outline("Railings",400,335,0,0,0,r,g,b)
  If foc=6 Then r=255 : g=255 : b=255 Else r=155 : g=155 : b=155 
  Outline(textOnOff$(optRailings),400,350,0,0,0,r,g,b)
  If foc=7 Then r=255 : g=0 : b=0 Else r=155 : g=0 : b=0 
  Outline("Attendance",400,370,0,0,0,r,g,b)
  If foc=7 Then r=255 : g=255 : b=255 Else r=155 : g=155 : b=155 
  If optCrowd=0 Then Outline("Empty",400,385,0,0,0,r,g,b)
  If optCrowd=1 Then Outline("Poor",400,385,0,0,0,r,g,b)
  If optCrowd=2 Then Outline("Average",400,385,0,0,0,r,g,b)
  If optCrowd=3 Then Outline("Good",400,385,0,0,0,r,g,b)
  If optCrowd=4 Then Outline("Sold Out!",400,385,0,0,0,r,g,b)  
  If foc=8 Then r=255 : g=0 : b=0 Else r=155 : g=0 : b=0 
  Outline("Fan Signs",400,405,0,0,0,r,g,b)
  If foc=8 Then r=255 : g=255 : b=255 Else r=155 : g=155 : b=155 
  Outline(textOnOff$(optSigns),400,420,0,0,0,r,g,b)
  If foc=9 Then r=255 : g=0 : b=0 Else r=155 : g=0 : b=0 
  Outline("Video Screen",400,440,0,0,0,r,g,b)
  If foc=9 Then r=255 : g=255 : b=255 Else r=155 : g=155 : b=155 
  If optVideo=0 Then Outline("None",400,455,0,0,0,r,g,b)
  If optVideo=1 Then Outline("Mounted Low",400,455,0,0,0,r,g,b)
  If optVideo=2 Then Outline("Mounted High",400,455,0,0,0,r,g,b)
  ;column 3
  If foc=10 Then r=255 : g=0 : b=0 Else r=155 : g=0 : b=0 
  Outline("No. Items",600,300,0,0,0,r,g,b)
  If foc=10 Then r=255 : g=255 : b=255 Else r=155 : g=155 : b=155 
  Outline(no_items,600,315,0,0,0,r,g,b)
  If foc=11 Then r=255 : g=0 : b=0 Else r=155 : g=0 : b=0 
  Outline("Item Selection",600,335,0,0,0,r,g,b)
  If foc=11 Then r=255 : g=255 : b=255 Else r=155 : g=155 : b=155 
  Outline(textItemSet$(optItems),600,350,0,0,0,r,g,b)  
  If foc=12 Then r=255 : g=0 : b=0 Else r=155 : g=0 : b=0 
  Outline("No. Weapons",600,370,0,0,0,r,g,b)
  If foc=12 Then r=255 : g=255 : b=255 Else r=155 : g=155 : b=155 
  Outline(no_weaps,600,385,0,0,0,r,g,b)
  If foc=13 Then r=255 : g=0 : b=0 Else r=155 : g=0 : b=0 
  Outline("Weapon Selection",600,405,0,0,0,r,g,b)
  If foc=13 Then r=255 : g=255 : b=255 Else r=155 : g=155 : b=155 
  Outline(textWeapSet$(optWeaps),600,420,0,0,0,r,g,b)
  If foc=14 Then r=255 : g=0 : b=0 Else r=155 : g=0 : b=0 
  Outline("Item Locations",600,440,0,0,0,r,g,b)
  If foc=14 Then r=255 : g=255 : b=255 Else r=155 : g=155 : b=155 
  Outline(textItemLoc$(optItemLoc),600,455,0,0,0,r,g,b)
  ;inst
  SetFont font1
  Outline("UP/DOWN=Select option, LEFT/RIGHT=Adjust value, ENTER=Proceed, ESC=Exit",400,580,0,0,0,200,200,200)
	
  Flip	

 Wend
 FreeTimer(timer)
 If go=-1 Then screen=6 : PlaySound sMenuBack
 If go=1 Then screen=9 : PlaySound sMenuGo
End Function

;////////// 9. WRESTLER SELECTION | 12. REFREE SELECTION ////////////////
Function WrestlerSetup(task) ;0=find wrestlers,1=find refs
 ClsColor 0,0,0
 If game=1 Then no_wrestlers=1
 foc=1 : no_plays=no_wrestlers+no_refs
 If task=0 Then start=1 : needed=no_wrestlers
 If task=1 Then start=no_wrestlers+1 : needed=no_wrestlers+no_refs
 Load()
 no_slots=no_chars
 For count=1 To no_chars
  slotChar(count)=count ;temporary measure! (don't do this in management game)
  charSelected(slotChar(count))=-1
 Next
 For count=start To needed
  pChar(count)=0 : pControl(count)=0
 Next
 ;;;;
 timer=CreateTimer(frate)
 go=0 : gotim=0
 While go=0
  ;fff FRAME RATE LOOP ffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) 
	  If foc=0 And chosen=needed Then go=1
	  If game=1 Then go=1
	 EndIf
	EndIf
	
	;keys and pad gone?
	keysSelected=0 : padSelected=0
	For cyc=1 To no_chars
	 If charSelected(slotChar(cyc))=1 Then keysSelected=1
	 If charSelected(slotChar(cyc))=2 Then padSelected=1
	Next
	If task=1
	  For cyc=1 To no_wrestlers
	   If pControl(cyc)=1 Then keysSelected=1
	   If pControl(cyc)=2 Then padSelected=1
	  Next
	EndIf
	If game=1 Then keysSelected=1 : padSelected=1
	
	;configure
	If keytim=0 And gotim>20
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-6 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+6 : keytim=10
	 If KeyDown(203) Or JoyXDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(205) Or JoyXDir()=1 Then foc=foc+1 : keytim=10
	 If KeyDown(57) Or JoyDown(2) 
	  keytim=6
	  If chosen=needed Then foc=0 Else foc=Rnd(1,no_slots)
	 EndIf
	 ;select
	 clicker=0
	 If game=0 And foc>0 Then clicker=1
	 If game=1 And foc=>37 Then clicker=1
	 If clicker=1
	  If KeyDown(28) Or JoyDown(1)
	   keytim=10
	   For count=start To needed
	    If pChar(count)=0 And charSelected(slotChar(foc))=-1 Then pChar(count)=slotChar(foc) : Exit
	   Next
	   If chosen<needed Or charSelected(slotChar(foc))>-1
	    charSelected(slotChar(foc))=charSelected(slotChar(foc))+1
	    If charSelected(slotChar(foc))=1 And keysSelected=1 Then charSelected(slotChar(foc))=2
	    If charSelected(slotChar(foc))=2 And padSelected=1 Then charSelected(slotChar(foc))=-1
	   EndIf
	  EndIf
	 EndIf
	EndIf
	;foc checks
	If game=0
	  If chosen=needed
	   If foc<0 Then foc=no_slots
	   If foc>no_slots Then foc=0
	  Else
	   If foc<1 Then foc=no_slots
	   If foc>no_slots Then foc=1
	  EndIf
	EndIf
	If game=1
	  If chosen=needed
	   If foc<0 Then foc=no_slots
	   If foc>no_slots Then foc=0
	  Else
	   If foc<37 Then foc=no_slots
	   If foc>no_slots Then foc=37
	  EndIf
	EndIf
	;checks
	chosen=start-1
	For cyc=1 To no_chars
	 If charSelected(slotChar(cyc))=>0 
	  chosen=chosen+1 ;count selections
	  If game=1 Then player(playslot)=slotChar(cyc)
	 EndIf
	Next
	If charSelected(slotChar(foc))>2 Then charSelected(slotChar(foc))=-1 ;cycle control method
	For count=start To needed
	  If charSelected(pChar(count))=-1 Then pChar(count)=0 ;deselect character
	  pControl(count)=charSelected(pChar(count))
	Next
		
  Next
  ;fffff END OF FRAME RATING ffffffffff 

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  If foc>0 And task=0
   If charManager(slotChar(foc))>0 And optManagers=1 And no_wrestlers=<10
    DrawImage gLegs,90,145,charLegs2(charManager(slotChar(foc)))-1
    DrawImage gBodies,91,88,charBody2(charManager(slotChar(foc)))-1
    DrawImage gHeads,89,83,charHead2(charManager(slotChar(foc)))-1
   EndIf
   DrawImage gLegs,110,150,charLegs1(slotChar(foc))-1
   DrawImage gBodies,111,93,charBody1(slotChar(foc))-1
   DrawImage gHeads,109,88,charHead1(slotChar(foc))-1
  EndIf
  If foc>0 And task=1
   DrawImage gLegs,110,150,charLegs3(slotChar(foc))-1
   DrawImage gBodies,111,93,charBody3(slotChar(foc))-1
   DrawImage gHeads,109,88,charHead3(slotChar(foc))-1
  EndIf
  ;stats
  If foc>0
   Color 255,180,0
   SetFont font2
   Text 205,65,charName$(slotChar(foc)),1,1
   SetFont font1
   Text 150,80, "Popularity:"
   Text 146,95, "Endurance:"
   Text 158,110,"Strength:"
   Text 182,125,"Skill:"
   Text 172,140,"Agility:"
   Text 161,160,"Finisher:"
   Color 255,255,255
   Text 217,80,charPop(slotChar(foc))
   Text 217,95,charEnd(slotChar(foc))
   Text 217,110,charStr(slotChar(foc))
   Text 217,125,charSkl(slotChar(foc))
   Text 217,140,charAgl(slotChar(foc))
   Text 217,160,movName$(movSpecial(charMovSpec(slotChar(foc))))
   If champWorld=slotChar(foc) Then DrawImage gBelt1,280,90
   If champInter=slotChar(foc) Then DrawImage gBelt2,280,110
   If champTag1=slotChar(foc) Or champTag2=slotChar(foc) Then DrawImage gBelt3,280,130
  EndIf 
  ;legend
  If game=0
   Color 255,0,0 : Rect 550,100,100,15,1
   Color 0,0,255 : Rect 550,120,100,15,1
   Color 155,0,155 : Rect 550,140,100,15,1
   Color 155,155,155
   Text 600,107,"CPU",1,1
   Text 600,127,"Keyboard",1,1
   Text 600,147,"Gamepad",1,1
  EndIf
  ;boxes
  For cyc=1 To no_slots
   If game=1 And cyc<37 Then Color 5,5,5 Else Color 50,50,50
   If charSelected(slotChar(cyc))=0 Then Color 255,0,0
   If charSelected(slotChar(cyc))=1 Then Color 0,0,255
   If charSelected(slotChar(cyc))=2 Then Color 155,0,155
   Rect slotX(cyc),slotY(cyc),100,15,1 
   If foc=cyc Then Color 255,Rnd(130,230),0 Else Color 100,100,100
   Rect slotX(cyc),slotY(cyc),100,15,0
   If game=0
    If champWorld=slotChar(cyc) Then DrawImage gBelt1,slotX(cyc)+40,slotY(cyc)+4
    If champInter=slotChar(cyc) Then DrawImage gBelt2,slotX(cyc)+50,slotY(cyc)+7
    If champTag1=slotChar(cyc) Or champTag2=slotChar(cyc) Then DrawImage gBelt3,slotX(cyc)+60,slotY(cyc)+10
   EndIf
   SetFont font1
   If game=1 And cyc<37 Then Color 25,25,25 Else Color 155,155,155
   If foc=cyc Then Color 255,Rnd(130,230),0
   Text slotX(cyc)+50,slotY(cyc)+7,Left$(charName$(slotChar(cyc)),15),1,1
  Next
  ;normal text
  If game=0
   SetFont font1
   Color 255,255,255
   If task=0 Then Text 50,550,chosen+"/"+needed+" Wrestlers",0,1
   If task=1 Then Text 50,550,(chosen-no_wrestlers)+"/"+(needed-no_wrestlers)+" Referees",0,1
   If foc=0 
    Color 255,Rnd(130,230),0 
   Else 
    If chosen=needed Then Color 0,255,0 Else Color 255,0,0
   EndIf
   Text 400,550,"PROCEED",1,1
  EndIf
  ;inst
  SetFont font1
  Color 100,100,100
  If game=0 Then Text 400,580,"DIRECTION=Select character, ENTER/BUTTON1=Cycle control method, ESC=Exit",1,1
  If game=1 Then Text 400,580,"DIRECTION=Select character, ENTER/BUTTON1=Proceed, ESC=Exit",1,1
	
  Flip	
  
  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf

 Wend
 FreeTimer(timer)
 If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
 If go=-1 And task=0 Then screen=7
 If go=-1 And task=1 Then screen=9
 If go=1 And task=0 Then screen=12
 If go=1 And task=1 
   If teams=0 Then screen=5 Else screen=13
 EndIf
 If go=1 And game=1 Then saver=player(playslot) : screen=3
 If go=-1 And game=1 Then player(playslot)=0 : screen=15
End Function

;////////// 13. TEAM SELECTION ////////////////
Function TeamSetup()
 ClsColor 0,0,0
 For count=1 To no_plays
  pTeam(count)=0
 Next
 For count=1 To no_wrestlers
  If count=<(no_wrestlers/2) Then pTeam(count)=1 Else pTeam(count)=2
 Next
 listStart=300-(20*(no_wrestlers/2))
 If listStart<100 Then listStart=100
 ;;;;
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1
 While go=0
  ;fff FRAME RATE LOOP ffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) 
	  If teams=<1 Then go=1
	  If teams=2 And guysleft1=<5 And guysleft2=<5 Then go=1
	 EndIf
	EndIf

	;calculate
	guysleft1=0 : guy1=0 : guysleft2=0 : guy2=0
	For count=1 To no_wrestlers
	 If pTeam(count)=1 Then guysleft1=guysleft1+1 : guy1=count
	 If pTeam(count)=2 Then guysleft2=guysleft2+1 : guy2=count
	Next
	guy1=0
	For count=1 To no_wrestlers
	 If pTeam(count)=1 Then guy1=count : Exit
	Next
	guy2=0
	For count=1 To no_wrestlers
	 If pTeam(count)=2 Then guy2=count : Exit
	Next
	
	;configure
	If keytim=0 And gotim>20
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10
	 If foc<1 Then foc=no_wrestlers
	 If foc>no_wrestlers Then foc=1
	 If KeyDown(203) Or JoyXDir()=-1 
	  If guysleft2>1 And foc>0 Then pTeam(foc)=1 : keytim=10
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
	  If guysleft1>1 And foc>0 Then pTeam(foc)=2 : keytim=10
	 EndIf
	EndIf
	;checks
	If optTagControl>1 Then optTagControl=0
	If optTagControl<0 Then optTagControl=1
	If teams<2 Then optTagControl=1
		
  Next
  ;fffff END OF FRAME RATING ffffffffff 

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  DrawImage gVs,400,300
  ;boxes
  For cyc=1 To no_wrestlers
   Color 50,50,50
   If pControl(cyc)=0 Then Color 255,0,0
   If pControl(cyc)=1 Then Color 0,0,255
   If pControl(cyc)=2 Then Color 155,0,155
   If pTeam(cyc)=1 Then listX=200 Else listX=500
   listY=listStart+(20*(cyc-1))
   Rect listX,listY,100,15,1 
   If foc=cyc Then Color 255,Rnd(130,230),0 Else Color 100,100,100
   Rect listX,listY,100,15,0
   SetFont font1
   If foc=cyc Then Color 255,Rnd(130,230),0 Else Color 155,155,155
   Text listX+50,listY+7,Left$(charName$(pChar(cyc)),15),1,1
   ;graphic
   If pTeam(cyc)=1 Then listX=170 Else listX=625
   DrawImage gLegs,listX,listY+47,charLegs1(pChar(cyc))-1
   DrawImage gBodies,listX+1,listY-10,charBody1(pChar(cyc))-1
   DrawImage gHeads,listX-1,listY-15,charHead1(pChar(cyc))-1
  Next
  ;normal text
  If teams=2
   If guysleft1>5 Or guysleft2>5
    SetFont font1
    Color Rnd(180,255),0,0
    Text 400,550,"Tag Teams cannot consist of more than 5 wrestlers!",1,1
   EndIf
  EndIf
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select character, LEFT/RIGHT=Change team, ENTER/BUTTON1=Proceed, ESC=Exit",1,1
	
  Flip	
  
  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf

 Wend
 FreeTimer(timer)
 If go=-1 Then screen=12 : PlaySound sMenuBack
 If go=1 Then screen=5 : PlaySound sMenuGo
End Function

;////////// 15. CAREER MENU ///////////////////////////////////////////////////
Function CareerMenu()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 go=0 : gotim=0 : playslot=1
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) Then go=1
	EndIf
	 
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then playslot=playslot-1 : keytim=10
	 If KeyDown(208) Or JoyYDir()=1 Then playslot=playslot+1 : keytim=10
	 If KeyDown(14) Then player(playslot)=0 : stage(playslot)=1 : route(playslot)=1 : score(playslot)=0 : PlaySound sTrash : keytim=10
	 If KeyDown(19) And KeyDown(25) And player(playslot)>0 Then go=2
	EndIf
	If playslot<1 Then playslot=3
	If playslot>3 Then playslot=1
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  If player(playslot)>0 Then DrawWrestler(player(playslot))
  ;TEXT
  SetFont font1
  ;slot1
  Color 50,50,50 : Rect 300,285,200,30,1
  If playslot=1 Then Color 255,0,0 Else Color 100,100,100
  Rect 300,285,200,30,0
  If player(1)>0 Then Text 400,300,"1. "+charName$(player(1))+" (Week "+stage(1)+")",1,1
  If player(1)=0 Then Text 400,300,"1. EMPTY",1,1
  ;slot2
  Color 50,50,50 : Rect 300,335,200,30,1
  If playslot=2 Then Color 255,0,0 Else Color 100,100,100
  Rect 300,335,200,30,0
  If player(2)>0 Then Text 400,350,"2. "+charName$(player(2))+" (Week "+stage(2)+")",1,1
  If player(2)=0 Then Text 400,350,"2. EMPTY",1,1
  ;slot3
  Color 50,50,50 : Rect 300,385,200,30,1
  If playslot=3 Then Color 255,0,0 Else Color 100,100,100
  Rect 300,385,200,30,0
  If player(3)>0 Then Text 400,400,"3. "+charName$(player(3))+" (Week "+stage(3)+")",1,1
  If player(3)=0 Then Text 400,400,"3. EMPTY",1,1 
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select slot, BACKSPACE=Erase, ENTER/BUTTON1=Proceed, ESC=Exit",1,1
	
  Flip	

 Wend
 FreeTimer(timer)
 If go=-1 Then screen=1 : PlaySound sMenuBack
 If go=1 Then screen=16 : PlaySound sMenuGo
 If go=1 And player(playslot)=0 Then screen=9
 If go=2 Then screen=18
End Function

;////////// 16. CAREER SCREEN ///////////////////////////////////////////////////
Function Career()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1 : scroller=450 : leavetim=0
 If stage(playslot)=<1 Then stage(playslot)=1 : route(playslot)=1 : score(playslot)=0
 SaveProgress()
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	leavetim=leavetim-1
	If leavetim<1 Then leavetim=0
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) Then go=1
	EndIf
	 
	If keytim=0
	 If KeyDown(203) Or JoyXDir()=-1 Then scroller=scroller+10 : leavetim=60
	 If KeyDown(205) Or JoyXDir()=1 Then scroller=scroller-10 : leavetim=60
	 If KeyDown(29) And KeyDown(12) Then stage(playslot)=stage(playslot)-1 : keytim=10 : route(playslot)=1
	 If KeyDown(29) And KeyDown(13) Then stage(playslot)=stage(playslot)+1 : keytim=10 : route(playslot)=1
	 If KeyDown(14) Then stage(playslot)=1 : route(playslot)=1 : score(playslot)=0 : PlaySound sTrash : keytim=10
	 If KeyDown(18)
	  keytim=10
	  If expert=0 Then expert=1 : PlaySound sCrowd(5) Else expert=0
	 EndIf
	EndIf
	If leavetim=0
	 If scroller<scrollerT Then scroller=scroller+5
	 If scroller>scrollerT Then scroller=scroller-5
	EndIf
	If gotim<2 Then scroller=scrollerT-150
	If scroller>450 Then scroller=450
	If scroller<-1220 Then scroller=-1220
	If stage(playslot)<1 Then stage(playslot)=48
	If stage(playslot)>48 Then stage(playslot)=1
	If stage(playslot)=1 Or stage(playslot)=48 Then route(playslot)=1
	GetStage()
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  If optApron=<2 Then DrawImage gVideo(2),400,120 Else DrawImage gPPVid(optApron),400,120
  If KeyDown(57) Or JoyDown(2) Then DrawWrestler(player(playslot))
  ;TEXT
  ;weeks
  SetFont font1
  weekX=400
  For cyc=1 To 48
   Color 255,255,255
   If stage(playslot)=cyc And expert=0 Then Color 255,Rnd(130,230),0
   If stage(playslot)=cyc And expert=1 Then Color Rnd(130,255),0,0
   If stage(playslot)=cyc Then Oval (scroller-weekX)-15,285,30,30,0 : scrollerT=weekX+300
   DrawImage gIcon(gDate(cyc)),scroller-weekX,300
   Text scroller-weekX,300,cyc,1,1
   If stage(playslot)=cyc And route(playslot)=1 Then DrawImage gHeads,scroller-weekX,275,charHead1(player(playslot))-1
   If stage(playslot)=cyc And route(playslot)=0 Then DrawImage gHeads,scroller-weekX,325,charHead1(player(playslot))-1
   weekX=weekX-50
  Next
  ;month blocks
  monthX=400
  For cyc=1 To 12
   Color 50,50,50
   Rect scroller-monthX,345,150,16,1
   Color 100,100,100
   Rect scroller-monthX,345,150,16,0
   monthX=monthX-200
  Next
  ;months
  SetFont font1
  If stage(playslot)=>1 And stage(playslot)=<4 Then Color 255,Rnd(130,230),0 Else Color 155,155,155
  Text scroller-325,352,"January",1,1
  If stage(playslot)=>5 And stage(playslot)=<8 Then Color 255,Rnd(130,230),0 Else Color 155,155,155
  Text scroller-125,352,"February",1,1 
  If stage(playslot)=>9 And stage(playslot)=<12 Then Color 255,Rnd(130,230),0 Else Color 155,155,155
  Text scroller+75,352,"March",1,1
  If stage(playslot)=>13 And stage(playslot)=<16 Then Color 255,Rnd(130,230),0 Else Color 155,155,155
  Text scroller+275,352,"April",1,1
  If stage(playslot)=>17 And stage(playslot)=<20 Then Color 255,Rnd(130,230),0 Else Color 155,155,155
  Text scroller+475,352,"May",1,1
  If stage(playslot)=>21 And stage(playslot)=<24 Then Color 255,Rnd(130,230),0 Else Color 155,155,155
  Text scroller+675,352,"June",1,1 
  If stage(playslot)=>25 And stage(playslot)=<28 Then Color 255,Rnd(130,230),0 Else Color 155,155,155
  Text scroller+875,352,"July",1,1
  If stage(playslot)=>29 And stage(playslot)=<32 Then Color 255,Rnd(130,230),0 Else Color 155,155,155
  Text scroller+1075,352,"August",1,1
  If stage(playslot)=>33 And stage(playslot)=<36 Then Color 255,Rnd(130,230),0 Else Color 155,155,155
  Text scroller+1275,352,"September",1,1
  If stage(playslot)=>37 And stage(playslot)=<40 Then Color 255,Rnd(130,230),0 Else Color 155,155,155
  Text scroller+1475,352,"October",1,1 
  If stage(playslot)=>41 And stage(playslot)=<44 Then Color 255,Rnd(130,230),0 Else Color 155,155,155
  Text scroller+1675,352,"November",1,1
  If stage(playslot)=>45 And stage(playslot)=<48 Then Color 255,Rnd(130,230),0 Else Color 155,155,155
  Text scroller+1875,352,"December",1,1
  ;stats
  SetFont font1
  Color 200,0,200
  If stage(playslot)>1
   scoretemp#=score(playslot) : stagetemp#=stage(playslot)-1
   winav#=scoretemp#/stagetemp#
   winrate#=winav#*100
   Text 400,400,"Successful weeks with the company: "+score(playslot)+" ("+Int(winrate#)+"%)",1,1
  EndIf

  ;SUCCESSFUL ROUTE DESCRIPTIONS
  If route(playslot)=1
   ;January
   If stage(playslot)=1 
    SetFont font2 : Color 255,170,0 : Text 400,200,"Opening Night Brawl",1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"4 lucky hopefuls battle for a contract!",1,1
   EndIf
   If stage(playslot)=2 
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(19),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Your first professional match!",1,1
   EndIf
   If stage(playslot)=3 
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(13),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"A disgruntled wrestler wants to confront you...",1,1
   EndIf
   If stage(playslot)=4 
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" & ??? Vs "+charName$(19)+" & "+charName$(13),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Your first pay-per-view event - a tag team match!",1,1
   EndIf
   ;February
   If stage(playslot)=5 
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(18),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"The first round of the Inter title tournament...",1,1
   EndIf
   If stage(playslot)=6 
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(11),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"The quarter-finals of the Inter title tournament...",1,1
   EndIf
   If stage(playslot)=7 
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(16),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"The semi-finals of the Inter title tournament...",1,1
   EndIf
   If stage(playslot)=8 
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(26),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"The first ever Inter champion will be crowned tonight!",1,1
   EndIf
   ;March
   If stage(playslot)=9 
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" & "+charName$(26)+" Vs "+charName$(15)+" & "+charName$(27),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Your first night as Inter champion!",1,1
   EndIf
   If stage(playslot)=10 
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(21),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Your first Inter title defence...",1,1
   EndIf
   If stage(playslot)=11
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" & "+charName$(26)+" Vs "+charName$(12)+" & "+charName$(21),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"A tag team contest to prepare you for next week's big match...",1,1
   EndIf
   If stage(playslot)=12
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(26)+" Vs "+charName$(12),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"A 3-way hardcore match for the Inter championship!",1,1
   EndIf
   ;April
   If stage(playslot)=13 
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(6),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"An Inter title defence...",1,1
   EndIf
   If stage(playslot)=14 
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" & "+charName$(12)+" Vs "+charName$(14)+" & "+charName$(15),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"A contendership match for the Tag Team titles...",1,1
   EndIf
   If stage(playslot)=15
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(5),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"A local wrestler wants a shot at the Inter title!",1,1
   EndIf
   If stage(playslot)=16
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" & "+charName$(12)+" Vs "+charName$(8)+" & "+charName$(9),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"You have a shot against the Tag Team champions!",1,1
   EndIf
   ;May
   If stage(playslot)=17 
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" & "+charName$(12)+" Vs "+charName$(29)+" & "+charName$(30),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Some unsavoury characters have joined Federation Online...",1,1
   EndIf
   If stage(playslot)=18 
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(29),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"You must defend the Inter title...",1,1
   EndIf
   If stage(playslot)=19
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" & "+charName$(12)+" Vs "+charName$(13)+" & "+charName$(19),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"You must defend the Tag Team titles...",1,1
   EndIf
   If stage(playslot)=20
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(30),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"You must defend the Inter title inside a Steel Cage!",1,1
   EndIf
   ;June
   If stage(playslot)=21 
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" & "+charName$(12)+" Vs "+charName$(8)+" & "+charName$(9),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"A Tag Team title defence against the former champions...",1,1
   EndIf
   If stage(playslot)=22
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" & "+charName$(12)+" Vs "+charName$(29)+" & "+charName$(30),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"You must defend the Tag titles in hardcore conditions!",1,1
   EndIf
   If stage(playslot)=23
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(14),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Back to being a singles wrestler...",1,1
   EndIf
   If stage(playslot)=24
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs ???",1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Who have the viewers voted to see you wrestle?",1,1
   EndIf
   ;July
   If stage(playslot)=25
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(16),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Continue to rebuild your solo career...",1,1
   EndIf
   If stage(playslot)=26
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs ???",1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"MDickie has a 'challenge' for you...",1,1
   EndIf
   If stage(playslot)=27
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(25),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Continue to rebuild your solo career...",1,1
   EndIf
   If stage(playslot)=28
    SetFont font2 : Color 255,170,0 : Text 400,200,"Million Dollar Brawl",1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Who wants to be a millionaire?",1,1
   EndIf
   ;August
   If stage(playslot)=29
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(11),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"You will be presented with your $1'000'000 prize!",1,1
   EndIf
   If stage(playslot)=30
    SetFont font2 : Color 255,170,0 : Text 400,200,"Doctor's Opinion",1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Your health will be discussed during Federation Focus...",1,1
   EndIf
   If stage(playslot)=31
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(1),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Preparation for your big World title match next week...",1,1
   EndIf
   If stage(playslot)=32
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(3),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Your chance to become the World champion!",1,1
   EndIf
   ;September
   If stage(playslot)=33
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" & "+charName$(1)+" Vs "+charName$(2)+" & "+charName$(18),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Your first night as World champion!",1,1
   EndIf
   If stage(playslot)=34
    SetFont font2 : Color 255,170,0 : Text 400,200,"The Favour",1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,charName$(1)+" will reveal what he wants from you...",1,1
   EndIf
   If stage(playslot)=35
    SetFont font2 : Color 255,170,0 : Text 400,200,"The Lethal Draw",1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Who will you draw as your tag partner for next week's PPV?",1,1
   EndIf
   If stage(playslot)=36
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" & "+charName$(31)+" Vs "+charName$(3)+" & "+charName$(20),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"The odd couples clash at Lethal Lottery!",1,1
   EndIf
   ;October
   If stage(playslot)=37
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(3),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"A rematch for the World championship...",1,1
   EndIf
   If stage(playslot)=38
    SetFont font2 : Color 255,170,0 : Text 400,200,"Career Guidance",1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Several wrestlers want to discuss your career during Federation Focus...",1,1
   EndIf
   If stage(playslot)=39
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" & "+charName$(17)+" Vs "+charName$(22)+" & "+charName$(11),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Somebody in the company sympathises with your plight...",1,1
   EndIf
   If stage(playslot)=40
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(17),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"MDickie has booked you against your new friend?!",1,1
   EndIf
   ;November
   If stage(playslot)=41
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(2),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"You must defend the World championship...",1,1
   EndIf
   If stage(playslot)=42
    SetFont font2 : Color 255,170,0 : Text 400,200,"The Documentary",1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"You have been asked to give an interview to the TV crew...",1,1
   EndIf
   If stage(playslot)=43
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs The TV Crew",1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"A handicap streetfight to defend the honour of the wrestling business!",1,1
   EndIf
   If stage(playslot)=44
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(7),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"You must defend the World championship...",1,1
   EndIf
   ;December
   If stage(playslot)=45
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(26)+" Vs "+charName$(5),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"You're booked to referee this Inter title match?!",1,1
   EndIf
   If stage(playslot)=46
    SetFont font2 : Color 255,170,0 : Text 400,200,"The Last Resort",1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"MDickie has the 'offer of a liftime' for you...",1,1
   EndIf
   If stage(playslot)=47
    SetFont font2 : Color 255,170,0 : Text 400,200,"The Last Request",1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"You have been given a 'last request' for what could be your last match...",1,1
   EndIf
   If stage(playslot)=48
    SetFont font2 : Color 255,170,0 : Text 400,200,charName$(player(playslot))+" Vs "+charName$(20),1,1
    SetFont font1 : Color 255,255,255 : Text 400,220,"Federation Online is ON THE LINE!!!",1,1
   EndIf
  EndIf
  ;LOSING ROUTE
  If route(playslot)=0
    SetFont font2 : Color 85,85,85 : Text 400,200,"Dark Match",1,1
    SetFont font1 : Color 155,155,155 : Text 400,220,"You're on the route to failure! Keep winning to elevate yourself...",1,1
  EndIf
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"LEFT/RIGHT=Browse calendar, ENTER/BUTTON1=Play, SPACE/BUTTON2=View wrestler, ESC=Exit",1,1
	
  Flip	
  
  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf

 Wend
 FreeTimer(timer)
 If go=-1 Then screen=15 : PlaySound sMenuBack
 If go=1 Then GetStage() : screen=5 : PlaySound sMenuGo
End Function

;////////// 18. Ending ///////////////////////////////////////////////////
Function Ending()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1 : PlaySound sCrowd(2)
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	gotim=gotim+1
	If gotim>100 
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) Or JoyDown(1) Then go=1
	EndIf
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gPaper,400,319
  DrawImage gLegs,196,352+47,charLegs1(player(playslot))-1
  DrawImage gBodies,196+1,352-10,charBody1(player(playslot))-1
  DrawImage gHeads,196-1,352-15,charHead1(player(playslot))-1
	
  Flip	
  
  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf

 Wend
 FreeTimer(timer)
 PlaySound sMenuBack
 screen=17
End Function

;Draw Wrestler Stats
Function DrawWrestler(w)
   DrawImage gLegs,110,150,charLegs1(w)-1
   DrawImage gBodies,111,93,charBody1(w)-1
   DrawImage gHeads,109,88,charHead1(w)-1
   ;stats
   Color 255,180,0
   SetFont font2
   Text 205,65,charName$(w),1,1
   SetFont font1
   Text 150,80, "Popularity:"
   Text 146,95, "Endurance:"
   Text 158,110,"Strength:"
   Text 182,125,"Skill:"
   Text 172,140,"Agility:"
   Text 161,160,"Finisher:"
   Color 255,255,255
   Text 217,80,charPop(w)
   Text 217,95,charEnd(w)
   Text 217,110,charStr(w)
   Text 217,125,charSkl(w)
   Text 217,140,charAgl(w)
   Text 217,160,movName$(movSpecial(charMovSpec(w)))
   If champWorld=w Then DrawImage gBelt1,280,90
   If champInter=w Then DrawImage gBelt2,280,110
   If champTag1=w Or champTag2=w Then DrawImage gBelt3,280,130
End Function

;////////// LOADING MATCH ////////////////
Function Loading(cyc)
  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo1,400,200
  ;hiding logic
  For count=1 To no_wrestlers+no_refs
   pHide(count)=0
  Next
  If game=1
   If stage(playslot)=4 Or stage(playslot)=24 Or stage(playslot)=26 Or stage(playslot)=35 Then pHide(2)=1
   If stage(playslot)=35 Then pHide(3)=1
  EndIf
  ;titles
  If champLine=1 Then DrawImage gBelt1,400,300
  If champLine=2 Then DrawImage gBelt2,400,300
  If champLine=3 Then DrawImage gBelt3,390,295 : DrawImage gBelt3,410,305
  ;refs
  If matchtype>0
   For count=no_wrestlers+1 To no_wrestlers+no_refs
    If pJob(count)=1
     If count=no_wrestlers+4 Then listX=360 : listY=345
     If count=no_wrestlers+5 Then listX=440 : listY=345
     If count=no_wrestlers+2 Then listX=380 : listY=340
     If count=no_wrestlers+3 Then listX=420 : listY=340
     If count=no_wrestlers+1 Then listX=400 : listY=340
     DrawImage gLegs,listX,listY+47,charLegs3(pChar(count))-1
     DrawImage gBodies,listX+1,listY-10,charBody3(pChar(count))-1
     DrawImage gHeads,listX-1,listY-15,charHead3(pChar(count))-1
    EndIf
    If count=cyc And pHide(count)=0
     SetFont font1 : Color 100,100,100
     If game=1 And pChar(count)=>31 And pChar(count)=<36 Then Text listX,445,"Referee",1,1 Else Text listX,445,charName$(pChar(count)),1,1 
    EndIf
   Next
  EndIf
  ;singles match
  If teams=0 And no_wrestlers=2
   For count=1 To no_wrestlers
    If pJob(count)=0
     If count=1 Then listX=300 : listY=350 Else listX=500 : listY=350
     If pHide(count)=0
      If matchtype=0
       DrawImage gLegs,listX,listY+47,charLegs2(pChar(count))-1
       DrawImage gBodies,listX+1,listY-10,charBody2(pChar(count))-1
       DrawImage gHeads,listX-1,listY-15,charHead2(pChar(count))-1
      Else
       DrawImage gLegs,listX,listY+47,charLegs1(pChar(count))-1
       DrawImage gBodies,listX+1,listY-10,charBody1(pChar(count))-1
       DrawImage gHeads,listX-1,listY-15,charHead1(pChar(count))-1
      EndIf
     Else
      DrawImage gMystery,listX,listY+30
     EndIf
    EndIf
    If count=cyc And pHide(count)=0
     SetFont font1 : Color 100,100,100
     Text listX,listY+95,charName$(pChar(count)),1,1 
    EndIf
   Next
  EndIf
  ;team match
  If teams>0
   teamX1=300 : teamX2=500 : listY=350
   For count=1 To no_wrestlers
    If pJob(count)=0
     If pTeam(count)=1 Then listX=teamX1 : teamX1=teamX1-30 
     If pTeam(count)=2 Then listX=teamX2 : teamX2=teamX2+30 
     If pHide(count)=0
      If matchtype=0
       DrawImage gLegs,listX,listY+47,charLegs2(pChar(count))-1
       DrawImage gBodies,listX+1,listY-10,charBody2(pChar(count))-1
       DrawImage gHeads,listX-1,listY-15,charHead2(pChar(count))-1
      Else
       DrawImage gLegs,listX,listY+47,charLegs1(pChar(count))-1
       DrawImage gBodies,listX+1,listY-10,charBody1(pChar(count))-1
       DrawImage gHeads,listX-1,listY-15,charHead1(pChar(count))-1
      EndIf
     Else
      DrawImage gMystery,listX,listY+30
     EndIf
    EndIf
    If count=cyc And pHide(count)=0
     SetFont font1 : Color 100,100,100
     Text listX,listY+95,charName$(pChar(count)),1,1 
    EndIf
   Next
  EndIf
  ;vs
  If matchtype>0 Then DrawImage gVs,400,400 Else DrawImage gPPVid(12),400,400
  ;brawl
  If teams=0 And no_wrestlers>2
   listX=420-(no_wrestlers*20) : listY=400
   For count=1 To no_wrestlers
    If pJob(count)=0
     If pHide(count)=0
      If matchtype=0
       DrawImage gLegs,listX,listY+47,charLegs2(pChar(count))-1
       DrawImage gBodies,listX+1,listY-10,charBody2(pChar(count))-1
       DrawImage gHeads,listX-1,listY-15,charHead2(pChar(count))-1
      Else
       DrawImage gLegs,listX,listY+47,charLegs1(pChar(count))-1
       DrawImage gBodies,listX+1,listY-10,charBody1(pChar(count))-1
       DrawImage gHeads,listX-1,listY-15,charHead1(pChar(count))-1
      EndIf
     Else
      DrawImage gMystery,listX,listY+30
     EndIf
    EndIf
    If count=cyc And pHide(count)=0
     SetFont font1 : Color 100,100,100
     Text listX,listY+95,charName$(pChar(count)),1,1 
    EndIf
    listX=listX+40
   Next
  EndIf
  ;TEXT
  SetFont font2
  Color 255,Rnd(130,230),0
  Text 400,520,"Loading...",1,1
  If KeyDown(59) Then ShowRules()
End Function