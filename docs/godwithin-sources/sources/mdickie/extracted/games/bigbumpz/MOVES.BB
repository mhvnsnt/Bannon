;mmmmmmmmmmmmmmmmmmmmmm MOVE ASSESSMENT mmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmmm
Function GetMove(cyc)
 ;init scoring
 pLanded(cyc)=0 : pMove$(cyc)="Bad Jump!" : pScoreMove(cyc)=0
 pScoreDist(cyc)=0
 ;1. SPLASHES ----------------------------------------------
 If pJump(cyc)=1 
  ;regular splash
  If pXA#(cyc)>70 And pXA#(cyc)<110 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Splash!" : pScoreMove(cyc)=100  
  EndIf
  ;swan dive
  If pXA#(cyc)>190 And pXA#(cyc)<240 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Swan Dive!" : pScoreMove(cyc)=150
  EndIf
  ;shooting star press
  If pXA#(cyc)>-290 And pXA#(cyc)<-250 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Shooting Star Press!" : pScoreMove(cyc)=300  
  EndIf
  ;shooting moonsault
  If pXA#(cyc)>-300 And pXA#(cyc)<-240 And pYA#(cyc)>150 And pYA#(cyc)<210 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Shooting Moonsault!" : pScoreMove(cyc)=350  
  EndIf
  If pXA#(cyc)>-300 And pXA#(cyc)<-240 And pYA#(cyc)>-210 And pYA#(cyc)<-150 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Shooting Moonsault!" : pScoreMove(cyc)=350 
  EndIf
  ;moonsault
  If pXA#(cyc)>-290 And pXA#(cyc)<-250 And pYA#(cyc)>150 And pYA#(cyc)<210 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Moonsault!" : pScoreMove(cyc)=200
  EndIf
  ;celestial splash
  If pXA#(cyc)>70 And pXA#(cyc)<110 And pYA#(cyc)>150 And pYA#(cyc)<210 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Celestial Splash!" : pScoreMove(cyc)=150 
  EndIf
  ;tope
  If pXA#(cyc)>70 And pXA#(cyc)<125 And pYA#(cyc)>-110 And pYA#(cyc)<-50 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Tope!" : pScoreMove(cyc)=150  
  EndIf
  If pXA#(cyc)>70 And pXA#(cyc)<125 And pYA#(cyc)>50 And pYA#(cyc)<110 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Tope!" : pScoreMove(cyc)=150 
  EndIf
  ;dive
  If pXA#(cyc)>130 And pXA#(cyc)<160 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Dive!" : pScoreMove(cyc)=100  
  EndIf
  ;phoenix splash
  If pXA#(cyc)>-300 And pXA#(cyc)<-240 And pYA#(cyc)>330 And pYA#(cyc)<390 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Phoenix Splash!" : pScoreMove(cyc)=400  
  EndIf
  If pXA#(cyc)>-300 And pXA#(cyc)<-240 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Phoenix Splash!" : pScoreMove(cyc)=400  
  EndIf
  ;450 splash
  If pXA#(cyc)>435 And pXA#(cyc)<485 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="450 Splash!" : pScoreMove(cyc)=400  
  EndIf
 EndIf
 ;2. BALL ----------------------------------------------
 If pJump(cyc)=2
  ;frog splash
  If pXA#(cyc)>60 And pXA#(cyc)<120 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Frog Splash!" : pScoreMove(cyc)=100  
  EndIf
  ;bomb
  If pXA#(cyc)>-30 And pXA#(cyc)<30
   pLanded(cyc)=1 : pMove$(cyc)="Bomb!" : pScoreMove(cyc)=100  
  EndIf
  ;450 splash
  If pXA#(cyc)>400 And pXA#(cyc)<470 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="450 Splash!" : pScoreMove(cyc)=300 
  EndIf
  ;super moonsault
  If pXA#(cyc)>-700 And pXA#(cyc)<-600 And pYA#(cyc)>150 And pYA#(cyc)<210 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Super Moonsault!" : pScoreMove(cyc)=400  
  EndIf
  ;phoenix splash
  If pXA#(cyc)>-340 And pXA#(cyc)<-260 And pYA#(cyc)>320 And pYA#(cyc)<400 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Phoenix Splash!" : pScoreMove(cyc)=350  
  EndIf
  If pXA#(cyc)>-340 And pXA#(cyc)<-260 And pYA#(cyc)>-400 And pYA#(cyc)<-320 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Phoenix Splash!" : pScoreMove(cyc)=350  
  EndIf
  ;forward roll
  If pXA#(cyc)>540 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Forward Roll!" : pScoreMove(cyc)=200  
  EndIf
  ;spiral bomb
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>540 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Spiral Bomb!" : pScoreMove(cyc)=300  
  EndIf
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)<-540 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Spiral Bomb!" : pScoreMove(cyc)=300  
  EndIf
  ;cannon ball
  If pXA#(cyc)>540 And pYA#(cyc)>540 Then pLanded(cyc)=1 : pMove$(cyc)="Cannon Ball!" : pScoreMove(cyc)=200 
  If pXA#(cyc)<-540 And pYA#(cyc)>540 Then pLanded(cyc)=1 : pMove$(cyc)="Cannon Ball!" : pScoreMove(cyc)=200 
  If pXA#(cyc)>540 And pYA#(cyc)<-540 Then pLanded(cyc)=1 : pMove$(cyc)="Cannon Ball!" : pScoreMove(cyc)=200 
  If pXA#(cyc)<-540 And pYA#(cyc)<-540 Then pLanded(cyc)=1 : pMove$(cyc)="Cannon Ball!" : pScoreMove(cyc)=200 
 EndIf
 ;3. SWANTON ----------------------------------------------
 If pJump(cyc)=3
  ;swanton bomb
  If pXA#(cyc)>190 And pXA#(cyc)<240 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Swanton Bomb!" : pScoreMove(cyc)=200
  EndIf
  ;autumn bomb
  If pXA#(cyc)>190 And pXA#(cyc)<240 And pYA#(cyc)>150 And pYA#(cyc)<210 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Autumn Bomb!" : pScoreMove(cyc)=200
  EndIf
  ;dropkick
  If pXA#(cyc)>-110 And pXA#(cyc)<-40 And pDir(cyc)=0 And pScoreItem(cyc)>0
   pLanded(cyc)=1 : pMove$(cyc)="Dropkick!" : pScoreMove(cyc)=125
  EndIf
  ;headbutt
  If pXA#(cyc)>90 And pXA#(cyc)<140 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Diving Headbutt!" : pScoreMove(cyc)=125
  EndIf
  ;chokeslammed
  If pXA#(cyc)>-165 And pXA#(cyc)<-115 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Choke Slammed!" : pScoreMove(cyc)=150
  EndIf
 EndIf
 ;4. LEG DROP ----------------------------------------------
 If pJump(cyc)=4
  ;stomp
  If pXA#(cyc)>55 And pXA#(cyc)<105
   pLanded(cyc)=1 : pMove$(cyc)="Stomp!" : pScoreMove(cyc)=100
  EndIf
  ;leg drop
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Leg Drop!" : pScoreMove(cyc)=100
  EndIf
  ;pouncing leg drop
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Pouncing Leg Drop!" : pScoreMove(cyc)=150
  EndIf
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>330 And pYA#(cyc)<390 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Pouncing Leg Drop!" : pScoreMove(cyc)=150
  EndIf
  ;guillotine leg drop
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>-120 And pYA#(cyc)<-60
   pLanded(cyc)=1 : pMove$(cyc)="Guillotine Leg Drop!" : pScoreMove(cyc)=125
  EndIf
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>60 And pYA#(cyc)<120
   pLanded(cyc)=1 : pMove$(cyc)="Guillotine Leg Drop!" : pScoreMove(cyc)=125
  EndIf
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>240 And pYA#(cyc)<300
   pLanded(cyc)=1 : pMove$(cyc)="Guillotine Leg Drop!" : pScoreMove(cyc)=125
  EndIf
  ;hurricane leg drop
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>330 And pYA#(cyc)<390 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Hurricane Leg Drop!" : pScoreMove(cyc)=300
  EndIf
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>-390 And pYA#(cyc)<-330 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Hurricane Leg Drop!" : pScoreMove(cyc)=300
  EndIf
  ;senton bomb
  If pXA#(cyc)>-115 And pXA#(cyc)<-55 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Senton Bomb!" : pScoreMove(cyc)=150
  EndIf
  ;powerbombed
  If pXA#(cyc)>-125 And pXA#(cyc)<-55 And pYA#(cyc)>150 And pYA#(cyc)<210 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Powerbombed!" : pScoreMove(cyc)=150
  EndIf
  ;senton flip
  If pXA#(cyc)>225 And pXA#(cyc)<295 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Senton Flip!" : pScoreMove(cyc)=200
  EndIf
  ;somersault leg drop
  If pXA#(cyc)>320 And pXA#(cyc)<385 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Somersault Leg Drop!" : pScoreMove(cyc)=300
  EndIf
  ;rolling hangover
  If pXA#(cyc)>-400 And pXA#(cyc)<-330 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Rolling Hangover!" : pScoreMove(cyc)=350
  EndIf
  ;cannon ball leg drop
  If pXA#(cyc)>320 And pXA#(cyc)<385 And pYA#(cyc)>330 And pYA#(cyc)<390 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Cannon Ball Leg Drop!" : pScoreMove(cyc)=400
  EndIf
  If pXA#(cyc)>320 And pXA#(cyc)<385 And pYA#(cyc)>-390 And pYA#(cyc)<-330 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Cannon Ball Leg Drop!" : pScoreMove(cyc)=400
  EndIf
 EndIf
 ;5. ELBOW DROP ----------------------------------------------
 If pJump(cyc)=5
  ;elbow drop
  If pXA#(cyc)>-130 And pXA#(cyc)<-80 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Elbow Drop!" : pScoreMove(cyc)=125
  EndIf
  ;back elbow drop
  If pXA#(cyc)>-130 And pXA#(cyc)<-80 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Back Elbow Drop!" : pScoreMove(cyc)=150
  EndIf
  ;driving forearm
  If pXA#(cyc)>100 And pXA#(cyc)<160 And pZA#(cyc)>30 And pZA#(cyc)<90 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Driving Forearm!" : pScoreMove(cyc)=150
  EndIf
  ;side drop
  If pXA#(cyc)>-130 And pXA#(cyc)<-80 And pZA#(cyc)>-100 And pZA#(cyc)<-40 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Side Elbow Drop!" : pScoreMove(cyc)=175
  EndIf
  ;back side drop
  If pXA#(cyc)>-130 And pXA#(cyc)<-80 And pZA#(cyc)>50 And pZA#(cyc)<110 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Pouncing Elbow Drop!" : pScoreMove(cyc)=200
  EndIf
 EndIf
 ;6. DREAM ----------------------------------------------
 If pJump(cyc)=6
  ;head butt
  If pXA#(cyc)>115 And pXA#(cyc)<170 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Dream Spear!" : pScoreMove(cyc)=100
  EndIf
  ;dream spin
  If pXA#(cyc)>115 And pXA#(cyc)<170 And pYA#(cyc)>-390 And pYA#(cyc)<-330 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Dream Coptor!" : pScoreMove(cyc)=300
  EndIf
  If pXA#(cyc)>115 And pXA#(cyc)<170 And pYA#(cyc)>330 And pYA#(cyc)<390 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Dream Coptor!" : pScoreMove(cyc)=300
  EndIf
  ;dreamdriver
  If pXA#(cyc)>160 And pXA#(cyc)<200 And pYA#(cyc)>390 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Dream Driver!" : pScoreMove(cyc)=350
  EndIf
  If pXA#(cyc)>160 And pXA#(cyc)<200 And pYA#(cyc)<-390 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Dream Driver!" : pScoreMove(cyc)=350
  EndIf
  ;fallout spear
  If pXA#(cyc)>115 And pXA#(cyc)<170 And pYA#(cyc)>330 And pYA#(cyc)<390 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Fallout Spear!" : pScoreMove(cyc)=200
  EndIf
  If pXA#(cyc)>115 And pXA#(cyc)<170 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Fallout Spear!" : pScoreMove(cyc)=200
  EndIf
  ;somerault spear
  If pXA#(cyc)>475 And pXA#(cyc)<510 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Somersault Spear!" : pScoreMove(cyc)=300
  EndIf
 EndIf
 ;7. SUMO ----------------------------------------------
 If pJump(cyc)=7
  ;banzai bomb
  If pXA#(cyc)>220 And pXA#(cyc)<290 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Banzai Bomb!" : pScoreMove(cyc)=200
  EndIf
  ;banzai drop
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>150 And pYA#(cyc)<210 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Banzai Drop!" : pScoreMove(cyc)=100
  EndIf
  ;aftershock
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Aftershock!" : pScoreMove(cyc)=100
  EndIf
  ;turning banzai drop
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>150 And pYA#(cyc)<210 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Turning Banzai Drop!" : pScoreMove(cyc)=150
  EndIf
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>-210 And pYA#(cyc)<-150 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Turning Banzai Drop!" : pScoreMove(cyc)=150
  EndIf
  ;turning aftershock
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Turning Aftershock!" : pScoreMove(cyc)=150
  EndIf
  If pXA#(cyc)>-30 And pXA#(cyc)<30 And pYA#(cyc)>330 And pYA#(cyc)<390 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Turning Aftershock!" : pScoreMove(cyc)=150
  EndIf
  ;senton bomb
  If pXA#(cyc)>-100 And pXA#(cyc)<-40 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Senton Bomb!" : pScoreMove(cyc)=150
  EndIf
  ;sleeping giant
  If pXA#(cyc)>-120 And pXA#(cyc)<-60 And pYA#(cyc)>150 And pYA#(cyc)<210 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Sleeping Giant!" : pScoreMove(cyc)=150
  EndIf
 EndIf
 ;8. 5 STAR ----------------------------------------------
 If pJump(cyc)=8
  ;regular splash
  If pXA#(cyc)>70 And pXA#(cyc)<110 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="5 Star Splash!" : pScoreMove(cyc)=100  
  EndIf
  ;shooting star press
  If pXA#(cyc)>-290 And pXA#(cyc)<-250 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Shooting Star Press!" : pScoreMove(cyc)=200  
  EndIf
  ;tope
  If pXA#(cyc)>70 And pXA#(cyc)<125 And pYA#(cyc)>-110 And pYA#(cyc)<-50 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Side Star Splash!" : pScoreMove(cyc)=150  
  EndIf
  If pXA#(cyc)>70 And pXA#(cyc)<125 And pYA#(cyc)>50 And pYA#(cyc)<110 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Side Star Splash!" : pScoreMove(cyc)=150 
  EndIf
  ;turning star splash
  If pXA#(cyc)>70 And pXA#(cyc)<125 And pYA#(cyc)>-210 And pYA#(cyc)<-150 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="U-Turn Splash!" : pScoreMove(cyc)=250  
  EndIf
  If pXA#(cyc)>70 And pXA#(cyc)<125 And pYA#(cyc)>150 And pYA#(cyc)<210 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="U-Turn Splash!" : pScoreMove(cyc)=250 
  EndIf
  ;pouncing splash
  If pXA#(cyc)>60 And pXA#(cyc)<120 And pYA#(cyc)>-40 And pYA#(cyc)<40 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Pouncing Star Splash!" : pScoreMove(cyc)=250  
  EndIf
  If pXA#(cyc)>60 And pXA#(cyc)<120 And pYA#(cyc)>320 And pYA#(cyc)<400 And pDir(cyc)=1
   pLanded(cyc)=1 : pMove$(cyc)="Pouncing Star Splash!" : pScoreMove(cyc)=250  
  EndIf
  ;450 splash
  If pXA#(cyc)>435 And pXA#(cyc)<485 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="450 Splash!" : pScoreMove(cyc)=400  
  EndIf
  ;scorpion kick
  If pXA#(cyc)>195 And pXA#(cyc)<235 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0 And pScoreItem(cyc)>0
   pLanded(cyc)=1 : pMove$(cyc)="Scorpion Kick!" : pScoreMove(cyc)=175  
  EndIf
  ;rolling thunder
  If pXA#(cyc)>240 And pXA#(cyc)<290 And pYA#(cyc)>-30 And pYA#(cyc)<30 And pDir(cyc)=0
   pLanded(cyc)=1 : pMove$(cyc)="Rolling Thunder!" : pScoreMove(cyc)=200  
  EndIf
 EndIf
End Function