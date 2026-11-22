;//////////////////////////////////////////////////////////////////////////////
;------------------------- JESUS PROJECT: DISCOURSES --------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;--------------------------- ADDITIONAL DISCOURSES ----------------------------
;//////////////////////////////////////////////////////////////////////////////
Function AdditionalDiscourses()
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 101. THE FALSE PROPHET DELIVERY ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=101
  promoReference$="Matthew 17:28"
  namer$=Lower$(weapName$(weapType(charPromoVariable(charStar))))
  pSitAgenda(promoActor(2))=0
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,1)
   promoLineA$="My Lord, I honour you with this "+namer$+"!"
   promoLineB$="Now may I be initiated into your ways?"
   If promoTim>25 Then HandOver(promoActor(1),promoActor(2))
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Your generous donation pleases me greatly!"
   promoLineB$="I can see that you're going to be a good disciple..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="You've already learnt your first lesson -"
   promoLineB$="to pay respect to those superior to you!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="Unfortunately, you're so advanced that there's"
   promoLineB$="little else I can teach you at the moment!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="Just go about your business and you'll"
   promoLineB$="hear from me when the time is right..."
  EndIf
  If promoTim>1625 And promoTim<9975 
   ChangeRelationship(pChar(promoActor(1)),pChar(promoActor(2)),1)
   promoTim=9975
  EndIf
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 102. CAUGHT CARRYING A WEAPON ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=102
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  namer$=Lower$(weapName$(weapType(charPromoVariable(pChar(v)))))
  promoOptionA$="Yes, drop "+namer$+"..." : promoOptionB$="No, it's mine!" 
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
  promoOptionA$="Yes, sit down..." : promoOptionB$="No, leave me alone!" 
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
  promoOptionA$="Yes, get up..." : promoOptionB$="No, leave me alone!" 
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
   promoLineB$="No wonder you animals have never achieved anything..."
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
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  namer$=Lower$(weapName$(weapType(charPromoVariable(pChar(v)))))
  promoOptionA$="Yes, drop "+namer$+"..." : promoOptionB$="No, it's mine!" 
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
   promoLineB$="putting your hands on a Roman soldier!"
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
  promoReference$="Luke 23:1-25"
  If promoTim<325
   Speak(promoActor(3),promoActor(4),1,4)
   promoLineA$="See how the Roman Empire looks after you people!"
   promoLineB$="We've plucked TWO foul criminals from society..."
   Repeat
    promoVariable=Rnd(1,5)
   Until promoVariable<>gamTrial
   If gamPromo=111 Then gamSentence=GetSentence(pChar(promoActor(2)),promoVariable)
   If gamPromo=112 Then gamSentence=GetSentence(pChar(promoActor(1)),gamTrial)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(5),2,5) 
   promoLineA$="As a further gesture of goodwill at this time, we"
   promoLineB$="are willing to release ONE of them back to you..."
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
   promoLineB$="whereas "+charName$(pChar(promoActor(2)))+" is a menace to society..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(5),promoActor(2),1,-1) : g=GetGender(pChar(promoActor(2)))
   If promoTim>1800 Then camFoc=promoActor(2) : pEyes(promoActor(2))=3
   promoLineA$="No, release "+charName$(pChar(promoActor(2)))+" and crucify "+charName$(pChar(promoActor(1)))+"!"
   promoLineB$="At least "+charName$(pChar(promoActor(2)))+" cares about "+Lower$(His$(g))+" people..."
  EndIf
  If gamPromo=111 Then promoCrime=promoVariable : promoInnocent=promoActor(1) : promoGuilty=promoActor(2)
  If gamPromo=112 Then promoCrime=gamTrial : promoInnocent=promoActor(2) : promoGuilty=promoActor(1)
  pPromoStance(promoInnocent)=1 : pPromoStance(promoGuilty)=0
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(6),promoInnocent,1,-1)
   If promoTim>2125 Then camFoc=promoInnocent : pEyes(promoInnocent)=3
   promoLineA$="The deciding vote lies with me and I say "+charName$(pChar(promoInnocent))
   promoLineB$="should be freed! Leave "+charName$(pChar(promoGuilty))+" to rot on the cross..."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(3),promoInnocent,3,5)
   If promoTim>2450 Then camFoc=promoInnocent : pEyes(promoInnocent)=3
   promoLineA$="Very well, the people have spoken and it"
   promoLineB$="is "+charName$(pChar(promoInnocent))+" that will be returned to you..."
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
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 113. CONVERSATION ON THE CROSS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=113
  promoReference$="Luke 23:39-43"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$=charName$(pChar(promoActor(2)))+", how come you've been crucified too?"
   promoLineB$="I deserve this fate, but you have done no wrong!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="People hate what they don't understand. The light burns"
   promoLineB$="their eyes! Forgive them for they know not what they do..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$="If you're really the Messiah then save yourself!"
   promoLineB$="Why don't you come down from the cross?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="You value this life too much! I tell you,"
   promoLineB$="I will achieve more in death than in life..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="A great life is like an arrow in a bow - it has"
   promoLineB$="to be released at just the right time to fly far..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="I promise you, our arrows will travel far! This"
   promoLineB$="moment will resonate throughout history..."
  EndIf
  If promoTim>1850 And pAnim(charPlayer(charJesus))=165 Then ChangeAnim(charPlayer(charJesus),166) : charHealth(charJesus)=0
  If promoTim>2050 And promoTim<9975 Then gamStory=75 : promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 114. CAESAREA BRIDGE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=114
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="I'm glad you could make it! Now follow me to the top of"
   promoLineB$="Caesarea Philippi. There's something I need to show you..."
  EndIf
  If promoTim>325 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 115. FLOOD FIX ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=115
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Your pathetic tricks can't solve this one!"
   promoLineB$="Go and fetch "+charName$(charJesus)+" before we all drown!"
  EndIf
  If promoTim>325 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 116. THE KID IS NOT MY SON ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=116
  ;promoReference$="Matthew 17:28"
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
   promoLineB$="I'm supposed to be on a spiritual path now..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="You should have thought about that BEFORE you"
   promoLineB$="seduced me! You've got a family to support now..."
  EndIf
  If promoTim>1300 And promoTim<9975 Then charSoul(charStar)=-1000 : promoBlock(gamPromo)=250 : promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 117. DEMAND ITEM BACK ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=117
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  namer$=Lower$(weapName$(weapType(charPromoVariable(pChar(v)))))
  promoOptionA$="Yes, return "+namer$+"..." : promoOptionB$="No, it's mine!" 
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
  promoOptionA$="Yes, give "+namer$+"..." : promoOptionB$="No, get your own!" 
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
  promoOptionA$="Yes, accept "+namer$+"!" : promoOptionB$="No thanks..." 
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
  promoReference$="Matthew 5:39" 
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
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="If somebody strikes you on one cheek, turn and"
   promoLineB$="offer "+Him$(g)+" the other. Prove that you can take it!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="With every blow, "+Lower$(He$(g))+"'ll be clocking up more and"
   promoLineB$="more bad karma while yours is being worked off..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="You should LOVE your enemies! Feel sorry for"
   promoLineB$="them because they're only hurting themselves..."
  EndIf
  If promoTim>1625 And promoTim<9975 Then ChangeRelationship(charStar,pChar(promoActor(2)),1) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 124. NON-VIOLENCE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=124
  promoReference$="Matthew 5:39" 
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
   promoLineB$="life of an animal and denying your divine potential..."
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
  promoReference$="Luke 6:27-36" 
  g=GetGender(charPromoVariable(pChar(promoActor(2))))
  v=charPlayer(charPromoVariable(pChar(promoActor(2))))
  namer$=Lower$(weapName$(weapType(pHolding(v))))
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$=charName$(charStar)+", don't worry about your stolen "+namer$+"!"
   promoLineB$="You possess something greater than that..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$=charName$(charPromoVariable(pChar(promoActor(2))))+" only stole it because "+Lower$(He$(g))+" NEEDS"
   promoLineB$="it! "+He$(g)+"'s like a baby crying for its milk..."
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
  promoReference$="Luke 6:27-36"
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
   promoLineB$="A Godly "+Lower$(Man$(g))+" GIVES of what "+Lower$(He$(g))+" has in abundance..."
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
  promoReference$="Matthew 12:24-28"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I bet "+charName$(charJesus)+" told you that 'sin' is a bad thing,"
   promoLineB$="but it doesn't necessarily have to be that way..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$=He$(g)+" just doesn't want you to know how powerful it can"
   promoLineB$="make you! "+He$(g)+" wants to keep all the power for "+Lower$(Him$(g))+"self..."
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
  promoReference$="Matthew 12:24-28"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I see that "+charName$(charJesus)+" has taught you the secrets of"
   promoLineB$="'nourishment'? That can you serve you well..."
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
  promoReference$="Matthew 12:24-28"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I see that "+charName$(charJesus)+" has taught you the secrets of"
   promoLineB$="'magnetism'? That can you serve you well..."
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
  promoReference$="Matthew 12:24-28"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I see that "+charName$(charJesus)+" has taught you the secrets of"
   promoLineB$="'weightlessness'? That can you serve you well..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="But I bet "+Lower$(He$(g))+" didn't tell you that you can"
   promoLineB$="use it to throw other people into the air!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="With that power at your finger tips, you can"
   promoLineB$="send away anybody that causes you trouble..."
  EndIf
  If promoTim>975 And promoTim<9975 Then ChangeRelationship(charStar,charSatan,1) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 131. DARK SIDE OF SPEED ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=131
  promoReference$="Matthew 12:24-28"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I see that "+charName$(charJesus)+" has taught you how to"
   promoLineB$="move quickly? That can you serve you well..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="But I bet "+Lower$(He$(g))+" didn't tell you that you can"
   promoLineB$="use it to move people wherever you wish!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="With that power at your finger tips, you can"
   promoLineB$="push away anybody that gets on your nerves..."
  EndIf
  If promoTim>975 And promoTim<9975 Then ChangeRelationship(charStar,charSatan,1) : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 132. DARK SIDE OF MANIFESTATION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=132
  promoReference$="Matthew 12:24-28"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I see that "+charName$(charJesus)+" has taught you the secrets of"
   promoLineB$="'manifestation'? That can you serve you well..."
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
  promoReference$="Matthew 12:24-28"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="I see that "+charName$(charJesus)+" has taught you how to"
   promoLineB$="become strong? That can you serve you well..."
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
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 134. UNDERCOVER JESUS (ABUSED) ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=134
  promoReference$="John 1:10"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$="Hey, "+charName$(charStar)+", what are you doing?! It's ME, "+charName$(charJesus)+"!"
   promoLineB$="Why would you attack somebody that asked for help?"
   pSitAgenda(promoActor(2))=0
   If promoTim>25 And promoEffect=0
    ProduceSound(0,sMiracle,22050,1)
    CopyChar(no_chars,charJesus)
    ApplyCostume(promoActor(2))
    HealInstantly(promoActor(2))
    promoEffect=1
   EndIf
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$="Sorry, Master, I had no idea it was you!"
   promoLineB$="How did you change your appearance like that?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="I thought you understood that EVERYTHING is me!"
   promoLineB$="Do you only respect people that look like me?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="I was testing you - and I'm disappointed with what"
   promoLineB$="I find! No disciple of mine could be so heartless..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="It's important to show compassion to all people."
   promoLineB$="You never know why they've shown up in your life..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Appearances are only skin deep. You can change yours"
   promoLineB$="at will and walk in the shoes of somebody else..."
  EndIf
  If promoTim>1950 And promoTim<9975
   powerLearned(11)=1 : powerLearned(13)=1  
   gamStory=62 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 135. THE DENIALS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=135
  ;intro
  promoReference$="John 18:17"
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="No, I don't know "+charName$(charJesus)+"!" : promoOptionB$="Yes, what of it?" 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,-1)
   promoLineA$="Hey, "+charName$(charStar)+", aren't you a follower of "+charName$(charJesus)+"?"
   promoLineB$="You should be arrested along with your Master!"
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
     If pChar(count)<>charStar And pChar(count)<>charJesus And FindDisciple(pChar(count))=0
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
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 136. THANKED BY PILATE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=136
  promoReference$="Matthew 26:14-16"
  g=GetGender(charStar)
  pSitAgenda(promoActor(1))=0
  pSitAgenda(promoActor(2))=0
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$=charName$(charStar)+", I'd like to thank you for your part"
   promoLineB$="in bringing "+charName$(charJesus)+" to justice! Have this money..."
   If promoTim>175 Then HandOver(promoActor(2),promoActor(1))
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="I don't want your money! I feel bad enough about"
   promoLineB$="it as it is. I don't want "+Lower$(His$(g))+" blood on my hands..."
   If promoTim>450 And pHolding(promoActor(1))>0 And pAnim(promoActor(1))<>52 Then ChangeAnim(promoActor(1),52)
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="It's no concern of mine now! Do what you want"
   promoLineB$="with the money. I've washed my hands of "+Him$(g)+"..."
  EndIf
  If promoTim>975 And promoTim<9975  
   ChangeRelationship(charStar,charPilate,1)
   charSoul(charStar)=-1000 : promoTim=9975
  EndIf
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 137. CROSS DESTINATION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=137
  If promoTim<325
   Speak(promoActor(3),promoActor(1),1,1)
   promoLineA$="Alright, "+charName$(charStar)+", that will do. You can get out of"
   promoLineB$="here now. You don't want to see what happens next!"
   If promoTim>175 And pHolding(promoActor(1))>0 And pAnim(promoActor(1))<>52 Then ChangeAnim(promoActor(1),52)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="It's OK, "+charName$(charStar)+", you can leave me now."
   promoLineB$="You've given me all the support I could ask for..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,-1) : g=GetGender(charMary)
   promoLineA$="Go and find my "+Lower$(Mother$(g))+" and tell "+Lower$(Him$(g))+" what has become"
   promoLineB$="of "+Lower$(His$(g))+" "+Lower$(Son$(GetGender(charJesus)))+". The one that bore me must see my death..."
  EndIf
  If promoTim>975 And promoTim<9975 Then promoTim=9975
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
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, lead a rebellion!" : promoOptionB$="No, calm down..." 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,4)
   promoLineA$="Hey, "+charName$(charStar)+", aren't you tired of being"
   promoLineB$="pushed around by these Roman soldiers?!"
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
   promoLineB$="behind! Let's restore power to the people..."
  EndIf
  If promoStage=3 And promoTim>325 And promoTim<625
   Speak(v,cyc,1,1)
   If promoEffect=0
    For count=1 To no_plays
     If pChar(count)<>charStar And pChar(count)<>charJesus And FindDisciple(pChar(count))=0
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
     If charRole(pChar(rioter))=0 And rioter<>cyc And pChar(rioter)<>charJesus And FindDisciple(pChar(rioter))=0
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
  promoReference$="Matthew 19:11-12"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="Don't get too attached to the opposite sex,"
   promoLineB$=charName$(charStar)+"! The flesh is bad for the spirit..."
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
  promoReference$="Luke 9:60"
  g=GetGender(pChar(promoActor(3)))
  If promoTim<325
   Speak(promoActor(1),promoActor(3),3,4)
   promoLineA$="Master, look - this poor "+Lower$(Man$(g))+" has died!"
   promoLineB$="What are we going to do about it?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="Leave the spiritually dead to bury the physically"
   promoLineB$="dead! What happens to the flesh is not our concern..."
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
  promoOptionA$="Yes, please heal me!" : promoOptionB$="No, don't bother..." 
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
   promoLineA$="Just allow me to adjust your molecular"
   promoLineB$="structure and you'll be as good as new!"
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
  promoReference$="Luke 8:45-46"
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
  promoReference$="Matthew 16:1-4"
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, perform a miracle..." : promoOptionB$="No, you're not worthy!" 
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
   promoLineA$="Haha, I knew you wouldn't be able to it!"
   promoLineB$="Everybody knows there's no such thing as miracles..."
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975 Then promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 149. THE DOWNSIDE OF SIN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=149
  promoReference$="Mark 9:50"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$=charName$(charStar)+", I notice that you're weighed down"
   promoLineB$="by bad karma? That will limit your potential..."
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
   promoLineB$="you! You have to rise above your temptations..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,1)
   promoLineA$="That bad karma will be worked out over time, but"
   promoLineB$="you can speed up the process through meditation..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Your sins may drown out the voice of God at"
   promoLineB$="first, but you'll hear it if you persevere..."
  EndIf
  If promoTim>1950 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 150. JESUS OFFERS FORGIVENESS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=150
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, please forgive my sins!" : promoOptionB$="No, I don't need forgiveness..." 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,1,2)
   promoLineA$=charName$(charStar)+", I perceive that your spiritual"
   promoLineB$="progress is being held back by bad karma!"
  EndIf
  If promoStage=0 And promoTim>350 And promoTim<650
   Speak(v,cyc,2,4)
   promoLineA$="Would you like me to forgive your sins"
   promoLineB$="so that you can start with a clean slate?"
  EndIf
  If promoStage=0 And promotim>650 Then camFoc=cyc
  If promoStage=0 And promoTim>675 Then promoStage=1 : foc=1 : keytim=20
  ;responses
  If promoStage=2 And promoTim>325 And promoTim<625
   Speak(v,cyc,3,1) : pEyes(cyc)=3
   pReachAgenda(v)=25 : chWordTargetVol#=0.5
   If promoEffect=0
    charMind(pChar(cyc))=charMind(pChar(cyc))+100
    If charSoul(pChar(cyc))<0 Then charSoul(pChar(cyc))=0
    ChangeRelationship(pChar(cyc),pChar(v),1)
    promoEffect=1
   EndIf
   promoLineA$="OK, I'll take your bad karma onto myself."
   promoLineB$="Just make sure I never have to do this again!"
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
  promoReference$="Matthew 15:11"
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
   promoLineB$="creatures' can be a very spiritual process..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="When you consume food, the food becomes you"
   promoLineB$="and lives on! It's a simple exchange of energy..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="The concern is that energy taken from meat"
   promoLineB$="is second hand - and therefore of less value..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="All energy comes from the sun - whether it's the plant"
   promoLineB$="that basked in its light or the animal that ate it!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="If you consume energy at its source then it will"
   promoLineB$="be purer and better for your spiritual progress..."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Eventually, you'll discover the benefits of"
   promoLineB$="fasting and will barely need to eat at all!"
  EndIf
  If promoTim>2925 And promoTim<9975 Then promoTim=9975
 EndIf 
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 152. GROUP MEDITATION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=152
  ;intro
  cyc=promoActor(1) : v=promoActor(2)
  promoOptionA$="Yes, sit with me!" : promoOptionB$="No, go away..." 
  If promoStage=0 And promoTim<325
   Speak(v,cyc,3,-1)
   promoLineA$="Hey, "+charName$(charStar)+", I'm a follower of "+charName$(charJesus)+" too!"
   promoLineB$="Do you mind if I meditate alongside you?"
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
   promoLineA$="Fine - in that case, I won't share the"
   promoLineB$="secret "+charName$(charJesus)+" told me about meditation!"
  EndIf
  If promoStage=>2 And promoTim>625 And promoTim<9975
   If promoStage=2 Then pSitAgenda(v)=750
   promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 153. NON-ATTACHMENT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=153
  promoReference$="Mark 10:24-25"
  namer$=Lower$(weapName$(weapType(charPromoVariable(charStar))))
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="Don't get too attached to that "+namer$+","
   promoLineB$=charName$(charStar)+"! You can't take it with you..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$="Possessions may give you the illusion of"
   promoLineB$="happiness, but they eat away at your soul..."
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
  promoReference$="Matthew 26:52"
  namer$=Lower$(weapName$(weapType(charPromoVariable(charStar))))
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$=charName$(charStar)+", what are you planning to do"
   promoLineB$="with that "+namer$+"?! No good can come of it..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5) : g=GetGender(charStar)
   promoLineA$=He$(g)+" who lives by the "+namer$+" will DIE by the same"
   promoLineB$="fate! You're literally bringing it on yourself..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="Weapons may give you the illusion of being 'safe',"
   promoLineB$="but they actually take your mind to a dark place..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="When you own a weapon, you DISOWN yourself!"
   promoLineB$="You cast yourself as a trembling little animal..."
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
  promoReference$="Acts 2:13-15"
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
   promoLineB$="of nature? They will never let you down..."
  EndIf
  If promoTim>1300 And promoTim<9975 Then promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 156. WARNING FROM THE CROSS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=156
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Don't disobey the Romans, "+charName$(charStar)+"!"
   promoLineB$="Just look at what they did to me!"
  EndIf
  If promoTim>325 And promoTim<9975 Then promoTim=9975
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

;CREATE FELLOWSHIP AMONG DISCIPLES
Function CreateFellowship()
 ChangeRelationship(charJesus,charStar,1)
 For cyc=1 To 10
  ChangeRelationship(charDisciple(cyc),charStar,1)
  ChangeRelationship(charDisciple(cyc),charJesus,1)
  For v=1 To 10
   ChangeRelationship(charDisciple(cyc),charDisciple(v),1)
  Next
 Next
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