package com.example.conversor_moedas.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.conversor_moedas.R
import com.example.conversor_moedas.data.local.MoneyDAO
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
        val saldo: BigDecimal =
            moneyDAO.readBalance("BRL")?.balance ?: BigDecimal.ZERO

        val formato = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

        totalText.text = formato.format(saldo)
    }
}
