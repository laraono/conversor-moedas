package com.example.conversor_moedas.ui

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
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
import java.io.IOException
import java.math.BigDecimal
import android.text.Editable
import android.text.TextWatcher

class ConvertActivity : AppCompatActivity() {

    private lateinit var input: EditText
    private lateinit var fromCode: Spinner
    private lateinit var toCode: Spinner
    private lateinit var progressBar: ProgressBar

    private lateinit var btnConvert: Button

    private lateinit var tvError: TextView
    private lateinit var tvSuccess: TextView
    private lateinit var conversionResult: TextView
    private lateinit var btnConvert: Button
    private lateinit var moneyDAO: MoneyDAO
    private var isConverting = false
    private var conversionCompleted = false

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

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, resources.getStringArray(R.array.codes))
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        fromCode.adapter = adapter
        toCode.adapter = adapter

        input.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) = resetConversion()
        })

        val selectionListener = object : AdapterView.OnItemSelectedListener {
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) = resetConversion()
        }
        fromCode.onItemSelectedListener = selectionListener
        toCode.onItemSelectedListener = selectionListener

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
        conversionResult.visibility = View.GONE
    }

    fun convert(view: View) {
        if (isConverting || conversionCompleted) return

        val from: String = fromCode.selectedItem.toString()
        val amountStr = input.text.toString()
        if (amountStr.isEmpty()) {
            showError("Digite um valor")
            return
        }
        val amount: BigDecimal = amountStr.toBigDecimalOrNull() ?: run {
            showError("Digite um valor válido")
            return
        }
        if (amount <= BigDecimal.ZERO) {
            showError("Digite um valor maior que zero")
            return
        }
        val to: String = toCode.selectedItem.toString()
        isConverting = true
        showLoading()

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                if ((from == "ETH" && to == "BTC") || (from == "BTC" && to == "ETH")) {
                    val ethBrl: MoneyConvertionModel = RetrofitClient.moneyApi
                        .getRate("ETH-BRL").body()?.values?.firstOrNull()
                        ?: throw RuntimeException("Cotação de ETH não encontrada")
                    val btcBrl: MoneyConvertionModel = RetrofitClient.moneyApi
                        .getRate("BTC-BRL").body()?.values?.firstOrNull()
                        ?: throw RuntimeException("Cotação de BTC não encontrada")

                    val ethBrlValue = ethBrl.ask.toString().toBigDecimal()
                    val btcBrlValue = btcBrl.ask.toString().toBigDecimal()
                    val scale = if (to == "BTC") 8 else 18
                    val convertedAmount = if (from == "ETH") {
                        amount.multiply(ethBrlValue)
                            .divide(btcBrlValue, scale, java.math.RoundingMode.HALF_UP)
                    } else {
                        amount.multiply(btcBrlValue)
                            .divide(ethBrlValue, scale, java.math.RoundingMode.HALF_UP)
                    }

                    validateConvertedAmount(convertedAmount)
                    moneyDAO.convertBalance(
                        MoneyModel(from, amount),
                        MoneyModel(to, convertedAmount)
                    )

                    val symbolTo = CodeData(to).formattedSymbol
                    withContext(Dispatchers.Main) {
                        hideLoading()
                        showSuccess("$amount $from = $convertedAmount $to")
                        isConverting = false
                        conversionCompleted = true
                        btnConvert.isEnabled = false
                    }
                    return@launch
                }

                val usesInverseRate = to == "ETH" || to == "BTC"
                val pair = if (usesInverseRate) "$to-$from" else "$from-$to"
                val rate: MoneyConvertionModel? = RetrofitClient.moneyApi
                    .getRate(pair).body()?.values?.firstOrNull()
                if (rate != null) {
                    val rateValue = rate.ask.toString().toBigDecimal()
                    val convertedAmount = if (usesInverseRate) {
                        val scale = if (to == "BTC") 8 else 18
                        amount.divide(rateValue, scale, java.math.RoundingMode.HALF_UP)
                    } else {
                        rateValue * amount
                    }
                    validateConvertedAmount(convertedAmount)
                    val toBalance = MoneyModel(to, convertedAmount)
                    val fromBalanceModel = MoneyModel(from, amount)

                    moneyDAO.convertBalance(fromBalanceModel, toBalance)

                    withContext(Dispatchers.Main) {
                        hideLoading()
                        showSuccess("$amount $from = $convertedAmount $to")
                        isConverting = false
                        conversionCompleted = true
                        btnConvert.isEnabled = false
                    }
                } else {
                    throw RuntimeException("Cotação não encontrada")
                }
            } catch (err: Exception) {
                withContext(Dispatchers.Main) {
                    hideLoading()
                    val mensagem = when (err) {
                        is IOException -> "Não foi possível acessar a cotação. " +
                            "Verifique sua conexão com a internet e tente novamente."
                        else -> err.message ?: "Não foi possível concluir a conversão."
                    }
                    showError(mensagem)
                    isConverting = false
                    btnConvert.isEnabled = true
                }
            }
        }
    }

    private fun showLoading() {
        progressBar.visibility = View.VISIBLE
        tvError.visibility = View.GONE
        tvSuccess.visibility = View.GONE
        conversionResult.visibility = View.GONE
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

    private fun showSuccess(message: String) {
        tvSuccess.visibility = View.VISIBLE
        tvSuccess.text = "Sucesso!"
        conversionResult.visibility = View.VISIBLE
        conversionResult.text = message
    }

    private fun validateConvertedAmount(amount: BigDecimal) {
        if (amount <= BigDecimal.ZERO) {
            throw IllegalArgumentException(
                "O valor informado é muito pequeno para realizar essa conversão. " +
                    "Tente informar um valor maior."
            )
        }
    }

    private fun resetConversion() {
        if (!isConverting && conversionCompleted) {
            conversionCompleted = false
            btnConvert.isEnabled = true
            tvSuccess.visibility = View.GONE
            tvError.visibility = View.GONE
            conversionResult.visibility = View.GONE
        }
    }

    fun goBack(view: View) {
        finish()
    }
}
