package com.studentubaya.sppg_tenggilis

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.studentubaya.sppg_tenggilis.databinding.DialogBudgetsBinding
import com.studentubaya.sppg_tenggilis.databinding.FragmentBudgetsBinding
import org.json.JSONObject

class BudgetsFragment : Fragment() {
    private lateinit var binding: FragmentBudgetsBinding
    private lateinit var budgetAdapter: BudgetAdapter
    private var userId: Int = 0
    private var currentBalance: Double = 0.0
    private var budgets: ArrayList<Budget> = ArrayList()
    private var kategoriList: ArrayList<String> = ArrayList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentBudgetsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        kategoriList.clear()
        kategoriList.add("Makan dan Minum")
        kategoriList.add("Transportasi")
        kategoriList.add("Belanja")
        kategoriList.add("Hiburan")
        kategoriList.add("Tagihan & Topup")
        kategoriList.add("Investasi")
        kategoriList.add("Lainnya")

        val shared: SharedPreferences = requireActivity()
            .getSharedPreferences(requireActivity().packageName, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)

        budgetAdapter = BudgetAdapter(
            budgets,
            onItemClick = { budget ->
                showBudgetDialog(budget)
            },
            onItemLongClick = { budget ->
                confirmDelete(budget)
            }
        )
        binding.rvBudgets.layoutManager = LinearLayoutManager(requireContext())
        binding.rvBudgets.setHasFixedSize(true)
        binding.rvBudgets.adapter = budgetAdapter

        binding.fabAddBudget.setOnClickListener {
            showBudgetDialog(null)
        }
    }

    override fun onResume() {
        super.onResume()
        if (userId != 0) {
            loadBudgets()
        }
    }

    private fun loadBudgets() {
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
        stringRequest.setShouldCache(false)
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

    private fun showBudgetDialog(existingBudget: Budget?) {
        val dialogBinding = DialogBudgetsBinding.inflate(layoutInflater)

        val spinnerAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            kategoriList
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        dialogBinding.spBudgetCategory.adapter = spinnerAdapter

        if (existingBudget != null) {
            val idx = kategoriList.indexOf(existingBudget.category)
            if (idx >= 0) {
                dialogBinding.spBudgetCategory.setSelection(idx)
            }
            dialogBinding.spBudgetCategory.isEnabled = false
            dialogBinding.etBudgetLimit.setText(existingBudget.limit_amount.toLong().toString())
        }

        var allocatedOthers = 0.0
        for (b in budgets) {
            if (existingBudget == null || b.id != existingBudget.id) {
                allocatedOthers += b.limit_amount
            }
        }

        var maxAvailable = currentBalance - allocatedOthers
        if (maxAvailable < 0.0) {
            maxAvailable = 0.0
        }
        dialogBinding.txtAvailableBalance.text =
            "Saldo tersedia untuk dialokasikan: ${rupiah(maxAvailable)}"

        var title = "Tambah Anggaran"
        if (existingBudget != null) {
            title = "Ubah Batas Anggaran"
        }

        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(title)
        builder.setView(dialogBinding.root)
        builder.setPositiveButton("Simpan") { _, _ ->
            val category = kategoriList[dialogBinding.spBudgetCategory.selectedItemPosition]
            val limitStr = dialogBinding.etBudgetLimit.text.toString().trim()
            val limitVal = limitStr.toDoubleOrNull()

            var existingSameCat: Budget? = null
            for (b in budgets) {
                if (b.category == category) {
                    existingSameCat = b
                    break
                }
            }

            var actualAllocatedOthers = 0.0
            for (b in budgets) {
                if (existingBudget != null) {
                    if (b.id != existingBudget.id) {
                        actualAllocatedOthers += b.limit_amount
                    }
                } else if (existingSameCat != null) {
                    if (b.id != existingSameCat.id) {
                        actualAllocatedOthers += b.limit_amount
                    }
                } else {
                    actualAllocatedOthers += b.limit_amount
                }
            }

            var actualMaxAllowed = currentBalance - actualAllocatedOthers
            if (actualMaxAllowed < 0.0) {
                actualMaxAllowed = 0.0
            }

            if (limitVal == null || limitVal <= 0) {
                Toast.makeText(activity, "Nominal anggaran harus lebih dari 0", Toast.LENGTH_SHORT).show()
            } else if (limitVal > actualMaxAllowed) {
                Toast.makeText(
                    activity,
                    "Gagal! Nominal melebihi sisa saldo (${rupiah(actualMaxAllowed)})",
                    Toast.LENGTH_LONG
                ).show()
            } else if (existingBudget == null) {
                saveBudget(category, limitVal)
            } else {
                updateBudget(existingBudget.id, limitVal)
            }
        }
        builder.setNegativeButton("Batal", null)
        builder.create().show()
    }

    private fun saveBudget(category: String, limitAmount: Double) {
        val q = Volley.newRequestQueue(requireContext())
        val url = "http://10.0.2.2/backend/add_budget.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                if (activity != null) {
                    val obj = JSONObject(response)
                    Toast.makeText(activity, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    if (obj.getString("result") == "SUCCESS") {
                        loadBudgets()
                    }
                }
            },
            Response.ErrorListener {
                if (activity != null) {
                    Toast.makeText(activity, "Gagal menyimpan anggaran", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                params["category"] = category
                params["limit_amount"] = limitAmount.toString()
                return params
            }
        }
        stringRequest.setShouldCache(false)
        q.add(stringRequest)
    }

    private fun updateBudget(budgetId: Int, limitAmount: Double) {
        val q = Volley.newRequestQueue(requireContext())
        val url = "http://10.0.2.2/backend/update_budget.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                if (activity != null) {
                    val obj = JSONObject(response)
                    Toast.makeText(activity, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    if (obj.getString("result") == "SUCCESS") {
                        loadBudgets()
                    }
                }
            },
            Response.ErrorListener {
                if (activity != null) {
                    Toast.makeText(activity, "Gagal memperbarui anggaran", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = budgetId.toString()
                params["user_id"] = userId.toString()
                params["limit_amount"] = limitAmount.toString()
                return params
            }
        }
        stringRequest.setShouldCache(false)
        q.add(stringRequest)
    }

    private fun confirmDelete(budget: Budget) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Hapus Anggaran?")
        builder.setMessage("Anggaran kategori \"${budget.category}\" akan dihapus.")
        builder.setPositiveButton("Hapus") { _, _ ->
            deleteBudget(budget.id)
        }
        builder.setNegativeButton("Batal", null)
        builder.create().show()
    }

    private fun deleteBudget(budgetId: Int) {
        val q = Volley.newRequestQueue(requireContext())
        val url = "http://10.0.2.2/backend/delete_budget.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                if (activity != null) {
                    val obj = JSONObject(response)
                    Toast.makeText(activity, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    if (obj.getString("result") == "SUCCESS") {
                        loadBudgets()
                    }
                }
            },
            Response.ErrorListener {
                if (activity != null) {
                    Toast.makeText(activity, "Gagal menghapus anggaran", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = budgetId.toString()
                params["user_id"] = userId.toString()
                return params
            }
        }
        stringRequest.setShouldCache(false)
        q.add(stringRequest)
    }
}