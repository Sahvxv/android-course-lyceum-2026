package com.example.taskplanner

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class Task(val id: Int, val title: String, val isDone: Boolean)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    TodoScreen()
                }
            }
        }
    }
}

@Composable
fun TodoScreen() {
    val tasks = remember { mutableStateListOf<Task>() }
    var inputText by remember { mutableStateOf("") }
    var nextId by remember { mutableStateOf(1) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Мои дела",
            fontSize = 28.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Что нужно сделать?") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    val cleanText = inputText.trim() //пробелы по краям
                    if (cleanText.isNotEmpty()) {
                        tasks.add(Task(nextId, cleanText, false))
                        nextId = nextId + 1
                        inputText = "" //очистка поля
                    }
                }
            ) {
                Text("Добавить")
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        if (tasks.isEmpty()) {
            Text(
                text = "Задач пока нет, добавь первую",
                modifier = Modifier.padding(top = 32.dp)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                items(tasks, key = { it.id }) { task ->
                    TaskRow(
                        task = task,
                        onCheckChange = { checked -> //по айдт находим
                            val index = tasks.indexOfFirst { it.id == task.id }
                            if (index != -1) {
                                tasks[index] = Task(task.id, task.title, checked)
                            }
                        },
                        onDeleteClick = {
                            //удаляем ток эту
                            tasks.removeAll { it.id == task.id }
                        }
                    )
                }
            }
        }
    }
}
@Composable
fun TaskRow(
    task: Task,
    onCheckChange: (Boolean) -> Unit,
    onDeleteClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        //галочка
        Checkbox(
            checked = task.isDone,
            onCheckedChange = { checked -> onCheckChange(checked) }
        )
        //обрезается многоточием
        Text(
            text = task.title,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        TextButton(onClick = onDeleteClick) {
            Text("Удалить")
        }
    }
}