;//////////////////////////////////////////////////////////////////////////////
;---------------------------- POPSCENE 2: EDITOR ------------------------------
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
light=CreateLight(3)
PositionEntity light,-145,100,-70
RotateEntity light,90,0,0
LightRange light,500
LightConeAngles light,0,135
LightColor light,220,200,180
;load model
If editChar=<no_chars Then CopyChar(editChar,0) : charFed(0)=charFed(editChar)
If editChar=no_chars+1 Then CopyChar(1,0) : charBand(0)=0 : charFed(editChar)=fed : charFed(0)=charFed(editChar)
cyc=1 : pChar(cyc)=0
pX#(cyc)=-257 : pY#(cyc)=11.5 : pZ#(cyc)=-124 
oldState=-1
LoadMuse(cyc)
LoadShadows(cyc)
PointEntity light,p(cyc) 
;assess blocks
blockData=0 : blockName=0 : blockDemeanour=0
blockHair=0 : blockCostume=0 : blockRole=0
If game=1 And screenAgenda<>5
 blockData=1
 If editChar<>gamChar Or gamAgreement(4)>0 Then blockName=1
 If charAgreement(editChar,1)>0 Then blockDemeanour=1
 If charAgreement(editChar,2)>0 Then blockCostume=1
 If charAgreement(editChar,3)>0 Then blockHair=1
 If charAgreement(editChar,7)>0 Then blockRole=1 
EndIf
;page properties
pageList(1)=8
pageList(2)=11
pageList(3)=12
pageList(4)=13
page=1 : no_pages=4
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
	 If MouseDown(1) And MouseX()>rX#(400) And editExamine=0
	  ;next page
	  If foc=pageList(page)-2 And keytim=0
	   PlaySound sMenuSelect : PlaySound sMenuBrowse : gotim=10 : keytim=10
	   page=page+1
	   If page>4 Then page=1
	   foc=pageList(page)-2 : oldfoc=foc
	  EndIf
	  ;previous page
	  If foc=pageList(page)-1 And keytim=0
	   PlaySound sMenuSelect : PlaySound sMenuBrowse : gotim=10 : keytim=10
	   page=page-1
	   If page<1 Then page=4
	   foc=pageList(page)-1 : oldfoc=foc
	  EndIf
	  ;leave
	  If foc=pageList(page) And keytim=0 Then go=1
	  ;detour to relationships
	  If page=1 And foc=5
	   go=2
	   If game=1 Then BlockAccess()
	  EndIf
	 EndIf
	EndIf
    ;limits
    If foc<1 Then foc=pageList(page)
	If foc>pageList(page) Then foc=1
	
	;CAREER POINTS
	If game=1 And screenAgenda=5 Then editPoints=250 Else editPoints=999
	editPoints=editPoints-charProduce(0)
	editPoints=editPoints-charWriting(0)
	editPoints=editPoints-charPerform(0) 
	editPoints=editPoints-charTalent(0)      
	If editPoints<0 Then editPoints=0
	
	;1. PROFILE
	If page=1 And keytim=0
	 ;search left
	 If MouseDown(2) And MouseX()>rX#(400) And editExamine=0
	  If foc=3 And blockData=0 And screenAgenda<>5
	   PlaySound sMenuBrowse : keytim=5
	   Repeat
	    charBand(0)=charBand(0)-1 : satisfied=1
	    If charBand(0)<0 Then charBand(0)=no_chars
	    If charBand(0)>0
	     If BandSize(charBand(0))=>5 And FindInBand(editChar,charBand(0))=0 Then satisfied=0
	     If charBand(charBand(0))>0 And charBand(charBand(0))<>charBand(0) Then satisfied=0
	    EndIf 
	    If charFed(charBand(0))<>charFed(0) Then satisfied=0
	   Until satisfied=1
	  EndIf
	  If foc=4 And blockRole=0 Then charRole(0)=charRole(0)-1 : PlaySound sMenuBrowse : keytim=5
	 EndIf
	 ;search right
	 If MouseDown(1) And MouseX()>rX#(400) And editExamine=0
	  If foc=3 And blockData=0 And screenAgenda<>5
	   PlaySound sMenuBrowse : keytim=5
	   Repeat
	    charBand(0)=charBand(0)+1 : satisfied=1
	    If charBand(0)>no_chars Then charBand(0)=0
	    If charBand(0)>0
	     If BandSize(charBand(0))=>5 And FindInBand(editChar,charBand(0))=0 Then satisfied=0
	     If charBand(charBand(0))>0 And charBand(charBand(0))<>charBand(0) Then satisfied=0
	    EndIf 
	    If charFed(charBand(0))<>charFed(0) Then satisfied=0
	   Until satisfied=1 
	  EndIf
	  If foc=4 And blockRole=0 Then charRole(0)=charRole(0)+1 : PlaySound sMenuBrowse : keytim=5
	 EndIf 
	 ;randomize
	 If KeyDown(57)
	  If foc=3 And blockData=0 And screenAgenda<>5 
	   PlaySound sMenuBrowse : keytim=5
	   Repeat
	    charBand(0)=Rnd(0,no_chars) : satisfied=1
	    If charBand(0)>0
	     If BandSize(charBand(0))=>5 And FindInBand(editChar,charBand(0))=0 Then satisfied=0
	     If charBand(charBand(0))>0 And charBand(charBand(0))<>charBand(0) Then satisfied=0
	    EndIf 
	    If charFed(charBand(0))<>charFed(0) Then satisfied=0
	   Until satisfied=1
	  EndIf
	  If foc=4 And blockRole=0 Then charRole(0)=Rnd(0,4) : PlaySound sMenuBrowse : keytim=5
	 EndIf 
	 ;revert
	 If KeyDown(14)
	  If foc=2 Then charBandName$(0)=charName$(0)+"'s Band" : PlaySound sMenuBrowse : keytim=10
	  If foc=3 And blockData=0 And screenAgenda<>5 Then charBand(0)=0 : PlaySound sMenuBrowse : keytim=10
	  If foc=4 And blockRole=0 Then charRole(0)=0 : PlaySound sMenuBrowse : keytim=10
	 EndIf 
	 ;reset relationships
	 If foc=5 And blockData=0 And screenAgenda<>5
	  If KeyDown(14) Or KeyDown(211)
	   PlaySound sTrash : keytim=10
	   For v=1 To no_chars
	    charRelationship(editChar,v)=0
	    charRelationship(v,editChar)=0
	   Next
	  EndIf
	  ;generate relationships
	  If KeyDown(57)
	   PlaySound sSwing : keytim=10
	   For v=1 To no_chars
	    charRelationship(editChar,v)=0
	    charRelationship(v,editChar)=0
	   Next
	   For v=1 To no_chars
	    If v<>editChar
	     randy=Rnd(0,20)
	     If randy=<1 Then charRelationship(editChar,v)=Rnd(-1,1)
	     randy=Rnd(0,1)
	     If randy=0 And charBand(editChar)>0 And charBand(editChar)=charBand(v) Then charRelationship(editChar,v)=1
	     charRelationship(v,editChar)=charRelationship(editChar,v)
	    EndIf
	   Next
	  EndIf  
	 EndIf
	EndIf
	
	;2. ATTRIBUTES
	If page=2 And keytim=0 And blockData=0
	 ;search left
	 If MouseDown(2) And MouseX()>rX#(400) And editExamine=0 
	  If foc=1 And screenAgenda<>5 Then charPopularity(0)=charPopularity(0)-1 : PlaySound sMenuBrowse : keytim=2
	  If foc=2 And screenAgenda<>5 Then charReputation(0)=charReputation(0)-1 : PlaySound sMenuBrowse : keytim=2
      If foc=3 And screenAgenda<>5 Then charAttitude(0)=charAttitude(0)-1 : PlaySound sMenuBrowse : keytim=2
      If foc=4 And screenAgenda<>5 Then charHappiness(0)=charHappiness(0)-1 : PlaySound sMenuBrowse : keytim=2
	  If foc=5 Then charProduce(0)=charProduce(0)-1 : PlaySound sMenuBrowse : keytim=2
      If foc=6 Then charWriting(0)=charWriting(0)-1 : PlaySound sMenuBrowse : keytim=2
      If foc=7 Then charPerform(0)=charPerform(0)-1 : PlaySound sMenuBrowse : keytim=2
      If foc=8 Then charTalent(0)=charTalent(0)-1 : PlaySound sMenuBrowse : keytim=2   
	 EndIf
	 ;search right
	 If MouseDown(1) And MouseX()>rX#(400) And editExamine=0
	  If editPoints>0
	   If foc=1 And screenAgenda<>5 Then charPopularity(0)=charPopularity(0)+1 : PlaySound sMenuBrowse : keytim=2
	   If foc=2 And screenAgenda<>5 Then charReputation(0)=charReputation(0)+1 : PlaySound sMenuBrowse : keytim=2
       If foc=3 And screenAgenda<>5 Then charAttitude(0)=charAttitude(0)+1 : PlaySound sMenuBrowse : keytim=2
       If foc=4 And screenAgenda<>5 Then charHappiness(0)=charHappiness(0)+1 : PlaySound sMenuBrowse : keytim=2
	   If foc=5 Then charProduce(0)=charProduce(0)+1 : PlaySound sMenuBrowse : keytim=2
       If foc=6 Then charWriting(0)=charWriting(0)+1 : PlaySound sMenuBrowse : keytim=2
       If foc=7 Then charPerform(0)=charPerform(0)+1 : PlaySound sMenuBrowse : keytim=2
       If foc=8 Then charTalent(0)=charTalent(0)+1 : PlaySound sMenuBrowse : keytim=2  
	  EndIf
	 EndIf 
	 ;randomize
	 If KeyDown(57)
	  PlaySound sMenuBrowse : keytim=5
	  If foc=1 And screenAgenda<>5 Then charPopularity(0)=Rnd(50,90)
	  If foc=2 And screenAgenda<>5 Then charReputation(0)=Rnd(50,90)
      If foc=3 And screenAgenda<>5 Then charAttitude(0)=Rnd(50,90)
      If foc=4 And screenAgenda<>5 Then charHappiness(0)=Rnd(50,90)
      If foc=5 Then charProduce(0)=Rnd(50,90)
      If foc=6 Then charWriting(0)=Rnd(50,90)
      If foc=7 Then charPerform(0)=Rnd(50,90)
      If foc=8 Then charTalent(0)=Rnd(50,90)
	 EndIf 
	 ;revert
	 If KeyDown(14)
	  PlaySound sMenuBrowse : keytim=10
	  If foc=1 And screenAgenda<>5 Then charPopularity(0)=50
	  If foc=2 And screenAgenda<>5 Then charReputation(0)=50
      If foc=3 And screenAgenda<>5 Then charAttitude(0)=50
      If foc=4 And screenAgenda<>5 Then charHappiness(0)=50
      If foc=5 Then charProduce(0)=50
      If foc=6 Then charWriting(0)=50
      If foc=7 Then charPerform(0)=50
      If foc=8 Then charTalent(0)=50
	 EndIf  
	EndIf
	
	;3. BUILD
	oldHeadwear=charHatStyle(0)  
	If page=3 And keytim=0
	 ;search left
	 If MouseDown(2) And MouseX()>rX#(400) And editExamine=0
	  If foc=1 And blockData=0 Then charAge(0)=charAge(0)-1 : PlaySound sMenuBrowse : keytim=2
	  If foc=2 And blockData=0 Then charHeight(0)=charHeight(0)-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=3 And blockData=0 Then charBuild(0)=charBuild(0)-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=4 And blockDemeanour=0 Then charEyes(0)=charEyes(0)-1 : PlaySound sMenuBrowse : keytim=8
	  If foc=5 And blockCostume=0 Then charHatStyle(0)=charHatStyle(0)-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=6 And blockCostume=0 Then charHat(0)=charHat(0)-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=7 And blockCostume=0 Then charSpecs(0)=charSpecs(0)-1 : PlaySound sMenuBrowse : keytim=5
      If foc=8 And blockCostume=0 Then charAccessory(0)=charAccessory(0)-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=9 And blockCostume=0 Then charInstrument(0)=charInstrument(0)-1 : PlaySound sMenuBrowse : keytim=5
	 EndIf
	 ;search right
	 If MouseDown(1) And MouseX()>rX#(400) And editExamine=0
	  If foc=1 And blockData=0 Then charAge(0)=charAge(0)+1 : PlaySound sMenuBrowse : keytim=2
	  If foc=2 And blockData=0 Then charHeight(0)=charHeight(0)+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=3 And blockData=0 Then charBuild(0)=charBuild(0)+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=4 And blockDemeanour=0 Then charEyes(0)=charEyes(0)+1 : PlaySound sMenuBrowse : keytim=8
	  If foc=5 And blockCostume=0 Then charHatStyle(0)=charHatStyle(0)+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=6 And blockCostume=0 Then charHat(0)=charHat(0)+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=7 And blockCostume=0 Then charSpecs(0)=charSpecs(0)+1 : PlaySound sMenuBrowse : keytim=5
      If foc=8 And blockCostume=0 Then charAccessory(0)=charAccessory(0)+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=9 And blockCostume=0 Then charInstrument(0)=charInstrument(0)+1 : PlaySound sMenuBrowse : keytim=5
	 EndIf 
	 ;randomize
	 If KeyDown(57)
	  PlaySound sMenuBrowse : keytim=5
	  If foc=1 And blockData=0 Then charAge(0)=Rnd(16,60)
	  If foc=2 And blockData=0 Then charHeight(0)=Rnd(0,24)
	  If foc=3 And blockData=0 Then charBuild(0)=Rnd(1,no_models)
	  If foc=4 And blockDemeanour=0 Then charEyes(0)=Rnd(1,3)
	  If foc=5 And blockCostume=0 Then charHatStyle(0)=Rnd(0,no_hatstyles)
	  If foc=6 And blockCostume=0 Then charHat(0)=Rnd(1,no_hats)
	  If foc=7 And blockCostume=0 Then charSpecs(0)=Rnd(1,no_specs)
      If foc=8 And blockCostume=0 Then charAccessory(0)=Rnd(1,no_accessories)
	  If foc=9 And blockCostume=0 Then charInstrument(0)=Rnd(1,no_instruments)
	 EndIf  
	 ;revert
	 If KeyDown(14)
	  PlaySound sMenuBrowse : keytim=10 
	  If foc=1 And blockData=0 Then charAge(0)=18
	  If foc=2 And blockData=0 Then charHeight(0)=12
	  If foc=3 And blockData=0 Then charBuild(0)=2
	  If foc=4 And blockDemeanour=0 Then charEyes(0)=2
	  If foc=5 And blockCostume=0 Then charHatStyle(0)=0
	  If foc=6 And blockCostume=0 Then charHat(0)=1
	  If foc=7 And blockCostume=0 Then charSpecs(0)=0
      If foc=8 And blockCostume=0 Then charAccessory(0)=0
	  If foc=9 And blockCostume=0 Then charInstrument(0)=1
	 EndIf 
	 ;refresh model
	 If KeyDown(28) And foc=3 And charBuild(0)<>editModel
	  PlaySound sMenuGo : keytim=10
	  screenCall=1
	 EndIf    
	EndIf 
	
	;4. CLOTHING
	If page=4 And keytim=0
	 ;search left
	 If MouseDown(2) And MouseX()>rX#(400) And editExamine=0
	  If foc=1 And blockHair=0 Then charHairStyle(0)=charHairStyle(0)-1 : PlaySound sMenuBrowse : keytim=5
      If foc=2 And blockHair=0 Then charHair(0)=charHair(0)-1 : PlaySound sMenuBrowse : keytim=5
      If foc=3 And blockData=0 Then charFace(0)=charFace(0)-1 : PlaySound sMenuBrowse : keytim=5
      If foc=4 And blockCostume=0 Then charBeard(0)=charBeard(0)-1 : PlaySound sMenuBrowse : keytim=5
      If foc=5 And blockCostume=0 Then charBody(0)=charBody(0)-1 : PlaySound sMenuBrowse : keytim=5
      If foc=6 And blockCostume=0 Then charArms(0)=charArms(0)-1 : PlaySound sMenuBrowse : keytim=5
      If foc=7 And blockCostume=0
       PlaySound sMenuBrowse : keytim=5
       Repeat
        charShorts(0)=charShorts(0)-1
        If charShorts(0)<0 Then charShorts(0)=no_legs
       Until ShortsViable(charShorts(0))
      EndIf
      If foc=8 And blockCostume=0
       PlaySound sMenuBrowse : keytim=5
       charLegs(0)=charLegs(0)-1
       If charLegs(0)<1 Then charLegs(0)=no_legs
       charShoes(0)=charLegs(0)
      EndIf
      If foc=9 And blockCostume=0 Then charShoes(0)=charShoes(0)-1 : PlaySound sMenuBrowse : keytim=5
      If foc=10 And blockCostume=0 Then charBaggy(0)=charBaggy(0)-1 : PlaySound sMenuBrowse : keytim=8
	 EndIf
	 ;search right
	 If MouseDown(1) And MouseX()>rX#(400) And editExamine=0
	  If foc=1 And blockHair=0 Then charHairStyle(0)=charHairStyle(0)+1 : PlaySound sMenuBrowse : keytim=5
      If foc=2 And blockHair=0 Then charHair(0)=charHair(0)+1 : PlaySound sMenuBrowse : keytim=5
      If foc=3 And blockData=0 Then charFace(0)=charFace(0)+1 : PlaySound sMenuBrowse : keytim=5
      If foc=4 And blockCostume=0 Then charBeard(0)=charBeard(0)+1 : PlaySound sMenuBrowse : keytim=5 
      If foc=5 And blockCostume=0 Then charBody(0)=charBody(0)+1 : PlaySound sMenuBrowse : keytim=5
      If foc=6 And blockCostume=0 Then charArms(0)=charArms(0)+1 : PlaySound sMenuBrowse : keytim=5
      If foc=7 And blockCostume=0
       PlaySound sMenuBrowse : keytim=5
       Repeat
        charShorts(0)=charShorts(0)+1
        If charShorts(0)>no_legs Then charShorts(0)=0
       Until ShortsViable(charShorts(0))
      EndIf
      If foc=8 And blockCostume=0
       PlaySound sMenuBrowse : keytim=5
       charLegs(0)=charLegs(0)+1
       If charLegs(0)>no_legs Then charLegs(0)=1
       charShoes(0)=charLegs(0)
      EndIf
      If foc=9 And blockCostume=0 Then charShoes(0)=charShoes(0)+1 : PlaySound sMenuBrowse : keytim=5
      If foc=10 And blockCostume=0 Then charBaggy(0)=charBaggy(0)+1 : PlaySound sMenuBrowse : keytim=8
	 EndIf 
	 ;randomize
	 If KeyDown(57)
	  PlaySound sMenuBrowse : keytim=5
	  If foc=1 And blockHair=0 Then charHairStyle(0)=Rnd(1,no_hairstyles)
      If foc=2 And blockHair=0 Then charHair(0)=Rnd(1,no_hairs)
      If foc=3 And blockData=0 Then charFace(0)=Rnd(1,no_faces)
      If foc=4 And blockCostume=0 Then charBeard(0)=Rnd(0,no_beards)
      If foc=5 And blockCostume=0 Then charBody(0)=Rnd(1,no_bodies)
      If foc=6 And blockCostume=0 Then charArms(0)=Rnd(1,no_arms)
      If foc=7 And blockCostume=0
       Repeat
        charShorts(0)=Rnd(0,no_legs)
       Until ShortsViable(charShorts(0))
      EndIf
      If foc=8 And blockCostume=0 Then charLegs(0)=Rnd(1,no_legs) : charShoes(0)=charLegs(0)
      If foc=9 And blockCostume=0 Then charShoes(0)=Rnd(1,no_legs)
      If foc=10 And blockCostume=0 Then charBaggy(0)=Rnd(0,3)
	 EndIf  
	 ;revert
	 If KeyDown(14)
	  PlaySound sMenuBrowse : keytim=10 
	  If foc=1 And blockHair=0 Then charHairStyle(0)=0
      If foc=2 And blockHair=0 Then charHair(0)=1
      If foc=3 And blockData=0 Then charFace(0)=1
      If foc=4 And blockCostume=0 Then charBeard(0)=0
      If foc=5 And blockCostume=0 Then charBody(0)=1
      If foc=6 And blockCostume=0 Then charArms(0)=1
      If foc=7 And blockCostume=0 Then charShorts(0)=0
      If foc=8 And blockCostume=0 Then charLegs(0)=1 : charShoes(0)=charLegs(0)
      If foc=9 And blockCostume=0 Then charShoes(0)=charLegs(0)
      If foc=10 And blockCostume=0 Then charBaggy(0)=0   
	 EndIf    
	EndIf  
	;hands
	If GetGender(0)=1 Then charHands(0)=2 Else charHands(0)=1
	If charArms(0)=4 Then charHands(0)=5
	If charArms(0)=5 Or charArms(0)=7 Then charHands(0)=6
	If charArms(0)=6 Then charHands(0)=10 
	If charArms(0)=17 Then charHands(0)=8
	If charArms(0)=39 Then charHands(0)=11  
	
    ;UPDATE MODEL
	;check limits
	CheckLimits(0) 
	;switch to ideal headwear
	If charHatStyle(0)<>oldHeadwear
	 If charHatStyle(0)=1 Or charHatStyle(0)=10
	  If charHat(0)<13 Then charHat(0)=13
	 Else 
	  If charHat(0)=>13 Then charHat(0)=1
	 EndIf
	EndIf
	;update costume
	ApplyCostume(cyc) 
	EntityTexture FindChild(p(cyc),"Head"),tEyes(charEyes(0)),0,3  
	;scale
	scaler#=0.055+(GetPercent#(charHeight(0),24)/10000)
    ScaleEntity p(cyc),scaler#,scaler#,scaler# 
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
	;shadows
	For limb=1 To 50
     If pShadow(cyc,limb)>0
      RotateEntity pShadow(cyc,limb),90,EntityYaw(pLimb(cyc,limb),1),0
      PositionEntity pShadow(cyc,limb),EntityX(pLimb(cyc,limb),1),pY#(cyc)+0.4,EntityZ(pLimb(cyc,limb),1)
      If go>0 Then EntityAlpha pShadow(cyc,limb),0
     EndIf
    Next 

    ;ANIMATIONS
    ;get required state
    oldState=pState(cyc)
    pState(cyc)=1
    If charRole(0)=<3 Then pState(cyc)=10+charRole(0)
    If GetGender(0)=1 And charRole(0)<>3 Then pState(cyc)=2
    If page=1 And foc=4 Then pState(cyc)=10+charRole(0)
    ;trigger new stance
    If pState(cyc)<>oldState Then Animate p(cyc),1,Rnd#(0.2,0.4),pSeq(cyc,pState(cyc)),5
    ;reveal instruments
    RemoveInstruments(cyc)
    If (pState(cyc)=>11 And pState(cyc)=<16) Or charRole(0)=1 Then ApplyInstruments(cyc,charRole(0)) 
    If charRole(0)=4
     ShowEntity FindChild(p(cyc),"Stick01")
     ShowEntity FindChild(p(cyc),"Stick02")
    EndIf

    ;prepare to take photo
    If go>0
     CameraClsColor cam,25,5,5
     CameraClsMode cam,1,1
    EndIf

 UpdateWorld
 Next
 ;underlying images
 If go<>1
  DrawImage gBackground,rX#(400),rY#(300)
  DrawImage gLogo(2),rX#(400),rY#(60)
 EndIf
 RenderWorld 1

 ;DISPLAY
 advice$="" : adviceX=0 : adviceY=0
 warning$="" : warnX=0 : warnY=0 
 ;1. PROFILE
 If page=1
  ;main options
  x=575 : y=180
  DrawOption(1,rX#(x),rY#(y),"Name",charName$(0)) : y=y+40
  DrawOption(2,rX#(x),rY#(y),"Band Name",charBandName$(0)) : y=y+40
  namer$="None"
  If charBand(0)>0 
   If charBand(0)=editChar Then namer$=charBandName$(0) Else namer$=charBandName$(charBand(0))
  EndIf
  DrawOption(3,rX#(x),rY#(y),"Band",namer$) : y=y+40
  DrawOption(4,rX#(x),rY#(y),"Role",textRole$(charRole(0)))
  If charRole(0)=2 Or charRole(0)=4 Or charRole(0)=6 Then DrawImage gPopRating(5),rX#(x),rY#(y)+13
  If charRole(0)=1 Or charRole(0)=3 Or charRole(0)=5 Then DrawImage gArtRating(5),rX#(x),rY#(y)+13
  y=y+60
  DrawOption(5,rX#(x),rY#(y),"RELATIONSHIPS","")
  DrawOption(6,rX#(x),rY#(470),">>> ATTRIBUTES >>>","")
  DrawOption(7,rX#(x),rY#(505),"<<< CLOTHING <<<","")
  DrawOption(8,rX#(x),rY#(540),"SAVE & EXIT","")
  ;band preview
  If foc=3 And charBand(0)>0 Then DisplayBand(charBand(0),x,rY#(180)-75)
  ;enter names
  y=180
  If MouseDown(1) And MouseX()>rX#(400) And editExamine=0
   If foc=1 And blockName=0 And gotim>20 And keytim=0
    PlaySound sMenuBrowse : keytim=10 : FlushKeys()
    DrawOption(1,rX#(x),rY#(y),"Name","     ") : Flip
    Locate rX#(x)+10,rY#(y)-9 : Color 255,255,255
    SetFont font(4) 
    oldName$=charName$(0)
    charName$(0)=Left$(Input$(""),30) 
    If charName$(0)="" Then charName$(0)=oldName$
    If Right$(charBandName$(0),7)="'s Band" Then charBandName$(0)=charName$(0)+"'s Band"
   EndIf
   If foc=2 And blockName=0 And gotim>20 And keytim=0
    PlaySound sMenuBrowse : keytim=10 : FlushKeys()
    DrawOption(2,rX#(x),rY#(y+40),"Band Name","     ") : Flip
    Locate rX#(x)+10,rY#(y+40)-9 : Color 255,255,255
    SetFont font(4) 
    oldName$=charBandName$(0)
    charBandName$(0)=Left$(Input$(""),30) 
    If charBandName$(0)="" Then charBandName$(0)=charName$(0)+"'s Band"
   EndIf
  EndIf
 EndIf
 ;2. ATTRIBUTES
 If page=2
  ;main options
  x=575 : y=130 : pointsY=0
  DrawOption(1,rX#(x),rY#(y),"Popularity",charPopularity(0)+"%") : y=y+35
  DrawOption(2,rX#(x),rY#(y),"Reputation",charReputation(0)+"%") : y=y+35
  DrawOption(3,rX#(x),rY#(y),"Attitude",charAttitude(0)+"%") : y=y+35
  DrawOption(4,rX#(x),rY#(y),"Happiness",charHappiness(0)+"%") : y=y+40
  DrawOption(5,rX#(x),rY#(y),"Production",charProduce(0)+"%") : editPointsY(1)=rY#(y) : y=y+35
  DrawOption(6,rX#(x),rY#(y),"Writing",charWriting(0)+"%") : editPointsY(2)=rY#(y)  : y=y+35
  DrawOption(7,rX#(x),rY#(y),"Performance",charPerform(0)+"%") : editPointsY(3)=rY#(y) : y=y+35
  DrawOption(8,rX#(x),rY#(y),"Talent",charTalent(0)+"%") : editPointsY(4)=rY#(y) : y=y+40
  DrawOption(9,rX#(x),rY#(470),">>> BUILD >>>","")
  DrawOption(10,rX#(x),rY#(505),"<<< PROFILE <<<","")
  DrawOption(11,rX#(x),rY#(540),"SAVE & EXIT","")
  ;career points
  If game=1 And screenAgenda=5 And foc=>5 And foc=<8
   SetFont font(2)
   If editPoints>0 Then Outline("("+editPoints+" Points Remaining)",x,editPointsY(foc-4)+13,0,0,0,100,200,100)
   If editPoints=0 And flashTim=<20 Then Outline("(No Points Remaining!)",x,editPointsY(foc-4)+13,0,0,0,255,50,50)
  EndIf
 EndIf
 ;3. BUILD
 If page=3
  x=575 : y=130
  DrawOption(1,rX#(x),rY#(y),"Age",charAge(0)+"yrs") : y=y+35
  DrawOption(2,rX#(x),rY#(y),"Height",GetHeight$(charHeight(0))) : y=y+35
  DrawOption(3,rX#(x),rY#(y),"Build",textBuild$(charBuild(0))) : y=y+35
  DrawOption(4,rX#(x),rY#(y),"Demeanour",textEyes$(charEyes(0)))
  DrawImage gTone(charEyes(0)),rX#(x),rY#(y) : y=y+40
  DrawOption(5,rX#(x),rY#(y),"Headwear",textHat$(charHatStyle(0))) : y=y+35
  If charHatStyle(0)>0 Then namer$=charHat(0)+" / "+no_hats Else namer$="N/A"
  DrawOption(6,rX#(x),rY#(y),"Hat Design",namer$) : y=y+35
  DrawOption(7,rX#(x),rY#(y),"Eyewear",textSpecs$(charSpecs(0))) : y=y+35
  DrawOption(8,rX#(x),rY#(y),"Accessories",textAccessory$(charAccessory(0))) : y=y+35
  If charRole(0)=3 Then namer$=charInstrument(0)+" / "+no_guitars Else namer$="N/A"
  DrawOption(9,rX#(x),rY#(y),"Instrument",namer$) : y=y+35
  DrawOption(10,rX#(x),rY#(470),">>> CLOTHING >>>","")
  DrawOption(11,rX#(x),rY#(505),"<<< ATTRIBUTES <<<","")
  DrawOption(12,rX#(x),rY#(540),"SAVE & EXIT","")
 EndIf
 ;4. CLOTHING
 If page=4
  x=575 : y=130
  DrawOption(1,rX#(x),rY#(y),"Hair Style",textHair$(charHairStyle(0))) : y=y+33
  DrawOption(2,rX#(x),rY#(y),"Hair Colour",charHair(0)+" / "+no_hairs) : y=y+33
  DrawOption(3,rX#(x),rY#(y),"Face",charFace(0)+" / "+no_faces) : y=y+33
  If charBeard(0)>0 Then namer$=charBeard(0)+" / "+no_beards Else namer$="None"
  DrawOption(4,rX#(x),rY#(y),"Facial Hair",namer$) : y=y+36
  DrawOption(5,rX#(x),rY#(y),"Body",charBody(0)+" / "+no_bodies) : y=y+33
  DrawOption(6,rX#(x),rY#(y),"Arms",charArms(0)+" / "+no_arms) : y=y+33
  If charShorts(0)>0 Then namer$=charShorts(0)+" / "+no_legs Else namer$="None"
  DrawOption(7,rX#(x),rY#(y),"Shorts",namer$) : y=y+33
  DrawOption(8,rX#(x),rY#(y),"Legs",charLegs(0)+" / "+no_legs) : y=y+33
  DrawOption(9,rX#(x),rY#(y),"Shoes",charShoes(0)+" / "+no_legs) : y=y+36
  DrawOption(10,rX#(x),rY#(y),"Clothing",textBaggy$(charBaggy(0))) : y=y+36 
  DrawOption(11,rX#(x),rY#(470),">>> PROFILE >>>","")
  DrawOption(12,rX#(x),rY#(505),"<<< BUILD <<<","")
  DrawOption(13,rX#(x),rY#(540),"SAVE & EXIT","")
 EndIf
 ;advice & warnings
 If warnX>0 And warnY>0
  SetFont font(2)
  If flashTim=<20 Then Outline(warning$,rX#(warnX),rY#(warnY),0,0,0,255,50,50)
 Else
  SetFont font(2)
  If adviceX>0 And adviceY>0 And flashTim=<20 Then Outline(advice$,rX#(adviceX),rY#(adviceY),0,0,0,100,200,100)
 EndIf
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
   SetFont font(1)
   Outline("CLICK TO EXAMINE",MouseX()+5,MouseY()-15,0,0,0,100,200,100)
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
 ;update mask
 If optWindow=0 Then Loader("Please Wait","Saving Character")
 GetColor 1,1
 charPhotoR(editChar)=ColorRed()
 charPhotoG(editChar)=ColorGreen()
 charPhotoB(editChar)=ColorBlue()
 ;take photo
 photoX#=210 : photoY#=285
 charPhoto(editChar)=CreateImage(PercentOf#(rY#(600)-60,61),rY#(600)-60);CreateImage(rX#(330),rY#(540))
 GrabImage charPhoto(editChar),rX#(photoX#),rY#(photoY#)
 MaskImage charPhoto(editChar),charPhotoR(editChar),charPhotoG(editChar),charPhotoB(editChar)
 ;save new image
 Loader("Please Wait","Saving Character")
 ResizeImage charPhoto(editChar),75,128
 SaveImage(charPhoto(editChar),"Data/Slot0"+slot+"/Portraits/Photo"+Dig$(editChar,100)+".bmp")
 ;construct bands
 oldBand=charBand(editChar)
 If charBand(0)<>charBand(editChar)
  If charBand(0)=0 Then LeaveBand(editChar)
  If charBand(0)>0 Then JoinBand(editChar,charBand(0)) 
 EndIf
 If charBand(editChar)<>oldBand And oldBand=editChar Then ReconstructBand(oldBand)
 ;translate changes 
 CopyChar(0,editChar)
 If screenAgenda=5 Then ResetOldValues(editChar)
 ;save changes
 If editChar=no_chars+1
  no_chars=no_chars+1
  fedSize(charFed(editChar))=fedSize(charFed(editChar))+1
  fedRoster(charFed(editChar),fedSize(charFed(editChar)))=editChar
  SaveWorld(slot)
 EndIf
 SaveChar(editChar,slot)
EndIf
;free entities
FreeTimer timer
FreeEntity cam
FreeEntity light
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
screen=12 : fed=editFed
If game=1 Then screen=24
If screenAgenda=5 
 If go=-1 Then slotActive(slot)=0 : screen=10
 If go=1 Then screen=20 
EndIf
If go=2 Then screen=11 : screenAgenda=7
End Function 

;-----------------------------------------------------------------
;////////////////////// RELATED FUNCTIONS ////////////////////////
;-----------------------------------------------------------------

;INITIALISE CREATION MODEL
Function LoadMuse(cyc)
 ;load model
 editModel=charBuild(pChar(cyc))
 p(cyc)=LoadAnimMesh("Characters/Models/Model"+Dig$(editModel,10)+".3ds")
 PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc) 
 RotateEntity p(cyc),0,345,0
 ;load animations
 pSeq(cyc,1000)=LoadAnimSeq(p(cyc),"Characters/Animation/Female.3ds") 
 pSeq(cyc,1001)=LoadAnimSeq(p(cyc),"Characters/Animation/Vocals.3ds")
 pSeq(cyc,1002)=LoadAnimSeq(p(cyc),"Characters/Animation/Dancing.3ds")
 pSeq(cyc,1003)=LoadAnimSeq(p(cyc),"Characters/Animation/Guitarist.3ds")
 pSeq(cyc,1004)=LoadAnimSeq(p(cyc),"Characters/Animation/Drummer.3ds")
 pSeq(cyc,1005)=LoadAnimSeq(p(cyc),"Characters/Animation/Keyboards.3ds")
 pSeq(cyc,1006)=LoadAnimSeq(p(cyc),"Characters/Animation/DJ.3ds")
 pSeq(cyc,1010)=LoadAnimSeq(p(cyc),"Characters/Animation/Gestures.3ds")  
 ;stances
 pSeq(cyc,1)=ExtractAnimSeq(p(cyc),490,530,pSeq(cyc,1002)) ;normal stance
 pSeq(cyc,2)=ExtractAnimSeq(p(cyc),135,175,pSeq(cyc,1000)) ;feminine stance 
 ;role previews
 pSeq(cyc,10)=ExtractAnimSeq(p(cyc),2110,2170,pSeq(cyc,1010));ExtractAnimSeq(p(cyc),2020,2080,pSeq(cyc,1010)) ;backstage preview
 pSeq(cyc,11)=ExtractAnimSeq(p(cyc),30,90,pSeq(cyc,1001)) ;vocalist preview
 pSeq(cyc,12)=ExtractAnimSeq(p(cyc),160,220,pSeq(cyc,1002)) ;dancer preview
 pSeq(cyc,13)=ExtractAnimSeq(p(cyc),100,140,pSeq(cyc,1003)) ;guitarist preview
 pSeq(cyc,14)=ExtractAnimSeq(p(cyc),30,70,pSeq(cyc,1004)) ;drummer preview
 pSeq(cyc,15)=ExtractAnimSeq(p(cyc),30,70,pSeq(cyc,1005)) ;keyboardist preview
 pSeq(cyc,16)=ExtractAnimSeq(p(cyc),30,70,pSeq(cyc,1006)) ;DJ preview
 ;reset state
 Animate p(cyc),1,0.5,pSeq(cyc,1),0
 pState(cyc)=-1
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
 If charBaggy(pChar(cyc))=1 Or charBaggy(pChar(cyc))=3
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
 ;shorts
 pLimb(cyc,36)=FindChild(p(cyc),"Hips")
 pLimb(cyc,37)=FindChild(p(cyc),"L_Short")
 pLimb(cyc,38)=FindChild(p(cyc),"R_Short")
 ;legs
 pLimb(cyc,39)=FindChild(p(cyc),"L_Thigh")
 If charBaggy(pChar(cyc))=2 Or charBaggy(pChar(cyc))=3
  pLimb(cyc,40)=FindChild(p(cyc),"L_Leg_Bag")
 Else
  pLimb(cyc,40)=FindChild(p(cyc),"L_Leg")
 EndIf
 pLimb(cyc,41)=FindChild(p(cyc),"L_Foot")
 pLimb(cyc,42)=FindChild(p(cyc),"R_Thigh")  
 If charBaggy(pChar(cyc))=2 Or charBaggy(pChar(cyc))=3 
  pLimb(cyc,43)=FindChild(p(cyc),"R_Leg_Bag")
 Else
  pLimb(cyc,43)=FindChild(p(cyc),"R_Leg")
 EndIf
 pLimb(cyc,44)=FindChild(p(cyc),"R_Foot")
End Function

;MAJOR LIMB?
Function MajorLimb(limb)
 value=1
 If limb=>2 And limb=<3 Then value=0 ;ears
 If limb=>9 And limb=<18 Then value=0 ;left fingers
 If limb=>22 And limb=<31 Then value=0 ;right fingers
 If limb=>37 And limb=<38 Then value=0 ;shorts
 Return value
End Function

;DETERMINE RACE
Function GetRace(char) ;0/1=white, 2=asian, 3=black
 value=1
 If tFaceType(charFace(char))>0 Then value=tFaceType(charFace(char))
 Return value
End Function

;DETERMINE GENDER
Function GetGender(char) ;0=male, 1=female
 If charBuild(char)=0 Then value=1 Else value=0
 Return value
End Function

;PICK OUT HEAD IN PORTRAIT
Function PortraitHead#(char)
 factor#=GetPercent#(charHeight(char),24)
 If char=0 Then factor#=GetPercent#(12,24)
 value=Int(22.0+PercentOf#(19,factor#))
 Return value
End Function

;APPLY COSTUME
Function ApplyCostume(cyc)
 GetLimbs(cyc)
 ApplyHairstyle(cyc,charHatStyle(pChar(cyc)))
 ApplyHeadwear(cyc)
 ApplyEyewear(cyc)
 ApplyAccessories(cyc)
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
 ;hide all by default
 RemoveHair(cyc)
 ;determine style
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
 If KeyDown(25) Then showHairB$="H_Pony" 
 If KeyDown(38) Then showHairB$="H_Long"
 ;hat logic
 If showHairA$<>""
  If headwear=1
   If showHairA$="H_Side" Or showHairA$="H_Mop" Then showHairA$="H_Part"
  EndIf
  If headwear=2 Then showHairA$="" : showHairB$=""
  If headwear=>3 And headwear=<9
   If showHairA$="H_Buzz"
    showHairA$=""
   Else
    showHairA$="H_Bald"
    If charHairStyle(char)=6 Or charHairStyle(char)=15 Then showHairA$="H_Oaf"
   EndIf
  EndIf
 EndIf
 ;compose hair
 If showHairA$<>""
  EntityAlpha FindChild(p(cyc),showHairA$),1
  EntityTexture FindChild(p(cyc),showHairA$),tHair(charHair(char));,0,1
  tHairAccess(charHair(char))=1
 EndIf
 If showHairB$<>""
  EntityAlpha FindChild(p(cyc),showHairB$),1 
  EntityTexture FindChild(p(cyc),showHairB$),tHair(charHair(char));,0,1
  tHairAccess(charHair(char))=1
  If showHairB$="H_Pony" Then EntityTexture FindChild(p(cyc),showHairB$),tPony,0,2
 EndIf
 ;add shaved layer
 EntityTexture FindChild(p(cyc),"Head"),tMouth(0),0,2 
 If charHairStyle(char)=>1 And charHairStyle(char)=<4
  EntityTexture FindChild(p(cyc),"Head"),tShaved(charHairStyle(char)),0,2
 EndIf
 If charHairStyle(char)=46 Then EntityTexture FindChild(p(cyc),"Head"),tShaved(5),0,2
 If charHairStyle(char)=47 Then EntityTexture FindChild(p(cyc),"Head"),tShaved(6),0,2
 If showHairA$="H_Buzz" Or showHairA$="H_Rows" Then EntityTexture FindChild(p(cyc),"Head"),tShaved(3),0,2
End Function

;REMOVE ALL HEADWEAR
Function RemoveHeadwear(cyc)
 HideEntity FindChild(p(cyc),"Band01")
 HideEntity FindChild(p(cyc),"Band02")
 HideEntity FindChild(p(cyc),"Bandana")
 HideEntity FindChild(p(cyc),"Cap")
 HideEntity FindChild(p(cyc),"Hat")
End Function

;APPLY HEADWEAR
Function ApplyHeadwear(cyc)
 ;identify variables
 char=pChar(cyc)
 ;hide by default
 RemoveHeadwear(cyc)
 ;headband
 If charHatStyle(char)=1
  For count=1 To 2
   ShowEntity FindChild(p(cyc),"Band0"+count)
   EntityTexture FindChild(p(cyc),"Band0"+count),tHat(charHat(char)),0,1 
   tHatAccess(charHat(char))=1
  Next
  If charHairStyle(char)=>5 And charHairStyle(char)<>46 And charHairStyle(char)<>47
   If charHairStyle(char)<>18 And charHairStyle(char)<>20 And charHairStyle(char)<>21 And charHairStyle(char)<>32 And charHairStyle(char)<>33 And charHairStyle(char)<>44 And charHairStyle(char)<>45
    HideEntity FindChild(p(cyc),"Band02")
   EndIf
  EndIf
 EndIf
 ;bandana
 If charHatStyle(char)=2
  HideEntity FindChild(p(cyc),"L_Ear")
  HideEntity FindChild(p(cyc),"R_Ear")
  ShowEntity FindChild(p(cyc),"Bandana")
  EntityTexture FindChild(p(cyc),"Bandana"),tHat(charHat(char)),0,1 
  tHatAccess(charHat(char))=1
 Else
  ShowEntity FindChild(p(cyc),"L_Ear")
  ShowEntity FindChild(p(cyc),"R_Ear")
 EndIf
 ;caps
 If charHatStyle(char)=>3 And charHatStyle(char)=<6
  ShowEntity FindChild(p(cyc),"Cap")
  EntityTexture FindChild(p(cyc),"Cap"),tHat(charHat(char)),0,1
  tHatAccess(charHat(char))=1
  PositionEntity FindChild(p(cyc),"Cap"),-0.33,34.39,3.45 
  If charHairStyle(char)=<4 Or charHairStyle(char)=46 Or charHairStyle(char)=47 Then PositionEntity FindChild(p(cyc),"Cap"),-0.33,34.39,6.6
  RotateEntity FindChild(p(cyc),"Cap"),0,0,0
  If charHatStyle(char)=4 ;tipped variation
   PositionEntity FindChild(p(cyc),"Cap"),1.03,41.19,5.06 
   If charHairStyle(char)=<4 Or charHairStyle(char)=46 Or charHairStyle(char)=47 Then PositionEntity FindChild(p(cyc),"Cap"),2.11,39.19,9.73 
   RotateEntity FindChild(p(cyc),"Cap"),18.60,-21.79,0
  EndIf
  If charHatStyle(char)=5 ;raised variation
   PositionEntity FindChild(p(cyc),"Cap"),-1.15,37.03,1.97 
   If charHairStyle(char)=<4 Or charHairStyle(char)=46 Or charHairStyle(char)=47 Then PositionEntity FindChild(p(cyc),"Cap"),-0.52,35.03,5.61
   RotateEntity FindChild(p(cyc),"Cap"),-25.1,12.5,0
  EndIf
  If charHatStyle(char)=6 ;reversed variation
   PositionEntity FindChild(p(cyc),"Cap"),0.05,32.4,3.54
   If charHairStyle(char)=<4 Or charHairStyle(char)=46 Or charHairStyle(char)=47 Then PositionEntity FindChild(p(cyc),"Cap"),0.05,30.4,6.54 
   RotateEntity FindChild(p(cyc),"Cap"),23.77,180.9,0
  EndIf
 EndIf
 ;hats
 If charHatStyle(char)=>7 And charHatStyle(char)=<9
  ShowEntity FindChild(p(cyc),"Hat")
  EntityTexture FindChild(p(cyc),"Hat"),tHat(charHat(char)),0,1
  tHatAccess(charHat(char))=1
  PositionEntity FindChild(p(cyc),"Hat"),-0.33,34.39,3.45 
  If charHairStyle(char)=<4 Or charHairStyle(char)=46 Or charHairStyle(char)=47 Then PositionEntity FindChild(p(cyc),"Hat"),-0.33,34.39,6.6
  RotateEntity FindChild(p(cyc),"Hat"),0,0,0
  If charHatStyle(char)=8 ;tipped variation
   PositionEntity FindChild(p(cyc),"Hat"),2.43,41.62,5.14 
   If charHairStyle(char)=<4 Or charHairStyle(char)=46 Or charHairStyle(char)=47 Then PositionEntity FindChild(p(cyc),"Hat"),2.43,39.62,6.14 
   RotateEntity FindChild(p(cyc),"Hat"),20,-18.9,-7.4
   If charSpecs(char)>0
    PositionEntity FindChild(p(cyc),"Hat"),2.43,42.16,5.14  
    RotateEntity FindChild(p(cyc),"Hat"),16.9,-18.9,-7.4
   EndIf
  EndIf
  If charHatStyle(char)=9 ;raised variation
   PositionEntity FindChild(p(cyc),"Hat"),1.69,40.73,1.22 
   If charHairStyle(char)=<4 Or charHairStyle(char)=46 Or charHairStyle(char)=47 Then PositionEntity FindChild(p(cyc),"Hat"),1.69,36.44,4.45
   RotateEntity FindChild(p(cyc),"Hat"),-21.47,2.4,0
  EndIf
 EndIf
End Function

;REMOVE ALL EYEWEAR
Function RemoveEyewear(cyc)
 HideEntity FindChild(p(cyc),"Specs")
 HideEntity FindChild(p(cyc),"Lens01")
 HideEntity FindChild(p(cyc),"Lens02")
 HideEntity FindChild(p(cyc),"Patch")
End Function

;APPLY EYEWEAR
Function ApplyEyewear(cyc)
 ;identify variables
 char=pChar(cyc)
 ;hide by default
 RemoveEyewear(cyc)
 If charSpecs(char)=>1 And charSpecs(char)=<7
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
  If charSpecs(char)=1 
   EntityTexture FindChild(p(cyc),"Specs"),tSpecs(1)
  EndIf
  ;silver frame
  If charSpecs(char)=2 
   EntityTexture FindChild(p(cyc),"Specs"),tSpecs(2)
  EndIf
  ;black frame
  If charSpecs(char)=3 
   EntityTexture FindChild(p(cyc),"Specs"),tSpecs(3)
  EndIf
  ;amber lenses
  If charSpecs(char)=4 
   EntityTexture FindChild(p(cyc),"Specs"),tSpecs(1)
   For count=1 To 2
    EntityColor FindChild(p(cyc),"Lens0"+count),100,30,0
    EntityAlpha FindChild(p(cyc),"Lens0"+count),0.5
   Next
  EndIf
  ;yellow lenses
  If charSpecs(char)=5 
   EntityTexture FindChild(p(cyc),"Specs"),tSpecs(3)
   For count=1 To 2
    EntityColor FindChild(p(cyc),"Lens0"+count),255,240,0
    EntityAlpha FindChild(p(cyc),"Lens0"+count),0.5
   Next
  EndIf
  ;black shades
  If charSpecs(char)=6
   EntityTexture FindChild(p(cyc),"Specs"),tSpecs(3)
   For count=1 To 2
    EntityColor FindChild(p(cyc),"Lens0"+count),0,0,0
    EntityAlpha FindChild(p(cyc),"Lens0"+count),0.75
   Next
  EndIf
  ;gold-rimmed shades
  If charSpecs(char)=7
   EntityTexture FindChild(p(cyc),"Specs"),tSpecs(1)
   For count=1 To 2
    EntityColor FindChild(p(cyc),"Lens0"+count),0,0,0
    EntityAlpha FindChild(p(cyc),"Lens0"+count),0.75
   Next
  EndIf
 EndIf
 ;eye-patch
 If charSpecs(char)=8
  ShowEntity FindChild(p(cyc),"Patch")
 EndIf
End Function

;REMOVE ALL ACCESSORIES
Function RemoveAccessories(cyc)
 HideEntity FindChild(p(cyc),"Necklace")
 HideEntity FindChild(p(cyc),"Bracelet")
 HideEntity FindChild(p(cyc),"Watch")
 HideEntity FindChild(p(cyc),"Earring01")
 HideEntity FindChild(p(cyc),"Earring02")
 HideEntity FindChild(p(cyc),"Ring01")
 HideEntity FindChild(p(cyc),"Ring02")
End Function

;APPLY EYEWEAR
Function ApplyAccessories(cyc)
 ;identify variables
 char=pChar(cyc)
 ;hide by default
 RemoveAccessories(cyc)
 ;rings
 If charAccessory(char)=1 Or charAccessory(char)=6 Or charAccessory(char)=7
  For count=1 To 2
   ShowEntity FindChild(p(cyc),"Ring0"+count)
   EntityShininess FindChild(p(cyc),"Ring0"+count),1.0
  Next
 EndIf
 ;earrings
 If charAccessory(char)=2 Or charAccessory(char)=7
  For count=1 To 2
   ShowEntity FindChild(p(cyc),"Earring0"+count)
   EntityShininess FindChild(p(cyc),"Earring0"+count),1.0
  Next
 EndIf
 ;necklace
 If charAccessory(char)=3 Or charAccessory(char)=6 Or charAccessory(char)=7
  ShowEntity FindChild(p(cyc),"Necklace")
  EntityShininess FindChild(p(cyc),"Necklace"),1.0
 EndIf
 ;bracelet
 If charAccessory(char)=4 Or charAccessory(char)=6 Or charAccessory(char)=7
  ShowEntity FindChild(p(cyc),"Bracelet")
  EntityShininess FindChild(p(cyc),"Bracelet"),1.0
 EndIf
 ;watch
 If charAccessory(char)=5 Or charAccessory(char)=6 Or charAccessory(char)=7
  ShowEntity FindChild(p(cyc),"Watch")
  EntityShininess FindChild(p(cyc),"Watch"),1.0
 EndIf
 
End Function

;REMOVE INSTRUMENTS
Function RemoveInstruments(cyc)
 ;microphone
 HideEntity FindChild(p(cyc),"Mic")
 ;guitar
 HideEntity FindChild(p(cyc),"Guitar")
 HideEntity FindChild(p(cyc),"Fret")
 HideEntity FindChild(p(cyc),"Hollow")
 For count=1 To 6
  HideEntity FindChild(p(cyc),"String0"+count) 
 Next
 ;drum kit
 HideEntity FindChild(p(cyc),"Stool")
 HideEntity FindChild(p(cyc),"Stick01")
 HideEntity FindChild(p(cyc),"Stick02")
 HideEntity FindChild(p(cyc),"Drums")
 HideEntity FindChild(p(cyc),"Cymbal")
 HideEntity FindChild(p(cyc),"Hihat01")
 HideEntity FindChild(p(cyc),"Hihat02") 
 ;keyboard
 HideEntity FindChild(p(cyc),"Keyboard")
 HideEntity FindChild(p(cyc),"Stand")
 ;decks
 HideEntity FindChild(p(cyc),"Deck01")
 HideEntity FindChild(p(cyc),"Disc01")
 HideEntity FindChild(p(cyc),"Deck02")
 HideEntity FindChild(p(cyc),"Disc02")
End Function

;APPLY INSTRUMENTS
Function ApplyInstruments(cyc,role)
 char=pChar(cyc)
 ;remove by default
 RemoveInstruments(cyc)
 ;microphone
 If role=1 Then ShowEntity FindChild(p(cyc),"Mic")
 ;guitar
 If role=3 
  ShowEntity FindChild(p(cyc),"Guitar")
  EntityTexture FindChild(p(cyc),"Guitar"),tGuitar(charInstrument(char)),0,1 
  tGuitarAccess(charInstrument(char))=1
  ShowEntity FindChild(p(cyc),"Fret")
  ShowEntity FindChild(p(cyc),"Hollow")
  For count=1 To 6
   ShowEntity FindChild(p(cyc),"String0"+count) 
   EntityShininess FindChild(p(cyc),"String0"+count),1.0
  Next
 EndIf
 ;drum kit
 If role=4
  ShowEntity FindChild(p(cyc),"Stool")
  ShowEntity FindChild(p(cyc),"Stick01")
  ShowEntity FindChild(p(cyc),"Stick02")
  ShowEntity FindChild(p(cyc),"Drums")
  ShowEntity FindChild(p(cyc),"Cymbal")
  EntityShininess FindChild(p(cyc),"Cymbal"),1.0
  For count=1 To 2
   ShowEntity FindChild(p(cyc),"Hihat0"+count)
   EntityShininess FindChild(p(cyc),"Hihat0"+count),1.0
  Next
 EndIf
 ;keyboard
 If role=5
  ShowEntity FindChild(p(cyc),"Keyboard")
  ShowEntity FindChild(p(cyc),"Stand")
 EndIf
 ;decks
 If role=6
  For count=1 To 2
   ShowEntity FindChild(p(cyc),"Deck0"+count)
   ShowEntity FindChild(p(cyc),"Disc0"+count)
   EntityShininess FindChild(p(cyc),"Disc0"+count),0.5
  Next
 EndIf
End Function

;APPLY CLOTHING
Function ApplyClothing(cyc)
 ;identify variables
 char=pChar(cyc)
 ;head
 For limb=1 To 4
  EntityTexture pLimb(cyc,limb),tFace(charFace(char)),0,0
  tFaceAccess(charFace(char))=1
  If limb=>2 And limb=<3 Then EntityTexture pLimb(cyc,limb),tEars,0,3
 Next
 ;facial hair
 limb=1
 If charBeard(char)>0
  EntityTexture pLimb(cyc,limb),tBeard(charBeard(char)),0,1
 Else
  EntityTexture pLimb(cyc,limb),tMouth(0),0,1
 EndIf
 ;body
 limb=5
 EntityTexture pLimb(cyc,limb),tMouth(0),0,2
 EntityTexture pLimb(cyc,limb),tBody(charBody(char)),0,1
 tBodyAccess(charBody(char))=1
 If GetRace(char)>1 And tBodyType(charBody(char))>0
  EntityTexture pLimb(cyc,limb),tBodyShade(tBodyType(charBody(char))+(GetRace(char)-2)),0,2  
  tBodyShadeAccess(tBodyType(charBody(char))+(GetRace(char)-2))=1
 EndIf
 If charBaggy(char)=1 Or charBaggy(char)=3
  EntityAlpha FindChild(p(cyc),"Body_Bag"),1
  EntityAlpha FindChild(p(cyc),"Body"),0
 Else
  EntityAlpha FindChild(p(cyc),"Body"),1
  EntityAlpha FindChild(p(cyc),"Body_Bag"),0
 EndIf
 ;arms
 For limb=6 To 31
  If (limb=>8 And limb=<18) Or (limb=>21 And limb=<31)
   EntityTexture pLimb(cyc,limb),tMouth(0),0,2
   EntityTexture pLimb(cyc,limb),tHands(charHands(char)),0,1
   tHandsAccess(charHands(char))=1
   If GetRace(char)>1 And tHandType(charHands(char))>0
    EntityTexture pLimb(cyc,limb),tHandShade(tHandType(charHands(char))+(GetRace(char)-2)),0,2
    tHandShadeAccess(tHandType(charHands(char))+(GetRace(char)-2))=1
   EndIf
  Else
   EntityTexture pLimb(cyc,limb),tMouth(0),0,2
   EntityTexture pLimb(cyc,limb),tArm(charArms(char)),0,1
   tArmAccess(charArms(char))=1
   If GetRace(char)>1 And tArmType(charArms(char))>0
    EntityTexture pLimb(cyc,limb),tArmShade(tArmType(charArms(char))+(GetRace(char)-2)),0,2
    tArmShadeAccess(tArmType(charArms(char))+(GetRace(char)-2))=1
   EndIf
  EndIf
 Next
 ;legs
 For limb=36 To 44
  EntityTexture pLimb(cyc,limb),tMouth(0),0,2
  EntityTexture pLimb(cyc,limb),tLegs(charLegs(char)),0,1
  tLegsAccess(charLegs(char))=1 
  If GetRace(char)>1 And tLegType(charLegs(char))>0
   EntityTexture pLimb(cyc,limb),tLegShade(tLegType(charLegs(char))+(GetRace(char)-2)),0,2 
   tLegShadeAccess(tLegType(charLegs(char))+(GetRace(char)-2))=1
  EndIf
 Next
 If charBaggy(char)=2 Or charBaggy(char)=3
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
 If charShorts(char)>0
  For limb=36 To 38
   EntityTexture pLimb(cyc,limb),tMouth(0),0,2
   EntityTexture pLimb(cyc,limb),tLegs(charShorts(char)),0,1 
   tLegsAccess(charShorts(char))=1
  Next
  EntityAlpha FindChild(p(cyc),"L_Short"),1
  EntityAlpha FindChild(p(cyc),"R_Short"),1
 Else
  EntityAlpha FindChild(p(cyc),"L_Short"),0
  EntityAlpha FindChild(p(cyc),"R_Short"),0
 EndIf
 ;shoes
 If charShoes(char)<>charLegs(char)
  For count=1 To 2
   If count=1 Then limb=41 Else limb=44
   EntityTexture pLimb(cyc,limb),tMouth(0),0,2
   EntityTexture pLimb(cyc,limb),tLegs(charShoes(char)),0,1
   tLegsAccess(charShoes(char))=1
   If GetRace(char)>1 And tLegType(charShoes(char))>0
    EntityTexture pLimb(cyc,limb),tLegShade(tLegType(charShoes(char))+(GetRace(char)-2)),0,2 
    tLegShadeAccess(tLegType(charShoes(char))+(GetRace(char)-2))=1
   EndIf
  Next
 EndIf
End Function

;TEXTURE SUITABLE FOR SHORTS?
Function ShortsViable(option)
 viable=0
 If option=0 Or tLegType(option)=0 Then viable=1
 If tLegType(option)=5 Or tLegType(option)=7 Or tLegType(option)=9 Or tLegType(option)=11 Or tLegType(option)=19 Then viable=1
 Return viable
End Function