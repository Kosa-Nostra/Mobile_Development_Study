package com.example.workouttracker

data class QuoteResponse(
    val quotes: List<Exercise>
)

data class Exercise(
    val id: Int,
    val quote: String,
    val author: String
)
