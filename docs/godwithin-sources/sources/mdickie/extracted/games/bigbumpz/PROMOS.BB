;//////////////////////// BIG BUMPZ PROMO SCRIPTS //////////////////////////////////////
Function GetPromo()
 camtype=11
 For count=1 To no_actors
  pSpeaking(count)=0
 Next
 ;----------------------- OPENING PROMOS -----------------------------------------------
 ;1. Have i got it?
 If promo=1
  If promotim=>610 And promotim=<900
   actor=1 : InitActing(33)
   Outline("'Ladies and gentlemen, please be upstanding for the undisputed",400,535,0,0,0,255,255,255)
   Outline("champion of the wrestling world... "+charName$(pChar(actor))+"!!!'",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>310 And promotim=<600
   actor=1 : InitActing(31)
   Outline("'This incredible athlete will amaze us all with his",400,535,0,0,0,255,255,255)
   Outline("high-flying, death-defying, dare-devil moves!'",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<300
   actor=1 : InitActing(34)
   Outline("...on second thought, this could be a little too dangerous...",400,535,0,0,0,255,255,255)
   Outline("NO! A wrestler has to be courageous... LET'S GO!!!",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;2. You gotta see this
 If promo=2
  If promotim=>610 And promotim=<900
   actor=2 : InitActing(34)
   Outline("You jumped from the roof of your house?!",400,535,0,0,0,255,255,255)
   Outline("Get outta here, "+charName$(pChar(1))+"...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>310 And promotim=<600
   actor=1 : InitActing(30)
   Outline("I did! And i didn't just 'jump' either - i was",400,535,0,0,0,255,255,255)
   Outline("hitting all kinds of cool moves...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<300
   actor=2 : InitActing(31)
   Outline("Come on then, prove it! I bet you can't land",400,535,0,0,0,255,255,255)
   Outline("3 moves on me without killing yourself...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;3. streets at day
 If promo=3
  If promotim=>610 And promotim=<900
   actor=3 : InitActing(31)
   Outline("This is "+charName$(pChar(1))+"; the guy i was telling you about!",400,535,0,0,0,255,255,255)
   Outline("He throws himself around like those wrestlers on TV!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>310 And promotim=<600
   actor=2 : InitActing(33)
   Outline("You're a backyard wrestler? So what? There ain't no talent to",400,535,0,0,0,255,255,255)
   Outline("breaking your neck - any fool can do it...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<300
   actor=1 : InitActing(31)
   Outline("Yeah, but not 'any fool' can stand up and walk away afterwards!",400,535,0,0,0,255,255,255)
   Outline("I'll show you some decent bumps right here without hurting myself...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;4. you're fired!
 If promo=4
  If promotim=>710 And promotim=<1000
   actor=2 : InitActing(30)
   Outline(charName$(pChar(1))+"! Where the hell have you been?!",400,535,0,0,0,255,255,255)
   Outline("These boxes were meant to be packed this morning!!!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>410 And promotim=<700
   actor=2 : InitActing(33)
   Outline("Orders for 'Federation Wrestling' and 'Boxers Story' are",400,535,0,0,0,255,255,255)
   Outline("through the roof! We needed to keep up with the demand!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>310 And promotim=<400
   actor=2 : InitActing(31)
   Outline("YOU'RE FIRED!!!",400,550,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<300
   actor=1 : InitActing(32)
   Outline("WHAT?! Alright, i'm outta here... but let me finish out the day.",400,535,0,0,0,255,255,255)
   Outline("I'd be more than happy to 'deal with these boxes' before i go...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;5. wrestling's fake!
 If promo=5
  If promotim=>1060 And promotim=<1300
   actor=1 : InitActing(31)
   Outline("...and then once they watched me clean up the boxes,",400,535,0,0,0,255,255,255)
   Outline("the cops let me go with a caution...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>860 And promotim=<1050
   actor=2 : InitActing(32)
   Outline("Man, you sure know how to lose a job!",400,535,0,0,0,255,255,255)
   Outline("So what're you gonna do now? ",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>560 And promotim=<850
   actor=1 : InitActing(0)
   Outline("Isn't it obvious? I'm gonna train to be a wrestler! Federation Online",400,535,0,0,0,255,255,255)
   Outline("are holding tryouts in the city for their new TV show...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>260 And promotim=<550
   actor=3 : InitActing(31)
   Outline("'Train' to be a wrestler? That stuff's fake! There ain't no 'training'",400,535,0,0,0,255,255,255)
   Outline("involved - it's just a load of fat losers acting...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<250
   actor=1 : InitActing(33)
   Outline("Acting?! I think you'll find there's a bit more to it than that!",400,535,0,0,0,255,255,255)
   Outline("Watch this...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;6. the tryouts
 If promo=6
  If promotim=>460 And promotim=<550
   actor=2 : InitActing(34)
   Outline("NEXT!!!",400,550,0,0,0,255,255,255)
  EndIf
  If promotim=>360 And promotim=<450
   actor=1 : InitActing(9)
   Outline("It's me, "+charName$(pChar(1))+". I'm up next...",400,550,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<350
   actor=2 : InitActing(31)
   Outline("Alright, let's see what you've got. The standard has been",400,525,0,0,0,255,255,255)
   Outline("quite high today. If you can't show us at least "+target+"pts",400,550,0,0,0,255,255,255)
   Outline("then we're going to have to say goodbye. Please begin...",400,575,0,0,0,255,255,255)
  EndIf
 EndIf
 ;7. suicide
 If promo=7
  If promotim=>610 And promotim=<900
   actor=1 : InitActing(33)
   Outline("'You haven't got the right look for this business'?!",400,535,0,0,0,255,255,255)
   Outline("Whatever happened to TALENT?",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>310 And promotim=<600
   actor=1 : InitActing(32)
   Outline("I damn near broke my back giving them my best shot,",400,535,0,0,0,255,255,255)
   Outline("and they don't think i'm worth signing up?!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<300
   actor=1 : InitActing(30)
   Outline("I guess there's only one more jump to make: to my DEATH!",400,525,0,0,0,255,255,255)
   Outline("If i can't be a wrestler, after giving up so much, then i",400,550,0,0,0,255,255,255)
   Outline("don't wanna live any more. Maybe heaven will 'sign me up'...",400,575,0,0,0,255,255,255)
  EndIf
 EndIf
 ;8. grand entrance
 If promo=8
  If promotim=>560 And promotim=<850
   actor=2 : InitActing(31)
   Outline("Tonight Federation Online presents to you an exciting",400,535,0,0,0,255,255,255)
   Outline("new wrestler - the likes of which you have never seen!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>260 And promotim=<550
   actor=2 : InitActing(33)
   Outline("This human wrecking ball cares nothing for his own safety,",400,535,0,0,0,255,255,255)
   Outline("and seeks only to entertain you lucky fans...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<250
   actor=2 : InitActing(31)
   If promotim<100 And played=0
    If optCrowd=1 Then PlaySound sCrowd1
    chTheme=PlaySound(sSong) : optDisco=1 : played=1
   EndIf
   Outline("Ladies and gentlemen, let me introduce you to...",400,535,0,0,0,255,255,255)
   Outline(charName$(pChar(1))+"!!!",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;9. first match
 If promo=9
  If promotim=>610 And promotim=<900
   actor=2 : InitActing(31)
   Outline("OK, "+charName$(pChar(1))+", this is your first match. Don't worry;",400,535,0,0,0,255,255,255)
   Outline(charName$(pChar(3))+" is going to put you over...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>310 And promotim=<600
   actor=3 : InitActing(33)
   Outline("Smashing items is fine, but a live crowd wants to see you",400,535,0,0,0,255,255,255)
   Outline("hurt another wrestler as well. Tonight that's me!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<300
   actor=3 : InitActing(31)
   Outline("It's my job, so don't worry about me getting hurt.",400,535,0,0,0,255,255,255)
   Outline("You just try to include me in every move you make...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;10. no items!
 If promo=10
  If promotim=>910 And promotim=<1200
   actor=2 : InitActing(32)
   Outline("We've got a problem here, guys. People have been protesting",400,535,0,0,0,255,255,255)
   Outline("about the violent content in our shows nowadays...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>610 And promotim=<900
   actor=2 : InitActing(31)
   Outline(charName$(pChar(1))+", you're not going to like this, but we",400,535,0,0,0,255,255,255)
   Outline("can't let you use any items until this thing dies down...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>310 And promotim=<600
   actor=1 : InitActing(32)
   Outline("WHAT?! My whole act is based on taking bumps! I'll lose my heat!",400,535,0,0,0,255,255,255)
   Outline("Why are we pandering to those damn protesters?",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<300
   actor=3 : InitActing(33)
   Outline("Federation Online is on TV now - we have to be careful not to upset the",400,535,0,0,0,255,255,255)
   Outline("network. So what you can't use items? Welcome to the real world, kid...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;11. subdued entrance
 If promo=11
  If promotim=>910 And promotim=<1200
   actor=2 : InitActing(34)
   Outline("The TV network is still getting heat from the public, so still no items.",400,535,0,0,0,255,255,255)
   Outline("Looks like the fans figured that - the arena's only half full...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>610 And promotim=<900
   actor=1 : InitActing(33)
   Outline("Hmmm... Alright, but i've got an idea. When i made my debut the",400,535,0,0,0,255,255,255)
   Outline("fans were shocked that i jumped from the video screen, right?",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>460 And promotim=<600
   actor=3 : InitActing(31)
   Outline("Yeah, that was cool. Not many guys dare to do that...",400,550,0,0,0,255,255,255)
  EndIf
  If promotim=>160 And promotim=<450
   actor=1 : InitActing(32)
   Outline("So lets take the fight to the entrance way and i'll bump from there! Work with",400,535,0,0,0,255,255,255)
   Outline("me on this, "+charName$(pChar(3))+", and it should still be an exciting match...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<150
   actor=2 : InitActing(33)
   Outline("And hey, i'd be happy to take a ref bump if you need it...",400,550,0,0,0,255,255,255)
  EndIf
 EndIf
 ;12. Protesticide
 If promo=12
  If promotim=>1060 And promotim=<1200
   actor=2 : InitActing(9)
   Outline("BOO! Take Federation Online OFF-LINE!!! Down with TV violence!",400,550,0,0,0,255,255,255)
  EndIf
  If promotim=>910 And promotim=<1050
   actor=3 : InitActing(10)
   Outline("Hell no, we won't go, 'til we get this show OUT OF THE CITY!!!",400,550,0,0,0,255,255,255)
  EndIf
  If promotim=>610 And promotim=<900
   actor=1 : InitActing(32)
   Outline("Give us a break, guys. You're playing with people's careers here!",400,535,0,0,0,255,255,255)
   Outline("We already toned down our product - what more do you want???",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>460 And promotim=<600
   actor=3 : InitActing(9)
   Outline("BOO! Take Federation Online OFF-LINE!!! Down with TV violence!",400,550,0,0,0,255,255,255)
  EndIf
  If promotim=>310 And promotim=<450
   actor=2 : InitActing(10)
   Outline("Hell no, we won't go, 'til we get this show OUT OF THE CITY!!!",400,550,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<300
   actor=1 : InitActing(33)
   Outline("Alright, have it your way! If you won't listen to reason then",400,535,0,0,0,255,255,255)
   Outline("i'll just have to drive you out the only way i know how...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;13. hardcore match
 If promo=13
  If promotim=>610 And promotim=<900
   actor=2 : InitActing(31)
   Outline("Federation Online, its wrestlers, and its fans will be forever in",400,535,0,0,0,255,255,255)
   Outline("your debt for scaring off those annoying protesters! Thank you!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>310 And promotim=<600
   actor=3 : InitActing(31)
   Outline("You have restored order to our great show, and what better way",400,535,0,0,0,255,255,255)
   Outline("to celebrate than with a long-overdue HARDCORE match!!!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<300
   actor=1 : InitActing(34)
   Outline("Ha ha, that's great! Look at all these sweet, sweet items!",400,525,0,0,0,255,255,255)
   Outline("I feel like a demented kid in a demented candy store!",400,550,0,0,0,255,255,255)
   Outline("Let's give these fans a show they'll never forget...",400,575,0,0,0,255,255,255)
  EndIf
 EndIf
 ;14. roots
 If promo=14
  If promotim=>1210 And promotim=<1500
   actor=1 : InitActing(31)
   Outline("Have you heard? In just a few days i'm going to be wrestling in a",400,535,0,0,0,255,255,255)
   Outline("Championship match - in the Main Event of a pay-per-view no less!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>910 And promotim=<1200
   actor=2 : InitActing(33)
   Outline("Have i heard? It's all over the local newspapers! You're a celebrity",400,535,0,0,0,255,255,255)
   Outline("around here nowadays. And to think, it all started right here...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>610 And promotim=<900
   actor=2 : InitActing(31)
   Outline("Hey, since i've been there for you from the very beginning, tell me:",400,535,0,0,0,255,255,255)
   Outline("who's going to win the match? Is it you? Do you become champ?!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>310 And promotim=<600
   actor=1 : InitActing(33)
   Outline("I don't know yet! They haven't figured it out. I wouldn't tell you",400,535,0,0,0,255,255,255)
   Outline("if i did know anyway. Don't wanna spoil the surprise, do i?",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<300
   actor=1 : InitActing(31)
   Outline("But how'd you like to be the sparring partner for the #1 contender?",400,535,0,0,0,255,255,255)
   Outline("I could use some old time bumping to shake off these nerves...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;15. champion
 If promo=15
  If promotim=>1110 And promotim=<1400
   actor=2 : InitActing(31)
   Outline("Alright guys, this is the big one: the match that everyone in this",400,535,0,0,0,255,255,255)
   Outline("arena and everyone at home has paid to see. Let's make it great!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>810 And promotim=<1100
   actor=3 : InitActing(33)
   Outline("Yeah, yeah, forget about that. I wanna talk to this punk i've been",400,535,0,0,0,255,255,255)
   Outline("lumbered with. Let's not beat about the bush - i don't like you...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>510 And promotim=<800
   actor=3 : InitActing(31)
   Outline("You probably think this is the opportunity of a lifetime for you, huh?",400,535,0,0,0,255,255,255)
   Outline("It isn't. You're just another amateur for me to squash...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>160 And promotim=<500
   actor=3 : InitActing(33)
   Outline("I've been the champion of this promotion for almost a year - by WRESTLING.",400,525,0,0,0,255,255,255)
   Outline("Think i'm gonna put over some backyard stuntman that has to prostitute his",400,550,0,0,0,255,255,255)
   Outline("body to get over?! Forget it. You're here to make me look even better...",400,575,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<150
   actor=3 : InitActing(34)
   Outline("RING THE DAMN BELL!!!",400,550,0,0,0,255,255,255)
  EndIf
 EndIf
 ;----------------------- CLOSING PROMOS -----------------------------------------------
 ;100. Have i got it?
 If promo=100 And won=1
  If promotim=>50 And promotim=<350
   actor=1 : InitActing(32)
   Outline("YES! I did it! Just like on the Federation Online shows...",400,535,0,0,0,255,255,255)
   Outline("Can't wait to show the guys tomorrow!!!",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 If promo=100 And won=0
  If promotim=>50 And promotim=<350
   actor=1 : InitActing(0)
   Outline("DAMN! It's not as easy as it looks - and a hell of a lot more painful!",400,535,0,0,0,255,255,255)
   Outline("Ooh... aah... think i'll leave it to the professionals...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;101. You gotta see this!
 If promo=101 And won=1
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(32)
   Outline("WOW!!! You did it! Are you all right?!",400,535,0,0,0,255,255,255)
   Outline("Come on, let's try it somewhere else...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 If promo=101 And won=0
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(33)
   Outline("HA,HA,HA! You dragged me all the way over here to watch",400,535,0,0,0,255,255,255)
   Outline("you fall on your ass?! Wake up man, you're no wrestler...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;102. Not a backyard bum!
 If promo=102 And won=1
  If promotim=>50 And promotim=<350
   actor=1 : InitActing(34)
   Outline("How about that? Not one broken bone... DAMN!",400,535,0,0,0,255,255,255)
   Outline("I'm late for work! Gotta run...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 If promo=102 And won=0
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(32)
   Outline("Oh, i take it back! You're not a backyard loser, you're the",400,535,0,0,0,255,255,255)
   Outline("greatest wrestler of all time! Er... is he breathing?",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;103. You're fired!
 If promo=103 And won=1
  If promotim=>50 And promotim=<350
   actor=1 : InitActing(33)
   Outline("HA HA HA! Hey, i said i'd 'deal with the boxes' didn't i?",400,535,0,0,0,255,255,255)
   Outline("Have fun cleaning up this mess! I'm outta here...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 If promo=103 And won=0
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(30)
   Outline("For the love of God! It's not bad enough you ruin my day;",400,535,0,0,0,255,255,255)
   Outline("now i've got to call you an ambulance as well???",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;104. wrestling's fake!
 If promo=104 And won=1
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(32)
   Outline("Congratulations, man! That was your first public performance",400,525,0,0,0,255,255,255)
   Outline("and you pulled it off! Er, the manager didn't approve though",400,550,0,0,0,255,255,255)
   Outline("so let's get outta here... unless you wanna get arrested again?",400,575,0,0,0,255,255,255)
  EndIf
 EndIf
 If promo=104 And won=0
  If promotim=>50 And promotim=<350
   actor=3 : InitActing(33)
   Outline("I guess wrestlers are STUPID as well as being FAKERS!",400,535,0,0,0,255,255,255)
   Outline("You've had too much to drink, kid. Go home...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;105. tryouts!
 If promo=105 And won=1
  If promotim=>100 And promotim=<350
   actor=2 : InitActing(31)
   If promotim<250 Then ChannelPitch chSong,14000
   Outline("Congratulations, kid! That was a fine performance, but i'm afraid we",400,535,0,0,0,255,255,255)
   Outline("can't sign you up. You simply haven't got the right look for this business...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>10 And promotim=<90
   actor=2 : InitActing(34)
   Outline("NEXT!!!",400,550,0,0,0,255,255,255)
  EndIf
 EndIf
 If promo=105 And won=0
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(33)
   Outline("No, no, no! You were useless out there, kid. Damn time wasters!",400,535,0,0,0,255,255,255)
   Outline("And '"+charName$(pChar(1))+"'?! What the hell kinda name is that?",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;106. suicide!
 If promo=106 And won=1
  If promotim=>10 And promotim=<350
   actor=2 : InitActing(32)
   Outline("For the love of God!!! That was the most extreme bumping i've EVER seen!",400,525,0,0,0,255,255,255)
   Outline("A performance like that will sell out arenas all over the world!!!",400,550,0,0,0,255,255,255)
   Outline("Let's get you to a hospital, kid. You've got a busy year ahead...",400,575,0,0,0,255,255,255)
  EndIf
 EndIf
 If promo=106 And won=0
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(31)
   Outline("What the... ?!!! Well, that's a shame. I was just about to tell",400,535,0,0,0,255,255,255)
   Outline("him that we changed our minds and have a spot for him afterall...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;107. grand entrance
 If promo=107 And won=1
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(32)
   Outline("Great entrance, "+charName$(pChar(1))+"! I think we got you",400,535,0,0,0,255,255,255)
   Outline("over as a maniacal sadist! You'll be the talk of the business!",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 If promo=107 And won=0
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(34)
   Outline("Ooohhh, did i ever make a mistake. They didn't go for it, kid.",400,535,0,0,0,255,255,255)
   Outline("Get yourself backstage before they start throwing things...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;108. first match
 If promo=108 And won=1
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(31)
   Outline("Great first match! Did you enjoy it? Because the crowd did!",400,535,0,0,0,255,255,255)
   Outline(charName$(pChar(3))+" will be glad that the beating was worth it...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 If promo=108 And won=0
  If promotim=>50 And promotim=<350
   actor=3 : InitActing(32)
   Outline("C'mon, "+charName$(pChar(1))+"! How much easier did i have to make it?!",400,535,0,0,0,255,255,255)
   Outline("I put my body on the line for that amateur performance?!",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;109. no items!
 If promo=109 And won=1
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(31)
   Outline("The fans were a little bemused, but you put out a great performance",400,535,0,0,0,255,255,255)
   Outline("under the circumstances! Hopefully we'll be back to normal soon...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 If promo=109 And won=0
  If promotim=>50 And promotim=<350
   actor=3 : InitActing(33)
   Outline("I knew you were a one-hit wonder! The minute you have to WRESTLE",400,535,0,0,0,255,255,255)
   Outline("you're useless! If you can't work properly then get outta here...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;110. subdued entrance!
 If promo=110 And won=1
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(32)
   Outline("It worked - the fans loved it! That'll be the highlight of tonight's show!",400,535,0,0,0,255,255,255)
   Outline("You've got a great mind for this business, "+charName$(pChar(1))+"...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 If promo=110 And won=0
  If promotim=>50 And promotim=<350
   actor=3 : InitActing(0)
   If game=3 Then pHealth(3)=10
   Outline("Oh, fantastic. Great idea, "+charName$(pChar(1))+". It only worked the first",400,535,0,0,0,255,255,255)
   Outline("time because you used ITEMS! And... OW!... your moves hurt over here!",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;111. protesticide
 If promo=111 And won=1
  If promotim=>10 And promotim=<350
   actor=2 : InitActing(34)
   Outline("Ahem... er... yes, i think we've made our point here. Let's move on...",400,525,0,0,0,255,255,255)
   Outline("What else can we protest against? Student fees! Down with student",400,550,0,0,0,255,255,255)
   Outline("fees! Come on, to the University with haste...",400,575,0,0,0,255,255,255)
  EndIf
 EndIf
 If promo=111 And won=0
  If promotim=>50 And promotim=<350
   actor=3 : InitActing(33)
   Outline("Oh, what disgraceful behaviour! The mentality of these people is",400,535,0,0,0,255,255,255)
   Outline("worse than we feared - we'll have to protest longer and harder...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;112. hardcore!
 If promo=112 And won=1
  If promotim=>10 And promotim=<350
   actor=2 : InitActing(33)
   Outline("Great show, "+charName$(pChar(1))+"! Hey, i saved the best news 'til last:",400,525,0,0,0,255,255,255)
   Outline("When we go out live on pay-per-view next week, you're going to be in the",400,550,0,0,0,255,255,255)
   Outline("Main Event - fighting in a STEEL CAGE match for the World Championship!!!",400,575,0,0,0,255,255,255)
  EndIf
 EndIf
 If promo=112 And won=0
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(32)
   Outline("Hmmm, i guess those protests were a blessing in disguise. Your matches",400,535,0,0,0,255,255,255)
   Outline("last week were better - and they didn't cost so damn much!!!",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;113. roots
 If promo=113 And won=1
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(0)
   If game=3 Then pHealth(2)=10
   Outline("WOW! Your moves have come a long way since the last time we did that!",400,535,0,0,0,255,255,255)
   Outline("Kinda hurt this time though. But hey, the champ won't know what hit him...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 If promo=113 And won=0
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(30)
   Outline("Come on, man - we're not playing around anymore. If you wanna make an",400,535,0,0,0,255,255,255)
   Outline("impression on that match you're gonna have to hit some major moves...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;114. championship
 If promo=114 And won=1
  If promotim=>1810 And promotim=<1950
   actor=2 : InitActing(31)
   If optCrowd=1 And promotim=>1650 And promotim=<1652 Then PlaySound sCrowd1
   Outline("Ladies and gentlemen, the winner of this bout and NEW World Champion:",400,535,0,0,0,255,255,255)
   Outline("..."+charName$(pChar(1))+"!!!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>1660 And promotim=<1800
   actor=1 : InitActing(10)
   Outline("I WON???!!! I'M THE WORD CHAMPION???!!! YES!!!",400,550,0,0,0,255,255,255)
  EndIf
  If promotim=>1360 And promotim=<1650
   actor=3 : InitActing(32)
   Outline("Congratulations, kid. That was an incredible match! Sorry about what",400,535,0,0,0,255,255,255)
   Outline("i said before, i was... er... trying to get heel heat!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>1060 And promotim=<1350
   actor=3 : InitActing(30)
   Outline("No, that's not true. I'm afraid i assumed that you were just gonna kill",400,535,0,0,0,255,255,255)
   Outline("yourself - like all the other hardcore wrestlers they've thrown my way...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>710 And promotim=<1050
   actor=1 : InitActing(31)
   Outline("Thanks, that means a lot! Hey, the match wouldn't have worked without",400,525,0,0,0,255,255,255)
   Outline("you either. In fact, that little speech of yours made me so nervous",400,550,0,0,0,255,255,255)
   Outline("that i had more adrenaline running through my body than ever before!",400,575,0,0,0,255,255,255)
  EndIf
  If promotim=>410 And promotim=<700
   actor=3 : InitActing(31)
   Outline("Ha, ha! Hey, what're you doing talking to me?! The NEW champion",400,535,0,0,0,255,255,255)
   Outline("should be out there celebrating with the fans! Get outta here...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>5 And promotim=<400
   If game=3 Then camtype=15
   If optCrowd=1 And promotim=>390 And promotim=<392 Then PlaySound sCrowd1
   actor=1 : InitActing(9)
  EndIf
 EndIf
 If promo=114 And won=0
  If promotim>650 Then promotim=650
  If promotim=>360 And promotim=<650
   actor=3 : InitActing(31)
   Outline("Do you get it now, chump? They put an animal like you against",400,535,0,0,0,255,255,255)
   Outline("a wrestler like me and watch me PUT YOU DOWN!!!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>50 And promotim=<350
   actor=3 : InitActing(33)
   Outline("Tonight was the highlight of your miserable career. You can thank me",400,535,0,0,0,255,255,255)
   Outline("later, but for now just crawl backstage and leave me with my fans...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;----------------------- HOSPITAL PROMOS -----------------------------------------------
 ;200. good Verdict
 If promo=200 And storyHealth(slot)=>70
  If promotim=>860 And promotim=<1050
   actor=2 : InitActing(32)
   Outline("Ah, "+charName$(pChar(1))+", you're awake. We've been",400,535,0,0,0,255,255,255)
   Outline("looking after you for the past few days...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>560 And promotim=<850
   actor=2 : InitActing(32)
   Outline("You were in a very bad way when you came in here, but we've",400,535,0,0,0,255,255,255)
   Outline("managed to restore you to "+storyHealth(slot)+"% health!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>360 And promotim=<550
   actor=1 : InitActing(32)
   Outline(storyHealth(slot)+"%? That's great! Thank you!",400,535,0,0,0,255,255,255)
   Outline("Does this mean i can wrestle again?",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(32)
   Outline("You're very lucky to have pulled through so well. If you return to wrestling,",400,535,0,0,0,255,255,255)
   Outline("please tone down your act. We don't want to see you in here again...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;200. average Verdict
 If promo=200 And storyHealth(slot)>0 And storyHealth(slot)<70
  If promotim=>860 And promotim=<1050
   actor=2 : InitActing(32)
   Outline("Ah, "+charName$(pChar(1))+", you're awake. We've been",400,535,0,0,0,255,255,255)
   Outline("looking after you for the past few days...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>560 And promotim=<850
   actor=2 : InitActing(32)
   Outline("You were in a very bad way when you came in here, so we've",400,535,0,0,0,255,255,255)
   Outline("only managed to restore you to "+storyHealth(slot)+"% health...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>360 And promotim=<550
   actor=1 : InitActing(32)
   Outline(storyHealth(slot)+"%? Well that's not the end of the world is it?",400,535,0,0,0,255,255,255)
   Outline("I can still go back to wrestling, right?",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(32)
   Outline("I strongly advise you not to. One ugly match could cripple you, and",400,535,0,0,0,255,255,255)
   Outline("you'd be a shadow of your former self anyway. Give it some thought...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;200. bad Verdict
 If promo=200 And storyHealth(slot)=0
  If promotim=>860 And promotim=<1050
   actor=2 : InitActing(32)
   Outline("Ah, "+charName$(pChar(1))+", you're awake. We've been",400,535,0,0,0,255,255,255)
   Outline("looking after you for the past few days...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>560 And promotim=<850
   actor=2 : InitActing(32)
   Outline("I am truly sorry, but there's nothing we can do for you.",400,535,0,0,0,255,255,255)
   Outline("You are permanently paralysed. You may never walk again...",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>360 And promotim=<550
   actor=1 : InitActing(32)
   Outline("Paralysed?! Oh God! I'll never walk again?! I'll never perform",400,535,0,0,0,255,255,255)
   Outline("again?! C'mon, surely there's rehab or something? Please!",400,560,0,0,0,255,255,255)
  EndIf
  If promotim=>50 And promotim=<350
   actor=2 : InitActing(32)
   Outline("Your injuries are too severe! You're lucky to be alive. I'm",400,535,0,0,0,255,255,255)
   Outline("afraid you're wrestling career is as dead as your legs...",400,560,0,0,0,255,255,255)
  EndIf
 EndIf
 ;leave
 If promotim=<3
  If matchstate=2 Then camtype=3 : go=1 Else actor=1 : camfoc=1 : camtype=5
  If promo=200 Then go=1
 EndIf
End Function

;INITIAL ACTING CODE
Function InitActing(gesture)
 pSpeaking(actor)=1 : SetFont font3
 If pAnim(actor)=12 And gesture=>0 Then pAnim(actor)=13 : pAnimTim(actor)=0
 If pAnim(actor)=0 Then pState(actor)=gesture
End Function


   ;Outline("This is the first line of text! DO YOU HEAR ME?! The longest possible line!",400,510,0,0,0,255,255,255)
   ;Outline("Good, now listen up to the SECOND line of text!",400,535,0,0,0,255,255,255)
   ;Outline("This is the 3rd line of text! DO YOU HEAR ME?!",400,560,0,0,0,255,255,255)
   ;Outline("Good, now listen up to the last line of text...",400,585,0,0,0,255,255,255)

;//////////////////////////////// GET LEVEL CHARACTERISTICS //////////////////////////////////
Function GetLevel()
 ;1. backyard at night
 If level=1
  no_plays=1 : no_dummies=0 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot)
  stage=6 : optAtmos=2 : no_items=6 : itemSelection=0 : itemLayout=0
  promo=1 : target=1500 : challenge=0
 EndIf
 ;2. backyard at day
 If level=2
  no_plays=1 : no_dummies=1 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot) : pChar(2)=51
  stage=6 : optAtmos=0 : no_items=6 : itemSelection=0 : itemLayout=0
  promo=2 : target=0 : challenge=1
 EndIf
 ;3. streets at day
 If level=3
  no_plays=1 : no_dummies=2 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot) : pChar(2)=12 : pChar(3)=51
  stage=5 : optAtmos=1 : no_items=6 : itemSelection=0 : itemLayout=0
  promo=3 : target=1600 : challenge=2
 EndIf
 ;4. factory
 If level=4
  no_plays=1 : no_dummies=1 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot) : pChar(2)=52
  stage=10 : optAtmos=0 : no_items=10 : itemSelection=5 : itemLayout=1
  promo=4 : target=0 : challenge=3
 EndIf
 ;5. bar
 If level=5
  no_plays=1 : no_dummies=2 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot) : pChar(2)=51 : pChar(3)=55
  stage=8 : optAtmos=2 : no_items=6 : itemSelection=0 : itemLayout=0
  promo=5 : target=2000 : challenge=0
 EndIf
 ;6. tryouts
 If level=6
  no_plays=1 : no_dummies=1 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot) : pChar(2)=56
  stage=1 : optAtmos=0 : no_items=6 : itemSelection=0 : itemLayout=0
  promo=6 : target=2250 : challenge=0
 EndIf
 ;7. suicide
 If level=7
  no_plays=1 : no_dummies=1 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot) : pChar(2)=56
  stage=4 : optAtmos=0 : no_items=10 : itemSelection=0 : itemLayout=2
  promo=7 : target=1500 : challenge=4
 EndIf
 ;8. entrance
 If level=8
  no_plays=1 : no_dummies=1 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot) : pChar(2)=56
  stage=2 : optAtmos=2 : no_items=6 : itemSelection=0 : itemLayout=0
  promo=8 : target=2250 : challenge=0
 EndIf
 ;9. first match
 If level=9
  no_plays=1 : no_dummies=2 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot) : pChar(2)=14 : pChar(3)=3
  stage=1 : optAtmos=2 : no_items=6 : itemSelection=0 : itemLayout=0
  promo=9 : target=2500 : challenge=0
 EndIf
 ;10. no items!
 If level=10
  no_plays=1 : no_dummies=2 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot) : pChar(2)=14 : pChar(3)=8
  stage=1 : optAtmos=2 : no_items=0 : itemSelection=0 : itemLayout=0
  promo=10 : target=2500 : challenge=0
 EndIf
 ;11. subdued entrance
 If level=11
  no_plays=1 : no_dummies=2 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot) : pChar(2)=14 : pChar(3)=4
  stage=2 : optAtmos=1 : no_items=0 : itemSelection=0 : itemLayout=0
  promo=11 : target=2500 : challenge=0
 EndIf
 ;12. protesticide
 If level=12
  no_plays=1 : no_dummies=2 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot) : pChar(2)=53 : pChar(3)=54
  stage=4 : optAtmos=2 : no_items=10 : itemSelection=0 : itemLayout=2
  promo=12 : target=1000 : challenge=5
 EndIf
 ;13. hardcore match
 If level=13
  no_plays=1 : no_dummies=2 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot) : pChar(2)=56 : pChar(3)=1
  stage=1 : optAtmos=2 : no_items=13 : itemSelection=-2 : itemLayout=2
  promo=13 : target=2750 : challenge=0
 EndIf
 ;14. roots
 If level=14
  no_plays=1 : no_dummies=1 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot) : pChar(2)=51
  stage=6 : optAtmos=1 : no_items=6 : itemSelection=0 : itemLayout=0
  promo=14 : target=0 : challenge=6
 EndIf
 ;15. championship
 If level=15
  no_plays=1 : no_dummies=2 : no_humans=no_plays+no_dummies
  pChar(1)=storyChar(slot) : pChar(2)=14 : pChar(3)=7 : Champ=7 : ChampLine=1
  stage=3 : optAtmos=2 : no_items=6 : itemSelection=0 : itemLayout=0
  promo=15 : target=3000 : challenge=0
 EndIf
End Function