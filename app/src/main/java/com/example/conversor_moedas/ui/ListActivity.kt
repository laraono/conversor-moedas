package com.example.conversor_moedas.ui

import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.conversor_moedas.R
import com.example.conversor_moedas.data.local.MoneyDAO
import com.example.conversor_moedas.model.MoneyModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal

class ListActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var errMsg: TextView
    private lateinit var moneyDAO: MoneyDAO

    private val currencyCodes = listOf("BRL", "USD", "EUR", "BTC", "ETH")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_list)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        recyclerView = findViewById(R.id.recyclerView)
        progressBar = findViewById(R.id.progressBar)
        errMsg = findViewById(R.id.errMsg)
        moneyDAO = MoneyDAO(this)

        recyclerView.layoutManager = LinearLayoutManager(this)
        getAllBalances()
    }

    private fun getAllBalances() {
        progressBar.visibility = View.VISIBLE
        errMsg.visibility = View.GONE

        lifecycleScope.launch {
            try {
                val balances = withContext(Dispatchers.IO) {
                    moneyDAO.readAllBalances()
                }
                val balancesByCode = balances.associateBy { it.code }
                val walletBalances = currencyCodes.map { code ->
                    MoneyModel(
                        code,
                        balancesByCode[code]?.balance ?: BigDecimal.ZERO
                    )
                }

                recyclerView.adapter = MoneyRecyclerAdapter(ArrayList(walletBalances))
                recyclerView.visibility = View.VISIBLE
            } catch (e: Exception) {
                recyclerView.visibility = View.GONE
                errMsg.text = "Não foi possível carregar os saldos."
                errMsg.visibility = View.VISIBLE
            } finally {
                progressBar.visibility = View.GONE
            }
        }
    }

    fun goBack(view: View) {
        finish()
    }
}
