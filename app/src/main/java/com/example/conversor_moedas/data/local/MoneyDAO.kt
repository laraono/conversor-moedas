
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

    fun convertBalance(from: MoneyModel, to: MoneyModel) {
        require(from.balance > BigDecimal.ZERO) {
            "O valor deve ser maior que zero"
        }
        require(to.balance > BigDecimal.ZERO) {
            "O valor convertido deve ser maior que zero"
        }

        val db = dbHelper.writableDatabase

        try {
            db.beginTransaction()

            val saldoOrigem = readBalance(db, from.code)
                ?: throw IllegalArgumentException(
                    "Você ainda não possui saldo em ${from.code}. " +
                        "Saldo atual: 0; valor solicitado: ${from.balance.toPlainString()}."
                )

            if (saldoOrigem.balance < from.balance) {
                throw IllegalArgumentException(
                    "Saldo insuficiente em ${from.code}. " +
                        "Saldo atual: ${saldoOrigem.balance.toPlainString()}; " +
                        "valor solicitado: ${from.balance.toPlainString()}."
                )
            }

            val novoSaldoOrigem = saldoOrigem.balance.subtract(from.balance)
            val valoresOrigem = ContentValues().apply {
                put("code", from.code)
                put("balance", novoSaldoOrigem.toPlainString())
            }
            db.update(
                DBHelper.TABLE_NAME,
                valoresOrigem,
                "code = ?",
                arrayOf(from.code)
            )

            // Lê novamente para também tratar conversões para a mesma moeda.
            val saldoDestino = readBalance(db, to.code)
            val novoSaldoDestino = (saldoDestino?.balance ?: BigDecimal.ZERO)
                .add(to.balance)
            val valoresDestino = ContentValues().apply {
                put("code", to.code)
                put("balance", novoSaldoDestino.toPlainString())
            }

            if (saldoDestino == null) {
                db.insertOrThrow(DBHelper.TABLE_NAME, null, valoresDestino)
            } else {
                db.update(
                    DBHelper.TABLE_NAME,
                    valoresDestino,
                    "code = ?",
                    arrayOf(to.code)
                )
            }

            db.setTransactionSuccessful()
        } finally {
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

    fun readAllBalances(): List<MoneyModel> {
        val db = dbHelper.readableDatabase
        val balances = mutableListOf<MoneyModel>()

        try {
            val cursor = db.query(
                DBHelper.TABLE_NAME,
                arrayOf("code", "balance"),
                null,
                null,
                null,
                null,
                null
            )

            cursor.use {
                while (it.moveToNext()) {
                    val code = it.getString(it.getColumnIndexOrThrow("code"))
                    val balance = it.getString(it.getColumnIndexOrThrow("balance"))
                        .toBigDecimalOrNull() ?: BigDecimal.ZERO
                    balances.add(MoneyModel(code, balance))
                }
            }
        } finally {
            db.close()
        }

        return balances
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

}
