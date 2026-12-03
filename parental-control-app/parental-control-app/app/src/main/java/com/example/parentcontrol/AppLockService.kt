package com.example.parentcontrol

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent

class AppLockService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == packageName || pkg == "com.android.systemui") return

        val locked = PrefHelper.getLocked(this)
        if (!locked.contains(pkg)) return
        if (PrefHelper.isUnlockedUntil(this, pkg)) return
        if (!PrefHelper.hasPin(this)) return

        // اگر صفحه قفل همین حالا باز است، دوباره باز نکن
        if (LastBlock.lastPkg == pkg && System.currentTimeMillis() - LastBlock.lastTime < 2000) return
        LastBlock.lastPkg = pkg
        LastBlock.lastTime = System.currentTimeMillis()

        val i = Intent(this, LockActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("pkg", pkg)
        }
        startActivity(i)
    }

    override fun onInterrupt() {}

    object LastBlock {
        var lastPkg: String? = null
        var lastTime: Long = 0
    }
}
