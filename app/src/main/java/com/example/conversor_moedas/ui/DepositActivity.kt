package com.example.conversor_moedas.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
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
import com.example.conversor_moedas.model.MoneyModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal

class DepositActivity : AppCompatActivity() {
    private lateinit var input: EditText
    private lateinit var fromCode: Spinner
    private lateinit var confirm: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var tvError: TextView
    private lateinit var tvSuccess: TextView
    private lateinit var moneyDAO: MoneyDAO

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_deposit)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        moneyDAO = MoneyDAO(this)
        input = findViewById(R.id.input)
        fromCode = findViewById(R.id.fromCode)
        confirm = findViewById(R.id.confirm)
        progressBar = findViewById(R.id.progressBar)
        tvError = findViewById(R.id.tvError)
        tvSuccess = findViewById(R.id.tvSuccess)

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, resources.getStringArray(R.array.codes))
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        fromCode.adapter = adapter

        hideLoading()
        tvError.visibility = View.GONE
        tvSuccess.visibility = View.GONE
    }

    fun deposit(view: View) {
        val from: String = fromCode.selectedItem.toString()
        val amountStr = input.text.toString()
        val amount: BigDecimal? = amountStr.toBigDecimalOrNull()

        if (amount == null) {
            showError("Erro ao processar requisição")
            return
        }

        val model = MoneyModel(from, amount)

        showLoading()
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                moneyDAO.addBalance(model)
                withContext(Dispatchers.Main) {
                    hideLoading()
                    showSuccess()
                }
            } catch (err: Exception) {
                withContext(Dispatchers.Main) {
                    hideLoading()
                    showError("Erro ao processar requisição")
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
