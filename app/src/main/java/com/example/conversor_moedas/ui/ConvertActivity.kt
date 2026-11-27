package com.example.conversor_moedas.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.conversor_moedas.R
import com.example.conversor_moedas.data.local.MoneyDAO
import com.example.conversor_moedas.data.remote.RetrofitClient
import com.example.conversor_moedas.model.MoneyConvertionModel
import com.example.conversor_moedas.model.MoneyModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal

class ConvertActivity : AppCompatActivity() {

    private lateinit var input: EditText
    private lateinit var fromCode: Spinner
    private lateinit var toCode: Spinner
    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView
    private lateinit var tvSuccess: TextView
    private lateinit var moneyDAO: MoneyDAO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_convert)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        moneyDAO = MoneyDAO(this)
        input = findViewById(R.id.input)
        fromCode = findViewById(R.id.fromCode)
        toCode = findViewById(R.id.toCode)
        progressBar = findViewById(R.id.progressBar2)
        tvError = findViewById(R.id.tvError)
        tvSuccess = findViewById(R.id.tvSuccess)

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, resources.getStringArray(R.array.codes))
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        fromCode.adapter = adapter
        toCode.adapter = adapter

        hideLoading()
        tvError.visibility = View.GONE
        tvSuccess.visibility = View.GONE
    }

    fun convert(view: View) {
        val from: String = fromCode.selectedItem.toString()
        val amountStr = input.text.toString()
        if (amountStr.isEmpty()) {
            showError("Digite um valor")
            return
        }
        val amount: BigDecimal = amountStr.toBigDecimal()
        val to: String = toCode.selectedItem.toString()
        showLoading()

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val fromBalance: MoneyModel? = moneyDAO.readBalance(from)
                val rate: MoneyConvertionModel? = RetrofitClient.moneyApi.getRate("$from-$to").body()
                if (rate != null) {
                    val toBalance = MoneyModel(to, rate.ask.toString().toBigDecimal() * amount)
                    val fromBalanceModel = MoneyModel(from, amount)

                    if (fromBalance != null && fromBalance.balance >= amount) {
                        moneyDAO.addBalance(toBalance)
                        moneyDAO.removeBalance(fromBalanceModel)

                        withContext(Dispatchers.Main) {
                            hideLoading()
                            showSuccess()
                        }
                    } else {
                        throw RuntimeException("Saldo insuficiente")
                    }
                } else {
                    throw RuntimeException("Cotação não encontrada")
                }
            } catch (err: Exception) {
                withContext(Dispatchers.Main) {
                    hideLoading()
                    showError(err.message ?: "Erro ao converter")
                }
            }
        }
    }

    private fun showLoading() {
        progressBar.visibility = View.VISIBLE
        tvError.visibility = View.GONE
        tvSuccess.visibility = View.GONE
    }

    private fun hideLoading() {
        progressBar.visibility = View.GONE
    }

    private fun showError(mensagem: String) {
        tvError.visibility = View.VISIBLE
        tvError.text = mensagem
    }

    private fun showSuccess() {
        tvSuccess.visibility = View.VISIBLE
        tvSuccess.text = "Sucesso!"
    }
}
