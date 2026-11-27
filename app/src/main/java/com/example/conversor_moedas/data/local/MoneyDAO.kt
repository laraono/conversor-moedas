package com.example.conversor_moedas.data.local

import android.content.ContentValues
import android.content.Context
import com.example.conversor_moedas.data.local.DBHelper.Companion.TABLE_NAME
import com.example.conversor_moedas.model.MoneyModel
import java.math.BigDecimal


public class MoneyDAO(context : Context) {
    private val dbHelper = DBHelper(context)
    fun addBalance(model : MoneyModel) {
        val db = dbHelper.writableDatabase

        try {

            var balance : MoneyModel = readBalance(model.code)
            if ( balance == null) {
                val add = ContentValues().apply {
                    put("code", model.code)
                    put("balance", model.balance.toString())
                }
                db.insert(TABLE_NAME, null, add)
            } else {
                balance.balance = balance.balance + model.balance
                val add = ContentValues().apply {
                    put("code", model.code)
                    put("balance", balance.toString())
                }
                db.update(TABLE_NAME, add, "code = $balance.code", null)
            }
        }catch (err : Error){
            throw err
        } finally {
            db.close()
        }
        db.close()
    }

    fun removeBalance(model : MoneyModel) {
        val db = dbHelper.writableDatabase

        try {

            var balance : MoneyModel = readBalance(model.code)
            if ( balance == null) {
               throw RuntimeException("Sem saldo")
            } else {
                balance.balance = balance.balance - model.balance
                val rem = ContentValues().apply {
                    put("code", model.code)
                    put("balance", balance.toString())
                }
                db.update(TABLE_NAME, rem, "code = $balance.code", null)
            }
        }catch (err : Error){
            throw err
        } finally {
            db.close()
        }
        db.close()
    }

    fun readBalance(code : String) : MoneyModel {
        val db = dbHelper.readableDatabase

        val balanceQuery = db.query(TABLE_NAME, arrayOf("code", "balance"), null,null,null,"code = $code",null)

        var balance : MoneyModel = MoneyModel("", BigDecimal(0))

        try {
            balance.code = balanceQuery.getColumnIndexOrThrow("code").toString()
            balance.balance = balanceQuery.getColumnIndexOrThrow("balance").toBigDecimal()
        }catch (err : Error){
            throw err
        } finally {
            db.close()
        }
        db.close()
        return balance
    }
}