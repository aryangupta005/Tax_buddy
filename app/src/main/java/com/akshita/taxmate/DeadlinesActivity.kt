package com.akshita.taxmate

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.akshita.taxmate.adapters.DeadlineAdapter
import com.akshita.taxmate.db.DatabaseHelper

/**
 * Section 4 (B) — Compliance Deadlines.
 * Shows pre-loaded ITR / GST / Advance Tax / TDS deadlines and lets the
 * user toggle them between "Filed" and "Pending".
 */
class DeadlinesActivity : AppCompatActivity() {

    private lateinit var db: DatabaseHelper
    private lateinit var adapter: DeadlineAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_deadlines)

        findViewById<TextView>(R.id.tvToolbarTitle).setText(R.string.deadlines_title)
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        db = DatabaseHelper(this)

        val rv = findViewById<RecyclerView>(R.id.rvDeadlines)
        adapter = DeadlineAdapter(mutableListOf()) { d ->
            db.setDeadlineFiled(d.id, !d.filed)
            loadDeadlines()
        }
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = adapter

        loadDeadlines()
    }

    private fun loadDeadlines() {
        adapter.replaceAll(db.getAllDeadlines())
    }
}
