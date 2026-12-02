
package com.example.conversor_moedas.data.local

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import com.example.conversor_moedas.model.MoneyModel
import java.math.BigDecimal

class MoneyDAO(context: Context) {

    private val dbHelper = DBHelper(context)


    fun addBalance(model: MoneyModel) {

        require(model.balance > BigDecimal.ZERO) {
            "O valor deve ser maior que zero"
        }

        val db = dbHelper.writableDatabase

        try {
            db.beginTransaction()

            val saldoAtual = readBalance(db, model.code)

            val novoSaldo = (saldoAtual?.balance ?: BigDecimal.ZERO)
                .add(model.balance)

            val valores = ContentValues().apply {
                put("code", model.code)
                put("balance", novoSaldo.toPlainString())
            }

            if (saldoAtual == null) {
                db.insertOrThrow(DBHelper.TABLE_NAME, null, valores)
            } else {
                db.update(
                    DBHelper.TABLE_NAME,
                    valores,
                    "code = ?",
                    arrayOf(model.code)
                )
            }

            db.setTransactionSuccessful()

        }
        catch(err : Error){
            throw RuntimeException("Um erro ocorreu ao adicionar saldo.")
        }
        finally {
            db.endTransaction()
            db.close()
        }
    }


    fun removeBalance(model: MoneyModel) {

        require(model.balance > BigDecimal.ZERO) {
            "O valor deve ser maior que zero"
        }

        val db = dbHelper.writableDatabase

        try {
            db.beginTransaction()

            val saldoAtual = readBalance(db, model.code)
                ?: throw IllegalArgumentException("Saldo não encontrado")

            if (saldoAtual.balance < model.balance) {
                throw IllegalArgumentException("Saldo insuficiente")
            }

            val novoSaldo = saldoAtual.balance.subtract(model.balance)

            val valores = ContentValues().apply {
                put("code", model.code)
                put("balance", novoSaldo.toPlainString())
            }

            db.update(
                DBHelper.TABLE_NAME,
                valores,
                "code = ?",
                arrayOf(model.code)
            )

            db.setTransactionSuccessful()

        }
        catch(err : Error){
            throw RuntimeException("Um erro ocorreu ao adicionar saldo.")
        }
        finally {
            db.endTransaction()
            db.close()
        }
    }


    fun readBalance(code: String): MoneyModel? {

        val db = dbHelper.readableDatabase

        try {
            return readBalance(db, code)
        } finally {
            db.close()
        }
    }


    private fun readBalance(
        db: SQLiteDatabase,
        code: String
    ): MoneyModel? {

        val cursor = db.query(
            DBHelper.TABLE_NAME,
            arrayOf("code", "balance"),
            "code = ?",
            arrayOf(code),
            null,
            null,
            null
        )

        var resultado: MoneyModel? = null

        cursor.use {
            if (it.moveToFirst()) {

                val codigo = it.getString(
                    it.getColumnIndexOrThrow("code")
                )

                val saldo = it.getString(
                    it.getColumnIndexOrThrow("balance")
                ).toBigDecimal()

                resultado = MoneyModel(codigo, saldo)
            }
        }

        return resultado
    }

    fun readAllBalances(): ArrayList<MoneyModel> {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DBHelper.TABLE_NAME,
            arrayOf("code", "balance"),
            null,
            null,
            null,
            null,
            null
        )

        val resultado = ArrayList<MoneyModel>()

        cursor.use { c ->
            val codeIdx = c.getColumnIndexOrThrow("code")
            val balanceIdx = c.getColumnIndexOrThrow("balance")

            while (c.moveToNext()) {
                val codigo = c.getString(codeIdx)
                val saldoStr = c.getString(balanceIdx)
                val saldo = saldoStr.toBigDecimalOrNull() ?: BigDecimal.ZERO
                resultado.add(MoneyModel(codigo, saldo))
            }
        }

        return resultado
    }
}
