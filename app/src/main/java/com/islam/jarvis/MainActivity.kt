package com.islam.jarvis

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var out: TextView
    private lateinit var tts: TextToSpeech
    private var lang = "bn-BD"

    private val known = mapOf(
        "ফেসবুক" to "com.facebook.katana",
        "facebook" to "com.facebook.katana",
        "হোয়াটসঅ্যাপ" to "com.whatsapp",
        "হোয়াটসএপ" to "com.whatsapp",
        "whatsapp" to "com.whatsapp",
        "ইউটিউব" to "com.google.android.youtube",
        "youtube" to "com.google.android.youtube",
        "ক্রোম" to "com.android.chrome",
        "chrome" to "com.android.chrome"
    )

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        tts = TextToSpeech(this, this)

        val root = LinearLayout(this)
        root.orientation = LinearLayout.VERTICAL
        root.setBackgroundColor(Color.parseColor("#040b17"))
        root.setPadding(40, 100, 40, 40)

        val title = TextView(this)
        title.text = "JARVIS"
        title.textSize = 30f
        title.gravity = Gravity.CENTER
        title.setTextColor(Color.parseColor("#7fd8ff"))

        out = TextView(this)
        out.textSize = 20f
        out.setPadding(0, 60, 0, 60)
        out.setTextColor(Color.WHITE)
        out.text = "নিচের বোতামে চাপ দিয়ে বলো"

        val mic = Button(this)
        mic.text = "বলো"
        mic.setOnClickListener { listen() }

        val sw = Button(this)
        sw.text = "বাংলা / English"
        sw.setOnClickListener {
            lang = if (lang == "bn-BD") "en-US" else "bn-BD"
            tts.language = Locale.forLanguageTag(lang)
            out.text = "ভাষা: $lang"
        }

        root.addView(title)
        root.addView(out)
        root.addView(mic)
        root.addView(sw)
        setContentView(root)
    }

    override fun onInit(status: Int) {
        tts.language = Locale.forLanguageTag(lang)
    }

    private fun say(s: String) {
        out.text = s
        tts.speak(s, TextToSpeech.QUEUE_FLUSH, null, "j")
    }

    private fun listen() {
        val i = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, lang)
        try {
            startActivityForResult(i, 1)
        } catch (e: Exception) {
            out.text = "এই ফোনে ভয়েস শোনার সুবিধা পাওয়া যায়নি"
        }
    }

    override fun onActivityResult(req: Int, res: Int, data: Intent?) {
        super.onActivityResult(req, res, data)
        if (req != 1 || res != RESULT_OK || data == null) return
        val list = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
        val text = list?.firstOrNull() ?: return
        handle(text)
    }

    private fun handle(text: String) {
        val s = text.lowercase()
        val wantsOpen = listOf("খোলো", "খুলো", "খোল", "open").any { s.contains(it) }
        if (wantsOpen) {
            for ((k, pkg) in known) {
                if (s.contains(k)) {
                    openPkg(pkg, k)
                    return
                }
            }
            say("তুমি বলেছ: $text। এই অ্যাপটা চিনতে পারলাম না")
            return
        }
        say("তুমি বলেছ: $text")
    }

    private fun openPkg(pkg: String, name: String) {
        val i = packageManager.getLaunchIntentForPackage(pkg)
        if (i == null) {
            say("$name এই ফোনে পাওয়া যায়নি")
        } else {
            say("$name খুলছি")
            startActivity(i)
        }
    }
}
