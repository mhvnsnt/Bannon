;//////////////////////////////////////////////////////////////////////////////
;-------------------------- GRASS ROOTS: VARIABLES ----------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////
;------------------ STRUCTURE -------------------------
;//////////////////////////////////////////////////////
Global screen,oldScreen
Global screenSource ;0=editing, 1=pre-match, 2=mid-match, 3=adventure
Global screenAgenda ;0=playing, 1=editing, 2=trading, 3=training, 4=initiation
Global screenCall,callX,callY
Global go,gotim,tester
Global foc,subfoc
Global timer,keytim
Global filein,fileout
Global saver,loader
;frame rating
Dim frameRate(5)
frameRate(1)=60
frameRate(2)=65
frameRate(3)=70
frameRate(4)=75

;//////////////////////////////////////////////////////
;------------------- PROGRESS -------------------------
;//////////////////////////////////////////////////////
.Progress
Global game ;0=exhibition, 1=career
Global gamChar=1,gamTeam=1,gamPoints
Global gamSource=3,gamTarget,gamLastTarget
Global gamHost,gamPromo
Global gamVenue,gamAtmos,gamBall
Dim gamBlocked(20) ;blocked from accessing area?
Dim gamConquest(20) ;-1=lost, 0=unvisited, 1=won
Dim gamNeglect(20)
Dim gamStory(20,50) ;storyline used in area?
Dim gamRecruit(200)
Global gamWeek,gamMonth,gamYear
Global gamMatches,gamWins,gamGoals 
Global gamAdvanced,gamComplete
;variables (1=changed kit, 2=changed formation   100+=next territory)
Global gamVariable,gamOldVariable
Dim gamAreaVariable(20) ;1=violence, 2=close
;meetings
Global negTopic=1,negSubTopic
Global negChar=2,negVariable
Global negTim,negResponse,negVerdict
;hall of fame
Global hiInduct
Dim hiChar(10)
Dim hiPhoto(10)
Dim hiName$(10)
Dim hiConquest(10)
Dim hiMatches(10)
Dim hiWins(10)
Dim hiGoals(10)
Dim hiRoster(10)

;//////////////////////////////////////////////////////
;----------------- MAP STRUCTURE ----------------------
;//////////////////////////////////////////////////////
.Map
Dim mapName$(20)
Dim mapX(20),mapY(20)
Dim mapWidth(20),mapHeight(20)
Dim mapRoute(20,8) ;1=N, 2=NE, 3=E, 4=SE, 5=S, 6=SW, 7=W, 8=NW
Dim mapVenue(20,4)
;1. canada
n=1 : mapName$(n)="Canada"
mapX(n)=-281 : mapY(n)=-145
mapWidth(n)=228 : mapHeight(n)=114
mapRoute(n,1)=0 : mapRoute(n,2)=2 : mapRoute(n,3)=2 : mapRoute(n,4)=0
mapRoute(n,5)=6 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=0
mapVenue(n,1)=3 : mapVenue(n,2)=5 : mapVenue(n,3)=10 : mapVenue(n,4)=13
;2. greenland
n=2 : mapName$(n)="Greenland"
mapX(n)=-127 : mapY(n)=-172
mapWidth(n)=144 : mapHeight(n)=73
mapRoute(n,1)=0 : mapRoute(n,2)=0 : mapRoute(n,3)=4 : mapRoute(n,4)=3
mapRoute(n,5)=3 : mapRoute(n,6)=1 : mapRoute(n,7)=1 : mapRoute(n,8)=0
mapVenue(n,1)=3 : mapVenue(n,2)=4 : mapVenue(n,3)=10 : mapVenue(n,4)=13
;3. england
n=3 : mapName$(n)="England"
mapX(n)=-61 : mapY(n)=-123
mapWidth(n)=35 : mapHeight(n)=35
mapRoute(n,1)=2 : mapRoute(n,2)=4 : mapRoute(n,3)=8 : mapRoute(n,4)=7
mapRoute(n,5)=7 : mapRoute(n,6)=0 : mapRoute(n,7)=2 : mapRoute(n,8)=2
mapVenue(n,1)=2 : mapVenue(n,2)=5 : mapVenue(n,3)=9 : mapVenue(n,4)=10
;4. sweden
n=4 : mapName$(n)="Sweden"
mapX(n)=-6 : mapY(n)=-157
mapWidth(n)=64 : mapHeight(n)=79
mapRoute(n,1)=0 : mapRoute(n,2)=0 : mapRoute(n,3)=5 : mapRoute(n,4)=5
mapRoute(n,5)=8 : mapRoute(n,6)=7 : mapRoute(n,7)=3 : mapRoute(n,8)=2
mapVenue(n,1)=2 : mapVenue(n,2)=5 : mapVenue(n,3)=10 : mapVenue(n,4)=13
;5. russia
n=5 : mapName$(n)="Russia"
mapX(n)=173 : mapY(n)=-139
mapWidth(n)=321 : mapHeight(n)=121
mapRoute(n,1)=0 : mapRoute(n,2)=0 : mapRoute(n,3)=11 : mapRoute(n,4)=10
mapRoute(n,5)=9 : mapRoute(n,6)=8 : mapRoute(n,7)=4 : mapRoute(n,8)=0
mapVenue(n,1)=3 : mapVenue(n,2)=4 : mapVenue(n,3)=9 : mapVenue(n,4)=13
;6. USA
n=6 : mapName$(n)="America"
mapX(n)=-296 : mapY(n)=-79
mapWidth(n)=162 : mapHeight(n)=83
mapRoute(n,1)=1 : mapRoute(n,2)=1 : mapRoute(n,3)=0 : mapRoute(n,4)=0
mapRoute(n,5)=12 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=0
mapVenue(n,1)=5 : mapVenue(n,2)=9 : mapVenue(n,3)=10 : mapVenue(n,4)=11
;7. italy
n=7 : mapName$(n)="Italy"
mapX(n)=-41 : mapY(n)=-91
mapWidth(n)=80 : mapHeight(n)=54
mapRoute(n,1)=3 : mapRoute(n,2)=4 : mapRoute(n,3)=8 : mapRoute(n,4)=14
mapRoute(n,5)=13 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=3
mapVenue(n,1)=3 : mapVenue(n,2)=8 : mapVenue(n,3)=10 : mapVenue(n,4)=11
;8. germany
n=8 : mapName$(n)="Germany"
mapX(n)=7 : mapY(n)=-99
mapWidth(n)=86 : mapHeight(n)=71
mapRoute(n,1)=4 : mapRoute(n,2)=5 : mapRoute(n,3)=5 : mapRoute(n,4)=9
mapRoute(n,5)=14 : mapRoute(n,6)=13 : mapRoute(n,7)=7 : mapRoute(n,8)=3
mapVenue(n,1)=2 : mapVenue(n,2)=5 : mapVenue(n,3)=9 : mapVenue(n,4)=10
;9. israel
n=9 : mapName$(n)="Israel"
mapX(n)=92 : mapY(n)=-56
mapWidth(n)=155 : mapHeight(n)=126
mapRoute(n,1)=5 : mapRoute(n,2)=5 : mapRoute(n,3)=10 : mapRoute(n,4)=15
mapRoute(n,5)=14 : mapRoute(n,6)=14 : mapRoute(n,7)=8 : mapRoute(n,8)=8
mapVenue(n,1)=4 : mapVenue(n,2)=8 : mapVenue(n,3)=11 : mapVenue(n,4)=12
;10. china
n=10 : mapName$(n)="China"
mapX(n)=220 : mapY(n)=-68
mapWidth(n)=157 : mapHeight(n)=115
mapRoute(n,1)=5 : mapRoute(n,2)=5 : mapRoute(n,3)=11 : mapRoute(n,4)=19
mapRoute(n,5)=15 : mapRoute(n,6)=15 : mapRoute(n,7)=9 : mapRoute(n,8)=5
mapVenue(n,1)=3 : mapVenue(n,2)=4 : mapVenue(n,3)=8 : mapVenue(n,4)=12
;11. japan
n=11 : mapName$(n)="Japan"
mapX(n)=313 : mapY(n)=-79
mapWidth(n)=28 : mapHeight(n)=52
mapRoute(n,1)=5 : mapRoute(n,2)=0 : mapRoute(n,3)=0 : mapRoute(n,4)=0
mapRoute(n,5)=19 : mapRoute(n,6)=10 : mapRoute(n,7)=10 : mapRoute(n,8)=5
mapVenue(n,1)=5 : mapVenue(n,2)=9 : mapVenue(n,3)=10 : mapVenue(n,4)=11
;12. mexico
n=12 : mapName$(n)="Mexico"
mapX(n)=-300 : mapY(n)=-26
mapWidth(n)=147 : mapHeight(n)=86
mapRoute(n,1)=6 : mapRoute(n,2)=0 : mapRoute(n,3)=0 : mapRoute(n,4)=17
mapRoute(n,5)=16 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=0
mapVenue(n,1)=4 : mapVenue(n,2)=9 : mapVenue(n,3)=11 : mapVenue(n,4)=12
;13. nigeria
n=13 : mapName$(n)="Nigeria"
mapX(n)=-58 : mapY(n)=-17
mapWidth(n)=102 : mapHeight(n)=109
mapRoute(n,1)=7 : mapRoute(n,2)=8 : mapRoute(n,3)=14 : mapRoute(n,4)=18
mapRoute(n,5)=18 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=0
mapVenue(n,1)=3 : mapVenue(n,2)=8 : mapVenue(n,3)=11 : mapVenue(n,4)=12
;14. egypt
n=14 : mapName$(n)="Egypt"
mapX(n)=32 : mapY(n)=-6
mapWidth(n)=125 : mapHeight(n)=106
mapRoute(n,1)=8 : mapRoute(n,2)=9 : mapRoute(n,3)=9 : mapRoute(n,4)=0
mapRoute(n,5)=18 : mapRoute(n,6)=0 : mapRoute(n,7)=13 : mapRoute(n,8)=7
mapVenue(n,1)=4 : mapVenue(n,2)=8 : mapVenue(n,3)=11 : mapVenue(n,4)=12
;15. india
n=15 : mapName$(n)="India"
mapX(n)=195 : mapY(n)=-21
mapWidth(n)=139 : mapHeight(n)=94
mapRoute(n,1)=10 : mapRoute(n,2)=10 : mapRoute(n,3)=19 : mapRoute(n,4)=19
mapRoute(n,5)=19 : mapRoute(n,6)=0 : mapRoute(n,7)=9 : mapRoute(n,8)=9
mapVenue(n,1)=4 : mapVenue(n,2)=8 : mapVenue(n,3)=11 : mapVenue(n,4)=12
;16. argentina
n=16 : mapName$(n)="Argentina"
mapX(n)=-248 : mapY(n)=117
mapWidth(n)=99 : mapHeight(n)=176
mapRoute(n,1)=12 : mapRoute(n,2)=17 : mapRoute(n,3)=17 : mapRoute(n,4)=0
mapRoute(n,5)=0 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=0
mapVenue(n,1)=3 : mapVenue(n,2)=8 : mapVenue(n,3)=11 : mapVenue(n,4)=12
;17. brazil
n=17 : mapName$(n)="Brazil"
mapX(n)=-220 : mapY(n)=71
mapWidth(n)=134 : mapHeight(n)=148
mapRoute(n,1)=12 : mapRoute(n,2)=0 : mapRoute(n,3)=0 : mapRoute(n,4)=0
mapRoute(n,5)=16 : mapRoute(n,6)=16 : mapRoute(n,7)=16 : mapRoute(n,8)=12
mapVenue(n,1)=4 : mapVenue(n,2)=8 : mapVenue(n,3)=11 : mapVenue(n,4)=12
;18. south africa
n=18 : mapName$(n)="South Africa"
mapX(n)=30 : mapY(n)=83
mapWidth(n)=126 : mapHeight(n)=120
mapRoute(n,1)=14 : mapRoute(n,2)=14 : mapRoute(n,3)=0 : mapRoute(n,4)=0
mapRoute(n,5)=0 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=13
mapVenue(n,1)=4 : mapVenue(n,2)=5 : mapVenue(n,3)=8 : mapVenue(n,4)=11
;19. indonesia
n=19 : mapName$(n)="Indonesia"
mapX(n)=303 : mapY(n)=32
mapWidth(n)=185 : mapHeight(n)=100
mapRoute(n,1)=11 : mapRoute(n,2)=0 : mapRoute(n,3)=0 : mapRoute(n,4)=0
mapRoute(n,5)=20 : mapRoute(n,6)=0 : mapRoute(n,7)=15 : mapRoute(n,8)=10
mapVenue(n,1)=3 : mapVenue(n,2)=8 : mapVenue(n,3)=11 : mapVenue(n,4)=12
;20. australia
n=20 : mapName$(n)="Australia"
mapX(n)=329 : mapY(n)=147
mapWidth(n)=118 : mapHeight(n)=115
mapRoute(n,1)=19 : mapRoute(n,2)=19 : mapRoute(n,3)=0 : mapRoute(n,4)=0
mapRoute(n,5)=0 : mapRoute(n,6)=0 : mapRoute(n,7)=0 : mapRoute(n,8)=19
mapVenue(n,1)=5 : mapVenue(n,2)=10 : mapVenue(n,3)=11 : mapVenue(n,4)=12

;//////////////////////////////////////////////////////
;------------------- OPTIONS --------------------------
;//////////////////////////////////////////////////////
.Options
;constants
Global optSound=1,optBallPitch=45000,optSubtitles=1
Global optPlayLim=10,optCharLim=147,optTeamLim=9
;preferences
Global optLevel=4,optLength=3
Global optSpeed=1,speedTim
Global optShotAssist=1,optPassAssist=1
Global optTeamControl=0 ;0=nearest player, 1=specific player
;display options
Global optGameRes=2,optMenuRes=2
Global optCamera=2,optAtmos=1
Global optTags=2 ;0=none, 1=control, 2=target
Global optPointers=2 ;0=never, 1=only when lost, 2=whenever necessary
Global optFX=2,optGore=1,optCrowdAnim=1
;keys & buttons
Global keyShoot=44,keyPass=45,keyLob=46
Global buttShoot=1,buttPass=2,buttLob=3

;//////////////////////////////////////////////////////
;-------------------- MATCH ---------------------------
;//////////////////////////////////////////////////////
.Matches
Global matchVenue=Rnd(1,5),matchAtmos=Rnd(1,5)
Global matchCrowd=1,matchBall=5
Global matchHumans=1,matchPlayers=5,matchHandicap
Global matchPreset,matchType=1 ;1=standard, 2=teams in one goal, 3=individuals in one goal, 4=pass & shoot, 5=spot
Global matchFouls=1,matchRules=3 ;0=none, 1=goalkicks, 2=corners, 3=throws
Global matchTime=3,matchState=99 ;-1=kick-off, 0=in-play, 1=goal, 2=goalkick, 3=corner, 4=throw-in, 5=foul, 6=penalty,... 99=over
Global matchClock,matchSecs,matchMins,matchPause
Global matchHalf,matchKickOff,matchWinner
Global matchScorer,matchScoreTim
Global matchPenTim,matchEndTim
Global matchSubstitute,matchVisitor
;penalties
Global penSlot,penLimit,penTaken
Dim penTaker(11)
Dim penResult(11)

;//////////////////////////////////////////////////////
;------------------- EDITING --------------------------
;//////////////////////////////////////////////////////
.Editing
Global trader,sourceX,sourceY,targetX,targetY
Global no_hstyles=33,no_hats=13,no_specs=5
Global no_models=16,no_props=13
Global warning$,warnX#,warnY#
Global manipR,manipG,manipB
Global blockData,blockImage
Global blockKit,blockStyle
;page limits
Global no_slots,page,no_pages
Dim pageList(2)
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
;count leg textures
Global no_legs=0
folder=ReadDir(CurrentDir$()+"Costumes/Legs/")
 Repeat
  file$=NextFile$(folder)
  namer$=Upper$(Left$(file$,4))
  If FileType(CurrentDir$()+"Costumes/Legs/"+file$)=1 And namer$="LEGS" Then no_legs=no_legs+1
 Until file$=""
CloseDir(folder)
;count kits
Global no_kits=0,no_kitstyles=10
For count=1 To 99
 folder=ReadDir(CurrentDir$()+"Costumes/Kits/Kit"+Dig$(count,10))
 If folder>0 Then no_kits=no_kits+1
 CloseDir(folder)
Next
;count balls
Global no_balls=0
For count=1 To 99
 folder=ReadDir(CurrentDir$()+"Balls/Ball"+Dig$(count,10))
 If folder>0 Then no_balls=no_balls+1
 CloseDir(folder)
Next

;///////////////////////////////////////////////////////
;----------------------- SOUND -------------------------
;///////////////////////////////////////////////////////
.Sound
;music
Global chTheme
Global sTheme=LoadSound("Sound/Menu/Theme.wav")
;menu effects
Global sMenuBrowse=LoadSound("Sound/Menu/Menu_Browse.wav")
Global sMenuSelect=LoadSound("Sound/Menu/Menu_Select.wav")
Global sMenuGo=LoadSound("Sound/Menu/Menu_Go.wav")
Global sMenuBack=LoadSound("Sound/Menu/Menu_Back.wav")
Global sVoid=LoadSound("Sound/Menu/Void.wav")
Global sCamera=LoadSound("Sound/Menu/Camera.wav")
Global sTrash=LoadSound("Sound/Menu/Trash.wav")
Global sSmash=LoadSound("Sound/Smash.wav")
;whistles
Dim sWhistle(3)
For count=1 To 2
 sWhistle(count)=LoadSound("Sound/Whistle0"+count+".wav")
Next
;movements
Dim sShuffle(3)
For count=1 To 3
 sShuffle(count)=Load3DSound("Sound/Shuffle0"+count+".wav")
Next
Dim sStep(6)
For count=1 To 6
 sStep(count)=Load3DSound("Sound/Step0"+count+".wav")
Next
Global sFall=Load3DSound("Sound/Fall.wav")
Global sSwing=Load3DSound("Sound/Swing.wav")
Global sThud=Load3DSound("Sound/Thud.wav")
Global sSplash=Load3DSound("Sound/Splash.wav")
;ball impacts
Dim sImpact(6)
For count=1 To 6
 sImpact(count)=Load3DSound("Sound/Impact0"+count+".wav")
Next
;human pain
Dim sPain(5)
For count=1 To 4
 sPain(count)=Load3DSound("Sound/Pain0"+count+".wav")
Next
;crowd
Global chCrowd
Global crowdVolMin#,crowdVolMax#
Global crowdVol#,crowdVolTarget#
Global crowdPitch#,crowdPitchTarget#
Dim sCrowd(10)
sCrowd(1)=Load3DSound("Sound/Crowd/Loop.wav")
sCrowd(2)=Load3DSound("Sound/Crowd/Cheer.wav")
sCrowd(3)=Load3DSound("Sound/Crowd/Boo.wav")
sCrowd(4)=Load3DSound("Sound/Crowd/Yay.wav")
sCrowd(5)=Load3DSound("Sound/Crowd/Groan.wav")
sCrowd(6)=Load3DSound("Sound/Crowd/Excitement.wav")
sCrowd(7)=Load3DSound("Sound/Crowd/Murmur.wav")
sCrowd(8)=Load3DSound("Sound/Crowd/Laughter.wav")
sCrowd(9)=Load3DSound("Sound/Crowd/Applause.wav")
sCrowd(10)=Load3DSound("Sound/Crowd/Chant.wav")
;atmosphere
Global sAtmos,chAtmos,chAtmosVol#

;///////////////////////////////////////////////////////
;--------------------- GRAPHICS ------------------------
;///////////////////////////////////////////////////////
.Images
;variables
Dim font(10)
Dim gLogo(5)
Dim gMenu(10)
Dim gHalo(5)
Dim gMood(3)
Dim gRadar(2)
Dim gBlip(10)
Dim gArea(20,5)
Dim gVenue(30)
Dim gBallPreview(no_balls)
Global gTile,gMDickie,gOutro
Global gCamera,gColour
Global gCursor,gSpeeder
Global gBall,gHit,gMiss,gSmash
Global gStats,gInjured,gDivider
Global gFormation,gHighlight
Global gMap,gSea,gBlackout
;LOADING PROCESS
Function LoadImages()
 ;regular fonts
 font(0)=LoadFont("Verdana",12,0,0,0)
 font(1)=LoadFont("Verdana",15,1,0,0)
 font(2)=LoadFont("Verdana",20,0,0,0)
 font(3)=LoadFont("Verdana",28,0,0,0)
 font(4)=LoadFont("Verdana",36,0,0,0)
 font(5)=LoadFont("Verdana",36,0,1,0)
 font(6)=LoadFont("Verdana",48,0,0,0)
 ;game logos
 gTile=LoadImage("Graphics/Tile.JPG")
 For count=1 To 3
  gLogo(count)=LoadImage("Graphics/Logo0"+count+".png")
  MaskImage gLogo(count),255,0,255
 Next
 gMDickie=LoadImage("Graphics/MDickie.png")
 MaskImage gMDickie,255,0,255
 ;menu boxes
 For count=0 To 4
  gMenu(count)=LoadImage("Graphics/Menu Boxes/Menu0"+count+".png")
  MaskImage gMenu(count),255,0,255
 Next
 ;ball icons
 gBall=LoadImage("Graphics/Ball.png") 
 MaskImage gBall,255,0,255
 ;loader
 Loader("Please Wait","Loading Graphics")
 ;menu icons
 gCursor=LoadImage("Graphics/Cursor.bmp")
 MaskImage gCursor,255,0,255
 gColour=LoadImage("Graphics/Colour.png") 
 MaskImage gColour,255,0,255
 gDivider=LoadImage("Graphics/Menu Boxes/Divider.png")
 MaskImage gDivider,255,0,255
 ;stat icons
 gStats=LoadImage("Graphics/Stats.png") 
 MaskImage gStats,255,0,255
 gInjured=LoadImage("Graphics/Injured.bmp") 
 MaskImage gInjured,255,0,255
 For count=1 To 3
  gMood(count)=LoadImage("Graphics/Mood0"+count+".bmp")
  MaskImage gMood(count),255,0,255
 Next
 ;in-game icons
 gCamera=LoadImage("Graphics/Camera.bmp") 
 MaskImage gCamera,255,0,255
 gHit=LoadImage("Graphics/Hit.png") 
 MaskImage gHit,255,0,255
 gMiss=LoadImage("Graphics/Miss.png") 
 MaskImage gMiss,255,0,255
 gSpeeder=LoadImage("Graphics/Speeder.bmp") 
 MaskImage gSpeeder,255,0,255 
 ;radar & blips
 gFormation=LoadImage("Graphics/Radar/Formation.png") 
 MaskImage gFormation,255,0,255
 gHighlight=LoadImage("Graphics/Radar/Highlight.png") 
 MaskImage gHighlight,255,0,255
 For count=1 To 2
  gRadar(count)=LoadImage("Graphics/Radar/Radar0"+count+".png") 
  MaskImage gRadar(count),255,0,255
 Next
 For count=0 To 8
  gBlip(count)=LoadImage("Graphics/Radar/Blip0"+count+".png") 
  MaskImage gBlip(count),255,0,255
 Next
 ;photo halos
 For count=1 To 4
  gHalo(count)=LoadImage("Graphics/Halo0"+count+".png") 
  MaskImage gHalo(count),255,0,255
 Next
 ;ball previews
 For count=1 To no_balls
  gBallPreview(count)=LoadImage("Balls/Ball"+Dig$(count,10)+"/Ball.JPG") 
  If gBallPreview(count)>0
   ResizeImage gBallPreview(count),32,32
   MaskImage gBallPreview(count),255,0,255
  EndIf
 Next
 ;map
 gMap=LoadImage("Graphics/Map/Map.png") 
 MaskImage gMap,255,0,255
 gSea=LoadImage("Graphics/Map/Sea.JPG") 
 MaskImage gSea,255,0,255
 gBlackout=LoadImage("Graphics/Map/Blackout.png") 
 MaskImage gBlackout,255,0,255
 For count=1 To 20
  gArea(count,0)=LoadImage("Graphics/Map/Area"+Dig$(count,10)+"/Blackout.png") 
  MaskImage gArea(count,0),255,0,255
  gArea(count,1)=LoadImage("Graphics/Map/Area"+Dig$(count,10)+"/Highlight.png") 
  MaskImage gArea(count,1),255,0,255
  gArea(count,2)=LoadImage("Graphics/Map/Area"+Dig$(count,10)+"/Clear.png") 
  MaskImage gArea(count,2),255,0,255
  ;gArea(count,3)=LoadImage("Graphics/Map/Area"+Dig$(count,10)+"/Fail.png") 
  ;MaskImage gArea(count,3),255,0,255
 Next
 ;venue previews
 gVenue(0)=LoadImage("Graphics/Venues/Border.png") 
 MaskImage gVenue(0),255,0,255
 For count=1 To no_venues
  gVenue(count)=LoadImage("Graphics/Venues/Venue"+Dig$(count,10)+".JPG") 
  MaskImage gVenue(count),255,0,255
 Next
 ;outro
 gOutro=LoadImage("Graphics/Outro.png") 
 MaskImage gOutro,255,0,255
End Function

;///////////////////////////////////////////////////////
;--------------------- TEXTURES ------------------------
;///////////////////////////////////////////////////////
.Textures
;tag variables
Dim tagControl(2)
Global tagTarget
;world variables
Dim tCrowd(5)
Dim tSeating(3)
Global tWater
Dim tTree(5)
Dim tNet(5)
Dim tFence(5)
;character variables
Dim tEyes(3)
Dim tMouth(5)
Dim tFaceScar(5)
Dim tBodyScar(5)
Dim tArmScar(5)
Dim tLegScar(5)
Dim tHair(no_hairs)
Dim tFace(no_faces)
Dim tBody(no_kits,5)
Dim tArm(no_kits,5)
Dim tLegs(no_legs)
Dim tBodyShade(10)
Dim tArmShade(10)
Dim tLegsShade(10)
Dim tNumber(5)
Dim tGloves(5)
Global tVoid,tShaved
Global tHatBlack,tHatWhite
Global tCapBlack,tCapWhite
Global tSeverArms,tSeverLegs,tCharred
;LOADING PROCESS
Function LoadTextures()
 ;tags
 Loader("Please Wait","Loading Textures")
 tagControl(1)=LoadTexture("World/Sprites/Tag_Control01.png",12)
 tagControl(2)=LoadTexture("World/Sprites/Tag_Control02.png",12)
 tagTarget=LoadTexture("World/Sprites/Tag_Target.png",12)
 ;world
 tWater=LoadTexture("World/Sprites/Water.JPG")
 For count=1 To 2
  tTree(count)=LoadTexture("World/Sprites/Tree0"+count+".png",4) 
 Next
 For count=1 To 3
  tNet(count)=LoadTexture("World/Sprites/Net0"+count+".png",4) 
 Next
 For count=1 To 2
  tFence(count)=LoadTexture("World/Sprites/Fence0"+count+".png",4) 
 Next
 ;crowd
 tCrowd(0)=LoadAnimTexture("World/Sprites/Crowders.png",4,512,128,0,4)
 For count=1 To 3
  tSeating(count)=LoadTexture("World/Sprites/Seating0"+count+".JPG")
 Next
 ;numbers
 For count=1 To 5
  tNumber(count)=LoadTexture("Costumes/Numbers/Number0"+count+".png")
 Next
 ;editor
 tVoid=LoadTexture("Costumes/Void.JPG")
 tShaved=LoadTexture("Costumes/Hair/Shaved.JPG")
 tHatBlack=LoadTexture("Costumes/Hats/Hat_Black.JPG")
 tHatWhite=LoadTexture("Costumes/Hats/Hat_White.JPG")
 tCapBlack=LoadTexture("Costumes/Hats/Cap_Black.JPG")
 tCapWhite=LoadTexture("Costumes/Hats/Cap_White.JPG")
 ;eye expressions
 Loader("Please Wait","Loading Expressions")
 For count=1 To 3
  tEyes(count)=LoadTexture("Costumes/Expressions/Eyes0"+count+".JPG")
 Next
 ;mouth expressions
 For count=0 To 5
  tMouth(count)=LoadTexture("Costumes/Expressions/Mouth0"+count+".JPG")
 Next
 ;facial scarring
 For count=0 To 5
  tFaceScar(count)=LoadTexture("Costumes/Scarring/Face"+Dig$(count,10)+".JPG") 
 Next
 ;body scarring
 For count=0 To 4
  tBodyScar(count)=LoadTexture("Costumes/Scarring/Body"+Dig$(count,10)+".JPG") 
 Next
 ;arm scarring
 For count=0 To 4
  tArmScar(count)=LoadTexture("Costumes/Scarring/Arm"+Dig$(count,10)+".JPG") 
 Next
 ;leg scarring
 For count=0 To 4
  tLegScar(count)=LoadTexture("Costumes/Scarring/Legs"+Dig$(count,10)+".JPG") 
 Next   
 ;hair textures
 Loader("Please Wait","Loading Hair")
 For count=1 To no_hairs
  tHair(count)=LoadTexture("Costumes/Hair/Hair"+Dig$(count,10)+".JPG")
 Next
 ;face textures
 Loader("Please Wait","Loading Faces")
 For count=1 To no_faces
  tFace(count)=LoadTexture("Costumes/Faces/Face"+Dig$(count,10)+".JPG")
 Next
 ;leg textures
 Loader("Please Wait","Loading Legs")
 For count=1 To no_legs
  tLegs(count)=LoadTexture("Costumes/Legs/Legs"+Dig$(count,10)+".JPG")
 Next
 ;kit presets
 tBody(0,4)=LoadTexture("Costumes/Kits/Kit00/Body04.JPG")
 For kit=0 To no_kits
  Loader("Please Wait","Loading Kit"+Dig$(kit,10))
  For count=1 To 3
   tBody(kit,count)=LoadTexture("Costumes/Kits/Kit"+Dig$(kit,10)+"/Body"+Dig$(count,10)+".JPG")
   If count=<2 Then tArm(kit,count)=LoadTexture("Costumes/Kits/Kit"+Dig$(kit,10)+"/Arm"+Dig$(count,10)+".JPG")
  Next
 Next
 ;racial shading
 Loader("Please Wait","Loading Extras")
 For count=1 To 6
  tBodyShade(count)=LoadTexture("Costumes/Shades/Body0"+count+".png")  
 Next
 For count=1 To 8
  tArmShade(count)=LoadTexture("Costumes/Shades/Arm0"+count+".png")  
 Next
 For count=1 To 4
  tLegsShade(count)=LoadTexture("Costumes/Shades/Legs0"+count+".png")  
 Next
 ;gloves
 For count=1 To 3
  tGloves(count)=LoadTexture("Costumes/Gloves/Gloves0"+count+".JPG")  
 Next
End Function

;/////////////////////////////////////////////////////////
;-------------------- CHARACTERS -------------------------
;/////////////////////////////////////////////////////////
.Characters
;profile
Global no_chars
Dim charPhoto(optCharLim+1)
Dim charName$(optCharLim+1)
Dim charAge(optCharLim+1)
Dim charPower(optCharLim+1)
Dim charAccuracy(optCharLim+1)
Dim charSkill(optCharLim+1)
Dim charSpeed(optCharLim+1)
Dim charStamina(optCharLim+1)
Dim charEyes(optCharLim+1) 
Dim charFriend(optCharLim+1)
Dim charEnemy(optCharLim+1)
Dim charTaunt(optCharLim+1)
Dim charCelebration(optCharLim+1)
;old values
Dim charOldPower(optCharLim+1)
Dim charOldAccuracy(optCharLim+1)
Dim charOldSkill(optCharLim+1)
Dim charOldSpeed(optCharLim+1)
Dim charOldStamina(optCharLim+1)
;new values
Dim charNewPower(optCharLim+1)
Dim charNewAccuracy(optCharLim+1)
Dim charNewSkill(optCharLim+1)
Dim charNewSpeed(optCharLim+1)
Dim charNewStamina(optCharLim+1)
;appearance
Dim charHeight(optCharLim+1)
Dim charModel(optCharLim+1)
Dim charHairStyle(optCharLim+1)
Dim charHat(optCharLim+1)
Dim charHatCol(optCharLim+1,3)
Dim charSpecs(optCharLim+1)
Dim charSpecsCol(optCharLim+1,3)
Dim charHair(optCharLim+1)
Dim charHairCol(optCharLim+1,3)
Dim charFace(optCharLim+1)
Dim charKitPreset(optCharLim+1)
Dim charKitStyle(optCharLim+1)
Dim charLegs(optCharLim+1)
Dim charOldKit(optCharLim+1)
Dim charOldKitPreset(optCharLim+1)
Dim charOldKitStyle(optCharLim+1)
Dim charOldLegs(optCharLim+1)
;status
Dim charSquad(optCharLim+1)
Dim charOldSquad(optCharLim+1)
Dim charHealth(optCharLim+1)
Dim charOldHealth(optCharLim+1)
Dim charNewHealth(optCharLim+1)
Dim charInjured(optCharLim+1)
Dim charOldInjured(optCharLim+1)
Dim charTrainCourse(optCharLim+1)
Dim charTrainLevel(optCharLim+1) ;1=mild, 2=average, 3=intense
;handles
Dim charNegotiated(optCharLim+1)
Dim charSelected(optCharLim+1)
Dim charLoaded(optCharLim+1)
Dim charPlayed(optCharLim+1)
Dim charMatches(optCharLim+1)
Dim charGoals(optCharLim+1)
;variables (1=changed kit, 2=switched, 3=immune from training, 4=immune from release. 5=stow-away)
Dim charVariable(optCharLim+1) 
Dim charOldVariable(optCharLim+1)
;charts
Dim charRanked(optCharLim+1)
Dim chartChar(10)
;stat pursuits
Dim statLevel(6)
statLevel(1)=30
statLevel(2)=50
statLevel(3)=70
statLevel(4)=85
statLevel(5)=100
statLevel(6)=100

;//////////////////////////////////////////////////////
;-------------------- PLAYERS -------------------------
;//////////////////////////////////////////////////////
.Players
Global no_plays
Dim p(optPlayLim)
Dim pPivot(optPlayLim)
Dim pX#(optPlayLim)
Dim pY#(optPlayLim)
Dim pZ#(optPlayLim)
Dim pOldX#(optPlayLim)
Dim pOldY#(optPlayLim)
Dim pOldZ#(optPlayLim)
Dim pA#(optPlayLim)
Dim pTA#(optPlayLim)
;physics
Dim pGround#(optPlayLim)
Dim pHurtA#(optPlayLim)
Dim pStagger#(optPlayLim)
Dim pDefSpeed#(optPlayLim)
Dim pSpeed#(optPlayLim)
Dim pGravity#(optPlayLim)
Dim pCharge#(optPlayLim)
;status
Dim pState(optPlayLim)
Dim pSting(optPlayLim)
Dim pHealth(optPlayLim)
Dim pHealthLimit(optPlayLim)
Dim pInjured(optPlayLim)
Dim pFouler(optPlayLim)
Dim pDived(optPlayLim)
Dim pScore(optPlayLim)
;triggers
Dim pControl(optPlayLim)
Dim cUp(optPlayLim)
Dim cDown(optPlayLim)
Dim cLeft(optPlayLim)
Dim cRight(optPlayLim)
Dim cUpTim(optPlayLim)
Dim cDownTim(optPlayLim)
Dim cLeftTim(optPlayLim)
Dim cRightTim(optPlayLim)
Dim cShoot(optPlayLim)
Dim cPass(optPlayLim)
Dim cLob(optPlayLim)
;AI
Dim pAgenda(optPlayLim)
Dim pOldAgenda(optPlayLim)
Dim pTarget(optPlayLim)
Dim pTX#(optPlayLim)
Dim pTZ#(optPlayLim)
Dim pSubX#(optPlayLim)
Dim pSubZ#(optPlayLim)
Dim pActX#(optPlayLim)
Dim pActZ#(optPlayLim)
Dim pFollow(optPlayLim)
Dim pNowhere(optPlayLim)
Dim pRelocate(optPlayLim)
Dim pSatisfied(optPlayLim)
Dim pChargeTarget#(optPlayLim)
;animation
Dim pSeq(optPlayLim,620)
Dim pAnim(optPlayLim)
Dim pOldAnim(optPlayLim)
Dim pAnimTim(optPlayLim)
Dim pStepTim(optPlayLim)
Dim pReacted(optPlayLim)
;appearance
Dim pChar(optPlayLim)
Dim pCostume(optPlayLim)
Dim pEyes(optPlayLim)
Dim pOldEyes(optPlayLim)
Dim pMouth(optPlayLim)
Dim pSpeaking(optPlayLim)
Dim pLimb(optPlayLim,40)
Dim pScar(optPlayLim,40)
Dim pOldScar(optPlayLim,40)
;tags
Dim pTag(optPlayLim)
Dim pHighlight(optPlayLim)
Dim pShadow(optPlayLim)

;//////////////////////////////////////////////////////
;--------------------- TEAMS --------------------------
;//////////////////////////////////////////////////////
.Teams
;rosters
Global team,no_teams=2
Dim pTeam(optPlayLim)
Dim pPosition(optPlayLim)
Dim teamSquad(10)
Dim teamCount(10)
Dim teamChar(10,5)
;handles
Dim teamKeeper(10)
Dim teamPlayer(10)
Dim teamControlChar(10)
Dim teamControlTim(10)
Dim teamNearest(10)
Dim teamNearLog#(10)
Dim teamScore(10)
;keep properties
Dim teamKeepLevel(10)
Dim keepRange(3)
keepRange(1)=8
keepRange(2)=10
keepRange(3)=12
;formation
Dim teamSide(10) ;1=>>>, 2=<<<
Dim teamRival(10) ;1=>>>, 2=<<<
Dim teamDefendX#(10,5)
Dim teamDefendZ#(10,5)
Dim teamAttackX#(10,5)
Dim teamAttackZ#(10,5)
;colour codes
Dim teamR(10),teamG(10),teamB(10)
teamR(1)=50 : teamG(1)=100 : teamB(1)=220
teamR(2)=220 : teamG(2)=50 : teamB(2)=0
teamR(3)=0 : teamG(3)=250 : teamB(3)=0
teamR(4)=160 : teamG(4)=70 : teamB(4)=250
teamR(5)=250 : teamG(5)=250 : teamB(5)=100
teamR(6)=150 : teamG(6)=125 : teamB(6)=100

;/////////////////////////////////////////////////////////
;-------------------- FORMATIONS -------------------------
;/////////////////////////////////////////////////////////
.Formations
Global no_forms=9
Dim formName$(no_forms)
Dim formX#(no_forms,2,5) ;preset/situation/player
Dim formZ#(no_forms,2,5)
;DEFENDING PRESETS
;square
f=1 : s=1 : formName$(f)="Square"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=20 : formZ#(f,s,2)=40
formX#(f,s,3)=20 : formZ#(f,s,3)=60
formX#(f,s,4)=40 : formZ#(f,s,4)=40
formX#(f,s,5)=40 : formZ#(f,s,5)=60
;zig-zag
f=2 : s=1 : formName$(f)="Zig-Zag"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=20 : formZ#(f,s,2)=40
formX#(f,s,3)=30 : formZ#(f,s,3)=60
formX#(f,s,4)=40 : formZ#(f,s,4)=40
formX#(f,s,5)=50 : formZ#(f,s,5)=60
;diamond
f=3 : s=1 : formName$(f)="Diamond"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=20 : formZ#(f,s,2)=50
formX#(f,s,3)=35 : formZ#(f,s,3)=70
formX#(f,s,4)=35 : formZ#(f,s,4)=30
formX#(f,s,5)=50 : formZ#(f,s,5)=50
;arrow
f=4 : s=1 : formName$(f)="Arrow"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=25 : formZ#(f,s,2)=50
formX#(f,s,3)=25 : formZ#(f,s,3)=75
formX#(f,s,4)=25 : formZ#(f,s,4)=25
formX#(f,s,5)=45 : formZ#(f,s,5)=50
;hammer
f=5 : s=1 : formName$(f)="Hammer"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=25 : formZ#(f,s,2)=50
formX#(f,s,3)=40 : formZ#(f,s,3)=75
formX#(f,s,4)=40 : formZ#(f,s,4)=25
formX#(f,s,5)=40 : formZ#(f,s,5)=50
;bowl
f=6 : s=1 : formName$(f)="Bowl"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=25 : formZ#(f,s,2)=40
formX#(f,s,3)=25 : formZ#(f,s,3)=60
formX#(f,s,4)=40 : formZ#(f,s,4)=25
formX#(f,s,5)=40 : formZ#(f,s,5)=75
;bullet
f=7 : s=1 : formName$(f)="Bullet"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=25 : formZ#(f,s,2)=25
formX#(f,s,3)=25 : formZ#(f,s,3)=75
formX#(f,s,4)=40 : formZ#(f,s,4)=40
formX#(f,s,5)=40 : formZ#(f,s,5)=60
;wall
f=8 : s=1 : formName$(f)="Wall"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=25 : formZ#(f,s,2)=40
formX#(f,s,3)=25 : formZ#(f,s,3)=60
formX#(f,s,4)=25 : formZ#(f,s,4)=25
formX#(f,s,5)=25 : formZ#(f,s,5)=75
;queue
f=9 : s=1 : formName$(f)="Queue"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=20 : formZ#(f,s,2)=50
formX#(f,s,3)=30 : formZ#(f,s,3)=50
formX#(f,s,4)=40 : formZ#(f,s,4)=50
formX#(f,s,5)=50 : formZ#(f,s,5)=50
;ATTACKING PRESETS
;square
f=1 : s=2 : formName$(f)="Square"
formX#(f,s,1)=5 : formZ#(f,s,1)=50
formX#(f,s,2)=55 : formZ#(f,s,2)=40
formX#(f,s,3)=55 : formZ#(f,s,3)=60
formX#(f,s,4)=85 : formZ#(f,s,4)=40
formX#(f,s,5)=85 : formZ#(f,s,5)=60
;zig-zag
f=2 : s=2 : formName$(f)="Zig-Zag"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=55 : formZ#(f,s,2)=40
formX#(f,s,3)=65 : formZ#(f,s,3)=60
formX#(f,s,4)=75 : formZ#(f,s,4)=40
formX#(f,s,5)=85 : formZ#(f,s,5)=60
;diamond
f=3 : s=2 : formName$(f)="Diamond"
formX#(f,s,1)=5 : formZ#(f,s,1)=50
formX#(f,s,2)=45 : formZ#(f,s,2)=50
formX#(f,s,3)=65 : formZ#(f,s,3)=70
formX#(f,s,4)=65 : formZ#(f,s,4)=30
formX#(f,s,5)=85 : formZ#(f,s,5)=50
;arrow
f=4 : s=2 : formName$(f)="Arrow"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=55 : formZ#(f,s,2)=50
formX#(f,s,3)=55 : formZ#(f,s,3)=75
formX#(f,s,4)=55 : formZ#(f,s,4)=25
formX#(f,s,5)=85 : formZ#(f,s,5)=50
;hammer
f=5 : s=2 : formName$(f)="Hammer"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=50 : formZ#(f,s,2)=50
formX#(f,s,3)=80 : formZ#(f,s,3)=75
formX#(f,s,4)=80 : formZ#(f,s,4)=25
formX#(f,s,5)=80 : formZ#(f,s,5)=50
;bowl
f=6 : s=2 : formName$(f)="Bowl"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=60 : formZ#(f,s,2)=40
formX#(f,s,3)=60 : formZ#(f,s,3)=60
formX#(f,s,4)=80 : formZ#(f,s,4)=25
formX#(f,s,5)=80 : formZ#(f,s,5)=75
;bullet
f=7 : s=2 : formName$(f)="Bullet"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=55 : formZ#(f,s,2)=25
formX#(f,s,3)=55 : formZ#(f,s,3)=75
formX#(f,s,4)=80 : formZ#(f,s,4)=40
formX#(f,s,5)=80 : formZ#(f,s,5)=60
;wall
f=8 : s=2 : formName$(f)="Wall"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=80 : formZ#(f,s,2)=40
formX#(f,s,3)=80 : formZ#(f,s,3)=60
formX#(f,s,4)=80 : formZ#(f,s,4)=25
formX#(f,s,5)=80 : formZ#(f,s,5)=75
;queue
f=9 : s=2 : formName$(f)="Queue"
formX#(f,s,1)=3 : formZ#(f,s,1)=50
formX#(f,s,2)=40 : formZ#(f,s,2)=50
formX#(f,s,3)=55 : formZ#(f,s,3)=50
formX#(f,s,4)=70 : formZ#(f,s,4)=50
formX#(f,s,5)=85 : formZ#(f,s,5)=50 

;/////////////////////////////////////////////////////////
;---------------------- SQUADS ---------------------------
;/////////////////////////////////////////////////////////
.Squads
;rosters
Global squad,no_squads=21
Dim squadName$(30)
Dim squadSize(30)
Dim squadRoster(30,10)
Dim squadSelected(30)
Dim squadLocked(30)
;formations
Dim squadFormation(30,2)
Dim squadDefendX#(30,5) ;% of length
Dim squadDefendZ#(30,5) ;% of width
Dim squadAttackX#(30,5) ;% of length
Dim squadAttackZ#(30,5) ;% of width

;///////////////////////////////////////////////////////
;---------------------- GESTURES -----------------------
;///////////////////////////////////////////////////////
.Gestures
;taunts
Global no_taunts=31
Dim tauntName$(no_taunts)
Dim tauntSpeed#(no_taunts)
Dim tauntLength(no_taunts)
n=1 : tauntName$(n)="Power Stance" : tauntSpeed#(n)=0.125 : tauntLength(n)=320
n=2 : tauntName$(n)="Relaxed Stance" : tauntSpeed#(n)=0.25 : tauntLength(n)=160
n=3 : tauntName$(n)="Feminine Stance" : tauntSpeed#(n)=0.25 : tauntLength(n)=160
n=4 : tauntName$(n)="Searching" : tauntSpeed#(n)=0.25 : tauntLength(n)=240
n=5 : tauntName$(n)="Exasperated" : tauntSpeed#(n)=0.25 : tauntLength(n)=120
n=6 : tauntName$(n)="Explaining" : tauntSpeed#(n)=0.5 : tauntLength(n)=120
n=7 : tauntName$(n)="Shocked" : tauntSpeed#(n)=0.25 : tauntLength(n)=240
n=8 : tauntName$(n)="Surrender" : tauntSpeed#(n)=0.25 : tauntLength(n)=120
n=9 : tauntName$(n)="Hands On Hips" : tauntSpeed#(n)=0.25 : tauntLength(n)=120
n=10 : tauntName$(n)="Clasped Hands" : tauntSpeed#(n)=0.25 : tauntLength(n)=120
n=11 : tauntName$(n)="Hands Behind Back" : tauntSpeed#(n)=0.25 : tauntLength(n)=120
n=12 : tauntName$(n)="Folded Arms" : tauntSpeed#(n)=0.25 : tauntLength(n)=120
n=13 : tauntName$(n)="Handshake" : tauntSpeed#(n)=0.25 : tauntLength(n)=120
n=14 : tauntName$(n)="Rule Out" : tauntSpeed#(n)=0.5 : tauntLength(n)=120
n=15 : tauntName$(n)="Point At Ground" : tauntSpeed#(n)=0.5 : tauntLength(n)=120
n=16 : tauntName$(n)="Point To Side" : tauntSpeed#(n)=0.5 : tauntLength(n)=120
n=17 : tauntName$(n)="Point Forward" : tauntSpeed#(n)=0.5 : tauntLength(n)=80
n=18 : tauntName$(n)="Shake Finger" : tauntSpeed#(n)=0.5 : tauntLength(n)=80
n=19 : tauntName$(n)="Pat Chest" : tauntSpeed#(n)=1.0 : tauntLength(n)=60
n=20 : tauntName$(n)="Two Birds!" : tauntSpeed#(n)=0.5 : tauntLength(n)=80
n=21 : tauntName$(n)="V Signs!" : tauntSpeed#(n)=0.5 : tauntLength(n)=80
n=22 : tauntName$(n)="Come On" : tauntSpeed#(n)=0.5 : tauntLength(n)=80
n=23 : tauntName$(n)="Come Here" : tauntSpeed#(n)=0.5 : tauntLength(n)=80
n=24 : tauntName$(n)="Crotch Chop" : tauntSpeed#(n)=1.0 : tauntLength(n)=80
n=25 : tauntName$(n)="Throat Slice" : tauntSpeed#(n)=0.5 : tauntLength(n)=80
n=26 : tauntName$(n)="Wrist Fiddle" : tauntSpeed#(n)=0.5 : tauntLength(n)=120
n=27 : tauntName$(n)="Shake Fist" : tauntSpeed#(n)=1.0 : tauntLength(n)=60
n=28 : tauntName$(n)="Calm Down" : tauntSpeed#(n)=0.5 : tauntLength(n)=120
n=29 : tauntName$(n)="Go Away" : tauntSpeed#(n)=0.5 : tauntLength(n)=120
n=30 : tauntName$(n)="Clapping" : tauntSpeed#(n)=0.5 : tauntLength(n)=120
n=31 : tauntName$(n)="Distressed" : tauntSpeed#(n)=0.5 : tauntLength(n)=220
;celebrations
Global no_celebs=30
Dim celebName$(no_celebs)
Dim celebSpeed#(no_celebs)
Dim celebLength(no_celebs)
n=1 : celebName$(n)="Power Stance" : celebSpeed#(n)=0.125 : celebLength(n)=160
n=2 : celebName$(n)="Zombie Walk" : celebSpeed#(n)=0.5 : celebLength(n)=120
n=3 : celebName$(n)="Shocked" : celebSpeed#(n)=0.25 : celebLength(n)=240
n=4 : celebName$(n)="Raised Hands" : celebSpeed#(n)=0.25 : celebLength(n)=120
n=5 : celebName$(n)="Waving" : celebSpeed#(n)=0.5 : celebLength(n)=120
n=6 : celebName$(n)="Folded Arms" : celebSpeed#(n)=0.25 : celebLength(n)=120
n=7 : celebName$(n)="Prayer" : celebSpeed#(n)=0.25 : celebLength(n)=120
n=8 : celebName$(n)="Salute" : celebSpeed#(n)=0.25 : celebLength(n)=120
n=9 : celebName$(n)="Celebration" : celebSpeed#(n)=0.5 : celebLength(n)=120
n=10 : celebName$(n)="Disco Dance" : celebSpeed#(n)=1.0 : celebLength(n)=120
n=11 : celebName$(n)="Rule Out" : celebSpeed#(n)=0.5 : celebLength(n)=120
n=12 : celebName$(n)="Raised Arms" : celebSpeed#(n)=0.5 : celebLength(n)=120
n=13 : celebName$(n)="Outstretched Arms" : celebSpeed#(n)=0.5 : celebLength(n)=120
n=14 : celebName$(n)="One Raised Arm" : celebSpeed#(n)=0.5 : celebLength(n)=120
n=15 : celebName$(n)="Side Arm Pump" : celebSpeed#(n)=0.75 : celebLength(n)=80
n=16 : celebName$(n)="Pat Chest" : celebSpeed#(n)=1.0 : celebLength(n)=60
n=17 : celebName$(n)="Beat Chest" : celebSpeed#(n)=1.0 : celebLength(n)=120
n=18 : celebName$(n)="Cupped Ear" : celebSpeed#(n)=0.9 : celebLength(n)=122
n=19 : celebName$(n)="Bicep Flex" : celebSpeed#(n)=0.5 : celebLength(n)=120
n=20 : celebName$(n)="Come On" : celebSpeed#(n)=0.5 : celebLength(n)=80
n=21 : celebName$(n)="Point Forward" : celebSpeed#(n)=0.5 : celebLength(n)=80
n=22 : celebName$(n)="Overhead Arm Pump" : celebSpeed#(n)=0.5 : celebLength(n)=120
n=23 : celebName$(n)="Raise The Roof" : celebSpeed#(n)=0.5 : celebLength(n)=120
n=24 : celebName$(n)="Crotch Chop" : celebSpeed#(n)=1.0 : celebLength(n)=80
n=25 : celebName$(n)="X Sign" : celebSpeed#(n)=0.5 : celebLength(n)=120
n=26 : celebName$(n)="Diamond Sign" : celebSpeed#(n)=0.5 : celebLength(n)=120
n=27 : celebName$(n)="Throat Slice" : celebSpeed#(n)=0.5 : celebLength(n)=80
n=28 : celebName$(n)="Shake Fist" : celebSpeed#(n)=1.0 : celebLength(n)=60
n=29 : celebName$(n)="Applause" : celebSpeed#(n)=0.75 : celebLength(n)=160
n=30 : celebName$(n)="Disbelief" : celebSpeed#(n)=0.5 : celebLength(n)=220

;///////////////////////////////////////////////////////
;----------------------- BALL --------------------------
;///////////////////////////////////////////////////////
.Ball
Dim ballPointer(2)
Global ball,ballShadow,ballTarget
Global ballWeight#=0.1,ballSize=3
Global ballX#,ballY#,ballZ#
Global ballOldX#,ballOldY#,ballOldZ#
Global ballA#,ballSpeed#,ballCurl#
Global ballGravity#,ballGround#
Global ballXA#,ballYA#,ballZA#
Global ballRollX#,ballRollY#,ballRollZ#
Global ballPossess,ballOldPossess
Global ballLastPossess,ballChangePossess
Global ballFollowTim,ballDribbleTim
Global ballLobTim,ballKickTim,ballPenTim
Global ballHeld,ballHeldTim,ballReturn
Global ballSpot,ballSpotTim,ballTeam
Global ballLost,ballSpotX#,ballSpotZ#

;///////////////////////////////////////////////////////
;----------------------- WORLD -------------------------
;///////////////////////////////////////////////////////
.World
Global world,no_venues=14
Global wPitchX1#,wPitchX2#
Global wPitchZ1#,wPitchZ2#
Global wPitchLength#,wPitchWidth#
Global wGoalX#,wGoalZ#
Global wGoalY#,wMeetY#
Global wGoalWidth#,wNet
Global wStep,wWaterFlow#
;crowds
Dim crowdSource#(50)
Dim crowdY#(50)
Dim crowdTY#(50)
;camera
Global cam,camFoc,camTarget
Global camType,camView=1,camTim
Global camX#,camY#,camZ#
Global camTX#,camTY#,camTZ#
Global camTempTim,camTempFoc,camOldFoc
Global camOverride,camTempX#,camTempY#,camTempZ#
Global camSpeedX#,camSpeedY#,camSpeedZ#
Global camDiffX#,camDiffY#,camDiffZ#
Global camLead#,camAnchor#,camSpeed
;camera presets
Dim camShortcut(10)
camShortcut(1)=10
camShortcut(2)=1
camShortcut(3)=2
camShortcut(4)=3
camShortcut(5)=4
camShortcut(6)=5
camShortcut(7)=6
camShortcut(8)=7
camShortcut(9)=8
camShortcut(10)=9
;pivots
Global camPivot,camListener,dummy
Global camPivX#,camPivY#,camPivZ#
Global camPivTX#,camPivTY#,camPivTZ#
;lighting
Global lightPreset,no_lights=13
Global light,lightPivot
Global lightR#=250,lightG#=250,lightB#=250
Global ambR#=250,ambG#=250,ambB#=250
Global atmosR#=250,atmosG#=250,atmosB#=250
Global skyR#=250,skyG#=250,skyB#=250

;////////////////////////////////////////////////////////
;--------------- PARTICLE EFFECTS -----------------------
;////////////////////////////////////////////////////////
.Particles
;particles
Global no_particles=500
Dim part(1000)
Dim partType(1000)
Dim partX#(1000)
Dim partY#(1000)
Dim partZ#(1000)
Dim partA#(1000)
Dim partGravity#(1000)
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
Dim exHurt(no_explodes,optPlayLim)
;pools
Global no_pools=30
Dim pool(no_pools)
Dim poolType(no_pools)
Dim poolX#(no_pools)
Dim poolY#(no_pools)
Dim poolZ#(no_pools)
Dim poolA#(no_pools)
Dim poolSize#(no_pools)
Dim poolAlpha#(no_pools)
Dim poolState(no_pools)