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
import android.view.ViewGroup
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
    private val background = Color.rgb(4, 10, 25)
    private val panel = Color.rgb(12, 27, 55)
    private val accent = Color.rgb(0, 190, 255)
    private val muted = Color.rgb(164, 190, 224)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.rgb(5, 12, 29)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE

        val screen = FrameLayout(this).apply { setBackgroundColor(this@MainActivity.background) }
        screen.addView(WaterWaveView(), FrameLayout.LayoutParams(-1, -1))

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(5), dp(20), dp(10))
            clipChildren = false
            clipToPadding = false
        }

        val island = makeDynamicIsland()
        root.addView(island, LinearLayout.LayoutParams(dp(150), dp(40)).apply {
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

        val title = TextView(this).apply {
            text = "Your space"
            textSize = 20f
            setTextColor(Color.WHITE)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(30), 0, dp(12))
        }
        root.addView(title)

        val quickCard = TextView(this).apply {
            text = "iOS\nA calmer, smarter home for Android."
            textSize = 16f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(19), dp(15), dp(19), dp(15))
            setBackground(glassCard())
            elevation = dp(8).toFloat()
        }
        root.addView(quickCard, LinearLayout.LayoutParams(-1, dp(96)))

        val appsTitle = TextView(this).apply {
            text = "APPS"
            textSize = 12f
            setTextColor(muted)
            setTypeface(null, Typeface.BOLD)
            setPadding(0, dp(24), 0, dp(10))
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
            setPadding(dp(12), 0, dp(12), 0)
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.rgb(3, 8, 19), Color.rgb(0, 18, 40), Color.rgb(3, 8, 19))
            ).apply {
                cornerRadius = dp(28).toFloat()
                setStroke(dp(1), Color.rgb(0, 145, 220))
            }
            elevation = dp(12).toFloat()
            isClickable = true
            isFocusable = true
        }

        val torch = TextView(this).apply {
            text = "🔦"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(13, 72, 112))
                setStroke(dp(1), Color.rgb(52, 205, 255))
            }
        }
        island.addView(torch, LinearLayout.LayoutParams(dp(30), dp(30)))

        val status = TextView(this).apply {
            text = "iOS"
            textSize = 13f
            setTextColor(Color.rgb(176, 231, 255))
            gravity = Gravity.CENTER
            setPadding(dp(12), 0, 0, 0)
        }
        island.addView(status, LinearLayout.LayoutParams(0, -1, 1f))

        val liveDot = View(this).apply {
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(0, 220, 255))
            }
        }
        island.addView(liveDot, LinearLayout.LayoutParams(dp(7), dp(7)).apply {
            leftMargin = dp(4)
        })

        var expanded = false
        island.setOnClickListener {
            expanded = !expanded
            status.text = if (expanded) "Dynamic Island" else "iOS"
            island.animate().scaleX(if (expanded) 1.08f else 1f)
                .scaleY(if (expanded) 1.08f else 1f).setDuration(220).start()
        }

        ValueAnimator.ofInt(90, 220).apply {
            duration = 1500
            repeatMode = ValueAnimator.REVERSE
            repeatCount = ValueAnimator.INFINITE
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener {
                val alpha = it.animatedValue as Int
                island.background = GradientDrawable(
                    GradientDrawable.Orientation.LEFT_RIGHT,
                    intArrayOf(Color.rgb(3, 8, 19), Color.rgb(0, 20, 45), Color.rgb(3, 8, 19))
                ).apply {
                    cornerRadius = dp(28).toFloat()
                    setStroke(dp(1), Color.argb(alpha, 0, 190, 255))
                }
                island.elevation = dp(8 + alpha / 30).toFloat()
            }
            start()
        }
        return island
    }

    private fun glassCard() = GradientDrawable(
        GradientDrawable.Orientation.TL_BR,
        intArrayOf(Color.rgb(13, 47, 88), Color.rgb(8, 23, 51), Color.rgb(8, 35, 69))
    ).apply {
        cornerRadius = dp(28).toFloat()
        setStroke(dp(1), Color.rgb(0, 177, 245))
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
        val icon = ImageView(this).apply {
            setImageDrawable(info.loadIcon(packageManager))
            scaleType = ImageView.ScaleType.FIT_CENTER
            background = GradientDrawable().apply {
                cornerRadius = dp(13).toFloat()
                setColor(Color.argb(24, 120, 205, 255))
                setStroke(dp(1), Color.argb(75, 95, 205, 255))
            }
            setPadding(dp(3), dp(3), dp(3), dp(3))
        }
        tile.addView(icon, LinearLayout.LayoutParams(dp(48), dp(48)))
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

    private inner class WaterWaveView : View(this) {
        private val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(2).toFloat()
        }
        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var phase = 0f
        private val animator = ValueAnimator.ofFloat(0f, (Math.PI * 2).toFloat()).apply {
            duration = 9000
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
                intArrayOf(Color.rgb(3, 10, 27), Color.rgb(4, 18, 43), Color.rgb(3, 9, 25)),
                null, android.graphics.Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w, h, fillPaint)
            fillPaint.shader = null

            for (i in 0..2) {
                val baseY = h * (0.28f + i * 0.23f)
                val path = Path().apply {
                    moveTo(-w * 0.1f, baseY)
                    cubicTo(
                        w * 0.20f, baseY + sin(phase + i).toFloat() * h * 0.07f,
                        w * 0.48f, baseY - h * 0.10f + sin(phase * 0.8f + i).toFloat() * h * 0.06f,
                        w * 0.68f, baseY + h * 0.015f
                    )
                    cubicTo(
                        w * 0.86f, baseY + h * 0.11f,
                        w * 0.95f, baseY - h * 0.13f + sin(phase + i * 2).toFloat() * h * 0.06f,
                        w * 1.12f, baseY - h * 0.02f
                    )
                }
                wavePaint.color = Color.argb(65 + i * 18, 0, 135 + i * 25, 255)
                wavePaint.strokeWidth = dp(2 + i).toFloat()
                wavePaint.setShadowLayer(dp(14 + i * 5).toFloat(), 0f, 0f, Color.rgb(0, 145, 255))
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
