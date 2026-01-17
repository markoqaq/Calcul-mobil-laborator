package com.example.lab9

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import android.util.Log
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket

class SocketService : Service() {

    companion object {
        private const val LOG_TAG = "SocketService"
        const val PORT = 8089
    }

    private val binder = LocalBinder()
    private var serverSocket: ServerSocket? = null
    private var isRunning = false
    private var onMessageReceived: ((String) -> Unit)? = null
    private var onStatusChanged: ((String) -> Unit)? = null

    inner class LocalBinder : Binder() {
        fun getService(): SocketService = this@SocketService
    }

    override fun onBind(intent: Intent?): IBinder {
        Log.v(LOG_TAG, "in onBind")
        return binder
    }

    override fun onCreate() {
        super.onCreate()
        Log.v(LOG_TAG, "in onCreate")
        startServer()
    }

    fun setOnMessageReceivedListener(listener: (String) -> Unit) {
        onMessageReceived = listener
    }

    fun setOnStatusChangedListener(listener: (String) -> Unit) {
        onStatusChanged = listener
    }

    private fun startServer() {
        isRunning = true
        Thread {
            try {
                serverSocket = ServerSocket(PORT)
                Log.v(LOG_TAG, "Server started on port $PORT")
                onStatusChanged?.invoke("Server started on port $PORT")

                while (isRunning) {
                    Log.v(LOG_TAG, "Waiting for client connection...")
                    onStatusChanged?.invoke("Waiting for client connection...")

                    try {
                        val clientSocket = serverSocket?.accept()
                        if (clientSocket != null) {
                            Log.v(LOG_TAG, "Client connected: ${clientSocket.inetAddress}")
                            onStatusChanged?.invoke("Client connected: ${clientSocket.inetAddress}")
                            handleClient(clientSocket)
                        }
                    } catch (e: Exception) {
                        if (isRunning) {
                            Log.e(LOG_TAG, "Error accepting client: ${e.message}")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e(LOG_TAG, "Server error: ${e.message}")
                onStatusChanged?.invoke("Server error: ${e.message}")
            }
        }.start()
    }

    private fun handleClient(socket: Socket) {
        Thread {
            try {
                val reader = BufferedReader(InputStreamReader(socket.getInputStream(), "UTF-8"))
                val writer = PrintWriter(socket.getOutputStream(), true)

                // Send welcome message
                writer.println("Welcome to Android TCP Server!")

                var line: String?
                while (socket.isConnected && !socket.isClosed) {
                    line = reader.readLine()
                    if (line == null) break

                    Log.v(LOG_TAG, "Received message: $line")
                    onMessageReceived?.invoke(line)

                    // Echo back the message
                    writer.println("Server received: $line")
                }

                Log.v(LOG_TAG, "Client disconnected")
                onStatusChanged?.invoke("Client disconnected")
                socket.close()
            } catch (e: Exception) {
                Log.e(LOG_TAG, "Error handling client: ${e.message}")
                onStatusChanged?.invoke("Client error: ${e.message}")
            }
        }.start()
    }

    fun stopServer() {
        isRunning = false
        try {
            serverSocket?.close()
            serverSocket = null
            Log.v(LOG_TAG, "Server stopped")
            onStatusChanged?.invoke("Server stopped")
        } catch (e: Exception) {
            Log.e(LOG_TAG, "Error stopping server: ${e.message}")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        stopServer()
        Log.v(LOG_TAG, "in onDestroy")
    }

    override fun onUnbind(intent: Intent?): Boolean {
        Log.v(LOG_TAG, "in onUnbind")
        return true
    }

    override fun onRebind(intent: Intent?) {
        Log.v(LOG_TAG, "in onRebind")
        super.onRebind(intent)
    }
}
