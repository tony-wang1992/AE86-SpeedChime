package com.fujiwara.ae86speedchime

import android.content.Context
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.provider.Settings
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

class DynamicIslandOverlay(
    private val context: Context,
    private val onStopRequested: () -> Unit
) {
    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var rootView: LinearLayout? = null
    private var isExpanded = false
    private var lastState: SpeedUiState = SpeedUiState()

    private val colorInkBlack = Color.parseColor("#0D0D0F")
    private val colorPaperWhite = Color.parseColor("#F5F5F0")
    private val colorTruenoRed = Color.parseColor("#E61F2B")
    private val colorAmberGlow = Color.parseColor("#FFC214")
    private val colorDimGray = Color.parseColor("#8C8C94")
    private val colorGreen = Color.parseColor("#22C55E")

    private fun effectiveDensity(): Float {
        val dm = context.resources.displayMetrics
        if (!BuildConfig.IS_CAR_HEADUNIT) return dm.density
        val longSide = max(dm.widthPixels, dm.heightPixels).toFloat()
        val shortSide = min(dm.widthPixels, dm.heightPixels).toFloat()
        val autoDensity = min(longSide / 880f, shortSide / 460f).coerceIn(1.0f, 4.0f)
        return max(dm.density, autoDensity)
    }

    private fun dp(value: Int): Int = (value * effectiveDensity()).roundToInt()

    private fun spPx(value: Float): Float = value * effectiveDensity()

    fun update(state: SpeedUiState) {
        lastState = state
        val shouldShow = (state.isMonitoring || state.isDemoMode) &&
            state.islandEnabled &&
            Settings.canDrawOverlays(context)

        if (!shouldShow) {
            hide()
            return
        }

        if (rootView == null) {
            show()
        }
        render(state)
    }

    private fun show() {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setOnClickListener {
                isExpanded = !isExpanded
                render(lastState)
            }
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = dp(6)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        runCatching {
            windowManager.addView(container, params)
            rootView = container
        }
    }

    private fun render(state: SpeedUiState) {
        val container = rootView ?: return
        container.removeAllViews()

        val speedInt = state.displayedSpeedKmh.roundToInt()
        val thresholdInt = state.speedThresholdKmh.roundToInt()
        val borderColor = when {
            state.isOverspeed && state.chimePulse -> colorAmberGlow
            state.isOverspeed -> colorTruenoRed
            else -> Color.parseColor("#44FFFFFF")
        }

        val bg = GradientDrawable().apply {
            setColor(colorInkBlack)
            cornerRadius = dp(if (isExpanded) 22 else 20).toFloat()
            setStroke(dp(2), borderColor)
        }
        container.background = bg

        if (!isExpanded) {
            container.setPadding(dp(14), dp(6), dp(14), dp(6))
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            val leftBadge = TextView(context).apply {
                text = if (state.isOverspeed) "🔔 AE86" else "AE86"
                setTextColor(if (state.isOverspeed) colorTruenoRed else colorPaperWhite)
                setTextSize(TypedValue.COMPLEX_UNIT_PX, spPx(12f))
                setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
            }

            val spacer = View(context).apply {
                layoutParams = LinearLayout.LayoutParams(dp(24), dp(1))
            }

            val speedLabel = TextView(context).apply {
                text = "$speedInt km/h"
                setTextColor(if (state.isOverspeed) colorTruenoRed else colorAmberGlow)
                setTextSize(TypedValue.COMPLEX_UNIT_PX, spPx(13f))
                setTypeface(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
            }

            row.addView(leftBadge)
            row.addView(spacer)
            row.addView(speedLabel)
            container.addView(row)
        } else {
            container.setPadding(dp(16), dp(12), dp(16), dp(12))

            // Top row: Brand + Big speed
            val topRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(dp(276), LinearLayout.LayoutParams.WRAP_CONTENT)
            }

            val brandCol = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            brandCol.addView(TextView(context).apply {
                text = "藤原とうふ店（自家用）"
                setTextColor(colorPaperWhite)
                setTextSize(TypedValue.COMPLEX_UNIT_PX, spPx(12f))
                setTypeface(Typeface.SANS_SERIF, Typeface.BOLD)
            })
            brandCol.addView(TextView(context).apply {
                text = if (state.isOverspeed) "🔔 キンコン！超速预警！" else "AE86 后台 GPS 监测中"
                setTextColor(if (state.isOverspeed) colorTruenoRed else colorGreen)
                setTextSize(TypedValue.COMPLEX_UNIT_PX, spPx(10f))
                setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
            })

            val bigSpeed = TextView(context).apply {
                text = "$speedInt KM/H"
                setTextColor(if (state.isOverspeed) colorTruenoRed else colorPaperWhite)
                setTextSize(TypedValue.COMPLEX_UNIT_PX, spPx(24f))
                setTypeface(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
            }

            topRow.addView(brandCol)
            topRow.addView(bigSpeed)
            container.addView(topRow)

            // Segmented speed bar
            val barRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(dp(276), dp(10)).apply {
                    topMargin = dp(8)
                    bottomMargin = dp(8)
                }
            }
            val totalSegs = 14
            for (i in 0 until totalSegs) {
                val segSpeed = ((i + 1).toDouble() / totalSegs.toDouble()) * 200.0
                val isLit = state.displayedSpeedKmh >= segSpeed - 8.0 && state.displayedSpeedKmh > 0.5
                val isRed = segSpeed >= state.speedThresholdKmh
                val segColor = when {
                    !isLit -> if (isRed) Color.parseColor("#3DE61F2B") else Color.parseColor("#2AFFFFFF")
                    isRed -> if (state.isOverspeed) colorTruenoRed else colorAmberGlow
                    else -> colorPaperWhite
                }
                val segView = View(context).apply {
                    layoutParams = LinearLayout.LayoutParams(0, dp(if (isLit) 8 else 5), 1f).apply {
                        marginEnd = if (i < totalSegs - 1) dp(3) else 0
                        gravity = Gravity.CENTER_VERTICAL
                    }
                    background = GradientDrawable().apply {
                        setColor(segColor)
                        cornerRadius = dp(2).toFloat()
                    }
                }
                barRow.addView(segView)
            }
            container.addView(barRow)

            // Bottom row: Threshold + Stop / Collapse buttons
            val bottomRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                layoutParams = LinearLayout.LayoutParams(dp(276), LinearLayout.LayoutParams.WRAP_CONTENT)
            }
            bottomRow.addView(TextView(context).apply {
                text = "预警 $thresholdInt km/h"
                setTextColor(colorDimGray)
                setTextSize(TypedValue.COMPLEX_UNIT_PX, spPx(11f))
                setTypeface(Typeface.MONOSPACE, Typeface.BOLD)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })

            val stopBtn = TextView(context).apply {
                text = "停止监测"
                setTextColor(colorPaperWhite)
                setTextSize(TypedValue.COMPLEX_UNIT_PX, spPx(11f))
                setTypeface(Typeface.SANS_SERIF, Typeface.BOLD)
                setPadding(dp(10), dp(4), dp(10), dp(4))
                background = GradientDrawable().apply {
                    setColor(colorTruenoRed)
                    cornerRadius = dp(10).toFloat()
                }
                setOnClickListener {
                    isExpanded = false
                    onStopRequested()
                }
            }
            bottomRow.addView(stopBtn)
            container.addView(bottomRow)
        }
    }

    fun hide() {
        val view = rootView ?: return
        runCatching {
            windowManager.removeView(view)
        }
        rootView = null
        isExpanded = false
    }
}
