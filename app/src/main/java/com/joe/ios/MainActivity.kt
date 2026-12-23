package com.joe.ios

import android.animation.ValueAnimator
import android.app.Activity
import android.content.Intent
import android.content.pm.ResolveInfo
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin

class MainActivity : Activity() {
    private val background = Color.rgb(7, 9, 15)
    private val muted = Color.rgb(166, 174, 190)
    private val silver = Color.rgb(218, 226, 239)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.rgb(7, 9, 15)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE

        val screen = FrameLayout(this).apply {
            setBackgroundColor(this@MainActivity.background)
        }
        screen.addView(WaterWaveView(), FrameLayout.LayoutParams(-1, -1))

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(5), dp(20), dp(10))
            clipChildren = false
            clipToPadding = false
        }

        val island = makeDynamicIsland()
        root.addView(island, LinearLayout.LayoutParams(dp(174), dp(42)).apply {
            gravity = Gravity.CENTER_HORIZONTAL
            bottomMargin = dp(38)
        })

        val time = TextView(this).apply {
            text = SimpleDateFormat("h:mm", Locale.getDefault()).format(Date())
            textSize = 43f
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
            setTextColor(Color.WHITE)
            includeFontPadding = false
        }
        root.addView(time)

        val date = TextView(this).apply {
            text = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date())
            textSize = 15f
            setTextColor(muted)
            setPadding(0, dp(7), 0, 0)
        }
        root.addView(date)

        val widgetRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(22), 0, dp(18))
        }

        val todayWidget = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(15), dp(10), dp(10), dp(10))
            background = glassCard()
        }
        todayWidget.addView(TextView(this).apply {
            text = SimpleDateFormat("EEEE", Locale.getDefault()).format(Date()).uppercase(Locale.getDefault())
            textSize = 11f
            setTextColor(muted)
            setTypeface(null, Typeface.BOLD)
        })
        todayWidget.addView(TextView(this).apply {
            text = SimpleDateFormat("d", Locale.getDefault()).format(Date())
            textSize = 30f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-light", Typeface.NORMAL)
        })
        widgetRow.addView(todayWidget, LinearLayout.LayoutParams(0, dp(94), 1f))

        val aiWidget = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(10), dp(10), dp(10), dp(10))
            background = glassCard()
        }
        aiWidget.addView(TextView(this).apply {
            text = "✦"
            textSize = 28f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        })
        aiWidget.addView(TextView(this).apply {
            text = "iOS AI"
            textSize = 13f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        })
        widgetRow.addView(aiWidget, LinearLayout.LayoutParams(0, dp(94), 1f).apply {
            leftMargin = dp(12)
        })
        root.addView(widgetRow)

        val appsTitle = TextView(this).apply {
            text = "APPS"
            textSize = 12f
            setTextColor(muted)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(3), 0, dp(8))
        }
        root.addView(appsTitle)

        val scroll = ScrollView(this).apply {
            isFillViewport = false
            clipToPadding = false
            setPadding(0, 0, 0, dp(4))
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        val grid = GridLayout(this).apply {
            columnCount = 4
            useDefaultMargins = false
            alignmentMode = GridLayout.ALIGN_BOUNDS
        }
        loadLaunchableApps().forEach { grid.addView(makeAppTile(it)) }
        scroll.addView(grid)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = TextView(this).apply {
            text = "iOS • MY ANDROID, MY EXPERIENCE"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(muted)
            setPadding(0, dp(9), 0, dp(5))
        }
        root.addView(footer)

        screen.addView(root, FrameLayout.LayoutParams(-1, -1))
        setContentView(screen)
    }

    private fun makeDynamicIsland(): View {
        val island = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(dp(10), 0, dp(12), 0)
            background = islandBackground(130)
            elevation = dp(12).toFloat()
            isClickable = true
            isFocusable = true
        }

        val orb = TextView(this).apply {
            text = "✦"
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(245, 246, 250), Color.rgb(118, 128, 151), Color.rgb(35, 39, 52))
            ).apply {
                shape = GradientDrawable.OVAL
                setStroke(dp(1), Color.rgb(225, 230, 240))
            }
        }
        island.addView(orb, LinearLayout.LayoutParams(dp(32), dp(32)))

        val status = TextView(this).apply {
            text = "iOS AI"
            textSize = 13f
            setTextColor(silver)
            gravity = Gravity.CENTER
            setPadding(dp(12), 0, 0, 0)
        }
        island.addView(status, LinearLayout.LayoutParams(0, -1, 1f))

        val wave = TextView(this).apply {
            text = "▂▅▇▅▂"
            textSize = 12f
            letterSpacing = 0.08f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        island.addView(wave, LinearLayout.LayoutParams(dp(48), -1))

        var expanded = false
        island.setOnClickListener {
            expanded = !expanded
            status.text = if (expanded) "Listening…" else "iOS AI"
            wave.text = if (expanded) "▃▆█▆▃" else "▂▅▇▅▂"
            island.animate().scaleX(if (expanded) 1.06f else 1f)
                .scaleY(if (expanded) 1.06f else 1f).setDuration(220).start()
        }

        ValueAnimator.ofInt(75, 185).apply {
            duration = 1900
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                island.background = islandBackground(it.animatedValue as Int)
                orb.alpha = 0.78f + (it.animatedValue as Int) / 900f
            }
            start()
        }
        return island
    }

    private fun islandBackground(alpha: Int) = GradientDrawable(
        GradientDrawable.Orientation.LEFT_RIGHT,
        intArrayOf(Color.rgb(2, 3, 7), Color.rgb(25, 28, 37), Color.rgb(2, 3, 7))
    ).apply {
        cornerRadius = dp(28).toFloat()
        setStroke(dp(1), Color.argb(alpha, 205, 215, 230))
    }

    private fun glassCard() = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(Color.rgb(25, 29, 40), Color.rgb(12, 15, 23), Color.rgb(29, 32, 42))
    ).apply {
        cornerRadius = dp(28).toFloat()
        setStroke(dp(1), Color.argb(145, 205, 215, 230))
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
            setPadding(dp(2), dp(6), dp(2), dp(6))
            isClickable = true
            isFocusable = true
            setOnClickListener {
                packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)?.let {
                    startActivity(it)
                }
            }
        }
        val icon = ImageView(this).apply {
            setImageDrawable(info.loadIcon(packageManager))
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = null
            setPadding(0, 0, 0, 0)
        }
        tile.addView(icon, LinearLayout.LayoutParams(dp(56), dp(56)))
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
            height = dp(91)
            columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
        }
        return tile
    }

    private inner class WaterWaveView : View(this) {
        private val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
        }
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var phase = 0f
        private val animator = ValueAnimator.ofFloat(0f, (Math.PI * 2).toFloat()).apply {
            duration = 11000
            repeatCount = ValueAnimator.INFINITE
            interpolator = android.view.animation.LinearInterpolator()
            addUpdateListener {
                phase = it.animatedValue as Float
                invalidate()
            }
        }

        init {
            setLayerType(View.LAYER_TYPE_SOFTWARE, null)
            animator.start()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            fillPaint.shader = android.graphics.LinearGradient(
                0f, 0f, w, h,
                intArrayOf(Color.rgb(7, 9, 15), Color.rgb(15, 17, 24), Color.rgb(7, 9, 15)),
                null, android.graphics.Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w, h, fillPaint)
            fillPaint.shader = null

            // Clear, silver water caustics: no blue tint or neon-blue glow.
            for (i in 0..3) {
                val baseY = h * (0.25f + i * 0.19f)
                val path = Path().apply {
                    moveTo(-w * 0.12f, baseY)
                    cubicTo(
                        w * 0.18f, baseY + sin(phase + i).toFloat() * h * 0.055f,
                        w * 0.43f, baseY - h * 0.085f + sin(phase * 0.72f + i).toFloat() * h * 0.045f,
                        w * 0.66f, baseY + h * 0.015f
                    )
                    cubicTo(
                        w * 0.86f, baseY + h * 0.095f,
                        w * 0.98f, baseY - h * 0.10f + sin(phase + i * 1.7f).toFloat() * h * 0.05f,
                        w * 1.12f, baseY - h * 0.015f
                    )
                }
                val alpha = 25 + i * 12
                wavePaint.color = Color.argb(alpha, 218, 226, 239)
                wavePaint.strokeWidth = dp(if (i == 0) 2 else 1).toFloat()
                wavePaint.setShadowLayer(dp(10 + i * 3).toFloat(), 0f, 0f, Color.argb(45, 230, 235, 245))
                canvas.drawPath(path, wavePaint)
            }
            wavePaint.clearShadowLayer()
        }

        override fun onDetachedFromWindow() {
            animator.cancel()
            super.onDetachedFromWindow()
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
