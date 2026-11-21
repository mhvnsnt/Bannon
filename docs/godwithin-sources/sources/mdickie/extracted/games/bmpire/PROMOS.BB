;-----------------------------------------------------------------------------------------
;////////////////////////////////// BOOKING MPIRE: PROMOS //////////////////////////////////
;-----------------------------------------------------------------------------------------

.PromoData
Global matchPromo,promoFoc
Global promoLogic,promoTim,promoCam
Global speaker,promoMesser
Dim actor(3)
Dim promoReact(10)
Dim promoTitle$(100)
Dim promoDesc$(100)
Dim promoDuration(100)
Dim promoActor(100,3) ;-1=ref,0=none,1=next from team one,2=next from team two
promoTitle$(0)="None"
;//////////////////////
promoTitle$(1)="Mind Your Own Business"
promoDesc$(1)="Wrestler[2] scolds Wrestler[1] for interfering in a match..."
promoDuration(1)=1110
promoActor(1,1)=1 : promoActor(1,2)=2 : promoActor(1,3)=0
promoTitle$(2)="Enjoy The Interference?"
promoDesc$(2)="Wrestler[2] follows up after interfering with Wrestler[1]..."
promoDuration(2)=1110
promoActor(2,1)=1 : promoActor(2,2)=2 : promoActor(2,3)=0
promoTitle$(3)="Team Formation"
promoDesc$(3)="Team[1] announce their debut as a team..."
promoDuration(3)=1110
promoActor(3,1)=1 : promoActor(3,2)=1 : promoActor(3,3)=0
promoTitle$(4)="First Day At School"
promoDesc$(4)="Referee introduces Wrestler[1] to the world of wrestling..."
promoDuration(4)=1385
promoActor(4,1)=1 : promoActor(4,2)=-1 : promoActor(4,3)=0
promoTitle$(5)="Hostile Welcome"
promoDesc$(5)="Wrestler[2] takes exception to Wrestler[1]'s arrival..."
promoDuration(5)=1010
promoActor(5,1)=1 : promoActor(5,2)=2 : promoActor(5,3)=0
promoTitle$(6)="Friendly Welcome"
promoDesc$(6)="Wrestler[2] welcomes Wrestler[1] to the company..."
promoDuration(6)=1060
promoActor(6,1)=1 : promoActor(6,2)=2 : promoActor(6,3)=0
promoTitle$(7)="Get Outta Here!"
promoDesc$(7)="Wrestler[2] accuses Wrestler[1] of ruining the company..."
promoDuration(7)=1660
promoActor(7,1)=1 : promoActor(7,2)=2 : promoActor(7,3)=0
promoTitle$(8)="Insult Costume"
promoDesc$(8)="Wrestler[2] insults Wrestler[1]'s costume..."
promoDuration(8)=1110
promoActor(8,1)=1 : promoActor(8,2)=2 : promoActor(8,3)=0
promoTitle$(9)="Insult Name"
promoDesc$(9)="Wrestler[2] insults Wrestler[1]'s name..."
promoDuration(9)=1110
promoActor(9,1)=1 : promoActor(9,2)=2 : promoActor(9,3)=0
promoTitle$(10)="Tribute Speech"
promoDesc$(10)="Wrestler[1] pays tribute to a recent fatality..."
promoDuration(10)=1110
promoActor(10,1)=1 : promoActor(10,2)=0 : promoActor(10,3)=0
promoTitle$(11)="Charity Appeal"
promoDesc$(11)="Wrestler[1] and Wrestler[2] appeal for donations..."
promoDuration(11)=1385
promoActor(11,1)=1 : promoActor(11,2)=2 : promoActor(11,3)=0
promoTitle$(12)="Inter-Promotional Intro"
promoDesc$(12)="Referee[1] introduces a match between opposing federations..."
promoDuration(12)=1385
promoActor(12,1)=0 : promoActor(12,2)=0 : promoActor(12,3)=-1
promoTitle$(13)="Farewell Speech"
promoDesc$(13)="Wrestler[1] says goodbye to the fans..."
promoDuration(13)=1935
promoActor(13,1)=1 : promoActor(13,2)=0 : promoActor(13,3)=0
promoTitle$(14)="Third Rate Referee"
promoDesc$(14)="Wrestler[2] accuses Wrestler[1] of bad refereeing..."
promoDuration(14)=1110
promoActor(14,1)=1 : promoActor(14,2)=2 : promoActor(14,3)=0
promoTitle$(15)="Corrupt Referee"
promoDesc$(15)="Referee[1] vows to screw Wrestler[1]..."
promoDuration(15)=1385
promoActor(15,1)=1 : promoActor(15,2)=-1 : promoActor(15,3)=0
promoTitle$(16)="Match Summary"
promoDesc$(16)="Referee[1] summarizes the rules of the match..."
promoDuration(16)=1865
promoActor(16,1)=0 : promoActor(16,2)=0 : promoActor(16,3)=-1
promoTitle$(17)="World Title Threat"
promoDesc$(17)="Wrestler[2] vows to win Wrestler[1]'s title..."
promoDuration(17)=1110
promoActor(17,1)=1 : promoActor(17,2)=2 : promoActor(17,3)=-1
promoTitle$(18)="Inter Title Threat"
promoDesc$(18)="Wrestler[2] vows to win Wrestler[1]'s title..."
promoDuration(18)=1110
promoActor(18,1)=1 : promoActor(18,2)=2 : promoActor(18,3)=-1
promoTitle$(19)="Tag Title Threat"
promoDesc$(19)="Team[2] vow to steal Team[1]'s titles..."
promoDuration(19)=1110
promoActor(19,1)=1 : promoActor(19,2)=2 : promoActor(19,3)=2
promoTitle$(20)="World Title Boast"
promoDesc$(20)="Wrestler[2] vows to retain the World title..."
promoDuration(20)=1110
promoActor(20,1)=1 : promoActor(20,2)=2 : promoActor(20,3)=0
promoTitle$(21)="Inter Title Boast"
promoDesc$(21)="Wrestler[2] vows to retain the Inter title..."
promoDuration(21)=1110
promoActor(21,1)=1 : promoActor(21,2)=2 : promoActor(21,3)=0
promoTitle$(22)="Tag Title Boast"
promoDesc$(22)="Team[2] vow to retain the Tag titles..."
promoDuration(22)=1110
promoActor(22,1)=1 : promoActor(22,2)=2 : promoActor(22,3)=2
promoTitle$(23)="Friendly Competition"
promoDesc$(23)="Wrestler[1] and Wrestler[2] feel awkward about fighting..."
promoDuration(23)=1385
promoActor(23,1)=1 : promoActor(23,2)=2 : promoActor(23,3)=0
promoTitle$(24)="The Avenger"
promoDesc$(24)="Wrestler[2] scolds Wrestler[1] for attacking his friend..."
promoDuration(24)=1110
promoActor(24,1)=1 : promoActor(24,2)=2 : promoActor(24,3)=0
promoTitle$(25)="Face Turn"
promoDesc$(25)="Wrestler[1] pledges to change his ways..."
promoDuration(25)=1110
promoActor(25,1)=1 : promoActor(25,2)=2 : promoActor(25,3)=0
promoTitle$(26)="Heel Turn"
promoDesc$(26)="Wrestler[1] turns his back on the fans..."
promoDuration(26)=1110
promoActor(26,1)=1 : promoActor(26,2)=2 : promoActor(26,3)=0
promoTitle$(27)="Return From Injury" 
promoDesc$(27)="Wrestler[1] is excited to return to action..."
promoDuration(27)=1110
promoActor(27,1)=1 : promoActor(27,2)=2 : promoActor(27,3)=0
promoTitle$(28)="Guest Referee"
promoDesc$(28)="Referee[1] vows that justice will be served..."
promoDuration(28)=1110
promoActor(28,1)=-1 : promoActor(28,2)=0 : promoActor(28,3)=0
promoTitle$(29)="Advertising Campaign"
promoDesc$(29)="Wrestler[1] abuses his position to advertise beer..."
promoDuration(29)=1110
promoActor(29,1)=1 : promoActor(29,2)=2 : promoActor(29,3)=0
promoTitle$(30)="Wedding Ceremony"
promoDesc$(30)="Referee[1] joins Wrestler[1] and Wrestler[2] in marriage..."
promoDuration(30)=1510
promoActor(30,1)=1 : promoActor(30,2)=2 : promoActor(30,3)=-1
promoTitle$(31)="The Odd Couple"
promoDesc$(31)="Team[1] complain about being paired with each other..."
promoDuration(31)=1110
promoActor(31,1)=1 : promoActor(31,2)=1 : promoActor(31,3)=2
promoTitle$(32)="Guest Speaker"
promoDesc$(32)="Wrestler[2] teaches a group of students..."
promoDuration(32)=1110
promoActor(32,1)=2 : promoActor(32,2)=0 : promoActor(32,3)=0
promoTitle$(33)="World Contendership"
promoDesc$(33)="The World champion referees a match to find the #1 contender..."
promoDuration(33)=1110
promoActor(33,1)=0 : promoActor(33,2)=0 : promoActor(33,3)=-1
promoTitle$(34)="Play By The Rules"
promoDesc$(34)="Wrestler[2] accuses Wrestler[1] of being too hardcore..."
promoDuration(34)=1110
promoActor(34,1)=1 : promoActor(34,2)=2 : promoActor(34,3)=0
promoTitle$(35)="Hardcore Heaven"
promoDesc$(35)="Wrestler[2] accuses Wrestler[1] of being too technical..."
promoDuration(35)=1110
promoActor(35,1)=1 : promoActor(35,2)=2 : promoActor(35,3)=0
promoTitle$(36)="Hell in a Cell"
promoDesc$(36)="Wrestler[2] enjoys the Steel Cage stipulation..."
promoDuration(36)=1110
promoActor(36,1)=1 : promoActor(36,2)=2 : promoActor(36,3)=0
promoTitle$(37)="Insult Talent"
promoDesc$(37)="Wrestler[2] makes fun of Wrestler[1]'s career..."
promoDuration(37)=1110
promoActor(37,1)=1 : promoActor(37,2)=2 : promoActor(37,3)=0
promoTitle$(38)="Insult Moves"
promoDesc$(38)="Wrestler[2] belittles Wrestler[1]'s finisher..."
promoDuration(38)=1110
promoActor(38,1)=1 : promoActor(38,2)=2 : promoActor(38,3)=0
promoTitle$(39)="Close Call"
promoDesc$(39)="Wrestler[2] claims Wrestler[1] was lucky to win last time..."
promoDuration(39)=1110
promoActor(39,1)=1 : promoActor(39,2)=2 : promoActor(39,3)=0
promoTitle$(40)="Under New Management"
promoDesc$(40)="Wrestler[1] introduces his new manager to the world..."
promoDuration(40)=1110
promoActor(40,1)=1 : promoActor(40,2)=2 : promoActor(40,3)=0
promoTitle$(41)="Inter Contendership"
promoDesc$(41)="The Inter champion referees a match to find the #1 contender..."
promoDuration(41)=1110
promoActor(41,1)=0 : promoActor(41,2)=0 : promoActor(41,3)=-1
promoTitle$(42)="Good Riddence!"
promoDesc$(42)="Wrestler[1] couldn't care less about losing his job..."
promoDuration(42)=1385
promoActor(42,1)=1 : promoActor(42,2)=0 : promoActor(42,3)=0
promoTitle$(43)="Friend Theft Auto"
promoDesc$(43)="Wrestler[2] accuses Wrestler[1] of stealing his friend..."
promoDuration(43)=1110
promoActor(43,1)=1 : promoActor(43,2)=2 : promoActor(43,3)=0
promoTitle$(44)="Three's A Crowd"
promoDesc$(44)="Wrestler[2] scolds Wrestler[1] for finding a new friend..."
promoDuration(44)=1110
promoActor(44,1)=1 : promoActor(44,2)=2 : promoActor(44,3)=0
promoTitle$(45)="Paper Champion"
promoDesc$(45)="Wrestler[2] feels he's not a respected champion..."
promoDuration(45)=1110
promoActor(45,1)=1 : promoActor(45,2)=2 : promoActor(45,3)=0
promoTitle$(46)="Caretaker Champion"
promoDesc$(46)="Wrestler[2] accuses Wrestler[1] of being a lucky champion..."
promoDuration(46)=1385
promoActor(46,1)=1 : promoActor(46,2)=2 : promoActor(46,3)=0
promoTitle$(47)="Shoot On Company"
promoDesc$(47)="Wrestler[1] expresses his disdain for the company..."
promoDuration(47)=1385
promoActor(47,1)=1 : promoActor(47,2)=0 : promoActor(47,3)=0
promoTitle$(48)="Shoot On Enemy"
promoDesc$(48)="Wrestler[1] calls out his REAL enemy..."
promoDuration(48)=1385
promoActor(48,1)=1 : promoActor(48,2)=2 : promoActor(48,3)=0
promoTitle$(49)="Shoot For Friend"
promoDesc$(49)="Wrestler[1] speaks out on behalf of his friend..."
promoDuration(49)=1385
promoActor(49,1)=1 : promoActor(49,2)=2 : promoActor(49,3)=0
promoTitle$(50)="Booker Initiation"
promoDesc$(50)="Wrestler[1] takes over from Wrestler[2] as booker!"
promoDuration(50)=3035
promoActor(50,1)=1 : promoActor(50,2)=2 : promoActor(50,3)=0
promoTitle$(51)="Sacked By The Network"
promoDesc$(51)="Wrestler[1] is sacked by the TV Network!"
promoDuration(51)=1385
promoActor(51,1)=1 : promoActor(51,2)=2 : promoActor(51,3)=0
promoTitle$(52)="Congratulated By The Network"
promoDesc$(52)="Wrestler[1] is congratulated by the Network!"
promoDuration(52)=1385
promoActor(52,1)=1 : promoActor(52,2)=2 : promoActor(52,3)=0
promoTitle$(53)="Inter-Promotional: Team Into"
promoDesc$(53)="Referee[1] introduces a match between each federation's team..."
promoDuration(53)=1385
promoActor(53,1)=0 : promoActor(53,2)=0 : promoActor(53,3)=-1
promoTitle$(54)="Bury The Hatchet"
promoDesc$(54)="Wrestler[1] and Wrestler[2] bring an end to their feud..."
promoDuration(54)=1385
promoActor(54,1)=1 : promoActor(54,2)=2 : promoActor(54,3)=0
promoTitle$(55)="The Weakest Link"
promoDesc$(55)="Wrestler[2] blames Wrestler[1] for their team's failure..."
promoDuration(55)=1110
promoActor(55,1)=1 : promoActor(55,2)=2 : promoActor(55,3)=0
promoTitle$(56)="Invasion!"
promoDesc$(56)="Wrestlers from an opposing federation declare war!"
promoDuration(56)=560
promoActor(56,1)=1 : promoActor(56,2)=2 : promoActor(56,3)=2
promoTitle$(57)="World Title Campaign"
promoDesc$(57)="Wrestler[1] vows to hunt down the World champion..."
promoDuration(57)=1110
promoActor(57,1)=1 : promoActor(57,2)=0 : promoActor(57,3)=0
promoTitle$(58)="Inter Title Campaign"
promoDesc$(58)="Wrestler[1] vows to hunt down the Inter champion..."
promoDuration(58)=1110
promoActor(58,1)=1 : promoActor(58,2)=0 : promoActor(58,3)=0
promoTitle$(59)="Tag Title Campaign"
promoDesc$(59)="Team[1] vow to hunt down the Tag champions..."
promoDuration(59)=1110
promoActor(59,1)=1 : promoActor(59,2)=1 : promoActor(59,3)=0
promoTitle$(60)="Legend Killer"
promoDesc$(60)="Wrestler[1] vows to destroy his veteran opponent..."
promoDuration(60)=1385
promoActor(60,1)=1 : promoActor(60,2)=2 : promoActor(60,3)=0
promoTitle$(61)="Career Killer"
promoDesc$(61)="Wrestler[1] brags about his dangerous reputation..."
promoDuration(61)=1385
promoActor(61,1)=1 : promoActor(61,2)=2 : promoActor(61,3)=0
promoTitle$(62)="Together Again"
promoDesc$(62)="Team[1] announce their return as a team..."
promoDuration(62)=1110
promoActor(62,1)=1 : promoActor(62,2)=1 : promoActor(62,3)=0
promoTitle$(63)="Guest Partner"
promoDesc$(63)="Team[1] come together for one night only..."
promoDuration(63)=1110
promoActor(63,1)=1 : promoActor(63,2)=1 : promoActor(63,3)=2
promoTitle$(64)="New Recruit"
promoDesc$(64)="Team[1] welcomes a new member to the crew..."
promoDuration(64)=1110
promoActor(64,1)=1 : promoActor(64,2)=1 : promoActor(64,3)=0
promoTitle$(65)="Return From Absence"
promoDesc$(65)="Wrestler[1] returns and vows to shake things up..."
promoDuration(65)=1660
promoActor(65,1)=1 : promoActor(65,2)=0 : promoActor(65,3)=0
promoTitle$(66)="Challenging Times"
promoDesc$(66)="Wrestler[1] claims to have done it all..."
promoDuration(66)=1660
promoActor(66,1)=1 : promoActor(66,2)=2 : promoActor(66,3)=0
promoTitle$(67)="In Sickness & In Health"
promoDesc$(67)="Wrestler[1] claims Wrestler[2] only won because of poor health..."
promoDuration(67)=1110
promoActor(67,1)=1 : promoActor(67,2)=2 : promoActor(67,3)=0
promoTitle$(68)="Retirement Stipulation"
promoDesc$(68)="Wrestler[1] takes delight in the 'Retirement' stipulation..."
promoDuration(68)=1110
promoActor(68,1)=1 : promoActor(68,2)=2 : promoActor(68,3)=0
promoTitle$(69)="Hair Stipulation"
promoDesc$(69)="Wrestler[1] demands a 'Hair vs Hair' stipulation..."
promoDuration(69)=835
promoActor(69,1)=1 : promoActor(69,2)=2 : promoActor(69,3)=0
promoTitle$(70)="Out Of The Shadows"
promoDesc$(70)="Wrestler[1] is sick of living in the shadow of Wrestler[2]..."
promoDuration(70)=1385
promoActor(70,1)=1 : promoActor(70,2)=2 : promoActor(70,3)=0

;------------------ PROMO LIBRARY -------------------------
.PromoLibrary
Dim promoLib(100)
For count=1 To 100
 promoLib(count)=-1
Next
promoLib(0)=0
;Announcements (1-20)
promoLib(1)=16 : promoLib(2)=5 : promoLib(3)=6 : promoLib(4)=27 : promoLib(5)=65
promoLib(6)=13 : promoLib(7)=42 : promoLib(8)=25 : promoLib(9)=26 : promoLib(10)=28
promoLib(11)=66 : promoLib(12)=69 : promoLib(13)=68 : promoLib(14)=29 : promoLib(15)=47
promoLib(16)=48 : promoLib(17)=49 : promoLib(18)=-1 : promoLib(19)=10 : promoLib(20)=11
;Championships (21-40)
promoLib(21)=20 : promoLib(22)=21 : promoLib(23)=22 : promoLib(24)=17 : promoLib(25)=18
promoLib(26)=19 : promoLib(27)=57 : promoLib(28)=58 : promoLib(29)=59 : promoLib(30)=33
promoLib(31)=41 : promoLib(32)=45 : promoLib(33)=46
;Relationships (41-60)
promoLib(41)=3 : promoLib(42)=62 : promoLib(43)=64 : promoLib(44)=63 : promoLib(45)=31
promoLib(46)=55 : promoLib(47)=70 : promoLib(48)=40 : promoLib(49)=30 : promoLib(50)=15
promoLib(51)=43 : promoLib(52)=44 : promoLib(53)=23 : promoLib(54)=54
;Arguments (61-100)
promoLib(61)=1 : promoLib(62)=2 : promoLib(63)=24 : promoLib(64)=7 : promoLib(65)=8
promoLib(66)=9 : promoLib(67)=37 : promoLib(68)=38 : promoLib(69)=14 : promoLib(70)=34
promoLib(71)=35 : promoLib(72)=36 :promoLib(73)=39 : promoLib(74)=67 : promoLib(75)=60
promoLib(76)=61

;****************************************************************************
;/////////////////////////// PROMO FUNCTIONS ////////////////////////////////
;****************************************************************************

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
Function OutlineStraight(script$,x,y,r1,g1,b1,r2,g2,b2)
 Color r1,g1,b1
 Text x+1,y,script$,0,1
 Text x-1,y,script$,0,1
 Text x,y+1,script$,0,1
 Text x,y-1,script$,0,1
 Color r2,g2,b2
 Text x,y,script$,0,1
End Function

;OUTLINE w/SHADOW
Function OutlineS(script$,x,y,r1,g1,b1,r2,g2,b2)
 Color r1,g1,b1
 Text x-1,y,script$,1,1
 Text x,y-1,script$,1,1
 Color 0,0,0
 Text x+2,y+2,script$,1,1
 Color r2,g2,b2
 Text x,y,script$,1,1
End Function

;OUTLINE STRAIGHT w/SHADOW
Function OutlineStraightS(script$,x,y,r1,g1,b1,r2,g2,b2)
 Color r1,g1,b1
 Text x-1,y,script$,0,1
 Text x,y-1,script$,0,1
 Color 0,0,0
 Text x+2,y+2,script$,0,1
 Color r2,g2,b2
 Text x,y,script$,0,1
End Function

;INITIATE MARQUE MESSAGE
Function Marque(cyc,topic,colour)
 marX#=900 : marY#=30 : marColour=colour
 If topic=1
  If matchTeams>0 Then affix$="team's total to "+tmFalls(pTeam(cyc))+" falls..." Else affix$="total to "+pFalls(cyc)+" falls..."
  If matchWinStyle=0 Then marScript$=pName$(cyc)+" has scored a DQ, bringing his "+affix$
  If matchWinStyle=1 Then marScript$=pName$(cyc)+" has scored a pinfall, bringing his "+affix$
  If matchWinStyle=2 Then marScript$=pName$(cyc)+" has scored a submission, bringing his "+affix$
 EndIf
 If topic=2 
  If matchWinStyle=0 Then marScript$=pName$(cyc)+" has taken the lead with a DQ..." 
  If matchWinStyle=1 Then marScript$=pName$(cyc)+" has taken the lead with a pinfall..." 
  If matchWinStyle=2 Then marScript$=pName$(cyc)+" has taken the lead with a submission..." 
 EndIf
 If topic=3 
  If matchWinStyle=0 Then marScript$=pName$(cyc)+" has been ELIMINATED by disqualification..."
  If matchWinStyle=1 Then marScript$=pName$(cyc)+" has been ELIMINATED by pinfall..."
  If matchWinStyle=2 Then marScript$=pName$(cyc)+" has been ELIMINATED by submission..."
  If matchWinStyle=3 Then marScript$=pName$(cyc)+" has been ELIMINATED by knock-out..."
  If matchWinStyle=4 Then marScript$=pName$(cyc)+" has been ELIMINATED by injury..."
  If matchWinStyle=5 Then marScript$=pName$(cyc)+" has been ELIMINATED by bloodshed..."
  If matchWinStyle=6 Then marScript$=pName$(cyc)+" has been ELIMINATED by ring-out..."
 EndIf
 If topic=4 Then marScript$=pName$(cyc)+" has entered the match..."
 If topic=10 Then marScript$="1 minute until the BLAST!"
 If topic=11 Then marScript$="5 minutes remaining..."
 If topic=12 Then marScript$="1 minute remaining!"
 If topic=20 Then marScript$="Your use of steroids has induced a mild heart attack!"
 If topic=21 Then marScript$="YOUR USE OF STEROIDS HAS INDUCED A MAJOR HEART ATTACK!!!"
 ;diagnostic!
 If topic=99 Then marScript$=pName$(cyc)+" had trouble focusing! Ended with "+pName$(pFoc(cyc))+"..."
End Function
 
;////////////////////////////// PROMOS /////////////////////////////////////////
Function Subtitles()
 SetFont font3
 If optRes=0 Then SetFont font1
 If optRes=1 Then SetFont font2
 r1=100 : g1=100 : b1=100
 r2=250 : g2=250 : b2=250
 x=rX#(400) : y=rY#(505) : s=rY#(32)
 promoCam=1
 For count=1 To 3
  pSpeaking(actor(count))=0
 Next
 ;Outline("This line is a test. Very much a test. In fact, nothing but a test!",400,y,r1,g1,b1,r2,g2,b2)
 ;***************************** -1. SCREW UP! **************************
 If matchPromo=-1
  If promoTim>25 And promoTim<275
   PassTheMic(speaker,0,-1)
   OutlineS("Er... i... uh... DAMN! I forgot my line! SCREW IT!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("It was a stupid promo anyway! Just start the match...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<200 And promoReact(10)=0 Then Pop(speaker,8,1) : Pop(speaker,9,1) : promoReact(10)=1
  EndIf
 EndIf
 ;***************************** 1. WHY D'YOU INTERFER?! **************************
 If matchPromo=1
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("What the hell are you up to, "+pName$(actor(1))+"?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Who do you think you are, interfering in MY business?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("A guy that messes with my career is either mighty brave",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("or mighty STUPID! Which are you, boy?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,8,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),0)
   OutlineS("Hey, i was just evening up the score! You've been throwing",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("your weight around a little too much for my liking...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,6,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Yeah, i make people's lives a misery alright - and you've",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("just added yourself to the list!!! Watch your back...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 2. GLAD I INTERFERED! **************************
 If matchPromo=2
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),0) : PushTurn(actor(2),actor(1))
   OutlineS("Ha, ha - i guess you're wondering why i interfered in",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("your match last week, huh "+pName$(actor(1))+"?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),actor(2),1)
   OutlineS("No, no. Quite frankly, i don't care what you're up to...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("All i care about is kicking your ass all over this arena!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,8,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I bring a bit of class to your match by showing my face -",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("and THAT's the thanks i get?! You ungrateful animal...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I guess i didn't make a good enough impression the first time?",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Well, don't worry because i'm gonna make a BIG impact right now!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;********************************* 3. TEAM FORMATION ***********************************
 If matchPromo=3
  If game=1 And matchTeams=<0 Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,-1)
   OutlineS("Ladies and gentlemen, you have the good fortune",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to witness a great moment in history here tonight!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),0,-1) : pHeel(actor(2))=pHeel(actor(1))
   OutlineS("Me and "+pName$(actor(1))+" were good enough on",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("our own - but now we're tearing it up as a TEAM!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,1)
   OutlineS("That's right. All the other teams better watch out!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Me and "+pName$(actor(2))+" are raising the bar...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),0)
   OutlineS("No doubt. But actions speak louder than words - so",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("let's show the whole world what we're talking about!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeTeam(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 4. THE BEGINNING **************************
 If matchPromo=4
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(2),actor(1),0)
   OutlineS("So... "+pName$(actor(1))+", you wanna be a wrestler huh?",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Well, i hope you know it's not an easy business to be in...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Sure, the bigtime is glamorous - but this ain't the 'bigtime'.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Hell, you'll be lucky if you EVER see the bright lights!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0)
   OutlineS("I've got guys who've been wrestling here for YEARS without",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("a single contract offer. You've gotta realise that...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),0)
   OutlineS("That said, we're here to put you on the right track. It'll",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("be tough - and you won't make a dime - but stick with it...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("OK, i respect how hard this business is. Enough of the horror",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("stories! Let me show you what i can do in the ring...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
 EndIf
 ;***************************** 5. HOSTILE WELCOME TO THE FED **************************
 If matchPromo=5
  If game=1 And charOldVacant(pChar(1))=0 Then promoLogic=0
  If promoTim>850 And promoTim<1000
   PassTheMic(actor(1),0,-1)
   OutlineS("Finally, "+pName$(speaker)+" has come to...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(fedName$(fed)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Whoa, whoa! It's MY job to introduce your sorry ass",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to these fans! They're MY people - not yours...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),-1) : PushTurn(actor(2),actor(1))
   OutlineS("After all, you're not gonna be here very long. This",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("company is too tough for a 3rd rate grappler like you!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("The bell's gonna ring, i'm gonna tear you up in a matter",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("of seconds - and that'll be the end of your sorry career...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 6. NICE WELCOME TO THE FED **************************
 If matchPromo=6
  If game=1 And charOldVacant(pChar(1))=0 Then promoLogic=0
  If promoTim>850 And promoTim<1050
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Hi, "+pName$(actor(1))+". It's good to have you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("here at "+fedName$(fed)+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,10,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0)
   OutlineS("We've all heard a lot about you. Sounds like you've",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("been causing quite a stir in this business?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),-1)
   OutlineS("I'm honoured to be the one that kicks off your time",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("with us! Let's see what you're really made of...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,7,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("Thanks, "+pName$(actor(2))+". It's good to be here.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I don't think you'll be so happy when i beat you though!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeFriends(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 7. NOBODY WANTS YOU HERE **************************
 If matchPromo=7
  If game=1 And charContract(pChar(1))=0 Then promoLogic=0
  If promoTim>1400 And promoTim<1650
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Why do you keep turning up here week after week?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("NOBODY wants you here, "+pName$(actor(1))+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1520 And promoReact(1)=0 Then Pop(speaker,6,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("You drag your carcass into this ring, stink the place up,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("bore the crowd to tears - and then take home a cheque?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1220 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Losers like you shouldn't get ANY money! It should all go",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to REAL wrestlers like me! Do everyone a favour and leave...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(3)=0 Then Pop(speaker,9,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("What the hell are you talking about, "+pName$(actor(2))+"?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I 've got a legitimate contract like everybody else!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("I take it you're not happy with YOUR miserable career?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Whatever it is - don't take it out on me...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(5)=0 Then Pop(speaker,8,1) : promoReact(5)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("And as for 'boring the crowd'? Come over here and i'll",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("give them a massacre that they'll NEVER forget!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(6)=0 Then Pop(speaker,7,1) : promoReact(6)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 8. INSULT CLOTHES **************************
 If matchPromo=8
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),0) : PushTurn(actor(2),actor(1))
   OutlineS("Yo, "+pName$(actor(1))+", what the hell are you wearing?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Ha, ha, ha! Seriously man, you look like crap!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,8,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0)
   OutlineS("I like to think i'm a trend-setter backstage...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Why didn't you come to ME for some advice, man?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),-1)
   OutlineS("Oh... is it because cash is running a little low? Your lousy",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("career has driven you to dig clothes out of the garbage?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("I'm glad you're taking such an interest in my costume,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("because these BOOTS are gonna be in your face damn soon!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 9. INSULT NAME **************************
 If matchPromo=9
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),0)
   OutlineS(pName$(actor(1))+"?! What the hell kind of name is that?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Ha, ha, ha! Let me ask you something, kid...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,8,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0) : PushTurn(actor(2),actor(1))
   OutlineS("D'you think i got where i am today with a STUPID name like",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(pName$(actor(1))+"?! You've gotta respect yourself, son...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,9,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("But don't worry - it doesn't matter what YOUR name is...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("After all, you're gonna be HISTORY after this match!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Yeah, my name IS going down in 'history'... as the guy",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("that kicked your ass and tore the house down!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 10. TRIBUTE **************************
 If matchPromo=10
  If game=1 And gamSchedule(GetDate())<>3 Then promoLogic=0
  g=GetGender(fedRoster(9,fedSize(9)))
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,0)
   OutlineS("I'm sure you're all aware of "+charName$(fedRoster(9,fedSize(9)))+"'s death.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Well, tonight this entire show is a tribute to "+Him$(g)+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(0,10,1) : promoReact(1)=1 : PromoCharm(3)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,0)
   OutlineS(charName$(fedRoster(9,fedSize(9)))+" was a great wrestler and, more",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("importantly, a great man. One that will be missed by us all...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(0,6,1) : promoReact(2)=1 : PromoCharm(3)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,0)
   OutlineS(He$(g)+" lived for "+Lower$(His$(g))+" family, by whom "+Lower$(He$(g))+" is survived. We",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("hope the money raised tonight gives them some consolation...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(0,10,1) : promoReact(3)=1 : PromoCharm(3)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),0,0)
   OutlineS("OK, enough talking. "+charName$(fedRoster(9,fedSize(9)))+" is sitting",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("up there waiting for a show! Let's give "+Him$(g)+" one...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(0,8,1) : promoReact(4)=1 : PromoCharm(3)
  EndIf
 EndIf
 ;***************************** 11. CHARITY **************************
 If matchPromo=11
  If game=1 And gamSchedule(GetDate())<>4 Then promoLogic=0
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),0,-1)
   OutlineS(pName$(actor(2))+" and I are out here tonight",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("for much more than a just another wrestling match...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(speaker,6,1) : promoReact(1)=1 : PromoCharm(3)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),0,0)
   OutlineS("Tonight's show is a special charity event that will raise",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("MILLIONS of dollars for good causes all over the world!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<920 And promoReact(2)=0 Then Pop(0,7,1) : promoReact(2)=1 : PromoCharm(3)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,0)
   OutlineS("All of you in attendance have already done your bit by",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("turning up, so give yourselves a round of applause!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(3)=0 Then Pop(0,10,1) : promoReact(3)=1 : PromoCharm(3)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),0,1)
   OutlineS("But everybody at home; you need to pick the phone",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("right now and pledge your donation on our hotline!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(4)=0 Then Pop(0,8,1) : promoReact(4)=1 : PromoCharm(3)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),0)
   OutlineS("Enough talking, "+pName$(actor(2))+". Let's give",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("the world a match that's worthy of a BIG donation!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(5)=0 Then Pop(0,7,1) : promoReact(5)=1 : PromoCharm(3)
  EndIf
 EndIf
 ;***************************** 12. INTER-PROMOTIONAL: SINGLES MATCH **************************
 If matchPromo=12
  If game=1 And gamSchedule(GetDate())<5 Then promoLogic=0
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(3),0,0)
   OutlineS("Ladies and gentlemen, welcome to this special contest",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("between "+fedName$(charFed(pChar(1)))+" & "+fedName$(charFed(pChar(2)))+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(0,7,1) : promoReact(1)=1 : PromoCharm(3)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(3),1,0)
   OutlineS("Let me first introduce "+fedName$(charFed(pChar(1)))+"'s",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("contestant... '"+pName$(1)+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(2)=0 Then Pop(actor(1),2,1) : promoReact(2)=1 : PromoCharm(3)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(3),2,0)
   OutlineS("And representing "+fedName$(charFed(pChar(2)))+",",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("please welcome... '"+pName$(2)+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(3)=0 Then Pop(actor(2),2,1) : promoReact(3)=1 : PromoCharm(3)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(3),0,0)
   OutlineS("Last but not least; my name is "+pName$(speaker),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("and i will be the special guest referee for tonight...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(4)=0 Then Pop(0,6,1) : promoReact(4)=1 : PromoCharm(3)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(3),1,1)
   OutlineS("OK, let's get this thing underway! I know emotions are",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("running high tonight, but please make it a clean contest...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(5)=0 Then Pop(0,7,1) : promoReact(5)=1 : PromoCharm(3)
  EndIf
 EndIf
 ;***************************** 13. FAREWELL **************************
 If matchPromo=13
  If game=1 And charContract(pChar(1))>1 Then promoLogic=0
  If promoTim>1675 And promoTim<1925
   PassTheMic(actor(1),0,0)
   OutlineS("If i can be serious for a minute, i've got an",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("important announcement to make about my future...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1800 And promoReact(1)=0 Then Pop(speaker,5,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>1400 And promoTim<1650
   PassTheMic(actor(1),0,-1)
   OutlineS("You may have heard that my contract with",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(fedName$(fed)+" expires next week...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1560 And promoReact(2)=0 Then Pop(speaker,9,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),0,-1)
   OutlineS("Well, that's true - so this could very well be",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("my last match here at "+fedName$(fed)+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,-1)
   OutlineS("If "+charName$(fedBooker(fed))+" and myself can't figure",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("out a new contract next week then i won't be around...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<920 And promoReact(4)=0 Then Pop(speaker,3-pHeel(speaker),1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,1) : pHeel(speaker)=0
   OutlineS("In case that happens, i just wanted to let you all",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("know that i've truly enjoyed wrestling for you...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(5)=0 Then Pop(speaker,10,1) : promoReact(5)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,0)
   OutlineS("I'll miss this great crowd - and i'll miss those",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("fantastic wrestlers backstage! I really will...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<430 And promoReact(6)=0 Then Pop(speaker,8,1) : promoReact(6)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("But i'm not out of here yet! There's one final",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("ass to kick - so let's make it a memorable one!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(7)=0 Then Pop(speaker,7,1) : promoReact(7)=1 : PromoCharm(4)
  EndIf
 EndIf
 ;***************************** 14. 3rd RATE REF **************************
 If matchPromo=14
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("What the hell were you doing refereeing one of",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("MY matches?! You were clueless out there...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,5,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("Every single one of your calls SUCKED - not least",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("when you raised that retard's hand instead of mine!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,8,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Hey, i stepped in and called that match right down",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("the middle! Just accept that the better man won...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("SHUT UP! You're gonna pay for the damage you've done!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("All the referees in the world can't save you now...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 15. CORRUPT REFEREE **************************
 If matchPromo=15
  If game=1 And pChar(actor(2))<>charEnemy(pChar(1)) And pChar(1)<>charEnemy(pChar(actor(2)))
   promoLogic=0
  EndIf
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),actor(2),1)
   OutlineS(pName$(actor(2))+"?! What the hell are you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("doing in that referee uniform?! Get outta here...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1220 And promoReact(1)=0 Then Pop(speaker,8,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Hahaha! What, you didn't know i was booked to ref",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("this match?! I wouldn't miss it for the world...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(2)=0 Then Pop(speaker,8,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0) : PushTurn(actor(2),actor(1))
   OutlineS("What's wrong? Are you afraid my deep HATRED for",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("you is going to affect my judgement?! Hahaha...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I'm insulted! You think i can't put my feelings",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("aside and be professional about this match?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(4)=0 Then Pop(speaker,11,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Do what you want - but if you screw with me then",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("there'll be TWO people getting their asses kicked!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<150 And promoReact(5)=0 Then Pop(0,7,1) : promoReact(5)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 16. MATCH SUMMARY **************************
 If matchPromo=16
  If matchTeams>0 Then format$="team" Else format$="wrestler"
  If promoTim>1600 And promoTim<1850
   PassTheMic(actor(3),1,-1)
   OutlineS("OK guys, let me run through the rules of this",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("match to make sure we're on the same page...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1700 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1
  EndIf
  If promoTim>1375 And promoTim<1575
   PassTheMic(actor(3),1,-1)
   If matchType=0 Then OutlineS("It's aimless, so NOBODY",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If matchType=1 Then OutlineS("The first "+format$+" to score a fall",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If matchType=2 Then OutlineS("The first "+format$+" to score 2 falls",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If matchType=3 Then OutlineS("The "+format$+" with the most falls",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If matchType=4 Then OutlineS("The LAST "+format$+" to score a fall",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If matchType=5 Then OutlineS("The last surviving "+format$,x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("will win this match...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>1150 And promoTim<1350
   PassTheMic(actor(3),2,-1)
   If matchPins=0 Then OutlineS("Pins will NOT be counted...",x,(y+s)-(s/2),0,0,0,200,100,100)
   If matchPins=1 Then OutlineS("Pins WILL be counted...",x,(y+s)-(s/2),0,0,0,100,200,100)
   If matchSubs=0 Then OutlineS("Submissions will NOT be counted...",x,(y+s)+(s/2),0,0,0,200,100,100)
   If matchSubs=1 Then OutlineS("Submissions WILL be counted...",x,(y+s)+(s/2),0,0,0,100,200,100)
  EndIf
  If promoTim>925 And promoTim<1125
   PassTheMic(actor(3),2,-1)
   If matchKOs=0 Then OutlineS("Knock-outs will NOT be counted...",x,(y+s)-(s/2),0,0,0,200,100,100)
   If matchKOs=1 Then OutlineS("Knock-outs WILL be counted...",x,(y+s)-(s/2),0,0,0,100,200,100)
   If matchInjs=0 Then OutlineS("Injuries will NOT be counted...",x,(y+s)+(s/2),0,0,0,200,100,100)
   If matchInjs=1 Then OutlineS("Injuries WILL be counted...",x,(y+s)+(s/2),0,0,0,100,200,100)
  EndIf
  If promoTim>700 And promoTim<900
   PassTheMic(actor(3),2,-1)
   If matchBlood=0 Then OutlineS("Bleeding will NOT be counted...",x,(y+s)-(s/2),0,0,0,200,100,100)
   If matchBlood=1 Then OutlineS("Excessive bleeding WILL be counted...",x,(y+s)-(s/2),0,0,0,100,200,100)
   If matchOTT=0 Then OutlineS("Falls to the outside will NOT be counted...",x,(y+s)+(s/2),0,0,0,200,100,100)
   If matchOTT=1 Then OutlineS("Falls to the outside WILL be counted...",x,(y+s)+(s/2),0,0,0,100,200,100)
  EndIf
  If promoTim>475 And promoTim<675
   PassTheMic(actor(3),1,-1)
   If matchRules=0
    OutlineS("Falls count ANYWHERE in the arena, weapons ARE",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
    OutlineS("permitted, and there will be NO rope breaks!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   EndIf
   If matchRules=1
    OutlineS("Falls only count INSIDE the ring, weapons ARE",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
    OutlineS("permitted, but rope breaks WILL be enforced...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   EndIf
   If matchRules=2
    OutlineS("Falls only count INSIDE the ring, weapons will",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
    OutlineS("NOT be tolerated, and rope breaks WILL be enforced!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   EndIf
  EndIf
  If promoTim>250 And promoTim<450
   PassTheMic(actor(3),2,-1)
   OutlineS("In closing, i would like to remind you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   If matchTimeLim=0 Then OutlineS("that there is NO time limit...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If matchTimeLim>0 Then OutlineS("that there's a time limit of "+matchTimeLim+" minutes...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>25 And promoTim<225
   PassTheMic(actor(3),1,-1)
   OutlineS("OK, are we all clear about those stipulations?",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Good, now let's get this match underway!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<120 And promoReact(2)=0 Then Pop(0,7,1) : promoReact(2)=1
  EndIf
 EndIf
 ;***************************** 17. WORLD TITLE VOW **************************
 If matchPromo=17
  If game=1 And pChar(1)<>fedChampWorld(fed) Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(3),actor(1),0)
   OutlineS("Ladies and gentlemen, please welcome your",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("World Champion... '"+pName$(actor(1))+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(actor(1),2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(3),1) : PushTurn(actor(2),actor(1))
   OutlineS("SHUT THE HELL UP! That son of a bitch ain't no",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("'champion'. I'M the king of "+fedName$(fed)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Take that smile of your face, "+pName$(actor(1))+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Tonight, you're gonna kiss that belt goodbye...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("Haha, this gold is staying right around MY waist.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("But come here and i'll let YOU 'kiss it goodbye'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 18. INTER TITLE VOW **************************
 If matchPromo=18
  If game=1 And pChar(1)<>fedChampInter(fed) Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(3),actor(1),0)
   OutlineS("Ladies and gentlemen, please welcome your",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Inter Champion... '"+pName$(actor(1))+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(actor(1),2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(3),-1)
   OutlineS("Yeah, and now say hello to your FUTURE",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Inter Champion: '"+pName$(speaker)+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS(pName$(actor(1))+", you don't deserve to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("represent the up-and-coming talent here!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,9,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I'M the hottest thing in "+fedName$(fed)+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("And i'm gonna show the whole world right now...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 19. TAG TITLE VOW **************************
 If matchPromo=19
  If game=1 And pChar(1)<>fedChampTag1(fed) And pChar(1)<>fedChampTag2(fed) Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("Hey, "+pName$(1)+" and "+pName$(2)+",",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("get your talentless hands off OUR belts!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(3),actor(1),1)
   OutlineS("Everyone knows that me and "+pName$(actor(2))+" are",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("the REAL champions of "+fedName$(fed)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,5,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(3),-1)
   OutlineS("Oh really? Well, unfortunately for you two losers,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("actions speak louder than words in this business!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,7,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("We'll give you ACTION, alright! Come on,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(pName$(actor(3))+" - let's take those titles...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<170 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 20. WORLD TITLE BOAST **************************
 If matchPromo=20
  If game=1 And pChar(actor(2))<>fedChampWorld(fed) Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("What makes you think you're good enough to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("stand in the same ring as me, "+pName$(actor(1))+"?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,5,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0)
   OutlineS("I'm the GREATEST "+fedName$(fed),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("World Champion of all time!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I've crushed all-comers - and YOU think",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("you've got what it takes to defeat me?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I'm sick of all you wannabe's! Ring that bell!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I wanna make an example out of this one...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 21. INTER TITLE BOAST **************************
 If matchPromo=21
  If game=1 And pChar(actor(2))<>fedChampInter(fed) Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("Haha, what's this? Another rookie loser for me",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to tear up?! Let me tell you something, kid...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,8,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Being the Inter Champion is a great responsibility.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I represent the very BEST young talent in "+fedShort$(fed)+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Do you seriously think that YOU are in",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("the same league as ME?! You're no champion...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("Don't try to psyche ME out, "+pName$(actor(2))+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I do my talking in the ring, so ring that bell...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 22. TAG TITLE BOAST **************************
 If matchPromo=22
  If game=1 And pChar(actor(2))<>fedChampTag1(fed) And pChar(actor(2))<>fedChampTag2(fed) Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(3),-1)
   OutlineS("Being the Tag Champions isn't as glamorous as",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("people think, is it "+pName$(actor(3))+"?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,5,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(3),1) : PushTurn(actor(2),actor(1))
   OutlineS("We're amongst the BEST in this company, yet",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("we always have to face the WORST opponents!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(3),actor(1),1)
   OutlineS("Yeah, i'm sick of breathing the same air as",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("losers such as "+pName$(actor(1))+" and his little pal!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,8,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(3),1)
   OutlineS("Don't worry. When we're done knocking you out, you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("won't be 'breathing' at all! Those titles are ours...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(3)))
  EndIf
 EndIf
 ;***************************** 23. FRIENDSHIP **************************
 If matchPromo=23
  If game=1 And pChar(actor(2))<>charFriend(pChar(1)) And pChar(actor(2))<>charManager(pChar(1)) Then promoLogic=0
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(2),actor(1),-1)
   OutlineS("Hey, "+pName$(actor(1))+", can you believe",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("we've been booked to wrestle each other?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(speaker,11,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("Yeah, things could get pretty damn awkward!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("But hey, let's just be professional about it...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(2)=0 Then Pop(speaker,6,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Alright, but i hope you know that i can't",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("go easy on you just because you're a friend...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(3)=0 Then Pop(speaker,9,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I need to win this match as much as any other -",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("and i'm gonna give it everything i've got...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),0)
   OutlineS("Good, i wouldn't have it any other way!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Ring the bell - and may the best man win...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(5)=0 Then Pop(speaker,7,1) : promoReact(5)=1 : PromoCharm(4)
  EndIf
 EndIf
 ;***************************** 24. FRIEND AVENGER **************************
 If matchPromo=24
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Hey, i guess you must be some kind of bigshot",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("beating on my friend, "+charName$(charFriend(pChar(actor(2))))+"?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(1),actor(2))
   OutlineS("Let's make one thing perfectly clear: when",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("you mess with my friends then you mess with ME!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("So come on, let's see how tough you are now!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Where's the big man that took out my friend?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS(charName$(charFriend(pChar(actor(2))))+" got what was coming to him,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("but don't worry - there's plenty to go around!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 25. TURN FACE **************************
 If matchPromo=25
  If game=1 And charHeel(pChar(1))=0 Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,0)
   OutlineS("Listen up, everybody - there's something i need",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to get off my chest before we go any further...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,0)
   OutlineS("I know i've been a jerk in recent times. I've",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("said and done some things that i'm not proud of...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,6,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,0) : pHeel(speaker)=0
   OutlineS("But i want to turn over a new leaf - starting NOW!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("With your help i know i can be a better wrestler!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Hey, are we done with the life-changing crap?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("This isn't The MDickie Show! Let's FIGHT...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
 EndIf
 ;***************************** 26. TURN HEEL **************************
 If matchPromo=26
  If game=1 And charHeel(pChar(1))=1 Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,1)
   OutlineS("If you screaming kids can be quiet for one",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("second, i've got something to say!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(0,3,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,1) : pHeel(speaker)=1
   OutlineS("I've pandered to you morons for too long - but",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("from now on i'm gonna do what i want, when i want!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,9,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,1)
   OutlineS("SCREW THE FANS! What did you losers ever do",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("for me?! From now on i fight only for ME!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Er... are you done? It's just that everybody in",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("this arena is waiting for me to kick your ass!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
 EndIf
 ;***************************** 27. INJURY RETURN **************************
 If matchPromo=27
  If game=1 And charOldInjured(pChar(1))=0 Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,0)
   OutlineS("It's great to be back in "+fedName$(fed)+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I'm over my injury and better than ever!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("Hahaha! Do you think ANYBODY here actually",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("missed you or even cares that you're back?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I don't know what you're so excited about",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("anyway. Don't get too comfortable, kid...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,9,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("After all, in a few short minutes i'm gonna",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("send you right back to intensive care!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 28. GUEST REFEREE **************************
 If matchPromo=28
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),1,1)
   OutlineS("It seems things have been getting a little",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("out of hand here at "+fedName$(fed)+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,6,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),2,1)
   OutlineS("Well not tonight - because "+charName$(fedBooker(fed))+" has",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("called me in especially to set things straight!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),1,1)
   OutlineS("If you step out of line in MY ring, i'll kick",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("BOTH of your asses as if i'm in the damn match!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,7,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),2,0)
   OutlineS("Are we all clear about that?! Alright then...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("RING THE BELL! Let's get this thing underway...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,9,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
 EndIf
 ;***************************** 29. BEER ENDORSEMENT **************************
 If matchPromo=29
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,0)
   OutlineS("Hello everybody. I'd like to talk to you today about",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("'Bullhorn Beer' - the world's leading beverage!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(0,3,1) : promoReact(1)=1
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,0)
   OutlineS("Mmmmm.... Bullhorn Beer has that refreshing, crisp",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("taste that can't be beat! Just like me in the ring...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,9,1) : promoReact(2)=1
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,0)
   OutlineS("Bullhorn Beer gives me the strength and courage",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to fight to the bitter end - like a raging BULL!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(1),actor(2))
   OutlineS("You've obviously 'sold-out' - but so has this ARENA!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("And they all want me to kick your money-grabbin' ass...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(0,7,1) : promoReact(4)=1
   ;If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 30. SUCCESSFUL MARRIAGE **************************
 If matchPromo=30
  If promoTim>1250 And promoTim<1500
   PassTheMic(actor(3),0,0)
   OutlineS("We're here today to join "+pName$(1),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("and "+pName$(2)+" in holy matrimony!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1380 And promoReact(1)=0 Then Pop(0,7,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>975 And promoTim<1225
   PassTheMic(actor(3),actor(1),0)
   OutlineS(pName$(1)+", do you take "+pName$(2),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to be your loving wife in and out of the ring?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1140 And promoReact(2)=0 Then Pop(speaker,9,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>850 And promoTim<950
   PassTheMic(actor(1),actor(3),0)
   OutlineS("I do...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim<920 And promoReact(3)=0 Then Pop(0,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(3),actor(2),0)
   OutlineS(pName$(2)+", do you take "+pName$(1),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to be your husband during injury and in health?",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<725 And promoReact(4)=0 Then Pop(speaker,9,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
  If promoTim>450 And promoTim<550
   PassTheMic(actor(2),actor(3),0)
   OutlineS("I do...",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim<525 And promoReact(5)=0 Then Pop(0,2,1) : promoReact(5)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<425
   PassTheMic(actor(3),actor(1),0)
   OutlineS("Then i now pronounce you husband and wife!",x,y+s,r1,g1,b1,r2,g2,b2)
   If promoTim<380 And promoReact(6)=0 Then Pop(speaker,10,1) : promoReact(6)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(3),0,0)
   OutlineS("The happy couple will now express their love in",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("a wrestling match... You may KICK the bride!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<170 And promoReact(7)=0 Then Pop(0,7,1) : promoReact(7)=1 : PromoCharm(4)
   If game=1 Then BecomeTeam(pChar(actor(1)),pChar(actor(2)))
   pHeel(actor(2))=pHeel(actor(1))
  EndIf
 EndIf
 ;********************************* 31. FORCED TEAM ***********************************
 If matchPromo=31
  If game=1 And pChar(2)<>charEnemy(pChar(1)) And pChar(1)<>charEnemy(pChar(2)) Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I can't believe "+charName$(fedBooker(fed))+" lumbered",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("me with YOU as a Tag Team partner!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,11,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),actor(2),1)
   OutlineS("The feeling's more than mutual, "+charName$(pChar(actor(2)))+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Do you think i enjoy having to carry YOUR sorry ass?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,6,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Just shut up and stay over there! I don't need any",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("help from YOU to win this match. Leave it all to me...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(3),actor(2),-1)
   OutlineS("Hahaha, you guys are like a married couple! But don't",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("worry - we're gonna 'break you up' right now...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,8,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
 EndIf
 ;********************************* 32. GUEST SPEAKER ***********************************
 If matchPromo=32
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),3,0)
   OutlineS("Hi kids, i'm "+pName$(speaker)+" - the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("World Champion of "+fedName$(charFed(pChar(2)))+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),1,0)
   OutlineS("I'm sure you've studied my matches on TV - but",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("now you get to study me right here in person!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),4,0)
   OutlineS("I came all the way down here to wrestle with you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("guys and teach you a few tricks of the trade...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),1,0)
   OutlineS("Don't worry - i won't go too hard on you!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Just give me your best and let's see what happens...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
 EndIf
 ;********************************* 33. CONTENDERSHIP MATCH ***********************************
 If matchPromo=33
  If game=1 And pChar(actor(3))<>fedChampWorld(fed) Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(3),1,-1)
   OutlineS("No, you're not seeing things - you ARE in the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("presence of your World Champion, '"+pName$(speaker)+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,11,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(3),2,-1)
   OutlineS("I've done it all in this business - and, to be",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("perfectly honest, it's getting a little boring...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,5,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(3),1,1)
   OutlineS("I'm sick and tired of single-handedly destroying",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("every jackass they send my way! I need a challenge...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(3),2,-1)
   OutlineS("So tonight i'm gonna find myself a new contender...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("The winner of this match will face ME next week!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(0,7,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
 EndIf 
 ;********************************* 34. PLAY BY THE RULES ***********************************
 If matchPromo=34
  If game=1 And matchRules=0 Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Let me tell you something, "+pName$(1)+"...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("You're not a 'wrestler' - you're an ANIMAL!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("You can only win matches when you're running around",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("with weapons and crashing through the furniture!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Yeah, when i step into the ring it becomes a war",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("zone! I guess that's too much for you to handle...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Well tonight's match is too much for YOU to handle!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("You haven't got the skill to play by these rules...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;********************************* 35. HARDCORE HEAVEN  ***********************************
 If matchPromo=35
  If game=1 And matchRules>0 Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Hey, "+pName$(1)+", you're no fighter!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("The 'rules' in this place are keeping you alive!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("You only ever win when the referee is looking",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("after you! You're like a little spoilt kid...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Well NOTHING can save you tonight! We're gonna",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("fight 'no-holds-barred' like REAL men!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Suits me fine! When it comes to wrestling, there's",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("not a stipulation around that can hold me down...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf 
 ;********************************* 36. HELL IN A CELL ***********************************
 If matchPromo=36
  If game=1 And arenaCage=0 Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("Hey, "+pName$(1)+", everybody knows that",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("you're a coward! That's why i asked for this cage...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("There'll be no running away tonight! It's just",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("me and you until i'm done beating your ass...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("I'm the coward?! You're the one that needs tons",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("of STEEL to help him get the job done tonight!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,8,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("SHUT UP! The fact that i get to crush your face",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("against these walls is nothing but a 'bonus'...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf 
 ;********************************* 37. INSULT TALENT ***********************************
 If matchPromo=37
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Hey, "+pName$(1)+", it must be a tremendous",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("honour to find yourself in the same ring as ME?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("After all, i'm a LEGEND - whereas you're just",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("a retarded loser that makes up the numbers!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("The only reason you got offered a job here was",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("because "+charName$(fedBooker(fed))+" felt sorry for you!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,8,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),0)
   OutlineS("But now's your chance. I'm sure you're nervous,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("so take a deep breath... and give it your best.",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,11,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf 
 ;********************************* 38. INSULT MOVES ***********************************
 If matchPromo=38
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Haha! Look out everybody - it's "+pName$(1)+";",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("the master of the '"+movName$(charMovX(pChar(1)))+"' move!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,8,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("Do you seriously think that a pathetic move",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("like that worries an experienced pro like ME?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("You should be worried - because when i hit the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(movName$(charMovX(pChar(1)))+" it's game over for you!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Yeah, i'm real scared! I'll show you a REAL move...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("When i hit the "+movName$(charMovX(pChar(speaker)))+", you'll be DEAD!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf 
 ;***************************** 39. ONLY JUST WON **************************
 If matchPromo=39
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("You're a lucky son of a bitch, "+pName$(actor(1))+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("You only just scraped a victory from our match...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),-1)
   OutlineS("When a match goes down to the wire like that,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("everybody knows it could've gone either way...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,6,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("However, we both know that the LESSER man won!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("You could NEVER repeat that performance, kid...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("You wanna rematch? You've got it right here tonight!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("This time i won't leave you ANY room for excuses...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 40. NEW MANAGER **************************
 If matchPromo=40
  If game=1 And charManager(pChar(1))=0 Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,-1)
   OutlineS("I'm pleased to announce that i will now be wrestling",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("under the watchful eye of "+charName$(charManager(pChar(1)))+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
   If game=1 Then BecomeFriends(pChar(1),charManager(pChar(1))) : pHeel(1)=charHeel(charManager(pChar(1)))
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,-1)
   OutlineS("My rookie days are over! It's time to get serious,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("and i can't imagine a better person to guide me...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,6,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,-1)
   OutlineS("The best wrestler in this company just got BETTER!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("With "+charName$(charManager(pChar(1)))+" by my side, i can't lose...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Haha! Everybody knows that a 'manager' is the last",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("resort of a FAILING wrestler! This should be easy...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
 EndIf
 ;********************************* 41. INTER CONTENDERSHIP ***********************************
 If matchPromo=41
  If game=1 And pChar(actor(3))<>fedChampInter(fed) Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(3),1,-1)
   OutlineS("No, you're not seeing things - you ARE in the",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("presence of your Inter Champion, '"+pName$(speaker)+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,11,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(3),2,1)
   OutlineS("Competition in this division is hard to find,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("so i'm taking it into my own hands tonight!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,6,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(3),1,-1)
   OutlineS("You guys have got a lot to learn, but i do see",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("a shred of potential in the matches i've seen...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,10,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(3),2,-1)
   OutlineS("That's why i'm gonna give an Inter title shot to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("whoever wins this match! May the best man win...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(0,7,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
 EndIf 
 ;***************************** 42. GOOD RIDDENCE **************************
 If matchPromo=42
  If game=1 And charContract(pChar(1))>1 Then promoLogic=0
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),0,1)
   OutlineS("The few people in this arena that can actually read",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("newspapers will know that i may be leaving soon...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(0,11,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,1)
   OutlineS("My contract with "+fedName$(fed)+" is almost up,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("so "+charName$(fedBooker(fed))+" and i have things to discuss...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(2)=0 Then Pop(0,6,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,1) : pHeel(speaker)=1
   OutlineS("As the only decent thing on the show, he will of",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("course beg me to stay - but i couldn't care less!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<700 And promoReact(3)=0 Then Pop(0,3,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,1)
   OutlineS("If things don't work out, SCREW YOU! I'll just",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("take my talent elsewhere and entertain a new crowd...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(4)=0 Then Pop(0,9,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),2,1)
   OutlineS("But until that times comes, i guess i'll have to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("take my frustration out on this poor son of a bitch!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(5)=0 Then Pop(0,7,1) : promoReact(5)=1 : PromoCharm(4)
  EndIf
 EndIf
 ;********************************* 43. FRIEND THEFT AUTO ***********************************
 If matchPromo=43
  If game=1 And charFriend(pChar(1))=0 Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Who the hell do you think you are, trying to",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("muscle in on MY relationships, "+pName$(actor(1))+"?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,6,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS(charName$(charFriend(pChar(1)))+" was my friend long before",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("YOU came into the picture, you ignorant asshole!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   g=GetGender(charFriend(pChar(1)))
   OutlineS("I don't know what "+Lower$(He$(g))+" sees in you anyway! Just Last",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("week we were laughing at low pathetic you are...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,8,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS(charName$(charFriend(pChar(1)))+" got with the winning team!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I suggest you GET over it, before we PUSH you over it!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(0,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;********************************* 44. THREE'S A CROWD ***********************************
 If matchPromo=44
  If game=1 And charFriend(pChar(1))=0 Then promoLogic=0
  g=GetGender(charFriend(pChar(1)))
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS(pName$(actor(1))+", what the hell are you doing",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("running around with that jerk, '"+charName$(charFriend(pChar(1)))+"'?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,6,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I thought i was your best friend?! Can't you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("see that "+Lower$(He$(g))+"'s taking advantage of you?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,9,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("For God's sake, "+pName$(actor(2))+" - take it easy!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("You can't stop me from working with other people...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,8,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("Wanna bet?! Let's see how many 'friends' you've got",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("after i CRIPPLE you, you treacherous son of a bitch!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(0,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;********************************* 45. PAPER CHAMPION ***********************************
 If matchPromo=45
  If game=1 And TitleHolder(pChar(actor(2)))=0 Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Last week, i marched into the ring and became",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("a "+fedName$(fed)+" champion!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("But apparently that's not enough for you people?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("All week people have been saying i was 'lucky'?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Being a champion is about consistency, "+pName$(actor(2))+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("One lucky victory doesn't mean ANYTHING at this level...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("FINE! Have it your way! I'll tear through EVERYONE",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("as many times as it takes to get the respect i deserve!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;********************************* 46. TITLE STEALER ***********************************
 If matchPromo=46
  If game=1 And TitleHolder(pChar(1))=0 Then promoLogic=0
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(2),actor(1),1)
   OutlineS("OK, "+pName$(actor(1))+", that's enough! Give",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("the championship back to me right now!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),-1)
   OutlineS("Yes, you stole a victory and had your 15 minutes",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("of fame - but that's where it has to end...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("You can't seriously expect to carry this company",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("through the months ahead?! That's MY job, kid!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<700 And promoReact(3)=0 Then Pop(speaker,6,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("It WAS your job, "+pName$(actor(2))+", but you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("dropped the ball! There's a NEW king in town...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(4)=0 Then Pop(speaker,2,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("FINE! If you won't step down from the throne then",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("i'll just have to DRAG your sorry ass from it!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<170 And promoReact(5)=0 Then Pop(speaker,7,1) : promoReact(5)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;********************************* 47. SHOOT ON COMPANY ***********************************
 If matchPromo=47
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),0,1)
   OutlineS("I'm meant to be out here cutting some sort of 'promo'...",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("but SCREW THAT!!! I've got something to say!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1 : PromoCharm(2)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,1) : pHeel(speaker)=1
   OutlineS(fedName$(fed)+" is a sack of shit!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("They treat me and the other wrestlers like animals...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(2)=0 Then Pop(0,3,1) : promoReact(2)=1 : PromoCharm(2)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,1)
   OutlineS(charName$(fedBooker(fed))+" is probably backstage right now,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("pissing his pants because i'm 'breaking keyfabe'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<700 And promoReact(3)=0 Then Pop(speaker,8,1) : promoReact(3)=1 : PromoCharm(2)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,1)
   OutlineS("The truth is those assholes don't want us to think for",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("ourselves! And they don't want the fans to either...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(4)=0 Then Pop(speaker,5,1) : promoReact(4)=1 : PromoCharm(2)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),0,1)
   OutlineS("I'll probably get sacked for this, but i don't care!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Screw "+charName$(fedBooker(fed))+" and screw "+fedName$(fed)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<170 And promoReact(5)=0 Then Pop(0,7,1) : promoReact(5)=1 : PromoCharm(2)
   If game=1 Then BecomeRealEnemies(pChar(1),fedBooker(fed))
  EndIf
 EndIf
 ;********************************* 48. SHOOT ON ENEMY ***********************************
 If matchPromo=48
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),actor(2),0)
   OutlineS("I know i'm meant to be hating "+pName$(actor(2))+" right",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("now, but screw that! He's not who i REALLY hate...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1 : PromoCharm(2)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,1)
   OutlineS("If you wanna talk about a REAL asshole, let's talk",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("about '"+charName$(charRealEnemy(pChar(1)))+"' from "+fedName$(charFed(charRealEnemy(pChar(1))))+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(2)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,1)
   OutlineS("Where does that prick get his balls, disrespecting me",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("and "+fedName$(fed)+" at every opportunity?! ",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<700 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(2)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,1)
   OutlineS("If you wanna talk shit, "+charName$(charRealEnemy(pChar(1)))+", you come into",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("THIS ring and tell me to my face - you little bitch!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(4)=0 Then Pop(speaker,8,1) : promoReact(4)=1 : PromoCharm(2)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),0,1)
   OutlineS("Me and every fan in this arena would tear your frickin'",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("head off!!! Any time, any place - we're ready for you!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<170 And promoReact(5)=0 Then Pop(0,7,1) : promoReact(5)=1 : PromoCharm(2)
  EndIf
 EndIf
 ;********************************* 49. SHOOT FOR FRIEND ***********************************
 If matchPromo=49
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),actor(2),0)
   OutlineS("I'm sorry, "+pName$(actor(2))+", but i need to deviate",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("from the script for a couple of minutes...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1 : PromoCharm(2)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,1)
   OutlineS("We're meant to be one big 'happy family' over here at",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(fedName$(fed)+" - but that's BULLSHIT!!!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(2)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,1)
   OutlineS("I won't be 'happy' until i see my good friend,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(charName$(charRealFriend(pChar(1)))+", working for this company!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<700 And promoReact(3)=0 Then Pop(speaker,7,1) : promoReact(3)=1 : PromoCharm(2)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,1)
   OutlineS("Everybody knows he'd be an excellent addition to the roster,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("but "+charName$(fedBooker(fed))+" is too damn ignorant to sign him!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(4)=0 Then Pop(speaker,11,1) : promoReact(4)=1 : PromoCharm(2)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),0,1)
   OutlineS("We make a great team, but i guess that's not gonna happen!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Maybe i'll just follow him to "+fedName$(charFed(charRealFriend(pChar(1))))+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<170 And promoReact(5)=0 Then Pop(0,5,1) : promoReact(5)=1 : PromoCharm(2)
   If game=1 Then BecomeRealEnemies(pChar(1),fedBooker(fed))
  EndIf
 EndIf
 ;********************************* 50. BOOKING INITIATION ***********************************
 If matchPromo=50
  If promoTim>2775 And promoTim<3025
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Excuse me, but who the hell are you?! Get out of",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("the ring before i tell security to kick you out!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<2900 And promoReact(1)=0 Then Pop(speaker,8,1) : promoReact(1)=1 : PromoCharm(2)
  EndIf
  If promoTim>2500 And promoTim<2750
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Whoa, whoa! That's how you welcome the NEW booker",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("of "+fedName$(fed)+"?! I'm insulted...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<2625 And promoReact(2)=0 Then Pop(0,7,1) : promoReact(2)=1 : PromoCharm(2)
  EndIf
  If promoTim>2225 And promoTim<2475
   PassTheMic(actor(2),actor(1),1)
   OutlineS("What did you say?! New booker? I don't think so!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("The TV network said i'm doing an excellent job...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<2350 And promoReact(3)=0 Then Pop(speaker,9,1) : promoReact(3)=1 : PromoCharm(2)
  EndIf
  If promoTim>1950 And promoTim<2200
   PassTheMic(actor(1),actor(2),0)
   OutlineS("Yeah? Well that's not what they told me! I've been",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("flown out here especially to clean up your mess...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<2075 And promoReact(4)=0 Then Pop(speaker,11,1) : promoReact(4)=1 : PromoCharm(2)
  EndIf
  If promoTim>1675 And promoTim<1925
   PassTheMic(actor(1),actor(2),0)
   OutlineS("In fact, tonight is my first night in charge - so",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("i'd appreciate it if you could leave MY ring!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1800 And promoReact(5)=0 Then Pop(speaker,2,1) : promoReact(5)=1 : PromoCharm(2)
  EndIf
  If promoTim>1400 And promoTim<1650
   PassTheMic(actor(2),actor(1),1)
   OutlineS("FINE! But don't go thinking this is your 'dream' job.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I'm gonna make it your worst nightmare come true!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1525 And promoReact(6)=0 Then Pop(speaker,9,1) : promoReact(6)=1 : PromoCharm(2)
  EndIf
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(2),actor(1),1)
   OutlineS("The TV network can throw around all the paperwork they",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("want - but i'll be damned if you're inheriting MY work!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1300 And promoReact(7)=0 Then Pop(speaker,6,1) : promoReact(7)=1 : PromoCharm(2)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("If i'm leaving then i'm taking everything that i built!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("The music, the lights, the video screens... EVERYTHING!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(8)=0 Then Pop(0,3,1) : promoReact(8)=1 : PromoCharm(2)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("If you're gonna take over MY job, then you're gonna go",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("through MY struggle! You're starting from scratch...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<600 And promoReact(9)=0 Then Pop(speaker,9,1) : promoReact(9)=1 : PromoCharm(2)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),0)
   OutlineS("Do what you want! It'd be honour to make this show my",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("own. In fact, i'll make it bigger and better than EVER!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(10)=0 Then Pop(0,7,1) : promoReact(10)=1 : PromoCharm(2)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Now if this tantrum is over, can you please crawl",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("backstage and let me get on with MY show?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<170 And promoReact(0)=0 Then Pop(0,11,1) : promoReact(0)=1 : PromoCharm(2)
   BecomeEnemies(pChar(1),fedBooker(fed))
   BecomeRealEnemies(pChar(1),fedBooker(fed))
  EndIf
 EndIf
 ;********************************* 51. SACKED BY NETWORK ***********************************
 If matchPromo=51
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(2),actor(1),1)
   OutlineS("What did i tell you, "+pName$(actor(1))+"?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I said i'd FIRE your ass if you let me down...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(0,3,1) : promoReact(1)=1 : PromoCharm(2)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Obviously that wasn't a big enough threat - because",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("you went ahead and ignored my advice anyway!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(2)=0 Then Pop(speaker,8,1) : promoReact(2)=1 : PromoCharm(2)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Well, unfortunately for you, it WASN'T a threat!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("YOU'RE FIRED!!! Get out of this ring and go home...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<700 And promoReact(3)=0 Then Pop(speaker,9,1) : promoReact(3)=1 : PromoCharm(2)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("This show is OVER! I want this whole place torn down",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("by the end of the day! You blew it, "+pName$(actor(1))+"...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(4)=0 Then Pop(0,3,1) : promoReact(4)=1 : PromoCharm(2)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("FINE! But how about one last match before i leave?",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("These fans would love to see me KICK YOUR ASS!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<170 And promoReact(5)=0 Then Pop(0,7,1) : promoReact(5)=1 : PromoCharm(2)
  EndIf
 EndIf
 ;********************************* 52. CONGRATULATED BY NETWORK ***********************************
 If matchPromo=52
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(2),actor(1),0)
   OutlineS("Well, i've got to hand it to you, "+pName$(actor(1))+".",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("You made "+fedName$(fed)+" a real success!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(0,7,1) : promoReact(1)=1 : PromoCharm(2)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),0)
   OutlineS("We've got our highest ratings ever - and it's all",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("thanks to the great work we've done here!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(2)=0 Then Pop(speaker,10,1) : promoReact(2)=1 : PromoCharm(2)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Thanks... but where does the 'we' come into all this?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I think you'll find it's down to ME and the FANS!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<700 And promoReact(3)=0 Then Pop(speaker,8,1) : promoReact(3)=1 : PromoCharm(2)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("We've made "+fedName$(fed)+" a success",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("DESPITE your meddling - not BECAUSE of it!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(4)=0 Then Pop(0,11,1) : promoReact(4)=1 : PromoCharm(2)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),0)
   OutlineS("But no hard feelings, right? In fact, come over here",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("and i'll give you a 'hug'... wrestling style!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<170 And promoReact(5)=0 Then Pop(0,7,1) : promoReact(5)=1 : PromoCharm(2)
  EndIf
 EndIf
 ;***************************** 53. INTER-PROMOTIONAL: TEAM MATCH **************************
 If matchPromo=53
  teamer=(no_wrestlers/2)+1
  If game=1 And gamSchedule(GetDate())<5 Then promoLogic=0
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(3),0,0)
   OutlineS("Ladies and gentlemen, welcome to this special contest",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("between "+fedName$(charFed(pChar(1)))+" & "+fedName$(charFed(pChar(teamer)))+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(0,7,1) : promoReact(1)=1 : PromoCharm(3)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(3),1,0)
   OutlineS("Let me first introduce "+fedName$(charFed(pChar(1)))+"'s",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("contestants... "+pName$(1)+"'s team!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(2)=0 Then Pop(1,2,1) : promoReact(2)=1 : PromoCharm(3)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(3),teamer,0)
   OutlineS("And representing "+fedName$(charFed(pChar(teamer)))+",",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("please welcome... "+pName$(teamer)+"'s team!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(3)=0 Then Pop(teamer,2,1) : promoReact(3)=1 : PromoCharm(3)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(3),0,0)
   OutlineS("Last but not least; my name is "+pName$(speaker),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("and i will be the special guest referee for tonight...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(4)=0 Then Pop(0,6,1) : promoReact(4)=1 : PromoCharm(3)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(3),1,1)
   OutlineS("OK, let's get this thing underway! I know emotions are",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("running high tonight, but please make it a clean contest...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(5)=0 Then Pop(0,7,1) : promoReact(5)=1 : PromoCharm(3)
  EndIf
 EndIf
 ;********************************* 54. BURY THE HATCHET ***********************************
 If matchPromo=54
  If game=1 And charEnemy(pChar(1))<>pChar(actor(2)) Then promoLogic=0
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Hey, "+pName$(actor(2))+", we've taken each other",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to hell and back in recent times - but listen...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),actor(2),0)
   OutlineS("I'm impressed by the fight you've been putting up.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("There aren't many that can survive against ME!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(2)=0 Then Pop(speaker,10,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),0)
   OutlineS("I'm glad to hear you say that! We've been tearing",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("each other up and it's gotten us nowhere...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<600 And promoReact(3)=0 Then Pop(speaker,6,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),0)
   OutlineS("We've proved to the whole world that we're BOTH",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("fantastic wrestlers! There's nothing between us...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(4)=0 Then Pop(0,2,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),0)
   OutlineS("Yeah, we're both great athletes - so let's focus on",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("that right now, and give these fans one last contest!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(0,7,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
  If game=1 And promoTim<25 Then BecomeFriends(pChar(actor(1)),pChar(actor(2)))
 EndIf
 ;***************************** 55. THE WEAKEST LINK **************************
 If matchPromo=55
  ;If game=1 And charFriend(pChar(1))<>pChar(actor(2)) Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(2),actor(1),1) : PushTurn(actor(2),actor(1))
   OutlineS("For the love of God, "+pName$(actor(1))+", i'm",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("sick of having to put up with YOUR incompetence!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<950 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("We're meant to be equals, but everybody knows that",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("i'm CARRYING your dead ass! You're a loser...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("We're a TEAM! If i take a fall it's because YOU",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("fail to back me up! Take some responsibility...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("From now on, you're nothing to do with me!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I'm going it ALONE - and you're my first victim...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 56. INVASION! **************************
 If matchPromo=56
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Get back into your office, "+charName$(gamChar)+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("You don't wanna see what we're gonna do!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(3),actor(1),1)
   OutlineS(fedName$(fed)+" is FINISHED!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("We're gonna tear this whole show apart...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
  EndIf
 EndIf
 ;***************************** 57. WORLD TITLE CAMPAIGN **************************
 If matchPromo=57
  If game=1 And (pChar(1)=fedChampWorld(fed) Or fedChampWorld(fed)=0) Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,1)
   OutlineS("This match is a waste of time! Everybody knows",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("there's only one opponent left for me...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(actor(1),5,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,1)
   If charHeel(fedChampWorld(fed))=0 Then pHeel(speaker)=1
   If charHeel(fedChampWorld(fed))=1 Then pHeel(speaker)=0
   OutlineS(charName$(fedChampWorld(fed))+", i know you're sat backstage",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("clinging to that World title that belongs to ME!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,1)
   OutlineS("I'm coming for you, bitch! There's only so long",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("you can hide from me! It's only a matter of time...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),0,1)
   OutlineS("In the meantime, let me give you - and the whole world -",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("a preview of the BEATING that's coming your way!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),fedChampWorld(fed))
  EndIf
 EndIf
 ;***************************** 58. INTER TITLE CAMPAIGN **************************
 If matchPromo=58
  If game=1 And (pChar(1)=fedChampInter(fed) Or fedChampInter(fed)=0) Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,1)
   OutlineS("What the hell am i doing in this pointless match?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Everybody knows i should be fighting for a title...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(actor(1),5,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,1)
   If charHeel(fedChampInter(fed))=0 Then pHeel(speaker)=1
   If charHeel(fedChampInter(fed))=1 Then pHeel(speaker)=0
   OutlineS("When is "+charName$(fedChampInter(fed))+" gonna grow a set of",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("balls and give ME a shot at that Inter title?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,1)
   OutlineS("I know you're backstage listening to me right now,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("you pussy! One day i'm gonna FORCE you into this ring!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),0,1)
   OutlineS("Until then, i guess i'll destroy every other bitch",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("they send my way! I'm sharpening my claws for you...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),fedChampInter(fed))
  EndIf
 EndIf
 ;***************************** 59. TAG TITLE CAMPAIGN **************************
 If matchPromo=59
  If game=1 And (fedChampTag1(fed)=0 Or fedChampTag2(fed)=0) Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Hey, "+pName$(2)+", what the hell is this?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Shouldn't we be fighting for the Tag titles?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,5,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   If charHeel(fedChampTag1(fed))=0 Then pHeel(actor(1))=1 : pHeel(actor(2))=1
   If charHeel(fedChampTag1(fed))=1 Then pHeel(actor(1))=0 : pHeel(actor(2))=0
   OutlineS("Yeah, but "+charName$(fedChampTag1(fed))+" and "+charName$(fedChampTag2(fed)),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("are too CHICKEN to step in the ring with us!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),0,1)
   OutlineS("They go crying to "+charName$(fedBooker(fed))+" and BEG",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to be spared a beating from legends like us!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,8,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),0,1)
   OutlineS("Haha! Well you bitches can't hide forever! Keep",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("a close eye on this match - because you're next...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<170 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(1),fedChampTag1(fed))
   If game=1 Then BecomeEnemies(pChar(2),fedChampTag2(fed))
  EndIf
 EndIf
 ;********************************* 60. LEGEND KILLER ***********************************
 If matchPromo=60
  If game=1 And charAge(pChar(1))>pChar(actor(2)) Then promoLogic=0
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),actor(2),1) : PushTurn(actor(1),actor(2))
   OutlineS("Hey, "+pName$(actor(2))+", what are you doing in",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("this ring?! Shouldn't you be retired by now?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Maybe i should be grateful for this match. Afterall,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("there's a lot to gain by crushing an old timer!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),actor(2),0)
   OutlineS("Haha! I could go down in history as the guy that",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("destroyed the legendary '"+pName$(actor(2))+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<700 And promoReact(3)=0 Then Pop(speaker,5,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("You youngsters are all the same! Over the years,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("i've seen hundreds of wannabe's come and go...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(4)=0 Then Pop(speaker,6,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("You think you're the hottest thing around? Maybe",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("this 'broken down veteran' will teach you a lesson!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(5)=0 Then Pop(speaker,7,1) : promoReact(5)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;********************************* 61. CAREER KILLER ***********************************
 If matchPromo=61
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Hey, "+pName$(actor(2))+", you've got some set",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("of balls stepping into the same ring as ME!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),actor(2),1)
   OutlineS("I've got a nasty habit of breaking bones and",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("tearing flesh! I hope you understand that...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(2)=0 Then Pop(speaker,9,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Just look at my record. I've sent more people",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to the ER than any other wrestler in history!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<700 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("I'm not scared of you! Yeah, you're brutal - but",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("that just hides your complete lack of TALENT!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(4)=0 Then Pop(speaker,8,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1) : PushTurn(actor(1),actor(2))
   OutlineS("You dare talk back to me?! I'll tear you up so bad",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("that you'll never WALK again - let alone wrestle!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(5)=0 Then Pop(speaker,7,1) : promoReact(5)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;********************************* 62. TOGETHER AGAIN ***********************************
 If matchPromo=62
  If game=1 And matchTeams=<0 Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,-1)
   OutlineS("No, you're not seeing things - "+pName$(actor(2)),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("and i are working together once again!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),0,-1) : pHeel(actor(2))=pHeel(actor(1))
   OutlineS("That's right! When me and "+pName$(actor(1))+" went",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("our separate ways, it caused nothing but trouble...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,5,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),0,1)
   OutlineS("Some wrestlers got a little too comfortable, and",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("started to step out of line - but not anymore!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Yeah, we're back to rule this show once again!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Let's remind everybody what they've been missing...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeTeam(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;********************************* 63. GUEST PARTNER ***********************************
 If matchPromo=63
  If game=1 And matchTeams=<0 Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),actor(3),-1)
   OutlineS("Your night just got even worse, "+pName$(actor(3))+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Not only have you got to face ME tonight...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(1)=0 Then Pop(speaker,9,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(3),-1) : pHeel(actor(2))=pHeel(actor(1))
   OutlineS("You've also got to deal with '"+pName$(speaker)+"'!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Me and "+pName$(actor(1))+" are a team tonight!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(3),actor(2),1)
   OutlineS("So what? Am i supposed to be scared?! I'm happy",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("to crush TWO losers for the price of ONE!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(3),1)
   OutlineS("Laugh it up, "+pName$(actor(3))+"! Deep down, you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("know that we're gonna tear you up right now...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeFriends(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;********************************* 64. NEW RECRUIT ***********************************
 If matchPromo=64
  If game=1 And matchTeams=<0 Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,-1) : pHeel(actor(2))=pHeel(actor(1))
   OutlineS("I'm pleased to announce that my crew has gained",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("a fantastic new recruit: '"+pName$(actor(2))+"'!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("We just keep getting bigger and better - and",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(pName$(actor(2))+" is the perfect example!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),0,-1)
   OutlineS("I've always wanted to be part of a family - and",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("now i belong to the greatest of them all!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),-1)
   OutlineS(pName$(actor(1))+", i won't let you down. Together",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("this crew will rule "+fedName$(fed)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeTeam(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 65. RETURN TO FED **************************
 If matchPromo=65
  If game=1 And charOldVacant(pChar(1))=0 And charOldInjured(pChar(1))=0 Then promoLogic=0
  If promoTim>1400 And promoTim<1650
   PassTheMic(actor(1),0,-1)
   OutlineS("Finally, "+pName$(speaker)+" has returned to active",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("competition here at "+fedName$(fed)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1525 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),0,-1)
   OutlineS("I turn my back for 5 minutes and suddenly",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS(charName$(fedChampWorld(fed))+" is the World champion?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1300 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,-1)
   OutlineS("Then you've got "+charName$(fedChampInter(fed))+" strutting around",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("with the Inter title, like he's the next big thing?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(3)=0 Then Pop(speaker,6,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),0,-1)
   OutlineS("And as for "+charName$(fedChampTag1(fed))+" and "+charName$(fedChampTag2(fed)),x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("as Tag champs? I didn't even know they were friends!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<600 And promoReact(4)=0 Then Pop(speaker,8,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),0,-1)
   OutlineS("Yep, things have certainly changed while i've",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("been away - but now i'm back and better than ever!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(5)=0 Then Pop(speaker,2,1) : promoReact(5)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),0,1)
   OutlineS("I don't care who the champions are, or what they've",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("done. I'M the only person to worry about now!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(6)=0 Then Pop(speaker,7,1) : promoReact(6)=1 : PromoCharm(4)
  EndIf
 EndIf
 ;***************************** 66. CHALLENGE NEEDED **************************
 If matchPromo=66
  If promoTim>1400 And promoTim<1650
   PassTheMic(actor(1),0,1)
   OutlineS("I'm sick and tired of being the most unstoppable",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("wrestler in "+fedName$(fed)+"!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1525 And promoReact(1)=0 Then Pop(speaker,5,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),0,1)
   OutlineS("There's only so many times you can crush these",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("pathetic opponents before it gets boring!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1300 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),0,1) : PushTurn(actor(1),actor(2))
   OutlineS("I need a challenge - and tonight, i'm gonna get",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("what i want! Somebody come out here and test me...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(3)=0 Then Pop(speaker,11,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Hey, why are you looking back to the locker room?!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("The challenge you're looking for is right HERE!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<600 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("YOU?! You're exactly what i'm talking about, you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("useless loser! I could crush you in a minute...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(5)=0 Then Pop(speaker,2,1) : promoReact(5)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("You want a challenge?! When i'm through with you",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("tonight, you'll wish you never opened your mouth!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(6)=0 Then Pop(speaker,7,1) : promoReact(6)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 67. ONLY COS I WAS INJURED **************************
 If matchPromo=67
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Hey, "+pName$(actor(2))+", you've been strutting",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("around like some sort of bigshot since you beat me!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,11,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),actor(2),1)
   OutlineS("The truth is you're not better than me - and never",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("will be! You only won because i was out of shape...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("There's no honour in defeating a guy that's been",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("weakened! You could never beat me on level ground...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,10,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Fine, let's go again! I'll beat you so bad this",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("time that you'll NEVER return to the ring!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 68. RETIREMENT STIPULATION **************************
 If matchPromo=68
  If game=1 And matchChamps<>6 Then promoLogic=0
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),actor(2),-1)
   OutlineS("The stakes couldn't be higher, "+pName$(actor(2))+"!",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("Tonight, one of us is going to RETIRE!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<910 And promoReact(1)=0 Then Pop(speaker,11,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(2),actor(1),1)
   OutlineS("What do you mean 'one of us'?! Everybody knows",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("that i'm safe - it's YOU that should be worried!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<750 And promoReact(2)=0 Then Pop(speaker,2,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("The only reason that "+charName$(fedBooker(fed))+" set up",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("this match is because we're all sick of you!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<435 And promoReact(3)=0 Then Pop(speaker,9,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(1),actor(2),1)
   OutlineS("Oh really? Well, you're going to be disappointed",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("because i'm not going anywhere! YOU ARE...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(4)=0 Then Pop(speaker,7,1) : promoReact(4)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 69. HAIR STIPULATION **************************
 If matchPromo=69
  If game=1 And (matchChamps<>5 Or charHairStyle(pChar(1),1)=0 Or charHairStyle(pChar(actor(2)),1)=0) 
   promoLogic=0
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),actor(2),1)
   OutlineS("I don't just wanna beat you tonight, "+pName$(actor(2))+".",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("I wanna tear every single HAIR out of your head!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<700 And promoReact(1)=0 Then Pop(speaker,2,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(1),actor(2),1)
   OutlineS("That's exactly what i've arranged for this match.",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("The loser will have to get their head SHAVED!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(2)=0 Then Pop(speaker,11,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Fine by me! Not only do i get to ruin your life",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("in the ring, but i get to ruin your image too!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(3)=0 Then Pop(speaker,7,1) : promoReact(3)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;***************************** 70. WRESTLING WITH SHADOWS **************************
 If matchPromo=70
  If promoTim>1125 And promoTim<1375
   PassTheMic(actor(1),actor(2),1)
   If game=1 And charFriend(pChar(1))<>pChar(actor(2)) And charFriend(pChar(actor(2)))<>pChar(1) Then promoLogic=0
   OutlineS("Hey, "+pName$(actor(2))+", i'm sick of walking",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("around in YOUR shadow! It's getting ridiculous...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<1250 And promoReact(1)=0 Then Pop(speaker,5,1) : promoReact(1)=1 : PromoCharm(4)
  EndIf
  If promoTim>850 And promoTim<1100
   PassTheMic(actor(1),actor(2),1)
   OutlineS("You always come out on top, in everything we do,",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("but nobody ever gives ME the credit i deserve?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<975 And promoReact(2)=0 Then Pop(speaker,8,1) : promoReact(2)=1 : PromoCharm(4)
  EndIf
  If promoTim>575 And promoTim<825
   PassTheMic(actor(1),actor(2),1) : PushTurn(actor(1),actor(2)) 
   OutlineS("Well, not anymore! We're gonna take each other on",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("right now so that i can PROVE i'm better than you!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<700 And promoReact(3)=0 Then Pop(speaker,2,1) : promoReact(3)=1 : PromoCharm(4)
  EndIf
  If promoTim>300 And promoTim<550
   PassTheMic(actor(2),actor(1),1)
   OutlineS("You ungrateful asshole! I've done everything i can",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("for your career - and this is the thanks i get?!",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<425 And promoReact(4)=0 Then Pop(speaker,11,1) : promoReact(4)=1 : PromoCharm(4)
  EndIf
  If promoTim>25 And promoTim<275
   PassTheMic(actor(2),actor(1),1)
   OutlineS("Fine, i'd love to go head-to-head! You obviously",x,(y+s)-(s/2),r1,g1,b1,r2,g2,b2)
   OutlineS("need a reminder of where you stand in this game...",x,(y+s)+(s/2),r1,g1,b1,r2,g2,b2)
   If promoTim<175 And promoReact(5)=0 Then Pop(speaker,7,1) : promoReact(5)=1 : PromoCharm(4)
   If game=1 Then BecomeEnemies(pChar(actor(1)),pChar(actor(2)))
  EndIf
 EndIf
 ;screw up risk!!!
 randy=Rnd(0,pCharm(speaker)*50)
 If randy=0 And pSpeaking(speaker)=1 And matchPromo>0 And matchPromo<>11 And matchPromo<>12 And matchPromo<>16 And (matchPromo<47 Or matchPromo>53) And matchPromo<>56
  matchPromo=-1 : promoTim=280 : promoMesser=speaker
  PlaySound sCough : entScore=entScore/2
 EndIf
End Function

;SWITCH SPEAKERS
Function PassTheMic(cyc,target,expression)
 camFoc=cyc : camType=promoCam
 speaker=cyc : pSpeaking(cyc)=1
 If target>0 Then pFoc(cyc)=target
 For count=1 To no_plays
  If pControl(count)=0 And count<>cyc And pTeam(count)<>pTeam(cyc) Then pFoc(count)=cyc 
 Next
 ;expression
 If expression=-1 Then pExpression(cyc)=pHeel(cyc) Else pExpression(cyc)=expression
 ;subtitle background
 If optSubtitles>0 Then Color 0,0,0 : Rect 0,rY#(480),1050,300,1
End Function

;MAKE ENEMIES
Function BecomeEnemies(char,v)
 charEnemy(char)=v
 charEnemy(v)=char
 If charFriend(char)=v Then charFriend(char)=0
 If charFriend(v)=char Then charFriend(v)=0
 If charManager(char)=v Then charManager(char)=0
 If charManager(v)=char Then charManager(v)=0
End Function

;MAKE FRIENDS
Function BecomeFriends(char,v)
 charFriend(char)=v
 charFriend(v)=char
 If charEnemy(char)=v Then charEnemy(char)=0
 If charEnemy(v)=char Then charEnemy(v)=0
End Function

;FORM A TEAM
Function BecomeTeam(char,v)
 BecomeFriends(char,v)
 charManager(char)=v
 charManager(v)=char
 charHeel(v)=charHeel(char)
End Function

;MAKE *REAL* ENEMIES
Function BecomeRealEnemies(char,v)
 charRealEnemy(char)=v
 charRealEnemy(v)=char
 If charRealFriend(char)=v Then charRealFriend(char)=0
 If charRealFriend(v)=char Then charRealFriend(v)=0
End Function

;MAKE *REAL* FRIENDS
Function BecomeRealFriends(char,v)
 charRealFriend(char)=v
 charRealFriend(v)=char
 If charRealEnemy(char)=v Then charRealEnemy(char)=0
 If charRealEnemy(v)=char Then charRealEnemy(v)=0
End Function

;FACIAL EXPRESSIONS
Function FacialExpressions(cyc)
 ;mouth expressions
 If pSpeaking(cyc)=1
  randy=Rnd(0,2)
  If randy=0 Then pSpeak(cyc)=Rnd(-1,3)
  If pSpeak(cyc)<0 Then pSpeak(cyc)=0
  EntityTexture pLimb(cyc,1),tSpeak(pSpeak(cyc)),0,4
 EndIf
 If pSpeaking(cyc)=0 And pSpeak(cyc)>0 Then pSpeak(cyc)=0 : EntityTexture pLimb(cyc,1),tSpeak(0),0,4
 ;eye expressions
 If pSpeaking(cyc)=0 Then pExpression(cyc)=pHeel(cyc)
 EntityTexture pLimb(cyc,1),tHeel(pExpression(cyc)),0,5 
End Function

;PROMO CHARM EFFECTS
Function PromoCharm(factor)
 If promoLogic=1
  entScore=entScore+(pCharm(speaker)/factor)
 EndIf
End Function

;RISK HEEL/FACE TURNS
Function PushTurn(cyc,v)
 If charHeel(pChar(cyc))=1 And charHeel(pChar(v))=1 Then pHeel(v)=0
 If charHeel(pChar(cyc))=0 And charHeel(pChar(v))=0 Then pHeel(cyc)=1
End Function