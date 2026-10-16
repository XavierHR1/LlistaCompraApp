package org.insbaixcamp.llistadelacompra.data

/**
 * Cataleg de productes habituals amb icona, per afegir-los rapidament.
 */
data class CatalogItem(
    val name: String,
    val icon: String,
    val category: String,
)

object ProductCatalog {

    val items: List<CatalogItem> = listOf(
        // Lactics
        CatalogItem("Llet", "\uD83E\uDD5B", "Làctics"),
        CatalogItem("Iogurt", "\uD83E\uDD63", "Làctics"),
        CatalogItem("Formatge", "\uD83E\uDDC0", "Làctics"),
        CatalogItem("Mantega", "\uD83E\uDDC8", "Làctics"),
        CatalogItem("Nata", "\uD83C\uDF66", "Làctics"),
        CatalogItem("Ous", "\uD83E\uDD5A", "Carn i peix"),
        // Fruites i verdures
        CatalogItem("Pomes", "\uD83C\uDF4E", "Fruites i verdures"),
        CatalogItem("Plàtans", "\uD83C\uDF4C", "Fruites i verdures"),
        CatalogItem("Taronges", "\uD83C\uDF4A", "Fruites i verdures"),
        CatalogItem("Llimones", "\uD83C\uDF4B", "Fruites i verdures"),
        CatalogItem("Tomàquets", "\uD83C\uDF45", "Fruites i verdures"),
        CatalogItem("Ceba", "\uD83E\uDDC5", "Fruites i verdures"),
        CatalogItem("Patates", "\uD83E\uDD54", "Fruites i verdures"),
        CatalogItem("Pastanagues", "\uD83E\uDD55", "Fruites i verdures"),
        CatalogItem("Enciam", "\uD83E\uDD6C", "Fruites i verdures"),
        CatalogItem("Bròquil", "\uD83E\uDD66", "Fruites i verdures"),
        CatalogItem("Alvocat", "\uD83E\uDD51", "Fruites i verdures"),
        // Carn i peix
        CatalogItem("Pollastre", "\uD83C\uDF57", "Carn i peix"),
        CatalogItem("Vedella", "\uD83E\uDD69", "Carn i peix"),
        CatalogItem("Porc", "\uD83E\uDD53", "Carn i peix"),
        CatalogItem("Pernil", "\uD83C\uDF56", "Carn i peix"),
        CatalogItem("Salsitxes", "\uD83C\uDF2D", "Carn i peix"),
        CatalogItem("Peix", "\uD83D\uDC1F", "Carn i peix"),
        CatalogItem("Tonyina", "\uD83D\uDC1B", "Carn i peix"),
        CatalogItem("Gambes", "\uD83C\uDF64", "Carn i peix"),
        // Pa i cereals
        CatalogItem("Pa", "\uD83C\uDF5E", "Pa i cereals"),
        CatalogItem("Pa de motlle", "\uD83C\uDF5E", "Pa i cereals"),
        CatalogItem("Cereals", "\uD83E\uDD5F", "Pa i cereals"),
        CatalogItem("Farina", "\uD83E\uDD6F", "Pa i cereals"),
        CatalogItem("Arròs", "\uD83C\uDF5A", "Pa i cereals"),
        CatalogItem("Pasta", "\uD83C\uDF5D", "Pa i cereals"),
        // Begudes
        CatalogItem("Aigua", "\uD83D\uDCA7", "Begudes"),
        CatalogItem("Suc de taronja", "\uD83E\uDDC3", "Begudes"),
        CatalogItem("Refresc", "\uD83E\uDD64", "Begudes"),
        CatalogItem("Cervesa", "\uD83C\uDF7A", "Begudes"),
        CatalogItem("Vi", "\uD83C\uDF77", "Begudes"),
        CatalogItem("Cafè", "\u2615", "Begudes"),
        CatalogItem("Infusió", "\uD83C\uDF75", "Begudes"),
        // Snacks i dolços
        CatalogItem("Xocolata", "\uD83C\uDF6B", "Snacks i dolços"),
        CatalogItem("Galetes", "\uD83C\uDF6A", "Snacks i dolços"),
        CatalogItem("Patates xips", "\uD83C\uDF5F", "Snacks i dolços"),
        CatalogItem("Fruits secs", "\uD83E\uDD5C", "Snacks i dolços"),
        CatalogItem("Avellanes", "\uD83C\uDF30", "Snacks i dolços"),
        CatalogItem("Gelat", "\uD83C\uDF66", "Snacks i dolços"),
        // Congelats
        CatalogItem("Pizza", "\uD83C\uDF55", "Congelats"),
        CatalogItem("Croquetes", "\uD83E\uDD5F", "Congelats"),
        // Conserves i basics
        CatalogItem("Oli d'oliva", "\uD83E\uDED2", "Conserves i bàsics"),
        CatalogItem("Sal", "\uD83E\uDDC2", "Conserves i bàsics"),
        CatalogItem("Sucre", "\uD83C\uDF6C", "Conserves i bàsics"),
        CatalogItem("Mel", "\uD83C\uDF6F", "Conserves i bàsics"),
        CatalogItem("Llenties", "\uD83E\uDED8", "Conserves i bàsics"),
        CatalogItem("Cigrons", "\uD83E\uDED8", "Conserves i bàsics"),
        // Neteja i llar
        CatalogItem("Paper higiènic", "\uD83E\uDDFB", "Neteja i llar"),
        CatalogItem("Detergent", "\uD83E\uDDF4", "Neteja i llar"),
        CatalogItem("Sabó", "\uD83E\uDDFC", "Neteja i llar"),
        CatalogItem("Fregall", "\uD83E\uDDFD", "Neteja i llar"),
        CatalogItem("Bombetes", "\uD83D\uDCA1", "Neteja i llar"),
        CatalogItem("Piles", "\uD83D\uDD0B", "Neteja i llar"),
    )

    fun byCategory(category: String): List<CatalogItem> =
        items.filter { it.category == category }

    fun search(query: String): List<CatalogItem> {
        val q = AutoCategorizer.normalize(query)
        if (q.isBlank()) return items
        return items.filter { AutoCategorizer.normalize(it.name).contains(q) }
    }
}
