package com.volumecontroller.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.volumecontroller.R
import com.volumecontroller.repository.VolumeRepository
import com.volumecontroller.ui.theme.VolumeControllerTheme
import com.volumecontroller.utils.VolumeChangeListener
import kotlinx.coroutines.delay

/**
 * 音量控制浮窗 Activity
 * 
 * 以对话框样式显示音量控制界面
 * 支持实时音量调节和同步
 */
class VolumeControlActivity : ComponentActivity() {
    
    private lateinit var volumeRepository: VolumeRepository
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        volumeRepository = VolumeRepository(this)
        
        setContent {
            VolumeControllerTheme {
                VolumeControlDialog(
                    volumeRepository = volumeRepository,
                    onDismiss = { finish() }
                )
            }
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        volumeRepository.release()
    }
}

/**
 * 音量控制对话框界面
 */
@Composable
fun VolumeControlDialog(
    volumeRepository: VolumeRepository,
    onDismiss: () -> Unit
) {
    // 使用 remember 保持音量状态
    var currentVolume by remember { mutableStateOf(volumeRepository.getMediaVolume()) }
    var isUserDragging by remember { mutableStateOf(false) }
    
    // 监听系统音量变化
    DisposableEffect(Unit) {
        val listener = object : VolumeChangeListener {
            override fun onMediaVolumeChanged(volume: Int) {
                // 只在用户没有拖动时更新UI
                if (!isUserDragging) {
                    currentVolume = volume
                }
            }
            
            override fun onRingerVolumeChanged(volume: Int) {}
            override fun onNotificationVolumeChanged(volume: Int) {}
        }
        
        volumeRepository.registerVolumeChangeListener(listener)
        
        onDispose {
            volumeRepository.unregisterVolumeChangeListener(listener)
        }
    }
    
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        VolumeSliderCard(
            currentVolume = currentVolume,
            onVolumeChange = { newVolume ->
                currentVolume = newVolume
                volumeRepository.setMediaVolume(newVolume)
            },
            onDragStateChange = { isDragging ->
                isUserDragging = isDragging
            }
        )
    }
}

/**
 * 音量滑块卡片
 */
@Composable
fun VolumeSliderCard(
    currentVolume: Int,
    onVolumeChange: (Int) -> Unit,
    onDragStateChange: (Boolean) -> Unit
) {
    var isDragging by remember { mutableStateOf(false) }
    
    // 滑块按钮缩放动画
    val scale by animateFloatAsState(
        targetValue = if (isDragging) 1.2f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "thumb_scale"
    )
    
    Surface(
        modifier = Modifier
            .fillMaxWidth(0.85f)
            .wrapContentHeight(),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFAFAFA),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 标题
            Text(
                text = "音量控制",
                style = MaterialTheme.typography.titleMedium,
                color = Color(0xFF212121)
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // 滑块区域
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 左侧音量图标
                Icon(
                    painter = painterResource(id = getVolumeIcon(currentVolume)),
                    contentDescription = "音量图标",
                    tint = Color(0xFF616161),
                    modifier = Modifier.size(24.dp)
                )
                
                // 音量滑块
                Slider(
                    value = currentVolume.toFloat(),
                    onValueChange = { newValue ->
                        if (!isDragging) {
                            isDragging = true
                            onDragStateChange(true)
                        }
                        onVolumeChange(newValue.toInt())
                    },
                    onValueChangeFinished = {
                        isDragging = false
                        onDragStateChange(false)
                    },
                    valueRange = 0f..100f,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFF2196F3),
                        activeTrackColor = Color(0xFF2196F3),
                        inactiveTrackColor = Color(0xFFBDBDBD)
                    )
                )
                
                // 右侧音量图标
                Icon(
                    painter = painterResource(id = getVolumeIcon(100)),
                    contentDescription = "最大音量图标",
                    tint = Color(0xFF616161),
                    modifier = Modifier.size(24.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // 音量百分比
            Text(
                text = "$currentVolume%",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF2196F3)
            )
        }
    }
}

/**
 * 根据音量获取对应的图标
 */
private fun getVolumeIcon(volume: Int): Int {
    return when {
        volume == 0 -> R.drawable.ic_volume_mute
        volume < 50 -> R.drawable.ic_volume_down
        else -> R.drawable.ic_volume_up
    }
}
