package com.example.data.local

import com.example.data.firebase.BhajanTrack
import com.example.data.firebase.PathshalaLesson
import com.example.data.firebase.QuizQuestion
import com.example.data.firebase.SpiritualReel
import com.example.data.firebase.SuvicharItem
import com.example.data.firebase.TambolaTerm

data class MantraOption(
    val displayTitle: String,
    val subtitle: String,
    val meaning: String
)

object SeedData {

    val mantras = listOf(
        MantraOption(
            displayTitle = "णमो अरिहंताणं · नमो अरिहंताणं",
            subtitle = "Navkar First Pada",
            meaning = "I bow to the Arihantas — the enlightened conquerors of inner passions."
        ),
        MantraOption(
            displayTitle = "णमो सिद्धाणं · नमो सिद्धाणं",
            subtitle = "Navkar Second Pada",
            meaning = "I bow to the Siddhas — the liberated souls free from all karma."
        ),
        MantraOption(
            displayTitle = "णमो आयरियाणं · णमो उवज्झायाणं",
            subtitle = "Navkar Third & Fourth Pada",
            meaning = "I bow to the Acharyas and Upadhyayas, spiritual preceptors and teachers."
        ),
        MantraOption(
            displayTitle = "णमो लोए सव्व साहूणं",
            subtitle = "Navkar Fifth Pada",
            meaning = "I bow to all saints and ascetics across the universe."
        ),
        MantraOption(
            displayTitle = "ॐ ह्रीं अर्हं नमः",
            subtitle = "Arham Dhyan Mantra",
            meaning = "Salutations to the pure, radiant supreme soul (Arham)."
        ),
        MantraOption(
            displayTitle = "मिच्छामि दुक्कडं · क्षमा धर्मः",
            subtitle = "Forgiveness & Peace",
            meaning = "May all my faults and hurts caused knowingly or unknowingly be forgiven."
        )
    )

    val pathshalaCategories = listOf(
        "All", "Tattva", "Tirthankaras", "Vrat", "Granth", "Stories", "Glossary"
    )

    val suvicharList = listOf(
        SuvicharItem(
            id = "seed_suv_1",
            hindiText = "अहिंसा सबसे बड़ा धर्म है",
            englishText = "Non-violence is the highest religion.",
            author = "Bhagwan Mahavira"
        ),
        SuvicharItem(
            id = "seed_suv_2",
            hindiText = "सभी जीव परस्पर उपकारी हैं — परस्परोपग्रहो जीवानाम्",
            englishText = "All souls exist to render service to one another.",
            author = "Tattvartha Sutra (Acharya Umaswati)"
        ),
        SuvicharItem(
            id = "seed_suv_3",
            hindiText = "स्वयं पर विजय पाना लाखों शत्रुओं पर विजय पाने से श्रेष्ठ है",
            englishText = "Conquering one's own self is greater than conquering a million foes.",
            author = "Bhagwan Mahavira"
        ),
        SuvicharItem(
            id = "seed_suv_4",
            hindiText = "क्षमा वीरस्य भूषणम् — क्षमा वीरों का आभूषण है",
            englishText = "Forgiveness is the true ornament of the brave.",
            author = "Jain Agama Wisdom"
        ),
        SuvicharItem(
            id = "seed_suv_5",
            hindiText = "अनेकांतवाद सत्य के अनेक पहलुओं को सम्मान देने की कला है",
            englishText = "Anekantavada is the art of respecting the many facets of truth.",
            author = "Acharya Kundakunda"
        ),
        SuvicharItem(
            id = "seed_suv_6",
            hindiText = "अपरिग्रह से मन हल्का और आत्मा निर्मल होती है",
            englishText = "Non-possessiveness lightens the mind and purifies the soul.",
            author = "Bhagwan Parshvanath"
        ),
        SuvicharItem(
            id = "seed_suv_7",
            hindiText = "जियो और जीने दो — यही जैन दर्शन का सार है",
            englishText = "Live and let live — this is the living essence of Jain philosophy.",
            author = "Bhagwan Mahavira"
        ),
        SuvicharItem(
            id = "seed_suv_8",
            hindiText = "सम्यक दर्शन, सम्यक ज्ञान और सम्यक चारित्र ही मोक्ष मार्ग है",
            englishText = "Right Faith, Right Knowledge, and Right Conduct together form the path to liberation.",
            author = "Tattvartha Sutra 1.1"
        )
    )

    val lessonsList = listOf(
        PathshalaLesson(
            id = "seed_lesson_1",
            category = "Tattva",
            titleEn = "Nav Tattva — Nine Fundamental Truths",
            titleHi = "नव तत्त्व — जैन दर्शन के नौ मूल आधार",
            shloka = "जीवाजीवास्रवबन्धसंवरनिर्जरामोक्षास्तत्त्वम्",
            summary = "Understand the nine pillars of reality: Jiva, Ajiva, Punya, Papa, Asrava, Bandha, Samvara, Nirjara, and Moksha.",
            content = "In Jain philosophy, understanding the Tattvas awakens Right Faith (Samyak Darshan). The soul (Jiva) is conscious and eternal, while non-living matter (Ajiva) includes space, time, and karma particles.\n\nThrough actions of mind, speech, and body, karmic matter flows in (Asrava) and binds to the soul (Bandha). Wholesome deeds bring Punya and harmful ones bring Papa.\n\nBy practicing awareness and vows, we stop new karmic inflow (Samvara), shed accumulated karma through austerity and equanimity (Nirjara), and ultimately attain complete liberation (Moksha).",
            readMinutes = 4L
        ),
        PathshalaLesson(
            id = "seed_lesson_2",
            category = "Tattva",
            titleEn = "Ratnatraya — The Three Jewels",
            titleHi = "रत्नत्रय — सम्यक दर्शन, ज्ञान और चारित्र",
            shloka = "सम्यग्दर्शनज्ञानचारित्राणि मोक्षमार्गः",
            summary = "The opening sutra of Tattvartha Sutra reveals how faith, wisdom, and conduct unite to free the soul.",
            content = "Just as medicine requires trust in the healer, understanding of the prescription, and actually taking the remedy, spiritual liberation requires all three jewels together:\n\n1. Samyak Darshan (Right Vision): Clear, unshakable perception of the true nature of the soul.\n2. Samyak Jnana (Right Knowledge): Accurate comprehension free from doubt or distortion.\n3. Samyak Charitra (Right Conduct): Living peacefully with compassion, restraint, and equanimity.",
            readMinutes = 3L
        ),
        PathshalaLesson(
            id = "seed_lesson_3",
            category = "Tirthankaras",
            titleEn = "Bhagwan Rishabhdev (Adinath)",
            titleHi = "भगवान ऋषभदेव — प्रथम तीर्थंकर",
            shloka = "ॐ ह्रीं श्री वृषभनाथ जिनेन्द्राय नमः",
            summary = "The first Tirthankara who taught civilization the six arts (Asi, Masi, Krishi, Vidya, Vanijya, Shilpa) before renouncing.",
            content = "Bhagwan Rishabhdev, born in Ayodhya to King Nabhi and Queen Marudevi, guided humanity at the dawn of the Karma-Bhumi era. He taught his daughters Brahmi and Sundari the script and numerals.\n\nWitnessing the impermanence of life during Nilanjana's dance, he embraced monkhood, attained Kevala Jnana under a banyan tree, and attained Nirvana at Mount Ashtapada (Kailash). His emblem is the Bull (Vrishabha).",
            readMinutes = 4L
        ),
        PathshalaLesson(
            id = "seed_lesson_4",
            category = "Tirthankaras",
            titleEn = "Bhagwan Mahavira — 24th Tirthankara",
            titleHi = "भगवान महावीर — चौबीसवें तीर्थंकर",
            shloka = "अहिंसा परमो धर्मः · जिओ और जीने दो",
            summary = "The fearless apostle of Ahimsa, Anekantavada, and Aparigraha whose teachings illuminate the modern world.",
            content = "Born as Prince Vardhamana in Kundagrama to King Siddhartha and Queen Trishala, Bhagwan Mahavira renounced royal luxury at age thirty. For twelve and a half years, he practiced intense meditation and equanimity amidst every trial.\n\nAfter attaining omniscience (Kevala Jnana) on the banks of the Rijupalika river, he reorganized the four-fold Sangha (monks, nuns, laymen, and laywomen) and attained Nirvana at Pavapuri on Diwali night.",
            readMinutes = 4L
        ),
        PathshalaLesson(
            id = "seed_lesson_5",
            category = "Vrat",
            titleEn = "Panch Anuvrata — Five Vows for Householders",
            titleHi = "पंच अणुव्रत — श्रावक के पाँच महाव्रत",
            shloka = "अहिंसा सत्यमस्तेयं ब्रह्मचर्यमपरिग्रहः",
            summary = "Practical daily commitments of non-violence, truthfulness, non-stealing, purity, and non-possessiveness.",
            content = "Jainism offers householders five gentle yet transformative daily vows (Anuvratas):\n\n• Ahimsa: Avoiding intentional harm in thought, word, and action.\n• Satya: Speaking truth kindly and honestly.\n• Asteya: Never taking what is not freely given.\n• Brahmacharya: Practicing fidelity, modesty, and sensual restraint.\n• Aparigraha: Limiting possessions and sharing surplus with gratitude.",
            readMinutes = 3L
        ),
        PathshalaLesson(
            id = "seed_lesson_6",
            category = "Vrat",
            titleEn = "Samayik — 48 Minutes of Equanimity",
            titleHi = "सामायिक — समता भाव की साधना",
            shloka = "करेमि भंते सामाइयं सावज्जं जोगं पच्चक्खामि",
            summary = "How a single muhurta (48 minutes) of calm contemplation transforms stress into serene balance.",
            content = "Samayik means resting in equanimity (Sama-bhava), temporarily stepping away from worldly worries, likes, and dislikes for 48 minutes.\n\nDuring Samayik, a practitioner sits peacefully, recites Navkar Mantra, reads scriptures, or meditates on universal friendship (Maitri), becoming like a serene monk in spirit for that sacred window of time.",
            readMinutes = 3L
        ),
        PathshalaLesson(
            id = "seed_lesson_7",
            category = "Granth",
            titleEn = "Tattvartha Sutra — Moksha Shastra",
            titleHi = "तत्त्वार्थ सूत्र — मोक्ष शास्त्र",
            shloka = "परस्परोपग्रहो जीवानाम्",
            summary = "Revered by all Jain traditions, Acharya Umaswati's 10-chapter Sanskrit treatise summarizes Jain metaphysics.",
            content = "Composed around the 2nd century CE by Acharya Umaswati, the Tattvartha Sutra is universally revered across Digambara and Shvetambara traditions.\n\nIn 350 concise aphorisms across ten chapters, it presents epistemology, cosmology, karma theory, ethics, and the final state of liberation with remarkable clarity and scientific elegance.",
            readMinutes = 4L
        ),
        PathshalaLesson(
            id = "seed_lesson_8",
            category = "Granth",
            titleEn = "Bhaktamar Stotra — 48 Sacred Verses",
            titleHi = "भक्तामर स्तोत्र — आचार्य मानतुंग विरचित",
            shloka = "भक्तामर-प्रणत-मौलि-मणि-प्रभाणा...",
            summary = "The beloved Sanskrit hymn in praise of Bhagwan Adinath, famed for its poetic beauty and healing devotion.",
            content = "Composed by Acharya Manatunga in the Vasanta-tilaka meter, Bhaktamar Stotra opens with the luminous image of celestial crowns bowing at the lotus feet of Bhagwan Rishabhdev.\n\nEach verse invokes fearless devotion, inner peace, and reverence for the pure qualities of the Jina rather than asking for worldly favors.",
            readMinutes = 3L
        ),
        PathshalaLesson(
            id = "seed_lesson_9",
            category = "Stories",
            titleEn = "Chandakaushik — Compassion Melts Anger",
            titleHi = "चंडकौशिक सर्प — करुणा से क्रोध की विजय",
            shloka = "बुज्झह बुज्झह चंडकोसिया",
            summary = "How Bhagwan Mahavira's unwavering love transformed a fierce cobra into a peaceful being.",
            content = "While meditating in a forest inhabited by the dreaded cobra Chandakaushik, Bhagwan Mahavira remained completely calm even when the angry serpent struck his foot.\n\nInstead of fear or hatred, Mahavira radiated pure compassion and softly said, 'Awaken, awaken, O Chandakaushik!' Remembering his past life and feeling unconditional love for the first time, the serpent shed his lifelong rage and embraced complete non-violence.",
            readMinutes = 3L
        ),
        PathshalaLesson(
            id = "seed_lesson_10",
            category = "Stories",
            titleEn = "The Elephant & The Six Friends (Anekantavada)",
            titleHi = "अनेकांतवाद — हाथी और छह मित्रों की कथा",
            shloka = "स्याद्वाद — अनेक दृष्टिकोणों का समन्वय",
            summary = "A timeless parable illustrating why humility and multiple perspectives bring us closer to whole truth.",
            content = "Six friends entered a dark room with an elephant. One touched the trunk and called it a pillar; another felt the ear and called it a fan; a third held the tail and called it a rope.\n\nEach was partly right from their angle yet wrong in claiming the whole truth. Anekantavada reminds us to listen with empathy: reality has infinite dimensions.",
            readMinutes = 2L
        ),
        PathshalaLesson(
            id = "seed_lesson_11",
            category = "Glossary",
            titleEn = "Panch Parameshthi — Five Supreme Beings",
            titleHi = "पंच परमेष्ठी — नवकार के पाँच आराध्य",
            shloka = "अरिहंत, सिद्ध, आचार्य, उपाध्याय, साधु",
            summary = "Quick glossary of the five revered spiritual ideals honored in the Namokar Maha Mantra.",
            content = "• Arihant: Enlightened beings who have conquered inner enemies (anger, pride, deceit, greed) and guide humanity.\n• Siddha: Pure liberated souls dwelling at the apex of the universe in infinite bliss.\n• Acharya: Spiritual head of the monastic order who guides discipline and scripture.\n• Upadhyaya: Scholar-monk who studies and teaches sacred Agamas.\n• Sadhu / Sadhvi: Monks and nuns walking the path of total renunciation.",
            readMinutes = 3L
        ),
        PathshalaLesson(
            id = "seed_lesson_12",
            category = "Glossary",
            titleEn = "Pratikraman & Micchami Dukkadam",
            titleHi = "प्रतिक्रमण और मिच्छामि दुक्कडं",
            shloka = "खामेमि सव्वे जीवा, सव्वे जीवा खमंतु मे",
            summary = "Daily self-reflection and the sacred Jain prayer of universal friendship and forgiveness.",
            content = "Pratikraman literally means 'returning back' — turning inward to review our thoughts, words, and deeds, acknowledging mistakes honestly, and resolving to grow kinder.\n\nIts crowning prayer declares: 'I forgive all living beings, may all living beings forgive me. I have friendship with all and enmity with none.'",
            readMinutes = 2L
        )
    )

    val bhajansList = listOf(
        BhajanTrack(
            id = "seed_bhajan_1",
            title = "Navkar Maha Mantra",
            titleHi = "णमोकार महामंत्र",
            artist = "Sacred Jain Chanting",
            durationSeconds = 95L,
            audioUri = "",
            lyricsHi = "णमो अरिहंताणं।\nणमो सिद्धाणं।\nणमो आयरियाणं।\nणमो उवज्झायाणं।\nणमो लोए सव्व साहूणं।\nएसो पंच णमोक्कारो, सव्व पावप्पणासणो।\nमंगलाणं च सव्वेसिं, पढमं हवइ मंगलं॥",
            lyricsEn = "I bow to the Arihantas (Enlightened Souls).\nI bow to the Siddhas (Liberated Souls).\nI bow to the Acharyas (Spiritual Leaders).\nI bow to the Upadhyayas (Scriptural Teachers).\nI bow to all Sadhus in the universe.\nThis five-fold salutation destroys all negativity and is the foremost auspicious blessing."
        ),
        BhajanTrack(
            id = "seed_bhajan_2",
            title = "Meri Bhavna",
            titleHi = "मेरी भावना",
            artist = "Pt. Jugal Kishore Mukhtar",
            durationSeconds = 120L,
            audioUri = "",
            lyricsHi = "जिसने राग द्वेष कामादिक जीते सब जग जान लिया।\nसब जीवों को मोक्ष मार्ग का निस्पृह हो उपदेश दिया।\nबुद्ध वीर जिन हरि हर ब्रह्मा या उसको स्वाधीन कहो।\nभक्ति भाव से प्रेरित हो यह चित्त उसी में लीन रहो॥\nमैत्री भाव जगत में मेरा, सब जीवों से नित्य रहे।\nदीन दुखी जीवों पर मेरे, उर से करुणा स्रोत बहे॥",
            lyricsEn = "To the One who conquered attachment and aversion and revealed the path of liberation to all beings—may my heart stay immersed in devotion.\nMay universal friendship flow from me toward every living being, and may a fountain of compassion arise for those in suffering."
        ),
        BhajanTrack(
            id = "seed_bhajan_3",
            title = "Bhaktamar Stotra (Opening)",
            titleHi = "भक्तामर स्तोत्र (प्रथम छंद)",
            artist = "Acharya Manatunga",
            durationSeconds = 110L,
            audioUri = "",
            lyricsHi = "भक्तामर-प्रणत-मौलि-मणि-प्रभाणा-\nमुद्योतकं दलित-पाप-तमो-वितानम्।\nसम्यक्-प्रणम्य जिन-पाद-युगं युगादा-\nवालम्बनं भव-जले पततां जनानाम्॥",
            lyricsEn = "Bowing with pure devotion at the radiant lotus feet of Bhagwan Adinath—which illuminate the jeweled crowns of celestial beings, dispel the darkness of karma, and serve as a refuge for souls crossing the ocean of worldly existence."
        ),
        BhajanTrack(
            id = "seed_bhajan_4",
            title = "Kshamavani — Universal Forgiveness",
            titleHi = "क्षमावाणी प्रार्थना",
            artist = "Traditional Jin Vani",
            durationSeconds = 80L,
            audioUri = "",
            lyricsHi = "खामेमि सव्वे जीवा, सव्वे जीवा खमंतु मे।\nमित्ती मे सव्व भूएसु, वेरं मज्झं न केणइ॥\nमिच्छामि दुक्कडं — मन, वचन, काया से हुई भूलों के लिए क्षमा याचना।",
            lyricsEn = "I grant forgiveness to all living beings, and may all living beings forgive me.\nMy friendship is with all creatures of the universe; I hold enmity toward none.\nMicchami Dukkadam."
        )
    )

    val reelsList = listOf(
        SpiritualReel(
            id = "seed_reel_1",
            title = "Ahimsa Parmo Dharma",
            titleHi = "अहिंसा परमो धर्मः",
            subtitle = "Compassion in Every Breath",
            caption = "True Ahimsa begins in our thoughts and words before our actions. Pause today to speak gently, tread lightly, and honor every spark of life.",
            themeIndex = 0L,
            likesCount = 248L
        ),
        SpiritualReel(
            id = "seed_reel_2",
            title = "Power of Navkar Mantra",
            titleHi = "णमोकार महामंत्र का रहस्य",
            subtitle = "Bowing to Qualities, Not Names",
            caption = "The Navkar Mantra does not ask for worldly favors—it bows to pure enlightened virtues, reminding us that the same supreme potential shines within our own soul.",
            themeIndex = 1L,
            likesCount = 316L
        ),
        SpiritualReel(
            id = "seed_reel_3",
            title = "Anekantavada",
            titleHi = "अनेकांतवाद — सम्यक दृष्टि",
            subtitle = "Seeing Beyond One Viewpoint",
            caption = "Before reacting in disagreement, remember Syadvada: 'Perhaps, from another perspective, this too holds a grain of truth.' Humility dissolves conflict.",
            themeIndex = 2L,
            likesCount = 194L
        ),
        SpiritualReel(
            id = "seed_reel_4",
            title = "Aparigraha — Joy of Less",
            titleHi = "अपरिग्रह — संतोष का आनंद",
            subtitle = "Freedom from Clinging",
            caption = "We suffer not from lacking things, but from clinging to them. When we simplify our desires and share generously, our heart experiences effortless peace.",
            themeIndex = 3L,
            likesCount = 275L
        ),
        SpiritualReel(
            id = "seed_reel_5",
            title = "Micchami Dukkadam",
            titleHi = "मिच्छामि दुक्कडं",
            subtitle = "Letting Go with Grace",
            caption = "Forgiveness is a gift you give your own soul. Release old resentments today—'Mitti me savva bhuesu, veram majjham na kenai.'",
            themeIndex = 4L,
            likesCount = 412L
        )
    )

    val quizQuestionsList = listOf(
        QuizQuestion(
            id = "seed_quiz_1",
            questionEn = "How many Tirthankaras appear in each half-cycle of time according to Jainism?",
            questionHi = "जैन धर्म के अनुसार प्रत्येक कालचक्र अर्ध में कितने तीर्थंकर होते हैं?",
            optionA = "12",
            optionB = "24",
            optionC = "36",
            optionD = "108",
            correctIndex = 1L,
            explanation = "There are 24 Tirthankaras in each Avasarpini (descending) and Utsarpini (ascending) half-cycle, from Rishabhdev to Mahavira."
        ),
        QuizQuestion(
            id = "seed_quiz_2",
            questionEn = "Who is honored in the very first line (pada) of the Navkar Maha Mantra?",
            questionHi = "णमोकार महामंत्र के प्रथम पद में किन्हें नमस्कार किया जाता है?",
            optionA = "Siddhas",
            optionB = "Acharyas",
            optionC = "Arihantas",
            optionD = "Sadhus",
            correctIndex = 2L,
            explanation = "The first pada 'Namo Arihantanam' bows to the Arihantas, the living enlightened souls who teach the path of liberation."
        ),
        QuizQuestion(
            id = "seed_quiz_3",
            questionEn = "What does the core Jain principle 'Anekantavada' mean?",
            questionHi = "जैन दर्शन के प्रमुख सिद्धांत 'अनेकांतवाद' का क्या अर्थ है?",
            optionA = "Complete fasting",
            optionB = "Non-absolutism / Many-sided reality",
            optionC = "Temple architecture",
            optionD = "Cycle of seasons",
            correctIndex = 1L,
            explanation = "Anekantavada teaches that truth and reality are complex and have multiple valid viewpoints."
        ),
        QuizQuestion(
            id = "seed_quiz_4",
            questionEn = "Which sacred scripture is also known as 'Moksha Shastra'?",
            questionHi = "किस प्रसिद्ध जैन ग्रंथ को 'मोक्ष शास्त्र' भी कहा जाता है?",
            optionA = "Tattvartha Sutra",
            optionB = "Kalpa Sutra",
            optionC = "Bhaktamar Stotra",
            optionD = "Samayasara",
            correctIndex = 0L,
            explanation = "Acharya Umaswati's Tattvartha Sutra is lovingly revered as Moksha Shastra by both Digambara and Shvetambara traditions."
        ),
        QuizQuestion(
            id = "seed_quiz_5",
            questionEn = "What is the standard duration of one Samayik (meditation in equanimity)?",
            questionHi = "एक सामायिक (समता साधना) की मानक अवधि कितनी होती है?",
            optionA = "15 minutes",
            optionB = "30 minutes",
            optionC = "48 minutes (1 Muhurta)",
            optionD = "90 minutes",
            correctIndex = 2L,
            explanation = "One Samayik lasts for one Muhurta, which equals 48 minutes of serene equanimity."
        ),
        QuizQuestion(
            id = "seed_quiz_6",
            questionEn = "Who was the 23rd Tirthankara of the current era?",
            questionHi = "वर्तमान कालचक्र के 23वें तीर्थंकर कौन थे?",
            optionA = "Bhagwan Shantinath",
            optionB = "Bhagwan Parshvanath",
            optionC = "Bhagwan Neminath",
            optionD = "Bhagwan Mahavira",
            correctIndex = 1L,
            explanation = "Bhagwan Parshvanath was the 23rd Tirthankara, whose emblem is the serpent (Sarpa) and who attained Nirvana at Sammed Shikharji."
        ),
        QuizQuestion(
            id = "seed_quiz_7",
            questionEn = "What is the meaning of 'Aparigraha' among the five Jain vows?",
            questionHi = "पंच महाव्रतों में 'अपरिग्रह' का क्या अर्थ है?",
            optionA = "Truthfulness",
            optionB = "Non-possessiveness / Non-attachment",
            optionC = "Non-stealing",
            optionD = "Celibacy",
            correctIndex = 1L,
            explanation = "Aparigraha encourages limiting possessions and cultivating inner detachment from material wealth."
        ),
        QuizQuestion(
            id = "seed_quiz_8",
            questionEn = "Which sacred Tirtha is the Nirvana Bhoomi of 20 Tirthankaras?",
            questionHi = "किस पावन तीर्थ क्षेत्र से 20 तीर्थंकरों ने मोक्ष प्राप्त किया?",
            optionA = "Girnarji",
            optionB = "Pavapuri",
            optionC = "Sammed Shikharji",
            optionD = "Palitana",
            correctIndex = 2L,
            explanation = "Shri Sammed Shikharji in Jharkhand is the supreme pilgrimage peak where 20 of the 24 Tirthankaras attained Nirvana."
        ),
        QuizQuestion(
            id = "seed_quiz_9",
            questionEn = "What are the 'Ratnatraya' (Three Jewels) of Jainism?",
            questionHi = "जैन धर्म के 'रत्नत्रय' (तीन रत्न) कौन-से हैं?",
            optionA = "Gold, Silver, Lotus",
            optionB = "Right Faith, Right Knowledge, Right Conduct",
            optionC = "Mind, Speech, Body",
            optionD = "Fasting, Charity, Pilgrimage",
            correctIndex = 1L,
            explanation = "Samyak Darshan (Right Faith), Samyak Jnana (Right Knowledge), and Samyak Charitra (Right Conduct) constitute the Ratnatraya."
        ),
        QuizQuestion(
            id = "seed_quiz_10",
            questionEn = "Who composed the revered Bhaktamar Stotra?",
            questionHi = "सुप्रसिद्ध भक्तामर स्तोत्र की रचना किस आचार्य ने की थी?",
            optionA = "Acharya Kundakunda",
            optionB = "Acharya Manatunga",
            optionC = "Acharya Hemachandra",
            optionD = "Acharya Bhadrabahu",
            correctIndex = 1L,
            explanation = "Acharya Manatunga composed the 48-verse Bhaktamar Stotra in devotion to Bhagwan Adinath."
        ),
        QuizQuestion(
            id = "seed_quiz_11",
            questionEn = "How many beads are traditionally counted in one complete Jain Jap Mala?",
            questionHi = "एक पूर्ण जैन जप माला में कितने मनके होते हैं?",
            optionA = "54",
            optionB = "64",
            optionC = "108",
            optionD = "128",
            correctIndex = 2L,
            explanation = "108 represents the combined sacred qualities of the Panch Parameshthi (12 + 8 + 36 + 25 + 27 = 108 virtues)."
        ),
        QuizQuestion(
            id = "seed_quiz_12",
            questionEn = "What does the Jain greeting 'Micchami Dukkadam' express?",
            questionHi = "'मिच्छामि दुक्कडं' किस पावन भाव को प्रकट करता है?",
            optionA = "Seeking forgiveness for any harm caused",
            optionB = "Wishing financial prosperity",
            optionC = "Beginning a fast",
            optionD = "Celebrating sunrise",
            correctIndex = 0L,
            explanation = "Micchami Dukkadam means 'May all the faults and hurts I have caused become fruitless and be forgiven.'"
        )
    )

    val tambolaTermsList = listOf(
        TambolaTerm(id = "seed_term_1", term = "Daya", termHi = "दया", meaning = "Tender compassion and empathy toward all living beings"),
        TambolaTerm(id = "seed_term_2", term = "Acharya", termHi = "आचार्य", meaning = "Supreme spiritual head of the Jain monastic order"),
        TambolaTerm(id = "seed_term_3", term = "Samayik", termHi = "सामायिक", meaning = "48-minute meditative practice of serene equanimity"),
        TambolaTerm(id = "seed_term_4", term = "Bandh", termHi = "बंध", meaning = "Binding of karmic particles to the soul through passions"),
        TambolaTerm(id = "seed_term_5", term = "Shantinath", termHi = "शांतिनाथ", meaning = "16th Tirthankara, embodiment of universal peace"),
        TambolaTerm(id = "seed_term_6", term = "Pratikraman", termHi = "प्रतिक्रमण", meaning = "Introspective daily repentance and turning back to purity"),
        TambolaTerm(id = "seed_term_7", term = "Brahmacharya", termHi = "ब्रह्मचर्य", meaning = "Vow of purity, self-restraint, and abiding in the soul"),
        TambolaTerm(id = "seed_term_8", term = "Maitri", termHi = "मैत्री", meaning = "Unconditional friendship with every creature in the cosmos"),
        TambolaTerm(id = "seed_term_9", term = "Siddha", termHi = "सिद्ध", meaning = "Pure liberated soul residing in eternal infinite bliss"),
        TambolaTerm(id = "seed_term_10", term = "Ratnatraya", termHi = "रत्नत्रय", meaning = "Three Jewels: Right Faith, Right Knowledge, Right Conduct"),
        TambolaTerm(id = "seed_term_11", term = "Aparigraha", termHi = "अपरिग्रह", meaning = "Vow of non-possessiveness and freedom from greed"),
        TambolaTerm(id = "seed_term_12", term = "Anekantavada", termHi = "अनेकांतवाद", meaning = "Doctrine of many-sidedness and respect for viewpoints"),
        TambolaTerm(id = "seed_term_13", term = "Chaityalaya", termHi = "चैत्यालय", meaning = "Sacred Jain temple or shrine of the Jinas"),
        TambolaTerm(id = "seed_term_14", term = "Kevala Jnana", termHi = "केवल ज्ञान", meaning = "Infinite, pure, unobstructed omniscience of the soul"),
        TambolaTerm(id = "seed_term_15", term = "Asteya", termHi = "अस्तेय", meaning = "Vow of non-stealing and complete honesty"),
        TambolaTerm(id = "seed_term_16", term = "Ahimsa", termHi = "अहिंसा", meaning = "Supreme vow of non-violence in thought, word, and deed"),
        TambolaTerm(id = "seed_term_17", term = "Arihant", termHi = "अरिहंत", meaning = "Enlightened conqueror of inner passions who teaches Dharma"),
        TambolaTerm(id = "seed_term_18", term = "Upadhyaya", termHi = "उपाध्याय", meaning = "Learned preceptor who teaches sacred Jain scriptures"),
        TambolaTerm(id = "seed_term_19", term = "Sadhu", termHi = "साधु", meaning = "Ascetic walking the path of renunciation and restraint"),
        TambolaTerm(id = "seed_term_20", term = "Moksha", termHi = "मोक्ष", meaning = "Complete liberation of the soul from the cycle of rebirth"),
        TambolaTerm(id = "seed_term_21", term = "Tirthankara", termHi = "तीर्थंकर", meaning = "Ford-maker who establishes the four-fold spiritual Sangha"),
        TambolaTerm(id = "seed_term_22", term = "Nirjara", termHi = "निर्जरा", meaning = "Shedding and dissociation of accumulated karma from the soul"),
        TambolaTerm(id = "seed_term_23", term = "Samvara", termHi = "संवर", meaning = "Stopping the inflow of new karma through mindfulness"),
        TambolaTerm(id = "seed_term_24", term = "Asrava", termHi = "आस्रव", meaning = "Inflow of karmic matter caused by activities and passions"),
        TambolaTerm(id = "seed_term_25", term = "Kshama", termHi = "क्षमा", meaning = "Supreme forgiveness, the first of the ten virtues (Das Lakshan)"),
        TambolaTerm(id = "seed_term_26", term = "Mahavira", termHi = "महावीर", meaning = "24th Tirthankara, fearless champion of Ahimsa and truth"),
        TambolaTerm(id = "seed_term_27", term = "Parshvanath", termHi = "पार्श्वनाथ", meaning = "23rd Tirthankara, revered for serene forgiveness"),
        TambolaTerm(id = "seed_term_28", term = "Rishabhdev", termHi = "ऋषभदेव", meaning = "1st Tirthankara, founder of arts and spiritual wisdom"),
        TambolaTerm(id = "seed_term_29", term = "Navkar", termHi = "णमोकार", meaning = "Supreme Jain mantra saluting the Panch Parameshthi"),
        TambolaTerm(id = "seed_term_30", term = "Syadvada", termHi = "स्याद्वाद", meaning = "Principle of conditional predication expressing multi-faceted truth")
    )
}
