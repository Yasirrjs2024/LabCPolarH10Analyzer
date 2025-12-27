// RrTachogramChart.kt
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
 * Displays a real-time RR tachogram using MPAndroidChart.
 *
 * This composable visualizes RR interval values (time between heartbeats)
 * as a time-series plot. It provides insights into heart rate variability
 * by showing fluctuations in RR intervals over time.
 *
 * The chart:
 * - Uses a fixed Y-axis range suitable for typical RR intervals (300-1400 ms)
 * - Enables touch interaction but disables scaling for stability
 * - Updates dynamically as new RR samples arrive
 *
 * @param rrValues List of RR interval values (in milliseconds) to be plotted.
 * @param modifier Optional modifier for layout customization.
 */
@Composable
fun RrTachogramChart(
    rrValues: List<Int>,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            LineChart(context).apply {
                description = Description().apply { text = "" }
                setTouchEnabled(true)
                setScaleEnabled(false)
                axisRight.isEnabled = false
                xAxis.isEnabled = false
                legend.isEnabled = false
                // Typical RR range (ms) - can be adjusted later
                axisLeft.axisMinimum = 300f
                axisLeft.axisMaximum = 1400f
            }
        },
        update = { chart ->
            val entries = rrValues.mapIndexed { index, rr ->
                Entry(index.toFloat(), rr.toFloat())
            }
            val dataSet = LineDataSet(entries, "RR").apply {
                color = Color.BLUE
                setDrawCircles(false)
                lineWidth = 2f
                setDrawValues(false)
            }
            chart.data = LineData(dataSet)
            chart.invalidate()
        }
    )
}
