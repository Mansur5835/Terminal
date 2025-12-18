package com.terminal.app.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.terminal.app.data.network.ApiFactory
import com.terminal.app.data.network.ApiService
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TerminalViewModel() : ViewModel() {


    val api = ApiFactory.apiService

    private val _state = MutableStateFlow<TerminalScreenState>(TerminalScreenState.Initial)
    val state = _state.asStateFlow()


    private val exceptionHandler = CoroutineExceptionHandler { _, throwable ->
        println("loadBars error $throwable")
    }


    init {
        loadBars()
    }


    fun loadBars(timeFrame: TimeFrame = TimeFrame.HOUR_1) {
        viewModelScope.launch(exceptionHandler) {
            _state.value = TerminalScreenState.Loading
            val result = api.loadBars(timeFrame.value)
            val barList = result.barList
            _state.value = TerminalScreenState.Content(barList, timeFrame)
        }
    }

}