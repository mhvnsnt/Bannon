;//////////////////////////////////////////////////////////////////////////////
;----------------------------- GRASS ROOTS: TEXTS -----------------------------
;//////////////////////////////////////////////////////////////////////////////

;//////////////////////////////////////////////////////
;------------------- KEY NAMES ------------------------
;//////////////////////////////////////////////////////
Dim Key$(255)
For count=0 To 255
 Key$(count)="?" 
Next
Key$(2)="1" : Key$(3)="2" : Key$(4)="3" : Key$(5)="4" : Key$(6)="5" : Key$(7)="6" : Key$(8)="7" : Key$(9)="8" : Key$(10)="9"
Key$(16)="Q" : Key$(17)="W" : Key$(18)="E" : Key$(19)="R" : Key$(20)="T" : Key$(21)="Y"
Key$(22)="U" : Key$(23)="I" : Key$(24)="O" : Key$(25)="P" : Key$(26)="[" : Key$(27)="]"
Key$(29)="Left Ctrl" : Key$(30)="A" : Key$(31)="S" : Key$(32)="D" : Key$(33)="F" : Key$(34)="G"
Key$(35)="H" : Key$(36)="J" : Key$(37)="K" : Key$(38)="L" : Key$(39)=";" : Key$(40)="'"
Key$(42)="Left Shift" : Key$(43)="/" : Key$(44)="Z" : Key$(45)="X" : Key$(46)="C" : Key$(47)="V"
Key$(48)="B" : Key$(49)="N" : Key$(50)="M" : Key$(51)="," : Key$(52)="." : Key$(53)="/"
Key$(54)="Right Shift" : Key$(56)="Left Alt" : Key$(157)="Right Ctrl" : Key$(184)="Right Alt"
Key$(57)="Space" : Key$(200)="Cursor Up" : Key$(208)="Cursor Down" 
Key$(203)="Cursor Left" : Key$(205)="Cursor Right"

;//////////////////////////////////////////////////////
;-------------------- STATUS --------------------------
;//////////////////////////////////////////////////////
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
;traing courses
Dim textTrainCourse$(6)
textTrainCourse$(0)="Rest"
textTrainCourse$(1)="Power"
textTrainCourse$(2)="Accuracy"
textTrainCourse$(3)="Skill"
textTrainCourse$(4)="Speed"
textTrainCourse$(5)="Stamina"
textTrainCourse$(6)="Everything"
;traing levels
Dim textTrainLevel$(3)
textTrainLevel$(0)="None"
textTrainLevel$(1)="Casual"
textTrainLevel$(2)="Average"
textTrainLevel$(3)="Intense"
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
Dim textLevel$(5)
textLevel$(0)="Very Easy"
textLevel$(1)="Easy"
textLevel$(2)="Average"
textLevel$(3)="Hard"
textLevel$(4)="Very Hard"
;game speed
Dim textSpeed$(4)
textSpeed$(1)="Normal"
textSpeed$(2)="Swift"
textSpeed$(3)="Fast"
textSpeed$(4)="Turbo!"
;shot assistance
Dim textShotAssist$(2)
textShotAssist$(0)="Never"
textShotAssist$(1)="Wherever Necessary"
;pass assistance
Dim textPassAssist$(2)
textPassAssist$(0)="Never"
textPassAssist$(1)="Only When Static"
textPassAssist$(2)="Always"
;team control
Dim textTeamControl$(2)
textTeamControl$(0)="Whole Team"
textTeamControl$(1)="Specific Player"
;resolution
Dim textResX$(5),textResY$(5)
textResX$(0)="320" : textResY$(0)="240"
textResX$(1)="640" : textResY$(1)="480"
textResX$(2)="800" : textResY$(2)="600"
textResX$(3)="1024" : textResY$(3)="768"
textResX$(4)="1280" : textResY$(4)="1024"
textResX$(5)="1280" : textResY$(5)="800"
;particle effects
Dim textFX$(3)
textFX$(0)="None"
textFX$(1)="Minimal"
textFX$(2)="Maximum"
;highlight tags
Dim textTags$(3)
textTags$(0)="None"
textTags$(1)="Player Only"
textTags$(2)="Player & Nearest"
;ball indicator
Dim textPointers$(3)
textPointers$(0)="Never"
textPointers$(1)="Only When Lost"
textPointers$(2)="Wherever Necessary"

;//////////////////////////////////////////////////////
;-------------------- MATCHES -------------------------
;//////////////////////////////////////////////////////
;match types
Dim textMatch$(10)
textMatch$(1)="Team Vs Team"
textMatch$(2)="Teams In One Goal"
textMatch$(3)="Individuals"
textMatch$(4)="Pass & Shoot"
textMatch$(5)="Penalty Shoot-Out"
;match controllers
Dim textControl$(2)
textControl$(0)="CPU Vs CPU"
textControl$(1)="P1 Vs CPU"
textControl$(2)="P1 VS P2"
;pitch rules
Dim textRules$(5)
textRules$(0)="None"
textRules$(1)="Goal Kicks"
textRules$(2)="Corner Kicks"
textRules$(3)="Throw In's"
;foul rules
Dim textFouls$(2)
textFouls$(0)="Hardcore"
textFouls$(1)="Lenient"
textFouls$(2)="Strict"
;handicap
Dim textHandicap$(2)
textHandicap$(0)="None"
textHandicap$(1)="Assist Player"
textHandicap$(2)="Assist Opposition"
;venues
Dim textVenue$(30)
textVenue$(1)="Stadium"
textVenue$(2)="Country Pen"
textVenue$(3)="Hillside Pen"
textVenue$(4)="Mountain Pen"
textVenue$(5)="Concrete Pen"
textVenue$(6)="Astroturf"
textVenue$(7)="Gym"
textVenue$(8)="Village"
textVenue$(9)="Street"
textVenue$(10)="Park"
textVenue$(11)="Beach"
textVenue$(12)="Plains"
textVenue$(13)="Tundra"
textVenue$(14)="Warehouse"
;atmospherics
Dim textAtmos$(10)
textAtmos$(0)="None"
textAtmos$(1)="Dawn"
textAtmos$(2)="Daylight"
textAtmos$(3)="Dusk"
textAtmos$(4)="Twilight"
textAtmos$(5)="Night"
;crowd level
Dim textCrowd$(5)
textCrowd$(0)="None"
textCrowd$(1)="Minimum"
textCrowd$(2)="Maximum"
;camera angle
Dim textCamera$(10)
textCamera$(0)="Manual (I,J,K,L,Y,H)"
textCamera$(1)="Horizontal (Close)"
textCamera$(2)="Horizontal (Normal)"
textCamera$(3)="Horizontal (Distant)"
textCamera$(4)="Horizontal (Static)"
textCamera$(5)="Vertical (Close)"
textCamera$(6)="Vertical (Normal)"
textCamera$(7)="Vertical (Distant)"
textCamera$(8)="Vertical (Static)"
textCamera$(9)="First Person"
textCamera$(10)="Spontaneous"

;//////////////////////////////////////////////////////
;-------------------- EDITING -------------------------
;//////////////////////////////////////////////////////
;eyes
Dim textEyes$(3)
textEyes$(1)="Angry"
textEyes$(2)="Neutral"
textEyes$(3)="Docile"
;model references
Dim textModel$(no_models)
textModel$(1)="Male_Slim_Tight"
textModel$(2)="Male_Slim_Top"
textModel$(3)="Male_Slim_Pants"
textModel$(4)="Male_Slim_Baggy"
textModel$(5)="Male_Normal_Tight"
textModel$(6)="Male_Normal_Top"
textModel$(7)="Male_Normal_Pants"
textModel$(8)="Male_Normal_Baggy"
textModel$(9)="Male_Muscular_Tight"
textModel$(10)="Male_Muscular_Baggy"
textModel$(11)="Male_Chubby"
textModel$(12)="Male_Fat"
textModel$(13)="Male_Obese"
textModel$(14)="Female_Tight"
textModel$(15)="Female_Baggy"
textModel$(16)="Female_Plump"
;build descriptions
Dim textBuild$(no_models)
textBuild$(1)="Slim (Tight)"
textBuild$(2)="Slim (Baggy Top)"
textBuild$(3)="Slim (Baggy Pants)"
textBuild$(4)="Slim (Baggy)"
textBuild$(5)="Normal (Tight)"
textBuild$(6)="Normal (Baggy Top)"
textBuild$(7)="Normal (Baggy Pants)"
textBuild$(8)="Normal (Baggy)"
textBuild$(9)="Muscular (Tight)"
textBuild$(10)="Muscular (Baggy)"
textBuild$(11)="Chubby"
textBuild$(12)="Fat"
textBuild$(13)="Obese"
textBuild$(14)="Female (Tight)"
textBuild$(15)="Female (Baggy)"
textBuild$(16)="Female (Plump)"
;hair styles
Dim textHair$(no_hstyles)
textHair$(0)="Bald"
textHair$(1)="Shaved"
textHair$(2)="Balding"
textHair$(3)="Receding"
textHair$(4)="Short"
textHair$(5)="Raised"
textHair$(6)="Quiff"
textHair$(7)="Fringe"
textHair$(8)="Thick"
textHair$(9)="Full"
textHair$(10)="Small Afro"
textHair$(11)="Big Afro"
textHair$(12)="Spikey"
textHair$(13)="Mohican"
textHair$(14)="Corn Rows"
textHair$(15)="Balding w/Ponytail"
textHair$(16)="Receding w/Ponytail"
textHair$(17)="Short w/Ponytail"
textHair$(18)="Raised w/Ponytail"
textHair$(19)="Quiff w/Ponytail"
textHair$(20)="Fringe w/Ponytail"
textHair$(21)="Thick w/Ponytail"
textHair$(22)="Afro w/Ponytail"
textHair$(23)="Mohican w/Ponytail"
textHair$(24)="Rows w/Ponytail"
textHair$(25)="Balding w/Length"
textHair$(26)="Receding w/Length"
textHair$(27)="Short w/Length"
textHair$(28)="Raised w/Length"
textHair$(29)="Quiff w/Length"
textHair$(30)="Fringe w/Length"
textHair$(31)="Thick w/Length"
textHair$(32)="Afro w/Length"
textHair$(33)="Mohican w/Length"
;hair references
Dim hairFile$(15)
hairFile$(1)="Hair_Bald"
hairFile$(2)="Hair_Thin"
hairFile$(3)="Hair_Short"
hairFile$(4)="Hair_Raise"
hairFile$(5)="Hair_Quiff"
hairFile$(6)="Hair_Mop"
hairFile$(7)="Hair_Thick"
hairFile$(8)="Hair_Full"
hairFile$(9)="Hair_Curl"
hairFile$(10)="Hair_Afro"
hairFile$(11)="Hair_Spike"
hairFile$(12)="Hair_Punk"
hairFile$(13)="Hair_Rolls"
hairFile$(14)="Hair_Pony"
hairFile$(15)="Hair_Long"
;hats
Dim textHat$(no_hats)
textHat$(0)="None"
textHat$(1)="Headband"
textHat$(2)="Black Cap A"
textHat$(3)="Black Cap B"
textHat$(4)="Black Cap C"
textHat$(5)="Generic Cap A"
textHat$(6)="Generic Cap B"
textHat$(7)="Generic Cap C"
textHat$(8)="Black Hat A"
textHat$(9)="Black Hat B"
textHat$(10)="Generic Hat A"
textHat$(11)="Generic Hat B"
textHat$(12)="Helmet"
textHat$(13)="Horns"
;specs
Dim textSpecs$(no_specs)
textSpecs$(0)="None"
textSpecs$(1)="Spectacles"
textSpecs$(2)="Coloured Specs"
textSpecs$(3)="Coloured Shades"
textSpecs$(4)="Solid Shades"
textSpecs$(5)="Dark Shades"
;kit styles
;specs
Dim textKitStyle$(no_kitstyles)
textKitStyle$(0)="Skin"
textKitStyle$(1)="Vest"
textKitStyle$(2)="Vest w/ Pads"
textKitStyle$(3)="Sleeveless Shirt"
textKitStyle$(4)="Sleeveless Shirt w/ Pads"
textKitStyle$(5)="Short-Sleeveed Shirt"
textKitStyle$(6)="Long-Sleeved Shirt"
textKitStyle$(7)="Sleeveless Top"
textKitStyle$(8)="Sleeveless Top w/ Pads"
textKitStyle$(9)="T-Shirt"
textKitStyle$(10)="Long-Sleeved Top"