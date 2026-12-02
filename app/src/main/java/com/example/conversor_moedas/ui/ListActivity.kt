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
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.transition.Visibility
import com.example.conversor_moedas.data.local.MoneyDAO
import com.example.conversor_moedas.model.MoneyModel
import kotlinx.coroutines.withContext

class ListActivity : AppCompatActivity() {
    private lateinit var progressBar: ProgressBar
    private lateinit var errMsg: TextView

    private lateinit var recyclerView : RecyclerView
    private lateinit var moneyDAO: MoneyDAO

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
        moneyDAO = MoneyDAO(this)
        recyclerView = findViewById(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.visibility = View.GONE
        errMsg.text = ""
        errMsg.visibility = View.GONE
        progressBar.visibility = View.GONE

        getAllBalances()
    }

    fun getAllBalances() {
        progressBar.visibility = View.VISIBLE
        errMsg.visibility = View.GONE
        errMsg.text = ""

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val balances = moneyDAO.readAllBalances()
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    if (balances.isNotEmpty()) {
                        recyclerView.visibility = View.VISIBLE
                        recyclerView.adapter = MoneyRecyclerAdapter(balances)
                    } else {
                        recyclerView.visibility = View.GONE
                        errMsg.text = "Não foram encontrados saldos."
                        errMsg.visibility = View.VISIBLE
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    recyclerView.visibility = View.GONE
                    errMsg.text = "Ocorreu um erro."
                    errMsg.visibility = View.VISIBLE
                }
            }
        }
    }

    fun goBack(view: View) {
        finish()
    }
}
