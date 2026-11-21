;//////////////////////////////////////////////////////////////////////////////
;----------------------------- POPSCENE 2: CREDITS ----------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;------------------------------ 1. MAIN MENU ----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function MainMenu()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=1 : oldfoc=foc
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
	If gotim>35 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If MouseDown(1)
	  If foc=6 Then go=-1 Else go=1
	 EndIf
	EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 y=255
 DrawImage gLogo(1),rX#(400),rY#(y)
 DrawImage gMDickie,rX#(400),rY#(535) 
 ;options
 If gotim>30
  If gotim<35 Then foc=1
  DrawOption(1,rX#(400),rY#(y)-110,"CAREER","")
 EndIf
 If gotim>25
  If gotim<30 Then foc=2 
  DrawOption(2,rX#(400),(rY#(y)-110)+33,"CD PLAYER","")
 EndIf
 If gotim>20
  If gotim<25 Then foc=3 
  DrawOption(3,rX#(400),(rY#(y)-110)+66,"EDITOR","")
 EndIf
 If gotim>15
  If gotim<20 Then foc=4 
  DrawOption(4,rX#(400),(rY#(y)-110)+99,"OPTIONS","")
 EndIf
 If gotim>10
  If gotim<15 Then foc=5 
  DrawOption(5,rX#(400),(rY#(y)-110)+132,"CREDITS","")
 EndIf 
 If gotim>5
  If gotim<10 Then foc=6   
  DrawOption(6,rX#(400),rY#(y)+60,"<<< QUIT <<<","")  
 EndIf
 ;version
 SetFont font(2)
 Outline("Version 1.1",rX#(400)+67,rY#(y)+188,175,175,200,175,175,200)
 ;cursor
 If gotim>35 And foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
If go=1 
 If foc=1 Then game=1 : screen=10 : screenAgenda=0
 If foc=2
  If slot>0 Then Loader("Please Wait","Restoring Data")
  SwitchSlot(0)
  arenaAttendance=100 : gamFormation=Rnd(0,5) 
  game=0 : screen=11 : screenAgenda=0
 EndIf
 If foc=3 Then game=0 : screen=10 : screenAgenda=1
 If foc=4 Then screen=2
 If foc=5 Then screen=3
EndIf
If go=-1 Then screen=4
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------------- 3. CREDITS -----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Credits()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
ProduceSound(0,sPopReact(4),0,0.5)
scroll=0
go=0 : gotim=0 : keytim=10
While go=0
 
 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=1
	 If MouseDown(1) And (scroll<-1560 Or scroll>0) Then go=1 
	EndIf	
	;scroller
	If gotim>10
	 scroll=scroll-1
	 If KeyDown(200) Or MouseDown(1) Then scroll=scroll-5
	 If KeyDown(208) Or MouseDown(2) Then scroll=scroll+5
	 If scroll<-1525 Then scroll=600
	 If scroll>600 Then scroll=-1525
	EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 ;list
 y=255
 SetFont font(12)
 DrawImage gLogo(1),rX#(400),rY#(y+scroll) : y=y+260
 Outline("Concept",rX#(400),rY#(y+scroll),0,0,200,0,0,200) : y=y+30
 SetFont fontNews(9)
 Outline("©",rX#(400)-130,rY#(y+scroll),0,0,0,0,0,0)
 SetFont font(12)
 Outline("MDickie 2000-2008",rX#(400),rY#(y+scroll),0,0,0,0,0,0) : y=y+50
 Outline("Game Design",rX#(400),rY#(y+scroll),0,0,200,0,0,200) : y=y+30
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,0,0,0) : y=y+50
 Outline("Programming",rX#(400),rY#(y+scroll),0,0,200,0,0,200) : y=y+30
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,0,0,0) : y=y+50
 Outline("2D Graphics",rX#(400),rY#(y+scroll),0,0,200,0,0,200) : y=y+30
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,0,0,0) : y=y+50
 Outline("3D Modelling",rX#(400),rY#(y+scroll),0,0,200,0,0,200) : y=y+30
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,0,0,0) : y=y+50
 Outline("Animation",rX#(400),rY#(y+scroll),0,0,200,0,0,200) : y=y+30
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,0,0,0) : y=y+50
 Outline("Texturing",rX#(400),rY#(y+scroll),0,0,200,0,0,200) : y=y+30
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,0,0,0) : y=y+50
 Outline("Sound FX",rX#(400),rY#(y+scroll),0,0,200,0,0,200) : y=y+30
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,0,0,0) : y=y+50
 Outline("Music",rX#(400),rY#(y+scroll),0,0,200,0,0,200) : y=y+30
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,0,0,0) : y=y+25
 SetFont font(3)
 Outline("(Pools 5-9 courtesy of various artists)",rX#(400),rY#(y+scroll),0,0,0,200,200,200) : y=y+45
 SetFont font(12)
 Outline("Scripts",rX#(400),rY#(y+scroll),0,0,200,0,0,200) : y=y+30
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,0,0,0) : y=y+50
 Outline("Publishing",rX#(400),rY#(y+scroll),0,0,200,0,0,200) : y=y+30
 Outline("MDickie.com",rX#(400),rY#(y+scroll),0,0,0,0,0,0) : y=y+100
 DrawImage gMDickie,rX#(400),rY#(y+scroll)
 ;diagnostic
 ;SetFont font(2)
 ;Outline(scroll,rX#(50),rY#(50),0,0,0,0,0,0)
 ;cursor
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
FreeTimer timer
screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;-------------------------------- 4. OUTRO ------------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Outro()
;reset theme
ChannelVolume chTheme,0.5
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;PORTAL
    gotim=gotim+1
	If gotim>50
	 If KeyDown(1) Or MouseDown(1) Or gotim>500 Then go=1
	EndIf   
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(255) 
 ;DrawImage gMDickie,rX#(400),rY#(535)  
 ;message
 SetFont font(16)
 Outline("Keep your career up to date with all the",rX#(400),rY#(510),0,0,0,255,255,255)
 Outline("latest downloads from www.MDickie.com!",rX#(400),rY#(550),0,0,0,255,255,255)

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
SaveOptions()
SaveUniverse()
SaveProgress(slot)
SaveWorld(slot)
SaveChars(slot)
StopChannel chTheme
If KeyDown(56) And KeyDown(45)
 LoopHole()
EndIf
screen=0
End Function