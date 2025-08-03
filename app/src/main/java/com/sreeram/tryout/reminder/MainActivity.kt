package com.sreeram.tryout.reminder

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sreeram.tryout.reminder.domain.model.Reminder
import com.sreeram.tryout.reminder.presentation.AlarmUtils
import com.sreeram.tryout.reminder.presentation.ui.MainViewModel
import com.sreeram.tryout.reminder.presentation.ui.theme.ReminderTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ReminderTheme {
                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {
                    val viewModel = hiltViewModel<MainViewModel>()
                    MainScreen(
                        viewModel
                    )
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun MainScreen(
        viewModel: MainViewModel
    ) {

        val context = LocalContext.current
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(uiState.data) {
            Log.d("ReminderList", "Reminders: ${uiState.data}")
        }
        var isTimePickerVisible by remember { mutableStateOf(false) }
        val timePickerState = rememberTimePickerState()

        val format = remember{
            SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
        }

        var timeInMillis by remember {
            mutableLongStateOf(0L)
        }

        if (isTimePickerVisible){
            Dialog(
                onDismissRequest = {
                    isTimePickerVisible = isTimePickerVisible.not()
                }
            ) {
                Column {
                    TimePicker(
                        state = timePickerState
                    )
                    Row {
                        Button(
                            onClick = {
                                isTimePickerVisible = isTimePickerVisible.not()
                            }
                        ) {
                            Text("Cancel")
                        }

                        Button(
                            onClick = {
                                val calendar = Calendar.getInstance().apply {
                                    set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                                    set(Calendar.MINUTE, timePickerState.minute)
                                }
                                timeInMillis = calendar.timeInMillis
                                isTimePickerVisible = isTimePickerVisible.not()
                            }
                        ) {
                            Text("Confirm")
                        }
                    }
                }
            }
        }

        val sheetState = rememberModalBottomSheetState()
        val scope = rememberCoroutineScope()
        var showBottomSheet by remember { mutableStateOf(false) }

        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = {
                    showBottomSheet = false
                },
                sheetState = sheetState,
            ) {
                Form(
                    time = format.format(timeInMillis),
                    onTimeClicked = {
                        isTimePickerVisible = true
                    }
                ) {name, dosage, isChecked ->
                    // Handle save action
                    val reminder = Reminder(
                        name = name,
                        dosage = dosage,
                        timeInMillis = timeInMillis,
                        isRepeat = isChecked,
                        isTaken = false
                    )
                    viewModel.insertReminder(reminder)
                    if(reminder.isRepeat){
                        AlarmUtils.setupPeriodicAlarm(context, reminder)
                    }else{
                        AlarmUtils.setupAlarm(context, reminder)
                    }

                    scope.launch {
                        sheetState.hide()
                    }.invokeOnCompletion{
                        if (!sheetState.isVisible) {
                            showBottomSheet = false
                        }
                    }
                }
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text("Reminder")
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                showBottomSheet = true
                            }
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Reminder")
                        }
                    }
                )
            }
        ) { innerPadding ->
            if (uiState.data.isEmpty()){
                Box(modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                    contentAlignment = Alignment.Center) {
                    Text("No reminders found")
                }
            }

            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            ) {
                items(uiState.data){
                    Card(
                        modifier = Modifier
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                            ) {
                                Text(it.name)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(it.dosage)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(format.format(it.timeInMillis))
                            }

                            if (it.isRepeat){
                                IconButton(
                                    onClick = {
                                        AlarmUtils.cancelAlarm(context, it)
                                        viewModel.updateReminder(it.copy(isTaken = true, isRepeat = false))
                                    }
                                ) {
                                    Icon(Icons.Default.Notifications, contentDescription = "Repeat Reminder")
                                }
                            }
                            IconButton(
                                onClick = {
                                    AlarmUtils.cancelAlarm(context, it)
                                    viewModel.deleteReminder(it)
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Reminder")
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun Form(
        time: String,
        onTimeClicked: () -> Unit,
        onSave: (String, String, Boolean) -> Unit
    ) {
        var name by remember { mutableStateOf("") }
        var dosage by remember { mutableStateOf("") }
        var isChecked by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = dosage,
                onValueChange = {
                    dosage = it
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = time,
                onValueChange = {},
                enabled = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable{
                        onTimeClicked()
                    }
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Schedule"
                )
                Spacer(modifier = Modifier.width(12.dp))
                Switch(
                    checked = isChecked,
                    onCheckedChange = {
                        isChecked = it
                    }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    onSave(name, dosage, isChecked)
                }
            ) {
                Text("Save")
            }
            Spacer(modifier = Modifier.height(25.dp))
        }
    }
}