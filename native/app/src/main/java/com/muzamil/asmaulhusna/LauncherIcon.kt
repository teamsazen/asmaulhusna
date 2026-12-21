package com.muzamil.asmaulhusna

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager

/**
 * The app icon the user picks in Settings. Each is a launcher activity-alias in the
 * manifest (icons exported from native/brand/ by native/tool/export_icons.py); exactly
 * one is enabled. Porcelain is the default and the Play Store icon.
 */
enum class LauncherIcon(val alias: String, val label: String) {
    // Keep the original enum name for analytics and the original alias for existing shortcuts.
    Dark(".MainActivity", "Default"),
    Light(".IconLight", "Light"),
    Emerald(".IconEmerald", "Emerald"),
    Gold(".IconGold", "Gold");

    private fun component(context: Context) = ComponentName(context.packageName, context.packageName + alias)

    companion object {
        /**
         * The icon picked in Settings, applied when the app goes to the background:
         * switching the launcher entry ends the app's task, so doing it right away would
         * close the app in front of the user.
         */
        var pending: LauncherIcon? = null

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
