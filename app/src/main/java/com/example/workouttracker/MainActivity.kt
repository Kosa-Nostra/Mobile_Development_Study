package com.example.workouttracker

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

    //BOUND SERVICE
    private var isBound by mutableStateOf(false)
    private var timerService: WorkoutTimerService? = null

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(className: ComponentName, service: IBinder) {
            val binder = service as WorkoutTimerService.LocalBinder
            timerService = binder.getService()
            isBound = true
        }

        override fun onServiceDisconnected(arg0: ComponentName) {
            isBound = false
            timerService = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            //запрос разрешения
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { isGranted ->
                }
                LaunchedEffect(Unit) {
                    permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            val sharedPref = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            val systemTheme = isSystemInDarkTheme()
            var isDarkTheme by remember { mutableStateOf(sharedPref.getBoolean("dark_theme", systemTheme)) }

            WorkoutTrackerTheme(darkTheme = isDarkTheme) {

                var workoutName by rememberSaveable { mutableStateOf("Отжимания") }
                var setsCount by rememberSaveable { mutableStateOf("3") }
                
                var exercises by remember { mutableStateOf<List<Exercise>>(emptyList()) }
                var isLoading by remember { mutableStateOf(true) }
                var errorMessage by remember { mutableStateOf<String?>(null) }

                LaunchedEffect(Unit) {
                    try {
                        val response = RetrofitClient.apiService.getExercises()
                        exercises = response.quotes
                        errorMessage = null
                    } catch (e: Exception) {
                        errorMessage = "Error: ${e.localizedMessage}"
                    } finally {
                        isLoading = false
                    }
                }

                val editWorkoutLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.StartActivityForResult()
                ) { result ->
                    if (result.resultCode == android.app.Activity.RESULT_OK) {
                        result.data?.getStringExtra("updated_workout")?.let { workoutName = it }
                        result.data?.getStringExtra("updated_sets")?.let { setsCount = it }
                    }
                }

                val timeSeconds = if (isBound) timerService?.timeSeconds?.value ?: 0 else 0
                val minutes = timeSeconds / 60
                val seconds = timeSeconds % 60
                val timeString = String.format("%02d:%02d", minutes, seconds)

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.Top,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Список цитат",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            if (isLoading) {
                                Column(
                                    modifier = Modifier.align(Alignment.Center),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator()
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text("Loading...")
                                }
                            } else if (errorMessage != null) {
                                Text(
                                    text = errorMessage!!,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            } else if (exercises.isEmpty()) {
                                Text(
                                    text = "No quotes found.",
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(exercises) { exercise ->
                                        Card(
                                            modifier = Modifier.fillMaxWidth(),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                        ) {
                                            ListItem(
                                                headlineContent = { Text(exercise.quote) },
                                                supportingContent = { Text("Автор: ${exercise.author}") },
                                                leadingContent = { Text("#${exercise.id}") }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 16.dp)
                        ) {
                            Text(text = stringResource(id = R.string.dark_mode), style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.width(16.dp))
                            Switch(
                                checked = isDarkTheme,
                                onCheckedChange = { isChecked ->
                                    isDarkTheme = isChecked
                                    sharedPref.edit().putBoolean("dark_theme", isChecked).apply()
                                }
                            )
                        }

                        Text(text = "Время тренировки", style = MaterialTheme.typography.titleLarge)
                        Text(text = timeString, style = MaterialTheme.typography.displayLarge)

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Button(onClick = {
                                val intent = Intent(context, WorkoutTimerService::class.java)
                                context.startService(intent)
                                context.bindService(intent, connection, Context.BIND_AUTO_CREATE)
                            }) {
                                Text("Старт")
                            }

                            Button(
                                onClick = {
                                    if (isBound) {
                                        context.unbindService(connection)
                                        isBound = false
                                    }
                                    val intent = Intent(context, WorkoutTimerService::class.java)
                                    context.stopService(intent)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                            ) {
                                Text("Стоп")
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(text = "Упражнение: $workoutName", style = MaterialTheme.typography.bodyLarge)
                        Text(text = "Подходов: $setsCount", style = MaterialTheme.typography.bodyLarge)

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(onClick = {
                            val intent = Intent(context, SecondActivity::class.java).apply {
                                putExtra("current_workout", workoutName)
                                putExtra("current_sets", setsCount)
                            }
                            editWorkoutLauncher.launch(intent)
                            (context as? Activity)?.overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left)
                        }) {
                            Text(stringResource(id = R.string.btn_edit))
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            unbindService(connection)
            isBound = false
        }
    }
}
