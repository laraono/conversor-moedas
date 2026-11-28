package com.example.conversor_moedas.ui

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.conversor_moedas.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import android.widget.ProgressBar
import android.widget.TextView

class ListActivity : AppCompatActivity() {
    private lateinit var progressBar: ProgressBar
    private lateinit var errMsg: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_list)
        progressBar = findViewById(R.id.progressBar)
        errMsg = findViewById(R.id.errMsg)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun getAllBalances(){
        progressBar.visibility = View.VISIBLE
        errMsg.visibility = View.GONE
        errMsg.text = ""
        lifecycleScope.launch(Dispatchers.IO) {

        try {
        // to do
        }
        catch (e: Exception) {
            errMsg.text = "Erro"
            errMsg.visibility = View.VISIBLE
        }
        }
    }
}
