package com.akshita.taxmate.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.akshita.taxmate.R
import com.akshita.taxmate.models.Bill
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * RecyclerView adapter that renders a list of Bills.
 */
class BillAdapter(
    private val items: MutableList<Bill>,
    private val onLongClick: (Bill) -> Unit
) : RecyclerView.Adapter<BillAdapter.BillVH>() {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    class BillVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvCategory: TextView = view.findViewById(R.id.tvCategory)
        val tvNotes: TextView = view.findViewById(R.id.tvNotes)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BillVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_bill, parent, false)
        return BillVH(view)
    }

    override fun onBindViewHolder(holder: BillVH, position: Int) {
        val b = items[position]
        holder.tvCategory.text = b.category
        holder.tvAmount.text = String.format(Locale.getDefault(), "₹ %,.0f", b.amount)
        holder.tvDate.text = dateFormat.format(Date(b.dateMillis))

        if (b.notes.isBlank()) {
            holder.tvNotes.visibility = View.GONE
        } else {
            holder.tvNotes.visibility = View.VISIBLE
            holder.tvNotes.text = b.notes
        }

        holder.itemView.setOnLongClickListener {
            onLongClick(b)
            true
        }
    }

    override fun getItemCount(): Int = items.size

    fun replaceAll(newItems: List<Bill>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
