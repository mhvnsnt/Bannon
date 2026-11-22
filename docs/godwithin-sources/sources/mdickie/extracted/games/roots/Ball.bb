;//////////////////////////////////////////////////////////////////////////////
;----------------------------- GRASS ROOTS: BALL ------------------------------
;//////////////////////////////////////////////////////////////////////////////

;--------------------------------------------------------------------
;/////////////////////////// LOAD BALL //////////////////////////////
;--------------------------------------------------------------------
Function LoadBall()
 ;model
 ball=LoadAnimMesh("Balls/Ball"+Dig$(matchBall,10)+"/Ball.3ds")
 EntityType ball,3,0
 EntityRadius ball,3
 ;default position
 If matchSubstitute=0
  ballX#=wGoalX# : ballZ#=wGoalZ# : ballY#=wGoalY#
  If matchType=>2 And matchType=<4 Then ballX#=wGoalX#+(GetDiff#(wGoalX#,wPitchX2#)/2)
 EndIf
 PositionEntity ball,ballX#,ballY#,ballZ#
 ScaleEntity ball,0.31,0.31,0.31
 ballSize=3 
 If KeyDown(31) Then PlaySound sImpact(1) : ballSize=2 : ScaleEntity ball,0.2,0.2,0.2 : EntityRadius ball,ballSize
 If KeyDown(38) Then PlaySound sImpact(1) : ballSize=5 : ScaleEntity ball,0.5,0.5,0.5 : EntityRadius ball,ballSize
 ;target
 ballTarget=CreatePivot()
 ;shadow
 ballShadow=LoadSprite("World/Sprites/Shadow.png",12)
 ScaleSprite ballShadow,ballSize+1,ballSize+1
 SpriteViewMode ballShadow,2
 EntityAlpha ballShadow,0.125
 ;pointers
 If optPointers>0
  For team=1 To 2
   ballPointer(team)=LoadSprite("World/Sprites/Pointer.png",12)
   ScaleSprite ballPointer(team),10,10
   SpriteViewMode ballPointer(team),2
   EntityAlpha ballPointer(team),0.8
   If team=1 Then EntityColor ballPointer(team),150,150,250
   If team=2 Then EntityColor ballPointer(team),250,100,100
   HideEntity ballPointer(team)
  Next
 EndIf
 ;reset data
 If matchSubstitute=1 Then ballY#=ballY#+10
 If matchSubstitute=0
  ballOldX#=ballX# : ballOldY#=ballY# : ballOldZ#=ballZ#
  ballXA#=0 : ballYA#=0 : ballZA#=0
  SpinBall(2) : ballA#=Rnd(0,360) : ballCurl#=0
  ballSpeed#=Rnd(2.0,4.0) : ballGravity#=2.0
  ballPossess=0 : ballOldPossess=0
  ballLastPossess=0 : ballChangePossess=0
  ballFollowTim=0 : ballDribbleTim=0 : ballKickTim=0
  ballLost=0 : ballHeld=0 : ballReturn=1
  ballSpot=0 : ballSpotTim=0 : ballTeam=0
 EndIf
 ;unique properties
 ballWeight#=0.1 : optBallPitch=50000
 If FindChild(ball,"Light")>0 Then ballWeight#=0.08 : optBallPitch=55000
 If FindChild(ball,"Flat")>0 Then ballWeight#=0.12 : optBallPitch=40000
 If FindChild(ball,"Egg")>0 Then ballWeight#=0.12 : optBallPitch=45000
End Function

;--------------------------------------------------------------------
;///////////////////////// BALL PHYSICS /////////////////////////////
;--------------------------------------------------------------------
Function BallPhysics()
 ;timers
 ballFollowTim=ballFollowTim-1
 If ballFollowTim<0 Then ballFollowTim=0
 ballDribbleTim=ballDribbleTim-1
 If ballDribbleTim<0 Then ballDribbleTim=0
 ballKickTim=ballKickTim-1
 If ballKickTim<0 Then ballKickTim=0
 ballLobTim=ballLobTim-1
 If ballLobTim<0 Then ballLobTim=0
 ballPenTim=ballPenTim-1
 If ballPenTim<0 Then ballPenTim=0
 ;honour collision detection
 ballGround#=EntityY(ballShadow)+ballSize
 ballX#=EntityX(ball)
 ballY#=EntityY(ball)
 ballZ#=EntityZ(ball)
 ;return lost ball
 If matchState<>99 And (ballPossess=0 Or ballY#>pY#(ballPossess)+15) And ballHeld=0 And ballX#=ballOldX# And ballZ#=ballOldZ# And InsidePitch(ballX#,ballZ#)=0
  ballLost=ballLost+1 
 Else 
  ballLost=0
 EndIf
 If ballLost>750
  ballSpeed#=Rnd(1.0,5.0) : ballGravity#=Rnd(1.0,5.0)
  ballA#=Rnd(0,360) : SpinBall(ballSpeed#*3)
 EndIf
 If ballHeld=0
  ;assist possession
  If ballPossess>0 And ballSpot=0 And DirPressed(ballPossess) And pAnim(ballPossess)=<2 And ballFollowTim=0
   If TurnAssist(ballPossess) Then tA#=pA#(ballPossess) Else tA#=pTA#(ballPossess) 
   If BallRange(ballPossess,10)=0 Or SatisfiedAngle(pA#(ballPossess),tA#,135)=0
    PositionEntity dummy,pX#(ballPossess),pY#(ballPossess)+10,pZ#(ballPossess)
    RotateEntity dummy,0,tA#,0
    MoveEntity dummy,0,0,40
    PointEntity ball,dummy
    ballA#=EntityYaw(ball)
    ballSpeed#=pSpeed#(ballPossess)*2.75
    SpinBall(ballSpeed#*4)
    ballFollowTim=10
   EndIf
  EndIf
  ;bounce on ground
  If (ballY#<ballGround#+0.2 And ballGravity#<-0.5) Or (ballY#<0 And ballKickTim=0)
   If ballGravity#<-1.5
    If ballY#>0 Then CreateSpurt(ballX#,ballGround#,ballZ#,5,5)
    ballSpeed#=ballSpeed#-(ballSpeed#/10)
    If ballSpeed#<1.0 And ballSpot=0 Then ballSpeed#=1.0
   EndIf
   If ballOldY#>0 And ballY#<0 Then CreateSpurt(ballX#,ballY#,ballZ#,10,6) : ProduceSound(ball,sSplash,11025,0)
   ballGravity#=MakePositive#(ballGravity#)
   ProduceSound(ball,sImpact(Rnd(1,6)),optBallPitch,ballGravity#/8)
   ballGravity#=ballGravity#-(ballGravity#/3)
   If FindChild(ball,"Egg")>0 Then ballA#=ballA#+Rnd(-45,45)
  EndIf
  ;bounce off ceiling
  If ballY#>ballGround#+0.2 And ballGravity#=>1.0 And ballY#=ballOldY#
   CreateSpurt(ballX#,ballY#,ballZ#,5,5)
   ProduceSound(ball,sImpact(Rnd(1,6)),optBallPitch,ballSpeed#/8)
   ballSpeed#=ballSpeed#/2 
   ballGravity#=-(ballGravity#/2)
  EndIf
  ;bounce off wall
  If ballSpeed#>0 And ballX#>EntityX(ballTarget)-1.0 And ballX#<EntityX(ballTarget)+1.0 And ballZ#>EntityZ(ballTarget)-1.0 And ballZ#<EntityZ(ballTarget)+1.0
   CreateSpurt(ballX#,ballY#,ballZ#,5,5)
   ProduceSound(ball,sImpact(Rnd(1,6)),optBallPitch,ballSpeed#/8)
   ballSpeed#=ballSpeed#-(ballSpeed#/5)
   ballGravity#=ballGravity#+(ballGravity#/5) 
   ballA#=ballA#+Rnd(135,225)
   If (InsideNet(ballX#,ballZ#)=1 And ballX#<ballOldX#) Or (InsideNet(ballX#,ballZ#)=2 And ballX#>ballOldX#)
    If InsideNet(ballX#,ballZ#)=1 Then PositionEntity dummy,wPitchX1#-25,ballGround#,wGoalZ#
    If InsideNet(ballX#,ballZ#)=2 Then PositionEntity dummy,wPitchX2#+25,ballGround#,wGoalZ#
    PointEntity ball,dummy
    ballA#=CleanAngle#(EntityYaw(ball))
    ballSpeed#=ballSpeed#/2
   EndIf
   If (ballX#>wPitchX1#-10 And ballX#<wPitchX1#+10) Or (ballX#>wPitchX2#-10 And ballX#<wPitchX2#+10)
    If ballZ#>wGoalZ#-100 And ballZ#<wGoalZ#+100 And ballY#<wGoalY#+30 And matchState=0
     ProduceSound(ball,sImpact(Rnd(1,6)),optBallPitch,0) 
     Pop(pTeam(ballLastPossess),Rnd(2,8),1)
     crowdVolTarget#=crowdVolMax#
    EndIf
   EndIf
  EndIf
  ;bounce off humans
  If ballSpeed#>0 And ballPossess=0 And ballKickTim=0
   For v=1 To no_plays
    randy=Rnd(0,2) : range=5
    If v=teamKeeper(pTeam(v)) And pAnim(v)=>62 And pAnim(v)=<67 And pSting(cyc)=1 Then range=10
    If (randy=0 Or v=teamKeeper(pTeam(v))) And ballLastPossess<>v And BallProximity(v,range,1)
     ProduceSound(ball,sImpact(Rnd(1,6)),optBallPitch,ballSpeed#/12)
     ballSpeed#=ballSpeed#/2
     ballA#=ballA#+Rnd(135,225)
    EndIf
   Next
  EndIf
  ;slow down near keepers
  For team=1 To no_teams
   k=teamKeeper(team)
   If k>0 And k<>ballLastPossess And pSting(k)=1 And ((pAnim(k)=>60 And pAnim(k)=<67) Or pAnim(k)=50)
    If BallProximity(teamKeeper(team),30,1) Or LimbProximity(FindChild(p(teamKeeper(team)),"L_Palm"),30) Or LimbProximity(FindChild(p(teamKeeper(team)),"R_Palm"),30)
     If ballSpeed#>1.0 Then ballSpeed#=ballSpeed#-0.05
     If ballGravity#>-1.0 Then ballGravity#=ballGravity#-0.05
    EndIf
   EndIf
  Next
  ;movement
  ballSpeed#=ballSpeed#-0.015
  If ballWeight#>0.10 Then ballSpeed#=ballSpeed#-0.01
  If ballY#=<0 Then ballSpeed#=ballSpeed#-0.015
  If ballSpeed#<0 Then ballSpeed#=0
  If ballSpeed#>0 
   RotateEntity ball,0,ballA#,0
   If ballCurl#>0 Then ballCurl#=ballCurl#-0.01
   If ballCurl#<0 Then ballCurl#=ballCurl#+0.01
   If ballCurl#<>0 Then TurnEntity ball,0,ballCurl#,0 : ballA#=EntityYaw(ball)
   MoveEntity ball,0,0,ballSpeed#
  EndIf
  ;gravity
  If ballY#>ballGround#+0.1 And ballGravity#>-8.0 Then ballGravity#=ballGravity#-ballWeight#
  RotateEntity ball,0,ballA#,0
  MoveEntity ball,0,ballGravity#,0
  ;rolling
  If ballSpeed#<0.1 Then stopper#=0.1 Else stopper#=0.01
  If ballRollX#>0 Then ballRollX#=ballRollX#-stopper#
  If ballRollX#<0 Then ballRollX#=ballRollX#+stopper#
  If ballRollY#>0 Then ballRollY#=ballRollY#-stopper#
  If ballRollY#<0 Then ballRollY#=ballRollY#+stopper#
  If ballRollZ#>0 Then ballRollZ#=ballRollZ#-stopper#
  If ballRollZ#<0 Then ballRollZ#=ballRollZ#+stopper#
  If ballRollX#<-0.1 Or ballRollX#>0.1 Then ballXA#=ballXA#+ballRollX#
  If ballRollY#<-0.1 Or ballRollY#>0.1 Then ballYA#=ballYA#+ballRollY#
  If ballRollZ#<-0.1 Or ballRollZ#>0.1 Then ballZA#=ballZA#+ballRollZ#
  RotateEntity ball,ballXA#,ballYA#,ballZA#
 EndIf
 ;bind to hands
 If ballHeld>0
  limb=FindChild(p(ballHeld),"Ball")
  PositionEntity ball,EntityX(limb,1),EntityY(limb,1),EntityZ(limb,1)
  ballA#=pA#(ballHeld) : ballSpeed#=0.5 : ballGravity#=1.0
  If matchState=0 Then ballHeldTim=ballHeldTim+1
 Else
  ballHeldTim=0
 EndIf
 ;monitor spot kicks
 If matchState<>4 And SpotProximity(ballX#,ballZ#,20) Then ballSpotTim=ballSpotTim+1
 If matchState=4 And SpotProximity(pX#(ballSpot),pZ#(ballSpot),10) And ballHeld=ballSpot Then ballSpotTim=ballSpotTim+1  
 ;target
 ResetEntity ballTarget
 PositionEntity ballTarget,ballX#,ballY#,ballZ#
 RotateEntity ballTarget,0,ballA#,0
 EntityType ballTarget,4,0
 EntityRadius ballTarget,ballSize
 MoveEntity ballTarget,0,0,500
 ;shadow
 ResetEntity ballShadow
 PositionEntity ballShadow,ballX#,ballY#+1,ballZ#
 RotateEntity ballShadow,90,0,0
 EntityType ballShadow,2,0
 EntityRadius ballShadow,2,0.75 
 MoveEntity ballShadow,0,0,500
 ;pointers
 If optPointers>0
  For team=1 To no_teams
   If teamPlayer(team)>0 
    If PlayerVisible(teamPlayer(team))=0 And (ballLost>0 Or optPointers=2)
     ShowEntity ballPointer(team)
     PositionEntity ballPointer(team),ballX#,ballY#-2.8,ballZ#
     PointEntity ballPointer(team),p(teamPlayer(team))
     RotateEntity ballPointer(team),90,EntityYaw(ballPointer(team)),0
    Else
     HideEntity ballPointer(team)
    EndIf 
   EndIf
  Next
 EndIf
 ;hiding
 If KeyDown(87)
  HideEntity ball
  HideEntity ballShadow
  For team=1 To no_teams
   HideEntity ballPointer(team)
  Next
 EndIf
End Function

;SPIN BALL
Function SpinBall(speed#)
 ballRollX#=Rnd(-speed#,speed#)
 ballRollY#=Rnd(-speed#,speed#)
 ballRollZ#=Rnd(-speed#,speed#)
End Function

;BALL IN PROXIMITY OF PLAYER
Function BallProximity(cyc,range,vertical)
 value=0
 If (ballY#>EntityY(FindChild(p(cyc),"R_Foot"),1)-10 And ballY#<EntityY(FindChild(p(cyc),"Head"),1)+5) Or vertical=0
  If ballX#>pX#(cyc)-range And ballX#<pX#(cyc)+range And ballZ#>pZ#(cyc)-range And ballZ#<pZ#(cyc)+range Then value=1
 EndIf
 Return value
End Function

;BALL IN PROXIMITY OF LIMB
Function LimbProximity(limb,range)
 value=0
 If ballY#>EntityY(limb,1)-range And ballY#<EntityY(limb,1)+range
  If ballX#>EntityX(limb,1)-range And ballX#<EntityX(limb,1)+range And ballZ#>EntityZ(limb,1)-range And ballZ#<EntityZ(limb,1)+range
   value=1
  EndIf
 EndIf
 Return value
End Function

;BALL IN RANGE OF PLAYER
Function BallRange(cyc,range)
 value=0
 If BallProximity(cyc,range*3,1)
  ;position probe
  ResetDummy(cyc)
  MoveEntity dummy,0,0,8
  ;find matches
  If ballY#>pY#(cyc)-5 And ballY#<pY#(cyc)+30
   For depth=1 To range
    If value=0
     span=4+(depth*2)
     MoveEntity dummy,0,0,2
     checkX#=EntityX(dummy) : checkZ#=EntityZ(dummy)
     If checkX#>ballX#-span And checkX#<ballX#+span And checkZ#>ballZ#-span And checkZ#<ballZ#+span Then value=depth
    EndIf
   Next
  EndIf
 EndIf
 Return value
End Function

;BALL IN LINE WITH PLAYER
Function BallLine(cyc,range)
 ;get angle towards player
 PositionEntity dummy,ballX#,ballY#,ballZ#
 PointEntity dummy,p(cyc)
 tA#=CleanAngle#(EntityYaw(dummy))
 ;compare to current ball angle
 value=0
 If SatisfiedAngle(ballA#,tA#,range) Then value=1
 Return value
End Function