;//////////////////////////////////////////////////////////////////////////////
;------------------------- MUHAMMAD PROJECT: EDITOR ---------------------------
;//////////////////////////////////////////////////////////////////////////////

;-------------------------------------------------------------------
;///////////////////// 51. EDIT CHARACTER //////////////////////////
;-------------------------------------------------------------------
Function Editor()
;loading
Loader("Please Wait","Loading Editor")
ResetTextures()
;camera
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
CameraZoom cam,1.5
CameraClsMode cam,0,1
PositionEntity cam,-219,35,-83
If GraphicsWidth()>1024 Then PositionEntity cam,-212,35,-79
RotateEntity cam,3,119,0
;atmosphere
AmbientLight 200,190,170
light=CreateLight(3)
PositionEntity light,-145,100,-70
RotateEntity light,90,0,0
LightRange light,500
LightConeAngles light,0,135
LightColor light,220,200,180
;load model
CopyChar(editChar,0)
oldRole=charRole(0)
cyc=1 : pChar(cyc)=0
pX#(cyc)=-257 : pY#(cyc)=11.5 : pZ#(cyc)=-124 
oldState=-1
LoadMuse(cyc)
LoadShadow(cyc)
PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
PointEntity light,p(cyc) 
;page properties
page=1 : no_pages=2
pageList(1)=11 : pageList(2)=12
foc=pageList(page) : oldfoc=foc
editExamine=0
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
go=0 : gotim=0 : keytim=10
While go=0
	
 Cls
 screenCall=0
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
    flashTim=flashTim+1
	If flashTim>30 Then flashTim=0  
	
	;PORTAL 
	gotim=gotim+1
	If gotim>20 And keytim=0
	 ;quit
	 If KeyDown(1) Then go=-1
	 ;activations
	 If KeyDown(28) Or ButtonPressed() Or (MouseDown(1) And MouseX()>rX#(400) And editExamine=0)
	  If foc=pageList(page)-1
	   PlaySound sMenuGo : keytim=10 : gotim=10
	   page=page+1
	   If page>no_pages Then page=1
	   foc=pageList(page)-1 
	  EndIf
	  If foc=pageList(page) Then go=1
	 EndIf
	 ;skip to renderer
	 If KeyDown(59) Then go=2
	EndIf
	;manage music
	ManageMusic()   
	
	;OPTION SELECTION
	If gotim>20 And keytim=0
	 ;list browsing
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
    EndIf
    ;limits
    If foc<1 Then foc=pageList(page)
	If foc>pageList(page) Then foc=1
	
	;CREATION POINTS
	If game=0 Then editPoints=200 Else editPoints=160
	editPoints=editPoints-charStrength(0)
	editPoints=editPoints-charAgility(0)      
	If editPoints<0 Then editPoints=0
		
	;1. PROFILE
	If page=1 And keytim=0
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or (MouseDown(2) And MouseX()>rX#(400) And editExamine=0)
	  If foc=2 
	   PlaySound sMenuBrowse : keytim=5
	   Repeat
	    charHome(0)=charHome(0)-1
	    If charHome(0)<1 Then charHome(0)=32
	   Until areaInhabitable(charHome(0))>0
	  EndIf
	  If foc=3 Then charRole(0)=charRole(0)-1 : PlaySound sMenuBrowse : keytim=8
	  If foc=4 Then charAge(0)=charAge(0)-1 : PlaySound sMenuBrowse : keytim=3
	  If foc=5 Then charHeight(0)=charHeight(0)-1 : PlaySound sMenuBrowse : keytim=3
	  If foc=6 Then charModel(0)=charModel(0)-1 : PlaySound sMenuBrowse : keytim=5  
	  If foc=7 Then charDemeanour(0)=charDemeanour(0)-1 : PlaySound sMenuBrowse : keytim=8   
	  If foc=8 Then charStrength(0)=charStrength(0)-1 : PlaySound sMenuBrowse : keytim=2
      If foc=9 Then charAgility(0)=charAgility(0)-1 : PlaySound sMenuBrowse : keytim=2
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or (MouseDown(1) And MouseX()>rX#(400) And editExamine=0) 
	  If foc=2 
	   PlaySound sMenuBrowse : keytim=5
	   Repeat
	    charHome(0)=charHome(0)+1
	    If charHome(0)>32 Then charHome(0)=1
	   Until areaInhabitable(charHome(0))>0
	  EndIf
	  If foc=3 Then charRole(0)=charRole(0)+1 : PlaySound sMenuBrowse : keytim=8
	  If foc=4 Then charAge(0)=charAge(0)+1 : PlaySound sMenuBrowse : keytim=3
	  If foc=5 Then charHeight(0)=charHeight(0)+1 : PlaySound sMenuBrowse : keytim=3
	  If foc=6 Then charModel(0)=charModel(0)+1 : PlaySound sMenuBrowse : keytim=5  
	  If foc=7 Then charDemeanour(0)=charDemeanour(0)+1 : PlaySound sMenuBrowse : keytim=8   
	  If foc=8 And editPoints>0 Then charStrength(0)=charStrength(0)+1 : PlaySound sMenuBrowse : keytim=2
      If foc=9 And editPoints>0 Then charAgility(0)=charAgility(0)+1 : PlaySound sMenuBrowse : keytim=2
	 EndIf 
	 ;refresh model
	 If KeyDown(28) Or ButtonPressed()
	  If foc=3 Then AdoptCostume(0,charRole(0)) : oldRole=charRole(0) : PlaySound sMenuGo : keytim=10
	  If foc=6 And charModel(0)<>editModel Then screenCall=1 : PlaySound sMenuGo : keytim=10
	 EndIf  
	 ;randomize
	 If KeyDown(57)
	  PlaySound sMenuBrowse : keytim=5
	  If foc=2 
	   Repeat
	    charHome(0)=Rnd(1,32)
	   Until areaInhabitable(charHome(0))>0
	  EndIf
	  If foc=3 Then charRole(0)=Rnd(0,1)
	  If foc=4 Then charAge(0)=Rnd(5,70)
	  If foc=5 Then charHeight(0)=Rnd(48,72)
	  If foc=6 Then charModel(0)=Rnd(1,no_models)
	  If foc=7 Then charDemeanour(0)=Rnd(1,3) 
	  If foc=8 Then charStrength(0)=Rnd(60,100)
      If foc=9 Then charAgility(0)=Rnd(60,100)
	 EndIf 
	 ;revert
	 If KeyDown(14)
	  PlaySound sMenuBrowse : keytim=10
	  If foc=2 Then charHome(0)=26
	  If foc=3 Then charRole(0)=0
	  If foc=4 Then charAge(0)=21
	  If foc=5 Then charHeight(0)=60
	  If foc=6 Then charModel(0)=1
	  If foc=7 Then charDemeanour(0)=2
	  If foc=8 Then charStrength(0)=75
      If foc=9 Then charAgility(0)=75
	 EndIf  
	EndIf
	
	;2. APPEARANCE
	If page=2 And keytim=0
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or (MouseDown(2) And MouseX()>rX#(400) And editExamine=0)
	  If foc=1 Then charHatStyle(0)=charHatStyle(0)-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=2 Then charUpperTurban(0)=charUpperTurban(0)-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=3 Then charLowerTurban(0)=charLowerTurban(0)-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=4 Then charHairStyle(0)=charHairStyle(0)-1 : PlaySound sMenuBrowse : keytim=5
      If foc=5 Then charHair(0)=charHair(0)-1 : PlaySound sMenuBrowse : keytim=5
      If foc=6 Then charFace(0)=charFace(0)-1 : PlaySound sMenuBrowse : keytim=5
      If foc=7 Then charEyes(0)=charEyes(0)-1 : PlaySound sMenuBrowse : keytim=8
      If foc=8 Then charUpperCostume(0)=charUpperCostume(0)-1 : charLowerCostume(0)=charUpperCostume(0) : PlaySound sMenuBrowse : keytim=5
      If foc=9 Then charUpperRobe(0)=charUpperRobe(0)-1 : charLowerRobe(0)=charUpperRobe(0) : PlaySound sMenuBrowse : keytim=5
      If foc=10 Then charTopless(0)=charTopless(0)-1 : PlaySound sMenuBrowse : keytim=8
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or (MouseDown(1) And MouseX()>rX#(400) And editExamine=0)
	  If foc=1 Then charHatStyle(0)=charHatStyle(0)+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=2 Then charUpperTurban(0)=charUpperTurban(0)+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=3 Then charLowerTurban(0)=charLowerTurban(0)+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=4 Then charHairStyle(0)=charHairStyle(0)+1 : PlaySound sMenuBrowse : keytim=5
      If foc=5 Then charHair(0)=charHair(0)+1 : PlaySound sMenuBrowse : keytim=5
      If foc=6 Then charFace(0)=charFace(0)+1 : PlaySound sMenuBrowse : keytim=5
      If foc=7 Then charEyes(0)=charEyes(0)+1 : PlaySound sMenuBrowse : keytim=8
      If foc=8 Then charUpperCostume(0)=charUpperCostume(0)+1 : charLowerCostume(0)=charUpperCostume(0) : PlaySound sMenuBrowse : keytim=5
      If foc=9 Then charUpperRobe(0)=charUpperRobe(0)+1 : charLowerRobe(0)=charUpperRobe(0) : PlaySound sMenuBrowse : keytim=5
      If foc=10 Then charTopless(0)=charTopless(0)+1 : PlaySound sMenuBrowse : keytim=8
	 EndIf 
	 ;randomize
	 If KeyDown(57)
	  PlaySound sMenuBrowse : keytim=5
	  If foc=1 Then charHatStyle(0)=Rnd(0,no_hatstyles)
	  If foc=2 Then charUpperTurban(0)=Rnd(1,no_turbans)
	  If foc=3 Then charLowerTurban(0)=Rnd(1,no_turbans)
	  If foc=4 Then charHairStyle(0)=Rnd(1,no_hairstyles)
      If foc=5 Then charHair(0)=Rnd(1,no_hairs)
      If foc=6 Then charFace(0)=Rnd(1,no_faces)
      If foc=7 Then charEyes(0)=Rnd(1,no_eyes)
      If foc=8 Then charUpperCostume(0)=Rnd(1,no_costumes) : charLowerCostume(0)=charUpperCostume(0)
      If foc=9 Then charUpperRobe(0)=Rnd(0,no_robes) : charLowerRobe(0)=charUpperRobe(0)
      If foc=10 Then charTopless(0)=Rnd(0,1)
	 EndIf  
	 ;revert
	 If KeyDown(14)
	  PlaySound sMenuBrowse : keytim=10 
      If foc=1 Then charHatStyle(0)=0
	  If foc=2 Then charUpperTurban(0)=1
	  If foc=3 Then charLowerTurban(0)=1
	  If foc=4 Then charHairStyle(0)=0
      If foc=5 Then charHair(0)=1
      If foc=6 Then charFace(0)=1
      If foc=7 Then charEyes(0)=1
      If foc=8 Then charUpperCostume(0)=1 : charLowerCostume(0)=charUpperCostume(0)
      If foc=9 Then charUpperRobe(0)=0 : charLowerRobe(0)=charUpperRobe(0)
      If foc=10 Then charTopless(0)=0
	 EndIf  
	EndIf  
	
    ;UPDATE MODEL
	;check limits
	CheckLimits(0)
	;update costume
	;If charRole(0)<>oldRole Then AdoptCostume(0,charRole(0))
	ApplyCostume(cyc)
	EntityTexture FindChild(p(cyc),"Head"),tEyebrows(charDemeanour(0)),0,3  
	;scale
	scaler#=0.035+(Float#(charHeight(0))*0.000416)
    ScaleEntity p(cyc),scaler#,scaler#,scaler#  
    scaler#=7.0+(Float#(charHeight(0))/10)
    ScaleSprite pShadow(cyc),scaler#,scaler#
    ;orientation
    If MouseX()>rX#(120) And MouseX()<rX#(300) And MouseY()>rY#(100) And MouseY()<rY#(550)
     If (MouseDown(1) Or MouseDown(2)) And editExamine=0 Then PlaySound sMenuSelect : editExamine=1 : void=MouseXSpeed()
    EndIf
    If MouseDown(1)=0 And MouseDown(2)=0 And editExamine=1 Then PlaySound sMenuSelect : editExamine=0
    If editExamine=1
     TurnEntity p(cyc),0,MouseXSpeed()+360,0
    Else
     RotateEntity p(cyc),0,345,0
    EndIf
    ;eyeballs
    randy=Rnd(0,200)
    If randy=0   
     pSquintRevert(cyc)=Rnd(-30,45)
     If pSquintRevert(cyc)<0 Then pSquintRevert(cyc)=0
    EndIf 
    If randy=1 Then pBlinkTim(cyc)=Rnd(10,20)
    pBlinkTim(cyc)=pBlinkTim(cyc)-1
    If pBlinkTim(cyc)<0 Then pBlinkTim(cyc)=0
    If pBlinkTim(cyc)>5 Then pSquintTarget(cyc)=100 Else pSquintTarget(cyc)=pSquintRevert(cyc)
    If pBlinkTim(cyc)>0 Then pSquintSpeed(cyc)=15 Else pSquintSpeed(cyc)=3
    If pSquint(cyc)<pSquintTarget(cyc) Then pSquint(cyc)=pSquint(cyc)+pSquintSpeed(cyc)
    If pSquint(cyc)>pSquintTarget(cyc) Then pSquint(cyc)=pSquint(cyc)-pSquintSpeed(cyc)
    scaler#=0.909-PercentOf#(0.18,pSquint(cyc))
    ScaleEntity FindChild(p(cyc),"L_Eye"),scaler#,scaler#,scaler#
    scaler#=0.909-PercentOf#(0.26,pSquint(cyc))
    ScaleEntity FindChild(p(cyc),"R_Eye"),scaler#,scaler#,scaler#
    
    ;ANIMATIONS
    ;get required state
    oldState=pState(cyc)
    pState(cyc)=1
    ;trigger new stance
    If pState(cyc)<>oldState Then pAnimTim(cyc)=0
    If pState(cyc)<>oldState And pState(cyc)<30
     Animate p(cyc),1,Rnd#(0.1,0.5),pSeq(cyc,pState(cyc)),10
    EndIf 
    pAnimTim(cyc)=pAnimTim(cyc)+1

 UpdateWorld
 Next

 ;underlying images
 DrawImage gBackground,rX#(400),rY#(300)
 ;DrawImage gLogo(1),rX#(400),rY#(215)

 RenderWorld 1

 ;DISPLAY
 advice$="" : adviceX=0 : adviceY=0
 warning$="" : warnX=0 : warnY=0 
 ;1. PROFILE
 If page=1
  ;main options
  x=590 : y=65 : pointsY=0
  DrawOption(1,rX#(x),rY#(y),"Name",charName$(0)) : y=y+42
  DrawOption(2,rX#(x),rY#(y),"Hometown",areaName$(charHome(0))) : y=y+42
  DrawOption(3,rX#(x),rY#(y),"Role",textRole$(charRole(0))) : y=y+48
  DrawOption(4,rX#(x),rY#(y),"Age",charAge(0)+"yrs") : y=y+42
  DrawOption(5,rX#(x),rY#(y),"Height",GetHeight$(charHeight(0))) : y=y+48
  DrawOption(6,rX#(x),rY#(y),"Build",textBuild$(charModel(0))) : y=y+42
  DrawOption(7,rX#(x),rY#(y),"Demeanour",textDemeanour$(charDemeanour(0))) : y=y+48
  DrawOption(8,rX#(x),rY#(y),"Strength",charStrength(0)+"%") : editPointsY(1)=rY#(y) : y=y+42
  DrawOption(9,rX#(x),rY#(y),"Agility",charAgility(0)+"%") : editPointsY(2)=rY#(y) : y=y+42
  DrawOption(10,rX#(x),rY#(490),">>> APPEARANCE >>>","")
  DrawOption(11,rX#(x),rY#(535),"<<< SAVE & EXIT <<<","")
  ;career points
  If foc=>8 And foc=<9
   SetFont fontStory(2)
   If editPoints>0 Then Outline("("+editPoints+" Points Remaining)",rX#(x),editPointsY(foc-7)+13,0,0,0,100,200,100)
   If editPoints=0 And flashTim=<20 Then Outline("(No Points Remaining!)",rX#(x),editPointsY(foc-7)+13,0,0,0,255,50,50)
  EndIf
  ;enter name
  y=65
  If EnterName() Or ButtonPressed() Or (MouseDown(1) And MouseX()>rX#(400) And editExamine=0)
   If foc=1 And gotim>40 And keytim=0
    PlaySound sMenuBrowse : keytim=10 : FlushKeys()
    DrawOption(1,rX#(x),rY#(y),"Name","     ") : Flip
    Locate rX#(x)+10,rY#(y)-12 : Color 0,0,0
    SetFont font(10) 
    oldName$=charName$(0)
    charName$(0)=Left$(Input$(""),16) 
    If charName$(0)="" Then charName$(0)=oldName$
   EndIf
  EndIf
 EndIf
 ;2. APPEARANCE
 If page=2
  x=590 : y=65
  DrawOption(1,rX#(x),rY#(y),"Headwear",textHeadwear$(charHatStyle(0))) : y=y+40
  If charHatStyle(0)=2 Or charHatStyle(0)=3 Or (charHatStyle(0)=>6 And charHatStyle(0)=<11) Then namer$=charUpperTurban(0)+" / "+no_turbans Else namer$="N/A"
  If charHatStyle(0)=>6 And charHatStyle(0)=<11 Then header$="Veil" Else header$="Upper Turban" 
  DrawOption(2,rX#(x),rY#(y),header$,namer$) : y=y+40
  If charHatStyle(0)=1 Or charHatStyle(0)=3 Then namer$=charLowerTurban(0)+" / "+no_turbans Else namer$="N/A"
  DrawOption(3,rX#(x),rY#(y),"Lower Turban",namer$) : y=y+45
  DrawOption(4,rX#(x),rY#(y),"Hair Style",textHair$(charHairStyle(0))) : y=y+40
  DrawOption(5,rX#(x),rY#(y),"Hair Colour",charHair(0)+" / "+no_hairs) : y=y+40
  DrawOption(6,rX#(x),rY#(y),"Face",charFace(0)+" / "+no_faces) : y=y+40
  DrawOption(7,rX#(x),rY#(y),"Eyes",charEyes(0)+" / "+no_eyes) : y=y+45
  DrawOption(8,rX#(x),rY#(y),"Costume",charUpperCostume(0)+" / "+no_costumes) : y=y+40
  If charUpperRobe(0)>0 Then namer$=charUpperRobe(0)+" / "+no_robes Else namer$="None"
  DrawOption(9,rX#(x),rY#(y),"Robe",namer$) : y=y+40
  DrawOption(10,rX#(x),rY#(y),"Topless",textYesNo$(charTopless(0))) : y=y+40
  DrawOption(11,rX#(x),rY#(490),">>> PROFILE >>>","")
  DrawOption(12,rX#(x),rY#(535),"<<< SAVE & EXIT <<<","")
 EndIf
 ;advice & warnings
 If warnX>0 And warnY>0
  SetFont fontStory(2)
  If flashTim=<20 Then Outline(warning$,warnX,warnY,0,0,0,255,50,50)
 Else
  SetFont fontStory(2)
  If adviceX>0 And adviceY>0 And flashTim=<20 Then Outline(advice$,adviceX,adviceY,0,0,0,100,200,100)
 EndIf
 ;destiny
 If game=0 Then DescribeDestiny(editChar,rX#(400),rY#(580))
 ;loading call
 If screenCall=1
  ;QuickLoader(rX#(400),rY#(300),"Please Wait","Reloading Character")
  Loader("Please Wait","Reloading Character")
  FreeEntity p(cyc)
  LoadMuse(cyc)
  oldState=-1
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 If go=0
  DrawImage gCursor,MouseX(),MouseY()
  If editExamine=0 And MouseX()>rX#(120) And MouseX()<rX#(300) And MouseY()>rY#(100) And MouseY()<rY#(550)
   SetFont font(3)
   Outline("CLICK TO EXAMINE",MouseX()+5,MouseY()-19,0,0,0,255,240,100)
  EndIf
 EndIf

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go>0 Then PlaySound sMenuGo Else PlaySound sMenuBack
;save changes
If go>0
 Loader("Please Wait","Saving Character")
 CopyChar(0,editChar)
 ;UpdateRole(editChar)
 ;MoveToLocation(editChar,charHome(editChar))
 SaveChar(editChar,slot)
 slotName$(slot)=charName$(charStar)
EndIf
;free entities
FreeTimer timer
FreeEntity cam
FreeEntity light
FreeEntity p(cyc)
FreeEntity pShadow(cyc)
;restore textures
If go=<0 Then Loader("Please Wait","Closing Editor")
RestoreTextures()
;proceed
screen=12
If game=1
 If go=-1 Then screen=10 : slotActive(slot)=0
 If go=1
  MoveToLocation(charStar,18)
  charX#(charStar)=100 : charY#(charStar)=145 : charZ#(charStar)=190 : charA#(charStar)=135
  camX#=480 : camY#=150 : camZ#=-120
  gamLocation=charLocation(charStar)
  gamOldLocation=gamLocation 
  screen=50
 EndIf
EndIf
If go=2 Then screen=60
End Function 

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;INITIALISE CREATION MODEL
Function LoadMuse(cyc)
 ;load model
 editModel=charModel(pChar(cyc))
 p(cyc)=LoadAnimMesh("Characters/Models/Model0"+editModel+".3ds")
 For v=1 To weapList
  If FindChild(p(cyc),weapFile$(v))>0
   HideEntity FindChild(p(cyc),weapFile$(v))
  EndIf
 Next
 For nail=1 To 3
  HideEntity FindChild(p(cyc),"Nail0"+nail)
 Next
 ;orientation
 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc) 
 RotateEntity p(cyc),0,345,0
 ;load animations
 If GetGender(pChar(cyc))=1
  pSeq(cyc,1005)=LoadAnimSeq(p(cyc),"Characters/Animations/Borrowed05.3ds")
  pSeq(cyc,1)=ExtractAnimSeq(p(cyc),1625,1665,pSeq(cyc,1005))
 Else
  pSeq(cyc,1011)=LoadAnimSeq(p(cyc),"Characters/Animations/Exclusive01.3ds")
  pSeq(cyc,1)=ExtractAnimSeq(p(cyc),10,50,pSeq(cyc,1011))
 EndIf
 ;reset state
 Animate p(cyc),1,1,pSeq(cyc,1),0
 pState(cyc)=-1
End Function

;IDENTIFY LIMBS
Function GetLimbs(cyc)
 ;identify variables
 char=pChar(cyc)
 coz=charUpperCostume(char)
 If charTopless(char) Then coz=1+GetGender(pChar(cyc))
 If charUpperRobe(char)>0 And charTopless(char)=0 Then robe=2 Else robe=1
 ;reset entries
 For count=1 To 50
  pLimb(cyc,count)=0 
 Next
 ;head
 pLimb(cyc,1)=FindChild(p(cyc),"Head")
 pLimb(cyc,2)=FindChild(p(cyc),"L_Ear")
 pLimb(cyc,3)=FindChild(p(cyc),"R_Ear")
 pLimb(cyc,4)=FindChild(p(cyc),"Neck")
 ;body
 pLimb(cyc,5)=FindChild(p(cyc),"Body")
 ;left arm
 pLimb(cyc,6)=FindChild(p(cyc),"L_Bicep")
 If tArmType(coz,robe)=9
  EntityAlpha FindChild(p(cyc),"L_Arm_B"),1
  EntityAlpha FindChild(p(cyc),"L_Arm"),0
  pLimb(cyc,7)=FindChild(p(cyc),"L_Arm_B")  
 Else
  EntityAlpha FindChild(p(cyc),"L_Arm"),1
  EntityAlpha FindChild(p(cyc),"L_Arm_B"),0
  pLimb(cyc,7)=FindChild(p(cyc),"L_Arm")
 EndIf
 pLimb(cyc,8)=FindChild(p(cyc),"L_Hand")
 pLimb(cyc,9)=FindChild(p(cyc),"L_Thumb01")
 pLimb(cyc,10)=FindChild(p(cyc),"L_Thumb02")
 For count=1 To 8
  pLimb(cyc,10+count)=FindChild(p(cyc),"L_Finger0"+count)
 Next
 ;right arm
 pLimb(cyc,19)=FindChild(p(cyc),"R_Bicep")
 If tArmType(coz,robe)=9
  EntityAlpha FindChild(p(cyc),"R_Arm_B"),1
  EntityAlpha FindChild(p(cyc),"R_Arm"),0
  pLimb(cyc,20)=FindChild(p(cyc),"R_Arm_B")
 Else
  EntityAlpha FindChild(p(cyc),"R_Arm"),1
  EntityAlpha FindChild(p(cyc),"R_Arm_B"),0
  pLimb(cyc,20)=FindChild(p(cyc),"R_Arm")
 EndIf
 pLimb(cyc,21)=FindChild(p(cyc),"R_Hand")
 pLimb(cyc,22)=FindChild(p(cyc),"R_Thumb01")
 pLimb(cyc,23)=FindChild(p(cyc),"R_Thumb02")
 For count=1 To 8
  pLimb(cyc,23+count)=FindChild(p(cyc),"R_Finger0"+count)
 Next
 ;legs
 coz=charLowerCostume(char)
 If charLowerRobe(char)>0 Then robe=2 Else robe=1
 pLimb(cyc,36)=FindChild(p(cyc),"Hips")
 If tLegType(coz,robe)=9
  EntityAlpha FindChild(p(cyc),"L_Thigh_B"),1
  EntityAlpha FindChild(p(cyc),"L_Thigh"),0
  pLimb(cyc,39)=FindChild(p(cyc),"L_Thigh_B")
  EntityAlpha FindChild(p(cyc),"L_Leg_B"),1
  EntityAlpha FindChild(p(cyc),"L_Leg"),0
  pLimb(cyc,40)=FindChild(p(cyc),"L_Leg_B")
 Else
  EntityAlpha FindChild(p(cyc),"L_Thigh"),1
  EntityAlpha FindChild(p(cyc),"L_Thigh_B"),0
  pLimb(cyc,39)=FindChild(p(cyc),"L_Thigh")
  EntityAlpha FindChild(p(cyc),"L_Leg"),1
  EntityAlpha FindChild(p(cyc),"L_Leg_B"),0
  pLimb(cyc,40)=FindChild(p(cyc),"L_Leg")
 EndIf
 pLimb(cyc,41)=FindChild(p(cyc),"L_Foot")
 If tLegType(coz,robe)=9
  EntityAlpha FindChild(p(cyc),"R_Thigh_B"),1
  EntityAlpha FindChild(p(cyc),"R_Thigh"),0
  pLimb(cyc,42)=FindChild(p(cyc),"R_Thigh_B") 
  EntityAlpha FindChild(p(cyc),"R_Leg_B"),1
  EntityAlpha FindChild(p(cyc),"R_Leg"),0 
  pLimb(cyc,43)=FindChild(p(cyc),"R_Leg_B")
 Else
  EntityAlpha FindChild(p(cyc),"R_Thigh"),1
  EntityAlpha FindChild(p(cyc),"R_Thigh_B"),0
  pLimb(cyc,42)=FindChild(p(cyc),"R_Thigh") 
  EntityAlpha FindChild(p(cyc),"R_Leg"),1
  EntityAlpha FindChild(p(cyc),"R_Leg_B"),0  
  pLimb(cyc,43)=FindChild(p(cyc),"R_Leg")
 EndIf
 pLimb(cyc,44)=FindChild(p(cyc),"R_Foot")
 ;eyes
 pLimb(cyc,45)=FindChild(p(cyc),"L_Eye")
 pLimb(cyc,46)=FindChild(p(cyc),"R_Eye")
End Function

;MAJOR LIMB?
Function MajorLimb(limb)
 value=1
 If limb=>45 And limb=<46 Then value=0 ;eyes
 If limb=>2 And limb=<3 Then value=0 ;ears
 If limb=>9 And limb=<18 Then value=0 ;left fingers
 If limb=>22 And limb=<31 Then value=0 ;right fingers
 Return value
End Function

;DESCRIBE LIMB
Function DescribeLimb$(limb)
 namer$="limb"
 If limb=>2 And limb=<3 Then namer$="ear"
 If limb=>45 And limb=<46 Then namer$="eye"
 If limb=6 Or limb=7 Or limb=19 Or limb=20 Then namer$="arm"
 If limb=8 Or limb=21 Then namer$="hand"
 If (limb=>9 And limb=<10) Or (limb=>22 And limb=<23) Then namer$="thumb"
 If (limb=>11 And limb=<18) Or (limb=>24 And limb=<31) Then namer$="finger" 
 If limb=39 Or limb=40 Or limb=41 Or limb=43 Then namer$="leg"
 If limb=42 Or limb=44 Then namer$="foot"
 Return namer$
End Function

;APPLY COSTUME
Function ApplyCostume(cyc)
 GetLimbs(cyc)
 ApplyHairstyle(cyc)
 ApplyHeadwear(cyc)
 ApplyClothing(cyc) 
End Function

;REMOVE ALL HAIR
Function RemoveHair(cyc)
 For count=1 To 20
  If FindChild(p(cyc),hairFile$(count))>0
   EntityAlpha FindChild(p(cyc),hairFile$(count)),0
  EndIf
 Next
End Function

;GET HAIR COMPONENTS
Function GetHairComponents(cyc)
 char=pChar(cyc)
 showHairA$="" : showHairB$=""
 If charHairStyle(char)=5 Then showHairA$="H_Bald" : showHairB$=""
 If charHairStyle(char)=6 Then showHairA$="H_Oaf" : showHairB$=""
 If charHairStyle(char)=7 Then showHairA$="H_Recede" : showHairB$=""
 If charHairStyle(char)=8 Then showHairA$="H_Short" : showHairB$=""
 If charHairStyle(char)=9 Then showHairA$="H_Raised" : showHairB$=""
 If charHairStyle(char)=10 Then showHairA$="H_Quiff" : showHairB$=""
 If charHairStyle(char)=11 Then showHairA$="H_Side" : showHairB$=""
 If charHairStyle(char)=12 Then showHairA$="H_Part" : showHairB$=""
 If charHairStyle(char)=13 Then showHairA$="H_Mop" : showHairB$=""
 If charHairStyle(char)=14 Then showHairA$="H_Thick" : showHairB$=""
 If charHairStyle(char)=15 Then showHairA$="H_Full" : showHairB$=""  
 If charHairStyle(char)=16 Then showHairA$="H_Curly" : showHairB$=""
 If charHairStyle(char)=17 Then showHairA$="H_Afro" : showHairB$=""
 If charHairStyle(char)=18 Then showHairA$="H_Buzz" : showHairB$=""
 If charHairStyle(char)=19 Then showHairA$="H_Spikey" : showHairB$=""
 If charHairStyle(char)=20 Then showHairA$="H_Punk" : showHairB$=""
 If charHairStyle(char)=21 Then showHairA$="H_Rows" : showHairB$=""
 If charHairStyle(char)=22 Then showHairA$="H_Bald" : showHairB$="H_Pony"
 If charHairStyle(char)=23 Then showHairA$="H_Recede" : showHairB$="H_Pony"
 If charHairStyle(char)=24 Then showHairA$="H_Short" : showHairB$="H_Pony"
 If charHairStyle(char)=25 Then showHairA$="H_Raised" : showHairB$="H_Pony"
 If charHairStyle(char)=26 Then showHairA$="H_Quiff" : showHairB$="H_Pony"
 If charHairStyle(char)=27 Then showHairA$="H_Side" : showHairB$="H_Pony"
 If charHairStyle(char)=28 Then showHairA$="H_Part" : showHairB$="H_Pony"
 If charHairStyle(char)=29 Then showHairA$="H_Mop" : showHairB$="H_Pony"  
 If charHairStyle(char)=30 Then showHairA$="H_Thick" : showHairB$="H_Pony"
 If charHairStyle(char)=31 Then showHairA$="H_Curly" : showHairB$="H_Pony"
 If charHairStyle(char)=32 Then showHairA$="H_Punk" : showHairB$="H_Pony"
 If charHairStyle(char)=33 Then showHairA$="H_Rows" : showHairB$="H_Pony"
 If charHairStyle(char)=34 Then showHairA$="H_Bald" : showHairB$="H_Long"
 If charHairStyle(char)=35 Then showHairA$="H_Recede" : showHairB$="H_Long"
 If charHairStyle(char)=36 Then showHairA$="H_Short" : showHairB$="H_Long"
 If charHairStyle(char)=37 Then showHairA$="H_Raised" : showHairB$="H_Long"
 If charHairStyle(char)=38 Then showHairA$="H_Quiff" : showHairB$="H_Long"
 If charHairStyle(char)=39 Then showHairA$="H_Side" : showHairB$="H_Long"
 If charHairStyle(char)=40 Then showHairA$="H_Part" : showHairB$="H_Long"
 If charHairStyle(char)=41 Then showHairA$="H_Mop" : showHairB$="H_Long"
 If charHairStyle(char)=42 Then showHairA$="H_Thick" : showHairB$="H_Long"  
 If charHairStyle(char)=43 Then showHairA$="H_Curly" : showHairB$="H_Long"
 If charHairStyle(char)=44 Then showHairA$="H_Punk" : showHairB$="H_Long"
 If charHairStyle(char)=45 Then showHairA$="H_Rows" : showHairB$="H_Long"
 ;hat filter
 If charHatStyle(char)=1 Or charHatStyle(char)=7
  If showHairA$="H_Raised" Or showHairA$="H_Side" Or showHairA$="H_Part" Or showHairA$="H_Mop" Or showHairA$="H_Thick" Or showHairA$="H_Curly"
   showHairA$="H_Short"
  EndIf
 EndIf
 If charHairStyle(char)=>5
  If (charHatStyle(char)=>2 And charHatStyle(char)=<3) Or (charHatStyle(char)=>8 And charHatStyle(char)=<9)
   If showHairA$="H_Oaf" Or showHairA$="H_Full" Then showHairA$="H_Oaf" Else showHairA$="H_Bald"
  EndIf
 EndIf
 If (charHatStyle(char)=>4 And charHatStyle(char)=<5) Or (charHatStyle(char)=>10 And charHatStyle(char)=<11)
  showHairA$="" : showHairB$=""
 EndIf
End Function

;APPLY HAIRSTYLE
Function ApplyHairstyle(cyc)
 ;identify variables
 char=pChar(cyc)
 ;hide all by default
 RemoveHair(cyc)
 ;determine style
 GetHairComponents(cyc)
 ;compose hair
 If showHairA$<>""
  EntityAlpha FindChild(p(cyc),showHairA$),1
  EntityTexture FindChild(p(cyc),showHairA$),tHair(charHair(char)),0,1
  tHairAccess(charHair(char))=1
 EndIf
 If showHairB$<>""
  EntityAlpha FindChild(p(cyc),showHairB$),1 
  EntityTexture FindChild(p(cyc),showHairB$),tHair(charHair(char)),0,1
  tHairAccess(charHair(char))=1
  If showHairB$="H_Pony" Then EntityTexture FindChild(p(cyc),showHairB$),tPony,0,2
 EndIf
 ;add shaved layer
 If charHairStyle(char)=>1 And charHairStyle(char)=<4
  EntityTexture FindChild(p(cyc),"Head"),tShaved(charHairStyle(char)),0,2
 Else
  EntityTexture FindChild(p(cyc),"Head"),tMouth(0),0,2 
 EndIf
 If showHairA$="H_Buzz" Or showHairA$="H_Rows" Then EntityTexture FindChild(p(cyc),"Head"),tShaved(3),0,2
End Function

;APPLY HEADWEAR
Function ApplyHeadwear(cyc)
 char=pChar(cyc)
 ;hide by default
 HideEntity FindChild(p(cyc),"TurbanA")
 HideEntity FindChild(p(cyc),"TurbanB")
 HideEntity FindChild(p(cyc),"Hood")
 HideEntity FindChild(p(cyc),"Helmet")
 ShowEntity FindChild(p(cyc),"L_Ear")
 ShowEntity FindChild(p(cyc),"R_Ear")
 ;offset turbans
 offset#=3.1
 If charHairStyle(char)=<4 Then offset#=offset#+3.15
 limb=FindChild(p(cyc),"TurbanA")
 PositionEntity limb,EntityX(limb),EntityY(limb),offset#
 limb=FindChild(p(cyc),"TurbanB")
 PositionEntity limb,EntityX(limb),EntityY(limb),offset#
 ;headband
 If charHatStyle(char)=1 Or charHatStyle(char)=3 Or charHatStyle(char)=7 Or charHatStyle(char)=9
  ShowEntity FindChild(p(cyc),"TurbanB")
  EntityTexture FindChild(p(cyc),"TurbanB"),tTurban(charLowerTurban(char)),0,1
  tTurbanAccess(charLowerTurban(char))=1
 EndIf
 ;turban
 If charHatStyle(char)=2 Or charHatStyle(char)=3 Or charHatStyle(char)=8 Or charHatStyle(char)=9
  ShowEntity FindChild(p(cyc),"TurbanA")
  EntityTexture FindChild(p(cyc),"TurbanA"),tTurban(charUpperTurban(char)),0,1
  tTurbanAccess(charUpperTurban(char))=1
 EndIf
 ;hood
 If (charHatStyle(char)=4 Or charHatStyle(char)=10) And tHeadwear(charUpperCostume(char))>0
  ShowEntity FindChild(p(cyc),"Hood")
  EntityTexture FindChild(p(cyc),"Hood"),tHeadwear(charUpperCostume(char)),0,1
  tHeadwearAccess(charUpperCostume(char))=1
 EndIf
 ;helmet
 If (charHatStyle(char)=5 Or charHatStyle(char)=11) And tHeadwear(charUpperCostume(char))>0
  ShowEntity FindChild(p(cyc),"Helmet")
  EntityTexture FindChild(p(cyc),"Helmet"),tHeadwear(charUpperCostume(char)),0,1
  tHeadwearAccess(charUpperCostume(char))=1
  EntityShininess FindChild(p(cyc),"Helmet"),0.1
  HideEntity FindChild(p(cyc),"L_Ear")
  HideEntity FindChild(p(cyc),"R_Ear")
 EndIf
 ;veils
 If FindChild(p(cyc),"Veil")>0
  HideEntity FindChild(p(cyc),"Veil")
  If charHatStyle(char)=>6 And charHatStyle(char)=<11
   ShowEntity FindChild(p(cyc),"Veil")
   EntityTexture FindChild(p(cyc),"Veil"),tTurban(charUpperTurban(char)),0,1
   tTurbanAccess(charUpperTurban(char))=1
  EndIf
 EndIf
End Function

;APPLY CLOTHING
Function ApplyClothing(cyc)
 ;identify variables
 char=pChar(cyc)
 coz=charUpperCostume(char)
 If charTopless(char) Then coz=1+GetGender(pChar(cyc))
 If charUpperRobe(char)>0 And charTopless(char)=0 Then robe=2 Else robe=1
 ;head
 For limb=1 To 4
  EntityTexture pLimb(cyc,limb),tFace(charFace(char)),0,1
  tFaceAccess(charFace(char))=1
  If limb=>2 And limb=<3 Then EntityTexture pLimb(cyc,limb),tEars,0,3
 Next
 ;eyes
 For limb=45 To 46
  EntityTexture pLimb(cyc,limb),tEyes(charEyes(char)),0,1
  ;EntityShininess pLimb(cyc,limb),0.1
  tEyesAccess(charEyes(char))=1
 Next
 ;body
 limb=5
 EntityTexture pLimb(cyc,limb),tBlank,0,2
 EntityTexture pLimb(cyc,limb),tBlank,0,3
 EntityTexture pLimb(cyc,limb),tBody(coz,robe),0,1
 tBodyAccess(coz,robe)=1
 If robe=2 And charUpperRobe(char)>0
  EntityTexture pLimb(cyc,limb),tBodyRobe(charUpperRobe(char)),0,3  
  tBodyRobeAccess(charUpperRobe(char))=1
 EndIf
 If GetRace(char)>1 And tBodyType(coz,robe)>0
  EntityTexture pLimb(cyc,limb),tBodyShade(tBodyType(coz,robe)+(GetRace(char)-2)),0,2  
  tBodyShadeAccess(tBodyType(coz,robe)+(GetRace(char)-2))=1
 EndIf
 ;left arm
 For limb=6 To 7
  EntityTexture pLimb(cyc,limb),tBlank,0,2
  EntityTexture pLimb(cyc,limb),tBlank,0,3
  EntityTexture pLimb(cyc,limb),tArm(coz,robe),0,1
  tArmAccess(coz,robe)=1
  If robe=2 And charUpperRobe(char)>0
   EntityTexture pLimb(cyc,limb),tArmRobe(charUpperRobe(char)),0,3  
   tArmRobeAccess(charUpperRobe(char))=1
  EndIf
  If GetRace(char)>1 And tArmType(coz,robe)>0
   EntityTexture pLimb(cyc,limb),tArmShade(tArmType(coz,robe)+(GetRace(char)-2)),0,2
   tArmShadeAccess(tArmType(coz,robe)+(GetRace(char)-2))=1
  EndIf
 Next
 ;right arm
 For limb=19 To 20
  EntityTexture pLimb(cyc,limb),tBlank,0,2
  EntityTexture pLimb(cyc,limb),tArm(coz,1),0,1
  tArmAccess(coz,1)=1
  If GetRace(char)>1 And tArmType(coz,1)>0
   EntityTexture pLimb(cyc,limb),tArmShade(tArmType(coz,1)+(GetRace(char)-2)),0,2
   tArmShadeAccess(tArmType(coz,1)+(GetRace(char)-2))=1
  EndIf
 Next
 ;hands
 For limb=8 To 31
  If limb<>19 And limb<>20
   EntityTexture pLimb(cyc,limb),tBlank,0,2
   If GetRace(char)>1
    EntityTexture pLimb(cyc,limb),tHandShade(GetRace(char)-1),0,2
   EndIf
  EndIf
 Next
 ;legs
 coz=charLowerCostume(char)
 If charLowerRobe(char)>0 Then robe=2 Else robe=1
 For limb=36 To 44
  If pLimb(cyc,limb)>0
   EntityTexture pLimb(cyc,limb),tBlank,0,2
   EntityTexture pLimb(cyc,limb),tBlank,0,3
   EntityTexture pLimb(cyc,limb),tLegs(coz,robe),0,1
   tLegsAccess(coz,robe)=1 
   If robe=2 And charLowerRobe(char)>0
    EntityTexture pLimb(cyc,limb),tLegRobe(charLowerRobe(char)),0,3  
    tLegRobeAccess(charLowerRobe(char))=1
   EndIf
   If GetRace(char)>1 And tLegType(coz,robe)>0
    EntityTexture pLimb(cyc,limb),tLegShade(tLegType(coz,robe)+(GetRace(char)-2)),0,2 
    tLegShadeAccess(tLegType(coz,robe)+(GetRace(char)-2))=1
   EndIf
  EndIf
 Next
End Function

;CHANGE VISIBILITY
Function ChangeVisibility(cyc,alpha#)
 ;body
 For limb=1 To 50
  If pLimb(cyc,limb)>0 And pScar(cyc,limb)=<4
   EntityAlpha pLimb(cyc,limb),alpha#
  EndIf
 Next
 ;hair
 GetHairComponents(cyc)
 If showHairA$<>""
  EntityAlpha FindChild(p(cyc),showHairA$),alpha#
 EndIf
 If showHairB$<>""
  EntityAlpha FindChild(p(cyc),showHairB$),alpha#
 EndIf
 ;headwear
 EntityAlpha FindChild(p(cyc),"TurbanA"),alpha#
 EntityAlpha FindChild(p(cyc),"TurbanB"),alpha#
 EntityAlpha FindChild(p(cyc),"Hood"),alpha#
 EntityAlpha FindChild(p(cyc),"Helmet"),alpha#
End Function

;CHANGE COMPONENTS TO MATCH BODY SIZE 
Function UpdateSize(cyc)
 ;model size
 scaler#=0.035+(Float#(charHeight(pChar(cyc)))*0.000416)
 ScaleEntity p(cyc),scaler#,scaler#,scaler# 
 ;pivot dimensions
 EntityRadius pPivot(cyc),6,TranslateHeight#(cyc,36)/2
 ;shadow size
 scaler#=7.0+(Float#(charHeight(pChar(cyc)))/10)
 ScaleSprite pShadow(cyc),scaler#,scaler#
End Function

;DETERMINE RACE
Function GetRace(char) ;0/1=white, 2=asian, 3=black
 value=1
 If tFaceType(charFace(char))>0 Then value=tFaceType(charFace(char))
 Return value
End Function

;DETERMINE GENDER
Function GetGender(char) ;0=male, 1=female
 value=0
 If charModel(char)=0 Then value=1
 Return value
End Function

;GET VOICE TONE
Function GetVoice(cyc)
 ;link to model
 voice=22050
 If charModel(pChar(cyc))=0 Then voice=27000
 If charModel(pChar(cyc))=1 Then voice=24000
 If charModel(pChar(cyc))=3 Then voice=20000
 If charModel(pChar(cyc))=4 Then voice=18000
 ;filter through height
 factor#=100
 If charHeight(pChar(cyc))>60 Then factor#=factor#-(charHeight(pChar(cyc))-60)
 If charHeight(pChar(cyc))<60 Then factor#=factor#+(60-charHeight(pChar(cyc)))
 voice=PercentOf#(voice,factor#)
 Return voice
End Function

;CALCULATE HEIGHT IN FEET & INCHES
Function GetHeight$(value)
 feet=1+(value/12)
 inches=value-((feet-1)*12)
 If inches<0 Then inches=0
 figure$=feet+"'"+inches+"''"
 Return figure$
End Function

;ADOPT COSTUME (for certain role)
Function AdoptCostume(char,role)
 ;civilian
 If role=0
  charUpperTurban(char)=2 : charLowerTurban(char)=2
  charUpperCostume(char)=7 : charLowerCostume(char)=charUpperCostume(char)
  charUpperRobe(char)=3 : charLowerRobe(char)=charUpperRobe(char)
  charTopless(char)=0 
 EndIf
 ;quraysh
 If role=1
  charUpperTurban(char)=4 : charLowerTurban(char)=5 : charHatStyle(char)=3
  charUpperCostume(char)=9 : charLowerCostume(char)=charUpperCostume(char)
  charUpperRobe(char)=6 : charLowerRobe(char)=charUpperRobe(char)
  charTopless(char)=0 
 EndIf
 If role<>1 And (charHatStyle(char)=5 Or charHatStyle(char)=11) Then charHatStyle(char)=charHatStyle(char)-5
 ;muslim
 If role=2
  charUpperTurban(char)=1 : charLowerTurban(char)=1
  charUpperCostume(char)=5 : charLowerCostume(char)=charUpperCostume(char)
  charUpperRobe(char)=1 : charLowerRobe(char)=charUpperRobe(char)
  charTopless(char)=0 
 EndIf
End Function

;UPDATE ROLE (based on costume)
Function UpdateRole(char)
 If char=charStar And gamStory=<17
  If powerLearned(1)>0 Then charRole(char)=2 Else charRole(char)=0
 EndIf
 If gamStory=>18
  charRole(char)=0
  If charUpperCostume(char)=>3 And charUpperCostume(char)=<4 And charTopless(char)=0 Then charRole(char)=1 
  If charUpperCostume(char)=9 Then charRole(char)=1 
  If charUpperCostume(char)=5 Then charRole(char)=2
  If char=charStar And charRole(char)<>1 Then charRole(char)=2
 EndIf
 If char=charJesus Or char=charKhadijah Or char=charChrist Or char=charChristian Then charRole(char)=2
 If char=>101 And char=<110 Then charRole(char)=2
 If gamStory=>32 And char=charUbbay Then charRole(char)=2
 If char=charPilate Then charRole(char)=1
 If char=charSatan Then charRole(char)=0
End Function