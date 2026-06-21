package com.example.myapplication1.entity

data class Bill(
    val id: Long = 0,
    val money: Double,
    val type: Int,
    val category: String,
    val account: String,
    val remark: String,
    val createTime: Long
)