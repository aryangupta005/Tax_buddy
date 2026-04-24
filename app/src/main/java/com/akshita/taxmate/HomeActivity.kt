package com.akshita.taxmate

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.akshita.taxmate.db.DatabaseHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Section 2 — Home Dashboard.
 * Displays a summary of the user's tax status, the upcoming deadline and
 * provides navigation to the Add Bill, Bills List and Deadlines screens.
 */
class HomeActivity : AppCompatActivity() {

    private lateinit var tvDeadlineName: TextView
    private lateinit var tvDeadlineDate: TextView
    private lateinit var tvBillCount: TextView
    private lateinit var tvBillAmount: TextView
    private lateinit var tvStatus: TextView
    private lateinit var db: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_home)

        db = DatabaseHelper(this)

        tvDeadlineName = findViewById(R.id.tvDeadlineName)
        tvDeadlineDate = findViewById(R.id.tvDeadlineDate)
        tvBillCount = findViewById(R.id.tvBillCount)
        tvBillAmount = findViewById(R.id.tvBillAmount)
        tvStatus = findViewById(R.id.tvStatus)

        findViewById<View>(R.id.cardAddBill).setOnClickListener {
            startActivity(Intent(this, AddBillActivity::class.java))
        }
        findViewById<View>(R.id.cardViewBills).setOnClickListener {
            startActivity(Intent(this, BillsListActivity::class.java))
        }
        findViewById<View>(R.id.cardDeadlines).setOnClickListener {
            startActivity(Intent(this, DeadlinesActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        refreshDashboard()
    }

    private fun refreshDashboard() {
        val count = db.getBillsCountForCurrentMonth()
        val total = db.getBillsAmountForCurrentMonth()
        tvBillCount.text = count.toString()
        tvBillAmount.text = String.format(Locale.getDefault(), "₹ %,.0f", total)

        val next = db.getNextPendingDeadline()
        if (next != null) {
            tvDeadlineName.text = next.name
            val sdf = SimpleDateFormat("dd MMM", Locale.getDefault())
            val cal = Calendar.getInstance().apply { timeInMillis = next.dateMillis }
            tvDeadlineDate.text = sdf.format(cal.time)
            tvStatus.setText(R.string.tax_pending)
        } else {
            tvDeadlineName.text = "All clear"
            tvDeadlineDate.text = "No pending"
            tvStatus.setText(R.string.tax_ready)
        }
    }
}
