package com.example.ui.i18n

import androidx.compose.runtime.staticCompositionLocalOf
import com.example.data.local.AppLanguage
import com.example.data.model.ArabicSubCategory
import com.example.data.model.ChannelCategory
import com.example.data.model.SportsSubCategory

data class NovaStrings(
    val appName: String,
    val developerCredit: String,
    val tagline: String,
    // Nav
    val navHome: String,
    val navChannels: String,
    val navCountries: String,
    val navFavorites: String,
    val navSearch: String,
    // Home & Quick Sections
    val heroTitle: String,
    val heroSubtitle: String,
    val exploreAll: String,
    val quickCategories: String,
    val featuredChannels: String,
    val seeAll: String,
    val sportsTitle: String,
    val newsTitle: String,
    val moviesEntTitle: String,
    val kidsTitle: String,
    val countriesTitle: String,
    val allChannelsTitle: String,
    val searchTitle: String,
    val favoritesTitle: String,
    val settingsTitle: String,
    val aboutTitle: String,
    // Arabic TV & Sports Center
    val arabicTvTitle: String,
    val arabicTvSubtitle: String,
    val sportsCenterTitle: String,
    val sportsCenterSubtitle: String,
    val arabicSportsOnly: String,
    val openBeinMena: String,
    val loadMoreLabel: (Int) -> String,
    val catalogStatsTitle: String,
    val statDiscovered: String,
    val statUnique: String,
    val statArabic: String,
    val statSports: String,
    val statMorocco: String,
    val statPlayable: String,
    val statVerifiedLive: String,
    val statUnavailable: String,
    val statAuthorized: String,
    val statExternalApp: String,
    // Morocco & beIN Sections
    val moroccoTitle: String,
    val moroccoSubtitle: String,
    val moroccoLiveBadgeCount: (Int) -> String,
    val moroccoDisclaimer: String,
    val moroccoScopeAll: String,
    val moroccoScopeMorocco: String,
    val moroccoScopeInternational: String,
    val moroccoFavoritesOnly: String,
    val sortDefault: String,
    val sortAvailability: String,
    val sortName: String,
    val lastCheckedLabel: String,
    val beinTitle: String,
    val beinSubtitle: String,
    val beinFreeSection: String,
    val beinPremiumSection: String,
    val beinDisclaimer: String,
    val openOfficialApp: String,
    val openOfficialWeb: String,
    val officialPortalOnly: String,
    val latencyNote: String,
    // Filters & Search
    val searchHint: String,
    val searchMoroccoHint: String,
    val filterCategory: String,
    val filterCountry: String,
    val filterLanguage: String,
    val allLabel: String,
    val clearFilters: String,
    val channelsCount: (Int) -> String,
    val countriesCount: (Int) -> String,
    // Exact Live Availability Statuses
    val statusVerifiedLive: String,
    val statusPlayableUnverified: String,
    val statusOffline: String,
    val statusBrokenStream: String,
    val statusSubscriptionRequired: String,
    val statusRegionRestricted: String,
    val statusNotAuthorized: String,
    val statusHttpBlocked: String,
    val verifyStreams: String,
    val verifying: String,
    // Video Player
    val playerBuffering: String,
    val playerErrorTitle: String,
    val playerErrorHttp: String,
    val playerErrorNoStream: String,
    val playerErrorSubscription: String,
    val playerErrorGeneric: String,
    val playerRetry: String,
    val playerFullscreen: String,
    val playerExitFullscreen: String,
    val playerVolume: String,
    val playerMute: String,
    val playerLiveBadge: String,
    val playerCheckStatus: String,
    // Empty & Error states
    val loadingCatalog: String,
    val loadingCatalogSub: String,
    val errorLoadCatalog: String,
    val retry: String,
    val noChannelsMatch: String,
    val noChannelsMatchSub: String,
    val noFavoritesTitle: String,
    val noFavoritesSub: String,
    val offlineCacheNotice: String,
    // Settings
    val languageSection: String,
    val securitySection: String,
    val httpsOnlyTitle: String,
    val httpsOnlyDesc: String,
    val catalogSection: String,
    val catalogSourceLabel: String,
    val cachedChannelsLabel: (Int) -> String,
    val refreshCatalog: String,
    val clearCache: String,
    val cacheCleared: String,
    val legalSection: String,
    val legalNoticeBody: String,
    // About
    val aboutVersion: String,
    val aboutSummary: String,
    val aboutDisclaimerTitle: String,
    val aboutDisclaimerBody: String,
    // Categories
    val categoryName: (ChannelCategory) -> String,
    val sportsSubName: (SportsSubCategory) -> String,
    val arabicSubName: (ArabicSubCategory) -> String,
)

private val EnglishNovaStrings = NovaStrings(
    appName = "NOVATV",
    developerCredit = "Developed by HICHAM KM",
    tagline = "Worldwide Live TV Directory",
    navHome = "Home",
    navChannels = "Channels",
    navCountries = "Countries",
    navFavorites = "Favorites",
    navSearch = "Search",
    heroTitle = "Explore Global Live TV",
    heroSubtitle = "Global, Arabic, Sports & Moroccan channels discovered live from IPTV-org.",
    exploreAll = "Browse All",
    quickCategories = "Categories",
    featuredChannels = "Featured Channels",
    seeAll = "See all",
    sportsTitle = "Sports Center",
    newsTitle = "News Channels",
    moviesEntTitle = "Movies & Entertainment",
    kidsTitle = "Kids Channels",
    countriesTitle = "Countries",
    allChannelsTitle = "All Channels",
    searchTitle = "Search & Filter",
    favoritesTitle = "Favorites",
    settingsTitle = "Settings",
    aboutTitle = "About NOVATV",
    arabicTvTitle = "ARABIC TV | القنوات العربية",
    arabicTvSubtitle = "News, movies, kids, culture, sports & MENA countries.",
    sportsCenterTitle = "SPORTS CENTER | مركز الرياضة",
    sportsCenterSubtitle = "Football, basketball, tennis, motorsport, combat & Arabic sports.",
    arabicSportsOnly = "Arabic Sports",
    openBeinMena = "beIN SPORTS MENA",
    loadMoreLabel = { "Load more ($it remaining)" },
    catalogStatsTitle = "Live Catalog Statistics",
    statDiscovered = "Discovered entries",
    statUnique = "Unique channels",
    statArabic = "Arabic channels",
    statSports = "Sports channels",
    statMorocco = "Moroccan channels",
    statPlayable = "Playable (HTTPS)",
    statVerifiedLive = "Verified LIVE",
    statUnavailable = "Offline / Broken / Blocked",
    statAuthorized = "Authorized for redistribution",
    statExternalApp = "Require external official app",
    moroccoTitle = "MOROCCO LIVE TV | قنوات المغرب",
    moroccoSubtitle = "SNRT Live, 2M, Medi1 TV, Télé Maroc & dynamic ma.m3u discovery.",
    moroccoLiveBadgeCount = { "$it verified LIVE" },
    moroccoDisclaimer = "Sources: Official broadcasters (snrtlive.ma, 2m.ma, medi1tv.com, telemaroc.tv) & iptv-org ma.m3u. Streams are verified via HLS manifest & segment probes (VOD or >=30m delayed feeds are never marked VERIFIED LIVE). Normal internet streaming latency applies.",
    moroccoScopeAll = "All",
    moroccoScopeMorocco = "Morocco 🇲🇦",
    moroccoScopeInternational = "International",
    moroccoFavoritesOnly = "Favorites",
    sortDefault = "Default",
    sortAvailability = "Availability",
    sortName = "Name",
    lastCheckedLabel = "Auto-monitored",
    beinTitle = "BEIN SPORTS MENA | بين سبورت العربية",
    beinSubtitle = "Free-to-air news & official beIN CONNECT MENA access.",
    beinFreeSection = "Free-to-Air / Official Channels",
    beinPremiumSection = "Subscription Channels (Official App)",
    beinDisclaimer = "NOVATV never uses pirated streams or bypasses DRM/subscriptions. Premium beIN SPORTS channels open directly in the official beIN MENA app or website.",
    openOfficialApp = "Open Official App",
    openOfficialWeb = "Official Website",
    officialPortalOnly = "Official portal",
    latencyNote = "Note: Normal broadcast and internet streaming delays may occur. NOVATV never claims zero latency or fakes VERIFIED LIVE status.",
    searchHint = "Search channel, country, language...",
    searchMoroccoHint = "Search Moroccan channels...",
    filterCategory = "Category",
    filterCountry = "Country",
    filterLanguage = "Language",
    allLabel = "All",
    clearFilters = "Clear",
    channelsCount = { "$it channels" },
    countriesCount = { "$it countries" },
    statusVerifiedLive = "VERIFIED LIVE",
    statusPlayableUnverified = "PLAYABLE — LIVE STATUS UNVERIFIED",
    statusOffline = "OFFLINE",
    statusBrokenStream = "BROKEN STREAM",
    statusSubscriptionRequired = "SUBSCRIPTION REQUIRED",
    statusRegionRestricted = "REGION RESTRICTED",
    statusNotAuthorized = "NOT AUTHORIZED FOR REDISTRIBUTION",
    statusHttpBlocked = "HTTP BLOCKED",
    verifyStreams = "Check Live",
    verifying = "Checking...",
    playerBuffering = "Connecting to live stream...",
    playerErrorTitle = "Playback Unavailable",
    playerErrorHttp = "This stream uses insecure HTTP and is blocked by secure network policy. Try an HTTPS channel.",
    playerErrorNoStream = "No verified direct live stream URL is currently available for this channel. Use the official broadcaster website or app below.",
    playerErrorSubscription = "This channel requires an official subscription. Open the official broadcaster app or website to watch legally.",
    playerErrorGeneric = "Could not play this stream right now. It may be offline, broken, geo-restricted, or unsupported.",
    playerRetry = "Retry",
    playerFullscreen = "Fullscreen",
    playerExitFullscreen = "Exit Fullscreen",
    playerVolume = "Volume",
    playerMute = "Mute",
    playerLiveBadge = "LIVE",
    playerCheckStatus = "Verify Live",
    loadingCatalog = "Syncing Global IPTV-org Catalog",
    loadingCatalogSub = "Merging global, Arabic, sports & Morocco playlists over HTTPS...",
    errorLoadCatalog = "Unable to load channel directory. Check your connection and retry.",
    retry = "Retry",
    noChannelsMatch = "No channels found",
    noChannelsMatchSub = "Try adjusting your search query, category, country, language, or HTTPS filter.",
    noFavoritesTitle = "No favorite channels yet",
    noFavoritesSub = "Tap the star on any channel card to save it here for instant access.",
    offlineCacheNotice = "Showing cached catalog (offline or source busy).",
    languageSection = "Language & Layout",
    securitySection = "Stream Security",
    httpsOnlyTitle = "HTTPS Streams Only",
    httpsOnlyDesc = "Show only encrypted HTTPS streams compatible with secure Android playback.",
    catalogSection = "Channel Catalog",
    catalogSourceLabel = "Sources: index.m3u, ara.m3u, sports.m3u, ma.m3u",
    cachedChannelsLabel = { "Cached channels: $it" },
    refreshCatalog = "Refresh Catalog",
    clearCache = "Clear Cache",
    cacheCleared = "Cache cleared",
    legalSection = "Authorized Use & Rights Notice",
    legalNoticeBody = "A publicly accessible M3U link does NOT grant redistribution rights. Always respect copyright, geo-restrictions, and official broadcaster terms. NOVATV never bypasses DRM.",
    aboutVersion = "Version 1.0",
    aboutSummary = "A worldwide free-to-watch TV channel directory.",
    aboutDisclaimerTitle = "Legal & Broadcast Notice",
    aboutDisclaimerBody = "NOVATV acts strictly as a media player and public directory index. Stream availability varies by region and broadcaster status; not every listed channel is guaranteed to play.",
    categoryName = { cat ->
        when (cat) {
            ChannelCategory.ALL -> "All"
            ChannelCategory.SPORTS -> "Sports"
            ChannelCategory.NEWS -> "News"
            ChannelCategory.MOVIES -> "Movies"
            ChannelCategory.ENTERTAINMENT -> "Entertainment"
            ChannelCategory.KIDS -> "Kids"
            ChannelCategory.DOCUMENTARY -> "Documentary"
            ChannelCategory.MUSIC -> "Music"
            ChannelCategory.GENERAL -> "General TV"
            ChannelCategory.LOCAL -> "Local"
        }
    },
    sportsSubName = { sub ->
        when (sub) {
            SportsSubCategory.ALL -> "All Sports"
            SportsSubCategory.FOOTBALL -> "Football"
            SportsSubCategory.BASKETBALL -> "Basketball"
            SportsSubCategory.TENNIS -> "Tennis"
            SportsSubCategory.MOTORSPORT -> "Motorsport"
            SportsSubCategory.COMBAT -> "Combat"
            SportsSubCategory.ATHLETICS -> "Athletics"
            SportsSubCategory.OTHER -> "Other"
        }
    },
    arabicSubName = { sub ->
        when (sub) {
            ArabicSubCategory.ALL -> "All"
            ArabicSubCategory.NEWS -> "News"
            ArabicSubCategory.ENTERTAINMENT -> "Entertainment"
            ArabicSubCategory.MOVIES -> "Movies"
            ArabicSubCategory.KIDS -> "Kids"
            ArabicSubCategory.DOCUMENTARY -> "Documentary"
            ArabicSubCategory.CULTURE -> "Culture"
            ArabicSubCategory.RELIGIOUS -> "Religious"
            ArabicSubCategory.SPORTS -> "Sports"
        }
    },
)

private val FrenchNovaStrings = NovaStrings(
    appName = "NOVATV",
    developerCredit = "Développé par HICHAM KM",
    tagline = "Annuaire Mondial TV en Direct",
    navHome = "Accueil",
    navChannels = "Chaînes",
    navCountries = "Pays",
    navFavorites = "Favoris",
    navSearch = "Recherche",
    heroTitle = "Explorez la TV Mondiale",
    heroSubtitle = "Chaînes mondiales, arabes, sport et marocaines via IPTV-org.",
    exploreAll = "Tout voir",
    quickCategories = "Catégories",
    featuredChannels = "Chaînes en vedette",
    seeAll = "Tout voir",
    sportsTitle = "Centre Sportif",
    newsTitle = "Chaînes Infos",
    moviesEntTitle = "Films & Divertissement",
    kidsTitle = "Chaînes Enfants",
    countriesTitle = "Pays",
    allChannelsTitle = "Toutes les chaînes",
    searchTitle = "Recherche & Filtres",
    favoritesTitle = "Favoris",
    settingsTitle = "Paramètres",
    aboutTitle = "À propos de NOVATV",
    arabicTvTitle = "ARABIC TV | القنوات العربية",
    arabicTvSubtitle = "Infos, films, enfants, culture, sport et pays MENA.",
    sportsCenterTitle = "SPORTS CENTER | مركز الرياضة",
    sportsCenterSubtitle = "Football, basket, tennis, sports mécaniques et combat.",
    arabicSportsOnly = "Sport Arabe",
    openBeinMena = "beIN SPORTS MENA",
    loadMoreLabel = { "Charger plus ($it restantes)" },
    catalogStatsTitle = "Statistiques du catalogue",
    statDiscovered = "Entrées découvertes",
    statUnique = "Chaînes uniques",
    statArabic = "Chaînes arabes",
    statSports = "Chaînes sport",
    statMorocco = "Chaînes marocaines",
    statPlayable = "Lisibles (HTTPS)",
    statVerifiedLive = "DIRECT vérifié",
    statUnavailable = "Hors ligne / Cassées / Bloquées",
    statAuthorized = "Autorisées à la redistribution",
    statExternalApp = "App officielle requise",
    moroccoTitle = "MOROCCO LIVE TV | قنوات المغرب",
    moroccoSubtitle = "SNRT Live, 2M, Medi1 TV, Télé Maroc et source ma.m3u.",
    moroccoLiveBadgeCount = { "$it DIRECT vérifié" },
    moroccoDisclaimer = "Sources : Diffuseurs officiels (snrtlive.ma, 2m.ma, medi1tv.com, telemaroc.tv) et iptv-org ma.m3u. Les flux VOD ou différés ≥30 min ne sont jamais marqués DIRECT VÉRIFIÉ. Une latence normale s'applique.",
    moroccoScopeAll = "Tout",
    moroccoScopeMorocco = "Maroc 🇲🇦",
    moroccoScopeInternational = "International",
    moroccoFavoritesOnly = "Favoris",
    sortDefault = "Défaut",
    sortAvailability = "Disponibilité",
    sortName = "Nom",
    lastCheckedLabel = "Surveillance auto",
    beinTitle = "BEIN SPORTS MENA | بين سبورت العربية",
    beinSubtitle = "Chaînes gratuites et accès officiel beIN CONNECT MENA.",
    beinFreeSection = "Chaînes Gratuites / Officielles",
    beinPremiumSection = "Chaînes avec Abonnement (App Officielle)",
    beinDisclaimer = "NOVATV n'utilise jamais de flux piratés et ne contourne ni les DRM ni les abonnements. Les chaînes premium s'ouvrent via l'application ou le site officiel beIN.",
    openOfficialApp = "Ouvrir l'app officielle",
    openOfficialWeb = "Site officiel",
    officialPortalOnly = "Portail officiel",
    latencyNote = "Remarque : des délais normaux de diffusion Internet peuvent exister. Le statut DIRECT VÉRIFIÉ n'est jamais simulé.",
    searchHint = "Rechercher chaîne, pays, langue...",
    searchMoroccoHint = "Rechercher une chaîne marocaine...",
    filterCategory = "Catégorie",
    filterCountry = "Pays",
    filterLanguage = "Langue",
    allLabel = "Tout",
    clearFilters = "Effacer",
    channelsCount = { "$it chaînes" },
    countriesCount = { "$it pays" },
    statusVerifiedLive = "DIRECT VÉRIFIÉ",
    statusPlayableUnverified = "LISIBLE — STATUT NON VÉRIFIÉ",
    statusOffline = "HORS LIGNE",
    statusBrokenStream = "FLUX CASSÉ",
    statusSubscriptionRequired = "ABONNEMENT REQUIS",
    statusRegionRestricted = "GÉO-RESTREINT",
    statusNotAuthorized = "REDISTRIBUTION NON AUTORISÉE",
    statusHttpBlocked = "HTTP BLOQUÉ",
    verifyStreams = "Vérifier",
    verifying = "Vérification...",
    playerBuffering = "Connexion au flux en direct...",
    playerErrorTitle = "Lecture impossible",
    playerErrorHttp = "Ce flux utilise HTTP non sécurisé et est bloqué. Essayez une chaîne HTTPS.",
    playerErrorNoStream = "Aucun flux direct vérifié n'est disponible pour cette chaîne. Ouvrez le site ou l'application officielle ci-dessous.",
    playerErrorSubscription = "Cette chaîne nécessite un abonnement officiel. Utilisez l'application ou le site officiel du diffuseur.",
    playerErrorGeneric = "Impossible de lire ce flux actuellement (hors ligne, cassé, géo-bloqué ou non supporté).",
    playerRetry = "Réessayer",
    playerFullscreen = "Plein écran",
    playerExitFullscreen = "Quitter plein écran",
    playerVolume = "Volume",
    playerMute = "Muet",
    playerLiveBadge = "DIRECT",
    playerCheckStatus = "Vérifier le direct",
    loadingCatalog = "Synchronisation IPTV-org",
    loadingCatalogSub = "Fusion des listes globale, arabe, sport et Maroc via HTTPS...",
    errorLoadCatalog = "Impossible de charger l'annuaire. Vérifiez votre connexion.",
    retry = "Réessayer",
    noChannelsMatch = "Aucune chaîne trouvée",
    noChannelsMatchSub = "Essayez de modifier la recherche, le pays, la catégorie ou le filtre HTTPS.",
    noFavoritesTitle = "Aucun favori",
    noFavoritesSub = "Appuyez sur l'étoile d'une chaîne pour la retrouver facilement ici.",
    offlineCacheNotice = "Affichage du catalogue en cache (hors ligne ou source occupée).",
    languageSection = "Langue et direction",
    securitySection = "Sécurité des flux",
    httpsOnlyTitle = "Flux HTTPS uniquement",
    httpsOnlyDesc = "Afficher uniquement les flux chiffrés HTTPS compatibles Android.",
    catalogSection = "Catalogue des chaînes",
    catalogSourceLabel = "Sources : index.m3u, ara.m3u, sports.m3u, ma.m3u",
    cachedChannelsLabel = { "Chaînes en cache : $it" },
    refreshCatalog = "Actualiser",
    clearCache = "Vider le cache",
    cacheCleared = "Cache vidé",
    legalSection = "Droits et utilisation autorisée",
    legalNoticeBody = "Un lien M3U public n'accorde PAS automatiquement les droits de redistribution. Respectez les droits d'auteur et restrictions géographiques. NOVATV ne contourne jamais les DRM.",
    aboutVersion = "Version 1.0",
    aboutSummary = "Un annuaire mondial de chaînes TV gratuites.",
    aboutDisclaimerTitle = "Mentions légales",
    aboutDisclaimerBody = "NOVATV est un lecteur multimédia et annuaire public. La disponibilité varie selon la région et le diffuseur.",
    categoryName = { cat ->
        when (cat) {
            ChannelCategory.ALL -> "Tout"
            ChannelCategory.SPORTS -> "Sport"
            ChannelCategory.NEWS -> "Infos"
            ChannelCategory.MOVIES -> "Films"
            ChannelCategory.ENTERTAINMENT -> "Divertissement"
            ChannelCategory.KIDS -> "Enfants"
            ChannelCategory.DOCUMENTARY -> "Documentaire"
            ChannelCategory.MUSIC -> "Musique"
            ChannelCategory.GENERAL -> "Généraliste"
            ChannelCategory.LOCAL -> "Locale"
        }
    },
    sportsSubName = { sub ->
        when (sub) {
            SportsSubCategory.ALL -> "Tous sports"
            SportsSubCategory.FOOTBALL -> "Football"
            SportsSubCategory.BASKETBALL -> "Basket"
            SportsSubCategory.TENNIS -> "Tennis"
            SportsSubCategory.MOTORSPORT -> "Auto/Moto"
            SportsSubCategory.COMBAT -> "Combat"
            SportsSubCategory.ATHLETICS -> "Athlétisme"
            SportsSubCategory.OTHER -> "Autres"
        }
    },
    arabicSubName = { sub ->
        when (sub) {
            ArabicSubCategory.ALL -> "Tout"
            ArabicSubCategory.NEWS -> "Infos"
            ArabicSubCategory.ENTERTAINMENT -> "Divertissement"
            ArabicSubCategory.MOVIES -> "Films"
            ArabicSubCategory.KIDS -> "Enfants"
            ArabicSubCategory.DOCUMENTARY -> "Documentaire"
            ArabicSubCategory.CULTURE -> "Culture"
            ArabicSubCategory.RELIGIOUS -> "Religieux"
            ArabicSubCategory.SPORTS -> "Sport"
        }
    },
)

private val ArabicNovaStrings = NovaStrings(
    appName = "NOVATV",
    developerCredit = "تطوير: HICHAM KM",
    tagline = "دليل القنوات العالمية المباشرة",
    navHome = "الرئيسية",
    navChannels = "القنوات",
    navCountries = "الدول",
    navFavorites = "المفضلة",
    navSearch = "بحث",
    heroTitle = "استكشف القنوات العالمية",
    heroSubtitle = "القنوات العالمية والعربية والرياضية والمغربية مباشرة من IPTV-org.",
    exploreAll = "تصفح الكل",
    quickCategories = "التصنيفات",
    featuredChannels = "قنوات مميزة",
    seeAll = "عرض الكل",
    sportsTitle = "مركز الرياضة",
    newsTitle = "قنوات الأخبار",
    moviesEntTitle = "الأفلام والترفيه",
    kidsTitle = "قنوات الأطفال",
    countriesTitle = "الدول",
    allChannelsTitle = "جميع القنوات",
    searchTitle = "البحث والتصفية",
    favoritesTitle = "المفضلة",
    settingsTitle = "الإعدادات",
    aboutTitle = "حول NOVATV",
    arabicTvTitle = "القنوات العربية | ARABIC TV",
    arabicTvSubtitle = "الأخبار والأفلام والأطفال والثقافة والرياضة والدول العربية.",
    sportsCenterTitle = "مركز الرياضة | SPORTS CENTER",
    sportsCenterSubtitle = "كرة القدم، السلة، التنس، المحركات، القتال والرياضة العربية.",
    arabicSportsOnly = "الرياضة العربية",
    openBeinMena = "بين سبورت العربية",
    loadMoreLabel = { "تحميل المزيد ($it متبقية)" },
    catalogStatsTitle = "إحصائيات الدليل الحقيقية",
    statDiscovered = "إجمالي القنوات المكتشفة",
    statUnique = "القنوات الفريدة",
    statArabic = "القنوات العربية",
    statSports = "القنوات الرياضية",
    statMorocco = "القنوات المغربية",
    statPlayable = "قابلة للتشغيل (HTTPS)",
    statVerifiedLive = "بث مباشر مؤكد",
    statUnavailable = "غير متاحة / معطلة / محجوبة",
    statAuthorized = "مرخصة لإعادة التوزيع",
    statExternalApp = "تتطلب تطبيقاً رسمياً خارجياً",
    moroccoTitle = "قنوات المغرب | MOROCCO LIVE TV",
    moroccoSubtitle = "قنوات SNRT، دوزيم 2M، ميدي 1 تيفي، تيلي ماروك ومصدر ma.m3u.",
    moroccoLiveBadgeCount = { "$it بث مباشر مؤكد" },
    moroccoDisclaimer = "المصادر: القنوات الرسمية (snrtlive.ma، 2m.ma، medi1tv.com، telemaroc.tv) ودليل iptv-org ma.m3u. يتم فحص قوائم HLS وأجزاء البث فعلياً ولا تُعرض المقاطع المسجلة أو المتأخرة ≥30 دقيقة كبث مباشر.",
    moroccoScopeAll = "الكل",
    moroccoScopeMorocco = "المغرب 🇲🇦",
    moroccoScopeInternational = "الدولية",
    moroccoFavoritesOnly = "المفضلة",
    sortDefault = "الافتراضي",
    sortAvailability = "التوفر",
    sortName = "الاسم",
    lastCheckedLabel = "فحص تلقائي",
    beinTitle = "بين سبورت العربية | BEIN SPORTS MENA",
    beinSubtitle = "القنوات المفتوحة والوصول الرسمي إلى beIN CONNECT MENA.",
    beinFreeSection = "القنوات المفتوحة / الرسمية",
    beinPremiumSection = "القنوات المشفرة (التطبيق الرسمي)",
    beinDisclaimer = "تطبيق NOVATV لا يستخدم روابط مقرصنة ولا يتجاوز أنظمة DRM أو الاشتراكات. القنوات المدفوعة تفتح مباشرة في تطبيق أو موقع beIN الرسمي.",
    openOfficialApp = "فتح التطبيق الرسمي",
    openOfficialWeb = "الموقع الرسمي",
    officialPortalOnly = "البوابة الرسمية",
    latencyNote = "ملاحظة: قد يحدث تأخير طبيعي في البث عبر الإنترنت. لا نضمن تأخيراً صفرياً ولا نزيف حالة البث المباشر.",
    searchHint = "ابحث عن قناة أو دولة أو لغة...",
    searchMoroccoHint = "ابحث في قنوات المغرب...",
    filterCategory = "التصنيف",
    filterCountry = "الدولة",
    filterLanguage = "اللغة",
    allLabel = "الكل",
    clearFilters = "مسح",
    channelsCount = { "$it قناة" },
    countriesCount = { "$it دولة" },
    statusVerifiedLive = "بث مباشر مؤكد",
    statusPlayableUnverified = "قابل للتشغيل — حالة البث غير مؤكدة",
    statusOffline = "غير متصل",
    statusBrokenStream = "رابط معطل",
    statusSubscriptionRequired = "يتطلب اشتراكاً",
    statusRegionRestricted = "مقيدة جغرافياً",
    statusNotAuthorized = "غير مرخص لإعادة التوزيع",
    statusHttpBlocked = "HTTP محجوب",
    verifyStreams = "فحص البث",
    verifying = "جاري الفحص...",
    playerBuffering = "جاري الاتصال بالبث المباشر...",
    playerErrorTitle = "تعذر التشغيل",
    playerErrorHttp = "هذا البث يستخدم HTTP غير الآمن وتم حظره. جرّب قناة تدعم HTTPS.",
    playerErrorNoStream = "لا يتوفر حالياً رابط بث مباشر موثوق لهذه القناة. يمكنك استخدام التطبيق أو الموقع الرسمي أدناه.",
    playerErrorSubscription = "هذه القناة تتطلب اشتراكاً رسمياً. افتح تطبيق أو موقع القناة الرسمي للمشاهدة القانونية.",
    playerErrorGeneric = "تعذر تشغيل هذه القناة حالياً. قد تكون متوقفة أو معطلة أو مقيدة جغرافياً.",
    playerRetry = "إعادة المحاولة",
    playerFullscreen = "ملء الشاشة",
    playerExitFullscreen = "إنهاء ملء الشاشة",
    playerVolume = "الصوت",
    playerMute = "كتم",
    playerLiveBadge = "مباشر",
    playerCheckStatus = "التحقق من البث",
    loadingCatalog = "مزامنة دليل IPTV-org العالمي",
    loadingCatalogSub = "دمج القوائم العالمية والعربية والرياضية والمغربية عبر HTTPS...",
    errorLoadCatalog = "تعذر تحميل دليل القنوات. تحقق من الاتصال وأعد المحاولة.",
    retry = "إعادة المحاولة",
    noChannelsMatch = "لم يتم العثور على قنوات",
    noChannelsMatchSub = "جرّب تغيير البحث أو التصنيف أو الدولة أو اللغة أو فلتر HTTPS.",
    noFavoritesTitle = "قائمة المفضلة فارغة",
    noFavoritesSub = "اضغط على النجمة بجانب أي قناة لحفظها هنا والوصول إليها بسرعة.",
    offlineCacheNotice = "عرض الدليل المحفوظ محلياً (غير متصل أو المصدر مشغول).",
    languageSection = "اللغة واتجاه الواجهة",
    securitySection = "أمان البث",
    httpsOnlyTitle = "قنوات HTTPS الآمنة فقط",
    httpsOnlyDesc = "إظهار القنوات المشفّرة بـ HTTPS المتوافقة مع سياسة الأمان في Android.",
    catalogSection = "دليل القنوات",
    catalogSourceLabel = "المصادر: index.m3u و ara.m3u و sports.m3u و ma.m3u",
    cachedChannelsLabel = { "القنوات المحفوظة: $it" },
    refreshCatalog = "تحديث الدليل",
    clearCache = "مسح الكاش",
    cacheCleared = "تم مسح التخزين المؤقت",
    legalSection = "تنبيه الحقوق والاستخدام القانوني",
    legalNoticeBody = "الرابط العام M3U لا يمنح تلقائياً حقوق إعادة التوزيع. يرجى احترام حقوق النشر والقيود الجغرافية. تطبيق NOVATV لا يتجاوز أنظمة DRM أبداً.",
    aboutVersion = "الإصدار 1.0",
    aboutSummary = "دليل عالمي للقنوات التلفزيونية المجانية.",
    aboutDisclaimerTitle = "تنويه قانوني",
    aboutDisclaimerBody = "يعمل NOVATV كمشغل وسائط ودليل عام فقط. يختلف توفر البث حسب المنطقة وحالة القناة؛ ولا نضمن عمل كل قناة مدرجة.",
    categoryName = { cat ->
        when (cat) {
            ChannelCategory.ALL -> "الكل"
            ChannelCategory.SPORTS -> "الرياضة"
            ChannelCategory.NEWS -> "الأخبار"
            ChannelCategory.MOVIES -> "الأفلام"
            ChannelCategory.ENTERTAINMENT -> "الترفيه"
            ChannelCategory.KIDS -> "الأطفال"
            ChannelCategory.DOCUMENTARY -> "الوثائقية"
            ChannelCategory.MUSIC -> "الموسيقى"
            ChannelCategory.GENERAL -> "عامة"
            ChannelCategory.LOCAL -> "محلية"
        }
    },
    sportsSubName = { sub ->
        when (sub) {
            SportsSubCategory.ALL -> "كل الرياضات"
            SportsSubCategory.FOOTBALL -> "كرة القدم"
            SportsSubCategory.BASKETBALL -> "كرة السلة"
            SportsSubCategory.TENNIS -> "التنس"
            SportsSubCategory.MOTORSPORT -> "المحركات"
            SportsSubCategory.COMBAT -> "القتال"
            SportsSubCategory.ATHLETICS -> "ألعاب القوى"
            SportsSubCategory.OTHER -> "أخرى"
        }
    },
    arabicSubName = { sub ->
        when (sub) {
            ArabicSubCategory.ALL -> "الكل"
            ArabicSubCategory.NEWS -> "الأخبار"
            ArabicSubCategory.ENTERTAINMENT -> "الترفيه"
            ArabicSubCategory.MOVIES -> "الأفلام"
            ArabicSubCategory.KIDS -> "الأطفال"
            ArabicSubCategory.DOCUMENTARY -> "الوثائقية"
            ArabicSubCategory.CULTURE -> "الثقافية"
            ArabicSubCategory.RELIGIOUS -> "الدينية"
            ArabicSubCategory.SPORTS -> "الرياضة"
        }
    },
)

fun novaStringsFor(language: AppLanguage): NovaStrings = when (language) {
    AppLanguage.ARABIC -> ArabicNovaStrings
    AppLanguage.FRENCH -> FrenchNovaStrings
    AppLanguage.ENGLISH -> EnglishNovaStrings
}

val LocalNovaStrings = staticCompositionLocalOf { EnglishNovaStrings }
