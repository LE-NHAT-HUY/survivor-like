package com.example.survivor.views

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.util.AttributeSet
import android.view.SurfaceHolder
import android.view.SurfaceView
import com.example.survivor.R

/**
 * A SurfaceView that renders a continuously scrolling, tiled background image.
 * The scrolling is controlled by the public properties `cameraX` and `cameraY`.
 * This view is optimized to only draw the necessary tiles to fill the screen,
 * preventing performance issues.
 */
class InfiniteBackgroundView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : SurfaceView(context, attrs, defStyleAttr), Runnable {

    private val drawingThread: Thread
    private val surfaceHolder: SurfaceHolder

    @Volatile
    private var isRunning = false

    private val backgroundBitmap: Bitmap
    private val bitmapWidth: Int
    private val bitmapHeight: Int

    /** The horizontal camera position. Modify this to scroll the background left or right. */
    var cameraX = 0f

    /** The vertical camera position. Modify this to scroll the background up or down. */
    var cameraY = 0f

    init {
        surfaceHolder = holder
        // Tải ảnh nền từ thư mục drawable
        backgroundBitmap = BitmapFactory.decodeResource(resources, R.drawable.nen1)
        bitmapWidth = backgroundBitmap.width
        bitmapHeight = backgroundBitmap.height

        drawingThread = Thread(this)
    }

    override fun run() {
        while (isRunning) {
            if (!surfaceHolder.surface.isValid) {
                continue
            }

            val canvas = surfaceHolder.lockCanvas() ?: continue

            try {
                synchronized(surfaceHolder) {
                    drawTiledBackground(canvas)
                }
            } finally {
                surfaceHolder.unlockCanvasAndPost(canvas)
            }
        }
    }

    /**
     * The core drawing logic. It calculates the correct offsets to create a
     * seamless, infinite tiling effect based on the camera position.
     */
    private fun drawTiledBackground(canvas: Canvas) {
        // Xóa canvas với một màu nền dự phòng
        canvas.drawColor(Color.BLACK)

        // Tính toán tọa độ bắt đầu vẽ. Toán tử % (modulo) đảm bảo nền được lặp lại vô tận.
        val startX = (-cameraX % bitmapWidth).let { if (it > 0) it - bitmapWidth else it }
        val startY = (-cameraY % bitmapHeight).let { if (it > 0) it - bitmapHeight else it }

        // Vòng lặp để vẽ các tấm ảnh lặp lại cho đến khi lấp đầy màn hình
        var y = startY
        while (y < height) {
            var x = startX
            while (x < width) {
                canvas.drawBitmap(backgroundBitmap, x, y, null)
                x += bitmapWidth
            }
            y += bitmapHeight
        }
    }

    /** Starts the drawing thread. Call this when your view becomes visible. */
    fun resume() {
        if (!drawingThread.isAlive) {
            isRunning = true
            drawingThread.start()
        }
    }

    /** Stops the drawing thread. Call this when your view is hidden. */
    fun pause() {
        isRunning = false
        var retry = true
        while (retry) {
            try {
                drawingThread.join()
                retry = false
            } catch (e: InterruptedException) {
                // retry
            }
        }
    }
}
