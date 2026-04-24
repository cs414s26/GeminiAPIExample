package com.example.geminiapiexample

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.collections.get

private const val TAG = "MainActivity"
class MainActivity : AppCompatActivity() {

    lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize progressBar
        progressBar = findViewById(R.id.progress_bar)

    }

    fun askGemini(view: View) {
        val promptWidget = findViewById<EditText>(R.id.prompt)
        if (promptWidget.text.isEmpty()) {
            Toast.makeText(this, "Prompt cannot be empty!", Toast.LENGTH_SHORT).show()
            return
        }

        promptWidget.hideKeyboard()

        // get the prompt text from the EditText
        val prompt = promptWidget.text.toString()

        // Initialize the Gemini Developer API backend service
        // Create a `GenerativeModel` instance with a model that supports your use case
        // To learn more about different models supported, visit https://firebase.google.com/docs/ai-logic/models
        val model = Firebase.ai(backend = GenerativeBackend.googleAI())
            .generativeModel("gemini-3.1-flash-lite-preview")


        val tvResponse = findViewById<TextView>(R.id.response)

        // show the progress bar
        progressBar.visibility = View.VISIBLE

        // Launch a coroutine on the Main (UI) thread
        // This is probably not the best approach as it uses Main thread
        CoroutineScope(Dispatchers.Main).launch {
            try {
                //Generates a response from the backend with the provided text represented
                val response = model.generateContent(prompt)
                val content = response.text.orEmpty()

                // hide the progress bar
                progressBar.visibility = View.GONE
                tvResponse.visibility = View.VISIBLE

                // Update UI
                tvResponse.text = content

                // Check to see if the content received is empty
                if (content == "") {
                    Log.w("GeminiAPI", "No content in the response.")
                    tvResponse.text = "No content in the response received."
                }

            } catch (e: Exception) {
                Log.e("GeminiAPI", "Error generating response", e)
                // Display error to user
                tvResponse.text = "Error generating response: ${e.message}"
            }
        }
    }

    fun View.hideKeyboard() {
        val inputMethodManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        inputMethodManager.hideSoftInputFromWindow(windowToken, 0)
    }
}