package io.github.aedev.flow.ui.performance

import android.app.Activity
import android.os.Build
import android.util.Log
import android.view.Display

/**
 * Asks the panel to run up to its fastest supported rate without pinning it there.
 *
 * Android has no per-window refresh *range* API: `preferredRefreshRate` is only a hint about the
 * display mode the system picks. Setting the hint leaves the panel's own adaptive range intact, so
 * it can sit at 60 Hz when nothing moves and climb to the top rate while scrolling, navigating or
 * playing. Only rates the display lists for the current resolution are requested, and the choice is
 * logged so the panel's real maximum can be read back from logcat.
 */
object RefreshRateRange {
    private const val TAG = "RefreshRateRange"
    private const val ABOVE_60 = 60.5f

    private var loggedKey: String? = null

    fun apply(activity: Activity) {
        runCatching { applyOrThrow(activity) }
            .onFailure { Log.w(TAG, "refresh rate hint not applied: ${it.message}") }
    }

    private fun applyOrThrow(activity: Activity) {
        val display: Display =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                activity.display ?: return
            } else {
                @Suppress("DEPRECATION")
                activity.windowManager.defaultDisplay ?: return
            }
        val current = display.mode ?: return
        val sameResolution =
            display.supportedModes.filter {
                it.physicalWidth == current.physicalWidth && it.physicalHeight == current.physicalHeight
            }
        if (sameResolution.isEmpty()) return
        val maxRate = sameResolution.maxOf { it.refreshRate }
        val minRate = sameResolution.minOf { it.refreshRate }
        val key = "${current.modeId}@${current.refreshRate}->$maxRate/$minRate"
        if (key != loggedKey) {
            loggedKey = key
            Log.i(
                TAG,
                "panel range ${minRate}..${maxRate} Hz, current mode ${current.modeId} at ${current.refreshRate} Hz, " +
                    "requesting $maxRate Hz (sdk ${Build.VERSION.SDK_INT})",
            )
        }
        if (maxRate <= ABOVE_60) return
        val attributes = activity.window.attributes
        if (attributes.preferredRefreshRate != maxRate) {
            attributes.preferredRefreshRate = maxRate
            activity.window.attributes = attributes
        }
    }
}
