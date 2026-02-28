package com.example.workouttracker // Проверь, чтобы тут был твой пакет!

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.workouttracker.ui.theme.WorkoutTrackerTheme

class SecondActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Письмо от Главного экрана
        val currentWorkout = intent.getStringExtra("current_workout") ?: ""
        val currentSets = intent.getStringExtra("current_sets") ?: ""

        setContent {
            WorkoutTrackerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // 2. Кладем старые данные в поля ввода, чтобы юзер их видел и мог менять
                    var editWorkout by rememberSaveable { mutableStateOf(currentWorkout) }
                    var editSets by rememberSaveable { mutableStateOf(currentSets) }

                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "Редактирование", style = MaterialTheme.typography.headlineMedium)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Поля ввода
                        OutlinedTextField(
                            value = editWorkout,
                            onValueChange = { editWorkout = it },
                            label = { Text("Название упражнения") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = editSets,
                            onValueChange = { editSets = it },
                            label = { Text("Количество подходов") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        //Кнопка возврата результата (Механизм обратной передачи)
                        Button(onClick = {
                            // пустой интент
                            val resultIntent = Intent().apply {
                                putExtra("updated_workout", editWorkout)
                                putExtra("updated_sets", editSets)
                            }
                            //статус RESULT_OK и прикрепляем конверт
                            setResult(Activity.RESULT_OK, resultIntent)

                            finish()
                        }) {
                            Text("Сохранить изменения")
                        }
                    }
                }
            }
        }
    }
}