;//////////////////////////////////////////////////////////////////////////////
;------------------------ MUHAMMAD PROJECT: DISCOURSES ------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- ADDITIONAL DISCOURSES ----------------------------
;//////////////////////////////////////////////////////////////////////////////
Function AdditionalDiscourses() 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 101. CAPITAL PUNISHMENT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=101
  promoReference$="Surah 17:33"
  g=GetGender(charCriminal)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="Hey, what are you doing to that prisoner?"
   promoLineB$="Who are you to mete out such justice?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,1)
   promoLineA$="This animal killed my friend for no reason!"
   promoLineB$="It's only fair that "+Lower$(He$(g))+" suffers the same fate."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="Such a heinous crime does indeed invite revenge,"
   promoLineB$="and you are well within your rights to seek it."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="But don't you see that would be a HUMAN response?"
   promoLineB$="Allah implores you to appeal to a higher faculty!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="Mercy is best. That is nothing less than Allah shows"
   promoLineB$="you, so you should consider showing it to others."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="It may be difficult, but that's the point!"
   promoLineB$="It proves that you are the bigger man."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(1),promoActor(3),2,1)
   promoLineA$="I'm not thrilled about letting "+Lower$(Him$(g))+" live, but I suppose"
   promoLineB$="you're right. The cycle of violence has to end somewhere."
  EndIf
  If promoTim>2275 And promoTim<9975
   ChangeRelationship(charVictim,charCriminal,1)
   ChangeRelationship(charVictim,charJesus,1)
   ChangeRelationship(charCriminal,charJesus,1)
   ChangeRole(charVictim,2) : ChangeRole(charCriminal,2)
   promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 102. CAUGHT CARRYING A WEAPON ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=102
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  namer$=Lower$(weapName$(weapType(charPromoVariable(pChar(v)))))
  promoOptionA$="Yes, drop "+namer$+"." : promoOptionB$="No, it's mine!" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,-1)
   promoLineA$="Hey, "+charName$(charStar)+", stop where you are!"
   promoLineB$="What are you doing with that "+namer$+"?"
  EndIf
  If promoStage=0 And promoTim>350 And promoTim<650
   Speak(v,cyc,1,-1)
   promoLineA$="You've got no business handling things like that!"
   promoLineB$="Put it down immediately or there'll be trouble..."
  EndIf
  If promoStage=0 And promotim>650 Then camFoc=cyc
  If promoStage=0 And promoTim>675 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,2,-1)
   If promoEffect=0
    charAngerTim(pChar(v),pChar(cyc))=0
    pAgenda(v)=20 : pWeapFoc(v)=charPromoVariable(pChar(v))
    charMind(pChar(cyc))=charMind(pChar(cyc))-100
    promoEffect=1
   EndIf
   promoLineA$="That's right, step away from the "+namer$+" and"
   promoLineB$="perhaps we won't have to take this any further..."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,-1)
   If promoEffect=0
    pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
    charAngerTim(pChar(v),pChar(cyc))=1000
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    randy=Rnd(0,5)
    If randy=<1 And areaWarrant(gamLocation)<1 Then areaWarrant(gamLocation)=1
    If charPromoVariable(pChar(v))>0 Then pAgenda(v)=20 : pWeapFoc(v)=charPromoVariable(pChar(v))
    promoEffect=1
   EndIf
   promoLineA$="Well, you better know how to use it because"
   promoLineB$="I'm gonna beat on you until you give it up!"
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 103. CAUGHT OUT AT NIGHT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=103
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, sit down." : promoOptionB$="No, leave me alone!" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,-1)
   promoLineA$="Hey, "+charName$(charStar)+", stop where you are!"
   promoLineB$="What are you doing up at this hour?"
  EndIf
  If promoStage=0 And promoTim>350 And promoTim<650
   Speak(v,cyc,1,-1)
   promoLineA$="You've got no business snooping around at night!"
   promoLineB$="Sit down like the others before I PUT you down..."
  EndIf
  If promoStage=0 And promotim>650 Then camFoc=cyc
  If promoStage=0 And promoTim>675 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,-1)
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))-100
    charAngerTim(pChar(v),pChar(cyc))=0
    pAgenda(v)=0 : promoEffect=1
   EndIf
   promoLineA$="That's right, get down on the ground where you belong!"
   promoLineB$="And don't let me catch you up until the morning comes..."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,-1)
   If promoEffect=0
    pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
    charAngerTim(pChar(v),pChar(cyc))=1000
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    randy=Rnd(0,5)
    If randy=<1 And areaWarrant(gamLocation)<1 Then areaWarrant(gamLocation)=1
    promoEffect=1
   EndIf
   promoLineA$="Well, I do get bored on the graveyard shift!"
   promoLineB$="Tearing you apart will give me something to do..."
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 104. CAUGHT RESTING DURING THE DAY ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=104
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, get up." : promoOptionB$="No, leave me alone!" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,-1)
   promoLineA$="Hey, "+charName$(charStar)+", get to your feet this instant!"
   promoLineB$="Who said you could sit around during the day?"
  EndIf
  If promoStage=0 And promotim>325 Then camFoc=cyc
  If promoStage=0 And promoTim>350 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,-1)
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))-100
    charAngerTim(pChar(v),pChar(cyc))=0
    pAgenda(v)=0 : promoEffect=1
   EndIf
   promoLineA$="That's right, go and do some work for once!"
   promoLineB$="No wonder you animals never achieve anything..."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,-1)
   If promoEffect=0
    pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
    charAngerTim(pChar(v),pChar(cyc))=1000
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    randy=Rnd(0,5)
    If randy=<1 And areaWarrant(gamLocation)<1 Then areaWarrant(gamLocation)=1
    promoEffect=1
   EndIf
   promoLineA$="Sorry, did I make it sound like you had a choice?"
   promoLineB$="If you won't get up then I'll drag you up myself!"
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 105. CAUGHT STEALING AN ITEM ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=105
  promoReference$="Surah 5:39"
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  namer$=Lower$(weapName$(weapType(charPromoVariable(pChar(v)))))
  promoOptionA$="Yes, drop "+namer$+"." : promoOptionB$="No, it's mine!" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,-1)
   promoLineA$="Hey, "+charName$(charStar)+", I saw you steal that "+namer$+"!"
   promoLineB$="Put it down immediately or there'll be trouble..."
  EndIf
  If promoStage=0 And promotim>325 Then camFoc=cyc
  If promoStage=0 And promoTim>350 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,-1)
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))-100
    charAngerTim(pChar(v),pChar(cyc))=0
    pAgenda(v)=20 : pWeapFoc(v)=charPromoVariable(pChar(v))
    promoEffect=1
   EndIf
   promoLineA$="That's right, step away from the "+namer$+" and"
   promoLineB$="perhaps we won't have to take this any further..."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,-1)
   If promoEffect=0
    pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
    charAngerTim(pChar(v),pChar(cyc))=1000
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    randy=Rnd(0,5)
    If randy=2 And areaWarrant(gamLocation)<1 Then areaWarrant(gamLocation)=1 
    If randy=<1 And areaWarrant(gamLocation)<2 Then areaWarrant(gamLocation)=2
    If charPromoVariable(pChar(v))>0 Then pAgenda(v)=20 : pWeapFoc(v)=charPromoVariable(pChar(v))
    promoEffect=1
   EndIf
   promoLineA$="Well, it better be worth it because I'm"
   promoLineB$="gonna beat on you until you give it up!"
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 106. CAUGHT FIGHTING ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=106
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Hey, "+charName$(charStar)+", what's the problem here?"
   promoLineB$="If there's any fighting to do, I'll do it!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="All you animals have to worry about is the rules,"
   promoLineB$="so stop bickering before I really lose my temper!"
   If promoEffect=0
    charMind(charStar)=charMind(charStar)-100 
    ChangeRelationship(charStar,pChar(promoActor(2)),-1)
    promoEffect=1
   EndIf
  EndIf
  If promoTim>650 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 107. CAUGHT HITTING A GUARD ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=107
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Hey, "+charName$(charStar)+", you've got no business"
   promoLineB$="putting your hands on a member of the Quraysh!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="If you want to pick a fight with us, we'll make"
   promoLineB$="your life even more miserable than it is already!"
   If promoEffect=0
    charMind(charStar)=charMind(charStar)-100 
    ChangeRelationship(charStar,pChar(promoActor(2)),-1)
    promoEffect=1
   EndIf
  EndIf
  If promoTim>650 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 108. CAUGHT USING MAGIC ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=108
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Hey, "+charName$(charStar)+", what magic is this?!"
   promoLineB$="Stop it or we'll remove you from society..." 
   If promoEffect=0
    charMind(charStar)=charMind(charStar)-100 
    ChangeRelationship(charStar,pChar(promoActor(2)),-1)
    promoEffect=1
   EndIf
  EndIf
  If promoTim>325 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 109. WANTED WARNING ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=109
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Hey, "+charName$(charStar)+", get out of "+areaName$(gamLocation)+"!"
   If areaWarrant(gamLocation)=1 Then promoLineB$="You're wanted for disobeying the authorities..."
   If areaWarrant(gamLocation)=2 Then promoLineB$="You're wanted for stealing..."
   If areaWarrant(gamLocation)=3 Then promoLineB$="You're wanted for assault..."
   If areaWarrant(gamLocation)=4 Then promoLineB$="You're wanted for practising witchcraft..."
   If areaWarrant(gamLocation)=5 Then promoLineB$="You're wanted for murder..."
  EndIf
  If promoTim>325 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 110. ARRESTED ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=110
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$=charName$(charStar)+", you're under arrest for "+Lower$(textCrime$(areaWarrant(gamLocation)))+"!"
   promoLineB$="We'll see what a jury has to say about this..."
  EndIf
  If promoTim>325 And promoTim<9975 Then gamTrial=areaWarrant(gamLocation) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 111/112. TRIALS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=111 Or gamPromo=112
  promoReference$="Surah 21:61"
  If promoTim<325
   Speak(promoActor(3),promoActor(4),1,4)
   promoLineA$="See how the mighty Quraysh looks after you people!"
   promoLineB$="We've plucked TWO foul criminals from society."
   Repeat
    promoVariable=Rnd(1,5)
   Until promoVariable<>gamTrial
   If gamPromo=111 Then gamSentence=GetSentence(pChar(promoActor(2)),promoVariable)
   If gamPromo=112 Then gamSentence=GetSentence(pChar(promoActor(1)),gamTrial)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(5),2,5) 
   promoLineA$="As a further gesture of goodwill at this time, we"
   promoLineB$="are willing to release ONE of them back to you."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),promoActor(1),1,1)
   If promoTim>825 Then camFoc=promoActor(1) : pEyes(promoActor(1))=1
   promoLineA$="Who would you prefer? "+charName$(pChar(promoActor(1)))+","
   promoLineB$="who stands accused of "+Lower$(textCrime$(gamTrial))+"?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(3),promoActor(2),1,-1)
   If promoTim>1150 Then camFoc=promoActor(2) : pEyes(promoActor(2))=1
   promoLineA$="Or would you have us release "+charName$(pChar(promoActor(2)))+","
   promoLineB$="who stands accused of "+Lower$(textCrime$(promoVariable))+"?"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(4),promoActor(1),1,-1) : g=GetGender(pChar(promoActor(1)))
   If promoTim>1475 Then camFoc=promoActor(1) : pEyes(promoActor(1))=3
   promoLineA$="Release "+charName$(pChar(promoActor(1)))+"! "+His$(g)+" crimes are insignificant"
   promoLineB$="whereas "+charName$(pChar(promoActor(2)))+" is a menace to society."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(5),promoActor(2),1,-1) : g=GetGender(pChar(promoActor(2)))
   If promoTim>1800 Then camFoc=promoActor(2) : pEyes(promoActor(2))=3
   promoLineA$="No, release "+charName$(pChar(promoActor(2)))+" and execute "+charName$(pChar(promoActor(1)))+"!"
   promoLineB$="At least "+charName$(pChar(promoActor(2)))+" cares about "+Lower$(His$(g))+" people."
  EndIf
  If gamPromo=111 Then promoCrime=promoVariable : promoInnocent=promoActor(1) : promoGuilty=promoActor(2)
  If gamPromo=112 Then promoCrime=gamTrial : promoInnocent=promoActor(2) : promoGuilty=promoActor(1)
  pPromoStance(promoInnocent)=1 : pPromoStance(promoGuilty)=0
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(6),promoInnocent,1,-1)
   If promoTim>2125 Then camFoc=promoInnocent : pEyes(promoInnocent)=3
   promoLineA$="The deciding vote lies with me and I say "+charName$(pChar(promoInnocent))
   promoLineB$="should be freed! Leave "+charName$(pChar(promoGuilty))+" to rot in hell."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(3),promoInnocent,3,5)
   If promoTim>2450 Then camFoc=promoInnocent : pEyes(promoInnocent)=3
   promoLineA$="Very well, the people have spoken and it"
   promoLineB$="is "+charName$(pChar(promoInnocent))+" that will be returned to you."
   If promoTim>2500 And promoEffect=0 
    ProduceSound(0,sStab,22050,0.25)
    ProduceSound(0,sShuffle(Rnd(1,3)),0,0.25)
    promoEffect=1
   EndIf
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(3),promoGuilty,1,2) : g=GetGender(pChar(promoGuilty))
   If promoTim>2775 Then camFoc=promoGuilty : pEyes(promoGuilty)=1
   If gamSentence=0
    promoLineA$=charName$(pChar(promoGuilty))+" is to be imprisoned for the crime of"
    promoLineB$=Lower$(textCrime$(promoCrime))+"! Let "+Lower$(His$(g))+" plight be a lesson to you all..."
   EndIf
   If gamSentence=1
    promoLineA$=charName$(pChar(promoGuilty))+" will have "+Lower$(His$(g))+" left hand cut off"
    promoLineB$="so that "+Lower$(He$(g))+" can no longer work "+Lower$(His$(g))+" magic!"
    If promoTim>2800 And promoEffect=<1
     ProduceSound(0,sBlade,22050,1)
     LoseLimb(promoGuilty,8,-1) : promoEffect=2
    EndIf
   EndIf
   If gamSentence=2
    promoLineA$=charName$(pChar(promoGuilty))+" will have "+Lower$(His$(g))+" right hand cut off so that"
    promoLineB$=Lower$(He$(g))+" can never again commit the crime of "+Lower$(textCrime$(promoCrime))+"!"
    If promoTim>2800 And promoEffect=<1
     ProduceSound(0,sBlade,22050,1)
     LoseLimb(promoGuilty,21,-1) : promoEffect=2
    EndIf
   EndIf
   If gamSentence=3
    promoLineA$=charName$(pChar(promoGuilty))+" is to be crucified for the crime of"
    promoLineB$=Lower$(textCrime$(promoCrime))+"! Let "+Lower$(His$(g))+" demise be a lesson to you all..."
   EndIf
   If gamSentence=4
    promoLineA$=charName$(pChar(promoGuilty))+" will have "+Lower$(His$(g))+" eyes gouged out so that "+Lower$(He$(g))
    promoLineB$="can never again look upon the society "+Lower$(He$(g))+" spurned!"
    If promoTim>2800 And promoEffect=<1
     ProduceSound(0,sBlade,22050,1) : promoEffect=2
     LoseLimb(promoGuilty,45,-1) : LoseLimb(promoGuilty,46,-1)
    EndIf
   EndIf
  EndIf
  If promoTim>2950 And promoTim<9975 Then promoTim=9975
  promoPublic=1
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 113. MOVING MOUNTAINS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=113
  promoReference$="Surah 20:105"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,1) 
   promoLineA$="Don't you ever get tired? I'm exhausted"
   promoLineB$="traipsing up and down this hilly terrain!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$="What 'hilly terrain'? You mean these insignificant"
   promoLineB$="atoms that Allah sees fit to lay beneath your feet?"
   If promoTim>400 And promoEffect=0 Then pReachAgenda(promoActor(2))=25
   If promoTim>500 And promoEffect=0
    ProduceSound(0,sMiracle,22050,1)
    ChangeTerrain(pX#(promoActor(2)),pZ#(promoActor(2)),-0.2)
    pGravity#(promoActor(1))=0 : pGravity#(promoActor(2))=0
    promoEffect=1
   EndIf
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$="What happened to the landscape?! What kind of"
   promoLineB$="power is this that you can move mountains?!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,5) 
   promoLineA$="The illusion of the world is no different to the"
   promoLineB$="illusion of your body! It's all the same energy."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Don't let an illusion hinder your progress."
   promoLineB$="We must learn to use it to our advantage..."
  EndIf
  If promoTim>1625 And promoTim<9975 Then powerLearned(8)=1 : promoTim=9975
  If promoEffect=1 Then promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 114. RECOMMENDED TO THE JEWS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=114
  promoReference$="Surah 26:197"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),3,4)
   promoLineA$="Don't worry about your scuffles with "+charName$(charPilate)+"!"
   promoLineB$="A great many prophets have had to endure adversity."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),3,1)
   promoLineA$="Perhaps you should introduce yourself to the Jews"
   promoLineB$="of Medina? They are a God-fearing people like us."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),promoActor(2),3,5)
   promoLineA$="Indeed, it is from that fertile faith"
   promoLineB$="that our own beloved Christ was born!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),3,3)
   promoLineA$="Allah has imparted much to me about their divine"
   promoLineB$="history! It would be interesting to see for myself..."
  EndIf
  If promoTim>1300 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 115. RELUCTANT IMMIGRANT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=115
  g=GetGender(charJesus)
  promoReference$="Surah 10:39"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="Why don't you want to follow "+charName$(charJesus)+"?"
   promoLineB$="Surely you don't want to stay HERE?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$="I've heard all about that charismatic"
   promoLineB$="charlatan! I'm not going to be led astray."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),2,4)
   promoLineA$="But what has "+Lower$(He$(g))+" said that you disagree with?"
   promoLineB$="Every sentence "+Lower$(He$(g))+" utters is touched by genius!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$="I don't know what "+Lower$(He$(g))+" says. I deliberately"
   promoLineB$="avoid listening in case I'm caught in "+Lower$(His$(g))+" web!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(2),1,1)
   promoLineA$="That's no way to make a decision this important!"
   promoLineB$="Why not pay attention and make your own mind up?"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(1),promoActor(2),2,4)
   promoLineA$="There's nothing to lose! You'll either discover"
   promoLineB$="a prophet or know for sure that "+Lower$(He$(g))+" isn't one."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I suppose you're right. There's no harm in listening"
   promoLineB$="to a madman. It should be good for a laugh!"
  EndIf
  If promoTim>2275 And promoTim<9975
   ChangeRelationship(charStar,charSceptic,1)
   ChangeRole(charSceptic,2)
   promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 116. THE KID IS NOT MY SON ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=116
  promoReference$="Surah 19:19-22"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$=charName$(charStar)+", there's something I need to tell you."
   promoLineB$="After we were together, I found myself pregnant!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),3,-1)
   camFoc=promoActor(3) : pFoc(promoActor(3))=promoActor(1)
   g=GetGender(pChar(promoActor(3)))
   promoLineA$="Say hello to your "+Lower$(Son$(g))+", "+charName$(pChar(promoActor(3)))+"."
   promoLineB$="Congratulations, you're a "+Lower$(Mother$(GetGender(charStar)))+"!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),1,-1)
   If promoTim<825 Then pFoc(promoActor(1))=promoActor(3)
   promoLineA$="I haven't got time to raise a child!"
   promoLineB$="I'm supposed to be on a spiritual path now."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="You should have thought about that BEFORE you"
   promoLineB$="seduced me! You've got a family to support now..."
  EndIf
  If promoTim>1300 And promoTim<9975
   promoBlock(gamPromo)=250 : promoTim=9975
   If charSoul(charStar)>0 Then charSoul(charStar)=0
   charMind(charStar)=charMind(charStar)/2
  EndIf
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 117. DEMAND ITEM BACK ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=117
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  namer$=Lower$(weapName$(weapType(charPromoVariable(pChar(v)))))
  promoOptionA$="Yes, return "+namer$+"." : promoOptionB$="No, it's mine!" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,-1)
   promoLineA$="Hey, "+charName$(charStar)+", that's MY "+namer$+"!"
   promoLineB$="Give it back or I'll take it by force..."
  EndIf
  If promoStage=0 And promotim>325 Then camFoc=cyc
  If promoStage=0 And promoTim>350 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,-1)
   If promoEffect=0
    charAngerTim(pChar(v),pChar(cyc))=0
    charMind(pChar(cyc))=charMind(pChar(cyc))-100
    promoEffect=1
   EndIf
   promoLineA$="That's right, return what is mine!"
   promoLineB$="Find your own "+namer$+" in future..."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,-1)
   If promoEffect=0
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
    pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
    charAngerTim(pChar(v),pChar(cyc))=1000
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    randy=Rnd(0,5)
    If randy=<1 And charRole(pChar(v))=1 And areaWarrant(gamLocation)<2 Then areaWarrant(gamLocation)=2
    If randy=2 And charRole(pChar(v))=1 And areaWarrant(gamLocation)<1 Then areaWarrant(gamLocation)=1
    If charPromoVariable(pChar(v))>0 Then pAgenda(v)=20 : pWeapFoc(v)=charPromoVariable(pChar(v))
    promoEffect=1
   EndIf
   promoLineA$="Well, you better know how to use it because"
   promoLineB$="I'm gonna beat on you until you give it up!"
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 118. ASK FOR ITEM ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=118
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  namer$=Lower$(weapName$(weapType(charPromoVariable(pChar(v)))))
  promoOptionA$="Yes, give "+namer$+"." : promoOptionB$="No, get your own!" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,3,-1)
   promoLineA$="Hey, "+charName$(charStar)+", can I have that "+namer$+"?"
   promoLineB$="I could really use something like that!"
  EndIf
  If promoStage=0 And promotim>325 Then camFoc=cyc
  If promoStage=0 And promoTim>350 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,3,-1)
   If promoEffect=0
    ChangeRelationship(pChar(v),pChar(cyc),1)
    charMind(pChar(cyc))=charMind(pChar(cyc))-100   
    promoEffect=1
   EndIf
   promoLineA$="Thanks, that's very generous of you!"
   promoLineB$="I'll find a good use for this "+namer$+"..."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,-1)
   If promoEffect=0
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
    pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
    charAngerTim(pChar(v),pChar(cyc))=1000
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    randy=Rnd(0,5)
    If randy=<1 And charRole(pChar(v))=1 And areaWarrant(gamLocation)<1 Then areaWarrant(gamLocation)=1
    If charPromoVariable(pChar(v))>0 Then pAgenda(v)=20 : pWeapFoc(v)=charPromoVariable(pChar(v))
    promoEffect=1
   EndIf
   promoLineA$="Fine, then I'll just have to take it by force!"
   promoLineB$="You don't deserve to own it any more than me..."
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 119. OFFER ITEM ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=119
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  namer$=Lower$(weapName$(weapType(charPromoVariable(pChar(v)))))
  promoOptionA$="Yes, accept "+namer$+"!" : promoOptionB$="No thanks." 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,3,-1)
   promoLineA$="Hey, "+charName$(charStar)+", do you want this "+namer$+"?"
   promoLineB$="I don't have any use for it myself!"
  EndIf
  If promoStage=0 And promotim>325 Then camFoc=cyc
  If promoStage=0 And promoTim>350 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,3,-1)
   If promoEffect=0
    ChangeRelationship(pChar(v),pChar(cyc),1)
    charMind(pChar(cyc))=charMind(pChar(cyc))+100 
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-100  
    promoEffect=1
   EndIf
   promoLineA$="Consider it yours, my friend!"
   promoLineB$="I suspect you need it more than I do..."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,-1)
   If promoEffect=0
    pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
    charAngerTim(pChar(v),pChar(cyc))=100
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    promoEffect=1
   EndIf
   promoLineA$="What's wrong with my "+Lower$(weapName$(weapType(charPromoVariable(pChar(v)))))+"?"
   promoLineB$="I oughta beat you to death with it!"
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 120. THANKFUL FOR GIFT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=120
  cyc=promoActor(1) : v=promoActor(2)
  If promoTim<325
   Speak(v,cyc,3,-1)
   namer$=Lower$(weapName$(weapType(charPromoVariable(pChar(promoActor(2))))))
   promoLineA$="Thanks for this "+namer$+", "+charName$(charStar)+"!"
   promoLineB$="I'm sure it'll come in handy..."
   If promoEffect=0
    charAngerTim(pChar(v),pChar(cyc))=0
    ChangeRelationship(pChar(v),pChar(cyc),1)
    promoEffect=1
   EndIf
  EndIf
  If promoTim>325 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 121. REVENGE FOR FRIEND ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=121
  cyc=promoActor(1) : v=promoActor(2) 
  If promoTim<325
   Speak(v,cyc,1,-1)
   g=GetGender(charPromoVariable(pChar(promoActor(2))))
   promoLineA$="Hey, "+charName$(charStar)+", "+charName$(charPromoVariable(pChar(promoActor(2))))+" is a friend of mine! If you"
   promoLineB$="pick a fight with "+Him$(g)+" then you pick a fight with ME!"
   If promoEffect=0
    pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
    charAngerTim(pChar(v),pChar(cyc))=1000
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    promoEffect=1
   EndIf
  EndIf
  If promoTim>325 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 122. RESPONSE TO ATTACK ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=122
  cyc=promoActor(1) : v=promoActor(2) 
  If promoTim<325
   Speak(v,cyc,1,-1)
   promoLineA$="Hey, "+charName$(charStar)+", what's your problem?"
   promoLineB$="Touch me again and I'll kill you!"
  EndIf
  If promoTim>325 And promoTim<9975 Then ChangeRelationship(pChar(v),pChar(cyc),-1) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 123. TURN THE OTHER CHEEK ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=123
  promoReference$="Surah 25:63" 
  g=GetGender(charPromoVariable(pChar(promoActor(2))))
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$=charName$(charStar)+", I know "+charName$(charPromoVariable(pChar(promoActor(2))))+" hurt you"
   promoLineB$="but don't be so quick to retaliate!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="A problem cannot be solved with the same energy"
   promoLineB$="that created it. You can't fight fire with fire!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Anybody can lash out! You're supposed to be beyond that"
   promoLineB$="now. Patience is the water that can extinguish any fire."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="You should pity your enemies! Feel sorry for"
   promoLineB$="them because they're only hurting themselves."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="With every blow, they're clocking up more and"
   promoLineB$="more bad karma while yours is being worked off..."
  EndIf
  If promoTim>1625 And promoTim<9975 Then ChangeRelationship(charStar,pChar(promoActor(2)),1) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 124. NON-VIOLENCE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=124
  promoReference$="Surah 16:126-128" 
  g=GetGender(charPromoVariable(pChar(promoActor(2))))
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$=charName$(charStar)+", what hurts you so much that you"
   If charPromoVariable(pChar(promoActor(2)))=pChar(promoActor(2))
    promoLineB$="feel the need to hurt me to heal it?"
   Else
    promoLineB$="feel the need to hurt "+charName$(charPromoVariable(pChar(promoActor(2))))+" to heal it?"
   EndIf
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Can't you see that all attack is a cry for help?"
   promoLineB$="A person in control of life doesn't need to lash out!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="With every blow, you're condemning yourself to the"
   promoLineB$="life of an animal and denying your divine potential."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="If you understood that everything is connected,"
   promoLineB$="you would never harm yourself by harming others..."
  EndIf
  If promoTim>1300 And promoTim<9975 Then ChangeRelationship(charStar,pChar(promoActor(2)),1) : promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 125. VICTIM OF THEFT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=125
  promoReference$="Surah 12:75" 
  g=GetGender(charPromoVariable(pChar(promoActor(2))))
  v=charPlayer(charPromoVariable(pChar(promoActor(2))))
  namer$=Lower$(weapName$(weapType(pHolding(v))))
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$=charName$(charStar)+", don't worry about your stolen "+namer$+"!"
   promoLineB$="You possess something greater than that."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$=charName$(charPromoVariable(pChar(promoActor(2))))+" only stole it because "+Lower$(He$(g))+" NEEDS"
   promoLineB$="it! "+He$(g)+"'s like a baby crying for its milk."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="The first victim of a crime is the criminal "+Him$(g)+"self,"
   promoLineB$="so leave "+Him$(g)+" to make sense of "+Lower$(His$(g))+" pathetic existence..."
  EndIf
  If promoTim>975 And promoTim<9975 Then ChangeRelationship(charStar,pChar(promoActor(2)),1) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 126. CAUGHT STEALING ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=126
  promoReference$="Surah 5:39"
  namer$=Lower$(weapName$(weapType(charPromoVariable(pChar(promoActor(2))))))
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$=charName$(charStar)+", what are hoping to achieve"
   promoLineB$="by stealing that "+namer$+"?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,-1) : g=GetGender(charStar)
   promoLineA$="A thief never 'gains' anything - "+Lower$(He$(g))+" only robs"
   promoLineB$=Upper$(Him$(g))+"SELF of "+Lower$(His$(g))+" own dignity and self-respect!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1) : g=GetGender(charStar)
   promoLineA$="Only a pathetic animal seeks to 'gather' things."
   promoLineB$="A Godly "+Lower$(Man$(g))+" GIVES of what "+Lower$(He$(g))+" has in abundance."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="If you understood that everything is connected,"
   promoLineB$="you would help yourself by helping others..."
  EndIf
  If promoTim>1300 And promoTim<9975 Then ChangeRelationship(charStar,pChar(promoActor(2)),1) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 127. BENEFITS OF SIN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=127
  promoReference$="Surah 15:39"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I bet "+charName$(charJesus)+" told you that 'sin' is a bad thing,"
   promoLineB$="but it doesn't necessarily have to be that way."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$=He$(g)+" just doesn't want you to know how powerful it can"
   promoLineB$="make you! "+He$(g)+" wants to keep all the power for "+Lower$(Him$(g))+"self."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="If you build up enough negative energy and then meditate"
   promoLineB$="for a long time, you'll become more powerful than God!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="You'll be able to unleash the flames of hell and tear"
   promoLineB$="apart these pathetic people that get in your way..."
  EndIf
  If promoTim>1300 And promoTim<9975 Then ChangeRelationship(charStar,charSatan,1) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 128. DARK SIDE OF NOURISHMENT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=128
  promoReference$="Surah 15:39"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I see that "+charName$(charJesus)+" has taught you the secrets of"
   promoLineB$="'nourishment'? That can you serve you well."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="But I bet "+Lower$(He$(g))+" didn't tell you that you can"
   promoLineB$="eat ANYTHING once you've activated it!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="You don't have to sit there meditating."
   promoLineB$="Put any item to your lips and enjoy it!"
  EndIf
  If promoTim>975 And promoTim<9975 Then ChangeRelationship(charStar,charSatan,1) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 129. DARK SIDE OF MAGNETISM ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=129
  promoReference$="Surah 15:39"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I see that "+charName$(charJesus)+" has taught you the secrets of"
   promoLineB$="'magnetism'? That can you serve you well."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="But I bet "+Lower$(He$(g))+" didn't tell you that you can"
   promoLineB$="use it to draw possessions into your life!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="Why run around chasing material possessions"
   promoLineB$="when everything in the world can come to YOU?"
  EndIf
  If promoTim>975 And promoTim<9975 Then ChangeRelationship(charStar,charSatan,1) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 130. DARK SIDE OF WEIGHTLESSNESS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=130
  promoReference$="Surah 15:39"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I see that "+charName$(charJesus)+" has taught you the secrets of"
   promoLineB$="'weightlessness'? That can you serve you well."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="But I bet "+Lower$(He$(g))+" didn't tell you that you can"
   promoLineB$="use it to throw other people into the air!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="With that power at your finger tips, you can"
   promoLineB$="send away anybody that causes you trouble."
  EndIf
  If promoTim>975 And promoTim<9975 Then ChangeRelationship(charStar,charSatan,1) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 131. DARK SIDE OF SPEED ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=131
  promoReference$="Surah 15:39"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I see that "+charName$(charJesus)+" has taught you how to"
   promoLineB$="move quickly? That can you serve you well."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="But I bet "+Lower$(He$(g))+" didn't tell you that you can"
   promoLineB$="use it to move people wherever you wish!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="With that power at your finger tips, you can"
   promoLineB$="push away anybody that gets on your nerves."
  EndIf
  If promoTim>975 And promoTim<9975 Then ChangeRelationship(charStar,charSatan,1) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 132. DARK SIDE OF MANIFESTATION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=132
  promoReference$="Surah 15:39"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I see that "+charName$(charJesus)+" has taught you the secrets of"
   promoLineB$="'manifestation'? That can you serve you well."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="But I bet "+Lower$(He$(g))+" didn't tell you that you can"
   promoLineB$="use it to fire missiles out of your hand!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="You can bring more possessions into the world"
   promoLineB$="AND use them to hurt people from a distance!"
  EndIf
  If promoTim>975 And promoTim<9975 Then ChangeRelationship(charStar,charSatan,1) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 133. DARK SIDE OF STRENGTH ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=133
  promoReference$="Surah 15:39"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I see that "+charName$(charJesus)+" has taught you how to"
   promoLineB$="become strong? That can you serve you well."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="But I bet "+Lower$(He$(g))+" didn't tell you that you can"
   promoLineB$="use it to put your enemies on their knees!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="With one wave of the hand, you can use your"
   promoLineB$="powers to destroy people from a distance!"
  EndIf
  If promoTim>975 And promoTim<9975 Then ChangeRelationship(charStar,charSatan,1) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 135. THE DENIALS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=135
  ;intro
  promoReference$="Surah 85:8"
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="No, I don't know "+charName$(charJesus)+"!" : promoOptionB$="Yes, what of it?" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,-1) : g=GetGender(charJesus)
   promoLineA$="Hey, "+charName$(charStar)+", aren't you a Muslim like "+charName$(charJesus)+"?"
   promoLineB$="I've seen you following "+Lower$(His$(g))+" every move like a dog!"
  EndIf
  If promoStage=0 And promotim>325 Then camFoc=cyc
  If promoStage=0 And promoTim>350 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,2,3)
   If promoEffect=0
    ChangeRelationship(pChar(v),pChar(cyc),1)
    charAngerTim(pChar(v),pChar(cyc))=0
    charMind(pChar(cyc))=charMind(pChar(cyc))-100
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
    If charSoul(pChar(cyc))>0 Then charSoul(pChar(cyc))=0
    promoEffect=1
   EndIf
   promoLineA$="Oh, sorry, I must be thinking of someone else."
   promoLineB$="That charlatan brainwashed a lot of people..."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,5)
   If promoEffect=0
    For count=1 To no_plays
     If pChar(count)<>charStar And pChar(count)<>charJesus And charRole(pChar(count))<2
      pAgenda(count)=1 : pFoc(count)=cyc : pFocBlock(count)=1000
      charAngerTim(pChar(count),pChar(cyc))=1000
     EndIf
    Next
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    randy=Rnd(0,5)
    If randy=<1 And charRole(pChar(v))=1 And areaWarrant(gamLocation)<1 Then areaWarrant(gamLocation)=1
    If randy=2 And charRole(pChar(v))=1 And areaWarrant(gamLocation)<4 Then areaWarrant(gamLocation)=4
    promoEffect=1
   EndIf
   promoLineA$="You openly admit it?! Come over here everybody,"
   promoLineB$="I've found another one that deserves a beating!"
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
  promoPublic=1
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 136. CAUGHT PRAYING ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=136
  ;intro
  promoReference$="Surah 85:8"
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="No, I was just sleeping." : promoOptionB$="Yes, stop disturbing me!" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,-1)
   promoLineA$="Hey, "+charName$(charStar)+", what are you doing down there?"
   promoLineB$="Are you praying to the God of those Muslims?"
  EndIf
  If promoStage=0 And promotim>325 Then camFoc=cyc
  If promoStage=0 And promoTim>350 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,2,-1)
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))-100
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
    If charSoul(pChar(cyc))>0 Then charSoul(pChar(cyc))=0
    pAgenda(v)=0 : charAngerTim(pChar(v),pChar(cyc))=0
    promoEffect=1
   EndIf
   promoLineA$="Oh, sorry - I didn't mean to disturb you."
   promoLineB$="I thought you had joined that crazy cult!"
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,-1)
   If promoEffect=0
    pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
    charAngerTim(pChar(v),pChar(cyc))=1000
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    randy=Rnd(0,5)
    If randy=<1 And charRole(pChar(v))=1 And areaWarrant(gamLocation)<1 Then areaWarrant(gamLocation)=1
    promoEffect=1
   EndIf
   promoLineA$="Well I'm on a mission to stamp that movement out!"
   promoLineB$="I might as well stamp on you while you're down there..."
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 137. DRESSED AS MUSLIM ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=137
  ;intro
  promoReference$="Surah 85:8"
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="No, I just like the outfit!" : promoOptionB$="Yes, what of it?" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,-1)
   promoLineA$="Hey, "+charName$(charStar)+", why are you dressed like that?"
   promoLineB$="You look like one of those self-righteous Muslims!"
  EndIf
  If promoStage=0 And promotim>325 Then camFoc=cyc
  If promoStage=0 And promoTim>350 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,2,-1)
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))-100
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
    If charSoul(pChar(cyc))>0 Then charSoul(pChar(cyc))=0
    pAgenda(v)=0 : charAngerTim(pChar(v),pChar(cyc))=0
    promoEffect=1
   EndIf
   promoLineA$="Haha, you can wear what you want I suppose!"
   promoLineB$="You might attract some unwanted attention though..."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,-1)
   If promoEffect=0
    pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
    charAngerTim(pChar(v),pChar(cyc))=1000
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    randy=Rnd(0,5)
    If randy=<1 And charRole(pChar(v))=1 And areaWarrant(gamLocation)<1 Then areaWarrant(gamLocation)=1
    promoEffect=1
   EndIf
   promoLineA$="Well I suppose the good thing about white is that"
   promoLineB$="it'll show up all the bruises I'm gonna give you!"
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 138. THANKED FOR HEALING LIMB ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=138
  cyc=promoActor(1) : v=promoActor(2)
  limb=charPromoVariable(pChar(v))
  If promoTim<325
   Speak(v,cyc,3,4)
   promoLineA$="Thanks for restoring my "+DescribeLimb$(limb)+", "+charName$(charStar)+"!"
   promoLineB$="I finally feel like a whole person again..."
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))+100 
    charSoul(pChar(cyc))=charSoul(pChar(cyc))+100
    charMind(pChar(v))=1000
    charAngerTim(pChar(v),pChar(cyc))=0
    ChangeRelationship(pChar(v),pChar(cyc),1)
    promoEffect=1
   EndIf
  EndIf
  If promoTim>325 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 139. THANKED FOR HEALING INJURY ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=139
  cyc=promoActor(1) : v=promoActor(2)
  If promoTim<325
   Speak(v,cyc,3,4)
   promoLineA$="Thanks for curing my injury, "+charName$(charStar)+"!"
   promoLineB$="I'm glad I no longer have to struggle with it..."
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))+100 
    charSoul(pChar(cyc))=charSoul(pChar(cyc))+100
    charMind(pChar(v))=1000
    charAngerTim(pChar(v),pChar(cyc))=0
    ChangeRelationship(pChar(v),pChar(cyc),1)
    promoEffect=1
   EndIf
  EndIf
  If promoTim>325 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 140. THANKED FOR HEALING SCARS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=140
  cyc=promoActor(1) : v=promoActor(2)
  If promoTim<325
   Speak(v,cyc,3,4)
   promoLineA$="Thanks for healing my wounds, "+charName$(charStar)+"!"
   promoLineB$="I never thought I would look normal again..."
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))+100 
    charSoul(pChar(cyc))=charSoul(pChar(cyc))+100
    charMind(pChar(v))=1000
    charAngerTim(pChar(v),pChar(cyc))=0
    ChangeRelationship(pChar(v),pChar(cyc),1)
    promoEffect=1
   EndIf
  EndIf
  If promoTim>325 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 141. THANKED FOR RESTORING VISION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=141
  cyc=promoActor(1) : v=promoActor(2)
  If promoTim<325
   Speak(v,cyc,3,4)
   promoLineA$="Thanks for restoring my vision, "+charName$(charStar)+"!"
   promoLineB$="I never thought I would see properly again..."
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))+100 
    charSoul(pChar(cyc))=charSoul(pChar(cyc))+100
    charMind(pChar(v))=1000
    charAngerTim(pChar(v),pChar(cyc))=0
    ChangeRelationship(pChar(v),pChar(cyc),1)
    promoEffect=1
   EndIf
  EndIf
  If promoTim>325 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 142. MOCKED FOR NO POWER ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=142
  cyc=promoActor(1) : v=promoActor(2)
  If promoTim<325
   Speak(v,cyc,1,-1)
   promoLineA$="What are you trying to do, "+charName$(charStar)+"?"
   promoLineB$="Stop acting like you have magic powers!"
  EndIf
  If promoTim>325 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 143. REBELLION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=143
  ;intro
  promoReference$="Surah 3:186"
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, lead a rebellion!" : promoOptionB$="No, bide your time..." 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,4)
   promoLineA$="Hey, "+charName$(charStar)+", aren't you tired of being"
   promoLineB$="pushed around by the Quraysh?!"
  EndIf
  If promoStage=0 And promoTim>350 And promoTim<650
   Speak(v,cyc,1,5)
   promoLineA$="Why don't we lead a rebellion? Just say"
   promoLineB$="the word and we'll all wage war on them!"
  EndIf
  If promoStage=0 And promotim>650 Then camFoc=cyc
  If promoStage=0 And promoTim>675 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,1)
   If promoEffect=0
    ChangeRelationship(pChar(v),pChar(cyc),1)
    charMind(pChar(cyc))=charMind(pChar(cyc))+100
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
    randy=Rnd(0,5)
    If randy=<1 And charRole(pChar(v))=1 And areaWarrant(gamLocation)<1 Then areaWarrant(gamLocation)=1
    promoEffect=1
   EndIf
   promoLineA$="Great, we've been waiting for someone to rally"
   promoLineB$="behind! Let's restore power to the people."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,1)
   If promoEffect=0
    For count=1 To no_plays
     If pChar(count)<>charStar And pChar(count)<>charJesus And charRole(pChar(count))=0
      pAgenda(count)=1 : pFoc(count)=cyc : pFocBlock(count)=1000
      charAngerTim(pChar(count),pChar(cyc))=1000
     EndIf
    Next
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    promoEffect=1
   EndIf
   promoLineA$="Oh, so you're on THEIR side?! In that case,"
   promoLineB$="we'll just take our frustrations out on you!"
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975
   If promoStage=2
    For rioter=1 To no_plays
     If charRole(pChar(rioter))<>1 And rioter<>cyc And pChar(rioter)<>charJesus And charRole(pChar(rioter))=0
      For guard=1 To no_plays 
       If charRole(pChar(guard))=1 And guard<>v Then charAngerTim(pChar(rioter),pChar(guard))=10000
      Next
      Repeat
       guard=Rnd(1,no_plays)
      Until charRole(pChar(guard))=1
      pAgenda(rioter)=1 : pSitAgenda(rioter)=0
      pFoc(rioter)=guard : pFocBlock(rioter)=1000
     EndIf
    Next
   EndIf
   promoTim=9975
  EndIf
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 144. THE OPPOSITE SEX ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=144
  promoReference$="Surah 2:165"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="Don't get too attached to the opposite sex,"
   promoLineB$=charName$(charStar)+"! The flesh is bad for the spirit."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="Love expressed in the flesh produces MORE flesh,"
   promoLineB$="which is an unwelcome burden for a spiritual seeker!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Don't chase the fickle love of human beings."
   promoLineB$="Dedicate your heart to the only lover that matters..."
  EndIf
  If promoTim>975 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 145. LET THE DEAD BURY THE DEAD ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=145
  promoReference$="Surah 35:22"
  g=GetGender(pChar(promoActor(3)))
  If promoTim<325
   Speak(promoActor(1),promoActor(3),3,4)
   promoLineA$="Master, look - this poor "+Lower$(Man$(g))+" has died!"
   promoLineB$="What are we going to do about it?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="Leave the spiritually dead to bury the physically"
   promoLineB$="dead! What happens to the flesh is not our concern."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="I'm trying to teach you to rise above all of this"
   promoLineB$="nonsense. I will show you how to live forever!"
  EndIf
  If promoTim>975 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 146. JESUS OFFERS HEALING ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=146
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, please heal me!" : promoOptionB$="No, don't bother." 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,3,4)
   promoLineA$=charName$(charStar)+", I see you're struggling with an"
   promoLineB$="injury? Would you like me to heal it for you?"
  EndIf
  If promoStage=0 And promotim>325 Then camFoc=cyc
  If promoStage=0 And promoTim>350 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,1) : pEyes(cyc)=3
   pReachAgenda(v)=25
   If promoTim>475 Then camFoc=cyc
   If promoTim>500 And promoEffect=0
    ProduceSound(p(cyc),sMiracle,22050,1)
    HealInstantly(cyc) : pPensiveTim(cyc)=250
    charHealth(pChar(cyc))=1000
    charMind(pChar(cyc))=1000
    ChangeRelationship(pChar(cyc),pChar(v),1)
    promoEffect=1
   EndIf
   promoLineA$="Just allow me to re-arrange the clay in"
   promoLineB$="your body and you'll be as good as new!"
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,2,2)
   promoLineA$="As you wish. I was only trying to help."
   promoLineB$="Nobody has to go through life suffering..."
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 147. THE HEM OF HIS GARMENT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=147
  promoReference$="Surah 33:56-57"
  If promoTim<325
   Speak(promoActor(2),0,1,2) : pPensiveTim(promoActor(2))=100
   promoLineA$="Aaarrgghh, I felt some energy leave me!"
   promoLineB$="Who was it that got too close to me?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$="Sorry, "+charName$(charJesus)+", it was me! I've been following your"
   promoLineB$="every move! I thought you wanted me to stay close?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,2)
   promoLineA$="Sorry, "+charName$(charStar)+", it's just that people tend to"
   promoLineB$="drain my precious energy when they come near!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,2)
   promoLineA$="Being around me may be good for your development,"
   promoLineB$="but you should also find time to be on your own..."
  EndIf
  If promoTim>1300 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 148. DEMAND FOR A MIRACLE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=148
  ;intro
  promoReference$="Surah 6:37"
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, perform a miracle." : promoOptionB$="No, you're not worthy!" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,2)
   promoLineA$="Hey, "+charName$(charStar)+", if you're so spiritual how"
   promoLineB$="come I've never seen you perform a miracle?"
  EndIf
  If promoStage=0 And promoTim>350 And promoTim<650
   Speak(v,cyc,1,2)
   promoLineA$="Why don't you perform something for us now?"
   promoLineB$="Then we'd have no choice but to believe you!"
  EndIf 
  If promoStage=0 And promotim>650 Then camFoc=cyc
  If promoStage=0 And promoTim>675 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim<475 Then pReachAgenda(cyc)=25 : pSpeaking(cyc)=0 : chWordTargetVol#=1.0
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,3,1) : pPensiveTim(v)=50
   If promoTim<350 Then camFoc=cyc
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))+250
    ;If charSoul(pChar(cyc))>100 Then charSoul(pChar(cyc))=100
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-250
    ChangeRelationship(pChar(cyc),pChar(v),1)
    promoEffect=1
   EndIf
   promoLineA$="Wow, how the hell do you do that?!"
   promoLineB$="You've got my respect now, "+charName$(charStar)+"!"
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,2)
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))-100
    charSoul(pChar(cyc))=charSoul(pChar(cyc))+100
    ChangeRelationship(pChar(cyc),pChar(v),1)
    promoEffect=1
   EndIf
   promoLineA$="Haha, I knew you wouldn't be able to do it!"
   promoLineB$="Everybody knows there's no such thing as miracles..."
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 149. THE DOWNSIDE OF SIN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=149
  promoReference$="Surah 16:92"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$=charName$(charStar)+", I notice that you're weighed down"
   promoLineB$="by bad karma? That will limit your potential."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,2)
   promoLineA$="The powers I've taught you can only be accessed"
   promoLineB$="buy building up POSITIVE spiritual energy!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="A healthy spirit is like the salt of the earth."
   promoLineB$="What good is salt when trodden underfoot?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="If you abuse life then life will cease to serve"
   promoLineB$="you! You have to rise above your temptations."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,1)
   promoLineA$="That bad karma will be worked out over time, but"
   promoLineB$="you can speed up the process through meditation."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Your sins may drown out the voice of God at"
   promoLineB$="first, but you'll hear it if you persevere..."
  EndIf
  If promoTim>1950 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 150. OFFERED FORGIVENESS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=150
  promoReference$="Surah 39:44, Hadith 1:331" 
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, please remove my sins!" : promoOptionB$="No, it's not necessary." 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,2)
   promoLineA$=charName$(charStar)+", I perceive that your spiritual"
   promoLineB$="progress is being held back by bad karma?"
  EndIf
  If promoStage=0 And promoTim>350 And promoTim<650
   Speak(v,cyc,2,4)
   promoLineA$="Would you like me to cleanse your soul"
   promoLineB$="so that you can start with a clean slate?"
  EndIf
  If promoStage=0 And promotim>650 Then camFoc=cyc
  If promoStage=0 And promoTim>675 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,2,1) : pEyes(cyc)=3
   pReachAgenda(v)=25 : chWordTargetVol#=0.5
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))+100
    If charSoul(pChar(cyc))<0 Then charSoul(pChar(cyc))=0
    ChangeRelationship(pChar(cyc),pChar(v),1)
    promoEffect=1
   EndIf
   promoLineA$="OK, I'll intercede with Allah on your behalf."
   promoLineB$="Just make sure you live properly from now on!"
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,2)
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))-100
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
    ChangeRelationship(pChar(cyc),pChar(v),-1)
    promoEffect=1
   EndIf
   promoLineA$="As you wish. It's your loss! A life"
   promoLineB$="of sin destroys itself eventually..."
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 151. VEGETARIAN DIET ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=151
  promoReference$="Surah 2:173"
  namer$=Lower$(weapName$(weapType(charPromoVariable(charStar))))
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$=charName$(charStar)+", are you sure you want"
   promoLineB$="to put that "+namer$+" into your body?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="It may taste good to your senses,"
   promoLineB$="but it comes at a spiritual cost!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="You mean because of the harm it does to"
   promoLineB$="another living creature? I didn't kill it!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="No, that's not my concern. Consuming 'living"
   promoLineB$="creatures' can be a very spiritual process."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="When you consume food, the food becomes you"
   promoLineB$="and lives on! It's a simple exchange of energy."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="The concern is that energy taken from meat"
   promoLineB$="is second hand - and therefore of less value."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="All energy comes from the sun - whether it's the plant"
   promoLineB$="that basked in its light or the animal that ate it!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="If you consume energy at its source then it will"
   promoLineB$="be purer and better for your spiritual progress."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Eventually, you'll discover the benefits of"
   promoLineB$="fasting and will barely need to eat at all!"
  EndIf
  If promoTim>2925 And promoTim<9975 Then powerLearned(2)=1 : promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 152. GROUP MEDITATION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=152
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, sit with me!" : promoOptionB$="No, go away." 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,3,-1)
   promoLineA$="Hey, "+charName$(charStar)+", I'm a follower of "+charName$(charJesus)+" too!"
   promoLineB$="Do you mind if I pray alongside you?"
  EndIf
  If promoStage=0 And promotim>325 Then camFoc=cyc
  If promoStage=0 And promoTim>350 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,3,4)
   If pAnim(v)<20 Then ChangeAnim(v,20) : pSitAgenda(v)=125 : charSoul(pChar(v))=1000
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))+100
    charSoul(pChar(cyc))=charSoul(pChar(cyc))+100
    ChangeRelationship(pChar(cyc),pChar(v),1)
    promoEffect=1
   EndIf
   promoLineA$="Thanks. I don't mean to impose - it's just that"
   promoLineB$=charName$(charJesus)+" told me it's twice as effective with company!"
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,2)
   If pAnim(v)=21 Or pAnim(v)=23 Then ChangeAnim(v,22) : pSitAgenda(v)=0
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))-100
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
    ChangeRelationship(pChar(cyc),pChar(v),-1)
    promoEffect=1
   EndIf
   promoLineA$="Fine! In that case, I won't share the"
   promoLineB$="secret "+charName$(charJesus)+" told me about prayer..."
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975
   If promoStage=2 Then pSitAgenda(v)=750
   promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 153. NON-ATTACHMENT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=153
  promoReference$="Surah 102:1"
  namer$=Lower$(weapName$(weapType(charPromoVariable(charStar))))
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="Don't get too attached to that "+namer$+","
   promoLineB$=charName$(charStar)+"! You can't take it with you."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$="Possessions may give you the illusion of"
   promoLineB$="happiness, but they eat away at your soul."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="Material things come and go like a river that"
   promoLineB$="flows. Would you build your home on such a surface?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Rather, you should make your home on the sturdy"
   promoLineB$="shores of sanity and step out of the water!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Seek the creator of all things first - and"
   promoLineB$="then you'll ALWAYS have everything you need!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="You'll instantly have everything you want"
   promoLineB$="on the day that you 'want' for nothing..."
  EndIf
  If promoTim>1950 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 154. LIVE BY THE SWORD ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=154
  promoReference$="Surah 16:126-128" 
  namer$=Lower$(weapName$(weapType(charPromoVariable(charStar))))
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$=charName$(charStar)+", what are you planning to do"
   promoLineB$="with that "+namer$+"?! No good can come of it."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5) : g=GetGender(charStar)
   promoLineA$=He$(g)+" who lives by the "+namer$+" will DIE by the same"
   promoLineB$="fate! You're literally bringing it on yourself."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="Weapons may give you the illusion of being 'safe',"
   promoLineB$="but they actually take your mind to a dark place."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="When you own a weapon, you DISOWN yourself!"
   promoLineB$="You cast yourself as a trembling little animal."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="Truly great warriors fear nothing because they have"
   promoLineB$="something up their sleeves more powerful than any weapon!"
  EndIf 
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="The only weapon you need is the sword of meditation"
   promoLineB$="with which you can slay all human frailties..."
  EndIf
  If promoTim>1950 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 155. ALCOHOLISM ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=155
  promoReference$="Surah 2:19, Hadith 1:243"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$="What are you hoping to wash away with that"
   promoLineB$="wine, "+charName$(charStar)+"? It will only leave a stain!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="It may give you the illusion of being 'happy'"
   promoLineB$="for a while, but what will you wake up to?!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="It will stain the canvas of your life"
   promoLineB$="and leave God unable to paint upon it!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Why not sooth your mind in the cooling waters"
   promoLineB$="of nature? They will never let you down."
  EndIf
  If promoTim>1300 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 156. WARNING FROM THE CROSS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=156
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Don't disobey the Quraysh, "+charName$(charStar)+"!"
   promoLineB$="Just look at what they did to me!"
  EndIf
  If promoTim>325 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 157. THE DROUGHT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=157
  promoReference$="Surah 2:183"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$=charName$(charJesus)+", where has all the water gone?!"
   promoLineB$="What kind of God would take it away from us?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,1)
   promoLineA$="Is Allah angry that we left Mecca? Or is"
   promoLineB$="it because we prayed towards the Ka'ba?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="Relax, "+charName$(charStar)+"! There's a purpose behind all things."
   promoLineB$="This is not a punishment so much as an opportunity."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),1,2)
   promoLineA$="An 'opportunity' to do what? Die in the desert?!"
   promoLineB$="There won't be anybody alive to learn this lesson!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="Relax, it's only temporary. It's good to go without"
   promoLineB$="things so that you appreciate having them once more."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="It also forces you to realize that you're more than"
   promoLineB$="just a body. There's more to life than food and water."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="The spiritual waters of Allah have been flowing through"
   promoLineB$="all our actions and you shall see them gush once more..."
  EndIf
  If promoTim>2275 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 158. DROUGHT PANIC ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=158
  promoReference$="Surah 6:63"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="We're all going to die! All the water is evaporating!"
   If charRole(pChar(promoActor(2)))=<1 Then promoLineB$="That sorcerer, "+charName$(charJesus)+", is responsible for this..."
   If charRole(pChar(promoActor(2)))=2 Then promoLineB$=charName$(charJesus)+" made us pray to the wrong God..."
  EndIf
  If promoTim>325 And promoTim<9975
   If charRole(pChar(promoActor(2)))=<1
    ChangeRelationship(pChar(promoActor(2)),charStar,-1)
    ChangeRelationship(pChar(promoActor(2)),charJesus,-1)
   EndIf
   promoBlock(gamPromo)=1000 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 159. ABLUTIONS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=159
  promoReference$="Surah 4:43, Hadith 1:142"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="Why are you paddling around in the water like"
   promoLineB$="an animal? Surely you can't still be thirsty?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,5)
   promoLineA$="There is more to water than satisfying one's"
   promoLineB$="bodily needs! It also helps to purify the mind."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),3,4)
   promoLineA$="Before approaching Allah in prayer, we should"
   promoLineB$="wash ourselves in the water he has provided for us."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(4),2,5)
   promoLineA$="It washes away the dirt of our worldly life and"
   promoLineB$="reminds us to purify ourselves for the hereafter!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(5),3,4)
   promoLineA$="As the drought has taught us, drinking water"
   promoLineB$="is also essential for preserving one's sanity."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(6),3,1)
   promoLineA$="Our bodies should be clean inside and out so"
   promoLineB$="that Allah shines through us all the more clearly..."
  EndIf
  If promoTim>1950 And promoTim<9975 Then promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 160. UNGRATEFUL QURAYSH ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=160
  promoReference$="Surah 68:44-45"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),2,2)
   promoLineA$="You're granting me my freedom, "+charName$(charJesus)+"?"
   promoLineB$="You don't consider me to be a threat to you?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),1,2)
   promoLineA$="Haha, you really are the most naive creature to ever"
   promoLineB$="lead men! You will never succeed with that attitude."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),3,4)
   promoLineA$="Mercy is one of Allah's greatest qualities."
   promoLineB$="There is much to be gained by emulating it."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(3),promoActor(2),1,2)
   promoLineA$="Haha, wait until the others hear about this!"
   promoLineB$="You're not the great 'warrior' we thought you were."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(3),promoActor(2),1,5)
   promoLineA$="Your empire is built on sand and it's only"
   promoLineB$="a matter of time before we tear it down!"
  EndIf
  If promoTim>1625 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 161. SQUABBLING DISCIPLES ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=161
  promoReference$="Surah 7:157, Hadith 1:38"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,2) : g=GetGender(charJesus)
   promoLineA$="No, you don't pray like that! I saw "+charName$(charJesus)
   promoLineB$="close "+Lower$(His$(g))+" eyes BEFORE "+Lower$(He$(g))+" knelt down."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),1,2) : g=GetGender(charJesus)
   promoLineA$="You don't even pray in the right direction!"
   promoLineB$="I saw "+charName$(charJesus)+" pray towards Jerusalem once."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),promoActor(2),1,2)
   promoLineA$="At least I perform ablutions properly! You don't"
   promoLineB$="even wash your body parts in the right order."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),1,2)
   promoLineA$="It doesn't matter because I use the same water as"
   promoLineB$=charName$(charJesus)+"! There's nothing special about your water."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="Enough! Why are you squabbling over petty matters?"
   promoLineB$="Do you think this is the true meaning of Islam?"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(1),promoActor(3),1,1)
   promoLineA$="Religion is supposed to make our lives easier - not"
   promoLineB$="harder! You haven't understood a single thing I said."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(1),promoActor(2),1,2)
   promoLineA$="If you're already turning against each other, I"
   promoLineB$="shudder to think what will happen when I'm gone?!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(1),promoActor(3),1,5)
   promoLineA$="You care more about yourselves than Allah!"
   promoLineB$="This is indeed the greatest blasphemy..."
  EndIf
  If promoTim>2600 And promoTim<9975 Then promoUsed(162)=0 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 162. INANE QUESTIONS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=162
  promoReference$="Surah 88:22"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),2,3)
   promoLineA$=charName$(charJesus)+", what should I be doing for a living?"
   promoLineB$="Has Allah prescribed a job for me by any chance?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),1,4)
   promoLineA$="What concern is it of mine? I'm not here to sort"
   promoLineB$="out your affairs! I can't live your life for you."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(4),promoActor(2),1,5) : g=GetGender(pChar(promoActor(3)))
   promoLineA$="Don't listen to "+Him$(g)+", "+charName$(charJesus)+". Tell us more about the"
   promoLineB$="world! Exactly when did this planet come into being?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(4),1,4)
   promoLineA$="Why are you people asking me such inane questions?"
   promoLineB$="Allah does not exist to satisfy your morbid curiosity!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(5),1,5)
   promoLineA$="A man who prefers asking questions to practising his"
   promoLineB$="faith is like a man who refuses treatment for a wound."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(6),1,4)
   promoLineA$="He won't accept treatment until he knows who shot him"
   promoLineB$="and why - but he'll die before he ever gets the answers!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),1,2)
   promoLineA$="You too must be careful that you don't die a spiritual"
   promoLineB$="death whilst seeking the answers to worldly questions..."
  EndIf
  If promoTim>2275 And promoTim<9975 Then promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 163. GLOATING QURAYSH ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=163
  promoReference$="Surah 3:178"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,1)
   promoLineA$="I can't believe that miserable animal is finally"
   promoLineB$="dead?! I was beginning to think "+Lower$(He$(g))+" really was special."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(4),1,4)
   promoLineA$="Turns out "+Lower$(He$(g))+" was just a man like everybody else."
   promoLineB$="I knew it all along! Nobody can make a fool of me."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),promoActor(5),1,5)
   promoLineA$="Let's get out here. There's no need to invade Medina"
   promoLineB$="now. All they have is prayer mats and rotten fruit!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(3),promoActor(2),1,1)
   promoLineA$="They're powerless without this fox to lead them astray."
   promoLineB$="They'll all come crawling back to Mecca soon enough..."
  EndIf
  If promoTim>1300 And promoTim<9975 Then promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 164. FLOOD PANIC ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=164
  promoReference$="Surah 11:39-43"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="The land is flooded! We're all going to die!"
   If charRole(pChar(promoActor(2)))=<1 Then promoLineB$="That sorcerer, "+charName$(charJesus)+", is responsible for this..."
   If charRole(pChar(promoActor(2)))=2 Then promoLineB$="God is punishing us for abandoning "+charName$(charJesus)+"..."
  EndIf
  If promoTim>325 And promoTim<9975 Then promoBlock(gamPromo)=1000 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 165. TAKING A WIFE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=165
  ;intro
  promoReference$="Surah 4:3"
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, I'll marry you." : promoOptionB$="No, find someone else!" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,3,4)
   promoLineA$=charName$(charStar)+", I find myself without a husband to"
   promoLineB$="take care of me. Would you take me under your wing?"
  EndIf
  If promoStage=0 And promotim>325 Then camFoc=cyc
  If promoStage=0 And promoTim>350 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,3,4)
   If promoEffect=0
    ChangeRelationship(pChar(v),pChar(cyc),1)
    charSpouse(pChar(cyc))=pChar(v) : charSpouse(pChar(v))=pChar(cyc)
    pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
    charSoul(charStar)=charSoul(charStar)+100
    promoEffect=1
   EndIf
   promoLineA$="That's very gracious of you! You won't regret it,"
   promoLineB$="I promise! I'll be a good companion for you..."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,1)
   If promoEffect=0
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    charAngerTim(pChar(v),pChar(cyc))=1000
    charSoul(charStar)=charSoul(charStar)-100
    promoEffect=1
   EndIf
   promoLineA$="Well there's no need to be like that! You like to think"
   promoLineB$="you're 'spiritual' but you're just a selfish pig!"
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 166. ADOPTING AN ORPHAN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=166
  ;intro
  promoReference$="Surah 2:220"
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, I'll adopt you." : promoOptionB$="No, find someone else!" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,3,4)
   promoLineA$=charName$(charStar)+", my parents aren't alive anymore after"
   promoLineB$="all that's happened. Can I come and live with you?"
  EndIf
  If promoStage=0 And promotim>325 Then camFoc=cyc
  If promoStage=0 And promoTim>350 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,3,4)
   If promoEffect=0
    ChangeRelationship(pChar(v),pChar(cyc),1)
    charOffspring(pChar(cyc))=pChar(v) : charFather(pChar(v))=pChar(cyc) : charMother(pChar(v))=pChar(cyc)
    pAgenda(v)=1 : pFoc(v)=cyc : pFocBlock(v)=100
    charSoul(charStar)=charSoul(charStar)+100
    promoEffect=1
   EndIf
   promoLineA$="Thanks for agreeing to look after me! Don't"
   promoLineB$="worry - you'll hardly even know that I'm here..."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,1)
   If promoEffect=0
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    charAngerTim(pChar(v),pChar(cyc))=1000
    charSoul(charStar)=charSoul(charStar)-100
    promoEffect=1
   EndIf
   promoLineA$="So you're going to leave me to walk the streets alone?"
   promoLineB$="You think you're 'spiritual' but you're just selfish!"
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 167. TREE GAZING ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=167
  promoReference$="Surah 6:59, Hadith 1:58"
  If promoTim<325
   Speak(promoActor(2),0,3,3) : pFoc(promoActor(2))=0
   promoLineA$="Have you noticed how this tree never loses its leaves?"
   promoLineB$="So too must a Muslim never lose his principles!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="A life lived under the guidance of Allah should"
   promoLineB$="always be fruitful as surely as these trees are."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Even if so much as one leaf should fall, Allah would"
   promoLineB$="know it. He knows the thoughts of all men likewise."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="I could sit here all day reading the book of nature!"
   promoLineB$="There are signs all around for those that pay attention."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="But this tree carries an urgent message. It stands to remind"
   promoLineB$="us that the flower of Mecca is still surrounded by thorns!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="We must go on a pilgrimage to Mecca and nourish"
   promoLineB$="the neglected Ka'ba with the water of our devotion..."
  EndIf
  If promoTim>1950 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 168. BRING A NEW ITEM ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=168
  promoReference$="Surah 18:61-64"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="The Ka'ba has finally been cleansed of the tawdry"
   promoLineB$="items that lingered within it! It is pure once again."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="But it was only the idols of the pagans that made it"
   promoLineB$="unsavoury. Perhaps we should place our own symbol in it?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="Go and find the most appropriate item you can and"
   promoLineB$="we'll seal it in here as our own personal sacrifice..."
  EndIf
  If promoTim>975 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 169. DISAPPEARING ITEM ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=169
  promoReference$="Surah 18:61-64"
  pSitAgenda(promoActor(1))=0
  pSitAgenda(promoActor(2))=0
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,4) : pPromoStance(promoActor(2))=0
   promoLineA$="All I could find was this "+Lower$(weapName$(weapType(charPromoVariable(charStar))))+"."
   promoLineB$="I don't quite understand what we need it for?"
  EndIf
  If promoTim>150
   HandOver(promoActor(1),promoActor(2))
   v=promoActor(2) : w=charPromoVariable(charStar)
   If (pAnim(v)=55 And pAnimTim(v)>Int(35/pAnimSpeed#(v))) Or promoTim>350
    If pHolding(v)>0 And pHolding(v)=w
     ProduceSound(p(v),sMiracle,22050,1)
     CreateSpurt(pLimbX#(v,21),pLimbY#(v,21),pLimbZ#(v,21),-1,3,30,4)
     CreateSpurt(pLimbX#(v,21),pLimbY#(v,21),pLimbZ#(v,21),-1,0,10,5)
     DropWeapon(v,0)
     HideEntity weap(w) : weapHidden(w)=1
    EndIf
   EndIf
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),3,3)
   promoLineA$="How did you do that?! The "+Lower$(weapName$(weapType(charPromoVariable(charStar))))+" disappeared"
   promoLineB$="right before my eyes! What did you do with it?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,5)
   promoLineA$="You handed me a piece of clay and I simply exposed it"
   promoLineB$="to be just that - something of no real consequence!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="Do you honestly think I would work this hard to purify"
   promoLineB$="the Ka'ba only to have it soiled by yet another idol?!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,2)
   promoLineA$="I was trying to teach you one last lesson, "+charName$(charStar)+"."
   promoLineB$="In the presence of Allah, material objects are as nothing!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,2)
   promoLineA$="Upon achieving enlightenment, that which is 'material'"
   promoLineB$="merges into that which is eternal - like a wave in the ocean."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="That's what I want this place to represent. The"
   promoLineB$="'"+Lower$(weapName$(weapType(charPromoVariable(charStar))))+"' disappeared because YOU have been found!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),2,1)
   promoLineA$="You are truly a 'master' now and matter has become a"
   promoLineB$="mere substance that you have complete control over..."
  EndIf
  If promoTim>2600 And promoTim<9975 Then promoTim=9975 : powerLearned(17)=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 170. SATANIC PROTEST ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=170
  promoReference$="Surah 2:34"
  If promoTim<325
   Speak(promoActor(3),promoActor(4),1,4)
   promoLineA$="What are you all ganging up on me for?"
   promoLineB$=charName$(charJesus)+" is the only 'devil' in this world!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(5),1,4)
   promoLineA$="Don't you morons realize how powerful I could make you?"
   promoLineB$="You should bow down to ME instead of a mere mortal!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(6),promoActor(3),1,1)
   promoLineA$=charName$(charJesus)+" has brought true faith to Mecca and Allah has"
   promoLineB$="blessed us with the insight to see you for what you are!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(5),promoActor(3),1,1)
   promoLineA$="We can no longer countenance having your evil presence"
   promoLineB$="in our midst and will dispose of you once and for all!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(3),promoActor(5),1,2)
   promoLineA$="What makes you insignificant creatures think you can"
   promoLineB$="harm me?! I'll kill anyone that comes near me!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(3),1,2) : g=GetGender(charSatan)
   promoLineA$="Don't listen to "+Him$(g)+". Evil doesn't have any power"
   promoLineB$="over us except that which we ALLOW it to have..."
  EndIf
  If promoTim>1950 And promoTim<9975 Then promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 171. LAST WORDS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=171
  promoReference$="Surah 3:144, Hadith 1:85"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="Ah, my head is throbbing! My brain has been"
   promoLineB$="crushed by the weight Allah placed upon it."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,5) : pDizzyTim(promoActor(2))=0
   promoLineA$="But I wouldn't have it any other way! Every moment"
   promoLineB$="of inspiration has been worth every moment of pain."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="It is like giving birth or being born. Pain"
   promoLineB$="and disorientation precedes a life worth living!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,3) : g=GetGender(charJesus)
   promoLineA$="But now Allah has given his servant a choice between this"
   promoLineB$="world and the hereafter - and "+Lower$(He$(g))+" has chosen the latter..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="What are you talking about? You've elected to die?!"
   promoLineB$="Perhaps you should sit down and take it easy?"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="No, I can't leave the people for a moment! I've"
   promoLineB$="seen what they'll do without the right guidance..."
  EndIf
  If promoTim>1950 And promoTim<9975
   ;ProduceSound(0,sAdhan(Rnd(1,4)),0,1)
   ;For v=1 To no_plays
    ;pSitAgenda(v)=Rnd(250,1000)
   ;Next
   promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 172. FEEDING THE POOR ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=172
  promoReference$="Surah 89:18, Hadith 1:73"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$=charName$(charStar)+", it is not fitting for a Muslim to"
   promoLineB$="make a show of eating while others starve!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,4) 
   promoLineA$="You should consider feeding those in need instead."
   promoLineB$="Allah has blessed us with an abundance to distribute..."
  EndIf
  If promoTim>650 And promoTim<9975 Then powerLearned(2)=1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 173. THEFT BY FINDING ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=173
  promoReference$="Hadith 1:91"
  namer$=Lower$(weapName$(weapType(charPromoVariable(charStar))))
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$=charName$(charStar)+", are you sure that "+namer$+" belongs to you?"
   promoLineB$="Remember that Allah is watching at all times!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,1) 
   promoLineA$="You should consider returning it to its owner."
   promoLineB$="After all, you have no use for possessions anymore..."
  EndIf
  If promoTim>650 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 174. NO TRIBUTE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=174
  promoReference$="Surah 18:95"
  namer$=Lower$(weapName$(weapType(charPromoVariable(pChar(promoActor(2))))))
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="Thanks for this "+namer$+", "+charName$(charStar)+","
   promoLineB$="but it's really not necessary..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,5) 
   promoLineA$="The power in which my Lord has established"
   promoLineB$="me is worth more than any worldly tribute!"
   If pAnim(promoActor(2))<20 And pHolding(promoActor(2))>0 Then ChangeAnim(promoActor(2),52)
  EndIf
  If promoTim>650 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 175. ABANDONED MUSLIM DRESS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=175
  promoReference$="Hadith 1:73"
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Sorry, I'll change back..." : promoOptionB$="I don't care!" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,4)
   promoLineA$=charName$(charStar)+", is that you?! Why have you started"
   promoLineB$="dressing like a member of the Quraysh?"
  EndIf
  If promoStage=0 And promoTim>350 And promoTim<650
   Speak(v,cyc,1,1)
   promoLineA$="It might get people off your back, but pretending to"
   promoLineB$="be something you're not will eat away at your soul..."
  EndIf
  If promoStage=0 And promotim>650 Then camFoc=cyc
  If promoStage=0 And promoTim>675 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,2,1)
   If promoEffect=0
    charSoul(pChar(cyc))=charSoul(pChar(cyc))+100
    promoEffect=1
   EndIf
   promoLineA$="That's better. Allah always sees the real"
   promoLineB$="you anyway - so there's no point in hiding!"
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,2)
   If promoEffect=0
    ChangeRelationship(pChar(v),pChar(cyc),-1)
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
    promoEffect=1
   EndIf
   promoLineA$="Well your disguise might fool the public,"
   promoLineB$="but no worldly disguise can fool Allah!"
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 176. PRAYING FULL OF SIN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=176
  promoReference$="Surah 7:17"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="Be careful about praying when your soul is burdened"
   promoLineB$="with sin, "+charName$(charStar)+"! That will attract evil forces."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,5) 
   promoLineA$="You should pray in short intervals so"
   promoLineB$="that you retain a sense of perspective..."
  EndIf
  If promoTim>650 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 177. VEIL WIFE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=177  
  ;intro
  promoReference$="Surah 24:30-31"
  cyc=promoActor(1) : v=promoActor(2)
  w=promoActor(3) : pFoc(w)=cyc
  promoOptionA$="Yes, cover "+charName$(pChar(w))+"." : promoOptionB$="No, it doesn't matter." 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,4)
   If promoTim>125 And promoTim<225 Then camFoc=w
   promoLineA$="Hey, "+charName$(charStar)+", are you sure you want"
   promoLineB$="to expose "+charName$(pChar(w))+" to public scrutiny?"
  EndIf
  If promoStage=0 And promoTim>350 And promoTim<650
   Speak(v,cyc,2,5)
   promoLineA$="People on a spiritual path should dress"
   promoLineB$="modestly to preserve their self-respect!"
  EndIf
  If promoStage=0 And promotim>650 Then camFoc=cyc
  If promoStage=0 And promoTim>675 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,2,1) : g=GetGender(pChar(w))
   If promoTim>425 And promoTim<525 Then camFoc=w
   If promoEffect=0
    ProduceSound(0,sMiracle,22050,1)
    ChangeRole(pChar(w),2) 
    AdoptCostume(pChar(w),2)
    If GetGender(pChar(w))=1 Then charHatStyle(pChar(w))=10
	ApplyCostume(w)
    charSoul(pChar(cyc))=charSoul(pChar(cyc))+100
    promoEffect=1
   EndIf
   promoLineA$="Good, that makes "+Him$(g)+" more beautiful in the sight"
   promoLineB$="of Allah! He only wants to gaze upon a pure soul..."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,2)
   If promoTim>425 And promoTim<525 Then camFoc=w
   If promoEffect=0 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))-100 : promoEffect=1
   promoLineA$="Fine, but remember that how people dress on the"
   promoLineB$="outside reflects what's happening INSIDE..."
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 178. DRESS MODESTLY ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=178  
  ;intro
  promoReference$="Surah 24:30-31"
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, dress modestly." : promoOptionB$="No, it doesn't matter." 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,5)
   promoLineA$="Hey, "+charName$(charStar)+", why are you walking around"
   promoLineB$="dressed like that? It attracts attention!"
  EndIf
  If promoStage=0 And promoTim>350 And promoTim<650
   Speak(v,cyc,2,4)
   promoLineA$="You may want to consider dressing more"
   promoLineB$="modestly to preserve your self-respect?"
  EndIf
  If promoStage=0 And promotim>650 Then camFoc=cyc
  If promoStage=0 And promoTim>675 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,2,1)
   If promoEffect=0 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))+100 : promoEffect=1
   promoLineA$="Good, that makes you more beautiful in the sight"
   promoLineB$="of Allah! He only wants to gaze upon a pure soul..."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,2)
   If promoEffect=0 Then charSoul(pChar(cyc))=charSoul(pChar(cyc))-100 : promoEffect=1
   promoLineA$="Fine, but remember that how you dress on the"
   promoLineB$="outside reflects what's happening INSIDE..."
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 179. CRITICIZING SIMPLE DRESS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=179
  promoReference$="Hadith 1:361"
  g=GetGender(pChar(promoActor(3)))
  If promoTim<325
   Speak(promoActor(1),promoActor(3),1,4) : pFoc(promoActor(2))=promoActor(3)
   promoLineA$="Hey, "+charName$(charJesus)+", look what this ignorant wretch"
   promoLineB$="is wearing! Shall we tell "+Him$(g)+" to dress like us?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,1) 
   promoLineA$="Not everybody can afford a sophisticated garment,"
   promoLineB$=charName$(charStar)+"! "+He$(g)+"'s making the most of what Allah gave "+Him$(g)+"."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="I'd be much more concerned if "+Lower$(He$(g))+" was"
   promoLineB$="wearing the garment of faith incorrectly!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="You may want to consider that it is YOU"
   promoLineB$="who is naked in the eyes of Allah..."
  EndIf
  If promoTim>1300 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 180. CRITICIZING PRAYER TECHNIQUE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=180
  promoReference$="Hadith 1:394"
  g=GetGender(pChar(promoActor(3)))
  If promoTim<325
   Speak(promoActor(1),promoActor(3),1,3) : pFoc(promoActor(2))=promoActor(3)
   promoLineA$="Hey, "+charName$(charJesus)+", I'm not sure this ignorant wretch is"
   promoLineB$="praying properly! Shall we correct "+Lower$(His$(g))+" mistakes?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,4) 
   promoLineA$="I wasn't aware there's a 'right' or 'wrong' way to"
   promoLineB$="approach Allah? Perhaps YOU should enlighten ME!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),2,4)
   promoLineA$="Sorry, it's just that the way "+Lower$(He$(g))+" prostrated"
   promoLineB$="was slightly different to the way you do it?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="It's not necessary to imitate me exactly."
   promoLineB$="Allah responds to sincerity - not precision!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,1)
   promoLineA$="The good intention is what matters. A man is"
   promoLineB$="in 'prayer' as long as he's contemplating Allah..."
  EndIf
  If promoTim>1625 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 181. CONVERT MUSLIM ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=181
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, convert Muslim." : promoOptionB$="No, go away!" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,3,-1)
   promoLineA$="Hey, "+charName$(charStar)+", are you a follower of "+charName$(charJesus)+"?"
   promoLineB$="Could you teach me to pray like that as well?"
  EndIf
  If promoStage=0 And promotim>325 Then camFoc=cyc
  If promoStage=0 And promoTim>350 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,3,4)
   If pAnim(v)<20 Then ChangeAnim(v,190) : pSitAgenda(v)=100 : charSoul(pChar(v))=1000
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))+100
    charSoul(pChar(cyc))=charSoul(pChar(cyc))+100
    ChangeRelationship(pChar(cyc),pChar(v),1)
    ChangeRole(pChar(v),2)
    promoEffect=1
   EndIf
   promoLineA$="Wow, thanks for doing this! I can't wait!"
   promoLineB$="I hear it's possible to access special powers?"
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,2) : pSitAgenda(v)=0
   If pAnim(v)=21 Or pAnim(v)=23 Then ChangeAnim(v,22)
   If pAnim(v)=191 Then ChangeAnim(v,192)
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))-100
    charSoul(pChar(cyc))=charSoul(pChar(cyc))-100
    ChangeRelationship(pChar(cyc),pChar(v),-1)
    charAngerTim(pChar(v),pChar(cyc))=100
    promoEffect=1
   EndIf
   promoLineA$="Fine, keep your secret rituals to yourself!"
   promoLineB$="I never wanted to join that cult anyway..."
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975
   If promoStage=2 Then pSitAgenda(v)=750
   promoTim=9975
  EndIf
 EndIf
End Function

;////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS -----------------------
;////////////////////////////////////////////////////////////////

;CHANGE RELATIONSHIP
Function ChangeRelationship(char,v,relation)
 If char<>v
  charRelationship(char,v)=relation
  charRelationship(v,char)=relation
  If relation>0 Then charAngerTim(char,v)=0 : charAngerTim(v,char)=0
 EndIf
End Function

;CHANGE ROLE
Function ChangeRole(char,role)
If charRole(char)<>role
 charRole(char)=role
 ;muslim community
 If role=2
  ChangeRelationship(char,charJesus,1)
  For v=1 To no_chars
   If charRole(v)=2 Then ChangeRelationship(char,v,1)
  Next
  If gamStory=>17 And char<>charStar And char<>charJesus And char<>charChrist And char<>charChristian And char<>charUbbay
   AdoptCostume(char,role)
  EndIf
  If gamStory=>28 And gamStory=<51 Then charHome(char)=6
 EndIf
 ;quraysh
 If role=1
  ChangeRelationship(char,charJesus,-1)
  For v=1 To no_chars
   If charRole(v)=1 Then ChangeRelationship(char,v,1)
  Next
  AdoptCostume(char,role)
 EndIf
EndIf
End Function

;REMOVE PROMO FROM QUEUE
Function RemovePromo(promo)
 For char=1 To no_chars
  If charPromo(char)=promo Then charPromo(char)=0
 Next
End Function

;CHECK PROMO IS STILL RELEVANT
Function RevisePromo(cyc)
 v=charPlayer(charStar)
 ;no longer carrying weapon
 If charPromo(pChar(cyc))=102 Or charPromo(pChar(cyc))=105 Or charPromo(pChar(cyc))=117 Or charPromo(pChar(cyc))=118
  If pHolding(v)=0 Then charPromo(pChar(cyc))=0
 EndIf
 If charPromo(pChar(cyc))=119 Or charPromo(pChar(cyc))=120
  If pHolding(cyc)=0 Then charPromo(pChar(cyc))=0
 EndIf
 ;no longer active at night
 If charPromo(pChar(cyc))=103
  If pAnim(cyc)=21 Or pAnim(cyc)=23 Or pAnim(cyc)=24 Or pAnim(cyc)=150 Or pAnim(cyc)=152 Or pAnim(cyc)=154 Or pAnim(cyc)=156 Then charPromo(pChar(cyc))=0
  If gamClock<14000 Or gamClock>17000 Then charPromo(pChar(cyc))=0
 EndIf
 ;no longer resting during the day
 If charPromo(pChar(cyc))=104
  If pAnim(v)<>21 And pAnim(v)<>23 And pAnim(v)<>24 And pAnim(v)<>150 And pAnim(v)<>152 And pAnim(v)<>154 And pAnim(v)<>156 And pAnim(v)<>158 Then charPromo(pChar(cyc))=0
  If gamClock<3000 Or gamClock>8000 Then charPromo(pChar(cyc))=0
 EndIf
 ;no longer magic
 If charPromo(pChar(cyc))=108 And charPower(charStar)=0 Then charPromo(pChar(cyc))=0
 ;no longer wanted
 If areaWarrant(gamLocation)=0
  If charPromo(pChar(cyc))=109 Or charPromo(pChar(cyc))=110 Then charPromo(pChar(cyc))=0
 EndIf
 ;not appropriate in war
 If AtWar(cyc) Then charPromo(pChar(cyc))=0
 ;promo blocked from use
 If promoBlock(charPromo(pChar(cyc)))>0 Then charPromo(pChar(cyc))=0
End Function

;GET SUITABLE PUNISHMENT
Function GetSentence(char,crime) ;0=prison, 1=left hand, 2=right hand, 3=crucifixion, 4=no eyes
 ;find punishment
 randy=Rnd(0,7)
 If randy=<1 Then sentence=0 ;prison
 If randy=>2 And randy=<4
  If crime=1 Then sentence=0 ;insurrection specialty
  If crime=2 Then sentence=2 ;theft specialty
  If crime=3 Then sentence=2 ;assault specialty
  If crime=4 Then sentence=1 ;witchcraft specialty
  If crime=5 Then sentence=3 ;murder specialty
 EndIf
 If randy=>5 And randy=<6 Then sentence=3 ;crucifixion
 If randy=7 Then sentence=4 ;eye removal
 ;limb logic
 If sentence=1 And (charScar(char,8)=>5 Or optGore=<2) Then sentence=3
 If sentence=2 And (charScar(char,21)=>5 Or optGore=<2) Then sentence=3
 If sentence=4 And ((charScar(char,45)=>5 And charScar(char,46)=>5) Or optGore=<2) Then sentence=3
 Return sentence
End Function