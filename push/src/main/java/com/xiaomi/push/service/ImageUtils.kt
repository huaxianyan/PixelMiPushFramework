package com.xiaomi.push.service

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Paint.FontMetrics
import kotlin.math.max


object ImageUtils {
    fun textToBitmap(text: String, textSize: Float, bgColor: Int, textColor: Int): Bitmap {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.textSize = textSize
        paint.color = textColor
        paint.textAlign = Paint.Align.CENTER

        val textWidth: Float = paint.measureText(text)
        val fm: FontMetrics = paint.getFontMetrics()
        val textHeight = fm.bottom - fm.top

        val size = max(textWidth.toDouble(), textHeight.toDouble()).toInt() + 20 // leave a margin around the text
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(bgColor)

        val x = size / 2f
        val y = (size - fm.bottom - fm.top) / 2f
        canvas.drawText(text, x, y, paint)

        return bitmap
    }
}