package com.studentubaya.sppg_tenggilis

import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.studentubaya.sppg_tenggilis.databinding.CardBudgetsBinding
import org.json.JSONObject

class BudgetAdapter(
    val budgets: ArrayList<Budget>,
    val fragment: BudgetsFragment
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
        val ctx = holder.itemView.context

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
            holder.binding.txtBudgetRemaining.text = "Lebih ${rupiah(-remaining)}"
            holder.binding.txtBudgetRemaining.setTextColor(Color.parseColor("#DC2626"))
        }

        if (percent >= 100) {
            holder.binding.txtBudgetStatus.text = "Over Budget"
            holder.binding.txtBudgetStatus.setTextColor(Color.parseColor("#DC2626"))
            holder.binding.txtBudgetStatus.setBackgroundColor(Color.parseColor("#FEE2E2"))
        } else if (percent >= 75) {
            holder.binding.txtBudgetStatus.text = "Hampir Habis"
            holder.binding.txtBudgetStatus.setTextColor(Color.parseColor("#D97706"))
            holder.binding.txtBudgetStatus.setBackgroundColor(Color.parseColor("#FEF3C7"))
        } else {
            holder.binding.txtBudgetStatus.text = "Aman"
            holder.binding.txtBudgetStatus.setTextColor(Color.parseColor("#15803D"))
            holder.binding.txtBudgetStatus.setBackgroundColor(Color.parseColor("#DCFCE7"))
        }

        holder.binding.btnEditBudget.setOnClickListener {
            var allocatedOthers = 0.0
            for (b in budgets) {
                if (b.id != item.id) {
                    allocatedOthers += b.limit_amount
                }
            }
            val maxAvail = fragment.currentBalance - allocatedOthers

            val intent = Intent(ctx, BudgetFormActivity::class.java)
            intent.putExtra(BudgetFormActivity.EXTRA_BUDGET, item)
            intent.putExtra(BudgetFormActivity.EXTRA_MAX_AVAILABLE, maxAvail)
            ctx.startActivity(intent)
        }

        holder.binding.btnDeleteBudget.setOnClickListener {
            val builder = AlertDialog.Builder(ctx)
            builder.setTitle("Hapus Alokasi Dana?")
            builder.setMessage("Alokasi Dana kategori \"${item.category}\" akan dihapus.")
            builder.setPositiveButton("Hapus") { dialog, _ ->
                val q = Volley.newRequestQueue(ctx)
                val url = "http://10.0.2.2/backend/delete_budget.php"
                val stringRequest = object : StringRequest(
                    Request.Method.POST, url,
                    Response.Listener { response ->
                        val obj = JSONObject(response)
                        Toast.makeText(ctx, obj.getString("message"), Toast.LENGTH_SHORT).show()
                        if (obj.getString("result") == "SUCCESS") {
                            fragment.loadBudgets()
                        }
                    },
                    Response.ErrorListener {
                        Toast.makeText(ctx, "Gagal menghapus alokasi dana", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    override fun getParams(): MutableMap<String, String> {
                        val params = HashMap<String, String>()
                        params["id"] = item.id.toString()
                        params["user_id"] = item.user_id.toString()
                        return params
                    }
                }
                q.add(stringRequest)
                dialog.dismiss()
            }
            builder.setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            builder.create().show()
        }
    }
}