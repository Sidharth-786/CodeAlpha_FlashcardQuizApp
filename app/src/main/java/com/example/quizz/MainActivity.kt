package com.example.quizz

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.*
import android.view.View
import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken


class MainActivity : AppCompatActivity() {
    private lateinit var tvQuestion: TextView
    private lateinit var tvAnswer: TextView

    private lateinit var btnShowAnswer: Button
    private lateinit var btnPrevious: Button
    private lateinit var btnNext: Button

    private lateinit var btnAdd: Button
    private lateinit var btnEdit: Button

    private var currentIndex = 0

    private var editingIndex = -1

    private val flashcards = mutableListOf(
        card(
            "What is Kotlin?",
            "A programming language"
        ),
        card(
            "What is Android?",
            "A mobile operating system"
        ),
        card(
            "What is JVM?",
            "Java Virtual Machine"
        )
    )

    private lateinit var btnDelete: Button

    private val addCardLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {

                val question =
                    result.data?.getStringExtra("question")

                val answer =
                    result.data?.getStringExtra("answer")

                if (
                    !question.isNullOrBlank() &&
                    !answer.isNullOrBlank()
                ) {

                    val isEdit =
                        result.data?.getBooleanExtra(
                            "isEdit",
                            false
                        ) ?: false

                    if (isEdit) {

                        flashcards[editingIndex].question =
                            question

                        flashcards[editingIndex].answer =
                            answer

                        currentIndex = editingIndex
                        saveCards()

                    } else {

                        flashcards.add(
                            card(question, answer)
                        )

                        currentIndex = flashcards.size - 1
                        saveCards()
                    }

                    displayCard()
                }
            }
        }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        tvQuestion = findViewById(R.id.tvQuestion)
        tvAnswer = findViewById(R.id.tvAnswer)

        btnShowAnswer = findViewById(R.id.btnShowAnswer)
        btnPrevious = findViewById(R.id.btnPrevious)
        btnNext = findViewById(R.id.btnNext)

        btnAdd = findViewById(R.id.btnAdd)
        btnEdit = findViewById(R.id.btnEdit)
        btnDelete = findViewById(R.id.btnDelete)

        loadCards()
        displayCard()

        btnShowAnswer.setOnClickListener {
            tvAnswer.text = flashcards[currentIndex].answer
            tvAnswer.visibility = View.VISIBLE
        }

        btnNext.setOnClickListener {

            if (currentIndex < flashcards.size - 1) {

                currentIndex++

                displayCard()
            }
        }

        btnPrevious.setOnClickListener {

            if (currentIndex > 0) {

                currentIndex--

                displayCard()
            }
        }

        btnDelete.setOnClickListener {

            if (flashcards.isNotEmpty()) {

                flashcards.removeAt(currentIndex)
                saveCards()

                if (currentIndex >= flashcards.size && currentIndex > 0) {
                    currentIndex--
                }

                if (flashcards.isNotEmpty()) {
                    displayCard()
                } else {
                    tvQuestion.text = "No flashcards available"
                    tvAnswer.visibility = View.INVISIBLE
                }
            }
        }

        btnAdd.setOnClickListener {

            val intent =
                Intent(this, Add::class.java)

            addCardLauncher.launch(intent)
        }
        btnEdit.setOnClickListener {
            editingIndex = currentIndex

            val intent = Intent(this, Add::class.java)

            intent.putExtra("question", flashcards[currentIndex].question)

            intent.putExtra("answer", flashcards[currentIndex].answer)

            intent.putExtra("isEdit", true)

            addCardLauncher.launch(intent)
        }

    }

    private fun displayCard() {

        tvQuestion.text =
            flashcards[currentIndex].question

        tvAnswer.visibility = View.INVISIBLE
    }

    private fun saveCards() {

        val sharedPreferences =
            getSharedPreferences(
                "Flashcards",
                MODE_PRIVATE
            )

        val editor =
            sharedPreferences.edit()

        val gson = Gson()

        val json =
            gson.toJson(flashcards)

        editor.putString(
            "cards",
            json
        )

        editor.apply()
    }

    private fun loadCards() {

        val sharedPreferences =
            getSharedPreferences(
                "Flashcards",
                MODE_PRIVATE
            )

        val json =
            sharedPreferences.getString(
                "cards",
                null
            )

        if (json != null) {

            val gson = Gson()

            val type =
                object : TypeToken<MutableList<card>>() {}.type

            flashcards.clear()

            flashcards.addAll(
                gson.fromJson(
                    json,
                    type
                )
            )
        }
    }
}