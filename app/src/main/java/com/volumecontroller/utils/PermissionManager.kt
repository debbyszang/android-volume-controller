package com.volumecontroller.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat

/**
 * 权限管理工具类
 * 处理应用所需的各种权限检查和请求
 */
object PermissionManager {
    
    /**
     * 检查是否有音频修改权限
     */
    fun hasAudioPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.MODIFY_AUDIO_SETTINGS
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * 检查是否有前台服务权限
     */
    fun hasForegroundServicePermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.FOREGROUND_SERVICE
        ) == PackageManager.PERMISSION_GRANTED
    }
    
    /**
     * 获取所有必需权限列表
     */
    fun getRequiredPermissions(): Array<String> {
        return arrayOf(
            Manifest.permission.MODIFY_AUDIO_SETTINGS,
            Manifest.permission.FOREGROUND_SERVICE
        )
    }
    
    /**
     * 检查所有必需权限是否已授予
     */
    fun hasAllRequiredPermissions(context: Context): Boolean {
        return hasAudioPermission(context) && hasForegroundServicePermission(context)
    }
    
    /**
     * 获取缺失的权限列表
     */
    fun getMissingPermissions(context: Context): List<String> {
        val missingPermissions = mutableListOf<String>()
        
        if (!hasAudioPermission(context)) {
            missingPermissions.add(Manifest.permission.MODIFY_AUDIO_SETTINGS)
        }
        
        if (!hasForegroundServicePermission(context)) {
            missingPermissions.add(Manifest.permission.FOREGROUND_SERVICE)
        }
        
        return missingPermissions
    }
    
    /**
     * 获取权限的用户友好描述
     */
    fun getPermissionDescription(permission: String): String {
        return when (permission) {
            Manifest.permission.MODIFY_AUDIO_SETTINGS -> "音频设置权限 - 用于调节系统音量"
            Manifest.permission.FOREGROUND_SERVICE -> "前台服务权限 - 用于后台运行音量控制服务"
            else -> "未知权限"
        }
    }
}
