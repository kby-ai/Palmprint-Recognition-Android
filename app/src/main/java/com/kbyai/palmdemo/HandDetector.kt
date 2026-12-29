package com.kbyai.palmdemo

import android.content.Context
import android.graphics.Bitmap
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker

/**
 * Tracks the hand with MediaPipe. Frames without a hand are skipped before the palm models run.
 * Use it from one thread only.
 */
class HandDetector(context: Context) {

    private val landmarker = HandLandmarker.createFromOptions(
        context,
        HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath("hand_landmarker.task").build())
            .setMinHandDetectionConfidence(0.5f)
            .setMinTrackingConfidence(0.5f)
            .setMinHandPresenceConfidence(0.5f)
            .setNumHands(1)
            .setRunningMode(RunningMode.VIDEO)
            .build()
    )

    /** The time must increase from call to call. */
    fun hasHand(bitmap: Bitmap, timeMs: Long): Boolean =
        landmarker.detectForVideo(BitmapImageBuilder(bitmap).build(), timeMs)
            .landmarks().isNotEmpty()

    fun close() = landmarker.close()
}
