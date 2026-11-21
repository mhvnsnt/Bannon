;//////////////////////////////////////////////////////////////////////////////
;---------------------------- POPSCENE: AWARDS --------------------------------
;//////////////////////////////////////////////////////////////////////////////

;////////////////////// 12. CHARTS /////////////////////////////
Function Charts()
;store old positions
For count=1 To 50
 chartOldPos(slot,count)=chartPos(slot,count)
 chartPos(slot,count)=0
Next
;find rankings
For cyc=1 To 20
 hi=0 : leader=0
 For count=1 To 50
  If chartSales(slot,count)>hi And chartPos(slot,count)=0 Then hi=chartSales(slot,count) : leader=count 
 Next
 chartList(cyc)=leader : chartPos(slot,leader)=cyc
Next
PlaySound sArtReact(3)
;frame ratings
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
go=0 : gotim=0 : keytim=10 : page=0
While go=0

	Cls
	Repeat
	 elapsed=MilliSecs()-time
	Until elapsed
    ticks=elapsed/period
    tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Or MouseDown(1) 
	  If keytim=0 And gotim<chartTim(1) Then gotim=gotim+20 : keytim=5 ;: PlaySound sMenuSelect 
	  If page=0 And gotim>chartTim(11)+20 Then page=1 : gotim=0 : PlaySound sMenuGo : keytim=10
	  If page=1 And gotim>chartTim(1)+20 And keytim=0 Then go=1
	 EndIf
	EndIf
	
	;reactions
	For count=1 To 20
	 If gotim=chartTim(count) 
	  PlaySound sMenuBrowse
	  If (chartChar(slot,chartList(count))=gamStar(slot) Or chartOldPos(slot,chartList(count))=0) And count>3
	   PlaySound sPopReact(2+page)
	  EndIf
	  If page=1 And count=3 Then PlaySound sPopReact(3)
	  If page=1 And count=2 Then PlaySound sPopReact(4)
	  If page=1 And count=1 Then PlaySound sPopReact(5)
	 EndIf
	Next
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogoB,400,65
 ;RANKINGS
 y=145
 If page=0 Then range1=11 : range2=20
 If page=1 Then range1=1 : range2=10
 For count=range1 To range2
  cyc=chartList(count)
  If gotim>chartTim(count)
   ;position
   If chartChar(slot,cyc)=gamStar(slot) Then DrawImage gTracker,400,y
   If count=1 Then DrawImage charPhoto(chartChar(slot,cyc)),155,y-40 Else DrawImageRect charPhoto(chartChar(slot,cyc)),155,y+24,0,0,70,52
   If count=1 Then SetFont font(4) Else SetFont font(3)
   If chartChar(slot,cyc)=gamStar(slot) Then r=255 : g=Rnd(130,220) : b=0 Else r=170 : g=170 : b=170
   Outline(count+".",190,y,0,0,0,r,g,b)
   ;label
   SetFont font(0)
   OutlineStraight(labName$(charLabel(chartChar(slot,cyc))),210,y+8,255,255,255,85,85,85)
   ;artist
   SetFont font(2)
   If charBand(chartChar(slot,cyc))>0 Then namer$=charBandName$(charBand(chartChar(slot,cyc))) Else namer$=charName$(chartChar(slot,cyc))
   OutlineStraight(namer$,210,y-4,200,200,200,50,50,200)
   ;song
   SetFont font(1) 
   Outline("'"+chartSong$(slot,cyc)+"'",445,y,130,130,130,250,250,130)
   ;sales
   SetFont font(1)
   Outline(GetFigure$(chartSales(slot,cyc)),575,y-3,50,100,50,130,230,130)
   SetFont font(0)
   Outline("copies sold",575,y+7,255,255,255,50,100,50)
   ;progress
   If chartOldPos(slot,cyc)=0 Then DrawImage gChartNew,635,y
   If chartPos(slot,cyc)=chartOldPos(slot,cyc) And chartOldPos(slot,cyc)>0 Then DrawImage gChartStatic,635,y
   If chartPos(slot,cyc)<chartOldPos(slot,cyc) And chartOldPos(slot,cyc)>0 Then DrawImage gChartUp,635,y
   If chartPos(slot,cyc)>chartOldPos(slot,cyc) And chartOldPos(slot,cyc)>0 Then DrawImage gChartDown,635,y
  EndIf
  y=y+42
 Next 
 ;inst 
 If gotim>200
  SetFont font(1)
  Outline(">>> CLICK or ESCAPE to proceed >>>",400,575,130,130,130,255,255,255)
 EndIf
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
If albumRelease(slot,gamAlbum(slot))>0 And gamSales(slot)>0 Then Finances(1)
screen=8
End Function

;////////////////////// 15. WORLD LEADERS /////////////////////////////
Function WorldLeaders()
;initiate list
label=0
GetRankings(1)
;PlaySound sArtReact(3)
;frame ratings
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
go=0 : gotim=0 : keytim=10 : page=1
While go=0

	Cls
	Repeat
	 elapsed=MilliSecs()-time
	Until elapsed
    ticks=elapsed/period
    tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1 
	 If MouseDown(1) And foc=0 Then go=1
	EndIf
	
	;CONFIGURE 
	oldPage=page : oldLabel=label
	If gotim>20 And keytim=0
	 ;hotspots
	 If MouseX()>290 And MouseX()<510 And MouseY()>15 And MouseY()<95 Then foc=1
	 If MouseX()>150 And MouseX()<650 And MouseY()>140 And MouseY()<535 Then foc=2
	 ;change label
	 If foc=1
	  If MouseDown(2) Then label=label-1 : PlaySound sMenuBrowse : keytim=6
	  If MouseDown(1) Then label=label+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf
	 ;change category
	 If foc=2
	  If MouseDown(2) Then page=page-1 : PlaySound sMenuBrowse : keytim=6
	  If MouseDown(1) Then page=page+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf  
	EndIf
	;limits
	If label<0 Then label=5
	If label>5 Then label=0
	If page<1 Then page=18
	If page>18 Then page=1
	
	;update list
	If label<>oldLabel Or page<>oldPage Then GetRankings(page)
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 If label>0 Then DrawImage gLabel(label),400,57 Else DrawImage gLogoB,400,57
 ;RANKINGS
 x=230 : y=158
 For count=1 To 10
  char=chartChar(0,count)
  ;line
  Color 190,190,190 : Line x+25,y,x+310,y
  ;photo
  If char>0
   If count=1 Then DrawImage charPhoto(char),x-35,y-40 Else DrawImageRect charPhoto(char),x-35,y+24,0,0,70,52
  EndIf
  ;position
  If count=1 Then SetFont font(4) Else SetFont font(3)
  If char>0 And charBand(char)=gamStar(slot) Then r=255 : g=Rnd(130,220) : b=0 Else r=170 : g=170 : b=170
  Outline(count+".",x,y,0,0,0,r,g,b)
  ;label
  SetFont font(0)
  If char>0 Then namer$=labName$(charLabel(char)) Else namer$="-"
  OutlineStraight(namer$,x+20,y+8,255,255,255,85,85,85)
  ;artist
  SetFont font(2)
  If char>0 Then namer$=charName$(char) Else namer$="-"
  If char>0 And charBand(char)=gamStar(slot) Then out=0 : r=255 : g=Rnd(130,220) : b=0 Else out=200 : r=50 : g=50 : b=200
  OutlineStraight(namer$,x+20,y-4,out,out,out,r,g,b)
  ;value
  SetFont font(2)
  If page=1 Then namer$=GetValue(char)+"%" : header$="Best Overall Artists"
  If page=2 Then namer$=charPop(char)+"%" : header$="Most Popular Artists"
  If page=3 Then namer$=charRep(char)+"%" : header$="Most Respectable Artists"
  If page=4 Then namer$=charRep(char)+"%" : header$="Least Respectable Artists"
  If page=5 Then namer$=charAtt(char)+"%" : header$="Most Reliable Artists"
  If page=6 Then namer$=charAtt(char)+"%" : header$="Least Reliable Artists"
  If page=7 Then namer$=charHap(char)+"%" : header$="Happiest Artists"
  If page=8 Then namer$=charHap(char)+"%" : header$="Unhappiest Artists"
  If page=9 Then namer$=charPro(char)+"%" : header$="Best Producers"
  If page=10 Then namer$=charWri(char)+"%" : header$="Best Writers"
  If page=11 Then namer$=charPer(char)+"%" : header$="Best Performers"
  If page=12 Then namer$=charTal(char)+"%" : header$="Most Talented Artists"
  If page=13 Then namer$=charAge(char)+" years" : header$="Youngest Artists"
  If page=14 Then namer$=charAge(char)+" years" : header$="Oldest Artists"
  If page=15 Then namer$=charContract(char)+" weeks" : header$="Most Committed Artists"
  If page=16 Then namer$=charRoyalsA(char)+"%" : header$="Highest CD Royalties"
  If page=17 Then namer$=charRoyalsB(char)+"%" : header$="Highest Ticket Royalties"
  If page=18 Then namer$=charRoyalsC(char)+"%" : header$="Highest Endorsements"
  If char=0 Then namer$=""
  If char>0 And charBand(char)=gamStar(slot) Then r=255 : g=Rnd(130,220) : b=0 Else r=130 : g=230 : b=130
  Outline(namer$,x+340,y,50,100,50,r,g,b)
  y=y+40
 Next 
 ;HEADER
 SetFont font(2)
 Outline(header$,400,119,100,100,100,250,230,110)
 ;exit button
 SetFont font(1)
 DrawBox(0,400,560,1,0)
 DrawOption(0,400,560,"<<< EXIT <<<","",0)
 ;inst
 Outline("Click LOGO to change roster, click LIST to change category...",400,585,130,130,130,255,255,255)
 ;cursor 
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
label=charLabel(gamStar(slot))
screen=8
End Function

;GET CHARACTER RANKINGS
Function GetRankings(category)
 ;reset checkers
 For count=1 To 10
  chartChar(0,count)=0
 Next
 For count=1 To no_chars
  charRanked(count)=0
 Next
 ;find top 10
 For finder=1 To 10
  hi=-1 : leader=0
  If category=4 Or category=6 Or category=8 Or category=13 Then hi=99999
  If label>0 Then range=labSize(label) Else range=no_chars
  For count=1 To range
   If label>0 Then char=labRoster(label,count) Else char=count
   included=1
   If label=0 And charLabel(char)=5 Then included=0
   If charRanked(char)=0 And charLabel(char)=<5 And included=1
    If category=1 And GetValue(char)>hi Then hi=GetValue(char) : leader=char
    If category=2 And charPop(char)>hi Then hi=charPop(char) : leader=char
    If category=3 And charRep(char)>hi Then hi=charRep(char) : leader=char
    If category=4 And charRep(char)<hi Then hi=charRep(char) : leader=char
    If category=5 And charAtt(char)>hi Then hi=charAtt(char) : leader=char
    If category=6 And charAtt(char)<hi Then hi=charAtt(char) : leader=char
    If category=7 And charHap(char)>hi Then hi=charHap(char) : leader=char
    If category=8 And charHap(char)<hi Then hi=charHap(char) : leader=char
    If category=9 And charPro(char)>hi Then hi=charPro(char) : leader=char
    If category=10 And charWri(char)>hi Then hi=charWri(char) : leader=char
    If category=11 And charPer(char)>hi Then hi=charPer(char) : leader=char
    If category=12 And charTal(char)>hi Then hi=charTal(char) : leader=char
    If category=13 And charAge(char)<hi Then hi=charAge(char) : leader=char
    If category=14 And charAge(char)>hi Then hi=charAge(char) : leader=char
    If category=15 And charContract(char)>hi Then hi=charContract(char) : leader=char
    If category=16 And charRoyalsA(char)>hi Then hi=charRoyalsA(char) : leader=char
    If category=17 And charRoyalsB(char)>hi Then hi=charRoyalsB(char) : leader=char
    If category=18 And charRoyalsC(char)>hi Then hi=charRoyalsC(char) : leader=char
   EndIf
  Next
  chartChar(0,finder)=leader : charRanked(leader)=finder
 Next
End Function

;/////////////////////// 17. RETIREMENT SUMMARY /////////////////////////////
Function Retirement()
;calculate sales
totalAlbums=0 : totalSingles=0
For cyc=1 To 10
 totalAlbums=totalAlbums+albumSales(slot,cyc) 
 For count=1 To 14
  totalSingles=totalSingles+songSales(slot,cyc,count)
 Next
Next
;frame rating
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
go=0 : gotim=-10 : keytim=0
While go=0

	Cls
	Repeat
	 elapsed=MilliSecs()-time
	Until elapsed
    ticks=elapsed/period
	tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>30 
	 If KeyDown(1) Or MouseDown(1) Then go=1
	EndIf 
	
	;PAPER IMPACT
	If gotim=0 
	 PlaySound sPaper  
	 If gamBank(slot)=<50000 Then PlaySound sArtReact(1)
	 If gamBank(slot)>50000 And gamBank(slot)=<100000 Then PlaySound sArtReact(2)
	 If gamBank(slot)>100000 And gamBank(slot)=<500000 Then PlaySound sArtReact(3)
	 If gamBank(slot)>500000 And gamBank(slot)=<1000000 Then PlaySound sArtReact(4)
	 If gamBank(slot)>1000000 Then PlaySound sPopReact(5)
	EndIf
	
 UpdateWorld
 Next 
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 ;DrawImage gLogoB,400,65
 DrawImage gLabel(label),400,65  
 ;show profile
 If gotim>10 Then DrawGamProfile(gamStar(slot),170,25,0)
 ;CONSTRUCT NEWSPAPER
 If gotim>0
  ;get context
  g=GetGender(gamStar(slot))
  ;mock-up
  headline$="GAME OVER"
  DrawImage gNewspaper,400,370
  SetFont font(0) : Color 110,110,110
  Text 132,263,"The Nation's #1 Newspaper",0,1
  Text 440,263,textWeek$(gamWeek(slot))+" of "+textMonth$(gamMonth(slot))+" "+gamYear(slot),1,1
  Text 635,263,"50 Cents",0,1
  ;character display
  If gamStar(slot)>0 And charBand(gamStar(slot))>0
   spot=1
   For count=1 To labSize(label)
    char=labRoster(label,count)
    If charBand(char)=charBand(gamStar(slot)) And char<>gamStar(slot) And spot<5
     spot=spot+1
     If spot=5 Then DrawImage charPhoto(char),580,398
     If spot=4 Then DrawImage charPhoto(char),515,398
     If spot=3 Then DrawImage charPhoto(char),565,399
     If spot=2 Then DrawImage charPhoto(char),530,399     
    EndIf
   Next
  EndIf
  If gamStar(slot)>0 Then DrawImage charPhoto(gamStar(slot)),545,400
  ;headline
  SetFont font(7) : Color 0,0,0
  Text 405,305,"GAME OVER",1,1
  ;story
  SetFont font(6)
  Text 405,505,"After "+gamExperience(slot)+" weeks in the business, "+charName$(gamStar(slot))+" has retired.",1,1
  Text 405,530,He$(g)+" sold a total of "+GetFigure$(totalAlbums)+" albums and "+GetFigure$(totalSingles)+" singles,",1,1
  Text 405,555,"won "+gamAwards(slot)+" awards, and amassed a fortune of $"+GetFigure$(gamBank(slot))+"...",1,1
 EndIf
 ;cursor
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
PlaySound sMenuGo
;find hall of fame slot
hallInduct=0
For cyc=1 To 10
 If hallChar(cyc)=0 Then hallInduct=cyc
Next
If hallInduct=0
 hi=999999999 : loser=0
 For cyc=1 To 10
  If hallWealth(cyc)<hi Then hi=hallWealth(cyc) : loser=cyc
 Next
 hallInduct=loser
EndIf
;induct into hall of fame
hallChar(hallInduct)=gamStar(slot)
hallName$(hallInduct)=charName$(gamStar(slot))
hallLabel(hallInduct)=charLabel(gamStar(slot))
hallWealth(hallInduct)=gamBank(slot)
hallExperience(hallInduct)=gamExperience(slot)
hallSingles(hallInduct)=totalSingles
hallAlbums(hallInduct)=totalAlbums
hallAwards(hallInduct)=gamAwards(slot)
hallTalent(hallInduct)=GetBandValue()
;delete career
gamStar(slot)=0
For count=1 To 5
 gamChar(slot,count)=0
Next
SaveWorld()
SaveChars()
SaveProgress()
SaveLegends()
screen=20
End Function

;////////////////////// 20. HALL OF FAME /////////////////////////////
Function HallOfFame()
;initiate list
CareerRankings(1)
PlaySound sArtReact(4)
;frame ratings
period=1000/FPS
time=MilliSecs()-period
;MAIN LOOP
go=0 : gotim=0 : keytim=10 : page=1
While go=0

	Cls
	Repeat
	 elapsed=MilliSecs()-time
	Until elapsed
    ticks=elapsed/period
    tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Then go=-1 
	 If MouseDown(1) And foc=0 Then go=1
	EndIf
	
	;CONFIGURE 
	oldPage=page : oldLabel=label
	If gotim>20 And keytim=0
	 ;hotspots
	 If MouseX()>150 And MouseX()<650 And MouseY()>140 And MouseY()<535 Then foc=1
	 ;change category
	 If foc=1
	  If MouseDown(2) Then page=page-1 : PlaySound sMenuBrowse : keytim=6
	  If MouseDown(1) Then page=page+1 : PlaySound sMenuBrowse : keytim=6
	 EndIf  
	 ;reset!
	 If KeyDown(29) And KeyDown(19)
	  PlaySound sTrash : keytim=10 : oldPage=-1
      For count=1 To 10
       hallChar(count)=0
      Next
	 EndIf
	EndIf
	;limits
	If page<1 Then page=6
	If page>6 Then page=1
	
	;update list
	If page<>oldPage Then CareerRankings(page)
	
 UpdateWorld
 Next
 RenderWorld tween#

 ;DISPLAY
 TileImage gTile
 DrawImage gLogoB,400,57
 ;RANKINGS
 x=230 : y=158
 For count=1 To 10
  cyc=chartChar(0,count)
  ;line
  Color 190,190,190 : Line x+25,y,x+310,y
  ;photo
  If hallChar(cyc)>0
   If count=1 Then DrawImage charPhoto(hallChar(cyc)),x-35,y-40 Else DrawImageRect charPhoto(hallChar(cyc)),x-35,y+24,0,0,70,52
  EndIf
  ;position
  If count=1 Then SetFont font(4) Else SetFont font(3)
  If hallChar(cyc)>0 And cyc=hallInduct Then r=255 : g=Rnd(130,220) : b=0 Else r=170 : g=170 : b=170
  Outline(count+".",x,y,0,0,0,r,g,b)
  ;label
  SetFont font(0)
  If hallChar(cyc)>0 Then namer$=labName$(hallLabel(cyc)) Else namer$="-"
  OutlineStraight(namer$,x+20,y+8,255,255,255,85,85,85)
  ;artist
  SetFont font(2)
  If hallChar(cyc)>0 Then namer$=hallName$(cyc) Else namer$="-"
  If hallChar(cyc)>0 And cyc=hallInduct Then out=0 : r=255 : g=Rnd(130,220) : b=0 Else out=200 : r=50 : g=50 : b=200
  OutlineStraight(namer$,x+20,y-4,out,out,out,r,g,b)
  ;value
  SetFont font(2)
  If page=1 Then namer$="$"+GetFigure$(hallWealth(cyc)) : header$="Wealthiest Careers"
  If page=2 Then namer$=hallExperience(cyc)+" weeks" : header$="Longest Careers"
  If page=3 Then namer$=GetFigure$(hallSingles(cyc)) : header$="Most Singles Sold"
  If page=4 Then namer$=GetFigure$(hallAlbums(cyc)) : header$="Most Albums Sold"
  If page=5 Then namer$=hallAwards(cyc)+" awards" : header$="Most Acclaimed Careers"
  If page=6 Then namer$=hallTalent(cyc)+"%" : header$="Most Talented Careers"
  If hallChar(cyc)=0 Then namer$=""
  If hallChar(cyc)>0 And cyc=hallInduct Then r=255 : g=Rnd(130,220) : b=0 Else r=130 : g=230 : b=130
  Outline(namer$,x+340,y,50,100,50,r,g,b)
  y=y+40
 Next 
 ;HEADER
 SetFont font(2)
 Outline(header$,400,119,100,100,100,250,230,110)
 ;exit button
 SetFont font(1)
 DrawBox(0,400,560,1,0)
 DrawOption(0,400,560,"<<< EXIT <<<","",0)
 ;inst
 Outline("Click LIST to change category...",400,585,130,130,130,255,255,255)
 ;cursor 
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
If hallInduct>0 
 hallInduct=0
 screen=21
Else
 screen=16
EndIf
End Function

;GET CAREER RANKINGS
Function CareerRankings(category)
 ;reset checkers
 For count=1 To 10
  chartChar(0,count)=0
 Next
 For count=1 To 10
  charRanked(count)=0
 Next
 ;find top 10
 For finder=1 To 10
  hi=-1 : leader=0
  For cyc=1 To 10
   If hallChar(cyc)>0 And charRanked(cyc)=0
    If category=1 And hallWealth(cyc)>hi Then hi=hallWealth(cyc) : leader=cyc
    If category=2 And hallExperience(cyc)>hi Then hi=hallExperience(cyc) : leader=cyc
    If category=3 And hallSingles(cyc)>hi Then hi=hallSingles(cyc) : leader=cyc
    If category=4 And hallAlbums(cyc)>hi Then hi=hallAlbums(cyc) : leader=cyc
    If category=5 And hallAwards(cyc)>hi Then hi=hallAwards(cyc) : leader=cyc
    If category=6 And hallTalent(cyc)>hi Then hi=hallTalent(cyc) : leader=cyc
   EndIf
  Next
  chartChar(0,finder)=leader : charRanked(leader)=finder
 Next
End Function

;******************************************************************************************
;////////////////////////////// 18. AWARD CEREMONY ////////////////////////////////////////
;******************************************************************************************
Function AwardCeremony(task) ;1=best single, 2=best album, 3=best artist
;LOAD LOCATION
If task=1 Then Loader("Please Wait","Awarding 'Best Single'...")
If task=2 Then Loader("Please Wait","Awarding 'Best Album'...")
If task=3 Then Loader("Please Wait","Awarding 'Best Artist'...")
tVideo(7)=LoadTexture("Graphics/Label01.bmp")
screen=999 : stage=9 : negTopic=task
LoadLocation()
;load podium
wPodium=LoadAnimMesh("World/Stadium/Podium.3ds")
RotateEntity wPodium,0,180,0
;LOAD ATMOSPHERE
LoadAtmos()
camX#=wStageX#+60 : camY#=wStageY#+40 : camZ#=wStageZ#+70
CameraFogRange cam,100,600
;ATTAIN CHARACTERS
;reset entrants
For cyc=1 To 4
 nomChar(cyc)=0
Next
;simulate entrants (from charts)
For cyc=1 To 4
 Repeat
  randy=Rnd(1,50)
  char=chartChar(slot,randy)
  namer$=chartSong(slot,randy)
 Until CharBusy(char)=0 And char<>nomChar(1) And char<>nomChar(2) And char<>nomChar(3) And char<>nomChar(4)
 nomChar(cyc)=char
 nomTitle$(cyc)=namer$ 
Next
;throw player in
If gamCommitment(slot,GetDate())=negTopic
 randy=Rnd(1,4)
 nomChar(randy)=gamStar(slot)
 release=albumRelease(slot,gamAlbum(slot))
 If release<1 Or release=15 Then release=1
 If negTopic=1 Then nomTitle$(randy)=songTitle$(slot,gamAlbum(slot),release)
 If negTopic=2 Then nomTitle$(randy)=albumTitle$(slot,gamAlbum(slot))
EndIf
;predetermine winner (and speech)
nomWinner=Rnd(1,4) : nomSpeech=0
For count=1 To 4
 randy=Rnd(0,1)
 If randy=0 And nomChar(count)=gamStar(slot) And nomWinner<>count Then nomWinner=count ;favour player
Next
Repeat
 randy=Rnd(1,3)
 If randy=1 Then nomSpeech=1
 If randy=2 And charFriend(nomChar(nomWinner))>0 Then nomSpeech=2
 If randy=3 And charEnemy(nomChar(nomWinner))>0 Then nomSpeech=3
Until nomSpeech>0
;reset characters
no_plays=6
For cyc=1 To no_plays
 pChar(cyc)=0
Next
;get winner's band
pChar(1)=nomChar(nomWinner)
If charBand(pChar(1))>0
 For cyc=2 To 5
  For count=1 To labSize(charLabel(pChar(1)))
   char=labRoster(charLabel(pChar(1)),count)
   If charBand(char)=charBand(pChar(1)) And pChar(cyc)=0 And pChar(1)<>char And pChar(2)<>char And pChar(3)<>char And pChar(4)<>char And pChar(5)<>char
    pChar(cyc)=char
   EndIf
  Next
 Next
EndIf
;get host
Repeat
 nomHost=Rnd(1,no_chars)
Until CharBusy(nomHost)=0 And charLabel(nomHost)=<4 And nomHost<>nomChar(1) And nomHost<>nomChar(2) And nomHost<>nomChar(3) And nomHost<>nomChar(4)
pChar(6)=nomHost
;LOAD CHARACTERS
For cyc=1 To no_plays
 If pChar(cyc)>0
  p(cyc)=LoadAnimMesh("Models/Bodies/"+textModel$(charModel(pChar(cyc)))+".3ds")
  pSeq(cyc,100)=LoadAnimSeq(p(cyc),"Models/Sequences/Standard.3ds")
  If cyc=1 Or cyc=6 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),220,250,pSeq(cyc,100)) ;speaker
  If cyc=>2 And cyc=<5 Then pSeq(cyc,1)=ExtractAnimSeq(p(cyc),0,30,pSeq(cyc,100)) ;stander
  scaler#=charHeight(pChar(cyc))*0.0025
  ScaleEntity p(cyc),0.37+scaler#,0.37+scaler#,0.37+scaler#
  ApplyCostume(cyc,pChar(cyc))
  EntityTexture FindChild(p(cyc),"Head"),tEyes(charEyes(pChar(cyc))),0,5 
  RotateEntity p(cyc),0,180,0
  Animate p(cyc),1,0.2,pSeq(cyc,1),0 
 EndIf
Next
;reset situation
negTim=-50 : negStage=0
For count=1 To 10
 promoReact(count)=0
Next
camType=1 : camFoc=6
;stop song & start crowd
If negTopic=1
 StopChannel chSong
 LoopSound sCrowd
 chCrowd=PlaySound(sCrowd)
 ChannelVolume chCrowd,0.8
EndIf
;frame ratings
period=1000/FPS  
time=MilliSecs()-period
;MAIN LOOP
foc=1 : oldfoc=foc : charged=0
go=0 : gotim=0 : keytim=0 : scanA#=0
While go=0

	Cls
	Repeat
	 elapsed=MilliSecs()-time
	Until elapsed
    ticks=elapsed/period
    tween#=Float(elapsed Mod period)/Float(period)
	
 For k=1 To ticks
	time=time+period
	;If k=ticks Then CaptureWorld
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL 
    gotim=gotim+1 : negTim=negTim+1 
    ;speed-up's
	;If KeyDown(1) Or MouseDown(1)
	 ;If negStage<>1 And keytim=0 Then negTim=negTim+50 : keytim=5 : PlaySound sMenuBrowse
	;EndIf 
	;leave
	If negStage=2 And negTim>350 Then camType=11
	If negStage=2 And negTim>500 Then go=1
	
	;get character positions
	wStageX#=12 : wStageY#=43 : wStageZ#=-40 
	shower=0
	If (negStage=1 And negTim>20) Or negStage=>2 Then shower=1 : camFoc=1
	If shower=1 Then pX#(1)=wStageX# : pY#(1)=wStageY# : pZ#(1)=wStageZ# Else pY#(1)=-100
    If shower=1 Then pX#(2)=wStageX#-8 : pY#(2)=wStageY# : pZ#(2)=wStageZ#+15 Else pY#(2)=-100
    If shower=1 Then pX#(3)=wStageX#+8 : pY#(3)=wStageY# : pZ#(3)=wStageZ#+15 Else pY#(3)=-100
    If shower=1 Then pX#(4)=wStageX#-16 : pY#(4)=wStageY# : pZ#(4)=wStageZ#+5 Else pY#(4)=-100
    If shower=1 Then pX#(5)=wStageX#+16 : pY#(5)=wStageY# : pZ#(5)=wStageZ#+5 Else pY#(5)=-100
    If shower=0 Then pX#(6)=wStageX# : pY#(6)=wStageY# : pZ#(6)=wStageZ# Else pY#(6)=-100
	
	;CHARACTER CYCLE
	For cyc=1 To no_plays
	 ;display
	 If pChar(cyc)>0 Then PositionEntity p(cyc),pX#(cyc),pY#(cyc),pZ#(cyc)
	 ;speech
	 If pChar(cyc)>0 Then FacialExpressions(cyc)
	Next
	
	;VIDEO SCREEN
    VideoScreen()

	;CAMERA
	Camera()
	;scan crowd
	If negStage=1
	 scanA#=scanA#+5
	 If scanA#>330 Then negStage=2 : negTim=0
	 RotateEntity cam,EntityPitch(cam),scanA#,EntityRoll(cam)
    EndIf
	
 UpdateWorld
 Next  
 RenderWorld 1

 ;DISPLAY
 ;DrawImage gLogoB,400,65
 For cyc=1 To no_plays
  pSpeaking(cyc)=0
 Next
 SetFont font(3)
 x=400 : y=520
 ;BEST SINGLE/ALBUM INTRO
 If negStage=0 And (negTopic=1 Or negTopic=2)
  If negTim>25 And negTim<325
   Speak(6,-1)
   Outline("Hello! I'm "+charName$(pChar(6))+" from "+labName$(charLabel(pChar(6)))+",",x,y,50,50,50,250,250,250)
   If negTopic=1 Then Outline("and i'm here to present the award for 'Best Single'...",x,y+35,50,50,50,250,250,250)
   If negTopic=2 Then Outline("and i'm here to present the award for 'Best Album'...",x,y+35,50,50,50,250,250,250)
   If negTim>50 And promoReact(1)=0 Then PlaySound sWelcome : promoReact(1)=1
  EndIf
  If negTim>350 And negTim<450
   Speak(6,-1)
   Outline("The nominations are:",x,y+12,50,50,50,250,250,250)
  EndIf
  ;nominations
  For cyc=1 To 4
   timey=350+(cyc*125)
   If negTim>timey And negTim<timey+100
    Speak(6,-1) : DrawBand(nomChar(cyc),200,y+10)
    OutlineStraight(ArtistName$(nomChar(cyc))+" for '"+nomTitle$(cyc)+"'...",240,y+12,50,50,50,250,250,250)
    If negTim>timey+10 And promoReact(cyc+1)=0 Then PlaySound sPopReact(Rnd(1,5)) : PlaySound sArtReact(3) : promoReact(cyc+1)=1
   EndIf
  Next 
  ;winner!
  If negTim>975 And negTim<1125
   Speak(6,1)
   Outline("And the winner is...",x,y+12,50,50,50,250,250,250)
   If negTim>1025 And promoReact(6)=0 Then PlaySound sArtReact(2) : promoReact(6)=1
  EndIf
  If negTim>1175 And negTim<1375
   Speak(6,2) : DrawBand(nomChar(nomWinner),200,y+10)
   OutlineStraight(ArtistName$(nomChar(nomWinner))+" for '"+nomTitle$(nomWinner)+"'!",240,y+12,50,50,50,250,Rnd(130,200),0)
   If promoReact(7)=0 Then PlaySound sPopReact(5) : PlaySound sArtReact(5) : promoReact(7)=1
  EndIf
  If negTim>1400 Then negStage=1 : negTim=0
 EndIf
 ;BEST ARTIST INTRO
 If negStage=0 And negTopic=3
  If negTim>25 And negTim<325
   Speak(6,-1)
   Outline("Hello! I'm "+charName$(pChar(6))+" from "+labName$(charLabel(pChar(6)))+",",x,y,50,50,50,250,250,250)
   Outline("and i'm here to present the award for 'Best Artist'...",x,y+35,50,50,50,250,250,250)
   If negTim>50 And promoReact(1)=0 Then PlaySound sWelcome : promoReact(1)=1
  EndIf
  If negTim>350 And negTim<450
   Speak(6,-1)
   Outline("The nominations are:",x,y+12,50,50,50,250,250,250)
  EndIf
  ;nominations
  For cyc=1 To 4
   timey=350+(cyc*125)
   If negTim>timey And negTim<timey+100
    Speak(6,-1) : DrawBand(nomChar(cyc),200,y+10)
    OutlineStraight(ArtistName$(nomChar(cyc))+" of "+labName$(charLabel(nomChar(cyc)))+"...",240,y+12,50,50,50,250,250,250)
    If negTim>timey+10 And promoReact(cyc+1)=0 Then PlaySound sPopReact(Rnd(1,5)) : PlaySound sArtReact(3) : promoReact(cyc+1)=1
   EndIf
  Next 
  ;winner!
  If negTim>975 And negTim<1125
   Speak(6,1)
   Outline("And the winner is...",x,y+12,50,50,50,250,250,250)
   If negTim>1025 And promoReact(6)=0 Then PlaySound sArtReact(2) : promoReact(6)=1
  EndIf
  If negTim>1175 And negTim<1375
   Speak(6,2) : DrawBand(nomChar(nomWinner),200,y+10)
   OutlineStraight(ArtistName$(nomChar(nomWinner))+" of "+labName$(charLabel(nomChar(nomWinner)))+"!",240,y+12,50,50,50,250,Rnd(130,200),0)
   If promoReact(7)=0 Then PlaySound sPopReact(5) : PlaySound sArtReact(5) : promoReact(7)=1
  EndIf
  If negTim>1400 Then negStage=1 : negTim=0
 EndIf
 ;ACCEPTANCE SPEECHES
 If negStage=2
  c=GetContext(nomChar(nomWinner))
  ;thank label
  If nomSpeech=1 And negTim>25 And negTim<325
   Speak(1,2) : lab=charLabel(nomChar(nomWinner))
   Outline("This is a great honour, thank you! "+We$(c)+"'d like to thank",x,y,50,50,50,250,250,250)
   Outline(charName$(labOwner(lab))+" and everybody else at "+labName$(lab)+"...",x,y+35,50,50,50,250,250,250)
   If negTim>50 And promoReact(8)=0 Then PlaySound sWelcome : promoReact(8)=1
  EndIf
  ;thank friend
  If nomSpeech=2 And negTim>25 And negTim<325
   Speak(1,2) : char=nomChar(nomWinner) : g=GetGender(charFriend(char))
   Outline("This is a great honour, thank you! I'd like to thank my good",x,y,50,50,50,250,250,250)
   Outline("friend, "+charName$(charFriend(char))+", for "+Lower$(His$(g))+" inspiration and support...",x,y+35,50,50,50,250,250,250)
   If negTim>50 And promoReact(8)=0 Then PlaySound sWelcome : promoReact(8)=1
  EndIf
  ;taunt enemy
  If nomSpeech=3 And negTim>25 And negTim<325
   Speak(1,0) : char=nomChar(nomWinner) : g=GetGender(charEnemy(char))
   Outline("Thank you! This award goes out to '"+charName$(charEnemy(char))+"'.",x,y,50,50,50,250,250,250)
   Outline("Proving you wrong is "+Lower$(Our$(c))+" greatest inspiration, bitch!",x,y+35,50,50,50,250,250,250)
   If negTim>50 And promoReact(8)=0 Then PlaySound sPopReact(1) : PlaySound sArtReact(1) : promoReact(8)=1
  EndIf
 EndIf
 ;cursor 
 DrawImage gCursor,MouseX()+10,MouseY()+9

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then GetShot()

Wend
;restore theme
PlaySound sMenuGo
Loader("Please Wait","Preparing to leave...")
If negTopic=3
 StopChannel chCrowd
 LoopSound sTheme
 chSong=PlaySound(sTheme)
 ChannelVolume chSong,1
EndIf
;free entities
ChannelVolume chSong,1	
FreeEntity world
FreeEntity wPodium
FreeEntity cam 
FreeEntity camPivot
FreeEntity light
For cyc=1 To no_plays
 If pChar(cyc)>0 Then FreeEntity p(cyc)
Next
;winning effects
winner=nomChar(nomWinner)
For count=1 To labSize(charLabel(winner))
 char=labRoster(charLabel(winner),count)
 If charBand(char)=winner 
  charPop(char)=charPop(char)+Rnd(1,5)
  charRep(char)=charPop(char)+Rnd(1,5)
  charHap(char)=charPop(char)+Rnd(1,10)
 EndIf
Next
;affect material value
release=albumRelease(slot,gamAlbum(slot))
If release>0 And winner=gamStar(slot)
 songValue(slot,gamAlbum(slot),release)=songValue(slot,gamAlbum(slot),release)+5
 albumValue(slot,gamAlbum(slot))=albumValue(slot,gamAlbum(slot))+5
EndIf
;clock award count
If winner=gamStar(slot) Then gamAwards(slot)=gamAwards(slot)+1
;proceed
SaveWorld()
SaveChars()
SaveProgress()
screen=9
End Function

;DRAW BAND PREVIEW
Function DrawBand(band,x,y)
 spot=1
 ;find bandmates
 For count=1 To labSize(charLabel(band))
  char=labRoster(charLabel(band),count)
  If charBand(char)=band And char<>charBand(char) And spot<5
   spot=spot+1
   If spot=5 Then DrawImage charPhoto(char),x+32,y-2
   If spot=4 Then DrawImage charPhoto(char),x-32,y-2
   If spot=3 Then DrawImage charPhoto(char),x+17,y-1
   If spot=2 Then DrawImage charPhoto(char),x-17,y-1     
  EndIf
 Next
 ;draw leader
 DrawImage charPhoto(band),x,y
End Function