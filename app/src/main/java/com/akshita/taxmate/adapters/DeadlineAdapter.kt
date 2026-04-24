package com.akshita.taxmate.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.akshita.taxmate.R
import com.akshita.taxmate.models.Deadline
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * RecyclerView adapter that renders compliance deadlines.
 */
class DeadlineAdapter(
    private val items: MutableList<Deadline>,
    private val onToggle: (Deadline) -> Unit
) : RecyclerView.Adapter<DeadlineAdapter.DeadlineVH>() {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())

    class DeadlineVH(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvName)
        val tvDesc: TextView = view.findViewById(R.id.tvDesc)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val btnToggle: MaterialButton = view.findViewById(R.id.btnToggle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeadlineVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_deadline, parent, false)
        return DeadlineVH(view)
    }

    override fun onBindViewHolder(holder: DeadlineVH, position: Int) {
        val d = items[position]
        val ctx = holder.itemView.context

        holder.tvName.text = d.name
        holder.tvDesc.text = d.description
        holder.tvDate.text = dateFormat.format(Date(d.dateMillis))

        if (d.filed) {
            holder.tvStatus.setText(R.string.filed)
            holder.tvStatus.setBackgroundResource(R.drawable.bg_pill_success)
            holder.tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.success))
            holder.btnToggle.text = "Mark as Pending"
        } else {
            holder.tvStatus.setText(R.string.pending)
            holder.tvStatus.setBackgroundResource(R.drawable.bg_pill_warning)
            holder.tvStatus.setTextColor(ContextCompat.getColor(ctx, R.color.warning))
            holder.btnToggle.setText(R.string.mark_filed)
        }

        holder.btnToggle.setOnClickListener { onToggle(d) }
    }

    override fun getItemCount(): Int = items.size

    fun replaceAll(newItems: List<Deadline>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}
