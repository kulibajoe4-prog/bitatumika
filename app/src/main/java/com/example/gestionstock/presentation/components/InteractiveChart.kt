package com.example.gestionstock.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.gestionstock.domain.model.ChartData
import com.example.gestionstock.domain.model.DataPoint
import kotlin.math.abs

@Composable
fun InteractiveChart(
    chartData: ChartData,
    modifier: Modifier = Modifier,
    onChartClick: (DataPoint?) -> Unit = {}
) {
    var selectedPoint by remember { mutableStateOf<DataPoint?>(null) }
    val chartColor = Color(android.graphics.Color.parseColor(chartData.color))

    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Chart Title with Value Display
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = chartData.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                
                selectedPoint?.let { point ->
                    Text(
                        text = "${point.label}: ${point.y}",
                        fontSize = 12.sp,
                        color = chartColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Interactive Chart Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .pointerInput(chartData) {
                        detectTapGestures { offset ->
                            val clickedPoint = findNearestDataPoint(
                                offset = offset,
                                chartData = chartData,
                                canvasSize = size
                            )
                            selectedPoint = clickedPoint
                            onChartClick(clickedPoint)
                        }
                    }
            ) {
                if (chartData.dataPoints.isNotEmpty()) {
                    drawInteractiveChart(
                        chartData = chartData,
                        selectedPoint = selectedPoint,
                        chartColor = chartColor
                    )
                }
            }

            // Chart Statistics
            if (chartData.dataPoints.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatisticItem(
                        label = "Max",
                        value = chartData.dataPoints.maxOfOrNull { it.y }?.toString() ?: "0"
                    )
                    StatisticItem(
                        label = "Min",
                        value = chartData.dataPoints.minOfOrNull { it.y }?.toString() ?: "0"
                    )
                    StatisticItem(
                        label = "Moy",
                        value = String.format("%.1f", chartData.dataPoints.map { it.y }.average())
                    )
                }
            }
        }
    }
}

@Composable
private fun StatisticItem(
    label: String,
    value: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = label,
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

private fun DrawScope.drawInteractiveChart(
    chartData: ChartData,
    selectedPoint: DataPoint?,
    chartColor: Color
) {
    val dataPoints = chartData.dataPoints
    if (dataPoints.size < 2) return

    val maxY = dataPoints.maxOfOrNull { it.y } ?: 1f
    val minY = dataPoints.minOfOrNull { it.y } ?: 0f
    val yRange = maxY - minY
    
    val stepX = size.width / (dataPoints.size - 1)
    
    // Draw grid lines
    val gridColor = Color.Gray.copy(alpha = 0.2f)
    for (i in 0..4) {
        val y = size.height * i / 4
        drawLine(
            color = gridColor,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx()
        )
    }

    // Draw chart line
    for (i in 0 until dataPoints.size - 1) {
        val currentPoint = dataPoints[i]
        val nextPoint = dataPoints[i + 1]
        
        val startX = i * stepX
        val startY = size.height - ((currentPoint.y - minY) / yRange * size.height)
        val endX = (i + 1) * stepX
        val endY = size.height - ((nextPoint.y - minY) / yRange * size.height)
        
        drawLine(
            color = chartColor,
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = 3.dp.toPx()
        )
    }
    
    // Draw data points
    dataPoints.forEachIndexed { index, dataPoint ->
        val x = index * stepX
        val y = size.height - ((dataPoint.y - minY) / yRange * size.height)
        
        val isSelected = selectedPoint == dataPoint
        val pointColor = if (isSelected) Color.Red else chartColor
        val pointRadius = if (isSelected) 6.dp.toPx() else 4.dp.toPx()
        
        drawCircle(
            color = pointColor,
            radius = pointRadius,
            center = Offset(x, y)
        )
    }
}

private fun findNearestDataPoint(
    offset: Offset,
    chartData: ChartData,
    canvasSize: androidx.compose.ui.geometry.Size
): DataPoint? {
    val dataPoints = chartData.dataPoints
    if (dataPoints.isEmpty()) return null

    val maxY = dataPoints.maxOfOrNull { it.y } ?: 1f
    val minY = dataPoints.minOfOrNull { it.y } ?: 0f
    val yRange = maxY - minY
    val stepX = canvasSize.width / (dataPoints.size - 1)

    var nearestPoint: DataPoint? = null
    var minDistance = Float.MAX_VALUE

    dataPoints.forEachIndexed { index, dataPoint ->
        val x = index * stepX
        val y = canvasSize.height - ((dataPoint.y - minY) / yRange * canvasSize.height)
        
        val distance = kotlin.math.sqrt(
            (offset.x - x) * (offset.x - x) + (offset.y - y) * (offset.y - y)
        )
        
        if (distance < minDistance && distance < 50f) { // 50px threshold
            minDistance = distance
            nearestPoint = dataPoint
        }
    }

    return nearestPoint
}