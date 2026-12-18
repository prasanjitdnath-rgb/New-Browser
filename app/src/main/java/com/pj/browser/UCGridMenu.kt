package com.pj.browser

import android.app.Activity
import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomsheet.BottomSheetDialog

data class UCMenuItem(
    val id: String,
    val title: String,
    val icon: Int,
    val active: Boolean = false,
    val badge: String? = null
)

interface UCMenuHost {
    val activity: Activity
    fun onMenuAction(id: String)
}

/** UC Browser-style bottom sheet 4-column Grid Menu. */
object UCGridMenu {

    fun show(
        host: UCMenuHost,
        tab: Tab,
        isBookmarked: Boolean,
        activeDownloads: Int
    ) {
        val act = host.activity
        val dialog = BottomSheetDialog(act)
        val view = LayoutInflater.from(act).inflate(R.layout.sheet_uc_menu, null)

        val tvSite = view.findViewById<TextView>(R.id.ucMenuSite)
        val tvStats = view.findViewById<TextView>(R.id.ucMenuStats)
        val btnBk = view.findViewById<ImageButton>(R.id.ucBtnBookmark)
        val btnShare = view.findViewById<ImageButton>(R.id.ucBtnShare)
        val btnSettings = view.findViewById<ImageButton>(R.id.ucBtnSettings)
        val grid = view.findViewById<RecyclerView>(R.id.ucMenuGrid)

        val isWeb = tab.url.startsWith("http")
        tvSite.text = if (isWeb) tab.title.ifBlank { tab.url } else "PJ Browser"
        val statusParts = listOf(
            "Ad Skip: " + if (Prefs.autoSkip) "ON" else "OFF",
            "16x Mute: " + if (Prefs.adFastForward) "ON" else "OFF",
            "Bg Play: " + if (Prefs.bgPlay) "ON" else "OFF"
        )
        val blockedCount = AdBlocker.blocked.get()
        tvStats.text = statusParts.joinToString(" • ") + if (blockedCount > 0) " • $blockedCount blocked" else ""

        btnBk.setImageResource(if (isBookmarked) R.drawable.ic_star else R.drawable.ic_star_border)
        btnBk.alpha = if (isWeb) 1f else 0.35f
        if (isBookmarked) btnBk.imageTintList = ColorStateList.valueOf(ContextCompat.getColor(act, R.color.uc_blue))
        btnBk.setOnClickListener {
            if (isWeb) { dialog.dismiss(); host.onMenuAction("bookmark") }
        }
        btnShare.alpha = if (isWeb) 1f else 0.35f
        btnShare.setOnClickListener {
            if (isWeb) { dialog.dismiss(); host.onMenuAction("share") }
        }
        btnSettings.setOnClickListener { dialog.dismiss(); host.onMenuAction("settings") }

        val adBadge = when (AdBlocker.mode) { "strong" -> "S"; "light" -> "L"; else -> null }
        val dlBadge = if (activeDownloads > 0) activeDownloads.toString() else null

        val items = listOf(
            UCMenuItem("bookmarks", "Bookmarks", R.drawable.ic_star),
            UCMenuItem("history", "History", R.drawable.ic_history),
            UCMenuItem("downloads", "Downloads", R.drawable.ic_download, badge = dlBadge),
            UCMenuItem("night", "Night Mode", R.drawable.ic_dark_mode, active = Prefs.nightMode),
            UCMenuItem("bg_play", "Bg Play", R.drawable.ic_headset, active = Prefs.bgPlay),
            UCMenuItem("ad_fast", "16x Ad Fast", R.drawable.ic_fast_ad, active = Prefs.adFastForward),
            UCMenuItem("auto_skip", "Ad Skip", R.drawable.ic_skip_next, active = Prefs.autoSkip),
            UCMenuItem("adblock", "Ad Blocker", R.drawable.ic_shield, active = AdBlocker.enabled, badge = adBadge),
            UCMenuItem("pj_player", "PJ Player", R.drawable.ic_play),
            UCMenuItem("mini_player", "Mini Video", R.drawable.ic_pip),
            UCMenuItem("video_speed", "Video Speed", R.drawable.ic_speed),
            UCMenuItem("reader", "Reader", R.drawable.ic_reader),
            UCMenuItem("find", "Find Page", R.drawable.ic_find_page),
            UCMenuItem("desktop", "Desktop", R.drawable.ic_desktop, active = tab.desktop),
            UCMenuItem("themes", "Themes", R.drawable.ic_palette),
            UCMenuItem("fullscreen", "Fullscreen", R.drawable.ic_fullscreen, active = Prefs.fullscreen)
        )

        val blue = ContextCompat.getColor(act, R.color.uc_blue)
        grid.layoutManager = GridLayoutManager(act, 4)
        grid.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            override fun getItemCount() = items.size
            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder =
                object : RecyclerView.ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_uc_grid, parent, false)) {}

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = items[position]
                val v = holder.itemView
                val iconBg = v.findViewById<View>(R.id.ucGridIconBg)
                val icon = v.findViewById<ImageView>(R.id.ucGridIcon)
                val badge = v.findViewById<TextView>(R.id.ucGridBadge)
                val label = v.findViewById<TextView>(R.id.ucGridLabel)

                icon.setImageResource(item.icon)
                label.text = item.title
                if (item.active) {
                    iconBg.backgroundTintList = ColorStateList.valueOf(blue)
                    icon.imageTintList = ColorStateList.valueOf(Color.WHITE)
                    label.setTextColor(blue)
                } else {
                    iconBg.backgroundTintList = null
                    icon.imageTintList = null
                }
                if (item.badge != null) {
                    badge.text = item.badge
                    badge.visibility = View.VISIBLE
                } else {
                    badge.visibility = View.GONE
                }
                v.setOnClickListener {
                    dialog.dismiss()
                    host.onMenuAction(item.id)
                }
            }
        }

        view.findViewById<View>(R.id.ucBtnNewTab).setOnClickListener { dialog.dismiss(); host.onMenuAction("new_tab") }
        view.findViewById<View>(R.id.ucBtnIncognitoTab).setOnClickListener { dialog.dismiss(); host.onMenuAction("new_private") }
        view.findViewById<View>(R.id.ucBtnClearData).setOnClickListener { dialog.dismiss(); host.onMenuAction("clear_data") }

        dialog.setContentView(view)
        dialog.show()
    }
}
