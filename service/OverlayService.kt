package com.asimofficial.gameutility.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.asimofficial.gameutility.R
import kotlin.math.roundToInt

class OverlayService : Service() {

    companion object {

        private const val CHANNEL_ID =
            "asim_overlay_service"

        private const val NOTIFICATION_ID =
            5001
    }

    private lateinit var windowManager:
        WindowManager

    private var overlayView:
        View? = null

    private var windowParams:
        WindowManager.LayoutParams? = null

    private var locked = false

    private var initialX = 0
    private var initialY = 0

    private var initialTouchX = 0f
    private var initialTouchY = 0f

    private var downTime = 0L

    override fun onCreate() {
        super.onCreate()

        createNotificationChannel()

        startForeground(
            NOTIFICATION_ID,
            createNotification()
        )

        if (!Settings.canDrawOverlays(this)) {

            stopSelf()

            return
        }

        createOverlay()
    }

    private fun createOverlay() {

        windowManager =
            getSystemService(
                WINDOW_SERVICE
            ) as WindowManager

        val view =
            LayoutInflater
                .from(this)
                .inflate(
                    R.layout.overlay_view,
                    null
                )

        overlayView = view

        val macroButton =
            view.findViewById<View>(
                R.id.macroButton
            )

        val lockButton =
            view.findViewById<ImageButton>(
                R.id.lockButton
            )

        val lockLabel =
            view.findViewById<TextView>(
                R.id.lockLabel
            )

        windowParams =
            WindowManager.LayoutParams(
                dp(82),
                dp(82),
                WindowManager.LayoutParams
                    .TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams
                    .FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams
                    .FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {

                gravity =
                    Gravity.TOP or Gravity.START

                x = dp(24)
                y = dp(260)
            }

        lockButton.setOnClickListener {

            locked = !locked

            if (locked) {

                lockButton.setImageResource(
                    R.drawable.ic_lock
                )

                lockLabel.text =
                    "LOCKED"

                lockLabel.visibility =
                    View.VISIBLE

            } else {

                lockButton.setImageResource(
                    R.drawable.ic_unlock
                )

                lockLabel.text =
                    "MOVE"

                lockLabel.visibility =
                    View.GONE
            }
        }

        macroButton.setOnTouchListener { _, event ->

            if (locked) {
                return@setOnTouchListener true
            }

            when (event.actionMasked) {

                MotionEvent.ACTION_DOWN -> {

                    downTime =
                        System.currentTimeMillis()

                    initialX =
                        windowParams!!.x

                    initialY =
                        windowParams!!.y

                    initialTouchX =
                        event.rawX

                    initialTouchY =
                        event.rawY

                    true
                }

                MotionEvent.ACTION_MOVE -> {

                    val deltaX =
                        (
                            event.rawX -
                                initialTouchX
                            ).roundToInt()

                    val deltaY =
                        (
                            event.rawY -
                                initialTouchY
                            ).roundToInt()

                    windowParams!!.x =
                        initialX + deltaX

                    windowParams!!.y =
                        initialY + deltaY

                    constrainPosition()

                    try {

                        windowManager
                            .updateViewLayout(
                                view,
                                windowParams
                            )

                    } catch (
                        exception: Exception
                    ) {
                        stopSelf()
                    }

                    true
                }

                MotionEvent.ACTION_UP -> {

                    val duration =
                        System.currentTimeMillis() -
                            downTime

                    /*
                     * The macro button deliberately does not
                     * perform automated game actions.
                     * It is a movable HUD control.
                     */

                    duration >= 0L

                    true
                }

                MotionEvent.ACTION_CANCEL -> true

                else -> false
            }
        }

        try {

            windowManager.addView(
                view,
                windowParams
            )

        } catch (
            exception: Exception
        ) {

            Toast.makeText(
                this,
                "Unable to create overlay",
                Toast.LENGTH_LONG
            ).show()

            stopSelf()
        }
    }

    private fun constrainPosition() {

        val displayMetrics =
            resources.displayMetrics

        val screenWidth =
            displayMetrics.widthPixels

        val screenHeight =
            displayMetrics.heightPixels

        val overlayWidth =
            windowParams!!.width

        val overlayHeight =
            windowParams!!.height

        windowParams!!.x =
            windowParams!!.x.coerceIn(
                0,
                (screenWidth - overlayWidth)
                    .coerceAtLeast(0)
            )

        windowParams!!.y =
            windowParams!!.y.coerceIn(
                0,
                (screenHeight - overlayHeight)
                    .coerceAtLeast(0)
            )
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        return START_STICKY
    }

    override fun onDestroy() {

        overlayView?.let { view ->

            try {
                windowManager.removeView(view)
            } catch (_: Exception) {
            }
        }

        overlayView = null

        super.onDestroy()
    }

    override fun onBind(
        intent: Intent?
    ): IBinder? {
        return null
    }

    private fun dp(
        value: Int
    ): Int {

        return (
            value *
                resources.displayMetrics.density
            ).roundToInt()
    }

    private fun createNotificationChannel() {

        if (
            Build.VERSION.SDK_INT >=
            Build.VERSION_CODES.O
        ) {

            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    "ASIM OFFICIAL Overlay",
                    NotificationManager
                        .IMPORTANCE_LOW
                ).apply {

                    description =
                        "Game utility overlay service"

                    setShowBadge(false)
                }

            val manager =
                getSystemService(
                    NotificationManager::class.java
                )

            manager.createNotificationChannel(
                channel
            )
        }
    }

    private fun createNotification():
        Notification {

        return NotificationCompat
            .Builder(
                this,
                CHANNEL_ID
            )
            .setSmallIcon(
                R.drawable.ic_game
            )
            .setContentTitle(
                "ASIM OFFICIAL"
            )
            .setContentText(
                "Game overlay is active"
            )
            .setOngoing(true)
            .setCategory(
                NotificationCompat
                    .CATEGORY_SERVICE
            )
            .setPriority(
                NotificationCompat
                    .PRIORITY_LOW
            )
            .build()
    }
}