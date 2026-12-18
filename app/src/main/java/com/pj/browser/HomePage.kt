package com.pj.browser

import android.content.Context
import android.net.Uri
import android.text.TextUtils
import android.util.Base64

/** Builds the UC-cloned PJ Browser Speed Dial start page with editable shortcuts and news feed. */
object HomePage {
    private val palette = listOf("#0B74E5", "#26A69A", "#FF6A00", "#8E24AA", "#3949AB", "#00897B", "#D81B60")

    private val brand = mapOf(
        "google" to "#4285F4", "bing" to "#00809D", "youtube" to "#FF0000", "dailymotion" to "#0066DC",
        "facebook" to "#1877F2", "instagram" to "#E1306C", "x" to "#111111", "whatsapp" to "#25D366",
        "wikipedia" to "#636466", "reddit" to "#FF4500", "amazon" to "#FF9900", "flipkart" to "#2874F0"
    )

    private fun colorFor(host: String): String {
        val key = host.removePrefix("www.").removePrefix("m.").removePrefix("web.").substringBefore('.')
        return brand[key] ?: palette[(host.hashCode() and 0x7fffffff) % palette.size]
    }

    fun render(ctx: Context): String {
        val template = ctx.assets.open("home.html").bufferedReader().use { it.readText() }
        val sb = StringBuilder()
        for (s in ShortcutStore.list(ctx)) {
            val host = Uri.parse(s.url).host ?: s.url
            val name = TextUtils.htmlEncode(s.name.ifBlank { host })
            val href = TextUtils.htmlEncode(s.url)
            val icon = Favicons.file(ctx, host)
            val c = colorFor(host)
            val inner = when {
                icon != null -> {
                    val b64 = Base64.encodeToString(icon.readBytes(), Base64.NO_WRAP)
                    "<span class=\"tile-ic\" style=\"background-image:url(data:image/png;base64,$b64)\"></span>"
                }
                s.emoji.isNotEmpty() -> "<span class=\"tile-ic\" style=\"background:${c}22\">${s.emoji}</span>"
                else -> {
                    val letter = TextUtils.htmlEncode(host.removePrefix("www.").take(1).uppercase())
                    "<span class=\"tile-ic\" style=\"background:$c\"><i class=\"ltr\">$letter</i></span>"
                }
            }
            sb.append("    <a href=\"$href\">$inner<span class=\"tile-lbl\">$name</span></a>\n")
        }
        sb.append("    <a href=\"pj://addshortcut\"><span class=\"tile-ic tile-add\">\uFF0B</span><span class=\"tile-lbl\">Add</span></a>\n")

        val heroGrad = when {
            Prefs.nightMode || Prefs.homeTheme == "uc_dark" -> "linear-gradient(155deg,#111622 0%,#1a2336 60%,#0e4a8a 130%)"
            Prefs.homeTheme == "uc_sunset" -> "linear-gradient(155deg,#2a1647 0%,#7b2cbf 55%,#ff6a00 130%)"
            Prefs.homeTheme == "uc_emerald" -> "linear-gradient(155deg,#08362e 0%,#0f6b58 55%,#1eb980 130%)"
            else -> "linear-gradient(155deg,#093b8c 0%,#0b74e5 60%,#1e9be0 130%)"
        }
        val bodyClass = if (Prefs.nightMode) "night" else "day"
        val bgChip = if (Prefs.bgPlay) "chip on" else "chip"
        val skipChip = if (Prefs.autoSkip) "chip on" else "chip"
        val fastChip = if (Prefs.adFastForward) "chip on" else "chip"

        var html = template
            .replace("__BODY_CLASS__", bodyClass)
            .replace("__HERO_BG__", heroGrad)
            .replace("__BG_CHIP_CLS__", bgChip)
            .replace("__SKIP_CHIP_CLS__", skipChip)
            .replace("__FAST_CHIP_CLS__", fastChip)
            .replace(Regex("<!--TILES-->[\\s\\S]*?<!--/TILES-->"), Regex.escapeReplacement(sb.toString()))
        html = if (NewsFeed.enabled()) {
            html.replace("__NEWS_TITLE__", TextUtils.htmlEncode(NewsFeed.title()))
                .replace("__NEWS_AD__", org.json.JSONObject.quote(NewsFeed.adCode()).replace("</", "<\\/"))
        } else html.replace(Regex("<!--NEWS-->[\\s\\S]*?<!--/NEWS-->"), "")
        return html
    }
}
