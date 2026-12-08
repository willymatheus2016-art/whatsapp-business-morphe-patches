package dev.alphapatches.business

import app.morphe.patcher.patch.*
import app.morphe.patcher.xml.XmlElement

private const val ORIGINAL = "com.whatsapp.w4b"
private const val CLONE = "com.whatsapp.w4a"
private const val NAME = "android:name"
internal val target = Compatibility(
    name = "WhatsApp Business", packageName = ORIGINAL, apkFileType = ApkFileType.APKM,
    appIconColor = 0x008069, targets = listOf(AppTarget(version = "2.26.49.1", isExperimental = true))
)

private fun XmlElement.isLauncher() = children("intent-filter").any { filter ->
    filter.children("action").any { it.attribute(NAME) == "android.intent.action.MAIN" } &&
        filter.children("category").any { it.attribute(NAME) == "android.intent.category.LAUNCHER" }
}

val labelPatch = patch(name = "Custom app name", description = "Define o nome mostrado pelo Android.") {
    compatibleWith(target)
    val label by stringOption(key = "label", default = "WhatsApp Business 2", title = "Nome", required = true)
    execute {
        val text = label.orEmpty().trim()
        require(text.isNotEmpty() && text.first() !in "@?") { "Informe um nome de exibição literal." }
        resourceXml("AndroidManifest.xml").use { xml ->
            val app = xml.root.children("application").single()
            app.setAttribute("android:label", text)
            for (entry in app.children.filter { it.isLauncher() }) entry.setAttribute("android:label", text)
        }
    }
}

val iconPatch = patch(name = "Custom app icon", description = "Usa um dos ícones já incluídos no Business.", default = false) {
    compatibleWith(target)
    val aliases = (1..14).map { "AppIcon" + it.toString().padStart(2, '0') }
    val selected by stringOption(key = "alias", default = aliases.first(), values = aliases.associateWith { it }, title = "Ícone")
    execute {
        resourceXml("AndroidManifest.xml").use { xml ->
            val app = xml.root.children("application").single()
            val alias = app.children("activity-alias").singleOrNull { it.attribute(NAME) == "com.whatsapp.$selected" }
                ?: error("Ícone não disponível nesta versão: $selected")
            val icon = requireNotNull(alias.attribute("android:icon")) { "Ícone ausente no alias escolhido." }
            for (entry in listOf(app) + app.children.filter { it.isLauncher() }) {
                entry.setAttribute("android:icon", icon)
                if (entry == app || entry.hasAttribute("android:roundIcon")) entry.setAttribute("android:roundIcon", icon)
            }
        }
    }
}

private fun permissionName(old: String): String = when {
    old.startsWith("$ORIGINAL.") -> CLONE + old.removePrefix(ORIGINAL)
    old == "com.whatsapp.permission.REGISTRATION" -> "$CLONE.permission.REGISTRATION"
    old == "com.whatsapp.sticker.READ" -> "$CLONE.sticker.READ"
    else -> error("Permissão declarada desconhecida: $old")
}

val clonePatch = patch(name = "Independent installation", description = "Isola a identidade Android. Experimental; inicialização e login não validados.", default = false) {
    compatibleWith(target)
    execute {
        resourceXml("AndroidManifest.xml").use { xml ->
            val root = xml.root
            require(root.attribute("package") == ORIGINAL)
            val app = root.children("application").single()
            val permissions = root.children("permission").associate {
                val old = requireNotNull(it.attribute(NAME))
                old to permissionName(old)
            }
            require(permissions.values.toSet().size == permissions.size)
            root.setAttribute("package", CLONE)
            for (element in root.children) {
                if (element.tag in setOf("permission", "uses-permission", "uses-permission-sdk-23")) {
                    permissions[element.attribute(NAME)]?.let { element.setAttribute(NAME, it) }
                }
            }
            for (provider in app.children("provider")) {
                val authorities = requireNotNull(provider.attribute("android:authorities")).split(';')
                require(authorities.all { it.startsWith("$ORIGINAL.") }) { "Authority desconhecida." }
                provider.setAttribute("android:authorities", authorities.joinToString(";") { CLONE + it.removePrefix(ORIGINAL) })
            }
            for (element in app.elements()) {
                for (attr in listOf("android:permission", "android:readPermission", "android:writePermission")) {
                    permissions[element.attribute(attr)]?.let { element.setAttribute(attr, it) }
                }
                if (element.tag in setOf("action", "category", "data")) {
                    val attr = if (element.tag == "data") "android:mimeType" else NAME
                    val value = element.attribute(attr) ?: continue
                    if (value.startsWith("$ORIGINAL.") || value.startsWith("vnd.android.cursor.item/vnd.$ORIGINAL.")) {
                        element.setAttribute(attr, value.replace(ORIGINAL, CLONE))
                    }
                }
            }
        }
        // These paths are from the compiled 2.26.49.1 resource table. Verify their structure before editing.
        for ((path, expected) in mapOf("res/nct.xml" to "account-authenticator", "res/nc-.xml" to "sync-adapter", "res/ncw.xml" to "ContactsSource")) {
            resourceXml(path).use { xml ->
                require(xml.root.tag == expected) { "Recurso incompatível: $path" }
                if (expected == "ContactsSource") {
                    for (node in xml.elements()) {
                        val mime = node.attribute("android:mimeType") ?: continue
                        if (mime.startsWith("vnd.android.cursor.item/vnd.$ORIGINAL.")) {
                            node.setAttribute("android:mimeType", mime.replace(ORIGINAL, CLONE))
                        }
                    }
                } else {
                    require(xml.root.attribute("android:accountType") == ORIGINAL)
                    xml.root.setAttribute("android:accountType", CLONE)
                }
            }
        }
    }
}
