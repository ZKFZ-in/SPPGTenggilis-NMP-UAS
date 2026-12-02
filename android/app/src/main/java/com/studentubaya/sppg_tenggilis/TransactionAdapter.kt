package com.studentubaya.sppg_tenggilis

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.studentubaya.sppg_tenggilis.databinding.CardTransactionBinding
import com.studentubaya.sppg_tenggilis.databinding.RowTransactionBinding
import android.graphics.Color
import java.time.LocalDate

class TransactionAdapter(
    val groups: ArrayList<TransactionGroup>,
    val onItemClick: (Transaction) -> Unit,
    val onItemLongClick: (Transaction)->Unit):

    RecyclerView.Adapter<TransactionAdapter.GroupViewHolder>() {
    class GroupViewHolder(val binding: CardTransactionBinding):
            RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GroupViewHolder {
        val binding = CardTransactionBinding.inflate(
            LayoutInflater.from(parent.context),parent,false)
        return GroupViewHolder(binding)
    }

    override fun getItemCount() = groups.size

    override fun onBindViewHolder(holder: GroupViewHolder, position: Int) {
        val ctx = holder.itemView.context
        val green = ContextCompat.getColor(ctx, R.color.income_green)
        val red = ContextCompat.getColor(ctx,R.color.expense_red)
        val group = groups[position]
        val hariIni = LocalDate.parse(group.date)== LocalDate.now()

        with(holder.binding){
            txtDot.setTextColor(Color.parseColor(if (hariIni) "#F59E0B" else "#94A3B8"))
            txtGroupDate.text = dateLabel(group.date)
            val total = group.items.sumOf { if(it.type == "Income") it.amount else -it.amount }
            txtGroupTotal.text = "Total: " + (if (total >= 0) "+" else "-") + rupiah(Math.abs(total))
            txtGroupTotal.setTextColor(if (total >= 0) green else red)

            layoutRows.removeAllViews()
            group.items.forEachIndexed { index, t ->
                val row = RowTransactionBinding.inflate(LayoutInflater.from(ctx), layoutRows, false)
                row.txtTitle.text = t.title
                row.txtCategory.text =
                    if (t.is_split_bill == 1) "${t.category} • Split Bill" else t.category

                val isIncome = t.type == "Income"
                row.txtAmount.text = (if (isIncome) "+" else "-") + rupiah(t.amount)
                row.txtAmount.setTextColor(if (isIncome) green else red)

                row.divider.visibility = if (index == group.items.size - 1) View.GONE else View.VISIBLE
                row.root.setOnClickListener { onItemClick(t) }
                row.root.setOnLongClickListener {
                    onItemLongClick(t)
                    true
                }
                layoutRows.addView(row.root)
            }
        }
    }
}