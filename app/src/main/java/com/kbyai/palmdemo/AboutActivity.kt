package com.kbyai.palmdemo

import android.content.Intent
import android.content.pm.ResolveInfo
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AboutActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_about)

        findViewById<TextView>(R.id.txtMail).setOnClickListener {
            val intent = Intent(Intent.ACTION_SEND)
            intent.type = "plain/text"
            intent.putExtra(Intent.EXTRA_EMAIL, arrayOf("contact@kby-ai.com"))
            intent.putExtra(Intent.EXTRA_SUBJECT, "License Request")
            intent.putExtra(Intent.EXTRA_TEXT, "")
            startActivity(Intent.createChooser(intent, ""))
        }

        findViewById<TextView>(R.id.txtWhatsapp).setOnClickListener {
            openAppLink("https://wa.me/+13348402323", "https://wa.me/+13348402323")
        }

        findViewById<TextView>(R.id.txtTelegram).setOnClickListener {
            openAppLink("https://t.me/kbyaisupport", "https://t.me/kbyaisupport")
        }
    }

    private fun openAppLink(probe: String, url: String) {
        val general = Intent(Intent.ACTION_VIEW, Uri.parse(probe))
        val generalResolvers = HashSet<String>()
        val generalResolveInfo: List<ResolveInfo> =
            packageManager.queryIntentActivities(general, 0)
        for (info in generalResolveInfo) {
            if (info.activityInfo.packageName != null) {
                generalResolvers.add(info.activityInfo.packageName)
            }
        }

        val target = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        var goodResolver = 0
        val resInfo: List<ResolveInfo> = packageManager.queryIntentActivities(target, 0)
        if (resInfo.isNotEmpty()) {
            for (info in resInfo) {
                if (info.activityInfo.packageName != null &&
                    !generalResolvers.contains(info.activityInfo.packageName)
                ) {
                    goodResolver++
                    target.setPackage(info.activityInfo.packageName)
                }
            }
        }
        if (goodResolver != 1) target.setPackage(null)
        if (target.resolveActivity(packageManager) != null) startActivity(target)
    }
}
