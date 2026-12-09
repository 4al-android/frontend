package fr.coloc.app.ui

import androidx.compose.runtime.Composer
import androidx.compose.runtime.currentComposer
import androidx.compose.ui.test.junit4.createComposeRule
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters
import org.robolectric.RuntimeEnvironment

@RunWith(ParameterizedRobolectricTestRunner::class)
class PreviewsRenderTest(private val className: String, private val methodName: String, private val night: Boolean) {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun `la preview s'affiche sans erreur`() {
        if (night) RuntimeEnvironment.setQualifiers("+night")
        val method = Class.forName(className).declaredMethods
            .first { it.name == methodName && it.parameterTypes.contentEquals(arrayOf(Composer::class.java, Int::class.javaPrimitiveType)) }
            .apply { isAccessible = true }
        compose.setContent { method.invoke(null, currentComposer, 0) }
        compose.waitForIdle()
    }

    companion object {
        private val root = File("src/main/java")
        private val preview = Regex("""@(PagePreviews|ComponentPreviews|Preview)\b[^\n]*\n(?:@[^\n]*\n)*\s*(?:private |internal )?fun (\w+)\(\)""")

        @JvmStatic
        @Parameters(name = "{1} nuit={2}")
        fun previews(): List<Array<Any>> = File(root, "fr/coloc/app/ui").walk()
            .filter { it.extension == "kt" }
            .flatMap { file ->
                val className = file.relativeTo(root).path.replace(File.separatorChar, '.').removeSuffix(".kt") + "Kt"
                preview.findAll(file.readText()).map { it.groupValues[2] }.distinct().map { className to it }
            }
            .filterNot { (className, _) -> className.endsWith("MapScreenKt") || className.endsWith("ColocMapKt") }
            .flatMap { (className, method) -> listOf(arrayOf<Any>(className, method, false), arrayOf<Any>(className, method, true)) }
            .toList()
    }
}
