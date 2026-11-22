;//////////////////////////////////////////////////////////////////////////////
;----------------------------- POPSCENE 2: VARIABLES --------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////
;------------------ STRUCTURE -------------------------
;//////////////////////////////////////////////////////
Global version=1
Global screen,oldScreen
Global screenAgenda ;0=playing, 1=editing, 2=recording, 3=recruiting, 4=photo shoot, 5=career initiation, 7=relationships
Global screenState ;-1=performing, 0=main menu, 1=play select, 2=edit select, 3=work select
Global screenCall,callX,callY
Global go,gotim
Global foc,subFoc
Global timer,keytim
Global file

;//////////////////////////////////////////////////////
;------------------- OPTIONS --------------------------
;//////////////////////////////////////////////////////
.Options
;constants
Global optPlayLim=10,optCharLim=153,optRosterLim=44
Global optAutoProduce=1
;display preferences
Global optGameRes=2,optMenuRes=2,optWindow=0
Global optFog=1,optShadows=1
Global optCrowdAnim=1
Global optEntourage=1 ;1=select 2, 2=all
Global optMusicLoad=0 ;0=load as needed, 1=pre-load
Global optGrid=1 ;0=list boxes, 1=grid of boxes

;//////////////////////////////////////////////////////
;------------------- PROGRESS -------------------------
;//////////////////////////////////////////////////////
.Progress
;slot status
Global slot
Dim slotActive(3)
Dim slotPreview(3)
slotActive(0)=1
;career status
Global targetSlot,gamInherit,gamScroll
Global game,gamChar,gamLeader,gamFormation
Global gamBank,gamNewBank,gamSales,gamPrice
Global gamMillionaire,gamAwards,gamFatality
Dim gamIncome(6),gamIncomePaid(6)
;schedule
Global gamDate,gamYear
Global gamMission,gamMissionAlbum
Global gamTarget,gamDeadline
Dim gamNegotiated(optCharLim)
Dim gamSchedule(50) ;1=performance, 2=charity, 3=tribute, 4=awards, 5=court
Dim gamVenue(50)
Dim gamAttendance(50)
Dim gamSet(50)
Dim gamPopResult(50)
Dim gamArtResult(50)
Dim gamResult(50)
Dim gamCourtChar(50)
Dim gamCourtTopic(50)
;1=changed tone, 2=changed band name, 3=changed album title, 4=changed formation
;11-24=changed song title, 31-36=recently left label
Dim gamAgreement(50)
;album library
Global gamAlbum
Dim albumProducing(10) ;track working on
Dim albumProduced(10) ;recently produced track
Dim albumRelease(10) ;1-14=single, 15=album 
Dim albumTitle$(10)
Dim albumSource(10) ;0=CD, 1+=MP3 pools
Dim albumState(10) ;0=undiscovered, 1=in progress, 2=released
Dim albumPopValue(10)
Dim albumArtValue(10) 
Dim albumSales(10) ;copies sold so far
Dim albumPhoto(10)
;song library
Dim songTitle$(10,15)
Dim songPop(10,15)
Dim songArt(10,15)
Dim songStyle(10,15)
Dim songTone(10,15) ;0=negative, 1=neutral, 2=positive, 3=instrumental
Dim songState(10,15) ;0=undiscovered, 1=ready, 2=released
Dim songPopValue(10,15)
Dim songArtValue(10,15)
Dim songSales(10,15) ;copies sold so far
Global changeX,changeY
;charts
Dim chartList(20)
Dim chartOldList(20)
Dim chartChar(50)
Dim chartTitle$(50)
Dim chartPopValue(50)
Dim chartArtValue(50)
Dim chartSales(50)
Dim chartRank(50)
Dim chartOldRank(50)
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
chartTim(3)=165
chartTim(2)=195
chartTim(1)=230
;hall of fame
Global hiInduct
Dim hiRank(10)
Dim hiChar(10),hiName$(10)
Dim hiPhoto(10),hiPhotoHeight#(10)
Dim hiPhotoR(10),hiPhotoG(10),hiPhotoB(10)
Dim hiWealth(10)
Dim hiPopularity(10)
Dim hiReputation(10)
Dim hiExperience(10)
Dim hiFed(10)
;negotiations
Global negChar,negStar,negVisitor
Global negSetting,negVariable,negEnemy
Global negTopic,negTim,negStage,negSubStage
Global negChunk,negWorth,negWorthStretch
Global negRoyaltyWorth,negRoyaltyStretch,negRoyaltyPayment
Global negChances,negVerdict,negInterest
Global negPayOff,negContract
Global negInitialPayOff,negInitialContract
Dim negRoyalties(3),negInitialRoyalties(3)
Global negDate,negVenue,negSet
Global negInitialDate,negInitialVenue,negInitialSet
Dim negVenueAvailable(20,50)
;news events
Global no_events
Dim eEvent(200)
Dim eChar(200)
Dim eFed(200)
Dim eFoc(200)
Dim eVariable(200)
Dim eCharged(200)
Dim eNewspaper(200)
Dim eBackground(200)
Dim eAdvert(200,2)
;peformance
Global songFoc,songPlay ;-1=winding down, 0=null, 1=playing
Dim songPlayed(15)
Global no_songs,no_performed
Global songIntro,songReactor,songTrigger
Global photoTim
;scoring
Global entPopScore,entPopShow,entPopReact,entPopTotal
Global entArtScore,entArtShow,entArtReact,entArtTotal
Global entNightPop,entNightArt,entNightTotal
;reviews
Global revPop,revArt,revTotal
Global revRouteA,revRouteB,revRouteC
;promos
Global promo,speaker
Global promoTopic,promoIntro,promoOutro
Global promoTim,promoWithdraw 
Dim promoReact(10)
Global lineA$,lineB$
Global greenLineA$,greenLineB$
Global redLineA$,redLineB$

;//////////////////////////////////////////////////////
;------------------- ROSTERS --------------------------
;//////////////////////////////////////////////////////
.Rosters
Global fed=1
Dim fedName$(6)
Dim fedBooker(6)
Dim fedBank(6)
Dim fedRoster(6,50)
Dim fedRank(10,optCharLim)
Dim fedSize(6)
Dim fedPopularity(6)
Dim fedReputation(6)
Dim fedOldPopularity(6)
Dim fedOldReputation(6)
Dim fedNewPopularity(6)
Dim fedNewReputation(6)
Dim fedLocked(6)
;peer rankings
Dim fedList(10)
Dim fedOldList(10)
Dim fedRanked(10)
Dim fedOldRanked(10)

;//////////////////////////////////////////////////////
;-------------------- PLAYERS -------------------------
;//////////////////////////////////////////////////////
.Players
;orientation
Global no_plays
Dim p(20)
Dim pFoc(20)
Dim pX#(20)
Dim pY#(20)
Dim pZ#(20)
Dim pA#(20)
;animation
Dim pSeq(20,1100)
Dim pState(20)
Dim pOldState(20)
Dim pAnim(20)
Dim pOldAnim(20)
Dim pAnimTim(20)
Dim pAnimSpeed#(20)
;appearance
Dim pChar(20)
Dim pRole(20)
Dim pLimb(20,50)
Dim pEyes(20)
Dim pOldEyes(20)
Dim pMouth(20)
Dim pSpeaking(20)
Dim pShadow(20,50)

;///////////////////////////////////////////////////////
;--------------------- CHARACTERS ----------------------
;///////////////////////////////////////////////////////
.Characters
Global no_chars=150
;profile
Dim charPhoto(optCharLim)
Dim charPhotoR(optCharLim)
Dim charPhotoG(optCharLim)
Dim charPhotoB(optCharLim)
Dim charName$(optCharLim)
Dim charBandName$(optCharLim)
Dim charBand(optCharLim)
Dim charRoster(optCharLim,6)
Dim charRole(optCharLim) ;0=backstage, 1=vocalist, 2=dancer, 3=guitarist
Dim charRelationship(optCharLim,optCharLim) ;-=enemy, +=friend
Dim charTradeReaction(optCharLim) ;-=negative, +=positive
;attributes
Dim charPopularity(optCharLim)
Dim charReputation(optCharLim)
Dim charAttitude(optCharLim)
Dim charHappiness(optCharLim)
Dim charProduce(optCharLim)
Dim charWriting(optCharLim)
Dim charPerform(optCharLim)
Dim charTalent(optCharLim)
Dim charOldPopularity(optCharLim)
Dim charOldReputation(optCharLim)
Dim charOldAttitude(optCharLim)
Dim charOldHappiness(optCharLim)
Dim charOldProduce(optCharLim)
Dim charOldWriting(optCharLim)
Dim charOldPerform(optCharLim)
Dim charOldTalent(optCharLim)
Dim charNewPopularity(optCharLim)
Dim charNewReputation(optCharLim)
Dim charNewAttitude(optCharLim)
Dim charNewHappiness(optCharLim)
Dim charNewProduce(optCharLim)
Dim charNewWriting(optCharLim)
Dim charNewPerform(optCharLim)
Dim charNewTalent(optCharLim)
;build
Dim charAge(optCharLim)
Dim charHeight(optCharLim)
Dim charBuild(optCharLim)
Dim charEyes(optCharLim)
Dim charHatStyle(optCharLim)
Dim charHat(optCharLim)
Dim charSpecs(optCharLim)
Dim charAccessory(optCharLim)
Dim charInstrument(optCharLim)
;clothing
Dim charHairStyle(optCharLim)
Dim charHair(optCharLim)
Dim charFace(optCharLim)
Dim charBeard(optCharLim)
Dim charBody(optCharLim)
Dim charArms(optCharLim)
Dim charHands(optCharLim)
Dim charShorts(optCharLim)
Dim charLegs(optCharLim)
Dim charShoes(optCharLim)
Dim charBaggy(optCharLim) ;0=tight, 1=baggy top, 2=baggy pants, 3=all baggy
;career status
Dim charFed(optCharLim)
Dim charExperience(optCharLim,6) ;0=player's band, 1-6=label
Dim charWorth(optCharLim)
Dim charContract(optCharLim)
Dim charRoyalties(optCharLim,3)
Dim charVacant(optCharLim)
Dim charOldVacant(optCharLim)
;1=demeanour, 2=costume, 3=hair, 4=dismissed, 5=imprisoned, 6=deteriorated, 7=role, 8=position
Dim charAgreement(optCharLim,50)
;handles
Dim charEvent(optCharLim)
Dim charRanked(optCharLim)
Dim charUpdated(optCharLim)
;editor
Global page,no_pages,no_boxes
Dim pageList(10)
Global editChar,editFed,editFoc,editModel
Global editScroll,editFilter=9,editPoints
Global editExamine,editClipboard
Dim editPointsY(5)
Global blockData,blockName,blockDemeanour
Global blockHair,blockCostume,blockRole
Global advice$,adviceX,adviceY
Global warning$,warnX,warnY
Global no_roles=6,no_formations=5,no_styles=9
Global no_accessories=7,no_hatstyles=9,no_specs=8
Global no_models=9,no_hairstyles=47
Global hatX#,hatY#,hatZ#
Global hatXA#,hatYA#,hatZA#
;stat pursuits
Dim statLevel(6)
statLevel(1)=30
statLevel(2)=50
statLevel(3)=70
statLevel(4)=85
statLevel(5)=100
statLevel(6)=100

;///////////////////////////////////////////////////////
;----------------------- WORLD -------------------------
;///////////////////////////////////////////////////////
.World
Global world,arenaLocation,no_stages=20
Global arenaAtmos ;0=indoors, 1=indoor with outdoor view, 2=outdoors
Global arenaStageX#,arenaStageY#,arenaStageZ#
Global arenaNorth#,arenaSouth#,arenaEast#,arenaWest#
Global arenaGround#,arenaCeiling#
Global no_crowders,arenaAttendance=100
Global meetX#,meetY#,meetZ#,meetA#
;videos
Dim videoScreen(10)
Dim videoOldScreen(10)
;crowd
Dim crowdSource#(200)
Dim crowdY#(200)
Dim crowdTY#(200)
;capacities
Dim arenaCapacity(no_stages)
arenaCapacity(0)=0
arenaCapacity(1)=0
arenaCapacity(2)=1000
arenaCapacity(3)=0
arenaCapacity(4)=1000
arenaCapacity(5)=2000
arenaCapacity(6)=2000
arenaCapacity(7)=2000
arenaCapacity(8)=2000
arenaCapacity(9)=2000
arenaCapacity(10)=2000
arenaCapacity(11)=2000
arenaCapacity(12)=2000
arenaCapacity(13)=5000
arenaCapacity(14)=5000
arenaCapacity(15)=5000
arenaCapacity(16)=5000
arenaCapacity(17)=10000
arenaCapacity(18)=10000
arenaCapacity(19)=20000
arenaCapacity(20)=20000
;camera 
Global cam,camPivot,dummy
Global camType,camFoc
Global camX#,camY#=75,camZ#
Global camTX#,camTY#,camTZ#
Global camOldX#,camOldY#,camOldZ#
Global camPivX#,camPivY#=100,camPivZ#
Global camPivTX#,camPivTY#,camPivTZ#
Global camAccel,camPivAccel
Global camMouseX#,camMouseY#
;smooth co-ordination
Global speedX#,speedY#,speedZ#
Global centreX#,centreY#,centreZ#
;lighting
Global light,lightPivot
Global lightR#,lightG#,lightB#
Global lightTR#,lightTG#,lightTB#
Global ambR#=100,ambG#=100,ambB#=100
Global ambTR#,ambTG#,ambTB#
Global atmosR#=100,atmosG#=100,atmosB#=100
Global atmosTR#,atmosTG#,atmosTB#

;///////////////////////////////////////////////////////
;----------------------- SOUND -------------------------
;///////////////////////////////////////////////////////
.Sound
;music
Dim sSong(15)
Global chTheme,chSong,songVol#
Global sTheme=LoadSound("Music/Theme.wav")
;effects
Global sMenuBrowse=LoadSound("Sound/Browse.wav")
Global sMenuSelect=LoadSound("Sound/Select.wav")
Global sMenuGo=LoadSound("Sound/Confirm.wav")
Global sMenuBack=LoadSound("Sound/Cancel.wav")
Global sVoid=LoadSound("Sound/Void.wav")
Global sCamera=LoadSound("Sound/Camera.wav")
Global sPaper=LoadSound("Sound/Paper.wav")
Global sCash=LoadSound("Sound/Cash.wav")
Global sTrash=LoadSound("Sound/Trash.wav")
Global sProduce=LoadSound("Sound/Produce.wav")
Global sSwing=LoadSound("Sound/Swing.wav")
;crowd
Global chCrowd,chAtmos
Global crowdVol#,crowdVolTarget#
Global crowdPitch#,crowdPitchTarget#
Global sCrowd=LoadSound("Sound/Audience/Loop.wav")
Global sWelcome=LoadSound("Sound/Audience/Welcome.wav")
Dim sPopReact(5),sArtReact(5)
For count=1 To 5
 sPopReact(count)=LoadSound("Sound/Audience/PopReact0"+count+".wav")
 sArtReact(count)=LoadSound("Sound/Audience/ArtReact0"+count+".wav")
Next
;count MP3 pools
Global no_pools=0
Repeat 
 folder=ReadDir(CurrentDir$()+"Music/MP3 Pool "+Dig$(no_pools+1,10))+"/"
  If folder>0 Then no_pools=no_pools+1
 CloseDir(folder)
Until folder=0

;///////////////////////////////////////////////////////
;--------------------- GRAPHICS ------------------------
;///////////////////////////////////////////////////////
.Images
;variables
Dim font(20)
Dim fontNews(20)
Dim fontStat(10)
Dim fontCover(10)
Dim gLogo(3)
Dim gMenu(20)
Dim gScroll(4)
Dim gStat(20)
Dim gLabel(10),gLabelDark(10)
Dim gPopRating(5),gArtRating(5)
Dim gTone(5)
Dim gRoyalties(5)
Dim gMonth(30)
Dim gEvent(10)
Dim gVenue(30)
Global gBackground,gMDickie
Global gCursor,gCrown,gDisc
Global gCrosshair,gAdvisory,gAbsent
Global gMenuHighlight,gToneHighlight
Global gTrackHighlight,gTrackBlackout
Global gHistory,gDateHighlight
Global gMagazine,gPressPhoto
Global gNewspaper,gReport
Global gChartNew,gChartStatic
Global gChartUp,gChartDown
Dim gNewsIdentity(5)
Dim gNewsScene(13)
Dim gNewsAdvert(10)
;LOADING PROCESS
Function LoadImages()
 ;main font
 size=12
 For count=0 To 16
  font(count)=LoadFont("Eurostile Bold.ttf",size,0,0,0)
  size=size+1
  If count=1 Then size=size+1
 Next 
 ;news font (3=news, 8=promo, 10=headline)
 fontNews(0)=LoadFont("Times New Roman",12,0,0,0)
 size=15
 For count=1 To 11
  fontNews(count)=LoadFont("Times New Roman",size,1,0,0)
  size=size+3
 Next 
 ;stat font
 fontStat(0)=LoadFont("Tahoma.ttf",13,0,0,0)
 fontStat(1)=LoadFont("Tahoma.ttf",16,1,0,0)
 fontStat(2)=LoadFont("Tahoma.ttf",20,1,0,0)
 fontStat(3)=LoadFont("Tahoma.ttf",24,1,0,0)
 fontStat(4)=LoadFont("Tahoma.ttf",28,1,0,0)
 fontStat(5)=LoadFont("Tahoma.ttf",32,1,0,0)
 fontStat(6)=LoadFont("Tahoma.ttf",36,1,0,0) 
 ;album cover font
 size=10
 For count=0 To 10
  fontCover(count)=LoadFont("Comic Book Normal.ttf",size,0,0,0)
  size=size+5
 Next
 ;background
 gBackground=LoadImage("Graphics/Background.png")
 MaskImage gBackground,255,0,255
 ResizeImage gBackground,GraphicsWidth(),GraphicsHeight()
 ;logos
 gLogo(1)=LoadImage("Graphics/Logo01.png")
 MaskImage gLogo(1),255,255,255
 gLogo(2)=LoadImage("Graphics/Logo02.png")
 MaskImage gLogo(2),255,0,255
 gMDickie=LoadImage("Graphics/MDickie.png")
 MaskImage gMDickie,255,0,255
 ;menu boxes
 For count=0 To 10
  gMenu(count)=LoadImage("Graphics/Menus/Menu"+Dig$(count,10)+".png")
  MaskImage gMenu(count),255,0,255
 Next
 gMenuHighlight=LoadImage("Graphics/Menus/Menu Highlighter.png")
 MaskImage gMenuHighlight,255,0,255
 ;scrollers
 For count=1 To 4
  gScroll(count)=LoadImage("Graphics/Menus/Scroll"+Dig$(count,10)+".png")
  MaskImage gScroll(count),255,0,255
 Next
 ;stat headers
 For count=1 To 9
  gStat(count)=LoadImage("Graphics/Menus/Stat"+Dig$(count,10)+".png")
  MaskImage gStat(count),255,255,255
 Next 
 ;playlist icons
 gTrackHighlight=LoadImage("Graphics/Menus/Track Highlighter.png")
 MaskImage gTrackHighlight,255,0,255
 gTrackBlackout=LoadImage("Graphics/Menus/Track Blackout.png")
 MaskImage gTrackBlackout,255,0,255
 For count=1 To 5
  gPopRating(count)=LoadImage("Graphics/Ratings/Pop"+Dig$(count,10)+".png")
  MaskImage gPopRating(count),255,0,255
 Next
 For count=1 To 5
  gArtRating(count)=LoadImage("Graphics/Ratings/Art"+Dig$(count,10)+".png")
  MaskImage gArtRating(count),255,0,255
 Next
 For count=0 To 4
  gTone(count)=LoadImage("Graphics/Ratings/Tone"+Dig$(count,10)+".png")
  MaskImage gTone(count),255,0,255
 Next
 gToneHighlight=LoadImage("Graphics/Ratings/Tone Highlighter.png")
 MaskImage gToneHighlight,255,0,255
 ;chart icons
 gChartNew=LoadImage("Graphics/Ratings/New.png")
 MaskImage gChartNew,255,0,255
 gChartStatic=LoadImage("Graphics/Ratings/Static.png")
 MaskImage gChartStatic,255,0,255
 gChartUp=LoadImage("Graphics/Ratings/Up.png")
 MaskImage gChartUp,255,0,255
 gChartDown=LoadImage("Graphics/Ratings/Down.png")
 MaskImage gChartDown,255,0,255
 ;royalty icons
 For count=1 To 3
  gRoyalties(count)=LoadImage("Graphics/Royalties"+Dig$(count,10)+".png")
  MaskImage gRoyalties(count),255,0,255
 Next
 ;misc icons
 gCursor=LoadImage("Graphics/Cursor.png")
 MaskImage gCursor,255,0,255
 gCrown=LoadImage("Graphics/Crown.png")
 MaskImage gCrown,255,0,255
 gDisc=LoadImage("Graphics/Disc.png")
 MaskImage gDisc,255,0,255
 gCrosshair=LoadImage("Graphics/Crosshair.png")
 MaskImage gCrosshair,255,0,255
 gAdvisory=LoadImage("Graphics/Advisory.png")
 MaskImage gAdvisory,255,0,255
 gAbsent=LoadImage("Graphics/Absent.png")
 MaskImage gAbsent,255,0,255
 ;labels
 For count=1 To 6
  gLabel(count)=LoadImage("Graphics/Labels/Label"+Dig$(count,10)+".png")
  MaskImage gLabel(count),255,255,255
  gLabelDark(count)=LoadImage("Graphics/Labels/Faded"+Dig$(count,10)+".png")
  MaskImage gLabelDark(count),255,0,255
 Next
 ;calendar
 gDateHighlight=LoadImage("Graphics/Calendar/Highlight.png")
 MaskImage gDateHighlight,255,0,255
 gHistory=LoadImage("Graphics/Calendar/History.png")
 MaskImage gHistory,255,0,255 
 For count=1 To 2
  gMonth(count)=LoadImage("Graphics/Calendar/Month0"+count+".png")
  MaskImage gMonth(count),255,0,255
 Next
 For count=0 To 5
  gEvent(count)=LoadImage("Graphics/Calendar/Event0"+count+".png")
  MaskImage gEvent(count),255,0,255
 Next
 ;venues
 For count=1 To 20
  gVenue(count)=LoadImage("Graphics/Calendar/Venue"+Dig$(count,10)+".png")
  MaskImage gVenue(count),255,0,255
 Next
 ;articles
 gMagazine=LoadImage("Graphics/Articles/Magazine.png")
 MaskImage gMagazine,255,0,255
 gNewspaper=LoadImage("Graphics/Articles/Newspaper.png")
 MaskImage gNewspaper,255,0,255
 ;newspaper detail
 For count=1 To 1
  gNewsIdentity(count)=LoadImage("Graphics/Articles/Identity"+Dig$(count,10)+".JPG")
  MaskImage gNewsIdentity(count),255,0,255
 Next
 For count=1 To 12
  gNewsScene(count)=LoadImage("Graphics/Articles/Scene"+Dig$(count,10)+".JPG")
  MaskImage gNewsScene(count),255,0,255
 Next
 For count=1 To 9
  gNewsAdvert(count)=LoadImage("Graphics/Articles/Advert"+Dig$(count,10)+".JPG")
  MaskImage gNewsAdvert(count),255,0,255
 Next
End Function

;///////////////////////////////////////////////////////
;--------------------- TEXTURES ------------------------
;///////////////////////////////////////////////////////
.Textures
;count hat textures
Global no_hats=0
folder=ReadDir(CurrentDir$()+"Characters/Headwear/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,3))
  If FileType(CurrentDir$()+"Characters/Headwear/"+filename$)=1 And namer$="HAT" And no_hats<200 Then no_hats=no_hats+1
 Until filename$=""
CloseDir(folder)
;count guitar textures
Global no_guitars=0
folder=ReadDir(CurrentDir$()+"Characters/Guitars/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,6))
  If FileType(CurrentDir$()+"Characters/Guitars/"+filename$)=1 And namer$="GUITAR" And no_guitars<200 Then no_guitars=no_guitars+1
 Until filename$=""
CloseDir(folder)
;count hair textures
Global no_hairs=0
folder=ReadDir(CurrentDir$()+"Characters/Hair/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,4))
  If FileType(CurrentDir$()+"Characters/Hair/"+filename$)=1 And namer$="HAIR" And no_hairs<200 Then no_hairs=no_hairs+1
 Until filename$=""
CloseDir(folder)
;count face textures
Global no_faces=0
folder=ReadDir(CurrentDir$()+"Characters/Faces/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,4))
  If FileType(CurrentDir$()+"Characters/Faces/"+filename$)=1 And namer$="FACE" And no_faces<200 Then no_faces=no_faces+1
 Until filename$=""
CloseDir(folder)
;count beard textures
Global no_beards=0
folder=ReadDir(CurrentDir$()+"Characters/Beards/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,5))
  If FileType(CurrentDir$()+"Characters/Beards/"+filename$)=1 And namer$="BEARD" Then no_beards=no_beards+1
 Until filename$=""
CloseDir(folder)
;count body textures
Global no_bodies=0
folder=ReadDir(CurrentDir$()+"Characters/Bodies/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,4))
  If FileType(CurrentDir$()+"Characters/Bodies/"+filename$)=1 And namer$="BODY" And no_bodies<200 Then no_bodies=no_bodies+1
 Until filename$=""
CloseDir(folder)
;count arm textures
Global no_arms=0
folder=ReadDir(CurrentDir$()+"Characters/Arms/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,3))
  If FileType(CurrentDir$()+"Characters/Arms/"+filename$)=1 And namer$="ARM" And no_arms<200 Then no_arms=no_arms+1
 Until filename$=""
CloseDir(folder)
;count hand textures
Global no_hands=0
folder=ReadDir(CurrentDir$()+"Characters/Hands/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,5))
  If FileType(CurrentDir$()+"Characters/Hands/"+filename$)=1 And namer$="HANDS" Then no_hands=no_hands+1
 Until filename$=""
CloseDir(folder)
;count leg textures
Global no_legs=0
folder=ReadDir(CurrentDir$()+"Characters/Legs/")
 Repeat
  filename$=NextFile$(folder)
  namer$=Upper$(Left$(filename$,4))
  If FileType(CurrentDir$()+"Characters/Legs/"+filename$)=1 And namer$="LEGS" And no_legs<200 Then no_legs=no_legs+1
 Until filename$=""
CloseDir(folder)
;world variables
Dim tCrowd(5)
Dim tVideo(20)
Dim tPlant(5)
Global tGirder,tFence
Global tScreen,tScreenOverlay
;costume variables
Global tEars,tPony
Dim tEyes(3)
Dim tMouth(5)
Dim tSpecs(3)
Dim tHat(no_hats),tHatAccess(no_hats)
Dim tGuitar(no_guitars),tGuitarAccess(no_guitars)
Dim tShaved(10),tBeard(no_beards)
Dim tHair(no_hairs),tHairAccess(no_hairs)
Dim tFace(no_faces),tFaceType(no_faces),tFaceAccess(no_faces)
Dim tBody(no_bodies),tBodyType(no_bodies),tBodyAccess(no_bodies)
Dim tArm(no_arms),tArmType(no_arms),tArmAccess(no_arms)
Dim tHands(no_hands),tHandType(no_hands),tHandsAccess(no_hands)
Dim tLegs(no_legs),tLegType(no_legs),tLegsAccess(no_legs)
Dim tLegs(200),tLegType(200),tLegsAccess(200)
Dim tBodyShade(100),tBodyShadeAccess(100)
Dim tArmShade(100),tArmShadeAccess(100)
Dim tHandShade(100),tHandShadeAccess(100)
Dim tLegShade(100),tLegShadeAccess(100)
;LOADING PROCESS
Function LoadTextures()
 Loader("Please Wait","Loading Textures")
 ;world
 For count=1 To 5
  tCrowd(count)=LoadTexture("World/Sprites/Crowd0"+count+".png",4)
 Next
 For count=1 To 3
  tPlant(count)=LoadTexture("World/Sprites/Plant0"+count+".png",4)
 Next
 tGirder=LoadTexture("World/Sprites/Girder.png",4)
 tFence=LoadTexture("World/Sprites/Fence.png",4)
 ;videos
 tScreen=LoadTexture("World/Videos/Screen.JPG")
 tScreenOverlay=LoadTexture("World/Videos/Overlay.png")
 For count=0 To 5
  tVideo(count)=LoadTexture("World/Videos/Video0"+count+".JPG")
 Next
 tVideo(10)=CreateTexture(512,256) ;live footage 
 tVideo(11)=CreateTexture(512,256) ;static shot 1
 tVideo(12)=CreateTexture(512,256) ;static shot 2
 ;facial expressions
 ;Loader("Please Wait","Loading Expressions")
 tEars=LoadTexture("Characters/Expressions/Ears.JPG")
 For count=1 To 3
  tEyes(count)=LoadTexture("Characters/Expressions/Eyes0"+count+".JPG")
 Next
 For count=0 To 5
  tMouth(count)=LoadTexture("Characters/Expressions/Mouth0"+count+".JPG")
 Next
 ;costume variations
 Loader("Please Wait","Loading Accessories") 
 For count=1 To no_hats
  tHat(count)=LoadTexture("Characters/Headwear/Hat"+Dig$(count,10)+".JPG")
 Next
 For count=1 To 3
  tSpecs(count)=LoadTexture("Characters/Accessories/Specs"+Dig$(count,10)+".JPG")
 Next
 For count=1 To no_guitars
  tGuitar(count)=LoadTexture("Characters/Guitars/Guitar"+Dig$(count,10)+".JPG")
 Next
 Loader("Please Wait","Loading Hair")
 tPony=LoadTexture("Characters/Hair/Pony.JPG") 
 For count=1 To 6
  tShaved(count)=LoadTexture("Characters/Hair/Shaved"+Dig$(count,10)+".JPG")
 Next
 For count=1 To no_hairs
  tHair(count)=LoadTexture("Characters/Hair/Hair"+Dig$(count,10)+".JPG")
 Next
 For count=1 To no_beards
  tBeard(count)=LoadTexture("Characters/Beards/Beard"+Dig$(count,10)+".JPG")
 Next
 Loader("Please Wait","Loading Faces")
 For count=1 To no_faces
  ;Loader("Please Wait","Loading Face "+Dig$(count,10)+" of "+no_faces)
  tFaceType(count)=0
  For scan=1 To 3
   If FileType("Characters/Faces/Face"+Dig$(count,10)+" ("+scan+").JPG")=1 Then tFaceType(count)=scan
  Next
  tFace(count)=LoadTexture("Characters/Faces/Face"+Dig$(count,10)+""+TextureAffix$(tFaceType(count))+".JPG")
 Next
 Loader("Please Wait","Loading Bodies")
 For count=1 To no_bodies
  ;Loader("Please Wait","Loading Body "+Dig$(count,10)+" of "+no_bodies)
  tBodyType(count)=0
  For scan=1 To 100
   If FileType("Characters/Bodies/Body"+Dig$(count,10)+" ("+scan+").JPG")=1 Then tBodyType(count)=scan
  Next
  tBody(count)=LoadTexture("Characters/Bodies/Body"+Dig$(count,10)+""+TextureAffix$(tBodyType(count))+".JPG")
 Next
 Loader("Please Wait","Loading Arms")
 For count=1 To no_arms
  ;Loader("Please Wait","Loading Arm "+Dig$(count,10)+" of "+no_arms)
  tArmType(count)=0
  For scan=1 To 100
   If FileType("Characters/Arms/Arm"+Dig$(count,10)+" ("+scan+").JPG")=1 Then tArmType(count)=scan
  Next
  tArm(count)=LoadTexture("Characters/Arms/Arm"+Dig$(count,10)+""+TextureAffix$(tArmType(count))+".JPG")
 Next
 Loader("Please Wait","Loading Hands")
 For count=1 To no_hands
  tHandType(count)=0
  For scan=1 To 100
   If FileType("Characters/Hands/Hands"+Dig$(count,10)+" ("+scan+").JPG")=1 Then tHandType(count)=scan
  Next
  tHands(count)=LoadTexture("Characters/Hands/Hands"+Dig$(count,10)+""+TextureAffix$(tHandType(count))+".JPG")
 Next 
 Loader("Please Wait","Loading Legs")
 For count=1 To no_legs
  ;Loader("Please Wait","Loading Legs "+Dig$(count,10)+" of "+no_legs)
  tLegType(count)=0
  For scan=1 To 100
   If FileType("Characters/Legs/Legs"+Dig$(count,10)+" ("+scan+").JPG")=1 Then tLegType(count)=scan
  Next
  tLegs(count)=LoadTexture("Characters/Legs/Legs"+Dig$(count,10)+""+TextureAffix$(tLegType(count))+".JPG")
 Next
 ;racial shades
 Loader("Please Wait","Loading Shades")
 For count=1 To 100
  tBodyShade(count)=LoadTexture("Characters/Bodies/Shading/Body"+Dig$(count,10)+".png") 
  tArmShade(count)=LoadTexture("Characters/Arms/Shading/Arm"+Dig$(count,10)+".png") 
  tHandShade(count)=LoadTexture("Characters/Hands/Shading/Hands"+Dig$(count,10)+".JPG")
  tLegShade(count)=LoadTexture("Characters/Legs/Shading/Legs"+Dig$(count,10)+".png") 
 Next
End Function

;RESTORE TEXTURES
Function RestoreTextures()
 For count=1 To no_hats
  If tHat(count)>0 And tHatAccess(count)>0
   FreeTexture tHat(count)
   tHat(count)=LoadTexture("Characters/Headwear/Hat"+Dig$(count,10)+".JPG")
  EndIf
 Next
 For count=1 To no_guitars
  If tGuitar(count)>0 And tGuitarAccess(count)>0
   FreeTexture tGuitar(count)
   tGuitar(count)=LoadTexture("Characters/Guitars/Guitar"+Dig$(count,10)+".JPG")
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
 For count=1 To no_bodies
  If tBody(count)>0 And tBodyAccess(count)>0
   FreeTexture tBody(count)
   tBody(count)=LoadTexture("Characters/Bodies/Body"+Dig$(count,10)+""+TextureAffix$(tBodyType(count))+".JPG")
  EndIf
 Next
 For count=1 To no_arms
  If tArm(count)>0 And tArmAccess(count)>0
   FreeTexture tArm(count)
   tArm(count)=LoadTexture("Characters/Arms/Arm"+Dig$(count,10)+""+TextureAffix$(tArmType(count))+".JPG")
  EndIf
 Next
 For count=1 To no_hands
  If tHands(count)>0 And tHandsAccess(count)>0
   FreeTexture tHands(count)
   tHands(count)=LoadTexture("Characters/Hands/Hands"+Dig$(count,10)+""+TextureAffix$(tHandType(count))+".JPG")
  EndIf
 Next
 For count=1 To no_legs
  If tLegs(count)>0 And tLegsAccess(count)>0
   FreeTexture tLegs(count)
   tLegs(count)=LoadTexture("Characters/Legs/Legs"+Dig$(count,10)+""+TextureAffix$(tLegType(count))+".JPG")
  EndIf
 Next
 For count=1 To 100
  If tBodyShade(count)>0 And tBodyShadeAccess(count)>0
   FreeTexture tBodyShade(count)
   tBodyShade(count)=LoadTexture("Characters/Bodies/Shading/Body"+Dig$(count,10)+".png") 
  EndIf
  If tArmShade(count)>0 And tArmShadeAccess(count)>0
   FreeTexture tArmShade(count)
   tArmShade(count)=LoadTexture("Characters/Arms/Shading/Arm"+Dig$(count,10)+".png") 
  EndIf
  If tHandShade(count)>0 And tHandShadeAccess(count)>0
   FreeTexture tHandShade(count)
   tHandShade(count)=LoadTexture("Characters/Hands/Shading/Hands"+Dig$(count,10)+".JPG") 
  EndIf
  If tLegShade(count)>0 And tLegShadeAccess(count)>0
   FreeTexture tLegShade(count)
   tLegShade(count)=LoadTexture("Characters/Legs/Shading/Legs"+Dig$(count,10)+".png") 
  EndIf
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
 For count=1 To no_guitars
  tGuitarAccess(count)=0
 Next
 For count=1 To no_hats
  tHatAccess(count)=0
 Next
 For count=1 To no_hairs
  tHairAccess(count)=0
 Next
 For count=1 To no_faces
  tFaceAccess(count)=0
 Next
 For count=1 To no_bodies
  tBodyAccess(count)=0
 Next
 For count=1 To no_arms
  tArmAccess(count)=0
 Next
 For count=1 To no_hands
  tHandsAccess(count)=0
 Next
 For count=1 To no_legs
  tLegsAccess(count)=0
 Next
 ;racial shades
 For count=1 To 100
  tBodyShadeAccess(count)=0
  tArmShadeAccess(count)=0
  tHandShadeAccess(count)=0
  tLegShadeAccess(count)=0
 Next
End Function