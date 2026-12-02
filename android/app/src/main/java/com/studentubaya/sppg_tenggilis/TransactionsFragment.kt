package com.studentubaya.sppg_tenggilis

import android.content.Context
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
import com.studentubaya.sppg_tenggilis.databinding.FragmentTransactionsBinding
import org.json.JSONObject
import android.content.Intent

class  TransactionsFragment: Fragment(){
    private lateinit var binding: FragmentTransactionsBinding
    private var userId = 0
    var transactions: ArrayList<Transaction> = ArrayList()
    var groups: ArrayList<TransactionGroup> = ArrayList()
    var filterType = "All"

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?,
                              savedInstanceState: Bundle?): View? {
        binding = FragmentTransactionsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val shared: SharedPreferences = requireActivity()
            .getSharedPreferences(requireActivity().packageName, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)

        binding.rgType.setOnCheckedChangeListener { _, checkedId ->
            filterType = when (checkedId) {
                R.id.rbIncome -> "Income"
                R.id.rbExpense -> "Expense"
                else -> "All"
            }
            applyFilter()
        }

        binding.fabAdd.setOnClickListener {
            startActivity(Intent(requireContext(), AddTransactionActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        if (userId != 0) loadTransactions()
    }

    fun loadTransactions() {
        val q = Volley.newRequestQueue(activity)
        val url = "http://10.0.2.2/backend/get_transaction.php?id=$userId"

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            Response.Listener<String> { response ->
                if (activity != null) {
                    Log.d("trx_api", response)
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        val data = obj.getJSONArray("data")
                        val sType = object : TypeToken<List<Transaction>>() {}.type
                        transactions = Gson().fromJson(data.toString(), sType) as ArrayList<Transaction>
                        updateSummary()
                        applyFilter()
                    } else {
                        transactions.clear()
                        updateSummary()
                        applyFilter()
                    }
                }
            },
            Response.ErrorListener {
                if (activity != null) {
                    Toast.makeText(activity, "Gagal memuat transaksi", Toast.LENGTH_SHORT).show()
                }
            }
        )
        q.add(stringRequest)
    }

    private fun updateSummary() {
        var income = 0.0
        var expense = 0.0
        for (t in transactions) {
            if (t.type == "Income") {
                income += t.amount
            } else {
                expense += t.amount
            }
        }
        binding.txtIncomeShort.text = "+ " + rupiahShort(income)
        binding.txtIncomeFull.text = "+" + rupiah(income)
        binding.txtExpenseShort.text = "- " + rupiahShort(expense)
        binding.txtExpenseFull.text = "-" + rupiah(expense)
    }

    private fun applyFilter() {
        groups = ArrayList()
        for (t in transactions) {
            if (filterType == "All" || t.type == filterType) {
                if (groups.size > 0 && groups[groups.size - 1].date == t.transaction_date) {
                    groups[groups.size - 1].items.add(t)
                } else {
                    val listBaru = ArrayList<Transaction>()
                    listBaru.add(t)
                    groups.add(TransactionGroup(t.transaction_date, listBaru))
                }
            }
        }
        updateList()
    }

    private fun updateList() {
        with(binding.rvTransactions) {
            layoutManager = LinearLayoutManager(activity)
            setHasFixedSize(true)
            adapter = TransactionAdapter(groups)
        }
        if (groups.isEmpty()) {
            binding.txtEmpty.visibility = View.VISIBLE
        } else {
            binding.txtEmpty.visibility = View.GONE
        }
    }
}