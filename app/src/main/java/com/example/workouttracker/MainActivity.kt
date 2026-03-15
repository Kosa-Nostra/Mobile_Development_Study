package com.example.workouttracker

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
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
            val context = LocalContext.current
            val sharedPref = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            val systemTheme = isSystemInDarkTheme() // Узнаем, какая тема стоит в телефоне по умолчанию

            // Создаем переменную состояния темы
            var isDarkTheme by remember {
                mutableStateOf(sharedPref.getBoolean("dark_theme", systemTheme))
            }

            // Передаем нашу переменную прямо в приложение
            WorkoutTrackerTheme(darkTheme = isDarkTheme) {

                var workoutName by rememberSaveable { mutableStateOf("Отжимания") }
                var setsCount by rememberSaveable { mutableStateOf("3") }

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
                        // 2. ПЕРЕКЛЮЧАТЕЛЬ ТЕМЫ
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 24.dp)
                        ) {
                            Text(text = stringResource(id = R.string.dark_mode), style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.width(16.dp))
                            Switch(
                                checked = isDarkTheme,
                                onCheckedChange = { isChecked ->
                                    isDarkTheme = isChecked // Меняем тему
                                    // Сохраняем выбор
                                    sharedPref.edit().putBoolean("dark_theme", isChecked).apply()
                                }
                            )
                        }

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
                            Text(stringResource(id = R.string.btn_share))
                        }
                    }
                }
            }
        }
    }
}