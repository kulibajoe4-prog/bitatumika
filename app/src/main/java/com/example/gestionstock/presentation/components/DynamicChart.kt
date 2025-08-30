package com.example.gestionstock.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gestionstock.domain.model.ChartData
import com.example.gestionstock.domain.model.ChartType
import kotlin.math.max
import kotlin.math.min

@Composable
fun DynamicChart(
    chartData: ChartData,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val chartColor = Color(android.graphics.Color.parseColor(chartData.color))

    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Chart Title
            Text(
                text = chartData.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Chart Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                if (chartData.dataPoints.isNotEmpty()) {
                    when (chartData.type) {
                        ChartType.STOCK_EVOLUTION,
                        ChartType.SHORTAGE_ANALYSIS,
                        ChartType.PROFITABILITY -> {
                            drawLineChart(chartData, chartColor)
                        }
                        ChartType.INFLOW_OUTFLOW,
                        ChartType.CATEGORY_DISTRIBUTION -> {
                            drawBarChart(chartData, chartColor)
                        }
                    }
                }
            }

            // Chart Labels
            if (chartData.xAxisLabel.isNotEmpty() || chartData.yAxisLabel.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = chartData.xAxisLabel,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = chartData.yAxisLabel,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawLineChart(chartData: ChartData, color: Color) {
    val dataPoints = chartData.dataPoints
    if (dataPoints.size < 2) return

    val maxY = dataPoints.maxOfOrNull { it.y } ?: 1f
    val minY = dataPoints.minOfOrNull { it.y } ?: 0f
    val yRange = maxY - minY
    
    val stepX = size.width / (dataPoints.size - 1)
    
    // Draw grid lines
    val gridColor = Color.Gray.copy(alpha = 0.3f)
    for (i in 0..4) {
        val y = size.height * i / 4
        drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx()
        )
    }

    // Draw line chart
    for (i in 0 until dataPoints.size - 1) {
        val currentPoint = dataPoints[i]
        val nextPoint = dataPoints[i + 1]
        
        val startX = i * stepX
        val startY = size.height - ((currentPoint.y - minY) / yRange * size.height)
        val endX = (i + 1) * stepX
        val endY = size.height - ((nextPoint.y - minY) / yRange * size.height)
        
        drawLine(
            color = color,
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = 3.dp.toPx()
        )
        
        // Draw data points
        drawCircle(
            color = color,
            radius = 4.dp.toPx(),
            center = Offset(startX, startY)
        )
    }
    
    // Draw last point
    val lastPoint = dataPoints.last()
    val lastX = (dataPoints.size - 1) * stepX
    val lastY = size.height - ((lastPoint.y - minY) / yRange * size.height)
    drawCircle(
        color = color,
        radius = 4.dp.toPx(),
        center = Offset(lastX, lastY)
    )
}

private fun DrawScope.drawBarChart(chartData: ChartData, color: Color) {
    val dataPoints = chartData.dataPoints
    if (dataPoints.isEmpty()) return

    val maxY = dataPoints.maxOfOrNull { it.y } ?: 1f
    val barWidth = size.width / dataPoints.size * 0.8f
    val barSpacing = size.width / dataPoints.size * 0.2f

    dataPoints.forEachIndexed { index, dataPoint ->
        val barHeight = (dataPoint.y / maxY) * size.height
        val x = index * (barWidth + barSpacing) + barSpacing / 2
        val y = size.height - barHeight

        drawRect(
            color = color,
            topLeft = Offset(x, y),
            size = androidx.compose.ui.geometry.Size(barWidth, barHeight)
        )
    }
}