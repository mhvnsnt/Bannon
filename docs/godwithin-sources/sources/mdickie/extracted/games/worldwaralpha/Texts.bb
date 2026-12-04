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
textLevel$(1)="Very Easy"
textLevel$(2)="Easy"
textLevel$(3)="Average"
textLevel$(4)="Hard"
textLevel$(5)="Very Hard"
textLevel$(6)="Extremely Hard"
;length
Dim textLength$(5)
textLength$(1)="Very Short"
textLength$(2)="Short"
textLength$(3)="Average"
textLength$(4)="Long"
textLength$(5)="Very Long"
;game speed
Dim textSpeed$(5)
textSpeed$(1)="Normal"
textSpeed$(2)="Fast"
textSpeed$(3)="Very Fast"
;camera angle
Dim textCamera$(10)
textCamera$(0)="Manual (I,J,K,L,Y,H)"
textCamera$(1)="Follow (Close)"
textCamera$(2)="Follow (Normal)"
textCamera$(3)="Follow (Distant)"
textCamera$(4)="Bird's Eye (Close)"
textCamera$(5)="Bird's Eye (Normal)"
textCamera$(6)="Bird's Eye (Distant)"
textCamera$(7)="Static (Low)"
textCamera$(8)="Static (High)"
textCamera$(9)="Head Shot"
;fog
Dim textFog$(4)
textFog$(0)="None"
textFog$(1)="Near"
textFog$(2)="Average"
textFog$(3)="Far"
textFog$(4)="Very Far"
;resolution
Dim textResX$(5),textResY$(5)
textResX$(0)="320" : textResY$(0)="240"
textResX$(1)="640" : textResY$(1)="480"
textResX$(2)="800" : textResY$(2)="600"
textResX$(3)="1024" : textResY$(3)="768"
textResX$(4)="1280" : textResY$(4)="1024"
textResX$(5)="1280" : textResY$(5)="800"
;detail
Dim textDetail$(3)
textDetail$(1)="Low"
textDetail$(2)="Normal"
textDetail$(3)="High"
;gore
Dim textGore$(5)
textGore$(0)="None"
textGore$(1)="Scar Only"
textGore$(2)="Scars & Pools"
textGore$(3)="Scars, Pools, & Limb Loss"
;particle effects
Dim textFX$(3)
textFX$(0)="None"
textFX$(1)="Minimal"
textFX$(2)="Maximum"
;control highlights
Dim textTags$(3)
textTags$(0)="Never"
textTags$(1)="Temporary"
textTags$(2)="Permanent"

;//////////////////////////////////////////////////////
;-------------------- SETUP ---------------------------
;//////////////////////////////////////////////////////
;campaign format
Dim textFormat$(2)
textFormat$(0)="Past Vs Present"
textFormat$(1)="Present Vs Past"
;story mode
Dim textStory$(2)
textStory$(0)="Never"
textStory$(1)="Battles Only"
textStory$(2)="Battles & Cutscenes"
;regeneration
Dim textRegenerate$(2)
textRegenerate$(0)="Never"
textRegenerate$(1)="Rare"
textRegenerate$(2)="Regular"
;control
Dim textControl$(3)
textControl$(0)="CPU Vs CPU"
textControl$(1)="P1 Vs CPU"
textControl$(2)="P1&P2 Vs CPU"
textControl$(3)="P1 Vs P2"
;weapon count
Dim textWeapons$(5)
textWeapons$(0)="None"
textWeapons$(1)="Few"
textWeapons$(2)="Average"
textWeapons$(3)="Many"
textWeapons$(4)="Excessive"
;weapon layout
Dim textLayout$(5)
textLayout$(0)="In Hand"
textLayout$(1)="Scattered"
textLayout$(2)="Gold Rush!"
;contours
Dim textContours$(5)
textContours$(0)="Flat"
textContours$(1)="Very Mild"
textContours$(2)="Mild"
textContours$(3)="Normal"
textContours$(4)="Steep"
textContours$(5)="Very Steep"
;architecture
Dim textArchitect$(10)
textArchitect$(0)="None"
textArchitect$(1)="Cottage"
textArchitect$(2)="Shuttle"
textArchitect$(3)="Pyramid"
textArchitect$(4)="Castle"
textArchitect$(5)="Temple"
textArchitect$(6)="Village"
textArchitect$(7)="Statue"
textArchitect$(8)="Ruins"
;backgrounds
Dim textSky$(5)
textSky$(1)="Sky"
textSky$(2)="Woods"
textSky$(3)="Hills"
textSky$(4)="Mountains"
;atmospherics
Dim textAtmos$(10)
textAtmos$(0)="None"
textAtmos$(1)="Dawn"
textAtmos$(2)="Daylight"
textAtmos$(3)="Dusk"
textAtmos$(4)="Twilight"
textAtmos$(5)="Night"

;//////////////////////////////////////////////////////
;---------------- CHARACTERIZATION --------------------
;//////////////////////////////////////////////////////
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