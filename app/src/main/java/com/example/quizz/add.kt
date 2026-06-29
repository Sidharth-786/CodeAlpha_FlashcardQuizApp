package com.example.quizz

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import android.widget.*
import android.content.Intent


class Add : AppCompatActivity(){
    private lateinit var etQuestion: EditText
    private lateinit var etAnswer: EditText
    private lateinit var btnSave: Button
    override fun onCreate(savedInstanceState: Bundle?){
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.addeditcard)
        etQuestion = findViewById(R.id.etQuestion)
        etAnswer = findViewById(R.id.etAnswer)
        btnSave = findViewById(R.id.btnsave)
        val question = intent.getStringExtra("question")

        val answer = intent.getStringExtra("answer")

        val isEdit = intent.getBooleanExtra("isEdit", false)
        if (isEdit) {

            etQuestion.setText(question)

            etAnswer.setText(answer)

            btnSave.text = "UPDATE"
        }
        btnSave.setOnClickListener {

            val question = etQuestion.text.toString()
            val answer = etAnswer.text.toString()

            val resultIntent = Intent()

            resultIntent.putExtra("question", question)
            resultIntent.putExtra("answer", answer)

            resultIntent.putExtra("isEdit", isEdit)

            setResult(RESULT_OK, resultIntent)

            finish()
        }
    }
    }
