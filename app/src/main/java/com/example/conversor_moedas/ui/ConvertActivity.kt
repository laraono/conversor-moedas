package com.example.conversor_moedas.ui

import android.os.Bundle
import android.util.Log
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
import com.example.conversor_moedas.data.remote.RetrofitClient
import com.example.conversor_moedas.model.MoneyConvertionModel
import com.example.conversor_moedas.model.MoneyModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.math.RoundingMode

class ConvertActivity : AppCompatActivity() {

    private lateinit var input: EditText
    private lateinit var fromCode: Spinner
    private lateinit var toCode: Spinner
    private lateinit var progressBar: ProgressBar

    private lateinit var btnConvert: Button

    private lateinit var tvError: TextView
    private lateinit var tvSuccess: TextView

    private lateinit var conversionResult: TextView
    private lateinit var moneyDAO: MoneyDAO

    data class CodeData(
        val code: String,
    ) {
        val formattedName: String
            get() = when (code) {
                "BRL" -> "Real"
                "USD" -> "Dólar"
                "EUR" -> "Euro"
                "BTC" -> "Bitcoin"
                "ETH" -> "Ethereum"
                else -> ""
            }

        val formattedSymbol: String
            get() = when (code) {
                "BRL" -> "R$"
                "USD" -> "$"
                "EUR" -> "€"
                "BTC" -> "₿"
                "ETH" -> "Ξ"
                else -> ""
            }
    }

    data class CurrencyOption(
        val code: String,
        val displayLabel: String
    ) {
        override fun toString(): String = displayLabel
    }

    private val codeMap: Map<String, String> = mapOf(
        "BRL" to "Real",
        "USD" to "Dólar",
        "EUR" to "Euro",
        "BTC" to "Bitcoin",
        "ETH" to "Ethereum"
    )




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
        conversionResult = findViewById(R.id.conversionResult)
        btnConvert = findViewById(R.id.btnConvert)
        val codesImported = resources.getStringArray(R.array.codes) // coming from values -> string.xml

        // to translate code to formatted text
        var options = codesImported.map { code ->
            val labelName = codeMap[code] ?: code
            CurrencyOption(
                code = code,
                displayLabel = "$labelName ($code)"
            )
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, options)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        fromCode.adapter = adapter
        toCode.adapter = adapter

        val spinnerListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: View?, position: Int, id: Long) {
                loadConvertion()
            }
            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
        fromCode.onItemSelectedListener = spinnerListener
        toCode.onItemSelectedListener = spinnerListener

        hideLoading()
        tvError.visibility = View.GONE
        tvSuccess.visibility = View.GONE

        input.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                loadConvertion()
            }
        })
    }

    fun loadConvertion(view: View? = null) {
        val from = (fromCode.selectedItem as? CurrencyOption)?.code
        val to = (toCode.selectedItem as? CurrencyOption)?.code
        val symbol = CodeData(to.toString()).formattedSymbol
        val amountStr = input.text.toString().trim().replace(",", ".")
        val amount = amountStr.toBigDecimalOrNull()

        Log.d("CONVERT", "from=$from, to=$to, amountStr='$amountStr', amount=$amount")

        tvError.visibility = View.GONE
        tvSuccess.visibility = View.GONE

        if (from == null || to == null || amount == null || amount <= BigDecimal.ZERO) {
            conversionResult.text = ""
            btnConvert.isEnabled = false
            return
        }

        if (from == to) {
            showError("Moeda de origem deve ser diferente do destino")
            conversionResult.text = ""
            btnConvert.isEnabled = false
            return
        }

        if ((from == "BTC" && to == "ETH") || (from == "ETH" && to == "BTC")) {
            showError("Não há suporte para conversão entre BTC e ETH")
            conversionResult.text = ""
            btnConvert.isEnabled = false
            return
        }
        showLoading()

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                var pairQuery ="$from-$to"
                var pairKey = "$from$to"

                if (to == "ETH") { // eth doesnt have support of CODE -> ETH, just ETH -> CODE
                    pairQuery = "$to-$from"
                    pairKey = "$to$from"
                }

                val response = RetrofitClient.moneyApi.getRate(pairQuery)

                val rate = response.body()?.get(pairKey)
                if (rate != null) {
                    val isCrypto = to == "BTC" || to == "ETH"
                    val scale = if (isCrypto) 6 else 2
                    val responseBalance = if (to == "ETH") {
                        amount.divide(rate.ask.toBigDecimal(), 8, RoundingMode.HALF_UP)
                    } else {
                        rate.ask.toBigDecimal() * amount
                    }

                    val roundedValue = responseBalance.setScale(scale, RoundingMode.HALF_UP)

                    withContext(Dispatchers.Main) {
                        hideLoading()
                        conversionResult.visibility = View.VISIBLE
                        conversionResult.text = "$symbol $roundedValue"
                        btnConvert.isEnabled = true
                    }
                } else {
                    throw RuntimeException("Cotação não encontrada")
                }
            } catch (err: Exception) {
                Log.e("CONVERT", "Erro na requisição", err)
                withContext(Dispatchers.Main) {
                    hideLoading()
                    conversionResult.text = ""
                    btnConvert.isEnabled = false
                    showError(err.message ?: "Erro ao obter cotação")
                }
            }
        }
    }

    fun convert(view: View) {
        val fromOption = fromCode.selectedItem as? CurrencyOption
        val toOption = toCode.selectedItem as? CurrencyOption

        if (fromOption == null || toOption == null) {
            showError("Selecione as moedas")
            return
        }

        val from = fromOption.code
        val to = toOption.code

        if (from == to) {
            showError("Moeda de origem deve ser diferente do destino")
            return
        }

        if ((from == "BTC" && to == "ETH") || (from == "ETH" && to == "BTC")) {
            showError("Não há suporte para conversão entre BTC e ETH")
            return
        }

        val amountStr = input.text.toString().trim().replace(",", ".")
        val amount = amountStr.toBigDecimalOrNull()
        if (amount == null || amount <= BigDecimal.ZERO) {
            showError("Digite um valor válido")
            return
        }

        showLoading()

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                var pairQuery ="$from-$to"
                var pairKey = "$from$to"

                if (to == "ETH") { // eth doesnt have support of CODE -> ETH, just ETH -> CODE
                    pairQuery = "$to-$from"
                    pairKey = "$to$from"
                }

                val response = RetrofitClient.moneyApi.getRate(pairQuery)
                val rate = response.body()?.get(pairKey)

                if (rate != null) {
                    val isCrypto = to == "BTC" || to == "ETH"
                    val scale = if (isCrypto) 6 else 2
                    val responseBalance = if (to == "ETH") {
                        amount.divide(rate.ask.toBigDecimal(), 8, RoundingMode.HALF_UP)
                    } else {
                        rate.ask.toBigDecimal() * amount
                    }

                    val roundedValue = responseBalance.setScale(scale, RoundingMode.HALF_UP)

                    val toBalance = MoneyModel(to, roundedValue)
                    val fromBalanceModel = MoneyModel(from, amount)

                    moneyDAO.addBalance(toBalance)
                    moneyDAO.removeBalance(fromBalanceModel)

                    val symbolTo = CodeData(to).formattedSymbol
                    withContext(Dispatchers.Main) {
                        hideLoading()
                        showSuccess("Sucesso! Adicionado $symbolTo $roundedValue ao seu saldo")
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
        btnConvert.isEnabled = false
    }

    private fun hideLoading() {
        progressBar.visibility = View.GONE
    }

    private fun showError(mensagem: String) {
        tvError.visibility = View.VISIBLE
        tvError.text = mensagem
        btnConvert.isEnabled = false
    }

    private fun showSuccess(mensagem: String = "Sucesso!") {
        tvSuccess.visibility = View.VISIBLE
        tvSuccess.text = mensagem
        btnConvert.isEnabled = true
    }

    fun goBack(view: View) {
        finish()
    }
}
