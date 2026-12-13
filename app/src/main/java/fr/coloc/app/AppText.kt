package fr.coloc.app

import androidx.annotation.StringRes
import java.util.Locale
import java.util.ServiceLoader

internal interface StringResolver {
    val locale: Locale
    fun get(@StringRes id: Int, args: Array<out Any>): String
}

internal object AppText {
    @Volatile
    var resolver: StringResolver? = null

    private val current: StringResolver
        get() = resolver ?: ServiceLoader.load(StringResolver::class.java).first().also { resolver = it }

    val locale: Locale get() = current.locale

    fun get(@StringRes id: Int, vararg args: Any): String = current.get(id, args)
}
