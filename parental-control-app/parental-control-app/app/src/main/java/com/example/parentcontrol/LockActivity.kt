package com.example.parentcontrol

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class LockActivity : AppCompatActivity() {

    private var targetPkg: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        targetPkg = intent.getStringExtra("pkg") ?: ""

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 100, 60, 60)
        }
        val title = TextView(this).apply {
            text = "🔒 این برنامه قفل است\nرمز والدین را وارد کن"
            textSize = 20f
            textAlignment = TextView.TEXT_ALIGNMENT_CENTER
        }
        val pinBox = EditText(this).apply {
            hint = "رمز"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }
        val openBtn = Button(this).apply { text = "باز کردن (۵ دقیقه)" }
        val homeBtn = Button(this).apply { text = "برگشت به خانه" }

        layout.addView(title)
        layout.addView(pinBox)
        layout.addView(openBtn)
        layout.addView(homeBtn)
        setContentView(layout)

        openBtn.setOnClickListener {
            val saved = PrefHelper.getPin(this)
            if (pinBox.text.toString() == saved) {
                PrefHelper.unlockTemp(this, targetPkg, 5)
                finish()
            } else {
                Toast.makeText(this, "رمز اشتباه است", Toast.LENGTH_SHORT).show()
                // برگرد به خانه تا بچه نتونه پشت صفحه بمونه
                goHome()
            }
        }
        homeBtn.setOnClickListener { goHome() }
    }

    override fun onBackPressed() {
        // دکمه برگشت = رفتن به خانه، نه دور زدن قفل
        goHome()
    }

    private fun goHome() {
        val h = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(h)
        finish()
    }
}
