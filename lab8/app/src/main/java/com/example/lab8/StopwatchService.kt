package com.example.lab8

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.os.Handler
import android.os.Looper

class StopwatchService : Service() {

    private val binder = StopwatchBinder()
    private var seconds = 0
    private var isRunning = false
    private val handler = Handler(Looper.getMainLooper())
    
    private var onTickListener: ((Int) -> Unit)? = null

    private val runnable = object : Runnable {
        override fun run() {
            if (isRunning) {
                seconds++
                onTickListener?.invoke(seconds)
                handler.postDelayed(this, 1000)
            }
        }
    }

    inner class StopwatchBinder : Binder() {
        fun getService(): StopwatchService = this@StopwatchService
    }

    override fun onBind(intent: Intent?): IBinder {
        return binder
    }

    fun setOnTickListener(listener: (Int) -> Unit) {
        onTickListener = listener
    }

    fun start() {
        if (!isRunning) {
            isRunning = true
            handler.post(runnable)
        }
    }

    fun stop() {
        isRunning = false
        handler.removeCallbacks(runnable)
    }

    fun reset() {
        stop()
        seconds = 0
        onTickListener?.invoke(seconds)
    }

    fun getSeconds(): Int = seconds

    fun isRunning(): Boolean = isRunning

    override fun onDestroy() {
        super.onDestroy()
        stop()
    }
}
