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
            text = "Project 666 本机服务\nHTTP：127.0.0.1:18080\n游戏 TCP 探针：0.0.0.0:18081\n\n已支持：封包/XOR、心跳、测试登录、角色创建/选角（内存）\n未支持：场景加载、地图/NPC、战斗和多人世界同步\n\n注意：这是协议测试探针，不是可连接原版客户端的完整私服。"
            textSize = 18f
            setPadding(32, 48, 32, 32)
        }
        setContentView(view)
    }
}
