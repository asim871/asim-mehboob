package com.example.network

import android.util.Log
import com.example.BuildConfig
import com.example.data.KbcQuestion
import com.example.data.QuestionBank
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val levelTopics = mapOf(
        1 to "پاکستان کی بنیادی معلومات، دریا یا قومی نشانات",
        2 to "پاکستان کے بڑے شہر یا مشہور مقامات",
        3 to "عام سائنس یا ہمارے روزمرہ معلوماتی حقائق",
        4 to "اسلامی معلومات یا اسلامی تاریخ کے اہم واقعات",
        5 to "کھیلوں کی معلوماتی تاریخ اور سنسنی خیز ریکارڈز",
        6 to "مشهور اردو ادب، ادیب اور شعراء",
        7 to "عالمی جغرافیہ، مشہور جزائر اور براعظم",
        8 to "انسانی جسم، حیاتیات اور طبی سائنسی دریافتیں",
        9 to "تاریخ پاکستان، آزادی کی جدوجہد اور اہم تحریکیں",
        10 to "نظامِ شمسی، فلکیات اور خلائی سفر کے معجزات",
        11 to "عالمی تاریخ، مشہور جنگیں اور امن کے معاہدے",
        12 to "جدید ٹیکنالوجی، کمپیوٹر، انٹرنیٹ اور ایجادات",
        13 to "عالمی ادب، مشہور کتابیں اور نوبل انعامات یافتہ شخصیات",
        14 to "مشہور عالمی رہنما، ایجادات اور سائنسی سنگِ میل",
        15 to "مقدس اور تاریخی مساجد، عمارتیں یا قدیم ترین تہذیبیں"
    )

    suspend fun generateKbcQuestion(level: Int): KbcQuestion = withContext(Dispatchers.IO) {
        val apiKey = try {
            BuildConfig.GEMINI_API_KEY
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "Gemini API key is missing or is placeholder. Using curated offline question bank.")
            return@withContext QuestionBank.getOfflineQuestion(level)
        }

        val prize = QuestionBank.levelPrizes.getOrNull(level - 1) ?: "Rs. 1,000"
        val timer = QuestionBank.getTimerForLevel(level)
        val topic = levelTopics[level] ?: "عمومی معلومات اور جنرل نالج"

        val prompt = """
            صرف ایک مستند اردو جنرل نالج سوال تیار کریں برائے کون بنے گا کروڑپتی (KBC) گیم۔
            موضوع: $topic
            سختی کا درجہ (Difficulty level): ${if (level <= 5) "آسان" else if (level <= 10) "درمیانہ" else "مشکل ترین"} (لیول $level کے مطابق).
            
            مندرجہ ذیل JSON فارمیٹ میں جواب دیں اور کچھ اور مت لکھیں، زبردستی مارک ڈاؤن (```json) مت شامل کریں، صرف براہ راست خالص اور درست JSON ٹیکسٹ واپس کریں۔
            {
              "questionText": "سوال اردو میں (ضرور آخر میں سوالیہ نشان ہو)",
              "optionA": "پہلا آپشن (اردو میں)",
              "optionB": "دوسرا آپشن (اردو میں)",
              "optionC": "تیسرا آپشن (اردو میں)",
              "optionD": "چوتھا آپشن (اردو میں)",
              "correctAnswer": "A یا B یا C یا D (صرف ایک انگریزی حرف جو درست ترین جواب کا آپشن ہو)",
              "explanation": "اس جواب کی مختصر مگر دلچسپ وضاحت اردو میں (زیادہ سے زیادہ دو جملے)"
            }
        """.trimIndent()

        val jsonRequest = JSONObject()
        val contentsArray = org.json.JSONArray()
        val partsArray = org.json.JSONArray()
        val textObject = JSONObject().put("text", prompt)
        partsArray.put(textObject)
        contentsArray.put(JSONObject().put("parts", partsArray))
        jsonRequest.put("contents", contentsArray)

        // Add json formatting request config
        val generationConfig = JSONObject()
        generationConfig.put("responseMimeType", "application/json")
        generationConfig.put("temperature", 0.7)
        jsonRequest.put("generationConfig", generationConfig)

        val requestBody = jsonRequest.toString().toRequestBody("application/json".toMediaType())

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .header("Content-Type", "application/json")
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e(TAG, "Unsuccessful response from Gemini: ${response.code} ${response.message}")
                    return@withContext QuestionBank.getOfflineQuestion(level)
                }

                val bodyStr = response.body?.string() ?: return@withContext QuestionBank.getOfflineQuestion(level)
                val responseJson = JSONObject(bodyStr)
                val candidates = responseJson.getJSONArray("candidates")
                if (candidates.length() == 0) return@withContext QuestionBank.getOfflineQuestion(level)
                
                val partText = candidates.getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                val parsedJson = JSONObject(partText.trim())
                
                KbcQuestion(
                    level = level,
                    questionText = parsedJson.optString("questionText", "سوال لوڈ کرنے میں غلطی ہوئی؟"),
                    optionA = parsedJson.optString("optionA", "آپشن الف"),
                    optionB = parsedJson.optString("optionB", "آپشن ب"),
                    optionC = parsedJson.optString("optionC", "آپشن ج"),
                    optionD = parsedJson.optString("optionD", "آپشن د"),
                    correctAnswer = parsedJson.optString("correctAnswer", "C").trim().uppercase(),
                    explanation = parsedJson.optString("explanation", "وضاحت فی الحال دستیاب نہیں ہے۔"),
                    prizeAmount = prize,
                    timerSeconds = timer
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed calling Gemini API, falling back to offline", e)
            QuestionBank.getOfflineQuestion(level)
        }
    }
}
