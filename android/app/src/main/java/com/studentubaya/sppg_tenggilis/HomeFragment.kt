package com.studentubaya.sppg_tenggilis

import android.app.DatePickerDialog
import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.android.volley.Request
import com.android.volley.Response
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley
import com.studentubaya.sppg_tenggilis.databinding.FragmentHomeBinding
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [HomeFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding
    private var userId: Int = 0
    private var currentBalance: Double = 0.0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Ambil session user dari shared preference
        val sharedFile = requireActivity().packageName
        val shared: SharedPreferences = requireActivity().getSharedPreferences(sharedFile, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)
        val fullName = shared.getString(LoginActivity.FULL_NAME, "User")

        // Tombol update saldo yang di card atas
        binding.btnUpdateSaldo.setOnClickListener {
            Toast.makeText(activity, "Sabar bro, belum dicoding ini hehe", Toast.LENGTH_SHORT).show()
        }

        // Tombol kalender di survival mode
        binding.btnSetSurvival.setOnClickListener {
            showDatePicker()
        }

        // shortcut tools2nya yang ada 4
        binding.btnToolCatat.setOnClickListener {
            Toast.makeText(activity, "Sabar bro, belum dicoding ini hehe", Toast.LENGTH_SHORT).show()
        }

        binding.btnToolSplitBill.setOnClickListener {
            Toast.makeText(activity, "Sabar bro, belum dicoding ini hehe", Toast.LENGTH_SHORT).show()
        }

        binding.btnToolKiriman.setOnClickListener {
            Toast.makeText(activity, "Sabar bro, belum dicoding ini hehe", Toast.LENGTH_SHORT).show()
        }

        binding.btnToolLaporan.setOnClickListener {
            Toast.makeText(activity, "Sabar bro, belum dicoding ini hehe", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        if(userId != 0) {
            loadHomeSummary()
        }
    }

    private fun loadHomeSummary() {
        val q = Volley.newRequestQueue(activity)
        // url emulator
        val url = "http://10.0.2.2/backend/get_home_summary.php"
        // url real device, ganti pake ip laptop sendiri2 ya
        // val url = "http://192.168.x.x/backend/login.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                if(activity != null) {
                    Log.d("home_api", response)
                    try {
                        val obj = JSONObject(response)
                        if (obj.getString("result") == "SUCCESS") {
                            val dataArray = obj.getJSONArray("data")
                            val data = dataArray.getJSONObject(0)

                            val balance = data.getDouble("current_balance")
                            currentBalance = balance
                            val income = data.getDouble("total_income")
                            val expense = data.getDouble("total_expense")
                            val daysRemaining = data.getInt("days_remaining")
                            val dailyLimit = data.getDouble("daily_limit")
                            val healthPercent = data.getInt("health_percent")

                            // Cek apa next_payday_date Null di db?
                            var paydayDate = ""
                            if (!data.isNull("next_payday_date")) {
                                paydayDate = data.getString("next_payday_date")
                            }

                            // cek backend dah kirim total saving sama total investment
                            var savings = 0.0
                            if (data.has("total_savings") && !data.isNull("total_savings")) {
                                savings = data.getDouble("total_savings")
                            }

                            var investment = 0.0
                            if (data.has("total_investment") && !data.isNull("total_investment")) {
                                investment = data.getDouble("total_investment")
                            }

                            binding.txtBalance.text = formatRupiah(balance)
                            binding.txtDailyLimit.text = formatRupiah(dailyLimit)
                            binding.progressSurvival.progress = healthPercent

                            binding.txtIncome.text = formatRupiah(income)
                            binding.txtExpense.text = formatRupiah(expense)
                            binding.txtSavings.text = formatRupiah(savings)
                            binding.txtInvestment.text = formatRupiah(investment)

                            if(paydayDate == "" || paydayDate == "-") {
                                binding.txtSurvivalInfo.text = "Belum diset, klik tombol kalender ya bro..."
                            } else {
                                binding.txtSurvivalInfo.text = "Sisa $daysRemaining hari lagi. Kiriman: $paydayDate"
                            }
                        } else {
                            val msg = obj.getString("message")
                            Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Log.e("home_api", "JSON ERROR: ${e.message}")
                    }
                }
            },
            Response.ErrorListener { error ->
                if(activity != null) {
                    val statusCode = error.networkResponse?.statusCode
                    Log.e("home_api", "Error: $error | Status: $statusCode")
                    Toast.makeText(activity, "Gagal baca data dashboard", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams() = hashMapOf(
                "user_id" to userId.toString()
            )
        }
        q.add(stringRequest)
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance()
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH)
        val day = cal.get(Calendar.DAY_OF_MONTH)

        val dpd =
            DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
                val monthStr = (selectedMonth + 1).toString().padStart(2, '0')
                val dayStr = selectedDay.toString().padStart(2, '0')
                val formattedDate = "$selectedYear-$monthStr-$dayStr"

                updateSurvivalDate(formattedDate)
            }, year, month, day)

        // Minimal pilih tanggal besok biar sisa hari minimal 1
        dpd.datePicker.minDate = System.currentTimeMillis() + 86400000L
        dpd.show()
    }

    private fun updateSurvivalDate(targetDate: String) {
        val q = Volley.newRequestQueue(activity)
        val url = "http://10.0.2.2/backend/update_survival.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                if (activity != null) {
                    Log.d("survival_api", response)
                    try {
                        val obj = JSONObject(response)
                        if (obj.getString("result") == "SUCCESS") {
                            Toast.makeText(activity, "Target Survival diperbarui!", Toast.LENGTH_SHORT).show()
                            loadHomeSummary()
                        } else {
                            val msg = obj.getString("message")
                            Toast.makeText(activity, msg, Toast.LENGTH_SHORT).show()
                        }
                    } catch (e: Exception) {
                        Log.e("survival_api", "JSON Error: ${e.message}")
                    }
                }
            },
            Response.ErrorListener { error ->
                if (activity != null) {
                    val statusCode = error.networkResponse?.statusCode
                    Log.e("survival_api", "Error: $error | Status: $statusCode")
                    Toast.makeText(activity, "Gagal konek ke server", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams() = hashMapOf(
                "user_id" to userId.toString(),
                "current_balance" to currentBalance.toString(),
                "next_payday_date" to targetDate
            )
        }

        q.add(stringRequest)
    }

    private fun formatRupiah(number: Double): String {
        val localeID = Locale("in", "ID")
        val formatAngka = NumberFormat.getNumberInstance(localeID)
        formatAngka.maximumFractionDigits = 0
        return "Rp ${formatAngka.format(number)}"
    }
}