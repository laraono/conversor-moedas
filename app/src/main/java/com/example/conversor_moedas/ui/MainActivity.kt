package com.example.conversor_moedas.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.conversor_moedas.R
import com.example.conversor_moedas.data.local.MoneyDAO
import com.example.conversor_moedas.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var totalText: TextView
    private lateinit var moneyDAO: MoneyDAO
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        totalText = findViewById<TextView>(R.id.totalText)
        moneyDAO = MoneyDAO(this)
    }

    fun loadActivity(view: View){
        when(view.id){
            R.id.btnDeposit -> startActivity(Intent(this, DepositActivity::class.java))

            R.id.btnList -> startActivity(Intent(this, ListActivity::class.java))

            R.id.btnConvert -> startActivity(Intent(this, ConvertActivity::class.java))

        }

    }

    override fun onResume() {
        super.onResume()
        atualizarSaldo()
    }

    private fun atualizarSaldo() {
        lifecycleScope.launch {
            try {
                val saldoTotal = withContext(Dispatchers.IO) {
                    moneyDAO.readAllBalances().fold(BigDecimal.ZERO) { total, balance ->
                        if (balance.code == "BRL") {
                            total.add(balance.balance)
                        } else {
                            val rate = RetrofitClient.moneyApi
                                .getRate("${balance.code}-BRL")
                                .body()?.values?.firstOrNull()
                                ?: throw RuntimeException("Cotação não encontrada")
                            val valorEmReais = balance.balance.multiply(
                                rate.ask.toString().toBigDecimal()
                            )
                            total.add(valorEmReais)
                        }
                    }
                }

                val formato = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))
                totalText.text = formato.format(saldoTotal)
            } catch (e: Exception) {
                totalText.text = "Erro ao carregar saldo"
            }
        }
    }
}
