// HrChart.kt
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
 * Displays a real-time heart rate line chart using MPAndroidChart.
 *
 * This composable visualizes incoming heart rate (HR) values as a continuous
 * time-series plot. It is used to give the user an intuitive overview of
 * heart rate trends during the recording session.
 *
 * The chart:
 * - Uses a fixed Y-axis range suitable for typical heart rates (40-200 bpm)
 * - Disables interaction (zoom/pan) for stability during live updates
 * - Updates dynamically as new HR samples arrive
 *
 * @param hrValues List of heart rate values (in bpm) to be plotted.
 * @param modifier Optional modifier for layout customization.
 */
@Composable
fun HrChart(
    hrValues: List<Int>,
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
                axisLeft.axisMinimum = 40f
                axisLeft.axisMaximum = 200f
                legend.isEnabled = false
            }
        },
        update = { chart ->
            val entries = hrValues.mapIndexed { index, hr ->
                Entry(index.toFloat(), hr.toFloat())
            }
            val dataSet = LineDataSet(entries, "HR").apply {
                color = Color.RED
                setDrawCircles(false)
                lineWidth = 2f
                setDrawValues(false)
            }
            chart.data = LineData(dataSet)
            chart.invalidate()
        }
    )
}
