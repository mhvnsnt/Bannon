;//////////////////////////////////////////////////////////////////////////////
;----------------------------- POPSCENE 2: CHARTS -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;------------------------------------------------------------------------------
;////////////////////////////// 28. CHARTS ////////////////////////////////////
;------------------------------------------------------------------------------
Function Charts()
;store old positions
For count=1 To 20
 chartOldList(count)=chartList(count)
 chartList(count)=0
Next
For count=1 To 50
 chartOldRank(count)=chartRank(count)
 chartRank(count)=0
Next
;find rankings
For cyc=1 To 20
 hi=0 : leader=0
 For count=1 To 50
  If chartSales(count)>hi And chartRank(count)=0 Then hi=chartSales(count) : leader=count 
 Next
 chartList(cyc)=leader : chartRank(leader)=cyc
Next
ProduceSound(0,sArtReact(3),0,0.5)
;frame ratings
timer=CreateTimer(30)
;MAIN LOOP
go=0 : gotim=0 : keytim=10 : page=0
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 If KeyDown(1) Or MouseDown(1) 
	  If keytim=0 And gotim<chartTim(1) Then gotim=gotim+20 : keytim=5 ;: PlaySound sMenuSelect 
	  If page=0 And gotim>chartTim(11)+20 Then page=1 : gotim=0 : PlaySound sMenuGo : keytim=10
	  If page=1 And gotim>chartTim(1)+40 And keytim=0 Then go=1
	 EndIf
	EndIf
	;reactions
	For count=1 To 20
	 If (count=<10 And page=1) Or (count=>11 And page=0)
	  If gotim=chartTim(count) 
	   PlaySound sMenuBrowse
	   If count>3
	    If chartChar(chartList(count))=gamChar
	     If chartRank(chartList(count))=<chartOldRank(chartList(count))
	      ProduceSound(0,sPopReact(3),0,0.25) ;player climbs
	     Else
	      ProduceSound(0,sPopReact(2),0,0.25) ;player falls
	     EndIf
	    Else
	     If chartOldRank(chartList(count))=0 Then ProduceSound(0,sPopReact(2+page),0,0.25) ;new entry
	    EndIf
	   EndIf 
	   If count=3 Then ProduceSound(0,sPopReact(3),0,0.5) ;#3
	   If count=2 Then ProduceSound(0,sPopReact(4),0,0.5) ;#2
	   If count=1 Then ProduceSound(0,sPopReact(5),0,0.5) ;#1
	  EndIf
	 EndIf
	Next
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(60)
 ;rankings
 x=400 : y=145
 If page=0 Then range1=11 : range2=20
 If page=1 Then range1=1 : range2=10
 For count=range1 To range2
  cyc=chartList(count)
  If gotim>chartTim(count) 
   ;photo
   If chartChar(cyc)=gamChar Then DrawImage gTrackHighlight,rX#(x),rY#(y)
   If count=1
    DrawImage charPhoto(chartChar(cyc)),rX#(x)-240,rY#(y)-40 
   Else
    reveal=(64-PortraitHead#(chartChar(cyc)))+10
    DrawImageRect charPhoto(chartChar(cyc)),rX#(x)-240,(rY#(y)+10)+(64-reveal),0,0,76,reveal
   EndIf
   ;rank
   SetFont fontNews(5)
   If count=1 Then SetFont fontNews(9) 
   If count=>10 Then SetFont fontNews(4) 
   r=255 : g=255 : b=255
   If chartChar(cyc)=gamChar Then r=255 : g=Rnd(150,225) : b=100
   Outline(count+".",rX#(x)-215,rY#(y),0,0,0,r,g,b)
   ;label
   ;SqueezeFont(fedName$(charFed(chartChar(cyc))),125,18)
   SetFont font(1)
   OutlineStraight(fedName$(charFed(chartChar(cyc))),rX#(x)-195,rY#(y)+8,85,85,85,85,85,85)
   ;artist
   If charBand(chartChar(cyc))>0 Then namer$=charBandName$(charBand(chartChar(cyc))) Else namer$=charName$(chartChar(cyc))
   SqueezeFont(namer$,150,18)
   OutlineStraight(namer$,rX#(x)-195,rY#(y)-6,240,240,240,0,0,200)
   ;song
   SqueezeFont("'"+chartTitle$(cyc)+"'",125,18)
   Outline("'"+chartTitle$(cyc)+"'",rX#(x)+45,rY#(y)-1,100,100,100,250,240,130)
   ;sales
   SetFont fontStat(2)
   Outline(GetFigure$(chartSales(cyc)),rX#(x)+180,rY#(y)-6,25,50,25,130,230,130)
   SetFont font(0)
   Outline("copies sold",rX#(x)+180,rY#(y)+8,25,50,25,25,50,25)
   ;progress
   If chartOldRank(cyc)>0 
    If chartRank(cyc)=chartOldRank(cyc) Then DrawImage gChartStatic,rX#(x)+240,rY#(y)
    If chartRank(cyc)<chartOldRank(cyc) Then DrawImage gChartUp,rX#(x)+240,rY#(y)
    If chartRank(cyc)>chartOldRank(cyc) Then DrawImage gChartDown,rX#(x)+240,rY#(y) 
   Else 
    DrawImage gChartNew,rX#(x)+240,rY#(y)
   EndIf
  EndIf
  y=y+42
 Next 
 ;prompt 
 If gotim>200
  SetFont font(3)
  Outline(">>> CLICK TO PROCEED >>>",rX#(400),rY#(570),100,100,100,255,255,255)
 EndIf
 ;cursor
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;proceed to news
PlaySound sMenuGo
FreeTimer timer
If albumRelease(gamAlbum)>0 And gamSales>0 Then screen=30 : Finances(1)
fed=1 : screen=23
End Function

;------------------------------------------------------------------------------
;///////////////////////////// 30. FINANCES ///////////////////////////////////
;------------------------------------------------------------------------------
Function Finances(task)
;calculate cast
For cyc=1 To 5
 pChar(cyc)=0
Next
spot=1 : pChar(spot)=gamChar
For cyc=1 To 5
 char=charRoster(gamChar,cyc)
 If char>0 And char<>gamChar Then spot=spot+1 : pChar(spot)=char
Next
;reset earnings
For count=0 To 6
 If task<>3 Or count>0 Then gamIncome(count)=0
 gamIncomePaid(count)=0
Next
;calculate prices
gamPrice=0
If task=1
 If albumRelease(gamAlbum)=99 Then gamPrice=CountSongs(gamAlbum) Else gamPrice=2
EndIf
If no_songs<1 Then no_songs=1
If task=2 Then gamPrice=no_songs*5
;calculate income
If task=1 Then gamIncome(0)=gamSales*gamPrice ;music sales
If task=2 Then gamIncome(0)=gamAttendance(gamDate)*gamPrice ;ticket sales
gamIncome(0)=RoundOff(gamIncome(0),100)
;divide income
gamIncome(1)=Int(PercentOf#(gamIncome(0),charRoyalties(gamChar,task)))
For cyc=2 To 5 
 If pChar(cyc)>0 Then gamIncome(cyc)=Int(PercentOf#(gamIncome(1),charRoyalties(pChar(cyc),task)))
Next
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
go=0 : gotim=0 : keytim=10 : foc=0
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 If KeyDown(1) Or MouseDown(1) 
	  If foc=7 Then go=1
     EndIf	
	EndIf
	
	;INCOME DISTRIBUTION
	If gotim>20 And keytim=0
	 For cyc=0 To 6
	  If foc=cyc And keytim=0
	   If gamIncomePaid(foc)=gamIncome(foc) 
	    If gamIncome(foc)=0 Then PlaySound sMenuSelect Else PlaySound sCash 
	    foc=foc+1 : keytim=20	
	    If foc=6 Then gamIncome(6)=gamIncome(1)   
	   Else
	    PlaySound sMenuBrowse : keytim=2
	    changer=PursueFigure(gamIncomePaid(foc),gamIncome(foc))
	    gamIncomePaid(foc)=gamIncomePaid(foc)+changer
	    If foc=1 Then gamIncomePaid(0)=gamIncomePaid(0)-changer
	    If foc=>2 And foc=<5 Then gamIncomePaid(1)=gamIncomePaid(1)-changer
	    If foc=6 Then gamBank=gamBank+changer
	   EndIf
	  EndIf
	 Next 
	EndIf
	;speed up
	If gotim>20 And foc<7 And keytim>0
	 If KeyDown(1) Or MouseDown(1) Then keytim=keytim/2
	EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(60)
 ;profiles
 If foc=>1 And foc=<5 
  If pChar(foc)>0 Then DrawProfile(pChar(foc))
 Else 
  DrawBandProfile(gamChar)
 EndIf
 ;DESCRIBE INCOME
 ;music sales
 If task=1
  If albumRelease(gamAlbum)=99 Then header$="Album Sales:" Else header$="Single Sales:"
  seller$=GetFigure$(gamSales)+" x $"+gamPrice
 EndIf
 ;ticket sales
 If task=2
  header$="Ticket Sales:"
  seller$=GetFigure$(gamAttendance(gamDate))+" x $"+gamPrice
 EndIf
 ;endorsements
 If task=3
  header$="Endorsements:"
  seller$="$"+GetFigure$(gamIncome(0))
 EndIf
 ;display
 y=165
 If foc=<1
  DrawOption(-1,rX#(400),rY#(y),header$,seller$)
 Else
  DrawOption(0,rX#(400),rY#(y),header$,seller$)
 EndIf
 DrawImage gRoyalties(task),rX#(400),rY#(y)-1
 ;magic number
 SetFont font(6)
 If foc=<1 
  Outline("$"+GetFigure$(gamIncomePaid(0)),rX#(400),rY#(y)+25,50,40,30,250,200,100)
 Else
  Outline("$"+GetFigure$(gamIncomePaid(0)),rX#(400),rY#(y)+25,100,100,100,250,225,125)
 EndIf
 ;CHARACTER BOXES
 pX#(1)=rX#(400) : pY#(1)=rY#(335)
 pX#(2)=rX#(125) : pY#(2)=rY#(430)
 pX#(3)=rX#(280) : pY#(3)=rY#(490)
 pX#(4)=rX#(520) : pY#(4)=rY#(490)
 pX#(5)=rX#(675) : pY#(5)=rY#(430)
 For cyc=1 To 5
  ;highlight line
  If cyc=1
   If foc=1 Then DrawLine(rX#(400),rY#(200),pX#(1),pY#(1),255,200,100)
   If foc>1 And foc=<5 Then DrawLine(pX#(1),pY#(1),pX#(foc),pY#(foc),255,200,100) 
   If foc=6 Then DrawLine(pX#(1),pY#(1),rX#(600),rY#(34)+76,255,200,100)
  EndIf
  ;name box
  If foc=cyc Or (cyc=1 And foc=>2 And foc=<6) Then highlight=1 Else highlight=0
  If highlight=1 Then DrawImage gMenu(1),pX#(cyc),pY#(cyc) Else DrawImage gMenu(2),pX#(cyc),pY#(cyc)
  If pChar(cyc)>0 
   SqueezeFont(charName$(pChar(cyc)),165,18)
   If highlight=1 Then Outline(charName$(pChar(cyc)),pX#(cyc),pY#(cyc)-1,150,150,150,0,0,175)
   If highlight=0 Then Outline(charName$(pChar(cyc)),pX#(cyc),pY#(cyc)-1,100,100,100,0,0,75)
   DrawImage charPhoto(pChar(cyc)),pX#(cyc),pY#(cyc)-70
   ;If charVacant(pChar(cyc))>0 Then DrawVacancy(pChar(cyc),pX#(cyc),pY#(cyc)) ;vacancy
   ;finances
   If cyc=<foc
    SetFont font(2)
    If highlight=1
     namer$=charRoyalties(pChar(cyc),task)+"% ="
     OutlineStraight(namer$,(pX#(cyc)-9)-StringWidth(namer$),pY#(cyc)+20,50,100,50,150,225,150)
     OutlineStraight("$"+GetFigure$(gamIncomePaid(cyc)),pX#(cyc)-5,pY#(cyc)+20,50,40,30,250,200,100)
    Else
     namer$=charRoyalties(pChar(cyc),task)+"% ="
     OutlineStraight(namer$,(pX#(cyc)-9)-StringWidth(namer$),pY#(cyc)+20,180,180,180,80,120,80)
     OutlineStraight("$"+GetFigure$(gamIncomePaid(cyc)),pX#(cyc)-5,pY#(cyc)+20,100,100,100,250,225,125)
    EndIf
   EndIf
  Else
   SqueezeFont("EMPTY",165,18)
   If highlight=1 Then Outline("EMPTY",pX#(cyc),pY#(cyc)-1,150,150,150,0,0,175)
   If highlight=0 Then Outline("EMPTY",pX#(cyc),pY#(cyc)-1,100,100,100,0,0,75)
  EndIf
 Next
 ;prompt
 If foc=7 
  SetFont font(3)
  Outline(">>> CLICK TO PROCEED >>>",400,570,100,100,100,255,255,255)
 EndIf
 ;cursor
 DrawImage gCursor,MouseX(),MouseY()

 Flip 
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
PlaySound sMenuGo
FreeTimer timer
gamIncome(0)=0
SaveProgress(slot)
End Function

;----------------------------------------------------------------------
;////////////////////////// 29. DATABASE //////////////////////////////
;----------------------------------------------------------------------
Function Database()
;initiate list
fed=0 : page=1
GetRankings(page)
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=3 : oldfoc=foc
go=0 : gotim=0 : keytim=10
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>50 Then flashTim=0 
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 ;quit
	 If KeyDown(1) Then go=-1 
	 ;proceed
	 If MouseDown(1) And foc=3 Then go=-1
	EndIf
	;hotspots
	foc=0 
	If MouseX()>rX#(400)-100 And MouseX()<rX#(400)+100 And MouseY()>rY#(60)-45 And MouseY()<rY#(60)+45 Then foc=1
	If MouseX()>rX#(100) And MouseX()<rX#(700) And MouseY()>rY#(115) And MouseY()<rY#(525) Then foc=2 
	
	;CONFIGURE 
	oldPage=page : oldFed=fed
	If gotim>20 And keytim=0
	 ;change label
	 If MouseDown(2) And foc=1 Then fed=fed-1 : PlaySound sMenuBrowse : keytim=8 
	 If MouseDown(1) And foc=1 Then fed=fed+1 : PlaySound sMenuBrowse : keytim=8   
	 ;change category
	 If MouseDown(2) And foc=2 Then page=page-1 : PlaySound sMenuBrowse : keytim=5
	 If MouseDown(1) And foc=2 Then page=page+1 : PlaySound sMenuBrowse : keytim=5  
	EndIf
	;limits
	If page<1 Then page=18
	If page>18 Then page=1
	If fed<0 Then fed=5
	If fed>5 Then fed=0 
    ;update list
	If fed<>oldFed Or page<>oldPage 
	 GetRankings(page)
    EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 If fed>0
  DrawImage gLabel(fed),rX#(400),rY#(60)
 Else
  DrawImage gLogo(2),rX#(400),rY#(60)
 EndIf
 ;RANKINGS
 x=165 : y=173
 For count=1 To 10
  char=fedRank(fed,count)
  ;photo
  photoChar=char
  If photoChar>0
   If count=1
    DrawImage charPhoto(photoChar),rX#(x),rY#(y)-40 
   Else
    reveal=(64-PortraitHead#(photoChar))+10
    DrawImageRect charPhoto(photoChar),rX#(x),(rY#(y)+10)+(64-reveal),0,0,76,reveal
   EndIf
  EndIf
  ;position
  rank=count
  SetFont fontNews(5)
  If char>0 And rank=1 Then SetFont fontNews(9) 
  If char>0 And rank=10 Then SetFont fontNews(4) 
  r=255 : g=255 : b=255
  If charBand(char)=gamChar And page<>16 Then r=255 : g=Rnd(175,250) : b=130
  If rank>0 And char>0 
   Outline(rank+".",rX#(x+35),rY#(y),0,0,0,r,g,b)
  Else
   Outline("-",rX#(x+35),rY#(y),0,0,0,r,g,b)
  EndIf
  ;name
  r=0 : g=0 : b=200 : outR=200 : outG=200 : outB=200
  If charBand(char)=gamChar And page<>16 Then r=255 : g=Rnd(175,250) : b=130 : outR=50 : outG=50 : outB=50
  If char>0 Then namer$=charName$(char) Else namer$=""
  SqueezeFont(namer$,150,18)
  OutlineStraight(namer$,rX#(x+55),rY#(y)+1,outR,outG,outB,r,g,b)
  ;label
  r=85 : g=85 : b=85 : outR=85 : outG=85 : outB=85
  If charBand(char)=gamChar And page<>16 Then r=255 : g=Rnd(175,250) : b=130 : outR=50 : outG=50 : outB=50
  If char>0 Then namer$=fedName$(charFed(char)) Else namer$=""
  SqueezeFont(namer$,100,15)
  Outline(namer$,rX#(x+295),rY#(y)+1,outR,outG,outB,r,g,b)
  ;value
  SetFont fontNews(4)
  If page=12 Or (page=>16 And page=<18) Then SetFont fontNews(3)
  If page=1 Then namer$=charPopularity(char)+"%" : header$="Most Popular Artists"
  If page=2 Then namer$=charReputation(char)+"%" : header$="Most Reputable Artists"
  If page=3 Then namer$=charAttitude(char)+"%" : header$="Most Reliable Artists"
  If page=4 Then namer$=charHappiness(char)+"%" : header$="Happiest Artists"
  If page=5 Then namer$=charProduce(char)+"%" : header$="Best Producers"
  If page=6 Then namer$=charWriting(char)+"%" : header$="Best Writers"
  If page=7 Then namer$=charPerform(char)+"%" : header$="Best Performers"
  If page=8 Then namer$=charTalent(char)+"%" : header$="Most Talented Artists"
  If page=9 Then namer$=AverageStats(char)+"%" : header$="Best Overall Artists"
  If page=10 Then namer$=charAge(char)+"yrs" : header$="Youngest Artists"
  If page=11 Then namer$=charAge(char)+"yrs" : header$="Oldest Artists"
  If page=12 Then namer$=charContract(char)+" Weeks" : header$="Most Committed Artists"
  If page=13 Then namer$=charRoyalties(char,1)+"%" : header$="Best Music Royalties"
  If page=14 Then namer$=charRoyalties(char,2)+"%" : header$="Best Ticket Royalties"
  If page=15 Then namer$=charRoyalties(char,3)+"%" : header$="Best Endorsement Royalties"   
  If page=16 Then namer$=charExperience(char,0)+" Weeks" : header$="Most Employed Artists"
  If page=17 
   namer$=CountRelationships(char,1)+" Friends" : header$="Most Sociable Artists"   
  EndIf
  If page=18 
   namer$=CountRelationships(char,-1)+" Enemies" : header$="Most Hostile Artists" 
  EndIf
  If char=0 Then namer$=""
  r=130 : g=230 : b=130
  If charBand(char)=gamChar And page<>16 Then r=255 : g=Rnd(175,250) : b=130
  Outline(namer$,rX#(x+440),rY#(y),25,50,25,r,g,b)
  y=y+37
 Next 
 ;header
 SetFont fontNews(4)
 Outline(header$+":",rX#(400),rY#(130),50,35,20,250,230,110)
 ;options
 DrawOption(3,rX#(400),rY#(560),"<<< EXIT <<<","")
 ;advice
 ;SetFont font(1)
 ;If foc=1 And flashTim>15
  ;Outline("CLICK TO BROWSE",rX#(400)-160,rY#(60)-10,0,0,0,255,255,255)
  ;Outline("LABELS",rX#(400)-160,rY#(60)+10,0,0,0,255,255,255) 
  ;Outline("CLICK TO BROWSE",rX#(400)+160,rY#(60)-10,0,0,0,255,255,255)
  ;Outline("LABELS",rX#(400)+160,rY#(60)+10,0,0,0,255,255,255) 
 ;EndIf
 ;If foc=2 And flashTim>15
  ;Outline("CLICK TO BROWSE",rX#(80),rY#(320)-10,0,0,0,255,255,255)
  ;Outline("CATEGORIES",rX#(80),rY#(320)+10,0,0,0,255,255,255) 
  ;Outline("CLICK TO BROWSE",rX#(720),rY#(320)-10,0,0,0,255,255,255)
  ;Outline("CATEGORIES",rX#(720),rY#(320)+10,0,0,0,255,255,255) 
 ;EndIf
 ;cursor 
 If foc<>oldfoc
  If foc=3 Then PlaySound sMenuSelect
  oldfoc=foc 
 EndIf
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
FreeTimer timer
screen=20
End Function

;----------------------------------------------------------------------
;///////////////////// 25. RETIREMENT SUMMARY /////////////////////////
;----------------------------------------------------------------------
Function Retirement()
;get working values
hiWealth(0)=gamBank
hiPopularity(0)=charPopularity(gamChar)
hiReputation(0)=charReputation(gamChar)
hiExperience(0)=CountExperience(gamChar,0)
;newpaper identity
eNewspaper(no_events)=Rnd(1,1)
eBackground(no_events)=Rnd(1,12)
eAdvert(no_events,1)=Rnd(1,9)
Repeat
 eAdvert(no_events,2)=Rnd(1,9)
Until eAdvert(no_events,2)<>eAdvert(no_events,1)
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
go=0 : gotim=-10 : keytim=0
While go=0
 
 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;PORTAL
    gotim=gotim+1
	If gotim>100 
	 If KeyDown(1) Or MouseDown(1) Then go=1
	EndIf 
	;reaction
	If gotim=0 
	 PlaySound sPaper
	 If hiWealth(0)<10000 Then PlaySound sPopReact(1)
	 If hiWealth(0)=>10000 And hiWealth(0)<100000 Then PlaySound sPopReact(2)
	 If hiWealth(0)=>100000 And hiWealth(0)<500000 Then PlaySound sPopReact(3)
	 If hiWealth(0)=>500000 And hiWealth(0)<1000000 Then PlaySound sPopReact(4)
	 If hiWealth(0)=>1000000 Then PlaySound sPopReact(5)
	EndIf
	
 UpdateWorld
 Next 
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)  
 DrawImage gLogo(2),rX#(400),rY#(60)  
 ;show profiles
 If gotim>10 Then DrawBandProfile(gamChar)
 ;CONSTRUCT NEWSPAPER
 If gotim>0
  ;images
  x=rX#(400) : y=rY#(370)
  DrawImage gNewspaper,x,y
  DrawImage gNewsIdentity(1),x-158,y-165
  DrawImage gNewsAdvert(1),x+42,y-165
  DrawImage gNewsAdvert(2),x+201,y-165
  DrawImage gNewsScene(1),x+146,y+40 
  DrawImage charPhoto(gamChar),x+145,y+34
  ;small print
  SetFont fontNews(0) : Color 110,110,110
  Text x-268,y-107,"The Nation's #1 Newspaper",0,1
  Text x+40,y-107,DescribeDate$(gamDate,gamYear),1,1
  Text x+235,y-107,"50 Cents",0,1
  ;headline
  SetFont fontNews(10) : Color 0,0,0
  Text x+5,y-63,"GAME OVER",1,1
  ;career summary
  g=GetGender(gamChar)
  SetFont fontNews(3) : Color 0,0,0
  Text x+5,y+138,"After "+hiExperience(0)+" weeks, "+charName$(gamChar)+" has retired from",1,1
  Text x+5,y+166,"the music business with a fortune of $"+GetFigure$(hiWealth(0))+"...",1,1
  ;prompt
  If gotim>100
   SetFont font(2)
   Outline(">>> PRESS ANY COMMAND TO PROCEED >>>",x,y+210,130,130,130,255,255,255)
  EndIf
 EndIf
 ;cursor
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
Loader("Please Wait","Saving Career")
PlaySound sMenuGo
FreeTimer timer
;find hall of fame slot
hiInduct=0
For cyc=1 To 10
 If hiChar(cyc)=0 Then hiInduct=cyc
Next
If hiInduct=0
 hi=999999999 : loser=0
 For cyc=1 To 10
  If hiWealth(cyc)<hi Then hi=hiWealth(cyc) : loser=cyc
 Next
 hiInduct=loser
EndIf
;transfer details
If hiInduct>0
 hiChar(hiInduct)=gamChar
 hiName$(hiInduct)=charName$(gamChar)
 hiPhoto(hiInduct)=charPhoto(gamChar)
 hiPhotoHeight#(hiInduct)=PortraitHead#(gamChar)
 hiPhotoR(hiInduct)=charPhotoR(gamChar)
 hiPhotoG(hiInduct)=charPhotoG(gamChar)
 hiPhotoB(hiInduct)=charPhotoB(gamChar)
 MaskImage hiPhoto(hiInduct),hiPhotoR(hiInduct),hiPhotoG(hiInduct),hiPhotoB(hiInduct)
 SaveImage(hiPhoto(hiInduct),"Data/Hall Of Fame/Photo"+Dig$(hiInduct,10)+".bmp")
 hiWealth(hiInduct)=hiWealth(0)
 hiPopularity(hiInduct)=hiPopularity(0)
 hiReputation(hiInduct)=hiReputation(0)
 hiExperience(hiInduct)=hiExperience(0)
 hiFed(hiInduct)=charFed(gamChar) 
EndIf
;move to independent pool
;If charFed(gamChar)=<5 Then MoveChar(gamChar,6)
slotActive(slot)=0
hiChar(0)=0
SaveUniverse()
;proceed
screen=26
End Function

;----------------------------------------------------------------------
;/////////////////////// 26. HALL OF FAME /////////////////////////////
;----------------------------------------------------------------------
Function HallOfFame()
;initiate list
If hiInduct>0 Then PlaySound sArtReact(4)
CareerRankings(1)
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=3 : oldfoc=foc : page=1
go=0 : gotim=0 : keytim=10
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;counters
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>30 Then flashTim=0 
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 
	 ;quit
	 If KeyDown(1) Then go=-1 
	 ;proceed
	 If MouseDown(1) And foc=3 Then go=-1
	EndIf
	  
	;CONFIGURE 
	oldPage=page
	If gotim>20 And keytim=0
	 ;change category
	 mousy=0
	 If MouseX()>rX#(100) And MouseX()<rX#(700) And MouseY()>rY#(115) And MouseY()<rY#(525) Then mousy=1
	 If mousy=1 And MouseDown(2) And foc=0 Then page=page-1 : PlaySound sMenuBrowse : keytim=6 
	 If mousy=1 And MouseDown(1) And foc=0 Then page=page+1 : PlaySound sMenuBrowse : keytim=6  
	 ;reset entries
	 If KeyDown(29) And KeyDown(19)
	  Loader("Please Wait","Populating List")
	  PlaySound sTrash : keytim=10 
	  For count=1 To 10
       hiChar(count)=Rnd(1,no_chars)
       hiName$(count)=charName$(hiChar(count))
       hiPhoto(count)=charPhoto(hiChar(count))
 	   hiPhotoHeight#(count)=PortraitHead#(hiChar(count))
 	   hiPhotoR(count)=charPhotoR(hiChar(count))
 	   hiPhotoG(count)=charPhotoG(hiChar(count))
 	   hiPhotoB(count)=charPhotoB(hiChar(count))
 	   MaskImage hiPhoto(count),hiPhotoR(count),hiPhotoG(count),hiPhotoB(count)
 	   SaveImage(hiPhoto(count),"Data/Hall Of Fame/Photo"+Dig$(count,10)+".bmp")     
       hiWealth(count)=count*1000
       hiPopularity(count)=count*5
       hiReputation(count)=count*5
       hiExperience(count)=count
       hiFed(count)=charFed(hiChar(count))
      Next 
      CareerRankings(page)
	 EndIf
	EndIf
	;limits
	If page<1 Then page=4
	If page>4 Then page=1
    ;update list
	If page<>oldPage 
	 CareerRankings(page)
    EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(60)
 ;RANKINGS
 x=165 : y=173
 For count=1 To 10
  cyc=hiRank(count)
  ;photo
  If hiPhoto(cyc)>0
   If count=1
    DrawImage hiPhoto(cyc),rX#(x),rY#(y)-40 
   Else
    reveal=(64-hiPhotoHeight#(cyc))+10
    DrawImageRect hiPhoto(cyc),rX#(x),(rY#(y)+10)+(64-reveal),0,0,76,reveal
   EndIf
  EndIf
  ;position
  SetFont fontNews(5)
  If hiChar(cyc)>0 And count=1 Then SetFont fontNews(9) 
  If hiChar(cyc)>0 And count=10 Then SetFont fontNews(4) 
  r=255 : g=255 : b=255
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(175,250) : b=130
  If hiChar(cyc)>0 Then Outline(count+".",rX#(x+35),rY#(y),0,0,0,r,g,b)
  If hiChar(cyc)=0 Then Outline("-",rX#(x+35),rY#(y),0,0,0,r,g,b)
  ;name
  r=0 : g=0 : b=200 : outR=200 : outG=200 : outB=200
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(175,250) : b=130 : outR=50 : outG=50 : outB=50
  If hiChar(cyc)>0 Then namer$=hiName$(cyc) Else namer$=""
  SqueezeFont(namer$,150,18)
  OutlineStraight(namer$,rX#(x+55),rY#(y),outR,outG,outB,r,g,b)
  ;promotion
  r=85 : g=85 : b=85 : outR=85 : outG=85 : outB=85
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(175,250) : b=130 : outR=50 : outG=50 : outB=50
  If hiChar(cyc)>0 Then namer$=fedName$(hiFed(cyc)) Else namer$=""
  SqueezeFont(namer$,100,15)
  Outline(namer$,rX#(x+295),rY#(y),outR,outG,outB,r,g,b)
  ;value
  SetFont fontNews(4)
  If page=1 Or page=4 Then SetFont fontNews(3)
  If page=1 Then namer$="$"+GetFigure$(hiWealth(cyc)) : header$="Wealthiest Careers:"
  If page=2 Then namer$=hiPopularity(cyc)+"%" : header$="Most Popular Careers:"
  If page=3 Then namer$=hiReputation(cyc)+"%" : header$="Most Reputable Careers:"
  If page=4 Then namer$=hiExperience(cyc)+" Weeks" : header$="Longest Careers:"
  If hiChar(cyc)=0 Then namer$=""
  r=130 : g=230 : b=130 
  If hiInduct>0 And cyc=hiInduct Then r=255 : g=Rnd(175,250) : b=130
  Outline(namer$,rX#(x+440),rY#(y),25,50,25,r,g,b)
  y=y+37
 Next 
 ;header
 SetFont fontNews(4)
 Outline(header$,rX#(400),rY#(130),50,35,20,250,230,110)
 ;options
 foc=0
 DrawOption(3,rX#(400),rY#(560),"<<< EXIT <<<","")
 ;advice
 ;SetFont font(1)
 ;If foc=1 And flashTim>15
  ;Outline("CLICK TO BROWSE",rX#(80),rY#(320)-10,0,0,0,255,255,255)
  ;Outline("CATEGORIES",rX#(80),rY#(320)+10,0,0,0,255,255,255) 
  ;Outline("CLICK TO BROWSE",rX#(720),rY#(320)-10,0,0,0,255,255,255)
  ;Outline("CATEGORIES",rX#(720),rY#(320)+10,0,0,0,255,255,255) 
 ;EndIf
 ;cursor 
 If foc<>oldfoc
  If foc=3 Then PlaySound sMenuSelect
  oldfoc=foc 
 EndIf
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
FreeTimer timer
screen=10
If hiInduct>0 Then screen=3
hiInduct=0
End Function

;/////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS ------------------------
;/////////////////////////////////////////////////////////////////

;GET CHARACTER RANKINGS
Function GetRankings(category)
 ;reset records
 For char=1 To no_chars
  charRanked(char)=0
  fedRank(fed,char)=0
 Next
 ;honour roster slots
 If category=0
  If fed=0
   slotter=0
   For promotion=1 To 6
    For count=1 To fedSize(promotion) 
     char=fedRoster(promotion,count)
     If screenAgenda<>1 Or fedLocked(promotion)=0
      slotter=slotter+1
      fedRank(fed,slotter)=char : charRanked(char)=slotter
     EndIf
    Next
   Next
  Else
   For count=1 To fedSize(fed)
    char=fedRoster(fed,count)
    fedRank(fed,count)=char : charRanked(char)=count
   Next
  EndIf
 EndIf
 ;rank according to character stats
 If category>0
  range=no_chars
  If fed>0 Then range=fedSize(fed)
  For finder=1 To range
   leader=0
   If category=10 Then hi=99 Else hi=0
   For char=1 To no_chars
    excluded=0
    If fed>0 And charFed(char)<>fed Then excluded=1
    If screen=29 And charFed(char)=6 Then excluded=1
    If category=>13 And category=<15 And fed=0 And charFed(char)=5 Then excluded=1
    If category=16 And char=gamChar Then excluded=1
    If excluded=0 And charRanked(char)=0
     If category=1 And charPopularity(char)>hi Then hi=charPopularity(char) : leader=char
     If category=2 And charReputation(char)>hi Then hi=charReputation(char) : leader=char
     If category=3 And charAttitude(char)>hi Then hi=charAttitude(char) : leader=char
     If category=4 And charHappiness(char)>hi Then hi=charHappiness(char) : leader=char
     If category=5 And charProduce(char)>hi Then hi=charProduce(char) : leader=char
     If category=6 And charWriting(char)>hi Then hi=charWriting(char) : leader=char
     If category=7 And charPerform(char)>hi Then hi=charPerform(char) : leader=char
     If category=8 And charTalent(char)>hi Then hi=charTalent(char) : leader=char   
     If category=9 And AverageStats(char)>hi Then hi=AverageStats(char) : leader=char 
     If category=10 And charAge(char)<hi Then hi=charAge(char) : leader=char
     If category=11 And charAge(char)>hi Then hi=charAge(char) : leader=char
     If category=12 And charContract(char)>hi Then hi=charContract(char) : leader=char
     If category=13 And charRoyalties(char,1)>hi Then hi=charRoyalties(char,1) : leader=char
     If category=14 And charRoyalties(char,2)>hi Then hi=charRoyalties(char,2) : leader=char
     If category=15 And charRoyalties(char,3)>hi Then hi=charRoyalties(char,3) : leader=char
     If category=16 And charExperience(char,0)>hi Then hi=charExperience(char,0) : leader=char
     If category=17
      value=CountRelationships(char,1)
      If value>hi Then hi=value : leader=char
     EndIf
     If category=18
      value=CountRelationships(char,-1)
      If value>hi Then hi=value : leader=char
     EndIf
    EndIf
   Next
   fedRank(fed,finder)=leader : charRanked(leader)=finder
  Next
 EndIf
End Function

;GET CAREER RANKINGS
Function CareerRankings(category)
 ;reset checkers
 For count=1 To 10
  hiRank(count)=0
 Next
 For count=1 To 10
  charRanked(count)=0
 Next
 ;find top 10
 For finder=1 To 10
  hi=-1 : leader=0
  For cyc=1 To 10
   If hiChar(cyc)>0 And charRanked(cyc)=0
    If category=1 And hiWealth(cyc)>hi Then hi=hiWealth(cyc) : leader=cyc
    If category=2 And hiPopularity(cyc)>hi Then hi=hiPopularity(cyc) : leader=cyc 
    If category=3 And hiReputation(cyc)>hi Then hi=hiReputation(cyc) : leader=cyc
    If category=4 And hiExperience(cyc)>hi Then hi=hiExperience(cyc) : leader=cyc
   EndIf
  Next
  hiRank(finder)=leader : charRanked(leader)=finder
 Next
End Function

;RANK LABELS
Function RankLabels()
 ;reset and clock previous
 For label=1 To 4
  fedOldList(label)=fedList(label)
  fedList(label)=0
  fedOldRanked(label)=fedRanked(label)
  fedRanked(label)=0
 Next
 ;update list
 For finder=1 To 4
  hi=0 : leader=0
  For label=1 To 4
   If fedPopularity(label)>hi And fedRanked(label)=0 Then leader=label : hi=fedPopularity(label)
  Next
  fedList(finder)=leader : fedRanked(leader)=finder
 Next
End Function

;CALCULATE SALES
Function CalculateSales(band,pop,art)
 sales=Int(PercentOf#(pop*AveragePopularity(band),fedPopularity(charFed(band))))
 sales=sales+Int(PercentOf#(art*AverageReputation(band),fedReputation(charFed(band)))/2)
 sales=sales*(sales/100)
 If charFed(band)=5 Then sales=sales/4
 Return sales
End Function