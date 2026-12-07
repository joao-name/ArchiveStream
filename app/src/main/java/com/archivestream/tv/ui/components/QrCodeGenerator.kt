package com.archivestream.tv.ui.components

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.QRCodeWriter

object QrCodeGenerator {

    fun generateBitmap(content: String, sizePx: Int = 420): ImageBitmap? {
        if (content.isBlank() || sizePx <= 0) return null
        return runCatching { createQrBitmap(content, sizePx) }.getOrNull()
    }

    private fun createQrBitmap(content: String, sizePx: Int): ImageBitmap {
        val hints = mapOf(
            EncodeHintType.MARGIN to 2,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val bitMatrix = QRCodeWriter().encode(
            content,
            BarcodeFormat.QR_CODE,
            sizePx,
            sizePx,
            hints
        )
        val width = bitMatrix.width
        val height = bitMatrix.height
        val pixels = bitMatrixToPixels(bitMatrix, width, height)
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }.asImageBitmap()
    }

    private fun bitMatrixToPixels(bitMatrix: BitMatrix, width: Int, height: Int): IntArray {
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            fillQrRow(bitMatrix, y, width, pixels)
        }
        return pixels
    }

    private fun fillQrRow(bitMatrix: BitMatrix, y: Int, width: Int, pixels: IntArray) {
        val offset = y * width
        for (x in 0 until width) {
            pixels[offset + x] = if (bitMatrix[x, y]) Color.BLACK else Color.WHITE
        }
    }
}
