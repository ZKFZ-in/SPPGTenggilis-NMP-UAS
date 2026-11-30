package com.studentubaya.sppg_tenggilis

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.squareup.picasso.Picasso
import com.studentubaya.sppg_tenggilis.databinding.CardGoalsBinding

class GoalAdapter(
    private val goals: ArrayList<Goal>,
    private val onItemClick: (Goal) -> Unit,
    private val onItemLongClick: (Goal) -> Unit
) : RecyclerView.Adapter<GoalAdapter.GoalViewHolder>() {

    class GoalViewHolder(val binding: CardGoalsBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GoalViewHolder {
        val binding = CardGoalsBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return GoalViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return goals.size
    }

    override fun onBindViewHolder(holder: GoalViewHolder, position: Int) {
        val item = goals[position]

        var percent = 0
        if (item.target_amount > 0) {
            percent = ((item.current_amount / item.target_amount) * 100).toInt()
        }

        var progressValue = percent
        if (progressValue < 0) {
            progressValue = 0
        } else if (progressValue > 100) {
            progressValue = 100
        }

        val remaining = item.target_amount - item.current_amount

        holder.binding.txtGoalItemTitle.text = item.title
        holder.binding.txtGoalCurrent.text = rupiah(item.current_amount)
        holder.binding.txtGoalTarget.text = "/ ${rupiah(item.target_amount)}"
        holder.binding.txtGoalPercent.text = "$percent%"
        holder.binding.progressGoalItem.progress = progressValue

        if (item.image_url.isNotEmpty()) {
            Picasso.get()
                .load(item.image_url)
                .placeholder(R.drawable.logo)
                .error(R.drawable.logo)
                .into(holder.binding.imgGoalBanner)
        } else {
            holder.binding.imgGoalBanner.setImageResource(R.drawable.logo)
        }

        if (remaining <= 0) {
            holder.binding.txtGoalBadge.text = "Tercapai"
            holder.binding.txtGoalBadge.setTextColor(Color.parseColor("#15803D"))
            holder.binding.txtGoalBadge.setBackgroundColor(Color.parseColor("#DCFCE7"))
            holder.binding.progressGoalItem.progressTintList =
                ColorStateList.valueOf(Color.parseColor("#15803D"))
            holder.binding.txtGoalRemaining.text = "Target terpenuhi! Ketuk untuk tambah lagi"
        } else {
            holder.binding.txtGoalBadge.text = "Berjalan"
            holder.binding.txtGoalBadge.setTextColor(Color.parseColor("#D97706"))
            holder.binding.txtGoalBadge.setBackgroundColor(Color.parseColor("#FEF3C7"))
            holder.binding.progressGoalItem.progressTintList =
                ColorStateList.valueOf(Color.parseColor("#2E628C"))
            holder.binding.txtGoalRemaining.text = "Kurang ${rupiah(remaining)} • Ketuk untuk nabung"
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