// AccChart.kt
package com.yasir.labcpolarh10analyzer.ui.screen
import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet

/**
 * Displays a real-time accelerometer (ACC) waveform using three axes (X, Y, Z).
 *
 * This chart visualizes raw accelerometer samples received from the Polar H10
 * sensor and helps observe chest movement and motion artifacts during activity.
 *
 * Each axis is rendered as a separate colored line:
 * - X axis -> Red
 * - Y axis -> Green
 * - Z axis -> Blue
 *
 * The chart is read-only and optimized for continuous streaming updates.
 *
 * @param x List of acceleration values along the X-axis.
 * @param y List of acceleration values along the Y-axis.
 * @param z List of acceleration values along the Z-axis.
 * @param modifier Optional Compose modifier for layout control.
 */
@Composable
fun AccChart(
    x: List<Int>,
    y: List<Int>,
    z: List<Int>,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            LineChart(context).apply {
                description = Description().apply { text = "" }
                setTouchEnabled(false)
                setScaleEnabled(false)
                axisRight.isEnabled = false
                xAxis.isEnabled = false
                legend.isEnabled = true
            }
        },
        update = { chart ->
            val xSet = LineDataSet(
                x.mapIndexed { i, v -> Entry(i.toFloat(), v.toFloat()) },
                "X"
            ).apply {
                color = Color.RED
                setDrawCircles(false)
                setDrawValues(false)
            }
            val ySet = LineDataSet(
                y.mapIndexed { i, v -> Entry(i.toFloat(), v.toFloat()) },
                "Y"
            ).apply {
                color = Color.GREEN
                setDrawCircles(false)
                setDrawValues(false)
            }
            val zSet = LineDataSet(
                z.mapIndexed { i, v -> Entry(i.toFloat(), v.toFloat()) },
                "Z"
            ).apply {
                color = Color.BLUE
                setDrawCircles(false)
                setDrawValues(false)
            }
            chart.data = LineData(xSet, ySet, zSet)
            chart.invalidate()
        }
    )
}
