;//////////////////////////////////////////////////////////////////////////////
;------------------------ MUHAMMAD PROJECT: STORYLINES ------------------------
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
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 1. REVELATION ON MOUNT HIRA ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=1
  promoReference$="Surah 96:1-8, Hadith 1:2"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,1)
   promoLineA$="Hey, are you OK? You look like you've seen"
   promoLineB$="a ghost! What were you doing in that cave?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),0,3,5) : chWordTargetVol#=0.5
   promoLineA$="Can you hear that noise? It's like a bell is"
   promoLineB$="ringing in my skull! I can think of nothing else."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),0,2,4)
   promoLineA$="I'm told to 'read' something, but I don't know what!"
   promoLineB$="All I see is white symbols against the darkness."
   pPensiveTim(promoActor(2))=100
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="I don't even have a choice in the matter! I find"
   promoLineB$="myself saying things before I've even understood them?!"
   pPensiveTim(promoActor(2))=0
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(2),1,1)
   promoLineA$="I think you've been alone up this mountain too long!"
   promoLineB$="Let me take you back to the city to get some help."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="I knew you were going to say that! I saw the"
   promoLineB$="words before they even left your mouth!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),2,5)
   promoLineA$="Everything we say and do is already written on a"
   promoLineB$="tablet in heaven. I got a glimpse of it just now."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="You don't know how right you are. We need to go to"
   promoLineB$="Mecca. I have something important to tell the people..."
  EndIf
  If promoTim>2600 And promoTim<9975
   ChangeRelationship(charStar,charJesus,1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 2. PREACHING IN MECCA ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=2
  promoReference$="Surah 74:2"
  If promoTim<325
   Speak(promoActor(2),promoActor(3),3,4)
   promoLineA$="Listen to me, my brothers! I committed my life"
   promoLineB$="to finding the truth and I have found it indeed."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(4),3,5)
   promoLineA$="I have seen the way things really are!"
   promoLineB$="I have encountered the God of all Gods!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(5),1,1)
   promoLineA$="You are in error when you worship created"
   promoLineB$="things instead of the Creator himself."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(6),promoActor(2),1,2)
   promoLineA$="Where is this 'God' of yours that we might"
   promoLineB$="worship at his feet? What does he look like?"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(6),2,4)
   promoLineA$="Allah doesn't look like ANYTHING because"
   promoLineB$="he's no one 'thing'. Nor is he in any one place."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(3),promoActor(2),1,2)
   promoLineA$="How convenient! An invisible God that doesn't"
   promoLineB$="look like anything and can't be found anywhere!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(3),promoActor(2),1,2)
   promoLineA$="This God of yours is as absent as your brain!"
   promoLineB$="Crawl back into the cave that you came from."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(3),1,5)
   promoLineA$="You're not listening! I saw how this entire"
   promoLineB$="world was made! Nothing is as it seems..."
  EndIf
  If promoTim>2600 And promoTim<9975
   For cyc=1 To no_plays
    If pChar(cyc)<>charStar And pChar(cyc)<>charJesus Then ChangeRelationship(pChar(cyc),charJesus,-1)
   Next
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 3. TAKE ME TO KHADIJAH ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=3
  promoReference$="Surah 25:4"
  g=GetGender(charKhadijah)
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$=charName$(charJesus)+", you seem like a nice guy but you've"
   promoLineB$="got to get a grip! People don't want to hear this stuff."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),2,1)
   promoLineA$="You've been through too much to hold court with"
   promoLineB$="these people. Maybe you should get some rest?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="You're right, "+charName$(charStar)+". I'm too exhausted"
   promoLineB$="to do justice to what I saw on Mount Hira."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,2)
   promoLineA$="I need to get back to my wife, "+charName$(charKhadijah)+"."
   promoLineB$=He$(g)+"'ll help me make sense of all of this!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="Can you help me reach "+Lower$(Him$(g))+" at the port in Rabigh?"
   promoLineB$="I'm still a little too shaken up to get there alone."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(1),promoActor(2),1,2)
   promoLineA$="Alright, so long as you promise to stay quiet!"
   promoLineB$="These ideas of yours will get us into trouble..."
  EndIf
  If promoTim>1950 And promoTim<9975
   ChangeRelationship(charStar,charJesus,1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 4. COMFORTED BY KHADIJAH ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=4
  promoReference$="Surah 93:1-11, Hadith 1:3"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,1)
   promoLineA$=charName$(charJesus)+", where have you been? You look like"
   promoLineB$="you've been dragged through the streets of Mecca!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),3,5)
   promoLineA$=charName$(charKhadijah)+", thank God I've found you! I was meditating"
   promoLineB$="on Mount Hira and I finally transcended this world!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),3,4)
   promoLineA$="I saw and heard things I can't even find the words"
   promoLineB$="to describe! Ideas that could change the world."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),1,2)
   promoLineA$="You sound like one of those drug-addled shaman!"
   promoLineB$="Anybody can have a 'vision' in that state."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(3),promoActor(1),1,5) : g=GetGender(charJesus)
   promoLineA$=charName$(charJesus)+" and I live a pure existence!"
   promoLineB$="Any experience "+Lower$(He$(g))+" has must be genuine."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(3),2,3) : g=GetGender(charStar)
   promoLineA$="But what if "+Lower$(He$(g))+"'s right? What if it was just a vivid"
   promoLineB$="dream? I can't even think straight anymore."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(3),promoActor(2),3,4)
   promoLineA$="A tree is known by its fruit. If what you saw"
   promoLineB$="was so moving then let it inform your actions."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(3),promoActor(2),3,5)
   promoLineA$="You can't force people to believe you. You have to"
   promoLineB$="practice what you preach and make its value clear."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(3),promoActor(2),1,1)
   promoLineA$="But before you do anything you need to rest up and get"
   promoLineB$="your health back! A broken instrument makes no music..."
  EndIf
  If promoTim>2925 And promoTim<9975
   ChangeRelationship(charStar,charKhadijah,1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 5. PREACHING IN MECCA ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=5
  promoReference$="Surah 25:3-9"
  If promoTim<325
   Speak(promoActor(2),promoActor(6),3,5)
   promoLineA$="I come before you again, my brothers!"
   promoLineB$="Last time I was intoxicated by what I saw."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(4),3,4)
   promoLineA$="I am an ordinary man like any of you, but I"
   promoLineB$="was permitted to 'know what most men know not'."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(5),1,5)
   promoLineA$="My message is important. Do not reject it"
   promoLineB$="because it comes through a fallible messenger!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(6),promoActor(2),1,2)
   promoLineA$="Get to the point! What 'message' could be so important"
   promoLineB$="that you have to make a spectacle of yourself like this?"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(6),1,5)
   promoLineA$="You worship the material objects in this shrine,"
   promoLineB$="but I know for a fact that they are insignificant!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(5),1,5)
   promoLineA$="There is only ONE true God - and you put your"
   promoLineB$="relationship with him in jeopardy with this nonsense!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(3),promoActor(2),1,1)
   promoLineA$="Mind your tongue, "+charName$(charJesus)+"! Do you have any"
   promoLineB$="idea how many tourists the Ka'ba attracts?"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(3),promoActor(2),1,5)
   promoLineA$="It accommodates 360 belief systems! Our"
   promoLineB$="society would crumble without that income."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(3),1,5)
   promoLineA$="There is only ONE belief system of any consequence!"
   promoLineB$="You accept hundreds of cheap imitations in its place."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(3),1,1)
   promoLineA$="You just said yourself that your only concern is"
   promoLineB$="money! You dignify any superstition that is profitable."
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(2),promoActor(6),1,4)
   promoLineA$="People worship everything EXCEPT the one true God!"
   promoLineB$="What kind of God can be confined to a shrine or statue?"
  EndIf
  If promoTim>3600 And promoTim<3900
   Speak(promoActor(2),promoActor(4),1,5)
   promoLineA$="The real God is EVERYWHERE! He's closer to you than"
   promoLineB$="your jugular vein. Why look outside of yourselves?"
  EndIf
  If promoTim>3925 And promoTim<4225
   Speak(promoActor(5),promoActor(2),1,4)
   promoLineA$=charName$(charJesus)+" is right. We've buried the real God under"
   promoLineB$="a mountain of idols! We're harming our own souls."
  EndIf
  If promoTim>4250 And promoTim<4550
   Speak(promoActor(3),promoActor(5),1,1)
   promoLineA$="How dare you question the Gods of our ancestors! If it"
   promoLineB$="was good enough for them then it's good enough for you!"
  EndIf
  If promoTim>4575 And promoTim<4875
   Speak(promoActor(3),promoActor(4),1,5) : g=GetGender(charJesus)
   promoLineA$=charName$(charJesus)+" wants to tear down our society and rebuild"
   promoLineB$="it in "+Lower$(His$(g))+" own image! "+He$(g)+" has gone too far this time."
  EndIf
  If promoTim>4900 And promoTim<5200
   Speak(promoActor(3),promoActor(2),1,1)
   promoLineA$="At first we found your rhetoric amusing, but now it"
   promoLineB$="seems you're a rabid dog that needs to be put down..."
  EndIf
  If promoTim>5200 And promoTim<9975
   ChangeRole(pChar(promoActor(2)),2)
   For cyc=1 To no_plays
    If charRole(pChar(cyc))<2 And pChar(cyc)<>charStar
     ChangeRelationship(pChar(cyc),charJesus,-1)
     pAgenda(cyc)=1 : pFoc(cyc)=charPlayer(charJesus) : pFocBlock(cyc)=1000
     charAngerTim(pChar(cyc),charJesus)=1000
    EndIf
   Next
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 6. NOT WORTH THE HASSLE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=6
  promoReference$="Surah 17:41"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="Every time I try to help them, it only"
   promoLineB$="seems to make them more and more angry?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="It wasn't supposed to be this way."
   promoLineB$="Nothing is worth this much aggravation."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="Even if Allah does exist, he seems to have deserted me"
   promoLineB$="now. I haven't had a revelation since the first one."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="Take me back to "+charName$(charKhadijah)+". The only life"
   promoLineB$="that awaits me now is that of a family man..."
  EndIf
  If promoTim>1300 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 7. DEATH OF KHADIJAH ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=7
  promoReference$="Surah 3:140"
  g=GetGender(charKhadijah)
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,1) : pFoc(promoActor(2))=charPlayer(charKhadijah)
   promoLineA$="Oh my God, what's happened to "+charName$(charKhadijah)+"?"
   promoLineB$=He$(g)+" was fine the last time we saw "+Lower$(Him$(g))+"!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,-1) : pFoc(promoActor(2))=charPlayer(charKhadijah)
   promoLineA$="My queen has died. I was so busy talking about"
   promoLineB$="God that I forgot I had a Goddess at home."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),1,2) : pFoc(promoActor(2))=charPlayer(charKhadijah)
   promoLineA$="But how can this happen to a 'prophet'? What use"
   promoLineB$="is a God that cannot keep your own wife alive?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,-1) : pFoc(promoActor(2))=charPlayer(charKhadijah)
   promoLineA$="I've been asking myself that very same question."
   promoLineB$="Another revelation brought forth the answer."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="It seems suffering is not something to be 'avoided'."
   promoLineB$="Rather, it is a 'test' that needs to be overcome."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="I was given the image of a butterfly taking to the"
   promoLineB$="skies after shedding its life as a caterpillar."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,-1) : pFoc(promoActor(2))=charPlayer(charKhadijah)
   promoLineA$="A struggle in this life is followed by freedom"
   promoLineB$="in the hereafter. That's where "+charName$(charKhadijah)+" is now."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="The timing is no coincidence. It is I who must"
   promoLineB$="also embrace the suffering ahead of me."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Leave me to bury my wife and meet me later on"
   promoLineB$="Mount Hira. It's time for you to see the world as I do..."
  EndIf
  If promoTim>2925 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 8. SEEING AS I DO ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=8
  promoReference$="Surah 15:26"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,4) 
   promoLineA$=charName$(charJesus)+", why have you dragged me up this"
   promoLineB$="mountain?! What is there to see up here?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="What is there to see DOWN THERE?!"
   promoLineB$="Only the illusion of the material world."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,-1) 
   promoLineA$="From now on, you must dispense of the"
   promoLineB$="illusion and see life the way I do."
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
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Welcome to the REAL world! This is what has"
   promoLineB$="always been lurking underneath what you see."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Everything in the universe is made of the same"
   promoLineB$="substance. Allah uses it to make what he will."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="All of life is inter-connected and exists for a"
   promoLineB$="reason. The wisdom of Allah shines through it."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="History is littered with prophets who have seen what"
   promoLineB$="you now see. How do you even begin to explain it?!"
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),2,1)
   promoLineA$="Many have struggled to convey this truth to a"
   promoLineB$="disbelieving world. The people don't understand."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="But understand it they must! Until a man knows"
   promoLineB$="what life is, how can he hope to live a good one?"
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(2),promoActor(1),2,5)
   promoLineA$="And yet they would be driven crazy if they saw the world"
   promoLineB$="this way! We must shoulder the burden on their behalf."
  EndIf
  If promoTim>3600 And promoTim<3900
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="We have been granted a flicker of truth so that"
   promoLineB$="we might set the world alight and illuminate it!"
   If promoEffect=<1 Then pReachAgenda(promoActor(2))=50
   If promoTim>3700 And promoEffect=<1
    ProduceSound(0,sMiracle,22050,1)
    WireFrame 0 : promoEffect=2
   EndIf
  EndIf 
  If promoTim>3925 And promoTim<4225
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Our mission begins. Meet me outside the gates of Mecca"
   promoLineB$="in Mina and I'll show you how to cultivate this state..."
  EndIf
  If promoTim>4225 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 9. LEARNING TO PRAY ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=9
  promoReference$="Surah 17:78-80"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,2)
   promoLineA$=charName$(charJesus)+", what are you doing down there? Why would"
   promoLineB$="a prophet of God sit on the ground like a beggar?!"
   If pSitAgenda(promoActor(2))>250 Then pSitAgenda(promoActor(2))=100
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$=charName$(charStar)+", come and sit with me! This is how"
   promoLineB$="I made contact with Allah on Mount Hira."
   If promoTim>450 And pAnim(promoActor(1))<20 Then ChangeAnim(promoActor(1),190) : pSitAgenda(promoActor(1))=100
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Most men are too proud to bow before ANYTHING,"
   promoLineB$="but that ego is what keeps them separate from Allah."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1) : pFoc(promoActor(2))=0
   promoLineA$="Allah is not a thunderous monster! She is a delicate butterfly"
   promoLineB$="that will only land on you when you are still and silent."
   pBlinkTim(promoActor(2))=100
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="If you bow down as low as you can, everything"
   promoLineB$="else will disappear and only Allah will remain!"
   pSitAgenda(promoActor(2))=1000
   If promoTim>1425 And pAnim(promoActor(1))=191 Then ChangeAnim(promoActor(1),193) : pSitAgenda(promoActor(1))=1000
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Can you hear that humming sound? That is the"
   promoLineB$="vibration of Allah's energy stirring in you!"
   pSitAgenda(promoActor(2))=1000 : chWordTargetVol#=0.5
  EndIf 
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="Once you have cultivated enough of that energy,"
   promoLineB$="you can use it to accomplish miraculous things!"
   pSitAgenda(promoActor(2))=1000 
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="You just need to know what you want and where to look."
   promoLineB$="I've already taught you the power of divine insight."
   pSitAgenda(promoActor(2))=1000 
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="But remember that Allah's power remains the"
   promoLineB$="greatest power of all! We merely tap into it."
   If promoTim>2725 Then pSitAgenda(promoActor(1))=100
   pSitAgenda(promoActor(2))=100
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="You should pray like this several times per day"
   promoLineB$="to touch base with Allah and remain inspired."
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(2),promoActor(1),3,-1)
   promoLineA$="I've already given you a lot to think about."
   promoLineB$="Let us prepare to put this knowledge to use..."
   If pAnim(promoActor(2))=191 Then ChangeAnim(promoActor(2),192) : pSitAgenda(promoActor(2))=0
   If promoTim>3375 And pAnim(promoActor(1))=191 Then ChangeAnim(promoActor(1),192) : pSitAgenda(promoActor(1))=0
  EndIf
  If promoTim>3575 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(1)=1 : powerLearned(15)=1
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 10. ABUSED SLAVE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=10
  promoReference$="Surah 2:177, Hadith 1:29"
  g=GetGender(charSlave)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="Hey, what are you doing to this "+Lower$(Man$(g))+"?"
   promoLineB$="What could possibly warrant such abuse?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,5)
   promoLineA$=He$(g)+"'s not a '"+Lower$(Man$(g))+"' - "+Lower$(He$(g))+"'s a SLAVE!"
   promoLineB$=He$(g)+" belongs to me, but "+Lower$(He$(g))+" won't work."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$="There's only one 'slave' as far as I can see."
   promoLineB$="It is YOU who is enslaved by the ego!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="If you could see as Allah does, you would know"
   promoLineB$="there is no difference between you and this "+Lower$(Man$(g))+"."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="It's not "+Lower$(Him$(g))+" that fails to 'work', it is YOU"
   promoLineB$="who fails to work in accordance with Allah!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="I'm well aware of the connection between myself"
   promoLineB$="and this "+Lower$(Man$(g))+". "+He$(g)+" is the tool that my hands use!"
  EndIf 
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="All men are equal in the sight of Allah!"
   promoLineB$="Nobody deserves to be 'used' by another."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="This individual must be freed at once and"
   promoLineB$="allowed to exercise "+Lower$(His$(g))+" free will."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(1),promoActor(2),1,2)
   promoLineA$="How dare you presume to tell me what to do with"
   promoLineB$="my own property?! It's none of your business."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="Then I will make it my 'business'!"
   promoLineB$="I will buy "+Lower$(His$(g))+" freedom from you at any cost."
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(2),promoActor(3),3,1)
   promoLineA$=charName$(charStar)+", go out and find some money so that"
   promoLineB$="we can negotiate the release of this slave..."
  EndIf
  If promoTim>3575 And promoTim<9975
   ChangeRelationship(charSlaveMaster,charSlave,-1)
   ChangeRelationship(charSlaveMaster,charJesus,-1)
   ChangeRelationship(charSlaveMaster,charStar,-1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 11. FREE SLAVE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=11
  promoReference$="Surah 2:177, Hadith 1:29"
  g=GetGender(charSlave)
  If promoTim<325
   Speak(promoActor(1),promoActor(4),1,1)
   promoLineA$="Here's the only thing you care about!"
   promoLineB$="Now release the thing Allah cares about."
   If promoTim>25 Then HandOver(promoActor(1),promoActor(4))
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(4),promoActor(1),2,4)
   promoLineA$="You consider this slave to be worth a lot?!"
   promoLineB$="Whatever you want with "+Lower$(Him$(g))+", "+Lower$(He$(g))+"'s all yours now."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),promoActor(2),1,4)
   promoLineA$="I see I've traded one master for another?"
   promoLineB$="When will this life of mine ever end?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),3,5)
   promoLineA$="It has ended! We did not purchase you to work"
   promoLineB$="for us. Our only intention was to set you free."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(3),3,4)
   promoLineA$="Follow us in the ways of Allah!"
   promoLineB$="It is him you 'work' for now..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(3),promoActor(2),3,4)
   promoLineA$="I don't know what to say! This God of yours"
   promoLineB$="is indeed a master I can be obedient to!"
  EndIf 
  If promoTim>1950 And promoTim<9975
   charAngerTim(charSlaveMaster,charSlave)=0
   ChangeRole(charSlave,2)
   ChangeRelationship(charSlave,charJesus,1)
   ChangeRelationship(charSlave,charStar,1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 12. ABUSED WOMAN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=12
  promoReference$="Surah 33:35"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="Hey, what are you doing to that woman?"
   promoLineB$="What has she done to deserve such abuse?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="She's a filthy whore! She brings shame"
   promoLineB$="on my household by revealing her flesh!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="Allah is far more concerned about the"
   promoLineB$="fact you have clothed her in SCARS!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),1,1)
   promoLineA$="What are you talking about? She's a mere"
   promoLineB$="WOMAN! I can do with her whatever I like."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Men and women are EQUAL in the sight of Allah!"
   promoLineB$="They are companions of men - not their property."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="It's plain to see that men are stronger!"
   promoLineB$="Women were made weak so as to obey us!"
  EndIf 
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="Perhaps you need to see that it is YOU"
   promoLineB$="who is rendered 'weak' by the power of Allah!"
   pReachAgenda(promoActor(2))=25
   If promoTim>2125 Then camFoc=promoActor(1)
   If promoTim>2150 And promoEffect=0
    ProduceSound(p(promoActor(2)),sMiracle,22050,1)
    pDizzyTim(promoActor(1))=1000
    promoEffect=1
   EndIf
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$="If you cannot control yourself then"
   promoLineB$="Allah will compass around your evil."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(3),promoActor(2),3,4)
   promoLineA$="Thank you! I never thought I would be"
   promoLineB$="free of that oppressive relationship."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(3),3,2)
   promoLineA$="You are free to enter into a relationship with"
   promoLineB$="the one true God now! He will never harm you..."
  EndIf
  If promoTim>3250 And promoTim<9975
   ChangeRelationship(charWomanAbuser,charWoman,-1)
   ChangeRelationship(charWomanAbuser,charJesus,-1)
   ChangeRelationship(charWomanAbuser,charStar,-1)
   ChangeRelationship(charWoman,charJesus,1)
   ChangeRelationship(charWoman,charStar,1)
   ChangeRole(charWoman,2)
   charAngerTim(charWomanAbuser,charWoman)=0
   gamStory=gamStory+1 : promoTim=9975
   powerLearned(3)=1
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 13. INFANTICIDE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=13
  promoReference$="Surah 17:31"
  g=GetGender(charChild)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="Hey, why have you brought this child out to the"
   promoLineB$="desert? Innocent souls have no place here!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="The parasite must die! How am I supposed to"
   promoLineB$="feed another mouth? I can barely feed myself!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="No life deserves to end for such selfish reasons!"
   promoLineB$="A creator must take responsibility for his creation."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="Allah has ensured there is always enough sustenance."
   promoLineB$="People need only adjust their way of life."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="It's not the child that deserves to be killed."
   promoLineB$="It's your EGO that must be buried in this desert!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(1),promoActor(2),1,2)
   promoLineA$="That's easy for you to say! It's my decision to"
   promoLineB$="make and I'm going to dispose of this parasite!"
  EndIf 
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="Fine, have it your way! But allow me to show"
   promoLineB$="you how Allah perceives this battle of yours."
   If promoTim>2075
    If promoTim<2200 Then pReachAgenda(promoActor(2))=25
    pFoc(promoActor(2))=promoActor(3) : camFoc=promoActor(3)
   EndIf
   If promoTim>2150 And promoEffect=0
    ProduceSound(p(promoActor(2)),sMiracle,22050,1)
    charHeight(charChild)=70 : UpdateSize(promoActor(3))
    pPensiveTim(promoActor(3))=100 : promoEffect=1
    charHealth(charChild)=1000 : charMind(charChild)=1000
   EndIf
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="The persecuted soul is raised high by Allah,"
   promoLineB$="whereas the oppressor is brought LOW!"
   If promoTim>2325 And promoTim<2400 Then pReachAgenda(promoActor(2))=25
   If promoTim>2350 Then camFoc=promoActor(1)
   If promoTim>2400 And promoEffect=<1
    ProduceSound(p(promoActor(2)),sMiracle,22050,1)
    charHeight(charChildAbuser)=20 : UpdateSize(promoActor(1))
    pPensiveTim(promoActor(1))=100 : promoEffect=2
   EndIf
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$="Now exert your power over another life!"
   promoLineB$="It is you who is at the mercy of another..."
  EndIf
  If promoTim>2925 And promoTim<9975
   ChangeRelationship(charChildAbuser,charChild,-1)
   ChangeRelationship(charChildAbuser,charJesus,-1)
   ChangeRelationship(charChildAbuser,charStar,-1)
   ChangeRelationship(charChild,charJesus,1)
   ChangeRelationship(charChild,charStar,1)
   ChangeRole(charChild,2)
   charAngerTim(charChild,charChildAbuser)=1000
   powerLearned(12)=1
   gamStory=gamStory+1 : promoTim=9975
   promoUsed(101)=0
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 14. INVISIBLE EYES ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=14
  promoReference$="Surah 17:45"
  If promoTim<325
   Speak(promoActor(1),0,2,3) : g=GetGender(charJesus)
   promoLineA$="Where has "+charName$(charJesus)+" gone? I haven't seen "+Lower$(Him$(g))+" since"
   promoLineB$=Lower$(He$(g))+" was in the desert. I hope "+Lower$(He$(g))+" survived out there!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,2)
   promoLineA$="Ye of little faith, "+charName$(charStar)+"! There is nowhere"
   promoLineB$="on this earth Allah's protection cannot reach."
   If promoTim>450 And promoEffect=0
    ProduceSound(0,sMiracle,22050,1)
    charVisibility#(charJesus)=1.0
    ChangeVisibility(promoActor(2),charVisibility#(charJesus))
    promoEffect=1
   EndIf
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),1,4) : pPensiveTim(promoActor(1))=25
   promoLineA$=charName$(charJesus)+", is that you? How did you materialize"
   promoLineB$="out of thin air? I must be hallucinating!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="I was always here! The power of Allah simply drew"
   promoLineB$="a veil between us to make me appear invisible."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="Allah cloaked me so that I may see how people"
   promoLineB$="behave when they think no one is watching."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="But someone is always watching! No matter where"
   promoLineB$="we go, we cannot escape the gaze of Allah."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),1,2)
   promoLineA$="Suffice to say, I was displeased with what I saw."
   promoLineB$="I must confront the people about their actions..."
  EndIf 
  If promoTim>2275 And promoTim<9975
   ChangeRelationship(charJesus,charStar,1) : powerLearned(16)=1    
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 15. DESTINED FOR HELL ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=15
  promoReference$="Surah 17:13-14"
  If promoTim<325
   Speak(promoActor(2),promoActor(3),1,5)
   promoLineA$="Hear me, you wicked and corrupt generation!"
   promoLineB$="I bring a warning about the 'Day Of Judgment'."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(4),1,4)
   promoLineA$="Allah has exposed me to your sinful ways."
   promoLineB$="I have seen men, women, and child slain?!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(5),1,5)
   promoLineA$="The souls of those you have wronged cry out"
   promoLineB$="against you! Allah has been keeping a record."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(6),1,1)
   promoLineA$="When you shed this mortal shell, your soul will"
   promoLineB$="be left to contemplate how it conducted itself."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(4),1,5)
   promoLineA$="You will burn with regret when you read your record!"
   promoLineB$="Allah has prepared the fire for those that go astray."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(3),promoActor(2),1,4)
   promoLineA$="Well let this God of yours punish us NOW if"
   promoLineB$="there is such a thing to fear! I dare him to!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),1,5)
   promoLineA$="You beckon it now - but if you knew what was in"
   promoLineB$="store for you, you would beg for it to be delayed!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(5),2,1)
   promoLineA$="Allah is oft forgiving and most merciful."
   promoLineB$="He grants you time to mend your ways."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(6),2,4)
   promoLineA$="Only insecure mortals are vindictive."
   promoLineB$="Allah has no desire to punish anyone."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(4),1,5)
   promoLineA$="Allah is like a fire that promises light and"
   promoLineB$="warmth. It is YOU who burn your hands in it!"
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(2),promoActor(3),2,1)
   promoLineA$="You wrong your own souls by defying Allah!"
   promoLineB$="Hurry to prayer and bow before him instead."
  EndIf
  If promoTim>3600 And promoTim<3900
   Speak(promoActor(2),promoActor(5),3,4)
   promoLineA$="Join me at Mount Arafat if you would like"
   promoLineB$="to be initiated into the ways of Allah..."
  EndIf
  If promoTim>3900 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 16. UNIFORM DRESS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=16
  promoReference$="Surah 7:31, Hadith 1:22"
  If promoTim<325
   Speak(promoActor(2),promoActor(3),3,4)
   promoLineA$="Brothers, you have heard the call of Allah and"
   promoLineB$="have surrendered to his will like good Muslims!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(4),3,5)
   promoLineA$="We must consecrate this brotherhood by"
   promoLineB$="distinguishing ourselves from the pagan masses."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="Henceforth, the purity of our actions should be"
   promoLineB$="complemented by the purity of our appearances!"
   If promoTim<800 Then pReachAgenda(promoActor(2))=25
   If promoTim>800 And promoEffect=0
    ProduceSound(p(promoActor(2)),sMiracle,22050,1)
    For v=1 To no_plays
     If charRole(pChar(v))=2 And pChar(v)<>charJesus ;And pChar(v)<>charStar
      AdoptCostume(pChar(v),2)
	  ApplyCostume(v) 
	  For limb=1 To 50
	   charScar(pChar(v),limb)=0
	  Next
	 EndIf 
    Next
    promoEffect=1
   EndIf
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(6),3,4)
   promoLineA$="Allah sees fit to dress you in pure white so that"
   promoLineB$="each Muslim may see his reflection in another."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(5),3,5)
   promoLineA$="But take no pride in this dress of yours. It is"
   promoLineB$="a humble garment that renders all men equal."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(4),1,2)
   promoLineA$="The ignorant masses may persecute you for"
   promoLineB$="wearing it, but we can hide away no longer!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),2,5)
   promoLineA$="We must step forward and demonstrate the"
   promoLineB$="beauty of a life lived in the light of Allah!"
  EndIf
  If promoTim>2275 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 17. CHANGING APPEARANCE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=17
  promoReference$="Surah 7:31, Hadith 1:22"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$=charName$(charJesus)+", how did you instantly change our costumes"
   promoLineB$="like that? I never even knew this material existed!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,2)
   promoLineA$="Have I not showed you how all appearances are"
   promoLineB$="fashioned? The only real fabric is that of Allah!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="All material things are made of the same substance."
   promoLineB$="Allah has the power to change it at any time."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="The way we look is only skin deep! Allah judges"
   promoLineB$="people by the content of their character."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Meditate on this matter and you should find"
   promoLineB$="that you can change your appearance at will."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),2,1)
   promoLineA$="It may come in handy for avoiding detection"
   promoLineB$="as we become an increasingly persecuted people..."
  EndIf
  If promoTim>1950 And promoTim<9975
   powerLearned(11)=1 : powerLearned(13)=1
   gamStory=gamStory+1 : promoTim=9975
   promoUsed(113)=0
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 18. DEMAND FOR A SIGN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=18
  promoReference$="Surah 29:50"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,2) : g=GetGender(charJesus)
   promoLineA$="The conjurer, "+charName$(charJesus)+", blesses us with "+Lower$(His$(g))+" presence!"
   promoLineB$="We've heard that you can perform 'miracles'?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(4),promoActor(2),1,2)
   promoLineA$="How convenient that we've never seen any!"
   promoLineB$="Why don't you do one for us now, "+charName$(charJesus)+"?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(4),1,4)
   promoLineA$="Do you think I value your approval so highly that"
   promoLineB$="I'll do anything you ask like a performing seal?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),1,1)
   promoLineA$="You may be enslaved by your egos but I am not!"
   promoLineB$="It is of no consequence to me what you think."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(5),1,5)
   promoLineA$="My only allegiance is to Allah - not men!"
   promoLineB$="It is from him that all powers come."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$="But one wave of your hand will silence them!"
   promoLineB$="Why don't you demonstrate your power to the masses?"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),2,1)
   promoLineA$="They're not ready for it, "+charName$(charStar)+"!"
   promoLineB$="It would be like casting pearls before swine."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="A miracle would only make them believe because they"
   promoLineB$="have to. Spiritual progress requires more of them."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="Don't fall into the trap of trying to impress men."
   promoLineB$="Allah will withdraw his power if you abuse it."
  EndIf 
  If promoTim>2925 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975 : gamStoryDelay=500
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 19. MAGNETISM ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=19
  promoReference$="Surah 34:36"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$="I see you've managed to attract the attention"
   promoLineB$="of these people WITHOUT performing tricks?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Yes, the poetic words of Allah are the real"
   promoLineB$="miracle! That is what the people thirst for."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$="But how did you convince them to listen to you?"
   promoLineB$="It wasn't long ago that their hearts were closed!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="One who is in tune with Allah draws into his"
   promoLineB$="life everything he needs at any given time."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Whether it's people or possessions, a dynamic"
   promoLineB$="soul attracts what is needed like a magnet!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,2)
   promoLineA$="Meditate on this power and you should be"
   promoLineB$="able to gain access to it for yourself."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),2,5)
   promoLineA$="But be careful! It's not always good to"
   promoLineB$="make yourself the centre of attention."
  EndIf
  If promoTim>2275 And promoTim<9975 Then powerLearned(4)=1 : gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 20. PREACHING TO CHILDREN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=20
  promoReference$="Surah 18:80"
  If promoTim<325
   Speak(promoActor(2),promoActor(3),3,4)
   promoLineA$="Come, my little ones, let me teach you about"
   promoLineB$="the nature of this world you like to play in."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(4),3,5)
   promoLineA$="You are not so far removed from Allah,"
   promoLineB$="so you should understand better than most!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(5),promoActor(2),1,1)
   promoLineA$="We've heard all about you, "+charName$(charJesus)+"!"
   promoLineB$="Our parents said you would try to trick us."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(6),promoActor(2),1,2)
   promoLineA$="They said we could stone you if we saw you."
   promoLineB$="That sounds like a lot of fun to me!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(3),promoActor(1),1,4)
   promoLineA$="Hey, there's another one over there too!"
   promoLineB$="Come on, let's chase these idiots away..."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="We better get out of here, "+charName$(charJesus)+"! There's no"
   promoLineB$="hope if children have even turned against us..."
  EndIf
  If promoTim>1950 And promoTim<9975
   For v=1 To no_plays
    If pChar(v)<>charJesus And pChar(v)<>charStar
     If charRole(pChar(v))=2 Then charRole(pChar(v))=0
     ChangeRelationship(pChar(v),charJesus,-1)
     ChangeRelationship(pChar(v),charStar,-1)
    EndIf
   Next
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 21. SOLACE WITH THE CHRISTIANS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=21
  promoReference$="Surah 3:64"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,3)
   promoLineA$="I was shocked by the way the children responded to"
   promoLineB$="me! The death of innocence is the death of society."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="The problem goes deeper than I ever imagined."
   promoLineB$="It may be time to give up on those people."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="They're like rotten fruit that can never serve"
   promoLineB$="its purpose again and must be disposed of!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),1,4)
   promoLineA$="But who else can we turn to? These"
   promoLineB$="people are all we have to work with."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,2)
   promoLineA$="My wife spoke fondly of the Christians."
   promoLineB$="By all accounts, they are a God-fearing people."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="They know what it's like to be persecuted!"
   promoLineB$="Perhaps we will find solace with them?"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="They have an outpost in Abyssinia."
   promoLineB$="We must go there and seek their support..."
  EndIf
  If promoTim>2275 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 22. MEETING THE CHRISTIANS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=22
  promoReference$="Surah 4:157"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,2)
   promoLineA$="Ah, speak of the devil! I was just enlisting"
   promoLineB$="the help of the Christians in defeating you."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(1),1,4)
   promoLineA$=charName$(charJesus)+" is an insufferable egotist who wants to"
   promoLineB$="force everyone to believe what "+Lower$(He$(g))+" believes."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),1,3)
   promoLineA$="Is this true, "+charName$(charJesus)+"? Are you really trying"
   promoLineB$="to build a new religion in your own image?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,5)
   promoLineA$="My religion is nothing 'new'. It is"
   promoLineB$="the only true religion that ever existed!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="A 'Muslim' is anyone who acknowledges the existence"
   promoLineB$="of the one true God and surrenders to that divinity."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="History is littered with great ones such as this."
   promoLineB$="I understand your prophet, Jesus, was chief among them?"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(1),promoActor(2),1,2)
   promoLineA$="Jesus was more than just a 'prophet'! Watch how"
   promoLineB$="you talk about the only begotten SON OF GOD!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="What do you suppose 'son of God' means?"
   promoLineB$="It's a metaphor for one who REFLECTS God!"
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="But a 'reflection' of something is not the thing itself."
   promoLineB$="You are in error if you mistake one thing for the other."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="Islam dictates that no one and no thing can be"
   promoLineB$="compared to Allah! It is idolatry of the worst kind."
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(3),promoActor(1),1,4)
   promoLineA$="You see what we have to put up with? "+He$(g)+" gets"
   promoLineB$="a kick out of ridiculing other people's beliefs!"
  EndIf
  If promoTim>3600 And promoTim<3900
   Speak(promoActor(3),promoActor(2),1,2)
   promoLineA$="Not only does "+Lower$(He$(g))+" doubt Christ's divinity but"
   promoLineB$=Lower$(He$(g))+" also doubts that the man was even crucified?!"
  EndIf
  If promoTim>3925 And promoTim<4225
   Speak(promoActor(1),promoActor(2),1,1)
   promoLineA$="Who in their right mind would doubt that Christ was"
   promoLineB$="crucified? That sacrifice is the basis of our faith!"
  EndIf
  If promoTim>4250 And promoTim<4550
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="I can assure you that 'Christ' was NOT crucified."
   promoLineB$="It is impossible for a soul such as that to perish."
  EndIf
  If promoTim>4575 And promoTim<4875
   Speak(promoActor(2),promoActor(3),2,5)
   promoLineA$="It was the BODY of Jesus that was killed."
   promoLineB$="His soul was submitted into the hands of Allah."
  EndIf
  If promoTim>4900 And promoTim<5200
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="This is the true meaning of Christianity and Islam."
   promoLineB$="To honour the spiritual at the expense of the physical."
  EndIf
  If promoTim>5225 And promoTim<5525
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$="Brother, you speak about our Lord with an affection"
   promoLineB$="I have not even encountered among my own people!"
  EndIf
  If promoTim>5550 And promoTim<5850
   Speak(promoActor(1),promoActor(2),3,5)
   promoLineA$="I can see that the difference between us is no"
   promoLineB$="greater than the river you crossed to get here."
  EndIf
  If promoTim>5875 And promoTim<6175
   Speak(promoActor(1),promoActor(2),3,1)
   promoLineA$="You are welcome back across that bridge anytime."
   promoLineB$="Your God is our God and we are all one..."
  EndIf
  If promoTim>6175 And promoTim<9975
   ChangeRelationship(charJesus,charChristian,1)
   ChangeRelationship(charJesus,charPilate,-1)
   ChangeRelationship(charChristian,charPilate,-1)
   For v=1 To no_plays
    If charRole(pChar(v))=0 And DeathViable(pChar(v)) Then ChangeRole(pChar(v),2)
   Next
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 23. ACCUSED OF LYING ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=23
  promoReference$="Surah 17:73"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,1)
   promoLineA$="You're a devious creature, "+charName$(charJesus)+"!"
   promoLineB$="You just say what people want to hear."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),1,4)
   promoLineA$="This God of yours is very quick to do your bidding."
   promoLineB$="It's a shame you're not so keen to please your own people!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),1,5)
   promoLineA$="It is Allah that blesses my mind with the right"
   promoLineB$="words at the right time! I have invented nothing."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),2,4)
   promoLineA$="My words go beyond poetry. Bring forth your own"
   promoLineB$="divine insights if you imagine it is so easy!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(3),3,1)
   promoLineA$="Perhaps then you will understand me better."
   promoLineB$="The question is not who hears but who listens..."
  EndIf
  If promoTim>1625 And promoTim<9975
   ChangeRelationship(charJesus,charPilate,-1)
   ChangeRelationship(charStar,charPilate,-1)
   gamStory=gamStory+1 : promoTim=9975
   promoUsed(114)=0
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 24. ASSIMILATING WITH JEWS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=24
  promoReference$="Surah 49:13"
  If promoTim<325
   Speak(promoActor(2),promoActor(3),3,5)
   promoLineA$="O Children of Israel, hear the messenger of God!"
   promoLineB$="His divine words rain down upon you once more."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(4),promoActor(2),1,4)
   promoLineA$="Another prophet? Every day another idiot lays"
   promoLineB$="claim to that title in order to find our favour!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(5),promoActor(2),1,2)
   promoLineA$="We grow weary of having to teach them a lesson!"
   promoLineB$="Spit out your 'message' before we lose patience."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(6),1,1)
   promoLineA$="You were once the pride of human civilization,"
   promoLineB$="but your self-righteous egotism has led you astray!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(3),1,4)
   promoLineA$="Why are you so slow to recognize a prophet"
   promoLineB$="when so many of them have walked among you?"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(5),2,1)
   promoLineA$="Allah has told me much about Solomon, David,"
   promoLineB$="Moses, Noah, and our shared ancestor Abraham."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(4),1,5)
   promoLineA$="Unlike you, they all humbled themselves before"
   promoLineB$="the one true God and were rightly guided!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(6),promoActor(2),1,1)
   promoLineA$="What do YOU know of Abraham? Only Hebrews can"
   promoLineB$="lay claim to that divine heritage - not filthy Arabs!"
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(6),2,4)
   promoLineA$="Before Isaac was born of Sarah to father your"
   promoLineB$="race, Ishmael was born of Hagar to father mine."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(3),2,5)
   promoLineA$="Allah's wisdom dictated that the divine tree would"
   promoLineB$="have TWO branches that grew in different locations."
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(2),promoActor(4),3,1)
   promoLineA$="It is by this conceit that each one might support"
   promoLineB$="the other as faith blossomed throughout the world."
  EndIf
  If promoTim>3600 And promoTim<3900
   Speak(promoActor(2),promoActor(5),3,4) : g=GetGender(charJesus)
   promoLineA$="It is for this reason that the forgotten seed of Abraham"
   promoLineB$="stands before you and seeks to be reunited with "+Lower$(His$(g))+" brothers!"
  EndIf
  If promoTim>3925 And promoTim<4225
   Speak(promoActor(4),promoActor(2),3,3)
   promoLineA$="No one has ever come among us uttering such words!"
   promoLineB$="Whoever you are, you're worth listening to!"
  EndIf
  If promoTim>4250 And promoTim<4550
   Speak(promoActor(5),promoActor(2),3,4)
   promoLineA$="I don't know whether you're a prophet or not,"
   promoLineB$="but you are a man of faith and you're welcome here!"
  EndIf
  If promoTim>4550 And promoTim<9975
   For v=1 To no_plays
    If charRole(pChar(v))=0 And pChar(v)<>charUbbay Then ChangeRole(pChar(v),2)
   Next
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 25. IMPRESSED BY JEWS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=25
  promoReference$="Surah 4:162"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="The Jews of Medina are a devoted people!"
   promoLineB$="I've never felt more at home in my life."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,3)
   promoLineA$="They observe regular prayers, watch what they eat,"
   promoLineB$="and study the scriptures. We could learn much from them."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Let us return to Mecca and advise all Muslims to"
   promoLineB$="make their home here! It is much more fertile ground."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="This is the true definition of a 'Holy Land' - a"
   promoLineB$="land MADE holy by the people that dwell in it!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,2)
   promoLineA$="People are a kind of energy. Let's focus all our"
   promoLineB$="energy in one place and fulfil its true potential!"
  EndIf
  If promoTim>1625 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 26. INVITING MUSLIMS TO MEDINA ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=26
  promoReference$="Surah 49:13"
  If promoTim<325
   Speak(promoActor(2),promoActor(6),1,4)
   promoLineA$="Muslims of Mecca, you don't need to suffer at the"
   promoLineB$="the hands of these Godless people any longer!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(5),2,5)
   promoLineA$="Allah has prepared an oasis for you north of here. Uproot"
   promoLineB$="yourselves and plant your faith in more fertile ground!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),promoActor(2),1,1)
   promoLineA$="What are you up to now? You can't tell these people"
   promoLineB$="to leave Mecca! They're the future of our culture."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(3),promoActor(2),1,4)
   promoLineA$="You're a disgrace to your forefathers! Would you have"
   promoLineB$="us pollute our bloodline by fraternizing with foreigners?"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(3),1,5)
   promoLineA$="It is you who pollutes your blood by leaving it"
   promoLineB$="to clot in one place! Energy is meant to circulate."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(4),1,4)
   promoLineA$="We're all made of the same substance. The blood"
   promoLineB$="of all men can be traced back to the same source."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(3),promoActor(4),1,5) : g=GetGender(charJesus)
   promoLineA$="Don't listen to "+Him$(g)+"! Anyone who turns their"
   promoLineB$="back on Mecca will never be welcome here again!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(4),promoActor(3),1,2)
   promoLineA$="And why should we listen to anybody who makes such"
   promoLineB$="an ultimatum? "+charName$(charJesus)+" is offering us a better life!"
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(4),3,4)
   promoLineA$="All who seek to be free from the shackles of"
   promoLineB$="this regime should follow me to Medina now!"
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(6),2,5)
   promoLineA$="Let us recreate the Exodus of Moses and march out of"
   promoLineB$="our materialistic past and into our liberated future!"
  EndIf
  If promoTim>3250 And promoTim<9975
   For v=1 To no_plays
    If charRole(pChar(v))=0 And DeathViable(pChar(v)) Then ChangeRole(pChar(v),2)
   Next
   gamStory=gamStory+1 : promoTim=9975
   promoUsed(115)=0
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 27. FIGHTING TO HOUSE PROPHET ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=27
  promoReference$="Surah 16:41"
  If promoTim<325
   Speak(promoActor(2),promoActor(3),3,5)
   promoLineA$="Here we are! Once we pass through these gates"
   promoLineB$="we will finally be free to worship as we please."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(4),promoActor(2),3,4)
   promoLineA$=charName$(charJesus)+", I would be honoured if you would lodge with"
   promoLineB$="me in Medina? I have the finest house in the whole city!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(5),promoActor(2),1,4)
   promoLineA$="No, "+charName$(charJesus)+", you must stay with MY family!"
   promoLineB$="We are the most hospitable of all the people."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(6),promoActor(2),1,5)
   promoLineA$="Don't listen to them! A prophet of God must stay"
   promoLineB$="with ME! I am the most devoted Muslim here."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(6),1,2)
   promoLineA$="Enough! Stop bickering! I can see my presence is"
   promoLineB$="already distracting you from the praises of Allah?"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(3),1,2)
   promoLineA$="Perhaps I shouldn't stay with any of you at all."
   promoLineB$="Even I cannot be permitted to lead you astray."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(4),promoActor(2),3,4) 
   promoLineA$="We're sorry, "+charName$(charJesus)+"! We just need guidance."
   promoLineB$="Please don't hold our devotion against us."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(4),2,1)
   promoLineA$="Very well, but remember you're here to worship"
   promoLineB$="Allah - not me. I'm just a human being like anybody else."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(5),3,4)
   promoLineA$="I make my home wherever Allah deems fit to place me,"
   promoLineB$="and with whomever he chooses to accompany me."
  EndIf
  If promoTim>2925 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 28. CALL TO PRAYER ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=28
  promoReference$="Surah 2:144, Hadith 1:397"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="To celebrate our newfound freedom to worship,"
   promoLineB$="the praises of Allah should eminate from this city!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,3)
   promoLineA$="This blossoming brotherhood of ours needs a"
   promoLineB$="unique sound to match our unique style of dress."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),promoActor(2),3,4)
   promoLineA$="The Jews used to summon people with the sound of"
   promoLineB$="a horn? Or what about the bell that Christians use?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(3),1,2)
   promoLineA$="That would cause confusion. All instruments lack"
   promoLineB$="personality. Even a human voice would be better!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="That's it! We'll be called to prayer by the sound of"
   promoLineB$="Allah's finest creation! What could be more appropriate?"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(3),3,4)
   promoLineA$="At each key moment throughout the day, a humble"
   promoLineB$="voice will call out and remind us to humble ourselves."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(4),promoActor(2),3,5) 
   promoLineA$="Let us pray in the same direction too as a sign"
   promoLineB$="of solidarity! Allah could not resist such devotion."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(4),3,3)
   promoLineA$="Good idea! Imagine the positive energy that would"
   promoLineB$="generate! We should all focus on the same goal."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(5),promoActor(2),3,4)
   promoLineA$="Well that's easy - we should pray towards Jerusalem!"
   promoLineB$="Perhaps it will help us recapture our former glory."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(1),promoActor(5),1,5)
   promoLineA$="No, we should look to the FUTURE - not the past!"
   promoLineB$="Let us pray towards Mecca that it might be purified."
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(2),promoActor(5),3,1)
   promoLineA$=charName$(charStar)+" is right. The ruins of Jerusalem"
   promoLineB$="represent the avarice of the past."
  EndIf
  If promoTim>3600 And promoTim<3900
   Speak(promoActor(2),promoActor(6),3,4)
   promoLineA$="Abraham built the Ka'ba with his bare hands long before"
   promoLineB$="Solomon built the temple. We can't neglect it now."
  EndIf
  If promoTim>3925 And promoTim<4225
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Whenever we hear the call, let us pray towards Mecca"
   promoLineB$="and invoke the power of Allah to restore faith!"
  EndIf
  If promoTim>4225 And promoTim<9975
   ProduceSound(0,sAdhan(1),0,1)
   For v=1 To no_plays
    pSitAgenda(v)=Rnd(300,1000)
   Next
   gamStory=gamStory+1 : promoTim=9975
   promoUsed(157)=0
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 29. MANIFESTING WATER ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=29
  promoReference$="Surah 7:160, Hadith 1:170"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,4) 
   promoLineA$="Hey, I thought you said the waters of Allah would"
   promoLineB$="'gush once more'? Even Medina is as dry as a bone!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),1,2) 
   pReachAgenda(promoActor(2))=10
   promoLineA$="Ye of little faith, "+charName$(charStar)+"!"
   promoLineB$="Here's the precious water you thirst for."
  EndIf
  If promoTim>350
   If wWaterLevel#<-15 Then wWaterLevel#=-15
   If wWaterLevel#<5.0 Then wWaterLevel#=wWaterLevel#+0.1
   randy=Rnd(0,10)
   If randy=0 Then ProduceSound(0,sSplash(Rnd(1,2)),11025,Rnd(0.1,0.3))
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,4) 
   promoLineA$="It was under your feet the whole time, waiting"
   promoLineB$="for the perfect opportunity to reappear."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),3,1) 
   promoLineA$="And reappear it has! I've never seen anyone wield"
   promoLineB$="such power over the elements. How do you do it?"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,1) 
   promoLineA$="Perhaps Allah will bless you with this power"
   promoLineB$="one day, but you are not ready for it yet."
  EndIf 
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,4) 
   promoLineA$="This water has not materialized for your entertainment"
   promoLineB$="so much as your spiritual development. Join me in it..."
  EndIf
  If promoTim>1950 And promoTim<9975
   gamStory=gamStory+1 : promoTim=9975
   promoUsed(159)=0
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 30. LEADERSHIP CHALLENGE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=30
  promoReference$="Surah 9:117"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,2) 
   promoLineA$="You've got some nerve, "+charName$(charJesus)+"! I was all"
   promoLineB$="set to lead Medina before you showed up."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),1,2) 
   promoLineA$="Now the people are so blinded by your tricks that"
   promoLineB$="they've forgotten what good leadership looks like."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),2,4) 
   promoLineA$="You're looking at this the wrong way, "+charName$(charUbbay)+"!"
   promoLineB$="We came here to CONTRIBUTE - not dominate."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),3,5) 
   promoLineA$="We Muslims are indebted to those who helped us"
   promoLineB$="at this crucial moment. We are at your service."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(3),3,4) 
   promoLineA$="We would be happy to sign a pledge of allegiance"
   promoLineB$="so that we can work together towards a shared goal?"
  EndIf 
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(3),3,1) 
   promoLineA$="YOUR enemies would become OUR enemies and vice"
   promoLineB$="versa. Trust me, Allah is a force you want on your side!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(3),promoActor(2),3,3) 
   promoLineA$="All those devoted Muslims at my disposal? That"
   promoLineB$="is indeed a pledge I would be willing to sign!"
  EndIf
  If promoTim>2275 And promoTim<9975
   ChangeRole(charUbbay,2)
   ChangeRelationship(charUbbay,charJesus,1)
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 31. NECESSITY OF WAR ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=31
  promoReference$="Surah 2:217"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,5) 
   promoLineA$="In accordance with our alliance, I demand that the"
   promoLineB$="Muslims join our struggle against the Meccans!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),2,2) 
   promoLineA$="You said 'our' enemies are 'your' enemies"
   promoLineB$="and now we need you to make good on that claim."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),1,4) 
   promoLineA$="But most of us are FROM Mecca! We can't wage"
   promoLineB$="war against our own people in good conscience."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),1,1) 
   promoLineA$="I thought you would call on our support to"
   promoLineB$="DEFEND Medina - not to pounce on others!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(3),promoActor(2),1,4) 
   promoLineA$="This IS an act of defence! How long do you imagine"
   promoLineB$="the Quraysh will leave us to live up here in peace?"
  EndIf 
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(3),promoActor(2),1,1) 
   promoLineA$="They're consolidating their power and time is"
   promoLineB$="running out for us to catch them off-guard."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(3),promoActor(2),1,2) 
   promoLineA$="They're not 'your people' anymore. You saw to that"
   promoLineB$="when you marched out of Mecca and into Medina!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(1),promoActor(2),2,4) : g=GetGender(charUbbay)
   promoLineA$=He$(g)+"'s right, "+charName$(charJesus)+". Allah is giving us this"
   promoLineB$="opportunity to seize Mecca back from the pagans!"
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),1,4)
   promoLineA$="But senseless killing is what we fled FROM"
   promoLineB$="- not what we should be reverting back TO!"
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(1),1,1)
   promoLineA$="You saw for yourself how everyone and everything"
   promoLineB$="is interconnected? Violence is ignorant of that."
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$="What I saw was that death is a part of life."
   promoLineB$="If nothing is as it seems then neither is death!"
  EndIf
  If promoTim>3600 And promoTim<3900
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="You're right. Sometimes a struggle is part of the"
   promoLineB$="story - as surely as a foot goes to war with the ground!"
  EndIf
  If promoTim>3925 And promoTim<4225
   Speak(promoActor(2),promoActor(3),1,5)
   promoLineA$="War is never ideal, but oppression is even worse!"
   promoLineB$="It's time to dig out the poisonous weeds in Mecca!"
  EndIf
  If promoTim>4250 And promoTim<4550
   Speak(promoActor(3),promoActor(2),1,5)
   promoLineA$="Then it's settled! We go to war with the Meccans!"
   promoLineB$="Prepare your men to march on Badr in 2 days..."
  EndIf
  If promoTim>4550 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 32. PREPARING FOR WAR ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=32
  promoReference$="Surah 9:40"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,1) 
   promoLineA$=charName$(charStar)+", if we must go to war then there's"
   promoLineB$="a special power we need to arm ourselves with."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,4) 
   promoLineA$="No mere mortal can defeat an enemy as hardened as them."
   promoLineB$="We must call on the power of Allah to strengthen us!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,5) 
   promoLineA$="If you meditate at the highest level you can endow"
   promoLineB$="your attacks with power and become indestructible."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,1) 
   promoLineA$="Only worldly people are hurt in battle. If you become"
   promoLineB$="'selfless' then there is no 'self' to get hurt!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,4) 
   promoLineA$="An ignorant opponent hurts himself whenever he tries"
   promoLineB$="to hurt you. It's like wearing spiritual armour!"
  EndIf 
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),1,5) 
   promoLineA$="Master this power and then join us on the battlefield"
   promoLineB$="at Badr. It's time to teach our enemies a lesson!"
   If pAnim(promoActor(2))=191 Then ChangeAnim(promoActor(2),192) : pSitAgenda(promoActor(2))=0
  EndIf
  If promoTim>1950 And promoTim<9975
   powerLearned(18)=1
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 33. BATTLE CONFRONTATION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=33
  promoReference$="Surah 8:7-13"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,4) 
   promoLineA$="Well look who's come crawling back to Mecca!"
   promoLineB$="Did you miss the luxuries of our prosperous city?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),1,5) 
   promoLineA$="We don't come to you weak and needy."
   promoLineB$="We come to you strengthened by Allah!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),1,5) 
   promoLineA$="We have been commanded to strike at the root of"
   promoLineB$="corruption and reclaim Mecca for those of faith!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(3),promoActor(2),1,1) 
   promoLineA$="Haha, I see you're as deluded as ever, "+charName$(charJesus)+"!"
   promoLineB$="But I'm afraid you must pay with your life this time..."
  EndIf
  If promoTim>1300 And promoTim<9975
   For v=1 To no_plays
    If charRole(pChar(v))=2 Then charHealth(pChar(v))=1000 : charMind(pChar(v))=1000 : charSoul(pChar(v))=1000
   Next
   gamStory=gamStory+1 : promoTim=9975
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 34. BATTLE ENDING ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=34
  promoReference$="Surah 8:61"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),3,4) 
   promoLineA$="You've proved your point, "+charName$(charJesus)+"! I beg"
   promoLineB$="you to spare me death at your mighty hands?"
   If pAnim(promoActor(3))=<20 Then ChangeAnim(promoActor(3),190) : pSitAgenda(promoActor(3))=50
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(3),1,2) : g=GetGender(charPilate)
   promoLineA$="Never! You wouldn't do the same for us!"
   promoLineB$="Let's kill "+Him$(g)+" once and for all and take Mecca."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,3) 
   promoLineA$="No, "+charName$(charStar)+"! The violence stops when the resistance"
   promoLineB$="stops! Otherwise we are no better than animals."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),2,4) 
   promoLineA$="Allah takes no pleasure in warfare. If it must take"
   promoLineB$="place then it should stay within civilized boundaries."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(3),3,3) 
   promoLineA$="We cannot take any pleasure in the death of our enemies."
   promoLineB$="Nor do we have the right to abuse those who are captive."
  EndIf 
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,5) 
   promoLineA$="The battle that just took place was the LESSER jihad."
   promoLineB$="Now begins the GREATER jihad of the battle within!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),3,1) 
   promoLineA$="We must proceed with honour and dignity. Only then"
   promoLineB$="can we claim to be superior to our faithless enemies."
  EndIf
  If promoTim>2275 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 35. PRISONERS OF WAR ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=35
  promoReference$="Surah 8:70"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,2) 
   promoLineA$="The prisoners have been fed and watered as you instructed."
   promoLineB$="What other luxuries would you have us treat them to?"
   For count=1 To 6
    If gamPrison(count)>0 Then gamPrison(count)=Rnd(100,500)
   Next
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),3,5)
   promoLineA$="Freedom! If any prisoner can teach a Muslim to read,"
   promoLineB$="he will be freed and permitted to live amongst us."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(4),3,4) 
   promoLineA$="The same goes for anyone else who has a skill to offer."
   promoLineB$="The creator enjoys construction more than destruction!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),1,4) 
   promoLineA$="But "+charName$(charJesus)+", I must protest! These filthy scoundrels"
   promoLineB$="will say whatever you want to hear in order to be freed!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,4) 
   promoLineA$="Or perchance they will see the error of their ways when"
   promoLineB$="their 'enemies' treat them better than their own masters?"
  EndIf 
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,1) 
   promoLineA$="Allah has delivered them into our hands to expose them to"
   promoLineB$="Islam. We must give them every opportunity to embrace it..."
  EndIf
  If promoTim>1950 And promoTim<9975
   For v=1 To no_plays
    If charRole(pChar(v))=1 And pChar(v)<>charPilate Then ChangeRole(pChar(v),2)
   Next
   gamStory=gamStory+1 : promoTim=9975
   promoUsed(160)=0
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 36. NATURE OF TIME ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=36
  promoReference$="Surah 18:9-22"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,4) 
   promoLineA$=charName$(charJesus)+", what is going on with the sky?!"
   promoLineB$="Is the planet being hurtled into the sun?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Relax, "+charName$(charStar)+"! Allah keeps all the components of"
   promoLineB$="the universe moving harmoniously to achieve his will."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,5) 
   promoLineA$="This is just a temporary phenomenon that invites"
   promoLineB$="us to contemplate our place in that divine plan."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,1) 
   promoLineA$="Many civilizations have reached a point where"
   promoLineB$="they think they understand everything perfectly."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,4) 
   promoLineA$="But Allah is revealing that they don't even know what"
   promoLineB$="TIME it is! God alone knows the truth of a matter."
  EndIf 
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,2) 
   promoLineA$="That's why you shouldn't be so quick to second-"
   promoLineB$="guess the actions of Allah or his messengers."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),2,3)
   promoLineA$="This will become increasingly important"
   promoLineB$="as people begin to question my leadership..."
  EndIf
  If promoTim>2275 And promoTim<9975
   gamStory=gamStory+1 : promoTim=9975
   powerLearned(9)=1 : promoUsed(161)=0
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 37. BOLSTERED QURAYSH ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=37
  promoReference$="Surah 3:173"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,4) 
   promoLineA$=charName$(charJesus)+", your weak leadership has brought"
   promoLineB$="disaster on us! We're the laughing stock of Arabia!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),1,5)
   promoLineA$="News of your mercy has reached Mecca and now they"
   promoLineB$="march on us with more confidence than ever before!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(3),promoActor(2),1,1) 
   promoLineA$="They've recruited a vast army this time to finish"
   promoLineB$="the job. We don't stand a chance of defeating them."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),2,5) 
   promoLineA$="All things are possible for Allah! It is"
   promoLineB$="they who don't stand a chance against US."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(3),3,4) 
   promoLineA$="Where is this supposedly 'huge' army anyway?"
   promoLineB$="Shouldn't they be marching on us right now?"
  EndIf 
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(3),promoActor(2),1,4) 
   promoLineA$="I hear that they've by-passed the southern gate"
   promoLineB$="and intend to invade us from the north at Uhud!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),1,5)
   promoLineA$="Then let us assemble the biggest army we can"
   promoLineB$="and see them off! Together we are unstoppable!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(3),promoActor(2),1,2)
   promoLineA$="That's the problem - I'm not entirely sure the Muslims"
   promoLineB$="are 'together' anymore! They grow weary of your leadership..."
  EndIf
  If promoTim>2600 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 38. BATTLE OF UHUD ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=38
  promoReference$="Surah 3:152-155"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,4) 
   promoLineA$="Oh dear, "+charName$(charJesus)+", it seems your devoted Muslim"
   promoLineB$="brothers have left you to face the lions alone?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),1,1)
   promoLineA$="I don't know why I brought this huge army with me"
   promoLineB$="when I could just stroll over there and kill you myself!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),1,4) 
   promoLineA$="Where are the others, "+charName$(charJesus)+"? Even the power"
   promoLineB$="of Allah couldn't fend off an army this size!"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,4) 
   promoLineA$="They've deserted me, "+charName$(charStar)+"! Half of them wouldn't"
   promoLineB$="follow my orders and the other half were too scared."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),1,1) 
   promoLineA$="The only power we ever had was as a community."
   promoLineB$="A chain is only as strong as its weakest link."
  EndIf 
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(3),promoActor(2),1,1) 
   promoLineA$="Haha, and now it's time to snap that rusty old"
   promoLineB$="chain once and for all! Your rebellion is over."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="At least one of us should survive, "+charName$(charStar)+"!"
   promoLineB$="Leave me to absorb the brunt of their evil..."
  EndIf
  If promoTim>2275 And promoTim<9975
   charHealth(charJesus)=1000 : charHealth(charStar)=1000
   gamStory=gamStory+1 : promoTim=9975
   promoUsed(163)=0
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 39. DEATH OF MUHAMMAD? ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=39
  promoReference$="Surah 3:166-167"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,4) 
   promoLineA$="Hey, "+charName$(charStar)+", what happened at the battle of Uhud?"
   promoLineB$="There seemed to be some confusion about our orders!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,1)
   promoLineA$="There was some 'confusion' alright! We stood there"
   promoLineB$="alone against a marauding army of Meccan soldiers!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(3),1,4)
   promoLineA$="Even Allah's Apostle could not fend them off."
   promoLineB$=His$(g)+" lifeless body lies defeated on the battlefield."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(4),1,5) 
   promoLineA$=He$(g)+"'s as alone now as "+Lower$(He$(g))+" was when you deserted "+Him$(g)+"!"
   promoLineB$="Your treachery and cowardice has killed the Prophet."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(5),promoActor(1),1,4) 
   promoLineA$=charName$(charJesus)+" is DEAD?! How can that be? We"
   promoLineB$="thought Allah would secure victory for "+Him$(g)+"?"
  EndIf 
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(1),promoActor(5),1,5) 
   promoLineA$="His dying words were that a chain is only as strong as"
   promoLineB$="its weakest link. YOU were the only power "+Lower$(He$(g))+" ever had!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(1),promoActor(6),1,2)
   promoLineA$="I ought to go back and tend to "+Lower$(His$(g))+" dead body."
   promoLineB$="I wouldn't even trust you cowards to do that!"
  EndIf
  If promoTim>2275 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 40. CLOSE CALL ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=40
  promoReference$="Surah 3:168-169"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,4) 
   promoLineA$=charName$(charJesus)+", you're alright?! I was just telling"
   promoLineB$="everybody that I saw you get killed in the battle?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="Haha, it's very difficult to kill a prophet of God!"
   promoLineB$="He doesn't part with his body until the time is right."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),2,1)
   promoLineA$="I took a beating, but I called on the power"
   promoLineB$="of Allah to heal my wounds. You can do it too."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,5) 
   promoLineA$="If you meditate at the highest level, you'll discover"
   promoLineB$="that even the most horrendous injuries can be healed!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,4) 
   promoLineA$="Once you know what life is made of, you know how to"
   promoLineB$="alter if for the better. It just takes a lot of effort."
  EndIf 
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,1) 
   promoLineA$="Don't keep this power to yourself though. The most"
   promoLineB$="honourable thing you can do is try to heal others..."
  EndIf
  If promoTim>1950 And promoTim<9975
   gamStory=gamStory+1 : promoTim=9975
   powerLearned(19)=1
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 41. NEAR DEATH EXPERIENCE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=41
  promoReference$="Surah 3:145"
  If promoTim<325
   Speak(promoActor(2),promoActor(1),3,-1) 
   pReachAgenda(promoActor(2))=25
   If promoTim>175 Then camFoc=promoActor(1)
   promoLineA$=charName$(charStar)+", can you hear me? Come away from"
   promoLineB$="the light! Will yourself back into this body."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="I'm back to normal! What happened there? I saw"
   promoLineB$="a white light and felt detached from my body!"
   If promoEffect=0
    ProduceSound(p(promoActor(1)),sMiracle,22050,1)
    ProduceSound(p(promoActor(1)),sChoke,GetVoice(promoActor(1)),0.5)
    pDizzyTim(promoActor(1))=250 : pPensiveTim(promoActor(1))=1000
    charHealth(charStar)=1000 : charMind(charStar)=1000
    If charSoul(charStar)<0 Then charSoul(charStar)=1000
    promoEffect=1
   EndIf
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="You almost died, "+charName$(charStar)+"! Your soul found no"
   promoLineB$="purpose in your body and yearned to move on."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$="It wasn't so bad! I felt close to God! I felt as"
   promoLineB$="though something great was about to happen?"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="Something great WAS about to happen! You were about"
   promoLineB$="to dispense with the illusion of this world forever."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,1)
   promoLineA$="But something greater still remains for you here."
   promoLineB$="You have to stay and help me fulfil MY purpose!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="If you ever feel your soul slipping away from you,"
   promoLineB$="Allah has the power to return it to your body."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="We all have one controlling us. It's even possible to"
   promoLineB$="manipulate the souls of others if they're weak enough!"
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(1),2,1)
   promoLineA$="You must pray often and stay strong in spirit"
   promoLineB$="to avoid being led astray by evil influences..."
  EndIf
  If promoTim>2925 And promoTim<9975
   gamStory=gamStory+1 : promoTim=9975
   powerLearned(14)=1
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 42. THE FLOOD ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=42
  promoReference$="Surah 11:39-43"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(2),promoActor(1),1,4) 
   promoLineA$="The land is flooded! We're all going to die!"
   promoLineB$="What could we have possibly done to deserve this?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(2),1,1)
   promoLineA$="You know what you've done! You abandoned the"
   promoLineB$="messenger of God and left "+Him$(g)+" to die on a battlefield."
  EndIf 
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(3),1,5)
   promoLineA$="Now God has 'abandoned' us and leaves us to drown in the"
   promoLineB$="consequences of our actions! We brought this on ourselves..."
  EndIf
  If promoTim>975 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 43. CALMING THE SEAS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=43
  promoReference$="Surah 11:39-43"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,4) 
   promoLineA$=charName$(charJesus)+", isn't there a power that can send this"
   promoLineB$="water away? We've come too far to be killed off now!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),0,1,1) 
   pReachAgenda(promoActor(2))=10
   promoLineA$="By the mercy of Allah, I command this water to recede!"
   promoLineB$="The people no longer thirst for the wisdom within it."
  EndIf
  If promoTim>350
   If wWaterLevel#>0 Then wWaterLevel#=wWaterLevel#-0.25
   randy=Rnd(0,10)
   If randy=0 And wWaterLevel#>0 Then ProduceSound(0,sSplash(Rnd(1,2)),11025,Rnd(0.1,0.3))
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(1),promoActor(2),3,3) 
   promoLineA$="Thank you! But what kind of God would send such"
   promoLineB$="a calamity? What 'wisdom' was there in that?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),2,4) 
   promoLineA$="Allah did not 'send' the flood as a 'punishment'!"
   promoLineB$="Rather, it was inevitable because of their thoughts."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,1) 
   promoLineA$="The people drown in materialism and wretchedness."
   promoLineB$="The world simply contorted itself to reflect that."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,5) 
   promoLineA$="If you don't like the story the world is telling"
   promoLineB$="you, YOU must tell IT a different story!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,4) 
   promoLineA$="Besides, who's to say it wasn't a BLESSING?"
   promoLineB$="Are not most of these lands parched of water?"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,1) 
   promoLineA$="The flood brought happiness to some and misery to others."
   promoLineB$="Nothing has any meaning except the meaning you GIVE it!"
  EndIf
  If promoTim>2600 And promoTim<9975
   gamStory=gamStory+1 : promoTim=9975
   powerLearned(10)=1
  EndIf
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 44. TAKING MULTIPLE WIVES ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=44
  promoReference$="Surah 4:3"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),3,4) 
   promoLineA$=charName$(charJesus)+", I find myself without a husband to"
   promoLineB$="take care of me. Would you take me under your wing?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(1),promoActor(3),1,2) : g=GetGender(charJesus)
   promoLineA$="Don't be so ridiculous! "+charName$(charJesus)+" is on a spiritual"
   promoLineB$="path now. "+He$(g)+" hasn't got time to support a family!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,1) 
   promoLineA$="Don't be so quick to rule it out, "+charName$(charStar)+"!"
   promoLineB$="The people are living through difficult circumstances."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),3,4) 
   promoLineA$="Of course I will accept you into my family and"
   promoLineB$="bless you with whatever sustenance I can provide."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(4),3,5) 
   promoLineA$="Our community has been ravaged by war and other calamities!"
   promoLineB$="Many women have lost husbands and children have lost fathers."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(5),3,4) 
   promoLineA$="Whoever can alleviate this suffering by taking a"
   promoLineB$="widow or an orphan under their wing should do so."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(6),2,5) 
   promoLineA$="Take as many as you see fit - but only if you can"
   promoLineB$="treat them all fairly as though they were your own!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(3),1,1) 
   promoLineA$="Do not be motivated by the evils of lust or egotism!"
   promoLineB$="Compassion alone is the quality that Allah recognizes..."
  EndIf
  If promoTim>2600 And promoTim<9975
   ChangeRelationship(charWoman,charJesus,1)
   charSpouse(charWoman)=charJesus : charSpouse(charJesus)=charWoman
   ChangeRelationship(charJesus,charChild,1)
   charFather(charChild)=charJesus : charOffspring(charJesus)=charChild
   gamStory=gamStory+1 : promoTim=9975
   promoUsed(167)=0
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 45. KEPT OUT OF MECCA ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=45
  promoReference$="Surah 3:96"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,4) 
   promoLineA$=charName$(charJesus)+"? You're still alive? We killed you!"
   promoLineB$="I saw your twitching corpse with my own eyes!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),1,5)
   promoLineA$="Only Allah has the power to take life away!"
   promoLineB$="It is he that has the power to give it back too."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),1,1) 
   promoLineA$="The vibrant lives of his people descend on you"
   promoLineB$="once more to nourish the Ka'ba with their devotion."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(3),promoActor(2),1,2) 
   promoLineA$="I told you traitors that you would NEVER"
   promoLineB$="be welcome back here if you left! Go away!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(3),1,4) 
   promoLineA$="We don't come to live amongst your sinful people!"
   promoLineB$="We are only on a pilgrimage to visit the Ka'ba."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(3),1,5) 
   promoLineA$="It was built by men of faith and it deserves to be"
   promoLineB$="attended by men of faith! You have no right to it."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),1,3) 
   promoLineA$="I wonder what your beloved tourists would think if"
   promoLineB$="they heard you were keeping pilgrims away from it?"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(3),promoActor(2),1,1) 
   promoLineA$="Alright, stop making a scene! You can come in to"
   promoLineB$="talk about it, but the rest have to stay outside..."
  EndIf
  If promoTim>2600 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 46. BIASED TREATY ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=46
  promoReference$="Surah 3:54"
  If promoTim<325
   Speak(promoActor(2),promoActor(3),2,4) 
   promoLineA$=charName$(charPilate)+", you shouldn't look upon the Muslims"
   promoLineB$="as enemies anymore! You've proved your point."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),2,4)
   promoLineA$="After the beating you gave us at Uhud, we realized"
   promoLineB$="we are NOT worldly people with worldly goals."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),3,4) 
   promoLineA$="We're a SPIRITUAL community first and foremost."
   promoLineB$="All we want is the opportunity to worship in peace?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(3),promoActor(2),1,2) 
   promoLineA$="If only that were true, "+charName$(charJesus)+"! But this"
   promoLineB$="'spirituality' of yours is very divisive."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(3),promoActor(2),1,2) 
   promoLineA$="The words that fall from your lips do more damage"
   promoLineB$="to the mind than the sword does to the body!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(3),3,4) 
   promoLineA$="If that's your only concern then I'd be happy to"
   promoLineB$="promise not to convert another Muslim from Mecca?"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),3,1) 
   promoLineA$="I'll agree to anything you want so long as you"
   promoLineB$="stop persecuting the Muslims that already exist?"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(3),promoActor(2),2,3) 
   promoLineA$="An end to Muslim expansion? How can I refuse that!"
   promoLineB$="I'd be happy to draw a line under past grievances."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(3),promoActor(2),1,1) 
   promoLineA$="But if you break the terms of our agreement,"
   promoLineB$="we'll come down harder on you than ever before!"
  EndIf
  If promoTim>2925 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 47. UNHAPPY MUSLIMS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=47
  promoReference$="Surah 4:170"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),3,4) 
   promoLineA$=charName$(charJesus)+", what did you talk about in Mecca? Have"
   promoLineB$="they agreed to let us complete our pilgrimage?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),3,5)
   promoLineA$="The good news is that peace has been declared"
   promoLineB$="and we will no longer be persecuted for our faith!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(4),2,4) 
   promoLineA$="The bad news is that the treaty is weighed in favour"
   promoLineB$="of the Quraysh. I had to agree we wouldn't expand."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(5),promoActor(2),1,2) 
   promoLineA$="What's the point in returning to Mecca if"
   promoLineB$="we can't convert the people to our faith?!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(6),promoActor(2),1,2) 
   promoLineA$="If we wanted to tolerate their sinfulness, we"
   promoLineB$="never would have left Mecca in the first place!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(4),promoActor(2),1,2) 
   promoLineA$="It's ALL bad news! Why would we want to be at"
   promoLineB$="peace with them? We should keep fighting them!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(4),1,1) 
   promoLineA$="My decision is final! It is inspired by Allah."
   promoLineB$="There is a wisdom in it that will reveal itself."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(3),1,4) 
   promoLineA$="Have you still not learnt to trust my judgment?"
   promoLineB$="Remember what happened the last time you doubted me?"
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(5),promoActor(2),3,4) 
   promoLineA$="Forgive us - we are not worthy of your leadership!"
   promoLineB$="Whatever you choose to do, we will support you..."
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(1),2,1) 
   promoLineA$="The important thing is that we have access to Mecca."
   promoLineB$="We must go there to sew the seeds of change..."
  EndIf
  If promoTim>3250 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 48. SECRET CONVERTS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=48
  promoReference$="Surah 49:7"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),3,4) 
   promoLineA$="Ah, are you a 'Muslim'? I've heard of you people!"
   promoLineB$="They say your faces glow with peace and serenity?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),2,4)
   promoLineA$="You may say that. I couldn't possibly comment!"
   promoLineB$="I promised not to trouble others with my faith."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(4),promoActor(2),3,4) 
   promoLineA$="They say everything in your life unfolds perfectly!"
   promoLineB$="Can you teach me how to appease the Gods like that?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(4),2,4) 
   promoLineA$="Not as long as you think there is more than one of"
   promoLineB$="them! The one true God holds the key to a good life."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(5),promoActor(2),2,2) 
   promoLineA$="I heard you have access to all kinds of powers!"
   promoLineB$="Why do you insist on keeping such magic a secret?"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(5),2,4) 
   promoLineA$="These are all conversations that I cannot have."
   promoLineB$="My loyalties lie with those that embraced me."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),3,1) 
   promoLineA$="But one day I will stand at the gate and appeal"
   promoLineB$="to you again. On that day, open the door to me..."
   If pAnim(promoActor(2))=191 Then ChangeAnim(promoActor(2),192) : pSitAgenda(promoActor(2))=0
  EndIf
  If promoTim>2275 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 49. CONSOLIDATING POWER ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=49
  promoReference$="Surah 47:2-3"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),3,4) 
   promoLineA$=charName$(charJesus)+", how did you get on in Mecca?"
   promoLineB$="Did the Quraysh allow you to worship?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),3,4)
   promoLineA$="Everything went according to plan! The people"
   promoLineB$="were fascinated to see true religion at work."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(4),3,5) 
   promoLineA$="I didn't even have to break the terms of the treaty"
   promoLineB$="to exert an influence! Allah is awakening them."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(5),3,4) 
   promoLineA$="They're Muslims in all but name! Mecca is a city"
   promoLineB$="of faith protected by a thin shell of resistance."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(6),2,5) 
   promoLineA$="That shell is getting thinner by the day and it"
   promoLineB$="will soon be time to shatter it once and for all!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,4) 
   promoLineA$="All the while we have grown stronger in faith"
   promoLineB$="and have used the respite to prepare ourselves."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(3),1,5) 
   promoLineA$="Allah has drawn back his bow and aimed it at Mecca!"
   promoLineB$="Tomorrow we hit the target and make history..."
  EndIf
  If promoTim>2275 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 50. MARCHING ON MECCA ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=50
  promoReference$="Surah 48:1-3"
  If promoTim<325
   Speak(promoActor(2),promoActor(3),1,1) 
   promoLineA$="Allah has prepared Mecca for us, "+charName$(charPilate)+"!"
   promoLineB$="Step aside or you'll never get to see it again."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(3),promoActor(2),1,2)
   promoLineA$="What on earth are you talking about, "+charName$(charJesus)+"?"
   promoLineB$="We both agreed not to wage war over it anymore!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),1,5) 
   promoLineA$="Mecca has fallen without a single shot"
   promoLineB$="being fired! Such are the ways of Allah."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),2,4) 
   promoLineA$="Wars are not fought with bodies but with minds!"
   promoLineB$="You no longer speak for the people of Mecca."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(3),promoActor(2),1,4) 
   promoLineA$="Have you completely lost your mind?! I still"
   promoLineB$="command an army big enough to wipe you out!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(3),promoActor(2),1,5) : g=GetGender(charJesus)
   promoLineA$="Guards, seize this wretched lunatic and tear"
   promoLineB$=Him$(g)+" limb from limb before my very eyes!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(4),promoActor(3),1,4)
   promoLineA$="Who are we to visit death on the messenger of God?"
   promoLineB$="Perhaps it is YOU that should taste death this day!"
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(5),promoActor(3),1,5)
   promoLineA$="As a leader, you have been weighed in the balance"
   promoLineB$="and found wanting! It's time to usher in a new era."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(3),promoActor(5),1,4) : g=GetGender(charJesus)
   promoLineA$="Not you as well?! Is there anybody this creature"
   promoLineB$="HASN'T infected with "+Lower$(His$(g))+" poisonous rhetoric?!"
  EndIf 
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(3),1,1)
   promoLineA$="Don't worry, you won't have to hear it much longer."
   promoLineB$="Allah beckons you to the hell he has prepared for you!"
  EndIf
  If promoTim>3250 And promoTim<9975
   For v=1 To no_plays
    If charRole(pChar(v))=1 And pChar(v)<>charPilate Then ChangeRole(pChar(v),2)
   Next
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 51. DEATH OF ABU JAHL ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=51
  promoReference$="Surah 2:256"
  g=GetGender(charPilate)
  If promoTim<325
   Speak(promoActor(2),promoActor(3),2,5) 
   promoLineA$=charName$(charPilate)+"'s hands no longer strangle Mecca"
   promoLineB$="and it is free to breathe again at last!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(4),3,4)
   promoLineA$="Allah dealt to "+Him$(g)+" the death that "+Lower$(He$(g))+" visited on"
   promoLineB$="so many others, but let the killing end there."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(5),3,5) 
   promoLineA$="There should be no compulsion in religion. As we enter"
   promoLineB$="Mecca, may all men embrace Islam of their own volition."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(6),3,4) 
   promoLineA$="Sincerity is more important than quantity! However"
   promoLineB$="many Muslims there are, they must be TRUE Muslims."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,1) 
   promoLineA$="The door has been opened for us to show the way."
   promoLineB$="Let us purify the Ka'ba for the worship of Allah!"
  EndIf
  If promoTim>1625 And promoTim<9975
   For count=1 To no_areas
    areaWarrant(count)=0
   Next
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 52. PURIFYING KABA ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=52
  promoReference$="Surah 17:81"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),2,4) 
   promoLineA$=charName$(charJesus)+", what are you doing inside the Ka'ba?"
   promoLineB$="No civilian has ever been in there before!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,5)
   promoLineA$="The keys to Mecca are OURS now, "+charName$(charStar)+"!"
   promoLineB$="We are free to go anywhere and do anything."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),1,4) 
   promoLineA$="I had to come inside this sacred place to make it sacred"
   promoLineB$="once again! The Quraysh soiled it with their pagan idols."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,1) 
   promoLineA$="When Abraham built this place, he intended it to be"
   promoLineB$="a symbol of purity. It doesn't need these ornaments!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),1,5) 
   promoLineA$="No one and no thing is comparable to Allah!"
   promoLineB$="The insides of the Ka'ba should reflect that."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),2,4) 
   promoLineA$="The truth has come and falsehood has melted away!"
   promoLineB$="Help me get rid of this materialistic clutter..."
  EndIf
  If promoTim>1950 And promoTim<9975
   gamStory=gamStory+1 : promoTim=9975
   promoUsed(168)=0 : promoUsed(169)=0
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 53. CIRCLING KABA ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=53
  promoReference$="Surah 2:199"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,4) 
   promoLineA$="What shall we do now that the Ka'ba has been"
   promoLineB$="purified and Mecca is no longer shackled?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,5)
   promoLineA$="This is just the beginning, "+charName$(charStar)+"! Now that"
   promoLineB$="Mecca is pure, its heart can start to beat again."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(3),3,5) 
   promoLineA$="The Ka'ba is the heart of human civilization and"
   promoLineB$="we are the blood that is now free to circulate it."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(4),3,5) 
   promoLineA$="Gone is the dark, diseased blood of the Quraysh! The"
   promoLineB$="pure blood of faith now runs through Mecca's veins."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(5),3,4) 
   promoLineA$="Now that our movements are no longer controlled,"
   promoLineB$="we should celebrate by circling the Ka'ba."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(6),3,5) 
   promoLineA$="We are the energy that brings Allah's creation to"
   promoLineB$="life, so let us all proceed in the same direction!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(1),3,4) 
   promoLineA$=charName$(charStar)+", you may want to make use of a special power"
   promoLineB$="that allows you to complete this pilgrimage quickly."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(1),3,1) 
   promoLineA$="You have followed my every step and Allah seeks"
   promoLineB$="to reward you by increasing the speed of yours!"
  EndIf
  If promoTim>2600 And promoTim<9975
   gamStory=gamStory+1 : promoTim=9975
   promoUsed(170)=0 : powerLearned(6)=1
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 54. DEATH OF SATAN ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=54
  promoReference$="Surah 22:52"
  g=GetGender(charSatan)
  If promoTim<325
   Speak(promoActor(2),promoActor(3),2,5)
   promoLineA$="Rejoice because Satan is dead! Allah revealed"
   promoLineB$=Him$(g)+" to you and you expelled "+Him$(g)+" from your lives."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(4),1,4)
   promoLineA$="It was "+Lower$(He$(g))+" who whispered deceit into your ears and"
   promoLineB$="encouraged you to rebel against Allah as "+Lower$(He$(g))+" had done."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(5),1,1) 
   promoLineA$="But now "+Lower$(His$(g))+" rotten corpse lies dead and "+Lower$(He$(g))+" has been"
   promoLineB$="revealed to have no power at all - like all false idols."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(3),1,2) 
   promoLineA$="But beware because this was merely "+Lower$(His$(g))+" mortal form!"
   promoLineB$=He$(g)+" will become even more powerful in spirit."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,5) 
   promoLineA$="Observe regular prayers so that your soul remains"
   promoLineB$="clean and "+Lower$(He$(g))+" never has a chance to inhabit it."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(3),1,2) 
   promoLineA$="And be sure to include the stoning of this pillar in"
   promoLineB$="your pilgrimages so that this day is never forgotten."
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(4),2,4) 
   promoLineA$="When you throw stones at it, imagine all evil thoughts"
   promoLineB$="leaving your person and returning to the one that sent them..."
  EndIf
  If promoTim>2275 And promoTim<9975 Then gamStory=gamStory+1 : promoTim=9975
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 55. SITTING ON KABA ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=55
  promoReference$="Surah 22:73"
  If promoTim<325
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$=charName$(charJesus)+", what are you doing on top of the"
   promoLineB$="Ka'ba?! How did you get all the way up there?!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,-1)
   promoLineA$="Why do you marvel? Flying is nothing more than a fly"
   promoLineB$="can do! We have achieved much greater things than this."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="Have I not shown you the design behind all things?"
   promoLineB$="Anything is possible for Allah and those he blesses."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="You are still tied to the ground by your mortal"
   promoLineB$="preconceptions. Let them go and reach for the sky!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="A bee should not be able to fly in theory, but it"
   promoLineB$="cares little for our feeble understanding of its ways!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,-1) 
   promoLineA$="It lives in accordance with Allah and does whatever it"
   promoLineB$="feels. So too should you respond to a higher faculty..."
  EndIf
  If promoTim>1950 And promoTim<9975
   gamStory=gamStory+1 : promoTim=9975
   powerLearned(5)=1 : powerLearned(7)=1
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 56. FAREWELL ADDRESS ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=56
  promoReference$="Surah 62:2-3, Hadith 1623"
  If promoTim<325
   Speak(promoActor(2),promoActor(3),2,4)
   promoLineA$="O my people, lend me an attentive ear and hear"
   promoLineB$="what might very well be my last words to you."
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(4),2,4)
   promoLineA$="Now that my work here is at an end, my soul"
   promoLineB$="desires to leave and renders my body weak."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(5),3,4)
   promoLineA$="But I take solace in leaving Mecca strong,"
   promoLineB$="and I pray that you will keep it that way."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(6),3,4)
   promoLineA$="May the love you have for this city manifest"
   promoLineB$="itself in the love you show to each other."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="Do not forgo your principles by coming to blows"
   promoLineB$="over some petty concern! That is beneath you now."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(6),2,5)
   promoLineA$="Remember that Allah keeps a record of all your"
   promoLineB$="actions and will confront you with them one day."
  EndIf 
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(2),promoActor(5),3,4)
   promoLineA$="Make sure that moment is a happy one by living"
   promoLineB$="in accordance with the principles I taught you."
  EndIf
  If promoTim>2300 And promoTim<2600
   Speak(promoActor(2),promoActor(4),3,5)
   promoLineA$="Transcend the illusion of the physical world and use"
   promoLineB$="spiritual insight to see the true nature of things."
  EndIf
  If promoTim>2625 And promoTim<2925
   Speak(promoActor(2),promoActor(3),2,4)
   promoLineA$="Do not persecute those of another race or gender."
   promoLineB$="In Allah's sight, all of creation is inter-connected!"
  EndIf
  If promoTim>2950 And promoTim<3250
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="There is only ONE God and life works best when"
   promoLineB$="it unfolds in accordance with that divine will."
  EndIf
  If promoTim>3275 And promoTim<3575
   Speak(promoActor(2),promoActor(5),3,4)
   promoLineA$="Many taught this before me and many will teach it"
   promoLineB$="after me - but the fundamental truth remains the same."
  EndIf
  If promoTim>3600 And promoTim<3900
   Speak(promoActor(2),promoActor(4),2,4)
   promoLineA$="Search for this truth whenever disagreements arise."
   promoLineB$="Do not dishonour me by lacking the grace of Allah."
  EndIf
  If promoTim>3925 And promoTim<4225
   Speak(promoActor(2),promoActor(5),3,4)
   promoLineA$="Remember the divine insights that Allah imparted"
   promoLineB$="through me and pass them on to the next generation."
  EndIf
  If promoTim>4250 And promoTim<4550
   Speak(promoActor(2),promoActor(6),3,4)
   promoLineA$="May they ponder the wisdom of these words and"
   promoLineB$="understand even better than those present today!"
  EndIf
  If promoTim>4575 And promoTim<4875
   Speak(promoActor(2),0,3,3)
   promoLineA$="I have done all that you inspired me to do, my Lord."
   promoLineB$="I leave you to reap the harvest of what you planted..."
   If pAnim(promoActor(2))<20 Then ChangeAnim(promoActor(2),190)
   pSitAgenda(promoActor(2))=200 : pBlinkTim(promoActor(2))=100
  EndIf
  If promoTim>4875 And promoTim<9975
   gamStory=gamStory+1 : promoTim=9975
   ProduceSound(0,sAdhan(1),0,1)
   For v=1 To no_plays
    If pChar(v)<>charJesus Then pSitAgenda(v)=Rnd(250,1000)
   Next
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 57. LOYALTY TO MEDINA ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=57
  promoReference$="Surah 90:2"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,4)
   promoLineA$="Hey, "+charName$(charJesus)+", where are you going?"
   promoLineB$="Mecca is your home. You can't leave now!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(3),2,1)
   promoLineA$="No, Mecca WAS my home! It was where my body"
   promoLineB$="was born, but my movement was born elsewhere."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(4),3,4)
   promoLineA$="My loyalties lie with the people of Medina."
   promoLineB$="It is they who embraced Islam more than any other."
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(5),3,5)
   promoLineA$="It is only through their support that any of this"
   promoLineB$="was possible. They are the bricks that built an empire!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(2),promoActor(6),2,1)
   promoLineA$="I will return to die in that oasis of faith,"
   promoLineB$="with the praises of Allah ringing in my ears..."
  EndIf
  If promoTim>1625 And promoTim<9975
   gamStory=gamStory+1 : promoTim=9975
   promoUsed(171)=0
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 58. DEATH OF MUHAMMAD ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=58
  promoReference$="Surah 3:144"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(3),promoActor(2),1,4)
   promoLineA$="What's wrong with "+charName$(charJesus)+"? Why won't "+Lower$(He$(g))
   promoLineB$="get up? "+He$(g)+"'s been lying like that for hours!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(4),promoActor(2),1,3)
   promoLineA$=He$(g)+" can't be dead! What kind of God would let"
   promoLineB$="his own messenger die?! It must be a test."
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(5),promoActor(2),1,5)
   promoLineA$="Perhaps we should call on the power of Allah"
   promoLineB$="to heal "+Him$(g)+" and bring "+Him$(g)+" back to life?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(1),promoActor(5),1,4)
   promoLineA$="Have you learnt so little from "+Lower$(His$(g))+" life"
   promoLineB$="that you fail to make sense of "+Lower$(His$(g))+" death?!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(3),1,1)
   promoLineA$=He$(g)+"'s been warning us about this moment for days"
   promoLineB$="now. Allah has called his messenger back to him!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(4),2,5)
   promoLineA$="For those who worship "+charName$(charJesus)+", "+charName$(charJesus)+" is dead."
   promoLineB$="For those who worship Allah, Allah is living and never dies!"
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(1),promoActor(6),2,5)
   promoLineA$=charName$(charJesus)+" was like a finger pointing to the moon."
   promoLineB$="To focus on a mere finger is to miss the point!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(1),promoActor(3),3,4)
   promoLineA$="We should let "+Lower$(His$(g))+" example steer our gaze towards"
   promoLineB$="the one true God who makes all things possible..."
  EndIf
  If promoTim>2275 And promoTim<9975
   For v=1 To no_plays
    If pChar(v)<>charStar Then ChangeRelationship(pChar(v),charStar,1)
   Next
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 59. LEADERSHIP CHALLENGE ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=59
  promoReference$="Surah 49:9-10, Hadith 1:100"
  If promoTim<325
   Speak(promoActor(3),promoActor(2),2,4)
   promoLineA$="We've finally accepted that "+charName$(charJesus)+" has gone,"
   promoLineB$="but who could possibly lead our people instead?"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),3,5) : g=GetGender(charStar) : g2=GetGender(charJesus)
   promoLineA$="Why not "+charName$(charStar)+"? "+He$(g)+" was the Prophet's closest"
   promoLineB$="companion and saw everything "+Lower$(He$(g2))+" said and did!"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(5),promoActor(1),1,1) : g=GetGender(charJesus)
   promoLineA$=charName$(charStar)+" is just some stranger who followed "+Him$(g)+" around!"
   promoLineB$="Our next leader should at least be related to "+charName$(charJesus)+"?"
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(6),promoActor(5),1,5) : g=GetGender(charJesus)
   promoLineA$="In that case, I should be the new leader because"
   promoLineB$=charName$(charJesus)+" considered me to be part of "+Lower$(His$(g))+" family!"
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(4),promoActor(6),1,2)
   promoLineA$="No, we have to select a leader based on merit!"
   promoLineB$="Otherwise it'll be the blind leading the blind."
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(5),promoActor(4),1,1)
   promoLineA$="Being a blood relative IS merit! "+charName$(charJesus)+"'s"
   promoLineB$="power came from "+Lower$(His$(g))+" connection to Abraham!"
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(3),promoActor(5),1,2)
   promoLineA$="No, the whole point of Islam is that blood ties"
   promoLineB$="are secondary to living in accordance with Allah!"
  EndIf
  If promoTim>2300 And promoTim<2925
   camFoc=promoActor(1) : pFoc(promoActor(1))=0
   pPromoStance(promoActor(1))=3 : pBlinkTim(promoActor(1))=10 
   chWordTargetVol#=0.5
  EndIf
  If promoTim>2300 And promoTim<2600
   promoLineA$="Leave them to it, "+charName$(charStar)+"! Flee from their"
   promoLineB$="egotistical squabbling and uphold true faith."
  EndIf
  If promoTim>2625 And promoTim<2925
   promoLineA$="Return to where you first encountered "+charName$(charJesus)+" and"
   promoLineB$="you will be in no doubt as to what the future holds..."
  EndIf
  If promoTim>2925 And promoTim<9975
   For count=1 To 4
    ChangeRelationship(pChar(promoActor(6)),pChar(promoActor(count)),-1)
    charAngerTim(pChar(promoActor(6)),pChar(promoActor(count)))=100
    ChangeRelationship(pChar(promoActor(5)),pChar(promoActor(count)),-1)
    charAngerTim(pChar(promoActor(5)),pChar(promoActor(count)))=100
   Next
   gamStory=gamStory+1 : promoTim=9975
  EndIf
  promoPublic=1
 EndIf
 ;~~~~~~~~~~~~~~~~~~~~~~~~ 60. THE NEXT GENERATION ~~~~~~~~~~~~~~~~~~~~~
 If gamPromo=60
  promoReference$="Surah 18:109"
  g=GetGender(charJesus)
  If promoTim<325
   Speak(promoActor(1),promoActor(2),1,1)
   promoLineA$="Hey, what are you doing inside that cave?"
   promoLineB$="This is a sacred place - not a playground!"
  EndIf
  If promoTim>350 And promoTim<650
   Speak(promoActor(2),promoActor(1),2,4)
   promoLineA$="I know - that's why I'm here! I heard that"
   promoLineB$="God spoke to someone on this mountain?"
  EndIf
  If promoTim>675 And promoTim<975
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="They say "+Lower$(He$(g))+" attained enlightenment and never"
   promoLineB$="saw life in quite the same way again?"
   ;If promoTim>700 And (pAnim(promoActor(2))=21 Or pAnim(promoActor(2))=23) Then ChangeAnim(promoActor(2),22) : pSitAgenda(promoActor(2))=0
  EndIf
  If promoTim>1000 And promoTim<1300
   Speak(promoActor(2),promoActor(1),1,5)
   promoLineA$="I want to follow in "+Lower$(His$(g))+" footsteps! I'm tired of"
   promoLineB$="living amongst the sinfulness of ordinary people."
  EndIf
  If promoTim>1325 And promoTim<1625
   Speak(promoActor(1),promoActor(2),3,4)
   promoLineA$="Haha, sit down my little one - and when you"
   promoLineB$="rise your life will never be the same again..."
   If promoTim>1350 And pAnim(promoActor(1))<20 Then ChangeAnim(promoActor(1),190) : pSitAgenda(promoActor(1))=125
  EndIf
  If promoTim>1650 And promoTim<1950
   Speak(promoActor(2),promoActor(1),3,4)
   promoLineA$="You walked with the Prophet? You must share your memories"
   promoLineB$="of him! Is it true "+Lower$(He$(g))+" could command the mountains to move?"
   If promoTim>1675 And pAnim(promoActor(2))<20 Then ChangeAnim(promoActor(2),190) : pSitAgenda(promoActor(2))=125
  EndIf
  If promoTim>1975 And promoTim<2275
   Speak(promoActor(1),promoActor(2),3,-1)
   promoLineA$="If all the seas were ink, there still wouldn't be enough"
   promoLineB$="to document all that "+Lower$(He$(g))+" did! Allah alone knows the truth..."
  EndIf
  If promoTim>2275 And promoTim<9975
   slotPreview(slot)=CreateImage(GraphicsWidth(),GraphicsHeight())
   GrabImage slotPreview(slot),GraphicsWidth()/2,GraphicsHeight()/2
   ChangeRelationship(charProtege,charStar,1)
   ChangeRole(charProtege,2)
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
   If pSitAgenda(promoActor(cyc))>125 Then pSitAgenda(promoActor(cyc))=125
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
    If FindActor(newbie)>0 Or newbie=charPlayer(charStar) Or newbie=charPlayer(charJesus) Then satisfied=0
    If charHealth(pChar(newbie))=0 Or charCrucified(pChar(newbie))>0 Then satisfied=0
    If gamPromo=48 And charRole(pChar(newbie))=2 Then satisfied=0
    If gamPromo=>50 And gamPromo=<51 And charRole(pChar(newbie))<>1 Then satisfied=0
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
 ;interrupt prayer
 If pSitAgenda(cyc)>250 Then pSitAgenda(cyc)=100 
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