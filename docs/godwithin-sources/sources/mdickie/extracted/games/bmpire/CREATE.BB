;//////////////////// BOOKING MPIRE CREATOR /////////////////////////////////////////////

;////////////////////// 2. CREATE /////////////////////////////

Function Create()
;ChannelPitch chSong,38000
;LOADING
Loader("Please Wait","Loading character...")
;ENTITIES
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
PositionEntity cam,0,60,-60
camX#=0 : camY#=21 : camZ#=29
camXA#=9 : camYA#=180 : camZA#=0
camType=0
ClsColor 40,0,10
CameraClsColor cam,0,0,0;105,0,0
CameraClsMode cam,0,1
MoveMouse 400,600
;load existing costume
If saver=<no_chars Then CopyChar(saver,0)
If saver=no_chars+1 Then CopyChar(1,0)
charFriend(0)=0 : charEnemy(0)=0 : charManager(0)=0
For count=0 To fedSize(fed) ;translate relationships
 If fedRoster(fed,count)=charFriend(saver) Then charFriend(0)=count
 If fedRoster(fed,count)=charEnemy(saver) Then charEnemy(0)=count 
 If fedRoster(fed,count)=charManager(saver) Then charManager(0)=count
Next
CheckStatLimits(0)
CheckCostumeLimits(0)
CheckMoveLimits(0)
;model
oldStance=charStance(0)
InitModel(1)
;light
light=CreateLight(1)
PositionEntity light,-20,10,30
AmbientLight 100,100,100
lightX#=0
lightY#=10
lightZ#=30
;Sprite
pic=CreateSprite()
ScaleSprite pic,5,5
PositionEntity pic,-18,25,0
;menu structures
pageFocs(1)=25 : pageFlickRange1(1)=2 : pageFlickRange2(1)=18
pageFocs(2)=16 : pageFlickRange1(2)=2 : pageFlickRange2(2)=10
pageFocs(3)=16 : pageFlickRange1(3)=2 : pageFlickRange2(3)=10
pageFocs(4)=16 : pageFlickRange1(4)=2 : pageFlickRange2(4)=10
pageFocs(5)=34 : pageFlickRange1(5)=1 : pageFlickRange2(5)=31
;find limitations
blockBody=0 : blockImage=0 : blockMoves=0
blockStats=0 : blockRelat=0 : blockAge=0 : blockAlleg=0
If game=1 
 blockStats=1 : blockRelat=1
 If blockStats=1 And screenAgenda<>3 Then blockAge=1
 If blockRelat=1 And screenAgenda<>3 Then blockAlleg=0
 If screenAgenda<>3 Then blockBody=1
 If gamProduce(15)=0 And saver<>gamChar And screenAgenda<>3 Then blockImage=1
 If charTraining(saver)=0 And screenAgenda<>3 Then blockMoves=1
EndIf
charOldModel=charModel(0,1)
;FPS
period=1000/FPS
time=MilliSecs()-period
UpdateWorld
RenderWorld 1
;MAIN LOOP
go=0 : gotim=0 : keytim=10 : page=1 : foc=1 : oldfoc=foc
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
	
	;PORTAL
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape) And keytim=0 Then go=-1
	 ;browse pages
	 If KeyDown(keyProceed) Or JoyDown(1) Or (MouseDown(1) And foc<>99 And MouseX()>540)
	  If foc=pageFocs(page)-2 And keytim=0
	   PlaySound sMenuGo : gotim=0 : keytim=6 : page=page+1
	   If page>5 Then page=1
	   foc=pageFocs(page)-2
	  EndIf
	  If foc=pageFocs(page)-1 And keytim=0
	   PlaySound sMenuBack : gotim=0 : keytim=6 : page=page-1
	   If page<1 Then page=5
	   foc=pageFocs(page)-1
	  EndIf
	  ;leave
	  If foc=pageFocs(page) And keytim=0 Then go=1
	  ;skip
	  If MouseDown(1)=0 And foc=>pageFlickRange1(page) And foc=<pageFlickRange2(page) Then foc=pageFocs(page)-2 : keytim=6
	 EndIf
	EndIf
	
	;FOC BROWSER
	If keytim=0
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 ;: PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 ;: PlaySound sMenuSelect
    EndIf
    If foc<1 Then foc=pageFocs(page)
	If foc>pageFocs(page) Then foc=1 
	;mouse model turning
	If oldfoc=99 Then foc=pageFocs(page)-2
	If MouseX()>270 And MouseX()<530 And MouseDown(1) Then foc=99
	If MouseDown(1) And oldfoc=99 Then foc=99 
	;working costume
	coz=1
	If page=>2 And page=<4 Then coz=page-1
 	
    ;///////////////////////////// PAGE 1 - STATISTICS ////////////////////////
	If keytim=0 And page=1 And foc>1 And foc<99
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) 
	  PlaySound sMenuBrowse : keytim=3
	  If foc=2 And blockAge=0 Then charAge(0)=charAge(0)-1
	  If foc=3 And blockBody=0 Then charHeight(0)=charHeight(0)-1
	  If foc=4 And blockStats=0 Then charPop(0)=charPop(0)-1
	  If foc=5 And blockStats=0 Then charStr(0)=charStr(0)-1
	  If foc=6 And blockStats=0 Then charSkl(0)=charSkl(0)-1
	  If foc=7 And blockStats=0 Then charAgl(0)=charAgl(0)-1
	  If foc=8 And blockStats=0 Then charStam(0)=charStam(0)-1
	  If foc=9 And blockStats=0 Then charCharm(0)=charCharm(0)-1
	  If foc=10 And blockStats=0 Then charTough(0)=charTough(0)-1
	  If foc=11 And blockStats=0 Then charHap(0)=charHap(0)-1
	  If foc=12 And blockStats=0 Then charRep(0)=charRep(0)-1	
	  If foc=13 And blockAlleg=0 Then charHeel(0)=charHeel(0)-1 : keytim=8
	  If foc=14 And blockRelat=0 Then charFriend(0)=charFriend(0)-1 : keytim=6
	  If foc=15 And blockRelat=0 Then charEnemy(0)=charEnemy(0)-1 : keytim=6
	  If foc=16 And blockStats=0 Then charRealFriend(0)=charRealFriend(0)-1 ;: keytim=6
	  If foc=17 And blockStats=0 Then charRealEnemy(0)=charRealEnemy(0)-1 ;: keytim=6
	  If foc=18 Then charManager(0)=charManager(0)-1 : keytim=6
	  If foc=19
	   charTheme(0)=charTheme(0)-1 : keytim=10
	   If charTheme(0)=<no_themes Then TestTheme(0)
	  EndIf
	  If foc=20 And charTheme(0)=<no_themes Then charThemePitch(0)=charThemePitch(0)-100 : ChannelPitch chTheme,charThemePitch(0) 
	  If foc=21 Then charLight(0)=charLight(0)-1 : keytim=8
      If foc=22 And blockImage=0 Then charWeapon(0)=charWeapon(0)-1 : keytim=8
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  PlaySound sMenuBrowse : keytim=3
	  If foc=2 And blockAge=0 Then charAge(0)=charAge(0)+1
	  If foc=3 And blockBody=0 Then charHeight(0)=charHeight(0)+1
	  If foc=4 And blockStats=0 Then charPop(0)=charPop(0)+1
	  If foc=5 And blockStats=0 Then charStr(0)=charStr(0)+1
	  If foc=6 And blockStats=0 Then charSkl(0)=charSkl(0)+1
	  If foc=7 And blockStats=0 Then charAgl(0)=charAgl(0)+1
	  If foc=8 And blockStats=0 Then charStam(0)=charStam(0)+1
	  If foc=9 And blockStats=0 Then charCharm(0)=charCharm(0)+1
	  If foc=10 And blockStats=0 Then charTough(0)=charTough(0)+1
	  If foc=11 And blockStats=0 Then charHap(0)=charHap(0)+1
	  If foc=12 And blockStats=0 Then charRep(0)=charRep(0)+1	
	  If foc=13 And blockAlleg=0 Then charHeel(0)=charHeel(0)+1 : keytim=8
	  If foc=14 And blockRelat=0 Then charFriend(0)=charFriend(0)+1 : keytim=6
	  If foc=15 And blockRelat=0 Then charEnemy(0)=charEnemy(0)+1 : keytim=6
	  If foc=16 And blockStats=0 Then charRealFriend(0)=charRealFriend(0)+1 ;: keytim=6
	  If foc=17 And blockStats=0 Then charRealEnemy(0)=charRealEnemy(0)+1 ;: keytim=6
	  If foc=18 Then charManager(0)=charManager(0)+1 : keytim=6
	  If foc=19
	   charTheme(0)=charTheme(0)+1 : keytim=10
	   If charTheme(0)=<no_themes Then TestTheme(0)
	  EndIf
	  If foc=20 And charTheme(0)=<no_themes Then charThemePitch(0)=charThemePitch(0)+100 : ChannelPitch chTheme,charThemePitch(0) 
	  If foc=21 Then charLight(0)=charLight(0)+1 : keytim=8
      If foc=22 And blockImage=0 Then charWeapon(0)=charWeapon(0)+1 : keytim=8
	 EndIf
	 ;randomize
	 If KeyDown(57) Or JoyDown(2)
	  PlaySound sMenuBrowse : keytim=3   
	  If foc=2 And blockAge=0 Then charAge(0)=Rnd(13,80)
	  If foc=3 And blockBody=0 Then charHeight(0)=Rnd(0,35)
	  If foc=4 And blockStats=0 Then charPop(0)=Rnd(1,99)
	  If foc=5 And blockStats=0 Then charStr(0)=Rnd(1,99)
	  If foc=6 And blockStats=0 Then charSkl(0)=Rnd(1,99)
	  If foc=7 And blockStats=0 Then charAgl(0)=Rnd(1,99)
	  If foc=8 And blockStats=0 Then charStam(0)=Rnd(1,99)
	  If foc=9 And blockStats=0 Then charCharm(0)=Rnd(1,99)
	  If foc=10 And blockStats=0 Then charTough(0)=Rnd(1,99)
	  If foc=11 And blockStats=0 Then charHap(0)=Rnd(1,99)
	  If foc=12 And blockStats=0 Then charRep(0)=Rnd(1,99)
	  If foc=13 And blockAlleg=0 Then charHeel(0)=Rnd(0,1) : keytim=8
	  If foc=14 And blockRelat=0 Then charFriend(0)=Rnd(0,fedSize(fed)) : keytim=6
	  If foc=15 And blockRelat=0 Then charEnemy(0)=Rnd(0,fedSize(fed)) : keytim=6
	  If foc=16 And blockStats=0 Then charRealFriend(0)=Rnd(0,no_chars) : keytim=6
	  If foc=17 And blockStats=0 Then charRealEnemy(0)=Rnd(0,no_chars) : keytim=6
      If foc=18 Then charManager(0)=Rnd(0,fedSize(fed)) : keytim=6
	  If foc=19
	   charTheme(0)=Rnd(0,no_themes) : keytim=10
	   If charTheme(0)=<no_themes Then TestTheme(0)
	  EndIf
	  If foc=20 And charTheme(0)=<no_themes Then charThemePitch(0)=Rnd(8000,42000) : ChannelPitch chTheme,charThemePitch(0) 
	  If foc=21 Then charLight(0)=Rnd(0,no_lights) : keytim=8
      If foc=22 And blockImage=0 Then charWeapon(0)=Rnd(0,weaps_available) : keytim=8
	 EndIf
	 ;revert
	 If KeyDown(14)
	  PlaySound sMenuSelect : keytim=3
	  If foc=2 And blockAge=0 Then charAge(0)=18
	  If foc=3 And blockBody=0 Then charHeight(0)=12
	  If foc=4 And blockStats=0 Then charPop(0)=50
	  If foc=5 And blockStats=0 Then charStr(0)=50
	  If foc=6 And blockStats=0 Then charSkl(0)=50
	  If foc=7 And blockStats=0 Then charAgl(0)=50
	  If foc=8 And blockStats=0 Then charStam(0)=50
	  If foc=9 And blockStats=0 Then charCharm(0)=50
	  If foc=10 And blockStats=0 Then charTough(0)=50
	  If foc=11 And blockStats=0 Then charHap(0)=50
	  If foc=12 And blockStats=0 Then charRep(0)=50
	  If foc=13 And blockAlleg=0 Then charHeel(0)=0
	  If foc=14 And blockRelat=0 Then charFriend(0)=0 : keytim=6
	  If foc=15 And blockRelat=0 Then charEnemy(0)=0 : keytim=6 
	  If foc=16 And blockStats=0 Then charRealFriend(0)=0 : keytim=6
	  If foc=17 And blockStats=0 Then charRealEnemy(0)=0 : keytim=6
	  If foc=18 Then charManager(0)=0 : keytim=6
	  If foc=19 Then charTheme(0)=0 : TestTheme(0)
	  If foc=20 And charTheme(0)=<no_themes Then charThemePitch(0)=8000 : ChannelPitch chTheme,charThemePitch(0) 
	  If foc=21 Then charLight(0)=0
      If foc=22 And blockImage=0 Then charWeapon(0)=0
	 EndIf
	 ;recipricate friendship
	 If KeyDown(15) And foc=14 And charFriend(0)>0 And blockRelat=0
	  keytim=10 : PlaySound sSwing
	  charFriend(fedRoster(fed,charFriend(0)))=saver
	 EndIf
	 ;recipricate enemy
	 If KeyDown(15) And foc=15 And charEnemy(0)>0 And blockRelat=0
	  keytim=10 : PlaySound sSwing
	  charEnemy(fedRoster(fed,charEnemy(0)))=saver
	 EndIf
	 ;recipricate REAL friendship
	 If KeyDown(15) And foc=16 And charRealFriend(0)>0 And blockStats=0
	  keytim=10 : PlaySound sSwing
	  charRealFriend(charRealFriend(0))=saver
	 EndIf
	 ;recipricate REAL enemy
	 If KeyDown(15) And foc=17 And charRealEnemy(0)>0 And blockStats=0
	  keytim=10 : PlaySound sSwing
	  charRealEnemy(charRealEnemy(0))=saver
	 EndIf
	 ;recipricate managing
	 If KeyDown(15) And foc=18 And charManager(0)>0
	  keytim=10 : PlaySound sSwing
	  charManager(fedRoster(fed,charManager(0)))=saver
	 EndIf
	 ;init theme
	 If KeyDown(keyProceed) Or JoyDown(1)
	  If foc=19 Or foc=20 Then keytim=10 : TestTheme(0) : ChannelPitch chTheme,charThemePitch(0) 
	 EndIf 
	EndIf
	;;///////////////////////// PAGES 2-4 - COSTUMES ///////////////////////////////////////
	If keytim=0 And page=>2 And page=<4 And foc<99 And blockImage=0
	 ;MODEL
	 If foc=1
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) 
	   keytim=6 : PlaySound sMenuBrowse
	   Repeat
	    satisfied=1 : charModel(0,coz)=charModel(0,coz)-1
	    If charModel(0,coz)<1 Then charModel(0,coz)=no_models
	    If (coz>1 Or blockBody=1) And ModelType(charModel(0,coz))<>ModelType(charOldModel) Then satisfied=0
	   Until satisfied=1
	  EndIf
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	   keytim=6 : PlaySound sMenuBrowse
	   Repeat
	    satisfied=1 : charModel(0,coz)=charModel(0,coz)+1
	    If charModel(0,coz)>no_models Then charModel(0,coz)=1
	    If (coz>1 Or blockBody=1) And ModelType(charModel(0,coz))<>ModelType(charOldModel) Then satisfied=0
	   Until satisfied=1
	  EndIf
	  If KeyDown(57) Or JoyDown(2)
	   keytim=6 : PlaySound sMenuBrowse
	   Repeat
	    satisfied=1 : charModel(0,coz)=Rnd(1,no_models)
	    If (coz>1 Or blockBody=1) And ModelType(charModel(0,coz))<>ModelType(charOldModel) Then satisfied=0
	   Until satisfied=1
	  EndIf 
	  ;If KeyDown(14) Then charModel(0,coz)=2 : PlaySound sMenuBack : keytim=10 
	  ;refresh model
	  If KeyDown(keyProceed) Or JoyDown(1)
	   keytim=10 : PlaySound sMenuGo
	   Loader("Please Wait","Reconstructing "+charName$(0))
	   FreeEntity p(0)
	   InitModel(coz)
	  EndIf 
	 EndIf
	 ;DISABILITY
	 If foc=2 And blockBody=0
	  If KeyDown(57) Or JoyDown(2) Then charDisability(0)=Rnd(0,no_disabilities) : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charDisability(0)=charDisability(0)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charDisability(0)=charDisability(0)+1 : keytim=6 : PlaySound sMenuBrowse 
	  If KeyDown(14) Then charDisability(0)=0 : PlaySound sMenuBack : keytim=10
	 EndIf
	 ;HAIR STYLE
	 If foc=3 And (game=0 Or charVariable(saver)<>3)
	  If KeyDown(57) Or JoyDown(2) Then charHairStyle(0,coz)=Rnd(0,no_hstyles) : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charHairStyle(0,coz)=charHairStyle(0,coz)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charHairStyle(0,coz)=charHairStyle(0,coz)+1 : keytim=6 : PlaySound sMenuBrowse 
	  If KeyDown(14) Then charHairStyle(0,coz)=3 : PlaySound sMenuBack : keytim=10
	 EndIf
	 ;HAT
	 If foc=4
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charHat(0,coz)=charHat(0,coz)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charHat(0,coz)=charHat(0,coz)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Or JoyDown(2) Then charHat(0,coz)=Rnd(0,no_hats) : keytim=6 : PlaySound sMenuBrowse	  
	  ;If KeyDown(14) Then charHat(0,coz)=0 : PlaySound sMenuBack : keytim=10
	  ManipulateColour(charHatR(0,coz),charHatG(0,coz),charHatB(0,coz))
	  charHatR(0,coz)=manipR : charHatG(0,coz)=manipG : charHatB(0,coz)=manipB   
	 EndIf
	 ;SPECS
	 If foc=5
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charSpecs(0,coz)=charSpecs(0,coz)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charSpecs(0,coz)=charSpecs(0,coz)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Or JoyDown(2) Then charSpecs(0,coz)=Rnd(0,no_specs) : keytim=6 : PlaySound sMenuBrowse 
	  ;If KeyDown(14) Then charSpecs(0,coz)=0 : PlaySound sMenuBack : keytim=10
	  ManipulateColour(charSpecsR(0,coz),charSpecsG(0,coz),charSpecsB(0,coz))
	  charSpecsR(0,coz)=manipR : charSpecsG(0,coz)=manipG : charSpecsB(0,coz)=manipB     
	 EndIf
	 ;HAIR TEXTURE
	 If foc=6
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charHair(0,coz)=charHair(0,coz)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charHair(0,coz)=charHair(0,coz)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Or JoyDown(2) Then charHair(0,coz)=Rnd(1,no_hairs) : keytim=6 : PlaySound sMenuBrowse 
	  ;If KeyDown(14) Then charHair(0,coz)=1 : PlaySound sMenuBack : keytim=10
	  ManipulateColour(charHairR(0,coz),charHairG(0,coz),charHairB(0,coz))
	  charHairR(0,coz)=manipR : charHairG(0,coz)=manipG : charHairB(0,coz)=manipB     
	 EndIf
	 ;FACE 
	 If foc=7 And blockBody=0
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charFace(0,coz)=charFace(0,coz)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charFace(0,coz)=charFace(0,coz)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Or JoyDown(2) Then charFace(0,coz)=Rnd(1,no_faces) : keytim=6 : PlaySound sMenuBrowse 
	  ;If KeyDown(14) Then charFace(0,coz)=2 : PlaySound sMenuBack : keytim=10
	  ManipulateColour(charFaceR(0,coz),charFaceG(0,coz),charFaceB(0,coz))
	  charFaceR(0,coz)=manipR : charFaceG(0,coz)=manipG : charFaceB(0,coz)=manipB     
	 EndIf
	 ;BODY 
	 If foc=8
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charBody(0,coz)=charBody(0,coz)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charBody(0,coz)=charBody(0,coz)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Or JoyDown(2) Then charBody(0,coz)=Rnd(1,no_bodies) : keytim=6 : PlaySound sMenuBrowse 
	  ;If KeyDown(14) Then charBody(0,coz)=1 : PlaySound sMenuBack : keytim=10
	  ManipulateColour(charBodyR(0,coz),charBodyG(0,coz),charBodyB(0,coz))
	  charBodyR(0,coz)=manipR : charBodyG(0,coz)=manipG : charBodyB(0,coz)=manipB     
	 EndIf
	 ;ARMS 
	 If foc=9
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charArms(0,coz)=charArms(0,coz)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charArms(0,coz)=charArms(0,coz)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Or JoyDown(2) Then charArms(0,coz)=Rnd(1,no_arms) : keytim=6 : PlaySound sMenuBrowse 
	  ;If KeyDown(14) Then charArms(0,coz)=1 : PlaySound sMenuBack : keytim=10
	  ManipulateColour(charArmsR(0,coz),charArmsG(0,coz),charArmsB(0,coz))
	  charArmsR(0,coz)=manipR : charArmsG(0,coz)=manipG : charArmsB(0,coz)=manipB     
	 EndIf
	 ;LEGS 
	 If foc=10
	  If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2) Then charLegs(0,coz)=charLegs(0,coz)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1) Then charLegs(0,coz)=charLegs(0,coz)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Or JoyDown(2) Then charLegs(0,coz)=Rnd(1,no_legs) : keytim=6 : PlaySound sMenuBrowse 
	  ;If KeyDown(14) Then charLegs(0,coz)=2 : PlaySound sMenuBack : keytim=10
	  ManipulateColour(charLegsR(0,coz),charLegsG(0,coz),charLegsB(0,coz))
	  charLegsR(0,coz)=manipR : charLegsG(0,coz)=manipG : charLegsB(0,coz)=manipB     
	 EndIf
	 ;CLONE COSTUMES
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseDown(1) 
	  If foc=11 And page<>2 Then CloneCostume(0,1,coz) : PlaySound sMenuGo : keytim=10
	  If foc=12 And page<>3 Then CloneCostume(0,2,coz) : PlaySound sMenuGo : keytim=10
	  If foc=13 And page<>4 Then CloneCostume(0,3,coz) : PlaySound sMenuGo : keytim=10
	 EndIf	 
	EndIf
	;///////////////////////////////// PAGE 5 - MOVES /////////////////////////////////////
	If keytim=0 And page=5 And foc<99 And blockMoves=0
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  PlaySound sMenuBrowse : keytim=5
	  If foc=1 Then charPunch(0)=charPunch(0)-1
	  If foc=2 Then charKick(0)=charKick(0)-1
	  If foc=3 Then charBigAttack(0)=charBigAttack(0)-1
	  If foc=4 Then charRunAttack(0)=charRunAttack(0)-1
	  If foc=5 Then charFlyAttack(0)=charFlyAttack(0)-1
	  If foc=6 Then charStomp(0)=charStomp(0)-1
	  If foc=7 Then charCrush(0)=charCrush(0)-1
	  If foc=8 Then charRunCrush(0)=charRunCrush(0)-1
	  If foc=9 Then charFlyCrush(0)=charFlyCrush(0)-1
	  If foc=10 Then charStance(0)=charStance(0)-1
	  If foc=11 Then charWalk(0)=charWalk(0)-1
	  If foc=12 Then charTaunt(0)=charTaunt(0)-1
	  If foc=13 Then charTauntX(0)=charTauntX(0)-1  
	  If foc=14 Then charHeadSubA(0)=charHeadSubA(0)-1
	  If foc=15 Then charHeadSubB(0)=charHeadSubB(0)-1 
	  If foc=16 Then charLegSubA(0)=charLegSubA(0)-1
	  If foc=17 Then charLegSubB(0)=charLegSubB(0)-1
	  If foc=18 Then charMovA(0)=charMovA(0)-1
	  If foc=19 Then charMovAUp(0)=charMovAUp(0)-1
	  If foc=20 Then charMovADown(0)=charMovADown(0)-1
	  If foc=21 Then charMovASide(0)=charMovASide(0)-1
	  If foc=22 Then charMovB(0)=charMovB(0)-1
	  If foc=23 Then charMovBUp(0)=charMovBUp(0)-1
	  If foc=24 Then charMovBDown(0)=charMovBDown(0)-1
	  If foc=25 Then charMovBSide(0)=charMovBSide(0)-1
	  If foc=26 Then charMovC(0)=charMovC(0)-1
	  If foc=27 Then charMovCUp(0)=charMovCUp(0)-1
	  If foc=28 Then charMovCDown(0)=charMovCDown(0)-1
	  If foc=29 Then charMovCSide(0)=charMovCSide(0)-1
	  If foc=30 Then charMovWhip(0)=charMovWhip(0)-1
	  If foc=31 Then charMovX(0)=charMovX(0)-1
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  PlaySound sMenuBrowse : keytim=5
	  If foc=1 Then charPunch(0)=charPunch(0)+1
	  If foc=2 Then charKick(0)=charKick(0)+1
	  If foc=3 Then charBigAttack(0)=charBigAttack(0)+1
	  If foc=4 Then charRunAttack(0)=charRunAttack(0)+1
	  If foc=5 Then charFlyAttack(0)=charFlyAttack(0)+1
	  If foc=6 Then charStomp(0)=charStomp(0)+1
	  If foc=7 Then charCrush(0)=charCrush(0)+1
	  If foc=8 Then charRunCrush(0)=charRunCrush(0)+1
	  If foc=9 Then charFlyCrush(0)=charFlyCrush(0)+1
	  If foc=10 Then charStance(0)=charStance(0)+1
	  If foc=11 Then charWalk(0)=charWalk(0)+1
	  If foc=12 Then charTaunt(0)=charTaunt(0)+1
	  If foc=13 Then charTauntX(0)=charTauntX(0)+1  
	  If foc=14 Then charHeadSubA(0)=charHeadSubA(0)+1
	  If foc=15 Then charHeadSubB(0)=charHeadSubB(0)+1 
	  If foc=16 Then charLegSubA(0)=charLegSubA(0)+1
	  If foc=17 Then charLegSubB(0)=charLegSubB(0)+1
	  If foc=18 Then charMovA(0)=charMovA(0)+1
	  If foc=19 Then charMovAUp(0)=charMovAUp(0)+1
	  If foc=20 Then charMovADown(0)=charMovADown(0)+1
	  If foc=21 Then charMovASide(0)=charMovASide(0)+1
	  If foc=22 Then charMovB(0)=charMovB(0)+1
	  If foc=23 Then charMovBUp(0)=charMovBUp(0)+1
	  If foc=24 Then charMovBDown(0)=charMovBDown(0)+1
	  If foc=25 Then charMovBSide(0)=charMovBSide(0)+1
	  If foc=26 Then charMovC(0)=charMovC(0)+1
	  If foc=27 Then charMovCUp(0)=charMovCUp(0)+1
	  If foc=28 Then charMovCDown(0)=charMovCDown(0)+1
	  If foc=29 Then charMovCSide(0)=charMovCSide(0)+1
	  If foc=30 Then charMovWhip(0)=charMovWhip(0)+1
	  If foc=31 Then charMovX(0)=charMovX(0)+1
	 EndIf
	 ;randomize
	 If KeyDown(57) Or JoyDown(2)
	  PlaySound sMenuBrowse : keytim=3
	  If foc=1 Then charPunch(0)=Rnd(1,no_punches)
	  If foc=2 Then charKick(0)=Rnd(1,no_kicks)
	  If foc=3 Then charBigAttack(0)=Rnd(1,no_bigs)
	  If foc=4 Then charRunAttack(0)=Rnd(1,no_runs)
	  If foc=5 Then charFlyAttack(0)=Rnd(1,no_flys)
	  If foc=6 Then charStomp(0)=Rnd(1,no_stomps)
	  If foc=7 Then charCrush(0)=Rnd(1,no_crushes)
	  If foc=8 Then charRunCrush(0)=Rnd(1,no_rushes)
	  If foc=9 Then charFlyCrush(0)=Rnd(1,no_splashes)
	  If foc=10 Then charStance(0)=Rnd(1,no_stances)
	  If foc=11 Then charWalk(0)=Rnd(1,no_walks)
	  If foc=12 Then charTaunt(0)=Rnd(1,no_taunts)
	  If foc=13 Then charTauntX(0)=Rnd(1,no_taunts)
	  If foc=14 Then charHeadSubA(0)=Rnd(1,no_headsubs)
	  If foc=15 Then charHeadSubB(0)=Rnd(1,no_headsubs)
	  If foc=16 Then charLegSubA(0)=Rnd(1,no_legsubs)
	  If foc=17 Then charLegSubB(0)=Rnd(1,no_legsubs)
	  If foc=18 Then charMovA(0)=Rnd(1,no_moves)
	  If foc=19 Then charMovAUp(0)=Rnd(1,no_moves)
	  If foc=20 Then charMovADown(0)=Rnd(1,no_moves)
	  If foc=21 Then charMovASide(0)=Rnd(1,no_moves)
	  If foc=22 Then charMovB(0)=Rnd(1,no_moves)
	  If foc=23 Then charMovBUp(0)=Rnd(1,no_moves)
	  If foc=24 Then charMovBDown(0)=Rnd(1,no_moves)
	  If foc=25 Then charMovBSide(0)=Rnd(1,no_moves)
	  If foc=26 Then charMovC(0)=Rnd(1,no_moves)
	  If foc=27 Then charMovCUp(0)=Rnd(1,no_moves)
	  If foc=28 Then charMovCDown(0)=Rnd(1,no_moves)
	  If foc=29 Then charMovCSide(0)=Rnd(1,no_moves)
	  If foc=30 Then charMovWhip(0)=Rnd(3,no_moves)
	  If foc=31 Then charMovX(0)=Rnd(3,no_moves)
	 EndIf
	 ;revert
	 If KeyDown(14)
	  PlaySound sMenuSelect : keytim=3
	  If foc=1 Then charPunch(0)=1
	  If foc=2 Then charKick(0)=1
	  If foc=3 Then charBigAttack(0)=1
	  If foc=4 Then charRunAttack(0)=1
      If foc=5 Then charFlyAttack(0)=1
	  If foc=6 Then charStomp(0)=1
	  If foc=7 Then charCrush(0)=1
	  If foc=8 Then charRunCrush(0)=1
      If foc=9 Then charFlyCrush(0)=1
	  If foc=10 Then charStance(0)=1
	  If foc=11 Then charWalk(0)=1
	  If foc=12 Then charTaunt(0)=1
	  If foc=13 Then charTauntX(0)=1
	  If foc=14 Then charHeadSubA(0)=0
	  If foc=15 Then charHeadSubB(0)=0
	  If foc=16 Then charLegSubA(0)=0
	  If foc=17 Then charLegSubB(0)=0
	  If foc=18 Then charMovA(0)=0
	  If foc=19 Then charMovAUp(0)=0
	  If foc=20 Then charMovADown(0)=0
	  If foc=21 Then charMovASide(0)=0
	  If foc=22 Then charMovB(0)=0
	  If foc=23 Then charMovBUp(0)=0
	  If foc=24 Then charMovBDown(0)=0
	  If foc=25 Then charMovBSide(0)=0
	  If foc=26 Then charMovC(0)=0
	  If foc=27 Then charMovCUp(0)=0
	  If foc=28 Then charMovCDown(0)=0
	  If foc=29 Then charMovCSide(0)=0
	  If foc=30 Then charMovWhip(0)=3
	  If foc=31 Then charMovX(0)=3
	 EndIf
	 ;default move set
	 If KeyDown(199) Then PlaySound sMenuGo : CopyMoves(1,0) : keytim=10
	EndIf
	
	;manual stop
	If KeyDown(207) And keytim=0 Then StopChannel chTheme : keytim=10 : PlaySound sMic
	;stop theme preview
	If page<>1 Or (foc<>19 And foc<>20)
	 If ChannelPlaying(chTheme)=1 Then StopChannel chTheme
	 If ChannelPlaying(chSong)=0
      LoopSound sSong
      chSong=PlaySound(sSong)
      ChannelPitch chSong,44100
     EndIf
	EndIf
	;limit checks
	CheckStatLimits(0)
	CheckCostumeLimits(0)
	CheckMoveLimits(0)
	;trigger stance
	If page=5 And foc=11
	 If charWalk(0)<>oldWalk Then Animate p(0),1,2.5,Seq(charWalk(0)+20),1 : oldWalk=charWalk(0) : oldStance=-1
	Else
	 If charStance(0)<>oldStance Then Animate p(0),1,0.2,Seq(charStance(0)),1 : oldStance=charStance(0) : oldWalk=-1
	EndIf
	 
	;TURN MODEL
	If foc=99 Then TurnEntity p(0),0,MouseXSpeed()+360,0 Else RotateEntity p(0),0,310+(MouseX()/8),0
	If KeyDown(51) Then TurnEntity p(0),0,-3,0
	If KeyDown(52) Then TurnEntity p(0),0,3,0
	;scale model
	scaler#=charHeight(0)*0.0025
	ScaleEntity p(0),0.37+scaler#,0.37+scaler#,0.37+scaler#
	
	;TEXTURE MODEL
	ApplyCostume(0,0,coz)
	GetAccessories(0,0,coz)
	;face/heel
	EntityTexture pLimb(0,1),tHeel(charHeel(0)),0,5
	;weapon handling
    For count=19 To no_weapLimbs
     HideEntity pLimb(0,count)
    Next
    If page=1 And charWeapon(0)>0 And foc=22
     ShowEntity pLimb(0,weapLimb(charWeapon(0)))
     EntityTexture pLimb(0,weapLimb(charWeapon(0))),weapTex(charWeapon(0))
	EndIf
	;display thumbnail
	If page=>2 And page=<4
	 tex=tVoid : texR=255 : texG=255 : texB=255
	 If foc=4 Then tex=tSpeak(0) : texR=charHatR(0,coz) : texG=charHatG(0,coz) : texB=charHatB(0,coz)
     If foc=5 Then tex=tSpeak(0) : texR=charSpecsR(0,coz) : texG=charSpecsG(0,coz) : texB=charSpecsB(0,coz)
	 If foc=6 Then tex=tHair(charHair(0,coz)) : texR=charHairR(0,coz) : texG=charHairG(0,coz) : texB=charHairB(0,coz)
	 If foc=7 Then tex=tFace(charFace(0,coz)) : texR=charFaceR(0,coz) : texG=charFaceG(0,coz) : texB=charFaceB(0,coz)
     If foc=8 Then tex=tBody(charBody(0,coz)) : texR=charBodyR(0,coz) : texG=charBodyG(0,coz) : texB=charBodyB(0,coz)
	 If foc=9 Then tex=tArms(charArms(0,coz)) : texR=charArmsR(0,coz) : texG=charArmsG(0,coz) : texB=charArmsB(0,coz)
	 If foc=10 Then tex=tLegs(charLegs(0,coz)) : texR=charLegsR(0,coz) : texG=charLegsG(0,coz) : texB=charLegsB(0,coz)
	 ShowEntity pic
	 EntityTexture pic,tex,0,1
     EntityColor pic,texR,texG,texB
	EndIf
	If page=1 Or page=5 Then HideEntity pic

	;CAMERA
	PositionEntity light,lightX#,lightY#,lightZ#
	PointEntity light,p(0)
	PointEntity cam,p(0)
	PositionEntity cam,camX#,camY#,camZ#
	RotateEntity cam,camXA#,camYA#,camZA#
	If go=1 Then CameraClsColor cam,25,5,5 : CameraClsMode cam,1,1 ;: PointEntity cam,pLimb(0,1) 

UpdateWorld
Next
If go<>1 
 TileImage gTile
 If screenAgenda=3 Then DrawImage gLogo2,400,55 Else DrawImage gFed(fed),400,55
EndIf
RenderWorld tween

;DISPLAYS
If go<>1 ;---->>>>> GO LOOP!!!
SetFont font1
warning$="" : warnX=0 : warnY=0
;////////// STATS DISPLAY //////////////////
If page=1
 x=80 : y=175
 ;enter name
 If (KeyDown(14) Or MouseDown(1)) And keytim=0 And gotim>10 And foc=1 And blockImage=0
  keytim=10 : FlushKeys()
  Locate 50,y-85 : Color 255,200,100
  charName$(0)=Left$(Input$("Enter the name of this wrestler: "),16) 
 EndIf
 DrawBox(1,x+62,y-55,1,0)
 DrawOption(1,x+62,y-55,charName$(0),"",0)
 ;options
 DrawBox(2,x,y,0,125)
 DrawOption(2,x,y,"Age",charAge(0),125)
 DrawBox(3,x,y+30,0,125)
 DrawOption(3,x,y+30,"Height",GetHeight$(charHeight(0)),125)
 DrawBox(4,x,y+70,0,125)
 DrawOption(4,x,y+70,"Popularity",charPop(0),125)
 DrawBox(5,x,y+100,0,125)
 DrawOption(5,x,y+100,"Strength",charStr(0),125)
 DrawBox(6,x,y+130,0,125)
 DrawOption(6,x,y+130,"Skill",charSkl(0),125)
 DrawBox(7,x,y+160,0,125)
 DrawOption(7,x,y+160,"Agility",charAgl(0),125)
 DrawBox(8,x,y+190,0,125)
 DrawOption(8,x,y+190,"Stamina",charStam(0),125)
 DrawBox(9,x,y+220,0,125)
 DrawOption(9,x,y+220,"Charisma",charCharm(0),125)
 DrawBox(10,x,y+250,0,125)
 DrawOption(10,x,y+250,"Toughness",charTough(0),125)
 DrawBox(11,x,y+280,0,125)
 DrawOption(11,x,y+280,"Happiness",charHap(0),125)
 DrawBox(12,x,y+310,0,125)
 DrawOption(12,x,y+310,"Attitude",charRep(0),125)
 ;--------------
 x=600 : y=185
 DrawBox(13,x,y-60,0,125)
 DrawOption(13,x,y-60,"Allegiance",textHeel$(charHeel(0)),125)
 DrawBox(14,x,y-30,0,125)
 If charFriend(0)=0 Then DrawOption(14,x,y-30,"Story Friend","None",125)
 If charFriend(0)>0 Then DrawOption(14,x,y-30,"Story Friend",charName$(fedRoster(fed,charFriend(0))),125)
 If foc=14 And charFriend(0)>0 Then DrawImage charPhoto(fedRoster(fed,charFriend(0))),662,55 : Outline(fedRoster(fed,charFriend(0)),695,100,30,0,0,75,20,20)
 DrawBox(15,x,y,0,125)
 If charEnemy(0)=0 Then DrawOption(15,x,y,"Story Enemy","None",125)
 If charEnemy(0)>0 Then DrawOption(15,x,y,"Story Enemy",charName$(fedRoster(fed,charEnemy(0))),125)
 If foc=15 And charEnemy(0)>0 Then DrawImage charPhoto(fedRoster(fed,charEnemy(0))),662,55 : Outline(fedRoster(fed,charEnemy(0)),695,100,30,0,0,75,20,20)
 DrawBox(16,x,y+30,0,125)
 If charRealFriend(0)=0 Then DrawOption(16,x,y+30,"Real Friend","None",125)
 If charRealFriend(0)>0 Then DrawOption(16,x,y+30,"Real Friend",charName$(charRealFriend(0)),125)
 If foc=16 And charRealFriend(0)>0 Then DrawImage charPhoto(charRealFriend(0)),662,55 : Outline(charRealFriend(0),695,100,30,0,0,75,20,20)
 DrawBox(17,x,y+60,0,125)
 If charRealEnemy(0)=0 Then DrawOption(17,x,y+60,"Real Enemy","None",125)
 If charRealEnemy(0)>0 Then DrawOption(17,x,y+60,"Real Enemy",charName$(charRealEnemy(0)),125)
 If foc=17 And charRealEnemy(0)>0 Then DrawImage charPhoto(charRealEnemy(0)),662,55 : Outline(charRealEnemy(0),695,100,30,0,0,75,20,20)
 DrawBox(18,x,y+90,0,125)
 If charManager(0)=0 Then DrawOption(18,x,y+90,"Manager","None",125)
 If charManager(0)>0 Then DrawOption(18,x,y+90,"Manager",charName$(fedRoster(fed,charManager(0))),125)
 If foc=18 And charManager(0)>0 Then DrawImage charPhoto(fedRoster(fed,charManager(0))),662,55 : Outline(fedRoster(fed,charManager(0)),695,100,30,0,0,75,20,20)
 DrawBox(19,x,y+130,0,125)
 If charTheme(0)=<no_themes Then DrawOption(19,x,y+130,"Theme Song",charTheme(0),125)
 If charTheme(0)>no_themes Then DrawOption(19,x,y+130,"Theme Song","CD Track "+(charTheme(0)-no_themes),125)
 DrawBox(20,x,y+160,0,125)
 If charTheme(0)=<no_themes Then DrawOption(20,x,y+160,"Theme Pitch",charThemePitch(0),125)
 If charTheme(0)>no_themes Then DrawOption(20,x,y+160,"Theme Pitch","N/A",125)
 DrawBox(21,x,y+190,0,125)
 DrawOption(21,x,y+190,"Lighting",textLight$(charLight(0)),125)
 DrawBox(22,x,y+220,0,125)
 DrawOption(22,x,y+220,"Weapon",weapName$(charWeapon(0)),125)
 DrawBox(23,x+62,y+260,1,0)
 DrawOption(23,x+62,y+260,">>> COSTUMES >>>","",0)
 DrawBox(24,x+62,y+290,1,0)
 DrawOption(24,x+62,y+290,"<<< MOVES <<<","",0)
 DrawBox(25,x+62,y+325,1,0)
 DrawOption(25,x+62,y+325,"SAVE & EXIT","",0)
 ;warnings
 If foc=1 And warnY=0 Then Outline("(Hold BACKSPACE to change)",142,135,0,0,0,200,200,220)
 If foc=14 And charFriend(0)>0 And blockData=0 And warnY=0 Then Outline("(Press TAB to recipricate)",x+62,y-15,0,0,0,200,200,220)
 If foc=15 And charEnemy(0)>0 And blockData=0 And warnY=0 Then Outline("(Press TAB to recipricate)",x+62,y+15,0,0,0,200,200,220)
 If foc=16 And charRealFriend(0)>0 And blockData=0 And warnY=0 Then Outline("(Press TAB to recipricate)",x+62,y+45,0,0,0,200,200,220)
 If foc=17 And charRealEnemy(0)>0 And blockData=0 And warnY=0 Then Outline("(Press TAB to recipricate)",x+62,y+75,0,0,0,200,200,220) 
 If foc=18 And charManager(0)>0 And blockData=0 And warnY=0 Then Outline("(Press TAB to recipricate)",x+62,y+105,0,0,0,200,200,220)
 If (foc=19 Or foc=20) And warnY=0 Then Outline("(Press ENTER to test)",x+62,y+145,0,0,0,200,200,220)
 If warnX>0 And warnY>0 Then Outline(warning$,warnX,warnY,0,0,0,200,100,100)
EndIf
;///////////// APPEARANCE DISPLAY /////////////////
If page=>2 And page=<4
 ;color display
 x=655 : y=275
 colR$="???" : colG$="???" : colB$="???"
 If foc=4 Then colR$=charHatR(0,coz) : colG$=charHatG(0,coz) : colB$=charHatB(0,coz)
 If foc=5 Then colR$=charSpecsR(0,coz) : colG$=charSpecsG(0,coz) : colB$=charSpecsB(0,coz)
 If foc=6 Then colR$=charHairR(0,coz) : colG$=charHairG(0,coz) : colB$=charHairB(0,coz)
 If foc=7 Then colR$=charFaceR(0,coz) : colG$=charFaceG(0,coz) : colB$=charFaceB(0,coz)
 If foc=8 Then colR$=charBodyR(0,coz) : colG$=charBodyG(0,coz) : colB$=charBodyB(0,coz)
 If foc=9 Then colR$=charArmsR(0,coz) : colG$=charArmsG(0,coz) : colB$=charArmsB(0,coz)
 If foc=10 Then colR$=charLegsR(0,coz) : colG$=charLegsG(0,coz) : colB$=charLegsB(0,coz)
 DrawImage gColour,x+1,y+1
 Color 255,0,0 : Text x-40,y,colR$,1,1
 Color 0,255,0 : Text x,y,colG$,1,1
 Color 0,0,255 : Text x+40,y,colB$,1,1
 ;header
 DrawBox(-1,142,130,1,0)
 If page=2 Then Color 0,0,0 : Text 142,130,"WRESTLING",1,1 : DrawImage gWrestler,142,88
 If page=3 Then Color 0,0,0 : Text 142,130,"CASUAL",1,1 : DrawImage gCasual,142,88
 If page=4 Then Color 0,0,0 : Text 142,130,"REFEREE",1,1 : DrawImage gReferee,142,88
 ;options
 x=80 : y=185
 DrawBox(1,x,y,0,125)
 DrawOption(1,x,y,"Build",textModel$(charModel(0,coz)),125)
 DrawBox(2,x,y+30,0,125)
 DrawOption(2,x,y+30,"Disability",textDisability$(charDisability(0)),125)
 If foc=1 And warnY=0 Then Outline("(Press ENTER to apply)",x+62,y+15,0,0,0,200,200,220)
 DrawBox(3,x,y+65,0,125)
 DrawOption(3,x,y+65,"Hairstyle",textHair$(charHairStyle(0,coz)),125)
 DrawBox(4,x,y+95,0,125)
 DrawOption(4,x,y+95,"Headwear",textHat$(charHat(0,coz)),125)
 DrawBox(5,x,y+125,0,125)
 DrawOption(5,x,y+125,"Eyewear",textSpecs$(charSpecs(0,coz)),125)
 ;---------------
 DrawBox(6,x,y+165,0,125)
 DrawOption(6,x,y+165,"Hair",charHair(0,coz),125)
 DrawBox(7,x,y+195,0,125)
 DrawOption(7,x,y+195,"Face",charFace(0,coz),125)
 DrawBox(8,x,y+225,0,125)
 DrawOption(8,x,y+225,"Body",charBody(0,coz),125)
 DrawBox(9,x,y+255,0,125)
 DrawOption(9,x,y+255,"Arms",charArms(0,coz),125)
 DrawBox(10,x,y+285,0,125)
 DrawOption(10,x,y+285,"Legs",charLegs(0,coz),125)
 ;----------------
 x=662 : y=315
 DrawBox(11,x,y,1,0)
 DrawOption(11,x,y,"COPY WRESTLING","",0)
 DrawBox(12,x,y+30,1,0)
 DrawOption(12,x,y+30,"COPY CASUAL","",0)
 DrawBox(13,x,y+60,1,0)
 DrawOption(13,x,y+60,"COPY REFEREE","",0)
 DrawBox(14,x,y+100,1,0)
 DrawOption(14,x,y+100,">>> NEXT >>>","",0)
 DrawBox(15,x,y+130,1,0)
 DrawOption(15,x,y+130,"<<< BACK <<<","",0)
 DrawBox(16,x,y+165,1,0)
 DrawOption(16,x,y+165,"SAVE & EXIT","",0)
 ;warnings
 If warnX>0 And warnY>0 Then Outline(warning$,warnX,warnY,0,0,0,200,100,100)
EndIf
;////////// MOVE DISPLAY //////////////////
If page=5
 x=80 : y=85
 DrawBox(1,x,y,0,125)
 DrawOption(1,x,y,"Upper Attack",punchName$(charPunch(0)),125)
 DrawBox(2,x,y+25,0,125)
 DrawOption(2,x,y+25,"Lower Attack",kickName$(charKick(0)),125)
 DrawBox(3,x,y+50,0,125)
 DrawOption(3,x,y+50,"Big Attack",bigName$(charBigAttack(0)),125)
 DrawBox(4,x,y+75,0,125)
 DrawOption(4,x,y+75,"Running Attack",runName$(charRunAttack(0)),125)
 DrawBox(5,x,y+100,0,125)
 DrawOption(5,x,y+100,"Flying Attack",flyName$(charFlyAttack(0)),125)
 DrawBox(6,x,y+130,0,125)
 DrawOption(6,x,y+130,"Stomp Attack",stompName$(charStomp(0)),125)
 DrawBox(7,x,y+155,0,125)
 DrawOption(7,x,y+155,"Crush Attack",crushName$(charCrush(0)),125)
 DrawBox(8,x,y+180,0,125)
 DrawOption(8,x,y+180,"Running Crush",rushName$(charRunCrush(0)),125)
 DrawBox(9,x,y+205,0,125)
 DrawOption(9,x,y+205,"Flying Crush",splashName$(charFlyCrush(0)),125)
 DrawBox(10,x,y+235,0,125)
 DrawOption(10,x,y+235,"Stance",stanceName$(charStance(0)),125)
 DrawBox(11,x,y+260,0,125)
 DrawOption(11,x,y+260,"Walk",walkName$(charWalk(0)),125)
 DrawBox(12,x,y+285,0,125)
 DrawOption(12,x,y+285,"Taunt",tauntName$(charTaunt(0)),125)
 DrawBox(13,x,y+310,0,125)
 DrawOption(13,x,y+310,"Special Taunt",tauntName$(charTauntX(0)),125)
 DrawBox(14,x,y+340,0,125)
 DrawOption(14,x,y+340,"Head Submission A",hsubName$(charHeadSubA(0)),125)
 DrawBox(15,x,y+365,0,125)
 DrawOption(15,x,y+365,"Head Submission B",hsubName$(charHeadSubB(0)),125)
 DrawBox(16,x,y+390,0,125)
 DrawOption(16,x,y+390,"Leg Submission A",lsubName$(charLegSubA(0)),125)
 DrawBox(17,x,y+415,0,125)
 DrawOption(17,x,y+415,"Leg Submission B",lsubName$(charLegSubB(0)),125)
 ;------------------------------
 x=600 : y=85
 DrawBox(18,x,y,0,125)
 DrawOption(18,x,y,"Move A Centre",movName$(charMovA(0)),125)
 DrawBox(19,x,y+25,0,125)
 DrawOption(19,x,y+25,"Move A Up",movName$(charMovAUp(0)),125)
 DrawBox(20,x,y+50,0,125)
 DrawOption(20,x,y+50,"Move A Down",movName$(charMovADown(0)),125)
 DrawBox(21,x,y+75,0,125)
 DrawOption(21,x,y+75,"Move A Side",movName$(charMovASide(0)),125)
 DrawBox(22,x,y+105,0,125)
 DrawOption(22,x,y+105,"Move B Centre",movName$(charMovB(0)),125)
 DrawBox(23,x,y+130,0,125)
 DrawOption(23,x,y+130,"Move B Up",movName$(charMovBUp(0)),125)
 DrawBox(24,x,y+155,0,125)
 DrawOption(24,x,y+155,"Move B Down",movName$(charMovBDown(0)),125)
 DrawBox(25,x,y+180,0,125)
 DrawOption(25,x,y+180,"Move B Side",movName$(charMovBSide(0)),125)
 DrawBox(26,x,y+210,0,125)
 DrawOption(26,x,y+210,"Move C Centre",movName$(charMovC(0)),125)
 DrawBox(27,x,y+235,0,125)
 DrawOption(27,x,y+235,"Move C Up",movName$(charMovCUp(0)),125)
 DrawBox(28,x,y+260,0,125)
 DrawOption(28,x,y+260,"Move C Down",movName$(charMovCDown(0)),125)
 DrawBox(29,x,y+285,0,125)
 DrawOption(29,x,y+285,"Move C Side",movName$(charMovCSide(0)),125)
 DrawBox(30,x,y+315,0,125)
 DrawOption(30,x,y+315,"Momentum Move",movName$(charMovWhip(0)),125)
 DrawBox(31,x,y+345,0,125)
 DrawOption(31,x,y+345,"Special Move",movName$(charMovX(0)),125)
 DrawBox(32,x+62,y+380,1,0)
 DrawOption(32,x+62,y+380,">>> ATTRIBUTES >>>","",0)
 DrawBox(33,x+62,y+410,1,0)
 DrawOption(33,x+62,y+410,"<<< COSTUMES <<<","",0)
 DrawBox(34,x+62,y+445,1,0)
 DrawOption(34,x+62,y+445,"SAVE & EXIT","",0)
 ;warnings
 If warnX>0 And warnY>0 Then Outline(warning$,warnX,warnY,0,0,0,100,100,200)
EndIf
;inst
SetFont font1
Outline("UP/DOWN=Select option, LEFT/RIGHT=Change value, SPACE=Randomize,",400,570,0,0,0,150,0,0)
Outline("BACKSPACE=Revert, ENTER=Proceed, ESC=Exit",400,585,0,0,0,150,0,0)
If foc<>99 And MouseX()>270 And MouseX()<530 And MouseY()<540 Then Outline("(Click to examine...)",400,548,0,0,0,220,190,190)
;cursor
If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
DrawImage gCursor,MouseX()+10,MouseY()+9
EndIf ;--->>> if GO allows!!!

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
ClsColor 0,0,0
FreeEntity p(0)
FreeEntity light
FreeEntity cam
FreeEntity pic
If ChannelPlaying(chSample)=1 Then StopChannel chSample
;proceed to SAVE
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
If go=1
 Loader("Please Wait","Saving "+charName$(0))
 ;take photo
 photo=CreateImage(300,545)
 GrabImage photo,400,277
 MaskImage photo,25,5,5
 ;register portrait
 ScaleImage photo,0.23,0.23 
 SaveImage(photo,"data/portraits/photo"+saver+".bmp")
 charPhoto(saver)=LoadImage("data/portraits/photo"+saver+".bmp") 
 MaskImage charPhoto(saver),25,5,5
 ;confirm data
 charFed(0)=fed
 charFriend(0)=fedRoster(fed,charFriend(0))
 charEnemy(0)=fedRoster(fed,charEnemy(0))
 charManager(0)=fedRoster(fed,charManager(0))
 CopyChar(0,saver)
 If game=0 Then ResetOldValues(saver) : charArrived(saver)=1
 If screenAgenda=3 Then gamChar=saver
 ;increment roster
 If saver=no_chars+1
  no_chars=no_chars+1
  If no_chars>charLimit Then no_chars=charLimit
  fedSize(fed)=fedSize(fed)+1
  fedRoster(fed,fedSize(fed))=saver
  SaveFeds()
 EndIf
 ;update roster
 SaveChars()
EndIf
screen=7
If game=1 And screenAgenda=3
 If go=-1 Then screen=16
 If go=1 Then screen=13
EndIf
End Function 

;INITIALISE CREATION MODEL
Function InitModel(coz)
 ;sequences
 p(0)=LoadAnimMesh("model/bodies/body"+charModel(0,coz)+".3ds");0
 Seq(302)=LoadAnimSeq(p(0),"model/sequences/movement.3ds")
 For count=1 To no_stances
  GetStance(0,count,count)
 Next
 For count=21 To 20+no_walks
  GetWalk(0,count,count-20)
 Next
 PositionEntity p(0),0,-1,0
 ScaleEntity p(0),.4,.4,.4
 Animate p(0),1,0.1,Seq(charStance(0)),1
 GetLimbs(0)
End Function

;SAMPLE THEME SONG
Function TestTheme(char)
 ;check within limits
 If charTheme(char)<0 Then charTheme(char)=no_themes+20
 If charTheme(char)>no_themes+20 Then charTheme(char)=0
 If charThemePitch(char)<5000 Then charThemePitch(char)=5000
 If charThemePitch(char)>45000 Then charThemePitch(char)=45000
 ;skip to correct frequency
 If KeyDown(keyProceed)=0 And JoyDown(1)=0 Then FindFrequency(char)
 ;play channel
 If ChannelPlaying(chSong) Then StopChannel chSong
 If ChannelPlaying(chTheme) Then StopChannel chTheme
 PlayTheme(char)
End Function

;FIND DEFAULT THEME FREQUENCY
Function FindFrequency(char)
 charThemePitch(char)=8000
 If charTheme(char)=1 Then charThemePitch(char)=44100
 If charTheme(char)=27 Then charThemePitch(char)=11025
 If charTheme(char)=>35 Then charThemePitch(char)=22050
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

;CHECK CHARACTER STAT LIMITS
Function CheckStatLimits(char)
 If charHealth(char)>200 Then charHealth(char)=200
 If charHealth(char)<0 Then charHealth(char)=0
 If charAge(char)<13 Then charAge(char)=13
 If charAge(char)>120 Then charAge(char)=120
 If charHeight(char)<0 Then charHeight(char)=0
 If charHeight(char)>35 Then charHeight(char)=35
 ;-------
 If charPop(char)<1 Then charPop(char)=1
 If charPop(char)>99 Then charPop(char)=99
 If charStr(char)<1 Then charStr(char)=1
 If charStr(char)>99 Then charStr(char)=99
 If charSkl(char)<1 Then charSkl(char)=1
 If charSkl(char)>99 Then charSkl(char)=99
 If charAgl(char)<1 Then charAgl(char)=1
 If charAgl(char)>99 Then charAgl(char)=99
 If charStam(char)<1 Then charStam(char)=1
 If charStam(char)>99 Then charStam(char)=99
 If charCharm(char)<1 Then charCharm(char)=1
 If charCharm(char)>99 Then charCharm(char)=99
 If charTough(char)<1 Then charTough(char)=1
 If charTough(char)>99 Then charTough(char)=99
 If charHap(char)<1 Then charHap(char)=1
 If charHap(char)>99 Then charHap(char)=99
 If charRep(char)<1 Then charRep(char)=1
 If charRep(char)>99 Then charRep(char)=99
 ;---------
 If charHeel(char)<0 Then charHeel(char)=1
 If charHeel(char)>1 Then charHeel(char)=0
 If screen=2
  If charFriend(char)<0 Then charFriend(char)=fedSize(fed)
  If charFriend(char)>fedSize(fed) Then charFriend(char)=0
  If charEnemy(char)<0 Then charEnemy(char)=fedSize(fed)
  If charEnemy(char)>fedSize(fed) Then charEnemy(char)=0
  If charRealFriend(char)<0 Then charRealFriend(char)=no_chars
  If charRealFriend(char)>no_chars Then charRealFriend(char)=0
  If charRealEnemy(char)<0 Then charRealEnemy(char)=no_chars
  If charRealEnemy(char)>no_chars Then charRealEnemy(char)=0
  If charManager(char)<0 Then charManager(char)=fedSize(fed)
  If charManager(char)>fedSize(fed) Then charManager(char)=0
 EndIf
 ;--------
 If charTheme(char)<0 Then charTheme(char)=no_themes+20
 If charTheme(char)>no_themes+20 Then charTheme(char)=0
 If charThemePitch(char)<5000 Then charThemePitch(char)=5000
 If charThemePitch(char)>45000 Then charThemePitch(char)=45000
 If charLight(char)<0 Then charLight(char)=no_lights
 If charLight(char)>no_lights Then charLight(char)=0
 If charWeapon(char)<0 Then charWeapon(char)=weaps_available
 If charWeapon(char)>weaps_available Then charWeapon(char)=0
End Function

;CHECK CHARACTER COSTUME LIMITS
Function CheckCostumeLimits(char)
 For count=1 To 3
  If charModel(char,count)<1 Then charModel(char,count)=no_models
  If charModel(char,count)>no_models Then charModel(char,count)=1
  If charHairStyle(char,count)<0 Then charHairStyle(char,count)=no_hstyles
  If charHairStyle(char,count)>no_hstyles Then charHairStyle(char,count)=0
  ;----------------------------
  If charHat(char,count)<0 Then charHat(char,count)=no_hats
  If charHat(char,count)>no_hats Then charHat(char,count)=0
  If charHatR(char,count)<0 Then charHatR(char,count)=0
  If charHatR(char,count)>255 Then charHatR(char,count)=255
  If charHatG(char,count)<0 Then charHatG(char,count)=0
  If charHatG(char,count)>255 Then charHatG(char,count)=255
  If charHatB(char,count)<0 Then charHatB(char,count)=0
  If charHatB(char,count)>255 Then charHatB(char,count)=255
  ;----------------------------
  If charSpecs(char,count)<0 Then charSpecs(char,count)=no_specs
  If charSpecs(char,count)>no_specs Then charSpecs(char,count)=0
  If charSpecsR(char,count)<0 Then charSpecsR(char,count)=0
  If charSpecsR(char,count)>255 Then charSpecsR(char,count)=255
  If charSpecsG(char,count)<0 Then charSpecsG(char,count)=0
  If charSpecsG(char,count)>255 Then charSpecsG(char,count)=255
  If charSpecsB(char,count)<0 Then charSpecsB(char,count)=0
  If charSpecsB(char,count)>255 Then charSpecsB(char,count)=255
  ;----------------------------
  If charHair(char,count)<1 Then charHair(char,count)=no_hairs
  If charHair(char,count)>no_hairs Then charHair(char,count)=1
  If charHairR(char,count)<0 Then charHairR(char,count)=0
  If charHairR(char,count)>255 Then charHairR(char,count)=255
  If charHairG(char,count)<0 Then charHairG(char,count)=0
  If charHairG(char,count)>255 Then charHairG(char,count)=255
  If charHairB(char,count)<0 Then charHairB(char,count)=0
  If charHairB(char,count)>255 Then charHairB(char,count)=255
  ;----------------------------
  If charFace(char,count)<1 Then charFace(char,count)=no_faces
  If charFace(char,count)>no_faces Then charFace(char,count)=1
  If charFaceR(char,count)<0 Then charFaceR(char,count)=0
  If charFaceR(char,count)>255 Then charFaceR(char,count)=255
  If charFaceG(char,count)<0 Then charFaceG(char,count)=0
  If charFaceG(char,count)>255 Then charFaceG(char,count)=255
  If charFaceB(char,count)<0 Then charFaceB(char,count)=0
  If charFaceB(char,count)>255 Then charFaceB(char,count)=255
  ;----------------------------
  If charBody(char,count)<1 Then charBody(char,count)=no_bodies
  If charBody(char,count)>no_bodies Then charBody(char,count)=1
  If charBodyR(char,count)<0 Then charBodyR(char,count)=0
  If charBodyR(char,count)>255 Then charBodyR(char,count)=255
  If charBodyG(char,count)<0 Then charBodyG(char,count)=0
  If charBodyG(char,count)>255 Then charBodyG(char,count)=255
  If charBodyB(char,count)<0 Then charBodyB(char,count)=0
  If charBodyB(char,count)>255 Then charBodyB(char,count)=255
  ;----------------------------
  If charArms(char,count)<1 Then charArms(char,count)=no_arms
  If charArms(char,count)>no_arms Then charArms(char,count)=1
  If charArmsR(char,count)<0 Then charArmsR(char,count)=0
  If charArmsR(char,count)>255 Then charArmsR(char,count)=255
  If charArmsG(char,count)<0 Then charArmsG(char,count)=0
  If charArmsG(char,count)>255 Then charArmsG(char,count)=255
  If charArmsB(char,count)<0 Then charArmsB(char,count)=0
  If charArmsB(char,count)>255 Then charArmsB(char,count)=255
  ;----------------------------
  If charLegs(char,count)<1 Then charLegs(char,count)=no_legs
  If charLegs(char,count)>no_legs Then charLegs(char,count)=1
  If charLegsR(char,count)<0 Then charLegsR(char,count)=0
  If charLegsR(char,count)>255 Then charLegsR(char,count)=255
  If charLegsG(char,count)<0 Then charLegsG(char,count)=0
  If charLegsG(char,count)>255 Then charLegsG(char,count)=255
  If charLegsB(char,count)<0 Then charLegsB(char,count)=0
  If charLegsB(char,count)>255 Then charLegsB(char,count)=255
 Next
 ;disability check
 If charDisability(char)<0 Then charDisability(char)=no_disabilities
 If charDisability(char)>no_disabilities Then charDisability(char)=0
 ;make models/faces consistent
 For count=2 To 3
  If ModelType(charModel(char,count))<>ModelType(charModel(char,1)) Then charModel(char,count)=charModel(char,1)
  charHairStyle(char,count)=charHairStyle(char,1)
  charHair(char,count)=charHair(char,1)
  charHairR(char,count)=charHairR(char,1)
  charHairG(char,count)=charHairG(char,1)
  charHairB(char,count)=charHairB(char,1)
  charFace(char,count)=charFace(char,1)
  charFaceR(char,count)=charFaceR(char,1)
  charFaceG(char,count)=charFaceG(char,1)
  charFaceB(char,count)=charFaceB(char,1)
 Next
End Function

;CHECK CHARACTER MOVE LIMITS
Function CheckMoveLimits(char)
 ;----------------   
 If charPunch(char)<1 Then charPunch(char)=no_punches
 If charPunch(char)>no_punches Then charPunch(char)=1
 If charKick(char)<1 Then charKick(char)=no_kicks
 If charKick(char)>no_kicks Then charKick(char)=1
 If charBigAttack(char)<1 Then charBigAttack(char)=no_bigs
 If charBigAttack(char)>no_bigs Then charBigAttack(char)=1
 If charRunAttack(char)<1 Then charRunAttack(char)=no_runs
 If charRunAttack(char)>no_runs Then charRunAttack(char)=1 
 If charFlyAttack(char)<1 Then charFlyAttack(char)=no_flys
 If charFlyAttack(char)>no_flys Then charFlyAttack(char)=1 
 If charStomp(char)<1 Then charStomp(char)=no_stomps
 If charStomp(char)>no_stomps Then charStomp(char)=1	
 If charCrush(char)<1 Then charCrush(char)=no_crushes
 If charCrush(char)>no_crushes Then charCrush(char)=1
 If charRunCrush(char)<1 Then charRunCrush(char)=no_rushes
 If charRunCrush(char)>no_rushes Then charRunCrush(char)=1 
 If charFlyCrush(char)<1 Then charFlyCrush(char)=no_splashes
 If charFlyCrush(char)>no_splashes Then charFlyCrush(char)=1 	
 If charStance(char)<1 Then charStance(char)=no_stances
 If charStance(char)>no_stances Then charStance(char)=1
 If charWalk(char)<1 Then charWalk(char)=no_walks
 If charWalk(char)>no_walks Then charWalk(char)=1
 If charTaunt(char)<1 Then charTaunt(char)=no_taunts
 If charTaunt(char)>no_taunts Then charTaunt(char)=1
 If charTauntX(char)<1 Then charTauntX(char)=no_taunts
 If charTauntX(char)>no_taunts Then charTauntX(char)=1
 ;----------------
 If charHeadSubA(char)<0 Then charHeadSubA(char)=no_headsubs
 If charHeadSubA(char)>no_headsubs Then charHeadSubA(char)=0
 If charHeadSubB(char)<0 Then charHeadSubB(char)=no_headsubs
 If charHeadSubB(char)>no_headsubs Then charHeadSubB(char)=0
 If charLegSubA(char)<0 Then charLegSubA(char)=no_legsubs
 If charLegSubA(char)>no_legsubs Then charLegSubA(char)=0
 If charLegSubB(char)<0 Then charLegSubB(char)=no_legsubs
 If charLegSubB(char)>no_legsubs Then charLegSubB(char)=0
 ;---------------
 If charMovA(char)<0 Then charMovA(char)=no_moves
 If charMovA(char)>no_moves Then charMovA(char)=0
 If charMovAUp(char)<0 Then charMovAUp(char)=no_moves
 If charMovAUp(char)>no_moves Then charMovAUp(char)=0
 If charMovADown(char)<0 Then charMovADown(char)=no_moves
 If charMovADown(char)>no_moves Then charMovADown(char)=0
 If charMovASide(char)<0 Then charMovASide(char)=no_moves
 If charMovASide(char)>no_moves Then charMovASide(char)=0	
 If charMovB(char)<0 Then charMovB(char)=no_moves
 If charMovB(char)>no_moves Then charMovB(char)=0
 If charMovBUp(char)<0 Then charMovBUp(char)=no_moves
 If charMovBUp(char)>no_moves Then charMovBUp(char)=0
 If charMovBDown(char)<0 Then charMovBDown(char)=no_moves
 If charMovBDown(char)>no_moves Then charMovBDown(char)=0
 If charMovBSide(char)<0 Then charMovBSide(char)=no_moves
 If charMovBSide(char)>no_moves Then charMovBSide(char)=0	
 If charMovC(char)<0 Then charMovC(char)=no_moves
 If charMovC(char)>no_moves Then charMovC(char)=0
 If charMovCUp(char)<0 Then charMovCUp(char)=no_moves
 If charMovCUp(char)>no_moves Then charMovCUp(char)=0
 If charMovCDown(char)<0 Then charMovCDown(char)=no_moves
 If charMovCDown(char)>no_moves Then charMovCDown(char)=0
 If charMovCSide(char)<0 Then charMovCSide(char)=no_moves
 If charMovCSide(char)>no_moves Then charMovCSide(char)=0
 If charMovWhip(char)<3 Then charMovWhip(char)=no_moves
 If charMovWhip(char)>no_moves Then charMovWhip(char)=3
 If charMovX(char)<3 Then charMovX(char)=no_moves
 If charMovX(char)>no_moves Then charMovX(char)=3
End Function

;COPY CHARACTER DATA
Function CopyChar(source,target)
 ;attributes
 charName$(target)=charName$(source)
 charAge(target)=charAge(source)
 charHeight(target)=charHeight(source)
 charPop(target)=charPop(source)
 charStr(target)=charStr(source)
 charSkl(target)=charSkl(source)
 charAgl(target)=charAgl(source)
 charStam(target)=charStam(source)
 charCharm(target)=charCharm(source)
 charTough(target)=charTough(source)
 charHap(target)=charHap(source)
 charRep(target)=charRep(source)
 charHeel(target)=charHeel(source)
 charFriend(target)=charFriend(source)
 charEnemy(target)=charEnemy(source)
 charRealFriend(target)=charRealFriend(source)
 charRealEnemy(target)=charRealEnemy(source)
 charManager(target)=charManager(source)
 charTheme(target)=charTheme(source)
 charThemePitch(target)=charThemePitch(source)
 charLight(target)=charLight(source)
 charWeapon(target)=charWeapon(source)
 ;status
 If source>0
  charHealth(target)=200
  charInjured(target)=0
  charTraining(target)=0
  charVariable(target)=0
  charContract(target)=charContract(source)
  charSalary(target)=charSalary(source)
 EndIf
 ;costumes
 charDisability(target)=charDisability(source)
 For count=1 To 3
  charModel(target,count)=charModel(source,count)
  charHairStyle(target,count)=charHairStyle(source,count)
  charHat(target,count)=charHat(source,count)
  charHatR(target,count)=charHatR(source,count)
  charHatG(target,count)=charHatG(source,count)
  charHatB(target,count)=charHatB(source,count)
  charSpecs(target,count)=charSpecs(source,count)
  charSpecsR(target,count)=charSpecsR(source,count)
  charSpecsG(target,count)=charSpecsG(source,count)
  charSpecsB(target,count)=charSpecsB(source,count) 
  charHair(target,count)=charHair(source,count)
  charHairR(target,count)=charHairR(source,count)
  charHairG(target,count)=charHairG(source,count)
  charHairB(target,count)=charHairB(source,count)
  charFace(target,count)=charFace(source,count)
  charFaceR(target,count)=charFaceR(source,count)
  charFaceG(target,count)=charFaceG(source,count)
  charFaceB(target,count)=charFaceB(source,count)
  charBody(target,count)=charBody(source,count)
  charBodyR(target,count)=charBodyR(source,count)
  charBodyG(target,count)=charBodyG(source,count)
  charBodyB(target,count)=charBodyB(source,count)
  charArms(target,count)=charArms(source,count)
  charArmsR(target,count)=charArmsR(source,count)
  charArmsG(target,count)=charArmsG(source,count)
  charArmsB(target,count)=charArmsB(source,count)
  charLegs(target,count)=charLegs(source,count)
  charLegsR(target,count)=charLegsR(source,count)
  charLegsG(target,count)=charLegsG(source,count)
  charLegsB(target,count)=charLegsB(source,count)
 Next
 ;moves
 CopyMoves(source,target)
 ;reset stat record
 If source>0 Then ResetOldValues(target)
End Function

;CLONE MOVES
Function CopyMoves(source,target)
 charPunch(target)=charPunch(source)
 charKick(target)=charKick(source)
 charBigAttack(target)=charBigAttack(source)
 charRunAttack(target)=charRunAttack(source)
 charFlyAttack(target)=charFlyAttack(source)
 charStomp(target)=charStomp(source)
 charCrush(target)=charCrush(source)
 charRunCrush(target)=charRunCrush(source)
 charFlyCrush(target)=charFlyCrush(source)
 charStance(target)=charStance(source)
 charWalk(target)=charWalk(source)
 charTaunt(target)=charTaunt(source)
 charTauntX(target)=charTauntX(source)
 charHeadSubA(target)=charHeadSubA(source)
 charHeadSubB(target)=charHeadSubB(source)
 charLegSubA(target)=charLegSubA(source)
 charLegSubB(target)=charLegSubB(source)
 charMovA(target)=charMovA(source)
 charMovAUp(target)=charMovAUp(source)
 charMovADown(target)=charMovADown(source)
 charMovASide(target)=charMovASide(source)
 charMovB(target)=charMovB(source)
 charMovBUp(target)=charMovBUp(source)
 charMovBDown(target)=charMovBDown(source)
 charMovBSide(target)=charMovBSide(source)
 charMovC(target)=charMovC(source)
 charMovCUp(target)=charMovCUp(source)
 charMovCDown(target)=charMovCDown(source)
 charMovCSide(target)=charMovCSide(source)
 charMovWhip(target)=charMovWhip(source)
 charMovX(target)=charMovX(source)
End Function

;CLONE COSTUMES
Function CloneCostume(char,source,target)
 charModel(char,target)=charModel(char,source)
 charHairStyle(char,target)=charHairStyle(char,source)
 charHat(char,target)=charHat(char,source)
 charHatR(char,target)=charHatR(char,source)
 charHatG(char,target)=charHatG(char,source)
 charHatB(char,target)=charHatB(char,source)
 charSpecs(char,target)=charSpecs(char,source)
 charSpecsR(char,target)=charSpecsR(char,source)
 charSpecsG(char,target)=charSpecsG(char,source)
 charSpecsB(char,target)=charSpecsB(char,source) 
 charHair(char,target)=charHair(char,source)
 charHairR(char,target)=charHairR(char,source)
 charHairG(char,target)=charHairG(char,source)
 charHairB(char,target)=charHairB(char,source)
 charFace(char,target)=charFace(char,source)
 charFaceR(char,target)=charFaceR(char,source)
 charFaceG(char,target)=charFaceG(char,source)
 charFaceB(char,target)=charFaceB(char,source)
 charBody(char,target)=charBody(char,source)
 charBodyR(char,target)=charBodyR(char,source)
 charBodyG(char,target)=charBodyG(char,source)
 charBodyB(char,target)=charBodyB(char,source)
 charArms(char,target)=charArms(char,source)
 charArmsR(char,target)=charArmsR(char,source)
 charArmsG(char,target)=charArmsG(char,source)
 charArmsB(char,target)=charArmsB(char,source)
 charLegs(char,target)=charLegs(char,source)
 charLegsR(char,target)=charLegsR(char,source)
 charLegsG(char,target)=charLegsG(char,source)
 charLegsB(char,target)=charLegsB(char,source)
End Function

;IDENTIFY LIMBS
Function GetLimbs(cyc)
 pLimb(cyc,1)=FindChild(p(cyc),"Head")
 pLimb(cyc,2)=FindChild(p(cyc),"Hair")
 pLimb(cyc,3)=FindChild(p(cyc),"Neck")
 pLimb(cyc,4)=FindChild(p(cyc),"Body")
 pLimb(cyc,5)=FindChild(p(cyc),"Back")
 pLimb(cyc,6)=FindChild(p(cyc),"R_Bicep")
 pLimb(cyc,7)=FindChild(p(cyc),"L_Bicep")
 pLimb(cyc,8)=FindChild(p(cyc),"R_Arm")
 pLimb(cyc,9)=FindChild(p(cyc),"L_Arm")
 pLimb(cyc,10)=FindChild(p(cyc),"R_Hand")
 pLimb(cyc,11)=FindChild(p(cyc),"L_Hand")
 pLimb(cyc,12)=FindChild(p(cyc),"Hips")
 pLimb(cyc,13)=FindChild(p(cyc),"R_Thigh")
 pLimb(cyc,14)=FindChild(p(cyc),"L_Thigh")
 pLimb(cyc,15)=FindChild(p(cyc),"R_Leg")
 pLimb(cyc,16)=FindChild(p(cyc),"L_Leg")
 pLimb(cyc,17)=FindChild(p(cyc),"R_Foot")
 pLimb(cyc,18)=FindChild(p(cyc),"L_Foot")
 ;weapons
 pLimb(cyc,19)=FindChild(p(cyc),"twobyfour")
 pLimb(cyc,20)=FindChild(p(cyc),"bat")
 pLimb(cyc,21)=FindChild(p(cyc),"Game")
 pLimb(cyc,22)=FindChild(p(cyc),"Cane")
 pLimb(cyc,23)=FindChild(p(cyc),"Mic")
 pLimb(cyc,24)=FindChild(p(cyc),"TNT")
 pLimb(cyc,25)=FindChild(p(cyc),"Camera")
 pLimb(cyc,26)=FindChild(p(cyc),"Dagger")
 pLimb(cyc,27)=FindChild(p(cyc),"Sword")
 pLimb(cyc,28)=FindChild(p(cyc),"Hammer")
 pLimb(cyc,29)=FindChild(p(cyc),"Exting")
 pLimb(cyc,30)=FindChild(p(cyc),"Pipe")
 pLimb(cyc,31)=FindChild(p(cyc),"Bottle")
 pLimb(cyc,32)=FindChild(p(cyc),"Knucks")
 pLimb(cyc,33)=FindChild(p(cyc),"Glove")
 pLimb(cyc,34)=FindChild(p(cyc),"Case")
 pLimb(cyc,35)=FindChild(p(cyc),"Board")
 pLimb(cyc,36)=FindChild(p(cyc),"Bell")
 pLimb(cyc,37)=FindChild(p(cyc),"Belt")
End Function

;APPLY COSTUME CHOICE
Function ApplyCostume(cyc,char,coz)
 For limber=1 To 18
  ;face
  If limber=1 Or limber=3
   EntityColor pLimb(cyc,limber),charFaceR(char,coz),charFaceG(char,coz),charFaceB(char,coz)
   EntityTexture pLimb(cyc,limber),tFace(charFace(char,coz)),0,1
  EndIf
  ;body
  If limber=4 Or limber=5
   EntityColor pLimb(cyc,limber),charBodyR(char,coz),charBodyG(char,coz),charBodyB(char,coz)
   EntityTexture pLimb(cyc,limber),tBody(charBody(char,coz)),0,1
  EndIf
  ;arms
  If limber=>6 And limber=<11
   EntityColor pLimb(cyc,limber),charArmsR(char,coz),charArmsG(char,coz),charArmsB(char,coz)
   EntityTexture pLimb(cyc,limber),tArms(charArms(char,coz)),0,1
  EndIf
  ;legs
  If limber=>12 And limber=<18
   EntityColor pLimb(cyc,limber),charLegsR(char,coz),charLegsG(char,coz),charLegsB(char,coz)
   EntityTexture pLimb(cyc,limber),tLegs(charLegs(char,coz)),0,1
  EndIf
  If limber=>6 Then ShowEntity pLimb(cyc,limber)
  If screen<>3 Then pLimbIntact(cyc,limber)=1
 Next
 ;find disabilities
 If charDisability(char)=1 Then pLimbIntact(cyc,11)=0
 If charDisability(char)=2 Then pLimbIntact(cyc,11)=0 : pLimbIntact(cyc,9)=0
 If charDisability(char)=3 Then pLimbIntact(cyc,11)=0 : pLimbIntact(cyc,9)=0 : pLimbIntact(cyc,7)=0 
 If charDisability(char)=4
  pLimbIntact(cyc,10)=0 : pLimbIntact(cyc,8)=0 : pLimbIntact(cyc,6)=0 
  pLimbIntact(cyc,11)=0 : pLimbIntact(cyc,9)=0 : pLimbIntact(cyc,7)=0 
 EndIf
 If charDisability(char)=5 Then pLimbIntact(cyc,17)=0
 If charDisability(char)=6 Then pLimbIntact(cyc,18)=0 : pLimbIntact(cyc,16)=0
 If charDisability(char)=7 Then pLimbIntact(cyc,18)=0 : pLimbIntact(cyc,16)=0 : pLimbIntact(cyc,14)=0
 If charDisability(char)=8
  pLimbIntact(cyc,11)=0 : pLimbIntact(cyc,9)=0
  pLimbIntact(cyc,17)=0 : pLimbIntact(cyc,15)=0
 EndIf
 ;remove correct limbs
 For limber=6 To 18
  If pLimbIntact(cyc,limber)=0 Then HideEntity pLimb(cyc,limber)
 Next
End Function

;APPLY ACCESSORY CHOICES
Function GetAccessories(cyc,char,coz)
 ;HAIR
 EntityAlpha FindChild(p(cyc),"Hair"),0 : EntityAlpha FindChild(p(cyc),"H_Spiky"),0
 EntityAlpha FindChild(p(cyc),"H_Fringe"),0 : EntityAlpha FindChild(p(cyc),"H_Quiff"),0
 EntityAlpha FindChild(p(cyc),"H_Afro"),0 : EntityAlpha FindChild(p(cyc),"H_Full"),0
 EntityAlpha FindChild(p(cyc),"H_Mohawk"),0 : EntityAlpha FindChild(p(cyc),"H_Bald"),0
 EntityAlpha FindChild(p(cyc),"H_Recede"),0 : EntityAlpha FindChild(p(cyc),"H_Thick"),0
 EntityAlpha FindChild(p(cyc),"H_Pony"),0 : EntityAlpha FindChild(p(cyc),"LongHair"),0
 If charHairStyle(char,coz)=1 Then hairerA$="H_Bald" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char,coz)=2 Then hairerA$="H_Recede" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char,coz)=3 Then hairerA$="Hair" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char,coz)=4 Then hairerA$="H_Fringe" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char,coz)=5 Then hairerA$="H_Quiff" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char,coz)=6 Then hairerA$="H_Thick" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char,coz)=7 Then hairerA$="H_Afro" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char,coz)=8 Then hairerA$="H_Spiky" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char,coz)=9 Then hairerA$="H_Mohawk" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char,coz)=10 Then hairerA$="H_Full" : hairerB$="" : showA=1 : showB=0
 If charHairStyle(char,coz)=11 Then hairerA$="" : hairerB$="H_Pony" : showA=0 : showB=1
 If charHairStyle(char,coz)=12 Then hairerA$="H_Bald" : hairerB$="H_Pony" : showA=1 : showB=1
 If charHairStyle(char,coz)=13 Then hairerA$="H_Recede" : hairerB$="H_Pony" : showA=1 : showB=1
 If charHairStyle(char,coz)=14 Then hairerA$="Hair" : hairerB$="H_Pony" : showA=1 : showB=1
 If charHairStyle(char,coz)=15 Then hairerA$="H_Fringe" : hairerB$="H_Pony" : showA=1 : showB=1
 If charHairStyle(char,coz)=16 Then hairerA$="H_Quiff" : hairerB$="H_Pony" : showA=1 : showB=1
 If charHairStyle(char,coz)=17 Then hairerA$="H_Thick" : hairerB$="H_Pony" : showA=1 : showB=1
 If charHairStyle(char,coz)=18 Then hairerA$="H_Mohawk" : hairerB$="H_Pony" : showA=1 : showB=1
 If charHairStyle(char,coz)=19 Then hairerA$="" : hairerB$="LongHair" : showA=0 : showB=1
 If charHairStyle(char,coz)=20 Then hairerA$="H_Bald" : hairerB$="LongHair" : showA=1 : showB=1
 If charHairStyle(char,coz)=21 Then hairerA$="H_Recede" : hairerB$="LongHair" : showA=1 : showB=1
 If charHairStyle(char,coz)=22 Then hairerA$="Hair" : hairerB$="LongHair" : showA=1 : showB=1
 If charHairStyle(char,coz)=23 Then hairerA$="H_Fringe" : hairerB$="LongHair" : showA=1 : showB=1
 If charHairStyle(char,coz)=24 Then hairerA$="H_Quiff" : hairerB$="LongHair" : showA=1 : showB=1
 If charHairStyle(char,coz)=25 Then hairerA$="H_Thick" : hairerB$="LongHair" : showA=1 : showB=1
 If charHairStyle(char,coz)=26 Then hairerA$="H_Mohawk" : hairerB$="LongHair" : showA=1 : showB=1
 ;compose hair
 If charHairStyle(char,coz)>0
  If showA=1
   EntityAlpha FindChild(p(cyc),hairerA$),1 
   EntityColor FindChild(p(cyc),hairerA$),charHairR(char,coz),charHairG(char,coz),charHairB(char,coz)
   EntityTexture FindChild(p(cyc),hairerA$),tHair(charHair(char,coz)),0,1
  EndIf
  If showB=1
   EntityAlpha FindChild(p(cyc),hairerB$),1 
   EntityColor FindChild(p(cyc),hairerB$),charHairR(char,coz),charHairG(char,coz),charHairB(char,coz)
   EntityTexture FindChild(p(cyc),hairerB$),tHair(charHair(char,coz)),0,1
  EndIf
 EndIf
 ;HAT
 HideEntity FindChild(p(cyc),"Hat") : HideEntity FindChild(p(cyc),"Horns")
 HideEntity FindChild(p(cyc),"CapA") : HideEntity FindChild(p(cyc),"CapB")
 If charHat(char,coz)=1 ;coloured hat
  ShowEntity FindChild(p(cyc),"Hat")
  If tHatA>0 Then EntityTexture FindChild(p(cyc),"Hat"),tHatA
  EntityColor FindChild(p(cyc),"Hat"),charHatR(char,coz),charHatG(char,coz),charHatB(char,coz)
 EndIf
 If charHat(char,coz)=2 ;black cap forwards
  ShowEntity FindChild(p(cyc),"CapA")
  If tBlackCap>0 Then EntityTexture FindChild(p(cyc),"CapA"),tBlackCap
  EntityColor FindChild(p(cyc),"CapA"),255,255,255
 EndIf
 If charHat(char,coz)=3 ;generic cap forwards
  ShowEntity FindChild(p(cyc),"CapA")
  If tBlankCap>0 Then EntityTexture FindChild(p(cyc),"CapA"),tBlankCap
  EntityColor FindChild(p(cyc),"CapA"),charHatR(char,coz),charHatG(char,coz),charHatB(char,coz)
 EndIf
 If charHat(char,coz)=4 ;black cap backwards
  ShowEntity FindChild(p(cyc),"CapB")
  If tBlackCap>0 Then EntityTexture FindChild(p(cyc),"CapB"),tBlackCap
  EntityColor FindChild(p(cyc),"CapB"),255,255,255
 EndIf
 If charHat(char,coz)=5 ;generic cap backwards
  ShowEntity FindChild(p(cyc),"CapB")
  If tBlankCap>0 Then EntityTexture FindChild(p(cyc),"CapB"),tBlankCap
  EntityColor FindChild(p(cyc),"CapB"),charHatR(char,coz),charHatG(char,coz),charHatB(char,coz)
 EndIf
 If charHat(char,coz)=6 ;coloured horns
  ShowEntity FindChild(p(cyc),"Horns")
  EntityColor FindChild(p(cyc),"Horns"),charHatR(char,coz),charHatG(char,coz),charHatB(char,coz)
 EndIf
 If charHat(char,coz)=7 ;black fedora
  ShowEntity FindChild(p(cyc),"Hat")
  If tHatB>0 Then EntityTexture FindChild(p(cyc),"Hat"),tHatB
  EntityColor FindChild(p(cyc),"Hat"),charHatR(char,coz),charHatG(char,coz),charHatB(char,coz)
 EndIf
 ;SPECS
 HideEntity FindChild(p(cyc),"Specs") : HideEntity FindChild(p(cyc),"LensA") : HideEntity FindChild(p(cyc),"LensB")
 If charSpecs(char,coz)>0
  ShowEntity FindChild(p(cyc),"Specs") : ShowEntity FindChild(p(cyc),"LensA") : ShowEntity FindChild(p(cyc),"LensB")
  EntityShininess FindChild(p(cyc),"LensA"),1 : EntityShininess FindChild(p(cyc),"LensB"),1
  EntityColor FindChild(p(cyc),"Specs"),charSpecsR(char,coz),charSpecsG(char,coz),charSpecsB(char,coz)
  If charSpecs(char,coz)=1 ;glasses
   EntityColor FindChild(p(cyc),"LensA"),255,255,255 : EntityAlpha FindChild(p(cyc),"LensA"),0.35
   EntityColor FindChild(p(cyc),"LensB"),255,255,255 : EntityAlpha FindChild(p(cyc),"LensB"),0.35
  EndIf
  If charSpecs(char,coz)=2 ;lightly tinted glasses
   EntityColor FindChild(p(cyc),"LensA"),charSpecsR(char,coz),charSpecsG(char,coz),charSpecsB(char,coz) : EntityAlpha FindChild(p(cyc),"LensA"),0.35
   EntityColor FindChild(p(cyc),"LensB"),charSpecsR(char,coz),charSpecsG(char,coz),charSpecsB(char,coz) : EntityAlpha FindChild(p(cyc),"LensB"),0.35
  EndIf
  If charSpecs(char,coz)=3 ;heavily tinted glasses
   EntityColor FindChild(p(cyc),"Specs"),15,15,15
   EntityColor FindChild(p(cyc),"LensA"),charSpecsR(char,coz),charSpecsG(char,coz),charSpecsB(char,coz) : EntityAlpha FindChild(p(cyc),"LensA"),0.75
   EntityColor FindChild(p(cyc),"LensB"),charSpecsR(char,coz),charSpecsG(char,coz),charSpecsB(char,coz) : EntityAlpha FindChild(p(cyc),"LensB"),0.75
  EndIf
  If charSpecs(char,coz)=4 ;solid glasses
   EntityColor FindChild(p(cyc),"LensA"),charSpecsR(char,coz),charSpecsG(char,coz),charSpecsB(char,coz) : EntityAlpha FindChild(p(cyc),"LensA"),1
   EntityColor FindChild(p(cyc),"LensB"),charSpecsR(char,coz),charSpecsG(char,coz),charSpecsB(char,coz) : EntityAlpha FindChild(p(cyc),"LensB"),1
  EndIf
  If charSpecs(char,coz)=5 ;shades
   EntityColor FindChild(p(cyc),"LensA"),0,0,0 : EntityAlpha FindChild(p(cyc),"LensA"),0.9
   EntityColor FindChild(p(cyc),"LensB"),0,0,0 : EntityAlpha FindChild(p(cyc),"LensB"),0.9
  EndIf
 EndIf
End Function

;LOAD CHARACTERS
Function LoadChars()
 For loader=1 To no_chars
  If screen=4 Then filein=ReadFile("data/backup/player"+loader+".dat")
  If screen<>4 Then filein=ReadFile("data/player"+loader+".dat")
   ;attributes
   charName$(loader)=ReadString(filein)
   charAge(loader)=ReadInt(filein)
   charHeight(loader)=ReadInt(filein)
   charPop(loader)=ReadInt(filein)
   charStr(loader)=ReadInt(filein)
   charSkl(loader)=ReadInt(filein)
   charAgl(loader)=ReadInt(filein)
   charStam(loader)=ReadInt(filein)
   charTough(loader)=ReadInt(filein)
   charRep(loader)=ReadInt(filein)
   charHeel(loader)=ReadInt(filein)
   charFriend(loader)=ReadInt(filein)
   charEnemy(loader)=ReadInt(filein)
   charManager(loader)=ReadInt(filein)
   charTheme(loader)=ReadInt(filein)
   charThemePitch(loader)=ReadInt(filein)
   charLight(loader)=ReadInt(filein)
   charWeapon(loader)=ReadInt(filein)
   ;costumes
   For count=1 To 3
    charModel(loader,count)=ReadInt(filein)
    charHairStyle(loader,count)=ReadInt(filein)
    charHat(loader,count)=ReadInt(filein)
    charHatR(loader,count)=ReadInt(filein)
    charHatG(loader,count)=ReadInt(filein)
    charHatB(loader,count)=ReadInt(filein)
    charSpecs(loader,count)=ReadInt(filein)
    charSpecsR(loader,count)=ReadInt(filein)
    charSpecsG(loader,count)=ReadInt(filein)
    charSpecsB(loader,count)=ReadInt(filein)
    charHair(loader,count)=ReadInt(filein)
    charHairR(loader,count)=ReadInt(filein)
    charHairG(loader,count)=ReadInt(filein)
    charHairB(loader,count)=ReadInt(filein)
    charFace(loader,count)=ReadInt(filein)
    charFaceR(loader,count)=ReadInt(filein)
    charFaceG(loader,count)=ReadInt(filein)
    charFaceB(loader,count)=ReadInt(filein)
    charBody(loader,count)=ReadInt(filein)
    charBodyR(loader,count)=ReadInt(filein)
    charBodyG(loader,count)=ReadInt(filein)
    charBodyB(loader,count)=ReadInt(filein)
    charArms(loader,count)=ReadInt(filein)
    charArmsR(loader,count)=ReadInt(filein)
    charArmsG(loader,count)=ReadInt(filein)
    charArmsB(loader,count)=ReadInt(filein)
    charLegs(loader,count)=ReadInt(filein)
    charLegsR(loader,count)=ReadInt(filein)
    charLegsG(loader,count)=ReadInt(filein)
    charLegsB(loader,count)=ReadInt(filein)
   Next
   ;style
   charPunch(loader)=ReadInt(filein)
   charKick(loader)=ReadInt(filein)
   charBigAttack(loader)=ReadInt(filein)
   charRunAttack(loader)=ReadInt(filein)
   charFlyAttack(loader)=ReadInt(filein)
   charStomp(loader)=ReadInt(filein)
   charCrush(loader)=ReadInt(filein)
   charRunCrush(loader)=ReadInt(filein)
   charFlyCrush(loader)=ReadInt(filein)
   charStance(loader)=ReadInt(filein)
   charWalk(loader)=ReadInt(filein)
   charTaunt(loader)=ReadInt(filein)
   charTauntX(loader)=ReadInt(filein)
   charHeadSubA(loader)=ReadInt(filein)
   charHeadSubB(loader)=ReadInt(filein)
   charLegSubA(loader)=ReadInt(filein)
   charLegSubB(loader)=ReadInt(filein)
   charMovA(loader)=ReadInt(filein)
   charMovAUp(loader)=ReadInt(filein)
   charMovADown(loader)=ReadInt(filein)
   charMovASide(loader)=ReadInt(filein)
   charMovB(loader)=ReadInt(filein)
   charMovBUp(loader)=ReadInt(filein)
   charMovBDown(loader)=ReadInt(filein)
   charMovBSide(loader)=ReadInt(filein)
   charMovC(loader)=ReadInt(filein)
   charMovCUp(loader)=ReadInt(filein)
   charMovCDown(loader)=ReadInt(filein)
   charMovCSide(loader)=ReadInt(filein)
   charMovWhip(loader)=ReadInt(filein)
   charMovX(loader)=ReadInt(filein)
   ;additional
   charHealth(loader)=ReadInt(filein)
   charInjured(loader)=ReadInt(filein)
   charDisability(loader)=ReadInt(filein)
   ;additional
   charRealFriend(loader)=ReadInt(filein)
   charRealEnemy(loader)=ReadInt(filein)
   charCharm(loader)=ReadInt(filein)
   charHap(loader)=ReadInt(filein)
   charContract(loader)=ReadInt(filein)
   charSalary(loader)=ReadInt(filein)
   charTraining(loader)=ReadInt(filein)
   charVacant(loader)=ReadInt(filein)
   charArrived(loader)=ReadInt(filein)
   charWorked(loader)=ReadInt(filein)
   charVariable(loader)=ReadInt(filein)
   ;old values
   charOldPop(loader)=ReadInt(filein)
   charOldStr(loader)=ReadInt(filein)
   charOldSkl(loader)=ReadInt(filein)
   charOldAgl(loader)=ReadInt(filein)
   charOldStam(loader)=ReadInt(filein)
   charOldCharm(loader)=ReadInt(filein)
   charOldTough(loader)=ReadInt(filein)
   charOldHap(loader)=ReadInt(filein)
   charOldRep(loader)=ReadInt(filein)
   charOldInjured(loader)=ReadInt(filein)
   charOldVacant(loader)=ReadInt(filein)
  CloseFile(filein)
  ;avoid inconsistencies
  If charFriend(loader)=charEnemy(loader) Then charFriend(loader)=0
  If charEnemy(loader)=charManager(loader) Then charEnemy(loader)=0
  If charFriend(loader)=loader Then charFriend(loader)=0
  If charEnemy(loader)=loader Then charEnemy(loader)=0
  If charRealFriend(loader)=charRealEnemy(loader) Then charRealFriend(loader)=0
  If charRealFriend(loader)=loader Then charRealFriend(loader)=0
  If charRealEnemy(loader)=loader Then charRealEnemy(loader)=0
  If charManager(loader)=loader Then charManager(loader)=0 
  ;check stats
  CheckStatLimits(loader)
  CheckCostumeLimits(loader)
  CheckMoveLimits(loader)
  ;find federation
  For fedder=1 To no_feds
   For count=1 To fedSize(fedder)
    If fedRoster(fedder,count)=loader Then charFed(loader)=fedder
   Next
  Next
 Next
End Function

;SAVE CHARACTERS
Function SaveChars()
 For saver=1 To no_chars
  fileout=WriteFile("data/player"+saver+".dat")
   ;attributes
   WriteString fileout,charName$(saver)
   WriteInt fileout,charAge(saver)
   WriteInt fileout,charHeight(saver)
   WriteInt fileout,charPop(saver)
   WriteInt fileout,charStr(saver)
   WriteInt fileout,charSkl(saver)
   WriteInt fileout,charAgl(saver)
   WriteInt fileout,charStam(saver)
   WriteInt fileout,charTough(saver)
   WriteInt fileout,charRep(saver)
   WriteInt fileout,charHeel(saver)
   WriteInt fileout,charFriend(saver)
   WriteInt fileout,charEnemy(saver)
   WriteInt fileout,charManager(saver)
   WriteInt fileout,charTheme(saver)
   WriteInt fileout,charThemePitch(saver)
   WriteInt fileout,charLight(saver)
   WriteInt fileout,charWeapon(saver)
   ;costumes
   For count=1 To 3
    WriteInt fileout,charModel(saver,count)
    WriteInt fileout,charHairStyle(saver,count)
    WriteInt fileout,charHat(saver,count)
    WriteInt fileout,charHatR(saver,count)
    WriteInt fileout,charHatG(saver,count)
    WriteInt fileout,charHatB(saver,count)
    WriteInt fileout,charSpecs(saver,count)
    WriteInt fileout,charSpecsR(saver,count)
    WriteInt fileout,charSpecsG(saver,count)
    WriteInt fileout,charSpecsB(saver,count)
    WriteInt fileout,charHair(saver,count)
    WriteInt fileout,charHairR(saver,count)
    WriteInt fileout,charHairG(saver,count)
    WriteInt fileout,charHairB(saver,count)
    WriteInt fileout,charFace(saver,count)
    WriteInt fileout,charFaceR(saver,count)
    WriteInt fileout,charFaceG(saver,count)
    WriteInt fileout,charFaceB(saver,count)
    WriteInt fileout,charBody(saver,count)
    WriteInt fileout,charBodyR(saver,count)
    WriteInt fileout,charBodyG(saver,count)
    WriteInt fileout,charBodyB(saver,count)
    WriteInt fileout,charArms(saver,count)
    WriteInt fileout,charArmsR(saver,count)
    WriteInt fileout,charArmsG(saver,count)
    WriteInt fileout,charArmsB(saver,count)
    WriteInt fileout,charLegs(saver,count)
    WriteInt fileout,charLegsR(saver,count)
    WriteInt fileout,charLegsG(saver,count)
    WriteInt fileout,charLegsB(saver,count)
   Next
   ;style
   WriteInt fileout,charPunch(saver)
   WriteInt fileout,charKick(saver)
   WriteInt fileout,charBigAttack(saver)
   WriteInt fileout,charRunAttack(saver)
   WriteInt fileout,charFlyAttack(saver)
   WriteInt fileout,charStomp(saver)
   WriteInt fileout,charCrush(saver)
   WriteInt fileout,charRunCrush(saver)
   WriteInt fileout,charFlyCrush(saver)
   WriteInt fileout,charStance(saver)
   WriteInt fileout,charWalk(saver)
   WriteInt fileout,charTaunt(saver)
   WriteInt fileout,charTauntX(saver)
   WriteInt fileout,charHeadSubA(saver)
   WriteInt fileout,charHeadSubB(saver)
   WriteInt fileout,charLegSubA(saver)
   WriteInt fileout,charLegSubB(saver)
   WriteInt fileout,charMovA(saver)
   WriteInt fileout,charMovAUp(saver)
   WriteInt fileout,charMovADown(saver)
   WriteInt fileout,charMovASide(saver)
   WriteInt fileout,charMovB(saver)
   WriteInt fileout,charMovBUp(saver)
   WriteInt fileout,charMovBDown(saver)
   WriteInt fileout,charMovBSide(saver)
   WriteInt fileout,charMovC(saver)
   WriteInt fileout,charMovCUp(saver)
   WriteInt fileout,charMovCDown(saver)
   WriteInt fileout,charMovCSide(saver)
   WriteInt fileout,charMovWhip(saver)
   WriteInt fileout,charMovX(saver)
   ;additional
   WriteInt fileout,charHealth(saver)
   WriteInt fileout,charInjured(saver) 
   WriteInt fileout,charDisability(saver)
   ;additional
   WriteInt fileout,charRealFriend(saver)
   WriteInt fileout,charRealEnemy(saver)
   WriteInt fileout,charCharm(saver)
   WriteInt fileout,charHap(saver)
   WriteInt fileout,charContract(saver)
   WriteInt fileout,charSalary(saver)
   WriteInt fileout,charTraining(saver)
   WriteInt fileout,charVacant(saver)
   WriteInt fileout,charArrived(saver)
   WriteInt fileout,charWorked(saver)
   WriteInt fileout,charVariable(saver)
   ;old values
   WriteInt fileout,charOldPop(saver)
   WriteInt fileout,charOldStr(saver)
   WriteInt fileout,charOldSkl(saver)
   WriteInt fileout,charOldAgl(saver)
   WriteInt fileout,charOldStam(saver)
   WriteInt fileout,charOldCharm(saver)
   WriteInt fileout,charOldTough(saver)
   WriteInt fileout,charOldHap(saver)
   WriteInt fileout,charOldRep(saver)
   WriteInt fileout,charOldInjured(saver)
   WriteInt fileout,charOldVacant(saver)
  CloseFile(fileout)
 Next
End Function

;///////////// PROCESS ANIMATION SEQUENCES ///////////////////////////////////////
Function ProcessSequences(cyc)
 ;SOURCES
 Seq(300)=LoadAnimSeq(p(cyc),"model/moves/moves01_execute.3ds") ;moves1 executor
 Seq(301)=LoadAnimSeq(p(cyc),"model/moves/moves01_receive.3ds") ;moves1 receiver
 Seq(302)=LoadAnimSeq(p(cyc),"model/sequences/movement.3ds") ;movement
 Seq(303)=LoadAnimSeq(p(cyc),"model/sequences/attacks.3ds") ;attacks
 Seq(304)=LoadAnimSeq(p(cyc),"model/sequences/misc.3ds") ;misc
 Seq(305)=LoadAnimSeq(p(cyc),"model/sequences/taunts.3ds") ;taunts
 Seq(306)=LoadAnimSeq(p(cyc),"model/sequences/chairshots.3ds") ;chairshots
 Seq(307)=LoadAnimSeq(p(cyc),"model/sequences/running_attacks.3ds") ;running/flying attacks
 Seq(308)=LoadAnimSeq(p(cyc),"model/sequences/climbing.3ds") ;climbing/falling
 Seq(309)=LoadAnimSeq(p(cyc),"model/subs/legs_execute.3ds") ;leg hold executor
 Seq(310)=LoadAnimSeq(p(cyc),"model/subs/legs_receive.3ds") ;leg hold receiver
 Seq(311)=LoadAnimSeq(p(cyc),"model/subs/head_execute.3ds") ;head hold executor
 Seq(312)=LoadAnimSeq(p(cyc),"model/subs/head_receive.3ds") ;head hold receiver
 Seq(313)=LoadAnimSeq(p(cyc),"model/moves/moves02_execute.3ds") ;moves2 executor
 Seq(314)=LoadAnimSeq(p(cyc),"model/moves/moves02_receive.3ds") ;moves2 receiver
 ;EXTRACTIONS
 GetStance(cyc,1,charStance(pChar(cyc))) ;standing
 GetWalk(cyc,2,charWalk(pChar(cyc))) ;walking
 Seq(3)=ExtractAnimSeq(p(cyc),  0, 80,Seq(302)) ;run
 Seq(4)=ExtractAnimSeq(p(cyc),220,280,Seq(308)) ;climb onto item
 Seq(5)=ExtractAnimSeq(p(cyc),290,350,Seq(308)) ;climb off item
 GetPunch(cyc,6) ;upper attack
 Seq(7)=ExtractAnimSeq(p(cyc),840,915,Seq(304)) ;hurt face
 GetKick(cyc,8) ;lower attack
 Seq(9)=ExtractAnimSeq(p(cyc),565,625,Seq(308)) ;fall onto back
 Seq(10)=ExtractAnimSeq(p(cyc),625,665,Seq(308)) ;lying on back
 Seq(11)=ExtractAnimSeq(p(cyc),695,765,Seq(308)) ;get up off back
 Seq(12)=ExtractAnimSeq(p(cyc),925,990,Seq(304)) ;hurt body
 Seq(13)=ExtractAnimSeq(p(cyc),775,840,Seq(308)) ;fall onto front
 Seq(14)=ExtractAnimSeq(p(cyc),840,870,Seq(308)) ;lying on front
 Seq(15)=ExtractAnimSeq(p(cyc),910,975,Seq(308)) ;get up off front
 If charStomp(pChar(cyc))=1 Then Seq(16)=LoadAnimSeq(p(cyc),"model/stomp01.3ds") ;stomp
 If charStomp(pChar(cyc))=2 Then Seq(16)=ExtractAnimSeq(p(cyc),670,720,Seq(303)) ;kick stomp
 Seq(17)=ExtractAnimSeq(p(cyc),665,695,Seq(308)) ;hurt lying on back
 Seq(18)=ExtractAnimSeq(p(cyc),870,900,Seq(308)) ;hurt lying on front
 GetRunningAttack(cyc,19) ;running attack
 Seq(20)=ExtractAnimSeq(p(cyc),105,205,Seq(303)) ;grapple lunge
 Seq(21)=ExtractAnimSeq(p(cyc),  0, 40,Seq(304)) ;grappler
 Seq(22)=ExtractAnimSeq(p(cyc), 90,170,Seq(304)) ;grapple move
 If optMoveSet=0 Then Seq(23)=LoadAnimSeq(p(cyc),"model/moves/throwA.3ds");23
 If optMoveSet=0 Then Seq(24)=LoadAnimSeq(p(cyc),"model/moves/throwB.3ds");24
 If optMoveSet=0 Then Seq(25)=LoadAnimSeq(p(cyc),"model/moves/powerbombA.3ds");25
 If optMoveSet=0 Then Seq(26)=LoadAnimSeq(p(cyc),"model/moves/powerbombB.3ds");26
 Seq(27)=ExtractAnimSeq(p(cyc),180,260,Seq(304)) ;crouch (pick up)
 Seq(28)=ExtractAnimSeq(p(cyc),275,315,Seq(304)) ;squating crawl
 Seq(29)=ExtractAnimSeq(p(cyc),300,340,Seq(302)) ;hurt stood
 Seq(30)=ExtractAnimSeq(p(cyc),215,295,Seq(302)) ;hurt walk
 Seq(31)=ExtractAnimSeq(p(cyc),1040,1080,Seq(308)) ;roll onto stomach
 Seq(32)=ExtractAnimSeq(p(cyc),990,1030,Seq(308)) ;crawl
 Seq(33)=ExtractAnimSeq(p(cyc),430,470,Seq(302)) ;carry stood
 Seq(34)=ExtractAnimSeq(p(cyc),345,425,Seq(302)) ;carry walk
 Seq(35)=ExtractAnimSeq(p(cyc),560,600,Seq(302)) ;dazed stood
 Seq(36)=ExtractAnimSeq(p(cyc),475,555,Seq(302)) ;dazed walk
 GetBigAttack(cyc,37) ;Big attack
 GetFlyingAttack(cyc,38) ;flying attacks
 GetCrush(cyc,39) ;crush attack
 If optMoveSet=0 Then Seq(40)=LoadAnimSeq(p(cyc),"model/moves/spearA.3ds");40
 If optMoveSet=0 Then Seq(41)=LoadAnimSeq(p(cyc),"model/moves/spearB.3ds");41
 If optMoveSet=0 Then Seq(42)=LoadAnimSeq(p(cyc),"model/moves/headlockA.3ds");42
 If optMoveSet=0 Then Seq(43)=LoadAnimSeq(p(cyc),"model/moves/headlockB.3ds");43
 Seq(44)=ExtractAnimSeq(p(cyc),0,150,Seq(313)) ;press slam [execute]
 Seq(45)=ExtractAnimSeq(p(cyc),0,150,Seq(314)) ;press slam [receive]
 Seq(46)=ExtractAnimSeq(p(cyc),160,270,Seq(313)) ;body slam [execute]
 Seq(47)=ExtractAnimSeq(p(cyc),160,270,Seq(314)) ;body slam [receive]
 If optMoveSet=0 Then Seq(48)=LoadAnimSeq(p(cyc),"model/moves/backbodyA.3ds");48
 If optMoveSet=0 Then Seq(49)=LoadAnimSeq(p(cyc),"model/moves/backbodyB.3ds");49
 If optMoveSet=0 Then Seq(50)=LoadAnimSeq(p(cyc),"model/moves/pushA.3ds");50
 If optMoveSet=0 Then Seq(51)=LoadAnimSeq(p(cyc),"model/moves/pushB.3ds");51
 If optMoveSet=0 Then Seq(52)=LoadAnimSeq(p(cyc),"model/moves/headbuttA.3ds");53
 If optMoveSet=0 Then Seq(53)=LoadAnimSeq(p(cyc),"model/moves/headbuttB.3ds");54
 Seq(54)=ExtractAnimSeq(p(cyc),1100,1170,Seq(308)) ;great fall onto back
 Seq(55)=ExtractAnimSeq(p(cyc),1160,1200,Seq(308)) ;great bounce on back
 Seq(56)=ExtractAnimSeq(p(cyc),1210,1280,Seq(308)) ;great fall onto front
 Seq(57)=ExtractAnimSeq(p(cyc),1270,1310,Seq(308)) ;great bounce on front
 If optMoveSet=0 Then Seq(58)=LoadAnimSeq(p(cyc),"model/moves/stunnerA.3ds");58
 If optMoveSet=0 Then Seq(59)=LoadAnimSeq(p(cyc),"model/moves/stunnerB.3ds");59
 If optMoveSet=0 Then Seq(60)=LoadAnimSeq(p(cyc),"model/moves/groinkickA.3ds");60
 If optMoveSet=0 Then Seq(61)=LoadAnimSeq(p(cyc),"model/moves/groinkickB.3ds");61
 If optMoveSet=0 Then Seq(62)=LoadAnimSeq(p(cyc),"model/moves/snapmareA.3ds");62
 If optMoveSet=0 Then Seq(63)=LoadAnimSeq(p(cyc),"model/moves/snapmareB.3ds");63
 Seq(64)=ExtractAnimSeq(p(cyc),200,365,Seq(300)) ;belly suplex A
 Seq(65)=ExtractAnimSeq(p(cyc),200,365,Seq(301)) ;belly suplex B
 Seq(66)=ExtractAnimSeq(p(cyc),420,490,Seq(303)) ;tag
 Seq(67)=ExtractAnimSeq(p(cyc),  0,250,Seq(305)) ;ref declare
 GetTaunt(cyc,68,charTaunt(pChar(cyc))) ;regular taunt
 GetTaunt(cyc,69,charTauntX(pChar(cyc))) ;special taunt
 Seq(70)=ExtractAnimSeq(p(cyc),  0,190,Seq(300)) ;belly to bellyA
 Seq(71)=ExtractAnimSeq(p(cyc),  0,190,Seq(301)) ;belly to bellyB
 Seq(72)=ExtractAnimSeq(p(cyc),45,85,Seq(304)) ;grappled
 Seq(73)=ExtractAnimSeq(p(cyc),375,595,Seq(300)) ;DDT execute
 Seq(74)=ExtractAnimSeq(p(cyc),375,595,Seq(301)) ;DDT receive
 Seq(75)=ExtractAnimSeq(p(cyc),600,865,Seq(300)) ;hurricanranna execute
 Seq(76)=ExtractAnimSeq(p(cyc),600,865,Seq(301)) ;hurricanranna receive
 Seq(77)=ExtractAnimSeq(p(cyc),875,1090,Seq(300)) ;backbreaker execute
 Seq(78)=ExtractAnimSeq(p(cyc),875,1090,Seq(301)) ;backbreaker receive
 Seq(79)=LoadAnimSeq(p(cyc),"model/punch01.3ds") ;throw
 Seq(80)=ExtractAnimSeq(p(cyc),1100,1290,Seq(300)) ;powerslam execute
 Seq(81)=ExtractAnimSeq(p(cyc),1100,1290,Seq(301)) ;powerslam receive
 Seq(82)=ExtractAnimSeq(p(cyc),1295,1520,Seq(300)) ;MDKO execute
 Seq(83)=ExtractAnimSeq(p(cyc),1295,1520,Seq(301)) ;MDKO receive
 Seq(84)=ExtractAnimSeq(p(cyc),1525,1685,Seq(300)) ;throat toss execute
 Seq(85)=ExtractAnimSeq(p(cyc),1525,1685,Seq(301)) ;throat toss receive
 Seq(86)=ExtractAnimSeq(p(cyc),1695,1920,Seq(300)) ;chokeslam execute
 Seq(87)=ExtractAnimSeq(p(cyc),1695,1920,Seq(301)) ;chokeslam toss receive
 Seq(88)=ExtractAnimSeq(p(cyc),1925,2105,Seq(300)) ;quick chokeslam execute
 Seq(89)=ExtractAnimSeq(p(cyc),1925,2105,Seq(301)) ;quick chokeslam toss receive
 Seq(90)=ExtractAnimSeq(p(cyc),2110,2270,Seq(300)) ;trip execute
 Seq(91)=ExtractAnimSeq(p(cyc),2110,2270,Seq(301)) ;trip receive
 Seq(92)=ExtractAnimSeq(p(cyc),2275,2540,Seq(300)) ;slingshot execute
 Seq(93)=ExtractAnimSeq(p(cyc),2275,2540,Seq(301)) ;slingshot receive
 Seq(94)=ExtractAnimSeq(p(cyc),2545,2765,Seq(300)) ;side slam execute
 Seq(95)=ExtractAnimSeq(p(cyc),2545,2765,Seq(301)) ;side slam receive
 Seq(96)=ExtractAnimSeq(p(cyc),2770,2995,Seq(300)) ;bulldog execute
 Seq(97)=ExtractAnimSeq(p(cyc),2770,2995,Seq(301)) ;bulldog receive
 Seq(98)=ExtractAnimSeq(p(cyc),3000,3220,Seq(300)) ;kiss execute
 Seq(99)=ExtractAnimSeq(p(cyc),3000,3220,Seq(301)) ;kiss receive
 Seq(100)=ExtractAnimSeq(p(cyc),100,210,Seq(308)) ;climb out of ring
 Seq(101)=ExtractAnimSeq(p(cyc),0,100,Seq(308)) ;climb into ring
 Seq(102)=ExtractAnimSeq(p(cyc),360,500,Seq(308)) ;climb onto turnbuckle
 Seq(103)=ExtractAnimSeq(p(cyc),510,550,Seq(308)) ;perch on turnbuckle
 Seq(104)=ExtractAnimSeq(p(cyc),1335,1425,Seq(308)) ;move fall onto back
 Seq(105)=ExtractAnimSeq(p(cyc),1460,1550,Seq(308)) ;move fall onto front
 Seq(106)=ExtractAnimSeq(p(cyc),1570,1700,Seq(308)) ;knocked out of ring
 Seq(107)=ExtractAnimSeq(p(cyc),1720,1750,Seq(308)) ;hanging
 Seq(108)=ExtractAnimSeq(p(cyc),1765,1795,Seq(308)) ;climbing surface
 GetFlyingCrush(cyc,109,charFlyCrush(pChar(cyc))) ;flying crush
 ;whipping and throwing
 Seq(110)=ExtractAnimSeq(p(cyc),3230,3330,Seq(300)) ;throw into ring [execute]
 Seq(111)=ExtractAnimSeq(p(cyc),3230,3330,Seq(301)) ;throw into ring [receive]
 Seq(112)=ExtractAnimSeq(p(cyc),3340,3480,Seq(300)) ;throw out of ring [execute]
 Seq(113)=ExtractAnimSeq(p(cyc),3340,3480,Seq(301)) ;throw out of ring [receive]
 Seq(114)=ExtractAnimSeq(p(cyc),3490,3580,Seq(300)) ;irish whip [execute]
 Seq(115)=ExtractAnimSeq(p(cyc),3490,3580,Seq(301)) ;irish whip [receive]
 Seq(116)=ExtractAnimSeq(p(cyc),1125,1190,Seq(302)) ;irish whip turn
 ;LEG grappling
 Seq(117)=ExtractAnimSeq(p(cyc),0,30,Seq(309)) ;pick up legs [execute]
 Seq(118)=ExtractAnimSeq(p(cyc),0,30,Seq(310)) ;pick up legs [receive]
 Seq(119)=ExtractAnimSeq(p(cyc),30,60,Seq(309)) ;hold legs [execute]
 Seq(120)=ExtractAnimSeq(p(cyc),30,60,Seq(310)) ;hold legs [receive]
 Seq(121)=ExtractAnimSeq(p(cyc),70,155,Seq(309)) ;turn & grab legs [execute]
 Seq(122)=ExtractAnimSeq(p(cyc),70,155,Seq(310)) ;turn & grab legs [receive]
 Seq(123)=ExtractAnimSeq(p(cyc),160,200,Seq(309)) ;drag legs [execute]
 Seq(124)=ExtractAnimSeq(p(cyc),160,200,Seq(310)) ;drag legs [receive]
 Seq(125)=ExtractAnimSeq(p(cyc),200,235,Seq(309)) ;release legs [execute]
 Seq(126)=ExtractAnimSeq(p(cyc),200,235,Seq(310)) ;release legs [receive]
 Seq(127)=ExtractAnimSeq(p(cyc),245,325,Seq(309)) ;drag up by legs [execute]
 Seq(128)=ExtractAnimSeq(p(cyc),245,325,Seq(310)) ;drag up legs [receive]
 ;Sharpshooter
 Seq(129)=ExtractAnimSeq(p(cyc),340,485,Seq(309)) ;init Sharpshooter [execute]
 Seq(130)=ExtractAnimSeq(p(cyc),340,485,Seq(310)) ;init Sharpshooter [receive]
 Seq(131)=ExtractAnimSeq(p(cyc),485,540,Seq(309)) ;wrench Sharpshooter [execute]
 Seq(132)=ExtractAnimSeq(p(cyc),485,540,Seq(310)) ;wrench Sharpshooter [receive]
 ;HEAD grappling
 Seq(133)=ExtractAnimSeq(p(cyc),0,50,Seq(311)) ;pick up head [execute]
 Seq(134)=ExtractAnimSeq(p(cyc),0,50,Seq(312)) ;pick up head [receive]
 Seq(135)=ExtractAnimSeq(p(cyc),260,290,Seq(311)) ;hold head [execute]
 Seq(136)=ExtractAnimSeq(p(cyc),260,290,Seq(312)) ;hold head [receive]
 Seq(137)=ExtractAnimSeq(p(cyc),65,160,Seq(311)) ;turn & grab head [execute]
 Seq(138)=ExtractAnimSeq(p(cyc),65,160,Seq(312)) ;turn & grab head [receive]
 Seq(139)=ExtractAnimSeq(p(cyc),170,210,Seq(311)) ;drag head [execute]
 Seq(140)=ExtractAnimSeq(p(cyc),170,210,Seq(312)) ;drag head [receive]
 Seq(141)=ExtractAnimSeq(p(cyc),215,250,Seq(311)) ;release head [execute]
 Seq(142)=ExtractAnimSeq(p(cyc),215,250,Seq(312)) ;release head [receive]
 Seq(143)=ExtractAnimSeq(p(cyc),295,410,Seq(311)) ;drag up by head [execute]
 Seq(144)=ExtractAnimSeq(p(cyc),295,410,Seq(312)) ;drag up head [receive]
 ;Headlock
 Seq(145)=ExtractAnimSeq(p(cyc),420,455,Seq(311)) ;init headlock [execute]
 Seq(146)=ExtractAnimSeq(p(cyc),420,455,Seq(312)) ;init headlock [receive]
 Seq(147)=ExtractAnimSeq(p(cyc),455,505,Seq(311)) ;wrench headlock [execute]
 Seq(148)=ExtractAnimSeq(p(cyc),455,505,Seq(312)) ;wrench headlock [receive]
 ;pinning & refereeing
 Seq(149)=ExtractAnimSeq(p(cyc),325,355,Seq(304)) ;initiate pin
 Seq(150)=ExtractAnimSeq(p(cyc),355,385,Seq(304)) ;pin loop
 Seq(151)=ExtractAnimSeq(p(cyc),395,435,Seq(304)) ;ref examine kneel down
 Seq(152)=ExtractAnimSeq(p(cyc),435,500,Seq(304)) ;ref examine loop
 Seq(153)=ExtractAnimSeq(p(cyc),505,565,Seq(304)) ;ref count
 ;throttle
 Seq(154)=ExtractAnimSeq(p(cyc),515,545,Seq(311)) ;init throttle [execute]
 Seq(155)=ExtractAnimSeq(p(cyc),515,545,Seq(312)) ;init throttle [receive]
 Seq(156)=ExtractAnimSeq(p(cyc),545,595,Seq(311)) ;wrench throttle [execute]
 Seq(157)=ExtractAnimSeq(p(cyc),545,595,Seq(312)) ;wrench throttle [receive]
 Seq(158)=ExtractAnimSeq(p(cyc),595,630,Seq(311)) ;release throttle [execute]
 Seq(159)=ExtractAnimSeq(p(cyc),595,630,Seq(312)) ;release throttle [receive]
 ;alternative pins
 Seq(160)=ExtractAnimSeq(p(cyc),575,605,Seq(304)) ;hook-leg pin loop
 Seq(161)=ExtractAnimSeq(p(cyc),1815,1845,Seq(308)) ;hook-leg pinned loop
 Seq(162)=ExtractAnimSeq(p(cyc),615,780,Seq(304)) ;exasperated pin release
 Seq(163)=ExtractAnimSeq(p(cyc),790,820,Seq(304)) ;hook-leg backwards pin loop
 ;tagging
 Seq(164)=ExtractAnimSeq(p(cyc),1855,1925,Seq(308)) ;climb out onto apron 
 Seq(165)=ExtractAnimSeq(p(cyc),1935,2013,Seq(308)) ;climb in from apron
 GetFlyingCrush(cyc,166,charRunCrush(pChar(cyc))) ;running crush
 Seq(167)=ExtractAnimSeq(p(cyc),940,985,Seq(303)) ;rising punch
 ;chairshots
 Seq(168)=ExtractAnimSeq(p(cyc),  0, 80,Seq(306)) ;chair run
 Seq(169)=ExtractAnimSeq(p(cyc), 90,170,Seq(306)) ;chair walk
 Seq(170)=ExtractAnimSeq(p(cyc),180,220,Seq(306)) ;chair stance
 Seq(171)=ExtractAnimSeq(p(cyc),230,295,Seq(306)) ;chair shot
 Seq(172)=ExtractAnimSeq(p(cyc),305,385,Seq(306)) ;chair ground shot
 Seq(173)=ExtractAnimSeq(p(cyc),1495,1535,Seq(305)) ;microphone speech
 ;suplex moves
 Seq(174)=ExtractAnimSeq(p(cyc),3595,3920,Seq(300)) ;stalling suplex A
 Seq(175)=ExtractAnimSeq(p(cyc),3595,3920,Seq(301)) ;stalling suplex B
 Seq(176)=ExtractAnimSeq(p(cyc),3930,4175,Seq(300)) ;regular suplex A
 Seq(177)=ExtractAnimSeq(p(cyc),3930,4175,Seq(301)) ;regular suplex B
 Seq(178)=ExtractAnimSeq(p(cyc),4185,4410,Seq(300)) ;snap suplex A
 Seq(179)=ExtractAnimSeq(p(cyc),4185,4410,Seq(301)) ;snap suplex B
 ;boston crab
 Seq(180)=ExtractAnimSeq(p(cyc),555,625,Seq(309)) ;init Boston Crab [execute]
 Seq(181)=ExtractAnimSeq(p(cyc),555,625,Seq(310)) ;init Boston Crab [receive]
 Seq(182)=ExtractAnimSeq(p(cyc),625,685,Seq(309)) ;wrench Boston Crab [execute]
 Seq(183)=ExtractAnimSeq(p(cyc),625,685,Seq(310)) ;wrench Boston Crab [receive]
 ;more moves
 Seq(184)=ExtractAnimSeq(p(cyc),4420,4745,Seq(300)) ;stalling brainbuster A
 Seq(185)=ExtractAnimSeq(p(cyc),4420,4745,Seq(301)) ;stalling brainbuster B
 Seq(186)=ExtractAnimSeq(p(cyc),4755,5005,Seq(300)) ;regular brainbuster A
 Seq(187)=ExtractAnimSeq(p(cyc),4755,5005,Seq(301)) ;regular brainbuster B
 Seq(188)=ExtractAnimSeq(p(cyc),5015,5295,Seq(300)) ;reverse suplex A
 Seq(189)=ExtractAnimSeq(p(cyc),5015,5295,Seq(301)) ;reverse suplex B
 ;half crab
 Seq(190)=ExtractAnimSeq(p(cyc),695,765,Seq(309)) ;init half crab [execute]
 Seq(191)=ExtractAnimSeq(p(cyc),695,765,Seq(310)) ;init half crab [receive]
 Seq(192)=ExtractAnimSeq(p(cyc),765,825,Seq(309)) ;wrench half crab [execute]
 Seq(193)=ExtractAnimSeq(p(cyc),765,825,Seq(310)) ;wrench half crab [receive]
 ;ankle lock
 Seq(194)=ExtractAnimSeq(p(cyc),835,900,Seq(309)) ;init ankle lock [execute]
 Seq(195)=ExtractAnimSeq(p(cyc),835,900,Seq(310)) ;init ankle lock [receive]
 Seq(196)=ExtractAnimSeq(p(cyc),900,955,Seq(309)) ;wrench ankle lock [execute]
 Seq(197)=ExtractAnimSeq(p(cyc),900,955,Seq(310)) ;wrench ankle lock [receive]
 ;more moves
 Seq(198)=ExtractAnimSeq(p(cyc),640,805,Seq(311)) ;head smash [execute]
 Seq(199)=ExtractAnimSeq(p(cyc),640,805,Seq(312)) ;head smash [receive]
 ;dragon sleeper
 Seq(200)=ExtractAnimSeq(p(cyc),815,845,Seq(311)) ;init dragon sleeper [execute]
 Seq(201)=ExtractAnimSeq(p(cyc),815,845,Seq(312)) ;init dragon sleeper [receive]
 Seq(202)=ExtractAnimSeq(p(cyc),845,890,Seq(311)) ;wrench dragon sleeper [execute]
 Seq(203)=ExtractAnimSeq(p(cyc),845,890,Seq(312)) ;wrench dragon sleeper [receive]
 ;more moves
 Seq(204)=ExtractAnimSeq(p(cyc),5300,5485,Seq(300)) ;rock bottom [execute]
 Seq(205)=ExtractAnimSeq(p(cyc),5300,5485,Seq(301)) ;rock bottom [receive]
 Seq(206)=ExtractAnimSeq(p(cyc),5495,5675,Seq(300)) ;pedigree [execute]
 Seq(207)=ExtractAnimSeq(p(cyc),5495,5675,Seq(301)) ;pedigree [receive]
 Seq(208)=ExtractAnimSeq(p(cyc),5680,5910,Seq(300)) ;jumping piledriver [execute]
 Seq(209)=ExtractAnimSeq(p(cyc),5680,5910,Seq(301)) ;jumping piledriver [receive]
 Seq(210)=ExtractAnimSeq(p(cyc),5920,6130,Seq(300)) ;piledriver [execute]
 Seq(211)=ExtractAnimSeq(p(cyc),5920,6130,Seq(301)) ;piledriver [receive]
 Seq(212)=ExtractAnimSeq(p(cyc),6140,6300,Seq(300)) ;german suplex [execute]
 Seq(213)=ExtractAnimSeq(p(cyc),6140,6300,Seq(301)) ;german suplex [receive]
 Seq(214)=ExtractAnimSeq(p(cyc),6310,6470,Seq(300)) ;back suplex [execute]
 Seq(215)=ExtractAnimSeq(p(cyc),6310,6470,Seq(301)) ;back suplex [receive]
 Seq(216)=ExtractAnimSeq(p(cyc),280,465,Seq(313)) ;gorilla slam [execute]
 Seq(217)=ExtractAnimSeq(p(cyc),280,465,Seq(314)) ;gorilla slam [receive]
 Seq(218)=ExtractAnimSeq(p(cyc),900,1180,Seq(311)) ;mounted punches [execute]
 Seq(219)=ExtractAnimSeq(p(cyc),900,1180,Seq(312)) ;mounted punches [receive]
 ;Figure 4
 Seq(220)=ExtractAnimSeq(p(cyc),960,1120,Seq(309)) ;init Figure4 [execute]
 Seq(221)=ExtractAnimSeq(p(cyc),960,1120,Seq(310)) ;init Figure4 [receive]
 Seq(222)=ExtractAnimSeq(p(cyc),1120,1160,Seq(309)) ;wrench Figure4 [execute]
 Seq(223)=ExtractAnimSeq(p(cyc),1120,1160,Seq(310)) ;wrench Figure4 [receive]
 ;Knee Twist
 Seq(224)=ExtractAnimSeq(p(cyc),960,1000,Seq(309)) ;init knee twist [execute]
 Seq(225)=ExtractAnimSeq(p(cyc),960,1000,Seq(310)) ;init knee twist [receive]
 Seq(226)=ExtractAnimSeq(p(cyc),1170,1205,Seq(309)) ;wrench knee twist [execute]
 Seq(227)=ExtractAnimSeq(p(cyc),1170,1205,Seq(310)) ;wrench knee twist [receive]
 Seq(228)=ExtractAnimSeq(p(cyc),1215,1355,Seq(309)) ;groin kick [execute]
 Seq(229)=ExtractAnimSeq(p(cyc),1215,1355,Seq(310)) ;groin kick [receive]
 ;more moves
 Seq(230)=ExtractAnimSeq(p(cyc),475,600,Seq(313)) ;samoan drop [execute]
 Seq(231)=ExtractAnimSeq(p(cyc),475,600,Seq(314)) ;samoan drop [receive]
 Seq(232)=ExtractAnimSeq(p(cyc),610,770,Seq(313)) ;death valley [execute]
 Seq(233)=ExtractAnimSeq(p(cyc),610,770,Seq(314)) ;death valley [receive]
 Seq(234)=ExtractAnimSeq(p(cyc),6480,6680,Seq(300)) ;atomic drop [execute]
 Seq(235)=ExtractAnimSeq(p(cyc),6480,6680,Seq(301)) ;atomic drop [receive]
 Seq(236)=ExtractAnimSeq(p(cyc),780,905,Seq(313)) ;spine buster [execute]
 Seq(237)=ExtractAnimSeq(p(cyc),780,905,Seq(314)) ;spine buster [receive]
 Seq(238)=ExtractAnimSeq(p(cyc),910,1020,Seq(313)) ;inverted atomic drop [execute]
 Seq(239)=ExtractAnimSeq(p(cyc),910,1020,Seq(314)) ;inverted atomic drop [receive]
 ;camel clutch
 Seq(240)=ExtractAnimSeq(p(cyc),1190,1260,Seq(311)) ;init camel clutch [execute]
 Seq(241)=ExtractAnimSeq(p(cyc),1190,1260,Seq(312)) ;init camel clutch [receive]
 Seq(242)=ExtractAnimSeq(p(cyc),1260,1305,Seq(311)) ;wrench camel clutch [execute]
 Seq(243)=ExtractAnimSeq(p(cyc),1260,1305,Seq(312)) ;wrench camel clutch [receive]
 ;more moves
 Seq(244)=ExtractAnimSeq(p(cyc),1030,1215,Seq(313)) ;tombstone [execute]
 Seq(245)=ExtractAnimSeq(p(cyc),1030,1215,Seq(314)) ;tombstone [receive]
 Seq(246)=ExtractAnimSeq(p(cyc),1225,1390,Seq(313)) ;shoulder slam [execute]
 Seq(247)=ExtractAnimSeq(p(cyc),1225,1390,Seq(314)) ;shoulder slam [receive]
 ;crossface
 Seq(248)=ExtractAnimSeq(p(cyc),1315,1390,Seq(311)) ;init crossface [execute]
 Seq(249)=ExtractAnimSeq(p(cyc),1315,1390,Seq(312)) ;init crossface [receive]
 Seq(250)=ExtractAnimSeq(p(cyc),1390,1440,Seq(311)) ;wrench crossface [execute]
 Seq(251)=ExtractAnimSeq(p(cyc),1390,1440,Seq(312)) ;wrench crossface [receive]
 ;more moves
 Seq(252)=ExtractAnimSeq(p(cyc),1400,1595,Seq(313)) ;shoulder breaker [execute]
 Seq(253)=ExtractAnimSeq(p(cyc),1400,1595,Seq(314)) ;shoulder breaker [receive]
 Seq(254)=ExtractAnimSeq(p(cyc),1605,1730,Seq(313)) ;headlock takedown [execute]
 Seq(255)=ExtractAnimSeq(p(cyc),1605,1730,Seq(314)) ;headlock takedown [receive]
 Seq(256)=ExtractAnimSeq(p(cyc),2400,2460,Seq(305)) ;speak without mic
 ;arm bar
 Seq(257)=ExtractAnimSeq(p(cyc),1450,1550,Seq(311)) ;init arm bar [execute]
 Seq(258)=ExtractAnimSeq(p(cyc),1450,1550,Seq(312)) ;init arm bar [receive]
 Seq(259)=ExtractAnimSeq(p(cyc),1550,1595,Seq(311)) ;wrench arm bar [execute]
 Seq(260)=ExtractAnimSeq(p(cyc),1550,1595,Seq(312)) ;wrench arm bar [receive]
 ;leg wrench
 Seq(261)=ExtractAnimSeq(p(cyc),1365,1450,Seq(309)) ;init leg wrench [execute]
 Seq(262)=ExtractAnimSeq(p(cyc),1365,1450,Seq(310)) ;init leg wrench [receive]
 Seq(263)=ExtractAnimSeq(p(cyc),1450,1495,Seq(309)) ;wrench leg wrench [execute]
 Seq(264)=ExtractAnimSeq(p(cyc),1450,1495,Seq(310)) ;wrench leg wrench [receive]
 ;more moves
 Seq(265)=ExtractAnimSeq(p(cyc),6700,6872,Seq(300)) ;swinging neckbreaker [execute]
 Seq(266)=ExtractAnimSeq(p(cyc),6700,6872,Seq(301)) ;swinging neckbreaker [receive]
 Seq(267)=ExtractAnimSeq(p(cyc),1740,1925,Seq(313)) ;neckbreaker [execute]
 Seq(268)=ExtractAnimSeq(p(cyc),1740,1925,Seq(314)) ;neckbreaker [receive]
 Seq(269)=ExtractAnimSeq(p(cyc),1935,2055,Seq(313)) ;legsweep [execute]
 Seq(270)=ExtractAnimSeq(p(cyc),1935,2055,Seq(314)) ;legsweep [receive]
 Seq(271)=ExtractAnimSeq(p(cyc),6885,7105,Seq(300)) ;sitting bomb [execute]
 Seq(272)=ExtractAnimSeq(p(cyc),6885,7105,Seq(301)) ;sitting bomb [receive]
 Seq(273)=ExtractAnimSeq(p(cyc),2065,2205,Seq(313)) ;tornade DDT [execute]
 Seq(274)=ExtractAnimSeq(p(cyc),2065,2205,Seq(314)) ;tornado DDT [receive]
 Seq(275)=ExtractAnimSeq(p(cyc),2215,2315,Seq(313)) ;quick DDT [execute]
 Seq(276)=ExtractAnimSeq(p(cyc),2215,2315,Seq(314)) ;quick DDT [receive]
 Seq(277)=ExtractAnimSeq(p(cyc),2325,2475,Seq(313)) ;reverse DDT [execute]
 Seq(278)=ExtractAnimSeq(p(cyc),2325,2475,Seq(314)) ;reverse DDT [receive]
 Seq(279)=ExtractAnimSeq(p(cyc),2485,2665,Seq(313)) ;head scissors [execute]
 Seq(280)=ExtractAnimSeq(p(cyc),2485,2665,Seq(314)) ;head scissors [receive]
 Seq(281)=ExtractAnimSeq(p(cyc),7115,7460,Seq(300)) ;Jackhammer [execute]
 Seq(282)=ExtractAnimSeq(p(cyc),7115,7460,Seq(301)) ;Jackhammer [receive]
 Seq(283)=ExtractAnimSeq(p(cyc),2675,2805,Seq(313)) ;Clothesline [execute]
 Seq(284)=ExtractAnimSeq(p(cyc),2675,2805,Seq(314)) ;Clothesline [receive]
 Seq(285)=ExtractAnimSeq(p(cyc),2815,2940,Seq(313)) ;hip toss [execute]
 Seq(286)=ExtractAnimSeq(p(cyc),2815,2940,Seq(314)) ;hip toss [receive]
 Seq(287)=ExtractAnimSeq(p(cyc),2950,3080,Seq(313)) ;leg takedown [execute]
 Seq(288)=ExtractAnimSeq(p(cyc),2950,3080,Seq(314)) ;leg takedown [receive]
 ;announcer anims
 If pJob(cyc)=4
  Seq(350)=ExtractAnimSeq(p(cyc),2085,2115,Seq(305)) ;sitting still
  Seq(351)=ExtractAnimSeq(p(cyc),4290,4320,Seq(305)) ;hands on desk
  Seq(352)=ExtractAnimSeq(p(cyc),4330,4360,Seq(305)) ;point from desk
  Seq(353)=ExtractAnimSeq(p(cyc),4370,4400,Seq(305)) ;bored
  Seq(354)=ExtractAnimSeq(p(cyc),4410,4440,Seq(305)) ;shocked
  Seq(355)=ExtractAnimSeq(p(cyc),4450,4480,Seq(305)) ;intent watching
 EndIf
End Function

;GET STANCE
Function GetStance(cyc,sq,choice)
 If choice=1 Then Seq(sq)=ExtractAnimSeq(p(cyc),170,210,Seq(302)) ;stood normal
 If choice=2 Then Seq(sq)=ExtractAnimSeq(p(cyc),690,730,Seq(302)) ;stood (boxer)
 If choice=3 Then Seq(sq)=ExtractAnimSeq(p(cyc),820,860,Seq(302)) ;stood (tall)
 If choice=4 Then Seq(sq)=ExtractAnimSeq(p(cyc),950,990,Seq(302)) ;stood (spastic)
 If choice=5 Then Seq(sq)=ExtractAnimSeq(p(cyc),1080,1120,Seq(302)) ;stood (ninja)
 If choice=6 Then Seq(sq)=ExtractAnimSeq(p(cyc),1300,1340,Seq(302)) ;relaxed
 If choice=7 Then Seq(sq)=ExtractAnimSeq(p(cyc),1350,1390,Seq(302)) ;fist
 If choice=8 Then Seq(sq)=ExtractAnimSeq(p(cyc),1400,1440,Seq(302)) ;nervous
End Function

;GET WALK
Function GetWalk(cyc,sq,choice)
 If choice=1 Then Seq(sq)=ExtractAnimSeq(p(cyc), 85,165,Seq(302)) ;walk normal
 If choice=2 Then Seq(sq)=ExtractAnimSeq(p(cyc),605,685,Seq(302)) ;walk (boxer)
 If choice=3 Then Seq(sq)=ExtractAnimSeq(p(cyc),735,815,Seq(302)) ;walk (tall)
 If choice=4 Then Seq(sq)=ExtractAnimSeq(p(cyc),865,945,Seq(302)) ;walk (spastic)
 If choice=5 Then Seq(sq)=ExtractAnimSeq(p(cyc),995,1075,Seq(302)) ;walk (ninja)
 If choice=6 Then Seq(sq)=ExtractAnimSeq(p(cyc),1200,1290,Seq(302)) ;swagger
End Function

;GET PUNCH
Function GetPunch(cyc,sq)
 If charPunch(pChar(cyc))=1 Then Seq(sq)=LoadAnimSeq(p(cyc),"model/punch01.3ds") ;normal
 If charPunch(pChar(cyc))=2 Then Seq(sq)=ExtractAnimSeq(p(cyc),420,490,Seq(303)) ;slap
 If charPunch(pChar(cyc))=3 Then Seq(sq)=ExtractAnimSeq(p(cyc),495,565,Seq(303)) ;jab
 If charPunch(pChar(cyc))=4 Then Seq(sq)=ExtractAnimSeq(p(cyc),1120,1190,Seq(303)) ;piston punch
 If charPunch(pChar(cyc))=5 Then Seq(sq)=ExtractAnimSeq(p(cyc),1290,1365,Seq(303)) ;chop
End Function

;GET KICK
Function GetKick(cyc,sq)
 If charKick(pChar(cyc))=1 Then Seq(sq)=LoadAnimSeq(p(cyc),"model/kick01.3ds") ;normal
 If charKick(pChar(cyc))=2 Then Seq(sq)=ExtractAnimSeq(p(cyc),570,665,Seq(303)) ;body punch
 If charKick(pChar(cyc))=3 Then Seq(sq)=ExtractAnimSeq(p(cyc),1915,1975,Seq(303)) ;side kick
End Function

;GET BIG ATTACK
Function GetBigAttack(cyc,sq)
 If charBigAttack(pChar(cyc))=1 Then Seq(sq)=ExtractAnimSeq(p(cyc),  0,100,Seq(303)) ;double axe handle
 If charBigAttack(pChar(cyc))=2 Then Seq(sq)=ExtractAnimSeq(p(cyc),210,310,Seq(303)) ;uppercut
 If charBigAttack(pChar(cyc))=3 Then Seq(sq)=ExtractAnimSeq(p(cyc),315,415,Seq(303)) ;kick
 If charBigAttack(pChar(cyc))=4 Then Seq(sq)=ExtractAnimSeq(p(cyc),190,305,Seq(307)) ;flying kick
 If charBigAttack(pChar(cyc))=5 Then Seq(sq)=ExtractAnimSeq(p(cyc),990,1115,Seq(303)) ;drop kick
 If charBigAttack(pChar(cyc))=6 Then Seq(sq)=ExtractAnimSeq(p(cyc),1195,1285,Seq(303)) ;tornado punch
 If charBigAttack(pChar(cyc))=7 Then Seq(sq)=ExtractAnimSeq(p(cyc),1500,1600,Seq(303)) ;diving lariat
 If charBigAttack(pChar(cyc))=8 Then Seq(sq)=ExtractAnimSeq(p(cyc),1605,1705,Seq(303)) ;body tackle
 If charBigAttack(pChar(cyc))=9 Then Seq(sq)=ExtractAnimSeq(p(cyc),1705,1775,Seq(303)) ;big boot
 If charBigAttack(pChar(cyc))=10 Then Seq(sq)=ExtractAnimSeq(p(cyc),1775,1915,Seq(303)) ;spinning heel
 If charBigAttack(pChar(cyc))=11 Then Seq(sq)=ExtractAnimSeq(p(cyc),1975,2130,Seq(303)) ;dragon punch
End Function

;GET RUNNING ATTACK
Function GetRunningAttack(cyc,sq)
 If charRunAttack(pChar(cyc))=1 Then Seq(sq)=ExtractAnimSeq(p(cyc),  0, 60,Seq(307)) ;running clothesline
 If charRunAttack(pChar(cyc))=2 Then Seq(sq)=ExtractAnimSeq(p(cyc), 65,120,Seq(307)) ;running forearm
 If charRunAttack(pChar(cyc))=3 Then Seq(sq)=ExtractAnimSeq(p(cyc),125,190,Seq(307)) ;running shoulder block
 If charRunAttack(pChar(cyc))=4 Then Seq(sq)=ExtractAnimSeq(p(cyc),190,305,Seq(307)) ;running flying kick
 If charRunAttack(pChar(cyc))=5 Then Seq(sq)=ExtractAnimSeq(p(cyc),990,1115,Seq(303)) ;drop kick
 If charRunAttack(pChar(cyc))=6 Then Seq(sq)=ExtractAnimSeq(p(cyc),1500,1600,Seq(303)) ;diving lariat
 If charRunAttack(pChar(cyc))=7 Then Seq(sq)=ExtractAnimSeq(p(cyc),1605,1705,Seq(303)) ;body tackle
 If charRunAttack(pChar(cyc))=8 Then Seq(sq)=ExtractAnimSeq(p(cyc),1775,1915,Seq(303)) ;spinning heel
End Function

;GET FLYING ATTACK
Function GetFlyingAttack(cyc,sq)
 If charFlyAttack(pChar(cyc))=1 Then Seq(sq)=ExtractAnimSeq(p(cyc),545,655,Seq(307)) ;flying clothesline
 If charFlyAttack(pChar(cyc))=2 Then Seq(sq)=ExtractAnimSeq(p(cyc),305,415,Seq(307)) ;flying axe handle
 If charFlyAttack(pChar(cyc))=3 Then Seq(sq)=ExtractAnimSeq(p(cyc),190,305,Seq(307)) ;flying kick
 If charFlyAttack(pChar(cyc))=4 Then Seq(sq)=ExtractAnimSeq(p(cyc),990,1115,Seq(303)) ;drop kick
 If charFlyAttack(pChar(cyc))=5 Then Seq(sq)=ExtractAnimSeq(p(cyc),1775,1915,Seq(303)) ;spinning heel 
End Function

;GET CRUSH ATTACK
Function GetCrush(cyc,sq)
 If charCrush(pChar(cyc))=1 Then Seq(sq)=LoadAnimSeq(p(cyc),"model/crushattack01.3ds") ;knee drop
 If charCrush(pChar(cyc))=2 Then Seq(sq)=ExtractAnimSeq(p(cyc),725,825,Seq(303)) ;fist
 If charCrush(pChar(cyc))=3 Then Seq(sq)=ExtractAnimSeq(p(cyc),830,930,Seq(303)) ;splash
 If charCrush(pChar(cyc))=4 Then Seq(sq)=ExtractAnimSeq(p(cyc),960,1070,Seq(307)) ;leg drop
 If charCrush(pChar(cyc))=5 Then Seq(sq)=ExtractAnimSeq(p(cyc),1370,1495,Seq(303)) ;elbow drop
End Function

;GET FLYING/RUNNING CRUSH SEQUENCE
Function GetFlyingCrush(cyc,sq,choice)
 If choice=1 Then Seq(sq)=ExtractAnimSeq(p(cyc),420,530,Seq(307)) ;splash
 If choice=2 Then Seq(sq)=ExtractAnimSeq(p(cyc),670,815,Seq(307)) ;swanton
 If choice=3 Then Seq(sq)=ExtractAnimSeq(p(cyc),825,950,Seq(307)) ;leg drop
 If choice=4 Then Seq(sq)=ExtractAnimSeq(p(cyc),1080,1200,Seq(307)) ;elbow drop
 If choice=5 Then Seq(sq)=ExtractAnimSeq(p(cyc),1210,1320,Seq(307)) ;450 splash
 If choice=6 Then Seq(sq)=ExtractAnimSeq(p(cyc),1330,1440,Seq(307)) ;big splash
 If choice=7 Then Seq(sq)=ExtractAnimSeq(p(cyc),1450,1565,Seq(307)) ;frog splash
 If choice=8 Then Seq(sq)=ExtractAnimSeq(p(cyc),1570,1715,Seq(307)) ;cannon ball
 If choice=9 Then Seq(sq)=ExtractAnimSeq(p(cyc),1720,1830,Seq(307)) ;shooting star
 If choice=10 Then Seq(sq)=ExtractAnimSeq(p(cyc),1840,1950,Seq(307)) ;moonsault
 If choice=11 Then Seq(sq)=ExtractAnimSeq(p(cyc),1960,2120,Seq(307)) ;knee drop
End Function

;GET TAUNT
Function GetTaunt(cyc,sq,choice)
 If choice=1 Then Seq(sq)=ExtractAnimSeq(p(cyc),  0,250,Seq(305)) ;taunt - ref declare
 If choice=2 Then Seq(sq)=ExtractAnimSeq(p(cyc), 10,130,Seq(305)) ;taunt - rule out wave
 If choice=3 Then Seq(sq)=ExtractAnimSeq(p(cyc),150,230,Seq(305)) ;taunt - ground point
 If choice=4 Then Seq(sq)=ExtractAnimSeq(p(cyc),255,370,Seq(305)) ;taunt - point
 If choice=5 Then Seq(sq)=ExtractAnimSeq(p(cyc),375,470,Seq(305)) ;taunt - hands on hips
 If choice=6 Then Seq(sq)=ExtractAnimSeq(p(cyc),475,620,Seq(305)) ;taunt - wave
 If choice=7 Then Seq(sq)=ExtractAnimSeq(p(cyc),625,760,Seq(305)) ;taunt - double wave
 If choice=8 Then Seq(sq)=ExtractAnimSeq(p(cyc),765,890,Seq(305)) ;taunt - come on!
 If choice=9 Then Seq(sq)=ExtractAnimSeq(p(cyc),895,1005,Seq(305)) ;taunt - Just bring it!
 If choice=10 Then Seq(sq)=ExtractAnimSeq(p(cyc),1010,1130,Seq(305)) ;taunt - calm down!
 If choice=11 Then Seq(sq)=ExtractAnimSeq(p(cyc),1135,1240,Seq(305)) ;taunt - exasperated
 If choice=12 Then Seq(sq)=ExtractAnimSeq(p(cyc),1245,1345,Seq(305)) ;taunt - shake fist
 If choice=13 Then Seq(sq)=ExtractAnimSeq(p(cyc),1350,1480,Seq(305)) ;taunt - look around
 If choice=14 Then Seq(sq)=ExtractAnimSeq(p(cyc),1545,1650,Seq(305)) ;taunt - raised arms
 If choice=15 Then Seq(sq)=ExtractAnimSeq(p(cyc),1650,1755,Seq(305)) ;taunt - one raised arm
 If choice=16 Then Seq(sq)=ExtractAnimSeq(p(cyc),1755,1855,Seq(305)) ;taunt - biceps
 If choice=17 Then Seq(sq)=ExtractAnimSeq(p(cyc),1855,1975,Seq(305)) ;taunt - cupped ear
 If choice=18 Then Seq(sq)=ExtractAnimSeq(p(cyc),1975,2075,Seq(305)) ;taunt - wristbands
 If choice=19 Then Seq(sq)=ExtractAnimSeq(p(cyc),2220,2270,Seq(305)) ;touch toes
 If choice=20 Then Seq(sq)=ExtractAnimSeq(p(cyc),2340,2390,Seq(305)) ;self abuse!
 If choice=21 Then Seq(sq)=ExtractAnimSeq(p(cyc),2400,2460,Seq(305)) ;trash talk
 If choice=22 Then Seq(sq)=ExtractAnimSeq(p(cyc),2465,2550,Seq(305)) ;crotch chop
 If choice=23 Then Seq(sq)=ExtractAnimSeq(p(cyc),2550,2650,Seq(305)) ;x signal
 If choice=24 Then Seq(sq)=ExtractAnimSeq(p(cyc),2650,2720,Seq(305)) ;salute
 If choice=25 Then Seq(sq)=ExtractAnimSeq(p(cyc),2720,2790,Seq(305)) ;hand on heart
 If choice=26 Then Seq(sq)=ExtractAnimSeq(p(cyc),2790,2910,Seq(305)) ;prayer
 If choice=27 Then Seq(sq)=ExtractAnimSeq(p(cyc),2910,3040,Seq(305)) ;beat chest
 If choice=28 Then Seq(sq)=ExtractAnimSeq(p(cyc),3040,3160,Seq(305)) ;strength from above
 If choice=29 Then Seq(sq)=ExtractAnimSeq(p(cyc),3160,3280,Seq(305)) ;arm pump
 If choice=30 Then Seq(sq)=ExtractAnimSeq(p(cyc),3280,3400,Seq(305)) ;emotional
 If choice=31 Then Seq(sq)=ExtractAnimSeq(p(cyc),3400,3480,Seq(305)) ;neck slice
 If choice=32 Then Seq(sq)=ExtractAnimSeq(p(cyc),3480,3570,Seq(305)) ;dance
 If choice=33 Then Seq(sq)=ExtractAnimSeq(p(cyc),3570,3710,Seq(305)) ;720 spin
 If choice=34 Then Seq(sq)=ExtractAnimSeq(p(cyc),3660,3710,Seq(305)) ;Invincible
 If choice=35 Then Seq(sq)=ExtractAnimSeq(p(cyc),3710,3815,Seq(305)) ;MJ kick
 If choice=36 Or choice=37 Then Seq(sq)=ExtractAnimSeq(p(cyc),3825,3885,Seq(305)) ;moonwalks
 If choice=38 Then Seq(sq)=ExtractAnimSeq(p(cyc),3910,3970,Seq(305)) ;side slide
 If choice=39 Then Seq(sq)=ExtractAnimSeq(p(cyc),3980,4155,Seq(305)) ;crossover spin
 If choice=40 Then Seq(sq)=ExtractAnimSeq(p(cyc),4170,4230,Seq(305)) ;fast feet
 If choice=41 Then Seq(sq)=ExtractAnimSeq(p(cyc),4530,4825,Seq(305)) ;midas touch
End Function