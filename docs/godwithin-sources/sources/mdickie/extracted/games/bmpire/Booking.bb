;///////////////////////////// BOOKING MPIRE ////////////////////////////
;--------------------------- BOOKING FUNCTIONS ----------------------------

;////////////////////// 13. FEDERATION SELECT /////////////////////////////
Function FedSelect()
;fed access
For count=1 To 9
 fedAccess(count)=1
Next
If screenAgenda=3 Then fedAccess(7)=0 : fedAccess(8)=0 : fedAccess(9)=0 ;can't book minors
If screenAgenda=5 Or screenAgenda=6 Then fedAccess(9)=0 ;can't trade with dead!
If screenAgenda=6 Then fedAccess(gamFed)=0 ;can't sell to self!
If screenAgenda=4 Then fedAccess(gamFed)=0 ;can't preview self!
;FPS
period=1000/FPS
time=MilliSecs()-period
;ChannelPitch chSong,25000
;MAIN LOOP
chosen=0 : needed=1 : no_slots=9
keytim=0 : go=0 : gotim=0 : keytim=10 : foc=1 : oldfoc=foc
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) Then go=1
	 If go=1 And fedAccess(foc)=0
	  If keytim=0 Then PlaySound sNoNo : keytim=8
	  go=0
	 EndIf
	EndIf
	
	;assess editing access
	If screenAgenda=2 
	 If fedUnlocked(1)=1 And fedUnlocked(2)=1 And fedUnlocked(3)=1 And fedUnlocked(4)=1 And fedUnlocked(5)=1 And fedUnlocked(6)=1
      fedUnlocked(7)=1 : fedUnlocked(8)=1 : fedUnlocked(9)=1
     EndIf
	 For count=1 To 9
	  fedAccess(count)=fedUnlocked(count)
	 Next
	EndIf
	
	;CONFIGURE
	If keytim=0
	 If (KeyDown(203) Or JoyXDir()=-1) And FocComplies(1,3,3) Then foc=foc-1 : keytim=6 
	 If (KeyDown(205) Or JoyXDir()=1) And FocComplies(2,3,3) Then foc=foc+1 : keytim=6 
	 If (KeyDown(200) Or JoyYDir()=-1) And FocComplies(3,3,3) Then foc=foc-3 : keytim=6 
	 If (KeyDown(208) Or JoyYDir()=1) And FocComplies(4,3,3) Then foc=foc+3 : keytim=6 
     If foc<1 Then foc=1	
     If foc>9 Then foc=9	
	 ;editor fiddles
	 If screenAgenda=2 And fedAccess(foc)=1
	  If KeyDown(16) Then fedBank(foc)=fedBank(foc)-10000 : keytim=3 : PlaySound sMenuSelect
	  If KeyDown(17) Then fedBank(foc)=fedBank(foc)+10000 : keytim=3 : PlaySound sMenuSelect
	  If KeyDown(30) Then fedPop(foc)=fedPop(foc)-1 : keytim=3 : PlaySound sMenuSelect
	  If KeyDown(31) Then fedPop(foc)=fedPop(foc)+1 : keytim=3 : PlaySound sMenuSelect
	  If KeyDown(44) Then fedRep(foc)=fedRep(foc)-1 : keytim=3 : PlaySound sMenuSelect
	  If KeyDown(45) Then fedRep(foc)=fedRep(foc)+1 : keytim=3 : PlaySound sMenuSelect  
	  ;names
      If KeyDown(14)
       FlushKeys() : Locate 150,530 : Color 240,150,50
       fedName$(foc)=Input$("Enter the LONG name of this promotion: ")
       keytim=20 : gotim=0 : go=0
      EndIf
      If KeyDown(211)
 	   FlushKeys() : Locate 150,530 : Color 240,150,50
 	   fedShort$(foc)=Input$("Enter the SHORT name of this promotion: ")
 	   keytim=20 : gotim=0 : go=0
	  EndIf   
	 EndIf
	 ;reset locks cheat
	 If KeyDown(29) And KeyDown(19)
	  keytim=10 : PlaySound sCrowd(3)
	  For count=1 To 9
	   fedUnlocked(count)=0
	  Next
	 EndIf
	 ;unlock cheat
	 If KeyDown(29) And KeyDown(207)
	  keytim=10 : PlaySound sCrowd(7)
	  For count=1 To 9
	   fedUnlocked(count)=1
	  Next
	 EndIf
	 ;randomize rosters cheat!
	 If KeyDown(29) And KeyDown(15)
	  keytim=10 : PlaySound sCrowd(11)
	  For count=1 To 9
	   fedSize(count)=0
	  Next
	  For char=1 To no_chars
	   charFed(char)=Rnd(1,9)
	   If charFed(char)=8 And fedSize(8)=>15 Then charFed(char)=Rnd(1,7)
	   If charFed(char)=9 And fedSize(9)=>4 Then charFed(char)=Rnd(1,7)
	   If fedSize(charFed(char))>50 Then charFed(char)=Rnd(1,7)
	   fedSize(charFed(char))=fedSize(charFed(char))+1
	   fedRoster(charFed(char),fedSize(charFed(char)))=char
	  Next
	  For count=1 To 9
	   fedBooker(count)=fedRoster(count,1)
	   If count=<6
	    fedChampWorld(count)=fedRoster(count,2)
	    fedChampInter(count)=fedRoster(count,3)
	    fedChampTag1(count)=fedRoster(count,4)
	    fedChampTag2(count)=fedRoster(count,5)
	   EndIf
	  Next
	  If gamChar>0 And charFed(gamChar)<>gamFed 
       Trade(gamChar,charFed(gamChar),gamFed)
       fedBooker(gamFed)=gamChar
      EndIf
	 EndIf
	EndIf 
	If fedPop(foc)<1 Then fedPop(foc)=1
	If fedPop(foc)>99 Then fedPop(foc)=99
	If fedRep(foc)<1 Then fedRep(foc)=1
	If fedRep(foc)>99 Then fedRep(foc)=99
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,65
DrawFedProfile(foc,200,30)
;fed boxes
SetFont font1
x=0 : y=200
For cyc=1 To 9
 x=x+200
 If x>700 Then y=y+120 : x=200
 DrawImage gFed(cyc),x,y-11
 If fedAccess(cyc)=0 Then DrawImage gBlackout,x,y-11
 If foc=cyc Then DrawImage gMenuBox(12),x,y Else DrawImage gMenuBox(11),x,y
 If foc=cyc Then r=255 : g=Rnd(130,230) : b=0 Else r=160 : g=160 : b=160
 If screenAgenda<>2 Then Outline(fedName$(cyc),x,y+40,0,0,0,r,g,b)
 If screenAgenda=2 Then Outline(fedName$(cyc)+" ("+fedShort$(cyc)+")",x,y+40,0,0,0,r,g,b)
 ;mouse hotspot
 If MouseX()>x-90 And MouseX()<x+90 And MouseY()=>y-55 And MouseY()<y+55 Then foc=cyc
Next
;roster summary
If KeyDown(57) Or JoyDown(2) Or MouseDown(2)
 x=125 : ranger=fedSize(foc)
 If ranger>29 Then ranger=29
 For count=1 To ranger
  DrawImage charPhoto(fedRoster(foc,count)),x,500
  x=x+20 
 Next
EndIf
;inst
SetFont font1
Outline("CURSORS=Highlight federation, SPACE=Preview, ENTER=Select, ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
If screenAgenda=3 Or screenAgenda=5 Then DrawImage charPhoto(gamChar),MouseX(),MouseY()
If screenAgenda=6 Then DrawImage charPhoto(negChar),MouseX(),MouseY()
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
If screenAgenda=1 ;exhibition setup
 If go=-1 Then screen=1
 If go=1 Then fed=foc : screen=9
EndIf
If screenAgenda=2 ;editing
 If go=-1 Then screen=1
 If go=1 Then fed=foc : screen=7
EndIf
If screenAgenda=3 ;booking initiation
 If go=-1 Then screen=16 : gamChar=0
 If go=1 Then fed=foc : screen=17
EndIf
If screenAgenda=4 ;studying
 If go=-1 Then screen=17
 If go=1 Then fed=foc : screen=19
EndIf
If screenAgenda=5 ;buying
 If go=-1 Then screen=17
 If go=1 Then fed=foc : screen=19
EndIf
If screenAgenda=6 ;selling
 If go=-1 Then screen=19
 If go=1 Then fed=foc : screen=22 : negTopic=1
EndIf
;BOOKER SWITCH-OVER
If go=1 And screenAgenda=3
 ;prepare arena
 For count=1 To 15
  gamProduce(count)=1
 Next
 gamSchedule(GetDate())=1 : GenerateArena() : arenaCrowd=2 : arenaPreset=1
 gamArena=arenaPreset : gamAtmos=arenaAtmos : gamAttendance=(fedPop(fed)*fedPop(fed))*2
 gamCanvas=arenaCanvas : gamRopes=arenaRopes : gamMatting=arenaMatting
 gamSegments=0
 ;re-arrange bookers
 For count=1 To 6 
  While fedBooker(count)=gamChar 
   fedBooker(count)=fedRoster(count,Rnd(1,fedSize(count)))
  Wend
 Next
 ;prepare match
 matchPreset=1 : GetMatch() : matchPromo=50
 no_refs=0 : no_plays=2 : matchTimeLim=1
 pChar(1)=gamChar : pChar(2)=fedBooker(fed)
 For count=1 To playLim
  pControl(count)=0
 Next
 pControl(1)=3
 screen=3
EndIf
End Function

;DRAW FED STATS
Function DrawFedProfile(f,x,y)
 ;offset
 x=x+12 : y=y+5
 ;portraits
 If fedChampWorld(f)>0 Then DrawImage charPhoto(fedChampWorld(f)),x-139,y+38
 If fedBooker(f)>0 Then DrawImage charPhoto(fedBooker(f)),x-113,y+38
 Color 165,80,0 : Rect x-57,y+2,107,4,1
 Color 200,140,80 : Rect x-56,y+3,105,2,1
 ;header
 SetFont font2
 Outline(fedName$(f),x,y-3,0,0,0,255,180,0)
 ;highlighter
 If gotim=>20 And (screen=21 Or screen=25)
  Color 255,100,0
  If foc=1 Then Rect x-53,y+9,101,15,0
  If foc=2 Then Rect x-82,y+24,108,15,0
  If foc=3 Then Rect x-85,y+39,111,15,0
 EndIf
 ;stats
 SetFont font1
 OutlineStraight("Bank:",x-49,y+16,0,0,0,255,180,0)
 OutlineStraight("Popularity:",x-79,y+31,0,0,0,255,180,0)
 OutlineStraight("Reputation:",x-83,y+46,0,0,0,255,180,0)
 OutlineStraight("Booker:",x-61,y+61,0,0,0,255,180,0)
 OutlineStraight("Champion:",x-77,y+76,0,0,0,255,180,0)
 ;bank
 GetStatColour(fedOldBank(f),fedBank(f))
 redder=ColorRed()
 If redder=220 And fedBank(f)>0 And screen<>21 And screen<>25 Then Color 255,255,255
 OutlineStraight("$"+GetFigure$(fedBank(f)),x-16,y+16,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 ;pop
 GetStatColour(fedOldPop(f),fedPop(f))
 Outline(fedPop(f),x-7,y+31,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 r=ColorRed()-(ColorRed()/4)
 g=ColorGreen()-(ColorGreen()/4)
 b=ColorBlue()-(ColorBlue()/4)
 Outline("/",x+2,y+31,0,0,0,r,g,b)
 Outline(FedPotential(f),x+14,y+31,0,0,0,r,g,b)
 ;rep
 GetStatColour(fedOldRep(f),fedRep(f))
 Outline(fedRep(f),x-7,y+46,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
 r=ColorRed()-(ColorRed()/4)
 g=ColorGreen()-(ColorGreen()/4)
 b=ColorBlue()-(ColorBlue()/4)
 Outline("/100",x+13,y+46,0,0,0,r,g,b)
 ;leaders
 If fedBooker(f)>0 Then namer$=charName$(fedBooker(f)) Else namer$="Vacant"
 OutlineStraight(namer$,x-14,y+61,0,0,0,255,255,255)
 If fedChampWorld(f)>0 Then namer$=charName$(fedChampWorld(f)) Else namer$="Vacant" 
 OutlineStraight(namer$,x-14,y+76,0,0,0,255,255,255)
 ;roster breakdown
 OutlineStraight("Roster:",x+326,y+15,0,0,0,255,180,0)
 OutlineStraight(fedSize(f)+" wrestlers",x+370,y+15,0,0,0,255,255,255) 
 OutlineStraight("Ratio:",x+335,y+30,0,0,0,255,180,0)
 OutlineStraight(GetRatio(f,0)+" Faces vs "+GetRatio(f,1)+" Heels",x+370,y+30,0,0,0,255,255,255)
 OutlineStraight("Wages:",x+324,y+45,0,0,0,255,180,0)
 OutlineStraight("$"+GetFigure$(GetWages(f))+" per week",x+370,y+45,0,0,0,255,255,255) 
 OutlineStraight("Production:",x+302,y+60,0,0,0,255,180,0)
 If f=gamFed Then OutlineStraight("$"+GetFigure$(GetMaintenance(f))+" per week",x+370,y+60,0,0,0,255,255,255) 
 If f<>gamFed Then OutlineStraight("???",x+370,y+60,0,0,0,255,255,255) 
End Function

;CALCULATE FED POTENTIAL
Function FedPotential(f)
 value=65
 If f=gamFed
  If gamProduce(5)=1 Then value=value+5
  If gamProduce(6)=1 Then value=value+5
  If gamProduce(7)=1 Then value=value+5
  If gamProduce(8)=1 Then value=value+5
  If gamProduce(9)=1 Then value=value+5
  If gamProduce(10)=1 Then value=value+5
  If gamProduce(15)=1 Then value=value+5
 EndIf
 If f<>gamFed Then value=100
 Return value
End Function

;COUNT PRODUCTIONS
Function CountProduce()
 value=0
 For count=2 To 15
  If gamProduce(count)=1 Then value=value+1
 Next
 Return value
End Function

;COUNT AVAILABLE WRESTLERS
Function CountAvailable(f)
 value=0
 For count=1 To fedSize(f)
  If CharPresent(fedRoster(f,count))=1 Then value=value+1
 Next
 Return value
End Function

;COUNT TRAINING WRESTLERS
Function CountTrainees()
 value=0
 For count=1 To fedSize(gamFed)
  If charTraining(fedRoster(gamFed,count))>0 Then value=value+1
 Next
 Return value
End Function

;COUNT FACES/HEELS IN FED
Function GetRatio(f,style)
 value=0
 For count=1 To fedSize(f)
  If charHeel(fedRoster(f,count))=style Then value=value+1
 Next 
 Return value
End Function

;CALCULATE WAGES
Function GetWages(f)
 value=0
 For count=1 To fedSize(f)
  char=fedRoster(f,count)
  wager=charSalary(char)
  If charFed(char)=gamFed And gamProduce(2)=1 And charInjured(char)>0 Then wager=wager/2
  If charFed(char)=gamFed And gamProduce(3)=1 And charVacant(char)>0 Then wager=wager/2
  If charFed(char)=gamFed And gamProduce(4)=1 And charTraining(char)>0 Then wager=wager/2
  If char<>gamChar And charArrived(char)=1 Then value=value+wager
 Next
 Return value
End Function

;CALCULATE MAINTENANCE COSTS
Function GetMaintenance(f)
 value=0
 For count=2 To 15
  If gamProduce(count)=1 Then value=value+prodCost(count)
 Next
 Return value
End Function

;TRADE WRESTLER
Function Trade(char,source,target)
 ;find spot in current roster
 spot=0
 For count=1 To fedSize(source)
  If fedRoster(source,count)=char Then spot=count : Exit
 Next
 ;remove relationships
 charFriend(char)=0
 charEnemy(char)=0
 charManager(char)=0
 For count=1 To fedSize(source)
  If charFriend(fedRoster(source,count))=char Then charFriend(fedRoster(source,count))=0
  If charEnemy(fedRoster(source,count))=char Then charEnemy(fedRoster(source,count))=0
  If charManager(fedRoster(source,count))=char Then charManager(fedRoster(source,count))=0
 Next
 ;delete from source roster
 For count=spot To fedSize(source)-1
  fedRoster(source,count)=fedRoster(source,count+1)
 Next
 fedSize(source)=fedSize(source)-1
 ;add to target roster
 fedSize(target)=fedSize(target)+1
 fedRoster(target,fedSize(target))=char
 charFed(char)=target
 ;vacate title belts
 randy=Rnd(1,fedSize(source))
 If fedBooker(source)=char Then fedBooker(source)=0;fedRoster(source,randy)
 If fedChampWorld(source)=char Then fedChampWorld(source)=0;fedRoster(source,randy)
 If fedChampInter(source)=char Then fedChampInter(source)=0;fedRoster(source,randy)
 If fedChampTag1(source)=char Then fedChampTag1(source)=0;fedRoster(source,randy)
 If fedChampTag2(source)=char Then fedChampTag2(source)=0;fedRoster(source,randy)
 ;arrived status
 charArrived(char)=0 : charTraining(char)=0
 If target<>gamFed Or game=0 Or charVacant(char)=0 Then charArrived(char)=1
 SaveFeds()
 SaveChars()
End Function

;////////////////////// 16. SLOT SELECT /////////////////////////////
Function SlotSelect()
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
foc=1
keytim=0 : go=0 : gotim=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) Then go=1
	EndIf
	
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 ;: PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 ;: PlaySound sMenuSelect
	 If foc>2 Then foc=1
	 If foc<1 Then foc=2
	 If KeyDown(14) Then gamChar=0 : gamFed=0 : keytim=10 : PlaySound sTrash : SaveProgress()
	EndIf 
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,75
;slots
SetFont font1
y=275
If gamChar>0 Then DrawFedProfile(gamFed,200,y-48) : DrawImage gFed(gamFed),400,y-52
DrawBox(1,400,y,1,0)
DrawOption(1,400,y,"CONTINUE GAME","",0)
If gamChar>0 Then DrawImage gTape,320,y-15
DrawBox(2,400,y+100,1,0)
DrawOption(2,400,y+100,"START NEW GAME","",0)
;inst
Outline("UP/DOWN=Select slot, ENTER=Proceed, ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=1 : PlaySound sMenuBack Else PlaySound sMenuGo
If go=1 
 If foc=1 Then fed=gamFed : screen=17
 If foc=2 Or gamChar=0 Then gamChar=0 : saver=212 : screen=2 : screenAgenda=3
EndIf
End Function

;INITIALIZE CAREER
Function InitCareer()
 gamFed=fed
 If charFed(gamChar)<>gamFed Then Trade(gamChar,charFed(gamChar),gamFed)
 fedBooker(gamFed)=gamChar
 For count=1 To fedSize(fed)
  charTraining(fedRoster(fed,count))=0
 Next
 For count=1 To 15
  gamProduce(count)=0
 Next
 gamProducer=1 : gamVariable=0
 gamMission=0 : gamCompleted=0
 ;initial schedule
 gamWeek=1 : gamMonth=1
 gamYear=Int(Right$(CurrentDate$(),4))
 For count=1 To 12
  monther$=Mid$(CurrentDate$(),4,3)
  If monther$=Left$(textMonth$(count),3) Then gamMonth=count
 Next
 ResetSchedule(1)
 For count=1 To 48
  If count=<(gamMonth-1)*4 Then gamSchedule(count)=0 : gamResult(count)=-1
 Next
 gamEntertain=0 : gamHardcore=0
 showRank(fed)=10 : showOldRank(fed)=10
 SaveProgress()
End Function

;RESET CAREER SCHEDULE
Function ResetSchedule(start)
 dater=gamWeek-1
 For count=start To 48
  dater=dater+1
  If dater>4 Then dater=1
  If dater=4 Then gamSchedule(count)=2 Else gamSchedule(count)=1
  gamResult(count)=-1
 Next
End Function

;GENERATE ARENA
Function GenerateArena()
 ;location
 If fedPop(fed)=>70 Then arenaPreset=Rnd(-6,12) Else arenaPreset=Rnd(4,11)
 If arenaPreset<0 Then arenaPreset=Rnd(0,3)
 If fed=7 Then arenaPreset=7
 ;atmos
 arenaAtmos=Rnd(-6,no_atmos-1)
 If arenaAtmos<0 Or arenaAtmos=12 Then arenaAtmos=Rnd(-2,4)
 If arenaAtmos<0 Then arenaAtmos=0
 If arenaPreset=9 Or arenaPreset=10 Or arenaPreset=11 Then arenaAtmos=8
 ;crowd
 arenaCrowd=0
 If fedPop(fed)=>40 Then arenaCrowd=1
 If fedPop(fed)=>70 Then arenaCrowd=2
 ;ring
 arenaCanvas=Rnd(0,3)
 arenaMatting=Rnd(0,4)
 randy=Rnd(0,1)
 If randy=0 Then arenaMatting=Rnd(2,3)
 ;specific ropes
 If fed=1 ;FO
  randy=Rnd(0,1) 
  If randy=0 Then arenaRopes=1
  If randy=1 Then arenaRopes=5
 EndIf
 If fed=2 Then arenaRopes=Rnd(0,3) ;AAW
 If fed=3 Then arenaRopes=6 ;UKW
 If fed=4 Then arenaRopes=Rnd(3,5) ;RSP
 If fed=5 ;MLG
  randy=Rnd(0,2) 
  If randy=0 Then arenaRopes=3
  If randy>0 Then arenaRopes=7
 EndIf
 If fed=6 ;SLL
  randy=Rnd(0,3) 
  If randy=0 Then arenaRopes=1
  If randy=1 Then arenaRopes=4
  If randy=>2 Then arenaRopes=8
 EndIf
 If fed=7 Then arenaRopes=Rnd(3,4)
 If fed=8 Then arenaRopes=0
 If fed=9 Then arenaRopes=3
 If gamSchedule(GetDate())=>3 ;international
  randy=Rnd(0,1)
  If randy=0 Then arenaRopes=0
  If randy=1 Then arenaRopes=3
  arenaCanvas=4
 EndIf
End Function

;CONSTRUCT ARENA
Function ConstructArena()
 ;base
 arenaPreset=gamArena
 arenaAtmos=gamAtmos
 arenaCanvas=gamCanvas
 arenaRopes=gamRopes
 arenaMatting=gamMatting
 ;attendance
 arenaCrowd=0
 If gamAttendance=>500 Then arenaCrowd=1
 If gamAttendance=>5000 Then arenaCrowd=2
 ;apron
 arenaApron=1
 If gamSchedule(GetDate())=2 Then arenaApron=2
 If gamSchedule(GetDate())=3 Then arenaApron=3
 If gamSchedule(GetDate())=4 Then arenaApron=4
 If gamSchedule(GetDate())=>5 Then arenaApron=5
End Function 

;////////////////////// 17. CAREER CALENDAR /////////////////////////////
Function Calendar()
fed=gamFed : screenAgenda=0
matchPreset=2 : GetMatch()
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
scroller=700-(gamMonth*230)
keytim=0 : go=0 : gotim=0 : foc=1
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) 
	  go=1
	  If foc=1 And (gamSchedule(GetDate())=0 Or gamSchedule(GetDate())=>5 Or gamSegments=>10)
	   go=0
	   If keytim=0 Then PlaySound sNoNo : keytim=10
	  EndIf
	 EndIf
	EndIf
	
	;Option browsing
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1
	  If foc<>1 And foc<>5 Then foc=foc-1 : keytim=6
	 EndIf
	 If KeyDown(208) Or JoyYDir()=1 
	  keytim=6
	  If foc=4 Then foc=9 Else foc=foc+1
	 EndIf
	 If KeyDown(203) Or JoyXDir()=-1
	  If foc=>5 And foc=<8 Then foc=foc-4 : keytim=6
	 EndIf
	 If KeyDown(205) Or JoyXDir()=1
	  If foc=>1 And foc=<4 Then foc=foc+4 : keytim=6
	 EndIf
	EndIf
	If foc<1 Then foc=1
	If foc>10 Then foc=10
	
	;cheats
	If KeyDown(29) And KeyDown(23) And keytim=0
	 PlaySound sCrowd(7) : keytim=10
	 Repeat 
	  gamSchedule(GetDate())=Rnd(5,10)
	 Until gamSchedule(GetDate())-4<>gamFed
	EndIf
	
	;browse schedule
	If foc=9
	 If KeyDown(203) Or JoyXDir()=-1 Then scroller=scroller+15 : scrolltim=50
	 If KeyDown(205) Or JoyXDir()=1 Then scroller=scroller-15 : scrolltim=50
	EndIf
	;scroller=scroller+MouseXSpeed()
	;auto scrolling
	scrolltim=scrolltim-1
	If scrolltim<1 Then scrolltim=0
	If scrolltim=0 
	 scrollT=470-(gamMonth*230) 
	 If scroller<scrollT Then scroller=scroller+10
	 If scroller>scrollT Then scroller=scroller-10
	EndIf
	If scroller>240 Then scroller=240
	If scroller<-2290 Then scroller=-2290
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gFed(fed),400,75
DrawFedProfile(fed,200,30)
;DATE LINE
SetFont font1
x=0 : y=189 : dater=0 : monther=1
For cyc=1 To 48
 dater=dater+1
 If dater>4 Then dater=1 : monther=monther+1
 If dater=1 Then x=x+80 Else x=x+50
 ;highlighter
 If cyc=GetDate()
  Color 255,Rnd(100,200),0
  Oval (x-20)+scroller,y-20,40,40,0
  Oval (x-19)+scroller,y-19,38,38,0
  DrawImageRect charPhoto(gamChar),x+scroller,y-15,0,0,70,55
 EndIf
 ;result
 If gamSchedule(cyc)=>0 And gamSchedule(cyc)=<4 Then DrawImage gDate(gamSchedule(cyc)),x+scroller,y
 If gamSchedule(cyc)=>5 Then DrawImage gDate(5),x+scroller,y
 If cyc<GetDate() And gamSchedule(cyc)>0
  If gamResult(cyc)>-1 And gamResult(cyc)=<2 Then DrawImage gLose,x+scroller,y
  If gamResult(cyc)=>3 Then DrawImage gWin,x+scroller,y
 EndIf
 If gamMission>0 And gamMissTime=cyc Then DrawImage charPhoto(62),x+scroller,y-5
 ;month boxes
 If dater=1 
  If gamMonth=monther
   DrawImage gMenuBox(5),(x+75)+scroller,y+45
   Color 75,75,75
   Text (x+75)+scroller,y+45,textMonth$(monther),1,1
   Outline(textWeek$(gamWeek)+" of "+textMonth$(gamMonth)+" "+gamYear,(x+75)+scroller,y+70,100,50,0,255,220,200)
  Else
   DrawImage gMenuBox(6),(x+75)+scroller,y+45
   Color 0,0,0
   Text (x+75)+scroller,y+45,textMonth$(monther),1,1
  EndIf
 EndIf
Next
;night summary
NightBreakdown(305,0)
;options
SetFont font1
y=368
DrawBox(1,308,y,1,0)
DrawOption(1,308,y,"BOOK MATCH","",0)
DrawBox(2,308,y+35,1,0)
DrawOption(2,308,y+35,"EDIT ROSTER","",0)
DrawBox(3,308,y+70,1,0)
DrawOption(3,308,y+70,"TRAINING","",0)
DrawBox(4,308,y+105,1,0)
DrawOption(4,308,y+105,"PRODUCTION","",0)
DrawBox(5,492,y,1,0)
DrawOption(5,492,y,"STUDY ROSTERS","",0)
DrawBox(6,492,y+35,1,0)
DrawOption(6,492,y+35,"WORLD DATABASE","",0)
DrawBox(7,492,y+70,1,0)
DrawOption(7,492,y+70,"BUY TALENT","",0)
DrawBox(8,492,y+105,1,0)
DrawOption(8,492,y+105,"SELL TALENT","",0)
DrawBox(9,400,y+146,1,0)
namer$="END NIGHT"
If gamSchedule(GetDate())=>5 And gamSegments=0 Then namer$="PLAY ROUND 1"
If gamSchedule(GetDate())=>5 And gamSegments=1 Then namer$="PLAY ROUND 2"
If gamSchedule(GetDate())=>5 And gamSegments=2 Then namer$="PLAY ROUND 3"
DrawOption(9,400,y+146,namer$,"",0)
DrawBox(10,400,y+181,1,0)
DrawOption(10,400,y+181,"SAVE & EXIT","",0)
;inst
Outline("CURSORS=Select option, ENTER=Proceed, ESC=Exit",400,582,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=-1 Then screen=1 : PlaySound sMenuBack
If go=1 
 PlaySound sMenuGo
 If foc=1 Then screen=9 : screenAgenda=0 ;match
 If foc=2 Then screen=7 : screenAgenda=0 ;edit
 If foc=3 Then screen=19 : screenAgenda=7 ;training
 If foc=4 Then screen=30 ;production
 If foc=5 Then screen=13 : screenAgenda=4 ;study
 If foc=6 Then screen=29 ;database
 If foc=7 Then screen=13 : screenAgenda=5 ;buy
 If foc=8 Then screen=19 : screenAgenda=6 ;sell
 If foc=9 Then screen=21 ;end night
 If foc=10 Then SaveProgress() : screen=1 ;save & exit
EndIf
;interpromotionals!
If go=1 And foc=9
 fedder=gamSchedule(GetDate())-4 
 If gamSchedule(GetDate())=>5 And gamSegments=<2
  If gamSegments=0 ;inter bout
   matchPreset=2 : GetMatch() : matchPromo=12 : matchTimeLim=0
   pChar(1)=fedChampInter(fed) : pChar(2)=fedChampInter(fedder)
  EndIf
  If gamSegments=1 ;tag bout
   matchPreset=10 : GetMatch() : matchPromo=53 : matchTimeLim=0
   pChar(1)=fedChampTag1(fed) : pChar(2)=fedChampTag2(fed)
   pChar(3)=fedChampTag1(fedder) : pChar(4)=fedChampTag2(fedder)
  EndIf
  If gamSegments=2 ;world bout
   matchPreset=2 : GetMatch() : matchPromo=12 : matchTimeLim=0
   pChar(1)=fedChampWorld(fed) : pChar(2)=fedChampWorld(fedder)
  EndIf
  Repeat ;get ref
   newbie=Rnd(1,no_chars)
  Until charFed(newbie)<>gamFed And charFed(newbie)<>fedder
  pChar(no_wrestlers+1)=newbie
  For count=1 To playLim ;reset controls
   pControl(count)=0
  Next
  pControl(1)=3
  screen=3
 EndIf
 ;final round meeting
 If gamSchedule(GetDate())=>5 And gamSegments=3 
  negChar=fedBooker(fedder) : negTopic=70 : screen=23
 EndIf
EndIf
End Function

;CALCULATE WEEK FROM DATE
Function GetDate()
 If game=1 Then value=((gamMonth-1)*4)+gamWeek Else value=0
 Return value
End Function

;DRAW OFFICE SCENE
Function DrawOffice(char,y)
 DrawImage gOffice,400,y
 If fedBooker(fed)>0 Then DrawImage charPhoto(fedBooker(fed)),460,y+8
 DrawImage gDesk,450,y+42
 If char>0 And char<>fedBooker(fed) And charFed(char)<>9 Then DrawImage charPhoto(char),330,y+15
End Function

;RESET OLD VALUES
Function ResetOldValues(char)
 charOldPop(char)=charPop(char)
 charOldStr(char)=charStr(char)
 charOldSkl(char)=charSkl(char)
 charOldAgl(char)=charAgl(char)
 charOldStam(char)=charStam(char)
 charOldCharm(char)=charCharm(char)
 charOldTough(char)=charTough(char)
 charOldHap(char)=charHap(char) 
 charOldRep(char)=charRep(char)
End Function

;CHECK MODEL COMPATIBILITY
Function ModelType(model)
 value=model
 If model=3 Or model=9 Then value=2 ;consistent normal
 If model=8 Then value=7 ;consistent female
 Return value
End Function

;HOLDING ANY TITLES?
Function TitleHolder(char)
 champ=0
 If fedChampTag1(charFed(char))=char Or fedChampTag2(charFed(char))=char Then champ=3
 If fedChampInter(charFed(char))=char Then champ=2
 If fedChampWorld(charFed(char))=char Then champ=1
 Return champ
End Function

;CHARACTER UNAVAILABLE?
Function CharBusy(char)
 value=0
 ;prevent absent players
 If game=1 And screen=6
  If charInjured(char)>1 Or charVacant(char)>0 Then value=1
 EndIf
 ;prevent buying bookers
 If game=1 And screenAgenda=5 And fedBooker(charFed(char))=char Then value=1
 ;prevent renewing contracted wrestlers
 If game=1 And screenAgenda=5 And charContract(char)>1 And charFed(char)=gamFed Then value=1
 ;prevent selling when unavailable
 If game=1 And screenAgenda=6 And (char=gamChar Or charArrived(char)=0) Then value=1
 ;prevent absent players from training
 If game=1 And screenAgenda=7
  If charInjured(char)>0 Or charVacant(char)>0 Or (CountTrainees()=>10 And charTraining(char)=0)
   value=1
  EndIf
 EndIf
 ;override for editing
 If game=0 Or screenAgenda=2 Then value=0
 Return value
End Function

;////////////////////// 21. END NIGHT /////////////////////////////
Function EndNight()
fed=gamFed
;reset old values
fedOldBank(fed)=fedBank(fed)
If gamSchedule(GetDate())<5 Then fedOldPop(fed)=fedPop(fed)
fedOldRep(fed)=fedRep(fed)
;calculate income
If gamSchedule(GetDate())=>2 Then gamTicket=15 Else gamTicket=15
If gamSchedule(GetDate())=>5 Then gamAttendance=gamAttendance/2
If gamSchedule(GetDate())=0 Then gamAttendance=0
gamIncome=gamAttendance*gamTicket
gamMerchandise=Rnd(gamAttendance/8,gamAttendance/4)
gamMerchandise=gamMerchandise*10
If gamSegments=0 Or gamSchedule(GetDate())=3 Or gamSchedule(GetDate())=4
 gamIncome=0 : gamMerchandise=0 ;refund no shows!
EndIf
gamProfit=gamIncome+gamMerchandise
;calculate expenses
costWages=GetWages(fed)
costMaintain=GetMaintenance(fed)
gamProfit=gamProfit-(costWages+costMaintain)
fedNewBank(fed)=fedBank(fed)+gamProfit
;calculate pop effects
fedNewPop(fed)=fedPop(fed)
If gamSchedule(GetDate())<5
 If NightRating()=1 
  If gamSchedule(GetDate())=0 Then fedNewPop(fed)=fedNewPop(fed)-Rnd(0,1)
  If gamSchedule(GetDate())>0 And fedPop(fed)>50 Then fedNewPop(fed)=fedNewPop(fed)-Rnd(1,5)
  If gamSchedule(GetDate())>0 And fedPop(fed)=<50 Then fedNewPop(fed)=fedNewPop(fed)-Rnd(1,2)
 EndIf
 If NightRating()=2 And fedPop(fed)>50 Then fedNewPop(fed)=fedNewPop(fed)-Rnd(1,2)
 If NightRating()=2 And fedPop(fed)=<50 Then fedNewPop(fed)=fedNewPop(fed)-Rnd(0,1)
 If NightRating()=3 And fedPop(fed)=>90 Then fedNewPop(fed)=fedNewPop(fed)-Rnd(0,1) 
 If NightRating()=3 And fedPop(fed)>50 And fedPop(fed)<90 Then fedNewPop(fed)=fedNewPop(fed)+Rnd(0,1)
 If NightRating()=3 And fedPop(fed)=<50 Then fedNewPop(fed)=fedNewPop(fed)+1 
 If NightRating()=4 Then fedNewPop(fed)=fedNewPop(fed)+Rnd(1,2)
 If NightRating()=5 Then fedNewPop(fed)=fedNewPop(fed)+Rnd(1,5)
 If gamSchedule(GetDate())=>2 And NightRating()=>3 Then fedNewPop(fed)=fedNewPop(fed)+Rnd(0,1)
 If gamSchedule(GetDate())=>3 And fedNewPop(fed)<fedPop(fed) Then fedNewPop(fed)=fedPop(fed)
EndIf
;rep effects
fedNewRep(fed)=fedRep(fed)
If gamSegments>0
 If NightContent()=1 And gamSegments>1 Then fedNewRep(fed)=fedNewRep(fed)+Rnd(1,3)
 If NightContent()=2 And fedRep(fed)=<50 Then fedNewRep(fed)=fedNewRep(fed)+Rnd(0,1)
 If NightContent()=2 And fedRep(fed)>50 Then fedNewRep(fed)=fedNewRep(fed)-Rnd(0,1)
 If NightContent()=3 Then fedNewRep(fed)=fedNewRep(fed)-Rnd(1,2)
 If NightContent()=4 Then fedNewRep(fed)=fedNewRep(fed)-Rnd(2,3)
 If NightContent()=5 Then fedNewRep(fed)=fedNewRep(fed)-Rnd(2,5)
 If gamSchedule(GetDate())=3 Or gamSchedule(GetDate())=4 Then fedNewRep(fed)=fedRep(fed)+Rnd(1,5)
EndIf
If fedNewRep(fed)=<30 And fedNewRep(fed)<fedRep(fed)-1 Then fedNewRep(fed)=fedRep(fed)-1
If fedNewRep(fed)=>90 And fedNewRep(fed)>fedRep(fed)+1 Then fedNewRep(fed)=fedRep(fed)+1
;check limits
CheckFedLimits(fed)
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
keytim=0 : go=0 : gotim=0 : foc=1
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 AlterFedStats(fed)
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) Or KeyDown(keyEscape)
	  If foc<11 Then keytim=keytim-8 
	  If foc=11 And keytim=0 Then go=1
	 EndIf 
	EndIf
	;cheat!
	If KeyDown(207) Then fedPop(fed)=99
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gFed(fed),400,75;DrawImage gLogo2,400,75
;results
NightBreakdown(162,0)
;office
DrawFedProfile(fed,200,30)
DrawOffice(gamChar,300)
;date
SetFont font2
Outline(textWeek$(gamWeek)+" of "+textMonth$(gamMonth)+" "+gamYear,400,424,100,50,0,255,240,200)
;breakdown
x=405 : y=465
SetFont font1
Color 255,180,0
Text x-74,y-15,"Attendance:"
Text x-49,y,"Income:"
Text x-80,y+15,"Merchandise:"
Text x-47,y+35,"Wages:"
Text x-69,y+50,"Production:"
Text x-39,y+70,"Profit:"
Color 255,255,255
Text x,y-15,GetFigure$(gamAttendance)+" (x $"+gamTicket+")"
Text x,y+15,"$"+GetFigure$(gamMerchandise)
Text x,y+35,"$"+GetFigure$(costWages)
Text x,y+50,"$"+GetFigure$(costMaintain)
If gamProfit=<0 Then Color 220,100,100 Else Color 100,220,100
Text x,y+70,"$"+GetFigure$(gamProfit)
;income display
shower=0 : Color 255,255,255
If gamSegments=0 And gamAttendance>0 Then shower=1 : Color 200,50,0
If gamSchedule(GetDate())=3 Or gamSchedule(GetDate())=4 Then shower=2 : Color 200,150,200
If shower=0 Then Text x,y,"$"+GetFigure$(gamIncome)
If shower=1 Then Text x,y,"REFUNDED!"
If shower=2 Then Text x,y,"DONATED"
;underlines
Color 255,100,0
Line x-85,y+32,x+70,y+32
Line x-85,y+67,x+70,y+67
;inst
SetFont font1
Outline("ENTER/ESC=Proceed",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
;calculate financial success
gamSuccess=0
If gamSchedule(GetDate())=1 And gamProfit<0 Then gamSuccess=-1 : gamResult(GetDate())=2
If gamSchedule(GetDate())=1 And gamProfit=>0 Then gamSuccess=1
;save result & proceed
gamResult(GetDate())=NightRating()
If fedPop(fed)<fedOldPop(fed) Then gamResult(GetDate())=2
SaveProgress()
screen=27
End Function

;CALCULATE NIGHT'S ENTERTAINMENT
Function NightAverage()
 value=0 : divider=gamSegments
 If divider<6 Then divider=6
 If divider>0 Then value=gamEntertain/divider
 Return value
End Function

;CALCULATE NIGHT'S RATING
Function NightRating()
 value=1 : score=NightAverage()
 If score=>140 Then value=2
 If score=>230 Then value=3
 If score=>300 Then value=4
 If score=>360 Then value=5
 If gamSchedule(GetDate())=>5 Then value=2+gamSegments
 If value>5 Then value=5
 Return value
End Function

;CALCULATE NIGHT'S CONTENT
Function NightContent()
 value=1 : score=0
 If gamSegments>0 Then score=gamHardcore/gamSegments
 If score=>5 Then value=2
 If score=>10 Then value=3
 If score=>18 Then value=4
 If score=>30 Then value=5
 Return value
End Function

;NIGHT BREAKDOWN
Function NightBreakdown(y,style) ;0=night, 1=match
 Color 80,80,80 : Rect 355,y-12,91,25,0
 Color 150,150,150 : Rect 357,y-10,87,21,0
 SetFont font1
 If style=0
  Outline(gamSegments+" SEGMENTS",402,y,60,0,0,180,0,0)
  DrawImage gStar(NightRating()),300,y
  DrawImage gSkull(NightContent()),500,y
 EndIf
 If style=1
  Outline("SEGMENT "+gamSegments,402,y,60,0,0,180,0,0)
  DrawImage gStar(MatchRating()),300,y
  DrawImage gSkull(MatchContent()),500,y
 EndIf
End Function

;////////////////////// 28. DELAY NEW NIGHT /////////////////////////////
Function NightDelay()
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
keytim=0 : go=0 : gotim=0 : x1=0 : x2=800
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
    gotim=gotim+1
	If KeyDown(keyProceed) Or KeyDown(keyEscape) Or JoyDown(1) Or MouseDown(1)
	 If gotim>15 Then go=1
	EndIf
	If gotim>500 Then go=1 
	If x1<400 Then x1=x1+16
	If x2>400 Then x2=x2-16
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo1,400,275
;date
SetFont font3
Outline("New Night",x1,425,90,40,90,230,185,195)
SetFont font2
Outline(textWeek$(gamWeek)+" of "+textMonth$(gamMonth)+" "+gamYear,x2,450,60,60,90,240,240,245)
;inst
SetFont font1
Outline("Press ENTER/ESC to proceed...",400,580,0,0,0,85,85,85)
;Outline("Press ENTER to proceed...",400,580,0,0,0,255,Rnd(130,230),0)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
fed=1 : screen=25
End Function

;//////////////// NEW NIGHT PROCESS ///////////////////////////
Function NewNight()
 ;advance date
 gamWeek=gamWeek+1
 If gamWeek>4 Then gamMonth=gamMonth+1 : gamWeek=1
 If gamMonth>12 
  gamYear=gamYear+1 : gamMonth=1
  For char=1 To no_chars ;age characters
   If charFed(char)=<7
    charAge(char)=charAge(char)+1
   EndIf
  Next
  ResetSchedule(1)
 EndIf
 gamSegments=0 : gamEntertain=0 : gamHardcore=0
 If gamMission>0 And GetDate()>gamMissTime Then gamMission=0
 ;UNIVERSAL WRESTLER DEVELOPMENTS
 For char=1 To no_chars
  ;clock availability
  charOldVacant(char)=charVacant(char)
  charVacant(char)=charVacant(char)-1
  If charVacant(char)<0 Then charVacant(char)=0
  If charVacant(char)=0 And charFed(char)<>gamFed Then charArrived(char)=1
  ;clock contracts
  If charArrived(char)=1 Then charContract(char)=charContract(char)-1
  If charContract(char)<0 Then charContract(char)=0
  If charFed(gamChar)=7 Then charSalary(char)=0 : charContract(char)=0
  ;health issues
  charOldInjured(char)=charInjured(char)
  charInjured(char)=charInjured(char)-1
  If charInjured(char)<0 Then charInjured(char)=0
  If charInjured(char)=0 Then charHealth(char)=charHealth(char)+Rnd(50,150)
  If charHealth(char)>200 Then charHealth(char)=200
  If charInjured(char)>1 Then charHealth(char)=0
  If charFed(char)=9 Then charInjured(char)=0
  ;training developments
  ResetOldValues(char)
  If charInjured(char)>0 Or charVacant(char)>0 Or charFed(char)<>gamFed Then charTraining(char)=0
  If charTraining(char)>0 And charHealth(char)>charStam(char) Then charHealth(char)=charStam(char)
  range1=1 : range2=charRep(char)/17
  If range2<1 Then range2=1
  If charAge(char)=>optOldAge And charTraining(char)<>5 Then range1=0 : range2=0
  If charTraining(char)=1 Then charStr(char)=charStr(char)+Rnd(range1,range2)
  If charTraining(char)=2 Then charSkl(char)=charSkl(char)+Rnd(range1,range2)
  If charTraining(char)=3 Then charAgl(char)=charAgl(char)+Rnd(range1,range2)
  If charTraining(char)=4 Then charStam(char)=charStam(char)+Rnd(range1,range2)
  If charTraining(char)=5 Then charCharm(char)=charCharm(char)+Rnd(range1,range2)
  If charTraining(char)=6 Then charTough(char)=charTough(char)+Rnd(range1,range2)
  If charTraining(char)=7 And range2>0
   For count=1 To (charRep(char)/15)
    randy=Rnd(0,6)
    If randy=1 Then charStr(char)=charStr(char)+1
    If randy=2 Then charSkl(char)=charSkl(char)+1
    If randy=3 Then charAgl(char)=charAgl(char)+1
    If randy=4 Then charStam(char)=charStam(char)+1
    If randy=5 Then charCharm(char)=charCharm(char)+1
    If randy=6 Then charTough(char)=charTough(char)+1
   Next
  EndIf
  ;simulate match
  randy=Rnd(0,2)
  If randy=0 And charFed(char)<>gamFed And charFed(char)=<7 And charHealth(char)>100 And charInjured(char)=0
   charHealth(char)=charHealth(char)-Rnd(0,200)
   randy=Rnd(0,1)
   If randy=0 
    charPop(char)=charPop(char)+Rnd(-1,1)
    charHap(char)=charHap(char)+Rnd(-1,1)
    If TitleHolder(char)=1 Then charPop(char)=charPop(char)+Rnd(0,1) : charHap(char)=charHap(char)+Rnd(0,1)
   EndIf
   If charAge(char)<optOldAge Then range=2 Else range=0
   randy=Rnd(0,2)
   If randy=0 Then charStr(char)=charStr(char)+Rnd(-1,range)
   randy=Rnd(0,2)
   If randy=0 Then charSkl(char)=charSkl(char)+Rnd(-1,range)
   randy=Rnd(0,2)
   If randy=0 Then charAgl(char)=charAgl(char)+Rnd(-1,range)
   randy=Rnd(0,2)
   If randy=0 Then charStam(char)=charStam(char)+Rnd(-1,range)
   randy=Rnd(0,2)
   If randy=0 Then charCharm(char)=charCharm(char)+Rnd(-1,2)
   randy=Rnd(0,2)
   If randy=0 Then charTough(char)=charTough(char)+Rnd(-1,range)
   randy=Rnd(0,1)
   If randy=0 Then charRep(char)=charRep(char)+Rnd(-1,2)
   randy=Rnd(0,charTough(char)) 
   If randy=<2 ;injury?
    charInjured(char)=Rnd(1,12) : charStr(char)=charStr(char)-1
    charSkl(char)=charSkl(char)-1 : charAgl(char)=charAgl(char)-1
    charStam(char)=charStam(char)-1 : charTough(char)=charTough(char)-1
    charHap(char)=charHap(char)-1
   EndIf 
   randy=Rnd(0,100)
   If randy=0 And GetRatio(charFed(char),0)<GetRatio(charFed(char),1) Then charHeel(char)=0 ;turn face
   If randy=0 And GetRatio(charFed(char),0)>GetRatio(charFed(char),1) Then charHeel(char)=1 ;turn heel
  EndIf
  ;check
  CheckStatLimits(char)
 Next
 ;FED DEVELOPMENTS
 fedBooker(gamFed)=gamChar
 For fed=1 To 9
  ;store old values
  fedOldBank(fed)=fedBank(fed)
  fedOldPop(fed)=fedPop(fed)
  fedOldRep(fed)=fedRep(fed)
  ;stat fluctuations
  If fed=<6 And fed<>gamFed
   randy=Rnd(0,3)
   If randy=<1 Then fedPop(fed)=fedPop(fed)+Rnd(-2,2)
   If randy=2 Then fedRep(fed)=fedRep(fed)+Rnd(-2,3) 
   randy=Rnd(0,2)
   If randy=0
    casher=Rnd(-20,50)
    casher=casher*50
    fedBank(fed)=fedBank(fed)+casher
   EndIf
  EndIf
  fedBank(fed)=RoundOff(fedBank(fed),10)
  ;no champs in minors
  If fed=>7 Then fedChampWorld(fed)=0 : fedChampInter(fed)=0 : fedChampTag1(fed)=0 : fedChampTag2(fed)=0
  If charFed(fedBooker(fed))<>fed Then fedBooker(fed)=0
  If charFed(fedChampWorld(fed))<>fed Then fedChampWorld(fed)=0
  If charFed(fedChampInter(fed))<>fed Then fedChampInter(fed)=0
  If charFed(fedChampTag1(fed))<>fed Then fedChampTag1(fed)=0
  If charFed(fedChampTag2(fed))<>fed Then fedChampTag2(fed)=0 
 Next
 ;proceed
 SaveChars()
 SaveProgress()
 screen=28
End Function

;////////////////////// 27. TV Ratings /////////////////////////////
Function TV_Ratings()
;store old values
For count=1 To 10
 If count=<6 Then showOldPop(count)=fedOldPop(count) Else showOldPop(count)=showPop(count)
 showOldRank(count)=showRank(count)
Next
;update ratings
For count=1 To 10
 If count=<6
  showName$(count)=fedName$(count)
  showPop(count)=fedPop(count)
 EndIf
 If count=>7 Then showPop(count)=showPop(count)+Rnd(-3,3)
 If showPop(count)<1 Then showPop(count)=1
 If showPop(count)>99 Then showPop(count)=99
 showRank(count)=0
Next
;find rankings
For count=1 To 10
 hi=0 : leader=0
 For cyc=1 To 10
  If showPop(cyc)>hi And showRank(cyc)=0 Then hi=showPop(cyc) : leader=cyc 
 Next
 showRanking(count)=leader : showRank(leader)=count
Next
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
go=0 : gotim=0 : keytim=10 : showTim=220
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	showTim=showTim-1
	If showTim<1 Then showTim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Or KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) 
	  If showTim>0 And keytim=0 Then showTim=showTim-20 : keytim=10 : PlaySound sMenuSelect
	  If showTim=0 And keytim=0 Then go=1
	 EndIf
	EndIf
	;react
	If showTim=200 Then PlaySound sMenuBrowse : PlaySound sCrowd(Rnd(4,6))
	If showTim=180 Then PlaySound sMenuBrowse : PlaySound sCrowd(Rnd(4,6))
	If showTim=160 Then PlaySound sMenuBrowse : PlaySound sCrowd(Rnd(4,6))
	If showTim=140 Then PlaySound sMenuBrowse : PlaySound sCrowd(Rnd(4,6))
	If showTim=120 Then PlaySound sMenuBrowse : PlaySound sCrowd(Rnd(4,6)) 
	If showTim=100 Then PlaySound sMenuBrowse : PlaySound sCrowd(Rnd(4,6))
	If showTim=80 Then PlaySound sMenuBrowse : PlaySound sCrowd(Rnd(4,6))
	If showTim=60 Then PlaySound sMenuBrowse : PlaySound sCrowd(2)
	If showTim=40 Then PlaySound sMenuBrowse : PlaySound sCrowd(2)
	If showTim=20 Then PlaySound sMenuBrowse : PlaySound sCrowd(7)
	If showTim=5 Then PlaySound sCrowd(10) 
	;reset
	If KeyDown(29) And KeyDown(19) And keytim=0 
	 PlaySound sTrash : keytim=10
	 showPop(7)=55 : showPop(8)=65 : showPop(9)=85 : showPop(10)=75
	EndIf   
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gLogo2,400,65
;headers
SetFont font2
Outline("TV Ratings",400,130,100,50,0,255,200,120)
;RANKINGS
y=173
For count=1 To 10
 show=showRanking(count)
 If showTim<count*20
  If show=gamFed Then DrawImageRect charPhoto(gamChar),205,y+25,0,0,70,52
  SetFont font3
  If show=gamFed Then r=255 : g=Rnd(130,220) : b=0 Else r=255 : g=100 : b=0
  Outline(count+".",241,y+3,100,0,100,r,g,b)
  SetFont font0
  OutlineStraight(showDesc$(show),260,y+14,0,0,0,120,120,120)
  SetFont font2
  If show=gamFed Then r=255 : g=Rnd(130,220) : b=0 Else r=245 : g=245 : b=255
  OutlineStraight(showName$(show),260,y,0,0,100,r,g,b)
  SetFont font3
  If show=gamFed Then r=255 : g=Rnd(130,220) : b=0 Else r=220 : g=150 : b=255
  Outline(showPop(show)+"%",555,y+3,100,50,100,r,g,b)
  SetFont font1
  If showPop(show)>showOldPop(show) Then OutlineStraight("+"+(showPop(show)-showOldPop(show)),580,y+3,0,50,0,100,220,100)
  If showPop(show)<showOldPop(show) Then OutlineStraight((showPop(show)-showOldPop(show)),580,y+3,50,0,0,220,100,100)
 EndIf
 y=y+40
Next
;cursor
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
SaveRatings()
NewNight()
End Function

;////////////////////// 29. WORLD LEADERS /////////////////////////////
Function WorldLeaders()
;FPS
period=1000/FPS
time=MilliSecs()-period
;PlaySound sCrowd(10)
;MAIN LOOP
keytim=0 : go=0 : gotim=0 : keytim=10 : page=1 : fed=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Or KeyDown(keyProceed) Or JoyDown(1) Then go=1
	EndIf
	
	;browse categories
	If keytim=0 And gotim>10
	 If MouseX()>325 And MouseX()<475 And MouseY()>30 And MouseY()<100
	  If MouseDown(2) Then fed=fed-1 : keytim=8 : PlaySound sMenuSelect
	  If MouseDown(1) Then fed=fed+1 : keytim=8 : PlaySound sMenuSelect
	 EndIf 
	 If KeyDown(203) Or JoyXDir()=-1 Or (MouseDown(2) And keytim=0) Then page=page-1 : keytim=8 : PlaySound sMenuBrowse
	 If KeyDown(205) Or JoyXDir()=1 Or (MouseDown(1) And keytim=0) Then page=page+1 : keytim=8 : PlaySound sMenuBrowse
	 If KeyDown(200) Or JoyYDir()=-1 Then fed=fed-1 : keytim=8 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then fed=fed+1 : keytim=8 : PlaySound sMenuSelect
	EndIf
	If fed<0 Then fed=7
	If fed>7 Then fed=0
	If page<1 Then page=18
	If page>18 Then page=1
	If page=<17 Then GetLeaders(page)
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
If fed>0 Then DrawImage gFed(fed),400,65 Else DrawImage gLogo2,400,65
;headers
SetFont font2
If page=1 Then Outline("Most Popular Wrestlers",400,130,100,50,0,255,200,120)
If page=2 Then Outline("Strongest Wrestlers",400,130,100,50,0,255,200,120)
If page=3 Then Outline("Most Skillful Wrestlers",400,130,100,50,0,255,200,120)
If page=4 Then Outline("Most Agile Wrestlers",400,130,100,50,0,255,200,120)
If page=5 Then Outline("Fittest Wrestlers",400,130,100,50,0,255,200,120)
If page=6 Then Outline("Most Charismatic Wrestlers",400,130,100,50,0,255,200,120)
If page=7 Then Outline("Toughest Wrestlers",400,130,100,50,0,255,200,120)
If page=8 Then Outline("Happiest Wrestlers",400,130,100,50,0,255,200,120)
If page=9 Then Outline("Unhappiest Wrestlers",400,130,100,50,0,255,200,120)
If page=10 Then Outline("Most Reliable Wrestlers",400,130,100,50,0,255,200,120)
If page=11 Then Outline("Least Reliable Wrestlers",400,130,100,50,0,255,200,120)
If page=12 Then Outline("Oldest Wrestlers",400,130,100,50,0,255,200,120)
If page=13 Then Outline("Youngest Wrestlers",400,130,100,50,0,255,200,120)
If page=14 Then Outline("Most Committed Wrestlers",400,130,100,50,0,255,200,120)
If page=15 Then Outline("Most Expensive Wrestlers",400,130,100,50,0,255,200,120)
If page=16 Then Outline("Least Expensive Wrestlers",400,130,100,50,0,255,200,120)
If page=17 Then Outline("Best Overall Wrestlers",400,130,100,50,0,255,200,120)
If page=18 Then Outline("World Title History",400,130,100,50,0,255,200,120)
;RANKINGS
y=173
If page=<17
 For count=1 To 10
  char=Rank(count)
  If char>0 
   If count=1 Then DrawImage charPhoto(char),205,y-35 Else DrawImageRect charPhoto(char),205,y+25,0,0,70,52
  EndIf
  SetFont font3
  If fed=0 And charFed(char)=gamFed Then r=255 : g=Rnd(130,220) : b=0 Else r=255 : g=100 : b=0
  Outline(count+".",241,y+3,100,0,100,r,g,b)
  SetFont font0
  If char>0 And fed=0 Then OutlineStraight(fedName$(charFed(char)),260,y+14,0,0,0,120,120,120)
  SetFont font2
  If char>0 Then namer$=charName$(char) Else namer$="-"
  If fed=0 And charFed(char)=gamFed Then r=255 : g=Rnd(130,220) : b=0 Else r=245 : g=245 : b=255
  If fed>0 Then pusher=3 Else pusher=0
  OutlineStraight(namer$,260,y+pusher,0,0,100,r,g,b)
  If page=1 Then value=charPop(char) : affix$="%"
  If page=2 Then value=charStr(char) : affix$="%"
  If page=3 Then value=charSkl(char) : affix$="%"
  If page=4 Then value=charAgl(char) : affix$="%"
  If page=5 Then value=charStam(char) : affix$="%"
  If page=6 Then value=charCharm(char) : affix$="%"
  If page=7 Then value=charTough(char) : affix$="%"
  If page=8 Then value=charHap(char) : affix$="%"
  If page=9 Then value=charHap(char) : affix$="%"
  If page=10 Then value=charRep(char) : affix$="%"
  If page=11 Then value=charRep(char) : affix$="%"
  If page=12 Then value=charAge(char) : affix$=" yrs"
  If page=13 Then value=charAge(char) : affix$=" yrs"
  If page=14 Then value=charContract(char) : affix$=" wks"
  If page=17 Then value=GetValue(char) : affix$="%" 
  SetFont font3
  If fed=0 And charFed(char)=gamFed Then r=255 : g=Rnd(130,220) : b=0 Else r=220 : g=150 : b=255
  If char>0 And page<>15 And page<>16 Then Outline(value+affix$,555,y+3,100,50,100,r,g,b)
  If char>0 And (page=15 Or page=16) Then Outline("$"+GetFigure$(charSalary(char)),555,y+3,100,50,100,r,g,b)
  y=y+40
 Next
EndIf
;TITLE HISTORIES
y=173 : starter=fedTitleEntries(fed)+1
If page=18
 For count=1 To 10
  char=fedTitleHistory(fed,count)
  If char>0 
   If count=1 Then DrawImage charPhoto(char),205,y-35 : DrawImage gBeltIcon(1),206,y-28
   If count>1 Then DrawImageRect charPhoto(char),205,y+25,0,0,70,52
  EndIf
  SetFont font3
  If char>0 Then namer$=starter-count Else namer$="-"
  If fed=0 Or fed>6 Then namer$="?"
  Outline(namer$+".",241,y+3,100,0,100,255,100,0)
  SetFont font2
  If char>0 Then namer$=charName$(char) Else namer$="-"
  If fed=0 Or fed>6 Then namer$="N/A"
  OutlineStraight(namer$,260,y+3,0,0,100,245,245,255)
  SetFont font1
  If char>0 Then namer$=textMonth$(fedTitleDate(fed,count,1))+" "+fedTitleDate(fed,count,2) Else namer$="-"
  If fed=0 Or fed>6 Then namer$="N/A"
  Outline(namer$,555,y+3,100,50,100,220,150,255)
  y=y+40
 Next
EndIf
;inst
SetFont font1
Outline("UP/DOWN=Browse promotions, LEFT/RIGHT=Browse categories, ENTER/ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
fed=gamFed
screen=17
End Function

;GET RANKINGS
Function GetLeaders(category)
 For count=1 To no_chars
  charRanked(count)=0
 Next
 For finder=1 To 10
  hi=-1 : leader=0
  If category=9 Or category=11 Or category=13 Or category=16 Then hi=99999
  If fed>0 Then range=fedSize(fed) Else range=no_chars
  For count=1 To range
   If fed>0 Then char=fedRoster(fed,count) Else char=count
   If charRanked(char)=0 And charFed(char)=<7
    If category=1 And charPop(char)>hi Then hi=charPop(char) : leader=char
    If category=2 And charStr(char)>hi Then hi=charStr(char) : leader=char
    If category=3 And charSkl(char)>hi Then hi=charSkl(char) : leader=char
    If category=4 And charAgl(char)>hi Then hi=charAgl(char) : leader=char
    If category=5 And charStam(char)>hi Then hi=charStam(char) : leader=char
    If category=6 And charCharm(char)>hi Then hi=charCharm(char) : leader=char
    If category=7 And charTough(char)>hi Then hi=charTough(char) : leader=char
    If category=8 And charHap(char)>hi Then hi=charHap(char) : leader=char
    If category=9 And charHap(char)<hi Then hi=charHap(char) : leader=char
    If category=10 And charRep(char)>hi Then hi=charRep(char) : leader=char
    If category=11 And charRep(char)<hi Then hi=charRep(char) : leader=char
    If category=12 And charAge(char)>hi Then hi=charAge(char) : leader=char
    If category=13 And charAge(char)<hi Then hi=charAge(char) : leader=char
    If category=14 And charContract(char)>hi Then hi=charContract(char) : leader=char
    If category=15 And charSalary(char)>hi Then hi=charSalary(char) : leader=char
    If category=16 And charSalary(char)<hi And charSalary(char)>0 Then hi=charSalary(char) : leader=char
    If category=17 And GetValue(char)>hi Then hi=GetValue(char) : leader=char
   EndIf
  Next
  charRanked(leader)=1 : Rank(finder)=leader
 Next
End Function

;CLOCK NEW WORLD CHAMPION
Function RecordChampion()
 char=fedChampWorld(fed)
 If char<>fedTitleHistory(fed,1)
  fedTitleEntries(fed)=fedTitleEntries(fed)+1
  For count=1 To 9
   fedTitleHistory(fed,(11-count))=fedTitleHistory(fed,(10-count))
   fedTitleDate(fed,(11-count),1)=fedTitleDate(fed,(10-count),1)
   fedTitleDate(fed,(11-count),2)=fedTitleDate(fed,(10-count),2)
  Next
  fedTitleHistory(fed,1)=char
  fedTitleDate(fed,1,1)=gamMonth
  fedTitleDate(fed,1,2)=gamYear
 EndIf
End Function

;///////////////////////////// 30. PRODUCTION ////////////////////////////////////
Function Production()
;FPS
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
chosen=1 : needed=1 : no_slots=15
If gamProducer<1 Then gamProducer=1
foc=gamProducer : oldfoc=foc
keytim=10 : go=0 : gotim=0
While go=0

	Cls
	Repeat
		elapsed=MilliSecs()-time
	Until elapsed

	;how many 'frames' have elapsed	
	ticks=elapsed/period
	
	;fractional remainder
	tween#=Float(elapsed Mod period)/Float(period)
	
For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) Then go=-1
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) 
	  If foc>0 And foc<>gamProducer And gamProduce(foc)=0 And keytim=0 
	   gamProducer=foc : PlaySound sProduce : keytim=10
	  EndIf
	  If foc=0 Then go=1
	 EndIf
	EndIf
	
	;CONFIGURE
	If keytim=0
	 If (KeyDown(203) Or JoyXDir()=-1) And FocComplies(1,5,3) Then foc=foc-1 : keytim=6 
	 If (KeyDown(205) Or JoyXDir()=1) And FocComplies(2,5,3) Then foc=foc+1 : keytim=6 
	 If (KeyDown(200) Or JoyYDir()=-1) And FocComplies(3,5,3) Then foc=foc-5 : keytim=6 
	 If (KeyDown(208) Or JoyYDir()=1) And FocComplies(4,5,3) Then foc=foc+5 : keytim=6 
     If foc<0 Then foc=15	
     If foc>15 Then foc=0
     ;reset
     If KeyDown(14) And foc>1 And gamProduce(foc)=1 Then PlaySound sTrash : gamProduce(foc)=0 : keytim=10
     ;activate!
     If KeyDown(29) And KeyDown(25) And foc>1 And gamProduce(foc)=0 Then gamProduce(foc)=1 : PlaySound sProduce : keytim=10
	EndIf 
	
UpdateWorld
Next
RenderWorld tween#

;DISPLAY
TileImage gTile
DrawImage gFed(fed),400,65
DrawFedProfile(fed,200,30)
;boxes
SetFont font1
x=100 : y=175
For cyc=1 To 15
 DrawImage gProduce(cyc),x,y 
 If cyc>1 And gamProduce(cyc)=0 And cyc<>gamProducer Then DrawImage gProdShade,x,y
 If cyc=gamProducer Then DrawImage gProdCrew,x,y+4
 DrawBox(cyc,x,y+44,0,0) 
 DrawOption(cyc,x,y+44,prodName$(cyc),"",0)
 If foc=cyc Then r=255 : g=200 : b=0 Else r=150 : g=110 : b=40
 If cyc>1 Then Outline("$"+GetFigure$(prodCost(cyc))+" per week",x,y-26,0,0,0,r,g,b)
 If MouseX()>x-65 And MouseX()<x+65 And MouseY()=>y-32 And MouseY()<y+32 Then foc=cyc ;mouse hotspot
 x=x+150
 If x>700 Then y=y+125 : x=100
Next
;proceed
DrawBox(0,400,550,1,0) 
DrawOption(0,400,550,"PROCEED","",0)
;inst
If foc>1 Then Outline(Upper$(prodName$(foc))+": "+prodDesc$(foc),400,505,30,10,0,200,170,100)
Outline("CURSORS=Select production, BACKSPACE=Terminate, ENTER=Confirm, ESC=Exit",400,580,0,0,0,85,85,85)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
screen=17
End Function