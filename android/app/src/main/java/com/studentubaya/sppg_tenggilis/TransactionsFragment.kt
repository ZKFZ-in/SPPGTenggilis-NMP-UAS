package com.studentubaya.sppg_tenggilis

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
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
import com.studentubaya.sppg_tenggilis.databinding.FragmentTransactionsBinding
import org.json.JSONObject
import android.content.Intent

class  TransactionsFragment: Fragment(){
    private lateinit var  binding: FragmentTransactionsBinding
    private var userId=0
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

    private fun loadTransactions() {
        val q = Volley.newRequestQueue(activity)
        val url = "http://10.0.2.2/backend/get_transaction.php?id=$userId"

        val stringRequest = StringRequest(Request.Method.GET, url,
            Response.Listener<String> { response ->
                if (activity != null) {
                    Log.d("trx_api", response)
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        val data = obj.getJSONArray("data")
                        val sType = object : TypeToken<List<Transaction>>() { }.type
                        transactions = Gson().fromJson(data.toString(), sType) as ArrayList<Transaction>
                        updateSummary()
                        applyFilter()
                    } else {
                        Toast.makeText(activity, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                }
            },
            Response.ErrorListener {
                Log.e("trx_api", it.message.toString())
                if (activity != null) {
                    Toast.makeText(activity, "Gagal memuat transaksi", Toast.LENGTH_SHORT).show()
                }
            })
        q.add(stringRequest)
    }

    private fun updateSummary() {
        val income = transactions.filter { it.type == "Income" }.sumOf { it.amount }
        val expense = transactions.filter { it.type == "Expense" }.sumOf { it.amount }
        binding.txtIncomeShort.text = "+ " + rupiahShort(income)
        binding.txtIncomeFull.text = "+" + rupiah(income)
        binding.txtExpenseShort.text = "- " + rupiahShort(expense)
        binding.txtExpenseFull.text = "-" + rupiah(expense)
    }

    private fun applyFilter() {
        val filtered = transactions.filter {
            (filterType == "All" || it.type == filterType)
        }

        groups = ArrayList()
        for (t in filtered) {
            val last = groups.lastOrNull()
            if (last != null && last.date == t.transaction_date) {
                last.items.add(t)
            } else {
                groups.add(TransactionGroup(t.transaction_date, arrayListOf(t)))
            }
        }
        updateList()
    }

    private fun updateList() {
        with(binding.rvTransactions) {
            layoutManager = LinearLayoutManager(activity)
            setHasFixedSize(true)
            adapter = TransactionAdapter(groups, onItemClick = {
                t-> val intent = Intent(requireContext(), EditTransactionActivity::class.java)
                intent.putExtra("transaction",t)
                startActivity(intent)
            }, onItemLongClick={t->confirmDelete(t)})
        }
        binding.txtEmpty.visibility = if (groups.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun showActionDialog(t: Transaction) {
        AlertDialog.Builder(requireContext())
            .setTitle(t.title)
            .setItems(arrayOf("Detail", "Edit", "Hapus")) { _, which ->
                if (which == 2) {
                    confirmDelete(t)
                } else {
                    // nanti: buka Detail / EditTransactionActivity
                    Toast.makeText(activity, "Belum dibuat", Toast.LENGTH_SHORT).show()
                }
            }
            .show()
    }

    private fun confirmDelete(t: Transaction) {
        AlertDialog.Builder(requireContext())
            .setTitle("Hapus transaksi?")
            .setMessage("\"${t.title}\" akan dihapus permanen.")
            .setPositiveButton("Hapus") { _, _ -> deleteTransaction(t) }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteTransaction(t: Transaction) {
        val q = Volley.newRequestQueue(activity)
        val url = "http://10.0.2.2/backend/delete_transaction.php"
        val stringRequest = object : StringRequest(Request.Method.POST, url,
            Response.Listener<String> { response ->
                Log.d("trx_api", response)
                if (JSONObject(response).getString("result") == "SUCCESS") {
                    Toast.makeText(activity, "Transaksi dihapus", Toast.LENGTH_SHORT).show()
                    loadTransactions()
                }
            },
            Response.ErrorListener { Log.e("trx_api", it.message.toString()) }
        ) {
            override fun getParams() = hashMapOf(
                "id" to t.id.toString(),
                "user_id" to userId.toString()
            )
        }
        q.add(stringRequest)
    }
}