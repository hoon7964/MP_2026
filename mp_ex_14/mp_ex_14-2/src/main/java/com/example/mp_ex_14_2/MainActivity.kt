package com.example.mp_ex_14_2

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private val client = OkHttpClient()
    private val apiKey = "API Key"
    private val city = "Seoul"
    lateinit var textViewWeather: TextView
    lateinit var buttonFetch : Button
    lateinit var editTextCity : EditText
    lateinit var imageViewWeatherIcon : ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        buttonFetch = findViewById(R.id.buttonFetch)
        textViewWeather= findViewById(R.id.textViewWeather)
        editTextCity= findViewById(R.id.editTextCity)
        imageViewWeatherIcon = findViewById(R.id.imageViewWeatherIcon)
        buttonFetch.setOnClickListener {
            val city = editTextCity.text.toString().trim()
            if (city.isNotEmpty()) {
                fetchWeather(city)
            } else {
                textViewWeather.text = "도시 이름을 입력하세요."
            }
        }
    }
    private fun fetchWeather(city: String) {
        val url = "https://api.openweathermap.org/data/2.5/weather?q=$city&appid=$apiKey&units=metric"
        val request = Request.Builder().url(url).build()        //HTTP 요청 객체 생성
        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                runOnUiThread {
                    textViewWeather.text = "날씨 정보를 가져오는 데 실패했습니다."
                }
            }
            override fun onResponse(call: Call, response: Response) {
                if (!response.isSuccessful) {
                    runOnUiThread {
                        textViewWeather.text = "도시 정보를 찾을 수 없습니다."
                        imageViewWeatherIcon.setImageDrawable(null)
                    }
                    return
                }
                response.body?.string()?.let {
                    val json = JSONObject(it)
                    val temp = json.getJSONObject("main").getDouble("temp")
                    val weather = json.getJSONArray("weather").getJSONObject(0)
                    val description = weather.getString("description")
                    val iconCode = weather.getString("icon")
                    val iconUrl = "https://openweathermap.org/img/wn/${iconCode}@2x.png"
                    val currentTime = SimpleDateFormat(
                        "yyyy-MM-dd HH:mm",
                        Locale.getDefault()
                    ).format(Date())
                    runOnUiThread {
                        textViewWeather.text = """
       $city 현재 온도: $temp°C
       날씨: $description
                            조회 시각: $currentTime
                            """.trimIndent()
                        Glide.with(this@MainActivity)
                            .load(iconUrl)
                            .into(imageViewWeatherIcon)
                    }
                }
            }
        })
    }
}