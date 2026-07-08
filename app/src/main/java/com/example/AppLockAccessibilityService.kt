package com.example

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AppLockAccessibilityService : AccessibilityService() {
    private var lastPackage: String = ""

    override fun onServiceConnected() {
        super.onServiceConnected()
        val info = AccessibilityServiceInfo()
        info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
        serviceInfo = info
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        if (event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            val packageName = event.packageName?.toString() ?: return
            
            if (packageName != lastPackage && packageName != this.packageName) {
                lastPackage = packageName
                checkIfLocked(packageName)
            }
        }
    }
    
    private fun checkIfLocked(packageName: String) {
        CoroutineScope(Dispatchers.IO).launch {
            val app = application as CalculatorApplication
            val lockedApps = app.appLockManager.lockedApps.first()
            if (lockedApps.contains(packageName)) {
                val intent = Intent(this@AppLockAccessibilityService, OverlayActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                    putExtra("locked_package", packageName)
                }
                startActivity(intent)
            }
        }
    }

    override fun onInterrupt() {}
}
