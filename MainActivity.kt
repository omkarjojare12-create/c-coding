package com.example.cppapp

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import java.io.*

class MainActivity : AppCompatActivity() {

    lateinit var codeEditor: EditText
    lateinit var runButton: Button
    lateinit var outputBox: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        codeEditor = findViewById(R.id.codeEditor)
        runButton = findViewById(R.id.runButton)
        outputBox = findViewById(R.id.outputBox)

        runButton.setOnClickListener {
            runCppCode(codeEditor.text.toString())
        }
    }

    private fun runCppCode(code: String) {
        try {
            // Save code to a temporary file
            val file = File(filesDir, "temp.cpp")
            file.writeText(code)

            // Compile using NDK / Termux (example using command line)
            val compile = ProcessBuilder("/data/data/com.termux/files/usr/bin/g++",
                file.absolutePath, "-o", "${filesDir}/temp").start()
            compile.waitFor()

            val compileError = compile.errorStream.bufferedReader().readText()
            if (compileError.isNotEmpty()) {
                outputBox.text = "Compilation Error:\n$compileError"
                return
            }

            // Run compiled program
            val runProcess = ProcessBuilder("${filesDir}/temp").start()
            runProcess.waitFor()

            val runOutput = runProcess.inputStream.bufferedReader().readText()
            val runError = runProcess.errorStream.bufferedReader().readText()

            if (runError.isNotEmpty()) {
                outputBox.text = "Runtime Error:\n$runError"
            } else {
                outputBox.text = runOutput
            }

        } catch (e: Exception) {
            outputBox.text = "Error: ${e.message}"
        }
    }
}
