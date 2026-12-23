package com.example.data

import com.example.model.EsmaName
import com.example.model.Verse
import com.example.model.VerseCategory
import kotlin.random.Random

object VerseRepository {

  val verses: List<Verse> = listOf(
    Verse(1, "İhlâs", 112, "1-2", "قُلْ هُوَ اللّٰهُ أَحَدٌ ۝ اَللّٰهُ الصَّمَدُ", "De ki: O, Allah'tır, bir tektir. Allah Samed'dir (her şey O'na muhtaçtır, O hiçbir şeye muhtaç değildir).", VerseCategory.TEVHID),
    Verse(2, "İnşirâh", 94, "5-6", "فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا", "Şüphesiz güçlükle beraber bir kolaylık vardır. Gerçekten, güçlükle beraber bir kolaylık vardır.", VerseCategory.SABIR),
    Verse(3, "Ra'd", 13, "28", "أَلَا بِذِكْرِ اللّٰهِ تَطْمَئِنُّ الْقُلُوبُ", "Bilin ki, kalpler ancak Allah'ı anmakla huzur bulur.", VerseCategory.SABIR),
    Verse(4, "Bakara", 2, "152", "فَاذْكُرُونِي أَذْكُرْكُمْ وَاشْكُرُوا لِي وَلَا تَكْفُرُونِ", "Öyleyse yalnız beni anın ki ben de sizi anayım. Bana şükredin, sakın nankörlük etmeyin.", VerseCategory.SUKUR),
    Verse(5, "Bakara", 2, "186", "وَإِذَا سَأَلَكَ عِبَادِي عَنِّي فَإِنِّي قَرِيبٌ أُجِيبُ دَعْوَةَ الدَّاعِ إِذَا دَعَانِ", "Kullarım beni senden sorarlarsa, şüphesiz ben çok yakınım; bana dua ettiğinde dua edenin duasına cevap veririm.", VerseCategory.DUA),
    Verse(6, "Zümer", 39, "53", "لَا تَقْنَطُوا مِنْ رَحْمَةِ اللّٰهِ إِنَّ اللّٰهَ يَغْفِرُ الذُّنُوبَ جَمِيعًا", "Allah'ın rahmetinden ümidinizi kesmeyin. Şüphesiz Allah bütün günahları bağışlar.", VerseCategory.RAHMET),
    Verse(7, "Hadîd", 57, "4", "وَهُوَ مَعَكُمْ أَيْنَ مَا كُنْتُمْ وَاللّٰهُ بِمَا تَعْمَلُونَ بَصِيرٌ", "Nerede olursanız olun, O sizinle beraberdir. Allah yaptıklarınızı hakkıyla görendir.", VerseCategory.TEVHID),
    Verse(8, "İbrâhîm", 14, "7", "لَئِنْ شَكَرْتُمْ لَأَزِيدَنَّكُمْ", "Andolsun, eğer şükrederseniz elbette size nimetimi artırırım.", VerseCategory.SUKUR),
    Verse(9, "Bakara", 2, "286", "لَا يُكَلِّفُ اللّٰهُ نَفْسًا إِلَّا وُسْعَهَا", "Allah hiçbir kimseye gücünün yeteceğinden fazlasını yüklemez.", VerseCategory.RAHMET),
    Verse(10, "Kâf", 50, "16", "وَنَحْنُ أَقْرَبُ إِلَيْهِ مِنْ حَبْلِ الْوَرِيدِ", "Biz insana şah damarından daha yakınız.", VerseCategory.DUA),
    Verse(11, "Haşr", 59, "22", "هُوَ اللّٰهُ الَّذِي لَا إِلٰهَ إِلَّا هُوَ عَالِمُ الْغَيْبِ وَالشَّهَادَةِ هُوَ الرَّحْمٰنُ الرَّحِيمُ", "O, kendisinden başka hiçbir ilah bulunmayan Allah'tır. Gaybı da görünen âlemi de bilendir. O Rahmân'dır, Rahîm'dir.", VerseCategory.TEVHID),
    Verse(12, "Âl-i İmrân", 3, "139", "وَلَا تَهِنُوا وَلَا تَحْزَنُوا وَأَنْتُمُ الْأَعْلَوْنَ إِنْ كُنْتُمْ مُؤْمِنِينَ", "Gevşemeyin, üzülmeyin; eğer gerçek müminlerseniz en üstün olan sizsiniz.", VerseCategory.SABIR),
    Verse(13, "Âl-i İmrân", 3, "173", "حَسْبُنَا اللّٰهُ وَنِعْمَ الْوَكِيلُ", "Allah bize yeter, O ne güzel vekildir!", VerseCategory.TEVHID),
    Verse(14, "Mü'min", 40, "60", "ادْعُونِي أَسْتَجِبْ لَكُمْ", "Bana dua edin, duanıza icabet edeyim.", VerseCategory.DUA),
    Verse(15, "Fâtır", 35, "2", "مَا يَفْتَحِ اللّٰهُ لِلنَّاسِ مِنْ رَحْمَةٍ فَلَا مُمْسِكَ لَهَا", "Allah'ın insanlara açtığı rahmeti engelleyecek hiçbir güç yoktur.", VerseCategory.RAHMET),
    Verse(16, "Tâhâ", 20, "114", "وَقُلْ رَبِّ زِدْنِي عِلْمًا", "Ve de ki: Rabbim! İlmimi artır.", VerseCategory.DUA),
    Verse(17, "Nahl", 16, "18", "وَإِنْ تَعُدُّوا نِعْمَةَ اللّٰهِ لَا تُحْصُوهَا إِنَّ اللّٰهَ لَغَفُورٌ رَحِيمٌ", "Allah'ın nimetlerini saymaya kalksanız bitiremezsiniz. Şüphesiz Allah çok bağışlayan, çok esirgeyendir.", VerseCategory.SUKUR),
    Verse(18, "Ankebût", 29, "69", "وَالَّذِينَ جَاهَدُوا فِينَا لَنَهْدِيَنَّهُمْ سُبُلَنَا", "Bizim uğrumuzda cihad edip çaba gösterenleri elbette yollarımıza eriştireceğiz.", VerseCategory.TEFEKKUR),
    Verse(19, "Enfâl", 8, "46", "وَاصْبِرُوا إِنَّ اللّٰهَ مَعَ الصَّابِرِينَ", "Sabredin; çünkü Allah sabredenlerle beraberdir.", VerseCategory.SABIR),
    Verse(20, "Bakara", 2, "255", "اَللّٰهُ لَا إِلٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ", "Allah, kendisinden başka ilah olmayandır; diridir, her şeyin varlığı O'na bağlıdır. O'nu ne uyuklama tutar ne de uyku.", VerseCategory.TEVHID),
    Verse(21, "Necm", 53, "39", "وَأَنْ لَيْسَ لِلْإِنْسَانِ إِلَّا مَا سَعٰى", "İnsan için kendi çalışmasından başka bir şey yoktur.", VerseCategory.TEFEKKUR),
    Verse(22, "Talâk", 65, "3", "وَمَنْ يَتَوَكَّلْ عَلَى اللّٰهِ فَهُوَ حَسْبُهُ", "Kim Allah'a tevekkül ederse, O ona yeter.", VerseCategory.TEVHID),
    Verse(23, "Duhâ", 93, "5", "وَلَسَوْفَ يُعْطِيكَ رَبُّكَ فَتَرْضٰى", "Rabbin yakında sana öyle nimetler verecek ki sen de hoşnut kalacaksın.", VerseCategory.RAHMET),
    Verse(24, "Nûr", 24, "35", "اَللّٰهُ نُورُ السَّمٰوَاتِ وَالْأَرْضِ", "Allah, göklerin ve yerin nurudur.", VerseCategory.TEVHID),
    Verse(25, "Yûsuf", 12, "86", "إِنَّمَا أَشْكُو بَثِّي وَحُزْنِي إِلَى اللّٰهِ", "Ben kederimi ve hüznümü yalnızca Allah'a arz ediyorum.", VerseCategory.DUA),
    Verse(26, "Bakara", 2, "153", "يَا أَيُّهَا الَّذِينَ آمَنُوا اسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ", "Ey iman edenler! Sabır ve namazla Allah'tan yardım isteyin.", VerseCategory.SABIR),
    Verse(27, "Fussilet", 41, "30", "إِنَّ الَّذِينَ قَالُوا رَبُّنَا اللّٰهُ ثُمَّ اسْتَقَامُوا تَتَنَزَّلُ عَلَيْهِمُ الْمَلَائِكَةُ", "Rabbimiz Allah'tır deyip de dosdoğru yürüyenlerin üzerine melekler iner: Korkmayın, üzülmeyin!", VerseCategory.TEVHID),
    Verse(28, "Neml", 27, "40", "هٰذَا مِنْ فَضْلِ رَبِّي لِيَبْلُوَنِي أَأَشْكُرُ أَمْ أَكْفُرُ", "Bu, şükür mü edeceğim yoksa nankörlük mü edeceğim diye beni sınamak üzere Rabbimin bir lütfudur.", VerseCategory.SUKUR),
    Verse(29, "Zâriyât", 51, "55", "وَذَكِّرْ فَإِنَّ الذِّكْرٰى تَنْفَعُ الْمُؤْمِنِينَ", "Sen öğüt verip hatırlat; çünkü hatırlatma müminlere fayda verir.", VerseCategory.TEFEKKUR),
    Verse(30, "Fâtiha", 1, "5", "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ", "Yalnız sana ibadet ederiz ve yalnız senden yardım dileriz.", VerseCategory.DUA),
    Verse(31, "A'râf", 7, "156", "وَرَحْمَتِي وَسِعَتْ كُلَّ شَيْءٍ", "Rahmetim ise her şeyi kuşatmıştır.", VerseCategory.RAHMET),
    Verse(32, "Mülk", 67, "2", "اَلَّذِي خَلَقَ الْمَوْتَ وَالْحَيٰوةَ لِيَبْلُوَكُمْ أَيُّكُمْ أَحْسَنُ عَمَلًا", "Hanginizin daha güzel amel işleyeceğini sınamak için ölümü ve hayatı yaratan O'dur.", VerseCategory.TEFEKKUR),
    Verse(33, "Rahmân", 55, "13", "فَبِأَيِّ آلَاءِ رَبِّكُمَا تُكَذِّبَانِ", "O hâlde Rabbinizin hangi nimetlerini yalanlayabilirsiniz?", VerseCategory.SUKUR),
    Verse(34, "Hûd", 11, "88", "وَمَا تَوْفِيقِي إِلَّا بِاللّٰهِ عَلَيْهِ تَوَكَّلْتُ وَإِلَيْهِ أُنِيبُ", "Başarım ancak Allah'ın yardımıyladır. Yalnız O'na dayandım ve yalnız O'na dönerim.", VerseCategory.DUA),
    Verse(35, "Tevbe", 9, "51", "قُلْ لَنْ يُصِيبَنَا إِلَّا مَا كَتَبَ اللّٰهُ لَنَا هُوَ مَوْلَانَا", "De ki: Bizim başımıza ancak Allah'ın bizim için yazdığı şey gelir. O bizim mevlamızdır.", VerseCategory.TEVHID),
    Verse(36, "Şûrâ", 42, "11", "لَيْسَ كَمِثْلِهِ شَيْءٌ وَهُوَ السَّمِيعُ الْبَصِيرُ", "O'nun benzeri hiçbir şey yoktur. O, hakkıyla işiten ve görendir.", VerseCategory.TEVHID),
    Verse(37, "Bakara", 2, "115", "فَأَيْنَمَا تُوَلُّوا فَثَمَّ وَجْهُ اللّٰهِ", "Nereye dönerseniz Allah'ın yüzü (zatı ve rızası) oradadır.", VerseCategory.TEVHID),
    Verse(38, "Bakara", 2, "163", "وَإِلٰهُكُمْ إِلٰهٌ وَاحِدٌ لَا إِلٰهَ إِلَّا هُوَ الرَّحْمٰنُ الرَّحِيمُ", "İlâhınız bir tek ilâhtır. O'ndan başka ilâh yoktur. O, Rahmân'dır, Rahîm'dir.", VerseCategory.TEVHID),
    Verse(39, "Bakara", 2, "201", "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ", "Rabbimiz! Bize dünyada da iyilik ver, ahirette de iyilik ver ve bizi ateş azabından koru.", VerseCategory.DUA),
    Verse(40, "Bakara", 2, "216", "وَعَسٰى أَنْ تَكْرَهُوا شَيْئًا وَهُوَ خَيْرٌ لَكُمْ", "Olur ki hoşunuza gitmeyen bir şey sizin için hayırlıdır.", VerseCategory.TEFEKKUR),
    Verse(41, "Bakara", 2, "256", "لَا إِكْرَاهَ فِي الدِّينِ قَدْ تَبَيَّنَ الرُّشْدُ مِنَ الْغَيِّ", "Dinde zorlama yoktur. Artık doğrulukla eğrilik birbirinden ayrılmıştır.", VerseCategory.TEFEKKUR),
    Verse(42, "Âl-i İmrân", 3, "8", "رَبَّنَا لَا تُزِغْ قُلُوبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِنْ لَدُنْكَ رَحْمَةً", "Rabbimiz! Bizi hidayete erdirdikten sonra kalplerimizi eğriltme; bize katından bir rahmet bağışla.", VerseCategory.DUA),
    Verse(43, "Âl-i İmrân", 3, "18", "شَهِدَ اللّٰهُ أَنَّهُ لَا إِلٰهَ إِلَّا هُوَ", "Allah, kendisinden başka hiçbir ilah olmadığına şahitlik etti.", VerseCategory.TEVHID),
    Verse(44, "Âl-i İmrân", 3, "26", "تُؤْتِي الْمُلْكَ مَنْ تَشَاءُ وَتَنْزِعُ الْمُلْكَ مِمَّنْ تَشَاءُ", "Mülkü dilediğine verir, dilediğinden çekip alırsın.", VerseCategory.TEVHID),
    Verse(45, "Âl-i İmrân", 3, "159", "فَإِذَا عَزَمْتَ فَتَوَكَّلْ عَلَى اللّٰهِ إِنَّ اللّٰهَ يُحِبُّ الْمُتَوَكِّلِينَ", "Bir kere karar verip azmettin mi artık Allah'a tevekkül et. Şüphesiz Allah tevekkül edenleri sever.", VerseCategory.SABIR),
    Verse(46, "Âl-i İmrân", 3, "191", "رَبَّنَا مَا خَلَقْتَ هٰذَا بَاطِلًا سُبْحَانَكَ", "Rabbimiz! Sen bunu boşuna yaratmadın, Seni bütün eksikliklerden tenzih ederiz.", VerseCategory.TEFEKKUR),
    Verse(47, "Nisâ", 4, "36", "وَاعْبُدُوا اللّٰهَ وَلَا تُشْرِكُوا بِهِ شَيْئًا", "Allah'a kulluk edin ve O'na hiçbir şeyi ortak koşmayın.", VerseCategory.TEVHID),
    Verse(48, "Nisâ", 4, "45", "وَكَفٰى بِاللّٰهِ وَلِيًّا وَكَفٰى بِاللّٰهِ نَصِيرًا", "Dost olarak Allah yeter, yardımcı olarak da Allah yeter.", VerseCategory.RAHMET),
    Verse(49, "Nisâ", 4, "103", "إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَوْقُوتًا", "Şüphesiz namaz, müminler üzerine vakitleri belirlenmiş bir farzdır.", VerseCategory.TEFEKKUR),
    Verse(50, "Mâide", 5, "2", "وَتَعَاوَنُوا عَلَى الْبِرِّ وَالتَّقْوٰى", "İyilik ve takva hususunda yardımlaşın.", VerseCategory.TEFEKKUR),
    Verse(51, "En'âm", 6, "54", "كَتَبَ رَبُّكُمْ عَلٰى نَفْسِهِ الرَّحْمَةَ", "Rabbiniz kendi üzerine rahmeti yazmıştır.", VerseCategory.RAHMET),
    Verse(52, "En'âm", 6, "59", "وَعِنْدَهُ مَفَاتِحُ الْغَيْبِ لَا يَعْلَمُهَا إِلَّا هُوَ", "Gaybın anahtarları O'nun katındadır; onları ancak O bilir.", VerseCategory.TEVHID),
    Verse(53, "En'âm", 6, "102", "ذٰلِكُمُ اللّٰهُ رَبُّكُمْ لَا إِلٰهَ إِلَّا هُوَ خَالِقُ كُلِّ شَيْءٍ", "İşte Rabbiniz Allah budur. O'ndan başka ilah yoktur. Her şeyin yaratıcısıdır.", VerseCategory.TEVHID),
    Verse(54, "En'âm", 6, "162", "قُلْ إِنَّ صَلَاتِي وَنُسُكِي وَمَحْيَايَ وَمَمَاتِي لِلّٰهِ رَبِّ الْعَالَمِينَ", "De ki: Benim namazım, ibadetim, hayatım ve ölümüm hep âlemlerin Rabbi Allah içindir.", VerseCategory.TEVHID),
    Verse(55, "A'râf", 7, "23", "رَبَّنَا ظَلَمْنَا أَنْفُسَنَا وَإِنْ لَمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُونَنَّ مِنَ الْخَاسِرِينَ", "Rabbimiz! Biz kendimize zulmettik. Eğer bizi bağışlamaz ve bize acımazsan mutlaka ziyana uğrayanlardan oluruz.", VerseCategory.DUA),
    Verse(56, "A'râf", 7, "56", "إِنَّ رَحْمَتَ اللّٰهِ قَرِيبٌ مِنَ الْمُحْسِنِينَ", "Şüphesiz Allah'ın rahmeti iyilik edenlere çok yakındır.", VerseCategory.RAHMET),
    Verse(57, "A'râf", 7, "180", "وَلِلّٰهِ الْأَسْمَاءُ الْحُسْنٰى فَادْعُوهُ بِهَا", "En güzel isimler Allah'ındır; öyleyse O'na o güzel isimlerle dua edin.", VerseCategory.DUA),
    Verse(58, "Enfâl", 8, "2", "إِنَّمَا الْمُؤْمِنُونَ الَّذِينَ إِذَا ذُكِرَ اللّٰهُ وَجِلَتْ قُلُوبُهُمْ", "Müminler ancak o kimselerdir ki; Allah anıldığı zaman kalpleri ürperir.", VerseCategory.TEFEKKUR),
    Verse(59, "Tevbe", 9, "129", "حَسْبِيَ اللّٰهُ لَا إِلٰهَ إِلَّا هُوَ عَلَيْهِ تَوَكَّلْتُ", "Allah bana yeter. O'ndan başka ilah yoktur. Ben yalnız O'na tevekkül ettim.", VerseCategory.TEVHID),
    Verse(60, "Yûnus", 10, "57", "قَدْ جَاءَتْكُمْ مَوْعِظَةٌ مِنْ رَبِّكُمْ وَشِفَاءٌ لِمَا فِي الصُّدُورِ", "Size Rabbinizden bir öğüt ve gönüllerdeki dertlere bir şifa gelmiştir.", VerseCategory.RAHMET),
    Verse(61, "Yûnus", 10, "62", "أَلَا إِنَّ أَوْلِيَاءَ اللّٰهِ لَا خَوْفٌ عَلَيْهِمْ وَلَا هُمْ يَحْزَنُونَ", "Bilesiniz ki Allah'ın dostlarına hiçbir korku yoktur; onlar üzülmeyeceklerdir de.", VerseCategory.SABIR),
    Verse(62, "Hûd", 11, "6", "وَمَا مِنْ دَابَّةٍ فِي الْأَرْضِ إِلَّا عَلَى اللّٰهِ رِزْقُهَا", "Yeryüzünde yürüyen hiçbir canlı yoktur ki rızkı Allah'a ait olmasın.", VerseCategory.RAHMET),
    Verse(63, "Hûd", 11, "112", "فَاسْتَقِمْ كَمَا أُمِرْتَ", "Emrolunduğun gibi dosdoğru ol!", VerseCategory.TEFEKKUR),
    Verse(64, "Yûsuf", 12, "64", "فَاللّٰهُ خَيْرٌ حَافِظًا وَهُوَ أَرْحَمُ الرَّاحِمِينَ", "Allah en hayırlı koruyucudur ve O merhametlilerin en merhametlisidir.", VerseCategory.RAHMET),
    Verse(65, "Yûsuf", 12, "87", "إِنَّهُ لَا يَيْأَسُ مِنْ رَوْحِ اللّٰهِ إِلَّا الْقَوْمُ الْكَافِرُونَ", "Allah'ın rahmetinden ancak inkârcılar topluluğu ümit keser.", VerseCategory.RAHMET),
    Verse(66, "İbrâhîm", 14, "40", "رَبِّ اجْعَلْنِي مُقِيمَ الصَّلَاةِ وَمِنْ ذُرِّيَّتِي رَبَّنَا وَتَقَبَّلْ دُعَاءِ", "Rabbim! Beni ve soyumdan gelecekleri namazını dosdoğru kılanlardan eyle. Rabbimiz! Duamı kabul buyur.", VerseCategory.DUA),
    Verse(67, "Hicr", 15, "99", "وَاعْبُدْ رَبَّكَ حَتّٰى يَأْتِيَكَ الْيَقِينُ", "Sana ölüm gelinceye kadar Rabbine ibadet et.", VerseCategory.TEFEKKUR),
    Verse(68, "Nahl", 16, "53", "وَمَا بِكُمْ مِنْ نِعْمَةٍ فَمِنَ اللّٰهِ", "Sahip olduğunuz her nimet Allah'tandır.", VerseCategory.SUKUR),
    Verse(69, "Nahl", 16, "90", "إِنَّ اللّٰهَ يَأْمُرُ بِالْعَدْلِ وَالْإِحْسَانِ", "Şüphesiz Allah adaleti ve iyilik yapmayı emreder.", VerseCategory.TEFEKKUR),
    Verse(70, "Nahl", 16, "97", "مَنْ عَمِلَ صَالِحًا مِنْ ذَكَرٍ أَوْ أُنْثٰى وَهُوَ مُؤْمِنٌ فَلَنُحْيِيَنَّهُ حَيَاةً طَيِّبَةً", "Erkek veya kadın, kim mümin olarak salih amel işlerse ona mutlaka güzel bir hayat yaşatacağız.", VerseCategory.RAHMET),
    Verse(71, "İsrâ", 17, "23", "وَقَضٰى رَبُّكَ أَلَّا تَعْبُدُوا إِلَّا إِيَّاهُ وَبِالْوَالِدَيْنِ إِحْسَانًا", "Rabbin yalnız kendisine kulluk etmenizi ve anne-babaya iyilik etmenizi emretti.", VerseCategory.TEVHID),
    Verse(72, "İsrâ", 17, "44", "تُسَبِّحُ لَهُ السَّمٰوَاتُ السَّبْعُ وَالْأَرْضُ وَمَنْ فِيهِنَّ", "Yedi gök, yer ve bunların içinde bulunan herkes O'nu tesbih eder.", VerseCategory.TEFEKKUR),
    Verse(73, "İsrâ", 17, "82", "وَنُنَزِّلُ مِنَ الْقُرْآنِ مَا هُوَ شِفَاءٌ وَرَحْمَةٌ لِلْمُؤْمِنِينَ", "Biz Kur'an'dan müminler için şifa ve rahmet olan ayetler indiriyoruz.", VerseCategory.RAHMET),
    Verse(74, "Kehf", 18, "10", "رَبَّنَا آتِنَا مِنْ لَدُنْكَ رَحْمَةً وَهَيِّئْ لَنَا مِنْ أَمْرِنَا رَشَدًا", "Rabbimiz! Bize katından bir rahmet ver ve işimizde bize doğruyu göster.", VerseCategory.DUA),
    Verse(75, "Kehf", 18, "39", "مَا شَاءَ اللّٰهُ لَا قُوَّةَ إِلَّا بِاللّٰهِ", "Mâşallah! Güç ve kuvvet ancak Allah'ındır.", VerseCategory.SUKUR),
    Verse(76, "Tâhâ", 20, "25-26", "رَبِّ اشْرَحْ لِي صَدْرِي ۝ وَيَسِّرْ لِي أَمْرِي", "Rabbim! Göğsüme genişlik ver ve işimi bana kolaylaştır.", VerseCategory.DUA),
    Verse(77, "Enbiyâ", 21, "87", "لَا إِلٰهَ إِلَّا أَنْتَ سُبْحَانَكَ إِنِّي كُنْتُ مِنَ الظَّالِمِينَ", "Senden başka hiçbir ilah yoktur. Seni tenzih ederim. Gerçekten ben zalimlerden oldum.", VerseCategory.DUA),
    Verse(78, "Enbiyâ", 21, "107", "وَمَا أَرْسَلْنَاكَ إِلَّا رَحْمَةً لِلْعَالَمِينَ", "Biz seni ancak âlemlere rahmet olarak gönderdik.", VerseCategory.RAHMET),
    Verse(79, "Hac", 22, "77", "وَافْعَلُوا الْخَيْرَ لَعَلَّكُمْ تُفْلِحُونَ", "Hayır işleyin ki kurtuluşa eresiniz.", VerseCategory.TEFEKKUR),
    Verse(80, "Mü'minûn", 23, "118", "وَقُلْ رَبِّ اغْفِرْ وَارْحَمْ وَأَنْتَ خَيْرُ الرَّاحِمِينَ", "De ki: Rabbim! Bağışla ve merhamet et; Sen merhamet edenlerin en hayırlısısın.", VerseCategory.DUA),
    Verse(81, "Nûr", 24, "22", "وَلْيَعْفُوا وَلْيَصْفَحُوا أَلَا تُحِبُّونَ أَنْ يَغْفِرَ اللّٰهُ لَكُمْ", "Affetsinler, hoş görsünler. Allah'ın sizi bağışlamasını istemez misiniz?", VerseCategory.RAHMET),
    Verse(82, "Furkân", 25, "74", "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ", "Rabbimiz! Bize eşlerimizden ve nesillerimizden göz aydınlığı bağışla.", VerseCategory.DUA),
    Verse(83, "Şuarâ", 26, "80", "وَإِذَا مَرِضْتُ فَهُوَ يَشْفِينِ", "Hastalandığım zaman bana şifa veren O'dur.", VerseCategory.RAHMET),
    Verse(84, "Kasas", 28, "24", "رَبِّ إِنِّي لِمَا أَنْزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيرٌ", "Rabbim! Doğrusu bana indireceğin her hayra muhtacım.", VerseCategory.DUA),
    Verse(85, "Ankebût", 29, "45", "إِنَّ الصَّلَاةَ تَنْهٰى عَنِ الْفَحْشَاءِ وَالْمُنْكَرِ وَلَذِكْرُ اللّٰهِ أَكْبَرُ", "Şüphesiz namaz, hayâsızlıktan ve kötülükten alıkoyar. Allah'ı anmak elbette en büyük ibadettir.", VerseCategory.TEFEKKUR),
    Verse(86, "Rûm", 30, "21", "وَجَعَلَ بَيْنَكُمْ مَوَدَّةً وَرَحْمَةً", "Aranıza sevgi ve merhamet koymuştur.", VerseCategory.SUKUR),
    Verse(87, "Lokmân", 31, "12", "وَمَنْ يَشْكُرْ فَإِنَّمَا يَشْكُرُ لِنَفْسِهِ", "Kim şükrederse ancak kendi iyiliği için şükretmiş olur.", VerseCategory.SUKUR),
    Verse(88, "Lokmân", 31, "17", "وَاصْبِرْ عَلٰى مَا أَصَابَكَ إِنَّ ذٰلِكَ مِنْ عَزْمِ الْأُمُورِ", "Başına gelenlere sabret. Doğrusu bunlar azmedilmeye değer işlerdir.", VerseCategory.SABIR),
    Verse(89, "Ahzâb", 33, "41", "يَا أَيُّهَا الَّذِينَ آمَنُوا اذْكُرُوا اللّٰهَ ذِكْرًا كَثِيرًا", "Ey iman edenler! Allah'ı çokça zikredin.", VerseCategory.TEFEKKUR),
    Verse(90, "Yâsîn", 36, "58", "سَلَامٌ قَوْلًا مِنْ رَبٍّ رَحِيمٍ", "Çok merhametli Rab'den bir söz olarak onlara 'Selâm' vardır.", VerseCategory.RAHMET),
    Verse(91, "Yâsîn", 36, "82", "إِنَّمَا أَمْرُهُ إِذَا أَرَادَ شَيْئًا أَنْ يَقُولَ لَهُ كُنْ فَيَكُونُ", "O bir şeyi dilediği zaman, O'nun emri sadece 'Ol!' demektir, o da hemen oluverir.", VerseCategory.TEVHID),
    Verse(92, "Zümer", 39, "10", "إِنَّمَا يُوَفَّى الصَّابِرُونَ أَجْرَهُمْ بِغَيْرِ حِسَابٍ", "Sabredenlere mükâfatları elbette hesapsız olarak verilecektir.", VerseCategory.SABIR),
    Verse(93, "Zümer", 39, "36", "أَلَيْسَ اللّٰهُ بِكَافٍ عَبْدَهُ", "Allah kuluna yetmez mi?", VerseCategory.TEVHID),
    Verse(94, "Şûrâ", 42, "43", "وَلَمَنْ صَبَرَ وَغَفَرَ إِنَّ ذٰلِكَ لَمِنْ عَزْمِ الْأُمُورِ", "Kim sabreder ve bağışlarsa, şüphesiz bu çok değerli davranışlardandır.", VerseCategory.SABIR),
    Verse(95, "Zuhruf", 43, "84", "وَهُوَ الَّذِي فِي السَّمَاءِ إِلٰهٌ وَفِي الْأَرْضِ إِلٰهٌ", "Gökte de ilah olan, yerde de ilah olan O'dur.", VerseCategory.TEVHID),
    Verse(96, "Muhammed", 47, "7", "إِنْ تَنْصُرُوا اللّٰهَ يَنْصُرْكُمْ وَيُثَبِّتْ أَقْدَامَكُمْ", "Eğer siz Allah'ın dinine yardım ederseniz, O da size yardım eder ve ayaklarınızı sabit kılar.", VerseCategory.SABIR),
    Verse(97, "Fetih", 48, "4", "هُوَ الَّذِي أَنْزَلَ السَّكِينَةَ فِي قُلُوبِ الْمُؤْمِنِينَ", "Müminlerin kalplerine sekînet (huzur ve güven) indiren O'dur.", VerseCategory.SABIR),
    Verse(98, "Hucurât", 49, "13", "إِنَّ أَكْرَمَكُمْ عِنْدَ اللّٰهِ أَتْقَاكُمْ", "Şüphesiz Allah katında en değerliniz, O'na karşı gelmekten en çok sakınanınızdır.", VerseCategory.TEFEKKUR),
    Verse(99, "Zâriyât", 51, "58", "إِنَّ اللّٰهَ هُوَ الرَّزَّاقُ ذُو الْقُوَّةِ الْمَتِينُ", "Şüphesiz rızık veren, güç ve kuvvet sahibi olan yalnızca Allah'tır.", VerseCategory.TEVHID),
    Verse(100, "Rahmân", 55, "26-27", "كُلُّ مَنْ عَلَيْهَا فَانٍ ۝ وَيَبْقٰى وَجْهُ رَبِّكَ ذُو الْجَلَالِ وَالْإِكْرَامِ", "Yeryüzünde bulunan her canlı yok olacaktır. Ancak azamet ve ikram sahibi Rabbinin zatı bâki kalacaktır.", VerseCategory.TEVHID),
    Verse(101, "Haşr", 59, "18", "وَلْتَنْظُرْ نَفْسٌ مَا قَدَّمَتْ لِغَدٍ وَاتَّقُوا اللّٰهَ", "Herkes yarın için ne hazırladığına bir baksın ve Allah'a karşı gelmekten sakınsın.", VerseCategory.TEFEKKUR),
    Verse(102, "Haşr", 59, "24", "هُوَ اللّٰهُ الْخَالِقُ الْبَارِئُ الْمُصَوِّرُ لَهُ الْأَسْمَاءُ الْحُسْنٰى", "O, yaratan, yoktan var eden, şekil veren Allah'tır. En güzel isimler O'nundur.", VerseCategory.TEVHID),
    Verse(103, "Münâfikûn", 63, "9", "لَا تُلْهِكُمْ أَمْوَالُكُمْ وَلَا أَوْلَادُكُمْ عَنْ ذِكْرِ اللّٰهِ", "Mallarınız ve çocuklarınız sizi Allah'ı anmaktan alıkoymasın.", VerseCategory.TEFEKKUR),
    Verse(104, "Tegâbün", 64, "11", "وَمَنْ يُؤْمِنْ بِاللّٰهِ يَهْدِ قَلْبَهُ", "Kim Allah'a iman ederse, Allah onun kalbine hidayet ve huzur verir.", VerseCategory.SABIR),
    Verse(105, "Kalem", 68, "4", "وَإِنَّكَ لَعَلٰى خُلُقٍ عَظِيمٍ", "Ve şüphesiz sen pek büyük bir ahlak üzerindesin.", VerseCategory.TEFEKKUR),
    Verse(106, "Müzemmil", 73, "8", "وَاذْكُرِ اسْمَ رَبِّكَ وَتَبَتَّلْ إِلَيْهِ تَبْتِيلًا", "Rabbinin adını an ve bütün gönlünle O'na yönel.", VerseCategory.DUA),
    Verse(107, "Asr", 103, "1-3", "وَالْعَصْرِ ۝ إِنَّ الْإِنْسَانَ لَفِي خُسْرٍ ۝ إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ", "Asra yemin olsun ki insan gerçekten ziyandadır; ancak iman edip salih amel işleyenler müstesna.", VerseCategory.TEFEKKUR),
    Verse(108, "Kevser", 108, "1-2", "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ ۝ فَصَلِّ لِرَبِّكَ وَانْحَرْ", "Şüphesiz biz sana Kevser'i verdik. Öyleyse Rabbin için namaz kıl ve kurban kes.", VerseCategory.SUKUR),
  ) + VerseCatalogExtended.verses + VerseCatalogMore.verses

  val esmaList: List<EsmaName> = listOf(
    EsmaName(1, "اَلرَّحْمٰنُ", "Er-Rahmân", "Dünyada bütün mahlûkata merhamet eden"),
    EsmaName(2, "اَلرَّحِيمُ", "Er-Rahîm", "Ahirette yalnızca müminlere rahmet eden"),
    EsmaName(3, "اَلسَّلَامُ", "Es-Selâm", "Her türlü eksiklikten uzak, esenlik kaynağı"),
    EsmaName(4, "اَلْمُؤْمِنُ", "El-Mü'min", "Gönüllere iman ve güven veren"),
    EsmaName(5, "اَلْفَتَّاحُ", "El-Fettâh", "Her türlü müşkülü ve hayır kapılarını açan"),
    EsmaName(6, "اَللَّطِيفُ", "El-Latîf", "En ince işleri bilen, lütuf ve ihsan sahibi"),
    EsmaName(7, "اَلشَّكُورُ", "Eş-Şekûr", "Az iyiliğe çok mükâfat veren"),
    EsmaName(8, "اَلْحَفِيظُ", "El-Hafîz", "Her şeyi koruyup gözeten"),
    EsmaName(9, "اَلْمُجِيبُ", "El-Mucîb", "Kullarının dualarını kabul eden"),
    EsmaName(10, "اَلْوَدُودُ", "El-Vedûd", "Kullarını çok seven ve sevilmeye en layık olan"),
    EsmaName(11, "اَلْوَكِيلُ", "El-Vekîl", "Kendisine tevekkül edenlerin işini en güzel gören"),
    EsmaName(12, "اَلنُّورُ", "En-Nûr", "Âlemleri ve gönülleri nurlandıran"),
    EsmaName(13, "اَلصَّبُورُ", "Es-Sabûr", "Çok sabırlı, acele ile cezalandırmayan"),
    EsmaName(14, "اَلْوَاحِدُ", "El-Vâhid", "Zatında, sıfatlarında ve fiillerinde tek olan"),
  )

  private val versesById: Map<Int, Verse> by lazy { verses.associateBy { it.id } }

  private const val PRELOAD_QUEUE_TARGET = 32
  private const val RECENT_HISTORY_LIMIT = 40

  private val queueLock = Any()
  private val preloadedQueue = ArrayDeque<Verse>()
  private val recentHistory = ArrayDeque<Int>()
  private var cachedCategory: VerseCategory? = null
  private var queueCategoryInitialized = false

  fun findById(id: Int): Verse = versesById[id] ?: verses.first()

  /**
   * Ensures at least 10-20 (16) upcoming non-repeating verses are preloaded in memory
   * for zero-latency transitions when the user taps "Yeni Ayet".
   */
  fun preloadQueue(
    currentId: Int,
    category: VerseCategory? = null,
    targetSize: Int = PRELOAD_QUEUE_TARGET,
  ) {
    synchronized(queueLock) {
      if (!queueCategoryInitialized || cachedCategory != category) {
        preloadedQueue.clear()
        cachedCategory = category
        queueCategoryInitialized = true
      }
      fillQueueLocked(currentId = currentId, category = category, targetSize = targetSize)
    }
  }

  /**
   * Returns the next verse immediately from the preloaded queue in O(1) time,
   * tracks recent IDs to prevent back-to-back repeats, and refills the queue.
   */
  fun popNextFromQueue(
    currentId: Int,
    category: VerseCategory? = null,
  ): Verse {
    synchronized(queueLock) {
      if (!queueCategoryInitialized || cachedCategory != category) {
        preloadedQueue.clear()
        cachedCategory = category
        queueCategoryInitialized = true
      }
      recordRecentLocked(currentId)
      fillQueueLocked(currentId = currentId, category = category, targetSize = PRELOAD_QUEUE_TARGET)

      var next = preloadedQueue.removeFirstOrNull()
      while (next != null && next.id == currentId && preloadedQueue.isNotEmpty()) {
        next = preloadedQueue.removeFirstOrNull()
      }
      val resolved = if (next != null && next.id != currentId) {
        next
      } else {
        pickNextVerse(currentId = currentId, category = category, recentIds = recentHistory.toSet())
      }
      recordRecentLocked(resolved.id)
      fillQueueLocked(currentId = resolved.id, category = category, targetSize = PRELOAD_QUEUE_TARGET)
      return resolved
    }
  }

  fun preloadedQueueSize(): Int = synchronized(queueLock) { preloadedQueue.size }

  fun recentHistoryIds(): List<Int> = synchronized(queueLock) { recentHistory.toList() }

  private fun recordRecentLocked(verseId: Int) {
    if (verseId <= 0) return
    recentHistory.remove(verseId)
    recentHistory.addLast(verseId)
    while (recentHistory.size > RECENT_HISTORY_LIMIT) {
      recentHistory.removeFirst()
    }
  }

  private fun fillQueueLocked(
    currentId: Int,
    category: VerseCategory?,
    targetSize: Int,
  ) {
    val pool = if (category == null) verses else verses.filter { it.category == category }
    if (pool.isEmpty()) return

    if (pool.size == 1) {
      if (preloadedQueue.isEmpty()) preloadedQueue.addLast(pool.first())
      return
    }

    val existingQueueIds = preloadedQueue.mapTo(HashSet()) { it.id }
    val excluded = recentHistory.toHashSet().apply {
      add(currentId)
      addAll(existingQueueIds)
    }

    val freshPool = pool.filter { it.id !in excluded }.shuffled(Random)
    for (candidate in freshPool) {
      if (preloadedQueue.size >= targetSize) break
      preloadedQueue.addLast(candidate)
      existingQueueIds.add(candidate.id)
    }

    // If category pool is smaller than queue target, top up avoiding immediate consecutive duplicate
    while (preloadedQueue.size < targetSize) {
      val lastId = preloadedQueue.lastOrNull()?.id ?: currentId
      val fallbackCandidates = pool.filter { it.id != lastId }
      if (fallbackCandidates.isEmpty()) break
      val picked = fallbackCandidates[Random.nextInt(fallbackCandidates.size)]
      preloadedQueue.addLast(picked)
    }
  }

  fun pickNextVerse(
    currentId: Int,
    category: VerseCategory? = null,
    recentIds: Set<Int> = emptySet(),
  ): Verse {
    val pool = if (category == null) verses else verses.filter { it.category == category }
    if (pool.isEmpty()) return verses.first()
    if (pool.size == 1) return pool.first()
    val fresh = pool.filter { it.id != currentId && it.id !in recentIds }
    val candidates = if (fresh.isNotEmpty()) fresh else pool.filter { it.id != currentId }
    return candidates[Random.nextInt(candidates.size)]
  }

  fun esmaForDay(epochDay: Long): EsmaName {
    val idx = ((epochDay % esmaList.size) + esmaList.size).toInt() % esmaList.size
    return esmaList[idx]
  }
}
