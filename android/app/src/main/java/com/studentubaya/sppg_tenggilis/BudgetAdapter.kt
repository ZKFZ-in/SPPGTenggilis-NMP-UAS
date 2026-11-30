package com.studentubaya.sppg_tenggilis

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.studentubaya.sppg_tenggilis.databinding.CardBudgetsBinding
import kotlin.math.abs

class BudgetAdapter(
    private val budgets: ArrayList<Budget>,
    private val onItemClick: (Budget) -> Unit,
    private val onItemLongClick: (Budget) -> Unit
) : RecyclerView.Adapter<BudgetAdapter.BudgetViewHolder>() {

    class BudgetViewHolder(val binding: CardBudgetsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BudgetViewHolder {
        val binding = CardBudgetsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return BudgetViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return budgets.size
    }

    override fun onBindViewHolder(holder: BudgetViewHolder, position: Int) {
        val item = budgets[position]

        var percent = 0
        if (item.limit_amount > 0) {
            percent = ((item.spent_amount / item.limit_amount) * 100).toInt()
        }

        var progressValue = percent
        if (progressValue < 0) {
            progressValue = 0
        } else if (progressValue > 100) {
            progressValue = 100
        }

        val remaining = item.limit_amount - item.spent_amount

        holder.binding.txtBudgetCategory.text = item.category
        holder.binding.txtBudgetSpent.text = rupiah(item.spent_amount)
        holder.binding.txtBudgetLimit.text = "/ ${rupiah(item.limit_amount)}"
        holder.binding.txtBudgetPercent.text = "$percent%"
        holder.binding.progressBudgetItem.progress = progressValue

        if (remaining >= 0) {
            holder.binding.txtBudgetRemaining.text = "Sisa ${rupiah(remaining)}"
            holder.binding.txtBudgetRemaining.setTextColor(Color.parseColor("#475569"))
        } else {
            holder.binding.txtBudgetRemaining.text = "Lebih ${rupiah(abs(remaining))}"
            holder.binding.txtBudgetRemaining.setTextColor(Color.parseColor("#DC2626"))
        }

        if (percent >= 100) {
            holder.binding.txtBudgetStatus.text = "Over Budget"
            holder.binding.txtBudgetStatus.setTextColor(Color.parseColor("#DC2626"))
            holder.binding.txtBudgetStatus.setBackgroundColor(Color.parseColor("#FEE2E2"))
            holder.binding.progressBudgetItem.progressTintList =
                ColorStateList.valueOf(Color.parseColor("#DC2626"))
        } else if (percent >= 25) {
            holder.binding.txtBudgetStatus.text = "Hampir Habis"
            holder.binding.txtBudgetStatus.setTextColor(Color.parseColor("#D97706"))
            holder.binding.txtBudgetStatus.setBackgroundColor(Color.parseColor("#FEF3C7"))
            holder.binding.progressBudgetItem.progressTintList =
                ColorStateList.valueOf(Color.parseColor("#F59E0B"))
        } else {
            holder.binding.txtBudgetStatus.text = "Aman"
            holder.binding.txtBudgetStatus.setTextColor(Color.parseColor("#15803D"))
            holder.binding.txtBudgetStatus.setBackgroundColor(Color.parseColor("#DCFCE7"))
            holder.binding.progressBudgetItem.progressTintList =
                ColorStateList.valueOf(Color.parseColor("#15803D"))
        }

        holder.binding.root.setOnClickListener {
            onItemClick(item)
        }

        holder.binding.root.setOnLongClickListener {
            onItemLongClick(item)
            true
        }
    }
}