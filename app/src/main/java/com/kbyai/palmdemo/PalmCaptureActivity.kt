package com.kbyai.palmdemo

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.os.SystemClock
import android.util.Log
import android.util.Size
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceOrientedMeteringPointFactory
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.kbyai.palmsdk.PalmSDK
import com.ldoublem.ringPregressLibrary.Ring
import com.ldoublem.ringPregressLibrary.RingProgress
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/** Registers a palm or compares it with the registered ones, using the back camera. */
class PalmCaptureActivity : AppCompatActivity() {

    private lateinit var viewFinder: PreviewView
    private lateinit var statusText: TextView
    private lateinit var roiView: ImageView
    private lateinit var ringProgress: RingProgress

    private var cameraProvider: ProcessCameraProvider? = null
    private var camera: Camera? = null
    private var mode = MODE_REGISTER

    // All of these are used only on the analysis thread.
    private lateinit var analysisExecutor: ExecutorService
    private var handDetector: HandDetector? = null
    private var previousTemplate: ByteArray? = null
    private var quality = 0f
    private var finished = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_camera)
        setScreenBrightnessFull()
        mode = intent.getIntExtra(EXTRA_MODE, MODE_REGISTER)

        viewFinder = findViewById(R.id.view_finder)
        statusText = findViewById(R.id.txt_status)
        roiView = findViewById(R.id.img_gallery)
        ringProgress = findViewById(R.id.ring_progress)
        ringProgress.setSweepAngle(360)
        ringProgress.setDrawBg(true, Color.rgb(168, 168, 168))
        ringProgress.setDrawBgShadow(false)
        ringProgress.setCorner(false)
        ringProgress.setRingWidthScale(0.0f)
        showQuality(0f)

        analysisExecutor = Executors.newSingleThreadExecutor()
        analysisExecutor.execute {
            try {
                handDetector = HandDetector(applicationContext)
            } catch (e: RuntimeException) {
                // The palm detector also works alone, only slower.
                Log.e(TAG, "MediaPipe hand detector is not available", e)
            }
        }
        viewFinder.post { setUpCamera() }
    }

    private fun setUpCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            if (isDestroyed) return@addListener
            try {
                cameraProvider = future.get()
                bindCamera()
            } catch (e: Exception) {
                Log.e(TAG, "Cannot open the camera", e)
                setStatus(getString(R.string.camera_error))
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun bindCamera() {
        val provider = cameraProvider ?: return
        val rotation = viewFinder.display.rotation
        val size = Size(1080, 1920)

        val preview = Preview.Builder()
            .setTargetResolution(size)
            .setTargetRotation(rotation)
            .build()
        val analysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .setTargetResolution(size)
            .setTargetRotation(rotation)
            .build()
        analysis.setAnalyzer(analysisExecutor) { image -> analyze(image) }

        provider.unbindAll()
        camera = provider.bindToLifecycle(
            this, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis
        )
        preview.setSurfaceProvider(viewFinder.surfaceProvider)
        autoFocus()
        setTorch(true)
    }

    private fun analyze(image: ImageProxy) {
        val bitmap = try {
            if (finished) null else image.toUprightBitmap()
        } finally {
            image.close()
        } ?: return

        try {
            processFrame(bitmap)
        } catch (e: RuntimeException) {
            Log.e(TAG, "Cannot process the frame", e)
        }
    }

    private fun processFrame(bitmap: Bitmap) {
        val hasHand = handDetector?.hasHand(bitmap, SystemClock.uptimeMillis()) ?: true
        val palm = if (hasHand) PalmSDK.palmDetection(bitmap) else null
        if (palm == null) {
            previousTemplate = null
            update(0f, getString(R.string.no_palm), null)
            return
        }
        if (palm.confidence < QUALITY_THRESHOLD) {
            previousTemplate = null
            update(palm.confidence, getString(R.string.hold_still), palm.roi)
            return
        }

        val template = PalmSDK.templateExtraction(palm) ?: return
        if (mode == MODE_REGISTER) register(template, palm.confidence, palm.roi)
        else verify(template, palm.confidence, palm.roi)
    }

    /** Registers only if two frames in a row agree, so no blurred frame is stored. */
    private fun register(template: ByteArray, confidence: Float, roi: Bitmap) {
        val previous = previousTemplate
        previousTemplate = template
        update(confidence, getString(R.string.hold_still), roi)
        if (previous == null ||
            PalmSDK.similarityCalculation(previous, template) <= PalmSDK.MATCH_THRESHOLD
        ) return

        finished = true
        runOnUiThread {
            val person = PalmStore.add(roi, template)
            setResult(RESULT_OK, Intent().putExtra(EXTRA_ID, person.name))
            finish()
        }
    }

    private fun verify(template: ByteArray, confidence: Float, roi: Bitmap) {
        var bestId = ""
        var bestScore = 0f
        for (person in PalmStore.snapshot()) {
            val score = PalmSDK.similarityCalculation(template, person.template)
            if (score > bestScore) {
                bestScore = score
                bestId = person.name
            }
        }
        update(confidence, getString(R.string.score, bestScore), roi)
        if (bestScore > PalmSDK.MATCH_THRESHOLD)
            finishWith(Intent().putExtra(EXTRA_ID, bestId).putExtra(EXTRA_SCORE, bestScore))
    }

    private fun finishWith(result: Intent) {
        finished = true
        runOnUiThread {
            setResult(RESULT_OK, result)
            finish()
        }
    }

    private fun update(confidence: Float, status: String, roi: Bitmap?) {
        quality = confidence * 2 / 3 + quality / 3
        val value = quality
        runOnUiThread {
            statusText.text = status
            roiView.setImageBitmap(roi)
            showQuality(value)
        }
    }

    private fun showQuality(value: Float) {
        val ring = Ring(
            (value * 100).toInt(), "", "",
            Color.rgb(0xFF, 0x57, 0x22), Color.argb(150, 0xFF, 0x57, 0x22)
        )
        ringProgress.setData(listOf(ring), 0)
    }

    private fun setStatus(text: String) {
        statusText.text = text
    }

    private fun autoFocus() {
        val factory = SurfaceOrientedMeteringPointFactory(
            viewFinder.width.toFloat(), viewFinder.height.toFloat()
        )
        val center = factory.createPoint(viewFinder.width / 2f, viewFinder.height / 2f)
        val action = FocusMeteringAction.Builder(center)
            .setAutoCancelDuration(500, TimeUnit.MILLISECONDS)
            .build()
        camera?.cameraControl?.startFocusAndMetering(action)
    }

    private fun setTorch(enable: Boolean) {
        val camera = camera ?: return
        if (camera.cameraInfo.hasFlashUnit()) camera.cameraControl.enableTorch(enable)
    }

    private fun setScreenBrightnessFull() {
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.attributes = window.attributes.apply {
            screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
        }
    }

    override fun onResume() {
        super.onResume()
        setTorch(true)
    }

    override fun onPause() {
        super.onPause()
        setTorch(false)
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraProvider?.unbindAll()
        analysisExecutor.execute { handDetector?.close() }
        analysisExecutor.shutdown()
    }

    companion object {
        private const val TAG = "PalmCapture"

        /** Minimum detection confidence of a frame used for a template. */
        private const val QUALITY_THRESHOLD = 0.8f

        const val EXTRA_MODE = "mode"
        const val EXTRA_ID = "id"
        const val EXTRA_SCORE = "score"
        const val MODE_REGISTER = 0
        const val MODE_VERIFY = 1
    }
}
