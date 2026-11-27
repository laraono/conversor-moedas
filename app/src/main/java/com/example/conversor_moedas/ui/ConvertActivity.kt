package com.example.conversor_moedas.ui

import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.conversor_moedas.R
import com.example.conversor_moedas.data.remote.RetrofitClient


class ConvertActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_convert)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val from = findViewById<Spinner?>(R.id.fromCode)

        val adapter =
            ArrayAdapter.createFromResource(this, R.array.codes, android.R.layout.simple_spinner_item)

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_item)

        spinnerLanguages.setAdapter(adapter);

    }

    fun convert(view: View) { // to do async
        val balanceFrom : String = findViewById<EditText>(R.id.input).text
        val from : String = findViewById<Spinner>(R.id.fromCode)
        val to : String = findViewById<Spinner>(R.id.toCode)
        val response = RetrofitClient.moneyApi.getRate("$from-$to")

    }
}
