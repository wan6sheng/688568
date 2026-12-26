package com.project666.offlineserver

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        startForegroundService(Intent(this, LocalApiService::class.java))
        val view = TextView(this).apply {
            text = "本地测试服务\n监听地址：127.0.0.1:18080\n\nGET /health\nGET /api/offline/profile\nGET /api/offline/config\n\n注意：这是独立测试桩，不是游戏官方协议服务端。"
            textSize = 18f
            setPadding(32, 48, 32, 32)
        }
        setContentView(view)
    }
}
