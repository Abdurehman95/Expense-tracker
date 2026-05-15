package com.efoy.money.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.efoy.money.presentation.theme.PrimaryGreen

@Composable
fun FintechHeatmap(
    days: List<Float>, // Intensity from 0.0 to 1.0 for each day of the month
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
            .padding(16.dp)
    ) {
        Text(
            text = "Spending Intensity",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(16.dp))
        
        Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
            val spacing = 8.dp.toPx()
            val cols = 7
            val rows = 5
            val itemWidth = (size.width - (cols - 1) * spacing) / cols
            val itemHeight = (size.height - (rows - 1) * spacing) / rows
            
            for (i in 0 until 31) {
                if (i >= days.size) break
                val row = i / cols
                val col = i % cols
                val intensity = days[i]
                
                val color = if (intensity == 0f) {
                    Color.Gray.copy(alpha = 0.1f)
                } else {
                    PrimaryGreen.copy(alpha = intensity.coerceIn(0.2f, 1f))
                }
                
                drawRoundRect(
                    color = color,
                    topLeft = Offset(col * (itemWidth + spacing), row * (itemHeight + spacing)),
                    size = Size(itemWidth, itemHeight),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
            }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Less", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Spacer(modifier = Modifier.width(4.dp))
            repeat(5) { i ->
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(PrimaryGreen.copy(alpha = 0.2f + (i * 0.2f)))
                )
                Spacer(modifier = Modifier.width(2.dp))
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text("More", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
        }
    }
}
