package com.muzamil.asmaulhusna

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.muzamil.asmaulhusna.data.Settings
import com.muzamil.asmaulhusna.data.nameOfTheDay
import com.muzamil.asmaulhusna.ui.Palette
import java.util.Calendar

/**
 * The two things that happen every day without the app open: the "Name of the day"
 * reminder at the time chosen in Settings, and the widget turning to the new Name at
 * midnight. Both use inexact AlarmManager alarms (no exact-alarm permission, no
 * WorkManager), set again after each one fires, after a reboot, an app update or a
 * change of clock or time zone.
 */
object Daily {
    private const val REMIND = "com.muzamil.asmaulhusna.REMIND"
    private const val MIDNIGHT = "com.muzamil.asmaulhusna.MIDNIGHT"
    private const val CHANNEL = "name_of_the_day"
    private const val NOTIFICATION_ID = 1
    const val EXTRA_NUMBER = "number"
    const val EXTRA_SOURCE = "source"

    /** Sets (or cancels) the next reminder and the next midnight widget refresh. */
    fun schedule(context: Context) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val remind = pending(context, REMIND)
        if (Settings.reminder) {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, next(Settings.reminderMinutes), remind)
        } else {
            alarms.cancel(remind)
        }
        if (NameWidget.ids(context).isNotEmpty()) {
            alarms.set(AlarmManager.RTC, next(0) + 5_000, pending(context, MIDNIGHT))
        } else {
            alarms.cancel(pending(context, MIDNIGHT))
        }
    }

    /** The next time today or tomorrow that is [minutes] after midnight, local time. */
    internal fun next(minutes: Int, now: Calendar = Calendar.getInstance()): Long {
        val at = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, minutes / 60)
            set(Calendar.MINUTE, minutes % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (!at.after(now)) at.add(Calendar.DAY_OF_YEAR, 1)
        return at.timeInMillis
    }

    private fun pending(context: Context, action: String) = PendingIntent.getBroadcast(
        context, action.hashCode(),
        Intent(context, DailyReceiver::class.java).setAction(action),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    /** Opens the app on Name [number]; used by the notification and the widget. */
    fun openName(context: Context, number: Int, source: String): PendingIntent = PendingIntent.getActivity(
        context, number * 10 + source.length,
        Intent(context, AppActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            .putExtra(EXTRA_NUMBER, number)
            .putExtra(EXTRA_SOURCE, source),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    fun canNotify(context: Context): Boolean = runCatching {
        NotificationManagerCompat.from(context).areNotificationsEnabled() &&
            (Build.VERSION.SDK_INT < 33 ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED)
    }.getOrDefault(true)

    @SuppressLint("MissingPermission") // canNotify checks it
    internal fun notify(context: Context) {
        if (!canNotify(context)) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(
            NotificationChannel(CHANNEL, "Name of the day", NotificationManager.IMPORTANCE_DEFAULT).apply {
                description = "One of the 99 Names each day, at the time you choose in Settings."
            },
        )
        val n = nameOfTheDay()
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(Palette.of(LauncherIcon.chosen(context).accent, dark = false).accent.toArgb())
            .setContentTitle("${n.transliteration} · ${n.arabic}")
            .setContentText("${n.english} · ${n.urdu}")
            .setSubText("Name of the day · ${n.number}")
            .setContentIntent(openName(context, n.number, "notification"))
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification) }
    }

    /** A Name the app was asked to open (from the notification or the widget), for AppRoot. */
    var pendingOpen by mutableStateOf<Pair<Int, String>?>(null)

    fun take(intent: Intent?) {
        val number = intent?.getIntExtra(EXTRA_NUMBER, 0) ?: 0
        if (number in 1..99) {
            pendingOpen = number to (intent?.getStringExtra(EXTRA_SOURCE) ?: "link")
            intent?.removeExtra(EXTRA_NUMBER)
        }
    }
}

/** Fires the reminder, refreshes the widget at midnight, and sets the next alarms. */
class DailyReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Settings.load(context)
        when (intent.action) {
            "com.muzamil.asmaulhusna.REMIND" -> Daily.notify(context)
            else -> NameWidget.updateAll(context)
        }
        Daily.schedule(context)
    }
}
