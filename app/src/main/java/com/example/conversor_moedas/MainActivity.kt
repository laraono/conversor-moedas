package com.example.conversor_moedas

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    lateinit var totalText: TextView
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

        val dbHelper = DBHelper(this)
        try {
            totalText.text = dbHelper.readBalance("BRL").toString()
        } catch (err : Error){
            totalText.text = "Erro carr r$"
        }
    }

    fun loadActivity(view: View){
        when(view.id){
            R.id.btnDeposit -> startActivity(Intent(this, DepositActivity::class.java))

            R.id.btnList -> startActivity(Intent(this, ListActivity::class.java))

            R.id.btnConvert -> startActivity(Intent(this, ConvertActivity::class.java))

        }

    }
}