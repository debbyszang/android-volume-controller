package com.volumecontroller.tile

import android.content.Intent
import android.media.AudioManager
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import com.volumecontroller.manager.VolumeStateManager
import com.volumecontroller.ui.VolumeControlActivity

/**
 * 音量控制磁贴服务
 * 
 * 功能：
 * - 单击：快速静音/恢复音量
 * - 长按：自动打开音量调节浮窗（通过 AndroidManifest 配置）
 * 
 * 长按实现：
 * AndroidManifest.xml 中为 VolumeControlActivity 添加了 intent-filter：
 * <action android:name="android.service.quicksettings.action.QS_TILE_PREFERENCES" />
 * 这样长按磁贴时系统会自动打开 VolumeControlActivity 而不是应用设置页
 */
class VolumeTileService : TileService() {
    
    private lateinit var volumeStateManager: VolumeStateManager
    private lateinit var audioManager: AudioManager
    
    override fun onCreate() {
        super.onCreate()
        volumeStateManager = VolumeStateManager(this)
        audioManager = getSystemService(AUDIO_SERVICE) as AudioManager
    }
    
    /**
     * 处理磁贴点击事件（短按）
     * 单击：快速静音/恢复音量
     */
    override fun onClick() {
        super.onClick()
        toggleMute()
    }
    
    /**
     * 切换静音状态
     */
    private fun toggleMute() {
        if (volumeStateManager.isMuted()) {
            volumeStateManager.unmute()
        } else {
            volumeStateManager.mute()
        }
        
        updateTileState()
    }
    
    /**
     * 磁贴添加到快速设置时调用
     */
    override fun onTileAdded() {
        super.onTileAdded()
        updateTileState()
    }
    
    /**
     * 磁贴被移除时调用
     */
    override fun onTileRemoved() {
        super.onTileRemoved()
    }
    
    /**
     * 磁贴开始监听时调用
     */
    override fun onStartListening() {
        super.onStartListening()
        updateTileState()
    }
    
    /**
     * 磁贴停止监听时调用
     */
    override fun onStopListening() {
        super.onStopListening()
    }
    
    /**
     * 更新磁贴状态
     */
    private fun updateTileState() {
        qsTile?.apply {
            val isMuted = volumeStateManager.isMuted()
            
            // 根据静音状态更新磁贴
            state = if (isMuted) Tile.STATE_INACTIVE else Tile.STATE_ACTIVE
            
            // 更新磁贴标签
            label = if (isMuted) "音量控制 (静音)" else "音量控制"
            
            updateTile()
        }
    }
}
