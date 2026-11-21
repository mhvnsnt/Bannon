;//////////////////////////////////////////////////////////////////////////////
;------------------------------ REACH: EDITOR ---------------------------------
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
camX#=-219 : camY#=35 : camZ#=-83
camXA#=3 : camYA#=119 : camZA#=0
If GraphicsWidth()>1024 Then camX#=-212 : camY#=35 : camZ#=-79
PositionEntity cam,camX#,camY#,camZ#
RotateEntity cam,camXA#,camYA#,camZA#
;atmosphere
AmbientLight 200,190,170
light(1)=CreateLight(3)
PositionEntity light(1),-145,100,-70
RotateEntity light(1),90,0,0
LightRange light(1),500
LightConeAngles light(1),0,135
LightColor light(1),220,200,180
;load model
If editChar=<no_chars Then CopyChar(editChar,0)
If editChar=no_chars+1 Then CopyChar(1,0)
cyc=1 : pChar(cyc)=0 : pCostume(cyc)=1
pX#(cyc)=-257 : pY#(cyc)=11.5 : pZ#(cyc)=-124 
oldState=-1
LoadMuse(cyc)
LoadShadows(cyc)
PointEntity light(1),p(cyc) 
;assess blocks
blockData=0 : blockImage=0
If game=1 And screenAgenda<>5
 blockData=1
 If charClause(gamChar,1)=<1 Then blockImage=1
EndIf
;page properties
pageList(0)=7
pageList(1)=12
pageList(2)=11
pageList(3)=11
For count=4 To 6
 pageList(count)=14
Next
page=0 : no_pages=6
foc=pageList(page) : oldfoc=foc
editThemeTest=0 : editExamine=0
;frame rating
timer=CreateTimer(60)
;MAIN LOOP
go=0 : gotim=0 : keytim=20
While go=0
	
 Cls
 screenCall=0
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
    flashTim=flashTim+1
	If flashTim>40 Then flashTim=0  
	
	;PORTAL 
	gotim=gotim+1
	If gotim>20 And keytim=0
	 ;cancellations
	 If KeyDown(1)
	  If page=0
	   If screenAgenda<>5 Then go=-1
	  Else
	   PlaySound sMenuBack : keytim=20 : gotim=0
	   page=0 : foc=pageList(page)
	  EndIf
	 EndIf
	 ;activations
	 If KeyDown(28) Or ButtonPressed() Or (MouseDown(1) And MouseX()>rX#(400) And editExamine=0)
	  If page=0
	   If foc=pageList(page) Then go=1
	   If foc=>1 And foc<pageList(page)
	    PlaySound sMenuGo : keytim=20 : gotim=0
	    page=foc : foc=pageList(page) 
	   EndIf
	  Else
	   If foc=pageList(page)
	    PlaySound sMenuBack : keytim=20 : gotim=0
	    page=0 : foc=pageList(page)
	   EndIf
	  EndIf
	 EndIf
	EndIf
	
	;OPTION SELECTION
	If gotim>20 And keytim=0
	 ;browse up
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=6
	 ;browse down
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=6
    EndIf
    ;limits
    If foc<1 Then foc=pageList(page)
	If foc>pageList(page) Then foc=1
	
	;CAREER POINTS
	If screenAgenda=5 Then editPoints=390 Else editPoints=999
	editPoints=editPoints-charPower(0)
	editPoints=editPoints-charReach(0)
	editPoints=editPoints-charDexterity(0)
	editPoints=editPoints-charAgility(0) 
	editPoints=editPoints-charStamina(0)  
	editPoints=editPoints-charToughness(0)       
	If editPoints<0 Then editPoints=0
	
	;1. PROFILE
	If page=1 And blockData=0 And keytim=0
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or (MouseDown(2) And MouseX()>rX#(400) And editExamine=0)
	  If foc=2 Then charAge(0)=charAge(0)-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then charHeight(0)=charHeight(0)-1 : PlaySound sMenuBrowse : keytim=6
	  If foc=4 Then charWeight(0)=charWeight(0)-1 : PlaySound sMenuBrowse : keytim=3  
	  If foc=5 And screenAgenda<>5 Then charPopularity(0)=charPopularity(0)-1 : PlaySound sMenuBrowse : keytim=6
	  If charFed(0)=4
	   If foc=6 Then charTraining(0)=charTraining(0)-1 : PlaySound sMenuBrowse : keytim=6
       If foc=7 Then charMedical(0)=charMedical(0)-1 : PlaySound sMenuBrowse : keytim=6
       If foc=8 Then charBusiness(0)=charBusiness(0)-1 : PlaySound sMenuBrowse : keytim=6
       If foc=9 Then charInspiration(0)=charInspiration(0)-1 : PlaySound sMenuBrowse : keytim=6
       If foc=10 Then charAttitude(0)=charAttitude(0)-1 : PlaySound sMenuBrowse : keytim=6
       If foc=11 Then charHappiness(0)=charHappiness(0)-1 : PlaySound sMenuBrowse : keytim=6
	  Else
       If foc=6 Then charPower(0)=charPower(0)-1 : PlaySound sMenuBrowse : keytim=6
       If foc=7 Then charReach(0)=charReach(0)-1 : PlaySound sMenuBrowse : keytim=6
       If foc=8 Then charDexterity(0)=charDexterity(0)-1 : PlaySound sMenuBrowse : keytim=6
       If foc=9 Then charAgility(0)=charAgility(0)-1 : PlaySound sMenuBrowse : keytim=6
       If foc=10 Then charStamina(0)=charStamina(0)-1 : PlaySound sMenuBrowse : keytim=6
       If foc=11 Then charToughness(0)=charToughness(0)-1 : PlaySound sMenuBrowse : keytim=6
	  EndIf
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or (MouseDown(1) And MouseX()>rX#(400) And editExamine=0)
	  If foc=2 Then charAge(0)=charAge(0)+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=3 Then charHeight(0)=charHeight(0)+1 : PlaySound sMenuBrowse : keytim=6
	  If foc=4 Then charWeight(0)=charWeight(0)+1 : PlaySound sMenuBrowse : keytim=3 
	  If foc=5 And screenAgenda<>5 Then charPopularity(0)=charPopularity(0)+1 : PlaySound sMenuBrowse : keytim=6
	  If editPoints>0
	   If charFed(0)=4
	    If foc=6 Then charTraining(0)=charTraining(0)+1 : PlaySound sMenuBrowse : keytim=6
        If foc=7 Then charMedical(0)=charMedical(0)+1 : PlaySound sMenuBrowse : keytim=6
        If foc=8 Then charBusiness(0)=charBusiness(0)+1 : PlaySound sMenuBrowse : keytim=6
        If foc=9 Then charInspiration(0)=charInspiration(0)+1 : PlaySound sMenuBrowse : keytim=6
        If foc=10 Then charAttitude(0)=charAttitude(0)+1 : PlaySound sMenuBrowse : keytim=6
        If foc=11 Then charHappiness(0)=charHappiness(0)+1 : PlaySound sMenuBrowse : keytim=6
	   Else
        If foc=6 Then charPower(0)=charPower(0)+1 : PlaySound sMenuBrowse : keytim=6
        If foc=7 Then charReach(0)=charReach(0)+1 : PlaySound sMenuBrowse : keytim=6
        If foc=8 Then charDexterity(0)=charDexterity(0)+1 : PlaySound sMenuBrowse : keytim=6
        If foc=9 Then charAgility(0)=charAgility(0)+1 : PlaySound sMenuBrowse : keytim=6
        If foc=10 Then charStamina(0)=charStamina(0)+1 : PlaySound sMenuBrowse : keytim=6
        If foc=11 Then charToughness(0)=charToughness(0)+1 : PlaySound sMenuBrowse : keytim=6
       EndIf
      EndIf
	 EndIf 
	 ;refresh model
	 If KeyDown(28) Or ButtonPressed()
	  If foc=4 And GetModel(0)<>editModel Then screenCall=1 : PlaySound sMenuGo : keytim=20
	 EndIf  
	 ;randomize
	 If KeyDown(57)
	  PlaySound sMenuBrowse : keytim=10
	  If foc=2 Then charAge(0)=Rnd(16,50)
	  If foc=3 Then charHeight(0)=Rnd(0,24)
	  If foc=4 Then charWeight(0)=Rnd(75,250)
	  If screenAgenda<>5
	   If foc=5 Then charPopularity(0)=Rnd(50,90)
       If charFed(0)=4
	    If foc=6 Then charTraining(0)=Rnd(50,90)
        If foc=7 Then charMedical(0)=Rnd(50,90)
        If foc=8 Then charBusiness(0)=Rnd(50,90)
        If foc=9 Then charInspiration(0)=Rnd(50,90)
        If foc=10 Then charAttitude(0)=Rnd(50,90)
        If foc=11 Then charHappiness(0)=Rnd(50,90)
	   Else
        If foc=6 Then charPower(0)=Rnd(50,90)
        If foc=7 Then charReach(0)=Rnd(50,90)
        If foc=8 Then charDexterity(0)=Rnd(50,90)
        If foc=9 Then charAgility(0)=Rnd(50,90)
        If foc=10 Then charStamina(0)=Rnd(50,90)
        If foc=11 Then charToughness(0)=Rnd(50,90)
       EndIf
      EndIf
	 EndIf 
	EndIf
	
	;2. GIMMICK
	oldTheme=charTheme(0)
	oldPitch=charThemePitch(0)
	If page=2 And blockImage=0 And keytim=0
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or (MouseDown(2) And MouseX()>rX#(400) And editExamine=0)
	  If gamAgreement(11)=0 Or game=0
	   If foc=1 Then charEyes(0)=charEyes(0)-1 : PlaySound sMenuBrowse : keytim=15
	   If foc=2 Then charStance(0)=charStance(0)-1 : PlaySound sMenuBrowse : keytim=10
	   If foc=3 Then charBeltStyle(0)=charBeltStyle(0)-1 : PlaySound sMenuBrowse : keytim=15
	   If foc=4 Then charTaunt(0,1)=charTaunt(0,1)-1 : PlaySound sMenuBrowse : keytim=8
	   If foc=5 Then charTaunt(0,2)=charTaunt(0,2)-1 : PlaySound sMenuBrowse : keytim=8
	   If foc=6 Then charTaunt(0,3)=charTaunt(0,3)-1 : PlaySound sMenuBrowse : keytim=8
      EndIf
      If gamAgreement(12)=0 Or game=0
       If foc=7 Then charTheme(0)=charTheme(0)-1 : PlaySound sMenuBrowse : keytim=10
       If foc=8 Then charThemePitch(0)=charThemePitch(0)-100 : PlaySound sMenuBrowse : keytim=6
       If foc=9 Then charLight(0)=charLight(0)-1 : PlaySound sMenuBrowse : keytim=10
      EndIf
      If foc=10 And blockData=0 And screenAgenda<>5 And charFed(0)<>4
       PlaySound sMenuBrowse : keytim=8 
       Repeat
        charManager(0)=charManager(0)-1
        If charManager(0)<0 Then charManager(0)=no_chars
	   Until charFed(charManager(0))=4 Or charManager(0)=0
	  EndIf
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or (MouseDown(1) And MouseX()>rX#(400) And editExamine=0)
	  If gamAgreement(11)=0 Or game=0
	   If foc=1 Then charEyes(0)=charEyes(0)+1 : PlaySound sMenuBrowse : keytim=15
	   If foc=2 Then charStance(0)=charStance(0)+1 : PlaySound sMenuBrowse : keytim=10
	   If foc=3 Then charBeltStyle(0)=charBeltStyle(0)+1 : PlaySound sMenuBrowse : keytim=15
	   If foc=4 Then charTaunt(0,1)=charTaunt(0,1)+1 : PlaySound sMenuBrowse : keytim=8
	   If foc=5 Then charTaunt(0,2)=charTaunt(0,2)+1 : PlaySound sMenuBrowse : keytim=8
	   If foc=6 Then charTaunt(0,3)=charTaunt(0,3)+1 : PlaySound sMenuBrowse : keytim=8
      EndIf
      If gamAgreement(12)=0 Or game=0
       If foc=7 Then charTheme(0)=charTheme(0)+1 : PlaySound sMenuBrowse : keytim=10
       If foc=8 Then charThemePitch(0)=charThemePitch(0)+100 : PlaySound sMenuBrowse : keytim=6
       If foc=9 Then charLight(0)=charLight(0)+1 : PlaySound sMenuBrowse : keytim=10
      EndIf
      If foc=10 And blockData=0 And screenAgenda<>5 And charFed(0)<>4
       PlaySound sMenuBrowse : keytim=8 
       Repeat
        charManager(0)=charManager(0)+1
        If charManager(0)>no_chars Then charManager(0)=0
	   Until charFed(charManager(0))=4 Or charManager(0)=0
	  EndIf
	 EndIf 
	 ;randomize
	 If KeyDown(57)
	  PlaySound sMenuBrowse : keytim=10
	  If gamAgreement(11)=0 Or game=0
	   If foc=1 Then charEyes(0)=Rnd(1,3)
	   If foc=2 Then charStance(0)=Rnd(0,no_stances)
	   If foc=3 Then charBeltStyle(0)=Rnd(1,2)
	   If foc=4 Then charTaunt(0,1)=Rnd(1,no_taunts)
	   If foc=5 Then charTaunt(0,2)=Rnd(1,no_taunts)
	   If foc=6 Then charTaunt(0,3)=Rnd(1,no_taunts)
      EndIf
      If gamAgreement(12)=0 Or game=0
       If foc=7 Then charTheme(0)=Rnd(0,no_themes)
       If foc=8 Then charThemePitch(0)=22050
       If foc=9 Then charLight(0)=Rnd(0,no_lightshows)
      EndIf
      If foc=10 And blockData=0 And screenAgenda<>5 And charFed(0)<>4
       Repeat
        charManager(0)=Rnd(0,no_chars)
	   Until charFed(charManager(0))=4 Or charManager(0)=0
	  EndIf
	 EndIf
	EndIf
	
	;3. MOVE SET
	If page=3 And blockImage=0 And keytim=0
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or (MouseDown(2) And MouseX()>rX#(400) And editExamine=0)
	  For count=1 To 10
	   If gamAgreement(count)=0 Or game=0
	    If foc=count Then charPunch(0,count)=charPunch(0,count)-1 : PlaySound sMenuBrowse : keytim=10
       EndIf
      Next
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or (MouseDown(1) And MouseX()>rX#(400) And editExamine=0)
	  For count=1 To 10
	   If gamAgreement(count)=0 Or game=0
	    If foc=count Then charPunch(0,count)=charPunch(0,count)+1 : PlaySound sMenuBrowse : keytim=10
       EndIf
      Next
	 EndIf 
	 ;randomize
	 If KeyDown(57)
	  PlaySound sMenuBrowse : keytim=10
	  For count=1 To 10
	   If gamAgreement(count)=0 Or game=0
	    If foc=count Then charPunch(0,count)=Rnd(((count-1)*10)+1,((count-1)*10)+punchList(count))
	   EndIf
	  Next
	 EndIf
	EndIf
	
	;4-6. COSTUMES
	pCostume(cyc)=1 
	If charFed(0)=4 Then pCostume(cyc)=2  
	If page=0 And foc=>4 And foc=<6 Then pCostume(cyc)=foc-3
	If page=>4 And page=<6 Then pCostume(cyc)=page-3
	coz=pCostume(cyc)
	If page=>4 And page=<6 And blockImage=0 And keytim=0
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or (MouseDown(2) And MouseX()>rX#(400) And editExamine=0)
	  If gamAgreement(13)=0 Or game=0
	   If foc=1 Then charBaggy(0,coz)=charBaggy(0,coz)-1 : PlaySound sMenuBrowse : keytim=15
	   If foc=2 Then charHatStyle(0,coz)=charHatStyle(0,coz)-1 : PlaySound sMenuBrowse : keytim=10
	   If foc=3 Then charHat(0,coz)=charHat(0,coz)-1 : PlaySound sMenuBrowse : keytim=8
	   If foc=4 Then charSpecs(0,coz)=charSpecs(0,coz)-1 : PlaySound sMenuBrowse : keytim=10
	  EndIf
	  If gamAgreement(14)=0 Or game=0
	   If foc=5 Then charHairStyle(0,coz)=charHairStyle(0,coz)-1 : PlaySound sMenuBrowse : keytim=8
       If foc=6 Then charHair(0,coz)=charHair(0,coz)-1 : PlaySound sMenuBrowse : keytim=8
      EndIf
      If gamAgreement(13)=0 Or game=0
       If foc=7 And (game=0 Or screenAgenda=5) Then charFace(0,coz)=charFace(0,coz)-1 : PlaySound sMenuBrowse : keytim=8
       If foc=8 Then charBody(0,coz)=charBody(0,coz)-1 : PlaySound sMenuBrowse : keytim=8
       If foc=9 Then charArms(0,coz)=charArms(0,coz)-1 : PlaySound sMenuBrowse : keytim=8
       If foc=10 Then charGloves(0,coz)=charGloves(0,coz)-1 : PlaySound sMenuBrowse : keytim=8
       If foc=11 Then charShorts(0,coz)=charShorts(0,coz)-1 : PlaySound sMenuBrowse : keytim=8
       If foc=12 Then charLegs(0,coz)=charLegs(0,coz)-1 : charShoes(0,coz)=charLegs(0,coz) : PlaySound sMenuBrowse : keytim=8
       If foc=13 Then charShoes(0,coz)=charShoes(0,coz)-1 : PlaySound sMenuBrowse : keytim=8
	  EndIf
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or (MouseDown(1) And MouseX()>rX#(400) And editExamine=0)
	  If gamAgreement(13)=0 Or game=0
	   If foc=1 Then charBaggy(0,coz)=charBaggy(0,coz)+1 : PlaySound sMenuBrowse : keytim=15
	   If foc=2 Then charHatStyle(0,coz)=charHatStyle(0,coz)+1 : PlaySound sMenuBrowse : keytim=10
	   If foc=3 Then charHat(0,coz)=charHat(0,coz)+1 : PlaySound sMenuBrowse : keytim=8
	   If foc=4 Then charSpecs(0,coz)=charSpecs(0,coz)+1 : PlaySound sMenuBrowse : keytim=10
	  EndIf
	  If gamAgreement(14)=0 Or game=0 
	   If foc=5 Then charHairStyle(0,coz)=charHairStyle(0,coz)+1 : PlaySound sMenuBrowse : keytim=8
       If foc=6 Then charHair(0,coz)=charHair(0,coz)+1 : PlaySound sMenuBrowse : keytim=8
      EndIf
      If gamAgreement(13)=0 Or game=0 
       If foc=7 And (game=0 Or screenAgenda=5) Then charFace(0,coz)=charFace(0,coz)+1 : PlaySound sMenuBrowse : keytim=8
       If foc=8 Then charBody(0,coz)=charBody(0,coz)+1 : PlaySound sMenuBrowse : keytim=8
       If foc=9 Then charArms(0,coz)=charArms(0,coz)+1 : PlaySound sMenuBrowse : keytim=8
       If foc=10 Then charGloves(0,coz)=charGloves(0,coz)+1 : PlaySound sMenuBrowse : keytim=8
       If foc=11 Then charShorts(0,coz)=charShorts(0,coz)+1 : PlaySound sMenuBrowse : keytim=8
       If foc=12 Then charLegs(0,coz)=charLegs(0,coz)+1 : charShoes(0,coz)=charLegs(0,coz) : PlaySound sMenuBrowse : keytim=8
       If foc=13 Then charShoes(0,coz)=charShoes(0,coz)+1 : PlaySound sMenuBrowse : keytim=8
	  EndIf
	 EndIf 
	 ;randomize
	 If KeyDown(57)
	  PlaySound sMenuBrowse : keytim=10 
	  If gamAgreement(13)=0 Or game=0
	   If foc=1 Then charBaggy(0,coz)=Rnd(0,3)
	   If foc=2 Then charHatStyle(0,coz)=Rnd(0,no_hatstyles)
	   If foc=3 Then charHat(0,coz)=Rnd(1,no_hats)
	   If foc=4 Then charSpecs(0,coz)=Rnd(1,no_specs)
	  EndIf
	  If gamAgreement(14)=0 Or game=0
	   If foc=5 Then charHairStyle(0,coz)=Rnd(1,no_hairstyles)
       If foc=6 Then charHair(0,coz)=Rnd(1,no_hairs)
      EndIf
      If gamAgreement(13)=0 Or game=0 
       If foc=7 And (game=0 Or screenAgenda=5) Then charFace(0,coz)=Rnd(1,no_faces)
       If foc=8 Then charBody(0,coz)=Rnd(1,no_bodies)
       If foc=9 Then charArms(0,coz)=Rnd(1,no_arms)
       If foc=10 Then charGloves(0,coz)=Rnd(1,no_gloves)
       If foc=11 Then charShorts(0,coz)=Rnd(0,no_shorts)
       If foc=12 Then charLegs(0,coz)=Rnd(1,no_legs) : charShoes(0,coz)=charLegs(0,coz)
       If foc=13 Then charShoes(0,coz)=Rnd(1,no_legs)
	  EndIf
	 EndIf  
	EndIf  
	
    ;UPDATE MODEL
	;check limits
	CheckLimits(0)
	;starting limitations
	If screenAgenda=5
	 charPopularity(0)=50
	 charManager(0)=0
	EndIf
	;consistency
	For count=1 To 3
	 charHairStyle(0,count)=charHairStyle(0,pCostume(cyc))
	 charHair(0,count)=charHair(0,pCostume(cyc))
	 charFace(0,count)=charFace(0,pCostume(cyc))
	Next 
	;costume
	pGloves(cyc)=1  
	If pCostume(cyc)<>1 Or (page=4 And foc=9) Then pGloves(cyc)=0 
	ApplyCostume(cyc)
	EntityTexture FindChild(p(cyc),"Head"),tEyes(charEyes(0)),0,3  
	;add belt
	belt=0 
	If page=2 And foc=3
	 If charFed(0)=<3 Then belt=charFed(0) Else belt=3
	EndIf
	ApplyBelt(cyc,belt)
	;scale
	scaler#=0.055+(GetPercent#(charHeight(0),24)/10000)
    ScaleEntity p(cyc),scaler#,scaler#,scaler# 
    ;orientation
    If MouseX()>rX#(120) And MouseX()<rX#(300) And MouseY()>rY#(100) And MouseY()<rY#(550)
     If (MouseDown(1) Or MouseDown(2)) And editExamine=0 Then PlaySound sMenuSelect : editExamine=1
    EndIf
    If MouseDown(1)=0 And MouseDown(2)=0 And editExamine=1 Then PlaySound sMenuSelect : editExamine=0
    If editExamine=1
     TurnEntity p(cyc),0,MouseXSpeed()+360,0
    Else
     RotateEntity p(cyc),0,345,0
    EndIf
	;shadows
	For limb=1 To 50
     If pShadow(cyc,limb)>0
      RotateEntity pShadow(cyc,limb),90,EntityYaw(pLimb(cyc,limb),1),0
      PositionEntity pShadow(cyc,limb),EntityX(pLimb(cyc,limb),1),pY#(cyc)+0.4,EntityZ(pLimb(cyc,limb),1)
      If go>0 Then EntityAlpha pShadow(cyc,limb),0
     EndIf
    Next  
    ;animations
    oldState=pState(cyc)
    pState(cyc)=pCostume(cyc)
    If pState(cyc)=1 And page<>4 And (page<>0 Or foc<>4) Then pState(cyc)=10+charStance(0)
    If page=2 And foc=2 Then pState(cyc)=20+charStance(0)
    If page=2 And foc=3 Then pState(cyc)=29+charBeltStyle(0)
    If page=2 And foc=>4 And foc=<6
     pState(cyc)=100+charTaunt(0,foc-3)
    EndIf
    If page=3 And foc=>1 And foc=<10
     pState(cyc)=200+charPunch(0,foc)
    EndIf
    If pState(cyc)<>oldState
     pAnimTim(cyc)=0
     If pState(cyc)<20 Then Animate p(cyc),1,Rnd#(0.05,0.25),pSeq(cyc,pState(cyc)),20
     If pState(cyc)=>20 And pState(cyc)<30 
      pSpeed#(cyc)=0.05+(Float(charAgility(0))/250)
      If pSpeed#(cyc)<0.2 Then pSpeed#(cyc)=0.2
      Animate p(cyc),1,pSpeed#(cyc)*3,pSeq(cyc,pState(cyc)),20
     EndIf
     If pState(cyc)=>30 And pState(cyc)<40 Then Animate p(cyc),1,0.5,pSeq(cyc,pState(cyc)),20
     If pState(cyc)=>101 And pState(cyc)=<200 Then Animate p(cyc),1,tauntSpeed#(pState(cyc)-100),pSeq(cyc,pState(cyc)),tauntTransition(pState(cyc)-100)
     If pState(cyc)=>201 And pState(cyc)=<300 Then Animate p(cyc),3,PercentOf#(punchSpeed#(pState(cyc)-200),75),pSeq(cyc,pState(cyc)),punchTransition(pState(cyc)-200)
    EndIf
    pAnimTim(cyc)=pAnimTim(cyc)+1
    If pState(cyc)=>101 And pState(cyc)=<200
     If pAnimTim(cyc)>tauntLength(pState(cyc)-100)/tauntSpeed#(pState(cyc)-100) And tauntLoop(pState(cyc)-100)=0 Then pState(cyc)=1
    EndIf
    If pState(cyc)=>201 And pState(cyc)=<300
     If pAnimTim(cyc)>punchLength(pState(cyc)-200)/PercentOf#(punchSpeed#(pState(cyc)-200),75) Then pState(cyc)=1
    EndIf

    ;MANAGE MUSIC
	;initiate preview
	If page=2 And foc=>7 And foc=<8
	 If charTheme(0)<>oldTheme
	  charThemePitch(0)=22050
      PlayTheme(0) : editThemeTest=1
     EndIf
     If charThemePitch(0)<>oldPitch 
      If editThemeTest=0 Then PlayTheme(0) : editThemeTest=1
      ChannelPitch chTheme,charThemePitch(0)
     EndIf
    Else
     ;restore main theme
     If editThemeTest=1 Then PlayTheme(-1) : editThemeTest=0
    EndIf 

    ;HAT POSITIONING
    ;changer#=0.01
    ;If KeyDown(57) Then changer#=changer#*10
    ;change position 
    ;If KeyDown(203) Then hatX#=hatX#-changer#
    ;If KeyDown(205) Then hatX#=hatX#+changer#
    ;If KeyDown(200) Then hatZ#=hatZ#-changer#
    ;If KeyDown(208) Then hatZ#=hatZ#+changer#
    ;If KeyDown(44) Then hatY#=hatY#-changer#
    ;If KeyDown(30) Then hatY#=hatY#+changer#
    ;change orientation
    ;If KeyDown(36) Then hatXA#=hatXA#-changer#
    ;If KeyDown(38) Then hatXA#=hatXA#+changer#
    ;If KeyDown(23) Then hatZA#=hatZA#-changer#
    ;If KeyDown(37) Then hatZA#=hatZA#+changer#
    ;If KeyDown(35) Then hatYA#=hatYA#-changer#
    ;If KeyDown(21) Then hatYA#=hatYA#+changer#
    ;execute changes
    ;PositionEntity FindChild(p(cyc),"Hat"),hatX#,hatY#,hatZ#
    ;RotateEntity FindChild(p(cyc),"Hat"),hatXA#,hatYA#,hatZA# 

    ;prepare to take photo
    If go=1
     CameraClsColor cam,25,5,5
     CameraClsMode cam,1,1
    EndIf

 UpdateWorld
 Next
 ;underlying images
 If go<>1
  DrawImage gBackground,rX#(400),rY#(300)
  DrawImage gLogo(1),rX#(400),rY#(125)
 EndIf
 RenderWorld 1

 ;DISPLAY
 advice$="" : adviceX=0 : adviceY=0
 ;0. MAIN MENU
 If page=0
  ;main options
  x=590 : y=250
  DrawOption(1,rX#(x),rY#(y),"PROFILE","") : y=y+38
  DrawOption(2,rX#(x),rY#(y),"GIMMICK","") : y=y+38
  DrawOption(3,rX#(x),rY#(y),"MOVE SET","") : y=y+45
  DrawOption(4,rX#(x),rY#(y),"BOXING COSTUME","") : y=y+38
  DrawOption(5,rX#(x),rY#(y),"CASUAL COSTUME","") : y=y+38
  DrawOption(6,rX#(x),rY#(y),"REFEREE COSTUME","") : y=y+38
  If screenAgenda=5 Then namer$=">>> START CAREER >>>" Else namer$="<<< SAVE & EXIT <<<"
  DrawOption(7,rX#(x),rY#(510),namer$,"")
 EndIf
 ;1. PROFILE DISPLAY
 If page=1
  ;main options
  x=590 : y=141
  DrawOption(1,rX#(x),rY#(y),"Name",charName$(0)) : y=y+36
  DrawOption(2,rX#(x),rY#(y),"Age",charAge(0)+" yrs") : y=y+32
  DrawOption(3,rX#(x),rY#(y),"Height",GetHeight$(charHeight(0))) : y=y+32
  DrawOption(4,rX#(x),rY#(y),"Weight",TranslateWeight(0)+"lbs ("+textBuild$(GetModel(0))+")")
  If foc=4 And editModel<>GetModel(0) And adviceX=0 And adviceY=0 And flashTim=<30
   SetFont font(1) 
   Outline("(Press ENTER to update model)",rX#(x),rY#(y)+12,0,0,0,100,200,100)
  EndIf
  y=y+36
  DrawOption(5,rX#(x),rY#(y),"Popularity",charPopularity(0)+"%") : y=y+32
  If charFed(0)=4
   DrawOption(6,rX#(x),rY#(y),"Training",charTraining(0)+"%") : y=y+32
   DrawOption(7,rX#(x),rY#(y),"Medical",charMedical(0)+"%") : y=y+32
   DrawOption(8,rX#(x),rY#(y),"Business",charBusiness(0)+"%") : y=y+32
   DrawOption(9,rX#(x),rY#(y),"Inspiration",charInspiration(0)+"%") : y=y+32
   DrawOption(10,rX#(x),rY#(y),"Attitude",charAttitude(0)+"%") : y=y+32
   DrawOption(11,rX#(x),rY#(y),"Happiness",charHappiness(0)+"%") : y=y+36
  Else
   DrawOption(6,rX#(x),rY#(y),"Power",charPower(0)+"%") : CareerPoints(6,rX#(x),rY#(y)) : y=y+32
   DrawOption(7,rX#(x),rY#(y),"Reach",charReach(0)+"%") : CareerPoints(7,rX#(x),rY#(y)) : y=y+32
   DrawOption(8,rX#(x),rY#(y),"Dexterity",charDexterity(0)+"%") : CareerPoints(8,rX#(x),rY#(y)) : y=y+32
   DrawOption(9,rX#(x),rY#(y),"Agility",charAgility(0)+"%") : CareerPoints(9,rX#(x),rY#(y)) : y=y+32
   DrawOption(10,rX#(x),rY#(y),"Stamina",charStamina(0)+"%") : CareerPoints(10,rX#(x),rY#(y)) : y=y+32
   DrawOption(11,rX#(x),rY#(y),"Toughness",charToughness(0)+"%") : CareerPoints(11,rX#(x),rY#(y)) : y=y+36
  EndIf 
  DrawOption(12,rX#(x),rY#(510),"<<< BACK <<<","")
  ;enter name
  If EnterName() Or ButtonPressed() Or (MouseDown(1) And MouseX()>rX#(400) And editExamine=0)
   If gamAgreement(15)=0 Or game=0
    If foc=1 And blockImage=0 And gotim>40 And keytim=0
     PlaySound sMenuBrowse : keytim=20 : FlushKeys()
     DrawOption(1,rX#(x),rY#(141),"Name","     ") : Flip
     Locate rX#(x)+10,rY#(141)-10 : Color 0,0,0
     SetFont font(3) 
     oldName$=charName$(0)
     charName$(0)=Left$(Input$(""),20) 
     If charName$(0)="" Then charName$(0)=oldName$
    EndIf
   EndIf
  EndIf
 EndIf
 ;2. GIMMICK DISPLAY
 If page=2
  ;main options
  x=590 : y=169
  DrawOption(1,rX#(x),rY#(y),"Demeanour",textEyes$(charEyes(0))) : y=y+32
  DrawOption(2,rX#(x),rY#(y),"Stance",stanceName$(charStance(0))) : y=y+32
  DrawOption(3,rX#(x),rY#(y),"Belt Style",textBeltStyle$(charBeltStyle(0))) : y=y+36
  DrawOption(4,rX#(x),rY#(y),"1st Taunt",tauntName$(charTaunt(0,1))) : y=y+32
  DrawOption(5,rX#(x),rY#(y),"2nd Taunt",tauntName$(charTaunt(0,2))) : y=y+32
  DrawOption(6,rX#(x),rY#(y),"Celebration",tauntName$(charTaunt(0,3))) : y=y+36
  If charTheme(0)>0 Then namer$=charTheme(0)+" / "+no_themes Else namer$="None"
  DrawOption(7,rX#(x),rY#(y),"Theme Tune",namer$) : y=y+32
  If charTheme(0)>0 Then namer$=GetFigure$(charThemePitch(0))+"kHz" Else namer$="N/A"
  DrawOption(8,rX#(x),rY#(y),"Theme Speed",namer$) : y=y+32
  DrawOption(9,rX#(x),rY#(y),"Light Show",textLight$(charLight(0))) : y=y+36
  If charManager(0)>0 Then namer$=charName$(charManager(0)) Else namer$="None"
  DrawOption(10,rX#(x),rY#(y),"Manager",namer$)
  If charManager(0)>0
   reveal=(64-PortraitHead#(charManager(0)))+10
   DrawImageRect charPhoto(charManager(0)),rX#(x),(rY#(y)+10)+(64-reveal),0,0,76,reveal
  EndIf
  DrawOption(11,rX#(x),rY#(510),"<<< BACK <<<","")
 EndIf
 ;3. MOVE SET DISPLAY
 If page=3
  ;main options
  x=590 : y=165
  DrawOption(1,rX#(x),rY#(y),"Upper Left Jab",punchName$(charPunch(0,1))) : y=y+32
  DrawOption(2,rX#(x),rY#(y),"Upper Right Jab",punchName$(charPunch(0,2))) : y=y+36
  DrawOption(3,rX#(x),rY#(y),"Upper Left Hook",punchName$(charPunch(0,3))) : y=y+32
  DrawOption(4,rX#(x),rY#(y),"Upper Right Hook",punchName$(charPunch(0,4))) : y=y+36
  DrawOption(5,rX#(x),rY#(y),"Lower Left Jab",punchName$(charPunch(0,5))) : y=y+32
  DrawOption(6,rX#(x),rY#(y),"Lower Right Jab",punchName$(charPunch(0,6))) : y=y+36
  DrawOption(7,rX#(x),rY#(y),"Lower Left Hook",punchName$(charPunch(0,7))) : y=y+32
  DrawOption(8,rX#(x),rY#(y),"Lower Right Hook",punchName$(charPunch(0,8))) : y=y+36
  DrawOption(9,rX#(x),rY#(y),"Left Special",punchName$(charPunch(0,9))) : y=y+32
  DrawOption(10,rX#(x),rY#(y),"Right Special",punchName$(charPunch(0,10))) : y=y+36
  DrawOption(11,rX#(x),rY#(510),"<<< BACK <<<","")
 EndIf
 ;4-6. APPEARANCE DISPLAY
 If page=>4 And page=<6
  ;main options
  x=590 : y=73 : coz=pCostume(cyc)
  DrawOption(1,rX#(x),rY#(y),"Clothing",textBaggy$(charBaggy(0,coz))) : y=y+32
  DrawOption(2,rX#(x),rY#(y),"Headwear",textHat$(charHatStyle(0,coz))) : y=y+32
  If charHatStyle(0,coz)>0 Then namer$=charHat(0,coz)+" / "+no_hats Else namer$="N/A"
  DrawOption(3,rX#(x),rY#(y),"Hat Design",namer$) : y=y+32
  DrawOption(4,rX#(x),rY#(y),"Eyewear",textSpecs$(charSpecs(0,coz))) : y=y+36
  DrawOption(5,rX#(x),rY#(y),"Hair Style",textHair$(charHairStyle(0,coz))) : y=y+32
  DrawOption(6,rX#(x),rY#(y),"Hair Colour",charHair(0,coz)+" / "+no_hairs) : y=y+32
  DrawOption(7,rX#(x),rY#(y),"Face",charFace(0,coz)+" / "+no_faces) : y=y+36
  DrawOption(8,rX#(x),rY#(y),"Body",charBody(0,coz)+" / "+no_bodies) : y=y+32
  DrawOption(9,rX#(x),rY#(y),"Arms",charArms(0,coz)+" / "+no_arms) : y=y+32
  If charGloves(0,coz)>0 Then namer$=charGloves(0,coz)+" / "+no_gloves Else namer$="None"
  DrawOption(10,rX#(x),rY#(y),"Gloves",namer$) : y=y+36
  If charShorts(0,coz)>0 Then namer$=charShorts(0,coz)+" / "+no_shorts Else namer$="None"
  DrawOption(11,rX#(x),rY#(y),"Shorts",namer$) : y=y+32
  DrawOption(12,rX#(x),rY#(y),"Legs",charLegs(0,coz)+" / "+no_legs) : y=y+32
  DrawOption(13,rX#(x),rY#(y),"Shoes",charShoes(0,coz)+" / "+no_legs) : y=y+36
  DrawOption(14,rX#(x),rY#(510),"<<< BACK <<<","")
 EndIf
 ;advice
 If adviceX>0 And adviceY>0 And flashTim=<30
  SetFont font(1) 
  Outline(advice$,rX#(adviceX),rY#(adviceY),0,0,0,200,100,100)
 EndIf
 ;hat diagnostics
 ;SetFont font(1) 
 ;Outline("TotalVidMem: "+GetFigure$(TotalVidMem()),rX#(100),150,0,0,0,255,255,255)
 ;Outline("AvailableVidMem: "+GetFigure$(AvailVidMem()),rX#(100),165,0,0,0,255,255,255)
 ;SetFont font(1)
 ;Outline("HatX#: "+hatX#,rX#(700),rY#(50),0,0,0,255,255,255)
 ;Outline("HatY#: "+hatY#,rX#(700),rY#(65),0,0,0,255,255,255)
 ;Outline("HatZ#: "+hatZ#,rX#(700),rY#(80),0,0,0,255,255,255)
 ;Outline("HatXA#: "+hatXA#,rX#(700),rY#(100),0,0,0,255,255,255)
 ;Outline("HatYA#: "+hatYA#,rX#(700),rY#(115),0,0,0,255,255,255)
 ;Outline("HatZA#: "+hatZA#,rX#(700),rY#(130),0,0,0,255,255,255)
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
 DrawImage gCursor,MouseX(),MouseY()
 If editExamine=0 And MouseX()>rX#(120) And MouseX()<rX#(300) And MouseY()>rY#(100) And MouseY()<rY#(550)
  SetFont font(0)
  Outline("CLICK TO EXAMINE",MouseX()+3,MouseY()-25,0,0,0,255,240,100)
 EndIf

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=>1 Then PlaySound sMenuGo Else PlaySound sMenuBack
;save changes
If go=>1
 Loader("Please Wait","Saving Character")
 ;take photo
 photoX#=210 : photoY#=300
 If pState(cyc)=2 Then photoX#=210 : photoY#=285
 If pState(cyc)=10 Then photoX#=200 : photoY#=285 
 If pState(cyc)=12 Or pState(cyc)=13 Then photoX#=205 : photoY#=295 
 If GraphicsWidth()=1280 And GraphicsHeight()=800
  charPhoto(editChar)=CreateImage(rY#(330),rY#(540))
  GrabImage charPhoto(editChar),rX#(photoX#+20),rY#(photoY#)
 Else
  charPhoto(editChar)=CreateImage(rX#(330),rY#(540))
  GrabImage charPhoto(editChar),rX#(photoX#),rY#(photoY#)
 EndIf
 ;update mask
 GetColor 1,rY#(300)
 charPhotoR(editChar)=ColorRed()
 charPhotoG(editChar)=ColorGreen()
 charPhotoB(editChar)=ColorBlue()
 MaskImage charPhoto(editChar),charPhotoR(editChar),charPhotoG(editChar),charPhotoB(editChar)
 ;save new image
 ResizeImage charPhoto(editChar),75,128
 SaveImage(charPhoto(editChar),"Data/Slot0"+slot+"/Portraits/Photo"+Dig$(editChar,100)+".bmp")
 ;save changes
 CopyChar(0,editChar)
 If charAge(editChar)<30 Then charPeaked(editChar)=0
 If charAge(editChar)>50 Then charPeaked(editChar)=1
 If game=0
  If (charManager(editChar)>0 And charContract(editChar)=0) Or (charManager(editChar)=0 And charContract(editChar)>0)
   GenerateContract(editChar)
  EndIf
  If charManager(editChar)>0
   charRelationship(editChar,charManager(editChar))=1
   charRelationship(charManager(editChar),editChar)=1
  EndIf 
 EndIf
 If game=0 Or screenAgenda=5 Then ResetOldValues(editChar)
 If editChar=no_chars+1
  no_chars=no_chars+1
  fedSize(fed)=fedSize(fed)+1
  fedRoster(fed,fedSize(fed))=editChar
  charRank(editChar)=fedSize(fed)
  SaveWorld(slot)
 EndIf
 SaveChars(slot)
EndIf
;free entities
FreeTimer timer
FreeEntity cam
FreeEntity light(1)
FreeEntity p(cyc)
For limb=1 To 50
 If pShadow(cyc,limb)>0
  FreeEntity pShadow(cyc,limb)
 EndIf
Next
;restore textures
If go=<0 Then Loader("Please Wait","Closing Editor")
RestoreTextures()
;proceed
screen=12
If game=1 Then screen=20
If game=1 And screenAgenda=5
 MoveChar(gamChar,GetClass(gamChar))
 JumpToRank(gamChar,fedSize(charFed(gamChar)))
 negTopic=0 : negChar=fedBooker(4)
 negSetting=1 : screen=53 
EndIf
End Function 

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;INITIALISE CREATION MODEL
Function LoadMuse(cyc)
 ;load model
 p(cyc)=LoadAnimMesh("Characters/Models/Model0"+GetModel(pChar(cyc))+".3ds")
 editModel=GetModel(pChar(cyc))
 HideEntity FindChild(p(cyc),"Barbell")
 HideEntity FindChild(p(cyc),"Trophy")
 ApplyBelt(cyc,0)
 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc) 
 RotateEntity p(cyc),0,345,0
 ;load animations
 For count=1 To 8
  pSeq(cyc,600+count)=LoadAnimSeq(p(cyc),"Characters/Sequences/Standard0"+count+".3ds")
 Next
 ;role identifiers
 pSeq(cyc,1)=ExtractAnimSeq(p(cyc),10,40,pSeq(cyc,601)) ;boxer
 pSeq(cyc,2)=ExtractAnimSeq(p(cyc),1730,1760,pSeq(cyc,601)) ;casual
 pSeq(cyc,3)=ExtractAnimSeq(p(cyc),985,1065,pSeq(cyc,604)) ;referee
 ;stance previews
 pSeq(cyc,10)=ExtractAnimSeq(p(cyc),1225,1285,pSeq(cyc,607)) ;power
 pSeq(cyc,11)=ExtractAnimSeq(p(cyc),10,40,pSeq(cyc,601)) ;normal
 pSeq(cyc,12)=ExtractAnimSeq(p(cyc),20,60,pSeq(cyc,605)) ;lowered
 pSeq(cyc,13)=ExtractAnimSeq(p(cyc),845,885,pSeq(cyc,605)) ;raised
 ;movement previews
 pSeq(cyc,20)=ExtractAnimSeq(p(cyc),340,400,pSeq(cyc,603)) ;walking
 pSeq(cyc,21)=ExtractAnimSeq(p(cyc),145,205,pSeq(cyc,601)) ;generic
 pSeq(cyc,22)=ExtractAnimSeq(p(cyc),70,130,pSeq(cyc,605)) ;lowered
 pSeq(cyc,23)=ExtractAnimSeq(p(cyc),895,955,pSeq(cyc,605)) ;raised
 ;misc gestures
 pSeq(cyc,30)=ExtractAnimSeq(p(cyc),1750,1910,pSeq(cyc,604)) ;belt on shoulder
 pSeq(cyc,31)=ExtractAnimSeq(p(cyc),1580,1740,pSeq(cyc,604)) ;belt around waist
 ;taunts
 For count=1 To no_taunts
  pSeq(cyc,100+count)=ExtractAnimSeq(p(cyc),tauntAnimStart(count),tauntAnimEnd(count),pSeq(cyc,tauntAnimSource(count)))
 Next
 ;punches
 For count=1 To 100
  If punchName$(count)<>""
   pSeq(cyc,200+count)=ExtractAnimSeq(p(cyc),punchAnimStart(count),punchAnimEnd(count),pSeq(cyc,punchAnimSource(count)))
  EndIf
 Next
 ;reset state
 Animate p(cyc),1,1,pSeq(cyc,1),0
 pState(cyc)=-1
 ;hat diagnostics
 ;hatX#=EntityX(FindChild(p(cyc),"Hat"))
 ;hatY#=EntityY(FindChild(p(cyc),"Hat"))
 ;hatZ#=EntityZ(FindChild(p(cyc),"Hat"))
 ;hatXA#=EntityPitch(FindChild(p(cyc),"Hat"))
 ;hatYA#=EntityYaw(FindChild(p(cyc),"Hat"))
 ;hatZA#=EntityRoll(FindChild(p(cyc),"Hat"))
 ;hatX#=2.43 : hatY#=42.16 : hatZ#=5.14 
 ;hatXA#=19.20 : hatYA#=-18.9 : hatZA#=-7.4
End Function

;IDENTIFY LIMBS
Function GetLimbs(cyc)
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
 If charBaggy(pChar(cyc),pCostume(cyc))=1 Or charBaggy(pChar(cyc),pCostume(cyc))=3
  pLimb(cyc,5)=FindChild(p(cyc),"Body_Bag")
 Else
  pLimb(cyc,5)=FindChild(p(cyc),"Body")
 EndIf 
 ;left arm
 pLimb(cyc,6)=FindChild(p(cyc),"L_Bicep")
 pLimb(cyc,7)=FindChild(p(cyc),"L_Arm")
 pLimb(cyc,8)=FindChild(p(cyc),"L_Hand")
 pLimb(cyc,9)=FindChild(p(cyc),"L_Thumb01")
 pLimb(cyc,10)=FindChild(p(cyc),"L_Thumb02")
 For count=1 To 8
  pLimb(cyc,10+count)=FindChild(p(cyc),"L_Finger0"+count)
 Next
 ;right arm
 pLimb(cyc,19)=FindChild(p(cyc),"R_Bicep")
 pLimb(cyc,20)=FindChild(p(cyc),"R_Arm")
 pLimb(cyc,21)=FindChild(p(cyc),"R_Hand")
 pLimb(cyc,22)=FindChild(p(cyc),"R_Thumb01")
 pLimb(cyc,23)=FindChild(p(cyc),"R_Thumb02")
 For count=1 To 8
  pLimb(cyc,23+count)=FindChild(p(cyc),"R_Finger0"+count)
 Next
 ;gloves
 pLimb(cyc,32)=FindChild(p(cyc),"L_Pad")
 pLimb(cyc,33)=FindChild(p(cyc),"R_Pad")
 pLimb(cyc,34)=FindChild(p(cyc),"L_Glove")
 pLimb(cyc,35)=FindChild(p(cyc),"R_Glove")
 ;shorts
 pLimb(cyc,36)=FindChild(p(cyc),"Hips")
 pLimb(cyc,37)=FindChild(p(cyc),"L_Short")
 pLimb(cyc,38)=FindChild(p(cyc),"R_Short")
 ;legs
 pLimb(cyc,39)=FindChild(p(cyc),"L_Thigh")
 If charBaggy(pChar(cyc),pCostume(cyc))=2 Or charBaggy(pChar(cyc),pCostume(cyc))=3
  pLimb(cyc,40)=FindChild(p(cyc),"L_Leg_Bag")
 Else
  pLimb(cyc,40)=FindChild(p(cyc),"L_Leg")
 EndIf
 pLimb(cyc,41)=FindChild(p(cyc),"L_Foot")
 pLimb(cyc,42)=FindChild(p(cyc),"R_Thigh")  
 If charBaggy(pChar(cyc),pCostume(cyc))=2 Or charBaggy(pChar(cyc),pCostume(cyc))=3 
  pLimb(cyc,43)=FindChild(p(cyc),"R_Leg_Bag")
 Else
  pLimb(cyc,43)=FindChild(p(cyc),"R_Leg")
 EndIf
 pLimb(cyc,44)=FindChild(p(cyc),"R_Foot")
End Function

;MAJOR LIMB?
Function MajorLimb(limb)
 value=1
 If limb=>9 And limb=<18 Then value=0 ;left fingers
 If limb=>22 And limb=<31 Then value=0 ;right fingers
 If limb=>32 And limb=<35 Then value=0 ;gloves
 If limb=>37 And limb=<38 Then value=0 ;shorts
 Return value
End Function

;DETERMINE RACE
Function GetRace(char) ;1=white, 2=asian, 3=black
 value=1
 If tFaceType(charFace(char,1))>0 Then value=tFaceType(charFace(char,1))
 Return value
End Function

;DETERMINE GENDER
Function GetGender(char) ;0=male, 1=female
 value=0
 ;If charModel(char,1)=>14 Then value=1
 Return value
End Function

;TRANSLATE WEIGHT (in relation to height)
Function TranslateWeight(char)
 factor=GetPercent#(charHeight(char)+24,24)
 value=PercentOf#(charWeight(char),factor)
 Return value
End Function

;GET MODEL (from base weight)
Function GetModel(char)
 value=0
 If charWeight(char)<125 Then value=1 ;slim
 If charWeight(char)=>125 And charWeight(char)<175 Then value=2 ;normal
 If charWeight(char)=>175 And charWeight(char)<200 Then value=3 ;muscular
 If charWeight(char)=>200 And charWeight(char)<225 Then value=4 ;chubby
 If charWeight(char)=>225 And charWeight(char)<250 Then value=5 ;fat   
 If charWeight(char)=>250 Then value=6 ;obese
 Return value
End Function

;GET WEIGHT CLASS (from real weight)
Function GetClass(char)
 value=3 ;heavyweight
 If TranslateWeight(char)<300 Then value=2 ;middleweight
 If TranslateWeight(char)<200 Then value=1 ;lightweight
 Return value
End Function

;GET VOICE TONE
Function GetVoice(cyc)
 voice=24000-(TranslateWeight(pChar(cyc))*10)
 Return voice
End Function

;PICK OUT HEAD IN PORTRAIT
Function PortraitHead#(char)
 factor#=GetPercent#(charHeight(char),24)
 value=Int(22.0+PercentOf#(19,factor#))
 Return value
End Function

;APPLY COSTUME
Function ApplyCostume(cyc)
 GetLimbs(cyc)
 ApplyHairstyle(cyc,charHatStyle(pChar(cyc),pCostume(cyc)))
 ApplyHeadwear(cyc)
 ApplyEyewear(cyc)
 ApplyClothing(cyc) 
End Function

;REMOVE ALL HAIR
Function RemoveHair(cyc)
 For limb=1 To 20
  If FindChild(p(cyc),hairFile$(limb))>0
   EntityAlpha FindChild(p(cyc),hairFile$(limb)),0
  EndIf
 Next
End Function

;APPLY HAIRSTYLE
Function ApplyHairstyle(cyc,headwear)
 ;identify variables
 char=pChar(cyc)
 costume=pCostume(cyc)
 ;hide all by default
 RemoveHair(cyc)
 ;determine style
 showHairA$="" : showHairB$=""
 If charHairStyle(char,costume)=5 Then showHairA$="H_Bald" : showHairB$=""
 If charHairStyle(char,costume)=6 Then showHairA$="H_Oaf" : showHairB$=""
 If charHairStyle(char,costume)=7 Then showHairA$="H_Recede" : showHairB$=""
 If charHairStyle(char,costume)=8 Then showHairA$="H_Short" : showHairB$=""
 If charHairStyle(char,costume)=9 Then showHairA$="H_Raised" : showHairB$=""
 If charHairStyle(char,costume)=10 Then showHairA$="H_Quiff" : showHairB$=""
 If charHairStyle(char,costume)=11 Then showHairA$="H_Side" : showHairB$=""
 If charHairStyle(char,costume)=12 Then showHairA$="H_Part" : showHairB$=""
 If charHairStyle(char,costume)=13 Then showHairA$="H_Mop" : showHairB$=""
 If charHairStyle(char,costume)=14 Then showHairA$="H_Thick" : showHairB$=""
 If charHairStyle(char,costume)=15 Then showHairA$="H_Full" : showHairB$=""
 If charHairStyle(char,costume)=16 Then showHairA$="H_Curly" : showHairB$=""
 If charHairStyle(char,costume)=17 Then showHairA$="H_Afro" : showHairB$=""
 If charHairStyle(char,costume)=18 Then showHairA$="H_Buzz" : showHairB$=""
 If charHairStyle(char,costume)=19 Then showHairA$="H_Spikey" : showHairB$=""
 If charHairStyle(char,costume)=20 Then showHairA$="H_Punk" : showHairB$=""
 If charHairStyle(char,costume)=21 Then showHairA$="H_Rows" : showHairB$=""
 If charHairStyle(char,costume)=22 Then showHairA$="H_Bald" : showHairB$="H_Pony"
 If charHairStyle(char,costume)=23 Then showHairA$="H_Recede" : showHairB$="H_Pony"
 If charHairStyle(char,costume)=24 Then showHairA$="H_Short" : showHairB$="H_Pony"
 If charHairStyle(char,costume)=25 Then showHairA$="H_Raised" : showHairB$="H_Pony"
 If charHairStyle(char,costume)=26 Then showHairA$="H_Quiff" : showHairB$="H_Pony"
 If charHairStyle(char,costume)=27 Then showHairA$="H_Side" : showHairB$="H_Pony"
 If charHairStyle(char,costume)=28 Then showHairA$="H_Part" : showHairB$="H_Pony"
 If charHairStyle(char,costume)=29 Then showHairA$="H_Mop" : showHairB$="H_Pony"
 If charHairStyle(char,costume)=30 Then showHairA$="H_Thick" : showHairB$="H_Pony"
 If charHairStyle(char,costume)=31 Then showHairA$="H_Curly" : showHairB$="H_Pony"
 If charHairStyle(char,costume)=32 Then showHairA$="H_Punk" : showHairB$="H_Pony"
 If charHairStyle(char,costume)=33 Then showHairA$="H_Rows" : showHairB$="H_Pony"
 If charHairStyle(char,costume)=34 Then showHairA$="H_Oaf" : showHairB$="H_Long"
 If charHairStyle(char,costume)=35 Then showHairA$="H_Recede" : showHairB$="H_Long"
 If charHairStyle(char,costume)=36 Then showHairA$="H_Short" : showHairB$="H_Long"
 If charHairStyle(char,costume)=37 Then showHairA$="H_Raised" : showHairB$="H_Long"
 If charHairStyle(char,costume)=38 Then showHairA$="H_Quiff" : showHairB$="H_Long"
 If charHairStyle(char,costume)=39 Then showHairA$="H_Side" : showHairB$="H_Long"
 If charHairStyle(char,costume)=40 Then showHairA$="H_Part" : showHairB$="H_Long"
 If charHairStyle(char,costume)=41 Then showHairA$="H_Mop" : showHairB$="H_Long"
 If charHairStyle(char,costume)=42 Then showHairA$="H_Thick" : showHairB$="H_Long"
 If charHairStyle(char,costume)=43 Then showHairA$="H_Full" : showHairB$="H_Long"
 If charHairStyle(char,costume)=44 Then showHairA$="H_Curly" : showHairB$="H_Long"
 If charHairStyle(char,costume)=45 Then showHairA$="H_Punk" : showHairB$="H_Long"
 If charHairStyle(char,costume)=46 Then showHairA$="H_Rows" : showHairB$="H_Long"
 If KeyDown(25) Then showHairB$="H_Pony" 
 If KeyDown(38) Then showHairB$="H_Long"
 ;hat logic
 If showHairA$<>""
  If headwear=1
   If showHairA$="H_Side" Or showHairA$="H_Mop" Then showHairA$="H_Part"
  EndIf
  If headwear=2 Then showHairA$="" : showHairB$=""
  If headwear=>3
   If showHairA$="H_Buzz"
    showHairA$=""
   Else
    showHairA$="H_Bald"
    If charHairStyle(char,costume)=6 Or charHairStyle(char,costume)=15 Or charHairStyle(char,costume)=34 Or charHairStyle(char,costume)=43 Then showHairA$="H_Oaf"
   EndIf
  EndIf
 EndIf
 ;compose hair
 If showHairA$<>""
  EntityAlpha FindChild(p(cyc),showHairA$),1
  EntityTexture FindChild(p(cyc),showHairA$),tHair(charHair(char,costume));,0,1
  tHairAccess(charHair(char,costume))=1
 EndIf
 If showHairB$<>""
  EntityAlpha FindChild(p(cyc),showHairB$),1 
  EntityTexture FindChild(p(cyc),showHairB$),tHair(charHair(char,costume));,0,1
  tHairAccess(charHair(char,costume))=1
  If showHairB$="H_Pony" Then EntityTexture FindChild(p(cyc),showHairB$),tPony,0,2
 EndIf
 ;add shaved layer
 If charHairStyle(char,costume)=>1 And charHairStyle(char,costume)=<4
  EntityTexture FindChild(p(cyc),"Head"),tShaved(charHairStyle(char,costume)),0,2
 Else
  EntityTexture FindChild(p(cyc),"Head"),tMouth(0),0,2 
 EndIf
 If charHairStyle(char,costume)=18 Or charHairStyle(char,costume)=21 Or charHairStyle(char,costume)=33 Or charHairStyle(char,costume)=46
  EntityTexture FindChild(p(cyc),"Head"),tShaved(3),0,2
 EndIf
End Function

;APPLY HEADWEAR
Function ApplyHeadwear(cyc)
 ;identify variables
 char=pChar(cyc)
 costume=pCostume(cyc)
 ;hide by default
 For count=1 To 2
  HideEntity FindChild(p(cyc),"Band0"+count)
 Next
 HideEntity FindChild(p(cyc),"Bandana")
 HideEntity FindChild(p(cyc),"Cap")
 HideEntity FindChild(p(cyc),"Hat")
 ;headband
 If charHatStyle(char,costume)=1
  For count=1 To 2
   ShowEntity FindChild(p(cyc),"Band0"+count)
   EntityTexture FindChild(p(cyc),"Band0"+count),tHat(charHat(char,costume)),0,1 
   tHatAccess(charHat(char,costume))=1
  Next
  If charHairStyle(char,costume)=>5
   If charHairStyle(char,costume)<>18 And charHairStyle(char,costume)<>20 And charHairStyle(char,costume)<>21 And charHairStyle(char,costume)<>32 And charHairStyle(char,costume)<>33 And charHairStyle(char,costume)<>45 And charHairStyle(char,costume)<>46
    HideEntity FindChild(p(cyc),"Band02")
   EndIf
  EndIf
 EndIf
 ;bandana
 If charHatStyle(char,costume)=2
  HideEntity FindChild(p(cyc),"L_Ear")
  HideEntity FindChild(p(cyc),"R_Ear")
  ShowEntity FindChild(p(cyc),"Bandana")
  EntityTexture FindChild(p(cyc),"Bandana"),tHat(charHat(char,costume)),0,1 
  tHatAccess(charHat(char,costume))=1
 Else
  ShowEntity FindChild(p(cyc),"L_Ear")
  ShowEntity FindChild(p(cyc),"R_Ear")
 EndIf
 ;caps
 If charHatStyle(char,costume)=>3 And charHatStyle(char,costume)=<6
  ShowEntity FindChild(p(cyc),"Cap")
  EntityTexture FindChild(p(cyc),"Cap"),tHat(charHat(char,costume)),0,1
  tHatAccess(charHat(char,costume))=1
  PositionEntity FindChild(p(cyc),"Cap"),-0.33,34.39,3.45 
  If charHairStyle(char,costume)=<1 Then PositionEntity FindChild(p(cyc),"Cap"),-0.33,34.39,6.6
  RotateEntity FindChild(p(cyc),"Cap"),0,0,0
  If charHatStyle(char,costume)=4 ;tipped variation
   PositionEntity FindChild(p(cyc),"Cap"),1.03,41.19,5.06 
   If charHairStyle(char,costume)=<4 Then PositionEntity FindChild(p(cyc),"Cap"),2.11,39.19,9.73 
   RotateEntity FindChild(p(cyc),"Cap"),18.60,-21.79,0
  EndIf
  If charHatStyle(char,costume)=5 ;raised variation
   PositionEntity FindChild(p(cyc),"Cap"),-1.15,37.03,1.97 
   If charHairStyle(char,costume)=<4 Then PositionEntity FindChild(p(cyc),"Cap"),-0.52,35.03,5.61
   RotateEntity FindChild(p(cyc),"Cap"),-25.1,12.5,0
  EndIf
  If charHatStyle(char,costume)=6 ;reversed variation
   PositionEntity FindChild(p(cyc),"Cap"),0.05,32.4,3.54
   If charHairStyle(char,costume)=<4 Then PositionEntity FindChild(p(cyc),"Cap"),0.05,30.4,6.54 
   RotateEntity FindChild(p(cyc),"Cap"),23.77,180.9,0
  EndIf
 EndIf
 ;hats
 If charHatStyle(char,costume)=>7 And charHatStyle(char,costume)=<9
  ShowEntity FindChild(p(cyc),"Hat")
  EntityTexture FindChild(p(cyc),"Hat"),tHat(charHat(char,costume)),0,1
  tHatAccess(charHat(char,costume))=1
  PositionEntity FindChild(p(cyc),"Hat"),-0.33,34.39,3.45 
  If charHairStyle(char,costume)=<4 Then PositionEntity FindChild(p(cyc),"Hat"),-0.33,34.39,6.6
  RotateEntity FindChild(p(cyc),"Hat"),0,0,0
  If charHatStyle(char,costume)=8 ;tipped variation
   PositionEntity FindChild(p(cyc),"Hat"),2.43,41.62,5.14 
   If charHairStyle(char,costume)=<4 Then PositionEntity FindChild(p(cyc),"Hat"),2.43,39.62,6.14 
   RotateEntity FindChild(p(cyc),"Hat"),20,-18.9,-7.4
   If charSpecs(char,costume)>0
    PositionEntity FindChild(p(cyc),"Hat"),2.43,42.16,5.14  
    RotateEntity FindChild(p(cyc),"Hat"),16.9,-18.9,-7.4
   EndIf
  EndIf
  If charHatStyle(char,costume)=9 ;raised variation
   PositionEntity FindChild(p(cyc),"Hat"),1.69,40.73,1.22 
   If charHairStyle(char,costume)=<4 Then PositionEntity FindChild(p(cyc),"Hat"),1.69,36.44,4.45
   RotateEntity FindChild(p(cyc),"Hat"),-21.47,2.4,0
  EndIf
 EndIf
End Function

;APPLY EYEWEAR
Function ApplyEyewear(cyc)
 ;identify variables
 char=pChar(cyc)
 costume=pCostume(cyc)
 ;hide by default
 HideEntity FindChild(p(cyc),"Specs")
 HideEntity FindChild(p(cyc),"Lens01")
 HideEntity FindChild(p(cyc),"Lens02")
 HideEntity FindChild(p(cyc),"Patch")
 If charSpecs(char,costume)=>1 And charSpecs(char,costume)=<7
  ;compose specs
  ShowEntity FindChild(p(cyc),"Specs")
  EntityShininess FindChild(p(cyc),"Specs"),0.5
  For count=1 To 2
   ShowEntity FindChild(p(cyc),"Lens0"+count)
   EntityColor FindChild(p(cyc),"Lens0"+count),255,255,255
   EntityAlpha FindChild(p(cyc),"Lens0"+count),0.2
   EntityShininess FindChild(p(cyc),"Lens0"+count),1
  Next
  ;golden frame
  If charSpecs(char,costume)=1 
   EntityTexture FindChild(p(cyc),"Specs"),tSpecs(1)
  EndIf
  ;silver frame
  If charSpecs(char,costume)=2 
   EntityTexture FindChild(p(cyc),"Specs"),tSpecs(2)
  EndIf
  ;black frame
  If charSpecs(char,costume)=3 
   EntityTexture FindChild(p(cyc),"Specs"),tSpecs(3)
  EndIf
  ;amber lenses
  If charSpecs(char,costume)=4 
   EntityTexture FindChild(p(cyc),"Specs"),tSpecs(1)
   For count=1 To 2
    EntityColor FindChild(p(cyc),"Lens0"+count),100,30,0
    EntityAlpha FindChild(p(cyc),"Lens0"+count),0.5
   Next
  EndIf
  ;yellow lenses
  If charSpecs(char,costume)=5 
   EntityTexture FindChild(p(cyc),"Specs"),tSpecs(3)
   For count=1 To 2
    EntityColor FindChild(p(cyc),"Lens0"+count),255,240,0
    EntityAlpha FindChild(p(cyc),"Lens0"+count),0.5
   Next
  EndIf
  ;black shades
  If charSpecs(char,costume)=6
   EntityTexture FindChild(p(cyc),"Specs"),tSpecs(3)
   For count=1 To 2
    EntityColor FindChild(p(cyc),"Lens0"+count),0,0,0
    EntityAlpha FindChild(p(cyc),"Lens0"+count),0.75
   Next
  EndIf
  ;gold-rimmed shades
  If charSpecs(char,costume)=7
   EntityTexture FindChild(p(cyc),"Specs"),tSpecs(1)
   For count=1 To 2
    EntityColor FindChild(p(cyc),"Lens0"+count),0,0,0
    EntityAlpha FindChild(p(cyc),"Lens0"+count),0.75
   Next
  EndIf
 EndIf
 ;eye-patch
 If charSpecs(char,costume)=8
  ShowEntity FindChild(p(cyc),"Patch")
 EndIf
End Function

;APPLY CLOTHING
Function ApplyClothing(cyc)
 ;identify variables
 char=pChar(cyc)
 costume=pCostume(cyc)
 ;head
 For limb=1 To 4
  EntityTexture pLimb(cyc,limb),tFace(charFace(char,costume)),0,1
  tFaceAccess(charFace(char,costume))=1
  If limb=>2 And limb=<3 Then EntityTexture pLimb(cyc,limb),tEars,0,3
 Next
 ;body
 limb=5
 EntityTexture pLimb(cyc,limb),tMouth(0),0,2
 EntityTexture pLimb(cyc,limb),tBody(charBody(char,costume)),0,1
 tBodyAccess(charBody(char,costume))=1
 If GetRace(char)>1 And tBodyType(charBody(char,costume))>0
  EntityTexture pLimb(cyc,limb),tBodyShade(tBodyType(charBody(char,costume))+(GetRace(char)-2)),0,2  
  tBodyShadeAccess(tBodyType(charBody(char,costume))+(GetRace(char)-2))=1
 EndIf
 If charBaggy(char,costume)=1 Or charBaggy(char,costume)=3
  EntityAlpha FindChild(p(cyc),"Body_Bag"),1
  EntityAlpha FindChild(p(cyc),"Body"),0
 Else
  EntityAlpha FindChild(p(cyc),"Body"),1
  EntityAlpha FindChild(p(cyc),"Body_Bag"),0
 EndIf
 ;arms
 For limb=6 To 31
  EntityTexture pLimb(cyc,limb),tMouth(0),0,2
  EntityTexture pLimb(cyc,limb),tArm(charArms(char,costume)),0,1
  tArmAccess(charArms(char,costume))=1
  If GetRace(char)>1 And tArmType(charArms(char,costume))>0
   EntityTexture pLimb(cyc,limb),tArmShade(tArmType(charArms(char,costume))+(GetRace(char)-2)),0,2
   tArmShadeAccess(tArmType(charArms(char,costume))+(GetRace(char)-2))=1
  EndIf
 Next
 ;gloves
 If charGloves(char,1)>0
  For limb=32 To 35
   EntityTexture pLimb(cyc,limb),tGlove(charGloves(char,1)),0,1
   tGloveAccess(charGloves(char,1))=1
  Next
 EndIf
 For limb=8 To 18
  If pGloves(cyc)>0 Then EntityAlpha pLimb(cyc,limb),0 Else EntityAlpha pLimb(cyc,limb),1
 Next
 For limb=21 To 31
  If pGloves(cyc)>0 Then EntityAlpha pLimb(cyc,limb),0 Else EntityAlpha pLimb(cyc,limb),1
 Next
 For limb=32 To 35
  If pGloves(cyc)>0 Then EntityAlpha pLimb(cyc,limb),1 Else EntityAlpha pLimb(cyc,limb),0
 Next
 ;legs
 For limb=36 To 44
  EntityTexture pLimb(cyc,limb),tMouth(0),0,2
  EntityTexture pLimb(cyc,limb),tLegs(charLegs(char,costume)),0,1
  tLegsAccess(charLegs(char,costume))=1 
  If GetRace(char)>1 And tLegType(charLegs(char,costume))>0
   EntityTexture pLimb(cyc,limb),tLegShade(tLegType(charLegs(char,costume))+(GetRace(char)-2)),0,2 
   tLegShadeAccess(tLegType(charLegs(char,costume))+(GetRace(char)-2))=1
  EndIf
 Next
 If charBaggy(char,costume)=2 Or charBaggy(char,costume)=3
  EntityAlpha FindChild(p(cyc),"L_Leg_Bag"),1
  EntityAlpha FindChild(p(cyc),"R_Leg_Bag"),1
  EntityAlpha FindChild(p(cyc),"L_Leg"),0
  EntityAlpha FindChild(p(cyc),"R_Leg"),0
 Else
  EntityAlpha FindChild(p(cyc),"L_Leg"),1
  EntityAlpha FindChild(p(cyc),"R_Leg"),1
  EntityAlpha FindChild(p(cyc),"L_Leg_Bag"),0
  EntityAlpha FindChild(p(cyc),"R_Leg_Bag"),0
 EndIf
 ;shorts
 If charShorts(char,costume)>0
  For limb=36 To 38
   EntityTexture pLimb(cyc,limb),tMouth(0),0,2
   EntityTexture pLimb(cyc,limb),tShorts(charShorts(char,costume)),0,1 
   tShortsAccess(charShorts(char,costume))=1
  Next
  EntityAlpha FindChild(p(cyc),"L_Short"),1
  EntityAlpha FindChild(p(cyc),"R_Short"),1
 Else
  EntityAlpha FindChild(p(cyc),"L_Short"),0
  EntityAlpha FindChild(p(cyc),"R_Short"),0
 EndIf
 ;shoes
 If charShoes(char,costume)<>charLegs(char,costume)
  For count=1 To 2
   If count=1 Then limb=41 Else limb=44
   EntityTexture pLimb(cyc,limb),tMouth(0),0,2
   EntityTexture pLimb(cyc,limb),tLegs(charShoes(char,costume)),0,1
   tLegsAccess(charShoes(char,costume))=1
   If GetRace(char)>1 And tLegType(charShoes(char,costume))>0
    EntityTexture pLimb(cyc,limb),tLegShade(tLegType(charShoes(char,costume))+(GetRace(char)-2)),0,2 
    tLegShadeAccess(tLegType(charShoes(char,costume))+(GetRace(char)-2))=1
   EndIf
  Next
 EndIf
End Function

;HIDE/SHOW BELT
Function ApplyBelt(cyc,belt)
 ;hide by default
 For count=1 To 2
  HideEntity FindChild(p(cyc),"Belt0"+count)
  EntityShininess FindChild(p(cyc),"Belt0"+count),1.0
 Next
 ;show given belt
 If belt>0
  style=charBeltStyle(pChar(cyc))
  If screen=50 And pRole(cyc)=2 Then style=1
  If charBaggy(pChar(cyc),pCostume(cyc))=1 Or charBaggy(pChar(cyc),pCostume(cyc))=3 Then style=1
  ShowEntity FindChild(p(cyc),"Belt0"+style)
  EntityTexture FindChild(p(cyc),"Belt0"+style),tBelt(belt)
 EndIf
End Function

;PLAY THEME
Function PlayTheme(char)
 ;remove existing music
 If ChannelPlaying(chTheme)>0 Then StopChannel chTheme
 ;initiate character's theme
 If char=>0
  LoopSound sTheme(charTheme(char))
  If screen=50 Then chTheme=EmitSound(sTheme(charTheme(char)),cam)
  If screen<>50 Then chTheme=PlaySound(sTheme(charTheme(char)))
  ChannelPitch chTheme,charThemePitch(char)
 Else
  ;restore main theme
  If ChannelPlaying(chTheme)>0 Then StopChannel chTheme
  LoopSound sMainTheme
  chTheme=PlaySound(sMainTheme)
  ChannelPitch chTheme,44100
 EndIf 
 ;reset volume
 chThemeVol#=1.0
 ChannelVolume chTheme,chThemeVol#
End Function

;EDITING ADVICE
Function EditingAdvice(x,y)
 ;menu warnings
 ;If page=0 And blockImage=1
  ;If foc=1 Then adviceX=x : adviceY=y+12 : advice$="(You don't have control of your image!)"
  ;If foc=2 Then adviceX=x : adviceY=y+12 : advice$="(You don't have control of your gimmick!)"
  ;If foc=3 Then adviceX=x : adviceY=y+12 : advice$="(You don't have control of your style!)"
  ;If foc=>4 And foc=<6 Then adviceX=x : adviceY=y+12 : advice$="(You don't have control of your image!)"
 ;EndIf
 ;profile blocks
 If page=1
  If foc=1 And blockImage=1 Then adviceX=x : adviceY=y+12 : advice$="(This value is beyond your control)"
  If foc=>2 And foc<pageList(page) And blockData=1 Then adviceX=x : adviceY=y+12 : advice$="(This value is beyond your control)"
  If foc=5 And screenAgenda=5 Then adviceX=x : adviceY=y+12 : advice$="(This value is beyond your control)"
  If foc=1 And game=1 And gamAgreement(15)>0 Then adviceX=x : adviceY=y+12 : advice$="(You agreed to change this value)"
 EndIf
 ;gimmick blocks
 If page=2
  If foc=>1 And foc=<9 And blockImage=1 Then adviceX=x : adviceY=y+12 : advice$="(This value is beyond your control)"
  If foc=10 And blockData=1 Then adviceX=x : adviceY=y+12 : advice$="(This value cannot be changed here)"
  If foc=>1 And foc=<6 And game=1 And gamAgreement(11)>0 Then adviceX=x : adviceY=y+12 : advice$="(You agreed to change this value)"
  If foc=>7 And foc=<9 And game=1 And gamAgreement(12)>0 Then adviceX=x : adviceY=y+12 : advice$="(You agreed to change this value)"
 EndIf
 ;move blocks
 If page=3
  If foc<pageList(page) And blockImage=1 Then adviceX=x : adviceY=y+12 : advice$="(This value is beyond your control)"
  If foc<pageList(page) And game=1 And gamAgreement(foc)>0 Then adviceX=x : adviceY=y+12 : advice$="(You agreed to change this value)"
 EndIf
 ;costume blocks
 If page=>4
  If foc<pageList(page) And blockImage=1 Then adviceX=x : adviceY=y+12 : advice$="(This value is beyond your control)"
  If foc=7 And game=1 And screenAgenda=5 Then adviceX=x : adviceY=y+12 : advice$="(This value is beyond your control)"
  If foc<pageList(page) And foc<>5 And foc<>6 
   If game=1 And gamAgreement(13)>0 Then adviceX=x : adviceY=y+12 : advice$="(You agreed to change this value)"
  EndIf
  If foc<pageList(page) And foc=>5 And foc=<6 
   If game=1 And gamAgreement(14)>0 Then adviceX=x : adviceY=y+12 : advice$="(You agreed to change this value)"
  EndIf
 EndIf
End Function

;CAREER POINTS
Function CareerPoints(box,x,y)
 If foc=box And screenAgenda=5
  SetFont font(1)
  If editPoints>0 Then Outline("("+editPoints+" Points Remaining)",x,y+12,0,0,0,100,200,100)
  If editPoints=0 Then Outline("(No Points Remaining!)",x,y+12,0,0,0,200,100,100)
 EndIf
End Function