package com.terminal.app.presentation

import android.annotation.SuppressLint

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastForEachIndexed
import com.terminal.app.data.model.Bar
import java.util.Calendar
import java.util.Locale

import kotlin.math.roundToInt


@Composable
fun TerminalChars(
    terminalState: TerminalState,
    changeTerminalState: (TerminalState) -> Unit,
    timeFrame: TimeFrame
) {


    val transformableState = rememberTransformableState { zoomChange, panChange, _ ->
        val visibleBarsCount =
            (terminalState.visibleBarsCount / zoomChange).roundToInt()
                .coerceIn(MIN_VISIBLE_BARS_COUNT, terminalState.bars.size)


        val scrolledBy = (terminalState.scrolledBy + panChange.x)
            .coerceAtLeast(0f)
            .coerceAtMost(terminalState.bars.size * terminalState.barWidth - terminalState.terminalWidth)

        changeTerminalState(
            terminalState.copy(
                visibleBarsCount = visibleBarsCount,
                scrolledBy = scrolledBy,
            )
        )


    }


    val textMeasurer = rememberTextMeasurer()
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .padding(
                top = 32.dp,
                bottom = 32.dp
            )
            .transformable(transformableState)
            .onSizeChanged {
                changeTerminalState(
                    terminalState.copy(
                        terminalWidth = it.width.toFloat(),
                        terminalHeight = it.height.toFloat()
                    )
                )
            },
    ) {


        translate(left = terminalState.scrolledBy) {
            terminalState.bars.fastForEachIndexed { index, bar ->
                val offsetX = size.width - index * terminalState.barWidth
                drawTimeDelimiter(
                    bar = bar,
                    nextBar = if (index < terminalState.bars.size - 1) {
                        terminalState.bars[index + 1]
                    } else {
                        null
                    },
                    timeFrame = timeFrame,
                    offsetX = offsetX,
                    textMeasurer = textMeasurer


                )
                drawLine(
                    color = Color.White,
                    start = Offset(
                        offsetX,
                        size.height - (bar.low - terminalState.min) * terminalState.pxPerPoint
                    ),
                    end = Offset(
                        offsetX,
                        size.height - (bar.high - terminalState.min) * terminalState.pxPerPoint
                    ),
                    strokeWidth = 1f
                )

                drawLine(
                    color = if (bar.open < bar.close) Color.Green else Color.Red,
                    start = Offset(
                        offsetX,
                        size.height - (bar.open - terminalState.min) * terminalState.pxPerPoint
                    ),
                    end = Offset(
                        offsetX,
                        size.height - (bar.close - terminalState.min) * terminalState.pxPerPoint
                    ),
                    strokeWidth = terminalState.barWidth / 2

                )
            }

        }


    }
}

@SuppressLint("DefaultLocale")
private fun DrawScope.drawTimeDelimiter(
    bar: Bar,
    nextBar: Bar?,
    timeFrame: TimeFrame,
    offsetX: Float,
    textMeasurer: TextMeasurer
) {

    val calendar = bar.calendar

    val minutes = calendar.get(Calendar.MINUTE)
    val hours = calendar.get(Calendar.HOUR_OF_DAY)
    val day = calendar.get(Calendar.DAY_OF_MONTH)

    val shouldDrawDelimiter = when (timeFrame) {
        TimeFrame.MIN_5 -> {
            minutes == 0
        }

        TimeFrame.MIN_15 -> {
            minutes == 0 && hours % 2 == 0
        }

        TimeFrame.MIN_30, TimeFrame.HOUR_1 -> {
            val nextBarDay = nextBar?.calendar?.get(Calendar.DAY_OF_MONTH)
            nextBarDay != day


        }
    }

    if (shouldDrawDelimiter.not()) return



    drawLine(
        color = Color.White.copy(alpha = 0.5f),
        start = Offset(
            offsetX,
            0f,
        ),
        end = Offset(
            offsetX,
            size.height
        ),
        strokeWidth = 1f,
        pathEffect = PathEffect.dashPathEffect(
            intervals = floatArrayOf(4.dp.toPx(), 4.dp.toPx())
        )

    )

    val nameOfMonth = calendar.getDisplayName(
        Calendar.MONTH,
        Calendar.SHORT,
        Locale.getDefault()
    )
    val text = when (timeFrame) {
        TimeFrame.MIN_5, TimeFrame.MIN_15 -> {
            String.format("%02d:00", hours)
        }

        TimeFrame.MIN_30, TimeFrame.HOUR_1 -> {
            String.format("%s %s", day, nameOfMonth)
        }
    }

    val textLayoutResult = textMeasurer.measure(
        text = text,
        style = TextStyle(
            fontSize = 12.sp,
            color = Color.White,
        )
    )


    drawText(
        textLayoutResult = textLayoutResult,
        topLeft = Offset(offsetX - textLayoutResult.size.width / 2, size.height)
    )
}
