package com.example.conversor_moedas.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.conversor_moedas.model.MoneyModel

class DBHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object{
        const val DB_NAME = "MoneyConverter.db"
        const val DB_VERSION = 1

        const val TB_NAME = "balance"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createBalanceTb = "CREATE TABLE $TB_NAME" + "(ID int prim key, code TEXT, balance NUMBER)"
        db.execSQL(createBalanceTb)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db.execSQL("drop if exist $TB_NAME")
        onCreate(db)
    }

    fun addBalance(model: MoneyModel) {
        val db = this.writableDatabase

        try {
            val add = ContentValues().apply {
                put("code", model.code)
                put("balance", model.balance)
            }
            if (readBalance(model.code) == null) {

                db.insert(TB_NAME, null, add)
            } else {
                db.update(TB_NAME, add, null, arrayOf("code", model.code))
            }
        }catch (err : Error){
            throw err
        } finally {
            db.close()
        }
        db.close()

    }

    fun readBalance(code : String) : MoneyModel {
        val db = this.readableDatabase

        val balanceQuery = db.query(TB_NAME, arrayOf("code", "balance"), null,null,null,arrayOf("code", code),null)

        val balance : MoneyModel

        try {
            balance = MoneyModel(balanceQuery.getString("code"), balanceQuery.getDouble("balance"))

        }catch (err : Error){
        throw err
        } finally {
            db.close()
        }
        db.close()
        return balance

    }

    fun readAllBalances() : ArrayList<MoneyModel> {
        val db = this.readableDatabase
        val cursor = db.query(TB_NAME, arrayOf("code", "balance"), null,null,null,null,null)
        val balances : ArrayList<MoneyModel>
        with (cursor){
            while (moveToNext()){
            val balance : MoneyModel
            balance.code = cursor.getColumnIndexOrThrow("code")
                balance.balance = cursor.getColumnIndexOrThrow("balance")
                balances.add(balance)

            }
        }
        cursor.close()
        db.close()
        return balances
    }
}
