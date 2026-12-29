package com.kbyai.palmdemo

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.kbyai.palmsdk.PalmSDK
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private var mode = PalmCaptureActivity.MODE_REGISTER
    private var ready = false
    private var enrolling = false
    private lateinit var adapter: PalmAdapter
    private lateinit var warning: TextView

    private val requestCamera =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) openCapture() else toast(getString(R.string.camera_required))
        }

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) enrollFromGallery(uri)
        }

    private val capture =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            val id = result.data?.getStringExtra(PalmCaptureActivity.EXTRA_ID)
            if (result.resultCode == RESULT_OK && id != null) {
                val verified = result.data!!.hasExtra(PalmCaptureActivity.EXTRA_SCORE)
                val score = result.data!!.getFloatExtra(PalmCaptureActivity.EXTRA_SCORE, 0f)
                toast(
                    if (verified) getString(R.string.verified, id, score)
                    else getString(R.string.registered, id)
                )
            }
            adapter.notifyDataSetChanged()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        warning = findViewById(R.id.textWarning)
        adapter = PalmAdapter(this, PalmStore.people)
        findViewById<ListView>(R.id.listPerson).adapter = adapter

        findViewById<Button>(R.id.buttonEnroll).setOnClickListener {
            if (ready && !enrolling) pickImage.launch("image/*")
        }
        findViewById<Button>(R.id.buttonIdentify).setOnClickListener {
            if (PalmStore.people.isEmpty()) toast(getString(R.string.enroll_first))
            else start(PalmCaptureActivity.MODE_VERIFY)
        }
        findViewById<Button>(R.id.buttonCapture).setOnClickListener {
            start(PalmCaptureActivity.MODE_REGISTER)
        }
        findViewById<Button>(R.id.buttonAbout).setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
        findViewById<LinearLayout>(R.id.lytBrand).setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://kby-ai.com")))
        }

        // Loading the models takes too long for the main thread.
        val assets = applicationContext.assets
        thread {
            var ret = PalmSDK.setActivation(LICENSE)
            if (ret == PalmSDK.SDK_SUCCESS) ret = PalmSDK.init(assets)
            runOnUiThread {
                ready = ret == PalmSDK.SDK_SUCCESS
                setActionsEnabled(ready)
                if (ready) {
                    warning.visibility = View.GONE
                } else {
                    warning.visibility = View.VISIBLE
                    warning.text = when (ret) {
                        PalmSDK.SDK_LICENSE_KEY_ERROR -> getString(R.string.invalid_license)
                        PalmSDK.SDK_LICENSE_APPID_ERROR -> getString(R.string.invalid_app_id, packageName)
                        PalmSDK.SDK_LICENSE_EXPIRED -> getString(R.string.license_expired)
                        PalmSDK.SDK_NO_ACTIVATED -> getString(R.string.not_activated)
                        else -> getString(R.string.init_error)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        adapter.notifyDataSetChanged()
    }

    private fun enrollFromGallery(uri: Uri) {
        enrolling = true
        setActionsEnabled(false)
        thread {
            var image: android.graphics.Bitmap? = null
            var template: ByteArray? = null
            val message = try {
                val bitmap = loadGalleryImage(this, uri)
                if (bitmap == null) {
                    getString(R.string.image_error)
                } else {
                    val palm = PalmSDK.palmDetection(bitmap)
                    template = if (palm == null) null else PalmSDK.templateExtraction(palm)
                    if (palm == null || template == null) {
                        getString(R.string.no_palm)
                    } else {
                        image = palm.roi
                        getString(R.string.palm_enrolled)
                    }
                }
            } catch (e: Exception) {
                getString(R.string.image_error)
            }
            runOnUiThread {
                if (image != null && template != null) PalmStore.add(image!!, template!!)
                enrolling = false
                setActionsEnabled(ready)
                adapter.notifyDataSetChanged()
                toast(message)
            }
        }
    }

    private fun start(mode: Int) {
        if (!ready) return
        this.mode = mode
        val permission = Manifest.permission.CAMERA
        if (ContextCompat.checkSelfPermission(this, permission) == PackageManager.PERMISSION_GRANTED)
            openCapture()
        else requestCamera.launch(permission)
    }

    private fun openCapture() {
        capture.launch(
            Intent(this, PalmCaptureActivity::class.java)
                .putExtra(PalmCaptureActivity.EXTRA_MODE, mode)
        )
    }

    private fun setActionsEnabled(enabled: Boolean) {
        findViewById<Button>(R.id.buttonEnroll).isEnabled = enabled
        findViewById<Button>(R.id.buttonIdentify).isEnabled = enabled
        findViewById<Button>(R.id.buttonCapture).isEnabled = enabled
    }

    private fun toast(text: String) = Toast.makeText(this, text, Toast.LENGTH_SHORT).show()

    companion object {
        // License for the application ID in app/build.gradle. See README.md.
        private const val LICENSE = "XxDED/KiQ9iTYBTZxBUDwFdyJQlZ+jWOjlXUegVuzKChpbj0tUomU9aJntwfx2EFsSXzE5d0EEHl\n" +
                "3YPTMr+zlI4hsCU1JuBDaBVD7/WyIjox7Kn8nwjUnaT1BKiP1UQHNAoXBpf/AGlpi7rzSM0Tbvbj\n" +
                "F9tAo2iEkCaobXpW0HF9xIwzNUyPBf5a4awWT5zQzyvWOB0JnqIZm8zrQVxfYzXvs2biFWvkerme\n" +
                "tWakX7NFnykA3zTBOGeN6M87p2wz9Cbgipw197/sKGKv5/kPDlnbMu/WFBB/IpY9s6ClsVah5AMs\n" +
                "3Iif/RCWkIrLj0nReyqMEn48nlrjjVEFZw6OCQ=="
    }
}
