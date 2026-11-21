;//////////////////// MDICKIE SHOW CREATOR /////////////////////////////////////////////

;////////////////////// 3. CREATE /////////////////////////////
Function Create()
ChannelPitch chSong,20500
;LOADING
Loader()
;ENTITIES
cam=CreateCamera()
CameraViewport cam,0,0,GraphicsWidth(),GraphicsHeight()
PositionEntity cam,0,60,-60
camX#=0 : camY#=21 : camZ#=29
camXA#=9 : camYA#=180 : camZA#=0
camType=0
CameraClsColor cam,105,0,0

;load existing costume
If saver=<no_chars
 CopyChar(saver,0)
Else
 ;Initial guy
 charTex(0,1)=1
 charTex(0,2)=82
 charTex(0,3)=73
 charTex(0,4)=62
 charTex(0,5)=71
 charTex(0,6)=115
 charTex(0,7)=115
 charTex(0,8)=73
 charTex(0,9)=73
 charTex(0,10)=73
 charTex(0,11)=73
 charTex(0,12)=80
 charTex(0,13)=80
 charTex(0,14)=80
 charTex(0,15)=80
 charTex(0,16)=80
 charTex(0,17)=135
 charTex(0,18)=135
 ;colours
 For count=0 To 18
  charTexR(0,count)=255
  charTexG(0,count)=255
  charTexB(0,count)=255
 Next
 charName$(0)="New Guest" 
 charHair(0)=3
 charModel(0)=2
 charHat(0)=0
 charHatR(0)=255
 charHatG(0)=255
 charHatB(0)=255
 charSpecs(0)=0
 charSpecsR(0)=255
 charSpecsG(0)=255
 charSpecsB(0)=255
 charVoice(0)=22050
 ;move set
 charStr(0)=3
 charSkl(0)=3
 charAgl(0)=3
 charPunch(0)=1
 charKick(0)=1
 charBigAttack(0)=1
 charRunAttack(0)=1
 charFlyAttack(0)=4
 charStomp(0)=1
 charCrush(0)=1
 charStance(0)=1
 charWalk(0)=1
 charTaunt(0)=4
 charTauntX(0)=8
 charMovA(0)=4
 charMovAUp(0)=11
 charMovADown(0)=27
 charMovASide(0)=28
 charMovB(0)=12
 charMovBUp(0)=10
 charMovBDown(0)=22
 charMovBSide(0)=9
 charMovC(0)=8
 charMovCUp(0)=24
 charMovCDown(0)=19
 charMovCSide(0)=7
 charMovX(0)=18
EndIf
If charModel(0)<1 Then charModel(0)=1

;PLAYER
oldStance=charStance(0)
InitModel()

;light
light=CreateLight(1)
PositionEntity light,-20,10,30
AmbientLight 100,100,100
lightX#=0
lightY#=10
lightZ#=30

;Sprite
pic=CreateSprite()
ScaleSprite pic,6,6
PositionEntity pic,-18,24,0

;FPS
period=1000/FPS
time=MilliSecs()-period

;MAIN LOOP
go=0 : gotim=0 : foc=0 : page=1
While go=0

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
	 If KeyDown(keyEscape)
	  If page=2 And keytim=0 Then PlaySound sMenuBack : page=1 : gotim=0 : keytim=10 : foc=0
	  If page=1 And keytim=0 Then go=-1
	 EndIf
	 If KeyDown(keyProceed) Or JoyDown(1) 
	  If page=1 And foc=24 And keytim=0 Then PlaySound sMenuGo : page=2 : gotim=0 : keytim=10 : foc=27
	  If page=1 And foc=25 And keytim=0 Then go=1
	  If page=2 And foc=27 And keytim=0 Then PlaySound sMenuBack : page=1 : gotim=0 : keytim=10 : foc=24
	  If page=2 And foc=28 And keytim=0 Then go=1
	  If page=2 And foc=<26 Then foc=28 : keytim=10
	 EndIf
	EndIf
	
	;---------------- CONFIGURING PAGE 1 - APPEARANCE --------------------------
	If keytim=0 And page=1
	 ;limb select
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 If foc<0 Then foc=25
	 If foc>25 Then foc=0 
	 ;BODY PARTS
	 If foc=>1 And foc=<18
	  If KeyDown(57) Or JoyDown(2) Then charTex(0,foc)=Rnd(0,no_tex) : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(203) Or JoyXDir()=-1 Then charTex(0,foc)=charTex(0,foc)-1 : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Then charTex(0,foc)=charTex(0,foc)+1 : keytim=5 : PlaySound sMenuBrowse
	  If charTex(0,foc)<0 Then charTex(0,foc)=no_tex
	  If charTex(0,foc)>no_tex Then charTex(0,foc)=0
      ;shortcuts
      If KeyDown(2) Then charTex(0,foc)=1 : keytim=10 : PlaySound sMenuBrowse ;faces
      If KeyDown(3) Then charTex(0,foc)=36 : keytim=10 : PlaySound sMenuBrowse ;bodies
      If KeyDown(4) Then charTex(0,foc)=71 : keytim=10 : PlaySound sMenuBrowse ;solids
      If KeyDown(5) Then charTex(0,foc)=106 : keytim=10 : PlaySound sMenuBrowse ;mixes
      If KeyDown(6) Then charTex(0,foc)=146 : keytim=10 : PlaySound sMenuBrowse ;misc
	  ;colours
	  If KeyDown(14) Then charTexR(0,foc)=255 : charTexG(0,foc)=255 : charTexB(0,foc)=255 : keytim=10 : PlaySound sMenuBrowse
	  If KeyDown(16) Then charTexR(0,foc)=charTexR(0,foc)+10 : keytim=2
	  If KeyDown(30) Then charTexR(0,foc)=charTexR(0,foc)-10 : keytim=2
	  If KeyDown(17) Then charTexG(0,foc)=charTexG(0,foc)+10 : keytim=2
	  If KeyDown(31) Then charTexG(0,foc)=charTexG(0,foc)-10 : keytim=2
	  If KeyDown(18) Then charTexB(0,foc)=charTexB(0,foc)+10 : keytim=2
	  If KeyDown(32) Then charTexB(0,foc)=charTexB(0,foc)-10 : keytim=2
	  If KeyDown(19) Then charTexR(0,foc)=charTexR(0,foc)+10 : charTexG(0,foc)=charTexG(0,foc)+10 : charTexB(0,foc)=charTexB(0,foc)+10 : keytim=2
	  If KeyDown(33) Then charTexR(0,foc)=charTexR(0,foc)-10 : charTexG(0,foc)=charTexG(0,foc)-10 : charTexB(0,foc)=charTexB(0,foc)-10 : keytim=2
      If charTexR(0,foc)<0 Then charTexR(0,foc)=0
	  If charTexR(0,foc)>255 Then charTexR(0,foc)=255
	  If charTexG(0,foc)<0 Then charTexG(0,foc)=0
	  If charTexG(0,foc)>255 Then charTexG(0,foc)=255
	  If charTexB(0,foc)<0 Then charTexB(0,foc)=0
	  If charTexB(0,foc)>255 Then charTexB(0,foc)=255
	  ;clipboard
	  If KeyDown(54) Or JoyDown(4)
	    PlaySound sMenuSelect : keytim=6
		clipTex=charTex(0,foc)
		clipR=charTexR(0,foc)
		clipG=charTexG(0,foc)
		clipB=charTexB(0,foc)
	  EndIf
	  If KeyDown(157) Or JoyDown(5)
	    PlaySound sMenuSelect : keytim=6
		charTex(0,foc)=clipTex
		charTexR(0,foc)=clipR
		charTexG(0,foc)=clipG
		charTexB(0,foc)=clipB
	  EndIf
	  If KeyDown(keyProceed) Or JoyDown(1) Then foc=24 : keytim=10
	 EndIf
	 ;HAIR
	 If foc=19
	  If KeyDown(57) Or JoyDown(2) Then charHair(0)=Rnd(0,no_hairs) : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(203) Or JoyXDir()=-1 Then charHair(0)=charHair(0)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Then charHair(0)=charHair(0)+1 : keytim=6 : PlaySound sMenuBrowse
	  If charHair(0)<0 Then charHair(0)=no_hairs
	  If charHair(0)>no_hairs Then charHair(0)=0
	 EndIf
	 ;MODEL
	 If foc=20
	  If KeyDown(203) Or JoyXDir()=-1 Then charModel(0)=charModel(0)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Then charModel(0)=charModel(0)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Or JoyDown(2) Then charModel(0)=Rnd(1,no_models) : keytim=6 : PlaySound sMenuBrowse
	  If charModel(0)<1 Then charModel(0)=no_models
	  If charModel(0)>no_models Then charModel(0)=1
	  ;refresh model
	  If KeyDown(28) Or JoyDown(1)
	   keytim=10 : PlaySound sMenuGo
	   SetFont font3
       Outline("Reconstructing "+charName$(saver),400,300,255,100,0,0,0,0)
       Flip
	   FreeEntity p(0)
	   InitModel()
	  EndIf
	 EndIf
	 ;HAT
	 If foc=21
	  If KeyDown(203) Or JoyXDir()=-1 Then charHat(0)=charHat(0)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Then charHat(0)=charHat(0)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Or JoyDown(2) Then charHat(0)=Rnd(0,5) : keytim=6 : PlaySound sMenuBrowse
	  If charHat(0)<0 Then charHat(0)=5
	  If charHat(0)>5 Then charHat(0)=0
	  ;colours
	  If KeyDown(14) Then charHatR(0)=255 : charHatG(0)=255 : charHatB(0)=255 : keytim=10 : PlaySound sMenuBrowse
	  If KeyDown(16) Then charHatR(0)=charHatR(0)+10 : keytim=2
	  If KeyDown(30) Then charHatR(0)=charHatR(0)-10 : keytim=2
	  If KeyDown(17) Then charHatG(0)=charHatG(0)+10 : keytim=2
	  If KeyDown(31) Then charHatG(0)=charHatG(0)-10 : keytim=2
	  If KeyDown(18) Then charHatB(0)=charHatB(0)+10 : keytim=2
	  If KeyDown(32) Then charHatB(0)=charHatB(0)-10 : keytim=2
	  If KeyDown(19) Then charHatR(0)=charHatR(0)+10 : charHatG(0)=charHatG(0)+10 : charHatB(0)=charHatB(0)+10 : keytim=2
	  If KeyDown(33) Then charHatR(0)=charHatR(0)-10 : charHatG(0)=charHatG(0)-10 : charHatB(0)=charHatB(0)-10 : keytim=2
      If charHatR(0)<0 Then charHatR(0)=0
	  If charHatR(0)>255 Then charHatR(0)=255
	  If charHatG(0)<0 Then charHatG(0)=0
	  If charHatG(0)>255 Then charHatG(0)=255
	  If charHatB(0)<0 Then charHatB(0)=0
	  If charHatB(0)>255 Then charHatB(0)=255
	 EndIf
	 ;SPECS
	 If foc=22
	  If KeyDown(203) Or JoyXDir()=-1 Then charSpecs(0)=charSpecs(0)-1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Then charSpecs(0)=charSpecs(0)+1 : keytim=6 : PlaySound sMenuBrowse
	  If KeyDown(57) Or JoyDown(2) Then charSpecs(0)=Rnd(0,5) : keytim=6 : PlaySound sMenuBrowse
	  If charSpecs(0)<0 Then charSpecs(0)=5
	  If charSpecs(0)>5 Then charSpecs(0)=0
	  ;colours
	  If KeyDown(14) Then charSpecsR(0)=255 : charSpecsG(0)=255 : charSpecsB(0)=255 : keytim=10 : PlaySound sMenuBrowse
	  If KeyDown(16) Then charSpecsR(0)=charSpecsR(0)+10 : keytim=2
	  If KeyDown(30) Then charSpecsR(0)=charSpecsR(0)-10 : keytim=2
	  If KeyDown(17) Then charSpecsG(0)=charSpecsG(0)+10 : keytim=2
	  If KeyDown(31) Then charSpecsG(0)=charSpecsG(0)-10 : keytim=2
	  If KeyDown(18) Then charSpecsB(0)=charSpecsB(0)+10 : keytim=2
	  If KeyDown(32) Then charSpecsB(0)=charSpecsB(0)-10 : keytim=2
	  If KeyDown(19) Then charSpecsR(0)=charSpecsR(0)+10 : charSpecsG(0)=charSpecsG(0)+10 : charSpecsB(0)=charSpecsB(0)+10 : keytim=2
	  If KeyDown(33) Then charSpecsR(0)=charSpecsR(0)-10 : charSpecsG(0)=charSpecsG(0)-10 : charSpecsB(0)=charSpecsB(0)-10 : keytim=2
      If charSpecsR(0)<0 Then charSpecsR(0)=0
	  If charSpecsR(0)>255 Then charSpecsR(0)=255
	  If charSpecsG(0)<0 Then charSpecsG(0)=0
	  If charSpecsG(0)>255 Then charSpecsG(0)=255
	  If charSpecsB(0)<0 Then charSpecsB(0)=0
	  If charSpecsB(0)>255 Then charSpecsB(0)=255
	 EndIf
	 ;voice
	 If foc=23
	  If KeyDown(57) Or JoyDown(2) Then charVoice(0)=Rnd(18000,25000) : keytim=5 : PlaySound sMenuBrowse
	  If KeyDown(203) Or JoyXDir()=-1 Then charVoice(0)=charVoice(0)-50 : keytim=3 ;: PlaySound sMenuBrowse
	  If KeyDown(205) Or JoyXDir()=1 Then charVoice(0)=charVoice(0)+50 : keytim=3 ;: PlaySound sMenuBrowse
	  If charVoice(0)<16000 Then charVoice(0)=16000
	  If charVoice(0)>30000 Then charVoice(0)=30000
	 EndIf
	EndIf
	;---------------- CONFIGURING PAGE 2 - STYLES --------------------------
	If keytim=0 And page=2
	 ;browse
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6 : PlaySound sMenuSelect
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6 : PlaySound sMenuSelect
	 If foc<-1 Then foc=28
	 If foc>28 Then foc=-1 
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1
	  PlaySound sMenuBrowse : keytim=5
	  If foc=0 Then charStr(0)=charStr(0)-1
	  If foc=1 Then charSkl(0)=charSkl(0)-1
	  If foc=2 Then charAgl(0)=charAgl(0)-1
	  If foc=3 Then charPunch(0)=charPunch(0)-1
	  If foc=4 Then charKick(0)=charKick(0)-1
	  If foc=5 Then charBigAttack(0)=charBigAttack(0)-1
	  If foc=6 Then charRunAttack(0)=charRunAttack(0)-1
	  If foc=7 Then charFlyAttack(0)=charFlyAttack(0)-1
	  If foc=8 Then charStomp(0)=charStomp(0)-1
	  If foc=9 Then charCrush(0)=charCrush(0)-1
	  If foc=10 Then charStance(0)=charStance(0)-1
	  If foc=11 Then charWalk(0)=charWalk(0)-1
	  If foc=12 Then charTaunt(0)=charTaunt(0)-1
	  If foc=13 Then charTauntX(0)=charTauntX(0)-1
	  If foc=14 Then charMovA(0)=charMovA(0)-1
	  If foc=15 Then charMovAUp(0)=charMovAUp(0)-1
	  If foc=16 Then charMovADown(0)=charMovADown(0)-1
	  If foc=17 Then charMovASide(0)=charMovASide(0)-1
	  If foc=18 Then charMovB(0)=charMovB(0)-1
	  If foc=19 Then charMovBUp(0)=charMovBUp(0)-1
	  If foc=20 Then charMovBDown(0)=charMovBDown(0)-1
	  If foc=21 Then charMovBSide(0)=charMovBSide(0)-1
	  If foc=22 Then charMovC(0)=charMovC(0)-1
	  If foc=23 Then charMovCUp(0)=charMovCUp(0)-1
	  If foc=24 Then charMovCDown(0)=charMovCDown(0)-1
	  If foc=25 Then charMovCSide(0)=charMovCSide(0)-1
	  If foc=26 Then charMovX(0)=charMovX(0)-1
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1
	  PlaySound sMenuBrowse : keytim=5
	  If foc=0 Then charStr(0)=charStr(0)+1
	  If foc=1 Then charSkl(0)=charSkl(0)+1
	  If foc=2 Then charAgl(0)=charAgl(0)+1
	  If foc=3 Then charPunch(0)=charPunch(0)+1
	  If foc=4 Then charKick(0)=charKick(0)+1
	  If foc=5 Then charBigAttack(0)=charBigAttack(0)+1
	  If foc=6 Then charRunAttack(0)=charRunAttack(0)+1
	  If foc=7 Then charFlyAttack(0)=charFlyAttack(0)+1
	  If foc=8 Then charStomp(0)=charStomp(0)+1
	  If foc=9 Then charCrush(0)=charCrush(0)+1
	  If foc=10 Then charStance(0)=charStance(0)+1
	  If foc=11 Then charWalk(0)=charWalk(0)+1
	  If foc=12 Then charTaunt(0)=charTaunt(0)+1
	  If foc=13 Then charTauntX(0)=charTauntX(0)+1
	  If foc=14 Then charMovA(0)=charMovA(0)+1
	  If foc=15 Then charMovAUp(0)=charMovAUp(0)+1
	  If foc=16 Then charMovADown(0)=charMovADown(0)+1
	  If foc=17 Then charMovASide(0)=charMovASide(0)+1
	  If foc=18 Then charMovB(0)=charMovB(0)+1
	  If foc=19 Then charMovBUp(0)=charMovBUp(0)+1
	  If foc=20 Then charMovBDown(0)=charMovBDown(0)+1
	  If foc=21 Then charMovBSide(0)=charMovBSide(0)+1
	  If foc=22 Then charMovC(0)=charMovC(0)+1
	  If foc=23 Then charMovCUp(0)=charMovCUp(0)+1
	  If foc=24 Then charMovCDown(0)=charMovCDown(0)+1
	  If foc=25 Then charMovCSide(0)=charMovCSide(0)+1
	  If foc=26 Then charMovX(0)=charMovX(0)+1
	 EndIf
	 ;randomize
	 If KeyDown(57) Or JoyDown(2)
	  PlaySound sMenuBrowse : keytim=5
	  If foc=0 Then charStr(0)=Rnd(1,5)
	  If foc=1 Then charSkl(0)=Rnd(1,5)
	  If foc=2 Then charAgl(0)=Rnd(1,5)
	  If foc=3 Then charPunch(0)=Rnd(1,no_punches)
	  If foc=4 Then charKick(0)=Rnd(1,no_kicks)
	  If foc=5 Then charBigAttack(0)=Rnd(1,no_bigs)
	  If foc=6 Then charRunAttack(0)=Rnd(1,no_runs)
	  If foc=7 Then charFlyAttack(0)=Rnd(1,no_flys)
	  If foc=8 Then charStomp(0)=Rnd(1,no_stomps)
	  If foc=9 Then charCrush(0)=Rnd(1,no_crushes)
	  If foc=10 Then charStance(0)=Rnd(1,no_stances)
	  If foc=11 Then charWalk(0)=Rnd(1,no_walks)
	  If foc=12 Then charTaunt(0)=Rnd(1,no_taunts)
	  If foc=13 Then charTauntX(0)=Rnd(1,no_taunts)
	  If foc=14 Then charMovA(0)=Rnd(1,no_moves)
	  If foc=15 Then charMovAUp(0)=Rnd(1,no_moves)
	  If foc=16 Then charMovADown(0)=Rnd(1,no_moves)
	  If foc=17 Then charMovASide(0)=Rnd(1,no_moves)
	  If foc=18 Then charMovB(0)=Rnd(1,no_moves)
	  If foc=19 Then charMovBUp(0)=Rnd(1,no_moves)
	  If foc=20 Then charMovBDown(0)=Rnd(1,no_moves)
	  If foc=21 Then charMovBSide(0)=Rnd(1,no_moves)
	  If foc=22 Then charMovC(0)=Rnd(1,no_moves)
	  If foc=23 Then charMovCUp(0)=Rnd(1,no_moves)
	  If foc=24 Then charMovCDown(0)=Rnd(1,no_moves)
	  If foc=25 Then charMovCSide(0)=Rnd(1,no_moves)
	  If foc=26 Then charMovX(0)=Rnd(1,no_moves)
	 EndIf
	 ;revert
	 If KeyDown(14)
	  PlaySound sMenuSelect : keytim=10
	  If foc=0 Then charStr(0)=3
	  If foc=1 Then charSkl(0)=3
	  If foc=2 Then charAgl(0)=3
	  If foc=3 Then charPunch(0)=1
	  If foc=4 Then charKick(0)=1
	  If foc=5 Then charBigAttack(0)=1
	  If foc=6 Then charRunAttack(0)=1
      If foc=7 Then charFlyAttack(0)=1
	  If foc=8 Then charStomp(0)=1
	  If foc=9 Then charCrush(0)=1
	  If foc=10 Then charStance(0)=1
	  If foc=11 Then charWalk(0)=1
	  If foc=12 Then charTaunt(0)=1
	  If foc=13 Then charTauntX(0)=1
	  If foc=14 Then charMovA(0)=0
	  If foc=15 Then charMovAUp(0)=0
	  If foc=16 Then charMovADown(0)=0
	  If foc=17 Then charMovASide(0)=0
	  If foc=18 Then charMovB(0)=0
	  If foc=19 Then charMovBUp(0)=0
	  If foc=20 Then charMovBDown(0)=0
	  If foc=21 Then charMovBSide(0)=0
	  If foc=22 Then charMovC(0)=0
	  If foc=23 Then charMovCUp(0)=0
	  If foc=24 Then charMovCDown(0)=0
	  If foc=25 Then charMovCSide(0)=0
	  If foc=26 Then charMovX(0)=3
	 EndIf
	 ;normal move set
	 If KeyDown(50)
	  keytim=10 : PlaySound sMenuSelect
	  charMovA(0)=4 : charMovAUp(0)=11 : charMovADown(0)=27 : charMovASide(0)=28
 	  charMovB(0)=12 : charMovBUp(0)=10 : charMovBDown(0)=22 : charMovBSide(0)=9
      charMovC(0)=8 : charMovCUp(0)=24 : charMovCDown(0)=19 : charMovCSide(0)=7
      charMovX(0)=18
	 EndIf
	EndIf
	;limit checks
	CheckLimits(0)
	;trigger stance
	If charStance(0)<>oldStance Then Animate p(0),1,0.1,Seq(charStance(0)),1 : oldStance=charStance(0)
	;trigger voice
	If foc=23 And ChannelPlaying(chSample)=0 And page=1
	 LoopSound sSample
     chSample=PlaySound(sSample)
    EndIf
    If (foc<>23 Or page=2) And ChannelPlaying(chSample)=1 Then StopChannel chSample
    If foc=23 And page=1 Then ChannelVolume chSong,0.5 : ChannelPitch chSample,charVoice(0) Else ChannelVolume chSong,1
    If ChannelPlaying(chSample)=1
     randy=Rnd(0,2)
	 If randy=0 Then rando=Rnd(-1,3)
	 If rando<0 Then rando=0
	 EntityTexture pLimb(0,1),tSpeak(rando),0,4
	Else
	 EntityTexture pLimb(0,1),tSpeak(0),0,4
	EndIf
	
	;TURN MODEL
	TurnEntity p(0),0,MouseXSpeed()+360,0
	If KeyDown(51) Then TurnEntity p(0),0,-1,0
	If KeyDown(52) Then TurnEntity p(0),0,1,0
	
	;TEXTURE MODEL
	For limber=1 To 18
	  EntityTexture pLimb(0,limber),tex(charTex(0,limber)),0,1
	  EntityColor pLimb(0,limber),charTexR(0,limber),charTexG(0,limber),charTexB(0,limber) 
	  If charTex(0,limber)=0 Then EntityAlpha pLimb(0,limber),0 Else EntityAlpha pLimb(0,limber),1
	Next
	GetAccessories(0,0)
	;thumbnail
	If page=1 
	 ShowEntity pic
	 If foc>0 And foc=<18
	  EntityTexture pic,tex(charTex(0,foc)),0,1
      EntityColor pic,charTexR(0,foc),charTexG(0,foc),charTexB(0,foc)
	 Else
	  EntityTexture pic,tex(0),0,1
      EntityColor pic,255,255,255
	 EndIf 
	EndIf
	If page=2 Then HideEntity pic

	;CAMERA
	PositionEntity light,lightX#,lightY#,lightZ#
	PointEntity light,p(0)
	PointEntity cam,p(0)
	PositionEntity cam,camX#,camY#,camZ#
	RotateEntity cam,camXA#,camYA#,camZA#
	If go=1 Then CameraClsColor cam,25,5,5

UpdateWorld
Next
RenderWorld tween

;DrawImage gBumpz2,400,60
;enter name
If page=1 Then namer=0 
If page=2 Then namer=-1
If KeyDown(14) And keytim=0 And gotim>10 And foc=namer
  keytim=10
  Locate 100,25
  SetFont font1 : Color 255,230,0
  charName$(0)=Left$(Input$("Enter the name of this wrestler: "),16) 
EndIf
If foc=namer Then Color 155,0,0 Else Color 100,0,0
Rect 82,75,140,30,1
If foc=namer Then Color 255,0,0 Else Color 150,0,0
Rect 82,75,140,30,0
SetFont font2
If foc=namer Color 255,150,0 Else Color 155,155,155
Text 152,90,charName$(0),1,1
If foc=namer Then SetFont font1 : Outline("(Hold BACKSPACE to change)",152,115,0,0,0,200,200,220)
;///////////// APPEARANCE DISPLAY /////////////////
If page=1
 ;SetFont font3
 ;Outline("Appearance",400,40,250,100,0,40,20,20)
 ;color display
 x=650 : y=305
 DrawImage gColour,x+1,y+1
 SetFont font1
 If foc=>1 And foc=<18
  Color 255,0,0 : Text x-40,y,charTexR(0,foc),1,1
  Color 0,255,0 : Text x,y,charTexG(0,foc),1,1
  Color 0,0,255 : Text x+40,y,charTexB(0,foc),1,1
  DrawImage gShortcuts,400,45
 EndIf
 If foc=21
  Color 255,0,0 : Text x-40,y,charHatR(0),1,1
  Color 0,255,0 : Text x,y,charHatG(0),1,1
  Color 0,0,255 : Text x+40,y,charHatB(0),1,1
 EndIf
 If foc=22
  Color 255,0,0 : Text x-40,y,charSpecsR(0),1,1
  Color 0,255,0 : Text x,y,charSpecsG(0),1,1
  Color 0,0,255 : Text x+40,y,charSpecsB(0),1,1
 EndIf
 If foc=0 Or foc=19 Or foc=20 Or foc=23 Or foc=24 Or foc=25
  Color 255,0,0 : Text x-40,y,"???",1,1
  Color 0,255,0 : Text x,y,"???",1,1
  Color 0,0,255 : Text x+40,y,"???",1,1
 EndIf
 ;LIMB BOXES
 y=135
 For box=1 To 18
  ;left boxes
  x=130
  If foc=box Then Color 155,0,0 Else Color 100,0,0
  Rect x-50,y-8,100,17,1
  If foc=box Then Color 255,0,0 Else Color 150,0,0
  Rect x-50,y-8,100,17,0
  ;right boxes
  x=x+75
  If foc=box Then Color 60,60,60 Else Color 20,20,20
  Rect x-20,y-8,40,17,1
  If foc=box Then Color 150,150,150 Else Color 100,100,100
  Rect x-20,y-8,40,17,0
  ;text
  x=x-75
  If foc=box Color 255,150,0 Else Color 155,155,155
  Text x,y,textLimb$(box),1,1
  If foc=box Color 255,255,255 Else Color 155,155,155
  Text x+75,y,charTex(0,box),1,1
  y=y+21
 Next
 ;model
 x=595 : y=350
 DrawBox(19,x,y,60,1)
 If foc=19 Color 255,150,0 Else Color 155,155,155
 Text x,y,"Hairstyle",1,1
 If foc=19 Color 255,255,255 Else Color 155,155,155
 Text x+125,y,textHair$(charHair(0)),1,1
 DrawBox(20,x,y+20,60,1)
 If foc=20 Color 255,150,0 Else Color 155,155,155
 Text x,y+20,"Body",1,1
 If foc=20 Color 255,255,255 Else Color 155,155,155
 Text x+125,y+20,textModel$(charModel(0)),1,1
 If foc=20 Then Outline("(Press ENTER to apply)",x+50,y+35,0,0,0,200,200,220)
 DrawBox(21,x,y+55,60,1)
 If foc=21 Color 255,150,0 Else Color 155,155,155
 Text x,y+55,"Hat",1,1
 If foc=21 Color 255,255,255 Else Color 155,155,155
 Text x+125,y+55,textHat$(charHat(0)),1,1
 DrawBox(22,x,y+75,60,1)
 If foc=22 Color 255,150,0 Else Color 155,155,155
 Text x,y+75,"Specs",1,1
 If foc=22 Color 255,255,255 Else Color 155,155,155
 Text x+125,y+75,textSpecs$(charSpecs(0)),1,1
 DrawBox(23,x,y+105,60,1)
 If foc=23 Color 255,150,0 Else Color 155,155,155
 Text x,y+105,"Voice",1,1
 If foc=23 Color 255,255,255 Else Color 155,155,155
 Text x+125,y+105,GetFigure$(charVoice(0))+" kHz",1,1
 DrawBox(24,x+60,y+135,75,0)
 If foc=24 Color 255,150,0 Else Color 155,155,155
 Text x+60,y+135,">>> STYLE >>>",1,1
 DrawBox(25,x+60,y+160,75,0)
 If foc=25 Color 255,150,0 Else Color 155,155,155
 Text x+60,y+160,"SAVE & EXIT",1,1
 ;inst
 Outline("UP/DOWN=Select option, LEFT/RIGHT=Change value, SPACE=Randomize, MOUSE=Rotate model",400,570,0,0,0,150,0,0)
 Outline("1-5=Texture shortcuts, BACKSPACE=Default color, ENTER=Proceed, ESC=Exit",400,585,0,0,0,150,0,0)
EndIf
;////////// STYLE DISPLAY //////////////////
If page=2
 ;SetFont font3
 ;Outline("Style",400,40,250,100,0,40,20,20)
 ;left column
 SetFont font1
 y=145 : DrawBox(0,100,y,50,1)
 If foc=0 Color 255,150,0 Else Color 155,155,155
 Text 100,y,"Power",1,1
 If foc=0 Color 255,255,255 Else Color 155,155,155
 DrawImage gStar(charStr(0)),205,y-1 ;Text 205,y,charStr(0),1,1
 y=165 : DrawBox(1,100,y,50,1)
 If foc=1 Color 255,150,0 Else Color 155,155,155
 Text 100,y,"Skill",1,1
 If foc=1 Color 255,255,255 Else Color 155,155,155
 DrawImage gStar(charSkl(0)),205,y-1 ;Text 205,y,charSkl(0),1,1
 y=185 : DrawBox(2,100,y,50,1)
 If foc=2 Color 255,150,0 Else Color 155,155,155
 Text 100,y,"Agility",1,1
 If foc=2 Color 255,255,255 Else Color 155,155,155
 DrawImage gStar(charAgl(0)),205,y-1 ;Text 205,y,charAgl(0),1,1
 y=220 : DrawBox(3,100,y,50,1)
 If foc=3 Color 255,150,0 Else Color 155,155,155
 Text 100,y,"Upper Attack",1,1
 If foc=3 Color 255,255,255 Else Color 155,155,155
 Text 205,y,punchName$(charPunch(0)),1,1
 y=240 : DrawBox(4,100,y,50,1)
 If foc=4 Color 255,150,0 Else Color 155,155,155
 Text 100,y,"Lower Attack",1,1
 If foc=4 Color 255,255,255 Else Color 155,155,155
 Text 205,y,kickName$(charKick(0)),1,1
 y=265 : DrawBox(5,100,y,50,1)
 If foc=5 Color 255,150,0 Else Color 155,155,155
 Text 100,y,"Big Attack",1,1
 If foc=5 Color 255,255,255 Else Color 155,155,155
 Text 205,y,bigName$(charBigAttack(0)),1,1
 y=285 : DrawBox(6,100,y,50,1)
 If foc=6 Color 255,150,0 Else Color 155,155,155
 Text 100,y,"Run Attack",1,1
 If foc=6 Color 255,255,255 Else Color 155,155,155
 Text 205,y,runName$(charRunAttack(0)),1,1
 y=305 : DrawBox(7,100,y,50,1)
 If foc=7 Color 255,150,0 Else Color 155,155,155
 Text 100,y,"Flying Attack",1,1
 If foc=7 Color 255,255,255 Else Color 155,155,155
 Text 205,y,flyName$(charFlyAttack(0)),1,1
 y=330 : DrawBox(8,100,y,50,1)
 If foc=8 Color 255,150,0 Else Color 155,155,155
 Text 100,y,"Stomp Attack",1,1
 If foc=8 Color 255,255,255 Else Color 155,155,155
 Text 205,y,stompName$(charStomp(0)),1,1
 y=350 : DrawBox(9,100,y,50,1)
 If foc=9 Color 255,150,0 Else Color 155,155,155
 Text 100,y,"Crush Attack",1,1
 If foc=9 Color 255,255,255 Else Color 155,155,155
 Text 205,y,crushName$(charCrush(0)),1,1
 y=375 : DrawBox(10,100,y,50,1)
 If foc=10 Color 255,150,0 Else Color 155,155,155
 Text 100,y,"Stance",1,1
 If foc=10 Color 255,255,255 Else Color 155,155,155
 Text 205,y,stanceName$(charStance(0)),1,1
 y=395 : DrawBox(11,100,y,50,1)
 If foc=11 Color 255,150,0 Else Color 155,155,155
 Text 100,y,"Walk",1,1
 If foc=11 Color 255,255,255 Else Color 155,155,155
 Text 205,y,walkName$(charWalk(0)),1,1 
 y=420 : DrawBox(12,100,y,50,1)
 If foc=12 Color 255,150,0 Else Color 155,155,155
 Text 100,y,"Taunt",1,1
 If foc=12 Color 255,255,255 Else Color 155,155,155
 Text 205,y,tauntName$(charTaunt(0)),1,1
 y=440 : DrawBox(13,100,y,50,1)
 If foc=13 Color 255,150,0 Else Color 155,155,155
 Text 100,y,"Special Taunt",1,1
 If foc=13 Color 255,255,255 Else Color 155,155,155
 Text 205,y,tauntName$(charTauntX(0)),1,1
 ;right column
 y=125 : DrawBox(14,600,y,60,1)
 If foc=14 Color 255,150,0 Else Color 155,155,155
 Text 600,y,"Move A Centre",1,1
 If foc=14 Color 255,255,255 Else Color 155,155,155
 Text 725,y,movName$(charMovA(0)),1,1
 y=145 : DrawBox(15,600,y,60,1)
 If foc=15 Color 255,150,0 Else Color 155,155,155
 Text 600,y,"Move A Up",1,1
 If foc=15 Color 255,255,255 Else Color 155,155,155
 Text 725,y,movName$(charMovAUp(0)),1,1
 y=165 : DrawBox(16,600,y,60,1)
 If foc=16 Color 255,150,0 Else Color 155,155,155
 Text 600,y,"Move A Down",1,1
 If foc=16 Color 255,255,255 Else Color 155,155,155
 Text 725,y,movName$(charMovADown(0)),1,1
 y=185 : DrawBox(17,600,y,60,1)
 If foc=17 Color 255,150,0 Else Color 155,155,155
 Text 600,y,"Move A Side",1,1
 If foc=17 Color 255,255,255 Else Color 155,155,155
 Text 725,y,movName$(charMovASide(0)),1,1
 y=215 : DrawBox(18,600,y,60,1)
 If foc=18 Color 255,150,0 Else Color 155,155,155
 Text 600,y,"Move B Centre",1,1
 If foc=18 Color 255,255,255 Else Color 155,155,155
 Text 725,y,movName$(charMovB(0)),1,1
 y=235 : DrawBox(19,600,y,60,1)
 If foc=19 Color 255,150,0 Else Color 155,155,155
 Text 600,y,"Move B Up",1,1
 If foc=19 Color 255,255,255 Else Color 155,155,155
 Text 725,y,movName$(charMovBUp(0)),1,1
 y=255 : DrawBox(20,600,y,60,1)
 If foc=20 Color 255,150,0 Else Color 155,155,155
 Text 600,y,"Move B Down",1,1
 If foc=20 Color 255,255,255 Else Color 155,155,155
 Text 725,y,movName$(charMovBDown(0)),1,1
 y=275 : DrawBox(21,600,y,60,1)
 If foc=21 Color 255,150,0 Else Color 155,155,155
 Text 600,y,"Move B Side",1,1
 If foc=21 Color 255,255,255 Else Color 155,155,155
 Text 725,y,movName$(charMovBSide(0)),1,1
 y=305 : DrawBox(22,600,y,60,1)
 If foc=22 Color 255,150,0 Else Color 155,155,155
 Text 600,y,"Move C Centre",1,1
 If foc=22 Color 255,255,255 Else Color 155,155,155
 Text 725,y,movName$(charMovC(0)),1,1
 y=325 : DrawBox(23,600,y,60,1)
 If foc=23 Color 255,150,0 Else Color 155,155,155
 Text 600,y,"Move C Up",1,1
 If foc=23 Color 255,255,255 Else Color 155,155,155
 Text 725,y,movName$(charMovCUp(0)),1,1
 y=345 : DrawBox(24,600,y,60,1)
 If foc=24 Color 255,150,0 Else Color 155,155,155
 Text 600,y,"Move C Down",1,1
 If foc=24 Color 255,255,255 Else Color 155,155,155
 Text 725,y,movName$(charMovCDown(0)),1,1
 y=365 : DrawBox(25,600,y,60,1)
 If foc=25 Color 255,150,0 Else Color 155,155,155
 Text 600,y,"Move C Side",1,1
 If foc=25 Color 255,255,255 Else Color 155,155,155
 Text 725,y,movName$(charMovCSide(0)),1,1
 y=395 : DrawBox(26,600,y,60,1)
 If foc=26 Color 255,150,0 Else Color 155,155,155
 Text 600,y,"Special Move",1,1
 If foc=26 Color 255,255,255 Else Color 155,155,155
 Text 725,y,movName$(charMovX(0)),1,1
 y=430 : DrawBox(27,662,y,75,0)
 If foc=27 Color 255,150,0 Else Color 155,155,155
 Text 662,y,"<<< APPEARANCE <<<",1,1
 y=460 : DrawBox(28,662,y,75,0)
 If foc=28 Color 255,150,0 Else Color 155,155,155
 Text 662,y,"SAVE & EXIT",1,1
 ;inst
 Outline("UP/DOWN=Select option, LEFT/RIGHT=Change value, SPACE=Randomize, MOUSE=Rotate model",400,570,0,0,0,150,0,0)
 Outline("BACKSPACE=Revert, ENTER=Proceed, ESC=Exit",400,585,0,0,0,150,0,0)
EndIf

Flip
;screenshot (F12)
If KeyHit(88) Then GetShot()

Wend
FreeEntity p(0)
FreeEntity light
FreeEntity cam
FreeEntity pic
If ChannelPlaying(chSample)=1 Then StopChannel chSample
;proceed to SAVE
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
If go=1
 SetFont font3
 Outline("Saving "+charName$(0),400,300,0,0,0,255,100,0)
 Flip
 ;take photo
 photo = CreateImage(150,100)
 shotX=400 : shotY=134
 If charStance(0)=1 Then shotX=400 : shotY=138 ;pensive compensation
 If charStance(0)=2 Then shotX=400 : shotY=141 ;fighter
 If charStance(0)=3 Then shotX=400 : shotY=130 ;tall
 If charStance(0)=4 Then shotX=410 : shotY=137 ;spastic
 If charStance(0)=5 Then shotX=395 : shotY=143 ;martial
 GrabImage photo,shotX,shotY
 MaskImage photo,25,5,5
 ;register portrait
 ScaleImage photo,0.6,0.6
 SaveImage(photo,"data/portraits/photo"+saver+".bmp")
 charPhoto(saver)=LoadImage("data/portraits/photo"+saver+".bmp") 
 MaskImage charPhoto(saver),25,5,5
 ;register thumbnail
 ScaleImage photo,0.66,0.66
 SaveImage(photo,"data/miniatures/photo"+saver+".bmp")
 charThumbnail(saver)=LoadImage("data/miniatures/photo"+saver+".bmp") 
 MaskImage charThumbnail(saver),25,5,5
 ;confirm data
 CopyChar(0,saver)
 ;increment roster
 If saver=no_chars+1
  no_chars=no_chars+1
  If no_chars>charLimit Then no_chars=charLimit
  fileout=WriteFile("data/chars.dat")
   WriteInt fileout,no_chars
  CloseFile(fileout)
 EndIf
 ;refresh roster
 SaveChars()
EndIf
screen=7
End Function 

;INITIALISE CREATION MODEL
Function InitModel()
 ;sequences
 p(0)=LoadAnimMesh("model/bodies/body"+charModel(0)+".3ds");0
 LoadAnimSeq p(0),"model/sequences/movement.3ds";1
 Seq(1)=ExtractAnimSeq(p(cyc),170,210,1) ;stood -normal
 Seq(2)=ExtractAnimSeq(p(cyc),690,730,1) ;stood (boxer)
 Seq(3)=ExtractAnimSeq(p(cyc),820,860,1) ;stood (tall)
 Seq(4)=ExtractAnimSeq(p(cyc),950,990,1) ;stood (spastic)
 Seq(5)=ExtractAnimSeq(p(cyc),1080,1120,1) ;stood (ninja)
 PositionEntity p(0),0,0,0
 ScaleEntity p(0),.4,.4,.4
 Animate p(0),1,0.1,Seq(charStance(0)),1
 GetLimbs(0)
 ;weapon handling
 For count=19 To no_weapLimbs
  HideEntity pLimb(0,count)
 Next
 ;accessories
 GetAccessories(0,0)
End Function

;CHECK CHARACTER DATA LIMITS
Function CheckLimits(char)
    If charStr(char)<1 Then charStr(char)=1
	If charStr(char)>5 Then charStr(char)=5
	If charSkl(char)<1 Then charSkl(char)=1
	If charSkl(char)>5 Then charSkl(char)=5
	If charAgl(char)<1 Then charAgl(char)=1
	If charAgl(char)>5 Then charAgl(char)=5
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
	If charStance(char)<1 Then charStance(char)=no_stances
	If charStance(char)>no_stances Then charStance(char)=1
	If charWalk(char)<1 Then charWalk(char)=no_walks
	If charWalk(char)>no_walks Then charWalk(char)=1
	If charTaunt(char)<1 Then charTaunt(char)=no_taunts
	If charTaunt(char)>no_taunts Then charTaunt(char)=1
	If charTauntX(char)<1 Then charTauntX(char)=no_taunts
	If charTauntX(char)>no_taunts Then charTauntX(char)=1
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
	If charMovX(char)<3 Then charMovX(char)=no_moves
	If charMovX(char)>no_moves Then charMovX(char)=3
End Function

;COPY CHARACTER DATA
Function CopyChar(source,target)
 charName$(target)=charName$(source)
 For count=0 To 18
  charTex(target,count)=charTex(source,count)
  charTexR(target,count)=charTexR(source,count)
  charTexG(target,count)=charTexG(source,count)
  charTexB(target,count)=charTexB(source,count)
 Next
 charHair(target)=charHair(source)
 charModel(target)=charModel(source)
 charHat(target)=charHat(source)
 charHatR(target)=charHatR(source)
 charHatG(target)=charHatG(source)
 charHatB(target)=charHatB(source)
 charSpecs(target)=charSpecs(source)
 charSpecsR(target)=charSpecsR(source)
 charSpecsG(target)=charSpecsG(source)
 charSpecsB(target)=charSpecsB(source)
 charVoice(target)=charVoice(source)
 charStr(target)=charStr(source)
 charSkl(target)=charSkl(source)
 charAgl(target)=charAgl(source)
 charPunch(target)=charPunch(source)
 charKick(target)=charKick(source)
 charBigAttack(target)=charBigAttack(source)
 charRunAttack(target)=charRunAttack(source)
 charFlyAttack(target)=charFlyAttack(source)
 charStomp(target)=charStomp(source)
 charCrush(target)=charCrush(source)
 charStance(target)=charStance(source)
 charWalk(target)=charWalk(source)
 charTaunt(target)=charTaunt(source)
 charTauntX(target)=charTauntX(source)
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
 charMovX(target)=charMovX(source)
End Function

;IDENTIFY LIMBS
Function GetLimbs(guy)
 pLimb(guy,1)=FindChild(p(guy),"Head")
 pLimb(guy,2)=FindChild(p(guy),"Hair")
 pLimb(guy,3)=FindChild(p(guy),"Neck")
 pLimb(guy,4)=FindChild(p(guy),"Body")
 pLimb(guy,5)=FindChild(p(guy),"Back")
 pLimb(guy,6)=FindChild(p(guy),"R_Bicep")
 pLimb(guy,7)=FindChild(p(guy),"L_Bicep")
 pLimb(guy,8)=FindChild(p(guy),"R_Arm")
 pLimb(guy,9)=FindChild(p(guy),"L_Arm")
 pLimb(guy,10)=FindChild(p(guy),"R_Hand")
 pLimb(guy,11)=FindChild(p(guy),"L_Hand")
 pLimb(guy,12)=FindChild(p(guy),"Hips")
 pLimb(guy,13)=FindChild(p(guy),"R_Thigh")
 pLimb(guy,14)=FindChild(p(guy),"L_Thigh")
 pLimb(guy,15)=FindChild(p(guy),"R_Leg")
 pLimb(guy,16)=FindChild(p(guy),"L_Leg")
 pLimb(guy,17)=FindChild(p(guy),"R_Foot")
 pLimb(guy,18)=FindChild(p(guy),"L_Foot")
 ;weapons
 pLimb(guy,19)=FindChild(p(guy),"twobyfour")
 pLimb(guy,20)=FindChild(p(guy),"bat")
 pLimb(guy,21)=FindChild(p(guy),"Game")
 pLimb(guy,22)=FindChild(p(guy),"Cane")
 pLimb(guy,23)=FindChild(p(guy),"Mic")
 pLimb(guy,24)=FindChild(p(guy),"TNT")
 pLimb(guy,25)=FindChild(p(guy),"Camera")
 pLimb(guy,26)=FindChild(p(guy),"Dagger")
 pLimb(guy,27)=FindChild(p(guy),"Sword")
 pLimb(guy,28)=FindChild(p(guy),"Hammer")
 pLimb(guy,29)=FindChild(p(guy),"Exting")
 pLimb(guy,30)=FindChild(p(guy),"Pipe")
 pLimb(guy,31)=FindChild(p(guy),"Bottle")
 pLimb(guy,32)=FindChild(p(guy),"Knucks")
 pLimb(guy,33)=FindChild(p(guy),"Glove")
 pLimb(guy,34)=FindChild(p(guy),"Case")
End Function

;APPLY ACCESSORY CHOICES
Function GetAccessories(guy,char)
 ;alien effects
 If charModel(char)=8 Then EntityAlpha pLimb(guy,1),0
 ;censor penis
 If charModel(char)=7 And FindChild(p(guy),"Penis")>0 And optCensor=1 Then HideEntity FindChild(p(guy),"Penis")
 ;HAIR
 EntityAlpha FindChild(p(guy),"Hair"),0
 EntityAlpha FindChild(p(guy),"H_Fringe"),0 : EntityAlpha FindChild(p(guy),"H_Quiff"),0
 EntityAlpha FindChild(p(guy),"H_Afro"),0 : EntityAlpha FindChild(p(guy),"H_Full"),0
 EntityAlpha FindChild(p(guy),"H_Mohawk"),0 : EntityAlpha FindChild(p(guy),"H_Bald"),0
 EntityAlpha FindChild(p(guy),"H_Recede"),0 : EntityAlpha FindChild(p(guy),"H_Thick"),0
 EntityAlpha FindChild(p(guy),"H_Pony"),0 : EntityAlpha FindChild(p(guy),"LongHair"),0
 If charHair(char)=1 Then hairerA$="H_Bald" : hairerB$="" : showA=1 : showB=0
 If charHair(char)=2 Then hairerA$="H_Recede" : hairerB$="" : showA=1 : showB=0
 If charHair(char)=3 Then hairerA$="Hair" : hairerB$="" : showA=1 : showB=0
 If charHair(char)=4 Then hairerA$="H_Fringe" : hairerB$="" : showA=1 : showB=0
 If charHair(char)=5 Then hairerA$="H_Quiff" : hairerB$="" : showA=1 : showB=0
 If charHair(char)=6 Then hairerA$="H_Thick" : hairerB$="" : showA=1 : showB=0
 If charHair(char)=7 Then hairerA$="H_Afro" : hairerB$="" : showA=1 : showB=0
 If charHair(char)=8 Then hairerA$="H_Mohawk" : hairerB$="" : showA=1 : showB=0
 If charHair(char)=9 Then hairerA$="H_Full" : hairerB$="" : showA=1 : showB=0
 If charHair(char)=10 Then hairerA$="" : hairerB$="H_Pony" : showA=0 : showB=1
 If charHair(char)=11 Then hairerA$="H_Bald" : hairerB$="H_Pony" : showA=1 : showB=1
 If charHair(char)=12 Then hairerA$="H_Recede" : hairerB$="H_Pony" : showA=1 : showB=1
 If charHair(char)=13 Then hairerA$="Hair" : hairerB$="H_Pony" : showA=1 : showB=1
 If charHair(char)=14 Then hairerA$="H_Fringe" : hairerB$="H_Pony" : showA=1 : showB=1
 If charHair(char)=15 Then hairerA$="H_Quiff" : hairerB$="H_Pony" : showA=1 : showB=1
 If charHair(char)=16 Then hairerA$="H_Thick" : hairerB$="H_Pony" : showA=1 : showB=1
 If charHair(char)=17 Then hairerA$="H_Mohawk" : hairerB$="H_Pony" : showA=1 : showB=1
 If charHair(char)=18 Then hairerA$="" : hairerB$="LongHair" : showA=0 : showB=1
 If charHair(char)=19 Then hairerA$="H_Bald" : hairerB$="LongHair" : showA=1 : showB=1
 If charHair(char)=20 Then hairerA$="H_Recede" : hairerB$="LongHair" : showA=1 : showB=1
 If charHair(char)=21 Then hairerA$="Hair" : hairerB$="LongHair" : showA=1 : showB=1
 If charHair(char)=22 Then hairerA$="H_Fringe" : hairerB$="LongHair" : showA=1 : showB=1
 If charHair(char)=23 Then hairerA$="H_Quiff" : hairerB$="LongHair" : showA=1 : showB=1
 If charHair(char)=24 Then hairerA$="H_Thick" : hairerB$="LongHair" : showA=1 : showB=1
 If charHair(char)=25 Then hairerA$="H_Mohawk" : hairerB$="LongHair" : showA=1 : showB=1
 ;compose hair
 If charHair(char)>0 And charTex(char,2)>0 And charModel(char)<>8
  If showA=1
   EntityAlpha FindChild(p(guy),hairerA$),1 
   EntityColor FindChild(p(guy),hairerA$),charTexR(char,2),charTexG(char,2),charTexB(char,2)
   EntityTexture FindChild(p(guy),hairerA$),tex(charTex(char,2)),0,1
  EndIf
  If showB=1
   EntityAlpha FindChild(p(guy),hairerB$),1 
   EntityColor FindChild(p(guy),hairerB$),charTexR(char,2),charTexG(char,2),charTexB(char,2)
   EntityTexture FindChild(p(guy),hairerB$),tex(charTex(char,2)),0,1
  EndIf
 EndIf
 ;HAT
 HideEntity FindChild(p(guy),"Hat") : HideEntity FindChild(p(guy),"CapA") : HideEntity FindChild(p(guy),"CapB")
 If charHat(char)=1 And charModel(char)<>8 ;coloured hat
  ShowEntity FindChild(p(guy),"Hat")
  EntityColor FindChild(p(guy),"Hat"),charHatR(char),charHatG(char),charHatB(char)
 EndIf
 If charHat(char)=2 And charModel(char)<>8 ;black cap forwards
  ShowEntity FindChild(p(guy),"CapA")
  EntityTexture FindChild(p(guy),"CapA"),tBlackCap
  EntityColor FindChild(p(guy),"CapA"),255,255,255
 EndIf
 If charHat(char)=3 And charModel(char)<>8 ;generic cap forwards
  ShowEntity FindChild(p(guy),"CapA")
  EntityTexture FindChild(p(guy),"CapA"),tBlankCap
  EntityColor FindChild(p(guy),"CapA"),charHatR(char),charHatG(char),charHatB(char)
 EndIf
 If charHat(char)=4 And charModel(char)<>8 ;black cap backwards
  ShowEntity FindChild(p(guy),"CapB")
  EntityTexture FindChild(p(guy),"CapB"),tBlackCap
  EntityColor FindChild(p(guy),"CapB"),255,255,255
 EndIf
 If charHat(char)=5 And charModel(char)<>8 ;generic cap backwards
  ShowEntity FindChild(p(guy),"CapB")
  EntityTexture FindChild(p(guy),"CapB"),tBlankCap
  EntityColor FindChild(p(guy),"CapB"),charHatR(char),charHatG(char),charHatB(char)
 EndIf
 ;SPECS
 HideEntity FindChild(p(guy),"Specs") : HideEntity FindChild(p(guy),"LensA") : HideEntity FindChild(p(guy),"LensB")
 If charSpecs(char)>0 And charModel(char)<>8
  ShowEntity FindChild(p(guy),"Specs") : ShowEntity FindChild(p(guy),"LensA") : ShowEntity FindChild(p(guy),"LensB")
  EntityShininess FindChild(p(guy),"LensA"),1 : EntityShininess FindChild(p(guy),"LensB"),1
  EntityColor FindChild(p(guy),"Specs"),charSpecsR(char),charSpecsG(char),charSpecsB(char)
  If charSpecs(char)=1 ;glasses
   EntityColor FindChild(p(guy),"LensA"),255,255,255 : EntityAlpha FindChild(p(guy),"LensA"),0.35
   EntityColor FindChild(p(guy),"LensB"),255,255,255 : EntityAlpha FindChild(p(guy),"LensB"),0.35
  EndIf
  If charSpecs(char)=2 ;lightly tinted glasses
   EntityColor FindChild(p(guy),"LensA"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(guy),"LensA"),0.35
   EntityColor FindChild(p(guy),"LensB"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(guy),"LensB"),0.35
  EndIf
  If charSpecs(char)=3 ;heavily tinted glasses
   EntityColor FindChild(p(guy),"Specs"),15,15,15
   EntityColor FindChild(p(guy),"LensA"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(guy),"LensA"),0.75
   EntityColor FindChild(p(guy),"LensB"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(guy),"LensB"),0.75
  EndIf
  If charSpecs(char)=4 ;solid glasses
   EntityColor FindChild(p(guy),"LensA"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(guy),"LensA"),1
   EntityColor FindChild(p(guy),"LensB"),charSpecsR(char),charSpecsG(char),charSpecsB(char) : EntityAlpha FindChild(p(guy),"LensB"),1
  EndIf
  If charSpecs(char)=5 ;shades
   EntityColor FindChild(p(guy),"LensA"),0,0,0 : EntityAlpha FindChild(p(guy),"LensA"),0.9
   EntityColor FindChild(p(guy),"LensB"),0,0,0 : EntityAlpha FindChild(p(guy),"LensB"),0.9
  EndIf
 EndIf
End Function

;LOAD CHARACTERS
Function LoadChars()
 For loader=1 To no_chars
  filein=ReadFile("data/player"+loader+".dat")
   ;appearance
   charName$(loader)=ReadString(filein)
   For count=0 To 18
	charTex(loader,count)=ReadInt(filein)
	charTexR(loader,count)=ReadInt(filein)
	charTexG(loader,count)=ReadInt(filein)
	charTexB(loader,count)=ReadInt(filein)
   Next
   charModel(loader)=ReadInt(filein)
   charHat(loader)=ReadInt(filein)
   charHatR(loader)=ReadInt(filein)
   charHatG(loader)=ReadInt(filein)
   charHatB(loader)=ReadInt(filein)
   charSpecs(loader)=ReadInt(filein)
   charSpecsR(loader)=ReadInt(filein)
   charSpecsG(loader)=ReadInt(filein)
   charSpecsB(loader)=ReadInt(filein)
   charVoice(loader)=ReadInt(filein)
   ;style
   charStr(loader)=ReadInt(filein)
   charSkl(loader)=ReadInt(filein)
   charAgl(loader)=ReadInt(filein)
   charPunch(loader)=ReadInt(filein)
   charKick(loader)=ReadInt(filein)
   charBigAttack(loader)=ReadInt(filein)
   charRunAttack(loader)=ReadInt(filein)
   charFlyAttack(loader)=ReadInt(filein)
   charStomp(loader)=ReadInt(filein)
   charCrush(loader)=ReadInt(filein)
   charStance(loader)=ReadInt(filein)
   charWalk(loader)=ReadInt(filein)
   charTaunt(loader)=ReadInt(filein)
   charTauntX(loader)=ReadInt(filein)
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
   charMovX(loader)=ReadInt(filein)
   charHair(loader)=ReadInt(filein)
  CloseFile(filein)
  CheckLimits(loader)
 Next
End Function

;SAVE CHARACTERS
Function SaveChars()
 For saver=1 To no_chars
  fileout=WriteFile("data/player"+saver+".dat")
   ;appearance
   WriteString fileout,charName$(saver)
   For count=0 To 18
    WriteInt fileout,charTex(saver,count)
    WriteInt fileout,charTexR(saver,count)
    WriteInt fileout,charTexG(saver,count)
    WriteInt fileout,charTexB(saver,count)
   Next
   WriteInt fileout,charModel(saver)
   WriteInt fileout,charHat(saver)
   WriteInt fileout,charHatR(saver)
   WriteInt fileout,charHatG(saver)
   WriteInt fileout,charHatB(saver)
   WriteInt fileout,charSpecs(saver)
   WriteInt fileout,charSpecsR(saver)
   WriteInt fileout,charSpecsG(saver)
   WriteInt fileout,charSpecsB(saver)
   WriteInt fileout,charVoice(saver)
   ;style
   WriteInt fileout,charStr(saver)
   WriteInt fileout,charSkl(saver)
   WriteInt fileout,charAgl(saver)
   WriteInt fileout,charPunch(saver)
   WriteInt fileout,charKick(saver)
   WriteInt fileout,charBigAttack(saver)
   WriteInt fileout,charRunAttack(saver)
   WriteInt fileout,charFlyAttack(saver)
   WriteInt fileout,charStomp(saver)
   WriteInt fileout,charCrush(saver)
   WriteInt fileout,charStance(saver)
   WriteInt fileout,charWalk(saver)
   WriteInt fileout,charTaunt(saver)
   WriteInt fileout,charTauntX(saver)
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
   WriteInt fileout,charMovX(saver)
   ;extras
   WriteInt fileout,charHair(saver)
  CloseFile(fileout)
 Next
End Function

;///////////// PROCESS ANIMATION SEQUENCES ///////////////////////////////////////
Function ProcessSequences(cyc)
 ;SOURCES
 Seq(300)=LoadAnimSeq(p(cyc),"model/moves/move_execute.3ds");move executor
 Seq(301)=LoadAnimSeq(p(cyc),"model/moves/move_receive.3ds");move receiver
 Seq(302)=LoadAnimSeq(p(cyc),"model/sequences/movement.3ds");movement
 Seq(303)=LoadAnimSeq(p(cyc),"model/sequences/attacks.3ds");attacks
 Seq(304)=LoadAnimSeq(p(cyc),"model/sequences/misc.3ds");misc
 Seq(305)=LoadAnimSeq(p(cyc),"model/sequences/taunts.3ds");taunts
 Seq(306)=LoadAnimSeq(p(cyc),"model/sequences/sitting.3ds");sitting
 Seq(307)=LoadAnimSeq(p(cyc),"model/sequences/running_attacks.3ds");running/flying attacks
 ;EXTRACTIONS
 ;stances
 If charStance(pChar(cyc))=1 Then Seq(1)=ExtractAnimSeq(p(cyc),170,210,Seq(302)) ;stood -normal
 If charStance(pChar(cyc))=2 Then Seq(1)=ExtractAnimSeq(p(cyc),690,730,Seq(302)) ;stood (boxer)
 If charStance(pChar(cyc))=3 Then Seq(1)=ExtractAnimSeq(p(cyc),820,860,Seq(302)) ;stood (tall)
 If charStance(pChar(cyc))=4 Then Seq(1)=ExtractAnimSeq(p(cyc),950,990,Seq(302)) ;stood (spastic)
 If charStance(pChar(cyc))=5 Then Seq(1)=ExtractAnimSeq(p(cyc),1080,1120,Seq(302)) ;stood (ninja)
 ;walks
 If charWalk(pChar(cyc))=1 Then Seq(2)=ExtractAnimSeq(p(cyc), 85,165,Seq(302)) ;walk -normal
 If charWalk(pChar(cyc))=2 Then Seq(2)=ExtractAnimSeq(p(cyc),605,685,Seq(302)) ;walk (boxer)
 If charWalk(pChar(cyc))=3 Then Seq(2)=ExtractAnimSeq(p(cyc),735,815,Seq(302)) ;walk (tall)
 If charWalk(pChar(cyc))=4 Then Seq(2)=ExtractAnimSeq(p(cyc),865,945,Seq(302)) ;walk (spastic)
 If charWalk(pChar(cyc))=5 Then Seq(2)=ExtractAnimSeq(p(cyc),995,1075,Seq(302)) ;walk (ninja)
 Seq(3)=ExtractAnimSeq(p(cyc),  0, 80,Seq(302)) ;run
 Seq(4)=LoadAnimSeq(p(cyc),"model/climbup.3ds");4
 Seq(5)=LoadAnimSeq(p(cyc),"model/climbdown.3ds");5
 ;punch attack
 If charPunch(pChar(cyc))=1 Then Seq(6)=LoadAnimSeq(p(cyc),"model/punch01.3ds") ;normal
 If charPunch(pChar(cyc))=2 Then Seq(6)=ExtractAnimSeq(p(cyc),420,490,Seq(303)) ;slap
 If charPunch(pChar(cyc))=3 Then Seq(6)=ExtractAnimSeq(p(cyc),495,565,Seq(303)) ;jab
 Seq(7)=LoadAnimSeq(p(cyc),"model/hurt01.3ds");7
 ;kick attack
 If charKick(pChar(cyc))=1 Then Seq(8)=LoadAnimSeq(p(cyc),"model/kick01.3ds") ;normal
 If charKick(pChar(cyc))=2 Then Seq(8)=ExtractAnimSeq(p(cyc),570,665,Seq(303)) ;body punch
 Seq(9)=LoadAnimSeq(p(cyc),"model/fall01.3ds");9
 Seq(10)=LoadAnimSeq(p(cyc),"model/dead01.3ds");10
 Seq(11)=LoadAnimSeq(p(cyc),"model/getup01.3ds");11
 Seq(12)=LoadAnimSeq(p(cyc),"model/hurt02.3ds");12
 Seq(13)=LoadAnimSeq(p(cyc),"model/fall02.3ds");13
 Seq(14)=LoadAnimSeq(p(cyc),"model/dead02.3ds");14
 Seq(15)=LoadAnimSeq(p(cyc),"model/getup02.3ds");15
 ;stomp attack
 If charStomp(pChar(cyc))=1 Then Seq(16)=LoadAnimSeq(p(cyc),"model/stomp01.3ds") ;stomp
 If charStomp(pChar(cyc))=2 Then Seq(16)=ExtractAnimSeq(p(cyc),670,720,Seq(303)) ;kick
 Seq(17)=LoadAnimSeq(p(cyc),"model/deadhurt01.3ds");17
 Seq(18)=LoadAnimSeq(p(cyc),"model/deadhurt02.3ds");18
 ;running attacks
 If charRunAttack(pChar(cyc))=1 Then Seq(19)=ExtractAnimSeq(p(cyc),  0, 60,Seq(307)) ;running clothesline
 If charRunAttack(pChar(cyc))=2 Then Seq(19)=ExtractAnimSeq(p(cyc), 65,120,Seq(307)) ;running forearm
 If charRunAttack(pChar(cyc))=3 Then Seq(19)=ExtractAnimSeq(p(cyc),125,190,Seq(307)) ;running body charge
 If charRunAttack(pChar(cyc))=4 Then Seq(19)=ExtractAnimSeq(p(cyc),190,285,Seq(307)) ;running flying kick
 Seq(20)=ExtractAnimSeq(p(cyc),105,205,Seq(303)) ;grapple lunge
 Seq(21)=ExtractAnimSeq(p(cyc),  0, 40,Seq(304)) ;grappler
 Seq(22)=ExtractAnimSeq(p(cyc), 90,170,Seq(304)) ;grapple move
 Seq(23)=LoadAnimSeq(p(cyc),"model/moves/throwA.3ds");23
 Seq(24)=LoadAnimSeq(p(cyc),"model/moves/throwB.3ds");24
 Seq(25)=LoadAnimSeq(p(cyc),"model/moves/powerbombA.3ds");25
 Seq(26)=LoadAnimSeq(p(cyc),"model/moves/powerbombB.3ds");26
 Seq(27)=LoadAnimSeq(p(cyc),"model/crouch.3ds");27
 Seq(28)=LoadAnimSeq(p(cyc),"model/dragup.3ds");28
 Seq(29)=ExtractAnimSeq(p(cyc),300,340,Seq(302)) ;hurt stood
 Seq(30)=ExtractAnimSeq(p(cyc),215,295,Seq(302)) ;hurt walk
 Seq(31)=LoadAnimSeq(p(cyc),"model/roll.3ds");31
 Seq(32)=LoadAnimSeq(p(cyc),"model/crawl.3ds");32
 Seq(33)=ExtractAnimSeq(p(cyc),430,470,Seq(302)) ;carry stood
 Seq(34)=ExtractAnimSeq(p(cyc),345,425,Seq(302)) ;carry walk
 Seq(35)=ExtractAnimSeq(p(cyc),560,600,Seq(302)) ;dazed stood
 Seq(36)=ExtractAnimSeq(p(cyc),475,555,Seq(302)) ;dazed walk
 ;big attacks
 If charBigAttack(pChar(cyc))=1 Then Seq(37)=ExtractAnimSeq(p(cyc),  0,100,Seq(303)) ;double axe handle
 If charBigAttack(pChar(cyc))=2 Then Seq(37)=ExtractAnimSeq(p(cyc),210,310,Seq(303)) ;uppercut
 If charBigAttack(pChar(cyc))=3 Then Seq(37)=ExtractAnimSeq(p(cyc),315,415,Seq(303)) ;kick
 If charBigAttack(pChar(cyc))=4 Then Seq(37)=ExtractAnimSeq(p(cyc),190,285,Seq(307)) ;flying kick
 ;flying attacks
 If charFlyAttack(pChar(cyc))=1 Then Seq(38)=ExtractAnimSeq(p(cyc),  0, 60,Seq(307)) ;jumping running clothesline
 If charFlyAttack(pChar(cyc))=2 Then Seq(38)=ExtractAnimSeq(p(cyc), 65,120,Seq(307)) ;jumping running forearm
 If charFlyAttack(pChar(cyc))=3 Then Seq(38)=ExtractAnimSeq(p(cyc),125,190,Seq(307)) ;jumping running body charge
 If charFlyAttack(pChar(cyc))=4 Then Seq(38)=LoadAnimSeq(p(cyc),"model/flyattack01.3ds") ;axe handle
 If charFlyAttack(pChar(cyc))=5 Then Seq(38)=ExtractAnimSeq(p(cyc),190,285,Seq(307)) ;flying kick
 ;crush attack
 If charCrush(pChar(cyc))=1 Then Seq(39)=LoadAnimSeq(p(cyc),"model/crushattack01.3ds") ;knee drop
 If charCrush(pChar(cyc))=2 Then Seq(39)=ExtractAnimSeq(p(cyc),725,825,Seq(303)) ;fist
 If charCrush(pChar(cyc))=3 Then Seq(39)=ExtractAnimSeq(p(cyc),830,930,Seq(303)) ;splash
 Seq(40)=LoadAnimSeq(p(cyc),"model/moves/spearA.3ds");40
 Seq(41)=LoadAnimSeq(p(cyc),"model/moves/spearB.3ds");41
 Seq(42)=LoadAnimSeq(p(cyc),"model/moves/headlockA.3ds");42
 Seq(43)=LoadAnimSeq(p(cyc),"model/moves/headlockB.3ds");43
 Seq(44)=LoadAnimSeq(p(cyc),"model/moves/press_slamA.3ds");44
 Seq(45)=LoadAnimSeq(p(cyc),"model/moves/press_slamB.3ds");45
 Seq(46)=LoadAnimSeq(p(cyc),"model/moves/slamA.3ds");46
 Seq(47)=LoadAnimSeq(p(cyc),"model/moves/slamB.3ds");47
 Seq(48)=LoadAnimSeq(p(cyc),"model/moves/backbodyA.3ds");48
 Seq(49)=LoadAnimSeq(p(cyc),"model/moves/backbodyB.3ds");49
 Seq(50)=LoadAnimSeq(p(cyc),"model/moves/pushA.3ds");50
 Seq(51)=LoadAnimSeq(p(cyc),"model/moves/pushB.3ds");51
 Seq(52)=LoadAnimSeq(p(cyc),"model/climbon.3ds");52
 Seq(53)=LoadAnimSeq(p(cyc),"model/moves/headbuttA.3ds");53
 Seq(54)=LoadAnimSeq(p(cyc),"model/moves/headbuttB.3ds");54
 Seq(55)=ExtractAnimSeq(p(cyc),  0, 40,Seq(306)) ;sitting still
 ;get sitting gestures
 sitter=0
 If promo>0 And cyc=1 Then sitter=promoGesture(promo,1)
 If promo>0 And cyc=2 Then sitter=promoGesture(promo,2)
 GetSittingGesture(cyc,56,sitter) ;ConvA/B
 sitter=0
 If promo>0 And cyc=1 Then sitter=promoGesture(promo,3)
 If promo>0 And cyc=2 Then sitter=promoGesture(promo,4)
 GetSittingGesture(cyc,57,sitter) ;Conv C/D
 Seq(58)=LoadAnimSeq(p(cyc),"model/moves/stunnerA.3ds");58
 Seq(59)=LoadAnimSeq(p(cyc),"model/moves/stunnerB.3ds");59
 Seq(60)=LoadAnimSeq(p(cyc),"model/moves/groinkickA.3ds");60
 Seq(61)=LoadAnimSeq(p(cyc),"model/moves/groinkickB.3ds");61
 Seq(62)=LoadAnimSeq(p(cyc),"model/moves/snapmareA.3ds");62
 Seq(63)=LoadAnimSeq(p(cyc),"model/moves/snapmareB.3ds");63
 Seq(64)=ExtractAnimSeq(p(cyc),200,365,Seq(300)) ;belly suplex A
 Seq(65)=ExtractAnimSeq(p(cyc),200,365,Seq(301)) ;belly suplex B
 Seq(66)=LoadAnimSeq(p(cyc),"model/ref_check.3ds");66
 Seq(67)=ExtractAnimSeq(p(cyc),  0,250,Seq(305)) ;ref declare
 ;regular and special taunts
 GetTaunt(cyc,68,charTaunt(pChar(cyc)))
 GetTaunt(cyc,69,charTauntX(pChar(cyc)))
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
End Function

;GET SITTING GESTURE
Function GetSittingGesture(cyc,loc,choice)
 If choice=0 Then Seq(loc)=ExtractAnimSeq(p(cyc),  0, 40,Seq(306)) ;standard
 If choice=1 Then Seq(loc)=ExtractAnimSeq(p(cyc),305,355,Seq(306)) ;generic
 If choice=2 Then Seq(loc)=ExtractAnimSeq(p(cyc),220,300,Seq(306)) ;forward w/Lean
 If choice=3 Then Seq(loc)=ExtractAnimSeq(p(cyc), 45,140,Seq(306)) ;upset
 If choice=4 Then Seq(loc)=ExtractAnimSeq(p(cyc),145,215,Seq(306)) ;point right
 If choice=5 Then Seq(loc)=ExtractAnimSeq(p(cyc),360,420,Seq(306)) ;spastic!
 If choice=6 Then Seq(loc)=ExtractAnimSeq(p(cyc),425,495,Seq(306)) ;politician
 If choice=7 Then Seq(loc)=ExtractAnimSeq(p(cyc),500,565,Seq(306)) ;relaxed
 If choice=8 Then Seq(loc)=ExtractAnimSeq(p(cyc),570,660,Seq(306)) ;hands behind head
 If choice=9 Then Seq(loc)=ExtractAnimSeq(p(cyc),665,725,Seq(306)) ;female
End Function

;GET TAUNT
Function GetTaunt(cyc,loc,choice)
 If choice=1 Then Seq(loc)=ExtractAnimSeq(p(cyc),  0,250,Seq(305)) ;taunt - ref declare
 If choice=2 Then Seq(loc)=ExtractAnimSeq(p(cyc), 10,130,Seq(305)) ;taunt - rule out wave
 If choice=3 Then Seq(loc)=ExtractAnimSeq(p(cyc),150,230,Seq(305)) ;taunt - ground point
 If choice=4 Then Seq(loc)=ExtractAnimSeq(p(cyc),255,370,Seq(305)) ;taunt - point
 If choice=5 Then Seq(loc)=ExtractAnimSeq(p(cyc),375,470,Seq(305)) ;taunt - hands on hips
 If choice=6 Then Seq(loc)=ExtractAnimSeq(p(cyc),475,620,Seq(305)) ;taunt - wave
 If choice=7 Then Seq(loc)=ExtractAnimSeq(p(cyc),625,760,Seq(305)) ;taunt - double wave
 If choice=8 Then Seq(loc)=ExtractAnimSeq(p(cyc),765,890,Seq(305)) ;taunt - come on!
 If choice=9 Then Seq(loc)=ExtractAnimSeq(p(cyc),895,1005,Seq(305)) ;taunt - Just bring it!
 If choice=10 Then Seq(loc)=ExtractAnimSeq(p(cyc),1010,1130,Seq(305)) ;taunt - calm down!
 If choice=11 Then Seq(loc)=ExtractAnimSeq(p(cyc),1135,1240,Seq(305)) ;taunt - exasperated
 If choice=12 Then Seq(loc)=ExtractAnimSeq(p(cyc),1245,1345,Seq(305)) ;taunt - shake fist
 If choice=13 Then Seq(loc)=ExtractAnimSeq(p(cyc),1350,1480,Seq(305)) ;taunt - look around
End Function