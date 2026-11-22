;//////////////////////////////////////////////////////////////////////////////
;--------------------------- GRASS ROOTS: EDITOR ------------------------------
;//////////////////////////////////////////////////////////////////////////////

;-------------------------------------------------------------------
;///////////////////// 51. EDIT CHARACTER //////////////////////////
;-------------------------------------------------------------------
Function EditCharacter()
;loading
Loader("Please Wait","Loading Character")
;camera
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
PositionEntity cam,0,22,-36
If GraphicsWidth()>1024 Then PositionEntity cam,0,22,-42
RotateEntity cam,4,0,0
CameraClsMode cam,0,1
MoveMouse 400,500
;load existing costume
If saver=<no_chars Then CopyChar(saver,0)
If saver=no_chars+1 
 If squadSize(squad)>0 Then CopyChar(squadRoster(squad,1),0)
 If squadSize(squad)=0 Then CopyChar(1,0)
EndIf
;load model
InitModel()
;light
light=CreateLight(1)
PositionEntity light,50,30,-80
LightColor light,150,150,150
AmbientLight 200,200,200
;thumbnail
pic=CreateSprite()
ScaleSprite pic,3,3
PositionEntity pic,-24.5,38.75,0
If GraphicsWidth()=1280 And GraphicsHeight()=800 Then PositionEntity pic,-28.5,38,0
;default career stats
If screenAgenda=4
 charPower(0)=60
 charAccuracy(0)=60
 charSkill(0)=60
 charSpeed(0)=60
 charStamina(0)=60
EndIf
;assess blocks
blockData=0 : blockImage=0
blockKit=0 : blockStyle=0
If screenSource<>0 Then blockData=1
If screenSource=2 Then blockData=1 : blockImage=1
If game=1 And screenAgenda<>4
 blockData=1
 If gamVariable=1 Or gamOldVariable=1 Then blockKit=1
 If charVariable(saver)=1 Or charOldVariable(saver)=1 Then blockStyle=1
EndIf
;page structure
page=1
pageList(1)=11
pageList(2)=12
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
foc=pageList(page)-1 : oldfoc=foc
go=0 : gotim=0 : keytim=20
While go=0
	
 Cls
 screenCall=0
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL 
	gotim=gotim+1
	If gotim>40 And keytim=0
	 ;quit
	 If KeyDown(1) And keytim=0 Then go=-1
	 ;activations
	 If KeyDown(28) Or JoyDown(1) Or (MouseDown(1) And foc<>99 And (MouseX()>rX#(450) Or MouseY()>rY#(500)))
	  ;next page
	  If foc=pageList(page)-1 And keytim=0
	   PlaySound sMenuGo : keytim=15
	   page=page+1 : gotim=0
	   If page>2 Then page=1
	   foc=pageList(page)-1
	  EndIf
	  ;leave
	  If foc=pageList(page) And keytim=0 Then go=1
	 EndIf
	EndIf
	
	;CONFIGURATION
	If gotim>20 And keytim=0
	 ;browse up
	 If KeyDown(200) Or JoyYDir()=-1 
	  newFoc=foc-1
	  If foc=1 Then newFoc=foc
	  If foc=>pageList(page)-1 And foc=<pageList(page) Then newFoc=pageList(page)-2
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse down
	 If KeyDown(208) Or JoyYDir()=1
      newFoc=foc+1
	  If foc=>pageList(page)-1 And foc=<pageList(page) Then newFoc=foc
	  If newFoc<>foc Then foc=newFoc : keytim=10
     EndIf
     ;browse left
	 If KeyDown(203) Or JoyXDir()=-1 
	  newFoc=foc
	  If foc=pageList(page)-1 Then newFoc=pageList(page)
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf
	 ;browse right
	 If KeyDown(205) Or JoyXDir()=1 
	  newFoc=foc
	  If foc=pageList(page) Then newFoc=pageList(page)-1
	  If newFoc<>foc Then foc=newFoc : keytim=10
	 EndIf 
    EndIf
    ;limits
    If foc<1 Then foc=1
	If foc>pageList(page) Then foc=pageList(page) 
    ;prepare to examine model
	If oldfoc=99 Then foc=pageList(page)
	If MouseX()>rX#(100) And MouseX()<rX#(450) 
	 If MouseDown(1) Or MouseDown(2) Then foc=99
	 If foc=99 And oldfoc<>99 Then void=MouseXSpeed()
	EndIf
	If (MouseDown(1) Or MouseDown(2)) And oldfoc=99 Then foc=99 
	
	;CAREER POINTS
	If screenAgenda=4 Then gamPoints=330 Else gamPoints=999
	gamPoints=gamPoints-charPower(0)
	gamPoints=gamPoints-charAccuracy(0)
	gamPoints=gamPoints-charSkill(0)
	gamPoints=gamPoints-charSpeed(0) 
	gamPoints=gamPoints-charStamina(0)       
	If gamPoints<0 Then gamPoints=0
 	
    ;************************** 1. PROFILE **************************
	If page=1 And foc=>2 And foc=<pageList(page)-2 And foc<99 And keytim=0
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=2 And blockData=0 Then charPower(0)=charPower(0)-1 : PlaySound sMenuBrowse : keytim=6
      If foc=3 And blockData=0 Then charAccuracy(0)=charAccuracy(0)-1 : PlaySound sMenuBrowse : keytim=6
      If foc=4 And blockData=0 Then charSkill(0)=charSkill(0)-1 : PlaySound sMenuBrowse : keytim=6
      If foc=5 And blockData=0 Then charSpeed(0)=charSpeed(0)-1 : PlaySound sMenuBrowse : keytim=6
      If foc=6 And blockData=0 Then charStamina(0)=charStamina(0)-1 : PlaySound sMenuBrowse : keytim=6
      If foc=7 And blockData=0 Then charEyes(0)=charEyes(0)-1 : PlaySound sMenuBrowse : keytim=10 
	  If foc=8 And blockImage=0 Then charTaunt(0)=charTaunt(0)-1 : PlaySound sMenuBrowse : keytim=10 
	  If foc=9 And blockImage=0 Then charCelebration(0)=charCelebration(0)-1 : PlaySound sMenuBrowse : keytim=10 
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=2 And blockData=0 And gamPoints>0 Then charPower(0)=charPower(0)+1 : PlaySound sMenuBrowse : keytim=6
      If foc=3 And blockData=0 And gamPoints>0 Then charAccuracy(0)=charAccuracy(0)+1 : PlaySound sMenuBrowse : keytim=6
      If foc=4 And blockData=0 And gamPoints>0 Then charSkill(0)=charSkill(0)+1 : PlaySound sMenuBrowse : keytim=6
      If foc=5 And blockData=0 And gamPoints>0 Then charSpeed(0)=charSpeed(0)+1 : PlaySound sMenuBrowse : keytim=6
      If foc=6 And blockData=0 And gamPoints>0 Then charStamina(0)=charStamina(0)+1 : PlaySound sMenuBrowse : keytim=6
      If foc=7 And blockData=0 Then charEyes(0)=charEyes(0)+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=8 And blockImage=0 Then charTaunt(0)=charTaunt(0)+1 : PlaySound sMenuBrowse : keytim=10
	  If foc=9 And blockImage=0 Then charCelebration(0)=charCelebration(0)+1 : PlaySound sMenuBrowse : keytim=10
	 EndIf
	 ;randomize
	 If KeyDown(57) Or JoyDown(2)
	  If foc=2 And blockData=0 And screenAgenda<>4 Then charPower(0)=Rnd(50,90) : PlaySound sMenuBrowse : keytim=10
      If foc=3 And blockData=0 And screenAgenda<>4 Then charAccuracy(0)=Rnd(50,90) : PlaySound sMenuBrowse : keytim=10
      If foc=4 And blockData=0 And screenAgenda<>4 Then charSkill(0)=Rnd(50,90) : PlaySound sMenuBrowse : keytim=10
      If foc=5 And blockData=0 And screenAgenda<>4 Then charSpeed(0)=Rnd(50,90) : PlaySound sMenuBrowse : keytim=10
      If foc=6 And blockData=0 And screenAgenda<>4 Then charStamina(0)=Rnd(50,90) : PlaySound sMenuBrowse : keytim=10
      If foc=7 And blockData=0 Then charEyes(0)=Rnd(1,3) : PlaySound sMenuBrowse : keytim=10
	  If foc=8 And blockImage=0 Then charTaunt(0)=Rnd(1,no_taunts) : PlaySound sMenuBrowse : keytim=10
	  If foc=9 And blockImage=0 Then charCelebration(0)=Rnd(1,no_celebs) : PlaySound sMenuBrowse : keytim=10
	 EndIf 
	 ;revert
	 If KeyDown(14)
	  If foc=2 And blockData=0 Then charPower(0)=50 : PlaySound sMenuBrowse : keytim=10
      If foc=3 And blockData=0 Then charAccuracy(0)=50 : PlaySound sMenuBrowse : keytim=10
      If foc=4 And blockData=0 Then charSkill(0)=50 : PlaySound sMenuBrowse : keytim=10
      If foc=5 And blockData=0 Then charSpeed(0)=50 : PlaySound sMenuBrowse : keytim=10
      If foc=6 And blockData=0 Then charStamina(0)=50 : PlaySound sMenuBrowse : keytim=10
      If foc=7 And blockData=0 Then charEyes(0)=1 : PlaySound sMenuBrowse : keytim=10
	  If foc=8 And blockImage=0 Then charTaunt(0)=1 : PlaySound sMenuBrowse : keytim=10
	  If foc=9 And blockImage=0 Then charCelebration(0)=1 : PlaySound sMenuBrowse : keytim=10
	 EndIf  
	EndIf
	
	;************************** 2. APPEARANCE **************************
	If page=2 And foc=>1 And foc=<pageList(page)-2 And foc<99 And keytim=0
	 ;height
	 If foc=1 And blockData=0 And blockImage=0
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charHeight(0)=charHeight(0)-1 : PlaySound sMenuBrowse : keytim=6
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charHeight(0)=charHeight(0)+1 : PlaySound sMenuBrowse : keytim=6 
	  If KeyDown(57) Or JoyDown(2) Then charHeight(0)=Rnd(1,32) : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(14) Then charHeight(0)=12 : PlaySound sMenuBack : keytim=10
	 EndIf 
	 ;model
	 If foc=2 And blockImage=0
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) ;search left
	   PlaySound sMenuBrowse : keytim=10
	   Repeat 
	    charModel(0)=charModel(0)-1
	    If charModel(0)<1 Then charModel(0)=no_models
	   Until ModelType(0)=ModelType(saver) Or blockData=0
	  EndIf
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) ;search right
	   PlaySound sMenuBrowse : keytim=10
	   Repeat 
	    charModel(0)=charModel(0)+1
	    If charModel(0)>no_models Then charModel(0)=1
	   Until ModelType(0)=ModelType(saver) Or blockData=0
	  EndIf
	 EndIf
	 ;refresh model
	 If foc=2
	  If KeyDown(28) Or JoyDown(1) Then screenCall=1 : PlaySound sMenuGo : keytim=20
	 EndIf
	 ;headwear
	 If foc=3 And blockImage=0
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charHat(0)=charHat(0)-1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charHat(0)=charHat(0)+1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(57) Or JoyDown(2) Then charHat(0)=Rnd(0,no_hats) : PlaySound sMenuBrowse : keytim=10	  
	  ManipulateColour(charHatCol(0,1),charHatCol(0,2),charHatCol(0,3))
	  charHatCol(0,1)=manipR : charHatCol(0,2)=manipG : charHatCol(0,3)=manipB   
	 EndIf
	 ;eyewear
	 If foc=4 And blockImage=0
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charSpecs(0)=charSpecs(0)-1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charSpecs(0)=charSpecs(0)+1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(57) Or JoyDown(2) Then charSpecs(0)=Rnd(0,no_specs) : PlaySound sMenuBrowse : keytim=10
	  ManipulateColour(charSpecsCol(0,1),charSpecsCol(0,2),charSpecsCol(0,3))
	  charSpecsCol(0,1)=manipR : charSpecsCol(0,2)=manipG : charSpecsCol(0,3)=manipB     
	 EndIf
	 ;hairstyle
	 If foc=5 And blockImage=0
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charHairStyle(0)=charHairStyle(0)-1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charHairStyle(0)=charHairStyle(0)+1 : PlaySound sMenuBrowse : keytim=10 
	  If KeyDown(57) Or JoyDown(2) Then charHairStyle(0)=Rnd(0,no_hstyles) : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(14) Then charHairStyle(0)=0 : PlaySound sMenuBack : keytim=10
	  ManipulateColour(charHairCol(0,1),charHairCol(0,2),charHairCol(0,3))
	  charHairCol(0,1)=manipR : charHairCol(0,2)=manipG : charHairCol(0,3)=manipB  
	 EndIf 
	 ;hair
	 If foc=6 And blockImage=0
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charHair(0)=charHair(0)-1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charHair(0)=charHair(0)+1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(57) Or JoyDown(2) Then charHair(0)=Rnd(1,no_hairs) : PlaySound sMenuBrowse : keytim=10 
	  ManipulateColour(charHairCol(0,1),charHairCol(0,2),charHairCol(0,3))
	  charHairCol(0,1)=manipR : charHairCol(0,2)=manipG : charHairCol(0,3)=manipB    
	 EndIf
	 ;face 
	 If foc=7 And blockData=0 And blockImage=0
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charFace(0)=charFace(0)-1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charFace(0)=charFace(0)+1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(57) Or JoyDown(2) Then charFace(0)=Rnd(1,no_faces) : PlaySound sMenuBrowse : keytim=10  
	 EndIf
	 ;kit preset
	 If foc=8 And blockImage=0 And blockKit=0
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charKitPreset(0)=charKitPreset(0)-1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charKitPreset(0)=charKitPreset(0)+1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(57) Or JoyDown(2) Then charKitPreset(0)=Rnd(0,no_kits) : PlaySound sMenuBrowse : keytim=10  
	  If KeyDown(14) Then charKitPreset(0)=0 : PlaySound sMenuBrowse : keytim=10
	 EndIf
	 ;kit style
	 If foc=9 And blockImage=0 And blockStyle=0
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charKitStyle(0)=charKitStyle(0)-1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charKitStyle(0)=charKitStyle(0)+1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(57) Or JoyDown(2) Then charKitStyle(0)=Rnd(1,no_kitstyles) : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(14) Then charKitStyle(0)=5 : PlaySound sMenuBrowse : keytim=10   
	 EndIf 
	 ;legs
	 If foc=10 And blockImage=0 And blockStyle=0
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charLegs(0)=charLegs(0)-1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charLegs(0)=charLegs(0)+1 : PlaySound sMenuBrowse : keytim=10
	  If KeyDown(57) Or JoyDown(2) Then charLegs(0)=Rnd(1,no_legs) : PlaySound sMenuBrowse : keytim=10   
	 EndIf	 
	EndIf  
	
	;CHECK LIMITS
	CheckLimits(0) 
	;force initial kit
	If screenAgenda=4 Then charKitPreset(0)=4
	 
	;UPDATE MODEL
	;costume
	ApplyCostume(0,0)
	;demeanour
	If charEyes(0)>0 And tEyes(charEyes(0))>0 Then EntityTexture FindChild(p(0),"Head"),tEyes(charEyes(0)),0,3
	;orientation
	If foc=99 Then TurnEntity p(0),0,MouseXSpeed()+360,0 Else RotateEntity p(0),0,220,0
	;scale
	scaler#=charHeight(0)*0.0025
	ScaleEntity p(0),0.35+scaler#,0.35+scaler#,0.35+scaler#
	
	;THUMBNAILS
	If page=2 And foc=>3 And foc=<6 And go=0
	 ;obtain texture
	 tex=tVoid : texR=255 : texG=255 : texB=255
	 If foc=3 Then tex=tMouth(0) : texR=charHatCol(0,1) : texG=charHatCol(0,2) : texB=charHatCol(0,3)
     If foc=4 Then tex=tMouth(0) : texR=charSpecsCol(0,1) : texG=charSpecsCol(0,2) : texB=charSpecsCol(0,3)
	 If foc=5 Or foc=6 Then tex=tHair(charHair(0)) : texR=charHairCol(0,1) : texG=charHairCol(0,2) : texB=charHairCol(0,3)
	 ;bind to thumbnail
	 ShowEntity pic
	 If tex>0 Then EntityTexture pic,tex,0,1
     EntityColor pic,texR,texG,texB
	Else
	 ;remove
	 HideEntity pic
	EndIf

	;CAMERA
	;PositionEntity light,-40+(MouseX()/10),10,-30 
	PointEntity light,p(0)
	If go=1 Then CameraClsColor cam,25,5,5 : CameraClsMode cam,1,1

 UpdateWorld
 Next
 If go<>1 Then TileImage gTile : DrawImage gLogo(1),rX#(260),rY#(260)
 RenderWorld 1

 ;DISPLAYS
 If go=0
  warning$="" : warnX#=0 : warnY#=0
  ;/////////////////// PROFILE OPTIONS ///////////////////
  If page=1
   ;main options
   x=620 : y=70
   DrawOption(1,rX#(x),rY#(y),"Name",charName$(0))
   DrawOption(2,rX#(x),rY#(y+60),"Power",charPower(0))
   DrawOption(3,rX#(x),rY#(y+105),"Accuracy",charAccuracy(0))
   DrawOption(4,rX#(x),rY#(y+150),"Skill",charSkill(0))
   DrawOption(5,rX#(x),rY#(y+195),"Speed",charSpeed(0))
   DrawOption(6,rX#(x),rY#(y+240),"Stamina",charStamina(0))
   DrawOption(7,rX#(x),rY#(y+300),"Demeanour",textEyes$(charEyes(0)))
   If foc=7 Then DrawImage gMood(charEyes(0)),rX#(x),rY#(y+300)-2
   DrawOption(8,rX#(x),rY#(y+345),"Taunt",tauntName$(charTaunt(0)))
   DrawOption(9,rX#(x),rY#(y+390),"Celebration",celebName$(charCelebration(0)))
   DrawOption(10,rX#(500),rY#(560),">>> APPEARANCE >>>","")
   DrawOption(11,rX#(300),rY#(560),"<<< SAVE & EXIT <<<","")
   ;enter name
   If KeyDown(14) Or JoyDown(1) Or MouseDown(1)
    If foc=1 And blockImage=0 And gotim>40 And keytim=0
     PlaySound sMenuBrowse : keytim=20 : FlushKeys()
     DrawImage gMenu(3),rX#(x),rY#(y)
     DrawOption(1,rX#(x),rY#(y),"Name","   ")
     Flip
     Locate rX#(x)+10,rY#(y)-12 : Color 250,250,130
     SetFont font(2) 
     oldTitle$=charName$(0)
     charName$(0)=Left$(Input$(""),20) 
     If charName$(0)="" Then charName$(0)=oldTitle$
    EndIf
   Else
    SetFont font(1)
    If foc=1 Then Outline("(Press BACKSPACE to change)",rX#(x),rY#(y)+16,0,0,0,255,200,150)
   EndIf
   ;warnings & advice
   If screenAgenda=4 And foc=>2 And foc=<6
    SetFont font(1)
    showY=(y+15)+(45*(foc-1))
    If gamPoints>0 Then Outline("("+gamPoints+" Points Remaining)",rX#(x),rY#(showY)+16,0,0,0,255,200,150)
    If gamPoints=0 Then Outline("(No Points Remaining!)",rX#(x),rY#(showY)+16,0,0,0,200,100,100)
   EndIf
   If warnX#>0 And warnY#>0 Then Outline(warning$,warnX#,warnY#,0,0,0,200,100,100)
  EndIf
  ;/////////////////// APPEARANCE OPTIONS ///////////////////
  If page=2
   ;color display
   If foc=>3 And foc=<6 And go=0
    x=115 : y=140
    colR$="???" : colG$="???" : colB$="???"
    If foc=3 Then colR$=charHatCol(0,1) : colG$=charHatCol(0,2) : colB$=charHatCol(0,3)
    If foc=4 Then colR$=charSpecsCol(0,1) : colG$=charSpecsCol(0,2) : colB$=charSpecsCol(0,3)
    If foc=5 Or foc=6 Then colR$=charHairCol(0,1) : colG$=charHairCol(0,2) : colB$=charHairCol(0,3)
    DrawImage gColour,rX#(x)+1,rY#(y)+1
    Outline(colR$,rX#(x)-40,rY#(y),10,0,0,200,0,0)
    Outline(colG$,rX#(x),rY#(y),0,10,0,0,200,0)
    Outline(colB$,rX#(x)+40,rY#(y),0,0,10,0,0,200)
   EndIf
   ;main options
   x=620 : y=60
   DrawOption(1,rX#(x),rY#(y),"Height",GetHeight$(charHeight(0))) 
   DrawOption(2,rX#(x),rY#(y+45),"Build",textBuild$(charModel(0)))
   DrawOption(3,rX#(x),rY#(y+90),"Headwear",textHat$(charHat(0)))
   DrawOption(4,rX#(x),rY#(y+135),"Eyewear",textSpecs$(charSpecs(0)))
   DrawOption(5,rX#(x),rY#(y+190),"Hair Style",textHair$(charHairStyle(0)))
   DrawOption(6,rX#(x),rY#(y+235),"Hair Texture",charHair(0)+"/"+no_hairs)
   DrawOption(7,rX#(x),rY#(y+280),"Face",charFace(0)+"/"+no_faces)
   DrawOption(8,rX#(x),rY#(y+335),"Kit Design",charKitPreset(0)+"/"+no_kits)
   DrawOption(9,rX#(x),rY#(y+380),"Kit Style",textKitStyle$(charKitStyle(0)))
   DrawOption(10,rX#(x),rY#(y+425),"Legs",charLegs(0)+"/"+no_legs)
   DrawOption(11,rX#(500),rY#(560),">>> PROFILE >>>","")
   DrawOption(12,rX#(300),rY#(560),"<<< SAVE & EXIT <<<","")
   ;warnings & advice
   SetFont font(1)
   If warnY#=0
    If foc=2 Then Outline("(Press ENTER to apply)",rX#(x),rY#(y+45)+16,0,0,0,255,200,150)
   EndIf
   If warnX#>0 And warnY#>0 Then Outline(warning$,warnX#,warnY#,0,0,0,200,100,100)
  EndIf
  ;/////////////////// OTHERS ///////////////////
  ;inst
  SetFont font(1)
  ;Outline("UP/DOWN=Highlight option, LEFT/RIGHT=Change Values, SPACE=Randomize, BACKSPACE=Revert, ESC=Cancel",rX#(400),rY#(580),0,0,0,85,85,85)
  If foc<>99 And MouseX()>rX#(100) And MouseX()<rX#(450) And MouseY()<rY#(510)
   Outline("(CLICK TO EXAMINE)",rX#(270),rY#(500),0,0,0,255,200,150)
  EndIf
  ;loading calls
  If screenCall=1
   QuickLoader(rX#(400),rY#(300),"Please Wait","Reconstructing Character")
   FreeEntity p(0)
   InitModel()
  EndIf
  ;cursor
  If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
  DrawImage gCursor,MouseX()+10,MouseY()+9
 EndIf
 ;photo halo
 If go=1
  If GraphicsWidth()=<800 And GraphicsHeight()=<600 Then DrawImage gHalo(1),rX#(260),rY#(GetPhotoY#(0))
  If GraphicsWidth()=1024 And GraphicsHeight()=768 Then DrawImage gHalo(2),rX#(260),rY#(GetPhotoY#(0))
  If GraphicsWidth()=1280 And GraphicsHeight()=1024 Then DrawImage gHalo(3),rX#(260),rY#(GetPhotoY#(0))
  If GraphicsWidth()=1280 And GraphicsHeight()=800 Then DrawImage gHalo(4),460,rY#(GetPhotoY#(0))
 EndIf

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=>1 Then PlaySound sMenuGo Else PlaySound sMenuBack
;save changes
If go=>1
 QuickLoader(rX#(400),rY#(300),"Please Wait","Saving Character")
 If go=1
  ;take photo
  width#=rX#(256) : photoX#=rX#(260)
  If GraphicsWidth()=1280 And GraphicsHeight()=800 Then width#=341 : photoX#=460
  photo=CreateImage(width#,rY#(160))
  GrabImage photo,photoX#,rY#(GetPhotoY#(0))
  MaskImage photo,25,5,5
  ;register portrait
  ResizeImage photo,85,55
  SaveImage(photo,"Data/Portraits/Photo"+Dig$(saver,100)+".bmp")
  charPhoto(saver)=LoadImage("Data/Portraits/Photo"+Dig$(saver,100)+".bmp") 
  MaskImage charPhoto(saver),25,5,5
 EndIf
 ;confirm data
 CopyChar(0,saver)
 For v=1 To squadSize(squad)
  If charKitPreset(squadRoster(squad,v))<>charKitPreset(0) Then charKitPreset(squadRoster(squad,v))=charKitPreset(0)
  If game=1 And screenSource=1 Then charOldKit(squadRoster(squad,v))=charKitPreset(0)
 Next
 ;initiate career
 If go=1 And screenAgenda=4
  ResetCareer()
  SaveProgress()
 EndIf
 ;increment roster
 If saver=no_chars+1
  no_chars=no_chars+1
  If no_chars>optCharLim Then no_chars=optCharLim
  squadSize(squad)=squadSize(squad)+1
  squadRoster(squad,squadSize(squad))=saver
  charSquad(saver)=squad
  charHealth(saver)=100
  SaveWorld()
 EndIf
 ;update files
 If go=1 Then SaveChars()
EndIf
;free entities
FreeTimer timer
FreeEntity p(0)
FreeEntity light
FreeEntity cam
FreeEntity pic
;proceed
screen=12
If screenAgenda=4
 If go=1 Then screen=21
 If go=-1 Then gamChar=0 : screen=19
EndIf
End Function 

;INITIALISE CREATION MODEL
Function InitModel()
 ;sequences
 p(0)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(0))+".3ds")
 pSeq(0,600)=LoadAnimSeq(p(0),"Models/Sequences/Standard.3ds")
 pSeq(0,1)=ExtractAnimSeq(p(0),1430,1470,pSeq(0,600)) ;straight
 ;hide props
 EntityAlpha FindChild(p(0),"Ball"),0 
 HideEntity FindChild(p(0),"Gun") 
 ;initiate
 Animate p(0),1,0.1,pSeq(0,1),0
 PositionEntity p(0),-13,2,0
End Function

;GET PHOTO CO-ORDINATE
Function GetPhotoY#(cyc)
 ;head position
 value#=(40-EntityY(FindChild(p(cyc),"Head"),1))*11
 ;height offset
 value#=value#+((12-charHeight(cyc))/2)
 ;screen limitation
 If value#<rY#(80) Then value#=rY#(80)
 Return value#
End Function

;MANIPULATE COLOUR DATA
Function ManipulateColour(sourceR,sourceG,sourceB)
 ;source by default
 manipR=sourceR : manipG=sourceG : manipB=sourceB
 ;adjust red
 If KeyDown(16) Or KeyDown(19) Then manipR=manipR+5 : keytim=5
 If KeyDown(30) Or KeyDown(33) Then manipR=manipR-5 : keytim=5
 ;adjust green
 If KeyDown(17) Or KeyDown(19) Then manipG=manipG+5 : keytim=5
 If KeyDown(31) Or KeyDown(33) Then manipG=manipG-5 : keytim=5
 ;adjust blue
 If KeyDown(18) Or KeyDown(19) Then manipB=manipB+5 : keytim=5
 If KeyDown(32) Or KeyDown(33) Then manipB=manipB-5 : keytim=5
 ;revert
 If KeyDown(14) 
  PlaySound sMenuBrowse : keytim=15
  manipR=255 : manipG=255 : manipB=255 
 EndIf
End Function

;IDENTIFY LIMBS
Function GetLimbs(cyc)
 ;reset entries
 For count=1 To 40
  pLimb(cyc,count)=0 
 Next
 ;upper body
 pLimb(cyc,1)=FindChild(p(cyc),"Head")
 pLimb(cyc,2)=FindChild(p(cyc),"Throat")
 pLimb(cyc,3)=FindChild(p(cyc),"Body")
 ;left arm
 pLimb(cyc,4)=FindChild(p(cyc),"L_Bicep")
 pLimb(cyc,5)=FindChild(p(cyc),"L_Arm")
 pLimb(cyc,6)=FindChild(p(cyc),"L_Palm")
 pLimb(cyc,7)=FindChild(p(cyc),"L_Thumb01")
 pLimb(cyc,8)=FindChild(p(cyc),"L_Thumb02")
 For count=1 To 8
  pLimb(cyc,8+count)=FindChild(p(cyc),"L_Finger0"+count)
 Next
 ;right arm
 pLimb(cyc,17)=FindChild(p(cyc),"R_Bicep")
 pLimb(cyc,18)=FindChild(p(cyc),"R_Arm")
 pLimb(cyc,19)=FindChild(p(cyc),"R_Palm")
 pLimb(cyc,20)=FindChild(p(cyc),"R_Thumb01")
 pLimb(cyc,21)=FindChild(p(cyc),"R_Thumb02")
 For count=1 To 8
  pLimb(cyc,21+count)=FindChild(p(cyc),"R_Finger0"+count)
 Next
 ;lower body
 pLimb(cyc,30)=FindChild(p(cyc),"Hips")
 pLimb(cyc,31)=FindChild(p(cyc),"L_Thigh")
 pLimb(cyc,32)=FindChild(p(cyc),"L_Leg")
 pLimb(cyc,33)=FindChild(p(cyc),"L_Foot")
 pLimb(cyc,34)=FindChild(p(cyc),"R_Thigh") 
 pLimb(cyc,35)=FindChild(p(cyc),"R_Leg")
 pLimb(cyc,36)=FindChild(p(cyc),"R_Foot")
 ;additional 
 pLimb(cyc,37)=FindChild(p(cyc),"Ears")
End Function

;APPLY ALL COSTUME CHOICES
Function ApplyCostume(cyc,char)
 ;construct model
 GetLimbs(cyc)
 ApplyClothing(cyc,char)
 ApplyHairstyles(cyc,char)
 ApplyHeadwear(cyc,char)
 ApplyEyewear(cyc,char)
 ;remove limbs!
 ;For limb=1 To 40
  ;If charLimb(char,limb)=0 And pLimb(cyc,limb)>0
   ;HideEntity pLimb(cyc,limb) 
  ;EndIf
 ;Next
End Function

;APPLY CLOTHING
Function ApplyClothing(cyc,char)
 ;head
 For limb=1 To 2
  EntityTexture pLimb(cyc,limb),tFace(charFace(char)),0,1
 Next
 ;ears
 If pLimb(cyc,37)>0
  EntityTexture pLimb(cyc,37),tFace(charFace(char)),0,1
  If charHat(char)=12 Then HideEntity pLimb(cyc,37) Else ShowEntity pLimb(cyc,37)
 EndIf
 ;body
 limb=3
 If charKitPreset(char)=0
  If (ModelType(char)=>4 And ModelType(char)=<6) Or ModelType(char)=8
   EntityTexture pLimb(cyc,limb),tBody(0,1),0,1
  Else
   EntityTexture pLimb(cyc,limb),tBody(0,2),0,1
  EndIf
  If GetBeard(char)>0 Then EntityTexture pLimb(cyc,limb),tBody(0,3),0,1
  If GetGender(char)>0 Then EntityTexture pLimb(cyc,limb),tBody(0,4),0,1 
 EndIf
 If charKitPreset(char)>0
  If charKitStyle(char)=>0 And charKitStyle(char)=<2 Then EntityTexture pLimb(cyc,limb),tBody(charKitPreset(char),1),0,1
  If charKitStyle(char)=>3 And charKitStyle(char)=<6 Then EntityTexture pLimb(cyc,limb),tBody(charKitPreset(char),2),0,1
  If charKitStyle(char)=>7 And charKitStyle(char)=<10 Then EntityTexture pLimb(cyc,limb),tBody(charKitPreset(char),3),0,1 
 EndIf
 EntityTexture pLimb(cyc,limb),tBodyScar(0),0,3
 If charKitStyle(char)=0 Or charKitPreset(char)=0
  If GetRace(char)=1 Then EntityTexture pLimb(cyc,limb),tBodyShade(1),0,3
  If GetRace(char)=2 Then EntityTexture pLimb(cyc,limb),tBodyShade(4),0,3
 EndIf
 If charKitStyle(char)=>1 And charKitStyle(char)=<2 And charKitPreset(char)>0
  If GetRace(char)=1 Then EntityTexture pLimb(cyc,limb),tBodyShade(2),0,3
  If GetRace(char)=2 Then EntityTexture pLimb(cyc,limb),tBodyShade(5),0,3
 EndIf
 If charKitStyle(char)=>3 And charKitStyle(char)=<6 And charKitPreset(char)>0
  If GetRace(char)=1 Then EntityTexture pLimb(cyc,limb),tBodyShade(3),0,3
  If GetRace(char)=2 Then EntityTexture pLimb(cyc,limb),tBodyShade(6),0,3
 EndIf
 ;arms
 For limb=4 To 29
  If charKitStyle(char)=<1 Or charKitStyle(char)=3 Or charKitStyle(char)=7 Then EntityTexture pLimb(cyc,limb),tArm(0,1),0,1
  If charKitStyle(char)=2 Or charKitStyle(char)=4 Or charKitStyle(char)=8 Then EntityTexture pLimb(cyc,limb),tArm(0,2),0,1 
  If charKitStyle(char)=5 Or charKitStyle(char)=9 Then EntityTexture pLimb(cyc,limb),tArm(charKitPreset(char),1),0,1 
  If charKitStyle(char)=6 Or charKitStyle(char)=10 Then EntityTexture pLimb(cyc,limb),tArm(charKitPreset(char),2),0,1 
  EntityTexture pLimb(cyc,limb),tArmScar(0),0,3
  If charKitStyle(char)=<1 Or charKitStyle(char)=3 Or charKitStyle(char)=7
   If GetRace(char)=1 Then EntityTexture pLimb(cyc,limb),tArmShade(1),0,3
   If GetRace(char)=2 Then EntityTexture pLimb(cyc,limb),tArmShade(5),0,3
  EndIf
  If charKitStyle(char)=2 Or charKitStyle(char)=4 Or charKitStyle(char)=8
   If GetRace(char)=1 Then EntityTexture pLimb(cyc,limb),tArmShade(2),0,3
   If GetRace(char)=2 Then EntityTexture pLimb(cyc,limb),tArmShade(6),0,3
  EndIf
  If charKitStyle(char)=5 Or charKitStyle(char)=9
   If charKitPreset(char)=0
    If GetRace(char)=1 Then EntityTexture pLimb(cyc,limb),tArmShade(1),0,3
    If GetRace(char)=2 Then EntityTexture pLimb(cyc,limb),tArmShade(5),0,3
   EndIf
   If charKitPreset(char)>0
    If GetRace(char)=1 Then EntityTexture pLimb(cyc,limb),tArmShade(3),0,3
    If GetRace(char)=2 Then EntityTexture pLimb(cyc,limb),tArmShade(7),0,3
   EndIf
  EndIf
  If charKitStyle(char)=6 Or charKitStyle(char)=10
   If charKitPreset(char)=0
    If GetRace(char)=1 Then EntityTexture pLimb(cyc,limb),tArmShade(2),0,3
    If GetRace(char)=2 Then EntityTexture pLimb(cyc,limb),tArmShade(6),0,3
   EndIf
   If charKitPreset(char)>0
    If GetRace(char)=1 Then EntityTexture pLimb(cyc,limb),tArmShade(4),0,3
    If GetRace(char)=2 Then EntityTexture pLimb(cyc,limb),tArmShade(8),0,3
   EndIf
  EndIf
 Next
 ;keeper gloves
 If (screen=50 Or screen=12) And cyc=teamKeeper(pTeam(cyc))
  randy=Rnd(1,3)
  For limb=6 To 16
   EntityTexture pLimb(cyc,limb),tGloves(randy),0,1
   EntityTexture pLimb(cyc,limb),tArmScar(0),0,3
  Next
  For limb=19 To 29
   EntityTexture pLimb(cyc,limb),tGloves(randy),0,1
   EntityTexture pLimb(cyc,limb),tArmScar(0),0,3
  Next
 EndIf
 ;legs
 For limb=30 To 36
  EntityTexture pLimb(cyc,limb),tLegs(charLegs(char)),0,1
  If screen=51 Then EntityTexture pLimb(cyc,limb),tLegScar(0),0,3
  If charLegs(char)=>4 And charLegs(char)=<25
   If GetRace(char)=1 Then EntityTexture pLimb(cyc,limb),tLegsShade(1),0,3
   If GetRace(char)=2 Then EntityTexture pLimb(cyc,limb),tLegsShade(3),0,3
  EndIf
  If charLegs(char)=<3
   If GetRace(char)=1 Then EntityTexture pLimb(cyc,limb),tLegsShade(2),0,3
   If GetRace(char)=2 Then EntityTexture pLimb(cyc,limb),tLegsShade(4),0,3
  EndIf
 Next
End Function

;REMOVE ALL HAIR
Function RemoveHair(cyc)
 For limb=1 To 15
  EntityAlpha FindChild(p(cyc),hairFile$(limb)),0
 Next
End Function

;APPLY HAIRSTYLES
Function ApplyHairstyles(cyc,char)
 ;hide all by default
 RemoveHair(cyc)
 ;determine style
 If charHairStyle(char)=2 Then hairerA$="Hair_Bald" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=3 Then hairerA$="Hair_Thin" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=4 Then hairerA$="Hair_Short" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=5 Then hairerA$="Hair_Raise" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=6 Then hairerA$="Hair_Quiff" : hairerB$="" : showA=1 : showB=0 
 If charHairStyle(char)=7 Then hairerA$="Hair_Mop" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=8 Then hairerA$="Hair_Thick" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=9 Then hairerA$="Hair_Full" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=10 Then hairerA$="Hair_Curl" : hairerB$="" : showA=1 : showB=0 
 If charHairStyle(char)=11 Then hairerA$="Hair_Afro" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=12 Then hairerA$="Hair_Spike" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=13 Then hairerA$="Hair_Punk" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=14 Then hairerA$="Hair_Rolls" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=15 Then hairerA$="Hair_Bald" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=16 Then hairerA$="Hair_Thin" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=17 Then hairerA$="Hair_Short" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=18 Then hairerA$="Hair_Raise" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=19 Then hairerA$="Hair_Quiff" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=20 Then hairerA$="Hair_Mop" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=21 Then hairerA$="Hair_Thick" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=22 Then hairerA$="Hair_Curl" : hairerB$="Hair_Pony" : showA=1 : showB=1 
 If charHairStyle(char)=23 Then hairerA$="Hair_Punk" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=24 Then hairerA$="Hair_Rolls" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=25 Then hairerA$="Hair_Bald" : hairerB$="Hair_Long" : showA=1 : showB=1
 If charHairStyle(char)=26 Then hairerA$="Hair_Thin" : hairerB$="Hair_Long" : showA=1 : showB=1
 If charHairStyle(char)=27 Then hairerA$="Hair_Short" : hairerB$="Hair_Long" : showA=1 : showB=1
 If charHairStyle(char)=28 Then hairerA$="Hair_Raise" : hairerB$="Hair_Long" : showA=1 : showB=1
 If charHairStyle(char)=29 Then hairerA$="Hair_Quiff" : hairerB$="Hair_Long" : showA=1 : showB=1
 If charHairStyle(char)=30 Then hairerA$="Hair_Mop" : hairerB$="Hair_Long" : showA=1 : showB=1
 If charHairStyle(char)=31 Then hairerA$="Hair_Thick" : hairerB$="Hair_Long" : showA=1 : showB=1
 If charHairStyle(char)=32 Then hairerA$="Hair_Curl" : hairerB$="Hair_Long" : showA=1 : showB=1
 If charHairStyle(char)=33 Then hairerA$="Hair_Punk" : hairerB$="Hair_Long" : showA=1 : showB=1
 ;headwear conflicts
 If charHat(char)=>2 And charHat(char)=<11
  h=charHairStyle(char) 
  If (h=>5 And h=<13) Or (h=>18 And h=<23) Or (h=>28 And h=<32) Then hairerA$="Hair_Short"
 EndIf
 If charHat(char)=12 Then showA=0 : showB=0
 ;compose hair
 If charHairStyle(char)>1
  If showA=1
   EntityAlpha FindChild(p(cyc),hairerA$),1
   EntityColor FindChild(p(cyc),hairerA$),charHairCol(char,1),charHairCol(char,2),charHairCol(char,3)
   EntityTexture FindChild(p(cyc),hairerA$),tHair(charHair(char)),0,1
  EndIf
  If showB=1
   EntityAlpha FindChild(p(cyc),hairerB$),1 
   EntityColor FindChild(p(cyc),hairerB$),charHairCol(char,1),charHairCol(char,2),charHairCol(char,3)
   EntityTexture FindChild(p(cyc),hairerB$),tHair(charHair(char)),0,1
  EndIf
  ;offset thick hair
  PositionEntity FindChild(p(cyc),"Hair_Thick"),0.2,7.5,0.5
  PositionEntity FindChild(p(cyc),"Hair_Full"),0.2,7.5,0.5 
 EndIf
 ;shaved head
 If charHairStyle(char)=1 Or charHairStyle(char)=14 Or charHairStyle(char)=24
  EntityTexture FindChild(p(cyc),"Head"),tShaved,0,2
 Else
  If screen=51 Then EntityTexture FindChild(p(cyc),"Head"),tMouth(0),0,2
 EndIf
End Function

;APPLY HEADWEAR
Function ApplyHeadwear(cyc,char)
 ;hide by default
 HideEntity FindChild(p(cyc),"BandA")
 HideEntity FindChild(p(cyc),"BandB")
 HideEntity FindChild(p(cyc),"CapA")
 HideEntity FindChild(p(cyc),"Hat")
 HideEntity FindChild(p(cyc),"Helmet")
 HideEntity FindChild(p(cyc),"Horns")
 ;headband
 If charHat(char)=1
  ShowEntity FindChild(p(cyc),"BandA")
  If charHairStyle(char)=<1 Or charHairStyle(char)=13 Or charHairStyle(char)=14 Or charHairStyle(char)=23 Or charHairStyle(char)=24 Or charHairStyle(char)=33 
   ShowEntity FindChild(p(cyc),"BandB")
  EndIf
  EntityColor FindChild(p(cyc),"BandA"),charHatCol(char,1),charHatCol(char,2),charHatCol(char,3)
  EntityColor FindChild(p(cyc),"BandB"),charHatCol(char,1),charHatCol(char,2),charHatCol(char,3)
 EndIf
 ;construct caps
 If charHat(char)=>2 And charHat(char)=<7
  ShowEntity FindChild(p(cyc),"CapA")
  If charHat(char)=>2 And charHat(char)=<4 Then EntityTexture FindChild(p(cyc),"CapA"),tCapBlack ;black 
  If charHat(char)=>5 And charHat(char)=<7 Then EntityTexture FindChild(p(cyc),"CapA"),tCapWhite ;white
  EntityColor FindChild(p(cyc),"CapA"),charHatCol(char,1),charHatCol(char,2),charHatCol(char,3)
  If charHat(char)=2 Or charHat(char)=5 ;normal positions
   ScaleEntity FindChild(p(cyc),"CapA"),1.1,1.1,1.1
   RotateEntity FindChild(p(cyc),"CapA"),0,0,0
   PositionEntity FindChild(p(cyc),"CapA"),0,9.25,0.8
  EndIf
  If charHat(char)=3 Or charHat(char)=6 ;dipped positions
   ScaleEntity FindChild(p(cyc),"CapA"),1.1,1.1,1.1
   RotateEntity FindChild(p(cyc),"CapA"),20,-20,0
   PositionEntity FindChild(p(cyc),"CapA"),0.25,10,1.25
  EndIf
  If charHat(char)=4 Or charHat(char)=7 ;reversed positions
   ScaleEntity FindChild(p(cyc),"CapA"),1.115,1.115,1.2
   RotateEntity FindChild(p(cyc),"CapA"),15,180,0
   PositionEntity FindChild(p(cyc),"CapA"),0,8.75,0.75
  EndIf
 EndIf
 ;construct hats
 If charHat(char)=>8 And charHat(char)=<11
  ShowEntity FindChild(p(cyc),"Hat")
  If charHat(char)=8 Or charHat(char)=9 Then EntityTexture FindChild(p(cyc),"Hat"),tHatBlack ;black 
  If charHat(char)=10 Or charHat(char)=11 Then EntityTexture FindChild(p(cyc),"Hat"),tHatWhite ;white
  EntityColor FindChild(p(cyc),"Hat"),charHatCol(char,1),charHatCol(char,2),charHatCol(char,3)
  If charHat(char)=8 Or charHat(char)=10 ;normal positions
   RotateEntity FindChild(p(cyc),"Hat"),5,0,0
   PositionEntity FindChild(p(cyc),"Hat"),0,9.5,0.9
  EndIf
  If charHat(char)=9 Or charHat(char)=11 ;dipped positions
   RotateEntity FindChild(p(cyc),"Hat"),25,0,-10
   PositionEntity FindChild(p(cyc),"Hat"),0,9.5,1.5
  EndIf
 EndIf
 ;helmet
 If charHat(char)=12
  ShowEntity FindChild(p(cyc),"Helmet")
  EntityColor FindChild(p(cyc),"Helmet"),charHatCol(char,1),charHatCol(char,2),charHatCol(char,3)
 EndIf
 ;horns
 If charHat(char)=13
  ShowEntity FindChild(p(cyc),"Horns")
  EntityColor FindChild(p(cyc),"Horns"),charHatCol(char,1),charHatCol(char,2),charHatCol(char,3)
 EndIf
End Function

;APPLY EYEWEAR
Function ApplyEyewear(cyc,char)
 ;hide by default
 HideEntity FindChild(p(cyc),"Specs")
 HideEntity FindChild(p(cyc),"LensA")
 HideEntity FindChild(p(cyc),"LensB")
 If charSpecs(char)>0
  ;compose specs
  ShowEntity FindChild(p(cyc),"Specs")
  ShowEntity FindChild(p(cyc),"LensA")
  ShowEntity FindChild(p(cyc),"LensB")
  EntityShininess FindChild(p(cyc),"LensA"),1
  EntityShininess FindChild(p(cyc),"LensB"),1
  EntityColor FindChild(p(cyc),"Specs"),charSpecsCol(char,1),charSpecsCol(char,2),charSpecsCol(char,3)
  ;glasses
  If charSpecs(char)=1 
   EntityColor FindChild(p(cyc),"LensA"),255,255,255
   EntityAlpha FindChild(p(cyc),"LensA"),0.35
   EntityColor FindChild(p(cyc),"LensB"),255,255,255
   EntityAlpha FindChild(p(cyc),"LensB"),0.35
  EndIf
  ;lightly tinted glasses
  If charSpecs(char)=2 
   EntityColor FindChild(p(cyc),"LensA"),charSpecsCol(char,1),charSpecsCol(char,2),charSpecsCol(char,3)
   EntityAlpha FindChild(p(cyc),"LensA"),0.35
   EntityColor FindChild(p(cyc),"LensB"),charSpecsCol(char,1),charSpecsCol(char,2),charSpecsCol(char,3)
   EntityAlpha FindChild(p(cyc),"LensB"),0.35
  EndIf
  ;heavily tinted glasses
  If charSpecs(char)=3 
   EntityColor FindChild(p(cyc),"Specs"),15,15,15
   EntityColor FindChild(p(cyc),"LensA"),charSpecsCol(char,1),charSpecsCol(char,2),charSpecsCol(char,3)
   EntityAlpha FindChild(p(cyc),"LensA"),0.75
   EntityColor FindChild(p(cyc),"LensB"),charSpecsCol(char,1),charSpecsCol(char,2),charSpecsCol(char,3)
   EntityAlpha FindChild(p(cyc),"LensB"),0.75
  EndIf
  ;solid glasses
  If charSpecs(char)=4 
   EntityColor FindChild(p(cyc),"LensA"),charSpecsCol(char,1),charSpecsCol(char,2),charSpecsCol(char,3)
   EntityAlpha FindChild(p(cyc),"LensA"),1
   EntityColor FindChild(p(cyc),"LensB"),charSpecsCol(char,1),charSpecsCol(char,2),charSpecsCol(char,3)
   EntityAlpha FindChild(p(cyc),"LensB"),1
  EndIf
  ;shades
  If charSpecs(char)=5 
   EntityColor FindChild(p(cyc),"LensA"),0,0,0
   EntityAlpha FindChild(p(cyc),"LensA"),0.9
   EntityColor FindChild(p(cyc),"LensB"),0,0,0
   EntityAlpha FindChild(p(cyc),"LensB"),0.9
  EndIf
 EndIf
End Function

;--------------------------------------------------------------
;////////////////// RELATED FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;DETERMINE MODEL TYPE
Function ModelType(char)
 value=0
 ;slim
 If charModel(char)=>1 And charModel(char)=<4  Then value=1 
 ;normal
 If charModel(char)=>5 And charModel(char)=<8  Then value=2
 ;muscular
 If charModel(char)=>9 And charModel(char)=<10  Then value=3
 ;chubby
 If charModel(char)=11 Then value=4 
 ;fat 
 If charModel(char)=12 Then value=5 
 ;obese 
 If charModel(char)=13 Then value=6 
 ;female (slim) 
 If charModel(char)=>14 And charModel(char)=<15 Then value=7 
 ;female (fat)
 If charModel(char)=16 Then value=8 
 Return value
End Function

;DETERMINE GENDER
Function GetGender(char) ;0=male, 1=female
 value=0
 If charModel(char)=>14 Then value=1
 Return value
End Function

;IDENTIFY BEAREDED FACE
Function GetBeard(char) ;0=bare, 1=beard
 value=0
 If GetGender(char)=0
  If charFace(char)=>16 And charFace(char)=<41 Then value=1
  If charFace(char)=>58 And charFace(char)=<65 Then value=1
  If charFace(char)=>73 And charFace(char)=<82 Then value=1 
 EndIf
 Return value
End Function

;DETERMINE RACE
Function GetRace(char) ;0=white, 1=latino, 2=black
 value=0
 If charFace(char)=>51 And charFace(char)=<68 Then value=1
 If charFace(char)=>69 And charFace(char)=<86 Then value=2
 Return value
End Function

;DETERMINE VOICE PITCH
Function GetVoice(cyc)
 value=22050 : char=pChar(cyc)
 ;masculine tones
 If (ModelType(char)=>3 And ModelType(char)=<4) Or charHeight(char)=>18 Then value=21000
 If (ModelType(char)=>5 And ModelType(char)=<6) Or charHeight(char)=>24 Then value=20000
 ;femenine tones
 If ModelType(char)=1 Or (ModelType(char)=<2 And charHeight(char)=<6) Then value=24000
 If GetGender(char)=1 Then value=30000
 Return value
End Function

;DEFAULT THEME PITCH
Function DefaultPitch(theme)
 pitch=22050 
 If theme=1 Then pitch=44100 
 If theme=>26 And theme=<42 Then pitch=8000
 Return pitch
End Function

;EDITOR WARNINGS
Function EditorWarnings(box,x#,y#)
 If foc=box And screen=51
  ;profile
  If page=1 And blockData=1
   If foc=>2 And foc=<7 Then warnX#=x# : warnY#=y#+16 : warning$="(This value is beyond your control)"
  EndIf
  If page=1 And blockImage=1
   If foc=1 Or (foc=>8 And foc=<9) Then warnX#=x# : warnY#=y#+16 : warning$="(This value is beyond your control)"
  EndIf
  ;appearance
  If page=2 And blockData=1
   If foc=1 Or foc=7 Then warnX#=x# : warnY#=y#+16 : warning$="(This value is beyond your control)"
  EndIf
  If page=2 And blockImage=1
   If foc=>1 And foc=<10 Then warnX#=x# : warnY#=y#+16 : warning$="(This value is beyond your control)"
  EndIf
  If page=2 And (blockKit=1 Or screenAgenda=4)
   If foc=8 Then warnX#=x# : warnY#=y#+16 : warning$="(This value is temporarily locked)"
  EndIf
  If page=2 And blockStyle=1
   If foc=>9 And foc=<10 Then warnX#=x# : warnY#=y#+16 : warning$="(This value is temporarily locked)"
  EndIf
 EndIf
End Function