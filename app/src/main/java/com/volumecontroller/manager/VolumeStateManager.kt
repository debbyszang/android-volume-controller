package com.volumecontroller.manager

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioManager
import com.volumecontroller.utils.VolumePreferences

/**
 * 音量状态管理器
 * 负责音量状态持久化和静音前音量记忆
 */
class VolumeStateManager(private val context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )
    
    private val audioManager: AudioManager = 
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    
    private val volumePreferences: VolumePreferences = 
        VolumePreferences.getInstance(context)
    
    /**
     * 保存当前音量（静音前）
     */
    fun saveCurrentVolume(volume: Int) {
        prefs.edit().putInt(KEY_LAST_VOLUME, volume).apply()
    }
    
    /**
     * 获取上次保存的音量
     * @return 上次音量值，使用用户设置的默认音量百分比
     */
    fun getLastVolume(): Int {
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val volumePercentage = volumePreferences.getDefaultVolumePercentage()
        val defaultVolume = (maxVolume * volumePercentage / 100f).toInt()
        return prefs.getInt(KEY_LAST_VOLUME, defaultVolume)
    }
    
    /**
     * 判断当前是否静音
     */
    fun isMuted(): Boolean {
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        return currentVolume == 0
    }
    
    /**
     * 设置静音状态
     */
    fun setMuted(muted: Boolean) {
        prefs.edit().putBoolean(KEY_IS_MUTED, muted).apply()
    }
    
    /**
     * 获取当前媒体音量
     */
    fun getCurrentVolume(): Int {
        return audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
    }
    
    /**
     * 获取最大音量
     */
    fun getMaxVolume(): Int {
        return audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
    }
    
    /**
     * 静音（保存当前音量）
     */
    fun mute() {
        val currentVolume = getCurrentVolume()
        if (currentVolume > 0) {
            saveCurrentVolume(currentVolume)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, 0, 0)
            setMuted(true)
        }
    }
    
    /**
     * 恢复音量（使用上次保存的音量）
     */
    fun unmute() {
        val lastVolume = getLastVolume()
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, lastVolume, 0)
        setMuted(false)
    }
    
    companion object {
        private const val PREFS_NAME = "volume_state_prefs"
        private const val KEY_LAST_VOLUME = "last_volume"
        private const val KEY_IS_MUTED = "is_muted"
    }
}
