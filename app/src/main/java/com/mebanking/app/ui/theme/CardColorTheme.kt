package com.mebanking.app.ui.theme

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mebanking.app.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class CardColorPreset(
    val id: String,
    val label: String,
    val gradient: List<Color>,
    val accentColor: Color,
) {
    EMERALD(
        id = "emerald",
        label = "Ngọc lục bảo",
        gradient = listOf(Color(0xFF004B35), Color(0xFF007856), Color(0xFF0FA378)),
        accentColor = Color(0xFF007856),
    ),
    NAVY(
        id = "navy",
        label = "Xanh Navy",
        gradient = listOf(Color(0xFF0A2463), Color(0xFF15439B), Color(0xFF1E64C8)),
        accentColor = Color(0xFF15439B),
    ),
    OCEAN(
        id = "ocean",
        label = "Xanh Than",
        gradient = listOf(Color(0xFF1A2836), Color(0xFF28485C), Color(0xFF2D6F80)),
        accentColor = Color(0xFF28485C),
    ),
    PLUM(
        id = "plum",
        label = "Tím Hoàng Gia",
        gradient = listOf(Color(0xFF3A1C5A), Color(0xFF5D2E8C), Color(0xFF7B46B3)),
        accentColor = Color(0xFF5D2E8C),
    ),
    RUBY(
        id = "ruby",
        label = "Đỏ Ruby",
        gradient = listOf(Color(0xFF5A1123), Color(0xFF8B1E3B), Color(0xFFB33252)),
        accentColor = Color(0xFF8B1E3B),
    ),
    GOLD(
        id = "gold",
        label = "Vàng Đồng",
        gradient = listOf(Color(0xFF4A3712), Color(0xFF7A5B1F), Color(0xFFA67C2E)),
        accentColor = Color(0xFF7A5B1F),
    );

    companion object {
        fun fromId(id: String?): CardColorPreset? = entries.firstOrNull { it.id == id }
    }
}

object CardColorPreferences {
    private const val PREFS_NAME = "mebanking_card_colors"
    private const val KEY_PREFIX = "card_color_"

    private val _paletteByAccount = MutableStateFlow<Map<String, CardColorPreset>>(emptyMap())
    val paletteByAccount: StateFlow<Map<String, CardColorPreset>> = _paletteByAccount.asStateFlow()

    fun getPreset(
        context: Context,
        accountId: String,
        fallbackIndex: Int = 0,
    ): CardColorPreset {
        _paletteByAccount.value[accountId]?.let { return it }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = CardColorPreset.fromId(prefs.getString(KEY_PREFIX + accountId, null))
        if (saved != null) {
            _paletteByAccount.update { it + (accountId to saved) }
            return saved
        }
        val defaults = listOf(CardColorPreset.EMERALD, CardColorPreset.NAVY, CardColorPreset.OCEAN)
        return defaults[fallbackIndex.mod(defaults.size)]
    }

    fun setPreset(
        context: Context,
        accountId: String,
        preset: CardColorPreset,
    ) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_PREFIX + accountId, preset.id).apply()
        _paletteByAccount.update { it + (accountId to preset) }
    }
}

@Composable
fun NapasEmvChip(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val corner = CornerRadius(6.dp.toPx(), 6.dp.toPx())
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFF6DF86), Color(0xFFD6A329), Color(0xFFEDD06D)),
            ),
            cornerRadius = corner,
        )
        drawRoundRect(
            color = Color(0xFF7D5A0B).copy(alpha = 0.55f),
            cornerRadius = corner,
            style = Stroke(width = 1.dp.toPx()),
        )
        val lineColor = Color(0xFF6B4C08).copy(alpha = 0.52f)
        val strokeW = 1.dp.toPx()
        drawLine(
            color = lineColor,
            start = Offset(0f, size.height * 0.36f),
            end = Offset(size.width, size.height * 0.36f),
            strokeWidth = strokeW,
        )
        drawLine(
            color = lineColor,
            start = Offset(0f, size.height * 0.68f),
            end = Offset(size.width, size.height * 0.68f),
            strokeWidth = strokeW,
        )
        drawLine(
            color = lineColor,
            start = Offset(size.width * 0.36f, 0f),
            end = Offset(size.width * 0.36f, size.height),
            strokeWidth = strokeW,
        )
        drawLine(
            color = lineColor,
            start = Offset(size.width * 0.68f, 0f),
            end = Offset(size.width * 0.68f, size.height),
            strokeWidth = strokeW,
        )
    }
}

@Composable
fun NapasLogoBadge(
    modifier: Modifier = Modifier,
    logoHeight: Dp = 18.dp,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = Color.White.copy(alpha = 0.94f),
    ) {
        Image(
            painter = painterResource(R.drawable.ic_napas_logo),
            contentDescription = "NAPAS",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .padding(horizontal = 7.dp, vertical = 4.dp)
                .height(logoHeight),
        )
    }
}
