;//////////////////////////////////////////////////////////////////////////////
;----------------------------- JESUS PROJECT: VARIABLES -----------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////
;------------------ STRUCTURE -------------------------
;//////////////////////////////////////////////////////
Global version=1
Global screen,oldScreen,screenAgenda 
Global screenCall,callX,callY
Global go,gotim
Global foc,subFoc
Global timer,keytim
Global file
;diagnostics
Global tester#

;//////////////////////////////////////////////////////
;------------------- OPTIONS --------------------------
;//////////////////////////////////////////////////////
.Options
;constants
Global optPlayLim=50,optCharLim=300
Global optLieHP=200,optCrawlHP=75
Global optPause
;preferences
Global optMenuRes=2,optGameRes=optMenuRes,optWindow=0
Global optFog=1,optDetail=2,optPlants=1
Global optFX=1,optShadows=1,optGore=3 ;0=none, 1=scars, 2=pools, 3=limbs
Global optFrameRate=30,optWireFrame=0
Global optPopulation=15,optRandomize=0
Global optEasyEat=1,optMusicVolume=20
;scene selection
Global optStory,optLocation,optTargetLocation
;keys & buttons
Global keyAttack=30,keyManipulate=31,keyRun=44,keyPickUp=45,keyMeditate=57
Global buttAttack=1,buttManipulate=2,buttRun=3,buttPickUp=4,buttMeditate=7
Global controlTim

;//////////////////////////////////////////////////////
;------------------- PROGRESS -------------------------
;//////////////////////////////////////////////////////
.Progress
;slot status
Global slot
Dim slotActive(3)
Dim slotName$(3)
Dim slotPreview(3)
slotActive(0)=1
Global targetSlot,gamInherit
Global gamCompleted
;career status
Global game=1
Global gamLocation,gamOldLocation,gamTargetLocation
Global gamNewLocation,gamExit,gamEnter
Global gamClock=Rnd(0,20000),gamDate
Global gamTrial,gamSentence 
Dim gamPrison(6) ;time for prisons to be locked shut
Global gamSamaritanSwitch
;storylines
Global gamStory,gamStoryDelay
Global gamPromo,promoDelay,promoTim
Global promoLineA$,promoLineB$
Global promoReference$
Global promoSpeaker,promoPublic,promoVariable
Global promoGuilty,promoInnocent,promoCrime
Global promoOptionA$,promoOptionB$
Global promoStage,promoEffect
Dim promoActor(6)
Dim promoUsed(200)
Dim promoBlock(200)
;quotes
Global gamQuote,no_quotes=99

;///////////////////////////////////////////////////////
;---------------------- MIRACLES -----------------------
;///////////////////////////////////////////////////////
.Miracles
;miracles
Dim powerName$(20)
Dim powerX(20),powerY(20)
Dim powerActivate(20) ;-1=N/A, 0=customize, 1=trigger
Dim powerHand(20) ;0=N/A, 1=point, 2=universal
Dim powerLearned(20)
;defaults
For count=1 To 20
 powerLearned(count)=1
Next
powerLearned(1)=1
;1st level
powerName$(0)="None"
n=1 : powerName$(n)="Meditation" : powerX(n)=0 : powerY(n)=147 : powerActivate(n)=-1 : powerHand(n)=0
;2nd level
n=2 : powerName$(n)="Nourishment" : powerX(n)=-49 : powerY(n)=98 : powerActivate(n)=1 : powerHand(n)=1
n=3 : powerName$(n)="Hypnosis" : powerX(n)=0 : powerY(n)=98 : powerActivate(n)=1 : powerHand(n)=1
n=4 : powerName$(n)="Magnetism" : powerX(n)=49 : powerY(n)=98 : powerActivate(n)=1 : powerHand(n)=1
;3rd level
n=5 : powerName$(n)="Weightlessness" : powerX(n)=-49 : powerY(n)=49 : powerActivate(n)=1 : powerHand(n)=1
n=6 : powerName$(n)="Speed" : powerX(n)=0 : powerY(n)=49 : powerActivate(n)=1 : powerHand(n)=1
n=7 : powerName$(n)="Levitation" : powerX(n)=49 : powerY(n)=49 : powerActivate(n)=1 : powerHand(n)=0
;4th level
n=8 : powerName$(n)="Landscape" : powerX(n)=-49 : powerY(n)=0 : powerActivate(n)=0 : powerHand(n)=2
n=9 : powerName$(n)="Time" : powerX(n)=0 : powerY(n)=0 : powerActivate(n)=0 : powerHand(n)=2
n=10 : powerName$(n)="Sea Level" : powerX(n)=49 : powerY(n)=0 : powerActivate(n)=0 : powerHand(n)=2
;5th level
n=11 : powerName$(n)="Appearance" : powerX(n)=-49 : powerY(n)=-49 : powerActivate(n)=0 : powerHand(n)=1
n=12 : powerName$(n)="Size" : powerX(n)=0 : powerY(n)=-49 : powerActivate(n)=0 : powerHand(n)=1
n=13 : powerName$(n)="Costume" : powerX(n)=49 : powerY(n)=-49 : powerActivate(n)=0 : powerHand(n)=1
;6th level
n=14 : powerName$(n)="Possession" : powerX(n)=-49 : powerY(n)=-98 : powerActivate(n)=0 : powerHand(n)=1
n=15 : powerName$(n)="Vision" : powerX(n)=0 : powerY(n)=-98 : powerActivate(n)=1 : powerHand(n)=2
n=16 : powerName$(n)="Invisibility" : powerX(n)=49 : powerY(n)=-98 : powerActivate(n)=1 : powerHand(n)=2
;7th level
n=17 : powerName$(n)="Manifestation" : powerX(n)=-49 : powerY(n)=-147 : powerActivate(n)=0 : powerHand(n)=1
n=18 : powerName$(n)="Strength" : powerX(n)=0 : powerY(n)=-147 : powerActivate(n)=1 : powerHand(n)=1
n=19 : powerName$(n)="Healing" : powerX(n)=49 : powerY(n)=-147 : powerActivate(n)=1 : powerHand(n)=1
;bonus level
n=20 : powerName$(n)="Evil" : powerX(n)=-49 : powerY(n)=-147 : powerActivate(n)=1 : powerHand(n)=1

;///////////////////////////////////////////////////////
;----------------------- SOUND -------------------------
;///////////////////////////////////////////////////////
.Sound
;music
Global chTheme,chCurrentTheme,chThemeChange
Global chThemeVol#,chThemeTarget#
Dim sTheme(5)
For count=1 To 4
 sTheme(count)=LoadSound("Sound/Music/Theme0"+count+".mp3")
Next
;menu effects
Global sMenuBrowse=LoadSound("Sound/Browse.wav")
Global sMenuSelect=LoadSound("Sound/Select.wav")
Global sMenuGo=LoadSound("Sound/Confirm.wav")
Global sMenuBack=LoadSound("Sound/Cancel.wav")
Global sVoid=LoadSound("Sound/Void.wav")
Global sTrash=LoadSound("Sound/Trash.wav")
Global sCamera=LoadSound("Sound/Camera.wav")
;atmosphere
Global chAtmos,chFire
Global sAtmos=LoadSound("Sound/World/Atmosphere.wav")
Global sFire=LoadSound("Sound/World/Fire.wav")
Global chWord,chWordVol#,chWordTargetVol#
Global sWord=LoadSound("Sound/World/Word.wav")
Global sMiracle=LoadSound("Sound/World/Miracle.wav")
Global sPrison=LoadSound("Sound/World/Prison.wav")
Global sExplosion=LoadSound("Sound/World/Explosion.wav")
;movements
Dim sShuffle(3)
For count=1 To 3
 sShuffle(count)=Load3DSound("Sound/Movement/Shuffle0"+count+".wav")
Next
Dim sStep(6)
For count=1 To 4
 sStep(count)=Load3DSound("Sound/Movement/Step0"+count+".wav")
Next
Dim sSplash(4)
For count=1 To 2
 sSplash(count)=Load3DSound("Sound/Movement/Splash0"+count+".wav")
Next
Global sFall=Load3DSound("Sound/Movement/Fall.wav")
Global sThud=Load3DSound("Sound/Movement/Thud.wav")
Global sSwing=Load3DSound("Sound/Movement/Swing.wav")
Global sEat=Load3DSound("Sound/Movement/Eat.wav")
Global sDrink=Load3DSound("Sound/Movement/Drink.wav")
;impacts
Dim sImpact(7),sBlock(7) ;1-4=weak, 5-6=strong, 7=major
For count=1 To 7
 sImpact(count)=Load3DSound("Sound/Impacts/Impact"+Dig$(count,10)+".wav")
 sBlock(count)=Load3DSound("Sound/Impacts/Block"+Dig$(count,10)+".wav")
Next
Global sBleed=Load3DSound("Sound/Impacts/Bleed.wav")
Global sStab=Load3DSound("Sound/Props/Stab.wav")
;props
Global sItem=Load3DSound("Sound/Props/Generic.wav")
Global sBlade=Load3DSound("Sound/Props/Blade.wav")
Global sMetal=Load3DSound("Sound/Props/Metal.wav")
Global sWood=Load3DSound("Sound/Props/Wood.wav")
Global sCane=Load3DSound("Sound/Props/Cane.wav")
Global sRock=Load3DSound("Sound/Props/Rock.wav")
Global sAxe=Load3DSound("Sound/Props/Axe.wav")
Global sHammer=Load3DSound("Sound/Props/Hammer.wav")
Global sBag=Load3DSound("Sound/Props/Bag.wav")
Global sWhip=Load3DSound("Sound/Props/Whip.wav")
Global sBone=Load3DSound("Sound/Props/Bone.wav")
Global sMeat=Load3DSound("Sound/Props/Meat.wav")
;pain
Dim sPain(10)
For count=1 To 8
 sPain(count)=Load3DSound("Sound/Pain/Pain0"+count+".wav")
Next
Dim sAgony(5)
For count=1 To 3
 sAgony(count)=Load3DSound("Sound/Pain/Agony0"+count+".wav")
Next
Global chDeath
Global sDeath=Load3DSound("Sound/Pain/Death.wav")
Global sChoke=Load3DSound("Sound/Pain/Choke.wav")
Global sBreakdown=Load3DSound("Sound/Pain/Breakdown.wav")

;///////////////////////////////////////////////////////
;--------------------- GRAPHICS ------------------------
;///////////////////////////////////////////////////////
.Images
;variables
Dim font(20)
Dim fontStory(20)
Dim fontQuote(10)
Dim gLogo(5)
Dim gMenu(10)
Global gBackground,gMDickie
Global gCursor,gMeter
Global gChakraMap
Dim gMeterIcon(3)
Dim gPowerHighlight(20)
Dim gPowerFaded(20)
Global gJourney,gTarget,gWanted
Dim gMapHighlight(32)
Dim gMapFaded(32)
Dim gGameBox(10)
;LOADING PROCESS
Function LoadImages()
 ;main font
 size=8
 For count=0 To 16
  font(count)=LoadFont("Kelt Caps Freehand.ttf",size,0,0,0)
  size=size+2
 Next 
 ;story font
 fontStory(0)=LoadFont("Times New Roman",12,0,0,0)
 size=15
 For count=1 To 11
  fontStory(count)=LoadFont("Times New Roman",size,1,0,0)
  size=size+3
 Next  
 ;quote fonts
 fontQuote(1)=LoadFont("Times New Roman",20,1,0,0)
 fontQuote(2)=LoadFont("Times New Roman",20,1,1,0)
 fontQuote(3)=LoadFont("Times New Roman",24,1,1,0)
 ;background
 gBackground=LoadImage("Graphics/Background.JPG")
 MaskImage gBackground,255,0,255
 ResizeImage gBackground,GraphicsWidth(),GraphicsHeight()
 ;logos
 gMDickie=LoadImage("Graphics/MDickie.png")
 MaskImage gMDickie,255,0,255
 For count=1 To 3
  gLogo(count)=LoadImage("Graphics/Logo0"+count+".png")
  MaskImage gLogo(count),255,0,255
 Next
 ;menu boxes
 For count=1 To 4
  gMenu(count)=LoadImage("Graphics/Menus/Menu0"+count+".png")
  MaskImage gMenu(count),255,0,255
 Next
 ;menu icons
 gCursor=LoadImage("Graphics/Cursor.png")
 MaskImage gCursor,255,0,255
 ;meters
 gMeter=LoadImage("Graphics/Meter.png")
 MaskImage gMeter,255,0,255
 For count=1 To 3
  gMeterIcon(count)=LoadImage("Graphics/Icon"+Dig$(count,10)+".png")
  MaskImage gMeterIcon(count),255,0,255
 Next
 ;map
 gJourney=LoadImage("Graphics/Map/Journey.png")
 MaskImage gJourney,255,0,255
 gTarget=LoadImage("Graphics/Map/Target.png")
 MaskImage gTarget,255,0,255
 gWanted=LoadImage("Graphics/Map/Wanted.png")
 MaskImage gWanted,255,0,255
 For count=1 To 32
  gMapHighlight(count)=LoadImage("Graphics/Map/Highlight"+Dig$(count,10)+".png")
  MaskImage gMapHighlight(count),255,0,255
  gMapFaded(count)=LoadImage("Graphics/Map/Faded"+Dig$(count,10)+".png")
  MaskImage gMapFaded(count),255,0,255
 Next
 ;chakras
 gChakraMap=LoadImage("Graphics/Powers/Chakras.png")
 MaskImage gChakraMap,255,0,255
 For count=1 To 20
  gPowerHighlight(count)=LoadImage("Graphics/Powers/Highlight"+Dig$(count,10)+".png")
  MaskImage gPowerHighlight(count),255,0,255
  gPowerFaded(count)=LoadImage("Graphics/Powers/Faded"+Dig$(count,10)+".png")
  MaskImage gPowerFaded(count),255,0,255
 Next
 ;credit boxes
 For count=1 To 10
  If count=<2 Or count=10
   gGameBox(count)=LoadImage("Graphics/Credits/Box"+Dig$(count,10)+".png")
  Else
   gGameBox(count)=LoadImage("Graphics/Credits/Box"+Dig$(count,10)+".JPG")
  EndIf
  MaskImage gGameBox(count),255,0,255
 Next
End Function

;///////////////////////////////////////////////////////
;--------------------- TEXTURES ------------------------
;///////////////////////////////////////////////////////
.Textures
;count costume folders
Global no_costumes=0
Repeat 
 folder=ReadDir(CurrentDir$()+"Characters/Costumes/Costume"+Dig$(no_costumes+1,10))+"/"
  If folder>0 Then no_costumes=no_costumes+1
 CloseDir(folder)
Until folder=0
;count robe folders
Global no_robes=0
Repeat 
 folder=ReadDir(CurrentDir$()+"Characters/Robes/Robe"+Dig$(no_robes+1,10))+"/"
  If folder>0 Then no_robes=no_robes+1
 CloseDir(folder)
Until folder=0
;count turban textures
Global no_turbans=0
folder=ReadDir(CurrentDir$()+"Characters/Turbans/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,6))
  If FileType(CurrentDir$()+"Characters/Turbans/"+filename$)=1 And namer$="TURBAN" And no_turbans<100 Then no_turbans=no_turbans+1
 Until filename$=""
CloseDir(folder)
;count hair textures
Global no_hairs=0
folder=ReadDir(CurrentDir$()+"Characters/Hair/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,4))
  If FileType(CurrentDir$()+"Characters/Hair/"+filename$)=1 And namer$="HAIR" And no_hairs<100 Then no_hairs=no_hairs+1
 Until filename$=""
CloseDir(folder)
;count face textures
Global no_faces=0
folder=ReadDir(CurrentDir$()+"Characters/Faces/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,4))
  If FileType(CurrentDir$()+"Characters/Faces/"+filename$)=1 And namer$="FACE" And no_faces<100 Then no_faces=no_faces+1
 Until filename$=""
CloseDir(folder)
;count eye textures
Global no_eyes=0
folder=ReadDir(CurrentDir$()+"Characters/Eyes/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,4))
  If FileType(CurrentDir$()+"Characters/Eyes/"+filename$)=1 And namer$="EYES" And no_eyes<100 Then no_eyes=no_eyes+1
 Until filename$=""
CloseDir(folder)
;world variables
Global tTerrain,tSurface
Global tSky,tWater,tCoins
Global tReeds,tPalm
Dim tTree(10)
Dim tFlower(10)
;costume variables
Global tEars,tPony
Dim tEyebrows(3)
Dim tMouth(5)
Dim tShaved(4)
Dim tEyes(100),tEyesAccess(100)
Dim tTurban(100),tTurbanAccess(100)
Dim tHair(100),tHairAccess(100)
Dim tFace(100),tFaceType(100),tFaceAccess(100)
Dim tHeadwear(100),tHeadwearAccess(100)
Dim tBody(100,2),tBodyType(100,2),tBodyAccess(100,2)
Dim tArm(100,2),tArmType(100,2),tArmAccess(100,2)
Dim tLegs(100,2),tLegType(100,2),tLegsAccess(100,2)
;robe/race overlays
Global tBlank
Dim tBodyRobe(100),tBodyRobeAccess(100)
Dim tArmRobe(100),tArmRobeAccess(100)
Dim tLegRobe(100),tLegRobeAccess(100)
Dim tBodyShade(100),tBodyShadeAccess(100)
Dim tArmShade(100),tArmShadeAccess(100)
Dim tHandShade(100),tHandShadeAccess(100)
Dim tLegShade(100),tLegShadeAccess(100)
;gore variables
Dim tEyeScar(5)
Dim tFaceScar(5)
Dim tBodyScar(5)
Dim tArmScar(5)
Dim tHandScar(5)
Dim tLegScar(5)
Dim tSeverEyes(3)
Dim tSeverEars(3)
Dim tSeverBody(3)
Dim tSeverArm(3)
Dim tSeverHand(3)
Dim tSeverLegs(3)
;LOADING PROCESS
Function LoadTextures()
 Loader("Please Wait","Loading Textures")
 ;world
 tSurface=LoadTexture("World/Maps/Surface.JPG")
 tWater=LoadTexture("World/Water/Water.JPG")
 tCoins=LoadTexture("World/Sprites/Coins.png",4)
 ;foliage
 tReeds=LoadTexture("World/Foliage/Reeds.png",4)
 tPalm=LoadTexture("World/Foliage/Palm.png",4)
 For count=1 To 7
  tTree(count)=LoadTexture("World/Foliage/Tree"+Dig$(count,10)+".png",4)
 Next
 For count=1 To 4
  tFlower(count)=LoadTexture("World/Foliage/Flower"+Dig$(count,10)+".png",4)
 Next
 ;headwear
 Loader("Please Wait","Loading Headwear")
 For count=1 To no_turbans
  tTurban(count)=LoadTexture("Characters/Turbans/Turban"+Dig$(count,10)+".JPG")
 Next
 ;hair
 tPony=LoadTexture("Characters/Hair/Pony.JPG") 
 For count=1 To 4
  tShaved(count)=LoadTexture("Characters/Hair/Shaved"+Dig$(count,10)+".JPG")
 Next
 For count=1 To no_hairs
  tHair(count)=LoadTexture("Characters/Hair/Hair"+Dig$(count,10)+".JPG")
 Next
 ;facial features
 Loader("Please Wait","Loading Expressions")
 tEars=LoadTexture("Characters/Expressions/Ears.JPG")
 For count=1 To 3
  tEyebrows(count)=LoadTexture("Characters/Expressions/Eyes0"+count+".JPG")
 Next
 For count=0 To 5
  tMouth(count)=LoadTexture("Characters/Expressions/Mouth0"+count+".JPG")
 Next
 ;eyeballs
 For count=1 To no_eyes
  tEyes(count)=LoadTexture("Characters/Eyes/Eyes"+Dig$(count,10)+".JPG")
 Next
 ;face textures
 Loader("Please Wait","Loading Faces")
 For count=1 To no_faces
  tFaceType(count)=0
  For scan=1 To 3
   If FileType("Characters/Faces/Face"+Dig$(count,10)+" ("+scan+").JPG")=1 Then tFaceType(count)=scan
  Next
  tFace(count)=LoadTexture("Characters/Faces/Face"+Dig$(count,10)+""+TextureAffix$(tFaceType(count))+".JPG")
 Next
 ;costume components
 Loader("Please Wait","Loading Costumes")
 For coz=1 To no_costumes
  tHeadwear(coz)=LoadTexture("Characters/Costumes/Costume"+Dig$(coz,10)+"/Headwear.JPG")
  For robe=1 To 2
   ;bodies
   tBodyType(coz,robe)=0
   For scan=1 To 20
    If FileType("Characters/Costumes/Costume"+Dig$(coz,10)+"/Body"+Dig$(robe,10)+" ("+scan+").JPG")=1 Then tBodyType(coz,robe)=scan
   Next
   tBody(coz,robe)=LoadTexture("Characters/Costumes/Costume"+Dig$(coz,10)+"/Body"+Dig$(robe,10)+""+TextureAffix$(tBodyType(coz,robe))+".JPG")
   ;arms
   tArmType(coz,robe)=0
   For scan=1 To 20
    If FileType("Characters/Costumes/Costume"+Dig$(coz,10)+"/Arm"+Dig$(robe,10)+" ("+scan+").JPG")=1 Then tArmType(coz,robe)=scan
   Next
   tArm(coz,robe)=LoadTexture("Characters/Costumes/Costume"+Dig$(coz,10)+"/Arm"+Dig$(robe,10)+""+TextureAffix$(tArmType(coz,robe))+".JPG")  
   ;legs
   tLegType(coz,robe)=0
   For scan=1 To 20
    If FileType("Characters/Costumes/Costume"+Dig$(coz,10)+"/Legs"+Dig$(robe,10)+" ("+scan+").JPG")=1 Then tLegType(coz,robe)=scan
   Next
   tLegs(coz,robe)=LoadTexture("Characters/Costumes/Costume"+Dig$(coz,10)+"/Legs"+Dig$(robe,10)+""+TextureAffix$(tLegType(coz,robe))+".JPG")
  Next
 Next
 ;robe overlays
 Loader("Please Wait","Loading Robes")
 For count=1 To no_robes
  tBodyRobe(count)=LoadTexture("Characters/Robes/Robe"+Dig$(count,10)+"/Body.JPG") 
  tArmRobe(count)=LoadTexture("Characters/Robes/Robe"+Dig$(count,10)+"/Arm.JPG") 
  tLegRobe(count)=LoadTexture("Characters/Robes/Robe"+Dig$(count,10)+"/Legs.JPG") 
 Next
 ;racial shades
 Loader("Please Wait","Loading Shades")
 tBlank=LoadTexture("Characters/Shading/Blank.png") 
 For count=1 To 20
  tBodyShade(count)=LoadTexture("Characters/Shading/Bodies/Body"+Dig$(count,10)+".JPG") 
  tArmShade(count)=LoadTexture("Characters/Shading/Arms/Arm"+Dig$(count,10)+".JPG") 
  tHandShade(count)=LoadTexture("Characters/Shading/Hands/Hands"+Dig$(count,10)+".JPG") 
  tLegShade(count)=LoadTexture("Characters/Shading/Legs/Legs"+Dig$(count,10)+".JPG") 
 Next
 ;scarring
 Loader("Please Wait","Loading Scars")
 For count=0 To 4
  tEyeScar(count)=LoadTexture("Characters/Scarring/Eye"+Dig$(count,10)+".JPG") 
  tFaceScar(count)=LoadTexture("Characters/Scarring/Face"+Dig$(count,10)+".JPG") 
  tBodyScar(count)=LoadTexture("Characters/Scarring/Body"+Dig$(count,10)+".JPG") 
  tArmScar(count)=LoadTexture("Characters/Scarring/Arm"+Dig$(count,10)+".JPG") 
  tHandScar(count)=LoadTexture("Characters/Scarring/Hand"+Dig$(count,10)+".JPG") 
  tLegScar(count)=LoadTexture("Characters/Scarring/Legs"+Dig$(count,10)+".JPG") 
 Next
 ;wounds
 For count=1 To 3
  tSeverEyes(count)=LoadTexture("Characters/Scarring/Wounds/Eyes"+Dig$(count,10)+".JPG") 
  tSeverEars(count)=LoadTexture("Characters/Scarring/Wounds/Ears"+Dig$(count,10)+".JPG") 
  tSeverBody(count)=LoadTexture("Characters/Scarring/Wounds/Body"+Dig$(count,10)+".JPG") 
  tSeverArm(count)=LoadTexture("Characters/Scarring/Wounds/Arm"+Dig$(count,10)+".JPG") 
  tSeverLegs(count)=LoadTexture("Characters/Scarring/Wounds/Legs"+Dig$(count,10)+".JPG") 
 Next
 For count=1 To 2
  tSeverHand(count)=LoadTexture("Characters/Scarring/Wounds/Hand"+Dig$(count,10)+".JPG") 
 Next 
End Function

;GET TEXTURE AFFIX
Function TextureAffix$(mask)
 affix$=""
 If mask>0 Then affix$=" ("+mask+")"
 Return affix$ 
End Function

;RESET TEXTURE RECORD
Function ResetTextures()
 ;costumes
 For count=1 To 100
  tTurbanAccess(count)=0
  tHairAccess(count)=0
  tFaceAccess(count)=0
  tEyesAccess(count)=0 
  tHeadwearAccess(count)=0
  For robe=1 To 2
   tBodyAccess(count,robe)=0
   tArmAccess(count,robe)=0
   tLegsAccess(count,robe)=0
  Next
 Next
 ;robes
 For count=1 To no_robes
  tBodyRobeAccess(count)=0
  tArmRobeAccess(count)=0
  tLegRobeAccess(count)=0
 Next
 ;racial shades
 For count=1 To 20
  tBodyShadeAccess(count)=0
  tArmShadeAccess(count)=0
  tHandShadeAccess(count)=0
  tLegShadeAccess(count)=0
 Next
End Function

;RESTORE TEXTURES
Function RestoreTextures()
 ;accessories
 For count=1 To no_turbans
  If tTurban(count)>0 And tTurbanAccess(count)>0
   FreeTexture tTurban(count)
   tTurban(count)=LoadTexture("Characters/Turbans/Turban"+Dig$(count,10)+".JPG")
  EndIf
 Next
 For count=1 To no_hairs
  If tHair(count)>0 And tHairAccess(count)>0
   FreeTexture tHair(count)
   tHair(count)=LoadTexture("Characters/Hair/Hair"+Dig$(count,10)+".JPG")
  EndIf
 Next
 For count=1 To no_faces
  If tFace(count)>0 And tFaceAccess(count)>0
   FreeTexture tFace(count)
   tFace(count)=LoadTexture("Characters/Faces/Face"+Dig$(count,10)+""+TextureAffix$(tFaceType(count))+".JPG")
  EndIf
 Next
 ;costumes
 For coz=1 To no_costumes
  For robe=1 To 2
   If tBody(coz,robe)>0 And tBodyAccess(coz,robe)>0
    FreeTexture tBody(coz,robe)
    tBody(coz,robe)=LoadTexture("Characters/Costumes/Costume"+Dig$(coz,10)+"/Body"+Dig$(robe,10)+""+TextureAffix$(tBodyType(coz,robe))+".JPG")
   EndIf
   If tArm(coz,robe)>0 And tArmAccess(coz,robe)>0
    FreeTexture tArm(coz,robe)
    tArm(coz,robe)=LoadTexture("Characters/Costumes/Costume"+Dig$(coz,10)+"/Arm"+Dig$(robe,10)+""+TextureAffix$(tArmType(coz,robe))+".JPG")
   EndIf
   If tLegs(coz,robe)>0 And tLegsAccess(coz,robe)>0
    FreeTexture tLegs(coz,robe)
    tLegs(coz,robe)=LoadTexture("Characters/Costumes/Costume"+Dig$(coz,10)+"/Legs"+Dig$(robe,10)+""+TextureAffix$(tLegType(coz,robe))+".JPG")
   EndIf
  Next
 Next
 ;robe overlays
 For count=1 To no_robes
  If tBodyRobe(count)>0 And tBodyRobeAccess(count)>0
   FreeTexture tBodyRobe(count)
   tBodyRobe(count)=LoadTexture("Characters/Robes/Robe"+Dig$(count,10)+"/Body.JPG") 
  EndIf
  If tArmRobe(count)>0 And tArmRobeAccess(count)>0
   FreeTexture tArmRobe(count)
   tArmRobe(count)=LoadTexture("Characters/Robes/Robe"+Dig$(count,10)+"/Arm.JPG") 
  EndIf
  If tLegRobe(count)>0 And tLegRobeAccess(count)>0
   FreeTexture tLegRobe(count)
   tLegRobe(count)=LoadTexture("Characters/Robes/Robe"+Dig$(count,10)+"/Legs.JPG") 
  EndIf
 Next
 ;racial shades
 For count=1 To 20
  If tBodyShade(count)>0 And tBodyShadeAccess(count)>0
   FreeTexture tBodyShade(count)
   tBodyShade(count)=LoadTexture("Characters/Shading/Bodies/Body"+Dig$(count,10)+".JPG") 
  EndIf
  If tArmShade(count)>0 And tArmShadeAccess(count)>0
   FreeTexture tArmShade(count)
   tArmShade(count)=LoadTexture("Characters/Shading/Arms/Arm"+Dig$(count,10)+".JPG") 
  EndIf
  If tLegShade(count)>0 And tLegShadeAccess(count)>0
   FreeTexture tLegShade(count)
   tLegShade(count)=LoadTexture("Characters/Shading/Legs/Legs"+Dig$(count,10)+".JPG") 
  EndIf
 Next
End Function

;//////////////////////////////////////////////////////
;-------------------- PLAYERS -------------------------
;//////////////////////////////////////////////////////
.Players
Global no_plays
Dim p(optPlayLim)
Dim pPivot(optPlayLim)
Dim pFoc(optPlayLim)
Dim pWeapFoc(optPlayLim)
Dim pFocBlock(optPlayLim)
Dim pX#(optPlayLim)
Dim pY#(optPlayLim)
Dim pZ#(optPlayLim)
Dim pOldX#(optPlayLim)
Dim pOldY#(optPlayLim)
Dim pOldZ#(optPlayLim)
Dim pA#(optPlayLim)
Dim pTA#(optPlayLim)
Dim pBodyXA#(optPlayLim)
Dim pBodyZA#(optPlayLim)
Dim pBodyTXA#(optPlayLim)
Dim pBodyTZA#(optPlayLim)
Dim pScanX#(optPlayLim,6)
Dim pScanZ#(optPlayLim,6)
;physics
Dim pSting(optPlayLim)
Dim pMultiSting(optPlayLim,optPlayLim)
Dim pTravel#(optPlayLim)
Dim pGravity#(optPlayLim)
Dim pWeight#(optPlayLim)
Dim pFlightA#(optPlayLim)
Dim pLaunchY#(optPlayLim)
Dim pGround#(optPlayLim)
Dim pFallA#(optPlayLim)
Dim pHurtA#(optPlayLim)
Dim pStagger#(optPlayLim)
Dim pHurtTim(optPlayLim)
Dim pSpeed#(optPlayLim)
Dim pClamberState(optPlayLim)
Dim pClamberTim(optPlayLim)
;status
Dim pHP(optPlayLim)
Dim pDT(optPlayLim)
Dim pStrength(optPlayLim)
Dim pAgility(optPlayLim)
Dim pInjured(optPlayLim,10) ;0=universal, 1=hand, 2=arm, 3=ribs, 4=legs, 5=head
Dim pImmunity(optPlayLim)
Dim pDazed(optPlayLim)
Dim pDizzyTim(optPlayLim)
Dim pBlindTim(optPlayLim)
Dim pHolding(optPlayLim)
Dim pHugging(optPlayLim)
;input
Dim pControl(optPlayLim)
Dim cUp(optPlayLim)
Dim cDown(optPlayLim)
Dim cLeft(optPlayLim)
Dim cRight(optPlayLim)
Dim cUpTim(optPlayLim)
Dim cDownTim(optPlayLim)
Dim cLeftTim(optPlayLim)
Dim cRightTim(optPlayLim)
Dim cAttack(optPlayLim)
Dim cAttackAgenda(optPlayLim)
Dim cRun(optPlayLim)
Dim cManipulate(optPlayLim)
Dim cPickUp(optPlayLim)
Dim cThrowAgenda(optPlayLim)
Dim cMeditate(optPlayLim)
Dim cOldMeditate(optPlayLim)
Dim cMeditateHold(optPlayLim)
Dim pMissileCharge#(optPlayLim)
;AI
Dim pAgenda(optPlayLim)
Dim pOldAgenda(optPlayLim)
Dim pTX#(optPlayLim)
Dim pTZ#(optPlayLim)
Dim pSubX#(optPlayLim)
Dim pSubZ#(optPlayLim)
Dim pActX#(optPlayLim)
Dim pActZ#(optPlayLim)
Dim pFollow(optPlayLim)
Dim pSatisfied(optPlayLim)
Dim pNowhere(optPlayLim)
Dim pHumanBlock(optPlayLim)
Dim pRelocate(optPlayLim)
Dim pRunTim(optPlayLim)
Dim pSitAgenda(optPlayLim)
Dim pReachAgenda(optPlayLim)
Dim pDrinkAgenda(optPlayLim)
;animation
Dim pSeq(optPlayLim,1100)
Dim pState(optPlayLim)
Dim pAnim(optPlayLim)
Dim pOldAnim(optPlayLim)
Dim pAnimTim(optPlayLim)
Dim pAnimSpeed#(optPlayLim)
Dim pStepTim#(optPlayLim)
Dim pReaction(optPlayLim)
Dim pHurtDelay(optPlayLim)
Dim pDelayAnim(optPlayLim)
Dim pPensiveTim(optPlayLim)
Dim pPromoStance(optPlayLim)
Dim pChangeTim(optPlayLim)
;meditation
Dim pPranaX(optPlayLim)
Dim pPranaY(optPlayLim)
Dim pChakra(optPlayLim)
Dim pNadi(optPlayLim)
Dim pPowerLocked(optPlayLim)
;eyes
Dim pEyes(optPlayLim)
Dim pOldEyes(optPlayLim)
Dim pSquint(optPlayLim) ;% of blink
Dim pSquintTarget(optPlayLim) ;% of blink
Dim pSquintRevert(optPlayLim) ;% of blink
Dim pSquintSpeed(optPlayLim)
Dim pBlinkTim(optPlayLim)
Dim pLookX#(optPlayLim)
Dim pLookY#(optPlayLim)
Dim pLookZ#(optPlayLim)
Dim pLookTX#(optPlayLim)
Dim pLookTY#(optPlayLim)
Dim pLookTZ#(optPlayLim)
;appearance
Dim pChar(optPlayLim)
Dim pMouth(optPlayLim)
Dim pSpeaking(optPlayLim)
Dim pShadow(optPlayLim)

;///////////////////////////////////////////////////////
;----------------------- LIMBS -------------------------
;///////////////////////////////////////////////////////
.Limbs
;status
Dim pLimb(optPlayLim,50)
Dim pLimbX#(optPlayLim,50)
Dim pLimbY#(optPlayLim,50)
Dim pLimbZ#(optPlayLim,50)
Dim pScar(optPlayLim,50)
Dim pOldScar(optPlayLim,50)
;heirarchy
Dim limbPrecede(50)
Dim limbSource(50)
;head
limbPrecede(2)=0 : limbSource(2)=1 ;left ear
limbPrecede(3)=0 : limbSource(3)=1 ;right ear
limbPrecede(45)=0 : limbSource(45)=1 ;left eye
limbPrecede(46)=0 : limbSource(46)=1 ;right eye
;left arm
limbPrecede(6)=7 : limbSource(6)=5 ;left bicep
limbPrecede(7)=8 : limbSource(7)=6 ;left arm
limbPrecede(8)=0 : limbSource(8)=7 ;left hand
limbPrecede(9)=10 : limbSource(9)=8 ;left thumb01
limbPrecede(10)=0 : limbSource(10)=9 ;left thumb02
limbPrecede(11)=12 : limbSource(11)=8 ;left finger01
limbPrecede(12)=0 : limbSource(12)=11 ;left finger02
limbPrecede(13)=14 : limbSource(13)=8 ;left finger03
limbPrecede(14)=0 : limbSource(14)=13 ;left finger04
limbPrecede(15)=16 : limbSource(15)=8 ;left finger05
limbPrecede(16)=0 : limbSource(16)=15 ;left finger06
limbPrecede(17)=18 : limbSource(17)=8 ;left finger07
limbPrecede(18)=0 : limbSource(18)=17 ;left finger08
;right arm
limbPrecede(19)=20 : limbSource(19)=5 ;right bicep
limbPrecede(20)=21 : limbSource(20)=19 ;right arm
limbPrecede(21)=0 : limbSource(21)=20 ;right hand
limbPrecede(22)=23 : limbSource(22)=21 ;right thumb01
limbPrecede(23)=0 : limbSource(23)=22 ;right thumb02
limbPrecede(24)=25 : limbSource(24)=21 ;right finger01
limbPrecede(25)=0 : limbSource(25)=24 ;right finger02
limbPrecede(26)=27 : limbSource(26)=21 ;right finger03
limbPrecede(27)=0 : limbSource(27)=26 ;right finger04
limbPrecede(28)=29 : limbSource(28)=21 ;right finger05
limbPrecede(29)=0 : limbSource(29)=28 ;right finger06
limbPrecede(30)=31 : limbSource(30)=21 ;right finger07
limbPrecede(31)=0 : limbSource(31)=30 ;right finger08
;legs
limbPrecede(39)=40 : limbSource(39)=36 ;left thigh
limbPrecede(40)=41 : limbSource(40)=39 ;left leg
limbPrecede(41)=0 : limbSource(41)=40 ;left foot
limbPrecede(42)=43 : limbSource(42)=36 ;right thigh
limbPrecede(43)=44 : limbSource(43)=42 ;right leg
limbPrecede(44)=0 : limbSource(44)=43 ;right foot

;///////////////////////////////////////////////////////
;--------------------- CHARACTERS ----------------------
;///////////////////////////////////////////////////////
.Characters
;editor
Global no_chars=optCharLim
Global no_models=4
Global no_hairstyles=45,no_hatstyles=5
Global showHairA$,showHairB$
Global editArea,editChar,editPoints
Global editModel,editExamine
Global editFoc,editScroll
Global advice$,adviceX,adviceY
Global warning$,warnX,warnY
Global page,no_pages
Dim pageList(5)
Dim editPointsY(10)
Dim editRoster(optCharLim)
;cast list
Global charStar=1,charBarrabas
Global charJesus=2,charBaptist=3,charFalseProphet=4
Global charMary=5,charPilate=6,charViolent=7,charLeper=8
Global charGuard=9,charPossessed=10,charSatan=11
Global charHandless=12,charCripple=13,charBlind=14
Global charCenturion=15,charMartha=16,charLazarus=17
Global charChild=21,charSamaritan=22,charJoseph=24
Global charProtege=200
Dim charDisciple(10)
For count=1 To 10
 charDisciple(count)=100+count
Next
;profile
Dim charName$(optCharLim)
Dim charHome(optCharLim)
Dim charRole(optCharLim) ;0=civilian, 1=guard
Dim charAge(optCharLim) ;<18=child
Dim charHeight(optCharLim) ;0=1ft, 12=2ft, 24=3ft, 36=4ft, 48=5ft, 60=6ft, 72=7ft, 84=8ft, 96=9ft
Dim charModel(optCharLim)
Dim charDemeanour(optCharLim)
Dim charStrength(optCharLim)
Dim charAgility(optCharLim)
;appearance
Dim charHatStyle(optCharLim)
Dim charUpperTurban(optCharLim)
Dim charLowerTurban(optCharLim)
Dim charHairStyle(optCharLim)
Dim charHair(optCharLim)
Dim charFace(optCharLim)
Dim charEyes(optCharLim)
Dim charUpperCostume(optCharLim)
Dim charLowerCostume(optCharLim)
Dim charUpperRobe(optCharLim)
Dim charLowerRobe(optCharLim)
Dim charTopless(optCharLim)
;location
Dim charPlayer(optCharLim)
Dim charLocation(optCharLim)
Dim charX#(optCharLim)
Dim charY#(optCharLim)
Dim charZ#(optCharLim)
Dim charA#(optCharLim)
Dim charAnim(optCharLim)
Dim charHolding(optCharLim)
Dim charCrucified(optCharLim)
;status
Dim charHealth(optCharLim)
Dim charShowHealth(optCharLim)
Dim charMind(optCharLim)
Dim charOldMind(optCharLim)
Dim charShowMind(optCharLim)
Dim charSoul(optCharLim)
Dim charShowSoul(optCharLim)
Dim charPower(optCharLim)
Dim charPowerTim(optCharLim)
Dim charOvershadow(optCharLim)
Dim charVisibility#(optCharLim)
Dim charHP(optCharLim)
Dim charInjured(optCharLim,5)
Dim charScar(optCharLim,50)
Dim charDizzyTim(optCharLim)
Dim charBlindTim(optCharLim)
Dim charRelationship(optCharLim,optCharLim)
Dim charAngerTim(optCharLim,optCharLim)
Dim charAttacker(optCharLim)
Dim charSpouse(optCharLim)
Dim charPregnant(optCharLim)
Dim charFather(optCharLim)
Dim charMother(optCharLim)
Dim charOffspring(optCharLim)
Dim charPromo(optCharLim)
Dim charPromoVariable(optCharLim)

;///////////////////////////////////////////////////////
;---------------------- ATTACKS ------------------------
;///////////////////////////////////////////////////////
.Attacks
;attack properties
Dim attackTransition(5)
Dim attackSpeed#(5)
Dim attackLength(5)
Dim attackTravel#(5)
Dim attackMomentum(5)
Dim attackActive(5)
Dim attackImpact(5)
Dim attackExpire(5)
Dim attackHeight#(5)
Dim attackRange#(5)
Dim attackPower(5)
;crush properties
Dim crushTransition(5)
Dim crushSpeed#(5)
Dim crushLength(5)
Dim crushTravel#(5)
Dim crushMomentum(5)
Dim crushImpactHigh(5)
Dim crushImpactLow(5)
Dim crushRange#(5)
Dim crushPower(5)
;punch
attackTransition(1)=15 : attackSpeed#(1)=3.6 : attackLength(1)=attackTransition(1)+65
attackTravel#(1)=0.5 : attackMomentum(1)=attackTransition(1)+45
attackActive(1)=attackTransition(1)+10 : attackImpact(1)=attackTransition(1)+15 : attackExpire(1)=attackTransition(1)+30
attackRange#(1)=19 : attackHeight#(1)=28 : attackPower(1)=25
;kick
attackTransition(2)=15 : attackSpeed#(2)=3.0 : attackLength(2)=attackTransition(2)+55
attackTravel#(2)=0.4 : attackMomentum(2)=attackTransition(2)+45
attackActive(2)=attackTransition(2)+8 : attackImpact(2)=attackTransition(2)+15 : attackExpire(2)=attackTransition(2)+30
attackRange#(2)=22 : attackHeight#(2)=15 : attackPower(2)=25
;big attack
attackTransition(3)=30 : attackSpeed#(3)=3.5 : attackLength(3)=attackTransition(3)+95
attackTravel#(3)=0.3 : attackMomentum(3)=attackTransition(3)+65
attackActive(3)=attackTransition(3)+12 : attackImpact(3)=attackTransition(3)+18 : attackExpire(3)=attackTransition(3)+35
attackRange#(3)=17 : attackHeight#(3)=26 : attackPower(3)=50
;running attack
attackTransition(4)=25 : attackSpeed#(4)=3.0 : attackLength(4)=attackTransition(4)+60
attackTravel#(4)=0.6 : attackMomentum(4)=attackTransition(4)+50
attackActive(4)=attackTransition(4)+10 : attackImpact(4)=attackTransition(4)+20 : attackExpire(4)=attackTransition(4)+40
attackRange#(4)=15 : attackHeight#(4)=26 : attackPower(4)=50
;stomp
crushTransition(1)=20 : crushSpeed#(1)=3.0 : crushLength(1)=crushTransition(1)+40
crushTravel#(1)=0.5 : crushMomentum(1)=crushTransition(1)+25
crushImpactHigh(1)=crushTransition(1) : crushImpactLow(1)=crushTransition(1)+5
crushRange#(1)=10 : crushPower(1)=25

;///////////////////////////////////////////////////////
;--------------------- WEAPONS -------------------------
;///////////////////////////////////////////////////////
.Weapons
;stock
Global weapStock=300,no_weaps,weapList=21
Global weapManifest ;(identify most recent manifestation)
Dim stockLocation(weapStock)
Dim stockHidden(weapStock)
Dim stockType(weapStock)
Dim stockX#(weapStock)
Dim stockY#(weapStock)
Dim stockZ#(weapStock)
Dim stockA#(weapStock)
Dim stockCarrier(weapStock)
Dim stockScar(weapStock)
;state
Dim weap(weapStock)
Dim weapID(weapStock)
Dim weapLocation(weapStock)
Dim weapHidden(weapStock)
Dim weapType(weapStock)
Dim weapCarrier(weapStock)
Dim weapThrower(weapStock)
Dim weapSting(weapStock,optPlayLim)
Dim weapScar(weapStock)
Dim weapOldScar(weapStock)
Dim weapAccess(weapStock)
;physics
Dim weapWall(weapStock)
Dim weapGround(weapStock)
Dim weapX#(weapStock)
Dim weapY#(weapStock)
Dim weapZ#(weapStock)
Dim weapOldX#(weapStock)
Dim weapOldY#(weapStock)
Dim weapOldZ#(weapStock)
Dim weapA#(weapStock)
Dim weapFlight#(weapStock)
Dim weapFlightA#(weapStock)
Dim weapGravity#(weapStock)
Dim weapBounce#(weapStock)
;type
Dim weapName$(weapList)
Dim weapFile$(weapList)
Dim weapSound(weapList)
Dim weapTex(weapList)
Dim weapSize#(weapList)
Dim weapWeight#(weapList)
Dim weapDamage(weapList)
Dim weapShine#(weapList)
Dim weapHold(weapList) ;0=fist, 1=swing, 2=stab, 3=cross
Dim weapPurpose(weapList) ;0=tool, 1=meat, 2=vegetarian food, 3=weapon, 4=currency, 5=beverage, 6=cross
;DATA
Function LoadWeaponData()
 weapName$(0)="Thing"
 ;cup of wine
 n=1 : weapName$(n)="Wine" : weapFile$(n)="Cup"
 weapSound(n)=sItem : weapTex(n)=0 : weapShine#(n)=0.5
 weapSize#(n)=4 : weapWeight#(n)=0.3
 weapHold(n)=0 : weapPurpose(n)=5 : weapDamage(n)=10
 ;apple
 n=2 : weapName$(n)="Apple" : weapFile$(n)="Apple"
 weapSound(n)=sMeat : weapTex(n)=0 : weapShine#(n)=0.5
 weapSize#(n)=4 : weapWeight#(n)=0.3
 weapHold(n)=0 : weapPurpose(n)=2 : weapDamage(n)=10
 ;banana
 n=3 : weapName$(n)="Banana" : weapFile$(n)="Banana"
 weapSound(n)=sMeat : weapTex(n)=0 : weapShine#(n)=0.1
 weapSize#(n)=5 : weapWeight#(n)=0.3
 weapHold(n)=0 : weapPurpose(n)=2 : weapDamage(n)=10
 ;bread
 n=4 : weapName$(n)="Bread" : weapFile$(n)="Bread"
 weapSound(n)=sThud : weapTex(n)=0 : weapShine#(n)=0
 weapSize#(n)=6 : weapWeight#(n)=0.275
 weapHold(n)=0 : weapPurpose(n)=2 : weapDamage(n)=10
 ;fish
 n=5 : weapName$(n)="Fish" : weapFile$(n)="Fish"
 weapSound(n)=sMeat : weapTex(n)=0 : weapShine#(n)=0.5
 weapSize#(n)=5 : weapWeight#(n)=0.3
 weapHold(n)=0 : weapPurpose(n)=1 : weapDamage(n)=10
 ;meat
 n=6 : weapName$(n)="Meat" : weapFile$(n)="Meat"
 weapSound(n)=sMeat : weapTex(n)=0 : weapShine#(n)=0.1
 weapSize#(n)=6 : weapWeight#(n)=0.3
 weapHold(n)=0 : weapPurpose(n)=1 : weapDamage(n)=10
 ;bone
 n=7 : weapName$(n)="Bone" : weapFile$(n)="Bone"
 weapSound(n)=sBone : weapTex(n)=0 : weapShine#(n)=0.1
 weapSize#(n)=7 : weapWeight#(n)=0.3
 weapHold(n)=1 : weapPurpose(n)=0 : weapDamage(n)=20
 ;rock
 n=8 : weapName$(n)="Rock" : weapFile$(n)="Rock"
 weapSound(n)=sRock : weapTex(n)=0 : weapShine#(n)=0
 weapSize#(n)=4 : weapWeight#(n)=0.4
 weapHold(n)=0 : weapPurpose(n)=0 : weapDamage(n)=20
 ;brick
 n=9 : weapName$(n)="Brick" : weapFile$(n)="Brick"
 weapSound(n)=sRock : weapTex(n)=0 : weapShine#(n)=0
 weapSize#(n)=5 : weapWeight#(n)=0.4
 weapHold(n)=0 : weapPurpose(n)=0 : weapDamage(n)=20
 ;nail
 n=10 : weapName$(n)="Nail" : weapFile$(n)="Nail"
 weapSound(n)=sBlade : weapTex(n)=0 : weapShine#(n)=1.0
 weapSize#(n)=4 : weapWeight#(n)=0.25
 weapHold(n)=2 : weapPurpose(n)=0 : weapDamage(n)=20
 ;hammer
 n=11 : weapName$(n)="Hammer" : weapFile$(n)="Hammer"
 weapSound(n)=sHammer : weapTex(n)=0 : weapShine#(n)=0.25
 weapSize#(n)=6 : weapWeight#(n)=0.4
 weapHold(n)=1 : weapPurpose(n)=0 : weapDamage(n)=30 
 ;whip
 n=12 : weapName$(n)="Whip" : weapFile$(n)="Whip"
 weapSound(n)=sWhip : weapTex(n)=0 : weapShine#(n)=0.1
 weapSize#(n)=12 : weapWeight#(n)=0.275
 weapHold(n)=1 : weapPurpose(n)=0 : weapDamage(n)=20
 ;staff
 n=13 : weapName$(n)="Staff" : weapFile$(n)="Staff"
 weapSound(n)=sCane : weapTex(n)=0 : weapShine#(n)=0
 weapSize#(n)=9 : weapWeight#(n)=0.3
 weapHold(n)=1 : weapPurpose(n)=0 : weapDamage(n)=20
 ;wooden plank
 n=14 : weapName$(n)="Plank" : weapFile$(n)="Plank"
 weapSound(n)=sWood : weapTex(n)=0 : weapShine#(n)=0
 weapSize#(n)=10 : weapWeight#(n)=0.3
 weapHold(n)=1 : weapPurpose(n)=0 : weapDamage(n)=20
 ;wooden club
 n=15 : weapName$(n)="Club" : weapFile$(n)="Club"
 weapSound(n)=sWood : weapTex(n)=0 : weapShine#(n)=0
 weapSize#(n)=9 : weapWeight#(n)=0.3
 weapHold(n)=1 : weapPurpose(n)=0 : weapDamage(n)=20
 ;metal pipe
 n=16 : weapName$(n)="Pipe" : weapFile$(n)="Pipe"
 weapSound(n)=sMetal : weapTex(n)=0 : weapShine#(n)=1.0
 weapSize#(n)=11 : weapWeight#(n)=0.3
 weapHold(n)=1 : weapPurpose(n)=0 : weapDamage(n)=30
 ;spear
 n=17 : weapName$(n)="Spear" : weapFile$(n)="Spear"
 weapSound(n)=sCane : weapTex(n)=0 : weapShine#(n)=0.5
 weapSize#(n)=10 : weapWeight#(n)=0.25
 weapHold(n)=2 : weapPurpose(n)=3 : weapDamage(n)=40
 ;dagger
 n=18 : weapName$(n)="Dagger" : weapFile$(n)="Dagger"
 weapSound(n)=sBlade : weapTex(n)=0 : weapShine#(n)=1.0
 weapSize#(n)=6 : weapWeight#(n)=0.3
 weapHold(n)=2 : weapPurpose(n)=3 : weapDamage(n)=30
 ;sword
 n=19 : weapName$(n)="Sword" : weapFile$(n)="Sword"
 weapSound(n)=sBlade : weapTex(n)=0 : weapShine#(n)=1.0
 weapSize#(n)=12 : weapWeight#(n)=0.4
 weapHold(n)=1 : weapPurpose(n)=3 : weapDamage(n)=50
 ;bag of money
 n=20 : weapName$(n)="Money" : weapFile$(n)="Bag"
 weapSound(n)=sBag : weapTex(n)=0 : weapShine#(n)=0
 weapSize#(n)=5 : weapWeight#(n)=0.4
 weapHold(n)=0 : weapPurpose(n)=4 : weapDamage(n)=20
 ;crucifix
 n=21 : weapName$(n)="Crucifix" : weapFile$(n)="Crucifix"
 weapSound(n)=sWood : weapTex(n)=0 : weapShine#(n)=0
 weapSize#(n)=15 : weapWeight#(n)=0.6
 weapHold(n)=3 : weapPurpose(n)=6 : weapDamage(n)=50
End Function

;///////////////////////////////////////////////////////
;----------------------- WORLD -------------------------
;///////////////////////////////////////////////////////
.World
;world
Global wTerrain,wSky,wArchitecture
Global wWater,wWaterFlow#,wWaterLevel#=0
;camera 
Global camListener,dummy
Global cam,camPivot
Global camType,camOldType
Global camTim,camOverride
Global camFoc,camOldFoc
Global camX#,camY#,camZ#
Global camTX#,camTY#,camTZ#
Global camOldX#,camOldY#,camOldZ#
Global camPivX#,camPivY#,camPivZ#
Global camPivTX#,camPivTY#,camPivTZ#
Global camA#,camTA#
Global camAccel,camPivAccel
Global camMouseX#,camMouseY#
;smooth co-ordination
Global speedX#,speedY#,speedZ#
Global centreX#,centreY#,centreZ#
;lighting
Global light,lightPivot
Global ambR#=100,ambG#=100,ambB#=100
Global lightR#=100,lightG#=100,lightB#=100
Global atmosR#=100,atmosG#=100,atmosB#=100
Global skyR#=255,skyG#=255,skyB#=255
Global ambTR#,ambTG#,ambTB#
Global lightTR#,lightTG#,lightTB#
Global atmosTR#,atmosTG#,atmosTB#
Global skyTR#,skyTG#,skyTB#
Global atmosChangeTim

;///////////////////////////////////////////////////////
;----------------------- AREAS -------------------------
;///////////////////////////////////////////////////////
.Areas
;area properties
Dim areaName$(32)
Dim areaInhabitable(32) ;0=never, 1=rarely, 2=often
Dim areaBackground(32) ;1=sky, 2=woods, 3=hills, 4=mountains
Dim areaPlant(32) ;0=default location, 1=plant into terrain
Dim areaSpawnX1#(32),areaSpawnX2#(32)
Dim areaSpawnZ1#(32),areaSpawnZ2#(32)
Dim areaSpawnY#(32)
Dim areaExitX1#(32,4),areaExitX2#(32,4)
Dim areaExitZ1#(32,4),areaExitZ2#(32,4)
Dim areaDestination(32,4)
Dim areaArriveX#(32,4),areaArriveZ#(32,4)
Dim areaArriveY#(32,4),areaArriveA#(32,4)
Dim areaCamX1#(32),areaCamX2#(32)
Dim areaCamZ1#(32),areaCamZ2#(32)
Dim areaWarrant(32) ;1=rebellion, 2=theft, 3=assault, 4=witchcraft, 5=murder
;default properties
For area=1 To 32
 areaInhabitable(area)=0
 areaBackground(area)=3
 areaPlant(area)=1
 areaSpawnX1#(area)=-250 : areaSpawnX2#(area)=250
 areaSpawnZ1#(area)=-250 : areaSpawnZ2#(area)=250
 areaSpawnY#(area)=100
 areaCamX1#(area)=-400 : areaCamX2#(area)=400
 areaCamZ1#(area)=-400 : areaCamZ2#(area)=400
Next
;XX. SEAS
areaName$(0)="Israel"
areaName$(1)="Great Sea" : areaName$(5)="Great Sea"
areaName$(12)="Sea Of Galilee" : areaName$(32)="Dead Sea"
;2. SIDON
area=2 : areaName$(area)="Sidon" : areaInhabitable(area)=2
areaBackground(area)=1 : areaPlant(area)=1
areaSpawnX1#(area)=-200 : areaSpawnX2#(area)=200
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=250
areaSpawnY#(area)=100
;east route
areaExitX1#(area,2)=300 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-15 : areaExitZ2#(area,2)=65
areaDestination(area,2)=area+1
areaArriveX#(area,2)=200 : areaArriveZ#(area,2)=25
areaArriveY#(area,2)=60 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-100 : areaExitX2#(area,3)=100
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-400
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-350
areaArriveY#(area,3)=60 : areaArriveA#(area,3)=0
;camera limitations
areaCamX1#(area)=-400 : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=300
;3. MOUNT HERMON
area=3 : areaName$(area)="Mount Hermon" : areaInhabitable(area)=2
areaBackground(area)=4 : areaPlant(area)=1
areaSpawnX1#(area)=-200 : areaSpawnX2#(area)=200
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=250
areaSpawnY#(area)=100
;east route
areaExitX1#(area,2)=400 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=0 : areaExitZ2#(area,2)=300
areaDestination(area,2)=area+1
areaArriveX#(area,2)=344 : areaArriveZ#(area,2)=-20
areaArriveY#(area,2)=165 : areaArriveA#(area,2)=135
;south route
areaExitX1#(area,3)=-100 : areaExitX2#(area,3)=100
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-400
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-350
areaArriveY#(area,3)=60 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-300
areaExitZ1#(area,4)=-70 : areaExitZ2#(area,4)=10
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-200 : areaArriveZ#(area,4)=-32
areaArriveY#(area,4)=60 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=300
;4. CAESAREA PHILIPPI
area=4 : areaName$(area)="Caesarea Philippi" : areaInhabitable(area)=1
areaBackground(area)=4 : areaPlant(area)=0
areaSpawnX1#(area)=-350 : areaSpawnX2#(area)=350
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=350
areaSpawnY#(area)=225
;south route
areaExitX1#(area,3)=-100 : areaExitX2#(area,3)=100
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-415
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-360
areaArriveY#(area,3)=75 : areaArriveA#(area,3)=315
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-415
areaExitZ1#(area,4)=-100 : areaExitZ2#(area,4)=100
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-365 : areaArriveZ#(area,4)=0
areaArriveY#(area,4)=75 : areaArriveA#(area,4)=225
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=400
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=400
;6. CHORAZIN
area=6 : areaName$(area)="Chorazin" : areaInhabitable(area)=2
areaBackground(area)=1 : areaPlant(area)=1
areaSpawnX1#(area)=-300 : areaSpawnX2#(area)=350
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=350
areaSpawnY#(area)=75
;north route
areaExitX1#(area,1)=75 : areaExitX2#(area,1)=275
areaExitZ1#(area,1)=400 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=175 : areaArriveZ#(area,1)=350
areaArriveY#(area,1)=75 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=400 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-50 : areaExitZ2#(area,2)=50
areaDestination(area,2)=area+1
areaArriveX#(area,2)=300 : areaArriveZ#(area,2)=0
areaArriveY#(area,2)=75 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-50 : areaExitX2#(area,3)=50
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-400
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-350
areaArriveY#(area,3)=75 : areaArriveA#(area,3)=0
;camera limitations
areaCamX1#(area)=-400 : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;7. CAPERNAUM
area=7 : areaName$(area)="Capernaum" : areaInhabitable(area)=2
areaBackground(area)=3 : areaPlant(area)=1
areaSpawnX1#(area)=-350 : areaSpawnX2#(area)=350
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=350
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=-100 : areaExitX2#(area,1)=100
areaExitZ1#(area,1)=350 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=0 : areaArriveZ#(area,1)=300
areaArriveY#(area,1)=70 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=400 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-100 : areaExitZ2#(area,2)=100
areaDestination(area,2)=area+1
areaArriveX#(area,2)=350 : areaArriveZ#(area,2)=0
areaArriveY#(area,2)=70 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-100 : areaExitX2#(area,3)=100
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-350
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-300
areaArriveY#(area,3)=70 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-400
areaExitZ1#(area,4)=-100 : areaExitZ2#(area,4)=100
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-350 : areaArriveZ#(area,4)=0
areaArriveY#(area,4)=25 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;8. BETHSAIDA
area=8 : areaName$(area)="Bethsaida" : areaInhabitable(area)=2
areaBackground(area)=4 : areaPlant(area)=1
areaSpawnX1#(area)=-350 : areaSpawnX2#(area)=300
areaSpawnZ1#(area)=-200 : areaSpawnZ2#(area)=200
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=0 : areaExitX2#(area,1)=300
areaExitZ1#(area,1)=380 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=-25 : areaArriveZ#(area,1)=325
areaArriveY#(area,1)=165 : areaArriveA#(area,1)=135
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-400
areaExitZ1#(area,4)=-45 : areaExitZ2#(area,4)=45
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-330 : areaArriveZ#(area,4)=0
areaArriveY#(area,4)=70 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=300
areaCamZ1#(area)=-400 : areaCamZ2#(area)=200
;9. PTOLEMAIS
area=9 : areaName$(area)="Ptolemais" : areaInhabitable(area)=2
areaBackground(area)=1 : areaPlant(area)=1
areaSpawnX1#(area)=-300 : areaSpawnX2#(area)=350
areaSpawnZ1#(area)=-300 : areaSpawnZ2#(area)=300
areaSpawnY#(area)=75
;east route
areaExitX1#(area,2)=400 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-50 : areaExitZ2#(area,2)=50
areaDestination(area,2)=area+1
areaArriveX#(area,2)=350 : areaArriveZ#(area,2)=0
areaArriveY#(area,2)=75 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-5 : areaExitX2#(area,3)=195
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-400
areaDestination(area,3)=area+4
areaArriveX#(area,3)=95 : areaArriveZ#(area,3)=-340
areaArriveY#(area,3)=60 : areaArriveA#(area,3)=0
;camera limitations
areaCamX1#(area)=-400 : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=400
;10. CANA
area=10 : areaName$(area)="Cana" : areaInhabitable(area)=2
areaBackground(area)=2 : areaPlant(area)=0
areaSpawnX1#(area)=-175 : areaSpawnX2#(area)=175
areaSpawnZ1#(area)=-175 : areaSpawnZ2#(area)=175
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=-100 : areaExitX2#(area,1)=100
areaExitZ1#(area,1)=400 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=0 : areaArriveZ#(area,1)=350
areaArriveY#(area,1)=30 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=400 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-100 : areaExitZ2#(area,2)=100
areaDestination(area,2)=area+1
areaArriveX#(area,2)=350 : areaArriveZ#(area,2)=0
areaArriveY#(area,2)=30 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-50 : areaExitX2#(area,3)=50
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-425
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-350
areaArriveY#(area,3)=30 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-400
areaExitZ1#(area,4)=-100 : areaExitZ2#(area,4)=100
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-350 : areaArriveZ#(area,4)=0
areaArriveY#(area,4)=30 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;11. GALILEE
area=11 : areaName$(area)="Galilee" : areaInhabitable(area)=2
areaBackground(area)=1 : areaPlant(area)=1
areaSpawnX1#(area)=-350 : areaSpawnX2#(area)=0
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=350
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=-240 : areaExitX2#(area,1)=-40
areaExitZ1#(area,1)=400 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=-140 : areaArriveZ#(area,1)=350
areaArriveY#(area,1)=50 : areaArriveA#(area,1)=180
;south route
areaExitX1#(area,3)=-260 : areaExitX2#(area,3)=-60
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-400
areaDestination(area,3)=area+4
areaArriveX#(area,3)=-160 : areaArriveZ#(area,3)=-350
areaArriveY#(area,3)=45 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-400
areaExitZ1#(area,4)=-100 : areaExitZ2#(area,4)=100
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-360 : areaArriveZ#(area,4)=0
areaArriveY#(area,4)=70 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=400
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;13. MOUNT CARMEL
area=13 : areaName$(area)="Mount Carmel" : areaInhabitable(area)=2
areaBackground(area)=4 : areaPlant(area)=1
areaSpawnX1#(area)=-300 : areaSpawnX2#(area)=340
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=350
areaSpawnY#(area)=75
;north route
areaExitX1#(area,1)=35 : areaExitX2#(area,1)=235
areaExitZ1#(area,1)=400 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=135 : areaArriveZ#(area,1)=350
areaArriveY#(area,1)=75 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=370 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-50 : areaExitZ2#(area,2)=50
areaDestination(area,2)=area+1
areaArriveX#(area,2)=330 : areaArriveZ#(area,2)=0
areaArriveY#(area,2)=75 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-5 : areaExitX2#(area,3)=195
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-400
areaDestination(area,3)=area+4
areaArriveX#(area,3)=95 : areaArriveZ#(area,3)=-340
areaArriveY#(area,3)=50 : areaArriveA#(area,3)=0
;camera limitations
areaCamX1#(area)=-400 : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;14. NAZARETH
area=14 : areaName$(area)="Nazareth" : areaInhabitable(area)=2
areaBackground(area)=4 : areaPlant(area)=1
areaSpawnX1#(area)=-300 : areaSpawnX2#(area)=300
areaSpawnZ1#(area)=-300 : areaSpawnZ2#(area)=300
areaSpawnY#(area)=75
;north route
areaExitX1#(area,1)=-50 : areaExitX2#(area,1)=50
areaExitZ1#(area,1)=350 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=0 : areaArriveZ#(area,1)=285
areaArriveY#(area,1)=50 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=350 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-50 : areaExitZ2#(area,2)=50
areaDestination(area,2)=area+1
areaArriveX#(area,2)=285 : areaArriveZ#(area,2)=0
areaArriveY#(area,2)=50 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-50 : areaExitX2#(area,3)=50
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-350
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-285
areaArriveY#(area,3)=50 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-350
areaExitZ1#(area,4)=-50 : areaExitZ2#(area,4)=50
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-285 : areaArriveZ#(area,4)=0
areaArriveY#(area,4)=50 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;15. TIBERIAS
area=15 : areaName$(area)="Tiberias" : areaInhabitable(area)=2
areaBackground(area)=3 : areaPlant(area)=1
areaSpawnX1#(area)=-350 : areaSpawnX2#(area)=350
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=350
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=-100 : areaExitX2#(area,1)=100
areaExitZ1#(area,1)=400 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=0 : areaArriveZ#(area,1)=350
areaArriveY#(area,1)=60 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=400 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-100 : areaExitZ2#(area,2)=100
areaDestination(area,2)=area+1
areaArriveX#(area,2)=350 : areaArriveZ#(area,2)=0
areaArriveY#(area,2)=60 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-100 : areaExitX2#(area,3)=100
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-400
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-350
areaArriveY#(area,3)=60 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-380
areaExitZ1#(area,4)=-50 : areaExitZ2#(area,4)=50
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-340 : areaArriveZ#(area,4)=0
areaArriveY#(area,4)=70 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;16. GADARA
area=16 : areaName$(area)="Gadara" : areaInhabitable(area)=2
areaBackground(area)=4 : areaPlant(area)=1
areaSpawnX1#(area)=-350 : areaSpawnX2#(area)=350
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=300
areaSpawnY#(area)=100
;south route
areaExitX1#(area,3)=-100 : areaExitX2#(area,3)=100
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-400
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-350
areaArriveY#(area,3)=60 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-400
areaExitZ1#(area,4)=15 : areaExitZ2#(area,4)=215
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-350 : areaArriveZ#(area,4)=115
areaArriveY#(area,4)=60 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=400
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=400
;17. SHARON
area=17 : areaName$(area)="Sharon" : areaInhabitable(area)=2
areaBackground(area)=4 : areaPlant(area)=1
areaSpawnX1#(area)=-300 : areaSpawnX2#(area)=350
areaSpawnZ1#(area)=-300 : areaSpawnZ2#(area)=350
areaSpawnY#(area)=75
;north route
areaExitX1#(area,1)=75 : areaExitX2#(area,1)=275
areaExitZ1#(area,1)=400 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=175 : areaArriveZ#(area,1)=350
areaArriveY#(area,1)=75 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=400 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-100 : areaExitZ2#(area,2)=100
areaDestination(area,2)=area+1
areaArriveX#(area,2)=350 : areaArriveZ#(area,2)=0
areaArriveY#(area,2)=75 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=10 : areaExitX2#(area,3)=110
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-350
areaDestination(area,3)=area+4
areaArriveX#(area,3)=60 : areaArriveZ#(area,3)=-300
areaArriveY#(area,3)=70 : areaArriveA#(area,3)=0
;camera limitations
areaCamX1#(area)=-400 : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;18. SYCHAR
area=18 : areaName$(area)="Sychar" : areaInhabitable(area)=2
areaBackground(area)=2 : areaPlant(area)=1
areaSpawnX1#(area)=-350 : areaSpawnX2#(area)=350
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=350
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=-50 : areaExitX2#(area,1)=50
areaExitZ1#(area,1)=380 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=0 : areaArriveZ#(area,1)=340
areaArriveY#(area,1)=70 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=400 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-100 : areaExitZ2#(area,2)=100
areaDestination(area,2)=area+1
areaArriveX#(area,2)=350 : areaArriveZ#(area,2)=0
areaArriveY#(area,2)=45 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-100 : areaExitX2#(area,3)=100
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-400
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-350
areaArriveY#(area,3)=35 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-400
areaExitZ1#(area,4)=-100 : areaExitZ2#(area,4)=100
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-350 : areaArriveZ#(area,4)=0
areaArriveY#(area,4)=70 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;19. RIVER JORDAN
area=19 : areaName$(area)="River Jordan" : areaInhabitable(area)=2
areaBackground(area)=3 : areaPlant(area)=1
areaSpawnX1#(area)=-350 : areaSpawnX2#(area)=350
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=350
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=-330 : areaExitX2#(area,1)=-130
areaExitZ1#(area,1)=350 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=-230 : areaArriveZ#(area,1)=300
areaArriveY#(area,1)=65 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=400 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-75 : areaExitZ2#(area,2)=125
areaDestination(area,2)=area+1
areaArriveX#(area,2)=325 : areaArriveZ#(area,2)=25
areaArriveY#(area,2)=60 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-330 : areaExitX2#(area,3)=-130
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-350
areaDestination(area,3)=area+4
areaArriveX#(area,3)=-230 : areaArriveZ#(area,3)=-300
areaArriveY#(area,3)=80 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-350
areaExitZ1#(area,4)=-100 : areaExitZ2#(area,4)=100
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-300 : areaArriveZ#(area,4)=0
areaArriveY#(area,4)=50 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;20. DESERT
area=20 : areaName$(area)="Desert" : areaInhabitable(area)=1
areaBackground(area)=4 : areaPlant(area)=1
areaSpawnX1#(area)=-350 : areaSpawnX2#(area)=200
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=350
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=-100 : areaExitX2#(area,1)=100
areaExitZ1#(area,1)=350 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=0 : areaArriveZ#(area,1)=275
areaArriveY#(area,1)=75 : areaArriveA#(area,1)=180
;south route
areaExitX1#(area,3)=-100 : areaExitX2#(area,3)=100
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-350
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-275
areaArriveY#(area,3)=75 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-350
areaExitZ1#(area,4)=-100 : areaExitZ2#(area,4)=100
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-275 : areaArriveZ#(area,4)=0
areaArriveY#(area,4)=45 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=300
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;21. ARIMATHEA
area=21 : areaName$(area)="Arimathea" : areaInhabitable(area)=2
areaBackground(area)=1 : areaPlant(area)=0
areaSpawnX1#(area)=-130 : areaSpawnX2#(area)=300
areaSpawnZ1#(area)=-210 : areaSpawnZ2#(area)=210
areaSpawnY#(area)=150
;north route
areaExitX1#(area,1)=50 : areaExitX2#(area,1)=120
areaExitZ1#(area,1)=255 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=85 : areaArriveZ#(area,1)=210
areaArriveY#(area,1)=100 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=340 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-120 : areaExitZ2#(area,2)=-45
areaDestination(area,2)=area+1
areaArriveX#(area,2)=295 : areaArriveZ#(area,2)=-80
areaArriveY#(area,2)=60 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=50 : areaExitX2#(area,3)=120
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-250
areaDestination(area,3)=area+4
areaArriveX#(area,3)=85 : areaArriveZ#(area,3)=-210
areaArriveY#(area,3)=60 : areaArriveA#(area,3)=0
;camera limitations
areaCamX1#(area)=-130 : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;22. MOUNT OF OLIVES
area=22 : areaName$(area)="Mount Of Olives" : areaInhabitable(area)=2
areaBackground(area)=3 : areaPlant(area)=1
areaSpawnX1#(area)=-250 : areaSpawnX2#(area)=250
areaSpawnZ1#(area)=-250 : areaSpawnZ2#(area)=250
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=-210 : areaExitX2#(area,1)=-10
areaExitZ1#(area,1)=400 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=-110 : areaArriveZ#(area,1)=350
areaArriveY#(area,1)=75 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=400 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-100 : areaExitZ2#(area,2)=100
areaDestination(area,2)=area+1
areaArriveX#(area,2)=350 : areaArriveZ#(area,2)=0
areaArriveY#(area,2)=80 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-50 : areaExitX2#(area,3)=50
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-360
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-320
areaArriveY#(area,3)=60 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-425
areaExitZ1#(area,4)=-105 : areaExitZ2#(area,4)=75
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-390 : areaArriveZ#(area,4)=-16
areaArriveY#(area,4)=60 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=205
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=245
;23. GETHSEMANE
area=23 : areaName$(area)="Gethsemane" : areaInhabitable(area)=2
areaBackground(area)=2 : areaPlant(area)=1
areaSpawnX1#(area)=-350 : areaSpawnX2#(area)=350
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=350
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=-180 : areaExitX2#(area,1)=20
areaExitZ1#(area,1)=400 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=-80 : areaArriveZ#(area,1)=350
areaArriveY#(area,1)=45 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=425 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-25 : areaExitZ2#(area,2)=175
areaDestination(area,2)=area+1
areaArriveX#(area,2)=390 : areaArriveZ#(area,2)=75
areaArriveY#(area,2)=20 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-90 : areaExitX2#(area,3)=110
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-400
areaDestination(area,3)=area+4
areaArriveX#(area,3)=10 : areaArriveZ#(area,3)=-325
areaArriveY#(area,3)=93 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-400
areaExitZ1#(area,4)=-100 : areaExitZ2#(area,4)=100
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-320 : areaArriveZ#(area,4)=1
areaArriveY#(area,4)=88 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;24. JERICHO
area=24 : areaName$(area)="Jericho" : areaInhabitable(area)=2
areaBackground(area)=4 : areaPlant(area)=1
areaSpawnX1#(area)=-350 : areaSpawnX2#(area)=300
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=350
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=-100 : areaExitX2#(area,1)=100
areaExitZ1#(area,1)=375 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=0 : areaArriveZ#(area,1)=325
areaArriveY#(area,1)=65 : areaArriveA#(area,1)=180
;south route
areaExitX1#(area,3)=-100 : areaExitX2#(area,3)=100
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-375
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-325
areaArriveY#(area,3)=65 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-375
areaExitZ1#(area,4)=-100 : areaExitZ2#(area,4)=100
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-325 : areaArriveZ#(area,4)=0
areaArriveY#(area,4)=60 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=300
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;25. EMMAUS
area=25 : areaName$(area)="Emmaus" : areaInhabitable(area)=2
areaBackground(area)=1 : areaPlant(area)=1
areaSpawnX1#(area)=-350 : areaSpawnX2#(area)=250
areaSpawnZ1#(area)=-350 : areaSpawnZ2#(area)=250
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=-79 : areaExitX2#(area,1)=121
areaExitZ1#(area,1)=450 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=26 : areaArriveZ#(area,1)=385
areaArriveY#(area,1)=28 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=360 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-50 : areaExitZ2#(area,2)=50
areaDestination(area,2)=area+1
areaArriveX#(area,2)=300 : areaArriveZ#(area,2)=0
areaArriveY#(area,2)=30 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-73 : areaExitX2#(area,3)=127
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-400
areaDestination(area,3)=area+4
areaArriveX#(area,3)=-35 : areaArriveZ#(area,3)=-325
areaArriveY#(area,3)=70 : areaArriveA#(area,3)=0
;camera limitations
areaCamX1#(area)=-400 : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;26. JERUSALEM
area=26 : areaName$(area)="Jerusalem" : areaInhabitable(area)=2
areaBackground(area)=3 : areaPlant(area)=0
areaSpawnX1#(area)=-300 : areaSpawnX2#(area)=300
areaSpawnZ1#(area)=-300 : areaSpawnZ2#(area)=300
areaSpawnY#(area)=50
;north route
areaExitX1#(area,1)=-50 : areaExitX2#(area,1)=50
areaExitZ1#(area,1)=350 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=0 : areaArriveZ#(area,1)=300
areaArriveY#(area,1)=15 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=340 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-35 : areaExitZ2#(area,2)=65
areaDestination(area,2)=area+1
areaArriveX#(area,2)=290 : areaArriveZ#(area,2)=10
areaArriveY#(area,2)=15 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-50 : areaExitX2#(area,3)=50
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-325
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-290
areaArriveY#(area,3)=15 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-340
areaExitZ1#(area,4)=-35 : areaExitZ2#(area,4)=65
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-290 : areaArriveZ#(area,4)=10
areaArriveY#(area,4)=15 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;27. BETHANY
area=27 : areaName$(area)="Bethany" : areaInhabitable(area)=2
areaBackground(area)=4 : areaPlant(area)=1
areaSpawnX1#(area)=-250 : areaSpawnX2#(area)=250
areaSpawnZ1#(area)=-250 : areaSpawnZ2#(area)=250
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=-100 : areaExitX2#(area,1)=100
areaExitZ1#(area,1)=400 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=0 : areaArriveZ#(area,1)=350
areaArriveY#(area,1)=75 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=400 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-35 : areaExitZ2#(area,2)=35
areaDestination(area,2)=area+1
areaArriveX#(area,2)=350 : areaArriveZ#(area,2)=5
areaArriveY#(area,2)=85 : areaArriveA#(area,2)=90
;south route
areaExitX1#(area,3)=-100 : areaExitX2#(area,3)=100
areaExitZ1#(area,3)=-600 : areaExitZ2#(area,3)=-400
areaDestination(area,3)=area+4
areaArriveX#(area,3)=0 : areaArriveZ#(area,3)=-350
areaArriveY#(area,3)=90 : areaArriveA#(area,3)=0
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-350
areaExitZ1#(area,4)=-50 : areaExitZ2#(area,4)=50
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-290 : areaArriveZ#(area,4)=0
areaArriveY#(area,4)=60 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=areaArriveZ#(area,3) : areaCamZ2#(area)=areaArriveZ#(area,1)
;28. QUMRAN
area=28 : areaName$(area)="Qumran" : areaInhabitable(area)=2
areaBackground(area)=4 : areaPlant(area)=1
areaSpawnX1#(area)=-200 : areaSpawnX2#(area)=250
areaSpawnZ1#(area)=-300 : areaSpawnZ2#(area)=350
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=-100 : areaExitX2#(area,1)=100
areaExitZ1#(area,1)=400 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=0 : areaArriveZ#(area,1)=350
areaArriveY#(area,1)=75 : areaArriveA#(area,1)=180
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-300
areaExitZ1#(area,4)=-70 : areaExitZ2#(area,4)=10
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-200 : areaArriveZ#(area,4)=-32
areaArriveY#(area,4)=60 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=250
areaCamZ1#(area)=-300 : areaCamZ2#(area)=areaArriveZ#(area,1)
;29. GEHENNA
area=29 : areaName$(area)="Gehenna" : areaInhabitable(area)=2
areaBackground(area)=4 : areaPlant(area)=1
areaSpawnX1#(area)=-190 : areaSpawnX2#(area)=350
areaSpawnZ1#(area)=-230 : areaSpawnZ2#(area)=350
areaSpawnY#(area)=100
;north route
areaExitX1#(area,1)=-15 : areaExitX2#(area,1)=185
areaExitZ1#(area,1)=400 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=85 : areaArriveZ#(area,1)=320
areaArriveY#(area,1)=40 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=400 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-80 : areaExitZ2#(area,2)=120
areaDestination(area,2)=area+1
areaArriveX#(area,2)=340 : areaArriveZ#(area,2)=20
areaArriveY#(area,2)=55 : areaArriveA#(area,2)=90
;camera limitations
areaCamX1#(area)=-205 : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=-245 : areaCamZ2#(area)=areaArriveZ#(area,1)
;30. CALVARY
area=30 : areaName$(area)="Calvary" : areaInhabitable(area)=2
areaBackground(area)=4 : areaPlant(area)=1
areaSpawnX1#(area)=-350 : areaSpawnX2#(area)=350
areaSpawnZ1#(area)=-300 : areaSpawnZ2#(area)=250
areaSpawnY#(area)=70
;north route
areaExitX1#(area,1)=-50 : areaExitX2#(area,1)=50
areaExitZ1#(area,1)=370 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=0 : areaArriveZ#(area,1)=240
areaArriveY#(area,1)=15 : areaArriveA#(area,1)=180
;east route
areaExitX1#(area,2)=400 : areaExitX2#(area,2)=600
areaExitZ1#(area,2)=-100 : areaExitZ2#(area,2)=100
areaDestination(area,2)=area+1
areaArriveX#(area,2)=350 : areaArriveZ#(area,2)=0
areaArriveY#(area,2)=15 : areaArriveA#(area,2)=90
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-400
areaExitZ1#(area,4)=-100 : areaExitZ2#(area,4)=100
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-350 : areaArriveZ#(area,4)=0
areaArriveY#(area,4)=15 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=areaArriveX#(area,2)
areaCamZ1#(area)=-400 : areaCamZ2#(area)=areaArriveZ#(area,1)
;31. BETHLEHEM
area=31 : areaName$(area)="Bethlehem" : areaInhabitable(area)=2
areaBackground(area)=1 : areaPlant(area)=1
areaSpawnX1#(area)=-350 : areaSpawnX2#(area)=300
areaSpawnZ1#(area)=-200 : areaSpawnZ2#(area)=200
areaSpawnY#(area)=90
;north route
areaExitX1#(area,1)=-100 : areaExitX2#(area,1)=100
areaExitZ1#(area,1)=375 : areaExitZ2#(area,1)=600
areaDestination(area,1)=area-4
areaArriveX#(area,1)=0 : areaArriveZ#(area,1)=325
areaArriveY#(area,1)=70 : areaArriveA#(area,1)=180
;west route
areaExitX1#(area,4)=-600 : areaExitX2#(area,4)=-400
areaExitZ1#(area,4)=-100 : areaExitZ2#(area,4)=100
areaDestination(area,4)=area-1
areaArriveX#(area,4)=-350 : areaArriveZ#(area,4)=0
areaArriveY#(area,4)=70 : areaArriveA#(area,4)=270
;camera limitations
areaCamX1#(area)=areaArriveX#(area,4) : areaCamX2#(area)=400
areaCamZ1#(area)=-400 : areaCamZ2#(area)=areaArriveZ#(area,1)

;////////////////////////////////////////////////////////
;--------------- PARTICLE EFFECTS -----------------------
;////////////////////////////////////////////////////////
.Particles
;fader
Global fader
Global fadeAlpha#,fadeTarget#,fadeSpeed#
;particles
Global no_particles=500
Dim part(1000)
Dim partType(1000)
Dim partTexture(1000)
Dim partX#(1000)
Dim partY#(1000)
Dim partZ#(1000)
Dim partA#(1000)
Dim partGravity#(1000)
Dim partWeight#(1000)
Dim partFlight#(1000)
Dim partSize#(1000)
Dim partAlpha#(1000)
Dim partFade#(1000)
Dim partTim(1000)
Dim partState(1000)
;explosions
Global no_explodes=10
Dim exType(no_explodes)
Dim exX#(no_explodes)
Dim exY#(no_explodes)
Dim exZ#(no_explodes)
Dim exTim(no_explodes)
Dim exSting(no_explodes,optPlayLim)
;pools
Global no_pools=50
Dim pool(no_pools)
Dim poolType(no_pools)
Dim poolX#(no_pools)
Dim poolY#(no_pools)
Dim poolZ#(no_pools)
Dim poolA#(no_pools)
Dim poolSize#(no_pools)
Dim poolAlpha#(no_pools)
Dim poolState(no_pools)