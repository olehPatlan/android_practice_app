package com.example.labs.data.remote

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import okhttp3.*
import java.util.concurrent.TimeUnit

class SocketManager(private val client: OkHttpClient) {

    private var webSocket: WebSocket? = null

    private val _state = MutableStateFlow(SocketState.DISCONNECTED)
    val state: StateFlow<SocketState> = _state

    private val _messages = MutableStateFlow<String?>(null)
    val messages: StateFlow<String?> = _messages

    private var connectionUrl: String? = null
    private var retryCount = 0
    private val maxRetries = 2
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    fun connect(url: String) {
        connectionUrl = url
        if (_state.value == SocketState.CONNECTED || _state.value == SocketState.CONNECTING) return

        if (retryCount > 0) {
            _state.value = SocketState.RECONNECTING
        } else {
            _state.value = SocketState.CONNECTING
        }

        val request = Request.Builder().url(url).build()
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                _state.value = SocketState.CONNECTED
                retryCount = 0
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                _messages.value = text
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                _state.value = SocketState.DISCONNECTED
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                _state.value = SocketState.DISCONNECTED
                handleReconnection()
            }
        })
    }

    private fun handleReconnection() {
        if (retryCount < maxRetries) {
            retryCount++
            scope.launch {
                delay(3000) // Затримка 3 секунди перед повторною спробою
                connectionUrl?.let { connect(it) }
            }
        }
    }

    fun send(message: String) {
        if (_state.value == SocketState.CONNECTED) {
            webSocket?.send(message)
        }
    }

    fun disconnect() {
        webSocket?.close(1000, "Додаток закрив з'єднання")
        _state.value = SocketState.DISCONNECTED
        retryCount = 0
    }
}