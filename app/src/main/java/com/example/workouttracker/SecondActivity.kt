package com.example.workouttracker // Не забудь проверить свой пакет!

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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.workouttracker.ui.theme.WorkoutTrackerTheme

class SecondActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val currentWorkout = intent.getStringExtra("current_workout") ?: ""
        val currentSets = intent.getStringExtra("current_sets") ?: ""

        setContent {
            WorkoutTrackerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var editWorkout by rememberSaveable { mutableStateOf(currentWorkout) }
                    var editSets by rememberSaveable { mutableStateOf(currentSets) }

                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // 1. ЛОКАЛИЗАЦИЯ: Заголовок экрана
                        Text(
                            text = stringResource(id = R.string.edit_title),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        // 2. ЛОКАЛИЗАЦИЯ: Подсказки для полей ввода
                        OutlinedTextField(
                            value = editWorkout,
                            onValueChange = { editWorkout = it },
                            label = { Text(stringResource(id = R.string.hint_workout_name)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = editSets,
                            onValueChange = { editSets = it },
                            label = { Text(stringResource(id = R.string.hint_sets)) },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(onClick = {
                            val resultIntent = Intent().apply {
                                putExtra("updated_workout", editWorkout)
                                putExtra("updated_sets", editSets)
                            }
                            setResult(Activity.RESULT_OK, resultIntent)
                            finish()
                        }) {
                            // 3. ЛОКАЛИЗАЦИЯ: Текст кнопки сохранения
                            Text(stringResource(id = R.string.btn_save))
                        }
                    }
                }
            }
        }
    }
}