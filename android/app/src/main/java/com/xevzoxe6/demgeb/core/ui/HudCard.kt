package com.xevzoxe6.demgeb.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import com.xevzoxe6.demgeb.core.theme.VaultPalette

@Composable
fun HudCard(
    modifier: Modifier = Modifier,
    containerColor: Color = VaultPalette.Surface.copy(alpha = 0.82f),
    borderColor: Color = VaultPalette.Violet.copy(alpha = 0.40f),
    bracketColor: Color = VaultPalette.Cyan.copy(alpha = 0.45f),
    corner: Dp = 20.dp,
    bracketLength: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(corner),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Box(modifier = Modifier.clip(RoundedCornerShape(corner))) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val inset = 10.dp.toPx()
                val length = bracketLength.toPx()
                val stroke = Stroke(width = 2.dp.toPx())
                val w = size.width
                val h = size.height
                drawLine(bracketColor, Offset(inset, inset), Offset(inset + length, inset), stroke.width)
                drawLine(bracketColor, Offset(inset, inset), Offset(inset, inset + length), stroke.width)
                drawLine(bracketColor, Offset(w - inset, inset), Offset(w - inset - length, inset), stroke.width)
                drawLine(bracketColor, Offset(w - inset, inset), Offset(w - inset, inset + length), stroke.width)
                drawLine(bracketColor, Offset(inset, h - inset), Offset(inset + length, h - inset), stroke.width)
                drawLine(bracketColor, Offset(inset, h - inset), Offset(inset, h - inset - length), stroke.width)
                drawLine(bracketColor, Offset(w - inset, h - inset), Offset(w - inset - length, h - inset), stroke.width)
                drawLine(bracketColor, Offset(w - inset, h - inset), Offset(w - inset, h - inset - length), stroke.width)
            }
            content()
        }
    }
}
