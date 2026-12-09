package com.example.mvvmdemo

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel : ViewModel() {

    private val repository = CryptoRepository()
    private val historyItems = mutableListOf<String>()
    private var timerJob: Job? = null

    private val _currentQuote = MutableLiveData<String>()
    val currentQuote: LiveData<String> = _currentQuote

    private val _historyList = MutableLiveData<List<String>>(emptyList())
    val historyList: LiveData<List<String>> = _historyList

    private val _isTimerRunning = MutableLiveData(false)
    val isTimerRunning: LiveData<Boolean> = _isTimerRunning

    fun fetchQuote(crypto: String, fiat: String) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                repository.fetchPrice(crypto, fiat)
            }

            result.onSuccess { price ->
                val formattedPrice = String.format(Locale.US, "%.2f", price)
                val quoteText = "1 $crypto = $formattedPrice $fiat"
                _currentQuote.value = quoteText

                val time = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
                historyItems.add(0, "[$time] $crypto <> $fiat: $formattedPrice")
                _historyList.value = historyItems.toList()
            }.onFailure { error ->
                _currentQuote.value = "Ошибка: ${error.localizedMessage ?: "нет сети"}"
            }
        }
    }

    fun startTimer(intervalSeconds: Long, getPair: () -> Pair<String, String>) {
        stopTimer()
        val safeInterval = intervalSeconds.coerceAtLeast(1L)
        _isTimerRunning.value = true

        timerJob = viewModelScope.launch {
            while (isActive) {
                val (crypto, fiat) = getPair()
                fetchQuote(crypto, fiat)
                delay(safeInterval * 1000L)
            }
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
        _isTimerRunning.value = false
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
    }
}
