package com.example.workouttracker

import retrofit2.http.GET

interface ApiService {
    @GET("quotes")
    suspend fun getExercises(): QuoteResponse
}
