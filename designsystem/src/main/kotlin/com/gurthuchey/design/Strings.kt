package com.gurthuchey.design

import androidx.compose.runtime.staticCompositionLocalOf

/** Looks up UI text by its English source string. Each app provides its AppLanguage.ui via [LocalStrings]. */
fun interface Strings {
    fun get(english: String): String
}

val LocalStrings = staticCompositionLocalOf<Strings> { Strings { it } }

/** Looks up [english] and then applies `String.format` arguments. */
fun Strings.format(english: String, vararg args: Any): String = get(english).format(*args)
