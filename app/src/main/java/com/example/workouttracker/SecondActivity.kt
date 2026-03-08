package com.example.workouttracker

import android.content.Intent // Чтобы работал переход между экранами
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.* // Для Column, Spacer и отступов
import androidx.compose.material3.* // Для Button и Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment // Чтобы центрировать кнопку
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.workouttracker.ui.theme.WorkoutTrackerTheme

class SecondActivity : ComponentActivity() {
    private val TAG = "WorkoutLifecycle"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        //Достаем текст из интента
        val receivedWorkout = intent.getStringExtra("user_input") ?: "Ничего не введено"
        val receivedSets = intent.getStringExtra("sets_count") ?: "0"

        setContent {
            WorkoutTrackerTheme {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = "Выполняем упражнение:")

                    // Отображаем полученный текст
                    Text(
                        text = receivedWorkout,
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Text(text = "Нужно выполнить подходов: $receivedSets")

                    Button(onClick = { finish() }) { //просто закрывает текущий экран
                        Text("Закончить")
                    }
                }
            }
        }
    }

    override fun onStart() { super.onStart(); Log.d(TAG, "SecondActivity: onStart called") }
    override fun onResume() { super.onResume(); Log.d(TAG, "SecondActivity: onResume called") }
    override fun onPause() { super.onPause(); Log.d(TAG, "SecondActivity: onPause called") }
    override fun onStop() { super.onStop(); Log.d(TAG, "SecondActivity: onStop called") }
    override fun onDestroy() { super.onDestroy(); Log.d(TAG, "SecondActivity: onDestroy called") }
}