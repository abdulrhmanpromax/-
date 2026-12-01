package com.example.data.db

object AdhkarSeedData {

    fun allCategoriesSeed(today: String): List<DhikrEntity> =
        morningAdhkar(today) +
            eveningAdhkar(today) +
            afterPrayerAdhkar(today) +
            sleepAdhkar(today) +
            salawatAdhkar(today) +
            jawamiDuaAdhkar(today)

    fun morningAdhkar(today: String): List<DhikrEntity> = listOf(
        DhikrEntity(
            category = DhikrCategory.MORNING.name,
            title = "آية الكرسي",
            text = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ.",
            virtue = "مَنْ قَالَهَا حِينَ يُصْبِحُ أُجِيرَ مِنَ الْجِنِّ حَتَّى يُمْسِيَ.",
            source = "سورة البقرة: ٢٥٥ • رواه الحاكم وصححه الألباني",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 1
        ),
        DhikrEntity(
            category = DhikrCategory.MORNING.name,
            title = "سورة الإخلاص والمعوّذتين",
            text = "﴿قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ﴾ — مَعَ قِرَاءَةِ سُورَتَيِ الْفَلَقِ وَالنَّاسِ.",
            virtue = "مَنْ قَالَهَا ثَلَاثَ مَرَّاتٍ حِينَ يُصْبِحُ وَحِينَ يُمْسِي كَفَتْهُ مِنْ كُلِّ شَيْءٍ.",
            source = "رواه أبو داود والترمذي",
            targetCount = 3,
            lastUpdatedDate = today,
            sortOrder = 2
        ),
        DhikrEntity(
            category = DhikrCategory.MORNING.name,
            title = "سيّد الاستغفار",
            text = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            virtue = "مَنْ قَالَهَا مِنَ النَّهَارِ مُوقِنًا بِهَا فَمَاتَ مِنْ يَوْمِهِ قَبْلَ أَنْ يُمْسِيَ فَهُوَ مِنْ أَهْلِ الْجَنَّةِ.",
            source = "صحيح البخاري",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 3
        ),
        DhikrEntity(
            category = DhikrCategory.MORNING.name,
            title = "أصبحنا وأصبح الملك لله",
            text = "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَٰذَا الْيَوْمِ وَخَيْرَ مَا بَعْدَهُ، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَٰذَا الْيَوْمِ وَشَرِّ مَا بَعْدَهُ.",
            virtue = "اسْتِفْتَاحٌ نَبَوِيٌّ لِسُؤَالِ خَيْرِ الْيَوْمِ وَالِاسْتِعَاذَةِ مِنْ شَرِّهِ.",
            source = "صحيح مسلم",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 4
        ),
        DhikrEntity(
            category = DhikrCategory.MORNING.name,
            title = "بسم الله الذي لا يضر مع اسمه شيء",
            text = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            virtue = "مَنْ قَالَهَا ثَلَاثًا إِذَا أَصْبَحَ لَمْ يَضُرَّهُ شَيْءٌ حَتَّى يُمْسِيَ.",
            source = "رواه أبو داود والترمذي",
            targetCount = 3,
            lastUpdatedDate = today,
            sortOrder = 5
        ),
        DhikrEntity(
            category = DhikrCategory.MORNING.name,
            title = "رضيت بالله ربّاً",
            text = "رَضِيتُ بِاللَّهِ رَبًّا، وَبِالْإِسْلَامِ دِينًا، وَبِمُحَمَّدٍ صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ نَبِيًّا.",
            virtue = "مَنْ قَالَهَا ثَلَاثًا حِينَ يُصْبِحُ كَانَ حَقًّا عَلَى اللَّهِ أَنْ يُرْضِيَهُ يَوْمَ الْقِيَامَةِ.",
            source = "مسند أحمد وسنن الترمذي",
            targetCount = 3,
            lastUpdatedDate = today,
            sortOrder = 6
        ),
        DhikrEntity(
            category = DhikrCategory.MORNING.name,
            title = "يا حيّ يا قيّوم برحمتك أستغيث",
            text = "يَا حَيُّ يَا قَيُّومُ بِرَحْمَتِكَ أَسْتَغِيثُ، أَصْلِحْ لِي شَأْنِي كُلَّهُ، وَلَا تَكِلْنِي إِلَىٰ نَفْسِي طَرْفَةَ عَيْنٍ.",
            virtue = "وَصِيَّةُ النَّبِيِّ ﷺ لِفَاطِمَةَ رَضِيَ اللَّهُ عَنْهَا عِنْدَ الصَّبَاحِ وَالْمَسَاءِ.",
            source = "رواه النسائي والحاكم",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 7
        ),
        DhikrEntity(
            category = DhikrCategory.MORNING.name,
            title = "حسبي الله لا إله إلا هو",
            text = "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ ۖ عَلَيْهِ تَوَكَّلْتُ ۖ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            virtue = "مَنْ قَالَهَا سَبْعَ مَرَّاتٍ كَفَاهُ اللَّهُ مَا أَهَمَّهُ مِنْ أَمْرِ الدُّنْيَا وَالْآخِرَةِ.",
            source = "رواه أبو داود",
            targetCount = 7,
            lastUpdatedDate = today,
            sortOrder = 8
        ),
        DhikrEntity(
            category = DhikrCategory.MORNING.name,
            title = "سبحان الله وبحمده عدد خلقه",
            text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، عَدَدَ خَلْقِهِ، وَرِضَا نَفْسِهِ، وَزِنَةَ عَرْشِهِ، وَمِدَادَ كَلِمَاتِهِ.",
            virtue = "كَلِمَاتٌ مُبَارَكَاتٌ تَزِنُ الذِّكْرَ الْمُتَوَاصِلَ مُنْذُ الصَّبَاحِ.",
            source = "صحيح مسلم",
            targetCount = 3,
            lastUpdatedDate = today,
            sortOrder = 9
        ),
        DhikrEntity(
            category = DhikrCategory.MORNING.name,
            title = "الصلاة على النبي ﷺ صباحاً",
            text = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَىٰ نَبِيِّنَا مُحَمَّدٍ.",
            virtue = "مَنْ صَلَّىٰ عَلَيَّ حِينَ يُصْبِحُ عَشْرًا وَحِينَ يُمْسِي عَشْرًا أَدْرَكَتْهُ شَفَاعَتِي يَوْمَ الْقِيَامَةِ.",
            source = "رواه الطبراني وحسنه الألباني",
            targetCount = 10,
            lastUpdatedDate = today,
            sortOrder = 10
        )
    )

    fun eveningAdhkar(today: String): List<DhikrEntity> = listOf(
        DhikrEntity(
            category = DhikrCategory.EVENING.name,
            title = "آية الكرسي",
            text = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَن ذَا الَّذِي يَشْفَعُ عِندَهُ إِلَّا بِإِذْنِهِ ۚ يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِّنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ.",
            virtue = "مَنْ قَالَهَا حِينَ يُمْسِي أُجِيرَ مِنَ الْجِنِّ حَتَّى يُصْبِحَ.",
            source = "سورة البقرة: ٢٥٥",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 1
        ),
        DhikrEntity(
            category = DhikrCategory.EVENING.name,
            title = "سورة الإخلاص والمعوّذتين",
            text = "﴿قُلْ هُوَ اللَّهُ أَحَدٌ ۝ اللَّهُ الصَّمَدُ ۝ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝ وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ﴾ — مَعَ قِرَاءَةِ سُورَتَيِ الْفَلَقِ وَالنَّاسِ.",
            virtue = "مَنْ قَالَهَا ثَلَاثًا حِينَ يُمْسِي كَفَتْهُ مِنْ كُلِّ شَيْءٍ.",
            source = "رواه أبو داود والترمذي",
            targetCount = 3,
            lastUpdatedDate = today,
            sortOrder = 2
        ),
        DhikrEntity(
            category = DhikrCategory.EVENING.name,
            title = "أمسينا وأمسى الملك لله",
            text = "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ، لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ، رَبِّ أَسْأَلُكَ خَيْرَ مَا فِي هَٰذِهِ اللَّيْلَةِ وَخَيْرَ مَا بَعْدَهَا، وَأَعُوذُ بِكَ مِنْ شَرِّ مَا فِي هَٰذِهِ اللَّيْلَةِ وَشَرِّ مَا بَعْدَهَا.",
            virtue = "تَحْصِينُ الْمَسَاءِ وَطَلَبُ خَيْرِ اللَّيْلَةِ وَالْعَافِيَةِ.",
            source = "صحيح مسلم",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 3
        ),
        DhikrEntity(
            category = DhikrCategory.EVENING.name,
            title = "سيّد الاستغفار",
            text = "اللَّهُمَّ أَنْتَ رَبِّي لَا إِلَٰهَ إِلَّا أَنْتَ، خَلَقْتَنِي وَأَنَا عَبْدُكَ، وَأَنَا عَلَىٰ عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوءُ بِذَنْبِي فَاغْفِرْ لِي فَإِنَّهُ لَا يَغْفِرُ الذُّنُوبَ إِلَّا أَنْتَ.",
            virtue = "مَنْ قَالَهَا مِنَ اللَّيْلِ مُوقِنًا بِهَا فَمَاتَ قَبْلَ أَنْ يُصْبِحَ فَهُوَ مِنْ أَهْلِ الْجَنَّةِ.",
            source = "صحيح البخاري",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 4
        ),
        DhikrEntity(
            category = DhikrCategory.EVENING.name,
            title = "أعوذ بكلمات الله التامات",
            text = "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ.",
            virtue = "مَنْ قَالَهَا حِينَ يُمْسِي ثَلَاثًا لَمْ تَضُرَّهُ حُمَةٌ تِلْكَ اللَّيْلَةَ.",
            source = "صحيح مسلم وسنن الترمذي",
            targetCount = 3,
            lastUpdatedDate = today,
            sortOrder = 5
        ),
        DhikrEntity(
            category = DhikrCategory.EVENING.name,
            title = "بسم الله الذي لا يضر مع اسمه شيء",
            text = "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيعُ الْعَلِيمُ.",
            virtue = "حِفْظٌ وَوِقَايَةٌ بِإِذْنِ اللَّهِ حَتَّى الصَّبَاحِ.",
            source = "رواه أبو داود والترمذي",
            targetCount = 3,
            lastUpdatedDate = today,
            sortOrder = 6
        ),
        DhikrEntity(
            category = DhikrCategory.EVENING.name,
            title = "اللهم بك أمسينا",
            text = "اللَّهُمَّ بِكَ أَمْسَيْنَا، وَبِكَ أَصْبَحْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوتُ، وَإِلَيْكَ الْمَصِيرُ.",
            virtue = "تَجْدِيدُ التَّوَكُّلِ وَتَفْوِيضُ الْأَمْرِ إِلَى اللَّهِ عِنْدَ الْمَسَاءِ.",
            source = "رواه الترمذي وأبو داود",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 7
        ),
        DhikrEntity(
            category = DhikrCategory.EVENING.name,
            title = "حسبي الله لا إله إلا هو",
            text = "حَسْبِيَ اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ ۖ عَلَيْهِ تَوَكَّلْتُ ۖ وَهُوَ رَبُّ الْعَرْشِ الْعَظِيمِ.",
            virtue = "كَفَاهُ اللَّهُ مَا أَهَمَّهُ مِنْ أَمْرِ الدُّنْيَا وَالْآخِرَةِ.",
            source = "رواه أبو داود",
            targetCount = 7,
            lastUpdatedDate = today,
            sortOrder = 8
        ),
        DhikrEntity(
            category = DhikrCategory.EVENING.name,
            title = "الصلاة على النبي ﷺ مساءً",
            text = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَىٰ نَبِيِّنَا مُحَمَّدٍ.",
            virtue = "عَشْرُ صَلَوَاتٍ مَسَاءً سَبَبٌ لِنَيْلِ شَفَاعَةِ النَّبِيِّ ﷺ.",
            source = "رواه الطبراني",
            targetCount = 10,
            lastUpdatedDate = today,
            sortOrder = 9
        ),
        DhikrEntity(
            category = DhikrCategory.EVENING.name,
            title = "سبحان الله وبحمده",
            text = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ.",
            virtue = "كَلِمَتَانِ خَفِيفَتَانِ عَلَى اللِّسَانِ، ثَقِيلَتَانِ فِي الْمِيزَانِ، حَبِيبَتَانِ إِلَى الرَّحْمَٰنِ.",
            source = "متفق عليه",
            targetCount = 10,
            lastUpdatedDate = today,
            sortOrder = 10
        )
    )

    fun afterPrayerAdhkar(today: String): List<DhikrEntity> = listOf(
        DhikrEntity(
            category = DhikrCategory.AFTER_PRAYER.name,
            title = "الاستغفار والسلام",
            text = "أَسْتَغْفِرُ اللَّهَ، أَسْتَغْفِرُ اللَّهَ، أَسْتَغْفِرُ اللَّهَ. اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ، تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ.",
            virtue = "أَوَّلُ مَا كَانَ يَقُولُهُ النَّبِيُّ ﷺ إِذَا انْصَرَفَ مِنْ صَلَاتِهِ.",
            source = "صحيح مسلم",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 1
        ),
        DhikrEntity(
            category = DhikrCategory.AFTER_PRAYER.name,
            title = "التهليل دبر الصلاة",
            text = "لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ، اللَّهُمَّ لَا مَانِعَ لِمَا أَعْطَيْتَ، وَلَا مُعْطِيَ لِمَا مَنَعْتَ، وَلَا يَنْفَعُ ذَا الْجَدِّ مِنْكَ الْجَدُّ.",
            virtue = "تَوْحِيدٌ وَتَفْوِيضٌ كَانَ يُوَاظِبُ عَلَيْهِ النَّبِيُّ ﷺ دُبُرَ كُلِّ صَلَاةٍ مَكْتُوبَةٍ.",
            source = "متفق عليه",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 2
        ),
        DhikrEntity(
            category = DhikrCategory.AFTER_PRAYER.name,
            title = "اللهم أعنّي على ذكرك",
            text = "اللَّهُمَّ أَعِنِّي عَلَىٰ ذِكْرِكَ، وَشُكْرِكَ، وَحُسْنِ عِبَادَتِكَ.",
            virtue = "أَوْصَىٰ بِهَا النَّبِيُّ ﷺ مُعَاذَ بْنَ جَبَلٍ أَلَّا يَدَعَهَا دُبُرَ كُلِّ صَلَاةٍ.",
            source = "رواه أبو داود والنسائي",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 3
        ),
        DhikrEntity(
            category = DhikrCategory.AFTER_PRAYER.name,
            title = "آية الكرسي بعد الصلاة",
            text = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ لَّهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ...",
            virtue = "مَنْ قَرَأَ آيَةَ الْكُرْسِيِّ دُبُرَ كُلِّ صَلَاةٍ مَكْتُوبَةٍ لَمْ يَمْنَعْهُ مِنْ دُخُولِ الْجَنَّةِ إِلَّا أَنْ يَمُوتَ.",
            source = "رواه النسائي في السنن الكبرى وصححه الألباني",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 4
        ),
        DhikrEntity(
            category = DhikrCategory.AFTER_PRAYER.name,
            title = "التسبيح والتحميد والتكبير",
            text = "سُبْحَانَ اللَّهِ (٣٣) • الْحَمْدُ لِلَّهِ (٣٣) • اللَّهُ أَكْبَرُ (٣٣)، وَتَمَامُ الْمِائَةِ: لَا إِلَٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ وَهُوَ عَلَىٰ كُلِّ شَيْءٍ قَدِيرٌ.",
            virtue = "غُفِرَتْ خَطَايَاهُ وَإِنْ كَانَتْ مِثْلَ زَبَدِ الْبَحْرِ.",
            source = "صحيح مسلم",
            targetCount = 33,
            lastUpdatedDate = today,
            sortOrder = 5
        )
    )

    fun sleepAdhkar(today: String): List<DhikrEntity> = listOf(
        DhikrEntity(
            category = DhikrCategory.SLEEP.name,
            title = "باسمك اللهم أموت وأحيا",
            text = "بِاسْمِكَ اللَّهُمَّ أَمُوتُ وَأَحْيَا.",
            virtue = "كَانَ النَّبِيُّ ﷺ إِذَا أَوَىٰ إِلَىٰ فِرَاشِهِ قَالَهَا.",
            source = "صحيح البخاري",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 1
        ),
        DhikrEntity(
            category = DhikrCategory.SLEEP.name,
            title = "باسمك ربي وضعت جنبي",
            text = "بِاسْمِكَ رَبِّي وَضَعْتُ جَنْبِي، وَبِكَ أَرْفَعُهُ، فَإِنْ أَمْسَكْتَ نَفْسِي فَارْحَمْهَا، وَإِنْ أَرْسَلْتَهَا فَاحْفَظْهَا بِمَا تَحْفَظُ بِهِ عِبَادَكَ الصَّالِحِينَ.",
            virtue = "تَسْلِيمُ النَّفْسِ لِلَّهِ وَسُؤَالُ حِفْظِهِ عِنْدَ النَّوْمِ.",
            source = "متفق عليه",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 2
        ),
        DhikrEntity(
            category = DhikrCategory.SLEEP.name,
            title = "اللهم أسلمت نفسي إليك",
            text = "اللَّهُمَّ أَسْلَمْتُ نَفْسِي إِلَيْكَ، وَفَوَّضْتُ أَمْرِي إِلَيْكَ، وَوَجَّهْتُ وَجْهِي إِلَيْكَ، وَأَلْجَأْتُ ظَهْرِي إِلَيْكَ، رَغْبَةً وَرَهْبَةً إِلَيْكَ، لَا مَلْجَأَ وَلَا مَنْجَا مِنْكَ إِلَّا إِلَيْكَ، آمَنْتُ بِكِتَابِكَ الَّذِي أَنْزَلْتَ، وَبِنَبِيِّكَ الَّذِي أَرْسَلْتَ.",
            virtue = "فَإِنْ مِتَّ مِنْ لَيْلَتِكَ فَأَنْتَ عَلَى الْفِطْرَةِ، وَاجْعَلْهُنَّ آخِرَ مَا تَتَكَلَّمُ بِهِ.",
            source = "متفق عليه",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 3
        ),
        DhikrEntity(
            category = DhikrCategory.SLEEP.name,
            title = "اللهم قني عذابك",
            text = "اللَّهُمَّ قِنِي عَذَابَكَ يَوْمَ تَبْعَثُ عِبَادَكَ.",
            virtue = "كَانَ النَّبِيُّ ﷺ إِذَا أَرَادَ أَنْ يَرْقُدَ وَضَعَ يَدَهُ الْيُمْنَىٰ تَحْتَ خَدِّهِ ثُمَّ قَالَهَا ثَلَاثًا.",
            source = "رواه أبو داود والترمذي",
            targetCount = 3,
            lastUpdatedDate = today,
            sortOrder = 4
        ),
        DhikrEntity(
            category = DhikrCategory.SLEEP.name,
            title = "دعاء الاستيقاظ من النوم",
            text = "الْحَمْدُ لِلَّهِ الَّذِي أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُورُ.",
            virtue = "أَوَّلُ مَا يُقَالُ عِنْدَ الِاسْتِيقَاظِ شُكْرًا لِلَّهِ عَلَىٰ نِعْمَةِ الْحَيَاةِ.",
            source = "صحيح البخاري",
            targetCount = 1,
            lastUpdatedDate = today,
            sortOrder = 5
        )
    )

    fun salawatAdhkar(today: String): List<DhikrEntity> = listOf(
        DhikrEntity(
            category = DhikrCategory.SALAWAT.name,
            title = "الصلاة الإبراهيمية الكاملة",
            text = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَعَلَىٰ آلِ مُحَمَّدٍ، كَمَا صَلَّيْتَ عَلَىٰ إِبْرَاهِيمَ وَعَلَىٰ آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ، اللَّهُمَّ بَارِكْ عَلَىٰ مُحَمَّدٍ وَعَلَىٰ آلِ مُحَمَّدٍ، كَمَا بَارَكْتَ عَلَىٰ إِبْرَاهِيمَ وَعَلَىٰ آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ.",
            virtue = "أَكْمَلُ صِيَغِ الصَّلَاةِ عَلَى النَّبِيِّ ﷺ الَّتِي عَلَّمَهَا أَصْحَابَهُ.",
            source = "متفق عليه",
            targetCount = 10,
            lastUpdatedDate = today,
            sortOrder = 1
        ),
        DhikrEntity(
            category = DhikrCategory.SALAWAT.name,
            title = "الصيغة المختصرة الجامعة",
            text = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَىٰ نَبِيِّنَا مُحَمَّدٍ.",
            virtue = "مَنْ صَلَّىٰ عَلَيَّ صَلَاةً صَلَّى اللَّهُ عَلَيْهِ بِهَا عَشْرًا، وَحُطَّتْ عَنْهُ عَشْرُ خَطِيئَاتٍ، وَرُفِعَتْ لَهُ عَشْرُ دَرَجَاتٍ.",
            source = "صحيح مسلم وسنن النسائي",
            targetCount = 10,
            lastUpdatedDate = today,
            sortOrder = 2
        ),
        DhikrEntity(
            category = DhikrCategory.SALAWAT.name,
            title = "صيغة الأزواج والذرية",
            text = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ وَأَزْوَاجِهِ وَذُرِّيَّتِهِ، كَمَا صَلَّيْتَ عَلَىٰ آلِ إِبْرَاهِيمَ، وَبَارِكْ عَلَىٰ مُحَمَّدٍ وَأَزْوَاجِهِ وَذُرِّيَّتِهِ، كَمَا بَارَكْتَ عَلَىٰ آلِ إِبْرَاهِيمَ، إِنَّكَ حَمِيدٌ مَجِيدٌ.",
            virtue = "مِنَ الصِّيَغِ النَّبَوِيَّةِ الثَّابِتَةِ فِي الصَّحِيحَيْنِ.",
            source = "متفق عليه",
            targetCount = 10,
            lastUpdatedDate = today,
            sortOrder = 3
        ),
        DhikrEntity(
            category = DhikrCategory.SALAWAT.name,
            title = "الصلاة والسلام على رسول الله",
            text = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ عَبْدِكَ وَرَسُولِكَ، كَمَا صَلَّيْتَ عَلَىٰ إِبْرَاهِيمَ، وَبَارِكْ عَلَىٰ مُحَمَّدٍ وَعَلَىٰ آلِ مُحَمَّدٍ، كَمَا بَارَكْتَ عَلَىٰ إِبْرَاهِيمَ وَآلِ إِبْرَاهِيمَ.",
            virtue = "إِذًا تُكْفَىٰ هَمَّكَ وَيُغْفَرُ لَكَ ذَنْبُكَ.",
            source = "صحيح البخاري وسنن الترمذي",
            targetCount = 10,
            lastUpdatedDate = today,
            sortOrder = 4
        )
    )

    fun jawamiDuaAdhkar(today: String): List<DhikrEntity> = listOf(
        DhikrEntity(
            category = DhikrCategory.DUA_JAWAMI.name,
            title = "ربنا آتنا في الدنيا حسنة",
            text = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ.",
            virtue = "كَانَ أَكْثَرُ دُعَاءِ النَّبِيِّ ﷺ هَٰذِهِ الدَّعْوَةَ الْجَامِعَةَ.",
            source = "متفق عليه",
            targetCount = 3,
            lastUpdatedDate = today,
            sortOrder = 1
        ),
        DhikrEntity(
            category = DhikrCategory.DUA_JAWAMI.name,
            title = "دعاء ذي النون",
            text = "لَا إِلَٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ.",
            virtue = "فَإِنَّهُ لَمْ يَدْعُ بِهَا رَجُلٌ مُسْلِمٌ فِي شَيْءٍ قَطُّ إِلَّا اسْتَجَابَ اللَّهُ لَهُ.",
            source = "رواه الترمذي وصححه الألباني",
            targetCount = 3,
            lastUpdatedDate = today,
            sortOrder = 2
        ),
        DhikrEntity(
            category = DhikrCategory.DUA_JAWAMI.name,
            title = "يا مقلّب القلوب",
            text = "يَا مُقَلِّبَ الْقُلُوبِ ثَبِّتْ قَلْبِي عَلَىٰ دِينِكَ.",
            virtue = "أَكْثَرُ دُعَاءِ النَّبِيِّ ﷺ لِثَبَاتِ الْقَلْبِ وَالْإِيمَانِ.",
            source = "رواه الترمذي",
            targetCount = 3,
            lastUpdatedDate = today,
            sortOrder = 3
        ),
        DhikrEntity(
            category = DhikrCategory.DUA_JAWAMI.name,
            title = "اللهم إنك عفو تحب العفو",
            text = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي.",
            virtue = "دُعَاءٌ عَظِيمٌ لِسُؤَالِ الْعَفْوِ وَالْمَغْفِرَةِ فِي كُلِّ وَقْتٍ.",
            source = "رواه الترمذي وابن ماجه",
            targetCount = 3,
            lastUpdatedDate = today,
            sortOrder = 4
        ),
        DhikrEntity(
            category = DhikrCategory.DUA_JAWAMI.name,
            title = "كنز من كنوز الجنة",
            text = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ.",
            virtue = "كَنْزٌ مِنْ كُنُوزِ الْجَنَّةِ وَبَابٌ مِنْ أَبْوَابِ الْفَرَجِ وَالْإِعَانَةِ.",
            source = "متفق عليه",
            targetCount = 10,
            lastUpdatedDate = today,
            sortOrder = 5
        )
    )

    fun defaultBuiltInAndCustomReminders(): List<CustomReminderEntity> = listOf(
        CustomReminderEntity(
            systemKey = BuiltInReminderKeys.SALAWAT,
            title = "منبّه الصلاة على النبي ﷺ",
            dhikrText = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَىٰ نَبِيِّنَا مُحَمَّدٍ",
            isIntervalMode = true,
            intervalMinutes = 15,
            fridayOnly = false,
            fridayBoost = true,
            isEnabled = true,
            speakAloud = true,
            audioMode = ReminderAudioMode.ARABIC_TTS.name,
            vibrate = true,
            highPriority = true,
            createdAtMillis = 1000L
        ),
        CustomReminderEntity(
            systemKey = BuiltInReminderKeys.MORNING,
            title = "منبّه أذكار الصباح",
            dhikrText = "حَانَ وَقْتُ أَذْكَارِ الصَّبَاحِ، حَصِّنْ يَوْمَكَ بِذِكْرِ اللَّهِ",
            isIntervalMode = false,
            dailyHour = 6,
            dailyMinute = 0,
            fridayOnly = false,
            fridayBoost = false,
            isEnabled = true,
            speakAloud = true,
            audioMode = ReminderAudioMode.ARABIC_TTS.name,
            vibrate = true,
            highPriority = true,
            createdAtMillis = 2000L
        ),
        CustomReminderEntity(
            systemKey = BuiltInReminderKeys.EVENING,
            title = "منبّه أذكار المساء",
            dhikrText = "حَانَ وَقْتُ أَذْكَارِ الْمَسَاءِ، اخْتِمْ نَهَارَكَ بِالسَّكِينَةِ وَالذِّكْرِ",
            isIntervalMode = false,
            dailyHour = 17,
            dailyMinute = 0,
            fridayOnly = false,
            fridayBoost = false,
            isEnabled = true,
            speakAloud = true,
            audioMode = ReminderAudioMode.ARABIC_TTS.name,
            vibrate = true,
            highPriority = true,
            createdAtMillis = 3000L
        ),
        CustomReminderEntity(
            systemKey = BuiltInReminderKeys.SLEEP,
            title = "منبّه أذكار النوم",
            dhikrText = "لَا تَنْسَ أَذْكَارَ النَّوْمِ قَبْلَ أَنْ تَأْوِيَ إِلَىٰ فِرَاشِكَ",
            isIntervalMode = false,
            dailyHour = 22,
            dailyMinute = 0,
            fridayOnly = false,
            fridayBoost = false,
            isEnabled = true,
            speakAloud = true,
            audioMode = ReminderAudioMode.ARABIC_TTS.name,
            vibrate = false,
            highPriority = true,
            createdAtMillis = 4000L
        ),
        CustomReminderEntity(
            systemKey = BuiltInReminderKeys.FRIDAY,
            title = "سورة الكهف وسنن الجمعة",
            dhikrText = "يَوْمُ الْجُمُعَةِ: نَوِّرْ جُمُعَتَكَ بِسُورَةِ الْكَهْفِ وَأَكْثِرْ مِنَ الصَّلَاةِ عَلَى النَّبِيِّ ﷺ",
            isIntervalMode = false,
            dailyHour = 9,
            dailyMinute = 30,
            fridayOnly = true,
            fridayBoost = false,
            isEnabled = true,
            speakAloud = true,
            audioMode = ReminderAudioMode.ARABIC_TTS.name,
            vibrate = true,
            highPriority = true,
            createdAtMillis = 5000L
        )
    )

    fun defaultTasbihItems(): List<TasbihItemEntity> = listOf(
        TasbihItemEntity(phrase = "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَىٰ نَبِيِّنَا مُحَمَّدٍ", targetCount = 100),
        TasbihItemEntity(phrase = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ", targetCount = 100),
        TasbihItemEntity(phrase = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ", targetCount = 100),
        TasbihItemEntity(phrase = "سُبْحَانَ اللَّهِ، وَالْحَمْدُ لِلَّهِ، وَلَا إِلَٰهَ إِلَّا اللَّهُ، وَاللَّهُ أَكْبَرُ", targetCount = 33),
        TasbihItemEntity(phrase = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ", targetCount = 33)
    )
}
