package com.example.parentcontrol

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var pinInput: EditText
    private lateinit var statusText: TextView
    private lateinit var appListView: ListView

    private data class AppItem(val label: String, val pkg: String)
    private val allApps = mutableListOf<AppItem>()
    private val adapterItems = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 40, 40, 40)
        }

        statusText = TextView(this).apply { textSize = 16f }
        pinInput = EditText(this).apply { hint = "رمز والدین (۴ رقم)" }
        val savePinBtn = Button(this).apply { text = "ذخیره رمز" }
        val permBtn = Button(this).apply { text = "۱- فعال‌سازی دسترسی‌ها" }
        val adminBtn = Button(this).apply { text = "۲- فعال‌سازی ضدحذف (Device Admin)" }
        val infoText = TextView(this).apply {
            text = "برنامه‌های تیک‌خورده قفل می‌شوند. برای قفل تنظیمات، Settings را تیک بزن."
        }
        appListView = ListView(this).apply { choiceMode = ListView.CHOICE_MODE_MULTIPLE }

        layout.addView(statusText)
        layout.addView(pinInput)
        layout.addView(savePinBtn)
        layout.addView(permBtn)
        layout.addView(adminBtn)
        layout.addView(infoText)
        layout.addView(appListView)
        setContentView(layout)

        savePinBtn.setOnClickListener {
            val pin = pinInput.text.toString().trim()
            if (pin.length < 4) {
                Toast.makeText(this, "رمز حداقل ۴ رقم باشد", Toast.LENGTH_SHORT).show()
            } else {
                PrefHelper.setPin(this, pin)
                refreshStatus()
                Toast.makeText(this, "رمز ذخیره شد", Toast.LENGTH_SHORT).show()
            }
        }

        permBtn.setOnClickListener {
            // باز کردن تنظیمات Accessibility
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, "«کنترل والدین» را در این صفحه روشن کن", Toast.LENGTH_LONG).show()
        }

        adminBtn.setOnClickListener {
            val comp = ComponentName(this, MyDeviceAdmin::class.java)
            val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, comp)
                putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                    "برای اینکه فرزند نتواند برنامه را حذف کند")
            }
            startActivity(intent)
        }

        loadApps()
        refreshStatus()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun refreshStatus() {
        val hasPin = PrefHelper.hasPin(this)
        statusText.text = if (hasPin) "✔ رمز تنظیم شده" else "✘ اول رمز والدین بذار"
    }

    private fun loadApps() {
        allApps.clear()
        adapterItems.clear()
        val pm = packageManager
        // مهم‌ترین‌ها اول
        val important = listOf(
            "com.android.settings" to "تنظیمات گوشی (مهم - تیک بزن)",
            "com.google.android.youtube" to "YouTube",
            "com.instagram.android" to "Instagram",
            "com.zhiliaoapp.musically" to "TikTok",
            "com.google.android.apps.youtube.kids" to "YouTube Kids"
        )
        val locked = PrefHelper.getLocked(this)
        // اپ‌های نصب‌شده
        val installed = pm.getInstalledApplications(0)
            .sortedBy { pm.getApplicationLabel(it).toString() }
            .take(80)

        val map = mutableMapOf<String, String>()
        for (info in installed) {
            map[info.packageName] = pm.getApplicationLabel(info).toString()
        }
        for ((pkg, label) in important) {
            if (!map.containsKey(pkg)) map[pkg] = "$label (نصب نیست)"
            else map[pkg] = "$label - ${map[pkg]}"
        }
        // اپ خودمان قفل نشود
        map.remove(packageName)

        for ((pkg, label) in map) {
            allApps.add(AppItem(label, pkg))
            adapterItems.add(label)
        }

        val adapter = ArrayAdapter(this,
            android.R.layout.simple_list_item_multiple_choice, adapterItems)
        appListView.adapter = adapter
        for (i in allApps.indices) {
            appListView.setItemChecked(i, locked.contains(allApps[i].pkg))
        }
        appListView.setOnItemClickListener { _, _, pos, _ ->
            val set = PrefHelper.getLocked(this)
            val pkg = allApps[pos].pkg
            if (appListView.isItemChecked(pos)) set.add(pkg) else set.remove(pkg)
            PrefHelper.setLocked(this, set)
        }
    }
}
