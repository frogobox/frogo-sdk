package com.frogobox.sdk.widget.zoomimageview

import android.content.Context
import android.graphics.Matrix
import android.graphics.PointF
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.ScaleGestureDetector.SimpleOnScaleGestureListener
import androidx.appcompat.widget.AppCompatImageView
import kotlin.math.abs
import kotlin.math.min

class ZoomImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : AppCompatImageView(context, attrs) {

    var zoomMatrix: Matrix
        get() = currentMatrix
        set(value) {
            currentMatrix = value
            imageMatrix = currentMatrix
            invalidate()
        }

    @Deprecated("Typo in property name. Use zoomMatrix instead.", ReplaceWith("zoomMatrix"))
    var matri: Matrix?
        get() = currentMatrix
        set(value) {
            currentMatrix = value ?: Matrix()
            imageMatrix = currentMatrix
            invalidate()
        }


    private var currentMatrix = Matrix()
    private var mode = NONE

    // Remember some things for zooming
    private val last = PointF()
    private val start = PointF()
    var minScale = 1f
    var maxScale = 3f
    private val matrixValues = FloatArray(9)
    private var viewWidth = 0
    private var viewHeight = 0
    var saveScale = 1f
    protected var origWidth = 0f
    protected var origHeight = 0f
    private var oldMeasuredWidth = 0
    private var oldMeasuredHeight = 0
    private var needsFitToView = true
    private var mScaleDetector: ScaleGestureDetector? = null

    init {
        sharedConstructing(context)
    }

    private fun sharedConstructing(context: Context) {
        super.setClickable(true)
        mScaleDetector = ScaleGestureDetector(context, ScaleListener())
        currentMatrix = Matrix()
        imageMatrix = currentMatrix
        scaleType = ScaleType.MATRIX
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        mScaleDetector?.onTouchEvent(event)
        val curr = PointF(event.x, event.y)
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                last.set(curr)
                start.set(last)
                mode = DRAG
            }

            MotionEvent.ACTION_MOVE -> if (mode == DRAG) {
                val deltaX = curr.x - last.x
                val deltaY = curr.y - last.y
                val fixTransX =
                    getFixDragTrans(deltaX, viewWidth.toFloat(), origWidth * saveScale)
                val fixTransY =
                    getFixDragTrans(deltaY, viewHeight.toFloat(), origHeight * saveScale)
                currentMatrix.postTranslate(fixTransX, fixTransY)
                fixTrans()
                last.set(curr.x, curr.y)
            }

            MotionEvent.ACTION_UP -> {
                mode = NONE
                val xDiff = abs(curr.x - start.x).toInt()
                val yDiff = abs(curr.y - start.y).toInt()
                if (xDiff < CLICK && yDiff < CLICK) performClick()
            }

            MotionEvent.ACTION_POINTER_UP -> mode = NONE
        }
        imageMatrix = currentMatrix
        invalidate()
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    fun setMaxZoom(x: Float) {
        maxScale = x
    }

    private inner class ScaleListener : SimpleOnScaleGestureListener() {
        override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
            mode = ZOOM
            return true
        }

        override fun onScale(detector: ScaleGestureDetector): Boolean {
            var mScaleFactor = detector.scaleFactor
            val origScale = saveScale
            saveScale *= mScaleFactor
            if (saveScale > maxScale) {
                saveScale = maxScale
                mScaleFactor = maxScale / origScale
            } else if (saveScale < minScale) {
                saveScale = minScale
                mScaleFactor = minScale / origScale
            }
            if (origWidth * saveScale <= viewWidth || origHeight * saveScale <= viewHeight) {
                currentMatrix.postScale(
                    mScaleFactor,
                    mScaleFactor,
                    viewWidth / 2f,
                    viewHeight / 2f
                )
            } else {
                currentMatrix.postScale(mScaleFactor, mScaleFactor, detector.focusX, detector.focusY)
            }
            fixTrans()
            return true
        }
    }

    fun fixTrans() {
        currentMatrix.getValues(matrixValues)
        val transX = matrixValues[Matrix.MTRANS_X]
        val transY = matrixValues[Matrix.MTRANS_Y]
        val fixTransX = getFixTrans(transX, viewWidth.toFloat(), origWidth * saveScale)
        val fixTransY = getFixTrans(transY, viewHeight.toFloat(), origHeight * saveScale)
        if (fixTransX != 0f || fixTransY != 0f) currentMatrix.postTranslate(fixTransX, fixTransY)
    }

    fun getFixTrans(trans: Float, viewSize: Float, contentSize: Float): Float {
        val minTrans: Float
        val maxTrans: Float
        if (contentSize <= viewSize) {
            minTrans = 0f
            maxTrans = viewSize - contentSize
        } else {
            minTrans = viewSize - contentSize
            maxTrans = 0f
        }
        if (trans < minTrans) return -trans + minTrans
        if (trans > maxTrans) return -trans + maxTrans
        return 0f
    }

    fun getFixDragTrans(delta: Float, viewSize: Float, contentSize: Float): Float {
        return if (contentSize <= viewSize) {
            0f
        } else {
            delta
        }
    }

    override fun setImageDrawable(drawable: Drawable?) {
        super.setImageDrawable(drawable)
        saveScale = 1f
        needsFitToView = true
        if (viewWidth > 0 && viewHeight > 0) {
            fitImageToView()
        }
    }

    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        viewWidth = width
        viewHeight = height
        if ((changed || needsFitToView) && viewWidth > 0 && viewHeight > 0) {
            fitImageToView()
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        viewWidth = MeasureSpec.getSize(widthMeasureSpec)
        viewHeight = MeasureSpec.getSize(heightMeasureSpec)

        if ((!needsFitToView && oldMeasuredWidth == viewWidth && oldMeasuredHeight == viewHeight) ||
            viewWidth == 0 ||
            viewHeight == 0
        ) {
            return
        }
        oldMeasuredHeight = viewHeight
        oldMeasuredWidth = viewWidth
        fitImageToView()
    }

    private fun fitImageToView() {
        if (viewWidth == 0 || viewHeight == 0) return
        if (saveScale == 1f) {
            val d = drawable
            if (d == null || d.intrinsicWidth <= 0 || d.intrinsicHeight <= 0) return
            val bmWidth = d.intrinsicWidth
            val bmHeight = d.intrinsicHeight
            val scaleX = viewWidth.toFloat() / bmWidth.toFloat()
            val scaleY = viewHeight.toFloat() / bmHeight.toFloat()
            val scale = min(scaleX, scaleY)
            currentMatrix.setScale(scale, scale)
            // Center the image
            var redundantYSpace = viewHeight.toFloat() - scale * bmHeight.toFloat()
            var redundantXSpace = viewWidth.toFloat() - scale * bmWidth.toFloat()
            redundantYSpace /= 2f
            redundantXSpace /= 2f
            currentMatrix.postTranslate(redundantXSpace, redundantYSpace)
            origWidth = viewWidth - 2 * redundantXSpace
            origHeight = viewHeight - 2 * redundantYSpace
            imageMatrix = currentMatrix
            needsFitToView = false
        }
        fixTrans()
    }

    companion object {
        const val NONE = 0
        const val DRAG = 1
        const val ZOOM = 2
        const val CLICK = 3
    }

}