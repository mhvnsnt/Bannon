;//////////////////////////////////////////////////////////////////////////////
;--------------------------- POPSCENE 2: MENU SCREENS -------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;------------------------------- 2. OPTIONS -----------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function Options()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=8 : oldfoc=foc
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If MouseDown(1) And foc=8 Then go=-1
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;highlight option
	 If KeyDown(200) Or JoyYDir()=-1 Then foc=foc-1 : keytim=5
	 If KeyDown(208) Or JoyYDir()=1 Then foc=foc+1 : keytim=5 
	 ;search left
	 If KeyDown(203) Or JoyXDir()=-1 Or MouseDown(2)
	  If foc=1 Then optGameRes=optGameRes-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=2 Then optFog=optFog-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=3 Then optShadows=optShadows-1 : PlaySound sMenuBrowse : keytim=5
	  If foc=4 Then optCrowdAnim=optCrowdAnim-1 : PlaySound sMenuBrowse : keytim=5 
	  If foc=5 Then optEntourage=optEntourage-1 : PlaySound sMenuBrowse : keytim=5 
	  If foc=6 Then optMusicLoad=optMusicLoad-1 : PlaySound sMenuBrowse : keytim=5 
	  If foc=7 Then optGrid=optGrid-1 : PlaySound sMenuBrowse : keytim=5  
	 EndIf
	 ;search right
	 If KeyDown(205) Or JoyXDir()=1 Or MouseDown(1)
	  If foc=1 Then optGameRes=optGameRes+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=2 Then optFog=optFog+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=3 Then optShadows=optShadows+1 : PlaySound sMenuBrowse : keytim=5
	  If foc=4 Then optCrowdAnim=optCrowdAnim+1 : PlaySound sMenuBrowse : keytim=5 
	  If foc=5 Then optEntourage=optEntourage+1 : PlaySound sMenuBrowse : keytim=5 
	  If foc=6 Then optMusicLoad=optMusicLoad+1 : PlaySound sMenuBrowse : keytim=5 
	  If foc=7 Then optGrid=optGrid+1 : PlaySound sMenuBrowse : keytim=5  
	 EndIf 
	EndIf  
	;limits
	If foc<1 Then foc=13
	If foc>13 Then foc=1 
	If optGameRes<1 Then optGameRes=1
	If optGameRes>no_resolutions Then optGameRes=no_resolutions
	optMenuRes=optGameRes
	If optFog<0 Then optFog=1
	If optFog>1 Then optFog=0
	If optShadows<0 Then optShadows=0
	If optShadows>2 Then optShadows=2 
	If optCrowdAnim<0 Then optCrowdAnim=1
	If optCrowdAnim>1 Then optCrowdAnim=0 
	If optEntourage<0 Then optEntourage=0
	If optEntourage>2 Then optEntourage=2 
	If optMusicLoad<0 Then optMusicLoad=1
	If optMusicLoad>1 Then optMusicLoad=0  
	If optGrid<0 Then optGrid=1
	If optGrid>1 Then optGrid=0      
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(60) 
 ;options
 y=150
 DrawOption(1,rX#(400),rY#(y),"Resolution",textResX$(optGameRes)+" x "+textResY$(optGameRes)) : y=y+40
 DrawOption(2,rX#(400),rY#(y),"Fog Effect",textOnOff$(optFog)) : y=y+40
 DrawOption(3,rX#(400),rY#(y),"Shadows",textShadows$(optShadows)) : y=y+40
 DrawOption(4,rX#(400),rY#(y),"Crowd",textCrowdAnim$(optCrowdAnim)) : y=y+40  
 DrawOption(5,rX#(400),rY#(y),"Entourage",textEntourage$(optEntourage)) : y=y+40
 DrawOption(6,rX#(400),rY#(y),"Music Files",textMusicLoad$(optMusicLoad)) : y=y+40
 DrawOption(7,rX#(400),rY#(y),"Character Selection",textGrid$(optGrid)) : y=y+40   
 DrawOption(8,rX#(400),rY#(560),"<<< BACK <<<","")  
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
SaveOptions()
screen=1
End Function

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- 10. SLOT SELECTION -------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectSlot()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=5 : oldfoc=foc
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If MouseDown(1)
	  If foc=>0 And foc=<3 Then go=1
	  If foc=4 And game=1 Then go=1
	  If foc=5 Then go=-1
	  ;block access
	  If go=1 And game=0 And foc=>1 And foc=<3
       If slotActive(foc)=0 Then BlockAccess()
      EndIf 
      ;resetting process
      If foc=4 And game=0
       If confirmer=0 Then confirmer=1 : PlaySound sMenuGo : keytim=10
	   If confirmer=1 And keytim=0
	    Loader("Please Wait","Restoring Backup Universe")
	    PlaySound sMenuBrowse : keytim=10
	    LoadWorld(-1)
	    LoadChars(-1)
	    LoadPhotos(-1)
	    Loader("Please Wait","Replacing Current Universe")
	    SaveWorld(0)
	    SaveChars(0)
	    SavePhotos(0)	    
	    PlaySound sTrash : confirmer=0
       EndIf
      EndIf
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;delete records
	 If (KeyDown(14) Or KeyDown(211)) And foc=>1 And foc=<3
	  If slotActive(foc)>0
	   PlaySound sTrash : keytim=10
	   slotActive(foc)=0
	  EndIf
	 EndIf   
	EndIf  
    ;reset confirmer
	If foc<>4 Then confirmer=0
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(60)
 ;previews
 If game=1 Then y=220 Else y=260
 If foc=>1 And foc=<3
  If slotActive(foc)>0 And slotPreview(foc)>0
   photoX=rX#(400)-200 : photoY=rY#(y+(50*(foc-1)))
   DrawImage slotPreview(foc),photoX,photoY
   Color 0,0,0 : Rect photoX-121,photoY-58,242,117,0
   Color 0,0,200 : Rect photoX-120,photoY-57,240,115,0
   Color 0,0,0 : Rect photoX-119,photoY-56,238,113,0
  EndIf
 EndIf
 ;options
 If game=1 Then y=220 Else y=260
 If game=0 Then DrawOption(0,rX#(400),rY#(y)-60,"DEFAULT UNIVERSE","")
 For count=1 To 3
  If game=0
   If slotActive(count)>0 Then namer$="CAREER "+count+"'S UNIVERSE" Else namer$="EMPTY"
  EndIf
  If game=1
   If slotActive(count)>0 Then namer$="RESUME CAREER "+count Else namer$="NEW CAREER"
  EndIf
  DrawOption(count,rX#(400),rY#(y),namer$,"")
  If slotActive(count)=0 And game=0 Then DrawImage gMenu(0),rX#(400),rY#(y)
  y=y+50
 Next
 If game=0 And screenAgenda=1
  If confirmer=1 Then namer$="ARE YOU SURE?" Else namer$="RESET UNIVERSE"
  DrawOption(4,rX#(400),rY#(y+10),namer$,"")
 EndIf 
 If game=1 
  DrawOption(4,rX#(400),rY#(450),"HALL OF FAME","")
  DrawImage gCrown,rX#(400),rY#(450)-17
 EndIf
 DrawOption(5,rX#(400),rY#(560),"<<< BACK <<<","")  
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack
If go=-1 Then screen=1
If go=1 And foc=4 Then screen=26
;access slot
If go=1 And foc=>0 And foc=<3
 If game=1 And slotActive(foc)=0
  If SlotUsable(foc)
   targetSlot=foc
   screen=27
  Else
   Loader("Please Wait","Generating Career")
   SwitchSlot(0)
   slot=foc
   gamInherit=0
   GenerateCareer()
   slotActive(slot)=1
   SaveUniverse()
   SaveProgress(slot)
   SaveWorld(slot)
   SaveChars(slot)
   SavePhotos(slot) 
   SaveAlbumCovers(slot) 
   editChar=gamChar
   screen=51 : screenAgenda=5
  EndIf
 Else
  If slot<>foc Then Loader("Please Wait","Restoring Data")
  SwitchSlot(foc)
  screen=11
  If game=1 Then gamScroll=-((GetMonth(gamDate)-1)*125) : screen=20
 EndIf
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;-------------------------- 11. ROSTER SELECTION ------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectRoster()
;editor locks
If fedLocked(1)=0 And fedLocked(2)=0 And fedLocked(3)=0 And fedLocked(4)=0 Then fedLocked(5)=0 : fedLocked(6)=0
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=8 : oldfoc=foc
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>30 Then flashTim=0  
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If MouseDown(1)
	  If foc=8 Then go=-1 Else go=1
	  ;block access
	  If go=1 And screenAgenda=1 And foc=>1 And foc=<6
       If fedLocked(foc) Then BlockAccess()
      EndIf  
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;edit properties
     If screenAgenda=1 And foc=>1 And foc=<6 
      If fedLocked(foc)=0
       If KeyDown(16) Then fedBank(foc)=fedBank(foc)-10000 : PlaySound sMenuBrowse : keytim=3
	   If KeyDown(17) Then fedBank(foc)=fedBank(foc)+10000 : PlaySound sMenuBrowse : keytim=3
	   If KeyDown(30) Then fedPopularity(foc)=fedPopularity(foc)-1 : PlaySound sMenuBrowse : keytim=3
	   If KeyDown(31) Then fedPopularity(foc)=fedPopularity(foc)+1 : PlaySound sMenuBrowse : keytim=3
	   If KeyDown(44) Then fedReputation(foc)=fedReputation(foc)-1 : PlaySound sMenuBrowse : keytim=3
	   If KeyDown(45) Then fedReputation(foc)=fedReputation(foc)+1 : PlaySound sMenuBrowse : keytim=3
	   CheckFedLimits(foc)
	  EndIf
	 EndIf 
	 ;generate contracts
	 If KeyDown(56) And KeyDown(46)
	  PlaySound sPaper : keytim=10
	  For char=1 To no_chars
	   GenerateContract(char)
	  Next
	 EndIf
	 ;unlock rosters cheat
	 If screenAgenda=1 And KeyDown(25) And KeyDown(3)
	  If MouseX()>rX#(400)-100 And MouseX()<rX#(400)+100 And MouseY()>rY#(60)-50 And MouseY()<rY#(60)+50
	   PlaySound sPopReact(5) : keytim=10
	   For count=1 To 6
	    fedLocked(count)=0
	   Next
	  EndIf
	 EndIf 
	 ;reset roster locks
	 If screenAgenda=1 And KeyDown(29) And KeyDown(19)
	  PlaySound sTrash : keytim=10
	  For count=1 To 6
	   fedLocked(count)=1
	  Next
	 EndIf  
	EndIf   
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(60)
 ;display profile
 If foc=>1 And foc=<6
  DrawLabelProfile(foc)
 EndIf
 ;labels
 nameX=0 : nameY=0
 x=rX#(400)-235 : y=rY#(260)
 For label=1 To 6 
  If MouseX()=>x-80 And MouseX()=<x+80 And MouseY()=>y-90 And MouseY()=<y Then foc=label
  If foc=label And (fedLocked(label)=0 Or screenAgenda<>1)
   DrawImage gLabel(label),x,y-60
  Else 
   DrawImage gLabelDark(label),x,y-60 
  EndIf
  DrawOption(label,x,y,fedName$(label),"") 
  If fedBooker(label)>0 And (fedLocked(label)=0 Or screenAgenda<>1) Then DrawImage charPhoto(fedBooker(label)),x-70,y-65
  If fedLocked(label) And screenAgenda=1
   DrawImage gMenu(0),x,y
   If foc=label And flashTim=<20
    If label=>5 Then namer$="Unlock Main Labels!" Else namer$="Top The Charts!"
    SqueezeFont(namer$,165,18)
    Outline(namer$,x,y-1,0,0,0,100,200,100)
   EndIf
  EndIf
  If foc=label Then nameX=x : nameY=y
  x=x+235
  If x>rX#(400)+400 Then x=rX#(400)-235 : y=y+rY#(158)
 Next
 DrawOption(7,rX#(400),rY#(500),"ALL CHARACTERS","")
 ;options
 If screenAgenda=7 Then namer$="<<< SAVE & EXIT <<<" Else namer$="<<< BACK <<<"
 DrawOption(8,rX#(400),rY#(560),namer$,"")  
 ;name changes
 If KeyDown(14) And screenAgenda=1 And foc=>1 And foc=<6 And gotim>40 And keytim=0
  If fedLocked(foc)=0
   PlaySound sMenuBrowse : keytim=10 : FlushKeys()
   DrawOption(-1,nameX,nameY,"","") : Flip
   Locate nameX-80,nameY-9 : Color 0,0,200
   SetFont font(4) 
   oldName$=fedName$(foc)
   fedName$(foc)=Left$(Input$(""),30) 
   If fedName$(foc)="" Then fedName$(foc)=oldName$
  EndIf
 EndIf
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()
 If screenAgenda=7 Then DrawImage charPhoto(editChar),MouseX()+40,MouseY()+25

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Or screenAgenda=7 Then PlaySound sMenuGo Else PlaySound sMenuBack 
editFoc=0 : editScroll=0 : editFilter=0
If go=1
 If foc=>1 And foc=<6 Then fed=foc Else fed=0
EndIf
If screenAgenda=0 ;CD player
 If go=-1 Then screen=1
 If go=1 Then screen=12 
EndIf
If screenAgenda=1 ;editing
 If go=-1 Then screen=1
 If go=1 Then screen=12 
EndIf
If screenAgenda=3 ;recruiting
 If go=-1 Then screen=20
 If go=1 Then screen=12
EndIf
If screenAgenda=7 ;setting relationships
 If go=-1 Then screen=51 : screenAgenda=1
 If go=1 Then screen=12
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;------------------------- 12. CHARACTER SELECTION ----------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectCharacter()
;reset ranking criteria
If optGrid=0 And editFilter=0 Then editFilter=1
If optGrid=1 Then editFilter=0
GetRankings(editFilter)
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
cloner=0 : scroll=editScroll
foc=editFoc : oldfoc=foc
go=0 : gotim=0 : keytim=10
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>20 Then flashTim=0   
	
	;PORTAL
	gotim=gotim+1
	If gotim>20 And keytim=0
	 ;leave / cancel switching
	 If KeyDown(1) And cloner=0 Then go=-1 
	 If (KeyDown(1) Or MouseDown(1)) And cloner>0 Then cloner=0 : PlaySound sMenuBack : keytim=10
	 ;proceed
	 If MouseDown(1) And MouseOverBox()
	  If foc=0 Then go=-1
	  If foc=>1 And foc=<no_boxes And subFoc=-1 And screenAgenda<>7
	   If MouseY()=>rY#(150)-15 And MouseY()=<rY#(510)+15 Then go=1
	   If screenAgenda=3 And (fedRank(fed,foc)=gamChar Or charBand(fedRank(fed,foc))=gamChar) Then BlockAccess()
	  EndIf
	 EndIf
	 ;switch display
	 If KeyDown(15)
	  PlaySound sMenuGo : keytim=10
	  If optGrid=1 Then optGrid=0 Else optGrid=1
	  If optGrid=0 And editFilter=0 Then editFilter=1 : GetRankings(editFilter)
	  If optGrid=1 And editFilter<>0 Then editFilter=0 : GetRankings(editFilter)
	  scroll=0
	 EndIf
	EndIf
	
	;ASSESS ROSTER
	;count character slots
	no_boxes=0 
    For count=1 To no_chars
     If fedRank(fed,count)>0 Then no_boxes=no_boxes+1
    Next
    ;add one for editing
    If screenAgenda=1 And fed>0 And no_chars<optCharLim And fedSize(fed)<optRosterLim
     no_boxes=fedSize(fed)+1
     charName$(no_chars+1)="~ NEW CHARACTER ~"
     fedRoster(fed,no_boxes)=no_chars+1
     fedRank(fed,no_boxes)=no_chars+1
     charPhoto(no_chars+1)=charPhoto(0)
    EndIf
    ;limits
    If foc<0 Then foc=no_boxes	
    If foc>no_boxes Then foc=0

	;CONFIGURATION
	If gotim>20 And keytim=0
	 ;FIDDLES
	 char=fedRank(fed,foc) 
	 If screenAgenda=1 And foc>0 And char=<no_chars
	  ;switch rosters
	  If fedSize(charFed(char))>3 Or (charFed(char)=6 And fedSize(charFed(char))>1)
	   For count=1 To 6
	    If KeyDown(count+1) And fedSize(count)<optRosterLim And charFed(char)<>count
	     If count=<5 Or char<>gamChar Or slot=0
	      PlaySound sSwing : keytim=10
	      MoveChar(char,count)
	      GenerateContract(char)
	      oldBand=charBand(char)
          LeaveBand(char)
          If oldBand=char Then ReconstructBand(oldBand)
	      editFilter=0
          GetRankings(editFilter)
	      If foc=no_boxes Then foc=foc-1
	     EndIf
	    EndIf
	   Next 
	  EndIf
	  ;assign booker
	  If KeyDown(48) And fedBooker(charFed(char))<>char
	   If char<>gamChar Or slot=0 Then fedBooker(charFed(char))=char : PlaySound sPaper : keytim=10
	  EndIf
	  ;generate contract
	  If KeyDown(56) And KeyDown(46)
	   PlaySound sPaper : keytim=10
	   GenerateContract(char)
	  EndIf
	 EndIf
	 ;ACTIVATIONS
	 ;set relationship
	 If MouseDown(1) And MouseOverBox() And MouseY()=>rY#(150)-15 And MouseY()=<rY#(510)+15
	  char=fedRank(fed,foc)
	  If game=0 And screenAgenda=7 And foc>0 And char<>no_chars+1 And subFoc=-1
	   If char=editChar
	    PlaySound sVoid : keytim=15
	   Else
	    PlaySound sMenuBrowse : keytim=8
	    charRelationship(editChar,char)=charRelationship(editChar,char)+1
	    If charRelationship(editChar,char)>1 Then charRelationship(editChar,char)=-1
	    charRelationship(char,editChar)=charRelationship(editChar,char)
	   EndIf
	  EndIf
	 EndIf
	 ;change rank criteria
	 If MouseDown(1) And foc>0 And subFoc=>0 And subFoc=<9
	  PlaySound sMenuGo : keytim=10
	  editFilter=subFoc : scroll=0 
	  GetRankings(editFilter)
	 EndIf 
	 ;CLONING/SWITCHING
	 char=fedRank(fed,foc) 
	 If MouseDown(2) And MouseOverBox()
	  ;initiate
	  If foc>0 And char<>no_chars+1 And cloner=0 Then cloner=foc : PlaySound sMenuGo : keytim=10
	  ;cancel
	  If cloner>0 And cloner=foc And keytim=0 Then cloner=0 : PlaySound sMenuBack : keytim=10
	  ;execute
	  If cloner>0 And cloner<>foc And keytim=0
	   PlaySound sMenuGo : keytim=10
       If fed>0 And foc=fedSize(fed)+1 ;clone to new slot
 	    fedSize(fed)=fedSize(fed)+1 : no_chars=no_chars+1
        If no_chars>optCharLim Then no_chars=optCharLim
        fedRoster(fed,foc)=no_chars : fedRank(fed,foc)=no_chars
        CopyChar(fedRank(fed,cloner),no_chars)
        charPhoto(no_chars)=CopyImage(charPhoto(fedRank(fed,cloner))) 
        SaveImage(charPhoto(no_chars),"Data/Slot0"+slot+"/Portraits/Photo"+Dig$(no_chars,100)+".bmp")
        charFed(no_chars)=charFed(fedRank(fed,cloner))    
       Else
        oldSlot=fedRank(fed,foc) ;swap existing
        fedRank(fed,foc)=fedRank(fed,cloner)
        fedRank(fed,cloner)=oldSlot
        If optGrid=1 And charFed(fedRank(fed,foc))=charFed(fedRank(fed,cloner))
         f=charFed(fedRank(fed,cloner))
         oldSlot=fedRoster(f,foc)
         fedRoster(f,foc)=fedRoster(f,cloner)
         fedRoster(f,cloner)=oldSlot
        EndIf 
       EndIf
       cloner=0
	  EndIf
	 EndIf
	EndIf
	
	;SCROLLING
	If optGrid=1
	 ;grid display
	 no_displays=(Int((rY#(510)-rY#(150))/35)+1)*4
	 If no_boxes>no_displays
	  If MouseDown(1) And keytim=0 
	   If subFoc=20 Then scroll=scroll+35 : PlaySound sMenuBrowse : keytim=5
	   If subFoc=21 Then scroll=scroll-35 : PlaySound sMenuBrowse : keytim=5
	  EndIf
	  If scroll>0 Then scroll=0
	  excess=Int(((no_boxes-no_displays)-1)/4)+1
	  If scroll<-(excess*35) Then scroll=-(excess*35)
	  If foc=>1 And foc=<no_boxes And foc<>oldfoc
	   excess=Int(((foc-no_displays)-1)/4)+1
	   If foc>no_displays And scroll>-(excess*35) Then scroll=-(excess*35)
	   recess=Int((foc-1)/4);Int(foc/no_displays)
	   If scroll<-(recess*35) Then scroll=-(recess*35) 
	  EndIf
     EndIf 
	Else
	 ;list display
	 no_displays=Int((rY#(510)-rY#(150))/32)+1
	 If no_boxes>no_displays
	  If MouseDown(1) And keytim=0 
	   If fed=0 Then scrollSpeed=2 Else scrollSpeed=4
	   If subFoc=20 Then scroll=scroll+32 : PlaySound sMenuBrowse : keytim=scrollSpeed
	   If subFoc=21 Then scroll=scroll-32 : PlaySound sMenuBrowse : keytim=scrollSpeed
	  EndIf
	  If scroll>0 Then scroll=0
	  If scroll<-((no_boxes-no_displays)*32) Then scroll=-((no_boxes-no_displays)*32)
	  If foc=>1 And foc=<no_boxes And foc<>oldfoc
	   If foc>no_displays And scroll>-((foc-no_displays)*32) Then scroll=-((foc-no_displays)*32)
	   If scroll<-((foc-1)*32) Then scroll=-((foc-1)*32) 
	  EndIf
     EndIf 
	EndIf
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 If foc=>1 And foc=<no_boxes And fedRank(fed,foc)=<no_chars
  DrawImage gLabel(charFed(fedRank(fed,foc))),rX#(400),rY#(60)
 Else
  If fed=0 Then DrawImage gLogo(2),rX#(400),rY#(60)
  If fed>0 Then DrawImage gLabel(fed),rX#(400),rY#(60)
 EndIf
 ;profile
 If foc=>1 And foc=<no_boxes And fedRank(fed,foc)=<no_chars
  DrawProfile(fedRank(fed,foc))
 EndIf
 ;scrollers
 resetSubFoc=1
 If optGrid=0 And MouseX()=>rX#(400)-19 And MouseX()=<rX#(400)+243 Then resetSubFoc=0
 If resetSubFoc=1 Then subFoc=-1
 If optGrid=1 Then indent=360 Else indent=270
 If no_boxes>no_displays 
  If scroll<0
   If optGrid=1 Then y=110 Else y=150
   DrawImage gScroll(1),rX#(400)-indent,rY#(y)
   DrawImage gScroll(1),rX#(400)+indent,rY#(y)
   If MouseY()>rY#(y)-20 And MouseY()<rY#(y)+20
    If MouseX()>(rX#(400)-indent)-11 And MouseX()<(rX#(400)-indent)+16 Then subFoc=20
    If MouseX()>(rX#(400)+indent)-11 And MouseX()<(rX#(400)+indent)+16 Then subFoc=20
   EndIf
   If subFoc=20
    DrawImage gScroll(3),rX#(400)-indent,rY#(y)
    DrawImage gScroll(3),rX#(400)+indent,rY#(y)
   EndIf
  EndIf
  excess=Int(((no_boxes-no_displays)-1)/4)+1
  If (optGrid=0 And scroll>-((no_boxes-no_displays)*32)) Or (optGrid=1 And scroll>-(excess*35))
   If optGrid=1 Then y=545 Else y=505
   DrawImage gScroll(2),rX#(400)-indent,rY#(y)
   DrawImage gScroll(2),rX#(400)+indent,rY#(y)
   If MouseY()>rY#(y)-20 And MouseY()<rY#(y)+20
    If MouseX()>(rX#(400)-indent)-11 And MouseX()<(rX#(400)-indent)+16 Then subFoc=21
    If MouseX()>(rX#(400)+indent)-11 And MouseX()<(rX#(400)+indent)+16 Then subFoc=21
   EndIf
   If subFoc=21
    DrawImage gScroll(4),rX#(400)-indent,rY#(y)
    DrawImage gScroll(4),rX#(400)+indent,rY#(y)
   EndIf
  EndIf
 EndIf
 ;CHARACTER BOXES
 If optGrid=0 Then x=rX#(400)-110 : listY=rY#(150)
 If optGrid=1 Then x=rX#(400)-285 : listY=rY#(150)
 sourceX=0 : sourceY=0
 targetX=0 : targetY=0
 For rank=1 To no_boxes
  char=fedRank(fed,rank)
  y=listY+scroll
  If char>0 And y=>rY#(150) And y=<rY#(510)
   ;mouse hotspots
   If optGrid=1
    If MouseX()=>x-91 And MouseX()=<x+91 And MouseY()=>y-12 And MouseY()=<y+13 Then foc=rank
   Else
    If MouseX()=>x-140 And MouseX()=<x+355 And MouseY()=>y-12 And MouseY()=<y+13
     foc=rank
     statX=x+106
     For count=1 To 9
      If MouseX()=>statX-12 And MouseX()=<statX+14 Then subFoc=count
      statX=statX+29
     Next
    EndIf 
   EndIf
   ;rank
   If optGrid=0 And char=<no_chars
    r=255 : g=255 : b=255
    If foc<>rank Or subFoc=>20 Then r=r-(r/4) : g=g-(g/4) : b=b-(b/4)
    SetFont fontNews(8)
    If rank=>10 Then SetFont fontNews(6)
    If rank=>100 Then SetFont fontNews(4)
    namer$="#"+rank
    OutlineStraight(namer$,(x-97)-StringWidth(namer$),y,0,0,0,r,g,b)
   EndIf
   ;name box
   If cloner>0 And (foc=rank Or cloner=rank) Then DrawImage gMenuHighlight,x,y+1
   If foc=rank And subFoc<20 Then DrawImage gMenu(1),x,y+1 Else DrawImage gMenu(2),x,y+1
   DrawImageRect charPhoto(char),x-48,(y+64)-11,27,(64-PortraitHead(char))-10,22,22
   If char=fedBooker(charFed(char)) Then DrawImage gCrown,x,y-15
   SqueezeFont(charName$(char),140,18)
   If foc=rank And subFoc<20
    r=0 : g=0 : b=175
    If screenAgenda=7 And charRelationship(editChar,char)>0 Then r=0 : g=255 : b=0
    If screenAgenda=7 And charRelationship(editChar,char)<0 Then r=225 : g=0 : b=0
    Outline(charName$(char),x+9,y,150,150,150,r,g,b)
   Else
    r=0 : g=0 : b=75
    If screenAgenda=7 And charRelationship(editChar,char)>0 Then r=0 : g=100 : b=0
    If screenAgenda=7 And charRelationship(editChar,char)<0 Then r=100 : g=0 : b=0
    Outline(charName$(char),x+9,y,100,100,100,r,g,b) 
   EndIf
   ;statistics
   If optGrid=0 And char=<no_chars
    statX=x+106
    For count=1 To 9
     DrawStatBox(rank,char,count,statX,y)
     statX=statX+29
    Next
   EndIf
   ;cloning data
   If cloner=rank Then sourceX=x : sourceY=y 
   If foc=rank And subFoc<20 
    targetX=x : targetY=y 
    SetFont font(1)
    ;If cloner>0 And cloner<>rank And screenAgenda=1 Then Outline("RIGHT CLICK TO CLONE",x,y+12,0,0,0,255,240,100)
    If cloner>0 And cloner<>rank Then Outline("RIGHT CLICK TO SWITCH",x,y+13,0,0,0,255,240,100)
    If cloner>0 And cloner=rank Then Outline("RIGHT CLICK TO CANCEL",x,y+13,0,0,0,255,240,100)
   EndIf
  EndIf
  ;increment
  If optGrid=1
   x=x+192
   If x>rX#(400)+400 Then x=rX#(400)-285 : listY=listY+35
  Else 
   listY=listY+32
  EndIf
 Next
 ;plot clone line
 If cloner>0 And foc<>cloner And targetY>0 
  If optGrid=1
   DrawLine(sourceX,sourceY,targetX,targetY,255,240,100)
  Else
   DrawLine(sourceX,sourceY,sourceX-87,GetCentre#(sourceY,targetY),255,240,100)
   DrawLine(sourceX-87,GetCentre#(sourceY,targetY),targetX,targetY,255,240,100)
  EndIf
 EndIf
 ;stat headers
 If optGrid=0 And no_boxes>0
  x=(rX#(400)-110)+106 : y=rY#(150)
  For stat=1 To 9
   DrawImage gStat(stat),(x-5)+(ImageWidth(gStat(stat))/2),(y-16)-(ImageHeight(gStat(stat))/2) 
   x=x+29
  Next
 EndIf
 ;empty message
 If no_boxes=0
  SetFont font(6)
  Outline("This pool doesn't contain any characters!",rX#(400),rY#(285),0,0,0,255,255,255)
  Outline("Please exit and choose another...",rX#(400),rY#(315),0,0,0,255,255,255)
 EndIf
 ;option
 DrawOption(0,rX#(400),rY#(560),"<<< BACK <<<","") 
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect
 If subFoc<>oldSubFoc Then oldSubFoc=subFoc : PlaySound sMenuSelect
 DrawImage gCursor,MouseX(),MouseY()
 If screenAgenda=7 Then DrawImage charPhoto(editChar),MouseX()+40,MouseY()+25

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=-1 Then PlaySound sMenuBack Else PlaySound sMenuGo
editFoc=foc : editScroll=scroll
If screenAgenda=0 ;CD player
 If go=-1 Then screen=11
 If go=1 Then gamChar=fedRank(fed,foc) : screen=13
EndIf
If screenAgenda=1 ;editing
 If go=-1 Then screen=11
 If go=1 Then editChar=fedRank(fed,foc) : editFed=fed : screen=51
EndIf
If screenAgenda=3 ;recruiting
 If go=-1 Then screen=11
 If go=1 Then negChar=fedRank(fed,foc) : negTopic=1 : screen=57
EndIf
If screenAgenda=7 ;setting relationships
 If go=-1 Then screen=11
 If go=1 Then screen=11
EndIf
End Function

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- 13. VENUE SELECTION ------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function SelectVenue()
;frame rating
timer=CreateTimer(30)
;MAIN LOOP
foc=8 : oldfoc=foc
go=0 : gotim=0 : keytim=20
While go=0

 Cls
 frames=WaitTimer(timer)
 For framer=1 To frames
	
	;timers
	keytim=keytim-1
	If keytim<1 Then keytim=0
	flashTim=flashTim+1
	If flashTim>30 Then flashTim=0  
	
	;PORTAL
    gotim=gotim+1
	If gotim>20 And keytim=0
	 ;leave
	 If KeyDown(1) Then go=-1
	 ;proceed
	 If MouseDown(1) And foc<>21
	  If foc=0 Then go=-1 Else go=1 
	 EndIf
	EndIf
	
	;CONFIGURATION 
	If gotim>20 And keytim=0
	 ;attendance
	 If foc=21
	  If MouseDown(2) Then arenaAttendance=arenaAttendance-1 : PlaySound sMenuBrowse : keytim=2
	  If MouseDown(1) Then arenaAttendance=arenaAttendance+1 : PlaySound sMenuBrowse : keytim=2 
	  If KeyDown(14) Then arenaAttendance=0 : PlaySound sMenuBrowse : keytim=5
	  If KeyDown(57) Then arenaAttendance=Rnd(0,100) : PlaySound sMenuBrowse : keytim=5 
	 EndIf
	EndIf   
	;limits
	If arenaAttendance<0 Then arenaAttendance=0
	If arenaAttendance>100 Then arenaAttendance=100
	
 UpdateWorld
 Next
 RenderWorld 1

 ;DISPLAY
 DrawImage gBackground,rX#(400),rY#(300)
 DrawImage gLogo(2),rX#(400),rY#(60)
 ;venues
 x=rX#(400)-245 : y=130
 For count=1 To 20
  If MouseX()=>x-100 And MouseX()=<x+100 And MouseY()=>rY#(y)-12 And MouseY()=<rY#(y)+13 Then foc=count
  If foc=count 
   DrawImage gMenu(1),x+5,rY#(y)+1
   SqueezeFont(textLocation$(count),140,18)
   Outline(textLocation$(count),x+14,rY#(y),150,150,150,0,0,175) 
  Else 
   DrawImage gMenu(2),x+5,rY#(y)+1
   SqueezeFont(textLocation$(count),140,18)
   Outline(textLocation$(count),x+14,rY#(y),100,100,100,0,0,75)
  EndIf
  DrawImage gVenue(count),x-80,rY#(y)
  Color 0,0,0 : Rect (x-80)-24,rY#(y)-24,48,48,0
  If foc=count
   Color 250,225,100 : Rect (x-80)-23,rY#(y)-23,46,46,0
   Color 0,0,0 : Rect (x-80)-22,rY#(y)-22,44,44,0
  EndIf
  x=x+245
  If x>rX#(400)+400 
   If count=>18 Then x=rX#(400)-123 Else x=rX#(400)-245
   y=y+55
  EndIf
 Next
 ;options
 DrawOption(21,rX#(400),rY#(515),"Attendance",arenaAttendance+"%")  
 DrawOption(0,rX#(400),rY#(560),"<<< BACK <<<","")  
 ;cursor
 If foc<>oldfoc Then oldfoc=foc : PlaySound sMenuSelect  
 DrawImage gCursor,MouseX(),MouseY()

 Flip
 ;screenshot (F12)
 If KeyHit(88) Then Screenshot()

Wend
;leave
FreeTimer timer
If go=1 Then PlaySound sMenuGo Else PlaySound sMenuBack 
If screenAgenda=4
 If go=-1 Then screen=21
 If go=1 Then arenaLocation=foc : screen=50
Else
 If go=-1 Then screen=12
 If go=1 Then arenaLocation=foc : screen=50
EndIf
End Function

;////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS -----------------------
;////////////////////////////////////////////////////////////////

;DRAW MENU ITEM
Function DrawOption(box,x,y,scriptA$,scriptB$)
 ;mouse hotspots
 If scriptB$="" Then width=87 Else width=159
 If box=>0 And (editExamine=0 Or screen<>51)
  If MouseX()=>x-width And MouseX()=<x+width And MouseY()=>y-12 And MouseY()=<y+13 Then foc=box
 EndIf
 ;assess highlight
 highlight=0
 If foc=box Or box=-1 Then highlight=1
 ;draw solo box
 If scriptB$=""
  If highlight=1 Then DrawImage gMenu(1),x,y 
  If highlight=0 Then DrawImage gMenu(2),x,y
  SqueezeFont(scriptA$,165,18)
  If highlight=1 Then Outline(scriptA$,x,y-1,150,150,150,0,0,175)
  If highlight=0 Then Outline(scriptA$,x,y-1,100,100,100,0,0,75) 
 EndIf
 ;draw twin box
 If scriptB$<>""
  If highlight=1 Then DrawImage gMenu(9),x,y
  If highlight=0 Then DrawImage gMenu(10),x,y
  SqueezeFont(scriptA$,150,18)
  If highlight=1 Then Outline(scriptA$,x-79,y-1,150,150,150,0,0,175)
  If highlight=0 Then Outline(scriptA$,x-79,y-1,100,100,100,0,0,75)
  SqueezeFont(scriptB$,150,18)
  If highlight=1 Then Outline(scriptB$,x+78,y-1,0,0,75,255,255,255)
  If highlight=0 Then Outline(scriptB$,x+78,y-1,0,0,40,150,150,150)
 EndIf
 ;advice related to box
 If foc=box Then FindAdvice(x,y)
End Function

;FIND ADVICE RELATED TO BOX
Function FindAdvice(x,y)
 ;publishing
 If screen=21 And screenState=0
  If foc=1
   If albumRelease(gamAlbum)>0 Then warnX=x : warnY=y+13 : warning$="(Still promoting album!)"
   If gamSchedule(gamDate)=5 And gamCourtTopic(gamDate)=>6 And gamCourtTopic(gamDate)=<8
    warnX=x : warnY=y+13 : warning$="(Subject of court case!)"
   EndIf
  EndIf
  If foc=2 And gamAgreement(3)>0 Then warnX=x : warnY=y+13 : warning$="(You agreed to change this value)"
  If (foc=2 Or foc=4) And albumState(gamAlbum)=2 Then warnX=x : warnY=y+13 : warning$="(Too late to change!)" 
  If foc=4 And CountSongs(gamAlbum)=0 Then warnX=x : warnY=y+13 : warning$="(No material to perform!)"
  If foc=5 And CountSongs(gamAlbum)<8 Then warnX=x : warnY=y+13 : warning$="("+(8-CountSongs(gamAlbum))+" more tracks needed!)"
 EndIf
 ;formation
 If screen=24
  If foc=6 And gamAgreement(4)>0 Then warnX=x : warnY=y+13 : warning$="(You agreed to change this value)"
 EndIf
 ;editing
 If screen=51
  ;profile
  If page=1
   If foc=>1 And foc=<2 And blockName=1
    warnX=x : warnY=y+13 : warning$="(This value is beyond your control)"
    If game=1 And gamAgreement(2)>0 Then warnX=x : warnY=y+13 : warning$="(You agreed to change this value)"
   EndIf
   If foc=3 
    If blockData=1 Or screenAgenda=5 Then warnX=x : warnY=y+13 : warning$="(This value is beyond your control)"
   EndIf
   If foc=4 And blockRole=1
    warnX=x : warnY=y+13 : warning$="(This value is beyond your control)"
    If game=1 And charAgreement(editChar,7)>0 Then warnX=x : warnY=y+13 : warning$="(You agreed to change this value)"
   EndIf
   If foc=5 And game=1 Then warnX=x : warnY=y+13 : warning$="(This value is beyond your control)"
   If foc=5 And blockData=0 And screenAgenda<>5 Then advice$="(Press SPACE to randomize)" : adviceX=x : adviceY=y+13
  EndIf 
  ;attributes
  If page=2
   If foc=>1 And foc=<4 And screenAgenda=5 Then warnX=x : warnY=y+13 : warning$="(This value is beyond your control)"
   If foc=>1 And foc=<8 And blockData=1 Then warnX=x : warnY=y+13 : warning$="(This value is beyond your control)"
  EndIf
  ;build
  If page=3
   If foc=>1 And foc=<2 And blockData=1 Then warnX=x : warnY=y+13 : warning$="(This value is beyond your control)"
   If foc=3
    If blockData=1 Then warnX=x : warnY=y+13 : warning$="(This value is beyond your control)"
    If editModel<>charBuild(0) Then advice$="(Press ENTER to update model)" : adviceX=x : adviceY=y+13
   EndIf
   If foc=4 And blockDemeanour=1
    warnX=x : warnY=y+13 : warning$="(This value is beyond your control)"
    If game=1 And charAgreement(editChar,1)>0 Then warnX=x : warnY=y+13 : warning$="(You agreed to change this value)"
   EndIf 
   If foc=>5 And foc=<9 And blockCostume=1
    warnX=x : warnY=y+13 : warning$="(This value is beyond your control)"
    If game=1 And charAgreement(editChar,2)>0 Then warnX=x : warnY=y+13 : warning$="(You agreed to change this value)"
   EndIf
  EndIf
  ;clothing
  If page=4
   If foc=>1 And foc=<2 And blockHair=1
    warnX=x : warnY=y+13 : warning$="(This value is beyond your control)"
    If game=1 And charAgreement(editChar,3)>0 Then warnX=x : warnY=y+13 : warning$="(You agreed to change this value)"
   EndIf
   If foc=3 And blockData=1 Then warnX=x : warnY=y+13 : warning$="(This value is beyond your control)"
   If foc=>4 And foc=<10 And blockCostume=1
    warnX=x : warnY=y+13 : warning$="(This value is beyond your control)"
    If game=1 And charAgreement(editChar,2)>0 Then warnX=x : warnY=y+13 : warning$="(You agreed to change this value)"
   EndIf
  EndIf
 EndIf
End Function

;SQUEEZE MAIN FONT INTO BOX
Function SqueezeFont(script$,width,height)
 f=16
 SetFont font(f)
 While f>0 And (StringWidth(script$)>width Or StringHeight(script$)>height)
  f=f-1
  SetFont font(f)
 Wend
End Function

;SQUEEZE NEWS FONT INTO BOX
Function SqueezeNewsFont(script$,width,height)
 f=11
 SetFont fontNews(f)
 While f>0 And (StringWidth(script$)>width Or StringHeight(script$)>height)
  f=f-1
  SetFont fontNews(f)
 Wend
End Function

;SQUEEZE ALBUM COVER FONT INTO BOX
Function SqueezeCoverFont(script$,width,height)
 f=10
 SetFont fontCover(f)
 While f>0 And (StringWidth(script$)>width Or StringHeight(script$)>height)
  f=f-1
  SetFont fontCover(f)
 Wend
End Function

;BLOCK ACCESS
Function BlockAccess()
 go=0
 If keytim=0 Then PlaySound sVoid : keytim=10
End Function

;MOUSE OVER CHARACTER BOX?
Function MouseOverBox()
 value=0
 If MouseX()=>(rX#(400)-113)-90 And MouseX()=<(rX#(400)-113)+90 And MouseY()=>rY#(150)-20 And MouseY()=<rY#(510)+20 Then value=1
 If optGrid=1 Or MouseY()>rY#(560)-25 Then value=1
 Return value
End Function

;DRAW STAT BOX
Function DrawStatBox(rank,char,category,x,y)
 ;box base
 Color 50,50,250
 If foc<>rank Or (subFoc=>1 And subFoc=<9 And subFoc<>category) Or subFoc=>20 Then Color 25,25,150
 Rect x-13,y-13,26,26,1
 ;box border
 Color 200,200,255
 If foc<>rank Or (subFoc=>1 And subFoc=<9 And subFoc<>category) Or subFoc=>20 Then Color 150,150,225
 If foc=rank And subFoc=category Then Color 255,240,100
 Rect x-12,y-12,24,24,0
 ;black outlines
 Color 0,0,0
 Rect x-13,y-13,26,26,0
 Rect x-11,y-11,22,22,0
 ;get figure
 stat=0
 If category=1 Then stat=charPopularity(char) : GetStatColour(charPopularity(char),charOldPopularity(char),255,255,255)
 If category=2 Then stat=charReputation(char) : GetStatColour(charReputation(char),charOldReputation(char),255,255,255)
 If category=3 Then stat=charAttitude(char) : GetStatColour(charAttitude(char),charOldAttitude(char),255,255,255)
 If category=4 Then stat=charHappiness(char) : GetStatColour(charHappiness(char),charOldHappiness(char),255,255,255)
 If category=5 Then stat=charProduce(char) : GetStatColour(charProduce(char),charOldProduce(char),255,255,255)
 If category=6 Then stat=charWriting(char) : GetStatColour(charWriting(char),charOldWriting(char),255,255,255)
 If category=7 Then stat=charPerform(char) : GetStatColour(charPerform(char),charOldPerform(char),255,255,255)
 If category=8 Then stat=charTalent(char) : GetStatColour(charTalent(char),charOldTalent(char),255,255,255)
 If category=9 Then stat=AverageStats(char) : Color 255,255,255
 ;display text
 r=ColorRed() : g=ColorGreen() : b=ColorBlue()
 If foc<>rank Or (subFoc=>1 And subFoc=<9 And subFoc<>category) Or subFoc=>20 Then r=r-(r/4) : g=g-(g/4) : b=b-(b/4)
 SetFont fontStat(1)
 Outline(stat,x,y-1,0,0,0,r,g,b)
End Function

;DRAW LABEL PROFILE
Function DrawLabelProfile(label)
 ;get co-ords
 x=rX#(400)-225 : y=rY#(26)
 ;ascertain colours
 If screen=>50 
  outR=0 : outG=0 : outB=0
  r1=70 : g1=70 : b1=250
  r2=255 : g2=255 : b2=255
 Else
  outR=240 : outG=240 : outB=240
  r1=0 : g1=0 : b1=200
  r2=0 : g2=0 : b2=0
 EndIf
 ;<<<<<<<<< LEFT HAND SIDE <<<<<<<<<
 ;photo & name
 Color 0,75,225 : Line x-56,y+8,x+66,y+8
 Color 0,0,150 : Line x-60,y+10,x+70,y+10
 If fedBooker(label)>0 Then DrawImage charPhoto(fedBooker(label)),x-90,y+36
 SqueezeFont(fedName$(label),150,18)
 Outline(fedName$(label),x+5,y-1,outR,outG,outB,r1,g1,b1)
 ;headers
 SetFont font(2)
 OutlineStraight("Popularity:",x-61,y+20,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Reputation:",x-67,y+35,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Bank:",x-34,y+50,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Roster:",x-47,y+65,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Owner:",x-47,y+80,outR,outG,outB,r1,g1,b1)
 ;statistics
 SetFont fontStat(1)
 GetStatColour(fedPopularity(label),fedOldPopularity(label),r2,g2,b2)
 OutlineStraight(fedPopularity(label)+"%",x+9,y+20,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(fedReputation(label),fedOldReputation(label),r2,g2,b2)
 OutlineStraight(fedReputation(label)+"%",x+7,y+35,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 OutlineStraight("$"+GetFigure$(fedBank(label)),x+5,y+50,outR,outG,outB,r2,g2,b2)
 OutlineStraight(fedSize(label)+" Artists",x+3,y+65,outR,outG,outB,r2,g2,b2)
 If fedBooker(label)>0 Then namer$=charName$(fedBooker(label)) Else namer$="Vacant"
 OutlineStraight(namer$,x+1,y+80,outR,outG,outB,r2,g2,b2)
End Function

;DRAW CHARACTER PROFILE
Function DrawProfile(char)
 ;get co-ords
 x=rX#(400)-225 : y=rY#(26)
 ;ascertain colours
 If screen=>50 
  outR=0 : outG=0 : outB=0
  r1=70 : g1=70 : b1=250
  r2=255 : g2=255 : b2=255
 Else
  outR=240 : outG=240 : outB=240
  r1=0 : g1=0 : b1=200
  r2=0 : g2=0 : b2=0
 EndIf
 ;<<<<<<<<< LEFT HAND SIDE <<<<<<<<<
 ;photo & name
 Color 0,75,225 : Line x-56,y+8,x+66,y+8
 Color 0,0,150 : Line x-60,y+10,x+70,y+10
 If char>0 Then DrawImage charPhoto(char),x-110,y+31
 SqueezeFont(charName$(char),150,18)
 Outline(charName$(char),x+5,y-1,outR,outG,outB,r1,g1,b1)
 ;headers
 SetFont font(2)
 OutlineStraight("Popularity:",x-90,y+21,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Reputation:",x-92,y+38,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Attitude:",x-73,y+55,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Happiness:",x-86,y+72,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Production:",x+11,y+21,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Writing:",x+29,y+38,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Perform:",x+22,y+55,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Talent:",x+34,y+72,outR,outG,outB,r1,g1,b1)
 ;statistics
 SetFont fontStat(1)
 GetStatColour(charPopularity(char),charOldPopularity(char),r2,g2,b2)
 Outline(charPopularity(char)+"%",x-8,y+21,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charReputation(char),charOldReputation(char),r2,g2,b2)
 Outline(charReputation(char)+"%",x-6,y+38,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charAttitude(char),charOldAttitude(char),r2,g2,b2)
 Outline(charAttitude(char)+"%",x-4,y+55,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charHappiness(char),charOldHappiness(char),r2,g2,b2)
 Outline(charHappiness(char)+"%",x-2,y+72,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charProduce(char),charOldProduce(char),r2,g2,b2)
 Outline(charProduce(char)+"%",x+97,y+21,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charWriting(char),charOldWriting(char),r2,g2,b2) 
 Outline(charWriting(char)+"%",x+95,y+38,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charPerform(char),charOldPerform(char),r2,g2,b2)
 Outline(charPerform(char)+"%",x+93,y+55,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 GetStatColour(charTalent(char),charOldTalent(char),r2,g2,b2)
 Outline(charTalent(char)+"%",x+91,y+72,outR,outG,outB,ColorRed(),ColorGreen(),ColorBlue())
 ;>>>>>>>>>> RIGHT HAND SIDE >>>>>>>>>
 x=rX#(400)+200 : y=rY#(34)
 ;band preview
 If charBand(char)>0 And BandSize(charBand(char))>1 Then DisplayBand(charBand(char),x-65,y+23)
 ;royalty icons
 DrawImage gRoyalties(1),x+16,y+59
 DrawImage gRoyalties(2),x+46,y+59
 DrawImage gRoyalties(3),x+77,y+59
 ;headers
 SetFont font(2)
 OutlineStraight("Band:",x-37,y,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Role:",x-31,y+16,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Contract:",x-56,y+33,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Royalties:",x-55,y+53,outR,outG,outB,r1,g1,b1)
 ;data
 SetFont fontStat(1)
 If charBand(char)>0 And BandSize(charBand(char))>1 Then namer$=charBandName$(charBand(char)) Else namer$="Solo Artist"
 OutlineStraight(namer$,x,y,outR,outG,outB,r2,g2,b2)
 OutlineStraight(textRole$(charRole(char)),x+2,y+16,outR,outG,outB,r2,g2,b2)
 If charContract(char)>0 Then namer$=charContract(char)+" weeks" Else namer$="None"
 OutlineStraight(namer$,x+4,y+33,outR,outG,outB,r2,g2,b2)
 Outline(charRoyalties(char,1)+"%",x+18,y+48,outR,outG,outB,r2,g2,b2)
 Outline(charRoyalties(char,2)+"%",x+47,y+48,outR,outG,outB,r2,g2,b2)
 Outline(charRoyalties(char,3)+"%",x+76,y+48,outR,outG,outB,r2,g2,b2) 
End Function

;DRAW BAND PROFILE
Function DrawBandProfile(band)
 ;get co-ords
 x=rX#(400)-225 : y=rY#(26)
 ;ascertain colours
 If screen=>50 
  outR=0 : outG=0 : outB=0
  r1=70 : g1=70 : b1=250
  r2=255 : g2=255 : b2=255
 Else
  outR=240 : outG=240 : outB=240
  r1=0 : g1=0 : b1=200
  r2=0 : g2=0 : b2=0
 EndIf
 ;<<<<<<<<< LEFT HAND SIDE <<<<<<<<<
 ;photo & name
 Color 0,75,225 : Line x-56,y+8,x+66,y+8
 Color 0,0,150 : Line x-60,y+10,x+70,y+10
 DisplayBand(charBand(band),x-110,y+31)
 SqueezeFont(ArtistName$(band),150,18)
 Outline(ArtistName$(band),x+5,y-1,outR,outG,outB,r1,g1,b1)
 ;headers
 SetFont font(2)
 OutlineStraight("Popularity:",x-90,y+21,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Reputation:",x-92,y+38,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Attitude:",x-73,y+55,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Happiness:",x-86,y+72,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Production:",x+11,y+21,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Writing:",x+29,y+38,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Perform:",x+22,y+55,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Talent:",x+34,y+72,outR,outG,outB,r1,g1,b1)
 ;statistics
 SetFont fontStat(1)
 Outline(AveragePopularity(band)+"%",x-8,y+21,outR,outG,outB,r2,g2,b2)
 Outline(AverageReputation(band)+"%",x-6,y+38,outR,outG,outB,r2,g2,b2)
 Outline(AverageAttitude(band)+"%",x-4,y+55,outR,outG,outB,r2,g2,b2)
 Outline(AverageHappiness(band)+"%",x-2,y+72,outR,outG,outB,r2,g2,b2)
 Outline(AverageProduce(band)+"%",x+97,y+21,outR,outG,outB,r2,g2,b2)
 Outline(AverageWriting(band)+"%",x+95,y+38,outR,outG,outB,r2,g2,b2)
 Outline(AveragePerform(band)+"%",x+93,y+55,outR,outG,outB,r2,g2,b2)
 Outline(AverageTalent(band)+"%",x+91,y+72,outR,outG,outB,r2,g2,b2)
 ;>>>>>>>>>> RIGHT HAND SIDE >>>>>>>>>
 x=rX#(400)+195 : y=rY#(34)
 ;bank details
 Color 0,75,225 : Line x-56,y+8,x+66,y+8
 Color 0,0,150 : Line x-60,y+10,x+70,y+10
 SetFont font(4) : namer$="UNDISCLOSED"
 If game=1 And band=gamChar Then SetFont font(7) : namer$="$"+GetFigure$(gamBank)
 If game=1 And band=gamChar And gamBank=<0
  Outline(namer$,x+5,y-2,50,0,0,200,50,50)
 Else
  Outline(namer$,x+5,y-2,50,40,30,250,225,125)
 EndIf
 ;royalty icons
 DrawImage gRoyalties(1),x+16,y+66
 DrawImage gRoyalties(2),x+46,y+66
 DrawImage gRoyalties(3),x+77,y+66
 ;headers
 SetFont font(2)
 OutlineStraight("Project:",x-49,y+21,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Contract:",x-56,y+38,outR,outG,outB,r1,g1,b1)
 OutlineStraight("Royalties:",x-55,y+60,outR,outG,outB,r1,g1,b1)
 ;data
 SetFont fontStat(1)
 If game=1 And band=gamChar And gamAlbum>0 Then namer$=albumTitle$(gamAlbum) Else namer$="Undisclosed"
 OutlineStraight(namer$,x+2,y+21,outR,outG,outB,r2,g2,b2)
 If charContract(band)>0 Then namer$=charContract(band)+" weeks" Else namer$="None"
 OutlineStraight(namer$,x+4,y+38,outR,outG,outB,r2,g2,b2)
 Outline(charRoyalties(band,1)+"%",x+18,y+55,outR,outG,outB,r2,g2,b2)
 Outline(charRoyalties(band,2)+"%",x+47,y+55,outR,outG,outB,r2,g2,b2)
 Outline(charRoyalties(band,3)+"%",x+76,y+55,outR,outG,outB,r2,g2,b2)
End Function

;DISPLAY BAND MEMBERS
Function DisplayBand(band,x,y)
 spot=1
 For count=1 To 5
  member=charRoster(band,count)
  If member>0 And member<>band And (charVacant(member)=0 Or game=0)
   spot=spot+1
   If spot=5 Then DrawImage charPhoto(member),x+20,y-1
   If spot=4 Then DrawImage charPhoto(member),x-20,y-1
   If spot=3 Then DrawImage charPhoto(member),x-10,y-2
   If spot=2 Then DrawImage charPhoto(member),x+10,y-2  
  EndIf
 Next
 DrawImage charPhoto(band),x,y
End Function

;GET STAT COLOUR
Function GetStatColour(current,old,r,g,b)
 Color r,g,b
 If game=1
  If b=>100
   If current>old Then Color 100,220,100
   If current<old Then Color 220,100,100
  Else
   If current>old Then Color 0,175,0
   If current<old Then Color 175,0,0
  EndIf
 EndIf
End Function

;LOADING DISPLAY
Function Loader(scriptA$,scriptB$)
 Cls
  DrawImage gBackground,rX#(400),rY#(300)
  DrawImage gLogo(1),rX#(400),rY#(255)
  DrawImage gMDickie,rX#(400),rY#(535) 
  DrawOption(-1,rX#(400)-50,rY#(255)+191,scriptA$,scriptB$)
 Flip
End Function

;QUICK LOADING DISPLAY
Function QuickLoader(x#,y#,scriptA$,scriptB$)
 DrawOption(-1,x#,y#,scriptA$,scriptB$)
 Flip
End Function

;CHANGE RESOLUTION
Function ChangeResolution(resolution,task) ;0=pre-game, 1=during game
 ;assess preferences
 width=Int(textResX$(resolution))
 height=Int(textResY$(resolution))
 If GfxMode3DExists(width,height,16)=0 Then width=800 : height=600 : optGameRes=2 : optMenuRes=2
 ;make transition?
 If width<>GraphicsWidth() Or height<>GraphicsHeight()
  If task>0 Then Loader("Please Wait","Adjusting Resolution")
  Graphics3D width,height,16,1+optWindow
  If task>0 ;restore media
   LoadImages()
   Loader("Please Wait","Restoring Media")
   LoadTextures()
   LoadPhotos(slot)
   LoadAlbumCovers(slot)
   For cyc=1 To 3
    slotPreview(cyc)=LoadImage("Data/Previews/Preview0"+cyc+".bmp")
    MaskImage slotPreview(cyc),255,0,255
   Next
  EndIf
 EndIf
End Function

;GET SCREENSHOT
Function Screenshot()   
 ;obtain image
 PlaySound sCamera
 screenshot=CreateImage(GraphicsWidth(),GraphicsHeight())
 GrabImage screenshot,GraphicsWidth()/2,GraphicsHeight()/2
 ;title & save
 temp=MilliSecs()/10
 namer$="Screenshot - "+temp+".bmp"
 If game=1 And slot>0
  namer$=charName$(gamChar)+" ("+Left$(textMonth$(GetMonth(gamDate)),3)+" "+gamYear+") - "+temp+".bmp"
 EndIf
 SaveImage(screenshot,"Photo Album/"+namer$)
 FreeImage screenshot
End Function