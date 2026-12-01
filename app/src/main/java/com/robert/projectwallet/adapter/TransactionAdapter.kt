package com.robert.projectwallet.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.robert.projectwallet.R
import com.robert.projectwallet.model.TransactionItem
import java.text.NumberFormat
import java.util.Locale

class TransactionAdapter(
    private var transactions: List<TransactionItem>,
    private val onEditClick: (TransactionItem) -> Unit,
    private val onDeleteClick: (TransactionItem) -> Unit
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    class TransactionViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTitle: TextView = view.findViewById(R.id.tvTransTitle)
        val tvCategory: TextView = view.findViewById(R.id.tvTransCategory)
        val tvDate: TextView = view.findViewById(R.id.tvTransDate)
        val tvAmount: TextView = view.findViewById(R.id.tvTransAmount)
        val btnEdit: ImageButton = view.findViewById(R.id.btnEditTrans)
        val btnDelete: ImageButton = view.findViewById(R.id.btnDeleteTrans)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val item = transactions[position]
        holder.tvTitle.text = item.title
        holder.tvCategory.text = "${item.categoryName} • ${item.type}"
        holder.tvDate.text = item.date

        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        val prefix = if (item.type == "INCOME") "+ " else "- "
        holder.tvAmount.text = prefix + formatter.format(item.amount)

        if (item.type == "INCOME") {
            holder.tvAmount.setTextColor(Color.parseColor("#2E7D32")) // Green
        } else {
            holder.tvAmount.setTextColor(Color.parseColor("#C62828")) // Red
        }

        holder.btnEdit.setOnClickListener { onEditClick(item) }
        holder.btnDelete.setOnClickListener { onDeleteClick(item) }
    }

    override fun getItemCount(): Int = transactions.size

    fun updateData(newTransactions: List<TransactionItem>) {
        transactions = newTransactions
        notifyDataSetChanged()
    }
}
