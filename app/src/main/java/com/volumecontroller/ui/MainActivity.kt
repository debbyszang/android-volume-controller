package com.volumecontroller.ui

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.volumecontroller.repository.VolumeRepository
import com.volumecontroller.ui.components.VolumeSlider
import com.volumecontroller.ui.theme.VolumeControllerTheme
import com.volumecontroller.utils.VolumePreferences
import com.volumecontroller.viewmodel.VolumeViewModel
import com.volumecontroller.viewmodel.VolumeViewModelFactory

class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            VolumeControllerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    VolumeControllerApp()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VolumeControllerApp() {
    val context = LocalContext.current
    
    // 创建 ViewModel
    val volumeRepository = remember { VolumeRepository(context) }
    val viewModel: VolumeViewModel = viewModel(
        factory = VolumeViewModelFactory(volumeRepository)
    )
    
    val uiState by viewModel.uiState.collectAsState()
    
    // 音量配置管理
    val volumePreferences = remember { VolumePreferences.getInstance(context) }
    var defaultVolumePercentage by remember { 
        mutableStateOf(volumePreferences.getDefaultVolumePercentage()) 
    }
    
    // 设置对话框状态
    var showSettingsDialog by remember { mutableStateOf(false) }
    
    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        // 顶部应用栏
        SmallTopAppBar(
            title = {
                Text(
                    text = "音量控制器",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold
                    )
                )
            },
            actions = {
                IconButton(
                    onClick = { viewModel.refresh() }
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "刷新"
                    )
                }
                
                IconButton(
                    onClick = { showSettingsDialog = true }
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "设置"
                    )
                }
            },
            colors = TopAppBarDefaults.smallTopAppBarColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        )
        
        // 主要内容区域
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 快速操作按钮
                QuickActionButtons(
                    onQuickMute = { viewModel.quickMuteAll() },
                    onRestoreDefault = { viewModel.restoreDefaultVolume() },
                    isMuted = uiState.isMuted
                )
                
                // 音量控制滑块
                VolumeSlider(
                    title = "媒体音量",
                    icon = Icons.Default.PlayArrow,
                    volume = uiState.mediaVolume,
                    onVolumeChange = { viewModel.updateMediaVolume(it) },
                    description = "音乐、视频、游戏音效"
                )
                
                VolumeSlider(
                    title = "铃声音量",
                    icon = Icons.Default.Call,
                    volume = uiState.ringerVolume,
                    onVolumeChange = { viewModel.updateRingerVolume(it) },
                    description = "来电铃声 • ${uiState.ringerModeDescription}"
                )
                
                VolumeSlider(
                    title = "通知音量",
                    icon = Icons.Default.Notifications,
                    volume = uiState.notificationVolume,
                    onVolumeChange = { viewModel.updateNotificationVolume(it) },
                    description = "消息提醒、应用通知"
                )
                
                // 底部间距
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // 加载指示器
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(24.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "加载中...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }
            }
            
            // 错误提示
            uiState.error?.let { error ->
                LaunchedEffect(error) {
                    // 可以在这里显示 Snackbar 或其他错误提示
                }
            }
        }
    }
    
    // 设置对话框
    if (showSettingsDialog) {
        VolumeSettingsDialog(
            currentPercentage = defaultVolumePercentage,
            onDismiss = { showSettingsDialog = false },
            onSave = { percentage ->
                defaultVolumePercentage = percentage
                volumePreferences.saveDefaultVolumePercentage(percentage)
                showSettingsDialog = false
            }
        )
    }
}

@Composable
fun QuickActionButtons(
    onQuickMute: () -> Unit,
    onRestoreDefault: () -> Unit,
    isMuted: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedButton(
            onClick = onQuickMute,
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (isMuted) {
                    MaterialTheme.colorScheme.errorContainer
                } else {
                    MaterialTheme.colorScheme.surface
                }
            )
        ) {
            Icon(
                imageVector = if (isMuted) Icons.Default.Close else Icons.Default.Notifications,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isMuted) "已静音" else "快速静音")
        }
        
        FilledTonalButton(
            onClick = onRestoreDefault,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("恢复默认")
        }
    }
}

@Composable
fun VolumeSettingsDialog(
    currentPercentage: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit
) {
    var tempPercentage by remember { mutableStateOf(currentPercentage) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "默认恢复音量",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "设置点击磁贴恢复时的默认音量",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                
                // 音量百分比显示
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$tempPercentage%",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
                
                // 滑块控件
                Column {
                    Slider(
                        value = tempPercentage.toFloat(),
                        onValueChange = { tempPercentage = it.toInt() },
                        valueRange = 0f..100f,
                        steps = 19 // 5% 为一档
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "0%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "50%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "100%",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                
                Text(
                    text = "提示：静音后再次点击磁贴时，将恢复到此音量",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            FilledTonalButton(
                onClick = { onSave(tempPercentage) }
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
