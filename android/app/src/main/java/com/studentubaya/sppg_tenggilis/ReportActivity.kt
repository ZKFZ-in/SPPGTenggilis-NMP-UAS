package com.studentubaya.sppg_tenggilis

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.studentubaya.sppg_tenggilis.databinding.ActivityReportBinding
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReportActivity : AppCompatActivity() {
    companion object {
        const val EXTRA_TARGET_TAB = "TARGET_TAB"
    }
    private lateinit var binding: ActivityReportBinding
    private var userId = 0
    private var bulanTahun = ""
    private var shareText = ""

    private var reportList: ArrayList<CategoryTotal> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityReportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val shared: SharedPreferences = getSharedPreferences(packageName, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)

        val cal = Calendar.getInstance()
        bulanTahun = SimpleDateFormat("MMM yyyy", Locale.getDefault()).format(cal.time)
        binding.txtMonth.text = bulanTahun

        binding.btnBack.setOnClickListener { finish() }

        binding.txtSemuaTransaksi.setOnClickListener {
            val intent = Intent()
            intent.putExtra(EXTRA_TARGET_TAB, 1)
            setResult(Activity.RESULT_OK, intent)
            finish()
        }

        binding.btnShare.setOnClickListener { shareReport() }
    }

    override fun onResume() {
        super.onResume()
        if (userId != 0) loadReport()
    }

    private fun loadReport() {
        val q = Volley.newRequestQueue(this)
        val url = "http://10.0.2.2/backend/get_transaction.php?id=$userId"

        val stringRequest = StringRequest(
            Request.Method.GET, url,
            Response.Listener<String> { response ->
                try {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        val sType = object : TypeToken<List<Transaction>>() {}.type
                        val data = Gson().fromJson(
                            obj.getJSONArray("data").toString(), sType
                        ) as ArrayList<Transaction>
                        buildReport(data)
                    } else {
                        showReport(ArrayList(), 0.0)
                    }
                } catch (e: Exception) {
                    Log.e("report_api", "JSON Error: ${e.message}")
                    showReport(ArrayList(), 0.0)
                }
            },
            Response.ErrorListener {
                Toast.makeText(this, "Gagal memuat laporan", Toast.LENGTH_SHORT).show()
            }
        )
        q.add(stringRequest)
    }

    private fun buildReport(data: List<Transaction>) {
        val cal = Calendar.getInstance()
        val prefix = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(cal.time)

        var total = 0.0
        val tempList: ArrayList<CategoryTotal> = ArrayList()

        for (t in data) {
            if (t.type == "Expense" && t.transaction_date.startsWith(prefix)) {
                total += t.amount

                var found = false
                for (item in tempList) {
                    if (item.name == t.category) {
                        item.amount += t.amount
                        found = true
                        break
                    }
                }
                if (!found) {
                    tempList.add(CategoryTotal(t.category, t.amount, 0))
                }
            }
        }

        for (i in 0 until tempList.size) {
            for (j in i + 1 until tempList.size) {
                if (tempList[j].amount > tempList[i].amount) {
                    val tukar = tempList[i]
                    tempList[i] = tempList[j]
                    tempList[j] = tukar
                }
            }
        }

        if (total > 0) {
            for (item in tempList) {
                item.percent = ((item.amount / total) * 100).toInt()
            }
        }
        showReport(tempList, total)
    }

    private fun showReport(items: ArrayList<CategoryTotal>, total: Double) {
        binding.txtTotal.text = rupiah(total)
        reportList.clear()
        reportList.addAll(items)

        binding.rvReport.layoutManager = LinearLayoutManager(this)
        binding.rvReport.setHasFixedSize(true)
        binding.rvReport.adapter = ReportAdapter(reportList)

        if (reportList.isEmpty() || total <= 0) {
            binding.txtEmpty.visibility = View.VISIBLE
            shareText = ""
            return
        }
        binding.txtEmpty.visibility = View.GONE

        var teks = "Laporan Pengeluaran $bulanTahun\n"
        teks += "Total: ${rupiah(total)}\n\n"
        for (item in reportList) {
            teks += "- ${item.name}: ${rupiah(item.amount)} (${item.percent}%)\n"
        }
        shareText = teks
    }

    private fun shareReport() {
        if (shareText.isEmpty()) {
            Toast.makeText(this, "Belum ada data untuk dibagikan", Toast.LENGTH_SHORT).show()
            return
        }
        val sendIntent = Intent()
        sendIntent.action = Intent.ACTION_SEND
        sendIntent.putExtra(Intent.EXTRA_SUBJECT, "Laporan Pengeluaran $bulanTahun")
        sendIntent.putExtra(Intent.EXTRA_TEXT, shareText)
        sendIntent.type = "text/plain"
        val shareIntent = Intent.createChooser(sendIntent, "Bagikan laporan via")
        startActivity(shareIntent)
    }
}