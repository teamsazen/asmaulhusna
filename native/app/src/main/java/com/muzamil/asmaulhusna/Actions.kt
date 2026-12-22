package com.muzamil.asmaulhusna

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.core.content.FileProvider
import com.muzamil.asmaulhusna.data.DivineName
import com.muzamil.asmaulhusna.data.slug
import com.muzamil.asmaulhusna.ui.Palette
import java.io.File

/** Share, rate, other apps and website pages: plain intents, no extra libraries. */
object Actions {
    private const val PACKAGE = "com.muzamil.asmaulhusna"
    private const val SITE = "https://99.teamsazen.com"
    private const val SAZEN = "https://teamsazen.com"

    fun share(context: Context) {
        Analytics.log("share_app")
        val text = "Asma'ul Husna: 99 Names\nhttps://play.google.com/store/apps/details?id=$PACKAGE"
        start(context, Intent.createChooser(Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text), null))
    }

    /**
     * Shares a Name as a picture (NameImage) with a short caption and its page on the
     * website. The picture is written to the cache and handed out through FileProvider.
     */
    fun shareName(context: Context, name: DivineName, palette: Palette) {
        Analytics.log("share_name", "number" to name.number)
        val uri = runCatching {
            val dir = File(context.cacheDir, "share").apply { mkdirs() }
            dir.listFiles()?.forEach { it.delete() }
            val file = File(dir, "99-names-${name.number}-${name.slug}.png")
            file.outputStream().use { NameImage.draw(context, name, palette).compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it) }
            FileProvider.getUriForFile(context, "${context.packageName}.files", file)
        }.getOrNull()
        val text = "${name.transliteration} (${name.arabic}): ${name.english}\n$SITE/names/${name.slug}"
        val send = Intent(Intent.ACTION_SEND).putExtra(Intent.EXTRA_TEXT, text)
        if (uri != null) {
            send.setType("image/png").putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            send.clipData = ClipData.newRawUri(name.transliteration, uri)
        } else {
            send.setType("text/plain")
        }
        start(context, Intent.createChooser(send, null).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
    }

    fun rate(context: Context) {
        Analytics.log("rate_app")
        openStore(context, PACKAGE, log = false)
    }

    fun openStore(context: Context, packageName: String, log: Boolean = true) {
        if (log) Analytics.log("open_other_app", "package" to packageName)
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
                    .setPackage("com.android.vending").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        } catch (_: ActivityNotFoundException) {
            start(context, Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")))
        }
    }

    /** Opens a page of the app's website in a Chrome Custom Tab in the app's ink colour. */
    fun openPage(context: Context, path: String) = openUrl(context, "$SITE$path")

    /** Opens Sazen's website (all our apps and games); [source] says which button was tapped. */
    fun openSazen(context: Context, source: String) {
        Analytics.log("open_sazen_website", "source" to source)
        openUrl(context, SAZEN)
    }

    private fun openUrl(context: Context, url: String) {
        val tab = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            putExtras(Bundle().apply { putBinder("android.support.customtabs.extra.SESSION", null) })
            putExtra("android.support.customtabs.extra.TOOLBAR_COLOR", 0xFF101820.toInt())
            putExtra("androidx.browser.customtabs.extra.SHARE_STATE", 2)
        }
        start(context, tab)
    }

    fun copy(context: Context, label: String, text: String) {
        val clip = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clip.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    private fun start(context: Context, intent: Intent) {
        try {
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            Toast.show("Could not open this action. Please try again.")
        }
    }
}
