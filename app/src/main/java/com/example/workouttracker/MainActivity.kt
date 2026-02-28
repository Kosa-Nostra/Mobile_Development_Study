package com.example.workouttracker

import android.content.Intent // Чтобы работал переход между экранами
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.* // Для Column, Spacer и отступов
import androidx.compose.material3.* // Для Button и Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment // Чтобы центрировать кнопку
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.workouttracker.ui.theme.WorkoutTrackerTheme
class MainActivity : ComponentActivity() {
    // Тег Logcat
    private val TAG = "WorkoutLifecycle"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "MainActivity: onCreate called")

        setContent {
            WorkoutTrackerTheme {
                // Текущие данные тренировки (по умолчанию)
                var workoutName by rememberSaveable { mutableStateOf("Отжимания") }
                var setsCount by rememberSaveable { mutableStateOf("3") }

                // Получаем контекст (нужен для интентов)
                val context = LocalContext.current

                //механизм обратной передачи данных
                //создаем "Лаунчер", который ждет RESULT_OK от второго экрана
                val editWorkoutLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == android.app.Activity.RESULT_OK) {
                        // Если всё ок, достаем обновленные данные и меняем переменные
                        val data = result.data
                        data?.getStringExtra("updated_workout")?.let { workoutName = it }
                        data?.getStringExtra("updated_sets")?.let { setsCount = it }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Моя тренировка", style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Показываем текущие данные
                        Text(text = "Упражнение: $workoutName", style = MaterialTheme.typography.bodyLarge)
                        Text(text = "Подходов: $setsCount", style = MaterialTheme.typography.bodyLarge)

                        Spacer(modifier = Modifier.height(32.dp))
                        //явный интент
                        Button(onClick = {
                            val intent = Intent(context, SecondActivity::class.java).apply {
                                putExtra("current_workout", workoutName)
                                putExtra("current_sets", setsCount)
                            }
                            // Запускаем через Лаунчер
                            editWorkoutLauncher.launch(intent)
                        }) {
                            Text("Редактировать")
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // 3. Кнопка для отправки(неявный)
                        Button(onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Я делаю $workoutName, количество подходов: $setsCount!")
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Поделиться")
                            context.startActivity(shareIntent)
                        }) {
                            Text("Поделиться с друзьями")
                        }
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