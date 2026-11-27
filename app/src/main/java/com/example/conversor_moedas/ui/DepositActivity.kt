package com.example.conversor_moedas.ui

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.conversor_moedas.R
import com.example.conversor_moedas.data.local.DBHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DepositActivity : AppCompatActivity() {
    lateinit var radioGp : RadioGroup
    lateinit var usd : RadioButton

    lateinit var confirm : Button
    lateinit var input : EditText
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_deposit)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        radioGp = findViewById<RadioGroup>(R.id.to)
        lateinit var usd : RadioButton
        confirm = findViewById<Button>(R.id.confirm)
        input = findViewById<EditText>(R.id.input)

    }

    fun deposit(view: View){
        val dbHelper = DBHelper(this)
try {
    progressBar.visibility = View.VISIBLE

    lifecycleScope.launch(Dispatchers.IO){
withContext(Dispatchers.Main){
    dbHelper.addBalance(usd, input.text)

    progressBar.visibility = View.GONE
    showMsg("suc")

}}
        } catch (err : Error){
    progressBar.visibility = View.GONE
showErrorMsg("Erro ao pross req")
}

    }
}
