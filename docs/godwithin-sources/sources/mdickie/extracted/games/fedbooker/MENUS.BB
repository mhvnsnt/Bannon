;///////////// FEDERATION BOOKER: SETUP SCREENS /////////////////////////
;////////// 1. TITLES ///////////////////////////////////////////////////
Function Titles()
 ;apply arcade option
 keyEscape=1 : keyProceed=28
 ;If optArcade=0 Then keyEscape=1 : keyProceed=28
 ;If optArcade=1 Then keyEscape=3 : keyProceed=2
 ;restore arena
 optBG=tempBG
 optGround=tempGround
 optRing=tempRing
 optApron=tempApron
 optRailings=tempRailings
 optSigns=tempSigns
 optVideo=tempVideo
 GetCrowd(entAttendance)
 If week=4 Then ppv=month
 LoadOptions()
 ;;;
 ClsColor 0,0,0
 ChannelPitch chSong,32000
 timer=CreateTimer(frate)
 logoX=400 : logoY=177 : fed=1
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
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) Then go=1
	 If KeyDown(18) And keytim=0 Then PlaySound sCrowd(6) : go=2 : keytim=10
	EndIf
	 
	If keytim=0 And gotim>10
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	EndIf
	If foc<1 Then foc=9
	If foc>9 Then foc=1
	
	If MouseDown(1)
	 shaker=shaker+1
	 If shaker>2 Then shaker=0
	 If shaker=2 Then logoX=Rnd(390,410) : logoY=Rnd(167,187)
	Else
	 logoX=400 : logoY=177
	EndIf
	
	If MouseDown(2) Then ClsColor Rnd(0,255),Rnd(0,255),Rnd(0,255) Else ClsColor 0,0,0
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  If KeyDown(35) Then PreviewArena()
  DrawImage gFedLogo1,logoX,logoY
  DrawImage gMDSmall,100,560
  DrawImage gMDSmall,695,563
  SetFont font1
  Outline("Version 1.3",400,255,0,0,150,200,200,210)
  ;BOXES
  y=300 : x=400
  For box=1 To 9
   If box=2 Then y=330
   If box=6 Then y=435
   If box=8 Then y=490
   If optMouse=1 And MouseX()=>310 And MouseX()<490 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If foc=box Then Color 155,0,0 Else Color 100,0,0
   Rect x-90,y-8,190,17,1
   If foc=box Then Color 255,0,0 Else Color 150,0,0
   Rect x-90,y-8,190,17,0
   y=y+25
  Next
  ;TEXT
  SetFont font1
  If foc=1 Then Color 255,150,0 Else Color 150,150,150
  Text 400,300,"BOOK MATCH",1,1
  If foc=2 Then Color 255,150,0 Else Color 150,150,150
  Text 400,330,"ROSTER",1,1
  If foc=3 Then Color 255,150,0 Else Color 150,150,150
  Text 400,355,"TRAINING",1,1
  If foc=4 Then Color 255,150,0 Else Color 150,150,150
  Text 400,380,"PRODUCTION",1,1
  If foc=5 Then Color 255,150,0 Else Color 150,150,150
  Text 400,405,"BUSINESS",1,1
  If foc=6 Then Color 255,150,0 Else Color 150,150,150
  Text 400,435,"OPTIONS",1,1
  If foc=7 Then Color 255,150,0 Else Color 150,150,150
  Text 400,460,"CREDITS",1,1
  If foc=8 Then Color 255,150,0 Else Color 150,150,150
  Text 400,490,"END NIGHT",1,1
  If foc=9 Then Color 255,150,0 Else Color 150,150,150
  Text 400,515,"LEAVE GAME",1,1
  ;night summary
  SetFont font1
  Color 220,220,220
  Text 120,75,textWeek$(week)+" Week of "+textMonth$(month)+" "+year,1,1
  ;Color 255,200,0 : Text 100,160,"Night Total: "+entTotal,1,1
  If segment>entNightExpect Then entNightScore=entTotal/segment Else entNightScore=entTotal/entNightExpect
  ;Color 255,120,0 : Text 100,175,"Night Score: "+entNightScore,1,1
  entNightRating=1
  If entNightScore=>160 And entNightScore<310 Then entNightRating=2
  If entNightScore=>310 And entNightScore<430 Then entNightRating=3
  If entNightScore=>430 And entNightScore<540 Then entNightRating=4
  If entNightScore=>540 Then entNightRating=5
  ;Color 255,120,0 : Text 100,190,"Night Rating: "+entNightRating,1,1
  DrawImage gStar(entNightRating),120,100
  Color 100,100,110
  Text 120,120,"("+segment+" segments)",1,1
  If segment>0 Then entHardAv=entHardTotal/segment Else entHardAv=0
  Color 150,0,0
  Text 120,135,"Hardcore: "+entHardAv+"%",1,1
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select option, ENTER=Proceed, ESC=Quit",1,1
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 If foc=9 Then go=-1
 If go=-1
  SaveFeds()
  screen=0
 EndIf
 If go=1
  PlaySound sMenuGo
  If foc=1 Then screen=6 ;play
  If foc=2 Then fed=1 : editing=0 : screen=18 ;roster
  If foc=3 Then screen=20 ;traing
  If foc=4 Then screen=43 ;production
  If foc=5 Then screen=38 ;stats
  If foc=6 Then screen=8 ;options
  If foc=7 Then screen=17 ;credits
  If foc=8 Then screen=29 ;END
 EndIf
 If go=2 Then screen=27
End Function

;////////// 38. WORLD MENU ///////////////////////////////////////////////////
Function WorldMenu()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1 : fed=1
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) Then go=1
	EndIf
	 
	If keytim=0 And gotim>10
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	EndIf
	If foc<1 Then foc=12
	If foc>12 Then foc=1
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  DrawFedStats(1)
  ;BOXES
  y=200 : x=400
  For box=1 To 12
   If box=8 Then y=380
   If box=12 Then y=485
   If optMouse=1 And MouseX()=>310 And MouseX()<490 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If foc=box Then Color 155,0,0 Else Color 100,0,0
   Rect x-90,y-8,190,17,1
   If foc=box Then Color 255,0,0 Else Color 150,0,0
   Rect x-90,y-8,190,17,0
   y=y+25
  Next
  ;TEXT
  SetFont font1
  If foc=1 Then Color 255,150,0 Else Color 150,150,150
  Text 400,200,"STUDY FEDERATIONS",1,1
  If foc=2 Then Color 255,150,0 Else Color 150,150,150
  Text 400,225,"WORLD LEADERS",1,1
  If foc=3 Then Color 255,150,0 Else Color 150,150,150
  Text 400,250,"HOME LEADERS",1,1
  If foc=4 Then Color 255,150,0 Else Color 150,150,150
  Text 400,275,"TITLE HISTORIES",1,1
  If foc=5 Then Color 255,150,0 Else Color 150,150,150
  Text 400,300,"BUSINESS CHARTS",1,1
  If foc=6 Then Color 255,150,0 Else Color 150,150,150
  Text 400,325,"TV RATINGS",1,1
  If foc=7 Then Color 255,150,0 Else Color 150,150,150
  Text 400,350,year+" CALENDAR",1,1
  If foc=8 Then Color 255,150,0 Else Color 150,150,150
  Text 400,380,"BUY WRESTLER",1,1
  If foc=9 Then Color 255,150,0 Else Color 150,150,150
  Text 400,405,"RENEW WRESTLER",1,1
  If foc=10 Then Color 255,150,0 Else Color 150,150,150
  Text 400,430,"RELEASE WRESTLER",1,1
  If foc=11 Then Color 255,150,0 Else Color 150,150,150
  Text 400,455,"SELL WRESTLER",1,1
  If foc=12 Then Color 255,150,0 Else Color 150,150,150
  Text 400,485,"EXIT",1,1
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select option, ENTER=Proceed, ESC=Quit",1,1
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 If go=-1
  PlaySound sMenuBack
  screen=1
 EndIf
 If go=1
  PlaySound sMenuGo
  If foc=1 Then screen=2 ;study
  If foc=2 Then screen=42 ;stats
  If foc=3 Then screen=47 ;local stats
  If foc=4 Then screen=48 ;titles
  If foc=5 Then screen=50 ;graph
  If foc=6 Then screen=41 ;ratings
  If foc=7 Then screen=40 ;calendar
  If foc=8 Then screen=28 ;buy
  If foc=9 Then fed=1 : screen=30 ;renew
  If foc=10 Then fed=1 : screen=32 ;release
  If foc=11 Then fed=1 : screen=36 ;sell
  If foc=12 Then screen=1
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
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) Then go=1
	EndIf
	 
	If keytim=0 And gotim>10
	 If KeyDown(50) And KeyDown(32)
	  keytim=20 : PlaySound sCrowd(2)
	  completed=1 : SaveFeds()
	 EndIf
	EndIf
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  If KeyDown(46)=0 Then TileImage gFedTile
  DrawImage gFedLogo1,400,177
  If KeyDown(46)=0 Then DrawImage gMDSmall,100,560
  If KeyDown(46)=0 Then DrawImage gMDSmall,695,563
  ;TEXT
  SetFont font1
  Color 255,230,  0 : Text 400,280,"BROUGHT TO YOU BY",1,1
  Color 255,255,255 : Text 400,295,"CafePress.com & MDickie.com",1,1
  Color 255,200,  0 : Text 400,325,"CONCEPT",1,1
  Color 255,255,255 : Text 400,340,"Mat Dickie",1,1
  Color 255,170,  0 : Text 400,360,"GAME DESIGN",1,1
  Color 255,255,255 : Text 400,375,"Mat Dickie",1,1
  Color 255,140,  0 : Text 400,395,"PROGRAMMING",1,1
  Color 255,255,255 : Text 400,410,"Mat Dickie",1,1
  Color 255,110,  0 : Text 400,430,"GRAPHICS",1,1
  Color 255,255,255 : Text 400,445,"Mat Dickie",1,1
  Color 255,80,   0 : Text 400,465,"MUSIC",1,1
  Color 255,255,255 : Text 400,480,"Mat Dickie & Andrew Wilson",1,1
  Color 255,50,   0 : Text 400,500,"NARRATIVE",1,1
  Color 255,255,255 : Text 400,515,"Mat Dickie",1,1
  Color 255,20,   0 : Text 400,540,"THANKS",1,1
  Color 255,255,255 : Text 400,555,"To everybody out there that had faith in this concept",1,1
  Color 255,255,255 : Text 400,570,"and appreciates what wrestling is really about!",1,1
  ;mouse cursor
  If optMouse=1 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip
  Screenshot()	

 Wend
 FreeTimer(timer)
 PlaySound sMenuBack
 screen=1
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
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) 
	  If foc=12 Or foc=13 Or foc=14 Then go=1
	  If foc=15 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	If keytim=0 And gotim>10 
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If foc<1 Then foc=15
	 If foc>15 Then foc=1
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(2)
	  keytim=10 : PlaySound sMenuSelect
	  If foc=1 Then optDifficulty=optDifficulty-1
	  If foc=2 Then optLength=optLength-1
	  If foc=3 Then optSpeed=optSpeed-1
	  If foc=4 Then optMeters=optMeters-1
	  If foc=5 Then optBlood=optBlood-1
	  If foc=6 Then optManagers=optManagers-1
	  If foc=7 Then optInters=optInters-1
	  If foc=8 Then optTagControl=optTagControl-1
	  If foc=9 Then optEntrances=optEntrances-1
	  If foc=10 Then optLight=optLight-1
	  If foc=11 Then optArcade=optArcade-1
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 Or MouseClick(1)
	  keytim=10 : PlaySound sMenuSelect
	  If foc=1 Then optDifficulty=optDifficulty+1
	  If foc=2 Then optLength=optLength+1
	  If foc=3 Then optSpeed=optSpeed+1
	  If foc=4 Then optMeters=optMeters+1
	  If foc=5 Then optBlood=optBlood+1
	  If foc=6 Then optManagers=optManagers+1
	  If foc=7 Then optInters=optInters+1
	  If foc=8 Then optTagControl=optTagControl+1
	  If foc=9 Then optEntrances=optEntrances+1
	  If foc=10 Then optLight=optLight+1
	  If foc=11 Then optArcade=optArcade+1
	 EndIf
	 If KeyDown(keyProceed) Or JoyDown(1) 
	  If foc=<11 Then foc=15 : keytim=10 : PlaySound sMenuBrowse
	 EndIf
	EndIf
	;checks
	If optDifficulty<0 Then optDifficulty=0
	If optDifficulty>5 Then optDifficulty=5
	If optLength<0 Then optLength=1
	If optLength>1 Then optLength=0
	If optSpeed<0 Then optSpeed=0
	If optSpeed>4 Then optSpeed=4
	If optBlood<0 Then optBlood=2
	If optBlood>2 Then optBlood=0
	If optMeters<0 Then optMeters=0
	If optMeters>2 Then optMeters=2	
	If optManagers<0 Then optManagers=1
	If optManagers>1 Then optManagers=0
	If optInters<0 Then optInters=0
	If optInters>5 Then optInters=5 
	If optTagControl<0 Then optTagControl=1
	If optTagControl>1 Then optTagControl=0
	If optEntrances<0 Then optEntrances=1 
	If optEntrances>1 Then optEntrances=0
    If optLight<0 Then optLight=0
	If optLight>2 Then optLight=2	
	;If optArcade<0 Then optArcade=1 
	;If optArcade>1 Then optArcade=0
	optArcade=0 
		
  Next
  ;fffff END OF FRAME RATING ffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,90
  ;BOXES
  y=160
  For box=1 To 15
   If box=12 Then y=440
   If box=14 Then y=495
   If box=15 Then y=525
   ;left boxes
   If box=<11 Then x=300 Else x=400
   If x=300 And optMouse=1 And MouseX()=>210 And MouseX()<590 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If x=400 And optMouse=1 And MouseX()=>310 And MouseX()<490 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If foc=box Then Color 155,0,0 Else Color 100,0,0
   Rect x-90,y-8,190,17,1
   If foc=box Then Color 255,0,0 Else Color 150,0,0
   Rect x-90,y-8,190,17,0
   ;right boxes
   If box=<11
    x=x+200
    If foc=box Then Color 60,60,60 Else Color 20,20,20
    Rect x-90,y-8,190,17,1
    If foc=box Then Color 150,150,150 Else Color 100,100,100
    Rect x-90,y-8,190,17,0
   EndIf
   y=y+25
  Next
  ;TEXT
  SetFont font1
  If foc=1 Then Color 255,150,0 Else Color 155,155,155
  Text 300,160,"CPU Level",1,1
  If foc=1 Then Color 255,255,255 Else Color 155,155,155
  Text 500,160,textDifficulty$(optDifficulty),1,1
  If foc=2 Then Color 255,150,0 Else Color 155,155,155
  Text 300,185,"Match Length",1,1
  If foc=2 Then Color 255,255,255 Else Color 155,155,155
  If optLength=0 Then Text 500,185,"Normal",1,1
  If optLength=1 Then Text 500,185,"Short",1,1
  If foc=3 Then Color 255,150,0 Else Color 155,155,155
  Text 300,210,"Match Speed",1,1
  If foc=3 Then Color 255,255,255 Else Color 155,155,155
  If optSpeed=0 Then Text 500,210,"Normal",1,1
  If optSpeed=1 Then Text 500,210,"Fast",1,1
  If optSpeed=2 Then Text 500,210,"Very Fast",1,1
  If optSpeed=3 Then Text 500,210,"Super Fast!",1,1
  If optSpeed=4 Then Text 500,210,"Blink And You'll Miss It!",1,1
  If foc=4 Then Color 255,150,0 Else Color 155,155,155
  Text 300,235,"In-Game Meters",1,1
  If foc=4 Then Color 255,255,255 Else Color 155,155,155
  If optMeters=0 Then Text 500,235,"None",1,1
  If optMeters=1 Then Text 500,235,"Wrestlers only",1,1
  If optMeters=2 Then Text 500,235,"All characters",1,1
  If foc=5 Then Color 255,150,0 Else Color 155,155,155
  Text 300,260,"Gore",1,1
  If foc=5 Then Color 255,255,255 Else Color 155,155,155
  If optBlood=0 Then Text 500,260,"None",1,1
  If optBlood=1 Then Text 500,260,"Temporary",1,1
  If optBlood=2 Then Text 500,260,"Permanent",1,1
  If foc=6 Then Color 255,150,0 Else Color 155,155,155
  Text 300,285,"Managers",1,1
  If foc=6 Then Color 255,255,255 Else Color 155,155,155
  Text 500,285,textOnOff$(optManagers),1,1
  If foc=7 Then Color 255,150,0 Else Color 155,155,155
  Text 300,310,"Interferences",1,1
  If foc=7 Then Color 255,255,255 Else Color 155,155,155
  Text 500,310,optInters,1,1
  If foc=8 Then Color 255,150,0 Else Color 155,155,155
  Text 300,335,"Team Control",1,1
  If foc=8 Then Color 255,255,255 Else Color 155,155,155
  If optTagControl=0 Then Text 500,335,"Control the whole team",1,1
  If optTagControl=1 Then Text 500,335,"Control one wrestler",1,1
  If foc=9 Then Color 255,150,0 Else Color 155,155,155
  Text 300,360,"Entrances",1,1
  If foc=9 Then Color 255,255,255 Else Color 155,155,155
  If optEntrances=0 Then Text 500,360,"Skip",1,1
  If optEntrances=1 Then Text 500,360,"View",1,1
  If foc=10 Then Color 255,150,0 Else Color 155,155,155
  Text 300,385,"Lighting",1,1
  If foc=10 Then Color 255,255,255 Else Color 155,155,155
  If optLight=0 Then Text 500,385,"Off",1,1
  If optLight=1 Then Text 500,385,"Entrances only",1,1
  If optLight=2 Then Text 500,385,"Before and after matches",1,1
  If foc=11 Then Color 255,150,0 Else Color 155,155,155
  Text 300,410,"Control Board",1,1
  If foc=11 Then Color 255,255,255 Else Color 155,155,155
  If optArcade=0 Then Text 500,410,"Standard",1,1
  If optArcade=1 Then Text 500,410,"Arcade Machine",1,1
  ;others
  If foc=12 Then Color 255,150,0 Else Color 155,155,155
  Text 400,440,"REDEFINE KEYBOARD",1,1
  If foc=13 Then Color 255,150,0 Else Color 155,155,155
  Text 400,465,"REDEFINE GAMEPAD",1,1
  If foc=14 Then Color 255,150,0 Else Color 155,155,155
  Text 400,495,"RESETTING OPTIONS",1,1
  If foc=15 Then Color 255,150,0 Else Color 155,155,155
  Text 400,525,"SAVE & EXIT",1,1
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select option, LEFT/RIGHT=Adjust value, ENTER=Proceed, ESC=Exit",1,1
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip
  Screenshot()	

 Wend
 If go=-1 Then screen=1 : PlaySound sMenuBack Else PlaySound sMenuGo
 FreeTimer(timer)
 If go=1 And foc=15 Then screen=1
 If go=1 And foc=12 Then screen=10
 If go=1 And foc=13 Then screen=11
 If go=1 And foc=14 Then screen=44
 If screen=1
  SaveOptions()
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
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) 
	   If foc=8 Then go=1
	 EndIf
	EndIf
	
	If keytim=0 And gotim>10 
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If foc<1 Then foc=8
	 If foc>8 Then foc=1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If gotim>20 And foc=<6 And keytim=0
	   keytim=10
	   TileImage gFedTile
	   DrawImage gFedLogo2,400,120
	   SetFont font3
       Outline("Press new key...",400,250,150,0,0,200,200,200)
       Flip
	   If foc=1 ;punch key
	    keyPunch=0
	    While keyPunch=0 Or keyPunch=28
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyPunch=a : PlaySound sMenuSelect
 	     Next
        Wend
	   EndIf
	   If foc=2 ;kick key
	    keyKick=0
	    While keyKick=0 Or keyKick=28
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyKick=a : PlaySound sMenuSelect
 	     Next
        Wend
	   EndIf
	   If foc=3 ;grab key
	    keyGrab=0
	    While keyGrab=0 Or keyGrab=28
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyGrab=a : PlaySound sMenuSelect
 	     Next
        Wend
	   EndIf
	   If foc=4 ;pin key
	    keyPin=0
	    While keyPin=0 Or keyPin=28
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyPin=a : PlaySound sMenuSelect
 	     Next
        Wend
	   EndIf
	   If foc=5 ;taunt key
	    keyTaunt=0
	    While keyTaunt=0 Or keyTaunt=28
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyTaunt=a : PlaySound sMenuSelect
 	     Next
        Wend
	   EndIf
	   If foc=6 ;pick key
	    keyPick=0
	    While keyPick=0 Or keyPick=28
	     For a=0 To 255
	      If KeyDown(a)=1 And a<>0 And a<>28 And a<>1 Then keyPick=a : PlaySound sMenuSelect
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
  ;BOXES
  y=200
  For box=1 To 8
   If box=7 Then y=355
   If box=8 Then y=385
   ;left boxes
   If box=<6 Then x=300 Else x=400
   If x=300 And optMouse=1 And MouseX()=>210 And MouseX()<590 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If x=400 And optMouse=1 And MouseX()=>310 And MouseX()<490 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If foc=box Then Color 155,0,0 Else Color 100,0,0
   Rect x-90,y-8,190,17,1
   If foc=box Then Color 255,0,0 Else Color 150,0,0
   Rect x-90,y-8,190,17,0
   ;right boxes
   If box=<6
    x=x+200
    If foc=box Then Color 60,60,60 Else Color 20,20,20
    Rect x-90,y-8,190,17,1
    If foc=box Then Color 150,150,150 Else Color 100,100,100
    Rect x-90,y-8,190,17,0
   EndIf
   y=y+25
  Next
  ;TEXT
  SetFont font1
  If foc=1 Then Color 255,150,0 Else Color 155,155,155
  Text 300,200,"Punch",1,1
  If foc=1 Then Color 255,255,255 Else Color 155,155,155
  Text 500,200,Key$(keyPunch),1,1
  If foc=2 Then Color 255,150,0 Else Color 155,155,155
  Text 300,225,"Kick",1,1
  If foc=2 Then Color 255,255,255 Else Color 155,155,155
  Text 500,225,Key$(keyKick),1,1
  If foc=3 Then Color 255,150,0 Else Color 155,155,155
  Text 300,250,"Grapple",1,1
  If foc=3 Then Color 255,255,255 Else Color 155,155,155
  Text 500,250,Key$(keyGrab),1,1
  If foc=4 Then Color 255,150,0 Else Color 155,155,155
  Text 300,275,"Pin",1,1
  If foc=4 Then Color 255,255,255 Else Color 155,155,155
  Text 500,275,Key$(keyPin),1,1
  If foc=5 Then Color 255,150,0 Else Color 155,155,155
  Text 300,300,"Taunt",1,1
  If foc=5 Then Color 255,255,255 Else Color 155,155,155
  Text 500,300,Key$(keyTaunt),1,1
  If foc=6 Then Color 255,150,0 Else Color 155,155,155
  Text 300,325,"Pick Up",1,1
  If foc=6 Then Color 255,255,255 Else Color 155,155,155
  Text 500,325,Key$(keyPick),1,1
  If foc=7 Then Color 255,150,0 Else Color 155,155,155
  Text 400,355,"DEFAULT KEYS",1,1
  If foc=8 Then Color 255,150,0 Else Color 155,155,155
  Text 400,385,"SAVE & EXIT",1,1
  ;assistant
  Color 255,255,0
  If foc=1 Or foc=2 Then Text 400,425,"Big Attacks are performed by pressing Punch and Kick together",1,1
  If foc=6 Then Text 400,425,"Pick Up can also be performed by pressing Kick and Pin together",1,1
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select action, ENTER=Change command, ESC=Exit",1,1
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip
  Screenshot()	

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
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) 
	   If foc=8 Then go=1
	 EndIf
	EndIf
	
	If keytim=0 And gotim>10 
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If foc<1 Then foc=8
	 If foc>8 Then foc=1
	 If KeyDown(keyProceed) Or MouseClick(1); Or JoyDown(1)
	  If gotim>20 And foc=<6 And keytim=0
	   keytim=10
	   TileImage gFedTile
	   DrawImage gFedLogo2,400,120
	   SetFont font3
       Outline("Press new button...",400,250,150,0,0,200,200,200)
       SetFont font1
       Color 255,0,0
       Text 400,350,"If your gamepad has run out of buttons you can",1,1
       Text 400,365,"forfeit this command by pressing BACKSPACE...",1,1
       Flip
	   If foc=1 ;punch button
	    buttonPunch=28
	    While buttonPunch=28
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttonPunch=a : PlaySound sMenuSelect
	      If KeyDown(14) Then buttonPunch=0 : PlaySound sMenuBack
 	     Next
        Wend
	   EndIf
	   If foc=2 ;kick button
	    buttonKick=28
	    While buttonKick=28
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttonKick=a : PlaySound sMenuSelect
	      If KeyDown(14) Then buttonKick=0 : PlaySound sMenuBack
 	     Next
        Wend
	   EndIf
	   If foc=3 ;grab button
	    buttonGrab=28
	    While buttonGrab=28
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttonGrab=a : PlaySound sMenuSelect
	      If KeyDown(14) Then buttonGrab=0 : PlaySound sMenuBack
 	     Next
        Wend
	   EndIf
	   If foc=4 ;pin button
	    buttonPin=28
	    While buttonPin=28
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttonPin=a : PlaySound sMenuSelect
	      If KeyDown(14) Then buttonPin=0 : PlaySound sMenuBack
 	     Next
        Wend
	   EndIf
	   If foc=5 ;taunt button
	    buttonTaunt=28
	    While buttonTaunt=28
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttonTaunt=a : PlaySound sMenuSelect
	      If KeyDown(14) Then buttonTaunt=0 : PlaySound sMenuBack      
 	     Next
        Wend
	   EndIf
	   If foc=6 ;pick button
	    buttonPick=28
	    While buttonPick=28
	     For a=1 To 8
	      If JoyDown(a)=1 Then buttonPick=a : PlaySound sMenuSelect
	      If KeyDown(14) Then buttonPick=0 : PlaySound sMenuBack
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
  ;BOXES
  y=200
  For box=1 To 8
   If box=7 Then y=355
   If box=8 Then y=385
   ;left boxes
   If box=<6 Then x=300 Else x=400
   If x=300 And optMouse=1 And MouseX()=>210 And MouseX()<590 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If x=400 And optMouse=1 And MouseX()=>310 And MouseX()<490 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If foc=box Then Color 155,0,0 Else Color 100,0,0
   Rect x-90,y-8,190,17,1
   If foc=box Then Color 255,0,0 Else Color 150,0,0
   Rect x-90,y-8,190,17,0
   ;right boxes
   If box=<6
    x=x+200
    If foc=box Then Color 60,60,60 Else Color 20,20,20
    Rect x-90,y-8,190,17,1
    If foc=box Then Color 150,150,150 Else Color 100,100,100
    Rect x-90,y-8,190,17,0
   EndIf
   y=y+25
  Next
  ;TEXT
  SetFont font1
  If foc=1 Then Color 255,150,0 Else Color 155,155,155
  Text 300,200,"Punch",1,1
  If foc=1 Then Color 255,255,255 Else Color 155,155,155
  Text 500,200,buttonPunch,1,1
  If foc=2 Then Color 255,150,0 Else Color 155,155,155
  Text 300,225,"Kick",1,1
  If foc=2 Then Color 255,255,255 Else Color 155,155,155
  Text 500,225,buttonKick,1,1
  If foc=3 Then Color 255,150,0 Else Color 155,155,155
  Text 300,250,"Grapple",1,1
  If foc=3 Then Color 255,255,255 Else Color 155,155,155
  Text 500,250,buttonGrab,1,1
  If foc=4 Then Color 255,150,0 Else Color 155,155,155
  Text 300,275,"Pin",1,1
  If foc=4 Then Color 255,255,255 Else Color 155,155,155
  Text 500,275,buttonPin,1,1
  If foc=5 Then Color 255,150,0 Else Color 155,155,155
  Text 300,300,"Taunt",1,1
  If foc=5 Then Color 255,255,255 Else Color 155,155,155
  Text 500,300,buttonTaunt,1,1
  If foc=6 Then Color 255,150,0 Else Color 155,155,155
  Text 300,325,"Pick Up",1,1
  If foc=6 Then Color 255,255,255 Else Color 155,155,155
  Text 500,325,buttonPick,1,1
  If foc=7 Then Color 255,150,0 Else Color 155,155,155
  Text 400,355,"DEFAULT BUTTONS",1,1
  If foc=8 Then Color 255,150,0 Else Color 155,155,155
  Text 400,385,"SAVE & EXIT",1,1
  ;assistant
  Color 255,255,0
  If foc=1 Or foc=2 Then Text 400,425,"Big Attacks are performed by pressing Punch and Kick together",1,1
  If foc=5 Then Text 400,425,"Taunting can also be performed by pressing Punch and Grab together",1,1
  If foc=6 Then Text 400,425,"Pick Up can also be performed by pressing Kick and Pin together",1,1
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select action, ENTER=Change command, ESC=Exit",1,1
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip
  Screenshot()	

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
 CountAvailable()
 ;----
 timer=CreateTimer(frate)
 optChamps=1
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
	 If KeyDown(keyEscape) Then go=-1
	 If MouseClick(1) And foc=13 Then go=1
	 If KeyDown(keyProceed) Or JoyDown(1)
	  If foc=13 And keytim=0 Then go=1 Else foc=13 : keytim=10
	 EndIf
	EndIf
	
	If keytim=0 And gotim>10 
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If foc<0 Then foc=13
	 If foc>13 Then foc=0
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(2)
	  keytim=10 : PlaySound sMenuSelect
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
	  If foc=11 
	   iterations=0
	   Repeat
	    satty=1 : optChamps=optChamps-1
	    If optChamps<0 Then optChamps=8
	    If teams=0 And optChamps=4 Then satty=0
	    If teams>0 And no_wrestlers<>4 And optChamps>0 Then satty=0
	    If teams>0 And optChamps=>2 And optChamps=<3 Then satty=0
	    If no_wrestlers>2 And optChamps=6 Then satty=0 
	    If teams>0 And optChamps=5 Then satty=0
	    ;If optChamps=5 Then satty=0 ;block new booker! 
	   Until satty=1
	  EndIf
	  If foc=12 Then timelim=timelim-1 : keytim=6
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 Or MouseClick(1)
	  keytim=10 : PlaySound sMenuSelect
	  If foc=0 Then match=match+1 : GetMatch()
	  If foc=1 And (no_refs+no_wrestlers)<fedAvailable(fed) Then no_wrestlers=no_wrestlers+1
	  If foc=2 And (no_refs+no_wrestlers)<fedAvailable(fed) Then no_refs=no_refs+1
	  If foc=3 Then matchtype=matchtype+1
	  If foc=4 Then rules=rules+1
	  If foc=5 Then teams=teams+1
	  If foc=6 Then pins=pins+1
	  If foc=7 Then subs=subs+1
	  If foc=8 Then kos=kos+1
	  If foc=9 Then injs=injs+1
	  If foc=10 Then bleeds=bleeds+1
	  If foc=11 
	   Repeat
	    satty=1 : optChamps=optChamps+1
	    If optChamps>8 Then optChamps=0
	    If teams=0 And optChamps=4 Then satty=0
	    If teams>0 And no_wrestlers<>4 And optChamps>0 Then satty=0
	    If teams>0 And optChamps=>2 And optChamps=<3 Then satty=0
	    If no_wrestlers>2 And optChamps=6 Then satty=0  
	    If teams>0 And optChamps=5 Then satty=0
	    ;If optChamps=5 Then satty=0 ;block new booker!
	   Until satty=1
	  EndIf
	  If foc=12 Then timelim=timelim+1 : keytim=6
	 EndIf	
	 ;federation control cheats!
	 If KeyDown(29) And KeyDown(2) Then fed=1 : CountAvailable() : PlaySound sCrowd(5) : keytim=10
	 If KeyDown(29) And KeyDown(3) Then fed=2 : CountAvailable() : PlaySound sCrowd(5) : keytim=10
	 If KeyDown(29) And KeyDown(4) Then fed=3 : CountAvailable() : PlaySound sCrowd(5) : keytim=10
	 If KeyDown(29) And KeyDown(5) Then fed=4 : CountAvailable() : PlaySound sCrowd(5) : keytim=10
	 If KeyDown(29) And KeyDown(6) Then fed=5 : CountAvailable() : PlaySound sCrowd(5) : keytim=10
	 If KeyDown(29) And KeyDown(7) Then fed=6 : CountAvailable() : PlaySound sCrowd(5) : keytim=10 
	 If KeyDown(29) And KeyDown(11) Then fed=0 : CountAvailable() : PlaySound sCrowd(5) : keytim=10
	EndIf
	;checks
	If match>no_matches Then match=-1
    If match<-1 Then match=no_matches
	If no_wrestlers<2 Then no_wrestlers=2
	If no_wrestlers>fedAvailable(fed) Then no_wrestlers=fedAvailable(fed)
	If no_wrestlers>20 Then no_wrestlers=20
	If no_refs<1 Then no_refs=1
	If no_refs>5 Then no_refs=5
	If no_refs>fedAvailable(fed) Then no_refs=fedAvailable(fed)
	If matchtype<0 Then matchtype=5
	If matchtype>5 Then matchtype=0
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
	If fedProd(fed,5)<prodTime(5) Then bleeds=0
	If optChamps<0 Then optChamps=8
	If optChamps>8 Then optChamps=0
	If timelim<0 Then timelim=0
	If timelim>60 Then timelim=60
	;logic checks
	If matchtype<>4 Then kos=0 : injs=0 : bleeds=0
	If matchtype=3 And timelim<5 Then timelim=5
	If matchtype=5 And timelim<5 Then timelim=5
	If teams>0 And no_wrestlers<3 Then no_wrestlers=3
	If teams=2 And no_wrestlers>10 Then no_wrestlers=10
		
  Next
  ;fffff END OF FRAME RATING fffffffffff 

  ;DISPLAY
  TileImage gFedTile
  If fed=1 Then DrawImage gFedLogo2,400,90 Else DrawImage fedLogo(fed),400,90
  ;BOXES
  y=160
  For box=0 To 13
   If box=1 Then y=190
   If box=6 Then y=320
   If box=11 Then y=450
   If box=13 Then y=505
   ;left boxes
   If box=<12 Then x=300 Else x=400
   If x=300 And optMouse=1 And MouseX()=>210 And MouseX()<590 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If x=400 And optMouse=1 And MouseX()=>310 And MouseX()<490 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If foc=box Then Color 155,0,0 Else Color 100,0,0
   Rect x-90,y-8,190,17,1
   If foc=box Then Color 255,0,0 Else Color 150,0,0
   Rect x-90,y-8,190,17,0
   ;right boxes
   If box=<12
    x=x+200
    If foc=box Then Color 60,60,60 Else Color 20,20,20
    Rect x-90,y-8,190,17,1
    If foc=box Then Color 150,150,150 Else Color 100,100,100
    Rect x-90,y-8,190,17,0
   EndIf
   y=y+25
  Next
  ;TEXT
  SetFont font1
  If foc=0 Then Color 255,150,0 Else Color 155,155,155
  Text 300,160,"Preset",1,1
  If foc=0 Then Color 255,255,255 Else Color 155,155,155
  Text 500,160,matchName$,1,1
  ;column 1
  If foc=1 Then Color 255,150,0 Else Color 155,155,155
  Text 300,190,"No. Wrestlers",1,1
  If foc=1 Then Color 255,255,255 Else Color 155,155,155
  Text 500,190,no_wrestlers,1,1
  If foc=2 Then Color 255,150,0 Else Color 155,155,155
  Text 300,215,"No. Referees",1,1
  If foc=2 Then Color 255,255,255 Else Color 155,155,155
  Text 500,215,no_refs,1,1
  If foc=3 Then Color 255,150,0 Else Color 155,155,155
  Text 300,240,"Aim",1,1
  If foc=3 Then Color 255,255,255 Else Color 155,155,155
  Text 500,240,textMatchType$(matchtype),1,1
  If foc=4 Then Color 255,150,0 Else Color 155,155,155
  Text 300,265,"Rules",1,1
  If foc=4 Then Color 255,255,255 Else Color 155,155,155
  Text 500,265,textMatchRules$(rules),1,1
  If foc=5 Then Color 255,150,0 Else Color 155,155,155
  Text 300,290,"Format",1,1
  If foc=5 Then Color 255,255,255 Else Color 155,155,155
  Text 500,290,textTeams$(teams),1,1
  ;column 2
  If foc=6 Then Color 255,150,0 Else Color 155,155,155
  Text 300,320,"Pins",1,1
  If foc=6 Then Color 255,255,255 Else Color 155,155,155
  Text 500,320,textMatchChecks$(pins),1,1
  If foc=7 Then Color 255,150,0 Else Color 155,155,155
  Text 300,345,"Submissions",1,1
  If foc=7 Then Color 255,255,255 Else Color 155,155,155
  Text 500,345,textMatchChecks$(subs),1,1
  If foc=8 Then Color 255,150,0 Else Color 155,155,155
  Text 300,370,"Knockouts",1,1
  If foc=8 Then Color 255,255,255 Else Color 155,155,155
  Text 500,370,textMatchChecks$(kos),1,1
  If foc=9 Then Color 255,150,0 Else Color 155,155,155
  Text 300,395,"Injuries",1,1
  If foc=9 Then Color 255,255,255 Else Color 155,155,155
  Text 500,395,textMatchChecks$(injs),1,1
  If foc=10 Then Color 255,150,0 Else Color 155,155,155
  Text 300,420,"Bleeding",1,1
  If foc=10 Then Color 255,255,255 Else Color 155,155,155
  Text 500,420,textMatchChecks$(bleeds),1,1
  ;column 3
  If foc=11 Then Color 255,150,0 Else Color 155,155,155
  Text 300,450,"Championships",1,1
  If foc=11 Then Color 255,255,255 Else Color 155,155,155
  Text 500,450,textChamps$(optChamps),1,1
  If foc=12 Then Color 255,150,0 Else Color 155,155,155
  Text 300,475,"Time Limit",1,1
  If foc=12 Then Color 255,255,255 Else Color 155,155,155
  If timelim>0 Then Text 500,475,timelim+" mins",1,1 
  If timelim=0 Then Text 500,475,"None",1,1  
  If foc=13 Then Color 255,150,0 Else Color 155,155,155
  Text 400,505,"PROCEED",1,1
  ;advice
  Color 155,0,0
  If matchtype<>4 
   If foc=8 Then Text 610,363,"(only applicable for 'Elimination')" 
   If foc=9 Then Text 610,388,"(only applicable for 'Elimination')" 
   If foc=10 And fedProd(1,5)=prodTime(5) Then Text 610,413,"(only applicable for 'Elimination')" 
  EndIf
  If foc=10 And fedProd(1,5)<prodTime(5) Then Text 610,413,"('Blading' production needed)" 
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select option, LEFT/RIGHT=Adjust value, ENTER=Proceed, ESC=Exit",1,1
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip
  Screenshot()	

 Wend
 FreeTimer(timer)
 If go=-1 Then screen=1 : PlaySound sMenuBack
 If go=1 Then screen=16 : PlaySound sMenuGo
End Function

;//////////// MATCH PRESETS /////////////////////////////
Function GetMatch()
 optBrawl=0
 If match>no_matches Then match=-1
 If match<-1 Then match=no_matches
 ;Team Confront
 If match=-1
  matchName$="Team Confrontation"
  no_wrestlers=4 : no_refs=1 : matchtype=0 : rules=0 : teams=1
  pins=0 : subs=0 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=1
 EndIf
 ;Confront
 If match=0
  matchName$="Confrontation"
  no_wrestlers=2 : no_refs=1 : matchtype=0 : rules=0 : teams=0
  pins=0 : subs=0 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=1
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
 ;Shoot Fight
 If match=8
  optBrawl=1
  matchName$="Shoot Fight"
  no_wrestlers=2 : no_refs=1 : matchtype=4 : rules=0 : teams=0
  pins=0 : subs=0 : kos=1 : injs=1 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=0
 EndIf
 ;Handicap
 If match=9
  matchName$="Handicap"
  no_wrestlers=3 : no_refs=1 : matchtype=1 : rules=1 : teams=1
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=20
 EndIf
 ;Triple threat
 If match=10
  matchName$="Triple Threat"
  no_wrestlers=3 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optChamps=1 : timelim=0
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
  no_wrestlers=4 : no_refs=1 : matchtype=4 : rules=0 : teams=1
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0
  optCage=0 : blasttim=0 : gastim=0 : optChamps=1 : timelim=0
 EndIf
End Function

;////////// 7. ARENA SETUP //////////////////////////////
Function ArenaSetup()
 optCrowd=0 : tempApron=1
 If week=4 Then ppv=month Else ppv=0
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 If fedProd(1,7)<prodTime(7)
  randy=Rnd(0,2)
  If randy=0 Then tempBG=1 Else tempBG=Rnd(1,no_bgs)
  tempGround=Rnd(1,no_grounds)
  tempRing=1
 EndIf
 go=0 : gotim=0 : foc=1 : configStage=0 : playing=1
 While go=0
  ;fff FRAME RATE LOOP ffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If configStage=0
	   If foc=9 And keytim=0 
	    configStage=1 : keytim=20 : PlaySound sMenuGo
	    ;bring in the crowd
	    entAttendance=GetAttendance(fedPop(1))
 	    If optTribute>0 Then entAttendance=GetAttendance(charPop(fedRoster(0,optTribute)))
 		If ppv>0 Or tempApron=6 Then entAttendance=entAttendance*2 
        GetCrowd(entAttendance)
        If optCrowd=0 Then vCrowdMax#=0.7
		If optCrowd=1 Then vCrowdMax#=0.7
		If optCrowd=2 Then vCrowdMax#=0.8
		If optCrowd=3 Then vCrowdMax#=0.9
		If optCrowd=4 Then vCrowdMax#=1.1 
		vCrowdMin#=vCrowdMax# : vCrowd#=vCrowdMax#
		If optCrowd=0 Then Pop(0,8,vCrowdMax#)
		If optCrowd>0 Then Pop(0,2,vCrowdMax#)
		gotim=0
	   Else
	    If KeyDown(keyProceed) Or JoyDown(1) Then foc=9 : keytim=10
	   EndIf
	  EndIf
	  If configStage=1 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	If keytim=0 And gotim>10 And configStage=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If foc<1 Then foc=9
	 If foc>9 Then foc=1
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(2)
	  keytim=10 : PlaySound sMenuSelect
	  If foc=1 And fedProd(1,7)=prodTime(7) Then tempBG=tempBG-1
	  If foc=2 And fedProd(1,7)=prodTime(7) Then tempGround=tempGround-1
	  If foc=3 And fedProd(1,7)=prodTime(7) Then tempRing=tempRing-1
	  If foc=4 Then tempApron=tempApron-1
	  If foc=5 Then optTribute=optTribute-1
	  If foc=6 Then tempRailings=tempRailings-1
	  If foc=7 Then tempSigns=tempSigns-1
	  If foc=8 Then tempVideo=tempVideo-1
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 Or MouseClick(1)
	  keytim=10 : PlaySound sMenuSelect
	  If foc=1 And fedProd(1,7)=prodTime(7) Then tempBG=tempBG+1
	  If foc=2 And fedProd(1,7)=prodTime(7) Then tempGround=tempGround+1
	  If foc=3 And fedProd(1,7)=prodTime(7) Then tempRing=tempRing+1
	  If foc=4 Then tempApron=tempApron+1
	  If foc=5 Then optTribute=optTribute+1
	  If foc=6 Then tempRailings=tempRailings+1
	  If foc=7 Then tempSigns=tempSigns+1
	  If foc=8 Then tempVideo=tempVideo+1
	 EndIf
	 If KeyDown(57) Or JoyDown(2)
	  keytim=10 : PlaySound sMenuSelect
	  If foc=1 And fedProd(1,7)=prodTime(7) Then tempBG=Rnd(1,no_bgs)
	  If foc=2 And fedProd(1,7)=prodTime(7) Then tempGround=Rnd(1,no_grounds)
	  If foc=3 And fedProd(1,7)=prodTime(7) Then tempRing=Rnd(0,no_rings)
	  If foc=4 Then tempApron=Rnd(1,no_aprons)
	  If foc=5 Then optTribute=Rnd(1,fedSize(0))
	  If foc=6 Then tempRailings=Rnd(0,1)
	  If foc=7 Then tempSigns=Rnd(0,1)
	  If foc=8 Then tempVideo=Rnd(0,2)
	 EndIf
	EndIf
	;checks
	If tempBG<1 Then tempBG=no_bgs
	If tempBG>no_bgs Then tempBG=1
	If tempGround<1 Then tempGround=no_grounds
	If tempGround>no_grounds Then tempGround=1
	If tempRing<0 Then tempRing=no_rings
	If tempRing>no_rings Then tempRing=0 
	;If tempApron<0 Then tempApron=no_aprons
	;If tempApron>no_aprons Then tempApron=0
	If fedProd(fed,19)=prodTime(19)
	 If tempApron<0 Then tempApron=6
	 If tempApron>6 Then tempApron=0
	EndIf
	If fedProd(fed,19)<prodTime(19)
	 If tempApron<0 Then tempApron=4
	 If tempApron>4 Then tempApron=0
	EndIf
	If ppv>0 Then tempApron=6+ppv
	If optTribute<1 Then optTribute=fedSize(0)
	If optTribute>fedSize(0) Then optTribute=1
	If tempApron<>5 Then optTribute=0
	If tempRailings<0 Then tempRailings=1
	If tempRailings>1 Then tempRailings=0
	If tempVideo<0 Then tempVideo=0
	If tempVideo>3 Then tempVideo=3
	If fedProd(1,10)<prodTime(10) Then tempVideo=0
	If tempSigns<0 Then tempSigns=1
	If tempSigns>1 Then tempSigns=0
		
  Next
  ;fffff END OF FRAME RATING ffffffffffffffffffffffffffffffffffffffffff 

  ;DISPLAY
  ;TileImage gFedTile
  ;preview
  PreviewArena() 
  If configStage=1 And gotim>20
   SetFont font2
   Color 255,255,255
   If optCrowd=0 Then Outline("NOBODY has turned up for tonight's show!",400,500,0,0,0,255,255,255)
   If optCrowd=1 Then Outline("A poor crowd of "+GetFigure$(entAttendance)+" has turned up for tonight's show...",400,500,0,0,0,255,255,255)
   If optCrowd=2 Then Outline("A good crowd of "+GetFigure$(entAttendance)+" has turned up for tonight's show...",400,500,0,0,0,255,255,255)
   If optCrowd=3 Then Outline("A great crowd of "+GetFigure$(entAttendance)+" has turned up for tonight's show!",400,500,0,0,0,255,255,255)
   If optCrowd=4 Then Outline("A SELL-OUT crowd of "+GetFigure$(entAttendance)+" has turned up for tonight's show!!!",400,500,0,0,0,255,255,255)
  EndIf
  ;BOXES
  If KeyDown(35)=0 And configStage=0
  ;DrawImage fedLogo(fed),400,90
  y=150
  For box=1 To 9
   If box=6 Then y=280
   If box=9 Then y=360
   ;left boxes
   If box=<8 Then x=300 Else x=400
   If x=300 And optMouse=1 And MouseX()=>210 And MouseX()<590 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If x=400 And optMouse=1 And MouseX()=>310 And MouseX()<490 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If foc=box Then Color 155,0,0 Else Color 100,0,0
   Rect x-90,y-8,190,17,1
   If foc=box Then Color 255,0,0 Else Color 150,0,0
   Rect x-90,y-8,190,17,0
   ;right boxes
   If box=<8
    x=x+200
    If foc=box Then Color 60,60,60 Else Color 20,20,20
    Rect x-90,y-8,190,17,1
    If foc=box Then Color 150,150,150 Else Color 100,100,100
    Rect x-90,y-8,190,17,0
   EndIf
   y=y+25
  Next
  ;TEXT
  SetFont font1
  If foc=1 Then Color 255,150,0 Else Color 155,155,155
  Text 300,150,"Background",1,1
  If foc=1 Then Color 255,255,255 Else Color 155,155,155
  Text 500,150,tempBG,1,1
  If foc=2 Then Color 255,150,0 Else Color 155,155,155
  Text 300,175,"Ground",1,1
  If foc=2 Then Color 255,255,255 Else Color 155,155,155
  Text 500,175,tempGround,1,1
  If foc=3 Then Color 255,150,0 Else Color 155,155,155
  Text 300,200,"Ring",1,1
  If foc=3 Then Color 255,255,255 Else Color 155,155,155
  Text 500,200,tempRing,1,1
  If foc=4 Then Color 255,150,0 Else Color 155,155,155
  Text 300,225,"Apron",1,1
  If foc=4 Then Color 255,255,255 Else Color 155,155,155
  Text 500,225,tempApron,1,1
  If foc=5 Then Color 255,150,0 Else Color 155,155,155
  Text 300,250,"Dedication",1,1
  If foc=5 Then Color 255,255,255 Else Color 155,155,155
  If optTribute>0 And tempApron<>6 Then Text 500,250,charName$(fedRoster(0,optTribute)),1,1
  If optTribute=0 And tempApron<>6 Then Text 500,250,"None",1,1
  If tempApron=6 Then Text 500,250,"Charity",1,1
  If foc=6 Then Color 255,150,0 Else Color 155,155,155
  Text 300,280,"Railings",1,1
  If foc=6 Then Color 255,255,255 Else Color 155,155,155
  Text 500,280,textOnOff$(tempRailings),1,1
  If foc=7 Then Color 255,150,0 Else Color 155,155,155
  Text 300,305,"Fan Signs",1,1
  If foc=7 Then Color 255,255,255 Else Color 155,155,155
  Text 500,305,textOnOff$(tempSigns),1,1
  If foc=8 Then Color 255,150,0 Else Color 155,155,155
  Text 300,330,"Video Screen",1,1
  If foc=8 Then Color 255,255,255 Else Color 155,155,155
  If tempVideo=0 Then Text 500,330,"None",1,1
  If tempVideo=1 Then Text 500,330,"Mounted Low",1,1
  If tempVideo=2 Then Text 500,330,"Mounted High",1,1
  If tempVideo=3 Then Text 500,330,"Above Ring",1,1
  If foc=9 Then Color 255,150,0 Else Color 155,155,155
  Text 400,360,"PROCEED",1,1
  ;inst
  SetFont font1
  Outline("UP/DOWN=Select option, LEFT/RIGHT=Adjust value, H=Hide text, ENTER=Proceed, ESC=Exit",400,580,0,0,0,200,200,200)
  ;If ppv=0 Then Outline("How should the ring crew decorate tonight's arena?",400,100,0,0,0,200,0,200)
  ;If ppv>0 Then Outline("How should the crew decorate the arena for tonight's pay-per-view?",400,100,0,0,0,250,120,0)
  ;production warnings
  SetFont font1
  Color 155,0,0
  If foc=1 And fedProd(1,7)<prodTime(7) Then OutlineS("('Ring Techs' production needed!)",606,150,0,0,0,155,0,0)
  If foc=2 And fedProd(1,7)<prodTime(7) Then OutlineS("('Ring Techs' production needed!)",606,175,0,0,0,155,0,0)
  If foc=3 And fedProd(1,7)<prodTime(7) Then OutlineS("('Ring Techs' production needed!)",606,200,0,0,0,155,0,0)
  If foc=5 And fedProd(1,19)<prodTime(19) Then OutlineS("('Union' production needed!)",606,250,0,0,0,155,0,0)
  If foc=8 And fedProd(1,10)<prodTime(10) Then OutlineS("('Video' production needed!)",606,330,0,0,0,155,0,0)
  EndIf ;H to hide	
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip
  Screenshot()	

 Wend
 PlaySound sMenuGo
 FreeTimer(timer)
 playing=0
 SaveFeds()
 screen=1
 If showPos(1)=1 And gamestate=1 Then GetIntro(102) ;end sequence
End Function

;GET ATTENDANCE
Function GetAttendance(value)
 ;magnifier=(value/20)+1
 ;If magnifier<1 Then magnifier=1
 range1=(value*value)/2
 range2=(value*value)*2
 attender=Rnd(range1,range2)
 Return attender
End Function

;GET CROWD
Function GetCrowd(value)
 optCrowd=0
 If value>100 Then optCrowd=1
 If value>1000 Then optCrowd=2
 If value>8000 Then optCrowd=3
 If value>12000 Then optCrowd=4
End Function

;PREVIEW ARENA CHOICES
Function PreviewArena()
   ;calculate which ropes
   gRopes=gRopes1
   If tempRing=0 Then gRopes=gRopes5
   If tempRing=6 Then gRopes=gRopes2
   If tempRing=7 Then gRopes=gRopes3
   If tempRing=8 Then gRopes=gRopes4
   ;display
   TileImage gfxGround(tempGround)
   DrawImage gfxBG(tempBG),66,90 : DrawImage gfxBG(tempBG),400,90 : DrawImage gfxBG(tempBG),734,90
   If optCrowd=>3 Then DrawImage gfxCrowd(1),400,140
   If optCrowd=>4 Then DrawImage gfxCrowd(1),-50,140 : DrawImage gfxCrowd(1),850,140
   If tempSigns=1 And optCrowd=>2 Then DrawImage gSigns,200,120,2 : DrawImage gSigns,300,120,4 : DrawImage gSigns,400,120,6 : DrawImage gSigns,500,120,8 : DrawImage gSigns,600,120,10 : DrawImage gSigns,700,120,12
   If optCrowd=>1 Then DrawImage gfxCrowd(1),400,170
   If optCrowd=>2 Then DrawImage gfxCrowd(1),-50,170 : DrawImage gfxCrowd(1),850,170
   If tempRailings=1 Then DrawImage gRailings,400,208
   DrawImage gEntrance,80,186
   If tempVideo=1 Then DrawImage gScreen,80,82
   If tempVideo=2 Then DrawImage gScreen,80,56
   If tempVideo=3 Then DrawImage gScreen,400,36
   DrawImage gfxRing(tempRing),400,325
   DrawImage gfxApron(tempApron),398,421
   DrawImage gRopes,399,340
   If optTribute>0
    DrawImage gBodies,400-75,420,charBody1(fedRoster(0,optTribute))-1
    DrawImage gHeads,400-76,415,charHead1(fedRoster(0,optTribute))-1
    SetFont font2 : Color 255,155,255
    Text 420,425,charName$(fedRoster(0,optTribute)),1,0
   EndIf
End Function

;////////// 16. ITEM SETUP //////////////////////////////
Function ItemSetup()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 optCage=0 : blasttim=0 : gastim=0
 If tempApron=5 And segment=0 Then promo=no_promos-2
 If tempApron=6 And segment=0 Then promo=no_promos-1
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
	 If KeyDown(keyEscape) Then go=-1
	 If MouseClick(1) And foc=10 Then go=1
	 If KeyDown(keyProceed) Or JoyDown(1)
	  If foc=10 And keytim=0 Then go=1 Else foc=10 : keytim=10
	 EndIf
	EndIf
	
	If keytim=0 And gotim>10 
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If foc<1 Then foc=10
	 If foc>10 Then foc=1
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(2)
	  keytim=10 : PlaySound sMenuSelect
	  If foc=1 Then optCage=optCage-1
	  If foc=2 Then blasttim=blasttim-1
	  If foc=3 Then gastim=gastim-1
	  If foc=4 Then no_items=no_items-1
	  If foc=5 Then optItems=optItems-1
	  If foc=6 Then no_weaps=no_weaps-1
	  If foc=7 Then optWeaps=optWeaps-1
	  If foc=8 Then optItemLoc=optItemLoc-1
	  If foc=9
	   Repeat 
	    satisfied=1 : promo=promo-1
	    If promo=no_promos-2 And tempApron<>5 Then satisfied=0
	    If promo=no_promos-1 And tempApron<>6 Then satisfied=0
	   Until satisfied=1
	  EndIf
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 Or MouseClick(1)
	  keytim=10 : PlaySound sMenuSelect
	  If foc=1 Then optCage=optCage+1
	  If foc=2 Then blasttim=blasttim+1
	  If foc=3 Then gastim=gastim+1
	  If foc=4 Then no_items=no_items+1
	  If foc=5 Then optItems=optItems+1
	  If foc=6 Then no_weaps=no_weaps+1
	  If foc=7 Then optWeaps=optWeaps+1
	  If foc=8 Then optItemLoc=optItemLoc+1
	  If foc=9
	   Repeat 
	    satisfied=1 : promo=promo+1
	    If promo=no_promos-2 And tempApron<>5 Then satisfied=0
	    If promo=no_promos-1 And tempApron<>6 Then satisfied=0
	   Until satisfied=1
	  EndIf
	 EndIf
	 ;randomize
	 If KeyDown(57) Or JoyDown(2)
	  keytim=10 : PlaySound sMenuSelect
	  If foc=1 Then optCage=Rnd(0,1)
	  If foc=2 Then blasttim=Rnd(0,10)
	  If foc=3 Then gastim=Rnd(0,10)
	  If foc=4 Then no_items=Rnd(0,20)
	  If foc=5 Then optItems=Rnd(0,9)
	  If foc=6 Then no_weaps=Rnd(0,20)
	  If foc=7 Then optWeaps=Rnd(0,13)
	  If foc=8 Then optItemLoc=Rnd(0,4)
	  If foc=9
	   Repeat 
	    satisfied=1 : promo=Rnd(0,no_promos)
	    If promo=no_promos-2 And tempApron<>5 Then satisfied=0
	    If promo=no_promos-1 And tempApron<>6 Then satisfied=0
	   Until satisfied=1
	  EndIf
	 EndIf
	 ;nullify
	 If KeyDown(14)
	  keytim=10 : PlaySound sMenuSelect
	  If foc=1 Then optCage=0
	  If foc=2 Then blasttim=0
	  If foc=3 Then gastim=0
	  If foc=4 Then no_items=0
	  If foc=5 Then optItems=0
	  If foc=6 Then no_weaps=0
	  If foc=7 Then optWeaps=0
	  If foc=8 Then optItemLoc=0
	  If foc=9 Then promo=0
	 EndIf
	EndIf
	;checks
	If optCage<0 Then optCage=1
	If optCage>1 Then optCage=0
	If fedProd(1,13)<prodTime(13) Then optCage=0
	If blasttim<0 Then blasttim=0
	If blasttim>20 Then blasttim=20
	If gastim<0 Then gastim=0
	If gastim>20 Then gastim=20
	If fedProd(1,12)<prodTime(12) Then gastim=0 : blasttim=0
	If no_items<0 Then no_items=0
	If no_items>20 Then no_items=20
	If optItems>no_itemOpts Then optItems=0
	If optItems<0 Then optItems=no_itemOpts
	If fedProd(1,14)<prodTime(14) Then no_items=0 : optItems=0
	If no_weaps<0 Then no_weaps=0
	If no_weaps>20 Then no_weaps=20
	If optWeaps>no_weapOpts Then optWeaps=0
	If optWeaps<0 Then optWeaps=no_weapOpts
	If fedProd(1,15)<prodTime(15) Then no_weaps=0 : optWeaps=0
	If optItemLoc>4 Then optItemLoc=0
	If optItemLoc<0 Then optItemLoc=4
	If promo<0 Then promo=no_promos
	If promo>no_promos Then promo=0
	If fedProd(1,16)<prodTime(16) Then promo=0
		
  Next
  ;fffff END OF FRAME RATING ffffffffffffffffffffffffffffffffffffffffff 

  ;DISPLAY
  TileImage gFedTile
  If fed=1 Then DrawImage gFedLogo2,400,90 Else DrawImage fedLogo(fed),400,90
  ;BOXES
  y=160
  For box=1 To 10
   If box=2 Then y=190
   If box=4 Then y=245
   If box=9 Then y=375
   If box=10 Then y=430
   ;left boxes
   If box=<9 Then x=300 Else x=400
   If x=300 And optMouse=1 And MouseX()=>210 And MouseX()<590 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If x=400 And optMouse=1 And MouseX()=>310 And MouseX()<490 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If foc=box Then Color 155,0,0 Else Color 100,0,0
   Rect x-90,y-8,190,17,1
   If foc=box Then Color 255,0,0 Else Color 150,0,0
   Rect x-90,y-8,190,17,0
   ;right boxes
   If box=<9
    x=x+200
    If foc=box Then Color 60,60,60 Else Color 20,20,20
    Rect x-90,y-8,190,17,1
    If foc=box Then Color 150,150,150 Else Color 100,100,100
    Rect x-90,y-8,190,17,0
   EndIf
   y=y+25
  Next
  ;TEXT
  SetFont font1
  If foc=1 Then Color 255,150,0 Else Color 155,155,155
  Text 300,160,"Steel Cage",1,1
  If foc=1 Then Color 255,255,255 Else Color 155,155,155
  Text 500,160,textOnOff$(optCage),1,1
  If foc=2 Then Color 255,150,0 Else Color 155,155,155
  Text 300,190,"Blast Time",1,1
  If foc=2 Then Color 255,255,255 Else Color 155,155,155
  If blasttim>0 Then Text 500,190,blasttim+" mins",1,1
  If blasttim=0 Then Text 500,190,"Off",1,1
  If foc=3 Then Color 255,150,0 Else Color 155,155,155
  Text 300,215,"Gas Time",1,1
  If foc=3 Then Color 255,255,255 Else Color 155,155,155
  If gastim>0 Then Text 500,215,gastim+" mins",1,1
  If gastim=0 Then Text 500,215,"Off",1,1
  ;items
  If foc=4 Then Color 255,150,0 Else Color 155,155,155
  Text 300,245,"No. Items",1,1
  If foc=4 Then Color 255,255,255 Else Color 155,155,155
  Text 500,245,no_items,1,1
  If foc=5 Then Color 255,150,0 Else Color 155,155,155
  Text 300,270,"Item Selection",1,1
  If foc=5 Then Color 255,255,255 Else Color 155,155,155
  Text 500,270,textItemSet$(optItems),1,1
  If foc=6 Then Color 255,150,0 Else Color 155,155,155
  Text 300,295,"No. Weapons",1,1
  If foc=6 Then Color 255,255,255 Else Color 155,155,155
  Text 500,295,no_weaps,1,1
  If foc=7 Then Color 255,150,0 Else Color 155,155,155
  Text 300,320,"Weapon Selection",1,1
  If foc=7 Then Color 255,255,255 Else Color 155,155,155
  Text 500,320,textWeapSet$(optWeaps),1,1
  If foc=8 Then Color 255,150,0 Else Color 155,155,155
  Text 300,345,"Item Layout",1,1
  If foc=8 Then Color 255,255,255 Else Color 155,155,155
  Text 500,345,textItemLoc$(optItemLoc),1,1
  If foc=9 Then Color 255,150,0 Else Color 155,155,155
  Text 300,375,"Promo",1,1
  If foc=9 Then Color 255,255,255 Else Color 155,155,155
  If promo>0
   If promo<no_promos-2 Then Text 500,375,promo+". "+promoTitle$(promo),1,1 Else Text 500,375,promoTitle$(promo),1,1
  Else 
   Text 500,375,"None",1,1
  EndIf 
  If foc=9 Then Color 200,200,200 Else Color 100,100,100
  Text 400,400,promoDesc$(promo),1,1
  If foc=10 Then Color 255,150,0 Else Color 155,155,155
  Text 400,430,"PROCEED",1,1
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select option, LEFT/RIGHT=Adjust value, ENTER=Proceed, ESC=Exit",1,1
  ;production warnings
  SetFont font1
  Color 155,0,0
  If foc=1 And fedProd(1,13)<prodTime(13) Then Text 610,153,"('Steel Cage' production needed!)"
  If foc=2 And fedProd(1,12)<prodTime(12) Then Text 610,183,"('Pyro' production needed!)"
  If foc=3 And fedProd(1,12)<prodTime(12) Then Text 610,208,"('Pyro' production needed!)"
  If foc=4 And fedProd(1,14)<prodTime(14) Then Text 610,238,"('Items' production needed!)"
  If foc=5 And fedProd(1,14)<prodTime(14) Then Text 610,263,"('Items' production needed!)"
  If foc=6 And fedProd(1,15)<prodTime(15) Then Text 610,288,"('Weapons' production needed!)"
  If foc=7 And fedProd(1,15)<prodTime(15) Then Text 610,313,"('Weapons' production needed!)"
  If foc=9 And fedProd(1,16)<prodTime(16) Then Text 610,368,"('Writing' production needed!)"
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip
  Screenshot()	

 Wend
 FreeTimer(timer)
 If go=-1 Then screen=6 : PlaySound sMenuBack
 If go=1 Then screen=9 : PlaySound sMenuGo
End Function

;////////// 9. WRESTLER SELECTION | 12. REFREE SELECTION | 15. CREATOR ////////////////
Function WrestlerSetup(task) ;0=find wrestlers,1=find refs,2=create,3=preview,4=trainee select,5=buy select,6=renew select,7=release select,8=sell select,9=inter select
 ClsColor 0,0,0
 sparring=0 : viewing=0
 foc=1 : no_plays=no_wrestlers+no_refs
 If task=0 Then start=1 : needed=no_wrestlers
 If task=1 Then start=no_wrestlers+1 : needed=no_wrestlers+no_refs
 LoadChars()
 For count=1 To no_chars
  charSelected(count)=-1
 Next
 For count=start To needed
  pChar(count)=0 : pControl(count)=0
 Next
 ;;;;
 timer=CreateTimer(frate)
 copysource=0 : copytarget=0
 If task=2 Or task=3 Then foc=foccer
 go=0 : gotim=0 : oldfoc=foc : legendTim=0
 While go=0
  ;fff FRAME RATE LOOP ffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	legendTim=legendTim-1
	If legendTim<1 Then legendTim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If foc=0 And chosen=needed Then go=1
	  If task=2 Or task=3 Then go=1
	 EndIf
	EndIf
	
	;keys and pad gone?
	keysSelected=0 : padSelected=0
	For cyc=1 To fedSize(fed)
	 If charSelected(fedRoster(fed,cyc))=1 Then keysSelected=1
	 If charSelected(fedRoster(fed,cyc))=2 Then padSelected=1
	Next
	If task=1
	  For cyc=1 To no_wrestlers
	   If pControl(cyc)=1 Then keysSelected=1
	   If pControl(cyc)=2 Then padSelected=1
	  Next
	EndIf
	
	;configure
	If keytim=0 And gotim>20
	 ;FIDDLES
	 If task=2 And foc<fedSize(fed)+1 And gotim>50
	  ;move talent
	  If fedSize(fed)>3
	   If KeyDown(11) And fedSize(0)<charLimit And fed<>0 Then Trade(fedRoster(fed,foc),fed,0) : go=-2 : PlaySound sMic : charArrived(fedRoster(fed,foc))=1
	   If KeyDown(2) And fedSize(1)<charLimit And fed<>1 Then Trade(fedRoster(fed,foc),fed,1) : go=-2 : PlaySound sMic : charArrived(fedRoster(fed,foc))=1
	   If KeyDown(3) And fedSize(2)<charLimit And fed<>2 Then Trade(fedRoster(fed,foc),fed,2) : go=-2 : PlaySound sMic : charArrived(fedRoster(fed,foc))=1
	   If KeyDown(4) And fedSize(3)<charLimit And fed<>3 Then Trade(fedRoster(fed,foc),fed,3) : go=-2 : PlaySound sMic : charArrived(fedRoster(fed,foc))=1
	   If KeyDown(5) And fedSize(4)<charLimit And fed<>4 Then Trade(fedRoster(fed,foc),fed,4) : go=-2 : PlaySound sMic : charArrived(fedRoster(fed,foc))=1
	   If KeyDown(6) And fedSize(5)<charLimit And fed<>5 Then Trade(fedRoster(fed,foc),fed,5) : go=-2 : PlaySound sMic : charArrived(fedRoster(fed,foc))=1
	   If KeyDown(7) And fedSize(6)<charLimit And fed<>6 Then Trade(fedRoster(fed,foc),fed,6) : go=-2 : PlaySound sMic : charArrived(fedRoster(fed,foc))=1
	   If KeyDown(211) ;DELETE FOREVER!
	    go=-2 : PlaySound sMic
	    For count=foc To fedSize(fed)-1
         fedRoster(fed,count)=fedRoster(fed,count+1)
        Next
        fedSize(fed)=fedSize(fed)-1
	   EndIf
	  EndIf
	  ;change titles
	  If KeyDown(48) And keytim=0 Then fedBooker(fed)=fedRoster(fed,foc) : PlaySound sCrowd(2) : keytim=10
	  If KeyDown(17) And keytim=0 Then fedChampWorld(fed)=fedRoster(fed,foc) : PlaySound sCrowd(2) : keytim=10
	  If KeyDown(23) And keytim=0 Then fedChampInter(fed)=fedRoster(fed,foc) : PlaySound sCrowd(2) : keytim=10
	  If KeyDown(20) And keytim=0 Then fedChampTag1(fed)=fedRoster(fed,foc) : PlaySound sCrowd(2) : keytim=10
	  If KeyDown(21) And keytim=0 Then fedChampTag2(fed)=fedRoster(fed,foc) : PlaySound sCrowd(2) : keytim=10
	  ;reset availability
	  If KeyDown(14) Then charHealth(fedRoster(fed,foc))=200 : charInjury(fedRoster(fed,foc))=0 : charVacant(fedRoster(fed,foc))=0 : StopTraining(fedRoster(fed,foc)) : PlaySound sTrash : SaveAllChars() : keytim=10
	 EndIf
	 ;focus
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-6 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+6 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(203) Or JoyXDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(205) Or JoyXDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If task=<1
	  If KeyDown(57) Or JoyDown(2) ;randomize
	   keytim=6 : PlaySound sMenuBrowse
	   If chosen=needed Then foc=0 Else foc=Rnd(1,fedSize(fed))
	  EndIf
	 EndIf
	 ;select
	 If foc>0
	  If task=4 Then injuro=0 Else injuro=2
	  If charInjury(fedRoster(fed,foc))=<injuro And charVacant(fedRoster(fed,foc))=0 And charTrain(fedRoster(fed,foc))=0 And AlreadySelected(fedRoster(fed,foc),task)=0 And task<>6 And task<>8
	   If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	    keytim=10 : PlaySound sMenuSelect : legendTim=50
	    For count=start To needed
	     If pChar(count)=0 And charSelected(fedRoster(fed,foc))=-1 Then pChar(count)=fedRoster(fed,foc) : Exit
	    Next
	    If chosen<needed Or charSelected(fedRoster(fed,foc))>-1
	     charSelected(fedRoster(fed,foc))=charSelected(fedRoster(fed,foc))+1
	     If charSelected(fedRoster(fed,foc))=1 And keysSelected=1 Then charSelected(fedRoster(fed,foc))=2
	     If charSelected(fedRoster(fed,foc))=2 And padSelected=1 Then charSelected(fedRoster(fed,foc))=-1
	    EndIf
	    ;get trainee
	    If task=4 And charInjury(fedRoster(fed,foc))=0
           fedGym(fed,trainfoc)=fedRoster(fed,foc)
 		   charOldEnd(fedRoster(fed,foc))=charEnd(fedRoster(fed,foc))
  		   charOldStr(fedRoster(fed,foc))=charStr(fedRoster(fed,foc))
  		   charOldSkl(fedRoster(fed,foc))=charSkl(fedRoster(fed,foc))
  		   charOldAgl(fedRoster(fed,foc))=charAgl(fedRoster(fed,foc))
  		   charOldCharm(fedRoster(fed,foc))=charCharm(fedRoster(fed,foc))
  		   charOldTough(fedRoster(fed,foc))=charTough(fedRoster(fed,foc))
           charTrain(fedRoster(fed,foc))=2
           go=1 : Exit
	    EndIf
	    ;inter guy
	    If task=9 And foc>0
	     interChar=fedRoster(fed,foc) : go=1 ;: Exit
	    EndIf
	   EndIf
	  EndIf ;if available
	 EndIf ;if foc allows
	 ;Copy & Paste
	 If task=2 And foc<fedSize(fed)+1
	  If KeyDown(57) Or JoyDown(2) Or MouseClick(2)
	   keytim=10
	   If copysource=0
	    PlaySound sMic : copysource=fedRoster(fed,foc)
	   Else
	    If copysource>0 
	     If copysource<>fedRoster(fed,foc) Then PlaySound sMic : copytarget=fedRoster(fed,foc) : go=2
	     If copysource=fedRoster(fed,foc) Then PlaySound sMenuBack : copysource=0 : copytarget=0
	    EndIf
	   EndIf ;if we have no source
	  EndIf ;if key pressed
	 EndIf ;if editing
	 ;Switch positions
	 If task=3 And foc>0 ;And fed=1
	  If KeyDown(57) Or JoyDown(2) Or MouseClick(2)
	   keytim=10
	   If switcher=0
	    PlaySound sMic : switcher=foc : copysource=fedRoster(fed,switcher)
	   Else
	    If switcher>0 
	     If switcher<>foc
	      PlaySound sMic : temp=fedRoster(fed,foc)
	      fedRoster(fed,foc)=fedRoster(fed,switcher)
	      fedRoster(fed,switcher)=temp
	      copysource=0 : copytarget=0 : switcher=0 
	     EndIf
	     If switcher=foc Then PlaySound sMenuBack : switcher=0 : copysource=0 : copytarget=0
	    EndIf
	   EndIf 
	  EndIf 
	  If KeyDown(211)
	   keytim=10
	   fedSize(fed)=fedSize(fed)+1
	   fedRoster(fed,fedSize(fed))=54
	  EndIf
	 EndIf ;if switching
	 ;watch footage
	 If task=3 And fed<>1 And fedSize(fed)=>3
	  If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	   pChar(1)=fedRoster(fed,foc) : pChar(2)=0 : pChar(3)=0
	   Repeat
	    randy=Rnd(1,fedSize(fed))
	    pChar(2)=fedRoster(fed,randy)
	    If fed=0 Then pChar(2)=Rnd(1,no_chars)
	   Until pChar(2)>0 And pChar(2)<>pChar(1)
	   Repeat
	    randy=Rnd(1,fedSize(fed))
	    pChar(3)=fedRoster(fed,randy)
	    If fed=0 Then pChar(3)=Rnd(1,no_chars)
	   Until pChar(3)>0 And pChar(3)<>pChar(1) And pChar(3)<>pChar(2)
	   If pChar(2)>0 And pChar(3)>0 Then go=4  
	  EndIf
	 EndIf
	 ;choose negotioation subject
	 If foc>0
	  If task=5 ;buying
	   If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) Then negChar=fedRoster(fed,foc) : go=1 : keytim=10
	  EndIf
	  If task=6 And charContract(fedRoster(fed,foc))=<1 And fedRoster(fed,foc)<>fedBooker(fed) ;renewing
	   If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) Then negChar=fedRoster(fed,foc) : go=1 : keytim=10
	  EndIf
	  If task=7 And charArrived(fedRoster(fed,foc))=1 And fedRoster(fed,foc)<>fedBooker(fed) ;releasing
	   If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) Then negChar=fedRoster(fed,foc) : go=1 : keytim=10
	  EndIf
	  If task=8 And charContract(fedRoster(fed,foc))>0 And fedRoster(fed,foc)<>fedBooker(fed) ;selling
	   If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) Then negChar=fedRoster(fed,foc) : go=1 : keytim=10
	  EndIf
	 EndIf
	EndIf ;if keytim allows
	;foc checks
	If task=<1
	  If chosen=needed
	   If foc<0 Then foc=fedSize(fed)
	   If foc>fedSize(fed) Then foc=0
	  Else
	   If foc<1 Then foc=fedSize(fed)
	   If foc>fedSize(fed) Then foc=1
	  EndIf
	EndIf
	If task=2
	  If fedSize(fed)<charLimit And no_chars<charWorldLimit
	   If foc<1 Then foc=fedSize(fed)+1
	   If foc>fedSize(fed)+1 Then foc=1
	  Else
	   If foc<1 Then foc=fedSize(fed)
	   If foc>fedSize(fed) Then foc=1
	  EndIf
	EndIf
	If task=>3
	 If foc<1 Then foc=fedSize(fed)
	 If foc>fedSize(fed) Then foc=1
	EndIf
	;checks
	chosen=start-1
	For cyc=1 To fedSize(fed)
	 If charSelected(fedRoster(fed,cyc))=>0 
	  chosen=chosen+1 ;count selections
	 EndIf
	Next
	If charSelected(fedRoster(fed,foc))>2 Then charSelected(fedRoster(fed,foc))=-1 ;cycle control method
	For count=start To needed
	  If charSelected(pChar(count))=-1 Then pChar(count)=0 ;deselect character
	  pControl(count)=charSelected(pChar(count))
	Next
		
  Next
  ;fffff END OF FRAME RATING ffffffffff 

  ;DISPLAY
  TileImage gFedTile
  If task=<1 And fed=1 Then DrawImage gFedLogo2,400,120 Else DrawImage fedLogo(fed),400,120
  ;stats
  If foc>0 And task=0 Then DrawStats(fedRoster(fed,foc),0)
  If foc>0 And task=1 Then DrawStats(fedRoster(fed,foc),1)
  If foc>0 And task=>2 And foc<fedSize(fed)+1 And task<>3 Then DrawStats(fedRoster(fed,foc),2)
  If foc>0 And task=3 And KeyDown(50)=0 Then DrawStats(fedRoster(fed,foc),2)
  If foc>0 And task=3 And KeyDown(50)=1 Then DrawStats(fedRoster(fed,foc),0)
  ;boxes
  copyplot=0
  For cyc=1 To fedSize(fed)
   Color 50,50,50
   If charInjury(fedRoster(fed,cyc))>0 Then Color 65,0,0
   If charVacant(fedRoster(fed,cyc))>0 Then Color 0,65,0
   If charTrain(fedRoster(fed,cyc))>0 Then Color 0,0,65
   If copysource=fedRoster(fed,cyc) Then Color 255,200,0 : copyplot=cyc
   If charSelected(fedRoster(fed,cyc))=0 Then Color 255,0,0
   If charSelected(fedRoster(fed,cyc))=1 Then Color 0,0,255
   If charSelected(fedRoster(fed,cyc))=2 Then Color 155,0,155
   Rect slotX(cyc),slotY(cyc),100,15,1 
   If foc=cyc Then Color 255,Rnd(130,230),0 Else Color 100,100,100
   Rect slotX(cyc),slotY(cyc),100,15,0
   If fedChampWorld(fed)=fedRoster(fed,cyc) Then DrawImage gBelt1,slotX(cyc)+40,slotY(cyc)+4
   If fedChampInter(fed)=fedRoster(fed,cyc) Then DrawImage gBelt2,slotX(cyc)+50,slotY(cyc)+7
   If fedChampTag1(fed)=fedRoster(fed,cyc) Or fedChampTag2(fed)=fedRoster(fed,cyc) Then DrawImage gBelt3,slotX(cyc)+60,slotY(cyc)+10
   If fedBooker(fed)=fedRoster(fed,cyc) Then DrawImage gBooker,slotX(cyc)+50,slotY(cyc)-2
   SetFont font1
   If foc=cyc Then Color 255,Rnd(130,230),0 Else Color 155,155,155
   If AlreadySelected(fedRoster(fed,cyc),task)=1 Or charInjury(fedRoster(fed,cyc))>0 Or charVacant(fedRoster(fed,cyc))>0 Or charTrain(fedRoster(fed,cyc))>0
    Color 100,100,100
   EndIf
   If task=6 
    If charContract(fedRoster(fed,cyc))>1 Or fedRoster(fed,cyc)=fedBooker(fed) Then Color 100,100,100
   EndIf
   If task=7
    If charArrived(fedRoster(fed,cyc))=0 Or fedRoster(fed,cyc)=fedBooker(fed) Then Color 100,100,100
   EndIf
   If task=8 
    If charContract(fedRoster(fed,cyc))=0 Or fedRoster(fed,cyc)=fedBooker(fed) Then Color 100,100,100
   EndIf
   Text slotX(cyc)+50,slotY(cyc)+7,Left$(charName$(fedRoster(fed,cyc)),15),1,1
   If charInjury(fedRoster(fed,cyc))>0
    Color 150,0,0
    Text slotX(cyc)+5,slotY(cyc)+3,charInjury(fedRoster(fed,cyc)),1,1
   EndIf
   If charVacant(fedRoster(fed,cyc))>0
    Color 0,150,0
    Text slotX(cyc)+5,slotY(cyc)+3,charVacant(fedRoster(fed,cyc)),1,1
   EndIf
   ;mouse hotspot
   If MouseX()=>slotX(cyc) And MouseX()<slotX(cyc)+100 And MouseY()=>slotY(cyc) And MouseY()<slotY(cyc)+15 Then foc=cyc
  Next
  ;new wrestler box
  If task=2 And fedSize(fed)<charLimit And no_chars<charWorldLimit
   cyc=fedSize(fed)+1
   Color 50,50,50
   Rect slotX(cyc),slotY(cyc),100,15,1 
   If foc=cyc Then Color 255,Rnd(130,230),0 Else Color 100,100,100
   Rect slotX(cyc),slotY(cyc),100,15,0
   SetFont font1
   If foc=cyc Then Color 255,Rnd(130,230),0 Else Color 155,155,155
   Text slotX(cyc)+50,slotY(cyc)+7,"New Wrestler",1,1
   ;mouse hotspot
   If MouseX()=>slotX(cyc) And MouseX()<slotX(cyc)+100 And MouseY()=>slotY(cyc) And MouseY()<slotY(cyc)+15 Then foc=cyc
  EndIf
  ;clone line
  If copysource>0 And foc=<fedSize(fed)
   Color 255,Rnd(150,250),0
   Line slotX(copyplot)+50,slotY(copyplot)+7,slotX(foc)+50,slotY(foc)+7
  EndIf  
  ;legend
  If legendTim>0
   Color 255,0,0 : Rect 550,100,100,15,1 : Color 100,0,0 : Rect 550,100,100,15,0
   Color 0,0,255 : Rect 550,120,100,15,1 : Color 0,0,100 : Rect 550,120,100,15,0
   Color 155,0,155 : Rect 550,140,100,15,1 : Color 45,0,45 : Rect 550,140,100,15,0
   Color 155,155,155
   Text 600,107,"CPU",1,1
   Text 600,127,"Keyboard",1,1
   Text 600,147,"Gamepad",1,1
  EndIf
  ;normal text
  If task=<1
   SetFont font1
   If chosen=needed Then Color 0,200,0 Else Color 255,255,255
   If task=0 Then Text 50,550,chosen+"/"+needed+" Wrestlers",0,1
   If task=1 Then Text 50,550,(chosen-no_wrestlers)+"/"+(needed-no_wrestlers)+" Referees",0,1
   If foc=0 Then Color 155,0,0 Else Color 100,0,0
   Rect 310,542,190,17,1
   If foc=0 Then Color 255,0,0 Else Color 150,0,0
   Rect 310,542,190,17,0
   If foc=0 Color 255,150,0 Else Color 155,155,155
   Text 400,550,"PROCEED",1,1 
   ;mouse hotspot
   If optMouse=1 And MouseX()=>310 And MouseX()<490 And MouseY()=>542 And MouseY()<557 Then foc=0
  EndIf
  ;inst
  SetFont font1
  Color 100,100,100
  If task=<1 Then Text 400,580,"DIRECTION=Select character, ENTER=Cycle control method, ESC=Exit",1,1
  If task=2
   Text 400,570,"DIRECTION=Select character, SPACE=Clone, ENTER=Edit, ESC=Exit",1,1
   Text 400,585,"B=Change booker, W=World champ, I=Inter champ, T/Y=Tag champ, 0-6=Trade",1,1
  EndIf
  If task=3 And fed=1 Then Text 400,580,"DIRECTION=Select character, SPACE=Switch position, ENTER=Edit",1,1
  If task=3 And fed<>1 Then Text 400,580,"DIRECTION=Select character, ENTER=View tape",1,1
  If task=>4 Then Text 400,580,"DIRECTION=Select character, ENTER=Proceed, ESC=Exit",1,1
  If task=2
   Color 155,0,155
   Text 60,550,"1. "+fedShort$(1),1,1
   Text 175,550,"2. "+fedShort$(2),1,1
   Text 290,550,"3. "+fedShort$(3),1,1
   Text 405,550,"4. "+fedShort$(4),1,1
   Text 535,550,"5. "+fedShort$(5),1,1
   Text 650,550,"6. "+fedShort$(6),1,1
   Text 765,550,"0. "+fedShort$(0),1,1
  EndIf
  ;filename peek
  If foc=<fedSize(fed) And KeyDown(32) And task=>2
   randy=Rnd(155,255)
   Color randy,randy,randy
   Text 215,45,"wrestler"+fedRoster(fed,foc)+".dat",1,1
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
 foccer=foc
 If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
 ;wrestler select
 If go=-1 And task=0 Then screen=16
 If go=1 And task=0 Then screen=12
 ;ref select
 If go=-1 And task=1 Then screen=9
 If go=1 And task=1 
   If teams=0 Then screen=5 Else screen=13
 EndIf
 ;editing
 If go=2 And task=2 Then screen=14
 If go=-2 And task=2 Then screen=15
 If go=1 And task=2 
  If foc=<fedSize(fed) Then saver=fedRoster(fed,foc)
  If foc=fedSize(fed)+1 Then saver=no_chars+1
  screen=3
 EndIf
 If go=-1 And task=2 Then screen=27
 ;previewing
 If go=1 And task=3 Then saver=fedRoster(fed,foc) : screen=22
 If go=-1 And task=3 And fed<>1 Then screen=2
 If go=-1 And task=3 And fed=1 Then screen=1
 ;training
 If go=-1 And task=4 Then screen=20
 If go=1 And task=4 Then screen=20
 ;buying subject
 If go=-1 And task=5 Then screen=28
 If go=1 And task=5 Then screen=25
 ;renewing subject
 If go=-1 And task=6 Then screen=38
 If go=1 And task=6 Then screen=31
 ;releasing subject
 If go=-1 And task=7 Then screen=38
 If go=1 And task=7 Then screen=33
 ;selling subject
 If go=-1 And task=8 Then screen=38
 If go=1 And task=8 Then screen=37
 ;go to video tape!
 If go=4
  viewing=1 : optDifficulty=5 : optLength=1 : optSpeed=0
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0 : no_plays=3
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=0
  pControl(1)=0 : pControl(2)=0 : pControl(3)=0 : promo=0
  optBG=1 : optGround=1 : optRing=0 : optApron=0
  optRailings=0 : optSigns=0 : optVideo=0
  If fed=2 Then optRing=6 : optApron=19 : optRailings=1 : optSigns=1 : optVideo=2 : optBG=Rnd(1,no_bgs) : optGround=Rnd(1,no_grounds)
  If fed=3 Then optRing=8 : optApron=20 : optRailings=1 : optSigns=1 : optVideo=2 : optBG=Rnd(1,no_bgs) : optGround=Rnd(1,no_grounds)
  If fed=4 Then optRing=7 : optApron=21 : optRailings=1 : optSigns=1 : optVideo=2 : optBG=Rnd(1,no_bgs) : optGround=Rnd(1,no_grounds)
  no_items=3 : optItems=no_itemOpts : no_weaps=3 : optWeaps=no_weapOpts : optItemLoc=1
  attender=GetAttendance(fedPop(fed))
  If fed=0 Then optRing=Rnd(0,no_rings) : optBG=Rnd(1,no_bgs) : optGround=Rnd(1,no_grounds) : attender=GetAttendance(charPop(pChar(1)))
  GetCrowd(attender)
  screen=5
 EndIf
 ;go to inter match
 If task=9
  If go=-1 Then interChar=fedRoster(1,Rnd(1,fedSize(1)))
  pChar(1)=interChar : pChar(2)=fedChampWorld(interFed) : pChar(3)=Rnd(1,no_chars)
  If pChar(1)<>fedBooker(1) Then charManager(pChar(1))=fedBooker(1)
  If pChar(2)<>fedBooker(interFed) Then charManager(pChar(2))=fedBooker(interFed)
  optDifficulty=5 : optLength=1 : optSpeed=0
  no_wrestlers=2 : no_refs=1 : matchtype=1 : rules=1 : teams=0
  pins=1 : subs=1 : kos=0 : injs=0 : bleeds=0 : no_plays=3
  optCage=0 : blasttim=0 : gastim=0 : optChamps=0 : timelim=0
  pControl(1)=0 : pControl(2)=0 : pControl(3)=0 : promo=0
  If interChar=fedBooker(1) Then pControl(1)=3
  optBG=Rnd(1,no_bgs) : optGround=Rnd(1,no_grounds)
  optRailings=1 : optSigns=1 : optVideo=0
  If interFed=2 Then optRing=6 : optApron=19 : tempApron=19
  If interFed=3 Then optRing=8 : optApron=20 : tempApron=20
  If interFed=4 Then optRing=7 : optApron=21 : tempApron=21
  no_items=3 : optItems=no_itemOpts : no_weaps=3 : optWeaps=no_weapOpts : optItemLoc=1
  entAttendance=GetAttendance(fedPop(1))+GetAttendance(fedPop(interFed))
  GetCrowd(entAttendance)
  SaveAllChars()
  promo=100 : screen=5
 EndIf
End Function

;CHECK NOT ALREADY SELECTED AS A WRESTLER
Function AlreadySelected(who,task)
 verdict=0
 If task=1
  For cyc=1 To no_wrestlers
   If pChar(cyc)=who Then verdict=1
  Next
 EndIf
 Return verdict
End Function

;DRAW WRESTLER STATS SECTION
Function DrawStats(guy,task)
   ;image
   If task=-1 ;draw regular form
    DrawImage gLegs,90,149,charLegs2(guy)-1
    DrawImage gBodies,91,93,charBody2(guy)-1
    DrawImage gHeads,89,88,charHead2(guy)-1
   EndIf
   If task=0 ;draw wrestling form (w/manager)
    If charManager(guy)>0 And optManagers=1 And no_wrestlers=<10
     DrawImage gLegs,70,144,charLegs2(charManager(guy))-1
     DrawImage gBodies,71,88,charBody2(charManager(guy))-1
     DrawImage gHeads,69,83,charHead2(charManager(guy))-1
    EndIf
    DrawImage gLegs,90,149,charLegs1(guy)-1
    DrawImage gBodies,91,93,charBody1(guy)-1
    DrawImage gHeads,89,88,charHead1(guy)-1
   EndIf
   If task=1 ;draw referee form
    DrawImage gLegs,90,149,charLegs3(guy)-1
    DrawImage gBodies,91,93,charBody3(guy)-1
    DrawImage gHeads,89,88,charHead3(guy)-1
   EndIf
   If task=2 ;draw all forms
    DrawImage gLegs,40,144,charLegs3(guy)-1
    DrawImage gBodies,41,88,charBody3(guy)-1
    DrawImage gHeads,39,83,charHead3(guy)-1
    DrawImage gLegs,65,144,charLegs2(guy)-1
    DrawImage gBodies,66,88,charBody2(guy)-1
    DrawImage gHeads,64,83,charHead2(guy)-1
    DrawImage gLegs,90,149,charLegs1(guy)-1
    DrawImage gBodies,91,93,charBody1(guy)-1
    DrawImage gHeads,89,88,charHead1(guy)-1
   EndIf
   If task=3 ;draw sole form
    DrawImage gLegs,90,149,charLegs1(guy)-1
    DrawImage gBodies,91,93,charBody1(guy)-1
    DrawImage gHeads,89,88,charHead1(guy)-1
   EndIf
   ;left attributes
   SetFont font2
   Color 255,180,0
   Text 215,65,charName$(guy),1,1
   SetFont font1
   Text 128,80, "Popularity:"
   Text 139,95, "Stamina:"
   Text 136,110,"Strength:"
   Text 163,125,"Skill:"
   Text 151,140,"Agility:"
   Text 142,160,"Finisher:"
   Text 227,80, "Charisma:"
   Text 219,95, "Toughness:"
   Text 222,110,"Happiness:"
   Text 235,125,"Attitude:"
   Color 255,255,255
   If charPop(guy)>charOldPop(guy) And task<>0 And task<>1 And task<>2 Then Color 0,200,0
   If charPop(guy)<charOldPop(guy) And task<>0 And task<>1 And task<>2 Then Color 200,0,0
   Text 200,87,charPop(guy),1,1
   Color 255,255,255
   If charEnd(guy)>charOldEnd(guy) And task<>0 And task<>1 And task<>2 Then Color 0,200,0
   If charEnd(guy)<charOldEnd(guy) And task<>0 And task<>1 And task<>2 Then Color 200,0,0
   Text 200,102,charEnd(guy),1,1
   Color 255,255,255
   If charStr(guy)>charOldStr(guy) And task<>0 And task<>1 And task<>2 Then Color 0,200,0
   If charStr(guy)<charOldStr(guy) And task<>0 And task<>1 And task<>2 Then Color 200,0,0
   Text 200,117,charStr(guy),1,1
   Color 255,255,255
   If charSkl(guy)>charOldSkl(guy) And task<>0 And task<>1 And task<>2 Then Color 0,200,0
   If charSkl(guy)<charOldSkl(guy) And task<>0 And task<>1 And task<>2 Then Color 200,0,0
   Text 200,132,charSkl(guy),1,1
   Color 255,255,255
   If charAgl(guy)>charOldAgl(guy) And task<>0 And task<>1 And task<>2 Then Color 0,200,0
   If charAgl(guy)<charOldAgl(guy) And task<>0 And task<>1 And task<>2 Then Color 200,0,0
   Text 200,147,charAgl(guy),1,1
   Color 255,255,255
   Text 193,160,movName$(movSpecial(charMovSpec(guy)))
   Color 255,255,255
   If charCharm(guy)>charOldCharm(guy) And task<>0 And task<>1 And task<>2 Then Color 0,200,0
   If charCharm(guy)<charOldCharm(guy) And task<>0 And task<>1 And task<>2 Then Color 200,0,0
   Text 295,87,charCharm(guy),1,1
   Color 255,255,255
   If charTough(guy)>charOldTough(guy) And task<>0 And task<>1 And task<>2 Then Color 0,200,0
   If charTough(guy)<charOldTough(guy) And task<>0 And task<>1 And task<>2 Then Color 200,0,0
   Text 295,102,charTough(guy),1,1
   Color 255,255,255
   If charHap(guy)>charOldHap(guy) And task<>0 And task<>1 And task<>2 Then Color 0,200,0
   If charHap(guy)<charOldHap(guy) And task<>0 And task<>1 And task<>2 Then Color 200,0,0
   Text 295,117,charHap(guy),1,1
   Color 255,255,255
   If charAtt(guy)>charOldAtt(guy) And task<>0 And task<>1 And task<>2 Then Color 0,200,0
   If charAtt(guy)<charOldAtt(guy) And task<>0 And task<>1 And task<>2 Then Color 200,0,0
   Text 295,132,charAtt(guy),1,1
   If charHeel(guy)=0 Then Color 240,100,210 : Text 250,142,"FACE"
   If charHeel(guy)=1 Then Color 240,90,20 : Text 250,142,"HEEL"
   If fedChampTag1(charFed(guy))=guy Or fedChampTag2(charFed(guy))=guy Then DrawImage gBelt3,92,132
   If fedChampInter(charFed(guy))=guy Then DrawImage gBelt2,90,122
   If fedChampWorld(charFed(guy))=guy Then DrawImage gBelt1,91,127
   Color 130,0,0 : Rect 67,63,200/4,5,1
   Color 200,0,0 : Rect 68,64,(200/4)-2,3,1
   Color 0,130,0 : Rect 67,63,charHealth(guy)/4,5,1
   Color 0,200,0 : Rect 68,64,(charHealth(guy)/4)-2,3,1
   ;right attributes
   showstatus=1
   If (task=0 Or task=1) And legendTim>0 Then showstatus=0
   If showstatus=1
    Color 255,180,0
    Text 561,95,"Age:"
    Text 518,110,"Experience:"
    Text 546,125,"Salary:" 
    Text 532,140,"Contract:"
    Text 555,160,"Feud:"
    Color 255,255,255
    Text 590,95,charAge(guy)+" years"
    Text 590,110,charMatches(guy)+" matches" 
    salaro=charSalary(guy)
    If charFed(guy)=1 And charInjury(guy)>0 And fedProd(charFed(guy),3)=prodTime(3) Then Color 200,0,0 : salaro=charSalary(guy)/2
    If charFed(guy)=1 And charVacant(guy)>0 And fedProd(charFed(guy),17)=prodTime(17) Then Color 0,200,0 : salaro=charSalary(guy)/2
    Text 590,125,"$"+GetFigure$(salaro)+" per week" 
    Color 255,255,255
    If guy<>fedBooker(1) Then Text 590,140,charContract(guy)+" weeks"
    If guy=fedBooker(1) Then Text 590,140,"N/A"
    If charEnemy(guy)>0
     Text 590,160,charName$(charEnemy(guy))
     DrawImage gEnemy,538,164
     DrawImage gHeadsFlip,540,167,charHead1(charEnemy(guy))-1
    Else
     Text 590,160,"None"
    EndIf 
    ;status
    Color 255,180,0
    Text 546,80,"Status:"
    If charInjury(guy)=0 And charVacant(guy)=0 And charTrain(guy)=0
     If AlreadySelected(guy,task)=0 Then Color 255,255,255 : Text 590,80,"Available"
     If AlreadySelected(guy,task)=1 Then Color 155,155,155 : Text 590,80,"Already Booked"
    EndIf
    If charInjury(guy)>0 Then Color 200,0,0 : Text 590,80,"Injured ("+charInjury(guy)+" weeks)"
    If charVacant(guy)>0 And charInjury(guy)=0 Then Color 0,200,0 : Text 590,80,"Vacant ("+charVacant(guy)+" weeks)"
    If charTrain(guy)>1 And charInjury(guy)=0 Then Color 0,0,200 : Text 590,80,"Training ("+textTrain$(charTrain(guy))+")"
    If charTrain(guy)=1 And charInjury(guy)=0 Then Color 0,0,200 : Text 590,80,"Training (Back Next Week)"
   EndIf
   ;peek at value
   If KeyDown(47)
    DrawImage gStar(GetValueRating(guy)),90,45
    SetFont font1
    Color 255,180,0
    Text 90,25, "Value: "+GetValue(guy),1,1
   EndIf
End Function

;DRAW FED STATS
Function DrawFedStats(fedder)
  ;SetFont font2
  Color 255,180,0
  ;Text 235,70,fedShort$(fedder),1,1
  SetFont font1
  Text 186,80,"Bank:"
  Text 156,95,"Popularity:"
  Text 152,110,"Reputation:"
  Text 174,125,"Booker:"
  Text 158,140,"Champion:"
  Text 526,85,"Roster:"
  Text 535,100,"Ratio:"
  Text 538,115,"Cost:"
  Color 255,255,255
  Text 220,80,"$"+GetFigure$(fedMoney(fedder))
  Text 227,102,fedPop(fedder),1,1
  Text 227,117,fedRep(fedder),1,1
  If fedBooker(fedder)>0 And charFed(fedBooker(fedder))=fedder Then Text 220,125,charName$(fedBooker(fedder)) Else Text 220,125,"None"
  If fedChampWorld(fedder)>0 And charFed(fedChampWorld(fedder))=fedder Then Text 220,140,charName$(fedChampWorld(fedder)) Else Text 220,140,"None"
  Text 570,85,fedSize(fedder)+" wrestlers" 
  Text 570,100,GetFaces(fedder)+" Faces - "+GetHeels(fedder)+" Heels" 
  Text 570,115,"$"+GetFigure$(GetWages(fedder))+" per week"
  ;champ
  If fedChampWorld(fedder)>0 And charFed(fedChampWorld(fedder))=fedder
   DrawImage gLegs,100,134,charLegs1(fedChampWorld(fedder))-1
   DrawImage gBodies,101,78,charBody1(fedChampWorld(fedder))-1
   DrawImage gHeads,99,73,charHead1(fedChampWorld(fedder))-1
   DrawImage gBelt1,101,112
  EndIf
  ;booker
  DrawImage gLegs,125,139,charLegs2(fedBooker(fedder))-1
  DrawImage gBodies,126,83,charBody2(fedBooker(fedder))-1
  DrawImage gHeads,124,78,charHead2(fedBooker(fedder))-1
End Function

;COUNT FACES IN FED
Function GetFaces(fedder)
 value=0
 For count=1 To fedSize(fedder)
  If charHeel(fedRoster(fedder,count))=0 Then value=value+1
 Next 
 Return value
End Function

;COUNT HEELS IN FED
Function GetHeels(fedder)
 value=0
 For count=1 To fedSize(fedder)
  If charHeel(fedRoster(fedder,count))=1 Then value=value+1
 Next 
 Return value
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
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) 
	  If teams=<1 Then go=1
	  If teams=2 And guysleft1=<5 And guysleft2=<5 Then go=1
	 EndIf
	 If MouseClick(1) And MouseX()=>350 And MouseX()<450 And MouseY()=>250 And MouseY()<350
	  If teams=<1 Then go=1 : gotim=0
	  If teams=2 And guysleft1=<5 And guysleft2=<5 Then go=1 : gotim=0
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
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If foc<1 Then foc=no_wrestlers
	 If foc>no_wrestlers Then foc=1
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(1)
	  If guysleft2>1 And foc>0 Then pTeam(foc)=1 : keytim=10 : PlaySound sMenuSelect
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 Or MouseClick(2)
	  If guysleft1>1 And foc>0 Then pTeam(foc)=2 : keytim=10 : PlaySound sMenuSelect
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
  If fed=1 Then DrawImage gFedLogo2,400,120 Else DrawImage fedLogo(fed),400,120
  DrawImage gVs,400,300
  ;boxes
  For cyc=1 To no_wrestlers
   Color 50,50,50
   If pControl(cyc)=0 Then Color 255,0,0
   If pControl(cyc)=1 Then Color 0,0,255
   If pControl(cyc)=2 Then Color 155,0,155
   If pTeam(cyc)=1 Then listX=200 Else listX=500
   listY=listStart+(20*(cyc-1))
   If optMouse=1 And MouseX()=>listX And MouseX()<listX+100 And MouseY()=>listY And MouseY()<listY+15 Then foc=cyc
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
  Text 400,580,"UP/DOWN=Select character, LEFT/RIGHT=Change team, ENTER=Proceed, ESC=Exit",1,1
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip
  Screenshot()	
  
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

;////////// 40. Calendar ///////////////////////////////////////////////////
Function Calendar()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 go=0 : gotim=0 : foc=1
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) Then go=1
	EndIf
	
	If keytim=0 And gotim>10
	 If KeyDown(29) And KeyDown(16) Then week=week-1 : keytim=10
	 If KeyDown(29) And KeyDown(17) Then week=week+1 : keytim=10
	 If KeyDown(29) And KeyDown(30) Then month=month-1 : keytim=10
	 If KeyDown(29) And KeyDown(31) Then month=month+1 : keytim=10
	 If KeyDown(23) And keytim=0 And interFed>0 Then week=interWeek-1 : month=interMonth : PlaySound sCrowd(7) : keytim=20
	EndIf
	If week<1 Then week=4
	If week>4 Then week=1
	If month<1 Then month=12
	If month>12 Then month=1
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  If tempApron=>4 Then DrawImage gPPVid(tempApron),400,120 Else DrawImage fedLogo(fed),400,120
  ;DrawImage gStar(entNightRating),400,165
  ;SetFont font1
  ;Color 100,100,100
  ;Text 400,195,"("+segment+" segments)",1,1
  ;DrawFedStats(fed)
  ;Color 255,255,255 : Text 175,113,textWeek$(week)+" Week of "+textMonth$(month),1,1
  ;Color 220,220,220 : Text 175,128,year,1,1
  ;weeks
  SetFont font1
  For cyc=1 To 48
   If cyc=1 Then x=100 : y=210
   If cyc=5 Then x=325 : y=210
   If cyc=9 Then x=550 : y=210
   If cyc=13 Then x=100 : y=305
   If cyc=17 Then x=325 : y=305
   If cyc=21 Then x=550 : y=305
   If cyc=25 Then x=100 : y=400
   If cyc=29 Then x=325 : y=400
   If cyc=33 Then x=550 : y=400
   If cyc=37 Then x=100 : y=495
   If cyc=41 Then x=325 : y=495
   If cyc=45 Then x=550 : y=495
   Color 255,255,255
   If cyc=((month-1)*4)+week
    Color 255,Rnd(130,230),0
    Oval x-15,y-15,30,30,0
   EndIf
   DrawImage gDate(cyc),x,y
   If interFed>0 And cyc=((interMonth-1)*4)+interWeek Then DrawImage gInterDay(interFed),x,y
   x=x+50
  Next 
  ;months
  x=175 : y=248
  For cyc=1 To 12
   If cyc=month Then Color 60,60,60 Else Color 20,20,20    
   Rect x-80,y-7,160,16,1
   If cyc=month Then Color 255,Rnd(130,230),0 Else Color 100,100,100
   Rect x-80,y-7,160,16,0
   If cyc=month Then Color 255,255,255 Else Color 115,115,115
   Text x,y,textMonth$(cyc),1,1
   x=x+225
   If x>650 Then x=175 : y=y+95
  Next
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"ENTER/ESC=Exit",1,1
  ;mouse cursor
  If optMouse=1
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 PlaySound sMenuGo
 screen=38
End Function

;////////// 43. Production ///////////////////////////////////////////////////
Function Production()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 oldProducer=fedProducer(fed)
 go=0 : gotim=0 : foc=fedProducer(fed)
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If foc=0 Then go=1
	 EndIf
	EndIf
	
	If keytim=0 And gotim>20
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-5 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+5 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(203) Or JoyXDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(205) Or JoyXDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(57) Or JoyDown(2) Then keytim=6 : PlaySound sMenuBrowse : foc=Rnd(1,20)
	 If foc<0 Then foc=20
	 If foc>20 Then foc=0
	 If (KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)) And fedProd(fed,foc)=0 And foc>0
	  keytim=10 : PlaySound sMenuGo : fedProducer(fed)=foc
	  If foc<>oldProducer
	   fedProd(fed,oldProducer)=0 : fedProd(fed,foc)=0 : PlaySound sProduce
	  EndIf
	 EndIf
	 If KeyDown(14) And foc>0 Then fedProd(1,foc)=0 : PlaySound sTrash : keytim=10
	 If KeyDown(29) And KeyDown(25) And foc>0 Then fedProd(1,foc)=prodTime(foc) : PlaySound sProduce : keytim=10
	 If KeyDown(29) And KeyDown(30) ;give all feds all productions
	  PlaySound sCrowd(11) : PlaySound sProduce : keytim=10
      For fed=0 To 6
       For count=1 To 19
        fedProd(fed,count)=prodTime(count)
       Next
      Next
      fed=1
	 EndIf
	EndIf	
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  DrawFedStats(fed)
  ;BOXES
  x=120 : y=220
  For box=1 To 20
   If optMouse=1 And MouseX()=>x-52 And MouseX()<x+52 And MouseY()=>y-32 And MouseY()<y+32 Then foc=box
   DrawImage prodGfx(box),x,y
   If fedProd(fed,box)=0 And box<>fedProducer(fed) And box<>20 Then DrawImage gProdShade,x,y
   If fedProducer(fed)=box Then Color 255,100,0 Else Color 50,50,50
   If fedProd(fed,box)=prodTime(box) And box<20 Then Color 0,150,0
   If foc=box Then Color 255,Rnd(130,230),0 
   Rect x-53,y-33,105,65,0
   If fedProducer(fed)=box Then DrawImage gProdTeam,x,y+10
   SetFont font1
   If foc=box Then r=255 : g=Rnd(130,230) : b=0 Else r=120 : g=120 : b=120
   Outline(prodTitle$(box),x,y-25,0,0,0,r,g,b)
   If box<20
    If fedProducer(fed)=box And fedProd(fed,box)<prodTime(box)
     SetFont font2
     Outline(fedProd(fed,box)+"/"+prodTime(box),x,y+5,50,50,150,255,255,255)
    EndIf
    SetFont font1
    If fedProd(fed,box)=0 And fedProducer(fed)<>box
     If foc=box Then r=255 : g=255 : b=255 Else r=150 : g=150 : b=150
     Outline(prodTime(box)+" weeks",x,y+10,0,0,0,r,g,b)
    EndIf
    If fedProd(fed,box)<prodTime(box)
     If foc=box Then r=105 : g=255 : b=105 Else r=50 : g=150 : b=50
     Outline("$"+GetFigure$(prodFee(box)),x,y+23,0,0,0,r,g,b)
    EndIf
   EndIf
   x=x+140
   If x>680 Then x=120 : y=y+80
  Next 
  ;description
  SetFont font1
  Color 190,190,210
  If foc>0 Then Text 400,515,Upper$(prodTitle$(foc))+": "+prodDesc$(foc),1,1
  ;proceed
  If optMouse=1 And MouseX()=>310 And MouseX()<490 And MouseY()=>538 And MouseY()<552 Then foc=0
  If foc=0 Then Color 155,0,0 Else Color 100,0,0
  Rect 310,538,190,17,1
  If foc=0 Then Color 255,0,0 Else Color 150,0,0
  Rect 310,538,190,17,0
  If foc=0 Color 255,150,0 Else Color 155,155,155
  Text 400,545,"PROCEED",1,1 
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"DIRECTION=Select production, ENTER=Proceed, ESC=Exit",1,1
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip	
  Screenshot()

 Wend
 If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
 FreeTimer(timer)
 SaveFeds()
 screen=1
End Function

;////////// 44. RESET MENU ///////////////////////////////////////////////////
Function ResetMenu()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 resYear=year
 resRosters=1
 resWrestlers=0
 resProds=0
 resHistory=0
 go=0 : gotim=0 : foc=1
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1)
	  If foc=6 Or foc=7 Then go=1
	 EndIf
	EndIf
	 
	If keytim=0 And gotim>10
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=10 : PlaySound sMenuBrowse
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=10 : PlaySound sMenuBrowse
	 If foc<1 Then foc=7
	 If foc>7 Then foc=1
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseClick(2) 
	  keytim=10 : PlaySound sMenuSelect
	  If foc=1 Then resYear=resYear-1
	  If foc=2 Then resRosters=resRosters-1
	  If foc=3 Then resWrestlers=resWrestlers-1
	  If foc=4 Then resProds=resProds-1
	  If foc=5 Then resHistory=resHistory-1
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1 Or MouseClick(1)
	  keytim=10 : PlaySound sMenuSelect
	  If foc=1 Then resYear=resYear+1
	  If foc=2 Then resRosters=resRosters+1
	  If foc=3 Then resWrestlers=resWrestlers+1
	  If foc=4 Then resProds=resProds+1
	  If foc=5 Then resHistory=resHistory+1
	 EndIf
	EndIf
	If resYear<1900 Then resYear=1900
	If resYear>2100 Then resYear=2100
	If resRosters>2 Then resRosters=0
	If resRosters<0 Then resRosters=2
	If resWrestlers>1 Then resWrestlers=0
	If resWrestlers<0 Then resWrestlers=1
	If resProds>1 Then resProds=0
	If resProds<0 Then resProds=1
	If resHistory>1 Then resHistory=0
	If resHistory<0 Then resHistory=1	
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  ;BOXES
  y=250
  For box=1 To 7
   If box=6 Then y=380
   ;left boxes
   If box<6 Then x=300 Else x=400
   If x=300 And optMouse=1 And MouseX()=>210 And MouseX()<590 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If x=400 And optMouse=1 And MouseX()=>310 And MouseX()<490 And MouseY()=>y-7 And MouseY()<y+7 Then foc=box
   If foc=box Then Color 155,0,0 Else Color 100,0,0
   Rect x-90,y-8,190,17,1
   If foc=box Then Color 255,0,0 Else Color 150,0,0
   Rect x-90,y-8,190,17,0
   ;right boxes
   If box<6
    x=x+200
    If foc=box Then Color 60,60,60 Else Color 20,20,20
    Rect x-90,y-8,190,17,1
    If foc=box Then Color 150,150,150 Else Color 100,100,100
    Rect x-90,y-8,190,17,0
   EndIf
   y=y+25
  Next
  ;TEXT
  SetFont font1
  If foc=1 Then Color 255,150,0 Else Color 155,155,155
  Text 300,250,"Starting Year",1,1
  If foc=1 Then Color 255,255,255 Else Color 155,155,155
  Text 500,250,resYear,1,1
  If foc=2 Then Color 255,150,0 Else Color 155,155,155
  Text 300,275,"Rosters",1,1
  If foc=2 Then Color 255,255,255 Else Color 155,155,155
  If resRosters=0 Then Text 500,275,"Scramble!",1,1
  If resRosters=1 Then Text 500,275,"Restore Originals",1,1
  If resRosters=2 Then Text 500,275,"Preserve Current",1,1
  If foc=3 Then Color 255,150,0 Else Color 155,155,155
  Text 300,300,"Wrestler Stats",1,1
  If foc=3 Then Color 255,255,255 Else Color 155,155,155
  If resWrestlers=0 Then Text 500,300,"Restore Originals",1,1
  If resWrestlers=1 Then Text 500,300,"Preserve Current",1,1 
  If foc=4 Then Color 255,150,0 Else Color 155,155,155
  Text 300,325,"Productions",1,1
  If foc=4 Then Color 255,255,255 Else Color 155,155,155
  If resProds=0 Then Text 500,325,"Reset",1,1
  If resProds=1 Then Text 500,325,"Preserve",1,1 
  If foc=5 Then Color 255,150,0 Else Color 155,155,155
  Text 300,350,"Title Histories",1,1
  If foc=5 Then Color 255,255,255 Else Color 155,155,155
  If resHistory=0 Then Text 500,350,"Reset",1,1
  If resHistory=1 Then Text 500,350,"Preserve",1,1 
  If foc=6 Then Color 255,150,0 Else Color 150,150,150
  Text 400,380,"RESET & CONTINUE",1,1
  If foc=7 Then Color 255,150,0 Else Color 150,150,150
  Text 400,405,"RESET & QUIT",1,1
  ;inst
  SetFont font1
  Color 100,100,100
  Text 400,580,"UP/DOWN=Select option, LEFT/RIGHT=Adjust value, ENTER=Proceed, ESC=Quit",1,1
  ;mouse cursor
  If optMouse=1
   If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 If go=-1
  PlaySound sMenuBack
  screen=8
 EndIf
 If go=1
  PlaySound sMenuGo
  Cls
   TileImage gFedTile
   DrawImage gFedLogo2,400,120
   SetFont font3
   Outline("Resetting...",400,300,150,0,0,200,200,200)
  Flip
  SaveOptions()
  ResetChars()
  ResetWorld()
  For count=1 To fedSize(1)
   charWorked(fedRoster(1,count))=1
  Next
  SaveAllChars()
  SaveFeds()
  SaveShows()
  If foc=6 Then onair=1 : gamestate=1 : screen=1 ;continue
  If foc=7 Then screen=0 ;quit
 EndIf
End Function

;////////// 45. Welcome Message ///////////////////////////////////////////////////
Function Welcome()
 ClsColor 0,0,0
 timer=CreateTimer(frate)
 go=0 : gotim=0
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1
	If gotim>20
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) Or KeyDown(keyEscape)
	  If keytim=0 Then gotim=gotim+200 : PlaySound sMenuSelect : keytim=8
	 EndIf
	EndIf
	If gotim>750 Then go=1
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  ;office
  DrawImage gOffice,400,320
  DrawImage gBodiesFlip,459,296,charBody2(20)-1
  DrawImage gHeadsFlip,461,292,charHead2(20)-1
  DrawImage gDesk,450,360
  ;options
  SetFont font2
  Color 255,255,255
  If gotim>20 And gotim<350
   Text 400,487,"Welcome to "+fedName$(1)+"!",1,1
   Text 400,515,"It seems you've risen to become owner of this fine company...",1,1
  EndIf
  If gotim>380 And gotim<710
   Text 400,487,"All that remains is to tell us about your character,",1,1
   Text 400,515,"then we can go out there and make the deal public...",1,1
  EndIf
  ;mouse cursor
  If optMouse=1
   If subfoc<>oldfoc Then oldfoc=subfoc : PlaySound sMenuBrowse 
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
 	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 PlaySound sMenuGo
 gamestate=0 : editing=1 : saver=2
 screen=3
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
  DrawImage gVs,400,400
  If viewing=1 Then DrawImage gTape,70,570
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
  ;date
  SetFont font1
  Color 205,205,207 : Text 100,100,"Segment "+segment,1,1
  Color 250,250,250 : Text 100,115,textWeek$(week)+" Week of "+textMonth$(month),1,1
  Color 220,220,220 : Text 100,130,year,1,1
  ;TEXT
  SetFont font2
  Color 255,Rnd(130,230),0
  Text 400,520,"Loading...",1,1
  If KeyDown(59) Then ShowRules()
End Function

;SCREENSHOT TAKER
Function Screenshot()
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf
End Function

;MOUSE CLICKER
Function MouseClick(button)
 value=0
 If optMouse=1 And MouseDown(button)=1 Then value=1
 Return value
End Function

;LOADING TAB
Function LoadingTab(message$)
 SetFont font3
 Outline("Loading...",400,450,150,0,0,200,200,200)
 Color 10,10,10 : Rect 310,482,190,17,1
 Color 50,50,50 : Rect 310,482,190,17,0 
 SetFont font1
 Outline(message$,400,490,30,30,40,150,150,150)
 Flip
End Function