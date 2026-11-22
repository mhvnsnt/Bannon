;ffffffffffffff FRAMING DATA fffffffffffffffffffffffffffffffffffffffffff
;FRAMING ARRAYS
Global f
Dim fTalk(1100);talkative frame?
Dim fHead(1100)
Dim fHeadF(1100)
Dim fHeadX#(1100)
Dim fHeadY#(1100)
Dim fHeadZ(1100)
Dim fBodY#(1100)
Dim fBodyF(1100)
Dim fBodyX#(1100)
Dim fBodyY#(1100)
Dim fBodyZ(1100)
Dim fLegs(1100)
Dim fLegsF(1100)
Dim fLegsX#(1100)
Dim fLegsY#(1100)
Dim fLegsZ(1100)

;////////// WALKS ///////////////////////
f=1 ;Stood Running
fHeadF(f)=0 : fHeadX#(f)=0 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=0 : fBodyX#(f)=0 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=2 ;Running1
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=0 : fBodyX#(f)=0 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=3 ;Running2
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=0 : fBodyX#(f)=0 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=4 ;Stood breathe
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=0 : fBodyX#(f)=0 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=5 ;Stood look
fHeadF(f)=22 : fHeadX#(f)=-2 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=0 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=10 ;Hurt Walk Stood
fHeadF(f)=4 : fHeadX#(f)=6 : fHeadY#(f)=-39 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=7 : fBodyX#(f)=0 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=11 ;Hurt Walk1
fHeadF(f)=4 : fHeadX#(f)=7 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=7 : fBodyX#(f)=0 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=12 ;Hurt Walk2
fHeadF(f)=4 : fHeadX#(f)=7 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=7 : fBodyX#(f)=0 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=13 ;Hurt breathe
fHeadF(f)=4 : fHeadX#(f)=7 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=7 : fBodyX#(f)=0 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=15 ;Blinded Stood
fHeadF(f)=5 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=80 : fBodyX#(f)=-1 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=16 ;Blinded Run1
fHeadF(f)=5 : fHeadX#(f)=0 : fHeadY#(f)=-39 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=80 : fBodyX#(f)=-1 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=17 ;Blinded Run2
fHeadF(f)=5 : fHeadX#(f)=0 : fHeadY#(f)=-39 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=80 : fBodyX#(f)=-1 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=18 ;Blinded Breathe
fHeadF(f)=5 : fHeadX#(f)=0 : fHeadY#(f)=-39 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=80 : fBodyX#(f)=-1 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=20 ;Carry Stood
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=3 : fBodyX#(f)=-4 : fBodyY#(f)=-22 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=-8 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=21 ;Carry Walk1
fHeadF(f)=0 : fHeadX#(f)=2 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=3 : fBodyX#(f)=-4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=-8 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=22 ;Carry Walk2
fHeadF(f)=0 : fHeadX#(f)=2 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=3 : fBodyX#(f)=-4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=-8 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=23 ;Carry breathe
fHeadF(f)=0 : fHeadX#(f)=2 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=3 : fBodyX#(f)=-4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=-8 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=24 ;Straight Carry Stood
fHeadF(f)=0 : fHeadX#(f)=9 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=3 : fBodyX#(f)=4 : fBodyY#(f)=-22 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=25 ;Straight Carry Walk1
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=3 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=26 ;Straight Carry Walk2
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=3 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=27 ;Straight Carry breathe
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=3 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=30 ;Punch Chase Stood
fHeadF(f)=0 : fHeadX#(f)=-5 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=6 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=31 ;Punch Chase Stood
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=6 : fBodyX#(f)=-3 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=32 ;Punch Chase Stood
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=6 : fBodyX#(f)=-3 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=33 ;Punch breathe
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=6 : fBodyX#(f)=-3 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=34 ;Punch Chase look
fHeadF(f)=22 : fHeadX#(f)=-7 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=6 : fBodyX#(f)=-3 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=35 ;gorilla press stood
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-39 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=15 : fBodyX#(f)=-4 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=36 ;gorilla press run1
fHeadF(f)=0 : fHeadX#(f)=-3 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=15 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=37 ;gorilla press run2
fHeadF(f)=0 : fHeadX#(f)=-3 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=15 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=38 ;gorilla press breathe
fHeadF(f)=0 : fHeadX#(f)=-3 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=15 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=39 ;gorilla press look
fHeadF(f)=22 : fHeadX#(f)=-5 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=15 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=40 ;Climb1
fHeadF(f)=16 : fHeadX#(f)=0 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=10 : fBodyX#(f)=0 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=11 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=-1
f=41 ;Climb2
fHeadF(f)=16 : fHeadX#(f)=1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=12 : fBodyX#(f)=0 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=12 : fLegsX#(f)=0 : fLegsY#(f)=23 : fLegsZ(f)=-1
f=42 ;Climb3
fHeadF(f)=16 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=11 : fBodyX#(f)=-2 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=13 : fLegsX#(f)=2 : fLegsY#(f)=23 : fLegsZ(f)=-1
f=43 ;Climb breathe
fHeadF(f)=16 : fHeadX#(f)=0 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=10 : fBodyX#(f)=0 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=11 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=-1
f=45 ;victorious stood
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-39 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=92 : fBodyX#(f)=-4 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=46 ;victorious run1
fHeadF(f)=0 : fHeadX#(f)=-3 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=92 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=47 ;victorious run2
fHeadF(f)=0 : fHeadX#(f)=-3 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=92 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=48 ;victorious breathe
fHeadF(f)=0 : fHeadX#(f)=-3 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=92 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=49 ;victorious look
fHeadF(f)=22 : fHeadX#(f)=-5 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=92 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=50 ;arms by side1
fHeadF(f)=0 : fHeadX#(f)=-3 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=1 : fBodyX#(f)=-3 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=51 ;arms by side2
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=1 : fBodyX#(f)=-3 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=52 ;arms by side3
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=1 : fBodyX#(f)=-3 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=53 ;arms by side breathe
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=1 : fBodyX#(f)=-3 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=54 ;arms by side look
fHeadF(f)=22 : fHeadX#(f)=-5 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=1 : fBodyX#(f)=-3 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=55 ;Martial arts stood
fHeadF(f)=0 : fHeadX#(f)=0 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=91 : fBodyX#(f)=0 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=56 ;martial arts run1
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=91 : fBodyX#(f)=0 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=57 ;martial arts run2
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=91 : fBodyX#(f)=0 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=58 ;martial breathe
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=91 : fBodyX#(f)=0 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=59 ;martial look
fHeadF(f)=22 : fHeadX#(f)=-2 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=91 : fBodyX#(f)=0 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=60 ;reverse normal1
fHeadF(f)=0 : fHeadX#(f)=0 : fHeadY#(f)=-39 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=2 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=61 ;reverse normal2
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=2 : fBodyX#(f)=-3 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=62 ;reverse normal3
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=2 : fBodyX#(f)=-3 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=63 ;reverse normal breathe
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=2 : fBodyX#(f)=-3 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=64 ;reverse normal look
fHeadF(f)=22 : fHeadX#(f)=-2 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=2 : fBodyX#(f)=-3 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=65 ;point back stood
fHeadF(f)=0 : fHeadX#(f)=-5 : fHeadY#(f)=-43 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=94 : fBodyX#(f)=-9 : fBodyY#(f)=-27 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=66 ;point back run1
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=94 : fBodyX#(f)=-9 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=67 ;point back run2
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=94 : fBodyX#(f)=-9 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=68 ;point back breathe
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=94 : fBodyX#(f)=-9 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=69 ;point back look
fHeadF(f)=22 : fHeadX#(f)=-6 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=94 : fBodyX#(f)=-9 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=70 ;wings1
fHeadF(f)=0 : fHeadX#(f)=-5 : fHeadY#(f)=-39 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=5 : fBodyX#(f)=-6 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=71 ;wings2
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=5 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=72 ;wings3
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=5 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=73 ;wings breathe
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=5 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=74 ;wings look
fHeadF(f)=22 : fHeadX#(f)=-7 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=75 ;RVD wings stood
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-39 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=93 : fBodyX#(f)=-4 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=76 ;RVD wings run1
fHeadF(f)=0 : fHeadX#(f)=-3 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=93 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=77 ;RVD wings run2
fHeadF(f)=0 : fHeadX#(f)=-3 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=93 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=78 ;RVD wings breathe
fHeadF(f)=0 : fHeadX#(f)=-3 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=93 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=79 ;RVD wings look
fHeadF(f)=22 : fHeadX#(f)=-3 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=93 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=80 ;arms up1
fHeadF(f)=0 : fHeadX#(f)=-5 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=14 : fBodyX#(f)=-5 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=81 ;arms up2
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=14 : fBodyX#(f)=-5 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=82 ;arms up3
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=14 : fBodyX#(f)=-5 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=83 ;arms up breathe
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=14 : fBodyX#(f)=-5 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=84 ;arms up look
fHeadF(f)=22 : fHeadX#(f)=-7 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=14 : fBodyX#(f)=-5 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=85 ;point forward stood
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=95 : fBodyX#(f)=4 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=86 ;point forward run1
fHeadF(f)=0 : fHeadX#(f)=0 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=95 : fBodyX#(f)=4 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=87 ;point forward run2
fHeadF(f)=0 : fHeadX#(f)=0 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=95 : fBodyX#(f)=4 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=88 ;point forward breathe
fHeadF(f)=0 : fHeadX#(f)=0 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=95 : fBodyX#(f)=4 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=89 ;point forward look
fHeadF(f)=22 : fHeadX#(f)=-2 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=95 : fBodyX#(f)=4 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=90 ;hands on hips
fHeadF(f)=2 : fHeadX#(f)=-5 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=16 : fBodyX#(f)=-5 : fBodyY#(f)=-33 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=91 ;hands on hips2
fHeadF(f)=2 : fHeadX#(f)=-4 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=16 : fBodyX#(f)=-5 : fBodyY#(f)=-32 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=92 ;hands on hips3
fHeadF(f)=2 : fHeadX#(f)=-4 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=16 : fBodyX#(f)=-5 : fBodyY#(f)=-32 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=93 ;hands on hips breathe
fHeadF(f)=2 : fHeadX#(f)=-4 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=16 : fBodyX#(f)=-5 : fBodyY#(f)=-32 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=94 ;hands on hips look
fHeadF(f)=22 : fHeadX#(f)=-7 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=16 : fBodyX#(f)=-5 : fBodyY#(f)=-32 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
;/////////// ATTACK LUNGES ///////////////
f=99 ;right hand normal
fHeadF(f)=2 : fHeadX#(f)=-1 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=-3 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=25 : fLegsZ(f)=1
f=100 ;right hand lunge1 
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=2 : fBodyX#(f)=-3 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=101 ;right hand lunge2
fHeadF(f)=2 : fHeadX#(f)=-1 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=2 : fBodyX#(f)=-3 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=25 : fLegsZ(f)=1
f=102 ;right hand lunge3
fHeadF(f)=2 : fHeadX#(f)=2 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=2 : fBodyX#(f)=-1 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=7 : fLegsX#(f)=1 : fLegsY#(f)=25 : fLegsZ(f)=1
f=103 ;right hand lunge4
fHeadF(f)=0 : fHeadX#(f)=-6 : fHeadY#(f)=-43 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=6 : fBodyX#(f)=-4 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=-1 : fLegsY#(f)=29 : fLegsZ(f)=-1
f=104 ;right hand lunge5
fHeadF(f)=0 : fHeadX#(f)=-6 : fHeadY#(f)=-43 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=6 : fBodyX#(f)=-4 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=-1 : fLegsY#(f)=24 : fLegsZ(f)=1
f=120 ;left leg lunge1
fHeadF(f)=2 : fHeadX#(f)=-2 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=-2 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=-2 : fLegsY#(f)=25 : fLegsZ(f)=1
f=121 ;right leg lunge1
fHeadF(f)=4 : fHeadX#(f)=-2 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=-2 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=7 : fLegsX#(f)=-2 : fLegsY#(f)=25 : fLegsZ(f)=1
f=122 ;left leg lunge2
fHeadF(f)=4 : fHeadX#(f)=-2 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-5 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=123 ;right leg lunge2
fHeadF(f)=4 : fHeadX#(f)=-2 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-5 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=124 ;left leg lunge3
fHeadF(f)=4 : fHeadX#(f)=-6 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=25 : fLegsZ(f)=1
f=125 ;right leg lunge3
fHeadF(f)=4 : fHeadX#(f)=-6 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=7 : fLegsX#(f)=0 : fLegsY#(f)=25 : fLegsZ(f)=1
;JUMP LUNGES jjjjjj
f=140 ;left leg cocked 1
fHeadF(f)=1 : fHeadX#(f)=3 : fHeadY#(f)=-48 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=3 : fBodyY#(f)=-44 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=1 : fLegsY#(f)=17 : fLegsZ(f)=1
f=141 ;right leg cocked 1
fHeadF(f)=1 : fHeadX#(f)=3 : fHeadY#(f)=-48 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=3 : fBodyY#(f)=-44 : fBodyZ(f)=0
fLegsF(f)=7 : fLegsX#(f)=1 : fLegsY#(f)=17 : fLegsZ(f)=1
f=142 ;left leg cocked 2
fHeadF(f)=1 : fHeadX#(f)=5 : fHeadY#(f)=-48 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=2 : fBodyX#(f)=2 : fBodyY#(f)=-44 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=1 : fLegsY#(f)=17 : fLegsZ(f)=1
f=143 ;right leg cocked 2
fHeadF(f)=1 : fHeadX#(f)=5 : fHeadY#(f)=-48 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=2 : fBodyX#(f)=2 : fBodyY#(f)=-44 : fBodyZ(f)=0
fLegsF(f)=7 : fLegsX#(f)=1 : fLegsY#(f)=17 : fLegsZ(f)=1
f=144 ;left leg cocked 3
fHeadF(f)=3 : fHeadX#(f)=4 : fHeadY#(f)=-45 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=1 : fBodyY#(f)=-42 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=5 : fLegsY#(f)=17 : fLegsZ(f)=1
f=145 ;right leg cocked 3
fHeadF(f)=3 : fHeadX#(f)=4 : fHeadY#(f)=-45 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=1 : fBodyY#(f)=-42 : fBodyZ(f)=0
fLegsF(f)=7 : fLegsX#(f)=5 : fLegsY#(f)=17 : fLegsZ(f)=1
f=146 ;left leg cocked 4
fHeadF(f)=5 : fHeadX#(f)=1 : fHeadY#(f)=-46 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=14 : fBodyX#(f)=1 : fBodyY#(f)=-44 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=5 : fLegsY#(f)=17 : fLegsZ(f)=1
f=147 ;right leg cocked 4
fHeadF(f)=5 : fHeadX#(f)=1 : fHeadY#(f)=-46 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=14 : fBodyX#(f)=1 : fBodyY#(f)=-44 : fBodyZ(f)=0
fLegsF(f)=7 : fLegsX#(f)=5 : fLegsY#(f)=17 : fLegsZ(f)=1
f=148 ;crouch jump 1
fHeadF(f)=2 : fHeadX#(f)=1 : fHeadY#(f)=-46 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=2 : fBodyY#(f)=-44 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=-1 : fLegsY#(f)=20 : fLegsZ(f)=-1
f=149 ;crouch jump 2
fHeadF(f)=2 : fHeadX#(f)=-4 : fHeadY#(f)=-46 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-6 : fBodyY#(f)=-44 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=-1 : fLegsY#(f)=20 : fLegsZ(f)=-1
f=150 ;banzai jump 1
fHeadF(f)=3 : fHeadX#(f)=-1 : fHeadY#(f)=-49 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-3 : fBodyY#(f)=-45 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=-1 : fLegsY#(f)=20 : fLegsZ(f)=-1
f=151 ;banzai jump 2
fHeadF(f)=3 : fHeadX#(f)=-3 : fHeadY#(f)=-46 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-4 : fBodyY#(f)=-43 : fBodyZ(f)=0
fLegsF(f)=10 : fLegsX#(f)=-1 : fLegsY#(f)=14 : fLegsZ(f)=1
f=152 ;crouch jump 3
fHeadF(f)=4 : fHeadX#(f)=-1 : fHeadY#(f)=-49 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=-2 : fBodyY#(f)=-46 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=-2 : fLegsY#(f)=20 : fLegsZ(f)=-1
f=153 ;handstand lunge
fHeadF(f)=15 : fHeadX#(f)=26 : fHeadY#(f)=-1 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=26 : fBodyX#(f)=-7 : fBodyY#(f)=3 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=-3 : fLegsY#(f)=6 : fLegsZ(f)=1
f=154 ;standing spear lunge
fHeadF(f)=2 : fHeadX#(f)=24 : fHeadY#(f)=-26 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=26 : fBodyX#(f)=-5 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=29 : fLegsZ(f)=1
f=155 ;hands in tights!
fHeadF(f)=2 : fHeadX#(f)=0 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=18 : fBodyX#(f)=-2 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=1
f=156 ;senton lunge
fHeadF(f)=2 : fHeadX#(f)=-14 : fHeadY#(f)=-24 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=32 : fBodyX#(f)=1 : fBodyY#(f)=0 : fBodyZ(f)=0
fLegsF(f)=24 : fLegsX#(f)=0 : fLegsY#(f)=4 : fLegsZ(f)=1
f=157 ;swanton lunge
fHeadF(f)=15 : fHeadX#(f)=26 : fHeadY#(f)=2 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=24 : fBodyX#(f)=-9 : fBodyY#(f)=-2 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=-6 : fLegsY#(f)=-2 : fLegsZ(f)=1
f=158 ;elbow drop lunge
fHeadF(f)=22 : fHeadX#(f)=-5 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=6 : fBodyX#(f)=-2 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=7 : fLegsX#(f)=1 : fLegsY#(f)=24 : fLegsZ(f)=1
f=159 ;measured elbow drop lunge
fHeadF(f)=7 : fHeadX#(f)=2 : fHeadY#(f)=-24 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=-13 : fBodyY#(f)=-29 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=-24 : fLegsY#(f)=29 : fLegsZ(f)=-1
f=160 ;jumping elbow drop lunge
fHeadF(f)=7 : fHeadX#(f)=2 : fHeadY#(f)=-24 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=-13 : fBodyY#(f)=-29 : fBodyZ(f)=0
fLegsF(f)=20 : fLegsX#(f)=-24 : fLegsY#(f)=29 : fLegsZ(f)=-1
f=161 ;van daminator lunge
fHeadF(f)=0 : fHeadX#(f)=3 : fHeadY#(f)=-49 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=44 : fBodyX#(f)=12 : fBodyY#(f)=-12 : fBodyZ(f)=-1
fLegsF(f)=7 : fLegsX#(f)=6 : fLegsY#(f)=13 : fLegsZ(f)=0
f=162 ;splash fly 01
fHeadF(f)=3 : fHeadX#(f)=28 : fHeadY#(f)=-19 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=0 : fBodyY#(f)=-4 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=2 : fLegsZ(f)=0
f=163 ;splash fly 02
fHeadF(f)=3 : fHeadX#(f)=20 : fHeadY#(f)=-19 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=11 : fBodyY#(f)=-16 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=2 : fLegsZ(f)=0
f=164 ;splash fly 03
fHeadF(f)=15 : fHeadX#(f)=32 : fHeadY#(f)=-13 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=26 : fBodyX#(f)=-2 : fBodyY#(f)=-8 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=0 : fLegsY#(f)=-4 : fLegsZ(f)=0
f=165 ;splash fly 04
fHeadF(f)=3 : fHeadX#(f)=28 : fHeadY#(f)=-25 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=0 : fBodyY#(f)=-10 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=0 : fLegsY#(f)=-4 : fLegsZ(f)=0
f=166 ;splash fly 05
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=-23 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=10 : fBodyY#(f)=-15 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-4 : fLegsZ(f)=1
f=167 ;somer fly 01
fHeadF(f)=12 : fHeadX#(f)=-27 : fHeadY#(f)=31 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=34 : fBodyX#(f)=-2 : fBodyY#(f)=11 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=7 : fLegsY#(f)=10 : fLegsZ(f)=1
f=168 ;somer fly 02
fHeadF(f)=12 : fHeadX#(f)=-27 : fHeadY#(f)=14 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=34 : fBodyX#(f)=-2 : fBodyY#(f)=-6 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=7 : fLegsY#(f)=-27 : fLegsZ(f)=1
f=169 ;lsomer fly 03
fHeadF(f)=14 : fHeadX#(f)=-35 : fHeadY#(f)=1 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=38 : fBodyX#(f)=2 : fBodyY#(f)=1 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=7 : fLegsY#(f)=-19 : fLegsZ(f)=-1
f=170 ;somer fly 04
fHeadF(f)=15 : fHeadX#(f)=26 : fHeadY#(f)=-35 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-4 : fBodyY#(f)=-27 : fBodyZ(f)=-1
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=15 : fLegsZ(f)=-1
f=171 ;somer fly 05
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=-34 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=10 : fBodyY#(f)=-42 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=15 : fLegsZ(f)=-1
f=172 ;squat lying front
fHeadF(f)=15 : fHeadX#(f)=15 : fHeadY#(f)=9 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=-5 : fBodyY#(f)=-1 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=0 : fLegsY#(f)=-22 : fLegsZ(f)=0
f=173 ;elbow drop01
fHeadF(f)=20 : fHeadX#(f)=-2 : fHeadY#(f)=8 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=4 : fBodyX#(f)=0 : fBodyY#(f)=9 : fBodyZ(f)=0
fLegsF(f)=26 : fLegsX#(f)=-2 : fLegsY#(f)=40 : fLegsZ(f)=-1
f=174 ;elbow drop02
fHeadF(f)=20 : fHeadX#(f)=-2 : fHeadY#(f)=8 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=6 : fBodyX#(f)=0 : fBodyY#(f)=9 : fBodyZ(f)=0
fLegsF(f)=26 : fLegsX#(f)=-2 : fLegsY#(f)=40 : fLegsZ(f)=-1
f=175 ;elbow drop03
fHeadF(f)=20 : fHeadX#(f)=-2 : fHeadY#(f)=8 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=0 : fBodyY#(f)=9 : fBodyZ(f)=0
fLegsF(f)=26 : fLegsX#(f)=-2 : fLegsY#(f)=40 : fLegsZ(f)=-1
f=176 ;elbow drop04
fHeadF(f)=20 : fHeadX#(f)=-2 : fHeadY#(f)=8 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=2 : fBodyX#(f)=0 : fBodyY#(f)=9 : fBodyZ(f)=0
fLegsF(f)=26 : fLegsX#(f)=-2 : fLegsY#(f)=40 : fLegsZ(f)=-1
f=177 ;elbow drop05
fHeadF(f)=20 : fHeadX#(f)=-2 : fHeadY#(f)=8 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=91 : fBodyX#(f)=0 : fBodyY#(f)=9 : fBodyZ(f)=0
fLegsF(f)=26 : fLegsX#(f)=-2 : fLegsY#(f)=40 : fLegsZ(f)=-1
;/////////// ATTACK STRIKES //////////////
f=200 ;right punch1
fHeadF(f)=4 : fHeadX#(f)=-6 : fHeadY#(f)=-40 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=0 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=3 : fLegsX#(f)=-4 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=201 ;right punch2
fHeadF(f)=5 : fHeadX#(f)=3 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=8 : fBodyX#(f)=0 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=-1 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=202 ;left punch1
fHeadF(f)=3 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=9 : fBodyX#(f)=-2 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=203 ;elbow charge
fHeadF(f)=5 : fHeadX#(f)=7 : fHeadY#(f)=-39 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=13 : fBodyX#(f)=4 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=5 : fLegsX#(f)=-5 : fLegsY#(f)=26 : fLegsZ(f)=-1
f=220 ;left leg karate kick 1
fHeadF(f)=4 : fHeadX#(f)=4 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=2 : fBodyX#(f)=2 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=14 : fLegsX#(f)=3 : fLegsY#(f)=25 : fLegsZ(f)=1
f=221 ;left leg karate kick 2
fHeadF(f)=4 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-2 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=14 : fLegsX#(f)=3 : fLegsY#(f)=25 : fLegsZ(f)=1
f=222 ;left leg karate kick 3
fHeadF(f)=4 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=6 : fBodyX#(f)=1 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=14 : fLegsX#(f)=3 : fLegsY#(f)=25 : fLegsZ(f)=1
f=223 ;left leg karate kick 4
fHeadF(f)=4 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=14 : fBodyX#(f)=-2 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=14 : fLegsX#(f)=3 : fLegsY#(f)=25 : fLegsZ(f)=1
f=224 ;left leg karate kick 6
fHeadF(f)=4 : fHeadX#(f)=-1 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=0 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=14 : fLegsX#(f)=3 : fLegsY#(f)=25 : fLegsZ(f)=1
f=225 ;right leg kick 1
fHeadF(f)=3 : fHeadX#(f)=1 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=1 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=-1
f=226 ;right leg kick 2
fHeadF(f)=5 : fHeadX#(f)=1 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=2 : fBodyX#(f)=0 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=-1
f=227 ;right leg kick 3
fHeadF(f)=5 : fHeadX#(f)=-3 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-5 : fBodyY#(f)=-38 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=-1
f=228 ;right leg kick 4
fHeadF(f)=5 : fHeadX#(f)=-3 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=14 : fBodyX#(f)=-4 : fBodyY#(f)=-38 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=-1
f=229 ;right leg kick 5
fHeadF(f)=5 : fHeadX#(f)=-3 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=14 : fBodyX#(f)=-4 : fBodyY#(f)=-38 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=-1
f=230 ;left leg kick 1
fHeadF(f)=3 : fHeadX#(f)=1 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=1 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=16 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=-1
f=231 ;left leg kick 2
fHeadF(f)=3 : fHeadX#(f)=3 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=2 : fBodyX#(f)=1 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=16 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=-1
f=232 ;left leg kick 3
fHeadF(f)=3 : fHeadX#(f)=-4 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=16 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=-1
f=233 ;left leg kick 4
fHeadF(f)=2 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=14 : fBodyX#(f)=-1 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=16 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=-1
;JUMP STRIKES jjjjjjjjj
f=240 ;elbow1
fHeadF(f)=4 : fHeadX#(f)=15 : fHeadY#(f)=-39 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=7 : fBodyX#(f)=7 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=7 : fLegsX#(f)=3 : fLegsY#(f)=19 : fLegsZ(f)=-1
f=241 ;elbow2
fHeadF(f)=4 : fHeadX#(f)=10 : fHeadY#(f)=-47 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=13 : fBodyX#(f)=7 : fBodyY#(f)=-33 : fBodyZ(f)=0
fLegsF(f)=7 : fLegsX#(f)=3 : fLegsY#(f)=5 : fLegsZ(f)=-1
f=242 ;right punch1
fHeadF(f)=3 : fHeadX#(f)=7 : fHeadY#(f)=-43 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=8 : fBodyX#(f)=3 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=4 : fLegsX#(f)=-3 : fLegsY#(f)=25 : fLegsZ(f)=-1
f=243 ;right punch2
fHeadF(f)=3 : fHeadX#(f)=7 : fHeadY#(f)=-43 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=8 : fBodyX#(f)=3 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=7 : fLegsX#(f)=0 : fLegsY#(f)=19 : fLegsZ(f)=1
f=244 ;left punch1
fHeadF(f)=4 : fHeadX#(f)=5 : fHeadY#(f)=-43 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=9 : fBodyX#(f)=3 : fBodyY#(f)=-40 : fBodyZ(f)=0
fLegsF(f)=7 : fLegsX#(f)=3 : fLegsY#(f)=20 : fLegsZ(f)=1
f=245 ;right punch3
fHeadF(f)=4 : fHeadX#(f)=-6 : fHeadY#(f)=-46 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=0 : fBodyY#(f)=-43 : fBodyZ(f)=0
fLegsF(f)=4 : fLegsX#(f)=-4 : fLegsY#(f)=24 : fLegsZ(f)=-1
f=246 ;spear 1
fHeadF(f)=7 : fHeadX#(f)=37 : fHeadY#(f)=-22 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=26 : fBodyX#(f)=2 : fBodyY#(f)=-15 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=5 : fLegsY#(f)=-12 : fLegsZ(f)=-1
f=248 ;spear 2
fHeadF(f)=5 : fHeadX#(f)=30 : fHeadY#(f)=-22 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=5 : fBodyY#(f)=-5 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=5 : fLegsY#(f)=-2 : fLegsZ(f)=-1
f=250 ;ground spear
fHeadF(f)=15 : fHeadX#(f)=29 : fHeadY#(f)=-6 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-1 : fBodyY#(f)=3 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=3 : fLegsY#(f)=47 : fLegsZ(f)=1
f=251 ;handstand
fHeadF(f)=15 : fHeadX#(f)=18 : fHeadY#(f)=31 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=-1 : fBodyY#(f)=24 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=0 : fLegsY#(f)=-4 : fLegsZ(f)=1
f=252 ;high knee 1
fHeadF(f)=5 : fHeadX#(f)=0 : fHeadY#(f)=-70 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=15 : fBodyX#(f)=0 : fBodyY#(f)=-68 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=3 : fLegsY#(f)=-8 : fLegsZ(f)=1
f=253 ;high knee 2
fHeadF(f)=5 : fHeadX#(f)=3 : fHeadY#(f)=-73 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=2 : fBodyX#(f)=1 : fBodyY#(f)=-68 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=3 : fLegsY#(f)=-8 : fLegsZ(f)=1
f=254 ;left leg karate kick 1
fHeadF(f)=2 : fHeadX#(f)=-2 : fHeadY#(f)=-56 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=0 : fBodyY#(f)=-53 : fBodyZ(f)=0
fLegsF(f)=14 : fLegsX#(f)=2 : fLegsY#(f)=7 : fLegsZ(f)=1
f=255 ;left leg karate kick 2
fHeadF(f)=2 : fHeadX#(f)=-2 : fHeadY#(f)=-66 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=6 : fBodyX#(f)=0 : fBodyY#(f)=-63 : fBodyZ(f)=0
fLegsF(f)=14 : fLegsX#(f)=2 : fLegsY#(f)=-3 : fLegsZ(f)=1
f=256 ;right leg kick
fHeadF(f)=2 : fHeadX#(f)=-3 : fHeadY#(f)=-62 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-5 : fBodyY#(f)=-58 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=-1 : fLegsY#(f)=7 : fLegsZ(f)=1
f=257 ;left leg kick
fHeadF(f)=5 : fHeadX#(f)=2 : fHeadY#(f)=-59 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=2 : fBodyY#(f)=-56 : fBodyZ(f)=0
fLegsF(f)=16 : fLegsX#(f)=-1 : fLegsY#(f)=1 : fLegsZ(f)=1
f=258 ;flying karate kick 1
fHeadF(f)=5 : fHeadX#(f)=0 : fHeadY#(f)=-59 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=2 : fBodyY#(f)=-57 : fBodyZ(f)=0
fLegsF(f)=17 : fLegsX#(f)=0 : fLegsY#(f)=8 : fLegsZ(f)=1
f=259 ;flying karate kick 2
fHeadF(f)=5 : fHeadX#(f)=0 : fHeadY#(f)=-69 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=2 : fBodyX#(f)=2 : fBodyY#(f)=-67 : fBodyZ(f)=0
fLegsF(f)=17 : fLegsX#(f)=0 : fLegsY#(f)=-2 : fLegsZ(f)=1
f=260 ;flying karate kick 3
fHeadF(f)=5 : fHeadX#(f)=0 : fHeadY#(f)=-69 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=6 : fBodyX#(f)=2 : fBodyY#(f)=-67 : fBodyZ(f)=0
fLegsF(f)=17 : fLegsX#(f)=0 : fLegsY#(f)=-2 : fLegsZ(f)=1
f=261 ;dropkick
fHeadF(f)=18 : fHeadX#(f)=-31 : fHeadY#(f)=-21 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=36 : fBodyX#(f)=4 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=18 : fLegsX#(f)=4 : fLegsY#(f)=3 : fLegsZ(f)=-1
f=262 ;flying kick 4
fHeadF(f)=3 : fHeadX#(f)=-4 : fHeadY#(f)=-60 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-5 : fBodyY#(f)=-59 : fBodyZ(f)=0
fLegsF(f)=18 : fLegsX#(f)=0 : fLegsY#(f)=-2 : fLegsZ(f)=1
f=263 ;splash
fHeadF(f)=0 : fHeadX#(f)=2 : fHeadY#(f)=16 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=41 : fBodyX#(f)=0 : fBodyY#(f)=32 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=-5 : fLegsY#(f)=50 : fLegsZ(f)=-3
f=264 ;knee drop
fHeadF(f)=5 : fHeadX#(f)=-1 : fHeadY#(f)=-11 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-3 : fBodyY#(f)=-11 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=51 : fLegsZ(f)=-1
f=265 ;leg drop
fHeadF(f)=5 : fHeadX#(f)=-1 : fHeadY#(f)=-3 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-3 : fBodyY#(f)=-3 : fBodyZ(f)=0
fLegsF(f)=10 : fLegsX#(f)=0 : fLegsY#(f)=56 : fLegsZ(f)=1
f=266 ;banzai drop
fHeadF(f)=5 : fHeadX#(f)=-1 : fHeadY#(f)=-5 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=16 : fBodyX#(f)=-3 : fBodyY#(f)=-2 : fBodyZ(f)=0
fLegsF(f)=10 : fLegsX#(f)=0 : fLegsY#(f)=56 : fLegsZ(f)=-1
f=267 ;elbow splash
fHeadF(f)=5 : fHeadX#(f)=0 : fHeadY#(f)=11 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=13 : fBodyX#(f)=-2 : fBodyY#(f)=24 : fBodyZ(f)=0
fLegsF(f)=44 : fLegsX#(f)=0 : fLegsY#(f)=-10 : fLegsZ(f)=0
f=268 ;shoulder land 1
fHeadF(f)=14 : fHeadX#(f)=-21 : fHeadY#(f)=47 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=29 : fBodyX#(f)=4 : fBodyY#(f)=29 : fBodyZ(f)=0
fLegsF(f)=33 : fLegsX#(f)=7 : fLegsY#(f)=26 : fLegsZ(f)=1
f=269 ;shoulder land 2
fHeadF(f)=14 : fHeadX#(f)=-21 : fHeadY#(f)=47 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=29 : fBodyX#(f)=4 : fBodyY#(f)=29 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=11 : fLegsY#(f)=28 : fLegsZ(f)=1
f=270 ;elbow land 1
fHeadF(f)=14 : fHeadX#(f)=-31 : fHeadY#(f)=39 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=36 : fBodyX#(f)=5 : fBodyY#(f)=36 : fBodyZ(f)=0
fLegsF(f)=28 : fLegsX#(f)=1 : fLegsY#(f)=37 : fLegsZ(f)=-1
f=271 ;elbow land 2
fHeadF(f)=14 : fHeadX#(f)=-27 : fHeadY#(f)=44 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=31 : fBodyX#(f)=8 : fBodyY#(f)=42 : fBodyZ(f)=0
fLegsF(f)=24 : fLegsX#(f)=5 : fLegsY#(f)=45 : fLegsZ(f)=1
f=272 ;elbow land 3
fHeadF(f)=15 : fHeadX#(f)=19 : fHeadY#(f)=24 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=3 : fBodyY#(f)=15 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=-8 : fLegsY#(f)=30 : fLegsZ(f)=1
;SPECIAL ITEM STRIKES
f=280 ;salt
fHeadF(f)=3 : fHeadX#(f)=-5 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=50 : fBodyX#(f)=1 : fBodyY#(f)=-32 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=281 ;shard
fHeadF(f)=4 : fHeadX#(f)=4 : fHeadY#(f)=-40 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=53 : fBodyX#(f)=-1 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=282 ;brass knucks
fHeadF(f)=3 : fHeadX#(f)=4 : fHeadY#(f)=-41 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=49 : fBodyX#(f)=1 : fBodyY#(f)=-29 : fBodyZ(f)=0
fLegsF(f)=5 : fLegsX#(f)=-5 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=283 ;van daminator!
fHeadF(f)=5 : fHeadX#(f)=3 : fHeadY#(f)=-65 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=44 : fBodyX#(f)=12 : fBodyY#(f)=-32 : fBodyZ(f)=0
fLegsF(f)=17 : fLegsX#(f)=10 : fLegsY#(f)=-5 : fLegsZ(f)=0
f=290 ;splash land 01
fHeadF(f)=15 : fHeadX#(f)=29 : fHeadY#(f)=32 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=0 : fBodyY#(f)=38 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=44 : fLegsZ(f)=0
f=291 ;splash land 02
fHeadF(f)=15 : fHeadX#(f)=26 : fHeadY#(f)=35 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=11 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=44 : fLegsZ(f)=0
f=292 ;splash land 03
fHeadF(f)=15 : fHeadX#(f)=32 : fHeadY#(f)=23 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=26 : fBodyX#(f)=-2 : fBodyY#(f)=28 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=0 : fLegsY#(f)=32 : fLegsZ(f)=0
f=293 ;splash land 04
fHeadF(f)=15 : fHeadX#(f)=29 : fHeadY#(f)=34 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=0 : fBodyY#(f)=40 : fBodyZ(f)=0
fLegsF(f)=29 : fLegsX#(f)=0 : fLegsY#(f)=46 : fLegsZ(f)=0
f=294 ;splash land 05
fHeadF(f)=15 : fHeadX#(f)=15 : fHeadY#(f)=37 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=-5 : fBodyY#(f)=27 : fBodyZ(f)=0
fLegsF(f)=29 : fLegsX#(f)=0 : fLegsY#(f)=6 : fLegsZ(f)=0
f=295 ;misc land 01
fHeadF(f)=3 : fHeadX#(f)=-1 : fHeadY#(f)=-3 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=16 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=41 : fLegsZ(f)=-1
f=296 ;misc land 02
fHeadF(f)=14 : fHeadX#(f)=-25 : fHeadY#(f)=45 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=29 : fBodyX#(f)=0 : fBodyY#(f)=27 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=5 : fLegsY#(f)=4 : fLegsZ(f)=1
;/////////// HURTS //////////////
f=300 ;hurt1
fHeadF(f)=4 : fHeadX#(f)=0 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=4 : fBodyX#(f)=-2 : fBodyY#(f)=-34 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=1 : fLegsY#(f)=25 : fLegsZ(f)=-1
f=301 ;hurt2
fHeadF(f)=20 : fHeadX#(f)=-2 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=4 : fBodyX#(f)=-2 : fBodyY#(f)=-34 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=1 : fLegsY#(f)=25 : fLegsZ(f)=-1
f=302 ;hurt3
fHeadF(f)=20 : fHeadX#(f)=-4 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=1 : fBodyX#(f)=-1 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=29 : fLegsZ(f)=-1
f=303 ;hurt4
fHeadF(f)=21 : fHeadX#(f)=-5 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-4 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=29 : fLegsZ(f)=-1
f=304 ;hurt5
fHeadF(f)=21 : fHeadX#(f)=-5 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-4 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=29 : fLegsZ(f)=-1
f=305 ;hurt6
fHeadF(f)=21 : fHeadX#(f)=-5 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-4 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=29 : fLegsZ(f)=-1
f=306 ;hurt7
fHeadF(f)=21 : fHeadX#(f)=-5 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-4 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=24 : fLegsZ(f)=1
f=307 ;hurt8
fHeadF(f)=3 : fHeadX#(f)=-2 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=18 : fBodyX#(f)=0 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=29 : fLegsZ(f)=-1
f=308 ;hurt9
fHeadF(f)=21 : fHeadX#(f)=-2 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=18 : fBodyX#(f)=0 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=29 : fLegsZ(f)=-1
f=309 ;hurt10
fHeadF(f)=5 : fHeadX#(f)=-2 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=18 : fBodyX#(f)=0 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=24 : fLegsZ(f)=-1
f=310 ;hurt11
fHeadF(f)=20 : fHeadX#(f)=-2 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=18 : fBodyX#(f)=0 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=24 : fLegsZ(f)=-1
f=311 ;hurt12
fHeadF(f)=14 : fHeadX#(f)=-36 : fHeadY#(f)=-19 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=35 : fBodyX#(f)=-7 : fBodyY#(f)=-5 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=24 : fLegsZ(f)=-1
f=312 ;hurt13
fHeadF(f)=18 : fHeadX#(f)=-36 : fHeadY#(f)=-19 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=35 : fBodyX#(f)=-7 : fBodyY#(f)=-5 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=24 : fLegsZ(f)=-1
f=313 ;hurt14
fHeadF(f)=20 : fHeadX#(f)=-4 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=0 : fBodyY#(f)=-38 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=24 : fLegsZ(f)=1
f=314 ;hurt15
fHeadF(f)=20 : fHeadX#(f)=-4 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=0 : fBodyY#(f)=-38 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=-1
f=315 ;hurt16
fHeadF(f)=14 : fHeadX#(f)=-11 : fHeadY#(f)=-33 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=1 : fBodyX#(f)=-3 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=316 ;hurt17
fHeadF(f)=14 : fHeadX#(f)=-11 : fHeadY#(f)=-33 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=1 : fBodyX#(f)=-3 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=317 ;hurt18
fHeadF(f)=14 : fHeadX#(f)=-11 : fHeadY#(f)=-33 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=1 : fBodyX#(f)=-3 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=318 ;hurt19
fHeadF(f)=22 : fHeadX#(f)=-2 : fHeadY#(f)=-40 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=80 : fBodyX#(f)=-1 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=25 : fLegsZ(f)=-1
f=349 ;hurt base
fHeadF(f)=5 : fHeadX#(f)=0 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=0 : fBodyX#(f)=0 : fBodyY#(f)=-33 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=350 ;fall1
fHeadF(f)=18 : fHeadX#(f)=-36 : fHeadY#(f)=-15 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=35 : fBodyX#(f)=-7 : fBodyY#(f)=-1 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=1 : fLegsY#(f)=25 : fLegsZ(f)=1
f=351 ;head hold fall to knees
fHeadF(f)=0 : fHeadX#(f)=0 : fHeadY#(f)=-18 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=80 : fBodyX#(f)=-1 : fBodyY#(f)=-13 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=52 : fLegsZ(f)=-1
f=360 ;fallen1
fHeadF(f)=17 : fHeadX#(f)=-39 : fHeadY#(f)=10 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=35 : fBodyX#(f)=-10 : fBodyY#(f)=23 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=-5 : fLegsY#(f)=52 : fLegsZ(f)=1
f=370 ;dead1
fHeadF(f)=18 : fHeadX#(f)=-34 : fHeadY#(f)=41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=36 : fBodyX#(f)=3 : fBodyY#(f)=40 : fBodyZ(f)=0
fLegsF(f)=26 : fLegsX#(f)=-2 : fLegsY#(f)=40 : fLegsZ(f)=-1
f=371 ;dead2
fHeadF(f)=17 : fHeadX#(f)=-34 : fHeadY#(f)=41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=36 : fBodyX#(f)=3 : fBodyY#(f)=40 : fBodyZ(f)=0
fLegsF(f)=27 : fLegsX#(f)=-2 : fLegsY#(f)=40 : fLegsZ(f)=-1
f=372 ;dead3
fHeadF(f)=18 : fHeadX#(f)=-34 : fHeadY#(f)=39 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=36 : fBodyX#(f)=3 : fBodyY#(f)=39 : fBodyZ(f)=0
fLegsF(f)=28 : fLegsX#(f)=-2 : fLegsY#(f)=40 : fLegsZ(f)=-1
f=373 ;dead breathe
fHeadF(f)=17 : fHeadX#(f)=-33 : fHeadY#(f)=40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=36 : fBodyX#(f)=4 : fBodyY#(f)=40 : fBodyZ(f)=0
fLegsF(f)=26 : fLegsX#(f)=-2 : fLegsY#(f)=40 : fLegsZ(f)=-1
f=375 ;blinded dead1
fHeadF(f)=18 : fHeadX#(f)=-36 : fHeadY#(f)=40 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=81 : fBodyX#(f)=-1 : fBodyY#(f)=38 : fBodyZ(f)=0
fLegsF(f)=26 : fLegsX#(f)=-3 : fLegsY#(f)=37 : fLegsZ(f)=-1
f=376 ;blinded dead2
fHeadF(f)=17 : fHeadX#(f)=-36 : fHeadY#(f)=40 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=81 : fBodyX#(f)=-1 : fBodyY#(f)=38 : fBodyZ(f)=0
fLegsF(f)=27 : fLegsX#(f)=-3 : fLegsY#(f)=37 : fLegsZ(f)=-1
f=377 ;blinded dead3
fHeadF(f)=17 : fHeadX#(f)=-36 : fHeadY#(f)=40 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=81 : fBodyX#(f)=-1 : fBodyY#(f)=38 : fBodyZ(f)=0
fLegsF(f)=28 : fLegsX#(f)=-3 : fLegsY#(f)=37 : fLegsZ(f)=-1
f=378 ;blinded dead breathe
fHeadF(f)=17 : fHeadX#(f)=-35 : fHeadY#(f)=39 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=81 : fBodyX#(f)=0 : fBodyY#(f)=38 : fBodyZ(f)=0
fLegsF(f)=26 : fLegsX#(f)=-3 : fLegsY#(f)=37 : fLegsZ(f)=-1
;/////// CROUCHES & FIDDLES ///////////////
f=400 ;crouch1
fHeadF(f)=3 : fHeadX#(f)=-5 : fHeadY#(f)=-12 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=5 : fBodyX#(f)=-7 : fBodyY#(f)=-8 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=401 ;crouch2
fHeadF(f)=4 : fHeadX#(f)=9 : fHeadY#(f)=-9 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=3 : fBodyX#(f)=4 : fBodyY#(f)=6 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=402 ;crouch3
fHeadF(f)=3 : fHeadX#(f)=4 : fHeadY#(f)=-9 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=13 : fBodyX#(f)=0 : fBodyY#(f)=7 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=403 ;crouch4
fHeadF(f)=3 : fHeadX#(f)=1 : fHeadY#(f)=-13 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=2 : fBodyX#(f)=-2 : fBodyY#(f)=-8 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=404 ;crouch5
fHeadF(f)=4 : fHeadX#(f)=0 : fHeadY#(f)=-11 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=4 : fBodyX#(f)=-1 : fBodyY#(f)=-8 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=405 ;crouch6
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-13 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=0 : fBodyX#(f)=-2 : fBodyY#(f)=-8 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
;RING CLIMB
f=410 ;reach up
fHeadF(f)=0 : fHeadX#(f)=7 : fHeadY#(f)=-41 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=8 : fBodyX#(f)=1 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=7 : fLegsX#(f)=0 : fLegsY#(f)=24 : fLegsZ(f)=1
f=411 ;apron crouch
fHeadF(f)=0 : fHeadX#(f)=0 : fHeadY#(f)=-10 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-3 : fBodyY#(f)=-7 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=1
f=412 ;entering
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=5 : fBodyX#(f)=-3 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=24 : fLegsZ(f)=1
f=413 ;entered
fHeadF(f)=22 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=2 : fBodyX#(f)=-3 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=7 : fLegsX#(f)=0 : fLegsY#(f)=24 : fLegsZ(f)=1
;SPARES
f=420 ;apron stand declare
fHeadF(f)=0 : fHeadX#(f)=2 : fHeadY#(f)=-39 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=45 : fBodyX#(f)=-1 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
;/////// PINNING ///////////////
f=450 ;pinned1
fHeadF(f)=11 : fHeadX#(f)=-29 : fHeadY#(f)=44 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=38 : fBodyX#(f)=2 : fBodyY#(f)=47 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=0 : fLegsY#(f)=48 : fLegsZ(f)=-1
f=451 ;pinned2
fHeadF(f)=10 : fHeadX#(f)=-29 : fHeadY#(f)=44 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=38 : fBodyX#(f)=2 : fBodyY#(f)=47 : fBodyZ(f)=0
fLegsF(f)=24 : fLegsX#(f)=0 : fLegsY#(f)=47 : fLegsZ(f)=-1
f=460 ;kick out1
fHeadF(f)=10 : fHeadX#(f)=-28 : fHeadY#(f)=44 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=33 : fBodyX#(f)=3 : fBodyY#(f)=35 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=-1 : fLegsY#(f)=34 : fLegsZ(f)=1
f=461 ;kick out2
fHeadF(f)=10 : fHeadX#(f)=-28 : fHeadY#(f)=44 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=34 : fBodyX#(f)=-2 : fBodyY#(f)=35 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=-1 : fLegsY#(f)=34 : fLegsZ(f)=1
f=462 ;kick out3
fHeadF(f)=14 : fHeadX#(f)=-26 : fHeadY#(f)=26 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=32 : fBodyX#(f)=1 : fBodyY#(f)=41 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-1 : fLegsY#(f)=47 : fLegsZ(f)=1
f=463 ;kick out4
fHeadF(f)=14 : fHeadX#(f)=-26 : fHeadY#(f)=26 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=32 : fBodyX#(f)=1 : fBodyY#(f)=41 : fBodyZ(f)=0
fLegsF(f)=24 : fLegsX#(f)=-1 : fLegsY#(f)=47 : fLegsZ(f)=1
f=464 ;kick out5
fHeadF(f)=14 : fHeadX#(f)=-36 : fHeadY#(f)=45 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=31 : fBodyX#(f)=1 : fBodyY#(f)=44 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-1 : fLegsY#(f)=47 : fLegsZ(f)=1
f=465 ;kick out5
fHeadF(f)=14 : fHeadX#(f)=-36 : fHeadY#(f)=45 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=31 : fBodyX#(f)=1 : fBodyY#(f)=44 : fBodyZ(f)=0
fLegsF(f)=24 : fLegsX#(f)=-1 : fLegsY#(f)=47 : fLegsZ(f)=1
f=466 ;kick out5
fHeadF(f)=14 : fHeadX#(f)=-36 : fHeadY#(f)=45 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=31 : fBodyX#(f)=1 : fBodyY#(f)=44 : fBodyZ(f)=0
fLegsF(f)=28 : fLegsX#(f)=-1 : fLegsY#(f)=47 : fLegsZ(f)=1
;STANDARD PINS
f=470 ;pin1
fHeadF(f)=0 : fHeadX#(f)=3 : fHeadY#(f)=26 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=39 : fBodyX#(f)=1 : fBodyY#(f)=41 : fBodyZ(f)=0
fLegsF(f)=44 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=0
f=471 ;pin3
fHeadF(f)=20 : fHeadX#(f)=2 : fHeadY#(f)=25 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=39 : fBodyX#(f)=1 : fBodyY#(f)=41 : fBodyZ(f)=0
fLegsF(f)=44 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=0
f=472 ;pin4
fHeadF(f)=0 : fHeadX#(f)=3 : fHeadY#(f)=26 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=40 : fBodyX#(f)=1 : fBodyY#(f)=41 : fBodyZ(f)=0
fLegsF(f)=44 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=0
f=473 ;pin6
fHeadF(f)=20 : fHeadX#(f)=2 : fHeadY#(f)=25 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=40 : fBodyX#(f)=1 : fBodyY#(f)=41 : fBodyZ(f)=0
fLegsF(f)=44 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=0
f=474 ;pin11
fHeadF(f)=15 : fHeadX#(f)=21 : fHeadY#(f)=28 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=24 : fBodyX#(f)=-14 : fBodyY#(f)=28 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=-12 : fLegsY#(f)=30 : fLegsZ(f)=1
f=475 ;pin12
fHeadF(f)=15 : fHeadX#(f)=21 : fHeadY#(f)=28 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=26 : fBodyX#(f)=-14 : fBodyY#(f)=28 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=-12 : fLegsY#(f)=30 : fLegsZ(f)=1
f=476 ;pin14
fHeadF(f)=15 : fHeadX#(f)=10 : fHeadY#(f)=35 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-22 : fBodyY#(f)=40 : fBodyZ(f)=0
fLegsF(f)=29 : fLegsX#(f)=-23 : fLegsY#(f)=46 : fLegsZ(f)=1
f=477 ;pin
fHeadF(f)=0 : fHeadX#(f)=2 : fHeadY#(f)=26 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=41 : fBodyX#(f)=0 : fBodyY#(f)=42 : fBodyZ(f)=0
fLegsF(f)=44 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=0
f=478 ;pin
fHeadF(f)=22 : fHeadX#(f)=2 : fHeadY#(f)=26 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=41 : fBodyX#(f)=0 : fBodyY#(f)=42 : fBodyZ(f)=0
fLegsF(f)=44 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=0
;UNIQUE PINS
f=479 ;pin9
fHeadF(f)=0 : fHeadX#(f)=0 : fHeadY#(f)=16 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=5 : fBodyX#(f)=-3 : fBodyY#(f)=16 : fBodyZ(f)=0
fLegsF(f)=10 : fLegsX#(f)=0 : fLegsY#(f)=71 : fLegsZ(f)=1
f=480 ;pin10
fHeadF(f)=15 : fHeadX#(f)=0 : fHeadY#(f)=6 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=-15 : fBodyY#(f)=13 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=-27 : fLegsY#(f)=50 : fLegsZ(f)=-1
f=481 ;pin15
fHeadF(f)=15 : fHeadX#(f)=10 : fHeadY#(f)=35 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-22 : fBodyY#(f)=40 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=-23 : fLegsY#(f)=46 : fLegsZ(f)=1
f=482 ;pin16
fHeadF(f)=12 : fHeadX#(f)=-4 : fHeadY#(f)=47 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=34 : fBodyX#(f)=16 : fBodyY#(f)=32 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=16 : fLegsY#(f)=31 : fLegsZ(f)=1
f=483 ;pin7
fHeadF(f)=15 : fHeadX#(f)=10 : fHeadY#(f)=8 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=-5 : fBodyY#(f)=14 : fBodyZ(f)=0
fLegsF(f)=20 : fLegsX#(f)=-15 : fLegsY#(f)=53 : fLegsZ(f)=1
f=484 ;pin8
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-1 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=14 : fBodyX#(f)=-1 : fBodyY#(f)=2 : fBodyZ(f)=0
fLegsF(f)=10 : fLegsX#(f)=0 : fLegsY#(f)=59 : fLegsZ(f)=1
f=485 ;pin
fHeadF(f)=0 : fHeadX#(f)=2 : fHeadY#(f)=18 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=41 : fBodyX#(f)=0 : fBodyY#(f)=42 : fBodyZ(f)=0
fLegsF(f)=44 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=0
f=486 ;pin
fHeadF(f)=22 : fHeadX#(f)=2 : fHeadY#(f)=18 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=41 : fBodyX#(f)=0 : fBodyY#(f)=42 : fBodyZ(f)=0
fLegsF(f)=44 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=0
;REFEREE
f=490 ;kneel
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-13 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=1 : fBodyX#(f)=0 : fBodyY#(f)=2 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=491 ;arm raise
fHeadF(f)=6 : fHeadX#(f)=36 : fHeadY#(f)=18 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=46 : fBodyX#(f)=15 : fBodyY#(f)=15 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=492 ;arm land
fHeadF(f)=2 : fHeadX#(f)=27 : fHeadY#(f)=17 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=47 : fBodyX#(f)=15 : fBodyY#(f)=20 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=493 ;ask him!
fHeadF(f)=0 : fHeadX#(f)=27 : fHeadY#(f)=17 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=47 : fBodyX#(f)=15 : fBodyY#(f)=20 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=494 ;crouch declare1
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-12 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=45 : fBodyX#(f)=0 : fBodyY#(f)=-10 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=495 ;crouch declare2
fHeadF(f)=20 : fHeadX#(f)=1 : fHeadY#(f)=-12 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=45 : fBodyX#(f)=0 : fBodyY#(f)=-10 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=496 ;stand declare1
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=45 : fBodyX#(f)=-1 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=497 ;stand declare2
fHeadF(f)=20 : fHeadX#(f)=1 : fHeadY#(f)=-39 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=45 : fBodyX#(f)=-1 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=498 ;ask him! breathe
fHeadF(f)=0 : fHeadX#(f)=26 : fHeadY#(f)=18 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=47 : fBodyX#(f)=14 : fBodyY#(f)=20 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=499 ;stand declare breathe
fHeadF(f)=0 : fHeadX#(f)=2 : fHeadY#(f)=-39 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=45 : fBodyX#(f)=-1 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
;//////////// ITEMS ////////////////////////////
f=500 ;chair stood
fHeadF(f)=5 : fHeadX#(f)=-1 : fHeadY#(f)=-43 : fHeadZ(f)=-1 : fTalk(f)=1
fBodyF(f)=42 : fBodyX#(f)=-2 : fBodyY#(f)=-38 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=501 ;chair run1
fHeadF(f)=5 : fHeadX#(f)=0 : fHeadY#(f)=-42 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=42 : fBodyX#(f)=-2 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=502 ;chair run2
fHeadF(f)=5 : fHeadX#(f)=0 : fHeadY#(f)=-42 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=42 : fBodyX#(f)=-2 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=503 ;chair breathe
fHeadF(f)=5 : fHeadX#(f)=0 : fHeadY#(f)=-42 : fHeadZ(f)=-1 : fTalk(f)=1
fBodyF(f)=42 : fBodyX#(f)=-2 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=504 ;chair lunge
fHeadF(f)=5 : fHeadX#(f)=1 : fHeadY#(f)=-42 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=42 : fBodyX#(f)=0 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=25 : fLegsZ(f)=1
f=505 ;chair strike
fHeadF(f)=5 : fHeadX#(f)=5 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=43 : fBodyX#(f)=26 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=506 ;chair rest
fHeadF(f)=3 : fHeadX#(f)=-5 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=44 : fBodyX#(f)=5 : fBodyY#(f)=-2 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=507 ;chair crouch
fHeadF(f)=0 : fHeadX#(f)=0 : fHeadY#(f)=-11 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=44 : fBodyX#(f)=7 : fBodyY#(f)=25 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=508 ;chair ground strike
fHeadF(f)=4 : fHeadX#(f)=0 : fHeadY#(f)=-11 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=44 : fBodyX#(f)=7 : fBodyY#(f)=25 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=520 ;gun stood
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=51 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=521 ;gun run1
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=51 : fBodyX#(f)=-3 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=522 ;gun run2
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=51 : fBodyX#(f)=-3 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=523 ;gun breathe
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=51 : fBodyX#(f)=-3 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=524 ;gun lunge
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=51 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=525 ;gun shoot
fHeadF(f)=4 : fHeadX#(f)=1 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=52 : fBodyX#(f)=19 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=526 ;gun rest
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=51 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=527 ;gun crouch
fHeadF(f)=0 : fHeadX#(f)=2 : fHeadY#(f)=-13 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=51 : fBodyX#(f)=0 : fBodyY#(f)=-10 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=528 ;gun ground strike
fHeadF(f)=3 : fHeadX#(f)=10 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=48 : fBodyX#(f)=5 : fBodyY#(f)=-14 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=529 ;gun crouch shot
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-13 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=52 : fBodyX#(f)=20 : fBodyY#(f)=-10 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=530 ;mic stood
fHeadF(f)=0 : fHeadX#(f)=0 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=54 : fBodyX#(f)=0 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=531 ;mic run1
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=54 : fBodyX#(f)=0 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=532 ;mic run2
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=54 : fBodyX#(f)=0 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=533 ;mic breathe
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=54 : fBodyX#(f)=0 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=534 ;mic lunge
fHeadF(f)=3 : fHeadX#(f)=-2 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=57 : fBodyX#(f)=-5 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=-3 : fLegsY#(f)=25 : fLegsZ(f)=1
f=535 ;mic strike
fHeadF(f)=5 : fHeadX#(f)=4 : fHeadY#(f)=-37 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=58 : fBodyX#(f)=0 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=536 ;mic rest
fHeadF(f)=0 : fHeadX#(f)=7 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=59 : fBodyX#(f)=2 : fBodyY#(f)=-22 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=537 ;mic crouch
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-10 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=59 : fBodyX#(f)=4 : fBodyY#(f)=5 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=538 ;mic ground strike
fHeadF(f)=4 : fHeadX#(f)=10 : fHeadY#(f)=-10 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=59 : fBodyX#(f)=4 : fBodyY#(f)=5 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
;MIC EXTRAS
f=540 ;mic stood look
fHeadF(f)=25 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=54 : fBodyX#(f)=0 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=541 ;mic relaxed
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=55 : fBodyX#(f)=-5 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=542 ;mic relaxed look
fHeadF(f)=22 : fHeadX#(f)=-6 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=55 : fBodyX#(f)=-5 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=543 ;mic interview
fHeadF(f)=0 : fHeadX#(f)=1 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=56 : fBodyX#(f)=-1 : fBodyY#(f)=-23 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=544 ;mic interview look
fHeadF(f)=25 : fHeadX#(f)=1 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=56 : fBodyX#(f)=-1 : fBodyY#(f)=-23 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=545 ;mic relaxed breathe
fHeadF(f)=0 : fHeadX#(f)=-3 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=55 : fBodyX#(f)=-5 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=546 ;mic relaxed look breathe
fHeadF(f)=21 : fHeadX#(f)=-5 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=55 : fBodyX#(f)=-5 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
;WORLD BELT
f=550 ;belt1 stand (drag)
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=60 : fBodyX#(f)=-2 : fBodyY#(f)=-1 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=551 ;belt1 run1 (drag)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=60 : fBodyX#(f)=-2 : fBodyY#(f)=0 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=552 ;belt1 run2 (drag)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=60 : fBodyX#(f)=-2 : fBodyY#(f)=0 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=553 ;belt1 breathe (drag)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=60 : fBodyX#(f)=-2 : fBodyY#(f)=0 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=554 ;belt1 lunge
fHeadF(f)=3 : fHeadX#(f)=-3 : fHeadY#(f)=-43 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=62 : fBodyX#(f)=-6 : fBodyY#(f)=-31 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=-1 : fLegsY#(f)=25 : fLegsZ(f)=1
f=555 ;belt1 strike
fHeadF(f)=5 : fHeadX#(f)=5 : fHeadY#(f)=-40 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=63 : fBodyX#(f)=1 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=556 ;belt1 rest
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=60 : fBodyX#(f)=-2 : fBodyY#(f)=-1 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=557 ;belt1 crouch
fHeadF(f)=0 : fHeadX#(f)=0 : fHeadY#(f)=-16 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=62 : fBodyX#(f)=-3 : fBodyY#(f)=-5 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=51 : fLegsZ(f)=1
f=558 ;belt1 ground strike
fHeadF(f)=4 : fHeadX#(f)=0 : fHeadY#(f)=-16 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=60 : fBodyX#(f)=-1 : fBodyY#(f)=22 : fBodyZ(f)=0
fLegsF(f)=10 : fLegsX#(f)=0 : fLegsY#(f)=51 : fLegsZ(f)=-1
f=559 ;look at belt1
fHeadF(f)=23 : fHeadX#(f)=-3 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=62 : fBodyX#(f)=-5 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=560 ;belt1 stand (shoulder)
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=61 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=561 ;belt1 run1 (shoulder)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=61 : fBodyX#(f)=-2 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=562 ;belt1 run2 (shoulder)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=61 : fBodyX#(f)=-2 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=563 ;belt1 breathe (shoulder)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=61 : fBodyX#(f)=-2 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=570 ;belt1 stand (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-5 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=64 : fBodyX#(f)=-7 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=571 ;belt1 run1 (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=64 : fBodyX#(f)=-7 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=572 ;belt1 run2 (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=64 : fBodyX#(f)=-7 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=573 ;belt1 breathe (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=64 : fBodyX#(f)=-7 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=574 ;belt1 look (one arm raised)
fHeadF(f)=25 : fHeadX#(f)=-5 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=64 : fBodyX#(f)=-7 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=575 ;belt1 crouch celebrate (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-13 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=64 : fBodyX#(f)=-5 : fBodyY#(f)=-11 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=51 : fLegsZ(f)=-1
f=580 ;belt1 stand (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-5 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=65 : fBodyX#(f)=-6 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=581 ;belt1 run1 (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=65 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=582 ;belt1 run2 (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=65 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=583 ;belt1 breathe (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=65 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=584 ;belt1 look (two arms raised)
fHeadF(f)=25 : fHeadX#(f)=-5 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=65 : fBodyX#(f)=-6 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=585 ;belt1 crouch celebrate (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-13 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=65 : fBodyX#(f)=-4 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=51 : fLegsZ(f)=-1
;INTER BELT
f=590 ;belt2 stand (drag)
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=66 : fBodyX#(f)=-2 : fBodyY#(f)=-1 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=591 ;belt2 run1 (drag)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=66 : fBodyX#(f)=-2 : fBodyY#(f)=0 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=592 ;belt2 run2 (drag)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=66 : fBodyX#(f)=-2 : fBodyY#(f)=0 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=593 ;belt2 breathe (drag)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=66 : fBodyX#(f)=-2 : fBodyY#(f)=0 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=594 ;belt2 lunge
fHeadF(f)=3 : fHeadX#(f)=-3 : fHeadY#(f)=-43 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=68 : fBodyX#(f)=-6 : fBodyY#(f)=-31 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=-1 : fLegsY#(f)=25 : fLegsZ(f)=1
f=595 ;belt2 strike
fHeadF(f)=5 : fHeadX#(f)=5 : fHeadY#(f)=-40 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=69 : fBodyX#(f)=1 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=596 ;belt2 rest
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=66 : fBodyX#(f)=-2 : fBodyY#(f)=-1 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=597 ;belt2 crouch
fHeadF(f)=0 : fHeadX#(f)=0 : fHeadY#(f)=-16 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=68 : fBodyX#(f)=-3 : fBodyY#(f)=-5 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=51 : fLegsZ(f)=1
f=598 ;belt2 ground strike
fHeadF(f)=4 : fHeadX#(f)=0 : fHeadY#(f)=-16 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=66 : fBodyX#(f)=-1 : fBodyY#(f)=22 : fBodyZ(f)=0
fLegsF(f)=10 : fLegsX#(f)=0 : fLegsY#(f)=51 : fLegsZ(f)=-1
f=599 ;look at belt2
fHeadF(f)=23 : fHeadX#(f)=-3 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=68 : fBodyX#(f)=-5 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=600 ;belt2 stand (shoulder)
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=67 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=601 ;belt2 run1 (shoulder)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=67 : fBodyX#(f)=-2 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=602 ;belt2 run2 (shoulder)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=67 : fBodyX#(f)=-2 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=603 ;belt2 breathe (shoulder)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=67 : fBodyX#(f)=-2 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=610 ;belt2 stand (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-5 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=70 : fBodyX#(f)=-7 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=611 ;belt2 run1 (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=70 : fBodyX#(f)=-7 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=612 ;belt2 run2 (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=70 : fBodyX#(f)=-7 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=613 ;belt2 breathe (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=70 : fBodyX#(f)=-7 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=614 ;belt2 look (one arm raised)
fHeadF(f)=25 : fHeadX#(f)=-5 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=70 : fBodyX#(f)=-7 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=615 ;belt2 crouch celebrate (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-13 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=70 : fBodyX#(f)=-5 : fBodyY#(f)=-11 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=51 : fLegsZ(f)=-1
f=620 ;belt2 stand (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-5 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=71 : fBodyX#(f)=-6 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=621 ;belt2 run1 (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=71 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=622 ;belt2 run2 (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=71 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=623 ;belt2 breathe (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=71 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=624 ;belt2 look (two arms raised)
fHeadF(f)=25 : fHeadX#(f)=-5 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=71 : fBodyX#(f)=-6 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=625 ;belt2 crouch celebrate (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-13 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=71 : fBodyX#(f)=-4 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=51 : fLegsZ(f)=-1
;TAG TEAM BELT
f=630 ;belt3 stand (drag)
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=72 : fBodyX#(f)=-2 : fBodyY#(f)=-1 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=631 ;belt3 run1 (drag)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=72 : fBodyX#(f)=-2 : fBodyY#(f)=0 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=632 ;belt3 run2 (drag)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=72 : fBodyX#(f)=-2 : fBodyY#(f)=0 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=633 ;belt3 breathe (drag)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=72 : fBodyX#(f)=-2 : fBodyY#(f)=0 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=634 ;belt3 lunge
fHeadF(f)=3 : fHeadX#(f)=-3 : fHeadY#(f)=-43 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=74 : fBodyX#(f)=-6 : fBodyY#(f)=-31 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=-1 : fLegsY#(f)=25 : fLegsZ(f)=1
f=635 ;belt3 strike
fHeadF(f)=5 : fHeadX#(f)=5 : fHeadY#(f)=-40 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=75 : fBodyX#(f)=1 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=636 ;belt3 rest
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=72 : fBodyX#(f)=-2 : fBodyY#(f)=-1 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=637 ;belt3 crouch
fHeadF(f)=0 : fHeadX#(f)=0 : fHeadY#(f)=-16 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=74 : fBodyX#(f)=-3 : fBodyY#(f)=-5 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=51 : fLegsZ(f)=1
f=638 ;belt3 ground strike
fHeadF(f)=4 : fHeadX#(f)=0 : fHeadY#(f)=-16 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=72 : fBodyX#(f)=-1 : fBodyY#(f)=22 : fBodyZ(f)=0
fLegsF(f)=10 : fLegsX#(f)=0 : fLegsY#(f)=51 : fLegsZ(f)=-1
f=639 ;look at belt3
fHeadF(f)=23 : fHeadX#(f)=-3 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=74 : fBodyX#(f)=-5 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=640 ;belt3 stand (shoulder)
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=73 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=641 ;belt3 run1 (shoulder)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=73 : fBodyX#(f)=-2 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=642 ;belt3 run2 (shoulder)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=73 : fBodyX#(f)=-2 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=643 ;belt3 breathe (shoulder)
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=73 : fBodyX#(f)=-2 : fBodyY#(f)=-25 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=650 ;belt3 stand (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-5 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=76 : fBodyX#(f)=-7 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=651 ;belt3 run1 (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=76 : fBodyX#(f)=-7 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=652 ;belt3 run2 (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=76 : fBodyX#(f)=-7 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=653 ;belt3 breathe (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=76 : fBodyX#(f)=-7 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=654 ;belt3 look (one arm raised)
fHeadF(f)=25 : fHeadX#(f)=-5 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=76 : fBodyX#(f)=-7 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=655 ;belt3 crouch celebrate (one arm raised)
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-13 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=76 : fBodyX#(f)=-5 : fBodyY#(f)=-11 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=51 : fLegsZ(f)=-1
f=660 ;belt3 stand (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-5 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=77 : fBodyX#(f)=-6 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=661 ;belt3 run1 (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=77 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=662 ;belt3 run2 (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=77 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=663 ;belt3 breathe (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=77 : fBodyX#(f)=-6 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=664 ;belt3 look (two arms raised)
fHeadF(f)=25 : fHeadX#(f)=-5 : fHeadY#(f)=-38 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=77 : fBodyX#(f)=-6 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=665 ;belt3 crouch celebrate (two arms raised)
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-13 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=77 : fBodyX#(f)=-4 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=9 : fLegsX#(f)=0 : fLegsY#(f)=51 : fLegsZ(f)=-1
;more weapons
f=670 ;TNT Stood
fHeadF(f)=0 : fHeadX#(f)=9 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=78 : fBodyX#(f)=4 : fBodyY#(f)=-22 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=671 ;TNT Walk1
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=78 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=672 ;TNT Walk2
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=78 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=673 ;TNT breathe
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=78 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=674 ;TNT 
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=78 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=675 ;TNT
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=78 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=676 ;TNT 
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=78 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=677 ;TNT crouch
fHeadF(f)=4 : fHeadX#(f)=9 : fHeadY#(f)=-9 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=78 : fBodyX#(f)=4 : fBodyY#(f)=6 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=678 ;TNT 
fHeadF(f)=4 : fHeadX#(f)=9 : fHeadY#(f)=-9 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=78 : fBodyX#(f)=4 : fBodyY#(f)=6 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=680 ;Tacks Stood
fHeadF(f)=0 : fHeadX#(f)=9 : fHeadY#(f)=-37 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=79 : fBodyX#(f)=4 : fBodyY#(f)=-22 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=681 ;Tacks Walk1
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=79 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=682 ;Tacks Walk2
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=79 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=683 ;Tacks breathe
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=79 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=684 ;Tacks 
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=79 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=685 ;Tacks
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=79 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=686 ;Tacks 
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=79 : fBodyX#(f)=4 : fBodyY#(f)=-21 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=687 ;Tacks crouch
fHeadF(f)=4 : fHeadX#(f)=9 : fHeadY#(f)=-9 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=79 : fBodyX#(f)=4 : fBodyY#(f)=6 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=688 ;Tacks 
fHeadF(f)=4 : fHeadX#(f)=9 : fHeadY#(f)=-9 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=79 : fBodyX#(f)=4 : fBodyY#(f)=6 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=53 : fLegsZ(f)=-1
f=690 ;Bell Stood 
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-43 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=88 : fBodyX#(f)=-2 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=691 ;Bell Run1 
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-42 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=88 : fBodyX#(f)=-2 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=692 ;Bell Run2 
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-42 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=88 : fBodyX#(f)=-2 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=693 ;Bell Breathe 
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-42 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=88 : fBodyX#(f)=-2 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=694 ;Bell Lunge 
fHeadF(f)=1 : fHeadX#(f)=-2 : fHeadY#(f)=-42 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=88 : fBodyX#(f)=-2 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=-1 : fLegsY#(f)=26 : fLegsZ(f)=0
f=695 ;Bell Strike 
fHeadF(f)=5 : fHeadX#(f)=4 : fHeadY#(f)=-39 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=89 : fBodyX#(f)=-2 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=696 ;Bell Rest 
fHeadF(f)=1 : fHeadX#(f)=9 : fHeadY#(f)=-39 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=90 : fBodyX#(f)=5 : fBodyY#(f)=-15 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=697 ;Bell Crouch 
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-12 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=90 : fBodyX#(f)=7 : fBodyY#(f)=12 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=52 : fLegsZ(f)=-1
f=698 ;Bell Ground Strike 
fHeadF(f)=0 : fHeadX#(f)=10 : fHeadY#(f)=-12 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=90 : fBodyX#(f)=7 : fBodyY#(f)=12 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=52 : fLegsZ(f)=-1
;///////////// GRAPPLING //////////////////
f=700 ;grappler stood
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-42 : fHeadZ(f)=-1 : fTalk(f)=1
fBodyF(f)=17 : fBodyX#(f)=-4 : fBodyY#(f)=-37 : fBodyZ(f)=-1
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-2
f=701 ;grappler run1
fHeadF(f)=4 : fHeadX#(f)=1 : fHeadY#(f)=-41 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=-1
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-2
f=702 ;grappler run2
fHeadF(f)=4 : fHeadX#(f)=1 : fHeadY#(f)=-41 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=-1
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-2
f=703 ;grappler breathe
fHeadF(f)=4 : fHeadX#(f)=1 : fHeadY#(f)=-41 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-4 : fBodyY#(f)=-36 : fBodyZ(f)=-1
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-2
f=710 ;grapple victim stood
fHeadF(f)=20 : fHeadX#(f)=-3 : fHeadY#(f)=-40 : fHeadZ(f)=-2 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-2 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=711 ;grapple victim run1
fHeadF(f)=20 : fHeadX#(f)=-1 : fHeadY#(f)=-39 : fHeadZ(f)=-2 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-2 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=712 ;grapple victim run2
fHeadF(f)=20 : fHeadX#(f)=-1 : fHeadY#(f)=-39 : fHeadZ(f)=-2 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-2 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=713 ;grapple victim breathe
fHeadF(f)=20 : fHeadX#(f)=-1 : fHeadY#(f)=-39 : fHeadZ(f)=-2 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-2 : fBodyY#(f)=-35 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
;mmmmmmmmmmmmmmmm MOVE FRAMES mmmmmmmmmmmmmmmmmmmmmmmmmmmmmm
f=720 ;stood straight arms in front
fHeadF(f)=3 : fHeadX#(f)=0 : fHeadY#(f)=-44 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-1 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=721 ;stood straight arms in front raised
fHeadF(f)=3 : fHeadX#(f)=0 : fHeadY#(f)=-44 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=722 ;stood straight arms in front head back
fHeadF(f)=14 : fHeadX#(f)=-12 : fHeadY#(f)=-36 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-1 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=723 ;stood straight arms in front raised head back
fHeadF(f)=14 : fHeadX#(f)=-12 : fHeadY#(f)=-36 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=724 ;stood straight scrunch head down
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=-22 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=10 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=725 ;stood straight scrunch head up
fHeadF(f)=3 : fHeadX#(f)=19 : fHeadY#(f)=-33 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=10 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=726 ;stood straight reach down
fHeadF(f)=3 : fHeadX#(f)=21 : fHeadY#(f)=-29 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=10 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=727 ;stood straight reach down head down
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=-20 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=10 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=728 ;stood straight reach up
fHeadF(f)=3 : fHeadX#(f)=-10 : fHeadY#(f)=-41 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=729 ;stood straight reach up head back
fHeadF(f)=14 : fHeadX#(f)=-19 : fHeadY#(f)=-34 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=730 ;stood straight reach sky head back
fHeadF(f)=14 : fHeadX#(f)=-25 : fHeadY#(f)=-33 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=23 : fBodyX#(f)=-8 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=731 ;stood straight reach sky
fHeadF(f)=0 : fHeadX#(f)=-13 : fHeadY#(f)=-40 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=23 : fBodyX#(f)=-8 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=732 ;stood straight pencil
fHeadF(f)=3 : fHeadX#(f)=-1 : fHeadY#(f)=-45 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=733 ;stood straight pencil head back
fHeadF(f)=14 : fHeadX#(f)=-9 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=734 ;stood straight pencil look behind
fHeadF(f)=20 : fHeadX#(f)=-2 : fHeadY#(f)=-45 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=735 ;stood straight lean forward head down
fHeadF(f)=15 : fHeadX#(f)=26 : fHeadY#(f)=-23 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-4 : fBodyY#(f)=-15 : fBodyZ(f)=-1
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=736 ;stood straight lean forward head up
fHeadF(f)=4 : fHeadX#(f)=22 : fHeadY#(f)=-33 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-4 : fBodyY#(f)=-15 : fBodyZ(f)=-1
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=737 ;scissor arms in front
fHeadF(f)=3 : fHeadX#(f)=0 : fHeadY#(f)=-44 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-1 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=738 ;scissor arms in front raised
fHeadF(f)=3 : fHeadX#(f)=0 : fHeadY#(f)=-44 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=739 ;scissor arms in front head back
fHeadF(f)=14 : fHeadX#(f)=-12 : fHeadY#(f)=-36 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-1 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=740 ;scissor arms in front raised head back
fHeadF(f)=14 : fHeadX#(f)=-12 : fHeadY#(f)=-36 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=741 ;scissor scrunch head down
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=-22 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=10 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=742 ;scissor scrunch head up
fHeadF(f)=3 : fHeadX#(f)=19 : fHeadY#(f)=-33 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=10 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=743 ;scissor reach down
fHeadF(f)=3 : fHeadX#(f)=21 : fHeadY#(f)=-29 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=10 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=744 ;scissor reach down head down
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=-20 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=10 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=745 ;scissor reach up
fHeadF(f)=3 : fHeadX#(f)=-10 : fHeadY#(f)=-41 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=746 ;scissor reach up head back
fHeadF(f)=14 : fHeadX#(f)=-19 : fHeadY#(f)=-34 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=747 ;scissor reach sky head back
fHeadF(f)=14 : fHeadX#(f)=-25 : fHeadY#(f)=-33 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=23 : fBodyX#(f)=-8 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=748 ;scissor reach sky
fHeadF(f)=0 : fHeadX#(f)=-13 : fHeadY#(f)=-40 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=23 : fBodyX#(f)=-8 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=749 ;scissor pencil
fHeadF(f)=3 : fHeadX#(f)=-1 : fHeadY#(f)=-45 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=750 ;scissor pencil head back
fHeadF(f)=14 : fHeadX#(f)=-9 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=751 ;scissor pencil look behind
fHeadF(f)=20 : fHeadX#(f)=-2 : fHeadY#(f)=-45 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=752 ;scissor lean forward head down
fHeadF(f)=15 : fHeadX#(f)=26 : fHeadY#(f)=-23 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-4 : fBodyY#(f)=-15 : fBodyZ(f)=-1
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=753 ;scissor lean forward head up
fHeadF(f)=4 : fHeadX#(f)=22 : fHeadY#(f)=-33 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-4 : fBodyY#(f)=-15 : fBodyZ(f)=-1
fLegsF(f)=15 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=754 ;squat arms in front
fHeadF(f)=3 : fHeadX#(f)=0 : fHeadY#(f)=-44 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-1 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=755 ;squat arms in front raised
fHeadF(f)=3 : fHeadX#(f)=0 : fHeadY#(f)=-44 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=756 ;squat arms in front head back
fHeadF(f)=14 : fHeadX#(f)=-12 : fHeadY#(f)=-36 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-1 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=757 ;squat arms in front raised head back
fHeadF(f)=14 : fHeadX#(f)=-12 : fHeadY#(f)=-36 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=758 ;squat scrunch head down
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=-22 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=10 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=759 ;squat scrunch head up
fHeadF(f)=3 : fHeadX#(f)=19 : fHeadY#(f)=-33 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=10 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=760 ;squat reach down
fHeadF(f)=3 : fHeadX#(f)=21 : fHeadY#(f)=-29 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=10 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=761 ;squat reach down head down
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=-20 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=10 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=762 ;squat reach up
fHeadF(f)=3 : fHeadX#(f)=-10 : fHeadY#(f)=-41 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=763 ;squat reach up head back
fHeadF(f)=14 : fHeadX#(f)=-19 : fHeadY#(f)=-34 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=764 ;squat reach sky head back
fHeadF(f)=14 : fHeadX#(f)=-25 : fHeadY#(f)=-33 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=23 : fBodyX#(f)=-8 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=765 ;squat reach sky
fHeadF(f)=0 : fHeadX#(f)=-13 : fHeadY#(f)=-40 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=23 : fBodyX#(f)=-8 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=766 ;squat pencil
fHeadF(f)=3 : fHeadX#(f)=-1 : fHeadY#(f)=-45 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=767 ;squat pencil head back
fHeadF(f)=14 : fHeadX#(f)=-9 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=768 ;squat pencil look behind
fHeadF(f)=20 : fHeadX#(f)=-2 : fHeadY#(f)=-45 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=769 ;squat lean forward head down
fHeadF(f)=15 : fHeadX#(f)=26 : fHeadY#(f)=-23 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-4 : fBodyY#(f)=-15 : fBodyZ(f)=-1
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=770 ;squat lean forward head up
fHeadF(f)=4 : fHeadX#(f)=22 : fHeadY#(f)=-33 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-4 : fBodyY#(f)=-15 : fBodyZ(f)=-1
fLegsF(f)=20: fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=771 ;kneel arms in front
fHeadF(f)=3 : fHeadX#(f)=0 : fHeadY#(f)=-44 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-1 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=772 ;kneel arms in front raised
fHeadF(f)=3 : fHeadX#(f)=0 : fHeadY#(f)=-44 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=773 ;kneel arms in front head back
fHeadF(f)=14 : fHeadX#(f)=-12 : fHeadY#(f)=-36 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-1 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=774 ;kneel arms in front raised head back
fHeadF(f)=14 : fHeadX#(f)=-12 : fHeadY#(f)=-36 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=775 ;kneel scrunch head down
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=-22 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=10 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=776 ;kneel scrunch head up
fHeadF(f)=3 : fHeadX#(f)=19 : fHeadY#(f)=-33 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=10 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=777 ;kneel reach down
fHeadF(f)=3 : fHeadX#(f)=21 : fHeadY#(f)=-29 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=10 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=778 ;kneel reach down head down
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=-20 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=10 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=779 ;kneel reach up
fHeadF(f)=3 : fHeadX#(f)=-10 : fHeadY#(f)=-41 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=780 ;kneel reach up head back
fHeadF(f)=14 : fHeadX#(f)=-19 : fHeadY#(f)=-34 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=781 ;kneel reach sky head back
fHeadF(f)=14 : fHeadX#(f)=-25 : fHeadY#(f)=-33 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=23 : fBodyX#(f)=-8 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=782 ;kneel reach sky
fHeadF(f)=0 : fHeadX#(f)=-13 : fHeadY#(f)=-40 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=23 : fBodyX#(f)=-8 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=783 ;kneel pencil
fHeadF(f)=3 : fHeadX#(f)=-1 : fHeadY#(f)=-45 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=784 ;kneel pencil head back
fHeadF(f)=14 : fHeadX#(f)=-9 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=785 ;kneel pencil look behind
fHeadF(f)=20 : fHeadX#(f)=-2 : fHeadY#(f)=-45 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=786 ;kneel lean forward head down
fHeadF(f)=15 : fHeadX#(f)=26 : fHeadY#(f)=-23 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-4 : fBodyY#(f)=-15 : fBodyZ(f)=-1
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=787 ;kneel lean forward head up
fHeadF(f)=4 : fHeadX#(f)=22 : fHeadY#(f)=-33 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-4 : fBodyY#(f)=-15 : fBodyZ(f)=-1
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=788 ;crouch arms in front
fHeadF(f)=3 : fHeadX#(f)=0 : fHeadY#(f)=-44 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-1 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=789 ;crouch arms in front raised
fHeadF(f)=3 : fHeadX#(f)=0 : fHeadY#(f)=-44 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=790 ;crouch arms in front head back
fHeadF(f)=14 : fHeadX#(f)=-12 : fHeadY#(f)=-36 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-1 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=791 ;crouch arms in front raised head back
fHeadF(f)=14 : fHeadX#(f)=-12 : fHeadY#(f)=-36 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=792 ;crouch scrunch head down
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=-22 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=10 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=793 ;crouch scrunch head up
fHeadF(f)=3 : fHeadX#(f)=19 : fHeadY#(f)=-33 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=10 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=794 ;crouch reach down
fHeadF(f)=3 : fHeadX#(f)=21 : fHeadY#(f)=-29 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=10 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=795 ;crouch reach down head down
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=-20 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=10 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=796 ;crouch reach up
fHeadF(f)=3 : fHeadX#(f)=-10 : fHeadY#(f)=-41 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=797 ;crouch reach up head back
fHeadF(f)=14 : fHeadX#(f)=-19 : fHeadY#(f)=-34 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=798 ;crouch reach sky head back
fHeadF(f)=14 : fHeadX#(f)=-25 : fHeadY#(f)=-33 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=23 : fBodyX#(f)=-8 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=799 ;crouch reach sky
fHeadF(f)=0 : fHeadX#(f)=-13 : fHeadY#(f)=-40 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=23 : fBodyX#(f)=-8 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=800 ;crouch pencil
fHeadF(f)=3 : fHeadX#(f)=-1 : fHeadY#(f)=-45 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=801 ;crouch pencil head back
fHeadF(f)=14 : fHeadX#(f)=-9 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=802 ;crouch pencil look behind
fHeadF(f)=20 : fHeadX#(f)=-2 : fHeadY#(f)=-45 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=803 ;crouch lean forward head down
fHeadF(f)=15 : fHeadX#(f)=26 : fHeadY#(f)=-23 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-4 : fBodyY#(f)=-15 : fBodyZ(f)=-1
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=804 ;crouch lean forward head up
fHeadF(f)=4 : fHeadX#(f)=22 : fHeadY#(f)=-33 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-4 : fBodyY#(f)=-15 : fBodyZ(f)=-1
fLegsF(f)=22 : fLegsX#(f)=0 : fLegsY#(f)=27 : fLegsZ(f)=-1
f=805 ;sit arms in front
fHeadF(f)=3 : fHeadX#(f)=0 : fHeadY#(f)=-44 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-1 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=1
f=806 ;sit arms in front raised
fHeadF(f)=3 : fHeadX#(f)=0 : fHeadY#(f)=-44 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=1
f=807 ;sit arms in front head back
fHeadF(f)=14 : fHeadX#(f)=-12 : fHeadY#(f)=-36 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=-1 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=1
f=808 ;sit arms in front raised head back
fHeadF(f)=14 : fHeadX#(f)=-12 : fHeadY#(f)=-36 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=17 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=1
f=809 ;sit scrunch head down
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=-22 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=10 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=1
f=810 ;sit scrunch head up
fHeadF(f)=3 : fHeadX#(f)=19 : fHeadY#(f)=-33 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=10 : fBodyY#(f)=-30 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=1
f=811 ;sit reach down
fHeadF(f)=3 : fHeadX#(f)=21 : fHeadY#(f)=-29 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=10 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=1
f=812 ;sit reach down head down
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=-20 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=10 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=1
f=813 ;sit reach up
fHeadF(f)=3 : fHeadX#(f)=-10 : fHeadY#(f)=-41 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=1
f=814 ;sit reach up head back
fHeadF(f)=14 : fHeadX#(f)=-19 : fHeadY#(f)=-34 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=-3 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=1
f=815 ;sit reach sky head back
fHeadF(f)=14 : fHeadX#(f)=-25 : fHeadY#(f)=-33 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=23 : fBodyX#(f)=-8 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=1
f=816 ;sit reach sky
fHeadF(f)=0 : fHeadX#(f)=-13 : fHeadY#(f)=-40 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=23 : fBodyX#(f)=-8 : fBodyY#(f)=-39 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=1
f=817 ;sit pencil
fHeadF(f)=3 : fHeadX#(f)=-1 : fHeadY#(f)=-45 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=-1
f=818 ;sit pencil head back
fHeadF(f)=14 : fHeadX#(f)=-9 : fHeadY#(f)=-36 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=-1
f=819 ;sit pencil look behind
fHeadF(f)=20 : fHeadX#(f)=-2 : fHeadY#(f)=-45 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=37 : fBodyX#(f)=-2 : fBodyY#(f)=-26 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=-1
f=820 ;sit lean forward head down
fHeadF(f)=15 : fHeadX#(f)=26 : fHeadY#(f)=-23 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-4 : fBodyY#(f)=-15 : fBodyZ(f)=-1
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=1
f=821 ;sit lean forward head up
fHeadF(f)=4 : fHeadX#(f)=22 : fHeadY#(f)=-33 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=-4 : fBodyY#(f)=-15 : fBodyZ(f)=-1
fLegsF(f)=23 : fLegsX#(f)=-9 : fLegsY#(f)=-1 : fLegsZ(f)=1
f=822 ;lying back
fHeadF(f)=10 : fHeadX#(f)=-32 : fHeadY#(f)=29 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=31 : fBodyX#(f)=3 : fBodyY#(f)=28 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=823 ;lying back
fHeadF(f)=12 : fHeadX#(f)=-22 : fHeadY#(f)=43 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=31 : fBodyX#(f)=3 : fBodyY#(f)=28 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=824 ;lying back
fHeadF(f)=14 : fHeadX#(f)=-23 : fHeadY#(f)=11 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=32 : fBodyX#(f)=3 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=825 ;lying back
fHeadF(f)=3 : fHeadX#(f)=-12 : fHeadY#(f)=4 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=32 : fBodyX#(f)=3 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=826 ;lying back
fHeadF(f)=14 : fHeadX#(f)=-33 : fHeadY#(f)=42 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=33 : fBodyX#(f)=3 : fBodyY#(f)=29 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=827 ;lying back
fHeadF(f)=12 : fHeadX#(f)=-27 : fHeadY#(f)=52 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=34 : fBodyX#(f)=-2 : fBodyY#(f)=32 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=828 ;lying back
fHeadF(f)=14 : fHeadX#(f)=-33 : fHeadY#(f)=47 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=34 : fBodyX#(f)=-2 : fBodyY#(f)=32 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=829 ;lying back
fHeadF(f)=14 : fHeadX#(f)=-35 : fHeadY#(f)=31 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=38 : fBodyX#(f)=2 : fBodyY#(f)=31 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=830 ;lying back squat
fHeadF(f)=12 : fHeadX#(f)=-22 : fHeadY#(f)=43 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=31 : fBodyX#(f)=3 : fBodyY#(f)=28 : fBodyZ(f)=0
fLegsF(f)=24 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=831 ;lying back squat
fHeadF(f)=14 : fHeadX#(f)=-23 : fHeadY#(f)=11 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=32 : fBodyX#(f)=3 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=24 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=832 ;lying back squat
fHeadF(f)=3 : fHeadX#(f)=-12 : fHeadY#(f)=4 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=32 : fBodyX#(f)=3 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=24 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=833 ;lying back squat
fHeadF(f)=14 : fHeadX#(f)=-33 : fHeadY#(f)=42 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=33 : fBodyX#(f)=3 : fBodyY#(f)=29 : fBodyZ(f)=0
fLegsF(f)=24 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=834 ;lying back squat
fHeadF(f)=12 : fHeadX#(f)=-27 : fHeadY#(f)=52 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=34 : fBodyX#(f)=-2 : fBodyY#(f)=32 : fBodyZ(f)=0
fLegsF(f)=24 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=835 ;lying back squat
fHeadF(f)=14 : fHeadX#(f)=-33 : fHeadY#(f)=47 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=34 : fBodyX#(f)=-2 : fBodyY#(f)=32 : fBodyZ(f)=0
fLegsF(f)=24 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=836 ;lying back squat
fHeadF(f)=14 : fHeadX#(f)=-35 : fHeadY#(f)=31 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=38 : fBodyX#(f)=2 : fBodyY#(f)=31 : fBodyZ(f)=0
fLegsF(f)=24 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=837 ;lying back kneel
fHeadF(f)=10 : fHeadX#(f)=-32 : fHeadY#(f)=29 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=31 : fBodyX#(f)=3 : fBodyY#(f)=28 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=838 ;lying back kneel
fHeadF(f)=12 : fHeadX#(f)=-22 : fHeadY#(f)=43 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=31 : fBodyX#(f)=3 : fBodyY#(f)=28 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=839 ;lying back kneel
fHeadF(f)=14 : fHeadX#(f)=-23 : fHeadY#(f)=11 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=32 : fBodyX#(f)=3 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=840 ;lying back kneel
fHeadF(f)=3 : fHeadX#(f)=-12 : fHeadY#(f)=4 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=32 : fBodyX#(f)=3 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=841 ;lying back kneel
fHeadF(f)=14 : fHeadX#(f)=-33 : fHeadY#(f)=42 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=33 : fBodyX#(f)=3 : fBodyY#(f)=29 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=842 ;lying back kneel
fHeadF(f)=12 : fHeadX#(f)=-27 : fHeadY#(f)=52 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=34 : fBodyX#(f)=-2 : fBodyY#(f)=32 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=843 ;lying back kneel
fHeadF(f)=14 : fHeadX#(f)=-33 : fHeadY#(f)=47 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=34 : fBodyX#(f)=-2 : fBodyY#(f)=32 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=844 ;lying back kneel
fHeadF(f)=14 : fHeadX#(f)=-35 : fHeadY#(f)=31 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=38 : fBodyX#(f)=2 : fBodyY#(f)=31 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=845 ;lying back legs in air
fHeadF(f)=10 : fHeadX#(f)=-32 : fHeadY#(f)=29 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=31 : fBodyX#(f)=3 : fBodyY#(f)=28 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=7 : fLegsY#(f)=11 : fLegsZ(f)=1
f=846 ;lying back legs in air
fHeadF(f)=14 : fHeadX#(f)=-23 : fHeadY#(f)=11 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=32 : fBodyX#(f)=3 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=7 : fLegsY#(f)=11 : fLegsZ(f)=1
f=847 ;lying back legs in air
fHeadF(f)=3 : fHeadX#(f)=-12 : fHeadY#(f)=4 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=32 : fBodyX#(f)=3 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=7 : fLegsY#(f)=11 : fLegsZ(f)=1
f=848 ;lying back legs in air
fHeadF(f)=14 : fHeadX#(f)=-33 : fHeadY#(f)=42 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=33 : fBodyX#(f)=3 : fBodyY#(f)=29 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=7 : fLegsY#(f)=11 : fLegsZ(f)=1
f=849 ;lying back legs in air
fHeadF(f)=12 : fHeadX#(f)=-27 : fHeadY#(f)=52 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=34 : fBodyX#(f)=-2 : fBodyY#(f)=32 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=7 : fLegsY#(f)=11 : fLegsZ(f)=1
f=850 ;lying back legs in air
fHeadF(f)=14 : fHeadX#(f)=-33 : fHeadY#(f)=47 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=34 : fBodyX#(f)=-2 : fBodyY#(f)=32 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=7 : fLegsY#(f)=11 : fLegsZ(f)=1
f=851 ;lying back legs in air
fHeadF(f)=14 : fHeadX#(f)=-35 : fHeadY#(f)=31 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=38 : fBodyX#(f)=2 : fBodyY#(f)=31 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=7 : fLegsY#(f)=11 : fLegsZ(f)=-1
f=852 ;lying back bent in air
fHeadF(f)=10 : fHeadX#(f)=-32 : fHeadY#(f)=29 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=31 : fBodyX#(f)=3 : fBodyY#(f)=28 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=7 : fLegsY#(f)=31 : fLegsZ(f)=1
f=853 ;lying back bent in air
fHeadF(f)=12 : fHeadX#(f)=-22 : fHeadY#(f)=43 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=31 : fBodyX#(f)=3 : fBodyY#(f)=28 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=7 : fLegsY#(f)=31 : fLegsZ(f)=1
f=854 ;lying back bent in air
fHeadF(f)=14 : fHeadX#(f)=-23 : fHeadY#(f)=11 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=32 : fBodyX#(f)=3 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=7 : fLegsY#(f)=31 : fLegsZ(f)=1
f=855 ;lying back bent in air
fHeadF(f)=3 : fHeadX#(f)=-12 : fHeadY#(f)=4 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=32 : fBodyX#(f)=3 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=7 : fLegsY#(f)=31 : fLegsZ(f)=1
f=856 ;lying back bent in air
fHeadF(f)=14 : fHeadX#(f)=-33 : fHeadY#(f)=42 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=33 : fBodyX#(f)=3 : fBodyY#(f)=29 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=7 : fLegsY#(f)=31 : fLegsZ(f)=1
f=857 ;lying back bent in air
fHeadF(f)=12 : fHeadX#(f)=-27 : fHeadY#(f)=52 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=34 : fBodyX#(f)=-2 : fBodyY#(f)=32 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=7 : fLegsY#(f)=31 : fLegsZ(f)=1
f=858 ;lying back bent in air
fHeadF(f)=14 : fHeadX#(f)=-33 : fHeadY#(f)=47 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=34 : fBodyX#(f)=-2 : fBodyY#(f)=32 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=7 : fLegsY#(f)=31 : fLegsZ(f)=1
f=859 ;lying back bent in air
fHeadF(f)=14 : fHeadX#(f)=-35 : fHeadY#(f)=31 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=38 : fBodyX#(f)=2 : fBodyY#(f)=31 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=7 : fLegsY#(f)=31 : fLegsZ(f)=-1
f=860 ;lying back squat
fHeadF(f)=10 : fHeadX#(f)=-32 : fHeadY#(f)=29 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=31 : fBodyX#(f)=3 : fBodyY#(f)=28 : fBodyZ(f)=0
fLegsF(f)=24 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=861 ;legs straight lying front
fHeadF(f)=3 : fHeadX#(f)=20 : fHeadY#(f)=9 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=11 : fBodyY#(f)=12 : fBodyZ(f)=0
fLegsF(f)=29 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=862 ;legs straight lying front
fHeadF(f)=15 : fHeadX#(f)=26 : fHeadY#(f)=21 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=11 : fBodyY#(f)=12 : fBodyZ(f)=0
fLegsF(f)=29 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=863 ;legs straight lying front
fHeadF(f)=12 : fHeadX#(f)=11 : fHeadY#(f)=60 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=25 : fBodyX#(f)=-2 : fBodyY#(f)=31 : fBodyZ(f)=0
fLegsF(f)=29 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=864 ;legs straight lying front
fHeadF(f)=4 : fHeadX#(f)=25 : fHeadY#(f)=10 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=26 : fBodyX#(f)=-2 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=29 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=865 ;legs straight lying front
fHeadF(f)=15 : fHeadX#(f)=32 : fHeadY#(f)=21 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=26 : fBodyX#(f)=-2 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=29 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=866 ;legs straight lying front
fHeadF(f)=15 : fHeadX#(f)=29 : fHeadY#(f)=18 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=0 : fBodyY#(f)=24 : fBodyZ(f)=0
fLegsF(f)=29 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=867 ;legs straight lying front
fHeadF(f)=3 : fHeadX#(f)=28 : fHeadY#(f)=9 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=0 : fBodyY#(f)=24 : fBodyZ(f)=0
fLegsF(f)=29 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=868 ;legs straight lying front
fHeadF(f)=12 : fHeadX#(f)=8 : fHeadY#(f)=61 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=-5 : fBodyY#(f)=51 : fBodyZ(f)=0
fLegsF(f)=29 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=869 ;legs straight lying front
fHeadF(f)=15 : fHeadX#(f)=15 : fHeadY#(f)=61 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=-5 : fBodyY#(f)=51 : fBodyZ(f)=0
fLegsF(f)=29 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=870 ;legs straight lying front
fHeadF(f)=12 : fHeadX#(f)=-9 : fHeadY#(f)=75 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=28 : fBodyX#(f)=-9 : fBodyY#(f)=37 : fBodyZ(f)=0
fLegsF(f)=29 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=871 ;legs straight lying front
fHeadF(f)=12 : fHeadX#(f)=3 : fHeadY#(f)=73 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=25 : fBodyX#(f)=-9 : fBodyY#(f)=41 : fBodyZ(f)=0
fLegsF(f)=29 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=872 ;squat lying front
fHeadF(f)=3 : fHeadX#(f)=20 : fHeadY#(f)=9 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=11 : fBodyY#(f)=12 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=873 ;squat lying front
fHeadF(f)=15 : fHeadX#(f)=26 : fHeadY#(f)=21 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=11 : fBodyY#(f)=12 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=874 ;squat lying front
fHeadF(f)=12 : fHeadX#(f)=11 : fHeadY#(f)=60 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=25 : fBodyX#(f)=-2 : fBodyY#(f)=31 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=875 ;squat lying front
fHeadF(f)=4 : fHeadX#(f)=25 : fHeadY#(f)=10 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=26 : fBodyX#(f)=-2 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=876 ;squat lying front
fHeadF(f)=15 : fHeadX#(f)=32 : fHeadY#(f)=21 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=26 : fBodyX#(f)=-2 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=877 ;squat lying front
fHeadF(f)=15 : fHeadX#(f)=29 : fHeadY#(f)=18 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=0 : fBodyY#(f)=24 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=878 ;squat lying front
fHeadF(f)=3 : fHeadX#(f)=28 : fHeadY#(f)=9 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=0 : fBodyY#(f)=24 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=879 ;squat lying front
fHeadF(f)=12 : fHeadX#(f)=8 : fHeadY#(f)=61 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=-5 : fBodyY#(f)=51 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=880 ;squat lying front
fHeadF(f)=15 : fHeadX#(f)=15 : fHeadY#(f)=61 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=-5 : fBodyY#(f)=51 : fBodyZ(f)=0
fLegsF(f)=30 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=881 ;kneel lying front
fHeadF(f)=3 : fHeadX#(f)=20 : fHeadY#(f)=9 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=11 : fBodyY#(f)=12 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=882 ;kneel lying front
fHeadF(f)=15 : fHeadX#(f)=26 : fHeadY#(f)=21 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=11 : fBodyY#(f)=12 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=883 ;kneel lying front
fHeadF(f)=12 : fHeadX#(f)=11 : fHeadY#(f)=60 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=25 : fBodyX#(f)=-2 : fBodyY#(f)=31 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=884 ;kneel lying front
fHeadF(f)=4 : fHeadX#(f)=25 : fHeadY#(f)=10 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=26 : fBodyX#(f)=-2 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=885 ;kneel lying front
fHeadF(f)=15 : fHeadX#(f)=32 : fHeadY#(f)=21 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=26 : fBodyX#(f)=-2 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=886 ;kneel lying front
fHeadF(f)=15 : fHeadX#(f)=29 : fHeadY#(f)=18 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=0 : fBodyY#(f)=24 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=887 ;kneel lying front
fHeadF(f)=3 : fHeadX#(f)=28 : fHeadY#(f)=9 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=27 : fBodyX#(f)=0 : fBodyY#(f)=24 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=888 ;kneel lying front
fHeadF(f)=12 : fHeadX#(f)=8 : fHeadY#(f)=61 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=-5 : fBodyY#(f)=51 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=889 ;kneel lying front
fHeadF(f)=15 : fHeadX#(f)=15 : fHeadY#(f)=61 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=-5 : fBodyY#(f)=51 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=890 ;kneel lying front
fHeadF(f)=12 : fHeadX#(f)=-9 : fHeadY#(f)=75 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=28 : fBodyX#(f)=-9 : fBodyY#(f)=37 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=891 ;kneel lying front
fHeadF(f)=12 : fHeadX#(f)=3 : fHeadY#(f)=73 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=25 : fBodyX#(f)=-9 : fBodyY#(f)=41 : fBodyZ(f)=0
fLegsF(f)=31 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=0
f=892 ;upside down legs straight
fHeadF(f)=12 : fHeadX#(f)=10 : fHeadY#(f)=60 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=25 : fBodyX#(f)=-1 : fBodyY#(f)=30 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=1
f=893 ;upside down legs straight
fHeadF(f)=7 : fHeadX#(f)=17 : fHeadY#(f)=52 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=25 : fBodyX#(f)=-1 : fBodyY#(f)=30 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=1
f=894 ;upside down legs straight
fHeadF(f)=12 : fHeadX#(f)=1 : fHeadY#(f)=62 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=28 : fBodyX#(f)=1 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=0 : fLegsY#(f)=2 : fLegsZ(f)=1
f=895 ;upside down legs straight
fHeadF(f)=7 : fHeadX#(f)=12 : fHeadY#(f)=52 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=28 : fBodyX#(f)=1 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=1
f=896 ;upside down legs straight
fHeadF(f)=14 : fHeadX#(f)=-30 : fHeadY#(f)=41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=29 : fBodyX#(f)=-5 : fBodyY#(f)=23 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=1
f=897 ;upside down legs straight
fHeadF(f)=12 : fHeadX#(f)=-19 : fHeadY#(f)=48 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=29 : fBodyX#(f)=-5 : fBodyY#(f)=23 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=1
f=898 ;upside down legs straight
fHeadF(f)=12 : fHeadX#(f)=16 : fHeadY#(f)=58 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=2 : fBodyY#(f)=48 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=1
f=899 ;upside down legs straight
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=54 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=2 : fBodyY#(f)=48 : fBodyZ(f)=0
fLegsF(f)=32 : fLegsX#(f)=0 : fLegsY#(f)=0 : fLegsZ(f)=1
f=900 ;upside down squat
fHeadF(f)=12 : fHeadX#(f)=10 : fHeadY#(f)=60 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=25 : fBodyX#(f)=-1 : fBodyY#(f)=30 : fBodyZ(f)=0
fLegsF(f)=33 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=901 ;upside down squat
fHeadF(f)=7 : fHeadX#(f)=17 : fHeadY#(f)=52 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=25 : fBodyX#(f)=-1 : fBodyY#(f)=30 : fBodyZ(f)=0
fLegsF(f)=33 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=902 ;upside down squat
fHeadF(f)=12 : fHeadX#(f)=1 : fHeadY#(f)=62 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=28 : fBodyX#(f)=1 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=33 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=903 ;upside down squat
fHeadF(f)=7 : fHeadX#(f)=12 : fHeadY#(f)=52 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=28 : fBodyX#(f)=1 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=33 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=904 ;upside down squat
fHeadF(f)=14 : fHeadX#(f)=-30 : fHeadY#(f)=41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=29 : fBodyX#(f)=-5 : fBodyY#(f)=23 : fBodyZ(f)=0
fLegsF(f)=33 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=905 ;upside down squat
fHeadF(f)=12 : fHeadX#(f)=-19 : fHeadY#(f)=48 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=29 : fBodyX#(f)=-5 : fBodyY#(f)=23 : fBodyZ(f)=0
fLegsF(f)=33 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=906 ;upside down squat
fHeadF(f)=12 : fHeadX#(f)=16 : fHeadY#(f)=58 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=2 : fBodyY#(f)=48 : fBodyZ(f)=0
fLegsF(f)=33 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=907 ;upside down squat
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=54 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=2 : fBodyY#(f)=48 : fBodyZ(f)=0
fLegsF(f)=33 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=900 ;upside down kneel
fHeadF(f)=12 : fHeadX#(f)=10 : fHeadY#(f)=60 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=25 : fBodyX#(f)=-1 : fBodyY#(f)=30 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=901 ;upside down kneel
fHeadF(f)=7 : fHeadX#(f)=17 : fHeadY#(f)=52 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=25 : fBodyX#(f)=-1 : fBodyY#(f)=30 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=902 ;upside down kneel
fHeadF(f)=12 : fHeadX#(f)=1 : fHeadY#(f)=62 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=28 : fBodyX#(f)=1 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=903 ;upside down kneel
fHeadF(f)=7 : fHeadX#(f)=12 : fHeadY#(f)=52 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=28 : fBodyX#(f)=1 : fBodyY#(f)=26 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=904 ;upside down kneel
fHeadF(f)=14 : fHeadX#(f)=-30 : fHeadY#(f)=41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=29 : fBodyX#(f)=-5 : fBodyY#(f)=23 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=905 ;upside down kneel
fHeadF(f)=12 : fHeadX#(f)=-19 : fHeadY#(f)=48 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=29 : fBodyX#(f)=-5 : fBodyY#(f)=23 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=906 ;upside down kneel
fHeadF(f)=12 : fHeadX#(f)=16 : fHeadY#(f)=58 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=2 : fBodyY#(f)=48 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=907 ;upside down kneel
fHeadF(f)=15 : fHeadX#(f)=24 : fHeadY#(f)=54 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=30 : fBodyX#(f)=2 : fBodyY#(f)=48 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=0 : fLegsY#(f)=22 : fLegsZ(f)=1
f=908 ;bend over
fHeadF(f)=15 : fHeadX#(f)=40 : fHeadY#(f)=2 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=24 : fBodyX#(f)=3 : fBodyY#(f)=0 : fBodyZ(f)=0
fLegsF(f)=19 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=0
f=909 ;kneel over
fHeadF(f)=15 : fHeadX#(f)=40 : fHeadY#(f)=2 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=24 : fBodyX#(f)=3 : fBodyY#(f)=0 : fBodyZ(f)=0
fLegsF(f)=21 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=0
f=910 ;piledrive legs stright
fHeadF(f)=3 : fHeadX#(f)=8 : fHeadY#(f)=-15 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=7 : fBodyY#(f)=-10 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=0
f=911 ;piledrive legs stright
fHeadF(f)=15 : fHeadX#(f)=34 : fHeadY#(f)=7 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=19 : fBodyY#(f)=-1 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=0
f=912 ;piledrive legs stright
fHeadF(f)=3 : fHeadX#(f)=1 : fHeadY#(f)=-12 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=7 : fBodyY#(f)=-10 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=0
f=913 ;piledrive legs stright
fHeadF(f)=14 : fHeadX#(f)=-15 : fHeadY#(f)=-7 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=23 : fBodyX#(f)=2 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=23 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=0
f=914 ;piledrive legs bent
fHeadF(f)=3 : fHeadX#(f)=8 : fHeadY#(f)=-15 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=19 : fBodyX#(f)=7 : fBodyY#(f)=-10 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=0
f=915 ;piledrive legs bent
fHeadF(f)=15 : fHeadX#(f)=34 : fHeadY#(f)=7 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=20 : fBodyX#(f)=19 : fBodyY#(f)=-1 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=0
f=916 ;piledrive legs bent
fHeadF(f)=3 : fHeadX#(f)=1 : fHeadY#(f)=-12 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=22 : fBodyX#(f)=7 : fBodyY#(f)=-10 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=0
f=917 ;piledrive legs bent
fHeadF(f)=14 : fHeadX#(f)=-15 : fHeadY#(f)=-7 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=23 : fBodyX#(f)=2 : fBodyY#(f)=-12 : fBodyZ(f)=0
fLegsF(f)=25 : fLegsX#(f)=0 : fLegsY#(f)=28 : fLegsZ(f)=0
f=918 ;gorilla press hold
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-39 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=14 : fBodyX#(f)=-4 : fBodyY#(f)=-37 : fBodyZ(f)=-1
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=919 ;gorilla press lift
fHeadF(f)=0 : fHeadX#(f)=-4 : fHeadY#(f)=-39 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=15 : fBodyX#(f)=-4 : fBodyY#(f)=-37 : fBodyZ(f)=-1
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
;/////// SUBMISSIONS ///////////////////////////////
f=950 ;ground grab
fHeadF(f)=15 : fHeadX#(f)=30 : fHeadY#(f)=-19 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=15 : fBodyY#(f)=-12 : fBodyZ(f)=1
fLegsF(f)=3 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=951 ;ground grab run1
fHeadF(f)=15 : fHeadX#(f)=31 : fHeadY#(f)=-18 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=15 : fBodyY#(f)=-11 : fBodyZ(f)=1
fLegsF(f)=4 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=952 ;ground grab run2
fHeadF(f)=15 : fHeadX#(f)=31 : fHeadY#(f)=-18 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=15 : fBodyY#(f)=-11 : fBodyZ(f)=1
fLegsF(f)=5 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=953 ;ground grab breathe
fHeadF(f)=15 : fHeadX#(f)=31 : fHeadY#(f)=-18 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=21 : fBodyX#(f)=15 : fBodyY#(f)=-11 : fBodyZ(f)=1
fLegsF(f)=3 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=954 ;head grabbed
fHeadF(f)=14 : fHeadX#(f)=-25 : fHeadY#(f)=29 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=35 : fBodyX#(f)=3 : fBodyY#(f)=47 : fBodyZ(f)=-1
fLegsF(f)=26 : fLegsX#(f)=6 : fLegsY#(f)=40 : fLegsZ(f)=-1
f=955 ;head grabbed breathe
fHeadF(f)=14 : fHeadX#(f)=-24 : fHeadY#(f)=28 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=35 : fBodyX#(f)=3 : fBodyY#(f)=46 : fBodyZ(f)=-1
fLegsF(f)=26 : fLegsX#(f)=6 : fLegsY#(f)=40 : fLegsZ(f)=-1
f=956 ;legs grabbed
fHeadF(f)=14 : fHeadX#(f)=-32 : fHeadY#(f)=49 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=33 : fBodyX#(f)=3 : fBodyY#(f)=35 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=9 : fLegsY#(f)=33 : fLegsZ(f)=0
f=957 ;legs grabbed breathe
fHeadF(f)=14 : fHeadX#(f)=-31 : fHeadY#(f)=48 : fHeadZ(f)=-1 : fTalk(f)=0
fBodyF(f)=33 : fBodyX#(f)=4 : fBodyY#(f)=35 : fBodyZ(f)=0
fLegsF(f)=34 : fLegsX#(f)=9 : fLegsY#(f)=33 : fLegsZ(f)=0
;MORE WEAPONS 960
f=960 ;Cane stood
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=82 : fBodyX#(f)=-3 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=961 ;Cane run1
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=82 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=962 ;Cane run2
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=82 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=963 ;Cane breathe
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=82 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=964 ;Cane lunge
fHeadF(f)=5 : fHeadX#(f)=-2 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=82 : fBodyX#(f)=-3 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=24 : fLegsZ(f)=0
f=965 ;Cane strike
fHeadF(f)=3 : fHeadX#(f)=6 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=83 : fBodyX#(f)=21 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=966 ;Cane rest
fHeadF(f)=22 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=82 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=967 ;Cane crouch
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-16 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=82 : fBodyX#(f)=-3 : fBodyY#(f)=-11 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=52 : fLegsZ(f)=-1
f=968 ;Cane ground strike
fHeadF(f)=4 : fHeadX#(f)=-2 : fHeadY#(f)=-16 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=82 : fBodyX#(f)=-3 : fBodyY#(f)=-11 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=52 : fLegsZ(f)=-1
f=969 ;Cane lying ground strike
fHeadF(f)=4 : fHeadX#(f)=-2 : fHeadY#(f)=12 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=82 : fBodyX#(f)=-3 : fBodyY#(f)=15 : fBodyZ(f)=0
fLegsF(f)=26 : fLegsX#(f)=-10 : fLegsY#(f)=43 : fLegsZ(f)=-1
f=970 ;barbed 2x4 stood
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-42 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=84 : fBodyX#(f)=-3 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=971 ;barbed 2x4 run1
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=84 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=972 ;barbed 2x4 run2
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=84 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=973 ;barbed 2x4 breathe
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=84 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=974 ;barbed 2x4 lunge
fHeadF(f)=5 : fHeadX#(f)=-2 : fHeadY#(f)=-42 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=84 : fBodyX#(f)=-3 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=24 : fLegsZ(f)=0
f=975 ;barbed 2x4 strike
fHeadF(f)=3 : fHeadX#(f)=6 : fHeadY#(f)=-40 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=85 : fBodyX#(f)=21 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=976 ;barbed 2x4 rest
fHeadF(f)=22 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=84 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=977 ;barbed 2x4 crouch
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-16 : fHeadZ(f)=0 : fTalk(f)=1
fBodyF(f)=84 : fBodyX#(f)=-3 : fBodyY#(f)=-11 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=52 : fLegsZ(f)=-1
f=978 ;barbed 2x4 ground strike
fHeadF(f)=4 : fHeadX#(f)=-2 : fHeadY#(f)=-16 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=84 : fBodyX#(f)=-3 : fBodyY#(f)=-11 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=52 : fLegsZ(f)=-1
f=979 ;barbed 2x4 lying ground strike
fHeadF(f)=4 : fHeadX#(f)=-2 : fHeadY#(f)=12 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=84 : fBodyX#(f)=-3 : fBodyY#(f)=15 : fBodyZ(f)=0
fLegsF(f)=26 : fLegsX#(f)=-10 : fLegsY#(f)=43 : fLegsZ(f)=-1
f=980 ;hammer stood
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=86 : fBodyX#(f)=-3 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=981 ;hammer run1
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=86 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=982 ;hammer run2
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=86 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=2 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=983 ;hammer breathe
fHeadF(f)=0 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=86 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=984 ;hammer lunge
fHeadF(f)=5 : fHeadX#(f)=-2 : fHeadY#(f)=-42 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=86 : fBodyX#(f)=-3 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=6 : fLegsX#(f)=0 : fLegsY#(f)=24 : fLegsZ(f)=0
f=985 ;hammer strike
fHeadF(f)=3 : fHeadX#(f)=6 : fHeadY#(f)=-40 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=87 : fBodyX#(f)=21 : fBodyY#(f)=-37 : fBodyZ(f)=0
fLegsF(f)=1 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=986 ;hammer rest
fHeadF(f)=22 : fHeadX#(f)=-1 : fHeadY#(f)=-41 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=86 : fBodyX#(f)=-3 : fBodyY#(f)=-36 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=-1
f=987 ;hammer crouch
fHeadF(f)=0 : fHeadX#(f)=-2 : fHeadY#(f)=-16 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=86 : fBodyX#(f)=-3 : fBodyY#(f)=-11 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=52 : fLegsZ(f)=-1
f=988 ;hammer ground strike
fHeadF(f)=4 : fHeadX#(f)=-2 : fHeadY#(f)=-16 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=86 : fBodyX#(f)=-3 : fBodyY#(f)=-11 : fBodyZ(f)=0
fLegsF(f)=8 : fLegsX#(f)=0 : fLegsY#(f)=52 : fLegsZ(f)=-1
f=989 ;hammer lying ground strike
fHeadF(f)=4 : fHeadX#(f)=-2 : fHeadY#(f)=12 : fHeadZ(f)=0 : fTalk(f)=0
fBodyF(f)=86 : fBodyX#(f)=-3 : fBodyY#(f)=15 : fBodyZ(f)=0
fLegsF(f)=26 : fLegsX#(f)=-10 : fLegsY#(f)=43 : fLegsZ(f)=-1
;/////// GESTURES & TAUNTS ///////////////
f=1000 ;hands in tights! breathe
fHeadF(f)=2 : fHeadX#(f)=1 : fHeadY#(f)=-35 : fHeadZ(f)=1 : fTalk(f)=1
fBodyF(f)=18 : fBodyX#(f)=-2 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=1
f=1001 ;hands in tights! look
fHeadF(f)=22 : fHeadX#(f)=-2 : fHeadY#(f)=-35 : fHeadZ(f)=1 : fTalk(f)=0
fBodyF(f)=18 : fBodyX#(f)=-2 : fBodyY#(f)=-24 : fBodyZ(f)=0
fLegsF(f)=0 : fLegsX#(f)=0 : fLegsY#(f)=30 : fLegsZ(f)=1
;ffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffffff