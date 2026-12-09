package com.example.mvvmdemo

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider

class MainActivity : AppCompatActivity() {

    lateinit var viewModel: MainViewModel

    private lateinit var spinnerCrypto: Spinner
    private lateinit var spinnerFiat: Spinner
    private lateinit var tvCurrentQuote: TextView
    private lateinit var btnUpdate: Button
    private lateinit var etInterval: EditText
    private lateinit var btnTimer: Button
    private lateinit var lvHistory: ListView

    private val historyDisplayList = mutableListOf<String>()
    private lateinit var historyAdapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        initView()
        observeViewModel()
    }

    private fun initView() {
        spinnerCrypto = findViewById(R.id.spinnerCrypto)
        spinnerFiat = findViewById(R.id.spinnerFiat)
        tvCurrentQuote = findViewById(R.id.tvCurrentQuote)
        btnUpdate = findViewById(R.id.btnUpdate)
        etInterval = findViewById(R.id.etInterval)
        btnTimer = findViewById(R.id.btnTimer)
        lvHistory = findViewById(R.id.lvHistory)

        ArrayAdapter.createFromResource(
            this,
            R.array.crypto_currencies,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerCrypto.adapter = adapter
        }

        ArrayAdapter.createFromResource(
            this,
            R.array.fiat_currencies,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerFiat.adapter = adapter
        }

        historyAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            historyDisplayList
        )
        lvHistory.adapter = historyAdapter

        btnUpdate.setOnClickListener {
            val (crypto, fiat) = getSelectedPair()
            viewModel.fetchQuote(crypto, fiat)
        }

        btnTimer.setOnClickListener {
            if (viewModel.isTimerRunning.value == true) {
                viewModel.stopTimer()
            } else {
                val interval = etInterval.text.toString().toLongOrNull()
                if (interval == null || interval <= 0) {
                    Toast.makeText(
                        this,
                        "Введите интервал в секундах (больше 0)",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setOnClickListener
                }
                viewModel.startTimer(interval) { getSelectedPair() }
            }
        }
    }

    private fun observeViewModel() {
        viewModel.currentQuote.observe(this) { quote ->
            tvCurrentQuote.text = quote
        }

        viewModel.historyList.observe(this) { list ->
            historyDisplayList.clear()
            historyDisplayList.addAll(list)
            historyAdapter.notifyDataSetChanged()
        }

        viewModel.isTimerRunning.observe(this) { running ->
            btnTimer.setText(
                if (running) R.string.btn_stop_timer else R.string.btn_start_timer
            )
            etInterval.isEnabled = !running
        }
    }

    private fun getSelectedPair(): Pair<String, String> {
        val crypto = spinnerCrypto.selectedItem?.toString() ?: "BTC"
        val fiat = spinnerFiat.selectedItem?.toString() ?: "USD"
        return crypto to fiat
    }
}
