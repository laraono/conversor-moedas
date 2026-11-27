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
    lateinit var progressBar : ProgressBar

    lateinit var confirm : Button
    lateinit var input : EditText

    lateinit var tvError : TextView

    lateinit var tvSuccess : TextView

    lateinit var moneyDAO : MoneyDAO
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_deposit)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, resources.getStringArray(R.array.codes))
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        findViewById<Spinner>(R.id.fromCode).adapter = adapter


        confirm = findViewById<Button>(R.id.confirm)
        input = findViewById<EditText>(R.id.input)
        progressBar = findViewById<ProgressBar>(R.id.progressBar)
        tvError = findViewById<TextView>(R.id.tvError)
        tvSuccess = findViewById<TextView>(R.id.tvSuccess)
        moneyDAO = MoneyDAO(this)

    }

    fun deposit(view: View){
        val from: String = findViewById<Spinner>(R.id.fromCode).selectedItem.toString()
        val amount : BigDecimal = input.text.toString().toBigDecimal()

        if(from == null || amount == null){
            showError("Erro ao pross req")
        }

        val model = MoneyModel(from, amount)
            showLoading()
    lifecycleScope.launch(Dispatchers.IO){
        try {

            moneyDAO.addBalance(model)

        withContext(Dispatchers.Main) {

            hideLoading()
            showSuccess()
        }        } catch (err : Error){
            withContext(Dispatchers.Main) {
                hideLoading()
                showError("Erro ao pross req")

            }
        }
}

    }

    private fun showLoading() {
        progressBar.visibility = View.VISIBLE
        tvError.visibility = View.GONE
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
