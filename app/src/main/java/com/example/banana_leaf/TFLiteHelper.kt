package com.example.banana_leaf

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import org.tensorflow.lite.Interpreter
import java.nio.ByteBuffer
import java.nio.ByteOrder

class TFLiteHelper(context: Context) {

    private val interpreter: Interpreter
    private val imageSize = 160
    private val numClasses = 4   // HARUS SAMA DENGAN MODEL

    init {
        val model =
            context.assets.open("BananaMDL.tflite").readBytes()

        val buffer = ByteBuffer
            .allocateDirect(model.size)
            .order(ByteOrder.nativeOrder())

        buffer.put(model)
        buffer.rewind()

        interpreter = Interpreter(buffer)
        Log.d("TFLite", "Model MobileNet berhasil dimuat")
    }

    fun classify(bitmap: Bitmap): Pair<Int, Float> {

        val inputBuffer = ByteBuffer
            .allocateDirect(4 * imageSize * imageSize * 3)
            .order(ByteOrder.nativeOrder())

        val resized =
            Bitmap.createScaledBitmap(bitmap, imageSize, imageSize, true)

        for (y in 0 until imageSize) {
            for (x in 0 until imageSize) {
                val pixel = resized.getPixel(x, y)

                inputBuffer.putFloat(((pixel shr 16) and 0xFF) / 255f)
                inputBuffer.putFloat(((pixel shr 8) and 0xFF) / 255f)
                inputBuffer.putFloat((pixel and 0xFF) / 255f)
            }
        }

        inputBuffer.rewind()

        val output = Array(1) { FloatArray(numClasses) }

        interpreter.run(inputBuffer, output)

        val probs = output[0]
        val maxIndex = probs.indices.maxByOrNull { probs[it] } ?: 0

        return Pair(maxIndex, probs[maxIndex])
    }
}
