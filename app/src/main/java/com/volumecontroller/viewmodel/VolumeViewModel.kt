package com.volumecontroller.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.volumecontroller.repository.VolumeRepository
import com.volumecontroller.utils.VolumeChangeListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * 音量控制 ViewModel
 * 管理UI状态和业务逻辑，处理用户交互并协调Repository层的数据操作
 */
class VolumeViewModel(
    private val volumeRepository: VolumeRepository
) : ViewModel() {
    
    // UI 状态
    private val _uiState = MutableStateFlow(VolumeUiState())
    val uiState: StateFlow<VolumeUiState> = _uiState.asStateFlow()
    
    // 音量变化监听器
    private val volumeChangeListener = object : VolumeChangeListener {
        override fun onMediaVolumeChanged(volume: Int) {
            updateMediaVolume(volume)
        }
        
        override fun onRingerVolumeChanged(volume: Int) {
            updateRingerVolume(volume)
        }
        
        override fun onNotificationVolumeChanged(volume: Int) {
            updateNotificationVolume(volume)
        }
    }
    
    init {
        // 注册音量变化监听器
        volumeRepository.registerVolumeChangeListener(volumeChangeListener)
        
        // 初始化当前音量状态
        refreshVolumeState()
    }
    
    /**
     * 刷新音量状态
     */
    private fun refreshVolumeState() {
        viewModelScope.launch {
            try {
                val currentState = _uiState.value
                _uiState.value = currentState.copy(
                    mediaVolume = volumeRepository.getMediaVolume(),
                    ringerVolume = volumeRepository.getRingerVolume(),
                    notificationVolume = volumeRepository.getNotificationVolume(),
                    isMuted = volumeRepository.isMuted(),
                    ringerModeDescription = volumeRepository.getCurrentRingerModeDescription(),
                    isLoading = false,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "获取音量状态失败: ${e.message}"
                )
            }
        }
    }
    
    /**
     * 更新媒体音量
     * @param volume 新的音量值 (0-100)
     */
    fun updateMediaVolume(volume: Int) {
        viewModelScope.launch {
            try {
                volumeRepository.setMediaVolume(volume)
                _uiState.value = _uiState.value.copy(
                    mediaVolume = volume,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "设置媒体音量失败: ${e.message}"
                )
            }
        }
    }
    
    /**
     * 更新铃声音量
     * @param volume 新的音量值 (0-100)
     */
    fun updateRingerVolume(volume: Int) {
        viewModelScope.launch {
            try {
                volumeRepository.setRingerVolume(volume)
                _uiState.value = _uiState.value.copy(
                    ringerVolume = volume,
                    isMuted = volume == 0,
                    ringerModeDescription = volumeRepository.getCurrentRingerModeDescription(),
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "设置铃声音量失败: ${e.message}"
                )
            }
        }
    }
    
    /**
     * 更新通知音量
     * @param volume 新的音量值 (0-100)
     */
    fun updateNotificationVolume(volume: Int) {
        viewModelScope.launch {
            try {
                volumeRepository.setNotificationVolume(volume)
                _uiState.value = _uiState.value.copy(
                    notificationVolume = volume,
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "设置通知音量失败: ${e.message}"
                )
            }
        }
    }
    
    /**
     * 切换静音状态
     */
    fun toggleMute() {
        viewModelScope.launch {
            try {
                val newMutedState = !_uiState.value.isMuted
                volumeRepository.setMuted(newMutedState)
                _uiState.value = _uiState.value.copy(
                    isMuted = newMutedState,
                    ringerModeDescription = volumeRepository.getCurrentRingerModeDescription(),
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "切换静音状态失败: ${e.message}"
                )
            }
        }
    }
    
    /**
     * 快速静音所有音量
     */
    fun quickMuteAll() {
        viewModelScope.launch {
            try {
                volumeRepository.setMediaVolume(0)
                volumeRepository.setRingerVolume(0)
                volumeRepository.setNotificationVolume(0)
                volumeRepository.setMuted(true)
                
                _uiState.value = _uiState.value.copy(
                    mediaVolume = 0,
                    ringerVolume = 0,
                    notificationVolume = 0,
                    isMuted = true,
                    ringerModeDescription = volumeRepository.getCurrentRingerModeDescription(),
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "快速静音失败: ${e.message}"
                )
            }
        }
    }
    
    /**
     * 恢复默认音量
     */
    fun restoreDefaultVolume() {
        viewModelScope.launch {
            try {
                volumeRepository.setMediaVolume(70)
                volumeRepository.setRingerVolume(70)
                volumeRepository.setNotificationVolume(70)
                volumeRepository.setMuted(false)
                
                _uiState.value = _uiState.value.copy(
                    mediaVolume = 70,
                    ringerVolume = 70,
                    notificationVolume = 70,
                    isMuted = false,
                    ringerModeDescription = volumeRepository.getCurrentRingerModeDescription(),
                    error = null
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    error = "恢复默认音量失败: ${e.message}"
                )
            }
        }
    }
    
    /**
     * 清除错误信息
     */
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    /**
     * 刷新音量状态（公开方法）
     */
    fun refresh() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        refreshVolumeState()
    }
    
    override fun onCleared() {
        super.onCleared()
        // 取消注册监听器
        volumeRepository.unregisterVolumeChangeListener(volumeChangeListener)
    }
}

/**
 * 音量 UI 状态数据类
 */
data class VolumeUiState(
    val mediaVolume: Int = 50,
    val ringerVolume: Int = 70,
    val notificationVolume: Int = 70,
    val isMuted: Boolean = false,
    val ringerModeDescription: String = "正常",
    val isLoading: Boolean = true,
    val error: String? = null
)

/**
 * ViewModel 工厂类
 */
class VolumeViewModelFactory(
    private val volumeRepository: VolumeRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(VolumeViewModel::class.java)) {
            return VolumeViewModel(volumeRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}