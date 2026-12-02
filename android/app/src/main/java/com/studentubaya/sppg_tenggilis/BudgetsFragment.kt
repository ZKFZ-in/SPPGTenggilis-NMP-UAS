package com.studentubaya.sppg_tenggilis

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.studentubaya.sppg_tenggilis.databinding.FragmentBudgetsBinding
import org.json.JSONObject

class BudgetsFragment : Fragment() {
    private lateinit var binding: FragmentBudgetsBinding
    private lateinit var budgetAdapter: BudgetAdapter
    private var userId: Int = 0
    var currentBalance: Double = 0.0
    private var budgets: ArrayList<Budget> = ArrayList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentBudgetsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val shared: SharedPreferences = requireActivity()
            .getSharedPreferences(requireActivity().packageName, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)

        budgetAdapter = BudgetAdapter(budgets, this)
        binding.rvBudgets.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBudgets.setHasFixedSize(true)
        binding.rvBudgets.adapter = budgetAdapter

        binding.fabAddBudget.setOnClickListener {
            var totalAllocated = 0.0
            for (b in budgets) {
                totalAllocated += b.limit_amount
            }
            val maxAvail = currentBalance - totalAllocated

            val intent = Intent(requireContext(), BudgetFormActivity::class.java)
            intent.putExtra(BudgetFormActivity.EXTRA_MAX_AVAILABLE, maxAvail)
            startActivity(intent)
        }
    }

    override fun onResume() {
        super.onResume()
        if (userId != 0) {
            loadBudgets()
        }
    }

    fun loadBudgets() {
        val q = Volley.newRequestQueue(requireContext())
        val url = "http://10.0.2.2/backend/get_budget.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                if (activity != null) {
                    Log.d("budget_api", response)
                    try {
                        val obj = JSONObject(response)
                        budgets.clear()
                        if (obj.getString("result") == "SUCCESS") {
                            if (obj.has("current_balance")) {
                                currentBalance = obj.getDouble("current_balance")
                            } else {
                                currentBalance = 0.0
                            }
                            val data = obj.getJSONArray("data")
                            val sType = object : TypeToken<ArrayList<Budget>>() {}.type
                            val parsed = Gson().fromJson(data.toString(), sType) as ArrayList<Budget>
                            budgets.addAll(parsed)
                        }
                        updateSummary()
                        updateList()
                    } catch (e: Exception) {
                        Log.e("budget_api", "JSON Error: ${e.message} | Raw: $response")
                        Toast.makeText(activity, "Format respons server tidak valid", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            Response.ErrorListener { error ->
                if (activity != null) {
                    var code = -1
                    if (error.networkResponse != null) {
                        code = error.networkResponse.statusCode
                    }
                    Log.e("budget_api", "HTTP $code: ${error.message}")
                    Toast.makeText(activity, "Gagal memuat anggaran (HTTP $code)", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun updateSummary() {
        var totalAllocated = 0.0
        for (b in budgets) {
            totalAllocated += b.limit_amount
        }

        val unallocated = currentBalance - totalAllocated
        var percent = 0
        if (currentBalance > 0) {
            percent = ((totalAllocated / currentBalance) * 100).toInt()
        }

        var progressValue = percent
        if (progressValue < 0) {
            progressValue = 0
        } else if (progressValue > 100) {
            progressValue = 100
        }

        binding.txtTotalLimit.text = rupiah(totalAllocated)
        binding.txtTotalSpent.text = "Saldo: ${rupiah(currentBalance)}"
        if (unallocated >= 0) {
            binding.txtTotalRemaining.text = "Belum diatur: ${rupiah(unallocated)}"
        } else {
            binding.txtTotalRemaining.text = "Over saldo: ${rupiah(-unallocated)}"
        }
        binding.txtOverallPercent.text = "$percent% dari saldo"
        binding.progressTotalBudget.progress = progressValue
    }

    private fun updateList() {
        budgetAdapter.notifyDataSetChanged()
        if (budgets.isEmpty()) {
            binding.txtEmptyBudget.visibility = View.VISIBLE
        } else {
            binding.txtEmptyBudget.visibility = View.GONE
        }
    }
}