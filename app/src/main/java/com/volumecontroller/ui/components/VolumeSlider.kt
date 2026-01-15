package com.volumecontroller.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 音量滑块组件
 * 提供现代化的Material Design 3风格音量控制界面
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VolumeSlider(
    title: String,
    icon: ImageVector,
    volume: Int,
    onVolumeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showPercentage: Boolean = true,
    description: String? = null
) {
    val haptic = LocalHapticFeedback.current
    var isPressed by remember { mutableStateOf(false) }
    
    // 动画效果
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(durationMillis = 150),
        label = "scale_animation"
    )
    
    val iconScale by animateFloatAsState(
        targetValue = if (volume > 0) 1f else 0.8f,
        animationSpec = tween(durationMillis = 200),
        label = "icon_scale_animation"
    )
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .scale(scale),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isPressed) 2.dp else 4.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 标题和图标行
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        modifier = Modifier
                            .size(28.dp)
                            .scale(iconScale),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Medium
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        
                        if (description != null) {
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
                
                if (showPercentage) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(4.dp)
                    ) {
                        Text(
                            text = "$volume%",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
            
            // 音量滑块
            Slider(
                value = volume.toFloat(),
                onValueChange = { newValue ->
                    val intValue = newValue.toInt()
                    if (intValue != volume) {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onVolumeChange(intValue)
                    }
                },
                valueRange = 0f..100f,
                steps = 99,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary,
                    inactiveTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                )
            )
            
            // 音量级别指示器
            VolumeIndicator(
                volume = volume,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/**
 * 音量级别指示器
 */
@Composable
private fun VolumeIndicator(
    volume: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        repeat(10) { index ->
            val isActive = volume > index * 10
            val animatedHeight by animateFloatAsState(
                targetValue = if (isActive) 1f else 0.3f,
                animationSpec = tween(
                    durationMillis = 300,
                    delayMillis = index * 30
                ),
                label = "indicator_height_$index"
            )
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .scale(scaleY = animatedHeight, scaleX = 1f)
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(2.dp),
                    color = if (isActive) {
                        when {
                            volume < 30 -> MaterialTheme.colorScheme.error
                            volume < 70 -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.primary
                        }
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    }
                ) {}
            }
        }
    }
}

/**
 * 紧凑型音量滑块（用于通知栏）
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompactVolumeSlider(
    icon: ImageVector,
    volume: Int,
    onVolumeChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val haptic = LocalHapticFeedback.current
    
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.onSurface
        )
        
        Slider(
            value = volume.toFloat(),
            onValueChange = { newValue ->
                val intValue = newValue.toInt()
                if (intValue != volume) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onVolumeChange(intValue)
                }
            },
            valueRange = 0f..100f,
            steps = 99,
            enabled = enabled,
            modifier = Modifier.weight(1f),
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
            )
        )
        
        Text(
            text = "$volume",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.widthIn(min = 24.dp)
        )
    }
}
