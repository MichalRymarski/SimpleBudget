package prayit.simplebudget.export

object PaymentNotificationParser {

    data class ParsedPayment(
        val title: String,
        val merchant: String?,
        val amount: Double,
        val tag: String,
    )

    private val DENYLIST = listOf(
        "otp",
        "verification",
        "promo",
        "cashback",
        "reward",
        "advertisement",
    )

    private val PAYMENT_VERB =
        Regex("""(?i)\b(paid|spent|sent|payment|purchase|zapłac|wydano|transakcj|płatność|obciąż|pobran|mniej)""")

    private val AT_MERCHANT = Regex("""(?i)\bat\s+([^\n]+)""")

    private val TRAILERS = listOf(
        Regex("""\s{2,}.*$"""),
        Regex("""\s[•·|—–-]\s.*$"""),
        Regex("""(?i)\s+spent\s+.*$"""),
        Regex("""(?i)\s+with\s+.*$"""),
        Regex("""(?i)\s+using\s+.*$"""),
    )

    fun parse(pkg: PaymentPackage, title: String, text: String): ParsedPayment? {
        val combined = "$title $text"
        if (combined.isBlank()) return null
        val lower = combined.lowercase()
        if (DENYLIST.any { it in lower }) return null
        if (pkg != PaymentPackage.WALLET && !PAYMENT_VERB.containsMatchIn(combined)) return null
        val amount = extractAmount(pkg, combined) ?: return null
        val merchant = extractMerchant(pkg, combined)
        val displayTitle = (merchant ?: title.ifBlank { text }).trim()
        if (displayTitle.isBlank()) return null
        return ParsedPayment(
            title = displayTitle,
            merchant = merchant,
            amount = amount,
            tag = inferTag("$displayTitle $combined"),
        )
    }

    fun parse(packageName: String, title: String, text: String): ParsedPayment? {
        val pkg = PaymentPackage.fromPackage(packageName) ?: return null
        return parse(pkg, title, text)
    }

    internal fun extractAmount(pkg: PaymentPackage, input: String): Double? {
        for (match in pkg.amountRegexFirst.findAll(input)) {
            normalizeAmount(match.groupValues[2])?.let { return it }
        }
        for (match in pkg.amountRegexLast.findAll(input)) {
            normalizeAmount(match.groupValues[1])?.let { return it }
        }
        return null
    }

    internal fun extractAmount(input: String): Double? {
        for (pkg in PaymentPackage.entries) {
            extractAmount(pkg, input)?.let { return it }
        }
        return null
    }

    internal fun normalizeAmount(raw: String): Double? {
        var s = raw.replace("\u00a0", " ").replace(" ", "").trim().trimEnd('.', ',')
        if (s.isEmpty() || s.none { it.isDigit() }) return null
        val lastDot = s.lastIndexOf('.')
        val lastComma = s.lastIndexOf(',')
        s = when {
            lastDot >= 0 && lastComma >= 0 ->
                if (lastComma > lastDot) s.replace(".", "").replace(',', '.') else s.replace(
                    ",",
                    ""
                )

            lastComma >= 0 -> s.replace(',', '.')
            else -> s
        }
        return s.toDoubleOrNull()?.takeIf { it > 0 }
    }

    internal fun extractMerchant(pkg: PaymentPackage, input: String): String? {
        pkg.merchantRegex?.let { regex ->
            val raw = regex.find(input)?.groupValues?.get(1)?.trim() ?: return null
            return raw.takeIf { it.isNotBlank() && it.length <= 64 && it.any { c -> c.isLetterOrDigit() } }
        }
        return extractMerchant(input)
    }

    internal fun extractMerchant(input: String): String? {
        val raw = AT_MERCHANT.find(input)?.groupValues?.get(1)?.trim() ?: return null
        var merchant = raw
        for (trailer in TRAILERS) merchant = trailer.replace(merchant, "")
        merchant = merchant.trim().trimEnd('.', ',', '…', ' ', '"', '\'')
        merchant = merchant.split(Regex("""\s+""")).take(4).joinToString(" ").trim()
        if (merchant.isBlank() || merchant.length > 64) return null
        if (merchant.none { it.isLetterOrDigit() }) return null
        return merchant
    }

    internal fun inferTag(input: String): String {
        val lower = input.lowercase()
        fun has(vararg keys: String) = keys.any { it in lower }

        // Short or ambiguous tokens ("bar", "pub", "play") only count as whole
        // words, so they don't fire inside names like "Barcelona" or "display".
        fun hasWord(vararg keys: String): Boolean = keys.any { key ->
            var index = lower.indexOf(key)
            while (index >= 0) {
                val before = lower.getOrNull(index - 1)
                val after = lower.getOrNull(index + key.length)
                if ((before == null || !before.isLetterOrDigit()) &&
                    (after == null || !after.isLetterOrDigit())
                ) {
                    return@any true
                }
                index = lower.indexOf(key, index + 1)
            }
            false
        }

        return when {
            has(
                // Grocery chains, food shops and grocery apps.
                "biedronka", "lidl", "auchan", "carrefour", "kaufland", "tesco",
                "żabka", "zabka", "leclerc", "stokrotka", "foodsi", "barbora",
                "frisco", "netto", "topaz", "selgros", "makro", "eurocash",
                "groszek", "lewiatan", "chata polska", "freshmarket", "intermarche",
                "piotr i paweł", "piotr i pawel", "polo market", "grocery",
                "groceries", "supermarket", "spożyw", "delikates", "piekarni",
                "bakery", "warzyw", "warzywniak", "mięs", "owoc",
            ) || hasWord("abc", "spar", "dino") -> "Groceries"

            has(
                // Restaurants, bars, cafes and food delivery.
                "restaurant", "restaurac", "mcdonald", "kfc", "burger", "pizza",
                "sushi", "kebab", "cafe", "coffee", "starbucks", "bistro",
                "pyszne", "wolt", "glovo", "uber eats", "bolt food", "deliveroo",
                "foodpanda", "eating", "dining", "pierog", "ramen", "burrito",
                "gyros", "falafel", "zapiekank", "lodziarn", "cukierni",
                "kawiarn", "pijalnia", "piwiarnia", "browar", "grill",
                "barbecue", "bbq", "lunch", "obiad", "kolacja", "śniadani",
                "brunch", "fast food", "fastfood", "food court", "domino",
                "subway", "telepizza", "da grasso", "sphinx", "north fish",
                "manekin", "costa coffee", "steak",
            ) || hasWord("pub", "bar", "pho", "taco", "thai", "poke", "lody") -> "EatingOut"

            has(
                // Electronics, gaming and tech shops.
                "steam", "google play", "apple", "media markt", "mediamarkt",
                "media expert", "mediaexpert", "x-kom", "xkom", "morele",
                "komputronik", "neonet", "playstation", "xbox", "samsung",
                "xiaomi", "huawei", "lenovo", "nvidia", "geforce", "radeon",
                "nintendo", "epic games", "ubisoft", "blizzard", "battle.net",
                "riot games", "twitch", "aliexpress", "rtv euro agd",
                "euro rtv agd", "rtveuroagd", "avans", "sferis",
            ) || hasWord("dell", "msi", "amd", "intel", "acer", "asus", "gog") -> "Technology"

            has(
                // Drugstores, beauty shops and cosmetics brands.
                "rossmann", "hebe", "sephora", "douglas", "cosmetic", "kosmety",
                "beauty", "vinted", "notino", "lookfantastic", "cocolita",
                "mydlarnia", "yves rocher", "oriflame", "mary kay", "eveline",
                "ziaja", "bielenda", "tołpa", "tolpa", "lirene", "inglot",
                "anwen", "resibo", "pharmaceris", "la roche", "vichy", "avene",
                "cerave", "nivea", "loreal", "l'oreal", "garnier", "maybelline",
                "rimmel", "bourjois", "catrice", "kiko", "wibo", "golden rose",
                "perfum", "makijaż", "makijaz", "fryzjer", "barber", "paznok",
                "manicure", "pedicure", "drogeria", "szampon", "pomadka",
            ) || hasWord("avon", "essence", "nyx", "lovely") -> "Cosmetics"

            has(
                // Pharmacies, clinics, doctors and wellness.
                "pharmacy", "apteka", "doctor", "lekarz", "clinic", "klinik",
                "hospital", "szpital", "dentist", "dentyst", "health",
                "stomatolog", "ortodont", "okulista", "optyk", "optometr",
                "rehabilitac", "fizjoterap", "psycholog", "psychiatr", "terapi",
                "lekarstw", "medic", "medycz", "przychodni", "poradni",
                "diagnostyk", "laborator", "badania", "szczepien", "ginekolog",
                "pediatr", "kardiolog", "dermatolog", "neurolog", "chirurg",
                "pogotowie", "ratunkow", "sanatorium", "uzdrowisk", "wellness",
                "fitness", "siłowni", "silowni", "yoga", "joga", "pływalni",
                "plywalni", "trening", "suplement", "witamin", "superpharm",
                "apteline", "znany lekarz", "znanylekarz", "luxmed", "medicover",
                "enel-med", "polmed", "cardiomed", "weterynarz", "synevo",
            ) || hasWord("leki", "gym", "basen", "doz") -> "Health"

            has(
                // Utilities, phone/internet, insurance and subscriptions.
                "bill", "electric", "energy", "tauron", "pge", "enea", "energa",
                "orange", "t-mobile", "netia", "upc", "vectra", "inea", "heyah",
                "lycamobile", "virgin mobile", "gazowni", "pgnig", "wodociąg",
                "wodociag", "kanalizac", "śmieci", "smieci", "odpady",
                "ogrzewanie", "ciepłowni", "cieplowni", "mieszkani", "kredyt",
                "leasing", "podatek", "podatk", "opłat", "oplat", "rachunek",
                "faktura", "telefon", "komórk", "komork", "czynsz", "rent",
                "internet", "prąd", "ubezpiecz", "abonament", "subscrip",
                "netflix", "spotify", "youtube", "disney", "hbo", "canal+",
                "viaplay", "icloud", "google one", "microsoft 365", "office 365",
                "adobe", "canva", "chatgpt", "openai", "claude", "anthropic",
                "amazon prime", "prime video", "audioteka", "legimi", "empik go",
                "storytel", "bookbeat", "audible", "patreon",
            ) || hasWord("eon", "gaz", "rata", "zus", "play", "plus", "multimedia") -> "Bills"

            else -> "Misc"
        }
    }
}
