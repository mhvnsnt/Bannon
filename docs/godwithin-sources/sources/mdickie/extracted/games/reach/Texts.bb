;//////////////////////////////////////////////////////////////////////////////
;-------------------------------- REACH: TEXTS --------------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////
;------------------- KEY NAMES ------------------------
;//////////////////////////////////////////////////////
Dim Key$(255)
For count=0 To 255
 Key$(count)="?" 
Next
Key$(2)="1" : Key$(3)="2" : Key$(4)="3" : Key$(5)="4" : Key$(6)="5"
Key$(7)="6" : Key$(8)="7" : Key$(9)="8" : Key$(10)="9" : Key$(11)="0"
Key$(12)="-" : Key$(13)="+" : Key$(14)="Backspace" : Key$(15)="Tab"
Key$(16)="Q" : Key$(17)="W" : Key$(18)="E" : Key$(19)="R" : Key$(20)="T" : Key$(21)="Y"
Key$(22)="U" : Key$(23)="I" : Key$(24)="O" : Key$(25)="P" : Key$(26)="[" : Key$(27)="]"
Key$(29)="Left Ctrl" : Key$(30)="A" : Key$(31)="S" : Key$(32)="D" : Key$(33)="F" : Key$(34)="G"
Key$(35)="H" : Key$(36)="J" : Key$(37)="K" : Key$(38)="L" : Key$(39)=";" : Key$(40)="'" : Key$(41)="#"
Key$(42)="Left Shift" : Key$(43)="\" : Key$(44)="Z" : Key$(45)="X" : Key$(46)="C" : Key$(47)="V"
Key$(48)="B" : Key$(49)="N" : Key$(50)="M" : Key$(51)="," : Key$(52)="." : Key$(53)="/"
Key$(54)="Right Shift" : Key$(56)="Left Alt" : Key$(157)="Right Ctrl" : Key$(184)="Right Alt"
Key$(57)="Space" : Key$(200)="Cursor Up" : Key$(208)="Cursor Down" 
Key$(203)="Cursor Left" : Key$(205)="Cursor Right"

;//////////////////////////////////////////////////////
;-------------------- STATUS --------------------------
;//////////////////////////////////////////////////////
;numbers
Dim textNumber$(20)
For count=1 To 20
 textNumber$(count)=count+"th" 
Next
textNumber$(1)="1st"
textNumber$(2)="2nd"
textNumber$(3)="3rd"
;weeks
Dim textWeek$(4)
textWeek$(1)="1st week"
textWeek$(2)="2nd week"
textWeek$(3)="3rd week"
textWeek$(4)="4th week"
;months
Dim textMonth$(12)
textMonth$(1)="January"
textMonth$(2)="February"
textMonth$(3)="March"
textMonth$(4)="April"
textMonth$(5)="May"
textMonth$(6)="June"
textMonth$(7)="July"
textMonth$(8)="August"
textMonth$(9)="September"
textMonth$(10)="October"
textMonth$(11)="November"
textMonth$(12)="December"
;contract clauses
Dim textClause$(4,2)
textClause$(1,0)="No say"
textClause$(1,1)="Right to refuse"
textClause$(1,2)="100% control!"
textClause$(2,0)="Losses go unpaid"
textClause$(2,1)="Losses pay 50% less"
textClause$(2,2)="Unconditional pay!"
textClause$(3,0)="No compensation"
textClause$(3,1)="Basic compensation"
textClause$(3,2)="Full compensation!"
;division
Dim textClass$(5)
textClass$(1)="Lightweight"
textClass$(2)="Middleweight"
textClass$(3)="Heavyweight"
textClass$(4)="Manager"
textClass$(5)="Legend"
;injuries
Dim textInjury$(5)
textInjury$(0)=""
textInjury$(1)="hand"
textInjury$(2)="hand"
textInjury$(3)="rib"
textInjury$(4)="leg"
textInjury$(5)="head"
;punches
Dim textPunch$(10)
textPunch$(1)="Upper Left Jab"
textPunch$(2)="Upper Right Jab"
textPunch$(3)="Upper Left Hook"
textPunch$(4)="Upper Right Hook"
textPunch$(5)="Lower Left Jab"
textPunch$(6)="Lower Right Jab"
textPunch$(7)="Lower Left Hook"
textPunch$(8)="Lower Right Hook"
textPunch$(9)="Left Special"
textPunch$(10)="Right Special"
;gender issues
Global g
Dim He$(1)
He$(0)="He"
He$(1)="She"
Dim Him$(1)
Him$(0)="him"
Him$(1)="her"
Dim His$(1)
His$(0)="His"
His$(1)="Her"
Dim Guy$(1)
Guy$(0)="guy"
Guy$(1)="gal"

;//////////////////////////////////////////////////////
;------------------- OPTIONS --------------------------
;//////////////////////////////////////////////////////
;on/off
Dim textOnOff$(1)
textOnOff$(0)="Off"
textOnOff$(1)="On"
;difficulty
Dim textLevel$(6)
textLevel$(0)="Extremely Easy"
textLevel$(1)="Very Easy"
textLevel$(2)="Easy"
textLevel$(3)="Average"
textLevel$(4)="Hard"
textLevel$(5)="Very Hard"
textLevel$(6)="Extremely Hard"
;training difficulty
Dim textTrainLevel$(3)
textTrainLevel$(0)="Automated"
textTrainLevel$(1)="Easy"
textTrainLevel$(2)="Average"
textTrainLevel$(3)="Hard"
;match length
Dim textLength$(3)
textLength$(1)="Short"
textLength$(2)="Average"
textLength$(3)="Long"
;referee
Dim textReferee$(2)
textReferee$(0)="Automated"
textReferee$(1)="Real"
;managers
Dim textManagers$(2)
textManagers$(0)="Absent"
textManagers$(1)="Present"
;resolution
Dim textResX$(5),textResY$(5)
textResX$(0)="320" : textResY$(0)="240"
textResX$(1)="640" : textResY$(1)="480"
textResX$(2)="800" : textResY$(2)="600"
textResX$(3)="1024" : textResY$(3)="768"
textResX$(4)="1280" : textResY$(4)="1024"
textResX$(5)="1280" : textResY$(5)="800"
;arena detail
Dim textDetail$(3)
textDetail$(0)="Minimum"
textDetail$(1)="Reduced"
textDetail$(2)="Maximum"
;shadows
Dim textShadows$(3)
textShadows$(0)="None"
textShadows$(1)="Basic"
textShadows$(2)="Animated"
;particle effects
Dim textFX$(3)
textFX$(0)="None"
textFX$(1)="Minimum"
textFX$(2)="Maximum"
;gore
Dim textGore$(3)
textGore$(0)="None"
textGore$(1)="Minimum"
textGore$(2)="Maximum"

;//////////////////////////////////////////////////////
;------------------- MATCHES --------------------------
;//////////////////////////////////////////////////////
;presets
Dim textMatch$(no_matches)
textMatch$(1)="Backstage Brawl"
textMatch$(2)="Bare-Knuckle Fight"
textMatch$(3)="Street Fight"
textMatch$(4)="First Down Match"
textMatch$(5)="Traditional Match"
textMatch$(6)="Fight To The Death"
;criteria
Dim textMatchCriteria$(2)
textMatchCriteria$(0)="First Down"
textMatchCriteria$(1)="Knock-Out's Only"
textMatchCriteria$(2)="Knock-Out's & TKO's"
;location
Dim textMatchLocation$(2)
textMatchLocation$(0)="Ring"
textMatchLocation$(1)="Locker Room"
textMatchLocation$(2)="Backstage Lounge"
;cup selections
Dim textCupSelect$(5)
textCupSelect$(0)="Hand Picked"
textCupSelect$(1)="Random Lightweights"
textCupSelect$(2)="Random Middleweights"
textCupSelect$(3)="Random Heavyweights"
textCupSelect$(4)="100% Random"
;cup control methods
Dim textCupControl$(5)
textCupControl$(0)="All Simulated"
textCupControl$(1)="One Scattered Player"
textCupControl$(2)="Two Scattered Players"
textCupControl$(3)="Always One Player"
textCupControl$(4)="Always Two Players"

;//////////////////////////////////////////////////////
;-------------------- ARENAS --------------------------
;//////////////////////////////////////////////////////
;arenas
Dim textArena$(30)
textArena$(1)="Small White Hall"
textArena$(2)="Small Grey Hall"
textArena$(3)="Small Dingy Hall"
textArena$(4)="Small Classy Hall"
textArena$(5)="Small Wooden Hall"
textArena$(6)="Small Brick Hall"
textArena$(7)="Small Yellow Hall"
textArena$(8)="Small Dark Hall"
textArena$(9)="Small Concrete Hall"
textArena$(10)="Small Metal Hall"
textArena$(11)="Large White Hall"
textArena$(12)="Large Grey Hall"
textArena$(13)="Large Dingy Hall"
textArena$(14)="Large Classy Hall"
textArena$(15)="Large Wooden Hall"
textArena$(16)="Large Brick Hall"
textArena$(17)="Large Yellow Hall"
textArena$(18)="Large Dark Hall"
textArena$(19)="Large Concrete Hall"
textArena$(20)="Large Metal Hall"
textArena$(21)="Starry Stadium"
textArena$(22)="Classic Stadium"
textArena$(23)="Regular Stadium"
textArena$(24)="Vegas Stadium"
textArena$(25)="Outdoor Stadium"
textArena$(26)="Beach Stadium"
;atmospherics
Dim textAtmos$(10)
textAtmos$(0)="None"
textAtmos$(1)="Black"
textAtmos$(2)="White"
textAtmos$(3)="Cream"
textAtmos$(4)="Daylight"
textAtmos$(5)="Purple"
textAtmos$(6)="Red"
textAtmos$(7)="Green"
textAtmos$(8)="Blue"
textAtmos$(9)="Random"
;ropes
Dim textRopes$(no_ropes)
textRopes$(0)="Straw"
textRopes$(1)="White"
textRopes$(2)="Black"
textRopes$(3)="Red"
textRopes$(4)="Blue"
textRopes$(5)="Green"
textRopes$(6)="Yellow"
textRopes$(7)="Orange"
textRopes$(8)="Turquoise"
textRopes$(9)="Black & White"
textRopes$(10)="American"
textRopes$(11)="MDickie"
textRopes$(12)="Latino"
textRopes$(13)="Irish"
textRopes$(14)="British"
textRopes$(15)="Scottish"
textRopes$(16)="Canadian"
;pads
Dim textPads$(4)
textPads$(1)="Large (Black)"
textPads$(2)="Large (White)"
textPads$(3)="Individual (Black)"
textPads$(4)="Individual (White)"
;canvases
Dim textCanvas$(no_canvases)
textCanvas$(1)="Plain White"
textCanvas$(2)="Plain Grey"
textCanvas$(3)="Plain Black"
textCanvas$(4)="Plain Blue"
textCanvas$(5)="Plain Green"
textCanvas$(6)="Plain Cream"
textCanvas$(7)="Plain Red"
textCanvas$(8)="Decorated Blue"
textCanvas$(9)="Decorated Grey"
textCanvas$(10)="Decorated Cream"
textCanvas$(11)="Decorated Red"
textCanvas$(12)="Popscene (White)"
textCanvas$(13)="Sure Shot (Camouflage)"
textCanvas$(14)="Wrecked (Blue)"
textCanvas$(15)="Popcorn (White)"
textCanvas$(16)="Wrestling MPire (Black)"
textCanvas$(17)="Grass Roots (Green)"
textCanvas$(18)="World War Alpha (Purple)"
textCanvas$(19)="Hard Time (Black)"
textCanvas$(20)="BEC (Black)"
textCanvas$(21)="MDickie (Black)"
;apron
Dim textApron$(30)
textApron$(1)="Plain White"
textApron$(2)="Plain Black"
textApron$(3)="Plain Blue"
textApron$(4)="Plain Red"
textApron$(5)="Plain Green"
textApron$(6)="Weight Class (White)"
textApron$(7)="Weight Class (Black)"
textApron$(8)="Weight Class (Blue)"
textApron$(9)="Weight Class (Red)"
textApron$(10)="Weight Class (Green)"
textApron$(11)="Pay-Per-View (White)"
textApron$(12)="Pay-Per-View (Black)"
textApron$(13)="Pay-Per-View (Blue)"
textApron$(14)="Pay-Per-View (Red)"
textApron$(15)="Pay-Per-View (Green)"
textApron$(16)="Tournament (White)"
textApron$(17)="Tournament (Black)"
textApron$(18)="Tournament (Blue)"
textApron$(19)="Tournament (Red)"
textApron$(20)="Tournament (Green)"
;mats
Dim textMatting$(5)
textMatting$(0)="None"
textMatting$(1)="Blue"
textMatting$(2)="Black"
textMatting$(3)="Brown"

;//////////////////////////////////////////////////////
;-------------------- EDITOR --------------------------
;//////////////////////////////////////////////////////
;eyes
Dim textEyes$(3)
textEyes$(1)="Angry"
textEyes$(2)="Neutral"
textEyes$(3)="Docile"
;build
Dim textBuild$(10)
textBuild$(1)="Slim"
textBuild$(2)="Normal"
textBuild$(3)="Muscular"
textBuild$(4)="Chubby"
textBuild$(5)="Fat"
textBuild$(6)="Obese"
;bagginess
Dim textBaggy$(3)
textBaggy$(0)="Tight"
textBaggy$(1)="Baggy Top"
textBaggy$(2)="Baggy Pants"
textBaggy$(3)="All Baggy"
;hats
Dim textHat$(no_hatstyles)
textHat$(0)="None"
textHat$(1)="Headband"
textHat$(2)="Bandana"
textHat$(3)="Straight Cap"
textHat$(4)="Tipped Cap"
textHat$(5)="Raised Cap"
textHat$(6)="Reversed Cap"
textHat$(7)="Straight Hat"
textHat$(8)="Tipped Hat"
textHat$(9)="Raised Hat"
;specs
Dim textSpecs$(no_specs)
textSpecs$(0)="None"
textSpecs$(1)="Gold Spectacles"
textSpecs$(2)="Silver Spectacles"
textSpecs$(3)="Black Spectacles"
textSpecs$(4)="Amber Lenses"
textSpecs$(5)="Yellow Lenses"
textSpecs$(6)="Black Shades"
textSpecs$(7)="Gold Shades"
textSpecs$(8)="Eye Patch"
;hair styles
Dim textHair$(no_hairstyles)
textHair$(0)="Bald"
textHair$(1)="Bald Shave"
textHair$(2)="Receding Shave"
textHair$(3)="Light Shave"
textHair$(4)="Dark Shave"
textHair$(5)="Balding"
textHair$(6)="Lengthy Balding"
textHair$(7)="Receding"
textHair$(8)="Short"
textHair$(9)="Raised"
textHair$(10)="Quiff"
textHair$(11)="Side Parting"
textHair$(12)="Centre Parting"
textHair$(13)="Fringe"
textHair$(14)="Thick"
textHair$(15)="Lengthy"
textHair$(16)="Small Afro"
textHair$(17)="Big Afro"
textHair$(18)="Wedge"
textHair$(19)="Spikey"
textHair$(20)="Mohican"
textHair$(21)="Corn Rows"
textHair$(22)="Balding w/ Ponytail"
textHair$(23)="Receding w/ Ponytail"
textHair$(24)="Short w/ Ponytail"
textHair$(25)="Raised w/ Ponytail"
textHair$(26)="Quiff w/ Ponytail"
textHair$(27)="Side Parting w/ Ponytail"
textHair$(28)="Centre Parting w/ Ponytail"
textHair$(29)="Fringe w/ Ponytail"
textHair$(30)="Thick w/ Ponytail"
textHair$(31)="Small Afro w/ Ponytail"
textHair$(32)="Mohican w/ Ponytail"
textHair$(33)="Corn Rows w/ Ponytail"
textHair$(34)="Balding w/ Length"
textHair$(35)="Receding w/ Length"
textHair$(36)="Short w/ Length"
textHair$(37)="Raised w/ Length"
textHair$(38)="Quiff w/ Length"
textHair$(39)="Side Parting w/ Length"
textHair$(40)="Centre Parting w/ Length"
textHair$(41)="Fringe w/ Length"
textHair$(42)="Thick w/ Length"
textHair$(43)="Lengthy w/ Length"
textHair$(44)="Small Afro w/ Length"
textHair$(45)="Mohican w/ Length"
textHair$(46)="Corn Rows w/ Length"
;hair references
Dim hairFile$(20)
hairFile$(1)="H_Short"
hairFile$(2)="H_Part"
hairFile$(3)="H_Mop"
hairFile$(4)="H_Recede"
hairFile$(5)="H_Bald"
hairFile$(6)="H_Pony"
hairFile$(7)="H_Long"
hairFile$(8)="H_Spikey"
hairFile$(9)="H_Afro"
hairFile$(10)="H_Rows"
hairFile$(11)="H_Full"
hairFile$(12)="H_Oaf"
hairFile$(13)="H_Raised"
hairFile$(14)="H_Quiff"
hairFile$(15)="H_Buzz"
hairFile$(16)="H_Thick"
hairFile$(17)="H_Curly"
hairFile$(18)="H_Punk"
hairFile$(19)="H_Side"
;belt styles
Dim textBeltStyle$(2)
textBeltStyle$(1)="Over The Shoulder"
textBeltStyle$(2)="Around The Waist"
;lighting
Dim textLight$(no_lightshows)
textLight$(0)="Darkness"
textLight$(1)="None"
textLight$(2)="Smooth Murkiness"
textLight$(3)="Fast Murkiness"
textLight$(4)="Smooth Disco"
textLight$(5)="Fast Disco"
textLight$(6)="Red Shades"
textLight$(7)="Green Shades"
textLight$(8)="Blue Shades"
textLight$(9)="Pink Shades"
textLight$(10)="Yellow Shades"
textLight$(11)="Dark Light"

;//////////////////////////////////////////////////////
;------------------------ NAMES -----------------------
;//////////////////////////////////////////////////////
;nicknames
Dim textNickName$(100)
textNickName$(0)="Lemonhead"
textNickName$(1)="Sugar Tits"
textNickName$(2)="Hat Trick"
textNickName$(3)="Deep Throat"
textNickName$(4)="Big Hit"
textNickName$(5)="Super Lucha"
textNickName$(6)="Machoman"
textNickName$(7)="Heavyweight"
textNickName$(8)="Thug Angel"
textNickName$(9)="God's Son"
textNickName$(10)="Escobar"
textNickName$(11)="Young Boy"
textNickName$(12)="Wide Boy"
textNickName$(13)="Mr Tickle"
textNickName$(14)="Handyman"
textNickName$(15)="Lyracist"
textNickName$(16)="Maitreya"
textNickName$(17)="Piston Pecker"
textNickName$(18)="Kampas Krismas"
textNickName$(19)="Baby Bull"
textNickName$(20)="Fast Eddie"
textNickName$(21)="Slick Rick"
textNickName$(22)="Toadfish"
textNickName$(23)="Octogon"
textNickName$(24)="Riverside"
textNickName$(25)="Wussy Lee"
textNickName$(26)="Scotbird"
textNickName$(27)="Thunder Lips"
textNickName$(28)="Agony Aunt"
textNickName$(29)="Downtown"
textNickName$(30)="Boomtown"
textNickName$(31)="Voodoo Child"
textNickName$(32)="Little Voice"
textNickName$(33)="Brother Bear"
textNickName$(34)="Maverick"
textNickName$(35)="Sure Shank"
textNickName$(36)="Needles"
textNickName$(37)="Iceman"
textNickName$(38)="Crazy Jew"
textNickName$(39)="Scally"
textNickName$(40)="Wise Len"
textNickName$(41)="Sunshine"
textNickName$(42)="Terminator"
textNickName$(43)="Safe Hands"
textNickName$(44)="Fairytale"
textNickName$(45)="Original G"
textNickName$(46)="Deep Impact"
textNickName$(47)="Road Pig"
textNickName$(48)="X-Factor"
textNickName$(49)="Spacker"
textNickName$(50)="Fabulous M"
textNickName$(51)="Menace"
textNickName$(52)="Nasty Nas"
textNickName$(53)="King Carter"
textNickName$(54)="Sure Shot"
textNickName$(55)="Major Merc"
textNickName$(56)="Messiah"
textNickName$(57)="King Sin"
textNickName$(58)="Farrenheit"
textNickName$(59)="Roughcock"
textNickName$(60)="Syntax Error"
textNickName$(61)="Muhammad"
textNickName$(62)="Zansibar"
textNickName$(63)="Bent Rat"
textNickName$(64)="Kid Gloves"
textNickName$(65)="Third Eye"
textNickName$(66)="Tin Ear"
textNickName$(67)="Iron Mic"
textNickName$(68)="Ghetto Child"
textNickName$(69)="Bang Bang"
textNickName$(70)="Apocolypto"
textNickName$(71)="Warrior"
textNickName$(72)="Big Pussy"
textNickName$(73)="Duke Nukem"
textNickName$(74)="Body Bag"
textNickName$(75)="Cum Bucket"
textNickName$(76)="Steroid Roy"
textNickName$(77)="Bulletproof"
textNickName$(78)="Stone Malone"
textNickName$(79)="Assassin"
textNickName$(80)="Nightmare"