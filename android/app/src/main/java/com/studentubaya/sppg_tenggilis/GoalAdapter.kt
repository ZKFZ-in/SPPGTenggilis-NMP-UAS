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
import com.squareup.picasso.Picasso
import com.studentubaya.sppg_tenggilis.databinding.CardGoalsBinding
import org.json.JSONObject

class GoalAdapter(
    val goals: ArrayList<Goal>,
    val fragment: GoalsFragment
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
        val ctx = holder.itemView.context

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
            val builder = Picasso.Builder(ctx)
            builder.listener { picasso, uri, exception ->
                exception.printStackTrace()
            }
            builder.build().load(item.image_url).into(holder.binding.imgGoalBanner)
        } else {
            holder.binding.imgGoalBanner.setImageResource(R.drawable.logo)
        }

        if (remaining <= 0) {
            holder.binding.txtGoalBadge.text = "Tercapai"
            holder.binding.txtGoalBadge.setTextColor(Color.parseColor("#15803D"))
            holder.binding.txtGoalBadge.setBackgroundColor(Color.parseColor("#DCFCE7"))
            holder.binding.txtGoalRemaining.text = "Target terpenuhi!"
        } else {
            holder.binding.txtGoalBadge.text = "Berjalan"
            holder.binding.txtGoalBadge.setTextColor(Color.parseColor("#D97706"))
            holder.binding.txtGoalBadge.setBackgroundColor(Color.parseColor("#FEF3C7"))
            holder.binding.txtGoalRemaining.text = "Kurang ${rupiah(remaining)}"
        }

        holder.binding.btnNabungGoal.setOnClickListener {
            val intent = Intent(ctx, NabungGoalActivity::class.java)
            intent.putExtra(NabungGoalActivity.EXTRA_GOAL, item)
            ctx.startActivity(intent)
        }

        holder.binding.btnEditGoal.setOnClickListener {
            val intent = Intent(ctx, GoalFormActivity::class.java)
            intent.putExtra(GoalFormActivity.EXTRA_GOAL, item)
            ctx.startActivity(intent)
        }

        holder.binding.btnDeleteGoal.setOnClickListener {
            val builder = AlertDialog.Builder(ctx)
            builder.setTitle("Hapus Target?")
            builder.setMessage("Target \"${item.title}\" akan dihapus.")
            builder.setPositiveButton("Hapus") { dialog, _ ->
                val q = Volley.newRequestQueue(ctx)
                val url = "http://10.0.2.2/backend/delete_goal.php"
                val stringRequest = object : StringRequest(
                    Request.Method.POST, url,
                    Response.Listener { response ->
                        val obj = JSONObject(response)
                        Toast.makeText(ctx, obj.getString("message"), Toast.LENGTH_SHORT).show()
                        if (obj.getString("result") == "SUCCESS") {
                            fragment.loadGoals()
                        }
                    },
                    Response.ErrorListener {
                        Toast.makeText(ctx, "Gagal menghapus target", Toast.LENGTH_SHORT).show()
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