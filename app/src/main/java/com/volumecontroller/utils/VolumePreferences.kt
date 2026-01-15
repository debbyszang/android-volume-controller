package com.volumecontroller.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * 音量配置管理工具类
 * 负责音量相关配置的持久化存储和读取
 */
class VolumePreferences(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )
    
    /**
     * 保存默认恢复音量百分比
     * @param percentage 音量百分比 (0-100)
     */
    fun saveDefaultVolumePercentage(percentage: Int) {
        val validPercentage = percentage.coerceIn(0, 100)
        prefs.edit().putInt(KEY_DEFAULT_VOLUME_PERCENTAGE, validPercentage).apply()
    }
    
    /**
     * 获取默认恢复音量百分比
     * @return 音量百分比，默认 50%
     */
    fun getDefaultVolumePercentage(): Int {
        return prefs.getInt(KEY_DEFAULT_VOLUME_PERCENTAGE, DEFAULT_VOLUME_PERCENTAGE)
    }
    
    /**
     * 重置为默认值
     */
    fun resetToDefault() {
        saveDefaultVolumePercentage(DEFAULT_VOLUME_PERCENTAGE)
    }
    
    companion object {
        private const val PREFS_NAME = "volume_settings"
        private const val KEY_DEFAULT_VOLUME_PERCENTAGE = "default_volume_percentage"
        private const val DEFAULT_VOLUME_PERCENTAGE = 50
        
        @Volatile
        private var instance: VolumePreferences? = null
        
        /**
         * 获取单例实例
         */
        fun getInstance(context: Context): VolumePreferences {
            return instance ?: synchronized(this) {
                instance ?: VolumePreferences(context.applicationContext).also { instance = it }
            }
        }
    }
}
