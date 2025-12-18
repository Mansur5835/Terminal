package com.terminal.app.presentation

import com.terminal.app.data.model.Bar

sealed class TerminalScreenState {
    object Initial : TerminalScreenState()
    object Loading : TerminalScreenState()
    data class Content(val list: List<Bar>, val timeFrame: TimeFrame) : TerminalScreenState()
}