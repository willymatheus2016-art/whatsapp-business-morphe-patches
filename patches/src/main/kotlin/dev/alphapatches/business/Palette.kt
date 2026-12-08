package dev.alphapatches.business

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.patch.stringOption

// In 2.26.49.1 the theme resolves android:colorBackground and android:windowBackground
// to these two color entries. Morphe names entries with stripped names using their IDs.
private val surface = listOf("color_0x7f060999", "color_0x7f0609c7")
private val accent = listOf("color_0x7f06098b")

private fun setColors(night: Boolean, names: List<String>, value: String?) {
    require(value != null && Regex("#[0-9a-fA-F]{6}").matches(value)) { "Use uma cor sRGB no formato #RRGGBB." }
    val folder = if (night) "values-night" else "values"
    resourceXml("res/$folder/colors.xml").use { xml ->
        val entries = names.map { xml.resource(it) }
        for (entry in entries) {
            require(entry.tag == "color") { "Recurso de outra versão: ${entry.tag}" }
            entry.text = value
        }
    }
}

val lightPatch = patch(name = "Fundo claro", description = "Personaliza o fundo das janelas que usam o tema claro do Business.", default = false) {
    compatibleWith(target)
    val color by stringOption(key = "color", title = "Fundo claro (#RRGGBB)", default = "#F5F7F6", required = true)
    execute { setColors(false, surface, color) }
}

val darkPatch = patch(name = "Fundo escuro e AMOLED", description = "Define o fundo do tema escuro. Preto puro é a opção AMOLED.", default = false) {
    compatibleWith(target)
    val color by stringOption(key = "color", title = "Fundo escuro (#RRGGBB)", default = "#000000", required = true)
    execute { setColors(true, surface, color) }
}

val accentPatch = patch(name = "Cor de destaque", description = "Define as cores de destaque do tema claro e do escuro.", default = false) {
    compatibleWith(target)
    val day by stringOption(key = "day", title = "Destaque claro (#RRGGBB)", default = "#006B60", required = true)
    val night by stringOption(key = "night", title = "Destaque escuro (#RRGGBB)", default = "#6AE0C8", required = true)
    execute {
        setColors(false, accent, day)
        setColors(true, accent, night)
    }
}


// Presets inspired by the reference mod's theme customization.
// Uses the already identified resources for the declared experimental target.
val themePresetPatch = patch(name = "Custom theme presets", description = "Aplica uma paleta completa de fundo e destaque. Use sem os patches de cores individuais.", default = false) {
    compatibleWith(target)
    val preset by stringOption(key = "preset", title = "Tema", default = "AMOLED", values = listOf("AMOLED", "Ocean", "Graphite", "Forest").associateWith { it }, required = true)
    execute {
        val palette = when (preset) {
            "AMOLED" -> listOf("#FFFFFF", "#000000", "#006B60", "#6AE0C8")
            "Ocean" -> listOf("#EDF6FC", "#101D2C", "#175F92", "#83C9FF")
            "Graphite" -> listOf("#F4F4F4", "#181818", "#505050", "#C5C5C5")
            "Forest" -> listOf("#EDF5EC", "#13241A", "#306840", "#9CD5A4")
            else -> error("Tema desconhecido: $preset")
        }
        setColors(false, surface, palette[0])
        setColors(true, surface, palette[1])
        setColors(false, accent, palette[2])
        setColors(true, accent, palette[3])
    }
}
