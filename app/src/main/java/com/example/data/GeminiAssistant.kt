package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiAssistant {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun chatWithGemini(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
            return@withContext "الرجاء إضافة مفتاح API للـ Gemini الخاص بك في لوحة الأسرار (Secrets Panel) لتشغيل مساعد القنوات والترددات الذكي بالكامل."
        }

        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"
        
        try {
            val jsonRequest = JSONObject()
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            val partsArray = JSONArray()
            val partObj = JSONObject()
            
            partObj.put("text", prompt)
            partsArray.put(partObj)
            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            jsonRequest.put("contents", contentsArray)

            // Add system instructions to act as a Satellite and TV expert in Arabic
            val systemInstruction = JSONObject()
            val systemParts = JSONArray()
            val systemPart = JSONObject()
            systemPart.put(
                "text", 
                "أنت مساعد ترددات القنوات الفضائية الذكي. تساعد المستخدمين في معرفة ترددات القنوات الفضائية لجميع الأقمار الصناعية (نايل سات، الأوروبي هوت بيرد، أسترا، عربسات وغيرهم). تجيب باللغة العربية بأسلوب راقٍ، مرتب بوضوح، مع استخدام جداول أو نقاط لتسهيل الرؤية. كما توفر حلولاً لمشاكل استقبال الإشارة وتوجيه أطباق الدش."
            )
            systemParts.put(systemPart)
            systemInstruction.put("parts", systemParts)
            jsonRequest.put("systemInstruction", systemInstruction)

            val body = jsonRequest.toString().toRequestBody("application/json".toMediaType())
            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext "حدث خطأ أثناء التواصل مع سيرفر الذكاء الاصطناعي: رمز ${response.code}"
            }

            val responseBodyString = response.body?.string() ?: return@withContext "استجابة فارغة من خادم الذكاء الاصطناعي."
            val responseJson = JSONObject(responseBodyString)
            val candidates = responseJson.optJSONArray("candidates")
            if (candidates != null && candidates.length() > 0) {
                val firstCandidate = candidates.getJSONObject(0)
                val content = firstCandidate.optJSONObject("content")
                if (content != null) {
                    val parts = content.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text", "لم نتمكن من استخلاص النص.")
                    }
                }
            }
            "لم نتمكن من تحليل استجابة المساعد الذكي بالشكل الصحيح."
        } catch (e: Exception) {
            Log.e("GeminiAssistant", "Chat request failed", e)
            "فشل الاتصال بمساعد القنوات الذكي: ${e.localizedMessage ?: "خطأ غير معروف في الاتصال بالشبكة."}"
        }
    }
}
