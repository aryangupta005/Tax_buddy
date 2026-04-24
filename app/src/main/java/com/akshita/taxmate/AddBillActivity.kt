package com.akshita.taxmate

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.akshita.taxmate.db.DatabaseHelper
import com.akshita.taxmate.models.Bill
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Section 3 — Add Bill (the most important screen).
 * Captures amount, category, date and notes, and persists the bill to SQLite.
 */
class AddBillActivity : AppCompatActivity() {

    private lateinit var etAmount: EditText
    private lateinit var etNotes: EditText
    private lateinit var spCategory: Spinner
    private lateinit var tvDate: TextView

    private val selectedDate: Calendar = Calendar.getInstance()
    private val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_bill)

        findViewById<TextView>(R.id.tvToolbarTitle).setText(R.string.add_bill)
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        etAmount = findViewById(R.id.etAmount)
        etNotes = findViewById(R.id.etNotes)
        spCategory = findViewById(R.id.spCategory)
        tvDate = findViewById(R.id.tvDate)

        tvDate.text = displayFormat.format(selectedDate.time)
        tvDate.setOnClickListener { pickDate() }

        findViewById<MaterialButton>(R.id.btnSave).setOnClickListener { saveBill() }
    }

    private fun pickDate() {
        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                selectedDate.set(Calendar.YEAR, year)
                selectedDate.set(Calendar.MONTH, month)
                selectedDate.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                tvDate.text = displayFormat.format(selectedDate.time)
            },
            selectedDate.get(Calendar.YEAR),
            selectedDate.get(Calendar.MONTH),
            selectedDate.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun saveBill() {
        val amountStr = etAmount.text.toString().trim()
        if (amountStr.isEmpty()) {
            etAmount.error = "Enter amount"
            etAmount.requestFocus()
            return
        }

        val amount = amountStr.toDoubleOrNull()
        if (amount == null) {
            etAmount.error = "Invalid amount"
            return
        }
        if (amount <= 0.0) {
            etAmount.error = "Amount must be greater than 0"
            return
        }

        val bill = Bill(
            amount = amount,
            category = spCategory.selectedItem?.toString() ?: "Other",
            dateMillis = selectedDate.timeInMillis,
            notes = etNotes.text.toString().trim()
        )

        val id = DatabaseHelper(this).addBill(bill)
        if (id > 0) {
            Toast.makeText(this, "Bill saved successfully", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Failed to save bill", Toast.LENGTH_SHORT).show()
        }
    }
}
