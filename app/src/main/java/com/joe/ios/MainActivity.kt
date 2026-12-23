package com.joe.ios

import android.app.Activity
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {
    private val background = Color.rgb(7, 12, 25)
    private val panel = Color.rgb(18, 27, 47)
    private val accent = Color.rgb(91, 170, 255)
    private val muted = Color.rgb(155, 171, 198)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = background
        window.navigationBarColor = background

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(12), dp(20), dp(12))
            setBackgroundColor(this@MainActivity.background)
        }

        val island = TextView(this).apply {
            text = "●"
            textSize = 15f
            setTextColor(accent)
            gravity = Gravity.CENTER
            setBackground(rounded(Color.BLACK, 28))
            layoutParams = LinearLayout.LayoutParams(dp(116), dp(34)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                bottomMargin = dp(24)
            }
        }
        root.addView(island)

        val time = TextView(this).apply {
            text = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
            textSize = 42f
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            setTextColor(Color.WHITE)
        }
        root.addView(time)

        val date = TextView(this).apply {
            text = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
            textSize = 14f
            setTextColor(muted)
        }
        root.addView(date)

        val title = TextView(this).apply {
            text = "Your space"
            textSize = 20f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(28), 0, dp(12))
        }
        root.addView(title)

        val quickCard = TextView(this).apply {
            text = "iOS\nA calmer, smarter home for Android."
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(dp(18), dp(16), dp(18), dp(16))
            setBackground(rounded(panel, 22))
        }
        root.addView(quickCard, LinearLayout.LayoutParams(-1, dp(94)))

        val appsTitle = TextView(this).apply {
            text = "APPS"
            textSize = 12f
            setTextColor(muted)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(24), 0, dp(10))
        }
        root.addView(appsTitle)

        val scroll = ScrollView(this)
        val grid = GridLayout(this).apply { columnCount = 4 }
        loadLaunchableApps().forEach { grid.addView(makeAppTile(it)) }
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = TextView(this).apply {
            text = "iOS • MY ANDROID, MY EXPERIENCE"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(muted)
            setPadding(0, dp(10), 0, dp(4))
        }
        root.addView(footer)
        setContentView(root)
    }

    private fun loadLaunchableApps(): List<ResolveInfo> {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        return packageManager.queryIntentActivities(intent, 0)
            .filter { it.activityInfo.packageName != packageName }
            .sortedBy { it.loadLabel(packageManager).toString().lowercase(Locale.getDefault()) }
    }

    private fun makeAppTile(info: ResolveInfo): View {
        val tile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(3), dp(8), dp(3), dp(8))
            isClickable = true
            isFocusable = true
            setOnClickListener {
                packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)?.let {
                    startActivity(it)
                }
            }
        }
        val icon = android.widget.ImageView(this).apply {
            setImageDrawable(info.loadIcon(packageManager))
            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
        }
        tile.addView(icon, LinearLayout.LayoutParams(dp(46), dp(46)))
        val label = TextView(this).apply {
            text = info.loadLabel(packageManager)
            textSize = 10f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            maxLines = 1
            ellipsize = android.text.TextUtils.TruncateAt.END
            setPadding(0, dp(5), 0, 0)
        }
        tile.addView(label, LinearLayout.LayoutParams(-1, dp(24)))
        tile.layoutParams = GridLayout.LayoutParams().apply {
            width = 0
            height = dp(82)
            columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
        }
        return tile
    }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}
