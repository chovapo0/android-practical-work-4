package com.example.practicalwork4

import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private var submittedName: String? = null
    private var choice = View.NO_ID

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val root = findViewById<View>(R.id.screen)
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
            val keyboard = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(bars.left, bars.top, bars.right, maxOf(bars.bottom, keyboard.bottom))
            insets
        }
        ViewCompat.requestApplyInsets(root)

        val input = findViewById<EditText>(R.id.nameInput)
        submittedName = savedInstanceState?.getString("name")
        choice = savedInstanceState?.getInt("choice", View.NO_ID) ?: View.NO_ID
        showAnswer()

        for (id in listOf(R.id.good, R.id.ok, R.id.bad)) {
            findViewById<Button>(id).setOnClickListener {
                val name = input.text.toString().trim()
                if (name.isEmpty()) {
                    input.error = getString(R.string.empty)
                    input.requestFocus()
                    return@setOnClickListener
                }
                submittedName = name
                choice = id
                showAnswer()
                root.requestFocus()
                getSystemService(InputMethodManager::class.java)
                    ?.hideSoftInputFromWindow(root.windowToken, 0)
                root.post { root.scrollTo(0, 0) }
            }
        }

        findViewById<Button>(R.id.reset).setOnClickListener {
            input.text.clear()
            input.error = null
            submittedName = null
            choice = View.NO_ID
            showAnswer()
        }
    }

    private fun showAnswer() {
        val name = submittedName
        val (image, message) = when (choice) {
            R.id.good -> R.drawable.mood_good to R.string.happy
            R.id.bad -> R.drawable.mood_bad to R.string.sad
            else -> R.drawable.mood_ok to R.string.calm
        }
        findViewById<TextView>(R.id.titleText).text =
            if (name == null) getString(R.string.start) else getString(R.string.hello, name)
        findViewById<TextView>(R.id.answer).text =
            if (name == null) "" else getString(message)
        findViewById<ImageView>(R.id.face).apply {
            setImageResource(image)
            contentDescription = if (name == null) null else this@MainActivity.findViewById<Button>(choice).text
        }
        findViewById<Button>(R.id.reset).visibility =
            if (name == null) View.GONE else View.VISIBLE
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString("name", submittedName)
        outState.putInt("choice", choice)
        super.onSaveInstanceState(outState)
    }
}
