;//////////////////////////////////////////////////////////////////////////////
;---------------------------- POPSCENE: EDITOR --------------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////// 2. EDITOR ///////////////////////////////
Function Create()
;loading
ChannelPitch chSong,42000
Loader("Please Wait","Loading character...")
;ENTITIES
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
PositionEntity cam,0,22,-36
RotateEntity cam,4,0,0
CameraClsMode cam,0,1
MoveMouse 400,600
;load existing costume
If saver=<no_chars Then CopyChar(saver,0)
If saver=no_chars+1 Then CopyChar(1,0)
charBand(0)=charBand(saver)
oldBand=charBand(saver)
charLabel(0)=label
CheckLimits(0)
;model
InitModel()
;light
light=CreateLight(1)
PositionEntity light,0,10,-30
AmbientLight 100,100,100
;thumbnail
pic=CreateSprite()
ScaleSprite pic,5,5
PositionEntity pic,22.9,27,0
;access blocks
blockData=0 : blockImage=0 : blockCostume=0
blockDemean=0 : blockRole=0
If game=1 And screenAgenda<>5 
 blockData=1 : blockImage=1
 If charVariable(gamStar(slot))=4 Then blockCostume=1
 If charVariable(saver)=6 Then blockRole=1
 If charVariable(saver)=7 Then blockDemean=1
EndIf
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
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
	gotim=gotim+1
	If gotim>20 
	 ;quit
	 If KeyDown(1) And keytim=0 Then go=-1
	 ;browse pages
	 If MouseDown(1) And foc<>99 And MouseX()>540
	  If page=1 And foc=15 And keytim=0 Then page=2 : foc=11 : PlaySound sMenuGo : gotim=0 : keytim=6
	  If page=2 And foc=11 And keytim=0 Then page=1 : foc=15 : PlaySound sMenuGo : gotim=0 : keytim=6
	  ;save & exit
	  If page=1 And foc=16 And keytim=0 Then go=1
	  If page=2 And foc=12 And keytim=0 Then go=1
	 EndIf
	 ;proceed to surgery
	 If MouseDown(1) And game=1 And page=2 And foc=0 And blockImage=1 Then go=1
	EndIf
	
    ;prepare to examine model
	If oldfoc=99 And page=1 Then foc=15
	If oldfoc=99 And page=2 Then foc=11 
	If MouseX()>270 And MouseX()<530 And MouseDown(1) Then foc=99
	If MouseDown(1) And oldfoc=99 Then foc=99 
 	
    ;///////////////////////////// PAGE 1 - STATISTICS ////////////////////////
	If keytim=0 And page=1 And foc>1 And foc<>18 And foc<99
	 ;search left
	 If MouseDown(2) 
	  PlaySound sMenuBrowse : keytim=3
	  If foc=2 And blockData=0 Then charAge(0)=charAge(0)-1
	  If foc=3 And blockData=0 And screenAgenda<>5 Then charPop(0)=charPop(0)-1
      If foc=4 And blockData=0 And screenAgenda<>5 Then charRep(0)=charRep(0)-1
      If foc=5 And blockData=0 And screenAgenda<>5 Then charAtt(0)=charAtt(0)-1
	  If foc=6 And blockData=0 And screenAgenda<>5 Then charHap(0)=charHap(0)-1
	  If foc=7 And blockData=0 And screenAgenda<>5 Then charPro(0)=charPro(0)-1
      If foc=8 And blockData=0 And screenAgenda<>5 Then charWri(0)=charWri(0)-1
      If foc=9 And blockData=0 And screenAgenda<>5 Then charPer(0)=charPer(0)-1
	  If foc=10 And blockData=0 And screenAgenda<>5 Then charTal(0)=charTal(0)-1 
	  If foc=11 And blockDemean=0 Then charEyes(0)=charEyes(0)-1 : keytim=8
	  If foc=12 And blockData=0 And screenAgenda<>5 Then charFriend(0)=charFriend(0)-1 : keytim=5
	  If foc=13 And blockData=0 And screenAgenda<>5 Then charEnemy(0)=charEnemy(0)-1 : keytim=5
	  If foc=14 And blockRole=0 Then charRole(0)=charRole(0)-1 : keytim=8
	  If foc=17 And blockData=0 And screenAgenda<>5 ;band binding
	   keytim=5
	   Repeat
	    satisfied=1 : charBand(0)=charBand(0)-1 
	    If charBand(0)<0 Then charBand(0)=no_chars
	    If charBand(0)>0 And charBand(charBand(0))<>charBand(0) And charBand(0)<>saver Then satisfied=0
	    If charLabel(charBand(0))<>charLabel(0) Then satisfied=0
	    If charBand(0)>0 And charBand(saver)<>charBand(0) And charBandSize(charBand(0))=>5 Then satisfied=0
	    If CharBusy(charBand(0))=1 Then satisfied=0
	   Until satisfied=1 Or charBand(0)=0
	  EndIf
	 EndIf
	 ;search right
	 If MouseDown(1)
	  PlaySound sMenuBrowse : keytim=3
	  If foc=2 And blockData=0 Then charAge(0)=charAge(0)+1
	  If foc=3 And blockData=0 And screenAgenda<>5 Then charPop(0)=charPop(0)+1
      If foc=4 And blockData=0 And screenAgenda<>5 Then charRep(0)=charRep(0)+1
      If foc=5 And blockData=0 And screenAgenda<>5 Then charAtt(0)=charAtt(0)+1
	  If foc=6 And blockData=0 And screenAgenda<>5 Then charHap(0)=charHap(0)+1
	  If foc=7 And blockData=0 And screenAgenda<>5 Then charPro(0)=charPro(0)+1
      If foc=8 And blockData=0 And screenAgenda<>5 Then charWri(0)=charWri(0)+1
      If foc=9 And blockData=0 And screenAgenda<>5 Then charPer(0)=charPer(0)+1
	  If foc=10 And blockData=0 And screenAgenda<>5 Then charTal(0)=charTal(0)+1 
	  If foc=11 And blockDemean=0 Then charEyes(0)=charEyes(0)+1 : keytim=8
	  If foc=12 And blockData=0 And screenAgenda<>5 Then charFriend(0)=charFriend(0)+1 : keytim=5
	  If foc=13 And blockData=0 And screenAgenda<>5 Then charEnemy(0)=charEnemy(0)+1 : keytim=5
	  If foc=14 And blockRole=0 Then charRole(0)=charRole(0)+1 : keytim=8
	  If foc=17 And blockData=0 And screenAgenda<>5
	   keytim=5
	   Repeat
	    satisfied=1 : charBand(0)=charBand(0)+1 
	    If charBand(0)>no_chars Then charBand(0)=0
	    If charBand(0)>0 And charBand(charBand(0))<>charBand(0) And charBand(0)<>saver Then satisfied=0
	    If charLabel(charBand(0))<>charLabel(0) Then satisfied=0
	    If charBand(0)>0 And charBand(saver)<>charBand(0) And charBandSize(charBand(0))=>5 Then satisfied=0
	    If CharBusy(charBand(0))=1 Then satisfied=0
	   Until satisfied=1 Or charBand(0)=0
	  EndIf
	 EndIf
	 ;randomize
	 If KeyDown(57)
	  PlaySound sMenuBrowse : keytim=3   
	  If foc=2 And blockData=0 Then charAge(0)=Rnd(13,60)
	  If foc=3 And blockData=0 And screenAgenda<>5 Then charPop(0)=Rnd(10,99)
      If foc=4 And blockData=0 And screenAgenda<>5 Then charRep(0)=Rnd(10,99)
      If foc=5 And blockData=0 And screenAgenda<>5 Then charAtt(0)=Rnd(10,99)
	  If foc=6 And blockData=0 And screenAgenda<>5 Then charHap(0)=Rnd(10,99)
	  If foc=7 And blockData=0 And screenAgenda<>5 Then charPro(0)=Rnd(10,99)
      If foc=8 And blockData=0 And screenAgenda<>5 Then charWri(0)=Rnd(10,99)
      If foc=9 And blockData=0 And screenAgenda<>5 Then charPer(0)=Rnd(10,99)
	  If foc=10 And blockData=0 And screenAgenda<>5 Then charTal(0)=Rnd(10,99)
	  If foc=11 And blockDemean=0 Then charEyes(0)=Rnd(0,2) : keytim=8
	  If foc=12 And blockData=0 And screenAgenda<>5 Then charFriend(0)=Rnd(1,no_chars) : keytim=5
	  If foc=13 And blockData=0 And screenAgenda<>5 Then charEnemy(0)=Rnd(1,no_chars) : keytim=5
	  If foc=14 And blockRole=0 Then charRole(0)=Rnd(0,4) : keytim=8
	  If foc=17 And blockData=0 And screenAgenda<>5
	   keytim=5
	   Repeat
	    satisfied=1 : charBand(0)=Rnd(0,no_chars)
	    If charBand(0)>0 And charBand(charBand(0))<>charBand(0) And charBand(0)<>saver Then satisfied=0
	    If charLabel(charBand(0))<>charLabel(0) Then satisfied=0
	    If charBand(0)>0 And charBand(saver)<>charBand(0) And charBandSize(charBand(0))=>5 Then satisfied=0
	    If CharBusy(charBand(0))=1 Then satisfied=0
	   Until satisfied=1 Or charBand(0)=0
	  EndIf
	 EndIf
	 ;revert
	 If KeyDown(14)
	  PlaySound sMenuSelect : keytim=3
	  If foc=2 And blockData=0 Then charAge(0)=21
	  If foc=3 And blockData=0 And screenAgenda<>5 Then charPop(0)=50
      If foc=4 And blockData=0 And screenAgenda<>5 Then charRep(0)=50
      If foc=5 And blockData=0 And screenAgenda<>5 Then charAtt(0)=50
	  If foc=6 And blockData=0 And screenAgenda<>5 Then charHap(0)=50
	  If foc=7 And blockData=0 And screenAgenda<>5 Then charPro(0)=50
      If foc=8 And blockData=0 And screenAgenda<>5 Then charWri(0)=50
      If foc=9 And blockData=0 And screenAgenda<>5 Then charPer(0)=50
	  If foc=10 And blockData=0 And screenAgenda<>5 Then charTal(0)=50
	  If foc=11 And blockDemean=0 Then charEyes(0)=0
	  If foc=12 And blockData=0 And screenAgenda<>5 Then charFriend(0)=0
	  If foc=13 And blockData=0 And screenAgenda<>5 Then charEnemy(0)=0
	  If foc=14 And blockRole=0 Then charRole(0)=0
	  If foc=17 And blockData=0 And screenAgenda<>5 Then charBand(0)=0
	 EndIf
	 ;recipricate friendship
	 If KeyDown(15) And foc=12 And charFriend(0)>0 And blockData=0
	  keytim=10 : PlaySound sSwitch
	  charFriend(charFriend(0))=saver
	 EndIf
	 ;recipricate enemy
	 If KeyDown(15) And foc=13 And charEnemy(0)>0 And blockData=0
	  keytim=10 : PlaySound sSwitch
	  charEnemy(charEnemy(0))=saver
	 EndIf 
	EndIf
	;;///////////////////////// PAGES 2 - COSTUME ///////////////////////////////////////
	If keytim=0 And page=2 And foc<99
	 ;height
	 If foc=1 And blockImage=0
	  If KeyDown(57) Then charHeight(0)=Rnd(1,35) : keytim=5 : PlaySound sMenuBrowse
	  If MouseDown(2) Then charHeight(0)=charHeight(0)-1 : keytim=3 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charHeight(0)=charHeight(0)+1 : keytim=3 : PlaySound sMenuBrowse 
	  If KeyDown(14) Then charHeight(0)=12 : PlaySound sMenuBack : keytim=10
	 EndIf
	 ;BODY
	 If foc=2
	  If KeyDown(57) ;randomize
	   keytim=6 : PlaySound sMenuBrowse
	   Repeat 
	    charModel(0)=Rnd(1,no_models)
	   Until ModelType(0)=ModelType(saver) Or blockImage=0
	  EndIf
	  If MouseDown(2) ;search left
	   keytim=6 : PlaySound sMenuBrowse
	   Repeat 
	    charModel(0)=charModel(0)-1
	    If charModel(0)<1 Then charModel(0)=no_models
	   Until ModelType(0)=ModelType(saver) Or blockImage=0
	  EndIf
	  If MouseDown(1) ;search right
	   keytim=6 : PlaySound sMenuBrowse
	   Repeat 
	    charModel(0)=charModel(0)+1
	    If charModel(0)>no_models Then charModel(0)=1
	   Until ModelType(0)=ModelType(saver) Or blockImage=0
	  EndIf
	  If KeyDown(28) ;refresh model
	   keytim=10 : PlaySound sMenuGo
	   Loader("Please Wait","Reconstructing "+charName$(0))
	   FreeEntity p(0)
	   InitModel()
	  EndIf 
	 EndIf
	 ;hairstyle
	 If foc=3
	  If KeyDown(57) Then charHairStyle(0)=Rnd(0,no_hstyles) : keytim=5 : PlaySound sMenuBrowse
	  If MouseDown(2) Then charHairStyle(0)=charHairStyle(0)-1 : keytim=6 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charHairStyle(0)=charHairStyle(0)+1 : keytim=6 : PlaySound sMenuBrowse 
	  If KeyDown(14) Then charHairStyle(0)=3 : PlaySound sMenuBack : keytim=10
	 EndIf
	 ;headwear
	 If foc=4
	  If MouseDown(2) Then charHat(0)=charHat(0)-1 : keytim=6 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charHat(0)=charHat(0)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charHat(0)=Rnd(0,no_hats) : keytim=6 : PlaySound sMenuBrowse	  
	  ManipulateColour(charHatR(0),charHatG(0),charHatB(0))
	  charHatR(0)=manipR : charHatG(0)=manipG : charHatB(0)=manipB   
	 EndIf
	 ;eyewear
	 If foc=5
	  If MouseDown(2) Then charSpecs(0)=charSpecs(0)-1 : keytim=6 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charSpecs(0)=charSpecs(0)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charSpecs(0)=Rnd(0,no_specs) : keytim=6 : PlaySound sMenuBrowse 
	  ManipulateColour(charSpecsR(0),charSpecsG(0),charSpecsB(0))
	  charSpecsR(0)=manipR : charSpecsG(0)=manipG : charSpecsB(0)=manipB     
	 EndIf
	 ;hair
	 If foc=6
	  If MouseDown(2) Then charHair(0)=charHair(0)-1 : keytim=6 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charHair(0)=charHair(0)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charHair(0)=Rnd(1,no_hairs) : keytim=6 : PlaySound sMenuBrowse 
	  ManipulateColour(charHairR(0),charHairG(0),charHairB(0))
	  charHairR(0)=manipR : charHairG(0)=manipG : charHairB(0)=manipB     
	 EndIf
	 ;face 
	 If foc=7 And blockImage=0
	  If MouseDown(2) Then charFace(0)=charFace(0)-1 : keytim=5 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charFace(0)=charFace(0)+1 : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charFace(0)=Rnd(1,no_faces) : keytim=6 : PlaySound sMenuBrowse 
	  ManipulateColour(charFaceR(0),charFaceG(0),charFaceB(0))
	  charFaceR(0)=manipR : charFaceG(0)=manipG : charFaceB(0)=manipB     
	 EndIf
	 ;body
	 If foc=8 And blockCostume=0
	  If MouseDown(2) Then charBody(0)=charBody(0)-1 : keytim=5 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charBody(0)=charBody(0)+1 : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charBody(0)=Rnd(1,no_bodies) : keytim=6 : PlaySound sMenuBrowse 
	  ManipulateColour(charBodyR(0),charBodyG(0),charBodyB(0))
	  charBodyR(0)=manipR : charBodyG(0)=manipG : charBodyB(0)=manipB     
	 EndIf
	 ;arms
	 If foc=9 And blockCostume=0
	  If MouseDown(2) Then charArms(0)=charArms(0)-1 : keytim=5 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charArms(0)=charArms(0)+1 : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charArms(0)=Rnd(1,no_arms) : keytim=6 : PlaySound sMenuBrowse 
	  ManipulateColour(charArmsR(0),charArmsG(0),charArmsB(0))
	  charArmsR(0)=manipR : charArmsG(0)=manipG : charArmsB(0)=manipB     
	 EndIf
	 ;legs
	 If foc=10 And blockCostume=0
	  If MouseDown(2) Then charLegs(0)=charLegs(0)-1 : keytim=5 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charLegs(0)=charLegs(0)+1 : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charLegs(0)=Rnd(1,no_legs) : keytim=6 : PlaySound sMenuBrowse 
	  ManipulateColour(charLegsR(0),charLegsG(0),charLegsB(0))
	  charLegsR(0)=manipR : charLegsG(0)=manipG : charLegsB(0)=manipB     
	 EndIf	
	 ;guitar
	 If foc=13
	  If MouseDown(2) Then charGuitar(0)=charGuitar(0)-1 : keytim=6 : PlaySound sMenuBrowse
	  If MouseDown(1) Then charGuitar(0)=charGuitar(0)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Then charGuitar(0)=Rnd(1,no_guitars) : keytim=6 : PlaySound sMenuBrowse   
	 EndIf	  
	EndIf
	
	;CHECK LIMITS
	CheckLimits(0)
	;career initiation
	If game=1 And screenAgenda=5
	 charPop(0)=50 : charRep(0)=60
	 charAtt(0)=80 : charHap(0)=60  
	 ;charFriend(0)=0 : charEnemy(0)=0
	 charBand(0)=saver
	EndIf
	
	;ALTER ANIMATION
	pState(0)=charRole(0)*10
	If pState(0)<>pOldState(0)
	 Animate p(0),1,0.1,pSeq(0,pState(0)),5
	 pOldState(0)=pState(0)
	EndIf
	 
	;TURN MODEL
	If foc=99 Then TurnEntity p(0),0,MouseXSpeed()+360,0 Else RotateEntity p(0),0,130+(MouseX()/8),0
	If KeyDown(51) Then TurnEntity p(0),0,-3,0
	If KeyDown(52) Then TurnEntity p(0),0,3,0
	;scale model
	scaler#=charHeight(0)*0.0025
	ScaleEntity p(0),0.37+scaler#,0.37+scaler#,0.37+scaler#
	
	;TEXTURE MODEL
	ApplyCostume(0,0)
	;face/heel
	EntityTexture FindChild(p(0),"Head"),tEyes(charEyes(0)),0,5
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
	 If foc=13 Then tex=tGuitar(charGuitar(0))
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
 If go<>1 Then TileImage gTile : DrawImage gLabel(label),400,55
 RenderWorld 1

 ;DISPLAYS
 If go<>1 ;---->>>>> GO LOOP!!!
  SetFont font(1)
  warning$="" : warnX=0 : warnY=0
  ;////////// STATS DISPLAY //////////////////
  If page=1
   x=80 : y=205
   DrawBox(1,x+62,y-40,1,0)
   DrawOption(1,x+62,y-40,charName$(0),"",0)
   ;options
   DrawBox(2,x,y,0,125)
   DrawOption(2,x,y,"Age",charAge(0),125)
   DrawBox(3,x,y+40,0,125)
   DrawOption(3,x,y+40,"Popularity",charPop(0),125)
   DrawBox(4,x,y+70,0,125)
   DrawOption(4,x,y+70,"Reputation",charRep(0),125)
   DrawBox(5,x,y+100,0,125)
   DrawOption(5,x,y+100,"Attitude",charAtt(0),125)
   DrawBox(6,x,y+130,0,125)
   DrawOption(6,x,y+130,"Happiness",charHap(0),125)
   DrawBox(7,x,y+165,0,125)
   DrawOption(7,x,y+165,"Production",charPro(0),125)
   DrawBox(8,x,y+195,0,125)
   DrawOption(8,x,y+195,"Writing",charWri(0),125)
   DrawBox(9,x,y+225,0,125)
   DrawOption(9,x,y+225,"Performance",charPer(0),125)
   DrawBox(10,x,y+255,0,125)
   DrawOption(10,x,y+255,"Talent",charTal(0),125)
   ;--------------
   x=600 : y=205
   ;band preview
   If (foc=17 Or foc=18) And charBand(0)>0 Then DrawBand(charBand(0),662,120)
   ;right options
   If charBand(0)>0 And charBand(0)=saver
    DrawBox(18,x+62,y-40,1,0)
    DrawOption(18,x+62,y-40,charBandName$(charBand(0)),"",0)
   EndIf
   DrawBox(17,x,y,0,125)
   DrawOption(17,x,y,"Band",charBandName$(charBand(0)),125)
   DrawBox(11,x,y+40,0,125)
   DrawOption(11,x,y+40,"Demeanour",textEyes$(charEyes(0)),125)
   DrawBox(12,x,y+75,0,125)
   If charFriend(0)=0 Then DrawOption(12,x,y+75,"Friend","None",125)
   If charFriend(0)>0 Then DrawOption(12,x,y+75,"Friend",charName$(charFriend(0)),125)
   DrawBox(13,x,y+105,0,125)
   If charEnemy(0)=0 Then DrawOption(13,x,y+105,"Enemy","None",125)
   If charEnemy(0)>0 Then DrawOption(13,x,y+105,"Enemy",charName$(charEnemy(0)),125)
   DrawBox(14,x,y+140,0,125)
   DrawOption(14,x,y+140,"Role",textRole$(charRole(0)),125)
   DrawBox(15,x+62,420,1,0)
   DrawOption(15,x+62,420,">>> APPEARANCE >>>","",0)
   DrawBox(16,x+62,455,1,0)
   DrawOption(16,x+62,455,"<<< SAVE & EXIT <<<","",0)
   ;relationship previews
   If foc=12 And charFriend(0)>0 Then DrawImage charPhoto(charFriend(0)),x-60,y+70
   If foc=13 And charEnemy(0)>0 Then DrawImage charPhoto(charEnemy(0)),x-60,y+100
   ;enter name
   If MouseDown(1) And keytim=0 And gotim>10 And foc=1
    keytim=10 : FlushKeys()
    DrawImage gMenuBox(1),142,165 : Flip
    Locate 62,157 : Color 0,0,180
    oldTitle$=charName$(0)
    charName$(0)=Left$(Input$(""),20) 
    If charName$(0)="" Then charName$(0)=oldTitle$
    If charBand(0)<>saver Then charBandName$(saver)=charName$(0)+"'s Band"
   EndIf
   ;enter band name
   If MouseDown(1) And keytim=0 And gotim>10 And foc=18
    keytim=10 : FlushKeys()
    DrawImage gMenuBox(1),662,165 : Flip
    Locate 582,157 : Color 0,0,180
    oldTitle$=charBandName$(saver)
    charBandName$(saver)=Left$(Input$(""),20) 
    If charBandName$(saver)="" Then charBandName$(saver)=oldTitle$
   EndIf
   ;warnings & advice
   If warnY=0
    If foc=12 And charFriend(0)>0 Then Outline("(Press TAB to reciprocate)",x+62,y+84,0,0,0,155,250,150)
    If foc=13 And charEnemy(0)>0 Then Outline("(Press TAB to reciprocate)",x+62,y+114,0,0,0,155,250,150)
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
   Color Int(colR$),0,0 : Text x-40,y,colR$,1,1
   Color 0,Int(colG$),0 : Text x,y,colG$,1,1
   Color 0,0,Int(colB$) : Text x+40,y,colB$,1,1
   ;options
   x=80 : y=175
   If game=1 And blockImage=1
    y=190
    DrawBox(0,x+62,y-35,1,0)
    DrawOption(0,x+62,y-35,">>> PLASTIC SURGERY >>>","",0)
   EndIf
   DrawBox(1,x,y,0,125)
   DrawOption(1,x,y,"Height",GetHeight$(charHeight(0)),125) 
   DrawBox(2,x,y+30,0,125)
   DrawOption(2,x,y+30,"Build",textBuild$(charModel(0)),125)
   If foc=2 And warnY=0 Then Outline("(Press ENTER to apply)",x+62,y+43,0,0,0,155,250,150)
   DrawBox(3,x,y+65,0,125)
   DrawOption(3,x,y+65,"Hairstyle",textHair$(charHairStyle(0)),125)
   DrawBox(4,x,y+95,0,125)
   DrawOption(4,x,y+95,"Headwear",textHat$(charHat(0)),125)
   DrawBox(5,x,y+125,0,125)
   DrawOption(5,x,y+125,"Eyewear",textSpecs$(charSpecs(0)),125)
   ;---------------
   DrawBox(6,x,y+165,0,125)
   DrawOption(6,x,y+165,"Hair",charHair(0),125)
   DrawBox(7,x,y+195,0,125)
   DrawOption(7,x,y+195,"Face",charFace(0),125)
   DrawBox(8,x,y+225,0,125)
   DrawOption(8,x,y+225,"Body",charBody(0),125)
   DrawBox(9,x,y+255,0,125)
   DrawOption(9,x,y+255,"Arms",charArms(0),125)
   DrawBox(10,x,y+285,0,125)
   DrawOption(10,x,y+285,"Legs",charLegs(0),125)
   ;----------------
   If charRole(0)=3
    DrawBox(13,600,365,0,125)
    DrawOption(13,600,365,"Guitar",charGuitar(0),125)
   EndIf
   DrawBox(11,662,420,1,0)
   DrawOption(11,662,420,">>> PROFILE >>>","",0)
   DrawBox(12,662,455,1,0)
   DrawOption(12,662,455,"<<< SAVE & EXIT <<<","",0)
   ;warnings
   If warnX>0 And warnY>0 Then Outline(warning$,warnX,warnY,0,0,0,200,100,100)
   ;hat diagnostics
   ;Outline("HatX#: "+hatX#,100,30,0,0,0,255,255,255)
   ;Outline("HatY#: "+hatY#,100,45,0,0,0,255,255,255)
   ;Outline("HatZ#: "+hatZ#,100,60,0,0,0,255,255,255)
  EndIf
  ;inst
  SetFont font(1)
  Outline("LEFT CLICK=Browse Forwards, RIGHT CLICK=Browse Backwards, SPACE=Randomize, BACKSPACE=Revert",400,580,130,130,130,255,255,255)
  If foc<>99 And MouseX()>300 And MouseX()<500 And MouseY()<540 Then Outline("(CLICK TO EXAMINE)",400,555,0,0,0,155,250,150)
  ;cursor
  If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
  DrawImage gCursor,MouseX()+10,MouseY()+9
 EndIf ;--->>> if GO allows!!!

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
FreeEntity p(0)
FreeEntity light
FreeEntity cam
FreeEntity pic
;proceed to SAVE
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
If go=1
 Loader("Please Wait","Saving "+charName$(0))
 ;take photo
 If foc>0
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
 charBand(saver)=charBand(0)
 charLabel(saver)=label
 If game=0 Then ResetOldValues(saver)
 ;reconstruct band?
 If oldBand=saver And charBand(saver)<>oldBand Then ReconstructBand(oldBand) 
 ;start career
 If game=1 And screenAgenda=5 Then InitCareer()
 ;increment roster
 If saver=no_chars+1
  no_chars=no_chars+1
  If no_chars>charLimit Then no_chars=charLimit
  labSize(label)=labSize(label)+1
  labRoster(label,labSize(label))=saver
  SaveWorld()
 EndIf
 ;update roster
 If foc>0 Then SaveChars()
EndIf
;proceed
screen=3
If game=1 
 screen=5
 If go=-1 And screenAgenda=5 Then screen=16 ;career cancel
 If go=1 And screenAgenda=5 Then screen=8 ;career begin
 If go=1 And page=2 And foc=0 Then screen=19 ;surgery 
EndIf
End Function 

;INITIALISE CREATION MODEL
Function InitModel()
 ;sequences
 p(0)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(0))+".3ds")
 pSeq(0,100)=LoadAnimSeq(p(0),"Models/Sequences/Standard.3ds")
 pSeq(0,101)=LoadAnimSeq(p(0),"Models/Sequences/Guitarist.3ds")
 pSeq(0,0)=ExtractAnimSeq(p(0),450,480,pSeq(0,100))
 pSeq(0,10)=ExtractAnimSeq(p(0),110,140,pSeq(0,100))
 pSeq(0,20)=ExtractAnimSeq(p(0),410,440,pSeq(0,100))
 pSeq(0,30)=ExtractAnimSeq(p(0),0,30,pSeq(0,101))
 pSeq(0,40)=ExtractAnimSeq(p(0),0,30,pSeq(0,100))
 pSeq(0,50)=ExtractAnimSeq(p(0),0,30,pSeq(0,100))
 pSeq(0,60)=ExtractAnimSeq(p(0),0,30,pSeq(0,100))
 Animate p(0),1,0.1,pSeq(0,30),0
 Animate p(0),1,0.1,pSeq(0,pState(0)),0
 PositionEntity p(0),0,-1,0
 pOldState(0)=-1
End Function

;CALCULATE HEIGHT IN FEET & INCHES
Function GetHeight$(value)
 feet=value/12
 inches=value-(feet*12)
 ft$=(feet+5)+"'"
 in$=inches+"''"
 figure$=ft$+in$
 Return figure$
End Function

;GET RACE
Function GetRace(char) ;0=white, 1=black
 value=0
 If charFace(char)=>53 And charFace(char)=<70 Then value=1
 Return value
End Function

;DETERMINE MODEL TYPE
Function ModelType(char)
 value=0
 If charModel(char)=1 Then value=1 ;slim
 If charModel(char)=2 Then value=1 ;slim
 If charModel(char)=3 Then value=3 ;baggy
 If charModel(char)=4 Then value=3 ;baggy
 If charModel(char)=5 Then value=5 ;jaw
 If charModel(char)=6 Then value=6 ;cheeks
 If charModel(char)=7 Then value=7 ;chunky
 If charModel(char)=8 Then value=8 ;fat
 If charModel(char)=9 Then value=9 ;female
 If charModel(char)=10 Then value=9 ;female
 If charModel(char)=11 Then value=9 ;female
 If charModel(char)=12 Then value=12 ;chubby female
 Return value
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

;////////////// APPLY COSTUME CHOICES ///////////////////////////////////
Function ApplyCostume(cyc,char)
 ;------------- CLOTHING -------------------
 ;hair
 tex=tHair(charHair(char))
 texR=charHairR(char) : texG=charHairG(char) : texB=charHairB(char)
 EntityColor FindChild(p(cyc),"Hair_Short"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"Hair_Short"),tex,0,1
 EntityColor FindChild(p(cyc),"Hair_Long"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"Hair_Long"),tex,0,1
 ;face
 tex=tFace(charFace(char))
 texR=charFaceR(char) : texG=charFaceG(char) : texB=charFaceB(char)
 EntityColor FindChild(p(cyc),"Head"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"Head"),tex,0,1
 EntityColor FindChild(p(cyc),"Neck"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"Neck"),tex,0,1
 ;wrinkles
 If charAge(char)<40 And screen=2 Then EntityTexture FindChild(p(cyc),"Head"),tWrinkles(0),0,6
 If charAge(char)=>40 And charAge(char)<50 Then EntityTexture FindChild(p(cyc),"Head"),tWrinkles(1),0,6
 If charAge(char)=>60 Then EntityTexture FindChild(p(cyc),"Head"),tWrinkles(2),0,6
 ;body
 tex=tBody(charBody(char))
 texR=charBodyR(char) : texG=charBodyG(char) : texB=charBodyB(char)
 EntityColor FindChild(p(cyc),"Body"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"Body"),tex,0,1
 ;arms
 tex=tArms(charArms(char))
 texR=charArmsR(char) : texG=charArmsG(char) : texB=charArmsB(char)
 EntityColor FindChild(p(cyc),"L_Bicep"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"L_Bicep"),tex,0,1
 EntityColor FindChild(p(cyc),"L_Arm"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"L_Arm"),tex,0,1
 EntityColor FindChild(p(cyc),"L_Hand"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"L_Hand"),tex,0,1
 EntityColor FindChild(p(cyc),"R_Bicep"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"R_Bicep"),tex,0,1
 EntityColor FindChild(p(cyc),"R_Arm"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"R_Arm"),tex,0,1
 EntityColor FindChild(p(cyc),"R_Hand"),texR,texG,texB
 EntityTexture FindChild(p(cyc),"R_Hand"),tex,0,1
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
 ;----------- HAIR STYLES -------------------
 EntityAlpha FindChild(p(cyc),"Hair_Short"),0 : EntityAlpha FindChild(p(cyc),"Hair_Spike"),0
 EntityAlpha FindChild(p(cyc),"Hair_Quiff"),0 : EntityAlpha FindChild(p(cyc),"Hair_Mop"),0
 EntityAlpha FindChild(p(cyc),"Hair_Afro"),0 : EntityAlpha FindChild(p(cyc),"Hair_Full"),0
 EntityAlpha FindChild(p(cyc),"Hair_Punk"),0 : EntityAlpha FindChild(p(cyc),"Hair_Bald"),0
 EntityAlpha FindChild(p(cyc),"Hair_Thin"),0 : EntityAlpha FindChild(p(cyc),"Hair_Thick"),0
 EntityAlpha FindChild(p(cyc),"Hair_Pony"),0 : EntityAlpha FindChild(p(cyc),"Hair_Long"),0
 If charHairStyle(char)=2 Then hairerA$="Hair_Bald" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=3 Then hairerA$="Hair_Thin" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=4 Then hairerA$="Hair_Short" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=5 Then hairerA$="Hair_Quiff" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=6 Then hairerA$="Hair_Mop" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=7 Then hairerA$="Hair_Thick" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=8 Then hairerA$="Hair_Afro" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=9 Then hairerA$="Hair_Spike" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=10 Then hairerA$="Hair_Punk" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=11 Then hairerA$="Hair_Full" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char)=12 Then hairerA$="Hair_Bald" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=13 Then hairerA$="Hair_Thin" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=14 Then hairerA$="Hair_Short" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=15 Then hairerA$="Hair_Quiff" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=16 Then hairerA$="Hair_Mop" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=17 Then hairerA$="Hair_Thick" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=18 Then hairerA$="Hair_Punk" : hairerB$="Hair_Pony" : showA=1 : showB=1
 If charHairStyle(char)=19 Then hairerA$="Hair_Bald" : hairerB$="Hair_Long" : showA=1 : showB=1
 If charHairStyle(char)=20 Then hairerA$="Hair_Thin" : hairerB$="Hair_Long" : showA=1 : showB=1
 If charHairStyle(char)=21 Then hairerA$="Hair_Short" : hairerB$="Hair_Long" : showA=1 : showB=1
 If charHairStyle(char)=22 Then hairerA$="Hair_Quiff" : hairerB$="Hair_Long" : showA=1 : showB=1
 If charHairStyle(char)=23 Then hairerA$="Hair_Mop" : hairerB$="Hair_Long" : showA=1 : showB=1
 If charHairStyle(char)=24 Then hairerA$="Hair_Thick" : hairerB$="Hair_Long" : showA=1 : showB=1
 If charHairStyle(char)=25 Then hairerA$="Hair_Punk" : hairerB$="Hair_Long" : showA=1 : showB=1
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
 If charHairStyle(char)<>1 And screen=2 Then EntityTexture FindChild(p(cyc),"Head"),tMouth(0),0,2
 If charHairStyle(char)=1 Then EntityTexture FindChild(p(cyc),"Head"),tShaved,0,2
 ;---------------------------- HEADWEAR -------------------------------
 HideEntity FindChild(p(cyc),"Hat")
 HideEntity FindChild(p(cyc),"CapA")
 ;construct hats
 If charHat(char)=>1 And charHat(char)=<4
  ShowEntity FindChild(p(cyc),"Hat")
  If charHat(char)=1 Or charHat(char)=2 Then EntityTexture FindChild(p(cyc),"Hat"),tHatBlack ;black 
  If charHat(char)=3 Or charHat(char)=4 Then EntityTexture FindChild(p(cyc),"Hat"),tHatWhite ;white
  EntityColor FindChild(p(cyc),"Hat"),charHatR(char),charHatG(char),charHatB(char)
  If charHat(char)=1 Or charHat(char)=3 ;normal positions
   RotateEntity FindChild(p(cyc),"Hat"),5,0,0
   PositionEntity FindChild(p(cyc),"Hat"),0,9.25,1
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
 ;manipulator
 ;If keytim=0
  ;If KeyDown(203) Then hatX#=hatX#-0.25 : keytim=1
  ;If KeyDown(205) Then hatX#=hatX#+0.25 : keytim=1
  ;If KeyDown(200) Then hatZ#=hatZ#+0.25 : keytim=1
  ;If KeyDown(208) Then hatZ#=hatZ#-0.25 : keytim=1
  ;If KeyDown(39) Then hatY#=hatY#+0.25 : keytim=1
  ;If KeyDown(53) Then hatY#=hatY#-0.25 : keytim=1
 ;EndIf
 ;PositionEntity FindChild(p(cyc),"Hat"),hatX#,hatY#,hatZ#
 ;---------------------------- EYEWEAR ---------------------------------
 HideEntity FindChild(p(cyc),"Specs")
 HideEntity FindChild(p(cyc),"LensA")
 HideEntity FindChild(p(cyc),"LensB")
 If charSpecs(char)>0
  ShowEntity FindChild(p(cyc),"Specs") : ShowEntity FindChild(p(cyc),"LensA") : ShowEntity FindChild(p(cyc),"LensB")
  EntityShininess FindChild(p(cyc),"LensA"),1 : EntityShininess FindChild(p(cyc),"LensB"),1
  EntityColor FindChild(p(cyc),"Specs"),charSpecsR(char),charSpecsG(char),charSpecsB(char)
  If charSpecs(char)=1 ;glasses
   EntityColor FindChild(p(cyc),"LensA"),255,255,255 : EntityAlpha FindChild(p(cyc),"LensA"),0.35
   EntityColor FindChild(p(cyc),"LensB"),255,255,255 : EntityAlpha FindChild(p(cyc),"LensB"),0.35
  EndIf
  If charSpecs(char)=2 ;lightly tinted glasses
   EntityColor FindChild(p(cyc),"LensA"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(cyc),"LensA"),0.35
   EntityColor FindChild(p(cyc),"LensB"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(cyc),"LensB"),0.35
  EndIf
  If charSpecs(char)=3 ;heavily tinted glasses
   EntityColor FindChild(p(cyc),"Specs"),15,15,15
   EntityColor FindChild(p(cyc),"LensA"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(cyc),"LensA"),0.75
   EntityColor FindChild(p(cyc),"LensB"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(cyc),"LensB"),0.75
  EndIf
  If charSpecs(char)=4 ;solid glasses
   EntityColor FindChild(p(cyc),"LensA"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(cyc),"LensA"),1
   EntityColor FindChild(p(cyc),"LensB"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(cyc),"LensB"),1
  EndIf
  If charSpecs(char)=5 ;shades
   EntityColor FindChild(p(cyc),"LensA"),0,0,0 : EntityAlpha FindChild(p(cyc),"LensA"),0.9
   EntityColor FindChild(p(cyc),"LensB"),0,0,0 : EntityAlpha FindChild(p(cyc),"LensB"),0.9
  EndIf
 EndIf
 ;-------------- EQUIPMENT --------------------
 HideEntity FindChild(p(cyc),"Mic")
 HideEntity FindChild(p(cyc),"Guitar")
 HideEntity FindChild(p(cyc),"L_Stick") : HideEntity FindChild(p(cyc),"R_Stick")
 If (screen=2 Or screen=4) And cyc=<5
  If charRole(char)=1 Then ShowEntity FindChild(p(cyc),"Mic")
  If charRole(char)=3
   ShowEntity FindChild(p(cyc),"Guitar")
   EntityTexture FindChild(p(cyc),"Guitar"),tGuitar(charGuitar(char))
  EndIf
  If charRole(char)=4
   ShowEntity FindChild(p(cyc),"L_Stick")
   ShowEntity FindChild(p(cyc),"R_Stick")
  EndIf
 EndIf
End Function

;////////////////////// LOAD PERFORMERS /////////////////////////////
Function LoadPerformers()
For cyc=1 To no_plays
 If pChar(cyc)>0
  ;guarantee role
  pRole(cyc)=charRole(pChar(cyc))
  If no_available=0 Then pRole(cyc)=6 : no_available=1 ;DJ if nothing else
  ;identify leader
  If pRole(cyc)>0 And gamLeader=0 Then gamLeader=cyc
  ;model & sequences
  Loader("Please Wait","Loading "+charName$(pChar(cyc))+"...")
  p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(pChar(cyc)))+".3ds")
  ;backstage sequences
  If pRole(cyc)=0 
   pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),450,480,pSeq(cyc,100)) ;rest
   pSeq(cyc,10)=ExtractAnimSeq(p(cyc),220,250,pSeq(cyc,100)) ;talk
   pSeq(cyc,20)=ExtractAnimSeq(p(cyc),220,250,pSeq(cyc,100)) ;performance
  EndIf
  ;vocalist sequences
  If pRole(cyc)=1 
   pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;rest
   pSeq(cyc,10)=ExtractAnimSeq(p(cyc),110,140,pSeq(cyc,100)) ;talk
   pSeq(cyc,20)=ExtractAnimSeq(p(cyc),40,100,pSeq(cyc,100)) ;generic performance
   pSeq(cyc,21)=ExtractAnimSeq(p(cyc),545,605,pSeq(cyc,100)) ;rap performance
   pSeq(cyc,22)=ExtractAnimSeq(p(cyc),1115,1175,pSeq(cyc,100)) ;wild performance
   pSeq(cyc,23)=ExtractAnimSeq(p(cyc),685,745,pSeq(cyc,100)) ;ballad performance
   pSeq(cyc,24)=ExtractAnimSeq(p(cyc),755,815,pSeq(cyc,100)) ;sexy performance
  EndIf
  ;dancer sequences
  If pRole(cyc)=2 
   pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),410,440,pSeq(cyc,100)) ;rest
   pSeq(cyc,10)=ExtractAnimSeq(p(cyc),220,250,pSeq(cyc,100)) ;talk
   pSeq(cyc,20)=ExtractAnimSeq(p(cyc),260,320,pSeq(cyc,100)) ;generic performance
   pSeq(cyc,21)=ExtractAnimSeq(p(cyc),895,955,pSeq(cyc,100)) ;rap performance
   pSeq(cyc,22)=ExtractAnimSeq(p(cyc),1045,1105,pSeq(cyc,100)) ;wild performance
   pSeq(cyc,23)=ExtractAnimSeq(p(cyc),965,1035,pSeq(cyc,100)) ;ballad performance
   pSeq(cyc,24)=ExtractAnimSeq(p(cyc),825,885,pSeq(cyc,100)) ;sexy performance
  EndIf
  ;guitarist sequences
  If pRole(cyc)=3 
   pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Models/Sequences/Guitarist.3ds")
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;rest
   pSeq(cyc,10)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;talk
   pSeq(cyc,20)=ExtractAnimSeq(p(cyc),40,100,pSeq(cyc,100)) ;generic performance
   pSeq(cyc,21)=ExtractAnimSeq(p(cyc),110,200,pSeq(cyc,100)) ;rap performance
   pSeq(cyc,22)=ExtractAnimSeq(p(cyc),110,200,pSeq(cyc,100)) ;wild performance
   pSeq(cyc,23)=ExtractAnimSeq(p(cyc),210,280,pSeq(cyc,100)) ;ballad performance
   pSeq(cyc,24)=ExtractAnimSeq(p(cyc),210,280,pSeq(cyc,100)) ;sexy performance
  EndIf
  ;drummer sequences
  If pRole(cyc)=4 
   pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Models/Sequences/Drummer.3ds")
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;rest
   pSeq(cyc,10)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;talk
   pSeq(cyc,20)=ExtractAnimSeq(p(cyc),40,100,pSeq(cyc,100)) ;generic performance
   pSeq(cyc,21)=ExtractAnimSeq(p(cyc),40,100,pSeq(cyc,100)) ;rap performance
   pSeq(cyc,22)=ExtractAnimSeq(p(cyc),180,240,pSeq(cyc,100)) ;wild performance
   pSeq(cyc,23)=ExtractAnimSeq(p(cyc),110,170,pSeq(cyc,100)) ;ballad performance
   pSeq(cyc,24)=ExtractAnimSeq(p(cyc),110,170,pSeq(cyc,100)) ;sexy performance
  EndIf
  ;keyboard sequences
  If pRole(cyc)=5 
   pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Models/Sequences/Keyboardist.3ds")
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;rest
   pSeq(cyc,10)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;talk
   pSeq(cyc,20)=ExtractAnimSeq(p(cyc),40,100,pSeq(cyc,100)) ;generic performance
   pSeq(cyc,21)=ExtractAnimSeq(p(cyc),180,240,pSeq(cyc,100)) ;rap performance
   pSeq(cyc,22)=ExtractAnimSeq(p(cyc),180,240,pSeq(cyc,100)) ;wild performance
   pSeq(cyc,23)=ExtractAnimSeq(p(cyc),110,170,pSeq(cyc,100)) ;ballad performance
   pSeq(cyc,24)=ExtractAnimSeq(p(cyc),110,170,pSeq(cyc,100)) ;sexy performance
  EndIf
  ;DJ sequences
  If pRole(cyc)=6 
   pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Models/Sequences/DJ.3ds")
   pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;rest
   pSeq(cyc,10)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;talk
   pSeq(cyc,20)=ExtractAnimSeq(p(cyc),40,100,pSeq(cyc,100)) ;generic performance
   pSeq(cyc,21)=ExtractAnimSeq(p(cyc),110,170,pSeq(cyc,100)) ;rap performance
   pSeq(cyc,22)=ExtractAnimSeq(p(cyc),40,100,pSeq(cyc,100)) ;wild performance
   pSeq(cyc,23)=ExtractAnimSeq(p(cyc),40,100,pSeq(cyc,100)) ;ballad performance
   pSeq(cyc,24)=ExtractAnimSeq(p(cyc),110,170,pSeq(cyc,100)) ;sexy performance
  EndIf
  ;APPEARANCE
  scaler#=charHeight(pChar(cyc))*0.0025
  ScaleEntity p(cyc),0.37+scaler#,0.37+scaler#,0.37+scaler#
  ApplyCostume(cyc,pChar(cyc))
  EntityTexture FindChild(p(cyc),"Head"),tEyes(charEyes(pChar(cyc))),0,5 
  ;formation
  EntityOrder p(cyc),8
  pY#(cyc)=wStageY# : pA#(cyc)=180
  If gamFormation(slot)=0 ;line up
   If cyc=1 Then pX#(cyc)=wStageX# : pZ#(cyc)=wStageZ#+15
   If cyc=2 Then pX#(cyc)=wStageX#-25 : pZ#(cyc)=wStageZ#+15
   If cyc=3 Then pX#(cyc)=wStageX#+25 : pZ#(cyc)=wStageZ#+15
   If cyc=4 Then pX#(cyc)=wStageX#-50 : pZ#(cyc)=wStageZ#+15
   If cyc=5 Then pX#(cyc)=wStageX#+50 : pZ#(cyc)=wStageZ#+15
  EndIf
  If gamFormation(slot)=1 ;staggered
   If cyc=1 Then pX#(cyc)=wStageX# : pZ#(cyc)=wStageZ#+5
   If cyc=2 Then pX#(cyc)=wStageX#-20 : pZ#(cyc)=wStageZ#+20
   If cyc=3 Then pX#(cyc)=wStageX#+20 : pZ#(cyc)=wStageZ#+20
   If cyc=4 Then pX#(cyc)=wStageX#-40 : pZ#(cyc)=wStageZ#+5
   If cyc=5 Then pX#(cyc)=wStageX#+40 : pZ#(cyc)=wStageZ#+5
  EndIf
  If gamFormation(slot)=2 ;arrow
   If cyc=1 Then pX#(cyc)=wStageX# : pZ#(cyc)=wStageZ#
   If cyc=2 Then pX#(cyc)=wStageX#-20 : pZ#(cyc)=wStageZ#+15
   If cyc=3 Then pX#(cyc)=wStageX#+20 : pZ#(cyc)=wStageZ#+15
   If cyc=4 Then pX#(cyc)=wStageX#-40 : pZ#(cyc)=wStageZ#+30
   If cyc=5 Then pX#(cyc)=wStageX#+40 : pZ#(cyc)=wStageZ#+30
  EndIf
  If gamFormation(slot)=3 ;diamond
   If cyc=1 Then pX#(cyc)=wStageX# : pZ#(cyc)=wStageZ#
   If cyc=2 Then pX#(cyc)=wStageX#-35 : pZ#(cyc)=wStageZ#+30
   If cyc=3 Then pX#(cyc)=wStageX#+35 : pZ#(cyc)=wStageZ#+30
   If cyc=4 Then pX#(cyc)=wStageX# : pZ#(cyc)=wStageZ#+60
   If cyc=5 Then pX#(cyc)=wStageX# : pZ#(cyc)=wStageZ#+30
  EndIf
  If gamFormation(slot)=4 ;spear head
   If cyc=1 Then pX#(cyc)=wStageX# : pZ#(cyc)=wStageZ#
   If cyc=2 Then pX#(cyc)=wStageX#-35 : pZ#(cyc)=wStageZ#+25
   If cyc=3 Then pX#(cyc)=wStageX#+35 : pZ#(cyc)=wStageZ#+25
   If cyc=4 Then pX#(cyc)=wStageX#-10 : pZ#(cyc)=wStageZ#+50
   If cyc=5 Then pX#(cyc)=wStageX#+20 : pZ#(cyc)=wStageZ#+50
  EndIf
  If gamFormation(slot)=5 ;spear butt
   If cyc=1 Then pX#(cyc)=wStageX#-10 : pZ#(cyc)=wStageZ#
   If cyc=2 Then pX#(cyc)=wStageX#-35 : pZ#(cyc)=wStageZ#+25
   If cyc=3 Then pX#(cyc)=wStageX#+35 : pZ#(cyc)=wStageZ#+25
   If cyc=4 Then pX#(cyc)=wStageX# : pZ#(cyc)=wStageZ#+40
   If cyc=5 Then pX#(cyc)=wStageX#+10 : pZ#(cyc)=wStageZ#
  EndIf
  If pRole(cyc)=4 Then pZ#(cyc)=pZ#(cyc)+4 ;offset drums
  If pRole(cyc)=5 Then pZ#(cyc)=pZ#(cyc)+2 ;offset keyboard
  If pRole(cyc)=6 Then pZ#(cyc)=pZ#(cyc)+3 ;offset decks
  If pRole(cyc)=0 And stage=1 ;backstage producers
   pX#(cyc)=60-(20*cyc) : pZ#(cyc)=-100 : pA#(cyc)=0 
   If cyc=3 Then pZ#(cyc)=-110
  EndIf
  If pRole(cyc)=0 And stage>1 Then HideEntity p(cyc) : pX#(cyc)=wWest#-100 : pZ#(cyc)=wNorth#+100 ;backstage hidden
  PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
  If pRole(cyc)=0 And stage=1 And gamLeader>0 ;look at band
   PointEntity p(cyc),p(gamLeader) : pA#(cyc)=EntityYaw(p(cyc))
  EndIf
  RotateEntity p(cyc),0,pA#(cyc),0
  Animate p(cyc),1,0.5,pSeq(cyc,100),0
  ;values
  pState(cyc)=1 : pOldState(cyc)=-1
  pSpeaking(cyc)=0
  ;additional instruments?
  pProp(cyc)=0
  If pRole(cyc)=4 Then pProp(cyc)=LoadAnimMesh("Models/Instruments/Drumkit.3ds")
  If pRole(cyc)=5 Then pProp(cyc)=LoadAnimMesh("Models/Instruments/Keyboard.3ds")
  If pRole(cyc)=6 Then pProp(cyc)=LoadAnimMesh("Models/Instruments/Decks.3ds")
  If pProp(cyc)>0
   ScaleEntity pProp(cyc),0.37+scaler#,0.37+scaler#,0.37+scaler#
   PositionEntity pProp(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
   RotateEntity pProp(cyc),0,pA#(cyc),0
  EndIf
  ;shadow
  pShadow(cyc)=LoadSprite("World/Shadow.bmp",12)
  ScaleSprite pShadow(cyc),10,10
  RotateEntity pShadow(cyc),90,0,0
  SpriteViewMode pShadow(cyc),2
  EntityAlpha pShadow(cyc),0.2
  PositionEntity pShadow(cyc),pX#(cyc),pY#(cyc)+0.2,pZ#(cyc)
 EndIf ;if character exists
Next
End Function