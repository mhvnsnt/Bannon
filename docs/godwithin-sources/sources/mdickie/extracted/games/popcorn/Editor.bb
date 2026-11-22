;//////////////////////////////////////////////////////////////////////////////
;------------------------------ POPCORN: EDITOR -------------------------------
;//////////////////////////////////////////////////////////////////////////////

;-------------------------------------------------------------------
;///////////////////// 21. EDIT CHARACTER //////////////////////////
;-------------------------------------------------------------------
Function EditCharacter()
;loading
Loader("Please Wait","Loading Character")
;camera
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
PositionEntity cam,0,22,-36
RotateEntity cam,4,0,0
CameraClsMode cam,0,1
MoveMouse 400,600
;load existing costume
If saver=<no_chars Then CopyChar(saver,0)
If saver=no_chars+1 Then CopyChar(1,0)
charStudio(0)=fed
;model
InitModel()
;light
light=CreateLight(1)
PositionEntity light,50,30,-80
LightColor light,150,150,150
AmbientLight 200,200,200
;thumbnail
pic=CreateSprite()
ScaleSprite pic,5,5
PositionEntity pic,22.9,26,0
;assess blocks
blockData=0 : blockEyes=0 : blockProps=0
blockModel=0 : blockImage=0
If game=1 And screenAgenda<>5
 blockData=1 : blockModel=1
 If charVariable(saver,slot)=1 Then blockEyes=1
 If charVariable(saver,slot)=2 Or gamResource(slot,1)=0 Then blockImage=1
 If charVariable(saver,slot)=3 Or gamResource(slot,2)=0 Then blockProps=1
EndIf
If screenAgenda=5 Then blockProps=1
;frame rating
period=1000/FPS
time=MilliSecs()-period
UpdateWorld
RenderWorld 1
;MAIN LOOP
page=1 : foc=1 : oldfoc=foc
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
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
	screenCall=0 
	gotim=gotim+1
	If gotim>20 
	 ;quit
	 If KeyDown(1) And keytim=0 Then go=-1
	 ;browse pages
	 If MouseDown(1) And foc<>99 And MouseX()>540
	  If page=1 And foc=16 And keytim=0 Then page=2 : foc=12 : PlaySound sMenuGo : gotim=0 : keytim=6
	  If page=2 And foc=12 And keytim=0 Then page=1 : foc=16 : PlaySound sMenuGo : gotim=0 : keytim=6
	  ;save & exit
	  If page=1 And foc=17 And keytim=0 Then go=1
	  If page=2 And foc=13 And keytim=0 Then go=1
	  ;detour to cosmetics
	  If page=2 And foc=11 And screenAgenda<>5 Then go=2
	 EndIf
	EndIf
	
    ;prepare to examine model
	If oldfoc=99 And page=1 Then foc=15
	If oldfoc=99 And page=2 Then foc=11 
	If MouseX()>270 And MouseX()<530 
	 If MouseDown(1) Or MouseDown(2) Then foc=99
	 If foc=99 And oldfoc<>99 Then void=MouseXSpeed()
	EndIf
	If (MouseDown(1) Or MouseDown(2)) And oldfoc=99 Then foc=99 
	
	;calculate points system
	If game=1 Then points=210 Else points=999
	points=points-charDir(0)
	points=points-charWri(0)
	points=points-charPer(0)
	points=points-charAct(0)     
	If points<0 Then points=0
	
 	
    ;///////////////////////////// PAGE 1 - STATISTICS ////////////////////////
	If keytim=0 And page=1 And foc>1 And foc<99
	 ;search left
	 If MouseDown(2) 
	  If foc=2 And blockData=0 Then charAge(0)=charAge(0)-1 : PlaySound sMenuBrowse : keytim=3
	  If foc=3 And blockData=0 Then charPop(0)=charPop(0)-1 : PlaySound sMenuBrowse : keytim=3
      If foc=4 And blockData=0 Then charRep(0)=charRep(0)-1 : PlaySound sMenuBrowse : keytim=3
      If foc=5 And blockData=0 Then charAtt(0)=charAtt(0)-1 : PlaySound sMenuBrowse : keytim=3
	  If foc=6 And blockData=0 Then charHap(0)=charHap(0)-1 : PlaySound sMenuBrowse : keytim=3
	  If foc=7 And blockData=0 Then charDir(0)=charDir(0)-1 : PlaySound sMenuBrowse : keytim=3
      If foc=8 And blockData=0 Then charWri(0)=charWri(0)-1 : PlaySound sMenuBrowse : keytim=3
      If foc=9 And blockData=0 Then charPer(0)=charPer(0)-1 : PlaySound sMenuBrowse : keytim=3
	  If foc=10 And blockData=0 Then charAct(0)=charAct(0)-1 : PlaySound sMenuBrowse : keytim=3
	  If foc=11 And blockEyes=0 Then charEyes(0)=charEyes(0)-1 : PlaySound sMenuBrowse : keytim=8
	  If foc=12 And blockData=0 And screenAgenda=1 Then charFriend(0)=charFriend(0)-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=13 And blockData=0 And screenAgenda=1 Then charEnemy(0)=charEnemy(0)-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=14 And blockProps=0 Then charProp(0)=charProp(0)-1 : PlaySound sMenuBrowse : keytim=8
	  If foc=15 And blockImage=0 Then charMakeUp(0)=charMakeUp(0)-1 : PlaySound sMenuBrowse : keytim=8 
	 EndIf
	 ;search right
	 If MouseDown(1)
	  If foc=2 And blockData=0 Then charAge(0)=charAge(0)+1 : PlaySound sMenuBrowse : keytim=3
	  If foc=3 And blockData=0 Then charPop(0)=charPop(0)+1 : PlaySound sMenuBrowse : keytim=3
      If foc=4 And blockData=0 Then charRep(0)=charRep(0)+1 : PlaySound sMenuBrowse : keytim=3
      If foc=5 And blockData=0 Then charAtt(0)=charAtt(0)+1 : PlaySound sMenuBrowse : keytim=3
	  If foc=6 And blockData=0 Then charHap(0)=charHap(0)+1 : PlaySound sMenuBrowse : keytim=3
	  If foc=7 And blockData=0 And points>0 Then charDir(0)=charDir(0)+1 : PlaySound sMenuBrowse : keytim=3
      If foc=8 And blockData=0 And points>0 Then charWri(0)=charWri(0)+1 : PlaySound sMenuBrowse : keytim=3
      If foc=9 And blockData=0 And points>0 Then charPer(0)=charPer(0)+1 : PlaySound sMenuBrowse : keytim=3
	  If foc=10 And blockData=0 And points>0 Then charAct(0)=charAct(0)+1 : PlaySound sMenuBrowse : keytim=3
	  If foc=11 And blockEyes=0 Then charEyes(0)=charEyes(0)+1 : PlaySound sMenuBrowse : keytim=8
	  If foc=12 And blockData=0 And screenAgenda=1 Then charFriend(0)=charFriend(0)+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=13 And blockData=0 And screenAgenda=1 Then charEnemy(0)=charEnemy(0)+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=14 And blockProps=0 Then charProp(0)=charProp(0)+1 : PlaySound sMenuBrowse : keytim=8
	  If foc=15 And blockImage=0 Then charMakeUp(0)=charMakeUp(0)+1 : PlaySound sMenuBrowse : keytim=8
	 EndIf
	 ;randomize
	 If KeyDown(57)  
	  If foc=2 And blockData=0 Then charAge(0)=Rnd(13,60) : PlaySound sMenuBrowse : keytim=5
	  If foc=3 And blockData=0 Then charPop(0)=Rnd(30,99) : PlaySound sMenuBrowse : keytim=5
      If foc=4 And blockData=0 Then charRep(0)=Rnd(30,99) : PlaySound sMenuBrowse : keytim=5
      If foc=5 And blockData=0 Then charAtt(0)=Rnd(30,99) : PlaySound sMenuBrowse : keytim=5
	  If foc=6 And blockData=0 Then charHap(0)=Rnd(30,99) : PlaySound sMenuBrowse : keytim=5
	  If foc=7 And blockData=0 And screenAgenda=1 Then charDir(0)=Rnd(30,99) : PlaySound sMenuBrowse : keytim=5
      If foc=8 And blockData=0 And screenAgenda=1 Then charWri(0)=Rnd(30,99) : PlaySound sMenuBrowse : keytim=5
      If foc=9 And blockData=0 And screenAgenda=1 Then charPer(0)=Rnd(30,99) : PlaySound sMenuBrowse : keytim=5
	  If foc=10 And blockData=0 And screenAgenda=1 Then charAct(0)=Rnd(30,99) : PlaySound sMenuBrowse : keytim=5
	  If foc=11 And blockEyes=0 Then charEyes(0)=Rnd(1,3) : PlaySound sMenuBrowse : keytim=5
	  If foc=12 And blockData=0 And screenAgenda=1 Then charFriend(0)=Rnd(1,no_chars) : PlaySound sMenuBrowse : keytim=5
	  If foc=13 And blockData=0 And screenAgenda=1 Then charEnemy(0)=Rnd(1,no_chars) : PlaySound sMenuBrowse : keytim=5
	  If foc=14 And blockProps=0 Then charProp(0)=Rnd(1,no_props) : PlaySound sMenuBrowse : keytim=5
	  If foc=15 And blockImage=0 Then charMakeUp(0)=Rnd(1,8) : PlaySound sMenuBrowse : keytim=5
	 EndIf
	 ;revert
	 If KeyDown(14)
	  PlaySound sMenuBrowse : keytim=3
	  If foc=2 And blockData=0 Then charAge(0)=21
	  If foc=3 And blockData=0 Then charPop(0)=50
      If foc=4 And blockData=0 Then charRep(0)=50
      If foc=5 And blockData=0 Then charAtt(0)=50
	  If foc=6 And blockData=0 Then charHap(0)=50
	  If foc=7 And blockData=0 And screenAgenda=1 Then charDir(0)=50
      If foc=8 And blockData=0 And screenAgenda=1 Then charWri(0)=50
      If foc=9 And blockData=0 And screenAgenda=1 Then charPer(0)=50
	  If foc=10 And blockData=0 And screenAgenda=1 Then charAct(0)=50
	  If foc=11 And blockEyes=0 Then charEyes(0)=0
	  If foc=12 And blockData=0 Then charFriend(0)=0
	  If foc=13 And blockData=0 Then charEnemy(0)=0
	  If foc=14 And blockProps=0 Then charProp(0)=0
	  If foc=15 And blockImage=0 Then charMakeUp(0)=0
	 EndIf
	 ;recipricate friendship
	 If KeyDown(15) And foc=12 And charFriend(0)>0 And blockData=0 And screenAgenda=1
	  keytim=10 : PlaySound sSwitch
	  charFriend(charFriend(0))=saver
	 EndIf
	 ;recipricate enemy
	 If KeyDown(15) And foc=13 And charEnemy(0)>0 And blockData=0 And screenAgenda=1
	  keytim=10 : PlaySound sSwitch
	  charEnemy(charEnemy(0))=saver
	 EndIf 
	EndIf
	;;///////////////////////// PAGES 2 - COSTUME ///////////////////////////////////////
	If keytim=0 And page=2 And foc<99
	 ;height
	 If foc=1 And blockModel=0
	  If KeyDown(57) Then charHeight(0)=Rnd(1,35) : keytim=5 : PlaySound sMenuBrowse
	  If MouseDown(2) Then charHeight(0)=charHeight(0)-1 : keytim=3 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charHeight(0)=charHeight(0)+1 : keytim=3 : PlaySound sMenuBrowse 
	  If KeyDown(14) Then charHeight(0)=12 : PlaySound sMenuBack : keytim=10
	 EndIf
	 ;body
	 If foc=2 And blockImage=0
	  If KeyDown(57) ;randomize
	   keytim=6 : PlaySound sMenuBrowse
	   Repeat 
	    charModel(0)=Rnd(1,no_models)
	   Until ModelType(0)=ModelType(saver) Or blockModel=0
	  EndIf
	  If MouseDown(2) ;search left
	   keytim=6 : PlaySound sMenuBrowse
	   Repeat 
	    charModel(0)=charModel(0)-1
	    If charModel(0)<1 Then charModel(0)=no_models
	   Until ModelType(0)=ModelType(saver) Or blockModel=0
	  EndIf
	  If MouseDown(1) ;search right
	   keytim=6 : PlaySound sMenuBrowse
	   Repeat 
	    charModel(0)=charModel(0)+1
	    If charModel(0)>no_models Then charModel(0)=1
	   Until ModelType(0)=ModelType(saver) Or blockModel=0
	  EndIf
	  If KeyDown(28) ;refresh model
	   screenCall=1 : PlaySound sMenuGo : keytim=10 
	  EndIf 
	 EndIf
	 ;hairstyle
	 If foc=3 And blockImage=0
	  If KeyDown(57) Then charHairStyle(0)=Rnd(0,no_hstyles) : keytim=5 : PlaySound sMenuBrowse
	  If MouseDown(2) Then charHairStyle(0)=charHairStyle(0)-1 : keytim=6 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charHairStyle(0)=charHairStyle(0)+1 : keytim=6 : PlaySound sMenuBrowse 
	  If KeyDown(14) Then charHairStyle(0)=0 : PlaySound sMenuBack : keytim=10
	 EndIf
	 ;headwear
	 If foc=4 And blockImage=0
	  If MouseDown(2) Then charHat(0)=charHat(0)-1 : keytim=6 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charHat(0)=charHat(0)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charHat(0)=Rnd(0,no_hats) : keytim=6 : PlaySound sMenuBrowse	  
	  ManipulateColour(charHatR(0),charHatG(0),charHatB(0))
	  charHatR(0)=manipR : charHatG(0)=manipG : charHatB(0)=manipB   
	 EndIf
	 ;eyewear
	 If foc=5 And blockImage=0
	  If MouseDown(2) Then charSpecs(0)=charSpecs(0)-1 : keytim=6 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charSpecs(0)=charSpecs(0)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charSpecs(0)=Rnd(0,no_specs) : keytim=6 : PlaySound sMenuBrowse 
	  ManipulateColour(charSpecsR(0),charSpecsG(0),charSpecsB(0))
	  charSpecsR(0)=manipR : charSpecsG(0)=manipG : charSpecsB(0)=manipB     
	 EndIf
	 ;hair
	 If foc=6 And blockImage=0
	  If MouseDown(2) Then charHair(0)=charHair(0)-1 : keytim=6 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charHair(0)=charHair(0)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charHair(0)=Rnd(1,no_hairs) : keytim=6 : PlaySound sMenuBrowse 
	  ManipulateColour(charHairR(0),charHairG(0),charHairB(0))
	  charHairR(0)=manipR : charHairG(0)=manipG : charHairB(0)=manipB     
	 EndIf
	 ;face 
	 If foc=7 And blockModel=0
	  If MouseDown(2) Then charFace(0)=charFace(0)-1 : keytim=5 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charFace(0)=charFace(0)+1 : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charFace(0)=Rnd(1,no_faces) : keytim=6 : PlaySound sMenuBrowse 
	  ManipulateColour(charFaceR(0),charFaceG(0),charFaceB(0))
	  charFaceR(0)=manipR : charFaceG(0)=manipG : charFaceB(0)=manipB     
	 EndIf
	 ;body
	 If foc=8 And blockImage=0
	  If MouseDown(2) Then charBody(0)=charBody(0)-1 : keytim=5 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charBody(0)=charBody(0)+1 : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charBody(0)=Rnd(1,no_bodies) : keytim=6 : PlaySound sMenuBrowse 
	  ManipulateColour(charBodyR(0),charBodyG(0),charBodyB(0))
	  charBodyR(0)=manipR : charBodyG(0)=manipG : charBodyB(0)=manipB     
	 EndIf
	 ;arms
	 If foc=9 And blockImage=0
	  If MouseDown(2) Then charArms(0)=charArms(0)-1 : keytim=5 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charArms(0)=charArms(0)+1 : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charArms(0)=Rnd(1,no_arms) : keytim=6 : PlaySound sMenuBrowse 
	  ManipulateColour(charArmsR(0),charArmsG(0),charArmsB(0))
	  charArmsR(0)=manipR : charArmsG(0)=manipG : charArmsB(0)=manipB     
	 EndIf
	 ;legs
	 If foc=10 And blockImage=0
	  If MouseDown(2) Then charLegs(0)=charLegs(0)-1 : keytim=5 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charLegs(0)=charLegs(0)+1 : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charLegs(0)=Rnd(1,no_legs) : keytim=6 : PlaySound sMenuBrowse 
	  ManipulateColour(charLegsR(0),charLegsG(0),charLegsB(0))
	  charLegsR(0)=manipR : charLegsG(0)=manipG : charLegsB(0)=manipB     
	 EndIf	  
	EndIf
	
	;CHECK LIMITS
	CheckLimits(0)
	;career initiation
	If screenAgenda=5
	 charPop(0)=50 : charRep(0)=60
	 charAtt(0)=80 : charHap(0)=70
	 charFriend(0)=0 : charEnemy(0)=0
	EndIf
	
	;MANAGE ANIMATION
	pStance(0)=1 
	If charProp(0)=3 Then pStance(0)=2 ;gun
	If charProp(0)=>5 And charProp(0)=<8 Then pStance(0)=3 ;items
	If charProp(0)=4 Or charProp(0)=13 Then pStance(0)=4 ;fighting  
	;switch sequence
	If pStance(0)<>pOldStance(0) 
	 Animate p(0),1,0.1,pSeq(0,pStance(0)),5
	 pOldStance(0)=pStance(0)
	EndIf
	 
	;TURN MODEL
	If foc=99 Then TurnEntity p(0),0,MouseXSpeed()+360,0 Else RotateEntity p(0),0,130+(MouseX()/8),0
	;scale model
	scaler#=charHeight(0)*0.0025
	ScaleEntity p(0),0.35+scaler#,0.35+scaler#,0.35+scaler#
	
	;TEXTURE MODEL
	ApplyCostume(0,0)
	;face/heel
	If charEyes(0)>0 Then EntityTexture FindChild(p(0),"Head"),tEyes(charEyes(0)),0,3
	;display thumbnail
	If page=2
	 tex=tVoid : texR=255 : texG=255 : texB=255
	 If foc=4 Then tex=tMouth(0) : texR=charHatR(0) : texG=charHatG(0) : texB=charHatB(0)
     If foc=5 Then tex=tMouth(0) : texR=charSpecsR(0) : texG=charSpecsG(0) : texB=charSpecsB(0)
	 If foc=6 Then tex=tHair(charHair(0)) : texR=charHairR(0) : texG=charHairG(0) : texB=charHairB(0)
	 If foc=7 Then tex=tFace(charFace(0)) : texR=charFaceR(0) : texG=charFaceG(0) : texB=charFaceB(0)
     If foc=8 Then tex=tBody(charBody(0)) : texR=charBodyR(0) : texG=charBodyG(0) : texB=charBodyB(0)
	 If foc=9 Then tex=tArms(charArms(0)) : texR=charArmsR(0) : texG=charArmsG(0) : texB=charArmsB(0)
	 If foc=10 Then tex=tLegs(charLegs(0)) : texR=charLegsR(0) : texG=charLegsG(0) : texB=charLegsB(0)
	 ShowEntity pic
	 If tex>0 Then EntityTexture pic,tex,0,1
     EntityColor pic,texR,texG,texB
	EndIf
	If page=1 Then HideEntity pic

	;CAMERA
	;PositionEntity light,-40+(MouseX()/10),10,-30 
	PointEntity light,p(0)
	If go=1 Then CameraClsColor cam,25,5,5 : CameraClsMode cam,1,1

 UpdateWorld
 Next
 If go<>1 Then TileImage gTile : DrawImage gStudio(charStudio(0)),400,55
 RenderWorld 1

 ;DISPLAYS
 If go=0
  SetFont font(1)
  warning$="" : warnX=0 : warnY=0
  ;////////// STATS DISPLAY //////////////////
  If page=1
   ;left options
   x=140 : y=165
   DrawOption(1,x,y,charName$(0),"",0,0)
   DrawOption(2,x,y+40,"Age",charAge(0)+" yrs",1,2)
   DrawOption(3,x,y+80,"Popularity",charPop(0),1,2)
   DrawOption(4,x,y+110,"Reputation",charRep(0),1,2)
   DrawOption(5,x,y+140,"Attitude",charAtt(0),1,2)
   DrawOption(6,x,y+170,"Happiness",charHap(0),1,2)
   DrawOption(7,x,y+205,"Directing",charDir(0),1,2)
   DrawOption(8,x,y+235,"Writing",charWri(0),1,2)
   DrawOption(9,x,y+265,"Performing",charPer(0),1,2)
   DrawOption(10,x,y+295,"Acting",charAct(0),1,2)
   ;right options
   x=660 : y=165
   DrawOption(11,x,y+40,"Demeanour",textEyes$(charEyes(0)),1,2)
   If charFriend(0)=0 Then DrawOption(12,x,y+80,"Friend","None",1,2) 
   If charFriend(0)>0 Then DrawOption(12,x,y+80,"Friend",charName$(charFriend(0)),1,2)
   If charEnemy(0)=0 Then DrawOption(13,x,y+110,"Enemy","None",1,2)
   If charEnemy(0)>0 Then DrawOption(13,x,y+110,"Enemy",charName$(charEnemy(0)),1,2)
   DrawOption(14,x,y+150,"Prop",textProp$(charProp(0)),1,2)
   DrawOption(15,x,y+185,"Make-Up",textMakeUp$(charMakeUp(0)),1,2)
   DrawOption(16,x,420,">>> APPEARANCE >>>","",0,0)
   DrawOption(17,x,455,"<<< SAVE & EXIT <<<","",0,0)
   ;relationship previews
   If foc=12 And charFriend(0)>0 Then DrawImage charPhoto(charFriend(0)),x-120,y+80
   If foc=13 And charEnemy(0)>0 Then DrawImage charPhoto(charEnemy(0)),x-120,y+110
   ;enter name
   If MouseDown(1) And keytim=0 And gotim>10 And foc=1
    keytim=10 : FlushKeys()
    DrawImage gMenu(1),140,165 : Flip
    Locate 62,157 : Color 0,0,0
    oldTitle$=charName$(0)
    charName$(0)=Left$(Input$(""),20) 
    If charName$(0)="" Then charName$(0)=oldTitle$
   EndIf
   ;points warning
   If game=1 And screenAgenda=5 And foc=>7 And foc=<10
    If points=0 Then Outline("(No Points Remaining!)",140,490,0,0,0,200,100,100)
    If points>0 Then Outline("("+points+" Points Remaining)",140,490,150,150,100,255,200,150)
   EndIf
   ;warnings & advice
   If warnY=0 And blockData=0
    If foc=12 And charFriend(0)>0 Then Outline("(Press TAB to reciprocate)",x,y+90,150,150,100,255,200,150)
    If foc=13 And charEnemy(0)>0 Then Outline("(Press TAB to reciprocate)",x,y+120,150,150,100,255,200,150)
   EndIf
   If warnX>0 And warnY>0 Then Outline(warning$,warnX,warnY,0,0,0,200,100,100)
  EndIf
  ;///////////// APPEARANCE DISPLAY /////////////////
  If page=2
   ;color display
   x=655 : y=305
   colR$="???" : colG$="???" : colB$="???"
   If foc=4 Then colR$=charHatR(0) : colG$=charHatG(0) : colB$=charHatB(0)
   If foc=5 Then colR$=charSpecsR(0) : colG$=charSpecsG(0) : colB$=charSpecsB(0)
   If foc=6 Then colR$=charHairR(0) : colG$=charHairG(0) : colB$=charHairB(0)
   If foc=7 Then colR$=charFaceR(0) : colG$=charFaceG(0) : colB$=charFaceB(0)
   If foc=8 Then colR$=charBodyR(0) : colG$=charBodyG(0) : colB$=charBodyB(0)
   If foc=9 Then colR$=charArmsR(0) : colG$=charArmsG(0) : colB$=charArmsB(0)
   If foc=10 Then colR$=charLegsR(0) : colG$=charLegsG(0) : colB$=charLegsB(0)
   DrawImage gColour,x+1,y+1
   Color 200,0,0 : Text x-40,y,colR$,1,1
   Color 0,200,0 : Text x,y,colG$,1,1
   Color 0,0,200 : Text x+40,y,colB$,1,1
   ;options
   x=140 : y=175
   DrawOption(1,x,y,"Height",GetHeight$(charHeight(0)),1,2) 
   DrawOption(2,x,y+30,"Build",textBuild$(charModel(0)),1,2)
   DrawOption(3,x,y+65,"Hairstyle",textHair$(charHairStyle(0)),1,2)
   DrawOption(4,x,y+95,"Headwear",textHat$(charHat(0)),1,2)
   DrawOption(5,x,y+125,"Eyewear",textSpecs$(charSpecs(0)),1,2)
   If foc=2 And warnY=0 Then Outline("(Press ENTER to apply)",x,y+40,150,150,100,255,200,150)
   ;---------------
   DrawOption(6,x,y+165,"Hair",charHair(0),1,2)
   DrawOption(7,x,y+195,"Face",charFace(0),1,2)
   DrawOption(8,x,y+225,"Body",charBody(0),1,2)
   DrawOption(9,x,y+255,"Arms",charArms(0),1,2)
   DrawOption(10,x,y+285,"Legs",charLegs(0),1,2)
   ;----------------
   x=660 : y=340
   If game=1 And screenAgenda<>5 Then DrawOption(11,x,375,">>> PLASTIC SURGERY >>>","",0,0) 
   DrawOption(12,x,420,">>> PROFILE >>>","",0,0)
   DrawOption(13,x,455,"<<< SAVE & EXIT <<<","",0,0)
   ;warnings & advice
   If warnX>0 And warnY>0 Then Outline(warning$,warnX,warnY,0,0,0,200,100,100)
  EndIf
  ;inst
  SetFont font(1)
  Outline("LEFT/RIGHT CLICK=Change Values, SPACE=Randomize, BACKSPACE=Revert",400,580,130,130,130,255,255,255)
  If foc<>99 And MouseX()>300 And MouseX()<500 And MouseY()<540 Then Outline("(CLICK TO EXAMINE)",400,555,150,150,100,255,200,150)
  ;loading calls
  If screenCall=1
   QuickLoader(400,300,"Please Wait","Reconstructing Character")
   FreeEntity p(0)
   InitModel()
  EndIf
  ;cursor
  If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
  DrawImage gCursor,MouseX()+10,MouseY()+9
 EndIf ;taking photo?

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
If go=>1 Then PlaySound sMenuGo Else PlaySound sMenuBack
;save changes
If go=>1
 QuickLoader(400,300,"Please Wait","Saving Character")
 ;take photo
 If go=1
  photo=CreateImage(300,545)
  GrabImage photo,400,280
  MaskImage photo,25,5,5
  ;register portrait
  ScaleImage photo,0.23,0.23 
  SaveImage(photo,"Data/Portraits/Photo"+Dig$(saver,100)+".bmp")
  charPhoto(saver)=LoadImage("Data/Portraits/Photo"+Dig$(saver,100)+".bmp") 
  MaskImage charPhoto(saver),25,5,5
 EndIf
 ;confirm data
 CopyChar(0,saver)
 charStudio(saver)=fed
 If game=1 And gamResource(slot,1)=1 Then gamResource(slot,1)=2  
 If game=1 And gamResource(slot,2)=1 Then gamResource(slot,2)=2
 ;start career
 If game=1 And screenAgenda=5 Then ResetCareer() 
 ;increment roster
 If saver=no_chars+1
  no_chars=no_chars+1
  If no_chars>charLimit Then no_chars=charLimit
  fedSize(fed)=fedSize(fed)+1
  fedRoster(fed,fedSize(fed))=saver
  SaveWorld()
 EndIf
 ;update file
 If go=1 Then SaveChars()
EndIf
;free entities
FreeEntity p(0)
FreeEntity light
FreeEntity cam
FreeEntity pic
;proceed
If game=1 Then screen=4 Else screen=3
If go=2 Then screen=27 ;surgery
If screenAgenda=5 
 If go=-1 Then screen=13 ;cancel new career
 If go=1 Then screen=9 ;start new career
EndIf
End Function 

;INITIALISE CREATION MODEL
Function InitModel()
 ;sequences
 p(0)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(0))+".3ds")
 pSeq(0,200)=LoadAnimSeq(p(0),"Models/Sequences/Standard.3ds")
 pSeq(0,1)=ExtractAnimSeq(p(0),0,30,pSeq(0,200)) ;standing
 pSeq(0,2)=ExtractAnimSeq(p(0),450,480,pSeq(cyc,200)) ;machine gun hold
 pSeq(0,3)=ExtractAnimSeq(p(0),190,220,pSeq(cyc,200)) ;item hold
 pSeq(0,4)=ExtractAnimSeq(p(0),530,560,pSeq(cyc,200)) ;fighting stance 
 Animate p(0),1,0.1,pSeq(0,1),0
 PositionEntity p(0),0,-1,0
 pOldStance(0)=-1
End Function

;MANIPULATE COLOUR DATA
Function ManipulateColour(sourceR,sourceG,sourceB)
 manipR=sourceR : manipG=sourceG : manipB=sourceB
 If KeyDown(14) Then manipR=255 : manipG=255 : manipB=255 : keytim=10 : PlaySound sMenuBrowse
 If KeyDown(16) Then manipR=manipR+10 : keytim=2
 If KeyDown(30) Then manipR=manipR-10 : keytim=2
 If KeyDown(17) Then manipG=manipG+10 : keytim=2
 If KeyDown(31) Then manipG=manipG-10 : keytim=2
 If KeyDown(18) Then manipB=manipB+10 : keytim=2
 If KeyDown(32) Then manipB=manipB-10 : keytim=2
 If KeyDown(19) Then manipR=manipR+10 : manipG=manipG+10 : manipB=manipB+10 : keytim=2
 If KeyDown(33) Then manipR=manipR-10 : manipG=manipG-10 : manipB=manipB-10 : keytim=2 
End Function

;CHECK ATTRIBUTE/COSTUME LIMITS
Function CheckLimits(char)
 If charAge(char)<13 Then charAge(char)=13
 If charAge(char)>100 Then charAge(char)=100
 ;---------
 If charPop(char)<30 Then charPop(char)=30
 If charPop(char)>99 Then charPop(char)=99
 If charRep(char)<30 Then charRep(char)=30
 If charRep(char)>99 Then charRep(char)=99
 If charAtt(char)<30 Then charAtt(char)=30
 If charAtt(char)>99 Then charAtt(char)=99
 If charHap(char)<30 Then charHap(char)=30
 If charHap(char)>99 Then charHap(char)=99
 ;---------
 If charDir(char)<30 Then charDir(char)=30
 If charDir(char)>99 Then charDir(char)=99
 If charWri(char)<30 Then charWri(char)=30
 If charWri(char)>99 Then charWri(char)=99
 If charPer(char)<30 Then charPer(char)=30
 If charPer(char)>99 Then charPer(char)=99
 If charAct(char)<30 Then charAct(char)=30
 If charAct(char)>99 Then charAct(char)=99
 ;---------
 If charEyes(char)<1 Then charEyes(char)=3
 If charEyes(char)>3 Then charEyes(char)=1
 If charFriend(char)<0 Then charFriend(char)=no_chars
 If charFriend(char)>no_chars Then charFriend(char)=0
 If charEnemy(char)<0 Then charEnemy(char)=no_chars
 If charEnemy(char)>no_chars Then charEnemy(char)=0
 If charProp(char)<0 Then charProp(char)=no_props
 If charProp(char)>no_props Then charProp(char)=0
 If charMakeUp(char)<0 Then charMakeUp(char)=8
 If charMakeUp(char)>8 Then charMakeUp(char)=0
 ;-------- APPEARANCE -------------------
 If charHeight(char)<0 Then charHeight(char)=0
 If charHeight(char)>23 Then charHeight(char)=23
 If charModel(char)<1 Then charModel(char)=no_models
 If charModel(char)>no_models Then charModel(char)=1
 If charHairStyle(char)<0 Then charHairStyle(char)=no_hstyles
 If charHairStyle(char)>no_hstyles Then charHairStyle(char)=0
 ;----------------------------
 If charHat(char)<0 Then charHat(char)=no_hats
 If charHat(char)>no_hats Then charHat(char)=0
 If charHatR(char)<0 Then charHatR(char)=0
 If charHatR(char)>255 Then charHatR(char)=255
 If charHatG(char)<0 Then charHatG(char)=0
 If charHatG(char)>255 Then charHatG(char)=255
 If charHatB(char)<0 Then charHatB(char)=0
 If charHatB(char)>255 Then charHatB(char)=255
 ;----------------------------
 If charSpecs(char)<0 Then charSpecs(char)=no_specs
 If charSpecs(char)>no_specs Then charSpecs(char)=0
 If charSpecsR(char)<0 Then charSpecsR(char)=0
 If charSpecsR(char)>255 Then charSpecsR(char)=255
 If charSpecsG(char)<0 Then charSpecsG(char)=0
 If charSpecsG(char)>255 Then charSpecsG(char)=255
 If charSpecsB(char)<0 Then charSpecsB(char)=0
 If charSpecsB(char)>255 Then charSpecsB(char)=255
 ;----------------------------
 If charHair(char)<1 Then charHair(char)=no_hairs
 If charHair(char)>no_hairs Then charHair(char)=1
 If charHairR(char)<0 Then charHairR(char)=0
 If charHairR(char)>255 Then charHairR(char)=255
 If charHairG(char)<0 Then charHairG(char)=0
 If charHairG(char)>255 Then charHairG(char)=255
 If charHairB(char)<0 Then charHairB(char)=0
 If charHairB(char)>255 Then charHairB(char)=255
 ;----------------------------
 If charFace(char)<1 Then charFace(char)=no_faces
 If charFace(char)>no_faces Then charFace(char)=1
 If charFaceR(char)<0 Then charFaceR(char)=0
 If charFaceR(char)>255 Then charFaceR(char)=255
 If charFaceG(char)<0 Then charFaceG(char)=0
 If charFaceG(char)>255 Then charFaceG(char)=255
 If charFaceB(char)<0 Then charFaceB(char)=0
 If charFaceB(char)>255 Then charFaceB(char)=255
 ;----------------------------
 If charBody(char)<1 Then charBody(char)=no_bodies
 If charBody(char)>no_bodies Then charBody(char)=1
 If charBodyR(char)<0 Then charBodyR(char)=0
 If charBodyR(char)>255 Then charBodyR(char)=255
 If charBodyG(char)<0 Then charBodyG(char)=0
 If charBodyG(char)>255 Then charBodyG(char)=255
 If charBodyB(char)<0 Then charBodyB(char)=0
 If charBodyB(char)>255 Then charBodyB(char)=255
 ;----------------------------
 If charArms(char)<1 Then charArms(char)=no_arms
 If charArms(char)>no_arms Then charArms(char)=1
 If charArmsR(char)<0 Then charArmsR(char)=0
 If charArmsR(char)>255 Then charArmsR(char)=255
 If charArmsG(char)<0 Then charArmsG(char)=0
 If charArmsG(char)>255 Then charArmsG(char)=255
 If charArmsB(char)<0 Then charArmsB(char)=0
 If charArmsB(char)>255 Then charArmsB(char)=255
 ;----------------------------
 If charLegs(char)<1 Then charLegs(char)=no_legs
 If charLegs(char)>no_legs Then charLegs(char)=1
 If charLegsR(char)<0 Then charLegsR(char)=0
 If charLegsR(char)>255 Then charLegsR(char)=255
 If charLegsG(char)<0 Then charLegsG(char)=0
 If charLegsG(char)>255 Then charLegsG(char)=255
 If charLegsB(char)<0 Then charLegsB(char)=0
 If charLegsB(char)>255 Then charLegsB(char)=255 
End Function

;APPLY ALL COSTUME CHOICES
Function ApplyCostume(cyc,char)
 ApplyClothing(cyc,char)
 ApplyHairstyles(cyc,char)
 ApplyHeadwear(cyc,char)
 ApplyEyewear(cyc,char)
 ApplyProps(cyc,char)
 ApplyMakeUp(cyc,char)
End Function

;APPLY CLOTHING
Function ApplyClothing(cyc,char)
 ;head
 tex=tFace(charFace(char))
 texR=charFaceR(char) : texG=charFaceG(char) : texB=charFaceB(char)
 EntityColor FindChild(p(cyc),"Head"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"Head"),tex,0,1
 EntityColor FindChild(p(cyc),"Throat"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"Throat"),tex,0,1
 ;body
 tex=tBody(charBody(char))
 texR=charBodyR(char) : texG=charBodyG(char) : texB=charBodyB(char)
 EntityColor FindChild(p(cyc),"Body"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"Body"),tex,0,1
 ;left arm
 tex=tArms(charArms(char))
 texR=charArmsR(char) : texG=charArmsG(char) : texB=charArmsB(char)
 EntityColor FindChild(p(cyc),"L_Bicep"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"L_Bicep"),tex,0,1
 EntityColor FindChild(p(cyc),"L_Arm"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"L_Arm"),tex,0,1
 EntityColor FindChild(p(cyc),"L_Palm"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"L_Palm"),tex,0,1
 For count=1 To 2
  EntityColor FindChild(p(cyc),"L_Thumb0"+count),texR,texG,texB
  EntityTexture FindChild(p(cyc),"L_Thumb0"+count),tex,0,1
 Next
 For count=1 To 8
  EntityColor FindChild(p(cyc),"L_Finger0"+count),texR,texG,texB
  EntityTexture FindChild(p(cyc),"L_Finger0"+count),tex,0,1
 Next
 ;right arm
 tex=tArms(charArms(char))
 texR=charArmsR(char) : texG=charArmsG(char) : texB=charArmsB(char)
 EntityColor FindChild(p(cyc),"R_Bicep"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"R_Bicep"),tex,0,1
 EntityColor FindChild(p(cyc),"R_Arm"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"R_Arm"),tex,0,1
 EntityColor FindChild(p(cyc),"R_Palm"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"R_Palm"),tex,0,1
 For count=1 To 2
  EntityColor FindChild(p(cyc),"R_Thumb0"+count),texR,texG,texB
  EntityTexture FindChild(p(cyc),"R_Thumb0"+count),tex,0,1
 Next
 For count=1 To 8
  EntityColor FindChild(p(cyc),"R_Finger0"+count),texR,texG,texB
  EntityTexture FindChild(p(cyc),"R_Finger0"+count),tex,0,1
 Next
 ;legs
 tex=tLegs(charLegs(char))
 texR=charLegsR(char) : texG=charLegsG(char) : texB=charLegsB(char)
 EntityColor FindChild(p(cyc),"Hips"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"Hips"),tex,0,1
 EntityColor FindChild(p(cyc),"L_Thigh"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"L_Thigh"),tex,0,1
 EntityColor FindChild(p(cyc),"L_Leg"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"L_Leg"),tex,0,1
 EntityColor FindChild(p(cyc),"L_Foot"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"L_Foot"),tex,0,1
 EntityColor FindChild(p(cyc),"R_Thigh"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"R_Thigh"),tex,0,1
 EntityColor FindChild(p(cyc),"R_Leg"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"R_Leg"),tex,0,1
 EntityColor FindChild(p(cyc),"R_Foot"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"R_Foot"),tex,0,1
End Function

;APPLY HAIRSTYLES
Function ApplyHairstyles(cyc,char)
 ;hide all by default
 EntityAlpha FindChild(p(cyc),"Hair_Short"),0 : EntityAlpha FindChild(p(cyc),"Hair_Spike"),0
 EntityAlpha FindChild(p(cyc),"Hair_Quiff"),0 : EntityAlpha FindChild(p(cyc),"Hair_Mop"),0
 EntityAlpha FindChild(p(cyc),"Hair_Afro"),0 : EntityAlpha FindChild(p(cyc),"Hair_Full"),0
 EntityAlpha FindChild(p(cyc),"Hair_Punk"),0 : EntityAlpha FindChild(p(cyc),"Hair_Bald"),0
 EntityAlpha FindChild(p(cyc),"Hair_Thin"),0 : EntityAlpha FindChild(p(cyc),"Hair_Thick"),0
 EntityAlpha FindChild(p(cyc),"Hair_Pony"),0 : EntityAlpha FindChild(p(cyc),"Hair_Long"),0
 EntityAlpha FindChild(p(cyc),"Hair_Raise"),0 : EntityAlpha FindChild(p(cyc),"Hair_Rolls"),0
 EntityAlpha FindChild(p(cyc),"Hair_Curl"),0 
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
 If charHat(char)>0
  h=charHairStyle(char) 
  If (h=>5 And h=<13) Or (h=>18 And h=<23) Or (h=>28 And h=<32) Then hairerA$="Hair_Short"
 EndIf
 If charHat(char)=11 Then showA=0 : showB=0
 ;compose hair
 If charHairStyle(char)>1
  If showA=1
   EntityAlpha FindChild(p(cyc),hairerA$),1
   EntityColor FindChild(p(cyc),hairerA$),charHairR(char),charHairG(char),charHairB(char)
   EntityTexture FindChild(p(cyc),hairerA$),tHair(charHair(char)),0,1
  EndIf
  If showB=1
   EntityAlpha FindChild(p(cyc),hairerB$),1 
   EntityColor FindChild(p(cyc),hairerB$),charHairR(char),charHairG(char),charHairB(char)
   EntityTexture FindChild(p(cyc),hairerB$),tHair(charHair(char)),0,1
  EndIf
 EndIf
 ;shaved head
 If charHairStyle(char)<>1 And screen=21 Then EntityTexture FindChild(p(cyc),"Head"),tMouth(0),0,2
 If charHairStyle(char)=1 Then EntityTexture FindChild(p(cyc),"Head"),tShaved,0,2
End Function

;APPLY HEADWEAR
Function ApplyHeadwear(cyc,char)
 ;hide by default
 HideEntity FindChild(p(cyc),"Hat")
 HideEntity FindChild(p(cyc),"CapA")
 HideEntity FindChild(p(cyc),"Helmet")
 ;construct hats
 If charHat(char)=>1 And charHat(char)=<4
  ShowEntity FindChild(p(cyc),"Hat")
  If charHat(char)=1 Or charHat(char)=2 Then EntityTexture FindChild(p(cyc),"Hat"),tHatBlack ;black 
  If charHat(char)=3 Or charHat(char)=4 Then EntityTexture FindChild(p(cyc),"Hat"),tHatWhite ;white
  EntityColor FindChild(p(cyc),"Hat"),charHatR(char),charHatG(char),charHatB(char)
  If charHat(char)=1 Or charHat(char)=3 ;normal positions
   RotateEntity FindChild(p(cyc),"Hat"),5,0,0
   PositionEntity FindChild(p(cyc),"Hat"),0,9.5,0.9
  EndIf
  If charHat(char)=2 Or charHat(char)=4 ;dipped positions
   RotateEntity FindChild(p(cyc),"Hat"),25,0,-10
   PositionEntity FindChild(p(cyc),"Hat"),0,9.5,1.5
  EndIf
 EndIf
 ;construct caps
 If charHat(char)=>5 And charHat(char)=<10
  ShowEntity FindChild(p(cyc),"CapA")
  If charHat(char)=>5 And charHat(char)=<7 Then EntityTexture FindChild(p(cyc),"CapA"),tCapBlack ;black 
  If charHat(char)=>8 And charHat(char)=<10 Then EntityTexture FindChild(p(cyc),"CapA"),tCapWhite ;white
  EntityColor FindChild(p(cyc),"CapA"),charHatR(char),charHatG(char),charHatB(char)
  If charHat(char)=5 Or charHat(char)=8 ;normal positions
   ScaleEntity FindChild(p(cyc),"CapA"),1.1,1.1,1.1
   RotateEntity FindChild(p(cyc),"CapA"),0,0,0
   PositionEntity FindChild(p(cyc),"CapA"),0,9.25,0.8
  EndIf
  If charHat(char)=6 Or charHat(char)=9 ;dipped positions
   ScaleEntity FindChild(p(cyc),"CapA"),1.1,1.1,1.1
   RotateEntity FindChild(p(cyc),"CapA"),20,-20,0
   If (screen=6 Or screen=12 Or (screen=10 And negSetting=0)) And cyc=6
    RotateEntity FindChild(p(cyc),"CapA"),20,20,0 ;meeting correction
   EndIf
   PositionEntity FindChild(p(cyc),"CapA"),0.25,10,1.25
  EndIf
  If charHat(char)=7 Or charHat(char)=10 ;reversed positions
   ScaleEntity FindChild(p(cyc),"CapA"),1.115,1.115,1.2
   RotateEntity FindChild(p(cyc),"CapA"),15,180,0
   PositionEntity FindChild(p(cyc),"CapA"),0,8.75,0.75
  EndIf
 EndIf
 ;helmet
 If charHat(char)=11
  ShowEntity FindChild(p(cyc),"Helmet")
  EntityColor FindChild(p(cyc),"Helmet"),charHatR(char),charHatG(char),charHatB(char)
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
  EntityColor FindChild(p(cyc),"Specs"),charSpecsR(char),charSpecsG(char),charSpecsB(char)
  ;glasses
  If charSpecs(char)=1 
   EntityColor FindChild(p(cyc),"LensA"),255,255,255 : EntityAlpha FindChild(p(cyc),"LensA"),0.35
   EntityColor FindChild(p(cyc),"LensB"),255,255,255 : EntityAlpha FindChild(p(cyc),"LensB"),0.35
  EndIf
  ;lightly tinted glasses
  If charSpecs(char)=2 
   EntityColor FindChild(p(cyc),"LensA"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(cyc),"LensA"),0.35
   EntityColor FindChild(p(cyc),"LensB"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(cyc),"LensB"),0.35
  EndIf
  ;heavily tinted glasses
  If charSpecs(char)=3 
   EntityColor FindChild(p(cyc),"Specs"),15,15,15
   EntityColor FindChild(p(cyc),"LensA"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(cyc),"LensA"),0.75
   EntityColor FindChild(p(cyc),"LensB"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(cyc),"LensB"),0.75
  EndIf
  ;solid glasses
  If charSpecs(char)=4 
   EntityColor FindChild(p(cyc),"LensA"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(cyc),"LensA"),1
   EntityColor FindChild(p(cyc),"LensB"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(cyc),"LensB"),1
  EndIf
  ;shades
  If charSpecs(char)=5 
   EntityColor FindChild(p(cyc),"LensA"),0,0,0 : EntityAlpha FindChild(p(cyc),"LensA"),0.9
   EntityColor FindChild(p(cyc),"LensB"),0,0,0 : EntityAlpha FindChild(p(cyc),"LensB"),0.9
  EndIf
 EndIf
End Function

;APPLY PROPS
Function ApplyProps(cyc,char)
 ;hide by default
 HideEntity FindChild(p(cyc),"Pistol")
 HideEntity FindChild(p(cyc),"Rifle")
 HideEntity FindChild(p(cyc),"Knife") 
 HideEntity FindChild(p(cyc),"Sword")
 HideEntity FindChild(p(cyc),"Laser") : HideEntity FindChild(p(cyc),"Handle")
 HideEntity FindChild(p(cyc),"Cue") 
 HideEntity FindChild(p(cyc),"Bat") 
 HideEntity FindChild(p(cyc),"Bottle")
 HideEntity FindChild(p(cyc),"Mic")
 HideEntity FindChild(p(cyc),"Cigar")
 HideEntity FindChild(p(cyc),"Case")
 HideEntity FindChild(p(cyc),"L_Glove") 
 HideEntity FindChild(p(cyc),"R_Glove") 
 ;restore fingers
 If screen=21
  ShowEntity FindChild(p(cyc),"L_Thumb01") : ShowEntity FindChild(p(cyc),"L_Thumb02")
  ShowEntity FindChild(p(cyc),"R_Thumb01") : ShowEntity FindChild(p(cyc),"R_Thumb02")
  For count=1 To 8
   ShowEntity FindChild(p(cyc),"L_Finger0"+count) 
   ShowEntity FindChild(p(cyc),"R_Finger0"+count) 
  Next
 EndIf
 ;show choices
 If game=1 And gamResource(slot,2)=0 Then charProp(char)=0
 If screen=<21 Or charProp(char)=11 Or (screen=24 And negTopic=7)
  If charProp(char)=1
   ShowEntity FindChild(p(cyc),"Pistol")
   EntityTexture FindChild(p(cyc),"Pistol"),tPistolSilver
   EntityShininess FindChild(p(cyc),"Pistol"),1.0
  EndIf
  If charProp(char)=2 
   ShowEntity FindChild(p(cyc),"Pistol")
   EntityTexture FindChild(p(cyc),"Pistol"),tPistolBlack
  EndIf
  If charProp(char)=3 Then ShowEntity FindChild(p(cyc),"Rifle")
  If charProp(char)=4
   ShowEntity FindChild(p(cyc),"Knife")
   EntityShininess FindChild(p(cyc),"Knife"),1.0
  EndIf
  If charProp(char)=5
   ShowEntity FindChild(p(cyc),"Sword")
   EntityShininess FindChild(p(cyc),"Sword"),1.0
  EndIf
  If charProp(char)=6
   ShowEntity FindChild(p(cyc),"Handle")
   ShowEntity FindChild(p(cyc),"Laser")
   EntityAlpha FindChild(p(cyc),"Laser"),0.85
   EntityShininess FindChild(p(cyc),"Laser"),1.0
   EntityFX FindChild(p(cyc),"Laser"),9
  EndIf
  If charProp(char)=7 Then ShowEntity FindChild(p(cyc),"Cue")
  If charProp(char)=8 Then ShowEntity FindChild(p(cyc),"Bat")
  If charProp(char)=9
   ShowEntity FindChild(p(cyc),"Bottle")
   EntityAlpha FindChild(p(cyc),"Bottle"),0.9
   EntityShininess FindChild(p(cyc),"Bottle"),1.0
  EndIf
  If charProp(char)=10 Then ShowEntity FindChild(p(cyc),"Mic")
  If charProp(char)=11 Then ShowEntity FindChild(p(cyc),"Cigar")
  If charProp(char)=12 Then ShowEntity FindChild(p(cyc),"Case")
  If charProp(char)=13
   ShowEntity FindChild(p(cyc),"L_Glove") : ShowEntity FindChild(p(cyc),"R_Glove") 
   HideEntity FindChild(p(cyc),"L_Thumb01") : HideEntity FindChild(p(cyc),"L_Thumb02")
   HideEntity FindChild(p(cyc),"R_Thumb01") : HideEntity FindChild(p(cyc),"R_Thumb02")
   For count=1 To 8
    HideEntity FindChild(p(cyc),"L_Finger0"+count) 
    HideEntity FindChild(p(cyc),"R_Finger0"+count) 
   Next
  EndIf
 EndIf
End Function

;APPLY MAKE-UP
Function ApplyMakeUp(cyc,char)
 ;deactivate?
 If game=1 And gamResource(slot,1)=0 Then charMakeUp(char)=0
 ;facial scarring
 If charMakeUp(char)=>5 Then scar=charMakeUp(char)-4 Else scar=charMakeUp(char)
 EntityTexture FindChild(p(cyc),"Head"),tFaceScar(scar),0,5
 ;body scarring
 scar=charMakeUp(char)-4
 If scar<0 Then scar=0
 EntityTexture FindChild(p(cyc),"Throat"),tBodyScar(scar),0,5
 EntityTexture FindChild(p(cyc),"Body"),tBodyScar(scar),0,5
 ;left arm
 EntityTexture FindChild(p(cyc),"L_Bicep"),tBodyScar(scar),0,5
 EntityTexture FindChild(p(cyc),"L_Arm"),tBodyScar(scar),0,5
 EntityTexture FindChild(p(cyc),"L_Palm"),tBodyScar(scar),0,5
 For count=1 To 2
  EntityTexture FindChild(p(cyc),"L_Thumb0"+count),tBodyScar(scar),0,5
 Next
 For count=1 To 8
  EntityTexture FindChild(p(cyc),"L_Finger0"+count),tBodyScar(scar),0,5
 Next
 ;right arm
 EntityTexture FindChild(p(cyc),"R_Bicep"),tBodyScar(scar),0,5
 EntityTexture FindChild(p(cyc),"R_Arm"),tBodyScar(scar),0,5
 EntityTexture FindChild(p(cyc),"R_Palm"),tBodyScar(scar),0,5
 For count=1 To 2
  EntityTexture FindChild(p(cyc),"R_Thumb0"+count),tBodyScar(scar),0,5
 Next
 For count=1 To 8
  EntityTexture FindChild(p(cyc),"R_Finger0"+count),tBodyScar(scar),0,5
 Next
 ;legs
 EntityTexture FindChild(p(cyc),"Hips"),tBodyScar(scar),0,5
 EntityTexture FindChild(p(cyc),"L_Thigh"),tBodyScar(scar),0,5
 EntityTexture FindChild(p(cyc),"L_Leg"),tBodyScar(scar),0,5
 EntityTexture FindChild(p(cyc),"L_Foot"),tBodyScar(scar),0,5
 EntityTexture FindChild(p(cyc),"R_Thigh"),tBodyScar(scar),0,5
 EntityTexture FindChild(p(cyc),"R_Leg"),tBodyScar(scar),0,5
 EntityTexture FindChild(p(cyc),"R_Foot"),tBodyScar(scar),0,5
End Function

;--------------------------------------------------------------
;////////////////// RELATED FUNCTIONS /////////////////////////
;--------------------------------------------------------------

;DETERMINE GENDER
Function GetGender(char) ;0=male, 1=female
 value=0
 If charModel(char)=>13 Then value=1
 Return value
End Function

;DETERMINE RACE
Function GetRace(char) ;0=white, 1=black
 value=0
 If charFace(char)=>61 And charFace(char)=<80 Then value=1
 Return value
End Function

;DETERMINE MODEL TYPE
Function ModelType(char)
 value=0
 If charModel(char)=1 Then value=1 ;slim
 If charModel(char)=2 Then value=1 ;slim
 If charModel(char)=3 Then value=1 ;slim
 If charModel(char)=4 Then value=2 ;jaw
 If charModel(char)=5 Then value=2 ;jaw
 If charModel(char)=6 Then value=3 ;cheeks
 If charModel(char)=7 Then value=3 ;cheeks
 If charModel(char)=8 Then value=4 ;muscular
 If charModel(char)=9 Then value=4 ;musclar
 If charModel(char)=10 Then value=5 ;chubby
 If charModel(char)=11 Then value=6 ;fat 
 If charModel(char)=12 Then value=7 ;obese  
 If charModel(char)=13 Then value=8 ;female (slim)
 If charModel(char)=14 Then value=8 ;female (slim)
 If charModel(char)=15 Then value=8 ;female (slim)
 If charModel(char)=16 Then value=9 ;female (fat)
 Return value
End Function