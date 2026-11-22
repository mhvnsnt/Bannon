;//////////////////////////////////////////////////////////////////////////////
;------------------------------ SURE SHOT: STORY ------------------------------
;//////////////////////////////////////////////////////////////////////////////

;////////////////////// 6. STORY PAGES /////////////////////////////
Function Story()
Loader("Loading","Hold Your Fire!")
;camera
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
PositionEntity cam,0,25,-36
RotateEntity cam,4,0,0
CameraClsMode cam,0,1
;light
light=CreateLight(1)
PositionEntity light,0,10,-30
AmbientLight 200,200,200
;talking heads
For cyc=1 To 2
 p(cyc)=LoadAnimMesh("Characters/Player"+cyc+"/Player.3ds")
 pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Characters/Sequences/Hand2Hand.3ds")
 pSeq(cyc,1)=ExtractAnimSeq(p(cyc),380,410,pSeq(cyc,100))
 ScaleEntity p(cyc),0.3,0.3,0.3 
 If cyc=1 Then PositionEntity p(cyc),-23,0,0 : RotateEntity p(cyc),0,-120,0
 If cyc=2 Then PositionEntity p(cyc),23,0,0 : RotateEntity p(cyc),0,120,0
 Animate p(cyc),1,Rnd(0.05,0.1),pSeq(cyc,1),0
 HideEntity FindChild(p(cyc),"Gun")
 HideEntity FindChild(p(cyc),"Flame")
 pMouth(cyc)=0
Next
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
If gamCompleted=1 Then page=10 Else page=1
foc=1 : oldfoc=foc
go=0 : gotim=0 : keytim=10
While go=0

 Cls
 Repeat
  elapsed=MilliSecs()-time
 Until elapsed
 ticks=elapsed/period
 tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20
	 If KeyDown(1) Then go=-1
	 If KeyDown(28) And foc=2 Then go=1
	EndIf
	
	;CONFIGURATION
	If keytim=0
	 ;option
	 If KeyDown(200) Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect 
	 ;page
	 If foc=1
	  If KeyDown(203) Then page=page-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Then page=page+1 : keytim=6 : PlaySound sMenuBrowse 
	 EndIf
	EndIf
	;limits
	If foc<1 Then foc=2
	If foc>2 Then foc=1 
	If page<1 Then page=1
	If page>9 And gamCompleted=0 Then page=9 
	If page>13 Then page=13 
	
	;NOMINATE SPEAKER
	If page=1 Or page=3 Or page=5 Or page=7 Or page=9
	 ;PositionEntity p(1),-22,0,0
	 ;PositionEntity p(2),-32,0,5
     pMouth(2)=-1
	Else
	 ;PositionEntity p(2),-22,0,0
	 ;PositionEntity p(1),-32,0,5
	 pMouth(1)=-1
	EndIf 
	If page>10 Then HideEntity p(1) Else ShowEntity p(1)
	;affect theme
	If page=>11 Then ChannelPitch chTheme,30000 Else ChannelPitch chTheme,44010
	
	;FACIAL EXPRESSIONS
	For cyc=1 To 2
	 randy=Rnd(0,3)
     If randy=0 And pMouth(cyc)=>0 Then pMouth(cyc)=Rnd(-3,5)
     If pMouth(cyc)<0 Then pMouth(cyc)=0
     EntityTexture FindChild(p(cyc),"Head"),tMouth(pMouth(cyc)),0,2
	Next
	
 UpdateWorld
 Next
 TileImage gTile
 RenderWorld tween#

 ;DISPLAY
 DrawImage gLogoB,rX#(400),rY#(65)
 ;photo
 DrawImage gStory(page),rX#(400),rY#(250) 
 DrawImage gStoryBorder,rX#(400),rY#(250)
 ;scripts
 SetFont font(2)
 If page=1
  Outline("Our orders couldn't have been simpler.",rX#(400),rY#(375),40,20,0,240,240,130)
  Outline("We were despatched onto this island to",rX#(400),rY#(400),40,20,0,240,240,130)
  Outline("liberate the territory and restore order...",rX#(400),rY#(425),40,20,0,240,240,130)
 EndIf
 If page=2
  Outline("However, our Commander greatly under-",rX#(400),rY#(375),40,20,0,240,240,130)
  Outline("estimated the enemy and led us into a suicidal",rX#(400),rY#(400),40,20,0,240,240,130)
  Outline("war against HUNDREDS of Troopers!",rX#(400),rY#(425),40,20,0,240,240,130)
 EndIf
 If page=3
  Outline("The mission was a failure before we had",rX#(400),rY#(375),40,20,0,240,240,130)
  Outline("even set up camp! In the panic, some men ran",rX#(400),rY#(400),40,20,0,240,240,130)
  Outline("for their lives - never to be seen again...",rX#(400),rY#(425),40,20,0,240,240,130)
 EndIf
 If page=4
  Outline("Some surrendered to the enemy and",rX#(400),rY#(375),40,20,0,240,240,130)
  Outline("vowed to serve as Traitors...",rX#(400),rY#(400),40,20,0,240,240,130)
 EndIf
 If page=5
  Outline("Some weren't fortunate enough to make",rX#(400),rY#(375),40,20,0,240,240,130)
  Outline("either choice, as they were seized as Hostages...",rX#(400),rY#(400),40,20,0,240,240,130)
 EndIf
 If page=6
  Outline("Us? We sought refuge in the Woodlands",rX#(400),rY#(375),40,20,0,240,240,130)
  Outline("while we plotted our next move. But we couldn't",rX#(400),rY#(400),40,20,0,240,240,130)
  Outline("hide forever. We needed to take action...",rX#(400),rY#(425),40,20,0,240,240,130)
 EndIf
 If page=7
  Outline("We had the idea of camping out on either",rX#(400),rY#(375),40,20,0,240,240,130)
  Outline("side of the battlefield, thus sandwiching",rX#(400),rY#(400),40,20,0,240,240,130)
  Outline("each enemy in a blaze of machinegun fire!",rX#(400),rY#(425),40,20,0,240,240,130)
 EndIf
 If page=8
  Outline("It was a risky tactic that required perfect",rX#(400),rY#(375),40,20,0,240,240,130)
  Outline("judgement and marksmanship - as the slightest",rX#(400),rY#(400),40,20,0,240,240,130)
  Outline("miscalculation would see us shoot each other!",rX#(400),rY#(425),40,20,0,240,240,130)
 EndIf
 If page=9
  Outline("However, it was a risk we simply had to take.",rX#(400),rY#(375),40,20,0,240,240,130)
  Outline("Only then could we defeat so many enemies",rX#(400),rY#(400),40,20,0,240,240,130)
  Outline("and reach the Coast to make our getaway...",rX#(400),rY#(425),40,20,0,240,240,130)
 EndIf
 If page=10
  Outline("Once we had liberated the Coast, we seized",rX#(400),rY#(375),40,20,0,240,240,130)
  Outline("the choppers and ushered the Hostages to safety.",rX#(400),rY#(400),40,20,0,240,240,130)
  Outline("We were ready for our triumphant return home!",rX#(400),rY#(425),40,20,0,240,240,130)
 EndIf
 If page=11
  Outline("But just as we were boarding the last chopper,",rX#(400),rY#(375),40,20,0,240,240,130)
  Outline("my partner turned his gun on ME! He warned me",rX#(400),rY#(400),40,20,0,240,240,130)
  Outline("away from the door as he joined the others...",rX#(400),rY#(425),40,20,0,240,240,130)
 EndIf
 If page=12
  Outline("As he flew away, he screamed that the army",rX#(400),rY#(375),40,20,0,240,240,130)
  Outline("was now under HIS sole authority?! To this day,",rX#(400),rY#(400),40,20,0,240,240,130)
  Outline("i still don't understand what made him do it...",rX#(400),rY#(425),40,20,0,240,240,130)
 EndIf
 If page=13
  Outline("So here i am, stranded on a war-torn island.",rX#(400),rY#(366),40,20,0,240,240,130)
  Outline("To think, i sat opposite his gun all that time -",rX#(400),rY#(386),40,20,0,240,240,130)
  Outline("but never did i think he would turn it on ME!",rX#(400),rY#(406),40,20,0,240,240,130)
  Outline("Quite what his intentions are for that army,",rX#(400),rY#(426),40,20,0,240,240,130)
  Outline("i'll never know. Whatever it is, i do know",rX#(400),rY#(446),40,20,0,240,240,130)
  Outline("that it can't be good... i'm SURE of it!",rX#(400),rY#(466),40,20,0,240,240,130)
 EndIf
 ;exit
 DrawOption(1,rY#(510),"PAGE",page+"/13")
 DrawMenu(2,rY#(550),"<<< EXIT <<<")
 ;warnings
 SetFont font(1)
 If foc=1 And page=9 And gamCompleted=0 
  Outline("(Complete the game to reveal the full story!)",400,525,0,0,0,200,50,50)
 EndIf

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;free media
FreeEntity cam
FreeEntity light
For cyc=1 To 2
 FreeEntity p(cyc)
Next
;proceed
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
If game=1 Then screen=8 Else screen=1
End Function

;////////////////////////// 7. STORY SHOT /////////////////////////////////
Function StoryMaker()
;stop theme & load ambience
Loader("LOADING","HOLD YOUR FIRE!")
;location
optStage=25
LoadLocation()
;atmosphere
optAtmos=3
LoadAtmos()
camZ#=400
;CHARACTERS
no_plays=2
For cyc=1 To no_plays
 ;get actors
 If cyc=1
  p(cyc)=LoadAnimMesh("Characters/Player1/Player.3ds")
  pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Characters/Sequences/Gunners.3ds")
  pSeq(cyc,1)=ExtractAnimSeq(p(cyc),555,575,pSeq(cyc,100))
  HideEntity FindChild(p(cyc),"Flame")
  pX#(cyc)=wStageX#+10 : pZ#(cyc)=wStageZ#+450
  pY#(cyc)=wGround#-100 : pA#(cyc)=200
 EndIf
 If cyc=2
  p(cyc)=LoadAnimMesh("Characters/Player2/Player.3ds")
  pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Characters/Sequences/Gunners.3ds")
  pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1250,1280,pSeq(cyc,100))
  HideEntity FindChild(p(cyc),"Flame")
  pX#(cyc)=wStageX# : pZ#(cyc)=wStageZ#+460
  pY#(cyc)=wGround# : pA#(cyc)=10
 EndIf
 ;intiate
 Animate p(cyc),1,Rnd(1.0,2.0),pSeq(cyc,1),0
 ScaleEntity p(cyc),0.4,0.4,0.4 
 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
 RotateEntity p(cyc),0,pA#(cyc),0
 ;shadow
 pShadow(cyc)=LoadSprite("World/Sprites/Shadow.bmp",12)
 ScaleSprite pShadow(cyc),10,10
 RotateEntity pShadow(cyc),90,0,0
 SpriteViewMode pShadow(cyc),2
 EntityAlpha pShadow(cyc),0.2
 PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+0.4,pZ#(cyc)
Next
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
gamState=0 : optPause=0
go=0 : gotim=0 : keytim=10
While go=0

 Cls
 Repeat
  elapsed=MilliSecs()-time 
 Until elapsed
 ticks=elapsed/period
 tween#=Float(elapsed Mod period)/Float(period)
	 
 For k=1 To ticks
	time=time+period
	;If k=ticks Then CaptureWorld
	
	;PORTAL
	If KeyDown(1) Then go=1
	
    ;CAMERA
    Camera()
  	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 SetFont font(1)
 Outline("camX:"+camX#,rX#(100),rY#(100),0,0,0,240,240,240)
 Outline("camY:"+camY#,rX#(100),rY#(115),0,0,0,240,240,240)
 Outline("camZ:"+camZ#,rX#(100),rY#(130),0,0,0,240,240,240) 

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;restore music
Loader("LOADING","HOLD YOUR FIRE!")
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
;remove entities
FreeEntity world
FreeEntity cam 
FreeEntity camPivot
FreeEntity light
FreeEntity lightPivot
FreeEntity dummy
For cyc=1 To no_plays
 FreeEntity p(cyc)
 FreeEntity pShadow(cyc)
Next
;proceed
screen=1
End Function