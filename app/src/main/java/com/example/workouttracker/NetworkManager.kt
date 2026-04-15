package com.example.workouttracker

import android.util.Log
import okhttp3.*
import org.json.JSONObject
import java.io.IOException

class NetworkManager {
    private val client = OkHttpClient()

    fun fetchQuote(onResult: (String) -> Unit) {
        val request = Request.Builder()
            .url("https://dummyjson.com/quotes/random")
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                Log.e("API_DEBUG", "Error: ${e.message}")
                onResult("Failed to fetch")
            }

            override fun onResponse(call: Call, response: Response) {
                response.use {
                    if (!response.isSuccessful) {
                        Log.e("API_DEBUG", "Error: ${response.code}")
                        onResult("Error: ${response.code}")
                        return
                    }

                    val body = response.body?.string()
                    if (body != null) {
                        try {
                            val json = JSONObject(body)
                            val quoteText = json.getString("quote")
                            val author = json.optString("author", "Unknown")
                            onResult("\"$quoteText\" - $author")
                        } catch (e: Exception) {
                            Log.e("API_DEBUG", "Parsing error: ${e.message}")
                            onResult("Parsing error")
                        }
                    } else {
                        onResult("Empty response")
                    }
                }
            }
        })
    }
}
