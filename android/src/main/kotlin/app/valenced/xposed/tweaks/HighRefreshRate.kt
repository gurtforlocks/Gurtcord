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
            // Reapplied on every resume, so it survives activity recreation.
            override fun onActivityResumed(activity: Activity) {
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
                    val params = window.attributes
                    if (params.preferredDisplayModeId == best.modeId) return

                    params.preferredDisplayModeId = best.modeId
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
