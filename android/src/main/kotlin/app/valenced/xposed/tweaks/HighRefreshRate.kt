package app.valenced.xposed.tweaks

import android.app.Activity
import android.app.Application
import android.os.Bundle
import app.valenced.xposed.tweak

/** Asks Android for the display's fastest refresh rate at the current resolution. */
val highRefreshRate by tweak {
    withAppContext { ctx ->
        val app = ctx as? Application ?: ctx.applicationContext as Application

        app.registerActivityLifecycleCallbacks(object : Application.ActivityLifecycleCallbacks {
            // Discord may change the window's settings after startup, so ask again a few times.
            override fun onActivityResumed(activity: Activity) {
                val decor = activity.window.decorView
                for (delay in longArrayOf(0, 1_000, 3_000, 8_000)) {
                    decor.postDelayed({ request(activity) }, delay)
                }
            }

            private fun request(activity: Activity) {
                if (activity.isDestroyed) return
                try {
                    @Suppress("DEPRECATION")
                    val display = activity.windowManager.defaultDisplay
                    val current = display.mode
                    val best = display.supportedModes
                        .filter {
                            it.physicalWidth == current.physicalWidth &&
                                it.physicalHeight == current.physicalHeight
                        }
                        .maxByOrNull { it.refreshRate } ?: return

                    val window = activity.window
                    // Android 15+: tell the system the UI wants the top frame rate, which
                    // stops it from dropping the app to 60 Hz while scrolling.
                    if (android.os.Build.VERSION.SDK_INT >= 35) {
                        window.decorView.requestedFrameRate = best.refreshRate
                    }
                    val params = window.attributes
                    if (params.preferredDisplayModeId == best.modeId &&
                        params.preferredRefreshRate == best.refreshRate
                    ) return

                    params.preferredDisplayModeId = best.modeId
                    params.preferredRefreshRate = best.refreshRate
                    window.attributes = params
                    log.i("Requested ${best.refreshRate} Hz")
                } catch (e: Throwable) {
                    log.e("Failed to request a high refresh rate", e)
                }
            }

            override fun onActivityCreated(activity: Activity, state: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, state: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }
}
