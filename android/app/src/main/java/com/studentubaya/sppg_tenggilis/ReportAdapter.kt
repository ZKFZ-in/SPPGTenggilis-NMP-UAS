package com.studentubaya.sppg_tenggilis

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.studentubaya.sppg_tenggilis.databinding.RowReportDetailBinding

class ReportAdapter(val items: ArrayList<CategoryTotal>) :
    RecyclerView.Adapter<ReportAdapter.ReportViewHolder>() {

    class ReportViewHolder(val binding: RowReportDetailBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val binding = RowReportDetailBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ReportViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val item = items[position]
        with(holder.binding) {
            txtDetailName.text = item.name
            txtDetailPercent.text = "${item.percent}%"
            txtDetailAmount.text = rupiah(item.amount)
            progress.progress = item.percent
        }
    }
}