package com.volumecontroller.repository

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import com.volumecontroller.utils.VolumeChangeListener
import com.volumecontroller.utils.VolumeController
import com.volumecontroller.utils.VolumeUtils
import java.util.concurrent.CopyOnWriteArrayList

/**
 * 音量仓库实现类
 * 使用 AudioManager 与 Android 音频系统交互
 */
class VolumeRepository(private val context: Context) : VolumeController {
    
    private val audioManager: AudioManager = 
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    
    private val listeners = CopyOnWriteArrayList<VolumeChangeListener>()
    private val handler = Handler(Looper.getMainLooper())
    
    // 防抖处理
    private var lastUpdateTime = 0L
    private val debounceDelay = 100L // 100ms 防抖延迟
    
    // 音量变化广播接收器
    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                "android.media.VOLUME_CHANGED_ACTION" -> {
                    handleVolumeChanged()
                }
                "android.media.RINGER_MODE_CHANGED" -> {
                    handleRingerModeChanged()
                }
            }
        }
    }
    
    private var isReceiverRegistered = false
    
    init {
        registerVolumeReceiver()
    }
    
    private fun registerVolumeReceiver() {
        if (!isReceiverRegistered) {
            val filter = IntentFilter().apply {
                addAction("android.media.VOLUME_CHANGED_ACTION")
                addAction("android.media.RINGER_MODE_CHANGED")
            }
            context.registerReceiver(volumeReceiver, filter)
            isReceiverRegistered = true
        }
    }
    
    private fun unregisterVolumeReceiver() {
        if (isReceiverRegistered) {
            try {
                context.unregisterReceiver(volumeReceiver)
                isReceiverRegistered = false
            } catch (e: IllegalArgumentException) {
                // 接收器可能已经被注销
            }
        }
    }
    
    private fun handleVolumeChanged() {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastUpdateTime < debounceDelay) {
            return
        }
        lastUpdateTime = currentTime
        
        handler.post {
            notifyVolumeChanged()
        }
    }
    
    private fun handleRingerModeChanged() {
        handler.post {
            notifyVolumeChanged()
        }
    }
    
    private fun notifyVolumeChanged() {
        val mediaVolume = getMediaVolume()
        val ringerVolume = getRingerVolume()
        val notificationVolume = getNotificationVolume()
        
        listeners.forEach { listener ->
            try {
                listener.onMediaVolumeChanged(mediaVolume)
                listener.onRingerVolumeChanged(ringerVolume)
                listener.onNotificationVolumeChanged(notificationVolume)
            } catch (e: Exception) {
                // 防止监听器异常影响其他监听器
            }
        }
    }
    
    override fun getMediaVolume(): Int {
        return try {
            val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            VolumeUtils.volumeToPercentage(currentVolume, maxVolume)
        } catch (e: Exception) {
            0
        }
    }
    
    override fun getRingerVolume(): Int {
        return try {
            val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_RING)
            val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_RING)
            VolumeUtils.volumeToPercentage(currentVolume, maxVolume)
        } catch (e: Exception) {
            0
        }
    }
    
    override fun getNotificationVolume(): Int {
        return try {
            val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_NOTIFICATION)
            val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION)
            VolumeUtils.volumeToPercentage(currentVolume, maxVolume)
        } catch (e: Exception) {
            0
        }
    }
    
    override fun setMediaVolume(volume: Int) {
        try {
            val validVolume = VolumeUtils.validateVolumeRange(volume)
            val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val systemVolume = VolumeUtils.percentageToVolume(validVolume, maxVolume)
            
            audioManager.setStreamVolume(
                AudioManager.STREAM_MUSIC,
                systemVolume,
                0 // 不显示系统音量UI
            )
        } catch (e: SecurityException) {
            // 没有权限
        } catch (e: Exception) {
            // 其他异常
        }
    }
    
    override fun setRingerVolume(volume: Int) {
        try {
            val validVolume = VolumeUtils.validateVolumeRange(volume)
            val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_RING)
            val systemVolume = VolumeUtils.percentageToVolume(validVolume, maxVolume)
            
            audioManager.setStreamVolume(
                AudioManager.STREAM_RING,
                systemVolume,
                0
            )
        } catch (e: SecurityException) {
            // 没有权限
        } catch (e: Exception) {
            // 其他异常
        }
    }
    
    override fun setNotificationVolume(volume: Int) {
        try {
            val validVolume = VolumeUtils.validateVolumeRange(volume)
            val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION)
            val systemVolume = VolumeUtils.percentageToVolume(validVolume, maxVolume)
            
            audioManager.setStreamVolume(
                AudioManager.STREAM_NOTIFICATION,
                systemVolume,
                0
            )
        } catch (e: SecurityException) {
            // 没有权限
        } catch (e: Exception) {
            // 其他异常
        }
    }
    
    override fun getMaxMediaVolume(): Int {
        return try {
            audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        } catch (e: Exception) {
            15 // 默认值
        }
    }
    
    override fun getMaxRingerVolume(): Int {
        return try {
            audioManager.getStreamMaxVolume(AudioManager.STREAM_RING)
        } catch (e: Exception) {
            7 // 默认值
        }
    }
    
    override fun getMaxNotificationVolume(): Int {
        return try {
            audioManager.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION)
        } catch (e: Exception) {
            7 // 默认值
        }
    }
    
    override fun isMuted(): Boolean {
        return try {
            audioManager.ringerMode == AudioManager.RINGER_MODE_SILENT ||
            audioManager.ringerMode == AudioManager.RINGER_MODE_VIBRATE
        } catch (e: Exception) {
            false
        }
    }
    
    override fun setMuted(muted: Boolean) {
        try {
            if (muted) {
                audioManager.ringerMode = AudioManager.RINGER_MODE_SILENT
            } else {
                audioManager.ringerMode = AudioManager.RINGER_MODE_NORMAL
            }
        } catch (e: SecurityException) {
            // 没有权限
        } catch (e: Exception) {
            // 其他异常
        }
    }
    
    override fun registerVolumeChangeListener(listener: VolumeChangeListener) {
        if (!listeners.contains(listener)) {
            listeners.add(listener)
        }
    }
    
    override fun unregisterVolumeChangeListener(listener: VolumeChangeListener) {
        listeners.remove(listener)
    }
    
    /**
     * 获取当前铃声模式
     * @return 铃声模式描述
     */
    fun getCurrentRingerModeDescription(): String {
        return try {
            VolumeUtils.getRingerModeDescription(audioManager.ringerMode)
        } catch (e: Exception) {
            "未知"
        }
    }
    
    /**
     * 释放资源
     */
    fun release() {
        unregisterVolumeReceiver()
        listeners.clear()
    }
}