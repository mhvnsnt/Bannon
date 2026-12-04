;//////////////////////////////////////////////////////////////////////
;-------------------- WORLD WAR ALPHA: QUOTES -------------------------
;//////////////////////////////////////////////////////////////////////

;/////////////////////////////////////////////////////////
;-------------------- SHOW QUOTE -------------------------
;/////////////////////////////////////////////////////////
Function ShowQuote(quote,x,y)
  ;Outline("I do not know with what weapons World War III will be fought, but i do",rX#(x),rY#(y),0,0,0,250,250,250)
 SetFont fontTimes(1)
 If quote=1
  Outline("'I do not know with what weapons World War III",rX#(x),rY#(y-33),0,0,0,250,250,250)
  Outline("will be fought, but i do know that World War IV",rX#(x),rY#(y-11),0,0,0,250,250,250)
  Outline("will be fought with sticks and stones...'",rX#(x),rY#(y+11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Albert Einstein",rX#(x),rY#(y+33),0,0,0,250,250,250)
 EndIf
 If quote=2
  Outline("'When elephants fight, ants get killed...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Cambodian Proverb",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=3
  Outline("'The ancients knew something that",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("we seem to have forgotten...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Albert Einstein",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=4
  Outline("'Insanity is doing the same thing over and over again",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("and expecting to get a different result...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Albert Einstein",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=5
  Outline("'We don't inherit the Earth from our fathers,",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("we borrow it from our children...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Native American Proverb",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=6
  Outline("'To plunder, to slaughter, to steal - these",rX#(x),rY#(y-33),0,0,0,250,250,250)
  Outline("things they misname 'empire'. And where they",rX#(x),rY#(y-11),0,0,0,250,250,250)
  Outline("make a wilderness, they call it peace...'",rX#(x),rY#(y+11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Tacitus",rX#(x),rY#(y+33),0,0,0,250,250,250)
 EndIf
 If quote=7
  Outline("'The world in arms is not spending money alone.",rX#(x),rY#(y-33),0,0,0,250,250,250)
  Outline("It is spending the sweat of its labourers, the genius",rX#(x),rY#(y-11),0,0,0,250,250,250)
  Outline("of its scientists, and the hopes of its children...'",rX#(x),rY#(y+11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- General Dwight D Eisenhower",rX#(x),rY#(y+33),0,0,0,250,250,250)
 EndIf
 If quote=8
  Outline("'As surely as a bee takes the essence of a flower and leaves",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("its beauty intact, so too should the men that wander this earth...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Buddha",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=9
  Outline("'If a fool can see his own folly, he in this at least is wise.",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("But the fool who think he is wise, he indeed is the real fool...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Buddha",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=10
  Outline("'All the great rivers, upon reaching the great ocean, lose their",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("former identities and are reckoned simply as the great ocean...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Buddha",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=11
  Outline("'When we return to the root, we gain the meaning.",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("When we pursue external objects, we lose the reason...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Buddha",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=12
  Outline("'The fool who does evil to good men shall have that evil",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("returned to him like dust thrown against the wind...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Buddha",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=13
  Outline("'A man may find pleasures in evil as long as it has not given fruit,",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("but when the fruit of evil comes then that man finds evil indeed...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Buddha",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=14
  Outline("'Blessed are the meek, for they shall inherit the earth...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Jesus Christ",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=15
  Outline("'The last shall be first, and the first shall be last...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Jesus Christ",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=16
  Outline("'He that lives by the sword shall die by the same fate...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Jesus Christ",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=17
  Outline("'To him that hath shall more be added. To him that",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("hath not shall even that which he hath be taken away...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Jesus Christ",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=18
  Outline("'The road to perdition is wide and many walk its path,",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("but the road to enlightenment is narrow and few find it...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Jesus Christ",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=19
  Outline("'Men who are strong conquer evil and its armies,",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("and then rise far above the world...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Buddha",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=20
  Outline("'An evil man is nobody's friend. He cannot love",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("unless his interest in himself impels him to...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Buddha",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=21
  Outline("'Who, unless he be quite mad, would reckon with death",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("when he sees the world as frail as a water bubble?'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Buddha",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=22
  Outline("'If we don't do the impossible, we shall be faced with the unthinkable...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Petra Kelly",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=23
  Outline("'One of the extraordinary things about human events",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("is that the unthinkable becomes thinkable...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Salman Rushdie",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=24
  Outline("'An empire is an immense egotism...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Ralph Waldo Emerson",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=25
  Outline("'In the arts of life, man invents nothing. But in the arts of death,",rX#(x),rY#(y-33),0,0,0,250,250,250)
  Outline("he outdoes nature herself and produces - by chemistry and machinery -",rX#(x),rY#(y-11),0,0,0,250,250,250)
  Outline("all the slaughter of plague, pestilence, and famine...'",rX#(x),rY#(y+11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- George Bernard Shaw",rX#(x),rY#(y+33),0,0,0,250,250,250)
 EndIf
 If quote=26
  Outline("'The future is made of the same stuff as the present...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Simon Weil",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=27
  Outline("'When the earth is being attacked by a living organism,",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("either the host dies, the parasite dies... or both die.'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Gore Vidal",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=28
  Outline("'Kings have always involved their people in wars, pretending that the",rX#(x),rY#(y-33),0,0,0,250,250,250)
  Outline("good of the people was the object. This is the most oppressive of all",rX#(x),rY#(y-11),0,0,0,250,250,250)
  Outline("oppressions, and we resolve that no one man shall ever bring it upon us...'",rX#(x),rY#(y+11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Abraham Lincoln",rX#(x),rY#(y+33),0,0,0,250,250,250)
 EndIf
 If quote=29
  Outline("'To say 'we don't care' is to say, in the most",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("literal sense, 'we choose death'...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Barbara Ward",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=30
  Outline("'All attack is a call for help...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Neale Donald Walsch",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=31
  Outline("'All attack is called 'defence'. And should there ever",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("be a mistake, it's always 'theirs' and never 'ours'...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Neale Donald Walsch",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=32
  Outline("'Change is an act of freedom, not an act of compliance...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Neale Donald Walsch",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=33
  Outline("'A true teacher is not the one with the most knowledge,",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("but one who causes the most others to have knowledge...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Neale Donald Walsch",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=34
  Outline("'A Master blesses calamity, for the Master knows that",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("from the seeds of disaster comes the growth of self...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Neale Donald Walsch",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=35
  Outline("'The idea of superiority is the most seductive - and",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("destructive - notion ever visited upon human existence...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Neale Donald Walsch",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=36
  Outline("'The horror of the Holocaust was not that a Hitler came along, but",rX#(x),rY#(y-33),0,0,0,250,250,250)
  Outline("that so many people went along! Not that Hitler killed millions of Jews,",rX#(x),rY#(y-11),0,0,0,250,250,250)
  Outline("but that millions of Jews had to be killed for Hitler to be stopped...'",rX#(x),rY#(y+11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Neale Donald Walsch",rX#(x),rY#(y+33),0,0,0,250,250,250)
 EndIf
 If quote=37
  Outline("'No self-interest can be so great as to demand the slaughter of mankind.",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("He who would demand it, and not by every rational means avert it, is insane...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- L. Ron Hubbard",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=38
  Outline("'War is a contagious disease. Nations formed by violence are",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("ruled by violence, and eventually divided by violence...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- L. Ron Hubbard",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=39
  Outline("'Injustice anywhere is a threat to justice everywhere...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Martin Luther King",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=40
  Outline("'In order to master the art of war, don't start a war...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Sun Tzu",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=41
  Outline("'You must be the change in the world that you wish to see...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Mahatma Gandhi",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=42
  Outline("'I object to violence because when it appears to do good, the",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("good is only temporary - whereas the evil it does is permanent...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Mahatma Gandhi",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=43
  Outline("'Even in the midst of war, a man must respect his enemy at all",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("times - so that he might elevate his deeds above those of animals...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Samurai Code",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=44
  Outline("'A genius is not one who creates an answer, but one",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("who discovers that the answer has always been there...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Neale Donald Walsch",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=45
  Outline("'You see the speck in your brother's eye and ignore",rX#(x),rY#(y-33),0,0,0,250,250,250)
  Outline("the plank in your own! Perfect yourself first, so",rX#(x),rY#(y-11),0,0,0,250,250,250)
  Outline("that you might see clearly to help your brother...'",rX#(x),rY#(y+11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Jesus Christ",rX#(x),rY#(y+33),0,0,0,250,250,250)
 EndIf
 If quote=46
  Outline("'All that's required for evil to prevail",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("is for good men to do nothing...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Edmund Burke",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=47
  Outline("'The only way to win World War III is to prevent it...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Dwight Eisenhower",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=48
  Outline("'There is nothing easier than lopping off heads",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("and nothing harder than developing ideas...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Fyodor Dostoevsky",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=49
  Outline("'If we have no peace, it is because we have",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("forgotten that we belong to each other...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Mother Teresa",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=50
  Outline("'There are two things which a democratic people will always",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("find very difficult - to begin a war and to end it...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Alexis de Tocqueville",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=51
  Outline("'War is like love - very easy to begin but very hard to stop...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Henry Mencken",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=52
  Outline("'A tyrant is always stirring up some war or other,",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("in order that the people may require a leader...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Plato",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=53
  Outline("'There is no glory in battle worth the blood it costs...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Dwight Eisenhower",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=54
  Outline("'History teaches that wars begin when governments",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("believe the price of aggression is cheap...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Ronald Reagan",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=55
  Outline("'Exchanging violence for violence multiplies violence,",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("adding deeper darkness to a night already devoid of stars...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Martin Luther King",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=56
  Outline("'Pacifism is not unconditional submission to an evil power, so much",rX#(x),rY#(y-33),0,0,0,250,250,250)
  Outline("as the courageous confrontation of war with peace - if faith that it",rX#(x),rY#(y-11),0,0,0,250,250,250)
  Outline("is better to be the recipient of violence than the perpetrator of it...'",rX#(x),rY#(y+11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Martin Luther King",rX#(x),rY#(y+33),0,0,0,250,250,250)
 EndIf
 If quote=57
  Outline("'There is no such thing as a good war, and",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("there is no such thing as a bad peace...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Benjamin Franklin",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=58
  Outline("'War is fear cloaked in courage...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- William Westmoreland",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=59
  Outline("'Men rise from one ambition to another. First they seek to",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("secure themselves from attack, and then they attack others...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Nicolo Machiavelli",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=60
  Outline("'If we don’t end war, war will end us...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- H.G. Wells",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=61
  Outline("'Everyone's a pacifist between wars.",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("It's like being a vegetarian between meals...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Colman McCarthy",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=62
  Outline("'Peace is not merely a distant goal that we seek, ",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("but a means by which we arrive at that goal...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Martin Luther King",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=63
  Outline("'Let him who desires peace prepare for war...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Vegetius",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=64
  Outline("'War does not determine who is right - only who is left...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Bertrand Russel",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=65
  Outline("'There will one day spring from the brain of science a machine or force",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("so fearful that mankind will be appalled and so abandon war forever...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Thomas Edison",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=66
  Outline("'The only defencible war is a war of defence...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- G.K. Chesterton",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=67
  Outline("'The true soldier fights not because he hates what is in",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("front of him, but because he loves what is behind him...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- G.K. Chesterton",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=68
  Outline("'Don't needlessly endanger your lives",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("until i give you the signal!'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Dwight Eisenhower",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=69
  Outline("'You must not fight too often with one enemy,",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("or you will teach him all your art of war...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Napoleon Bonaparte",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=70
  Outline("'Never interrupt your enemy when he is making a mistake...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Napoleon Bonaparte",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=71
  Outline("'What's a civil war?! Is there any foreign war?!",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("Isn't every war fought between brothers?'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Victor Hugo",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=72
  Outline("'It is foolish and wrong to mourn soldiers who die.",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("Rather, we should thank God that such men lived...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- George Patton",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=73
  Outline("'Stone walls do not a prison make, nor iron bars a cage...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Richard Lovelace",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=74
  Outline("'We have met the enemy, and they is us!'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Pogo",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=75
  Outline("'Fear is the path to the Dark Side. Fear leads to anger,",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("anger leads to hate, hate leads to suffering...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Master Yoda",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=76
  Outline("'The challenge of the world today is that the civil",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("are not organized, and the organized are not civil...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Jimmy Breslin",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=77
  Outline("'How can they fix other places when they ain't fixed home yet?'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Nasir Jones",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=78
  Outline("'How many people have to die before we choose to live as one?'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Michael Jackson",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=79
  Outline("'Someone's trying to tell us something.",rX#(x),rY#(y-33),0,0,0,250,250,250)
  Outline("Maybe this is God saying we're responsible",rX#(x),rY#(y-11),0,0,0,250,250,250)
  Outline("for this monster that we have empowered...'",rX#(x),rY#(y+11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Marshall Mathers",rX#(x),rY#(y+33),0,0,0,250,250,250)
 EndIf
 If quote=80
  Outline("'All you can see is a sea of people - some white and some black.",rX#(x),rY#(y-33),0,0,0,250,250,250)
  Outline("No matter the colour, all that matters is that we're gathered together",rX#(x),rY#(y-11),0,0,0,250,250,250)
  Outline("to fight for the same cause no matter the weather...'",rX#(x),rY#(y+11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Marshall Mathers",rX#(x),rY#(y+33),0,0,0,250,250,250)
 EndIf
 If quote=81
  Outline("'The old way isn't working, so it's on",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("us to do what we gotta do to survive...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Tupac Shakur",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=82
  Outline("'There are only two forces in the world - the sword and the spirit.",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("In the long run, the sword will always be conquered by the spirit...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Napoleon Bonaparte",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
 If quote=83
  Outline("'Nothing is evil lest thinking make it so...'",rX#(x),rY#(y-11),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- William Shakespeare",rX#(x),rY#(y+11),0,0,0,250,250,250)
 EndIf
 If quote=84
  Outline("'What do you think of Western civilization?'",rX#(x),rY#(y-22),0,0,0,250,250,250)
  Outline("'Yes, i think that would be a good idea...'",rX#(x),rY#(y),0,0,0,250,250,250)
  SetFont fontTimes(2) : Outline("- Mahatma Gandhi",rX#(x),rY#(y+22),0,0,0,250,250,250)
 EndIf
End Function













;;;;