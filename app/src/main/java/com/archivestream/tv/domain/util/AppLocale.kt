package com.archivestream.tv.domain.util

import com.archivestream.tv.domain.model.AppLanguage
import java.util.Locale

@Volatile
var activeAppLanguage: AppLanguage = AppLanguage.SYSTEM

fun resolveEffectiveLocale(
    language: AppLanguage,
    systemLocale: Locale = Locale.getDefault()
): Locale = when (language) {
    AppLanguage.ENGLISH -> Locale.ENGLISH
    AppLanguage.PORTUGUESE -> Locale("pt", "BR")
    AppLanguage.SYSTEM -> {
        if (systemLocale.language.equals("pt", ignoreCase = true)) systemLocale else Locale.ENGLISH
    }
}

fun isPortugueseLocale(
    locale: Locale = Locale.getDefault(),
    languageOverride: AppLanguage = activeAppLanguage
): Boolean = when (languageOverride) {
    AppLanguage.PORTUGUESE -> true
    AppLanguage.ENGLISH -> false
    AppLanguage.SYSTEM -> locale.language.equals("pt", ignoreCase = true)
}

fun resolveSystemLanguageCode(
    locale: Locale = Locale.getDefault(),
    languageOverride: AppLanguage = activeAppLanguage
): String = if (isPortugueseLocale(locale, languageOverride)) "pt" else "en"
