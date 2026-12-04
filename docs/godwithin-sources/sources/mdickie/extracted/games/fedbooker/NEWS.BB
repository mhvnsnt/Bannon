;////////////////// FEDERATION BOOKER - NEWS FUNCTIONS ///////////////////////////////

;////////// 24. OPENING NIGHT NEWS ///////////////////////////////////////////////////
Function News()
 ClsColor 0,0,0
 ;init event data
 sued=0
 no_events=0
 For count=1 To no_chars
  eChar(count)=0
  eFoc(count)=0
  eEvent(count)=0
 Next
 ;init characters
 For count=1 To no_chars
  charEvent(count)=0
  charNewHealth(count)=charHealth(count)
  charNewPop(count)=charPop(count)
  charNewEnd(count)=charEnd(count)
  charNewStr(count)=charStr(count)
  charNewSkl(count)=charSkl(count)
  charNewAgl(count)=charAgl(count)
  charNewCharm(count)=charCharm(count)
  charNewTough(count)=charTough(count)
  charNewHap(count)=charHap(count)
  charNewAtt(count)=charAtt(count)
 Next
 ;check for new guy
 newArrival=0
 For cyc=1 To fedSize(fed)
  guy=fedRoster(fed,cyc) 
  If charOldVacant(guy)=<1 And charArrived(guy)=0 Then newArrival=guy
 Next
 ;WRESTLER NEWS
 For cyc=1 To fedSize(fed)
   guy=fedRoster(fed,cyc)
   ;FEDERATION ONLINE EXCLUSIVES
   If fed=1
    ;get URGENT events
    If charOldInjury(guy)=1 Then GetEvent(guy,1) ;return from injury
    If charOldVacant(guy)=1 And charArrived(guy)=1 Then GetEvent(guy,2) ;return from vacancy
    If charTrain(guy)=1 Then GetEvent(guy,3) ;return from training
    randy=Rnd(0,6-GetValueRating(guy))
    If randy=0 And guy<>fedBooker(fed) And charContract(guy)=0 Then GetEvent(guy,99) ;lose wrestler
    If charContract(guy)=0 And guy<>fedBooker(fed) And charFed(guy)=fed Then GetEvent(guy,12) ;contract expired
    If charContract(guy)=1 And guy<>fedBooker(fed) Then GetEvent(guy,4) ;contract expires soon
    If week=1 And month=1 And charAge(guy)=retireAge Then GetEvent(guy,5) ;physical prime
    If charAge(guy)=>retireAge And charRoided(guy)=0 And charTrain(guy)>1 ;futile training
     If charTrain(guy)<>6 And charTrain(guy)<>9 And charTrain(guy)<>10 Then GetEvent(guy,6)
    EndIf
    randy=Rnd(40,90)
    If charWorked(guy)=0 And charPop(guy)>randy ;sulk at being left out
     randy=Rnd(0,(charAtt(guy)/5)+1)
     If randy=0 Then GetEvent(guy,8)
     If randy>0 Then GetEvent(guy,7)
    EndIf 
    If charOldVacant(guy)=<1 And charArrived(guy)=0 Then GetEvent(guy,9) ;arrived at company
    If newArrival>0 And newArrival<>guy And charRealFriend(guy)=newArrival Then GetEvent(guy,10) ;happy to see new guy
    If newArrival>0 And newArrival<>guy And charRealEnemy(guy)=newArrival Then GetEvent(guy,11) ;unhappy to see new guy
    ;13 is next
    ;get RANDOM events
    If guy<>fedBooker(fed) And KeyDown(48)=0
     randy=Rnd(0,150)
     If charInjury(guy)>2 And randy=0 And fedProd(fed,2)=prodTime(2) Then GetEvent(guy,20) ;miraculous recovery
     randy=Rnd(0,150-charAtt(guy))
     If charVacant(guy)>4 And randy=0 Then GetEvent(guy,21) ;back home early
     randy=Rnd(0,charHap(guy)+(charAtt(guy)/2))
     If charInjury(guy)=0 And charVacant(guy)=0 And charTrain(guy)=0 And randy=0 And charHap(guy)<50 Then GetEvent(guy,22) ;deeply unhappy
     randy=Rnd(0,20)
     If charRoided(guy)=1 And randy=0 Then GetEvent(guy,23) ;caught using steroids
     randy=Rnd(0,100)
     If charEvent(guy)=0 And charRoided(guy)=1 And randy=0 Then GetEvent(guy,31) ;steroid abuse
     randy=Rnd(0,100+(charTough(guy)*2))
     If CheckActive(guy)=1 And randy=0 Then GetEvent(guy,24) ;feeling ill
     randy=Rnd(0,500)
     If CheckActive(guy)=1 And randy=0 Then GetEvent(guy,25) ;domestic injury
     If fedProd(fed,18)=prodTime(18) Then randy=Rnd(0,charTough(guy)) Else randy=Rnd(0,charTough(guy)/2)
     If charTrain(guy)>1 And charTrain(guy)<>6 And charTrain(guy)<>10 And randy=0 Then GetEvent(guy,32) ;training injury
     If charEvent(guy)=0 And CheckActive(guy)=1 ;deaths
      randy=Rnd(0,4000)
      If randy=0 Then GetEvent(guy,26) ;domestic cripple
      If randy=1 Then GetEvent(guy,27) ;domestic death
      If randy=2 And charRealEnemy(guy)>0 And charFed(charRealEnemy(guy))<>charFed(guy) Then GetEvent(guy,28) ;cripple attack
      If randy=>3 And randy=<6 And charHap(guy)=<20 Then GetEvent(guy,29) ;suicide
      If randy=>7 And randy=<9 And charAge(guy)=>50 Then GetEvent(guy,30) ;old age
      If randy>10 And randy<100 And charAge(guy)=>70 Then GetEvent(guy,30) ;very old age
     EndIf
     randy=Rnd(0,500-(charHap(guy)*4))
     If randy=0 Then GetEvent(guy,33) ;loves booker
     randy=Rnd(0,(charHap(guy)+5)*5)
     If randy=0 Then GetEvent(guy,34) ;hates booker
     randy=Rnd(0,(charAtt(guy)+5)*5)
     If charRealEnemy(guy)>0 And charFed(guy)=charFed(charRealEnemy(guy)) And CheckActive(guy)=1 And CheckActive(charRealEnemy(guy))=1
      If randy=1 Then GetEvent(guy,35) ;locker room fight
      If randy=2 Then GetEvent(guy,36) ;ugly locker room fight
     EndIf
     randy=Rnd(0,500)
     If randy=0 Then GetEvent(guy,37) ;trouble with rival wrestler
     If randy=1 Then GetEvent(guy,38) ;friends with rival wrestler
     If CheckActive(guy)=1 And fedChampWorld(fed)<>guy And fedChampInter(fed)<>guy And fedChampTag1(fed)<>guy And fedChampTag2(fed)<>guy
      randy=Rnd(0,100)
      If randy=0 And charPop(guy)=>75 Then GetEvent(guy,39) ;championship suggestion
      randy=Rnd(0,100)
      If randy=0 And charPop(guy)=>50 And charEnemy(guy)=0 And fedSize(fed)>10 Then GetEvent(guy,40) ;enemy suggestion
      randy=Rnd(0,100)
      If randy=0 And charPop(guy)=>50 And charFriend(guy)=0 And fedSize(fed)>10 Then GetEvent(guy,41) ;tag team suggestion
     EndIf
     randy=Rnd(0,100)
     If randy=<1 And charCostumeChange(guy)>0 Then GetEvent(guy,42) ;costume not over
     If randy=2 And charCostumeChange(guy)>0 Then GetEvent(guy,43) ;costume got over
     randy=Rnd(0,100)
     If randy=<1 And charStyleChange(guy)>0 Then GetEvent(guy,44) ;turn not over
     If randy=2 And charStyleChange(guy)>0 Then GetEvent(guy,45) ;turn got over
     randy=Rnd(0,800)
     If randy=0 Then GetEvent(guy,46) ;torso costume change
     If randy=1 Then GetEvent(guy,47) ;legs costume change
     If randy=2 Then GetEvent(guy,48) ;whole costume change
     randy=Rnd(0,200)
     If randy=0 And charRealFriend(guy)>0 And charFed(guy)=charFed(charRealFriend(guy)) Then GetEvent(guy,49) ;fallout with friend
     If randy=1 And charRealEnemy(guy)>0 And charFed(guy)=charFed(charRealEnemy(guy)) Then GetEvent(guy,50) ;make peace
     randy=Rnd(0,100) : deviant=0
     For count=1 To fedSize(1)
      If charAtt(fedRoster(1,count))<20 And headGender(charHead1(fedRoster(1,count)))=0 Then deviant=fedRoster(1,count)
     Next
     If randy=0 And deviant>0 And CheckActive(guy)=1 And headGender(charHead1(guy))=1 Then GetEvent(guy,51) ;sex abuse under wraps
     If randy=1 And deviant>0 And CheckActive(guy)=1 And headGender(charHead1(guy))=1 Then GetEvent(guy,52) ;sex abuse exposed!
     If guy<>fedChampWorld(fed) And fedChampWorld(fed)>0 And charFed(fedChampWorld(fed))=charFed(guy)
      randy=Rnd(0,120-charPop(guy))
      If randy=0 And charPop(guy)>charPop(fedChampWorld(fed))+10 Then GetEvent(guy,53) ;champ isn't popular
      randy=Rnd(0,120-charEnd(guy))
      If randy=0 And charEnd(guy)>charEnd(fedChampWorld(fed))+10 Then GetEvent(guy,54) ;champ isn't fit
      randy=Rnd(0,120-charStr(guy))
      If randy=0 And charStr(guy)>charStr(fedChampWorld(fed))+10 Then GetEvent(guy,55) ;champ isn't strong
      randy=Rnd(0,120-charSkl(guy))
      If randy=0 And charSkl(guy)>charSkl(fedChampWorld(fed))+10 Then GetEvent(guy,56) ;champ isn't technical
      randy=Rnd(0,120-charAgl(guy))
      If randy=0 And charAgl(guy)>charAgl(fedChampWorld(fed))+10 Then GetEvent(guy,57) ;champ isn't agile
      randy=Rnd(0,120-charCharm(guy))
      If randy=0 And charCharm(guy)>charCharm(fedChampWorld(fed))+10 Then GetEvent(guy,58) ;champ isn't charismatic
      randy=Rnd(0,120-charTough(guy))
      If randy=0 And charTough(guy)>charTough(fedChampWorld(fed))+10 Then GetEvent(guy,59) ;champ isn't tough
      randy=Rnd(0,120-charAtt(guy))
      If randy=0 And charAtt(guy)>charAtt(fedChampWorld(fed))+10 Then GetEvent(guy,60) ;champ isn't nice
      randy=Rnd(0,charAge(guy)*4)
      If randy=0 And charAge(guy)<retireAge And charAge(fedChampWorld(fed))>retireAge Then GetEvent(guy,61) ;champ isn't young
     EndIf
     randy=Rnd(0,100)
     If randy=0 And charPop(guy)>50 And charCharm(guy)>50 
      If charAtt(guy)<35 And charHeel(guy)=1 Then GetEvent(guy,62) ;leads mutiny
      If charAtt(guy)>70 And charHeel(guy)=0 Then GetEvent(guy,63) ;leads loyalty
     EndIf
     randy=Rnd(0,1000)
     If randy=<1 Then GetEvent(guy,64) ;special move change
     If randy=2 Then GetEvent(guy,65) ;move set change
     If randy=3 Then GetEvent(guy,66) ;submission change
     If randy=4 Then GetEvent(guy,67) ;attack change
     If randy=5 Then GetEvent(guy,68) ;taunt change
     randy=Rnd(0,50)
     If charInjury(guy)>2 And randy=0 And fedProd(fed,2)=prodTime(2) Then GetEvent(guy,69) ;injury getting better
     If fedProd(fed,2)=prodTime(2) Then randy=Rnd(0,charTough(guy)*2) Else randy=Rnd(0,charTough(guy))
     If charInjury(guy)>2 And randy=0 Then GetEvent(guy,70) ;injury gets worse
     If fedProd(fed,2)=prodTime(2) Then randy=Rnd(0,charTough(guy)*10) Else randy=Rnd(0,charTough(guy)*5)
     If charInjury(guy)=>10 And randy=0 Then GetEvent(guy,71) ;injury causes death
     randy=Rnd(0,300)
     If randy=0 Then GetEvent(guy,72) ;new music
     randy=Rnd(0,(105-charAtt(guy))*3)
     If randy=<1 And fedMoney(fed)=<0 And charContract(guy)>0 Then GetEvent(guy,73) ;pay cut
     If randy=2 And fedMoney(fed)=<0 And charContract(guy)>0 Then GetEvent(guy,74) ;work for free!
     randy=Rnd(0,200)
     If randy=0 And charRealFriend(guy)>0 And charFed(guy)<>charFed(charRealFriend(guy)) And charFed(charRealFriend(guy))>0 Then GetEvent(guy,75) ;suggest buying friend
     If randy=1 And charRealEnemy(guy)>0 And charFed(guy)=charFed(charRealEnemy(guy)) Then GetEvent(guy,76) ;suggest releasing enemy
     randy=Rnd(0,(120-charCharm(guy))*6)
     If randy=0 And CheckActive(guy)=1 Then GetEvent(guy,77) ;media appearance
     If randy=1 And CheckActive(guy)=1 And charCharm(guy)=>60 Then GetEvent(guy,78) ;TV show appearance
     If randy=2 And CheckActive(guy)=1 And charCharm(guy)=>70 Then GetEvent(guy,79) ;movie appearance
     randy=Rnd(0,600)
     If randy=0 And charMatches(guy)>0 Then GetEvent(guy,80) ;net criticism
     If randy=1 And charMatches(guy)>0 Then GetEvent(guy,81) ;media criticism
     If randy=2 And charMatches(guy)>0 Then GetEvent(guy,82) ;media praise
     randy=Rnd(0,800)
     If randy=0 And CheckActive(guy)=1 Then GetEvent(guy,83) ;bereaved
     If randy=1 And CheckActive(guy)=1 Then GetEvent(guy,84) ;vacation
     randy=Rnd(0,200) : stuffleft=0
     For count=1 To 19
      If fedProd(fed,count)=0 And count<>fedProducer(fed) And fedMoney(fed)>0 Then stuffleft=1
     Next
     If randy=0 And stuffleft=1 Then GetEvent(guy,85) ;production suggestion
     randy=Rnd(0,charTough(guy)*10)
     If randy=0 And CheckActive(guy)=1 And (charPop(guy)=>75 Or fedChampWorld(fed)=guy Or fedChampInter(fed)=guy) Then GetEvent(guy,86) ;anxiety attack
     randy=Rnd(0,charAtt(guy)*5)
     If randy=0 And CheckActive(guy)=1 Then GetEvent(guy,87) ;hasn't turned up
     randy=Rnd(0,charAtt(guy)*5)
     If randy=0 And CheckActive(guy)=1 Then GetEvent(guy,88) ;turned up drunk
     ;attribute fluctuations
     randy=Rnd(0,(charAtt(guy)+10)*20)
     If randy=1 And charEnd(guy)>50 And charTrain(guy)<>2 Then GetEvent(guy,150) ;stamina plummets
     If randy=2 And charStr(guy)>50 And charTrain(guy)<>3 Then GetEvent(guy,151) ;strength plummets
     If randy=3 And charSkl(guy)>50 And charTrain(guy)<>4 Then GetEvent(guy,152) ;skill plummets
     If randy=4 And charAgl(guy)>30 And charTrain(guy)<>5 Then GetEvent(guy,153) ;agility plummets
     If randy=5 And charCharm(guy)>50 And charTrain(guy)<>6 Then GetEvent(guy,154) ;charisma plummets
     If randy=6 And charCharm(guy)>50 And charTrain(guy)<>7 Then GetEvent(guy,155) ;toughness plummets
     randy=Rnd(0,20)
     If randy=0 And charRoided(guy)=1 And charTrain(guy)<>8 Then GetEvent(guy,156) ;body weakens due to steroids
     randy=Rnd(0,(110-charAtt(guy))*20)
     If randy=1 And charEnd(guy)<80 And charAge(guy)<retireAge Then GetEvent(guy,160) ;stamina soars
     If randy=2 And charStr(guy)<80 And charAge(guy)<retireAge Then GetEvent(guy,161) ;strength soars
     If randy=3 And charSkl(guy)<80 And charAge(guy)<retireAge Then GetEvent(guy,162) ;skill soars
     If randy=4 And charAgl(guy)<70 And charAge(guy)<retireAge Then GetEvent(guy,163) ;agility soars
     If randy=5 And charCharm(guy)<80 And charAge(guy)<retireAge Then GetEvent(guy,164) ;charisma soars
     If randy=6 And charCharm(guy)<80 And charAge(guy)<retireAge Then GetEvent(guy,165) ;toughness soars
    EndIf ;if not booker
   EndIf ;if fed=1
   ;OTHER FEDS
   If fed=>2 And KeyDown(48)=0
    randy=Rnd(0,6-GetValueRating(guy))
    If fed=5 And GetValueRating(guy)=<2 Then randy=Rnd(0,100)
    If randy=0 And charContract(guy)=0 And fed<>6 Then GetEvent(guy,200) ;wrestler left
    randy=Rnd(0,GetValueRating(guy)*3)
    If randy=0 And GetWages(fed)>(fedPop(fed)*fedPop(fed))*30 And fed<>5 And fed<>6 And fedMoney(fed)>charSalary(guy)*charContract(guy) And fedMoney(fed)<1000000 Then GetEvent(guy,201);wrestler released 
    ;deathes and injuries
    If CheckActive(guy)=1
     randy=Rnd(0,8000)
     If randy=0 Then GetEvent(guy,202) ;domestic cripple
     If randy=1 Then GetEvent(guy,203) ;domestic death
     If randy=2 Or randy=3 Then GetEvent(guy,204) ;match cripple
     If randy=4 And fedRep(charFed(guy))<50 Then GetEvent(guy,205) ;match death
     If randy=>5 And randy=<8 And charHap(guy)=<20 Then GetEvent(guy,206) ;suicide
     If randy=9 And randy=<12 And charAge(guy)=>50 Then GetEvent(guy,207) ;old age
     If randy=>13 And randy=<100 And charAge(guy)=>70 Then GetEvent(guy,207) ;very old age
     If randy=101 And GetValueRating(guy)=>3 Then GetEvent(guy,208) ;steroids
    EndIf   
   EndIf
 Next
 CheckNewLimits()
 ;FEDERATION NEWS
 If fed=1
  ;random stuff
  randy=Rnd(0,110-fedPop(fed))
  If randy=0 Then GetEvent(0,130) ;net criticism
  randy=Rnd(0,fedRep(fed)+10)
  If randy=0 Then GetEvent(0,131) ;media criticism
  randy=Rnd(0,110-fedRep(fed))
  If randy=0 Then GetEvent(0,132) ;media praise
  randy=Rnd(0,110-fedPop(fed))
  If randy=0 Then GetEvent(0,133) ;net leak
  randy=Rnd(0,30) : roided=0
  For count=1 To fedSize(fed)
   If charRoided(fedRoster(fed,count))=1 Then roided=1
  Next
  If randy=0 And roided=1 And fedProd(fed,5)=prodTime(5) Then GetEvent(0,134) ;steroid scandal
  randy=Rnd(0,125-fedRep(fed))
  If randy=0 And fedRep(fed)>50 Then GetEvent(0,135) ;Tv network bonus
  randy=Rnd(0,20+fedPop(fed))
  If randy=0 And fedRep(fed)>40 And fedPop(fed)<75 Then GetEvent(0,136) ;local company invests
  randy=Rnd(0,200-fedPop(fed))
  If randy=0 Then GetEvent(-3,137) ;video game
  randy=Rnd(0,300)
  If randy=0 And fedMoney(fed)>0 Then GetEvent(0,138) ;robbed!
  randy=Rnd(0,fedRep(fed)+20)
  If randy=0 And fedRep(fed)<50 And fedPop(fed)=>70 Then GetEvent(0,139) ;sued for bad influence!
  randy=Rnd(0,fedRep(fed)+10)
  If randy=0 And fedRep(fed)<50 Then GetEvent(0,140) ;criticised for bad influence!
  If produced=0
   randy=Rnd(0,1000)
   If randy=0 And fedProd(fed,2)=prodTime(2) Then GetEvent(-1,170) ;physio expired
   If randy=1 And fedProd(fed,3)=prodTime(3) Then GetEvent(-1,171) ;insurance expired
   If randy=2 And fedProd(fed,4)=prodTime(4) Then GetEvent(-1,172) ;steroids expired
   If randy=3 And fedProd(fed,8)=prodTime(8) Then GetEvent(-1,173) ;sound expired
   If randy=4 And fedProd(fed,9)=prodTime(9) Then GetEvent(-1,174) ;lighting expired
   If randy=5 And fedProd(fed,10)=prodTime(10) Then GetEvent(-1,175) ;video expired
   If randy=6 And fedProd(fed,12)=prodTime(12) Then GetEvent(-1,176) ;pyro expired
   If randy=7 And fedProd(fed,13)=prodTime(13) Then GetEvent(-1,177) ;cage expired
   If randy=8 And fedProd(fed,14)=prodTime(14) Then GetEvent(-1,178) ;items expired
   If randy=9 And fedProd(fed,15)=prodTime(15) Then GetEvent(-1,179) ;weapons expired
   If randy=10 And fedProd(fed,19)=prodTime(19) Then GetEvent(-1,180) ;union expired
   If randy=11 And fedProd(fed,11)=prodTime(11) Then GetEvent(-1,188) ;fire expired
   randy=Rnd(0,fedRep(fed)+5)
   If randy=0 And fedProd(fed,5)=prodTime(5) And showPos(1)<>1 And fedRep(fed)<40 Then GetEvent(-2,181) ;blading banned
   randy=Rnd(0,fedRep(fed)+5)
   If randy=0 And fedProd(fed,12)=prodTime(12) And showPos(1)<>1 And fedRep(fed)<40 Then GetEvent(-2,182) ;pyro banned
   randy=Rnd(0,fedRep(fed)+5)
   If randy=0 And fedProd(fed,13)=prodTime(13) And showPos(1)<>1 And fedRep(fed)<40 Then GetEvent(-2,183) ;cage banned
   randy=Rnd(0,fedRep(fed)+5)
   If randy=0 And fedProd(fed,14)=prodTime(14) And showPos(1)<>1 And fedRep(fed)<40 Then GetEvent(-2,184) ;items banned
   randy=Rnd(0,fedRep(fed)+5)
   If randy=0 And fedProd(fed,15)=prodTime(15) And showPos(1)<>1 And fedRep(fed)<40 Then GetEvent(-2,185) ;weapons banned
   randy=Rnd(0,fedRep(fed)+5)
   If randy=0 And fedProd(fed,16)=prodTime(16) And showPos(1)<>1 And fedRep(fed)<40 Then GetEvent(-2,186) ;promos banned
   randy=Rnd(0,105-fedPop(fed))
   If randy=0 And fedProd(fed,19)=prodTime(19) And showPos(1)<>1 Then GetEvent(-2,187) ;union banned
   randy=Rnd(0,fedRep(fed)+5)
   If randy=0 And fedProd(fed,11)=prodTime(11) And showPos(1)<>1 And fedRep(fed)<40 Then GetEvent(-2,189) ;fire banned
  EndIf
  injuries=0
  For count=1 To fedSize(fed)
   If charInjury(fedRoster(fed,count))>0 Then injuries=injuries+1
  Next
  randy=Rnd(0,1)
  If randy=0 And injuries=>5 Then GetEvent(0,116) ;too many injuries!
  ;urgent stuff
  randy=Rnd(0,5)
  If KeyDown(57) Then randy=0 ;FORCE!
  If randy=0 And interFed=0 And fedProd(fed,19)=prodTime(19) Then GetEvent(0,115) ;interpromotional challenge
  CountAvailable()
  If fedAvailable(fed)<3 Then GetEvent(-2,100) ;fed not functional
  If fedAvailable(fed)=3 And fedAvailable(fed)<10 Then GetEvent(-2,101) ;fed size warning
  entWages=GetWages(1)
  If entWages>(fedPop(fed)*fedPop(fed))*20 Then GetEvent(-2,102) ;fed not profitable
  If fedMoney(1)>0 And fedMoney(1)<10000 Then GetEvent(-2,103) ;fed funds low
  If fedMoney(1)<0 Then GetEvent(-2,104) ;fed in debt
  If charFed(fedChampWorld(fed))<>fed Or fedChampWorld(fed)=0 Then GetEvent(0,105) ;need world champ
  If charFed(fedChampInter(fed))<>fed Or fedChampInter(fed)=0 Then GetEvent(0,106) ;need inter champ
  If charFed(fedChampTag1(fed))<>fed Or fedChampTag1(fed)=0 Then GetEvent(0,107) ;need tag champs
  If GetFaces(1)<GetHeels(1)-5 Or GetFaces(1)=<1 Then GetEvent(0,108) ;need more faces
  If GetHeels(1)<GetFaces(1)-5 Or GetHeels(1)=<1 Then GetEvent(0,109) ;need more heels
  If week=interWeek-1 And month=interMonth Then GetEvent(0,113) ;interpromotional soon!
  If showPos(1)=1 And showOldPos(1)<>1 Then GetEvent(-2,120) ;reached number one!
  If showPos(1)<>1 And showOldPos(1)=1 Then GetEvent(-2,121) ;lost number one!
  If produced>0 Then GetEvent(-1,122) ;just produced
  stuffleft=0
  For count=1 To 19
   If fedProd(fed,count)<prodTime(count) And count<>fedProducer(fed) And fedMoney(fed)>prodFee(count) Then stuffleft=1
  Next
  If produced=0 And fedProducer(fed)=20 And stuffleft=1 Then GetEvent(-1,123) ;producing nothing
  If halted=1 And fedProducer(fed)>0 And fedProducer(fed)<>20 Then GetEvent(-1,124) ;can't afford
  If week=3 Then GetEvent(-2,110) ;PPV soon
  If week=4 Then GetEvent(-2,111) ;PPV today
 EndIf
 ;rival fed events
 If fed=>2
  If charFed(fedBooker(fed))<>fed Or charContract(fedBooker(fed))=0 Then GetEvent(0,220) ;new booker
  If fed=2 Or fed=3 Or fed=4
   randy=Rnd(0,GetValueRating(fedChampWorld(fed))*3)
   If randy=0 Or charFed(fedChampWorld(fed))<>fed Then GetEvent(0,221) ;new world champ
   If showPos(fed)=1 And showOldPos(fed)<>1 Then GetEvent(0,223) ;reached number one!
  If showPos(fed)<>1 And showOldPos(fed)=1 Then GetEvent(0,224) ;lost number one!
  EndIf
  randy=Rnd(0,fedSize(fed)) 
  If (fed=2 Or fed=3 Or fed=4) And randy=<6 And KeyDown(48)=0
   randy=Rnd(1,5)
   If randy=1 And fedMoney(fed)>5000 Then negStance=1 : GetEvent(0,222) ;buy * wrestler
   If randy=2 And fedMoney(fed)>20000 Then negStance=2 : GetEvent(0,222) ;buy ** wrestler
   If randy=3 And fedMoney(fed)>50000 Then negStance=3 : GetEvent(0,222) ;buy *** wrestler
   If randy=4 And fedMoney(fed)>100000 Then negStance=4 : GetEvent(0,222) ;buy **** wrestler
   If randy=5 And fedMoney(fed)>250000 Then negStance=5 : GetEvent(0,222) ;buy ***** wrestler
  EndIf
 EndIf
 If fed=6 And week=interWeek And month=interMonth Then GetEvent(0,112) ;interpromotional tonight!
 ;frame rating
 timer=CreateTimer(frate)
 go=0 : gotim=0 : cyc=1 : foc=eFoc(1)
 If no_events=0 Then go=1 : cyc=0
 While go=0
  ;ffffff FRAME RATE LOOP ffffffff 
  frames=WaitTimer(timer)
  For tcount=1 To frames
	Cls
	
	keytim=keytim-1
	If keytim<1 Then keytim=0
	
	gotim=gotim+1	
	If gotim>50
	 If foc=0 And keytim=0
	  If charHealth(eChar(cyc))<charNewHealth(eChar(cyc)) Then charHealth(eChar(cyc))=charHealth(eChar(cyc))+1 : keytim=2
	  If charHealth(eChar(cyc))>charNewHealth(eChar(cyc)) Then charHealth(eChar(cyc))=charHealth(eChar(cyc))-1 : keytim=2
	  If charHealth(eChar(cyc))=charNewHealth(eChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=1 And keytim=0
	  If charPop(eChar(cyc))<charNewPop(eChar(cyc)) Then charPop(eChar(cyc))=charPop(eChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charPop(eChar(cyc))>charNewPop(eChar(cyc)) Then charPop(eChar(cyc))=charPop(eChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charPop(eChar(cyc))=charNewPop(eChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=2 And keytim=0
	  If charEnd(eChar(cyc))<charNewEnd(eChar(cyc)) Then charEnd(eChar(cyc))=charEnd(eChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charEnd(eChar(cyc))>charNewEnd(eChar(cyc)) Then charEnd(eChar(cyc))=charEnd(eChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charEnd(eChar(cyc))=charNewEnd(eChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=3 And keytim=0
	  If charStr(eChar(cyc))<charNewStr(eChar(cyc)) Then charStr(eChar(cyc))=charStr(eChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charStr(eChar(cyc))>charNewStr(eChar(cyc)) Then charStr(eChar(cyc))=charStr(eChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charStr(eChar(cyc))=charNewStr(eChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=4 And keytim=0
	  If charSkl(eChar(cyc))<charNewSkl(eChar(cyc)) Then charSkl(eChar(cyc))=charSkl(eChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charSkl(eChar(cyc))>charNewSkl(eChar(cyc)) Then charSkl(eChar(cyc))=charSkl(eChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charSkl(eChar(cyc))=charNewSkl(eChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=5 And keytim=0
	  If charAgl(eChar(cyc))<charNewAgl(eChar(cyc)) Then charAgl(eChar(cyc))=charAgl(eChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charAgl(eChar(cyc))>charNewAgl(eChar(cyc)) Then charAgl(eChar(cyc))=charAgl(eChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charAgl(eChar(cyc))=charNewAgl(eChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=6 And keytim=0
	  If charCharm(eChar(cyc))<charNewCharm(eChar(cyc)) Then charCharm(eChar(cyc))=charCharm(eChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charCharm(eChar(cyc))>charNewCharm(eChar(cyc)) Then charCharm(eChar(cyc))=charCharm(eChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charCharm(eChar(cyc))=charNewCharm(eChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=7 And keytim=0
	  If charTough(eChar(cyc))<charNewTough(eChar(cyc)) Then charTough(eChar(cyc))=charTough(eChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charTough(eChar(cyc))>charNewTough(eChar(cyc)) Then charTough(eChar(cyc))=charTough(eChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charTough(eChar(cyc))=charNewTough(eChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=8 And keytim=0
	  If charHap(eChar(cyc))<charNewHap(eChar(cyc)) Then charHap(eChar(cyc))=charHap(eChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charHap(eChar(cyc))>charNewHap(eChar(cyc)) Then charHap(eChar(cyc))=charHap(eChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charHap(eChar(cyc))=charNewHap(eChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If foc=9 And keytim=0
	  If charAtt(eChar(cyc))<charNewAtt(eChar(cyc)) Then charAtt(eChar(cyc))=charAtt(eChar(cyc))+1 : PlaySound sMenuSelect : keytim=10
	  If charAtt(eChar(cyc))>charNewAtt(eChar(cyc)) Then charAtt(eChar(cyc))=charAtt(eChar(cyc))-1 : PlaySound sMenuSelect : keytim=10
	  If charAtt(eChar(cyc))=charNewAtt(eChar(cyc)) And keytim=0 Then foc=foc+1 : keytim=20 : PlaySound sMenuBrowse
	 EndIf
	 If KeyDown(keyProceed) Or JoyDown(1) Or MouseClick(1) Or KeyDown(keyEscape)
	  If keytim=0
	   If foc=10 Then cyc=cyc+1 : foc=eFoc(cyc) : keytim=20 : PlaySound sMenuBrowse : gotim=0
	   If cyc>no_events Then cyc=no_events : foc=10 : go=1
	  Else
	   If foc<10 Then keytim=keytim-8
	  EndIf
	 EndIf
	 ;kill game!
	 If KeyDown(56) And KeyDown(45) Then go=-10
	EndIf
		
  Next
  ;fffff END OF FRAME RATING fffffffff

  ;DISPLAY
  TileImage gFedTile
  If eEvent(cyc)=112 Then DrawImage fedLogo(1),400,120 Else DrawImage fedLogo(fed),400,120
  ;office
  DrawImage gOffice,400,320
  ;DrawImage gLegsFlip,460,350,charLegs1(fedBooker(fed))-1
  If eEvent(cyc)=112
   DrawImage gBodiesFlip,459,296,charBody2(fedBooker(1))-1
   DrawImage gHeadsFlip,461,292,charHead2(fedBooker(1))-1
  Else
   DrawImage gBodiesFlip,459,296,charBody2(fedBooker(fed))-1
   DrawImage gHeadsFlip,461,292,charHead2(fedBooker(fed))-1
  EndIf
  DrawImage gDesk,450,360
  ;fed stats
  If eChar(cyc)=<0
   If eEvent(cyc)=115 Then DrawFedStats(interFed) Else DrawFedStats(fed)
  EndIf
  ;visitor stats
  If gotim=>0 And eChar(cyc)>0
   If charFed(eChar(cyc))<>0
    If eEvent(cyc)=46 Or eEvent(cyc)=47 Or eEvent(cyc)=48
     DrawImage gLegs,330,359,charLegs1(eChar(cyc))-1
     DrawImage gBodies,331,303,charBody1(eChar(cyc))-1
     DrawImage gHeads,329,298,charHead1(eChar(cyc))-1
    Else
     DrawImage gLegs,330,359,charLegs2(eChar(cyc))-1
     DrawImage gBodies,331,303,charBody2(eChar(cyc))-1
     DrawImage gHeads,329,298,charHead2(eChar(cyc))-1
    EndIf
   EndIf
   If eEvent(cyc)<>115 Then DrawStats(eChar(cyc),3)
  EndIf
  If eChar(cyc)=-1 Then DrawImage gProdGuys,325,337
  If eChar(cyc)=-2 Then DrawImage gNetGuys,325,337
  If eChar(cyc)=-3 ;MDickie!
   DrawImage gLegs,330,359,charLegs2(20)-1
   DrawImage gBodies,331,303,charBody2(20)-1
   DrawImage gHeads,329,298,charHead2(20)-1
  EndIf
  ;highlighter
  If gotim=>50
   Color 255,100,0
   If foc=0 Then Rect 64,60,54,9,0
   If foc=1 Then Rect 128,80,80,15,0
   If foc=2 Then Rect 128,95,80,15,0
   If foc=3 Then Rect 128,110,80,15,0
   If foc=4 Then Rect 128,125,80,15,0
   If foc=5 Then Rect 128,140,80,15,0
   If foc=6 Then Rect 219,80,87,15,0
   If foc=7 Then Rect 219,95,87,15,0
   If foc=8 Then Rect 219,110,87,15,0
   If foc=9 Then Rect 219,125,87,15,0
  EndIf
  ;event description
  If gotim>20
   If KeyDown(16) Then eEvent(cyc)=86 ;TESTER!
   If eChar(cyc)>0
    If headGender(charHead1(eChar(cyc)))=1 Then g=1 Else g=0 ;get gender!
   EndIf
   SetFont font2
   Color 255,255,255
   ;standard wrestler events
   If eEvent(cyc)=1
    Text 400,505,charName$(eChar(cyc))+" has returned from injury.",1,1
   EndIf
   If eEvent(cyc)=2
    Text 400,505,charName$(eChar(cyc))+" has returned from "+Lower$(His$(g))+" absence.",1,1
   EndIf
   If eEvent(cyc)=3
    Text 400,505,charName$(eChar(cyc))+" has returned from training.",1,1
   EndIf
   If eEvent(cyc)=4
    Text 400,487,charName$(eChar(cyc))+"'s contract expires next week! If you don't renew it,",1,1
    Text 400,515,"this might very well be "+Lower$(His$(g))+" last night with the company...",1,1
   EndIf
   If eEvent(cyc)=5
    Text 400,487,"At the age of "+retireAge+", "+charName$(eChar(cyc))+" is at "+Lower$(His$(g))+" physical peak.",1,1
    Text 400,515,"Technically, "+Lower$(He$(g))+" is as good as "+Lower$(He$(g))+" will ever be...",1,1
   EndIf
   If eEvent(cyc)=6
    Text 400,487,"At the age of "+charAge(eChar(cyc))+", "+charName$(eChar(cyc))+" is too old to respond",1,1
    Text 400,515,"to the '"+textTrain$(charTrain(eChar(cyc)))+"' training programme...",1,1
   EndIf
   If eEvent(cyc)=7
    Text 400,505,charName$(eChar(cyc))+" is a little upset that "+Lower$(He$(g))+" wasn't used on last week's show.",1,1
   EndIf
   If eEvent(cyc)=8
    Text 400,487,charName$(eChar(cyc))+" is extremely upset about being left out of last week's show.",1,1
    Text 400,515,He$(g)+" has walked out on us and will not be available until "+Lower$(He$(g))+" returns...",1,1
   EndIf
   If eEvent(cyc)=9
    Text 400,505,charName$(eChar(cyc))+" has arrived to work for us!",1,1
   EndIf
   If eEvent(cyc)=10
    Text 400,505,charName$(eChar(cyc))+" is pleased that "+charName$(charRealFriend(eChar(cyc)))+" has joined the company...",1,1
   EndIf
   If eEvent(cyc)=11
    Text 400,505,charName$(eChar(cyc))+" is upset about "+charName$(charRealEnemy(eChar(cyc)))+" joining the company...",1,1
   EndIf
   If eEvent(cyc)=12
    Text 400,480,charName$(eChar(cyc))+" is working without a contract! ",1,1
    Text 400,505,"If we want to secure "+Lower$(His$(g))+" services we should draw up a new one.",1,1
    Text 400,530,"If not, we should release "+Him$(g)+" as soon as possible...",1,1
   EndIf
   If eEvent(cyc)=99
    Text 400,487,charName$(eChar(cyc))+" has left to work for "+fedName$(charFed(eChar(cyc)))+".",1,1
    Text 400,515,He$(g)+" wasn't under contract so "+Lower$(He$(g))+"'s within "+Lower$(His$(g))+" rights to do so...",1,1
   EndIf
   ;random wrestler events
   If eEvent(cyc)=20
    Text 400,487,charName$(eChar(cyc))+" has made a miraculous recovery from "+Lower$(His$(g))+" injury!",1,1
    Text 400,515,He$(g)+" feels fit enough to return to action right away...",1,1
   EndIf
   If eEvent(cyc)=21
    Text 400,487,charName$(eChar(cyc))+" has made a welcome return to the active roster!",1,1
    Text 400,515,He$(g)+" was missing the limelight and couldn't wait to get back...",1,1
   EndIf
   If eEvent(cyc)=22
    Text 400,487,charName$(eChar(cyc))+" is extremely unhappy with "+Lower$(His$(g))+" role in the company.",1,1
    Text 400,515,He$(g)+" has walked out on us and will not be available until "+Lower$(He$(g))+" returns...",1,1
   EndIf
   If eEvent(cyc)=23
    ChannelPitch chSong,22000
    Text 400,480,charName$(eChar(cyc))+" has been exposed as a steroid user!!! Naturally",1,1
    Text 400,505,Lower$(His$(g))+" popularity, and that of the company, has plummeted as a result.",1,1
    Text 400,530,"Worse still, "+Lower$(He$(g))+" has been banned from wrestling for "+charVacant(eChar(cyc))+" weeks...",1,1
   EndIf
   If eEvent(cyc)=24
    Text 400,487,charName$(eChar(cyc))+" has become ill and is feeling terrible.",1,1
    Text 400,515,His$(g)+" health has plummeted, but it should only be temporary...",1,1
   EndIf
   If eEvent(cyc)=25
    Text 400,487,charName$(eChar(cyc))+" incurred a domestic injury whilst at home.",1,1
    Text 400,515,He$(g)+" will not be able to wrestle for "+charInjury(eChar(cyc))+" weeks...",1,1
   EndIf
   If eEvent(cyc)=26
    ChannelPitch chSong,22000
    Text 400,480,charName$(eChar(cyc))+" was involved in a horrific car accident on "+Lower$(His$(g))+" way",1,1
    Text 400,505,"to the arena. "+He$(g)+" has been rushed to hospital, where doctors fear "+Lower$(He$(g))+" may",1,1
    Text 400,530,"be paralysed. His wrestling career is almost certainly over...",1,1
   EndIf
   If eEvent(cyc)=27
    ChannelPitch chSong,22000
    Text 400,480,charName$(eChar(cyc))+" was involved in a horrific car accident on "+Lower$(His$(g))+" way",1,1
    Text 400,505,"to the arena. Emergency medics did their best, but they were not able to",1,1
    Text 400,530,"resuscitate "+Him$(g)+". "+He$(g)+" has died as a result of "+Lower$(His$(g))+" injuries. "+He$(g)+" was "+charAge(eChar(cyc))+"...",1,1
   EndIf
   If eEvent(cyc)=28
    ChannelPitch chSong,22000
    Text 400,470,charName$(eChar(cyc))+" was the target of a brutal sabotage attempt last night.",1,1
    Text 400,495,His$(g)+" legs were broken and "+Lower$(He$(g))+" was stabbed repeatedly. "+He$(g)+" may never",1,1
    Text 400,520,"wrestle again. The "+fedShort$(charFed(charRealEnemy(eChar(cyc))))+" wrestler '"+charName$(charRealEnemy(eChar(cyc)))+"' is thought to be responsible.",1,1
    Text 400,545,"The attacker has been jailed for "+charVacant(charRealEnemy(eChar(cyc)))+" weeks...",1,1
   EndIf
   If eEvent(cyc)=29
    ChannelPitch chSong,22000
    Text 400,480,charName$(eChar(cyc))+" was found dead in "+Lower$(His$(g))+" hotel room this morning.",1,1
    Text 400,505,He$(g)+" had been depressed with "+Lower$(His$(g))+" life and career for some time, and is",1,1
    Text 400,530,"thought to have committed suicide. "+He$(g)+" was "+charAge(eChar(cyc))+"...",1,1
   EndIf
   If eEvent(cyc)=30
    ChannelPitch chSong,22000
    Text 400,480,charName$(eChar(cyc))+" died peacefully in "+Lower$(His$(g))+" sleep late last night.",1,1
    Text 400,505,"The "+charAge(eChar(cyc))+" year old is thought to have died of old age.",1,1
    Text 400,530,His$(g)+" contribution to the wrestling industry will not be forgotten...",1,1
   EndIf
   If eEvent(cyc)=31
    ChannelPitch chSong,22000
    Text 400,480,charName$(eChar(cyc))+" had a massive heart attack whilst at the gym.",1,1
    Text 400,505,He$(g)+" was taken to hospital but did not recover. "+He$(g)+" died a few hours ago.",1,1
    Text 400,530,His$(g)+" death is thought to have been caused by steroid abuse. "+He$(g)+" was "+charAge(eChar(cyc))+".",1,1
   EndIf
   If eEvent(cyc)=32
    Text 400,487,charName$(eChar(cyc))+" suffered an injury whilst training this morning.",1,1
    Text 400,515,He$(g)+"'s been taken off the programme and will be out for "+charInjury(eChar(cyc))+" weeks...",1,1
   EndIf
   If eEvent(cyc)=33
    Text 400,487,charName$(eChar(cyc))+" has expressed great respect for you and the company.",1,1
    Text 400,515,He$(g)+" considers you a friend and vows to serve you well...",1,1
   EndIf
   If eEvent(cyc)=34
    Text 400,487,charName$(eChar(cyc))+" has developed a deep hatred for you and the company.",1,1
    Text 400,515,"We can expect this disrespectful attitude to cause problems...",1,1
   EndIf
   If eEvent(cyc)=35
    Text 400,487,charName$(eChar(cyc))+" got into a fight with "+charName$(charRealEnemy(eChar(cyc)))+" this afternoon!",1,1
    Text 400,515,"They're both beaten and exhausted before the show has even started...",1,1
   EndIf
   If eEvent(cyc)=36
    Text 400,487,charName$(eChar(cyc))+" got into an ugly fight with "+charName$(charRealEnemy(eChar(cyc)))+" today!",1,1
    Text 400,515,"Not only are they exhausted, but they're nursing slight injuries as well...",1,1
   EndIf
   If eEvent(cyc)=37
    Text 400,487,charName$(eChar(cyc))+" had a run in with the "+fedShort$(charFed(charRealEnemy(eChar(cyc))))+" wrestler '"+charName$(charRealEnemy(eChar(cyc)))+"' recently.",1,1
    Text 400,515,"A heated argument arose at a wrestling convention earlier in the week...",1,1
   EndIf
   If eEvent(cyc)=38
    Text 400,487,charName$(eChar(cyc))+" has become friends with the "+fedShort$(charFed(charRealFriend(eChar(cyc))))+" wrestler '"+charName$(charRealFriend(eChar(cyc)))+"'.",1,1
    Text 400,515,"The two met at a wrestling convention earlier in the week...",1,1
   EndIf
   If eEvent(cyc)=39
    Text 400,487,charName$(eChar(cyc))+" would like to suggest that "+Lower$(He$(g))+" have a run with the",1,1
    Text 400,515,"World Championship, which is currently held by "+charName$(fedChampWorld(fed))+"...",1,1
   EndIf
   If eEvent(cyc)=40
    Text 400,487,charName$(eChar(cyc))+" thinks that "+Lower$(He$(g))+" should work an angle against "+charName$(charEnemy(eChar(cyc)))+".",1,1
    Text 400,515,"They're both excited about the idea, and will proceed until told otherwise...",1,1
   EndIf
   If eEvent(cyc)=41
    Text 400,487,charName$(eChar(cyc))+" thinks that "+Lower$(He$(g))+" should be alligned with "+charName$(charFriend(eChar(cyc)))+".",1,1
    Text 400,515,"They're both excited about the idea, and will proceed until told otherwise...",1,1
   EndIf
   If eEvent(cyc)=42
    Text 400,487,charName$(eChar(cyc))+"'s recent change of image has failed to get over.",1,1
    Text 400,515,His$(g)+" popularity has taken a knock and "+Lower$(He$(g))+"'s a little upset about it...",1,1
   EndIf
   If eEvent(cyc)=43
    Text 400,487,charName$(eChar(cyc))+"'s new look has been well received by the fans!",1,1
    Text 400,515,His$(g)+" popularity is up and "+Lower$(He$(g))+"'s very excited about "+Lower$(His$(g))+" character...",1,1
   EndIf
   If eEvent(cyc)=44
    Text 400,487,charName$(eChar(cyc))+"'s recent "+textHeel$(charHeel(eChar(cyc)))+" turn isn't getting over.",1,1
    Text 400,515,His$(g)+" popularity has taken a knock and "+Lower$(He$(g))+"'s a little upset about it...",1,1
   EndIf
   If eEvent(cyc)=45
    Text 400,487,charName$(eChar(cyc))+"'s recent "+textHeel$(charHeel(eChar(cyc)))+" turn has been well received by the fans!",1,1
    Text 400,515,His$(g)+" popularity is up and "+Lower$(He$(g))+"'s very excited about "+Lower$(His$(g))+" character...",1,1
   EndIf
   If eEvent(cyc)=46 Or eEvent(cyc)=47
    Text 400,487,charName$(eChar(cyc))+" has made a slight adjustment to "+Lower$(His$(g))+" costume.",1,1
    Text 400,515,"Evidently, "+Lower$(He$(g))+"'s enthusiastic about "+Lower$(His$(g))+" character...",1,1
   EndIf
   If eEvent(cyc)=48
    Text 400,487,charName$(eChar(cyc))+" has completely redesigned "+Lower$(His$(g))+" costume!",1,1
    Text 400,515,He$(g)+"'s looking forward to debuting the new look...",1,1
   EndIf
   If eEvent(cyc)=49
    Text 400,487,charName$(eChar(cyc))+" seems to have fallen out with "+Lower$(His$(g))+" friend, "+charName$(charRealEnemy(eChar(cyc)))+".",1,1
    Text 400,515,"The two used to be inseperable but now there's a lot of tension...",1,1
   EndIf
   If eEvent(cyc)=50
    Text 400,487,charName$(eChar(cyc))+" and "+charName$(charRealFriend(eChar(cyc)))+" seem to have made peace with one another.",1,1
    Text 400,515,"There used to be a lot of heat there but now they're actually friends...",1,1
   EndIf
   If eEvent(cyc)=51
    Text 400,480,charName$(eChar(cyc))+" claims she was sexually harrassed by one of our guys!",1,1
    Text 400,505,"She won't reveal who it is and, thankfully, has agreed not to go public.",1,1
    Text 400,530,"She is, however, tremendously upset and has taken leave...",1,1
   EndIf
   If eEvent(cyc)=52
    ChannelPitch chSong,22000
    Text 400,480,charName$(eChar(cyc))+" claims she was sexually harrassed by "+charName$(charRealEnemy(eChar(cyc)))+"!",1,1
    Text 400,505,"She took the accusation public and both individuals are keeping a low profile.",1,1
    Text 400,530,"Naturally, the scandal has tarnished the reputations of all concerned...",1,1
   EndIf
   If eEvent(cyc)=53
    Text 400,487,charName$(eChar(cyc))+" thinks you're making a mistake by putting the",1,1
    Text 400,515,"World Championship on a less popular guy such as "+charName$(fedChampWorld(fed))+"...",1,1
   EndIf
   If eEvent(cyc)=54
    Text 400,487,charName$(eChar(cyc))+" thinks you're making a mistake by putting the",1,1
    Text 400,515,"World Championship on a less fit guy such as "+charName$(fedChampWorld(fed))+"...",1,1
   EndIf
   If eEvent(cyc)=55
    Text 400,487,charName$(eChar(cyc))+" thinks you're making a mistake by putting the",1,1
    Text 400,515,"World Championship on a weaker guy such as "+charName$(fedChampWorld(fed))+"...",1,1
   EndIf
   If eEvent(cyc)=56
    Text 400,487,charName$(eChar(cyc))+" thinks you're making a mistake by putting the",1,1
    Text 400,515,"World Championship on a less skilled guy such as "+charName$(fedChampWorld(fed))+"...",1,1
   EndIf
   If eEvent(cyc)=57
    Text 400,487,charName$(eChar(cyc))+" thinks you're making a mistake by putting the",1,1
    Text 400,515,"World Championship on a slower guy such as "+charName$(fedChampWorld(fed))+"...",1,1
   EndIf
   If eEvent(cyc)=58
    Text 400,487,charName$(eChar(cyc))+" thinks you're making a mistake by putting the",1,1
    Text 400,515,"World Championship on a less charismatic guy such as "+charName$(fedChampWorld(fed))+"...",1,1
   EndIf
   If eEvent(cyc)=59
    Text 400,487,charName$(eChar(cyc))+" thinks you're making a mistake by putting the",1,1
    Text 400,515,"World Championship on a more fragile guy such as "+charName$(fedChampWorld(fed))+"...",1,1
   EndIf
   If eEvent(cyc)=60
    Text 400,487,charName$(eChar(cyc))+" thinks you're making a mistake by putting the",1,1
    Text 400,515,"World Championship on a less respectable guy such as "+charName$(fedChampWorld(fed))+"...",1,1
   EndIf
   If eEvent(cyc)=61
    Text 400,487,charName$(eChar(cyc))+" thinks you're making a mistake by putting the",1,1
    Text 400,515,"World Championship on an older guy such as "+charName$(fedChampWorld(fed))+"...",1,1
   EndIf
   If eEvent(cyc)=62
    Text 400,480,charName$(eChar(cyc))+" has incited a revolt amongst our roster!",1,1
    Text 400,505,He$(g)+"'s been persuading "+Lower$(His$(g))+" fellow Heels to adopt "+Lower$(His$(g))+" bad attitude.",1,1
    Text 400,530,"Naturally, our Face wrestlers are disturbed by this behaviour...",1,1
   EndIf
   If eEvent(cyc)=63
    Text 400,480,charName$(eChar(cyc))+" has become a leader amongst our locker room.",1,1
    Text 400,505,He$(g)+"'s been persuading "+Lower$(His$(g))+" fellow Faces to adopt "+Lower$(His$(g))+" positive attitude.",1,1
    Text 400,530,"Unfortunately, our Heel wrestlers are riled by this behaviour...",1,1
   EndIf
   If eEvent(cyc)=64
    Text 400,487,charName$(eChar(cyc))+" has changed "+Lower$(His$(g))+" special to the "+movName$(movSpecial(charMovSpec(eChar(cyc))))+".",1,1
    Text 400,515,He$(g)+"'s very excited about debuting the new move...",1,1
   EndIf
   If eEvent(cyc)=65
    Text 400,487,charName$(eChar(cyc))+" has incorporated several new moves into "+Lower$(His$(g))+" arsenal.",1,1
    Text 400,515,He$(g)+"'s looking forward to introducing them in "+Lower$(His$(g))+" next match...",1,1
   EndIf
   If eEvent(cyc)=66
    Text 400,487,charName$(eChar(cyc))+" has revised "+Lower$(His$(g))+" selection of ground holds.",1,1
    Text 400,515,He$(g)+"'s looking forward to using the new moves...",1,1
   EndIf
   If eEvent(cyc)=67
    Text 400,487,charName$(eChar(cyc))+" has developed a different selection of attacks.",1,1
    Text 400,515,He$(g)+"'s very excited about using them in "+Lower$(His$(g))+" next match...",1,1
   EndIf
   If eEvent(cyc)=68
    Text 400,487,charName$(eChar(cyc))+" has made a few alterations to "+Lower$(His$(g))+" in-ring demeanour.",1,1
    Text 400,515,He$(g)+"'s developed new ways of pinning, selling, and taunting...",1,1
   EndIf
   If eEvent(cyc)=69
    Text 400,487,charName$(eChar(cyc))+" seems to be responding well to physiotherapy.",1,1
    Text 400,515,His$(g)+" expected recovery time has been brought forward by a week...",1,1
   EndIf
   If eEvent(cyc)=70
    Text 400,487,charName$(eChar(cyc))+"'s injury appears to be worse than first thought.",1,1
    Text 400,515,His$(g)+" expected recovery time has been dragged back another week...",1,1
   EndIf
   If eEvent(cyc)=71
    ChannelPitch chSong,22000
    Text 400,480,charName$(eChar(cyc))+" has died as a result of "+Lower$(His$(g))+" recent injuries!!!",1,1
    Text 400,505,He$(g)+" was thought to be stable, but last night "+Lower$(He$(g))+" took a turn for the worse.",1,1
    Text 400,530,"Hospital staff were not able to resuscitate "+Him$(g)+". "+He$(g)+" was "+charAge(eChar(cyc))+"...",1,1
   EndIf
   If eEvent(cyc)=72
    Text 400,487,charName$(eChar(cyc))+" has come up with a new entrance theme.",1,1
    Text 400,515,He$(g)+"'s looking forward to debuting the new tune...",1,1
   EndIf
   If eEvent(cyc)=73
    Text 400,487,charName$(eChar(cyc))+" sympathizes with our financial plight.",1,1
    Text 400,515,He$(g)+"'s generously offered to take a pay cut until things pick up...",1,1
   EndIf
   If eEvent(cyc)=74
    Text 400,487,charName$(eChar(cyc))+" sympathizes with our financial plight.",1,1
    Text 400,515,"Incredibly, "+Lower$(He$(g))+"'s offered to work for FREE until things pick up!",1,1
   EndIf
   If eEvent(cyc)=75
    Text 400,487,charName$(eChar(cyc))+" would like to recommend that you acquire "+Lower$(His$(g))+" friend,",1,1
    Text 400,515,charName$(charRealFriend(eChar(cyc)))+", from "+fedName$(charFed(charRealFriend(eChar(cyc))))+"...",1,1
   EndIf
   If eEvent(cyc)=76
    Text 400,487,charName$(eChar(cyc))+" thinks you should release "+charName$(charRealEnemy(eChar(cyc)))+".",1,1
    Text 400,515,He$(g)+"'s sick of "+Him$(g)+", and generally feels "+Lower$(He$(g))+" brings little to the company...",1,1
   EndIf
   If eEvent(cyc)=77
    Text 400,480,charName$(eChar(cyc))+" won't be available this week as",1,1
    Text 400,505,Lower$(He$(g))+"'s been asked to appear on various TV and radio shows.",1,1
    Text 400,530,"The exposure should do our popularity some good though...",1,1
   EndIf
   If eEvent(cyc)=78
    Text 400,480,charName$(eChar(cyc))+" has left to film "+Lower$(His$(g))+" role in a forthcoming",1,1
    Text 400,505,"TV show. "+He$(g)+"'ll be gone for "+charVacant(eChar(cyc))+" weeks, but "+Lower$(His$(g)),1,1
    Text 400,530,"appearance should give our popularity a boost...",1,1
   EndIf
   If eEvent(cyc)=79
    Text 400,480,charName$(eChar(cyc))+" has left to film "+Lower$(His$(g))+" role in a forthcoming",1,1
    Text 400,505,"action movie! "+He$(g)+"'ll be gone for "+charVacant(eChar(cyc))+" weeks, but "+Lower$(His$(g)),1,1
    Text 400,530,"appearance should bring us a lot of attention...",1,1
   EndIf
   If eEvent(cyc)=80
    Text 400,487,charName$(eChar(cyc))+" has been criticized throughout the Internet lately.",1,1
    Text 400,515,His$(g)+" popularity has taken a slight knock as a result...",1,1
   EndIf
   If eEvent(cyc)=81
    Text 400,487,charName$(eChar(cyc))+" has been criticized throughout the wrestling press.",1,1
    Text 400,515,His$(g)+" popularity's taken quite a dip, and "+Lower$(He$(g))+"'s a little upset about it...",1,1
   EndIf
   If eEvent(cyc)=82
    Text 400,487,charName$(eChar(cyc))+" has been praised throughout the wrestling press!",1,1
    Text 400,515,His$(g)+" popularity has received a boost, and "+Lower$(He$(g))+"'s very honoured...",1,1
   EndIf
   If eEvent(cyc)=83
    Text 400,487,charName$(eChar(cyc))+" has suffered a death in the family.",1,1
    Text 400,515,He$(g)+"'ll be absent this week to grieve and attend the funeral...",1,1
   EndIf
   If eEvent(cyc)=84
    Text 400,487,charName$(eChar(cyc))+" is taking a vacation with "+Lower$(His$(g))+" family.",1,1
    Text 400,515,He$(g)+"'ll be taking it easy for the next "+charVacant(eChar(cyc))+" weeks...",1,1
   EndIf
   If eEvent(cyc)=85
    Text 400,487,charName$(eChar(cyc))+" thinks that you should produce '"+prodTitle$(charThought(eChar(cyc)))+"'",1,1
    Text 400,515,"in order to make "+fedName$(fed)+" a serious contender...",1,1
   EndIf
   If eEvent(cyc)=86
    Text 400,480,charName$(eChar(cyc))+" has had an anxiety attack!",1,1
    Text 400,505,He$(g)+"'s stressed out by the pressure of "+Lower$(His$(g))+" high-profile role.",1,1
    Text 400,530,His$(g)+" health is in a bad way, so "+Lower$(He$(g))+" ought to take it easy...",1,1
   EndIf
   If eEvent(cyc)=87
    Text 400,487,charName$(eChar(cyc))+" hasn't bothered to turn up for tonight's show.",1,1
    Text 400,515,"The show must go ahead without "+Him$(g)+"...",1,1
   EndIf
   If eEvent(cyc)=88
    Text 400,487,charName$(eChar(cyc))+" has turned up for tonight's show DRUNK!!!",1,1
    Text 400,515,He$(g)+"'s in no fit state to perform tonight...",1,1
   EndIf
   ;attribute fluctuations
   If eEvent(cyc)=150
    Text 400,487,charName$(eChar(cyc))+" seems to be neglecting "+Lower$(His$(g))+" body.",1,1
    Text 400,515,His$(g)+" stamina has taken a noticeable dip...",1,1
   EndIf
   If eEvent(cyc)=151
    Text 400,487,charName$(eChar(cyc))+" seems to be neglecting "+Lower$(His$(g))+" body.",1,1
    Text 400,515,He$(g)+"'s not as strong as "+Lower$(He$(g))+" once was...",1,1
   EndIf
   If eEvent(cyc)=152
    Text 400,487,charName$(eChar(cyc))+" seems to be losing "+Lower$(His$(g))+" passion.",1,1
    Text 400,515,His$(g)+" wrestling skills have taken a noticeable dip...",1,1
   EndIf
   If eEvent(cyc)=153
    Text 400,487,charName$(eChar(cyc))+" seems to be neglecting "+Lower$(His$(g))+" body.",1,1
    Text 400,515,His$(g)+" agility has taken a noticeable dip...",1,1
   EndIf
   If eEvent(cyc)=154
    Text 400,487,charName$(eChar(cyc))+" seems to be losing "+Lower$(His$(g))+" passion.",1,1
    Text 400,515,His$(g)+" vocal skills have taken a noticeable dip...",1,1
   EndIf
   If eEvent(cyc)=155
    Text 400,487,charName$(eChar(cyc))+" seems to be neglecting "+Lower$(His$(g))+" body.",1,1
    Text 400,515,He$(g)+"'s not as tough as "+Lower$(He$(g))+" once was...",1,1
   EndIf
   If eEvent(cyc)=156
    Text 400,487,charName$(eChar(cyc))+"'s steroid use is becoming counter-productive!",1,1
    Text 400,515,"The effects are weakening "+Lower$(His$(g))+" body in several other areas...",1,1
   EndIf
   If eEvent(cyc)=160
    Text 400,487,charName$(eChar(cyc))+" is taking great strides to better "+Him$(g)+"self.",1,1
    Text 400,515,His$(g)+" stamina has improved significantly...",1,1
   EndIf
   If eEvent(cyc)=161
    Text 400,487,charName$(eChar(cyc))+" is taking great strides to better "+Him$(g)+"self.",1,1
    Text 400,515,He$(g)+"'s much stronger than "+Lower$(He$(g))+" once was...",1,1
   EndIf
   If eEvent(cyc)=162
    Text 400,487,charName$(eChar(cyc))+" is taking great strides to better "+Him$(g)+"self.",1,1
    Text 400,515,His$(g)+" wrestling skills have improved significantly...",1,1
   EndIf
   If eEvent(cyc)=163
    Text 400,487,charName$(eChar(cyc))+" is taking great strides to better "+Him$(g)+"self.",1,1
    Text 400,515,His$(g)+" agility has improved significantly...",1,1
   EndIf
   If eEvent(cyc)=164
    Text 400,487,charName$(eChar(cyc))+" is taking great strides to better "+Him$(g)+"self.",1,1
    Text 400,515,His$(g)+" vocal skills have improved significantly...",1,1
   EndIf
   If eEvent(cyc)=165
    Text 400,487,charName$(eChar(cyc))+" is taking great strides to better "+Him$(g)+"self.",1,1
    Text 400,515,He$(g)+"'s much tougher than "+Lower$(He$(g))+" once was...",1,1
   EndIf
   ;federation events
   If eEvent(cyc)=100
    ChannelPitch chSong,22000
    Text 400,487,"Our roster has so few available workers that we cannot stage a",1,1
    Text 400,515,"single match! We may have to cancel tonight's show...",1,1
   EndIf
   If eEvent(cyc)=101
    Text 400,480,"The roster is dangerously low on talent! Unless changes are made,",1,1
    Text 400,505,"we will always struggle to provide a quality show. We should",1,1
    Text 400,530,"acquire some new wrestlers as soon as possible...",1,1
   EndIf
   If eEvent(cyc)=102
    Text 400,487,"We seem to be operating beyond our means. At this rate we'll struggle",1,1    
    Text 400,515,"to make a weekly profit. Look into reducing the cost of the roster...",1,1
   EndIf
   If eEvent(cyc)=103
    Text 400,487,"The company's funds are worryingly low! Consider selling or releasing",1,1
    Text 400,515,"our more expensive workers until our situation improves...",1,1
   EndIf
   If eEvent(cyc)=104
    ChannelPitch chSong,22000
    Text 400,487,"The company's funds are floundering in MINUS figures!!!",1,1
    Text 400,515,"It's essential that we make huge cuts until things pick up...",1,1
   EndIf
   If eEvent(cyc)=105
    Text 400,487,"Our World Championship is vacant at the moment!",1,1
    Text 400,515,"We should crown a new champion as soon as possible...",1,1
   EndIf
   If eEvent(cyc)=106
    Text 400,487,"Our Inter Championship is vacant at the moment!",1,1
    Text 400,515,"We should crown a new champion as soon as possible...",1,1
   EndIf
   If eEvent(cyc)=107
    Text 400,487,"Our Tag Championships are vacant at the moment!",1,1
    Text 400,515,"We should crown new champions as soon as possible...",1,1
   EndIf
   If eEvent(cyc)=108
    Text 400,487,"The Face-Heel ratio in our roster is particularly out of balance.",1,1
    Text 400,515,"We should consider creating more Face characters...",1,1
   EndIf
   If eEvent(cyc)=109
    Text 400,487,"The Face-Heel ratio in our roster is particularly out of balance.",1,1
    Text 400,515,"We should consider creating more Heel characters...",1,1
   EndIf
   If eEvent(cyc)=110
    Text 400,487,"Remember we're on pay-per-view next week!",1,1
    Text 400,515,"Make sure the roster are prepared...",1,1
   EndIf
   If eEvent(cyc)=111
    Text 400,487,"We're live on pay-per-view tonight!",1,1
    Text 400,515,"Let's make it a good show...",1,1
   EndIf
   If eEvent(cyc)=112
    Text 400,480,"Tonight is the inter-promotional match against "+fedShort$(interFed)+"!",1,1
    Text 400,505,"One of our guys must do battle with their champion, "+charName$(fedChampWorld(interFed))+".",1,1
    Text 400,530,"Please choose the wrestler that will represent us...",1,1
   EndIf
   If eEvent(cyc)=113
    Text 400,487,"Our inter-promotional match against "+fedShort$(interFed)+" takes place next week!",1,1
    Text 400,515,"Make sure our chosen competitor is ready for action...",1,1
   EndIf
   If eEvent(cyc)=115
    Text 400,470,fedShort$(interFed)+" have challenged us to an inter-promotional match!",1,1
    Text 400,495,"In the "+textWeek$(interWeek)+" week of "+textMonth$(interMonth)+", our best guy will fight theirs in a",1,1
    Text 400,520,"REAL contest. Decide who should take the challenge and make",1,1
    Text 400,545,"sure they're prepared to do us proud when the time comes...",1,1
   EndIf
   If eEvent(cyc)=116
    Text 400,487,"Our show is producing a worrying amount of injuries!",1,1
    Text 400,515,"Consider toning down the violence in our matches...",1,1
   EndIf
   If eEvent(cyc)=120
    Text 400,487,"Congratulations on making "+fedName$(fed),1,1
    Text 400,515,"the NUMBER ONE television show in the ratings!!!",1,1
   EndIf
   If eEvent(cyc)=121
    Text 400,487,"Our TV show has lost the top spot!",1,1
    Text 400,515,"Let's hope we recapture it soon...",1,1
   EndIf
   If eEvent(cyc)=122
    If gotim=21 Then PlaySound sProduce
    Text 400,487,"Our production team has finished developing '"+prodTitle$(produced)+"'!",1,1
    Text 400,515,prodDesc$(produced),1,1
   EndIf
   If eEvent(cyc)=123
    Text 400,487,"Our production team is not being put to use!",1,1
    Text 400,515,"We should set them a new task straight away...",1,1
   EndIf
   If eEvent(cyc)=124
    Text 400,487,"Production on '"+prodTitle$(fedProducer(fed))+"' has come to a halt until",1,1
    Text 400,515,"we can afford to honour the $"+GetFigure$(prodFee(fedProducer(fed)))+" fee...",1,1
   EndIf
   If eEvent(cyc)=130
    Text 400,487,"Our show has been criticised throughout the Internet just lately.",1,1
    Text 400,515,"Unfortunately, our popularity has taken a slight knock...",1,1
   EndIf
   If eEvent(cyc)=131
    Text 400,487,"Our show has been criticised throughout the wrestling press lately.",1,1
    Text 400,515,"Naturally, our popularity has taken quite a dip as a result...",1,1
   EndIf
   If eEvent(cyc)=132
    Text 400,487,"Our show has been praised throughout the wrestling press!",1,1
    Text 400,515,"Naturally, our popularity has received quite a boost...",1,1
   EndIf
   If eEvent(cyc)=133
    ChannelPitch chSong,22000
    Text 400,480,"Spoilers for our show have been leaked onto the Internet,",1,1
    Text 400,505,"together with unpleasant rumours about our locker room!",1,1
    Text 400,530,"The leak may reduce interest in our show and its wrestlers...",1,1
   EndIf
   If eEvent(cyc)=134
    ChannelPitch chSong,22000
    Text 400,480,"The use of steroids in "+fedName$(fed)+" has been exposed!!!",1,1
    Text 400,505,"The popularity and reputation of the entire company will suffer.",1,1
    Text 400,530,"Furthermore, our supply has been confiscated and destroyed...",1,1
   EndIf
   If eEvent(cyc)=135
    Text 400,487,"The TV network is delighted with the show you're putting out.",1,1
    Text 400,515,"They've rewarded us with a $250'000 cash injection!",1,1
   EndIf
   If eEvent(cyc)=136
    Text 400,487,"A local company would like to see your show succeed.",1,1
    Text 400,515,"They've generously given us $100'000 to invest!",1,1
   EndIf
   If eEvent(cyc)=137
    Text 400,480,"MDickie has developed a "+fedName$(fed)+" video game!",1,1
    Text 400,505,"Naturally, the affiliation has boosted our public image.",1,1
    Text 400,530,"The deal has also earned us $500'000 in royalties!",1,1
   EndIf
   If eEvent(cyc)=138 And fedProd(fed,17)<prodTime(17)
    ChannelPitch chSong,22000
    Text 400,480,"The company was ROBBED last night!!!",1,1
    Text 400,505,"Thieves broke into head office and cleaned us out.",1,1
    Text 400,530,"Without legal cover we must grin and bear it...",1,1
   EndIf 
   If eEvent(cyc)=138 And fedProd(fed,17)=prodTime(17)
    Text 400,480,"There was an attempted robbery last night!!!",1,1
    Text 400,505,"Thieves broke into head office and tried to clean us out.",1,1
    Text 400,530,"Fortunately, our lawyers had our finances protected...",1,1
   EndIf
   If eEvent(cyc)=139 And sued=1
    ChannelPitch chSong,22000
    Text 400,480,"We're being sued by the parents of a copycat incident!",1,1
    Text 400,505,"It's claimed that our violent show was a bad influence.",1,1
    Text 400,530,"They've successfully sued us for $1'000'000!!!",1,1
   EndIf
   If eEvent(cyc)=139 And sued=0
    Text 400,480,"We were almost sued by the parents of a copycat incident!",1,1
    Text 400,505,"It's claimed that our violent show was a bad influence.",1,1
    Text 400,530,"Fortunately, our lawyers had it thrown out of court...",1,1
   EndIf
   If eEvent(cyc)=140
    ChannelPitch chSong,22000
    Text 400,480,"Professional wrestling has been condemned in a TV documentary!",1,1
    Text 400,505,"The programme implied that the sport is a dangerous influence.",1,1
    Text 400,530,"The popularity of the entire industry has suffered...",1,1
   EndIf
   ;productions
   If eEvent(cyc)=170
    Text 400,487,"Our physiotherapy techniques are very much out-dated now.",1,1
    Text 400,515,"We'll have to bring our knowledge up-to-date...",1,1
   EndIf
   If eEvent(cyc)=171
    Text 400,487,"Our health insurance has expired now.",1,1
    Text 400,515,"We'll have to bring it up-to-date...",1,1
   EndIf 
   If eEvent(cyc)=172
    Text 400,487,"Our supply of steroids has expired.",1,1
    Text 400,515,"We'll have to produce some more..",1,1
   EndIf 
   If eEvent(cyc)=173
    Text 400,487,"Our music equipment is out-dated and useless.",1,1
    Text 400,515,"We'll have to produce another sound system..",1,1
   EndIf
   If eEvent(cyc)=174
    Text 400,487,"Our lighting equipment is out-dated and useless.",1,1
    Text 400,515,"We'll have to produce another system..",1,1
   EndIf
   If eEvent(cyc)=175
    Text 400,487,"Our video equipment is out-dated and useless.",1,1
    Text 400,515,"We'll have to produce another system..",1,1
   EndIf 
   If eEvent(cyc)=176
    Text 400,487,"Our pyrotechnics are dangerously out-dated and malfunctional.",1,1
    Text 400,515,"We'll have to produce a whole new system...",1,1
   EndIf  
   If eEvent(cyc)=177
    Text 400,487,"Our steel cage is falling apart!",1,1
    Text 400,515,"We'll have to construct a new one...",1,1
   EndIf 
   If eEvent(cyc)=178
    Text 400,487,"Our items are all broken and useless.",1,1
    Text 400,515,"We'll have to produce replacements...",1,1
   EndIf 
   If eEvent(cyc)=179
    Text 400,487,"Our weapons are all broken and useless.",1,1
    Text 400,515,"We'll have to produce replacements...",1,1
   EndIf 
   If eEvent(cyc)=180
    Text 400,487,"Our Wrestling Union membership has expired.",1,1
    Text 400,515,"We'll have to apply for a new one...",1,1
   EndIf
   If eEvent(cyc)=181 And fedProd(fed,5)=0
    ChannelPitch chSong,22000
    Text 400,487,"The TV network is appalled by the use of gore in our show.",1,1
    Text 400,515,"They've banned us from using our blading equipment...",1,1
   EndIf 
   If eEvent(cyc)=181 And fedProd(fed,5)=prodTime(5)
    Text 400,487,"The TV network tried to ban the use of blading in our show,",1,1
    Text 400,515,"but our lawyers successfully opposed their actions...",1,1
   EndIf
   If eEvent(cyc)=182 And fedProd(fed,12)=0
    ChannelPitch chSong,22000
    Text 400,487,"The TV network is appalled by the use of pyrotechnics in our show.",1,1
    Text 400,515,"They've banned us from using explosions, gas, and fire...",1,1
   EndIf 
   If eEvent(cyc)=182 And fedProd(fed,12)=prodTime(12)
    Text 400,487,"The TV network tried to ban pyrotechnics from our show,",1,1
    Text 400,515,"but our lawyers successfully opposed their actions...",1,1
   EndIf
   If eEvent(cyc)=183 And fedProd(fed,13)=0
    ChannelPitch chSong,22000
    Text 400,487,"The TV network is appalled by the use of a steel cage in our show.",1,1
    Text 400,515,"They've taken it from us and destroyed it...",1,1
   EndIf 
   If eEvent(cyc)=183 And fedProd(fed,13)=prodTime(13)
    Text 400,487,"The TV network tried to confiscate our steel cage,",1,1
    Text 400,515,"but our lawyers successfully appealed...",1,1
   EndIf
   If eEvent(cyc)=184 And fedProd(fed,14)=0
    ChannelPitch chSong,22000
    Text 400,487,"The TV network is appalled by the use of items in our show.",1,1
    Text 400,515,"They've taken them in an effort to clean up our act...",1,1
   EndIf 
   If eEvent(cyc)=184 And fedProd(fed,14)=prodTime(14)
    Text 400,487,"The TV network tried to confiscate our items,",1,1
    Text 400,515,"but our lawyers successfully appealed...",1,1
   EndIf
   If eEvent(cyc)=185 And fedProd(fed,15)=0
    ChannelPitch chSong,22000
    Text 400,487,"The TV network is appalled by the use of weapons in our show.",1,1
    Text 400,515,"They've confiscated them in an effort to clean up our act...",1,1
   EndIf 
   If eEvent(cyc)=185 And fedProd(fed,15)=prodTime(15)
    Text 400,487,"The TV network tried to confiscate our weapons,",1,1
    Text 400,515,"but our lawyers successfully appealed...",1,1
   EndIf
   If eEvent(cyc)=186 And fedProd(fed,16)=0
    ChannelPitch chSong,22000
    Text 400,487,"The TV network is appalled by the hostile language in our show.",1,1
    Text 400,515,"They've confiscated all of our promo scripts...",1,1
   EndIf 
   If eEvent(cyc)=186 And fedProd(fed,16)=prodTime(16)
    Text 400,487,"The TV network tried to confiscate our promo scripts,",1,1
    Text 400,515,"but our lawyers successfully opposed their actions...",1,1
   EndIf
   If eEvent(cyc)=187 And fedProd(fed,19)=0
    ChannelPitch chSong,22000
    Text 400,487,"The TV network doesn't like us fratinizing with other federations.",1,1
    Text 400,515,"They've terminated our membership with the Wrestling Union...",1,1
   EndIf 
   If eEvent(cyc)=187 And fedProd(fed,19)=prodTime(19)
    Text 400,487,"The TV network tried to terminate our Wrestling Union membership,",1,1
    Text 400,515,"but our lawyers successfully opposed their actions...",1,1
   EndIf 
   If eEvent(cyc)=188
    Text 400,487,"Our fire safety techniques are dangerously outdated.",1,1
    Text 400,515,"We'll have to bring our policy up-to-date...",1,1
   EndIf
   If eEvent(cyc)=189 And fedProd(fed,11)=0
    ChannelPitch chSong,22000
    Text 400,487,"The TV network is appalled by the use of fire in our shows.",1,1
    Text 400,515,"They've terminated our fire safety policy...",1,1
   EndIf 
   If eEvent(cyc)=189 And fedProd(fed,11)=prodTime(11)
    Text 400,487,"The TV network tried to terminate our fire safety policy,",1,1
    Text 400,515,"but our lawyers successfully opposed their actions...",1,1
   EndIf  
   ;other feds!
   If eEvent(cyc)=200
    Text 400,487,charName$(eChar(cyc))+" has left "+fedName$(fed)+".",1,1
    Text 400,515,He$(g)+"'s now working for "+fedName$(charFed(eChar(cyc)))+"...",1,1
   EndIf
   If eEvent(cyc)=201
    Text 400,487,charName$(eChar(cyc))+" has been released by "+fedName$(fed)+".",1,1
    Text 400,515,He$(g)+"'ll be seeking full-time employment elsewhere...",1,1
   EndIf
   If eEvent(cyc)=202
    ChannelPitch chSong,22000
    Text 400,480,charName$(eChar(cyc))+" was involved in a horrific accident earlier today.",1,1
    Text 400,505,"The "+fedShort$(fed)+" wrestler has been rushed to hospital, where doctors fear "+Lower$(He$(g)),1,1
    Text 400,530,"may be paralysed. His wrestling career is almost certainly over...",1,1
   EndIf
   If eEvent(cyc)=203
    ChannelPitch chSong,22000
    Text 400,480,fedShort$(fed)+"'s "+charName$(eChar(cyc))+" was involved in a horrific accident earlier",1,1
    Text 400,505,"today. Emergency medics did their best, but they were not able to",1,1
    Text 400,530,"resuscitate "+Him$(g)+". "+He$(g)+" has died as a result of "+Lower$(His$(g))+" injuries. "+He$(g)+" was "+charAge(eChar(cyc))+"...",1,1
   EndIf
   If eEvent(cyc)=204
    ChannelPitch chSong,22000
    Text 400,480,charName$(eChar(cyc))+" worked a brutal match for "+fedName$(fed),1,1
    Text 400,505,"last night. "+He$(g)+" incurred a severe injury during the bout and now",1,1
    Text 400,530,"lies paralysed. His wrestling career is almost certainly over...",1,1
   EndIf
   If eEvent(cyc)=205
    ChannelPitch chSong,22000
    Text 400,480,charName$(eChar(cyc))+" worked a brutal match for "+fedName$(fed),1,1
    Text 400,505,"last night. "+He$(g)+" incurred countless injuries during the bout, from",1,1
    Text 400,530,"which "+Lower$(He$(g))+" failed to recover. "+He$(g)+" died this morning. "+He$(g)+" was "+charAge(eChar(cyc))+"...",1,1
   EndIf
   If eEvent(cyc)=206
    ChannelPitch chSong,22000
    Text 400,480,charName$(eChar(cyc))+" was found dead in "+Lower$(His$(g))+" hotel room this morning.",1,1
    Text 400,505,"The "+fedShort$(fed)+" wrestler had been depressed with "+Lower$(His$(g))+" life for some time,",1,1
    Text 400,530,"and is thought to have committed suicide. "+He$(g)+" was "+charAge(eChar(cyc))+"...",1,1
   EndIf
   If eEvent(cyc)=207
    ChannelPitch chSong,22000
    Text 400,480,charName$(eChar(cyc))+" died peacefully in "+Lower$(His$(g))+" sleep late last night.",1,1
    Text 400,505,"The "+charAge(eChar(cyc))+" year old is thought to have died of old age.",1,1
    Text 400,530,His$(g)+" contribution to "+fedShort$(fed)+" will not be forgotten...",1,1
   EndIf
   If eEvent(cyc)=208
    ChannelPitch chSong,22000
    Text 400,480,charName$(eChar(cyc))+" collapsed whilst training at the "+fedShort$(fed)+" gym.",1,1
    Text 400,505,He$(g)+" was taken to hospital but did not recover. "+He$(g)+" died a few hours ago.",1,1
    Text 400,530,His$(g)+" death is thought to have been caused by steroid abuse. "+He$(g)+" was "+charAge(eChar(cyc))+".",1,1
   EndIf
   If eEvent(cyc)=220
    Text 400,487,fedName$(fed)+" have appointed "+charName$(eChar(cyc)),1,1
    Text 400,515,"as their new Booker...",1,1
   EndIf
   If eEvent(cyc)=221
    Text 400,487,charName$(eChar(cyc))+" is the new World Champion",1,1
    Text 400,515,"of "+fedName$(fed)+"...",1,1
   EndIf
   If eEvent(cyc)=222
    If charOldFed(eChar(cyc))<>charFed(eChar(cyc))
     Text 400,487,fedName$(fed)+" have bought "+charName$(eChar(cyc)),1,1
     Text 400,515,"from "+fedName$(charOldFed(eChar(cyc)))+"...",1,1
    EndIf
    If charOldFed(eChar(cyc))=charFed(eChar(cyc))
     Text 400,487,fedName$(fed)+" tried to buy "+charName$(eChar(cyc)),1,1
     Text 400,515,"from "+fedName$(charOldFed(eChar(cyc)))+"...",1,1
    EndIf
   EndIf
   If eEvent(cyc)=223
    Text 400,505,fedName$(fed)+" has become the #1 TV show in the ratings...",1,1
   EndIf
   If eEvent(cyc)=224
    Text 400,505,fedName$(fed)+" has slipped from the top of the ratings...",1,1
   EndIf
   ;death gesture
   If eEvent(cyc)=27 Or eEvent(cyc)=29 Or eEvent(cyc)=30 Or eEvent(cyc)=31 Or eEvent(cyc)=71 Or eEvent(cyc)=203 Or eEvent(cyc)=205 Or eEvent(cyc)=206 Or eEvent(cyc)=207 Or eEvent(cyc)=208
    SetFont font1
    Color 255,180,255
    Text 400,560,charName$(eChar(cyc))+": "+(year-charAge(eChar(cyc)))+" to "+year,1,1
   EndIf
  EndIf
  ;prompt
  If foc=10 And gotim>70
   SetFont font1
   Color 100,100,100
   ;Text 400,580,"Press ENTER/BUTTON 1 to proceed...",1,1
  EndIf
  ;mouse cursor
  If optMouse=1
   DrawImage gMouse,MouseX()+10,MouseY()+9
  EndIf
 	
  Flip	
  Screenshot()

 Wend
 FreeTimer(timer)
 If go=-10
  End ;screen=0 : Exit
 Else
  If no_events>0 Then PlaySound sMenuGo
  For count=1 To fedSize(fed) ;reset used data
   charWorked(fedRoster(fed,count))=0
  Next
  SaveAllChars()
  SaveFeds()
  If fed=6 
   screen=7 
   If week=interWeek And month=interMonth Then screen=39 ;inter match
  EndIf
 EndIf
End Function

;IMPLEMENT AN OPENING NIGHT EVENT
Function GetEvent(guy,event)
 no_events=no_events+1
 eChar(no_events)=guy
 eEvent(no_events)=event
 If guy=>0 Then charEvent(guy)=event
 eFoc(no_events)=10 ;*change to 0 where stats are browsed!
 ;APPLY EVENT (where necessary)
 ;return from injury
 If event=1 Then charInjury(guy)=0
 ;return from vacancy
 If event=2 Then charVacant(guy)=0
 ;return from training
 If event=3 Then StopTraining(guy)
 ;physical prime blues
 If event=5 Then charNewHap(guy)=charHap(guy)-Rnd(1,5) : eFoc(no_events)=6
 ;upset at being left out
 If event=7 Then charNewHap(guy)=charHap(guy)-Rnd(1,5) : eFoc(no_events)=6
 ;VERY upset at being left out
 If event=8
  charNewHap(guy)=charHap(guy)-Rnd(1,10) : eFoc(no_events)=6
  charVacant(guy)=Rnd(1,4)
 EndIf
 ;arrive at company
 If event=9 Then charVacant(guy)=0 : charArrived(guy)=1
 ;react to new guy
 If event=10 Then charNewHap(guy)=charHap(guy)+Rnd(5,15) : eFoc(no_events)=6
 If event=11 Then charNewHap(guy)=charHap(guy)-Rnd(1,10) : eFoc(no_events)=6
 ;RANDOM EVENTS
 ;miraculous recovery
 If event=20 Then charInjury(guy)=0
 ;back from vacation early 
 If event=21 Then charVacant(guy)=0
 ;unhappy walkout
 If event=22 Then charVacant(guy)=Rnd(1,4)
 ;steroid scandal
 If event=23
  StopTraining(guy) : eFoc(no_events)=0
  charNewPop(guy)=charPop(guy)-Rnd(10,30)
  charNewHap(guy)=charHap(guy)-Rnd(1,10)
  charVacant(guy)=Rnd(2,10)
  fedPop(1)=fedPop(1)-5 : fedRep(1)=fedRep(1)-5
 EndIf
 ;feeling ill
 If event=24 Then charNewHealth(guy)=charHealth(guy)-100 : eFoc(no_events)=0
 ;injury
 If event=25 Or event=32
  eFoc(no_events)=0
  charNewHealth(guy)=charHealth(guy)-50
  charNewEnd(guy)=charEnd(guy)-Rnd(0,5)
  charNewStr(guy)=charStr(guy)-Rnd(0,5)
  charNewSkl(guy)=charSkl(guy)-Rnd(0,5)
  charNewAgl(guy)=charAgl(guy)-Rnd(1,10)
  charNewTough(guy)=charTough(guy)-Rnd(0,5)
  charNewHap(guy)=charHap(guy)-Rnd(0,5)
  charInjury(guy)=Rnd(1,5)
  If charTrain(guy)>0 Then StopTraining(guy)
 EndIf
 ;cripple
 If event=26 Or event=28
  eFoc(no_events)=0
  charNewEnd(guy)=1
  charNewStr(guy)=1
  charNewSkl(guy)=1
  charNewAgl(guy)=1
  charNewTough(guy)=1
  charNewHap(guy)=1
  charInjury(guy)=Rnd(10,30)
 EndIf
 ;death
 If event=27 Or event=29 Or event=30 Or event=31 Or event=71
  If fedSize(0)<charLimit Then Trade(guy,fed,0)
 EndIf
 ;prison sentence for attackers
 If event=28 Then charVacant(charRealEnemy(guy))=Rnd(10,40)
 ;loves booker
 If event=33
  eFoc(no_events)=6
  charRealFriend(guy)=fedBooker(charFed(guy))
  charNewHap(guy)=charHap(guy)+Rnd(5,20)
  charNewAtt(guy)=charAtt(guy)+Rnd(5,20)
 EndIf
 ;hates booker
 If event=34
  eFoc(no_events)=6
  charRealEnemy(guy)=fedBooker(charFed(guy))
  charNewHap(guy)=charHap(guy)/2
  charNewAtt(guy)=charAtt(guy)/2
 EndIf
 ;fight
 If event=35
  eFoc(no_events)=0
  charNewHealth(guy)=charHealth(guy)-150
  charHealth(charRealEnemy(guy))=charHealth(charRealEnemy(guy))-150
  charNewHap(guy)=charHap(guy)-Rnd(1,5)
  charNewAtt(guy)=charAtt(guy)-Rnd(1,5)
 EndIf
 ;ugly fight
 If event=36
  eFoc(no_events)=0
  charNewHealth(guy)=charHealth(guy)-150
  charHealth(charRealEnemy(guy))=charHealth(charRealEnemy(guy))-150
  charInjury(guy)=charInjury(guy)+1
  charInjury(charRealEnemy(guy))=charInjury(charRealEnemy(guy))+1
  charNewHap(guy)=charHap(guy)-Rnd(1,5)
  charNewAtt(guy)=charAtt(guy)-Rnd(1,5)
 EndIf
 ;foreign enemy
 If event=37
  Repeat
   charRealEnemy(guy)=Rnd(1,no_chars)
  Until charRealEnemy(guy)<>guy And charFed(charRealEnemy(guy))<>charFed(guy) And charFed(charRealEnemy(guy))>0
  charRealEnemy(charRealEnemy(guy))=guy
 EndIf
 ;foreign friend
 If event=38
  Repeat
   charRealFriend(guy)=Rnd(1,no_chars)
  Until charRealFriend(guy)<>guy And charFed(charRealFriend(guy))<>charFed(guy) And charFed(charRealFriend(guy))>0
  charRealFriend(charRealFriend(guy))=guy
 EndIf
 ;champ suggestion
 If event=39
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(1,5)
  charNewAtt(guy)=charAtt(guy)+Rnd(1,5)
  charEnemy(guy)=fedChampWorld(fed)
 EndIf
 ;feud suggestion
 If event=40
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(1,5)
  charNewAtt(guy)=charAtt(guy)+Rnd(1,5)
  checker=0 : iteration=0
  Repeat
   randy=Rnd(1,fedSize(fed))
   checker=fedRoster(fed,randy)
  Until fedBooker(fed)<>checker And fedChampTag1(fed)<>checker And fedChampTag2(fed)<>checker And checker<>guy
  charEnemy(guy)=checker
  charEnemy(checker)=guy
 EndIf
 ;team suggestion
 If event=41
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(1,5)
  charNewAtt(guy)=charAtt(guy)+Rnd(1,5)
  checker=0 : iteration=0
  Repeat
   randy=Rnd(1,fedSize(fed))
   checker=fedRoster(fed,randy)
  Until fedBooker(fed)<>checker And fedChampWorld(fed)<>checker And fedChampInter(fed)<>checker And fedChampTag1(fed)<>checker And fedChampTag2(fed)<>checker And checker<>guy
  charFriend(guy)=checker
  charFriend(checker)=guy
  charManager(guy)=checker
  charManager(checker)=guy
 EndIf
 ;costume fails
 If event=42
  eFoc(no_events)=0
  charNewPop(guy)=charPop(guy)-Rnd(1,10)
  charNewHap(guy)=charHap(guy)-Rnd(1,10)
  charCostumeChange(guy)=0
 EndIf
 ;costume succeeds
 If event=43
  eFoc(no_events)=0
  charNewPop(guy)=charPop(guy)+Rnd(1,10)
  charNewHap(guy)=charHap(guy)+Rnd(1,10)
  charCostumeChange(guy)=0
 EndIf
 ;turn fails
 If event=44
  eFoc(no_events)=0
  charNewPop(guy)=charPop(guy)-Rnd(1,10)
  charNewHap(guy)=charHap(guy)-Rnd(1,10)
  charNewCharm(guy)=charCharm(guy)-Rnd(0,5)
  charStyleChange(guy)=0
 EndIf
 ;turn succeeds
 If event=45
  eFoc(no_events)=0
  charNewPop(guy)=charPop(guy)+Rnd(1,10)
  charNewHap(guy)=charHap(guy)+Rnd(1,10)
  charNewCharm(guy)=charCharm(guy)+Rnd(0,5)
  charStyleChange(guy)=0
 EndIf
 ;torso change
 If event=46
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(1,10)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,5)
  charCostumeChange(guy)=4
  Repeat
   charBody1(guy)=Rnd(1,no_bodies)
  Until bodyRace(charBody1(guy))=headRace(charHead1(guy)) Or bodyRace(charBody1(guy))=0
 EndIf
 ;legs change
 If event=47
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(1,10)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,5)
  charCostumeChange(guy)=4
  Repeat
   charLegs1(guy)=Rnd(1,no_legs)
  Until legsRace(charLegs1(guy))=headRace(charHead1(guy)) Or legsRace(charLegs1(guy))=0
 EndIf
 ;whole costume change
 If event=48
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(1,10)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,5)
  charCostumeChange(guy)=4
  Repeat
   charBody1(guy)=Rnd(1,no_bodies)
  Until bodyRace(charBody1(guy))=headRace(charHead1(guy)) Or bodyRace(charBody1(guy))=0
  Repeat
   charLegs1(guy)=Rnd(1,no_legs)
  Until legsRace(charLegs1(guy))=headRace(charHead1(guy)) Or legsRace(charLegs1(guy))=0
 EndIf
 ;fallout with friend
 If event=49
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)-Rnd(1,5)
  charRealEnemy(guy)=charRealFriend(guy)
  charRealEnemy(charRealFriend(guy))=guy
  charRealFriend(charRealFriend(guy))=0
  charRealFriend(guy)=0
 EndIf
 ;make peace
 If event=50
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(1,5)
  charRealFriend(guy)=charRealEnemy(guy)
  charRealFriend(charRealEnemy(guy))=guy
  charRealEnemy(charRealEnemy(guy))=0
  charRealEnemy(guy)=0
 EndIf
 ;sex abuse
 If event=51
  eFoc(no_events)=6
  charRealEnemy(guy)=deviant
  charRealEnemy(deviant)=guy
  charNewHap(guy)=charHap(guy)-Rnd(10,30)
  charVacant(guy)=Rnd(1,6)
 EndIf 
 ;sex abuse exposed
 If event=52
  eFoc(no_events)=6
  charRealEnemy(guy)=deviant
  charRealEnemy(deviant)=guy
  charNewHap(guy)=charHap(guy)-Rnd(10,30)
  charVacant(guy)=Rnd(1,6)
  charVacant(deviant)=Rnd(2,8)
  charPop(deviant)=charPop(deviant)-Rnd(10,30)
  charHap(deviant)=charHap(deviant)-Rnd(10,30)
  fedPop(1)=fedPop(1)-5 : fedRep(1)=fedRep(1)-5
 EndIf
 ;cause riot
 If event=62
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(1,10)
  For count=1 To fedSize(fed)
   If charHeel(fedRoster(fed,count))=1
    charAtt(fedRoster(fed,count))=charAtt(fedRoster(fed,count))/2
    charHap(fedRoster(fed,count))=charHap(fedRoster(fed,count))+Rnd(0,5)
    randy=Rnd(0,2)
    If randy=0
     charRealFriend(fedRoster(fed,count))=guy
     If charRealEnemy(fedRoster(fed,count))=guy Then charRealEnemy(fedRoster(fed,count))=0
    EndIf
   EndIf
   If charHeel(fedRoster(fed,count))=0
    charHap(fedRoster(fed,count))=charHap(fedRoster(fed,count))-Rnd(0,5)
    randy=Rnd(0,2)
    If randy=0
     charRealEnemy(fedRoster(fed,count))=guy
     If charRealFriend(fedRoster(fed,count))=guy Then charRealFriend(fedRoster(fed,count))=0
    EndIf
   EndIf
  Next
 EndIf
 ;leadership
 If event=63
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(1,10)
  For count=1 To fedSize(fed)
   If charHeel(fedRoster(fed,count))=0
    charAtt(fedRoster(fed,count))=charAtt(fedRoster(fed,count))+Rnd(1,20)
    charHap(fedRoster(fed,count))=charHap(fedRoster(fed,count))+Rnd(0,5)
    randy=Rnd(0,2)
    If randy=0
     charRealFriend(fedRoster(fed,count))=guy
     If charRealEnemy(fedRoster(fed,count))=guy Then charRealEnemy(fedRoster(fed,count))=0
    EndIf
   EndIf
   If charHeel(fedRoster(fed,count))=1
    charHap(fedRoster(fed,count))=charHap(fedRoster(fed,count))-Rnd(0,5)
    randy=Rnd(0,2)
    If randy=0
     charRealEnemy(fedRoster(fed,count))=guy
     If charRealFriend(fedRoster(fed,count))=guy Then charRealFriend(fedRoster(fed,count))=0
    EndIf
   EndIf
  Next
 EndIf 
 ;special move change
 If event=64
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(0,5)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,5)
  charMovSpec(guy)=Rnd(1,no_specials)
 EndIf
 ;main moves change
 If event=65
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(0,5)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,5)
  randy=Rnd(0,1)
  If randy=0 Then charMovA(guy)=Rnd(1,no_moves)
  randy=Rnd(0,1)
  If randy=0 Then charMovAUp(guy)=Rnd(1,no_moves)
  randy=Rnd(0,1)
  If randy=0 Then charMovADown(guy)=Rnd(1,no_moves)
  randy=Rnd(0,1)
  If randy=0 Then charMovALeft(guy)=Rnd(1,no_moves)
  randy=Rnd(0,1)
  If randy=0 Then charMovARight(guy)=Rnd(1,no_moves)
  randy=Rnd(0,1)
  If randy=0 Then charMovB(guy)=Rnd(1,no_moves)
  randy=Rnd(0,1)
  If randy=0 Then charMovBUp(guy)=Rnd(1,no_moves)
  randy=Rnd(0,1)
  If randy=0 Then charMovBDown(guy)=Rnd(1,no_moves)
  randy=Rnd(0,1)
  If randy=0 Then charMovBLeft(guy)=Rnd(1,no_moves)
  randy=Rnd(0,1)
  If randy=0 Then charMovBRight(guy)=Rnd(1,no_moves)
  randy=Rnd(0,1)
  If randy=0 Then charMovC(guy)=Rnd(1,no_moves)
  randy=Rnd(0,1)
  If randy=0 Then charMovCUp(guy)=Rnd(1,no_moves)
  randy=Rnd(0,1)
  If randy=0 Then charMovCDown(guy)=Rnd(1,no_moves)
  randy=Rnd(0,1)
  If randy=0 Then charMovCLeft(guy)=Rnd(1,no_moves)
  randy=Rnd(0,1)
  If randy=0 Then charMovCRight(guy)=Rnd(1,no_moves)
 EndIf
 ;submissions change
 If event=66
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(0,5)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,5)
  charSubAHead(guy)=Rnd(1,no_subshead)
  charSubBHead(guy)=Rnd(1,no_subshead)
  charSubCHead(guy)=Rnd(1,no_subshead)
  charSubALegs(guy)=Rnd(1,no_subslegs)
  charSubBLegs(guy)=Rnd(1,no_subslegs)
  charSubCLegs(guy)=Rnd(1,no_subslegs)
 EndIf
 ;attacks change
 If event=67
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(0,5)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,5)
  charPunchStyle(guy)=Rnd(1,no_punches)
  charKickStyle(guy)=Rnd(1,no_kicks)
  charBigStyle(guy)=Rnd(1,no_bigs)
  charStompStyle(guy)=Rnd(1,no_stomps)
  charCrushStyle(guy)=Rnd(1,no_crushes)
  charFlyStyle(guy)=Rnd(1,no_bigs)
  charSplashStyle(guy)=Rnd(1,no_crushes)
 EndIf
 ;taunts change
 If event=68
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(0,5)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,5)
  charBeltStyle(guy)=Rnd(1,4)
  charSellFrameA(guy)=Rnd(300,318)
  charSellFrameB(guy)=Rnd(300,318)
  charPinStyle(guy)=Rnd(479,486)
  charTaunt1(guy)=Rnd(1,no_taunts)
  charTaunt4(guy)=Rnd(1,no_taunts)
  charTaunt5(guy)=Rnd(1,no_taunts)
  charTauntX(guy)=Rnd(1,no_taunts)
 EndIf
 ;injury recovery
 If event=69 Then charInjury(guy)=charInjury(guy)-1
 ;injury worsens
 If event=70 Then charInjury(guy)=charInjury(guy)+1
 ;music change
 If event=72
  eFoc(no_events)=6
  charNewHap(guy)=charHap(guy)+Rnd(0,5)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,5)
  charTheme(guy)=Rnd(1,no_themes)
 EndIf
 ;pay cut
 If event=73
  charSalary(guy)=charSalary(guy)/2
  charSalary(guy)=RoundOff(charSalary(guy),10)
 EndIf
 ;work for free
 If event=74 Then charSalary(guy)=0
 ;media appearance
 If event=77
  eFoc(no_events)=0
  charNewPop(guy)=charPop(guy)+Rnd(0,1)
  charNewHap(guy)=charHap(guy)+Rnd(0,1)
  charNewCharm(guy)=charCharm(guy)+Rnd(0,1)
  charVacant(guy)=1
  fedPop(fed)=fedPop(fed)+1
 EndIf
 ;TV role
 If event=78
  eFoc(no_events)=0
  charNewPop(guy)=charPop(guy)+Rnd(1,5)
  charNewHap(guy)=charHap(guy)+Rnd(0,5)
  charNewCharm(guy)=charCharm(guy)+Rnd(0,5)
  charNewAtt(guy)=charAtt(guy)-Rnd(0,5)
  charVacant(guy)=Rnd(1,4)
  fedPop(fed)=fedPop(fed)+Rnd(1,3)
 EndIf
 ;movie role
 If event=79
  eFoc(no_events)=0
  charNewPop(guy)=charPop(guy)+Rnd(1,10)
  charNewHap(guy)=charHap(guy)+Rnd(0,10)
  charNewCharm(guy)=charCharm(guy)+Rnd(0,10)
  charNewAtt(guy)=charAtt(guy)-Rnd(0,10)
  charVacant(guy)=Rnd(3,10)
  fedPop(fed)=fedPop(fed)+Rnd(1,5)
 EndIf
 ;net criticism
 If event=80
  eFoc(no_events)=0
  charNewPop(guy)=charPop(guy)-Rnd(0,5)
  charNewHap(guy)=charHap(guy)-Rnd(0,5)
  charNewAtt(guy)=charAtt(guy)-Rnd(0,5)
  fedPop(fed)=fedPop(fed)-Rnd(0,1)
 EndIf
 ;media criticism
 If event=81
  eFoc(no_events)=0
  charNewPop(guy)=charPop(guy)-Rnd(1,10)
  charNewHap(guy)=charHap(guy)-Rnd(1,10)
  charNewAtt(guy)=charAtt(guy)-Rnd(0,5)
  fedPop(fed)=fedPop(fed)-Rnd(0,1)
 EndIf
 ;media praise
 If event=82
  eFoc(no_events)=0
  charNewPop(guy)=charPop(guy)+Rnd(1,5)
  charNewHap(guy)=charHap(guy)+Rnd(1,5)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,5)
  fedPop(fed)=fedPop(fed)+Rnd(0,1)
 EndIf
 ;absent cos bereaved 
 If event=83 Then charVacant(guy)=1
 ;vacation
 If event=84 Then charVacant(guy)=Rnd(1,4)
 ;production suggestion
 If event=85
  Repeat
   randy=Rnd(1,19)
  Until fedProd(fed,randy)=0 And randy<>fedProducer(fed)
  charThought(guy)=randy
 EndIf
 ;anxiety attack
 If event=86
  eFoc(no_events)=0
  charNewHealth(guy)=charHealth(guy)-100
  charNewHap(guy)=charHap(guy)-Rnd(1,10)
  charNewAtt(guy)=charAtt(guy)-Rnd(0,5)
 EndIf
 ;return from injury
 If event=87 Then charVacant(guy)=1
 ;return from vacancy
 If event=88 Then charInjury(guy)=1
 ;ATTRIBUTE FLUCTUATIONS
 ;stamina plummets
 If event=150
  eFoc(no_events)=0
  charNewEnd(guy)=charEnd(guy)-Rnd(5,20)
  charNewHap(guy)=charHap(guy)-Rnd(0,3)
  charNewAtt(guy)=charAtt(guy)-Rnd(0,3)
 EndIf
 ;strength plummets
 If event=151
  eFoc(no_events)=0
  charNewStr(guy)=charStr(guy)-Rnd(5,20)
  charNewHap(guy)=charHap(guy)-Rnd(0,3)
  charNewAtt(guy)=charAtt(guy)-Rnd(0,3)
 EndIf
 ;skill plummets
 If event=152
  eFoc(no_events)=0
  charNewSkl(guy)=charSkl(guy)-Rnd(5,20)
  charNewHap(guy)=charHap(guy)-Rnd(0,3)
  charNewAtt(guy)=charAtt(guy)-Rnd(0,3)
 EndIf
 ;agility plummets
 If event=153
  eFoc(no_events)=0
  charNewAgl(guy)=charAgl(guy)-Rnd(5,20)
  charNewHap(guy)=charHap(guy)-Rnd(0,3)
  charNewAtt(guy)=charAtt(guy)-Rnd(0,3)
 EndIf
 ;charisma plummets
 If event=154
  eFoc(no_events)=0
  charNewCharm(guy)=charCharm(guy)-Rnd(5,20)
  charNewHap(guy)=charHap(guy)-Rnd(0,3)
  charNewAtt(guy)=charAtt(guy)-Rnd(0,3)
 EndIf
 ;toughness plummets
 If event=155
  eFoc(no_events)=0
  charNewTough(guy)=charTough(guy)-Rnd(5,20)
  charNewHap(guy)=charHap(guy)-Rnd(0,3)
  charNewAtt(guy)=charAtt(guy)-Rnd(0,3)
 EndIf
 ;steroid weaknesses
 If event=156
  eFoc(no_events)=0
  If charTrain(guy)<>2 Then charNewEnd(guy)=charEnd(guy)-Rnd(1,10)
  If charTrain(guy)<>3 Then charNewStr(guy)=charStr(guy)-Rnd(1,10)
  If charTrain(guy)<>4 Then charNewSkl(guy)=charSkl(guy)-Rnd(1,10)
  If charTrain(guy)<>5 Then charNewAgl(guy)=charAgl(guy)-Rnd(1,10)
  If charTrain(guy)<>7 Then charNewTough(guy)=charTough(guy)-Rnd(1,10)
  charNewHap(guy)=charHap(guy)-Rnd(1,5)
 EndIf
 ;stamina soars
 If event=160
  eFoc(no_events)=0
  charNewEnd(guy)=charEnd(guy)+Rnd(5,20)
  charNewHap(guy)=charHap(guy)+Rnd(0,3)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,3)
 EndIf
 ;strength soars
 If event=161
  eFoc(no_events)=0
  charNewStr(guy)=charStr(guy)+Rnd(5,20)
  charNewHap(guy)=charHap(guy)+Rnd(0,3)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,3)
 EndIf
 ;skill soars
 If event=162
  eFoc(no_events)=0
  charNewSkl(guy)=charSkl(guy)+Rnd(5,20)
  charNewHap(guy)=charHap(guy)+Rnd(0,3)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,3)
 EndIf
 ;agility soars
 If event=163
  eFoc(no_events)=0
  charNewAgl(guy)=charAgl(guy)+Rnd(5,20)
  charNewHap(guy)=charHap(guy)+Rnd(0,3)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,3)
 EndIf
 ;charisma soars
 If event=164
  eFoc(no_events)=0
  charNewCharm(guy)=charCharm(guy)+Rnd(5,20)
  charNewHap(guy)=charHap(guy)+Rnd(0,3)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,3)
 EndIf
 ;toughness soars
 If event=165
  eFoc(no_events)=0
  charNewTough(guy)=charTough(guy)+Rnd(5,20)
  charNewHap(guy)=charHap(guy)+Rnd(0,3)
  charNewAtt(guy)=charAtt(guy)+Rnd(0,3)
 EndIf
 ;FED STUFF
 ;interpromotional setup
 If event=112 Then eChar(no_events)=fedChampWorld(interFed)
 If event=115
  interFed=Rnd(2,4)
  eChar(no_events)=fedBooker(interFed)
  interWeek=Rnd(1,3)
  interMonth=month : monther=Rnd(1,2)
  For count=1 To monther
   interMonth=interMonth+1
   If interMonth>12 Then interMonth=1
  Next
 EndIf
 ;net criticism
 If event=130 Then fedPop(fed)=fedPop(fed)-1
 ;media criticism
 If event=131 Then fedPop(fed)=fedPop(fed)-Rnd(1,3)
 ;media praise
 If event=132 Then fedPop(fed)=fedPop(fed)+Rnd(1,3)
 ;net leak
 If event=133
  fedPop(fed)=fedPop(fed)-Rnd(1,3)
  For count=1 To fedSize(fed)
   charPop(fedRoster(fed,count))=charPop(fedRoster(fed,count))-Rnd(0,3)
  Next
 EndIf
 ;steroid scandal
 If event=134
  fedPop(fed)=fedPop(fed)-Rnd(1,5) : fedRep(fed)=fedRep(fed)-Rnd(1,5)
  For count=1 To fedSize(fed)
   charPop(fedRoster(fed,count))=charPop(fedRoster(fed,count))-Rnd(0,3)
  Next
  fedProd(fed,4)=0
 EndIf
 ;network bonus
 If event=135 Then fedMoney(fed)=fedMoney(fed)+250000
 ;local company bonus
 If event=136 Then fedMoney(fed)=fedMoney(fed)+100000
 ;mdickie game bonus
 If event=137 Then fedPop(fed)=fedPop(fed)+Rnd(1,3) : fedMoney(fed)=fedMoney(fed)+500000
 ;robbed!
 If event=138
  If fedMoney(fed)>0 And fedProd(fed,17)<prodTime(17) Then fedMoney(fed)=0
 EndIf
 ;sued for bad influence
 If event=139
  fedPop(fed)=fedPop(fed)-Rnd(1,3)
  fedRep(fed)=fedRep(fed)-Rnd(1,3)
  If fedProd(fed,17)=prodTime(17) Then randy=Rnd(0,2) Else randy=0
  If randy=0 Then fedMoney(fed)=fedMoney(fed)-1000000 : sued=1
 EndIf
 ;whole industry criticised
 If event=140
  For count=1 To 6
   fedPop(count)=fedPop(count)-Rnd(1,3)
   fedRep(count)=fedRep(count)-Rnd(1,3)
  Next
 EndIf
 ;PRODUCTIONS
 If event=170 Then fedProd(fed,2)=0 ;physio expired
 If event=171 Then fedProd(fed,3)=0 ;insurance expired
 If event=172 Then fedProd(fed,4)=0 ;steroids expired
 If event=173 Then fedProd(fed,8)=0 ;sound expired
 If event=174 Then fedProd(fed,9)=0 ;lighting expired
 If event=175 Then fedProd(fed,10)=0 ;video expired
 If event=176 Then fedProd(fed,12)=0 ;pyro expired
 If event=177 Then fedProd(fed,13)=0 ;cage expired
 If event=178 Then fedProd(fed,14)=0 ;items expired
 If event=179 Then fedProd(fed,15)=0 ;weapons expired
 If event=180 Then fedProd(fed,19)=0 ;union expired
 If fedProd(fed,17)=prodTime(17) Then randy=Rnd(0,2) Else randy=0
 If event=181 And randy=0 Then fedProd(fed,5)=0 ;blading ban
 If event=182 And randy=0 Then fedProd(fed,12)=0 ;pyro ban
 If event=183 And randy=0 Then fedProd(fed,13)=0 ;cage ban
 If event=184 And randy=0 Then fedProd(fed,14)=0 ;items ban
 If event=185 And randy=0 Then fedProd(fed,15)=0 ;weapons ban
 If event=186 And randy=0 Then fedProd(fed,16)=0 ;promo ban
 If event=187 And randy=0 Then fedProd(fed,19)=0 ;union ban
 If event=188 Then fedProd(fed,11)=0 ;fire expired
 If event=189 And randy=0 Then fedProd(fed,11)=0 ;fire ban
 ;INTERNATIONAL
 ;wrestler picked up by new fed
 If event=200 Or event=99
  Repeat
   charFed(guy)=Rnd(2,6)
   If charFed(guy)=6 And (charCharm(guy)<80 Or charPop(guy)<80) Then charFed(guy)=fed
   If charFed(guy)=5 And GetValueRating(guy)=>3 Then charFed(guy)=fed
  Until charFed(guy)<>fed
  If charFed(guy)=5 Then charContract(guy)=0 : charHap(guy)=charHap(guy)-Rnd(0,5) : charSalary(guy)=GetValueRating(guy)*100
  If charFed(guy)<>5 Then charContract(guy)=Rnd(4,35) : charHap(guy)=charHap(guy)+Rnd(0,5) : charSalary(guy)=(GetValue(guy)*GetValue(guy))+(((GetValue(guy)*GetValue(guy))/100)*(charContract(guy)/2))
  If charFed(guy)=6 Then charContract(guy)=0 : charHap(guy)=charHap(guy)+Rnd(0,5) : charSalary(guy)=charSalary(guy)*2
  charSalary(guy)=RoundOff(charSalary(guy),10)
  If CheckActive(guy)=1 Then charVacant(guy)=1
  If fedSize(charFed(guy))<charLimit Then Trade(guy,fed,charFed(guy))
 EndIf
 ;wrestler released
 If event=201
  fedMoney(fed)=fedMoney(fed)-(charSalary(guy)*charContract(guy))
  charFed(guy)=5 : charContract(guy)=0
  If CheckActive(guy)=1 Then charVacant(guy)=1
  charHap(guy)=charHap(guy)-Rnd(0,5) : charSalary(guy)=GetValueRating(guy)*100
  charSalary(guy)=RoundOff(charSalary(guy),10)
  If fedSize(5)<charLimit Then Trade(guy,fed,charFed(guy))
 EndIf
 ;cripple
 If event=202 Or event=204
  eFoc(no_events)=0
  charNewEnd(guy)=1
  charNewStr(guy)=1
  charNewSkl(guy)=1
  charNewAgl(guy)=1
  charNewTough(guy)=1
  charNewHap(guy)=1
  charInjury(guy)=Rnd(10,30)
 EndIf
 ;death
 If event=203 Or event=205 Or event=206 Or event=207 Or event=208
  If fedSize(0)<charLimit Then Trade(guy,fed,0)
 EndIf
 ;shame
 If event=204 Or event=205 Or event=208 Then fedRep(fed)=fedRep(fed)-Rnd(1,5)
 ;new booker
 If event=220
  fedBooker(fed)=fedRoster(fed,Rnd(1,fedSize(fed)))
  charContract(fedBooker(fed))=charContract(fedBooker(fed))+20
  eChar(no_events)=fedBooker(fed)
 EndIf
 ;new champ
 If event=221
  iterations=0 : negStance=5
  Repeat
   iterations=iterations+1
   If iterations>1000 Then negStance=negStance-1
   If negStance<1 Then negStance=5
   guy=fedRoster(fed,Rnd(1,fedSize(fed)))
  Until guy<>fedChampWorld(fed) And GetValueRating(guy)=>negStance
  fedChampWorld(fed)=guy
  eChar(no_events)=fedChampWorld(fed)
  If fedChampWorld(fed)<>fedTitleHistChar(fed,fedTitleHistEntries(fed)) Or fedTitleHistEntries(fed)=0 Then LogNewChamp()
 EndIf
 ;BUY WRESTLER
 If event=222
  ;find candidate
  iterations=0
  Repeat
   iterations=iterations+1
   guy=Rnd(1,no_chars)
   negBuyout=(charContract(guy)*charSalary(guy))*GetValueRating(guy)
   randy=Rnd(0,charContract(guy))
   If iterations>10000 Then iterations=0 : negStance=Rnd(1,5) ;get what you can
  Until randy=0 And charFed(guy)<>fed And GetValueRating(guy)=negStance And charContract(guy)>0 And negBuyout<fedMoney(fed) And guy<>fedBooker(charFed(guy))
  eChar(no_events)=guy : charOldFed(guy)=charFed(guy)
  ;trasnfer
  If charFed(guy)=1
   negChar=guy : SellWrestler(1)
  Else
   negBuyout=RoundOff(negBuyout,10)
   fedMoney(fed)=fedMoney(fed)-negBuyout
   fedMoney(charFed(guy))=fedMoney(charFed(guy))+negBuyout
   charContract(guy)=Rnd(4,35) : charHap(guy)=charHap(guy)+Rnd(0,5) : charSalary(guy)=charSalary(guy)+((charSalary(guy)/100)*(charContract(guy)/2))
   charSalary(guy)=RoundOff(charSalary(guy),10)
   If CheckActive(guy)=1 Then charVacant(guy)=1
   If fedSize(fed)<charLimit Then Trade(guy,charFed(guy),fed)
  EndIf
 EndIf
End Function