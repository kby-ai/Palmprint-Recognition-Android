package com.kbyai.palmdemo

import android.graphics.Bitmap
import androidx.camera.core.ImageProxy
import com.kbyai.palmsdk.PalmSDK

/** Upright color bitmap of a YUV_420_888 camera frame. */
fun ImageProxy.toUprightBitmap(): Bitmap? {
    val orientation = when (imageInfo.rotationDegrees) {
        90 -> 6
        180 -> 3
        270 -> 8
        else -> 1
    }
    return PalmSDK.yuv2Bitmap(toNv21(), width, height, orientation)
}

/** Copies the planes without their row padding: Y, then V and U interleaved. */
private fun ImageProxy.toNv21(): ByteArray {
    val nv21 = ByteArray(width * height * 3 / 2)
    copyPlane(planes[0], width, height, nv21, 0, 1)
    copyPlane(planes[2], width / 2, height / 2, nv21, width * height, 2)
    copyPlane(planes[1], width / 2, height / 2, nv21, width * height + 1, 2)
    return nv21
}

private fun copyPlane(
    plane: ImageProxy.PlaneProxy, columns: Int, rows: Int, out: ByteArray, offset: Int, step: Int
) {
    val buffer = plane.buffer.duplicate()
    val pixelStride = plane.pixelStride
    val line = ByteArray((columns - 1) * pixelStride + 1)
    var target = offset
    for (y in 0 until rows) {
        buffer.position(y * plane.rowStride)
        if (pixelStride == 1 && step == 1) {
            buffer.get(out, target, columns)
            target += columns
        } else {
            buffer.get(line, 0, line.size)
            for (x in 0 until columns) {
                out[target] = line[x * pixelStride]
                target += step
            }
        }
    }
}
