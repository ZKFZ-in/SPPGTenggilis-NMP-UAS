package com.studentubaya.sppg_tenggilis

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.studentubaya.sppg_tenggilis.databinding.RowTransactionBinding

class TransactionRowAdapter(val items: ArrayList<Transaction>) :
    RecyclerView.Adapter<TransactionRowAdapter.RowViewHolder>() {

    class RowViewHolder(val binding: RowTransactionBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RowViewHolder {
        val binding = RowTransactionBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RowViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RowViewHolder, position: Int) {
        val t = items[position]
        val ctx = holder.itemView.context

        with(holder.binding) {
            txtTitle.text = t.title
            if (t.is_split_bill == 1) {
                txtCategory.text = "${t.category} • Split Bill"
            } else {
                txtCategory.text = t.category
            }

            if (t.type == "Income") {
                txtAmount.text = "+" + rupiah(t.amount)
                txtAmount.setTextColor(Color.parseColor("#15803D"))
            } else {
                txtAmount.text = "-" + rupiah(t.amount)
                txtAmount.setTextColor(Color.parseColor("#DC2626"))
            }

            if (position == items.size - 1) {
                divider.visibility = View.GONE
            } else {
                divider.visibility = View.VISIBLE
            }

            root.setOnClickListener {
                val intent = Intent(ctx, TransactionDetailActivity::class.java)
                intent.putExtra(TransactionDetailActivity.EXTRA_TRANSACTION, t)
                ctx.startActivity(intent)
            }
        }
    }
}