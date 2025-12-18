package com.terminal.app.presentation

import android.annotation.SuppressLint
import android.icu.util.Calendar
import android.os.Parcelable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.TransformableState
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.terminal.app.R
import com.terminal.app.data.model.Bar
import kotlinx.serialization.descriptors.PrimitiveKind
import java.util.Locale


@Composable
fun Terminal(viewModel: TerminalViewModel = viewModel()) {

    val state by viewModel.state.collectAsState()



    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        when (val currentState = state) {
            is TerminalScreenState.Content -> {
                var terminalState by rememberSaveable {
                    mutableStateOf(
                        TerminalState(currentState.list)
                    )
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    TerminalChars(
                        terminalState = terminalState,
                        timeFrame = currentState.timeFrame,
                        changeTerminalState = {
                            terminalState = it
                        })
                    currentState.list.firstOrNull()?.let {
                        Prices(
                            max = terminalState.max,
                            min = terminalState.min,
                            pxPerPoint = terminalState.pxPerPoint,
                            lastPrice = it.close,
                        )
                    }

                    TimeFrames(currentState.timeFrame) {
                        viewModel.loadBars(it)
                    }
                }

            }

            TerminalScreenState.Initial -> {
                Loading()
            }

            TerminalScreenState.Loading -> {
                Loading()
            }
        }
    }


}


@Composable
private fun Loading() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}


@Composable
private fun Prices(
    max: Float,
    min: Float,
    pxPerPoint: Float,
    lastPrice: Float,
) {

    val textMeasurer = rememberTextMeasurer()

    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .padding(vertical = 32.dp)

    ) {
        drawPrices(
            min = min,
            max = max,
            pxPerPoint = pxPerPoint,
            lastPrice = lastPrice,
            textMeasurer = textMeasurer
        )
    }
}


const val MIN_VISIBLE_BARS_COUNT = 20


private fun DrawScope.drawPrices(
    max: Float,
    min: Float,
    pxPerPoint: Float,
    lastPrice: Float,
    textMeasurer: TextMeasurer
) {


    // max price

    drawDashedLine(
        start = Offset(0f, 0f),
        end = Offset(size.width, 0f),
    )

    drawTextPrice(
        textMeasurer = textMeasurer,
        price = max,
        offsetY = 0f
    )

    // last price
    drawDashedLine(
        start = Offset(0f, size.height - (lastPrice - min) * pxPerPoint),
        end = Offset(size.width, size.height - (lastPrice - min) * pxPerPoint),
    )

    drawTextPrice(
        textMeasurer = textMeasurer,
        price = lastPrice,
        offsetY = size.height - (lastPrice - min) * pxPerPoint
    )

    // last price
    drawDashedLine(
        start = Offset(0f, size.height),
        end = Offset(size.width, size.height),
    )

    drawTextPrice(
        textMeasurer = textMeasurer,
        price = min,
        offsetY = size.height
    )

}


private fun DrawScope.drawTextPrice(
    textMeasurer: TextMeasurer,
    price: Float,
    offsetY: Float,
) {

    val textLayoutResult = textMeasurer.measure(
        text = price.toString(),
        style = TextStyle(
            fontSize = 12.sp,
            color = Color.White,
        )
    )


    drawText(
        textLayoutResult = textLayoutResult,
        topLeft = Offset(size.width - textLayoutResult.size.width, offsetY)
    )

}


private fun DrawScope.drawDashedLine(
    color: Color = Color.White,
    start: Offset,
    end: Offset,
) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = 1f,
        pathEffect = PathEffect.dashPathEffect(
            intervals = floatArrayOf(
                4.dp.toPx(), 4.dp.toPx(),
            )
        )
    )
}


@Composable
private fun TimeFrames(
    selectedTimeFrame: TimeFrame,
    onTimeFrameSelected: (TimeFrame) -> Unit,
) {
    Row(
        modifier = Modifier
            .wrapContentSize()
            .padding(top = 32.dp, start = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    )
    {

        TimeFrame.entries.map {
            val isSelected = selectedTimeFrame == it
            val labelResId = when (it) {
                TimeFrame.MIN_5 -> R.string.timeframe_5_minutes
                TimeFrame.MIN_15 -> R.string.timeframe_15_minutes
                TimeFrame.MIN_30 -> R.string.timeframe_30_minutes
                TimeFrame.HOUR_1 -> R.string.timeframe_1_hour
            }
            AssistChip(
                onClick = {
                    onTimeFrameSelected(it)
                },
                label = {
                    Text(stringResource(labelResId))
                },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (isSelected) Color.White else Color.Black,
                    labelColor = if (isSelected) Color.Black else Color.White,
                )
            )
        }
    }
}



