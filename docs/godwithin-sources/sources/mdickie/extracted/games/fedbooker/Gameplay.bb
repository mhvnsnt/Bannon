;-------------------------------------------------------------------------
;/////////////////////////// FEDERATION BOOKER ///////////////////////////
;-------------------------------------------------------------------------
;~~~~~~~~~~~~~~~~~~~~~ Copyright © Mat Dickie 2003 ~~~~~~~~~~~~~~~~~~~~~~~
;~~~~~~~~~~ This program may not be re-released under any other ~~~~~~~~~~
;~~~~~~~ identity or sold commercially without express permission. ~~~~~~~
;~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~

AppTitle "Federation Booker"
Graphics 800,600,16,1
SetBuffer BackBuffer()
AutoMidHandle True
SeedRnd(MilliSecs()) 
MoveMouse 450,400
Global chSong
Global sSong=LoadSound("music/MWrestling.wav")

;FONTS
Global font0=LoadFont("helvetica",12,0,0,0)
Global font1=LoadFont("helvetica",15,1,0,0)
Global font1b=LoadFont("helvetica",18,1,0,0)
Global font2=LoadFont("helvetica",25,1,0,0)
Global font3=LoadFont("helvetica",40,1,0,0)
;intro material
Global gFedTile=LoadImage("gfx/fedtile.bmp")
Dim gFrame(7)
For count=1 To 7
 gFrame(count)=LoadImage("gfx/mdickie0"+count+".bmp")
 MaskImage gFrame(count),255,0,255
Next
Global sLift1=LoadSound("sfx/pain2.wav")
Global sLift2=LoadSound("sfx/pain1.wav")
Global sDrop=LoadSound("sfx/pain3.wav")
Global sFaller=LoadSound("sfx/fall.wav")
Global sCrash=LoadSound("sfx/bike.wav")
Global sAgony=LoadSound("sfx/pain4.wav")
Global sLaugh=LoadSound("sfx/crowd_laugh.wav")

;---------------------------------------------------------------------------------------
;INTRO
;------------------------------------------------------------------------------------------
Intro()
Function Intro()
 ClsColor 0,0,0
 timer=CreateTimer(60)
 go=0 : gotim=0 : animtim=0 : frame=1
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	animtim=animtim+1
	If animtim>20 
	 If KeyDown(1) Or KeyDown(3) Then go=-1
	 If KeyDown(28) Or KeyDown(2) Or JoyDown(1) Or MouseDown(1) Then go=1
	EndIf
	
	;sequence
	If KeyDown(203) And animtim>3 Then animtim=animtim-3
	If KeyDown(205) And animtim<370 Then animtim=animtim+2
	frame=1
	If animtim>80 Then frame=2
	If animtim=80 Then PlaySound sLift1
	If animtim>135 Then frame=3
	If animtim=135 Then PlaySound sLift2
	If animtim>155 Then frame=2
	If animtim=175 Then PlaySound sLift2
	If animtim>175 Then frame=3
	If animtim>225 Then frame=4
	If animtim=225 Then PlaySound sLift1
	If animtim>300 Then frame=3
	If animtim>320 Then frame=4
	If animtim=320 Then PlaySound sLift1
	If animtim>335 Then frame=5
	If animtim=335 Then PlaySound sDrop
	If animtim=340 Then PlaySound sFaller
	If animtim>350 Then frame=6
	If animtim=350 Then PlaySound sCrash : PlaySound sAgony
	If animtim=365 Then PlaySound sLaugh
	If animtim>370 Then frame=7
	If animtim>510 Then go=1
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  ;loading
  If go<>0
   SetFont font3
   Outline("Loading...",400,450,150,0,0,200,200,200)
  EndIf
  ;images
  DrawImage gFrame(frame),400,260
  ;SetFont font1
  ;Text 400,10,animtim,1,1
	
  Flip	

  ;big screenshot (F12)
  If KeyHit(88)    
   screenshot = CreateImage(800,600)
   GrabImage screenshot,400,300
   tmp = MilliSecs()/10
   SaveImage(screenshot,"screen" + tmp + ".bmp")
  EndIf

 Wend
 FreeTimer(timer)
 For count=1 To 7
  FreeImage gFrame(count)
 Next
 FreeSound sLift1
 FreeSound sLift2
 FreeSound sDrop
 FreeSound sFaller
 FreeSound sCrash
 FreeSound sAgony
 FreeSound sLaugh
End Function

;-----------------------------------------------------------------------------------------
;Load up
;--------------------------------------------------------------------------------------
LoopSound sSong
chSong=PlaySound(sSong)

;INCLUDES
Include "frames.bb"
Include "values.bb"
Include "anims.bb"
Include "moves.bb"
Include "moves_spec.bb"
Include "moves_ground.bb"
Include "menus.bb"
Include "create.bb"
Include "promos.bb" 
Include "booking.bb" 
Include "news.bb" 

;------------ MAIN LOOP (Destiny Provider) -----------------
Global screen=1
fed=1
If onair=0 Then screen=-1 ;start at new night
If onair=0 And gamestate=0 Then screen=45
If KeyDown(57) Then screen=45
Repeat
 If screen=-1 Then NewNight()
 If screen=1 Then Titles()
 If screen=2 Then SelectFed(1) ;for viewing
 If screen=3 Then CreateProfile()
 If screen=4 Then CreateStyle(0)
 If screen=5 Then Main()
 If screen=6 Then MatchSetup()
 If screen=7 Then ArenaSetup()
 If screen=8 Then Options()
 If screen=9 Then WrestlerSetup(0);get wrestlers
 If screen=10 Then RedefineKeys()
 If screen=11 Then RedefinePad()
 If screen=12 Then WrestlerSetup(1);get refs
 If screen=13 Then TeamSetup()
 If screen=14 Then CreateCopy()
 If screen=15 Then WrestlerSetup(2);edit select
 If screen=16 Then ItemSetup()
 If screen=17 Then Credits()
 If screen=18 Then WrestlerSetup(3);roster view
 If screen=19 Then Aftermath()
 If screen=20 Then Training()
 If screen=21 Then WrestlerSetup(4);trainee select
 If screen=22 Then CreateGimmick()
 If screen=23 Then CreateStyle(1) ;training moves
 If screen=24
  For fed=1 To 6
   News()
  Next
  fed=1
 EndIf
 If screen=25 Then BuyWrestler()
 If screen=26 Then WrestlerSetup(5);buy select
 If screen=27 Then SelectFed(2) ;for editing
 If screen=28 Then SelectFed(3) ;for buying
 If screen=29 Then EndNight()
 If screen=30 Then WrestlerSetup(6) ;renew select
 If screen=31 Then RenewWrestler()
 If screen=32 Then WrestlerSetup(7) ;release select
 If screen=33 Then ReleaseWrestler()
 If screen=34 Then SellWrestler(0) ;your sell
 If screen=35 Then SellWrestler(1) ;their buy
 If screen=36 Then WrestlerSetup(8) ;sell select
 If screen=37 Then SelectFed(4) ;for selling to
 If screen=38 Then WorldMenu()
 If screen=39 Then WrestlerSetup(9) ;inter select
 If screen=40 Then Calendar()
 If screen=41 Then Charts(1)
 If screen=42 Then WorldLeaders(1)
 If screen=43 Then Production()
 If screen=44 Then ResetMenu()
 If screen=45 Then Welcome()
 If screen=46 Then WorldLeaders(2)
 If screen=47 Then SelectFed(5)
 If screen=48 Then TitleHistory()
 If screen=49 Then SelectFed(6)
 If screen=50 Then BusinessHistory()
 If screen=51 Then SelectFed(7)
 If KeyDown(56) And KeyDown(45) Then screen=0
Until screen=0
End

;////////// 5. MAIN ///////////////////////////////////////////////////
Function Main()
 If sparring=0 And viewing=0 And promo<>101 And promo<>102 Then segment=segment+1
 StopChannel chSong
 LoopSound sCrowd(1)
 chCrowd=PlaySound(sCrowd(1))
 ChannelVolume chCrowd,0.3
 ClsColor 0,0,0
 For cyc=1 To no_wrestlers+no_refs
  pJob(cyc)=0
  For checker=1 To no_refs
   pJob(no_wrestlers+checker)=1
  Next
 Next
 ;show status
 Cls
  Loading(0)
  SetFont font1
  Color 255,255,255
  Text 400,540,"Setting up the arena...",1,1
 Flip
 LoadChars() ;get the char() values
 ;ARENA DATA
 ;fed specifics
 If fed=5
  Repeat
   optBG=Rnd(1,no_bgs)
  Until optBG<>1 And optBG<>4 And optBG<>5 And optBG<>6 And optBG<>8 And optBG<>9
 EndIf
 ;figure out focus set
 optFocus=0
 If optCage=0 And tempApron=4 Then optFocus=1 
 If optCage=0 And matchtype=0
  If tempApron=1 Or tempApron=2 Or tempApron=3 Then optApron=4 : optFocus=1
 EndIf
 ;calculate which ropes
 gRopes=gRopes1
 If optRing=0 Then gRopes=gRopes5
 If optRing=6 Then gRopes=gRopes2
 If optRing=7 Then gRopes=gRopes3
 If optRing=8 Then gRopes=gRopes4
 ;put it together
 If promo=41 Then optCrowd=0
 optFront=1 : optCageTop=0
 gBG=gfxBG(optBG)
 gGround=gfxGround(optGround)
 gApron=gfxApron(optApron)
 gRing=gfxRing(optRing)
 randy=Rnd(1,no_crowds)
 gCrowd1=gfxCrowd(randy)
 Repeat
  randy=Rnd(1,no_crowds)
  gCrowd2=gfxCrowd(randy)
 Until gCrowd2<>gCrowd1
 Repeat
  randy=Rnd(1,no_crowds)
  gCrowd3=gfxCrowd(randy)
 Until gCrowd3<>gCrowd1 And gCrowd3<>gCrowd2
 gVideo(2)=fedLogo(fed)
 gVideo(0)=CreateImage(149,73)
 gVideo(3)=CreateImage(149,73)
 gVideo(6)=gPPVid(optApron)
 If optSigns=1
  For count=1 To 10
   gSign(count)=Rnd(0,no_signs) : signX#(count)=Rnd(-790,790) : signY#(count)=Rnd(110,120)
  Next
 EndIf
 filmfoc=Rnd(1,no_plays) : vid=1
 gassed=0
 ;MATCH DATA
 dqs=0 : warzone=0 : leader=0 : playing=1
 If rules=2 Then dqs=1
 winner=0 : loser=0 : matchstate=0 : wintype=0
 If optEntrances=1 Then matchtim=200 Else matchtim=300
 enterslot=0 : rMins=0 : rSecs=0 : interResult=0
 ;promo init
 promotim=promoLength(promo)
 If optEntrances=0 Then promotim=promotim+200
 actor1=0 : actor2=0
 If promoActor1(promo)=1 Then actor1=1
 If promoActor2(promo)>0 And promoActor2(promo)<>3 
  If teams=0 Or promoActor2(promo)=1 Then actor2=2
  If teams>0 And promoActor2(promo)=2
   For count=1 To no_wrestlers
    If pTeam(count)=2 Then actor2=count
   Next
  EndIf
 EndIf
 If promoActor1(promo)=3 Then actor1=no_wrestlers+1
 If promoActor2(promo)=3 Then actor2=no_wrestlers+1
 play1=0 : play2=0 : play3=0 : play4=0
 play5=0 : play6=0 : play7=0 : play8=0
 ;promo logic
 promoTrue=0
 If promoLogic(promo)=0 Then promoTrue=1
 If promoLogic(promo)=1 And charHeel(pChar(actor1))=0 Then promoTrue=1 ;ready to run heel?
 If promoLogic(promo)=2 And charHeel(pChar(actor1))=1 Then promoTrue=1 ;ready to turn face?
 If promoLogic(promo)=3 ;established friends?
  If charFriend(pChar(actor1))=pChar(actor2) Or charManager(pChar(actor1))=pChar(actor2) Or charFriend(pChar(actor2))=pChar(actor1) Or charManager(pChar(actor2))=pChar(actor1) Then promoTrue=1 
 EndIf
 If promoLogic(promo)=4 ;established enemies?
  If charEnemy(pChar(actor1))=pChar(actor2) Or charEnemy(pChar(actor2))=pChar(actor1) Then promoTrue=1 
 EndIf
 If promoLogic(promo)=5 And charContract(pChar(actor1))=<1 Then promoTrue=1 ;leaving?
 If promoLogic(promo)=6 And fedChampWorld(fed)=pChar(actor1) Then promoTrue=1 ;world champ?
 If promoLogic(promo)=7 And fedChampInter(fed)=pChar(actor1) Then promoTrue=1 ;inter champ?
 If promoLogic(promo)=8 And (fedChampTag1(fed)=pChar(actor1) Or fedChampTag1(fed)=pChar(actor2)) Then promoTrue=1 ;tag champ?
 If promo=no_promos-2 ;tribute
  If tempApron=5 Then promoTrue=1 Else promoTrue=0 
 EndIf
 If promo=no_promos-1 ;charity
  If tempApron=6 Then promoTrue=1 Else promoTrue=0 
 EndIf
 ;temporray productions for intro
 If promo=101
  For count=1 To 19
   fedProd(fed,count)=prodTime(count)
  Next
 EndIf
 ;championships
 champLine=0 : oldBooker=fedBooker(fed)
 If no_wrestlers>4 And teams>0 Then optChamps=0
 If optChamps=0 Then champLine=0
 If optChamps=2 Then champLine=1
 If optChamps=3 Then champLine=2
 If optChamps=4 Then champLine=3
 If optChamps=5 Then champLine=4
 If optChamps=6 Then champLine=5
 If optChamps=7 Then champLine=6
 If optChamps=8 Then champLine=7
 ;optDifficulty issues
 GetDifficulty()
 ;team setup
 If teams=2
  tmLegal(1)=guy1 : tmLegal(2)=guy2
  tmGuys(1)=guysleft1 : tmGuys(2)=guysleft2
  tmEnemy(1)=2 : tmEnemy(2)=1
 EndIf
 ;get managers
 no_managers=0
 If sparring=0 And viewing=0
  For cyc=1 To no_wrestlers
   pManager(cyc)=charManager(pChar(cyc))
   For count=1 To no_plays
    If pChar(count)=pManager(cyc) Then pManager(cyc)=0
   Next
   If pManager(cyc)>0 And no_wrestlers=<10 And optManagers=1 And fedAvailable(fed)-no_plays>0 And charInjury(pManager(cyc))=0 And charVacant(pManager(cyc))=0 And charTrain(pManager(cyc))=0
    no_managers=no_managers+1 : no_plays=no_plays+1
    pChar((no_wrestlers+no_refs)+no_managers)=pManager(cyc)
    pManaging((no_wrestlers+no_refs)+no_managers)=cyc
    If cyc=1 And interChar<>fedBooker(1) And interWeek=week And interMonth=month Then pControl((no_wrestlers+no_refs)+no_managers)=3
   EndIf
  Next
 EndIf
 ;promo bystander
 If promo>0
  If promoActor1(promo)=-1 Or promoActor2(promo)=-1
   no_managers=no_managers+1 : no_plays=no_plays+1
   pChar((no_wrestlers+no_refs)+no_managers)=20
   If promo=10 Then pChar((no_wrestlers+no_refs)+no_managers)=12
   pManaging((no_wrestlers+no_refs)+no_managers)=0
   If promoActor1(promo)=-1 Then actor1=(no_wrestlers+no_refs)+no_managers
   If promoActor2(promo)=-1 Then actor2=(no_wrestlers+no_refs)+no_managers
  EndIf
 EndIf
 ;get interferences
 If optInters>0 And no_wrestlers=<10 And fedAvailable(fed)-no_plays>0 And sparring=0 And viewing=0
  no_inters=optInters
  If no_inters>fedAvailable(fed)-no_plays Then no_inters=fedAvailable(fed)-no_plays
  For cyc=1 To no_inters
   Repeat 
    guyout=0
    randy=Rnd(0,20) : rando=Rnd(1,no_wrestlers)
    pChar((no_wrestlers+no_refs+no_managers)+cyc)=fedRoster(fed,Rnd(1,fedSize(fed)))
    If week=4 And month=2 And fedProd(fed,19)=prodTime(19) Then pChar((no_wrestlers+no_refs+no_managers)+cyc)=fedRoster(3,Rnd(1,fedSize(3)));UK tour
    If week=4 And month=9 And fedProd(fed,19)=prodTime(19) Then pChar((no_wrestlers+no_refs+no_managers)+cyc)=fedRoster(4,Rnd(1,fedSize(4)));JAP tour
    If randy=>7 And randy=<12 And charFriend(pChar(rando))>0 Then pChar((no_wrestlers+no_refs+no_managers)+cyc)=charFriend(pChar(rando))
    If randy=>13 And randy=<18 And charEnemy(pChar(rando))>0 Then pChar((no_wrestlers+no_refs+no_managers)+cyc)=charEnemy(pChar(rando))
    If randy=19 And fedProd(fed,19)=prodTime(19) And charRealEnemy(pChar(rando))>0 Then pChar((no_wrestlers+no_refs+no_managers)+cyc)=charRealEnemy(pChar(rando))
    If randy=20 And fedProd(fed,19)=prodTime(19) Then pChar((no_wrestlers+no_refs+no_managers)+cyc)=Rnd(1,no_chars)
    For count=1 To no_plays
     If pChar(count)=pChar((no_wrestlers+no_refs+no_managers)+cyc) Then guyout=1
    Next
    ;If charInjury(pChar((no_wrestlers+no_refs+no_managers)+cyc))>2 Or charVacant(pChar((no_wrestlers+no_refs+no_managers)+cyc))>0 Or charTrain(pChar((no_wrestlers+no_refs+no_managers)+cyc))>0 Then guyout=1
   Until guyout=0 ;*this may cause a crash if there aren't enough chars!*
   If timelim>5 Then maxxer=timelim Else maxxer=20
   pInterfereTim((no_wrestlers+no_refs+no_managers)+cyc)=Rnd(4,maxxer)
   If optLength=1 Then pInterfereTim((no_wrestlers+no_refs+no_managers)+cyc)=pInterfereTim((no_wrestlers+no_refs+no_managers)+cyc)/2
   pInterfereSec((no_wrestlers+no_refs+no_managers)+cyc)=Rnd(0,59)
   no_plays=no_plays+1
  Next
 EndIf
 ;PLAYER DATA
 controller=0
 For cyc=1 To no_plays
  ;show status
  Cls
  Loading(cyc)
  SetFont font1
  Color 255,255,255
  Text 400,540,"Loading "+cyc+" of "+no_plays+" characters...",1,1
  Flip
  ;acknowledge use
  If cyc=<no_wrestlers+no_refs+no_managers
   charWorked(pChar(cyc))=1
   If cyc=<no_wrestlers And viewing=0 And sparring=0 And matchtype>0 And promo<>101 And promo<>102 Then charMatches(pChar(cyc))=charMatches(pChar(cyc))+1
  EndIf
  ;find default control method
  If controller=0 And pControl(cyc)>0 Then controller=pControl(cyc) : controlchar(pControl(cyc))=cyc
  ;initial variables
  If teams=0 Then pTeam(cyc)=cyc
  pJob(cyc)=0
  For checker=1 To no_refs
   pJob(no_wrestlers+checker)=1
  Next
  For checker=1 To no_managers
   pJob((no_wrestlers+no_refs)+checker)=2  
  Next
  For checker=1 To no_inters
   pJob((no_wrestlers+no_refs+no_managers)+checker)=3  
  Next
  If pJob(cyc)=1
    wX#(cyc)=Rnd(-150,150)
    pY#(cyc)=Rnd(175,200)
    pInside(cyc)=1 : pOut(cyc)=1 : pOutTim(cyc)=0
  EndIf
  If optEntrances=1 And pJob(cyc)<>1
    If pJob(cyc)=2 Then wX#(cyc)=-680 Else wX#(cyc)=-650 
    pY#(cyc)=190
    pInside(cyc)=0 : pOut(cyc)=0 : pOutTim(cyc)=500
  EndIf
  If optEntrances=0 And pJob(cyc)<>1
    If teams>0
     If pTeam(cyc)=1 Then wX#(cyc)=Rnd(-190,-50) : pDir(cyc)=0 Else wX#(cyc)=Rnd(50,190) : pDir(cyc)=1
    Else 
     wX#(cyc)=Rnd(-190,190)
    EndIf
    If pJob(cyc)=2 Then pY#(cyc)=Rnd(410,450) : pInside(cyc)=0 Else pY#(cyc)=Rnd(180,300) : pInside(cyc)=1
    pOut(cyc)=1 : pOutTim(cyc)=0
  EndIf
  If pJob(cyc)=3
    wX#(cyc)=-650 : pY#(cyc)=190
    pInside(cyc)=0 : pOut(cyc)=0 : pOutTim(cyc)=2000
  EndIf
  pOldX#(cyc)=wX#(cyc)
  pOldY#(cyc)=pY#(cyc)
  pCountSpeed(cyc)=80
  pCrouchFrame(cyc)=400
  pDeadFrame(cyc)=370
  pBreathe(cyc)=150
  pTBreathe(cyc)=80
  pTauntSpeed(cyc)=80
  lLeft(cyc)=-800
  lRight(cyc)=800
  lTop(cyc)=105
  lBot(cyc)=555
  pFriction(cyc)=0
  pTBFriction(cyc)=0
  pNowhere(cyc)=0
  ;reset states
  pAnim(cyc)=0
  pAnimTim(cyc)=0
  pInjured(cyc)=charInjury(pChar(cyc))
  If pInjured(cyc)>1 Then pInjured(cyc)=1
  pBloody(cyc)=0
  pDazed(cyc)=0
  pDazeTim(cyc)=0
  pReady(cyc)=1
  pPinning(cyc)=0
  pPinner(cyc)=0
  pSpecial(cyc)=0
  pSubmitting(cyc)=0
  pTapping(cyc)=0
  pHolding(cyc)=0
  pCarrying(cyc)=0
  pSpeaking(cyc)=0
  pCounting(cyc)=0
  pCounter(cyc)=0
  pCount(cyc)=0
  pMatchState(cyc)=0
  pFallsFor(cyc)=0
  pFallsAgainst(cyc)=0
  tmFallsFor(cyc)=0
  tmFallsAgainst(cyc)=0
  If pJob(cyc)=0 And optEntrances=1
   enterslot=enterslot+1
   pEnterPos(cyc)=enterslot
  EndIf
  tmPos1(cyc)=0 : tmPos2(cyc)=0
  tmPos3(cyc)=0 : tmPos4(cyc)=0
  ;init AI
  If teams=0 Then wTX1#(cyc)=Rnd(-190,190)
  If teams>0 And pTeam(cyc)=1 Then wTX1#(cyc)=Rnd(-190,-50)
  If teams>0 And pTeam(cyc)=2 Then wTX1#(cyc)=Rnd(50,190)
  wTX2#(cyc)=wTX1#(cyc)+10
  pTY1#(cyc)=Rnd(220,300)
  pTY2#(cyc)=pTY1#(cyc)+10
  Repeat
   pFoc(cyc)=Rnd(1,no_plays)
  Until pFoc(cyc)<>cyc
  pWalkAtt(cyc)=0
  pNowhere(cyc)=0
  pTurned(cyc)=0
  ;managers
  If pJob(cyc)=2 
   pTeam(cyc)=pTeam(pManaging(cyc)) : pEnterPos(cyc)=pEnterPos(pManaging(cyc))
   If pEnterPos(cyc)=0
    wX#(cyc)=Rnd(-10,10)
    pY#(cyc)=Rnd(240,260)
    pInside(cyc)=1 : pOut(cyc)=1
    pOutTim(cyc)=0
   EndIf 
  EndIf
  ;interferes
  If pJob(cyc)=3
   pTeam(cyc)=pTeam(Rnd(0,no_wrestlers)) 
   For count=1 To no_wrestlers
    If pChar(cyc)=pFriend(count) Then pTeam(cyc)=pTeam(count)
    If pChar(cyc)=pEnemy(count)
     Repeat
      pTeam(cyc)=pTeam(Rnd(1,no_wrestlers)) 
     Until pTeam(cyc)<>pTeam(count)
    EndIf
   Next
  EndIf
  ;get statistics
  pName$(cyc)=charName$(pChar(cyc))
  If pJob(cyc)=0
   gfxHead(cyc)=charHead1(pChar(cyc))
   gfxBody(cyc)=charBody1(pChar(cyc))
   gfxLegs(cyc)=charLegs1(pChar(cyc))
  Else
   gfxHead(cyc)=charHead2(pChar(cyc))
   gfxBody(cyc)=charBody2(pChar(cyc))
   gfxLegs(cyc)=charLegs2(pChar(cyc))
  EndIf
  If pJob(cyc)=1
   gfxHead(cyc)=charHead3(pChar(cyc))
   gfxBody(cyc)=charBody3(pChar(cyc))
   gfxLegs(cyc)=charLegs3(pChar(cyc))
  EndIf
  If matchtype=0
   gfxHead(cyc)=charHead2(pChar(cyc))
   gfxBody(cyc)=charBody2(pChar(cyc))
   gfxLegs(cyc)=charLegs2(pChar(cyc))
  EndIf
  attPop(cyc)=charPop(pChar(cyc))
  attEnd(cyc)=charEnd(pChar(cyc))
  attTough(cyc)=charTough(pChar(cyc))
  attStr(cyc)=charStr(pChar(cyc))
  attSkl(cyc)=charSkl(pChar(cyc))
  attAgl(cyc)=charAgl(pChar(cyc))
  attTheme(cyc)=charTheme(pChar(cyc))
  attPitch(cyc)=charPitch(pChar(cyc))
  pFriend(cyc)=charFriend(pChar(cyc))
  pEnemy(cyc)=charEnemy(pChar(cyc))
  pManager(cyc)=charManager(pChar(cyc))
  pHeel(cyc)=charHeel(pChar(cyc))
  pStandStyle(cyc)=charStandStyle(pChar(cyc))
  pRunStyle(cyc)=charRunStyle(pChar(cyc))
  pSpecialStand(cyc)=charSpecialStand(pChar(cyc))
  pSpecialRun(cyc)=charSpecialRun(pChar(cyc))
  pBeltStyle(cyc)=charBeltStyle(pChar(cyc))
  ;weapon logic
  attWeapon(cyc)=0
  If fedProd(fed,15)=prodTime(15) Then attWeapon(cyc)=charWeapon(pChar(cyc))
  If pJob(cyc)=1 Then attWeapon(cyc)=0
  If promo>0 And actor1=cyc Then attWeapon(cyc)=3
  If promo>0 And actor2=cyc Then attWeapon(cyc)=3
  ;championships
  If pJob(cyc)<>1
   If fedChampTag1(fed)=pChar(cyc)
    attWeapon(cyc)=6
    If teams>0 And pJob(cyc)=0 And matchtype>0 And optChamps=1 Then champLine=3 : oldTagChamp1=pChar(cyc)
   EndIf
   If fedChampTag2(fed)=pChar(cyc)
    attWeapon(cyc)=6
    If teams>0 And pJob(cyc)=0 And matchtype>0 And optChamps=1 Then champLine=3 : oldTagChamp2=pChar(cyc)
   EndIf
   If fedChampWorld(fed)=pChar(cyc)
    attWeapon(cyc)=4
    If teams=0 And pJob(cyc)=0 And matchtype>0 And optChamps=1 Then champLine=1 : oldWorldChamp=pChar(cyc)
   EndIf
   If fedChampInter(fed)=pChar(cyc)
    attWeapon(cyc)=5
    If teams=0 And pJob(cyc)=0 And champLine=0 And matchtype>0 And optChamps=1 Then champLine=2 : oldInterChamp=pChar(cyc)
   EndIf
  EndIf
  ;rest of style
  pPunchStyle(cyc)=charPunchStyle(pChar(cyc))
  pKickStyle(cyc)=charKickStyle(pChar(cyc))
  pBigStyle(cyc)=charBigStyle(pChar(cyc))
  pStompStyle(cyc)=charStompStyle(pChar(cyc))
  pCrushStyle(cyc)=charCrushStyle(pChar(cyc))
  pFlyStyle(cyc)=charFlyStyle(pChar(cyc))
  pSplashStyle(cyc)=charSplashStyle(pChar(cyc))
  pSellFrameA(cyc)=charSellFrameA(pChar(cyc))
  pSellFrameB(cyc)=charSellFrameB(pChar(cyc))
  pPinStyle(cyc)=charPinStyle(pChar(cyc))
  pTaunt1(cyc)=charTaunt1(pChar(cyc))
  pTaunt2(cyc)=charTaunt2(pChar(cyc))
  pTaunt3(cyc)=charTaunt3(pChar(cyc))
  pTaunt4(cyc)=charTaunt4(pChar(cyc))
  pTaunt5(cyc)=charTaunt5(pChar(cyc))
  pTauntX(cyc)=charTauntX(pChar(cyc))
  If pJob(cyc)=1 ;ref taunts 
   pTaunt2(cyc)=24 : pTaunt3(cyc)=25
   pTaunt4(cyc)=12 : pTaunt5(cyc)=6
  EndIf
  movSpec(cyc)=movSpecial(charMovSpec(pChar(cyc)))
  movA(cyc)=movNorm(charMovA(pChar(cyc)))
  movAUp(cyc)=movNorm(charMovAUp(pChar(cyc)))
  movADown(cyc)=movNorm(charMovADown(pChar(cyc)))
  movALeft(cyc)=movNorm(charMovALeft(pChar(cyc)))
  movARight(cyc)=movNorm(charMovARight(pChar(cyc)))
  movB(cyc)=movNorm(charMovB(pChar(cyc)))
  movBUp(cyc)=movNorm(charMovBUp(pChar(cyc)))
  movBDown(cyc)=movNorm(charMovBDown(pChar(cyc)))
  movBLeft(cyc)=movNorm(charMovBLeft(pChar(cyc)))
  movBRight(cyc)=movNorm(charMovBRight(pChar(cyc)))
  movC(cyc)=movNorm(charMovC(pChar(cyc)))
  movCUp(cyc)=movNorm(charMovCUp(pChar(cyc)))
  movCDown(cyc)=movNorm(charMovCDown(pChar(cyc)))
  movCLeft(cyc)=movNorm(charMovCLeft(pChar(cyc)))
  movCRight(cyc)=movNorm(charMovCRight(pChar(cyc)))
  subAHead(cyc)=movHead(charSubAHead(pChar(cyc)))
  subBHead(cyc)=movHead(charSubBHead(pChar(cyc)))
  subCHead(cyc)=movHead(charSubCHead(pChar(cyc)))
  subALegs(cyc)=movLegs(charSubALegs(pChar(cyc)))
  subBLegs(cyc)=movLegs(charSubBLegs(pChar(cyc)))
  subCLegs(cyc)=movLegs(charSubCLegs(pChar(cyc)))
  ;use statistics
  maxHealth=200
  pHealth(cyc)=charHealth(pChar(cyc))
  If viewing=1 Then pInjured(cyc)=0 : pHealth(cyc)=200
  If optLength=1 Then pHealth(cyc)=pHealth(cyc)/2 : maxHealth=100
  pHealthMax(cyc)=pHealth(cyc)
  pHP(cyc)=100
  pDefSpeed#(cyc)=1.0+(Float(attAgl(cyc))/50)
  pSpeed#(cyc)=pDefSpeed#(cyc)
  If pInjured(cyc)>0 Then pSpeed#(cyc)=0.5
  pStandFrame(cyc)=Stance(pStandStyle(cyc))
  pRunFrame(cyc)=Stance(pRunStyle(cyc))
  pTauntFrame(cyc)=TauntFrameA(pTaunt1(cyc))
  pHeat(cyc)=50
  ;build character
  pHead(cyc)=LoadAnimImage(dirHead$(gfxHead(cyc)),30,30,0,HeadFlip)
  MaskImage pHead(cyc),255,0,255
  pHeadFlip(cyc)=CopyImage(pHead(cyc))
  ScaleImage pHeadFlip(cyc),-1,1
  pBody(cyc)=LoadAnimImage(dirBody$(gfxBody(cyc)),105,65,0,BodyFlip)
  MaskImage pBody(cyc),255,0,255
  pBodyFlip(cyc)=CopyImage(pBody(cyc))
  ScaleImage pBodyFlip(cyc),-1,1
  pLegs(cyc)=LoadAnimImage(dirLegs$(gfxLegs(cyc)),130,70,0,LegsFlip)
  MaskImage pLegs(cyc),255,0,255
  pLegsFlip(cyc)=CopyImage(pLegs(cyc))
  ScaleImage pLegsFlip(cyc),-1,1
  ;store old values
  charOldHealth(pChar(cyc))=charHealth(pChar(cyc))
  charOldPop(pChar(cyc))=charPop(pChar(cyc))
  If charTrain(pChar(cyc))<>2 And charTrain(pChar(cyc))<>8 Then charOldEnd(pChar(cyc))=charEnd(pChar(cyc))
  If charTrain(pChar(cyc))<>3 And charTrain(pChar(cyc))<>8 Then charOldStr(pChar(cyc))=charStr(pChar(cyc))
  If charTrain(pChar(cyc))<>4 And charTrain(pChar(cyc))<>8 Then charOldSkl(pChar(cyc))=charSkl(pChar(cyc))
  If charTrain(pChar(cyc))<>5 And charTrain(pChar(cyc))<>8 Then charOldAgl(pChar(cyc))=charAgl(pChar(cyc))
  If charTrain(pChar(cyc))<>6 And charTrain(pChar(cyc))<>8 Then charOldCharm(pChar(cyc))=charCharm(pChar(cyc))
  If charTrain(pChar(cyc))<>7 And charTrain(pChar(cyc))<>8 Then charOldTough(pChar(cyc))=charTough(pChar(cyc))
  charOldHap(pChar(cyc))=charHap(pChar(cyc))
  charOldAtt(pChar(cyc))=charAtt(pChar(cyc))
 Next
 ;show status
 Cls
  Loading(0)
  SetFont font1
  Color 255,255,255
  Text 400,540,"Loading items and weapons...",1,1    
 Flip
 ;load items
 counter=0
 If optRailings=1 Then no_items=no_items+10 Else no_items=no_items+1 ;account for compulsaries
 For cyc=1 To no_items
  If optItems>0 And optItems<no_itemOpts Then iType(cyc)=optItems Else iType(cyc)=Rnd(1,items_available)
  If optItems=no_itemOpts-1 ;one of each
   counter=counter+1
   If counter>items_available Then counter=1
   iType(cyc)=counter
  EndIf
  If optItems=no_itemOpts ;standard
   randy=Rnd(0,3)
   If randy=<1 Then iType(cyc)=1
   If randy=2 Then iType(cyc)=4
   If randy=3 Then iType(cyc)=7
  EndIf
  rando=0
  If optItemLoc=0 Then rando=Rnd(1,4)
  If optItemLoc=1 Or rando=1 Then iX#(cyc)=Rnd(350,700) : iY#(cyc)=Rnd(200,550)
  If optItemLoc=2 Or rando=2 Then iX#(cyc)=Rnd(-700,-350) : iY#(cyc)=Rnd(200,550)
  If optItemLoc=3 Or rando=3 Then iX#(cyc)=Rnd(-350,350) : iY#(cyc)=Rnd(410,550)
  If optItemLoc=4 Or rando=4 Then iX#(cyc)=Rnd(-180,180) : iY#(cyc)=Rnd(170,310)
  iDir(cyc)=Rnd(0,1)
  If cyc=1 ;announcers desk
   If sparring=1 Or viewing=1 Then iType(cyc)=1 Else iType(cyc)=0
   iDir(cyc)=1
   If matchtype=0 And optFocus=1 Then iX#(cyc)=60 : iY#(cyc)=220 Else iX#(cyc)=450 : iY#(cyc)=220
  EndIf
  If cyc=>2 And cyc=<10 And optRailings=1 ;railings
   iType(cyc)=6 : iDir(cyc)=0 : iY#(cyc)=185
   If cyc=2 Then iX#(cyc)=-795
   If cyc=3 Then iX#(cyc)=-550
   If cyc=4 Then iX#(cyc)=-450
   If cyc=5 Then iX#(cyc)=-350
   If cyc=6 Then iX#(cyc)=350
   If cyc=7 Then iX#(cyc)=450
   If cyc=8 Then iX#(cyc)=550
   If cyc=9 Then iX#(cyc)=650
   If cyc=10 Then iX#(cyc)=750
  EndIf
  i(cyc)=LoadAnimImage(iGfx$(iType(cyc)),170,120,0,8)
  MaskImage i(cyc),255,0,255
  iState(cyc)=0 
  iFrame(cyc)=0 
  iCarrier(cyc)=0
 Next
 ;load weapons
 counter=0
 If optChamps=2 Or optChamps=3 Then no_weaps=no_weaps+1
 If optChamps=4 Then no_weaps=no_weaps+2
 For cyc=1 To no_weaps
  If optWeaps>0 And optWeaps<no_weapOpts
   weapType(cyc)=optWeaps ;specific
  Else 
   weapType(cyc)=Rnd(1,weaps_available) ;random
   randy=Rnd(0,2)
   If randy>0 And weapType(cyc)=12 Then weapType(cyc)=1
   If randy=0 And weapType(cyc)=7 Then weapType(cyc)=1
  EndIf
  If optWeaps=no_weapOpts-1 ;one of each
   counter=counter+1
   If counter>weaps_available Then counter=1
   weapType(cyc)=counter
  EndIf
  If optWeaps=no_weapOpts
   randy=Rnd(0,4)
   If randy=<1 Then weapType(cyc)=1
   If randy=2 Then weapType(cyc)=3
   If randy=3 Then weapType(cyc)=9
   If randy=4 Then weapType(cyc)=10
  EndIf
  rando=0
  If optItemLoc=0 Then rando=Rnd(1,4)
  If optItemLoc=1 Or rando=1 Then weapX#(cyc)=Rnd(350,700) : weapY#(cyc)=Rnd(200,550)
  If optItemLoc=2 Or rando=2 Then weapX#(cyc)=Rnd(-700,-350) : weapY#(cyc)=Rnd(200,550)
  If optItemLoc=3 Or rando=3 Then weapX#(cyc)=Rnd(-350,350) : weapY#(cyc)=Rnd(405,550)
  If optItemLoc=4 Or rando=4 Then weapX#(cyc)=Rnd(-180,180) : weapY#(cyc)=Rnd(170,310)
  If weapType(cyc)=4 Or weapType(cyc)=5 Then weapType(cyc)=1
  If weapType(cyc)=6 Then weapType(cyc)=3
  ;get crown new belts
  If optChamps=2 Then weapType(1)=4 : weapX#(1)=0 : weapY#(1)=420
  If optChamps=3 Then weapType(1)=5 : weapX#(1)=0 : weapY#(1)=420
  If optChamps=4 Then weapType(1)=6 : weapX#(1)=-10 : weapY#(1)=415 : weapType(2)=6 : weapX#(2)=10 : weapY#(2)=425
  weap(cyc)=LoadAnimImage(weapGfx$(weapType(cyc)),170,120,0,2)
  MaskImage weap(cyc),255,0,255
  If weapType(cyc)=3 And optItemLoc=0
   weapX#(cyc)=Rnd(400,500)
   weapY#(cyc)=220
  EndIf
  weapDir(cyc)=Rnd(0,1)
  weapCarrier(cyc)=0 
 Next
 ;get character weapons
 For cyc=1 To no_plays
  If attWeapon(cyc)>0 
   no_weaps=no_weaps+1
   weapType(no_weaps)=attWeapon(cyc)
   weap(no_weaps)=LoadAnimImage(weapGfx$(weapType(no_weaps)),170,120,0,2)
   MaskImage weap(no_weaps),255,0,255
   weapCarrier(no_weaps)=cyc
   pHolding(cyc)=no_weaps
   pStandFrame(cyc)=weapFrame(weapType(no_weaps)) : pRunFrame(cyc)=weapFrame(weapType(no_weaps))
   If weapType(no_weaps)=>4 And weapType(no_weaps)=<6
	  pStandFrame(cyc)=BeltStance(pBeltStyle(cyc))+BeltOff(weapType(no_weaps))
	  pRunFrame(cyc)=BeltStance(pBeltStyle(cyc))+BeltOff(weapType(no_weaps))
   EndIf
  EndIf
 Next
 ;init gore
 bloodSlot=1 : goreSlot=1 : exSlot=1
 ;cage
 cageFrontX=0 : cageFrontY=208
 cageSidesX=1 : cageSidesY=208
 cageBackX=1 : cageBackY=115
 gasX=0 : gasY=240
 setX=3 : setY=121
 ;init entertainment
 entScore=0 : entHard=0 : entExpect=0 : entHype=0 : entCharm=0
 For count=1 To no_wrestlers
  entScore=entScore+attPop(count)
  If champLine=1 And fedChampWorld(fed)=pChar(count) Then entScore=entScore+attPop(count)
  If champLine=2 And fedChampInter(fed)=pChar(count) Then entScore=entScore+(attPop(count)/2)
  If champLine=3
   If fedChampTag1(fed)=pChar(count) Or fedChampTag2(fed)=pChar(count) Then entScore=entScore+(attPop(count)/4)
  EndIf
  entCharm=entCharm+(charCharm(pChar(count))/2)
 Next
 entCharm=entCharm/no_wrestlers
 ;entertainment bonuses
 If teams=2 
  workers=(no_wrestlers/2)+1 
  If no_wrestlers=3 Then workers=2
 Else 
  workers=no_wrestlers
 EndIf
 If optChamps=2 Then entScore=entScore+(50*workers)
 If optChamps=3 Then entScore=entScore+(25*workers)
 If optChamps=4 Then entScore=entScore+(25*workers)
 If optChamps=5 Then entScore=entScore+(50*workers)
 If optChamps=6 Then entScore=entScore+(50*workers)
 If optChamps=7 Then entScore=entScore+(25*workers)
 If optChamps=8 Then entScore=entScore+(50*workers)
 CalcChemistry()
 If entChemistry=1 Then entScore=entScore+(25*workers)
 If entFeud=1 Then entScore=entScore+(entCharm*workers)
 ;productions
 If fedProd(fed,8)=prodTime(8) Then entScore=entScore+(10*workers)
 If fedProd(fed,9)=prodTime(9) Then entScore=entScore+(10*workers)
 If fedProd(fed,10)=prodTime(10) Then entScore=entScore+(10*workers)
 If interWeek=week And interMonth=month Then entScore=entScore*2
 entHype=entScore
 ;init crowd
 crowd1x=0 : crowd1y=0
 crowd2x=0 : crowd2y=0
 crowd3x=0 : crowd3y=0
 vCrowd#=1.0 : vTCrowd#=0.5 
 pCrowd#=8000 : pTCrowd#=8500 
 cam#=620 : camfoc=1 : cammove=0
 MoveMouse 400,300
 ;lighting
 lightOn=0
 lightI#=0 : lightType=1
 lightR#=Rnd(0,155) : lightG#=Rnd(0,155) : lightB#=Rnd(0,155)
 ;;;;;;;;
 If optSpeed=0 Then grate=60
 If optSpeed=1 Then grate=80
 If optSpeed=2 Then grate=100
 If optSpeed=3 Then grate=150
 If optSpeed=4 Then grate=450
 timer=CreateTimer(grate)
 testx=400 : testy=300
 go=0 : gotim=0 : paused=0 : difftim=0
 While go=0
  ;fffffffffffffffff FRAME RATE LOOP ffffffffffffffffffffffffffffffff  
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	difftim=difftim-1
	If difftim<1 Then difftim=0
	
	gotim=gotim+1
	If gotim>20 
	 If KeyDown(keyEscape)
	  If matchstate=1
	   winner=0 : matchstate=2 : keytim=30
	   PlaySound sBell : Pop(0,3,1) : entScore=entScore/2
	   For checker=1 To no_plays
  	    pMatchState(checker)=1
 	   Next
      EndIf
      If keytim=0 And matchstate=2 Then go=-1
	 EndIf
	 If KeyDown(keyProceed) And matchstate=2 Then go=1
	 ;skip intros
	 If (KeyDown(keyProceed) Or KeyDown(keyEscape)) And matchstate=0
	   For count=1 To (no_wrestlers+no_refs+no_managers)
	    If pOutTim(count)>0
	     If pOut(count)=0 Or pInside(count)=0
	      pReady(count)=1
	      If teams>0
           If pTeam(count)=1 Then wX#(count)=Rnd(-190,-50) : pDir(count)=0 Else wX#(count)=Rnd(50,190) : pDir(count)=1
          Else 
           wX#(count)=Rnd(-190,190)
          EndIf
          If pJob(count)=2 Then pY#(count)=Rnd(410,450) : pInside(count)=0 Else pY#(count)=Rnd(180,300) : pInside(count)=1
         EndIf
         pOut(count)=1 : pOutTim(count)=0 : matchtim=50 : cam#=400-wX#(camfoc) : promotim=promotim+50
         If ChannelPlaying(chTheme(count)) Then StopChannel chTheme(count)
        EndIf
	   Next
	   lightOn=0
	 EndIf
	EndIf
	
	;PAUSE
    If KeyDown(25) And keytim=0 And gotim>20
     keytim=15 : PlaySound sMic
     If paused=1 
      paused=0 : rMins=pauseMins : rSecs=pauseSecs
     Else 
      paused=1 : pauseMins=rMins : pauseSecs=rSecs
     EndIf
    EndIf
    ;pause loop
	If paused=0
	
	;CAMERA
	camtim=camtim-1
	If camtim<0 Then camtim=0	
	cammove=cammove-1
	If cammove<0 Then cammove=0
	If keytim=0
	 If MouseDown(1) Or KeyDown(12) Then PlaySound sShuffle : camfoc=camfoc-1 : camtim=200 : keytim=10
	 If MouseDown(2) Or KeyDown(13) Then PlaySound sShuffle : camfoc=camfoc+1 : camtim=200 : keytim=10
	EndIf
	If camfoc>(no_wrestlers+no_refs) Then camfoc=1
	If camfoc<1 Then camfoc=(no_wrestlers+no_refs)
	If MouseXSpeed()<>0 And matchtim=0 Then cam#=800-MouseX() : cammove=30
	If pReady(camfoc)=1 And pOut(camfoc)=1 Then tcam#=400-wX#(camfoc)
	If pOut(camfoc)=0 Then tcam#=400-wX#(camfoc)
	For count=1 To 10
	 If cam#>tcam# And MouseXSpeed()=0 And cammove=0 Then cam#=cam#-0.1
	 If cam#<tcam# And MouseXSpeed()=0 And cammove=0 Then cam#=cam#+0.1
	Next
	If cam#<0 Then cam#=0
	If cam#>800 Then cam#=800 
	
	;LIGHTING
	If KeyDown(51) And keytim=0
	 keytim=10 : PlaySound sMic
	 If lightOn=1 Then lightOn=0 Else lightOn=1
	EndIf
	If KeyDown(52) And keytim=0 Then lightType=lightType+1 : keytim=10
	If lightType>9 Then lightType=1
	;get target lighting
	If fedProd(fed,9)<prodTime(9) Then lightOn=0
    If optLight=>1
	If lightOn=1
	 randy=Rnd(0,15)
	 needInit=0
	 If lightI#=0 And lightR#=0 And lightG#=0 And lightB#=0 Then needInit=1 
	 If randy=0 Or needInit=1
	  If lightType=1 ;disco
	   lightI#=Rnd(0,50) : lightR#=Rnd(-20,155) : lightG#=Rnd(-20,155) : lightB#=Rnd(-20,155)
	  EndIf
	  If lightType=2 ;reds
	   lightI#=Rnd(0,50) : lightR#=Rnd(-20,155) : lightG#=200 : lightB#=200
	  EndIf
	  If lightType=3 ;greens
	   lightI#=Rnd(0,50) : lightR#=200 : lightG#=Rnd(-20,155) : lightB#=200
	  EndIf
	  If lightType=4 ;blues
	   lightI#=Rnd(0,50) : lightR#=200 : lightG#=200 : lightB#=Rnd(-20,155)
	  EndIf
	  If lightType=5 ;pink
	   lightI#=Rnd(0,50) : lightR#=0 : lightG#=Rnd(50,155) : lightB#=60
	  EndIf
	  If lightType=6 ;gold
	   lightI#=Rnd(0,30) : lightR#=0 : lightG#=Rnd(-30,80) : lightB#=230
	  EndIf
	  If lightType=7 ;bright
	   lightI#=Rnd(0,50) : lightR#=Rnd(-100,-10) : lightG#=Rnd(-100,-10) : lightB#=Rnd(-100,-10)
	  EndIf
	  If lightType=8 ;murky
	   lightI#=-10 : lightR#=Rnd(100,230) : lightG#=Rnd(100,230) : lightB#=Rnd(100,230)
	  EndIf
	  If lightType=9 ;darkness
	   lightI#=-10 : lightR#=180 : lightG#=180 : lightB#=100
	  EndIf
	  Light()
	 EndIf
	Else
	 If lightI#<>0 Or lightR#<>0 Or lightG#<>0 Or lightB#<>0 
	  lightI#=0 : lightR#=0 : lightG#=0 : lightB#=0
	  Light()
	 EndIf
	EndIf
	EndIf ;if light on
	
	;CROWD & GAS
	;gas bustle
	randy=Rnd(0,20)
	If randy=0 Then gasX=Rnd(-5,5)
	If randy=1 Then gasY=Rnd(235,245)
	;crowd bustle
	randy=Rnd(0,20)
	If randy=0 Then crowd1x=Rnd(-1,1)
	If randy=1 Then crowd1y=Rnd(-1,1)
	randy=Rnd(0,20)
	If randy=0 Then crowd2x=Rnd(-1,1)
	If randy=1 Then crowd2y=Rnd(-1,1)
	randy=Rnd(0,20)
	If randy=0 Then crowd3x=Rnd(-1,1)
	If randy=1 Then crowd3y=Rnd(-1,1)
	;replay lost crowd
	If ChannelPlaying(chCrowd)=0 And keytim=0
	 keytim=20
	 LoopSound sCrowd(1)
     chCrowd=PlaySound(sCrowd(1))
	EndIf
	;crowd sound
	If optCrowd=0 Then vCrowdMin#=0.01 : vCrowdMax#=0.08
	If optCrowd=1 Then vCrowdMin#=0.05 : vCrowdMax#=0.5
	If optCrowd=2 Then vCrowdMin#=0.1 : vCrowdMax#=0.65
	If optCrowd=3 Then vCrowdMin#=0.2 : vCrowdMax#=0.8
	If optCrowd=4 Then vCrowdMin#=0.3 : vCrowdMax#=1.1 
	;randy=Rnd(0,500) ;volume
	;If randy=0 Then vTCrowd#=Rnd(vCrowdMin#,vCrowdMax#)
	temper#=entForecast-50
	If rMins=0 Then factor#=100 
	If rMins=1 Then factor#=150 
    If rMins=>2 Then factor#=100*rMins
	If rMins=>6 Then factor#=550
	vTCrowd#=temper#/factor#
	If matchstate=0 And promo>0 And promoTrue=1 Then vTCrowd#=vTCrowd#+0.2
	If matchstate=0 And promo=>100 Then vTCrowd#=vCrowdMax#
	If vCrowd#>vTCrowd# Then vCrowd#=vCrowd#-0.0005
	If vCrowd#<vTCrowd# Then vCrowd#=vCrowd#+0.0005
	If vCrowd#<vCrowdMin# Then vCrowd#=vCrowdMin# 
	If vCrowd#>vCrowdMax# Then vCrowd#=vCrowdMax#  
	ChannelVolume chCrowd,vCrowd#
    ;randy=Rnd(0,300) ;pitch
	;If randy=0 Then pTCrowd#=Rnd(4000,10000)
	If rMins=<1 Then factor=10 Else factor=10-rMins
	If rMins=>6 Then factor=5
	pTCrowd#=6000+(entForecast*factor)
	If pCrowd#>pTCrowd# Then pCrowd#=pCrowd#-5
	If pCrowd#<pTCrowd# Then pCrowd#=pCrowd#+5
	If pCrowd#>10000 Then pCrowd#=10000
	ChannelPitch chCrowd,pCrowd#
	;boring!
	If (rMins=>2 And entRating=<2 And matchstate>0) Or (promoTrue=0 And promotim>0 And promotim<promoLength(promo))
	 randy=Rnd(0,1250*entRating)
	 If randy=0 Then Pop(0,0,1)
	EndIf
	 
	;START MATCH/PROMOS
	matchtim=matchtim-1
	If matchtim<0 Then matchtim=0
	counter=0
	For cyc=1 To no_wrestlers
	 counter=counter+pOutTim(cyc)
	Next
	If counter=0 Then promotim=promotim-1
	If promotim<0 Then promotim=0
	If counter=0 And matchstate=0 And matchtim=0 And promotim=0
	  PlaySound sBell : matchstate=1 : camfoc=1 : sTime=MilliSecs()
	  Pop(0,2,1) : lightOn=0
	  For count=1 To no_plays
       pMatchState(count)=1 : pWalkAtt(count)=5
      Next
	EndIf
	;clock
	If matchstate=1
	 nTime=MilliSecs()
	 If optSpeed=0 Then rSecs=(nTime-sTime)/1000 
	 If optSpeed=1 Then rSecs=(nTime-sTime)/800 
	 If optSpeed=2 Then rSecs=(nTime-sTime)/600 
	 If optSpeed=3 Then rSecs=(nTime-sTime)/400 
	 If optSpeed=4 Then rSecs=(nTime-sTime)/200 
	 If rSecs>59
	  rMins=rMins+1
	  sTime=nTime
	 EndIf
	EndIf
	
	;ENTERTAINMENT
	;calculate closeness
	entClose=0 : bencher=0
	If optLength=1 Then ranger=25 Else ranger=50
	If teams=0
	 For count=1 To no_wrestlers
	  If pMatchState(count)<>2 Then bencher=pHealth(count) : Exit
	 Next
	 For count=1 To no_wrestlers
	  If pMatchState(count)<>2
	   If pHealth(count)>bencher-ranger And pHealth(count)<bencher+ranger Then entClose=1 Else entClose=0
	  EndIf
	 Next
	EndIf
	If teams>0
	 tmHealth1=0 : tmHealth2=0
	 For count=1 To no_wrestlers
	  If pMatchState(count)<>2
	   If pTeam(count)=1 Then tmHealth1=tmHealth1+pHealth(count) Else tmHealth2=tmHealth2+pHealth(count) 
	  EndIf
	 Next
	 If tmHealth1>tmHealth2-(ranger*2) And tmHealth1<tmHealth2+(ranger*2) Then entClose=1 Else entClose=0
	EndIf
	;calculate chemistry
	CalcChemistry()
	;calculate excitement
	entExpect=0 : workers=0 : entCharm=0
	If teams<>2
	 For count=1 To no_wrestlers
	  If pMatchState(count)<>2
	   entExpect=entExpect+attPop(count) : workers=workers+1
	   entCharm=entCharm+(charCharm(pChar(count))/2)
	   If champLine=1 And fedChampWorld(fed)=pChar(count) Then entExpect=entExpect+(attPop(count)/2)
	  EndIf
	 Next
	EndIf
	If teams=2
	 entCharm=entCharm+(charCharm(pChar(tmLegal(1)))/2)
	 entCharm=entCharm+(charCharm(pChar(tmLegal(2)))/2)
	 entExpect=entExpect+attPop(tmLegal(1))
	 entExpect=entExpect+attPop(tmLegal(2))
	 workers=2
	EndIf
	entCharm=entCharm/workers
	entExpect=(entExpect*2)/workers
	If entChemistry=1 Then entExpect=entExpect+25
	If entFeud=1 Then entExpect=entExpect+entCharm
	If entExpect<80 Then entExpect=80
	If interWeek=week And interMonth=month Then entExpect=entExpect*2
	randy=Rnd(0,entExpect)
	;boredom gauntlet
	entBored=2
	If promotim>0 Then entBored=entBored+1
	If promoTrue=0 Then entBored=entBored+2
	If entClose=0 Then entBored=entBored+1
	If entHardCast=>50 Then entBored=entBored+1
	If entHardCast=>100 Then entBored=entBored+1
	If entHardCast=>200 Then entBored=entBored+1
	If teams=2 And pInside(tmLegal(1))=0 And pInside(tmLegal(2))=0 And guysleft1>1 And guysleft2>1 And no_wrestlers>4 Then entBored=entBored+(no_wrestlers/4)
	boretim=0
	For count=1 To no_wrestlers
	 If count=<2 And optLength=0 Then boretim=boretim+3 Else boretim=boretim+1
	 If count=1 And optLength=1 And no_wrestlers=2 Then boretim=boretim+1
	Next
	If rMins=>boretim Then entBored=entBored+2
	If matchstate=2 Then entBored=entBored+1
	If rMins=timelim-1 Then entBored=entBored-1
	inters_out=0
	For count=1 To no_plays
	 If pJob(count)=3 And pOut(count)=1 Then inters_out=inters_out+1
	Next
	If inters_out=>2 Then entBored=entBored+1
	If entForecast>700 Then entBored=entBored+1 ;temper escessive scores
	;apply excitement
	If randy=<entBored Then entScore=entScore-1
	If teams=2 
	 workers=(no_wrestlers/2)+1 
	 If no_wrestlers=3 Then workers=2
	Else 
	 workers=no_wrestlers
	EndIf
	If entHard>(300*workers) Then entHard=(300*workers)
	entHardCast=entHard/workers
	entForecast=entScore/workers
	If optLength=1 ;compensate short option
	 adder=(entForecast-(entHype/workers))/3
	 If adder<0 Then adder=0 
	 entForecast=entForecast+adder
	EndIf
	If entScore<0 Then entScore=0
	If matchstate=0 And promotim=promoLength(promo) Then entScore=entHype
	If entForecast>750 Then entForecast=750 : entScore=entForecast*workers
	;get rating
	entRating=1
	If entForecast=>150 And entForecast<300 Then entRating=2
	If entForecast=>300 And entForecast<450 Then entRating=3
	If entForecast=>450 And entForecast<600 Then entRating=4
	If entForecast=>600 Then entRating=5
	
	;UNIVERSAL CHECKS
	;control timers
	For checker=1 To 3
	 controltim(checker)=controltim(checker)-1
	 If controltim(checker)<0 Then controltim(checker)=0
	Next
	;outside tag brawling
	If pInside(tmLegal(1))=0 And pInside(tmLegal(2))=0 Then ComeIn(100)
	
	;FIDDLES
	If fedProd(fed,13)=prodTime(13) And KeyDown(46) And KeyDown(34) And keytim=0 Then optCage=optCage+1 : keytim=10 : PlaySound sTrash
	If optCage>1 Then optCage=0
	If fedProd(fed,12)=prodTime(12) And KeyDown(45) And KeyDown(56) And keytim=0 Then Blaster(Rnd(-700,700),Rnd(160,550),1) : keytim=10 ;blast
	If KeyDown(29) And KeyDown(23) And keytim=0 And optInters>0 ;intefere
	 keytim=50 : PlaySound sMic
	 randy=Rnd((no_wrestlers+no_managers+no_refs)+1,no_plays)
	 If pOut(randy)=0 Then pInterfereTim(randy)=rMins : pInterfereSec(randy)=rSecs
	EndIf
	If KeyDown(29) And KeyDown(35) And keytim=0 ;cut health
	 keytim=20 : PlaySound sPain(4)
	 For count=1 To no_wrestlers
	   pHealth(count)=pHealth(count)/2
	 Next
	EndIf
	If KeyDown(29) And KeyDown(36) And keytim=0 ;injure somebody
	 keytim=20 : PlaySound sPain(4) : randy=Rnd(1,no_wrestlers)
	 pInjured(randy)=pInjured(randy)+1
	 If pInjured(randy)>2 Then pInjured(randy)=2
	EndIf
	If KeyDown(29) And KeyDown(19) And keytim=0 And matchstate=1 ;make referees
	 keytim=50
	 For count=1 To no_plays
	   If pOut(count)=1 And pJob(count)<>0 And pJob(count)<>1
	    pJob(count)=1 : pOutTim(count)=0 : PlaySound sCount(1) : pMatchState(count)=1
	    If ChannelPlaying(chTheme(count)) Then StopChannel chTheme(count) : lightOn=0
	    Exit
	   EndIf
	 Next
	EndIf
	If (KeyDown(keyEscape) Or KeyDown(keyProceed)) And keytim=0 And promotim>0 And matchtim=0 Then promotim=promotim-100 : keytim=5
	If KeyDown(26) And KeyDown(27) And keytim=0 ;shoot fighting!
	 keytim=10 : PlaySound sHit(1)
	 If optBrawl=1 Then optBrawl=0 Else optBrawl=1
	EndIf
	If KeyDown(42) And KeyDown(20) And keytim=0 ;turn
	 keytim=10 : guy=controlchar(controller)
	 If controller>0 And pTurned(guy)=0
	  If pHeel(guy)=0 Then pHeel(guy)=1 Else pHeel(guy)=0
	  Pop(guy,2,Float(attPop(guy))/100) : pTurned(guy)=1
	 EndIf
	EndIf
	If KeyDown(19) And KeyDown(24) And keytim=0 ;promo shuffle!
	 Pop(0,8,1) : promo=Rnd(1,no_promos) : keytim=10 
	EndIf
	;restart match
	If KeyDown(211) And matchstate=2 And keytim=0
	  PlaySound sBell : keytim=20
	  entScore=entScore/2
	  If rMins=timelim Then timelim=timelim+5
	  matchstate=1 : winner=0 : loser=0 : matchstate=0 : wintype=0
	  For count=1 To no_wrestlers
	   pMatchState(count)=1
       pFallsFor(count)=0
       pFallsAgainst(count)=0
       tmFallsFor(count)=0
       tmFallsAgainst(count)=0 
       If ChannelPlaying(chTheme(count)) Then StopChannel chTheme(count)
	  Next
	EndIf
	;scenery toggle
	If KeyDown(2+(optArcade*2)) And keytim=0 ;entertainment
	 keytim=15 : optEntertain=optEntertain+1 : PlaySound sMenuSelect
	 If optEntertain>2 Then optEntertain=0
	EndIf
	If KeyDown(3+(optArcade*2)) And keytim=0 ;meters
	 keytim=15 : optMeters=optMeters+1 : PlaySound sMenuSelect
	 If optMeters>2 Then optMeters=0
	EndIf
	If KeyDown(4+(optArcade*2)) And keytim=0 ;railings
	 keytim=15 : PlaySound sMenuSelect
	 If optRailings=1 Then optRailings=0 Else optRailings=1
	EndIf 
	If KeyDown(5+(optArcade*2)) And keytim=0 ;front scenery on/off
	 keytim=15 : PlaySound sMenuSelect
	 If optFront=1 Then optFront=0 Else optFront=1
	EndIf
	If KeyDown(6+(optArcade*2)) And keytim=0 ;signs
	 keytim=15 : PlaySound sMenuSelect
	 If optSigns=1 Then optSigns=0 Else optSigns=1
	EndIf
	If KeyDown(7+(optArcade*2)) And keytim=0 ;focus
	 keytim=15 : PlaySound sMenuSelect
	 If optFocus=1 Then optFocus=0 Else optFocus=1
	EndIf
	If KeyDown(29) And KeyDown(30) And KeyDown(18) And keytim=0 Then optCrowd=0 : keytim=20 : PlaySound sCrowd(6)
	;browse controls
	If week<>interWeek Or month<>interMonth 
	 If KeyDown(15) And keytim=0 Then PlaySound sMic : BrowseControl(controller) : keytim=10
	EndIf
	;difficulty change
	If KeyDown(61) Or KeyDown(62)
	 If KeyDown(61) And keytim=0 Then optDifficulty=optDifficulty-1 : keytim=10 : PlaySound sMenuSelect : difftim=300
	 If KeyDown(62) And keytim=0 Then optDifficulty=optDifficulty+1 : keytim=10 : PlaySound sMenuSelect : difftim=300
	 If optDifficulty<0 Then optDifficulty=0
	 If optDifficulty>5 Then optDifficulty=5
	 GetDifficulty()
	EndIf
	
	;tester
	If KeyDown(200) Then testy=testy-1
	If KeyDown(208) Then testy=testy+1
	If KeyDown(203) Then testx=testx+1
	If KeyDown(205) Then testx=testx-1
	
	;ccccccccccccccc CONTROL CYCLE ccccccccccccccccccccccc
	For cyc=1 To no_plays
	
	 pOldX#(cyc)=wX#(cyc)
	 pOldY#(cyc)=pY#(cyc)	 
	 ;statue prevent
	 If pFrame(cyc)=pOldFrame(cyc) And pAnim(cyc)<>350 And pAnim(cyc)<>362 And pAnim(cyc)<>366 And pAnim(cyc)<>370 And pAnim(cyc)<>374 And pAnim(cyc)<>382 And pAnim(cyc)<>386 And pAnim(cyc)<>390 And pAnim(cyc)<>394
	   pStatue(cyc)=pStatue(cyc)+2 
	 Else 
	   pStatue(cyc)=0 : pOldFrame(cyc)=pFrame(cyc)
	 EndIf
	 If pStatue(cyc)>2000 Then pAnim(cyc)=0 : pReady(cyc)=1
	 ;counters
	 pFriction(cyc)=pFriction(cyc)-1
	 If pFriction(cyc)<1 Then pFriction(cyc)=0
	 pTBFriction(cyc)=pTBFriction(cyc)-1
	 If pTBFriction(cyc)<1 Then pTBFriction(cyc)=0
	 pNowhere(cyc)=pNowhere(cyc)-1
	 If pNowhere(cyc)<0 Then pNowhere(cyc)=0 
	 pChaosTim(cyc)=pChaosTim(cyc)-1
	 If pChaosTim(cyc)<0 Then pChaosTim(cyc)=0 
	 If matchstate<>1 Then pChaosTim(cyc)=500
	 If pJob(cyc)=3 Then pChaosTim(cyc)=500
	
	 ;ENTRANCES
	 If pInside(cyc)=1 And pJob(cyc)<>3 Then pOutTim(cyc)=pOutTim(cyc)-1
	 If pJob(cyc)=3 And pOut(cyc)=1
	  If pInside(cyc)=1 Then pOutTim(cyc)=pOutTim(cyc)-1 Else pOutTim(cyc)=pOutTim(cyc)-Rnd(0,1) 
	 EndIf
	 If pInside(cyc)=0 And matchstate>0 And pJob(cyc)=2 Then pOutTim(cyc)=pOutTim(cyc)-1
	 If pOutTim(cyc)<0 Then pOutTim(cyc)=0
	 If pJob(cyc)=0 And pOutTim(cyc)=100 And ChannelPlaying(chTheme(cyc)) Then StopChannel(chTheme(cyc)) : lightOn=0
	 If pJob(cyc)=0 And pOutTim(cyc)=1 Then enterslot=enterslot-1
	 If pOut(cyc)=0 Then pReady(cyc)=0 : wX#(cyc)=-650 : pY#(cyc)=190 : pZ(cyc)=190
	 ;is it their time?
	 If pJob(cyc)<>3 And pEnterPos(cyc)=enterslot And pOut(cyc)=0 And matchtim=0
	  If pJob(cyc)=0
	   If fedProd(fed,8)=prodTime(8)
        LoopSound sTheme(attTheme(cyc))
 	    chTheme(cyc)=PlaySound(sTheme(attTheme(cyc)))
 	    ChannelPitch chTheme(cyc),attPitch(cyc)
       EndIf
       Pop(cyc,2,Float(attPop(cyc))/100)
       lightOn=1 : lightType=charLight(pChar(cyc))
      EndIf
      pAnim(cyc)=62 : pAnimTim(cyc)=0
      pY#(cyc)=201 : pOut(cyc)=1 : pDir(cyc)=0
	 EndIf
	 ;bring in interferences
	 If pJob(cyc)=3 And pOutTim(cyc)=1300 And ChannelPlaying(chTheme(cyc)) Then StopChannel(chTheme(cyc)) : lightOn=0 
	 If rMins=pInterfereTim(cyc) And rSecs=pInterfereSec(cyc) And pJob(cyc)=3 And pOut(cyc)=0 And matchtim=0
      If matchstate=1
       If fedProd(fed,8)=prodTime(8)
        LoopSound sTheme(attTheme(cyc))
 	    chTheme(cyc)=PlaySound(sTheme(attTheme(cyc)))
 	    ChannelPitch chTheme(cyc),attPitch(cyc)
       EndIf
       lightOn=1 : lightType=charLight(pChar(cyc))
       If KeyDown(23)=0 Then entScore=entScore+(attPop(cyc)/(no_inters+1))
       charWorked(pChar(cyc))=1
      EndIf
      Pop(cyc,2,Float(attPop(cyc))/100)
      pAnim(cyc)=62 : pAnimTim(cyc)=0 : pDir(cyc)=0
      pY#(cyc)=201 : pOut(cyc)=1 : pHeat(cyc)=90
	 EndIf
	 If pJob(cyc)=3 And pOutTim(cyc)=0 Then pJob(cyc)=2
	 ;restrict managers
	 If pJob(cyc)=2 And matchstate=1 Then pMatchState(cyc)=2
	
	 ;INPUT CHECK
	 cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
	 cPunch(cyc)=0 : cKick(cyc)=0 : cBig(cyc)=0 : cTaunt(cyc)=0
	 cPin(cyc)=0 : cGrab(cyc)=0 : cPick(cyc)=0 : cBurn(cyc)=0
	 ;computer (AI) CCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCCC
	 If pControl(cyc)=0
	   cUpTim(cyc)=cUpTim(cyc)-1
	   If cUpTim(cyc)<0 Then cUpTim(cyc)=0
	   cDownTim(cyc)=cDownTim(cyc)-1
	   If cDownTim(cyc)<0 Then cDownTim(cyc)=0
	   cLeftTim(cyc)=cLeftTim(cyc)-1
	   If cLeftTim(cyc)<0 Then cLeftTim(cyc)=0
	   cRightTim(cyc)=cRightTim(cyc)-1
	   If cRightTim(cyc)<0 Then cRightTim(cyc)=0
	   pSatisfied(cyc)=pSatisfied(cyc)-1
	   If pSatisfied(cyc)<0 Then pSatisfied(cyc)=0
	   ;change attitude
	   randy=Rnd(0,150)
	   If randy=0 And pOutTim(cyc)=0 ;And matchstate>0
	    pWalkAtt(cyc)=Rnd(0,no_atts)
	    If pJob(cyc)=3 Then pWalkAtt(cyc)=3
	    randy=Rnd(0,1)
	    If pJob(cyc)=0 And rules=0 Then randy=0
	    If randy=0 And no_weaps>0 Then pWalkAtt(cyc)=9
	    If matchstate=1 And pJob(cyc)=2 And pInside(cyc)=0 Then pWalkAtt(cyc)=0
	    ;tag teaming
	    randy=Rnd(0,5)
	    If randy=0 And teams=2 And tmLegal(pTeam(cyc))=cyc And tmGuys(pTeam(cyc))>1 And pChaosTim(cyc)=0 And pJob(cyc)=0 And pMatchState(cyc)<2 And pWalkAtt(cyc)<8
	      pWalkAtt(cyc)=Rnd(10,13)
	      If tmPos1(pTeam(cyc))=0 And pWalkAtt(cyc)=10 Then pWalkAtt(cyc)=11
	      If tmPos2(pTeam(cyc))=0 And pWalkAtt(cyc)=11 Then pWalkAtt(cyc)=12
	      If tmPos3(pTeam(cyc))=0 And pWalkAtt(cyc)=12 Then pWalkAtt(cyc)=13
	      If tmPos4(pTeam(cyc))=0 And pWalkAtt(cyc)=13 Then pWalkAtt(cyc)=1
	    EndIf
	    ;win threat?
	    winthreat=0
	    For count=1 To no_wrestlers
	     If pPinning(count)>0 And pTeam(count)<>pTeam(cyc) And count<>cyc And pins=1 Then winthreat=count
	     If pSubmitting(count)>0 And pTeam(count)<>pTeam(cyc) And count<>cyc And subs=1 Then winthreat=count
	     If matchtype=4 And teams=0 Then winthreat=0
	    Next
	    If winthreat>0 And matchstate=1 And matchtype<>4 Then pFoc(cyc)=winthreat : pWalkAtt(cyc)=2
	   EndIf
	   ;attitude checks
	   ;If pJob(cyc)=1 And pWalkAtt(cyc)>1 And pWalkAtt(cyc)<5 Then pWalkAtt(cyc)=7
	   If matchstate<>1 And pWalkAtt(cyc)>1 And pWalkAtt(cyc)=<5 Then pWalkAtt(cyc)=1
	   If pMatchState(cyc)=2 And pWalkAtt(cyc)>1 And pWalkAtt(cyc)=<5 Then pWalkAtt(cyc)=1
	   If pMatchState(cyc)=2 And pWalkAtt(cyc)<>1 And pJob(cyc)=0 Then pWalkAtt(cyc)=1
	   If pSpecial(cyc)=1 And pWalkAtt(cyc)<>2 And pWalkAtt(cyc)<>3 Then pWalkAtt(cyc)=3
	   ;change focus
	   randy=Rnd(0,150)
	   If randy=0 And pJob(cyc)<>1 ;normal
	    Repeat
	     pFoc(cyc)=Rnd(1,no_plays)
	    Until pFoc(cyc)<>cyc And pJob(pFoc(cyc))=0 And pMatchState(pFoc(cyc))<2 And pTeam(pFoc(cyc))<>pTeam(cyc)
	    If teams=2 And pJob(cyc)=0 And pChaosTim(cyc)=0 Then pFoc(cyc)=tmLegal(tmEnemy(pTeam(cyc)))
	    If teams=2 And pJob(cyc)=3 Then pFoc(cyc)=tmLegal(tmEnemy(pTeam(cyc)))
	    pWalkAtt(cyc)=Rnd(2,5)
	   EndIf
	   If randy=0 And pJob(cyc)=1 ;referees
	    Repeat
	     pFoc(cyc)=Rnd(1,no_plays)
	    Until pFoc(cyc)<>cyc And pJob(pFoc(cyc))=0
	    If teams=2 And pChaosTim(cyc)=0 Then pFoc(cyc)=tmLegal(pTeam(pFoc(cyc)))
	   EndIf
	   ;do it!
	   If pWalkAtt(cyc)=1 ;random location
	    wTX1#(cyc)=Rnd(-800,790)
	    wTX2#(cyc)=wTX1#(cyc)+10
	    pTY1#(cyc)=Rnd(140,545)
	    pTY2#(cyc)=pTY1#(cyc)+10
	    If pMatchState(cyc)=0 ;enter
	     If teams=0 Then wTX1#(cyc)=Rnd(-200,190)
	     If teams>0 And pTeam(cyc)=1 Then wTX1#(cyc)=Rnd(-200,-50)
	     If teams>0 And pTeam(cyc)=2 Then wTX1#(cyc)=Rnd(50,190)
	     pTY1#(cyc)=Rnd(170,300)
	     If pJob(cyc)=2
	      wTX1#(cyc)=Rnd(wX#(pManaging(cyc))-60,wX#(pManaging(cyc))+60)
	      pTY1#(cyc)=Rnd(pY#(pManaging(cyc))-30,pY#(pManaging(cyc))+30)
	     EndIf
	     wTX2#(cyc)=wTX1#(cyc)+10
	     pTY2#(cyc)=pTY1#(cyc)+10
	    EndIf
	    randy=Rnd(0,5);inclined towards ring, even in hardcore
	    If pMatchState(cyc)=1 And randy=0 And rules=0 
	     wTX1#(cyc)=Rnd(-200,190)
	     wTX2#(cyc)=wTX1#(cyc)+10
	     pTY1#(cyc)=Rnd(170,300)
	     pTY2#(cyc)=pTY1#(cyc)+10
	    EndIf
	    If pMatchState(cyc)=1 And rules>0 ;play in ring
	     wTX1#(cyc)=Rnd(-200,190)
	     wTX2#(cyc)=wTX1#(cyc)+10
	     pTY1#(cyc)=Rnd(170,300)
	     pTY2#(cyc)=pTY1#(cyc)+10
	    EndIf
	    If matchstate=1 And pMatchState(cyc)=2 And pJob(cyc)=2 ;manager
	     If teams=0 Then wTX1#(cyc)=Rnd(-350,350) : pTY1#(cyc)=Rnd(410,450)
	     If teams>0 And pTeam(cyc)=1 Then wTX1#(cyc)=Rnd(-350,0) : pTY1#(cyc)=Rnd(410,450)
	     If teams>0 And pTeam(cyc)=2 Then wTX1#(cyc)=Rnd(0,350) : pTY1#(cyc)=Rnd(410,450)
	     wTX2#(cyc)=wTX1#(cyc)+10
	     pTY2#(cyc)=pTY1#(cyc)+10
	    EndIf
	    If matchstate=1 And pMatchState(cyc)=2 And pJob(cyc)=0 ;eliminated
	     If teams=0 Then wTX1#(cyc)=Rnd(-800,-550) : pTY1#(cyc)=Rnd(180,300)
	     If teams>0 And pTeam(cyc)=1 Then wTX1#(cyc)=Rnd(-800,-550) : pTY1#(cyc)=Rnd(180,300)
	     If teams>0 And pTeam(cyc)=2 Then wTX1#(cyc)=Rnd(550,800) : pTY1#(cyc)=Rnd(180,300)
	     If wTX1#(cyc)<-200 And wX#(cyc)>200 And pY#(cyc)<400 Then pTY1#(cyc)=Rnd(450,500)
	     If wTX1#(cyc)>200 And wX#(cyc)<-200 And pY#(cyc)<400 Then pTY1#(cyc)=Rnd(450,500)
	     wTX2#(cyc)=wTX1#(cyc)+10
	     pTY2#(cyc)=pTY1#(cyc)+10
	    EndIf
	    pWalkAtt(cyc)=0
	   EndIf
	   If pWalkAtt(cyc)=2 ;close follow
	    wTX1#(cyc)=wX#(pFoc(cyc))-20 : wTX2#(cyc)=wX#(pFoc(cyc))+20
	    pTY1#(cyc)=pZ(pFoc(cyc))-5 : pTY2#(cyc)=pZ(pFoc(cyc))+5
	   EndIf
	   If pWalkAtt(cyc)=3 ;close follow
        wTX1#(cyc)=wX#(pFoc(cyc))-30 : wTX2#(cyc)=wX#(pFoc(cyc))+30
	    pTY1#(cyc)=pZ(pFoc(cyc))-5 : pTY2#(cyc)=pZ(pFoc(cyc))+5
	   EndIf
	   If pWalkAtt(cyc)=4 ;follow
	    wTX1#(cyc)=wX#(pFoc(cyc))-35 : wTX2#(cyc)=wX#(pFoc(cyc))+35
	    pTY1#(cyc)=pY#(pFoc(cyc))-15 : pTY2#(cyc)=pY#(pFoc(cyc))+15
	    If pDown(pFoc(cyc))=1 And pJob(cyc)=0 Then pWalkAtt(cyc)=2
	   EndIf
	   If pWalkAtt(cyc)=5 ;follow
	    wTX1#(cyc)=wX#(pFoc(cyc))-40 : wTX2#(cyc)=wX#(pFoc(cyc))+40
	    pTY1#(cyc)=pY#(pFoc(cyc))-10 : pTY2#(cyc)=pY#(pFoc(cyc))+10
	    If pDown(pFoc(cyc))=1 And pJob(cyc)=0 Then pWalkAtt(cyc)=2
	   EndIf
	   If pWalkAtt(cyc)=6 ;follow
	    wTX1#(cyc)=wX#(pFoc(cyc))-55 : wTX2#(cyc)=wX#(pFoc(cyc))+55
	    pTY1#(cyc)=pZ(pFoc(cyc))-10 : pTY2#(cyc)=pZ(pFoc(cyc))+10
	    If pDown(pFoc(cyc))=1 And pJob(cyc)=0 Then pWalkAtt(cyc)=2
	   EndIf
	   If pWalkAtt(cyc)=7 ;distant follow (ref)
	    wTX1#(cyc)=wX#(pFoc(cyc))-200 : wTX2#(cyc)=wX#(pFoc(cyc))+200
	    pTY1#(cyc)=pY#(pFoc(cyc))-100 : pTY2#(cyc)=pY#(pFoc(cyc))+100
	   EndIf
	   If pWalkAtt(cyc)=8 And pCarrying(cyc)=0 And no_items>0 ;find item
		If pJob(cyc)<>1
		 If pItemFoc(cyc)=0 Then pItemFoc(cyc)=Rnd(1,no_items) 	
		Else
		 For v=1 To no_items
		  If iX#(v)>-200 And iX#(v)<200 And iY#(v)>170 And iY#(v)<310
		   pItemFoc(cyc)=v
		  EndIf
		 Next
		 If pItemFoc(cyc)=0 Then pWalkAtt(cyc)=Rnd(0,no_atts)
		EndIf
	    wTX1#(cyc)=iX#(pItemFoc(cyc))-30 : wTX2#(cyc)=iX#(pItemFoc(cyc))+30
	    pTY1#(cyc)=iY#(pItemFoc(cyc))-5 : pTY2#(cyc)=iY#(pItemFoc(cyc))+5
	    If wX#(cyc)>iX#(pItemFoc(cyc))-iRange(iType(pItemFoc(cyc))) And wX#(cyc)<iX#(pItemFoc(cyc))+iRange(iType(pItemFoc(cyc))) And pY#(cyc)>iY#(pItemFoc(cyc))-(iTop(iType(pItemFoc(cyc)))+5) And pY#(cyc)<iY#(pItemFoc(cyc))+10 And pCarrying(cyc)=0 And iCarrier(pItemFoc(cyc))=0
	     cPick(cyc)=1 
	    EndIf
	   EndIf
	   If pWalkAtt(cyc)=9 And pHolding(cyc)=0 And no_weaps>0 ;find weapon
		If pJob(cyc)<>1
		 If pWeapFoc(cyc)=0 Then pWeapFoc(cyc)=Rnd(1,no_weaps) 	
		Else
		 For v=1 To no_weaps
		  If weapX#(v)>-200 And weapX#(v)<200 And weapY#(v)>170 And weapY#(v)<310
		   pWeapFoc(cyc)=v
		  EndIf
		 Next
		 If pWeapFoc(cyc)=0 Then pWalkAtt(cyc)=Rnd(0,no_atts)
		EndIf
	    wTX1#(cyc)=weapX#(pWeapFoc(cyc))-20 : wTX2#(cyc)=weapX#(pWeapFoc(cyc))+20
	    pTY1#(cyc)=weapY#(pWeapFoc(cyc))-5 : pTY2#(cyc)=weapY#(pWeapFoc(cyc))+5
	    If wX#(cyc)>weapX#(pWeapFoc(cyc))-weapWidth(weapType(pWeapFoc(cyc))) And wX#(cyc)<weapX#(pWeapFoc(cyc))+weapWidth(weapType(pWeapFoc(cyc))) And pY#(cyc)>weapY#(pWeapFoc(cyc))-(weapTop(weapType(pWeapFoc(cyc)))+5) And pY#(cyc)<weapY#(pWeapFoc(cyc))+10 And pHolding(cyc)=0 And weapCarrier(pWeapFoc(cyc))=0
	     cPick(cyc)=1 
	    EndIf
	   EndIf
	   ;take item away
	   If pJob(cyc)=1 And pCarrying(cyc)>0
	    wTX1#(cyc)=-300 : wTX2#(cyc)=300
	    pTY1#(cyc)=410 : pTY2#(cyc)=450
	    If optCage=1 Then pTY1#(cyc)=290 : pTY2#(cyc)=350
	    If wX#(cyc)=>wTX1#(cyc) And wX#(cyc)=<wTX2#(cyc) And pY#(cyc)=>pTY1#(cyc) And pY#(cyc)=<pTY2#(cyc)
		 cPick(cyc)=1 : pItemFoc(cyc)=0 : pWalkAtt(cyc)=1
		EndIf
	   EndIf
	   ;take weapon away
	   If pJob(cyc)=1 And pHolding(cyc)>0 
	    wTX1#(cyc)=-300 : wTX2#(cyc)=300
	    pTY1#(cyc)=400 : pTY2#(cyc)=450
	    If optCage=1 Then pTY1#(cyc)=290 : pTY2#(cyc)=350
	    If wX#(cyc)=>wTX1#(cyc) And wX#(cyc)=<wTX2#(cyc) And pY#(cyc)=>pTY1#(cyc) And pY#(cyc)=<pTY2#(cyc)
		 cTaunt(cyc)=0 : cPick(cyc)=1 : pWeapFoc(cyc)=0 : pWalkAtt(cyc)=1 : pTauntAtt(cyc)=0 : pTaunter(cyc)=0
		EndIf
	   EndIf
	   ;tag team return to post
	   If teams=2 And pChaosTim(cyc)=0 And tmLegal(pTeam(cyc))<>cyc And pMatchState(cyc)<2 And pJob(cyc)=0
	    pWalkAtt(cyc)=0
	    If pTeam(cyc)=1 And tmPos4(pTeam(cyc))=0
	     If pInside(cyc)=1 Then wTX1#(cyc)=-215 : pTY1#(cyc)=260 Else wTX1#(cyc)=-170 : pTY1#(cyc)=260
	    EndIf
	    If pTeam(cyc)=1 And tmPos3(pTeam(cyc))=0
	     If pInside(cyc)=1 Then wTX1#(cyc)=-190 : pTY1#(cyc)=320 Else wTX1#(cyc)=-170 : pTY1#(cyc)=295
	    EndIf
	    If pTeam(cyc)=1 And tmPos2(pTeam(cyc))=0
	     If pInside(cyc)=1 Then wTX1#(cyc)=-200 : pTY1#(cyc)=320 Else wTX1#(cyc)=-180 : pTY1#(cyc)=295
	    EndIf
	    If pTeam(cyc)=1 And tmPos1(pTeam(cyc))=0
	     If pInside(cyc)=1 Then wTX1#(cyc)=-215 : pTY1#(cyc)=295 Else wTX1#(cyc)=-180 : pTY1#(cyc)=295
	    EndIf
	    If pTeam(cyc)=2 And tmPos4(pTeam(cyc))=0
	     If pInside(cyc)=1 Then wTX1#(cyc)=142 : pTY1#(cyc)=155 Else wTX1#(cyc)=150 : pTY1#(cyc)=200
	    EndIf
	    If pTeam(cyc)=2 And tmPos3(pTeam(cyc))=0
	     If pInside(cyc)=1 Then wTX1#(cyc)=205 : pTY1#(cyc)=185 Else wTX1#(cyc)=170 : pTY1#(cyc)=200
	    EndIf
	    If pTeam(cyc)=2 And tmPos2(pTeam(cyc))=0
	     If pInside(cyc)=1 Then wTX1#(cyc)=185 : pTY1#(cyc)=155 Else wTX1#(cyc)=170 : pTY1#(cyc)=200
	    EndIf
	    If pTeam(cyc)=2 And tmPos1(pTeam(cyc))=0
	     If pInside(cyc)=1 Then wTX1#(cyc)=205 : pTY1#(cyc)=170 Else wTX1#(cyc)=170 : pTY1#(cyc)=200
	    EndIf
	    wTX2#(cyc)=wTX1#(cyc)+10 : pTY2#(cyc)=pTY1#(cyc)+10
	   EndIf
	   ;tag team find a tag
	   If teams=2 And pChaosTim(cyc)=0 And tmLegal(pTeam(cyc))=cyc And tmGuys(pTeam(cyc))>1 And pWalkAtt(cyc)=>10 And pMatchState(cyc)<2 And pJob(cyc)=0
	    If pTeam(cyc)=1 And tmPos4(pTeam(cyc))>0 And pWalkAtt(cyc)=13
	     If pInside(cyc)=1 Then wTX1#(cyc)=-215 : pTY1#(cyc)=260 Else wTX1#(cyc)=-170 : pTY1#(cyc)=260
	    EndIf
	    If pTeam(cyc)=1 And tmPos3(pTeam(cyc))>0 And pWalkAtt(cyc)=12
	     If pInside(cyc)=1 Then wTX1#(cyc)=-190 : pTY1#(cyc)=320 Else wTX1#(cyc)=-170 : pTY1#(cyc)=295
	    EndIf
	    If pTeam(cyc)=1 And tmPos2(pTeam(cyc))>0 And pWalkAtt(cyc)=11
	     If pInside(cyc)=1 Then wTX1#(cyc)=-200 : pTY1#(cyc)=320 Else wTX1#(cyc)=-180 : pTY1#(cyc)=295
	    EndIf
	    If pTeam(cyc)=1 And tmPos1(pTeam(cyc))>0 And pWalkAtt(cyc)=10
	     If pInside(cyc)=1 Then wTX1#(cyc)=-215 : pTY1#(cyc)=295 Else wTX1#(cyc)=-180 : pTY1#(cyc)=295
	    EndIf
	    If pTeam(cyc)=2 And tmPos4(pTeam(cyc))>0 And pWalkAtt(cyc)=13
	     If pInside(cyc)=1 Then wTX1#(cyc)=142 : pTY1#(cyc)=155 Else wTX1#(cyc)=150 : pTY1#(cyc)=200
	    EndIf
	    If pTeam(cyc)=2 And tmPos3(pTeam(cyc))>0 And pWalkAtt(cyc)=12
	     If pInside(cyc)=1 Then wTX1#(cyc)=205 : pTY1#(cyc)=185 Else wTX1#(cyc)=170 : pTY1#(cyc)=200
	    EndIf
	    If pTeam(cyc)=2 And tmPos2(pTeam(cyc))>0 And pWalkAtt(cyc)=11
	     If pInside(cyc)=1 Then wTX1#(cyc)=185 : pTY1#(cyc)=155 Else wTX1#(cyc)=170 : pTY1#(cyc)=200
	    EndIf
	    If pTeam(cyc)=2 And tmPos1(pTeam(cyc))>0 And pWalkAtt(cyc)=10
	     If pInside(cyc)=1 Then wTX1#(cyc)=205 : pTY1#(cyc)=170 Else wTX1#(cyc)=170 : pTY1#(cyc)=200
	    EndIf
	    wTX2#(cyc)=wTX1#(cyc)+10 : pTY2#(cyc)=pTY1#(cyc)+10
	   EndIf
	   ;don't get disqualified!
	   If pHolding(cyc)>0 And pInside(cyc)=1 And pWatched(cyc)=1 And dqs=1 And pJob(cyc)=0 And matchstate=1 Then cPick(cyc)=1 : pWalkAtt(cyc)=1
	   ;find falls as a ref
	   If pJob(cyc)=1
	    For v=1 To no_plays
	     If pInside(v)=1 And rules>0 Then insatisfied=1 Else insatisfied=0
	     If rules=0 Then insatisfied=1
	     If teams=2 Then legal=0 Else legal=1
	     ;a pin
	     If pTeam(v)=pTeam(pPinning(v)) And teams>0 Then teamer=1 Else teamer=0
	     If teams=2 And tmLegal(pTeam(v))=v And tmLegal(pTeam(pPinning(v)))=pPinning(v) Then legal=1
	     If pPinning(v)>0 And cyc<>v And pCounting(cyc)=0 And matchstate=1 And pins=1 And insatisfied=1 And pMatchState(v)=1 And pMatchState(pPinning(v))=1 And pCounter(v)=0 And pJob(v)=0 And teamer=0 And legal=1
	      pFoc(cyc)=v : pWalkAtt(cyc)=3 : cPin(cyc)=1
	     EndIf
	     ;a submission
	     If pTeam(v)=pTeam(pSubmitting(v)) And teams>0 Then teamer=1 Else teamer=0
	     If teams=2 And tmLegal(pTeam(v))=v And tmLegal(pTeam(pSubmitting(v)))=pSubmitting(v) Then legal=1
	     If pSubmitting(v)>0 And cyc<>v And pCounting(cyc)=0 And matchstate=1 And subs=1 And insatisfied=1 And pMatchState(v)=1 And pMatchState(pSubmitting(v))=1 And pCounter(v)=0 And pJob(v)=0 And teamer=0 And legal=1
	      pFoc(cyc)=pSubmitting(v) : pWalkAtt(cyc)=3 : cPin(cyc)=1
	     EndIf
	     ;a KO
	     If pDT(v)>200 And pHealth(v)<20 And pAnim(v)=25 And cyc<>v And pCounting(cyc)=0 And matchstate=1 And kos=1 And insatisfied=1 And pMatchState(v)=1 And pCounter(v)=0 And pJob(v)=0
	      pFoc(cyc)=v : pWalkAtt(cyc)=3 : cPin(cyc)=1
	     EndIf
	     ;an Injury
	     If pAnim(v)=25 And pInjured(v)>0 And cyc<>v And pCounting(cyc)=0 And matchstate=1 And injs=1 And insatisfied=1 And pMatchState(v)=1 And pCounter(v)=0 And pJob(v)=0
	      pFoc(cyc)=v : pWalkAtt(cyc)=3 : cPin(cyc)=1
	     EndIf
	     ;a bleeder
	     If pBloody(v)=1 And pAnim(v)=25 And cyc<>v And pCounting(cyc)=0 And matchstate=1 And bleeds=1 And insatisfied=1 And pMatchState(v)=1 And pCounter(v)=0 And pJob(v)=0
	      pFoc(cyc)=v : pWalkAtt(cyc)=3 : cPin(cyc)=1
	     EndIf
	    Next
	   EndIf
	   ;check target locations
	   If pTY1#(cyc)<170 Then pTY1#(cyc)=170 
	   ;go there
	   If pSatisfied(cyc)=0
	    If pY#(cyc)>pTY2#(cyc) Then cUp(cyc)=1 : cUpTim(cyc)=10 ;: pTauntAtt(cyc)=0 : pTaunter(cyc)=0
	    If pY#(cyc)<pTY1#(cyc) Then cDown(cyc)=1 : cDownTim(cyc)=10 ;: pTauntAtt(cyc)=0 : pTaunter(cyc)=0
	    If wX#(cyc)>wTX2#(cyc) Then cLeft(cyc)=1 : cLeftTim(cyc)=10 ;: pTauntAtt(cyc)=0 : pTaunter(cyc)=0
	    If wX#(cyc)<wTX1#(cyc) Then cRight(cyc)=1 : cRightTim(cyc)=10 ;: pTauntAtt(cyc)=0 : pTaunter(cyc)=0
	   EndIf
	   ;satisfied
	   If wX#(cyc)>wTX1#(cyc) And wX#(cyc)<wTX2#(cyc)
	    cLeft(cyc)=0 : cRight(cyc)=0
	   EndIf
	   If pY#(cyc)>pTY1#(cyc) And pY#(cyc)<pTY2#(cyc)
	    cUp(cyc)=0 : cDown(cyc)=0
	   EndIf
	   If wX#(cyc)>wTX1#(cyc) And wX#(cyc)<wTX2#(cyc) And pY#(cyc)>pTY1#(cyc) And pY#(cyc)<pTY2#(cyc)
	    pSatisfied(cyc)=20
	   EndIf
	   ;check making progress
	   If pNowhere(cyc)>150 
	    pWalkAtt(cyc)=1 : pNowhere(cyc)=0
	    If pCarrying(cyc)>0 Or pHolding(cyc)>0
	     If pJob(cyc)=1 Then cPick(cyc)=1
	    EndIf
	    If pJob(cyc)=2 Or pMatchState(cyc)=2 Then pWalkAtt(cyc)=0 : wTX1#(cyc)=wX#(cyc)-5 : wTX1#(cyc)=wX#(cyc)+5 : pTY1#(cyc)=pY#(cyc)-5 : pTY1#(cyc)=pY#(cyc)+5	    
	   EndIf
	   ;taunt 
	   If cLeft(cyc)=0 And cRight(cyc)=0 And cUp(cyc)=0 And cDown(cyc)=0 And pCarrying(cyc)=0
	    randy=Rnd(0,100)
	    If randy=0 Then pTaunter(cyc)=Rnd(0,100)
	    If pTaunter(cyc)<85 Then pTauntAtt(cyc)=0
	    If pTaunter(cyc)=>85 And pTauntAtt(cyc)=0 Then pTauntAtt(cyc)=Rnd(1,5) 
	    If pTauntAtt(cyc)>0 Then cTaunt(cyc)=1
	   EndIf
	   If matchstate=2 And pJob(cyc)<>1 And pJob(cyc)<>3
	     If winner=cyc Or pTeam(winner)=pTeam(cyc) Then cTaunt(cyc)=1
	   EndIf
	   ;tag taunt
	   If pAnim(cyc)=>360 And pAnim(cyc)<400
	    randy=Rnd(0,150)
	    If randy=0 Then pTaunter(cyc)=Rnd(0,300)
	    If pTaunter(cyc)=>250 Then cTaunt(cyc)=1 Else cTaunt(cyc)=0
	   EndIf
	   ;CPU ATTACKING
	   If matchstate>0
	    For v=1 To no_plays
	     facing=0
	     If pDir(cyc)=0 And wX#(cyc)=<wX#(v) Then facing=1
	     If pDir(cyc)=1 And wX#(cyc)=>wX#(v) Then facing=1
	     ;check logical target
	     If pJob(cyc)=1 Then refcheck=0 Else refcheck=1 
	     If pInside(v)=1 And matchstate=1 And pDown(v)=0
	      If pJob(v)<>0 Or pMatchState(v)=2 Then refcheck=1
	      If pAnim(v)<360 Or pAnim(v)>396
	       If teams=2 And pJob(v)=0 And v<>tmLegal(pTeam(v)) Then refcheck=1
	      EndIf
	     EndIf
	     If pJob(cyc)=1 And pReady(cyc)=0 Then refcheck=0
	     If pJob(v)=1 And pJob(cyc)=<1 Then refcheck=0
	     ;check location of enemy
	     If wX#(cyc)>wX#(v)-cpuAware And wX#(cyc)<wX#(v)+cpuAware And pZ(cyc)>pZ(v)-10 And pZ(cyc)<pZ(v)+10 And cyc<>v And pTeam(cyc)<>pTeam(v) And refcheck=1; And pTeam(cyc)>0 And pMatchState(v)=1
	      bite=0
	      If pWalkAtt(cyc)<>1 And pJob(v)=0 Then bite=1
	      If pJob(cyc)=1 Then bite=1
	      If bite=1 And pDown(v)=0
	       pFoc(cyc)=v
	       If pWalkAtt(cyc)<2 Or pWalkAtt(cyc)>6 Then pWalkAtt(cyc)=3
	      EndIf
	      If wX#(cyc)=<wX#(pFoc(cyc)) And pDir(cyc)=1 And pReady(cyc)=1 Then cRight(cyc)=1
	      If wX#(cyc)>wX#(pFoc(cyc)) And pDir(cyc)=0 And pReady(cyc)=1 Then cLeft(cyc)=1
	      randy=Rnd(0,cpuIntensity);how quickly they decide
	      If cpuIntensity<150 ;docile secondaries
	       If pMatchState(cyc)=2 Or pJob(cyc)=1 Or matchstate=2 Then randy=Rnd(0,200)
	      EndIf
	      If pMatchState(cyc)=2 And pJob(cyc)=0 And matchstate=1 And pMatchState(v)=2 Then randy=Rnd(0,25000) ;super docile if eliminated
		  ;standing attacks
	      If pDown(v)=0 And AttackViable(pAnim(v))=1 And facing=1
	       If randy=0 Then cBig(cyc)=1 : cTaunt(cyc)=0
	       If randy=>1 And randy=<7 Then cPunch(cyc)=1 : cTaunt(cyc)=0
	       If randy=>8 And randy=<10 Then cKick(cyc)=1 : cTaunt(cyc)=0
	       If randy=>11 And randy=<17 Then cGrab(cyc)=1 : cTaunt(cyc)=0
	       If randy=<17 And pHolding(cyc)>0 And pSpecial(cyc)=0 Then cPunch(cyc)=1 : cKick(cyc)=0 : cBig(cyc)=0 : cGrab(cyc)=0 : cTaunt(cyc)=0
	       If pAnim(v)=40 Or pAnim(v)>99 ;kick off pinners?
	        If matchtype<>4 Or teams>0 Then cKick(cyc)=1 : cPunch(cyc)=0 : cGrab(cyc)=0 : cTaunt(cyc)=0 Else cKick(cyc)=0 : cPunch(cyc)=0 : cGrab(cyc)=0
	       EndIf
	      EndIf
	      ;ground attacks
	      If pDown(v)=1
	       If randy=>0 And wX#(cyc)>wX#(v)-40 And wX#(cyc)<wX#(v)+40 And AttackViable(pAnim(v))=2 
	        If randy=>1 And randy=<7 Then cKick(cyc)=1 : cTaunt(cyc)=0
	        If randy=>8 And randy=<10 Then cBig(cyc)=1 : cTaunt(cyc)=0
	        If randy=>11 And randy=<17 Then cGrab(cyc)=1 : cTaunt(cyc)=0
		   EndIf
		   ;go for a pin
		   chance=150-pDT(v)
		   If chance<1 Then chance=1 
		   randy=Rnd(0,chance)
		   If pInside(v)=1 And rules>0 Then insatisfied=1 Else insatisfied=0
	       If rules=0 Then insatisfied=1
		   If randy=0 And pins=1 And pMatchState(v)=1 And matchstate=1 And insatisfied=1 Then cPin(cyc)=1 : cPunch(cyc)=0 : cKick(cyc)=0 : cBig(cyc)=0 : cGrab(cyc)=0 : cTaunt(cyc)=0
	      EndIf
	      ;forget about it
	      If pInside(cyc)=0
	       If rules=0 Then randy=Rnd(0,100)
	       If rules=1 Then randy=Rnd(0,5)
	       If rules=2 Then randy=Rnd(0,1)
	       rando=Rnd(0,attTough(cyc))
	       If rules>0 And pDown(v)=1 And rando<10 Then randy=0
	      EndIf
	      If randy=0 Then pWalkAtt(cyc)=1 : cPunch(cyc)=0 : cKick(cyc)=0 : cBig(cyc)=0 : cGrab(cyc)=0 : cTaunt(cyc)=0
	     EndIf
	    Next
	   EndIf
	   ;sensible direction use
	   If cUp(cyc)=1 And cDownTim(cyc)>0 Then cUp(cyc)=0
	   If cDown(cyc)=1 And cUpTim(cyc)>0 Then cDown(cyc)=0
	   If cLeft(cyc)=1 And cRightTim(cyc)>0 Then cLeft(cyc)=0
	   If cRight(cyc)=1 And cLeftTim(cyc)>0 Then cRight(cyc)=0
	   ;promo gestures
	   If promo>0 And promotim>0 And pOutTim(cyc)=0 And pSpeaking(cyc)>0
	    cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
	    cTaunt(cyc)=1 : pTauntAtt(cyc)=pSpeaking(cyc)
	    If pHolding(cyc)>0 And weapType(pHolding(cyc))<>3 Then cTaunt(cyc)=0
	   EndIf
	 EndIf
	 ;keyboard KKKKKKKKKKKKKKKKKKKKKKKKKKKKKKK
	 If pControl(cyc)=1 Or pControl(cyc)=3
	   If KeyDown(200) Then cUp(cyc)=1
	   If KeyDown(208) Then cDown(cyc)=1
	   If KeyDown(203) Then cLeft(cyc)=1
	   If KeyDown(205) Then cRight(cyc)=1
	   If KeyDown(keyPunch) Then cPunch(cyc)=1
	   If KeyDown(keyKick) Then cKick(cyc)=1
	   If KeyDown(keyPunch) And KeyDown(keyKick) Then cBig(cyc)=1 : cPunch(cyc)=0 : cKick(cyc)=0
	   If KeyDown(keyGrab) Then cGrab(cyc)=1
	   If KeyDown(keyPin) Then cPin(cyc)=1
	   If KeyDown(keyPick) Then cPick(cyc)=1
	   If KeyDown(keyKick) And KeyDown(keyPin) Then cPick(cyc)=1 : cKick(cyc)=0 : cPin(cyc)=0
	   If KeyDown(keyGrab) And KeyDown(keyPin) Then cBurn(cyc)=1 : cGrab(cyc)=0 : cPin(cyc)=0
	   If KeyDown(57) Or KeyDown(keyTaunt) Then cTaunt(cyc)=1
	 EndIf
	 ;gamepad GGGGGGGGGGGGGGGGGGGGGGGGGGGGGGGG
	 If pControl(cyc)=2 Or pControl(cyc)=3
	   If JoyYDir()=-1 Then cUp(cyc)=1
 	   If JoyYDir()=1 Then cDown(cyc)=1
 	   If JoyXDir()=-1 Then cLeft(cyc)=1
 	   If JoyXDir()=1 Then cRight(cyc)=1
 	   If JoyDown(buttonPunch) Then cPunch(cyc)=1
       If JoyDown(buttonKick) Then cKick(cyc)=1
       If JoyDown(buttonPunch) And JoyDown(buttonKick) Then cBig(cyc)=1 : cPunch(cyc)=0 : cKick(cyc)=0
       If JoyDown(buttonGrab) Then cGrab(cyc)=1
	   If JoyDown(buttonPin) Then cPin(cyc)=1
	   If JoyDown(buttonPick) Then cPick(cyc)=1
	   If JoyDown(buttonKick) And JoyDown(buttonPin) Then cPick(cyc)=1 : cKick(cyc)=0 : cPin(cyc)=0
	   If JoyDown(buttonGrab) And JoyDown(buttonPin) Then cBurn(cyc)=1 : cGrab(cyc)=0 : cPin(cyc)=0
	   If JoyDown(buttonGrab) And JoyDown(buttonPunch) Then cTaunt(cyc)=1 : cGrab(cyc)=0 : cPunch(cyc)=0
	   If JoyDown(buttonTaunt) Then cTaunt(cyc)=1
	 EndIf
	
	 ;TRANSLATE INPUT - READY LOOP
	 If pReady(cyc)=1
	  ;declaw tag teamers!
	  If teams=2 And pChaosTim(cyc)=0 And tmLegal(pTeam(cyc))<>cyc
	   cPunch(cyc)=0 : cKick(cyc)=0 : cBig(cyc)=0
	   cPin(cyc)=0 : cGrab(cyc)=0 : cPick(cyc)=0 : cBurn(cyc)=0
	  EndIf
	  ;declaw for promos
	  If promo>0 And promotim>0 And pOutTim(cyc)=0
	   cPunch(cyc)=0 : cKick(cyc)=0 : cBig(cyc)=0
	   cPin(cyc)=0 : cGrab(cyc)=0 : cBurn(cyc)=0
	   If pControl(cyc)=0 Then cUp(cyc)=0 : cDown(cyc)=0 : cLeft(cyc)=0 : cRight(cyc)=0
	  EndIf
	  ;declaw prematch
	  If matchstate=0
	   cPunch(cyc)=0 : cKick(cyc)=0 : cBig(cyc)=0
	   cPin(cyc)=0 : cGrab(cyc)=0
	  EndIf
	  ;ready resets
	  pAnim(cyc)=0
	  pHurtReady(cyc)=1
	  If pDazed(cyc)=1
	   cPunch(cyc)=0 : cKick(cyc)=0 : cBig(cyc)=0 : cTaunt(cyc)=0
	   cPin(cyc)=0 : cGrab(cyc)=0 : cPick(cyc)=0 : cBurn(cyc)=0
	  EndIf
	  ;shoot fighting cheat
	  If optBrawl=1 Then cGrab(cyc)=0
	  ;movement
	  If cUp(cyc)=1 And cDown(cyc)=0 Then pY#(cyc)=pY#(cyc)-pSpeed#(cyc)/2 : pAnim(cyc)=1 : pTauntAtt(cyc)=0 : pTaunter(cyc)=0
	  If cDown(cyc)=1 And cUp(cyc)=0 Then pY#(cyc)=pY#(cyc)+pSpeed#(cyc)/2 : pAnim(cyc)=1 : pTauntAtt(cyc)=0 : pTaunter(cyc)=0
	  If cLeft(cyc)=1 And cRight(cyc)=0 Then wX#(cyc)=wX#(cyc)-pSpeed#(cyc) : pDir(cyc)=1 : pAnim(cyc)=1 : pTauntAtt(cyc)=0 : pTaunter(cyc)=0
	  If cRight(cyc)=1 And cLeft(cyc)=0 Then wX#(cyc)=wX#(cyc)+pSpeed#(cyc) : pDir(cyc)=0 : pAnim(cyc)=1 : pTauntAtt(cyc)=0 : pTaunter(cyc)=0
	  ;ACTIONS aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa
	  ;punch
	  If cPunch(cyc)=1 
	   pAnimTim(cyc)=0 : pReady(cyc)=0
	   If pHolding(cyc)>0 And weapType(pHolding(cyc))=7 Then Drop(cyc)
	   If pHolding(cyc)>0 And weapType(pHolding(cyc))=8 Then Drop(cyc)
	   If pHolding(cyc)>0 Then pAnim(cyc)=15 Else pAnim(cyc)=10 
	  EndIf
	  ;kick/stomp
	  If cKick(cyc)=1
	   neardowned=0 : pAnimTim(cyc)=0 : pReady(cyc)=0
	   For v=1 To no_plays
	     If wX#(cyc)>wX#(v)-35 And wX#(cyc)<wX#(v)+35 And pY#(cyc)>pY#(v)-10 And pY#(cyc)<pY#(v)+10 And cyc<>v And pDown(v)=1 And AttackViable(pAnim(v))=2
	      neardowned=1
	     EndIf
	   Next
	   If neardowned=1
	    If pHolding(cyc)>0 Then pAnim(cyc)=16 Else pAnim(cyc)=13 
	   Else
	    If pHolding(cyc)>0 And weapType(pHolding(cyc))=12 Then pAnim(cyc)=17 Else pAnim(cyc)=11
	   EndIf
	  EndIf
	  ;big/crush
	  If cBig(cyc)=1 
	   neardowned=0 : pAnimTim(cyc)=0 : pReady(cyc)=0
	   For v=1 To no_plays
	     If wX#(cyc)>wX#(v)-35 And wX#(cyc)<wX#(v)+35 And pY#(cyc)>pY#(v)-10 And pY#(cyc)<pY#(v)+10 And cyc<>v And pDown(v)=1 And AttackViable(pAnim(v))=2
	      neardowned=1
	     EndIf
	   Next
	   If neardowned=1 
	    pAnim(cyc)=14 
	   Else 
	    If pHolding(cyc)>0 And weapType(pHolding(cyc))=1 Then pAnim(cyc)=18 Else pAnim(cyc)=12
	   EndIf
	  EndIf
	  ;pinning
	  If cPin(cyc)=1 
	   ;wrestler's pin attempt
	   If pJob(cyc)=0
	    For v=1 To no_plays
	     If wX#(cyc)>wX#(v)-30 And wX#(cyc)<wX#(v)+30 And pY#(cyc)>pY#(v)-10 And pY#(cyc)<pY#(v)+10 And cyc<>v And pDown(v)=1 And pPinning(cyc)=0 And pJob(v)=0 And pAnim(v)=25
	      pPinning(cyc)=v : pPinner(v)=cyc : pY#(cyc)=pY#(v)
	      If pDir(v)=0 Then wX#(cyc)=wX#(v)-10 Else wX#(cyc)=wX#(v)+10
	      pAnimTim(cyc)=0 : pAnim(cyc)=40 : pReady(cyc)=0 : pPinFrame(cyc)=Rnd(470,478) : pCrouchFrame(cyc)=Rnd(400,405)
	      randy=Rnd(0,5)
	      If randy=0 Then pPinFrame(cyc)=pPinStyle(cyc)
	      pAnimTim(v)=0 : pAnim(v)=41 : pReady(v)=0 : pPinnedFrame(v)=Rnd(450,451)
	      If pDT(v)<50 Then pDT(v)=50
	     EndIf
	    Next
	   EndIf
	   ;referee count...
	   If pJob(cyc)=1 
	    For v=1 To no_plays
	     If pInside(v)=1 And rules>0 Then insatisfied=1 Else insatisfied=0
	     If rules=0 Then insatisfied=1
	     If teams=2 Then legal=0 Else legal=1
	     ;find a pin
	     If pTeam(v)=pTeam(pPinning(v)) And teams>0 Then teamer=1 Else teamer=0
	     If teams=2 And tmLegal(pTeam(v))=v And tmLegal(pTeam(pPinning(v)))=pPinning(v) Then legal=1
	     If wX#(cyc)>wX#(v)-70 And wX#(cyc)<wX#(v)+70 And pY#(cyc)>pY#(v)-20 And pY#(cyc)<pY#(v)+20 And cyc<>v And pPinning(v)>0 And pAnim(v)=40 And matchstate=1 And pins=1 And insatisfied=1 And pMatchState(v)=1 And pMatchState(pPinning(v))=1 And pCounter(v)=0 And pJob(v)=0 And teamer=0 And legal=1
	      pCounting(cyc)=v : pCounter(v)=cyc
	      If wX#(cyc)<wX#(v) Then pDir(cyc)=0 Else pDir(cyc)=1
	      pAnimTim(cyc)=0 : pAnim(cyc)=44 : pReady(cyc)=0
	     EndIf
	     ;find a submission
	     If pTeam(v)=pTeam(pSubmitting(v)) And teams>0 Then teamer=1 Else teamer=0
	     If teams=2 And tmLegal(pTeam(v))=v And tmLegal(pTeam(pSubmitting(v)))=pSubmitting(v) Then legal=1
	     If pSubmitting(v)>0 And wX#(cyc)>wX#(pSubmitting(v))-70 And wX#(cyc)<wX#(pSubmitting(v))+70 And pY#(cyc)>pZ(pSubmitting(v))-15 And pY#(cyc)<pZ(pSubmitting(v))+15 And cyc<>v And pTapping(pSubmitting(v))=0 And matchstate=1 And subs=1 And insatisfied=1 And pMatchState(v)=1 And pMatchState(pSubmitting(v))=1 And pCounter(v)=0 And pJob(v)=0 And pJob(pSubmitting(v))=0 And teamer=0 And legal=1
	      pCounting(cyc)=v : pCounter(v)=cyc
	      If wX#(cyc)<wX#(pSubmitting(v)) Then pDir(cyc)=0 Else pDir(cyc)=1
	      pAnimTim(cyc)=0 : pAnim(cyc)=48 : pReady(cyc)=0
	     EndIf
	     ;find a KO
	     If wX#(cyc)>wX#(v)-60 And wX#(cyc)<wX#(v)+60 And pY#(cyc)>pZ(v)-10 And pY#(cyc)<pZ(v)+10 And cyc<>v And pAnim(v)=25 And matchstate=1 And kos=1 And insatisfied=1 And pMatchState(v)=1 And pCounter(v)=0 And pJob(v)=0
	      pCounting(cyc)=v : pCounter(v)=cyc
	      If wX#(cyc)<wX#(v) Then pDir(cyc)=0 Else pDir(cyc)=1
	      pAnimTim(cyc)=0 : pAnim(cyc)=49 : pReady(cyc)=0
	     EndIf
	     ;find an injury
	     If wX#(cyc)>wX#(v)-60 And wX#(cyc)<wX#(v)+60 And pY#(cyc)>pZ(v)-10 And pY#(cyc)<pZ(v)+10 And cyc<>v And pAnim(v)=25 And matchstate=1 And injs=1 And insatisfied=1 And pMatchState(v)=1 And pCounter(v)=0 And pJob(v)=0
	      pCounting(cyc)=v : pCounter(v)=cyc
	      If wX#(cyc)<wX#(v) Then pDir(cyc)=0 Else pDir(cyc)=1
	      pAnimTim(cyc)=0 : pAnim(cyc)=49 : pReady(cyc)=0
	     EndIf
	     ;find blood
	     If wX#(cyc)>wX#(v)-60 And wX#(cyc)<wX#(v)+60 And pY#(cyc)>pZ(v)-10 And pY#(cyc)<pZ(v)+10 And cyc<>v And pAnim(v)=25 And matchstate=1 And bleeds=1 And insatisfied=1 And pMatchState(v)=1 And pCounter(v)=0 And pJob(v)=0
	      pCounting(cyc)=v : pCounter(v)=cyc
	      If wX#(cyc)<wX#(v) Then pDir(cyc)=0 Else pDir(cyc)=1
	      pAnimTim(cyc)=0 : pAnim(cyc)=49 : pReady(cyc)=0
	     EndIf
	    Next
	   EndIf
	  EndIf
	  ;pick up/drop an item
	  If cPick(cyc)=1 
	    If pCarrying(cyc)=0 And pHolding(cyc)=0 Then pAnimTim(cyc)=0 : pAnim(cyc)=50 : pReady(cyc)=0
	    If pCarrying(cyc)>0 Then pAnimTim(cyc)=0 : pAnim(cyc)=51 : pReady(cyc)=0
	    If pHolding(cyc)>0 Then pAnimTim(cyc)=0 : pAnim(cyc)=54 : pReady(cyc)=0
	  EndIf
	  ;hide under ring! (cheat)
	  If KeyDown(35) And wX#(cyc)=>-261 And wX#(cyc)=<261 And pY#(cyc)=415 Then pAnimTim(cyc)=0 : pAnim(cyc)=345 : pReady(cyc)=0
	  ;grappling
	  If cGrab(cyc)=1 
	   neardowned=0 : pAnimTim(cyc)=0 : pReady(cyc)=0
	   For v=1 To no_plays
	     ;facing=0
	     If wX#(cyc)>wX#(v)-40 And wX#(cyc)<wX#(v)+40 And pY#(cyc)>pY#(v)-10 And pY#(cyc)<pY#(v)+10 And cyc<>v And pDown(v)=1 And pGrappling(cyc)=0 And pGrappling(v)=0 And pGrappler(v)=0 And AttackViable(pAnim(v))=2
	      neardowned=1
	     EndIf
	   Next
	   If neardowned=1 Then pAnim(cyc)=73 Else pAnim(cyc)=70
	  EndIf
	  ;set fire / destroy / fix item
	  If cBurn(cyc)=1 And pCarrying(cyc)=0 And pHolding(cyc)=0 Then pAnimTim(cyc)=0 : pAnim(cyc)=52 : pReady(cyc)=0
	  If cBurn(cyc)=1 And pCarrying(cyc)>0 And iState(pCarrying(cyc))=0 Then pAnimTim(cyc)=0 : pAnim(cyc)=14 : pReady(cyc)=0
	  If cBurn(cyc)=1 And pCarrying(cyc)>0 And iState(pCarrying(cyc))>0 Then pAnimTim(cyc)=0 : pAnim(cyc)=55 : pReady(cyc)=0
	  ;taunt
	  If cTaunt(cyc)=1 Then pAnim(cyc)=60 : pReady(cyc)=0
	  ;blade job
	  If KeyDown(48) And KeyDown(38) Then pAnimTim(1)=0 : pAnim(1)=2 : pReady(1)=0
	  ;climbing translations
	  Climbing(cyc)	 
	 EndIf ;end if ready
	
	 ;check location 
     If pAnim(cyc)<330 Or pAnim(cyc)=>400
      If pOut(cyc)=1 Then CheckLocation(cyc)
     EndIf

     ;referee's gaze
     If pJob(cyc)=1
      facing=0
      For watch=1 To no_plays
       pWatched(watch)=0 : pWatcher(watch)=0
       If pDir(cyc)=0 And wX#(cyc)<wX#(watch) And pDown(cyc)=0 And pInside(cyc)=1 Then pWatched(watch)=1 : pWatcher(watch)=cyc
       If pDir(cyc)=1 And wX#(cyc)>wX#(watch) And pDown(cyc)=0 And pInside(cyc)=1 Then pWatched(watch)=1 : pWatcher(watch)=cyc
      Next
     EndIf
	
	 ;hhhh HEALTH CHECKS hhhhhhhhhh
	 randy=Rnd(0,300-(attEnd(cyc)*2))
	 If pControl(cyc)>0 And optDifficulty=5 Then randy=1 ;allow player health restore?
	 If randy=0 And pInjured(cyc)=0
	  pHP(cyc)=pHP(cyc)+Rnd(0,1)
	  If matchstate=1
	   If pAnim(cyc)=>360 And pAnim(cyc)=<396 Then pHealth(cyc)=pHealth(cyc)+Rnd(0,1) Else pHealth(cyc)=pHealth(cyc)+1
	  EndIf
	 EndIf
	 randy=Rnd(0,200)
	 If randy=0 And pInjured(cyc)>0 And pReady(cyc)=1 Then pHP(cyc)=pHP(cyc)-1 : pHealth(cyc)=pHealth(cyc)-1 : PlaySound sPain(Rnd(1,2))
	 If randy=1 And pInjured(cyc)=2 Then pHealth(cyc)=pHealth(cyc)-1 : pHP(cyc)=pHP(cyc)-1
	 If pHP(cyc)>(pHealth(cyc)/10)+5 Then pHP(cyc)=(pHealth(cyc)/10)+5
	 If pInjured(cyc)=2 And pHP(cyc)>1 Then pHP(cyc)=1 
	 If pHealth(cyc)<0 Then pHealth(cyc)=0
	 If pHealth(cyc)>maxHealth Then pHealth(cyc)=maxHealth
	 If pHealth(cyc)>pHealthMax(cyc) And viewing=0 Then pHealth(cyc)=pHealthMax(cyc)
	 ;gassed!
	 If pInside(cyc)=1 And gassed=1 And randy=1 And pReady(cyc)=1
	  pHP(cyc)=pHP(cyc)-2 : pHealth(cyc)=pHealth(cyc)-2 : PlaySound sPain(Rnd(1,2)) 
	 EndIf
	 ;hurt/injured
	 If pHealth(cyc)=<30 Or pInjured(cyc)>0
	  If pHolding(cyc)=0 And pCarrying(cyc)=0
	   pStandFrame(cyc)=10 : pRunFrame(cyc)=10
	   pSpeed#(cyc)=pDefSpeed#(cyc)/2
	   If pInjured(cyc)>0 Then pSpeed#(cyc)=0.5
	  EndIf
	 Else
	  If pHolding(cyc)=0 And pCarrying(cyc)=0
	   pStandFrame(cyc)=Stance(pStandStyle(cyc))
	   pRunFrame(cyc)=Stance(pRunStyle(cyc))
       pSpeed#(cyc)=pDefSpeed#(cyc)
	  EndIf
	 EndIf
	 ;dazed
	 If pDazed(cyc)=1
	  If pHolding(cyc)>0 Or pCarrying(cyc)>0 Then Drop(cyc)
	  pStandFrame(cyc)=15 : pRunFrame(cyc)=15 : pSpeed#(cyc)=-0.4
	  randy=Rnd(0,100)
	  If randy=0 And pReady(cyc)=1 Then pHP(cyc)=pHP(cyc)-1 : PlaySound sPain(1)
	  pDazeTim(cyc)=pDazeTim(cyc)-1
	  If gfxHead(cyc)=6 And pBloody(cyc)=0 Then pDazeTim(cyc)=0 ;helmet protect
	  If pDazeTim(cyc)=<0 Then pDazed(cyc)=0 : pSpeed#(cyc)=pDefSpeed#(cyc) : pStandFrame(cyc)=Stance(pStandStyle(cyc)) : pRunFrame(cyc)=Stance(pRunStyle(cyc))
	 EndIf
	 ;tag protection
	 If teams=2 And pAnim(cyc)=>360 And pAnim(cyc)<400 And pHP(cyc)<1 Then pHP(cyc)=1
	 ;falldown
	 If pHP(cyc)=<0 And pDown(cyc)=0 And pAnim(cyc)<>24
	  PlaySound sFall : PlaySound sPain(2) : pHeat(cyc)=pHeat(cyc)-1
	  pAnimTim(cyc)=0 : pAnim(cyc)=24 : pReady(cyc)=0
	  If pDT(cyc)=<0 Then pDT(cyc)=(200-pHealth(cyc))+10
	  If pInjured(cyc)=2 Then pDT(cyc)=pDT(cyc)+Rnd(50,500)
	 EndIf
	 ;breathing alterations
	 pTBreathe(cyc)=pHP(cyc)*10
	 If randy<20
	  If pBreathe(cyc)>pTBreathe(cyc) Then pBreathe(cyc)=pBreathe(cyc)-1
	  If pBreathe(cyc)<pTBreathe(cyc) Then pBreathe(cyc)=pBreathe(cyc)+1
	 EndIf
	 If pBreathe(cyc)<20 Then pBreathe(cyc)=20
	 If pBreathe(cyc)>150 Then pBreathe(cyc)=150
	 ;CHECKS
	 If pAnim(cyc)<44 Or pAnim(cyc)>46 Then pCount(cyc)=0
	 
	 ;sssss HEAT CONTROL ssssssssssss
     randy=Rnd(0,(attPop(cyc)*2)+100)
     If pControl(cyc)=0 And optDifficulty=5 Then randy=Rnd(0,(attPop(cyc)*3)+100)
     If pJob(cyc)=1 Or pJob(cyc)=2 Then randy=Rnd(0,attPop(cyc))
	 If randy=0 Then pHeat(cyc)=pHeat(cyc)-1
	 If pHeat(cyc)<0 Then pHeat(cyc)=0
	 If pHeat(cyc)>100 Then pHeat(cyc)=100
	 If pHeat(cyc)=>100 And pSpecial(cyc)=0 And pReady(cyc)=1 Then pAnimTim(cyc)=0 : pAnim(cyc)=61 : pReady(cyc)=0
	 ;SPECIAL EFFECTS
	 If pSpecial(cyc)=1
	  pHeat(cyc)=100
	  If pHolding(cyc)=0 And pCarrying(cyc)=0 Then pStandFrame(cyc)=Stance(pSpecialStand(cyc)) : pRunFrame(cyc)=Stance(pSpecialRun(cyc))
	  pSpeed#(cyc)=pDefSpeed#(cyc)+0.5
	  randy=Rnd(0,50)
      If randy=0 Then pHealth(cyc)=pHealth(cyc)+1 
      If randy<5 Then pHP(cyc)=pHP(cyc)+1 
      pDazed(cyc)=0 : pDazeTim(cyc)=0
      attStr(cyc)=100
  	  attSkl(cyc)=1000
	 EndIf
	 ;wear off
	 pSpecialTim(cyc)=pSpecialTim(cyc)-1
	 If pSpecialTim(cyc)<0 Then pSpecialTim(cyc)=0
	 If pSpecialTim(cyc)=0 And pSpecial(cyc)=1 
	  pHeat(cyc)=Rnd(30,50) : pSpecial(cyc)=0
	  attStr(cyc)=charStr(pChar(cyc))
  	  attSkl(cyc)=charSkl(pChar(cyc))
	  pSpeed#(cyc)=pDefSpeed#(cyc)
	  If pHolding(cyc)=0 And pCarrying(cyc)=0 Then pStandFrame(cyc)=Stance(pStandStyle(cyc)) : pRunFrame(cyc)=Stance(pRunStyle(cyc))
	 EndIf
	
	 ;Go to animations
	 Anims(cyc)
	
	 ;MATCH STIPULATIONS 
	 If matchstate=1
	  ;time up
	  If timelim>0 And rMins=>timelim 
	   rMins=timelim : rSecs=0
	   winner=0 : matchstate=2 
	   PlaySound sBell : Pop(0,5,1)
	   For checker=1 To no_plays
  	    pMatchState(checker)=1
 	   Next
	   ;who had the most? INDIVIDUAL
	   If teams=0
	    If matchtype=2 Or matchtype=3
	     hiscore=0 : wendy=0
	     For count=1 To no_plays
	      If pJob(count)=0 And pFallsFor(count)=hiscore Then wendy=0
	      If pJob(count)=0 And pFallsFor(count)>hiscore Then hiscore=pFallsFor(count) : wendy=count
	     Next
	     WinMatch(wendy)
	    EndIf
	   EndIf
	   ;who had most TEAM
	   If teams>0
	    If matchtype=2 Or matchtype=3
	     hiscore=0 : wendy=0
	     For count=1 To no_plays
	      If pJob(count)=0 And tmFallsFor(pTeam(count))=hiscore Then wendy=0
	      If pJob(count)=0 And tmFallsFor(pTeam(count))>hiscore Then hiscore=tmFallsFor(pTeam(count)) : wendy=count
	     Next
	     WinMatch(wendy)
	    EndIf
	   EndIf
	   ;24/7
	   If matchtype=5 And leader>0 Then WinMatch(leader)
	   ;angry at lack of winner
	   If winner=0 And matchtype>0 Then entScore=entScore-entHype : Pop(0,10,1)
	  EndIf
	  ;FIND INDIVUAL WINNER
	  If teams=0
	   ;First fall wins
	   If matchtype=1 And pFallsFor(cyc)=>1 And pJob(cyc)=0 Then WinMatch(cyc)
	   ;best of three
	   If matchtype=2 And pFallsFor(cyc)=>2 And pJob(cyc)=0 Then WinMatch(cyc)
	   ;elimination matches
	   If matchtype=4 
	    If pFallsAgainst(cyc)>0 And pJob(cyc)=0 Then pMatchState(cyc)=2
	    guysleft=0 : guy=0
	    For count=1 To no_plays
	     If pMatchState(count)=1 And pJob(count)=0 Then guysleft=guysleft+1 : guy=count
	    Next
	    If guysleft=1 Then WinMatch(guy)
	   EndIf
	   ;find iron man leader
	   If matchtype=3
	     hiscore=0 : leader=0
	     For count=1 To no_plays
	      If pJob(count)=0 And pFallsFor(count)=hiscore Then leader=0
	      If pJob(count)=0 And pFallsFor(count)>hiscore Then hiscore=pFallsFor(count) : leader=count
	     Next
	   EndIf
	  EndIf
	  ;FIND TEAM WINNERS
	  If teams>0
	   ;First fall wins
	   If matchtype=1 And tmFallsFor(pTeam(cyc))=>1 And pJob(cyc)=0
	    wendy=0
	    For checker=1 To no_wrestlers
	     If pFallsFor(checker)=>1 And pTeam(checker)=pTeam(cyc) Then wendy=checker
	    Next 
	    WinMatch(wendy)
	   EndIf
	   ;best of three
	   If matchtype=2 And tmFallsFor(pTeam(cyc))=>2 And pJob(cyc)=0 Then WinMatch(cyc)
	   ;elimination matches teams
	   If matchtype=4
	    If pFallsAgainst(cyc)>0 And pJob(cyc)=0 
	     If teams=2 And pMatchState(cyc)<2 Then pMatchState(cyc)=2 : LegalMan(pTeam(cyc)) : SwapControls(cyc,tmLegal(pTeam(cyc)))
	     pMatchState(cyc)=2
	    EndIf
	    guysleft1=0 : guy1=0 : guysleft2=0 : guy2=0
	    For count=1 To no_plays
	     If pMatchState(count)=1 And pJob(count)=0 And pTeam(count)=1 Then guysleft1=guysleft1+1 : guy1=count
	     If pMatchState(count)=1 And pJob(count)=0 And pTeam(count)=2 Then guysleft2=guysleft2+1 : guy2=count
	    Next
	    If guysleft1=0 Then WinMatch(guy2)
	    If guysleft2=0 Then WinMatch(guy1)
	   EndIf
	  EndIf
	 EndIf
	;ccccccccccccccccccccccccccccccccccccccc
	Next
	
	;FFFFFFFFF CONSTRUCT FRAMEs FFFFFFFFFFFFFFFFFFFFFFFFF
	For cyc=1 To no_plays
	 ;check location (if not climbing)
	 If pAnim(cyc)<330 Or pAnim(cyc)=>400
      If pOut(cyc)=1 Then CheckLocation(cyc)
     EndIf
     ;construct
	 pX#(cyc)=cam#+wX#(cyc)
	 ;talk
	 If fTalk(pFrame(cyc))=1
	  randy=Rnd(0,45)
	  If randy=0 Then pTalkHead(cyc)=Rnd(0,2)
	  If randy=1 Then pTalkHead(cyc)=0
	  fHeadF(pFrame(cyc))=pTalkHead(cyc)
	 EndIf
	 If pDir(cyc)=0
	  pHeadF(cyc)=fHeadF(pFrame(cyc))
	  pHeadX#(cyc)=pX#(cyc) + fHeadX#(pFrame(cyc))
	  pHeadY#(cyc)=pY#(cyc) + fHeadY#(pFrame(cyc))
	  pHeadZ(cyc)=pZ(cyc) + fHeadZ(pFrame(cyc))
	  pBodyF(cyc)=fBodyF(pFrame(cyc))
	  pBodyX#(cyc)=pX#(cyc) + fBodyX#(pFrame(cyc))
	  pBodyY#(cyc)=pY#(cyc) + fBodyY#(pFrame(cyc))
	  pBodyZ(cyc)=pZ(cyc) + fBodyZ(pFrame(cyc))
	  pLegsF(cyc)=fLegsF(pFrame(cyc))
	  pLegsX#(cyc)=pX#(cyc) + fLegsX#(pFrame(cyc))
	  pLegsY#(cyc)=pY#(cyc) + fLegsY#(pFrame(cyc))
	  pLegsZ(cyc)=pZ(cyc) + fLegsZ(pFrame(cyc))
	 Else
	  pHeadF(cyc)=fHeadF(pFrame(cyc))
	  pHeadX#(cyc)=pX#(cyc) - fHeadX#(pFrame(cyc))
	  pHeadY#(cyc)=pY#(cyc) + fHeadY#(pFrame(cyc))
	  pHeadZ(cyc)=pZ(cyc) + fHeadZ(pFrame(cyc))
	  pBodyF(cyc)=fBodyF(pFrame(cyc))
	  pBodyX#(cyc)=pX#(cyc) - fBodyX#(pFrame(cyc))
	  pBodyY#(cyc)=pY#(cyc) + fBodyY#(pFrame(cyc))
	  pBodyZ(cyc)=pZ(cyc) + fBodyZ(pFrame(cyc))
	  pLegsF(cyc)=fLegsF(pFrame(cyc))
	  pLegsX#(cyc)=pX#(cyc) - fLegsX#(pFrame(cyc))
	  pLegsY#(cyc)=pY#(cyc) + fLegsY#(pFrame(cyc))
	  pLegsZ(cyc)=pZ(cyc) + fLegsZ(pFrame(cyc))
	 EndIf
	 ;heel flip
	 If pHeel(cyc)=1 And pHeadF(cyc)=<2 Then pHeadF(cyc)=pHeadF(cyc)+3
	 ;blood flip
	 If pBloody(cyc)=1 Then pHeadF(cyc)=pHeadF(cyc)+BloodFlip
	Next
	
	;ITEM LOOP iiiiiiiiiiiiiiiiiiiiiiiiiiiiiiiii
    For cyc=1 To no_items
     iZ(cyc)=iY#(cyc)
     If iState(cyc)=1 Then iFrame(cyc)=1
     ;burn
     If iState(cyc)=2
      randy=Rnd(0,10)
      If randy=0 Then iFrame(cyc)=Rnd(2,3)
      randy=Rnd(0,1000)
      If randy=0
       StopChannel chFire(cyc)
       iState(cyc)=1
      EndIf 
     EndIf
     ;carrying
     If iCarrier(cyc)>0
      iDir(cyc)=pDir(iCarrier(cyc))
      iX#(cyc)=wX#(iCarrier(cyc))+iXOff#(cyc)
      iY#(cyc)=(pY#(iCarrier(cyc))-iCarryOff1(iType(cyc)))+iYOff#(cyc)
      iZ(cyc)=pZ(iCarrier(cyc))+2
      If iState(cyc)=1 Or iState(cyc)=2 Then iY#(cyc)=(pY#(iCarrier(cyc))-iCarryOff2(iType(cyc)))+iYOff#(cyc)
      randy=Rnd(0,20)
      If randy=0 Then iXOff#(cyc)=Rnd(-2,2) : iYOff#(cyc)=Rnd(-2,2)
     EndIf
    Next
    ;WEAPON LOOP wwwwwwwwwwwwwwww
    For cyc=1 To no_weaps
     If weapCarrier(cyc)>0
      weapDir(cyc)=pDir(weapCarrier(cyc))
      weapX#(cyc)=wX#(weapCarrier(cyc))
      weapY#(cyc)=pY#(weapCarrier(cyc))
     EndIf
    Next
	;GORE LOOP
	For cyc=1 To no_spurts
     If goreState(cyc)=1
      goreTim(cyc)=goreTim(cyc)-1
      If goreTim(cyc)<0 Then goreTim(cyc)=0
      goreFrame(cyc)=0
      If goreTim(cyc)>500 Then goreFrame(cyc)=1
      If goreTim(cyc)>1000 Then goreFrame(cyc)=2
      If goreTim(cyc)=0 And optBlood=1 Then goreState(cyc)=0
     EndIf
     If bloodState(cyc)=1
      bloodY#(cyc)=bloodY#(cyc)+1
      bloodTim(cyc)=bloodTim(cyc)-1
      If bloodTim(cyc)<0 Then bloodTim(cyc)=0
      bloodFrame(cyc)=0
      If bloodTim(cyc)>15 Then bloodFrame(cyc)=0
      If bloodTim(cyc)>5 Then bloodFrame(cyc)=1
      If bloodTim(cyc)=0 Then bloodState(cyc)=0
     EndIf
    Next
    ;EXPLOSION LOOP
	For cyc=1 To no_explodes
     If exState(cyc)=1
      exTim(cyc)=exTim(cyc)-1
      If exTim(cyc)<0 Then exTim(cyc)=0
      exFrame(cyc)=0
      If exTim(cyc)>10 Then exFrame(cyc)=1
      If exTim(cyc)>20 Then exFrame(cyc)=2
      If exTim(cyc)>50 Then exFrame(cyc)=1
      If exTim(cyc)>60 Then exFrame(cyc)=0
      If exTim(cyc)=0 Then exState(cyc)=0
      ;damage items & players
      If exTim(cyc)=60
       For v=1 To no_items
 		If iX#(v)>exX#(cyc)-100 And iX#(v)<exX#(cyc)+100 And iY#(v)>exY#(cyc)-30 And iY#(v)<exY#(cyc)+30 And iCarrier(v)=0
		 PlaySound iSound(iType(v))
		 iX#(v)=iX#(v)+Rnd(-15,15) : iY#(v)=iY#(v)+Rnd(-5,5)
		 iDir(v)=Rnd(0,1)
         If iState(v)<>2 Then iState(v)=2 : PlaySound sBurn : LoopSound sFire : chFire(v)=PlaySound(sFire)
 		EndIf
	   Next
	   For v=1 To no_plays
 		If wX#(v)>exX#(cyc)-100 And wX#(v)<exX#(cyc)+100 And pY#(v)>exY#(cyc)-30 And pY#(v)<exY#(cyc)+30
		 PlaySound sPain(3) : entHard=entHard+1 : Injure(v)
		 pHP(v)=pHP(v)-5 : pHealth(v)=pHealth(v)-5
         If pDown(v)=0 Then pDazed(v)=1 : pDazeTim(v)=Rnd(10,400)
 		EndIf
	   Next
	  EndIf
     EndIf
    Next
    
    ;end of pause loop!
    EndIf
		
  ;fffff END OF FRAME RATING ffffffffffffffffffffffffffffffffffffffffff
  Next

  ;DISPLAY
  TileBlock gGround,cam#-400,180
  DrawImage gBG,cam#-633,90 : DrawImage gBG,cam#-299,90
  DrawImage gBG,cam#+35,90  : DrawImage gBG,cam#+369,90
  DrawImage gBG,cam#+703,90
  
  ;zzzzzz Z ORDERING zzzzzzzzzzzzzzzzz	 
  For plane=0 To 600
   ;players
   For cyc=1 To no_plays
    If plane=pHeadZ(cyc) And pDir(cyc)=0 Then DrawImage pHead(cyc),pHeadX#(cyc),pHeadY#(cyc),pHeadF(cyc)
    If plane=pBodyZ(cyc) And pDir(cyc)=0 Then DrawImage pBody(cyc),pBodyX#(cyc),pBodyY#(cyc),pBodyF(cyc)
    If plane=pLegsZ(cyc) And pDir(cyc)=0 And pLegsF(cyc)=<LegsFlip Then DrawImage pLegs(cyc),pLegsX#(cyc),pLegsY#(cyc),pLegsF(cyc)
    If plane=pHeadZ(cyc) And pDir(cyc)=1 Then DrawImage pHeadFlip(cyc),pHeadX#(cyc),pHeadY#(cyc),pHeadF(cyc)
    If plane=pBodyZ(cyc) And pDir(cyc)=1 Then DrawImage pBodyFlip(cyc),pBodyX#(cyc),pBodyY#(cyc),pBodyF(cyc)
    If plane=pLegsZ(cyc) And pDir(cyc)=1 And pLegsF(cyc)=<LegsFlip Then DrawImage pLegsFlip(cyc),pLegsX#(cyc),pLegsY#(cyc),pLegsF(cyc)
    ;display preference
    SetFont font1
    showMeters=0 : pTag$(cyc)=""
    If optMeters=1 And pJob(cyc)=0 Then showMeters=1
    If optMeters=2 Then showMeters=1
    If plane=pZ(cyc)-1 And showMeters=0
     If pOutTim(cyc)>0 Then Color 255,255,255 : pTag$(cyc)=pName$(cyc)
     ;control state
     For checker=1 To 3
      If controltim(checker)>0 And controlchar(checker)=cyc
       If checker=1 Then Color 0,0,255 : pTag$(cyc)="KEYBOARD"
       If checker=2 Then Color 155,0,155 : pTag$(cyc)="GAMEPAD"
       If checker=3 Then Color 255,100,200 : pTag$(cyc)="CONTROL"
      EndIf
     Next 
     Outline(pTag$(cyc),pX#(cyc),pZ(cyc)-68,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
    EndIf
    If plane=pZ(cyc)-1 And showMeters=1
     ;team indicator
     If teams=1 And pJob(cyc)=0
      If pTeam(cyc)=1 Then Color 0,0,255 Else Color 255,255,255
      Oval pX#(cyc)-28,pZ(cyc)-62,6,6,1
      If pTeam(cyc)=1 Then Color 0,0,55 Else Color 55,55,55
      Oval pX#(cyc)-28,pZ(cyc)-62,6,6,0
     EndIf 
     ;health meters
     If optLength=0 Then divider=4 Else divider=2
     Color 130,0,0
     Rect pX#(cyc)-25,pZ(cyc)-60,maxHealth/divider,5,1
     Color 200,0,0
     Rect pX#(cyc)-24,pZ(cyc)-59,(maxHealth/divider)-1,3,1
     Color 0,130,0
     If teams=1 And pJob(cyc)=0 ;team indicate
      If pTeam(cyc)=1 Then Color 0,0,155 Else Color 155,155,155
     EndIf
     Rect pX#(cyc)-25,pZ(cyc)-60,pHealth(cyc)/divider,5,1
     Color 0,200,0
     If teams=1 And pJob(cyc)=0 ;team indicate
      If pTeam(cyc)=1 Then Color 0,0,255 Else Color 255,255,255
     EndIf
     Rect pX#(cyc)-24,pZ(cyc)-59,(pHealth(cyc)/divider)-2,3,1
     ;special meter
     Color 200,100,0
     Line pX#(cyc)-25,pZ(cyc)-55,(pX#(cyc)-25)+49,pZ(cyc)-55
     If pSpecial(cyc)=1 Then Color 255,Rnd(150,230),0 Else Color 250,230,0
     Line pX#(cyc)-25,pZ(cyc)-55,(pX#(cyc)-25)+(pHeat(cyc)/2),pZ(cyc)-55
     Color 250,150,0
     Line pX#(cyc)-25,pZ(cyc)-55,(pX#(cyc)-25)+2,pZ(cyc)-55
     ;tags
     pTag$(cyc)=""
     SetFont font1
     If pInjured(cyc)>0 And pSpecial(cyc)=0
      If pInjured(cyc)=2 Then Color 80,0,0 Else Color Rnd(150,250),0,0
      pTag$(cyc)="INJURED!"
     EndIf
     If pSpecial(cyc)=1 Then Color 255,Rnd(150,230),0 : pTag$(cyc)="SPECIAL!"
     If teams=0 And matchstate=2 And winner=cyc And pJob(cyc)=0 Then Color 0,Rnd(150,230),0 : pTag$(cyc)="WINNER!"
     If teams>0 And matchstate=2 And pTeam(winner)=pTeam(cyc) And pJob(cyc)=0 Then Color 0,Rnd(150,230),0 : pTag$(cyc)="WINNER!"
     If pMatchState(cyc)=2 And matchstate=1 And pJob(cyc)=0 Then Color 60,60,60 : pTag$(cyc)="ELIMINATED!"
     If teams=2 And matchstate=1
      If tmLegal(pTeam(cyc))<>cyc And pChaosTim(cyc)=0 And pJob(cyc)=0 And pMatchState(cyc)=1 And wX#(cyc)=>-200 And wX#(cyc)=<200 And pY#(cyc)=>170 And pY#(cyc)=<310 Then Color 255,Rnd(50,130),0 : pTag$(cyc)="GET OUT!"
      If tmLegal(pTeam(cyc))<>cyc And pChaosTim(cyc)>0 And pJob(cyc)=0 And pMatchState(cyc)=1 And pAnim(cyc)>360 And pAnim(cyc)<400 And pWatched(cyc)=0 Then Color 0,Rnd(130,230),0 : pTag$(cyc)="GET IN!"
      If tmLegal(pTeam(cyc))=cyc And pChaosTim(cyc)>0 Then Color 255,255,0 : pTag$(cyc)="LEGAL" 
     EndIf
     If matchtype=5 And leader=cyc And matchstate=1 Then Color 0,200,0 : pTag$(cyc)="LEADER"
     If dqs=1 And pInside(cyc)=1 And pWatched(cyc)=1 And pHolding(cyc)>0 And pJob(cyc)=0 And pInside(pWatcher(cyc))=1 And matchstate=1 Then Color Rnd(150,255),0,0 : pTag$(cyc)="DON'T DO IT!"
     If pOutTim(cyc)>0 Then Color 255,255,255 : pTag$(cyc)=pName$(cyc)
     ;control state
     For checker=1 To 3
      If controltim(checker)>0 And controlchar(checker)=cyc
       SetFont font1
       If checker=1 Then Color 0,0,255 : pTag$(cyc)="KEYBOARD"
       If checker=2 Then Color 155,0,155 : pTag$(cyc)="GAMEPAD"
       If checker=3 Then Color 255,100,200 : pTag$(cyc)="CONTROL"
      EndIf
     Next 
     Outline(pTag$(cyc),pX#(cyc),pZ(cyc)-68,0,0,0,ColorRed(),ColorGreen(),ColorBlue())
     ;stats
     If pJob(cyc)=0 And matchstate>0 And teams=0
      SetFont font1
      If matchtype=2 Then Outline(pFallsFor(cyc)+"/2",pX#(cyc),pZ(cyc)+60,0,0,0,255,255,255)
      If matchtype=3 
       If leader=cyc Then Outline(pFallsFor(cyc),pX#(cyc),pZ(cyc)+60,0,0,0,0,230,0)
       If leader<>cyc Then Outline(pFallsFor(cyc),pX#(cyc),pZ(cyc)+60,0,0,0,255,255,255)
      EndIf
     EndIf
    EndIf
    ;speech bubble
    If actor1=cyc Or actor2=cyc
     If optCage=0 And plane=pZ(cyc)+1 And promo>0 And promotim>0 Then Speech(cyc,promo)
     If optCage=1 And plane=420 And promo>0 And promotim>0 Then Speech(cyc,promo)
    EndIf
   Next
   ;items
   For cyc=1 To no_items
    If plane=iZ(cyc) 
      If iDir(cyc)=0 Then DrawImage i(cyc),cam#+iX#(cyc),iY#(cyc),iFrame(cyc)
      If iDir(cyc)=1 Then DrawImage i(cyc),cam#+iX#(cyc),iY#(cyc),iFrame(cyc)+ItemFlip
    EndIf
   Next
   ;SCENERY
   ;back crowd sides
   If plane=145
    If optCrowd=4
     DrawImage gCrowd3,(cam#-540)+crowd3x,140+crowd3y
     DrawImage gCrowd1,cam#+crowd1x,140+crowd1y
     DrawImage gCrowd2,(cam#+540)+crowd2x,140+crowd2y 
    EndIf
   EndIf
   ;front crowd sides
   If plane=163
    If optCrowd=>2
     DrawImage gCrowd1,(cam#-540)+crowd1x,170+crowd1y 
     DrawImage gCrowd3,(cam#+540)+crowd3x,170+crowd3y
    EndIf
   EndIf
   ;back crowd middle
   If plane=140 And optCrowd=3 Then DrawImage gCrowd1,cam#+crowd1x,140+crowd1y
   ;signs
   If plane=155 And optCrowd=>1 And optSigns>0
    For cyc=1 To 10
     If optCrowd=1 And signX#(cyc)>-250 And signX#(cyc)<250 Then DrawImage gSigns,cam#+signX#(cyc),signY#(cyc),gSign(cyc)
     If optCrowd=>2 Then DrawImage gSigns,cam#+signX#(cyc),signY#(cyc),gSign(cyc)
    Next
   EndIf
   ;front crowd
   If plane=163 And optCrowd=>1 Then DrawImage gCrowd2,cam#+crowd2x,170+crowd2y
   ;upper railings
   If plane=164 And optRailings=1 Then DrawImage gRailings2,cam#-2,208
   ;cage
   If plane=164 And optCage=1 Then DrawImage gCageBack,cam#-cageBackX,cageBackY
   If plane=210 And optCage=1 Then DrawImage gCageSides,cam#-cageSidesX,cageSidesY
   If plane=405 And optCage=1 Then DrawImage gCageFront,cam#-cageFrontX,cageFrontY
   ;ring & ropes
   If plane=167 Then DrawImage gRing,cam#,325
   If plane=399 Then DrawImage gApron,cam#-2,421
   If plane=400 Then DrawImage gRopes,cam#-1,340
   ;tribute image
   If plane=401 And optTribute>0 And optApron=5
    DrawImage gBodies,cam#-75,420,charBody1(fedRoster(0,optTribute))-1
    DrawImage gHeads,cam#-76,415,charHead1(fedRoster(0,optTribute))-1
    SetFont font2 : Color 255,155,255
    Text cam#+20,425,charName$(fedRoster(0,optTribute)),1,0
   EndIf
   ;focus set
   If plane=167 And optFocus=1 Then DrawImage gFocus,cam#-setX,setY
   ;gas! 
   If plane=580 And gassed=1 Then DrawImage gGas,cam#-gasX,gasY
   ;weapons
   If plane=168
    For cyc=1 To no_weaps
     If weapCarrier(cyc)=0 Then DrawImage weap(cyc),cam#+weapX#(cyc),weapY#(cyc),weapDir(cyc)
    Next
   EndIf
   ;blood
   If optBlood>0
    For cyc=1 To no_spurts
     If plane=168 And goreState(cyc)>0 Then DrawImage Gore(cyc),cam#+goreX#(cyc),goreY#(cyc),goreFrame(cyc)
     If plane=bloodZ(cyc) And bloodState(cyc)>0 Then DrawImage Blood(cyc),cam#+bloodX#(cyc),bloodY#(cyc),bloodFrame(cyc)
    Next
   EndIf
   ;explosions
   For cyc=1 To no_explodes
    If plane=exZ(cyc) And exState(cyc)>0 Then DrawImage Explosion(cyc),cam#+exX#(cyc),exY#(cyc),exFrame(cyc)
   Next
   ;entrance
   If plane=195
    DrawImage gEntrance,cam#-660,186
    randy=Rnd(0,100)
    If randy=0 Then vid=Rnd(0,no_vids) 
    If optVideo=1
     DrawImage gScreen,cam#-660,82
     DrawImage gVideo(vid),cam#-659,83
    EndIf
    If optVideo=2
     DrawImage gScreen,cam#-660,56
     DrawImage gVideo(vid),cam#-659,57
    EndIf 
    If optVideo=3
     DrawImage gScreen,cam#,36
     DrawImage gVideo(vid),cam#+1,37
    EndIf 
   EndIf
   ;lower railings
   If plane=600 And optFront=1
    If optRailings=1 Then DrawImage gRailings,cam#,590
    If optCrowd=>2
     DrawImage gCrowd2,(cam#-540)+crowd1x,600+crowd1y
     DrawImage gCrowd1,(cam#+540)+crowd3x,600+crowd3y
    EndIf
    If optCrowd=>1 Then DrawImage gCrowd3,cam#+crowd2x,600+crowd2y
   EndIf
  Next
	
  ;TEXT tttttttttttttttttttttttttttttttttttttttt
  SetFont font1
  Color 255,255,255
  ;Text 10,10,"Type: "+lightType
  ;Text 10,25,"I: "+lightI#
  ;Text 10,40,"R: "+lightR#
  ;Text 10,55,"G: "+lightG#
  ;Text 10,70,"B: "+lightB#
  ;camera state
  If camtim>0
   SetFont font1
   r=255 : g=255 : b=255
   If pControl(camfoc)=1 Then r=0 : g=0 : b=255 
   If pControl(camfoc)=2 Then r=155 : g=0 : b=155 
   Outline("Following "+pName$(camfoc),400,10,0,0,0,r,g,b)
  EndIf
  ;control state
  ;For checker=1 To 3
   ;If controltim(checker)>0
    ;SetFont font1
    ;If checker=1 Then r=0 : g=0 : b=255 
    ;If checker=2 Then r=155 : g=0 : b=155
    ;If checker=3 Then r=255 : g=100 : b=0
    ;Outline("Controlling "+pName$(controlchar(checker)),400,25,0,0,0,r,g,b)
   ;EndIf
  ;Next
  ;clock
  If paused=0 And matchstate>0
   SetFont font1
   If rMins=timelim And timelim>0 Then r=255 : g=0 : b=0 Else r=255 : g=255 : b=255
   If rSecs<10 Then Outline(rMins+" : 0"+rSecs,400,580,0,0,0,r,g,b)
   If rSecs=>10 Then Outline(rMins+" : "+rSecs,400,580,0,0,0,r,g,b)
  EndIf
  ;warnings
  If matchstate=1 And timelim>5 And rMins=timelim-5 And rSecs<10
   randy=Rnd(155,255)
   Outline("5 minutes remaining!",400,30,0,0,0,randy,randy,randy)
  EndIf
  If matchstate=1 And timelim>0 And rMins=timelim-1 And rSecs<10
   randy=Rnd(155,255)
   Outline("1 minute remaining!",400,30,0,0,0,randy,randy,randy)
  EndIf
  If matchstate=1 And blasttim>0 And rMins=blasttim-1 And rSecs<10
   Outline("1 minute until the BLAST!",400,30,0,0,0,255,Rnd(55,155),0)
  EndIf
  If matchstate=1 And gastim>0 And rMins=gastim-1 And rSecs<10
   Outline("1 minute until the GAS!",400,30,0,0,0,0,Rnd(155,255),0)
  EndIf
  ;difficulty display
  If difftim>0
   SetFont font1
   If optDifficulty=0 Then r=0 : g=255 : b=0
   If optDifficulty=1 Then r=0 : g=150 : b=0
   If optDifficulty=2 Then r=150 : g=150 : b=0
   If optDifficulty=3 Then r=255 : g=200 : b=0
   If optDifficulty=4 Then r=255 : g=100 : b=0 
   If optDifficulty=5 Then r=200 : g=0 : b=0
   Outline("CPU's are "+textDifficulty$(optDifficulty)+"...",400,10,0,0,0,r,g,b)
  EndIf
  ;disasters!
  If rMins=blasttim And blasttim>0 And matchstate=1
   Blaster(0,245,1) : Blaster(-100,195,1) : Blaster(-100,300,0) : Blaster(100,195,0) : Blaster(100,300,0)
   vCrowd#=vCrowdMax# : vTCrowd#=vCrowdMax# : blasttim=0 : warzone=1 : entScore=entScore+50 : entHard=entHard+25
   For count=1 To no_plays
     If pInside(count)=1 
       pHP(count)=0 : pHealth(count)=pHealth(count)-Rnd(50,100) : pDT(count)=Rnd(200,500)
       pDazed(count)=1 : pDazeTim(count)=Rnd(200,600)
     EndIf
   Next
  EndIf
  If warzone=1
    randy=Rnd(0,100)
    If randy=0 Then Blaster(Rnd(-220,220),Rnd(160,320),1)
    If randy=1 Then Blaster(Rnd(-700,700),Rnd(160,550),1)
  EndIf
  If rMins=gastim And gassed=0 And matchstate=1 And gastim>0
   Blaster(0,245,2) : Blaster(-100,195,2) : Blaster(-100,300,0) : Blaster(100,195,0) : Blaster(100,300,0)
   vCrowd#=vCrowdMax# : vTCrowd#=vCrowdMax# : gassed=1 : entScore=entScore+50 : entHard=entHard+25
  EndIf
  ;match statistics
  If teams=0 And matchstate=1 And matchtype=4 And no_wrestlers>2
   Outline(guysleft+" Wrestlers Remaining",400,593,0,0,0,255,255,0)
  EndIf
  If teams>0 And matchstate=1 And matchtype=4 
   Outline(guysleft1+" Vs "+guysleft2,400,593,0,0,0,255,255,0)
  EndIf 
  If teams>0 And matchstate=1 And matchtype=>2 And matchtype=<3 
   Outline(tmFallsFor(1)+" - "+tmFallsFor(2),400,593,0,0,0,255,255,0)
  EndIf
  If teams=0 And matchstate=1 And matchtype=3 And leader>0
   Outline(pName$(leader)+" is leading ("+tmFallsFor(leader)+")",400,593,0,0,0,255,255,0)
   ;DrawImage gHeads,400,560,charHead1(pChar(leader))-1
  EndIf 
  If matchstate=1 And matchtype=5 And leader>0
   If teams=0 Then Outline(pName$(leader)+" is leading",400,593,0,0,0,255,255,0) ;: DrawImage gHeads,400,560,charHead1(pChar(leader))-1
   If teams>0 Then Outline(pName$(leader)+"'s team is leading",400,593,0,0,0,255,255,0) ;: DrawImage gHeads,400,560,charHead1(pChar(leader))-1
  EndIf 
  ;championships
  If matchstate<>1
   If champLine=1
    SetFont font2
    If matchstate=0 Then DrawImage gBigBelt1,220,500 : Outline("World Championship on the line!",400,500,0,0,0,255,Rnd(130,230),0)
    If matchstate=2 And winner>0 And wintype<>3 
     DrawImage gBigBelt1,270,325
     If fedChampWorld(fed)<>oldWorldChamp
      Outline(charName$(fedChampWorld(fed))+" is the NEW World Champion!!!",400,340,0,0,0,255,Rnd(130,230),0) 
     Else 
      Outline(charName$(fedChampWorld(fed))+" is STILL the World Champion!",400,340,0,0,0,255,Rnd(130,230),0)
     EndIf
    EndIf
   EndIf
   If champLine=2
    SetFont font2
    If matchstate=0 Then DrawImage gBigBelt2,220,500 : Outline("Inter Championship on the line!",400,500,0,0,0,255,Rnd(130,230),0)
    If matchstate=2 And winner>0 And wintype<>3 
     DrawImage gBigBelt2,270,325
     If fedChampInter(fed)<>oldInterChamp
      Outline(charName$(fedChampInter(fed))+" is the NEW Inter Champion!!!",400,340,0,0,0,255,Rnd(130,230),0)
     Else
      Outline(charName$(fedChampInter(fed))+" is STILL the Inter Champion!",400,340,0,0,0,255,Rnd(130,230),0)
     EndIf
    EndIf
   EndIf
   If champLine=3
    SetFont font2
    If matchstate=0 Then DrawImage gBigBelt3,220,500 : Outline("Tag Championships on the line!",400,500,0,0,0,255,Rnd(130,230),0)
    If matchstate=2 And winner>0 And wintype<>3
     DrawImage gBigBelt3,270,325
     If charName$(fedChampTag1(fed))=charName$(fedChampTag2(fed))
      Outline(charName$(fedChampTag1(fed))+" holds the Tag Championships!!!",400,340,0,0,0,255,Rnd(130,230),0)
     Else
      Outline(charName$(fedChampTag1(fed))+" and "+charName$(fedChampTag2(fed))+" are the Tag Champions!",400,340,0,0,0,255,Rnd(130,230),0)
     EndIf
    EndIf
   EndIf
   If champLine=4
    SetFont font2
    If matchstate=0 Then Outline(fedName$(fed)+" on the line!!!",400,500,0,0,0,255,Rnd(130,230),0)
    If matchstate=2 And winner>0 And wintype<>3 
     If fedBooker(fed)<>oldBooker
      Outline(charName$(fedBooker(fed))+" is the NEW owner of "+fedShort$(fed)+"!!!",400,340,0,0,0,255,Rnd(130,230),0) 
     Else 
      Outline(charName$(fedBooker(fed))+" is STILL the owner of "+fedShort$(fed)+"!!!",400,340,0,0,0,255,Rnd(130,230),0)
     EndIf
    EndIf
   EndIf
   If champLine=5
    SetFont font2
    If matchstate=0 Then Outline("Careers on the line!!!",400,500,0,0,0,255,Rnd(130,230),0)
    If matchstate=2 And loser>0 Then Outline(pName$(loser)+"'s career is OVER!!!",400,340,0,0,0,255,Rnd(130,230),0) 
   EndIf
   If champLine=6
    SetFont font2
    If matchstate=0 Then Outline("$100'000 on the line!!!",400,500,0,0,0,255,Rnd(130,230),0)
    If matchstate=2 And winner>0 Then Outline(pName$(winner)+" has won $100'000!!!",400,340,0,0,0,255,Rnd(130,230),0) 
   EndIf
   If champLine=7
    SetFont font2
    If matchstate=0 Then Outline("$1'000'000 on the line!!!",400,500,0,0,0,255,Rnd(130,230),0)
    If matchstate=2 And winner>0 Then Outline(pName$(winner)+" has won $1'000'000!!!",400,340,0,0,0,255,Rnd(130,230),0) 
   EndIf
  EndIf
  ;match state
  If matchstate=2
   SetFont font3
   If matchtype>0 Then Outline("MATCH OVER!",400,300,0,0,0,255,0,0)
   If matchtype=0 Then Outline("SEGMENT OVER!",400,300,0,0,0,255,0,0)
   SetFont font1
   Color 255,255,255
   If matchtype>0
    If winner>0 
     If teams=0 Then Outline(pName$(winner)+" won this contest!",400,320,0,0,0,255,255,255)
     If teams>0 Then Outline(pName$(winner)+"'s team won this contest!",400,320,0,0,0,255,255,255)
    Else 
     Outline("Nobody won this contest...",400,320,0,0,0,255,255,255)
    EndIf
   Else
    Outline("You are free to leave (Press ESC/ENTER)...",400,320,0,0,0,255,255,255)
   EndIf
   DrawImage gStar(entRating),400,270
  EndIf
  ;entertainment
  If optEntertain=>1 And promo<>101 And promo<>102
   DrawImage gStar(entRating),100,30
   SetFont font3
   Outline(entForecast,100,50,0,0,0,255,210,0)
  EndIf
  If optEntertain=2 And promo<>101 And promo<>102
   SetFont font1
   ;r=entExpect+20
   ;If r>255 Then r=255
   Outline("POTENTIAL: "+entExpect,100,80,0,0,0,180,180,185)
   If entClose=1 Then r=0 : g=Rnd(150,250) : b=0 Else r=0 : g=110 : b=0
   Outline("CLOSE",100,105,0,0,0,r,g,b)
   If entChemistry=1 Then r=200 : g=Rnd(50,150) : b=200 Else r=100 : g=50 : b=100
   Outline("CHEMISTRY",100,125,0,0,0,r,g,b)
   If entFeud=1 Then r=255 : g=Rnd(90,190) : b=0 Else r=150 : g=100 : b=0
   Outline("FEUD",100,145,0,0,0,r,g,b)
   If entHardCast>100 Then r=Rnd(150,240) Else r=180
   Outline("HARDCORE: "+entHardCast+"%",100,170,0,0,0,r,0,0)
   ;further diagnostics
   If KeyDown(41)
    Outline("Orig: "+entScore+" | Hype: "+entHype,700,50,0,0,0,200,200,210)
    Outline("Bored: "+entBored+" | Boretim: "+boretim,700,70,0,0,0,200,100,200)
    Outline("Crowd Vol: "+vCrowd#,700,90,0,0,0,0,200,0)
    Outline("Crowd Ptch: "+pCrowd#,700,110,0,0,0,0,220,0)
   EndIf
  EndIf
  ;paused?
  If paused=1
    SetFont font3
    Outline("PAUSED",400,300,0,0,0,200,0,200)
    SetFont font1
    Outline("Press P to resume play",400,320,0,0,0,255,255,255)
    Outline("Press F1 to view match rules",400,335,0,0,0,210,210,210)
    Outline("Press F2 to view arena controls",400,350,0,0,0,180,180,180)
  EndIf
  If KeyDown(59) Then ShowRules()
  If KeyDown(60) Then ShowControls()
  If viewing=1 Then DrawImage gTape,70,570
	
  Flip	

  ;video footage
  If optVideo>0
   randy=Rnd(0,300)
   If randy=0
    CopyRect Rand(600),Rand(400),200,200,0,0,FrontBuffer(),ImageBuffer(gVideo(3))
   EndIf
   If randy=1 Then filmfoc=Rnd(1,no_plays)

   CopyRect pX#(filmfoc)-75,pY#(filmfoc)-60,200,200,0,0,FrontBuffer(),ImageBuffer(gVideo(0))
  EndIf

  Screenshot()

 Wend
 ;restore lighting
 lightI#=0 : lightR#=0 : lightG#=0 : lightB#=0
 Light()
 Cls
  TileImage gFedTile
  DrawImage gFedLogo2,400,120
  SetFont font3
  Outline("Cleaning up arena...",400,300,150,0,0,200,200,200)
 Flip
 ;free everything
 FreeTimer(timer)
 For count=1 To no_plays
  FreeImage pHead(count)
  FreeImage pBody(count)
  FreeImage pLegs(count)
  FreeImage pHeadFlip(count)
  FreeImage pBodyFlip(count)
  FreeImage pLegsFlip(count)
  If ChannelPlaying(chTheme(count)) Then StopChannel chTheme(count)
  If interWeek=week And interMonth=month
   If charManager(pChar(count))=fedBooker(charFed(pChar(count))) Then charManager(pChar(count))=0
  EndIf
 Next
 For count=1 To no_items
  FreeImage i(count)
  If ChannelPlaying(chFire(count)) Then StopChannel chFire(count)
 Next
 For count=1 To no_weaps
  FreeImage weap(count)
 Next
 ;reset weapon options
 optCage=0 : blasttim=0 : gastim=0
 no_items=4 : no_weaps=4
 optItemLoc=1 : optItems=no_itemOpts
 optWeapLoc=1 : optWeaps=no_weapOpts
 ;remove temporray productions
 If promo=101
  For count=1 To 19
   fedProd(fed,count)=0
  Next
 EndIf
 ;SCREEN LOGIC
 screen=19
 If viewing=1 Then screen=38
 If promo=102 And gamestate=1 Then gamestate=2 : screen=17 
 If gamestate=0 Then onair=1 : gamestate=1 : SaveFeds() : screen=1 : match=1 : GetMatch()
 ;restore theme song
 If screen<>3
  StopChannel chCrowd
  LoopSound sSong
  chSong=PlaySound(sSong)
  ChannelPitch chSong,32000
 EndIf
End Function

;fffffffff FUNCTIONS ffffffffffffffffffffffffff
;SMASHING
Function Smash(cyc)
;items
For v=1 To no_items
 If wX#(cyc)>iX#(v)-iRange(iType(v)) And wX#(cyc)<iX#(v)+iRange(iType(v)) And pY#(cyc)>iY#(v)-(iTop(iType(v))+5) And pY#(cyc)<iY#(v)+10 And iCarrier(v)=0
	PlaySound iSound(iType(v))
	randy=Rnd(0,2) 
	If randy=0 Then PlaySound sPain(2)
	iX#(v)=iX#(v)+Rnd(-15,15) : iY#(v)=iY#(v)+Rnd(-5,5)
	iDir(v)=Rnd(0,1)
	If iState(v)=0 Then iState(v)=1
	randy=Rnd(0,3)
    If pHP(cyc)>0 Then pHP(cyc)=pHP(cyc)-(iDamage(iType(v))/2)
    pHealth(cyc)=pHealth(cyc)-iDamage(iType(v))
    If pAnim(cyc)<>22 Then pDT(cyc)=pDT(cyc)+100
    Blade(cyc,50) : entScore=entScore+(iDamage(iType(v))*2)
    entHard=entHard+iDamage(iType(v))
    If iState(v)=2 
      PlaySound sBurn : PlaySound sPain(3)
      For injurer=1 To 5
		Injure(cyc)
	  Next
      pHealth(cyc)=pHealth(cyc)-iDamage(iType(v))
      BleedGore(cyc,Rnd(100,1500),pY#(cyc))
      If pAnim(cyc)<>22 Then pDT(cyc)=pDT(cyc)+100
      Pop(cyc,5,Float(attPop(cyc))/100) : Blade(cyc,50)
      randy=Rnd(0,2) ;holy shit!
      If randy=0 Then Pop(cyc,9,Rnd(0.1,1))
      entScore=entScore+(iDamage(iType(v))*2)
      entHard=entHard+iDamage(iType(v))
    EndIf
    BleedGore(cyc,Rnd(100,1500),pY#(cyc))
    If iType(v)=2 Then BleedGore(cyc,Rnd(600,1500),pY#(cyc))
    Injure(cyc) : Pop(cyc,Rnd(4,8),Rnd(0.1,1))
 EndIf
Next
;weapons
For v=1 To no_weaps
 If wX#(cyc)>weapX#(v)-weapWidth(weapType(v)) And wX#(cyc)<weapX#(v)+weapWidth(weapType(v)) And pY#(cyc)>weapY#(v)-(weapTop(weapType(v))+5) And pY#(cyc)<weapY#(v)+weapBottom(weapType(v)) And weapCarrier(v)=0 And weapType(v)<>12
	If weapType(v)<>7 Then PlaySound weapSound(weapType(v))
	randy=Rnd(0,2) 
	If randy=0 Then PlaySound sPain(2) 
	weapX#(v)=weapX#(v)+Rnd(-15,15) : weapY#(v)=weapY#(v)+Rnd(-5,5)
	weapDir(v)=Rnd(0,1)
    pHealth(cyc)=pHealth(cyc)-(weapDamage(weapType(v))/2)
    If pAnim(cyc)<>22 Then pDT(cyc)=pDT(cyc)+50
    Pop(cyc,Rnd(4,8),Rnd(0.1,1)) : Blade(cyc,50)
    If weapType(v)=1 Or weapType(v)=8 
      BleedGore(cyc,Rnd(100,1000),pY#(cyc)) 
    Else 
	  BleedGore(cyc,Rnd(50,150),pY#(cyc))
	EndIf 
	entScore=entScore+(weapDamage(weapType(v))*2)
	entHard=entHard+weapDamage(weapType(v))
	If weapType(v)<>2 And weapType(v)<>3 And weapType(v)<>10 Then Injure(cyc)
	If weapType(v)=7 ;explosion
	  BleedGore(cyc,1500,pY#(cyc)) : BleedGore(cyc,1500,pY#(cyc))
	  PlaySound sPain(3) : Exploder(v) : Blade(cyc,50)
	  For injurer=1 To 10
		Injure(cyc)
	  Next
	  If weapX#(v)=<0 Then weapX#(v)=Rnd(-800,315) : weapY#(v)=Rnd(200,540)
	  If weapX#(v)>0 Then weapX#(v)=Rnd(315,800) : weapY#(v)=Rnd(200,540)
	  pDT(cyc)=pDT(cyc)+200 : Pop(cyc,5,Float(attPop(cyc))/100)
	  randy=Rnd(0,2) ;holy shit!
      If randy=0 Then Pop(cyc,9,Rnd(0.1,1))
	EndIf
 EndIf
Next
;CAGE!
;cage back
If wX#(cyc)>-200 And wX#(cyc)<200 And pY#(cyc)<175 And optCage=1
 PlaySound sTrash : PlaySound sPain(Rnd(1,3))
 cageBackX=Rnd(-4,6) : cageBackY=Rnd(110,120)
 pHealth(cyc)=pHealth(cyc)-3 : pDT(cyc)=pDT(cyc)+50 : Pop(cyc,Rnd(4,8),Rnd(0.1,1))
 Blade(cyc,50) : BleedGore(cyc,Rnd(200,1000),pY#(cyc)) : Injure(cyc)
 entScore=entScore+5 : entHard=entHard+5
EndIf
;cage left
If wX#(cyc)>-250 And wX#(cyc)<-185 And pY#(cyc)>170 And pY#(cyc)<310 And optCage=1
 PlaySound sTrash : PlaySound sPain(Rnd(1,3))
 cageSidesX=Rnd(1,6) : cageSidesY=Rnd(203,213)
 pHealth(cyc)=pHealth(cyc)-3 : pDT(cyc)=pDT(cyc)+50 : Pop(cyc,Rnd(4,8),Rnd(0.1,1))
 Blade(cyc,50) : BleedGore(cyc,Rnd(200,1000),pY#(cyc)) : Injure(cyc)
 entScore=entScore+5 : entHard=entHard+5
EndIf
;cage right
If wX#(cyc)>185 And wX#(cyc)<250 And pY#(cyc)>170 And pY#(cyc)<310 And optCage=1
 PlaySound sTrash : PlaySound sPain(Rnd(1,3))
 cageSidesX=Rnd(-4,1) : cageSidesY=Rnd(203,213)
 pHealth(cyc)=pHealth(cyc)-3 : pDT(cyc)=pDT(cyc)+50 : Pop(cyc,Rnd(4,8),Rnd(0.1,1))
 Blade(cyc,50) : BleedGore(cyc,Rnd(200,1000),pY#(cyc)) : Injure(cyc)
 entScore=entScore+5 : entHard=entHard+5
EndIf
;cage front
If wX#(cyc)>-200 And wX#(cyc)<200 And pY#(cyc)>308 And pY#(cyc)<400 And optCage=1
 PlaySound sTrash : PlaySound sPain(Rnd(1,3))
 cageFrontX=Rnd(-5,5) : cageFrontY=Rnd(203,213)
 pHealth(cyc)=pHealth(cyc)-3 : pDT(cyc)=pDT(cyc)+50 : Pop(cyc,Rnd(4,8),Rnd(0.1,1))
 Blade(cyc,50) : BleedGore(cyc,Rnd(200,1000),pY#(cyc)) : Injure(cyc)
 entScore=entScore+5 : entHard=entHard+5
EndIf
;focus set
If wX#(cyc)>-200 And wX#(cyc)<200 And pY#(cyc)<175 And optFocus=1
 PlaySound sTrash : PlaySound sPain(Rnd(1,3))
 setX=Rnd(-2,8) : cageBackY=Rnd(116,126)
 pHealth(cyc)=pHealth(cyc)-3 : pDT(cyc)=pDT(cyc)+50 : Pop(cyc,Rnd(4,8),Rnd(0.1,1))
 Blade(cyc,100) : BleedGore(cyc,Rnd(200,1000),pY#(cyc)) : Injure(cyc)
 entScore=entScore+5 : entHard=entHard+5
EndIf
End Function

;SMASHING FROM !MOVES!
Function MoveSmash(cyc,y)
For v=1 To no_items
 If wX#(cyc)>iX#(v)-(iRange(iType(v))+10) And wX#(cyc)<iX#(v)+(iRange(iType(v))+10) And y>iY#(v)-(iTop(iType(v))+5) And y<iY#(v)+10 And iCarrier(v)=0
	PlaySound iSound(iType(v))
	randy=Rnd(0,2) 
	If randy=0 Then PlaySound sPain(2)
	iX#(v)=iX#(v)+Rnd(-15,15) : iY#(v)=iY#(v)+Rnd(-5,5)
	iDir(v)=Rnd(0,1)
	If iState(v)=0 Then iState(v)=1
	randy=Rnd(0,3)
    If pHP(cyc)>0 Then pHP(cyc)=pHP(cyc)-(iDamage(iType(v))/2)
    pHealth(cyc)=pHealth(cyc)-iDamage(iType(v))
    pDT(cyc)=pDT(cyc)+100 : Blade(cyc,50)
    entScore=entScore+(iDamage(iType(v))*2)
    entHard=entHard+iDamage(iType(v))
    If iState(v)=2 
      PlaySound sBurn : PlaySound sPain(3)
      For injurer=1 To 5
		Injure(cyc)
	  Next	
      pHealth(cyc)=pHealth(cyc)-iDamage(iType(v))
      BleedGore(cyc,Rnd(100,1500),y) 
      pDT(cyc)=pDT(cyc)+100 : Pop(cyc,5,Float(attPop(cyc))/100) : Blade(cyc,50)
      randy=Rnd(0,2) ;holy shit!
      If randy=0 Then Pop(cyc,9,Rnd(0.1,1))
      entScore=entScore+(iDamage(iType(v))*2)
      entHard=entHard+iDamage(iType(v))
    EndIf
    BleedGore(cyc,Rnd(100,1500),y)
    If iType(v)=2 Then BleedGore(cyc,Rnd(600,1500),y)
    Injure(cyc) : Pop(cyc,Rnd(4,8),Rnd(0.1,1))
 EndIf
Next
For v=1 To no_weaps
 If wX#(cyc)>weapX#(v)-weapWidth(weapType(v)) And wX#(cyc)<weapX#(v)+weapWidth(weapType(v)) And y>weapY#(v)-(weapTop(weapType(v))+5) And y<weapY#(v)+weapBottom(weapType(v)) And weapCarrier(v)=0 And weapType(v)<>12
	If weapType(v)<>7 Then PlaySound weapSound(weapType(v))
	randy=Rnd(0,2) 
	If randy=0 Then PlaySound sPain(2)
	weapX#(v)=weapX#(v)+Rnd(-15,15) : weapY#(v)=weapY#(v)+Rnd(-5,5)
	weapDir(v)=Rnd(0,1)
    pHealth(cyc)=pHealth(cyc)-(weapDamage(weapType(v))/2)
    pDT(cyc)=pDT(cyc)+50 : Pop(cyc,Rnd(4,8),Rnd(0.1,1)) : Blade(cyc,50)
    If weapType(v)=1 Or weapType(v)=8
      BleedGore(cyc,Rnd(100,600),y) 
    Else 
	  BleedGore(cyc,Rnd(50,150),y)
	EndIf
	entScore=entScore+(weapDamage(weapType(v))*2)
	entHard=entHard+weapDamage(weapType(v))
	If weapType(v)<>2 And weapType(v)<>3 And weapType(v)<>10 Then Injure(cyc)
	If weapType(v)=7 ;explosion
	  BleedGore(cyc,1500,y) : BleedGore(cyc,1500,y)
	  PlaySound sPain(3) : Exploder(v)
	  For injurer=1 To 10
		Injure(cyc)
	  Next	  
	  If weapX#(v)=<0 Then weapX#(v)=Rnd(-800,315) : weapY#(v)=Rnd(200,540)
	  If weapX#(v)>0 Then weapX#(v)=Rnd(315,800) : weapY#(v)=Rnd(200,540)
	  pDT(cyc)=pDT(cyc)+200 : Pop(cyc,5,Float(attPop(cyc))/100) : Blade(cyc,50)
	  randy=Rnd(0,2) ;holy shit!
      If randy=0 Then Pop(cyc,9,Rnd(0.1,1))
	EndIf
 EndIf
Next
;CAGE!
;cage back
If wX#(cyc)>-200 And wX#(cyc)<200 And y<175 And optCage=1
 PlaySound sTrash : PlaySound sPain(Rnd(1,3))
 cageBackX=Rnd(-4,6) : cageBackY=Rnd(110,120)
 pHealth(cyc)=pHealth(cyc)-3 : pDT(cyc)=pDT(cyc)+50 : Pop(cyc,Rnd(4,8),Rnd(0.1,1))
 Blade(cyc,50) : BleedGore(cyc,Rnd(200,1000),y) : Injure(cyc)
 entScore=entScore+5 : entHard=entHard+5
EndIf
;cage left
If wX#(cyc)>-250 And wX#(cyc)<-185 And y>170 And y<310 And optCage=1
 PlaySound sTrash : PlaySound sPain(Rnd(1,3))
 cageSidesX=Rnd(1,6) : cageSidesY=Rnd(203,213)
 pHealth(cyc)=pHealth(cyc)-3 : pDT(cyc)=pDT(cyc)+50 : Pop(cyc,Rnd(4,8),Rnd(0.1,1))
 Blade(cyc,50) : BleedGore(cyc,Rnd(200,1000),y) : Injure(cyc)
 entScore=entScore+5 : entHard=entHard+5
EndIf
;cage right
If wX#(cyc)>185 And wX#(cyc)<250 And y>170 And y<310 And optCage=1
 PlaySound sTrash : PlaySound sPain(Rnd(1,3))
 cageSidesX=Rnd(-4,1) : cageSidesY=Rnd(203,213)
 pHealth(cyc)=pHealth(cyc)-3 : pDT(cyc)=pDT(cyc)+50 : Pop(cyc,Rnd(4,8),Rnd(0.1,1))
 Blade(cyc,50) : BleedGore(cyc,Rnd(200,1000),y) : Injure(cyc)
 entScore=entScore+5 : entHard=entHard+5
EndIf
;cage front
If wX#(cyc)>-200 And wX#(cyc)<200 And y>308 And y<400 And optCage=1
 PlaySound sTrash : PlaySound sPain(Rnd(1,3))
 cageFrontX=Rnd(-5,5) : cageFrontY=Rnd(203,213)
 pHealth(cyc)=pHealth(cyc)-3 : pDT(cyc)=pDT(cyc)+50 : Pop(cyc,Rnd(4,8),Rnd(0.1,1))
 Blade(cyc,50) : BleedGore(cyc,Rnd(200,1000),y) : Injure(cyc)
 entScore=entScore+5 : entHard=entHard+5
EndIf
;focus set
If wX#(cyc)>-200 And wX#(cyc)<200 And y<175 And optFocus=1
 PlaySound sTrash : PlaySound sPain(Rnd(1,3))
 setX=Rnd(-2,8) : cageBackY=Rnd(116,126)
 pHealth(cyc)=pHealth(cyc)-3 : pDT(cyc)=pDT(cyc)+50 : Pop(cyc,Rnd(4,8),Rnd(0.1,1))
 Blade(cyc,100) : BleedGore(cyc,Rnd(200,1000),pY#(cyc)) : Injure(cyc)
 entScore=entScore+5 : entHard=entHard+5
EndIf
;crush another guy!
For v=1 To no_plays
 ;lying
 If wX#(cyc)>wX#(v)-35 And wX#(cyc)<wX#(v)+35 And y>pY#(v)-10 And y<pY#(v)+10 And cyc<>v And pDown(v)=1 And pAnim(v)=>22 And pAnim(v)=<25
	PlaySound sPain(3) : PlaySound sHit(3)
	pAnimTim(v)=0 : pAnim(v)=22 : pReady(v)=0
	pHealth(v)=pHealth(v)-2 : Smash(v) : Injure(v)
	pDT(cyc)=pDT(cyc)+50 : Pop(v,Rnd(2,8),Rnd(0.1,1))
	entScore=entScore+5
 EndIf
 ;standing
 If wX#(cyc)>wX#(v)-25 And wX#(cyc)<wX#(v)+25 And y>pY#(v)-4 And y<pY#(v)+4 And cyc<>v And pDown(v)=0 And pAnim(v)<99
	PlaySound sPain(3) : PlaySound sHit(3)
	pAnimTim(v)=0 : pAnim(v)=21 : pReady(v)=0
	pHP(v)=0: pHealth(v)=pHealth(v)-1 : Smash(v) : Injure(v)
	pDT(cyc)=pDT(cyc)+50 : Pop(v,Rnd(2,8),Rnd(0.1,1))
	entScore=entScore+5
 EndIf
Next
End Function

;INJURY CHECK
Function Injure(cyc)
    randy=Rnd(0,(attTough(cyc)*2)+3)
    If randy=0
      entScore=entScore+attTough(cyc) : entHard=entHard+5
      If pInjured(cyc)=1 Then pInjured(cyc)=2
      If pInjured(cyc)=0 Then pInjured(cyc)=1
      randy=Rnd(0,5)
      If randy=0 And pJob(cyc)<>1 Then pInjured(cyc)=2
      pHP(cyc)=0 : pHealth(cyc)=pHealth(cyc)-50 : PlaySound sPain(4) : Pop(cyc,Rnd(4,9),Float(attPop(cyc))/100)
    EndIf
End Function

;BLOOD GORE
Function BleedGore(cyc,amount,y)
 If fedProd(fed,5)=prodTime(5)
    goreSlot=goreSlot+1
    If goreSlot>no_spurts Then goreSlot=1
    goreState(goreSlot)=1 : goreTim(goreSlot)=amount
    goreX#(goreSlot)=Rnd(wX#(cyc)-30,wX#(cyc)+30) 
	goreY#(goreSlot)=Rnd(y-10,y+10)
 EndIf
End Function

;BLOOD SPURT
Function BleedSpurt(cyc)
 If fedProd(fed,5)=prodTime(5)
    bloodSlot=bloodSlot+1
    If bloodSlot>no_spurts Then bloodSlot=1
    bloodState(bloodSlot)=1 : bloodTim(bloodSlot)=20
    bloodX#(bloodSlot)=Rnd(wX#(cyc)-10,wX#(cyc)+10) 
    bloodY#(bloodSlot)=Rnd(pY#(cyc)-8,pY#(cyc)+3)
    bloodZ(bloodSlot)=pZ(cyc)+1
    BleedGore(cyc,Rnd(50,150),pY#(cyc))
 EndIf
End Function

;BLADING
Function Blade(cyc,chance)
 ;chance=chance+(attEnd(cyc)/5)
 randy=Rnd(0,chance)
 If randy=0 And fedProd(fed,5)=prodTime(5) And pBloody(cyc)=0
  entHard=entHard+5
  pBloody(cyc)=1 : BleedGore(cyc,Rnd(50,150),pY#(cyc)) : entScore=entScore+35
  PlaySound sBleed : Pop(cyc,Rnd(4,9),1) : pDazed(cyc)=1 : pDazeTim(cyc)=Rnd(200,500)
 EndIf
End Function

;Explosion
Function Exploder(cyc)
    PlaySound sExplode
    exSlot=exSlot+1
    If exSlot>no_explodes Then exSlot=1
    exState(exSlot)=1 : exTim(exSlot)=70
    exX#(exSlot)=weapX#(cyc) 
    exY#(exSlot)=weapY#(cyc)
    exZ(exSlot)=weapY#(cyc)-10
End Function
;BLASTER
Function Blaster(x,y,sound)
    If sound=1 Then PlaySound sExplode
    If sound=2 Then PlaySound sBurn
    exSlot=exSlot+1
    If exSlot>no_explodes Then exSlot=1
    exState(exSlot)=1 : exTim(exSlot)=70
    exX#(exSlot)=x
    exY#(exSlot)=y
    exZ(exSlot)=exY#(exSlot)
End Function

;DROP
Function Drop(cyc)
 If pCarrying(cyc)>0
  PlaySound sShuffle
  iY#(pCarrying(cyc))=pY#(cyc)+(iTop(iType(pCarrying(cyc)))+1)
  iCarrier(pCarrying(cyc))=0 : pCarrying(cyc)=0
  pStandFrame(cyc)=Stance(pStandStyle(cyc)) : pRunFrame(cyc)=Stance(pRunStyle(cyc))
  pSpeed#(cyc)=pDefSpeed#(cyc)
 EndIf
 If pHolding(cyc)>0
  PlaySound sShuffle
  If weapType(pHolding(cyc))=8 Then PlaySound weapSound(weapType(pHolding(cyc)))
  weapY#(pHolding(cyc))=pY#(cyc)+5
  weapCarrier(pHolding(cyc))=0 : pHolding(cyc)=0
  pStandFrame(cyc)=Stance(pStandStyle(cyc)) : pRunFrame(cyc)=Stance(pRunStyle(cyc))
 EndIf
End Function 

;POP SOUND!
Function Pop(cyc,sound,vol#)
 If cyc>0
  If sound=2 Or sound=3 Then sound=2+pHeel(cyc)
  If pHeel(cyc)=1 And sound=7 Then sound=3
 EndIf
 If vol#>vCrowd# Then vol#=vCrowd#
 If vol#<vCrowdMin# Then vol#=vCrowdMin# 
 If vol#>vCrowdMax# Then vol#=vCrowdMax# 
 SoundVolume sCrowd(sound),vol#
 ;SoundPitch sCrowd(sound),pCrowd# 
 If playing=1 And optCrowd>0 Then PlaySound sCrowd(sound)
End Function

;////////// LOCATION CHECKING //////////////////
Function CheckLocation(cyc)
     ;check inside
     If wX#(cyc)=>-200 And wX#(cyc)=<200 And pY#(cyc)=>170 And pY#(cyc)=<310 Then pInside(cyc)=1
	 ;find location locks lllllllllllllllllllll
	 If pInside(cyc)=1
	  lLeft(cyc)=-200 : lRight(cyc)=200
	  lTop(cyc)=170 : lBot(cyc)=310
	 EndIf
	 If pInside(cyc)=0
	  ;front of ring
	  If pY#(cyc)=>415
	   lLeft(cyc)=-800 : lRight(cyc)=800
	   lTop(cyc)=415 : lBot(cyc)=555
	  EndIf
	  ;left of ring
	  If pY#(cyc)<415 And wX#(cyc)<-315
	   lLeft(cyc)=-800 : lRight(cyc)=-315
	   lBot(cyc)=555
	   lTop(cyc)=138
	  EndIf
	  ;right of ring
	  If pY#(cyc)<415 And wX#(cyc)>315
       lLeft(cyc)=315 : lRight(cyc)=800
	   lBot(cyc)=555
	   lTop(cyc)=138 
	  EndIf
	  ;address awkward landings
	  If pAnim(cyc)=352 Or pAnim(cyc)=356
	   If wX#(cyc)>-315 And wX#(cyc)<-215 And pY#(cyc)<410
	    wX#(cyc)=-315 : lLeft(cyc)=-800 : lRight(cyc)=-315
	    If optCage=1 Then wX#(cyc)=-200 : lLeft(cyc)=-200 : lRight(cyc)=200
	   EndIf
	   If wX#(cyc)>215 And wX#(cyc)<315 And pY#(cyc)<410
	    wX#(cyc)=315 : lLeft(cyc)=315 : lRight(cyc)=800
	    If optCage=1 Then wX#(cyc)=200 : lLeft(cyc)=-200 : lRight(cyc)=200
	   EndIf
	  EndIf
	 EndIf
	 ;enforce location locks
	 If wX#(cyc)<lLeft(cyc) Then wX#(cyc)=lLeft(cyc)
	 If wX#(cyc)>lRight(cyc) Then wX#(cyc)=lRight(cyc)
	 If pAnim(cyc)<99
	  If pY#(cyc)<lTop(cyc) Then pY#(cyc)=lTop(cyc)
	  If pY#(cyc)>lBot(cyc) Then pY#(cyc)=lBot(cyc)
	 EndIf
	 ;enforce location locks for OLD POSITION
	 If pOldX#(cyc)<lLeft(cyc) Then pOldX#(cyc)=lLeft(cyc)
	 If pOldX#(cyc)>lRight(cyc) Then pOldX#(cyc)=lRight(cyc)
	 If pAnim(cyc)<99
	  If pOldY#(cyc)<lTop(cyc) Then pOldY#(cyc)=lTop(cyc)
	  If pOldY#(cyc)>lBot(cyc) Then pOldY#(cyc)=lBot(cyc)
	 EndIf
	 ;enforce location locks for SUBMISSION SLIDING
	 If pInitX#(cyc)<lLeft(cyc) Then pInitX#(cyc)=lLeft(cyc)
	 If pInitX#(cyc)>lRight(cyc) Then pInitX#(cyc)=lRight(cyc)
	 If pAnim(cyc)<99
	  If pInitY#(cyc)<lTop(cyc) Then pInitY#(cyc)=lTop(cyc)
	  If pInitY#(cyc)>lBot(cyc) Then pInitY#(cyc)=lBot(cyc)
	 EndIf
	 ;OPPONENT BLOCKS ---------------------
	 If pAnim(cyc)<99 And pAnim(cyc)<>62
	  For v=1 To no_plays
	   If pOldX#(cyc)>wX#(v)-25 And pOldX#(cyc)<wX#(v)+25 And pOldY#(cyc)>pY#(v)-6 And pOldY#(cyc)<pY#(v)+6
	   Else
	    If wX#(cyc)>wX#(v)-25 And wX#(cyc)<wX#(v)+25 And pY#(cyc)>pY#(v)-6 And pY#(cyc)<pY#(v)+6 And pDown(v)=0 And cyc<>v And pAnim(v)<99
		 If pOldX#(cyc)>wX#(v)-25 And pOldX#(cyc)<wX#(v)+25 Then pY#(cyc)=pOldY#(cyc)
		 If pOldY#(cyc)>pY#(v)-6 And pOldY#(cyc)<pY#(v)+6 Then wX#(cyc)=pOldX#(cyc)
 	    EndIf
       EndIf
	  Next
	  ;ITEM BLOCKS
	  ;apply old state
	  For v=1 To no_items
	   If pOldX#(cyc)>iX#(v)-iWidth(iType(v)) And pOldX#(cyc)<iX#(v)+iWidth(iType(v)) And pOldY#(cyc)>iY#(v)-iTop(iType(v)) And pOldY#(cyc)<iY#(v)+iBottom(iType(v))
	   Else
	    If wX#(cyc)>iX#(v)-iWidth(iType(v)) And wX#(cyc)<iX#(v)+iWidth(iType(v)) And pY#(cyc)>iY#(v)-iTop(iType(v)) And pY#(cyc)<iY#(v)+iBottom(iType(v)) And iState(v)=0 And iCarrier(v)=0; And pDown(cyc)=0
		 If pOldX#(cyc)>iX#(v)-iWidth(iType(v)) And pOldX#(cyc)<iX#(v)+iWidth(iType(v)) Then pY#(cyc)=pOldY#(cyc)
 	     If pOldY#(cyc)>iY#(v)-iTop(iType(v)) And pOldY#(cyc)<iY#(v)+iBottom(iType(v)) Then wX#(cyc)=pOldX#(cyc)
 	    EndIf
       EndIf
	  Next
	  ;entrance way
	  If pOldX#(cyc)>-757 And pOldX#(cyc)<-570 And pOldY#(cyc)>100 And pOldY#(cyc)<200
	  Else
	   If wX#(cyc)>-757 And wX#(cyc)<-570 And pY#(cyc)>100 And pY#(cyc)<200 ;And pDown(v)=0
	    If pOldX#(cyc)>-757 And pOldX#(cyc)<-570 Then pY#(cyc)=pOldY#(cyc)
	    If pOldY#(cyc)>100 And pOldY#(cyc)<200 Then wX#(cyc)=pOldX#(cyc)
 	   EndIf
      EndIf
     EndIf
     ;///////// translations /////////////////	
	 pX#(cyc)=cam#+wX#(cyc)
	 If pAnim(cyc)<99 Then pZ(cyc)=pY#(cyc)
	 ;path finding
	 If cLeft(cyc)=1 Or cRight(cyc)=1 Or cUp(cyc)=1 Or cDown(cyc)=1
	  If wX#(cyc)=pOldX#(cyc) And pY#(cyc)=pOldY#(cyc) And pAnim(cyc)=1 Then pNowhere(cyc)=pNowhere(cyc)+2
	 EndIf
End Function

;MATCH IS WON!
Function WinMatch(cyc)
 winner=cyc : matchstate=2 
 interResult=charFed(pChar(winner))
 If pInside(winner)=0 Then entHard=entHard+10
 If champLine>0 Then entScore=entScore+attPop(winner)
 If champLine=5 Then entScore=entScore+attPop(loser) ;retirement bonus
 If champLine=6 Then fedMoney(fed)=fedMoney(fed)-100000 : PlaySound sBank ;money bonus
 If champLine=7 Then entScore=entScore+attPop(winner) : fedMoney(fed)=fedMoney(fed)-1000000 : PlaySound sBank ;BIG money bonus
 If optLight=2 Then lightOn=1 : lightType=charLight(pChar(cyc))
 If fedProd(fed,8)=prodTime(8)
  LoopSound sTheme(attTheme(cyc))
  chTheme(cyc)=PlaySound(sTheme(attTheme(cyc)))
  ChannelPitch chTheme(cyc),attPitch(cyc)
 EndIf
 Pop(cyc,2,Float(attPop(cyc))/100)
 vTCrowd#=Float(attPop(cyc))/100
 If entRating=5 Then Pop(cyc,10,1)
 For checker=1 To no_plays
  pMatchState(checker)=1 : pWalkAtt(checker)=0
 Next
 ;belt changes hands?
 If wintype<>3
  If champLine=1
   fedChampWorld(fed)=pChar(winner)
   If fedChampWorld(fed)<>oldWorldChamp Or fedChampWorld(fed)<>fedTitleHistChar(fed,fedTitleHistEntries(fed)) Or fedTitleHistEntries(fed)=0
    LogNewChamp()
   EndIf
  EndIf
  If champLine=2 Then fedChampInter(fed)=pChar(winner)
  If champLine=3 
   fedChampTag1(fed)=pChar(winner)
   fedChampTag2(fed)=pChar(winner)
   For checker=1 To no_wrestlers  
    If pTeam(checker)=pTeam(winner) And checker<>winner Then fedChampTag2(fed)=pChar(checker)
   Next
  EndIf
  If champLine=4 Then fedBooker(fed)=pChar(winner)
 EndIf
 ;meaningless squash
 ;If rMins<2 Then entScore=entScore/2
End Function

;REGISTER NEW CHAMP
Function LogNewChamp()
 fedTitleHistEntries(fed)=fedTitleHistEntries(fed)+1
 ;delete back log
 If fedTitleHistEntries(fed)>100
  For checker=1 To 100
   fedTitleHistChar(fed,checker)=fedTitleHistChar(fed,checker+1)
   fedTitleHistWeek(fed,checker)=fedTitleHistWeek(fed,checker+1)
   fedTitleHistMonth(fed,checker)=fedTitleHistMonth(fed,checker+1)
   fedTitleHistYear(fed,checker)=fedTitleHistYear(fed,checker+1)
  Next
  fedTitleHistEntries(fed)=100
 EndIf
 ;enter latest
 fedTitleHistChar(fed,fedTitleHistEntries(fed))=fedChampWorld(fed)
 fedTitleHistWeek(fed,fedTitleHistEntries(fed))=week
 fedTitleHistMonth(fed,fedTitleHistEntries(fed))=month
 fedTitleHistYear(fed,fedTitleHistEntries(fed))=year
End Function

;DISQUALIFY SOMEBODY
Function DQ(cyc,v)
 If dqs=1 And pInside(cyc)=1 Then Pop(cyc,2,Float(attPop(cyc))/100) : entScore=entScore+20
 If dqs=1 And pInside(cyc)=1 And pInside(v)=1 And pWatched(cyc)=1 And pInside(pWatcher(cyc))=1 And matchstate=1
  pAnimTim(pWatcher(cyc))=26 : pAnim(pWatcher(cyc))=47 : pReady(pWatcher(cyc))=0
  pRefsMan(pWatcher(cyc))=v : pRefsV(pWatcher(cyc))=cyc : PlaySound sDQ : wintype=3
 EndIf
End Function

;CLIMBING CHECKS
Function Climbing(cyc)
      ;caged in?
      cagedin=0 : cagedout=0
      If optCage=1
       If pJob(cyc)<>2 Then cagedin=1 : cagedout=0 Else cagedin=0 : cagedout=1
       If pMatchState(cyc)=2 Then cagedin=0 : cagedout=1
       If matchstate=2 Then cagedin=0 : cagedout=0
       If cagedout=1 And pOutTim(cyc)>0 Then pOutTim(cyc)=pOutTim(cyc)-1
      EndIf
      ;check whether running for tag
      tagger=0
      If teams=2 And pControl(cyc)=0 And pWalkAtt(cyc)=>10 And pWalkAtt(cyc)=<13 Then tagger=1
	  ;climb up into ring
	  If cUp(cyc)=1 And wX#(cyc)=>-200 And wX#(cyc)=<200 And pY#(cyc)=<415 And pY#(cyc)>390 And pMatchState(cyc)<2
	   pFriction(cyc)=pFriction(cyc)+2
	  EndIf
	  If cUp(cyc)=1 And pFriction(cyc)>30 And pMatchState(cyc)<2 And pInside(cyc)=0 And cagedout=0 Then pAnimTim(cyc)=0 : pAnim(cyc)=330 : pReady(cyc)=0 : pFriction(cyc)=0
	  ;climb down out of ring
	  If cDown(cyc)=1 And wX#(cyc)=>-200 And wX#(cyc)=<200 And pY#(cyc)<320 And pY#(cyc)=>310 And tagger=0
	   pFriction(cyc)=pFriction(cyc)+2
	  EndIf
	  If cDown(cyc)=1 And pFriction(cyc)>30 And pInside(cyc)=1 And cagedin=0 And tagger=0 Then pAnimTim(cyc)=0 : pAnim(cyc)=331 : pReady(cyc)=0 : pFriction(cyc)=0
	  ;cage cheat
	  If KeyDown(29) And KeyDown(157) And wX#(cyc)=>-200 And wX#(cyc)=<200 And pY#(cyc)<320 And pY#(cyc)=>310 And optCage=1 Then pAnimTim(cyc)=0 : pAnim(cyc)=331 : pReady(cyc)=0 : pFriction(cyc)=0
	  ;climb into right side
	  If cLeft(cyc)=1 And wX#(cyc)=>300 And wX#(cyc)=<315 And pY#(cyc)<350 And pY#(cyc)>200 And pMatchState(cyc)<2
	   pFriction(cyc)=pFriction(cyc)+2
	  EndIf
	  If cLeft(cyc)=1 And pFriction(cyc)>30 And pMatchState(cyc)<2 And pInside(cyc)=0 And cagedout=0 Then pAnimTim(cyc)=0 : pAnim(cyc)=332 : pReady(cyc)=0 : pFriction(cyc)=0
	  ;climb out of right side
	  If cRight(cyc)=1 And wX#(cyc)=>200 And wX#(cyc)=<215 And pY#(cyc)<290 And pY#(cyc)=>175 And tagger=0
	   pFriction(cyc)=pFriction(cyc)+2
	  EndIf
	  If cRight(cyc)=1 And pFriction(cyc)>30 And pInside(cyc)=1 And cagedin=0 And tagger=0 Then pAnimTim(cyc)=0 : pAnim(cyc)=333 : pReady(cyc)=0 : pFriction(cyc)=0
	  ;climb into left side
	  If cRight(cyc)=1 And wX#(cyc)=>-315 And wX#(cyc)=<-300 And pY#(cyc)<350 And pY#(cyc)=>200 And pMatchState(cyc)<2
	   pFriction(cyc)=pFriction(cyc)+2
	  EndIf
	  If cRight(cyc)=1 And pFriction(cyc)>30 And pMatchState(cyc)<2 And pInside(cyc)=0 And cagedout=0 Then pAnimTim(cyc)=0 : pAnim(cyc)=334 : pReady(cyc)=0 : pFriction(cyc)=0
	  ;climb out of left side
	  If cLeft(cyc)=1 And wX#(cyc)=>-215 And wX#(cyc)=<-200 And pY#(cyc)<290 And pY#(cyc)=>175 And tagger=0
	   pFriction(cyc)=pFriction(cyc)+2
	  EndIf
	  If cLeft(cyc)=1 And pFriction(cyc)>30 And pInside(cyc)=1 And cagedin=0 And tagger=0 Then pAnimTim(cyc)=0 : pAnim(cyc)=335 : pReady(cyc)=0 : pFriction(cyc)=0
	  ;TURNBUCKLE CLIMBING
	  ;climb up the upper right turnbuckle
	  If cUp(cyc)=1 And cRight(cyc)=1
	   If wX#(cyc)=>190 And wX#(cyc)=<210 And pY#(cyc)=<170 Then pTBFriction(cyc)=pTBFriction(cyc)+2
	  EndIf
	  If pInside(cyc)=1 And pTBFriction(cyc)>20 And wX#(cyc)=>190 And wX#(cyc)=<210 Then pAnimTim(cyc)=0 : pAnim(cyc)=336 : pReady(cyc)=0 : pTBFriction(cyc)=0
	  ;climb up the upper left turnbuckle
	  If cUp(cyc)=1 And cLeft(cyc)=1
	   If wX#(cyc)=<-190 And wX#(cyc)=>-210 And pY#(cyc)=<170 Then pTBFriction(cyc)=pTBFriction(cyc)+2
	  EndIf
	  If pInside(cyc)=1 And pTBFriction(cyc)>20 And wX#(cyc)=<-190 And wX#(cyc)=>-210 Then pAnimTim(cyc)=0 : pAnim(cyc)=338 : pReady(cyc)=0 : pTBFriction(cyc)=0
	  ;climb up the lower right turnbuckle
	  If cDown(cyc)=1 And cRight(cyc)=1
	   If wX#(cyc)=>190 And wX#(cyc)=<210 And pY#(cyc)=>310 Then pTBFriction(cyc)=pTBFriction(cyc)+2
	  EndIf
	  If pInside(cyc)=1 And pTBFriction(cyc)>20 And wX#(cyc)=>190 And wX#(cyc)=<210 Then pAnimTim(cyc)=0 : pAnim(cyc)=340 : pReady(cyc)=0 : pTBFriction(cyc)=0
	  ;climb up the lower left turnbuckle
	  If cDown(cyc)=1 And cLeft(cyc)=1
	   If wX#(cyc)=<-190 And wX#(cyc)=>-210 And pY#(cyc)=>310 Then pTBFriction(cyc)=pTBFriction(cyc)+2
	  EndIf
	  If pInside(cyc)=1 And pTBFriction(cyc)>20 And wX#(cyc)=<-190 And wX#(cyc)=>-210 Then pAnimTim(cyc)=0 : pAnim(cyc)=342 : pReady(cyc)=0 : pTBFriction(cyc)=0
	  ;TAG TEAM POSITIONING
	  ;team 1 position 1
	  If wX#(cyc)=<-190 And wX#(cyc)=>-210 And pY#(cyc)=>285 And pY#(cyc)=<305 And pTeam(cyc)=1 And pInside(cyc)=1 And teams=2 And matchstate<2 And pMatchState(cyc)<2 And pJob(cyc)=0 And pAnim(cyc)=1
	   If cLeft(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+2
	   If pInside(cyc)=1 And cLeft(cyc)=1 And pFriction(cyc)>20 
	    If tmPos1(pTeam(cyc))>0 And tmLegal(pTeam(cyc))=cyc ;tag in someone else
	     HotTag(cyc,tmPos1(pTeam(cyc)))
	     pAnimTim(cyc)=0 : pAnim(cyc)=360 : pReady(cyc)=0
	     pAnimTim(tmPos1(pTeam(cyc)))=0 : pAnim(tmPos1(pTeam(cyc)))=363 : pReady(tmPos1(pTeam(cyc)))=0
	     SwapControls(cyc,tmPos1(pTeam(cyc))) : tmLegal(pTeam(cyc))=tmPos1(pTeam(cyc))
	    EndIf
	    If tmPos1(pTeam(cyc))=0 And tmLegal(pTeam(cyc))<>cyc Then pAnimTim(cyc)=0 : pAnim(cyc)=361 : pReady(cyc)=0 : tmPos1(pTeam(cyc))=cyc
	   EndIf
      EndIf
      ;team 1 position 2
	  If wX#(cyc)=<-190 And wX#(cyc)=>-210 And pY#(cyc)=>310 And pY#(cyc)=<325 And pTeam(cyc)=1 And pInside(cyc)=1 And teams=2 And matchstate<2 And pMatchState(cyc)<2 And pJob(cyc)=0 And pAnim(cyc)=1
	   If cDown(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+2
	   If pInside(cyc)=1 And cDown(cyc)=1 And pFriction(cyc)>20 
	    If tmPos2(pTeam(cyc))>0 And tmLegal(pTeam(cyc))=cyc ;tag in someone else
	     HotTag(cyc,tmPos2(pTeam(cyc)))
	     pAnimTim(cyc)=0 : pAnim(cyc)=360 : pReady(cyc)=0
	     pAnimTim(tmPos2(pTeam(cyc)))=0 : pAnim(tmPos2(pTeam(cyc)))=367 : pReady(tmPos2(pTeam(cyc)))=0
	     SwapControls(cyc,tmPos2(pTeam(cyc))) : tmLegal(pTeam(cyc))=tmPos2(pTeam(cyc))
	    EndIf
	    If tmPos2(pTeam(cyc))=0 And tmLegal(pTeam(cyc))<>cyc Then pAnimTim(cyc)=0 : pAnim(cyc)=365 : pReady(cyc)=0 : tmPos2(pTeam(cyc))=cyc
	   EndIf
      EndIf
      ;team 1 position 3
	  If wX#(cyc)=<-170 And wX#(cyc)=>-190 And pY#(cyc)=>310 And pY#(cyc)=<325 And pTeam(cyc)=1 And pInside(cyc)=1 And teams=2 And matchstate<2 And pMatchState(cyc)<2 And pJob(cyc)=0 And pAnim(cyc)=1
	   If cDown(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+2
	   If pInside(cyc)=1 And cDown(cyc)=1 And pFriction(cyc)>20 
	    If tmPos3(pTeam(cyc))>0 And tmLegal(pTeam(cyc))=cyc ;tag in someone else
	     HotTag(cyc,tmPos3(pTeam(cyc)))
	     pAnimTim(cyc)=0 : pAnim(cyc)=360 : pReady(cyc)=0
	     pAnimTim(tmPos3(pTeam(cyc)))=0 : pAnim(tmPos3(pTeam(cyc)))=371 : pReady(tmPos2(pTeam(cyc)))=0
	     SwapControls(cyc,tmPos3(pTeam(cyc))) : tmLegal(pTeam(cyc))=tmPos3(pTeam(cyc))
	    EndIf
	    If tmPos3(pTeam(cyc))=0 And tmLegal(pTeam(cyc))<>cyc Then pAnimTim(cyc)=0 : pAnim(cyc)=369 : pReady(cyc)=0 : tmPos3(pTeam(cyc))=cyc
	   EndIf
      EndIf
      ;team 1 position 4
	  If wX#(cyc)=<-190 And wX#(cyc)=>-210 And pY#(cyc)=>255 And pY#(cyc)=<280 And pTeam(cyc)=1 And pInside(cyc)=1 And teams=2 And matchstate<2 And pMatchState(cyc)<2 And pJob(cyc)=0 And pAnim(cyc)=1
	   If cLeft(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+2
	   If pInside(cyc)=1 And cLeft(cyc)=1 And pFriction(cyc)>20 
	    If tmPos4(pTeam(cyc))>0 And tmLegal(pTeam(cyc))=cyc ;tag in someone else
	     HotTag(cyc,tmPos4(pTeam(cyc)))
	     pAnimTim(cyc)=0 : pAnim(cyc)=360 : pReady(cyc)=0
	     pAnimTim(tmPos4(pTeam(cyc)))=0 : pAnim(tmPos4(pTeam(cyc)))=375 : pReady(tmPos4(pTeam(cyc)))=0
	     SwapControls(cyc,tmPos4(pTeam(cyc))) : tmLegal(pTeam(cyc))=tmPos4(pTeam(cyc))
	    EndIf
	    If tmPos4(pTeam(cyc))=0 And tmLegal(pTeam(cyc))<>cyc Then pAnimTim(cyc)=0 : pAnim(cyc)=373 : pReady(cyc)=0 : tmPos4(pTeam(cyc))=cyc
	   EndIf
      EndIf
      ;team 2 position 1
	  If wX#(cyc)=<210 And wX#(cyc)=>190 And pY#(cyc)=>170 And pY#(cyc)=<180 And pTeam(cyc)=2 And pInside(cyc)=1 And teams=2 And matchstate<2 And pMatchState(cyc)<2 And pJob(cyc)=0 And pAnim(cyc)=1
	   If cRight(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+2
	   If pInside(cyc)=1 And cRight(cyc)=1 And pFriction(cyc)>20 
	    If tmPos1(pTeam(cyc))>0 And tmLegal(pTeam(cyc))=cyc ;tag in someone else
	     HotTag(cyc,tmPos1(pTeam(cyc)))
	     pAnimTim(cyc)=0 : pAnim(cyc)=360 : pReady(cyc)=0
	     pAnimTim(tmPos1(pTeam(cyc)))=0 : pAnim(tmPos1(pTeam(cyc)))=383 : pReady(tmPos1(pTeam(cyc)))=0
	     SwapControls(cyc,tmPos1(pTeam(cyc))) : tmLegal(pTeam(cyc))=tmPos1(pTeam(cyc))
	    EndIf
	    If tmPos1(pTeam(cyc))=0 And tmLegal(pTeam(cyc))<>cyc Then pAnimTim(cyc)=0 : pAnim(cyc)=381 : pReady(cyc)=0 : tmPos1(pTeam(cyc))=cyc
	   EndIf
      EndIf
      ;team 2 position 2
	  If wX#(cyc)=<200 And wX#(cyc)=>180 And pY#(cyc)=>160 And pY#(cyc)=<175 And pTeam(cyc)=2 And pInside(cyc)=1 And teams=2 And matchstate<2 And pMatchState(cyc)<2 And pJob(cyc)=0 And pAnim(cyc)=1
	   If cUp(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+2
	   If pInside(cyc)=1 And cUp(cyc)=1 And pFriction(cyc)>20 
	    If tmPos2(pTeam(cyc))>0 And tmLegal(pTeam(cyc))=cyc ;tag in someone else
	     HotTag(cyc,tmPos2(pTeam(cyc)))
	     pAnimTim(cyc)=0 : pAnim(cyc)=360 : pReady(cyc)=0
	     pAnimTim(tmPos2(pTeam(cyc)))=0 : pAnim(tmPos2(pTeam(cyc)))=387 : pReady(tmPos2(pTeam(cyc)))=0
	     SwapControls(cyc,tmPos2(pTeam(cyc))) : tmLegal(pTeam(cyc))=tmPos2(pTeam(cyc))
	    EndIf
	    If tmPos2(pTeam(cyc))=0 And tmLegal(pTeam(cyc))<>cyc Then pAnimTim(cyc)=0 : pAnim(cyc)=385 : pReady(cyc)=0 : tmPos2(pTeam(cyc))=cyc
	   EndIf
      EndIf
      ;team 2 position 3
	  If wX#(cyc)=<210 And wX#(cyc)=>190 And pY#(cyc)=>180 And pY#(cyc)=<195 And pTeam(cyc)=2 And pInside(cyc)=1 And teams=2 And matchstate<2 And pMatchState(cyc)<2 And pJob(cyc)=0 And pAnim(cyc)=1
	   If cRight(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+2
	   If pInside(cyc)=1 And cRight(cyc)=1 And pFriction(cyc)>20 
	    If tmPos3(pTeam(cyc))>0 And tmLegal(pTeam(cyc))=cyc ;tag in someone else
	     HotTag(cyc,tmPos3(pTeam(cyc)))
	     pAnimTim(cyc)=0 : pAnim(cyc)=360 : pReady(cyc)=0
	     pAnimTim(tmPos3(pTeam(cyc)))=0 : pAnim(tmPos3(pTeam(cyc)))=391 : pReady(tmPos3(pTeam(cyc)))=0
	     SwapControls(cyc,tmPos3(pTeam(cyc))) : tmLegal(pTeam(cyc))=tmPos3(pTeam(cyc))
	    EndIf
	    If tmPos3(pTeam(cyc))=0 And tmLegal(pTeam(cyc))<>cyc Then pAnimTim(cyc)=0 : pAnim(cyc)=389 : pReady(cyc)=0 : tmPos3(pTeam(cyc))=cyc
	   EndIf
      EndIf
      ;team 2 position 4
	  If wX#(cyc)=<180 And wX#(cyc)=>140 And pY#(cyc)=>160 And pY#(cyc)=<175 And pTeam(cyc)=2 And pInside(cyc)=1 And teams=2 And matchstate<2 And pMatchState(cyc)<2 And pJob(cyc)=0 And pAnim(cyc)=1
	   If cUp(cyc)=1 Then pFriction(cyc)=pFriction(cyc)+2
	   If pInside(cyc)=1 And cUp(cyc)=1 And pFriction(cyc)>20 
	    If tmPos4(pTeam(cyc))>0 And tmLegal(pTeam(cyc))=cyc ;tag in someone else
	     HotTag(cyc,tmPos4(pTeam(cyc)))
	     pAnimTim(cyc)=0 : pAnim(cyc)=360 : pReady(cyc)=0
	     pAnimTim(tmPos4(pTeam(cyc)))=0 : pAnim(tmPos4(pTeam(cyc)))=395 : pReady(tmPos4(pTeam(cyc)))=0
	     SwapControls(cyc,tmPos4(pTeam(cyc))) : tmLegal(pTeam(cyc))=tmPos4(pTeam(cyc))
	    EndIf
	    If tmPos4(pTeam(cyc))=0 And tmLegal(pTeam(cyc))<>cyc Then pAnimTim(cyc)=0 : pAnim(cyc)=393 : pReady(cyc)=0 : tmPos4(pTeam(cyc))=cyc
	   EndIf
      EndIf
End Function

;LET TEAM MATES IN
Function ComeIn(duration)
 For count=1 To no_plays
  pChaosTim(count)=duration
 Next
End Function

;SWAP CONTROLS
Function SwapControls(tagger,taggee)
 If optTagControl=0 And pControl(taggee)=0
  pControl(taggee)=pControl(tagger)
  pControl(tagger)=0
 EndIf
 If camfoc=tagger Then camfoc=taggee
End Function

;FIND NEW LEGAL MAN
Function LegalMan(team)
 For count=1 To no_plays
  If pJob(count)=0 And pMatchState(count)<2 And pTeam(count)=team Then tmLegal(team)=count
 Next
End Function

;TAGGING POPS
Function HotTag(tagger,taggee)
 PlaySound sHit(1)
 If pHealth(taggee)>pHealth(tagger) Then hot=1 Else hot=0
 If hot=0 Then Pop(taggee,Rnd(4,7),Rnd(0.1,Float(attPop(taggee))/100))
 If hot=1 Then Pop(taggee,2,Float(attPop(taggee))/100) : entScore=entScore+(attPop(taggee)/4)
End Function


;SHOW RULES SUMMARY
Function ShowRules()
     Color 0,0,0 : Rect 220,200,360,240,1
     Color 255,0,0 : Rect 220,200,360,240,0
     SetFont font2
     Outline("Match Rules",400,220,80,0,0,220,0,0)
     SetFont font1 : Color 255,255,255
     If teams>0 Then format$="team" Else format$="wrestler"
     If matchtype=0 Then Text 400,250,"This match is aimless...",1,1
     If matchtype=1 Then Text 400,250,"The first "+format$+" to score a fall will win this match...",1,1
     If matchtype=2 Then Text 400,250,"The first "+format$+" to score 2 falls will win this match...",1,1
     If matchtype=3 Then Text 400,250,"The "+format$+" with the most falls will win this match...",1,1
     If matchtype=4 Then Text 400,250,"The last surviving "+format$+" will win this match...",1,1
     If matchtype=5 Then Text 400,250,"The last "+format$+" to score a fall will win this match...",1,1
     y=250 : Color 200,200,200
     If pins=1 Then y=y+20 : Text 400,y,"Pins are acknowledged...",1,1
     If subs=1 Then y=y+20 : Text 400,y,"Submissions are acknowledged...",1,1
     If kos=1 Then y=y+20 : Text 400,y,"Knock-Outs are acknowledged...",1,1
     If injs=1 Then y=y+20 : Text 400,y,"Injuries are acknowledged...",1,1
     If bleeds=1 Then y=y+20 : Text 400,y,"Bleeding is acknowledged...",1,1
     y=y+20 : Color 255,255,255
     If rules=0 Then Text 400,y,"Falls count anywhere in the arena...",1,1
     If rules=1 Then Text 400,y,"Falls only count inside the ring...",1,1
     If rules=2 Then Text 400,y,"Falls count inside the ring & weapons are illegal...",1,1
     y=y+20
     If timelim=0 Then Text 400,y,"There is no time limit...",1,1
     If timelim>0 Then Text 400,y,"There is a time limit of "+timelim+" minutes...",1,1
     y=y+20
     If champLine=1 Then Color 255,130,0 : Text 400,y,"The winning wrestler will receive the World title!",1,1
     If champLine=2 Then Color 0,120,255 : Text 400,y,"The winning wrestler will receive the Inter title!",1,1
     If champLine=3 Then Color 255,220,0 : Text 400,y,"The winning wrestlers will receive the Tag titles!",1,1
     If champLine=4 Then Color 255,200,0 : Text 400,y,"The winning wrestler will take ownership!",1,1
     If champLine=5 Then Color 200,0,0 : Text 400,y,"The losing wrestler will have to retire!",1,1
     If champLine=6 Then Color 255,180,0 : Text 400,y,"The winning "+format$+" will receive $100'000!",1,1
     If champLine=7 Then Color 255,180,0 : Text 400,y,"The winning "+format$+" will receive $1'000'000!",1,1
End Function

;SHOW CONTROLS
Function ShowControls()
     Color 0,0,0 : Rect 220,200,360,240,1
     Color 255,0,0 : Rect 220,200,360,240,0
     SetFont font2
     Outline("Arena Controls",400,220,80,0,0,220,0,0)
     SetFont font1
     Color 255,255,255
     Text 400,250,"1 = Toggle entertainment display",1,1
     Text 400,265,"2 = Toggle wrestler displays",1,1
     Text 400,280,"3 = Toggle lower crowd scenery",1,1
     Text 400,295,"4 = Toggle railings scenery",1,1
     Text 400,310,"5 = Toggle fan signs",1,1
     Text 400,325,"6 = Toggle 'Federation Focus' set",1,1
     Text 400,345,"TAB = Assume control of next wrestler",1,1
     Text 400,360,"Lft_SHIFT + T = Turn current wrestler",1,1
     Text 400,375,"DEL = Restart match (once over)",1,1
     Text 400,390,"F3/F4 = Adjust CPU level",1,1
     Text 400,410,"MOUSE = Camera control",1,1
End Function

;OUTLINE
Function Outline(script$,x,y,r1,g1,b1,r2,g2,b2)
 Color r1,g1,b1
 Text x+1,y,script$,1,1
 Text x-1,y,script$,1,1
 Text x,y+1,script$,1,1
 Text x,y-1,script$,1,1
 Color r2,g2,b2
 Text x,y,script$,1,1
End Function

;OUTLINE STRAIGHT
Function OutlineS(script$,x,y,r1,g1,b1,r2,g2,b2)
 Color r1,g1,b1
 Text x+1,y,script$,0,1
 Text x-1,y,script$,0,1
 Text x,y+1,script$,0,1
 Text x,y-1,script$,0,1
 Color r2,g2,b2
 Text x,y,script$,0,1
End Function

;APPLY LIGHTING
Function Light()
 For col=0 To 255
	 SetGamma col,col,col,(col-lightR#)+lightI#,(col-lightG#)+lightI#,(col-lightB#)+lightI#
 Next
 UpdateGamma
End Function

;CALCULATE CHEMISTRY
Function CalcChemistry()
	;calculate face-heel chemistry
	entChemistry=0 : heels=0 : faces=0
	If teams=0
	 For count=1 To no_wrestlers
	  If pMatchState(count)<>2
	   If pHeel(count)=1 Then heels=heels+1 Else faces=faces+1
	  EndIf
	 Next
	 If heels>0 And faces>0 Then entChemistry=1
	EndIf
	If teams=1
	 tmHeels1=0 : tmHeels2=0 : tmFaces1=0 : tmFaces2=0
	 For count=1 To no_wrestlers 
	  If pMatchState(count)<>2 And pHeel(count)=1 And pTeam(count)=1 Then tmHeels1=tmHeels1+1
	  If pMatchState(count)<>2 And pHeel(count)=0 And pTeam(count)=1 Then tmFaces1=tmFaces1+1
	  If pMatchState(count)<>2 And pHeel(count)=1 And pTeam(count)=2 Then tmHeels2=tmHeels2+1
	  If pMatchState(count)<>2 And pHeel(count)=0 And pTeam(count)=2 Then tmFaces2=tmFaces2+1
	 Next
	 If tmHeels1>tmHeels2 Or tmFaces1>tmFaces2 Then entChemistry=1
	EndIf
	If teams=2
	 If pHeel(tmLegal(1))=1 And pHeel(tmLegal(2))=0 Then entChemistry=1
	 If pHeel(tmLegal(2))=1 And pHeel(tmLegal(1))=0 Then entChemistry=1
	EndIf
	;calculate feud chemistry
	entFeud=0
	If teams<>2
	 For count=1 To no_wrestlers
	   For checker=1 To no_wrestlers
	    If pMatchState(checker)<>2 And pMatchState(count)<>2
	     If pEnemy(count)=pChar(checker) Or pEnemy(checker)=pChar(count) Then entFeud=1
	    EndIf
	   Next
	 Next
	EndIf
	If teams=2
	 If pEnemy(tmLegal(1))=pChar(tmLegal(2)) Or pEnemy(tmLegal(2))=pChar(tmLegal(1)) Then entFeud=1 
	EndIf
End Function

;BROWSE CONTROL
Function BrowseControl(method)
 For count=1 To no_plays
  If pControl(count)=method
   pControl(count)=0 : checker=count
   Repeat
    checker=checker+1
    If checker>no_plays Then checker=1
   Until pControl(checker)=0
   pControl(checker)=method
   controltim(method)=200
   controlchar(method)=checker
   If camfoc=count Then camfoc=checker
   Exit
  EndIf
 Next
End Function

;GET DIFFICULTY DATA
Function GetDifficulty()
 If optDifficulty=0 Then cpuIntensity=450 : cpuAware=40
 If optDifficulty=1 Then cpuIntensity=150 : cpuAware=45
 If optDifficulty=2 Then cpuIntensity=60 : cpuAware=50
 If optDifficulty=>3 Then cpuIntensity=17 : cpuAware=55
End Function