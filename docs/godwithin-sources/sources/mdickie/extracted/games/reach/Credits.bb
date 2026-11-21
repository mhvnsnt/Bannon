;//////////////////////////////////////////////////////////////////////////////
;------------------------------ REACH: CREDITS --------------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;--------------------------------- INTRO --------------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Intro()
;intro media
font(0)=LoadFont("Times New Roman",12,0,0,0)
font(1)=LoadFont("Times New Roman",15,1,0,0) ;default
font(2)=LoadFont("Times New Roman",18,1,0,0)
font(3)=LoadFont("Times New Roman",20,1,0,0) ;name / scores
font(4)=LoadFont("Times New Roman",26,1,0,0)
font(5)=LoadFont("Times New Roman",36,1,0,0) ;clock / subtitle text
font(6)=LoadFont("Times New Roman",44,1,0,0) ;count / enlarged subtitle Text
font(7)=LoadFont("Times New Roman",62,1,0,0) ;count pulse
gBackground=LoadImage("Graphics/Background.png")
MaskImage gBackground,255,0,255
ResizeImage gBackground,GraphicsWidth(),GraphicsHeight()
For count=1 To 3
 gLogo(count)=LoadImage("Graphics/Logo0"+count+".png")
 MaskImage gLogo(count),255,0,255
Next
gMDickie=LoadImage("Graphics/MDickie.png")
MaskImage gMDickie,255,0,255
For count=0 To 6
 gMenu(count)=LoadImage("Graphics/Menus/Menu0"+count+".png")
 MaskImage gMenu(count),255,0,255
Next
For count=1 To 2
 gIntro(count)=LoadImage("Graphics/Intro0"+count+".png")
Next
chIntro=PlaySound(sIntro)
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
logoX=1210
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 ClsColor 0,0,0
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;PORTAL
    gotim=gotim+1
	If gotim>50
	 If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1) Then go=1
	EndIf
	If logoX=400 Then go=1 
	
	;SEQUENCE
	If gotim<240 Then logoX=logoX-2  
	If gotim=240 Then PlaySound sCrowd(3)
	If gotim=>240 And gotim=<290 Then logoX=logoX+7
	If gotim=290 Then PlayTheme(-1)
	If gotim>290 Then logoX=logoX-6
	If gotim=310 Then PlaySound sCrowd(6)   
	If logoX<400 Then logoX=400
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 If gotim>290 Then shower=2 Else shower=1
 DrawImage gIntro(shower),rX#(logoX),rY#(300) 
 ;SetFont font(3)
 ;Outline(gotim,50,50,0,0,0,255,255,255)

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If logoX<>400 Then PlaySound sMenuGo : screen=1
Loader("Please Wait","Loading Game")
If ChannelPlaying(chIntro) Then StopChannel chIntro
If ChannelPlaying(chTheme)=0 Then PlayTheme(-1)
FreeTimer timer
FreeImage gIntro(1)
FreeImage gIntro(2)
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------------ 1. MAIN MENU ----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function MainMenu()
;reset theme
ChannelPitch chTheme,44100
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
	If gotim>20 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If KeyDown(28) Or ButtonPressed() Or MouseDown(1)
	  If foc=7 Then go=-1 Else go=1
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6  
	EndIf  
	;limits
	If foc<1 Then foc=7
	If foc>7 Then foc=1     
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(1),rX#(400),rY#(135)
 DrawImage gMDickie,rX#(400),rY#(530) 
 ;options
 y=235
 DrawOption(1,rX#(400),rY#(y),"CAREER","")
 DrawOption(2,rX#(400),rY#(y+35),"TOURNAMENT","")
 DrawOption(3,rX#(400),rY#(y+70),"EXHIBITION","")
 DrawOption(4,rX#(400),rY#(y+110),"EDITOR","")
 DrawOption(5,rX#(400),rY#(y+145),"OPTIONS","")
 DrawOption(6,rX#(400),rY#(y+180),"CREDITS","")
 DrawOption(7,rX#(400),rY#(y+220),"<<< EXIT <<<","")  
 ;version ID
 SetFont font(1) 
 Color 65,65,115
 Text rX#(400)+265,rY#(135)+72,"Version 1.99",1,1
 ;diagnostics
 ;SetFont font(1) 
 ;Outline("TotalVidMem: "+GetFigure$(TotalVidMem()),rX#(100),150,0,0,0,255,255,255)
 ;Outline("AvailableVidMem: "+GetFigure$(AvailVidMem()),rX#(100),165,0,0,0,255,255,255)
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
 screen=50
 If foc=1 Then game=1 : screen=10 : screenAgenda=0 ;career
 If foc=2 Then game=0 : screen=10 : screenAgenda=11 ;tournament
 If foc=3 Then game=0 : screen=10 : screenAgenda=0 ;exhibition
 If foc=4 Then game=0 : screen=10 : screenAgenda=1 ;editor
 If foc=5 Then screen=2 ;options
 If foc=6 Then screen=7 ;credits
EndIf
If go=-1 Then screen=6
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------------- 7. CREDITS -----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Credits()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
PlaySound sCrowd(2)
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
	 If KeyDown(1) Or KeyDown(28) Or JoyDown(1) Then go=1
	 If MouseDown(1) And (scroll<-1530 Or scroll>0) Then go=1 
	EndIf	
	;scroller
	If gotim>50
	 scroll=scroll-1
	 If KeyDown(200) Or JoyY()=-1 Or MouseDown(1) Then scroll=scroll-5
	 If KeyDown(208) Or JoyY()=1 Or MouseDown(2) Then scroll=scroll+5
	 If scroll<-1540 Then scroll=560
	 If scroll>560 Then scroll=-1540
	EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 ;list
 y=135
 SetFont font(5)
 DrawImage gLogo(1),rX#(400),rY#(y+scroll) : y=y+140
 Outline("Concept",rX#(400),rY#(y+scroll),0,0,0,255,250,50) : y=y+40
 Outline("© MDickie 2007",rX#(400),rY#(y+scroll),0,0,0,250,250,250) : y=y+65
 Outline("Game Design",rX#(400),rY#(y+scroll),0,0,0,250,235,45) : y=y+40
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,250,250,250) : y=y+65
 Outline("Programming",rX#(400),rY#(y+scroll),0,0,0,245,220,40) : y=y+40
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,250,250,250) : y=y+65
 Outline("2D Graphics",rX#(400),rY#(y+scroll),0,0,0,240,200,35) : y=y+40
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,250,250,250) : y=y+65
 Outline("3D Modelling",rX#(400),rY#(y+scroll),0,0,0,235,180,30) : y=y+40
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,250,250,250) : y=y+65
 Outline("Animation",rX#(400),rY#(y+scroll),0,0,0,230,155,25) : y=y+40
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,250,250,250) : y=y+65
 Outline("Texturing",rX#(400),rY#(y+scroll),0,0,0,225,130,20) : y=y+40
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,250,250,250) : y=y+65
 Outline("Sound FX",rX#(400),rY#(y+scroll),0,0,0,220,105,15) : y=y+40
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,250,250,250) : y=y+65
 Outline("Music",rX#(400),rY#(y+scroll),0,0,0,215,80,10) : y=y+40
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,250,250,250) : y=y+30
 SetFont font(1)
 Outline("(Themes 13-16 courtesy of Big Wilk)",rX#(400),rY#(y+scroll),0,0,0,200,200,200) : y=y+55
 SetFont font(5)
 Outline("Scripts",rX#(400),rY#(y+scroll),0,0,0,210,50,5) : y=y+40
 Outline("Mat Dickie",rX#(400),rY#(y+scroll),0,0,0,250,250,250) : y=y+65
 Outline("Publishing",rX#(400),rY#(y+scroll),0,0,0,205,10,0) : y=y+40
 Outline("MDickie.com",rX#(400),rY#(y+scroll),0,0,0,250,250,250) : y=y+110
 DrawImage gMDickie,rX#(400),rY#(y+scroll)
 ;diagnostic
 ;SetFont font(1)
 ;Outline(scroll,rX#(50),rY#(50),0,0,0,250,250,250)
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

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
;-------------------------------- 6. OUTRO ------------------------------------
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
	 If KeyDown(1) Or KeyDown(28) Or ButtonPressed() Or MouseDown(1) Or gotim>500 Then go=1
	EndIf   
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gOutro,rX#(400),rY#(337)
 DrawImage gLogo(1),rX#(400),rY#(135)
 DrawImage gMDickie,rX#(400),rY#(530) 
 ;message
 y=337
 SetFont font(6)
 Outline("Keep your career up to date",rX#(400),rY#(335)-50,0,0,0,255,255,255)
 Outline("with all the latest downloads",rX#(400),rY#(335),0,0,0,255,255,255)
 Outline("from www.MDickie.com!",rX#(400),rY#(335)+50,0,0,0,255,255,255)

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
;StopChannel chTheme
;LoopHole()
screen=0
End
End Function