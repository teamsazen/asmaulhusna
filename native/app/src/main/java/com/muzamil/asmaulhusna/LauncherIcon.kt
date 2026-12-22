package com.muzamil.asmaulhusna

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.muzamil.asmaulhusna.ui.Accent

/**
 * The app icon the user picks in Settings. Each is a launcher activity-alias in the
 * manifest (icons exported from native/brand/ by native/tool/export_icons.py); exactly
 * one is enabled. Blue porcelain is the default and the Play Store icon. The app's
 * colours, the widget and the reminder follow the icon through [accent].
 */
enum class LauncherIcon(val alias: String, val label: String, val background: Int, val foreground: Int, val accent: Accent) {
    // Keep the enum names for analytics and every alias: removing one that is in use would
    // leave that phone without a launcher entry.
    Dark(".MainActivity", "Blue", R.mipmap.ic_launcher_background, R.mipmap.ic_launcher_foreground, Accent.Blue),
    Emerald(".IconEmerald", "Green", R.mipmap.ic_launcher_green_background, R.mipmap.ic_launcher_green_foreground, Accent.Green),
    Pink(".IconPink", "Pink", R.mipmap.ic_launcher_pink_background, R.mipmap.ic_launcher_pink_foreground, Accent.Pink),
    Purple(".IconPurple", "Purple", R.mipmap.ic_launcher_purple_background, R.mipmap.ic_launcher_purple_foreground, Accent.Purple),
    Light(".IconLight", "Light", R.mipmap.ic_launcher_light_background, R.mipmap.ic_launcher_light_foreground, Accent.Blue),
    Gold(".IconGold", "Gold", R.mipmap.ic_launcher_gold_background, R.mipmap.ic_launcher_gold_foreground, Accent.Gold);

    // The class name keeps the namespace even when a test build has another application id.
    private fun component(context: Context) = ComponentName(context.packageName, "com.muzamil.asmaulhusna$alias")

    companion object {
        /**
         * The icon picked in Settings, applied when the app goes to the background:
         * switching the launcher entry ends the app's task, so doing it right away would
         * close the app in front of the user.
         */
        var pending by mutableStateOf<LauncherIcon?>(null)

        /** The icon shown in Settings: the one picked, or the one in the launcher now. */
        fun chosen(context: Context): LauncherIcon = pending ?: current(context)

        fun applyPending(context: Context) {
            val icon = pending ?: return
            pending = null
            if (icon != current(context)) set(context, icon)
        }

        fun current(context: Context): LauncherIcon = runCatching {
            entries.firstOrNull { icon ->
                when (context.packageManager.getComponentEnabledSetting(icon.component(context))) {
                    PackageManager.COMPONENT_ENABLED_STATE_ENABLED -> true
                    PackageManager.COMPONENT_ENABLED_STATE_DEFAULT -> icon == Dark
                    else -> false
                }
            }
        }.getOrNull() ?: Dark

        /** Shows [icon] in the launcher and hides the others. */
        private fun set(context: Context, icon: LauncherIcon) {
            val pm = context.packageManager
            // Enable the new one first, so the app is never without a launcher entry.
            pm.setComponentEnabledSetting(icon.component(context), PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP)
            for (other in entries) if (other != icon) {
                pm.setComponentEnabledSetting(other.component(context), PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP)
            }
            Analytics.log("app_icon", "icon" to icon.name.lowercase())
        }
    }
}
