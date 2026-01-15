package com.volumecontroller.utils

/**
 * 音量控制接口
 * 定义核心音量控制功能，包括获取和设置三种音量类型的方法
 */
interface VolumeController {
    /**
     * 获取媒体音量
     * @return 当前媒体音量 (0-100)
     */
    fun getMediaVolume(): Int
    
    /**
     * 获取铃声音量
     * @return 当前铃声音量 (0-100)
     */
    fun getRingerVolume(): Int
    
    /**
     * 获取通知音量
     * @return 当前通知音量 (0-100)
     */
    fun getNotificationVolume(): Int
    
    /**
     * 设置媒体音量
     * @param volume 目标音量 (0-100)
     */
    fun setMediaVolume(volume: Int)
    
    /**
     * 设置铃声音量
     * @param volume 目标音量 (0-100)
     */
    fun setRingerVolume(volume: Int)
    
    /**
     * 设置通知音量
     * @param volume 目标音量 (0-100)
     */
    fun setNotificationVolume(volume: Int)
    
    /**
     * 获取媒体音量最大值
     * @return 媒体音量最大值
     */
    fun getMaxMediaVolume(): Int
    
    /**
     * 获取铃声音量最大值
     * @return 铃声音量最大值
     */
    fun getMaxRingerVolume(): Int
    
    /**
     * 获取通知音量最大值
     * @return 通知音量最大值
     */
    fun getMaxNotificationVolume(): Int
    
    /**
     * 检查是否静音
     * @return true 如果当前处于静音状态
     */
    fun isMuted(): Boolean
    
    /**
     * 设置静音状态
     * @param muted true 为静音，false 为取消静音
     */
    fun setMuted(muted: Boolean)
    
    /**
     * 注册音量变化监听器
     * @param listener 音量变化监听器
     */
    fun registerVolumeChangeListener(listener: VolumeChangeListener)
    
    /**
     * 取消注册音量变化监听器
     * @param listener 音量变化监听器
     */
    fun unregisterVolumeChangeListener(listener: VolumeChangeListener)
}

/**
 * 音量变化监听器接口
 */
interface VolumeChangeListener {
    /**
     * 媒体音量变化回调
     * @param volume 新的音量值 (0-100)
     */
    fun onMediaVolumeChanged(volume: Int)
    
    /**
     * 铃声音量变化回调
     * @param volume 新的音量值 (0-100)
     */
    fun onRingerVolumeChanged(volume: Int)
    
    /**
     * 通知音量变化回调
     * @param volume 新的音量值 (0-100)
     */
    fun onNotificationVolumeChanged(volume: Int)
}