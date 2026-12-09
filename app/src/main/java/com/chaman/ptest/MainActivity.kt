package com.chaman.ptest

import android.Manifest
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.MediaStore
import android.provider.Telephony
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var output: TextView
    private var pendingKey: String? = null

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            val key = pendingKey ?: return@registerForActivityResult
            pendingKey = null
            if (granted) runCheck(key) else show("[$key] Permission DENIED")
        }

    private val checks = listOf(
        Triple("contacts", "Contacts", Manifest.permission.READ_CONTACTS),
        Triple("files", "Files / Gallery", filesPermission()),
        Triple("camera", "Camera", Manifest.permission.CAMERA),
        Triple("sms", "SMS", Manifest.permission.READ_SMS)
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 60, 40, 40)
        }
        root.addView(TextView(this).apply {
            text = "P Test"
            textSize = 22f
        })

        checks.forEach { (key, label, perm) ->
            root.addView(Button(this).apply {
                text = label
                setOnClickListener { onCheckClicked(key, perm) }
            })
        }

        output = TextView(this).apply {
            text = "Koi button dabao, result yahan aayega."
            textSize = 14f
        }
        root.addView(
            ScrollView(this).apply { addView(output) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        )
        setContentView(root)
    }

    private fun onCheckClicked(key: String, perm: String) {
        if (ContextCompat.checkSelfPermission(this, perm) == PackageManager.PERMISSION_GRANTED) {
            runCheck(key)
        } else {
            pendingKey = key
            permissionLauncher.launch(perm)
        }
    }

    private fun runCheck(key: String) {
        val result = try {
            when (key) {
                "contacts" -> countRows(ContactsContract.Contacts.CONTENT_URI, "Contacts")
                "files" -> filesReport()
                "camera" -> cameraReport()
                "sms" -> countRows(Telephony.Sms.CONTENT_URI, "SMS")
                else -> "Unknown check: $key"
            }
        } catch (e: SecurityException) {
            "[$key] SecurityException: ${e.message}"
        } catch (e: Exception) {
            "[$key] Error: ${e.message}"
        }
        show(result)
    }

    private fun countRows(uri: Uri, label: String): String {
        contentResolver.query(uri, arrayOf("_id"), null, null, null)?.use { c ->
            return "[$label]\nCount: ${c.count}"
        }
        return "[$label]\nQuery null (koi data nahi mila)"
    }

    private fun filesReport(): String {
        val sb = StringBuilder("[Files / Gallery]\n")
        contentResolver.query(
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            arrayOf(MediaStore.Images.Media.DISPLAY_NAME),
            null, null, null
        )?.use { c ->
            sb.append("Total images: ${c.count}\n")
            val idx = c.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
            var n = 0
            while (c.moveToNext() && n < 20) {
                sb.append("- ${c.getString(idx)}\n")
                n++
            }
        } ?: sb.append("Query null\n")
        return sb.toString()
    }

    private fun cameraReport(): String {
        val cm = getSystemService(CameraManager::class.java)
        val ids = cm.cameraIdList
        val granted = ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        return "[Camera]\nPermission: ${if (granted) "GRANTED" else "NO"}\n" +
                "Camera IDs found: ${ids.joinToString()}\n(Camera open nahi kiya gaya)"
    }

    private fun filesPermission(): String =
        if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES
        else Manifest.permission.READ_EXTERNAL_STORAGE

    private fun show(text: String) {
        output.text = text
    }
}
