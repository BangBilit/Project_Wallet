package com.robert.projectwallet

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.appbar.MaterialToolbar
import com.robert.projectwallet.utils.PrefManager
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

class ReportActivity : AppCompatActivity() {

    private lateinit var prefManager: PrefManager
    private lateinit var spinnerMonth: Spinner
    private lateinit var spinnerYear: Spinner
    private lateinit var tvReportIncome: TextView
    private lateinit var tvReportExpense: TextView
    private lateinit var tvReportNet: TextView
    private lateinit var toolbar: MaterialToolbar

    private val months = arrayOf(
        "Januari", "Februari", "Maret", "April", "Mei", "Juni",
        "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    )

    private val years = arrayOf("2024", "2025", "2026", "2027", "2028", "2029", "2030")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_report)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootReportLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        prefManager = PrefManager(this)

        spinnerMonth = findViewById(R.id.spinnerMonth)
        spinnerYear = findViewById(R.id.spinnerYear)
        tvReportIncome = findViewById(R.id.tvReportIncome)
        tvReportExpense = findViewById(R.id.tvReportExpense)
        tvReportNet = findViewById(R.id.tvReportNet)
        toolbar = findViewById(R.id.toolbarReport)

        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        setupSpinners()
    }

    private fun setupSpinners() {
        val monthAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, months)
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerMonth.adapter = monthAdapter

        val yearAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, years)
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerYear.adapter = yearAdapter

        // Set default to current month and year
        val calendar = Calendar.getInstance()
        val currentMonth = calendar.get(Calendar.MONTH)
        val currentYearStr = calendar.get(Calendar.YEAR).toString()

        spinnerMonth.setSelection(currentMonth)
        val yearIndex = years.indexOf(currentYearStr)
        if (yearIndex != -1) {
            spinnerYear.setSelection(yearIndex)
        }

        val listener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                calculateReport()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spinnerMonth.onItemSelectedListener = listener
        spinnerYear.onItemSelectedListener = listener
    }

    private fun calculateReport() {
        val selectedMonthIndex = spinnerMonth.selectedItemPosition + 1 // 1 to 12
        val selectedYearStr = spinnerYear.selectedItem as String

        val monthFormatted = String.format(Locale.getDefault(), "%02d", selectedMonthIndex)
        val targetPrefix = "$selectedYearStr-$monthFormatted" // e.g. "2026-03"

        val transactions = prefManager.getTransactions()
        var totalIncome = 0.0
        var totalExpense = 0.0

        for (item in transactions) {
            // item.date is yyyy-MM-dd
            if (item.date.startsWith(targetPrefix)) {
                if (item.type == "INCOME") {
                    totalIncome += item.amount
                } else if (item.type == "EXPENSE") {
                    totalExpense += item.amount
                }
            }
        }

        val netBalance = totalIncome - totalExpense
        val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

        tvReportIncome.text = formatter.format(totalIncome)
        tvReportExpense.text = formatter.format(totalExpense)
        tvReportNet.text = formatter.format(netBalance)

        if (netBalance >= 0) {
            tvReportNet.setTextColor(Color.parseColor("#2E7D32"))
        } else {
            tvReportNet.setTextColor(Color.parseColor("#C62828"))
        }
    }
}
