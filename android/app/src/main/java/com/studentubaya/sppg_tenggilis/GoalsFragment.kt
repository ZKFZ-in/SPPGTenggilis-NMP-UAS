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
import com.studentubaya.sppg_tenggilis.databinding.DialogGoalsBinding
import com.studentubaya.sppg_tenggilis.databinding.DialogNabungGoalBinding
import com.studentubaya.sppg_tenggilis.databinding.FragmentGoalsBinding
import org.json.JSONObject

class GoalsFragment : Fragment() {
    private lateinit var binding: FragmentGoalsBinding
    private lateinit var goalAdapter: GoalAdapter
    private var userId: Int = 0
    private var goals: ArrayList<Goal> = ArrayList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentGoalsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val shared: SharedPreferences = requireActivity()
            .getSharedPreferences(requireActivity().packageName, Context.MODE_PRIVATE)
        userId = shared.getInt(LoginActivity.USER_ID, 0)

        goalAdapter = GoalAdapter(
            goals,
            onItemClick = { goal ->
                showGoalActionDialog(goal)
            },
            onItemLongClick = { goal ->
                showGoalFormDialog(goal)
            }
        )
        binding.rvGoals.layoutManager = LinearLayoutManager(requireContext())
        binding.rvGoals.setHasFixedSize(true)
        binding.rvGoals.adapter = goalAdapter

        binding.fabAddGoal.setOnClickListener {
            showGoalFormDialog(null)
        }
    }

    override fun onResume() {
        super.onResume()
        if (userId != 0) {
            loadGoals()
        }
    }

    private fun loadGoals() {
        val q = Volley.newRequestQueue(requireContext())
        val url = "http://10.0.2.2/backend/get_goals.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                if (activity != null) {
                    Log.d("goals_api", response)
                    try {
                        val obj = JSONObject(response)
                        goals.clear()
                        if (obj.getString("result") == "SUCCESS") {
                            val data = obj.getJSONArray("data")
                            val sType = object : TypeToken<ArrayList<Goal>>() {}.type
                            val parsed = Gson().fromJson(data.toString(), sType) as ArrayList<Goal>
                            goals.addAll(parsed)
                        }
                        updateSummary()
                        updateList()
                    } catch (e: Exception) {
                        Log.e("goals_api", "JSON Error: ${e.message}")
                        Toast.makeText(activity, "Format respons server tidak valid", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            Response.ErrorListener { error ->
                if (activity != null) {
                    Log.e("goals_api", "Error: ${error.message}")
                    Toast.makeText(activity, "Gagal memuat target tabungan", Toast.LENGTH_SHORT).show()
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
        var totalSaved = 0.0
        var totalTarget = 0.0
        for (g in goals) {
            totalSaved += g.current_amount
            totalTarget += g.target_amount
        }

        var percent = 0
        if (totalTarget > 0) {
            percent = ((totalSaved / totalTarget) * 100).toInt()
        }

        var progressValue = percent
        if (progressValue < 0) {
            progressValue = 0
        } else if (progressValue > 100) {
            progressValue = 100
        }

        binding.txtTotalSaved.text = rupiah(totalSaved)
        binding.txtTotalTarget.text = "Dari total target: ${rupiah(totalTarget)}"
        binding.txtGoalOverallPercent.text = "$percent% tercapai"
        binding.progressTotalGoal.progress = progressValue
    }

    private fun updateList() {
        goalAdapter.notifyDataSetChanged()
        if (goals.isEmpty()) {
            binding.txtEmptyGoal.visibility = View.VISIBLE
        } else {
            binding.txtEmptyGoal.visibility = View.GONE
        }
    }

    private fun showGoalActionDialog(goal: Goal) {
        val options = arrayOf("Tambah Tabungan", "Edit Target", "Hapus Target")
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(goal.title)
        builder.setItems(options) { _, which ->
            when (which) {
                0 -> showNabungDialog(goal)
                1 -> showGoalFormDialog(goal)
                2 -> confirmDelete(goal)
            }
        }
        builder.show()
    }

    private fun showGoalFormDialog(existingGoal: Goal?) {
        val dialogBinding = DialogGoalsBinding.inflate(layoutInflater)

        if (existingGoal != null) {
            dialogBinding.etGoalTitle.setText(existingGoal.title)
            dialogBinding.etGoalTarget.setText(existingGoal.target_amount.toLong().toString())
            dialogBinding.etGoalInitial.setText(existingGoal.current_amount.toLong().toString())
            dialogBinding.etGoalImageUrl.setText(existingGoal.image_url)
        }

        var dialogTitle = "Tambah Target Tabungan"
        if (existingGoal != null) {
            dialogTitle = "Edit Target Tabungan"
        }

        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(dialogTitle)
        builder.setView(dialogBinding.root)
        builder.setPositiveButton("Simpan") { _, _ ->
            val title = dialogBinding.etGoalTitle.text.toString().trim()
            val targetStr = dialogBinding.etGoalTarget.text.toString().trim()
            val currentStr = dialogBinding.etGoalInitial.text.toString().trim()
            val imageUrl = dialogBinding.etGoalImageUrl.text.toString().trim()

            val targetVal = targetStr.toDoubleOrNull()
            val currentVal = currentStr.toDoubleOrNull() ?: 0.0

            if (title.isEmpty() || targetVal == null || targetVal <= 0) {
                Toast.makeText(activity, "Nama target dan nominal wajib diisi", Toast.LENGTH_SHORT).show()
            } else if (currentVal < 0) {
                Toast.makeText(activity, "Nominal terkumpul tidak boleh negatif", Toast.LENGTH_SHORT).show()
            } else if (existingGoal == null) {
                saveGoal(title, targetVal, currentVal, imageUrl)
            } else {
                updateGoalDetails(existingGoal.id, title, targetVal, currentVal, imageUrl)
            }
        }
        builder.setNegativeButton("Batal", null)
        builder.create().show()
    }

    private fun saveGoal(title: String, targetAmount: Double, initialAmount: Double, imageUrl: String) {
        val q = Volley.newRequestQueue(requireContext())
        val url = "http://10.0.2.2/backend/add_goal.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                if (activity != null) {
                    val obj = JSONObject(response)
                    Toast.makeText(activity, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    if (obj.getString("result") == "SUCCESS") {
                        loadGoals()
                    }
                }
            },
            Response.ErrorListener {
                if (activity != null) {
                    Toast.makeText(activity, "Gagal menyimpan target", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["user_id"] = userId.toString()
                params["title"] = title
                params["target_amount"] = targetAmount.toString()
                params["current_amount"] = initialAmount.toString()
                params["image_url"] = imageUrl
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun updateGoalDetails(
        goalId: Int,
        title: String,
        targetAmount: Double,
        currentAmount: Double,
        imageUrl: String
    ) {
        val q = Volley.newRequestQueue(requireContext())
        val url = "http://10.0.2.2/backend/update_goal.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                if (activity != null) {
                    val obj = JSONObject(response)
                    Toast.makeText(activity, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    if (obj.getString("result") == "SUCCESS") {
                        loadGoals()
                    }
                }
            },
            Response.ErrorListener {
                if (activity != null) {
                    Toast.makeText(activity, "Gagal memperbarui target", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = goalId.toString()
                params["user_id"] = userId.toString()
                params["title"] = title
                params["target_amount"] = targetAmount.toString()
                params["current_amount"] = currentAmount.toString()
                params["image_url"] = imageUrl
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun showNabungDialog(goal: Goal) {
        val dialogBinding = DialogNabungGoalBinding.inflate(layoutInflater)
        dialogBinding.txtNabungInfo.text =
            "Terkumpul: ${rupiah(goal.current_amount)} / ${rupiah(goal.target_amount)}"

        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Nabung: ${goal.title}")
        builder.setView(dialogBinding.root)
        builder.setPositiveButton("Tambah") { _, _ ->
            val addStr = dialogBinding.etAddSavingAmount.text.toString().trim()
            val addVal = addStr.toDoubleOrNull()

            if (addVal == null || addVal <= 0) {
                Toast.makeText(activity, "Nominal setoran harus lebih dari 0", Toast.LENGTH_SHORT).show()
            } else {
                addSavingToGoal(goal.id, addVal)
            }
        }
        builder.setNegativeButton("Batal", null)
        builder.create().show()
    }

    private fun addSavingToGoal(goalId: Int, addAmount: Double) {
        val q = Volley.newRequestQueue(requireContext())
        val url = "http://10.0.2.2/backend/update_goal.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                if (activity != null) {
                    val obj = JSONObject(response)
                    Toast.makeText(activity, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    if (obj.getString("result") == "SUCCESS") {
                        loadGoals()
                    }
                }
            },
            Response.ErrorListener {
                if (activity != null) {
                    Toast.makeText(activity, "Gagal menambah tabungan", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = goalId.toString()
                params["user_id"] = userId.toString()
                params["add_amount"] = addAmount.toString()
                return params
            }
        }
        q.add(stringRequest)
    }

    private fun confirmDelete(goal: Goal) {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Hapus Target?")
        builder.setMessage("Target \"${goal.title}\" akan dihapus.")
        builder.setPositiveButton("Hapus") { _, _ ->
            deleteGoal(goal.id)
        }
        builder.setNegativeButton("Batal", null)
        builder.create().show()
    }

    private fun deleteGoal(goalId: Int) {
        val q = Volley.newRequestQueue(requireContext())
        val url = "http://10.0.2.2/backend/delete_goal.php"

        val stringRequest = object : StringRequest(
            Request.Method.POST, url,
            Response.Listener { response ->
                if (activity != null) {
                    val obj = JSONObject(response)
                    Toast.makeText(activity, obj.getString("message"), Toast.LENGTH_SHORT).show()
                    if (obj.getString("result") == "SUCCESS") {
                        loadGoals()
                    }
                }
            },
            Response.ErrorListener {
                if (activity != null) {
                    Toast.makeText(activity, "Gagal menghapus target", Toast.LENGTH_SHORT).show()
                }
            }
        ) {
            override fun getParams(): MutableMap<String, String> {
                val params = HashMap<String, String>()
                params["id"] = goalId.toString()
                params["user_id"] = userId.toString()
                return params
            }
        }
        q.add(stringRequest)
    }
}