package com.example.myapplication1.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication1.db.AppDatabase
import com.example.myapplication1.entity.Bill
import com.example.myapplication1.entity.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class BillViewModel(context: Context) : ViewModel() {
    private val db = AppDatabase.getInstance(context)
    private val _billList = MutableStateFlow(mutableListOf<Bill>())
    val billList: StateFlow<MutableList<Bill>> = _billList

    init {
        loadAllBill()
    }

    fun loadAllBill() {
        viewModelScope.launch(Dispatchers.IO) {
            val data = db.queryAllBill()
            _billList.emit(data.toMutableList())
        }
    }

    fun addNewBill(bill: Bill) {
        viewModelScope.launch(Dispatchers.IO) {
            db.insertBill(bill)
            loadAllBill()
        }
    }

    fun register(username: String, pwd: String): Boolean {
        return db.registerUser(User(username, pwd)) != -1L
    }

    fun login(username: String, pwd: String): Boolean {
        return db.loginCheck(username, pwd)
    }
}