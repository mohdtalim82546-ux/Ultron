package com.ultron.ai

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class UltronAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceInstance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // No background screen monitoring.
    }

    override fun onInterrupt() {
        // Service interrupted.
    }

    override fun onDestroy() {
        if (serviceInstance === this) {
            serviceInstance = null
        }
        super.onDestroy()
    }

    companion object {
        private var serviceInstance: UltronAccessibilityService? = null

        @JvmStatic
        fun performUserAction(action: String): Boolean {
            val service = serviceInstance ?: return false

            return when (action.lowercase()) {
                "back" -> service.performGlobalAction(GLOBAL_ACTION_BACK)
                "home" -> service.performGlobalAction(GLOBAL_ACTION_HOME)
                else -> false
            }
        }
    }
}
