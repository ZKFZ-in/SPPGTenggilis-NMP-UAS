package com.studentubaya.sppg_tenggilis

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.studentubaya.sppg_tenggilis.databinding.FragmentReportBinding
import com.studentubaya.sppg_tenggilis.databinding.RowReportBinding
import com.studentubaya.sppg_tenggilis.databinding.RowReportDetailBinding
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

class ReportFragment : Fragment() {
    private lateinit var  binding: FragmentReportBinding
    private var userId=0
    private var bulanTahun=""
    private var shareText=""

    private val warna = intArrayOf(
        Color.parseColor("#F59E0B"),
        Color.parseColor("#3D6379"),
        Color.parseColor("#F7E8A0"),
        Color.parseColor("#B72A4E"),
        Color.parseColor("#D8C4B0")
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = FragmentReportBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val shared: SharedPreferences = requireActivity().getSharedPreferences(
            requireActivity().packageName,Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID,0)
        bulanTahun = SimpleDateFormat("MMM yyyy", Locale.forLanguageTag("id-ID")).format(Date())
        binding.txtMonth.text = bulanTahun

        binding.btnBack.setOnClickListener { parentFragmentManager.popBackStack() }

        binding.txtSemuaTransaksi.setOnClickListener {
            (requireActivity() as MainActivity).goToTab(1)
        }
    }

    override fun onResume() {
        super.onResume()
        if (userId != 0) loadReport()
    }

    private fun loadReport(){
        val q = Volley.newRequestQueue(activity)
        val url = "http://10.0.2.2/backend/get_transaction.php?id=$userId"


        val stringRequest = StringRequest(Request.Method.GET, url,
            Response.Listener<String> { response ->
                if (activity != null) {
                    val obj = JSONObject(response)
                    if (obj.getString("result") == "SUCCESS") {
                        val sType = object : TypeToken<List<Transaction>>() { }.type
                        val data: List<Transaction> =
                            Gson().fromJson(obj.getJSONArray("data").toString(), sType)
                        buildReport(data)
                    } else {
                        Toast.makeText(activity, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    }
                }
            },
            Response.ErrorListener {
                if (activity != null) {
                    Toast.makeText(activity, "Gagal memuat laporan", Toast.LENGTH_SHORT).show()
                }
            })
        q.add(stringRequest)
    }

    private fun buildReport(data: List<Transaction>){
        val prefix = LocalDate.now().toString().substring(0, 7)
        val pengeluaran = data.filter {
            it.type == "Expense" && it.transaction_date.startsWith(prefix)
        }
        val total = pengeluaran.sumOf { it.amount }

        val urut = pengeluaran
            .groupBy { it.category }
            .map { CategoryTotal(it.key, it.value.sumOf { t -> t.amount }) }
            .sortedByDescending { it.amount }

        val items = if (urut.size > 5) {
            urut.take(4) + CategoryTotal("Lain-lain", urut.drop(4).sumOf { it.amount })
        } else {
            urut
        }
        showReport(items, total)
    }

    private fun showReport(items: List<CategoryTotal>, total: Double){
        binding.txtTotal.text = rupiah(total)
        binding.layoutBar.removeAllViews()
        binding.layoutLegend.removeAllViews()
        binding.layoutDetail.removeAllViews()

        if (items.isEmpty() || total <= 0) {
            binding.txtEmpty.visibility = View.VISIBLE
            shareText = ""
            return
        }
        binding.txtEmpty.visibility = View.GONE

        val teks = StringBuilder()
        teks.append("Laporan Pengeluaran $bulanTahun\n")
        teks.append("Total: ${rupiah(total)}\n\n")

        items.forEachIndexed { i, item ->
            val color = warna[i % warna.size]
            val persen = item.amount / total * 100

            val segmen = View(requireContext())
            segmen.setBackgroundColor(color)
            segmen.layoutParams = LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, persen.toFloat())
            binding.layoutBar.addView(segmen)

            val report = RowReportBinding.inflate(layoutInflater, binding.layoutLegend, false)
            report.txtDot.setTextColor(color)
            report.txtName.text = item.name
            report.txtPercent.text = "${Math.round(persen)}%"
            report.txtAmountShort.text =
                "Rp " + String.format(Locale.US, "%.1f", item.amount / 1000) + "k"
            binding.layoutLegend.addView(report.root)

            val detail = RowReportDetailBinding.inflate(layoutInflater, binding.layoutDetail, false)
            detail.txtDetailName.text = item.name
            detail.txtDetailAmount.text = rupiah(item.amount)
            detail.progress.progress = Math.round(persen).toInt()
            detail.progress.progressTintList = ColorStateList.valueOf(color)
            binding.layoutDetail.addView(detail.root)

            teks.append("- ${item.name}: ${rupiah(item.amount)} (${Math.round(persen)}%)\n")
        }
        shareText = teks.toString()
    }

    private fun shareReport() {
        if (shareText.isEmpty()) {
            Toast.makeText(activity, "Belum ada data untuk dibagikan", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_SEND)
        intent.type = "text/plain"
        intent.putExtra(Intent.EXTRA_SUBJECT, "Laporan Pengeluaran $bulanTahun")
        intent.putExtra(Intent.EXTRA_TEXT, shareText)
        startActivity(Intent.createChooser(intent, "Bagikan laporan via"))
    }
}