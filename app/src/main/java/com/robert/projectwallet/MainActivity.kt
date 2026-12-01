package com.robert.projectwallet

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.robert.projectwallet.utils.PrefManager
import java.text.NumberFormat
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var prefManager: PrefManager
    private lateinit var tvBalance: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        prefManager = PrefManager(this)
        tvBalance = findViewById(R.id.tvBalance)

        val btnCategory = findViewById<Button>(R.id.btnCategory)
        val btnIncome = findViewById<Button>(R.id.btnIncome)
        val btnExpense = findViewById<Button>(R.id.btnExpense)
        val btnTransactions = findViewById<Button>(R.id.btnTransactions)
        val btnReport = findViewById<Button>(R.id.btnReport)

        btnCategory.setOnClickListener {
            startActivity(Intent(this, CategoryActivity::class.java))
        }

        btnIncome.setOnClickListener {
            startActivity(Intent(this, IncomeActivity::class.java))
        }

        btnExpense.setOnClickListener {
            startActivity(Intent(this, ExpenseActivity::class.java))
        }

        btnTransactions.setOnClickListener {
            startActivity(Intent(this, TransactionActivity::class.java))
        }

        btnReport.setOnClickListener {
            startActivity(Intent(this, ReportActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        updateBalance()
    }

    private fun updateBalance() {
        val transactions = prefManager.getTransactions()
        var totalIncome = 0.0
        var totalExpense = 0.0

        for (item in transactions) {
            if (item.type == "INCOME") {
                totalIncome += item.amount
            } else if (item.type == "EXPENSE") {
                totalExpense += item.amount
            }
        }

        val balance = totalIncome - totalExpense
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        tvBalance.text = formatter.format(balance)
    }
}
