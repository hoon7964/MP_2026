package com.example.mp_ex_14_4

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private val client = OkHttpClient()
    private val baseUrl = "http://192.168.0.2:8080/game/"   //Spring Boot 서버

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        val etNumber = findViewById<EditText>(R.id.etNumber)
        val btnStart = findViewById<Button>(R.id.btnStart)
        val btnGuess = findViewById<Button>(R.id.btnGuess)
        btnStart.setOnClickListener {
            val request = Request.Builder()
                .url(baseUrl + "start")
                .get()
                .build()
            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread {
                        tvStatus.text = "서버 연결 실패!"
                    }
                }
                override fun onResponse(call: Call, response: Response) {
                    val msg = response.body?.string()
                    runOnUiThread {
                        tvStatus.text = msg
                    }
                }
            })
        }
        btnGuess.setOnClickListener {
            val numberText = etNumber.text.toString()
            if (numberText.isEmpty()) {
                Toast.makeText(this, "숫자를 입력하세요!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val request = Request.Builder()
                .url(baseUrl + "guess?number=$numberText")
                .get()
                .build()
            client.newCall(request).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    runOnUiThread {
                        tvStatus.text = "서버 연결 실패!"
                    }
                }
                override fun onResponse(call: Call, response: Response) {
                    val json = response.body?.string()
                    val obj = JSONObject(json)
                    val msg = obj.getString("message")
                    val attempts = obj.getInt("attempts")
                    val correct = obj.getBoolean("correct")
                    runOnUiThread {
                        tvStatus.text = "결과: $msg (${attempts}회 시도)"
                        if (correct) { Toast.makeText(this@MainActivity, "정답입니다!",
                            Toast.LENGTH_LONG).show()
                        }
                    }
                }
            })
        }
    }
}