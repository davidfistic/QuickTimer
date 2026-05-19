package com.davidfistic.quicktimer

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.davidfistic.quicktimer.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private val handler = Handler(Looper.getMainLooper())
    private var elapsedMs = 0L
    private var startTimeMs = 0L
    private var running = false

    private val ticker = object : Runnable {
        override fun run() {
            elapsedMs = System.currentTimeMillis() - startTimeMs
            updateDisplay()
            handler.postDelayed(this, 10)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        updateDisplay()

        binding.btnStartStop.setOnClickListener {
            if (running) pause() else start()
        }

        binding.btnReset.setOnClickListener {
            reset()
        }
    }

    private fun start() {
        startTimeMs = System.currentTimeMillis() - elapsedMs
        running = true
        binding.btnStartStop.text = getString(R.string.stop)
        handler.post(ticker)
    }

    private fun pause() {
        running = false
        binding.btnStartStop.text = getString(R.string.start)
        handler.removeCallbacks(ticker)
    }

    private fun reset() {
        pause()
        elapsedMs = 0L
        updateDisplay()
    }

    private fun updateDisplay() {
        val ms = (elapsedMs % 1000) / 10
        val seconds = (elapsedMs / 1000) % 60
        val minutes = (elapsedMs / 60000) % 60
        val hours = elapsedMs / 3600000
        binding.tvTime.text = if (hours > 0) {
            String.format("%02d:%02d:%02d.%02d", hours, minutes, seconds, ms)
        } else {
            String.format("%02d:%02d.%02d", minutes, seconds, ms)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(ticker)
    }
}
