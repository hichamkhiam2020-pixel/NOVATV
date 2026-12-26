package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.model.AppLanguage
import com.example.data.model.HiTvCategory

data class HiTvStrings(
    val appName: String,
    val developerCredit: String,
    val splashTagline: String,
    // Bottom nav / Rail
    val navHome: String,
    val navSports: String,
    val navMovies: String,
    val navChannels: String,
    val navSettings: String,
    // Home sections
    val featuredBadge: String,
    val featuredTitle: String,
    val featuredSubtitle: String,
    val watchNow: String,
    val testStreamCta: String,
    val moroccoSectionTitle: String,
    val moroccoSectionSubtitle: String,
    val recentlyWatchedTitle: String,
    val popularChannelsTitle: String,
    val sportsSectionTitle: String,
    val moviesSectionTitle: String,
    val documentarySectionTitle: String,
    val newsSectionTitle: String,
    val countriesSectionTitle: String,
    val categoriesSectionTitle: String,
    val viewAll: String,
    val channelsCount: (Int) -> String,
    val syncRefreshing: String,
    val syncSuccessRemote: (Int) -> String,
    val syncSuccessSample: (Int) -> String,
    val syncErrorPrefix: String,
    // Sports screen
    val sportsHeroTitle: String,
    val sportsHeroSubtitle: String,
    val sportsMoroccanSection: String,
    val sportsAuthorizedSection: String,
    val sportsInternationalSection: String,
    val sportsAuthBadge: String,
    val sportsAuthNote: String,
    // Movies screen
    val moviesHeroTitle: String,
    val moviesHeroSubtitle: String,
    val moviesRegionAll: String,
    val moviesRegionInternational: String,
    val moviesRegionHollywood: String,
    val moviesRegionFrench: String,
    val moviesRegionArabic: String,
    val moviesRegionMoroccan: String,
    val moviesGenreAll: String,
    val moviesGenreLabel: (String) -> String,
    val moviesPlayTestNote: String,
    val moviesLicenseNote: String,
    val minutesShort: (Int) -> String,
    // Channel list & search
    val allChannelsTitle: String,
    val favoritesTitle: String,
    val searchPlaceholder: String,
    val clearSearch: String,
    val filterAll: String,
    val filterFavorites: String,
    val filterWorkingOnly: String,
    val emptyChannelsTitle: String,
    val emptyChannelsBody: String,
    val emptyFavoritesTitle: String,
    val emptyFavoritesBody: String,
    val loadErrorTitle: String,
    val retry: String,
    val verifyNow: String,
    val checkingStatus: String,
    // Status badges (honest — never fake LIVE!)
    val statusVerifiedLive: String,
    val statusNotConfigured: String,
    val statusAuthRequired: String,
    val statusUnavailable: String,
    val addToFavorites: String,
    val removeFromFavorites: String,
    val back: String,
    // Player
    val liveBadge: String,
    val playerLoading: String,
    val playerReconnecting: String,
    val playerPlay: String,
    val playerPause: String,
    val playerNext: String,
    val playerPrevious: String,
    val playerVolume: String,
    val playerQuality: String,
    val playerQualityAuto: String,
    val playerErrorTitle: String,
    val playerErrorGeneric: String,
    val playerEmptyUrlTitle: String,
    val playerEmptyUrlBody: String,
    val playerSnrtAuthTitle: String,
    val playerSnrtAuthBody: String,
    val playerPaidAuthTitle: String,
    val playerPaidAuthBody: String,
    val playerYoutubeInvalid: String,
    val playerWebError: String,
    val playerEnterFullscreen: String,
    val playerExitFullscreen: String,
    val playerTypeHls: String,
    val playerTypeYoutube: String,
    val playerTypeWeb: String,
    val playerOfflineNotice: String,
    // Settings
    val settingsTitle: String,
    val languageSection: String,
    val languageArabic: String,
    val languageFrench: String,
    val snrtApiSection: String,
    val snrtApiConfigured: String,
    val snrtApiNotConfigured: String,
    val snrtApiHelper: String,
    val catalogSection: String,
    val remoteUrlLabel: String,
    val remoteUrlPlaceholder: String,
    val remoteUrlHelper: String,
    val saveAndRefresh: String,
    val refreshNow: String,
    val resetSample: String,
    val totalCachedLabel: (Int) -> String,
    val totalFavoritesLabel: (Int) -> String,
    val lastUpdatedLabel: (String) -> String,
    val neverSynced: String,
    val urlInvalidHttps: String,
    val openFavorites: String,
    val aboutSection: String,
    val aboutDeveloperLabel: String,
    // Localized categories & country helper
    val categoryLabel: (String) -> String,
    val countryLabel: (String) -> String,
)

private val ArabicHiTvStrings = HiTvStrings(
    appName = "HI TV",
    developerCredit = "تطوير: HICHAM KHIAM",
    splashTagline = "سينما • رياضة • بث مباشر",
    navHome = "الرئيسية",
    navSports = "الرياضة",
    navMovies = "الأفلام",
    navChannels = "القنوات",
    navSettings = "الإعدادات",
    featuredBadge = "عرض مميز",
    featuredTitle = "سينما بلا حدود",
    featuredSubtitle = "تجربة بث مباشر وأفلام فائقة السرعة بواجهة حمراء وسوداء.",
    watchNow = "مشاهدة الآن",
    testStreamCta = "تجربة المشغل المباشر",
    moroccoSectionTitle = "المغرب مباشرة",
    moroccoSectionSubtitle = "قنوات SNRT الرسمية، دوزيم 2M، والقنوات الوطنية",
    recentlyWatchedTitle = "شوهد مؤخراً",
    popularChannelsTitle = "قنوات شائعة",
    sportsSectionTitle = "القنوات الرياضية",
    moviesSectionTitle = "أفلام عالمية ومغربية",
    documentarySectionTitle = "برامج وثائقية",
    newsSectionTitle = "قنوات الأخبار",
    countriesSectionTitle = "الدول (18+)",
    categoriesSectionTitle = "التصنيفات",
    viewAll = "عرض الكل",
    channelsCount = { "$it قناة" },
    syncRefreshing = "جاري تحديث الدليل...",
    syncSuccessRemote = { "تم التحديث: $it قناة مفعّلة" },
    syncSuccessSample = { "تم تحميل الدليل المحلي ($it قناة)" },
    syncErrorPrefix = "تعذر التحديث: ",
    sportsHeroTitle = "مركز الرياضة",
    sportsHeroSubtitle = "الرياضية، الرياضية TNT، Eurosport وخدمات البث المرخصة.",
    sportsMoroccanSection = "الرياضة المغربية (SNRT)",
    sportsAuthorizedSection = "قنوات رياضية باشتراك رسمي",
    sportsInternationalSection = "الرياضة العالمية",
    sportsAuthBadge = "يتطلب اشتراكاً",
    sportsAuthNote = "لا يوفر HI TV وصولاً وهمياً للقنوات المدفوعة. يتطلب البث تفويضاً رسمياً أو اشتراكاً لدى المزود.",
    moviesHeroTitle = "مكتبة الأفلام السينمائية",
    moviesHeroSubtitle = "عالمية، هوليوود، فرنسية، عربية، ومغربية مصنفة حسب النوع.",
    moviesRegionAll = "الكل",
    moviesRegionInternational = "عالمية",
    moviesRegionHollywood = "هوليوود",
    moviesRegionFrench = "فرنسية",
    moviesRegionArabic = "عربية",
    moviesRegionMoroccan = "مغربية",
    moviesGenreAll = "كل الأنواع",
    moviesGenreLabel = { genre ->
        when (genre.lowercase()) {
            "action" -> "أكشن"
            "comedy" -> "كوميديا"
            "drama" -> "دراما"
            "horror" -> "رعب"
            "sci-fi", "science fiction" -> "خيال علمي"
            "animation" -> "أنمي/رسوم"
            "adventure" -> "مغامرة"
            else -> genre
        }
    },
    moviesPlayTestNote = "تجربة HLS",
    moviesLicenseNote = "أضف مصادر مرخّصة لتشغيل الفيلم مباشرة داخل HI TV.",
    minutesShort = { "$it د" },
    allChannelsTitle = "جميع القنوات",
    favoritesTitle = "المفضلة",
    searchPlaceholder = "ابحث عن قناة أو دولة أو تصنيف...",
    clearSearch = "مسح",
    filterAll = "الكل",
    filterFavorites = "المفضلة",
    filterWorkingOnly = "إخفاء المعطلة",
    emptyChannelsTitle = "لا توجد قنوات مطابقة",
    emptyChannelsBody = "جرّب كلمة بحث أخرى أو امسح الفلاتر الحالية.",
    emptyFavoritesTitle = "قائمة المفضلة فارغة",
    emptyFavoritesBody = "اضغط على أيقونة النجمة لإضافة قنواتك المفضلة هنا.",
    loadErrorTitle = "حدث خطأ أثناء التحميل",
    retry = "إعادة المحاولة",
    verifyNow = "فحص الحالة",
    checkingStatus = "جاري الفحص...",
    statusVerifiedLive = "مباشر مؤكد",
    statusNotConfigured = "بانتظار الرابط",
    statusAuthRequired = "يتطلب تفويضاً",
    statusUnavailable = "غير متاح",
    addToFavorites = "إضافة إلى المفضلة",
    removeFromFavorites = "إزالة من المفضلة",
    back = "رجوع",
    liveBadge = "مباشر",
    playerLoading = "جاري الاتصال بالبث...",
    playerReconnecting = "إعادة الاتصال تلقائياً...",
    playerPlay = "تشغيل",
    playerPause = "إيقاف مؤقت",
    playerNext = "القناة التالية",
    playerPrevious = "القناة السابقة",
    playerVolume = "الصوت",
    playerQuality = "الجودة",
    playerQualityAuto = "تلقائي",
    playerErrorTitle = "تعذر تشغيل البث",
    playerErrorGeneric = "تحقق من الاتصال بالإنترنت أو من صلاحية الرابط ثم أعد المحاولة.",
    playerEmptyUrlTitle = "مصدر البث غير مضاف بعد",
    playerEmptyUrlBody = "لم تتم إضافة رابط بث رسمي أو مرخّص لهذه القناة. أضف الرابط في ملف JSON الخاص بك أو قم بتهيئة بيانات API الرسمية في الإعدادات.",
    playerSnrtAuthTitle = "تكامل SNRT الرسمي (اختياري)",
    playerSnrtAuthBody = "التطبيق يعمل بالكامل بدون بيانات SNRT API. لا يخزّن HI TV أي مفاتيح سرية داخل التطبيق ولا يتجاوز أنظمة الحماية/DRM. لتفعيل البث الرسمي مستقبلاً عبر خادمك الوسيط الآمن، افتح: الإعدادات ← إعدادات الإدارة (SNRT API).",
    playerPaidAuthTitle = "قناة رياضية تتطلب اشتراكاً رسمياً",
    playerPaidAuthBody = "هذه القناة محمية وتتطلب اشتراكاً وتفويضاً رسمياً من المزود. لا يحاكي HI TV أو يزيف الوصول إلى القنوات المدفوعة.",
    playerYoutubeInvalid = "رابط YouTube غير صالح للتضمين الرسمي.",
    playerWebError = "تعذر تحميل صفحة البث الرسمية.",
    playerEnterFullscreen = "ملء الشاشة",
    playerExitFullscreen = "إنهاء ملء الشاشة",
    playerTypeHls = "HLS",
    playerTypeYoutube = "YouTube",
    playerTypeWeb = "Web",
    playerOfflineNotice = "لا يوجد اتصال بالإنترنت — ستتم إعادة المحاولة تلقائياً عند عودته.",
    settingsTitle = "الإعدادات",
    languageSection = "اللغة والاتجاه",
    languageArabic = "العربية (RTL)",
    languageFrench = "Français (LTR)",
    snrtApiSection = "إعدادات الإدارة (SNRT API اختياري)",
    snrtApiConfigured = "خادم SNRT الوسيط مفعّل",
    snrtApiNotConfigured = "الوضع المستقل (لا حاجة لمفاتيح API)",
    snrtApiHelper = "لا يتم تخزين أي مفاتيح سرية داخل APK. اضغط هنا لفتح صفحة الإدارة وإعداد رابط خادم وسيط رسمي مستقبلاً.",
    catalogSection = "مصدر القنوات (5,000+ JSON)",
    remoteUrlLabel = "رابط ملف JSON البعيد",
    remoteUrlPlaceholder = "https://example.com/channels.json",
    remoteUrlHelper = "يتم التخزين محلياً في Room مع Paging 3 وإخفاء القنوات غير المفعّلة (enabled = false).",
    saveAndRefresh = "حفظ وتحديث",
    refreshNow = "تحديث الآن",
    resetSample = "استعادة القائمة التجريبية",
    totalCachedLabel = { "القنوات المفعّلة في الذاكرة: $it" },
    totalFavoritesLabel = { "عدد المفضلة: $it" },
    lastUpdatedLabel = { "آخر تحديث: $it" },
    neverSynced = "لم يتم التحديث بعد",
    urlInvalidHttps = "يرجى إدخال رابط يبدأ بـ https://",
    openFavorites = "فتح المفضلة",
    aboutSection = "حول التطبيق",
    aboutDeveloperLabel = "المطور: HICHAM KHIAM (HICHAM KM) • الإصدار 2.0",
    categoryLabel = { raw ->
        when (HiTvCategory.normalize(raw)) {
            HiTvCategory.NEWS.key -> "أخبار"
            HiTvCategory.SPORTS.key -> "رياضة"
            HiTvCategory.DOCUMENTARY.key -> "وثائقي"
            HiTvCategory.MOVIES.key -> "أفلام"
            HiTvCategory.ENTERTAINMENT.key -> "ترفيه"
            HiTvCategory.KIDS.key -> "أطفال"
            HiTvCategory.MUSIC.key -> "موسيقى"
            HiTvCategory.CULTURE.key -> "ثقافة"
            else -> "عامة"
        }
    },
    countryLabel = { raw ->
        when (raw.trim().lowercase()) {
            "morocco", "maroc", "ma", "المغرب" -> "المغرب"
            "algeria", "algérie" -> "الجزائر"
            "tunisia", "tunisie" -> "تونس"
            "egypt", "égypte" -> "مصر"
            "france" -> "فرنسا"
            "germany", "allemagne" -> "ألمانيا"
            "spain", "espagne" -> "إسبانيا"
            "italy", "italie" -> "إيطاليا"
            "uk", "united kingdom" -> "بريطانيا"
            "usa", "united states" -> "أمريكا"
            "canada" -> "كندا"
            "qatar" -> "قطر"
            "saudi arabia", "ksa" -> "السعودية"
            "uae" -> "الإمارات"
            "turkey", "turquie" -> "تركيا"
            "japan", "japon" -> "اليابان"
            "india", "inde" -> "الهند"
            "brazil", "brésil" -> "البرازيل"
            "international", "global", "world" -> "دولية"
            else -> raw
        }
    },
)

private val FrenchHiTvStrings = HiTvStrings(
    appName = "HI TV",
    developerCredit = "Développé par HICHAM KHIAM",
    splashTagline = "Cinéma • Sport • Direct",
    navHome = "Accueil",
    navSports = "Sport",
    navMovies = "Films",
    navChannels = "Chaînes",
    navSettings = "Paramètres",
    featuredBadge = "À LA UNE",
    featuredTitle = "Cinéma sans limites",
    featuredSubtitle = "Streaming TV en direct et catalogue films rapide en rouge et noir.",
    watchNow = "Regarder",
    testStreamCta = "Tester le lecteur HLS",
    moroccoSectionTitle = "Maroc en direct",
    moroccoSectionSubtitle = "Chaînes officielles SNRT, 2M et diffuseurs nationaux",
    recentlyWatchedTitle = "Vus récemment",
    popularChannelsTitle = "Chaînes populaires",
    sportsSectionTitle = "Chaînes sportives",
    moviesSectionTitle = "Films internationaux et marocains",
    documentarySectionTitle = "Programmes documentaires",
    newsSectionTitle = "Chaînes d'info",
    countriesSectionTitle = "Pays (18+)",
    categoriesSectionTitle = "Catégories",
    viewAll = "Tout voir",
    channelsCount = { "$it chaînes" },
    syncRefreshing = "Actualisation du catalogue...",
    syncSuccessRemote = { "Mis à jour : $it chaînes actives" },
    syncSuccessSample = { "Catalogue local chargé ($it chaînes)" },
    syncErrorPrefix = "Échec de mise à jour : ",
    sportsHeroTitle = "Centre Sportif",
    sportsHeroSubtitle = "Arryadia, Arryadia TNT, Eurosport et services autorisés.",
    sportsMoroccanSection = "Sport Marocain (SNRT)",
    sportsAuthorizedSection = "Chaînes sportives sur abonnement",
    sportsInternationalSection = "Sport International",
    sportsAuthBadge = "Abonnement requis",
    sportsAuthNote = "HI TV ne simule jamais l'accès aux chaînes payantes. Une authentification officielle auprès du diffuseur est requise.",
    moviesHeroTitle = "Catalogue Cinéma",
    moviesHeroSubtitle = "International, Hollywood, français, arabe et marocain par genre.",
    moviesRegionAll = "Tout",
    moviesRegionInternational = "International",
    moviesRegionHollywood = "Hollywood",
    moviesRegionFrench = "Français",
    moviesRegionArabic = "Arabe",
    moviesRegionMoroccan = "Marocain",
    moviesGenreAll = "Tous genres",
    moviesGenreLabel = { genre ->
        when (genre.lowercase()) {
            "action" -> "Action"
            "comedy" -> "Comédie"
            "drama" -> "Drame"
            "horror" -> "Horreur"
            "sci-fi", "science fiction" -> "Science-fiction"
            "animation" -> "Animation"
            "adventure" -> "Aventure"
            else -> genre
        }
    },
    moviesPlayTestNote = "Test HLS",
    moviesLicenseNote = "Ajoutez une source sous licence pour lire ce film dans HI TV.",
    minutesShort = { "$it min" },
    allChannelsTitle = "Toutes les chaînes",
    favoritesTitle = "Favoris",
    searchPlaceholder = "Rechercher chaîne, pays ou catégorie...",
    clearSearch = "Effacer",
    filterAll = "Tout",
    filterFavorites = "Favoris",
    filterWorkingOnly = "Masquer cassées",
    emptyChannelsTitle = "Aucune chaîne trouvée",
    emptyChannelsBody = "Essayez une autre recherche ou effacez les filtres.",
    emptyFavoritesTitle = "Aucun favori",
    emptyFavoritesBody = "Appuyez sur l'étoile d'une chaîne pour l'ajouter ici.",
    loadErrorTitle = "Erreur de chargement",
    retry = "Réessayer",
    verifyNow = "Vérifier",
    checkingStatus = "Vérification...",
    statusVerifiedLive = "DIRECT vérifié",
    statusNotConfigured = "URL à configurer",
    statusAuthRequired = "Autorisation requise",
    statusUnavailable = "Indisponible",
    addToFavorites = "Ajouter aux favoris",
    removeFromFavorites = "Retirer des favoris",
    back = "Retour",
    liveBadge = "DIRECT",
    playerLoading = "Connexion au flux...",
    playerReconnecting = "Reconnexion automatique...",
    playerPlay = "Lire",
    playerPause = "Pause",
    playerNext = "Chaîne suivante",
    playerPrevious = "Chaîne précédente",
    playerVolume = "Volume",
    playerQuality = "Qualité",
    playerQualityAuto = "Auto",
    playerErrorTitle = "Lecture impossible",
    playerErrorGeneric = "Vérifiez votre connexion Internet ou l'URL puis réessayez.",
    playerEmptyUrlTitle = "Source non configurée",
    playerEmptyUrlBody = "Aucune source officielle ou sous licence n'a encore été ajoutée pour cette chaîne. Ajoutez vos URL dans le fichier JSON via les Paramètres.",
    playerSnrtAuthTitle = "Intégration SNRT officielle (optionnelle)",
    playerSnrtAuthBody = "HI TV fonctionne intégralement sans identifiants SNRT API. Aucun secret n'est embarqué dans l'APK et aucune protection DRM n'est contournée. Pour connecter un futur proxy backend sécurisé : Paramètres → Admin API.",
    playerPaidAuthTitle = "Abonnement officiel requis",
    playerPaidAuthBody = "Cette chaîne sportive est protégée et requiert un abonnement officiel auprès du diffuseur. HI TV ne simule pas l'accès payant.",
    playerYoutubeInvalid = "URL YouTube invalide pour le lecteur intégré officiel.",
    playerWebError = "Impossible de charger la page officielle du diffuseur.",
    playerEnterFullscreen = "Plein écran",
    playerExitFullscreen = "Quitter plein écran",
    playerTypeHls = "HLS",
    playerTypeYoutube = "YouTube",
    playerTypeWeb = "Web",
    playerOfflineNotice = "Hors ligne — reconnexion automatique dès le retour du réseau.",
    settingsTitle = "Paramètres",
    languageSection = "Langue et direction",
    languageArabic = "العربية (RTL)",
    languageFrench = "Français (LTR)",
    snrtApiSection = "Admin API (SNRT optionnel)",
    snrtApiConfigured = "Proxy backend SNRT activé",
    snrtApiNotConfigured = "Mode autonome (aucune clé requise)",
    snrtApiHelper = "Aucun secret n'est stocké dans l'APK. Appuyez ici pour ouvrir la page Admin et configurer un futur proxy backend HTTPS.",
    catalogSection = "Source JSON (5 000+ chaînes)",
    remoteUrlLabel = "URL du fichier JSON distant",
    remoteUrlPlaceholder = "https://example.com/channels.json",
    remoteUrlHelper = "Mis en cache dans Room avec Paging 3. Les chaînes désactivées (enabled = false) sont masquées.",
    saveAndRefresh = "Enregistrer et actualiser",
    refreshNow = "Actualiser maintenant",
    resetSample = "Restaurer l'exemple",
    totalCachedLabel = { "Chaînes actives en cache : $it" },
    totalFavoritesLabel = { "Favoris enregistrés : $it" },
    lastUpdatedLabel = { "Dernière mise à jour : $it" },
    neverSynced = "Jamais synchronisé",
    urlInvalidHttps = "Veuillez saisir une URL commençant par https://",
    openFavorites = "Ouvrir les favoris",
    aboutSection = "À propos",
    aboutDeveloperLabel = "Développeur : HICHAM KHIAM (HICHAM KM) • Version 2.0",
    categoryLabel = { raw ->
        when (HiTvCategory.normalize(raw)) {
            HiTvCategory.NEWS.key -> "Infos"
            HiTvCategory.SPORTS.key -> "Sport"
            HiTvCategory.DOCUMENTARY.key -> "Documentaire"
            HiTvCategory.MOVIES.key -> "Films"
            HiTvCategory.ENTERTAINMENT.key -> "Divertissement"
            HiTvCategory.KIDS.key -> "Enfants"
            HiTvCategory.MUSIC.key -> "Musique"
            HiTvCategory.CULTURE.key -> "Culture"
            else -> "Général"
        }
    },
    countryLabel = { raw ->
        when (raw.trim().lowercase()) {
            "morocco", "maroc", "ma", "المغرب" -> "Maroc"
            "algeria", "algérie" -> "Algérie"
            "tunisia", "tunisie" -> "Tunisie"
            "egypt", "égypte" -> "Égypte"
            "france" -> "France"
            "germany", "allemagne" -> "Allemagne"
            "spain", "espagne" -> "Espagne"
            "italy", "italie" -> "Italie"
            "uk", "united kingdom" -> "Royaume-Uni"
            "usa", "united states" -> "États-Unis"
            "canada" -> "Canada"
            "qatar" -> "Qatar"
            "saudi arabia", "ksa" -> "Arabie saoudite"
            "uae" -> "Émirats"
            "turkey", "turquie" -> "Turquie"
            "japan", "japon" -> "Japon"
            "india", "inde" -> "Inde"
            "brazil", "brésil" -> "Brésil"
            "international", "global", "world" -> "International"
            else -> raw
        }
    },
)

fun hiTvStringsFor(language: AppLanguage): HiTvStrings = when (language) {
    AppLanguage.ARABIC -> ArabicHiTvStrings
    AppLanguage.FRENCH -> FrenchHiTvStrings
}

val LocalHiTvStrings = staticCompositionLocalOf { ArabicHiTvStrings }
