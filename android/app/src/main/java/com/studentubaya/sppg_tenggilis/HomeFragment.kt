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
import java.util.Calendar
import java.util.Locale
import android.content.Intent
import android.graphics.Color
import java.text.SimpleDateFormat

class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding
    private var userId: Int = 0
    private var currentBalance: Double = 0.0
    private var currentPaydayDate: String = ""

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

        // Tombol update saldo yang di card atas
        binding.btnUpdateSaldo.setOnClickListener {
            val intent = Intent(requireContext(), UpdateSaldoActivity::class.java)
            intent.putExtra(UpdateSaldoActivity.EXTRA_BALANCE, currentBalance)
            intent.putExtra(UpdateSaldoActivity.EXTRA_PAYDAY, currentPaydayDate)
            startActivity(intent)
        }

        // Tombol kalender di survival mode
        binding.btnSetSurvival.setOnClickListener {
            showDatePicker(currentBalance)
        }

        // shortcut tools2nya yang ada 4
        binding.btnToolCatat.setOnClickListener {
            val intent = Intent(requireContext(), AddTransactionActivity::class.java)
            startActivity(intent)
        }

        binding.btnToolSplitBill.setOnClickListener {
            val intent = Intent(requireContext(), AddTransactionActivity::class.java)
            intent.putExtra(AddTransactionActivity.EXTRA_AUTO_SPLIT, true)
            startActivity(intent)
        }

        binding.btnToolKiriman.setOnClickListener {
            showDatePicker(currentBalance)
        }

        binding.btnToolLaporan.setOnClickListener {
            val intent = Intent(requireContext(), ReportActivity::class.java)
            requireActivity().startActivityForResult(intent, MainActivity.REQUEST_REPORT)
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

                            if (paydayDate == "-") {
                                currentPaydayDate = ""
                            } else {
                                currentPaydayDate = paydayDate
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

                            binding.txtBalance.text = rupiah(balance)
                            binding.txtDailyLimit.text = rupiah(dailyLimit)
                            binding.progressSurvival.progress = healthPercent

                            binding.txtIncome.text = rupiah(income)
                            binding.txtExpense.text = rupiah(expense)
                            binding.txtSavings.text = rupiah(savings)
                            binding.txtInvestment.text = rupiah(investment)

                            if(paydayDate == "" || paydayDate == "-") {
                                binding.txtSurvivalInfo.text = "Belum diset, klik tombol kalender ya bro..."
                                updateSurvivalStatus(0, 0, false)
                            } else {
                                binding.txtSurvivalInfo.text = "Sisa $daysRemaining hari lagi. Kiriman: $paydayDate"
                                updateSurvivalStatus(healthPercent, daysRemaining, true)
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

    private fun showDatePicker(balanceToSave: Double) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val dpd = DatePickerDialog(
            requireContext(),
            { _, selectedYear, selectedMonth, selectedDay ->
                val picked = Calendar.getInstance()
                picked.set(selectedYear, selectedMonth, selectedDay, 0, 0, 0)

                val todayEnd = Calendar.getInstance()
                todayEnd.set(Calendar.HOUR_OF_DAY, 23)
                todayEnd.set(Calendar.MINUTE, 59)
                todayEnd.set(Calendar.SECOND, 59)

                if (picked.after(todayEnd)) {
                    val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                    val formattedDate = fmt.format(picked.time)
                    updateSurvivalData(balanceToSave, formattedDate)
                } else {
                    Toast.makeText(activity, "Pilih tanggal minimal besok...", Toast.LENGTH_SHORT).show()
                }
            },
            year, month, day
        )
        dpd.show()
    }

    private fun updateSurvivalData(newBalance: Double, targetDate: String) {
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
            override fun getParams() : MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                params["current_balance"] = newBalance.toString()
                params["next_payday_date"] = targetDate
                return params
            }
        }
        Log.d("survival_send", "user_id=$userId | balance=${newBalance.toLong()} | date=$targetDate")
        q.add(stringRequest)
    }

    private fun updateSurvivalStatus(healthPercent: Int, daysRemaining: Int, isDateSet: Boolean) {
        if (!isDateSet) {
            binding.progressSurvival.progress = 0
            binding.txtSurvivalInfo.setTextColor(Color.parseColor("#64748B"))
            binding.txtSurvivalInfo.text = "Belum diset bro, klik ikon kalender yaa"
        } else {
            binding.progressSurvival.progress = healthPercent

            var statusText = ""
            var statusColor = ""

            if (healthPercent >= 70) {
                statusText = "Mode Sultan"
                statusColor = "#2563EB"
            } else if (healthPercent >= 35) {
                statusText = "Masih Aman"
                statusColor = "#D97706"
            } else {
                statusText = "Mode Kritis"
                statusColor = "#930031"
            }

            binding.txtSurvivalInfo.setTextColor(Color.parseColor(statusColor))
            binding.txtSurvivalInfo.text = "$statusText\nSisa $daysRemaining hari lagi, Kiriman $currentPaydayDate"
        }
    }
}