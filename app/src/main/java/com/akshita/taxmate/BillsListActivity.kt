package com.akshita.taxmate

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.akshita.taxmate.adapters.BillAdapter
import com.akshita.taxmate.db.DatabaseHelper

/**
 * Section 4 (A) — Bills List.
 * Shows every stored bill, with long-press to delete.
 */
class BillsListActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: BillAdapter
    private lateinit var rvBills: RecyclerView
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_bills_list)

        findViewById<TextView>(R.id.tvToolbarTitle).setText(R.string.bills_list_title)
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        db = DatabaseHelper(this)

        rvBills = findViewById(R.id.rvBills)
        tvEmpty = findViewById(R.id.tvEmpty)

        adapter = BillAdapter(mutableListOf()) { bill ->
            AlertDialog.Builder(this)
                .setTitle("Delete bill?")
                .setMessage("Remove this ${bill.category} bill of ₹${bill.amount.toInt()}?")
                .setPositiveButton("Delete") { _, _ ->
                    db.deleteBill(bill.id)
                    loadBills()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        rvBills.layoutManager = LinearLayoutManager(this)
        rvBills.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        loadBills()
    }

    private fun loadBills() {
        val bills = db.getAllBills()
        adapter.replaceAll(bills)
        if (bills.isEmpty()) {
            rvBills.visibility = View.GONE
            tvEmpty.visibility = View.VISIBLE
        } else {
            rvBills.visibility = View.VISIBLE
            tvEmpty.visibility = View.GONE
        }
    }
}
