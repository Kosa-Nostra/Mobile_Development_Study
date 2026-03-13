package com.example.workouttracker // Убедись, что тут твой пакет!

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.workouttracker.ui.theme.WorkoutTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WorkoutTrackerTheme {
                var workoutName by rememberSaveable { mutableStateOf("Отжимания") }
                var setsCount by rememberSaveable { mutableStateOf("3") }

                val context = LocalContext.current

                val editWorkoutLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == android.app.Activity.RESULT_OK) {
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
                        // 1 ЛОКАЛИЗАЦИЯ: Берем заголовок из strings
                        Text(
                            text = stringResource(id = R.string.workout_title),
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Text(text = "Упражнение: $workoutName", style = MaterialTheme.typography.bodyLarge)
                        Text(text = "Подходов: $setsCount", style = MaterialTheme.typography.bodyLarge)

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(onClick = {
                            val intent = Intent(context, SecondActivity::class.java).apply {
                                putExtra("current_workout", workoutName)
                                putExtra("current_sets", setsCount)
                            }
                            editWorkoutLauncher.launch(intent)
                        }) {
                            // 2 ЛОКАЛИЗАЦИЯ: Берем текст кнопки редактирования
                            Text(stringResource(id = R.string.btn_edit))
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, "Я делаю $workoutName, количество подходов: $setsCount! Погнали со мной!")
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "Поделиться")
                            context.startActivity(shareIntent)
                        }) {
                            // 3 ЛОКАЛИЗАЦИЯ: Берем текст кнопки "Поделиться"
                            Text(stringResource(id = R.string.btn_share))
                        }
                    }
                }
            }
        }
    }
}