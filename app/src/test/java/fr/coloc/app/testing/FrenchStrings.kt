package fr.coloc.app.testing

import fr.coloc.app.R
import fr.coloc.app.StringResolver
import java.io.File
import java.util.Locale
import javax.xml.parsers.DocumentBuilderFactory

class FrenchStrings : StringResolver {
    override val locale: Locale = Locale.FRENCH

    private val names: Map<Int, String> =
        R.string::class.java.fields.associate { it.getInt(null) to it.name }

    private val values: Map<String, String> by lazy {
        val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(File("src/main/res/values/strings.xml")).getElementsByTagName("string")
        (0 until nodes.length).associate { i ->
            val node = nodes.item(i)
            node.attributes.getNamedItem("name").nodeValue to node.textContent.removeSurrounding("\"").unescape()
        }
    }

    override fun get(id: Int, args: Array<out Any>): String {
        val value = values.getValue(names.getValue(id))
        return if (args.isEmpty()) value else String.format(locale, value, *args)
    }

    private fun String.unescape() = replace(Regex("""\\(.)""")) { if (it.groupValues[1] == "n") "\n" else it.groupValues[1] }
}
