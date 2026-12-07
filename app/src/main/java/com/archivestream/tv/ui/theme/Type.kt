package com.archivestream.tv.ui.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Typography
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.AppTheme

val ChakraPetchFontFamily = FontFamily(
    Font(R.font.chakra_petch_medium, FontWeight.Normal),
    Font(R.font.chakra_petch_medium, FontWeight.Medium),
    Font(R.font.chakra_petch_semibold, FontWeight.SemiBold),
    Font(R.font.chakra_petch_bold, FontWeight.Bold),
    Font(R.font.chakra_petch_bold, FontWeight.ExtraBold)
)

val ArchiveTabularFontFamily = FontFamily(
    Font(R.font.share_tech_mono_regular, FontWeight.Normal),
    Font(R.font.share_tech_mono_regular, FontWeight.Medium),
    Font(R.font.share_tech_mono_regular, FontWeight.Bold)
)

val ArchiveVtDisplayFontFamily = FontFamily(
    Font(R.font.vt323_regular, FontWeight.Normal),
    Font(R.font.vt323_regular, FontWeight.Bold)
)

val OsdTextShadow = Shadow(
    color = Color(0xE6000000),
    offset = Offset(2f, 2f),
    blurRadius = 0f
)

val OsdGreenGlowShadow = Shadow(
    color = Color(0xB34ADE80),
    offset = Offset(0f, 0f),
    blurRadius = 10f
)

fun archiveTvTypographyFor(theme: AppTheme): Typography {
    val baseFamily = if (theme.isMonospace) {
        ArchiveTabularFontFamily
    } else {
        ChakraPetchFontFamily
    }
    val headingShadow = if (theme.isLight) null else OsdTextShadow
    return Typography(
        displaySmall = TextStyle(
            fontFamily = baseFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 32.sp,
            lineHeight = 38.sp,
            letterSpacing = 0.4.sp,
            shadow = headingShadow
        ),
        headlineLarge = TextStyle(
            fontFamily = baseFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            letterSpacing = 0.5.sp,
            shadow = headingShadow
        ),
        headlineMedium = TextStyle(
            fontFamily = baseFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            letterSpacing = 0.5.sp,
            shadow = headingShadow
        ),
        titleLarge = TextStyle(
            fontFamily = baseFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.3.sp
        ),
        titleMedium = TextStyle(
            fontFamily = baseFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.2.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = baseFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = baseFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp
        ),
        bodySmall = TextStyle(
            fontFamily = ArchiveTabularFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.3.sp
        ),
        labelLarge = TextStyle(
            fontFamily = ArchiveTabularFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.5.sp
        ),
        labelMedium = TextStyle(
            fontFamily = ArchiveTabularFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.4.sp
        ),
        labelSmall = TextStyle(
            fontFamily = ArchiveTabularFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.3.sp
        )
    )
}

val ArchiveTvTypography: Typography = archiveTvTypographyFor(AppTheme.CABO_90S)
