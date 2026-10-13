package com.example.llistacompra.data

import java.text.Normalizer

/**
 * Classifica automaticament un producte a una categoria a partir del seu nom.
 *
 * Tambe defineix les categories per defecte amb que es crea cada llista nova,
 * de manera que la classificacio automatica sempre pot trobar una categoria
 * existent dins de la llista.
 */
object AutoCategorizer {

    const val FALLBACK = "Altres"

    /** Nom de categoria -> emoji, en l'ordre en que es creen per defecte. */
    val defaultCategories: List<Pair<String, String>> = listOf(
        "Làctics" to "\uD83E\uDD5B",
        "Fruites i verdures" to "\uD83E\uDD66",
        "Carn i peix" to "\uD83E\uDD69",
        "Pa i cereals" to "\uD83C\uDF5E",
        "Begudes" to "\uD83E\uDD64",
        "Snacks i dolços" to "\uD83C\uDF6B",
        "Congelats" to "\uD83E\uDDCA",
        "Conserves i bàsics" to "\uD83E\uDD6B",
        "Neteja i llar" to "\uD83E\uDDFD",
        FALLBACK to "\uD83D\uDCE6",
    )

    fun normalize(text: String): String =
        Normalizer.normalize(text.lowercase().trim(), Normalizer.Form.NFD)
            .replace("\\p{Mn}+".toRegex(), "")

    private val keywords: Map<String, String> = buildMap {
        fun add(category: String, vararg words: String) {
            words.forEach { put(normalize(it), category) }
        }

        add(
            "Làctics",
            "llet", "llets", "iogurt", "iogurts", "iogurt grec", "formatge", "formatges",
            "mantega", "nata", "crema", "crema de llet", "quefir", "kefir", "mato", "flam",
            "flams", "cuallada", "requeio", "rocafort", "brie", "camembert", "mozzarella",
            "parmesa", "emmental", "gouda", "cottage", "batut", "actimel", "llet de soja",
        )
        add(
            "Fruites i verdures",
            "poma", "pomes", "platan", "platans", "banana", "bananes", "taronja", "taronges",
            "mandarina", "mandarines", "llimona", "llimones", "pera", "peres", "raim", "fresa",
            "freses", "maduixa", "maduixes", "mora", "mores", "nabiu", "nabius", "cirera",
            "cireres", "pressec", "pressecs", "albercoc", "albercocs", "kiwi", "mango", "pinya",
            "melo", "sindria", "alvocat", "advocat", "tomaquet", "tomaquets", "ceba", "cebes",
            "all", "alls", "patata", "patates", "pastanaga", "pastanagues", "enciam", "api",
            "cogombre", "cogombres", "pebrot", "pebrots", "carbasso", "carabassa", "carbasso",
            "carbassons", "verdura", "verdures", "espinacs", "brocoli", "col", "coliflor",
            "mongetes verdes", "pesol", "pesols", "xampinyons", "bolet", "bolets", "julivert",
            "coriandre", "alfabrega", "menta", "gingebre",
        )
        add(
            "Carn i peix",
            "pollastre", "gallina", "vedella", "bou", "porc", "coto", "xai", "be", "conill",
            "salsitxa", "salsitxes", "hamburguesa", "hamburgueses", "mandonguilles", "pernil",
            "bacon", "baco", "cansalada", "costella", "filet", "bistec", "carn picada", "carn",
            "peix", "salmo", "salmons", "tonyina", "bacalla", "lluc", "merlu", "seitons",
            "anxoves", "sardina", "sardines", "gamba", "gambes", "musclos", "cloaixes", "calamar",
            "calamars", "pop", "cranc", "marisc", "ou", "ous", "truita",
        )
        add(
            "Pa i cereals",
            "pa", "pa de motlle", "baguette", "baguettes", "brioix", "brioixos", "croissant",
            "cereal", "cereals", "civada", "avena", "muesli", "cornflakes", "farina", "pasta",
            "macarrons", "espaguetis", "tallarines", "fideus", "arros", "quinoa", "cuscus",
            "torrades", "galetes d'esmorzar", "magdalenes",
        )
        add(
            "Begudes",
            "aigua", "aigues", "refresc", "refrescos", "coca cola", "cocacola", "coca-cola",
            "pepsi", "fanta", "sprite", "suc", "sucs", "beguda de soja", "cervesa", "cerveses",
            "vi", "cava", "xampany", "licor", "rom", "whisky", "ginebra", "vodka", "te", "cafe",
            "capuccino", "infusio", "smoothie", "aquarius", "monster",
        )
        add(
            "Snacks i dolços",
            "xocolata", "xocolatina", "bombons", "caramel", "caramels", "xiclet", "xiclets",
            "galeta", "galetes", "patates xips", "xips", "snack", "snacks", "fruits secs",
            "avellanes", "ametlles", "nous", "festucs", "cacauets", "pipes", "crispetes", "mel",
            "nutella", "crema de cacau", "donut", "donuts", "biquini", "gelat",
        )
        add(
            "Congelats",
            "congelat", "congelats", "pizza", "pizza congelada", "verdures congelades",
            "patates congelades", "croquetes", "peix congelat",
        )
        add(
            "Conserves i bàsics",
            "oli", "oli d'oliva", "vinagre", "sal", "pebre", "sucre", "espècies", "especies",
            "conserva", "conserves", "llauna", "llaunes", "tomaquet fregit", "olives",
            "cogombrets", "maionesa", "mostassa", "ketchup", "salsa", "brou", "sopa",
            "pastilles de brou", "llegums", "llenties", "cigrons", "mongetes", "faves",
            "blat de moro",
        )
        add(
            "Neteja i llar",
            "detergent", "suavitzant", "sabo", "sabons", "xampu", "gel de bany",
            "pasta de dents", "raspall de dents", "paper higienic", "paper de cuina",
            "tovalloles de paper", "mocadors", "fregall", "lleixiu", "amoniac", "netejador",
            "esponges", "bosses d'escombraries", "escombraries", "espelma", "espelmes",
            "bombeta", "bombetes", "piles",
        )
    }

    /**
     * Retorna el nom de categoria mes probable pel nom de producte, o null.
     */
    fun guessCategory(productName: String): String? {
        val normalized = normalize(productName)
        if (normalized.isBlank()) return null

        keywords[normalized]?.let { return it }

        val tokens = normalized.split(Regex("[^a-z0-9']+")).filter { it.isNotBlank() }
        for (token in tokens) {
            keywords[token]?.let { return it }
        }

        for ((keyword, category) in keywords) {
            if (keyword.length >= 4 && normalized.contains(keyword)) return category
        }
        return null
    }

    /**
     * Donades les categories existents d'una llista, retorna la que millor
     * encaixa pel producte o null.
     */
    fun guessCategoryIn(
        productName: String,
        categories: List<com.example.llistacompra.data.model.Category>,
    ): com.example.llistacompra.data.model.Category? {
        val guessed = guessCategory(productName) ?: return null
        val guessedNorm = normalize(guessed)
        return categories.firstOrNull { normalize(it.name) == guessedNorm }
    }
}
