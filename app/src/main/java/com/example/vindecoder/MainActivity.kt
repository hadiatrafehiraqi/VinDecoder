package com.example.vindecoder

import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {

    private lateinit var vinInput: EditText
    private lateinit var decodeButton: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var errorText: TextView
    private lateinit var resultText: TextView

    // نگاشت فیلدهای دریافتی از API به برچسب فارسی
    private val fieldLabels = linkedMapOf(
        "Make" to "نام شرکت سازنده",
        "Model" to "مدل",
        "ModelYear" to "سال ساخت",
        "Manufacturer" to "تولیدکننده",
        "PlantCountry" to "کشور ساخت",
        "VehicleType" to "نوع خودرو",
        "BodyClass" to "نوع بدنه",
        "EngineCylinders" to "تعداد سیلندر موتور",
        "FuelTypePrimary" to "نوع سوخت",
        "DriveType" to "نوع سیستم محرک",
        "Trim" to "تیپ / تریم",
        "PlantCity" to "شهر تولید"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        vinInput = findViewById(R.id.vinInput)
        decodeButton = findViewById(R.id.decodeButton)
        progressBar = findViewById(R.id.progressBar)
        errorText = findViewById(R.id.errorText)
        resultText = findViewById(R.id.resultText)
        resultText.movementMethod = ScrollingMovementMethod()

        decodeButton.setOnClickListener {
            val vin = vinInput.text.toString().trim().uppercase()
            hideError()

            if (vin.length < 11) {
                showError("شماره شاسی باید حداقل ۱۱ کاراکتر باشد.")
                return@setOnClickListener
            }
            decodeVin(vin)
        }
    }

    private fun decodeVin(vin: String) {
        progressBar.visibility = View.VISIBLE
        resultText.text = ""
        decodeButton.isEnabled = false

        lifecycleScope.launch {
            try {
                val json = withContext(Dispatchers.IO) { fetchVinData(vin) }
                val results = json.optJSONArray("Results")
                val record = if (results != null && results.length() > 0) results.getJSONObject(0) else null

                progressBar.visibility = View.GONE
                decodeButton.isEnabled = true

                if (record == null) {
                    showError("اطلاعاتی برای این شماره شاسی یافت نشد.")
                    return@launch
                }

                val sb = StringBuilder()
                for ((key, label) in fieldLabels) {
                    val value = record.optString(key, "")
                    if (value.isNotBlank()) {
                        sb.append(label).append(": ").append(value).append("\n\n")
                    }
                }

                if (sb.isEmpty()) {
                    showError("مشخصات کاملی برای این شماره شاسی در پایگاه داده یافت نشد. ممکن است این خودرو مونتاژی منطقه‌ای باشد.")
                } else {
                    resultText.text = sb.toString()
                }

            } catch (e: Exception) {
                progressBar.visibility = View.GONE
                decodeButton.isEnabled = true
                showError("خطا در دریافت اطلاعات. اتصال اینترنت خود را بررسی کنید.")
            }
        }
    }

    private fun fetchVinData(vin: String): JSONObject {
        val encodedVin = URLEncoder.encode(vin, "UTF-8")
        val url = URL("https://vpic.nhtsa.dot.gov/api/vehicles/decodevaluesextended/$encodedVin?format=json")
        val connection = url.openConnection() as HttpURLConnection
        connection.requestMethod = "GET"
        connection.connectTimeout = 15000
        connection.readTimeout = 15000

        return try {
            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = connection.inputStream.bufferedReader().use { it.readText() }
                JSONObject(response)
            } else {
                throw Exception("HTTP $responseCode")
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun showError(message: String) {
        errorText.text = message
        errorText.visibility = View.VISIBLE
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun hideError() {
        errorText.visibility = View.GONE
    }
}
