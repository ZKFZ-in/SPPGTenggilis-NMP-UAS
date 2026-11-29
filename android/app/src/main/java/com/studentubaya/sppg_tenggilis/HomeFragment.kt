package com.studentubaya.sppg_tenggilis

import android.R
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
import android.app.AlertDialog
import android.content.Intent
import android.text.InputType
import android.widget.EditText
import android.widget.LinearLayout
import com.studentubaya.sppg_tenggilis.databinding.DialogUpdateSaldoBinding
import kotlinx.coroutines.selects.select
import android.content.res.ColorStateList
import android.graphics.Color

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
        val fullName = shared.getString(LoginActivity.FULL_NAME, "User")

        // Tombol update saldo yang di card atas
        binding.btnUpdateSaldo.setOnClickListener {
            showUpdateSaldoDialog()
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
            Toast.makeText(activity, "Sabar bro, belum dicoding ini hehe", Toast.LENGTH_SHORT).show()
        }

        binding.btnToolKiriman.setOnClickListener {
            showDatePicker(currentBalance)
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

                            binding.txtBalance.text = formatRupiah(balance)
                            binding.txtDailyLimit.text = formatRupiah(dailyLimit)
                            binding.progressSurvival.progress = healthPercent

                            binding.txtIncome.text = formatRupiah(income)
                            binding.txtExpense.text = formatRupiah(expense)
                            binding.txtSavings.text = formatRupiah(savings)
                            binding.txtInvestment.text = formatRupiah(investment)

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

    private fun showUpdateSaldoDialog() {
        val dialogBinding = DialogUpdateSaldoBinding.inflate(layoutInflater)

        if (currentBalance > 0) {
            dialogBinding.edtSaldo.setText(currentBalance.toLong().toString())
        }

        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Update Sisa Saldo Kamu")
        builder.setMessage("Saldo ini dipake untuk menghitung batas jajan harian di Survival Mode")
        builder.setView(dialogBinding.root)

        builder.setPositiveButton("Simpan") { _, _ ->
            val inputText = dialogBinding.edtSaldo.text.toString().trim()
            if(inputText.isEmpty()) {
                Toast.makeText(activity, "Saldo ga boleh kosong yaa...", Toast.LENGTH_SHORT).show()
            } else {
                val newBalance = inputText.toDouble()

                if (currentPaydayDate.isEmpty()) {
                    Toast.makeText(activity, "Pilih tanggal kiriman berikutnya dulu", Toast.LENGTH_SHORT).show()
                    showDatePicker(newBalance)
                } else {
                    updateSurvivalData(newBalance, currentPaydayDate)
                }
            }
        }
        builder.setNegativeButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }
        builder.show()
    }

    private fun showDatePicker(balanceToSave: Double) {
        val today = Calendar.getInstance()
        val year = today.get(Calendar.YEAR)
        val month = today.get(Calendar.MONTH)
        val day = today.get(Calendar.DAY_OF_MONTH)

        val dpd =
            DatePickerDialog(requireContext(), { _, selectedYear, selectedMonth, selectedDay ->
                val selected = Calendar.getInstance()
                selected.set(selectedYear, selectedMonth, selectedDay)

                // Pastikan tanggal yang dipilih minim besok
                if(selected.after(today)) {
                    val realMonth = selectedMonth + 1
                    var monthStr = realMonth.toString()
                    if (realMonth < 10) {
                        monthStr = "0$monthStr"
                    }

                    var dayStr = selectedDay.toString()
                    if (selectedDay < 10) {
                        dayStr = "0$dayStr"
                    }

                    val formattedDate = "$selectedYear-$monthStr-$dayStr"
                    updateSurvivalData(balanceToSave, formattedDate)
                } else {
                    Toast.makeText(activity, "Pilih tanggal minimal besok...", Toast.LENGTH_SHORT).show()
                }
            }, year, month, day)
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

    private fun formatRupiah(number: Double): String {
        val localeID = Locale("in", "ID")
        val formatAngka = NumberFormat.getNumberInstance(localeID)
        formatAngka.maximumFractionDigits = 0
        return "Rp ${formatAngka.format(number)}"
    }

    private fun updateSurvivalStatus(healthPercent: Int, daysRemaining: Int, isDateSet: Boolean) {
        if(!isDateSet) {
            binding.progressSurvival.progress = 0
            binding.progressSurvival.progressTintList = ColorStateList.valueOf(Color.parseColor("#9CA3AF"))
            binding.txtSurvivalInfo.text = "Belum diset bro, klik ikon kalender yaa"
        } else {
            binding.progressSurvival.progress = healthPercent

            var statusText = ""
            var barColor = ""

            if(healthPercent >= 70) {
                statusText = "Mode Sultan"
                barColor = "#2563EB"
            } else if (healthPercent >= 35) {
                statusText = "Masih Aman"
                barColor = "#FFA500"
            } else {
                statusText = "Mode Kritis"
                barColor = "#930031"
            }

            binding.progressSurvival.progressTintList = ColorStateList.valueOf(Color.parseColor(barColor))
            binding.txtSurvivalInfo.text = "$statusText\nSisa $daysRemaining hari lagi, Kiriman $currentPaydayDate"
        }
    }
}