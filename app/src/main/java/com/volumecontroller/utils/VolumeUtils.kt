package com.volumecontroller.utils

import android.content.Context
import android.media.AudioManager
import android.os.Build
import androidx.annotation.RequiresApi

/**
 * 音量工具类
 * 提供音量相关的实用方法
 */
object VolumeUtils {
    
    /**
     * 将系统音量值转换为百分比 (0-100)
     * @param currentVolume 当前音量值
     * @param maxVolume 最大音量值
     * @return 百分比音量 (0-100)
     */
    fun volumeToPercentage(currentVolume: Int, maxVolume: Int): Int {
        if (maxVolume == 0) return 0
        return ((currentVolume.toFloat() / maxVolume.toFloat()) * 100).toInt()
    }
    
    /**
     * 将百分比转换为系统音量值
     * @param percentage 百分比音量 (0-100)
     * @param maxVolume 最大音量值
     * @return 系统音量值
     */
    fun percentageToVolume(percentage: Int, maxVolume: Int): Int {
        val clampedPercentage = percentage.coerceIn(0, 100)
        // 使用四舍五入确保音量变化能正确反映
        return ((clampedPercentage.toFloat() / 100.0f) * maxVolume + 0.5f).toInt().coerceIn(0, maxVolume)
    }
    
    /**
     * 检查是否有音频权限
     * @param context 上下文
     * @return true 如果有权限
     */
    fun hasAudioPermission(context: Context): Boolean {
        return try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            // 尝试获取音量，如果没有权限会抛出异常
            audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
            true
        } catch (e: SecurityException) {
            false
        }
    }
    
    /**
     * 获取铃声模式描述
     * @param ringerMode 铃声模式
     * @return 模式描述字符串
     */
    fun getRingerModeDescription(ringerMode: Int): String {
        return when (ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> "静音"
            AudioManager.RINGER_MODE_VIBRATE -> "振动"
            AudioManager.RINGER_MODE_NORMAL -> "正常"
            else -> "未知"
        }
    }
    
    /**
     * 检查设备是否支持振动
     * @param context 上下文
     * @return true 如果支持振动
     */
    fun isVibrationSupported(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            hasVibratorManagerSupport(context)
        } else {
            hasVibratorSupport(context)
        }
    }
    
    @RequiresApi(Build.VERSION_CODES.S)
    private fun hasVibratorManagerSupport(context: Context): Boolean {
        return try {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE)
            vibratorManager != null
        } catch (e: Exception) {
            false
        }
    }
    
    @Suppress("DEPRECATION")
    private fun hasVibratorSupport(context: Context): Boolean {
        return try {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as android.os.Vibrator
            vibrator.hasVibrator()
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * 验证音量值范围
     * @param volume 音量值
     * @return 限制在 0-100 范围内的音量值
     */
    fun validateVolumeRange(volume: Int): Int {
        return volume.coerceIn(0, 100)
    }
    
    /**
     * 计算音量变化的步长
     * @param maxVolume 最大音量
     * @return 建议的步长
     */
    fun calculateVolumeStep(maxVolume: Int): Int {
        return when {
            maxVolume <= 7 -> 1
            maxVolume <= 15 -> 1
            maxVolume <= 30 -> 2
            else -> maxVolume / 20 // 大约 5% 的步长
        }
    }
}