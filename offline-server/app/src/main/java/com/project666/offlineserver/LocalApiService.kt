package com.project666.offlineserver

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

class LocalApiService : Service() {
    @Volatile private var running = false
    private var server: ServerSocket? = null
    private var gameTcpProbe: GameTcpProbe? = null

    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel("offline_api", "Local test API", NotificationManager.IMPORTANCE_LOW))
        }
        val notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, "offline_api").setContentTitle("本地测试服务运行中").setContentText("HTTP 127.0.0.1:18080 · TCP 18081").setSmallIcon(android.R.drawable.stat_notify_sync).build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this).setContentTitle("本地测试服务运行中").setContentText("127.0.0.1:18080").setSmallIcon(android.R.drawable.stat_notify_sync).build()
        }
        startForeground(1, notification)
        running = true
        gameTcpProbe = GameTcpProbe(18081).also { it.start() }
        thread(name = "local-api-accept") {
            try {
                server = ServerSocket(18080, 32, java.net.InetAddress.getByName("127.0.0.1"))
                while (running) {
                    val socket = server!!.accept()
                    thread { handle(socket) }
                }
            } catch (_: Exception) { }
        }
    }

    private fun handle(socket: Socket) {
        socket.use { s ->
            try {
                s.soTimeout = 3000
                val input = s.getInputStream().bufferedReader()
                val request = input.readLine() ?: return
                while (true) { val line = input.readLine() ?: break; if (line.isEmpty()) break }
                val path = request.split(" ").getOrNull(1) ?: "/"
                val body = when (path) {
                    "/health" -> """{"ok":true,"service":"offline-test-stub","version":"0.1.0"}"""
                    "/api/offline/profile" -> """{"mode":"local-test","playerId":"LOCAL-TEST-001","nickname":"Offline Tester","level":1,"vipLevel":0,"coins":0}"""
                    "/api/offline/config" -> """{"mode":"local-test","features":["health","profile","static-config"],"payments":"disabled","officialAuth":"not-implemented"}"""
                    else -> """{"ok":false,"error":"not_found","path":"$path"}"""
                }
                val status = if (path in setOf("/health", "/api/offline/profile", "/api/offline/config")) "200 OK" else "404 Not Found"
                val bytes = body.toByteArray(Charsets.UTF_8)
                val out = s.getOutputStream()
                out.write(("HTTP/1.1 $status\r\nContent-Type: application/json; charset=utf-8\r\nContent-Length: ${bytes.size}\r\nConnection: close\r\n\r\n").toByteArray())
                out.write(bytes); out.flush()
            } catch (_: Exception) { }
        }
    }

    override fun onDestroy() {
        running = false
        gameTcpProbe?.stop()
        gameTcpProbe = null
        try { server?.close() } catch (_: Exception) { }
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
