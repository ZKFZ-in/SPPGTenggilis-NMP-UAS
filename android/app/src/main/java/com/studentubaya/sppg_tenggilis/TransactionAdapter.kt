package com.studentubaya.sppg_tenggilis

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.studentubaya.sppg_tenggilis.databinding.CardTransactionBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TransactionAdapter(val groups: ArrayList<TransactionGroup>) :
    RecyclerView.Adapter<TransactionAdapter.GroupViewHolder>() {

    class GroupViewHolder(val binding: CardTransactionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        val binding = CardTransactionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return GroupViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return groups.size
    }

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        val ctx = holder.itemView.context
        val green = Color.parseColor("#15803D")
        val red = Color.parseColor("#DC2626")
        val group = groups[position]

        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val todayStr = fmt.format(Calendar.getInstance().time)
        val hariIni = (group.date == todayStr)

        var total = 0.0
        for (item in group.items) {
            if (item.type == "Income") {
                total += item.amount
            } else {
                total -= item.amount
            }
        }

        with(holder.binding) {
            if (hariIni) {
                txtDot.setTextColor(Color.parseColor("#F59E0B"))
            } else {
                txtDot.setTextColor(Color.parseColor("#94A3B8"))
            }

            txtGroupDate.text = dateLabel(group.date)

            if (total >= 0) {
                txtGroupTotal.text = "Total: +" + rupiah(total)
                txtGroupTotal.setTextColor(green)
            } else {
                txtGroupTotal.text = "Total: -" + rupiah(-total)
                txtGroupTotal.setTextColor(red)
            }

            rvRows.layoutManager = LinearLayoutManager(ctx)
            rvRows.adapter = TransactionRowAdapter(group.items)
        }
    }
}