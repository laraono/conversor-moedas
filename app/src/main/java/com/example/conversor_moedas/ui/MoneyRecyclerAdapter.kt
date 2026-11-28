package com.example.conversor_moedas.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.conversor_moedas.R
import com.example.conversor_moedas.model.MoneyModel

class MoneyRecyclerAdapter(private val moneyList: ArrayList<MoneyModel>) :
    RecyclerView.Adapter<MoneyRecyclerAdapter.MoneyViewHolder>() {

    class MoneyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvCode: TextView = itemView.findViewById(R.id.tvCode)
        val tvBalance: TextView = itemView.findViewById(R.id.tvBalance)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MoneyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_money, parent, false)
        return MoneyViewHolder(view)
    }

    override fun onBindViewHolder(holder: MoneyViewHolder, position: Int) {
        val item = moneyList[position]

        holder.tvCode.text = item.formattedName
        holder.tvBalance.text = item.formattedBalance
    }

    override fun getItemCount(): Int {
        return moneyList.size
    }
}
