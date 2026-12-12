package com.thebridge.app.domain.plan

data class FollowerPlanDay(
    val dayNumber: Int,
    val contentKey: String,
    val title: String,
    val scriptureRef: String,
    val scriptureText: String,
    val promptLine: String,
)

object FollowerPlanCatalog {
    private data class Reading(val title: String, val ref: String, val text: String, val prompt: String)
    private val readings = listOf(
        Reading("The Shepherd's care", "Psalm 23:1-3", "The Lord is my shepherd, I lack nothing. He makes me lie down in green pastures, he leads me beside quiet waters, he refreshes my soul. He guides me along the right paths for his name's sake.", "Where might you accept care instead of pushing yourself forward today?"),
        Reading("Rest for the weary", "Matthew 11:28-30", "Come to me, all you who are weary and burdened, and I will give you rest. Take my yoke upon you and learn from me, for I am gentle and humble in heart, and you will find rest for your souls. For my yoke is easy and my burden is light.", "Name one burden you can bring honestly to Jesus this morning."),
        Reading("Quiet trust", "Psalm 46:10-11", "He says, “Be still, and know that I am God; I will be exalted among the nations, I will be exalted in the earth.” The Lord Almighty is with us; the God of Jacob is our fortress.", "What would it look like to make room for stillness before the day begins?"),
        Reading("Light in darkness", "John 1:4-5", "In him was life, and that life was the light of all mankind. The light shines in the darkness, and the darkness has not overcome it.", "Where do you need to remember that darkness does not get the final word?"),
        Reading("Trust the path", "Proverbs 3:5-6", "Trust in the Lord with all your heart and lean not on your own understanding; in all your ways submit to him, and he will make your paths straight.", "Which decision can you hold with open hands instead of solving alone?"),
        Reading("Fully known", "Psalm 139:1-3", "You have searched me, Lord, and you know me. You know when I sit and when I rise; you perceive my thoughts from afar. You discern my going out and my lying down; you are familiar with all my ways.", "What part of your real life do you want God to meet today?"),
        Reading("Courage to continue", "Isaiah 41:10", "So do not fear, for I am with you; do not be dismayed, for I am your God. I will strengthen you and help you; I will uphold you with my righteous right hand.", "What next step feels possible if you do not take it alone?"),
        Reading("A new way", "Romans 8:1-2", "Therefore, there is now no condemnation for those who are in Christ Jesus, because through Christ Jesus the law of the Spirit who gives life has set you free from the law of sin and death.", "Where can you receive freedom from self-condemnation today?"),
        Reading("Help comes", "Psalm 121:1-2", "I lift up my eyes to the mountains—where does my help come from? My help comes from the Lord, the Maker of heaven and earth.", "Ask for help with one specific thing you are carrying."),
        Reading("Peace in prayer", "Philippians 4:6-7", "Do not be anxious about anything, but in every situation, by prayer and petition, with thanksgiving, present your requests to God. And the peace of God, which transcends all understanding, will guard your hearts and your minds in Christ Jesus.", "Turn one worry into a plain, specific prayer."),
        Reading("A faithful beginning", "Lamentations 3:22-23", "Because of the Lord’s great love we are not consumed, for his compassions never fail. They are new every morning; great is your faithfulness.", "What might a fresh beginning mean for you today?"),
        Reading("Enough for today", "Matthew 6:31-33", "So do not worry, saying, ‘What shall we eat?’ or ‘What shall we drink?’ or ‘What shall we wear?’ For the pagans run after all these things, and your heavenly Father knows that you need them. But seek first his kingdom and his righteousness, and all these things will be given to you as well.", "What is one thing you can put first before the day's demands?"),
        Reading("A steady heart", "Psalm 112:7", "They will have no fear of bad news; their hearts are steadfast, trusting in the Lord.", "What news or uncertainty needs to be held alongside trust?"),
        Reading("Walk humbly", "Micah 6:8", "He has shown you, O mortal, what is good. And what does the Lord require of you? To act justly and to love mercy and to walk humbly with your God.", "Choose one small way to practice justice, mercy, or humility today."),
        Reading("Love that remains", "Romans 8:38-39", "For I am convinced that neither death nor life, neither angels nor demons, neither the present nor the future, nor any powers, neither height nor depth, nor anything else in all creation, will be able to separate us from the love of God that is in Christ Jesus our Lord.", "Which circumstance makes it hardest to believe you are still loved?"),
        Reading("Ask for wisdom", "James 1:5", "If any of you lacks wisdom, you should ask God, who gives generously to all without finding fault, and it will be given to you.", "Name a question where you need wisdom more than certainty."),
        Reading("The work of your hands", "Psalm 90:17", "May the favor of the Lord our God rest on us; establish the work of our hands for us—yes, establish the work of our hands.", "Offer one ordinary task today as work worth doing with care."),
        Reading("A listening heart", "1 Samuel 3:9-10", "So Eli told Samuel, “Go and lie down, and if he calls you, say, ‘Speak, Lord, for your servant is listening.’” So Samuel went and lay down in his place. The Lord came and stood there, calling as at the other times, “Samuel! Samuel!” Then Samuel said, “Speak, for your servant is listening.”", "Set aside a quiet minute to listen without needing an answer."),
        Reading("Come to the water", "Isaiah 55:1", "Come, all you who are thirsty, come to the waters; and you who have no money, come, buy and eat! Come, buy wine and milk without money and without cost.", "What thirst in you needs attention rather than distraction?"),
        Reading("A place to belong", "Psalm 27:4", "One thing I ask from the Lord, this only do I seek: that I may dwell in the house of the Lord all the days of my life, to gaze on the beauty of the Lord and to seek him in his temple.", "What helps you feel at home in God's presence?"),
        Reading("Words that build", "Ephesians 4:29", "Do not let any unwholesome talk come out of your mouths, but only what is helpful for building others up according to their needs, that it may benefit those who listen.", "Who could receive a word that strengthens them today?"),
        Reading("Keep doing good", "Galatians 6:9", "Let us not become weary in doing good, for at the proper time we will reap a harvest if we do not give up.", "What good thing deserves one more patient effort from you?"),
        Reading("A lamp for the next step", "Psalm 119:105", "Your word is a lamp for my feet, a light on my path.", "What is the next step you can see, even if the whole path is unclear?"),
        Reading("Shelter and strength", "Psalm 62:5-6", "Yes, my soul, find rest in God; my hope comes from him. Truly he is my rock and my salvation; he is my fortress, I will not be shaken.", "Where do you need a place to rest your hope today?"),
        Reading("The fruit of the Spirit", "Galatians 5:22-23", "But the fruit of the Spirit is love, joy, peace, forbearance, kindness, goodness, faithfulness, gentleness and self-control. Against such things there is no law.", "Which quality would change one interaction in your day?"),
        Reading("A generous life", "Proverbs 11:25", "A generous person will prosper; whoever refreshes others will be refreshed.", "What can you give freely without keeping score?"),
        Reading("God is near", "Psalm 34:17-18", "The righteous cry out, and the Lord hears them; he delivers them from all their troubles. The Lord is close to the brokenhearted and saves those who are crushed in spirit.", "What pain can you name, trusting that God draws near?"),
        Reading("Make room for joy", "Psalm 16:8-9", "I keep my eyes always on the Lord. With him at my right hand, I will not be shaken. Therefore my heart is glad and my tongue rejoices; my body also will rest secure.", "Notice one small sign of goodness you can welcome today."),
        Reading("Love in action", "1 John 4:10-11", "This is love: not that we loved God, but that he loved us and sent his Son as an atoning sacrifice for our sins. Dear friends, since God so loved us, we also ought to love one another.", "How might received love shape the way you treat someone today?"),
        Reading("A hope that holds", "Romans 15:13", "May the God of hope fill you with all joy and peace as you trust in him, so that you may overflow with hope by the power of the Holy Spirit.", "What would you ask God to fill you with as you begin this day?"),
    )

    val entries: List<FollowerPlanDay> = readings.mapIndexed { index, reading ->
        val day = index + 1
        FollowerPlanDay(day, "follower_morning_%02d".format(day), reading.title, reading.ref, reading.text, reading.prompt)
    }

    fun byDay(dayNumber: Int): FollowerPlanDay? = entries.firstOrNull { it.dayNumber == dayNumber }
}
