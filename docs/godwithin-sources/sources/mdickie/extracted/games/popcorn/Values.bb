;//////////////////////////////////////////////////////////////////////////////
;----------------------------- POPCORN: VARIABLES -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;STRUCTURE
Const FPS=30
Global screen,screenAgenda,screenCall
;1=editing, 2=approaching, 3=writing cast, 4=acting cast, 5=select star
Global go,gotim
Global foc,subfoc,keytim
Global filein,fileout
Global saver,loader

;//////////////////////////////////////////////////////
;------------------- OPTIONS --------------------------
;//////////////////////////////////////////////////////
.Options
Global optOldAge=50
;keys & buttons
Global keyAttackA=30,keyAttackB=31,keyJump=57
Global keyPickA=44,keyPickB=45,keySleep=29
Global buttAttackA=4,buttAttackB=5,buttJump=6
Global buttPickA=1,buttPickB=2,buttSleep=3

;//////////////////////////////////////////////////////
;------------------- PROGRESS -------------------------
;//////////////////////////////////////////////////////
.Progress
;status
Global game,slot
Dim gamStudio(3)
Dim gamCrew(3,8)
Dim gamResource(3,8) ;1=costumes,2=props,3=lighting,4=scripting,5=editing,6=lawyers
Dim gamBank(3)
Dim gamWorth(3)
Dim gamMillionaire(3)
Dim gamExperience(3)
Dim gamAwards(3)
;schedule
Dim gamWeek(3)
Dim gamMonth(3)
Dim gamYear(3)
Dim gamSchedule(3,48) ;0-9=icons, 10-20=novelty, 21+=sets
Dim gamExtras(3,48)
Dim gamCourtTopic(3,48)
Dim gamCourtChar(3,48)
Dim gamCourtProject(3,48)
Dim gamMission(3)
Dim gamTarget(3)
Dim gamDeadline(3)
;projects
Dim gamProject(3)
Dim gamDelivered(3)
Dim projTitle$(3,10)
Dim projNamed(3,10)
Dim projGenre(3,10)
Dim projState(3,10) ;1=in-production
;2=released in theatres, 3=withdrawn from theatres
;4=released on DVD, 5=withdrawn from DVD 
Dim projChart(3,10)
Dim projTicketSales(3,10)
Dim projTicketTakings(3,10)
Dim projDvdSales(3,10)
Dim projDvdTakings(3,10)
Dim projSold(3,10,4) ;1=soundtrack,2=game,3=TV,4=remake
;scenes
Global gamScene=1
Dim sceneShot(5)
Dim sceneState(3,10,5) ;0=non-existent, 1=written, 2=shot
Dim sceneDir(3,10,5)
Dim sceneWri(3,10,5)
Dim scenePer(3,10,5)
Dim sceneAct(3,10,5)
Dim sceneStar(3,10,5)
Dim sceneDirector(3,10,5)
Dim sceneWriter(3,10,5)
Dim sceneMusic(3,10,5)
;finances
Global gamIncome,gamIncomePaid
;handlers
Global gamSet,gamMovie
Global gamLeaver,gamCollisions
Global gamEntShow,gamArtShow
Global gamEntScore,gamArtScore
Global gamEntReact,gamArtReact
;reviews
Global revDir,revWri,revPer,revAct
Global revTotal,revShotA,revShotB
Global revVarA,revVarB,revVarC
Global revDirector$,revWriter$,revStar$

;RANKINGS
;charts
Dim chartList(10)
Dim chartTitle$(3,80)
Dim chartChar(3,80)
Dim chartPop(3,80)
Dim chartValue(3,80)
Dim chartDecline(3,80)
Dim chartSales(3,80)
Dim chartPos(3,80)
Dim chartOldPos(3,80)
;hall of fame
Global hallInduct
Dim hallName$(10)
Dim hallChar(10)
Dim hallStudio(10)
Dim hallWealth(10)
Dim hallBoxOffice(10)
Dim hallDvdSales(10)
Dim hallExperience(10)
Dim hallAwards(10)
Dim hallTalent(10)

;//////////////////////////////////////////////////////
;------------------- STUDIOS --------------------------
;//////////////////////////////////////////////////////
.Studios
Global no_chars,charLimit=150
Global fed=1,fedLimit=40
Dim fedName$(6)
Dim fedOwner(6)
Dim fedSize(6)
Dim fedRoster(6,50)
Dim fedUnlocked(6)
;negotiations
Global negChar,negSetting ;1=official, 2=dinner, 3=discussion, 4=working
Global negTopic,negTim
Global negStage,negSubStage
Global negChances,negVerdict
Global negPayOff,negRoyals
Global negSalary,negContract
Global negWorth,negBribe,negBuyout
Global negDate,negWeek,negMonth
Global negVariable,negNamer$
Global negLocation,negExtras
Dim negReact(10)
;news
Global no_events
Dim eEvent(50),eChar(50),eFoc(50)
Dim eVariable(50),eCharged(50)
;awards
Dim nomChar(4)
Dim nomTitle$(4)
Dim nomScene(4)
Global nomHost,nomWinner,nomSpeech

;//////////////////////////////////////////////////////
;------------------- EDITING --------------------------
;//////////////////////////////////////////////////////
.Editing
Global no_slots,page,no_pages
Global manipR,manipG,manipB
Global warning$,warnX,warnY
Global cloner,sourceX,sourceY,targetX,targetY
Global no_hstyles=33,no_hats=11,no_specs=5
Global no_models=16,no_props=13
;blocks
Global blockData,blockEyes,blockProps
Global blockModel,blockImage 
;COUNT COSTUME PARTS
;count hair textures
Global no_hairs=0
folder=ReadDir(CurrentDir$()+"Costumes/Hair/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,4))
  If FileType(CurrentDir$()+"Costumes/Hair/"+file$)=1 And namer$="HAIR" Then no_hairs=no_hairs+1
 Until file$=""
CloseDir(folder)
;count face textures
Global no_faces=0
folder=ReadDir(CurrentDir$()+"Costumes/Faces/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,4))
  If FileType(CurrentDir$()+"Costumes/Faces/"+file$)=1 And namer$="FACE" Then no_faces=no_faces+1
 Until file$=""
CloseDir(folder)
;count body textures
Global no_bodies=0
folder=ReadDir(CurrentDir$()+"Costumes/Bodies/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,4))
  If FileType(CurrentDir$()+"Costumes/Bodies/"+file$)=1 And namer$="BODY" Then no_bodies=no_bodies+1
 Until file$=""
CloseDir(folder)
;count arm textures
Global no_arms=0
folder=ReadDir(CurrentDir$()+"Costumes/Arms/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,3))
  If FileType(CurrentDir$()+"Costumes/Arms/"+file$)=1 And namer$="ARM" Then no_arms=no_arms+1
 Until file$=""
CloseDir(folder)
;count leg textures
Global no_legs=0
folder=ReadDir(CurrentDir$()+"Costumes/Legs/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,4))
  If FileType(CurrentDir$()+"Costumes/Legs/"+file$)=1 And namer$="LEGS" Then no_legs=no_legs+1
 Until file$=""
CloseDir(folder)

;///////////////////////////////////////////////////////
;----------------------- SOUND -------------------------
;///////////////////////////////////////////////////////
.Sound
;music
Global chTheme,chAtmos,chCrowd
Global sTheme=LoadSound("Music/Theme.wav")
Dim sMusic(10)
For count=1 To 10
 sMusic(count)=LoadSound("Music/Track"+Dig$(count,10)+".wav")
Next
;menu effects
Global sVoid=LoadSound("Sound/Void.wav")
Global sMenuSelect=LoadSound("Sound/MenuSelect.wav")
Global sMenuBrowse=LoadSound("Sound/MenuBrowse.wav")
Global sMenuGo=LoadSound("Sound/MenuGo.wav")
Global sMenuBack=LoadSound("Sound/MenuBack.wav")
Global sCamera=LoadSound("Sound/Camera.wav")
Global sTrash=LoadSound("Sound/Trash.wav")
Global sSwitch=LoadSound("Sound/Switch.wav")
Global sProduce=LoadSound("Sound/Produce.wav")
Global sCash=LoadSound("Sound/Cash.wav")
Global sPaper=LoadSound("Sound/Paper.wav")
Global sTyping=LoadSound("Sound/Typing.wav")
;world effects
Global sAtmos=LoadSound("Sound/Atmosphere.wav")
Global sStep=LoadSound("Sound/Step.wav")
Global sLand=LoadSound("Sound/Land.wav")
;crowd effects
Global sCrowd=LoadSound("Sound/Audience/Crowd.wav")
Global sWelcome=LoadSound("Sound/Audience/Welcome.wav")
Dim sPopReact(5),sArtReact(5)
For count=1 To 5
 sPopReact(count)=LoadSound("Sound/Audience/PopReact0"+count+".wav")
 sArtReact(count)=LoadSound("Sound/Audience/ArtReact0"+count+".wav")
Next

;///////////////////////////////////////////////////////
;--------------------- GRAPHICS ------------------------
;///////////////////////////////////////////////////////
.Images
;variables
Dim font(10)
Dim fontNews(5)
Dim gLogo(5)
Dim gMenu(10)
Dim gStudio(6)
Dim gResource(6)
Dim gScreen(5)
Dim gStars(5)
Dim gHearts(5)
Dim gSchedule(50) ;0-9=icons, 10-20=novelty, 21+=sets
Global gTile,gMDickie,gSignature
Global gColour,gCursor,gCrosshair
Global gOwner,gVacant,gSpool
Global gScript,gReel,gMusic
Global gNewspaper,gMagazine
Global gChartUp,gChartDown
Global gChartStatic,gChartNew
Global gTracker,gTape
Global gGameA,gGameB,gGameC
;LOADING PROCESS
Function LoadImages()
 ;regular fonts
 font(0)=LoadFont("helvetica",11,1,0,0)
 font(1)=LoadFont("helvetica",15,1,0,0)
 font(2)=LoadFont("helvetica",20,1,0,0)
 font(3)=LoadFont("helvetica",28,1,0,0)
 font(4)=LoadFont("helvetica",36,1,0,0)
 font(5)=LoadFont("helvetica",36,1,1,0)
 font(6)=LoadFont("helvetica",48,1,0,0)
 ;news fonts
 fontNews(1)=LoadFont("Times New Roman",20,1,0,0)
 fontNews(2)=LoadFont("Times New Roman",45,1,0,0)
 ;logos
 gTile=LoadImage("Graphics/Tile.JPG")
 MaskImage gTile,255,0,255
 For count=1 To 4
  gLogo(count)=LoadImage("Graphics/Logo0"+count+".png")
  MaskImage gLogo(count),255,0,255
 Next
 gMDickie=LoadImage("Graphics/MDickie.png")
 MaskImage gMDickie,255,0,255
 gSignature=LoadImage("Graphics/Signature.png")
 MaskImage gSignature,255,0,255
 ;menu boxes
 For count=0 To 9
  gMenu(count)=LoadImage("Graphics/Menu Boxes/Menu0"+count+".bmp")
  MaskImage gMenu(count),255,0,255
 Next
 ;loader
 FilmLoader("Please Wait","Loading Graphics")
 ;menu icons
 gCursor=LoadImage("Graphics/Cursor.bmp")
 MaskImage gCursor,255,0,255
 gColour=LoadImage("Graphics/Colour.bmp") 
 MaskImage gColour,255,0,255
 gCrosshair=LoadImage("Graphics/Crosshair.png")
 MaskImage gCrosshair,255,0,255
 gOwner=LoadImage("Graphics/Menu Boxes/Owner.bmp") 
 MaskImage gOwner,255,0,255
 gVacant=LoadImage("Graphics/Menu Boxes/Vacant.png") 
 MaskImage gVacant,255,0,255
 ;studio logos
 For count=0 To 6
  gStudio(count)=LoadImage("Graphics/Studio0"+count+".bmp")
  If count=0 Then MaskImage gStudio(count),255,0,255
  If count>0 Then MaskImage gStudio(count),0,0,0
 Next
 ;resource icons
 For count=1 To 6
  gResource(count)=LoadImage("Graphics/Resource0"+count+".bmp")
  MaskImage gResource(count),255,0,255
 Next
 ;scripts & reels
 For count=1 To 5
  gScreen(count)=LoadImage("Graphics/Screen0"+count+".bmp")
  MaskImage gScreen(count),255,0,255
 Next
 gScript=LoadImage("Graphics/Script.bmp")
 MaskImage gScript,255,0,255
 gReel=LoadImage("Graphics/Reel.bmp")
 MaskImage gReel,255,0,255
 gSpool=LoadImage("Graphics/Spool.bmp")
 MaskImage gSpool,255,0,255
 gTape=LoadImage("Graphics/Tape.bmp")
 MaskImage gTape,255,0,255
 ;ratings
 For count=1 To 5
  gStars(count)=LoadImage("Graphics/Stars0"+count+".bmp")
  MaskImage gStars(count),255,0,255
 Next
 For count=1 To 5
  gHearts(count)=LoadImage("Graphics/Hearts0"+count+".bmp")
  MaskImage gHearts(count),255,0,255
 Next
 gMusic=LoadImage("Graphics/Music.bmp")
 MaskImage gMusic,255,0,255
 ;chart icons
 gChartUp=LoadImage("Graphics/Chart_Up.bmp")
 MaskImage gChartUp,255,0,255
 gChartDown=LoadImage("Graphics/Chart_Down.bmp")
 MaskImage gChartDown,255,0,255
 gChartStatic=LoadImage("Graphics/Chart_Static.bmp")
 MaskImage gChartStatic,255,0,255
 gChartNew=LoadImage("Graphics/Chart_New.bmp")
 MaskImage gChartNew,255,0,255
 gTracker=LoadImage("Graphics/Menu Boxes/Tracker.png") 
 MaskImage gTracker,255,0,255
 ;press cuttings
 gNewspaper=LoadImage("Graphics/Newspaper.png")
 MaskImage gNewspaper,255,0,255
 gMagazine=LoadImage("Graphics/Magazine.png")
 MaskImage gMagazine,255,0,255
 ;date icons
 gSchedule(0)=LoadImage("Graphics/Schedule/Empty.bmp")
 gSchedule(1)=LoadImage("Graphics/Schedule/History.bmp")
 gSchedule(2)=LoadImage("Graphics/Schedule/Highlighter.bmp")
 gSchedule(3)=LoadImage("Graphics/Schedule/Extras.bmp") 
 gSchedule(10)=LoadImage("Graphics/Schedule/Awards.bmp")
 gSchedule(11)=LoadImage("Graphics/Schedule/Court.bmp")
 For count=1 To no_sets
  gSchedule(20+count)=LoadImage("Graphics/Schedule/Set"+Dig$(count,10)+".bmp")
 Next
 For count=0 To 50
  If gSchedule(count)>0 Then MaskImage gSchedule(count),255,0,255 
 Next
 ;game boxes
 gGameA=LoadImage("World/Store/Box06.JPG")
 MaskImage gGameA,255,0,255
 gGameB=LoadImage("World/Store/Box04.JPG")
 MaskImage gGameB,255,0,255
 gGameC=LoadImage("World/Store/Box05.JPG")
 MaskImage gGameC,255,0,255
End Function

;///////////////////////////////////////////////////////
;--------------------- TEXTURES ------------------------
;///////////////////////////////////////////////////////
.Textures
;variables
Dim tEyes(3)
Dim tMouth(5)
Dim tFaceScar(5)
Dim tBodyScar(5)
Dim tHair(no_hairs)
Dim tFace(no_faces)
Dim tBody(no_bodies)
Dim tArms(no_arms)
Dim tLegs(no_legs)
Global tVoid,tShaved
Global tHatBlack,tHatWhite
Global tCapBlack,tCapWhite
Global tPistolBlack,tPistolSilver
Global tWater,tFence,tPicture
Global tCrowdEmpty,tCrowdFull,tCrowd
Dim tTree(4)
Dim tVideo(12)
;LOADING PROCESS
Function LoadTextures()
 ;editor
 FilmLoader("Please Wait","Loading Textures")
 tVoid=LoadTexture("Costumes/Void.jpg")
 tShaved=LoadTexture("Costumes/Hair/Shaved.jpg")
 tHatBlack=LoadTexture("Costumes/Hats/Hat_Black.jpg")
 tHatWhite=LoadTexture("Costumes/Hats/Hat_White.jpg")
 tCapBlack=LoadTexture("Costumes/Hats/Cap_Black.jpg")
 tCapWhite=LoadTexture("Costumes/Hats/Cap_White.jpg")
 tPistolBlack=LoadTexture("Models/Bodies/Pistol_Black.JPG")
 tPistolSilver=LoadTexture("Models/Bodies/Pistol_Silver.JPG")
 ;world
 tWater=LoadTexture("World/Sprites/Water.JPG")
 tFence=LoadTexture("World/Sprites/Fence.bmp",4) 
 For count=1 To 4
  tTree(count)=LoadTexture("World/Sprites/Tree0"+count+".bmp",4)
 Next
 ;crowders
 tCrowdEmpty=LoadTexture("World/Sprites/Crowd_Empty.JPG")
 tCrowdFull=LoadTexture("World/Sprites/Crowd_Full.JPG")
 ;initial screens
 tVideo(1)=LoadTexture("Graphics/Screen05.bmp")
 tVideo(2)=LoadTexture("Graphics/Screen04.bmp")
 tVideo(3)=LoadTexture("Graphics/Screen03.bmp")
 tVideo(4)=LoadTexture("Graphics/Screen02.bmp")
 tVideo(5)=LoadTexture("Graphics/Screen01.bmp") 
 ;eye expressions
 FilmLoader("Please Wait","Loading Expressions")
 For count=1 To 3
  tEyes(count)=LoadTexture("Costumes/Expressions/Eyes0"+count+".jpg")
 Next
 ;mouth expressions
 For count=0 To 5
  tMouth(count)=LoadTexture("Costumes/Expressions/Mouth0"+count+".jpg")
 Next
 ;facial scarring
 For count=0 To 4
  tFaceScar(count)=LoadTexture("Costumes/Makeup/Face"+Dig$(count,10)+".JPG") 
 Next
 ;body scarring
 For count=0 To 4
  tBodyScar(count)=LoadTexture("Costumes/Makeup/Body"+Dig$(count,10)+".JPG") 
 Next
 ;Hair Textures
 FilmLoader("Please Wait","Loading Faces")
 For count=1 To no_hairs
  tHair(count)=LoadTexture("Costumes/Hair/Hair"+Dig$(count,10)+".jpg")
 Next
 ;Face Textures
 For count=1 To no_faces
  tFace(count)=LoadTexture("Costumes/Faces/Face"+Dig$(count,10)+".jpg")
 Next
 ;Body Textures
 FilmLoader("Please Wait","Loading Bodies")
 For count=1 To no_bodies
  tBody(count)=LoadTexture("Costumes/Bodies/Body"+Dig$(count,10)+".jpg")
 Next
 ;Arm Textures
 FilmLoader("Please Wait","Loading Arms")
 For count=1 To no_arms
  tArms(count)=LoadTexture("Costumes/Arms/Arm"+Dig$(count,10)+".jpg")
 Next
 ;Leg Textures
 FilmLoader("Please Wait","Loading Legs")
 For count=1 To no_legs
  tLegs(count)=LoadTexture("Costumes/Legs/Legs"+Dig$(count,10)+".jpg")
 Next  
End Function

;//////////////////////////////////////////////////////
;-------------------- PLAYERS -------------------------
;//////////////////////////////////////////////////////
.Players
Global no_plays=10
Dim p(no_plays)
Dim pPivot(no_plays)
Dim pX#(no_plays)
Dim pY#(no_plays)
Dim pZ#(no_plays)
Dim pOldX#(no_plays)
Dim pOldY#(no_plays)
Dim pOldZ#(no_plays)
Dim pA#(no_plays)
Dim pGravity#(no_plays)
Dim pGround#(no_plays)
;triggers
Dim pControl(no_plays)
Dim cUp(no_plays)
Dim cDown(no_plays)
Dim cLeft(no_plays)
Dim cRight(no_plays)
Dim cRun(no_plays)
Dim cJump(no_plays)
;animation
Global no_anims=44
Global optFlight=43
Dim pSeq(no_plays,210)
Dim pStance(no_plays)
Dim pOldStance(no_plays)
Dim pAnim(no_plays)
Dim pOldAnim(no_plays)
Dim pAnimTim(no_plays)
Dim pOldStance(no_plays)
Dim pStepTim(no_plays)
;appearance
Dim pChar(no_plays)
Dim pEyes(no_plays)
Dim pOldEyes(no_plays)
Dim pMouth(no_plays)
Dim pSpeaking(no_plays)
Dim pShadow(no_plays)
;handlers
Dim pCut(no_plays)
Dim pPaid(no_plays)

;/////////////////////////////////////////////////////////
;-------------------- CHARACTERS -------------------------
;/////////////////////////////////////////////////////////
.Characters
;profile
Dim charPhoto(charLimit)
Dim charName$(charLimit)
Dim charAge(charLimit)
Dim charPop(charLimit)
Dim charRep(charLimit)
Dim charAtt(charLimit)
Dim charHap(charLimit)
Dim charDir(charLimit)
Dim charWri(charLimit)
Dim charPer(charLimit)
Dim charAct(charLimit)
;old values
Dim charOldPop(charLimit)
Dim charOldRep(charLimit)
Dim charOldAtt(charLimit)
Dim charOldHap(charLimit)
Dim charOldDir(charLimit)
Dim charOldWri(charLimit)
Dim charOldPer(charLimit)
Dim charOldAct(charLimit)
;new values
Dim charNewPop(charLimit)
Dim charNewRep(charLimit)
Dim charNewAtt(charLimit)
Dim charNewHap(charLimit)
Dim charNewDir(charLimit)
Dim charNewWri(charLimit)
Dim charNewPer(charLimit)
Dim charNewAct(charLimit)
;relationships
Dim charStudio(charLimit)
Dim charFriend(charLimit)
Dim charEnemy(charLimit)
;appearance
Dim charEyes(charLimit)
Dim charHeight(charLimit)
Dim charModel(charLimit)
Dim charHairStyle(charLimit)
Dim charHat(charLimit)
Dim charHatR(charLimit),charHatG(charLimit),charHatB(charLimit)
Dim charSpecs(charLimit)
Dim charSpecsR(charLimit),charSpecsG(charLimit),charSpecsB(charLimit)
Dim charHair(charLimit)
Dim charHairR(charLimit),charHairG(charLimit),charHairB(charLimit)
Dim charFace(charLimit)
Dim charFaceR(charLimit),charFaceG(charLimit),charFaceB(charLimit)
Dim charBody(charLimit)
Dim charBodyR(charLimit),charBodyG(charLimit),charBodyB(charLimit)
Dim charArms(charLimit)
Dim charArmsR(charLimit),charArmsG(charLimit),charArmsB(charLimit)
Dim charLegs(charLimit)
Dim charLegsR(charLimit),charLegsG(charLimit),charLegsB(charLimit)
Dim charProp(charLimit)
Dim charMakeUp(charLimit)
;status
Dim charSalary(charLimit)
Dim charRoyals(charLimit)
Dim charContract(charLimit)
Dim charVacant(charLimit)
Dim charOldVacant(charLimit)
;handles
Dim charEvent(charLimit)
Dim charSelected(charLimit)
Dim charWorked(charLimit)
Dim charRanked(charLimit)
Dim charNegotiated(charLimit,3)
;1=changed demeanour, 2=changed costume, 3=changed prop, 4=dismissed, 5=arrived, 6=refused
Dim charVariable(charLimit,3)
;stat pursuits
Dim statLevel(6)
statLevel(1)=0
statLevel(2)=50
statLevel(3)=70
statLevel(4)=85
statLevel(5)=100
statLevel(6)=100

;///////////////////////////////////////////////////////
;----------------------- WORLD -------------------------
;///////////////////////////////////////////////////////
.World
Global world,no_sets=26
Global wNorth#,wSouth#,wEast#,wWest#
Global wGround#,wWaterFlow#
;camera
Global cam,camPivot,dummy
Global camFoc,camTarget
Global camType,camTim
Global camX#,camY#,camZ#
Global camTX#,camTY#,camTZ#
Global camSpeedX#,camSpeedY#,camSpeedZ#
Global camDiffX#,camDiffY#,camDiffZ#
Global camAnchor#,camSpeed
;lighting
Global light,lightPivot
Global lightR#=250,lightG#=250,lightB#=250
Global lightTR#,lightTG#,lightTB#
Global ambR#=250,ambG#=250,ambB#=250
Global ambTR#,ambTG#,ambTB#
;atmosphere
Global optLight=3,optAtmos=5,optFog=2
Global atmosR#=50,atmosG#=50,atmosB#=50
Global atmosTR#,atmosTG#,atmosTB#

;////////////////////////////////////////////////////////
;--------------------- RESOURCES ------------------------
;////////////////////////////////////////////////////////
.Resources
;resources
Dim resName$(6)
Dim resDesc$(6)
Dim resPrice(6)
resName$(1)="Costume Designers" : resPrice(1)="5000"
resDesc$(1)="(A character's image can be changed and make-up can be applied)"
resName$(2)="Prop Department" : resPrice(2)="5000"
resDesc$(2)="(Characters can be assigned props - raising entertainment by 5%)"
resName$(3)="Lighting Equipment" : resPrice(3)="5000"
resDesc$(3)="(Light effects can be used in scenes - raising artistry by 5%)"
resName$(4)="Script Advisors" : resPrice(4)="10000"
resDesc$(4)="(Prevents inferior scripts from replacing existing material)"
resName$(5)="Editing Suite" : resPrice(5)="10000"
resDesc$(5)="(Prevents inferior footage from replacing existing material)"
resName$(6)="Legal Representation" : resPrice(6)="10000"
resDesc$(6)="(Unused employees aren't paid, and improves chances in court)"
;locations
Dim setName$(no_sets)
Dim setPrice(no_sets)
setName$(1)="Office" : setPrice(1)=0
setName$(2)="Boardroom" : setPrice(2)=0
setName$(3)="Courtroom" : setPrice(3)=1500
setName$(4)="Hospital" : setPrice(4)=1000
setName$(5)="Music Studio" : setPrice(5)=1000
setName$(6)="Shopping Store" : setPrice(6)=500
setName$(7)="Cinema" : setPrice(7)=1000
setName$(8)="Cafetaria" : setPrice(8)=500
setName$(9)="Barber Shop" : setPrice(9)=500
setName$(10)="Prison" : setPrice(10)=1500
setName$(11)="Bar" : setPrice(11)=500
setName$(12)="Appartment" : setPrice(12)=500
setName$(13)="Suburban Street" : setPrice(13)=1000
setName$(14)="Highway" : setPrice(14)=1000
setName$(15)="Military Base" : setPrice(15)=2000
setName$(16)="Docking Bay" : setPrice(16)=2000
setName$(17)="Island Coast" : setPrice(17)=1500
setName$(18)="Craggy Cliffs" : setPrice(18)=1500
setName$(19)="Ancient Ruins" : setPrice(19)=1500
setName$(20)="Woodlands" : setPrice(20)=1000
setName$(21)="Snowy Path" : setPrice(21)=1000
setName$(22)="Planet Surface" : setPrice(22)=1500
setName$(23)="Spaceship" : setPrice(23)=2000
setName$(24)="TV Show" : setPrice(24)=2500
setName$(25)="Wrestling Arena" : setPrice(25)=2500
setName$(26)="Concert Stadium" : setPrice(26)=2500

;////////////////////////////////////////////////////////
;----------------------- TEXTS --------------------------
;////////////////////////////////////////////////////////
.Texts
;PROJECTS
;genres
Dim textGenre$(3)
textGenre$(0)="Mixed"
textGenre$(1)="Action"
textGenre$(2)="Drama"
;states
Dim textProject$(5)
textProject$(0)="Undiscovered"
textProject$(1)="In Production"
textProject$(2)="Released In Theatres"
textProject$(3)="Withdrawn From Theatres"
textProject$(4)="Released On DVD"
textProject$(5)="Withdrawn From Sale"
;weeks
Dim textWeek$(4)
textWeek$(1)="1st week"
textWeek$(2)="2nd week"
textWeek$(3)="3rd week"
textWeek$(4)="4th week"
;months
Dim textMonth$(12)
textMonth$(1)="January"
textMonth$(2)="February"
textMonth$(3)="March"
textMonth$(4)="April"
textMonth$(5)="May"
textMonth$(6)="June"
textMonth$(7)="July"
textMonth$(8)="August"
textMonth$(9)="September"
textMonth$(10)="October"
textMonth$(11)="November"
textMonth$(12)="December"
;counting
Dim textCount$(5)
textCount$(1)="1st"
textCount$(2)="2nd"
textCount$(3)="3rd"
textCount$(4)="4th"
textCount$(5)="5th"
;music
Dim textMusic$(10)
textMusic$(0)="None"
textMusic$(1)="Federation Online"
textMusic$(2)="Big BumpZ"
textMusic$(3)="The MDickie Show"
textMusic$(4)="Wrestling MPire"
textMusic$(5)="Sure Shot"
textMusic$(6)="Popscene"
textMusic$(7)="Wrecked"
textMusic$(8)="Mysterious"
textMusic$(9)="Western"
textMusic$(10)="Oriental"
;ATMOSPHERICS
;extras
Dim textExtras$(2)
textExtras$(0)="No"
textExtras$(1)="Yes"
;lighting
Dim textLight$(10)
textLight$(0)="None"
textLight$(1)="Dark"
textLight$(2)="Dim"
textLight$(3)="Normal"
textLight$(4)="Bright"
textLight$(5)="Cartoon"
textLight$(6)="Red"
textLight$(7)="Green"
textLight$(8)="Blue"
textLight$(9)="Dark Lit"
;atmosphere
Dim textAtmos$(20)
textAtmos$(0)="None"
textAtmos$(1)="Black"
textAtmos$(2)="White"
textAtmos$(3)="Grey"
textAtmos$(4)="Daylight"
textAtmos$(5)="Dusk"
textAtmos$(6)="Twilight"
textAtmos$(7)="Night"
textAtmos$(8)="Red"
textAtmos$(9)="Green"
textAtmos$(10)="Purple"
textAtmos$(11)="Yellow"
;fog
Dim textFog$(5)
textFog$(0)="None"
textFog$(1)="Near"
textFog$(2)="Medium"
textFog$(3)="Far"
textFog$(4)="Distant"
;EDITOR
;eyes
Dim textEyes$(3)
textEyes$(1)="Angry"
textEyes$(2)="Neutral"
textEyes$(3)="Docile"
;model references
Dim textModel$(no_models)
textModel$(1)="Male_Slim"
textModel$(2)="Male_Slim_Pants"
textModel$(3)="Male_Slim_Baggy"
textModel$(4)="Male_Jaw"
textModel$(5)="Male_Jaw_Baggy"
textModel$(6)="Male_Cheeks"
textModel$(7)="Male_Cheeks_Baggy"
textModel$(8)="Male_Muscular"
textModel$(9)="Male_Muscular_Baggy"
textModel$(10)="Male_Chubby"
textModel$(11)="Male_Fat"
textModel$(12)="Male_Obese"
textModel$(13)="Female_Slim"
textModel$(14)="Female_Baggy"
textModel$(15)="Female_Skirt"
textModel$(16)="Female_Plump"
;build descriptions
Dim textBuild$(no_models)
textBuild$(1)="Slim (Tight)"
textBuild$(2)="Slim (Baggy Pants)"
textBuild$(3)="Slim (Baggy Top)"
textBuild$(4)="Big Jaw (Tight)"
textBuild$(5)="Big Jaw (Baggy)"
textBuild$(6)="Big Cheeks (Tight)"
textBuild$(7)="Big Cheeks (Baggy)"
textBuild$(8)="Muscular (Tight)"
textBuild$(9)="Muscular (Baggy)"
textBuild$(10)="Chubby"
textBuild$(11)="Fat"
textBuild$(12)="Obese"
textBuild$(13)="Female (Tight)"
textBuild$(14)="Female (Baggy)"
textBuild$(15)="Female (Skirt)"
textBuild$(16)="Female (Plump)"
;hair styles
Dim textHair$(no_hstyles)
textHair$(0)="Bald"
textHair$(1)="Shaved"
textHair$(2)="Balding"
textHair$(3)="Receding"
textHair$(4)="Short"
textHair$(5)="Raised"
textHair$(6)="Quiff"
textHair$(7)="Fringe"
textHair$(8)="Thick"
textHair$(9)="Full"
textHair$(10)="Small Afro"
textHair$(11)="Big Afro"
textHair$(12)="Spikey"
textHair$(13)="Mohican"
textHair$(14)="Corn Rolls"
textHair$(15)="Balding w/Ponytail"
textHair$(16)="Receding w/Ponytail"
textHair$(17)="Short w/Ponytail"
textHair$(18)="Raised w/Ponytail"
textHair$(19)="Quiff w/Ponytail"
textHair$(20)="Fringe w/Ponytail"
textHair$(21)="Thick w/Ponytail"
textHair$(22)="Afro w/Ponytail"
textHair$(23)="Mohican w/Ponytail"
textHair$(24)="Rolls w/Ponytail"
textHair$(25)="Balding w/Length"
textHair$(26)="Receding w/Length"
textHair$(27)="Short w/Length"
textHair$(28)="Raised w/Length"
textHair$(29)="Quiff w/Length"
textHair$(30)="Fringe w/Length"
textHair$(31)="Thick w/Length"
textHair$(32)="Afro w/Length"
textHair$(33)="Mohican w/Length"
;hats
Dim textHat$(no_hats)
textHat$(0)="None"
textHat$(1)="Black Hat A"
textHat$(2)="Black Hat B"
textHat$(3)="Generic Hat A"
textHat$(4)="Generic Hat B"
textHat$(5)="Black Cap A"
textHat$(6)="Black Cap B"
textHat$(7)="Black Cap C"
textHat$(8)="Generic Cap A"
textHat$(9)="Generic Cap B"
textHat$(10)="Generic Cap C"
textHat$(11)="Helmet"
;specs
Dim textSpecs$(no_specs)
textSpecs$(0)="None"
textSpecs$(1)="Spectacles"
textSpecs$(2)="Coloured Specs"
textSpecs$(3)="Coloured Shades"
textSpecs$(4)="Solid Shades"
textSpecs$(5)="Dark Shades"
;props
Dim textProp$(no_props)
textProp$(0)="None"
textProp$(1)="Silver Handgun"
textProp$(2)="Black Handgun"
textProp$(3)="Machine Gun" 
textProp$(4)="Dagger"
textProp$(5)="Samurai Sword"
textProp$(6)="Laser Sword"
textProp$(7)="Pool Cue"
textProp$(8)="Baseball Bat"
textProp$(9)="Bottle"
textProp$(10)="Microphone"
textProp$(11)="Cigarette"
textProp$(12)="Briefcase"
textProp$(13)="Boxing Gloves" 
;make-up
Dim textMakeUp$(8)
textMakeUp$(0)="None"
textMakeUp$(1)="Facial Brusing"
textMakeUp$(2)="Facial Scarring"
textMakeUp$(3)="Facial Damage"
textMakeUp$(4)="Severe Damage"
textMakeUp$(5)="Mild Bruising"
textMakeUp$(6)="Mild Scarring"
textMakeUp$(7)="Heavy Scarring"
textMakeUp$(8)="Severe Scarring"
;animations
Dim textAnim$(no_anims)
textAnim$(1)="Standing"
textAnim$(2)="Walking"
textAnim$(3)="Running"
textAnim$(4)="Zombie Walk"
textAnim$(5)="Searching"
textAnim$(6)="Exasperated"
textAnim$(7)="Pointing"
textAnim$(8)="Explaining"
textAnim$(9)="Distressed"
textAnim$(10)="Hands Up"
textAnim$(11)="Waving"
textAnim$(12)="Hands On Hips"
textAnim$(13)="Hands Clasped"
textAnim$(14)="Hands Behind Back"
textAnim$(15)="Arms Folded"
textAnim$(16)="Praying"
textAnim$(17)="Salute"
textAnim$(18)="Celebrating"
textAnim$(19)="Dancing"
textAnim$(20)="Microphone Speech"
textAnim$(21)="Holding Item"
textAnim$(22)="Swinging Item"
textAnim$(23)="Firing Handgun"
textAnim$(24)="Firing Machine Gun"
textAnim$(25)="Fighting Stance"
textAnim$(26)="Punching"
textAnim$(27)="Martial Arts Stance"
textAnim$(28)="Martial Arts Kick"
textAnim$(29)="Hurt (Face)"
textAnim$(30)="Hurt (Body)"
textAnim$(31)="Shaking Hands"
textAnim$(32)="Hugging"
textAnim$(33)="Kissing"
textAnim$(34)="Gyrating"
textAnim$(35)="Sex Administer"
textAnim$(36)="Sex Receive"
textAnim$(37)="Crouching"
textAnim$(38)="Sitting On Floor"
textAnim$(39)="Sitting On Seat"
textAnim$(40)="Lying On Back"
textAnim$(41)="Lying On Front"
textAnim$(42)="Knocked Out"
textAnim$(43)="Flying"
textAnim$(44)="Falling"

;GENDER ISSUES
Global g
Dim He$(1),Him$(1),His$(1)
He$(0)="He"
He$(1)="She"
Him$(0)="him"
Him$(1)="her"
His$(0)="His"
His$(1)="Her"