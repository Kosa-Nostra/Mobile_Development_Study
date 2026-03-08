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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.workouttracker.ui.theme.WorkoutTrackerTheme
class MainActivity : ComponentActivity() {
    // Тег, по которому мы будем фильтровать логи в Logcat
    private val TAG = "WorkoutLifecycle"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Логируем вызов метода onCreate
        Log.d(TAG, "MainActivity: onCreate called")

        setContent {
            WorkoutTrackerTheme {
                //сохранит текст при повороте экрана
                var workoutInput by rememberSaveable { mutableStateOf("") }
                var setsInput by rememberSaveable { mutableStateOf("") }

                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Поле ввода
                    OutlinedTextField(
                        value = workoutInput,
                        onValueChange = { workoutInput = it },
                        label = { Text("Название упражнения") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,      //когда печатаешь
                        unfocusedTextColor = Color.Black,   // когда поле не активно
                        focusedBorderColor = Color.Black,   // Цвет рамки при нажатии
                        unfocusedBorderColor = Color.Gray,  // Цвет рамки в обычном состоянии
                        focusedLabelColor = Color.DarkGray     // Цвет надписи сверху при нажатии
                    )

                    )
                    OutlinedTextField(
                        value = setsInput,
                        onValueChange = { setsInput = it },
                        label = { Text("Количество подходов") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.Black,
                            unfocusedTextColor = Color.Black,
                            focusedBorderColor = Color.Black,
                            unfocusedBorderColor = Color.Gray,
                            focusedLabelColor = Color.Black
                    )
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Button(onClick = {
                        val intent = Intent(this@MainActivity, SecondActivity::class.java)

                        intent.putExtra("user_input", workoutInput)
                        intent.putExtra("sets_count", setsInput)

                        startActivity(intent)
                    }) {
                        Text("Начать тренировку")
                    }
                }
            }
        }
    }
    override fun onStart() {
        super.onStart()
        Log.d(TAG, "MainActivity: onStart called") // Активность становится видимой
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "MainActivity: onResume called") // Активность готова к взаимодействию
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "MainActivity: onPause called") // Активность частично скрыта
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "MainActivity: onStop called") // Активность полностью скрыта
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "MainActivity: onDestroy called") // Активность уничтожается
    }
}