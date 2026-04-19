package com.ims.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ims.app.ui.theme.NightBackground
import com.ims.app.ui.theme.NightSurface
import com.ims.app.ui.theme.NightSurfaceAlt
import com.ims.app.ui.theme.TextHigh
import com.ims.app.ui.theme.TextMuted

val HiFiLargeShape = RoundedCornerShape(24.dp)
val HiFiMediumShape = RoundedCornerShape(20.dp)

@Composable
fun HiFiPageBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NightBackground)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4D83FB).copy(alpha = 0.24f),
                        Color.Transparent,
                        Color.Transparent
                    )
                )
            )
            .padding(WindowInsets.safeDrawing.asPaddingValues())
    ) {
        content()
    }
}

@Composable
fun HiFiHeaderCard(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    content: (@Composable ColumnScope.() -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = NightSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF4D83FB).copy(alpha = 0.30f),
                            Color(0xFF58C7FA).copy(alpha = 0.18f),
                            Color.Transparent
                        )
                    )
                )
                .padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = TextHigh,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                modifier = Modifier.padding(top = 6.dp)
            )
            content?.invoke(this)
        }
    }
}

@Composable
fun HiFiCard(
    modifier: Modifier = Modifier,
    shape: Shape = HiFiMediumShape,
    containerColor: Color = NightSurfaceAlt,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF5E5B6B).copy(alpha = 0.26f), shape),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(content = content)
    }
}

@Composable
fun HiFiTopBar(
    title: String,
    modifier: Modifier = Modifier,
    showBack: Boolean = false,
    onBack: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF1B1C22),
                        Color(0xFF11162F)
                    )
                ),
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .padding(horizontal = 16.dp, vertical = 18.dp)
    ) {
        if (showBack) {
            Text(
                text = "←",
                color = TextMuted,
                fontSize = 24.sp,
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .clickable { onBack() }
            )
        }
        Text(
            text = title,
            color = TextHigh,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.align(Alignment.Center),
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun HiFiPill(
    text: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val bg = if (selected) Color(0xFF2159C9) else Color(0xFF1B1C31)
    val fg = if (selected) TextHigh else TextMuted
    Box(
        modifier = modifier
            .background(bg, RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .padding(horizontal = 18.dp, vertical = 10.dp)
    ) {
        Text(text = text, color = fg, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun HiFiStatCard(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    HiFiCard(modifier = modifier, shape = RoundedCornerShape(16.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = value, color = valueColor, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(text = label, color = TextMuted, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun HiFiBottomTabBar(
    selected: String,
    modifier: Modifier = Modifier,
    onHome: () -> Unit = {},
    onAttend: () -> Unit = {},
    onExams: () -> Unit = {},
    onProfile: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                NightSurface,
                RoundedCornerShape(topStart = 0.dp, topEnd = 0.dp, bottomStart = 34.dp, bottomEnd = 34.dp)
            )
            .padding(top = 8.dp, bottom = 8.dp)
            .padding(WindowInsets.navigationBars.asPaddingValues()),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TabItem("Home", "⌂", selected == "home", Modifier.weight(1f), onHome)
        TabItem("Attend", "☑", selected == "attend", Modifier.weight(1f), onAttend)
        TabItem("Exams", "📋", selected == "exams", Modifier.weight(1f), onExams)
        TabItem("Profile", "👤", selected == "profile", Modifier.weight(1f), onProfile)
    }
}

@Composable
private fun TabItem(
    label: String,
    icon: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clickable { onClick() }
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (selected) {
            Spacer(
                modifier = Modifier
                    .width(34.dp)
                    .height(3.dp)
                    .background(TextMuted, RoundedCornerShape(4.dp))
            )
        } else {
            Spacer(modifier = Modifier.height(3.dp))
        }
        Text(text = icon, color = if (selected) TextHigh else TextMuted, fontSize = 16.sp)
        Text(text = label, color = TextMuted, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
    }
}
