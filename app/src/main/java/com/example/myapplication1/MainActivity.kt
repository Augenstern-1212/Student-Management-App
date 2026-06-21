package com.example.myapplication1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
// 必须的数据流收集导入
import androidx.lifecycle.compose.collectAsStateWithLifecycle
// 实体与ViewModel导入
import com.example.myapplication1.entity.Bill
import com.example.myapplication1.viewmodel.BillViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppNavigation()
        }
    }
}

@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val vm = BillViewModel(context)
    var isLogin by remember { mutableStateOf(false) }
    var pageIndex by remember { mutableIntStateOf(0) }

    if (!isLogin) {
        LoginPage(vm, onLoginSuccess = { isLogin = true })
    } else {
        Scaffold { innerPadding ->
            Column(modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)) {
                Row(modifier = Modifier.padding(8.dp)) {
                    Button(onClick = { pageIndex = 0 }, modifier = Modifier.padding(end = 8.dp)) {
                        Text("记账页面")
                    }
                    Button(onClick = { pageIndex = 1 }) {
                        Text("统计页面")
                    }
                }
                when(pageIndex) {
                    0 -> RecordPage(vm)
                    1 -> StatPage(vm)
                }
            }
        }
    }
}

@Composable
fun LoginPage(vm: BillViewModel, onLoginSuccess: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var pwd by remember { mutableStateOf("") }
    var tip by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(30.dp)
    ) {
        Text(text = "个人记账App 登录", modifier = Modifier.padding(bottom = 20.dp))
        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("账号") }
        )
        OutlinedTextField(
            value = pwd,
            onValueChange = { pwd = it },
            label = { Text("密码") }
        )
        Row(modifier = Modifier.padding(top = 10.dp)) {
            Button(onClick = {
                if (username.isEmpty() || pwd.isEmpty()) {
                    tip = "账号密码不能为空"
                    return@Button
                }
                val ok = vm.login(username, pwd)
                if (ok) {
                    tip = "登录成功"
                    onLoginSuccess()
                } else {
                    tip = "账号密码错误，请先注册"
                }
            }, modifier = Modifier.padding(end = 8.dp)) {
                Text("登录")
            }
            Button(onClick = {
                if (username.isEmpty() || pwd.isEmpty()) {
                    tip = "账号密码不能为空"
                    return@Button
                }
                val ok = vm.register(username, pwd)
                if (ok) tip = "注册成功，可登录"
                else tip = "账号已存在"
            }) {
                Text("注册")
            }
        }
        Text(text = tip, modifier = Modifier.padding(top = 10.dp))
    }
}

@Composable
fun RecordPage(vm: BillViewModel) {
    val billData by vm.billList.collectAsStateWithLifecycle()
    var moneyText by remember { mutableStateOf("") }
    var categoryText by remember { mutableStateOf("餐饮") }
    var accountText by remember { mutableStateOf("微信") }
    var remarkText by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(text = "记账页面", modifier = Modifier.padding(bottom = 12.dp))

        OutlinedTextField(
            value = moneyText,
            onValueChange = { moneyText = it },
            label = { Text("金额") }
        )
        OutlinedTextField(
            value = categoryText,
            onValueChange = { categoryText = it },
            label = { Text("分类（餐饮/交通/工资）") }
        )
        OutlinedTextField(
            value = accountText,
            onValueChange = { accountText = it },
            label = { Text("账户（微信/现金/银行卡）") }
        )
        OutlinedTextField(
            value = remarkText,
            onValueChange = { remarkText = it },
            label = { Text("备注") }
        )

        Row(modifier = Modifier.padding(top = 8.dp)) {
            Button(onClick = {
                val money = moneyText.toDoubleOrNull() ?: 0.0
                val newBill = Bill(
                    money = -money,
                    type = 0,
                    category = categoryText,
                    account = accountText,
                    remark = remarkText,
                    createTime = System.currentTimeMillis()
                )
                vm.addNewBill(newBill)
                moneyText = ""
                remarkText = ""
            }, modifier = Modifier.padding(end = 8.dp)) {
                Text("保存支出")
            }
            Button(onClick = {
                val money = moneyText.toDoubleOrNull() ?: 0.0
                val newBill = Bill(
                    money = money,
                    type = 1,
                    category = categoryText,
                    account = accountText,
                    remark = remarkText,
                    createTime = System.currentTimeMillis()
                )
                vm.addNewBill(newBill)
                moneyText = ""
                remarkText = ""
            }) {
                Text("保存收入")
            }
        }

        Text(text = "全部账单列表：", modifier = Modifier.padding(top = 16.dp))
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(billData) { bill ->
                val typeStr = if (bill.type == 0) "支出" else "收入"
                Text(text = "$typeStr | ${bill.money} | ${bill.category} | ${bill.remark}")
            }
        }
    }
}

@Composable
fun StatPage(vm: BillViewModel) {
    val billList by vm.billList.collectAsStateWithLifecycle()
    var income = 0.0
    var out = 0.0
    billList.forEach { bill ->
        if (bill.type == 1) {
            income += bill.money
        } else {
            out += kotlin.math.abs(bill.money)
        }
    }
    val balance = income - out

    Column(modifier = Modifier.fillMaxSize().padding(20.dp)) {
        Text(text = "收支统计", modifier = Modifier.padding(bottom = 20.dp))
        Text(text = "总收入：$income 元", modifier = Modifier.padding(bottom = 8.dp))
        Text(text = "总支出：$out 元", modifier = Modifier.padding(bottom = 8.dp))
        Text(text = "当前结余：$balance 元", modifier = Modifier.padding(bottom = 20.dp))
        Text(text = "账单总数：${billList.size} 条")
    }
}