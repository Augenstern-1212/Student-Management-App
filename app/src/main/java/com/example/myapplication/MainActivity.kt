package com.example.myapplication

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
import androidx.compose.ui.unit.dp

// 学生数据类（模拟后端数据模型）
data class Student(
    val id: Int,
    val name: String,
    val age: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 关闭EdgeToEdge，避免和我们的布局冲突
        // enableEdgeToEdge()
        setContent {
            // 直接用基础Material3主题，不用额外修改Theme.kt
            MaterialTheme {
                StudentListScreen()
            }
        }
    }
}

@Composable
fun StudentListScreen() {
    // 模拟后端数据存储（用状态保存学生列表）
    var students by remember {
        mutableStateOf(
            listOf(
                Student(1, "张三", 18),
                Student(2, "李四", 19)
            )
        )
    }

    // 输入框状态
    var newId by remember { mutableStateOf("") }
    var newName by remember { mutableStateOf("") }
    var newAge by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "学生信息管理系统",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // 添加学生表单（前端输入界面）
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TextField(
                value = newId,
                onValueChange = { newId = it },
                label = { Text("学号") },
                modifier = Modifier.weight(1f)
            )
            TextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text("姓名") },
                modifier = Modifier.weight(1f)
            )
            TextField(
                value = newAge,
                onValueChange = { newAge = it },
                label = { Text("年龄") },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                // 后端逻辑：添加学生
                val id = newId.toIntOrNull() ?: return@Button
                val age = newAge.toIntOrNull() ?: return@Button
                students = students + Student(id, newName, age)
                // 清空输入框
                newId = ""
                newName = ""
                newAge = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("添加学生")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 学生列表（前端展示界面）
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(students) { student ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "学号: ${student.id}")
                            Text(text = "姓名: ${student.name}")
                            Text(text = "年龄: ${student.age}岁")
                        }
                        // 后端逻辑：删除学生
                        Button(
                            onClick = {
                                students = students.filter { it.id != student.id }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("删除")
                        }
                    }
                }
            }
        }
    }
}