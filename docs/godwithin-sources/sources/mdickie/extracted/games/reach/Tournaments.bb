;//////////////////////////////////////////////////////////////////////////////
;---------------------------- REACH: TOURNAMENTS ------------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- 16. TOURNAMENT SETUP -----------------------------
;//////////////////////////////////////////////////////////////////////////////
Function TournamentSetup()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=6 : oldfoc=foc
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  If foc=>4 And foc=<5 Then go=1
	  If go=1 And foc=5 And cupSize(cupSlot)=0 Then BlockAccess()
	  If foc=6 Then go=-1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then optCupSize=optCupSize/2 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then optCupSelect=optCupSelect-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then optCupControl=optCupControl-1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then optCupSize=optCupSize*2 : PlaySound sMenuBrowse : keytim=6
	  If foc=2 Then optCupSelect=optCupSelect+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then optCupControl=optCupControl+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf 
	 ;reset status
	 If KeyDown(14) Or KeyDown(210)
	  PlaySound sTrash : keytim=10
	  cupSize(cupSlot)=0
	 EndIf
	EndIf  
	;limits
	If foc<1 Then foc=6
	If foc>6 Then foc=1 
	If optCupSize<4 Then optCupSize=4
	If optCupSize>32 Then optCupSize=32	
    If optCupSelect<0 Then optCupSelect=4
	If optCupSelect>4 Then optCupSelect=0	
	If optCupControl<0 Then optCupControl=4
	If optCupControl>4 Then optCupControl=0    
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(135)
 DrawImage gMDickie,rX#(400),rY#(530) 
 ;options
 y=235
 DrawOption(1,rX#(400),rY#(y),"Competition Size",optCupSize+" Characters")
 DrawOption(2,rX#(400),rY#(y+35),"Character Selection",textCupSelect$(optCupSelect))
 DrawOption(3,rX#(400),rY#(y+70),"Control Method",textCupControl$(optCupControl))
 DrawOption(4,rX#(400),rY#(y+110),"CREATE NEW","")
 DrawOption(5,rX#(400),rY#(y+145),"CONTINUE OLD","")
 If cupSize(cupSlot)=0 Then DrawImage gMenu(0),rX#(400),rY#(y+145)
 DrawOption(6,rX#(400),rY#(y+185),"<<< BACK <<<","")  
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
If go=1
 If foc=4 And optCupSelect>0
  GenerateTournament(optCupSize,optCupSelect,0)
  screen=15
 EndIf
 If foc=4 And optCupSelect=0 Then screen=11
 If foc=5 Then screen=15
EndIf
If go=-1 Then screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;-------------------------- 15. TOURNAMENT DISPLAY ----------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Tournament()
;find next match
For b=1 To 31
 If cupBracket(cupSlot,b,1)>0 And cupBracket(cupSlot,b,2)>0 And cupResult(cupSlot,b)=0
  If cupBracket(cupSlot,b,1)=gamChar Or cupBracket(cupSlot,b,2)=gamChar Or game=0 Then cupFoc(cupSlot)=b
 EndIf
Next
foc=cupFoc(cupSlot)
If game=1 Then foc=0
oldfoc=foc
scroll=0 : scrollReveal=0
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And scrollReveal=1 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;ACTIVATATIONS
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  ;play/simulate match
	  If foc=>1 And foc=<31 And game=0
	   If cupBracket(cupSlot,foc,1)>0 And cupBracket(cupSlot,foc,2)>0 And cupResult(cupSlot,foc)=0
	    If cupCharControl(cupSlot,cupBracket(cupSlot,foc,1))>0 Or cupCharControl(cupSlot,cupBracket(cupSlot,foc,2))>0
	     go=1
	    Else
	     PlaySound sCrowd(Rnd(2,6)) : keytim=10
	     PlaySound sImpact(Rnd(1,14)) : PlaySound sPain(Rnd(1,8))
	     cupResult(cupSlot,foc)=Rnd(-2,2)
	     If cupResult(cupSlot,foc)=<0
          fitness1#=PercentOf#(AverageStats(cupBracket(cupSlot,foc,1)),charHealth(cupBracket(cupSlot,foc,1)))
          fitness2#=PercentOf#(AverageStats(cupBracket(cupSlot,foc,2)),charHealth(cupBracket(cupSlot,foc,2)))
          If fitness1#=>fitness2# Then cupResult(cupSlot,foc)=1 Else cupResult(cupSlot,foc)=2
         EndIf
	     For count=1 To 2
	      char=cupBracket(cupSlot,foc,count)
	      If cupResult(cupSlot,foc)=count Then cupCharHealth(cupSlot,char)=Rnd(cupCharHealth(cupSlot,char)/2,cupCharHealth(cupSlot,char))
	      If cupResult(cupSlot,foc)<>count Then cupCharHealth(cupSlot,char)=0
	     Next
	     If foc>1
	      cupBracket(cupSlot,cupTargetBracket(foc),cupTargetSlot(foc))=cupBracket(cupSlot,foc,cupResult(cupSlot,foc)) 
	      If cupBracket(cupSlot,cupTargetBracket(foc),1)>0 And cupBracket(cupSlot,cupTargetBracket(foc),2)>0 And cupResult(cupSlot,cupTargetBracket(foc))=0
	       foc=cupTargetBracket(foc) : cupFoc(cupSlot)=foc
	      Else 
	       foc=0
	       For b=1 To 31
            If cupBracket(cupSlot,b,1)>0 And cupBracket(cupSlot,b,2)>0 And cupResult(cupSlot,b)=0 Then foc=b : cupFoc(cupSlot)=foc
           Next
	      EndIf
	      scrollReveal=0
	     EndIf
	    EndIf
	   EndIf
	  EndIf
	  ;refresh characters
	  If foc=32 And game=0
	   PlaySound sSwing : keytim=20
	   For char=1 To no_chars
	    If charManager(char)>0 Then healer=(charStamina(char)+(charMedical(charManager(char))*2))/3 Else healer=charStamina(char)
	    cupCharHealth(cupSlot,char)=cupCharHealth(cupSlot,char)+Rnd(healer/4,healer/2)
        If cupCharHealth(cupSlot,char)>100 Then cupCharHealth(cupSlot,char)=100
        For count=1 To 5
         If cupCharInjured(cupSlot,char,count)>0
          cupCharInjured(cupSlot,char,count)=cupCharInjured(cupSlot,char,count)/2
          If cupCharInjured(cupSlot,char,count)<100 Then cupCharInjured(cupSlot,char,count)=0  
          cupCharHealth(cupSlot,char)=0
         EndIf
        Next
	   Next
	  EndIf
	  ;leave/proceed 
	  If foc=0 
	   If game=1 And cupFoc(cupSlot)>0 Then go=1 Else go=-1
	  EndIf
	 EndIf
	EndIf
	;force players
	If game=0
	 For b=1 To 32
	  If cupBracket(cupSlot,b,1)>0 And cupBracket(cupSlot,b,2)>0 And cupResult(cupSlot,b)=0
	   If cupControl(cupSlot)=3
	    cupCharControl(cupSlot,cupBracket(cupSlot,b,1))=3
	    cupCharControl(cupSlot,cupBracket(cupSlot,b,2))=0
	   EndIf
	   If cupControl(cupSlot)=4
	    cupCharControl(cupSlot,cupBracket(cupSlot,b,1))=1
	    cupCharControl(cupSlot,cupBracket(cupSlot,b,2))=2
	   EndIf
	  EndIf
	 Next
	EndIf
	
	;SCROLLING
	;introductory scrolling	 
	If scrollReveal=0
	 scrollTarget=0
	 stage=CupStage(cupFoc(cupSlot))  
	 If BracketSide(cupFoc(cupSlot))=1 Then scrollTarget=cupScrollLimit(stage+1)
	 If BracketSide(cupFoc(cupSlot))=2 Then scrollTarget=-cupScrollLimit(stage+1) 
	 stage=CupStage(cupSize(cupSlot)/2) 
	 If scrollTarget<-cupScrollLimit(stage) Then scrollTarget=-cupScrollLimit(stage)  
	 If scrollTarget>cupScrollLimit(stage) Then scrollTarget=cupScrollLimit(stage)
	 If scroll<scrollTarget Then scroll=scroll+((scrollTarget-scroll)/10)
	 If scroll>scrollTarget Then scroll=scroll-((scroll-scrollTarget)/10)
	 If scroll=>scrollTarget-10 And scroll=<scrollTarget+10 Then scrollReveal=1
	Else
	 ;manual scrolling
	 scrollSpeed=0  
	 If MouseX()>rX#(400)+100 Then scrollSpeed=(MouseX()-(rX#(400)+100))/10
	 If MouseX()<rX#(400)-100 Then scrollSpeed=(MouseX()-(rX#(400)-100))/10 
	 scroll=scroll-scrollSpeed
    EndIf
    ;display limits
    stage=CupStage(cupSize(cupSlot)/2) 
	If scroll<-cupScrollLimit(stage) Then scroll=-cupScrollLimit(stage)  
	If scroll>cupScrollLimit(stage) Then scroll=cupScrollLimit(stage)
  	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 TileImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400)+scroll,rY#(135)
 DrawImage gVersus,rX#(400)+scroll,rY#(300)
 ;routes
 For b=1 To 32
  If b<cupSize(cupSlot) And cupTargetBracket(b)>0
   sourceX=(rX#(400)+cupX(b))+scroll
   sourceY=rY#(300)+cupY(b)
   targetX=(rX#(400)+cupX(cupTargetBracket(b)))+scroll
   If cupTargetBracket(b)=1 And cupTargetSlot(b)=1 Then targetX=targetX-150
   If cupTargetBracket(b)=1 And cupTargetSlot(b)=2 Then targetX=targetX+150
   targetY=rY#(300)+cupY(cupTargetBracket(b))
   Color 0,0,0
   DrawLine(sourceX,sourceY,targetX,sourceY,130,120,90)
   DrawLine(targetX,sourceY,targetX,targetY,130,120,90)
  EndIf
 Next
 ;brackets
 For b=1 To 32
  If b<cupSize(cupSlot)
   x=(rX#(400)+cupX(b))+scroll : y=rY#(300)+cupY(b)
   If game=0 And cupBracket(cupSlot,b,1)>0 And cupBracket(cupSlot,b,2)>0 And cupResult(cupSlot,b)=0 And scrollReveal=1
    If b=1 And MouseX()>x-230 And MouseX()<x+230 And MouseY()>y-30 And MouseY()<y+30 Then foc=b
    If b>1 And MouseX()>x-90 And MouseX()<x+90 And MouseY()>y-30 And MouseY()<y+30 Then foc=b
   EndIf
   If b=1
    DrawBracket(b,1,x-150,y)
    DrawBracket(b,2,x+150,y)
   Else
    DrawBracket(b,1,x,y-15)
    DrawBracket(b,2,x,y+15)
   EndIf
  EndIf
 Next
 ;options
 If scrollReveal=1
  If game=0 
   DrawOption(32,rX#(400)+scroll,rY#(515),"REFRESH CHARACTERS","")
   DrawOption(0,rX#(400)+scroll,rY#(550),"<<< SAVE & EXIT <<<","")  
  EndIf
  If game=1 Then DrawOption(0,rX#(400)+scroll,rY#(550),">>> PROCEED >>>","")  
 EndIf
 ;diagnostics
 ;SetFont font(3) 
 ;Outline("Scroll: "+scroll,rX#(100),150,0,0,0,255,255,255)
 ;cursor
 If scrollReveal=1
  If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
  DrawImage gCursor,MouseX(),MouseY()
 EndIf

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
If go=-1
 If cupResult(cupSlot,1)>0 Then cupSize(cupSlot)=0
 screen=1
 If game=1 Then screen=20
EndIf
;construct match
If go=1
 If foc=>1 And foc=<31 Then cupFoc(cupSlot)=foc
 For cyc=1 To optPlayLim
  pChar(cyc)=0
  pControl(cyc)=0
 Next
 no_plays=2+optReferee
 For cyc=1 To 2
  pChar(cyc)=cupBracket(cupSlot,cupFoc(cupSlot),cyc)
  pControl(cyc)=cupCharControl(cupSlot,pChar(cyc))
 Next
 If optReferee>0
  Repeat
   pChar(3)=Rnd(1,no_chars)
  Until pChar(3)<>pChar(1) And pChar(3)<>pChar(2) And pChar(3)<>charManager(pChar(1)) And pChar(3)<>charManager(pChar(2))
 EndIf
 matchPreset=5 : GetMatch()
 If CupStage(cupFoc(cupSlot))=1 Then matchRounds=12
 If CupStage(cupFoc(cupSlot))=2 Then matchRounds=10
 If CupStage(cupFoc(cupSlot))=3 Then matchRounds=8
 If CupStage(cupFoc(cupSlot))=4 Then matchRounds=6
 If CupStage(cupFoc(cupSlot))=5 Then matchRounds=4
 If game=0 Then GetRealDate()
 GenerateArena(4) 
 If game=1 Then screen=55 Else screen=50
 screenAgenda=11
EndIf
End Function

;////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS -----------------------
;////////////////////////////////////////////////////////////////

;GENERATE TOURNAMENT
Function GenerateTournament(size,selection,date)
 ;get cast
 cupSize(cupSlot)=size
 If selection>0
  For cyc=1 To 32
   cupChar(cupSlot,cyc)=0
  Next
  For cyc=1 To cupSize(cupSlot)
   Repeat
    conflict=0
    newbie=Rnd(1,no_chars)
    For v=1 To 32
     If newbie=cupChar(cupSlot,v) Then conflict=1
    Next
    If game=1 And newbie=gamChar Then conflict=1
    If selection=>1 And selection=<3
     If fedSize(selection)>cupSize(cupSlot) And charFed(newbie)<>selection Then conflict=1
    EndIf
    If charFed(newbie)=>4 Then conflict=1
   Until conflict=0
   cupChar(cupSlot,cyc)=newbie
  Next
 EndIf
 ;reset character status'
 For char=1 To no_chars
  cupCharHealth(cupSlot,char)=100
  For count=0 To 5
   cupCharInjured(cupSlot,char,count)=0
  Next
  If selection>0 Then cupCharControl(cupSlot,char)=0
 Next
 If selection>0 And game=0
  If optCupControl=1 Then cupCharControl(cupSlot,cupChar(cupSlot,Rnd(1,cupSize(cupSlot))))=3
  If optCupControl=2
   cupCharControl(cupSlot,cupChar(cupSlot,Rnd(1,cupSize(cupSlot))))=1
   Repeat 
    newbie=cupChar(cupSlot,Rnd(1,cupSize(cupSlot)))
   Until cupCharControl(cupSlot,newbie)=0
   cupCharControl(cupSlot,newbie)=2
  EndIf
 EndIf
 ;insert star character
 If game=1
  cupChar(cupSlot,Rnd(1,cupSize(cupSlot)))=gamChar
  cupCharControl(cupSlot,gamChar)=3
 EndIf
 ;reset brackets
 cupFoc(cupSlot)=0
 For b=1 To 32
  cupBracket(cupSlot,b,1)=0
  cupBracket(cupSlot,b,2)=0
  cupResult(cupSlot,b)=0
 Next
 For b=1 To 32
  If b=>cupSize(cupSlot)/2 And b<cupSize(cupSlot)
   For cyc=1 To 2
    Repeat
     conflict=0
     newbie=cupChar(cupSlot,Rnd(1,cupSize(cupSlot)))
     For v=1 To 32
      If newbie=cupBracket(cupSlot,v,1) Or newbie=cupBracket(cupSlot,v,2) Then conflict=1
     Next
    Until conflict=0
    cupBracket(cupSlot,b,cyc)=newbie
   Next
  EndIf
 Next
 ;change schedule
 If game=1
  range=CupStage(cupSize(cupSlot)/2)-1
  If date+range=<48
   For count=date To date+range
    gamSchedule(count)=4
    gamOpponent(count)=0
   Next
   gamSchedule((date+range)+1)=0
  Else
   cupSize(cupSlot)=0
  EndIf
 EndIf
 ;confirm control method
 cupControl(cupSlot)=optCupControl
End Function

;DRAW TOURNAMENT BOX
Function DrawBracket(bracket,cyc,x,y)
 char=cupBracket(cupSlot,bracket,cyc)
 If char>0
  x=x+7
  If foc=bracket Or (game=1 And cupFoc(cupSlot)=bracket)
   DrawImage gMenu(1),x,y
   DrawImage gMenuPortrait,x-87,y 
   Color 200,200,200 : Rect x-100,y-13,27,25,0
  Else
   DrawImage gMenu(2),x,y
   DrawImage gMenuPortrait,x-87,y
   Color 100,100,100 : Rect x-100,y-13,27,25,0
  EndIf
  If cupResult(cupSlot,bracket)=0
   Color 0,0,0 : Rect x-71,y+9,100,4,1
   Color 200,0,0 : Rect x-72,y+8,100,4,1
   Color 130,0,0 : Rect x-72,y+8,100,4,0
   If game=0 Then meter=cupCharHealth(cupSlot,char) Else meter=charHealth(char)
   Color 0,200,0 : Rect x-72,y+8,meter,4,1
   Color 0,130,0 : Rect x-72,y+8,meter,4,0
  EndIf
  DrawImageRect charPhoto(char),x-60,(y+64)-11,27,(64-PortraitHead(char))-10,23,21
  If cupResult(cupSlot,bracket)=0
   If cupCharControl(cupSlot,char)=>1 And cupCharControl(cupSlot,char)=<2 Then DrawImage gControl(cupCharControl(cupSlot,char)),x-72,y
   If cupCharControl(cupSlot,char)=3 Then DrawImage gControl(2),x-72,y
  EndIf
  If bracket=1 And cupResult(cupSlot,bracket)=cyc
   DrawImage gCrown,x,y-15
   SetFont font(1)
   Outline("WINNER!",x,y+12,0,0,0,255,Rnd(175,225),100)
  EndIf
  SqueezeFont(charName$(char),145,3)
  r=180 : g=180 : b=90
  If foc=bracket Or (game=1 And cupFoc(cupSlot)=bracket) Then r=255 : g=255 : b=130
  Outline(charName$(char),x,y-1,0,0,0,r,g,b)
  If cupResult(cupSlot,bracket)>0 And cupResult(cupSlot,bracket)<>cyc
   DrawImage gMenu(0),x,y
   DrawImage gMiniBlackout,x-87,y
  EndIf 
 Else
  If foc=bracket Or (game=1 And cupFoc(cupSlot)=bracket) Then shower=1 Else shower=2
  DrawImage gMenu(shower),x,y
 EndIf
End Function

;FIND CUP STAGE
Function CupStage(bracket)
 value=0
 If bracket=1 Then value=1 ;final 
 If bracket=>2 And bracket=<3 Then value=2 ;semi-finals
 If bracket=>4 And bracket=<7 Then value=3 ;quarter-finals
 If bracket=>8 And bracket=<15 Then value=4 ;2nd round
 If bracket=>16 Then value=5 ;1st round
 Return value
End Function

;FIND BRACKET SIDE
Function BracketSide(b) ;0=centre, 1=left, 2=right
 value=0
 If b>1
  If b=2 Or b=4 Or b=6 Or b=8 Or b=10 Or b=12 Or b=14 Or b=16 Or b=18 Or b=20 Or b=22 Or b=24 Or b=26 Or b=28 Or b=30 Or b=32
   value=1
  Else
   value=2
  EndIf
 EndIf
 Return value
End Function

;IS CHARACTER IN A TOURNAMENT?
Function TournamentStatus(char)
 value=0
 If cupSize(cupSlot)>0
  For b=1 To 32
   If cupBracket(cupSlot,b,1)=char Or cupBracket(cupSlot,b,2)=char
    If cupResult(cupSlot,b)=0 Then value=b
   EndIf
  Next
 EndIf
 Return value
End Function