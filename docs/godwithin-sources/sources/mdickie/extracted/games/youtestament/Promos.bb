;//////////////////////////////////////////////////////////////////////////////
;------------------------- JESUS PROJECT: STORYLINES --------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////////////////////////////
;------------------------------ DISPLAY PROMO ---------------------------------
;//////////////////////////////////////////////////////////////////////////////
Function DisplayPromo()
 ;reset speaking status
 promoSpeaker=0
 promoLineA$="" : promoLineB$=""
 promoReference$=""
 ;introduce widescreen
 factor#=100
 If promoTim=<25 Then factor#=GetPercent#(promoTim,25)
 If promoTim=>9975 Then factor#=GetPercent#(10000-promoTim,25)
 If factor#<0 Then factor#=0
 If factor#>100 Then factor#=100
 Color 0,0,0 : Rect rX#(0),rY#(0),rX#(800),rY#(PercentOf#(60,factor#)),1
 Color 0,0,0 : Rect rX#(0),rY#(600)-rY#(PercentOf#(120,factor#)),rX#(800),rY#(600),1
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 1. JOHN THE BAPTIST PREACHES ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=1
  promoReference$="John 1:19-28"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(3),1,5)
   promoLineA$="People of Israel, listen to what I have to say."
   promoLineB$="Repent, for the Kingdom of God is upon you!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(4),2,5)
   promoLineA$="The water I baptize you with is symbolic, but there"
   promoLineB$="is one among you who will demonstrate TRUE purity!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(5),3,5)
   promoLineA$="As Isaiah foretold, "+Lower$(He$(g))+" will 'straighten the way'"
   promoLineB$="and allow the energy of God to surge through you!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(6),2,5)
   promoLineA$="It is "+Him$(g)+" that you must follow now."
   promoLineB$="I must decrease so that "+Lower$(He$(g))+" may increase..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="But who is this saviour of which you speak?"
   promoLineB$="You talk in riddles like all of the others!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="You hear 'riddles' because your mind is weak!"
   promoLineB$="Those who listen have heard all that they need..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="Open your mind and trust your instincts. Few will"
   promoLineB$="ever have the opportunity that lies before you..."
  EndIf
  If promoTim>2275 And promoTim<9975
   ChangeRelationship(charStar,charBaptist,1)
   ChangeRelationship(charJesus,charBaptist,1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 2. THE FALSE PROPHET ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=2
  promoReference$="Matthew 17:28"
  g=GetGender(charFalseProphet)
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$="Hey, I see you've attracted quite a following!"
   promoLineB$="Are you the teacher that people are talking about?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="No, I'm not a mere 'teacher' - I'm God "+Him$(g)+"self!"
   promoLineB$="I've incarnated on Earth to teach you a lesson!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="See how these people worship at my feet?"
   promoLineB$="They sense that a God walks among them!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="And do you see how finely dressed I am?"
   promoLineB$="Only God "+Him$(g)+"self could spin such a garment!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(2),2,4)
   promoLineA$="But what have you taught these people?"
   promoLineB$="The Baptist said you would reveal God to us?"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="You're not worthy of my divine teachings!"
   promoLineB$="You need to pay tribute to your Master..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),2,2)
   promoLineA$="Go forth and bring me a gift. It's the only"
   promoLineB$="way to know that you are a true disciple..."
  EndIf
  If promoTim>2275 And promoTim<9975 
   If gamStory<3 Then gamStory=3
   promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 3. IN THE PRESENCE OF GREATNESS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=3
  promoReference$="Luke 17:20-21"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,2)
   promoLineA$="How can you sit there like a filthy beggar"
   promoLineB$="when the Messiah himself walks among us?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="If you're looking for God, you would do better to"
   promoLineB$="look WITHIN yourself. That's where it dwells..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="You're more likely to find a prophet in the"
   promoLineB$="quiet of the desert than the bustle of a city..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$="Why would a king slum it in the wilderness?"
   promoLineB$="The only thing that 'reigns' there is DEATH!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Exactly - the flesh dies but the spirit lives!"
   promoLineB$="Therefore, what survives is not of this world..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Head for the desert and see what you find. You may"
   promoLineB$="discover that you're closer to God than you think..."
  EndIf
  If promoTim>1950 And promoTim<9975 Then gamStory=4 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 4. THE TEMPTATIONS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=4
  promoReference$="Matthew 4:1-11"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,1)
   promoLineA$="You again?! You think camping out in the desert"
   promoLineB$="makes you the saviour that we're looking for?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="If you're really the Messiah, turn this dust"
   promoLineB$="into bread and give us all something to eat!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="A man cannot live by bread alone - only by the"
   promoLineB$="energy that makes it 'bread' in the first place..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="If you're so close to God then why bother meditating?"
   promoLineB$="Snap out of it and talk to me like a normal person!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Don't push your luck! If you take your Father"
   promoLineB$="for granted then he'll make his home elsewhere..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(1),promoActor(2),1,5)
   promoLineA$="But why bother with any of this? If you're so powerful"
   promoLineB$="then march back there and rule the people by force!"
  EndIf 
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="A civilization created by force crumbles by it too!"
   promoLineB$="Lasting change requires that people change themselves..."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(1),promoActor(2),2,1)
   promoLineA$="And that's what you're going to do? Show us how to change"
   promoLineB$="ourselves? I've waited a long time for that opportunity..."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="I promise you, the day you have waited for is at hand!"
   promoLineB$="But please leave me now. I must prepare myself..."
  EndIf
  If promoTim>2925 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 5. THE CHOSEN PEOPLE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=5
  promoReference$="Matthew 15:26"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$="I'm glad I found you! I haven't been able to stop"
   promoLineB$="thinking about the words we exchanged in the desert..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),2,5)
   promoLineA$="I want you to teach me what you were doing back"
   promoLineB$="there? I believe it's my destiny to find out!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$="Sorry, but it's MY destiny to look after the lost"
   promoLineB$="sheep of Israel! I sense that you don't belong here?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,5)
   promoLineA$="The Jewish people are uniquely qualified to hear my"
   promoLineB$="message. They've developed great faith over centuries!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="I will reap a great harvest from their fertile minds."
   promoLineB$="Would you have me take that and throw it to the dogs?!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(1),promoActor(2),1,1)
   promoLineA$="Even dogs eat the crumbs that fall from the master's"
   promoLineB$="table! I doubt that God sees the division you speak of?"
  EndIf 
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,3)
   promoLineA$="The force is strong with you! You have answered well."
   promoLineB$="You're the rock upon which I will build a great house..."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Meet me in Galilee and I will initiate you along with"
   promoLineB$="the others. See to it that you remain pure until then..."
  EndIf
  If promoTim>2600 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1)
   If charSoul(charStar)<0 Then charSoul(charStar)=0
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 6. THE ART OF MEDITATION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=6
  promoReference$="John 3:3-8"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="Master, you said to meet you here? You promised"
   promoLineB$="to explain what you were doing in the desert?"
   If pAnim(promoActor(1))<20 Then ChangeAnim(promoActor(1),20)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$=charName$(charStar)+", today you will be born again! What"
   promoLineB$="I'm about to say will change your life forever..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="No man can see God unless he becomes LIKE God!"
   promoLineB$="A perfect vessel through which divinity flows..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="If you want to connect with God, don't sit like other men!"
   promoLineB$="Keep sitting until you assume a different posture..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Close your TWO eyes to the outside world and open"
   promoLineB$="your THIRD eye to an 'inner' world - the real world!"
   pBlinkTim(promoActor(2))=100
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Concentrate your efforts at the base of the spine and"
   promoLineB$="you will generate spiritual energy called 'prana'..."
   pSitAgenda(promoActor(2))=375 : chWordTargetVol#=0.25
  EndIf 
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="This energy can then be sent throughout your body"
   promoLineB$="to nourish any vine that you wish to bear fruit!"
   pSitAgenda(promoActor(2))=625 : chWordTargetVol#=0.5
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Alas, there may be no such fruit on the branches at"
   promoLineB$="this early stage - but there will be if you persevere!"
   pSitAgenda(promoActor(2))=125
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="I've already given you a lot to think about."
   promoLineB$="Go and experiment and we'll talk more later..."
  EndIf
  If promoTim>2925 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(1)=1
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 7. WATER IN THE WELL ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=7
  promoReference$="John 4:10-15"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="I see you've come to the well to quench your thirst?"
   promoLineB$="If you drink of this water you will be thirsty again..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Just like if you eat the fruits of the earth you will"
   promoLineB$="hunger again. What if I told you there was another way?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="Where is this 'everlasting' water of which you speak?"
   promoLineB$="Give it to me so that I'm no longer a slave to the world!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="I already have given it to you! Did I not teach you how"
   promoLineB$="to fill the veins of your body with a different substance?"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(2),2,-1)
   promoLineA$="The 'spiritual energy' that I generate in meditation?"
   promoLineB$="As fun as that is, it does nothing for my physical needs!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Only because no such power had been awakened in you!"
   promoLineB$="But now it has and that energy can be converted..."
  EndIf 
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Hold your attention on the left branch of the 2nd"
   promoLineB$="chakra and you will automatically nourish your senses..."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="But be careful - it's not the best use of your precious"
   promoLineB$="spiritual energy! You should still eat from time to time..."
  EndIf
  If promoTim>2600 And promoTim<9975 
   ChangeRelationship(charJesus,charStar,1) : powerLearned(2)=1
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 8. NOT MY TIME ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=8
  promoReference$="John 2:2-12"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),3,-1) : g=GetGender(charJesus)
   promoLineA$=charName$(charJesus)+", the feast is running short of wine!"
   promoLineB$="Perhaps you should bring God to the table?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),1,-1)
   promoLineA$="What are you asking of me? My time hasn't come yet!"
   promoLineB$="There would be chaos if these people saw a miracle..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),promoActor(2),2,-1)
   promoLineA$="Do you think I ask for myself and the other guests?"
   promoLineB$="It is your followers that need their cups filled..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(3),promoActor(1),3,-1)
   promoLineA$="Do whatever this man tells you to do and you will be"
   promoLineB$="doing God's work! You haven't seen anything yet..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Very well, go out and bring any item back to me."
   promoLineB$="Whatever it is, it will be cause for celebration!"
  EndIf
  If promoTim>1625 And promoTim<9975 
   ChangeRelationship(pChar(promoActor(2)),pChar(promoActor(3)),1)
   ChangeRelationship(pChar(promoActor(1)),pChar(promoActor(3)),1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 9. WATER INTO WINE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=9
  promoReference$="John 14:12"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),2,-1)
   promoLineA$="All I could find was this "+Lower$(weapName$(weapType(charPromoVariable(charStar))))+"."
   promoLineB$="I'm not sure what it brings to the occasion?"
  EndIf
  pSitAgenda(promoActor(2))=0
  If promoTim>300 Then HandOver(promoActor(1),promoActor(2))
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="How did you do that?! The "+Lower$(weapName$(weapType(charPromoVariable(charStar))))+" turned into a cup"
   promoLineB$="of wine right before my eyes! What happened there?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Why do you marvel? You handed me a piece of clay and"
   promoLineB$="I simply re-shaped it to serve a different purpose..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$="That wasn't 'clay'! I touched it with my own hands!"
   promoLineB$="It was REAL! I don't understand how that happened?"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="One day you will realize that ALL things are 'clay'!"
   promoLineB$="Everything in this world is made of the same substance..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="And that substance can be manipulated by anyone that"
   promoLineB$="is in tune with it. You'll see greater things than this!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="But for now, this will serve you well. Go and meditate"
   promoLineB$="at the very highest level and see what you make of it..."
  EndIf
  If promoTim>2275 And promoTim<9975 
   ChangeRelationship(charJesus,charStar,1) : powerLearned(17)=1
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 10. THE FOLLOWING ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=10
  promoReference$="Matthew 14:13-14"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="Master, I see you've attracted the following you"
   promoLineB$="deserve! Where did all these people come from?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="It is no coincidence that the sheep flock to the"
   promoLineB$="shepherd! They're drawn here for a greater purpose..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="People think it is THEY who choose a guru, but it"
   promoLineB$="is HE who chooses THEM! Just like I chose you..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),2,-1)
   promoLineA$="You mean these people would not be here if you"
   promoLineB$="did not will it? How can you control their minds?"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="If you pour energy into the right branch of the"
   promoLineB$="2nd chakra, people will be drawn to that vibration..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="It's useful if you have someone to find or a message"
   promoLineB$="to impart. But be careful about who you draw near!"
  EndIf
  If promoTim>1950 And promoTim<9975
   CreateFellowship() : powerLearned(4)=1
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 11. FEEDING THE FIVE THOUSAND ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=11
  promoReference$="John 6:5-15"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$="Attracting a following is all well and good, but"
   promoLineB$="how are we going to feed all of these people?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$=charName$(charStar)+", you still imagine there's a limit to"
   promoLineB$="what God can do? The only limit is your imagination!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Have I not taught you how to manifest anything you"
   promoLineB$="desire? Make it your desire to feed these people!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Bring forth items of food and share them amongst the"
   promoLineB$="people. You'll reap a spiritual reward when you do!"
   If promoTim>1100 And promoEffect=0
    ProduceSound(p(promoActor(2)),sMiracle,22050,1)
    If pHolding(promoActor(2))=0 
     ManifestItem(Rnd(2,6),pLimbX#(promoActor(2),21),pLimbY#(promoActor(2),21),pLimbZ#(promoActor(2),21),promoActor(2))
    EndIf
    ;ManifestItem(Rnd(2,6),pX#(promoActor(2)),pY#(promoActor(2))+20,pZ#(promoActor(2))+20,0)
    ;ManifestItem(Rnd(2,6),pX#(promoActor(2)),pY#(promoActor(2))+20,pZ#(promoActor(2))-20,0)
    ;ManifestItem(Rnd(2,6),pX#(promoActor(2))+20,pY#(promoActor(2))+20,pZ#(promoActor(2)),0)
    ;ManifestItem(Rnd(2,6),pX#(promoActor(2))-20,pY#(promoActor(2))+20,pZ#(promoActor(2)),0)
    promoEffect=1
   EndIf
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Sharing is a Godly act. Only empty people need"
   promoLineB$="filling! That which is already full spills over..."
  EndIf
  If promoTim>1625 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1)
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 12. THE VIOLENT MAN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=12
  promoReference$="Luke 4:31-37"
  g=GetGender(pChar(promoActor(2)))
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$="This wretched beast keeps attacking us for no reason!"
   promoLineB$="What's the matter with "+Him$(g)+"? "+He$(g)+" never used to be like this..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="I hate you all! I want to see you all dead! Screw"
   promoLineB$="the Roman Empire too! I'm not scared of the cross!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),promoActor(2),1,-1)
   promoLineA$="May all evil impulses be removed from this "+Lower$(Man$(g))+"'s mind!"
   promoLineB$="Away with the clouds of insanity! Let purity return!"
   pReachAgenda(promoActor(3))=25
   If promoTim>825 Then camFoc=promoActor(2)
   If promoTim>850 And promoEffect=0
    ProduceSound(p(promoActor(2)),sMiracle,22050,1)
    pDizzyTim(promoActor(2))=350 : charMind(pChar(promoActor(2)))=1000
    For char=1 To no_chars
     ChangeRelationship(pChar(promoActor(2)),char,0)
     charAngerTim(pChar(promoActor(2)),char)=0
    Next
    ChangeRelationship(pChar(promoActor(2)),pChar(promoActor(3)),1)
    promoEffect=1
   EndIf
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),0,3,-1)
   promoLineA$="Who said that? Where am I? What's going on?"
   promoLineB$="I remember being angry but I forget why!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(3),promoActor(2),3,-1)
   promoLineA$="You were lost but have now been found!"
   promoLineB$="Take it easy until your memory returns..."
  EndIf
  If promoTim>1625 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 13. LEARNING HYPNOSIS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=13
  promoReference$="Luke 4:31-37"
  g=GetGender(charViolent) 
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,-1) 
   promoLineA$="Master, what was wrong with that "+Lower$(Man$(g))+" and how did"
   promoLineB$="you resolve it? I've never seen anything like that!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="The human mind is a fragile thing! It often buckles"
   promoLineB$="under the stresses and strains of a worldly life..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="When it's not functioning properly, even the greatest"
   promoLineB$="of souls can no longer exert an influence over the body!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="I reached into "+Lower$(His$(g))+" mind and removed all the negativity"
   promoLineB$="swirling around it. "+His$(g)+" soul could then resume control..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="You can access this power for yourself by meditating"
   promoLineB$="on the central chamber of the 2nd chakra..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Upon activating it, the power will be charged to your"
   promoLineB$="left hand - ready to restore sanity to whomever you wish!"
  EndIf
  If promoTim>1950 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(3)=1
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 14. MESSAGE FROM MARY ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=14
  promoReference$="Luke 8:19-20"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$=charName$(charStar)+", you see my "+Lower$(Son$(g))+" more than I do!"
   promoLineB$="We need to hear "+Lower$(His$(g))+" soothing words too..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Next time you see "+Him$(g)+", can you tell "+Him$(g)
   promoLineB$="to return to "+Lower(His$(g))+" family here in "+areaName$(gamLocation)+"?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="Blessed is the womb that bore "+Him$(g)+"!"
   promoLineB$="It would be an honour to do as you ask..."
  EndIf
  If promoTim>975 And promoTim<9975 Then ChangeRelationship(charMary,charStar,1) : gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 15. I HAVE NO FAMILY ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=15
  promoReference$="Luke 8:21"
  g=GetGender(charMary)
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="Master, I bring news from your "+Lower$(Mother$(g))+" in Nazareth!"
   promoLineB$=He$(g)+"'d like to see you, so I said you'd return there..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="You must be mistaken because I have no "+Lower$(Mother$(g))+"!"
   promoLineB$="I have all the 'family' I need right here..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,-1) : g=GetGender(charJesus)
   promoLineA$="Please understand that my life is not my own."
   promoLineB$="I'm not a worldly "+Lower$(Man$(g))+" with worldly responsibilities..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="I see EVERYONE and EVERYTHING as my 'family'!"
   promoLineB$="Yes, I love that "+Lower$(Man$(g))+" - but no more than any other..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Besides, I can't go back there now. Too much"
   promoLineB$="has changed. They wouldn't understand me..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),1,-1) : g=GetGender(charJesus)
   promoLineA$="The people you grew up with only see you one"
   promoLineB$="way! They're part of the past - not the future..."
  EndIf
  If promoTim>1950 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1)
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 16. HEALING THE LEPER ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=16
  promoReference$="Matthew 8:1-4"
  g=GetGender(charLeper)
  If promoTim<325
   Speak(promoActor(3),promoActor(2),3,-1) : g=GetGender(charViolent)
   promoLineA$=charName$(charJesus)+", please heal my diseased flesh like"
   promoLineB$="you healed that tormented "+Lower$(Man$(g))+"'s mind!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$="Master, stay away from this wretched creature!"
   promoLineB$=He$(g)+" suffers with leprosy! We could catch it too..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$=charName$(charStar)+", do you imagine there's any ailment"
   promoLineB$="that I cannot cure? Any fate I cannot avoid?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),3,-1)
   promoLineA$="By the power of God, I cleanse your diseased flesh!"
   promoLineB$="May your outer form be as pure as the soul within..."
   pReachAgenda(promoActor(2))=25
   If promoTim>1150 Then camFoc=promoActor(3)
   If promoTim>1175 And promoEffect=0
    ProduceSound(p(promoActor(3)),sMiracle,22050,1)
    HealInstantly(promoActor(3))
    charHealth(pChar(promoActor(3)))=1000
    charMind(pChar(promoActor(3)))=1000
    charSoul(pChar(promoActor(3)))=1000
    ChangeRelationship(pChar(promoActor(2)),pChar(promoActor(3)),1)
    promoEffect=1
   EndIf
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(3),promoActor(2),3,-1)
   promoLineA$="It's a miracle! My skin is as clean as it ever was"
   promoLineB$="and my ailments are gone! How can I ever thank you?"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(3),2,-1)
   promoLineA$="Your outer appearance was symptomatic of the corruption"
   promoLineB$="within! Go and sin no more lest you suffer a worse fate..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="The minds of the people are as diseased as this "+Lower$(Man$(g))+"'s"
   promoLineB$="skin! Let us go to the temple to see them at prayer..."
  EndIf
  If promoTim>2275 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 17. CLEANSING THE TEMPLE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=17
  promoReference$="John 2:13-22"
  If promoTim<325
   Speak(promoActor(2),promoActor(3),1,-1)
   promoLineA$="Why are you trading in the temple? This is my Father's"
   promoLineB$="house and you have turned it into a den of thieves!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(4),1,-1)
   promoLineA$="It is written that the sanctity of this place should"
   promoLineB$="consume you! All you 'consume' is yet more possessions!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(5),1,-1) 
   promoLineA$="You have desecrated this temple as surely as you"
   promoLineB$="have desecrated the temple of your own body!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(6),1,-1)
   promoLineA$="If you cannot drive out your own materialistic"
   promoLineB$="desires then I will drive them out for you!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(3),1,-1)
   promoLineA$="Destroy this temple and I will rebuild it anew!"
   promoLineB$="The next one won't be made of stone..."
  EndIf
  If promoTim>1625 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1 
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 18. RIGHTEOUS ANGER ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=18
  promoReference$="Luke 12:49-53"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$="Master, why did you lash out at those people?"
   promoLineB$="It contradicts everything you ever taught us!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Don't think that I have come to bring 'peace'. I have"
   promoLineB$="come to bring CHANGE - and change requires upheaval!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="I'm not a serpent that bites, but I do HISS!"
   promoLineB$="You have to stand up for what you believe in..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="If you ever need the courage to do so, meditate"
   promoLineB$="on the 7th chakra and you will become strong!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="In that state, nobody can bring harm to you."
   promoLineB$="All you have to worry about is hurting others!"
  EndIf
  If promoTim>1625 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(18)=1
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 19. SENT TO GET A SACRIFICE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=19
  promoReference$="Luke 2:22-24"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Perhaps we should honour the customs of the temple"
   promoLineB$="so that people don't get the wrong impression?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Not all of their traditions are bad! Rituals can"
   promoLineB$="help to focus the mind on spiritual matters..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="Go and find the most valuable possession you can"
   promoLineB$="and we'll sacrifice it as a gesture of goodwill..."
  EndIf
  If promoTim>975 And promoTim<9975 Then ChangeRelationship(charJesus,charStar,1) : gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 20. RIDICULED FOR THE SACRIFICE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=20
  promoReference$="Luke 21:1-4"
  g=GetGender(charStar)
  namer$=Lower$(weapName$(weapType(charPromoVariable(charStar))))
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="Master, I've brought this "+namer$+" to sacrifice!"
   promoLineB$="Let us place it here as a symbol of our respect..."
   If promoTim>175 And pHolding(promoActor(1))>0 And pAnim(promoActor(1))<20 Then ChangeAnim(promoActor(1),52)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(1),1,-1)
   promoLineA$="Haha, look at this pathetic creature!"
   promoLineB$="All "+Lower$(He$(g))+" had to sacrifice was that "+namer$+"..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),1,-1) 
   promoLineA$="Shame on you! I tell you, this "+Lower$(Man$(g))+"'s sacrifice"
   promoLineB$="was greater than any other in the temple!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(4),1,-1) 
   promoLineA$="You all gave of what you had to SPARE,"
   promoLineB$="but "+charName$(charStar)+" offered what little "+Lower$(He$(g))+" OWNS!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(5),1,-1) 
   promoLineA$="Do you think that God cares about any of this?"
   promoLineB$="God requires NOTHING! She already IS everything..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(6),1,-1) 
   promoLineA$="You're invited to sacrifice of YOURSELF for"
   promoLineB$="YOURSELF! It doesn't concern anyone else..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),1,-1) 
   promoLineA$="Evidently you've learnt nothing, and you"
   promoLineB$="remain far from the God you're trying to please..."
  EndIf
  If promoTim>2275 And promoTim<9975
   charSoul(charStar)=charSoul(charStar)+100
   ChangeRelationship(charJesus,charStar,1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 21. DEATH OF JOHN THE BAPTIST ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=21
  promoReference$="Matthew 11:2-5"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$="Baptist, what have you done to deserve the cross?"
   promoLineB$="You were a good man that only ever spoke of peace!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="That's enough to sentence you to death as far as"
   promoLineB$="the Romans are concerned! Their minds are closed..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="Tell me, "+charName$(charStar)+", did you ever find the "+Lower$(Man$(g))+" of"
   promoLineB$="which I spoke? The one who would reveal God to you?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),3,-1) 
   promoLineA$="I think so! I've found a teacher from Nazareth"
   promoLineB$="called "+charName$(charJesus)+". "+He$(g)+" taught me the art of meditation..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="That will serve you well - as it did me! It's the"
   promoLineB$="'way of the Lord'. The way God works through you..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="Keep listening and learning! Never think that you"
   promoLineB$="know everything! You haven't seen anything yet..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="But also prepare to suffer as I have suffered."
   promoLineB$="If you're not of this world, the world rejects you..."
  EndIf
  If promoTim>2275 And pAnim(promoActor(2))=165 Then ChangeAnim(promoActor(2),166) : charHealth(charBaptist)=0
  If promoTim>2350 And promoTim<9975
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 22. JESUS IMPRISONED ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=22
  promoReference$="Matthew 17:24-27"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$="Master, what are you doing inside that cell?!"
   promoLineB$="Are they persecuting you like "+charName$(charBaptist)+"?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),1,-1)
   promoLineA$="Your beloved 'master' hasn't been paying "+Lower$(His$(g))+" taxes!"
   promoLineB$=He$(g)+" thinks it's beneath "+Him$(g)+" to pay tribute to Caesar..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),promoActor(1),1,-1) 
   promoLineA$="If you want to talk to "+Him$(g)+", I suggest you pay on "+Lower$(His$(g))
   promoLineB$="behalf! Bring me some money and "+Lower$(He$(g))+"'ll be released..."
  EndIf
  If promoTim>975 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 23. JESUS BAILED OUT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=23
  promoReference$="Luke 20:20-26"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(1),promoActor(3),1,1)
   promoLineA$="Here's your money! I've paid on "+Lower$(His$(g))+" behalf."
   promoLineB$="Now would you please release "+charName$(charJesus)+"?"
   If promoTim>25 Then HandOver(promoActor(1),promoActor(3))
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(1),1,4)
   promoLineA$="The Roman Empire thanks you for your generous donation!"
   promoLineB$="This will help to build yet more prisons for you animals..."
   v=charPlayer(charJesus) : prison=FindPrison(v,1)
   If promoTim>500 And prison>0 And promoEffect=0
    ProduceSound(limb,sPrison,22050,1) 
    gamPrison(prison)=0 : promoEffect=1
   EndIf
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),1,2) 
   promoLineA$="Master, why did you let them do this to you?!"
   promoLineB$="Couldn't you use your powers to free yourself?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,4) 
   v=charPlayer(charJesus) : prison=FindPrison(v,0)
   If prison>0 And promoEffect=<1
    If pAnim(v)=21 Or pAnim(v)=23 Then ChangeAnim(v,22)
    pAgenda(v)=-1 : pSitAgenda(v)=0
    pTX#(v)=EntityX(FindChild(wArchitecture,"Bars0"+prison)) : pTZ#(v)=EntityZ(FindChild(wArchitecture,"Bars0"+prison))
    If pZ#(v)<-245 Then pTZ#(v)=pTZ#(v)+20 Else pTX#(v)=pTX#(v)+20
    promoEffect=2
   EndIf
   promoLineA$="I already am 'free' - free from the shackles of the"
   promoLineB$="body! No prison can separate me from the kingdom within..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,1) 
   promoLineA$="That's why I let them imprison this body."
   promoLineB$="I knew it would be of no consequence to me..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(1),promoActor(2),1,5) 
   promoLineA$="But it is of 'consequence' to me and everybody else!"
   promoLineB$="Giving in to these people only prolongs the bondage..."
  EndIf
  If promoTim>1975 And promoTim<2225
   Speak(promoActor(2),promoActor(1),1,5) 
   promoLineA$="No, RESISTING them is what prolongs the bondage!"
   promoLineB$="What you resist persists. What you fear comes near..."
  EndIf
  If promoTim>2250 And promoTim<2550
   Speak(promoActor(2),promoActor(1),2,4) 
   promoLineA$="The Romans are worldly people that rule the world because"
   promoLineB$="they have to. It takes a planet to fill their emptiness!"
  EndIf
  If promoTim>2575 And promoTim<2875
   Speak(promoActor(2),promoActor(1),1,5) 
   promoLineA$="So give to them what they require - but give to God what"
   promoLineB$="is God's! Pay tribute to HIS empire in thought and deed..."
  EndIf
  If promoTim>2900 And promoTim<3200
   Speak(promoActor(2),promoActor(1),3,4) 
   promoLineA$="I tell you, one of these empires will perish soon enough"
   promoLineB$="whereas the other will always exist. Which is which?"
  EndIf
  If promoTim>3225 And promoTim<3525
   Speak(promoActor(2),promoActor(1),2,1) 
   promoLineA$="Nonetheless, it seems we've outstayed our welcome down"
   promoLineB$="here! Let us return to the north for your next lesson..."
  EndIf
  If promoTim>3525 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1)
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 24. WALKING ON WATER ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=24
  promoReference$="John 6:16-21"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="Master, is that you walking on the water?!"
   promoLineB$="I don't believe it! How come you're not sinking?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Have I not taught you greater things than this?"
   promoLineB$="Why do you marvel at the most basic of principles?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="I've simply altered the molecular structure of my"
   promoLineB$="body to make it weigh very little! You can do it too..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="Focus your energy on the left branch of the 3rd chakra"
   promoLineB$="and you'll be able to walk on thin air - never mind water!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="But do remember the symbolism of this power. We 'walk'"
   promoLineB$="on that which others 'drown' in. Do you understand?"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="The power is a by-product of being on top of life!"
   promoLineB$="Only those that are burdened with ignorance sink..."
  EndIf
  If promoTim>1950 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(5)=1
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 25. SHOWING RESTRAINT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=25
  promoReference$="John 3:23-25"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="You're reaching a critical stage in your progress,"
   promoLineB$=charName$(charStar)+". With great power comes great responsibility..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="The more powerful you become, the more Satan will"
   promoLineB$="be drawn into your life - like a moth to a flame!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="You must resist the temptation to use your powers for"
   promoLineB$="evil. Otherwise they'll disappear as quickly as they came!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="That includes showing off to the public. You must"
   promoLineB$="be careful about when and where you perform miracles..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="Very few people are capable of comprehending these things!"
   promoLineB$="Attracting undue attention will only make your life harder..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="Forget about mere mortals and seek the approval of God!"
   promoLineB$="Only then will your destiny stay on the right track..."
  EndIf
  If promoTim>1950 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1)
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 26. THE POSSESSED MAN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=26
  promoReference$="Mark 5:1-16"
  g=GetGender(pChar(promoActor(2)))
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$=charName$(charPossessed)+" is out of control! "+He$(g)+" has been"
   promoLineB$="causing trouble since the day "+Lower$(He$(g))+" was born!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Don't blame me! I don't know why I do what I do!"
   promoLineB$="It's as though I have no control over my body..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),promoActor(2),1,-1)
   promoLineA$="Evil spirit, come out of there! You have abused"
   promoLineB$="this "+Lower$(Man$(g))+"'s body and will control it no longer!"
   pReachAgenda(promoActor(3))=25
   If promoTim>825 Then camFoc=promoActor(2)
   If promoTim>850 And promoEffect=0
    ProduceSound(p(promoActor(2)),sMiracle,22050,1)
    pHP(promoActor(2))=0 : charMind(pChar(promoActor(2)))=1000
    For char=1 To no_chars
     ChangeRelationship(pChar(promoActor(2)),char,0)
     charAngerTim(pChar(promoActor(2)),char)=0
    Next
    ChangeRelationship(pChar(promoActor(2)),pChar(promoActor(3)),1)
    promoEffect=1
   EndIf
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Wow, that's better! I finally feel in control"
   promoLineB$="of my actions! Sorry to anybody I offended..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(3),promoActor(2),2,-1)
   promoLineA$="Go and take better care of your body from now on,"
   promoLineB$="lest evil spirits find another way to sneak in..."
  EndIf
  If promoTim>1625 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 27. LEARNING POSSESSION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=27
  promoReference$="Matthew 18:19-21"
  g=GetGender(charPossessed) 
  If promoTim<325
   Speak(promoActor(1),promoActor(2),2,-1) 
   promoLineA$="Master, how come you didn't hypnotize "+Lower$(Him$(g))
   promoLineB$="like the other "+Lower$(Man$(GetGender(charViolent)))+" that was being violent?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="The last one was mentally ill. This "+Lower$(Man$(g))+" was"
   promoLineB$="possessed by an evil spirit that had to be exorcised!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="Every living thing has a 'soul' presiding over its"
   promoLineB$="existence. There's one controlling you right now!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="The soul is supposed to do God's will, but sometimes"
   promoLineB$="they have their own ideas and abuse their position..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="A corrupt soul was controlling "+charName$(charPossessed)+", so"
   promoLineB$="I had to get in their and control "+Lower$(Him$(g))+" myself!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="You can do this too by meditating on the left branch"
   promoLineB$="of the 6th chakra! You can control anyone you want..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="You've only got a limited time in another body though."
   promoLineB$="And you must make sure that you don't neglect your own..."
  EndIf
  If promoTim>2275 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(14)=1
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 28. MOVING MOUNTAINS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=28
  promoReference$="Matthew 17:20-21"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="There really is no limit to what you can achieve, "+charName$(charStar)+"!"
   promoLineB$="With the faith of a mustard seed you can move mountains..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),2,-1)
   promoLineA$="Metaphorically, you mean we're making a big impact?"
   promoLineB$="That we're going to 'change the face of the earth'?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="No, I meant you could literally 'move mountains'!"
   promoLineB$="Do you still believe there's anything I can't do?"
   If promoEffect=0 Then pReachAgenda(promoActor(2))=25
   If promoTim>700 And promoEffect=0
    ProduceSound(0,sMiracle,22050,1)
    ChangeTerrain(pX#(promoActor(2)),pZ#(promoActor(2)),0.2)
    pGravity#(promoActor(1))=2.0 : pGravity#(promoActor(2))=2.0
    promoEffect=1
   EndIf
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Evidently, you've still got a lot to learn! Meet me"
   promoLineB$="at Mount Hermon next. I want to show you something..."
  EndIf
  If promoTim>1300 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(8)=1
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 29. THE CLOUDS OF HEAVEN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=29
  promoReference$="Mark 14:62"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),2,-1) 
   promoLineA$="Master, how did you get all the way up there?"
   promoLineB$="Nobody has ever climbed to the top of Mount Hermon!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Ye of little faith, "+charName$(charStar)+"! Have I"
   promoLineB$="not taught you how to scale ANY height?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),1,-1) 
   promoLineA$="Well, weightlessness doesn't allow me to FLY!"
   promoLineB$="Do you expect me to raise up the landscape?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Meditate on the RIGHT branch of the 3rd chakra"
   promoLineB$="instead of the left and you will find your answer..."
  EndIf
  If promoTim>1300 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(7)=1
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 30. THE TRANSFIGURATION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=30
  promoReference$="Luke 9:28-36"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1) 
   promoLineA$="Master, why have you dragged me up this"
   promoLineB$="mountain?! What is there to see up here?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="What is there to see DOWN THERE?!"
   promoLineB$="Only the illusion of the material world..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="From now on, you must dispense of the"
   promoLineB$="illusion and see life as it really is..."
   If promoEffect=0 Then pReachAgenda(promoActor(2))=50
   If promoTim>775 And promoEffect=0
    ProduceSound(0,sMiracle,22050,1)
    WireFrame 1 : promoEffect=1
   EndIf
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),3,-1) : pPensiveTim(promoActor(1))=250
   promoLineA$="Oh my God! What's going on?! What are all these"
   promoLineB$="lines and shapes? I can't believe my own eyes!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Welcome to the REAL world! This is what has"
   promoLineB$="always been lurking underneath what you see..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Everything in the universe is made up of the"
   promoLineB$="same thing - lines that conspire to make shapes..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="This is how all of our wonders are worked!"
   promoLineB$="We simply manipulate the building blocks of life..."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="It also makes sense of everything I have taught you."
   promoLineB$="How can you hate that which is another part of you?"
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="How can you be affected by the illusions of"
   promoLineB$="life when you see THROUGH those illusions!"
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Call upon this power at the 6th chakra if you ever"
   promoLineB$="have trouble putting things into perspective..."
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Don't do it just yet, however! I suspect you'll need"
   promoLineB$="all your human faculties to get down this mountain..."
   If promoEffect=<1 Then pReachAgenda(promoActor(2))=50
   If promoTim>3375 And promoEffect=<1
    ProduceSound(0,sMiracle,22050,1)
    WireFrame 0 : promoEffect=2
   EndIf
  EndIf
  If promoTim>3600 And promoTim<3900
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="It might prevent you from 'seeing' the illusion,"
   promoLineB$="but it doesn't stop you from FEELING it!"
  EndIf 
  If promoTim>3900 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(15)=1
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 31. THE FLOOD ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=31
  promoReference$="Luke 21:10-11"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="Look, that wicked God of yours has sent a flood!"
   promoLineB$="What kind of God would do this to His people?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(1),1,-1)
   promoLineA$="That foul conjurer, "+charName$(charJesus)+", is responsible for this!"
   promoLineB$="Go and find "+Him$(g)+" so that "+Lower$(He$(g))+" can put a stop to it..."
  EndIf
  If promoTim>650 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 32. CALMING THE SEAS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=32
  promoReference$="Mark 4:35-41"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,-1) 
   promoLineA$="Master, thank God I've found you! Make the"
   promoLineB$="water recede so that the people don't drown!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),0,1,-1) 
   pReachAgenda(promoActor(2))=10
   promoLineA$="Away water! The people are not ready for you!"
   promoLineB$="Come into balance with their current thoughts..."
  EndIf
  If promoTim>350
   If wWaterLevel#>-50 Then wWaterLevel#=wWaterLevel#-0.25
   randy=Rnd(0,10)
   If randy=0 And wWaterLevel#>0 Then ProduceSound(0,sSplash(Rnd(1,2)),11025,Rnd(0.1,0.3))
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="You will find the power to manipulate water at"
   promoLineB$="the opposite of your ability to change terrain..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="Just be careful what you do with it! The planet"
   promoLineB$="is a living creature far more powerful than you..."
  EndIf
  If promoTim>1300 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(10)=1
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 33. NATURAL DISASTERS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=33
  promoReference$="Luke 6:46-49"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1) 
   promoLineA$="Master, why did God send that flood?"
   promoLineB$="Are we being punished for something?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="Do you really believe that God would send a flood?"
   promoLineB$="God has NEVER punished ANYONE for ANYTHING!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="There's nothing you could do to offend a deity!"
   promoLineB$="I tell you, the human race 'punishes' itself..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="God is like a great fire that gives you warmth."
   promoLineB$="YOU are the ones that burn your hands in it!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="God is a great wall that keeps you secure. YOU"
   promoLineB$="are the ones that bang your heads against it!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="You want to abuse the planet AND live in harmony"
   promoLineB$="with it?! It's time to choose one or the other..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="Things like this will happen so long as you"
   promoLineB$="value your mortal desires above life itself..."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(1),promoActor(2),1,-1) 
   promoLineA$="But a lot of innocent people suffered in that flood!"
   promoLineB$="Why does God let bad things happen to good people?"
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),2,5) 
   promoLineA$="Nothing exists without its opposite! Without"
   promoLineB$="'bad things' there would be no 'good people'..."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(1),3,1) 
   promoLineA$="You feel discomfort in your stomach when you're"
   promoLineB$="hungry. You're then motivated to change that state..."
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(2),promoActor(1),3,4) 
   promoLineA$="So too does all of life draw attention to what is"
   promoLineB$="wrong. You're then invited to address those problems..."
  EndIf
  If promoTim>3600 And promoTim<3900
   Speak(promoActor(2),promoActor(1),3,5) 
   promoLineA$="The solutions you then come up with are real and"
   promoLineB$="permanent. A miracle from God would be temporary..."
  EndIf
  If promoTim>3900 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1)
   charSoul(charStar)=charSoul(charStar)+100
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 34. STONE HIM! ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=34
  promoReference$="John 8:1-6"
  g=GetGender(charStar)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="Look, it's "+charName$(charStar)+"! "+He$(g)+"'s a sinful "+Lower$(Man$(g))+"!"
   promoLineB$="Let us stone "+Lower$(Him$(g))+" according to our law..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(1),1,-1) 
   promoLineA$=He$(g)+" thinks "+Lower$(He$(g))+"'s a righteous "+Lower$(Man$(g))+" now! Let's send"
   promoLineB$=Lower$(Him$(g))+" to meet the God "+Lower$(He$(g))+" keeps talking about..."
  EndIf
  If promoTim>650 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 35. HE WHO IS WITHOUT SIN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=35
  promoReference$="John 8:7-11"
  g=GetGender(charStar)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="What's going on here? What has "+charName$(charStar)
   promoLineB$="done to deserve this savage beating?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),1,-1) 
   promoLineA$=He$(g)+"'s not the person you think "+Lower$(He$(g))+" is! We knew"
   promoLineB$=Him$(g)+" long before YOU did! "+He$(g)+"'s a sinner..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="You're right - "+charName$(charStar)+" IS a sinful "+Lower$(Man$(g))+"!"
   promoLineB$="Let's make sure "+Lower$(He$(g))+" gets what "+Lower$(He$(g))+" deserves..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(4),2,-1) 
   promoLineA$="But who should have the honour? Whichever one"
   promoLineB$="of you is 'perfect' should take the first swing..."
  EndIf
  If promoTim>1150
   For v=1 To no_plays
    randy=Rnd(0,60)
    If randy=<1 And pHolding(v)>0 And pAnim(v)<20 Then ChangeAnim(v,52)  
    For count=1 To no_plays
     charAngerTim(pChar(v),pChar(count))=0
     If charRelationship(pChar(v),pChar(count))<0 Then charRelationship(pChar(v),pChar(count))=0
    Next
    If charMind(pChar(v))<250 Then charMind(pChar(v))=250
   Next
   If charHealth(charStar)<250 Then charHealth(charStar)=250
  EndIf
  If promoTim>1325 And promoTim<1625
   If promoTim>1475 Then mood=1 Else mood=3
   Speak(promoActor(2),promoActor(5),mood,-1) 
   promoLineA$="Nobody here considers themselves qualified"
   promoLineB$="to judge this "+Lower$(Man$(g))+"? Then why do you do it?!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(6),1,-1) 
   promoLineA$="You're all hypocrites! You blame "+charName$(charStar)
   promoLineB$="for what you really hate about yourselves!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),1,-1) 
   promoLineA$="It makes you feel good to persecute others,"
   promoLineB$="so you look for ANY excuse to get involved!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(4),1,-1) 
   promoLineA$="Even your precious 'law' doesn't approve of this!"
   promoLineB$="Moses never intended for anybody to get hurt..."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(5),1,-1) 
   promoLineA$="He was trying to restrain a corrupt generation!"
   promoLineB$="Your hearts should have softened since then..."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(6),1,-1) 
   promoLineA$="He wrote the law on stone because your hearts"
   promoLineB$="were like stone! Open your hearts to a NEW law..."
  EndIf
  If promoTim>3250 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1)
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 36. HAND HEALING ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=36
  promoReference$="Mark 3:1-6"
  g=GetGender(charStar)
  If promoTim<325
   Speak(promoActor(3),promoActor(2),3,-1) 
   promoLineA$=charName$(charJesus)+", please forgive me! I'm not worthy"
   promoLineB$="to be in the presence of one such as you..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),2,-1) 
   promoLineA$="I wanted to stone "+charName$(charStar)+" as much as anybody! Only"
   promoLineB$="my missing hand prevented me from sinking so low..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),3,-1) 
   promoLineA$="You have done well to make sense of your plight!"
   promoLineB$="You deserve to have your missing hand restored..."
   pReachAgenda(promoActor(2))=25
   If promoTim>825 Then camFoc=promoActor(3)
   If promoTim>850 And promoEffect=0
    ProduceSound(p(promoActor(3)),sMiracle,22050,1)
    HealInstantly(promoActor(3)) : pReaction(promoActor(3))=111
    ChangeRelationship(pChar(promoActor(2)),pChar(promoActor(3)),1)
    pPromoStance(promoActor(3))=0 : pPensiveTim(promoActor(3))=250
    promoEffect=1
   EndIf
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(3),promoActor(2),3,0) 
   promoLineA$="Oh my God, thank you! I have my hand back!"
   promoLineB$="I promise that I'll never abuse it again..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(3),2,-1) 
   promoLineA$="See to it that you don't - otherwise you'll"
   promoLineB$="lose something far more valuable next time..."
  EndIf
  If promoTim>1625 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 37. THE HAND CONTRADICTION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=37
  promoReference$="Matthew 18:7-20"
  g=GetGender(charHandless)
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1) 
   promoLineA$="Master, why did you heal that hateful "+Lower$(Man$(g))+"'s hand?"
   promoLineB$="It was the very CAUSE of "+Lower$(His$(g))+" sinful behaviour!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,-1) 
   promoLineA$="You even said yourself that it's better to 'cut off"
   promoLineB$="your hand' or 'pluck out your eye' if it invites sin!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="I was speaking metaphorically! Do you seriously"
   promoLineB$="think God wants her creation to be disfigured?!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="'Cutting off your hand' and 'plucking out your eye'"
   promoLineB$="refer to cutting out sinful thoughts and actions..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="In this case, that had been achieved. The"
   promoLineB$=Lower$(Man$(g))+"'s healed body reflects "+Lower$(His$(g))+" healed mind..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="Don't begrudge "+Lower$(Him$(g))+" this second chance."
   promoLineB$="It could be YOU that needs one some day!"
  EndIf
  If promoTim>1950 And promoTim<9975 
   ChangeRelationship(charJesus,charStar,1)
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 38. THE CRIPPLED MAN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=38
  promoReference$="John 5:1-18"
  If promoTim<325
   Speak(promoActor(3),promoActor(1),3,-1) 
   promoLineA$="Please help me into the pool so that I might be"
   promoLineB$="healed! I can't go on with this crippled body..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),1,-1) 
   promoLineA$="It's not your body that's 'crippled' - it's your"
   promoLineB$="MIND! You've become attached to superstitions..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),1,-1) 
   promoLineA$="Why do you look for answers outside of yourself"
   promoLineB$="when the power has always been WITHIN you?"
   pReachAgenda(promoActor(2))=25
   If promoTim>825 Then camFoc=promoActor(3)
   If promoTim>850 And promoEffect=0
    ProduceSound(p(promoActor(3)),sMiracle,22050,1)
    HealInstantly(promoActor(3)) : pReaction(promoActor(3))=114
    ChangeRelationship(pChar(promoActor(2)),pChar(promoActor(3)),1)
    pPromoStance(promoActor(3))=0 : pPensiveTim(promoActor(3))=1000
    promoEffect=1
   EndIf
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(3),promoActor(2),3,0) 
   promoLineA$="I'm healed! I can feel my legs again!"
   promoLineB$="The sacred healing pool really works!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(3),1,-1) 
   promoLineA$="Have you learnt nothing? It wasn't the water"
   promoLineB$="in the pool that restored your legs..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(3),2,-1) 
   promoLineA$="A pool of water has no power except the"
   promoLineB$="power you GIVE it with your thoughts!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),1,-1) 
   promoLineA$="If you spent as much time meditating as you do"
   promoLineB$="begging, you would have WINGS - never mind 'legs'!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(3),2,-1) 
   promoLineA$="Don't waste your precious thoughts on superstitions!"
   promoLineB$="Turn them inwards and take control of your life..."
  EndIf
  If promoTim>2600 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 39. WORKING ON THE SABBATH ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=39
  promoReference$="Mark 2:23-28"
  g=GetGender(charCripple)
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1) 
   promoLineA$="Master, it was good of you to heal that "+Lower$(Man$(g))+","
   promoLineB$="but should we really be working on the Sabbath?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),2,-1) 
   promoLineA$="God himself 'rested on the 7th day'!"
   promoLineB$="Who are we to avoid doing likewise?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="Who are YOU that you think God sets aside a day"
   promoLineB$="when she DOESN'T want good work to be done?!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="The Sabbath was made for man - man wasn't made for"
   promoLineB$="the Sabbath! It's supposed to be there to help you..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="Religion is like a finger pointing to the moon."
   promoLineB$="Concentrate on the finger and you'll miss the point!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="Yes, it's good to set aside time to contemplate"
   promoLineB$="life - but you may do so at any hour you choose..."
  EndIf
  If promoTim>1950 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1)
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 40. THE BLIND MAN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=40
  promoReference$="John 9:1-12"
  If promoTim<325
   Speak(promoActor(3),promoActor(1),1,-1) : pFoc(promoActor(3))=0
   promoLineA$="Who's there? Get out of my way!"
   promoLineB$="Can't you see that I'm BLIND?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),1,-1) : pFoc(promoActor(3))=0 
   promoLineA$="Nobody is 'blind' except he who lacks the ability"
   promoLineB$="to look within! Have your two worthless eyes back!"
   pReachAgenda(promoActor(2))=25
   If promoTim>500 Then camFoc=promoActor(3)
   If promoTim>525 And promoEffect=0
    ProduceSound(p(promoActor(3)),sMiracle,22050,1)
    HealInstantly(promoActor(3)) : pReaction(promoActor(3))=115
    ChangeRelationship(pChar(promoActor(2)),pChar(promoActor(3)),1)
    pPromoStance(promoActor(3))=0 : pPensiveTim(promoActor(3))=1000
    promoEffect=1
   EndIf
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),0,3,0) 
   promoLineA$="It's a miracle! I can see with my own two"
   promoLineB$="eyes again! Who do I have to thank for this?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),3,-1) 
   promoLineA$="Thank the eye that sees everything!"
   promoLineB$="She is the one that granted your wish..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(3),2,-1) 
   promoLineA$="But be careful you don't abuse your new sight."
   promoLineB$="Don't become too attached to the world you see..."
  EndIf
  If promoTim>1625 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 41. SPIRITUAL BLINDNESS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=41
  promoReference$="John 9:39-41"
  g=GetGender(charBlind)
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,-1) 
   promoLineA$="Master, I've seen you heal a lot of people"
   promoLineB$="now. When will I ever acquire that ability?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="It's important to realize that all of man's"
   promoLineB$="grievances stem from SPIRITUAL blindness!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="They open their eyes to this material world and"
   promoLineB$="close their eyes to the REAL one behind it!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="They don't see how the energy around them is having"
   promoLineB$="a negative effect, so they don't see how to fix it..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="But you can! Meditate on the right branch of the 7th"
   promoLineB$="chakra and you can heal both yourself and others..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="Make this your life's work! Helping people may drain"
   promoLineB$="your energy, but it also improves your mental state..."
  EndIf
  If promoTim>1950 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(19)=1
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 42. THE CENTURION'S FAITH ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=42
  promoReference$="Matthew 8:5-13"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),2,4) 
   promoLineA$=charName$(charJesus)+", I know you probably don't think"
   promoLineB$="much of me, but I have a favour to ask..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),3,1) 
   promoLineA$="A friend of mine is very sick and I fear he will"
   promoLineB$="die without the intervention of one such as you?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),3,4) 
   promoLineA$="All people are my brothers - even Roman soldiers!"
   promoLineB$="Take me to him and I will see what I can do..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(3),promoActor(2),3,5) 
   promoLineA$="No, I am not worthy to have you in my home!"
   promoLineB$="Just say the word I trust it will be done..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,5) 
   promoLineA$="Never have I seen such faith in all of Israel!"
   promoLineB$="This man has outgrown the need to see miracles..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(3),3,1) 
   promoLineA$="Return to your friend. Your positive attitude has"
   promoLineB$="made him well! You're a credit to your people..."
  EndIf
  If promoTim>1950 And promoTim<9975
   ChangeRelationship(charJesus,charCenturion,1) 
   ChangeRelationship(charStar,charCenturion,1) 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 43. SOCIALIZING WITH SINNERS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=43
  promoReference$="Mark 2:15-17"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1) 
   promoLineA$="Master, why do you talk to people like that?"
   promoLineB$="People will think we've sided with the enemy!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,4) 
   promoLineA$="What would you have me do - socialize with"
   promoLineB$="righteous people and ignore the sinners?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,5) 
   promoLineA$="It is the sinners that need my help the most!"
   promoLineB$="The virtuous are already on the right path..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,1) 
   promoLineA$="Try not to judge other people - otherwise you'll"
   promoLineB$="miss the point of them showing up in your life..."
  EndIf
  If promoTim>1300 And promoTim<9975
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 44. THE DEATH OF LAZARUS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=44
  promoReference$="John 11:1-3"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,4) : g=GetGender(charLazarus)
   promoLineA$=charName$(charStar)+", please bring "+charName$(charJesus)+" to us!"
   promoLineB$="My "+Lower$(Mother$(g))+", "+charName$(charLazarus)+", seems to be dying!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,2) : g=GetGender(charJesus)
   promoLineA$="My master heals the living - "+Lower$(He$(g))+" doesn't raise the"
   promoLineB$="DEAD! What would you have "+Lower$(Him$(g))+" do with a corpse?!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,4) : g=GetGender(charJesus) 
   promoLineA$="I don't know what I expect "+Lower$(Him$(g))+" to do! Just"
   promoLineB$="tell "+Lower$(Him$(g))+" so that we might have "+Lower$(His$(g))+" guidance..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),2,2) : g=GetGender(charJesus) 
   promoLineA$="Very well, I will tell "+Lower$(Him$(g))+" about "+charName$(charLazarus)+"."
   promoLineB$="Please don't get your hopes up though..."
  EndIf
  If promoTim>1300 And promoTim<9975 
   ChangeRelationship(charStar,charMartha,1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 45. JESUS HEARS ABOUT LAZARUS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=45
  promoReference$="John 11:4-16"
  g=GetGender(charLazarus)
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,-1) 
   promoLineA$="Master, I'm sorry to have to tell you this,"
   promoLineB$="but your friend, "+charName$(charLazarus)+", died in Bethany!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Don't worry, I'm sure "+charName$(charLazarus)+" is quite safe!"
   promoLineB$=He$(g)+"'s just sleeping until the time is right..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$="No, Master, you're not listening - "+Lower$(He$(g))+"'s literally"
   promoLineB$="dead! I saw "+Lower$(His$(g))+" rotting flesh with my own eyes..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="No, you're the one that's not listening!"
   promoLineB$="I told you that "+charName$(charLazarus)+" is sleeping..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Nonetheless, let us visit "+Lower$(Him$(g))+" in Bethany"
   promoLineB$="so that you can all see for yourselves..."
  EndIf
  If promoTim>1625 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 46. THE RAISING OF LAZARUS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=46
  promoReference$="John 11:17-44"
  g=GetGender(charLazarus)
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,4) 
   promoLineA$=charName$(charJesus)+", what took you so long to get here?!"
   promoLineB$=charName$(charLazarus)+" has been dead for too long now..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),2,-1)
   promoLineA$="Everything happens for a reason, "+charName$(charMartha)+"!"
   promoLineB$="It's never 'too late' for anything in my world..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),3,-1)
   promoLineA$=charName$(charLazarus)+" has temporarily laid down "+Lower$(His$(g))+" life for the"
   promoLineB$="greater good. Now that I'm here, "+Lower$(He$(g))+" can rise again..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,-1)
   pReachAgenda(promoActor(2))=25
   If promoTim>1150 Then camFoc=promoActor(1)
   If promoTim>1175 And promoEffect=0
    ProduceSound(p(promoActor(1)),sMiracle,22050,1)
    ProduceSound(p(promoActor(1)),sChoke,GetVoice(promoActor(1)),0.5)
    charHealth(charLazarus)=250 : pDT(promoActor(1))=0
    pDizzyTim(promoActor(1))=2000 : pInjured(promoActor(1),5)=10000
    ChangeRelationship(charLazarus,charJesus,1)
    For v=1 To no_plays
     pAgenda(v)=1 : pFoc(v)=promoActor(1) : pFocBlock(v)=1000
    Next
    promoEffect=1
   EndIf
   promoLineA$=charName$(charLazarus)+", resume control of your bodily form!"
   promoLineB$="Come forth from the tomb and glorify God!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(3),promoActor(1),3,4) : pPensiveTim(promoActor(3))=250
   If promoTim>1475 Then pFoc(promoActor(3))=promoActor(2)
   promoLineA$="It's a miracle! My "+Lower$(Mother$(g))+" is moving again!"
   promoLineB$="Thanks for giving "+Lower$(Him$(g))+" a second chance at life..."
  EndIf
  If promoTim>1625 And promoTim<9975
   ChangeRelationship(charMartha,charJesus,1)
   ChangeRelationship(charLazarus,charJesus,1)
   ChangeRelationship(charMartha,charStar,1)
   ChangeRelationship(charLazarus,charStar,1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 47. THE COST OF RESURRECTION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=47
  promoReference$="Peter 2:24"
  g=GetGender(charLazarus)
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1) 
   promoLineA$="Master, are you alright? You seem to be"
   promoLineB$="struggling? I've never seen you like this!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Restoring somebody's life goes way beyond 'healing'!"
   promoLineB$="I had to sacrifice all of my energy for "+charName$(charLazarus)+"..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="It'll take me a while to work out this"
   promoLineB$="karma and restore order to my own body..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Let this be a lesson to you! You should think"
   promoLineB$="twice about using your powers on the dead..."
  EndIf
  If promoTim>1300 And promoTim<9975
   ChangeRelationship(charStar,charJesus,1)
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 48. NEAR DEATH EXPERIENCE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=48
  promoReference$="John 11:25"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,-1) 
   pReachAgenda(promoActor(2))=25
   If promoTim>175 Then camFoc=promoActor(1)
   promoLineA$=charName$(charStar)+", can you hear me? Come away from"
   promoLineB$="the light! Will yourself back into this body..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="I'm back to normal! What happened there? I saw"
   promoLineB$="a white light and felt detached from my body!"
   If promoEffect=0
    ProduceSound(p(promoActor(1)),sMiracle,22050,1)
    ProduceSound(p(promoActor(1)),sChoke,GetVoice(promoActor(1)),0.5)
    pDizzyTim(promoActor(1))=250 : pPensiveTim(promoActor(1))=1000
    charHealth(charStar)=1000 : promoEffect=1
   EndIf
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="You almost died, "+charName$(charStar)+"! Your soul found no"
   promoLineB$="purpose in your body and yearned to move on..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="It wasn't so bad! I felt close to God! I felt as"
   promoLineB$="though something great was about to happen?"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Something great WAS about to happen! You were about"
   promoLineB$="to dispense with the illusion of this world forever..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="But something greater still remains for you here."
   promoLineB$="You have to stay and help me fulfil MY purpose!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="If you ever feel your soul slipping away from you,"
   promoLineB$="turn your thoughts to meditation and it will return..."
  EndIf
  If promoTim>2275 And promoTim<9975
   ChangeRelationship(charStar,charJesus,1)
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 49. THE AFTERLIFE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=49
  promoReference$="John 5:28-29"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$="Master, what would have happened if you"
   promoLineB$="allowed my soul to depart from the body?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),2,5)
   promoLineA$="Would I definitely go to heaven or"
   promoLineB$="might I burn in the flames of HELL?!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,5)
   promoLineA$="Do not dwell on the terms 'Heaven' and 'Hell'."
   promoLineB$="They're not real places that concern your body..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="In fact, they're convenient ways of describing"
   promoLineB$="what awaits you once you're FREE of the body!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Materialistic souls who were attached to their bodies"
   promoLineB$="grieve because they no longer have access to the world..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Whereas people that liberated themselves in this life"
   promoLineB$="have a headstart because it's nothing new to them!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Hell is needing a body and not having one."
   promoLineB$="Heaven is not needing ANYTHING - let alone flesh!"
  EndIf 
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,2)
   promoLineA$="You're also left reflecting on how you spent your time."
   promoLineB$="Good people tend to be at peace with what they achieved..."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Whereas evil souls burn with regret at how they"
   promoLineB$="conducted themselves! They beg for another chance..."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="So 'Heaven' and 'Hell' are essentially two ways of"
   promoLineB$="reacting to the same situation. You judge yourself!"
  EndIf
  If promoTim>3250 And promoTim<9975
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 50. CURSING THE TREE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=50
  promoReference$="John 5:28-29"
  If promoTim<325
   Speak(promoActor(2),0,1,1)
   If promoTim>175 Then pReachAgenda(promoActor(2))=25
   If promoTim>225 And promoEffect=0
    ProduceSound(p(promoActor(2)),sMiracle,20000,1)
    EntityTexture FindChild(wArchitecture,"TreeG01"),tTree(2)
    promoEffect=1
   EndIf
   promoLineA$="This tree has never produced any decent fruit!"
   promoLineB$="It doesn't deserve to have life in its veins!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,3)
   promoLineA$="Master, why are you destroying that tree?!"
   promoLineB$="Haven't you taught me that ALL life is sacred?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="Relax, "+charName$(charStar)+", I'm just using the tree to"
   promoLineB$="make a point. It was going to die soon anyway..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="This tree's fate is symbolic of what will happen to"
   promoLineB$="your body if you stray from the path of meditation!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,2)
   promoLineA$="God is an accomplished gardener and she will withdraw"
   promoLineB$="her divine energy from any tree that doesn't bear fruit!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Likewise, you must tend to the garden of your life"
   promoLineB$="and prune any negative tendancies that hold you back..."
  EndIf 
  If promoTim>1950 And promoTim<9975
   ChangeRelationship(charStar,charJesus,1)
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 51. BECOME AS CHILDREN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=51
  promoReference$="Mark 10:13-16"
  If promoTim<325
   Speak(promoActor(3),promoActor(1),3,-1) : g=GetGender(charJesus)
   promoLineA$="Excuse me, can "+charName$(charJesus)+" come out to play?"
   promoLineB$=He$(g)+" tells us stories and shows us tricks!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(3),1,2)
   promoLineA$="No, we haven't got time to play with children!"
   promoLineB$="Do you have idea how important our work is?!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Do not forbid the children to come near me!"
   promoLineB$="They see something in me that adults do not..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Their minds haven't yet been tainted by the world!"
   promoLineB$="You would do well to learn from their innocence..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(3),3,-1)
   promoLineA$="People think life is about 'gaining' something,"
   promoLineB$="but it's about keeping what you were born with!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="If you want to master life, you must become like a"
   promoLineB$="child - free from the stresses and strains of adulthood..."
  EndIf 
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="You can change your physical stature at any time by"
   promoLineB$="meditating on the central chamber of the 5th chakra..."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Walking in the footsteps of a little one might"
   promoLineB$="help you to see the world through their eyes!"
  EndIf
  If promoTim>2600 And promoTim<9975
   pFoc(promoActor(2))=promoActor(3) : pFocBlock(promoActor(2))=100
   pFoc(promoActor(3))=promoActor(2) : pFocBlock(promoActor(3))=100
   ChangeRelationship(charJesus,charStar,1) : powerLearned(12)=1
   ChangeRelationship(charJesus,charChild,1) 
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 52. CONFESSION OF CHRIST ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=52
  promoReference$="John 14:6-7"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="You've been following me for some time"
   promoLineB$="now, "+charName$(charStar)+". Who do you think I am?"
   If pAnim(promoActor(1))<20 Then ChangeAnim(promoActor(1),20)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="Some people say you're a great teacher, but I believe"
   promoLineB$="you're the Messiah that was promised - the Son of God!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="You don't know how right you are! I am the 'son'"
   promoLineB$="of God - but not in the way you understand it..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="The idea of a 'son' on Earth and a 'father' in Heaven"
   promoLineB$="is a metaphor for a more complex relationship..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="God is like a moon shining in the night sky and"
   promoLineB$="life is like a river that reflects that image..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="If the river is calm and still, the reflection is clear."
   promoLineB$="Likewise, if it is pure, so too is the reflection..."
  EndIf 
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="I've been teaching you to become 'pure' and 'calm'"
   promoLineB$="through meditation so that you might reflect God!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="A perfect reflection of God is the 'son' of that"
   promoLineB$="'father'. Any human being can achieve this status..."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$="But I thought you said you were the 'only way'?"
   promoLineB$="What are we to make of all the other religions?"
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="I am the only way - nobody comes to the Father"
   promoLineB$="but by me. But who do you think 'me' refers to?"
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="I have long since dispensed of thinking of myself as"
   promoLineB$="this body. I speak from a place of oneness with God!"
  EndIf
  If promoTim>3600 And promoTim<3900
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="In other words, what I represent is 'the way'."
   promoLineB$="It is one way that has been mastered by many!"
  EndIf
  If promoTim>3925 And promoTim<4225
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="So do not confront others that come in my name."
   promoLineB$="They are apples falling from the same tree..."
  EndIf
  If promoTim>4225 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1)
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 53. THE NATURE OF GOD ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=53
  promoReference$="Luke 17:20-21"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1) 
   promoLineA$="Master, does 'God' actually exist? How come we"
   promoLineB$="can't SEE this all-powerful force you speak of?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,-1) 
   promoLineA$="You mean you've been following me all"
   promoLineB$="this time and you haven't seen God yet?!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="God is here right now! I'm looking at her."
   promoLineB$="I'm standing on her. I'm hearing her words..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="Do you remember when I revealed the nature of"
   promoLineB$="reality to you? THAT is God! She's everywhere..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="She's the sum total of every atom in the universe"
   promoLineB$="and every spark of intelligence that enlivens it..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="She's not a human being that can walk among us"
   promoLineB$="like you or me - at least not in her entirety!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="Don't you see the folly of what you're asking?"
   promoLineB$="You ARE the proof that you're looking for!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="That's why I spoke about us being a 'reflection'"
   promoLineB$="of God. That's as good as it gets for mortals!"
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="But you can 'hear' it too during meditation."
   promoLineB$="That humming noise is the 'word' of God..."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="It's the vibrational frequency that every atom in"
   promoLineB$="the universe responds to. We just tune into it..."
  EndIf
  If promoTim>3250 And promoTim<9975
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 54. THE LORD'S PRAYER ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=54
  promoReference$="Matthew 6:5-12"
  If promoTim<325
   Speak(promoActor(2),promoActor(3),3,-1)
   promoLineA$="My beloved disciples, now that I've revealed God"
   promoLineB$="to you I'd like to teach you how to worship it..."
   If pAnim(promoActor(1))<20 Then ChangeAnim(promoActor(1),20)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="No matter how 'powerful' you become, it's important that"
   promoLineB$="you humble yourself before the power behind ALL things!"
  EndIf
  If promoTim>650 And promoTim<2600
   For v=1 To no_plays
    If FindDisciple(pChar(v))>0 Or pChar(v)=charJesus Or pChar(v)=charStar Then pSitAgenda(v)=400
   Next
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Our creator, who resides beyond that which is seen,"
   promoLineB$="we thank you for inviting us to be part of this drama..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="May your will be manifest in this worldly life"
   promoLineB$="as you see fit from your omnipresent perspective..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="For each day we spend in this incarnation, grant us"
   promoLineB$="a portion of your divine energy with which to work..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Forgive us our fallible use of that energy, as"
   promoLineB$="we forgive those who struggle in their own lives..."
  EndIf 
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Bless us with the intuition to resist the negative"
   promoLineB$="path and the faith to keep walking the positive..."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,-1)
   pSitAgenda(promoActor(2))=625 : chWordTargetVol#=0.5
   promoLineA$="And may this path lead us to become highly evolved"
   promoLineB$="beings that are worthy of embodying your divine power..."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(4),2,-1) : pSitAgenda(promoActor(2))=125
   promoLineA$="These are the kinds of thoughts that should run"
   promoLineB$="through your head as you go about your duty..."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(5),3,-1)
   promoLineA$="What you conceive you can achieve! Thinking about"
   promoLineB$="something intently will ensure that it comes to pass..."
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(2),promoActor(5),1,-1)
   promoLineA$="But don't be like the hypocrites that says these"
   promoLineB$="things aloud and pray in public to get noticed!"
  EndIf
  If promoTim>3600 And promoTim<3900
   Speak(promoActor(2),promoActor(6),2,-1)
   promoLineA$="You should have long since dispensed of caring what"
   promoLineB$="people think. You have no use for the human ego now..."
  EndIf
  If promoTim>3925 And promoTim<4225
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="You're almost ready to face this world without me"
   promoLineB$="by your side. Let us prepare to head down south..."
  EndIf
  If promoTim>4225 And promoTim<9975
   CreateFellowship()
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 55. SENDING OUT THE DISCIPLES ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=55
  promoReference$="Matthew 10:1-16"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="My beloved disciples, you have been following me"
   promoLineB$="for a long time now and you have learnt so much..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),3,5)
   promoLineA$="But the nature of our relationship will soon change."
   promoLineB$="You must prepare to face this life without me..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(4),3,4)
   promoLineA$="Take what you have learnt and use it to benefit others."
   promoLineB$="Dispel the clouds of ignorance and show them REAL life!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(5),3,5)
   promoLineA$="Initiate them in the art of meditation if you sense"
   promoLineB$="they are worthy. Light up their lives like the sun..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(6),2,4)
   promoLineA$="But don't force the issue with those who are not"
   promoLineB$="receptive. Leave them to make up their own minds..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="Carry nothing on you - it will only make you a target"
   promoLineB$="for thieves! You already have everything you need..."
  EndIf 
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),2,4)
   promoLineA$="There's a lot more to learn and there's a lot more"
   promoLineB$="to see, but these things will unfold in due time..."
  EndIf
  If promoTim>2275 And promoTim<9975
   CreateFellowship()
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 56. WHO'S THE GREATEST? ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=56
  promoReference$="Mark 10:43-45"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$="Master, I know you think of us all as your"
   promoLineB$="'disciples' - but I'm the greatest one, right?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,2) : g=GetGender(charStar)
   promoLineA$="Evidently not! "+He$(g)+" who would be the 'greatest' among"
   promoLineB$="you must be the LEAST - a servant of the people..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Only incompetent people need to be 'served'."
   promoLineB$="A perfected being has nothing to do BUT serve!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="A tree laden with fruit bows down to the ground."
   promoLineB$="It's the empty branches that hold their heads high!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$="In that case, why do you have us refer to you as our"
   promoLineB$="'Master'? What could be more egotistical than that?!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),1,-1)
   promoLineA$="Do you consider me to be a 'Master' of others?"
   promoLineB$="Masters are those that have mastered THEMSELVES!"
  EndIf 
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="If you seek to inspire others, you must first perfect"
   promoLineB$="yourself. People will then respond to that example..."
  EndIf
  If promoTim>2275 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 57. THE WORKERS ARE FEW ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=57
  promoReference$="Matthew 9:37-38"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$=charName$(charStar)+", I know what I've asked you to do is hard."
   promoLineB$="The harvest is plentiful but the workers are few!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Sometimes you'll wish you could get around twice"
   promoLineB$="as fast to accomplish all that you wish to do..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,5) 
   promoLineA$="Fortunately for us, that's perfectly possible if"
   promoLineB$="you meditate in the middle of the 3rd chakra!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="Call on this power to speed up your movements."
   promoLineB$="Just make sure you remain in control of them!"
  EndIf
  If promoTim>1300 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(6)=1
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 58. TIME IS RUNNING OUT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=58
  promoReference$="John 16:17-33"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,-1)
   promoLineA$="Master, why are you sitting in this filthy stable?"
   promoLineB$="Haven't we got more important things to be doing?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,-1) : g=GetGender(charMary)
   If promoTim>500 Then pFoc(promoActor(2))=promoActor(3) : camFoc=promoActor(3)
   promoLineA$="This little stable is where I was born, "+charName$(charStar)+"!"
   promoLineB$="My "+Lower$(Mother$(g))+" fled down here to keep me safe..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="Don't begrudge me this chance to look back over"
   promoLineB$="the events of my mortal life. It will be over soon..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="If you want to make the most of your time, you"
   promoLineB$="can manipulate it by meditating on the 4th chakra!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Call on this power if you ever feel the need"
   promoLineB$="to change the speed at which events unfold..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="You can even use it to control the time of day!"
   promoLineB$="Then you'll be able to spend your days as you choose..."
  EndIf
  If promoTim>1950 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(9)=1
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 59. THE NATURE OF TIME ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=59
  promoReference$="John 1:1-18"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,2)
   promoLineA$="Master, all this talk of 'time' is giving me a"
   promoLineB$="headache! I don't know what's real and what isn't..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),2,2)
   promoLineA$="What does this mean for the creation of the world?"
   promoLineB$="How can we know when that actually took place?!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="Everything in the universe has ALWAYS existed - and"
   promoLineB$="always will! Nothing ever really 'begins' or 'ends'..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="We imagine things 'begin' and 'end' in order to make sense of"
   promoLineB$="them - but those are bookmarks on an endless flow of energy..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="When did you 'begin'? When you came out of your mother or"
   promoLineB$="when you went in? Did you not exist within your father also?"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="And on and on it goes until you trace your roots"
   promoLineB$="back to the very energy that exploded into life!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="And the same is true of 'death'. When do you die?"
   promoLineB$="Does your flesh not remain after the soul has departed?"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Nothing ever 'dies' - it only ever changes form!"
   promoLineB$="Life will always exist - just not as you know it..."
  EndIf
  If promoTim>2600 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1)
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 60. THE GOOD SAMARITAN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=60
  promoReference$="Luke 10:25-37"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,1)
   promoLineA$="Hey, what's the matter with you? Why"
   promoLineB$="are you lying in the road like a cripple?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="A gang of thieves beat me and left me for dead! Please"
   promoLineB$="bring me some food so that I might regain my health..."
  EndIf
  If promoTim>650 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 61. UNDERCOVER JESUS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=61
  promoReference$="John 1:10"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$="My friend, I've brought you some food as you asked."
   promoLineB$="Let me help you to your feet so that you can get better..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Thanks, but there's no need for that. I've performed"
   promoLineB$="greater wonders than standing on my own two feet!"
   pSitAgenda(promoActor(2))=0
   If promoTim>400 And promoEffect=0
    ProduceSound(0,sMiracle,22050,1)
    CopyChar(no_chars,charJesus)
    ApplyCostume(promoActor(2))
    HealInstantly(promoActor(2))
    promoEffect=1
   EndIf
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),3,4) 
   promoLineA$="Master, I had no idea it was you! How did"
   promoLineB$="you change your appearance like that?!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Sorry, "+charName$(charStar)+", I was just testing you! I wanted to"
   promoLineB$="make sure you respect all of humanity as much as me..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="It's important to show compassion to all people."
   promoLineB$="You never know why they've shown up in your life..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="Appearances are only skin deep. You can change yours"
   promoLineB$="at will and walk in the shoes of somebody else..."
  EndIf
  If promoTim>1950 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1)
   powerLearned(11)=1 : powerLearned(13)=1  
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 62. SHOW US A SIGN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=62
  promoReference$="Matthew 16:1-4"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,2) : g=GetGender(charJesus)
   promoLineA$="The conjurer, "+charName$(charJesus)+", blesses us with "+Lower$(His$(g))+" presence!"
   promoLineB$="We've heard a lot about your so called 'miracles'..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(4),promoActor(2),1,2)
   promoLineA$="How convenient that we've never seen any!"
   promoLineB$="Why don't you do one for us now, "+charName$(charJesus)+"?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(4),1,1)
   promoLineA$="Do you think I value your approval so highly that"
   promoLineB$="I'll do anything you ask like a performing seal?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),1,5)
   promoLineA$="You may be enslaved by your egos but I am not!"
   promoLineB$="It's of no consequence to me what you think..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="But Master, one wave of your hand will silence them!"
   promoLineB$="Why don't you demonstrate your power to the masses?"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="They're not ready for it, "+charName$(charStar)+"!"
   promoLineB$="It would be like giving pearls to a pig..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="A miracle would only make them believe because they"
   promoLineB$="have to! Spiritual progress requires more of them..."
  EndIf 
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="But you are ready to see more, my devoted one."
   promoLineB$="Meet me in the desert and I'll show you something..."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="I know I played a trick on you last time, but"
   promoLineB$="trust that you will see me. Don't lose faith..."
  EndIf
  If promoTim>2925 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  If promoTim<1950 Then promoPublic=1 Else promoPublic=0
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 63. BELIEF WITHOUT SEEING ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=63
  promoReference$="John 20:29"
  If promoTim<325
   Speak(promoActor(1),0,1,1) : g=GetGender(charJesus)
   promoLineA$="Damn, it's another trick! Where is "+Lower$(He$(g))+"?"
   promoLineB$="I should have known this would happen..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Ye of little faith, "+charName$(charStar)+"! Did I"
   promoLineB$="not promise you that I would be here?"
   If promoTim>400 And promoEffect=0
    ProduceSound(0,sMiracle,22050,1)
    charVisibility#(charJesus)=1.0
    ChangeVisibility(promoActor(2),charVisibility#(charJesus))
    promoEffect=1
   EndIf
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),3,1) : pPensiveTim(promoActor(1))=25
   promoLineA$="Master?! How did you materialize out of thin air?"
   promoLineB$="That goes far beyond changing your appearance!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="I was always here! I simply changed my molecular"
   promoLineB$="structure to appear 'invisible' to your eyes..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="You can do it too by meditating on the right branch"
   promoLineB$="of the 6th chakra. Use it to avoid being detected!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),2,1)
   promoLineA$="But I'm afraid there's a sad twist to learning this power."
   promoLineB$="It's symbolic of the fact that you will soon see me no more..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="Dark forces are at work to suppress my message."
   promoLineB$="We must head to Jerusalem to confront them..."
  EndIf 
  If promoTim>2275 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(16)=1  
   charSoul(charStar)=charSoul(charStar)+100  
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 64. THE TRIUMPHANT ENTRY ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=64
  promoReference$="Matthew 21:1-11"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),3,5)
   promoLineA$=charName$(charJesus)+", we welcome you into our city!"
   promoLineB$="We have prepared a banquet in your honour..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="Master, where are the 'dark forces' you spoke of?"
   promoLineB$="Don't you see that these people wish you well?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,1)
   promoLineA$="They wish me well now, "+charName$(charStar)+", but human affection"
   promoLineB$="is fickle. It will disappear as easily as it came!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),1,1)
   promoLineA$="Then would you have me silence these hypocrites?"
   promoLineB$="They're trying to take advantage of your popularity!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Leave them to fufil their destinies, "+charName$(charStar)+"."
   promoLineB$="If they don't rejoice then something else will!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="All of these events are divinely mapped out."
   promoLineB$="Nothing can prevent them from unfolding now..."
  EndIf
  If promoTim>1950 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 65. CALL TO THE LAST SUPPER ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=65
  promoReference$="Matthew 26:17-20"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$=charName$(charStar)+", I've been looking for you!"
   promoLineB$=charName$(charJesus)+" requests your company at a feast..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,5) : g=GetGender(charJesus)
   promoLineA$="Grab some food and bring it to Arimathea."
   promoLineB$=charName$(charJesus)+" has something "+Lower$(He$(g))+" wants to tell us..."
  EndIf
  If promoTim>650 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 66. THE LAST SUPPER ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=66
  promoReference$="Matthew 26:20-30"
  If pAnim(promoActor(1))<20 Then ChangeAnim(promoActor(1),20)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="I'm glad you could join us, "+charName$(charStar)+"."
   promoLineB$="My time with you is coming to an end..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),2,-1)
   promoLineA$="Our movement has aroused the suspicion of the"
   promoLineB$="people and they'll soon be baying for my blood..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(4),2,-1) 
   promoLineA$="When you put this drink to your lips,"
   promoLineB$="consider how my blood will be shed for you..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(5),3,-1)
   promoLineA$="But as it circulates your body, also know that"
   promoLineB$="my energy will forever flow through your veins..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(6),2,-1)
   promoLineA$="Likewise, when you consume this food, consider"
   promoLineB$="how my body will be broken for your sake..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(3),3,-1)
   promoLineA$="But as the food lives on in you and gives you life,"
   promoLineB$="remember that I too will always be a part of you..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(4),3,-1)
   promoLineA$="Do this in remembrance of me, and may it remind"
   promoLineB$="you to love one another as I have loved you..."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),2,4) : pSitAgenda(promoActor(2))=0
   If pAnim(promoActor(2))=21 Then ChangeAnim(promoActor(2),22)
   promoLineA$="The time has now come. Let us depart for the"
   promoLineB$="Garden of Gethsemane and await the inevitable..."
  EndIf
  If promoTim>2600 And promoTim<9975 
   CreateFellowship()
   charSoul(charStar)=charSoul(charStar)+100  
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 67. MOMENT OF DOUBT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=67
  promoReference$="Matthew 26:36-46"
  If promoTim<325
   Speak(promoActor(2),0,1,4)
   promoLineA$="Oh, God, please let this cup pass from me!"
   promoLineB$="There must be another way to impart this message?"
   If promoTim<50 And pAnim(promoActor(2))<20 Then ChangeAnim(promoActor(2),164)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),0,3,3)
   promoLineA$="If not, please give me the strength to endure"
   promoLineB$="what lies ahead and help me make sense of it..."
   pBlinkTim(promoActor(2))=10
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),1,4) 
   promoLineA$="Master, what have you perceived that leaves"
   promoLineB$="you so shaken? I've never seen you like this!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,1)
   promoLineA$="I must hold up a mirror to humanity by willingly"
   promoLineB$="dying the most horrific death they can muster..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="By rising above it, I will exhaust their hatred"
   promoLineB$="and reveal the futility of their barbaric ways..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,0) : pSitAgenda(promoActor(2))=125
   If pAnim(promoActor(2))<20 Then ChangeAnim(promoActor(2),20)
   promoLineA$="No miracle can make that painless, but pray with"
   promoLineB$="me and I'll have all the inner strength I need..."
  EndIf
  If promoTim>1950 And promoTim<9975 
   If pAnim(promoActor(1))<20 Then ChangeAnim(promoActor(1),20)
   CreateFellowship()
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 68. DO WHAT YOU HAVE TO DO ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=68
  promoReference$="John 13:18-30"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,-1)
   If pSitAgenda(promoActor(2))>125 Then pSitAgenda(promoActor(2))=125
   promoLineA$=charName$(charStar)+", you can't spare a moment to keep"
   promoLineB$="me company? Very well then, go if you must!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Do what you have set off to do. Go to Jerusalem"
   promoLineB$="and fulfil your destiny - but do it quickly..."
  EndIf
  If promoTim>650 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 69. TAKE US TO HIM ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=69
  promoReference$="Luke 22:1-6"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$=charName$(charStar)+", I understand you're a follower of "+charName$(charJesus)+"?"
   promoLineB$="I've heard a lot about "+Him$(g)+"! I'd love to meet "+Him$(g)+"..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,2)
   promoLineA$="I bet you would, but "+Lower$(He$(g))+"'s cowering for "+Lower$(His$(g))+" life"
   promoLineB$="because of people like you! "+He$(g)+" fears the public..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="But don't you see? That's where I come in!"
   promoLineB$="The people think what I tell them to think..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="Take me to "+Him$(g)+" and I'll support "+Lower$(His$(g))+" cause."
   promoLineB$="I'll make "+Him$(g)+" the ruler of this entire land!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(2),3,2)
   promoLineA$="That sounds good! Come to the Garden of Gethsemane"
   promoLineB$="and you can prove that there's nothing to be scared of..."
  EndIf
  If promoTim>1625 And promoTim<9975
   ChangeRelationship(charStar,charPilate,1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 70. JESUS ARRESTED ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=70
  promoReference$="John 18:10-11"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,1)
   promoLineA$=charName$(charJesus)+", you're under arrest for disturbing"
   promoLineB$="the peace and conspiring against Rome!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(3),1,4) : pPensiveTim(promoActor(1))=25
   promoLineA$="Under arrest?! What are you talking about?"
   promoLineB$="You said you wanted to understand "+charName$(charJesus)+"!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,0)
   promoLineA$="Don't quarrel with them, "+charName$(charStar)+"!"
   promoLineB$="Everything is unfolding according to plan..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,0)
   promoLineA$="Don't bring bad karma upon yourself by fighting."
   promoLineB$="We need all the positive energy we can muster..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(3),promoActor(2),1,1)
   promoLineA$="Come on, let's take this filthy animal back to the city."
   promoLineB$="I've got some questions of my own I want answered..."
  EndIf
  If promoTim>1625 And promoTim<9975
   ChangeRelationship(charStar,charPilate,-1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 71. JESUS QUESTIONED ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=71
  promoReference$="John 18:28-40"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(3),promoActor(2),3,3)
   promoLineA$=charName$(charJesus)+", I want you to know that it's not"
   promoLineB$="my intention to treat you like a criminal..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),3,4)
   promoLineA$="I've brought you up here so that you can address"
   promoLineB$="the entire city and help people understand you..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),promoActor(2),1,1)
   promoLineA$="You were heard proclaiming yourself to be the"
   promoLineB$="'Son of God' and you swan around like a king?!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(3),promoActor(2),1,5)
   promoLineA$="Surely you understand how much that upsets people?"
   promoLineB$="Not least ME! Do you claim to be the ruler of me?"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(3),2,0)
   promoLineA$="My 'kingdom' is not of this world. You"
   promoLineB$="haven't got the capacity to understand it..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(3),promoActor(2),1,2)
   promoLineA$="I haven't got what? There's NOTHING I don't"
   promoLineB$="have! I've even got the power to have you killed..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),2,-1)
   promoLineA$="You have no power over me except"
   promoLineB$="that which I allow you to have..."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(3),promoActor(2),1,1)
   promoLineA$="We'll see about that. I'm going to make an example out"
   promoLineB$="of you in case any other idiots get above themselves!"
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(3),promoActor(2),1,5)
   promoLineA$="I sentence you to be beaten within an inch of your"
   promoLineB$="life and then crucified! Will you 'allow' me to do that?"
  EndIf
  If promoTim>2925 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 72. THE SCOURGING ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=72
  promoReference$="Matthew 27:27-31"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="Haha! Look, "+Lower$(He$(g))+"'s bowing down at our feet! Surely"
   promoLineB$="it should be the other way round, your majesty?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),1,1)
   promoLineA$="What kind of 'king' chooses this life for "+Him$(g)+"self?!"
   promoLineB$="Come on, let's put this animal out of its misery..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),promoActor(2),1,5)
   promoLineA$="Take up your cross and carry it to Calvary. The sooner"
   promoLineB$="you get there, the sooner you can see this 'God' of yours!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),0,3,4)
   promoLineA$="Father, forgive them for they know not what they do."
   promoLineB$="Let me absorb the bad karma that they are amassing..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(2),1,2)
   promoLineA$="Hey, don't pray for us - pray for YOURSELF!"
   promoLineB$="You're the one that's about to be humiliated..."
  EndIf
  If promoTim>1625 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 73. CARRY THE CROSS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=73
  promoReference$="Luke 23:26"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,1) 
   promoLineA$="Come on, "+charName$(charJesus)+", carry your damn cross! You're"
   promoLineB$="the one that brought this on yourself - not me!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(1),1,5)
   promoLineA$="Hey, you, carry this "+Lower$(Man$(g))+"'s cross up the hill!"
   promoLineB$="We'll never get "+Him$(g)+" processed at this rate..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(3),1,4)
   promoLineA$="Don't make me carry the cross - I haven't done"
   promoLineB$="anything wrong! People will think I'm a criminal!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,0)
   promoLineA$="Do it if you can, "+charName$(charStar)+"! Sharing the burden"
   promoLineB$="will alleviate any bad karma that you've amassed..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,0)
   promoLineA$="Besides, the sooner I'm free of this physical"
   promoLineB$="shell the sooner I can return to you in spirit..."
  EndIf
  If promoTim>1625 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 74. THE CRUCIFIXION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=74
  promoReference$="John 19:17-27"
  If promoTim<325
   Speak(promoActor(2),promoActor(3),1,-1) : g=GetGender(charMary)
   promoLineA$="Do not weep for ME - weep for YOURSELVES!"
   promoLineB$="You who must continue to suffer in this world..."
   If promoTim<50 And pAnim(promoActor(3))<20 Then ChangeAnim(promoActor(3),164)
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="My bodily temple will soon crumble, and the"
   promoLineB$="veil between this life and the next will be torn..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),0,1,-1)
   promoLineA$="Oh, God, why have you forsaken me?"
   promoLineB$="Why did it have to be this way?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),0,2,0)
   promoLineA$="Forgive me for clinging to this mortal body,"
   promoLineB$="as I forgive those who felt the need to abuse it..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),0,3,0)
   promoLineA$="Grant me the insight to make sense of these events"
   promoLineB$="as I return control of my spirit into your hands..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),0,3,0)
   promoLineA$="I can see you! I can see the light and hear the sound!"
   promoLineB$="I understand the meaning... and it is accomplished."
   If promoTim>1700 And pAnim(promoActor(2))=165 Then ChangeAnim(promoActor(2),166) : charHealth(charJesus)=0
  EndIf
  If promoTim>1950 And promoTim<9975
   charSoul(charStar)=charSoul(charStar)+100  
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 75. DOWN FROM THE CROSS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=75
  promoReference$="Luke 24:50-56"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(3),0,3,-1) : pFoc(promoActor(3))=charPlayer(charJesus)
   promoLineA$=His$(g)+" weary body couldn't hold out against death"
   promoLineB$="after all, but at least "+Lower$(His$(g))+" struggle is over now..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(1),3,-1)
   promoLineA$="What are we going to do with "+Lower$(His$(g))+" body?"
   promoLineB$="We can't afford to bury "+Lower$(Him$(g))+" in a proper tomb!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),3,5)
   promoLineA$="Don't worry, "+charName$(charMary)+", I'll take care of that. I own"
   promoLineB$="a tomb on the Mount of Olives that you can use..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),3,4)
   promoLineA$="I know you don't know me, but I admired "+charName$(charJesus)
   promoLineB$="from afar. It would be an honour to help "+Lower$(Him$(g))+"..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(3),promoActor(2),3,-1)
   promoLineA$="Thank you, kind stranger! Let us depart for"
   promoLineB$="the Mount of Olives and lay my "+Lower$(Son$(g))+" to rest..."
   If promoTim>1475 And pAnim(promoActor(3))=21 Then ChangeAnim(promoActor(3),22) : pSitAgenda(promoActor(3))=0
  EndIf
  If promoTim>1625 And promoTim<9975
   ChangeRelationship(charMary,charJoseph,1)
   ChangeRelationship(charStar,charJoseph,1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 76. THE ENTOMBMENT ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=76
  promoReference$="John 20:38-42"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(3),3,4)
   promoLineA$=He$(g)+"'s nicely settled in there, "+charName$(charMary)+"."
   promoLineB$="All we have to do now is seal the tomb..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),3,-1)
   promoLineA$="Thank you, "+charName$(charJoseph)+", I don't know what I would"
   promoLineB$="have done without you! You've been most helpful..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),3,1)
   promoLineA$="It's the least I can do! I just wish "+charName$(charJesus)
   promoLineB$="was still alive so that I could talk to "+Him$(g)+"..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),2,1)
   promoLineA$="I was scared of what my peers would think if"
   promoLineB$="I got involved with "+Him$(g)+". Seems foolish now!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="You don't know how lucky you are, "+charName$(charStar)+"!"
   promoLineB$="You got to learn everything from "+Him$(g)+" firsthand..."
  EndIf
  If promoTim>1625 And promoTim<9975
   ChangeRelationship(charMary,charJoseph,1)
   ChangeRelationship(charStar,charJoseph,1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 77. THE SEALED TOMB ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=77
  promoReference$="Matthew 27:62-66"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="Hey, "+charName$(charStar)+", get away from the tomb!"
   promoLineB$=charName$(charPilate)+" told me this would happen..."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="I suppose you want to get your hands on the body"
   promoLineB$="so that you can claim "+charName$(charJesus)+" didn't die after all?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$="Well it's not going to happen! I've been assigned"
   promoLineB$="especially to make sure nothing strange takes place..."
  EndIf
  If promoTim>975 And promoTim<9975
   ChangeRelationship(charGuard,charStar,-1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 78. THE EMPTY TOMB ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=78
  promoReference$="John 20:1-9"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="Hey, where has "+charName$(charJesus)+"'s body gone?!"
   promoLineB$="How could you let somebody steal it?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,1) : pPensiveTim(promoActor(2))=250
   promoLineA$="I should be asking you the same question!"
   promoLineB$="All I remember is being forced to the ground..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,5) : pPensiveTim(promoActor(2))=250
   promoLineA$="You better show me where that body is!"
   promoLineB$="I could face the death penalty for this!"
  EndIf
  If promoTim>975 And promoTim<9975
   ChangeRelationship(charGuard,charStar,-1)
   charAngerTim(charGuard,charStar)=1000
   pAgenda(promoActor(2))=1 : pFoc(promoActor(2))=promoActor(1) : pFocBlock(promoActor(2))=1000
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 79. THE RISEN JESUS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=79
  promoReference$="Luke 24:13-35"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,4) : pPensiveTim(promoActor(1))=150
   promoLineA$=charName$(charStar)+", how could you walk past me?"
   promoLineB$="You don't recognize your own Master?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),3,3)
   promoLineA$=charName$(charJesus)+"?! Is it really your voice I hear?"
   promoLineB$="Is it really you that I see before me?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,4) : g=GetGender(charJesus)
   promoLineA$="Yes, this is the human form you know as '"+charName$(charJesus)+"'."
   promoLineB$="I laid down my life and now I've taken it up again!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="How the hell does anybody do that?! Surely you"
   promoLineB$="lost control of the body once your soul departed?"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Have I not already revealed these things to you?"
   promoLineB$="There is no masterpiece that God cannot paint!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="As long as you have sufficient spiritual energy, you"
   promoLineB$="can will your soul back into the body and rebuild it..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="In this manner, you can assume a human form"
   promoLineB$="for as long as you feel it is necessary..."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="But you won't feel that way for long! There's more to"
   promoLineB$="'eternal life' than living the SAME life forever..."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="When you have experienced all there is to experience,"
   promoLineB$="you will eventually let go and return to the real world..."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="But you will always know that the opportunity is"
   promoLineB$="there to recreate this experience all over again!"
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="Let's concentrate on this life for now. Go"
   promoLineB$="find the others and tell them the good news..."
  EndIf
  If promoTim>3575 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1)
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 80. JESUS APPEARS TO THE DISCIPLES ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=80
  promoReference$="John 20:19-23"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(1),promoActor(3),3,4) : pPensiveTim(promoActor(1))=25
   promoLineA$="My fellow disciples, "+charName$(charJesus)+" is risen! I saw"
   promoLineB$=Him$(g)+" with my own eyes! "+He$(g)+"'s alive and well!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(1),1,1)
   promoLineA$="What are you talking about, "+charName$(charStar)+"?"
   promoLineB$=He$(g)+"'s dead! Everybody saw "+Him$(g)+" get crucified..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(4),promoActor(1),1,5)
   promoLineA$="Yes, and now we look like idiots for believing in"
   promoLineB$=Him$(g)+" in the first place! We can't face the public..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(5),promoActor(1),1,2)
   promoLineA$="You're deluding yourself, "+charName$(charStar)+"! Let's just"
   promoLineB$="accept that "+charName$(charJesus)+" wasn't who we thought "+Lower$(He$(g))+" was..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(5),2,4)
   promoLineA$="Beloved disciples, why do you talk about"
   promoLineB$="me as though I'm not in the room?"
   If promoTim>1425 And promoEffect=0
    ProduceSound(0,sMiracle,22050,1)
    charVisibility#(charJesus)=1.0
    ChangeVisibility(promoActor(2),charVisibility#(charJesus))
    promoEffect=1
   EndIf
   For v=1 To no_plays
    If pChar(v)<>charJesus And pChar(v)<>charStar Then pPensiveTim(v)=250
   Next
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(3),promoActor(2),3,4)
   promoLineA$=charName$(charJesus)+"?! Is that really you? We thought you"
   promoLineB$="were dead and buried! I can't believe it..."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),1,5)
   promoLineA$="That's your problem, "+charName$(pChar(promoActor(3)))+"! I gave you every"
   promoLineB$="reason to trust me and you still chose not to..."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(4),3,4)
   promoLineA$="How much more could I have given you, my"
   promoLineB$="friends? What more do you want from me?"
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(6),3,4)
   promoLineA$="I've unlocked the secrets of the universe and taught"
   promoLineB$="you how to use it for the betterment of mankind..."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="All that remains is to take forth what you have learned."
   promoLineB$="Now you know that death itself can't even hold you back!"
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(2),promoActor(5),3,4)
   promoLineA$="Never again do you have to wonder 'where' I am"
   promoLineB$="or whether I am alive or dead, real or fake..."
  EndIf
  If promoTim>3600 And promoTim<3900
   Speak(promoActor(2),promoActor(3),4,5)
   promoLineA$="My energy is with you always, in all ways."
   promoLineB$="Simply call upon it and there I'll be..."
  EndIf
  If promoTim>3900 And promoTim<9975
   CreateFellowship()
   charSoul(charStar)=charSoul(charStar)+100 
   For area=21 To 31
    If area<>24 And area<>28 
     If areaWarrant(area)<1 Then areaWarrant(area)=1
    EndIf
   Next
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 81. THE SQUABBLING DISCIPLES ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=81
  promoReference$="Mark 9:33-35"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(3),3,3)
   promoLineA$="Now that "+charName$(charJesus)+" has left us to it,"
   promoLineB$="who should take charge of the movement?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(4),promoActor(2),1,5)
   promoLineA$="I'm supposed to be the leader!"
   promoLineB$=charName$(charJesus)+" told me that I should take over..."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(5),promoActor(4),1,4)
   promoLineA$="No, everybody knows that I'm the best at"
   promoLineB$="meditating! Nobody else has powers like mine..."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(6),promoActor(5),1,1)
   promoLineA$="Well, I'm the one that discovered "+charName$(charJesus)+"!"
   promoLineB$="You wouldn't even know "+Him$(g)+" if it wasn't for me..."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(3),promoActor(6),1,2)
   promoLineA$="Why don't we let the public decide?"
   promoLineB$="Everybody knows they love me the most!"
  EndIf
  If promoTim>1650 And promoTim<3575
   camFoc=promoActor(1) : pFoc(promoActor(1))=0
   pPromoStance(promoActor(1))=3 : pBlinkTim(promoActor(1))=10 
   chWordTargetVol#=0.5
  EndIf
  If promoTim>1650 And promoTim<1950
   promoLineA$="Remember what I said to you, "+charName$(charStar)+"."
   promoLineB$="The 'greatest' among you must be the LEAST!"
  EndIf
  If promoTim>1975 And promoTim<2275
   promoLineA$="The others are still enslaved by their egos."
   promoLineB$="Leave them to chase the approval of men!"
  EndIf
  If promoTim>2300 And promoTim<2600
   promoLineA$="Go out on your own and practise what you"
   promoLineB$="preach. Lead by EXAMPLE - not by force!"
  EndIf
  If promoTim>2625 And promoTim<2925
   promoLineA$="The people will hear your voice eventually."
   promoLineB$="You will be the unsung hero of history..."
  EndIf
  If promoTim>2950 And promoTim<3250
   promoLineA$="Your version of events won't be written on"
   promoLineB$="stone, but on the hearts of everyone you meet!"
  EndIf
  If promoTim>3275 And promoTim<3575
   promoLineA$="And when they arrive at their own understanding of life,"
   promoLineB$="let their unique testimony be called 'The You Testament'..."
  EndIf
  If promoTim>3575 And promoTim<9975
   charSoul(charStar)=charSoul(charStar)+100  
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 82. THE NEXT GENERATION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=82
  promoReference$="Matthew 28:19-20"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Excuse me, are you "+charName$(charStar)+"?"
   promoLineB$="Is it true that you walked with "+charName$(charJesus)+"?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,2)
   promoLineA$="Yes, I was a follower of "+charName$(charJesus)+" - and"
   promoLineB$="I'm not hiding from you people anymore!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Oh, don't worry - I'm not against you!"
   promoLineB$="I only ask because I want to learn too..."
   If promoTim>700 And (pAnim(promoActor(2))=21 Or pAnim(promoActor(2))=23) Then ChangeAnim(promoActor(2),22) : pSitAgenda(promoActor(2))=0
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="People say that you can invoke the power of God and"
   promoLineB$="perform miracles! Can you do teach me how to do that?"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="Sit down, my little one - and when you"
   promoLineB$="rise, your life will never be the same again..."
   If promoTim>1350 And pAnim(promoActor(1))<20 Then ChangeAnim(promoActor(1),20) : pSitAgenda(promoActor(1))=125
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="You must share your memories of "+charName$(charJesus)+" too!"
   promoLineB$="Is it true that "+Lower$(He$(g))+" could walk on water?"
   If promoTim>1675 And pAnim(promoActor(2))<20 Then ChangeAnim(promoActor(2),20) : pSitAgenda(promoActor(2))=125
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="Haha, there aren't enough books in the world to tell"
   promoLineB$="that story! Only one person really knows the truth..."
  EndIf
  If promoTim>2275 And promoTim<9975
   slotPreview(slot)=CreateImage(GraphicsWidth(),GraphicsHeight())
   GrabImage slotPreview(slot),GraphicsWidth()/2,GraphicsHeight()/2
   ChangeRelationship(charProtege,charStar,1)
   charSoul(charStar)=charSoul(charStar)+100 
   gamStory=gamStory+1 : promoTim=9975
   gamCompleted=1
  EndIf
 EndIf
 ;ADDITIONAL DISCOURSES
 AdditionalDiscourses()
 ;---------------------------------------------------------------------------------
 ;multiple choice
 If promoStage=1
  If charMind(charStar)<0 Then foc=2
  If gamPromo=143
   If foc=1 Then mood=1 Else mood=3
  Else
   If foc=1 Then mood=3 Else mood=1
  EndIf
  Speak(promoActor(1),promoActor(2),mood,-1)
  width=760 : height=40
  SqueezeStoryFont(promoOptionA$,rX#(width),rY#(height))
  If foc=1 Then Outline(promoOptionA$,rX#(400),rY#(515),25,25,25,250,250,250)
  If foc=2 Then Outline(promoOptionA$,rX#(400),rY#(515),0,0,0,100,100,100)
  SqueezeStoryFont(promoOptionB$,rX#(width),rY#(height))
  If foc=1 Then Outline(promoOptionB$,rX#(400),rY#(560),0,0,0,100,100,100)
  If foc=2 Then Outline(promoOptionB$,rX#(400),rY#(560),25,25,25,250,250,250)
 EndIf
 ;display lines
 If promoTim>25 And promoTim<9975
  width=760 : height=40
  SqueezeStoryFont(promoLineA$,rX#(width),rY#(height))
  If promoLineB$="" Then y=535 Else y=515
  Outline(promoLineA$,rX#(400),rY#(y),25,25,25,250,250,250)
  SqueezeStoryFont(promoLineB$,rX#(width),rY#(height))
  Outline(promoLineB$,rX#(400),rY#(560),25,25,25,250,250,250)
  ;bible reference
  SetFont fontQuote(3)
  Outline(promoReference$,rX#(400),rY#(30),0,0,0,75,75,75)
 EndIf
 ;end conversation
 If promoTim>10000
  If gamPromo=110 Then go=2 ;go to trial
  If gamPromo=111 Then go=3 ;player absolved
  If gamPromo=112 Then go=4 ;player sentenced 
  If gamPromo<>116 Then RemovePromo(gamPromo)
  promoUsed(gamPromo)=1
  If promoBlock(gamPromo)=0 Then promoBlock(gamPromo)=10000
  promoActor(1)=0 : promoActor(2)=0 : promoActor(3)=0
  If gamStoryDelay<250 Then gamStoryDelay=250
  gamPromo=0 : promoDelay=250
  camFoc=charPlayer(charStar)
 EndIf
End Function

;////////////////////////////////////////////////////////////////
;---------------------- RELATED FUNCTIONS -----------------------
;////////////////////////////////////////////////////////////////

;TRIGGER PROMO
Function TriggerPromo(promo,actorA,actorB,actorC)
 If gotim>100 And gamPromo=0
  ;reset promo status
  gamPromo=promo : promoTim=0
  promoStage=0 : promoEffect=0
  promoPublic=0
  ;assign cast
  For cyc=1 To 6
   promoActor(cyc)=0
  Next
  promoActor(1)=actorA : promoActor(2)=actorB : promoActor(3)=actorC
  ;assign stance
  For cyc=1 To 6
   pPromoStance(promoActor(cyc))=Rnd(0,5)
  Next
 EndIf
End Function

;PLAYER INVOLVED IN A SCENE?
Function FindActor(cyc)
 acting=0
 If gamPromo>0
  For count=1 To 6
   If promoActor(count)>0 And cyc=promoActor(count) Then acting=count
  Next
 EndIf
 Return acting
End Function

;ASSIGN RANDOM ACTORS
Function AddRandomActors()
 For cyc=1 To 6
  If promoActor(cyc)=0
   its=0
   Repeat
    satisfied=1 : its=its+1
    newbie=Rnd(1,no_plays) 
    If FindActor(newbie)>0 Or newbie=charPlayer(charStar) Then satisfied=0
    If charHealth(pChar(newbie))=0 Or charCrucified(pChar(newbie))>0 Then satisfied=0
    If its>100 Then satisfied=1
   Until satisfied=1
   promoActor(cyc)=newbie
  EndIf
 Next
End Function

;MAKE CHARACTER SPEAK
Function Speak(cyc,target,expression,stance)
 ;switch focus
 camFoc=cyc : camType=10
 If target<>cyc
  pFoc(cyc)=target : pFocBlock(cyc)=50
  If target>0 Then pFoc(target)=cyc : pFocBlock(target)=50 
 EndIf
 For v=1 To no_plays
  If cyc<>v And (FindActor(v)>0 Or promoPublic=1) Then pFoc(v)=cyc : pFocBlock(v)=50
 Next
 ;change expression
 If promoTim>25 Then pSpeaking(cyc)=1 : promoSpeaker=cyc
 If expression>0 Then pEyes(cyc)=expression
 If stance=>0 Then pPromoStance(cyc)=stance
End Function

;RESET EXPRESSIONS
Function ResetExpressions(cyc) 
 pOldEyes(cyc)=pEyes(cyc)
 If FindActor(cyc)=0
  pEyes(cyc)=charDemeanour(pChar(cyc))
  If pFoc(cyc)>0 And HeadViable(cyc)
   If charRelationship(pChar(cyc),pChar(pFoc(cyc)))<0 Then pEyes(cyc)=pEyes(cyc)-1
   If charRelationship(pChar(cyc),pChar(pFoc(cyc)))>0 Then pEyes(cyc)=pEyes(cyc)+1
   If charAngerTim(pChar(cyc),pChar(pFoc(cyc)))>0 Then pEyes(cyc)=1
  EndIf
  If charMind(pChar(cyc))<0 Then pEyes(cyc)=1
 EndIf
 If pEyes(cyc)<1 Then pEyes(cyc)=1
 If pEyes(cyc)>3 Then pEyes(cyc)=3
 pSpeaking(cyc)=0
End Function

;APPLY FACIAL EXPRESSIONS
Function FacialExpressions(cyc)
 ;eye expressions 
 If pEyes(cyc)<1 Then pEyes(cyc)=1
 If pEyes(cyc)>3 Then pEyes(cyc)=3
 If pEyes(cyc)<>pOldEyes(cyc) And pEyes(cyc)>0
  EntityTexture pLimb(cyc,1),tEyebrows(pEyes(cyc)),0,3
  pOldEyes(cyc)=pEyes(cyc)
 EndIf
 ;mouth expressions
 If pSpeaking(cyc)=1
  randy=Rnd(0,3)
  If randy=0 Then pMouth(cyc)=Rnd(-2,5)
  If pMouth(cyc)<0 Then pMouth(cyc)=0
  EntityTexture pLimb(cyc,1),tMouth(pMouth(cyc)),0,4
 EndIf
 If pSpeaking(cyc)=0 And pMouth(cyc)>0
  pMouth(cyc)=0
  EntityTexture pLimb(cyc,1),tMouth(0),0,4
 EndIf
End Function