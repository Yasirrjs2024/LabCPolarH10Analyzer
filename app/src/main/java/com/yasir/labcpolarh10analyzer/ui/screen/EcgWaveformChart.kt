// EcgWaveformChart.kt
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
 * Displays a real-time ECG waveform using MPAndroidChart.
 *
 * This composable visualizes raw ECG voltage samples streamed from
 * the Polar H10 sensor. The waveform represents electrical heart
 * activity over time and updates continuously as new samples arrive.
 *
 * The chart is configured for:
 * - Real-time rendering (no interaction or scaling)
 * - Fixed Y-axis range suitable for ECG signals
 * - Smooth line visualization without point markers
 *
 * @param ecgSamples List of raw ECG voltage values (in microvolts).
 * @param modifier Optional modifier for layout and sizing.
 */
@Composable
fun EcgWaveformChart(
    ecgSamples: List<Int>,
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
                legend.isEnabled = false
                axisLeft.axisMinimum = -2000f
                axisLeft.axisMaximum = 2000f
            }
        },
        update = { chart ->
            val entries = ecgSamples.mapIndexed { i, v ->
                Entry(i.toFloat(), v.toFloat())
            }
            val dataSet = LineDataSet(entries, "ECG").apply {
                color = Color.GREEN
                setDrawCircles(false)
                lineWidth = 1.5f
                setDrawValues(false)
            }
            chart.data = LineData(dataSet)
            chart.invalidate()
        }
    )
}