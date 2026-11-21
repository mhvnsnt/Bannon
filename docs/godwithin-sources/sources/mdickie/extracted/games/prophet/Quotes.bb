;//////////////////////////////////////////////////////////////////////
;--------------------- YOU TESTAMENT: gamQuoteS --------------------------
;//////////////////////////////////////////////////////////////////////

;/////////////////////////////////////////////////////////
;-------------------- SHOW QUOTE -------------------------
;/////////////////////////////////////////////////////////
Function ShowQuote(x,y)
 r=255 : g=255 : b=255
 SetFont fontQuote(1)
 ;Outline("'that The ancients knew something that that",x,y-22,0,0,0,r,g,b) ;measure
 If gamQuote=1
  Outline("'The ancients knew something that",x,y-22,0,0,0,r,g,b)
  Outline("we seem to have forgotten...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Albert Einstein",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=2
  Outline("'Insanity is doing the same thing",x,y-33,0,0,0,r,g,b) 
  Outline("over and over again and expecting",x,y-11,0,0,0,r,g,b)
  Outline("to get a different result...'",x,y+11,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Albert Einstein",x,y+33,0,0,0,r,g,b)
 EndIf
 If gamQuote=3
  Outline("'All the great rivers, upon reaching the",x,y-33,0,0,0,r,g,b)
  Outline("great ocean, lose their former identities",x,y-11,0,0,0,r,g,b)
  Outline("and are reckoned simply as the great ocean...'",x,y+11,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Buddha",x,y+33,0,0,0,r,g,b)
 EndIf
 If gamQuote=4
  Outline("'When we return to the root, we gain the meaning.",x,y-22,0,0,0,r,g,b)
  Outline("When we pursue external objects, we lose the reason...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Buddha",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=5
  Outline("'Men who are strong conquer evil and its",x,y-22,0,0,0,r,g,b)
  Outline("armies, and then rise far above the world...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Buddha",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=6
  Outline("'One of the extraordinary things about human",x,y-22,0,0,0,r,g,b)
  Outline("events is that the unthinkable becomes thinkable...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Salman Rushdie",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=7
  Outline("'The future is made of the",x,y-22,0,0,0,r,g,b)
  Outline("same stuff as the present...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Simon Weil",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=8
  Outline("'Change is an act of freedom,",x,y-22,0,0,0,r,g,b)
  Outline("not an act of compliance...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Neale Donald Walsch",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=9
  Outline("'The greatest king is not the one with the most",x,y-22,0,0,0,r,g,b)
  Outline("subjects, but the one who leads the most to royalty...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Neale Donald Walsch",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=10
  Outline("'Injustice anywhere is a",x,y-22,0,0,0,r,g,b)
  Outline("threat to justice everywhere...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Martin Luther King",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=11
  Outline("'You must be the change in the",x,y-22,0,0,0,r,g,b)
  Outline("world that you wish to see...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Mahatma Gandhi",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=12
  Outline("'A genius is not one who creates an answer, but one",x,y-22,0,0,0,r,g,b)
  Outline("who discovers that the answer has always been there...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Neale Donald Walsch",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=13
  Outline("'All that's required for evil to prevail",x,y-22,0,0,0,r,g,b)
  Outline("is for good men to do nothing...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Edmund Burke",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=14
  Outline("'There is nothing easier than lopping off heads",x,y-22,0,0,0,r,g,b)
  Outline("and nothing harder than developing ideas...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Fyodor Dostoevsky",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=15
  Outline("'Peace is not merely a distant goal that we seek, ",x,y-22,0,0,0,r,g,b)
  Outline("but a means by which we arrive at that goal...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Martin Luther King",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=16
  Outline("'The old way isn't working, so it's on",x,y-22,0,0,0,r,g,b)
  Outline("us to do what we gotta do to survive...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Tupac Shakur",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=17
  Outline("'There are only two forces in the world - the",x,y-33,0,0,0,r,g,b)
  Outline("sword and the spirit. In the long run, the sword",x,y-11,0,0,0,r,g,b)
  Outline("will always be conquered by the spirit...'",x,y+11,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Napoleon Bonaparte",x,y+33,0,0,0,r,g,b)
 EndIf
 If gamQuote=18
  Outline("'What you don't see is what you get...'",x,y-11,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Jay-Z",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=19
  Outline("'Real recognize real and you're looking familiar...'",x,y-11,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Jay-Z",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=20
  Outline("'The force is a presence created by all",x,y-33,0,0,0,r,g,b)
  Outline("living things. It surrounds us, penetrates",x,y-11,0,0,0,r,g,b)
  Outline("us, and binds the universe together...'",x,y+11,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Obi Wan Kenobi",x,y+33,0,0,0,r,g,b)
 EndIf
 If gamQuote=21
  Outline("'The greatest waste in the world is the difference",x,y-22,0,0,0,r,g,b)
  Outline("between what we are and what we could become...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Ben Herbester",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=22
  Outline("'Religious books have been misinterpreted as",x,y-33,0,0,0,r,g,b)
  Outline("reasons for warfare. Re-read them with clean",x,y-11,0,0,0,r,g,b)
  Outline("eyes, I guarantee you there's more there...'",x,y+11,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Lupe Fiasco",x,y+33,0,0,0,r,g,b)
 EndIf
 If gamQuote=23
  Outline("'The world is but one mask of many",x,y-22,0,0,0,r,g,b)
  Outline("worn by the Great Face behind...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Hardy",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=24
  Outline("'The universe is nothing less",x,y-22,0,0,0,r,g,b) 
  Outline("than a manifestation of God...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- J.B.S. Haldane",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=25
  Outline("'The spirit of God is in each and every",x,y-22,0,0,0,r,g,b) 
  Outline("one of us, waiting to be released...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Barack Obama",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=26
  Outline("'Out of many, we are one...'",x,y-11,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Barack Obama",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=27
  Outline("'The strong move quiet while",x,y-22,0,0,0,r,g,b) 
  Outline("the weak start riots...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Memphis Bleek",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=28
  Outline("'Your greatest weakness is that you love life.",x,y-22,0,0,0,r,g,b) 
  Outline("Our greatest strength is that we love death...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Osama Bin Laden",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=29
  Outline("'Half our mistakes in life arise",x,y-33,0,0,0,r,g,b)
  Outline("from feeling when we ought to think",x,y-11,0,0,0,r,g,b)
  Outline("and thinking when we ought to feel...'",x,y+11,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- J.C. Collins",x,y+33,0,0,0,r,g,b)
 EndIf
 If gamQuote=30
  Outline("'We need to recognize that mystical",x,y-33,0,0,0,r,g,b)
  Outline("experiences are important to our future",x,y-11,0,0,0,r,g,b)
  Outline("and are within the reach of all...'",x,y+11,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Dr. Ornstein",x,y+33,0,0,0,r,g,b)
 EndIf 
 If gamQuote=31
  Outline("'If you're unsure of yourself,",x,y-22,0,0,0,r,g,b) 
  Outline("sit still and think...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Pharrell Williams",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=32
  Outline("'Be still, and know that I am God...'",x,y-11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Psalm 46:10",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=33
  Outline("'The business of art is to understand life and",x,y-22,0,0,0,r,g,b) 
  Outline("reveal its meaning to those unable to understand...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Kahlil Gibran",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=34
  Outline("'There are signs in the world",x,y-22,0,0,0,r,g,b) 
  Outline("for those that pay attention...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Prophet Muhammad",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=35
  Outline("'A prophet enters this life",x,y-44,0,0,0,r,g,b)
  Outline("veiled in the cloak of future thought,",x,y-22,0,0,0,r,g,b)
  Outline("amid people hid in ancient garb",x,y,0,0,0,r,g,b)
  Outline("who do not see the gifts he brought...'",x,y+22,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Kahlil Gibran",x,y+44,0,0,0,r,g,b)
 EndIf
 If gamQuote=36
  Outline("'All great truths begin as blasphemy...'",x,y-11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- George Bernard Shaw",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=37
  Outline("'I have given you my head,",x,y-22,0,0,0,r,g,b) 
  Outline("but not the secret of my religion...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Tegh Bahadur",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=38
  Outline("'Take the first step in faith.",x,y-33,0,0,0,r,g,b) 
  Outline("You don't need to see the whole staircase.",x,y-11,0,0,0,r,g,b)
  Outline("Just take the first step...'",x,y+11,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Martin Luther King",x,y+33,0,0,0,r,g,b)
 EndIf
 If gamQuote=39
  Outline("'The vibrations of mental forces are",x,y-22,0,0,0,r,g,b) 
  Outline("the finest and most powerful in existence...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Charles Haamel",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=40
  Outline("'God hasn't revealed all things to",x,y-33,0,0,0,r,g,b) 
  Outline("man at first. But in course of time,",x,y-11,0,0,0,r,g,b)
  Outline("by searching, men find a better way...'",x,y+11,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Xenophanes",x,y+33,0,0,0,r,g,b)
 EndIf
 If gamQuote=41
  Outline("'It is better to suffer injustice than to inflict it...'",x,y-11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Socrates",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=42
  Outline("'The truly great make you feel",x,y-22,0,0,0,r,g,b) 
  Outline("that you too can become great...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Mark Twain",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=43
  Outline("'My enemies say I'm arrogant because I",x,y-22,0,0,0,r,g,b) 
  Outline("work alone. How else can I hear God's voice?'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Michelangelo",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=44
  Outline("'Great spirits have always encountered",x,y-22,0,0,0,r,g,b) 
  Outline("violent opposition from mediocre minds...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Albert Einstein",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=45
  Outline("'There are two ways to live your life - as though",x,y-22,0,0,0,r,g,b) 
  Outline("nothing is a miracle or as though everything is...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Albert Einstein",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=46
  Outline("'Logic will get you from A to B.",x,y-22,0,0,0,r,g,b) 
  Outline("Imagination will get you everywhere...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Albert Einstein",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=47
  Outline("'You can't depend on your eyes",x,y-22,0,0,0,r,g,b) 
  Outline("when your imagination is out of focus...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Mark Twain",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=48
  Outline("'I shall not commit the fashionable stupidity of",x,y-22,0,0,0,r,g,b) 
  Outline("regarding everything I cannot explain as a fraud...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Carl Jung",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=49
  Outline("'What we need are more people",x,y-22,0,0,0,r,g,b) 
  Outline("who specialize in the impossible...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Theodore Roethke",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=50
  Outline("'It's not the message in your life that",x,y-22,0,0,0,r,g,b) 
  Outline("matters - it's the life in your message...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Mae West",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=51
  Outline("'If you want to make God laugh,",x,y-22,0,0,0,r,g,b) 
  Outline("tell him your plans...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Folk Proverb",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=52
  Outline("'If you don't stand for something,",x,y-22,0,0,0,r,g,b) 
  Outline("you'll fall for anything...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Vici Derrick",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=53
  Outline("'There are two ways to spread light - to be",x,y-22,0,0,0,r,g,b) 
  Outline("the candle or the mirror that reflects it...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Edith Wharton",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=54
  Outline("'He who seeks the highest point",x,y-22,0,0,0,r,g,b) 
  Outline("shall be looked upon as that point...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Shaolin Temple",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=55
  Outline("'He who seeks the highest point",x,y-22,0,0,0,r,g,b) 
  Outline("shall be looked upon as that point...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Shaolin Temple",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=56
  Outline("'Ignorance is the night of the mind.",x,y-22,0,0,0,r,g,b) 
  Outline("A night without moon or star...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Confucius",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=57
  Outline("'A culture without its storytellers",x,y-22,0,0,0,r,g,b) 
  Outline("will eventually cease to be a culture...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Ari Ma'ayan",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=58
  Outline("'The ink of a scholar is worth more",x,y-22,0,0,0,r,g,b) 
  Outline("than the blood of a martyr...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Prophet Muhammad",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=59
  Outline("'Only that which we see within can we see without.",x,y-22,0,0,0,r,g,b) 
  Outline("If we see no Gods it is because we harbour none...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Emerson",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=60
  Outline("'A saint is a sinner that never gave up...'",x,y-11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Paramahansa Yogananda",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=61
  Outline("'Every saint has a past and every sinner has a future...'",x,y-11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Babaji",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=62
  Outline("'Exam your thoughts for 24 hours,",x,y-22,0,0,0,r,g,b) 
  Outline("then wonder no more at God's existence...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Sri Yukteswar",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=63
  Outline("'There is none yet among you that can",x,y-22,0,0,0,r,g,b) 
  Outline("understand all this of which I speak...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Essene Gospel Of Peace",x,y+22,0,0,0,r,g,b)
 EndIf 
 If gamQuote=64
  Outline("'We are all in the gutter, but",x,y-22,0,0,0,r,g,b) 
  Outline("some of us are looking at the stars...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Oscar Wilde",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=65
  Outline("'The key to immortality is to",x,y-22,0,0,0,r,g,b) 
  Outline("first live a life worth remembering...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Bruce Lee",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=66
  Outline("'To accept defeat - to learn to",x,y-22,0,0,0,r,g,b) 
  Outline("die - is to be liberated from it...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Bruce Lee",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=67
  Outline("'When you stop learning, you start dying...'",x,y-11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Bruce Lee",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=68
  Outline("'Your truth is not my truth,",x,y-22,0,0,0,r,g,b) 
  Outline("and my truth is not your truth...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Bruce Lee",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=69
  Outline("'Accept no way as way and",x,y-22,0,0,0,r,g,b) 
  Outline("no limitation as your limitation...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Bruce Lee",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=70
  Outline("'A man struggles to find a life outside of himself,",x,y-22,0,0,0,r,g,b) 
  Outline("not realizing that the life he seeks is within him...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Bruce Lee",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=71
  Outline("'Change the world - don't let the world change you...'",x,y-11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Pharrell Williams",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=72
  Outline("'Resistance builds strength - whether",x,y-22,0,0,0,r,g,b) 
  Outline("it's in the gym or the outside world...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Sylvester Stallone",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=73
  Outline("'Birds travel in groups. Eagles fly alone...'",x,y-11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Joel Osteen",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=74
  Outline("'Evolution doesn't take time - it takes will...'",x,y-11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Neale Donald Walsch",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=75
  Outline("'We're all here for a particular",x,y-44,0,0,0,r,g,b) 
  Outline("reason on a particular path.",x,y-22,0,0,0,r,g,b) 
  Outline("You don't need a curriculum to",x,y,0,0,0,r,g,b) 
  Outline("know you're a part of the math...'",x,y+22,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Common",x,y+44,0,0,0,r,g,b)
 EndIf
 If gamQuote=76
  Outline("'I ain't here to argue about his facial features,",x,y-44,0,0,0,r,g,b) 
  Outline("or here to convert atheists into believers.",x,y-22,0,0,0,r,g,b) 
  Outline("I'm just trying to say the way schools need",x,y,0,0,0,r,g,b) 
  Outline("teachers, that's the way I need Jesus...'",x,y+22,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Kanye West",x,y+44,0,0,0,r,g,b)
 EndIf
 If gamQuote=77
  Outline("'I know he hear me when my feet get weary...'",x,y-11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Kanye West",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=78
  Outline("'I wanna talk to God, but I'm afraid",x,y-22,0,0,0,r,g,b) 
  Outline("cos we ain't spoke in so long...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Kanye West",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=79
  Outline("'God, show me the way because the Devil's trying to",x,y-22,0,0,0,r,g,b) 
  Outline("break me down! I hope my feet don't fail me now...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Kanye West",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=80
  Outline("'If a man doesn't reach for the stars,",x,y-22,0,0,0,r,g,b) 
  Outline("he hasn't lived - only existed...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Sylvester Stallone",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=81
  Outline("'If we don't like the stories we're being",x,y-22,0,0,0,r,g,b) 
  Outline("told then we must tell a different story...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Neale Donald Walsch",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=82
  Outline("'When the power of love overcomes the",x,y-22,0,0,0,r,g,b) 
  Outline("love of power, the world will know peace...'",x,y,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Jimi Hendrix",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=83
  Outline("'Life is about becoming more than we are...'",x,y-11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Oprah Winfrey",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=84
  Outline("'Sometimes I lie awake at night, wondering",x,y-33,0,0,0,r,g,b) 
  Outline("where it all went wrong. Then a voice says",x,y-11,0,0,0,r,g,b) 
  Outline("this is gonna take more than one night!'",x,y+11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Charles M. Schulz",x,y+33,0,0,0,r,g,b)
 EndIf
 If gamQuote=85
  Outline("'You may feel as though you're going round in",x,y-33,0,0,0,r,g,b) 
  Outline("circles, but that eventually winds up a mechanism",x,y-11,0,0,0,r,g,b) 
  Outline("so tight that it runs like clockwork...'",x,y+11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Jonathan Cainer",x,y+33,0,0,0,r,g,b)
 EndIf
 If gamQuote=86
  Outline("'Everything I'm not made me everything I am...'",x,y-11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Kanye West",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=87
  Outline("'A rooster crows when it sees the light.",x,y-33,0,0,0,r,g,b) 
  Outline("Put him in the dark and he'll never crow.",x,y-11,0,0,0,r,g,b) 
  Outline("I've seen the light and I'm crowing!'",x,y+11,0,0,0,r,g,b) 
  SetFont fontQuote(2) : Outline("- Muhammad Ali",x,y+33,0,0,0,r,g,b)
 EndIf
 If gamQuote=88
  Outline("'The question is not to whom does God",x,y-22,0,0,0,r,g,b)
  Outline("speak. The question is who listens?'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Neale Donald Walsch",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=89
  Outline("'Find a quiet place and close the door.",x,y-22,0,0,0,r,g,b)
  Outline("There's some heavy concepts that we gotta explore...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Nasir Jones",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=90
  Outline("'Quotes are annoying and pretentious.",x,y-22,0,0,0,r,g,b)
  Outline("I wish Mat would stop putting them in games!'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Anonymous",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=91
  Outline("'I wish the game didn't take so long to load",x,y-22,0,0,0,r,g,b)
  Outline("so that I wouldn't have to read this quote!'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Anonymous",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=92
  Outline("'Why has MDickie committed career suicide with a",x,y-22,0,0,0,r,g,b)
  Outline("game about religion? I wish he'd return to wrestling!'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Anonymous",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=93
  Outline("'Some men are born great. Some achieve greatness.",x,y-22,0,0,0,r,g,b)
  Outline("Some have greatness thrust upon them...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- William Shakespeare",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=94
  Outline("'If this takes away from my spins,",x,y-22,0,0,0,r,g,b)
  Outline("I hope it takes away from my sins...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Kanye West",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=95
  Outline("'First I have your ear then I have your heart...'",x,y-11,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Jay-Z",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=96
  Outline("'I find you offensive for finding me offensive!'",x,y-11,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Eminem",x,y+11,0,0,0,r,g,b)
 EndIf
 If gamQuote=97
  Outline("'I wish Mat put more quotes in the game so that",x,y-22,0,0,0,r,g,b)
  Outline("we didn't have to keep reading the same ones!'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Anonymous",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=98
  Outline("'The opposite of a profound truth might",x,y-22,0,0,0,r,g,b)
  Outline("very well be another profound truth...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Neils Bohr",x,y+22,0,0,0,r,g,b)
 EndIf
 If gamQuote=99
  Outline("'When you believe in things that you don't",x,y-22,0,0,0,r,g,b)
  Outline("understand, superstition ain't the way...'",x,y,0,0,0,r,g,b)
  SetFont fontQuote(2) : Outline("- Stevie Wonder",x,y+22,0,0,0,r,g,b)
 EndIf
End Function