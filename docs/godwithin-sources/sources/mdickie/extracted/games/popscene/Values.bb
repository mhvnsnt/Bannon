;//////////////////////////////////////////////////////////////////////////////
;---------------------------- POPSCENE: VARIABLES -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;STRUCTURE
Const FPS=30
Global go,gotim
Global foc,oldfoc,subfoc,keytim
Global filein,fileout,saver,loader
Global no_slots,flashTim
;screen structure
Global screen
Global screenAgenda ;(0=playing, 1=editing, 2=recording, 3=buying, 4=photo shoot, 5=career init)
Global screenState ;(0=main menu, 1=play select, 2=edit select, 3=work select)

;OPTIONS
.Options
Global optRes=2,currRes=2
Global optSubtitles=1,optAtmos=1
Global optMusicLoad=0 ;0=load as needed, 1=pre-load
Global optOldAge=40 ;after which no development is likely!

;----------------------- SOUND -------------------------
.Sound
Dim sSong(15)
Global sTheme=LoadSound("Music/Theme.wav")
Global sMenuBrowse=LoadSound("Sound/Menu Browse.wav")
Global sMenuSelect=LoadSound("Sound/Menu Select.wav")
Global sMenuGo=LoadSound("Sound/Menu Go.wav")
Global sMenuBack=LoadSound("Sound/Menu Back.wav")
Global sVoid=LoadSound("Sound/Void.wav")
Global sCamera=LoadSound("Sound/Camera.wav")
Global sProduce=LoadSound("Sound/Produce.wav")
Global sSwitch=LoadSound("Sound/Switch.wav")
Global sCash=LoadSound("Sound/Cash.wav")
Global sPaper=LoadSound("Sound/Paper.wav")
Global sTrash=LoadSound("Sound/Trash.wav")
;crowd FX
Global chCrowd,crowdPitch#,crowdPitchT#
Global crowdVol#,crowdVolT#,crowdVolMin#,crowdVolMax#
Global sCrowd=LoadSound("Sound/Audience/Crowd Loop.wav")
Global sWelcome=LoadSound("Sound/Audience/Welcome.wav")
Dim sPopReact(5),sArtReact(5)
For count=1 To 5
 sPopReact(count)=LoadSound("Sound/Audience/PopReact0"+count+".wav")
 sArtReact(count)=LoadSound("Sound/Audience/ArtReact0"+count+".wav")
Next

;---------------------- LABELS -------------------------
.Labels
Global no_chars,charLimit=150
Global label=1,labLimit=40
Dim labName$(6)
Dim labOwner(6)
Dim labRoster(6,50)
Dim labSize(6)
Dim labPop(6)
Dim labRep(6)
Dim labBank(6)
Dim labUnlocked(6)
;negotiations
Global negTopic ;1=label, 2=member
Global negChar,negSetting,negTim
Global negStage,negChances,negVerdict
Global negPayOff,negContract
Global negRoyalsA,negRoyalsB,negRoyalsC
Global negLimitA,negLimitB,negLimitC
Global negLabelBribe,negCharBribe
Global negWorth,negPoints
Global negDate,negWeek,negMonth
Global negVenue,negSongs
Global negTrack ;song for sale
;award issues
Global nomHost,nomWinner,nomSpeech
Dim nomChar(4) ;nominated characters
Dim nomTitle$(4) ;nominated works
;news
Global no_events
Dim eEvent(50),eChar(50),eFoc(50)
Dim eVariable(50),eCharged(50)

;-------------------- PROGRESS ------------------------
.Progress
Global slot,game,gamLabel
Dim gamAlbum(3) ;album working from
Dim gamFormation(3) ;0=line-up, 1=staggered, 2=arrow, 3=diamond, 4=spear head, 5=spear butt
Dim gamStar(3) ;star character (compulsary)
Dim gamChar(3,6) ;mini roster
Dim gamOrigin(3) ;temp for enduring reset
;schedules
Dim gamWeek(3),gamMonth(3),gamYear(3)
Dim gamSchedule(3,48)
Dim gamLocation(3,48)
Dim gamCommitment(3,48)
;career handlers
Global gamProduced,gamFatality
Dim gamExperience(3) ;weeks in the game
Dim gamAwards(3) ;no. awards won
Dim gamMillionaire(3) ;attained status yet?
Dim gamSongSold(3) ;song identifier
;missions (1=attain popularity)
Dim gamMission(3)
Dim gamTarget(3)
Dim gamDeadline(3)
;finances
Dim gamBank(3)
Dim gamSales(3)
Dim gamAttendance(3)
Dim gamEndorsements(3)
Global gamIncome,gamIncomePaid,gamPrice
Dim pCut(5)
Dim pPaid(5)
;band leaders
Global gamLeader
Global gamPop,gamRep,gamAtt,gamHap
Global gamPro,gamWri,gamPer,gamTal
;album library
Dim albumProducing(3,10) ;track working on
Dim albumRelease(3,10) ;1-14=single, 15=album 
Dim albumTitle$(3,10)
Dim albumSource(3,10) ;0=CD, 1-10=MP3 pools
Dim albumState(3,10) ;0=undiscovered, 1=in progress, 2=released
Dim albumValue(3,10) ;ability to shift copies (/100)
Dim albumSales(3,10) ;copies sold so far
Dim albumPhoto(3,10)
;song library
Dim songTitle$(3,10,15)
Dim songPop(3,10,15)
Dim songArt(3,10,15)
Dim songStyle(3,10,15)
Dim songTone(3,10,15) ;0=negative, 1=neutral, 2=positive, 3=instrumental
Dim songState(3,10,15) ;0=undiscovered, 1=ready, 2=released
Dim songValue(3,10,15) ;ability to shift copies (/100)
Dim songSales(3,10,15) ;copies sold so far
;count MP3 pools
Global no_pools=0
Repeat 
 folder=ReadDir(CurrentDir$()+"Music/MP3 Pool "+Dig$(no_pools+1,10))+"/"
  If folder>0 Then no_pools=no_pools+1
 CloseDir(folder)
Until folder=0

;CHARTS SYSTEM
Dim chartList(20)
Dim chartChar(3,50)
Dim chartSong$(3,50)
Dim chartValue(3,50)
Dim chartSales(3,50)
Dim chartPos(3,50)
Dim chartOldPos(3,50)
;chart timers
Dim chartTim(20)
chartTim(20)=20
chartTim(19)=40
chartTim(18)=60
chartTim(17)=80
chartTim(16)=100
chartTim(15)=120
chartTim(14)=140
chartTim(13)=160
chartTim(12)=180
chartTim(11)=200
chartTim(10)=20
chartTim(9)=40
chartTim(8)=60
chartTim(7)=80
chartTim(6)=100
chartTim(5)=120
chartTim(4)=140
chartTim(3)=160
chartTim(2)=180
chartTim(1)=200
;HALL OF FAME
Global hallInduct
Dim hallChar(10)
Dim hallName$(10)
Dim hallLabel(10)
Dim hallWealth(10)
Dim hallExperience(10)
Dim hallSingles(10)
Dim hallAlbums(10)
Dim hallAwards(10)
Dim hallTalent(10)

;MUSIC PLAYING
Global songFoc,songPlay ;-1=winding down, 0=standby, 1=playing
Global chSong,songVol#
Dim songPlayed(15)
Global no_songs,no_performed
Global songIntro,songReactor,songTrigger
Global changeX,changeY
;promos
Global promo,promoTim,speaker
Dim promoReact(10)
;scoring
Global entPopScore,entPopShow,entPopReact,entPopTotal
Global entArtScore,entArtShow,entArtReact,entArtTotal
Global entNightPop,entNightArt
;reviews
Global revPop,revArt,revTotal
Global revRouteA,revRouteB,revRouteC

;-------------------- PLAYERS -------------------------
.Players
Global no_plays=5,no_available
Dim p(10)
Dim pChar(10)
Dim pX#(10)
Dim pY#(10)
Dim pZ#(10)
Dim pA#(10)
Dim pRole(10)
;animation
Dim pSeq(10,110)
Dim pState(10) ;1=resting, 10=talking, 20+=various performances
Dim pOldState(10)
;expressions
Dim pEyes(10)
Dim pSpeaker(10)
Dim pSpeaking(10) ;1=talking, 2=singing
;props
Dim pProp(10)
Dim pShadow(10)

;------------------- CHARACTERS -------------------------
.Characters
;profile
Dim charPhoto(charLimit)
Dim charName$(charLimit)
Dim charAge(charLimit)
Dim charPop(charLimit)
Dim charRep(charLimit)
Dim charAtt(charLimit)
Dim charHap(charLimit)
Dim charPro(charLimit)
Dim charWri(charLimit)
Dim charPer(charLimit)
Dim charTal(charLimit)
;old values
Dim charOldPop(charLimit)
Dim charOldRep(charLimit)
Dim charOldAtt(charLimit)
Dim charOldHap(charLimit)
Dim charOldPro(charLimit)
Dim charOldWri(charLimit)
Dim charOldPer(charLimit)
Dim charOldTal(charLimit)
;new values
Dim charNewPop(charLimit)
Dim charNewRep(charLimit)
Dim charNewAtt(charLimit)
Dim charNewHap(charLimit)
Dim charNewPro(charLimit)
Dim charNewWri(charLimit)
Dim charNewPer(charLimit)
Dim charNewTal(charLimit)
;relationships
Dim charLabel(charLimit)
Dim charBand(charLimit)
Dim charBandName$(charLimit)
charBandName$(0)="Solo Artist"
Dim charBandSize(charLimit)
Dim charFriend(charLimit)
Dim charEnemy(charLimit)
Dim charRole(charLimit)
Dim charEyes(charLimit) ;(0=angry,1=normal,2=happy)
;appearance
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
Dim charGuitar(charLimit)
;status
Dim charContract(charLimit)
Dim charRoyalsA(charLimit)
Dim charRoyalsB(charLimit)
Dim charRoyalsC(charLimit)
Dim charOldVacant(charLimit)
Dim charVacant(charLimit)
Dim charEvent(charLimit)
Dim charRanked(charLimit)
;destiny (1=dismissed, 2=refused leave, 3=song buyer, 4=changed image, 5=wronged owner)
Dim charVariable(charLimit)
;(6=changed role, 7=changed demeanour)

;-------------------- CREATION -------------------------
.Creation
Global page,manipR,manipG,manipB
Global warning$,warnX,warnY
Global no_roles=6,no_styles=15
Global no_models=12,no_hstyles=25,no_hats=10,no_specs=5
Global cloner,sourceX,sourceY,targetX,targetY
Global blockData,blockImage,blockCostume
Global blockDemean,blockRole
Global hatX#,hatY#,hatZ#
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
;count guitar textures
Global no_guitars=0
folder=ReadDir(CurrentDir$()+"Costumes/Guitars/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,6))
  If FileType(CurrentDir$()+"Costumes/Guitars/"+file$)=1 And namer$="GUITAR" Then no_guitars=no_guitars+1
 Until file$=""
CloseDir(folder)

;------------------------- GRAPHICS -------------------------
.Images
;variables
Dim font(10)
Global gTile,gMDickie,gLogoA,gLogoB
Global gCursor,gColour,gCamera,gCD,gTape
Global gOwner,gRoyalsA,gRoyalsB,gRoyalsC
Global gChartUp,gChartDown,gChartStatic,gChartNew
Global gAbsent,gCrosshair,gAdvisory
Global gMagazine,gNewspaper,gPhotograph
Global gGameA,gGameB,gGameC
Dim gStage(12)
Dim gStars(5),gHearts(5),gTone(5)
Dim gLabel(6),gDate(10),gMenuBox(10)
Global gHighlighter,gTracker,gBlackout
;loading process
Function LoadImages()
 ;fonts
 font(0)=LoadFont("helvetica",11,1,0,0)
 font(1)=LoadFont("helvetica",15,1,0,0)
 font(2)=LoadFont("helvetica",20,1,0,0)
 font(3)=LoadFont("helvetica",25,1,0,0)
 font(4)=LoadFont("helvetica",36,1,0,0)
 font(5)=LoadFont("helvetica",45,1,0,0)
 font(6)=LoadFont("Times New Roman",20,1,0,0)
 font(7)=LoadFont("Times New Roman",45,1,0,0) 
 font(8)=LoadFont("Music/Artwork/Font",45,1,1,0) 
 ;menu material
 gTile=LoadImage("Graphics/Tile.bmp")
 gLogoA=LoadImage("Graphics/LogoA.png")
 MaskImage gLogoA,255,255,255
 gMDickie=LoadImage("Graphics/MDickie.bmp")
 MaskImage gMDickie,255,255,255
 gLogoB=LoadImage("Graphics/LogoB.bmp")
 MaskImage gLogoB,255,0,255
 gCursor=LoadImage("Graphics/Cursor.bmp")
 MaskImage gCursor,255,0,255
 gColour=LoadImage("Graphics/Colour.bmp") 
 MaskImage gColour,255,0,255
 gCamera=LoadImage("Graphics/Camera.bmp")
 MaskImage gCamera,255,0,255
 gTape=LoadImage("Graphics/Tape.bmp") 
 MaskImage gTape,255,0,255
 gCD=LoadImage("Graphics/CD.bmp") 
 MaskImage gCD,255,0,255
 gOwner=LoadImage("Graphics/Owner.bmp") 
 MaskImage gOwner,255,0,255
 gAbsent=LoadImage("Graphics/Absent.bmp") 
 MaskImage gAbsent,255,0,255
 ;credit games
 gGameA=LoadImage("World/Store/Box03.jpg") 
 MaskImage gGameA,255,0,255
 gGameB=LoadImage("World/Store/Box04.jpg") 
 MaskImage gGameB,255,0,255
 gGameC=LoadImage("World/Store/Box05.jpg") 
 MaskImage gGameC,255,0,255
 ;artwork accessories
 gCrosshair=LoadImage("Album Covers/Crosshair.bmp") 
 MaskImage gCrosshair,255,0,255
 gAdvisory=LoadImage("Album Covers/Warning.bmp") 
 MaskImage gAdvisory,255,0,255
 ;magazine media
 gMagazine=LoadImage("Graphics/Magazine.jpg") 
 MaskImage gMagazine,255,255,255
 gNewspaper=LoadImage("Graphics/Newspaper.jpg") 
 MaskImage gNewspaper,255,255,255
 ;label logos
 For count=1 To 6
  gLabel(count)=LoadImage("Graphics/Label0"+count+".bmp")
  MaskImage gLabel(count),255,255,255
 Next
 gLabel(0)=LoadImage("Graphics/Label00.bmp")
 MaskImage gLabel(0),255,0,255
 ;star system
 For count=1 To 5
  gStars(count)=LoadImage("Graphics/Star"+count+".bmp")
  MaskImage gStars(count),255,0,255
 Next
 For count=1 To 5
  gHearts(count)=LoadImage("Graphics/Heart"+count+".bmp")
  MaskImage gHearts(count),255,0,255
 Next
 ;tone icons
 gTone(0)=LoadImage("Graphics/Tone_Negative.bmp")
 gTone(1)=LoadImage("Graphics/Tone_Neutral.bmp")
 gTone(2)=LoadImage("Graphics/Tone_Positive.bmp")
 gTone(3)=LoadImage("Graphics/Tone_Void.bmp")
 gTone(4)=LoadImage("Graphics/Tone_Highlighter.bmp")
 For count=0 To 4
  MaskImage gTone(count),255,0,255
 Next
 ;royalty icons
 gRoyalsA=LoadImage("Graphics/RoyalsA.bmp")
 MaskImage gRoyalsA,255,255,255
 gRoyalsB=LoadImage("Graphics/RoyalsB.bmp")
 MaskImage gRoyalsB,255,255,255
 gRoyalsC=LoadImage("Graphics/RoyalsC.bmp")
 MaskImage gRoyalsC,255,255,255
 ;stage icons
 For count=0 To 11
  gStage(count)=LoadImage("Graphics/Schedule/Stage"+Dig$(count,10)+".bmp")
  MaskImage gStage(count),255,0,255
 Next
 ;date icons
 gDate(0)=LoadImage("Graphics/Schedule/Date_Void.bmp")
 gDate(1)=LoadImage("Graphics/Schedule/Date_History.bmp")
 gDate(2)=LoadImage("Graphics/Schedule/Date_Tribute.bmp")
 gDate(3)=LoadImage("Graphics/Schedule/Date_Charity.bmp")
 gDate(4)=LoadImage("Graphics/Schedule/Date_Awards.bmp")
 gDate(5)=LoadImage("Graphics/Schedule/Date_Highlighter.bmp")
 For count=0 To 4
  MaskImage gDate(count),255,0,255 
 Next
 MaskImage gDate(5),255,255,255  
 ;chart icons
 gChartUp=LoadImage("Graphics/Chart_Up.bmp")
 MaskImage gChartUp,255,0,255
 gChartDown=LoadImage("Graphics/Chart_Down.bmp")
 MaskImage gChartDown,255,0,255
 gChartStatic=LoadImage("Graphics/Chart_Static.bmp")
 MaskImage gChartStatic,255,0,255
 gChartNew=LoadImage("Graphics/Chart_New.bmp")
 MaskImage gChartNew,255,0,255
 ;menu boxes
 gMenuBox(0)=LoadImage("Graphics/Menu Boxes/MenuBlock.bmp")
 gMenuBox(1)=LoadImage("Graphics/Menu Boxes/Menu1A.bmp")
 gMenuBox(2)=LoadImage("Graphics/Menu Boxes/Menu1B.bmp")
 gMenuBox(3)=LoadImage("Graphics/Menu Boxes/Menu1C.bmp")
 gMenuBox(4)=LoadImage("Graphics/Menu Boxes/Menu1D.bmp")
 gMenuBox(5)=LoadImage("Graphics/Menu Boxes/Menu2A.bmp")
 gMenuBox(6)=LoadImage("Graphics/Menu Boxes/Menu2B.bmp")
 gMenuBox(7)=LoadImage("Graphics/Menu Boxes/Menu2C.bmp")
 gMenuBox(8)=LoadImage("Graphics/Menu Boxes/Menu2D.bmp")
 For count=0 To 8
  MaskImage gMenuBox(count),255,0,255
 Next
 ;highlighters and blackers
 gHighlighter=LoadImage("Graphics/Menu Boxes/Highlighter.bmp")
 MaskImage gHighlighter,255,0,255
 gTracker=LoadImage("Graphics/Menu Boxes/Tracker.bmp")
 MaskImage gTracker,255,0,255
 gBlackout=LoadImage("Graphics/Menu Boxes/Blackout.bmp")
 MaskImage gBlackout,255,0,255
End Function

;------------------------- TEXTURES -------------------------
.Textures
;variables
Global tVoid,tWire,tShaved
Global tHatBlack,tHatWhite
Global tCapBlack,tCapWhite
Global tCrowdEmpty,tCrowdHalf,tCrowdFull
Dim tCrowd(5)
Dim tVideo(15)
Dim tMouth(5)
Dim tEyes(5)
Dim tWrinkles(3)
Dim tHair(no_hairs)
Dim tFace(no_faces)
Dim tBody(no_bodies)
Dim tArms(no_arms)
Dim tLegs(no_legs)
Dim tGuitar(no_guitars)
;loading process
Function LoadTextures()
 ;crowds
 For count=1 To 4
  tCrowd(count)=LoadTexture("World/Crowds/Crowder0"+count+".png",4)
 Next
 tCrowdEmpty=LoadTexture("World/Crowds/Crowd_Empty.jpg")
 tCrowdHalf=LoadTexture("World/Crowds/Crowd_Half.jpg")
 tCrowdFull=LoadTexture("World/Crowds/Crowd_Full.jpg")
 tWire=LoadTexture("World/City/Wire.png",4)
 ;videos
 For count=0 To 5
  tVideo(count)=LoadTexture("World/Videos/Video0"+count+".jpg")
 Next
 ;6&7 are reserved for label logo
 tVideo(8)=CreateTexture(256,256)
 tVideo(9)=CreateTexture(256,256)
 ;speech
 For count=0 To 5
  tMouth(count)=LoadTexture("Costumes/Speech/Speak0"+count+".jpg")
 Next
 ;facial expressions
 tEyes(0)=LoadTexture("Costumes/Speech/Eyes_Angry.jpg")
 tEyes(1)=LoadTexture("Costumes/Speech/Eyes_Normal.jpg")
 tEyes(2)=LoadTexture("Costumes/Speech/Eyes_Happy.jpg")
 ;wrinkles
 For count=0 To 2
  tWrinkles(count)=LoadTexture("Costumes/Speech/Wrinkles0"+count+".jpg")
 Next
 ;costumes
 tVoid=LoadTexture("Costumes/Void.jpg")
 tShaved=LoadTexture("Costumes/Hair/Shaved.jpg")
 tHatBlack=LoadTexture("Costumes/Hats/Hat_Black.jpg")
 tHatWhite=LoadTexture("Costumes/Hats/Hat_White.jpg")
 tCapBlack=LoadTexture("Costumes/Hats/Cap_Black.jpg")
 tCapWhite=LoadTexture("Costumes/Hats/Cap_White.jpg")
 ;Hair Textures
 Loader("Please Wait","Loading faces...")
 For count=1 To no_hairs
  tHair(count)=LoadTexture("Costumes/Hair/Hair"+Dig$(count,10)+".jpg")
 Next
 ;Face Textures
 For count=1 To no_faces
  tFace(count)=LoadTexture("Costumes/Faces/Face"+Dig$(count,10)+".jpg")
 Next
 ;Body Textures
 Loader("Please Wait","Loading bodies...")
 For count=1 To no_bodies
  tBody(count)=LoadTexture("Costumes/Bodies/Body"+Dig$(count,10)+".jpg")
 Next
 ;Arm Textures
 Loader("Please Wait","Loading arms...")
 For count=1 To no_arms
  tArms(count)=LoadTexture("Costumes/Arms/Arm"+Dig$(count,10)+".jpg")
 Next
 ;Leg Textures
 Loader("Please Wait","Loading legs...")
 For count=1 To no_legs
  tLegs(count)=LoadTexture("Costumes/Legs/Legs"+Dig$(count,10)+".jpg")
 Next 
 ;Guitar Textures
 Loader("Please Wait","Loading instruments...")
 For count=1 To no_guitars
  tGuitar(count)=LoadTexture("Costumes/Guitars/Guitar"+Dig$(count,10)+".jpg")
 Next 
End Function

;------------------------- WORLD -------------------------
.World
Global world,stage,no_stages=11
Global wNorth#,wSouth#,wEast#,wWest#
Global wTop#,wBottom#
Global wStageX#,wStageY#,wStageZ#
Global no_crowders,wCrowd ;0=empty,1=poor,2=bustling,3=substantial,4=epic!
Global wVideo,wOutdoors,wPodium
Dim crowdY#(30)
Global vid,oldVid,photoTim

;CAMERA
Global cam,camFoc,camPivot,camPoint
Global camType,camSpeed#,camTim
Global camX#,camY#,camZ#
Global camTX#,camTY#,camTZ#
Dim camName$(15)
camName$(0)="Manual"
camName$(1)="Head & Shoulders"
camName$(2)="Over The Shoulder"
camName$(3)="Front Angle"
camName$(4)="Rear Angle"
camName$(5)="Low Angle"
camName$(6)="Side Angle"
camName$(7)="High Angle"
camName$(8)="Fan's View"
camName$(9)="Stage Specific"
camName$(10)="Spontaneous"
camName$(11)="Fade Away"
;lighting
Global wAtmos,no_atmos=12
Global light,lightPivot
Global lightX#,lightY#,lightZ#
Global lightAmbR,lightAmbG,lightAmbB
Global lightFogR,lightFogG,lightFogB
Global lightFogTR,lightFogTG,lightFogTB

;-------------------- TEXT ---------------------------------
.Texts
;demeanours
Dim textEyes$(5)
textEyes$(0)="Hostile"
textEyes$(1)="Neutral"
textEyes$(2)="Docile"
;roles
Dim textRole$(no_roles)
textRole$(0)="Backstage"
textRole$(1)="Vocalist"
textRole$(2)="Dancer"
textRole$(3)="Guitarist"
textRole$(4)="Drummer"
textRole$(5)="Keyboardist"
textRole$(6)="DJ"
;model FILENAMES
Dim textModel$(no_models)
textModel$(1)="Male_Gaunt"
textModel$(2)="Male_Slim"
textModel$(3)="Male_Baggy"
textModel$(4)="Male_BaggyTop"
textModel$(5)="Male_BigJaw"
textModel$(6)="Male_BigCheeks"
textModel$(7)="Male_Chunky"
textModel$(8)="Male_Fat"
textModel$(9)="Female_Slim"
textModel$(10)="Female_Skirt"
textModel$(11)="Female_Baggy"
textModel$(12)="Female_Chubby"
;build descriptions
Dim textBuild$(no_models)
textBuild$(1)="Gaunt"
textBuild$(2)="Tight Fit"
textBuild$(3)="Baggy Pants"
textBuild$(4)="Baggy Top"
textBuild$(5)="Big Jaw"
textBuild$(6)="Big Cheeks"
textBuild$(7)="Chunky"
textBuild$(8)="Fat"
textBuild$(9)="Female"
textBuild$(10)="Female (Skirt)"
textBuild$(11)="Female (Baggy)"
textBuild$(12)="Female (Chubby)"
;hair styles
Dim textHair$(no_hstyles)
textHair$(0)="Bald"
textHair$(1)="Shaved"
textHair$(2)="Balding"
textHair$(3)="Receding"
textHair$(4)="Normal"
textHair$(5)="Quiff"
textHair$(6)="Fringe"
textHair$(7)="Thick"
textHair$(8)="Afro"
textHair$(9)="Spikey"
textHair$(10)="Mohican"
textHair$(11)="Full"
textHair$(12)="Balding w/Ponytail"
textHair$(13)="Receding w/Ponytail"
textHair$(14)="Normal w/Ponytail"
textHair$(15)="Quiff w/Ponytail"
textHair$(16)="Fringe w/Ponytail"
textHair$(17)="Thick w/Ponytail"
textHair$(18)="Mohican w/Ponytail"
textHair$(19)="Balding w/Length"
textHair$(20)="Receding w/Length"
textHair$(21)="Normal w/Length"
textHair$(22)="Quiff w/Length"
textHair$(23)="Fringe w/Length"
textHair$(24)="Thick w/Length"
textHair$(25)="Mohican w/Length"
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
;specs
Dim textSpecs$(no_specs)
textSpecs$(0)="None"
textSpecs$(1)="Spectacles"
textSpecs$(2)="Coloured Specs"
textSpecs$(3)="Coloured Shades"
textSpecs$(4)="Solid Shades"
textSpecs$(5)="Dark Shades"
;MISC TEXTS
;performance styles
Dim textStyle$(no_styles)
textStyle$(0)="???"
textStyle$(1)="Pop (Slow)"
textStyle$(2)="Pop (Normal)"
textStyle$(3)="Pop (Fast)"
textStyle$(4)="Rap (Slow)"
textStyle$(5)="Rap (Normal)"
textStyle$(6)="Rap (Fast)"
textStyle$(7)="Rock (Slow)"
textStyle$(8)="Rock (Normal)"
textStyle$(9)="Rock (Fast)"
textStyle$(10)="Ballad (Slow)"
textStyle$(11)="Ballad (Normal)"
textStyle$(12)="Ballad (Fast)"
textStyle$(13)="Sexy (Slow)"
textStyle$(14)="Sexy (Normal)"
textStyle$(15)="Sexy (Fast)"
;formations
Dim textForm$(5)
textForm$(0)="Straight Line"
textForm$(1)="Staggered Line"
textForm$(2)="Arrow"
textForm$(3)="Diamond"
textForm$(4)="Traditional"
textForm$(5)="Duet"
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
;stages
Dim textStage$(15)
textStage$(0)="Office"
textStage$(1)="Radio Station"
textStage$(2)="City Streets"
textStage$(3)="Shopping Mall"
textStage$(4)="Bar"
textStage$(5)="Nightclub"
textStage$(6)="TV Show"
textStage$(7)="Concert Hall"
textStage$(8)="Wrestling Arena"
textStage$(9)="Stadium"
textStage$(10)="Festival"
textStage$(11)="Seaside Resort"
;atmospheres
Dim textAtmos$(12)
textAtmos$(0)="None"
textAtmos$(1)="Sky Blue"
textAtmos$(2)="Creamy"
textAtmos$(3)="Dark"
textAtmos$(4)="Overcast"
textAtmos$(5)="Bright"
textAtmos$(6)="Yellow"
textAtmos$(7)="Orange"
textAtmos$(8)="Red"
textAtmos$(9)="Purple"
textAtmos$(10)="Blue"
textAtmos$(11)="Green"
textAtmos$(12)="Random"
;GENDER ISSUES
Global g
Dim He$(2),Him$(2),His$(2)
He$(0)="He"
He$(1)="She"
He$(2)="They"
Him$(0)="him"
Him$(1)="her"
Him$(2)="them"
His$(0)="His"
His$(1)="Her"
His$(2)="Their"
;context issues
Dim We$(1),Were$(1),Our$(1),Us$(1)
Dim Are$(1),Artist$(1)
We$(0)="I"
We$(1)="We"
Were$(0)="I'm"
Were$(1)="We're"
Our$(0)="My"
Our$(1)="Our"
Us$(0)="me"
Us$(1)="us"
Are$(0)="is"
Are$(1)="are"
Artist$(0)="artist"
Artist$(1)="band"