package com.example.myapplication1.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.myapplication1.entity.Bill
import com.example.myapplication1.entity.User

class AppDatabase private constructor(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {
    companion object {
        private const val DB_NAME = "bill_database"
        private const val DB_VERSION = 2

        @Volatile
        private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return instance ?: synchronized(this) {
                val temp = AppDatabase(context.applicationContext)
                instance = temp
                temp
            }
        }
    }

    override fun onCreate(db: SQLiteDatabase) {
        // 账单表
        val createBillTable = """
            CREATE TABLE bill (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                money REAL NOT NULL,
                type INTEGER NOT NULL,
                category TEXT NOT NULL,
                account TEXT NOT NULL,
                remark TEXT,
                createTime LONG NOT NULL
            )
        """.trimIndent()
        db.execSQL(createBillTable)

        // 用户登录表
        val createUserTable = """
            CREATE TABLE user(
                username TEXT PRIMARY KEY,
                password TEXT NOT NULL
            )
        """.trimIndent()
        db.execSQL(createUserTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS bill")
        db.execSQL("DROP TABLE IF EXISTS user")
        onCreate(db)
    }

    // ========== 账单操作 ==========
    fun insertBill(bill: Bill): Long {
        val db = writableDatabase
        val contentValues = android.content.ContentValues().apply {
            put("money", bill.money)
            put("type", bill.type)
            put("category", bill.category)
            put("account", bill.account)
            put("remark", bill.remark)
            put("createTime", bill.createTime)
        }
        return db.insert("bill", null, contentValues)
    }

    fun deleteBill(billId: Long): Int {
        val db = writableDatabase
        return db.delete("bill", "id = ?", arrayOf(billId.toString()))
    }

    fun queryAllBill(): MutableList<Bill> {
        val list = mutableListOf<Bill>()
        val db = readableDatabase
        val cursor = db.query(
            "bill", null, null, null, null, null, "createTime DESC"
        )
        while (cursor.moveToNext()) {
            val id = cursor.getLong(cursor.getColumnIndexOrThrow("id"))
            val money = cursor.getDouble(cursor.getColumnIndexOrThrow("money"))
            val type = cursor.getInt(cursor.getColumnIndexOrThrow("type"))
            val category = cursor.getString(cursor.getColumnIndexOrThrow("category"))
            val account = cursor.getString(cursor.getColumnIndexOrThrow("account"))
            val remark = cursor.getString(cursor.getColumnIndexOrThrow("remark"))
            val time = cursor.getLong(cursor.getColumnIndexOrThrow("createTime"))
            list.add(Bill(id, money, type, category, account, remark, time))
        }
        cursor.close()
        return list
    }

    // ========== 用户登录操作 ==========
    fun registerUser(user: User): Long {
        val db = writableDatabase
        val cv = android.content.ContentValues().apply {
            put("username", user.username)
            put("password", user.password)
        }
        return db.insert("user", null, cv)
    }

    fun loginCheck(username: String, pwd: String): Boolean {
        val db = readableDatabase
        val cursor = db.query(
            "user", arrayOf("username"),
            "username=? AND password=?", arrayOf(username, pwd),
            null, null, null
        )
        val exist = cursor.count > 0
        cursor.close()
        return exist
    }
}