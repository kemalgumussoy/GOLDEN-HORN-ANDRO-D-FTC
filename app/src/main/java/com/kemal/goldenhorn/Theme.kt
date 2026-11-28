package com.kemal.goldenhorn

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection

// ==== BIOBUZZ 2026-2027 renk paleti — iOS ile BİREBİR aynı ====
object C {
    val honey  = Color(0.98f, 0.74f, 0.08f)
    val amber  = Color(0.92f, 0.55f, 0.07f)
    val leaf   = Color(0.30f, 0.72f, 0.35f)
    val forest = Color(0.11f, 0.35f, 0.20f)
    val bark   = Color(0.10f, 0.12f, 0.09f)
    val bgCard = Color(0.14f, 0.17f, 0.13f)
    val mutedG = Color(0.55f, 0.60f, 0.52f)
    val cream  = Color(0.96f, 0.95f, 0.90f)
    val bloodO = Color(0.88f, 0.30f, 0.24f)

    // #RRGGBB → Color (proje accent'leri için)
    fun hex(h: String): Color {
        val s = h.trim().removePrefix("#")
        return try {
            val v = s.toLong(16)
            Color(
                red = ((v shr 16) and 0xFF) / 255f,
                green = ((v shr 8) and 0xFF) / 255f,
                blue = (v and 0xFF) / 255f
            )
        } catch (e: Exception) { honey }
    }
}

// BIOBUZZ arka plan gradyanı: orman(0.35) → kabuk
val BiobuzzBackground = Brush.verticalGradient(
    colors = listOf(C.forest.copy(alpha = 0.35f), C.bark)
)

// Altıgen (hexagon.fill) — pointy-top
object HexagonShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val w = size.width; val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, 0f)
            lineTo(w, h * 0.25f)
            lineTo(w, h * 0.75f)
            lineTo(w * 0.5f, h)
            lineTo(0f, h * 0.75f)
            lineTo(0f, h * 0.25f)
            close()
        }
        return Outline.Generic(path)
    }
}

private val Scheme = darkColorScheme(
    primary = C.honey, onPrimary = C.bark,
    secondary = C.leaf,
    background = C.bark, onBackground = C.cream,
    surface = C.bgCard, onSurface = C.cream,
    error = C.bloodO
)

@Composable
fun GoldenHornTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Scheme, content = content)
}
