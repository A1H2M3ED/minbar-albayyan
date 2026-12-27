package com.a1h2m3ed.minbar.native.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.a1h2m3ed.minbar.native.R

// --- tokens.json / color ---
val BgWindow = Color(0xFF0D2017)
val StageTop = Color(0xFF0C1E15)
val StageMid = Color(0xFF091911)
val StageBottom = Color(0xFF020603)
val TextPrimary = Color(0xFFF3F7F5)
val TextMuted = Color(0xFFB6C9C1)
val TextSecondary = Color(0xFF9DB4AA)
val GoldAccent = Color(0xFFD4A84F)
val GoldLight = Color(0xFFF6DCA4)
val GoldIcon = Color(0xFFFBE8BB)
val GoldLabel = Color(0xFFE3CC8C)
val CreamTop = Color(0xFFFBF8F0)
val CreamBottom = Color(0xFFE4D8BC)
val TextOnCream = Color(0xFF14261F)
val GlassBorder = Color(0x4DFFFFFF)   // rgba(255,255,255,.30)
val GlassTop = Color(0x1CFFFFFF)      // .11
val GlassMid = Color(0x06FFFFFF)      // .022
val GlassBottom = Color(0x11FFFFFF)   // .065

// --- fonts ---
val Ui = FontFamily(
    Font(R.font.noto_kufi_arabic_regular, FontWeight.Normal),
    Font(R.font.noto_kufi_arabic_bold, FontWeight.Bold)
)
val Ruqaa = FontFamily(Font(R.font.aref_ruqaa_700, FontWeight.Bold))
val Naskh = FontFamily(Font(R.font.noto_naskh_arabic_regular, FontWeight.Normal))
val Quran = FontFamily(Font(R.font.amiri_quran, FontWeight.Normal))

// type_scale
val PageTitle = TextStyle(fontFamily = Ruqaa, fontSize = 26.sp, lineHeight = 34.sp, color = GoldAccent)
val SheikhNamePage = TextStyle(fontFamily = Ruqaa, fontSize = 34.sp, lineHeight = 44.sp, color = GoldLight)
val AyahHome = TextStyle(fontFamily = Quran, fontSize = 22.sp, lineHeight = 42.sp, color = GoldLight)
val RowTitle = TextStyle(fontFamily = Ruqaa, fontSize = 19.sp, lineHeight = 26.sp, color = GoldLight)
val RowSub = TextStyle(fontFamily = Ui, fontSize = 11.5.sp, lineHeight = 17.sp, color = TextMuted)
val Body = TextStyle(fontFamily = Naskh, fontSize = 13.5.sp, lineHeight = 26.sp, color = TextPrimary)
val BioHeading = TextStyle(fontFamily = Ui, fontSize = 15.sp, lineHeight = 24.sp, color = GoldLabel, fontWeight = FontWeight.Bold)

// radius
val RCard = RoundedCornerShape(20)
val RCardLg = RoundedCornerShape(22)
val RCardXl = RoundedCornerShape(26)
val RPill = RoundedCornerShape(999)

private val scheme = darkColorScheme(
    primary = GoldAccent,
    onPrimary = TextOnCream,
    background = BgWindow,
    onBackground = TextPrimary,
    surface = BgWindow,
    onSurface = TextPrimary
)

@Composable
fun MinbarTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, typography = Typography(), content = content)
}
