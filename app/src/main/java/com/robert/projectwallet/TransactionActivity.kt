package com.robert.projectwallet

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import com.robert.projectwallet.adapter.TransactionAdapter
import com.robert.projectwallet.model.TransactionItem
import com.robert.projectwallet.utils.PrefManager

class TransactionActivity : AppCompatActivity() {

    private lateinit var prefManager: PrefManager
    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var rvTransactions: RecyclerView
    private lateinit var tvEmpty: TextView
    private lateinit var etSearch: EditText
    private lateinit var spinnerFilter: Spinner
    private lateinit var spinnerSort: Spinner
    private lateinit var toolbar: MaterialToolbar

    private var allTransactions: List<TransactionItem> = emptyList()
    private var currentFilter: String = "Semua"
    private var currentSort: String = "Tanggal Terbaru"
    private var searchQuery: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_transaction)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootTransLayout)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        prefManager = PrefManager(this)

        rvTransactions = findViewById(R.id.rvTransactions)
        tvEmpty = findViewById(R.id.tvEmptyTrans)
        etSearch = findViewById(R.id.etSearchTrans)
        spinnerFilter = findViewById(R.id.spinnerFilter)
        spinnerSort = findViewById(R.id.spinnerSort)
        toolbar = findViewById(R.id.toolbarTrans)

        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        toolbar.setNavigationOnClickListener { finish() }

        setupRecyclerView()
        setupSpinners()
        setupSearch()

        loadTransactions()
    }

    private fun setupRecyclerView() {
        transactionAdapter = TransactionAdapter(
            emptyList(),
            onEditClick = { item -> confirmDeleteOrEdit(item) },
            onDeleteClick = { item -> confirmDelete(item) }
        )
        rvTransactions.layoutManager = LinearLayoutManager(this)
        rvTransactions.adapter = transactionAdapter
    }

    private fun setupSpinners() {
        val filterOptions = arrayOf("Semua", "Pemasukan", "Pengeluaran")
        val filterAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, filterOptions)
        filterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFilter.adapter = filterAdapter
        spinnerFilter.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                currentFilter = filterOptions[position]
                filterAndSortAndDisplay()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        val sortOptions = arrayOf("Tanggal Terbaru", "Tanggal Terlama", "Nominal Terbesar", "Nominal Terkecil")
        val sortAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, sortOptions)
        sortAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerSort.adapter = sortAdapter
        spinnerSort.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                currentSort = sortOptions[position]
                filterAndSortAndDisplay()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s.toString().trim()
                filterAndSortAndDisplay()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadTransactions() {
        allTransactions = prefManager.getTransactions()
        filterAndSortAndDisplay()
    }

    private fun filterAndSortAndDisplay() {
        var filtered = allTransactions.asSequence()

        when (currentFilter) {
            "Pemasukan" -> filtered = filtered.filter { it.type == "INCOME" }
            "Pengeluaran" -> filtered = filtered.filter { it.type == "EXPENSE" }
        }

        if (searchQuery.isNotEmpty()) {
            filtered = filtered.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.categoryName.contains(searchQuery, ignoreCase = true)
            }
        }

        val sortedList = when (currentSort) {
            "Tanggal Terbaru" -> filtered.sortedByDescending { it.date }.toList()
            "Tanggal Terlama" -> filtered.sortedBy { it.date }.toList()
            "Nominal Terbesar" -> filtered.sortedByDescending { it.amount }.toList()
            "Nominal Terkecil" -> filtered.sortedBy { it.amount }.toList()
            else -> filtered.toList()
        }

        transactionAdapter.updateData(sortedList)

        if (sortedList.isEmpty()) {
            tvEmpty.visibility = View.VISIBLE
            rvTransactions.visibility = View.GONE
        } else {
            tvEmpty.visibility = View.GONE
            rvTransactions.visibility = View.VISIBLE
        }
    }

    private fun confirmDeleteOrEdit(item: TransactionItem) {
        val options = arrayOf("Ubah (Edit)", "Hapus")
        AlertDialog.Builder(this)
            .setTitle("Pilih Aksi")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> Toast.makeText(this, "Silakan ubah data melalui menu ${if (item.type == "INCOME") "Pemasukan" else "Pengeluaran"}", Toast.LENGTH_LONG).show()
                    1 -> confirmDelete(item)
                }
            }
            .show()
    }

    private fun confirmDelete(item: TransactionItem) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Transaksi")
            .setMessage("Apakah Anda yakin ingin menghapus '${item.title}'?")
            .setPositiveButton("Hapus") { _, _ ->
                prefManager.deleteTransaction(item.id)
                Toast.makeText(this, "Transaksi berhasil dihapus", Toast.LENGTH_SHORT).show()
                loadTransactions()
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
